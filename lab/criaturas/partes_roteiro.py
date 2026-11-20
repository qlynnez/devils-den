# -*- coding: utf-8 -*-
# -*- coding: utf-8 -*-
"""Os ROTEIROS da V2-p2 (alpha-v2 e alpha-v2-custo), a partir do despejo do PartesDaCriaturaTest e dos 12 pares escolhidos:

    python lab/criaturas/partes_roteiro.py <arvores_v2p2.json> <a-b,a-b,... (12 pares)> mods/dev/roteiros/alpha-v2.txt

Os pares são índices da prancha do lab (os 6 de silhueta mais parecida que o partes_prancha.py diz e 6 ao acaso); a ordem dá as condições:
3 pela lua, 3 pela tocha, 3 queimando, 3 contra o céu. O alpha-v2-custo.txt sai ao lado.
"""
import json
import sys

DUMP, PARES, SAIDA = sys.argv[1], sys.argv[2], sys.argv[3]
dados = json.load(open(DUMP, encoding="utf-8"))["criaturas"]
pares = [tuple(int(x) for x in p.split("-")) for p in PARES.split(",")]
assert len(pares) == 12, "12 pares"
CONDICOES = ["lua"] * 3 + ["tocha"] * 3 + ["fogo"] * 3 + ["ceu"] * 3
CRIATURA = "devilsden_criaturas:criatura"


def summon(i, dx, dy, dz, yaw):
    c = dados[i]
    volta = f",volta:{c['snbt']}" if c["volta"] else ""
    return (f"comando execute at @e[type=marker,tag=v2p,limit=1] run summon {CRIATURA} ~{dx} ~{dy} ~{dz} "
            f"{{semente:{c['semente']}L,NoAI:1b,Rotation:[{yaw}f,0f],marcas:0b{volta}}}")


L = []
add = L.append
add("# A V2 da Alpha jogável, pacote 2 (20/11/2026): a VARIEDADE NAS CONDIÇÕES REAIS (o pedido da V2, 4.3: a V2 se aprova por esta prancha).")
add("# 12 PARES de criaturas, cada par a 8 e a 24 blocos, de noite, SEM a visão noturna, no brilho padrão (o gamma 0,5 do options.txt da run):")
add("# 3 pares pela lua (só a noite), 3 pela tocha a 4 blocos deles, 3 queimando (o Fire) e 3 contra o céu (num tablado de rocha a 4 blocos, a câmera")
add("# no chão olhando para cima). Os pares: os 6 de silhueta mais parecida de longe na prancha do lab (o pior caso, a IoU) e 6 ao acaso. Depois,")
add("# a vitrine de 48 (as sementes 0 a 47 da prancha do lab) COM a visão noturna, só para a forma. O chão é a areia queimada (o ermo).")
add("# As sementes e as voltas são as do PartesDaCriaturaTest (semente(i) = i x 0x9E3779B97F4A7C15 + 20261120; a volta mudada em i % 4 == 3).")
add("# As provas: as fotos v2_*, as linhas \"a pose de partida da semente\" e \"a biblioteca de peças: 64 lidas\" do log, nenhum RECUSADA.")
add("distancia 12")
add("brilho 0.5")
add("mundo teste_alpha_v2 20261003")
for c in ("gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "gamerule criaturasDaNoite false",
          "gamerule doFireTick false", "weather clear", "time set noon"):
    add("comando " + c)
add("sincronizar 200")
add("comando spreadplayers 1000 0 0 1 false @s")
add("sincronizar 600")
add("esperar 200")
add("comando gamemode spectator")
add("comando fill ~-16 ~-1 ~-30 ~16 ~-1 ~24 devilsden_terra:areia_queimada")
add("comando fill ~-16 ~ ~-30 ~16 ~12 ~24 air")
add("comando summon marker ~ ~ ~ {Tags:[\"v2p\"]}")
add("sincronizar 200")
add("comando time set midnight")
add("comando effect clear @s minecraft:night_vision")
add("sincronizar 100")
for k, ((a, b), cond) in enumerate(zip(pares, CONDICOES), start=1):
    alto = 4 if cond == "ceu" else 0
    add(f"# o par {k} ({cond}): as sementes {dados[a]['semente']} e {dados[b]['semente']} (o {a} e o {b} da prancha do lab)")
    if cond == "ceu":
        add("comando execute at @e[type=marker,tag=v2p,limit=1] run fill ~-5 ~3 ~-1 ~5 ~3 ~1 devilsden_terra:rocha_destruida")
    if cond == "tocha":
        add("comando execute at @e[type=marker,tag=v2p,limit=1] run setblock ~ ~ ~-4 minecraft:torch")
    for dist in (8, 24):
        # o fogo faz a criatura fugir, se enterrar e sumir em ~4 a 6 s (a V4): o par nasce de novo a cada distância e a foto sai 1 s depois
        if dist == 8 or cond == "fogo":
            add(summon(a, -2, alto, 0, 150))
            add(summon(b, 2, alto, 0, 210))
        if cond == "ceu":
            pitch = -24 if dist == 8 else -8
            add(f"comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~0.2 ~-{dist} 0 {pitch}")
        else:
            pitch = 9 if dist == 8 else 3
            add(f"comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~0.4 ~-{dist} 0 {pitch}")
        if cond == "fogo":
            add("sincronizar 60")
            add("esperar 40")
            add(f"comando execute as @e[type={CRIATURA},distance=..40] run data merge entity @s {{Fire:200s}}")
            add("esperar 20")
        else:
            add("sincronizar 60")
            add("esperar 80")
        add(f"foto v2_par{k:02d}_{cond}_{dist}")
        if cond == "fogo":
            add(f"comando kill @e[type={CRIATURA},distance=..60]")
            add("sincronizar 40")
    if cond != "fogo":
        add(f"comando kill @e[type={CRIATURA},distance=..60]")
    if cond == "tocha":
        add("comando execute at @e[type=marker,tag=v2p,limit=1] run setblock ~ ~ ~-4 air")
    if cond == "ceu":
        add("comando execute at @e[type=marker,tag=v2p,limit=1] run fill ~-5 ~3 ~-1 ~5 ~3 ~1 air")
    add("sincronizar 60")
