# Estado da 0.10.17-claude

Orientação 036 (`1180eb0`). Ramo `claude/project-thread-nyyztc`. Tudo revisado só por leitura: nada foi visto em jogo.

## O que mudou
- **Blender**: `tools/blender/passada.sh` roda sozinho, em segundo plano. O piloto da Marreta entrou como veio; lançamento da Foice e finalizações das duas passaram pelo mesmo processo (4.5.18). Contatos, raiz e pernas iguais aos da base. O JAR não leva nada do Blender.
- **Ar sem habilidades**: Manifestações, supremas, ressonância, técnica da arma, arco e apoio recusados no servidor e no cliente até o pouso, também em Tudo livre. Nada é cobrado; gesto que esperava é desfeito e devolvido.
- **Vigor**: esquiva 18 para 16, cobrada uma vez dentro do Epic Fight. A espera depois de uma ação cai de 30 para o valor normal do OHM.
- **Rastejantes em grupo**: com 3 ou mais na mesma pessoa, a até 12 blocos, dano ×0,85; no máximo 2 golpes ao mesmo tempo; um só aviso azul ou vermelho por vez; contatos separados por 8 ticks. Os outros rondam e deixam as costas livres.
- **Juntas** (`client/render/Joints`): Garça, Javali, Rastejante e Dorso cedem com molas. Peso comprime, corte torce, estocada recua, queda assenta uma vez. No ar os membros atrasam em relação ao corpo.
- **Hitstun e Combo Breaker** (`combat/Control`): cada golpe segura até a próxima ligação da arma (`Links`). Limite por alvo: 60 a 110 ticks ou 8 golpes. Aviso, passo defensivo e 20 ticks de resistência; 15 ticks livres renovam. Boss imune; miniboss só com metade da postura.

## Limites
- Hitstun, quebra e juntas valem onde o estilo novo vale: na Arena, com J ligado.
- As regras de grupo valem só no encontro livre. O prólogo e a Arena não as mostram; nenhum encontro atual da campanha foi conferido com três Rastejantes.
- Só as quatro criaturas têm juntas. As demais mantêm a inclinação do corpo inteiro.
- As outras animações das armas ainda não passaram pelo Blender.
- Os números são hipóteses até o relato da partida.

## Observar na próxima partida
Vigor voltando ao andar; preço da esquiva; comando apertado no ar que não pode sair no pouso; cadeia inteira da Marreta sem contra-ataque no meio; momento da quebra; pés durante a compressão; peças que atravessem o corpo da Garça ou do Dorso.

## Entrega
Compilou na primeira (código `4e6065b`). SHA-256 `ef92348f337a67e52f4bd2977861889cb003a97b2185be27f00c36ce97ebde3a`.
