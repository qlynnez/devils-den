package com.devilsden.dev.variedade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.devilsden.carros.Carro;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.decoracao.Interiores;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Estabelecimentos;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS ASSINATURAS do medidor de repetição (a atualização de variação, frente 2P, 17/10/2026; portadas das três sondas da fase 0; o estudo,
 * ER §1): o que torna duas coisas "a mesma" para o jogador, em níveis. Nas estruturas (o desenho cru, Arquiteto.desenhoCru: antes do
 * estrago, de frente para o norte): idêntico, fachada, silhueta, receita e forma. Nas obras (bases, lotes, acampamentos): o hash das
 * colunas. Nos veículos: idêntico, gêmeo (de perto) e parecido (de longe). Nos cômodos: o arranjo com o estado, o arranjo, o kit e o
 * conjunto. E o arranjo do posto e o kit da vila. Conta pura.
 */
public final class Assinaturas {
	private Assinaturas() {
	}

	public static long mix(long h, long v) {
		return Povoados.mistura(h ^ (v * 0x9E3779B97F4A7C15L));
	}

	// ============================================================================================== as estruturas
	/** As cinco assinaturas do desenho cru: idêntico, a mesma fachada, a mesma silhueta, a mesma receita, a mesma forma. */
	public record Estrutura(long identico, long fachada, long silhueta, long receita, long forma) {
		public long[] niveis() {
			return new long[] {this.identico, this.fachada, this.silhueta, this.receita, this.forma};
		}
	}

	/** O prédio de frente para o norte, com o mesmo sorteio (o desenho cru sai sem girar). */
	public static Predio canonico(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int w = troca ? p.profundidade() : p.largura();
		int d = troca ? p.largura() : p.profundidade();
		return new Predio(p.tipo(), 0, 0, w - 1, d - 1, p.andares(), p.piso(), p.estilo(), Predio.Frente.NORTE, p.estado(), p.semente());
	}

	/** O desenho cru do prédio, de frente para o norte. */
	public static Volume desenho(Predio p) {
		return Arquiteto.desenhoCruSemA2R(canonico(p)).volume();
	}

	/** A classe de uma peça para a fachada e a receita: sem rumo nem eixo (o vidro X e o Z são o mesmo vidro). */
	static String classe(Peca pc) {
		String n = pc.name();
		if (n.startsWith("VIDRO_QUEBRADO")) {
			return "VIDRO_QUEBRADO";
		}
		if (n.equals("VIDRO_X") || n.equals("VIDRO_Z")) {
			return "VIDRO";
		}
		if (n.startsWith("GRADE_")) {
			return "GRADE";
		}
		if (n.startsWith("TELHA_") && !n.equals("TELHA_LAJE")) {
			return "TELHA";
		}
		if (n.startsWith("ESCADA_")) {
			return "ESCADA";
		}
		if (n.startsWith("LAJE_VIGA")) {
			return "LAJE";
		}
		if (n.startsWith("VIGA_")) {
			return "VIGA";
		}
		return n;
	}

	/** A classe sem a cor nem o estado do vidro (a FORMA: o mesmo arranjo, outra pintura). */
	static String semCor(String c) {
		if (c.startsWith("PAINEL_")) {
			return "PAINEL";
		}
		if (c.startsWith("TOLDO_")) {
			return "TOLDO";
		}
		if (c.startsWith("LONA_")) {
			return "LONA";
		}
		if (c.startsWith("VIDRO")) {
			return "VIDRO";
		}
		if (c.equals("PAREDE_GASTA")) {
			return "PAREDE";
		}
		return c;
	}

	static int faixaDaAltura(int topo) {
		return topo <= 0 ? 0 : topo <= 4 ? 1 : topo <= 8 ? 2 : topo <= 16 ? 3 : topo <= 32 ? 4 : 5;
	}

