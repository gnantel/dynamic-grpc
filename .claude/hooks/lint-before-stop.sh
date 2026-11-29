#!/usr/bin/env bash
# Runs the standard lint command before an agent finishes its turn.
set -uo pipefail

already_retrying=$(jq -r '.stop_hook_active // false') || exit 1
[ "$already_retrying" = "true" ] && exit 0

cd "$CLAUDE_PROJECT_DIR"
[ -f justfile ] || exit 0
just lint >&2 || exit 2
