# -*- coding: utf-8 -*-
"""O SOM DE CADA MATERIAL, medido (a Alpha jogável, a frente S0, o pacote 2, 20/11/2026; a família N-som; o pedido em
docs/design/estudos/alpha-jogavel/pedidos/S0.md). O dono: "blocos metálicos [...] barulhos metálicos. Blocos e decorações de madeira vão
fazer barulho de madeira" (docs/design/03-alpha-jogavel.md:87-89).

*** O QUE FAZ ***
Lê o som de cada material no SonsDosMateriais.java do núcleo (o tipo, o abrir e o fechar; os SoundTypes nossos com o tom e o volume) e
mede, nos arquivos do próprio jogo, o que cada um toca: o passo, o quebrar, o pôr, o bater e o abrir e o fechar dos guardados. Por evento:
  - o CENTROIDE do espectro (Hz), já com o tom (o tom multiplica as frequências);
  - o NÍVEL (dBA): o RMS da janela de 50 ms mais forte, com o volume do sounds.json, o do SoundType e o fator do jogo (o passo 0,15 do
    volume; o quebrar e o pôr (v + 1) / 2; o bater (v + 1) / 8; Entity.java:1042-1045 e LevelRenderer.levelEvent 2001), ponderado pela
    curva A (o ouvido: o grave pesa menos; o passo do PACKED_MUD, só de graves, mede -36 dB sem a curva e -58 dBA com ela);
  - a DURAÇÃO (s), já com o tom;
  - a mediana de cada medida entre os arquivos do evento.
É a medida da FONTE, não a do jogo rodando (essa é a rodada de som: os passos gravados pelo `andar` da E1, o WAV): diz se cada material
soa diferente dos outros e se o nível cai na faixa do jogo. O ouvido do dono decide.

De onde lê (nada é baixado nem copiado: os arquivos do jogo só são lidos aqui, para a medida; a regra: os sons do jogo só por referência):
  - o SoundType.java e o SoundEvents.java do jogo: o código que o Loom gerou (lab/mod-teste/.gradle/loom-cache, deste worktree ou do
    repositório principal; o lab/fonte_mc.py usa o mesmo);
  - o sounds.json e os .ogg do 1.20.1: o cache de assets do Loom (~/.gradle/caches/fabric-loom/assets, o índice 1.20.1-5);
  - o ffmpeg decodifica os .ogg (mono, 22.050 Hz).

    python lab/som_dos_materiais.py            # a tabela: o material, o SoundType, o tom e o volume, e o passo e o quebrar medidos
    python lab/som_dos_materiais.py --abrir    # o abrir e o fechar de cada material, medidos
    python lab/som_dos_materiais.py --md       # as duas tabelas em Markdown (para o doc 23)

Os testes: python -m pytest lab/test_som_dos_materiais.py -q -p no:cacheprovider
"""
import glob
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

import numpy as np

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.dirname(AQUI)
SONS_JAVA = os.path.join(RAIZ, "mods", "nucleo", "src", "main", "java", "com", "devilsden", "nucleo", "som", "SonsDosMateriais.java")
MATERIAL_JAVA = os.path.join(RAIZ, "mods", "nucleo", "src", "main", "java", "com", "devilsden", "nucleo", "som", "Material.java")
ASSETS = os.path.join(os.path.expanduser("~"), ".gradle", "caches", "fabric-loom", "assets")
INDICE = os.path.join(ASSETS, "indexes", "1.20.1-5.json")
TAXA = 22050
JANELA = 0.05                     # a janela do nível (s)
FATOR = {"passo": lambda v: v * 0.15, "quebrar": lambda v: (v + 1) / 2, "por": lambda v: (v + 1) / 2, "bater": lambda v: (v + 1) / 8,
         "cair": lambda v: v * 0.5}
TOM = {"passo": 1.0, "quebrar": 0.8, "por": 0.8, "bater": 0.5, "cair": 0.75}
PARTES = ("quebrar", "passo", "por", "bater", "cair")   # a ordem do construtor do SoundType
# os passos do jogo de referência (a faixa do nível): os chãos de todo dia
REFERENCIA = ("STONE", "WOOD", "WOOL", "GRAVEL", "SAND", "GLASS", "COPPER", "NETHERITE_BLOCK", "CHAIN", "LANTERN", "BAMBOO_WOOD",
              "NETHER_WOOD", "DECORATED_POT", "DEEPSLATE", "TUFF", "MUD", "PACKED_MUD", "SCAFFOLDING", "MOSS_CARPET", "SNOW")