	/** A silhueta: o mapa de cima 6 x 6 (cada célula, a faixa da altura mais alta da região), do tipo, sem o tamanho, a cor e o material. */
	static long silhueta(Predio p, Volume v) {
		int[][] m = new int[6][6];
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				int topo = 0;
				for (int y = v.altura - 1; y >= 1; y--) {
					if (v.em(x, y, z).solida()) {
						topo = y;
						break;
					}
				}
				int i = x * 6 / v.largura;
				int j = z * 6 / v.profundidade;
				m[i][j] = Math.max(m[i][j], faixaDaAltura(topo));
			}
		}
		long h = mix(17, p.tipo().ordinal());
		for (int[] l : m) {
			for (int k : l) {
				h = mix(h, k);
			}
		}
		return h;
	}

	/** As assinaturas do prédio pelo desenho cru dele (já de frente para o norte: Assinaturas.desenho). */
	public static Estrutura estrutura(Predio p, Volume v) {
		long h0 = mix(mix(mix(p.tipo().ordinal(), p.estilo().ordinal()), v.largura * 1000L + v.profundidade), v.altura);
		Set<String> presentes = new TreeSet<>();
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca pc = v.em(x, y, z);
					h0 = mix(h0, pc.ordinal() * 4L + v.rumo(x, y, z));
					if (pc.solida()) {
						presentes.add(classe(pc));
					}
				}
			}
		}
		long h1 = mix(mix(p.tipo().ordinal(), p.estilo().ordinal()), v.largura);
		for (int y = 1; y < v.altura; y++) {
			for (int x = 0; x < v.largura; x++) {
				String k = "";
				for (int z = 0; z < v.profundidade; z++) {
					Peca pc = v.em(x, y, z);
					if (pc.solida()) {
						k = classe(pc);
						break;
					}
				}
				h1 = mix(h1, k.hashCode());
			}
		}
		long h2 = mix(mix(mix(p.tipo().ordinal(), p.estilo().ordinal()), p.andares()), (v.largura / 4) * 100L + v.profundidade / 4);
		long h3 = mix(mix(p.tipo().ordinal(), p.andares()), (v.largura / 4) * 100L + v.profundidade / 4);
		Set<String> semCor = new TreeSet<>();
		for (String s : presentes) {
			h2 = mix(h2, s.hashCode());
			semCor.add(semCor(s));
		}
		for (String s : semCor) {
			h3 = mix(h3, s.hashCode());
		}
		return new Estrutura(h0, h1, silhueta(p, v), h2, h3);
	}

	/**
	 * O ARRANJO DO POSTO (o que o jogador reconhece ao parar: ER §4, o repetidor nº 1): o arranjo do desenho (Estabelecimentos.Arranjo), o lado
	 * da loja (o letreiro da loja na metade esquerda ou direita do desenho de frente para o norte) e a oficina (a chapa do teto dela). No
	 * CLASSICO, as 4 caras de antes (a sonda: o lado do totem, que é o oposto ao da loja, e a chapa).
	 */
	public static String arranjoDoPosto(Predio p, Volume v) {
		double soma = 0;
		int n = 0;
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == Peca.LETREIRO_LOJA) {
						soma += x;
						n++;
					}
				}
			}
		}
		String lado = n == 0 ? "sem_loja" : soma / n < (v.largura - 1) / 2.0 ? "esquerda" : "direita";
		return Estabelecimentos.arranjoDoPosto(p).name().toLowerCase(java.util.Locale.ROOT) + ":" + lado + (v.contar(Peca.CHAPA) > 0 ? "+oficina" : "");
	}

	/** Os marcos da vila (o que ela tem de estabelecimento grande). */
	static final Set<Tipo> MARCOS = Set.of(Tipo.IGREJA, Tipo.MERCADO, Tipo.ESCOLA, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.SHOPPING, Tipo.BOMBEIROS,
			Tipo.GALPAO, Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA);

	/** O kit de estabelecimentos grandes da vila (o que a vila tem de marco). */
	public static String kit(List<Predio> predios) {
		Map<String, Integer> n = new TreeMap<>();
		for (Predio p : predios) {
			if (MARCOS.contains(p.tipo())) {
				n.merge(p.tipo().name(), 1, Integer::sum);
			}
		}
		return n.toString();
	}

	/** O kit só com os grandes de quarteirão (sem o banco, a oficina e a feira do comércio de 16/10/2026). */
	public static String kitSemComercio(List<Predio> predios) {
		Map<String, Integer> n = new TreeMap<>();
		for (Predio p : predios) {
			if (MARCOS.contains(p.tipo()) && p.tipo() != Tipo.BANCO && p.tipo() != Tipo.OFICINA && p.tipo() != Tipo.FEIRA) {
				n.merge(p.tipo().name(), 1, Integer::sum);
			}
		}
		return n.toString();
	}

	// ================================================================================================= as obras
	/** O hash das colunas de uma obra pronta (o desenho inteiro). */
	public static long obra(Obra.Pronta o) {
		long h = mix(mix(o.lu(), o.la()), o.lv());
		for (int v = 0; v < o.lv(); v++) {
			for (int u = 0; u < o.lu(); u++) {
				short[] c = o.coluna(u, v);
				if (c == null) {
					continue;
				}
				h = mix(h, u * 7919L + v);
				for (short s : c) {
					h = mix(h, s);
				}
			}
		}
		return h;
	}

	/** O kit de uma obra: quantas células de cada material (os que se reconhecem de longe). */
	public static String kitDaObra(Obra.Pronta o, Set<String> interessa) {
		Map<String, Integer> n = new TreeMap<>();
		for (int v = 0; v < o.lv(); v++) {
			for (int u = 0; u < o.lu(); u++) {
				short[] c = o.coluna(u, v);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					String m = Obra.material(c[i + 1]).name();
					if (interessa.contains(m)) {
						n.merge(m + (m.equals("LONA") ? "#" + (Obra.extra(c[i + 1]) & 1) : ""), 1, Integer::sum);
					}
				}
			}
		}
		return n.toString();
	}

	// =============================================================================================== os veículos
	/** Os tons das cores comuns (Pinturas.TONS), cada um com o grupo dele. */
	static final int[][] TONS = {{0xD8D6CE, 0xE2DFD6, 0xCEC6B0}, {0xA9ABAD, 0xB8B8B3, 0x9A9EA3}, {0x2E2F31, 0x3E3A36, 0x2B3036}, {0x6B6E72, 0x5A5D60, 0x6E7A84},
		{0x8E3328, 0x7A2A2C, 0xA65038}, {0x3F5C80, 0x2E4262, 0x6884A0}, {0x556B4A, 0x3C5646}, {0xB0652F, 0xC47C44}, {0x5E4870, 0x74607E},
		{0xB9788C, 0xC49AA0}};
	static final String[] GRUPOS = {"branco", "prata", "preto", "cinza", "vermelho", "azul", "verde", "laranja", "roxo", "rosa"};

	/** O grupo da cor (o tom comum mais perto); mais de ~36 de qualquer tom comum é a cor de serviço, pela cor grossa. */
	public static int grupo(int cor) {
		int melhor = -1;
		double d = Double.MAX_VALUE;
		for (int g = 0; g < TONS.length; g++) {
			for (int t : TONS[g]) {
				double e = Math.abs((cor >> 16 & 255) - (t >> 16 & 255)) + Math.abs((cor >> 8 & 255) - (t >> 8 & 255)) + Math.abs((cor & 255) - (t & 255));
				if (e < d) {
					d = e;
					melhor = g;
				}
			}
		}
		return d <= 36 ? melhor : 100 + ((cor >> 21 & 7) << 6 | (cor >> 13 & 7) << 3 | (cor >> 5 & 7));
	}

	public static String nomeDoGrupo(int g) {
		return g < 100 ? GRUPOS[g] : "servico";
	}

	static long hash(Object... o) {
		long h = 1469598103934665603L;
		for (Object x : o) {
			h = Povoados.mistura(h ^ (x == null ? 0 : x.hashCode()));
		}
		return h;
	}

	/** O carro como se vê: idêntico (a ficha toda), gêmeo (de perto) e parecido (de longe: o tipo, o grupo da cor, a pose). */
	public static long[] veiculo(Carro c) {
		long id = hash(c.tipo(), c.cor(), c.cor2(), c.ferrugem(), c.vidro(), c.rodas(), c.portaAberta(), c.portaFaltando(), c.amassado(), c.extras(),
				c.postura());
		long gemeo = hash(c.tipo(), grupo(c.cor()), c.cor2() < 0 ? -1 : grupo(c.cor2()), c.ferrugem(), c.rodas(), c.postura(), c.amassado() != 0,
				c.portaAberta() >= 0 || c.portaFaltando() >= 0, c.extras() & 0xFFFFFF);
		long parecido = hash(c.tipo(), grupo(c.cor()), c.postura());
		return new long[] {id, gemeo, parecido};
	}

	// ================================================================================================ os cômodos
	/**
	 * As assinaturas dos cômodos mobiliados de um prédio (o Interiores.de com o Volume pronto: o estrago e tudo): por cômodo com móvel, o
	 * ambiente e {o arranjo com o estado, o arranjo, o kit, o conjunto}. O arranjo fica no quadro do lote (dois iguais girados contam como
	 * diferentes: a medida subestima; ER §1).
	 */
	public static List<Map.Entry<Ambiente, long[]>> comodos(Predio p, Volume v) {
		List<Comodo> comodos = Interiores.comodos(p, v);
		Ambiente[] amb = Interiores.ambientes(p, comodos);
		List<Interiores.Movel> lista = Interiores.de(p, v);
		List<List<Interiores.Movel>> doComodo = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			doComodo.add(new ArrayList<>());
		}
		for (Interiores.Movel m : lista) {
			int lx = m.x() - p.x0();
			int lz = m.z() - p.z0();
			int ly = m.y() - p.piso();
			for (int k = 0; k < comodos.size(); k++) {
				Comodo c = comodos.get(k);
				if (c.y == ly && c.contem(lx, lz)) {
					doComodo.get(k).add(m);
					break;
				}
			}
		}
		List<Map.Entry<Ambiente, long[]>> l = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			List<Interiores.Movel> ms = doComodo.get(k);
			if (ms.isEmpty()) {
				continue;
			}
			Comodo c = comodos.get(k);
			int x0 = Integer.MAX_VALUE;
			int z0 = Integer.MAX_VALUE;
			int x1 = Integer.MIN_VALUE;
			int z1 = Integer.MIN_VALUE;
			for (int i : c.celulas) {
				x0 = Math.min(x0, i % c.largura);
				x1 = Math.max(x1, i % c.largura);
				z0 = Math.min(z0, i / c.largura);
				z1 = Math.max(z1, i / c.largura);
			}
			List<String> arranjoComEstado = new ArrayList<>();
			List<String> arranjo = new ArrayList<>();
			Map<String, Integer> kit = new TreeMap<>();
			Set<String> conjunto = new TreeSet<>();
			for (Interiores.Movel m : ms) {
				int rx = m.x() - p.x0() - x0;
				int rz = m.z() - p.z0() - z0;
				arranjoComEstado.add(m.mobilia() + "@" + rx + "," + rz + "," + m.rumo() + "," + m.estado());
				arranjo.add(m.mobilia() + "@" + rx + "," + rz + "," + m.rumo());
				kit.merge(m.mobilia().name(), 1, Integer::sum);
				conjunto.add(m.mobilia().name());
			}
			Collections.sort(arranjoComEstado);
			Collections.sort(arranjo);
			String forma = amb[k] + ":" + (x1 - x0 + 1) + "x" + (z1 - z0 + 1) + ":" + c.celulas.length;
			l.add(Map.entry(amb[k], new long[] {(forma + arranjoComEstado).hashCode(), (forma + arranjo).hashCode(), (amb[k] + kit.toString()).hashCode(),
				(amb[k] + conjunto.toString()).hashCode()}));
		}
		return l;
	}
}
