# Chefes em lugar aberto

Completa o estudo da orientação 064 (`GPT/09-DECISOES-APROVADAS/064/Estudo-chefes.md`, a partir da 0.10.45), que tem os tempos da entrada e as regras já aplicadas no Ezran. Aqui estão golpes, medidas, cenário e o que vale para os outros chefes.

## O que cada luta ensina
| Luta | Como funciona | O que serve ao OHM |
|---|---|---|
| [The Illusioner](https://www.curseforge.com/minecraft/mc-mods/the-illusioner) | 15 ataques em 2 fases; entra-se por uma fenda. Na [Grade de Prismas](https://www.curseforge.com/minecraft/mc-mods/the-illusioner/files/9927090) só salas de 2×2 são seguras; o autor deixou o golpe mais raro depois | Um golpe de "ache o lugar seguro" por luta, raro |
| [Ancient Remnant](https://www.minecraft-guides.com/mod/cataclysm/wiki/ancient-remnant/) (Cataclysm) | Errar golpes enche a fúria. Cheia, ele investe e depois fica 6 s atordoado; bater numa parede encurta a investida | Esquivar bem provoca o golpe que abre o chefe |
| [Scylla](https://www.minecraft-guides.com/mod/cataclysm/wiki/scylla/) (Cataclysm) | Cada fase começa com um ritual e o tempo vira tempestade. A água deixa a pessoa molhada, e o raio dói mais | A fase muda o céu, e dois golpes conversam |
| [Netherite Monstrosity](https://www.curseforge.com/minecraft/mc-mods/lendercataclysm) (Cataclysm) | Três disparos de lava e precisa beber mais, o que também o cura | Munição que se conta e recarga que se interrompe |
| [The Harbinger](https://www.curseforge.com/minecraft/mc-mods/lendercataclysm) (Cataclysm) | A cada quatro habilidades, o raio mortal | Ritmo que se aprende contando |
| Void Blossom ([código](https://github.com/miyo6032/bosses-of-mass-destruction)) | Anéis de 7, 14 e 21 blocos, um a cada 25 ticks, com 30 de aviso. Oito flores a 15 blocos; conforme a vida cai, 0, 3 e depois 6 vêm cercadas | Anel para dentro e para fora; objetivo espalhado que obriga a andar |
| Obsidilith (mesmo código) | Cinco marcas em linha, uma a cada 8 ticks. Quatro pilares a 13 blocos o protegem | Linha que corre; pilares que tiram a pessoa do pé dele |
| [Frostmaw](https://www.minecraft-guides.com/mod/mowzies-mobs/wiki/frostmaw/) (Mowzie's) | Dorme em campo aberto e acorda a 8 blocos. Árvore e rocha barram o sopro. Dá para roubar o cristal sem lutar | Chefe que já está na paisagem; saída que não é matar |
| [Wroughtnaut](https://www.minecraft-guides.com/mod/mowzies-mobs/wiki/ferrous-wroughtnaut/) (Mowzie's) | Só apanha pelas costas, cerca de 3 s depois da pancada pesada | A maior pancada é a maior abertura |
| [Wraithon](https://www.curseforge.com/minecraft/mc-mods/epic-fight-wraithon) (Epic Fight) | Campo próprio de 500×500, partes que se quebram, cinco formas conforme o elemento que recebe | Colosso em campo largo com partes quebráveis |
| [Ignis refeito](https://www.curseforge.com/minecraft/mc-mods/merlins-epic-boss-cataclysm) (Epic Fight) | Trocou o bloqueio por golpes de escudo e aparo | O chefe também apara, em vez de só aguentar |
| [Radahn](https://eldenring.wiki.gg/Starscourge_Radahn) (Elden Ring) | Dunas abertas. Começa longe, com flechas; armas cravadas na areia servem de abrigo e quebram. Na metade some no céu e volta como meteoro | A travessia já é parte da luta |
| [Monster Hunter Wilds](https://thefilibusterblog.com/complete-guide-to-environmental-traps-in-monster-hunter-wilds-and-their-usage/) | Pedra que se derruba sobre o monstro, cipó que prende, sapo que paralisa os dois | O cenário é arma de quem chegar antes |

## Regras para o lugar aberto (proposta)
1. **Chão limpo.** Uma [crítica às arenas de Elden Ring](https://www.gamegrin.com/articles/dear-elden-ring-i-hate-your-arenas/) reclama de enfeite que prende o rolamento, folhagem e degrau. O miolo fica plano; relevo e mato só depois da borda.
2. **Borda que é perigo, não muro.** Há [quem critique as paredes invisíveis de Wukong](https://www.pcgamer.com/games/action/black-myth-wukong-would-feel-a-lot-more-epic-if-it-didn-t-keep-faking-scale-so-poorly) por diminuírem o mundo. A barreira pode existir, mas alguns blocos antes algo visível já avisa e machuca pouco: brasa, água funda, espinho, vento.
3. **Chefe nunca se perde.** Em Elden Ring, [Agheel e Margit morreram caindo do cenário](https://pcgamer.com/elden-ring-players-are-already-tricking-bosses-into-falling-off-cliffs). Todo salto e investida confere o destino antes. Sem alvo por 20 s, os de Cataclysm voltam para casa.
4. **Fundo grande e barato.** Três ou quatro silhuetas distantes e a cor do céu dão tamanho. Não é preciso construir o que ninguém alcança.
5. **Abrigo pouco e com dono.** No máximo quatro, longe do centro, que o chefe quebra e o ato seguinte devolve. `SalaViva` já faz isso.
6. **Distância não é defesa.** Cataclysm corta o dano de longe a partir de uns 14 blocos e o zera perto de 21. No OHM já existem `Way.hail` e `Way.leap`; prefira-os a anular a flecha.

### Medidas
- Fora o Ezran, que ganhou horizonte na 0.10.45, as salas de chefe têm meia largura de 20 a 24 blocos (a ponte do Iven, 12 por 9) e parede com barreira. Pela altura delas e pelo muro, continuam parecendo sala mesmo sem teto.
- Proposta: miolo livre de 24, faixa de perigo até 29, barreira em 31. Para gente (Iven), 16, 20 e 22.
- Cabe no mundo atual: as salas ficam a 96 blocos uma da outra em z, então a meia largura não passa de 44. A dimensão é plana, com mata em volta: basta não erguer muro.
- Tempo de fuga é sempre `Fuga.ticks`: 5 blocos pedem 30 ticks, 7 pedem 38. Os anéis de Void Blossom (7 blocos, 30 ticks) seriam curtos pela regra do criador: use anel de 5, ou 38 ticks.
- O golpe de Umvuthi mira onde a pessoa **vai estar**. Aqui isso é proibido desde a 0.10.29.

## Cenário que participa: quatro formas
1. **O chefe usa:** arranca, lança, derruba, incendeia.
2. **A pessoa usa contra ele:** fazê-lo bater, derrubar algo em cima, apagar o que o cura.
3. **O lugar ataca sozinho:** um perigo por vez, anunciado, com golpe do chefe que se apara no intervalo.
4. **O lugar conta a fase:** chão, céu, tempo e música mudam juntos.

Uma luta boa tem as quatro, mas nunca duas no mesmo segundo.

## Cada chefe do OHM ao ar livre (proposta)
| Chefe | Lugar | Ele usa | A pessoa usa | O lugar ataca |
|---|---|---|---|---|
| Ezran | Feito na 0.10.45: a arena muda com o elemento e tem horizonte | Arranca colunas | A coluna do elemento oposto protege | Erupção, nevasca, desabamento ou raio, conforme a roupa |
| Último Badalo | Adro de Bellmoor, com a torre partida atrás | Derruba sinos menores | Bater num sino caído devolve a onda | O dobre faz cair pedra da torre |
| Quebra-Rodas | Açude seco com a barragem ao fundo | Vira carroças afundadas | A comporta o faz bater e abre o eixo (já existe) | A água sobe e deixa só as pedras altas |
| Dorso de Cobre | Pedreira a céu aberto, em degraus baixos | Ricocheteia nos paredões | Pilar de minério o para de costas (já existe) | Pedra rola dos degraus onde ele bateu |
| Iven | Ponte longa sobre a névoa, com campo de lanternas numa ponta | Apaga lanternas ao passar | Lanterna acesa mostra o corpo verdadeiro | Rajada de vento que se atravessa aparando |
| Devorador de Ecos | Clareira de Eldhollow, árvores mortas em volta | Quebra tronco e o lança | Pedra segura o pulso (já existe) | Raízes marcam o chão no ritmo do pulso |

Cuidado com o cânone: o Devorador guarda investida, pulso e o órgão que interrompe a cura; o Campanário guarda ondas, núcleos e cobertura. Nem todo chefe precisa morrer (doc 20).

## Entrada mais longa
- Começa antes do chefe: o lugar muda primeiro (vento, luz, bicho que foge), depois a sombra dele, depois o corpo, depois o nome.
- Frostmaw e Radahn já estão no cenário quando se chega. Vale para dois ou três chefes: ele é parte da paisagem até se mexer.
- Sempre dá para pular, e nunca se repete inteira depois de uma derrota.

## Ordem sugerida
1. Badalo, com o pedido do criador sobre a entrada e a finalização. 2. Quebra-Rodas e Dorso, que já têm o cenário como resposta. 3. Devorador e Iven. O Ezran espera o que o criador achar da 0.10.45.
