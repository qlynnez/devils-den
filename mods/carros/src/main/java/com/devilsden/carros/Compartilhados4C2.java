package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS ESTAÇÕES DOS COMPARTILHADOS PELO CARROS (a 2ª parte da frente 4C, 12/11/2026; a RegraDa4C2; o corte da 3C, a linha
 * estacao_de_compartilhados da lista, RU 15): o Carros lê o contrato Sinalizacao.estacoes(trecho) que a 2R publicou (a estação da 1ª trava,
 * quantas, o lado, a coluna do meio-fio, as inteiras, o totem, a zona e a cor da frota) e o Objeto da estação (os blocos de verdade: as travas,
 * as sapatas, o totem, os postes de recarga), e põe, cada coisa num sorteio à parte pela semente da estação (os sorteios de antes não andam):
 * <ul>
 * <li>A BICICLETA DA FROTA PRESA NA DOCA (COM_BICICLETA das estações: a ficha, "a doca com 0 a 3 bicicletas (60% vazia)"): a BICICLETA de hoje
 * com a cesta, na cor da frota DA ESTAÇÃO (a mesma da faixa da trava e do totem: as CORES_DA_FROTA do lab/gera_rua_2r.py), de pé, a roda da
 * frente DENTRO DA GARRA da trava inteira, perpendicular ao meio-fio. A garra da 2R fica do lado da RUA do poste (BlocosDaRua2R.TRAVA: a
 * frente do bloco, a FACING para a rua; a garra de 6,5 a 9,5 x 6 a 10 de alto x 3 a 6 px da frente, o poste de 6 a 10 px): a roda só entra
 * nela vinda da pista, então a bicicleta fica na SARJETA, de frente para a calçada, o eixo da frente a FRENTE_DA_RODA px da face da rua do
 * bloco da trava (a roda de raio 5 chega a 5,5 px da face: dentro da garra, de 3 a 6, na altura dela, sem tocar o poste, de 6 a 10, nem a
 * chapa de 2 px, de 5 a 11; a cesta passa 1 px acima da garra). Ela só fica
 * onde o CHÃO DE VERDADE deixa: a roda da frente no piso da trava (o pé da trava da 2R: a sapata, na calçada com a laje e o greide inteiro, é um
 * bloco acima da pista) e a de trás no asfalto da sarjeta; no mesmo nível (a calçada sem a laje) de pé reta, ou com a frente meio bloco acima
 * (o greide no meio bloco: a frente erguida para dentro da garra, ~26 graus); a sapata de um bloco inteiro acima da pista não deixa (a roda de
 * 5 px nem chega na garra): essa trava fica vazia.</li>
 * <li>A DEPENADA PRESA (DEPENADA das presas): a BICICLETA_DEPENADA (a mesma geometria, a cesta, na cor da frota) na mesma garra, sem o selim,
 * sem a roda de trás (a traseira no chão: o cubo da catraca no asfalto, a frente presa) ou sem os dois; a corrente caída em 30%.</li>
 * <li>OS PATINETES DA FROTA NA ZONA (de 0 a 4, a ficha: "a zona ... com 0 a 4 patinetes dentro e fora"): o PATINETE de hoje (o molde do
 * NaCalcada.patinete: de pé no descanso ou deitado de lado, a bateria em 75%) na cor da frota da estação; DENTRO da zona pintada (de pé
 * atravessado nela, como se para, ou deitado), só nas células da zona e no mesmo chão; FORA dela, a 1 a 3 blocos das pontas, pelo
 * NaCalcada.naCalcadaDaParte3 (as travas da calçada de sempre), longe dos blocos da estação.</li>
 * <li>A BICICLETA DA FROTA LARGADA LONGE (LARGADA das estações): a BICICLETA da frota deitada de lado na calçada (os -87 e +88 graus em que ela
 * para sozinha), a 4 a 10 blocos de uma ponta da estação, pelo NaCalcada.naCalcadaDaParte3, longe dos blocos da estação.</li>
 * </ul>
 * Nada encosta nos veículos da calçada e da rua de antes (a Frota, a parte 3, a 3C, a 4C, as motos da polícia, o mototáxi, a moto de resgate,
 * o carro do hidrante, as pilhas de patinetes e a ambulância de caixa no lugar da van) nem no mobiliário (as reservas). Proposta do agente,
 * os números que a ficha não diz; a palavra final é a foto no jogo.
 * <p>
 * ⚑ A cor: a 2R diz que a cor da frota da estação é "a mesma dos patinetes da cidade", mas as contas são outras (a 2R sorteia uma das 4 cores
 * pela semente da cidade; o Pinturas.patinete, da 1C, pesa a FROTA_DE_PATINETES pela semente da cidade): os patinetes soltos da cidade podem
 * sair noutra cor. Aqui vale a da estação (a faixa da trava e o totem estão nela); o dono decide se as duas viram uma.
 */
