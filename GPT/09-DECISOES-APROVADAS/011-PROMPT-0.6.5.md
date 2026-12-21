# 011 · Claude, implemente OHM 0.6.5

**NÃO RODE TESTES AUTOMÁTICOS.** Não abra cliente, servidor, Minecraft, AutoTest, GameTest, JUnit, capturas ou renderização. Mantenha `ohm.autotest` desligado. Faça revisão estática do diff. Para entregar o JAR, no máximo uma compilação incremental isolada sem testes, limitada a cinco minutos. Se travar, informe o impedimento sem repetir tentativas. O criador avalia em partida.

Leia [CLAUDE.md](../../CLAUDE.md) e o [parecer 006](../08-REVISOES/PARECER-006-0.6.4.md). Parta da 0.6.4 preservando mudanças posteriores e a [010](010-POS-0.6.3.md). **Use as [skills da 007](007-SKILLS-CLAUDE.md) indicadas em cada etapa.** Se não forem descobertas, abra os SKILL.md correspondentes. Consulte apenas o código e as imagens relevantes para a etapa. Execute todos os blocos abaixo, começando pelos dois primeiros. As durações e os gestos são propostas de direção ajustáveis.

## 1 · Epic Fight e rolamento

Use `ohm-mods`, `ohm-engenharia` e `ohm-combate`.

1. Corrija EpicFightServer para NeoForge 1.21.1 e Epic Fight 21.17.3.1. No servidor, obtenha o PlayerPatch do jogador. A assinatura observada foi `PlayerPatch.getSkill(SkillSlot)` com `SkillSlots.DODGE`, seguida de `SkillContainer.getSkill()` se houver recipiente. Ao usar reflexão, selecione a sobrecarga por tipo, pois também existem versões para Skill e int. Retire a dependência de getSkillCapability. Mantenha o jogo carregável sem Epic Fight.
2. Distinga mod ausente, API indisponível, perfil ainda carregando, espaço vazio, Roll equipado e outra esquiva equipada. Falha de API merece um aviso único e útil. Nunca substitua uma escolha existente do jogador. Se vazio, ensine e equipe Roll antes do treino, confirme o identificador real após sincronização e só então marque o aprendizado. Corrija saves que já passaram por Tessa e receberam a dica errada. Não repita comandos a cada tick.
3. Ao equipar a espada de viagem, confirme o modo de combate antes de marcar swordTaught. Separe o aprendizado persistente por personagem do estado temporário de conexão. Limpe o que pertence à sessão anterior ao trocar jogador, mundo ou respawn. Não deixe uma falha temporária desativar a integração para sempre. Preserve a intenção até terminar o último diálogo ou corte, sem forçar a reativação após uma saída manual.
4. Preserve R para alternar modo e V para poção quando livres. Confira V **antes** da migração. Em conflito com tecla personalizada, ofereça remapeamento dentro do jogo sem sobrescrever outro comando. Use os identificadores exatos de esquiva e troca de modo nas dicas, evitando pesquisa parcial por “switch”. Não duplique vigor, imunidade, comandos ou dano.
5. Em Rest, identifique a esquiva pela ação real do Epic Fight no servidor. Voo, animação genérica e habilidade equipada não comprovam que o jogador está rolando. Impeça beber durante a esquiva e interrompa o gole se a esquiva começar. Sem consumir dose em interrupção. Preserve cura, cargas e retorno por cama ou fogueira.
6. Faça a espada inicial ter uma sequência curta e legível, com corte diagonal, retorno lateral e recuperação que permita esquivar. Confira o aviso de datapack de minecraft:wooden_sword separadamente. Isole a configuração na espada do OHM. Integre a jian de Ascended Arts para o treino de Garrick se a versão e dependências forem compatíveis. Se o arquivo faltar, entregue a configuração verificável, registre a limitação e prossiga com todos os outros itens. Não antecipe poderes de Q06.

## 2 · Devorador de Ecos — animações tridimensionais e ameaça

Use `ohm-animacao-3d`, `ohm-arte`, `ohm-combate`, `ohm-cena` e `ohm-otimizacao`. **Reabra agora** [gestos](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/gestos.png), [Devorador](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/devorador.png) e [luta](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/luta.png). Registre uma decisão visual tirada de cada uma. Se não puder visualizar alguma, informe qual.

Trabalhe diretamente em DevoradorModel, no renderizador e na sincronização com Devorador. Preserve os seis membros, o basalto, o ombro com musgo, os discos e a garganta. Cada golpe precisa ser reconhecível pela silhueta em terceira pessoa mesmo sem som, partículas ou cor.

