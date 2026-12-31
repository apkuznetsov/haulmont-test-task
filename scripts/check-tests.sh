#!/usr/bin/env bash
# Gate: a green build with zero executed tests is not a check.
# Usage: bash scripts/check-tests.sh [surefire-output-file]; default: reads stdin.
set -euo pipefail

LOG="${1:-}"
if [[ -n "$LOG" ]]; then
  OUTPUT=$(cat "$LOG")
else
  OUTPUT=$(cat)
fi

LINE=$(printf '%s\n' "$OUTPUT" | grep -E 'Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$' | tail -1 || true)
if [[ -z "$LINE" ]]; then
  echo "check-tests: FAIL — нет строки итога surefire ('Tests run: ...')" >&2
  exit 1
fi

RUN=$(printf '%s' "$LINE" | sed -E 's/.*Tests run: ([0-9]+).*/\1/')
FAILED=$(printf '%s' "$LINE" | sed -E 's/.*Failures: ([0-9]+).*/\1/')
ERRORED=$(printf '%s' "$LINE" | sed -E 's/.*Errors: ([0-9]+).*/\1/')
MINIMUM=${MIN_TESTS:-18}

echo "check-tests: $LINE (минимум выполненных: $MINIMUM)"
if (( RUN < MINIMUM )); then
  echo "check-tests: FAIL — выполнено меньше тестов, чем ожидает план" >&2
  exit 1
fi
if (( FAILED > 0 || ERRORED > 0 )); then
  echo "check-tests: FAIL — есть провалы" >&2
  exit 1
fi
echo "check-tests: PASS"
