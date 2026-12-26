# 045 · OHM 0.10.26 · Chefes em duas fases

**Decisão aprovada pelo criador.** Concluir a [0.10.25](../044/README.md) primeiro. Trabalhar no ramo que contém a implementação do parry, recuos e respostas. Trazer da main apenas esta pasta e, para consulta, a [ficha de combate dos chefes](../../10-ARTES-CONCEITUAIS/DUELISTA-DO-VEU/Bellmoor-02/Chefes.md). A leitura que originou a ficha foi feita na 0.10.24. Conferir as diferenças na versão que estiver em mãos. Em caso de conflito, vale a 045.

## Prioridade de entrega

1. Regra de compromisso de ataque e postura, com os recursos defensivos da 044 preservados.
2. Último Badalo sem execução pelas travas, com a fase do sino solto.
3. Segunda fase distinta para Devorador de Ecos, Quebra-Rodas e Dorso de Cobre no papel de chefe. Implementar os quatro encontros na Arena. Aplicar as correções aos encontros já presentes na campanha, preservando progressão, saves, recompensas e o papel didático do prólogo. Respeitar o escopo experimental das opções de Arena da 044.
4. Ajustar as oportunidades de dano e o combate em grupo. Usar os movimentos de Iven como referência de leitura. O contrato de Mara, a construção definitiva da ponte e o quinto chefe jogável ficam para uma entrega posterior.

## O golpe anunciado chega ao contato

O servidor garante que um golpe anunciado termine. Na preparação, fixar identificador do encontro, ação, alvo, orientação no instante previsto, contatos e prazo. Proteger do primeiro sinal perceptível ao último contato já indicado. Manter os limites do terreno e a trajetória autoral. Golpes seguintes precisam de aviso próprio. Nada de blindar uma cadeia inteira de duração variável.

- Permitir dano e acúmulo de postura. Adiar uma única quebra de postura até resolver o contato, mesmo que erre. Mostrar uma fissura quando a quebra ficar pendente. Impedir cancelamento via dano, stun, Enlace, empurrão, puxão, lançamento, congelamento, interrupção por trás, recuo do aparo ou substituição da animação. Reter a reação visual localizada. Preservar a IA comum de Garça, Javali, Sílex e Dorso selvagem.
- Azul exige novo toque no instante correto. Aparar protege quem acertou, restitui os recursos previstos e mantém a oportunidade de contra-ataque até a abertura. Um impacto seguinte já sinalizado exige nova defesa. Conservar a interrupção que o Devorador concede sobre a continuação ainda sem aviso. Vermelho atravessa guarda. Esquiva precisa ou saída física da área evitam dano. Preservar o sinal âmbar. Sem mudar a mira depois da fixação.
- Resolver morte legítima ou rendição, transição única, quebra pendente e recuperação nessa ordem. Se a fase mudar junto com a quebra, pagar a abertura logo após a transformação. Cancelar contatos e perigos ao morrer, abandonar, reiniciar ou descarregar o encontro. Impedir dano póstumo, ataques invisíveis, mudança instantânea de alvo e recompensas duplicadas.
- Rever Fera.addPosture, interrupt, knockback, aparo em Strikes, arremesso em Javelin, tração de Badalo, especiais do Dorso e a máquina de estados própria do Devorador. Cobrir as rotas que contornam a lógica de Fera. Uma única autoridade sobre a decisão em cada encontro.

## Quatro mudanças de luta

Os tempos e valores são pontos de partida a 20 TPS. A [ficha detalhada](../../10-ARTES-CONCEITUAIS/DUELISTA-DO-VEU/Bellmoor-02/Chefes.md) especifica avisos, movimentos e aberturas. Cada virada deve ter pose, som, silhueta, novo padrão ofensivo e uma nova decisão defensiva. Sem retirar a câmera do jogador.

### O Último Badalo · O sino sem freio

Substituir integralmente o final antigo. A segunda ferragem jamais mata ou força 1 PV. Remover a execução de quatro vezes a vida máxima, o piso de vida antigo e o ajoelhamento indefinido. Rever também flags, contador, sincronização, HUD, tutorial e finalização por missão. Em vez de doze acertos genéricos, conceder uma escolha por quebra de 48 ticks. O jogador pode atacar o corpo ou acertar diretamente uma das ferragens iluminadas com arma, flecha ou magia direcionada. Aceitar uma trava por abertura no grupo. Dano periódico e área incidental não a soltam.

