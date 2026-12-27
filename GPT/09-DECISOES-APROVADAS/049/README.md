# 049 · OHM 0.10.30 · Aparo, mobilidade e inteligência dos chefes

Aprovada pelo criador. Base de implementação — 0.10.29, ada6a66 ou sucessor no ramo de desenvolvimento. A main armazena a orientação. Preservar 047, 048, Iven fase 1, a Ponte, o novo Quebra-Rodas e as saídas a pé. Caminhos relativos a src/main/java/com/ohm.

## P0 · A onda sonora precisa de uma resposta justa

O criador relata que mal consegue desviar ou se defender das ondas, principalmente as do Último Badalo. Na 0.10.29, Colosso.wave chama area, que só consulta Strikes.rolledThrough antes do dano. Existe esquiva por quadros de invulnerabilidade, mas esse caminho ignora o aparo. Corrigir no servidor e sincronizar a apresentação.

- Regra geral de combate para chefes e criaturas, inclusive Iven e o Devorador — praticamente todo impacto ofensivo discreto não vermelho admite aparo perfeito. Incluir ondas, pisões, leques, saltos, golpes comuns, projéteis e estilhaços. Vermelho nunca admite guarda, aparo ou defesa automática equivalente. Manter esquiva e saída física. Perigos persistentes de cenário ficam fora da regra, com sinal próprio. Documentar exceções reais. Não tornar um golpe vermelho só para evitar a implementação.
- Separar a forma da área da regra de defesa. Azul destaca o aparo, vermelho exige sair ou esquivar. Preservar guarda comum com custo nos ataques que já aceitam bloqueio. Segurar a guarda não neutraliza ondas, azuis ou áreas. Exigir novo toque válido. Não aplicar a penalidade especial do azul a todos os golpes. Preservar a prioridade da esquiva válida e evitar recompensa dupla.
- Último Badalo, TOLL (3) e BROKEN_TOLL (7) em Badalo.java. Julgar quando a frente alcança cada jogador, de frente para a origem, inclusive sem mira travada. Proposta inicial de 6 ticks anteriores ao contato incluindo o instante do impacto, ajustável. Aparo válido anula dano e empurrão daquele pulso para aquela pessoa, restitui vigor e abre a resposta normal uma única vez. O sino continua a sequência, sem interromper o chefe e sem apagar a onda dos colegas. Respeitar distância real do contra-ataque.
- Cada pulso tem seu próprio contato e exige nova defesa. Preservar o segundo toque no tick 18 quando cabível, a supressão pela ferragem esquerda solta e o encadeamento TOLL → DROP. Separar aviso e dano da queda. Limpar o controle de contatos por pulso, jogador e encontro. Não acertar de novo quem rolou através da frente.
- Mostrar uma crista fina de luz azul no chão convergindo com o contato, som crescente e estalo metálico no aparo, breve ruptura local da onda. Antecipar o aviso para quem está perto. Uma segunda batida audível anuncia a segunda onda. Usar o mesmo raio, origem, tempo e oclusão no desenho e na colisão. Comunicar abrigo central, pedra seca quando aplicável e proteção por pilares. Manter fuga correndo com tempo de reação realista, inclusive na borda do anel. Se necessário, ampliar preparo ou desacelerar a frente. Sem flashes longos.
- Revisar Strikes, Vigor, Clash, Fera, Colosso, Devorador e caminhos próprios de dano de área e projéteis. Não limitar a correção à cor do aviso. Atualizar guia e tutorial brevemente.

## P1 · Mobilidade que funciona de verdade

