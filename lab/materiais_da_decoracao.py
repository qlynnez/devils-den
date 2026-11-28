# -*- coding: utf-8 -*-
"""O MATERIAL DE CADA MÓVEL, para o som (a Alpha jogável, a frente S0, o pacote 1, 20/11/2026; a família L-ma; o pedido em
docs/design/estudos/alpha-jogavel/pedidos/S0.md). O dono: "blocos metálicos [...] barulhos metálicos. Blocos e decorações de madeira vão
fazer barulho de madeira" (docs/design/03-alpha-jogavel.md:87-89).

*** O QUE FAZ ***
A ESTIMATIVA (a conta): para cada um dos móveis da decoração e cada variante desenhada, os modelos do estado "inteiro" virado ao norte (as
duas partes dos de dois blocos; a lista inteira dos que sorteiam o arranjo ou a cor), lidos dos JSON que o lab/gera_decoracao.py escreveu.
Em cada modelo, três medidas por textura:
  - o VOLUME das caixas (px³, a espessura mínima 0,25), repartido entre as texturas das faces pela área (o método do levantamento do som,
    docs/design/estudos/alpha-jogavel/levantamento-som.md §2.3);
  - o que se vê DE CIMA (o que se pisa): a grade de 0,5 px vista do alto, a face de cima mais alta de cada célula;
  - o que se vê DOS LADOS (o que se bate): as quatro vistas de lado, a face mais perto de cada célula.
A nota de cada material é 0,4 do volume + 0,3 de cima + 0,3 dos lados (PROPOSTA do agente). O material de cada textura sai, nesta ordem:
da tabela TEXTURA_FIXA; das palavras do nome (PALAVRAS_DO_NOME); da função que a pinta (lab/gera_texturas_decoracao.py: o metal(), o
plastico(), o madeira(), o tecido(), o concreto(); e as das famílias lab/decoracao3_*.py); das palavras da docstring dessa função.

O AJUSTE (o agente): onde a conta erra por um motivo conhecido (o gerador pintou o corpo da geladeira com o plastico_branco; o volume não é o
que se pisa), a tabela AJUSTES diz o material do móvel ou da variante, com o porquê. As DUVIDAS são os móveis que a conta e o agente não
decidem sozinhos: vão ao dono (a Q39), cada uma com o padrão, que já vale até ele responder.

AS RUÍNAS E O CARRO: o material de cada bloco registrado nos Blocos*.java das Ruínas e no BlocosCarros (o som de antes da S0, lido do
.sound(...) da expressão ou do auxiliar, ou da tabela ANTES quando o Java já declara o material; o material pela tabela FORA), na mesma
tabela (a coluna "mod"). Desde o pacote 2 (20/11/2026) o Java declara o material (o .sound(SonsDosMateriais.tipo(Material.X)) e o
SomDoEstado.de(...)) e o --conferir confere o Java contra a tabela.

*** A SAÍDA ***
  - lab/materiais_da_decoracao.tsv: a tabela inteira (o mod, o bloco, a variante, o material, a origem, o som de antes da S0, o nome, a
    altura do modelo em px, a conta, a dúvida e o porquê).
    A origem: "conta" (a estimativa decide), "agente" (o AJUSTE, com o porquê), "duvida" (vai ao dono; o material é o padrão), "fica" (o
    bloco de fora que já soa o material dele).
  - o bloco Java do MateriaisDaMobilia (as tabelas DO_MOVEL e DAS_VARIANTES): --java o imprime; --grava o escreve no arquivo, entre a marca
    de cima e o fim do static (a família D-ma, a S0).
  - as tags devilsden_nucleo:som/<material> de cada mod (data/devilsden_nucleo/tags/blocks/som/ da decoração, das Ruínas e do Carros: todo
    bloco na do material dele, o que muda de material com a variante ou o estado na de cada um) e a tag do passo das camadas finas
    (data/minecraft/tags/blocks/combination_step_sound_blocks.json: a camada soa junto com o piso): o --grava as escreve.

    python lab/materiais_da_decoracao.py              # a tabela (o .tsv) e o resumo
    python lab/materiais_da_decoracao.py --relatorio  # o detalhe de cada móvel (as três medidas por material)
    python lab/materiais_da_decoracao.py --duvidas    # a lista das dúvidas para o dono
    python lab/materiais_da_decoracao.py --camadas    # as camadas finas no chão (o modelo de até 2 px de altura), para a tag do passo
    python lab/materiais_da_decoracao.py --java       # o bloco static do MateriaisDaMobilia
    python lab/materiais_da_decoracao.py --grava      # grava o bloco no MateriaisDaMobilia.java, as tags som/* e a tag do passo
    python lab/materiais_da_decoracao.py --conferir   # o .tsv, o MateriaisDaMobilia.java, o Java das Ruínas e do Carro e as tags em dia
                                                      # (sai com 1 se não)

Os testes: python -m pytest lab/test_materiais_da_decoracao.py -q -p no:cacheprovider
"""
import ast
import collections
import glob
import inspect
import json
import math
import os
import re
import sys
import unicodedata

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

import numpy as np

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.dirname(AQUI)
DECO = os.path.join(RAIZ, "mods", "decoracao", "src", "main")
ASSETS = os.path.join(DECO, "resources", "assets", "devilsden_decoracao")
MOBILIA_JAVA = os.path.join(DECO, "java", "com", "devilsden", "decoracao", "Mobilia.java")
MATERIAIS_JAVA = os.path.join(DECO, "java", "com", "devilsden", "decoracao", "MateriaisDaMobilia.java")
MATERIAL_JAVA = os.path.join(RAIZ, "mods", "nucleo", "src", "main", "java", "com", "devilsden", "nucleo", "som", "Material.java")
RUINAS_JAVA = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "java", "com", "devilsden", "ruinas")
CARROS_JAVA = os.path.join(RAIZ, "mods", "carros", "src", "main", "java", "com", "devilsden", "carros", "BlocosCarros.java")
TSV = os.path.join(AQUI, "materiais_da_decoracao.tsv")

# as notas (PROPOSTA do agente): o volume, o que se pisa (de cima) e o que se bate (dos lados)
PESOS = {"volume": 0.4, "cima": 0.3, "lados": 0.3}
PASSO = 0.5                       # a célula das vistas (px)
ESPESSURA_MINIMA = 0.25           # a caixa plana conta como 0,25 px de espessura (o levantamento §2.3)
CERTEZA = 0.5                     # a nota do 1º abaixo disto, ou a margem para o 2º abaixo de MARGEM: a conta não tem certeza
MARGEM = 0.15

# ======================================================================================================== as classes de material
# A classe é o material "cru" da textura; o MATERIAL (o enum do núcleo, som/Material.java) sai da classe e do móvel (os_materiais).
CLASSES = ("metal", "grade", "madeira", "madeira_leve", "tecido", "plastico", "ceramica", "vidro", "papel", "borracha", "entulho", "saco",
           "organico", "indefinido")

# as palavras do nome da textura (sem o prefixo da família, d3d_ etc., e sem o _gasto), na ordem: a 1ª classe com uma palavra igual a um
# pedaço do nome (os pedaços separados por "_") ganha
PALAVRAS_DO_NOME = (
    ("grade", {"grade", "corrente", "grelha", "molas", "arame", "alambrado"}),
    ("vidro", {"vidro", "vidros", "espelho", "garrafas", "garrafa", "cacos", "americano", "frasco", "frascos", "perfumes", "escotilha",
               "tela", "copinho"}),
    ("ceramica", {"louca", "ceramica", "azulejo", "porcelana", "xicara"}),
    ("borracha", {"borracha", "pneu", "pneus", "roda", "chinelo", "fole", "esteira", "chumbo"}),
    ("papel", {"papel", "papelao", "jornal", "revista", "revistas", "livros", "livro", "resma", "folha", "folhas", "nota", "notas",
               "cartao", "partitura", "pasta", "pastas", "maco", "foto", "etiqueta", "bandeira", "pizza", "caixinha", "caixinhas", "copo",
               "remedios", "pardo", "forro", "mapa", "alfinetes", "fotos", "ultimos", "produtos", "pacotes", "pastas"}),
    ("saco", {"saco", "sacola", "sacolas", "filme", "rafia", "mortuario", "rasgo"}),
    ("tecido", {"tecido", "colchao", "lencol", "cortina", "toalha", "feltro", "tapete", "estofado", "roupa", "roupas", "blusa", "casaco",
                "calca", "lona", "pano", "colcha", "mochila", "veludo", "retalhos", "tenis", "bone", "carneira", "couro", "vinil",
                "colchonete", "mosquiteiro", "faixas", "isolante", "juta", "la", "raspa", "botina", "rede", "listrado", "chapeu"}),
    ("madeira_leve", {"caixote", "vime", "cortica", "compensado", "cesto", "oliva", "cana", "bagaco", "palha"}),
    ("madeira", {"madeira", "verniz", "lenha", "bau", "shape", "trelica", "confessionario", "formica", "quadro_negro", "xilofone"}),
    ("entulho", {"concreto", "cimento", "tijolo", "entulho", "massa", "bloco", "telha", "tanque", "tabuleiro", "tampo", "refratario", "carvao", "po",
                 "acumulado", "riscos", "furos", "fuligem", "reboco", "pedra", "granito", "marmore", "baiano"}),
    ("plastico", {"plastico", "pet", "galao", "capacete", "isopor", "eva", "bola", "polionda", "tiras", "palhetas", "fio", "laminas",
                  "teclado", "estabilizador", "bateria", "bomba", "desfibrilador", "manequim", "traqueia", "negatoscopio", "visor",
                  "portico", "luzes", "patins", "oculos", "pentes", "gavetinhas", "bandeja", "epr", "faixa", "pacote", "cartela",
                  "rotulo", "laminado", "fosco", "oleo", "radio", "mostrador", "rx", "lixa", "dentro_do_copo", "relogio"}),
    ("metal", {"aco", "inox", "cromado", "ferro", "latao", "lata", "latas", "metal", "chapa", "tambor", "veneziana", "vene", "galvanizado",
               "coifa", "filtro", "cofre", "travessao", "peso", "rolo", "tinta", "volante", "cobre", "ponto", "degraus", "passarela",
               "pente", "perfurado", "refletor", "maquina", "fundido", "camisa", "gabinete", "fogao", "panela", "crosta", "tampa", "radar",
               "torno", "cavaco", "aluminio", "zebra", "roletes", "solda", "cartoes", "inox", "bornes", "picto"}),
    ("organico", {"planta", "pipoca", "grao", "cerdas", "cera", "toco", "comida", "pao", "paes"}),
)

