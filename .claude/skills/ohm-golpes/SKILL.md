---
name: ohm-golpes
description: Criar ou melhorar golpes de armas, carga segurada, técnicas de corpo inteiro e efeitos por raridade no estilo aprovado pelo criador (0.10.11 em diante).
---

Método aprovado pelo criador ao jogar a 0.10.11. Leia só este arquivo e os trechos citados; não releia o histórico.

## Regras do criador
- O golpe não pode parecer duro. O corpo anda em cadeia e um golpe começa na pose em que o anterior acabou.
- Quanto mais rara a arma, mais efeitos e mais animações. Vale para toda arma nova.
- Segurar o golpe tem cena própria: recolhe, pulsa quando enche, solta.
- Tudo só na Arena (`Lab.SAMPLE`, tecla J) até ele aprovar a ida à campanha.

## Levar uma arma ao estilo
1. **Clipes**, em `tools/anim/estilo.py` (a Espada de Viagem está em `amostra.py`). `refaz(arma, "1", "2", "3", "corrida", "ar")` reaproveita os golpes de `golpes.py` com a cadeia. Escreva só os que faltam: `4`, `esquiva`, `aparo`, `carga` (função pronta), `carregado`. Rara: mais `arremate`. Épica: mais `5` e `arremate`. Nome: `<arma>_novo_<momento>`.
2. Rode `--medir`. Corrija pé que solta mais de 0,25 (o pé de trás sai antes) e mão fora do cabo. "Lâmina salta" até uns 100 graus em giro rápido foi aceito. Depois rode sem `--medir`; nunca edite o JSON.
3. **Servidor**: uma linha em `Sample.STYLES`. Raridade, tamanho da sequência, arremate, vigor, entrada, câmera e parada no contato saem daí.
4. **Efeitos**: nada a fazer; as cores vêm de `WeaponLook`. Assinatura da matéria: um caso em `Ink.signature`.

## Compor um golpe
- Preparo curto e contrário ao corte, contato em 0,10 a 0,20 s de janela, uma pose final que se segura, `rest`. Avanço (`py`) maior no fecho.
- Sequência que cresce: 1 desce, 2 volta, 3 e 4 giram ou saltam, 5 para o mundo um instante e atravessa.
- Par (`dual`): declare os contatos por mão e depois `c.windows` com "RL" para as duas fitas.
- Janela do servidor e desenho leem o mesmo clipe. Técnica de corpo inteiro: `Sample.body` diz o tick em que o corpo solta o efeito; `Sample.later` o faz.

## Escada da raridade (`Sample.rank(clipe)`)
| | 1 incomum | 2 rara | 3 épica |
|---|---|---|---|
| Sequência | 4 golpes | 4 e arremate | 5 e arremate duplo |
| Corte (`Ink.cut`) | tinta escura, cor junto do fio, risco aceso | mais um risco solto e luz nos fechos | mais dois riscos soltos, longe um do outro |
| Carga (`Charges`) | fio aceso, luz bebida, aro que fecha | espirais, ar dobrado | leque de lâminas de luz, círculo no chão |
| Contato (`Ink.hit`) | um gesto de luz e a tinta que o atravessa | segundo talho no golpe que fecha | mais um aro fino no fecho |

## Limites
- Só a fita clara até 1,04 da lâmina diz o alcance. Eco, aro e casca não podem parecer área de dano.
- O cliente só desenha; dano, carga e vigor ficam em `combat/Sample`.
- Forma presa à arma: use `Charges.Edge`, que lê a pose do quadro. Não desenhe trajetória à mão.
- Sem tremor nem clarão de tela; a lente obedece a `Cinema.comfort()`.
- `COMBO_ATTACK` do Epic Fight sai antes de ele escolher corrida, ar ou sequência: um só ouvinte cobre os três.

