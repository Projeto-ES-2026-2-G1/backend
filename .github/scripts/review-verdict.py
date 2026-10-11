#!/usr/bin/env python3
"""Falha quando o veredito da revisão é BLOCK.

Lê o texto de um artefato de revisão (ex.: .opencode-review/round3.md) e
considera apenas a ÚLTIMA linha não vazia do arquivo, que deve ter o formato
exato `VERDICT: BLOCK` ou `VERDICT: PASS`. Menções a VERDICT no meio do texto
não contam como veredito.
"""
import os
import re
import sys

VERDICT_LINE = re.compile(r"VERDICT: (BLOCK|PASS)")


def main() -> int:
    if len(sys.argv) != 2:
        print("uso: review-verdict.py <arquivo-de-texto>")
        return 2

    path = sys.argv[1]
    if not os.path.exists(path):
        print(f"::error::Arquivo não encontrado: {path}")
        return 2

    with open(path) as f:
        text = f.read()

    lines = [line.strip() for line in text.splitlines() if line.strip()]
    verdict = "NONE"
    if lines:
        match = VERDICT_LINE.fullmatch(lines[-1])
        if match:
            verdict = match.group(1)

    print(f"Veredito: {verdict}")
    if verdict == "BLOCK":
        print("::error::Apontamentos graves confirmados pela revisão. Corrija antes do merge.")
        return 1
    # Decisão: veredito ausente (NONE) passa (fail-open) para não travar o
    # merge por uma derrapada de formato do LLM.
    if verdict == "NONE":
        print("::warning::Nenhum veredito encontrado na última linha do artefato.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
