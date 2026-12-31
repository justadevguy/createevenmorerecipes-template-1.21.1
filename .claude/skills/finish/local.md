# /finish, step 5B: local sessions only

Cloud sessions never need this file (`tools/cloud_finish.sh`, step 5A in `SKILL.md`).

## Merge, push and clean up

**The main checkout is shared by every concurrent chat: never leave it half-merged.** Conflicts, version bumps, `en_us.json` regeneration and every re-check happen in the branch's worktree; `main` only ever receives a conflict-free `--no-ff` merge made by `tools/finish_merge.sh`. Never run `git merge <branch>` in the main checkout by hand, never resolve conflicts or run checks, `check_boot` or `gradlew` there, and never use `git worktree remove --force` or `branch -D` to get past a failed merge.

1. **Merge, push and clean up with one script**, run from the branch's worktree (it does the merge, the push and the cleanup, and never leaves `main` mid-merge; your shell cwd disappears with the worktree, so `cd` into the main checkout afterwards):

   ```bash
   tools/finish_merge.sh <branch> "Merge <branch> (v<version>)"        # add --no-push to skip the push
   ```

   It takes the lock `.git/finish.lock` (other finishers queue; stale after 20 min), refuses if the main checkout is dirty, mid-merge or off `main` (not yours: leave it alone, tell the user), checks that `main` is an ancestor of the branch, runs `git merge --no-ff` in `main`, pushes `main` (one `pull --rebase=merges` retry; never force), then copies the jar into the main checkout's `build/libs/` and removes the worktree and branch (no `--force`; a dirty worktree is kept and reported). Exit codes:
   - `0` merged (and pushed).
   - `5` **main moved while you were verifying** (the usual case with parallel chats): in the worktree run `git merge main`, redo the version bump if the number was taken (`chore: bump to X (Y took ...)`), regenerate generated files instead of hand-merging them (`en_us.json`: take main's, then rerun the system's lang generators), rerun the FULL check on the merged code (`python3 tools/precommit.py --check`, plus `build_quiet.py build`, so the kept jar matches; add `--boot` when the merge brought Java, mixin or registry changes) and read its last `CHECK_ALL:` line, commit, then rerun the script. Do not hold the lock while re-checking: the script only locks for the merge itself.
   - `8` **no full `check_all` pass recorded for this exact code** (`tools/tree_stamp.py`: the stamp is written only by a full pass and goes stale on any later edit or merge): run `python3 tools/precommit.py --check`, fix what fails, rerun it in full, then the script. Only if the merge of `main` brought nothing but the version and lang files may you set `FINISH_ALLOW_STALE_CHECK=1` for one run, and say so in the report.
   - `3` lock busy for 10 min, `4` main checkout not clean/mid-merge, `6` merge failed and was aborted, `7` merge done locally but the push failed (report it): stop and tell the user; do not work around it in the main checkout.
   - `9` **the branch holds committed merge conflict markers**: fix the listed lines in the worktree, commit, rerun the full check, then the script.
2. With `--no-merge` instead push the branch: `git push -u fork <branch>`.
