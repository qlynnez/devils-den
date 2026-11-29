package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * AS MOTOS E AS BICICLETAS NA CALÇADA (pedido do dono, 07/10/2026: "Inclua motos e bicicletas nas calçadas também",
 * o que tinha ficado para depois). Nas ruas e nas avenidas das vilas e das metrópoles, de vez em quando:
 * - um lugar a cada ESPACO_METROPOLE (ou ESPACO_VILA) blocos de rua, em média, de cada lado (de 0,6 a 1,4 vezes isso
 *   entre um e o outro), espalhados pela calçada que fica entre as margens das esquinas; como parte deles não serve (o
 *   poste, a laje que falta, o mobiliário), ficam cerca de um terço dos veículos da rua (NaCalcadaTest);
 * - mais motos na metrópole (65%), mais bicicletas na vila (65%);
 * - paralela à rua (um giro de até 15 graus), no meio da calçada, virada para um lado ou o outro;
 * - a moto no descanso ou deitada, a bicicleta deitada (Frota.duasRodas); em cima da calçada (Leito.topoDaCalcada), toda
 *   na mesma altura e com a placa de cima (o entulho das explosões não fica na laje);
 * - a cor, a ferrugem (sempre: pouca, média ou muita), as rodas e o baú, como as da rua (Frota.sorteio, Pinturas).
 * Nunca perto de um poste de luz (nem do poste caído, deitado ao longo da rua: PostesDeLuz), em cima do mobiliário das
 * ruas (as reservas da Sinalizacao: as placas, os abrigos, os semáforos, os bicicletários) nem do piso dele (o do abrigo,
 * a sapata: a calçada inteira, mais alta que a laje), na praça (a margem da Sinalizacao), a menos de ESQUINA blocos da
 * beira da rua que cruza ou que chega no meio desta, no monte de um prédio que desabou, perto de uma explosão, na ponte,
 * perto de uma rodovia (20 blocos) nem encostada em outro veículo (o batido no poste, o ônibus no ponto). O bairro (a
 * planta da cidade) também serve ao batido no poste (NoPoste.conferir). Se o lugar sorteado não serve, 2 blocos para um
 * lado ou o outro; senão, fica sem. Num sorteio à parte (o sal 0xCA77_000B, pela semente da rua e pelo lado): os carros
 * da rua não mudam. ⚑ Os números são proposta do agente. Conta pura (NaCalcadaTest).
 */
public final class NaCalcada {
	/**
	 * Um lugar sorteado a cada ESPACO_METROPOLE (na vila, ESPACO_VILA) blocos de rua, em média, de cada lado. ⛑ 07/10/2026:
	 * com 90, ficavam mais motos e bicicletas nas calçadas que veículos nas ruas (443 e 406 na metrópole, 486 e 289 nas
	 * vilas), e o dono acha a quantidade de carros "ótima": as duas rodas da calçada ficam em cerca de um terço dos
	 * veículos da rua (proposta do agente).
	 */
	static final double ESPACO_METROPOLE = 300;
	static final double ESPACO_VILA = 420;
	/**
	 * Na esquina (e na boca da rua que chega no meio desta), o volume fica a pelo menos isto além da beira da outra rua
	 * (blocos; o mobiliário da esquina está nas reservas). ⛑ 07/10/2026, a revisão: com a margem da Sinalizacao (a outra
	 * rua e 12, pelo menos 14), as ruas da planta (cada uma vai de uma esquina à outra) ficavam com 27% da calçada na
	 * metrópole e 11% nas vilas, as motos sempre no meio da quadra ([[nada-com-cara-de-padrao]]) e o NaCalcadaTest, que
	 * dividia só pela calçada entre as margens, dava uma a cada ~105 a 145 blocos onde eram ~390 e ~1.360.
	 */
	static final double ESQUINA = 3;
	/** A chance de ser moto (e não bicicleta). */
	static final double MOTO_NA_METROPOLE = 0.65;
	static final double MOTO_NA_VILA = 0.35;
	/** O giro máximo em relação à rua (graus). */
	static final double GIRO = 15;
	/** Longe das rodovias (blocos), como os pontos de ônibus. */
	static final double LONGE_DA_RODOVIA = 20;
	/** A folga do volume até o meio-fio e até a beira de fora da calçada (blocos). */
	private static final double FOLGA = 0.05;
	/** Longe do poste de luz (blocos, ao longo da rua). */
	private static final double LONGE_DO_POSTE = 1.5;
	private static final Map<Long, Bairro> BAIRROS = new ConcurrentHashMap<>();

