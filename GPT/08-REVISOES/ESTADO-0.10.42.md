# Estado da 0.10.42-claude

Orientação [061](../09-DECISOES-APROVADAS/061/README.md). Ramo `claude/project-thread-96cvam`, a partir da 0.10.41.

- **Implementada:** sim. **Compilada:** sim, na 1ª. SHA-256 `eace91601a139d918fcd5c9d397e215eace44acd65c6e3366d614071d1c9c5c9`.
- **Instalada:** não (o criador estava longe do PC).
- **Observada em jogo:** não. As receitas foram vistas só na prévia em WebGL, que não é o Photon.

## Novo
- Magma, Nevasca (queda e impacto) e Conjunção (abrigo, coluna e quatro impactos) em nove receitas.
- 18 texturas próprias (pedra, lava, gelo, relevo, fogo, raio, geada, marcas) e 28 malhas do Blender (lajes, pedaços, cristais, lanças, cacos, veios).
- `Recipe`, `Body`, `Fold`, `Shapes`, `Living` e `Mats.matter`: sólidos com normal, relevo, reflexo, contorno e fogo com volume.

## Tempo
- Magma: a fenda deixou de correr 8 ticks atrás do dano.
- Marcas do alto: o servidor manda o prazo e a queda termina nele; antes o desenho supunha 25 e o dano vinha em 26. Vale também para brasas, monólitos e raios, cujo visual não mudou.
- Conjunção: impacto separado da cruz de entrada e de virada, que ficou como era.

## Limites
- As imagens, vídeos e máscaras do GPT não chegaram ao Claude, só o texto do LEIA-ME; as texturas são novas.
- Sons iguais aos da 0.10.41.
- Uma receita com erro se desliga sozinha e avisa no log.

## Observar
1. Magma: a ponta da fenda coincide com o dano e não atravessa a parede; sobra piso visível entre as faixas.
2. Nevasca, de lado: a ponta toca o centro da marca; uma descarga por impacto; dá para ver o Ezran pousar vulnerável.
3. Conjunção: o abrigo se acha nas três voltas, de qualquer lado; nada cobre o caminho.
4. Brilho e escuro: pedra legível em sala escura, brasas sem estourar.
5. Quadros por segundo na Conjunção, nos perfis reduzido e padrão.
6. Sair da luta ou derrotá-lo limpa tudo; dois jogadores veem o mesmo quadrante.
