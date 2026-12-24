# 030 · OHM 0.10.8 · Treino sem custo e refinamento do combate

[Prompt principal](Prompt-0.10.8.txt) · [Prompt do modo gratuito](Prompt-Tudo-Livre.txt) · [Guia da 0.10.7 para o jogador](Guia.md) · [Guia offline](Guia-Offline.html)

Base da revisão por leitura — [6b96044](https://github.com/govinhos/ohm-novo-cronicas/tree/6b96044/src/main/java/com/ohm). Preservar o que já foi corrigido em commits posteriores. O guia descreve a versão anterior e não é leitura necessária para Claude.

## 1 · Prioridade imediata · Coleta de Orun e emotes

Skills — ohm-engenharia e ohm-mods. Relato do criador confirmado em parte por AethrKeys 31–33 e 157–176. A ação Colher matéria tem Y como padrão. O outro mapeamento foi relatado pelo jogador. Inspecionar as associações reais após registro dos mods. Não presumir o nome do mod nem uma tecla universalmente livre.

- Preservar Y para emotes. Mover Coleta para uma tecla livre e remapeável, preferindo uma próxima à mão esquerda após consultar conflitos. Não desabilitar emotes nem interceptar Y globalmente. Remover a ligação antiga de Coleta também em perfis já existentes que usam o padrão conflitante. Se houver escolha personalizada conflitante, oferecer resolução explícita. Não sobrescrever options.txt inteiro. Se não houver tecla livre, abrir escolha guiada.
- Consultar o mapeamento efetivo na HUD, Atlas, ajuda e tutoriais. Uma tecla curta troca a carga da frente. Segurar por 8 ticks e soltar colhe uma única vez. Manter o gesto separado da fusão por Encontro das Matérias e de X + 1–3. Cancelar entradas pendentes ao abrir menus, emotes, diálogos ou cinemáticas, trocar de poder ou perder foco. Ao voltar, aguardar soltura antes de aceitar uma nova pressão.
- Resultado esperado pelo jogador — Y abre emotes sem consumir carga. Coleta não abre emotes. O atalho escolhido continua após reiniciar. Sem ativação residual ao fechar a roda.

## 2 · Tudo livre e Atlas reversível

Skills — ohm-engenharia, ohm-combate e ohm-otimizacao. Seguir [o pedido integral](Prompt-Tudo-Livre.txt). Disponibilizar no treino do criador com opção para voltar aos custos normais. Não alterar economia, saves ou dificuldade da campanha.

- Centralizar a isenção antes de conferir saldo e antes de debitar. Lab e Manifest já têm controles parciais. Cobrir também custo direto de vida de NharNova e Orun, reserva de F, C, G, poções, maestrias, Ímpeto, duração sacrificada no Avesso e recargas. Não curar dano inimigo para compensar custo. Sem remover colisão, reativação, gesto ou aviso de perigo. Cada poder deve estar acessível pelo Atlas, respeitando o limite de seis técnicas e uma suprema equipadas por vez.
- Separar isenção de custo e demonstração guiada. Para pares, matérias iguais, vestígios e cartas, preparar insumos virtuais e condição inicial. Para defesa usar agressor roteirizado. Oferecer prévia direta do resultado quando o jogador quiser apenas visualizar a habilidade. Não iniciar simulação automática. Isolar por jogador e tentativa. Não conceder XP, saque, objetivos ou progresso.
- Vitrine.Before, Arsenal.hold e Manifest.Kept guardam apenas parte do estado. Antes da primeira demonstração, preservar pilhas completas, componentes, posições, slot ativo, principal e reserva, árvore, páginas, alvo, efeitos temporários relevantes, matérias, vestígio, Ímpeto, vida, recursos, recargas e relatório. Preferir cópia descartável. Nunca substituir item do jogador com barra cheia. Trocar de ficha preserva o mesmo ponto de retorno. Restaurar também em falha de entrada e interrupção. Na desconexão recuperar o estado legítimo da campanha no próximo acesso. Não gravar a configuração livre.
- AtlasScreen.sift deve mostrar poderes aplicáveis à arma filtrada mesmo quando a ficha é genérica. Separar privilégio de criador de contexto do Atlas. Ocultar o Avesso não descoberto no Guia da campanha, inclusive no mundo individual. Uma ativação de Encontro conta uma vez. Em OrunNova e Manifest, separar resultado elemental de lançamento no relatório.

## 3 · Corrigir identidades e regras

Skills — ohm-combate, ohm-engenharia e ohm-campanha. Referência de design em [029](../029/Quarta-Via.md), uma seção por vez.

- **Aethr.** AethrNova.contact recebe ataques já resolvidos, inclusive via LivingDamageEvent.Post. Interceptar ações elegíveis antes do dano. Horizonte Suspenso guarda até três, Segundo Guardado segura uma. Aplicar custo uma vez, entregar dano e postura somente na liberação. Limitar distância restante, cobertura, vida útil e entidade válida. Cancelar sem duplicar em troca, morte ou saída. Não repetir cura, saque ou outra suprema.
- **Orun.** OrunNova.gather não pode recolher fontes produzidas por técnicas. Distinguir reação ambiental de colheita. Permitir duas cargas iguais para dois usos simples, sem consumir ambas numa fusão inexistente. Em Matter.aimed substituir qualquer lã por fonte de vento identificada. Exigir céu aberto ou corrente apropriada para coleta pelo alto. Garantir água, calor, vento e terra em todo cenário futuro.
- **Avesso.** Terceiro Nome exige o mesmo inimigo e golpe, encerrar sequência na mudança de alvo. Página de Outro Fim sela uma técnica real com pagamento prévio e uma liberação. Inventário de Ausências suspende arma secundária, F e recuperação de vigor de C, guarda um impulso. Segunda Testemunha respeita aceite do aliado ou vestígio solo. Duelo Inconcluso dá oportunidade de perseguição sem puxão ou dano automático. A suprema substitui somente o preço elegível da regra, sem dobrar livremente o efeito. Atualizar descrições e desenhos.
- **Grupo.** Antes de expor à campanha, usar grupo e encontro explícitos em Manifest.group e Pact. Isolar salas e ecos, impedir pagamento duplicado pelo mesmo evento. Preservar alternativas solo, consentimento e mecânicas dos chefes.
- **Arsenal.** Manter só as escalas Grandes e Colossais conforme 029. Unificar as duas entradas da Lança da Patrulha num item com escolha de ponta. Oferecer conversão de martelo e foice de treino antigos em equivalentes grandes comuns, sem remover exemplares, promover raridade ou perder componentes. Devolver Contragolpe como opção de maestria de espada acessível no Atlas. Não reordenar índices legados.
- **Campanha.** Preparar IDs, elegibilidade e persistência para Q06–Q10, provas de Elar e três missões opcionais do Avesso. Não simular marcos completos nem liberar segredos antecipadamente. Registrar dependências de mapas e roteiro.

## 4 · Impacto, animações e balanceamento

Skills — ohm-arte, ohm-animacao-3d, ohm-mods e ohm-otimizacao. Uma referência relevante do Artbook III por bloco.

| Família | VFX e gesto | SFX e contato |
|---|---|---|
| Aethr | Refração marfim e trajetória interrompida no ponto exato. Poeira converge na devolução do peso. | Cortar o ruído de viagem durante a suspensão. Estalo na soltura e grave só no contato. |
| Orun | Matéria sai da fonte válida. Gelo leitoso fratura na direção do impacto. Vapor rente ao chão e escória com crosta. | Separar coleta, fusão e choque. Variar pressão, crepitação e ruptura por matéria. |
| Nhar | Criar modelos editáveis de braços e costelas no Blockbench, ligados à pose do Epic Fight com ombro, cotovelo, mão e coluna. Preservar a silhueta racial, armadura, rolagem e câmera. | Tensão de tendão, encaixe de osso e resposta distinta no aparo. Evitar som de acerto numa garra perdida. |
| Avesso | Tinta com símbolo de condição, preço e janela. Regra quebrada se desfaz no lugar correto. | Separar assinatura, cumprimento e expiração. Nenhum impacto falso ao perder a aposta. |

Preservar sons-base de cajado, grimório e Foco da Lanterna. Não encobrir sinais azuis e vermelhos. Reduzir efeitos distantes antes dos avisos. Diferenciar erro, imunidade, bloqueio, aparo, quebra de postura e dano aceito. Evitar chamadas de som por tick e multiplicação por multidão. Supremas com silhueta e cadência próprias.

Revisar por leitura custo, dano, postura, recuperação e recarga por janela de risco. Evitar que a colossal domine simultaneamente alcance, velocidade e interrupção. Preservar janela de esquiva depois do contato e punição do erro. Não calibrar a campanha com números do modo gratuito. Informar valores alterados e o que depende de avaliação humana.

## Entrega

Seguir as restrições do prompt. Commits independentes. Informar onde encontrar Tudo livre, a tecla de coleta efetiva ou como consultá-la, itens migrados, JAR, skills usadas e pendências. Não confundir compilação com validação em jogo.
