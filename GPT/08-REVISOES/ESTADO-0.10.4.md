# Estado: 0.10.4 (24/12/2026)

Cumpre o prompt 026. Só revisado por leitura; nada foi visto em jogo.

- **Correções:** recusa e recarga da troca (C), Mão firme (adianta 2 s da troca), Rebite (arma o próximo golpe por 4 s), trava de alvo e bote azul.
- **Armas físicas:** fita lida da pose real do Epic Fight, impacto e contorno próprios por arma, 45 sons novos. Nenhum arquivo `magia_*` mudou.
- **Arco da Mata** (`combat/Bow`, `client/BowInput`): segurar e soltar, 7 a 13 de vigor, pleno em 14 ticks. G é a Fenda na Casca (18, no lugar do custo). F é o tiro de recuo. Uma trajetória do servidor; o cliente repete a conta. Entregue pela Guilda, fogueira e Arsenal.
- **Aethr** (`combat/Aethr`, `client/AethrKeys`): só na Arena do Criador, teclas 1 a 3 remapeáveis. Nada vai para o save; Elar e Q06 intactos.
- **Colossais:** Décima Batida, Costela do Açude e Lua de Cobre, ao lado das originais no Arsenal. O golpe comum para na parede (`combat/Walls`). Dano igual, ciclo mais longo.
- **Maestrias:** ficha única com o golpe desenhado (`client/ficha/Diagram`), Comparar ramos e Praticar. Quatro nós do arco nos bits 57 a 60 de `Node`; restam três no `long`.
- **Arena:** Alvo móvel. Praticar um ramo ali não desfaz o encontro nem grava progresso.

**Limites conhecidos:** a pose do arco não inclina com a mira vertical. As medidas do `Diagram` são cópias dos números do combate: mudou lá, mude lá também. Colossais seguras em repouso com pose provisória.

**Fora desta versão:** Orun, Nhar, fases novas de chefes, Havenfall.

**Skills:** ohm-combate, ohm-animacao-3d, ohm-engenharia. **Pranchas:** as do Artbook III citadas na 026 para arco e colossais.