Ao atingir 55% dos PV ou soltar as duas travas, o que ocorrer primeiro, concluir a ação em curso e iniciar a fase II uma só vez. Duas travas antecipadas preservam os PV atuais. A esquerda elimina o segundo aro de Toque partido. A direita elimina a varredura de retorno do Pêndulo. Podem ser soltas também na fase II. O sino desprendido oscila sobre a nave, projeta a sombra da faixa vermelha e expõe a Boca de bronze no pulso azul. As duas travas abertas ainda deixam o golpe principal de cada padrão ativo. Garantir uma saída livre. A morte real na fase final resolve o saque e o Registro 47 uma única vez.

### Devorador de Ecos · A segunda boca

Integrar aos estágios existentes. Perto de 55%, fazer o solo repetir o último ponto atingido. O cascalho converge durante 24 ticks antes de a boca atacar aquele local fixo. Duas fendas de sílex formam um corredor para a garra azul. Abrir o ventre por 30 ticks na resposta correta. Ensinar uma ameaça por vez no prólogo. Reservar a combinação mais exigente para a revanche de Arena. Manter Núcleo e sequência narrativa.

### Quebra-Rodas · O eixo partido

Aos 50%, soltar a roda em uma rota marcada. Ela retorna pelo sulco enquanto o corpo usa o eixo para estocar. Atrair a roda à água ou alinhar o eixo com um aparo abre uma punição longa. A volta fica presa à rota desenhada. Garantir corredor livre de três blocos e nunca anunciar duas ameaças incompatíveis.

### Dorso de Cobre · A muda

Aos 50% da variante de chefe, desprender duas placas condutoras. Mostrar o V da carga com um ricochete, a linha de descarga entre placas e a cabeçada azul que expõe a testa. Desligar uma placa com água ou atraindo o chefe contra ela. Evitar colisões que encurralem. Preservar as regras de lançamento do exemplar comum.

## Dano, cooperação e direção audiovisual

- Evitar que uma explosão de dano pule a fase obrigatória. Ao cruzar o limiar por dano uma única vez, guardar o excedente até 10% dos PV máximos do encontro, aplicar no início da fase seguinte e sinalizar a virada. Transformação de até 20 ticks depois da ação pendente. Sem cura, limite permanente por golpe ou imunidade indefinida. Preservar o impacto de cargas pesadas.
- Investigar duplicação de dano em contatos, Enlace, habilidade e efeitos persistentes antes de ajustar PV. Referência de ritmo para avaliação manual futura com equipamento da etapa adequada • 2–3 boas aberturas por fase no prólogo e 3–5 no Badalo. Uma abertura comporta um pesado ou duas a três ações curtas. Punhos devem alcançar o alvo. Garantir alternativa para arco e magia.
- Um relógio de combate por encontro, uma resolução por vítima e contato. Fixar escala no início, sem curar por entrada ou saída. Ponto inicial de ajuste em grupo • +60% de vida e +35% de postura por aliado adicional, sem duplicar escala preexistente. Variar o foco entre avisos. Limpar roda, placas, ondas e estados pendentes no reset. Manter água e fogo acessíveis para Orun nas duas fases.
- Sincronizar no servidor dano, som e sinalização. Usar animações corporais, deslocamento de peso, preparação, contato e retorno. Produzir no Blender apenas os clipes realmente necessários. Combinar trilha de arma, som de material, impacto e resposta articulada. Com partículas mínimas, a geometria da ameaça e o sinal continuam legíveis. Sem congelamento global ou câmera forçada.

## Referência e entrega

[Prévia de Iven](../../10-ARTES-CONCEITUAIS/DUELISTA-DO-VEU/Bellmoor-02/README.md) · [Quadro de Aethr](../../10-ARTES-CONCEITUAIS/DUELISTA-DO-VEU/Bellmoor-02/Quinta.png). Usar a clareza do gesto, o aviso fixo e a separação entre movimento e contato. A cena Blender é um estudo visual. Não registrar o protótipo como conteúdo jogável ou embutir os arquivos de produção no JAR.

Usar as skills aplicáveis em .claude/skills, sobretudo ohm-combate, ohm-golpes quando presente, ohm-animacao-3d e ohm-otimizacao. Consultar ohm-engenharia e ohm-campanha nos pontos de integração. Economizar tokens por símbolo e diff. Evitar reler o acervo, despejar logs, reconstruir tudo e carregar binários no contexto.

**Sem testes automáticos.** Não iniciar Minecraft, cliente, servidor, bots, simulações, capturas ou benchmarks. Fazer revisão estática. Apenas para o JAR, uma compilação offline com testes desativados. Se houver falha, conservar a instalação anterior e registrar a causa. Preservar backups, saves e trabalho alheio.

Publicar no ramo de desenvolvimento os fontes, recursos, geradores utilizados e GPT/08-REVISOES/ESTADO-0.10.26.md. Registrar skills usadas, diferenças por chefe, parâmetros adotados, pendências, ramo, commit e SHA-256 do JAR se gerado. Separar implementação, compilação, instalação e observação manual.
