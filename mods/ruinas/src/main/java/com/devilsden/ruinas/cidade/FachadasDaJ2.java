package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A REGRA DA J2 DA FACHADA (28/11/2026; a decisão do integrador: "a fachada igual (fora da casa e do sobrado): ela não se repete no alcance
 * da vista. Quando ia repetir, sorteia de novo pela semente"). Com os povoados 30% maiores na área, o medidor viu a mesma fachada em dois
 * prédios do mesmo tipo fora da casa e do sobrado (o limite é 0): dois galpões da mesma metrópole a ~73 blocos um do outro.
 * <p>
 * A FACHADA é a do medidor (o nível 1 das Assinaturas do dev: o tipo, o estilo, a largura do desenho de frente para o norte e, em cada
 * coluna e altura acima do chão, a primeira peça sólida de quem olha da frente, pela classe dela). Dois prédios do mesmo tipo à vista um do
 * outro (as caixas a até ALCANCE: os dois a até os 160 do medidor de um mesmo ponto) não ficam com a mesma: na ordem da lista da planta, o
 * de depois sorteia de novo a semente (a mesma conta, com o sal SAL_DA_FACHADA e a tentativa) até a fachada sair outra, em até TENTATIVAS;
 * sem saída, fica o de antes. Só a semente muda (o lugar, o tamanho, os andares, o estilo, a frente e o estado ficam). A casa e o sobrado
 * ficam de fora (o duro aceita um par deles), e a praça e a rotatória também (o medidor não as conta).
 * <p>
 * SÓ NO MAPA ESCALADO (a escala da área do povoado maior que 1): no mapa de antes, nada muda (as digitais de antes ficam exatas). O
 * desenho só é feito para quem tem com quem repetir: o mesmo tipo, o mesmo estilo e a mesma largura de frente para o norte (o que a
 * fachada lê sem o desenho), à vista.
 */
public final class FachadasDaJ2 {
	/** O sal do novo sorteio da semente (a faixa da J2, 0xA1FA_61NN: o SaisTest). */
	public static final long SAL_DA_FACHADA = 0xA1FA_6120L;
	/** As caixas a até isto contam como "à vista uma da outra": as duas a até os 160 do medidor (Caminhadas.VISTA, no dev) de um ponto. */
	public static final int ALCANCE = 320;
	/** Quantas sementes novas, no máximo, antes de desistir (a fachada que não depende da semente fica a de antes). */
	public static final int TENTATIVAS = 24;

	/**
	 * A CHAVE DOS TESTES (28/11/2026): dentro do semARegra, a regra não roda (o "antes" das plantas do mapa do jogo, no FachadasDaJ2Test: o
	 * gancho no fim do PlantaDaVila.de e do PlantaDaMetropole.de já entrega a planta com ela). A planta pedida aqui dentro tem de ser de um
	 * Rodovias só deste uso (ele guarda as plantas). No jogo, nunca.
	 */
	private static final ThreadLocal<Boolean> SEM_A_REGRA = ThreadLocal.withInitial(() -> false);

	private FachadasDaJ2() {
	}

	/** A conta feita sem a regra (só os testes: a chave SEM_A_REGRA). */
	public static <T> T semARegra(java.util.function.Supplier<T> conta) {
		boolean antes = SEM_A_REGRA.get();
		SEM_A_REGRA.set(true);
		try {
			return conta.get();
		} finally {
			SEM_A_REGRA.set(antes);
		}
	}

	/** O que aconteceu numa planta: os prédios que sortearam de novo e os que não acharam outra fachada. */
	public record Conta(int sorteados, int semSaida) {
		public static final Conta NADA = new Conta(0, 0);
	}

	/** O tipo entra na regra? (fora a casa, o sobrado, a praça e a rotatória) */
	public static boolean entra(Tipo t) {
		return t != Tipo.CASA && t != Tipo.SOBRADO && t != Tipo.PRACA && t != Tipo.ROTATORIA;
	}

	/** A largura do desenho de frente para o norte (a do medidor). */
	static int larguraNoNorte(Predio p) {
		return p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE ? p.profundidade() : p.largura();
	}

	/** O prédio igual com outra semente. */
	static Predio comSemente(Predio p, long semente) {
		return new Predio(p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), p.andares(), p.piso(), p.estilo(), p.frente(), p.estado(), semente);
	}

	/** A semente da tentativa k (de 1 a TENTATIVAS) do prédio de semente 's'. */
	static long semente(long s, int k) {
		return Povoados.mistura(s ^ SAL_DA_FACHADA ^ Povoados.mistura(k));
	}

	static long mix(long h, long v) {
		return Povoados.mistura(h ^ (v * 0x9E3779B97F4A7C15L));
	}

	/** A classe da peça para a fachada (a do medidor: sem o rumo nem o eixo; o vidro X e o Z são o mesmo vidro). */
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

	/**
	 * A FACHADA do prédio, a mesma conta do medidor (Assinaturas.estrutura, o nível 1, no dev; conferida prédio a prédio no teste do dev): o
	 * desenho cru sem as peças da 2R e da 3R, de frente para o norte, e de cada coluna e altura, a primeira peça sólida de quem olha da frente.
	 */
	public static long fachada(Predio p) {
		int w = larguraNoNorte(p);
		int d = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE ? p.largura() : p.profundidade();
		Predio norte = new Predio(p.tipo(), 0, 0, w - 1, d - 1, p.andares(), p.piso(), p.estilo(), Predio.Frente.NORTE, p.estado(), p.semente());
		Volume v = Arquiteto.desenhoCruSemA2R(norte).volume();
		long h = mix(mix(p.tipo().ordinal(), p.estilo().ordinal()), v.largura);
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
				h = mix(h, k.hashCode());
			}
		}
		return h;
	}

	/** A distância entre as caixas dos dois prédios (0 quando encostam). */
	static double entre(Predio a, Predio b) {
		double dx = Math.max(0, Math.max(a.x0() - b.x1(), b.x0() - a.x1()));
		double dz = Math.max(0, Math.max(a.z0() - b.z1(), b.z0() - a.z1()));
		return Math.hypot(dx, dz);
	}

	/**
	 * A REGRA na lista dos prédios da planta da cidade (mexe na lista: troca o Predio que repetiria pelo da semente nova, no mesmo lugar da
	 * lista). No mapa de antes (e dentro do semARegra), nada. Devolve a conta (quantos sortearam de novo, quantos ficaram sem saída).
	 */
	public static Conta naoRepetir(List<Predio> predios, Povoado cidade) {
		if (cidade.escalaDaArea() <= 1 || SEM_A_REGRA.get()) {
			return Conta.NADA;
		}
		// os grupos do que a fachada lê sem o desenho: o tipo, o estilo e a largura de frente para o norte
		Map<String, List<Integer>> grupos = new HashMap<>();
		for (int i = 0; i < predios.size(); i++) {
			Predio p = predios.get(i);
			if (entra(p.tipo())) {
				grupos.computeIfAbsent(p.tipo() + ":" + p.estilo() + ":" + larguraNoNorte(p), k -> new ArrayList<>()).add(i);
			}
		}
		int sorteados = 0;
		int semSaida = 0;
		Map<Integer, Long> fachadas = new HashMap<>();
		for (List<Integer> g : grupos.values()) {
			if (g.size() < 2) {
				continue;
			}
			// na ordem da lista: o de depois olha os de antes do mesmo grupo à vista dele
			for (int a = 1; a < g.size(); a++) {
				int i = g.get(a);
				List<Long> deAntes = new ArrayList<>();
				for (int b = 0; b < a; b++) {
					int j = g.get(b);
					if (entre(predios.get(i), predios.get(j)) <= ALCANCE) {
						deAntes.add(fachadas.computeIfAbsent(j, k -> fachada(predios.get(k))));
					}
				}
				if (deAntes.isEmpty()) {
					continue;
				}
				Predio p = predios.get(i);
				long f = fachadas.computeIfAbsent(i, k -> fachada(p));
				if (!deAntes.contains(f)) {
					continue;
				}
				Predio novo = null;
				for (int k = 1; k <= TENTATIVAS && novo == null; k++) {
					Predio q = comSemente(p, semente(p.semente(), k));
					long fq = fachada(q);
					if (!deAntes.contains(fq)) {
						novo = q;
						fachadas.put(i, fq);
					}
				}
				if (novo == null) {
					semSaida++;
					continue;
				}
				predios.set(i, novo);
				sorteados++;
			}
		}
		return new Conta(sorteados, semSaida);
	}

	/**
	 * A REGRA SÓ NOS PRÉDIOS 'mudaveis' (a revisão da J2, 28/11/2026: a metrópole com a queda de avião, em que a regra roda antes do plano da
	 * queda, que lê as sementes; o comércio vem depois, longe da queda, e os prédios que ele trocou passam por aqui): cada um, na ordem da
	 * lista, olha TODOS os outros do mesmo grupo à vista (antes e depois dele) e, se repetiria a fachada de algum, sorteia de novo a semente
	 * como no naoRepetir. Os outros não mudam. No mapa de antes (e dentro do semARegra), nada.
	 */
	public static Conta naoRepetirSo(List<Predio> predios, Povoado cidade, java.util.SortedSet<Integer> mudaveis) {
		if (cidade.escalaDaArea() <= 1 || SEM_A_REGRA.get() || mudaveis.isEmpty()) {
			return Conta.NADA;
		}
		int sorteados = 0;
		int semSaida = 0;
		Map<Integer, Long> fachadas = new HashMap<>();
		for (int i : mudaveis) {
			Predio p = predios.get(i);
			if (!entra(p.tipo())) {
				continue;
			}
			List<Long> aVista = new ArrayList<>();
			for (int j = 0; j < predios.size(); j++) {
				Predio q = predios.get(j);
				if (j != i && q.tipo() == p.tipo() && q.estilo() == p.estilo() && larguraNoNorte(q) == larguraNoNorte(p) && entre(p, q) <= ALCANCE) {
					aVista.add(fachadas.computeIfAbsent(j, k -> fachada(predios.get(k))));
				}
			}
			if (aVista.isEmpty() || !aVista.contains(fachadas.computeIfAbsent(i, k -> fachada(p)))) {
				continue;
			}
			Predio novo = null;
			for (int k = 1; k <= TENTATIVAS && novo == null; k++) {
				Predio q = comSemente(p, semente(p.semente(), k));
				long fq = fachada(q);
				if (!aVista.contains(fq)) {
					novo = q;
					fachadas.put(i, fq);
				}
			}
			if (novo == null) {
				semSaida++;
				continue;
			}
			predios.set(i, novo);
			sorteados++;
		}
		return new Conta(sorteados, semSaida);
	}

	/** Os índices da lista 'depois' com outro prédio que o da 'antes' no mesmo lugar (os de depois do fim dela também); 'antes' null: nenhum. */
	public static java.util.SortedSet<Integer> trocados(List<Predio> antes, List<Predio> depois) {
		java.util.SortedSet<Integer> s = new java.util.TreeSet<>();
		for (int i = 0; antes != null && i < depois.size(); i++) {
			if (i >= antes.size() || antes.get(i) != depois.get(i)) {
				s.add(i);
			}
		}
		return s;
	}
}
