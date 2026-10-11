#!/usr/bin/env python3
"""Falha quando o veredito da revisão é BLOCK.

Lê o texto de um artefato de revisão (ex.: .opencode-review/round3.md) e
procura o ÚLTIMO veredito "VERDICT: BLOCK" ou "VERDICT: PASS" do texto.
"""
import re
import sys

VERDICT = re.compile(r"VERDICT:\s*(BLOCK|PASS)")


def main() -> int:
    if len(sys.argv) != 2:
        print("uso: review-verdict.py <arquivo-de-texto>")
        return 2

    with open(sys.argv[1]) as f:
        text = f.read()

    verdict = "NONE"
    for match in VERDICT.finditer(text):
        verdict = match.group(1)

    print(f"Veredito: {verdict}")
    if verdict == "BLOCK":
        print("::error::Apontamentos graves confirmados pela revisão. Corrija antes do merge.")
        return 1
    # Decisão: veredito ausente (NONE) passa (fail-open) para não travar o
    # merge por uma derrapada de formato do LLM.
    if verdict == "NONE":
        print("::warning::Nenhum veredito encontrado no artefato.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
