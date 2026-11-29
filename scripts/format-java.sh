#!/usr/bin/env bash
# Formats Java files without Maven startup using the pinned formatter.
set -euo pipefail

project_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
pom="$project_root/dynamic-grpc-parent/pom.xml"

main() {
  local version base_url formatter
  version=$(read_setting prince-of-space.version)
  base_url="https://repo1.maven.org/maven2/io/github/agustafson/princeofspace/prince-of-space-cli/$version"
  formatter="${XDG_CACHE_HOME:-$HOME/.cache}/prince-of-space/$version/prince-of-space-cli.jar"
  [ -f "$formatter" ] || download_formatter "$base_url/prince-of-space-cli-$version.jar" "$formatter"
  [ "$#" -eq 0 ] || format_files "$formatter" "$@"
}

read_setting() {
  local setting=$1
  sed -n "s:.*<$setting>\\([^<]*\\)</$setting>.*:\\1:p" "$pom" | head -1
}

download_formatter() {
  local url=$1 target=$2 temporary_download
  temporary_download=$(mktemp)
  curl -fsSL "$url" -o "$temporary_download"
  [ "$(sha256_of "$temporary_download")" = "$(curl -fsSL "$url.sha256")" ] || { echo "Checksum mismatch for $url" >&2; exit 1; }
  mkdir -p "$(dirname "$target")"
  mv "$temporary_download" "$target"
}

sha256_of() {
  if command -v sha256sum >/dev/null; then sha256sum "$1" | cut -d' ' -f1; else shasum -a 256 "$1" | cut -d' ' -f1; fi
}

format_files() {
  local formatter=$1
  shift
  local -a options=(
    --indent-style "$(read_setting indentStyle)"
    --indent-size "$(read_setting indentSize)"
    --line-length "$(read_setting lineLength)"
    --wrap-style "$(read_setting wrapStyle)"
    --java-version "$(read_setting javaLanguageLevel)"
  )
  # The 2.3.1 CLI negates this boolean; this maps Spotless's true setting to identical output.
  if [ "$(read_setting closingParenOnNewLine)" = true ]; then
    options+=(--no-closing-paren-on-new-line)
  else
    options+=(--closing-paren-on-new-line)
  fi
  [ "$(read_setting trailingCommas)" = true ] && options+=(--trailing-commas)
  java -jar "$formatter" "${options[@]}" "$@"
}

main "$@"
