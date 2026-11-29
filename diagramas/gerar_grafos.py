"""
Arquivo-fonte dos grafos de fluxo de controle (cenario 3 - ProcessadorPedidos ORIGINAL).

Gera, sem dependencias externas (Python 3.8+):
  - grafo_calcularAcrescimo.svg / .dot
  - grafo_processar.svg / .dot
Os .dot podem ser abertos no Graphviz ou em https://dreampuf.github.io/GraphvizOnline .
Os PNG do README sao capturas dos SVG (ver README, secao 4).

Uso:  python gerar_grafos.py   (na pasta diagramas/)
A propria execucao confere N, E e V(G) = E - N + 2P de cada grafo.

Autor: Mateus Coelho Cardoso - RA 250855
"""
import math
import os

AQUI = os.path.dirname(os.path.abspath(__file__))
R = 22  # raio dos nos

COR = {
    "seq": "#ffffff",
    "dec": "#fff3c4",
    "es": "#e6e6e6",
    "catch": "#fbdcdc",
}

# ---------------------------------------------------------------------------
# calcularAcrescimo (linhas 6-23)
# no: (x, y, tipo, descricao)
CA_NOS = {
    1: (350, 60, "es", "Entrada de calcularAcrescimo (L6)"),
    2: (350, 140, "seq", "L7  acrescimo = 0"),
    3: (350, 225, "dec", "L8  switch (pagamento)  [decisão, 3 saídas]"),
    4: (130, 320, "seq", "L10 acrescimo = 0   (case \"PIX\")"),
    5: (130, 420, "seq", "L11 break"),
    6: (350, 320, "dec", "L13 if (parcelas > 1)  [decisão]"),
    7: (260, 420, "seq", "L14 acrescimo = subtotal * 0.08"),
    8: (440, 420, "seq", "L16 acrescimo = subtotal * 0.03"),
    9: (350, 505, "seq", "L18 break"),
    10: (580, 320, "seq", "L20 acrescimo = 0   (default)"),
    11: (350, 600, "seq", "L22 return acrescimo"),
    12: (350, 685, "es", "Saída (L23)"),
}
# aresta: (id, origem, destino, rotulo, tipo, opcoes)
CA_ARESTAS = [
    ("e1", 1, 2, "", "n", {}),
    ("e2", 2, 3, "", "n", {}),
    ("e3", 3, 4, "case \"PIX\"", "n", {"lab": (205, 258)}),
    ("e4", 4, 5, "", "n", {}),
    ("e5", 5, 11, "break", "n", {"lab": (118, 505)}),
    ("e6", 3, 6, "case \"CREDITO\"", "n", {"lab": (358, 293)}),
    ("e7", 6, 7, "V", "n", {}),
    ("e8", 6, 8, "F", "n", {}),
    ("e9", 7, 9, "", "n", {}),
    ("e10", 8, 9, "", "n", {}),
    ("e11", 9, 11, "break", "n", {"lab": (343, 552), "anchor": "end"}),
    ("e12", 3, 10, "default", "n", {"lab": (500, 258)}),
    ("e13", 10, 11, "fim do switch", "n", {"lab": (478, 462)}),
    ("e14", 11, 12, "", "n", {}),
]

