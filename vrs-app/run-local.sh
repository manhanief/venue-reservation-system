#!/bin/bash
# Build the WAR and run it in a private Tomcat 10.1 on http://localhost:8088/vrs/  (macOS / Linux)
#   ./run-local.sh          build + (re)deploy + start Tomcat
#   ./run-local.sh stop     stop Tomcat
# Needs: Maven, Tomcat 10.1 (CATALINA_HOME, default = Homebrew tomcat@10), Oracle with schema.sql + seed.sql loaded.
set -e
cd "$(dirname "$0")"
CATALINA_HOME="${CATALINA_HOME:-/opt/homebrew/opt/tomcat@10/libexec}"
export CATALINA_BASE="$PWD/.tomcat"
PORT="${PORT:-8088}"

if [ "$1" = "stop" ]; then
  "$CATALINA_HOME/bin/catalina.sh" stop
  exit 0
fi

if [ ! -d "$CATALINA_BASE/conf" ]; then
  mkdir -p "$CATALINA_BASE"/{conf,logs,temp,webapps,work}
  # -L copies the real files (Homebrew's conf folder is a symlink); Tomcat's own config is never edited
  cp -RL "$CATALINA_HOME/conf/." "$CATALINA_BASE/conf/"
  sed -i.bak -e "s/port=\"8080\"/port=\"$PORT\"/" -e 's/port="8005"/port="8015"/' "$CATALINA_BASE/conf/server.xml"
fi

# Only one build at a time: a second run (another terminal, or VS Code) would delete target/ while
# this one is copying into it ("Could not copy webapp sources"). Wait for the other build instead.
LOCK="$PWD/.build.lock"
while [ -f "$LOCK" ] && kill -0 "$(cat "$LOCK" 2>/dev/null)" 2>/dev/null; do
  echo "Another build is running. Waiting for it to finish..."
  sleep 3
done
echo $$ > "$LOCK"
trap 'rm -f "$LOCK"' EXIT

echo "Building the app..."
if ! mvn -q -B clean package; then
  echo "Build failed once (a file may have been busy). Trying again..."
  sleep 3
  mvn -q -B clean package
fi
# The .war stores every file with a fixed 1980 date, so Tomcat could keep old compiled JSPs and serve
# yesterday's pages. Stop Tomcat, remove the unpacked app and the compiled-JSP cache, then deploy fresh.
if curl -s -o /dev/null "http://localhost:$PORT/"; then
  "$CATALINA_HOME/bin/catalina.sh" stop 10 -force >/dev/null 2>&1
fi
rm -rf "$CATALINA_BASE/webapps/vrs" "$CATALINA_BASE/webapps/vrs.war" "$CATALINA_BASE/work/Catalina/localhost/vrs"
cp target/vrs.war "$CATALINA_BASE/webapps/vrs.war"
"$CATALINA_HOME/bin/catalina.sh" start
echo "Open http://localhost:$PORT/vrs/   (logs: .tomcat/logs/catalina.*.log)"
