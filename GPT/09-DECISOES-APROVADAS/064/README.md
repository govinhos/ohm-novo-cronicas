# 064 · OHM 0.10.45 · Ezran: arena viva e defesa que protege

**Pedido do criador (28/12/2026), jogando a 0.10.41:** entrada épica perto do The Illusioner, em que o ambiente todo muda e a sala vira uma grande arena vulcânica com fogo em volta; a arena muda com o elemento; luta mais longa, com trocas mais lentas; a arena participa, com momentos de desviar e de defender; golpe recebido com a guarda erguida tira menos vida; efeitos melhores em tudo. **Mesmo dia:** quase todos os chefes em lugares mais abertos, e não em uma sala de pedra.

## O que passa a valer
- **Guarda segurada, no jogo inteiro:** de frente, tira metade de azul, onda, queda e pancada no chão, e 30% do vermelho. Custa vigor. Golpe comum continua segurado inteiro. Um só lugar: `Strikes.brace`.
- **Rajada (`Strikes.gale`):** ataque de lugar que se segura inteiro com a guarda virada para ele. Vale para qualquer chefe.
- **Entrada com tempo próprio:** `Colosso.Pace`. Sem dizer nada, o chefe fica com o tempo de antes.
- **Reino (`yard/Reinos`):** piso, borda, espigões e mar em volta de cada elemento. `Santuario.wear(manto, lugar)` troca a arena em anel.

## O Ezran
- Entrada de 14,5 segundos: colunas acendem uma a uma, as matérias se fecham no ar, ele desce, a sala vira caldeira, a câmera sobe para mostrar o mar de lava com o nome.
- Vida de 680 para 1050. Sete golpes por elemento, antes quatro.
- Golpe novo, *a arena muda de elemento*: o chão irrompe (fileiras de fogo, cerco de gelo, pedras em pares, raios que perseguem), três rajadas cruzam a sala, o chão volta, e ele desce aberto. Na segunda fase uma rajada vem de outro lado.
- Durante a luta o chão se abre de tempos em tempos sob quem para.
- As colunas e os monólitos abrigam da rajada. A lava e a rachadura acesa do cenário não ferem; o magma que um golpe acabou de abrir fere.
- Todos os golpes são receitas em `assets/ohm/vfx/cenas`. As folhas antigas saíram do código.

Escolhas do Claude, sem opinião do criador ainda: os números acima, a forma de cada irrupção e as matérias de cada reino. Estudo que apoia isto: [Estudo-chefes.md](Estudo-chefes.md).

**Fora desta parte:** Último Badalo, entradas dos outros chefes, arma na frente da câmera, contorno vermelho, aura branca, transformação do Nhar, efeitos das habilidades do jogador, menu da Arena.
