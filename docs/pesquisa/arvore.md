# Árvore de habilidades: achar, entender, escolher

Continua a orientação [063](../../GPT/09-DECISOES-APROVADAS/063/README.md), que já tratou de prévia, trajeto e ícones.

## Por que o criador não achou
Na 0.10.44 há um caminho só: Arena, tecla H, escolher Aethr, Orun ou Nhar, e então o sexto botão de uma fila de seis, do tamanho das habilidades, escrito "Caminhos" (`YardScreen`). Sem Manifestação escolhida ele nem aparece. Não há tecla, aba na ficha (E), aviso na tela nem a palavra "árvore" à vista.

## Como outros deixam evidente
| Jogo | O que faz |
|---|---|
| [Last Epoch](https://www.escapistmagazine.com/how-does-skill-specialization-work-in-last-epoch/) | Uma tecla (S). As cinco habilidades escolhidas ficam no topo, e cada uma tem a própria árvore |
| [World of Warcraft](https://warcraft.wiki.gg/wiki/Micro_menu) | Uma tecla (N) e botão fixo na barra. Lembra os pontos parados; no [fórum](https://eu.forums.blizzard.com/en/wow/t/when-you-level-up-system-no-longer-notifies-you-that-you-have-unspent-talent-points-and-its-very-game-ruining-for-new-players/482355), uns dizem que novato precisa disso e outros acham chato |
| [Diablo IV](https://www.gamepressure.com/diablo-iv/interface/z0109a5) | Pontos sempre escritos na tela da árvore, busca por palavra; [tocar no nó e testar na hora](https://news.xbox.com/en-us/2026/04/22/diablo-4-skill-tree-overhaul/) |
| [Pufferfish's Skills](https://modrinth.com/mod/skills) (Minecraft) | Tecla K |
| [God of War Ragnarök](https://80.lv/articles/a-deep-dive-into-god-of-war-ragnar-k-s-user-interface) | Ensina o menu quando ele abre, em um ou dois passos; depois de uns sete, a pessoa só aperta botão para sair |

## Acesso (proposta, por ordem de efeito)
1. **Tecla K** abre a árvore, na campanha e na Arena. No código do OHM, K não é padrão de nada; só aparece entre as reservas para resolver conflito. Conferir o `options.txt` do criador antes, como manda a skill ohm-mods.
2. **Nome que se entende:** "Árvore de habilidades" no botão, com "Caminhos" dentro da tela.
3. **Botão grande no H**, na primeira linha, sempre visível. Sem Manifestação, abre a árvore para escolher uma.
4. **Aba na ficha (E)**, ao lado de Técnicas.
5. **Aviso junto das teclas 1 a 5:** "K · 10 pontos" enquanto houver ponto, e um "+" na tecla vazia. Some ao gastar; não pisca nem interrompe a luta.
6. **Primeira vez:** ao escolher a Manifestação, abrir a árvore com um passo só: "Escolha seu primeiro lugar".

Se couber só parte, 1, 2 e 3 já resolvem o "não encontrei".

## Como escolher melhor (proposta)
- **Mostrar tudo de uma vez.** [Ver todas as opções juntas](https://gamedeveloper.com/business/a-tale-of-two-talent-trees) deixa a pessoa mais satisfeita com a escolha do que ir revelando. A árvore radial já cabe numa tela: manter sem rolagem.
- **Duas variações por habilidade**, escolhe-se uma. É o que Diablo IV e Last Epoch têm em comum: a mesma habilidade vira outra. Com cinco teclas, dá muita variedade sem criar tecla. Exemplo de Orun: o fogo que corre pelo chão **ou** que fica na lâmina.
- **Laço de Caminho:** em [The Witcher 3](https://thewitcher3.wiki.fextralife.com/Mutagens) cada habilidade da mesma cor do mutagênico soma o bônus dele de novo, e misturar não pune. No OHM: três do mesmo Caminho mudam algo que se vê, não uma porcentagem.
- **Tamanho diz importância**, como em Path of Exile: habilidade, variação menor ao lado, suprema maior. Já é assim em parte.
- **Refazer é barato.** Livre na Arena; na campanha, na fogueira.
- **Não copiar** as 1.500 casas de Path of Exile nem casa de "+2%".

## Ordem sugerida
1. Acesso, junto do menu H. 2. Variações de um Caminho só, para ele testar. 3. Laço de Caminho.
