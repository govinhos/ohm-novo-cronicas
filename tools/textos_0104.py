# 0.10.4 (doc 026). Executado por gen_lang.py, depois de textos_0103.py.
L.update({
 "ohm.som.prensa": "Prensa: placas se fecham", "ohm.som.latao_encaixe": "Latão encaixa", "ohm.som.laje_arrasto": "Laje arrasta no piso", "ohm.som.anel_cobre": "Anel de cobre toca",
 "ohm.som.arco_tensao": "Arco tensiona", "ohm.som.arco_fenda": "Casca se abre",
 "ohm.som.aethr_eixo": "Aethr: o eixo dobra", "ohm.som.aethr_peso": "Aethr: o peso volta", "ohm.som.aethr_ancora": "Aethr: a âncora firma", "ohm.som.aethr_retorno": "Aethr: retorno",
})
for _a, _n in {"adagas_treino": "adagas de treino", "martelo_pratica": "martelo de prática", "montante_treino": "montante de treino", "lamina_treino": "lâmina de treino", "foice_treino": "foice de treino",
               "manoplas_treino": "manoplas de treino", "decima_batida_colossal": "Décima Batida colossal", "costela_acude_colossal": "Costela do Açude colossal", "lua_cobre_colossal": "Lua de Cobre colossal", "arco_mata": "arco"}.items():
    L["ohm.som.golpe_" + _a] = "Balanço: " + _n
    L["ohm.som.impacto_" + _a] = "Impacto: " + _n
L["ohm.som.golpe_arco_mata"] = "Corda do arco"
L["ohm.som.impacto_arco_mata"] = "Flecha acerta"
