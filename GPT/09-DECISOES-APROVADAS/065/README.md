# 065 · OHM 0.10.46 · Chefes ao ar livre, câmera livre e a Forma que se caça

Pedido do criador em 28/12/2026: entradas mais longas e épicas, na linha do The Illusioner; quase todos os chefes em lugar aberto; finalização sem nada na frente da câmera e sem a arma caindo nela; fim do contorno vermelho no alvo e da aura branca na carga; transformação do Nhar refeita; efeitos das habilidades menos feios. O Aethr é da 0.10.47, em outra conversa.

## Entrada em seis tempos, cerca de 14 segundos
Sala fechada (0), as paredes caem para fora e o horizonte aparece (tick 44), sinais do chefe no lugar já aberto (44 a 110), o primeiro sinal do corpo (110), a chegada (158), o nome (184), o controle (280). O lugar muda antes do chefe: `Palco.opens()` e `Palco.sign()`. Pula-se como antes; a repetição começa no tick 108. O Devorador usa o mesmo desenho com relógio próprio. A do Ezran ficou igual.

| Chefe | Lugar | O que se ouve e se vê antes dele |
|---|---|---|
| Último Badalo | adro com a torre partida e casas | badaladas mais perto, a sombra dele cresce no chão |
| Quebra-Rodas | açude seco com a barragem | poças que brotam cada vez mais perto do meio |
| Dorso-de-Cobre | pedreira em degraus com o guindaste | algo pesado descendo os degraus |
| Iven | ponte partida sobre o rio, casas nas margens | a lâmina, e a névoa que atravessa |
| Devorador | mata morta | o chão treme e raízes estalam |

O limite da luta continua o mesmo, invisível acima do resto de muro. Formas em `yard/Paisagens`, uma por terreno.

## Golpe final
A lente escolhe um lado uma vez só, de preferência o da mão vazia, medindo se há parede. Depois do contato fica atrás de quem caiu, com o chefe de pé ao fundo. Antes ia para cima da pessoa, e nos grandes esse ponto fica dentro do corpo deles. Do contato em diante a pessoa é desenhada sem nada nas mãos; o inventário não muda.

## Forma Primordial
Transformação de um segundo e meio: três espasmos, cada um racha mais o chão e deixa a ossatura maior; braço no segundo, garra no terceiro, e o rugido. Na forma: cada golpe que fere a estica 14 ticks, até 26 segundos; com seis acertos a outra garra acompanha cada talho; a tecla de novo sacrifica a forma numa explosão de raio 4 a 7 e dano 10 a 30, conforme os acertos.

## Efeitos
Orun e Nhar do novo combate saem de 30 receitas em matéria, no mesmo método do Ezran. Carga das armas sem cúpula, espiral nem tubo: fio aceso, terra puxada, lascas.

## Propostas, não aprovadas
Lutar contra os chefes no mundo da campanha, e não só na Arena de testes; som ambiente próprio de cada lugar.
