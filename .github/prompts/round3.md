Carregue a skill @verify-findings e avalie os apontamentos em
.opencode-review/round2.md, resultado da revisão comportamental. Esse arquivo é a
ÚNICA fonte de apontamentos: não crie achados novos. O diff do pull request está
em .opencode-review/diff.txt.
Se o arquivo não existir ou estiver vazio, informe que a revisão não pôde ser
verificada e não emita um veredito válido; o gate do CI deve falhar nesse caso.
Assuma que cada apontamento pode ser falso: confira no código antes de concordar.
Confirme que cada achado se ancora em uma linha alterada e foi causado ou exposto
pela mudança. Use o contexto do módulo e os consumidores diretos para verificar o
contrato alegado; descarte problemas preexistentes, não relacionados ou apenas
cosméticos. Não limite a quantidade de achados confirmados.
Não acesse a rede (sem curl, websearch, webfetch ou downloads): a verificação é
apenas contra o diff e o código do repositório. Se um apontamento exigir
conhecimento externo para confirmar ou refutar (ex.: compatibilidade de versões
de bibliotecas), liste-o como "não verificável" em vez de checar online.
Responda com o resumo final no formato da skill: o que procede (por prioridade),
o que é falso positivo e o que não deu para verificar.
Regra do veredito: emita `VERDICT: BLOCK` somente se houver ao menos um achado
confirmado, relacionado à mudança, de bug comportamental, segurança ou perda de
dados. Outros achados confirmados e relacionados à mudança entram no comentário 
no veredito. Desempenho só bloqueia quando a mudança causa uma falha
comportamental no uso esperado; estilo, limpeza, design e over-engineering não
bloqueiam.
Termine a resposta com uma última linha exatamente no formato `VERDICT: BLOCK`
ou `VERDICT: PASS`.
Não escreva nada depois dessa linha.
