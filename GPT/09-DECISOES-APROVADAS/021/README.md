# 021 · A Guilda, a Arena e a Exploração · OHM 0.9.1

**Claude, leia primeiro o [complemento aprovado da 021](05-Complemento-0.9.1.md). USE AS SKILLS. NÃO RODE TESTES AUTOMÁTICOS.** O complemento define as prioridades da 0.9.1 e antecipa o minimapa local. Mantenha os requisitos da Arena do Criador abaixo. A 0.9.0 foi entregue no [commit 383d550](https://github.com/govinhos/ohm-novo-cronicas/commit/383d550faa0627f114cb487a17785d1ce85d6100). Trabalhe sobre a versão atual, preservando correções posteriores.

**Use as skills do projeto. Não rode testes automáticos.** Leia CLAUDE.md e as skills ohm-engenharia, ohm-combate, ohm-animacao-3d e ohm-arte. Consulte ohm-campanha para persistência, ohm-otimizacao para salas e limpeza e ohm-mods se tocar na integração do Epic Fight. Registre lições novas e reutilizáveis na skill correspondente. Não abra cliente, servidor, navegador automatizado, renderizador ou capturas. Mantenha ohm.autotest desligado. Revise código e diffs por leitura. Para entregar o JAR, no máximo uma compilação incremental sem testes, limitada a cinco minutos, sem repetir tentativas.

## Leitura focada

Leia a regra permanente do [020](../020/020-Combate-e-Bestiario.md), o [manual de arena](02-Arena-e-criaturas.md), os [perfis](criaturas.json) e apenas as partes necessárias de [Arena.html](Arena.html). Consulte as pranchas [Bestiário](Bestiario.png) e [Chefes](Chefes.png) quando precisar de silhuetas. Não carregue as edições HTML com imagens em base64 no contexto. Os sete perfis são estudos de design. O protótipo simplifica alcance e tempo. Preserve a física, as teclas remapeadas, a HUD e os valores reais do jogo.

## Ordem interna de implementação da arena

1. Estenda yard/Yard.java, yard/Report.java, client/yard/YardScreen.java e ReportScreen.java. A 0.9.0 já oferece boneco, sinais, dupla, fases do Devorador, desafios, ritmo, repetição e retorno por jogador. Preserve Garrick, H, a prova de Q02 e os saves. Mantenha o pátio livre após Q02 como na entrega atual. Disponibilize uma entrada independente para o criador autorizado experimentar sem concluir campanhas.
2. Acrescente Aprender, Duelo e Montar encontro. Exiba retrato, sinais, golpe, fase, terreno, equipamento e resumo antes de invocar. Permita reiniciar, limpar e sair sem reabrir o mundo. No modo criador inclua imunidade opcional, alvo passivo, recuperação de postura ajustável e histórico dos cinco últimos contatos. Mostrar cedo ou tarde só com entrada medida. Em jogo normal liberar criaturas observadas, inclusive por solução pacífica. No catálogo do criador liberar todas as implementadas e identificar claramente as futuras.
3. Use um serviço no servidor para painel e comandos /ohm arena entrar, invocar, golpe, fase, repetir, limpar e sair. Confira a permissão real, dono da sala, capacidade, IDs e parâmetros antes de alterar o mundo. Permita até três comuns ou um chefe. Garanta que invocar repetidamente não acumule atores. Nunca aceite coordenadas arbitrárias do cliente. Yard.Spec reserva quatro bits para Mode e já há 13 modos. Preserve ordinais e separe os IDs de criatura, fase e terreno do modo. Se o protocolo mudar, atualize os dois lados e a documentação.
4. Entregue piso seco e galeria com pilares, altura diferente e saída segura. Use os inimigos reais do jogo. Priorize Sílex e Devorador completo ou por fase, depois Javali do Sulco com porteira de treino restaurável como primeiro modelo novo de validação. Preservar a âncora de fissura já existente e localizar dependências restantes de Layout.GROUND, alvos, efeitos e limpeza. Uma réplica deve funcionar fora da clareira sem ativar Tess, sequências de Q00, Núcleo ou alterações permanentes no terreno.
5. Reutilize Cue, Telegraph, Strikes, Lesson.Attacker e o vigor único do Epic Fight. Azul para aparo, vermelho para saída da faixa ou esquiva, âmbar para área. Corpo, som, desenho e contato sincronizados. Recomece o preparo após a lição, preserve aprendizado por personagem e não pause salas alheias. Só permita cobertura quando o cálculo de dano também a respeitar. Não desacelere o servidor inteiro.
6. Reutilize ohm:patio_volta e a sessão individual. Preserve inventário, maestrias, cargas, durabilidade, poções, vida, posição e progresso. Encerrar em saída, derrota simulada ou desconexão, recuperar após interrupção e limpar efeitos, inimigos e projéteis da sessão. Sem saques, XP, duplicação de empréstimos ou recompensas de história. Preserve exclusivamente a recompensa única da prova Q02 na missão.

## Entrega

O criador deve conseguir entrar, invocar, repetir um golpe, alternar fase, mudar equipamento, limpar e sair com a campanha intacta. Documente como acessar e autorizar a arena em mundo solo e servidor, comandos implementados, versão do protocolo, JAR e pendências. Publique no padrão do projeto. Informe as skills usadas, o que reaproveitou da 0.9.0, o que ficou por implementar e um roteiro breve de avaliação manual pelo criador. Identifique explicitamente o que recebeu apenas revisão estática.

## Acervo aprovado para as etapas seguintes

Os estudos preservam a redação original e seus diagnósticos da 0.8.0. O minimapa de Havenfall e Eldhollow, o mapa ampliado e as marcações pessoais entram na 0.9.1. O restante do bestiário, encontros selvagens, continente generativo, atlas intercontinental, oficina e continuação da campanha ficam para depois. Não instalar mods em lote.

- [Campanha até Q13 e lore](01-Campanha.md) · [Atlas e itens](03-Atlas-e-itens.md) · [Radar de mods](04-Radar-de-mods.md)
- [Arena, atlas e oficina em um único arquivo](Expedicoes.html) · [Caderno do criador para celular](Leitura.html)
- [Fonte do caderno](Caderno.html) · [Fonte da arena](Arena.html) · [Dados de sete adversários](criaturas.json)

Para usar no navegador, baixe a edição em arquivo único pelo botão de download de arquivo bruto do GitHub e abra o HTML localmente. Os fontes menores usam as imagens da mesma pasta.

![Quebra-Rodas e O Último Badalo](Chefes.png)
