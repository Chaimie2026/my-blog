#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
rm -rf build/classes
mkdir -p build/classes

javac -encoding UTF-8 -d build/classes \
  $(find src -name '*.java')

cp -R src/resources/. build/classes/
cp VERSION build/classes/version.txt

jar --create --file build/ChaimieDesktop.jar \
  --main-class com.chaimie.desktop.ChaimieDesktopApp \
  -C build/classes .

echo "Built build/ChaimieDesktop.jar"
