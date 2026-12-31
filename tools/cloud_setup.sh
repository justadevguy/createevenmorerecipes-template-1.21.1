#!/usr/bin/env bash
# Prepare a Claude Code cloud VM (guide/cloud.md). Does nothing on a local machine.
#
#   tools/cloud_setup.sh          SessionStart hook (.claude/settings.json): the quick steps, about 1 s when all is in place
#   tools/cloud_setup.sh --warm   the environment's setup script: also downloads every dependency and compiles, so that a
#                                 session starts with warm caches (first compile about 12 s instead of over 4 minutes)
# A step that fails prints one line and never stops the session.
warm=0; [ "${1:-}" = "--warm" ] && warm=1
[ "${CLAUDE_CODE_REMOTE:-}" = "true" ] || [ "$warm" -eq 1 ] || exit 0
root=$(cd "$(dirname "$0")/.." && pwd)
prop() { sed -n "s/^$1 *= *//p" "$root/gradle.properties" | tr -d '\r'; }
gradle_home="${GRADLE_USER_HOME:-$HOME/.gradle}"
modules="$gradle_home/caches/modules-2/files-2.1"

# Pillow: the generators draw textures and check_all reruns them; same version as the Mac so PNGs match.
python3 -c 'import PIL, sys; sys.exit(PIL.__version__ != "11.3.0")' 2>/dev/null \
  || pip install -q pillow==11.3.0 >/dev/null 2>&1 || echo "cloud_setup: could not install pillow==11.3.0"

# Maven Central refuses the shared cloud addresses (429): ask Google's mirror of it first.
mkdir -p "$gradle_home/init.d" && cp "$root/tools/cloud/mirror.init.gradle" "$gradle_home/init.d/" \
  || echo "cloud_setup: could not install the Maven mirror (tools/cloud/mirror.init.gradle)"

# en_us.json and the tag files merge by key (.gitattributes).
(cd "$root" && git config merge.cemr-json.driver "python3 tools/merge_json.py %O %A %B" \
  && git config merge.cemr-manifest.driver "python3 tools/merge_json.py --manifest %O %A %B" \
  && git config merge.cemr-java.driver "git merge-file -q --theirs %A %O %B")

# Create's sources jar for tools/create_src.py (the build alone does not download it).
ver=$(prop create_version); mc=$(prop minecraft_version); name="create-$mc-$ver-sources.jar"
dir="$modules/com.simibubi.create/create-$mc/$ver/manual"
if [ ! -f "$dir/$name" ]; then
  mkdir -p "$dir" && curl -sfL -o "$dir/$name.part" "https://maven.createmod.net/com/simibubi/create/create-$mc/$ver/$name" \
    && mv "$dir/$name.part" "$dir/$name" || echo "cloud_setup: could not download $name (is maven.createmod.net allowed?)"
fi

if [ "$warm" -eq 1 ]; then
  (cd "$root" && timeout 400 ./gradlew compileJava --console=plain -q >/tmp/cloud_setup_warm.log 2>&1 && ./gradlew --stop >/dev/null 2>&1) \
    || echo "cloud_setup: the warm-up compile did not finish (log: /tmp/cloud_setup_warm.log); the first build will download the rest"
fi

# TaCZ's default gun pack, which tools/tacz/gen_rockets.py reads from run/ (a game run would extract the same files).
if [ ! -d "$root/run/tacz/tacz_default_gun" ]; then
  jar=$(find "$modules/curse.maven" -name "*-$(prop tacz_file_id).jar" 2>/dev/null | head -1)
  if [ -n "$jar" ]; then
    tmp=$(mktemp -d) && unzip -q "$jar" 'assets/tacz/custom/tacz_default_gun/*' -d "$tmp" && mkdir -p "$root/run/tacz" \
      && mv "$tmp/assets/tacz/custom/tacz_default_gun" "$root/run/tacz/" || echo "cloud_setup: could not extract TaCZ's default pack"
    rm -rf "$tmp"
  fi
fi

[ "$warm" -eq 1 ] || echo "Cloud session: follow guide/cloud.md (session branch + PR through tools/cloud_finish.sh, no worktree, no push to main)."
exit 0