| Golpe | Preparação e contato | Recuperação e resposta |
| --- | --- | --- |
| Garra | Em 0,9 s, transfira o peso para o lado oposto, abra o gancho e torça o tórax. A ponta descreve o mesmo arco do dano. | Se errar, a garra finca no chão. O ombro puxa duas vezes antes de soltar. Flanco livre. |
| Investida longa | Dois ganchos elevados, garupa baixa, cabeça alinhada e duas passadas que ganham velocidade. Fixe a rota antes do avanço. | Esquiva lateral. No pilar, as placas abrem por inércia e a cabeça cede. |
| Arraste | Um gancho cravado, corpo inclinado e passada assimétrica. A ponta deixa um sulco contínuo na trajetória curta. | Freada com as traseiras e uma janela para punir o lado exposto. |
| Pulso | Duas inspirações expandem a garganta em sequência. As patas se afastam, o peito comprime e a onda parte no contato. | Pedra interrompe som, efeito e dano. A garganta desce após o esforço. |
| Eco | Patas batem em sequência. A primeira batida marca o leque. Após 1,6 s, o chão responde de baixo para cima. | A segunda batida atinge só a marca visível. Dê espaço para sair e contra-atacar. |

Na fase 2, faça os discos se abrirem antes do rugido e apresente arraste e eco nas primeiras oportunidades válidas. Limite tentativas de reposicionamento. Se faltar espaço, use um golpe seguro e tente novamente depois. Só marque o ataque após execução. Preserve ou reinicie os marcadores de acordo com a tentativa. Sem invulnerabilidade para forçar exibição. Não aumente vida ou dano nesta rodada.

Use o relógio da entidade e interpolação para os apoios, a mandíbula e as placas. Alinhe preparação, instante do acerto, área atingida, SFX e recuperação. Não deslize patas fixas nem sobreponha golpes. Preserve a câmera livre durante a luta, a introdução até o ombro e a leitura em qualidade baixa.

## 3 · Recompensas, Tess, tutorial e carruagem

- **Núcleo e drops** · `ohm-engenharia` e `ohm-campanha`. Separe vitória e entrega por jogador. Grave uma recompensa pendente até confirmar entrega bem-sucedida. Se cair marcada por mochila cheia, rastreie sua identidade para não duplicar ao reconectar. Recupere falhas sem ressuscitar o chefe ou apagar inventários. Na migração, ausência do item não prova que nunca foi entregue. Autorize recompensas por origem e tipo, incluindo espada, materiais permitidos e Núcleo. Preserve pertences do jogador e bloqueie sementes, pisoteio e drops comuns só na campanha.
- **Tess** · `ohm-dialogo` e `ohm-campanha`. Escolha terreno firme e visível a partir da última curva, com rota a pé. Se houver obstáculo, reposicione com segurança e use a posição real para câmera e interação. Anime a pedra erguida e as pancadas antecipadas da 010. Separe reencontro em curso e concluído. Só confirme F_REUNION após a última fala válida. Ajuste Talk.begin, dialog_end, retomada e gatilho do chefe juntos. Cancelar, morrer ou desconectar permite retomar sem sobrepor falas nem disparar o chefe cedo.
- **Tutorial** · `ohm-dialogo` e `ohm-combate`. Uma dica visível por vez, sem travar movimento ou trocar modo. Adie dicas durante falas e cortes. Marque a exibição efetiva, descarte dicas obsoletas e nunca confunda balão com execução de uma esquiva. Use as teclas atuais e a habilidade confirmada. Adicione “Rever tutorial” à ficha, ligado à ação existente, sem recriar monstros, recompensas ou etapas. Preserve saves anteriores ao traçado 8.
- **Carruagem** · `ohm-cena` e `ohm-otimizacao`. Consulte [caravana](../10-ARTES-CONCEITUAIS/ARTBOOK-VOL-01/pranchas/caravana.png). Preserve as janelas reais e o perfil escolhido. Garanta uma referência estável ao NPC sentado durante toda a viagem, inclusive se a entidade sair da área renderizada. Evite buscar todas as entidades por quadro. Remova registros e instâncias antigos de PassengerModel depois de conferir seus usos. Nunca volte aos bonecos genéricos.

## Entrega

Publique a 0.6.5 com código, fontes de recursos, documentação e JAR se gerado. Registre em docs/DESENVOLVIMENTO.md as skills e pranchas realmente consultadas, a compatibilidade com saves antigos e as pendências. Atualize instruções de instalação e teclas. Não declare validação em partida por ter compilado.

Resuma para o criador o SHA e o que observar na partida — modo após diálogo, rolamento equipado e ensinado, gole interrompido, diferenças entre os cinco ataques, Tess após interrupção, Núcleo com inventário cheio e revisão das dicas.