public final class Compartilhados4C2 {
	public static final long SAL_DA_DOCA = 0xCA77_0090L;
	public static final long SAL_DA_ZONA = 0xCA77_0091L;
	public static final long SAL_DA_LARGADA = 0xCA77_0092L;
	public static final long SAL_DA_DEPENADA = 0xCA77_0093L;
	/** As estações com bicicleta presa (a ficha: "60% vazia"); de 1 a 3 sorteadas (55%, 30%, 15%), só as que cabem no chão de verdade. */
	static final double COM_BICICLETA = 0.40;
	/** A presa depenada (a ficha: "a bicicleta da frota depenada presa"). */
	static final double DEPENADA = 0.35;
	/** A estação com a bicicleta da frota largada longe dela. */
	static final double LARGADA = 0.30;
	/** Os patinetes da zona: 0 (30%), 1 (25%), 2 (20%), 3 (15%), 4 (10%); dentro dela, DENTRO deles. */
	static final double[] PATINETES = {0.30, 0.25, 0.20, 0.15, 0.10};
	static final double DENTRO = 0.75;
	/** O de pé no descanso, dos da zona (o resto deitado de lado). */
	static final double DE_PE_NA_ZONA = 0.55;
	/** As cores da frota de aluguel da 2R (lab/gera_rua_2r.py, CORES_DA_FROTA): 0 o vermelho, 1 o azul, 2 o verde, 3 o amarelo. */
	static final int[] CORES_DA_FROTA = {0xD03A2E, 0x2E6CC4, 0x40A050, 0xECB828};
	/**
	 * O eixo da roda da frente fica a isto (px) da face da rua do bloco da trava, para dentro dele. A banda da roda de raio 5 (o
	 * _duas_rodas.roda: o octógono de degraus de 2 px) chega a 5,5 px da face de pé e a 5,87 com a frente erguida 26,4 graus (o canto do
	 * degrau gira para a frente), antes do poste (6); o degrau de cima entra na garra (de 3 a 6 da face, de 6 a 10 de alto) e o topo da banda,
	 * de -1,5 a 2,5, para antes da face da garra (3): nenhuma face no mesmo plano. Com 0,8, a erguida entrava 0,17 px no poste.
	 */
	static final double FRENTE_DA_RODA = 0.5;
	/** A bicicleta: o raio da roda e o meio entre-eixos (px; lab/veiculos/bicicleta.py). */
	static final double RAIO = 5;
	static final double MEIO_ENTRE_EIXOS = 9;
	/** Sem a roda de trás, a traseira desce até o cubo da catraca (o disco de raio 1,5 px no eixo). */
	static final double CATRACA = 1.5;
	/**
	 * A frente erguida mais que isto (graus) não fica: o degrau de um bloco (a sapata) daria 63 graus, e a depenada sem a roda de trás no meio
	 * bloco, 40. Ficam a reta (o mesmo nível), a de 26,4 (a frente meio bloco acima) e a de 11,2 (sem a roda de trás no mesmo nível); com 12,
	 * só as do mesmo nível (a de 26,4 é a maioria: a foto decide).
	 */
	static final double ARFAGEM_MAXIMA = 30;

	/** Uma coisa da estação: o veículo, a pose da base 9 (a depenada: o que falta; senão null) e a cena (a busca, a prova, a câmera). */
	public record Item(Carro carro, Mecanismo pose, String cena) {
	}

	private static final Map<Long, List<Item>> DAS_RUAS = new ConcurrentHashMap<>();

	private Compartilhados4C2() {
	}

	/** Esquece as estações guardadas (o mundo novo: o Veiculos4C2.esquecer; os testes). */
	public static void esquecer() {
		DAS_RUAS.clear();
	}

