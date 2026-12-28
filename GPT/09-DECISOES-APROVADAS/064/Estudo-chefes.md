# Estudo: chefes de Epic Fight, dos addons e do The Illusioner (28/12/2026)

As páginas públicas dizem pouco de como cada luta foi feita. O que está em "Fonte" foi lido na página; o que está em "Uso no OHM" é conclusão do Claude, não fato sobre o mod. Do The Illusioner há também quadros parados do vídeo que o criador mandou.

| Mod | Fonte | Uso no OHM |
|---|---|---|
| [The Illusioner](https://moddex.gg/mod/the-illusioner) | 15 ataques, 2 fases, entrada por uma fenda em sala própria, barra própria, repetir à vontade, prêmio único. No vídeo: barras de cinema, falas com peso, nome grande, sala vazia que troca de piso e de cor, formas grandes e simples, câmera longe | Entrada em tempos (vazio, sinal, corpo, toque, mundo novo, nome). Poucas formas por golpe, grandes. A cor do lugar conta a fase |
| [Wraithon](https://www.curseforge.com/minecraft/mc-mods/epic-fight-wraithon) (addon) | Cinco formas que mudam conforme ele absorve dano de um elemento, campo de batalha próprio e enorme, 16 animações, partes destrutíveis | Lugar aberto, com horizonte. Mudança de forma é acontecimento, não troca rápida |
| [Boss Ascension](https://www.curseforge.com/minecraft/mc-mods/epic-fight-boss-ascension) (addon) | Chefes de ritmo souls, cada um no lugar dele, por portal ou altar, com música própria | O caminho até o chefe já é parte da entrada |
| [Bosses of Miracle](https://www.curseforge.com/minecraft/mc-mods/epic-fight-bosses-of-miracle/files/8453045) (addon) | Expansão no ritmo souls; a página não descreve as lutas | Nada além da direção geral |

## Regras que saíram daqui, para qualquer chefe
1. **Entrada em seis tempos**, perto de 14 segundos: sala antes dele, primeiro sinal, corpo, toque no chão, o lugar muda, nome com o lugar inteiro no quadro. Pode ser pulada, e a repetição na mesma sala dura menos da metade. No código: `Colosso.Pace`.
2. **Lugar aberto.** Parede baixa e rasgada, limite invisível, horizonte além dele. O que é alto fica longe.
3. **Mudança cara.** Cada estado dura o bastante para ser aprendido (sete golpes no Ezran) e a troca é uma cena com perigo próprio.
4. **Desviar e defender se alternam.** Marca no chão pede pés; rajada com setas pede guarda erguida e virada. Nunca as duas ao mesmo tempo na primeira fase.
5. **Defender vale.** Aparar é o melhor, segurar protege em parte, tomar de frente é o pior.
6. **Uma forma grande por golpe**, com a matéria legível (rocha, lava, gelo, descarga), e brilho só no instante do contato.
7. **Peso:** o cenário distante é feito de blocos, que custam uma vez; efeito em volta aparece um por vez, a cada 17 ticks.