# as texturas que as regras de cima erram (o nome engana); a chave é o nome inteiro, sem o _gasto
TEXTURA_FIXA = {
    "d4s_tela_de_arame": "grade", "d4s_tela_rasgada": "grade",          # o arame do armário de provas
    "d3s_tela": "tecido",                                                # a faixa de tela furada da cortina
    "d3i_copinho": "plastico",                                           # o copinho de café (o de vela, d4d_copinho_*, é de vidro)
    "d33_saco_empedrado": "entulho",                                     # o saco de cimento que endureceu
    "d34_saco_po_cinza": "papel", "d34_saco_po_bege": "papel",          # o saco de papel da ensacadeira
    "d3i_saco_de_papel": "papel",
    "d3i_dentro_do_saco": "saco",
    "d3i_vidro_dentro": "vidro",
    "d34_camisa_rasgada": "metal",                                       # a camisa de alumínio do isolamento
    "d4d_rede": "metal",                                                 # a rede de chapa perfurada (o pingue-pongue)
    "d4d_papelao_mofado": "papel",
    "d3i_cartoes_cheio": "metal", "d3i_cartoes_metade": "metal", "d3i_cartoes_vazio": "metal",   # o porta-cartões de chapa
    "d3d_ultimos": "papel", "d3d_remedios_ralo": "papel",               # as caixinhas raras da prateleira
    "d3f_cesta": "grade",                                                # a cestinha de tela do carrinho
    "d3a_quadro_mapa": "madeira_leve", "d3a_quadro_alfinetes": "madeira_leve", "d3a_quadro_fotos": "madeira_leve",
    "d3a_quadro_rasgado": "madeira_leve",                                # o quadro de cortiça da investigação
    "quadro": "plastico",                                                # o quadro branco (o laminado e a moldura de alumínio)
    "quadro_abstrato": "tecido",                                         # a tela pintada do quadro na parede
    "quadro_negro": "madeira",
    "cacos": "vidro",                                                    # os cacos das garrafas quebradas
    "lixo": "papel",                                                     # o lixo espalhado: os papéis amassados (o mais), as latas, o plástico
    "lixo_da_sacola": "organico",
    "planta_seca": "organico",
    "porta_da_maquina": "vidro",
    "maquina_frente": "metal",                                           # o esmalte da máquina de lavar (a chapa)
    "fogao_topo": "metal",
    "painel_de_botoes": "metal",                                         # o painel da sala de controle (a chapa)
    "esteira": "borracha",
    "pacotes": "papel", "produtos": "papel", "remedios": "papel",
    "galao": "plastico",
    "d3d_oleo": "plastico",                                              # a garrafa de óleo (o plástico)
    "d3d_lata": "metal",
    "d3d_grao": "organico",
    "d4d_lixa": "madeira",                                               # a lixa do shape (o skate é de madeira)
    "d4d_mancha_azul": "entulho", "d4d_mancha_verde": "entulho",        # a tinta seca no chão (a mancha no piso)
    "d3a_oleo": "entulho",                                               # a mancha de óleo no piso
    "d4d_ferrugem_escorrida": "entulho",                                 # a ferrugem escorrida na parede
    "d4d_xilofone": "madeira",
    "d34_aco_oliva": "metal",                                            # o aço pintado de oliva (o d3s_oliva é o compensado)
    "d3i_cortina_vermelha": "plastico", "d3i_cortina_ambar": "plastico", "d3i_cortina_verde": "plastico",
    "d3i_cortina_vermelha_rasgada": "plastico", "d3i_cortina_ambar_rasgada": "plastico",   # a cortina de solda: as tiras de PVC
    "d3d_laminado": "madeira",                                           # o balcão do check-in: o MDF com o laminado
    "d33_saco_de_cimento": "papel",                                      # o saco de cimento é de papel
    "d34_pedra_de_cimento": "entulho",
    "d33_bloco_vermelho": "plastico", "d33_bloco_amarelo": "plastico", "d33_bloco_azul": "plastico",
    "d33_bloco_verde": "plastico",                                       # os blocos de montar (os brinquedos)
    "d4s_gaveta_dentro": "metal",                                        # as gavetas da câmara fria e do carro de medicação
    "d33_dentro_do_armario": "madeira",                                  # o armário aéreo por dentro
    "d34_escuro": "metal",                                               # o fundo escuro do console, da esteira e do reator
    "d34_gv_dentro": "metal", "d34_armario_dentro": "metal", "d34_caneca_dentro": "metal",
    "d4s_dentro_branco": "plastico",                                     # a geladeira de vacinas por dentro (o plástico do forro)
    "d4s_branco_liso": "metal",                                          # a geladeira de vacinas por fora (a chapa esmaltada)
    "d4s_osso": "organico",
    "d4s_ferrugem": "metal", "d4s_abrigo_dentro": "metal", "d4d_trilho": "metal",
    "d4s_teclas": "plastico", "d4d_acrilico": "plastico", "d4d_monitor_costas": "plastico", "d4d_rodinha": "plastico",
    "d4d_almofada_vinho": "tecido",
    "d34_corrimao": "borracha",                                          # o corrimão da esteira rolante
}

# a função que pinta (o nome dela, ou o da fábrica) → a classe, quando o nome da textura não decidiu
PINTOR = {"metal": "metal", "plastico": "plastico", "madeira": "madeira", "tecido": "tecido", "concreto": "entulho",
          "veneziana": "metal", "tecido_liso": "tecido", "pintado": "metal", "tinta": "metal", "ferro": "metal", "ferro_nu": "metal",
          "da_mochila": "tecido", "pet": "plastico", "vidro_de_garrafa": "vidro", "vidro_liso": "vidro", "pregas": "tecido",
          "faixa": "plastico", "picto": "metal", "riscos": "entulho", "venezianas": "metal", "capa": "papel", "miolo": "papel",
          "jornal_rolo": "papel", "jornal_lado": "papel", "barbante": "tecido", "lata": "metal", "rotulo": "papel", "roda": "borracha",
          "fundo_do_armario": "metal", "colchonete": "tecido", "favo": "plastico", "placa": "plastico", "caixinhas": "papel",
          "cartela": "plastico", "vidro_quebrado": "vidro", "cortica": "madeira_leve", "foto": "papel", "faixas": "tecido",
          "borracha_da_roupa": "borracha", "visor": "plastico", "mostrador": "plastico", "radio": "plastico", "oleo": "entulho",
          "tiras": "plastico", "roletes": "metal", "portico": "plastico", "luzes": "plastico", "palhetas": "plastico",
          "palhetas_no_chao": "plastico", "tela_trincada": "vidro", "galvanizado": "metal", "zebra": "metal", "volante": "metal",
          "cobre": "metal", "ponto": "metal", "porta_cartoes": "metal", "furos": "entulho", "cartao": "papel", "capacete": "plastico",
          "rasgo": "saco", "dentro_do_copo": "plastico", "copo": "papel", "americano": "vidro", "papelao_da_pizza": "papel",
          "dentro_da_pizza": "papel", "isopor": "plastico", "caixinha": "papel", "sacola": "saco", "acumulado": "entulho",
          "pano": "tecido", "borracha_de_chinelo": "borracha", "lona": "tecido", "folha": "papel", "rafia": "saco", "tijolo": "entulho",
          "maco": "papel", "fio": "plastico", "rede": "tecido", "grelha": "grade", "carvao": "entulho", "bau": "madeira",
          "bola": "plastico", "eva": "plastico", "massa": "entulho", "entulho": "entulho", "saco_de_cimento": "papel",
          "tijolo_baiano": "entulho", "bloco_de_concreto": "entulho", "telha": "entulho", "bandeira": "papel", "lenha": "madeira",
          "pipoca": "organico", "partitura": "papel", "colcha": "tecido", "nota": "papel", "grade_piso": "grade",
          "tela_radar": "vidro", "mesa_do_radar": "metal", "fios": "plastico", "piso_da_passarela": "metal", "pente": "metal",
          "filme": "saco", "perfumes": "vidro", "frascos_cacos": "vidro", "revistas": "papel", "fundo_do_medidor": "plastico",
          "camisa_rasgada": "metal", "la": "tecido", "saco_de_po": "papel", "po": "entulho", "bateria": "plastico",
          "topo_da_bateria": "plastico", "etiqueta": "papel", "porta_do_guarda_volumes": "metal", "tela_de_arame": "grade",
          "saco_pardo": "papel", "saco_arma": "saco", "espelho": "vidro", "regua": "plastico", "retalhos": "tecido",
          "maquina_preta": "metal", "ferro_fundido": "metal", "bandeja": "plastico", "cilindro_epr": "plastico",
          "abrigo_vidro": "vidro", "mangueira_chao": "tecido", "rolo_de_lona": "tecido", "vinil": "tecido", "frascos": "vidro",
          "oculos": "plastico", "pentes": "plastico", "no_chao": "plastico", "pasta": "papel", "gavetinhas": "plastico",
          "traqueia": "plastico", "negatoscopio": "plastico", "raio_x": "plastico", "fole": "borracha", "escotilha": "vidro",
          "tambor_lavadora": "metal", "saco_mortuario": "saco", "travessao": "metal", "bomba": "plastico",
          "desfibrilador": "plastico", "refletor": "metal", "vidro_limpo": "vidro", "coifa": "metal",
          "ferrugem_escorrida": "entulho", "latao": "metal", "chapa_xadrez": "metal", "peso": "metal", "juta": "tecido",
          "cesto_dentro": "madeira_leve", "panela_dentro": "metal", "lata_de_tinta": "metal", "tampa": "metal", "crosta": "metal",
          "mancha": "entulho", "cerdas": "organico", "lata_amassada": "metal", "cana": "madeira_leve", "bagaco": "madeira_leve",
          "rolo": "metal", "cafeteira": "metal", "xicara_dentro": "ceramica", "blusa": "tecido", "monte_de_roupa": "tecido",
          "laminas": "plastico", "polionda": "plastico", "pastas": "papel", "caixa_aberta": "papel", "porta_do_cofre": "metal",
          "cofre_dentro": "metal", "porta_dentro": "metal", "forro": "papel", "gabinete_frente": "metal", "gabinete_dentro": "metal",
          "tela_estourada": "vidro", "teclado": "plastico", "estabilizador": "plastico", "gaveta_dentro": "madeira_leve",
          "louca": "ceramica", "tampo": "entulho", "pneu_pintado": "borracha", "lixa": "madeira", "shape": "madeira",
          "patins": "plastico", "verniz": "madeira", "cortina_de_veludo": "tecido", "trelica": "madeira",
          "confessionario_dentro": "madeira", "copinho": "vidro", "toco": "organico", "cera": "organico", "fuligem": "entulho",
          "grade_amassada": "grade", "lata_aberta": "metal", "lata_enferrujada": "metal", "perfurado": "metal", "tanque": "entulho",
          "caixinha_": "papel", "pacote": "plastico", "grao": "organico", "mosquiteiro": "tecido", "ralo": "papel",
          "tela": "vidro", "produtos": "papel", "remedios": "papel", "garrafas": "vidro", "vidro": "vidro", "papel": "papel",
          "quadro": "plastico", "tabuleiro": "entulho", "esteira": "borracha", "grade": "grade", "caixote": "madeira_leve",
          "planta_seca": "organico", "corrente": "grade", "galao": "plastico", "quadro_negro": "madeira", "livros": "papel",
          "roupas": "tecido", "lixo": "papel", "cacos": "vidro", "papelao": "papel", "saco": "saco", "pneu": "borracha",
          "fogao_topo": "metal", "degraus": "metal", "azulejo": "ceramica", "tambor": "metal", "pacotes": "papel",
          "painel_de_botoes": "metal", "mangueira": "tecido", "maquina_frente": "metal", "porta_da_maquina": "vidro",
          "vime": "madeira_leve", "couro": "tecido", "quadro_abstrato": "tecido", "cortina": "tecido", "pneu_flanco": "borracha",
          "lixo_da_sacola": "organico", "jornal": "papel", "cacos_de_janela": "vidro", "folhas_soltas": "papel", "resma": "papel",
          "oliva": "madeira_leve", "molas": "grade", "formica_manchada": "madeira", "portinhas": "metal", "cavaco": "metal",
          "liso": None}

