Comece sua resposta com a linha `## Round 2 - ponytail-review`.
Carregue a skill @ponytail-review. O diff do pull request está em
.opencode-review/diff.txt. Leia o código ao redor, os testes e os consumidores
diretos somente para entender o contrato e o impacto da mudança.

Comece pelo PR em si: qual problema ele resolve e o que a mudança pretende
entregar. Esse objetivo é o ângulo principal da análise — avalie o PR contra o
que ele promete, não por uma lista de checagem genérica. Em seguida revise a
compatibilidade comportamental: a mudança preserva o comportamento que o módulo
promete e que seus consumidores esperam? Para cada comportamento alterado,
confira o contrato no código, documentação ou testes e procure os consumidores
diretos (chamadores, testes e configurações relevantes).

Só reporte um achado se ele for causado ou exposto pela mudança e puder ser
ancorado em uma linha alterada do diff. Contexto fora do diff serve como
evidência, não amplia o escopo. Não reporte defeitos preexistentes, estilo,
nomenclatura, limpeza ou ausência de testes por si só. Os problemas podem ser
reportados quando a própria mudança acrescenta complexidade desnecessária para o
que ela entrega — julgue relativamente ao que está sendo analisado, não por
preferência de design. Não limite a quantidade: reporte todos os problemas
distintos que satisfizerem esses critérios, sem duplicatas.

Para cada achado, informe: título e prioridade; arquivo/linha alterada; contrato
afetado e evidência; consumidor(es) afetado(s), se houver, com arquivo/linha;
cenário concreto e consequência; correção mínima. Se não houver consumidor
direto conhecido, diga isso explicitamente. Ordene do mais grave para o menos
grave. Se não houver achados, diga isso claramente.

Não acesse a rede (sem curl, websearch, webfetch ou downloads): use apenas o diff
e os arquivos do repositório. Se um julgamento depender de conhecimento externo
(ex.: versões suportadas de uma biblioteca), registre a ressalva no próprio achado
em vez de checar online. Se precisar de arquivos temporários, use .opencode-review/tmp/.
