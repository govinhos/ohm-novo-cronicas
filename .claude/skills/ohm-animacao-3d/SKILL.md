---
name: ohm-animacao-3d
description: Animar o jogador com Blender e Epic Fight, articulações, apoios, expressões e peso de criaturas, passageiros e montarias em OHM.
---

Em client/render procure DevoradorModel, RastejanteModel ou art/CarriageModel. Localize a origem do tempo e o estado da entidade antes de alterar ângulos.

- Divida o gesto em preparação, contato, transferência de peso e recuperação. Escolha o ponto que permanece fixo em cada apoio. Calcule a pose relativa ao pai e restaure a pose base antes de aplicar a animação. Não acumule rotações por quadro.
- No Devorador, mantenha os ganchos apoiados enquanto tórax e quadril sobem. Compense a rotação do corpo nas pernas e canelas. A mandíbula e as placas respondem com atraso. Na carruagem, use o banco como referência da pelve e acompanhe a oscilação nos ombros.
- Interpole entre estados da entidade. Preserve o instante de contato definido pelo combate. Evite guardar o progresso individual em um modelo compartilhado entre criaturas. Ao recarregar, derive a pose da fase atual.
- Antes de adotar outra biblioteca, identifique qual articulação ou transição ela resolve e como manter a cena funcional na configuração suportada.

## Lição 0.8.0
- O fim do preparo precisa de uma parada legível: recolha a cabeça e segure nos últimos 28% antes do bote.

## Referência permanente dos ataques
- Siga `ohm-combate`, seção "Referência permanente". O corpo lê o mesmo `Cue` do sinal: preparo, parada legível e bote das criaturas da 0.8.0 são o padrão para toda espécie nova.

## Regra 0.10.0: golpe próprio no Epic Fight
- Fonte em `tools/anim/golpes.py`; nunca edite o JSON. Rode `--medir` e corrija mão fora do cabo, pé solto e lâmina no corpo antes de gravar.
- Golpe de combo é `ComboAttackAnimation`; corpo de técnica é `ActionAnimation`, que não fere nem cobra. O dano fica no servidor, no tick do contato (`Gestures.Move`, `Arms.Aid.hit`), que inclui a ligação.
- Não copie animações do Epic Fight: são de uso reservado.
- Tempo da técnica vem do doc (preparo, contato, livre): ligação + quadro do contato, × 20, tem de cair no tick de `Gestures.Move`. Mudou um, confira o outro.

## Lição 0.10.4
- Tensionar andando: animação composta do Epic Fight, com o arquivo irmão `data/<nome>.json` (`COMPOSITE_LAYER`, máscara `root_upper_joints`). As pernas continuam do jogo.
- Rastro de arma: leia a pose real da mão a cada tick e corte pela janela de contato (`trilhas.json`). Trajetória desenhada à mão não acompanha o corpo.

## Lição 0.10.5
- Mira vertical numa pose composta: gere o mesmo clipe em faixas (`tools/anim/arco.py`, FAIXAS) e troque no servidor com folga na divisa (`Bow.band`).
- Gesto que não pode cobrir um golpe usa prioridade MIDDLE no arquivo irmão; HIGHEST só quando ele é a própria ação.

## Lição 0.10.8: peça presa ao corpo do Epic Fight
- Arm_ e Hand_ têm o eixo y para baixo, Hand_ nasce no cotovelo. O Epic Fight aplica uma articulação por camada: use uma classe por articulação (`NharBody`) e registre cada uma em `compat/EpicFightLooks`.

## Lição 0.10.9: movimento fora do mundo e golpe que nasce da esquiva
- Prévia de habilidade: `client/render/Marionette` lê os mesmos JSON que o combate toca e monta o corpo por juntas, sem criatura e sem Epic Fight. `Rehearsal` encena com as tabelas `Powers` e `Numbers`. Habilidade nova aparece se o clipe tiver o nome de sempre (`skill/poder_<via>_<n>`).
- O arquivo guarda cada matriz por linhas e em relação à junta de cima; transponha antes de usar.
- Golpe que segue a esquiva: ouça `COMBO_ATTACK` do Epic Fight e cancele o golpe comum (`EpicFightServer.readyPivot`). Trocar a animação depois de começada dá dois custos.
- Parada no contato mexe só no desenho de quem bateu (`EpicFightPose.hold`); o relógio do golpe no servidor não espera.

