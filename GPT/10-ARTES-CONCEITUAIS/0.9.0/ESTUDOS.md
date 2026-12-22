# Estudos visuais da 0.9.0

Método: referência de RPG, **decisão de interação** que ela inspira e solução própria do OHM. As referências vêm do conhecimento
geral dos jogos, não de capturas analisadas nesta versão. Nada foi copiado. Protótipo de partida:
`019-INTERFACE/019-Patio-da-Lanterna.html`. Os desenhos estão no código; nenhum foi visto em jogo pelo Claude.

## 1. Árvores de técnicas (`client/ficha/TreeView`)
- **Referência:** Black Myth: Wukong e Sekiro (cada nó muda um gesto, não só um número).
- **Decisão que inspira:** antes de pagar, o jogador lê como executar, o que muda e o que falta.
- **Desenho do OHM:** seis nós em losango por família, com o básico no alto e o domínio embaixo; Viajante em três trilhas. O detalhe
  fica fixo à direita, em vez de flutuar sobre o nó. Ícones em `textures/gui/no/`, gerados por `tools/gen_nodes.py`.
- **Estados:** ◆ aprendida · ◇ disponível · × falta requisito ou ponto · foco · confirmação de compra · refazer permitido ou não ·
  dois conjuntos guardados. A forma diz o estado; a cor só repete.

## 2. Pátio e relatório (`client/yard`)
- **Referência:** Sekiro (treinar com o adversário real) e jogos de luta (repetir um golpe só).
- **Decisão que inspira:** tentar de novo custa um botão, e o relatório separa cedo de tarde.
- **Desenho do OHM:** folha de duas colunas: exercício à esquerda, ajustes à direita. Só aparece no relatório o que foi medido.
- **Estados:** preparo com contagem · em curso · terminado · longe do pátio · chefe ainda não vencido · experimentando um nó.

## 3. Guia da Lanterna (`client/hud/GuideScreen`)
- **Referência:** Nioh (muitos sistemas que precisam de consulta rápida).
- **Decisão que inspira:** a página nasce quando o assunto aparece, e o que falta não é anunciado.
- **Desenho do OHM:** livro ao lado do objetivo com ponto dourado; páginas curtas com as teclas reais do perfil; botão para praticar.
- **Estados:** página nova · lida · fechada (não aparece) · icone desligado em `config/ohm-controles.txt` · escondido em luta e conversa.

## 4. Experiência ganha (`client/hud/LanternHud`)
- **Referência:** Souls (a recompensa aparece depois da luta, no canto).
- **Decisão que inspira:** progresso não interrompe leitura de ataque.
- **Desenho do OHM:** linha curta sob o objetivo, só depois do encontro resolvido.
- **Estados:** ganho · grau novo · nível novo · página nova.

## 5. Bruma (`client/render/BrumaRenderer`)
- **Referência:** The Witcher 3 (montaria com nome e temperamento, chamada por assobio).
- **Decisão que inspira:** chamar deve parecer chegada, não aparição.
- **Desenho do OHM:** égua da família dos cavalos da caravana, mais leve, sela, alforjes e três mantas. Fôlego só aparece ao galopar.
- **Estados:** chegando · parada · trote · galope · cansada · fugindo de golpe · recusa com o motivo escrito.

## 6. Havenfall em quatro momentos (`client/sky/CityLight`)
- **Referência:** cidades de RPG com rotina (a hora se lê nas pessoas e nas janelas).
- **Decisão que inspira:** a cidade muda sem relógio na tela.
- **Desenho do OHM:** amanhecer, dia, tarde e noite só perto da cidade; a noite de Eldhollow continua na estrada.
- **Estados:** transição na estrada · dentro da cidade · pátio (luz fixa).
