# Estado: 0.10.6 · As Trilhas de Elar (24/12/2026)

Cumpre a orientação 028 na Arena. Só revisado por leitura; nada foi visto nem ouvido em jogo.

- **45 habilidades** (`combat/Powers`, `AethrTrail`, `OrunTrail`, `NharTrail`): os nove fundamentos da 0.10.5 mais 36 novas, nove delas supremas. IDs estáveis: 0 a 2 fundamentos, 3 a 8 laterais, 9 a 11 domínios, 12 a 14 supremas.
- **Teclas e Ímpeto** (`combat/Manifest`, `client/AethrKeys`): teclas 1 a 3 livres, sem repetição, e suprema na 4. Ímpeto de 0 a 100 com intervalo e teto da 028. Trocar o conjunto não devolve Ímpeto nem recarga; recusa não cobra.
- **Arma muda o poder:** as técnicas que ferem seguem o caminho da arma (corte cruzado, linha, arco, anel, ponto, estouro, corrente, círculo). `client/render/ArmSeals` desenha a assinatura de cada arma na matéria de cada poder. Supremas têm a mesma regra com qualquer arma e guardam o gesto dela.
- **Grupo** (`combat/Pact`): seis duplas e o trio. Na Arena, um parceiro de treino responde no lugar do segundo jogador.
- **Progressão** (`combat/Elar`): dez pontos, custos 1, 2 e 2, salvos à parte da maestria. Existe só a regra: Q06 a Q10 e as quatro provas ainda não foram escritas, então nada é entregue na campanha.
- **Desenho, gesto e som:** 36 técnicas por fase (`TrailShapes`), 36 animações (`tools/anim/poderes.py`), 49 sons sintetizados (`tools/gen_sounds2.py trilhas`). Nenhum `magia_*` mudou.
- **Tela** (`client/yard/TrailScreen`): três colunas por poder, sinal próprio de cada habilidade, texto, custo e a tecla. "Ver em cada arma" abre a ficha com as 24 armas.

**Precisa dos olhos e ouvidos do criador:** volume e timbre dos 49 sons; tamanho e brilho das supremas perto dos sinais azul e vermelho; leitura dos gestos em primeira e terceira pessoa; encaixe da tela em resoluções baixas. Reações de grupo com jogadores de verdade não foram exercitadas.

**Provisório:** dano, postura, recarga e Ímpeto são os do estudo.

**Fora desta versão, pedido novo do criador (24/12):** Orun combinando elementos (guardar dois e gerar um terceiro, com ar, terra e gelo), Aethr também com tempo, Nhar com mudanças maiores e magia sombria, e um quarto tipo no espírito da Especialização, liberado por missões secundárias. Proposta do Claude, não aprovada: efeito raro, com condição e preço. Precisa de orientação própria; sugestão para a 0.10.7.

**Skills:** ohm-engenharia, ohm-combate, ohm-animacao-3d.

## 0.10.6.1 · Complemento da 028 (24/12/2026)

Corrigido por leitura; nada foi visto nem ouvido em jogo.

- **A · Entrada e Arena:** as teclas de início podem ser escolhidas em Nenhuma. O botão do laboratório as equipa de verdade. Trocar poder fica travado durante a simulação. A reserva volta 2 s após o último gasto e o HUD mostra a espera. O relatório acumula toda ajuda usada na tentativa, não compara encontros ou poderes diferentes e identifica os modelos A e B. O treino de Nhar usa um Javali que repete a cabeçada.
- **B1:** marcas de Orun por autor (`Orun.mark`). Encerrar um jogador não apaga as do outro.
- **B2:** grupo não atravessa salas do Pátio. Resposta de quem saiu, caiu ou mudou de poder é descartada.
- **B3:** vapor e peso reservam a marca e esperam a garra por até 4 s quando existe quem a dê. Sem ela, sai a dupla. Nunca os dois.
- **C:** aviso e colisão iguais no corte cruzado; Frente cortada por parede e guarda só para o golpe que atravessa a faixa; fontes de água e calor exigem linha de visão; Memória da Pele guarda espécie e golpe, e a placa só anula aquele golpe; passo do Nhar separado por habilidade; flecha com curva programada tem indicador próprio.
- **D1:** o gesto que erra só passa pelo ar. O impacto toca uma vez por batida, no corpo ferido. Alvo que recusa o golpe dá um toque seco e não paga Ímpeto, marca nem efeito.

**Depende de avaliação do criador (D2 a D4):** timbre e volume do novo som de passagem, leitura do toque seco, peso dos gestos com arco tensionado e legibilidade das supremas de longe.
