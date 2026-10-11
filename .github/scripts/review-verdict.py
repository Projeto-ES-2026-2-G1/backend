#!/usr/bin/env python3
"""Falha quando o veredito da revisão é BLOCK.

Lê o JSON de comentários do PR (API /issues/{n}/comments) e procura o
último comentário de um bot de revisão (github-actions[bot] ou
opencode-agent[bot]) contendo um veredito "VERDICT: BLOCK" ou
"VERDICT: PASS".
"""
import json
import sys


def main() -> int:
    if len(sys.argv) != 2:
        print("uso: review-verdict.py <arquivo-de-comentarios.json>")
        return 2

    comments = json.load(open(sys.argv[1]))

    verdict = "NONE"
    for comment in reversed(comments):
        login = (comment.get("user") or {}).get("login", "")
        body = comment.get("body") or ""
        if login in ("github-actions[bot]", "opencode-agent[bot]") and "VERDICT:" in body:
            verdict = "BLOCK" if "VERDICT: BLOCK" in body else "PASS"
            break

    print(f"Veredito: {verdict}")
    if verdict == "BLOCK":
        print("::error::Apontamentos confirmados pela revisão. Corrija antes do merge.")
        return 1
    # Decisão: veredito ausente (NONE) passa (fail-open) para não travar o
    # merge por uma derrapada de formato do LLM.
    if verdict == "NONE":
        print("::warning::Nenhum veredito encontrado nos comentários do bot.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
