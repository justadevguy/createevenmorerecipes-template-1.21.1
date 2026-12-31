#!/usr/bin/env bash
# Merge a finished branch into main without ever leaving the main checkout half-merged.
#
#   tools/finish_merge.sh <branch> "<merge message>" [--no-push]     (run from the branch's worktree)
#
# Why: /finish used to run `git merge` in the main checkout and, when main had moved while
# the checks ran, resolve conflicts and re-verify THERE for minutes (MERGE_HEAD set), which
# made every other chat's merge fail with "You have not concluded your merge".
#
# Rules this script enforces:
#   - one finisher at a time (lock dir <git-common-dir>/finish.lock, stale after 20 min);
#   - the branch must already contain main (`git merge main` done and re-verified in the
#     worktree), so the merge into main is conflict-free and takes milliseconds;
#   - if the merge still fails, `git merge --abort` in main and exit: never resolve in main;
#   - the push and the cleanup run only after a successful merge; cleanup never uses --force, and first copies
#     the worktree's jar for mod_version into the main checkout's build/libs.
#
# Exit codes: 0 merged (and pushed unless --no-push) | 3 lock busy for 10 min | 4 main checkout
# is not clean / mid-merge / not on main (someone else's state: do not touch it) | 5 main moved,
# branch must re-sync | 6 merge failed (aborted) | 7 push failed (merge is done locally) | 8 no full
# check_all pass recorded for this exact code (rerun `python3 tools/precommit.py --check`) | 9 the branch
# holds committed merge conflict markers
set -u
branch=${1:?usage: finish_merge.sh <branch> "<message>" [--no-push]}
msg=${2:?missing merge message}
push=1; [ "${3:-}" = "--no-push" ] && push=0

common=$(git rev-parse --path-format=absolute --git-common-dir) || exit 1
main=$(git worktree list --porcelain | sed -n '1s/^worktree //p')
lock="$common/finish.lock"

waited=0
until mkdir "$lock" 2>/dev/null; do
  if [ -n "$(find "$lock" -maxdepth 0 -mmin +20 2>/dev/null)" ]; then
    echo "removing stale finish.lock (older than 20 min)"; rmdir "$lock" 2>/dev/null; continue
  fi
  [ "$waited" -ge 600 ] && { echo "BUSY: another /finish holds $lock for over 10 min"; exit 3; }
  [ "$waited" -eq 0 ] && echo "waiting for another /finish to release the lock ..."
  sleep 5; waited=$((waited + 5))
done
trap 'rmdir "$lock" 2>/dev/null' EXIT

[ "$(git -C "$main" branch --show-current)" = "main" ] || { echo "main checkout is not on main"; exit 4; }
[ -e "$common/MERGE_HEAD" ] && { echo "main checkout is mid-merge (not ours): leave it alone and tell the user"; exit 4; }
[ -n "$(git -C "$main" status --porcelain --untracked-files=no)" ] && { echo "main checkout has uncommitted changes (not ours): leave it alone and tell the user"; exit 4; }

if ! git merge-base --is-ancestor main "$branch"; then
  echo "SYNC: main moved since the last 'git merge main' in the worktree. Merge main into the branch, bump the version if it was taken, rerun the FULL check (python3 tools/precommit.py --check), then rerun this script."
  exit 5
fi

# The FULL check_all must have passed on exactly this branch's code (tools/tree_stamp.py). Set
# FINISH_ALLOW_STALE_CHECK=1 only when the merge of main brought nothing but the version and lang files.
if [ "${FINISH_ALLOW_STALE_CHECK:-0}" != 1 ]; then
  python3 "$(dirname "$0")/tree_stamp.py" verify "$branch" || { echo "STALE CHECK: no full check_all pass for this exact code (exit 8)"; exit 8; }
fi

# Always checked, also with FINISH_ALLOW_STALE_CHECK=1: a version bump after `git merge main` once committed
# conflict markers that reached main.
if markers=$(git grep -nIE '^(<{7}|>{7}|\|{7})( |$)' "$branch" --); then
  echo "CONFLICT MARKERS committed on $branch (exit 9): fix them in the worktree, commit, rerun the check"
  echo "$markers" | head -10
  exit 9
fi

if ! git -C "$main" merge --no-ff "$branch" -m "$msg"; then
  git -C "$main" merge --abort 2>/dev/null
  echo "MERGE FAILED and aborted; main is untouched. Re-sync the branch in its worktree and retry."
  exit 6
fi
echo "merged: $(git -C "$main" rev-parse --short HEAD)"

rc=0
if [ "$push" -eq 1 ]; then
  if ! git -C "$main" push fork main; then
    git -C "$main" pull --rebase=merges fork main && git -C "$main" push fork main || {
      git -C "$main" rebase --abort 2>/dev/null
      echo "PUSH FAILED; the merge is committed locally on main. Report it, never force-push."; rc=7; }
  fi
fi

rmdir "$lock" 2>/dev/null   # release before the (slow) cleanup
if git -C "$main" branch --merged main | grep -qx "[ *+]*$branch"; then
  wt=$(git worktree list --porcelain | awk -v b="refs/heads/$branch" '/^worktree /{p=$2} $1=="branch" && $2==b {print p}')
  if [ -n "$wt" ]; then
    # The jar was built in the worktree: keep it, or removing the worktree deletes it.
    ver=$(sed -n 's/^mod_version *= *//p' "$wt/gradle.properties" | tr -d '\r')
    jar="build/libs/createevenmorerecipes-$ver.jar"
    if [ -f "$wt/$jar" ]; then
      mkdir -p "$main/build/libs" && cp "$wt/$jar" "$main/$jar" && echo "jar kept: $main/$jar"
    else
      echo "no $jar in the worktree: nothing to keep"
    fi
    cd "$main" && { git worktree remove "$wt" || echo "worktree $wt not removed (uncommitted or untracked files?): check it by hand"; }
  fi
  git -C "$main" branch -d "$branch"
fi
exit $rc
