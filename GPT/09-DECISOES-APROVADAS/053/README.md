# 053 — OHM 0.10.34 · Todo chefe em cena, do começo ao fim

Pedidos do criador (27/12/2026), depois de jogar a 0.10.31: o Último Badalo é a referência para redesenhar os outros chefes; toda morte de chefe tem animação; o golpe que mataria o jogador vira uma cena em que o chefe o finaliza; arma não quebra.

- **Leitura do Claude para "redesenhar":** entrada própria, sala que muda com a luta e golpes ligados à sala. Os modelos continuam os que ele já aprovou.
- **Chefes:** Quebra-Rodas no açude, Dorso de Cobre chefe na mina, Devorador na clareira, Iven na ponte. O Badalo não muda de luta.
- **Regra permanente:** chefe novo já nasce com entrada, sala, queda e golpe final (`entity/Palco`).
- **Queda:** ele resiste um instante, cede, tomba e a sala silencia. Ninguém se fere durante a cena.
- **Golpe final:** só quando o golpe de um chefe mataria. O resultado não muda: a luta está perdida e o relatório vem depois.
- **Durabilidade:** nenhuma arma, do OHM ou comum, gasta. Armaduras continuam como estavam.
- Vida, dano e postura dos chefes não mudam.
