# Primeira entrega · A Arena começa com uma escolha

## O que esconde Aethr na 0.10.4

Em client/yard/YardScreen.java, linhas 381–385, o botão depende de creator() e ClientGuild.inYard(). O texto desligado diz “Manifestação: nenhuma”. A tela de lição guiada ainda retorna antes de montar as abas. Aethr.choose exige sessão ativa e Arena.creator no servidor. Não basta mudar o texto do botão ou ativá-lo antes da sessão.

## Tela inicial proposta

```text
ARENA DE TESTES                             [Como jogar]
Treino livre                 [Trocar para simulação]

PODER        [Nenhum]   [Aethr]   [Orun]   [Nhar]
             1 Desvio de Eixo       2 Peso Suspenso
             3 Ponto de Retorno      [Ver demonstração]

PERSONAGEM   [Aparência]   [Habilidades  ∞]
EQUIPAMENTO  [Arsenal]     [Maestrias    ∞]
ENCONTRO     [Alvo móvel]  [Mudar inimigo e terreno]

[Experimentar Aethr]          [Iniciar encontro]   [Sair]
```

Exemplo com Aethr selecionado. Usar as teclas reais. O botão de demonstração abre uma ficha de gesto, custo, duração, segunda ativação e um exemplo de falha. Não exigir vídeo nem cliente extra. Usar ícone próprio e nome para cada opção, contorno de seleção, uma frase por vez e navegação por teclado. Em tela pequena, priorizar a seleção dos poderes e o botão de início. Usar rolagem apenas no miolo. Agrupar quantidade, fase, postura, imunidade e passividade em Ajustes do encontro. Aprender e Duelo seguem acessíveis em Exercícios.

### Caminho curto

- No menu Arena de Testes, exibir **Experimentar Aethr** imediatamente. Com um clique, entrar na sessão de criador, receber o Arco da Mata de treino e mostrar o alvo móvel. Somente depois da confirmação do servidor aplicar Aethr e os atalhos. Preservar o kit escolhido se já houver configuração explícita.
- Mostrar “Prepare com 1, dispare, mire de novo e pressione 1” e a alternativa de preparar a curva durante a tensão. Permitir trocar para martelo e adagas sem recriar o mundo. Orun e Nhar seguem o mesmo fluxo, com foice junto ao canal e manoplas contra alvo de treino, respectivamente.
- Durante a sessão, H reabre o painel na última seção usada. Um seletor de poder deve estar visível mesmo em lições guiadas, com saída segura para o treino livre. Não creditar a Q02 se abandonar a prova. Preservar o acesso normal à Guilda.
- Se não houver permissão, explicar o motivo e oferecer o acesso à Arena de Testes local. Não conceder privilégios de administrador, alterar decisões de Elar ou aceitar poderes de campanha por um pacote enviado pelo cliente.

## Pontos livres para arma e personagem

No treino do criador, substituir a experiência de um nó isolado por uma cópia temporária da árvore inteira. Exibir **Pontos livres ∞** tanto em Viajante quanto em Maestrias de cada família. Se a fonte não desenhar ∞, usar “Ilimitados”. Permitir selecionar e retirar nós sem nível, XP, moeda, item ou custo de redefinição. Um clique pode preencher os pré-requisitos. Explicar a troca entre ramos incompatíveis e realçar os nós que serão substituídos. Não ativar todas as alternativas ao mesmo tempo.

Manter combinações próprias por família, arma principal e reserva durante a sessão. Incluir **Limpar ramo**, **Limpar personagem**, **Copiar campanha** e **Comparar A/B**. Guardar A e B só em memória no Pátio. Trocar de configuração reinicia a tentativa com o mesmo alvo, distância, fase e terreno. O jogador vê o que mudou nos efeitos e nos custos.

O servidor aplica a árvore temporária pelos mesmos cálculos de combate usados pela campanha, sem dar pontos reais nem gravar o máximo de um inteiro. Isolar por jogador. Não acrescentar nós de Manifestação ao long de Node, que já usa 61 posições. Descartar a cópia em saída ou desconexão. Ao repetir dentro do treino manter o kit e os nós. Evitar que uma desconexão grave a configuração no personagem ou duplique armas. Fora do Pátio, ler somente o progresso legítimo.

## Três controles independentes

| Controle | Treino livre | Simulação |
|---|---|---|
| Distribuição de pontos | Ilimitada | Escolher build antes de iniciar e congelar durante a tentativa |
| Mana, vigor e reserva | Custos normais por padrão, alternância opcional por recurso | Custos normais |
| Recargas | Normais por padrão, opção de remover | Normais. Trocar de poder não limpa temporizadores |

O painel deve sinalizar modificadores ativos. Não comparar placares de recursos infinitos com tentativas normais. O personagem não ganha XP, materiais, núcleo ou progresso ao treinar.
