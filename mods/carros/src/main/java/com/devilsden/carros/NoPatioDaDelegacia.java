package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuartelEDelegacia;
import com.devilsden.ruinas.cidade.QuartelEDelegacia.Retangulo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O PÁTIO DE APREENSÃO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.1, `patio_de_apreensao`, EM 21): no pátio de trás da
 * delegacia (a base 11 da 2R: QuartelEDelegacia.patioDeTrasDaDelegacia, dentro do muro, o chão firme e livre), os veículos apreendidos
 * apodrecendo ao sol. Em NA_METROPOLE das delegacias da metrópole e NA_VILA das da vila (proposta do agente; a ficha: ~1 pátio a cada 5
 * metrópoles), um dos arranjos:
 * <ul>
 * <li>SO_MOTOS (o cemitério de motos): 6 a 14 MOTOS de rua em fileiras ao longo dos muros, no descanso ou deitadas, algumas SEM RODA (apoiadas no
 * cárter: a moto sem roda, que o Frota nunca sorteia, vale só aqui);</li>
 * <li>MOTOS_E_CARROS: 4 a 8 motos e 1 a 3 CARROS (o hatch, o sedã) sem rodas, uma porta faltando, a ferrugem mais forte;</li>
 * <li>MONTE: as motos deitadas umas junto das outras num canto, algumas de rodas para o alto;</li>
 * <li>FILEIRA: a fileira certinha, todas no descanso, à mesma distância;</li>
 * <li>MEIO_VAZIO: 3 motos.</li>
 * </ul>
 * E, cada um no seu dado: a VIATURA VELHA sem rodas (VIATURA_VELHA), o CAMBURÃO (Camburoes.NO_PATIO), a MOTO DA POLÍCIA (MOTO_DA_POLICIA: a
 * linha moto_da_policia da onda 1 deixou o pátio de trás para a base 11), o CARRO DO TETO CORTADO (TETO_CORTADO) e a BICICLETA jogada.
 * Cada um só onde cabe no desenho do mundo (Vagas.cabe: dentro do lote, o chão inteiro, nada de pé), com o bloco do meio (Pegada.temMeio) e sem
 * encostar num anterior (as colunas da pegada). Num sorteio à parte (o SAL): nenhum sorteio de antes muda. Conta pura, guardada pelo prédio.
 */
public final class NoPatioDaDelegacia {
	public static final long SAL = 0xCA77_0061L;
	static final double NA_METROPOLE = 0.20;
	static final double NA_VILA = 0.08;
	static final double VIATURA_VELHA = 0.10;
	static final double MOTO_DA_POLICIA = 0.20;
	static final double TETO_CORTADO = 0.05;
	static final double BICICLETA = 0.40;
	static final double SEM_RODA = 0.25;

	/** O arranjo do pátio. */
	public enum Arranjo {
		SO_MOTOS, MOTOS_E_CARROS, MONTE, FILEIRA, MEIO_VAZIO
	}

	/** O pátio de uma delegacia: o arranjo (null: sem pátio de apreensão) e os veículos postos. */
	public record Patio(Arranjo arranjo, Retangulo retangulo, List<Carro> veiculos) {
		static final Patio NADA = new Patio(null, null, List.of());
	}

	private static final Map<Long, Patio> GUARDADOS = new ConcurrentHashMap<>();