# as palavras da docstring do pintor (o último recurso), na ordem
PALAVRAS_DA_DOC = (
    ("vidro", ("vidro", "espelho")),
    ("ceramica", ("louca", "porcelana", "ceramica", "azulejo")),
    ("borracha", ("borracha", "pneu")),
    ("papel", ("papel", "papelao", "jornal", "livro", "revista")),
    ("saco", ("saco", "sacola")),
    ("tecido", ("tecido", "pano", "lona", "couro", "tule", "veludo", "estofado")),
    ("madeira_leve", ("compensado", "vime", "cortica", "palha")),
    ("madeira", ("madeira",)),
    ("entulho", ("concreto", "cimento", "tijolo", "reboco", "entulho")),
    ("plastico", ("plastico", "acrilico", "pvc", "isopor", "policarbonato")),
    ("metal", ("metal", "aco", "ferro", "inox", "aluminio", "chapa", "lata", "latao", "cromado")),
)


def sem_acento(s):
    return "".join(c for c in unicodedata.normalize("NFD", s) if unicodedata.category(c) != "Mn").lower()


# ======================================================================================================== as texturas → a classe


def _pintores():
    """O nome da função que pinta cada textura (o da fábrica, quando a textura é um fecho: o metal(cor), o tecido_liso(cor)) e a 1ª linha da
    docstring dela, lidos do lab/gera_texturas_decoracao.py e das famílias (sem pintar nada)."""
    sys.path.insert(0, AQUI)
    import gera_texturas_decoracao as t                               # noqa: E402 (o import pinta nada: só o __main__ pinta)
    docs = {}
    for nome, mod in list(sys.modules.items()):
        if nome == "gera_texturas_decoracao" or nome.startswith("decoracao3_"):
            for no in ast.walk(ast.parse(inspect.getsource(mod))):
                if isinstance(no, ast.FunctionDef) and ast.get_docstring(no):
                    docs[(nome, no.name)] = ast.get_docstring(no).split("\n")[0].strip()
    saida = {}
    for tex, f in t.MATERIAIS.items():
        partes = getattr(f, "__qualname__", "?").split(".<locals>.")
        pintor = partes[-2] if len(partes) >= 2 and partes[-1] in ("gerar", "fazer") else partes[-1]
        if pintor == "<lambda>":                                       # o saco_verde e o saco_azul: lambda que chama o saco()
            nomes = f.__code__.co_names
            pintor = nomes[0] if nomes else "<lambda>"
        saida[tex] = (pintor, docs.get((f.__module__, pintor), ""))
    return saida


PREFIXO = re.compile(r"^(d3d|d3f|d3s|d3a|d3i|d33|d34|d4s|d4d)_")


def classe_da_textura(tex, pintores):
    """A classe de material de uma textura (o nome sem o _gasto). Devolve (a classe, de onde veio)."""
    # a F3 da rota nova (28/11/2026): a textura de desgaste das caixas ("<textura>__<desgaste><n>...") é da classe da textura de base
    tex = tex.split("__")[0]
    base = tex[:-6] if tex.endswith("_gasto") else tex
    if base in TEXTURA_FIXA:
        return TEXTURA_FIXA[base], "fixa"
    curto = PREFIXO.sub("", base)
    pedacos = set(curto.split("_"))
    for classe, palavras in PALAVRAS_DO_NOME:
        if pedacos & palavras or any("_" in p and p in curto for p in palavras):
            return classe, "nome"
    pintor, doc = pintores.get(base, ("", ""))
    if pintor in PINTOR and PINTOR[pintor]:
        return PINTOR[pintor], "pintor"
    d = " " + sem_acento(doc) + " "
    for classe, palavras in PALAVRAS_DA_DOC:
        if any(re.search(r"\b" + p + r"\b", d) for p in palavras):
            return classe, "doc"
    return "indefinido", "-"


# ======================================================================================================== os modelos → as medidas


def _ler_json(caminho):
    with open(caminho, encoding="utf-8") as f:
        return json.load(f)


_MODELOS = {}


def modelo(nome):
    """O modelo resolvido (as texturas da cadeia de pais, o filho por cima; os elementos do 1º da cadeia que os tem)."""
    if nome in _MODELOS:
        return _MODELOS[nome]
    curto = nome.split(":", 1)[1] if ":" in nome else nome
    m = _ler_json(os.path.join(ASSETS, "models", curto + ".json"))
    texturas, elementos = dict(m.get("textures", {})), m.get("elements")
    pai = m.get("parent", "")
    if pai.startswith("devilsden_decoracao:"):
        mp = modelo(pai)
        texturas = {**mp["texturas"], **texturas}
        if elementos is None:
            elementos = mp["elementos"]
    r = {"texturas": texturas, "elementos": elementos or []}
    _MODELOS[nome] = r
    return r


def _textura_da_face(face, texturas):
    ref = face.get("texture", "")
    for _ in range(8):                                                 # o #nome pode apontar para outro #nome
        if ref.startswith("#"):
            ref = texturas.get(ref[1:], "")
        else:
            break
    return ref.split("/")[-1] if ref else ""


_MEDIDAS = {}


def medidas(nome):
    """As três medidas de um modelo: {textura: fração} do volume, de cima e dos lados (cada uma soma 1, ou é vazia)."""
    if nome in _MEDIDAS:
        return _MEDIDAS[nome]
    m = modelo(nome)
    vol = collections.Counter()
    n = int(16 / PASSO)
    cima_y = np.full((n, n), -1e9)
    cima_t = np.full((n, n), "", dtype=object)
    lados = {f: (np.full((n, 3 * n), 1e9), np.full((n, 3 * n), "", dtype=object)) for f in ("north", "south", "east", "west")}

    def faixa(a, b, lim):
        i0 = max(0, int(math.floor(min(a, b) / PASSO + 1e-6)))
        i1 = min(lim, int(math.ceil(max(a, b) / PASSO - 1e-6)))
        return i0, i1

    for e in m["elementos"]:
        de, ate = e["from"], e["to"]
        dx, dy, dz = (abs(ate[i] - de[i]) for i in range(3))
        faces = {f: _textura_da_face(v, m["texturas"]) for f, v in e.get("faces", {}).items()}
        faces = {f: t for f, t in faces.items() if t}
        if not faces:
            continue
        # o volume, repartido entre as faces pela área
        area = {"north": dx * dy, "south": dx * dy, "east": dz * dy, "west": dz * dy, "up": dx * dz, "down": dx * dz}
        v = max(dx, ESPESSURA_MINIMA) * max(dy, ESPESSURA_MINIMA) * max(dz, ESPESSURA_MINIMA)
        total = sum(area[f] for f in faces) or len(faces)
        for f, t in faces.items():
            vol[t] += v * ((area[f] / total) if sum(area[f] for f in faces) else 1 / len(faces))
        x0, x1 = faixa(de[0], ate[0], n)
        z0, z1 = faixa(de[2], ate[2], n)
        y0, y1 = faixa(de[1] + 16, ate[1] + 16, 3 * n)                  # os modelos vão de -16 a 32 em y (o lixo descido, os altos)
        if "up" in faces and x1 > x0 and z1 > z0:
            topo = max(de[1], ate[1])
            janela = cima_y[x0:x1, z0:z1]
            mais_alto = topo > janela
            janela[mais_alto] = topo
            cima_t[x0:x1, z0:z1][mais_alto] = faces["up"]
        for f, (prof, tex) in lados.items():
            if f not in faces:
                continue
            if f in ("north", "south"):
                a0, a1 = x0, x1
                d = min(de[2], ate[2]) if f == "north" else -max(de[2], ate[2])
            else:
                a0, a1 = z0, z1
                d = -max(de[0], ate[0]) if f == "east" else min(de[0], ate[0])
            if a1 <= a0 or y1 <= y0:
                continue
            janela = prof[a0:a1, y0:y1]
            perto = d < janela
            janela[perto] = d
            tex[a0:a1, y0:y1][perto] = faces[f]

    def fracoes(contagem):
        s = sum(contagem.values())
        return {t: c / s for t, c in contagem.items()} if s else {}

    cima = collections.Counter(t for t in cima_t.ravel() if t)
    lado = collections.Counter()
    for _, tex in lados.values():
        lado.update(t for t in tex.ravel() if t)
    ys = [y for e in m["elementos"] for y in (e["from"][1], e["to"][1])] or [0.0]
    r = {"volume": fracoes(vol), "cima": fracoes(cima), "lados": fracoes(lado), "px3": sum(vol.values()), "altura": max(ys) - min(ys)}
    _MEDIDAS[nome] = r
    return r


# ======================================================================================================== os móveis e as variantes


def ordem_da_mobilia():
    """Os móveis na ordem do enum Mobilia.java (o id é o nome em minúsculas)."""
    with open(MOBILIA_JAVA, encoding="utf-8") as f:
        texto = f.read()
    corpo = texto[texto.index("public enum Mobilia {") + len("public enum Mobilia {"):]
    corpo = re.sub(r"//[^\n]*", "", corpo)
    corpo = re.sub(r"/\*.*?\*/", "", corpo, flags=re.S)
    corpo = corpo[:corpo.index(";")]
    return re.findall(r"\b([A-Z][A-Z0-9_]*)\s*\(", corpo)


def nomes_pt():
    d = _ler_json(os.path.join(ASSETS, "lang", "pt_br.json"))
    return {k.split(".")[-1]: v for k, v in d.items() if k.startswith("block.devilsden_decoracao.")}