## Golpe de arma e técnica de corpo inteiro (aprovado na 0.10.11)
- O método inteiro está em `ohm-golpes`. Use-a sozinha para esse trabalho.
- 0.10.14: membro novo que imita o golpe lê o relógio da cena do servidor, não a pose da arma. Cada par de braços tem atraso próprio, e o corpo acompanha com tronco e cabeça.

## Lição 0.10.15: corpo inteiro no ar
- `corpo.py` aceita `flip` (cambalhota) e `roll` em volta do quadril, zero nos clipes antigos. A arma e os membros continuam articulados por cima do giro.
- No ar o clipe não move o jogador: `move_vertically` falso e `px`, `py` em zero. Quem dá altura é o servidor; os dois juntos brigam.
- Queda de duração incerta: a pose do mergulho segura até o chão chegar e o pouso é outro clipe, com os joelhos dobrando.
- Reação de quem apanha: `client/render/Flinch` inclina qualquer modelo dentro de `RenderLivingEvent`, sem tocar no modelo da criatura, e desfaz o giro no fim por causa da sombra.

## Lição 0.10.16: deslocamento instantâneo
- Sintoma: um impulso para cima dava altura, mas o corpo logo voltava ao chão. Regra: na sequência o servidor manda o lugar a cada tick e o cliente anda até ele uma vez por tick (`client/Airborne`). Não some velocidades.
- O alvo na tela atrasa três ticks por causa da interpolação do jogo. Ponha-o no mesmo passo com `lerpTo(..., 1)`, senão os dois corpos se separam na queda.
- Corpo que some: cancele `RenderLivingEvent.Pre` com prioridade HIGHEST, antes do Epic Fight. Rastro: `Marionette.shade` desenha a silhueta na pose do próprio clipe, em cor chapada e por menos de meio segundo.

## Combate humanoide com Blender
- Use Blender 4.5 LTS em segundo plano para animar o jogador. Consulte tools/blender/README.md. Blockbench continua útil para a geometria. Blender é ferramenta de autoria, sem dependência no JAR.
- Fonte da Marreta e da Foice Colossais: `tools/blender/gestos_*.py`. Preserve a empunhadura, a raiz, os apoios, as janelas do Epic Fight e a autoridade do servidor. Gerar o arquivo não é validar em partida.

## Lição 0.10.17: juntas de quem apanha
- `client/render/Joints` guarda molas por criatura. O modelo só lê os números no fim de `setupAnim`, depois de `resetPose`: nada se acumula. Espécie nova: um método `cede` no modelo e o nome em `Joints.jointed`.
- Pata no chão: baixe o tronco e dobre perna e canela em sentidos contrários. No ar, a mesma perna só balança.

## Regra 0.10.18: coreografia nasce no Blender
- Sintoma: infraestrutura nova e golpes quase iguais. Causa: a passada só mudava o tempo das poses antigas. Regra: arma prioritária ganha poses, apoios e trajetórias novas em `tools/blender/gestos_<arma>.py`; `bash tools/blender/passada.sh` regenera tudo e só grava se todos saírem inteiros.
- Um clipe tem um só gerador. Ao levar uma arma ao Blender, tire-a do gerador antigo no mesmo commit.
- Chave de impacto (`bate`) entra com velocidade, nunca com curva que freia antes do contato. `rebote` vem depois dele.
- Parada no contato troca o tempo só entre o começo e o fim do desenho de cada quadro (`EpicFightPose.show` e `restore`). Nunca deixe esse tempo chegar ao tick.
- Recuperação depois do chão: em `Joints`, o ponto de repouso das molas desce e volta, corpo primeiro e cabeça por último. Criatura de peso (Devorador) gira pouco; placas, pescoço, mandíbula e patas respondem por ela.

## Lição 0.10.19: a direção do golpe se prende no começo
- Sintoma: golpe aéreo no vento. Causa: o Epic Fight congela a direção do corpo (`modelYRot`) quando o golpe começa, e o OHM continuava movendo o jogador em volta do alvo. Regra: quem move o corpo durante um golpe também o vira, com `EpicFightServer.face` no servidor e `EpicFightPose.face` no cliente.

