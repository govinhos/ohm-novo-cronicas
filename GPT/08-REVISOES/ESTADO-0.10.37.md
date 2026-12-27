# Estado da 0.10.37-claude

Orientação [056](../09-DECISOES-APROVADAS/056/README.md). Ramo `claude/project-thread-chyg2h`. Contém a 0.10.36 (poção e voz do Iven).

- **Compilada:** sim, na primeira. SHA-256 `f18f86ddd9924482e8cf93350b7e0ac0791ba41e320ffb4fc019214201799c7e`.
- **Instalada:** sim, em 27/12/2026, com o Minecraft fechado e o SHA conferido. A 0.10.35 ficou em `versoes` como `ohm-0.10.35-claude.instalada.jar`.
- **Observada em jogo:** não. As poses foram medidas no Blender (mão no cabo, pé no chão, lâmina fora do corpo); código, efeitos e sons, só por leitura.

## Novo
- **72 gestos no Blender:** 68 da Espada de Viagem, do Fio da Vigília e do Farol Submerso (sequência, corrida, esquiva, aparo, carga, ar, queda, desfecho) e 4 do Arco.
- **Combo aéreo** das três: 4 golpes na Espada e no Farol, 3 mais pesados na Vigília. Impulso por golpe: 2, 2 e 3.
- **Desfecho e sons próprios** das três (27 sons).
- **Arco da Mata** (`combat/Quiver`): leque de três depois da esquiva; tiro rente na corrida, que prende o passo de criatura comum; três flechas no salto; coronhada em toque rápido com alguém a até 2,7 blocos; soltar até 5 ticks depois da tensão plena dá 35% a mais de postura, 3 de vigor e o tiro seguinte já puxado.
- **Formas grandes** em `client/vfx/Grand`.

## Mudou
- **Rastro** das três armas: some logo depois do contato e tem desenho próprio em `client/vfx/Ink`.
- **Contato que fecha** (arremate e última queda) nas armas raras e épicas: esfera de talhos no lugar do segundo talho e do aro.
- **Esquiva na hora certa:** silhueta clara e aro no lugar das partículas, só no novo combate.
- **Esquiva** também corta o leque e o tiro rente.

## Ficou igual
Dano e postura das três armas no chão, G, manifestações, tensão normal do Arco, Fenda, sons do Cajado, do Grimório e da Lanterna, campanha.

## Limites
- Sobras medidas: o pé direito escorrega um pouco no arremate do Farol e na corrida da Vigília.
- O leque e o tiro rente não inclinam o corpo com a mira; a flecha vai para onde a mira aponta.
- Depois do leque é preciso apertar de novo para puxar a corda.

## Observar
- As três armas se distinguem de longe, só pela forma do golpe?
- O setor de luz do Farol ajuda a ler o alcance ou atrapalha ver o inimigo?
- A linha de pé da Vigília fica tempo demais?
- O leque sai mesmo quando o ataque é apertado durante a esquiva?
- Dá para sentir a hora certa de soltar a corda, só pelo som?