# ---------------------------------------------------------------------------
# processar (linhas 25-45)
PR_NOS = {
    1: (340, 60, "es", "Entrada de processar (L25)"),
    2: (340, 140, "seq", "L26 subtotal = 0  (L27 início do try)"),
    3: (340, 215, "seq", "L28 int i = 0  (inicialização do for)"),
    4: (340, 300, "dec", "L28 i < precos.length  [decisão do laço; pode lançar NPE]"),
    5: (220, 390, "dec", "L29 if (precos[i] >= 0)  [decisão]"),
    6: (140, 475, "seq", "L30 subtotal += precos[i]"),
    7: (220, 560, "seq", "L28 i++  (incremento, volta ao teste)"),
    8: (460, 390, "dec", "L33 if (vip && subtotal > 100)  [decisão]"),
    9: (560, 475, "seq", "L34 subtotal = subtotal * 0.90"),
    10: (460, 560, "seq", "L36 total = subtotal + calcularAcrescimo(...)  [pode lançar NPE]"),
    11: (460, 645, "dec", "L37 if (total >= 0)  [decisão]"),
    12: (560, 730, "seq", "L38-39 ultimoTotal = total; aprovado = true"),
    13: (770, 645, "catch", "L41-43 catch (RuntimeException e)  { vazio }"),
    14: (460, 815, "seq", "L44 return aprovado"),
    15: (460, 895, "es", "Saída (L45)"),
}
PR_ARESTAS = [
    ("e1", 1, 2, "", "n", {}),
    ("e2", 2, 3, "", "n", {}),
    ("e3", 3, 4, "", "n", {}),
    ("e4", 4, 5, "V", "n", {}),
    ("e5", 5, 6, "V", "n", {"lab": (166, 420), "anchor": "end"}),
    ("e6", 5, 7, "F", "n", {"lab": (232, 470)}),
    ("e7", 6, 7, "", "n", {}),
    ("e8", 7, 4, "volta do laço", "n", {"curva": [(40, 600), (40, 260)], "lab": (70, 300)}),
    ("e9", 4, 8, "F (fim do laço)", "n", {"lab": (450, 330)}),
    ("e10", 8, 9, "V", "n", {}),
    ("e11", 8, 10, "F", "n", {"lab": (452, 470), "anchor": "end"}),
    ("e12", 9, 10, "", "n", {"lab": (528, 532)}),
    ("e13", 10, 11, "", "n", {}),
    ("e14", 11, 12, "V", "n", {}),
    ("e15", 11, 14, "F", "n", {"lab": (452, 735), "anchor": "end"}),
    ("e16", 12, 14, "", "n", {"lab": (528, 787)}),
    ("e17", 4, 13, "NPE: precos == null", "x", {"curva": [(800, 300)], "lab": (650, 285)}),
    ("e18", 10, 13, "NPE: pagamento == null", "x", {"lab": (610, 585)}),
    ("e19", 13, 14, "", "x", {"curva": [(770, 815)], "lab": (700, 800)}),
    ("e20", 14, 15, "", "n", {}),
]


def esc(t):
    return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")


def ponto_na_borda(origem, destino, r=R):
    (x1, y1), (x2, y2) = origem, destino
    d = math.hypot(x2 - x1, y2 - y1) or 1
    return x1 + (x2 - x1) * r / d, y1 + (y2 - y1) * r / d


