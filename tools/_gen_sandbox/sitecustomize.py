"""Write sandbox for one generator run (used by check_generated.py through PYTHONPATH; never import it yourself).

Python loads `sitecustomize` at start-up, so this covers the generator AND every Python script it spawns (lang_add.py,
tag_add.py, ...). It lets all generators run at the same time in one copy of the repo, in any order:

  * a file opened for writing is buffered; on close it is compared with the file on disk. Equal: the disk is not touched, so
    no other generator can ever see a half-written file. Different: the new text is held in memory (this process reads it
    back) until the process ends or starts another one, so "write, then patch" counts by its final text only; what still
    differs then is replaced atomically and recorded as "changed".
  * a deleted file or directory tree stays on disk until the process ends. What was written again by then was a clear-and-
    rebuild; what was not is really deleted and recorded as "deleted". Meanwhile this process sees the deleted files as gone
    (open, exists, is_file).
  * anything it cannot model (append and update modes, rename, spawning a program that is not Python) is recorded as "unsure".

Each process writes one JSON record at exit to $GEN_SANDBOX_OUT; its "wrote" lists every file the process wrote, also with the
same content, and "read" what it read (tools/which_gen.py answers from them). Any other entry in a record makes check_generated.py rerun that
generator alone WITHOUT this sandbox, and only that plain run can report an error.
"""

import os

_ROOT, _OUT = os.environ.get("GEN_SANDBOX_ROOT"), os.environ.get("GEN_SANDBOX_OUT")


