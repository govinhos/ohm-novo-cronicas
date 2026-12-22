# Acrescentar uma missão

`campaign/Quest.ALL` tem uma definição por missão. O estado é do personagem e fica no servidor. Diário, marcador, HUD, mapa e o botão Seguir
leem a mesma definição e o mesmo estado.

| Campo | Q01 | Q02 | Bruma |
|---|---|---|---|
| `id` · tipo | `q01` · campanha | `q02` · campanha | `bruma` · secundária |
| Requisito | prólogo concluído | Q01 concluída | Q01 concluída |
| Etapas | Serah → Hale → Garrick | prova → voltar a Garrick | falar com Hale |
| Recompensa (paga uma vez) | marcos `registro` e `q01` | marco `q02` e a prova | Bruma e marco `bruma` |
| Consequência | nome no livro, Pátio aberto | lutas do Pátio liberadas | Bruma viaja com você |

A Q00 aparece na lista só para o diário. Os passos dela continuam em `JourneyData`, porque a cinemática depende deles.

## Passo a passo
1. **Estado:** uma chave no anexo da Guilda, gravada no fim da conversa (`Guild.step`). Uma definição só lê.
2. **Definição:** `new Def(id, tipo, requisito, concluída, marco, etapas)`. Cada etapa diz quando está aberta, quando foi feita, onde fica, quem recebe o sinal e qual sinal.
3. **Pista colhida cedo:** a etapa olha só se já foi feita. Se o jogador achou a pista antes, ela já nasce marcada.
4. **Recompensa:** `Progress.milestone(sp, "<id>", xp)` paga uma vez por personagem.
5. **Textos:** `ohm.missao.<id>`, `.recompensa`, `.consequencia`; ação e `.detalhe` de cada etapa; falas pela skill `ohm-dialogo`.
6. **Lugar novo:** um valor no fim de `campaign/Place` e os textos `ohm.lugar.<nome>`, `.nota` e `.novo`.

O diário mostra só o próximo passo aberto, e uma missão sem o requisito não aparece: nada futuro é antecipado.

## Contrato de exemplo (não está ativo)
"Pedras na porteira": Hale pede três placas de sílex. **Não existe no jogo**; mostra a forma.

```java
new Def("c_porteira", Kind.CONTRATO,
        s -> s.guild().getInt("c_porteira") > 0,                 // aceito no quadro da praça
        s -> s.guild().getInt("c_porteira") >= 3, "c_porteira", List.of(
        new Stage("ohm.obj.c_porteira.placas", s -> s.guild().getInt("c_porteira") == 1,
                s -> s.guild().getInt("c_porteira") >= 2, Place.CLAREIRA::at, null, Mark.SIDE),
        new Stage("ohm.obj.c_porteira.hale", s -> s.guild().getInt("c_porteira") == 2,
                s -> s.guild().getInt("c_porteira") >= 3, Quest::hale, Survivor.Role.HALE, Mark.DELIVER)))
```

Ao entregar, no fim da conversa: conferir e retirar as três placas no servidor, `Guild.step(sp, "c_porteira", 3)` e
`Progress.milestone(sp, "c_porteira", 15)`. Um contrato que se repete precisa de marco com número (`c_porteira:2`).
