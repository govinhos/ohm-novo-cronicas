# Estado da 0.10.23-claude

Orientação [042](../09-DECISOES-APROVADAS/042/README.md). Ramo `claude/project-thread-nyyztc`, código `abfc442`. Vale só na Arena, com J. Revisada só por leitura: nada foi visto ou ouvido em jogo.

## Mudou
- **Foco leve**: um alvo por golpe. Olhar para outro vale a partir do golpe seguinte.
- **Sequência da arma**: uma habilidade no meio não a reinicia (menos a suprema). Espera até 60 ticks depois do efeito.
- **Dupla no ar**: pulo e ataque guardados na recuperação também levam ao alvo do aliado.
- **Linha do Horizonte Partido**: segue o corpo, não a mira.
- **Gestos**: 22 clipes refeitos em `tools/blender/gestos_poderes.py`: 7 de Orun, 6 de Aethr, 5 de Nhar e os 4 ataques da Forma Primordial. Contatos, deslocamento e janelas são os de antes; só na Inversão a mão agora desce junto com a queda.

## Novo
- **Impacto dos poderes** (`Impact.power`, mensagem `WeaponFx.POWER`), em ms de contato leve, firme e final:

| Matéria | Parada | Lente | Quadro |
|---|---|---|---|
| Aethr | 18, 44, 95 | para trás; no final, para baixo | círculo partido em duas metades deslocadas |
| Fogo | 20, 34, 60 | para trás | uma língua curva |
| Água | 14, 20, 36 | de lado | duas cristas |
| Terra | 34, 62, 100 | para trás e para baixo | blocos que sobem |
| Ar | 0, 14, 28 | diagonal | três ganchos |
| Nhar | 20, 30, 58 | diagonal | três rasgos com fundo preto |

  O corpo só para durante o gesto da habilidade. Contato tardio, até 14 blocos, mostra quadro e lente.
- **Enlace** (`combat/Bond`, `client/vfx/BondScenes`): 60 ticks para acertar, uma vez por habilidade. Um fio na cintura mostra que está pronto.

| Habilidade | O golpe seguinte |
|---|---|
| Fogo | chama no corte, 3 de dano |
| Água | puxa os vizinhos, 1,5 |
| Terra | 2 de dano e 12 de postura |
| Ar | dois cortes de 1,5 |
| Ruptura | o corte se repete, 3,5 |
| Singularidade | centro pequeno que puxa, 2 |
| Inversão | 2 de dano e 12 de postura |
| Carapaça | 2 de dano e 10 de postura |
| Procissão | prende por um instante, 2 |

- **Sons**: seis, um por matéria do enlace, com duas variações cada.

## Ficou igual
Campanha, dano, custo, recarga e áreas das habilidades, armas e seus gestos, combo aéreo, efeitos principais das habilidades e sons anteriores. Garras, Ossatura e Intervalo já repetiam ou guardavam os golpes da arma, por isso não têm enlace; as supremas também não.

## Pendências
- Seis armas sem gestos no Blender, sem combo aéreo e sem desfecho.
- Foice forte demais ou não: falta o criador dizer.
- Quebra de combo do jogador: só proposta. Quebra-Rodas ainda responde como metal.
- Dois jogadores ao mesmo tempo não foram testados.

## Observar na partida
- Dá para dizer a via só pelo corpo? Mãos, pés e arma recolhida estão no lugar?
- O efeito sai no instante em que a mão chega?
- Bater duas vezes, usar uma habilidade e bater de novo: a sequência continua? O enlace aparece e se entende?
- As paradas das habilidades dão peso ou travam? A terra e a Singularidade são as mais longas.
- Entre dois inimigos, o golpe fica em um só?

## Entrega
Uma compilação, sem testes, passou na primeira. SHA-256 `18a94d8dbc6dff84aebca323509f41fb54d88f925517fe87689a25f2cd36abef`. Instalada em `OHM-Claude-Campanha/mods` em 26/12/2026, SHA conferido. A 0.10.22 ficou em `versoes` como `ohm-0.10.22-claude.instalada.jar`.
