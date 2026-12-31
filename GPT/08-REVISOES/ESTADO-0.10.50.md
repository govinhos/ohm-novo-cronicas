# Estado da 0.10.50-claude

Orientação [068](../09-DECISOES-APROVADAS/068/README.md). Ramo `claude/project-thread-96cvam`. Contém a 0.10.49.

- **Compilada:** sim, na 1ª. SHA-256 `06b920d80e03a1f6b93e87523a6cf4a79c8430a7c0eb2d431154f199edd48bca`.
- **Instalada:** não.
- **Observada em jogo:** não. Código revisado por leitura. Entrada, golpes novos e modelo foram vistos só na prévia fora do jogo.

## Reutilização
- `Ezran.hush` e `Ezran.stream`: chefe que só nasce quando o jogador se aproxima.
- `Cue.Source.vivid()`: qualquer chefe pode usar os avisos cheios.
- `Vigor.guarding()`: a regra da guarda na esquiva, uma só para todos os golpes.
- `tools/vfx/confere.py`: confere as receitas de efeito contra o leitor do jogo.
- Textos da 0.10.45 e da 0.10.47 agora entram por `tools/gen_lang.py`. Antes, gerar o idioma apagava os dois; três dicas de defesa e a do guia já tinham sumido e voltaram.

## Limites
- A guarda durante a esquiva depende de o Epic Fight aceitar a técnica no meio da animação; isso só se confirma em jogo.
- Os avisos cheios estão só no Ezran.
- A prévia exagera o brilho em relação ao jogo e não mostra o relevo dos monólitos.
- A troca da arena mexe em milhares de blocos; o custo só se mede em jogo.
- `ohm:item/vela_vento` ainda não tem modelo de item (aviso antigo no log, não tratado aqui).

## Observar
Se os monólitos acordam na distância certa; se a energia chega ao nó e o Ezran sai dele; quadros por segundo na troca do terreno; se dá para ler compasso, tabuleiro e roda na primeira vez; se a guarda responde durante a esquiva; se o ritmo cansa.
