# Estado: 0.10.13 · Orun com uma tecla por elemento (25/12/2026)

**Ainda sem JAR.** A única compilação da entrega parou em um método que faltava em `OrunFour` (`shut`, exigido por `Manifest.Kit`). Foi o único erro acusado e está corrigido, mas a correção não foi compilada: falta a autorização do criador para uma segunda tentativa. Nada foi visto nem ouvido em jogo. A campanha não mudou.

**Decidido pelo criador:** uma tecla por elemento, sem coleta e sem fusões. Só na Arena, com o novo combate ligado (J); desligado, voltam as técnicas e as teclas antigas, que continuam guardadas.

| Tecla | Elemento | O que faz |
|---|---|---|
| 1 | Fogo | O corpo avança uns três blocos e queima quem estiver no caminho |
| 2 | Água | Puxa quem estiver até oito blocos à frente e se fecha em volta |
| 3 | Terra | Ergue quem está perto e deixa placas que seguram um golpe |
| 4 | Ar | Lança em volta e recua; com a tecla de lado, sai girando para lá |
| Página + 1 | Suprema | Água, ar, fogo e terra em sequência no mesmo círculo |

- **Onde:** regras em `combat/OrunFour`, cenas em `client/vfx/OrunScenes`, gestos em `tools/anim/elementos.py` (sete clipes, `--medir` sem avisos), com qualquer arma.
- **Reutilizar:** um `Kit` próprio por modo, com os números de habilidade que já existem. Aethr e Nhar podem ser simplificados assim.
- **Prevenção:** `tools/Assinaturas.java` agora acusa método de interface que faltou.

**Limites:** o ícone da suprema ainda é o da água; sem o Photon o desenho é o antigo; no ar, montado ou com o arco armado não há gesto novo, só o efeito. Danos e tempos são hipóteses.

**A observar:** se cada elemento se reconhece sem ler; se o fogo atravessa o inimigo ou para nele; se a água puxa perto demais; se a suprema esconde o alvo; se armas longas riscam o corpo nos giros do ar.