## Via com uma tecla por habilidade (0.10.14)
Molde único de Aethr, Orun e Nhar no novo combate: 1 a 4 e a suprema em Página + 1.
1. **Números**: `Extra` com `FRESH` em `Powers`. O enum e a lista só crescem no fim.
2. **Tecla, gesto e espera**: tabelas em `combat/Four` (`of`, `clip`, `wait`, `omen`). O corpo solta o efeito no tick de `wait`, igual ao contato do clipe.
3. **Regra**: um `Kit` por via (`AethrFour`, `NharFour`), com a interface inteira (`again`, `refuse`, `start`, `shut`). Fase de desenho a partir de 10.
4. **Gestos**: `tools/blender/gestos_poderes.py` (0.10.23), clipes `aethr4_*` e `nhar4_*`. Nome por via, sem mexer nos antigos.
5. **Cena**: `client/vfx/AethrScenes` e `NharScenes`, chamadas por `PowerScenes.play`; sem Photon, `NovaShapes.four` mostra área, linha e contato.
6. **Câmera de suprema**: uma linha em `ShoulderCam.FILMS` (gesto, contato, passagem, saída, rosto ou céu).
- Cada habilidade precisa de uma decisão própria do jogador, não só de outra cor: voltar pela fenda, encher a bolha de golpes, guardar o dano recebido.
- Forma que troca os golpes: `NharFour.strike` com `Sample.primal`; a arma fica quieta e o Epic Fight continua cobrando o vigor.
- Membro preso ao corpo: segundo esqueleto em `NharBody` (`Rig`), malha gerada por `tools/bb/cria01014.py` e exportada. Nunca edite `PrimordialMalha`.

## Técnica do G no estilo novo
1. Clipe `<arma>_nova_g` em `tools/anim/tecnicas.py`, com o contato no mesmo tick do antigo (`Gestures.Move`). Dano, custo e tempo não mudam.
2. O servidor chama `Sample.technique` (nome do clipe), `Sample.flair` (cena) e `Sample.ring` (som com antecedência). Fase 0 prepara, a seguinte acerta.
3. A cena é um caso em `client/vfx/ArtScenes`; o golpe comum da mesma arma tem assinatura em `Ink.signature`.

## Martelo, foice, punho e treino
- Gestos em `tools/anim/estilo_peso.py`: `segura` faz a carga, `par` declara os contatos das duas mãos.
- Par de armas exige a segunda mão certa em `Sample.style`; família vem de `com.ohm.progress.Family`, não de `Arms`.
- Peso se lê no corpo: o quadril chega antes, a cabeça da arma chega por último e o chão responde só no contato.

## Corte como pincelada (0.10.15)
- Sintoma: "borrão luminoso genérico". Causa: cascas largas de luz somadas, todas com a mesma largura e borda lisa. Regra: o escuro dá volume e direção, a luz é um risco que só existe onde a lâmina corre depressa, e a terra só aparece onde ela passou baixa. Não corrija com mais partículas, brilho ou folhas.
- `Blades.Path.brush` tira a largura da velocidade da ponta; `vein` acende acima dela. A borda e o fim vêm da textura (`cerda`, `cerda_larga`, `fio_quente`, `estalo`), nunca de transparência uniforme.
- Quatro tempos separados: carga recolhe (`Charges`), corte corre (`Ink.cut`), contato estala uma vez (`Ink.hit`), cauda some antes do golpe seguinte (`Ink.tail`).
- Contato tem som por matéria (`Sample.touch`), sem cauda longa, um por batida.

