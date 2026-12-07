#!/usr/bin/env bash
# Standalone smoke test: deliberately stubs only the Serializable annotation.
# Full tests (including actual dependency resolution) run with Gradle in CI.
set -euo pipefail
cd "$(dirname "$0")/.."
D=$(mktemp -d); trap 'rm -rf "$D"' EXIT
printf 'package kotlinx.serialization\nannotation class Serializable\n' > "$D/Serializable.kt"
kotlinc "$D/Serializable.kt" app/src/main/java/es/comanda/app/domain/Models.kt tools/Smoke.kt -include-runtime -d "$D/smoke.jar"
java -Dfile.encoding=UTF-8 -jar "$D/smoke.jar"
