#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
JAVA="${JAVA_HOME:-}/bin/java"
if [[ ! -x "$JAVA" ]]; then JAVA="$(command -v java)"; fi
JFX="${JAVAFX_PATH:-/usr/share/openjfx/lib}"
exec "$JAVA" --module-path "$JFX" --add-modules javafx.controls -cp "$ROOT/bin:$ROOT/lib/ojdbc11.jar" Main
