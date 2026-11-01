package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Pilha;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS MÁQUINAS DA MINA DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026; a lista §3.7: a base 9, a escavadeira_hidraulica IN 37 ⚑, a
 * pa_carregadeira IN 38 ⚑, e os acréscimos +3C do fora de estrada: a caçamba basculada e o pneu gigante ao lado do sem pneu). A mina é das
 * Ruínas (a 1M; a 3O pôs as peças dela): daqui só se LÊ a planta (as pilhas, a cava, o chão e o topo de cada coluna, as obras, as correias, as
 * leiras, os matacões e o mato, os lugares dos caminhões) e se acha o lugar de cada máquina na REGRA DO CHÃO DA OBRA (a mesma da 3O: a coluna
 * do tipo certo, no topo da planta, sem obra, sem correia, sem leira, sem matacão, sem mato, sem pilha e sem outro veículo):
 * <ul>
 * <li>a ESCAVADEIRA no pé da pilha de desmonte, no fundo da cava (uma por mina): no DESCANSO (a caçamba de chapa no chão), CAVANDO (os dentes
 * na pilha), SEM A CAÇAMBA (os pinos vazios: a caçamba solta é da 4R) ou com a LANÇA PARTIDA no chão; e, com o caminhão carregado no fundo, a
 * segunda, CARREGANDO (a casa girada para ele, a caçamba no alto sobre a dele: o último carregamento). A casa girada de 0 a 180 graus;</li>
 * <li>a PÁ CARREGADEIRA na frente de uma pilha de brita do pátio (uma por mina; a segunda em 45% das grandes): ENFIADA NA PILHA COMIDA (a
 * caçamba na parede cortada), com a caçamba NO CHÃO (cheia de brita em 25%) ou LEVANTADA, SEM A CAÇAMBA; a junta virada; SEM UMA RODA (o
 * calço, o pneu gigante deitado ao lado);</li>
 * <li>o FORA DE ESTRADA de antes: o PARADO com a caçamba BASCULADA (15%); o SEM PNEU sem o pneu da frente esquerda, o eixo no calço, e o pneu
 * gigante da 3O deitado ao lado.</li>
 * </ul>
 * As juntas são as do modelo (lab/veiculos/escavadeira_hidraulica.py e pa_carregadeira.py: os pivôs e a pose do arquivo aqui embaixo, o
 * Frente3CTest confere com o .bbmodel); a pose que fura o chão é recusada (a máquina sai noutra). Conta pura pela semente da mina (o sal
 * SAL): a mesma mina dá as mesmas máquinas em qualquer chunk. Sem a 3C (RegraDa3C), nada.
 */
public final class NaMineradora3C {
	/** O sal das máquinas da 3C na mina. */
	public static final long SAL = 0xCA77_0070L;
	/** O sal dos caminhões de antes (a basculada, o sem pneu). */
	public static final long SAL_DOS_CAMINHOES = 0xCA77_0071L;
	/** Até onde (blocos) do meio de uma máquina vai a pose dela (a lança da escavadeira, a caçamba da pá, o pneu ao lado). */
	static final int ALCANCE = 11;

	/** A máquina posta: o veículo, a pose (a base 9) e a cena. */
	public record Maquina(Carro carro, Mecanismo mecanismo, String cena) {
	}

	/** O pneu gigante deitado no chão (a 3O: BlocosDaMineradora.PNEU_GIGANTE): a coluna de cada uma das 4 partes, o y e a forma. */
	public record Pneu(int x, int y, int z, int parte, int forma) {
	}

	/** O que a 3C põe numa mina: as máquinas, os caminhões de antes trocados (o sem pneu com o calço), as poses e os pneus. */
	public record DaMina(List<Maquina> maquinas, Map<Carro, Carro> trocas, Map<Carro, Mecanismo> poses, List<Pneu> pneus) {
		static final DaMina NADA = new DaMina(List.of(), Map.of(), Map.of(), List.of());
	}

	private NaMineradora3C() {
	}

	// ============================================================================================ a escavadeira (o modelo: escavadeira_hidraulica.py)
	/** A geometria da escavadeira (px, no espaço do gerador: a frente em -z), a do .bbmodel. */
	public static final class Escavadeira {
		public static final double[] PIVO_LANCA = {4, 26, -16};
		public static final double L_LANCA = 92;
		public static final double L_BRACO = 46;
		public static final double ROT_LANCA = 38;
		public static final double ROT_BRACO = -118;
		public static final double ROT_CACAMBA = -52;
		/** Os cantos da caçamba (dy, dz em relação ao pivô dela, no arquivo reto): o fundo de trás, o fundo da frente, a ponta dos dentes, o alto. */
		static final double[][] CACAMBA = {{-8, -4}, {-8, -22}, {-7, -25}, {4, -1}, {2, -20}};
		/** O raio do giro da casa (px: o canto do contrapeso). */
		static final double RAIO_DA_CASA = 46;

		private Escavadeira() {
		}

