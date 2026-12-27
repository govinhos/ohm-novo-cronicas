# Acrescentar uma criatura

| Parte | Onde | O que mora ali |
|---|---|---|
| Dados | `creature/Creatures` | id, vida, postura, dano, velocidade, território, fases, recompensa, acesso e golpes |
| Ajuste sem recompilar | `data/ohm/criaturas/<id>.json` | os mesmos campos numéricos. O arquivo vence o código: chefe não tem arquivo (0.10.31) |
| Comportamento | `entity/<Criatura>` | estados, escolha do golpe, contato, cenas |
| Sinal e corpo | `combat/Cue`, `client/render/Telegraph` e o modelo | lidos do mesmo relógio |
| Bestiário | `creature/Bestiary.PAGES` e `ohm.bestiario.<id>.*` | página, golpes vistos, fraqueza |

Cada golpe declara alcance, dano, espera, tempos e sinal: `COMMON` (guarda), `BLUE` (aparo), `RED` (esquiva), `RING` e `FAN` (âmbar).
O servidor decide contato e dano; o cliente só desenha.

## Passo a passo
1. Espécie em `Creatures` com o próximo id. A ordem dos golpes é o número deles (1, 2, 3…): só acrescente no fim.
2. Entidade que estende `entity/Fera` (0.9.5: já traz relógio, postura, lição, contato e abertura; caso real em `entity/Garca`; elite ou chefe com faixa, leque ou onda: `entity/Colosso`, caso real em `entity/QuebraRodas`). Sem ela, implemente `Studied`, `Cue.Source`, `Lesson.Attacker` e `Poised`. Tempos por `species().beat(n, fase)`, dano por `species().damage(n)`.
3. Modelo que lê o estado sincronizado; segure a pose no fim do preparo.
4. Valor no fim de `Arena.Creature` e o corpo em `client/ui/Figure`. Teste a luta na Arena antes de levá-la à campanha.
5. Textos: nome, curto, texto, habitat, um por golpe e fraqueza.

## Caso real: Rastejante de Sílex
`criaturas/silex.json` → `Creatures.read` confere os limites → `Rastejante.species()` → o servidor usa preparo, dano e alcance → o mesmo perfil vai
aos clientes → `Telegraph` desenha a duração certa → `Bestiary.look` registra o golpe visto → o painel da Arena libera a espécie.

## O que o arquivo aceita
`vida`, `postura`, `velocidade`, `territorio`, `fases` e `golpes.<id>.{dano, alcance, espera, preparo[], recuperacao[]}`. Um valor fora do limite recusa
o arquivo inteiro, o log diz o motivo e vale o original. O preparo não desce de 60% do original, para o aviso continuar legível, e o contato
segue a animação. `silex_prologo` e `devorador` ficam travados: a Q00 depende deles.
