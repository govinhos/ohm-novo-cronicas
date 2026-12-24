# Direção visual · o fio desenha o golpe

Leitura das nove referências de EFN Enhance enviadas pelo criador. Criar arte, texturas, poses e sons próprios de OHM. As imagens de terceiros ficam fora do repositório. A referência é a escala do gesto, o contraste do rastro e o instante em que a energia se solta.

## Lua de Cobre · roteiro para animação

| Referência | Traduzir para o jogo |
|---|---|
| 1–2 | A ponta sobe atrás do ombro e desce em diagonal. Uma fita larga com borda de pincel seco afina até desaparecer na cauda. No retorno horizontal a mão corre pela haste. Deixar espaço entre os dois planos. |
| 3–4 | Abaixar a bacia, plantar o pé e recolher a haste junto ao ombro. Por um instante só se vê a arma. O som do fio termina e ouvimos a mudança de pega. |
| 5 | No clímax de Anel Mudo duas curvas nascem de lados opostos da borda e se cruzam atrás do alvo. Espaço transparente diante do rosto. Fechar uma vez, sem cobrir a tela. |
| 6 e 8 | Mesma onda de referência. Usar um arco dominante de cobre com nervuras escuras e duas marcas finas que se desfazem de fora para dentro. Vincular a extensão à área efetiva. |
| 7 e 9 | Um risco rente ao chão denuncia o pivô. No contato confirmado, duas lascas diagonais claras e faíscas curtas apontam a direção de saída. Erro só desloca ar. |

No G, preparar por 0–3 ticks, traçar o aro em 4–7, alcançar a borda no 8 e esvaziar o centro imediatamente. Ajustar ao clipe real. A câmera acompanha o ombro, sem retirar controle ou mover a mira. Reservar vermelho e azul saturados para ameaças inimigas.

## Décima Batida e Manifestações

Marreta deixa um sulco curto de poeira junto à cabeça. Na queda a faixa fica estreita e acelera. No tick 14, comprimir o corpo e abrir uma coroa baixa de fragmentos no material atingido. No 24, o eco sobe do mesmo ponto, mesmo se o jogador já saiu. Grave curto e estalo de pedra separados. Sem quebrar terreno. Guarda soa metálica, erro no ar termina com o esforço do corpo. Preservar sons-base de grimório, cajado e foco.

- Aethr suspende lascas marfim e comprime a trajetória no retorno da massa. Tirar graves antes da pancada.
- Orun conduz água verde-mar e fratura o gelo em sequência. Um estalo acompanha a frente da fratura. Toda área futura oferece água, calor, ar e terra acessíveis.
- Nhar abre dedos de osso e ameixa atrás do ombro. Ouvir duas articulações em tempos diferentes. A mão acompanha o cabo durante a recuperação.
- O dano pertence ao servidor. Derivar o rastro da pose interpolada, nunca usar uma partícula para decidir colisão. Limpar ao interromper, trocar, morrer ou sair. Evitar som duplicado entre previsão e confirmação. Reduzir primeiro camadas secundárias de aliados distantes. Preservar silhueta e avisos sem shaders.

## Ferramentas e custo

1. [Blockbench](https://www.blockbench.net/) para forma, pivôs e peças de Nhar. Adaptar clipes ao esqueleto realmente usado no projeto. Não presumir importação direta de animação do jogador.
2. Começar pela [trilha do Epic Fight](https://github.com/Antikythera-Studios/epic-fight.github.io/blob/main/docs/Guides/Weapons/page3.en.md). Conferir o formato da versão instalada. Associar junta, extremos, textura com transparência e janela do golpe. Priorizar uma fita contínua. Usar geometria própria no cliente para ondas que se desprendem do fio.
3. [Photon](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/getting-started.html) é alternativa de autoria visual no Minecraft com LDLib2. Avaliar versões, licença, integração e custo antes de adicionar dependências. Nenhuma instalação ou abertura do jogo nesta tarefa. Se o caminho nativo atender, mantê-lo.
4. O criador pode avaliar depois no Atlas em câmera lenta e na Arena em velocidade real. Não rodar testes nem produzir renders automáticos.
