# Estado da 0.10.20-claude

Orientação [039](../09-DECISOES-APROVADAS/039/README.md). Ramo `claude/project-thread-nyyztc`. Revisada só por leitura: nada foi visto ou ouvido em jogo.

## Correções
- **Quebra-Rodas** responde como pedra (`creature/Matter`).
- **Armas de par**: o contato lê a mão da janela aberta (`WeaponMarks.hands`).
- **Golpe aéreo recusado**: o servidor confirma uma vez por golpe. Alvo que recusa o dano não quebra mais a sequência (`Juggle.judge`).
- **Tempo do contato**: `EpicFightServer.within` lê o segundo do clipe; pressa e lentidão deixam de tirar o acerto do lugar.

## Blender
- Inércia em 14 clipes de golpe pesado (11 da Marreta, 3 da Foice): curva `inercia` em `tools/blender/coreografia.py`.
- Dois gestos novos: `novo_desfecho` da Marreta (2,15 s, a cabeça volta ao ombro) e da Foice (1,95 s, um corte de lado).

## Efeitos e som
- Carne e pano: pó escuro e fiapos, sem brilho nem sangue. Som `toque20_carne`, três variações.
- Silhuetas: esquiva aérea 2, queda final e mergulho 3, por 6 ticks (`client/render/Shunpo`).
- Sons novos: `queda20_corpo`, `desfecho20_peso`, `desfecho20_foice`.

## Números
- Parada: base da 0.10.18 (Marreta 60 a 90 ms, Foice 29 a 45 ms). Pedra ×1,08; metal e armadura ×1,15; golpe que derruba ×1,2, ou ×1,35 se fecha. Teto de 120 ms.
- Impulso da lente e quadro de impacto: sem mudança.
- Ligação: em sequência 0; parado ou tarde +0,03 s; esquiva +0,04 s; correndo +0,06 s.
- Força da reação: de ×0,88 a ×1,18, pela parte da vida perdida no golpe.
- Lente do desfecho: até 0,85 bloco mais perto, 0,45 mais baixa e 5 graus mais fechada; conforto em 0 desliga.

## Observar na partida
- Se o corpo da Marreta parece pesado depois do golpe, ou balança demais.
- O desfecho: se aparece na hora certa e some ao andar, atacar ou defender.
- Silhuetas: se ajudam a ler a velocidade ou sujam a tela.
- O inimigo cedendo para o lado do corte e caindo do alto.
- "Devorador (miniboss)" na Arena: barra no topo e lançamento só quando exposto.
- Dano e alcance da Foice.

## Limites
- Só Marreta e Foice têm inércia do Blender e desfecho. Juntas próprias seguem em Garça, Javali, Rastejante, Dorso e Devorador; os outros só inclinam o corpo.
- O pouso da queda não recebeu a curva de inércia: já tem recuperação própria.
- Dois jogadores ao mesmo tempo não foram testados.

## Entrega
Compilou na primeira tentativa, sem testes. SHA-256 `b7fa5847490413ae731e84974e3ea383827023a9d0a32af271ce12d1d701985a`.

Instalada em 26/12/2026, SHA conferido. A 0.10.19 ficou em `versoes` como `ohm-0.10.19-claude.instalada.jar`.
