package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O ATENDIMENTO DE SOLO DO PÁTIO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.5): os veículos novos em volta dos aviões
 * parados nas posições, num sorteio à parte (o SAL, pela semente do aeroporto: os veículos de hoje do NoAeroporto e os aviões não mudam; os
 * novos desviam deles):
 * <ul>
 * <li>o GERADOR DE SOLO (AE 31; o carrinho de partida fundido): em GERADOR das posições com jato ou turbo-hélice, à direita e à frente da roda do
 * nariz, de frente para ela, com o cabo ESTICADO até debaixo do nariz (ou enrolado, ou cortado: o cobre levado); as portas de inspeção ABERTAS
 * com o miolo vazio em 80% deles; o pneu no aro, tombado em 6%; e 1 ou 2 SOLTOS no pátio por aeroporto;</li>
 * <li>o REBOCADOR DE AVIÕES (AE 32): em REBOCADOR das posições com jato (no máximo 2 por aeroporto), na frente do nariz, de frente para o
 * avião, ENGATADO pela barra na roda do nariz (60%), ou solto com a barra atrás, ou sem ela; sem lugar na frente do nariz (o mais comum: a
 * barra de parada a 12 do terminal), solto AO LADO do avião, do lado esquerdo, paralelo à fuselagem; a cabine sem os vidros (o vidro "sem"), o
 * giroflex apagado; e a BARRA SOLTA no chão (PECA_BARRA_DE_REBOQUE) junto de 1 a 3 posições;</li>
 * <li>a ESTEIRA DE PORÃO (AE 33 ⚑): em ESTEIRA das posições com jato ou turbo-hélice, de través ao avião, do lado direito, a ponta na porta do
 * porão (a lança do Mecanismo a sobe até a soleira dele), com 1 a 3 malas paradas na subida em 30%, a lona inteira, rasgada ou sem; abaixada e
 * parada na beira da posição quando a porta não serve; tombada em 5%;</li>
 * <li>a CENA DO ATENDIMENTO PARADO (AE 39): em CENA dos aeroportos, uma posição com tudo junto (o gerador com o cabo no nariz, o rebocador
 * engatado, a esteira na porta do porão com as malas), os CONES das Ruínas nas pontas das asas e na frente dos motores e 1 a 3 malas caídas
 * debaixo da porta do porão (as malas novas); a abandonada às pressas (a esteira tombada, as malas espalhadas) e a saqueada (o gerador aberto e
 * vazio, as malas abertas). A carreta de contêiner e o calço ficam para a onda 4 (a lista).</li>
 * </ul>
 * NADA SE ENCOSTA (a mesma regra do NoAeroporto): a caixa de cada um longe das dos veículos de hoje e dos já postos, as colunas no pátio e no
 * chão livre, a caixa com a altura longe das dos aviões, nenhuma célula numa célula de avião. Conta pura, guardada pela semente do aeroporto.
 */
public final class AtendimentoDeSolo {
	public static final long SAL = 0xCA77_0066L;
	/** O sal do que a 2ª parte da 4C pôs na cena largada (a carreta, a mesa, a cadeira: extrasDa4C2). */
	static final long SAL_DA_4C2 = 0xCA77_005AL;
	static final double GERADOR = 0.25;
	static final double REBOCADOR = 0.25;
	static final double ESTEIRA = 0.35;
	/** A 2ª parte da 4C: a mesa da equipe na cena largada e a cadeira com ela. */
	static final double MESA_NA_LARGADA = 0.6;
	static final double CADEIRA_COM_A_MESA = 0.8;
	static final double CENA = 0.25;
	static final double ENGATADO = 0.6;
	static final double ABERTO = 0.8;
	static final double MALAS_NA_ESTEIRA = 0.3;
	static final int REBOCADORES_POR_AEROPORTO = 2;
	static final double FOLGA = NoAeroporto.FOLGA;