	// ============================================================================================== o gancho do Estacionar
	/** O gancho do veiculosDoChunk (depois do Pecas4C2): as coisas das estações das ruas perto do chunk, com as poses da depenada. */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses) {
		for (Item it : perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
			if (it.pose() != null) {
				poses.put(it.carro(), it.pose());
			}
		}
	}

	/** As coisas das estações das ruas que encostam no retângulo (o meio no retângulo alargado do alcance da rua). */
	static List<Item> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			if (!t.rua()) {
				continue;
			}
			for (Item it : daRua(rodovias, t)) {
				Carro c = it.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					l.add(it);
				}
			}
		}
		return l;
	}

	/** As coisas das estações da rua 't' (só as da metrópole têm estação), sorteadas uma vez e guardadas. */
	public static List<Item> daRua(Rodovias rodovias, Trecho t) {
		if (!t.rua()) {
			return List.of();
		}
		if (DAS_RUAS.size() > 8192) {
			DAS_RUAS.clear();
		}
		List<Item> g = DAS_RUAS.get(t.semente());
		if (g != null) {
			return g;
		}
		List<Item> novos = sortear(rodovias, t);
		List<Item> antes = DAS_RUAS.putIfAbsent(t.semente(), novos);
		return antes != null ? antes : novos;
	}

	private static List<Item> sortear(Rodovias rodovias, Trecho t) {
		Sinalizacao s = rodovias.sinalizacaoDe(t);
		if (s == null || s.estacoes(t).isEmpty()) {
			return List.of();
		}
		NaCalcada.Bairro b = NaCalcada.bairro(rodovias, t);
		if (b == null || !b.metropole()) {
			return List.of();
		}
		// os de antes que ninguém daqui encosta (os da calçada e da rua; a van que vira a de caixa conta com a de caixa, mais comprida)
		List<Carro> outros = new ArrayList<>(Pecas4C2.outrosDaCalcada(rodovias, t));
		outros.addAll(Pecas4C2.daRua(rodovias, t));
		for (Carro c : Frota.daEstrada(rodovias, t)) {
			if (c.tipo() == TipoDeCarro.AMBULANCIA) {
				Carro caixa = Veiculos4C2.ambulanciaDeCaixa(rodovias, t, c);
				if (caixa != null) {
					outros.add(caixa);
				}
			}
		}
		List<double[]> reservas = new ArrayList<>(s.reservas(t));
		reservas.addAll(rodovias.reservasDosBloqueios(t));
		List<Item> l = new ArrayList<>();
		for (Sinalizacao.EstacaoDeAluguel e : s.estacoes(t)) {
			Sinalizacao.Objeto o = objeto(s, t, e);
			if (o == null) {
				continue;
			}
			// mais os que param no meio-fio perto dela (a presa fica na sarjeta): a frente dos prédios, os bancos, os quartéis, a coleta
			List<Carro> aqui = new ArrayList<>(outros);
			aqui.addAll(doMeioFioPerto(rodovias, t, e));
			for (Item it : daEstacao(rodovias, t, b, e, o, aqui, reservas)) {
				l.add(it);
				outros.add(it.carro());
			}
		}
		return List.copyOf(l);
	}

	/**
	 * Os de antes que param no meio-fio perto da estação 'e' e não são da calçada da rua (o Pecas4C2.outrosDaCalcada): os da frente dos prédios
	 * (o NaFrente, com o camburão da delegacia e o socorro do hospital, como o Estacionar), os carros-fortes dos bancos, a frota dos quartéis da
	 * 4C e o caminhão da coleta. Só os de antes: a conta deles não lê nada daqui (o articulado da 2ª parte lê a lista do chunk, com estes).
	 */
	static List<Carro> doMeioFioPerto(Rodovias rodovias, Trecho t, Sinalizacao.EstacaoDeAluguel e) {
		int[] a = col(t, e.estacao() - 20, e.lado(), 0);
		int[] b = col(t, e.zona() + e.zonaComprimento() + 20, e.lado(), e.zonaAte() + 2);
		int x0 = Math.min(a[0], b[0]) - 4;
		int z0 = Math.min(a[1], b[1]) - 4;
		int x1 = Math.max(a[0], b[0]) + 4;
		int z1 = Math.max(a[1], b[1]) + 4;
		List<Carro> l = new ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (!NaFrente.temCarros(p.tipo()) || !p.encosta(x0, z0, x1, z1, 12 + TipoDeCarro.ALCANCE_DA_RUA)) {
					continue;
				}
				List<Carro> daFrente = NaFrente.doPredio(rodovias, p);
				if (p.tipo() == Predio.Tipo.DELEGACIA) {
					daFrente = Camburoes.daFrente(rodovias, p, daFrente);
				} else if (p.tipo() == Predio.Tipo.HOSPITAL) {
					daFrente = NoHospital.doPredio(rodovias, planta, p, daFrente).veiculos();
				}
				l.addAll(daFrente);
			}
		}
		l.addAll(CarrosFortes.dosBancosPerto(rodovias, x0, z0, x1, z1));
		for (Bombeiros4C.Item it : Bombeiros4C.perto(rodovias, x0, z0, x1, z1)) {
			l.add(it.carro());
		}
		l.addAll(NaColeta.perto(rodovias, x0, z0, x1, z1));
		return l;
	}

	// ============================================================================================== a estação
	/** O ponto (x, z) da coluna da rua reta (o col() da Sinalizacao): a estação s, o lado e o afastamento o do meio dela. */
	static int[] col(Trecho t, int s, int lado, int o) {
		int ux = Integer.signum(t.b().x() - t.a().x());
		int uz = Integer.signum(t.b().z() - t.a().z());
		return new int[] {t.a().x() + ux * s - uz * lado * o, t.a().z() + uz * s + ux * lado * o};
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O Objeto da 2R da estação 'e' (o que tem a primeira trava dela), ou null. */
	static Sinalizacao.Objeto objeto(Sinalizacao s, Trecho t, Sinalizacao.EstacaoDeAluguel e) {
		int[] c0 = col(t, e.estacao(), e.lado(), e.coluna());
		for (Sinalizacao.Objeto o : s.parte2R(Sinalizacao.Tipo.ESTACAO_DE_ALUGUEL)) {
			for (Sinalizacao.Bloco bl : o.blocos()) {
				if (bl.coisa() == Sinalizacao.Coisa.TRAVA && bl.x() == c0[0] && bl.z() == c0[1]) {
					return o;
				}
			}
		}
		return null;
	}

	/** As colunas dos blocos de pé da estação (as travas, as sapatas, o totem e o caído, os postes de recarga; a pintura da zona não). */
	static Set<Long> colunasDaEstacao(Sinalizacao.Objeto o) {
		Set<Long> l = new HashSet<>();
		for (Sinalizacao.Bloco bl : o.blocos()) {
			if (bl.coisa() != Sinalizacao.Coisa.PINTURA_NO_CHAO && bl.coisa() != Sinalizacao.Coisa.LIVRE) {
				l.add(chave(bl.x(), bl.z()));
			}
		}
		return l;
	}

	/** As colunas da zona pintada dos patinetes. */
	static Set<Long> colunasDaZona(Trecho t, Sinalizacao.EstacaoDeAluguel e) {
		Set<Long> l = new HashSet<>();
		for (int i = 0; i < e.zonaComprimento(); i++) {
			for (int o = e.zonaDe(); o <= e.zonaAte(); o++) {
				int[] c = col(t, e.zona() + i, e.lado(), o);
				l.add(chave(c[0], c[1]));
			}
		}
		return l;
	}

	/** A semente da estação (o trecho, a estação da 1ª trava e o lado). */
	static long semente(Trecho t, Sinalizacao.EstacaoDeAluguel e) {
		return Povoados.mistura(t.semente() ^ (e.estacao() * 4L + e.lado() + 2) * 0x9E37_79B9_7F4A_7C15L);
	}

	/**
	 * As coisas da estação 'e': as presas na doca, os patinetes da zona e a largada, cada uma no sorteio dela (todos os sorteios de cada uma
	 * primeiro: a sequência não muda se um lugar não serve). 'outros' recebe cada um posto.
	 */
	static List<Item> daEstacao(Rodovias rodovias, Trecho t, NaCalcada.Bairro b, Sinalizacao.EstacaoDeAluguel e, Sinalizacao.Objeto o, List<Carro> outros,
			List<double[]> reservas) {
		long k = semente(t, e);
		int frota = CORES_DA_FROTA[Math.floorMod(e.cor(), CORES_DA_FROTA.length)];
		Set<Long> daEstacao = colunasDaEstacao(o);
		Set<Long> zona = colunasDaZona(t, e);
		List<Item> l = new ArrayList<>();
		// ------------------------------------------------------------------ a doca
		SplittableRandom rd = new SplittableRandom(Povoados.mistura(k ^ SAL_DA_DOCA));
		double u = rd.nextDouble();
		double uq = rd.nextDouble();
		int quantas = uq < 0.55 ? 1 : uq < 0.85 ? 2 : 3;
		List<Integer> inteiras = new ArrayList<>();
		for (int i = 0; i < e.travas(); i++) {
			if (e.inteira(i)) {
				inteiras.add(i);
			}
		}
		// a ordem das travas (Fisher-Yates pela semente da estação) e o molde de cada uma
		for (int i = inteiras.size() - 1; i > 0; i--) {
			int j = rd.nextInt(i + 1);
			int x = inteiras.get(i);
			inteiras.set(i, inteiras.get(j));
			inteiras.set(j, x);
		}
		if (u < COM_BICICLETA) {
			int postas = 0;
			for (int i : inteiras) {
				if (postas >= quantas) {
					break;
				}
				SplittableRandom q = new SplittableRandom(Povoados.mistura(k ^ SAL_DA_DEPENADA ^ (i * 0x9E37L + 1)));
				Object[] molde = presa(frota, q);
				Item it = naTrava(rodovias, t, e, o, i, (Carro) molde[0], (int) molde[1], daEstacao, outros, reservas);
				if (it != null) {
					l.add(it);
					outros.add(it.carro());
					postas++;
				}
			}
		}
		// ------------------------------------------------------------------ os patinetes da zona
		SplittableRandom rz = new SplittableRandom(Povoados.mistura(k ^ SAL_DA_ZONA));
		double un = rz.nextDouble();
		int n = 0;
		for (double acc = PATINETES[0]; n < PATINETES.length - 1 && un >= acc; acc += PATINETES[++n]) {
			// o laço só conta
		}
		for (int i = 0; i < n; i++) {
			boolean dentro = rz.nextDouble() < DENTRO;
			Carro molde = patinete(frota, new SplittableRandom(rz.nextLong()));
			SplittableRandom q = new SplittableRandom(rz.nextLong());
			Carro c = dentro ? naZona(rodovias, t, e, zona, molde, q, outros, reservas) : foraDaZona(rodovias, t, b, e, daEstacao, zona, molde, q, outros);
			if (c != null) {
				l.add(new Item(c, null, dentro ? "na_zona" : "fora_da_zona"));
				outros.add(c);
			}
		}
		// ------------------------------------------------------------------ a largada longe
		SplittableRandom rl = new SplittableRandom(Povoados.mistura(k ^ SAL_DA_LARGADA));
		if (rl.nextDouble() < LARGADA) {
			Carro molde = largada(frota, rl);
			Carro c = longe(rodovias, t, b, e, daEstacao, zona, molde, rl, outros);
			if (c != null) {
				l.add(new Item(c, null, "largada"));
				outros.add(c);
			}
		}
		return l;
	}

	// ============================================================================================== a bicicleta presa na doca
	/** O molde da presa: {o Carro (a de hoje ou a depenada, com a cesta, na cor da frota), o que falta (a base 9; 0 nada)}. */
	static Object[] presa(int frota, SplittableRandom q) {
		Frota.Sorteio so = Frota.sorteio(q, 0, false);
		int cor = Veiculos3C.tom(frota, q);
		if (q.nextDouble() >= DEPENADA) {
			TipoDeCarro t = TipoDeCarro.BICICLETA;
			return new Object[] {new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, cor, -1, so.ferrugem(), 0, 0, -1, -1, 0, t.bit("cesta"), 0,
					so.semente()), 0};
		}
		TipoDeCarro t = TipoDeCarro.BICICLETA_DEPENADA;
		double d = q.nextDouble();
		// sem o selim (4), sem a roda de trás (2), sem os dois (6)
		int faltando = d < 0.4 ? 4 : d < 0.8 ? 2 : 6;
		int extras = t.bit("cesta") | (q.nextDouble() < 0.3 ? t.bit("corrente_caida") : 0);
		return new Object[] {new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, cor, -1, Math.max(1, so.ferrugem()), 0, 0, -1, -1, 0, extras, 0,
				so.semente()), faltando};
	}

	/**
	 * A presa na trava i da estação: de frente para a calçada, a roda da frente na garra (o eixo a FRENTE_DA_RODA px da face da rua do bloco da
	 * trava, no meio dele), a de trás no asfalto da sarjeta. A arfagem sai do chão de verdade: o piso da trava (o y do bloco dela na 2R) e o da
	 * pista debaixo da roda de trás e do meio; null se não fica (o degrau de um bloco, a pista que não é pista, um dos outros, o mobiliário).
	 */
	static Item naTrava(Rodovias rodovias, Trecho t, Sinalizacao.EstacaoDeAluguel e, Sinalizacao.Objeto o, int i, Carro molde, int faltando,
			Set<Long> daEstacao, List<Carro> outros, List<double[]> reservas) {
		int ux = Integer.signum(t.b().x() - t.a().x());
		int uz = Integer.signum(t.b().z() - t.a().z());
		if (ux != 0 && uz != 0) {
			// a rua diagonal: a 2R não põe estação nela; nada
			return null;
		}
		int[] c = col(t, e.estacao() + i, e.lado(), e.coluna());
		// o piso da trava: o y do bloco dela (em cima da sapata, ou da calçada)
		int piso = Integer.MIN_VALUE;
		for (Sinalizacao.Bloco bl : o.blocos()) {
			if (bl.coisa() == Sinalizacao.Coisa.TRAVA && bl.x() == c[0] && bl.z() == c[1]) {
				piso = bl.y();
			}
		}
		if (piso == Integer.MIN_VALUE) {
			return null;
		}
		// para fora (a calçada) e para a rua
		double nx = -uz * e.lado();
		double nz = ux * e.lado();
		double fx = c[0] + 0.5 - nx * (0.5 - FRENTE_DA_RODA / 16);
		double fz = c[1] + 0.5 - nz * (0.5 - FRENTE_DA_RODA / 16);
		// o piso da pista na sarjeta (a coluna logo depois da trava, para a rua)
		Povoados.Posicao ps = Povoados.posicao(t, c[0] + 0.5 - nx, c[1] + 0.5 - nz);
		if (ps == null || Leito.faixa(t.via(), Math.abs(ps.lado())) != Leito.Faixa.PISTA) {
			return null;
		}
		double sarjeta = Frota.degrau(rodovias.greide().altura(t, Math.max(0, Math.min(t.comprimento(), ps.estacao()))));
		// as alturas dos eixos: a roda da frente no piso da trava; a de trás no asfalto (sem ela, o cubo da catraca no asfalto)
		double eixoF = piso + RAIO / 16;
		double eixoT = sarjeta + ((faltando & 2) != 0 ? CATRACA : RAIO) / 16;
		double sen = (eixoF - eixoT) / (2 * MEIO_ENTRE_EIXOS / 16);
		if (sen < -1e-9 || Math.abs(sen) >= 1) {
			return null;
		}
		double arfagem = Math.toDegrees(Math.asin(Math.max(0, sen)));
		if (arfagem > ARFAGEM_MAXIMA) {
			return null;
		}
		float rumo = (float) Math.toDegrees(Math.atan2(-nx, nz));
		Carro c0 = new Carro(molde.tipo(), 0, 0, 0, rumo, (float) arfagem, 0, Postura.Apoio.CHAO, molde.cor(), molde.cor2(), molde.ferrugem(),
				molde.vidro(), 0, -1, -1, 0, molde.extras(), 0, molde.semente());
		double[] w = Postura.matriz(c0).noMundo(0, RAIO / 16, -MEIO_ENTRE_EIXOS / 16);
		Carro p = c0.comLugar(fx - w[0], fz - w[2], eixoF - w[1]);
		// a roda de trás (ou a catraca) no asfalto: a conta fecha
		double[] wt = Postura.matriz(p).noMundo(0, RAIO / 16, MEIO_ENTRE_EIXOS / 16);
		if (Math.abs(p.chao() + wt[1] - (sarjeta + ((faltando & 2) != 0 ? CATRACA : RAIO) / 16)) > 1e-6) {
			return null;
		}
		// cada coluna do volume, menos a da própria trava: pista deste trecho, no piso da sarjeta, fora dos blocos da estação
		long daTrava = chave(c[0], c[1]);
		Set<Long> vistas = new HashSet<>();
		List<int[]> colunas = new ArrayList<>();
		colunas.add(new int[] {p.mestreX(), p.mestreZ()});
		for (Pegada.Celula cel : Pegada.celulas(p)) {
			colunas.add(new int[] {cel.x(), cel.z()});
		}
		int[] roda = {(int) Math.floor(p.x() + wt[0]), (int) Math.floor(p.z() + wt[2])};
		colunas.add(roda);
		for (int[] cl : colunas) {
			long ch = chave(cl[0], cl[1]);
			if (ch == daTrava || !vistas.add(ch)) {
				continue;
			}
			if (daEstacao.contains(ch)) {
				return null;
			}
			Povoados.Posicao q = Povoados.posicao(t, cl[0] + 0.5, cl[1] + 0.5);
			if (q == null || Leito.faixa(t.via(), Math.abs(q.lado())) != Leito.Faixa.PISTA || Math.signum(q.lado()) != e.lado()
					|| Math.abs(Frota.degrau(rodovias.greide().altura(t, Math.max(0, Math.min(t.comprimento(), q.estacao())))) - sarjeta) > 1e-9) {
				return null;
			}
		}
		// o bloco do meio na sarjeta, acima do asfalto (nunca no da meia laje)
		if (p.mestreX() == c[0] && p.mestreZ() == c[1] || !Pegada.temMeio(p) || p.mestreY() < Math.ceil(sarjeta - 1e-9)) {
			return null;
		}
		if (Frota.encosta(p, t, reservas) || NaFrente.encostaEmAlgum(p, outros)) {
			return null;
		}
		Mecanismo pose = faltando != 0 ? Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, faltando)) : null;
		String cena = faltando == 0 ? "presa" : (faltando & 2) != 0 ? ((faltando & 4) != 0 ? "depenada_sem_roda_e_selim" : "depenada_sem_roda")
				: "depenada_sem_selim";
		return new Item(p, pose, cena);
	}

	// ============================================================================================== os patinetes da zona
	/**
	 * O patinete da frota da estação (o molde do NaCalcada.patinete; o lugar é daqui): na cor da estação, a bateria em 75%; de pé no descanso
	 * (DE_PE_NA_ZONA; a pose medida de -9,5 graus) ou deitado de lado (60% para a esquerda, -87,9; +81,6 para a direita).
	 */
	static Carro patinete(int frota, SplittableRandom q) {
		Frota.Sorteio so = Frota.sorteio(q, 0, false);
		int cor = Veiculos3C.tom(frota, q);
		double folga = (q.nextDouble() - 0.5) * 1.5;
		boolean dePe = q.nextDouble() < DE_PE_NA_ZONA;
		boolean esquerda = q.nextDouble() < 0.6;
		float rolagem = (float) (dePe ? -9.5 + folga : (esquerda ? -87.9 : 81.6) + folga);
		Postura.Apoio apoio = dePe ? Postura.Apoio.DESCANSO : Postura.Apoio.CHAO;
		int extras = q.nextDouble() < 0.75 ? TipoDeCarro.PATINETE.bit("bateria") : 0;
		return new Carro(TipoDeCarro.PATINETE, 0, 0, 0, 0, 0, rolagem, apoio, cor, -1, so.ferrugem(), so.vidro(), 0, -1, -1, 0, extras, 0,
				so.semente());
	}

	/**
	 * O patinete DENTRO da zona: atravessado nela (de pé ou deitado: o comprido de 1,25 bloco nas duas colunas dela), numa das 4 fileiras
	 * (a ordem sorteada), ou, deitado, ao comprido dela; a sombra centrada no lugar (o de pé pende para um lado), todas as colunas do volume
	 * dentro da zona, no mesmo chão (o topo da calçada), sem encostar em ninguém. Null se nenhum lugar serve.
	 */
	static Carro naZona(Rodovias rodovias, Trecho t, Sinalizacao.EstacaoDeAluguel e, Set<Long> zona, Carro molde, SplittableRandom q, List<Carro> outros,
			List<double[]> reservas) {
		int ux = Integer.signum(t.b().x() - t.a().x());
		int uz = Integer.signum(t.b().z() - t.a().z());
		if (ux != 0 && uz != 0) {
			return null;
		}
		double nx = -uz * e.lado();
		double nz = ux * e.lado();
		float atravessado = (float) Math.toDegrees(Math.atan2(-nx, nz)) + (q.nextBoolean() ? 180 : 0);
		float aoComprido = (float) Math.toDegrees(Math.atan2(-ux, uz)) + (q.nextBoolean() ? 180 : 0);
		int[] ordem = {0, 1, 2, 3};
		for (int i = ordem.length - 1; i > 0; i--) {
			int j = q.nextInt(i + 1);
			int x = ordem[i];
			ordem[i] = ordem[j];
			ordem[j] = x;
		}
		boolean dePe = molde.apoio() == Postura.Apoio.DESCANSO;
		List<double[]> lugares = new ArrayList<>();
		for (int f : ordem) {
			if (f >= e.zonaComprimento()) {
				continue;
			}
			int[] a = col(t, e.zona() + f, e.lado(), e.zonaDe());
			int[] b = col(t, e.zona() + f, e.lado(), e.zonaAte());
			double giro = (q.nextDouble() - 0.5) * 12;
			lugares.add(new double[] {(a[0] + b[0]) / 2.0 + 0.5, (a[1] + b[1]) / 2.0 + 0.5, atravessado + giro});
		}
		if (!dePe) {
			// deitado ao comprido da zona: o meio entre duas fileiras
			for (int f = 0; f + 1 < e.zonaComprimento(); f++) {
				int[] a = col(t, e.zona() + f, e.lado(), e.zonaDe());
				int[] b = col(t, e.zona() + f + 1, e.lado(), e.zonaAte());
				lugares.add(new double[] {(a[0] + b[0]) / 2.0 + 0.5, (a[1] + b[1]) / 2.0 + 0.5, aoComprido + (q.nextDouble() - 0.5) * 12});
			}
		}
		for (double[] lg : lugares) {
			Carro p = new Carro(TipoDeCarro.PATINETE, lg[0], lg[1], 0, (float) lg[2], 0, molde.rolagem(), molde.apoio(), molde.cor(), -1, molde.ferrugem(),
					molde.vidro(), 0, -1, -1, 0, molde.extras(), 0, molde.semente());
			JuntoDosCarros.Retangulo sombra = JuntoDosCarros.Retangulo.de(p);
			double ca = (sombra.a0() + sombra.a1()) / 2;
			double cb = (sombra.b0() + sombra.b1()) / 2;
			p = p.comLugar(lg[0] - sombra.fx() * ca - sombra.dx() * cb, lg[1] - sombra.fz() * ca - sombra.dz() * cb, 0);
			Carro c = noChaoDaZona(rodovias, t, zona, p);
			if (c != null && !Frota.encosta(c, t, reservas) && !NaFrente.encostaEmAlgum(c, outros)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * O patinete 'p' no chão da zona: todas as colunas do volume (e a do meio) na zona, no mesmo topo da calçada; em cima dele, e o bloco do
	 * meio acima da laje (o pé do descanso, um pixel abaixo do pneu, não come a laje: a conta do NaCalcada). Null se não serve.
	 */
	private static Carro noChaoDaZona(Rodovias rodovias, Trecho t, Set<Long> zona, Carro p) {
		Carro m = JuntoDosCarros.comMeio(p);
		Set<Long> vistas = new HashSet<>();
		List<int[]> colunas = new ArrayList<>();
		colunas.add(new int[] {m.mestreX(), m.mestreZ()});
		for (Pegada.Celula cel : Pegada.celulas(m)) {
			colunas.add(new int[] {cel.x(), cel.z()});
		}
		double topo = Double.NaN;
		for (int[] cl : colunas) {
			long ch = chave(cl[0], cl[1]);
			if (!vistas.add(ch)) {
				continue;
			}
			if (!zona.contains(ch)) {
				return null;
			}
			Povoados.Posicao q = Povoados.posicao(t, cl[0] + 0.5, cl[1] + 0.5);
			if (q == null) {
				return null;
			}
			double aqui = Leito.topoDaCalcada(rodovias.desgaste(), cl[0], cl[1],
					rodovias.greide().altura(t, Math.max(0, Math.min(t.comprimento(), q.estacao()))));
			if (!Double.isNaN(topo) && Math.abs(aqui - topo) > 1e-9) {
				return null;
			}
			topo = aqui;
		}
		Carro c = m.comChao(topo);
		if (c.mestreY() < Math.ceil(topo - 1e-9)) {
			c = c.comChao(topo + 0.07);
			if (c.mestreY() < Math.ceil(topo - 1e-9)) {
				return null;
			}
		}
		// o que entrou depois do chão (a célula de cima) continua na zona
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (!zona.contains(chave(cel.x(), cel.z()))) {
				return null;
			}
		}
		return Pegada.temMeio(c) ? c : null;
	}

	/** Alguma coluna do volume de 'c' fica num bloco da estação ou na zona? */
	private static boolean naEstacao(Carro c, Set<Long> daEstacao, Set<Long> zona) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			long ch = chave(cel.x(), cel.z());
			if (daEstacao.contains(ch) || zona.contains(ch)) {
				return true;
			}
		}
		long m = chave(c.mestreX(), c.mestreZ());
		return daEstacao.contains(m) || zona.contains(m);
	}

	/** O patinete FORA da zona: a 1 a 3 blocos de uma das pontas dela, na calçada (as travas de sempre do NaCalcada), longe da estação. */
	static Carro foraDaZona(Rodovias rodovias, Trecho t, NaCalcada.Bairro b, Sinalizacao.EstacaoDeAluguel e, Set<Long> daEstacao, Set<Long> zona,
			Carro molde, SplittableRandom q, List<Carro> outros) {
		boolean depois = q.nextBoolean();
		double d = 1 + q.nextDouble() * 2;
		double s = depois ? e.zona() + e.zonaComprimento() - 0.5 + d : e.zona() - 0.5 - d;
		int sentido = q.nextBoolean() ? 1 : -1;
		double giro = (q.nextDouble() * 2 - 1) * NaCalcada.GIRO;
		double meio = q.nextDouble();
		for (double passo : new double[] {0, depois ? 1.5 : -1.5}) {
			Carro c = NaCalcada.naCalcadaDaParte3(rodovias, t, b, s + passo, e.lado(), sentido, giro, meio, molde, outros);
			if (c != null && !naEstacao(c, daEstacao, zona)) {
				return c;
			}
		}
		return null;
	}

	// ============================================================================================== a largada longe
	/** O molde da largada: a BICICLETA da frota com a cesta, deitada de lado (-87 graus à esquerda, +88 à direita: onde ela para sozinha). */
	static Carro largada(int frota, SplittableRandom q) {
		Frota.Sorteio so = Frota.sorteio(q, 0, false);
		int cor = Veiculos3C.tom(frota, q);
		float rolagem = (float) ((q.nextBoolean() ? -87 : 88) + (q.nextDouble() - 0.5) * 1.5);
		TipoDeCarro t = TipoDeCarro.BICICLETA;
		return new Carro(t, 0, 0, 0, 0, 0, rolagem, Postura.Apoio.CHAO, cor, -1, Math.max(1, so.ferrugem()), 0, 0, -1, -1, 0, t.bit("cesta"), 0,
				so.semente());
	}

	// ============================================================================================== a vitrine do /dd (VitrineDa4C)
	/**
	 * Os modelos da estação para a vitrine do /dd veiculos4c (o devilsden_dev, VitrineDa4C), um a cada 'passo' blocos a partir de (x, z), no
	 * chão 'y', de frente para 'rumo': a presa (de pé, a cesta), as três depenadas (sem o selim; sem a roda de trás, a catraca no chão e a
	 * frente no eixo: a arfagem da conta da garra; sem os dois), o patinete de pé no descanso e o deitado, e a largada deitada; nas 4 cores
	 * da frota da 2R (o vermelho, o azul, o verde, o amarelo).
	 */
	public static List<Item> vitrine(double x, double passo, double z, int y, float rumo) {
		List<Item> l = new ArrayList<>();
		TipoDeCarro bi = TipoDeCarro.BICICLETA;
		TipoDeCarro dp = TipoDeCarro.BICICLETA_DEPENADA;
		int[] faltas = {0, 4, 2, 6};
		String[] cenas = {"bicicleta da frota presa (de pé, a cesta; na doca, a roda da frente na garra)", "bicicleta da frota depenada, sem o selim",
				"bicicleta da frota depenada, sem a roda de trás (a catraca no chão)", "bicicleta da frota depenada, sem a roda de trás e o selim"};
		for (int k = 0; k < faltas.length; k++) {
			TipoDeCarro t = faltas[k] == 0 ? bi : dp;
			int extras = t.bit("cesta") | (k == 3 ? dp.bit("corrente_caida") : 0);
			double eixoT = ((faltas[k] & 2) != 0 ? CATRACA : RAIO) / 16;
			float arfagem = (float) Math.toDegrees(Math.asin((RAIO / 16 - eixoT) / (2 * MEIO_ENTRE_EIXOS / 16)));
			Carro c0 = new Carro(t, 0, 0, 0, rumo, arfagem, 0, Postura.Apoio.CHAO, CORES_DA_FROTA[k], -1, 1, 0, 0, -1, -1, 0, extras, 0, 0xCA77_0090L + k);
			double[] w = Postura.matriz(c0).noMundo(0, RAIO / 16, -MEIO_ENTRE_EIXOS / 16);
			Carro c = c0.comLugar(x + l.size() * passo, z, y + RAIO / 16 - w[1]);
			l.add(new Item(c, faltas[k] != 0 ? Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, faltas[k])) : null, cenas[k]));
		}
		TipoDeCarro pt = TipoDeCarro.PATINETE;
		l.add(new Item(new Carro(pt, x + l.size() * passo, z, y + 0.07, rumo, 0, -9.5F, Postura.Apoio.DESCANSO, CORES_DA_FROTA[0], -1, 1, 0, 0, -1, -1, 0,
				pt.bit("bateria"), 0, 0xCA77_0091L), null, "patinete de pé no descanso, na cor da frota"));
		l.add(new Item(new Carro(pt, x + l.size() * passo, z, y, rumo, 0, -87.9F, Postura.Apoio.CHAO, CORES_DA_FROTA[1], -1, 2, 0, 0, -1, -1, 0, 0, 0,
				0xCA77_0092L), null, "patinete deitado, sem a bateria, na cor da frota"));
		l.add(new Item(new Carro(bi, x + l.size() * passo, z, y, rumo, 0, 88, Postura.Apoio.CHAO, CORES_DA_FROTA[3], -1, 2, 0, 0, -1, -1, 0, bi.bit("cesta"), 0,
				0xCA77_0093L), null, "bicicleta da frota largada, deitada"));
		return l;
	}

	// ============================================================================================== a busca do /dd (Busca4C2)
	/**
	 * A busca da câmera (o /dd veiculos4c, pela Busca4C2): as coisas das estações das ruas das metrópoles de 'cidades' (as plantas célula a
	 * célula da Busca4C2.cidades) que passam perto do retângulo, pela mesma conta do mundo (o daRua): a bicicleta_na_doca (a presa e a
	 * depenada), o patinete_na_zona (dentro e fora dela) e a bicicleta_largada.
	 */
	static void achar(Rodovias r, List<Planta> cidades, String coisa, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		int folga = TipoDeCarro.ALCANCE_DA_RUA + 24;
		for (Planta p : cidades) {
			if (!(p instanceof PlantaDaMetropole m)) {
				continue;
			}
			for (Trecho t : m.ruas()) {
				if (Povoados.indicesPerto(t, x0, z0, x1, z1, folga) == null) {
					continue;
				}
				for (Item it : daRua(r, t)) {
					Carro c = it.carro();
					if (c.x() < x0 || c.x() > x1 + 1 || c.z() < z0 || c.z() > z1 + 1) {
						continue;
					}
					boolean dela = switch (coisa) {
						case "bicicleta_na_doca" -> it.cena().startsWith("presa") || it.cena().startsWith("depenada");
						case "patinete_na_zona" -> it.cena().endsWith("zona");
						default -> it.cena().equals("largada");
					};
					if (dela) {
						l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(Locale.ROOT, "%s (%s) em (%.1f, %.1f, %.1f)",
								c.tipo().nome(), it.cena(), c.x(), c.chao(), c.z())), c, null, null));
					}
				}
			}
		}
	}

	/** A largada a 4 a 10 blocos de uma ponta da estação (a doca ou a zona), na calçada do mesmo lado, longe da estação. */
	static Carro longe(Rodovias rodovias, Trecho t, NaCalcada.Bairro b, Sinalizacao.EstacaoDeAluguel e, Set<Long> daEstacao, Set<Long> zona, Carro molde,
			SplittableRandom q, List<Carro> outros) {
		boolean depois = q.nextBoolean();
		double d = 4 + q.nextDouble() * 6;
		double fim = e.zona() + e.zonaComprimento() + 1;
		double s = depois ? fim + d : e.estacao() - 1 - d;
		int sentido = q.nextBoolean() ? 1 : -1;
		double giro = (q.nextDouble() * 2 - 1) * NaCalcada.GIRO;
		double meio = q.nextDouble();
		Carro c = NaCalcada.naCalcadaDaParte3(rodovias, t, b, s, e.lado(), sentido, giro, meio, molde, outros);
		return c != null && !naEstacao(c, daEstacao, zona) ? c : null;
	}
}
