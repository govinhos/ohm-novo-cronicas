# Estado da 0.10.16-claude

Orientação 035 (`71e7622`) e complemento da HUD (`0d69664`). Ramo `claude/project-thread-nyyztc`. Só na Arena, com J ligado; a HUD vale também na campanha, sem mudar regras de combate. Tudo revisado só por leitura: nada foi visto em jogo.

## O que mudou
- **Papéis** (`creature/Rank`): comum (Garça, Rastejante), elite (Javali), elite pesada (Dorso), miniboss (Devorador, quando o encontro o marcar) e boss. Todos sobem de 6 a 9 blocos, menos boss, respeitando o teto. No ar a inteligência da criatura para.
- **Sequência no ar** (`combat/Juggle`): lançar, Shunpo, golpes suspensos que alternam de lado, esquiva, finalização e queda conjunta. Prazo de 4 s sozinho e 5 s em dupla; alvo descansa 6 s depois de cair.
- **Impulso**: 10 por alvo. Marreta gasta 5 por golpe, Foice 2. Vigor: Marreta 19 + 18 + 8 = 45; Foice 14 + 15 + 8 = 37. Finalização inclusa. O vigor não volta no ar e trocar de arma com C não renova nada.
- **Shunpo** (7 ticks): poeira na origem, três silhuetas, riscos e chegada, com variação para Aethr, Orun, Nhar e sem Manifestação. Oito sons novos.
- **Câmera**: abre, segue a altura com atraso curto e enquadra os dois corpos, com ou sem a trava do Epic Fight.
- **HUD** (`client/hud/Plates`): barra no alto só para miniboss e boss; placa compacta para os demais, sem atravessar paredes; postura no foco. Fragmentos de Impulso acima da vida.
- **Salas**: Pátio, Piso, Fontes e Moinho com 16 blocos de altura. A Galeria continua baixa, para testar o teto.
- **Dois jogadores**: `/ohm arena convidar <jogador>` e `/ohm arena aceitar`, em rede local ou servidor, com o mesmo JAR nos dois. O convidado tem arsenal e poderes de treino só para si; a luta é do anfitrião. Ao sair, a bolsa e o lugar voltam.

## Limites
- Só Marreta e Foice Colossais têm a sequência; as outras armas continuam com um golpe no ar.
- Nenhum encontro usa miniboss ainda: `Devorador.asMiniboss()` está pronto para as cavernas.
- O relatório da Arena mede só o dano do anfitrião.

## Observar na próxima partida
Altura do lançamento do Dorso, tempo do Shunpo, distância da lente com a trava ligada, dano total da Foice no ar, leitura das placas em grupo e, com um segundo jogador, a sincronia do alvo.

## Entrega
Compilou na primeira (código `8dadb3c`). SHA-256 `bed90d36520f40b12615b6e2d6ce48ff0ec850ab7840df28332105854cbeab27`.
