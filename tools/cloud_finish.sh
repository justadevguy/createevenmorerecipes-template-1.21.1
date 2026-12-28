#!/usr/bin/env bash
# Publish finished work from a cloud session: check that it may be merged, give it a version, push the session branch, open (or
# update) its PR, wait for its turn and for CI, merge it.
#
#   tools/cloud_finish.sh --sync                          before the checks: full history, merge origin/main, print both versions
#   tools/cloud_finish.sh "<PR title>" <body file>        after the commit: verify, bump, push, create or update the PR, wait, merge
#
# The merge slot: sessions that finish together merge one at a time, first come first served. Each open PR carries a hidden line
# `<!-- merge-slot TICKET HEARTBEAT -->` (epoch seconds) in its text; the oldest ticket with a live heartbeat has the slot. A merged PR
# leaves the line, a script that stops takes its line out, and a dead session's ticket expires. The slot only orders the sessions: what
# keeps main safe is still the stamp, the CI and the "main did not move" test right before the merge.
#
# When its turn comes and main has moved, it merges main, compiles, runs the full check, pushes and waits for CI by itself: once, unless
# a session without the slot (an old copy of this script, a local merge) gets in between; then it goes round again.
# It stops for you only on a real conflict (6) or a red check (8, 12). No new round starts after ROUND_LIMIT seconds.
#
# The version: nobody bumps mod_version by hand. When it is not above main's, this script commits main's patch number + 1 just before
# the push (tools/tree_stamp.py ignores that value, so the check stamp stays good) and appends "(v<version>)" to the PR title.
# For a new minor or major version commit the higher number yourself: it is kept.
# CI takes about 2 minutes, 3-4 when code or tools changed, and each session ahead in the line about 5-8: run this in the background
# with a timeout of 2 hours (it gives up on one CI run after 20 minutes).
#
# The cloud counterpart of tools/finish_merge.sh (same guards; the PR is merged on GitHub without asking the user).
# `gh pr` is refused in cloud sessions, so this uses `gh api`.
#
# Exit codes: 0 PR merged into main | 2 usage | 4 on main, or uncommitted changes | 5 main kept moving until ROUND_LIMIT: run it
# again | 6 merging main hit conflicts (resolve them here, on the branch) | 7 push or PR failed |
# 8 no full check_all pass for this exact code (`python3 tools/precommit.py --check`), or the build or check failed after merging main |
# 9 merge conflict markers | 10 the version could not be raised | 11 PR open but GitHub refused the merge | 12 PR open but CI failed
# or did not finish | 13 PR open but its turn did not come within SLOT_WAIT: run it again later
set -u
cd "$(dirname "$0")/.." || exit 1
ROUND_LIMIT=5400                # counted from the moment it has the slot
SLOT_POLL=${SLOT_POLL:-20}      # seconds between looks at the line, and before the first one (so that every older ticket is visible)
SLOT_EXPIRES=900                # a ticket without a heartbeat for this long is dead; no step below takes that long without one
SLOT_WAIT=5400
ticket=""; beat=0; number=""
# What the CI job generated-and-boot runs for: the same list as `paths` in .github/workflows/nightly.yml.
BOOT_PATHS=(src/main tools build.gradle settings.gradle gradle .github/workflows/nightly.yml ':!tools/token_history.jsonl')
branch=$(git branch --show-current)
version_of() { git show "$1:gradle.properties" | sed -n 's/^mod_version *= *//p' | tr -d '\r'; }

# A conflict about nothing but the version number: take main's (the script gives a new one later). Fails if anything else conflicts.
resolve_version() {
  git diff --name-only --diff-filter=U | grep -qx gradle.properties || return 1
  local tmp side; tmp=$(mktemp -d)
  for side in 1 2 3; do
    git show ":$side:gradle.properties" | sed "s/^mod_version *=.*/mod_version=$(version_of origin/main)/" >"$tmp/$side" || return 1
  done
  git merge-file -p "$tmp/2" "$tmp/1" "$tmp/3" >"$tmp/out" && cat "$tmp/out" >gradle.properties && git add gradle.properties
  rm -r "$tmp"
  [ -z "$(git diff --name-only --diff-filter=U)" ] && git commit -q --no-edit && echo "only the version number was in conflict: settled, merged"
}

