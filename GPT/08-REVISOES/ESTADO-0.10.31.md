# Estado da 0.10.31-claude

Orientação [050](../09-DECISOES-APROVADAS/050/README.md). Ramo `claude/project-thread-nyyztc`.

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 1ª. SHA-256 `3fdb900fc0954e9ccedc3882352781090dfceff04c644963b0ce46a10b98731d`.
- **Instalada:** sim, em 27/12/2026, em `mods`, SHA conferido. A 0.10.30.1 ficou em `versoes` como `ohm-0.10.30.1-claude.instalada.jar`.
- **Observada em jogo:** não. Só revisada por leitura.

## Por que estava fácil
Os arquivos `data/ohm/criaturas/{badalo,roda,devorador_treino}.json`, da 0.9.x, venciam em silêncio os números do código. O Badalo lutava com 220 de vida e 150 de postura, não com 460 e 210. O mesmo valia para o Quebra-Rodas (168) e o Devorador do Pátio (150). O equilíbrio da 0.10.27 em diante nunca chegou a esses três. Os arquivos saíram; o código é a única fonte.

## Mudou
| | Vida em jogo antes | Agora | Postura antes | Agora |
|---|---|---|---|---|
| Último Badalo | 220 | 620 | 150 | 360 |
| Quebra-Rodas | 168 | 560 | 160 | 340 |
| Devorador do Pátio | 150 | 600 | não tem | não tem |
| Dorso de Cobre, chefe | 400 | 560 | 200 | 330 |
| Iven (cede na metade) | 360 | 620 | 180 | 320 |

- **Postura:** corte de arma enche 75% do que enchia num chefe; o aparo enche igual. Depois de uma quebra ele volta com 15% gasta (era 40%). Durante a virada e a entrada, nada enche.
- **Aparo:** janela de 5 ticks (4 na 0.10.29, 7 na 0.10.30).
- **Trégua depois de apanhar:** 22 ticks a 50% (era 30 a 40%). O teto de 38% por golpe continua.
- **Dano:** mantido perto do que já se sentia em jogo.
- **Ritmo:** preparos mais curtos, volta mais curta, espera menor entre golpes, passo rápido mais frequente e perseguição mais veloz. A primeira fase emenda um golpe; a segunda, até três. O golpe emendado costuma pedir outra resposta, e os dois últimos não se repetem. Nenhum colosso arma mais depressa do que o tempo de fugir correndo.

## Novo
- **Virada de fase:** Badalo, Quebra-Rodas, Dorso chefe e Devorador (nas duas viradas). Ele para, se transforma e ruge; a câmera vai até ele e volta, com o nome da fase. Ninguém fere ninguém. Espaço devolve a câmera. O encontro do prólogo não mudou.
- **Barra por fase:** nos colossos, a barra se esvazia na virada e enche de novo em verde de cobre velho. A vida total é a da tabela.
- **Entrada do Último Badalo:** toque ao longe, fala, o teto se parte, ele cai, a sala se transforma em anel, nome grande, segunda fala, a câmera volta ao ombro. Cerca de 9 s; nas repetições da mesma sala, 4 s sem falas. Espaço pula.
- **Sala viva:** sem teto e de pedra escura depois da queda; verde de cobre velho na segunda fase, quando os dois pilares trocam de lugar a cada 15 s, com aviso aceso no chão. O céu e a névoa acompanham. Recomeçar desfaz tudo.
- Oito sons, em `tools/gen_sounds2.py`; textos em `tools/textos_01031.py`.

## Onde está
`client/cinema/BossStage` (planos, nome, céu), `Colosso.stage`/`turning`/`bar`, `Badalo.arriving`, `yard/Campanario`. Para outro chefe entrar em cena: `Fera.ENTERING`, `drop` e `entry`.

## Ficou igual
Armas e golpes do jogador, Orun, Aethr, Nhar, vigor, campanha, saves, Iven em uma fase e cedendo na metade da vida.

## Pendências e limites
- Iven até o fim da vida, mais difícil e com mais aparo: 0.10.32.
- Entrada e sala viva só no Badalo, até o criador avaliar.
- Nos colossos com a luta começando direto na segunda fase, não há entrada.
- Valores são ponto de partida.

## O que observar
- Badalo inteiro: a entrada mostra o corpo todo? Alguma câmera entra em pilar ou parede? O salto funciona?
- Na virada: a câmera volta para o mesmo lugar? O controle volta antes do primeiro golpe?
- Dá para reconhecer o golpe a tempo, ou ficou rápido demais?
- Quantos aparos até a postura quebrar?
- Os pilares que mudam atrapalham ou ajudam?

## Skills usadas
ohm-combate, ohm-cena, ohm-animacao-3d, ohm-engenharia, ohm-otimizacao, ohm-arte.
