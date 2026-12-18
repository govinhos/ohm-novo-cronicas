# OHM — As Crônicas de Aevyr · versão 0.1.0-claude

Fatia jogável da Campanha: **menu → Novo jogo → abertura na carroça → criação do viajante → viagem e
o ataque → despertar e tutorial → Rastejante de Sílex → entrada do Devorador de Ecos**.

## O que você precisa
- Minecraft Java **1.21.1** com **NeoForge 21.1.265** (a mesma versão do perfil `OHM-Camera-Teste`).
- Só um mod: `ohm-0.1.0-claude.jar`. Nada de Epic Fight, Curios, KubeJS etc. nesta versão.
- **Não deixe o `ohm-estrada-*.jar` na mesma pasta `mods`**: os dois usam o id `ohm` e o jogo não abre.

## Abrir pelo TLauncher (sem mexer nos perfis antigos)
1. Crie a pasta nova `C:\Users\w-jr2\OneDrive\Documentos\ChatGPT\mod ohm\playground\OHM-Claude-Campanha`.
2. Para não baixar o NeoForge de novo, **copie** (não mova) de `playground\OHM-Camera-Teste` para a pasta nova
   as subpastas `versions`, `libraries` e `assets`. Não copie `TlauncherProfiles.json`, `saves` nem `mods`.
3. Crie `OHM-Claude-Campanha\mods` e coloque só o `ohm-0.1.0-claude.jar` dentro (ele está na pasta `jar` desta entrega).
4. No TLauncher: engrenagem (Configurações) → **Pasta do jogo / Diretório** → escolha `OHM-Claude-Campanha`.
   (Para voltar ao teste antigo depois, é só apontar de novo para `OHM-Camera-Teste`.)
5. Na lista de versões escolha **NeoForge 21.1.265 (1.21.1)** e clique em Entrar.
   Se ela não aparecer, instale "NeoForge 1.21.1" pela própria lista do TLauncher.
6. Memória: 4 GB (`-Xmx4G`) bastam; em 8 GB de RAM não passe de 5 GB.

## O que experimentar
- **Campanha → Novo jogo**: o mundo é criado e a abertura começa sozinha (preto com lanterna enquanto carrega).
  Segure **Espaço** por 1 s para pular a abertura ou a viagem.
- **Criação**: 6 etapas (identidade, povo, rosto, corpo, origem, confirmação), setas ou roda do mouse,
  Aleatório / Desfazer / Voltar. O retrato à direita muda de enquadramento por etapa (rosto, perfil, corpo).
- **Viagem**: Hale e Tessa conversam, as estrelas se apagam (Noite sem Estrelas), a Agulha acende,
  a onda vira a carroça.
- **Despertar**: WASD, fale com Tessa (botão direito), pegue a espada no baú, **E** abre a ficha
  (equipamento e inventário à direita; Povo / Atributos / Técnicas à esquerda).
- **Passagem de pedra**: o Rastejante de Sílex sente vibração. Agachado (Shift) você quase passa
  despercebido. Em combate ele telegrafa três ataques (mordida, investida, fratura); acerte pelos lados,
  quebre a postura e aproveite a abertura. Três acertos carregam a inscrição: **G** = Corte de Ressonância.
  Investida contra a parede o deixa atordoado.
- **Clareira**: o Devorador de Ecos emerge da fenda (cena; ele não luta ainda). Fim da fatia.
- **Salvar e sair** pelo Esc; no menu aparece **Continuar**, que volta ao ponto salvo.

## Limites conhecidos desta versão
- Testado de ponta a ponta só no contêiner (renderização por software, 7–30 fps). Ainda falta medir
  na GTX 1650 Ti: anote o fps (F3) na abertura e na clareira.
- O carregamento da abertura pode levar alguns segundos com a tela preta da lanterna.
- "Jogar com amigos", "Opções" e os demais itens são os do menu preservado; a campanha é para um jogador.