def svg(titulo, subtitulo, nos, arestas, largura_grafo, altura, rodape):
    legenda_x = largura_grafo + 30
    largura = legenda_x + 520
    out = [
        f'<svg xmlns="http://www.w3.org/2000/svg" width="{largura}" height="{altura}" '
        f'viewBox="0 0 {largura} {altura}" font-family="Segoe UI, Arial, sans-serif">',
        '<defs>'
        '<marker id="sn" viewBox="0 0 10 10" refX="10" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">'
        '<path d="M0,0 L10,5 L0,10 z" fill="#333"/></marker>'
        '<marker id="sx" viewBox="0 0 10 10" refX="10" refY="5" markerWidth="8" markerHeight="8" orient="auto-start-reverse">'
        '<path d="M0,0 L10,5 L0,10 z" fill="#c0392b"/></marker>'
        '</defs>',
        f'<rect width="{largura}" height="{altura}" fill="#ffffff"/>',
        f'<text x="20" y="28" font-size="18" font-weight="bold" fill="#111">{esc(titulo)}</text>',
        f'<text x="{legenda_x}" y="28" font-size="13" fill="#555">{esc(subtitulo)}</text>',
    ]
    # arestas
    for aid, a, b, rot, tipo, op in arestas:
        xa, ya = nos[a][:2]
        xb, yb = nos[b][:2]
        cor = "#c0392b" if tipo == "x" else "#333"
        traco = ' stroke-dasharray="6,4"' if tipo == "x" else ""
        marca = "sx" if tipo == "x" else "sn"
        curva = op.get("curva")
        if curva:
            p0 = ponto_na_borda((xa, ya), curva[0])
            p1 = ponto_na_borda((xb, yb), curva[-1])
            if len(curva) == 1:
                d = f"M{p0[0]:.1f},{p0[1]:.1f} Q{curva[0][0]},{curva[0][1]} {p1[0]:.1f},{p1[1]:.1f}"
            else:
                d = (f"M{p0[0]:.1f},{p0[1]:.1f} C{curva[0][0]},{curva[0][1]} "
                     f"{curva[1][0]},{curva[1][1]} {p1[0]:.1f},{p1[1]:.1f}")
            out.append(f'<path d="{d}" fill="none" stroke="{cor}" stroke-width="1.6"{traco} marker-end="url(#{marca})"/>')
        else:
            p0 = ponto_na_borda((xa, ya), (xb, yb))
            p1 = ponto_na_borda((xb, yb), (xa, ya))
            out.append(f'<line x1="{p0[0]:.1f}" y1="{p0[1]:.1f}" x2="{p1[0]:.1f}" y2="{p1[1]:.1f}" '
                       f'stroke="{cor}" stroke-width="1.6"{traco} marker-end="url(#{marca})"/>')
        # rotulo: id da aresta + condicao
        if "lab" in op:
            lx, ly = op["lab"]
        else:
            mx, my = (xa + xb) / 2, (ya + yb) / 2
            lx, ly = mx + 8, my - 4
        texto = aid + (f"  {rot}" if rot else "")
        ancora = op.get("anchor", "start")
        out.append(f'<text x="{lx:.0f}" y="{ly:.0f}" text-anchor="{ancora}" font-size="11.5" fill="{cor}" '
                   f'stroke="#fff" stroke-width="3" paint-order="stroke">{esc(texto)}</text>')
    # nos
    for n, (x, y, tipo, _) in nos.items():
        borda = "#c0392b" if tipo == "catch" else "#222"
        largura_borda = 2.4 if tipo == "dec" else 1.6
        out.append(f'<circle cx="{x}" cy="{y}" r="{R}" fill="{COR[tipo]}" stroke="{borda}" stroke-width="{largura_borda}"/>')
        out.append(f'<text x="{x}" y="{y + 5}" font-size="14" font-weight="bold" text-anchor="middle" fill="#111">{n}</text>')
    # legenda dos nos
    y = 60
    out.append(f'<text x="{legenda_x}" y="{y - 12}" font-size="13" font-weight="bold" fill="#111">Nós (linha do código original)</text>')
    for n, (_, _, tipo, desc) in nos.items():
        out.append(f'<circle cx="{legenda_x + 10}" cy="{y + 6}" r="9" fill="{COR[tipo]}" stroke="#222"/>')
        out.append(f'<text x="{legenda_x + 10}" y="{y + 10}" font-size="10" font-weight="bold" text-anchor="middle">{n}</text>')
        out.append(f'<text x="{legenda_x + 26}" y="{y + 10}" font-size="12" fill="#222">{esc(desc)}</text>')
        y += 26
    y += 14
    convencoes = [
        ("#fff3c4", "#222", "nó de decisão (if / for / switch)"),
        ("#e6e6e6", "#222", "entrada / saída do método"),
        ("#fbdcdc", "#c0392b", "bloco catch"),
    ]
    for fundo, borda, txt in convencoes:
        out.append(f'<circle cx="{legenda_x + 10}" cy="{y + 6}" r="9" fill="{fundo}" stroke="{borda}"/>')
        out.append(f'<text x="{legenda_x + 26}" y="{y + 10}" font-size="12" fill="#222">{esc(txt)}</text>')
        y += 24
    out.append(f'<line x1="{legenda_x}" y1="{y + 6}" x2="{legenda_x + 22}" y2="{y + 6}" stroke="#333" stroke-width="1.6" marker-end="url(#sn)"/>')
    out.append(f'<text x="{legenda_x + 30}" y="{y + 10}" font-size="12">aresta de fluxo normal (V = verdadeiro, F = falso)</text>')
    y += 24
    out.append(f'<line x1="{legenda_x}" y1="{y + 6}" x2="{legenda_x + 22}" y2="{y + 6}" stroke="#c0392b" stroke-width="1.6" stroke-dasharray="6,4" marker-end="url(#sx)"/>')
    out.append(f'<text x="{legenda_x + 30}" y="{y + 10}" font-size="12">aresta excepcional (desvio para o catch)</text>')
    y += 40
    for linha in rodape:
        out.append(f'<text x="{legenda_x}" y="{y}" font-size="13" font-weight="bold" fill="#111">{esc(linha)}</text>')
        y += 22
    out.append("</svg>")
    return "\n".join(out)


