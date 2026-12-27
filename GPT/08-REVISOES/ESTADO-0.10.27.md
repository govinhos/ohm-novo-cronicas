# Estado da 0.10.27-claude

Orientação [046](../09-DECISOES-APROVADAS/046/README.md): pedido do criador e auditoria do GPT sobre a 0.10.26. Ramo `claude/project-thread-nyyztc`. Os chefes são testados na Arena.

- **Implementada:** sim.
- **Compilada:** sim, na 1ª. Código `94fa019`. SHA-256 `5cf4fd87cf5323dc09b2568ad1bdbf84084d95d9f03d703597dc5683017ca583`.
- **Instalada:** não. O PC estava fora do ar; a 0.10.28 (Iven, ramo `claude/project-thread-yn9cwu`) contém esta versão inteira e será instalada no lugar dela.
- **Observada em jogo:** não. Nada foi visto nem ouvido em partida. O código foi revisado por leitura; os movimentos, só por conta de posição (pés e cabeça em relação ao chão).

## O bug da vida e da mira do Devorador
Causa: ele nascia invulnerável também no cliente, e essa marca não viaja pela rede. O servidor a tirava; no computador do jogador ela ficava para sempre, e a barra e a trava de mira ignoram quem é invulnerável. Agora só o servidor a usa.

## Mudou
- **Aparo.** Quadros de impacto na tela inteira (tinta, contraste, linhas) no aparo comum e no pesado; aparo no meio de uma série mostra só as linhas. Recuo bem maior dos dois lados: jogador 2,7 blocos e chefe 0,9. A resposta entra e cobre a distância, até 2,8 blocos. Parada, câmera e grave mais fortes.
- **Vida e dano.** Badalo 220 → 460, Quebra-Rodas 168 → 400, Dorso chefe 190 → 400, Devorador 150 → 230 (440 na Arena). Os golpes também ferem mais.
- **Tiro de longe.** Além de 7,5 blocos o dano no chefe fechado cai para 60%. Um golpe sozinho tira no máximo 9% da vida, 16% com a guarda aberta. Isto vale para arco, magia e lança arremessada.
- **Ritmo.** O preparo varia a cada golpe. Na segunda fase o chefe pode armar um golpe e trocar por outro. As pausas são menores e ele persegue mais depressa.
- **Avisos.** Chefe não desenha mais a área inteira no chão durante o preparo. Nos últimos 8 ticks aparece uma fissura curta ou um brilho pequeno no aço; em saltos e pedras, uma sombra. As cores ficaram apagadas. Criaturas comuns mantêm o desenho, com cores menos saturadas. No prólogo, a primeira fase do Devorador mantém o aviso inteiro, porque ela ensina.

## Novo
- **Quatro papéis em todo chefe:** salto até quem está longe, chuva de pedras ou lascas que caem onde a pessoa vai estar, resposta a quem não para de bater, e passo rápido que também desvia de flecha.

| Chefe | Golpes novos |
|---|---|
| Badalo | salto, estilhaços, sacudida, revoada (segunda fase) |
| Quebra-Rodas | bote, cascalho, roda viva, ceifa (segunda fase) |
| Dorso chefe | tombo, lascas, espinhos, broca por baixo da terra (segunda fase) |
| Devorador | salto, cuspe de pedra, chicote da cauda, mergulho (segunda fase), coro (abaixo de 30%) |

- **Devorador de Ecos refeito.** Modelo novo no Blockbench (`arte/blockbench/devorador_ecos.bbmodel`, 147 cubos): crânio sem olhos, mandíbula partida, costelas que se abrem sobre o órgão, dois braços de gancho, quatro patas, bracinhos no peito e cauda com lâmina. Vinte movimentos no Blender, um para cada golpe, mais emersão, rugido, atordoamento, garganta aberta, andar e morte. A queda dura 58 ticks.
- **Passagem suave** de um golpe para outro nos quatro chefes (`client/render/Blend`).
- **13 sons novos**, com uma voz para cada chefe, e o grave do aparo refeito.
- Bestiário, nomes na Arena, notas e legendas dos golpes novos.

## Corrigido (auditoria do GPT)
- **Aparo:** seis pontos: toque de guarda de verdade dito ao servidor, janela única de resposta (24 ticks), a resposta conta do toque, arco respeita as regras do disparo, lança arremessada não apara, e a magia volta para quem foi aparado.
- **Arena:** repete qualquer golpe por número (antes, até 7) e traz junto o que vem emendado nele.
- **Devorador:** a fenda da costura não gasta mais a vez da garra azul.
- **Badalo:** desenho e dano do pêndulo usam a mesma conta.
- **Grupo:** só conta quem entrou na luta; quem assiste de perto não aumenta a vida.
- **Quebra-Rodas:** a roda molhada termina o último trecho.
- **Dorso:** cada placa esfria por conta própria.

## Ficou igual
Armas, dano das armas, habilidades, Orun, Aethr, Nhar, Impulso, Foice, criaturas comuns (salvo a cor dos avisos), missões, recompensas e saves.

## Skills usadas
ohm-combate, ohm-golpes, ohm-animacao-3d, ohm-arte, ohm-engenharia, ohm-otimizacao, ohm-mods.

## Pendências e limites
- Dificuldade é hipótese: vida, dano, 60% de longe e os tetos de 9% e 16% esperam a partida dele.
- Pés: na maior parte dos movimentos a folga fica abaixo de 2 px; até 7 px na corrida da investida do Devorador e 20 px no bote do Quebra-Rodas, que acontece no ar.
- As mãos pequenas do Devorador podem entrar até 7 px no chão quando ele abaixa a cabeça.
- Dois ou mais jogadores: só lido.
- Iven: em outra conversa.

## Onde testar
Arena, com J.
- **Devorador:** a barra aparece? A trava de mira pega? Ficar de arco longe: ele salta, cospe pedra ou mergulha?
- **Aparo:** contra um chefe e contra um Sílex. O recuo está bom? A resposta chega?
- **Avisos:** dá para ler o golpe pelo corpo, ou ficou escuro demais?
- **Badalo, Quebra-Rodas, Dorso chefe:** repetir os golpes 8 a 12 pelo número antes da luta inteira.