def _install(root, out_dir):
    import atexit
    import builtins
    import io
    import json
    import locale
    import pathlib
    import shutil
    import sys

    from png_same import same_picture

    root = os.path.realpath(root)
    real_open, real_unlink, real_exists, real_isfile = io.open, os.unlink, os.path.exists, os.path.isfile
    wrote, read, changed, unsure, pending = set(), set(), set(), set(), set()  # pending: absolute paths of files deleted so far and not written again
    held = {}  # {absolute path: bytes} written with other content than the file on disk has
    busy = [False]  # True while the sandbox itself does I/O

    def inside(path):
        """Absolute path when `path` is in the repo copy, else None."""
        if isinstance(path, int):
            return None
        try:
            p = os.path.abspath(os.fsdecode(os.fspath(path)))
        except TypeError:
            return None
        if not p.startswith(root + os.sep):
            q = os.path.join(os.path.realpath(os.path.dirname(p)), os.path.basename(p))  # /var is a link to /private/var
            if not q.startswith(root + os.sep):
                return None
            p = q
        return None if "__pycache__" in p else p

    def commit(path, data):
        wrote.add(path)
        pending.discard(path)
        held.pop(path, None)
        try:
            with real_open(path, "rb") as f:
                old = f.read()
            if old != data and not (path.endswith(".png") and same_picture(old, data)):
                held[path] = data
        except FileNotFoundError:
            replace(path, data)  # a new file: put it there now, so that a listing shows it

    def replace(path, data):
        busy[0] = True
        try:
            changed.add(path)
            tmp = "%s.%d.sandbox~" % (path, os.getpid())
            with real_open(tmp, "wb") as f:
                f.write(data)
            os.replace(tmp, path)
        finally:
            busy[0] = False

    def flush_held():
        while held:
            replace(*held.popitem())

    class BinaryOut(io.BytesIO):
        def close(self):
            if not self.closed:
                data = self.getvalue()
                super().close()
                commit(self.path, data)

        def __del__(self):
            self.close()

    class TextOut(io.StringIO):
        def close(self):
            if not self.closed:
                data = self.getvalue().encode(self.enc, self.err)
                super().close()
                commit(self.path, data)

        def __del__(self):
            self.close()

    def sandbox_open(file, mode="r", buffering=-1, encoding=None, errors=None, newline=None, closefd=True, opener=None):
        path = None if busy[0] else inside(file)
        if path is None:
            return real_open(file, mode, buffering, encoding, errors, newline, closefd, opener)
        kind = mode.replace("b", "").replace("t", "")
        if kind == "r":
            read.add(path)
            if path in pending:
                raise FileNotFoundError(2, "No such file or directory", str(file))
            if path in held:
                raw = io.BytesIO(held[path])
                return raw if "b" in mode else io.TextIOWrapper(raw, encoding, errors, newline)
            return real_open(file, mode, buffering, encoding, errors, newline, closefd, opener)
        if kind not in ("w", "w+"):  # "w+" too: Pillow's Image.save opens "w+b"
            unsure.add(path)
            return real_open(file, mode, buffering, encoding, errors, newline, closefd, opener)
        if os.path.isdir(path):
            raise IsADirectoryError(21, "Is a directory", str(file))
        if not os.path.isdir(os.path.dirname(path)):
            raise FileNotFoundError(2, "No such file or directory", str(file))
        if "b" in mode:
            out = BinaryOut()
        else:
            out = TextOut(newline=newline or "\n")  # "\n" = no translation (os.linesep is "\n" here)
            # pathlib.write_text passes "locale" (Python 3.10+), which str.encode does not know
            out.enc = locale.getpreferredencoding(False) if encoding in (None, "locale") else encoding
            out.err = errors or "strict"
        out.path, out.name, out.mode = path, str(file), mode
        return out

    def sandbox_unlink(path, *args, **kwargs):
        p = None if busy[0] or args or kwargs.get("dir_fd") is not None else inside(path)
        if p is None:
            return real_unlink(path, *args, **kwargs)
        if p in pending or not os.path.lexists(p):
            raise FileNotFoundError(2, "No such file or directory", str(path))
        pending.add(p)
        held.pop(p, None)

    def files_below(top):
        return [os.path.join(d, f) for d, _, names in os.walk(top) for f in names]

    def sandbox_rmdir(path, *args, **kwargs):
        p = inside(path)
        if p is None:
            return real_rmdir(path, *args, **kwargs)
        if any(f not in pending for f in files_below(p)):
            raise OSError(66, "Directory not empty", str(path))
        # Left in place: git does not track empty directories, and another generator may be writing here.

    def sandbox_rmtree(path, ignore_errors=False, *args, **kwargs):
        p = inside(path)
        if p is None:
            return real_rmtree(path, ignore_errors, *args, **kwargs)
        if not os.path.isdir(p):
            if ignore_errors:
                return
            raise FileNotFoundError(2, "No such file or directory", str(path))
        for f in files_below(p):
            pending.add(f)
            held.pop(f, None)

    real_rmdir, real_rmtree = os.rmdir, shutil.rmtree
    builtins.open = io.open = sandbox_open
    os.unlink = os.remove = sandbox_unlink
    os.rmdir, shutil.rmtree = sandbox_rmdir, sandbox_rmtree
    os.path.exists = lambda path: real_exists(path) and not (pending and inside(path) in pending)
    os.path.isfile = lambda path: real_isfile(path) and not (pending and inside(path) in pending)

    # pathlib keeps its own references to the os functions (which ones depends on the Python version).
    def path_unlink(self, missing_ok=False):
        try:
            sandbox_unlink(self)
        except FileNotFoundError:
            if not missing_ok:
                raise

    pathlib.Path.unlink = path_unlink
    pathlib.Path.rmdir = lambda self: sandbox_rmdir(self)
    real_path_exists, real_path_isfile = pathlib.Path.exists, pathlib.Path.is_file
    pathlib.Path.exists = lambda self, **kw: real_path_exists(self, **kw) and not (pending and inside(self) in pending)
    pathlib.Path.is_file = lambda self, **kw: real_path_isfile(self, **kw) and not (pending and inside(self) in pending)

    def audit(event, args):
        if busy[0]:
            return
        if event in ("os.rename", "os.truncate", "os.link", "os.symlink"):
            for a in args[:2]:
                p = inside(a) if isinstance(a, (str, bytes, os.PathLike)) else None
                if p:
                    unsure.add(p)
        elif event == "open" and isinstance(args[2], int) and args[1] is None:  # os.open(), which skips sandbox_open
            if args[2] & (os.O_WRONLY | os.O_RDWR) and inside(args[0]):
                unsure.add(inside(args[0]))
        elif event == "subprocess.Popen":
            flush_held()  # the child must see what this process wrote
            if "python" not in os.path.basename(str(args[0])).lower():
                unsure.add("(runs %s)" % args[0])
        elif event in ("os.system", "os.exec", "os.posix_spawn", "os.fork"):
            unsure.add("(%s)" % event)

    sys.addaudithook(audit)

    def finish():
        flush_held()
        busy[0] = True
        deleted = sorted(p for p in pending if real_isfile(p))
        for p in deleted:
            real_unlink(p)
        cut = len(root) + 1
        short = lambda paths: sorted(p[cut:] if p.startswith(root) else p for p in paths)
        with real_open(os.path.join(out_dir, "%d.json" % os.getpid()), "w") as f:
            json.dump({"wrote": short(wrote - set(deleted)), "read": short(read), "changed": short(changed), "deleted": short(deleted), "unsure": short(unsure)}, f)

    atexit.register(finish)


if _ROOT and _OUT:
    _install(_ROOT, _OUT)
