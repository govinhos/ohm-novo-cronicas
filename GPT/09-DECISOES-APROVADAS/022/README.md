# Orientação 022 · Fundamentos de Aevyr · 0.9.2

## Prompt para Claude

**Primeiro conclua e publique a 0.9.1 separadamente.** Leia o [complemento da 021](../021/05-Complemento-0.9.1.md) e a [arena](../021/README.md). Preserve um commit identificável com o JAR, código e documentação da 0.9.1 para o criador jogar essa versão mesmo depois dos próximos commits. Se já publicada, parta dela e preserve correções posteriores.

**USE AS SKILLS DO PROJETO. NÃO RODE TESTES AUTOMÁTICOS.** Leia CLAUDE.md e use as seções pertinentes de ohm-engenharia, ohm-combate, ohm-campanha, ohm-arte, ohm-animacao-3d, ohm-mods e ohm-otimizacao. Para mudanças nas falas, use ohm-dialogo. Atualize as skills com causas confirmadas e regras reutilizáveis. Evite reler todo o histórico. Mantenha ohm.autotest desligado. Não abra Minecraft, servidores, navegador automatizado, renderizadores nem capturas. Faça revisão estática do código e dos diffs. Para cada JAR necessário, no máximo uma compilação incremental sem testes, limitada a cinco minutos. Se falhar, informe o bloqueio sem ciclos de tentativa.

### Pontos de atenção para o fechamento da 0.9.1

Revisão estática da 0.9.0, sem reprodução em partida. Confira as mudanças recentes antes de corrigir.

- Guild.garrick pode concluir Q01 antes da entrega de Bruma. ClientGuild deixa de sugerir Hale depois dessa etapa. Preserve o objetivo de montaria enquanto estiver pendente, inclusive em saves antigos, sem pagar a missão de novo.
- Yard.restart repõe vigor. No snapshot e no retorno, preserve também o saldo de vigor do Epic Fight de entrada, respeitando o limite atual e a ausência do mod.
- Encerre empréstimos e ações em curso de Support e limpe a abertura no servidor e na HUD antes de restaurar o inventário ao reiniciar, sair ou desconectar. O fim de uma ação antiga não pode afetar a campanha.
- Mantenha compatibilidade da rede de treino. Yard.Spec reserva quatro bits para Mode. Valide permissões, IDs, fases e sala no servidor. Evite mudar ordinais salvos. Documente migração e versão do protocolo se necessário.
- Identifique verificações rígidas de Layout.ELDHOLLOW em Support e nos sistemas relacionados. Centralize a autorização de combate por contexto de campanha e treino. Preserve a exclusão de mundos comuns. Não altere o gerador.

## Entrega 0.9.2

Objetivo: reduzir o trabalho para acrescentar uma arma, criatura ou missão real. Evolua os sistemas já presentes. Mostre cada mudança funcionando no fluxo de dados de pelo menos um caso existente por leitura do código. Preserve o balanceamento, as cinematográficas, a identidade visual e as decisões narrativas atuais.

1. **Criaturas.** Comece pelo Sílex e uma variante de treino do Devorador. Separe dados configuráveis de comportamento especial. Perfil com ID estável, vida, postura, dano, velocidade, território, fases, recompensa, acesso na arena e lista de golpes. Cada golpe declara alcance, preparo, recuperação e tipo de sinal. Reutilize Cue, Lesson, Telegraph e Strikes. Servidor decide dano e contato. Não retire avisos nem generalize a cinemática de Q00. Preserve os ataques originais quando um perfil opcional faltar. Use [021/criaturas.json](../021/criaturas.json) como estudo, sem importar os números da maquete sobre a campanha.
2. **Armas.** Estenda Arms, Loadout e os registros existentes. Identifique família, raridade, atributos, modelo, preset do Epic Fight, cadeia, custos por recurso, habilidade G, apoio F e maestria. Mapeie as duas espadas e a lança atuais. Espadas compartilham maestria, mas a de treino não recebe inscrição. Preserve troca, teclas, saldo único de vigor e itens antigos. Documente como incluir uma quarta arma. Não implemente as 30 armas do catálogo nesta versão.
3. **Itens.** Classifique armas, armaduras, acessórios, materiais, consumíveis, relíquias e itens de missão. Permita que uma relíquia de história seja protegida independentemente de sua raridade. Use o [estudo do Núcleo](../021/03-Atlas-e-itens.md). Preserve CORE_PENDING e CORE_DONE, proteja contra consumo, venda, descarte e perda e trate inventário cheio. Diferencie a transcrição de uma peça física. Não conceda novo original por simples ausência no inventário. Reserve fragmentos para variantes selvagens. Treino sem recompensas.
4. **Bestiário.** Integre ao Guia da Lanterna. Ficha com retrato, descrição, habitat, ataques observados, materiais, fraquezas e encontros. Registrar uma observação legítima, inclusive pacífica, sem exigir abate. Comece com Sílex e Devorador. Reutilize a descoberta na seleção de treinos. Mantenha o catálogo administrativo separado e evite spoilers.
5. **Diário e contratos.** Um mesmo estado por jogador alimenta diário, marcador, HUD e mapa. Defina IDs de missão, requisitos, NPC ou local, etapas, recompensa única e consequência. Diferencie campanha, secundária, contrato e exploração. Mostre como Q01 e Q02 usam isso sem reescrever Q00. Documente um contrato de exemplo sem ativar novos capítulos. Preserve pistas coletadas cedo e não libere cenas futuras.
6. **Exploração.** Parta do minimapa da 0.9.1. Persistência por mundo, dimensão e jogador para regiões, estabelecimentos, pontos de interesse e marcas pessoais. Separar descoberta validada pelo servidor de ícone manual. Manter retorno de saves e evitar carregar chunks distantes para o mapa. Não alterar terrenos ou instalar mods em lote.
7. **Mods.** Atualize docs/COMO-ABRIR.md e o radar com versão, dependências, lados exigidos, configuração, conflitos, fonte e limitações. Distinga pesquisado, arquivo localizado, detectado, integrado e confirmado em partida. Não declare compatibilidade sem evidência.
8. **Guias e entrega.** Escreva guias curtos para adicionar arma, mob, habilidade, missão e recompensa, com caminhos e um exemplo real. Publique a 0.9.2 separadamente com fontes, recursos, ferramentas, docs e JAR se gerado. Informe skills usadas, mudanças concretas, migração, pendências, limitações da análise estática e roteiro curto de avaliação manual pelo criador. Não aguarde o retorno do criador para trabalhar nas partes independentes.

## Arsenal e Laboratório de Builds · estudo de direção

[Catálogo para leitura no GitHub](Arsenal.md) · [Laboratório interativo](Laboratorio.html). Para usar no celular, baixe o HTML pelo botão de arquivo bruto e abra no navegador com JavaScript habilitado. É um único arquivo offline. Os valores experimentais e nomes novos estão em avaliação. Não são uma tabela de balanceamento aprovada nem dados de save. Os planos do Atlas artístico, Bestiário II, Guilda e montarias continuam como estudos criativos posteriores.
