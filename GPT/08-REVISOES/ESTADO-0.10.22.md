# Estado da 0.10.22-claude

Orientação [041](../09-DECISOES-APROVADAS/041/README.md). Ramo `claude/project-thread-nyyztc`. Vale só na Arena, com J. Revisada só por leitura: nada foi visto ou ouvido em jogo.

## Mudou
- **Habilidades**: presas só do Shunpo aceito até o pouso. Quem lança e fica no chão usa tudo; o alvo no alto não é tocado por quem está embaixo (`Juggle.spared`).
- **Lançamento**: um novo solta o alvo que esperava. O primeiro cai, o segundo sobe.
- **Pulo e ataque** apertados durante a recuperação ficam guardados por até 1,5 s, e saem juntos quando o corpo se solta (`Sample`, bit 8 da tecla). Sem pulo pedido, `Juggle.pursue` recusa.
- **Shunpo recusado** agora diz o motivo: longe, sem espaço ou sem vigor.
- **Dupla**: o amigo só entra depois do dono, enquanto o dono estiver presente.
- **Dano**: quarto golpe da Espada Grande, 0,8 por acerto (era 1,25). Golpe de salto, 0,75 (era 1,1), em todas as armas.
- **Desfecho**: não toca mais com inimigo ainda suspenso. **Queda**: usa os números da arma de quem mergulha; usava sempre os da Marreta.

## Novo
- **Foco leve** (`client/Focus`). Existia a trava de B ou Tab e um foco do Epic Fight pela mira, que só pegava com a mira exatamente em cima do inimigo e não virava o corpo. Sem alvo, o Epic Fight dá o avanço inteiro do golpe (por isso atravessava), e o corpo mantinha a direção do começo (por isso errava). Agora o inimigo mais perto da mira, até 6 blocos e 36 graus para cada lado, vira o alvo do golpe: o corpo gira até ele e o avanço para na distância da arma. A câmera não é tocada. Olhar para outro troca; olhar para longe solta. B ou Tab continua mandando.
- **Horizonte Partido**: 24 gestos no Blender (`tools/blender/gestos_horizonte.py`). Chão: cinco golpes, corrida, esquiva, aparo, carga, carregado, arremate, lançamento. Ar: Shunpo, quatro golpes que trocam de lado, finalização, mergulho, pouso, golpe baixo, salto, esquiva. E o desfecho.
- **Linha no ar** (`Ink.horizon`): cada corte deixa uma, por 11 ticks; nos golpes que fecham ela se parte em dois níveis, por 15.
- **Impacto do Horizonte**: parada de 20, 24 ou 28 ms (Foice: 29 a 45), lente de lado, quadro da linha partida.
- **Sons do Horizonte**: linha, espera antes do último corte, contato, fim, ar, queda, pouso, impacto e desfecho.
- **Outras seis armas**, só o impacto (`Impact.FAMILIES`), em ms de golpe comum, firme e final:

| Arma | Parada | Quadro |
|---|---|---|
| Espada de Viagem | 30, 36, 46 | talho com um estilhaço |
| Lança | 32, 39, 50 | furo com três farpas |
| Dentes do Vau | 16, 21, 32 | duas presas que se fecham |
| Fio da Vigília | 34, 42, 54 | talho e chama de pé |
| Farol Submerso | 38, 46, 58 | linha separada em três cores |
| Punhos | 33, 43, 62 | anel e quatro brasas |

## Ficou igual
Campanha, Foice, Marreta, gestos da Espada Grande, poderes, sons do Grimório, do Cajado e da Lanterna, sons de campanha do Horizonte. As seis armas da tabela têm os gestos e o golpe único no ar de antes.

## Pendências
- As seis armas ainda sem gestos no Blender, sem combo aéreo e sem desfecho.
- Foice forte demais ou não: falta o criador dizer.
- Quebra de combo do jogador: só proposta. Habilidades no combo aéreo: fechadas.
- Quebra-Rodas ainda responde como metal; devia ser pedra (`creature/Matter`).
- Dois jogadores ao mesmo tempo não foram testados.

## Observar na partida
- Golpes seguidos sem B nem Tab: param no inimigo ou ainda passam? O corpo vira forte demais? Dá para trocar de alvo só olhando?
- Lançar, acertar outro e apertar pulo e ataque antes do golpe acabar.
- Lançar dois inimigos seguidos; usar habilidade no chão com um deles no alto.
- Horizonte: mãos no cabo, passos cruzados, pausa antes do quinto golpe, e se as linhas ajudam ou poluem.
- Se as seis armas ficaram diferentes entre si no contato.

## Entrega
Uma compilação, sem testes. Antes dela, duas chamadas erradas pararam sem compilar nada: o Gradle, que não funciona fora de linha, e o script sem permissão. O comando certo é `bash tools/build-offline.sh <bibliotecas> <pasta do Photon>`. SHA-256 `bc146958206f6902621f57ab9308bcf4ac45b9ae0f260b011624f407b131901c`.

Instalada em 26/12/2026, SHA conferido. A 0.10.21 ficou em `versoes` como `ohm-0.10.21-claude.instalada.jar`.
