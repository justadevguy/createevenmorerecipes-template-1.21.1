#!/usr/bin/env bash
# The end of a cloud /finish in one call: sync with main, jar build, FULL check_all, boot test, then tools/cloud_finish.sh (which
# publishes, and catches up by itself when main moves meanwhile). It skips no check; it only saves the requests between the steps.
#
#   tools/finish_all.sh [--sable] "<PR title>" <body file>        after everything is committed
#
# --sable runs the boot test a second time with Sable installed (mixins touched). Run it in the background with a timeout of 2 hours
# (7200000). It prints little on success; the output of a failing step is printed, the full logs are in build/finish/.
#
# Exit codes: those of tools/cloud_finish.sh, plus 1 build or checks failed | 3 not a cloud session
set -u
cd "$(dirname "$0")/.." || exit 1

# In a function, so that bash has read the whole file before a merge of main can replace it.
main() {
  local sable= logs=build/finish before version code
  [ "${1:-}" = "--sable" ] && { sable=1; shift; }
  [ $# -eq 2 ] && [ -n "$1" ] && [ -f "$2" ] || { echo "usage: finish_all.sh [--sable] \"<PR title>\" <body file>"; exit 2; }
  [ "${CLAUDE_CODE_REMOTE:-}" = true ] || { echo "cloud sessions only; local: tools/finish_merge.sh (exit 3)"; exit 3; }
  mkdir -p "$logs"

  before=$(git rev-parse HEAD)
  tools/cloud_finish.sh --sync >"$logs/sync.log" 2>&1; code=$?
  [ $code -eq 0 ] || { tail -30 "$logs/sync.log"; exit $code; }
  if [ "$(git rev-parse HEAD)" != "$before" ]; then
    echo "merged main:"; git log --first-parent --format='  %h %s' "$before..origin/main" | head -8
  fi

  python3 tools/build_quiet.py build >"$logs/build.log" 2>&1 || { echo "BUILD FAILED (exit 1)"; tail -40 "$logs/build.log"; exit 1; }
  version=$(sed -n 's/^mod_version *= *//p' gradle.properties | tr -d '\r')
  [ -f "build/libs/createevenmorerecipes-$version.jar" ] || { echo "NO JAR for $version in build/libs (exit 1)"; exit 1; }
  python3 tools/precommit.py --check --boot >"$logs/checks.log" 2>&1 || { echo "CHECKS FAILED (exit 1)"; cat "$logs/checks.log"; exit 1; }
  echo "build OK (createevenmorerecipes-$version.jar)"; tail -2 "$logs/checks.log"
  if [ -n "$sable" ]; then
    python3 tools/check_boot.py --sable >"$logs/sable.log" 2>&1 || { echo "SABLE BOOT FAILED (exit 1)"; tail -40 "$logs/sable.log"; exit 1; }
    echo "CHECK_BOOT --sable: PASS"
  fi
  tools/cloud_finish.sh "$1" "$2"; exit $?
}
main "$@"