		/**
		 * Onde vai (px, no veículo) o ponto (dy, dz) da caçamba (em relação ao pivô dela, no arquivo reto), com as juntas: a conta do
		 * CarroRenderer (a lança, o braço e a caçamba giram a ponta da frente para cima; a casa leva a ponta da frente para +x).
		 */
		public static double[] ponto(Mecanismo.Base9 b, double dy, double dz) {
			double t1 = Math.toRadians(ROT_LANCA + b.lanca());
			double t2 = t1 + Math.toRadians(ROT_BRACO + b.braco());
			double t3 = t2 + Math.toRadians(ROT_CACAMBA + b.cacamba());
			double y = PIVO_LANCA[1] + L_LANCA * Math.sin(t1) + L_BRACO * Math.sin(t2) + dy * Math.cos(t3) - dz * Math.sin(t3);
			double z = PIVO_LANCA[2] - L_LANCA * Math.cos(t1) - L_BRACO * Math.cos(t2) + dy * Math.sin(t3) + dz * Math.cos(t3);
			return girar(PIVO_LANCA[0], y, z, b.giroCasa());
		}

		/** A ponta da lança (px, no veículo): o pivô do braço. */
		public static double[] pontaDaLanca(Mecanismo.Base9 b) {
			double t1 = Math.toRadians(ROT_LANCA + b.lanca());
			return girar(PIVO_LANCA[0], PIVO_LANCA[1] + L_LANCA * Math.sin(t1), PIVO_LANCA[2] - L_LANCA * Math.cos(t1), b.giroCasa());
		}

		/** O pivô da caçamba (px, no veículo). */
		public static double[] pontaDoBraco(Mecanismo.Base9 b) {
			return ponto(b, 0, 0);
		}

		/**
		 * As juntas que levam o pivô da caçamba à distância 'd' (px, na horizontal, para a frente do pé da lança) e à altura 'dh' (px, do pé da
		 * lança), com a caçamba no ângulo 'cacamba' (graus, absoluto: 0 de chapa, a boca para cima): o cotovelo para cima; null se não alcança.
		 */
		public static Mecanismo.Base9 alcancar(double giroCasa, double d, double dh, double cacamba, int faltando) {
			double r = Math.hypot(d, dh);
			if (r > L_LANCA + L_BRACO - 1 || r < L_LANCA - L_BRACO + 1) {
				return null;
			}
			double a = Math.acos((L_LANCA * L_LANCA + r * r - L_BRACO * L_BRACO) / (2 * L_LANCA * r));
			double t1 = Math.atan2(dh, d) + a;
			double t2 = Math.atan2(dh - L_LANCA * Math.sin(t1), d - L_LANCA * Math.cos(t1));
			double lanca = Math.toDegrees(t1) - ROT_LANCA;
			double braco = Math.toDegrees(t2 - t1) - ROT_BRACO;
			double cac = cacamba - Math.toDegrees(t2) - ROT_CACAMBA;
			while (cac > 180) {
				cac -= 360;
			}
			while (cac < -180) {
				cac += 360;
			}
			if (lanca < Mecanismo.Base9.LANCA_MINIMA || lanca > Mecanismo.Base9.LANCA_MAXIMA || Math.abs(braco) > Mecanismo.Base9.BRACO_MAXIMO) {
				return null;
			}
			return Mecanismo.Base9.juntas((float) giroCasa, (float) lanca, (float) braco, (float) cac, faltando);
		}

		/** O ponto mais baixo (px, no veículo) da ponta da lança, do braço e da caçamba (a pose que fura o chão: abaixo de 0). */
		public static double maisBaixo(Mecanismo.Base9 b, boolean comCacamba) {
			double menor = pontaDaLanca(b)[1] - 5;
			menor = Math.min(menor, pontaDoBraco(b)[1] - 4);
			if (comCacamba) {
				for (double[] k : CACAMBA) {
					menor = Math.min(menor, ponto(b, k[0], k[1])[1]);
				}
			}
			return menor;
		}
	}

	// ============================================================================================ a pá carregadeira (o modelo: pa_carregadeira.py)
	/** A geometria da pá carregadeira (px), a do .bbmodel. */
	public static final class Pa {
		public static final double JUNTA_Z = -6;
		public static final double[] PIVO_BRACOS = {0, 36, -14};
		public static final double L_BRACOS = 56;
		public static final double ROT_BRACOS = -30;
		public static final double ROT_CACAMBA = 30;
		/** Os cantos da caçamba (dy, dz em relação ao pivô dela, no arquivo reto): o fundo de trás, o fundo da frente, a lâmina, o alto. */
		static final double[][] CACAMBA = {{-8, -2}, {-8, -22}, {-7, -24}, {10, 0}};
		/** A meia largura da caçamba (px). */
		static final double MEIA_CACAMBA = 26;

		private Pa() {
		}

