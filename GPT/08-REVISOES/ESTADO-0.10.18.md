# Estado da 0.10.18-claude

Orientação 037 (`819cb6f`). Ramo `claude/project-thread-nyyztc`. Tudo revisado só por leitura: nada foi visto ou ouvido em jogo.

## Correções
- **Saída do ar**: sequência com um encerramento só, seguro para alvo morto, removido ou em outra dimensão e para jogador que sai.
- **Reembolso** por conjuração: devolve o que aquele gesto cobrou, uma vez.
- **Vigor**: a esquiva com desconto cobra e avisa o mesmo preço.
- **Hitstun e Combo Breaker** pelo relógio do servidor. O Devorador como miniboss respeita a própria guarda.
- **Ar sem habilidades**: comando guardado antes do salto é descartado, não sai no pouso.
- `baixo` da Foice empurra para o lado do corte.

## Blender
44 gestos novos em poses, apoios e trajetórias: 21 da Marreta, 23 da Foice. `tools/blender/passada.sh` refaz todos. As outras armas não passaram por ele.

## Impacto (`client/render/Impact`)
| | Parada | Impulso da lente | Volta da lente | Rastro | Quadro |
|---|---|---|---|---|---|
| Foice comum | 29 a 34 ms | 0,017 a 0,024 bloco | 100 a 115 ms | 80 a 95 ms | 23 a 28 ms |
| Foice fecho | 45 ms | 0,036, oblíquo | 130 ms | 130 ms | 34 ms |
| Marreta comum | 60 a 68 ms | 0,042 a 0,050, para trás | 150 a 170 ms | 125 ms | 32 a 36 ms |
| Marreta 4, final e mergulho | 75 ms | 0,058, atrás e abaixo | 190 ms | 150 ms | 40 ms |
| Marreta 5, arremate, carregado e pouso | 90 ms | 0,075, atrás e abaixo | 200 ms | 170 ms | 44 ms |

Só no cliente de quem bateu, só em acerto confirmado, uma vez por golpe. Não muda dano, janela, comando nem servidor. O impulso obedece ao conforto da câmera e à colisão com paredes.

## Som
Marreta e Foice com três camadas (ar, estalo, ressonância), três e quatro variações, fechos próprios, preparo no ar e queda separada do pouso. Grimório, Cajado e Lanterna intactos.

## Reações
Devorador com placas, pescoço, mandíbula e patas; levanta em etapas depois de bater no pilar. Criaturas com juntas ficam baixas depois da queda e se recompõem, a cabeça por último. A inteligência não espera mais por isso.

## Proposta, não implementada: quebra de combo do jogador
- **Quando**: depois de 3 golpes sofridos em 40 ticks sem conseguir agir, ou preso por mais de 30 ticks.
- **Como**: a esquiva que já existe, apertada na janela. Sem tecla e sem sistema novo.
- **Preço**: 35 de vigor; sem ele, não sai. Recarga de 12 s.
- **Efeito**: passo curto para um lado livre e 12 ticks sem novo controle. O dano continua valendo; nenhum contra-ataque grátis.
- **Sinal**: borda da barra de vigor acende e um som curto, nunca azul ou vermelho no chão.
- **Depende de**: `Control` contar também para jogadores. Os números são hipóteses para o criador decidir.

## Limites
- Vale onde o novo combate vale: na Arena, com J ligado.
- Outras armas têm só uma parada curta (35 ms), sem lente nem quadro próprios.
- Bosses não são lançados; a recuperação do Devorador é a do atordoamento.

## Observar na próxima partida
Mãos e pés nas poses novas; arma que atravesse o corpo; ligação entre golpes; parada pesada ou curta demais; lente perto de parede; quadro de impacto no lugar certo; som do ar adiantado ou atrasado; placas e patas do Devorador.

## Entrega
Compilou na primeira (código `1e56b88`). SHA-256 `6fd5fc5e54b117c2dd8f375776b3c59fabfdf7f6f8cda46a0449d93f4692abe3`.
