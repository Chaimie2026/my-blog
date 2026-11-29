#!/usr/bin/env bash
cd "$(dirname "$0")"
if ! command -v java >/dev/null 2>&1; then
  echo "Chaimie Launcher requires Java 17 or newer."
  echo "The installer does not bundle a Java runtime: https://adoptium.net/temurin/releases/?version=17"
  exit 1
fi
java -jar ChaimieDesktop.jar