fetch_main() {
  git fetch -q origin main || { sleep 5; git fetch -q origin main; } || { echo "could not fetch origin/main (exit 7)"; exit 7; }
}

# True when origin/main has commits that this branch lacks.
main_moved() {
  fetch_main
  ! git merge-base --is-ancestor origin/main HEAD
}

# Merge origin/main into this branch; a conflict about nothing but the version number is settled here.
sync_main() {
  # A cloud clone holds only the last commits: without the rest, merging an older branch fails with "unrelated histories".
  [ "$(git rev-parse --is-shallow-repository)" = true ] && git fetch -q --unshallow origin
  fetch_main
  git config merge.cemr-json.driver "python3 tools/merge_json.py %O %A %B"
  git config merge.cemr-manifest.driver "python3 tools/merge_json.py --manifest %O %A %B"
  git config merge.cemr-java.driver "git merge-file -q --theirs %A %O %B"
  echo "mod_version: branch $(version_of HEAD), main $(version_of origin/main)"
  git merge --no-edit origin/main || resolve_version || { echo "CONFLICTS (exit 6): resolve them on this branch, never on main; ask the user only if you have no idea how"; exit 6; }
  regenerate
}

# The merge joined manifests and Generated*.java of both sides without looking: the generators write what they should hold. Only for
# a branch with work of its own in tools/ or src/ (also after conflicts that were resolved by hand).
regenerate() {
  git diff --quiet origin/main HEAD -- tools src && return
  python3 tools/regen_merged.py || { echo "GENERATOR FAILED after merging main (exit 8): fix it on this branch, commit, run this again"; exit 8; }
  [ -z "$(git status --porcelain)" ] && return
  git add -A -- tools src guide
  git commit -q -m "chore: regenerate after merging main" -m "$(git log -1 --no-merges --format='%(trailers:only,unfold)')"
  echo "regenerated after the merge and committed"
}

# The PR text with this session's ticket and a fresh heartbeat, in the file $slot_text.
stamp_text() {
  beat=$(date +%s)
  { cat "$body"; printf '\n<!-- merge-slot %s %s -->\n' "$ticket" "$beat"; } >"$slot_text"
}

# Keep the ticket alive: at most one write every 2 minutes.
heartbeat() {
  [ $(($(date +%s) - beat)) -lt 120 ] && return
  stamp_text
  gh api -X PATCH "repos/$repo/pulls/$number" -F body=@"$slot_text" --jq .number >/dev/null || echo "(heartbeat not written, going on)"
}

leave_slot() {
  [ -n "$number" ] && gh api -X PATCH "repos/$repo/pulls/$number" -F body=@"$body" --jq .number >/dev/null 2>&1
  rm -f "$slot_text"
}

