# Estudos visuais da 0.7.2

Método: escolher uma referência, escrever **qual decisão de interação** ela inspira e só então desenhar uma solução do OHM.
As referências vêm do conhecimento geral dos jogos, não de capturas analisadas nesta versão. Nada foi copiado: formas,
textos, paleta e arte são do OHM. Os desenhos abaixo estão no código; nenhum foi visto em jogo pelo Claude.

## 1. Menu — a estrada antes do portão
- **Referência:** Elden Ring (tela de título: uma imagem, poucas palavras, muito silêncio).
- **Decisão que inspira:** a imagem ocupa o quadro e o menu se apoia nela; o foco é a única coisa que se move.
- **Desenho do OHM:** pintura `eldhollow.png` inteira, recorte por cobertura com foco em 63%/78% (carroça e portão sempre
  no quadro), sem esticar. Linhas nativas em EB Garamond, losango dourado no foco.
- **Estados:** foco (mouse e teclado são o mesmo foco) · indisponível (Continuar apagado sem mundo) · compacto (telas baixas).

## 2. Cartão de lição — azul e vermelho
- **Referência:** Sekiro (o perigo tem um sinal próprio e a resposta certa muda conforme o sinal) e Lies of P (a defesa
  exata vale mais que a defesa segurada).
- **Decisão que inspira:** ensinar no instante em que importa, uma vez, e deixar tentar de novo o mesmo golpe.
- **Desenho do OHM:** arcos que se fecham sobre uma estrela (azul) e rasgo em V (vermelho), os mesmos desenhos que aparecem
  no mundo como partículas. Cor e forma dizem a mesma coisa, para quem não distingue as cores.
- **Estados:** foco no botão · indisponível por 0,55 s (o clique do combate não fecha) · compacto sem o ícone (< 400×210).
- Arquivos: `textures/gui/licao_azul.png`, `licao_vermelho.png`, gerados por `tools/gen_lesson.py`.

## 3. Ficha — duas armas
- **Referência:** Black Myth: Wukong (retrato ao centro, equipamento em volta) e Phantom Blade Zero (duas armas como par).
- **Decisão que inspira:** a arma é escolhida pelo papel, não pela posição no cinto.
- **Desenho do OHM:** espaços **I** e **II** ao lado do retrato. Clicar num deles apaga o que não é arma e contorna em ouro o
  que pode ser escolhido. A marca I/II acompanha o item na bolsa.
- **Estados:** foco · escolhendo · vazio (numeral apagado) · sem armas (texto explica) · compacto (mesmos espaços).

## 4. Queda da estrela — vista aérea
- **Referência:** Elden Ring (a escala vem do chão reconhecível, não do céu).
- **Decisão que inspira:** mostrar o lugar antes do impacto, para a queda ter endereço.
- **Desenho do OHM:** câmera inclinada sobre a clareira; a imagem só corta para fora da carroça quando o terreno está
  montado. A Agulha não aparece antes do contato.
- **Estados:** esperando terreno (interior da carroça continua, sem tela cinza) · tempo esgotado em 20 s (segue e registra no log).

## 5. Crista de laje — passagem do tutorial
- **Referência:** Sekiro e Lies of P (o primeiro inimigo de cada mecânica ocupa a passagem).
- **Decisão que inspira:** o caminho fechado precisa ter causa no mundo.
- **Desenho do OHM:** o Sílex ergue a rocha ao sair do chão; ela desaba quando ele cai. Sem parede invisível.
- **Estados:** subindo em três fileiras · erguida · desabada. Voltar está sempre livre.
