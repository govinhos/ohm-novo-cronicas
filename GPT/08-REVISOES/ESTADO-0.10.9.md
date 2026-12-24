# Estado: 0.10.9 · Movimento, habilidades e Photon 2 (24/12/2026)

Cumpre a orientação 031 e o complemento do Photon. Revisado só por leitura; nada foi visto nem ouvido em jogo. Código `98eac95`: compilou na única tentativa, sem erros. SHA-256 `714771d9a7560a347b4358b002a393c561b264098357ef4834ad8c179fa2a410`. Instalada no PC do criador com Photon 2.2.14 e LDLib2 2.2.52 (0.10.8 guardada em `versoes`). O JAR não está no GitHub.

- **Biblioteca de efeitos:** `client/vfx`. `Vfx` é a única porta; `Mats` guarda a matéria, `Geo` as formas em blocos, `Stage` a cena com limite e fim, `Blades` a fita presa à lâmina que o Epic Fight move. Cenas em `WeaponScenes` e `PowerScenes`. Quinze pincéis próprios em `textures/fx` (`tools/gen_fx.py`). Sem Photon, ou se ele falhar, as malhas antigas do OHM voltam sozinhas.
- **Foice Colossal:** clipes próprios, cortes de cobre em três folhas, aro de três lâminas no raio exato, pivô no primeiro ataque depois da esquiva.
- **Marreta Colossal:** clipes próprios, preparo com a madeira rangendo, ar comprimido, coroa de pedaços do bloco pisado (o terreno fica inteiro) e anel que volta avisando o eco. Pose de quem bateu segura um tick no contato forte.
- **Aethr, Orun e Nhar:** cada matéria com pincel, luz e estilhaço próprios. Os braços de Nhar deixam energia que segue o membro desenhado.
- **Peso Suspenso, Trilha de Gelo, Braços da Ossatura:** respondem à foice e à marreta. Errar com a massa em cima puxa o próprio corpo ao chão, sem ferir ninguém. A foice traz quem escorregava; a marreta soma 8 de postura a quem estiver no resto da pista, sem dano novo; com a marreta, errar os braços custa 7 ticks de lentidão em vez de 14.
- **Perfis:** reduzido, padrão e cinematográfico, no botão Efeitos da Arena ou em `config/ohm-graficos.txt` (`efeitos=`). Área, dano e tempo são iguais nos três.
- **Atlas:** prévia animada local (`client/render/Rehearsal` e `Marionette`), com comparação de melhorias, Repetir, Câmera lenta, Som e Detalhes. Não cria criatura, não gasta recurso e não toca o servidor.
- **HUD:** sem números de custo e segundos; recarga por preenchimento, um aviso só de segundo toque, matérias de Orun pequenas sobre o Encontro.
- **Armas menores:** martelo e foice de treino menores viram as grandes de treino sozinhos, no inventário e ao abrir contêiner. A conversão manual saiu da oficina.

**Dependências:** Photon 2.2.14 (GPL-3.0) e LDLib2 2.2.52 (LGPL-3.0), opcionais e só no cliente. Exigem NeoForge 21.1.217 ou mais novo; o perfil usa 21.1.265. Só a API é usada e os JARs não estão no repositório. Antes de distribuir o OHM ligado ao Photon, decidir a licença do OHM.

**Pendências:** recuperação mais cedo quando a foice sai da esquiva; braço de osso segurando a haste na troca de mãos (precisa de pose própria); armadura na prévia do Atlas (hoje pele, traços e arma); a árvore das Trilhas mostra a prévia pela ficha do Atlas.

**Precisa dos olhos e ouvidos do criador:** convivência do Photon com Epic Fight, SubtleEffects e os outros mods; brilho e quantidade de cada perfil; encaixe das fitas na lâmina; mão e arma na prévia do Atlas; peso do som no contato.

**Skills:** ohm-engenharia, ohm-combate, ohm-animacao-3d, ohm-arte, ohm-mods e ohm-otimizacao.