# The PR numbers in the line, first one first. PRs from forks do not count: anyone could write a ticket there.
line() {
  gh api "repos/$repo/pulls?state=open&base=main&per_page=100" --jq '.[] | select(.head.repo.full_name == .base.repo.full_name) | .number as $n
    | (.body // "") | capture("<!-- merge-slot (?<ticket>[0-9]+) (?<beat>[0-9]+) -->") | [.ticket, .beat, $n] | @tsv' \
    | awk -v now="$(date +%s)" -v old="$SLOT_EXPIRES" -v me="$number" '$2 > now - old || $3 == me' | sort -k1,1n -k3,3n | cut -f3
}

wait_for_slot() {
  local start=$SECONDS ahead="" said=""
  while [ $((SECONDS - start)) -lt "$SLOT_WAIT" ]; do
    sleep "$SLOT_POLL"
    heartbeat
    ahead=$(line) && grep -qx "$number" <<<"$ahead" || continue
    ahead=$(sed "/^$number\$/,\$d" <<<"$ahead" | paste -sd' ' -)
    [ -z "$ahead" ] && { echo "merge slot: ours after $((SECONDS - start))s"; SECONDS=0; return; }
    [ "$ahead" != "$said" ] && echo "merge slot: waiting for PR $ahead"
    said=$ahead
  done
  echo "NO TURN after $((SLOT_WAIT / 60)) min (exit 13): the PR is open; run this script again later. Ahead: PR $ahead"; exit 13
}

# Another session merged first: take its work in and prove the result again, as /finish does (CI repeats the build and the boot).
catch_up() {
  local out
  echo "main moved: merging it and running the full check again"
  heartbeat
  sync_main
  python3 tools/build_quiet.py compileJava || { echo "BUILD FAILED after merging main (exit 8): fix it on this branch"; exit 8; }
  heartbeat
  out=$(python3 tools/precommit.py --check 2>&1) \
    || { tail -40 <<<"$out"; echo "CHECK FAILED after merging main (exit 8): fix it on this branch, commit, run this script again"; exit 8; }
  tail -1 <<<"$out"
  [ -z "$(git status --porcelain)" ] || { echo "the check left changes (exit 4):"; git status --short | head -10; exit 4; }
}

# Wait until every check run of the pushed commit has finished. Stops early on a failure; returns 5 when main moves.
wait_for_ci() {
  local sha want runs bad open name start=$SECONDS
  sha=$(git rev-parse HEAD); want="build"
  git diff --name-only origin/main HEAD -- "${BOOT_PATHS[@]}" | grep -q . && want="build generated-and-boot"
  echo "waiting for CI ($want) ..."
  while [ $((SECONDS - start)) -lt 1200 ]; do
    sleep "${CI_POLL:-15}"
    heartbeat
    main_moved && return 5
    runs=$(gh api "repos/$repo/commits/$sha/check-runs?per_page=100" --jq '.check_runs[] | [.name, .status, .conclusion // "-", .html_url] | @tsv') || continue
    bad=$(awk -F'\t' '$2 == "completed" && $3 !~ /^(success|skipped|neutral)$/' <<<"$runs")
    [ -n "$bad" ] && { echo "CI FAILED (exit 12); the PR is open, not merged:"; echo "$bad"; exit 12; }
    open=$(awk -F'\t' 'NF && $2 != "completed"' <<<"$runs")
    for name in $want; do cut -f1 <<<"$runs" | grep -qx "$name" || open="$name has not started"; done
    [ -z "$open" ] && { echo "CI passed in $((SECONDS - start))s"; return 0; }
  done
  echo "CI NOT FINISHED after 20 min (exit 12); the PR is open, run this script again later:"; echo "$open"; exit 12
}

# How long nobody looked at the mod in game: the "Last tested: v<version>" line of guide/playtested.md (/playtest).
playtest_reminder() {
  local now last; now=$(version_of HEAD)
  last=$(sed -n 's/^Last tested: v\([0-9.]*\).*/\1/p' guide/playtested.md 2>/dev/null | head -1)
  if [ -z "$last" ]; then echo "PLAYTEST: none recorded yet (/playtest)"
  elif [ "${last%.*}" = "${now%.*}" ]; then echo "PLAYTEST: $((${now##*.} - ${last##*.})) version(s) since the last one, v$last (/playtest)"
  else echo "PLAYTEST: last one was v$last, now v$now (/playtest)"; fi
}

above_main() {
  local mine theirs; mine=$(version_of HEAD); theirs=$(version_of origin/main)
  [ "$mine" != "$theirs" ] && [ "$(printf '%s\n%s\n' "$mine" "$theirs" | sort -V | tail -1)" = "$mine" ]
}

raise_version() {
  above_main && return
  local theirs next; theirs=$(version_of origin/main); next="${theirs%.*}.$((${theirs##*.} + 1))"
  sed -i "s/^mod_version *=.*/mod_version=$next/" gradle.properties
  # The attribution lines of the work's own commit go on the bump too.
  git commit -q -m "chore: version $next" -m "$(git log -1 --no-merges --format='%(trailers:only,unfold)')" -- gradle.properties
  above_main || { echo "VERSION (exit 10): could not raise mod_version above main's $theirs"; exit 10; }
}

push_branch() {
  local wait
  for wait in 0 2 4 8 16; do
    sleep "$wait"
    git push -q -u origin "$branch" && return
  done
  echo "PUSH FAILED (exit 7): report it, never force-push"; exit 7
}

# Create the PR, or update the one that is open. Sets `number`.
open_pr() {
  local url
  stamp_text
  title="$(sed -E 's/ *\(v[0-9.]+\)$//' <<<"$title") (v$(version_of HEAD))"
  number=$(gh api -X GET "repos/$repo/pulls" -f state=open -f base=main -f head="${repo%%/*}:$branch" --jq '.[0].number // empty') \
    || { echo "PR LOOKUP FAILED (exit 7); the branch is pushed"; exit 7; }
  if [ -n "$number" ]; then
    url=$(gh api -X PATCH "repos/$repo/pulls/$number" -f title="$title" -F body=@"$slot_text" --jq .html_url)
  else
    url=$(gh api -X POST "repos/$repo/pulls" -f title="$title" -f head="$branch" -f base=main -F body=@"$slot_text" --jq .html_url)
  fi || { echo "PR FAILED (exit 7); the branch is pushed"; exit 7; }
  echo "PR: $url (v$(version_of HEAD), $(git rev-parse --short HEAD))"
  number=${url##*/}
}

# GitHub needs a moment to work out whether a new PR can be merged. `sha` refuses a branch that changed since the checks.
merge_pr() {
  local wait answer
  for wait in 2 4 8 16; do
    sleep "$wait"
    main_moved && return 5
    if answer=$(gh api -X PUT "repos/$repo/pulls/$number/merge" -f merge_method=merge -f sha="$(git rev-parse HEAD)" 2>&1); then
      echo "MERGED into main as v$(version_of HEAD)"; playtest_reminder; exit 0
    fi
  done
  echo "MERGE FAILED (exit 11): the PR is open. GitHub said:"; echo "$answer" | head -10; exit 11
}

# One round; the first one also waits for the slot. Exits with the result; returns only when main has moved.
publish() {
  local markers
  python3 tools/tree_stamp.py verify HEAD || { echo "STALE CHECK (exit 8)"; exit 8; }
  if markers=$(git grep -nIE '^(<{7}|>{7}|\|{7})( |$)' HEAD --); then
    echo "CONFLICT MARKERS committed (exit 9):"; echo "$markers" | head -10; exit 9
  fi
  raise_version
  push_branch
  open_pr
  [ -n "$has_slot" ] || { wait_for_slot; has_slot=yes; main_moved && return; }
  wait_for_ci && merge_pr
}

# In a function, so that bash has read the whole file before a merge of main can replace it.
main() {
  if [ -z "$branch" ] || [ "$branch" = main ]; then echo "on '${branch:-detached HEAD}': switch to the session branch first"; exit 4; fi
  [ -n "$(git status --porcelain)" ] && { echo "uncommitted changes: commit them first"; git status --short | head -10; exit 4; }
  if [ "${1:-}" = "--sync" ]; then sync_main; exit 0; fi

  title=${1:-}; body=${2:-}
  [ -n "$title" ] && [ -f "$body" ] || { echo "usage: cloud_finish.sh --sync | cloud_finish.sh \"<PR title>\" <body file>"; exit 2; }
  repo=$(git remote get-url origin | sed -E 's#^.*github\.com[:/]##; s#\.git$##')
  ticket=$(date +%s); slot_text=$(mktemp); has_slot=""
  trap leave_slot EXIT; trap 'exit 143' INT TERM
  fetch_main
  while [ "$SECONDS" -lt "$ROUND_LIMIT" ] || [ -z "$has_slot" ]; do
    if [ -n "$has_slot" ] && main_moved; then catch_up; fi
    publish
  done
  echo "MAIN KEEPS MOVING (exit 5): the PR is open; run this script again"; exit 5
}
main "$@"; exit