	private NaCalcada() {
	}

	/**
	 * O que a calçada precisa saber da cidade: o centro e a praça, as ruas que chegam em cada esquina, as ruas perto de cada
	 * rua (a chave é a semente dela), os montes dos prédios que desabaram, as explosões, as rodovias que passam perto e o
	 * pedaço de pé delas (a que termina na metrópole), e as colunas do piso do mobiliário (a PLATAFORMA e a SAPATA da
	 * Sinalizacao: a laje vira a calçada inteira ou o concreto, mais altos; as reservas não contam o piso, e o do abrigo
	 * SUMIDO fica sozinho na calçada).
	 */
	public record Bairro(Povoado centro, int praca, boolean metropole, Map<Long, List<Trecho>> incidentes, Map<Long, List<Trecho>> perto,
			List<Arquiteto.Desabamento> montes, List<Explosao> explosoes, List<Trecho> rodovias, Function<Trecho, double[]> dePe, Set<Long> pisos,
			QuedaNaMetropole.Plano queda) {
		/** Quanto deixar livre na ponta 'no' da rua 't': na praça, a diagonal dela e 4 (a margem da Sinalizacao); nas esquinas, a beira da outra rua e ESQUINA. */
		double margem(Povoado no, Trecho t) {
			if (no.equals(this.centro)) {
				return this.praca * Math.sqrt(2) + 4;
			}
			double borda = 0;
			for (Trecho outra : this.incidentes.getOrDefault(chave(no.x(), no.z()), List.of())) {
				if (outra.semente() != t.semente()) {
					borda = Math.max(borda, outra.via().borda);
				}
			}
			return borda + ESQUINA;
		}

		/** A coluna (x, z) é piso de uma peça do mobiliário? */
		boolean noPiso(int x, int z) {
			return this.pisos.contains(chave(x, z));
		}

		/**
		 * A rua e as ruas perto dela, na ordem da planta (a coluna perto da rua só pode ser de uma delas: Leito.em). Não só as
		 * que chegam nas esquinas: na metrópole, uma rua pode acabar no meio de outra (o T fora das esquinas dela).
		 */
		List<Trecho> vizinhas(Trecho t) {
			return this.perto.getOrDefault(t.semente(), List.of(t));
		}

		/** O meio do veículo fica longe (a borda dela e mais ESQUINA) de toda rua perto que não é a dele? (a boca da rua que chega no meio dela) */
		boolean longeDasOutras(Trecho t, double x, double z) {
			for (Trecho o : this.vizinhas(t)) {
				if (o.semente() == t.semente()) {
					continue;
				}
				Povoados.Posicao p = Povoados.posicao(o, x, z);
				if (p != null && Math.abs(p.lado()) < o.via().borda + ESQUINA) {
					return false;
				}
			}
			return true;
		}

		/** Alguma rodovia (o pedaço de pé dela) passa a menos de 'd' blocos de (x, z)? (a mesma conta da Sinalizacao) */
		boolean pertoDeRodovia(double x, double z, double d) {
			for (Trecho r : this.rodovias) {
				int[] faixa = Povoados.indicesPerto(r, x, z, x, z, d + Povoados.PASSO);
				if (faixa == null) {
					continue;
				}
				Povoados.Posicao p = Povoados.posicao(r, x, z, faixa[0], faixa[1]);
				double[] pe = this.dePe.apply(r);
				if (p != null && Math.abs(p.lado()) < d && (pe == null || p.estacao() >= pe[0] - d && p.estacao() <= pe[1] + d)) {
					return true;
				}
			}
			return false;
		}

		/**
		 * A coluna fica numa zona da queda na metrópole que engole o veículo (o núcleo, um monte, o voo baixo, a asa baixa: M4A2h-d, o plano
		 * do M4A2h, 3.8, "o NaCalcada lê o núcleo, como já lê as explosões")? Sem a queda, nunca.
		 */
		boolean naQueda(int x, int z) {
			return this.queda != null && QuedasNaMetropole.engolida(this.queda, x, z);
		}

		/** O monte de algum prédio desabado chega na coluna (x, z)? */
		boolean noMonte(int x, int z) {
			for (Arquiteto.Desabamento d : this.montes) {
				if (d.encosta(x, z, x, z) && d.monte(x + 0.5, z + 0.5) > 0) {
					return true;
				}
			}
			return false;
		}

		/** Alguma explosão passou perto de (x, y, z)? (1,3 raio na horizontal e menos de 1 raio na altura: a regra da Sinalizacao) */
		boolean explosaoPerto(int x, double y, int z) {
			for (Explosao e : this.explosoes) {
				if (e.distancia(x, z) < 1.3 * e.raio() && Math.abs(e.y() - y) < e.raio()) {
					return true;
				}
			}
			return false;
		}
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O bairro da vila: 'rodovias' são as que passam perto dela (as da planta); 'sinais', o mobiliário dela (o piso). */
	public static Bairro daVila(PlantaDaVila planta, List<Trecho> rodovias, Sinalizacao sinais) {
		return de(planta.vila(), PlantaDaVila.PRACA, false, planta.ruas(), planta.predios(), planta.explosoes(), rodovias, t -> null, sinais, null);
	}

	/** O bairro da metrópole: das rodovias que terminam nela, só conta o pedaço de pé; 'sinais', o mobiliário dela (o piso). */
	public static Bairro daMetropole(PlantaDaMetropole planta, List<Trecho> rodovias, Sinalizacao sinais) {
		return de(planta.metropole(), PlantaDaMetropole.PRACA, true, planta.ruas(), planta.predios(), planta.explosoes(), rodovias,
				planta::rodoviaConstruida, sinais, planta.queda());
	}

	/** As colunas em que o mobiliário troca a laje da calçada pelo piso (a PLATAFORMA e a SAPATA). */
	static Set<Long> pisos(Sinalizacao sinais) {
		Set<Long> pisos = new HashSet<>();
		if (sinais == null) {
			return pisos;
		}
		for (Sinalizacao.Objeto o : sinais.objetos()) {
			for (Sinalizacao.Bloco bl : o.blocos()) {
				if (bl.coisa() == Sinalizacao.Coisa.PLATAFORMA || bl.coisa() == Sinalizacao.Coisa.SAPATA) {
					pisos.add(chave(bl.x(), bl.z()));
				}
			}
		}
		return pisos;
	}

	private static Bairro de(Povoado centro, int praca, boolean metropole, List<Trecho> ruas, List<Predio> predios, List<Explosao> explosoes,
			List<Trecho> rodovias, Function<Trecho, double[]> dePe, Sinalizacao sinais, QuedaNaMetropole.Plano queda) {
		Map<Long, List<Trecho>> incidentes = new LinkedHashMap<>();
		for (Trecho t : ruas) {
			for (Povoado no : new Povoado[] {t.a(), t.b()}) {
				incidentes.computeIfAbsent(chave(no.x(), no.z()), k -> new ArrayList<>()).add(t);
			}
		}
		// as ruas perto de cada rua: as caixas (as ruas são retas) alargadas da avenida com o talude se tocam
		double alcance = Via.AVENIDA.borda + Estrada.TALUDE;
		Map<Long, List<Trecho>> perto = new LinkedHashMap<>();
		for (Trecho t : ruas) {
			List<Trecho> lista = new ArrayList<>();
			for (Trecho o : ruas) {
				if (Math.min(o.a().x(), o.b().x()) - alcance <= Math.max(t.a().x(), t.b().x()) + alcance
						&& Math.max(o.a().x(), o.b().x()) + alcance >= Math.min(t.a().x(), t.b().x()) - alcance
						&& Math.min(o.a().z(), o.b().z()) - alcance <= Math.max(t.a().z(), t.b().z()) + alcance
						&& Math.max(o.a().z(), o.b().z()) + alcance >= Math.min(t.a().z(), t.b().z()) - alcance) {
					lista.add(o);
				}
			}
			perto.put(t.semente(), lista);
		}
		List<Arquiteto.Desabamento> montes = new ArrayList<>();
		for (Predio p : predios) {
			Arquiteto.Desabamento d = Arquiteto.desabamento(p);
			if (d != null) {
				montes.add(d);
			}
		}
		return new Bairro(centro, praca, metropole, incidentes, perto, montes, List.copyOf(explosoes), List.copyOf(rodovias), dePe, pisos(sinais),
				queda);
	}

	/** Esquece os bairros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		BAIRROS.clear();
		DA_PARTE_3.clear();
	}

	/**
	 * O bairro da rua (a vila ou a metrópole cuja planta tem a rua), feito uma vez por cidade e guardado; null na rodovia
	 * ou na rua que não é de nenhuma cidade. As rodovias perto são as da planta e da Rodovias.sinalizacao (o
	 * Rodovias.rodoviasDaCidade: na metrópole com aeroporto, também o acesso, M4A1d); o mobiliário, o da sinalizacao.
	 */
	static Bairro bairro(Rodovias rodovias, Trecho t) {
		Frota.Cidade cidade = Frota.cidade(rodovias, t);
		if (cidade == null) {
			return null;
		}
		Bairro guardado = BAIRROS.get(cidade.semente());
		if (guardado != null) {
			return guardado;
		}
		if (BAIRROS.size() > 256) {
			BAIRROS.clear();
		}
		int x = t.a().x();
		int z = t.a().z();
		for (Planta p : rodovias.plantasPerto(x, z, x, z)) {
			if (p instanceof PlantaDaMetropole m && Frota.temARua(m.ruas(), t)) {
				Sinalizacao sinais = rodovias.sinalizacao(m.metropole());
				return BAIRROS.computeIfAbsent(m.metropole().semente(), k -> daMetropole(m, rodovias.rodoviasDaCidade(m.metropole()), sinais));
			}
			if (p instanceof PlantaDaVila v && Frota.temARua(v.ruas(), t)) {
				Sinalizacao sinais = rodovias.sinalizacao(v.vila());
				return BAIRROS.computeIfAbsent(v.vila().semente(), k -> daVila(v, rodovias.rodoviasDaCidade(v.vila()), sinais));
			}
		}
		return null;
	}

	/** O veículo é uma moto ou uma bicicleta na calçada da rua 't'? */
	public static boolean naCalcada(Carro c, Trecho t) {
		return c.tipo().categoria.duasRodas() && t.rua() && Math.abs(Povoados.posicao(t, c.x(), c.z()).lado()) >= t.via().meiaPista;
	}

	/**
	 * Põe na lista ('carros', os da rua) as motos e as bicicletas das duas calçadas da rua 't' do bairro 'b' (nada, se
	 * 'b' é null: a rodovia, a rua sem cidade).
	 */
	static void estacionar(Trecho t, Greide greide, Desgaste desgaste, Frota.Cidade cidade, Bairro b, List<double[]> reservas, List<Carro> carros) {
		if (b == null || !t.rua()) {
			return;
		}
		double de = b.margem(t.a(), t);
		double ate = t.comprimento() - b.margem(t.b(), t);
		if (ate <= de) {
			return;
		}
		List<PostesDeLuz.Poste> postes = PostesDeLuz.doTrecho(t, desgaste);
		List<Trecho> vizinhas = b.vizinhas(t);
		Mistura.Lugar lugar = NoPoste.lugar(t, cidade);
		double espaco = b.metropole() ? ESPACO_METROPOLE : ESPACO_VILA;
		for (int lado = -1; lado <= 1; lado += 2) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ 0xCA77_000BL ^ (lado > 0 ? 0x5EED_0001L : 0x5EED_0002L)));
			// os lugares saem ao longo da rua inteira (quantos, pelo comprimento dela) e vão para a calçada entre as margens
			double u = r.nextDouble() * espaco;
			while (u < t.comprimento()) {
				double s = de + u / t.comprimento() * (ate - de);
				// todos os sorteios antes de conferir o lugar: a sequência não muda se este não couber
				TipoDeCarro tipo = r.nextDouble() < (b.metropole() ? MOTO_NA_METROPOLE : MOTO_NA_VILA) ? TipoDeCarro.MOTO : TipoDeCarro.BICICLETA;
				int sentido = r.nextBoolean() ? 1 : -1;
				double giro = (r.nextDouble() * 2 - 1) * GIRO;
				double meio = r.nextDouble();
				float[] pose = Frota.duasRodas(tipo, r.nextDouble(), r.nextDouble(), r.nextDouble());
				Frota.Sorteio sorteio = Frota.sorteio(r, 0, false).doTipo(tipo, lugar, cidade, t.semente());
				Onde l = new Onde(t, lado, sentido, giro, meio, de, ate);
				for (double passo : new double[] {0, 2, -2}) {
					Carro c = naCalcada(greide, desgaste, b, vizinhas, postes, reservas, carros, sorteio, tipo, pose, l, s + passo);
					if (c != null) {
						carros.add(c);
						break;
					}
				}
				u += espaco * (0.6 + 0.8 * r.nextDouble());
			}
		}
	}

	/** O lugar sorteado: a rua, o lado (+1 ou -1, o da normal), o sentido, o giro, onde na largura da calçada (0 a 1) e as margens. */
	private record Onde(Trecho t, int lado, int sentido, double giro, double meio, double de, double ate) {
	}

	/** A moto (ou a bicicleta) na estação s, ou null se ali não serve. */
	private static Carro naCalcada(Greide greide, Desgaste desgaste, Bairro b, List<Trecho> vizinhas, List<PostesDeLuz.Poste> postes,
			List<double[]> reservas, List<Carro> carros, Frota.Sorteio sorteio, TipoDeCarro tipo, float[] pose, Onde l, double s) {
		Trecho t = l.t();
		Via via = t.via();
		if (s < l.de() || s > l.ate()) {
			return null;
		}
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		// no meio da calçada, com até 0,2 bloco para um lado ou o outro
		double lado = l.lado() * ((via.meiaPista + via.borda) / 2 + (l.meio() - 0.5) * 0.4);
		double x = p[0] - dir[1] * lado;
		double z = p[1] + dir[0] * lado;
		float rumo = (float) (Math.toDegrees(Math.atan2(-dir[0] * l.sentido(), dir[1] * l.sentido())) + l.giro());
		Carro c = sorteio.em(tipo, x, z, 0, rumo, 0, pose[0], Postura.Apoio.values()[(int) pose[1]], 0, 0);
		c = Amassado.coerente(c, new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xA3A5_5AD0L)));
		// o volume inteiro na calçada deste lado, dentro das margens; e a faixa da calçada que ele ocupa ao longo da rua
		double[] faixa = faixaNaCalcada(c, t, l.lado(), l.de(), l.ate());
		if (faixa == null) {
			return null;
		}
		for (PostesDeLuz.Poste poste : postes) {
			if (poste.lado() != l.lado()) {
				continue;
			}
			double fim = poste.estado() == PostesDeLuz.Estado.CAIDO ? poste.estacao() + PostesDeLuz.CAIDO + 0.5 : poste.estacao();
			if (faixa[0] < fim + LONGE_DO_POSTE && faixa[1] > poste.estacao() - LONGE_DO_POSTE) {
				return null;
			}
		}
		if (Frota.encosta(c, t, reservas) || b.pertoDeRodovia(c.x(), c.z(), LONGE_DA_RODOVIA) || !b.longeDasOutras(t, c.x(), c.z())) {
			return null;
		}
		// cada coluna: calçada da própria rua, com a placa de cima, sem o monte nem o piso do mobiliário, todas na mesma altura
		Set<Long> vistas = new HashSet<>();
		List<int[]> colunas = new ArrayList<>();
		colunas.add(new int[] {c.mestreX(), c.mestreZ()});
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			colunas.add(new int[] {cel.x(), cel.z()});
		}
		double topo = Double.NaN;
		for (int[] col : colunas) {
			if (!vistas.add(chave(col[0], col[1]))) {
				continue;
			}
			Leito leito = Leito.em(vizinhas, col[0], col[1]);
			if (leito == null || leito.rua().semente() != t.semente() || leito.faixa() != Leito.Faixa.CALCADA
					|| desgaste.ruido(col[0], col[1], 2.0, 14) < Leito.SEM_LAJE || b.noMonte(col[0], col[1]) || b.noPiso(col[0], col[1])
					|| b.naQueda(col[0], col[1])) {
				return null;
			}
			double aqui = Leito.topoDaCalcada(desgaste, col[0], col[1], greide.altura(t, Math.max(0, Math.min(t.comprimento(), leito.estacao()))));
			if (!Double.isNaN(topo) && Math.abs(aqui - topo) > 1e-9) {
				return null;
			}
			topo = aqui;
		}
		if (b.explosaoPerto(c.mestreX(), topo, c.mestreZ()) || NaFrente.encostaEmAlgum(c, carros)) {
			return null;
		}
		// em cima da calçada; o bloco do meio (que o Estacionar põe sempre) fica acima dela: o pé do descanso, um pixel
		// abaixo do pneu na caixa da colisão, não come a laje
		c = c.comChao(topo);
		if (c.mestreY() < Math.ceil(topo - 1e-9)) {
			c = c.comChao(topo + 0.07);
			if (c.mestreY() < Math.ceil(topo - 1e-9)) {
				return null;
			}
		}
		// na ponte, a calçada é a mureta (na metrópole, o chão é aplainado: sem ponte)
		if (!b.metropole() && greide.altura(t, s) - greide.chaoEm(c.mestreX(), c.mestreZ()) - 1 > Estrada.VAO_DA_PONTE) {
			return null;
		}
		return c;
	}

	/**
	 * A faixa {estação de, até} que o volume ocupa, se ele fica todo na calçada do lado 'lado' (do meio-fio à beira de
	 * fora, com a FOLGA) e entre as margens; null se não.
	 */
	private static double[] faixaNaCalcada(Carro c, Trecho t, int lado, double de, double ate) {
		Postura.Matriz m = Postura.matriz(c);
		double s0 = Double.MAX_VALUE;
		double s1 = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				Povoados.Posicao p = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
				double a = p.lado() * lado;
				if (a < t.via().meiaPista + FOLGA || a > t.via().borda - FOLGA || p.estacao() < de || p.estacao() > ate) {
					return null;
				}
				s0 = Math.min(s0, p.estacao());
				s1 = Math.max(s1, p.estacao());
			}
		}
		return new double[] {s0, s1};
	}

	// ===================================================================== a decoração parte 3 (18/10/2026, a frente 1C; o plano-onda1 §4.3)

	/** O sal dos patinetes (o plano-onda1 §2.4). */
	public static final long SAL_DO_PATINETE = 0xCA77_0051L;
	/**
	 * Os PATINETES da calçada da metrópole: as tentativas por bloco de rua, de cada lado (o calçamento recusa uns dois terços dos lugares, como os
	 * das motos e das bicicletas). Proposta do agente: ~10 por metrópole, "ocasional" (a linha patinete da lista, RU 14).
	 */
	static final double PATINETES_POR_BLOCO = 1 / 2500.0;
	/**
	 * As MOTOS DA POLÍCIA da calçada da metrópole: 1 em ~150 motos da calçada (a linha moto_da_policia da lista, EM 1). A moto da calçada é uma
	 * tentativa a cada ESPACO_METROPOLE de cada lado, um terço servem e 65% são motos: ~0,0007 por bloco de cada lado; 1/150 disso, com as três
	 * tentativas por lugar que serve: uma tentativa a cada ~38.000 blocos de cada lado (medido: 1 em ~150). Nunca na vila.
	 */
	static final double MOTOS_DA_POLICIA_POR_BLOCO = 1 / 38000.0;
	private static final Map<Long, List<Carro>> DA_PARTE_3 = new ConcurrentHashMap<>();

	/**
	 * OS VEÍCULOS DA PARTE 3 NA CALÇADA DA RUA 't' (os patinetes e as motos da polícia, só na metrópole), sorteados uma vez e guardados. Num
	 * sorteio à parte (o SAL_DO_PATINETE e o MotosDaPolicia.SAL): a Frota da rua não muda; cada um confere os de antes (a Frota, as motos e as
	 * bicicletas da calçada) e os novos já postos, e passa pelas mesmas travas da calçada (o poste, o mobiliário, a esquina, a laje, o monte).
	 */
	public static List<Carro> daParte3(Rodovias rodovias, Trecho t) {
		if (!t.rua()) {
			return List.of();
		}
		if (DA_PARTE_3.size() > 8192) {
			DA_PARTE_3.clear();
		}
		List<Carro> guardados = DA_PARTE_3.get(t.semente());
		if (guardados != null) {
			return guardados;
		}
		List<Carro> novos = sortearDaParte3(rodovias, t);
		List<Carro> antes = DA_PARTE_3.putIfAbsent(t.semente(), novos);
		return antes != null ? antes : novos;
	}

	private static List<Carro> sortearDaParte3(Rodovias rodovias, Trecho t) {
		Bairro b = bairro(rodovias, t);
		if (b == null || !b.metropole()) {
			return List.of();
		}
		Frota.Cidade cidade = Frota.cidade(rodovias, t);
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, t));
		List<Carro> novos = new ArrayList<>();
		// os patinetes
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ SAL_DO_PATINETE));
		int n = poisson(r, 2 * t.comprimento() * PATINETES_POR_BLOCO);
		for (int i = 0; i < n; i++) {
			double s = r.nextDouble() * t.comprimento();
			int lado = r.nextBoolean() ? 1 : -1;
			int sentido = r.nextBoolean() ? 1 : -1;
			double giro = (r.nextDouble() * 2 - 1) * GIRO;
			double meio = r.nextDouble();
			Frota.Sorteio so = Frota.sorteio(r, 0, false);
			SplittableRandom q = new SplittableRandom(Povoados.mistura(so.semente() ^ SAL_DO_PATINETE));
			Carro c = naCalcadaDaParte3(rodovias, t, b, s, lado, sentido, giro, meio, patinete(so, cidade, q), outros);
			if (c != null) {
				novos.add(c);
				outros.add(c);
			}
		}
		// as motos da polícia (1 em ~150 motos da calçada)
		SplittableRandom rm = new SplittableRandom(Povoados.mistura(t.semente() ^ MotosDaPolicia.SAL));
		int m = poisson(rm, 2 * t.comprimento() * MOTOS_DA_POLICIA_POR_BLOCO);
		for (int i = 0; i < m; i++) {
			double s = rm.nextDouble() * t.comprimento();
			int lado = rm.nextBoolean() ? 1 : -1;
			int sentido = rm.nextBoolean() ? 1 : -1;
			double giro = (rm.nextDouble() * 2 - 1) * GIRO;
			double meio = rm.nextDouble();
			Carro molde = MotosDaPolicia.moto(rm, cidade, true);
			Carro c = naCalcadaDaParte3(rodovias, t, b, s, lado, sentido, giro, meio, molde, outros);
			if (c != null) {
				novos.add(c);
				outros.add(c);
			}
		}
		return List.copyOf(novos);
	}

	/** Os veículos da parte 3 da calçada cujo meio fica no retângulo (alargado do alcance da rua), das ruas que encostam nele. */
	public static List<Carro> parte3Perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> perto = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Trecho t : rodovias.trechosPerto(x0, z0, x1, z1)) {
			if (!t.rua()) {
				continue;
			}
			for (Carro c : daParte3(rodovias, t)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					perto.add(c);
				}
			}
		}
		return perto;
	}

	/**
	 * O veículo da parte 3 ('molde': o tipo, a pintura, os acessórios, as rodas e a pose na rolagem e no apoio; o lugar é daqui) na calçada do
	 * lado 'lado' da rua 't', na estação 's' ou a 2 e a 4 blocos dela, com as travas da calçada (as mesmas das motos e das bicicletas) e sem
	 * encostar em nenhum de 'outros'; null se nenhum lugar serve. A moto da frente da delegacia e a do bloqueio também usam esta.
	 */
	static Carro naCalcadaDaParte3(Rodovias rodovias, Trecho t, Bairro b, double s, int lado, int sentido, double giro, double meio, Carro molde,
			List<Carro> outros) {
		double de = b.margem(t.a(), t);
		double ate = t.comprimento() - b.margem(t.b(), t);
		if (ate <= de) {
			return null;
		}
		Sinalizacao sinal = rodovias.sinalizacaoDe(t);
		List<double[]> reservas = new ArrayList<>(sinal != null ? sinal.reservas(t) : List.of());
		reservas.addAll(rodovias.reservasDosBloqueios(t));
		reservas.addAll(com.devilsden.ruinas.estrada.Rua4R.reservas(rodovias, t));
		List<PostesDeLuz.Poste> postes = PostesDeLuz.doTrecho(t, rodovias.desgaste());
		List<Trecho> vizinhas = b.vizinhas(t);
		Frota.Sorteio so = new Frota.Sorteio(molde.cor(), molde.cor2(), molde.ferrugem(), molde.vidro(), molde.rodas(), molde.portaAberta(),
				molde.portaFaltando(), molde.extras(), false, 0, molde.semente());
		float[] pose = {molde.rolagem(), molde.apoio().ordinal()};
		Onde l = new Onde(t, lado, sentido, giro, meio, de, ate);
		for (double passo : new double[] {0, 2, -2, 4, -4}) {
			Carro c = naCalcada(rodovias.greide(), rodovias.desgaste(), b, vizinhas, postes, reservas, outros, so, molde.tipo(), pose, l, s + passo);
			if (c == null) {
				continue;
			}
			// o fino (o patinete: o deck de 4 px) pode cair entre as retas da Pegada: empurrado até a coluna do meio ter a célula dele (o
			// Estacionar põe o bloco do meio sempre nela), como as peças soltas; sem ela, o lugar não serve
			Carro m = JuntoDosCarros.comMeio(c);
			if (Pegada.temMeio(m) && !NaFrente.encostaEmAlgum(m, outros)) {
				return m;
			}
		}
		return null;
	}

	/**
	 * A BICICLETA NO POSTE DE LUZ (a frente 3C, 31/10/2026; Calcada3C): no lado do poste, com a roda da frente encostada nele (o meio a 1,25
	 * bloco do poste ao longo da rua, de frente para ele), pelas travas da calçada de sempre menos a do poste (a coluna do próprio poste fica de
	 * fora da pegada) e sem encostar em nenhum de 'outros'; a inclinação do molde (a frente que desce sem a roda) fica. Null se não serve.
	 */
	static Carro aoPoste(Rodovias rodovias, Trecho t, Bairro b, PostesDeLuz.Poste poste, Carro molde, List<Carro> outros) {
		double de = b.margem(t.a(), t);
		double ate = t.comprimento() - b.margem(t.b(), t);
		if (ate <= de) {
			return null;
		}
		Sinalizacao sinal = rodovias.sinalizacaoDe(t);
		List<double[]> reservas = new ArrayList<>(sinal != null ? sinal.reservas(t) : List.of());
		reservas.addAll(rodovias.reservasDosBloqueios(t));
		reservas.addAll(com.devilsden.ruinas.estrada.Rua4R.reservas(rodovias, t));
		List<Trecho> vizinhas = b.vizinhas(t);
		Frota.Sorteio so = new Frota.Sorteio(molde.cor(), molde.cor2(), molde.ferrugem(), molde.vidro(), molde.rodas(), molde.portaAberta(),
				molde.portaFaltando(), molde.extras(), false, 0, molde.semente());
		float[] pose = {molde.rolagem(), molde.apoio().ordinal()};
		for (double passo : new double[] {1.25, -1.25}) {
			Onde l = new Onde(t, poste.lado(), passo > 0 ? -1 : 1, 0, 0.35, de, ate);
			Carro c = naCalcada(rodovias.greide(), rodovias.desgaste(), b, vizinhas, List.of(), reservas, outros, so, molde.tipo(), pose, l,
					poste.estacao() + passo);
			if (c == null) {
				continue;
			}
			if (molde.inclinacao() != 0) {
				c = c.comAngulos(molde.inclinacao(), c.rolagem());
			}
			boolean noPoste = false;
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				noPoste |= cel.x() == poste.x() && cel.z() == poste.z();
			}
			if (!noPoste && Pegada.temMeio(c)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * O PATINETE (o molde: o lugar é da calçada): a pintura da frota da cidade ou a comum (Pinturas.patinete), a BATERIA em 75% (sem ela, a caixa
	 * vazia debaixo do deck), as rodas sempre; a pose em que ele para sozinho (lab/veiculos/patinete.py, as poses medidas): DEITADO de lado em 65%
	 * (60% para a esquerda, -87,9 graus: a manopla e o descanso; +81,6 para a direita) e DE PÉ NO DESCANSO em 35% (-9,5 graus).
	 */
	static Carro patinete(Frota.Sorteio so, Frota.Cidade cidade, SplittableRandom q) {
		Pinturas.Pintura pp = Pinturas.patinete(cidade != null ? cidade.semente() : so.semente(), q);
		double u = q.nextDouble();
		double folga = (q.nextDouble() - 0.5) * 1.5;
		boolean esquerda = q.nextDouble() < 0.6;
		float rolagem = (float) (u < 0.35 ? -9.5 + folga : (esquerda ? -87.9 : 81.6) + folga);
		Postura.Apoio apoio = u < 0.35 ? Postura.Apoio.DESCANSO : Postura.Apoio.CHAO;
		int extras = q.nextDouble() < 0.75 ? TipoDeCarro.PATINETE.bit("bateria") : 0;
		return new Carro(TipoDeCarro.PATINETE, 0, 0, 0, 0, 0, rolagem, apoio, pp.cor(), -1, so.ferrugem(), so.vidro(), 0, -1, -1, 0, extras, 0,
				so.semente());
	}

	/** Um sorteio de Poisson com a média 'lambda'. */
	static int poisson(SplittableRandom r, double lambda) {
		double limite = Math.exp(-lambda);
		double p = r.nextDouble();
		int n = 0;
		while (p > limite && n < 64) {
			n++;
			p *= r.nextDouble();
		}
		return n;
	}
}
