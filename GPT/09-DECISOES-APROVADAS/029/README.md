# 029 · OHM 0.10.7 · Quarta Via, Atlas e Arsenal

[Prompt para Claude](Prompt-0.10.7.txt) · [Poderes, missões e direção artística](Quarta-Via.md) · [45 fichas no celular](Atlas-45.md) · [HTML offline com busca e comparação de armas](Atlas-45.html)

**Ordem obrigatória.** Terminar a 0.10.6 e seu [complemento 028](../028/Complemento-0.10.6.md) antes de começar a 0.10.7. O código vai no ramo de desenvolvimento, a main contém as orientações. Preservar o trabalho mais recente. Os atlas são referências para o criador. Claude deve usar as tabelas e traduções do jogo como fonte.

## Parecer sobre 0900431

[Estado declarado](https://github.com/govinhos/ohm-novo-cronicas/blob/0900431/GPT/08-REVISOES/ESTADO-0.10.6.md) · [Código](https://github.com/govinhos/ohm-novo-cronicas/tree/0900431/src/main/java/com/ohm)

Revisão estática. Há 45 nós na Arena, 36 animações novas, 49 OGG novos, seis duplas, trio e parceiro de treino. Q06–Q10 e provas ainda sem integração. Não há novo JAR na diferença de 1314a5f a 0900431. A1 da 028 avançou, AethrKeys já envia direção em três bits de deslocamento, lê quatro posições e registra a quarta tecla. Não refazer. Skills declaradas de engenharia, combate e animação 3D. Qualidade audiovisual e estabilidade em partida aguardam avaliação humana.

Pendências da 028 que ainda merecem atenção no HEAD, em ordem de risco.

- Manifest.choose/forget ainda descarta saldo ao selecionar Nenhuma. Lab.altered ainda observa só os modificadores atuais. Conferir congelamento das trocas e gasto real.
- Orun.clean ainda remove marcas próximas de terceiros. Manifest.group usa proximidade e presença na Arena, sem identificar grupo e encontro. Pact ainda pode reutilizar uma contribuição na dupla e no trio.
- Nhar.kind ainda identifica espécie em vez do golpe. STEP continua compartilhado. Yard.tryPower usa alvo passivo também para defesa. YardScreen.invoke não envia a escolha local inicial.
- Forms usa raio circular em CROSS, toca o som do gesto antes da confirmação e incrementa hits antes de wound. Separar passagem e acerto. Não inferir a qualidade final da simples presença de arquivos.
- Confirmar os demais itens da 028 por leitura dirigida e registrar apenas diferenças. Não marcar como corrigido o que ainda depende da integração.

## 1 · Atlas de todas as habilidades

Skills de Claude — ohm-engenharia, ohm-arte, ohm-combate.

Hoje YardScreen 161–165 condiciona Trilhas e teclas ao poder e à sessão. TrailScreen 42 envia manifestacao ao mudar de aba. Separar consulta, equipar e experimentar.

- Entrada permanente **Todas as habilidades** no menu da Arena antes de iniciar, inclusive com Nenhuma. Também no guia fora de combate. Abrir em Todas, com total filtrado e contagem por categoria. Na Arena do criador, revelar inclusive habilidades secretas. Na campanha mostrar silhueta e pista até a descoberta.
- Uma fonte de dados para técnicas, passivas, maestrias, poderes, supremas, golpes G, apoios F, reações de dupla/trio e fusões. Evitar duplicar a mesma técnica em cada arma. Os 45 nós atuais são uma parte do catálogo. Adicionar automaticamente novos IDs.
- Filtros por nome, arma, Manifestação, função, desbloqueio e favoritas. Mostrar nome sob o ícone inclusive nas laterais. Seleção por teclado, rolagem interna, textos sem corte, voltar conserva busca e posição. Distinguir em uso, disponível e bloqueada com símbolo e texto.
- Ficha com gesto, custo real, recarga, duração, reativação, falha, pré-requisito, reação, arma e alcance desenhado. **Ver** nunca muda o personagem. **Equipar** pede tecla e mostra substituição. **Experimentar** reproduz a ação real na Arena com alvo e ambiente adequados. Próxima/anterior sem remontar a sala inteira. Para defesa, inimigo ofensivo controlado. Para combos, eco. Para Orun, fontes. Preservar a configuração anterior ao sair e isolar o progresso. Não gerar vídeos automáticos.

## 2 · Arsenal definitivo

Skills — ohm-engenharia, ohm-mods, ohm-combate e ohm-animacao-3d.

Decisão do criador. Quando houver duas escalas da mesma arma, retirar a menor de todos os usos jogáveis e manter a Grande ou Colossal, inclusive na campanha. Manter um perfil visível por arma. Aplicar também a pares futuros. Não confundir uma família inteira com duas versões do mesmo desenho.

| Retirar | Manter |
|---|---|
| decima_batida | decima_batida_colossal |
| costela_acude | costela_acude_colossal |
| lua_cobre | lua_cobre_colossal |
| espada_treino | montante_treino · Espada grande de treino |

A última troca segue o critério de tamanho no par de treino, mas muda a família ESPADA para MONTANTE. Onde a lição depende especificamente de ESPADA, emprestar Espada de Viagem para preservar a sequência. Espada de Viagem e Fio da Vigília são armas com identidade própria. Martelo de prática e Foice de treino são substitutos das respectivas armas menores. Retirá-los do seletor e das entregas, redirecionando os exercícios para empréstimos temporários da Décima Batida colossal e Lua de Cobre colossal sem entregar raridade ou saque permanente. Não cortar personagens ou caminhos por falta de arma inicial.

**Migração.** Arms.java 215–233 reserva colossais para demonstração e usa ALL com índices estáveis. Não remover registros antigos nem reordenar a lista serializada. Manter IDs legados exclusivamente para leitura e conversão versionada, lista jogável filtrada e referências canônicas na oficina, drops, vendedores, suporte, missões, Pátio, kits A/B, inventário, baús e guias. Converter uma vez por exemplar, inclusive no papel secundário. Preservar nome, melhorias, encantamentos, desgaste proporcional e maestria adquirida. Não apagar exemplares já pertencentes ao jogador, nem gerar cópias extras. Resolver migração de treino sem promover itens comuns para raros permanentes de graça. Conferir guarda, custo, câmera, bainha, alcance e colisão das maiores. Revisar Arms.guide, Powers.Power.show, Loadout e tabelas dependentes do número 24.

## 3 · Novas regras de combate

Leia uma seção de [Quarta-Via](Quarta-Via.md) de cada vez. Skills — ohm-combate, ohm-engenharia, ohm-campanha, ohm-mods.

1. Preparar IDs e protocolo versionado antes de ampliar. Página alternativa remapeável, seis técnicas, uma suprema compartilhada, três configurações por caminho, F/G/C preservados. O formato atual em Manifest.equip usa só dois bits para o poder. Não permitir que o Avesso vire Nenhuma. Servidor valida posse e recargas entre páginas.
2. Primeiro recorte na Arena com Javali, água, braseiro, solo, vento e cobertura. Fazer água com fogo ou ar, flecha suspensa, muda óssea e O Erro Assinado. Depois completar os quatro elementos e seis duplas, as variações de Aethr, Nhar, as cartas e supremas propostas. Manter as 45 habilidades existentes e prevenir combinações ilimitadas.
3. Avesso como quarta opção secreta. Preservar a escolha original de Elar. Preparar as três missões secundárias e seus marcos individuais pós-Q08. Onde faltar mapa ou evento da campanha, registrar a dependência e deixar demonstração exclusiva na Arena. Sem marcar missão fictícia como concluída.

## 4 · Qualidade em cada bloco

Skills — ohm-arte, ohm-animacao-3d, ohm-otimizacao. Uma prancha relevante do Artbook III por vez. Sincronizar antecipação, efeito ligado ao corpo ou arma, contato e dissipação. Gelo deve fraturar na ação, vapor seguir o solo, tempo interromper o rastro e retomá-lo, membros extras ter articulação real e as cartas mostrar condição e preço. Cada família deve soar distinta. Atenuar por distância, limitar sons sobrepostos e preservar os sons-base do cajado, grimório e Foco. Manter sinais inimigos legíveis. Não usar apenas recoloração de partículas.

Seguir o orçamento do prompt. Se precisar interromper, deixar cada bloco utilizável, informar pendências e o próximo ID. Não afirmar validação audiovisual sem partida humana.