def modelos_do_movel(mid):
    """{variante: [os modelos]} do estado inteiro virado ao norte (as duas partes do de dois blocos; a lista do que sorteia)."""
    estados = _ler_json(os.path.join(ASSETS, "blockstates", mid + ".json"))["variants"]
    por_variante = collections.defaultdict(list)
    for chave, alvo in estados.items():
        props = dict(p.split("=") for p in chave.split(","))
        if props.get("estado") != "inteiro" or props.get("facing") != "north":
            continue
        v = int(props.get("variante", 0))
        lista = alvo if isinstance(alvo, list) else [alvo]
        por_variante[v].extend(a["model"] for a in lista)
    # as variantes que o móvel não tem repetem os modelos da 0 (o gerador escreve as 16 chaves): contam só as de antes da última diferente
    zero = sorted(por_variante[0])
    ultima = max([v for v, ms in por_variante.items() if sorted(ms) != zero] or [0])
    return {v: por_variante[v] for v in range(ultima + 1)}


def notas_por_classe(modelos, classe_de):
    """A nota de cada classe (0,4 volume + 0,3 cima + 0,3 lados) na média dos modelos; as três medidas por classe; o volume médio (px³); e
    o volume de cada textura (a fração média, para o relatório)."""
    soma = {k: collections.Counter() for k in PESOS}
    texturas = collections.Counter()
    px3 = 0.0
    for nome in modelos:
        med = medidas(nome)
        px3 += med["px3"] / len(modelos)
        for k in PESOS:
            for tex, fr in med[k].items():
                soma[k][classe_de(tex)] += fr / len(modelos)
        for tex, fr in med["volume"].items():
            texturas[tex] += fr / len(modelos)
    nota = collections.Counter()
    for k, peso in PESOS.items():
        for c, fr in soma[k].items():
            nota[c] += peso * fr
    return nota, soma, px3, texturas


# ======================================================================================================== a classe → o Material
# os 16 do enum do núcleo (som/Material.java); a S0 não usa o METAL_AGUDO (o METAL de hoje, a pedra no tom 1,5): ele fica só na regra de antes
MATERIAIS = ("ACO_PESADO", "CHAPA", "GRADE", "METAL_MIUDO", "MADEIRA", "MADEIRA_LEVE", "MADEIRA_VELHA", "TECIDO", "CERAMICA", "VIDRO",
             "PLASTICO", "PAPEL", "BORRACHA", "ENTULHO", "SACO", "METAL_AGUDO")
DA_CLASSE = {"metal": "CHAPA", "grade": "GRADE", "madeira": "MADEIRA", "madeira_leve": "MADEIRA_LEVE", "tecido": "TECIDO",
             "plastico": "PLASTICO", "ceramica": "CERAMICA", "vidro": "VIDRO", "papel": "PAPEL", "borracha": "BORRACHA",
             "entulho": "ENTULHO", "saco": "SACO", "organico": "MADEIRA_LEVE"}
# o metal e a madeira de cada móvel (quando a conta dá metal ou madeira): o aço pesado (o maciço, o fundido, a máquina), a grade, o metal
# miúdo (o fino e o pequeno) e a madeira velha (a da igreja); o resto do metal é a CHAPA e o resto da madeira, a MADEIRA (PROPOSTA do agente)
ACO_PESADO = {"armario_de_armas", "cofre_arrombado", "fogao_industrial", "torno_mecanico", "prensa_excentrica", "motor_no_cavalete",
              "macaco_de_aviao", "moenda_de_cana", "balanca_decimal", "forno_de_padaria", "caldeirao_basculante"}
GRADE = {"grade_de_cela", "porta_de_cela"}
METAL_MIUDO = {"castical", "organizador_de_fila", "foco_cirurgico", "estante_de_partitura", "trilho_de_ganchos"}
MADEIRA_VELHA = {"banco_de_igreja", "altar", "ambao", "confessionario"}


# os AJUSTES do agente: onde a conta erra por um motivo conhecido, ou não tem certeza. "material": o do móvel (todas as variantes);
# "variantes": o de algumas; "duvida": a chave da DUVIDAS (o material é o padrão até o dono responder); "porque": o motivo, curto
AJUSTES = {
    # os eletrodomésticos: o gerador pintou a carcaça com o plastico_branco (o levantamento do som §2.3, o fogão)
    "freezer_horizontal": {"material": "CHAPA", "porque": "a carcaça de chapa esmaltada (o gerador a pintou com o plastico_branco)"},
    "geladeira_de_bebidas": {"material": "CHAPA", "porque": "a carcaça de chapa esmaltada (o gerador a pintou com o plastico_branco)"},
    "fogao": {"material": "CHAPA", "porque": "a carcaça de chapa esmaltada (o gerador a pintou com o plastico_branco)"},
    "geladeira": {"material": "CHAPA", "porque": "a carcaça de chapa esmaltada (o gerador a pintou com o plastico_branco)"},
    "maquina_de_lavar": {"material": "CHAPA", "porque": "a carcaça de chapa esmaltada (o gerador a pintou com o plastico_branco)"},
    "macaco_hidraulico": {"material": "ACO_PESADO", "porque": "o macaco é de aço fundido (o gerador o pintou com o plastico_vermelho)"},
    # o que está em cima varia com a variante; o móvel é a estrutura
    "gondola": {"material": "CHAPA", "porque": "a gôndola é a estante de chapa; os pacotes em cima mudam com a variante"},
    "prateleira_porta_pallet": {"material": "CHAPA", "porque": "a estante de aço; os pallets em cima mudam com a variante"},
    "carrinho_de_bagagem": {"material": "CHAPA", "porque": "o carrinho de chapa galvanizada; as malas em cima mudam com a variante"},
    "suporte_de_epr": {"material": "CHAPA", "porque": "o suporte de aço; os cilindros em cima mudam com a variante"},
    "carrinho_ambulante": {"material": "CHAPA", "variantes": {7: "PLASTICO", 8: "PLASTICO", 9: "PLASTICO"},
                           "porque": "o carrinho de chapa; o 7, o 8 e o 9 são a caixa de isopor no carrinho"},
    "central_de_radio": {"material": "CHAPA", "variantes": {3: "MADEIRA_LEVE", 4: "MADEIRA_LEVE"},
                         "porque": "a mesa de aço com os rádios; o 3 e o 4 são a caixa de compensado oliva"},
    "armario_de_provas": {"material": "CHAPA", "porque": "o armário de chapa com as portas de tela"},
    # a cama e a mesa: a dúvida das camas e a das mesas (o padrão é a armação e o tampo)
    "cama_hospitalar": {"material": "CHAPA", "duvida": "camas", "porque": "a armação de metal (o colchão é a dúvida)"},
    "cama_de_casal": {"material": "MADEIRA", "duvida": "camas", "porque": "a armação de madeira (o colchão é a dúvida)"},
    "cama_de_solteiro": {"material": "MADEIRA", "duvida": "camas", "porque": "a armação de madeira (o colchão é a dúvida)"},
    "beliche": {"material": "CHAPA", "duvida": "camas", "porque": "a armação de metal (o colchão é a dúvida)"},
    "maca": {"material": "CHAPA", "duvida": "camas", "porque": "a armação de metal (o colchão é a dúvida)"},
    "maca_de_exame": {"material": "CHAPA", "duvida": "camas", "porque": "a armação de metal (o estofado é a dúvida)"},
    "mesa_cirurgica": {"material": "CHAPA", "duvida": "camas", "porque": "a coluna e a base de metal (o colchonete é a dúvida)"},
    "mesa_de_escritorio": {"material": "MADEIRA", "duvida": "mesas",
                           "porque": "o tampo de madeira é o que se pisa e se bate; o pé de aço só dá o volume"},
    "mesa_de_baia": {"material": "MADEIRA", "duvida": "mesas", "porque": "o tampo e a estrutura; o pano da divisória é fino"},
    "mesa_de_restaurante": {"material": "MADEIRA", "porque": "a mesa de madeira; a toalha é fina"},
    "bancada_com_espelho": {"material": "MADEIRA", "porque": "a bancada de madeira com o tampo de fórmica"},
    "banco_de_vestiario": {"material": "MADEIRA", "porque": "as ripas pintadas do banco (a madeira do gerador); o pé de ferro é fino"},
    "tv_de_tubo": {"material": "PLASTICO", "duvida": "tv", "porque": "a carcaça (a tabela da pesquisa); a caixa de madeira é a dúvida"},
    # o nome manda: o vidro, o papel, a cortiça
    "balcao_de_vidro": {"material": "VIDRO", "porque": "o nome e o tampo: o vidro"},
    "box_de_banheiro": {"material": "VIDRO", "porque": "o box é o vidro (a tabela da pesquisa); a cerâmica é o piso dele"},
    "espelho_de_banheiro": {"material": "VIDRO", "porque": "o espelho é a frente: quebrar soa vidro"},
    "espelho_falso": {"material": "VIDRO", "porque": "o espelho falso é o vidro"},
    "livros_caidos": {"material": "PAPEL", "porque": "os livros (a capa dura pintada com o plástico)"},
    "quadro_de_investigacao": {"material": "MADEIRA_LEVE", "porque": "a cortiça"},
    "banca_de_caixotes": {"material": "MADEIRA_LEVE", "porque": "os caixotes de feira (as ripas leves)"},
    "torre_de_perfumes": {"material": "PLASTICO", "porque": "a torre de acrílico; os frascos são miúdos"},
    "persiana": {"material": "PLASTICO", "porque": "as lâminas (o vinil); o trilho de cima é fino"},
    "corrimao_de_parede": {"material": "PLASTICO", "variantes": {10: "METAL_MIUDO"},
                           "porque": "o corrimão de vinil; o 10 é só a barra de metal"},
    "forro_pendurado": {"material": "PAPEL", "variantes": {2: "METAL_MIUDO"},
                        "porque": "a placa de fibra; o 2 é o perfil de alumínio com o pedaço da placa"},
    "vaso_de_planta_seca": {"material": "ENTULHO", "porque": "o vaso de concreto; a planta seca é miúda"},
    "bebedouro_seco": {"material": "ENTULHO", "porque": "o pé de concreto é o corpo; a cuba de inox é pequena"},
    # o corpo de plástico e a roupa por cima
    "manequim": {"material": "PLASTICO", "porque": "o corpo do manequim (a tabela da pesquisa); a roupa é fina"},
    "manequim_desmontado": {"material": "PLASTICO", "variantes": {6: "METAL_MIUDO"},
                            "porque": "as peças do manequim (a roupa é fina); o 6 é só o pé de ferro"},
    "arara_de_roupas": {"material": "TECIDO", "porque": "as roupas penduradas são o que se vê e o que se bate; a arara é de tubo fino"},
    "roupas_no_chao": {"material": "TECIDO", "variantes": {0: "PLASTICO"}, "porque": "as roupas; o 0 são só os cabides"},
    "banco_de_baterias": {"material": "PLASTICO", "porque": "os elementos da bateria são o corpo; a estante é fina"},
    "posto_de_solda": {"material": "CHAPA", "variantes": {v: "PLASTICO" for v in range(6)},
                       "porque": "do 0 ao 5, a cortina de solda (as tiras de PVC); do 6 ao 12, a máquina e os cilindros"},
    "epi_de_prontidao": {"variantes": {0: "TECIDO", 1: "TECIDO", 3: "TECIDO", 4: "BORRACHA"},
                         "porque": "o equipamento de pano no cabide; o 2 é só o cabide de aço; o 4, as botas de borracha"},
    "epis_largados": {"variantes": {11: "TECIDO"}, "porque": "o 11, a botina e a luva de raspa (o couro)"},
    "objeto_perdido": {"variantes": {4: "TECIDO", 5: "TECIDO", 6: "TECIDO"}, "porque": "o 4, o 5 e o 6, o tênis (o pano por cima)"},
    "brinquedos_no_chao": {"material": "PLASTICO", "porque": "os brinquedos de plástico; o xilofone é pequeno"},
    "carrinho_de_bebe": {"material": "TECIDO", "porque": "o pano do carrinho; a armação é fina"},
    "mangueira_estendida": {"material": "TECIDO", "porque": "a mangueira de lona; o engate de latão é pequeno"},
    "forro_caido": {"material": "PAPEL", "porque": "as placas de fibra; o pó é o que caiu delas"},
    "balcao": {"material": "MADEIRA", "porque": "o balcão de madeira; o que está em cima muda com a variante"},
    "gangorra": {"material": "MADEIRA", "porque": "a tábua é o que se pisa; o pé de aço é pequeno"},
    "berco": {"material": "MADEIRA", "porque": "as grades de madeira; o lençol e o mosquiteiro são finos"},
    "expositor_de_paes": {"material": "MADEIRA", "porque": "o expositor de madeira com os cestos de vime"},
    "gaveta_no_chao": {"material": "MADEIRA", "variantes": {3: "CHAPA"}, "porque": "a gaveta de madeira; o 3 é a de aço"},
    "painel_de_palhetas": {"material": "CHAPA", "porque": "a caixa de chapa do painel; as palhetas são finas"},
    "bandeja_da_cela": {"material": "CHAPA", "porque": "a bandeja de inox; o que está em cima é miúdo"},
    "carrinho_de_assadeiras": {"material": "CHAPA", "porque": "o carrinho de inox; as assadeiras e as grelhas mudam com a variante"},
    "roupa_de_protecao_quimica": {"variantes": {4: "METAL_MIUDO"}, "porque": "o 4 é só o medidor no gancho"},
    "bandeirinhas": {"variantes": {v: "PAPEL" for v in (0, 1, 2, 3, 4, 5, 12, 13, 14, 15)},
                     "porque": "as bandeirinhas de papel de seda; o barbante sozinho (do 6 ao 11) é pano"},
    "monitor_de_voo": {"material": "PLASTICO", "variantes": {3: "METAL_MIUDO"},
                       "porque": "a carcaça do monitor (como a TV e o monitor hospitalar); o 3 é só o suporte"},
    "tv_no_suporte": {"variantes": {1: "METAL_MIUDO"}, "porque": "o 1 é só o suporte vazio"},
    "guarda_chuva": {"variantes": {7: "METAL_MIUDO"}, "porque": "o 7 é só a armação"},
    "guarda_sol": {"variantes": {5: "TECIDO", 6: "TECIDO", 7: "METAL_MIUDO"},
                   "porque": "o 5 e o 6, a lona fechada; o 7 é só o mastro e o pé"},
    "mancha_na_baia": {"material": "ENTULHO", "porque": "a mancha de óleo é o piso; o frasco é miúdo"},
    "velario": {"material": "METAL_MIUDO", "variantes": {3: "ENTULHO"},
                "porque": "o suporte de ferro fino; o 3 é só a cera escorrida no chão (como a mancha)"},
    # o metal fino e o maciço
    "suporte_de_soro": {"material": "METAL_MIUDO", "porque": "o pé e a haste finos (a tabela da pesquisa); a bolsa de soro é miúda"},
    "cadeira_de_rodas": {"material": "METAL_MIUDO", "porque": "a armação de tubo fino; o assento de lona e os pneus são finos"},
    "cadeira_de_fio": {"material": "METAL_MIUDO", "porque": "a armação de ferro fino; os fios de plástico são a trama"},
    "tripe_de_camera": {"material": "METAL_MIUDO", "porque": "as pernas de tubo fino"},
    "expositor_giratorio": {"material": "METAL_MIUDO", "porque": "o expositor de arame; os óculos e os pentes são miúdos"},
    "maquina_de_costura": {"material": "ACO_PESADO", "variantes": {4: "TECIDO"},
                           "porque": "a cabeça e o pé de ferro fundido; o 4 está coberto pela capa de pano"},
}

