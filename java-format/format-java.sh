#!/usr/bin/env bash
# Formats Java files using the repository's pinned IntelliJ code style.
set -euo pipefail

project_root=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
style="$project_root/java-format/intellij-java-style.xml"
version_file="$project_root/java-format/formatter-version"

main() {
  local check=false
  if [ "${1:-}" = --check ]; then
    check=true
    shift
  fi
  [ "$#" -gt 0 ] || exit 0

  local version formatter
  version=$(read_formatter_version)
  formatter=$(formatter_path "$version")
  [ -f "$formatter" ] || download_formatter "$version" "$formatter"

  if [ "$#" -eq 1 ] && [ -d "$1" ]; then
    run_formatter "$formatter" "$check" "$1"
  else
    format_selected_files "$formatter" "$check" "$@"
  fi
}

read_formatter_version() {
  cat "$version_file"
}

formatter_path() {
  local version=$1
  echo "${XDG_CACHE_HOME:-$HOME/.cache}/intellij-code-formatter/$version/intellij-code-formatter.jar"
}

download_formatter() {
  local version=$1 target=$2
  local base_url="https://repo1.maven.org/maven2/org/icij/intellij-code-formatter/$version"
  local url="$base_url/intellij-code-formatter-$version.jar"
  local temporary_download
  temporary_download=$(download_to_temporary_file "$url")
  verify_checksum "$url" "$temporary_download"
  install_formatter "$temporary_download" "$target"
}

download_to_temporary_file() {
  local url=$1
  local temporary_download
  temporary_download=$(mktemp)
  curl -fsSL "$url" -o "$temporary_download"
  echo "$temporary_download"
}

verify_checksum() {
  local url=$1 temporary_download=$2
  [ "$(sha256_of "$temporary_download")" = "$(curl -fsSL "$url.sha256")" ] || {
    echo "Checksum mismatch for $url" >&2
    rm -f "$temporary_download"
    exit 1
  }
}

sha256_of() {
  if command -v sha256sum >/dev/null; then
    sha256sum "$1" | cut -d' ' -f1
  else
    shasum -a 256 "$1" | cut -d' ' -f1
  fi
}

install_formatter() {
  local temporary_download=$1 target=$2
  mkdir -p "$(dirname "$target")"
  mv "$temporary_download" "$target"
}

run_formatter() {
  local formatter=$1 check=$2 directory=$3
  local -a arguments=(--style "$style")
  [ "$check" = true ] && arguments+=(--check)
  java -jar "$formatter" "${arguments[@]}" "$directory"
}

format_selected_files() {
  local formatter=$1 check=$2
  shift 2
  local temporary_directory
  temporary_directory=$(mktemp -d)
  trap "rm -rf '$temporary_directory'" EXIT

  stage_files "$temporary_directory" "$@"
  run_formatter "$formatter" "$check" "$temporary_directory"
  [ "$check" = true ] || restore_formatted_files "$temporary_directory" "$@"
}

stage_files() {
  local temporary_directory=$1
  shift
  local file project_relative_path
  for file in "$@"; do
    project_relative_path=$(project_relative_path "$file")
    mkdir -p "$temporary_directory/$(dirname "$project_relative_path")"
    cp "$file" "$temporary_directory/$project_relative_path"
  done
}

project_relative_path() {
  local file=$1
  local absolute
  absolute="$(cd "$(dirname "$file")" && pwd)/$(basename "$file")"
  case "$absolute" in
    "$project_root"/*) echo "${absolute#"$project_root/"}" ;;
    *) echo "Java file is outside the repository: $file" >&2; return 1 ;;
  esac
}

restore_formatted_files() {
  local temporary_directory=$1
  shift
  local file project_relative_path
  for file in "$@"; do
    project_relative_path=$(project_relative_path "$file")
    cp "$temporary_directory/$project_relative_path" "$file"
  done
}

main "$@"
