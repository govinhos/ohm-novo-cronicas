# Estado da 0.10.51-claude

Orientação [069](../09-DECISOES-APROVADAS/069/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.50 inteira.

- **Compilada:** sim, na 1ª. SHA-256 `aeaf54a4f4d437273f6108794dc475165bd40a8e7aa66c637867c5f123929f79`.
- **Instalada:** não.
- **Observada em jogo:** não. Só revisada por leitura e pelas checagens estáticas.

## Resumo
- **Novo:** Ruptura, Embate, Flanco, vida que se retoma; marca da postura quebrada; quatro sons; três cenas de efeito.
- **Mudou:** com o inimigo quebrado à frente, segurar o ataque carrega direto, pela metade; um toque curto continua a cortar.
- **Igual:** golpes e tempos dos chefes, Ezran, habilidades, Impulso no ar, dano comum das armas e a campanha.

## Reutilização
- `Breach.weigh`: onde um contato ganha valor pelo momento. Arma nova não precisa de linha.
- `Fera.brink()`: ticks até o golpe em preparo, ou −1 se é vermelho.
- Interromper um chefe: `uproot()` e `land(ticks)`, a mesma porta do peso do Aethr.
- `Regain`: qualquer defesa que deixe passar dano chama `guarded` antes de ferir.

## Limites
- A Ruptura usa o golpe carregado de cada arma; ainda não há um gesto só dela.
- O Devorador não tem quebra de postura: nele valem Embate, Flanco e a vida que se retoma.
- Cajado, grimório, lanterna e arco não têm carga corpo a corpo e só ganham a vida que se retoma.
- Os números são hipóteses.

## Skills usadas
ohm-combate, ohm-golpes, ohm-engenharia, ohm-cena, ohm-arte, ohm-otimizacao. Nenhuma foi alterada: não houve descoberta confirmada em jogo.

## Observar
Se dá tempo de carregar dentro da quebra; se o Embate é possível sem ser fácil; se o Flanco alcança depois da esquiva; se a parte listrada da vida se entende sem explicação; se a lente aproxima demais.
