"""A UV DENTRO DO QUADRO (a licao docs/aprendizados/a-uv-fora-do-quadro-le-o-vizinho.md): a face sem "uv" de um elemento que passa do
bloco pega a UV pela posicao (o BlockElement.uvsByFace do 1.20.1), fora de 0 a 16, e o jogo le o vizinho dela no atlas (o roxo e preto,
ou um pedaco de outra textura). Nasceu no lab/r4_base.py (a frente 4R, 10/11/2026, a porta giratoria); desde a autoauditoria final da
decoracao parte 3 (13/11/2026) mora aqui, para os outros geradores das Ruinas usarem no escritor deles (o gera_rua, o gera_mineradora, o
gera_militar e o gera_energia): o escritor da a UV explicita a face de fora antes de escrever e recusa a UV explicita de fora."""


def uv_auto(el, lado):
    """A UV que o jogo da a face sem "uv" (o BlockElement.uvsByFace do 1.20.1): o recorte da face pela posicao do elemento."""
    (x0, y0, z0), (x1, y1, z1) = el["from"], el["to"]
    return {"down": [x0, 16 - z1, x1, 16 - z0], "up": [x0, z0, x1, z1],
            "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0],
            "west": [z0, 16 - y1, z1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[lado]


def _no_quadro(a, b):
    """O trecho [a, b] da UV dentro de 0 a 16: o que cabe desliza para dentro, o maior que 16 encolhe para o quadro inteiro."""
    if 0 <= a and b <= 16:
        return a, b
    w = b - a
    if w >= 16:
        return 0.0, 16.0
    return (0.0, w) if a < 0 else (16.0 - w, 16.0)


def uv_dentro(els):
    """A face sem "uv" de um elemento que passa do bloco ganha a UV explicita, dentro do quadro; a face que ja cabe fica como estava
    (nenhum outro modelo muda)."""
    for el in els:
        for lado, f in el["faces"].items():
            if "uv" in f:
                continue
            u0, v0, u1, v1 = uv_auto(el, lado)
            if 0 <= min(u0, v0) and max(u1, v1) <= 16:
                continue
            a, b = _no_quadro(u0, u1)
            c, d = _no_quadro(v0, v1)
            f["uv"] = [round(a, 4), round(c, 4), round(b, 4), round(d, 4)]
    return els


def fora_do_quadro(nome, obj):
    """As faces do modelo com a UV fora de 0 a 16 (a explicita ou a pela posicao), em texto: a conferencia do escritor recusa o modelo."""
    erros = []
    for el in obj.get("elements") or []:
        for lado, f in el.get("faces", {}).items():
            uv = f.get("uv") or uv_auto(el, lado)
            if min(uv) < -1e-6 or max(uv) > 16 + 1e-6:
                erros.append("%s: a face %s com a UV fora do quadro: %s" % (nome, lado, uv))
    return erros


def no_escritor(nome, obj):
    """O que o escritor de modelos faz antes de escrever: a UV explicita nas faces de fora e a recusa do que ainda ficar fora."""
    if isinstance(obj, dict) and obj.get("elements"):
        uv_dentro(obj["elements"])
        erros = fora_do_quadro(nome, obj)
        if erros:
            raise SystemExit("a UV fora do quadro (a licao a-uv-fora-do-quadro-le-o-vizinho):\n" + "\n".join(erros[:20]))
    return obj
