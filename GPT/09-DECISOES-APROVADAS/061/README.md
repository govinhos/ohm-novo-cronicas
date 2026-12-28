# 061 · Reforma artística dos efeitos, piloto Ezran (0.10.42)

Pedido do criador em 27/12/2026: reformar a fundo os VFX do OHM, começando por Magma, Nevasca e Conjunção. **As outras habilidades do Ezran só mudam depois de ele avaliar estas três no Minecraft.** Mecânica preservada: dano, IA, tempos, alcance e sinais do chão são os mesmos.

## Direção
- **Magma:** a faixa inteira fere no primeiro instante, então a fenda acende inteira na hora. Só lajes, línguas e estilhaços correm por 8 ticks. Depois esfria e devolve o piso.
- **Nevasca:** lança sólida que gira, com o raio preso dentro. A ponta encosta no centro da marca no prazo dado pelo servidor. Uma descarga por impacto, só no impacto.
- **Conjunção:** o abrigo se lê pelo desenho (arco duplo, setas para dentro, selo), mesmo sem cor. Os outros três têm X e um arco que fecha até a pancada. Fogo sobe em línguas, gelo fecha em facetas, terra suspende e devolve, raio é breve.
- Vermelho continua só de "não apara"; fogo é laranja e ferrugem.

## Base para o resto do jogo
Cena, matéria, malha e textura viraram recurso em arquivo, relido com F3+T. Orun, Aethr, Nhar, armas e chefes chamam `client/vfx/Recipe.play`. Formato em `tools/vfx/README.md`. Efeito antigo só passa para receita quando for a vez dele.