## Lição 0.10.20: inércia
- Golpe pesado no chão (`bate` com 5 graus ou mais) ganha sozinho a curva `inercia`, para o lado em que a haste corria. Ela começa depois do contato e zera no fim do clipe; não a repita à mão nas chaves.
- Ligação entre golpes cresce só quando o corpo vem de outra pose (`Sample.bridge`). Em sequência é zero, porque o clipe já começa onde o anterior acabou.

## Regra 0.10.26: chefe no Blender
- Movimento de chefe sai de `tools/blender/chefes.py`. Se o pé não alcança o apoio, suavize a pose; não aumente o amortecimento da conta.
- Peça solta (sino, roda, placa) é desenhada no lugar que o servidor usa, com a própria malha, e some do corpo no mesmo tick.

## Regra 0.10.27
- Troca de movimento passa por `client/render/Blend`: chame com a pose pronta e antes das juntas. Do preparo ao contato não há passagem.
- Em `chefes.py`: `pes` leva a ponta de um braço por um caminho, `prende` devolve o apoio aos poucos e `CEDE` impede a cabeça de entrar no chão. Meça antes de compilar.
- Altura que o jogo dá ao corpo (`Devourer.sink`) e a pose que se agarra à borda usam a mesma conta nos dois arquivos.

## Regra 0.10.28: chefe humanoide no Blender
- Em `chefes.py`, declare a criatura em `ARMADO`: a mão segue o cabo e a lâmina tem direção e fio próprios, com trava no chão. `crava` libera a ponta quando ela deve entrar na pedra. Leia a medida de lâmina dentro do corpo antes de aceitar.
- Se o movimento já traz o corpo inteiro, devolva `posed()` verdadeiro: o modelo troca respiração por andar em vez de somar os dois.

## Regra 0.10.29: monstro novo de corpo inteiro
- Comece por `tools/bb/corpo.py` (osso com giro, `liga` entre dois pontos, lado espelhado, camada acesa) e por `cria01029.py` ou `cria01027.py` como exemplo. O osso que dobra fica sem giro; quem é inclinado é o pedaço parado preso nele. Assim a conta dos pés não muda.
- Corpo que torce mais de 15 graus leva os pés junto em passo curto (`segue`, em `chefes.py`). Preso no lugar, o pé fica até 20 px longe do chão.
- Pendurados (antena, cauda, palpos, dedos) saem de `segue`, a partir das chaves do corpo: não os anime um a um.
- Meça também o que entra no chão com o corpo abaixado: presas, cauda e ponta da pinça, não só os pés.

## Lição 0.10.30
- Encurtar só o preparo de um clipe pronto: `tools/anim/apressa.py`; mude junto `Four.wait` ou `OrunFour.wait`.
- Retoque leve num `.bbmodel` aprovado: script que soma cubos aos grupos existentes (`tools/bb/cria01030.py`), sem refazer movimentos.

## Lição 0.10.30.1: peça pelo nome
- Sintoma: o jogo fechou ao desenhar o Iven. Causa: código comum aos colossos pediu a peça `raiz`, e a malha dele usa `raiz_iven`. Regra: antes de mexer numa peça em código comum, procure o nome em todas as malhas que passam por ali (`addOrReplaceChild` em `client/render/bb`). `ColossoModel.part` agora avisa no log em vez de lançar exceção.

## Lição 0.10.36: peça na mão durante um gesto de um braço só
- Gesto que não usa a arma: máscara `left_arms_body` (braço esquerdo, peito e cabeça). A mão direita continua do jeito de cada arma, sem pose própria por família.
- O objeto fica preso ao antebraço (`Hand_L`), não à `Tool_L`, que é da arma de par. O rumo dele por momento sai de `tools/anim/pocao.py --medir`.

## Lição 0.10.41: queda do jogador em golpe final
- `tools/anim/finais.py` gera um clipe por jeito de morrer, com contato em 2,1 s, e mantém corpo e lâmina acima do chão. Chefe novo escolhe um em `Palco.fate`.
- O gerador regrava `item_skins/sabre_veu.json`: desfaça esse arquivo depois de rodar.

## Regra 0.10.54: medir gesto do Blender
- `tools/blender/confere.py <sufixo>` mede pé, mão, lâmina no corpo e lâmina no chão sem gravar. Pé que solta mais de 0,25 pede um passo intermediário antes.
