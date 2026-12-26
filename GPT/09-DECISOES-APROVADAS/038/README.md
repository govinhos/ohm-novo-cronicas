# 038 — OHM 0.10.19 · A arma na mão e o golpe no alvo

Escrita por Claude em 26/12/2026, no lugar do GPT e a pedido do criador, a partir do retorno dele sobre a 0.10.18 e da revisão que o GPT fez por leitura. Vale só na Arena, com J, como as anteriores.

## O que o criador viu (vem primeiro)
1. A Foice Colossal fica no ar, fora das mãos.
2. No combo aéreo, às vezes parece bater no vento.
3. Todo golpe aéreo deve ir para o inimigo suspenso, como uma trava de mira.

## O que a revisão apontou
1. Impacto sem autor: o golpe de um aliado podia parar a tela de outro e calar o som dele.
2. Lançamento de miniboss sem consultar a guarda.
3. Quebra de combo no nono golpe, e sem aviso depois do ar.
4. Contato calculado do olho ao centro do corpo, e não pela arma.
5. Queda que pousava sem chão.

## Decisões
- Arma de duas mãos fica sobre o eixo da mão. Modelo, segunda mão, rastro e caixa de contato usam a mesma linha.
- No ar, servidor e cliente viram o corpo para o alvo do preparo ao fim do golpe. O jogador só troca de flanco entre golpes.
- A lâmina tem a primeira chance de acertar. O servidor confirma no tick seguinte, dentro da janela, uma vez por passagem.
- O servidor diz quem acertou quem. O lugar do contato sai da arma desenhada.
- A matéria atingida (carne, pedra, metal, armadura) muda lascas e som, nunca o dano.
- Miniboss só sobe na abertura dele. Chefe continua no chão.

## Fica para depois
Inércia do corpo entre golpes, transições adaptativas, imagens residuais, finalizações cinematográficas e um ragdoll mais físico. Espada Grande, Lança, Lâmina Curva, Punhos, Arco e armas mágicas só depois que o criador aprovar a Marreta e a Foice.
