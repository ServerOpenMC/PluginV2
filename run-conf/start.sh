#!/bin/sh
cd "$(dirname "$0")/.." || exit 1
exec ./gradlew runServer --console=plain > run/restart.log 2>&1