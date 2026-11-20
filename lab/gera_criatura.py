# -*- coding: utf-8 -*-
"""GERA a biblioteca de peças da criatura do vírus noturno (a Alpha jogável, a frente V1, o pacote 1, 19/11/2026).

O corpo de partida é o do Trailer 3, que o dono aprovou: o lab/video/criatura.py (da sessão "Conteúdo e Divulgação"), que aqui SÓ SE LÊ.
A conversão mora em lab/criaturas/corpo.py; este script escreve a biblioteca no mod e assa as poses no Blender.

*** O QUE SAI ***

- mods/criaturas/src/main/resources/assets/devilsden_criaturas/models/criatura/corpo_trailer.bbmodel: a 1ª peça da biblioteca (o formato
  1, o doc 21): os 44 ossos do trailer com os blocos fixos, os caroços (os blocos que mudam com a forma, uma parte cada), a UV de caixa
  empacotada em 128 x 128, as formas A, B e C e as 4 poses do trailer como animações de um quadro. O jogo lê o arquivo no recarregar dos
  recursos (a BibliotecaDePecas, o pacote 2); o dono pode abrir no Blockbench.
- lab/criaturas/corpo_assado.json (só com --assar): as poses do trailer como o Blender as resolve (o IK dos 4 braços e das 2 pernas, as mãos e
  os pés que copiam o alvo), por osso, e a caixa de cada bloco posto, por pose e por forma: a verdade que os testes conferem.

*** COMO RODAR ***

    python lab/gera_criatura.py              escreve a biblioteca no mod
    python lab/gera_criatura.py --conferir   só confere: o arquivo do mod igual ao que sairia, o assado da versão atual do trailer
    python lab/gera_criatura.py --assar      reassa as poses no Blender em segundo plano (só se o criatura.py mudar); antes olha o
                                             tasklist: com um blender.exe aberto (a sessão de vídeo), para; --forcar passa por cima
    python lab/gera_criatura.py --destino P  escreve em outra pasta

O Blender roda com --factory-startup e o NOSSO script: nada da sessão de vídeo é aberto nem gravado (o criatura.py só é lido; o .blend dela
não é tocado).
"""
import io
import json
import os
import re
import subprocess
import sys
import time

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
from criaturas import corpo as CP  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
_LISTA_DE_NUMEROS = re.compile(r"\[\s*(-?[\d.eE+-]+(?:\s*,\s*-?[\d.eE+-]+)*)\s*\]")


def gravar_json(caminho, dado):
    """O JSON com o recuo do Carros (indent=1), mas cada lista só de números numa linha (o caminho, a caixa, a UV, a matriz): o mesmo
    conteúdo, a metade do tamanho e a diferença do Git legível."""
    txt = json.dumps(dado, ensure_ascii=False, indent=1)
    txt = _LISTA_DE_NUMEROS.sub(lambda m: "[" + ", ".join(p.strip() for p in m.group(1).split(",")) + "]", txt)
    with open(caminho, "w", encoding="utf-8", newline="\n") as fh:
        fh.write(txt + "\n")