- Cacada.dash na 0.10.29, linha 68. Cue.lane retorna no máximo D + 1, enquanto a aprovação exige D + largura/2 − 0,4. Para Dorso, Devorador, Quebra-Rodas e Badalo a folga exigida é 1,05 / 1,2 / 2,4 / 2,8. O passo rápido é rejeitado até no piso livre. Calcular uma única distância necessária e sondar até ela com pequena margem. Validar volume, destino, chão, paredes, bordas, distância percorrida e cancelamento. Não desativar colisões.
- Cacada.incoming gasta 60–99 ticks de recarga antes de confirmar a esquiva. Verificar trajetória tridimensional, altura, tempo até o corpo e obstáculos. Tentar o lado alternativo seguro. Aplicar recarga longa só ao iniciar o deslocamento, intervalo curto se inviável. Não esquivar de tudo nem reagir a disparos irrelevantes. Preservar as oportunidades do arqueiro.
- Assinaturas de movimento — Badalo pisa e gira com peso, Quebra-Rodas desloca de lado com pinça, Dorso protege o flanco, Devorador recolhe garras e impulsiona terra. Iven conserva o estilo temporal. Ajustar pose, VFX e SFX ao movimento real. Nunca deslocar o dano após travar a mira. Usar a IA em luta livre, respeitar repetição isolada da Arena.

## P1 · Abertura de apoio e cooperação

- Strikes.feedback abre F no aparo e na esquiva perfeita. Support.grant retém só o prazo e Clash.lunge consulta o último aparado por até 36 ticks. Aparar A, esquivar de B e usar F pode avançar para A. Associar a abertura a origem, UUID, dimensão e prazo. O evento válido mais recente substitui o anterior. Restaurar a origem após o tutorial. Validar no servidor vida, alcance e visibilidade. Sem puxar para alvo antigo. Preservar base de 24 ticks, Leitura de 30 e Volta da Guarda sem alvo. Limpar na morte, saída e reinício.
- Cacada.follow redefine previsão ao trocar foco, mas far, shots e blows são compartilhados. Colosso.refocus alterna jogadores. Guardar pressão e distância por participante, expirar eventos velhos em janela móvel, distinguir dano confirmado de golpe recusado e limpar ao fim. Retaliação individual deve mirar o responsável. Resposta coletiva requer aviso de área. Nunca mudar a vítima durante o movimento anunciado.

## P2 · Comportamento e limites

Usar as respostas existentes antes de criar outras. Pressão repetida abre contra-ataque anunciado, fuga prolongada permite interceptação antes da trava, magia à distância incentiva flanco, guarda passiva convida a quebra sinalizada, costas expostas permitem giro. Reagir só ao que o chefe já pôde observar. Sem leitura instantânea das teclas, fintas removidas pela 048 ou perseguição da rolagem após o aviso. Limitar frequência, alternar repertório e preservar recuperação punível. Manter vida e dano até observar a mobilidade corrigida.

Arena.Setup já ocupa as 16 espécies e os 8 terrenos disponíveis. Não acrescentar ordinais antes de versionar a codificação com compatibilidade. Fase 2 de Iven fica para depois — ideia Eco do Instante, repetição de um traçado fixo após sinal sonoro, aparável se azul. Fora desta entrega.

## Execução e entrega

Usar .claude/skills/ohm-combate, ohm-golpes, ohm-engenharia e ohm-otimizacao nas seções relevantes. Consultar ohm-animacao-3d e ohm-arte só se necessário. Economizar tokens com buscas e trechos dirigidos, sem releitura do histórico nem regeneração ampla. Sem testes automáticos, GameTests, abrir Minecraft, simulação ou capturas. Uma compilação jar -x test ao final se o código estiver pronto. Preservar a versão anterior, não trocar JAR com partida ativa. Publicar código e registro no ramo de trabalho, informar hash, instalação e pendências reais.

Entregar ao criador um roteiro manual curto — Badalo 3 e 7 perto e longe, segunda onda com e sem ferragem, guarda mantida versus toque, vermelho atravessando defesa, chefes em piso livre e junto a coluna, flecha alta versus rasante, F após A/B e dois jogadores defendendo o mesmo pulso independentemente. Não executar esse roteiro.
