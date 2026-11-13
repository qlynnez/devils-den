package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS PEÇAS DA 2ª PARTE DA FRENTE 4C (a decoração parte 3, a onda 4, 10/11/2026; a RegraDa4C2): quatro cortes das frentes de antes, cada um num
 * sorteio à parte (os de antes não mudam), por dois ganchos do Estacionar (o do veiculosDoChunk, depois do Veiculos4C2, e o das peças soltas do
 * construir). Proposta do agente, os números que a ficha não diz:
 * <ul>
 * <li>A PORTA DO XADREZ ARRANCADA NO CHÃO (o corte da 2C; a ficha EM 2: "arrancada no chão atrás (10%: a peça solta)"): o camburão com a porta de
 * trás arrancada (Pinturas.camburao: nem a fechada nem a pendurada, os 10%) deixa a folha da porta (PECA_PORTA_DO_XADREZ) deitada atrás dele, a 1
 * a 3 blocos da traseira, pelo caminho das peças soltas (JuntoDosCarros: o mundo escolhe o primeiro lugar que serve; o molde é a porta do
 * carro-forte, CarrosFortes). Os camburões são os da lista do chunk (a frente da delegacia, os bloqueios, o presídio, o pátio da delegacia).</li>
 * <li>A PILHA DE PATINETES (o corte da 1C; a RU 14: "a PILHA (2 a 4 jogados um por cima do outro)"): a PECA_PILHA_DE_PATINETES (2 a 4 de aluguel
 * da frota da cidade, sem as baterias) na calçada das ruas da metrópole, onde saem os patinetes (as travas do NaCalcada.naCalcadaDaParte3: a
 * calçada da própria rua, a laje, o mobiliário, a esquina, o poste, o monte), rara: PILHAS_POR_BLOCO de cada lado, sem encostar nos veículos da
 * calçada de antes (a Frota, a parte 3, a 3C, a 4C, as motos da polícia, o mototáxi, a moto de resgate, o carro do hidrante).</li>
 * <li>O PATINETE NO PATAMAR DO METRÔ (o corte da 1C; a RU 14: "mais 1 a 4 em 30% dos acessos do metrô"): o PATINETE de hoje (o molde do
 * NaCalcada.patinete: de pé no descanso ou deitado, a frota da cidade) no patamar de CIMA do acesso (o chão Chao.PATAMAR da base 10, na boca; o
 * de baixo, no pé da escada, saiu em 12/11/2026: no jogo, o lixo acumulado da 3I mora lá), pelo caminho das peças soltas: o mundo dá o chão e as células
 * livres, e o patinete não encosta em nada (a parede, o degrau, o portão, a cobertura caída, o outro patinete).</li>
 * <li>A VAN COM O ARMÁRIO ABERTO (o corte da 2C; a SA 37: "o armário de dentro está aberto"): a van do socorro interrompido do hospital (o
 * NoHospital: a porta de trás aberta) ganha o acessório van_armario_aberto em ARMARIO_ABERTO delas, pela semente da van: a troca no lugar, o resto
 * igual. A "van sem maca" ficou de fora: a maca é cubo fixo do modelo da ambulância (tirá-la mudaria todas as vans).</li>
 * </ul>
 */
public final class Pecas4C2 {
	public static final long SAL_DA_PORTA = 0xCA77_0054L;
	public static final long SAL_DA_PILHA = 0xCA77_0055L;
	public static final long SAL_DO_PATAMAR = 0xCA77_0056L;
	public static final long SAL_DO_ARMARIO = 0xCA77_0057L;
	/** As pilhas de patinetes: as tentativas por bloco de rua, de cada lado (o calçamento recusa parte delas, como as dos patinetes). */
	static final double PILHAS_POR_BLOCO = 1 / 12000.0;
	/** Os acessos do metrô com os patinetes nos patamares (a RU 14: "1 a 4 em 30% dos acessos"). */
	static final double PATINETES_NO_ACESSO = 0.30;
	/** A van do socorro com o armário de dentro aberto (pela semente dela). */
	static final double ARMARIO_ABERTO = 0.40;
	/** O patinete do acesso que vai primeiro ao patamar de cima (a boca do metrô; a RU 14: "o patamar de cima"); os outros, ao de baixo. */
	static final double PRIMEIRO_EM_CIMA = 0.6;
	/** O sal da cor da frota de patinetes da cidade (o mesmo do Pinturas.patinete: os patinetes de uma cidade combinam). */
	private static final long SAL_DA_FROTA = 0xD3C1_0051L;

