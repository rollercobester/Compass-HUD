#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

catalog="$ROOT/launch/versions.properties"

usage() {
	cat <<EOF
Usage: ./launch.sh <fabric|quilt|forge|neoforge> <version> [--no-build]
       ./launch.sh --list

Builds the jar for that Minecraft version, then launches the game with it. Each version keeps
its own game directory under launch/<loader>/runs/ (launch/legacy-forge/runs/ for
Forge up to 1.20.4).

Examples:
  ./launch.sh forge 1.8.9
  ./launch.sh fabric 1.21.4
  ./launch.sh neoforge 26.4 --no-build
EOF
}

list_versions() {
	printf '%-10s %-6s %-22s %s\n' VERSION JAVA FORGE NEOFORGE
	awk -F= '
		$1 ~ /^[0-9]/ {
			split($2, bits, "|")
			printf "%-10s %-6s %-22s %s\n", $1, bits[1], bits[2], bits[3]
		}
	' "$catalog"
	printf '\nFabric and Quilt launch every version from 1.14 on, with Mod Menu\n(except Quilt on 1.14, which cannot load it).\n'
}

gradle_path() {
	if command -v cygpath >/dev/null 2>&1; then
		cygpath -m "$1"
	else
		printf '%s\n' "$1"
	fi
}

property() {
	awk -F= -v key="$1" '$1 == key { print $2; exit }' "$ROOT/gradle.properties"
}

loader=""
version=""
no_build=0

for arg in "$@"; do
	case "$arg" in
		--list) list_versions; exit 0 ;;
		--help|-h) usage; exit 0 ;;
		--no-build) no_build=1 ;;
		fabric|quilt|forge|neoforge) loader="$arg" ;;
		*) version="$arg" ;;
	esac
done

if [[ -z "$loader" || -z "$version" ]]; then
	usage >&2
	exit 1
fi

entry=$(awk -F= -v v="$version" '$1 == v { print $2 }' "$catalog")
if [[ -z "$entry" ]]; then
	echo "No launch data for Minecraft $version. Add it to launch/versions.properties or pick one of:" >&2
	list_versions >&2
	exit 1
fi
IFS='|' read -r _java forge_version neoforge_version _mod_menu <<<"$entry"

launch_dir="$ROOT/launch/$loader"
task=runClient
case "$loader" in
	fabric|quilt)
		task=runGame
		if [[ "$version" =~ ^1\.([0-9]+) ]] && ((BASH_REMATCH[1] < 14)); then
			echo "Fabric starts at 1.14." >&2
			exit 1
		fi
		;;
	forge)
		if [[ "$forge_version" == "-" ]]; then
			echo "Forge $version cannot be launched here. See launch/versions.properties." >&2
			exit 1
		fi
		# ForgeGradle 7 only covers the versions that run on Mojang's names.
		if [[ "$version" =~ ^1\.([0-9]+)(\.([0-9]+))? ]] &&
			((BASH_REMATCH[1] < 20 || (BASH_REMATCH[1] == 20 && ${BASH_REMATCH[3]:-0} < 5))); then
			launch_dir="$ROOT/launch/legacy-forge"
		fi
		;;
	neoforge)
		if [[ "$neoforge_version" == "-" ]]; then
			echo "NeoForge never published $version." >&2
			exit 1
		fi
		# ModDevGradle cannot launch NeoForge's first version.
		if [[ "$version" == "1.20.2" ]]; then
			launch_dir="$ROOT/launch/legacy-forge"
		fi
		;;
esac

# The newest jar that does not start after this version.
first=""
last=""
while IFS='=' read -r jar_first jar_last; do
	if [[ "$jar_first" =~ ^[0-9] && "$(printf '%s\n' "$jar_first" "$version" | sort -V | head -n 1)" == "$jar_first" ]]; then
		first="$jar_first"
		last="$jar_last"
	fi
done < <(tr -d '\r' <"$ROOT/gradle/jars.properties")

if [[ "$no_build" -eq 0 ]]; then
	./gradlew "jar_$first"
fi

range="$first"
if [[ "$last" != "$first" ]]; then
	range="$first-$last"
fi
jar="$ROOT/build/libs/$(property archives_base_name)-v$(property mod_version)+mc$range.jar"
if [[ ! -f "$jar" ]]; then
	echo "$jar does not exist. Run without --no-build." >&2
	exit 1
fi

echo "Launching $loader $version with $(basename "$jar")"
run_args=(-p "$(gradle_path "$launch_dir")" "$task" "-Pmc=$version" "-Ploader=$loader" "-PmodJar=$(gradle_path "$jar")")

# Forge's launcher downloads the game assets itself and stops at the first file
# that fails, for example when Mojang's server closes the connection (HTTP/2
# GOAWAY). Files it already fetched stay cached, so a retry picks up where it
# stopped. Only that failure is retried; a crash in the game is not.
max_attempts=5
log=$(mktemp)
trap 'rm -f "$log"' EXIT
for ((attempt = 1; ; attempt++)); do
	set +e
	./gradlew "${run_args[@]}" 2>&1 | tee "$log"
	status=${PIPESTATUS[0]}
	set -e
	if [[ $status -eq 0 ]] || ! grep -q 'launcher\.DownloadAssets' "$log" || ((attempt >= max_attempts)); then
		exit "$status"
	fi
	echo "Asset download failed (attempt $attempt of $max_attempts). Retrying; downloaded assets are kept." >&2
done