	/** As medidas de cada família ({a roda do nariz atrás da ponta, o porão atrás da ponta, a meia fuselagem, a soleira do porão, a meia
	 * envergadura, o motor atrás da ponta e de lado}; metros, proposta do agente pelos aviões de verdade da classe). */
	static final Map<String, double[]> FAMILIAS = Map.of(
			"jato_medio", new double[] {5.0, 9.0, 2.0, 2.0, 16.5, 13.0, 5.5},
			"jato_regional", new double[] {4.0, 7.0, 1.6, 1.6, 13.0, 11.0, 2.4},
			"turboelice_regional", new double[] {3.0, 19.0, 1.4, 1.3, 13.5, 9.5, 4.0},
			"jato_largo", new double[] {7.0, 12.0, 3.0, 2.6, 28.0, 20.0, 9.5});

	/** O que a 2C pôs no pátio de um aeroporto: os veículos (com o Mecanismo: a esteira na lança), os miúdos (os cones, as malas) e a cena. */
	public record Patio(List<NoAeroporto.NoPatio> veiculos, List<Miudos2C.Miudo> miudos, int posicaoDaCena, Largada largada) {
	}

	/** A cena largada como a 2C a pôs (a 2ª parte da 4C lê, extrasDa4C2): o referencial do avião, às pressas, a semente do sorteio dela. */
	record Largada(Referencia ref, boolean apressas, long semente) {
	}

	private static final Patio VAZIO = new Patio(List.of(), List.of(), -1, null);
	private static final Map<Long, Patio> GUARDADOS = new ConcurrentHashMap<>();
	private static final Map<Long, Patio> DA_4C2 = new ConcurrentHashMap<>();

	private AtendimentoDeSolo() {
	}

	static void esquecer() {
		GUARDADOS.clear();
		DA_4C2.clear();
	}

