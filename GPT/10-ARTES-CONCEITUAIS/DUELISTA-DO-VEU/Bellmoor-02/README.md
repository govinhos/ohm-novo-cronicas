# Iven • A quinta passagem

**[Apresentação interativa para celular](Bellmoor.html)** · Baixe e abra no navegador para assistir em câmera lenta e pausar no corte suspenso. O vídeo e as imagens estão incorporados. [Orientação 045](../../../09-DECISOES-APROVADAS/045/README.md)
Bellmoor 02 • Estudo de movimento, arena e combate para OHM

[Vídeo de 10 segundos](Iven.mp4) · [Cena no Blender](Bellmoor.blend) · [Segundas fases dos chefes](Chefes.md) · [Projeto anterior](https://github.com/govinhos/ohm-novo-cronicas/tree/main/GPT/10-ARTES-CONCEITUAIS/DUELISTA-DO-VEU)

![Suspensão no quadro 184](Quinta.png)

### O quinto furo

Iven conferia os bilhetes dos trabalhadores que cruzavam a ponte. O perfurador registrou quatro nomes. Ele assinou a fita mesmo sabendo que a quinta pessoa era sua irmã. Agora quer uma testemunha capaz de devolver a última pancada à chapa.

**Iven** — “Daqui, dá pra ouvir cinco. Vem olhar o papel.”

Aos 55% de vida ou na primeira quebra de postura, terminar a ação anunciada e erguer a fita. O gesto de Aethr transforma o problema em uma pergunta jogável. Você vai responder à mão, que já terminou o movimento, ou ao corte que ainda está no ar?

## Como assistir

A montagem reúne três estudos de movimento. Os cortes de câmera servem para avaliar as poses. Durante o jogo, manter a câmera de ombro do jogador. O vídeo é silencioso, com um único personagem. O oponente, os sons, a resposta ao aparo, a rendição e as colisões pertencem à próxima etapa.

| Quadros a 24 fps | Movimento | O que observar |
|---|---|---|
| 1–25 | Guarda | Mão livre resguarda o peito. A ponta se desloca com a postura. |
| 26–83 | Duas rubricas | Corte de cima para baixo e retorno cruzado. Dois contatos sugeridos nos quadros 38 e 55. |
| 84–131 | Passo de cobrança | Iven abaixa o quadril, a faixa vermelha fixa a rota e o pé da frente recebe o peso. Sair de lado. |
| 132–177 | Quinta passagem | A mão conclui o gesto. O fio prateado registra a trajetória da ponta. Quatro marcas preenchidas e uma costura vazia. |
| 178–191 | Suspensão | O véu para. Duas fileiras de fragmentos convergem. A chama continua viva. |
| 192–216 | Liberação | Estalo visual, fio luminoso e fragmentos. A linha antiga é percorrida de novo. Um único contato lógico no início da liberação. |
| 217–240 | Reposição | A lâmina baixa e Iven retorna à guarda. |

## Uma fração de tempo

No vídeo a retenção dura 14 quadros, cerca de 0,58 s. No servidor, usar 12 ticks a 20 TPS, ou 0,60 s. A montagem mostra golpes isolados e não substitui a cadência integral do primeiro estudo. Para a sequência completa, manter as quatro primeiras batidas nos ticks 18, 31, 54 e 65. A quinta bate no 83 na fase I. Na fase II, 83 fixa a área e 95 resolve a colisão.

- **Antes de fechar** — Registrar no servidor uma faixa curva pela trajetória autoral do sabre transformada para o espaço da ponte. Usar a mesma curva para desenhar e acertar. Travar posição e direção, sem seguir o alvo. Expandir apenas até a largura visível do fio. Não usar a orientação atual da mão para recalcular o golpe.
- **Últimos quatro ticks** — Contrair as marcas até o centro e acender a costura azul. A janela de treino pode ter seis ticks. Silenciar o arrasto da lâmina, preservar água e fogo e tocar o estalo do perfurador no contato. Com efeitos mínimos, conservar o fio, o aviso e a contração.
- **Fechamento** — Resolver defesa, esquiva ou saída física do arco. O traço luminoso que percorre a área depois do estalo é residual. Uma colisão por vítima identificada pelo encontro e golpe. Cancelar os resíduos na rendição, reinício ou saída do desafiante. Nunca congelar a simulação do mundo.
- **Devolução** — Aparar na faixa de latão ou atrair o fio sobre a chapa e sair da área devolve a quinta batida. Um escudo mágico com o mesmo timing também vale. Abrir a vitória por rendição e a demonstração assistida para quem vencer por postura ou vida. A tira traz o nome de Mara. A prova da adulteração continua reservada ao Registro 47.

## A Ponte da Conferência

![Ponte e margens de Bellmoor](Ponte.png)

Tabuleiro de 25 × 17 blocos. Origem na cruz de latão. Na cena, X cresce para leste, Y acompanha o vão e Z é altura. Na implantação com Y vertical, uma conversão possível é (x, z, −y). Fixar a rotação ao eixo da estrada. Não girar os sinais independentemente da arena.

| Marco | Coordenadas na cena | Uso |
|---|---|---|
| Cruz central | 0, 0 | Início de Iven e referência para a devolução. |
| Entrada do viajante | 0, −7 | Enxerga a mão armada e as duas laterais. |
| Chapa | +5,6 no eixo X e 0 em Y | Alternativa à defesa perfeita. Colocar o alvo visível acima da mureta. |
| Canal oeste | X = −6 | Água rasa para Orun em ambas as fases. |
| Braseiros a leste | X = +6,1 e Y = ±5,5 | Duas fontes de fogo para Orun. Manter o acesso durante a luta. |
| Portais | Y = ±11,55 | Sinos, cinco marcas nos estandartes e corredor livre no centro. |

A ponte é um modelo de estudo com margens e vegetação simplificadas. Para a campanha, construir ainda a via pública lateral fora do duelo, prever câmera livre nas muretas e proteger os transeuntes. A faixa deve permanecer visível com partículas mínimas. Os sinos de passagem não provocam ondas de dano.

## Produção

Bellmoor.blend foi composto em Blender 4.5 LTS. A textura está embutida. A pose inicial salva abre no quadro 184. A hierarquia usa pivôs animados por grupo vindos do modelo Blockbench e orientação da espada por quaternion. A cena contém câmeras, marcadores, ponte e VFX. As fitas são malhas amostradas da trajetória da espada. Alterar as poses também exige reconstruir as fitas. O script PonteDeBellmoor.py reconstrói a cena a partir do .bbmodel ao lado e sobrescreve o .blend e as prévias na pasta de destino. Executar em cópia se houver edições manuais. O script filme.py renderiza a cena aberta.

A integração ainda requer converter as transformações locais para o esqueleto do renderizador escolhido, separar deslocamento de raiz do deslocamento do servidor e reproduzir as fitas no cliente. Não importar as centenas de objetos da prévia como entidades do jogo. Enviar início e parâmetros do golpe uma vez. Desenhar localmente com material emissivo e reservar partículas opcionais para o acabamento. Manter a faixa funcional mesmo sem Photon.

**Próximo trabalho de animação.** Recuo aparado em dois pesos, perda de postura, gesto de erguer a fita e rendição. Em seguida, uma tomada de ombro com dois personagens para avaliar distância real. A peça Contratempo conserva o comprimento integral, a maestria compartilhada e o contra-ataque retido do estudo 01.
