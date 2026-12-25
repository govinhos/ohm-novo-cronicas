# Estado: 0.10.10 · O Photon que não aparecia (24/12/2026)

Cumpre a orientação 032. Revisado só por leitura; nada foi visto nem ouvido em jogo. Código `3257f30`: compilou na única tentativa. SHA-256 `298c4f6922ba9d516cb8cb007566bc9432c536556e54e19555f21c8344a3e258`. Instalada no PC do criador; a 0.10.9 está em `versoes`.

**Causa.** O Subtle Effects 1.15.1, que está nos mods do criador, só desenha uma partícula se a caixa e a posição comuns dela estiverem à vista e perto da câmera. O Photon deixa essas duas na origem do mundo e guarda o lugar verdadeiro em outro campo. Longe da origem, todo emissor era pulado sem erro. Nos golpes, a fita antiga saía e nada entrava; nos poderes, só a malha antiga era vista. Demonstrado pela leitura dos dois JARs pelo mixin aplicado no `debug.log` e pela configuração do criador (`enableParticleCulling = true`, `particleRenderDistance = 5`).

- **Correção do caminho:** `client/vfx/Culling` marca as nossas cenas como fora do corte e abre a caixa delas. Uma falha desliga só o efeito que falhou. Cena que entra no mundo e não é desenhada é percebida (`Sheet.onDrawn`): três seguidas e a campanha volta às malhas por um minuto. A malha antiga sai só quando a cena a substitui.
- **Arena, botão Efeitos:** perfil do jogo inteiro; comparação entre Normal, Antigos, Só Photon e Photon cinema, que termina ao sair; arco isolado; diagnóstico com golpe, modo e última etapa alcançada.
- **Foice Colossal:** corte com duas cascas, sombra roída e fio claro. O primeiro golpe solta a meia-lua, o segundo cruza duas pinceladas em alturas diferentes, o terceiro deita uma onda no chão. G: dois arcos sobem pelos lados, cruzam atrás do alvo e a volta deitada fecha a borda no raio exato. Contato em fenda.
- **Marreta Colossal:** ar comprimido em cascas grossas, sulco no arranque, pedaços do chão que sobem no preparo de G e da queda, coroa baixa e rasgada, coluna no eco. Contato em sino pelas costas do alvo.
- **Poderes:** Peso Suspenso desce em coluna; Trilha de Gelo racha por trechos; braços de Nhar com sombra, dedos e garra maiores. As três Manifestações deixam camadas próprias no corte das colossais.
- **Pincéis novos:** `lua_corpo`, `lua_sombra`, `pressao`, `coroa` (`tools/gen_fx.py`).

Gestos, sons, dano, área e tempo são os da 0.10.9.

**Hipóteses em aberto:** se o corte era a única barreira (o diagnóstico responde); brilho e tamanho reais; compilação dos shaders do Photon na placa do criador; custo das cascas em lutas cheias.

**Pendências herdadas:** recuperação mais cedo da foice após a esquiva; braço de osso segurando a haste; armadura na prévia do Atlas; prévia na árvore das Trilhas; licença do OHM antes de distribuí-lo com o Photon.

**Skills:** ohm-engenharia, ohm-combate, ohm-animacao-3d, ohm-arte, ohm-mods e ohm-otimizacao.
