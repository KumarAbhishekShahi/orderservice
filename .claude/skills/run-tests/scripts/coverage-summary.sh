#!/usr/bin/env bash
# Prints line coverage per class and in total from the JaCoCo CSV.
# Usage: bash .claude/skills/run-tests/scripts/coverage-summary.sh [path/to/jacoco.csv]
set -euo pipefail
csv="${1:-target/site/jacoco/jacoco.csv}"
[ -f "$csv" ] || { echo "No $csv found. Run: mvn -B verify" >&2; exit 1; }
awk -F, 'NR>1 {
  missed=$8; covered=$9; total=missed+covered
  tm+=missed; tc+=covered
  pct=(total==0)?100:100*covered/total
  printf "%-50s lines %3d/%-3d  %5.1f%%\n", $2"."$3, covered, total, pct
}
END {
  total=tm+tc
  printf "%-50s lines %3d/%-3d  %5.1f%%\n", "TOTAL", tc, total, (total==0)?100:100*tc/total
}' "$csv"
