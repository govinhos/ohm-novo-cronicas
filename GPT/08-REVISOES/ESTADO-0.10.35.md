# Estado da 0.10.35-claude

Orientação [054](../09-DECISOES-APROVADAS/054/README.md), primeira parte. Ramo `claude/project-thread-chyg2h`. Contém a 0.10.34 (chefes).

- **Compilada:** sim, na primeira. Os textos do Guia entraram no JAR depois, sem nova compilação. SHA-256 `949135442a8d6db30d2bf6ffbea134f65c2b6e292c2b699f35b24799996414e8`.
- **Instalada:** sim, em 27/12/2026, com o Minecraft fechado e o SHA conferido. A 0.10.33 ficou em `versoes` como `ohm-0.10.33-claude.instalada.jar`.
- **Observada em jogo:** não. A esquiva foi conferida lendo o código do Epic Fight 21.17.3.1; o resto, só por leitura.

## Mudou
- **Esquiva:** corta a magia a qualquer momento e a recuperação de toda arma depois do contato (`EpicFightServer.loosen`, evento `CAST_SKILL`, nos dois lados).
- **Recuperação da magia:** a sequência de quatro golpes caiu de cerca de 2,0 s para 1,4 s. Segurar o ataque encadeia, e um toque adiantado espera o corpo. O clique não passa mais pelo golpe antigo do Epic Fight, o que tira o tranco do começo.
- **Energia (só no novo combate):** volta depois de 0,5 s sem lançar (era 1 s), 8 por segundo (eram 5). Aparo ou esquiva na hora devolvem 10; o quarto golpe certeiro, 3.
- **Cajado:** alcance de 10 para 13, acerto com mais folga, quarto golpe de 6,4 para 7,6 de dano. O ricochete volta ao mesmo alvo, mais fraco, se não houver outro.

## Novo
- **Cacos:** cada acerto do Cajado prende um no alvo, até seis, por oito segundos. O quarto golpe estilhaça todos: 1,8 de dano, 2 de postura e 2 de Energia por caco (até 8).
- **Quatro momentos por instrumento**, 12 gestos do Blender: recuo (Trás com ataque), saída da esquiva, corrida e salto.
- **Cena própria** em `client/vfx/SpellScenes`.

## Ficou igual
Sons, custo de 3 por golpe, G e segundo tempo do G, Modelo B da Arena, campanha.

## Observar
- A esquiva sai na hora ao apertar no meio de um golpe de Cajado?
- O recuo afasta o bastante do Iven, e o cristal quebra nele?
- Dá para contar os cacos de longe?
- A Energia dura uma luta inteira?
