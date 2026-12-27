# Estado da 0.10.25-claude

Orientação [044](../09-DECISOES-APROVADAS/044/README.md). Ramo `claude/project-thread-nyyztc`, código `87b95e3`. Vale só na Arena, com J.

- **Compilada:** sim, na 1ª. SHA-256 `6d5bd4bef979ea8c11791d38f225ac4c9fad49ae25afd4be2e935a6a9b5f502c`.
- **Instalada:** o JAR fica guardado em `versoes`; em `mods` entra a 0.10.26, que a contém.
- **Observada em jogo:** não. Tudo foi revisado só por leitura.

## Novo
- **Choque do aparo azul** (`combat/Clash`): depois que `Strikes` aceita o aparo, os dois corpos cedem ao mesmo tempo. O jogador escorrega por cinco ticks sem perder o controle; a criatura recua no servidor, respeitando parede e beirada. O recuo nunca abre mais do que o alcance da resposta da arma.

| Recuo em blocos | Jogador | Criatura |
|---|---|---|
| Rastejante | 0,15 | 1,50 |
| Garça | 0,25 | 1,20 |
| Javali | 0,50 | 1,00 |
| Dorso | 0,65 | 0,70 |
| Minichefe | 0,90 | 0,40, se ceder |
| Chefe | 1,20 | 0 |

  Num aparo seguido, em até 34 ticks, o recuo cai para 55%.
- **Uma resposta por aparo**, à escolha: toque (resposta rápida), segurar (pesada já em carga), F (apoio), C (troca com entrada da outra arma) ou esquiva. Arco responde com tiro curto; cajado e lanterna com onda; grimório devolve ao alvo.
- **Gestos do Blender**: 14 famílias com desvio à direita e à esquerda e três respostas (31 clipes); respostas da Marreta (subida) e dos Punhos (três golpes alternados) refeitas.
- **Duelo de aparos** na Arena: um Sílex segue um roteiro de dois azuis, pausa, dois rápidos e um pesado; depois azul e vermelho. O pesado aparado quebra a postura. Errar recomeça a série.
- **Nove sons**: aço, haste, arma pesada, punho, arcano, papel, arco, grave e bota.
- **Desenho do choque** no ponto de contato, por matéria (`Clashes`, `ClashScenes`).

## Mudou
O aparo azul com J deixa de tocar o som e as partículas antigos. Trocar de arma logo após o aparo é aceito.

## Ficou igual
Janela, custo e regra do aparo (`Strikes`), campanha, dano das armas, habilidades, sinais azul, vermelho e âmbar, tutorial, combate aéreo.

## Skills usadas
ohm-combate, ohm-golpes, ohm-animacao-3d, ohm-otimizacao, ohm-engenharia.

## Pendências
- Espada de Viagem, Farol, Fio de Vigília e Dentes têm o desvio novo, mas os golpes comuns seguem sem Blender.
- Dois jogadores aparando o mesmo inimigo: só lido.

## Observar na partida
- O recuo é sentido sem tirar a câmera do lugar? A resposta rápida alcança depois dele?
- Segurar logo após o aparo entra na pesada sem golpe intermediário?
- No duelo, os dois rápidos dão tempo para dois toques? O pesado sempre quebra a postura?
- Arco, cajado e grimório respondem como arma, não como corpo a corpo?