# as DÚVIDAS para o dono (a Q39 do plano): só o que a conta e o agente não decidem; o padrão vale até ele responder
DUVIDAS = {
    "camas": {"pergunta": "As camas (a de casal, a de solteiro, a hospitalar, o beliche), as macas e a mesa cirúrgica: soam a armação "
                          "(a madeira ou o metal, como a cama do Minecraft soa madeira) ou o colchão (o pano)?",
              "padrao": "a armação"},
    "mesas": {"pergunta": "A mesa de escritório e a mesa de baia: soam o tampo de madeira, não o pé de aço nem o pano da divisória?",
              "padrao": "o tampo (madeira)"},
    "couro": {"pergunta": "O couro e o estofado (o sofá, a poltrona, as cadeiras do diretor, do cabeleireiro e do dentista, a mala de couro "
                          "dos destroços e os coturnos): soam pano (o som da lã do jogo), já que o jogo não tem som de couro?",
              "padrao": "pano"},
    "tv": {"pergunta": "A TV de tubo: soa o plástico da carcaça ou a madeira do móvel dela?", "padrao": "o plástico"},
}
# os móveis da dúvida do couro (a conta já dá o pano; a dúvida é o som do couro)
COURO = ("sofa", "poltrona", "cadeira_de_diretor", "cadeira_de_cabeleireiro", "cadeira_de_dentista")
DUVIDAS["ceramica"] = {"pergunta": "A telha dos telhados e o azulejo do metrô: soam cerâmica (o som do vaso do jogo), não pedra como hoje?",
                       "padrao": "cerâmica"}


def materiais_do_nucleo():
    """Os materiais do enum som/Material.java do núcleo, na ordem (o MATERIAIS daqui tem de ser igual: o teste confere)."""
    with open(MATERIAL_JAVA, encoding="utf-8") as f:
        corpo = _sem_comentarios(f.read())
    corpo = corpo[corpo.index("enum Material {") + len("enum Material {"):]
    return tuple(re.findall(r"\b([A-Z][A-Z0-9_]*)\b", corpo[:corpo.index("}")]))


def material_da_conta(mid, classe):
    """O Material que a conta dá ao móvel pela classe vencedora (o metal e a madeira pelas listas do móvel)."""
    if classe in ("metal", "grade"):
        if mid in ACO_PESADO:
            return "ACO_PESADO"
        if mid in GRADE:
            return "GRADE"
        if mid in METAL_MIUDO:
            return "METAL_MIUDO"
    if classe == "madeira" and mid in MADEIRA_VELHA:
        return "MADEIRA_VELHA"
    return DA_CLASSE.get(classe)


def _machado():
    caminho = os.path.join(DECO, "resources", "data", "minecraft", "tags", "blocks", "mineable", "axe.json")
    return {v.split(":", 1)[1] for v in _ler_json(caminho)["values"] if v.startswith("devilsden_decoracao:")}


def decoracao():
    """A tabela da decoração: uma linha por móvel e por variante desenhada, na ordem do enum Mobilia."""
    pintores = _pintores()
    cache = {}

    def classe(t):
        if t not in cache:
            cache[t] = classe_da_textura(t, pintores)[0]
        return cache[t]

    nomes, machado, linhas = nomes_pt(), _machado(), []
    for java in ordem_da_mobilia():
        mid = java.lower()
        aj = AJUSTES.get(mid, {})
        for v, modelos in modelos_do_movel(mid).items():
            nota, soma, px3, texturas = notas_por_classe(modelos, classe)
            top = nota.most_common(2) + [("indefinido", 0.0)]
            (c1, n1), (c2, n2) = top[0], top[1]
            conta = material_da_conta(mid, c1) or ("MADEIRA" if mid in machado else "METAL_AGUDO")
            if v in aj.get("variantes", {}):
                material, origem = aj["variantes"][v], "agente"
            elif "material" in aj:
                material, origem = aj["material"], "agente"
            else:
                material, origem = conta, "conta"
            duvida = aj.get("duvida") or ("couro" if mid in COURO else "")
            if duvida:
                origem = "duvida"
            linhas.append({
                "mod": "decoracao", "bloco": mid, "java": java, "variante": str(v), "material": material, "origem": origem,
                "som_antes": "WOOD" if mid in machado else "METAL", "nome": nomes.get(mid, mid),
                "conta": f"{c1} {n1:.2f} · {c2} {n2:.2f}", "certa": n1 >= CERTEZA and n1 - n2 >= MARGEM,
                "porque": aj.get("porque", "") if origem != "conta" else "", "duvida": duvida, "px3": round(px3),
                "altura": f"{max(medidas(nome)['altura'] for nome in modelos):g}",
                "medidas": {k: dict(soma[k].most_common(3)) for k in PESOS}, "texturas": dict(texturas.most_common(4)),
            })
    return linhas


# ======================================================================================================== as Ruínas e o Carro
# o material pelo som de antes da S0 (o metal de antes, a pedra aguda, vira a CHAPA); o "fica" é o som de antes que já é o do material (o
# pacote 2 não trocou o .sound(...), só pôs o bloco na tag do material)
SOM_PARA_MATERIAL = {"METAL": "CHAPA", "WOOD": "MADEIRA", "WOOL": "TECIDO", "STONE": "ENTULHO", "GRAVEL": "ENTULHO", "SAND": "ENTULHO",
                     "GLASS": "VIDRO", "CHAIN": "GRADE", "LANTERN": "METAL_MIUDO", "NETHERITE_BLOCK": "ACO_PESADO", "GRASS": "PAPEL"}
FICA = {("STONE", "ENTULHO"), ("GRAVEL", "ENTULHO"), ("SAND", "ENTULHO"), ("WOOD", "MADEIRA"), ("WOOL", "TECIDO"), ("GLASS", "VIDRO"),
        ("CHAIN", "GRADE"), ("LANTERN", "METAL_MIUDO"), ("NETHERITE_BLOCK", "ACO_PESADO")}


