package com.devilsden.ruinas.cidade;

import java.lang.reflect.Array;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O HASH DE ANTES do M4A2h (10/10/2026; o plano, 5.1, e a crítica, 8): tirado PRIMEIRO, no main, antes de qualquer mudança da queda na
 * metrópole, e guardado como constante nos testes (QuedaNaMetropoleTest; no mod Carros, o QuedasTest e o FrotaSemAQuedaTest). É a prova de
 * que as 19 de cada 20 metrópoles e o ermo não mudam: a planta (os prédios, as explosões, as ruas, as reservas e o metrô), a sinalização e
 * 300 desenhos de 3 metrópoles SEM a queda e de 2 vilas do mundo 11 no chão de relevo; e, no mod Carros, os planos das 940 quedas do ermo e
 * a Frota de uma cidade sem a queda.
 * <p>
 * O hash é o FNV-1a de 64 bits do texto de cada coisa, feito por reflexão, sem toString de objeto (o toString de um array é o endereço, e o
 * hashCode de um enum muda de uma execução para outra): os records pelos componentes, as listas em ordem, os conjuntos e os mapas ordenados
 * pelo texto, os doubles pelos bits, os enums pelo nome; uma classe que não é record nem coleção entra pelo toString só se ela o declara (a
 * Queda das Ruínas), senão só pelo nome. Os componentes de tempo (ms, tempos) ficam de fora: mudam a cada execução. O raio sorteado do
 * Povoado (a J2, 26/11/2026) fica de fora quando é o próprio raio (o mundo de antes): o texto das digitais é o de antes da J2, letra a
 * letra; no mundo escalado (o raio sorteado menor que o disco), ele entra.
 * <p>
 * As 3 metrópoles saem do sorteio da queda com o sal e o canal que a parte a escolheu ANTES de escrever a queda (SAL e C_TEM, iguais aos da
 * QuedaNaMetropole: o QuedaNaMetropoleTest confere): a primeira sem a queda, na ordem das células, de raio 492 ou mais (com aeroporto), a
 * primeira de 465 a 491 (com metrô) e a primeira abaixo de 465.
 */
public final class HashDeAntes {
	/** O sal e o canal do dado "tem queda" (QuedaNaMetropole.SAL_QUEDA_NA_METROPOLE e C_TEM), escolhidos antes da queda. */
	public static final long SAL = 0x0E7A_C1DA_DE5A_1650L;
	public static final long C_TEM = 1650;
	public static final double CHANCE = 0.05;
	/** O mundo do hash (o sal dos vulcões; o dos povoados sai dele, como no jogo). */
	public static final long MUNDO = 11;
	public static final double[] PESOS = {25, 25, 25, 25};
	private static final Set<String> SEM = Set.of("ms", "tempos");

	private HashDeAntes() {
	}

	// ------------------------------------------------------------------------------------------------- o hash
	/** O FNV-1a de 64 bits do texto das coisas, na ordem. */
	public static long hash(Object... coisas) {
		long[] h = {0xcbf29ce484222325L};
		for (Object o : coisas) {
			escrever(h, o);
			somar(h, "|");
		}
		return h[0];
	}

