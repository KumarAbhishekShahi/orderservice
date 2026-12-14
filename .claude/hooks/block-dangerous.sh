#!/usr/bin/env bash
# PreToolUse hook for the Bash tool.
# Receives the tool call as JSON on stdin. Exit 2 = block, stderr is shown to Claude.
# Rules in CLAUDE.md are advice; this hook is enforcement.
input="$(cat)"

deny() {
  echo "BLOCKED by .claude/hooks/block-dangerous.sh: $1" >&2
  exit 2
}

echo "$input" | grep -Eq 'git push .*(--force|-f( |"|$))'                    && deny "force push is not allowed"
echo "$input" | grep -Eq 'rm +-[a-zA-Z]*[rR][a-zA-Z]* +(/|~|\.\.?|\*)( |"|\\|$)' && deny "recursive delete of a broad path"
echo "$input" | grep -Eiq 'drop +(table|database|schema)'                    && deny "destructive SQL"
echo "$input" | grep -Eiq 'flyway:?[ :]clean'                                && deny "flyway clean wipes the database"
echo "$input" | grep -Eq '(curl|wget)[^|]*\|[ ]*(sh|bash)'                    && deny "piping downloads into a shell"
echo "$input" | grep -Eq 'kubectl.*(--context[= ]+[^ "]*prod|-n[ =]+[^ "]*prod|--namespace[= ]+[^ "]*prod)' \
                                                                              && deny "production cluster access is human-only"
echo "$input" | grep -Eq 'deploy\.sh +prod'                                   && deny "production deploys are human-only"
exit 0
