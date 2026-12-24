# Estado: 0.10.7 · Quarta Via, Atlas e Arsenal (24/12/2026)

Código `f122b1a`. Compilou na única tentativa e está instalada no PC do criador. SHA-256 `3bd5b2f4d8131f95a7790dabec086802e467bdd84278ffe11df68dd41cd40e69`. O JAR ainda não está no GitHub.

Cumpre a orientação 029 na Arena. Só revisado por leitura; nada foi visto nem ouvido em jogo.

- **Atlas** (`client/yard/AtlasScreen`, `combat/Codex`): técnicas, apoios, maestrias, passivas, poderes, misturas, supremas e reações de grupo. Busca, filtros, favoritos, ficha por arma. "Experimentar" (`yard/Vitrine`) monta sala, arma e alvo, e devolve depois o que a pessoa usava.
- **Seis técnicas e três configurações** (`combat/Elar`, `Manifest`): duas páginas de três técnicas e a suprema na 4. Trocar a configuração não zera recargas.
- **Arsenal:** as armas repetidas saíram de circulação. Ficam as Grandes e as Colossais, também na campanha. Itens salvos continuam existindo e são migrados.
- **Orun** (`Matter`, `OrunNova`): o jogador colhe até duas matérias do mundo. Quatro saem sozinhas e seis nascem de pares: jato, gelo, lama, escória, térmica e abrasão. Suprema em cinco estados.
- **Aethr** (`AethrNova`): golpe guardado no tempo, duas faces no espaço, queda com direção escolhida e a suprema que devolve três golpes na ordem.
- **Nhar** (`NharNova`): braços de osso, costelas que trocam de lado, gesto do último morto e cascas que repetem o golpe.
- **Avesso** (`Avesso`): seis regras, uma por vez, cada uma com preço; três empréstimos que consomem o tempo da regra; uma suprema que dobra a próxima.
- **Desenho, gesto e som:** `client/render/NovaShapes` (cada matéria tem corpo próprio), 30 animações em `tools/anim/poderes.py` e 60 sons (`tools/gen_sounds2.py novas`). A água é verde-mar e o gelo é leitoso, para o azul continuar só do inimigo.
- **Arena:** Corredor do Moinho, com água, fogo, terra e vento à vista do centro. É a sala de Orun e do Avesso.

**Precisa dos olhos e ouvidos do criador:** tamanho e brilho dos efeitos perto dos sinais azul e vermelho; volume dos sons; braços e costelas em primeira pessoa; leitura das matérias na HUD; a sala do moinho com o Javali.

**Provisório:** dano, postura, custo, recarga e duração são propostas do Claude.

**Não existe ainda:** as três missões que abrem o Avesso, o caminho das técnicas novas na campanha e as provas de Elar. O Contragolpe, que era só da espada de treino, está fora de circulação.

**Skills:** ohm-engenharia, ohm-combate, ohm-animacao-3d, ohm-arte, ohm-otimizacao e ohm-campanha (esta só para conferência; nenhuma missão mudou). ohm-mods não foi aberta: nenhuma integração mudou.
