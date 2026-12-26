---
name: ohm-otimizacao
description: Reduzir custo de efeitos, renderização e memória de OHM preservando informações de jogo.
---

Consulte client/Graphics e o chamador do efeito. Separe trabalho por quadro, por tick e por evento. Localize multiplicadores como entidades visíveis, partes do modelo, partículas por emissor e duração.

- Com partículas decorativas em zero, preserve o aviso de golpe, o limite de cobertura, a folha narrativa e a direção da onda. Reduza primeiro poeira, lascas pequenas e névoa distante. Reutilize os níveis de qualidade existentes.
- Evite buscas no mundo inteiro, leitura de arquivos e reconstrução de geometria estática por quadro. Descarte cedo efeitos fora do alcance visual. Para a estrela distante, componha o horizonte sem forçar carga de chunks.
- Limite a vida dos efeitos. Remova referências à cena, sons e emissões ao trocar de mundo, morrer ou pular um plano. Confira se outro mod já produz o mesmo efeito.
- Relate o custo removido e o que depende de observação em partida. Só atribua ganho de FPS ou memória quando houver medição comparável fornecida pelo criador.

## Lição 0.8.0
- Sinais no chão: faça os raios contra blocos uma vez por tick e só anime por quadro. Estrutura desenhada bloco a bloco: guarde apenas a casca visível.

## Lição 0.9.0
- Rotina, som e luz de uma cidade saem de um relógio só, calculado sob demanda. Sem jogador perto, nada roda.

## Lição 0.9.1: mapa
- O mapa lê no máximo um pedaço de mundo por tick, só dos que o jogo já carregou, e guarda o desenho em arquivo do cliente. Rota calculada uma vez por objetivo e quando o jogador sai dela.

## Lição 0.9.2
- Observação de criatura roda a cada 5 ticks, num raio curto, e só envia pacote quando algo novo é visto.

## Lição 0.9.3: queda nativa
- Sintoma: fecha com `-1073740791`. Antes de mexer em efeitos, leia o `hs_err_pid*.log` (quadro problemático) e a placa no `latest.log`. Causa provável do caso: jogo na Intel integrada, sem memória, com a GTX parada. Aumentar o `-Xmx` piora, porque o vídeo integrado divide a mesma RAM.
- Reflexão em tick ou quadro passa por `compat/Calls`.

## Lição 0.10.9: efeitos em Photon
- Cena nova: componha com `Stage` (folhas de `Geo`, pincéis de `Mats`, jatos), sem criar outro gerente. O palco limita cenas por perfil (12, 28, 56) e corta primeiro as distantes; `rule()` protege o que mostra área ou prazo.
- Cada par de pincel e modo é um material dividido por todas as cenas. A cor vai na partícula: não crie material por cor.
- Folha viva refaz os pontos só uma vez por quadro e só se for desenhada (`Sheet.revision`). Largura e raio vêm do servidor em todos os perfis; o perfil muda quantidade, distorção e luz, nunca a área.

## Lição 0.10.10: aceito não é desenhado
- Sintoma: a malha antiga saía porque a cena nova fora aceita, e nada aparecia. Regra: só `Sheet.onDrawn` prova que o desenho chegou à tela; quem substitui um efeito guarda a geração (`Vfx.age`) para o antigo voltar se a cena for desfeita.
- Um erro desliga o efeito que falhou, nunca a biblioteca inteira. O motivo aparece no diagnóstico da Arena (`Vfx.report`), não só no log.
- Pincel fino some em jogo: a massa principal precisa de alfa médio perto de 150; fio e faísca vêm por cima.

## Lição 0.10.15
- Peça suspensa (`AethrScenes.plate`) custa uma folha inteira: poucas, e metade no perfil reduzido (`Stage.has(1)`). O que dá volume é a textura, não a quantidade de folhas.

## Lição 0.10.16: placas e silhuetas
- Placa: candidatos uma vez por tick, parede a cada três ticks por criatura, e por quadro só a projeção da cabeça. No máximo oito.
- Silhueta: três por deslocamento, sem textura e sem material novo.

## Lição 0.10.17: juntas
- Molas só para quem apanhou há pouco, no máximo 24 corpos, com passo fixo de um quarto de tick. Assentou, sai da lista e o modelo não faz conta nenhuma.

## Lição 0.10.18
- Rastro curto de arma comprida pede mais pontos por tick (oito), não mais folhas. O arco principal é o mesmo em todos os perfis; a segunda camada e a distorção é que saem no reduzido.

## Lição 0.10.19
- Ler a pose da arma custa reflexão: faça por contato confirmado, no máximo três leituras, nunca por quadro.
