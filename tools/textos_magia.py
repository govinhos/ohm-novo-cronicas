# Textos das magias (doc 024, 02-Caminhos): cajado e Prisma, grimório e Entrelinhas, foco e Abrigo.
# Nomes dos instrumentos, das magias e dos caminhos: orientação 024. Descrições: propostas do Claude.
def _magia(id, nome, desc, art, tecnica, golpes, faz, apoio, dica):
    L.update({f"item.ohm.{id}": nome, f"item.ohm.{id}.desc": desc, f"ohm.arma.tecnica.{art}": tecnica, f"ohm.guia.armas.{id}.golpes": golpes,
              f"ohm.guia.armas.{id}.tecnica": faz, f"ohm.guia.armas.{id}.apoio": apoio, f"ohm.dica.magia.{id}": dica})

L.update({
 "ohm.caminho.cajado_vidro": "Arcanista", "ohm.caminho.grimorio_margens": "Escriba", "ohm.caminho.foco_lanterna": "Sacerdote",
 "ohm.hud.custo.energia": "%s de Energia",
 "ohm.guia.armas.custo.magia": "Custa %s de Energia. Três acertos do ataque básico na mesma luta devolvem 4. Na Arena a Energia também volta sozinha.",
 "ohm.dica.feitico.cansado": "Sem vigor, o feitiço sai fraco: metade do dano. Pare de atacar um instante para recuperar.",
 "ohm.dica.feitico.sem_energia": "Energia insuficiente. Acerte ataques básicos para recuperar um pouco.",
 "ohm.dica.feitico.sem_chao": "O selo precisa de chão. Mire no piso, a até oito blocos.",
})
_magia("cajado_vidro", "Cajado de Vidro Fosco", "Instrumento do Arcanista. O cristal inclina antes de cada pulso.", "prisma", "Prisma",
 "Três pulsos de vidro em linha reta, a até dez blocos. Param no primeiro alvo ou na parede.",
 "Toque para lançar um raio reto. Segure para fixar um prisma à frente, vire a mira e solte: o raio passa por ele e dobra. Fere cada alvo uma vez e para em paredes.",
 "Um pulso curto que atrasa a aproximação de um inimigo leve.",
 "O ataque lança pulsos onde a mira aponta. Segure {tecnica} para fixar um prisma, vire a mira e solte para dobrar o raio.")
_magia("grimorio_margens", "Grimório de Margens", "Instrumento do Escriba. As margens guardam o que a página não disse.", "entrelinhas", "Entrelinhas",
 "Três folhas cortantes em arco curto, a até oito blocos. O lado do arco muda a cada golpe.",
 "Segure para escolher o lugar e solte para escrever um selo no chão. As letras levam um instante para fechar. Quem pisar fere-se: inimigo leve fica preso por um segundo e chefe perde postura. Só existe um selo seu por vez.",
 "Uma linha escrita à sua frente. O inimigo leve que a cruza fica lento.",
 "O ataque lança folhas onde a mira aponta. Segure {tecnica}, escolha o lugar no chão e solte para escrever o selo.")
_magia("foco_lanterna", "Foco da Lanterna", "Instrumento do Sacerdote. Sino e lanterna na mesma peça.", "abrigo", "Abrigo",
 "Três toques de sino em cone curto. Alcançam todos os inimigos logo à frente.",
 "Consagra um círculo por quatro segundos. O primeiro golpe comum que cada aliado receber lá dentro fere 30% menos e devolve um pouco de vigor. Não vale contra ataque azul, vermelho ou de área.",
 "Uma proteção curta para o aliado ferido mais próximo. Sozinho, protege você.",
 "O ataque é um toque de sino em cone, de perto. {tecnica} abre um círculo que protege você e os aliados do primeiro golpe comum.")

# Ponto fraco no Guia (0.10.1): como nas armas de corpo.
L.update({
 "ohm.guia.armas.cajado_vidro.limite": "O pulso para no primeiro alvo. De perto, você não tem lâmina para afastar ninguém.",
 "ohm.guia.armas.grimorio_margens.limite": "O selo demora a fechar e fica onde foi escrito: quem desvia do lugar escapa.",
 "ohm.guia.armas.foco_lanterna.limite": "Dano baixo e curto alcance. O círculo não segura golpe azul, vermelho nem de área.",
})