_SOUNDTYPE = re.compile(r"public static final SoundType (\w+) = new SoundType\(\s*([\d.]+)F,\s*([\d.]+)F,\s*SoundEvents\.(\w+),\s*"
                        r"SoundEvents\.(\w+),\s*SoundEvents\.(\w+),\s*SoundEvents\.(\w+),\s*SoundEvents\.(\w+)\s*\);")


# ======================================================================================================== o código
def _ler(caminho):
    with open(caminho, encoding="utf-8") as f:
        return f.read()


def materiais():
    """Os materiais do enum som/Material.java, na ordem."""
    corpo = _ler(MATERIAL_JAVA)
    corpo = corpo[corpo.index("public enum Material {"):]
    corpo = re.sub(r"/\*.*?\*/", "", corpo, flags=re.S)
    return re.findall(r"^\s*([A-Z_]+)\s*[,}]?\s*$", corpo, flags=re.M)


def _switch(texto, metodo):
    """{o material: o valor} do switch do método (o case X -> Y;)."""
    i = texto.index(f" {metodo}(Material material)")
    corpo = texto[i:texto.index("};", i)]
    return dict(re.findall(r"case (\w+) -> ([\w.]+);", corpo))


def sons_dos_materiais(caminho=SONS_JAVA):
    """O que o SonsDosMateriais.java diz: ({o material: {"tipo", "abrir", "fechar"}}, {o SoundType nosso: (volume, tom, [os 5 eventos])})."""
    texto = _ler(caminho)
    nossos = {m.group(1): (float(m.group(2)), float(m.group(3)), list(m.group(4, 5, 6, 7, 8))) for m in _SOUNDTYPE.finditer(texto)}
    tipo, abrir, fechar = _switch(texto, "tipo"), _switch(texto, "abrir"), _switch(texto, "fechar")
    por = {}
    for m in set(tipo) | set(abrir) | set(fechar):
        por[m] = {"tipo": tipo.get(m, ""), "abrir": abrir.get(m, "").replace("SoundEvents.", ""),
                  "fechar": fechar.get(m, "").replace("SoundEvents.", "")}
    return por, nossos


def _jars():
    """Os jars do código do jogo que o Loom gerou (o deste worktree, senão o do repositório principal)."""
    raizes = [RAIZ]
    try:
        comum = subprocess.run(["git", "-C", RAIZ, "rev-parse", "--git-common-dir"], capture_output=True, text=True).stdout.strip()
        if comum:
            raizes.append(os.path.dirname(os.path.abspath(comum)))
    except OSError:
        pass
    for r in raizes:
        jars = sorted(glob.glob(os.path.join(r, "lab", "mod-teste", ".gradle", "loom-cache", "minecraftMaven", "**",
                                             "minecraft-*-sources.jar"), recursive=True))
        if jars:
            return jars
    return []


def _do_jogo(nome):
    for jar in _jars():
        with zipfile.ZipFile(jar) as z:
            if nome in z.namelist():
                return z.read(nome).decode("utf-8")
    return None


_JOGO = {}


def jogo():
    """({o SoundType do jogo: (volume, tom, [os 5 eventos])}, {o campo do SoundEvents: o id do evento}), do código do jogo; None sem ele."""
    if "x" not in _JOGO:
        tipos, eventos = _do_jogo("net/minecraft/world/level/block/SoundType.java"), _do_jogo("net/minecraft/sounds/SoundEvents.java")
        if not tipos or not eventos:
            _JOGO["x"] = None
        else:
            st = {m.group(1): (float(m.group(2)), float(m.group(3)), list(m.group(4, 5, 6, 7, 8))) for m in _SOUNDTYPE.finditer(tipos)}
            ev = dict(re.findall(r"public static final SoundEvent (\w+) = register\(\"([\w.]+)\"\);", eventos))
            _JOGO["x"] = (st, ev)
    return _JOGO["x"]


