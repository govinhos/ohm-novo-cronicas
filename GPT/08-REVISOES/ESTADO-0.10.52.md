# Estado da 0.10.52-claude

Orientação [070](../09-DECISOES-APROVADAS/070/README.md). Ramo `claude/project-thread-96cvam`. Contém a 0.10.50; **não** contém a 0.10.51 (combate), que não estava pronta.

- **Compilada:** sim, na 1ª. SHA-256 `58ca80aee86c9539b38599a367ac9921f08bde61d655e4cfe49418e5c41cc3c1`.
- **Instalada:** não.
- **Observada em jogo:** não. Efeitos vistos só na prévia fora do jogo; regras da luta, malhas dos projéteis e dos elementais revisadas só por leitura.

## Reutilização
- `client/vfx/Solid`: desenha as malhas de `malhas.json` em qualquer criatura ou projétil, sem Photon.
- Forma `garfo` (raio em leque para a frente), `dura` em `irrompe` (peça que sobe e desce sozinha), `inclina` (rastro que acompanha a subida ou descida), `previa` (camada só da prévia).
- `EzranScenes.charge`: cena de preparo nascida no cliente, sem pacote novo.
- `Santuario.rest` e `kindle`: devolver o lugar depois da luta.

## Limites
- O brilho da prévia é mais forte que o do jogo.
- O rastro inclinado é aproximado; em tiro quase vertical ele estica.
- Os elementais novos não aparecem na prévia.

## Observar
Se a carga avisa sem esconder o corpo; se o rochedo se lê contra o chão escuro; se a lança azul continua fácil de reconhecer; se a última etapa ficou difícil demais; se a queda ficou longa; quadros por segundo quando o campo volta.
