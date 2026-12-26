# 035 · Complemento da HUD de inimigos · 0.10.16

**Só minibosses e chefes reais ocupam o topo da tela.** Os demais inimigos têm vida compacta acima da cabeça. Aplicar no HUD comum da Arena e da campanha, sem mudar as regras de combate da campanha. Aplique no mesmo ciclo de compilação da 035.

![Proposta de hierarquia das barras](hud-inimigos.svg)

## Qual barra desenhar

| Papel neste encontro | Local | Proposta de identificação |
|---|---|---|
| Comum · Garça, Rastejante de Sílex | Sobre a cabeça | Círculo marfim |
| Elite · Javali do Sulco | Sobre a cabeça | Losango dourado |
| Elite pesada · Dorso de Cobre | Sobre a cabeça | Dois losangos lilás |
| Miniboss · Devorador de Ecos em caverna | Topo central, largura menor que a de chefe | Moldura discreta e nome do encontro |
| Chefe real · Devorador do prólogo, Quebra-Rodas, Último Badalo | Topo central | Moldura de chefe, nome, fases e informações específicas |

A classificação vem da função no encontro da 035. Evitar inferir pelo tamanho, resistência, classe Colosso, interface Poised ou vida máxima. Sincronizar o papel para o cliente. Miniboss pode ser lançável e ter barra grande. Dorso é elite pesada e usa a barra compacta. Exibir no máximo uma barra superior por jogador. Priorizar chefe ativo do encontro, depois miniboss travado ou em combate com o jogador. Evitar alternância por proximidade ou mira. Nunca duplicar a barra grande sobre a cabeça. Ao encerrar a luta, sair da área ou mudar de mundo, limpar a referência.

## Leitura em combate

- Nome curto localizado e filete de vida rubi com contorno escuro. Cor de classe no símbolo e no texto. Em foco, mostrar o rótulo da categoria, como na referência, e uma linha fina de postura se aplicável. Exposto e postura quebrada ficam legíveis. Sem porcentagens ou molduras grandes.
- Mostrar em hostis visíveis próximos ao mirar, travar, causar ou receber dano e durante a luta. Esmaecer após o combate. Acompanhar altura real e posição interpolada da entidade, inclusive no Shunpo e na queda. Ocultar atrás de paredes e fora da tela. Evitar atravessar o modelo, sobrepor a mira ou duplicar etiqueta do Minecraft ou Epic Fight.
- Em grupos, priorizar alvo travado e agressores, reduzir os demais ao símbolo e vida se faltar espaço. Manter indicadores pequenos dos lacaios enquanto o chefe ocupa o topo. Não transformar aliados, jogadores, montarias ou NPCs de missão em inimigos. Cada jogador usa seu próprio foco.
- Respeitar cinemáticas, diálogos, telas de lição, inventário, HUD oculta, escala de interface e câmera de conforto. Manter livres as áreas de Impulso, vigor, poções e minimapa.

## Onde mexer

Na base [OhmHud.java](https://github.com/govinhos/ohm-novo-cronicas/blob/ffa72f97bbd160a830e30ae068191135e08aaaba/src/main/java/com/ohm/client/hud/OhmHud.java#L740), boss atende somente ao Devorador e enemy centraliza qualquer Poised. Separar o desenho do encontro e das placas locais. Evitar o retorno antecipado que esconde todos os lacaios. Preservar cura bloqueada e órgão exposto do Devorador. Reutilizar candidatos visíveis por quadro e limitar consultas de oclusão. Não ler o SVG como código para economizar tokens.

Usar ohm-arte, ohm-engenharia e ohm-otimizacao. Permanecem as restrições da [035](README.md), inclusive sem testes automáticos ou execução do jogo.