def _pesado(*ids):
    return {i: ("ACO_PESADO", "o aço maciço ou fundido") for i in ids}


# o bloco de fora cujo material não é o do som de antes: (o material, o porquê), ou (o nome da propriedade, {o valor: o material}, o porquê)
FORA = {
    # a borracha e o plástico que hoje soam lã ou madeira (o levantamento do som §2.2)
    "pneus": ("BORRACHA", "os pneus empilhados"), "pneu_gigante": ("BORRACHA", "o pneu"), "pneu_placa": ("BORRACHA", "o pneu-placa"),
    "toco_de_cabo": ("BORRACHA", "a capa de borracha do cabo"), "trecho_de_correia": ("BORRACHA", "a correia de borracha é o que se pisa"),
    "cone": ("PLASTICO", "o cone"), "cones_empilhados": ("PLASTICO", "os cones"),
    "contentor_ibc": ("PLASTICO", "o auxiliar plastico() dava madeira"), "bombona": ("PLASTICO", "o auxiliar plastico() dava madeira"),
    "cadeira_de_plastico": ("PLASTICO", "o auxiliar plastico() dava madeira"),
    "cacamba_de_lixo": ("PLASTICO", "a caçamba plástica de 1.000 L"), "manta_de_pead": ("PLASTICO", "a manta de PEAD"),
    "giroflex": ("PLASTICO", "a cúpula do giroflex"), "orelhao": ("PLASTICO", "a concha de fibra do orelhão"),
    "cartaz_colado": ("PAPEL", "o cartaz de papel"), "pipa_presa": ("PAPEL", "a pipa de papel de seda"),
    "radio_de_campanha": ("CHAPA", "a caixa do rádio (o auxiliar miudo() dava lã)"),
    "pallet": ("MADEIRA_LEVE", "as ripas leves do pallet"),
    "peca_da_cancela": ("CHAPA", "os pedaços do braço da cancela (o material dela; hoje sem som, a pedra do padrão)"),
    # a cerâmica que hoje soa pedra (a dúvida da cerâmica) e a porcelana
    "azulejo": ("CERAMICA", "o azulejo (hoje soa pedra, como a terracota do jogo)"),
    "telha": ("CERAMICA", "a telha de barro"), "escada_de_telha": ("CERAMICA", "a telha de barro"),
    "laje_de_telha": ("CERAMICA", "a telha de barro"), "isolador_do_poste": ("CERAMICA", "o isolador de porcelana"),
    "porta_giratoria": ("VIDRO", "os vidros da porta giratória"),
    # a grade e o metal miúdo
    "gaiola_de_botijoes": ("GRADE", "a gaiola de tela"), "lixeira_de_grade": ("GRADE", "a lixeira de grade"),
    "portao_sanfonado": ("GRADE", "o portão pantográfico"), "grade_enferrujada": ("GRADE", "a grade"),
    "fita_de_pregos": ("METAL_MIUDO", "os pregos"), "luz_de_pista": ("METAL_MIUDO", "a luminária pequena"),
    "vergalhao": ("METAL_MIUDO", "as barras finas"), "bicicletario": ("METAL_MIUDO", "o arco de tubo"),
    "peca_de_bicicleta": ("METAL_MIUDO", "a roda, o selim, o quadro fino"),
    # o aço pesado
    **_pesado("viga_de_metal", "trilho", "trilho_na_curva", "trilho_solto", "para_choque", "terceiro_trilho", "ourico", "bobina_de_aco",
              "moitao", "bomba_centrifuga", "volante_do_britador", "hidrante_de_coluna", "coluna_do_coreto", "caixa_eletronico",
              "gavetas_do_cofre", "tombador_de_caminhao", "valvula_de_volante", "cacamba_de_escavadeira", "dentes_soltos",
              "gerador_de_campanha", "desencarcerador"),
    # o Carro: o veículo é um bloco só (a carroceria); os miúdos pelo material
    "carro": ("CHAPA", "a carroceria (a tabela da pesquisa); o veículo inteiro é um bloco só"),
    "parte_do_carro": ("CHAPA", "a colisão invisível do veículo, o mesmo material do carro"),
    "mala_de_bordo": ("PLASTICO", "a mala rígida"), "mala_grande": ("PLASTICO", "a mala rígida"),
    "mala_de_bordo_rachada": ("PLASTICO", "a mala rígida"), "mala_grande_rachada": ("PLASTICO", "a mala rígida"),
    "luminoso_de_taxi": ("PLASTICO", "o luminoso de acrílico"), "caixa_de_isopor": ("PLASTICO", "o isopor"),
    "cedulas": ("PAPEL", "as notas de papel"),
    # o material no estado (o getSoundType(BlockState) do pacote 2)
    "fardo_de_reciclavel": ("materia", {0: "PAPEL", 1: "PLASTICO", 2: "CHAPA", 3: "SACO", 4: "CHAPA"},
                            "o fardo de papelão, de PET, de lata, de filme e de sucata (lab/r4_obras.py, FARDO)"),
    "escada_prolongavel": ("material", {0: "CHAPA", 1: "MADEIRA"}, "a escada de alumínio e a de madeira (lab/r4_cidade.py, escada)"),
    "tabela_de_basquete": ("material", {0: "MADEIRA_LEVE", 1: "PLASTICO", 2: "CHAPA"},
                           "a tabela de compensado, de acrílico e de chapa (lab/r4_cidade.py, TABELA_MAT)"),
    "tapume": ("material", {0: "MADEIRA_LEVE", 1: "CHAPA", 2: "MADEIRA_LEVE"},
               "o compensado, o zinco e o compensado pintado (Obras3R.materialDoTapume)"),
    "pilarete": ("forma", {**{f: "CHAPA" for f in range(5)}, **{f: "ENTULHO" for f in range(5, 10)}},
                 "o pilarete de aço (formas 0 a 4) e o frade de concreto (5 a 9; lab/r4_obras.py)"),
    "tampa_de_bueiro": ("forma", {0: "ACO_PESADO", 1: "GRADE", 2: "ENTULHO"},
                        "a tampa de ferro fundido, a grelha e a de concreto (BlocosDaRua2R, o comentário da tampa)"),
    "calco_de_roda": ("cor", {0: "MADEIRA", 1: "PLASTICO", 2: "BORRACHA", 3: "PLASTICO"},
                      "o calço de madeira, o amarelo, o de borracha e o laranja (lab/gera_miudos_4c.py)"),
}
FORA_DUVIDA = {"azulejo": "ceramica", "telha": "ceramica", "escada_de_telha": "ceramica", "laje_de_telha": "ceramica",
               "mala": "couro", "coturnos": "couro"}

# o SOM DE ANTES da S0 dos blocos cujo Java hoje declara o material (o .sound(SonsDosMateriais.tipo(Material.X))) ou o material no estado (o
# SomDoEstado): o pacote 2 trocou o som deles, e a tabela guarda o de antes (a coluna som_hoje do pacote 1, a2e14a33, 20/11/2026) para a conta
# do que mudou. Sem linha aqui, o de antes era o METAL (a pedra no tom 1,5). O bloco novo que já nasce com o material entra aqui só se o som
# de antes não era o METAL.
ANTES = {bid: som for som, ids in {
    "GRASS": ("fardo_de_reciclavel",),
    "STONE": ("tampa_de_bueiro", "azulejo", "telha", "escada_de_telha", "laje_de_telha", "peca_da_cancela"),
    "WOOD": ("cacamba_de_lixo", "contentor_ibc", "bombona", "cadeira_de_plastico", "pallet", "tapume", "pneu_placa"),
    "WOOL": ("cones_empilhados", "pipa_presa", "toco_de_cabo", "pneu_gigante", "cone", "cartaz_colado", "manta_de_pead", "radio_de_campanha",
             "pneus", "mala_de_bordo", "mala_grande", "cedulas", "luminoso_de_taxi", "caixa_de_isopor", "calco_de_roda", "mala_de_bordo_rachada",
             "mala_grande_rachada"),
}.items() for bid in ids}


def _fecha(texto, i):
    """O índice do ')' que fecha o '(' aberto logo antes de i (as aspas puladas)."""
    n, j = 1, i
    while j < len(texto):
        c = texto[j]
        if c == '"':
            j = texto.index('"', j + 1)
        elif c == "(":
            n += 1
        elif c == ")":
            n -= 1
            if n == 0:
                return j
        j += 1
    raise ValueError("parêntese sem par")


def _sem_comentarios(texto):
    texto = re.sub(r"/\*.*?\*/", lambda m: " " * len(m.group(0)), texto, flags=re.S)
    return re.sub(r"//[^\n]*", lambda m: " " * len(m.group(0)), texto)


_METODOS = {}


def _metodos(arquivo):
    """Os métodos de uma classe Java: {o nome: o corpo} (o primeiro de cada nome)."""
    if arquivo not in _METODOS:
        with open(arquivo, encoding="utf-8") as f:
            texto = _sem_comentarios(f.read())
        corpos = {}
        for m in re.finditer(r"\b(\w+)\s*\([^()]*\)\s*(?:throws [\w, .]+)?\{", texto):
            if m.group(1) in ("if", "for", "while", "switch", "catch", "synchronized"):
                continue
            ini, n, j = m.end(), 1, m.end()
            while n:
                n += {"{": 1, "}": -1}.get(texto[j], 0)
                j += 1
            corpos.setdefault(m.group(1), texto[ini:j])
        _METODOS[arquivo] = corpos
    return _METODOS[arquivo]


def _classes(raiz):
    return {os.path.basename(a)[:-5]: a for a in glob.glob(os.path.join(raiz, "**", "*.java"), recursive=True)}


# o que o Java de um bloco das Ruínas ou do Carro declara (a S0, o pacote 2): o SoundType do jogo (o .sound(SoundType.X), ou o SoundType.X
# passado ao auxiliar), o material do núcleo (o SonsDosMateriais.tipo(Material.X)) ou o material no estado (o SomDoEstado.de(PROP, ...))
_DECLARA = re.compile(r"\.sound\(SoundType\.(\w+)\)|SonsDosMateriais\.tipo\(Material\.(\w+)\)|\bSoundType\.([A-Z_]+)\b")
_ESTADO = re.compile(r"SomDoEstado\.de\(\s*([\w.]+)\s*,((?:\s*Material\.\w+\s*,?)+)\)")


