# Estado: 0.10.3 (23/12/2026)

Cumpre o prompt 025. Só revisado por leitura; nada foi visto em jogo.

- **Cajado e grimório:** só Energia (básico 3, Prisma 18, Entrelinhas 16, apoio 6), 5 por segundo após 1 s sem lançar com o instrumento na mão. Sem Energia, aviso e nenhum soco. Cristal, feixe em dois segmentos, folha, selo e fechamento em malha própria (`client/render/SpellMarks`), avisados por `combat/SpellFx`. Quatorze sons sintetizados, provisórios.
- **Traços dos povos:** sumiam porque o Epic Fight só repete camadas de classe conhecida. Agora são duas camadas com nome, presas à cabeça e ao peito (`compat/EpicFightLooks`). Retratos intactos.
- **Alvo:** B fixa ou solta, Tab e Shift+Tab alternam hostis à vista (`client/LockOn`). A trava continua sendo a do Epic Fight. Fora de combate, Tab mostra os jogadores.
- **Vigor:** C enche o vigor entre duas armas diferentes, a cada 12 s, contado no servidor. Aparo azul perfeito devolve 25 uma vez (`Strikes.PARRY_BACK`), no lugar dos 8 de cada criatura.
- **Golpe azul:** `combat/Lunge` é o bote comum. A criatura acompanha, trava nos 4 últimos ticks, avança e fere no mesmo instante de antes. O chão mostra o alcance com o avanço.
- **Ver golpes:** a página de armas do Guia, completa, aberta também do Arsenal, da ficha e da escolha de caminho.

**A decidir:** o nó Mão firme (4 de vigor) e o encaixe Rebite (5) não somam ao aparo azul, como o prompt pede. Hoje só valem no golpe parado pela Luz de guarda. Convém dar outro efeito aos dois.

**Provisório:** o Foco da Lanterna segue a mesma regra de Energia, mas ainda usa partículas e sons do jogo. Avanços do bote (1,2 a 2,5 blocos) são hipóteses.

**Fora desta versão:** Arco, Manifestações, fases novas de chefes e Havenfall.