# a vitrine de 48 com a visão noturna (a forma): uma fileira de 8 por vez (nenhuma na frente da outra), e no fim as 48 de cima
add("# a vitrine de 48 com a visão noturna (só a forma): uma fileira de 8 por vez, de frente (o norte) a 14 blocos; no fim, as 48 de cima")
add("comando effect give @s minecraft:night_vision infinite 0 true")
add("sincronizar 100")
for fila in range(6):
    for col in range(8):
        add(summon(8 * fila + col, -14 + 4 * col, 0, 0, 180))
    add("sincronizar 100")
    add("comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~3 ~-14 0 12")
    add("esperar 70")
    add(f"foto v2_vn48_fila{fila + 1}")
    add(f"comando kill @e[type={CRIATURA},distance=..60]")
    add("sincronizar 40")
for i in range(48):
    fila, col = divmod(i, 8)
    add(summon(i, -14 + 4 * col, 0, 2 + 4 * fila, 180))
add("sincronizar 200")
add("comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~13 ~-10 0 38")
add("esperar 100")
add("foto v2_vn48_todas")
add("comando effect clear @s minecraft:night_vision")
add("sincronizar 60")
add("esperar 80")
add("foto v2_noite48_todas")
add("comando dd criatura contar 64")
add("sincronizar 100")
add("sair")
open(SAIDA, "w", encoding="utf-8", newline="\n").write("\n".join(L) + "\n")
print("escrito", SAIDA, len(L), "linhas")

# ---------------------------------------------------------------- o custo (a vitrine de 48, a máquina sozinha)
C = []
c = C.append
c("# A V2 da Alpha jogável, pacote 2 (20/11/2026): o CUSTO DO DESENHO da vitrine de 48 (o pedido da V2, 7: o FPS da vitrine de 48 anotado, a")
c("# máquina sozinha). Roda com o maquina_sozinha.sh, o arquivo devilsden_medir_criaturas na run (liga o MedidorDoDesenho) e, no options.txt,")
c("# a sincronia vertical desligada, o teto de quadros solto e o gamma 0,5. As provas: as linhas \"a medida do desenho\" do log, de noite, sem a")
c("# visão noturna: 0 criaturas; as 48 (as sementes 0 a 47 da prancha do lab, com as peças e a pose de partida) de meia distância (12 a 34 blocos:")
c("# os níveis 0, 1 e 2 misturados), de perto (4 a 26) e de longe (> 40: o nível 2); e 0 de novo no fim (a deriva). Cada estado fica 30 s.")
c("distancia 12")
c("brilho 0.5")
c("mundo teste_alpha_v2 20261003")
for x in ("gamerule doDaylightCycle false", "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "gamerule criaturasDaNoite false",
          "weather clear", "time set noon"):
    c("comando " + x)
c("sincronizar 200")
c("comando spreadplayers 1000 0 0 1 false @s")
c("sincronizar 600")
c("esperar 200")
c("comando gamemode spectator")
c("comando fill ~-16 ~-1 ~-44 ~16 ~-1 ~24 devilsden_terra:areia_queimada")
c("comando fill ~-16 ~ ~-44 ~16 ~12 ~24 air")
c("comando summon marker ~ ~ ~ {Tags:[\"v2p\"]}")
c("sincronizar 200")
c("comando time set midnight")
c("comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~2 ~-10 0 10")
c("sincronizar 100")
c("esperar 300")
c("# 0 criaturas")
c("esperar 600")
c("# as 48")
for i in range(48):
    fila, col = divmod(i, 8)
    c(summon(i, -14 + 4 * col, 0, 2 + 4 * fila, 180))
c("sincronizar 200")
c("esperar 200")
c("# de meia distância (a câmera a 12 blocos da 1ª fileira)")
c("esperar 600")
c("# de perto (a 4 blocos da 1ª fileira)")
c("comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~2 ~-2 0 12")
c("esperar 600")
c("# de longe (a 42 blocos da 1ª fileira: o nível 2)")
c("comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~4 ~-40 0 4")
c("esperar 600")
c(f"comando kill @e[type={CRIATURA},distance=..80]")
c("sincronizar 100")
c("# 0 de novo (a deriva)")
c("comando execute at @e[type=marker,tag=v2p,limit=1] run tp @s ~ ~2 ~-10 0 10")
c("esperar 600")
c("sair")
open(SAIDA.replace("alpha-v2.txt", "alpha-v2-custo.txt"), "w", encoding="utf-8", newline="\n").write("\n".join(C) + "\n")
print("escrito o custo", len(C), "linhas")