def _declaracao(expr, arquivo, classes, vistos=()):
    """O som que o Java declara na expressão: ("som", o SoundType do jogo), ("material", o material do núcleo) ou ("estado", o campo Java da
    propriedade, [o material de cada valor]). A 1ª declaração da expressão, ou a do auxiliar que ela chama (o desta classe ou o
    Classe.metodo de outra); None: nenhuma (a pedra, o padrão do jogo)."""
    e = _ESTADO.search(expr)
    if e:
        return ("estado", e.group(1).split(".")[-1], tuple(re.findall(r"Material\.(\w+)", e.group(2))))
    m = _DECLARA.search(expr)
    if m:
        return ("material", m.group(2)) if m.group(2) else ("som", m.group(1) or m.group(3))
    for c in re.finditer(r"\b(?:(\w+)\.)?(\w+)\s*\(", expr):
        dono, metodo = c.group(1), c.group(2)
        alvo = classes.get(dono) if dono else arquivo
        if not alvo or (alvo, metodo) in vistos or metodo.startswith("registrar"):
            continue
        corpo = _metodos(alvo).get(metodo)
        if corpo:
            r = _declaracao(corpo, alvo, classes, vistos + ((alvo, metodo),))
            if r:
                return r
    return None


def blocos_de_fora():
    """Os blocos registrados nos Blocos*.java das Ruínas e no BlocosCarros: (o mod, o arquivo, o campo Java, o id, o que o Java declara)."""
    saida = []
    for mod, raiz, arquivos in (("ruinas", RUINAS_JAVA, sorted(glob.glob(os.path.join(RUINAS_JAVA, "Blocos*.java")))),
                                ("carros", os.path.dirname(CARROS_JAVA), [CARROS_JAVA])):
        classes = _classes(raiz)
        for arquivo in arquivos:
            with open(arquivo, encoding="utf-8") as f:
                texto = _sem_comentarios(f.read())
            for m in re.finditer(r"public static final [\w.<>]+\s+(\w+)\s*=\s*(registrar\w*|Registry\.register)\(", texto):
                expr = texto[m.end():_fecha(texto, m.end())]
                if m.group(2) == "Registry.register" and not expr.lstrip().startswith("BuiltInRegistries.BLOCK,"):
                    continue
                ident = re.search(r'"(\w+)"', expr)
                if ident:
                    saida.append((mod, os.path.basename(arquivo)[:-5], m.group(1), ident.group(1),
                                  _declaracao(expr, arquivo, classes) or ("som", "STONE")))
    return saida


def fora():
    """A tabela das Ruínas e do Carro: uma linha por bloco (e por valor do estado, no que tem o material no estado). O som de antes é o do
    Java quando ele segue no SoundType do jogo (o "fica"); quando o Java já declara o material (o pacote 2), é o da tabela ANTES."""
    linhas = []
    for mod, arquivo, java, bid, decl in blocos_de_fora():
        som = decl[1] if decl[0] == "som" else ANTES.get(bid, "METAL")
        base = {"mod": mod, "bloco": bid, "java": f"{arquivo}.{java}", "som_antes": som, "nome": "", "conta": "", "certa": True, "altura": "",
                "duvida": FORA_DUVIDA.get(bid, ""), "px3": 0, "medidas": {}, "texturas": {}, "declara": decl}
        regra = FORA.get(bid)
        if regra and len(regra) == 3:
            prop, valores, porque = regra
            for valor, material in sorted(valores.items()):
                linhas.append({**base, "variante": f"{prop}={valor}", "material": material, "origem": "estado", "porque": porque})
            continue
        material, porque = regra if regra else (SOM_PARA_MATERIAL.get(som, "ENTULHO"), "")
        if (som, material) in FICA:
            origem = "fica"
        else:
            origem = "muda"
            porque = porque or ("o metal de antes (a pedra no tom 1,5) vira a chapa" if som == "METAL" else f"o {som} de antes")
        if base["duvida"]:
            origem = "duvida"
        linhas.append({**base, "variante": "", "material": material, "origem": origem, "porque": porque})
    return linhas


# ======================================================================================================== as saídas
COLUNAS = ("mod", "bloco", "java", "variante", "material", "origem", "som_antes", "nome", "altura", "conta", "duvida", "porque")
# a camada fina no chão (a papelada, os cacos, o lixo): o modelo com até 2 px de altura (do pé ao alto; o "na laje" desce para dentro da laje,
# a altura não muda); o pacote 2 escolhe as que vão para a tag minecraft:combination_step_sound_blocks (a camada soa junto com o piso)
CAMADA_PX = 2.0
CABECALHO = ("# lab/materiais_da_decoracao.tsv: o material de cada bloco para o som (a Alpha, a S0; gerado pelo "
             "lab/materiais_da_decoracao.py: não editar à mão; som_antes é o som de antes da S0)")


def tabela():
    return decoracao() + fora()


def tsv(linhas):
    saida = [CABECALHO, "\t".join(COLUNAS)]
    for li in linhas:
        saida.append("\t".join(str(li[c]) for c in COLUNAS))
    return "\n".join(saida) + "\n"


def por_movel(linhas):
    """{o enum: [o material de cada variante]} da decoração, na ordem do enum."""
    saida = collections.OrderedDict()
    for li in linhas:
        if li["mod"] == "decoracao":
            saida.setdefault(li["java"], []).append(li["material"])
    return saida


def bloco_java(linhas):
    """As linhas do static do MateriaisDaMobilia: o material de cada móvel (DO_MOVEL, o mais comum das variantes; no empate, o da 0) e o de
    cada variante dos que mudam de material com a variante (DAS_VARIANTES, a lista inteira)."""
    moveis = por_movel(linhas)
    dentro = [f"\t\t// ---- a tabela gerada pela S0 (o lab/materiais_da_decoracao.py --grava), daqui até o fim do static: não editar à mão ----",
              f"\t\t// {len(moveis)} móveis; o material de cada um e, nos {sum(1 for ms in moveis.values() if len(set(ms)) > 1)} que mudam "
              f"de material com a variante, o de cada variante"]
    variando = []
    for java, ms in moveis.items():
        contagem = collections.Counter(ms)
        do_movel = max(contagem, key=lambda m: (contagem[m], m == ms[0]))
        dentro.append(f"\t\tDO_MOVEL.put(Mobilia.{java}, Material.{do_movel});")
        if len(set(ms)) > 1:
            variando.append(f"\t\tDAS_VARIANTES.put(Mobilia.{java}, new Material[] {{" + ", ".join(f"Material.{m}" for m in ms) + "});")
    return dentro + variando


MARCA = "// ---- a tabela gerada pela S0"


def gravar_java(caminho, linhas):
    """Escreve o bloco no MateriaisDaMobilia.java: da linha da MARCA até o fecho do static (a linha "\\t}"). Devolve se mudou."""
    with open(caminho, encoding="utf-8") as f:
        texto = f.read()
    partes = texto.split("\n")
    ini = next(i for i, li in enumerate(partes) if li.strip().startswith(MARCA))
    fim = next(i for i in range(ini + 1, len(partes)) if partes[i] == "\t}")
    novo = "\n".join(partes[:ini] + bloco_java(linhas) + partes[fim:])
    if novo != texto:
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            f.write(novo)
        return True
    return False


def ler_java(caminho):
    """O que o MateriaisDaMobilia.java tem gravado: ({o enum: o material}, {o enum: [o material de cada variante]})."""
    with open(caminho, encoding="utf-8") as f:
        texto = f.read()
    do_movel = dict(re.findall(r"DO_MOVEL\.put\(Mobilia\.(\w+), Material\.(\w+)\);", texto))
    variantes = {m: re.findall(r"Material\.(\w+)", lista)
                 for m, lista in re.findall(r"DAS_VARIANTES\.put\(Mobilia\.(\w+), new Material\[\] \{([^}]*)\}\);", texto)}
    return do_movel, variantes


# ======================================================================================================== o Java das Ruínas e do Carro
def _propriedades():
    """O nome no estado de cada IntegerProperty das Ruínas e do Carros (o campo Java: o "material", a "forma", a "cor")."""
    nomes = {}
    for raiz in (RUINAS_JAVA, os.path.dirname(CARROS_JAVA)):
        for arquivo in glob.glob(os.path.join(raiz, "**", "*.java"), recursive=True):
            with open(arquivo, encoding="utf-8") as f:
                for campo, nome in re.findall(r"(\w+)\s*=\s*IntegerProperty\.create\(\s*\"(\w+)\"", f.read()):
                    nomes.setdefault(campo, nome)
    return nomes


def conferir_java(linhas):
    """O que o Java das Ruínas e do Carro declara contra a tabela (vazio: em dia). O "fica" segue no SoundType do jogo que já é o do material
    (a tabela FICA); o "muda" declara o material (o SonsDosMateriais.tipo); o "estado", o SomDoEstado com um material por valor; nenhum
    bloco no METAL de antes."""
    props, problemas, blocos = _propriedades(), [], collections.OrderedDict()
    for li in linhas:
        if li["mod"] != "decoracao":
            blocos.setdefault((li["mod"], li["bloco"]), []).append(li)
    for (mod, bid), ls in blocos.items():
        decl = ls[0]["declara"]
        if decl[0] == "estado":
            achado = [(f"{props.get(decl[1], decl[1])}={v}", m) for v, m in enumerate(decl[2])]
            esperado = [(li["variante"], li["material"]) for li in ls]
            if achado != esperado:
                problemas.append(f"{mod}:{bid}: o SomDoEstado do Java {achado} e a tabela {esperado}")
        elif len(ls) != 1 or ls[0]["variante"]:
            problemas.append(f"{mod}:{bid}: a tabela tem o material no estado e o Java não tem o SomDoEstado ({decl})")
        elif decl[0] == "material":
            if decl[1] != ls[0]["material"]:
                problemas.append(f"{mod}:{bid}: o Java declara {decl[1]} e a tabela diz {ls[0]['material']}")
        elif (decl[1], ls[0]["material"]) not in FICA:
            problemas.append(f"{mod}:{bid}: o Java soa {decl[1]} (o do jogo) e a tabela diz {ls[0]['material']}")
    return problemas


# ======================================================================================================== as tags
RECURSOS = {mod: os.path.join(RAIZ, "mods", mod, "src", "main", "resources") for mod in ("decoracao", "ruinas", "carros")}
TAG_DO_SOM = os.path.join("data", "devilsden_nucleo", "tags", "blocks", "som")
TAG_DO_PASSO = os.path.join("data", "minecraft", "tags", "blocks", "combination_step_sound_blocks.json")
# as camadas finas das Ruínas que vão para a tag do passo (a altura delas não sai dos modelos daqui): a manta do aterro, o lixo do acampamento,
# a rede de camuflagem e os miúdos do pátio, de 1 a 2 px no chão. A tinta no chão (a pintura, a vaga, a faixa) fica de fora: é o próprio piso.
CAMADAS_DE_FORA = {
    "manta_de_pead": "a manta de PEAD do aterro, 1 px sobre a terra",
    "lixo_de_acampamento": "o lixo do acampamento, 2 px no chão",
    "rede_de_camuflagem": "a rede de camuflagem largada, 2 px no chão",
    "miudos_do_patio": "os miúdos do pátio, 1 px no chão",
}


