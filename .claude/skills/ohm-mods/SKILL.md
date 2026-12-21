---
name: ohm-mods
description: Integrar mods, recursos visuais e configurações opcionais de OHM.
---

Identifique o efeito pedido e a versão real de Minecraft e NeoForge no projeto. Consulte a entrada específica em GPT/03-DIRECAO-ARTISTICA/MODS-E-PODERES.md e a decisão aprovada correspondente. Verifique dependências, lado cliente ou servidor e licença do arquivo escolhido.

Escolha um responsável por efeito. Exemplo de Q00, a folha narrativa continua sincronizada pelo OHM mesmo quando o mod produz folhas ambientais. Evite partículas e áudio duplicados. Isole dependências opcionais para que sua ausência não impeça carregar a campanha. Preserve leitura dos golpes sem shaders.

Registre versão, instalação reproduzível, configuração e efeito esperado em docs/COMO-ABRIR.md. Distinga mod detectado, recurso configurado e resultado observado em partida. Não redistribua JARs sem licença apropriada.

Lição da 0.6.5.1 (Epic Fight). Sintoma: a espada da viagem atacava como soco. Causa: `data/ohm/capabilities/weapons/espada_viagem.json` usava campos de tipo de arma (`category`, `combos`) e não tinha `"type"`, então o item ficava sem capacidade e caía no punho. Regra: arquivo de item = `"type": "epicfight:<preset>"` + `attributes` (`common` ou `one_hand`/`two_hand`) e, se quiser, `collider`. Combos próprios exigem um tipo de arma separado; antes de criar, confira o formato no jar instalado.