## Combate aéreo (0.10.15)
1. Clipes em `tools/blender/gestos_<arma>.py`: `lanca`, `shunpo`, `ar1`…`arN`, `final`, `mergulho`, `pouso`, `baixo` e `giro`, com `px` e `py` em zero no ar: quem move o corpo é o código. Cada um começa na pose em que o anterior acaba.
2. Uma linha em `Juggle.KITS` (0.10.16): preço em Impulso, distância do alvo, custo do lançamento, tick do contato, giro em volta do alvo e altura de cada golpe. Acrescente o nome do clipe em `Aerial.has` e o preço em `client/Airborne.price`. O contato da tabela é o do clipe; mudou um, confira o outro.
3. Quantidade de golpes = 10 ÷ preço. Pesada: poucos golpes, giro largo. Rápida: muitos golpes, flancos alternados e um golpe por cima. O `final` leva o corpo para cima do alvo antes de descer. Entrada, câmera, reação e pouso já servem a qualquer arma; o desenho do pouso é um caso em `WeaponScenes.land` e `crush`.
3. Arma sem os clipes continua com o golpe único `ar`.

## Regra 0.10.17: golpe novo também segura
- Depois de criar ou mudar clipes, rode `python3 tools/anim/elos.py`: ele refaz `combat/Links` com o tempo entre um contato e o próximo. É dele que saem o hitstun e o orçamento da cadeia; não escreva esses números à mão.
- O modo como o corpo cede (corte, peso, estocada) sai de `Aerial.manner`, pelo nome da arma. Arma nova de peso ou de ponta entra ali.
- No ar não há habilidade: `Juggle.refuses` decide no servidor e `Airborne.barred` no cliente. Poder novo passa pelos dois sem custo nem recarga.

## Regra 0.10.18: o instante do contato
- `client/render/Impact` é o único dono de parada, impulso da lente e quadro de impacto. Arma nova: um caso em `feel`, com os números. Só HIT confirmado, uma vez por golpe; errar não chega lá.
- O quadro de impacto substitui o clarão do Photon (`Ink.hit` pergunta `Impact.framed`): nunca os dois.
- Rastro da arma prioritária: `Ink.maul` (ar que a cabeça empurra, cobre só na borda) e `Ink.reap` (crescente com `Path.hook`, segundo corte na volta). Duração em `Impact.tail`, de um a três ticks e meio.
- Som em camadas que não se repetem: `golpe_` é o ar e toca quando a janela abre, então o pico fica no começo do arquivo; `impacto_` é a ressonância, sem estalo; `toque8_` é o estalo. Variações são uma lista em `gen_sounds2.py`; o jogo sorteia.

## Regra 0.10.19: contato com dono e lugar
- O HIT leva quem bateu, quem levou, o golpe e a matéria. Parada, lente e quadro perguntam o dono antes de tudo.
- O lugar sai da arma desenhada (`WeaponMarks.meet`): arma de forma própria ganha os pontos da parte que fere, presos à mão (haste em −z, fio em −y).
- O que salta do contato é do corpo atingido (`creature/Matter`), por cima do gesto da arma. Espécie de corpo duro: uma linha lá.

## Regra 0.10.20: desfecho e silhueta
- Desfecho de arma nova: gesto `novo_desfecho` com `livre` de 0,05 s (não prende), uma linha em `combat/Coda.ARMS` e o som. Só depois do último inimigo, e qualquer pedido do jogador o cancela.
- Imagem residual é da `Shunpo.TRACES`: duas ou três, escuras, só em movimento rápido demais para o olho. Nunca em golpe comum.
- Todo contato passa por `Ink.body`, inclusive fora do estilo novo. Carne não brilha.

## Regra 0.10.21: arma nova na luta aérea
- Clipes: `lanca`, `shunpo`, `ar1…`, `final`, `mergulho`, `pouso`, `baixo`, `ar`, `giro` e `desfecho`. `ar` é o do salto comum e não pode parecer o começo da sequência.
- Código: uma linha em `Juggle.KITS` (clipe, Impulso, contatos, `voice`), o dano em `Sample.aloft`, a troca em `Juggle.swaps`, o gesto em `Coda.ARMS`, `Impact.feel` e um rastro em `Ink`. O resto pergunta ao Kit.
- Sons seguem o nome: `ar8_arma_`, `ar8_desce_`, `ar5_pouso_` e `ar6_impacto_` mais a `voice`.
- Marreta arranca e despenca, Foice gira e engancha, Espada Grande empurra de chapa. A próxima arma precisa de um verbo que nenhuma delas use.

