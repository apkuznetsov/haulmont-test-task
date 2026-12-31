#!/usr/bin/env bash
# Repository hygiene gates: no UTF-8 BOM, no CRLF in tracked text files,
# file ends with a newline, no trailing whitespace, no over-long lines in Java.
set -uo pipefail
cd "$(dirname "$0")/.."
fail=0

for f in $(git ls-files); do
  case "$f" in
    *.png|*.jpg|*.gif|*.jar|*.war|*.class|*.lck|testdb.script) continue ;;
  esac
  [[ -f "$f" ]] || continue

  # Windows-обёртка легально живёт с CRLF (см. .gitattributes)
  case "$f" in
    *.cmd) crlf_ok=1 ;;
    *)     crlf_ok=0 ;;
  esac

  if head -c 3 "$f" | od -An -tx1 | tr -d ' \n' | grep -q '^efbbbf'; then
    echo "BOM: $f"; fail=1
  fi
  if [[ $crlf_ok -eq 0 ]] && grep -q $'\r' "$f"; then
    echo "CRLF: $f"; fail=1
  fi
  if [[ -s "$f" && $(tail -c 1 "$f" | od -An -tx1 | tr -d ' \n') != "0a" ]]; then
    echo "нет перевода строки в конце: $f"; fail=1
  fi
  if grep -qE ' +$' "$f"; then
    echo "хвостовые пробелы: $f"; fail=1
  fi
done

LONG=$(grep -rEn '.{141,}' --include='*.java' src || true)
if [[ -n "$LONG" ]]; then
  echo "строки длиннее 140 символов:"; echo "$LONG" | head -5; fail=1
fi

if git ls-files -s | grep -E '(^|/)mvnw$|scripts/.*\.sh$' | grep -q '^100644'; then
  echo "нет бита +x в индексе у скрипта"; fail=1
fi

[[ $fail -eq 0 ]] && echo "check-style: PASS" || echo "check-style: FAIL"
exit $fail
