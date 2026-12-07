#!/usr/bin/env bash
# Run with Gradle 8.9 installed. CI doesn't need a wrapper; it uses setup-gradle.
set -euo pipefail
cd "$(dirname "$0")/.."
gradle wrapper --gradle-version 8.9 --distribution-type bin