def _ident(li):
    return f"devilsden_{li['mod']}:{li['bloco']}"


def tags(linhas):
    """{o mod: {o arquivo da tag (o material em minúsculas): [os blocos]}}: todo bloco na tag do material dele; o que muda de material com a
    variante ou o estado, na de cada material que pode ter. Os blocos em ordem alfabética."""
    saida = {mod: collections.defaultdict(set) for mod in RECURSOS}
    for li in linhas:
        saida[li["mod"]][li["material"].lower()].add(_ident(li))
    return {mod: {m: sorted(ids) for m, ids in sorted(d.items())} for mod, d in saida.items()}


def tag_do_passo(linhas):
    """{o mod: [os blocos]} da tag minecraft:combination_step_sound_blocks: as camadas finas da decoração (a variante 0 de até CAMADA_PX de
    altura, menos as de entulho, que são o próprio piso) e as CAMADAS_DE_FORA."""
    finas = set(camadas(linhas))
    saida = {mod: [] for mod in RECURSOS}
    for li in linhas:
        if li["mod"] == "decoracao" and li["variante"] == "0" and li["bloco"] in finas and li["material"] != "ENTULHO":
            saida["decoracao"].append(_ident(li))
        elif li["mod"] != "decoracao" and li["bloco"] in CAMADAS_DE_FORA and _ident(li) not in saida[li["mod"]]:
            saida[li["mod"]].append(_ident(li))
    return {mod: sorted(ids) for mod, ids in saida.items() if ids}


def json_da_tag(valores):
    return json.dumps({"replace": False, "values": valores}, indent=2, ensure_ascii=False) + "\n"


def arquivos_das_tags(linhas):
    """{o caminho: o texto} de todas as tags que a S0 escreve."""
    saida = {}
    for mod, porm in tags(linhas).items():
        for m, ids in porm.items():
            saida[os.path.join(RECURSOS[mod], TAG_DO_SOM, m + ".json")] = json_da_tag(ids)
    for mod, ids in tag_do_passo(linhas).items():
        saida[os.path.join(RECURSOS[mod], TAG_DO_PASSO)] = json_da_tag(ids)
    return saida


def _tags_no_disco():
    achadas = set()
    for mod, rec in RECURSOS.items():
        achadas.update(glob.glob(os.path.join(rec, TAG_DO_SOM, "*.json")))
        if os.path.exists(os.path.join(rec, TAG_DO_PASSO)):
            achadas.add(os.path.join(rec, TAG_DO_PASSO))
    return achadas


def gravar_tags(linhas):
    """Escreve as tags (e apaga a tag som/* de material que o mod não tem mais). Devolve os caminhos que mudaram."""
    novas, mudaram = arquivos_das_tags(linhas), []
    for caminho in sorted(_tags_no_disco() - set(novas)):
        os.remove(caminho)
        mudaram.append(caminho)
    for caminho, texto in novas.items():
        if not os.path.exists(caminho) or open(caminho, encoding="utf-8").read() != texto:
            os.makedirs(os.path.dirname(caminho), exist_ok=True)
            with open(caminho, "w", encoding="utf-8", newline="\n") as f:
                f.write(texto)
            mudaram.append(caminho)
    return mudaram


def conferir_tags(linhas):
    """As tags no disco contra as da tabela (vazio: em dia)."""
    novas, problemas = arquivos_das_tags(linhas), []
    for caminho in sorted(_tags_no_disco() - set(novas)):
        problemas.append(f"a tag que sobra: {os.path.relpath(caminho, RAIZ)}")
    for caminho, texto in novas.items():
        if not os.path.exists(caminho) or open(caminho, encoding="utf-8").read() != texto:
            problemas.append(f"a tag fora de dia: {os.path.relpath(caminho, RAIZ)}")
    return problemas


def contagem(linhas, mod=None):
    """Os blocos por material (cada bloco uma vez, pelo material da variante 0 ou do 1º estado), e as variantes por material."""
    blocos, variantes, vistos = collections.Counter(), collections.Counter(), set()
    for li in linhas:
        if mod and li["mod"] != mod:
            continue
        variantes[li["material"]] += 1
        if (li["mod"], li["bloco"]) not in vistos:
            vistos.add((li["mod"], li["bloco"]))
            blocos[li["material"]] += 1
    return blocos, variantes


METAIS = {"ACO_PESADO", "CHAPA", "GRADE", "METAL_MIUDO", "METAL_AGUDO"}
MADEIRAS = {"MADEIRA", "MADEIRA_LEVE", "MADEIRA_VELHA"}


def trocam_de_familia(linhas):
    """Os móveis (a variante 0) que hoje soam o metal e não são metal, ou soam a madeira e não são madeira: os que "soam errado" do
    levantamento do som (§2.3, 154 pela estimativa de lá)."""
    return [li["bloco"] for li in linhas if li["mod"] == "decoracao" and li["variante"] == "0"
            and ((li["som_antes"] == "METAL" and li["material"] not in METAIS) or (li["som_antes"] == "WOOD" and li["material"] not in MADEIRAS))]


def camadas(linhas):
    """Os móveis cujo modelo (a variante 0) não passa de CAMADA_PX de altura: as camadas finas no chão."""
    return [li["bloco"] for li in linhas if li["mod"] == "decoracao" and li["variante"] == "0" and float(li["altura"]) <= CAMADA_PX]


def incertas(linhas):
    """As variantes em que a conta não tem certeza e ninguém decidiu (nem o ajuste, nem a dúvida): têm de ser zero."""
    return [li for li in linhas if li["mod"] == "decoracao" and not li["certa"] and li["origem"] == "conta"]


def lista_das_duvidas(linhas):
    """As dúvidas para o dono, com os blocos de cada uma."""
    saida = []
    for chave, d in DUVIDAS.items():
        blocos = []
        for li in linhas:
            if li["duvida"] == chave and li["bloco"] not in blocos:
                blocos.append(li["bloco"])
        saida.append((chave, d["pergunta"], d["padrao"], blocos))
    return saida


def resumo(linhas):
    dec = [li for li in linhas if li["mod"] == "decoracao"]
    moveis = por_movel(linhas)
    print(f"a decoração: {len(moveis)} móveis, {len(dec)} variantes; {sum(1 for ms in moveis.values() if len(set(ms)) > 1)} mudam de "
          f"material com a variante")
    origem = collections.Counter(li["origem"] for li in dec)
    print("  a origem (variantes): " + ", ".join(f"{k} {v}" for k, v in origem.most_common()))
    b, v = contagem(linhas, "decoracao")
    print("  os móveis por material (a variante 0): " + ", ".join(f"{k} {n}" for k, n in b.most_common()))
    print(f"  trocam de família (o metal de antes que não é metal, a madeira de antes que não é madeira; a variante 0): "
          f"{len(trocam_de_familia(linhas))} de {len(moveis)}")
    for mod in ("ruinas", "carros"):
        b, _ = contagem(linhas, mod)
        o = collections.Counter(li["origem"] for li in linhas if li["mod"] == mod)
        print(f"{mod}: {sum(b.values())} blocos; " + ", ".join(f"{k} {n}" for k, n in b.most_common()) + " | " +
              ", ".join(f"{k} {n}" for k, n in o.most_common()))
    sem = incertas(linhas)
    print(f"incertas sem decisão: {len(sem)}" + ("" if not sem else " → " + ", ".join(f"{li['bloco']}:{li['variante']}" for li in sem)))
    print(f"as camadas finas (até {CAMADA_PX:g} px, a variante 0): {len(camadas(linhas))}")
    print(f"as dúvidas para o dono: {len(DUVIDAS)}")


def relatorio(linhas):
    for li in linhas:
        if li["mod"] != "decoracao":
            continue
        med = " | ".join(f"{k}: " + " ".join(f"{c} {f:.2f}" for c, f in li["medidas"][k].items()) for k in PESOS)
        tex = " ".join(f"{t} {f:.2f}" for t, f in li["texturas"].items())
        print(f"{li['bloco']}:{li['variante']} → {li['material']} ({li['origem']}) px³ {li['px3']} | {med} | {tex}")


def main(argv):
    linhas = tabela()
    if "--relatorio" in argv:
        relatorio(linhas)
        return 0
    if "--camadas" in argv:
        print(" ".join(camadas(linhas)))
        return 0
    if "--duvidas" in argv:
        for chave, pergunta, padrao, blocos in lista_das_duvidas(linhas):
            print(f"- [{chave}] {pergunta} (o padrão: {padrao}) — {', '.join(blocos)}")
        return 0
    if "--java" in argv:
        print("\n".join(bloco_java(linhas)))
        return 0
    if "--grava" in argv:
        mudou = gravar_java(MATERIAIS_JAVA, linhas)
        print(("gravado: " if mudou else "já estava em dia: ") + MATERIAIS_JAVA)
        mudaram = gravar_tags(linhas)
        print(f"as tags: {len(arquivos_das_tags(linhas))}, " + (f"{len(mudaram)} escritas ou apagadas" if mudaram else "já em dia"))
        return 0
    if "--conferir" in argv:
        ok = True
        with open(TSV, encoding="utf-8") as f:
            if f.read() != tsv(linhas):
                print("o .tsv não está em dia: rode python lab/materiais_da_decoracao.py")
                ok = False
        do_movel, variantes = ler_java(MATERIAIS_JAVA)
        if not do_movel:
            print("o MateriaisDaMobilia.java ainda não tem a tabela (o pacote 2 grava: --grava)")
            ok = False
        elif (do_movel, variantes) != _esperado(linhas):
            print("o MateriaisDaMobilia.java não é o da tabela: rode --grava")
            ok = False
        for problema in conferir_java(linhas) + conferir_tags(linhas):
            print(problema)
            ok = False
        print("em dia" if ok else "fora de dia")
        return 0 if ok else 1
    with open(TSV, "w", encoding="utf-8", newline="\n") as f:
        f.write(tsv(linhas))
    resumo(linhas)
    java = conferir_java(linhas)
    print(f"o Java das Ruínas e do Carro: {'em dia' if not java else str(len(java)) + ' fora da tabela (--conferir)'}")
    print(f"escrito: {TSV}")
    return 1 if incertas(linhas) else 0


def _esperado(linhas):
    do_movel, variantes = {}, {}
    for li in bloco_java(linhas):
        m = re.match(r"\t\tDO_MOVEL\.put\(Mobilia\.(\w+), Material\.(\w+)\);", li)
        if m:
            do_movel[m.group(1)] = m.group(2)
        m = re.match(r"\t\tDAS_VARIANTES\.put\(Mobilia\.(\w+), new Material\[\] \{(.*)\}\);", li)
        if m:
            variantes[m.group(1)] = re.findall(r"Material\.(\w+)", m.group(2))
    return do_movel, variantes


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
