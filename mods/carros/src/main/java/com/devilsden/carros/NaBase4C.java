package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.DesenhosDaBase;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS BASES MILITARES DA FRENTE 4C (a decoração parte 3, a onda 4, 05/11/2026; a lista §3.3), um passo depois do NaBase e do NaBase2C (os veículos
 * de antes saem iguais na regra de antes; cada coisa nova num sorteio à parte, pela semente do veículo ou da base). Proposta do agente, os números
 * das fichas MI 23, 27 e 36 a 39:
 * <ul>
 * <li>AS VIATURAS CARREGADAS (`viaturas_carregadas`, MI 39: "quebra o trio que se repete"), a troca no lugar dos de rodas no chão: o JIPE com a
 * antena de chicote, com a pá e a picareta ou o jipe ambulância (as macas e a cruz; sem o santo antônio, a capota e os galões); o CAMINHÃO com as
 * mochilas, com a lona enrolada ou com a carga escorregada pela guarda de trás aberta (o chão de trás livre); o BLINDADO com a escotilha ou a
 * rampa abertas (o de dentro à mostra).</li>
 * <li>O HELICÓPTERO (`helicoptero_amarrado_e_de_resgate`, MI 27): o do rotor inteiro AMARRADO (as pás nas meias, as cordas, as capas em metade);
 * o DE RESGATE (a cruz, as macas, o guincho em metade, a porta da direita aberta); o de cauda partida ESCORADO; o de porta aberta com os bancos
 * da tropa. E A PÁ DO ROTOR SOLTA (`pa_do_rotor`, MI 23) junto do helicóptero que ficou sem o rotor: deitada, torta, partida em duas, ou nos
 * cavaletes (no hangar), no chão livre do desenho a 2 a 6 blocos dele.</li>
 * <li>OS VEÍCULOS NOVOS nas partes do desenho da base, no chão livre dela (o piso do desenho sem obra em cima) e sem encostar em ninguém: o
 * CAMINHÃO-TANQUE MILITAR (MI 36) numa vaga vazia do pátio, ao lado dos tanques de combustível e na linha de voo do lado de um caça (a mangueira
 * puxada até ele); o CAMINHÃO COM O SHELTER (MI 37) das comunicações (o mastro deitado, os racks) junto das antenas, a ambulância (a cruz, as
 * macas, a porta aberta) junto da barraca hospital, e o SHELTER APEADO nos macacos (a PECA_SHELTER); o REBOQUE DE UM EIXO (MI 38) no pátio
 * (sozinho, com a lança no chão, ou ENGATADO no jipe) e no acampamento (a cozinha de campanha, o gerador, o tanque d'água, a carga).</li>
 * </ul>
 * Pelo Militares.montar (a pintura da base, o grau, a ferrugem). Conta pura, guardada pela base.
 */
public final class NaBase4C {
	public static final long SAL_DAS_TROCAS = 0xCA77_0085L;
	public static final long SAL_DOS_NOVOS = 0xCA77_0086L;
	static final double CARREGADA = 0.35;
	static final double HELICOPTERO_AMARRADO = 0.30;
	static final double HELICOPTERO_RESGATE = 0.20;
	static final double PA_JUNTO = 0.85;
	static final double VAGA_VAZIA = 0.35;
	static final double REBOQUE_NO_JIPE = 0.20;
	static final double TANQUE_NOS_TANQUES = 0.55;
	static final double TANQUE_NA_LINHA = 0.30;
	static final double SHELTER_NAS_ANTENAS = 0.40;
	static final double APEADO_NAS_ANTENAS = 0.40;
	static final double SHELTER_NA_BARRACA = 0.50;
	static final double REBOQUE_NO_ACAMPAMENTO = 0.55;

	private static final Map<Long, List<Carro>> GUARDADAS = new ConcurrentHashMap<>();

	private NaBase4C() {
	}

	static void esquecer() {
		GUARDADAS.clear();
	}

	// ============================================================================================== as trocas no lugar

	/** O veículo de antes com o que a 4C liga (a mesma, se nada ou se não pode). */
	static Carro trocado(Carro c) {
		if (!c.deRodas()) {
			return c;
		}
		TipoDeCarro t = c.tipo();
		SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DAS_TROCAS));
		double u = r.nextDouble();
		double qual = r.nextDouble();
		double extra = r.nextDouble();
		int e = c.extras();
		int aberta = c.portaAberta();
		switch (t) {
			case JIPE -> {
				if (u >= CARREGADA) {
					return c;
				}
				if (qual < 0.40) {
					e |= t.bit("transmissao_antena");
				} else if (qual < 0.75) {
					e |= t.bit("sapa_ferramentas");
				} else {
					e = (e & ~(t.bit("santo_antonio") | t.bit("capota") | t.bit("galoes"))) | t.bit("socorro_macas") | t.bit("socorro_cruz");
				}
			}
			case CAMINHAO_MILITAR -> {
				if (u >= CARREGADA) {
					return c;
				}
				if (qual < 0.40) {
					e |= t.bit("tropa_mochilas");
				} else if (qual < 0.70) {
					e = (e & ~(t.bit("lona") | t.bit("lona_rasgada"))) | t.bit("tropa_lona_enrolada") | (extra < 0.5 ? t.bit("tropa_mochilas") : 0);
				} else {
					// a carga escorregada pede a guarda de trás aberta (o porta-malas do caminhão)
					e |= t.bit("tropa_carga_caida");
					aberta = 2;
				}
			}
			case BLINDADO -> {
				if (u >= CARREGADA * 0.85) {
					return c;
				}
				if (qual < 0.5) {
					e |= t.bit("tropa_escotilha");
				} else {
					e |= t.bit("tropa_interior");
					aberta = 2;
				}
			}
			case HELICOPTERO -> {
				boolean rotor = (e & t.bit("rotor")) != 0;
				boolean partida = (e & t.bit("cauda_partida")) != 0;
				if (partida && extra < 0.6) {
					e |= t.bit("travas_escora");
				}
				if (u < HELICOPTERO_AMARRADO && rotor) {
					e = (e & ~t.bit("rotor")) | t.bit("travas_rotor") | (qual < 0.5 ? t.bit("travas_capas") : 0);
				} else if (u < HELICOPTERO_AMARRADO + HELICOPTERO_RESGATE) {
					e |= t.bit("socorro_cruz") | t.bit("socorro_macas") | (qual < 0.5 ? t.bit("socorro_guincho") : 0);
					aberta = 1;
				} else if (aberta >= 0 && qual < 0.5) {
					e |= t.bit("tropa_bancos");
				}
			}
			default -> {
				return c;
			}
		}
		if (e == c.extras() && aberta == c.portaAberta()) {
			return c;
		}
		Carro n = c.comPintura(c.cor(), c.cor2(), e);
		return aberta == c.portaAberta() ? n : n.comEstado(n.vidro(), aberta, n.portaFaltando() == aberta ? -1 : n.portaFaltando(), n.amassado());
	}

	/** A pose do veículo da base (o NaBase.construir): o blindado da escotilha aberta sem a fechada (a falta_0); o resto, o repouso. */
	public static Mecanismo pose(Carro c) {
		if (c.tipo() == TipoDeCarro.BLINDADO && (c.extras() & c.tipo().bit("tropa_escotilha")) != 0) {
			return Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1));
		}
		return Mecanismo.REPOUSO;
	}

	// ============================================================================================== a base

	/** Os veículos da base com a 4C (as trocas e os novos); sem a 4C, os de antes. Guardados pela base. */
	public static List<Carro> daBase(PlantaDaBase p, List<Carro> deAntes) {
		if (!RegraDa4C.ativa()) {
			return deAntes;
		}
		if (GUARDADAS.size() > 512) {
			GUARDADAS.clear();
		}
		return GUARDADAS.computeIfAbsent(p.sitio().semente() ^ SAL_DOS_NOVOS, k -> montar(p, deAntes));
	}

	/** Os do bloqueio militar com a 4C (as trocas); sem a 4C, os de antes. */
	public static List<Carro> doBloqueio(BloqueiosMilitares.Bloqueio b, List<Carro> deAntes) {
		if (!RegraDa4C.ativa()) {
			return deAntes;
		}
		List<Carro> l = new ArrayList<>(deAntes.size());
		for (Carro c : deAntes) {
			l.add(c.tipo().militar() ? trocado(c) : c);
		}
		return l;
	}

	static List<Carro> montar(PlantaDaBase p, List<Carro> deAntes) {
		List<Carro> saida = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		for (Carro c : deAntes) {
			Carro n = c.tipo().militar() ? trocado(c) : c;
			saida.add(n);
			ocupar(n, ocupadas);
		}
		// a carga escorregada do caminhão de tropa: o chão de trás tem de estar livre (senão, sem ela)
		for (int i = 0; i < saida.size(); i++) {
			Carro c = saida.get(i);
			if (c.tipo() == TipoDeCarro.CAMINHAO_MILITAR && (c.extras() & c.tipo().bit("tropa_carga_caida")) != 0 && !atrasLivre(p, c, ocupadas)) {
				saida.set(i, c.comPintura(c.cor(), c.cor2(), c.extras() & ~c.tipo().bit("tropa_carga_caida")));
			}
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.sitio().semente() ^ SAL_DOS_NOVOS));
		long base = p.sitio().semente();
		double chao = p.obra().y0() + 1;
		List<Carro> novos = new ArrayList<>();
		// a pá do rotor junto do helicóptero sem rotor (no hangar, nos cavaletes)
		List<double[]> hangares = retangulos(p, "hangar");
		for (Carro c : saida) {
			if (c.tipo() != TipoDeCarro.HELICOPTERO) {
				continue;
			}
			TipoDeCarro t = c.tipo();
			int semRotor = t.bit("rotor") | t.bit("rotor_torto") | t.bit("travas_rotor");
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DOS_NOVOS ^ 0x9A0L));
			if ((c.extras() & semRotor) != 0 || q.nextDouble() >= PA_JUNTO) {
				continue;
			}
			boolean noHangar = hangares.stream().anyMatch(h -> NaBase2C.dentro(h, c.x(), c.z()));
			double v = q.nextDouble();
			String jeito = noHangar && v < 0.5 ? "cavaletes" : v < 0.55 ? "inteira" : v < 0.8 ? "torta" : "partida";
			TipoDeCarro tp = TipoDeCarro.PECA_PA_DO_ROTOR;
			Carro molde = new Carro(tp, c.x(), c.z(), chao, 0, 0, 0, Postura.Apoio.CHAO, c.cor(), -1, Math.max(1, c.ferrugem()), 0, 0, -1, -1, 0,
					tp.bit(jeito), 0, q.nextLong());
			Carro pa = perto(p, molde, c.x(), c.z(), 2.5, 6, q, ocupadas);
			if (pa != null) {
				novos.add(pa);
			}
		}
		// as vagas vazias do pátio: o caminhão-tanque, o do shelter, o reboque ou o shelter apeado nos macacos (⛑ 06/11/2026, o julgamento da 4C:
		// junto das antenas ele quase nunca cabia, 1 em 55 bases; na vaga, a caixa de 6 x 3 blocos cabe); e o reboque engatado no jipe
		int vagas = 0;
		for (DesenhosDaBase.Parte parte : partes(p, "patio")) {
			for (double[] vaga : vagasVazias(p, parte, saida)) {
				if (vagas >= 2 || r.nextDouble() >= VAGA_VAZIA) {
					continue;
				}
				double u = r.nextDouble();
				long sv = r.nextLong();
				TipoDeCarro t = u < 0.33 ? TipoDeCarro.CAMINHAO_TANQUE_MILITAR : u < 0.55 ? TipoDeCarro.CAMINHAO_COM_SHELTER
						: u < 0.75 ? TipoDeCarro.REBOQUE_MILITAR : TipoDeCarro.PECA_SHELTER;
				Carro c;
				if (t == TipoDeCarro.PECA_SHELTER) {
					c = apeado(vaga[0], vaga[1], chao, (float) vaga[2], base, sv);
				} else {
					c = Militares.montar(t, vaga[0], vaga[1], chao, (float) vaga[2], grau(sv), base, sv);
					c = vestir(c, new SplittableRandom(Povoados.mistura(sv ^ 0x7E57L)), "patio");
				}
				if (cabe(p, c, ocupadas)) {
					novos.add(c);
					vagas++;
				}
			}
		}
		for (Carro c : saida) {
			if (c.tipo() != TipoDeCarro.JIPE || !c.deRodas()) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DOS_NOVOS ^ 0x1E9L));
			if (q.nextDouble() >= REBOQUE_NO_JIPE || !NaBase2C.dentro(unir(retangulos(p, "patio")), c.x(), c.z())) {
				continue;
			}
			Carro rb = engatado(c, chao, base, q);
			// o olhal encosta no para-choque do jipe (a mesma coluna): as colunas do próprio jipe não contam
			Set<Long> doJipe = new HashSet<>();
			ocupar(c, doJipe);
			Set<Long> semOJipe = new HashSet<>(ocupadas);
			semOJipe.removeAll(doJipe);
			if (cabe(p, rb, semOJipe)) {
				ocupar(rb, ocupadas);
				novos.add(rb);
			}
		}
		// ao lado dos tanques de combustível e na linha de voo (do lado de um caça)
		for (DesenhosDaBase.Parte parte : partes(p, "tanques")) {
			if (r.nextDouble() < TANQUE_NOS_TANQUES) {
				long sv = r.nextLong();
				Carro c = vestir(Militares.montar(TipoDeCarro.CAMINHAO_TANQUE_MILITAR, 0, 0, chao, 0, grau(sv), base, sv),
						new SplittableRandom(Povoados.mistura(sv ^ 0x7A7L)), "tanques");
				Carro posto = aoLado(p, parte, c, r, ocupadas);
				if (posto != null) {
					novos.add(posto);
				}
			}
		}
		for (Carro caca : saida) {
			if (caca.tipo() != TipoDeCarro.CACA || !caca.deRodas()) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(caca.semente() ^ SAL_DOS_NOVOS ^ 0xCACAL));
			if (q.nextDouble() >= TANQUE_NA_LINHA || !NaBase2C.dentro(unir(retangulos(p, "linha_de_voo")), caca.x(), caca.z())) {
				continue;
			}
			Carro c = naLinha(p, caca, chao, base, q, ocupadas);
			if (c != null) {
				novos.add(c);
			}
		}
		// as comunicações junto das antenas, a ambulância junto da barraca hospital, o acampamento
		for (DesenhosDaBase.Parte parte : partes(p, "antenas")) {
			double u = r.nextDouble();
			long sv = r.nextLong();
			if (u < SHELTER_NAS_ANTENAS) {
				Carro c = vestir(Militares.montar(TipoDeCarro.CAMINHAO_COM_SHELTER, 0, 0, chao, 0, Math.min(1, grau(sv)), base, sv),
						new SplittableRandom(Povoados.mistura(sv ^ 0xA7EL)), "comunicacoes");
				Carro posto = aoLado(p, parte, c, r, ocupadas);
				if (posto != null) {
					novos.add(posto);
				}
			} else if (u < SHELTER_NAS_ANTENAS + APEADO_NAS_ANTENAS) {
				Carro c = apeado(0, 0, chao, 0, base, sv);
				Carro posto = aoLado(p, parte, c, r, ocupadas);
				if (posto == null) {
					// sem lugar rente à parte (a caixa de 6 x 3 blocos nos macacos): no chão livre em volta das antenas, a 4 a 12 blocos do meio
					double[] ret = NaBase2C.noMundo(p, parte);
					Carro solto = perto(p, c, (ret[0] + ret[2]) / 2, (ret[1] + ret[3]) / 2, 4, 12, r, ocupadas);
					posto = solto == null ? null : solto.comPintura(c.cor(), c.cor2(), c.extras());
				}
				if (posto != null) {
					novos.add(posto);
				}
			}
		}
		for (DesenhosDaBase.Parte parte : partes(p, "barraca_grande")) {
			long sv = r.nextLong();
			if (r.nextDouble() < SHELTER_NA_BARRACA) {
				Carro c = vestir(Militares.montar(TipoDeCarro.CAMINHAO_COM_SHELTER, 0, 0, chao, 0, 0, base, sv),
						new SplittableRandom(Povoados.mistura(sv ^ 0xAB1L)), "ambulancia");
				Carro posto = aoLado(p, parte, c, r, ocupadas);
				if (posto != null) {
					novos.add(posto);
				}
			}
		}
		for (DesenhosDaBase.Parte parte : partes(p, "acampamento")) {
			int n = r.nextDouble() < REBOQUE_NO_ACAMPAMENTO ? 1 + r.nextInt(2) : 0;
			for (int k = 0; k < n; k++) {
				long sv = r.nextLong();
				Carro c = vestir(Militares.montar(TipoDeCarro.REBOQUE_MILITAR, 0, 0, chao, 0, Math.min(1, grau(sv)), base, sv),
						new SplittableRandom(Povoados.mistura(sv ^ 0xACAL)), "acampamento");
				Carro posto = dentroDa(p, parte, c, r, ocupadas);
				if (posto != null) {
					novos.add(posto);
				}
			}
		}
		saida.addAll(novos);
		return List.copyOf(saida);
	}

	/** O shelter apeado nos macacos (a PECA_SHELTER): a pintura da base, o mastro das comunicações. */
	private static Carro apeado(double x, double z, double chao, float rumo, long base, long sv) {
		TipoDeCarro tp = TipoDeCarro.PECA_SHELTER;
		Pinturas.Pintura pp = Pinturas.militar(tp, base, new SplittableRandom(Povoados.mistura(sv ^ 0xA9EL)));
		return new Carro(tp, x, z, chao, rumo, 0, 0, Postura.Apoio.CHAO, pp.cor(), pp.cor2(), 2, 0, 0, -1, -1, 0,
				(pp.extras() & ~(tp.bit("cruz") | tp.bit("mastro"))) | tp.bit("mastro"), 0, sv);
	}

	/** O grau do veículo novo (o parado 70%, o avariado 22%, o destruído 8%). */
	static int grau(long semente) {
		double u = new SplittableRandom(Povoados.mistura(semente ^ 0x96A0L)).nextDouble();
		return u < 0.70 ? 0 : u < 0.92 ? 1 : 2;
	}

	/**
	 * O que o veículo novo leva pelo lugar: o tanque (a mangueira enrolada; as bocas abertas em 30%), o shelter das comunicações (a caixa, o mastro
	 * deitado, os racks; a porta aberta em 40% ou arrombada em 10%), a ambulância (a caixa, a cruz, as macas; a porta aberta em 60%), o reboque do
	 * pátio (a carga com a lona ou aberta, o tanque vazio, o gerador) e o do acampamento (a cozinha, o gerador, o tanque, a carga).
	 */
	static Carro vestir(Carro c, SplittableRandom q, String onde) {
		TipoDeCarro t = c.tipo();
		int e = c.extras();
		boolean destruido = c.ferrugem() >= 3 && !c.deRodas();
		switch (t) {
			case CAMINHAO_TANQUE_MILITAR -> {
				e |= q.nextDouble() < 0.3 ? t.bit("tampas_abertas") : t.bit("tampas");
			}
			case CAMINHAO_COM_SHELTER -> {
				e |= t.bit("shelter");
				double porta = q.nextDouble();
				if (onde.equals("ambulancia")) {
					e |= t.bit("shelter_cruz") | t.bit("shelter_macas") | (porta < 0.6 ? t.bit("shelter_porta_aberta") : t.bit("shelter_porta"));
				} else {
					e |= t.bit("shelter_mastro") | t.bit("shelter_racks")
							| (porta < 0.4 ? t.bit("shelter_porta_aberta") : porta < 0.5 ? t.bit("shelter_porta_no_chao") : t.bit("shelter_porta"));
					if (onde.equals("patio") && q.nextDouble() < 0.3) {
						// o do pátio: em 30%, a ambulância
						e = (e & ~(t.bit("shelter_mastro") | t.bit("shelter_racks"))) | t.bit("shelter_cruz") | t.bit("shelter_macas");
					}
				}
			}
			case REBOQUE_MILITAR -> {
				double u = q.nextDouble();
				String[] corpos = onde.equals("acampamento") ? new String[] {"cozinha", "gerador", "tanque", "carga"}
						: new String[] {"carga", "tanque", "gerador", "torre_de_luz"};
				String corpo = corpos[(int) (u * corpos.length)];
				e |= t.bit(corpo);
				if (corpo.equals("carga") && q.nextDouble() < 0.5) {
					e |= t.bit("carga_lona");
				}
			}
			default -> {
			}
		}
		if (destruido) {
			e &= ~(t.bit("shelter_porta") | t.bit("shelter_porta_aberta"));
		}
		return c.comPintura(c.cor(), c.cor2(), e);
	}

	/** O reboque engatado atrás do jipe: o olhal no engate (o para-choque de trás do jipe), a mesma frente. */
	static Carro engatado(Carro jipe, double chao, long base, SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.REBOQUE_MILITAR;
		double yaw = Math.toRadians(jipe.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		// o fundo do jipe (33 px atrás do meio) e o olhal do reboque (44 px à frente do meio dele)
		double atras = (33 + 44 + 1) / 16.0;
		long sv = q.nextLong();
		Carro c = Militares.montar(t, jipe.x() - fx * atras, jipe.z() - fz * atras, chao, jipe.rumo(), 0, base, sv);
		return vestir(c, new SplittableRandom(Povoados.mistura(sv ^ 0x1E9L)), "patio");
	}

	/** O caminhão-tanque na linha de voo, do lado do caça, de costas para ele (a mangueira puxada vai até perto da asa). */
	static Carro naLinha(PlantaDaBase p, Carro caca, double chao, long base, SplittableRandom q, Set<Long> ocupadas) {
		TipoDeCarro t = TipoDeCarro.CAMINHAO_TANQUE_MILITAR;
		long sv = q.nextLong();
		double yaw = Math.toRadians(caca.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		for (double d : new double[] {9, 10, 11}) {
			for (int lado : new int[] {1, -1}) {
				// a direita do caça (-fz, fx) vezes o lado, a 'd' blocos do meio (a asa tem 4,75 de meia envergadura; o caminhão, 4 de meio
				// comprimento: a traseira fora da asa, a mangueira de 3,5 por baixo dela, até perto da fuselagem)
				double dx = -fz * lado;
				double dz = fx * lado;
				double x = caca.x() + dx * d;
				double z = caca.z() + dz * d;
				// de costas para o caça: a frente aponta para longe dele
				float rumo = Trens.rumo(dx, dz);
				Carro c = Militares.montar(t, x, z, chao, rumo, 0, base, sv);
				c = c.comPintura(c.cor(), c.cor2(), c.extras() | t.bit("tampas") | t.bit("mangueira_puxada"));
				if (livreAte(p, x, z, dx, dz, d - 1.5) && cabe(p, c, ocupadas)) {
					return c;
				}
			}
		}
		return null;
	}

	// ============================================================================================== o lugar no desenho

	static List<DesenhosDaBase.Parte> partes(PlantaDaBase p, String nome) {
		List<DesenhosDaBase.Parte> l = new ArrayList<>();
		for (DesenhosDaBase.Parte parte : p.desenho().partes()) {
			if (parte.nome().equals(nome)) {
				l.add(parte);
			}
		}
		return l;
	}

	static List<double[]> retangulos(PlantaDaBase p, String nome) {
		List<double[]> l = new ArrayList<>();
		for (DesenhosDaBase.Parte parte : partes(p, nome)) {
			l.add(NaBase2C.noMundo(p, parte));
		}
		return l;
	}

	/** O retângulo que cobre todos (vazio: o que não contém nada). */
	static double[] unir(List<double[]> rs) {
		if (rs.isEmpty()) {
			return new double[] {1, 1, -1, -1};
		}
		double[] u = rs.get(0).clone();
		for (double[] r : rs) {
			u[0] = Math.min(u[0], r[0]);
			u[1] = Math.min(u[1], r[1]);
			u[2] = Math.max(u[2], r[2]);
			u[3] = Math.max(u[3], r[3]);
		}
		return u;
	}

	/**
	 * As vagas vazias do pátio (o desenho de hoje: as filas de 11 ao longo de u, as vagas de 5 ao longo de v, o meio em u0 + 1 + 11 f + 5,5 e v0 + 1
	 * + 5 k + 2,5): a vaga sem veículo de antes a 2,5 blocos do meio dela, numa fila que tem algum (a frente dele é a da fila). {x, z, rumo}.
	 */
	static List<double[]> vagasVazias(PlantaDaBase p, DesenhosDaBase.Parte parte, List<Carro> deAntes) {
		List<double[]> l = new ArrayList<>();
		int w = parte.u1() - parte.u0() + 1;
		int d = parte.v1() - parte.v0() + 1;
		int filas = Math.max(0, (w - 1) / 11);
		int porFila = Math.max(0, (d - 1) / 5);
		Colocada o = p.obra();
		for (int f = 0; f < filas; f++) {
			Float rumo = null;
			List<double[]> vazias = new ArrayList<>();
			for (int k = 0; k < porFila; k++) {
				double cu = parte.u0() + 1 + 11 * f + 5.5;
				double cv = parte.v0() + 1 + 5 * k + 2.5;
				double[] m = o.mundo(cu, cv);
				Carro perto = null;
				for (Carro c : deAntes) {
					if (Math.hypot(c.x() - m[0], c.z() - m[1]) < 2.5) {
						perto = c;
					}
				}
				if (perto != null) {
					rumo = Math.round(perto.rumo() / 90f) * 90f;
				} else {
					vazias.add(new double[] {m[0], m[1]});
				}
			}
			if (rumo != null) {
				for (double[] v : vazias) {
					l.add(new double[] {v[0], v[1], rumo});
				}
			}
		}
		return l;
	}

	/** O veículo do lado de fora de uma parte (a 1,5 bloco da beira, paralelo a ela), no primeiro lugar que cabe; null se nenhum. */
	static Carro aoLado(PlantaDaBase p, DesenhosDaBase.Parte parte, Carro molde, SplittableRandom r, Set<Long> ocupadas) {
		double[] ret = NaBase2C.noMundo(p, parte);
		double meio = molde.tipo().largura / 32.0 + 1.5;
		double meioComp = molde.tipo().comprimento / 32.0;
		List<double[]> lugares = new ArrayList<>();
		double cx = (ret[0] + ret[2]) / 2;
		double cz = (ret[1] + ret[3]) / 2;
		for (double d : new double[] {0, -0.3, 0.3}) {
			double ax = cx + d * Math.max(0, ret[2] - ret[0] - 2 * meioComp);
			double az = cz + d * Math.max(0, ret[3] - ret[1] - 2 * meioComp);
			lugares.add(new double[] {ax, ret[1] - meio, 90});
			lugares.add(new double[] {ax, ret[3] + meio, 270});
			lugares.add(new double[] {ret[0] - meio, az, 0});
			lugares.add(new double[] {ret[2] + meio, az, 180});
		}
		int inicio = r.nextInt(lugares.size());
		for (int i = 0; i < lugares.size(); i++) {
			double[] l = lugares.get((inicio + i) % lugares.size());
			float rumo = (float) (l[2] + (r.nextBoolean() ? 0 : 180) + (r.nextDouble() - 0.5) * 8);
			Carro c = new Carro(molde.tipo(), l[0], l[1], molde.chao(), rumo, 0, molde.rolagem(), molde.apoio(), molde.cor(), molde.cor2(), molde.ferrugem(),
					molde.vidro(), molde.rodas(), molde.portaAberta(), molde.portaFaltando(), molde.amassado(), molde.extras(), 0, molde.semente());
			if (cabe(p, c, ocupadas)) {
				return c;
			}
		}
		return null;
	}

	/** O veículo dentro de uma parte (o acampamento), num lugar livre sorteado; null se nenhum. */
	static Carro dentroDa(PlantaDaBase p, DesenhosDaBase.Parte parte, Carro molde, SplittableRandom r, Set<Long> ocupadas) {
		double[] h = NaBase2C.noMundo(p, parte);
		double margem = 1 + Math.max(molde.tipo().comprimento, molde.tipo().largura) / 32.0;
		for (int k = 0; k < 24; k++) {
			double x = h[0] + margem + r.nextDouble() * Math.max(0, h[2] - h[0] - 2 * margem);
			double z = h[1] + margem + r.nextDouble() * Math.max(0, h[3] - h[1] - 2 * margem);
			float rumo = (float) (r.nextInt(4) * 90 + (r.nextDouble() - 0.5) * 30);
			Carro c = new Carro(molde.tipo(), x, z, molde.chao(), rumo, 0, molde.rolagem(), molde.apoio(), molde.cor(), molde.cor2(), molde.ferrugem(),
					molde.vidro(), molde.rodas(), molde.portaAberta(), molde.portaFaltando(), molde.amassado(), molde.extras(), 0, molde.semente());
			if (cabe(p, c, ocupadas)) {
				return c;
			}
		}
		return null;
	}

	/** A peça perto de (x, z), a 'de' a 'ate' blocos, de um jeito torto; null se nada cabe. */
	static Carro perto(PlantaDaBase p, Carro molde, double x, double z, double de, double ate, SplittableRandom r, Set<Long> ocupadas) {
		for (int k = 0; k < 24; k++) {
			double a = r.nextDouble() * Math.PI * 2;
			double d = de + r.nextDouble() * (ate - de);
			float rumo = (float) (r.nextDouble() * 360);
			Carro c = new Carro(molde.tipo(), x + Math.cos(a) * d, z + Math.sin(a) * d, molde.chao(), rumo, 0, 0, Postura.Apoio.CHAO, molde.cor(), -1,
					molde.ferrugem(), 0, 0, -1, -1, 0, molde.extras(), 0, molde.semente());
			if (cabe(p, c, ocupadas)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * Cabe: todas as colunas da pegada no CHÃO LIVRE do desenho (o piso da base na camada do chão, nada da obra de 1 a 3 acima dela: nem
	 * prédio, nem tanque, nem cerca) e nenhuma ocupada; com o bloco do meio. Se cabe, passa a ocupar.
	 */
	static boolean cabe(PlantaDaBase p, Carro c, Set<Long> ocupadas) {
		if (!Pegada.temMeio(c) && c.tipo().categoria != TipoDeCarro.Categoria.PECA) {
			return false;
		}
		Set<Long> minhas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			long k = Bombeiros4C.chave(cel.x(), cel.z());
			if (ocupadas.contains(k) || !chaoLivre(p, cel.x(), cel.z())) {
				return false;
			}
			minhas.add(k);
		}
		if (minhas.isEmpty()) {
			return false;
		}
		ocupadas.addAll(minhas);
		return true;
	}

	/** A coluna é do piso livre do desenho da base? */
	static boolean chaoLivre(PlantaDaBase p, int x, int z) {
		Colocada o = p.obra();
		int[] r = o.retangulo();
		if (x < r[0] || x > r[2] || z < r[1] || z > r[3]) {
			return false;
		}
		int[] uv = o.local(x, z);
		if (o.obra().em(uv[0], 0, uv[1]) == Material.NADA) {
			return false;
		}
		for (int y = 1; y <= 3; y++) {
			if (o.obra().em(uv[0], y, uv[1]) != Material.NADA) {
				return false;
			}
		}
		return true;
	}

	/** O chão de trás do caminhão (até 2 blocos atrás da traseira) é livre (o piso do desenho, sem veículo)? */
	static boolean atrasLivre(PlantaDaBase p, Carro c, Set<Long> ocupadas) {
		double yaw = Math.toRadians(c.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double fundo = c.tipo().comprimento / 32.0;
		for (double a = 0.3; a <= 2.0; a += 0.5) {
			for (double l = -1.0; l <= 1.0; l += 0.5) {
				double x = c.x() - fx * (fundo + a) - fz * l;
				double z = c.z() - fz * (fundo + a) + fx * l;
				int bx = (int) Math.floor(x);
				int bz = (int) Math.floor(z);
				if (ocupadas.contains(Bombeiros4C.chave(bx, bz)) || !chaoLivre(p, bx, bz)) {
					return false;
				}
			}
		}
		return true;
	}

	/** O chão do meio do caminhão até 'ate' blocos na direção (dx, dz) (a mangueira no chão) é do piso livre? */
	static boolean livreAte(PlantaDaBase p, double x, double z, double dx, double dz, double ate) {
		for (double a = 0; a <= ate; a += 0.5) {
			if (!chaoLivre(p, (int) Math.floor(x - dx * a), (int) Math.floor(z - dz * a))) {
				return false;
			}
		}
		return true;
	}

	static void ocupar(Carro c, Set<Long> ocupadas) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			ocupadas.add(Bombeiros4C.chave(cel.x(), cel.z()));
		}
	}
}
