# Acrescentar uma arma

O perfil em `combat/Arms` é a fonte. Vigor, técnica do G, apoio do F, HUD, troca, maestria e a postura das criaturas leem dali.

| O perfil diz | Espada de viagem | Espada de treino | Lança da Patrulha |
|---|---|---|---|
| Família (maestria e árvore) | `ESPADA` | `ESPADA`, a mesma | `LANCA` |
| Raridade | incomum | comum | incomum |
| Dano · velocidade · alcance somados | 4,2 · −2,2 · −0,5 | iguais | 3,2 (4,6 com a ponta) · −2,5 · +0,8 |
| Tipo do Epic Fight | `ohm:espada_viagem` | `ohm:espada_viagem` | `ohm:lanca_patrulha` |
| Vigor dos três cortes | 9 · 11 · 14 | 9 · 11 · 14 | 11 · 9 · 16 |
| G: habilidade e custo | Ressonância: 3 cargas | Contragolpe: 14 de vigor | Estocada: 20 de vigor |
| Inscrição | sim | **não** | não |
| F: vigor · dano · postura | 15 · 5 · 14 | 15 · 4 · 12 | 15 · 5,5 · 16 |
| Postura por corte | 8 | 8 | 7 |

O vigor sai de um saldo só (`combat/Vigor`); a energia do G segurado é de `combat/Energy`.

## Uma quarta arma, passo a passo
1. **Item:** classe em `item/` só se ela tiver comportamento próprio; registro em `registry/OhmItems` com `weapon(Arms.NOVA)`.
2. **Perfil:** uma constante em `Arms` e o nome dela em `ALL`. Família existente divide maestria e árvore. Habilidade do G: escolha uma de `Arms.Art`.
3. **Epic Fight:** `data/ohm/capabilities/weapons/<item>.json` com `"type"` igual ao `preset`. Tipo novo fica em `…/weapons/types/<nome>.json`; use uma
   categoria que tenha guarda (`sword`, `longsword`, `tachi`, `uchigatana`, `greatsword`, `axe`).
4. **Visual e texto:** `assets/ohm/models/item/<item>.json`, textura e `item.ohm.<item>`.
   Em `combos`, os dois últimos golpes são a investida e o golpe no ar; os cliques comuns usam só os anteriores. Golpe sem `auto1` a `auto3` no nome vai em `Costs.cuts`, na mesma ordem.
5. **Categoria:** o id em `data/ohm/tags/item/tipo/arma.json`.
6. **Família nova:** um valor no fim de `progress/Family`, os nós no fim de `progress/Node` e um valor em `Node.Tree` (`Tree.of` decide a árvore da família).

Ao abrir o mundo, o log avisa `[OHM] arma <id>: …` se o arquivo do Epic Fight faltar ou apontar para outro tipo. Sem ele a arma vira soco.

## Golpes próprios (0.10.0)
As oito armas aprovadas usam animações do OHM, não do Epic Fight. A fonte é `tools/anim/golpes.py` (poses e tempos) sobre `tools/anim/corpo.py` (esqueleto, mãos no cabo, pés no chão).
- `python3 tools/anim/golpes.py --medir` confere mãos, pés, lâmina e saltos sem gravar; sem `--medir`, grava os JSON em `assets/ohm/animmodels/animations/biped/`.
- No tipo do Epic Fight, o golpe é `ohm:biped/combat/<arma>_<n>`; os dois últimos são `_corrida` e `_ar`. Em `Costs.cuts`, só `<arma>_<n>` (veja `Arms.own`).
- Apoio do F: `Arms.aid(<golpe>)` e o tick do contato em `Aid.hit`. Mudou o tempo do golpe, mude o tick.
- Cor do rastro: `assets/ohm/item_skins/<item>.json`.
- As animações do Epic Fight não podem ser copiadas nem alteradas (todos os direitos reservados). Só chame as instaladas pelo nome.

## Arma que conjura (doc 024)
Cajado, grimório e foco são armas com `Art.energy()` maior que zero. O golpe do Epic Fight só dá o ritmo; quem fere é `combat/Spells`.
- Animações em `tools/anim/feiticos.py`. O contato de cada golpe também está em `Spells.CONTACT`: mude os dois juntos.
- No tipo do Epic Fight use `impact` 0 e colisor pequeno. Em `Costs`, o custo do G fica 0, porque a Energia vem de `Art.energy()`.
- Novo instrumento da mesma família: perfil, modelo, tipo e os cinco golpes. Novo feitiço: um valor no fim de `Arms.Art` e um ramo em `Spells.conjure`/`castTick`.

## Conferir em jogo
Os três cortes gastam o que o perfil diz? O G sai uma vez? O F funciona com ela na reserva? A guarda levanta?
