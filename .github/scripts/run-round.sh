#!/usr/bin/env bash
# Roda um round de revisão na imagem oficial do opencode e grava num artefato.
# Uso: run-round.sh <arquivo-de-prompt> <arquivo-de-saida>
set -euo pipefail

if [ "$#" -ne 2 ]; then
  echo "uso: run-round.sh <arquivo-de-prompt> <arquivo-de-saida>" >&2
  exit 2
fi

prompt_file="$1"
output_file="$2"
mkdir -p "$(dirname "$output_file")"

docker run --rm \
  --user "$(id -u):$(id -g)" \
  -v "$GITHUB_WORKSPACE:/work" -w /work \
  -e OPENCODE_CONSOLE_TOKEN -e HOME=/work/.opencode-review/home \
  ghcr.io/anomalyco/opencode@sha256:216ad0031f35d39ac7cfe4eb056af5d33c3647f4946641735c579902ecead737 \
  run --standalone -m opencode/longcat-2.5-preview-free \
  "$(cat "$prompt_file")" > "$output_file"
