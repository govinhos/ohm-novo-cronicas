# 031 · Photon 2 no OHM 0.10.9

Decisão aprovada após a 0.10.8. Integrar o Photon ao combate. O jogador deve receber os efeitos prontos ao equipar a arma, sem abrir editor, importar projetos ou executar comandos. Preservar as demais entregas da [031](README.md).

## 1. Dependências e execução

Usar ohm-engenharia e ohm-mods. Conferir os metadados dos artefatos antes de fixar versões. Base observada na 0.10.8 com Minecraft 1.21.1, NeoForge 21.1.265, Java 21 e Epic Fight 21.17.3.1. Alvo inicial de [Photon 2.2.14 e LDLib2 2.2.52](https://github.com/Low-Drag-MC/Photon/blob/1.21/gradle.properties). Verificar KilaGraph incluído no JAR escolhido e evitar duplicação. Preservar o carregador e o Epic Fight atuais. Compatibilidade de versões não comprova estabilidade com o conjunto instalado, inclusive Subtle Effects.

Usar a [API Java do Photon](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/java-api/) para criar e configurar emissores. Empacotar texturas originais e demais recursos necessários. Conferir licença antes de redistribuir dependências. Se algum efeito depender de autoria manual, implementar essa camada com geometria própria e documentar a limitação. Se houver bloqueio na integração, informar o conflito exato e prosseguir nas partes independentes.

Isolar referências gráficas nas classes do cliente. O servidor mantém dano, postura e custos. Usar a pose interpolada do Epic Fight para seguir a arma. Separar movimento previsto de impacto confirmado. Evitar duplicação no jogador local e em observadores. Encerrar efeitos ao cancelar, trocar arma, morrer ou sair. A prévia do Atlas reutiliza os efeitos localmente sem acionar combate.

## 2. Efeitos em ordem de produção

Usar ohm-combate, ohm-animacao-3d e ohm-arte. Seguir [VFX](VFX.md) e as seções I e II do [roadmap](031-Roadmap.md). Criar componentes reutilizáveis de rastro, onda, impacto e luz com parâmetros por golpe. Buscar a escala cinematográfica das referências de EFN Enhance com identidade própria de OHM.

| Ação | O que o jogador deve perceber |
|---|---|
| Lua de Cobre · Foice Colossal | Fita de cobre texturizada que acompanha o fio. No Anel Mudo, dois arcos se cruzam sobre o aro baixo e abrem caminho para a saída. |
| Décima Batida · Marreta Colossal | Arraste de poeira, queda acelerada, fragmentos e pulso de luz no contato. O eco parte do ponto original mesmo após o jogador sair. |
| Aethr · Peso Suspenso | Lascas suspensas, compressão espacial localizada e retorno brusco da massa. |
| Orun · Trilha de Gelo | Água sobe ao punho, congela em placas e se fragmenta na direção do golpe. |
| Nhar · Braços da Ossatura | Fibras no ombro e rastros espectrais nas mãos acompanham as peças articuladas da 0.10.8. |

Sincronizar VFX e SFX com preparo, contato, guarda e erro. Usar iluminação dinâmica breve em momentos fortes. Manter alertas azuis e vermelhos legíveis, sem exigir shaders externos. Nenhuma versão menor nos pares Grande ou Colossal, inclusive na Arena.

## 3. Custo e entrega

Usar ohm-otimizacao. Reduzido mantém silhueta, fio e contato. Padrão acrescenta ondas e fragmentos limitados. Cinematográfico amplia camadas e luzes locais. Limitar efeitos simultâneos e reduzir primeiro os de aliados distantes. Todos os perfis mantêm a mesma área de dano e os mesmos tempos.

Consultar apenas símbolos e trechos relevantes. Sem subagentes, testes automáticos, Minecraft, editor, servidor, simulações, renders, capturas ou benchmarks. No máximo uma compilação incremental final sem testes para toda a versão. Registrar commits, versões efetivas, skills usadas, dependências necessárias, JAR se gerado, pendências e como observar cada golpe na Arena. Avaliação visual e sonora fica com o criador.