## Regra 0.10.22: impacto por família e Horizonte Partido
- Arma sem gestos próprios: uma linha em `Impact.FAMILIES` (comum, firme, final) e um desenho em `kindred`. Ao ganhar gestos no Blender, sai da tabela e ganha um caso em `feel` e um rastro em `Ink`.
- O quadro mostra como a arma toca o corpo (furo, presas, anel), nunca a mesma estrela com outra cor.
- Verbos usados: arrancar (Marreta), girar e enganchar (Foice), empurrar de chapa (Espada Grande), atravessar e trocar de lado (Horizonte). A próxima arma precisa de outro.
- O Horizonte saca pela esquerda, então `Aerial` inverte o lado do empurrão.

## Regra 0.10.23: habilidade tem corpo, peso e consequência
- O caráter da via é a `cadeia`: Orun quadril antes e mão por último, Aethr mão antes e parada seca, Nhar coluna antes e membros arrastados. Via nova precisa de outra.
- `Poder` em `gestos_poderes.py`: `bate` vale para a mão livre. O quadro do contato segue `Four.wait`; `px` e `py` são do jogo, não do desenho.
- Impacto: uma linha em `Impact.MATTERS` e um desenho em `matter`. O corpo só para dentro do gesto da habilidade; contato tardio nunca prende quem já faz outra coisa.
- Enlace: uma linha em `Bond.of` e uma cena pequena em `BondScenes`. Quem já repete golpes da arma fica fora.

## Regra 0.10.24: arma que sai da mão
- O item nunca sai do inventário. O servidor guarda fase, lugar e prazo (`Javelin`); o cliente esconde a figura da mão com um predicado do modelo (`ohm:longe`, por último em `overrides`) e desenha a cópia (`JavelinView`). Os dois repetem a mesma conta de voo.
- A volta, a troca de arma, a morte e a saída do mundo mandam a fase final; o cliente também a esquece sozinho.
- Direção que escolhe o golpe vale ao soltar: mudança de tecla com o botão apertado viaja à parte (bit 64).
- Arma de estocada: anéis e risco no eixo, nunca o leque do corte. Arma de punho: a cena nasce na mão ativa.

## Regra 0.10.27: quadros de impacto
- Permitidos no aparo (`client/render/ImpactFrames`): duas ou três imagens fixas por contraste, sem clarão, uma série cheia a cada 420 ms, menos com `Cinema.comfort()` baixo. Não os leve ao golpe comum.

## Regra 0.10.33: segundo tempo do G e sequência de catalisador
- O segundo toque do G vive em `combat/Encore`: uma linha em `KITS`, um ato, uma cena em `EncoreScenes` e o clipe `_nova_g2`, que nasce na pose em que a técnica acaba. Precisa mudar a decisão (voltar, puxar, girar, trocar de lado), nunca só somar dano.
- Mensagem nova em `WeaponFx` pede também o tamanho em `WeaponMarks.SIZE`; sem ele o desenho some calado.
- Catalisador: quatro golpes em `combat/SpellChain`; o tick de `BEATS` é (0,06 + contato) x 20. Efeito que nasce dentro de outro (ricochete, folha que volta) sai por `after`.
- Verbos usados: também furar (Lança), socar por dentro (Punhos) e costurar (Dentes). A próxima arma precisa de outro.
- `wait`, `notify` e `clone` não servem de nome em `record`: o Java recusa.