	private NoPatioDaDelegacia() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os veículos dos pátios de apreensão das delegacias perto (o meio no retângulo, alargado do alcance da rua). */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.DELEGACIA || !p.encosta(x0, z0, x1, z1, a)) {
					continue;
				}
				for (Carro c : doPredio(rodovias, planta, p).veiculos()) {
					if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
						saida.add(c);
					}
				}
			}
		}
		return saida;
	}

	/** O pátio de apreensão da delegacia, sorteado uma vez e guardado (o desenho só é pedido se ele vem). */
	public static Patio doPredio(Rodovias rodovias, Planta planta, Predio p) {
		if (p.tipo() != Predio.Tipo.DELEGACIA || !RegraDa2C.ativa()) {
			return Patio.NADA;
		}
		if (GUARDADOS.size() > 2048) {
			GUARDADOS.clear();
		}
		Patio g = GUARDADOS.get(p.semente());
		if (g != null) {
			return g;
		}
		Supplier<Volume> desenho = () -> rodovias.volume(p, planta.explosoes());
		Frota.Cidade cidade = cidadeDa(planta, p.semente());
		Patio novo = sortear(p, desenho, cidade);
		Patio antes = GUARDADOS.putIfAbsent(p.semente(), novo);
		return antes != null ? antes : novo;
	}

	/** A cidade dona da planta (a metrópole, a vila; a farda, a frota): a semente e se é metrópole; sem cidade, a do prédio. */
	static Frota.Cidade cidadeDa(Planta planta, long semDono) {
		if (planta instanceof com.devilsden.ruinas.cidade.PlantaDaMetropole m) {
			return new Frota.Cidade(m.metropole().semente(), true);
		}
		if (planta instanceof com.devilsden.ruinas.cidade.PlantaDaVila v) {
			return new Frota.Cidade(v.vila().semente(), false);
		}
		return new Frota.Cidade(semDono, false);
	}

	/** A conta pura do pátio (o teste chama esta com o desenho do mundo). */
	static Patio sortear(Predio p, Supplier<Volume> desenho, Frota.Cidade cidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		double chance = cidade.metropole() ? NA_METROPOLE : NA_VILA;
		if (r.nextDouble() >= chance) {
			return Patio.NADA;
		}
		double ua = r.nextDouble();
		Arranjo arranjo = ua < 0.35 ? Arranjo.SO_MOTOS : ua < 0.65 ? Arranjo.MOTOS_E_CARROS : ua < 0.8 ? Arranjo.MONTE : ua < 0.9 ? Arranjo.FILEIRA
				: Arranjo.MEIO_VAZIO;
		int motos = switch (arranjo) {
			case SO_MOTOS -> 6 + r.nextInt(9);
			case MOTOS_E_CARROS -> 4 + r.nextInt(5);
			case MONTE -> 6 + r.nextInt(7);
			case FILEIRA -> 6 + r.nextInt(5);
			case MEIO_VAZIO -> 3;
		};
		int carros = arranjo == Arranjo.MOTOS_E_CARROS ? 1 + r.nextInt(3) : 0;
		boolean viaturaVelha = r.nextDouble() < VIATURA_VELHA;
		boolean camburao = r.nextDouble() < Camburoes.NO_PATIO;
		boolean motoDaPolicia = r.nextDouble() < MOTO_DA_POLICIA;
		boolean tetoCortado = r.nextDouble() < TETO_CORTADO;
		boolean bicicleta = r.nextDouble() < BICICLETA;
		long sv = r.nextLong();
		Volume v = desenho.get();
		Retangulo ret = QuartelEDelegacia.patioDeTrasDaDelegacia(p, v);
		if (ret == null) {
			return Patio.NADA;
		}
		Lugares lugares = new Lugares(p, v, ret);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sv));
		List<Carro> postos = new ArrayList<>();
		// os grandes primeiro (os carros, a viatura, o camburão, o do teto cortado), nos lugares do meio; as motos ao longo dos muros
		for (int k = 0; k < carros; k++) {
			TipoDeCarro t = q.nextBoolean() ? TipoDeCarro.HATCH : TipoDeCarro.SEDA;
			lugares.porGrande(semRodasNoChao(carroApreendido(t, q, cidade, p.semente())), postos);
		}
		if (viaturaVelha) {
			lugares.porGrande(semRodasNoChao(carroApreendido(TipoDeCarro.POLICIA, q, cidade, p.semente())), postos);
		}
		if (camburao) {
			Carro v0 = carroApreendido(TipoDeCarro.POLICIA, q, cidade, p.semente());
			Carro c = Camburoes.noLugarDe(v0.comEstado(v0.vidro(), -1, -1, v0.amassado()), cidade.semente(), cidade.metropole());
			lugares.porGrande(new Carro(c.tipo(), 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, c.cor(), c.cor2(), c.ferrugem(), c.vidro(), 0, -1, -1,
					c.amassado(), c.extras(), 0, c.semente()), postos);
		}
		if (tetoCortado) {
			lugares.porGrande(Resgates.cortado(q.nextBoolean() ? TipoDeCarro.HATCH_SEM_TETO : TipoDeCarro.SEDA_SEM_TETO, q, cidade, p.semente(), 2), postos);
		}
		boolean monte = arranjo == Arranjo.MONTE;
		boolean fileira = arranjo == Arranjo.FILEIRA;
		for (int k = 0; k < motos; k++) {
			lugares.porMoto(moto(q, cidade, p.semente(), monte, fileira), postos, monte, fileira);
		}
		if (motoDaPolicia) {
			Carro m = MotosDaPolicia.moto(q, cidade, false);
			lugares.porMoto(m, postos, false, false);
		}
		if (bicicleta) {
			lugares.porMoto(bicicleta(q, cidade, p.semente()), postos, false, false);
		}
		return new Patio(arranjo, ret, List.copyOf(postos));
	}

	/** Um carro apreendido (o hatch, o sedã, a viatura velha): sem rodas, uma porta faltando, a ferrugem mais forte, o vidro trincado ou sem. */
	private static Carro carroApreendido(TipoDeCarro t, SplittableRandom q, Frota.Cidade cidade, long dono) {
		Frota.Sorteio s = Frota.sorteio(q, 0, false).doTipo(t, Mistura.Lugar.VAGA, cidade, dono);
		SplittableRandom a = new SplittableRandom(Povoados.mistura(s.semente() ^ SAL ^ 0x2C01L));
		int amassado = t.filtrar(Amassado.sortear(Amassado.Situacao.VAGA, a, false));
		int faltando = a.nextDouble() < 0.7 ? (a.nextBoolean() ? 0 : 1) : -1;
		int vidro = a.nextDouble() < 0.5 ? 2 : 1;
		return new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, s.cor(), s.cor2(), 3, vidro, 2, -1, faltando, amassado, s.extras() & ~t.bit("giroflex"),
				0, s.semente());
	}

	/**
	 * O apreendido sem rodas no pátio com a ponta fora do chão. ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3, o item B.4, a volta do
	 * integrador): o amassado do apreendido não passava pelo Amassado.coerente, e a leve e as quinas do para-choque entravam no chão; agora passam
	 * pelo Amassado.frenteSemChao, sem sorteio. Isso não garante o resto do pátio igual (a reverificação, 14/11/2026): a leve que vira a nada
	 * alonga a caixa em 1 px, e o Lugares.tentar pode recusar um posto que antes aceitava e andar os de depois; medido nos 50 pátios da amostra
	 * dos mundos 11 e 22, nenhum andou (o AutoauditoriaCarrosTest.oPatioDeApreensaoNoMesmoLugar). Na regra de antes da autoauditoria, como era.
	 * O camburão (de rodas) não passa por aqui.
	 */
	private static Carro semRodasNoChao(Carro c) {
		return RegraDaAutoauditoria.ativa() ? c.comAmassado(Amassado.frenteSemChao(c, c.amassado())) : c;
	}

	/** Uma moto apreendida: a pintura e o baú do sorteio de sempre; no descanso ou deitada; sem roda em SEM_RODA (a do pátio só). */
	private static Carro moto(SplittableRandom q, Frota.Cidade cidade, long dono, boolean monte, boolean fileira) {
		Frota.Sorteio s = Frota.sorteio(q, 0, false).doTipo(TipoDeCarro.MOTO, Mistura.Lugar.VAGA, cidade, dono);
		SplittableRandom a = new SplittableRandom(Povoados.mistura(s.semente() ^ SAL ^ 0x2C02L));
		double u = a.nextDouble();
		boolean semRoda = a.nextDouble() < SEM_RODA;
		float rolagem;
		Postura.Apoio apoio = Postura.Apoio.CHAO;
		if (fileira || !monte && u < 0.55) {
			rolagem = (float) (-12 + (a.nextDouble() - 0.5) * 2);
			apoio = Postura.Apoio.DESCANSO;
		} else if (monte && u < 0.25) {
			// de rodas para o alto (o monte)
			rolagem = (float) (180 + (a.nextDouble() - 0.5) * 6);
		} else {
			rolagem = a.nextBoolean() ? -88 : 85;
		}
		if (semRoda && apoio == Postura.Apoio.DESCANSO) {
			// a moto sem roda não fica no descanso: deitada
			rolagem = a.nextBoolean() ? -88 : 85;
			apoio = Postura.Apoio.CHAO;
		}
		int ferrugem = a.nextDouble() < 0.6 ? 3 : 2;
		return new Carro(TipoDeCarro.MOTO, 0, 0, 0, 0, 0, rolagem, apoio, s.cor(), s.cor2(), ferrugem, s.vidro(), semRoda ? 2 : s.rodas(), -1, -1, 0,
				s.extras(), 0, s.semente());
	}

	/** A bicicleta jogada (deitada). */
	private static Carro bicicleta(SplittableRandom q, Frota.Cidade cidade, long dono) {
		Frota.Sorteio s = Frota.sorteio(q, 0, false).doTipo(TipoDeCarro.BICICLETA, Mistura.Lugar.VAGA, cidade, dono);
		return new Carro(TipoDeCarro.BICICLETA, 0, 0, 0, 0, 0, q.nextBoolean() ? -87 : 88, Postura.Apoio.CHAO, s.cor(), -1, 3, 0, 0, -1, -1, 0, 0, 0,
				s.semente());
	}

	/**
	 * Os lugares do pátio: o retângulo da base 11 (no mundo) e o eixo comprido dele; os grandes ao comprido no meio, as motos de través junto dos
	 * muros compridos (ou amontoadas num canto: o monte). Só o que cabe no desenho (Vagas.cabe), com o bloco do meio e sem encostar num anterior.
	 */
	private static final class Lugares {
		final Predio p;
		final Volume v;
		final Retangulo r;
		final boolean emX;
		final Set<Long> ocupadas = new HashSet<>();
		double cursorA;
		double cursorB;
		double cursorMeio;

		Lugares(Predio p, Volume v, Retangulo r) {
			this.p = p;
			this.v = v;
			this.r = r;
			this.emX = r.eixo() == 0;
			this.cursorA = longo0() + 0.7;
			this.cursorB = longo0() + 0.7;
			this.cursorMeio = longo0() + 1;
		}

		double longo0() {
			return this.emX ? this.r.x0() : this.r.z0();
		}

		double longo1() {
			return (this.emX ? this.r.x1() : this.r.z1()) + 1;
		}

		double curto0() {
			return this.emX ? this.r.z0() : this.r.x0();
		}

		double curto1() {
			return (this.emX ? this.r.z1() : this.r.x1()) + 1;
		}

		Carro em(Carro m, double longo, double curto, float rumo) {
			double x = this.emX ? longo : curto;
			double z = this.emX ? curto : longo;
			return new Carro(m.tipo(), x, z, this.p.piso() + 1, rumo, 0, m.rolagem(), m.apoio(), m.cor(), m.cor2(), m.ferrugem(), m.vidro(), m.rodas(),
					m.portaAberta(), m.portaFaltando(), m.amassado(), m.extras(), 0, m.semente());
		}

		boolean tentar(Carro c, List<Carro> postos) {
			if (!Pegada.temMeio(c) || !Vagas.cabe(c, this.p, this.v, List.of())) {
				return false;
			}
			Set<Long> minhas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				long k = ((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL);
				if (this.ocupadas.contains(k)) {
					return false;
				}
				minhas.add(k);
			}
			this.ocupadas.addAll(minhas);
			postos.add(c);
			return true;
		}

		/** Um carro grande ao comprido do pátio, no meio dele, um depois do outro. */
		void porGrande(Carro m, List<Carro> postos) {
			double comp = m.tipo().comprimento / 16.0;
			double meioCurto = (curto0() + curto1()) / 2;
			float rumo = this.emX ? 90 : 0;
			for (double longo = this.cursorMeio + comp / 2; longo + comp / 2 <= longo1() - 0.3; longo += 0.5) {
				for (double dc : new double[] {0, 0.5, -0.5, 1, -1}) {
					if (tentar(em(m, longo, meioCurto + dc, rumo + (float) (dc * 4)), postos)) {
						this.cursorMeio = longo + comp / 2 + 0.6;
						return;
					}
				}
			}
		}

		/** Uma moto de través junto de um dos muros compridos (a fileira), ou num canto do pátio (o monte). */
		void porMoto(Carro m, List<Carro> postos, boolean monte, boolean fileira) {
			double passo = fileira ? 1.2 : 0.9;
			if (monte) {
				// o monte: o canto do começo do pátio, as motos encostadas umas nas outras, de través e tortas
				for (int k = 0; k < 40; k++) {
					double longo = longo0() + 1 + (k % 5) * 0.8;
					double curto = curto0() + 1.2 + (k / 5) * 0.7;
					float rumo = (float) ((this.emX ? 0 : 90) + (k * 37 % 50) - 25);
					if (tentar(em(m, longo, curto, rumo), postos)) {
						return;
					}
				}
				return;
			}
			for (int lado = 0; lado < 2; lado++) {
				boolean a = (postos.size() + lado) % 2 == 0;
				double curto = a ? curto0() + 1.1 : curto1() - 1.1;
				float rumo = (this.emX ? (a ? 0 : 180) : (a ? 90 : 270));
				for (double longo = a ? this.cursorA : this.cursorB; longo < longo1() - 0.6; longo += 0.3) {
					if (tentar(em(m, longo, curto, rumo), postos)) {
						if (a) {
							this.cursorA = longo + passo;
						} else {
							this.cursorB = longo + passo;
						}
						return;
					}
				}
			}
		}
	}
}