	private static void somar(long[] h, String s) {
		for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
			h[0] ^= b & 0xFF;
			h[0] *= 0x100000001b3L;
		}
	}

	/** O texto de uma coisa (o mesmo do hash), para os conjuntos e os mapas se ordenarem. */
	static String texto(Object o) {
		StringBuilder t = new StringBuilder();
		long[] h = {0};
		escrever(h, o, t);
		return t.toString();
	}

	private static void escrever(long[] h, Object o) {
		StringBuilder t = new StringBuilder();
		escrever(h, o, t);
		somar(h, t.toString());
	}

	private static void escrever(long[] h, Object o, StringBuilder t) {
		if (o == null) {
			t.append("null");
		} else if (o instanceof String s) {
			t.append('"').append(s).append('"');
		} else if (o instanceof Double d) {
			t.append("d").append(Long.toHexString(Double.doubleToLongBits(d)));
		} else if (o instanceof Float f) {
			t.append("f").append(Integer.toHexString(Float.floatToIntBits(f)));
		} else if (o instanceof Number || o instanceof Boolean || o instanceof Character) {
			t.append(o);
		} else if (o instanceof Enum<?> e) {
			t.append(e.name());
		} else if (o.getClass().isRecord()) {
			t.append(o.getClass().getSimpleName()).append('(');
			for (RecordComponent c : o.getClass().getRecordComponents()) {
				if (SEM.contains(c.getName())) {
					continue;
				}
				// a J2: o componente novo do Povoado não muda o texto do mundo de antes (as digitais)
				if (o instanceof com.devilsden.ruinas.povoado.Povoados.Povoado p && "raioSorteado".equals(c.getName()) && p.raioSorteado() == p.raio()) {
					continue;
				}
				t.append(c.getName()).append('=');
				try {
					c.getAccessor().setAccessible(true);
					escrever(h, c.getAccessor().invoke(o), t);
				} catch (ReflectiveOperationException ex) {
					throw new IllegalStateException(ex);
				}
				t.append(',');
			}
			t.append(')');
		} else if (o instanceof Set<?> s) {
			List<String> partes = new ArrayList<>();
			for (Object e : s) {
				partes.add(texto(e));
			}
			partes.sort(null);
			t.append('{').append(String.join(",", partes)).append('}');
		} else if (o instanceof Map<?, ?> m) {
			List<String> partes = new ArrayList<>();
			for (Map.Entry<?, ?> e : m.entrySet()) {
				partes.add(texto(e.getKey()) + ":" + texto(e.getValue()));
			}
			partes.sort(null);
			t.append('{').append(String.join(",", partes)).append('}');
		} else if (o instanceof Collection<?> c) {
			t.append('[');
			for (Object e : c) {
				escrever(h, e, t);
				t.append(',');
			}
			t.append(']');
		} else if (o.getClass().isArray()) {
			t.append('[');
			for (int i = 0; i < Array.getLength(o); i++) {
				escrever(h, Array.get(o, i), t);
				t.append(',');
			}
			t.append(']');
		} else if (o instanceof Volume v) {
			t.append("Volume(").append(v.largura).append('x').append(v.altura).append('x').append(v.profundidade).append(':');
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						t.append(v.em(x, y, z).ordinal()).append('/').append(v.rumo(x, y, z)).append(' ');
					}
				}
			}
			t.append(')');
		} else {
			boolean declara;
			try {
				declara = o.getClass().getMethod("toString").getDeclaringClass() != Object.class;
			} catch (NoSuchMethodException ex) {
				declara = false;
			}
			t.append(o.getClass().getSimpleName()).append(declara ? "<" + o + ">" : "");
		}
	}

	// ------------------------------------------------------------------------------------------- o mundo do hash
	public static Povoados povoados(long sal) {
		return new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
	}

	public static Ferrovias.Vulcoes vulcoes(long sal) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	/**
	 * O mundo 11 no chão de relevo, pelo Rodovias de verdade (o caminho do jogo: a planta pelo plantaDaMetropole), SEM O M4A3 (16/10/2026:
	 * os bloqueios policiais mudam a sinalização e a Frota das cidades de propósito; desde 16/10/2026 o presídio fica fora delas, e a planta
	 * de toda metrópole com o M4A3 é a de antes: o asOutrasDezenoveFicamIguais e o PresidiosTest). E sem o comércio (16/10/2026), pelo
	 * comOM4A3.
	 */
	public static Rodovias mundo() {
		return comOM4A3().semM4A3();
	}

	/**
	 * O mesmo mundo 11 COM o M4A3 (o presídio fora das cidades e os bloqueios): a prova de que a planta da cidade sai igual. Sem o comércio
	 * (16/10/2026: o banco, a oficina e a feira mudam as cidades de propósito; o limite deles tem as provas próprias, o ComercioNaCidadeTest).
	 * Sem a parte 3 da frente 1R (18/10/2026: a vocação muda as vilas de propósito, e os desenhos das vilas com elas; o limite tem as provas
	 * próprias: o PlantaDaVilaTest, o HidrantesTest, o PainelDeAnuncioTest e o PrediosDoAeroportoTest).
	 */
	public static Rodovias comOM4A3() {
		return new Rodovias(povoados(MUNDO), RelevoDeMentira::chao, vulcoes(MUNDO), (x, z) -> PESOS).semComercio().semParte3();
	}

	/** O mundo 11 do jogo, com tudo: o M4A3, o comércio (16/10/2026; o ComercioNaCidadeTest compara com o comOM4A3) e a parte 3 (18/10/2026). */
	public static Rodovias comTudo() {
		return new Rodovias(povoados(MUNDO), RelevoDeMentira::chao, vulcoes(MUNDO), (x, z) -> PESOS);
	}

	/** A metrópole tem a queda (o dado com o sal e o canal escolhidos antes)? */
	public static boolean temQueda(Povoados p, Povoado m) {
		return p.dado(Povoados.mistura(m.semente() ^ SAL), C_TEM, 0) < CHANCE;
	}

	/** As 3 metrópoles sem a queda do hash (ver a doc da classe) e as 2 vilas: a ordem das células, até 16 × 16. */
	public static List<Povoado> cidades(Rodovias r) {
		Povoados p = r.povoados();
		Povoado comAeroporto = null;
		Povoado comMetro = null;
		Povoado pequena = null;
		List<Povoado> vilas = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m == null || temQueda(p, m)) {
					continue;
				}
				if (m.raio() >= 492 && comAeroporto == null) {
					comAeroporto = m;
				} else if (m.raio() >= 465 && m.raio() < 492 && comMetro == null) {
					comMetro = m;
				} else if (m.raio() < 465 && pequena == null) {
					pequena = m;
				}
			}
		}
		for (int cx = 0; cx < 48 && vilas.size() < 2; cx++) {
			for (int cz = 0; cz < 48 && vilas.size() < 2; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					vilas.add(v);
				}
			}
		}
		return List.of(comAeroporto, comMetro, pequena, vilas.get(0), vilas.get(1));
	}

	/** O hash da planta da metrópole: os prédios, as explosões, as ruas, as reservas e o metrô. */
	public static long daPlanta(PlantaDaMetropole pl) {
		PlantaDoMetro metro = pl.metro();
		return hash(pl.q(), pl.predios(), pl.explosoes(), pl.ruas(), pl.reservas(), metro == null ? null : metro.linhas(),
				metro == null ? null : metro.estacoes(), metro == null ? null : metro.acessos(), metro == null ? null : metro.desabamentos());
	}

	/** O hash da sinalização da cidade: os objetos (o tipo, o estado, os blocos). */
	public static long daSinalizacao(Sinalizacao s) {
		return hash(s.objetos());
	}

	/**
	 * Os 300 desenhos: de cada uma das 3 metrópoles, 80 prédios espalhados pela lista (o passo da lista, sem o centro da rotatória); de cada
	 * vila, 30 (ou todos, se tiver menos, e o resto das metrópoles completa os 300). O desenho é o Arquiteto.projetar com as explosões da planta.
	 */
	public static List<Volume> desenhos(Rodovias r, List<Povoado> cidades) {
		List<Volume> vs = new ArrayList<>();
		int falta = 0;
		for (int k = 3; k < 5; k++) {
			PlantaDaVila v = r.planta(cidades.get(k));
			List<Predio> ps = v.predios();
			int n = Math.min(30, ps.size());
			falta += 30 - n;
			for (int i = 0; i < n; i++) {
				Predio p = ps.get(i * ps.size() / n);
				vs.add(Arquiteto.projetar(p, v.explosoes()));
			}
		}
		for (int k = 0; k < 3; k++) {
			PlantaDaMetropole pl = r.plantaDaMetropole(cidades.get(k));
			List<Predio> ps = new ArrayList<>();
			for (Predio p : pl.predios()) {
				if (p.tipo() != Predio.Tipo.ROTATORIA) {
					ps.add(p);
				}
			}
			int n = 80 + (k == 0 ? falta : 0);
			for (int i = 0; i < n; i++) {
				Predio p = ps.get(i * ps.size() / n);
				vs.add(Arquiteto.projetar(p, pl.explosoes()));
			}
		}
		return vs;
	}
}