def dot(nome, nos, arestas):
    linhas = [f'digraph {nome} {{', '  node [shape=circle, fontname="Arial"];']
    for n, (_, _, tipo, desc) in nos.items():
        forma = {"dec": "doublecircle", "es": "circle", "seq": "circle", "catch": "circle"}[tipo]
        cor = {"dec": "#fff3c4", "es": "#e6e6e6", "seq": "#ffffff", "catch": "#fbdcdc"}[tipo]
        linhas.append(f'  {n} [shape={forma}, style=filled, fillcolor="{cor}", tooltip="{desc.replace(chr(34), "")}"];')
    for aid, a, b, rot, tipo, _ in arestas:
        estilo = ', style=dashed, color="#c0392b", fontcolor="#c0392b"' if tipo == "x" else ""
        rotulo = (aid + " " + rot).strip().replace('"', '\\"')
        linhas.append(f'  {a} -> {b} [label="{rotulo}"{estilo}];')
    linhas.append("}")
    return "\n".join(linhas)


def metricas(nos, arestas):
    n, e, p = len(nos), len(arestas), 1
    saidas = {}
    for _, a, _, _, _, _ in arestas:
        saidas[a] = saidas.get(a, 0) + 1
    predicados = sum(s - 1 for s in saidas.values() if s > 1)
    return n, e, p, e - n + 2 * p, predicados + 1


def gerar(nome_arquivo, titulo, nos, arestas, largura_grafo, altura):
    n, e, p, v, v_dec = metricas(nos, arestas)
    assert v == v_dec, (nome_arquivo, v, v_dec)
    rodape = [f"N = {n}   E = {e}   P = {p}",
              f"V(G) = E - N + 2P = {e} - {n} + 2 = {v}",
              f"Checagem: soma(saídas - 1) dos nós de decisão + 1 = {v_dec}"]
    subt = "ProcessadorPedidos.java (código ORIGINAL)"
    with open(os.path.join(AQUI, nome_arquivo + ".svg"), "w", encoding="utf-8") as f:
        f.write(svg(titulo, subt, nos, arestas, largura_grafo, altura, rodape))
    with open(os.path.join(AQUI, nome_arquivo + ".dot"), "w", encoding="utf-8") as f:
        f.write(dot(nome_arquivo, nos, arestas))
    print(f"{nome_arquivo}: N={n} E={e} P={p} V(G)={v} (checagem por decisões={v_dec})")


if __name__ == "__main__":
    gerar("grafo_calcularAcrescimo", "Grafo de fluxo — calcularAcrescimo(String, double, int)",
          CA_NOS, CA_ARESTAS, 680, 740)
    gerar("grafo_processar", "Grafo de fluxo — processar(double[], String, boolean, int)",
          PR_NOS, PR_ARESTAS, 840, 950)
