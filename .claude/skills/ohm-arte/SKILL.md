---
name: ohm-arte
description: Traduzir o artbook de Aevyr em silhuetas, paletas, blocos, arquitetura e texturas de OHM.
---

Consulte GPT/03-DIRECAO-ARTISTICA/IDENTIDADE.md e a prancha necessária em GPT/10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas. Escolha três características que precisam sobreviver à tradução para o jogo. Em Havenfall, telhados escalonados de ardósia, arcos claros e estandarte azul com lanterna dourada orientam a chegada à Guilda.

- À distância, resolva o contorno e a hierarquia de luz. Na escala da rua, diferencie materiais pela forma das juntas, pelo desgaste e pelo uso. Reserve inscrições e costuras para perto. Preserve volumes voxel e leitura sem shaders.
- Para viajantes, acompanhe a aparência escolhida do editor ao assento, à caminhada e à luta. Use Sylvari, Miri e Tauren para raciocinar sobre proporções extremas e encaixes.
- Procure materiais existentes em client/render/art/Mat e a origem das texturas em tools. Quando houver gerador, mantenha fonte e recurso final coerentes. Evite gravar a iluminação de um único plano em uma textura reutilizada.
- O âmbar da lanterna reaparece nas janelas. Em combate, a abertura física das placas distingue a vulnerabilidade da luz ambiente.

## Lição 0.6.7 (parecer 014): barras coladas
- Causa: a barra do chefe era empurrada para a direita da vida e só descia abaixo de 120 de largura. Regra: meça as caixas inteiras (jogador e inimigo), centralize o inimigo na tela com 20 de folga; sem espaço, desça o conjunto inteiro 12 abaixo do jogador (`OhmHud.band`). Nunca comprima contra a borda.

## Lição 0.7.0 (doc 015 §4): paleta de interface
- Carvão azulado no fundo, marfim no texto principal, cinza claro no secundário, ouro só para foco, jade/coral sempre com símbolo (▲/▼) para variação, violeta para inscrições. HUD nos cantos de baixo, chefe pequeno no alto, centro livre para sinais do inimigo.

## Lição 0.7.2: estudo antes do desenho
- Todo experimento visual registra em `GPT/10-ARTES-CONCEITUAIS/<versão>/`: referência, decisão de interação que ela inspira, desenho próprio e estados (foco, indisponível, compacto). Serifa e enfeites reutilizáveis em `client/ui/Serif`.

## Referência permanente dos ataques
- Siga `ohm-combate`, seção "Referência permanente". Azul, vermelho e âmbar, com as formas da 0.8.0, são reservados aos golpes. Espécie nova muda silhueta e matéria, não o código visual; cenário e interface não usam essas formas.

## Lição 0.9.1: sinal e escala
- Sinal de missão muda a forma junto com a cor (`Quest.Mark`, ícones em `tools/gen_marks.py`). Nunca use as formas nem as três cores dos golpes.
- Sintoma: povo pequeno aparecia com altura normal. Causa, lida no Epic Fight 21.17.3.1: ele desenha o corpo dentro de `RenderLivingEvent.Pre` e cancela o resto, então `PlayerRenderer.scale` nunca roda. Regra: tamanho e postura do jogador entram na pilha em `AvatarHooks`, antes de `render`, e em um lugar só. Colisão e altura dos olhos ficam iguais para todos.

## Regra 0.9.2: página que cresce
- O livro mostra só o que foi visto e diz que falta algo, sem dizer o quê. Retrato de criatura em `client/ui/Figure`, nunca um segundo desenho.

## Regra 0.9.5: peça do Blockbench
- O `.bbmodel` de `arte/blockbench` manda; nunca edite `client/render/bb` nem o JSON da arma à mão. Passos em `docs/GUIAS/blockbench.md`. Confira por conta antes de compilar: pés no chão, alcance do golpe e medidas inteiras.

## Regra 0.9.7: modelo que chega pronto
- Confira de que lado está a direita do personagem antes de importar: no Blockbench e no jogo, com a frente em −z, ela é o x positivo. Compare com as vistas pela bolsa ou pelo livro.
- Armadura precisa passar da segunda camada da pele. Dois cubos de cor diferente a menos de 0,02 no mesmo plano piscam: afaste um deles.
- Pano longo preso ao tronco termina no quadril; o resto pertence a cada perna.