	/** Os veículos da 2C dos pátios perto (o meio no retângulo alargado do ALCANCE). */
	public static List<NoAeroporto.NoPatio> perto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<NoAeroporto.NoPatio> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		int a = TipoDeCarro.ALCANCE;
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (NoAeroporto.NoPatio v : doAeroporto(p).veiculos()) {
				Carro c = v.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(v);
				}
			}
		}
		return saida;
	}

	/** Os miúdos da 2C dos pátios perto que caem no chunk. */
	public static List<Miudos2C.Miudo> miudosPerto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Miudos2C.Miudo> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		int a = 40;
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (Miudos2C.Miudo m : doAeroporto(p).miudos()) {
				if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
					saida.add(m);
				}
			}
		}
		return saida;
	}

	/** O pátio de um aeroporto, calculado uma vez e guardado. */
	public static Patio doAeroporto(PlantaDoAeroporto p) {
		long chave = p.sitio().semente();
		Patio g = GUARDADOS.get(chave);
		if (g != null) {
			return g;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		Patio novo = calcular(p);
		Patio antes = GUARDADOS.putIfAbsent(chave, novo);
		return antes != null ? antes : novo;
	}

	/** O pátio sendo posto: as caixas de hoje (os veículos do NoAeroporto) e as dos postos, os aviões. */
	private static final class Patio2 {
		final PlantaDoAeroporto p;
		final double chao;
		final List<Caixa> caixas = new ArrayList<>();
		final List<CaixaAlta> dosAvioes;
		final Set<Long> celulasDosAvioes;
		final List<NoAeroporto.NoPatio> veiculos = new ArrayList<>();
		final List<Miudos2C.Miudo> miudos = new ArrayList<>();
		int grupo = 1000;
		/** A cena largada (o cena a anota). */
		Largada largada;
		/** Só na 2ª parte da 4C (extrasDa4C2): as colunas dos miúdos que já estão no pátio (nenhum veículo em cima, nenhum miúdo na mesma). */
		final Set<Long> miudosOcupados = new HashSet<>();
		boolean contarMiudos;

		Patio2(PlantaDoAeroporto p, Avioes.Plano avioes) {
			this.p = p;
			this.chao = p.altura() + 1;
			this.dosAvioes = avioes.caixasDasPosicoes();
			this.celulasDosAvioes = avioes.celulas();
			for (NoAeroporto.NoPatio v : NoAeroporto.doAeroporto(p)) {
				this.caixas.add(NoAeroporto.caixa(v.carro(), v.mecanismo()));
			}
		}

		boolean por(Carro c, Mecanismo m, NoAeroporto.Cena cena, int i) {
			if (c == null || !Pegada.temMeio(c)) {
				return false;
			}
			Caixa k = NoAeroporto.caixa(c, m);
			for (Caixa o : this.caixas) {
				if (k.cruza(o, FOLGA)) {
					return false;
				}
			}
			if (!NoAeroporto.colunasLivres(this.p, k) || NoAeroporto.encostaNosAvioes(this.dosAvioes, k, c, m, FOLGA)) {
				return false;
			}
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				if (this.celulasDosAvioes.contains(Montagem.chave(cel.x(), cel.y(), cel.z()))
						|| this.contarMiudos && this.miudosOcupados.contains(coluna(cel.x(), cel.z()))) {
					return false;
				}
			}
			this.caixas.add(k);
			this.veiculos.add(new NoAeroporto.NoPatio(c, m, cena, this.grupo++, i));
			return true;
		}

		/** Um miúdo no chão do pátio (a coluna no pátio e no chão livre, fora das caixas dos veículos e das células dos aviões). */
		void miudo(double x, double z, Miudos2C.Coisa coisa, int forma, int cor, int rumo) {
			int bx = (int) Math.floor(x);
			int bz = (int) Math.floor(z);
			if (!this.p.patio(bx, bz) || !this.p.chaoLivre(bx, bz) || this.contarMiudos && this.miudosOcupados.contains(coluna(bx, bz))) {
				return;
			}
			Caixa k = new Caixa(bx + 0.5, bz + 0.5, 1, 0, 0.5, 0.5);
			for (Caixa o : this.caixas) {
				if (k.cruza(o, 0.05)) {
					return;
				}
			}
			int y = (int) this.chao;
			for (int dy = 0; dy < 3; dy++) {
				if (this.celulasDosAvioes.contains(Montagem.chave(bx, y + dy, bz))) {
					return;
				}
			}
			this.miudos.add(new Miudos2C.Miudo(bx, y, bz, coisa, forma, cor, rumo));
			if (this.contarMiudos) {
				this.miudosOcupados.add(coluna(bx, bz));
			}
		}
	}

	/** A chave da coluna (x, z). */
	static long coluna(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	static Patio calcular(PlantaDoAeroporto p) {
		Avioes.Plano plano = Avioes.dasPosicoes(p);
		Patio2 pt = new Patio2(p, plano);
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.sitio().semente() ^ SAL));
		boolean comCena = r.nextDouble() < CENA;
		double uCena = r.nextDouble();
		int soltos = 1 + r.nextInt(2);
		int barrasSoltas = 1 + r.nextInt(3);
		long sp = r.nextLong();
		List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
		List<Integer> comAviao = new ArrayList<>();
		java.util.Map<Integer, Avioes.Aviao> porLugar = new java.util.HashMap<>();
		for (Avioes.Aviao a : plano.avioes()) {
			if (a.cena() == Avioes.Cena.POSICAO && FAMILIAS.containsKey(a.familia())) {
				porLugar.put(a.lugar(), a);
				comAviao.add(a.lugar());
			}
		}
		comAviao.sort(Integer::compare);
		int cena = comCena && !comAviao.isEmpty() ? comAviao.get((int) (uCena * comAviao.size())) : -1;
		int rebocadores = 0;
		int i = 0;
		for (int k = 0; k < lugares.size(); k++) {
			PlantaDoAeroporto.Lugar l = lugares.get(k);
			if (l.onde() != Onde.POSICAO) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(sp ^ (k + 1) * 0x9E37_79B9_7F4A_7C15L));
			boolean gerador = q.nextDouble() < GERADOR;
			boolean rebocador = q.nextDouble() < REBOCADOR;
			boolean esteira = q.nextDouble() < ESTEIRA;
			long sg = q.nextLong();
			long sr = q.nextLong();
			long se = q.nextLong();
			long sc = q.nextLong();
			Avioes.Aviao a = porLugar.get(k);
			if (a == null) {
				i++;
				continue;
			}
			boolean naCena = k == cena;
			Referencia ref = new Referencia(p, l, a);
			if (gerador || naCena) {
				gerador(pt, ref, i, new SplittableRandom(Povoados.mistura(sg)), naCena);
			}
			boolean jato = !a.familia().startsWith("turbo");
			if ((rebocador && jato && rebocadores < REBOCADORES_POR_AEROPORTO) || naCena) {
				rebocadores += rebocador(pt, ref, i, new SplittableRandom(Povoados.mistura(sr)), naCena) ? 1 : 0;
			}
			if (esteira || naCena) {
				esteira(pt, ref, i, new SplittableRandom(Povoados.mistura(se)), naCena);
			}
			if (naCena) {
				cena(pt, ref, new SplittableRandom(Povoados.mistura(sc)));
			}
			i++;
		}
		// os soltos: os geradores e as barras de reboque largados no pátio, perto das posições
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sp ^ 0x5017_05L));
		for (int s = 0; s < soltos + barrasSoltas && !lugares.isEmpty(); s++) {
			PlantaDoAeroporto.Lugar l = lugares.get(q.nextInt(lugares.size()));
			boolean barra = s >= soltos;
			double ang = q.nextDouble() * 360;
			double dist = l.tamanho() / 2.0 - 3 - q.nextDouble() * 4;
			double[] f = Trens.frente(l.rumo());
			double[] d = Trens.direita(f);
			double lado = q.nextBoolean() ? 1 : -1;
			double ao = (q.nextDouble() - 0.5) * l.tamanho() * 0.6;
			double x = l.x() + d[0] * dist * lado + f[0] * ao;
			double z = l.z() + d[1] * dist * lado + f[1] * ao;
			long sv = q.nextLong();
			if (l.onde() != Onde.POSICAO) {
				continue;
			}
			if (barra) {
				Carro c = new Carro(TipoDeCarro.PECA_BARRA_DE_REBOQUE, x, z, pt.chao, (float) ang, 0, 0, Postura.Apoio.CHAO, 0xC8A23A, -1, 2, 0, 0, -1, -1, 0, 0,
						0, sv);
				pt.por(c, Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, -1);
			} else {
				Carro c = geradorEm(sv, x, z, pt.chao, (float) ang, 0, false);
				pt.por(c, Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, -1);
			}
		}
		return new Patio(List.copyOf(pt.veiculos), List.copyOf(pt.miudos), cena, pt.largada);
	}

	// ============================================================================================== a 2ª parte da 4C na cena largada
	/** Os veículos da 2ª parte da 4C na cena largada dos pátios perto (o meio no retângulo alargado do ALCANCE). */
	static List<NoAeroporto.NoPatio> perto4C2(Rodovias r, int x0, int z0, int x1, int z1) {
		List<NoAeroporto.NoPatio> saida = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return saida;
		}
		int a = TipoDeCarro.ALCANCE;
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (NoAeroporto.NoPatio v : extrasDa4C2(p, r).veiculos()) {
				Carro c = v.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(v);
				}
			}
		}
		return saida;
	}

	/** Os miúdos da 2ª parte da 4C na cena largada dos pátios perto que caem no chunk. */
	static List<Miudos2C.Miudo> miudosPerto4C2(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Miudos2C.Miudo> saida = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return saida;
		}
		int a = 40;
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (Miudos2C.Miudo m : extrasDa4C2(p, r).miudos()) {
				if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
					saida.add(m);
				}
			}
		}
		return saida;
	}

	/**
	 * O que a 2ª parte da 4C (10/11/2026; a RegraDa4C2; a ficha AE 39 e a lista §3.5: "a mesa, a cadeira, a carreta e o calço") pôs na cena
	 * largada do aeroporto, DEPOIS de todos os de antes (o pátio da 2C, os da 4C da 1ª parte, os aviões com os destroços e os miúdos deles: nenhum
	 * deles anda nem some), num sorteio à parte (a semente que a cena anotou): a CARRETA DE CONTÊINER vazia tombada perto da porta do porão na
	 * largada às pressas; a MESA DOBRÁVEL da equipe perto da asa esquerda (de pé; tombada de lado em 1 de 4 das às pressas) e a CADEIRA DE
	 * PLÁSTICO virada para ela (tombada de costas em 1 de 3; branca ou verde). Só onde o pátio está livre. Fora da 2ª parte, nada. Guardado
	 * pelo aeroporto.
	 */
	static Patio extrasDa4C2(PlantaDoAeroporto p, Rodovias r) {
		if (!RegraDa4C2.ativa()) {
			return VAZIO;
		}
		long chave = p.sitio().semente();
		Patio g = DA_4C2.get(chave);
		if (g != null) {
			return g;
		}
		if (DA_4C2.size() > 256) {
			DA_4C2.clear();
		}
		Patio novo = calcular4C2(p, r);
		Patio antes = DA_4C2.putIfAbsent(chave, novo);
		return antes != null ? antes : novo;
	}

	private static Patio calcular4C2(PlantaDoAeroporto p, Rodovias r) {
		Patio base = doAeroporto(p);
		Largada lg = base.largada();
		if (lg == null) {
			return VAZIO;
		}
		Avioes.Plano plano = Avioes.doAeroporto(p, r);
		Patio2 pt = new Patio2(p, plano);
		pt.contarMiudos = true;
		Aeroporto4C.DoAeroporto d4 = Aeroporto4C.doAeroporto(p, r);
		for (List<NoAeroporto.NoPatio> l : List.of(base.veiculos(), d4.veiculos())) {
			for (NoAeroporto.NoPatio v : l) {
				pt.caixas.add(NoAeroporto.caixa(v.carro(), v.mecanismo()));
			}
		}
		for (List<Miudos2C.Miudo> l : List.of(base.miudos(), d4.miudos())) {
			for (Miudos2C.Miudo m : l) {
				pt.miudosOcupados.add(coluna(m.x(), m.z()));
			}
		}
		for (Avioes.Miudo m : plano.miudos()) {
			pt.miudosOcupados.add(coluna(m.x(), m.z()));
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(lg.semente() ^ SAL_DA_4C2));
		Referencia ref = lg.ref();
		double[] m = ref.medidas();
		if (lg.apressas()) {
			for (double[] d : new double[][] {{3, 3}, {4.5, 3.5}, {2, 5}, {5, 5}}) {
				double[] w = ref.em(m[1] + d[0], m[2] + d[1]);
				float rumo = (float) (q.nextDouble() * 360);
				Carro c = new Carro(TipoDeCarro.CARRETA_DE_CONTEINER, w[0], w[1], pt.chao, rumo, 0, q.nextBoolean() ? 90 : -90, Postura.Apoio.CHAO,
						0xC8A23A, -1, 2, 0, 0, -1, -1, 0, 0, 0, q.nextLong());
				if (pt.por(c, Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, -1)) {
					break;
				}
			}
		}
		// ⛑ 13/11/2026 (o julgamento: a mesa saía em 11 de 11 cenas, o detalhe de todas): a mesa em MESA_NA_LARGADA das cenas, a cadeira em
		// CADEIRA_COM_A_MESA das com a mesa
		if (q.nextDouble() < MESA_NA_LARGADA) {
			double[] mesa = ref.em(m[5] - 1, -(m[4] - 3));
			int rumo = q.nextInt(4);
			pt.miudo(mesa[0], mesa[1], Miudos2C.Coisa.MESA_DOBRAVEL, lg.apressas() && q.nextInt(4) == 0 ? 2 : 0, 0, rumo);
			if (q.nextDouble() < CADEIRA_COM_A_MESA) {
				double[] cadeira = ref.em(m[5] - 1, -(m[4] - 4.5));
				pt.miudo(cadeira[0], cadeira[1], Miudos2C.Coisa.CADEIRA_DE_PLASTICO, q.nextInt(3) == 0 ? 1 : 0, q.nextInt(3) == 0 ? 1 : 0, (rumo + 2) % 4);
			}
		}
		return new Patio(List.copyOf(pt.veiculos), List.copyOf(pt.miudos), base.posicaoDaCena(), null);
	}

	/**
	 * O referencial do avião da posição: a ponta do nariz (onde a planta para o nariz), f (para o nariz), d (a direita do avião) e as medidas
	 * da família dele.
	 */
	record Referencia(double nx, double nz, double[] f, double[] d, double[] medidas, Avioes.Aviao aviao) {
		Referencia(PlantaDoAeroporto p, PlantaDoAeroporto.Lugar l, Avioes.Aviao a) {
			this(l.x() + Trens.frente(l.rumo())[0] * p.paradaDoNariz(l), l.z() + Trens.frente(l.rumo())[1] * p.paradaDoNariz(l), Trens.frente(l.rumo()),
					Trens.direita(Trens.frente(l.rumo())), FAMILIAS.get(a.familia()), a);
		}

		/** O ponto 'atras' metros atrás da ponta do nariz e 'lado' metros para a direita do avião: {x, z}. */
		double[] em(double atras, double lado) {
			return new double[] {this.nx - this.f[0] * atras + this.d[0] * lado, this.nz - this.f[1] * atras + this.d[1] * lado};
		}
	}

	/** Um gerador de solo pela semente (a pintura civil, a ferrugem, o pneu no aro, os amassados de parado: o veículo de serviço de sempre). */
	static Carro geradorEm(long semente, double x, double z, double chao, float rumo, float rolagem, boolean cena) {
		Carro c = NoAeroporto.veiculo(TipoDeCarro.GERADOR_DE_SOLO, semente, x, z, chao, rumo, rolagem, 0);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ 0x6E5L));
		Pinturas.Pintura p = Pinturas.deSolo(false, 0, q);
		TipoDeCarro t = TipoDeCarro.GERADOR_DE_SOLO;
		int ex = q.nextDouble() < ABERTO ? t.bit("portas_abertas") : t.bit("portas_fechadas");
		double u = q.nextDouble();
		ex |= u < 0.5 ? t.bit("cabo_enrolado") : u < 0.8 ? t.bit("cabo_cortado") : t.bit("cabo_esticado");
		return c.comPintura(p.cor(), -1, ex);
	}

	/** O gerador da posição: à direita e à frente da roda do nariz, de frente para ela, o cabo esticado até debaixo do nariz. */
	private static boolean gerador(Patio2 pt, Referencia ref, int i, SplittableRandom q, boolean naCena) {
		long sv = q.nextLong();
		boolean tombado = !naCena && q.nextDouble() < 0.06;
		double roda = ref.medidas()[0];
		for (double[] o : new double[][] {{roda - 2.6, 3.4}, {roda - 2.0, 4.2}, {roda - 3.2, 4.8}}) {
			double[] w = ref.em(o[0], o[1]);
			double[] alvo = ref.em(roda - 0.5, 0);
			float rumo = Trens.rumo(alvo[0] - w[0], alvo[1] - w[1]);
			Carro c = geradorEm(sv, w[0], w[1], pt.chao, rumo, tombado ? 90 : 0, naCena);
			TipoDeCarro t = TipoDeCarro.GERADOR_DE_SOLO;
			int ex = c.extras() & ~(t.bit("cabo_enrolado") | t.bit("cabo_cortado") | t.bit("cabo_esticado"));
			ex |= tombado ? t.bit("cabo_cortado") : naCena || q.nextDouble() < 0.6 ? t.bit("cabo_esticado") : t.bit("cabo_enrolado");
			Carro cm = NoAeroporto.comMeio(t, c.semente(), c.x(), c.z(), c.chao(), c.rumo(), c.rolagem(), ex, true);
			if (cm != null && pt.por(cm.comPintura(c.cor(), -1, ex), Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, i)) {
				return true;
			}
		}
		return false;
	}

	/** O rebocador na frente do nariz, de frente para o avião, a barra engatada na roda do nariz (ou solto, com a barra atrás ou sem). */
	private static boolean rebocador(Patio2 pt, Referencia ref, int i, SplittableRandom q, boolean naCena) {
		TipoDeCarro t = TipoDeCarro.REBOCADOR_DE_AVIOES;
		long sv = q.nextLong();
		double u = q.nextDouble();
		boolean engatado = naCena || u < ENGATADO;
		boolean giroflex = q.nextDouble() < 0.6;
		int ex = (engatado ? t.bit("barra_frente") : u < 0.85 ? t.bit("barra_tras") : 0) | (giroflex ? t.bit("giroflex") : 0);
		double roda = ref.medidas()[0];
		// engatado: a ponta da barra (a cabeça) na roda do nariz; o meio do rebocador a 0,4 + 4,5 + 3,4 dela, para a frente
		double meio = (t.comprimento / 2.0 + 2 + 72 + 4) / 16.0;
		float rumo = Trens.rumo(-ref.f()[0], -ref.f()[1]);
		for (double extra : engatado ? new double[] {0, 0.5, 1.0} : new double[] {1.5, 3, 4.5}) {
			double[] w = ref.em(roda - meio - extra, 0);
			Carro c = NoAeroporto.comMeio(t, sv, w[0], w[1], pt.chao, rumo + (float) ((q.nextDouble() - 0.5) * 4), 0, ex, true);
			if (c != null && pt.por(c, Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, i)) {
				return true;
			}
		}
		// ⛑ 30/10/2026 (a medida do Frente2CTest: nenhum rebocador em 8 aeroportos, as 24 tentativas fora do pátio): o nariz para a 12 do terminal
		// (menos onde um lote chega perto), e o rebocador com a barra pede ~10 na frente dele. Sem lugar ali, SOLTO ao lado do avião, do lado
		// esquerdo (o direito é do gerador e da esteira), paralelo à fuselagem e de frente para onde o nariz aponta, a barra atrás em 40% (ou sem)
		int exLado = (q.nextDouble() < 0.4 ? t.bit("barra_tras") : 0) | (giroflex ? t.bit("giroflex") : 0);
		double lado = -(ref.medidas()[2] + 0.8 + t.largura / 32.0);
		float rumoLado = Trens.rumo(ref.f()[0], ref.f()[1]);
		for (double atras : new double[] {roda + 1, roda + 4, roda + 7, roda + 10, roda + 13}) {
			double[] w = ref.em(atras, lado);
			Carro c = NoAeroporto.comMeio(t, sv, w[0], w[1], pt.chao, rumoLado + (float) ((q.nextDouble() - 0.5) * 6), 0, exLado, true);
			if (c != null && pt.por(c, Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, i)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A esteira de porão: de través, do lado direito, a ponta da frente na fuselagem na altura do porão, a lança subindo a ponta até a soleira; a
	 * lona, as malas paradas, tombada em 5% (fora da cena) ou na cena abandonada.
	 */
	private static boolean esteira(Patio2 pt, Referencia ref, int i, SplittableRandom q, boolean naCena) {
		TipoDeCarro t = TipoDeCarro.ESTEIRA_DE_PORAO;
		long sv = q.nextLong();
		double ul = q.nextDouble();
		int ex = ul < 0.7 ? t.bit("lona") : ul < 0.9 ? t.bit("lona_rasgada") : 0;
		if (naCena || q.nextDouble() < MALAS_NA_ESTEIRA) {
			int n = 1 + q.nextInt(3);
			ex |= t.bit("malas_1") | (n > 1 ? t.bit("malas_2") : 0) | (n > 2 ? t.bit("malas_3") : 0);
		}
		boolean tombada = !naCena && q.nextDouble() < 0.05;
		double[] m = ref.medidas();
		// a ponta da frente (z -60 px) a 0,4 do casco: o meio da esteira a meia fuselagem + 0,4 + 3,75 para a direita, no porão
		double lado = m[2] + 0.4 + t.comprimento / 32.0;
		float rumo = Trens.rumo(-ref.d()[0], -ref.d()[1]);
		// a lança que põe a ponta da esteira (112 px do pivô, a 12 px do chão) na soleira do porão
		double alto = m[3] * 16 - 12;
		double lanca = Math.max(0, Math.min(18, Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, alto / 112.0)))) - 5));
		for (double ao : new double[] {0, 0.6, -0.6, 1.2, -1.2}) {
			double[] w = ref.em(m[1] + ao, lado);
			Carro c = NoAeroporto.comMeio(t, sv, w[0], w[1], pt.chao, tombada ? rumo : rumo, tombada ? 90 : 0, ex, tombada);
			if (c != null && pt.por(c, tombada ? Mecanismo.REPOUSO : new Mecanismo(0, 0, 0, 1, 0, (float) lanca), NoAeroporto.Cena.SOLTO, i)) {
				return true;
			}
		}
		// a porta não serve: abaixada na beira, ao comprido do avião, mais longe
		for (double ao : new double[] {2, 4}) {
			double[] w = ref.em(m[1] + ao, lado + 3);
			Carro c = NoAeroporto.comMeio(t, sv, w[0], w[1], pt.chao, Trens.rumo(ref.f()[0], ref.f()[1]), 0, ex, true);
			if (c != null && pt.por(c, Mecanismo.REPOUSO, NoAeroporto.Cena.SOLTO, i)) {
				return true;
			}
		}
		return false;
	}

	/** A cena: os cones nas pontas das asas e na frente dos motores, e as malas caídas debaixo da porta do porão (abertas na saqueada). */
	private static void cena(Patio2 pt, Referencia ref, SplittableRandom q) {
		double[] m = ref.medidas();
		boolean saqueada = q.nextDouble() < 0.3;
		boolean apressas = !saqueada && q.nextDouble() < 0.4;
		for (int s : new int[] {-1, 1}) {
			double[] ponta = ref.em(m[5] + 3, s * (m[4] - 0.5));
			pt.miudo(ponta[0], ponta[1], Miudos2C.Coisa.CONE, 0, 0, 0);
			double[] motor = ref.em(m[5] - 2.5, s * m[6]);
			pt.miudo(motor[0], motor[1], Miudos2C.Coisa.CONE, 0, 0, 0);
		}
		int malas = (apressas ? 3 : 1) + q.nextInt(3);
		for (int k = 0; k < malas; k++) {
			double[] w = ref.em(m[1] + (q.nextDouble() - 0.5) * (apressas ? 6 : 2.5), m[2] + 0.6 + q.nextDouble() * (apressas ? 4 : 1.5));
			Miudos2C.Miudo mala = Miudos2C.mala(0, 0, 0, q.nextInt(4), q);
			int forma = saqueada ? (mala.coisa() == Miudos2C.Coisa.MALA_DE_BORDO ? 2 : 2) : mala.forma();
			pt.miudo(w[0], w[1], mala.coisa(), forma, mala.cor(), mala.rumo());
		}
		// a 2ª parte da 4C (10/11/2026): a cena anota a largada (o referencial, às pressas, uma semente do fim do sorteio dela: os de antes não
		// andam); o que ela põe vem depois de todos (extrasDa4C2)
		pt.largada = new Largada(ref, apressas, q.nextLong());
	}
}
