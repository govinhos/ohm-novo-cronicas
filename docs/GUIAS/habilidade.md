# Acrescentar uma habilidade

**Do G.** Um valor em `Arms.Art`, um ramo em `Technique.use` e uma classe no molde de `combat/Thrust`: pedido, custo pelo perfil (`arm.costs()`),
preparo, contato e recuperação no servidor. Inclua-a em `Arms.scripted`, para a animação que a acompanha não cobrar nem ferir de novo.
O texto é `ohm.arma.tecnica.<nome>`.

*Caso real: Estocada.* `Technique.use` lê o perfil da mão → `ESTOCADA` → `Thrust.use` confere conversa, espera e 20 de vigor → anima → no tick 8
fere uma vez com `Technique.art` → a HUD recebe `espera:70`.

**Do G, com corpo próprio (0.10.0).** `combat/Gestures` reúne as oito técnicas das armas aprovadas. Técnica nova: um valor no fim de `Arms.Art`, um `Move` (animação, tick do contato, tick livre, cor), um ramo em `Gestures.act` e o gesto `<arma>_g` em `tools/anim/golpes.py`.
- Segurar o G cobra `Energy.CHANNEL` e liga `Run.power`: a forma com Energia do mesmo gesto. Sem Energia sai a técnica comum, com aviso.
- Lado do movimento: `Technique.use(sp, canalizado, lado)`. Só o Mergulho lê; o clipe do outro lado é `Clip.mirror()`, gravado como `<arma>_g_esq`.
- O que age depois do gesto usa `Gestures.later` e se desenha no chão antes de ferir. `Gestures.cancel` apaga tudo.
- Textos: `ohm.arma.tecnica.<art>`, `ohm.arma.poder.<art>` e `ohm.guia.armas.<arma>.{golpes,tecnica,poder,apoio,limite}`. A página Armas do Guia e o botão do Arsenal leem dali.

**De árvore.** Um valor no **fim** de `progress/Node` (a posição é gravada no save), o efeito em `progress/Arts` e o ícone em `tools/gen_nodes.py`.
*Caso real: Fio curto* (`ESPADA_FIO`) tira 3 do primeiro corte, em `Vigor.cost`, que cliente e servidor usam.

**Antes de publicar:** cartão no primeiro uso (`Lesson.Topic`), exercício no Pátio (`Yard.Mode`: resta **um** valor livre) e página no Guia.