# ======================================================================================== dentro do Blender (o assado)
def _assar_no_blender(saida):
    """Roda DENTRO do Blender (blender -b --factory-startup -P este arquivo -- assar SAIDA): monta a criatura pelo criatura.py (lido como
    dado), põe cada pose de POSES e cada forma, e grava os ossos postos e a caixa de cada bloco da malha avaliada."""
    import bpy
    tr = CP.trailer()
    for ob in list(bpy.data.objects):
        bpy.data.objects.remove(ob, do_unlink=True)
    arm = tr.criar()
    ob_corpo = bpy.data.objects[arm["dd_corpo"]]
    PX = tr.PX
    assert all(abs(arm.matrix_world[i][j] - (1.0 if i == j else 0.0)) < 1e-9 for i in range(4) for j in range(4))

    def m3(m):
        return [[round(m[i][j], 9) for j in range(3)] for i in range(3)]

    def ponto(v):
        return [round(c / PX, 6) for c in v]

    saida_json = {"fonte": "lab/video/criatura.py", "sha256": tr.SHA256, "blender": bpy.app.version_string, "px_m": PX,
                  "assado_em": time.strftime("%d/%m/%Y %H:%M"),
                  "repouso": {b.name: {"cabeca": ponto(b.head_local), "matriz": m3(b.matrix_local.to_3x3())} for b in arm.data.bones},
                  "poses": {}}
    n_blocos = len(tr._blocos())
    for nome in CP.POSES:
        tr.pose(arm, nome)
        malha = {}
        ossos = None
        for f in CP.FORMAS:
            tr.forma(arm, f)
            bpy.context.view_layer.update()
            dg = bpy.context.evaluated_depsgraph_get()
            if ossos is None:
                arm_ev = arm.evaluated_get(dg)
                ossos = {pb.name: {"cabeca": ponto(pb.head), "matriz": m3(pb.matrix.to_3x3())} for pb in arm_ev.pose.bones}
            ev = ob_corpo.evaluated_get(dg)
            me = ev.to_mesh()
            co = [tuple(c / PX for c in v.co) for v in me.vertices]
            ev.to_mesh_clear()
            assert len(co) == 24 * n_blocos, (len(co), n_blocos)
            blocos = []
            for i in range(n_blocos):
                vs = co[24 * i:24 * i + 24]
                blocos.append([round(min(v[k] for v in vs), 4) for k in range(3)] + [round(max(v[k] for v in vs), 4) for k in range(3)])
            malha[f] = {"min": [round(min(v[k] for v in co), 4) for k in range(3)],
                        "max": [round(max(v[k] for v in co), 4) for k in range(3)], "blocos": blocos}
        saida_json["poses"][nome] = {"ossos": ossos, "malha": malha}
        print("ASSADO", nome, flush=True)
    gravar_json(saida, saida_json)
    print("SALVO", saida, flush=True)


# ======================================================================================== fora do Blender
def blender_aberto():
    """Os blender.exe que estão rodando (o tasklist): a sessão de vídeo usa o Blender; com um aberto, o assado espera."""
    r = subprocess.run(["tasklist", "/FI", "IMAGENAME eq blender.exe", "/FO", "CSV", "/NH"], capture_output=True, text=True,
                       encoding="utf-8", errors="replace")
    return [l for l in r.stdout.splitlines() if l.lower().startswith('"blender.exe"')]


def assar(forcar=False):
    abertos = blender_aberto()
    if abertos and not forcar:
        print("  *** há um blender.exe aberto (a sessão de vídeo?): o assado espera. Rode de novo depois, ou --forcar.")
        for l in abertos:
            print("      ", l)
        return 1
    t0 = time.time()
    r = subprocess.run([BLENDER, "-b", "--factory-startup", "-P", os.path.abspath(__file__), "--", "assar", CP.ASSADO],
                       capture_output=True, text=True, encoding="utf-8", errors="replace")
    linhas = (r.stdout + r.stderr).splitlines()
    print("\n".join(l for l in linhas if any(k in l for k in ("ASSADO", "SALVO", "Error", "rror", "Traceback", "line "))))
    print(f"  o Blender levou {time.time() - t0:.0f} s (o código {r.returncode})")
    return 0 if r.returncode == 0 and os.path.exists(CP.ASSADO) else 1


