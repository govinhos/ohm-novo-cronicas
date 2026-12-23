# OHM · Oficina de Blockbench · orientação 023

Abra um .bbmodel em Arquivo > Abrir modelo. Os oito projetos são genéricos, com cubos e textura PNG de 256 × 256 incorporada. Há também cópia externa. Salve suas alterações numa nova versão e mantenha o nome lógico dos grupos. Se alterar uma textura externa, importe a revisão no projeto antes de salvar. A textura incorporada é a referência inicial.

## Armaduras
- cais, estrada, guarda, haldrik, arquivo e vigilia. As imagens -vistas.png registram frente, lateral e costas. A coleção usa dois conjuntos por linha na mesma ordem.
- Manequim de 32 unidades de altura sem capacete. Cabeça de oito, corpo de oito por doze, braços clássicos de quatro. Pés em Y zero. Frente em Z negativo. REF_ identifica o rosto e cabelo do manequim. Oculte e exclua esses cubos da malha final de armadura, inclusive em exportadores que ignorem a propriedade export.
- Grupos head, body, right_arm, left_arm, right_leg e left_leg. Direita e esquerda são do personagem. Crie uma cópia antes de editar pivôs ou converter o formato. A capa ligada ao corpo é rígida. Separe ou encurte a parte inferior antes dos testes de agachamento. Modele uma variante para braços finos.
- As quatro zonas do laboratório são escolhas de aparência e design. Definir o mapeamento de slots de Minecraft no projeto. Não dar proteção em duplicidade. A Vigília é o sexto estudo, com 2/8/2/4 de proteção e peso 1/3/1/2. Duas peças reduzem em 3 o custo da guarda comum. Valores experimentais.

## Dois exercícios extras
- lanca-patrulha.bbmodel tem haste, ponta e fita. Ajuste o encaixe na mão a partir da empunhadura e confira as duas mãos no Epic Fight. Os grupos são independentes. Para animar o conjunto, crie um grupo pai comum sem alterar o espaço local.
- javali-sulco.bbmodel tem cabeça, presas como cubos da cabeça, corpo e quatro pernas. As pernas giram na raiz. Construa primeiro o gesto de duas raspadas, trava aos 18 ticks e partida aos 26. Sincronize impacto com colisão real do avanço. Nenhuma animação está incluída.

## Trabalho para Claude

Siga a orientação 023 em GPT/09-DECISOES-APROVADAS/023-OHM-Blockbench.md. Preserve as fontes e adapte as versões já existentes na branch da 0.9.5. Use as skills do projeto. Não rode testes automáticos.

## Estado da entrega
Fontes de modelagem, sem validação no editor ou no Minecraft. A prévia do site é uma projeção ortográfica dos cubos com iluminação fixa. Edições salvas no Blockbench não sincronizam sozinhas com o laboratório. O gerador é uma referência da primeira versão. Nunca o execute por cima das edições manuais.

