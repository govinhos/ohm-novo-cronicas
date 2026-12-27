# Estado da 0.10.26-claude

Orientação [045](../09-DECISOES-APROVADAS/045/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.25 inteira. Os chefes são testados na Arena.

- **Implementada:** sim.
- **Compilada:** sim, na 2ª, autorizada pelo criador por cartão. A 1ª parou porque `combat/Orun` não era pública e `Colosso.wet` precisa dela. Código `1060425`. SHA-256 `6e07e5fca837a4c9fa500c9a0272b4977cbf1bdf7bfc1f7823d738cb0343bc5d`.
- **Instalada:** sim, em 26/12/2026 (horário de Brasília), em `mods`. A 0.10.24 ficou em `versoes` como `ohm-0.10.24-claude.instalada.jar`.
- **Observada em jogo:** não. Nada foi visto nem ouvido em partida; tudo foi revisado só por leitura.

## Novo para os quatro chefes
- **Golpe anunciado termina.** Do começo do preparo ao último contato o chefe não é interrompido por golpe, habilidade, Enlace, lançamento nem empurrão. Continua recebendo dano e postura.
- **Fissura.** Postura quebrada no meio do golpe fica guardada: som próprio, marca na barra e queda assim que o golpe acaba. Uma quebra só, mesmo que a barra encha de novo.
- **Segunda fase garantida.** A vida espera no limiar até a fase existir. Até 10% da vida total do excesso entra no começo dela; o resto se perde. Nenhuma habilidade pula a fase inteira. Comando e vazio continuam encerrando a luta.
- **Transformação** de 20 ticks. Uma abertura já ganha é devolvida depois dela.
- **Grupo.** +60% de vida e +35% de postura por jogador além do primeiro, decididos uma vez no começo. O alvo muda entre golpes, nunca durante.
- **Sinais novos**, com as três cores de sempre: círculo vermelho com dentes, linha âmbar no chão, segundo aro tracejado e três fendas azuis que contam até o aparo. São malhas do OHM, sem Photon nem partículas, e aparecem com efeitos reduzidos.

## O que muda em cada um

| Chefe | Segunda fase | O que o jogador passa a fazer |
|---|---|---|
| **Último Badalo**, 55% da vida ou duas travas soltas | O sino cai e balança rente ao chão: pêndulo, volta pela mesma faixa, boca de bronze (azul, três fendas) e toque partido (dois aros) | Sair da faixa duas vezes, aparar a boca para ver o interior e contar os aros |
| **Devorador de Ecos**, 55% | Uma boca abre no lugar do último contato e morde 24 ticks depois; a costura abre duas fendas e deixa um corredor até a garra azul | Não ficar onde a luta acabou de acontecer; escolher entre aparar no corredor e sair pelo lado |
| **Quebra-Rodas**, 50% | A roda se solta, corre num sulco, para e volta; o corpo estoca com o eixo nu enquanto isso | Vigiar a roda às costas; aparar o eixo ou molhar a roda faz ela encaixar torta e abre o chefe |
| **Dorso de Cobre**, só o chefe, 50% | Larga duas placas no chão: carga em V que ricocheteia numa delas, descarga entre as duas e cabeçada azul | Ler o V inteiro, sair da linha e apagar uma placa com água ou com o próprio corpo dele |

- **Badalo:** a execução automática ao soltar as duas travas saiu por completo. Cada queda (48 ticks) deixa soltar uma. A esquerda desliga o segundo aro; a direita, a volta do pêndulo. As duas antecipam a segunda fase sem tirar vida.
- **Devorador:** na revanche da Arena, abaixo de 30%, a boca repete a garra enquanto o corpo segue. No prólogo isso não acontece.
- **Quebra-Rodas:** roda no mundo, nenhum golpe além do eixo começa. Encaixe torto: 28 ticks de abertura (36 se o eixo foi aparado). Sem isso, 16.
- **Dorso:** o chefe é outra entrada da Arena (15ª criatura), com 190 de vida e 150 de postura. A criatura comum ficou igual.

## Parâmetros adotados (para o criador avaliar)

| | Vida | Postura | Preparos da segunda fase, em ticks |
|---|---|---|---|
| Badalo | 220 | 150 | pêndulo 22, volta 16, boca 26, toque 24 |
| Devorador | 150 | sem barra | boca 24, costura 34 |
| Quebra-Rodas | 168 | 160 | sulco 30, eixo 22, roda parada 24 |
| Dorso chefe | 190 | 150 | forquilha 30, descarga 20, testa 24 |

## Correções
- **Dano de postura contado duas vezes.** Uma habilidade somava a própria postura e mais a da arma em cada acerto. No chefe, a da arma não entra de novo. O dano das armas colossais não mudou.
- O golpe em curso não troca mais de alvo quando alguém morre ou chega mais perto.

## Produzido
- **18 animações** no Blender (`tools/blender/chefes.py`): Badalo 6, Quebra-Rodas 5, Dorso 5, Devorador 2, com os pés presos ao chão por conta.
- **21 cenas de efeito** (`client/vfx/BossScenes`): bronze e ar, madeira e água, cobre e descarga, terra e sílex.
- **34 arquivos de som** (`tools/gen_sounds2.py`), por material, impacto e troca de fase.
- Corrente do Badalo, roda e placas soltas desenhadas no lugar que o servidor usa para ferir.

## Ficou igual
Primeiras fases (salvo a força dos avisos e a execução do Badalo), criatura comum do Dorso, Sílex, Garça, Javali, armas, habilidades, câmera, aparo da 0.10.25, tutorial, campanha e recompensas. Água de Orun, água comum e corrente da comporta valem igual para a roda e para as placas.

## Skills usadas
ohm-combate, ohm-golpes, ohm-animacao-3d, ohm-otimizacao, ohm-engenharia. Nenhuma missão mudou; ohm-campanha serviu só para conferir isso.

## Pendências
- Iven jogável fica para uma atualização posterior. O criador quer algo mais épico que o estudo: muita mobilidade, batalha cinematográfica e duas fases.
- "Registro 47", citado como origem, não existe no código.
- Pés: folga de até 7 px na maior parte dos movimentos; 12 px nas patas erguidas da cabeçada do Dorso.
- Dois ou mais jogadores: só lido.
- O Pátio repete no máximo sete golpes por número; a volta do pêndulo e o eixo saem junto do golpe anterior.

## Onde testar
Arena, com J, cada um dos quatro chefes.
- **Badalo:** quebrar a postura, soltar uma trava por queda. O sino sem freio muda com cada escolha?
- **Devorador:** repetir "segunda boca" e "costura de sílex" no Pátio, depois a luta inteira.
- **Quebra-Rodas:** aparar o eixo com a roda voltando; abrir a comporta no caminho do sulco.
- **Dorso chefe:** ler o V, molhar uma placa.
- **Todos:** tentar interromper um golpe anunciado; ver se a queda vem logo depois dele. Tentar pular a fase com uma suprema.