## Lição 0.10.14: três vias que não se confundem
- Aethr: fendas, geometria e escuro no centro, com pedaços de chão parados no ar. Nhar: osso, tendão e placa, sempre com volume. Orun: matéria viva. Se a cena ficar igual ao trocar a cor, a forma ainda não é própria.
- Suprema abre o quadro no corpo ou no céu e termina larga, com o inimigo visível.

## Lição 0.10.15: Aethr
- Aethr concentra a luz antes de soltá-la. Até o golpe a cena é escura, com fio aceso na beira e pedaços do lugar suspensos; o claro dura poucos ticks. Rasgo e céu têm textura própria (`costura`, `abobada`); não use a faixa de luz dos cortes para representar espaço.

## Regra 0.10.16: vida dos inimigos
- No alto, uma barra por vez, só para boss e miniboss. Os demais usam a placa de `client/hud/Plates`, pequena, sobre a cabeça, só na luta, à vista e perto.
- Categoria tem nome, cor e símbolo (● comum, ◆ elite, ◆◆ elite pesada); nunca só a cor. Postura só em quem está em foco, crescendo do meio, para não parecer vida.
- Placa que cobriria a mira ou outra placa sobe; sem espaço, some. Em grupo, só as três primeiras têm nome.
- Impacto conjunto: pressão rente ao chão, lajes na borda, um risco vertical na hora exata. O meio fica livre para os corpos.

## Regra 0.10.17: aviso de combo rompido
- Fica na placa do inimigo, em dois colchetes âmbar que apertam e se partem, com texto. As formas âmbar no chão continuam só dos golpes.

## Regra 0.10.18: quadro de impacto
- Contraste antes de brilho: a mancha escura dá o contorno, o núcleo claro é pequeno. Marreta esmaga (farpas curtas e ar que fecha para dentro); Foice abre (uma incisão na tangente, faíscas só na saída).
- Dura de 20 a 45 ms, no ponto do contato, nunca na tela inteira. Com conforto baixo fica só a mancha discreta. Azul, vermelho e colchetes âmbar continuam livres.

## Lição 0.10.19: arma longe da mão
- Sintoma: a Foice flutuava ao lado do corpo. Causa: haste desenhada em x = 13 e exibição calculada para x = 8. Regra: arma com haste fora do centro passa `eixo` a `exibe` (`tools/bb/cria024.py`); a de duas mãos fica reta, sem os 10 graus. Confira por conta que punho e topo da haste caem em (0, ~0, z) na mão.

## Regra 0.10.44: ícone de habilidade é uma frase
- Sintoma: o criador não sabia o que a habilidade faria pelo sinal de 11 × 11. Regra: o ícone mostra quem faz, a quem e para onde. Marfim é o jogador, cinza-azulado é o inimigo, a cor é o efeito e a seta é o movimento. Uma ideia só, silhueta própria, sem depender da cor.
- Escreva antes o resumo de poucas palavras (`ohm.caminho.resumo.*`); o ícone desenha esse resumo. Pinte em `tools/gen_poderes.py` (64 × 64), registre em `PowerMark.PAINTED` e confira na folha a 18 px, o tamanho da HUD.

## Lição 0.10.48: função que o criador não encontra
- Sintoma: ele não achou a árvore de habilidades. Causa: um botão pequeno entre seis iguais, com nome poético ("Caminhos"), que sumia sem Manifestação escolhida. Regra: função importante tem nome comum, lugar fixo que nunca some, tecla própria e a tecla escrita no botão.
- Tela com muitas funções: as mesmas abas em todas as páginas (`Plate.tab`), uma só ação em dourado cheio por assunto (`Plate.main`) e ajustes técnicos em página separada.

## Regra 0.10.50: retocar modelo gerado
- Peça nova entra no fim da função que monta o modelo: a semente das texturas segue a ordem, e inserir no meio muda o pano inteiro que o criador já viu. Depois rode `tools/vfx/previa/ezran.py` para a prévia usar o mesmo corpo.
- Texto novo entra em um arquivo `tools/textos_*.py` chamado por `gen_lang.py`. Arquivo que escreve direto no idioma é apagado na próxima geração.

## Lição 0.10.52: golpes que parecem o mesmo efeito
- Sintoma: vários golpes de perto eram um clarão com anel. Causa: todas as camadas nasciam no mesmo ponto, quase brancas, e a soma apagava a forma.
- Regra: o centro usa a cor do corpo, só uma camada usa a do gume, e cada golpe tem uma silhueta que se reconhece sem cor. Compare os golpes lado a lado numa grade antes de ajustar um só.
- Projétil e criatura de matéria usam `client/vfx/Solid` com as malhas dos efeitos, não blocos girados.