	private static final Map<Long, List<Carro>> PILHAS = new ConcurrentHashMap<>();

	private Pecas4C2() {
	}

	/** Esquece as pilhas guardadas (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	public static void esquecer() {
		PILHAS.clear();
	}

	// ============================================================================================== os ganchos do Estacionar
	/** O gancho do veiculosDoChunk: a van do socorro com o armário aberto (a troca no lugar) e as pilhas de patinetes perto do chunk (novas). */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		armarios(rodovias, x0, z0, carros);
		carros.addAll(pilhasPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
	}

	/** O gancho das peças soltas do construir: as portas do xadrez dos camburões de 'carros' (os do chunk) e os patinetes dos patamares do metrô. */
	static List<JuntoDosCarros.Solta> pecasSoltas(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		List<JuntoDosCarros.Solta> l = new ArrayList<>(portasDoXadrez(carros));
		l.addAll(doMetroPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		return l;
	}

	// ============================================================================================== a porta do xadrez
	/** O camburão está com a porta de trás arrancada (nem a fechada nem a pendurada: os 10% do Pinturas.camburao)? */
	public static boolean semPorta(Carro c) {
		TipoDeCarro t = TipoDeCarro.PICAPE_DUPLA;
		return Camburoes.camburao(c) && (c.extras() & (t.bit("xadrez_porta") | t.bit("xadrez_porta_aberta"))) == 0;
	}

	/** As portas arrancadas dos camburões de 'carros' (uma peça solta cada). */
	static List<JuntoDosCarros.Solta> portasDoXadrez(List<Carro> carros) {
		List<JuntoDosCarros.Solta> l = new ArrayList<>();
		for (Carro c : carros) {
			if (semPorta(c)) {
				l.add(portaDoXadrez(c));
			}
		}
		return l;
	}

	/** A distância (blocos) entre a traseira do camburão e a beira de perto da porta, de cada lugar: o sorteado e as reservas. */
	private static final double[][] RESERVAS_DA_PORTA = {{1.4, -0.5}, {2.2, 0.6}, {2.9, -0.2}, {1.1, 0.9}, {2.6, -1.0}};

	/**
	 * A porta arrancada do camburão 'c': deitada atrás dele (o lado de fora para cima, atravessada como estava no xadrez, com um giro de até 30
	 * graus), a beira de perto a 1 a 3 blocos da traseira; o lugar sorteado primeiro e as reservas (o mundo põe o primeiro que serve). Na cor e na
	 * ferrugem do camburão.
	 */
	public static JuntoDosCarros.Solta portaDoXadrez(Carro c) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DA_PORTA));
		// a direção de trás do camburão no chão (o capotado e o de lado também: o giro é em volta do comprido)
		double[] f = Postura.matriz(c).noMundo(0, 0, 1);
		double[] o = Postura.matriz(c).noMundo(0, 0, 0);
		double tx = f[0] - o[0];
		double tz = f[2] - o[2];
		double n = Math.hypot(tx, tz);
		if (n < 0.3) {
			double[] frente = Trens.frente(c.rumo());
			tx = -frente[0];
			tz = -frente[1];
		} else {
			tx /= n;
			tz /= n;
		}
		double traseira = c.tipo().comprimento / 32.0;
		double meiaPorta = TipoDeCarro.PECA_PORTA_DO_XADREZ.comprimento / 32.0;
		List<double[]> distancias = new ArrayList<>();
		distancias.add(new double[] {1 + q.nextDouble() * 2, (q.nextDouble() - 0.5) * 1.6});
		for (double[] r : RESERVAS_DA_PORTA) {
			distancias.add(r);
		}
		int giro = q.nextInt(61) - 30;
		List<Carro> lugares = new ArrayList<>();
		for (double[] r : distancias) {
			double d = traseira + r[0] + meiaPorta;
			double x = c.x() + tx * d - tz * r[1];
			double z = c.z() + tz * d + tx * r[1];
			float rumo = (float) (c.rumo() + giro + lugares.size() * 11);
			Carro p = new Carro(TipoDeCarro.PECA_PORTA_DO_XADREZ, x, z, c.chao(), rumo, 0, 0, Postura.Apoio.CHAO, c.cor(), -1, Math.max(1, c.ferrugem()), 0,
					0, -1, -1, 0, 0, 0, c.semente() ^ 0x2C2_D00AL);
			lugares.add(JuntoDosCarros.comMeio(p));
		}
		return new JuntoDosCarros.Solta(List.copyOf(lugares));
	}

	// ============================================================================================== a pilha de patinetes
	/** As pilhas das ruas que encostam no retângulo (o meio no retângulo alargado do alcance da rua). */
	static List<Carro> pilhasPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			if (!t.rua()) {
				continue;
			}
			for (Carro c : daRua(rodovias, t)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					l.add(c);
				}
			}
		}
		return l;
	}

	/** As pilhas da calçada da rua 't' (só na metrópole), sorteadas uma vez e guardadas. */
	public static List<Carro> daRua(Rodovias rodovias, Trecho t) {
		if (!t.rua()) {
			return List.of();
		}
		if (PILHAS.size() > 8192) {
			PILHAS.clear();
		}
		List<Carro> g = PILHAS.get(t.semente());
		if (g != null) {
			return g;
		}
		List<Carro> novas = sortearPilhas(rodovias, t);
		List<Carro> antes = PILHAS.putIfAbsent(t.semente(), novas);
		return antes != null ? antes : novas;
	}

	private static List<Carro> sortearPilhas(Rodovias rodovias, Trecho t) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ SAL_DA_PILHA));
		int n = NaCalcada.poisson(r, 2 * t.comprimento() * PILHAS_POR_BLOCO);
		if (n == 0) {
			return List.of();
		}
		NaCalcada.Bairro b = NaCalcada.bairro(rodovias, t);
		if (b == null || !b.metropole()) {
			return List.of();
		}
		Frota.Cidade cidade = Frota.cidade(rodovias, t);
		List<Carro> outros = null;
		List<Carro> novas = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			double s = r.nextDouble() * t.comprimento();
			int lado = r.nextBoolean() ? 1 : -1;
			int sentido = r.nextBoolean() ? 1 : -1;
			double giro = (r.nextDouble() * 2 - 1) * NaCalcada.GIRO;
			double meio = r.nextDouble();
			Carro molde = pilha(cidade != null ? cidade.semente() : t.semente(), new SplittableRandom(r.nextLong()));
			if (outros == null) {
				outros = outrosDaCalcada(rodovias, t);
			}
			Carro c = NaCalcada.naCalcadaDaParte3(rodovias, t, b, s, lado, sentido, giro, meio, molde, outros);
			if (c != null) {
				novas.add(c);
				outros.add(c);
			}
		}
		return List.copyOf(novas);
	}

	/**
	 * Os veículos de antes perto da calçada da rua 't' que a pilha não encosta: a Frota (com as motos e as bicicletas da calçada e o batido no
	 * poste), a parte 3 (os patinetes, as motos da polícia), a 3C (a carroça, a bicicleta no poste), a 4C (a bicicleta infantil), as motos da
	 * polícia da frente da delegacia, o mototáxi do ponto, e os da 2ª parte na calçada (a moto de resgate, o carro do hidrante).
	 */
	static List<Carro> outrosDaCalcada(Rodovias rodovias, Trecho t) {
		List<Carro> l = new ArrayList<>(Frota.daEstrada(rodovias, t));
		l.addAll(NaCalcada.daParte3(rodovias, t));
		for (Calcada3C.Item it : Calcada3C.daRua(rodovias, t)) {
			l.add(it.carro());
		}
		for (Calcada4C.Item it : Calcada4C.daRua(rodovias, t)) {
			l.add(it.carro());
		}
		int m = 16;
		int x0 = Math.min(t.a().x(), t.b().x()) - m;
		int z0 = Math.min(t.a().z(), t.b().z()) - m;
		int x1 = Math.max(t.a().x(), t.b().x()) + m;
		int z1 = Math.max(t.a().z(), t.b().z()) + m;
		l.addAll(MotosDaPolicia.perto(rodovias, x0, z0, x1, z1));
		l.addAll(Taxis.dosPontosPerto(rodovias, x0, z0, x1, z1));
		for (Veiculos4C2.Item it : Veiculos4C2.quarteisPerto(rodovias, x0, z0, x1, z1)) {
			l.add(it.carro());
		}
		for (Veiculos4C2.Item it : Veiculos4C2.hidrantesPerto(rodovias, x0, z0, x1, z1)) {
			l.add(it.carro());
		}
		return l;
	}

	/** A cor da frota de patinetes da cidade (a mesma conta do Pinturas.patinete). */
	static int frota(long cidade) {
		return Pinturas.pesado(Pinturas.FROTA_DE_PATINETES, (Povoados.mistura(cidade ^ SAL_DA_FROTA) >>> 11) * 0x1.0p-53);
	}

	/**
	 * A PILHA (o molde: o lugar é da calçada): 2 (40%), 3 (35%) ou 4 (25%) patinetes de aluguel na cor da frota da cidade, o 1º e o 3º num tom
	 * (a pintura), o 2º e o 4º noutro (a pintura 2); a ferrugem e o vidro do visor como os dos patinetes da calçada.
	 */
	static Carro pilha(long cidade, SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.PECA_PILHA_DE_PATINETES;
		double u = q.nextDouble();
		int quantos = u < 0.40 ? 2 : u < 0.75 ? 3 : 4;
		int extras = (quantos >= 3 ? t.bit("patinete_3") : 0) | (quantos >= 4 ? t.bit("patinete_4") : 0);
		int cor = frota(cidade);
		int c1 = Pinturas.tom(cor, q);
		int c2 = Pinturas.tom(cor, q);
		double uf = q.nextDouble();
		int ferrugem = uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
		double uv = q.nextDouble();
		int vidro = uv < 0.35 ? 0 : uv < 0.75 ? 1 : 2;
		return new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, c1, c2, ferrugem, vidro, 0, -1, -1, 0, extras, 0, q.nextLong());
	}

	/** Quantos patinetes a pilha tem (pelos acessórios). */
	public static int patinetes(Carro pilha) {
		TipoDeCarro t = TipoDeCarro.PECA_PILHA_DE_PATINETES;
		return 2 + ((pilha.extras() & t.bit("patinete_3")) != 0 ? 1 : 0) + ((pilha.extras() & t.bit("patinete_4")) != 0 ? 1 : 0);
	}

	// ============================================================================================== o patinete no patamar do metrô
	/** Os patinetes dos acessos do metrô cujo lote encosta no retângulo (as peças soltas, com os lugares). */
	static List<JuntoDosCarros.Solta> doMetroPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<JuntoDosCarros.Solta> l = new ArrayList<>();
		for (PlantaDaMetropole p : rodovias.metropolesPerto(x0, z0, x1, z1, 0)) {
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			for (PlantaDoMetro.Acesso a : m.acessos()) {
				if (a.x1() + 2 < x0 || a.x0() - 2 > x1 || a.z1() + 2 < z0 || a.z0() - 2 > z1) {
					continue;
				}
				for (Patamar pt : noAcesso(m, new Frota.Cidade(p.metropole().semente(), true), a)) {
					l.add(pt.peca());
				}
			}
		}
		return l;
	}

	/** Um patinete do acesso: a peça solta (os lugares, na ordem) e se os primeiros lugares são os do patamar de cima (a boca do metrô). */
	public record Patamar(JuntoDosCarros.Solta peca, boolean emCima) {
	}

	/** O meio (a média) dos meios das células. */
	private static double[] meio(List<double[]> celulas) {
		double x = 0;
		double z = 0;
		for (double[] c : celulas) {
			x += c[0];
			z += c[1];
		}
		return new double[] {x / celulas.size(), z / celulas.size()};
	}

	/** O bloco do piso do patamar de baixo (o de topo 'piso', de meio em meio bloco: a laje no meio bloco; o de baixo no inteiro; a base 10). */
	static int blocoDoPiso(double piso) {
		int f = (int) Math.floor(piso + 1e-9);
		return piso - f >= 0.5 - 1e-9 ? f : f - 1;
	}

	/**
	 * Os patinetes do acesso 'a' (PATINETES_NO_ACESSO dos acessos; de 1 a 4), cada um uma peça solta com os lugares nos dois patamares da base
	 * 10 (o de cima: a fileira na boca, o chão no topo da escada; o de baixo: o pé da escada, o chão no piso; o de baixo não no entulhado): o
	 * patamar do começo (PRIMEIRO_EM_CIMA o de cima) primeiro, depois o outro; em cada um, o meio dele e depois a metade do caminho até uma célula;
	 * o rumo ao comprido da fileira no de cima (o de pé cabe nela) e qualquer no de baixo. O molde é o patinete da calçada (NaCalcada.patinete: a
	 * pose, a bateria, a cor da frota).
	 */
	public static List<Patamar> noAcesso(PlantaDoMetro m, Frota.Cidade cidade, PlantaDoMetro.Acesso a) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(a.semente() ^ SAL_DO_PATAMAR));
		if (q.nextDouble() >= PATINETES_NO_ACESSO) {
			return List.of();
		}
		int n = 1 + q.nextInt(4);
		int baixo = blocoDoPiso(a.piso());
		List<double[]> deBaixo = new ArrayList<>();
		List<double[]> deCima = new ArrayList<>();
		for (PlantaDoMetro.ChaoDoMetro c : m.chaoEm(a.x0(), a.z0(), a.x1(), a.z1())) {
			if (c.chao() != PlantaDoMetro.Chao.PATAMAR || c.linha() != a.linha() || c.estacao() != a.estacao()) {
				continue;
			}
			if (c.y() == baixo) {
				// ⛑ 12/11/2026 (as rodadas d3-4c2_b a _e): o PATAMAR DE BAIXO fica de fora. No jogo, nenhum patinete em 6 pontos do pé da
				// escada, onde a 3I põe o lixo acumulado (a decoração, que o Carros não vê; a peça solta não toma o bloco dela); a conta, sem a
				// decoração, punha. Só o de cima, na boca
				continue;
			} else {
				deCima.add(new double[] {c.x() + 0.5, c.z() + 0.5});
			}
		}
		if (deBaixo.isEmpty() && deCima.isEmpty()) {
			return List.of();
		}
		// a fileira do patamar de cima corre ao longo das colunas da escada (o j): o rumo do de pé nela
		PlantaDoMetro.Linha li = m.linhas().get(a.linha());
		int lj = a.lado() * (a.ladoDe() + 2);
		int dxj = li.x(a.s0(), lj + a.lado()) - li.x(a.s0(), lj);
		int dzj = li.z(a.s0(), lj + a.lado()) - li.z(a.s0(), lj);
		float aoLongo = Trens.rumo(dxj, dzj);
		double chaoDeCima = a.topoDaEscada() + 1;
		List<Patamar> l = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			Frota.Sorteio so = Frota.sorteio(q, 0, false);
			Carro molde = NaCalcada.patinete(so, cidade, new SplittableRandom(Povoados.mistura(so.semente() ^ SAL_DO_PATAMAR)));
			boolean emCima = !deCima.isEmpty() && (deBaixo.isEmpty() || q.nextDouble() < PRIMEIRO_EM_CIMA);
			List<Carro> lugares = new ArrayList<>();
			for (int volta = 0; volta < 2; volta++) {
				boolean cima = (volta == 0) == emCima;
				List<double[]> celulas = cima ? deCima : deBaixo;
				if (celulas.isEmpty()) {
					continue;
				}
				// o meio do patamar primeiro (o de baixo: o meio do quadrado de 3 x 3, onde o deitado cabe em qualquer rumo; o de cima: o meio da
				// fileira, ao comprido dela), depois a metade do caminho do meio até uma célula (o patinete na beira encostaria na parede)
				double[] meio = meio(celulas);
				for (int k = 0; k < 5; k++) {
					double x = meio[0];
					double z = meio[1];
					if (k < 2) {
						double e = (q.nextDouble() - 0.5) * 0.3;
						x += cima ? e * dxj : (q.nextDouble() - 0.5) * 0.2;
						z += cima ? e * dzj : (q.nextDouble() - 0.5) * 0.2;
					} else {
						double[] c = celulas.get(q.nextInt(celulas.size()));
						x = (x + c[0]) / 2;
						z = (z + c[1]) / 2;
					}
					float rumo = cima ? aoLongo + (q.nextBoolean() ? 180 : 0) + (float) ((q.nextDouble() - 0.5) * 6) : (float) (q.nextDouble() * 360);
					Carro p = new Carro(TipoDeCarro.PATINETE, x, z, cima ? chaoDeCima : a.piso(), rumo, 0, molde.rolagem(), molde.apoio(), molde.cor(), -1,
							molde.ferrugem(), molde.vidro(), 0, -1, -1, 0, molde.extras(), 0, molde.semente());
					// a SOMBRA no lugar escolhido, não o meio do patinete: o de pé no descanso pende para um lado (a sombra dele não fica no meio dele,
					// e na fileira de 1 bloco do patamar de cima passaria da beira)
					JuntoDosCarros.Retangulo sombra = JuntoDosCarros.Retangulo.de(p);
					double ca = (sombra.a0() + sombra.a1()) / 2;
					double cb = (sombra.b0() + sombra.b1()) / 2;
					p = p.comLugar(x - sombra.fx() * ca - sombra.dx() * cb, z - sombra.fz() * ca - sombra.dz() * cb, p.chao());
					lugares.add(JuntoDosCarros.comMeio(p));
				}
			}
			l.add(new Patamar(new JuntoDosCarros.Solta(List.copyOf(lugares)), emCima));
		}
		return l;
	}

	// ============================================================================================== a van com o armário aberto
	/** A van do socorro (pela semente dela) fica com o armário de dentro aberto? (ARMARIO_ABERTO delas) */
	static boolean armarioAberto(Carro van) {
		return new SplittableRandom(Povoados.mistura(van.semente() ^ SAL_DO_ARMARIO)).nextDouble() < ARMARIO_ABERTO;
	}

	/** As sementes das vans do socorro interrompido dos hospitais cuja frente chega no chunk (o NoHospital: a van de porta de trás aberta). */
	static Set<Long> vansDoSocorro(Rodovias rodovias, int x0, int z0) {
		Set<Long> l = new HashSet<>();
		int a = 12 + TipoDeCarro.ALCANCE_DA_RUA;
		for (Planta planta : rodovias.plantasPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.HOSPITAL || !NaFrente.temCarros(p.tipo()) || !p.encosta(x0, z0, x0 + 15, z0 + 15, a)) {
					continue;
				}
				Carro van = vanDoSocorro(rodovias, planta, p);
				if (van != null) {
					l.add(van.semente());
				}
			}
		}
		return l;
	}

	/** A van do socorro interrompido do hospital 'p' (a ambulância de hoje com a porta de trás aberta e a mancha do socorro), ou null. */
	public static Carro vanDoSocorro(Rodovias rodovias, Planta planta, Predio p) {
		NoHospital.Frente f = NoHospital.doPredio(rodovias, planta, p, NaFrente.doPredio(rodovias, p));
		if (f.socorro() == null || f.veiculos().isEmpty()) {
			return null;
		}
		Carro van = f.veiculos().get(0);
		return van.tipo() == TipoDeCarro.AMBULANCIA && van.portaAberta() == 2 ? van : null;
	}

	/** A van com o armário aberto (o acessório novo; o resto igual), ou null se ela fica como está. */
	public static Carro comArmario(Carro van) {
		if (van.tipo() != TipoDeCarro.AMBULANCIA || !armarioAberto(van)) {
			return null;
		}
		return van.comPintura(van.cor(), van.cor2(), van.extras() | TipoDeCarro.AMBULANCIA.bit("van_armario_aberto"));
	}

	/** A troca no lugar das vans do socorro do chunk (a lista dele). */
	static void armarios(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		Set<Long> socorro = null;
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() != TipoDeCarro.AMBULANCIA || c.portaAberta() != 2) {
				continue;
			}
			if (socorro == null) {
				socorro = vansDoSocorro(rodovias, x0, z0);
			}
			if (!socorro.contains(c.semente())) {
				continue;
			}
			Carro aberta = comArmario(c);
			if (aberta != null) {
				carros.set(i, aberta);
			}
		}
	}
}
