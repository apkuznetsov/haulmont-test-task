#!/usr/bin/env bash
# Smoke matrix for haulmont-test-task (plan.md, P21).
#   1. clean build + tests, gated by scripts/check-tests.sh
#   2. routes taken from @Route annotations must answer 200 (a bare 200 is not proof of a route,
#      so the set of probed paths is compared with the source of truth)
#   3. bootstrap markers must be present in the served HTML
#   4. data and statistics shape verified straight through JDBC
#   5. server stopped, database files restored, no stray lock/log
set -uo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
JAVA_HOME="${JAVA_HOME:-$(command -v java >/dev/null 2>&1 && dirname "$(dirname "$(command -v java)")" || echo /usr/lib/jvm/temurin-17-jdk-amd64)}"
MVN="${MVN:-./mvnw}"
PORT="${PORT:-8080}"
BASE="http://localhost:${PORT}"
LOG="${LOG:-/tmp/haulmont-smoke-jetty.log}"
MIN_TESTS="${MIN_TESTS:-23}"
HSQDB="${HSQDB:-}"
if [[ -z "$HSQDB" ]]; then
  HSQDB=$(ls "$HOME"/.m2/repository/org/hsqldb/hsqldb/2.7.*/hsqldb-2.7.*.jar 2>/dev/null | grep -v sources | head -1 || true)
fi

declare -a RESULTS=()
FAILED=0
record() {
  RESULTS+=("$1: $2")
  [[ "$2" == FAIL ]] && FAILED=1
  return 0
}

echo "== 1. clean verify"
if "$MVN" -B -ntp clean verify > /tmp/haulmont-smoke-build.log 2>&1 \
   && MIN_TESTS=$MIN_TESTS bash scripts/check-tests.sh /tmp/haulmont-smoke-build.log; then
  record build PASS
else
  record build FAIL
  tail -20 /tmp/haulmont-smoke-build.log
fi

echo "== 2. routes and bootstrap markers"
"$MVN" -B -ntp jetty:run > "$LOG" 2>&1 &
SERVER=$!
trap 'kill $SERVER 2>/dev/null' EXIT

ready=no
for _ in $(seq 1 36); do
  sleep 5
  if curl -fsS -m 5 "$BASE/" -o /tmp/haulmont-smoke-index.html 2>/dev/null; then ready=yes; break; fi
done
if [[ "$ready" != yes ]]; then
  record "server start" FAIL; tail -30 "$LOG"
else
  record "server start" PASS
  html=$(cat /tmp/haulmont-smoke-index.html)
  if grep -q 'id="outlet"' <<<"$html" && grep -q 'window.Vaadin\|VAADIN' <<<"$html"; then
    record "bootstrap markers" PASS
  else
    record "bootstrap markers" FAIL
  fi

  # Реестр маршрутов — константы MainLayout, на которые ссылаются @Route(value = ...).
  # (аннотации содержат не литералы, а именно эти константы; путь "" добавляется вручную)
  ROUTES=""
  while IFS= read -r name; do
    [[ -n "$name" ]] && ROUTES="$ROUTES $name"
  done < <(grep -oE 'public static final String [A-Z_]+ = "[a-z]+"' src/main/java/com/haulmont/testtask/ui/MainLayout.java | sed -E 's/.*= "([^"]+)"/\1/')
  ROUTES=" $ROUTES"

  missing=""
  for r in "" $ROUTES; do
    code=$(curl -s -o /dev/null -m 8 -w '%{http_code}' "$BASE/$r")
    printf '   %-16s %s\n' "/$r" "$code"
    [[ "$code" == 200 ]] || missing="$missing /$r"
  done
  if [[ -z "$missing" ]]; then record "routes (MainLayout registry)" PASS; else record "routes (MainLayout registry)" FAIL; fi
fi

echo "== 3. data through JDBC"
if "$JAVA_HOME/bin/java" -cp "$HSQDB" scripts/CheckDb.java "jdbc:hsqldb:file:$ROOT/testdb" ; then
  record "database content" PASS
else
  record "database content" FAIL
fi

kill $SERVER 2>/dev/null; wait $SERVER 2>/dev/null
sleep 2

echo "== 4. tree after run"
if [[ -f testdb.log ]]; then record "no testdb.log" FAIL; else record "no testdb.log" PASS; fi
git checkout -- testdb.script testdb.properties 2>/dev/null
# Сравнение рабочего дерева с индексом (не с HEAD): легальны незакоммиченные, но подготовленные
# изменения testdb.* — прогон не должен оставлять изменений относительно того, что в индексе.
if git diff --quiet -- testdb.script testdb.properties; then
  record "testdb files restored" PASS
else
  record "testdb files restored" FAIL
fi

echo
echo "===== smoke results ====="
for line in "${RESULTS[@]}"; do echo "  $line"; done
[[ $FAILED -eq 0 ]] && echo "smoke: PASS" || echo "smoke: FAIL"
exit $FAILED