def textura_das_ilhas(corpo):
    """A textura de conferência das ilhas da UV (só para o Blockbench: o jogo usa a pele do pacote 2): cada ilha num tom quase preto, com a
    borda um pouco mais clara, para ver no Blockbench que nenhuma se sobrepõe."""
    from PIL import Image, ImageDraw
    im = Image.new("RGBA", (CP.LADO_UV, CP.LADO_UV), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for k, c in enumerate(sorted(corpo.cubos(), key=lambda c: c.bloco)):
        u, v = c.uv
        w, h = c.ilha
        tom = 22 + (k * 7) % 17
        d.rectangle([u, v, u + max(1, round(w)) - 1, v + max(1, round(h)) - 1], fill=(tom, tom - 1, tom - 2, 255),
                    outline=(tom + 26, tom + 24, tom + 22, 255))
    buf = io.BytesIO()
    im.save(buf, "PNG", optimize=True)
    return buf.getvalue()


def comparavel(bb):
    """O .bbmodel para comparar: a textura embutida pelos PIXELS (o hash do RGBA), não pelos bytes do PNG, que mudam com a versão do PIL e do
    zlib sem mudar a imagem."""
    import base64
    import hashlib
    from PIL import Image
    bb = json.loads(json.dumps(bb, ensure_ascii=False))
    for t in bb.get("textures", []):
        fonte = t.get("source", "")
        if fonte.startswith("data:image/png;base64,"):
            im = Image.open(io.BytesIO(base64.b64decode(fonte.split(",", 1)[1]))).convert("RGBA")
            t["source"] = f"pixels:{im.width}x{im.height}:" + hashlib.sha256(im.tobytes()).hexdigest()
    return bb


def gerar():
    """O .bbmodel do corpo (o dicionário) e o resumo das contas."""
    corpo = CP.corpo_do_trailer()
    assado = CP.ler_assado()
    return CP.bbmodel(corpo, assado, textura_das_ilhas(corpo)), corpo


def resumo(corpo, bb):
    n_fixos = sum(1 for b in corpo.blocos if b.fixo)
    ossos, carocos = corpo.ossos, corpo.carocos
    print(f"  o trailer: {len(corpo.blocos)} blocos ({n_fixos} iguais nas 3 formas, {len(corpo.blocos) - n_fixos} mudam), sha256 "
          f"{corpo.sha256[:12]}")
    print(f"  a árvore: {len(ossos)} ossos, {len(carocos)} caroços (caroco_1 a caroco_{len(carocos)}), "
          f"{sum(len(p.cubos) for p in corpo.partes.values())} cubos; os braços de forma: {sorted(corpo.bracos)}")
    alto = max(c.uv[1] + c.ilha[1] for c in corpo.cubos())
    area = sum(c.ilha[0] * c.ilha[1] for c in corpo.cubos())
    print(f"  a UV: {len(corpo.cubos())} ilhas em {CP.LADO_UV} x {CP.LADO_UV} (até a linha {alto:.1f}; {area:.0f} texels, "
          f"{100 * area / CP.LADO_UV ** 2:.0f}% do quadro)")
    print(f"  as animações: {', '.join(a['name'] for a in bb['animations'])}")


def escrever(destino):
    bb, corpo = gerar()
    os.makedirs(destino, exist_ok=True)
    caminho = os.path.join(destino, CP.NOME_DO_CORPO + ".bbmodel")
    gravar_json(caminho, bb)
    resumo(corpo, bb)
    print(f"  escrito: {caminho} ({os.path.getsize(caminho) // 1024} KB)")
    return 0


def conferir():
    bb, corpo = gerar()
    resumo(corpo, bb)
    if not os.path.exists(CP.ARQUIVO_DO_CORPO):
        print(f"  *** falta o arquivo {CP.ARQUIVO_DO_CORPO}: rode python lab/gera_criatura.py")
        return 1
    with open(CP.ARQUIVO_DO_CORPO, encoding="utf-8") as fh:
        no_mod = json.load(fh)
    igual = comparavel(no_mod) == comparavel(bb)
    print("  o arquivo do mod está em dia" if igual else "  *** o arquivo do mod está velho: rode python lab/gera_criatura.py")
    return 0 if igual else 1


def principal(args):
    if "--assar" in args:
        return assar(forcar="--forcar" in args)
    if "--conferir" in args:
        return conferir()
    destino = args[args.index("--destino") + 1] if "--destino" in args else CP.BIBLIOTECA
    return escrever(destino)


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        resto = sys.argv[sys.argv.index("--") + 1:]
        if resto and resto[0] == "assar":
            _assar_no_blender(resto[1])
    elif "bpy" not in sys.modules:
        sys.exit(principal(sys.argv[1:]))
