# Iven · O Duelista do Véu

**[Estudo 02 · A quinta passagem no Blender](Bellmoor-02/README.md)** · [Vídeo](Bellmoor-02/Iven.mp4) · [Apresentação para celular](Bellmoor-02/Bellmoor.html) · [Cena 3D](Bellmoor-02/Bellmoor.blend) · [Ponte](Bellmoor-02/Ponte.png) · [Orientação 045](../../09-DECISOES-APROVADAS/045/README.md)

**Bellmoor · Projeto criativo aprovado · Modelos v0.1 para Blockbench**

Iven precisa de uma testemunha para provar a passagem de sua irmã. O quinto golpe da sequência, o espaço vazio no véu e a marca no sabre contam a mesma história. Este pacote fica reservado para depois da [orientação 044](../../09-DECISOES-APROVADAS/044/README.md). Nenhum recurso desta pasta está registrado no mod.

![Vistas dos modelos reais em pose de apresentação](modelos/Vistas.png)

## Para o criador

- [Projeto narrativo, duas fases, vitória alternativa e recompensa](Direcao.md)
- [Arte de Iven](Iven.png) · [Arte do confronto](Aparo.png) · [Prompts das imagens](Prompts-de-arte.txt)
- [Treino de ritmo em arquivo único](Duelista.html) · Baixe o arquivo pelo botão de download do GitHub e abra no navegador. As imagens já estão incluídas. O [HTML leve para editar](Treino-fonte.html) usa as duas imagens PNG da mesma pasta.
- [Pacote dos modelos](Iven-Contratempo-Blockbench.zip) · Extraia e abra os arquivos .bbmodel em separado. As texturas estão incorporadas e acompanham os modelos também em PNG.

## Para a equipe de arte e implementação

| Projeto | Conteúdo |
|---|---|
| [iven_duelista_veu.bbmodel](modelos/iven_duelista_veu.bbmodel) | Formato livre 4.10, 166 cubos incluindo o sabre, 28 grupos, [atlas 512 × 512](modelos/iven_duelista_veu.png). |
| [contratempo.bbmodel](modelos/contratempo.bbmodel) | Item Java 4.10, 58 cubos, 4 grupos, [atlas 256 × 256](modelos/contratempo.png), UV em 16 × 16. Exibição em mão direita, esquerda, primeira pessoa, inventário, chão e moldura. |

O chefe mede cerca de 2,1 blocos na escala de 16 unidades por bloco. Manter a colisão do corpo separada do véu e da arma. A máscara de cerâmica com emenda de latão, a manga clara e o perfurador no cinto identificam o braço armado e a profissão de Iven.

**Animações de estudo.** Em Blockbench, abrir o personagem e selecionar a aba de animação. Os três clipes servem para estudar pivôs e ritmo. `vigilia` dura 3 s em repetição, com respiração e movimento defasado do tecido. `saudacao` dura 1,8 s. `intervalo` dura 1,6 s e retém a pose de 0,50 a 1,10 s. Os 12 ticks dessa retenção são a referência visual para o quinto golpe. O servidor decidirá o contato uma única vez. Faltam locomover, atacar, reagir, aparar e render-se no jogo.

**Véu.** Animar em sequência `veu_raiz`, `veu_meio` e `veu_ponta`. Na suspensão de Aethr, interromper também a oscilação ambiente. Usar os quatro quadrados claros e o contorno do quinto como sinal complementar à contração azul e ao clique do perfurador. Evitar depender só da cor.

**Sabre.** O NPC já empunha uma cópia integrada sob `mao_dir → contratempo → inclinacao`. A geometria repete a do item na escala do personagem. Se o renderer desenhar o ItemStack na mão, ocultar ou excluir a cópia integrada antes de exportar. A versão independente é a única arma para o jogador, em comprimento integral. A empunhadura tem centro em [8, −3, 8]. Manter o alcance e os rastros vinculados à lâmina. A técnica de atraso substitui a resposta pesada e causa dano uma única vez.

**Integração futura.** Conferir a versão corrente de `tools/bb/exporta.py` no ramo de desenvolvimento. Trabalhar em cópias sob `arte/blockbench`. Preparar o caminho de criatura para Iven e o de item para Contratempo. Reaproveitar a família de lâminas curvas. Iniciar pelo recorte da Arena da ficha, mantendo a campanha separada até aprovação da jogabilidade. Esta versão foi criada diretamente no formato .bbmodel. A prancha mostra os cubos e texturas em pose ilustrativa, sem shaders do jogo. Abertura no editor, exportação Java e funcionamento em jogo seguem pendentes.

**Fontes.** [Gerador em Node.js](modelos/gerar.cjs) sem bibliotecas externas. Para reconstruir o estudo execute `node gerar.cjs` numa pasta vazia com uma cópia do gerador. Ele grava no diretório atual e recusa sobrescrever modelos existentes. Os UUIDs de uma nova geração podem mudar. Preserve as edições manuais no Blockbench.

![Visão conceitual do confronto](Aparo.png)
