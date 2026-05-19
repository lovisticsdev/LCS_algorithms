#!/usr/bin/env bash
set -euo pipefail

INPUT_PATH="${1:-input}"
OUTPUT_PATH="${2:-output}"
BRUTE_FORCE_LIMIT="${3:-35}"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

mkdir -p "$ROOT_DIR/bin" "$ROOT_DIR/$OUTPUT_PATH"
cd "$ROOT_DIR"

javac -d bin src/*.java
java -cp bin LCS --input "$INPUT_PATH" --output "$OUTPUT_PATH" --brute-force-limit "$BRUTE_FORCE_LIMIT"