		/** Onde vai (px, no veículo) o ponto (dy, dz) da caçamba, com os braços, a caçamba e a articulação. */
		public static double[] ponto(Mecanismo.Base9 b, double dx, double dy, double dz) {
			double t1 = Math.toRadians(ROT_BRACOS + b.lanca());
			double t3 = t1 + Math.toRadians(ROT_CACAMBA + b.cacamba());
			double y = PIVO_BRACOS[1] + L_BRACOS * Math.sin(t1) + dy * Math.cos(t3) - dz * Math.sin(t3);
			double z = PIVO_BRACOS[2] - L_BRACOS * Math.cos(t1) + dy * Math.sin(t3) + dz * Math.cos(t3);
			double[] p = girar(dx, y, z - JUNTA_Z, b.articulacao());
			p[2] += JUNTA_Z;
			return p;
		}

		/** O ponto mais baixo (px) da caçamba. */
		public static double maisBaixo(Mecanismo.Base9 b) {
			double menor = Double.MAX_VALUE;
			for (double[] k : CACAMBA) {
				menor = Math.min(menor, ponto(b, 0, k[0], k[1])[1]);
			}
			return menor;
		}
	}

	/** O giro em volta do eixo vertical (graus; o positivo leva a ponta da frente, -z, para +x): {x, y, z}. */
	static double[] girar(double x, double y, double z, double graus) {
		double a = Math.toRadians(graus);
		double c = Math.cos(a);
		double s = Math.sin(a);
		return new double[] {x * c - z * s, y, x * s + z * c};
	}

