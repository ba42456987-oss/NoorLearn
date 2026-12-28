#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -d out $(find src -name "*.java")
echo "Compiled. Starting NoorLearn on http://localhost:8080"
java -cp out noorlearn.web.MainServer 8080
