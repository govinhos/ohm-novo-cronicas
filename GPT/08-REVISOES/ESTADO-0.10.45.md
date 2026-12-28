# Estado da 0.10.45-claude

Orientação [064](../09-DECISOES-APROVADAS/064/README.md). Ramo `claude/project-thread-96cvam`. Contém a 0.10.44.

- **Compilada:** sim, na 2ª, autorizada por cartão só para esta versão. SHA-256 `0cbb9e8d8eaaa8674c68ffc6a3461703bb2f59e3930fb38ff9ba2e90c9ea49b7`.
- **Instalada:** não.
- **Observada em jogo:** não. Código revisado por leitura. Os efeitos, a arena e a entrada foram vistos só na prévia fora do jogo.

## Novo
- Guarda segurada tira parte do dano no jogo inteiro. Rajadas que se seguram inteiras.
- Ezran: entrada longa, arena que muda de elemento e ataca, mais vida, trocas mais lentas, 35 receitas de efeito novas.

## Limites
- O retorno do criador sobre efeitos foi jogando a 0.10.41, antes de qualquer receita.
- A troca da arena mexe em milhares de blocos em meio segundo; o custo só se mede em jogo.
- Reino só existe na sala do Ezran. Lutar fora da Arena de testes ainda não existe para ele.
- Quem começa pela segunda fase não vê a entrada; a arena se veste no primeiro instante.

## Observar
Entrada inteira e a repetição curta; quadros por segundo quando a arena troca; se as setas da rajada bastam para virar a guarda; quanto se perde com a guarda erguida; se sete golpes por elemento cansam; se o fogo do cenário confunde com o que fere.
