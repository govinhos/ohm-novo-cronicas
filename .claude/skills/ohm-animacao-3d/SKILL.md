---
name: ohm-animacao-3d
description: Animar o jogador com Blender e Epic Fight, articulações, apoios, expressões e peso de criaturas, passageiros e montarias em OHM.
---

Em client/render procure DevoradorModel, RastejanteModel ou art/CarriageModel. Localize a origem do tempo e o estado da entidade antes de alterar ângulos.

- Divida o gesto em preparação, contato, transferência de peso e recuperação. Escolha o ponto que permanece fixo em cada apoio. Calcule a pose relativa ao pai e restaure a pose base antes de aplicar a animação. Não acumule rotações por quadro.
- No Devorador, mantenha os ganchos apoiados enquanto tórax e quadril sobem. Compense a rotação do corpo nas pernas e canelas. A mandíbula e as placas respondem com atraso. Na carruagem, use o banco como referência da pelve e acompanhe a oscilação nos ombros.
- Interpole entre estados da entidade. Preserve o instante de contato definido pelo combate. Evite guardar o progresso individual em um modelo compartilhado entre criaturas. Ao recarregar, derive a pose da fase atual.
- Antes de adotar outra biblioteca, identifique qual articulação ou transição ela resolve e como manter a cena funcional na configuração suportada.

## Lição 0.8.0
- O fim do preparo precisa de uma parada legível: recolha a cabeça e segure nos últimos 28% antes do bote.

## Referência permanente dos ataques
- Siga `ohm-combate`, seção "Referência permanente". O corpo lê o mesmo `Cue` do sinal: preparo, parada legível e bote das criaturas da 0.8.0 são o padrão para toda espécie nova.

## Combate humanoide com Blender
- Use Blender 4.5 LTS em segundo plano para animar o jogador. Consulte tools/blender/README.md. Blockbench continua útil para a geometria. Blender é ferramenta de autoria, sem dependência no JAR.
- No lançamento da Marreta Colossal, parta do clipe-base do gerador, nunca da saída já retocada. Preserve a empunhadura, o movimento da raiz, os apoios, as janelas do Epic Fight e a autoridade do servidor. Mantenha a etapa de pós-processamento reproduzível.
- Crie uma variante fora de src. Se o gerador, o esqueleto ou a fase mudou, reconcilie antes de integrar. Não rode testes automáticos, render, capturas, cliente ou servidor. Diferencie geração de arquivo de validação em partida.
