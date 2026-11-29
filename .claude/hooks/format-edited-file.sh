#!/usr/bin/env bash
# Formats a Java file after an agent edits it.
set -euo pipefail

edited_file=$(jq -r '.tool_input.file_path // empty')
[ -n "$edited_file" ] && [ -f "$edited_file" ] || exit 0

cd "$CLAUDE_PROJECT_DIR"
case "$edited_file" in
  *.java) java-format/format-java.sh "$edited_file" ;;
  *) ;;
esac
