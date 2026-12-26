# Estado: 0.10.15 · Combate aéreo, cortes em pincelada e Aethr refeito (26/12/2026)

Orientação 034. Revisado só por leitura: nada foi visto nem ouvido em jogo e nenhum teste ou validador foi executado, por pedido do criador. Só na Arena, com J ligado. A campanha não mudou.

**Crash:** `impacto.patch` incorporado; `Powers.Grip` e `Forms` aceitam a falta da arma.

| Ação (Marreta e Foice Colossais) | Comando |
|---|---|
| Lançar | Segurar o ataque depois de um corte e soltar com Frente apertada |
| Perseguir | Atacar de novo depois do lançamento confirmado |
| Golpes no ar | Atacar no ar, até dois por salto |
| Queda com a arma | Manter o ataque durante um golpe no ar, ou atacar pela terceira vez |
| Esquiva no ar | Tecla de esquiva com uma direção, uma por salto |
| Foice para Marreta | C no ar, depois de um acerto: a queda sai com a Marreta |
| Continuar do chão | Atacar logo depois do pouso |

- **Limites do sistema:** o mesmo alvo não sobe outra vez por 3,5 s. Chefe não sobe; sofre na postura e, quebrado, pode ser perseguido. Couraçado só sobe quebrado.
- **Efeitos:** cortes com largura pela velocidade da ponta e bordas de textura; contato, pouso e reação do corpo atingido.
- **Aethr:** mesmas mecânicas, medidas e tempos; cenas novas e quatro sons de fase.
- **Câmera:** abre no ar para caber o alvo, segue a altura com atraso curto e fecha um pouco no pouso. Com a trava de alvo do Epic Fight ligada, vale a câmera dele.
- **Onde:** `combat/Aerial`, `client/render/Flinch`, `client/vfx/Ink` e `AethrScenes`, `ShoulderCam.aloft`, `tools/anim/aereo.py`.

**Pendências:** as outras armas seguem com um só golpe no ar. O arremate cinematográfico do vídeo ficou no fechamento curto da câmera, sem tomar o controle. Danos, alturas e tempos são hipóteses.

**A observar:** se o lançamento sai quando se quer; se a perseguição chega na altura certa; se a queda assenta junto com o chão; se a Marreta atravessa o corpo no mergulho; se a tinta escura dos cortes se lê à noite; se a câmera incomoda sob teto baixo.
