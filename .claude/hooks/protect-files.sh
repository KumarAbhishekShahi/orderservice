#!/usr/bin/env bash
# PreToolUse hook for Edit/Write. Exit 2 = block.
#  - secrets and env files are never touched
#  - Flyway migrations already committed to git are immutable (add a new version instead)
input="$(cat)"
path="$(echo "$input" | sed -n 's/.*"file_path"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p' | head -1)"
[ -z "$path" ] && exit 0

deny() {
  echo "BLOCKED by .claude/hooks/protect-files.sh: $1" >&2
  exit 2
}

case "$path" in
  *.env|*/.env.*|*.pem|*.key|*/secrets/*) deny "$path is a secrets/env file" ;;
esac

if echo "$path" | grep -Eq 'db/migration/V[0-9]+__.*\.sql$'; then
  cd "${CLAUDE_PROJECT_DIR:-.}" 2>/dev/null || exit 0
  if git ls-files --error-unmatch "$path" >/dev/null 2>&1; then
    deny "$path is a committed Flyway migration. Create the next version (V<n+1>__...) instead of editing it."
  fi
fi
exit 0