## Regra 0.10.35: recuperação, esquiva e forma
- Sintoma: magia lenta, esquiva que não saía. Causa: o corpo só era solto de quatro a seis ticks depois do contato, e o Epic Fight recusa a esquiva até lá. Regra: `livre` de catalisador fica até dois ticks depois do contato; quem libera a esquiva é `EpicFightServer.loosen`, igual no cliente e no servidor.
- Catalisador não passa mais pelo golpe do Epic Fight: `Sample.key` entrega a `SpellChain.key`. Momento novo: uma linha em `MOMENTS`, um caso no instrumento e o clipe `_novo_<momento>`.
- Recuo e avanço vêm do clipe (`py`), nunca de impulso no servidor: o Epic Fight trava o corpo durante o gesto.
- Forma de golpe: silhueta escura larga, uma cor, núcleo branco estreito. Linhas de um centro para contato, aro para área, feixe para reta. Mensagem nova em `WeaponFx` também entra na exceção de `Vfx.mark`.

## Regra 0.10.37: forma grande e momento
- Escolha a forma em `client/vfx/Grand` (leque, setor, feixe, linha de pé, círculo, esfera) antes de escrever outra; uma por golpe, no lugar de uma faixa que já existia.
- Arma nova no combo aéreo: uma linha em `Juggle.KITS`, um caso em `Sample.aloft`, `strike` e `touch`, uma em `Coda.ARMS`, o rastro em `Ink` e a duração em `Impact.tail`.
- Verbos usados: também emendar (Espada), esperar (Vigília), varrer (Farol).
- Arma longa erguida entra na cabeça se `bel` passa de cerca de 104 com o punho alto: meça antes de assar.
- Momento do Arco: uma linha em `combat/Quiver`. Gesto sobre a tensão precisa ser composto do tronco para cima, com o arquivo de máscara em `skill/data`; de corpo inteiro ele fica por baixo.

## Regra 0.10.38: arma que divide a técnica com outra
- Mesma `Arms.Art`: dê um caso em `Profile.guide`, em `Powers.root` (poderes) e em `Encore.clip` (segundo tempo do G); sem eles a arma lê o guia ou procura clipes que não existem.
- Golpe com mais de um contato: reduza `Sample.worth`, que vale por contato. Efeito que fecha depois do corpo: `Sample.later` duas vezes (contato e prazo) e `Technique.echo`, que fere sem abrir o segundo tempo.
- Peça de chefe: uma linha em `equip/Trophies.OF`.

## Regra 0.10.42: efeito em matéria (piloto Ezran)
- Cena nova de peso nasce como receita (`tools/vfx/README.md`), não como folhas no Java. Reaproveite matéria e malha antes de criar outra.
- A camada de contato aparece inteira no tick do dano; só o enfeite pode correr depois. O que cai recebe o prazo do servidor, nunca um número suposto no desenho.
- Volume vem de malha fechada com normal, relevo e contorno. Brilho é a mesma malha outra vez, com vida mais curta.
- Ganho alto somado em várias camadas vira mancha branca: escureça primeiro o halo do chão, depois a lava, e só então tire peças.
- Lugar seguro se lê pelo desenho, sem depender de cor, e nada brilhante entra nele.

## Regra 0.10.47: poder que o chefe sente
- Sintoma: habilidade sem efeito em chefe. Causa: recuo, puxão e prisão morrem na resistência a recuo. Regra: use `combat/Lei` (`slow` para o tempo, `pull`, `raise`, `drop` e `fell` para o peso), nunca `setDeltaMovement` nele. Só o preparo se cancela, nunca o golpe que já saiu.
- Quem lê o relógio de uma criatura no cliente passa por `Lei.part(e, pt)`.
- Distorção de tela é da `client/render/Lente`. O modo WARP do Photon não se usa. Espécie nova: um caso no sombreador, um em `put`, um em `tools/vfx/lente/roteiro.js`, e olhe a prévia antes de compilar.
- Quando a segunda tecla decide o fim, a cena e o som do fim são separados dos da abertura.

## Regra 0.10.54: Ruptura de cada arma
- Arma nova pede o clipe `<arma>_novo_ruptura` (`tools/blender/gestos_ruptura.py`), nascido da pose de carga, uma linha em `Breach.trail` e `Breach.voice` e uma cena em `BreachScenes.own`. O último contato é o que rompe; `Links.last` diz quando.