def tipo_do_material(material, por, nossos, st):
    """(o nome do SoundType, de quem é: "jogo" ou "nosso", (volume, tom, [os 5 eventos]))."""
    valor = por[material]["tipo"]
    if valor.startswith("SoundType."):
        nome = valor.split(".", 1)[1]
        return nome, "jogo", st[nome]
    return valor, "nosso", nossos[valor]


# ======================================================================================================== os arquivos e a medida
_SONS = {}


def disponivel():
    """A medida precisa do índice de assets do Loom, do código do jogo e do ffmpeg."""
    return os.path.exists(INDICE) and jogo() is not None and shutil.which("ffmpeg") is not None


def _indice():
    if "i" not in _SONS:
        with open(INDICE, encoding="utf-8") as f:
            objetos = json.load(f)["objects"]
        h = objetos["minecraft/sounds.json"]["hash"]
        with open(os.path.join(ASSETS, "objects", h[:2], h), encoding="utf-8") as f:
            _SONS["i"] = (objetos, json.load(f))
    return _SONS["i"]


def arquivos(evento):
    """Os arquivos do evento no sounds.json do jogo: [(o nome, o volume, o tom)] (o tipo "event" seguido até os arquivos)."""
    _, sons = _indice()
    saida = []
    for e in sons[evento]["sounds"]:
        e = {"name": e} if isinstance(e, str) else e
        if e.get("type") == "event":
            saida += [(n, v * e.get("volume", 1.0), p * e.get("pitch", 1.0)) for n, v, p in arquivos(e["name"])]
        else:
            saida.append((e["name"], e.get("volume", 1.0), e.get("pitch", 1.0)))
    return saida


_PCM = {}


def pcm(nome):
    """O arquivo do jogo decodificado (mono, TAXA Hz, float)."""
    if nome not in _PCM:
        objetos, _ = _indice()
        h = objetos["minecraft/sounds/" + nome + ".ogg"]["hash"]
        r = subprocess.run(["ffmpeg", "-v", "quiet", "-i", os.path.join(ASSETS, "objects", h[:2], h), "-ac", "1", "-ar", str(TAXA),
                            "-f", "f32le", "-"], capture_output=True, check=True)
        _PCM[nome] = np.frombuffer(r.stdout, dtype=np.float32)
    return _PCM[nome]


def _curva_a(freq):
    """O ganho da curva A (IEC 61672) em potência, 0 dB no 1 kHz."""
    f2 = np.maximum(freq, 1.0) ** 2
    ra = (12194.0 ** 2 * f2 ** 2) / ((f2 + 20.6 ** 2) * np.sqrt((f2 + 107.7 ** 2) * (f2 + 737.9 ** 2)) * (f2 + 12194.0 ** 2))
    return (ra / 0.79434) ** 2


def medir(evento, tom=1.0, volume=1.0):
    """{o centroide (Hz), o nível (dBA), a duração (s), os arquivos}: a mediana entre os arquivos do evento, com o tom e o volume dados."""
    cs, ns, ds, nomes = [], [], [], set()
    for nome, v, p in arquivos(evento):
        x = pcm(nome)
        if len(x) < 64:
            continue
        x = x - x.mean()
        espectro = np.abs(np.fft.rfft(x * np.hanning(len(x))))
        freq = np.fft.rfftfreq(len(x), 1 / TAXA) * p * tom
        cs.append(float((freq * espectro).sum() / max(espectro.sum(), 1e-12)))
        potencia = espectro ** 2
        curva = 10 * np.log10(max(float((potencia * _curva_a(freq)).sum()), 1e-30) / max(float(potencia.sum()), 1e-30))
        w = int(JANELA * TAXA)
        rms = np.sqrt(np.convolve(x ** 2, np.ones(w) / w, mode="valid")).max() if len(x) > w else np.sqrt((x ** 2).mean())
        ns.append(20 * np.log10(max(float(rms) * v * volume, 1e-9)) + curva)
        ds.append(len(x) / TAXA / (p * tom))
        nomes.add(nome)
    return {"centroide": float(np.median(cs)), "nivel": float(np.median(ns)), "duracao": float(np.median(ds)), "arquivos": sorted(nomes)}