	// ============================================================================================ o lugar no mundo
	/** O que a 3C põe nas minas que encostam no retângulo (alargado do alcance). */
	public static List<DaMina> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		if (!RegraDa3C.ativa()) {
			return List.of();
		}
		MineradorasDoMundo minas = MineradorasDoMundo.de(rodovias);
		List<DaMina> l = new ArrayList<>();
		for (PlantaDaMineradora p : minas.perto(x0 - ALCANCE, z0 - ALCANCE, x1 + ALCANCE, z1 + ALCANCE, 0)) {
			l.add(daMina(minas, p));
		}
		return l;
	}

	/** A semente da frota da mina (a cor), a mesma do NaMineradora (pelo primeiro caminhão; sem caminhão, pelo canto do sítio). */
	static long frotaDaMina(MineradorasDoMundo minas, PlantaDaMineradora p) {
		if (!p.lugaresDoCaminhao().isEmpty()) {
			return NaMineradora.daMina(minas, p.lugaresDoCaminhao().get(0));
		}
		return Povoados.mistura(((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL) ^ NaMineradora.SAL);
	}

	/** As contas guardadas por mina (o canto do sítio): a câmera do /dd e os chunks da mina não refazem a busca dos lugares. */
	private static final java.util.Map<Long, DaMina> GUARDADAS = new java.util.concurrent.ConcurrentHashMap<>();

	static void esquecer() {
		GUARDADAS.clear();
	}

	/** As máquinas, as trocas, as poses e os pneus de uma mina, guardados. Conta pura. */
	public static DaMina daMina(MineradorasDoMundo minas, PlantaDaMineradora p) {
		if (GUARDADAS.size() > 512) {
			GUARDADAS.clear();
		}
		long k = ((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL);
		DaMina d = GUARDADAS.get(k);
		if (d == null) {
			d = calcular(minas, p);
			GUARDADAS.putIfAbsent(k, d);
		}
		return d;
	}

	private static DaMina calcular(MineradorasDoMundo minas, PlantaDaMineradora p) {
		Povoados povo = minas.povoados();
		long semente = Povoados.mistura(((long) p.sitio().x0() << 32) ^ (p.sitio().z0() & 0xFFFFFFFFL) ^ SAL);
		SplittableRandom r = new SplittableRandom(semente);
		Ocupado oc = new Ocupado(p, povo);
		List<Maquina> maquinas = new ArrayList<>();
		Map<Carro, Carro> trocas = new HashMap<>();
		Map<Carro, Mecanismo> poses = new HashMap<>();
		List<Pneu> pneus = new ArrayList<>();
		// os caminhões de antes: as pegadas ocupadas; a basculada e o sem pneu
		Set<Integer> numeros = new HashSet<>();
		long frota = 0;
		List<Carro> caminhoes = new ArrayList<>();
		for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
			Carro c = NaMineradora.caminhao(l, NaMineradora.daMina(minas, l));
			frota = frota == 0 ? c.cor() : frota;
			numeros.add(l.frota());
			caminhoes.add(c);
			oc.veiculo(c);
		}
		for (int i = 0; i < caminhoes.size(); i++) {
			LugarDoCaminhao l = p.lugaresDoCaminhao().get(i);
			Carro c = caminhoes.get(i);
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DOS_CAMINHOES));
			double dado = q.nextDouble();
			if (l.cena() == Cena.PARADO && dado < 0.15) {
				// a caçamba BASCULADA (presa no alto: de 35 a 52 graus)
				poses.put(c, Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 35 + q.nextInt(18), 0)));
			} else if (l.cena() == Cena.SEM_PNEU) {
				Carro novo = c.comPintura(c.cor(), c.cor2(), c.extras() | c.tipo().bit("pneu_calco"));
				trocas.put(c, novo);
				poses.put(novo, Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1)));
				List<Pneu> pn = pneuAoLado(p, oc, novo, -56, -42, q);
				pneus.addAll(pn);
			}
		}
		Pinturas.Pintura pintura = Pinturas.foraDeEstrada(frotaDaMina(minas, p), new SplittableRandom(semente));
		// a ESCAVADEIRA no pé da pilha de desmonte
		Pilha desmonte = null;
		for (Pilha pl : p.pilhas()) {
			if (pl.base() < p.altura()) {
				desmonte = pl;
				break;
			}
		}
		// o teto de 80% (nenhum detalhe em todos os lugares dele: a máquina define a mina, mas não está em todas)
		boolean comEscavadeira = r.nextDouble() < 0.76;
		boolean comPa = r.nextDouble() < 0.72;
		if (desmonte != null && comEscavadeira) {
			Maquina m = escavadeiraNoDesmonte(p, oc, desmonte, r, pintura, numeros);
			if (m != null) {
				maquinas.add(m);
			}
		}
		// a segunda, carregando o caminhão do fundo da cava
		for (int i = 0; i < caminhoes.size(); i++) {
			LugarDoCaminhao l = p.lugaresDoCaminhao().get(i);
			if (comEscavadeira && l.cena() == Cena.CARREGADO && l.y() == p.fundoDaCava() + 1 && r.nextDouble() < (p.sitio().grande() ? 0.6 : 0.3)) {
				Maquina m = escavadeiraCarregando(p, oc, caminhoes.get(i), r, pintura, numeros);
				if (m != null) {
					maquinas.add(m);
				}
				break;
			}
		}
		// a PÁ CARREGADEIRA na frente das pilhas de brita (a de corte primeiro)
		List<Pilha> doPatio = new ArrayList<>();
		for (Pilha pl : p.pilhas()) {
			if (pl.base() >= p.altura()) {
				doPatio.add(pl);
			}
		}
		doPatio.sort((a, b) -> Boolean.compare(b.ladoComido() >= 0, a.ladoComido() >= 0));
		int pas = !comPa ? 0 : p.sitio().grande() && r.nextDouble() < 0.45 ? 2 : 1;
		for (int k = 0; k < doPatio.size() && pas > 0; k++) {
			Maquina m = paNaPilha(p, oc, doPatio.get(k), r, pintura, numeros, pneus);
			if (m != null) {
				maquinas.add(m);
				pas--;
			}
		}
		for (Maquina m : maquinas) {
			poses.put(m.carro(), m.mecanismo());
		}
		return new DaMina(maquinas, trocas, poses, pneus);
	}

	/** O meio no mundo {x, z} do ponto local (u, v) da planta (a coluna local (iu, iv) tem o meio em iu + 0,5). */
	static double[] noMundo(PlantaDaMineradora p, double u, double v) {
		int iu = (int) Math.floor(u);
		int iv = (int) Math.floor(v);
		int[] a = p.mundoLocal(iu, iv);
		int[] bu = p.mundoLocal(iu + 1, iv);
		int[] bv = p.mundoLocal(iu, iv + 1);
		double fu = u - iu - 0.5;
		double fv = v - iv - 0.5;
		return new double[] {a[0] + 0.5 + (bu[0] - a[0]) * fu + (bv[0] - a[0]) * fv, a[1] + 0.5 + (bu[1] - a[1]) * fu + (bv[1] - a[1]) * fv};
	}

	/** O rumo do jogo (0 sul, 90 oeste, 180 norte, 270 leste) de quem olha na direção (dx, dz) do mundo. */
	static float rumoPara(double dx, double dz) {
		return (float) ((Math.toDegrees(Math.atan2(-dx, dz)) + 360) % 360);
	}

	/** Um número da frota que a mina ainda não tem (de 1 a 99). */
	static int numero(Set<Integer> usados, SplittableRandom r) {
		int n = 1 + r.nextInt(99);
		while (usados.contains(n)) {
			n = n % 99 + 1;
		}
		usados.add(n);
		return n;
	}

	/** A máquina na pose: a pintura da frota da mina, o número, a ferrugem e o vidro sorteados. */
	static Carro maquina(TipoDeCarro t, double x, double z, int chao, float rumo, Pinturas.Pintura frota, int numero, int extras, SplittableRandom r) {
		Frota.Sorteio so = Frota.sorteio(r, 0, false);
		int e = extras | NaMineradora.numero(t, numero);
		return new Carro(t, x, z, chao, rumo, 0, 0, Postura.Apoio.CHAO, frota.cor(), frota.cor(), so.ferrugem(), r.nextDouble() < 0.4 ? 2 : so.vidro(), 0, -1, -1,
				0, e, 0, so.semente());
	}

	/** As colunas de um ponto do veículo (px, no espaço do modelo) no mundo: {x, y, z} (blocos). */
	static double[] noMundo(Carro c, double[] px) {
		double[] w = Postura.matriz(c).noMundo(px[0] / 16.0, px[1] / 16.0, px[2] / 16.0);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	private static Maquina escavadeiraNoDesmonte(PlantaDaMineradora p, Ocupado oc, Pilha pl, SplittableRandom r, Pinturas.Pintura frota, Set<Integer> numeros) {
		double[] cen = noMundo(p, pl.u(), pl.v());
		double raio = pl.altura() * pl.talude();
		int chao = pl.base() + 1;
		double dado = r.nextDouble();
		String cena = dado < 0.45 ? "descanso" : dado < 0.74 ? "cavando" : dado < 0.88 ? "sem_cacamba" : "lanca_partida";
		double giro0 = r.nextDouble() * 360;
		for (int k = 0; k < 16; k++) {
			double ang = Math.toRadians(giro0 + k * 22.5);
			double dist = raio + 5.5 + r.nextDouble() * 1.0;
			double x = cen[0] + Math.sin(ang) * dist;
			double z = cen[1] + Math.cos(ang) * dist;
			// o rumo das esteiras: qualquer um; a casa gira para a pilha (cavando) ou para longe dela (o descanso)
			float rumo = (float) (r.nextDouble() * 360);
			Carro c0 = maquina(TipoDeCarro.ESCAVADEIRA_HIDRAULICA, x, z, chao, rumo, frota, 0, 0, new SplittableRandom(r.nextLong()));
			if (!oc.livre(c0, chao, Escavadeira.RAIO_DA_CASA / 16.0 + 0.3, Set.of(Chao.CAVA))) {
				continue;
			}
			double paraPilha = giroPara(c0, cen[0], cen[1]);
			Mecanismo.Base9 b = switch (cena) {
				case "cavando" -> {
					// os dentes 1,2 bloco para dentro do pé da pilha, na altura da pilha ali (a caçamba a -65 graus: os dentes 25,6 px abaixo do
					// pivô dela e 4,2 px para a frente)
					double dentro = dist - raio + 1.2;
					double sup = Math.min(pl.altura(), 1.2 / pl.talude()) * 16;
					yield Escavadeira.alcancar(paraPilha, dentro * 16 + Escavadeira.PIVO_LANCA[2] - 4.2, sup + 22 - Escavadeira.PIVO_LANCA[1], -65, 0);
				}
				// a lança partida: a lança deitada até o chão, o braço estendido no chão na frente, a caçamba de chapa
				case "lanca_partida" -> Mecanismo.Base9.juntas((float) (paraPilha + 40 + r.nextDouble() * 100), -51, 134, 49, 0);
				default -> {
					double giro = paraPilha + 70 + r.nextDouble() * 220;
					yield Escavadeira.alcancar(giro, 78 + r.nextDouble() * 22, 8.5 - Escavadeira.PIVO_LANCA[1], 0, cena.equals("sem_cacamba") ? 1 : 0);
				}
			};
			if (b == null) {
				continue;
			}
			if (cena.equals("sem_cacamba")) {
				// sem a caçamba: o braço recolhido, a ponta no ar (os pinos vazios à vista)
				b = Mecanismo.Base9.juntas(b.giroCasa(), -8, -10, 0, 1);
			}
			Carro c = c0.comPintura(c0.cor(), c0.cor2(), c0.extras() | NaMineradora.numero(TipoDeCarro.ESCAVADEIRA_HIDRAULICA, numero(numeros, r))
					| (cena.equals("lanca_partida") ? TipoDeCarro.ESCAVADEIRA_HIDRAULICA.bit("lanca_partida") : 0));
			if (!poseNoChao(p, oc, c, b, cena.equals("cavando"), chao)) {
				continue;
			}
			oc.veiculo(c);
			oc.circulo(c.x(), c.z(), Escavadeira.RAIO_DA_CASA / 16.0);
			return new Maquina(c, Mecanismo.daBase9(b), cena);
		}
		return null;
	}

	/** O giro da casa (graus) que aponta a lança do veículo para o ponto (x, z) do mundo. */
	static double giroPara(Carro c, double x, double z) {
		// a frente do veículo no mundo e a direita dele
		double[] f = Postura.matriz(c).noMundo(0, 0, -1);
		double[] o = Postura.matriz(c).noMundo(0, 0, 0);
		double[] d = Postura.matriz(c).noMundo(1, 0, 0);
		double fx = f[0] - o[0];
		double fz = f[2] - o[2];
		double dx = d[0] - o[0];
		double dz = d[2] - o[2];
		double vx = x - c.x();
		double vz = z - c.z();
		return Math.toDegrees(Math.atan2(vx * dx + vz * dz, vx * fx + vz * fz));
	}

	/**
	 * A pose não fura o chão: o ponto mais baixo da lança, do braço e da caçamba fica acima do chão da coluna dele (o topo da planta), menos a
	 * caçamba que cava (a pilha); e nenhum ponto cai numa coluna de outro veículo.
	 */
	private static boolean poseNoChao(PlantaDaMineradora p, Ocupado oc, Carro c, Mecanismo.Base9 b, boolean cava, int chao) {
		if (Escavadeira.maisBaixo(b, !b.falta(0)) < -0.5) {
			return false;
		}
		List<double[]> pontos = new ArrayList<>();
		pontos.add(Escavadeira.pontaDaLanca(b));
		pontos.add(Escavadeira.pontaDoBraco(b));
		if (!b.falta(0)) {
			for (double[] k : Escavadeira.CACAMBA) {
				pontos.add(Escavadeira.ponto(b, k[0], k[1]));
			}
		}
		for (int i = 0; i < pontos.size(); i++) {
			double[] w = noMundo(c, pontos.get(i));
			int bx = (int) Math.floor(w[0]);
			int bz = (int) Math.floor(w[2]);
			if (oc.deVeiculo(bx, bz)) {
				return false;
			}
			boolean daCacamba = i >= 2;
			if (cava && daCacamba) {
				continue;
			}
			int topo = p.alvo(bx, bz, chao - 1) + 1;
			if (w[1] < topo - 0.05 || p.chao(bx, bz) == Chao.PILHA || p.monteNaCava(bx, bz) != null && daCacamba) {
				return false;
			}
		}
		return true;
	}

	private static Maquina escavadeiraCarregando(PlantaDaMineradora p, Ocupado oc, Carro caminhao, SplittableRandom r, Pinturas.Pintura frota,
			Set<Integer> numeros) {
		// de um lado ou do outro do caminhão, a 5,2 blocos do meio dele, ao longo dele
		double[] o = Postura.matriz(caminhao).noMundo(0, 0, 0);
		double[] d = Postura.matriz(caminhao).noMundo(1, 0, 0);
		double ex = d[0] - o[0];
		double ez = d[2] - o[2];
		int chao = (int) Math.round(caminhao.chao());
		for (int k = 0; k < 6; k++) {
			double lado = (k & 1) == 0 ? 1 : -1;
			double ao = ((k >> 1) - 1) * 1.5;
			double[] f = Postura.matriz(caminhao).noMundo(0, 0, ao);
			double x = caminhao.x() + f[0] + ex * lado * 5.2;
			double z = caminhao.z() + f[2] + ez * lado * 5.2;
			float rumo = (float) (r.nextDouble() * 360);
			Carro c0 = maquina(TipoDeCarro.ESCAVADEIRA_HIDRAULICA, x, z, chao, rumo, frota, 0, 0, new SplittableRandom(r.nextLong()));
			if (!oc.livre(c0, chao, Escavadeira.RAIO_DA_CASA / 16.0 + 0.3, Set.of(Chao.CAVA))) {
				continue;
			}
			double alvoX = caminhao.x() + f[0];
			double alvoZ = caminhao.z() + f[2];
			double giro = giroPara(c0, alvoX, alvoZ);
			double dist = Math.hypot(alvoX - x, alvoZ - z) * 16 + Escavadeira.PIVO_LANCA[2];
			Mecanismo.Base9 b = Escavadeira.alcancar(giro, dist, 80 - Escavadeira.PIVO_LANCA[1], -8 - r.nextDouble() * 18, 0);
			if (b == null) {
				continue;
			}
			Carro c = c0.comPintura(c0.cor(), c0.cor2(), c0.extras() | NaMineradora.numero(TipoDeCarro.ESCAVADEIRA_HIDRAULICA, numero(numeros, r)));
			// a caçamba no alto sobre a do caminhão: acima do rebordo dela (o caminhão tem 58 px de caçamba)
			if (Escavadeira.maisBaixo(b, true) < 60) {
				continue;
			}
			oc.veiculo(c);
			oc.circulo(c.x(), c.z(), Escavadeira.RAIO_DA_CASA / 16.0);
			return new Maquina(c, Mecanismo.daBase9(b), "carregando");
		}
		return null;
	}

	private static Maquina paNaPilha(PlantaDaMineradora p, Ocupado oc, Pilha pl, SplittableRandom r, Pinturas.Pintura frota, Set<Integer> numeros,
			List<Pneu> pneus) {
		double[] cen = noMundo(p, pl.u(), pl.v());
		double raio = pl.altura() * pl.talude();
		int chao = p.altura() + 1;
		TipoDeCarro t = TipoDeCarro.PA_CARREGADEIRA;
		boolean comida = pl.ladoComido() >= 0;
		double dado = r.nextDouble();
		String cena = comida && dado < 0.7 ? "enfiada" : dado < 0.6 ? "no_chao" : dado < 0.88 ? "levantada" : "sem_cacamba";
		// a parede cortada: a normal no mundo
		double[] nCorte = null;
		if (comida) {
			int[] n = {0, -1, 1, 0, 0, 1, -1, 0};
			double[] a = noMundo(p, pl.u(), pl.v());
			double[] bu = noMundo(p, pl.u() + n[pl.ladoComido() * 2], pl.v() + n[pl.ladoComido() * 2 + 1]);
			nCorte = new double[] {bu[0] - a[0], bu[1] - a[1]};
		}
		double giro0 = r.nextDouble() * 360;
		for (int k = 0; k < 16; k++) {
			double ax;
			double az;
			double dist;
			if (cena.equals("enfiada")) {
				double lateral = ((k % 3) - 1) * 1.2;
				dist = pl.corte() + 4.7 + (k / 3) * 0.4;
				ax = nCorte[0];
				az = nCorte[1];
				double x = cen[0] + ax * dist - az * lateral;
				double z = cen[1] + az * dist + ax * lateral;
				Maquina m = tentarPa(p, oc, t, x, z, chao, rumoPara(-ax, -az), cena, r, frota, numeros, pneus);
				if (m != null) {
					return m;
				}
				continue;
			}
			double ang = Math.toRadians(giro0 + k * 22.5);
			dist = raio + 6.2 + r.nextDouble() * 2;
			double x = cen[0] + Math.sin(ang) * dist;
			double z = cen[1] + Math.cos(ang) * dist;
			Maquina m = tentarPa(p, oc, t, x, z, chao, rumoPara(cen[0] - x, cen[1] - z), cena, r, frota, numeros, pneus);
			if (m != null) {
				return m;
			}
		}
		return null;
	}

	private static Maquina tentarPa(PlantaDaMineradora p, Ocupado oc, TipoDeCarro t, double x, double z, int chao, float rumo, String cena,
			SplittableRandom r0, Pinturas.Pintura frota, Set<Integer> numeros, List<Pneu> pneus) {
		SplittableRandom r = new SplittableRandom(r0.nextLong());
		Carro c0 = maquina(t, x, z, chao, rumo, frota, 0, 0, new SplittableRandom(r.nextLong()));
		Set<Chao> chaos = Set.of(Chao.PATIO, Chao.ESTRADA, Chao.ESTACIONAMENTO, Chao.PISTA);
		if (!oc.livre(c0, chao, 0, chaos)) {
			return null;
		}
		float articulacao = r.nextDouble() < 0.6 ? (float) ((r.nextBoolean() ? 1 : -1) * (8 + r.nextDouble() * 27)) : 0;
		boolean semRoda = r.nextDouble() < 0.1;
		int faltando = (semRoda ? 1 : 0) | (cena.equals("sem_cacamba") ? 2 : 0);
		Mecanismo.Base9 b = switch (cena) {
			case "enfiada" -> new Mecanismo.Base9(0, (float) (6 + r.nextDouble() * 8), 0, (float) (-4 - r.nextDouble() * 10), 0, 0, 0, faltando);
			case "levantada" -> {
				float l = (float) (45 + r.nextDouble() * 30);
				yield new Mecanismo.Base9(0, l, 0, (float) (-l + r.nextDouble() * 15), articulacao, 0, 0, faltando);
			}
			default -> new Mecanismo.Base9(0, 0, 0, (float) (r.nextDouble() * 4 - 2), articulacao, 0, 0, faltando);
		};
		if (Pa.maisBaixo(b) < -0.5) {
			return null;
		}
		int extras = 0;
		if (cena.equals("no_chao") && r.nextDouble() < 0.25) {
			extras |= t.bit("carga");
		}
		if (semRoda) {
			extras |= t.bit("pneu_calco");
		}
		Carro c = c0.comPintura(c0.cor(), c0.cor2(), c0.extras() | extras | NaMineradora.numero(t, numero(numeros, r)));
		// a caçamba: no chão da coluna dela (na enfiada, a pilha) e fora de outro veículo
		for (double[] k : Pa.CACAMBA) {
			for (double dx : new double[] {-Pa.MEIA_CACAMBA, 0, Pa.MEIA_CACAMBA}) {
				double[] w = noMundo(c, Pa.ponto(b, dx, k[0], k[1]));
				int bx = (int) Math.floor(w[0]);
				int bz = (int) Math.floor(w[2]);
				if (oc.deVeiculo(bx, bz) || oc.daObra(bx, bz)) {
					return null;
				}
				if (!cena.equals("enfiada") && (p.chao(bx, bz) == Chao.PILHA || w[1] < p.alvo(bx, bz, chao - 1) + 1 - 0.05)) {
					return null;
				}
				if (!b.falta(1) && b.lanca() == 0 && p.alvo(bx, bz, chao - 1) != chao - 1 && !cena.equals("enfiada")) {
					return null;
				}
			}
		}
		List<Pneu> pn = List.of();
		if (semRoda) {
			pn = pneuAoLado(p, oc, c, -44, -32, r);
		}
		oc.veiculo(c);
		pneus.addAll(pn);
		return new Maquina(c, Mecanismo.daBase9(b), cena);
	}

	/**
	 * O pneu gigante deitado (a 3O: o bloco de 4 partes, 2 x 2) ao lado do veículo, perto do ponto (lx, lz) do modelo (px): o quadrado de 2 x 2
	 * colunas livres do pátio mais perto dali (até 3 tentativas); nenhum se não cabe.
	 */
	static List<Pneu> pneuAoLado(PlantaDaMineradora p, Ocupado oc, Carro c, double lx, double lz, SplittableRandom r) {
		int forma = new int[] {3, 4, 5}[r.nextInt(3)];
		double[][] tentativas = {{lx, lz}, {lx, lz + 26}, {-lx, lz}};
		for (double[] t : tentativas) {
			double[] w = noMundo(c, new double[] {t[0], 0, t[1]});
			int bx = (int) Math.floor(w[0] - 0.5);
			int bz = (int) Math.floor(w[2] - 0.5);
			int y = (int) Math.round(c.chao());
			boolean ok = true;
			for (int parte = 0; parte < 4 && ok; parte++) {
				int x = bx + (parte & 1);
				int z = bz + (parte >> 1);
				ok = !oc.deVeiculo(x, z) && !oc.daObra(x, z) && p.alvo(x, z, y - 1) == y - 1 && oc.chaoLivre(x, z);
			}
			if (ok) {
				List<Pneu> l = new ArrayList<>();
				for (int parte = 0; parte < 4; parte++) {
					l.add(new Pneu(bx + (parte & 1), y, bz + (parte >> 1), parte, forma));
					oc.coluna(bx + (parte & 1), bz + (parte >> 1));
				}
				return l;
			}
		}
		return List.of();
	}

	/**
	 * As colunas ocupadas de uma mina: as obras (com 1 de folga), as correias, os cavaletes e os veículos postos; e o chão livre (sem leira, sem
	 * matacão, sem mato).
	 */
	static final class Ocupado {
		private final PlantaDaMineradora p;
		private final Povoados povo;
		private final Set<Long> obras = new HashSet<>();
		private final Set<Long> veiculos = new HashSet<>();

		Ocupado(PlantaDaMineradora p, Povoados povo) {
			this.p = p;
			this.povo = povo;
			for (var o : p.obras()) {
				int[] q = o.retangulo();
				for (int x = q[0] - 1; x <= q[2] + 1; x++) {
					for (int z = q[1] - 1; z <= q[3] + 1; z++) {
						this.obras.add(Estacionar.coluna(x, z));
					}
				}
			}
			for (PlantaDaMineradora.BlocoDeCorreia b : p.correias()) {
				this.obras.add(Estacionar.coluna(b.x(), b.z()));
			}
			for (PlantaDaMineradora.Cavalete cv : p.cavaletes()) {
				this.obras.add(Estacionar.coluna(cv.x(), cv.z()));
			}
		}

		void veiculo(Carro c) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				this.veiculos.add(Estacionar.coluna(cel.x(), cel.z()));
			}
		}

		void coluna(int x, int z) {
			this.veiculos.add(Estacionar.coluna(x, z));
		}

		void circulo(double cx, double cz, double raio) {
			for (int x = (int) Math.floor(cx - raio); x <= (int) Math.floor(cx + raio); x++) {
				for (int z = (int) Math.floor(cz - raio); z <= (int) Math.floor(cz + raio); z++) {
					if (Math.hypot(x + 0.5 - cx, z + 0.5 - cz) <= raio) {
						this.veiculos.add(Estacionar.coluna(x, z));
					}
				}
			}
		}

		boolean deVeiculo(int x, int z) {
			return this.veiculos.contains(Estacionar.coluna(x, z));
		}

		boolean daObra(int x, int z) {
			return this.obras.contains(Estacionar.coluna(x, z));
		}

		boolean chaoLivre(int x, int z) {
			return this.p.leira(x, z, this.povo) == 0 && !this.p.matacao(x, z, this.povo) && !this.p.mato(x, z, this.povo) && this.p.topoDaPilha(x, z) == null
					&& this.p.monteNaCava(x, z) == null;
		}

		/**
		 * O veículo cabe ali: cada coluna da pegada dele (e, com 'raio' > 0, o círculo do giro da casa) é de um dos chãos pedidos, com o topo no
		 * chão do veículo, livre de obra, de veículo, de leira, de matacão, de mato e de pilha.
		 */
		boolean livre(Carro c, int chao, double raio, Set<Chao> chaos) {
			Set<Long> colunas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				colunas.add(Estacionar.coluna(cel.x(), cel.z()));
			}
			if (raio > 0) {
				for (int x = (int) Math.floor(c.x() - raio); x <= (int) Math.floor(c.x() + raio); x++) {
					for (int z = (int) Math.floor(c.z() - raio); z <= (int) Math.floor(c.z() + raio); z++) {
						if (Math.hypot(x + 0.5 - c.x(), z + 0.5 - c.z()) <= raio) {
							colunas.add(Estacionar.coluna(x, z));
						}
					}
				}
			}
			for (long k : colunas) {
				int x = (int) (k >> 32);
				int z = (int) k;
				if (this.veiculos.contains(k) || this.obras.contains(k) || !chaos.contains(this.p.chao(x, z)) || this.p.alvo(x, z, chao - 1) != chao - 1
						|| !this.chaoLivre(x, z)) {
					return false;
				}
			}
			return true;
		}
	}
}
