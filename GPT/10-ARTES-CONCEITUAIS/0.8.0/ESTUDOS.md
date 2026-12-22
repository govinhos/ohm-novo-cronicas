# Estudos visuais da 0.8.0

Método: referência, **decisão de interação** que ela inspira e solução própria do OHM. As referências vêm do conhecimento geral
dos jogos, não de capturas analisadas nesta versão. Nada foi copiado. Os desenhos estão no código; nenhum foi visto em jogo pelo Claude.

## 1. Sinais de ataque
- **Referência:** Sekiro (o perigo tem sinal próprio e pede outra resposta).
- **Decisão que inspira:** forma, lugar e movimento dizem a resposta; a cor só confirma.
- **Desenho do OHM:** azul são dois arcos presos à mandíbula que se encontram no instante do aparo; vermelho é um V no dorso e uma
  faixa no chão até o fim real; âmbar é um anel ou leque que se interrompe onde a pedra protege.
- **Estados:** mirando (tracejado, setas paradas) · travado (cheio, setas correndo) · contato (claro) · cortado por obstáculo.

## 2. Cartão âmbar
- **Referência:** Souls (cobertura e posição valem mais que o escudo contra golpes de área).
- **Decisão que inspira:** ensinar o abrigo, não um botão.
- **Desenho do OHM:** anel partido com uma pedra na abertura. `textures/gui/licao_ambar.png`, gerado por `tools/gen_lesson.py`.
- **Estados:** os mesmos dos cartões azul e vermelho; na revisão, é o terceiro.

## 3. Mira
- **Referência:** Souls em terceira pessoa (a câmera serve ao alvo, a marca de trava mora no inimigo).
- **Decisão que inspira:** o centro da tela nunca se move.
- **Desenho do OHM:** traços claros com contorno escuro. A trava é outra marca, quatro cunhas em volta do peito do alvo.
- **Estados:** neutra · usar (cantos dourados) · inimigo (diagonais) · fora de alcance (aro partido).

## 4. Par de armas na HUD
- **Referência:** Phantom Blade Zero (duas armas como um conjunto só).
- **Decisão que inspira:** a reserva só chama atenção quando pode agir.
- **Desenho do OHM:** arma em uso grande com filete dourado; reserva menor; losangos de Ressonância sempre sob a espada.
  Segue o protótipo `018-INTERFACE/018-Estudos.html`.
- **Estados:** troca (nome por 1,5 s) · abertura (contorno pulsando, F e tempo restante) · recarga da estocada · uma arma só (sem F).

## 5. Trilha do Mirante
- **Referência:** Souls (atalho de volta e recompensa à vista do próximo desafio).
- **Decisão que inspira:** o desvio termina olhando para o lugar da luta.
- **Desenho do OHM:** subida de dez blocos, carroça tombada, acampamento frio, patamar com a haste da lança; a volta desce em
  degraus até a fogueira.
- **Estados:** antes das três lições (recusa curta) · examinado · ponta recolhida (a haste fica).

## 6. Ramo do moinho — apenas planejado
Não existe no código. Fica registrado como próximo desvio possível, a decidir pelo GPT e pelo criador.