def tabela():
    """Uma linha por material: o SoundType, de quem é, o volume e o tom, e cada parte (o evento e a medida, com o fator do jogo)."""
    por, nossos = sons_dos_materiais()
    st, ev = jogo()
    linhas = []
    for m in materiais():
        nome, dono, (vol, tom, eventos) = tipo_do_material(m, por, nossos, st)
        li = {"material": m, "tipo": nome, "dono": dono, "volume": vol, "tom": tom, "partes": {}}
        for parte, campo in zip(PARTES, eventos):
            li["partes"][parte] = {"campo": campo, "evento": ev[campo],
                                   **medir(ev[campo], tom * TOM[parte], FATOR[parte](vol))}
        for parte in ("abrir", "fechar"):
            campo = por[m][parte]
            # o chamador (a L1 e a L2) toca no volume 0,5 e no tom de 0,9 a 1,0 (o 0,95 aqui)
            li["partes"][parte] = {"campo": campo, "evento": ev[campo], **medir(ev[campo], 0.95, 0.5)}
        linhas.append(li)
    return linhas


def referencia():
    """O passo dos SoundTypes do jogo de referência (os chãos de todo dia): {o nome: a medida}."""
    st, ev = jogo()
    return {n: medir(ev[st[n][2][1]], st[n][1], FATOR["passo"](st[n][0])) for n in REFERENCIA}


# ======================================================================================================== as conferências
def passos_iguais(linhas):
    """Os pares de materiais (fora o METAL_AGUDO) cujo passo é o mesmo (os mesmos arquivos no mesmo tom): têm de ser nenhum."""
    vistos, iguais = {}, []
    for li in linhas:
        if li["material"] == "METAL_AGUDO":
            continue
        chave = (tuple(li["partes"]["passo"]["arquivos"]), round(li["tom"], 3))
        if chave in vistos:
            iguais.append((vistos[chave], li["material"]))
        vistos[chave] = li["material"]
    return iguais


def faixa_do_jogo(ref):
    niveis = [r["nivel"] for r in ref.values()]
    return min(niveis), max(niveis)


# ======================================================================================================== a saída
def imprimir(linhas, ref, md=False):
    menor, maior = faixa_do_jogo(ref)
    if md:
        print("| material | o SoundType | o volume e o tom | o passo (o evento: o centroide, o nível) | o quebrar | o abrir e o fechar |")
        print("|---|---|---|---|---|---|")
    for li in linhas:
        p, q, a, f = (li["partes"][k] for k in ("passo", "quebrar", "abrir", "fechar"))
        if md:
            print(f"| `{li['material']}` | {li['tipo']}{' (nosso)' if li['dono'] == 'nosso' else ''} | {li['volume']:g} e {li['tom']:g} | "
                  f"`{p['evento']}`: {p['centroide']:.0f} Hz, {p['nivel']:.1f} dBA | `{q['evento']}`: {q['centroide']:.0f} Hz, "
                  f"{q['nivel']:.1f} dBA | `{a['evento']}` e `{f['evento']}` |")
        else:
            print(f"{li['material']:13s} {li['tipo']:16s} {li['dono']:5s} vol {li['volume']:.2f} tom {li['tom']:.2f} | passo "
                  f"{p['evento']:32s} {p['centroide']:5.0f} Hz {p['nivel']:6.1f} dBA {p['duracao']:.2f} s | quebrar {q['evento']:32s} "
                  f"{q['centroide']:5.0f} Hz {q['nivel']:6.1f} dBA")
    print(f"\nos passos do jogo de referência ({len(ref)}): o nível de {menor:.1f} a {maior:.1f} dBA")
    iguais = passos_iguais(linhas)
    print("os passos iguais entre materiais: " + (", ".join(f"{a} = {b}" for a, b in iguais) if iguais else "nenhum"))


def imprimir_abrir(linhas):
    for li in linhas:
        a, f = li["partes"]["abrir"], li["partes"]["fechar"]
        print(f"{li['material']:13s} abrir {a['evento']:36s} {a['centroide']:5.0f} Hz {a['nivel']:6.1f} dBA | fechar {f['evento']:36s} "
              f"{f['centroide']:5.0f} Hz {f['nivel']:6.1f} dBA")


def main(argv):
    if not disponivel():
        print("falta o índice de assets do Loom, o código do jogo (gradlew genSources no lab/mod-teste) ou o ffmpeg")
        return 1
    linhas = tabela()
    if "--abrir" in argv:
        imprimir_abrir(linhas)
        return 0
    imprimir(linhas, referencia(), md="--md" in argv)
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
