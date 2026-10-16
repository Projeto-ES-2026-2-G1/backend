Carregue a skill @verify-findings e avalie os apontamentos dos arquivos
.opencode-review/round1.md e .opencode-review/round2.md (resultados dos Rounds 1 e 2
deste run). Esses arquivos são a ÚNICA fonte de apontamentos: se algo não estiver
neles, não existe para esta análise. O diff do pull request está em
.opencode-review/diff.txt.
Se os arquivos não existirem ou estiverem vazios, responda apenas "Nada a verificar"
e emita `VERDICT: PASS`.
Assuma que cada apontamento pode ser falso: confira no código antes de concordar.
Responda com o resumo final no formato da skill: o que procede (por prioridade),
o que é falso positivo e o que não deu para verificar.
Regra do veredito: emita `VERDICT: BLOCK` somente se houver ao menos um apontamento
confirmado de bug, segurança ou perda de dados. Problemas de estilo, limpeza,
permissões, desempenho ou design não bloqueiam — liste-os como recomendação e
emita `VERDICT: PASS`.
Termine a resposta com uma última linha exatamente no formato `VERDICT: BLOCK`
ou `VERDICT: PASS`.
