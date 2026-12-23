# Estudos visuais da 0.9.7 (orientação 023)

Referência: os oito modelos e as vistas de `023-BLOCKBENCH/`, que continuam intactos. As adaptações ficam em `arte/blockbench/`. Nada foi visto em jogo nem no Blockbench pelo Claude: cobertura da pele, planos coincidentes e pés no chão foram conferidos por conta.

## Comparação com a 0.9.5
| Peça | 0.9.5 (Claude) | 023 (GPT, aprovado) | Ficou na 0.9.7 |
|---|---|---|---|
| Couro da Estrada | 21 cubos, capuz azul | 65 cubos, touca de couro com óculos, bandoleira, mochila e rolo | forma e cores da 023; ids, proteção e entrega do Garrick da 0.9.5 |
| Lança da Patrulha | ponta a 1,1 bloco da mão | ponta de aço clara, anéis de latão, fita verde; mais comprida | forma da 023; ponta de madeira da 0.9.5; escala 1,2 na mão, ponta a cerca de 1,95 bloco |
| Javali do Sulco | malha em código da 0.9.1 | cunha de blocos, pás nas presas, cerdas em fila | malha da 023, com joelho, orelhas soltas e o rabo da 0.9.1; 12 movimentos novos |

## O que mudou nas armaduras ao entrar no jogo
- **Lado:** nos originais a direita do personagem está em x negativo com a frente em −z, o contrário do Blockbench. O modelo foi espelhado para bolsa, livro e bandoleira ficarem do lado que as vistas mostram.
- **Folga:** as faces de fora andaram de 0,2 a 0,48 para cobrir a segunda camada da pele (cabelo, manga, manto pintado), que atravessaria a armadura.
- **Manto** (Guarda, Arquivo, Vigília): termina no quadril; as abas de baixo pertencem às pernas e acompanham passo, rolamento e sela. Por isso saem com a peça das pernas, não com a do peito.
- **Peças:** cinto e bolsa vão com as pernas; joelheira com as pernas; friso, sola e cano com as botas; livro do Arquivo com o peito, no braço direito.
- **Povos:** chifres, orelhas e ramos atravessam o capuz de propósito. O focinho Tauren passa um pouco da máscara de Haldrik.
- **Braço fino:** a mesma manga cobre os dois tipos, com um pixel de folga no fino, como nas armaduras do jogo.

## Decisões do Claude que pedem revisão
- Nomes das peças e dos conjuntos (`tools/textos_097.py`) e os ícones 16×16.
- Todos os conjuntos protegem o mesmo que o Couro (1, 3, 2, 1). Os números da 023 para a Vigília (2/8/2/4 e guarda mais barata) não foram aplicados.
- O golpe da lança no Epic Fight alcança cerca de 2,5 blocos da mão; a ponta chega a 1,95. O perfil de combate não foi mexido.
