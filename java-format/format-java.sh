#!/usr/bin/env bash
# Formats selected Java files through the repository's Spotless configuration.
set -euo pipefail

project_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
pom="$project_root/dynamic-grpc-parent/pom.xml"

main() {
  [ "$#" -gt 0 ] || exit 0

  local patterns
  patterns=$(file_patterns "$@")
  cd "$project_root"
  mvn -B -q -f "$pom" -DspotlessFiles="$patterns" spotless:apply
}

file_patterns() {
  local file absolute
  local -a patterns=()
  for file in "$@"; do
    absolute="$(cd "$(dirname "$file")" && pwd)/$(basename "$file")"
    patterns+=("\\Q$absolute\\E")
  done
  local IFS=,
  echo "${patterns[*]}"
}

main "$@"
