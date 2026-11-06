package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuartelEDelegacia.Retangulo;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * OS BOMBEIROS DA FRENTE 4C (a decoração parte 3, a onda 4, 05/11/2026; a lista §3.2; proposta do agente, os números das fichas EM 35 a 37):
 * <ul>
 * <li>AS PERSIANAS ABERTAS (`persianas_abertas`, EM 37): a troca no lugar do caminhão de bombeiro de antes (a frente do quartel, a baia, o
 * resgate) e do auto-resgate novo, em PERSIANAS deles, de rodas no chão: a pose da base 9 (as persianas que faltam: UMA em 45%, de 2 a 4 DE UM
 * LADO em 35%, TODAS em 20%), CHEIO (a carga dos compartimentos) em 60%, e, do cheio, O QUE CAIU no chão do lado de cada compartimento aberto
 * (CAIU deles): o rolo de mangueira, o cilindro do ar respirável ou o cone (os miúdos).</li>
 * <li>A FROTA (`frota_dos_bombeiros`, EM 35): nas BAIAS VAZIAS (o estado VAZIA da 2C, NoQuartel: a mancha não) dos quartéis com a cena das
 * baias, em FROTA_NA_BAIA delas: o AUTO-RESGATE (35%), o AUTO-TANQUE (o caminhão-tanque com os acessórios socorro_*, 25%) ou a PICAPE DE
 * COMANDO (40%), de frente para o portão como o caminhão da baia; o que não cabe vira a picape. E o RESGATE NA RODOVIA (o da 2C, Resgates): o
 * caminhão de bombeiro dele vira o auto-resgate em RESGATE_NA_RODOVIA (a mesma frente, recuado o que ele é mais comprido), quase sempre com as
 * persianas abertas. A pintura é a da cidade (Pinturas.bombeiros: o verde-limão de 10% das cidades); com e sem o giroflex; a caçamba da
 * picape vazia ou com a caixa.</li>
 * <li>O AUTO-ESCADA (`auto_escada`, EM 36): no meio-fio da fachada dos quartéis da METRÓPOLE, em ESCADA_NA_METROPOLE deles (o lugar do NaFrente:
 * o meio da fachada ou mais adiante, sem encostar nos carros da rua, no mobiliário nem no caminhão de antes): RECOLHIDA (55%, as sapatas
 * baixadas em 30%), ERGUIDA de treino (20%), ERGUIDA ATÉ A JANELA (10%: a casa virada para a fachada, a lança e a extensão que levam o cesto
 * a meio bloco de uma janela de um andar sorteado) e ERGUIDA E TORTA (15%: o último lance dobrado); a erguida sempre nas sapatas; com e sem o
 * cesto. A escada partida (os lances na rua) ficou de fora (o relatório da 4C).</li>
 * </ul>
 * Cada coisa num sorteio à parte (os SAL), pela semente do veículo ou do quartel: os veículos de antes não andam. Conta pura, guardada.
 */
public final class Bombeiros4C {
	public static final long SAL_DAS_PERSIANAS = 0xCA77_0081L;
	public static final long SAL_DA_FROTA = 0xCA77_0082L;
	public static final long SAL_DA_ESCADA = 0xCA77_0083L;
	public static final long SAL_DO_RESGATE = 0xCA77_0084L;
	static final double PERSIANAS = 0.35;
	static final double CHEIO = 0.60;
	static final double CAIU = 0.45;
	static final double FROTA_NA_BAIA = 0.55;
	static final double RESGATE_NA_RODOVIA = 0.5;
	static final double ESCADA_NA_METROPOLE = 0.25;
	/** A frota no meio-fio da fachada dos quartéis sem o caminhão de antes ali (o auto-resgate, o auto-tanque, a picape). */
	static final double FROTA_NA_FRENTE = 0.30;
	/** Os compartimentos de cada lado (o caminhão de bombeiro e o auto-resgate: 4 e 4; os k da esquerda de 0 a 3, os da direita de 4 a 7). */
	static final int POR_LADO = 4;
	/** O meio de cada compartimento em z (px, da frente para trás): o do caminhão de bombeiro e o do auto-resgate. */
	private static final double[] MEIOS_DO_BOMBEIRO = {-16.5, 9.5, 33.5, 53};
	private static final double[] MEIOS_DO_RESGATE = {-23.5, 4, 31, 58};

	/** Um veículo da 4C: o carro, a pose (a base 9) e a cena (o /dd e os testes). */
	public record Item(Carro carro, Mecanismo mecanismo, String cena) {
	}

	private static final Map<Long, List<Item>> GUARDADOS = new ConcurrentHashMap<>();

	private Bombeiros4C() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	// ============================================================================================== as persianas

	/** A troca das persianas: {o carro (com a carga), a pose}, ou null se fica como era. */
	static Object[] persianas(Carro c) {
		if (c.tipo() != TipoDeCarro.BOMBEIRO && c.tipo() != TipoDeCarro.AUTO_RESGATE || !c.deRodas()) {
			return null;
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DAS_PERSIANAS));
		if (r.nextDouble() >= PERSIANAS) {
			return null;
		}
		return persianasAbertas(c, r);
	}

	/** As persianas abertas (o sorteio de quais, do cheio) num veículo de persianas. */
	static Object[] persianasAbertas(Carro c, SplittableRandom r) {
		double u = r.nextDouble();
		int faltando;
		if (u < 0.45) {
			faltando = 1 << r.nextInt(2 * POR_LADO);
		} else if (u < 0.80) {
			int lado = r.nextInt(2);
			int quantas = 2 + r.nextInt(3);
			List<Integer> ks = new ArrayList<>(List.of(0, 1, 2, 3));
			faltando = 0;
			for (int i = 0; i < quantas; i++) {
				faltando |= 1 << (lado * POR_LADO + ks.remove(r.nextInt(ks.size())));
			}
		} else {
			faltando = (1 << 2 * POR_LADO) - 1;
		}
		boolean cheio = r.nextDouble() < CHEIO;
		int e = c.extras() & ~c.tipo().bit("persianas_carga");
		if (cheio) {
			e |= c.tipo().bit("persianas_carga");
		}
		Carro n = c.comPintura(c.cor(), c.cor2(), e);
		return new Object[] {n, Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, faltando))};
	}

	/**
	 * O QUE CAIU no chão do lado de cada compartimento aberto do cheio (CAIU deles): o rolo de mangueira (45%), o cilindro (35%) ou o cone das
	 * Ruínas (20%), a 0,7 bloco da lataria, no meio do compartimento. Os miúdos procuram a célula livre de chão firme (Estacionar.porMiudos2C).
	 */
	static List<Miudos2C.Miudo> caidos(Carro c, Mecanismo m) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		if (m == null || (c.extras() & c.tipo().bit("persianas_carga")) == 0) {
			return l;
		}
		double[] meios = c.tipo() == TipoDeCarro.AUTO_RESGATE ? MEIOS_DO_RESGATE : MEIOS_DO_BOMBEIRO;
		SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DAS_PERSIANAS ^ 0xCA1DL));
		Postura.Matriz mat = Postura.matriz(c);
		double fora = c.tipo().largura / 32.0 + 0.7;
		for (int k = 0; k < 2 * POR_LADO; k++) {
			double u = r.nextDouble();
			double qual = r.nextDouble();
			int forma = r.nextInt(3);
			int cor = r.nextInt(4);
			int rumo = r.nextInt(4);
			if (!m.base9().falta(k) || u >= CAIU) {
				continue;
			}
			double lado = k < POR_LADO ? -fora : fora;
			double[] w = mat.noMundo(lado, 0, meios[k % POR_LADO] / 16.0);
			int x = (int) Math.floor(c.x() + w[0]);
			int z = (int) Math.floor(c.z() + w[2]);
			Miudos2C.Coisa coisa = qual < 0.45 ? Miudos2C.Coisa.ROLO_DE_MANGUEIRA : qual < 0.80 ? Miudos2C.Coisa.CILINDRO_DE_AR : Miudos2C.Coisa.CONE;
			l.add(new Miudos2C.Miudo(x, (int) Math.floor(c.chao() + 1e-6), z, coisa, forma, cor, rumo));
		}
		return l;
	}

	// ============================================================================================== a frota e o auto-escada nos quartéis

	/** O que a 4C pôs num quartel (a frota nas baias vazias, o auto-escada da metrópole), sorteado uma vez e guardado. */
	static List<Item> doQuartel(Rodovias rodovias, Planta planta, Predio p) {
		if (p.tipo() != Predio.Tipo.BOMBEIROS || !RegraDa4C.ativa()) {
			return List.of();
		}
		if (GUARDADOS.size() > 2048) {
			GUARDADOS.clear();
		}
		List<Item> g = GUARDADOS.get(p.semente());
		if (g != null) {
			return g;
		}
		List<Item> novo = sortear(rodovias, planta, p);
		List<Item> antes = GUARDADOS.putIfAbsent(p.semente(), novo);
		return antes != null ? antes : novo;
	}

	/** Os veículos da 4C dos quartéis perto do retângulo (o meio a até o alcance da rua). */
	static List<Item> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		if (!RegraDa4C.ativa()) {
			return l;
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA + 4;
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BOMBEIROS || !p.encosta(x0, z0, x1, z1, a + 12)) {
					continue;
				}
				for (Item it : doQuartel(rodovias, planta, p)) {
					Carro c = it.carro();
					if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
						l.add(it);
					}
				}
			}
		}
		return l;
	}

	static List<Item> sortear(Rodovias rodovias, Planta planta, Predio p) {
		List<Item> l = new ArrayList<>();
		Frota.Cidade cidade = NoPatioDaDelegacia.cidadeDa(planta, p.semente());
		long sc = cidade != null ? cidade.semente() : p.semente();
		// a frota nas baias vazias (só nos quartéis com a cena das baias da 2C)
		NoQuartel.Quartel q = NoQuartel.doPredio(rodovias, planta, p);
		if (!q.baias().isEmpty()) {
			Volume v = rodovias.volume(p, planta.explosoes());
			Set<Long> ocupadas = new HashSet<>();
			for (Carro c : q.veiculos()) {
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					ocupadas.add(chave(cel.x(), cel.z()));
				}
			}
			for (NoQuartel.Baia b : q.baias()) {
				if (b.estado() != NoQuartel.EstadoDaBaia.VAZIA) {
					continue;
				}
				Retangulo ret = b.retangulo();
				SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_FROTA ^ (ret.x0() * 0x9E3779B97F4A7C15L + ret.z0())));
				if (r.nextDouble() >= FROTA_NA_BAIA) {
					continue;
				}
				double u = r.nextDouble();
				TipoDeCarro[] ordem = u < 0.35 ? new TipoDeCarro[] {TipoDeCarro.AUTO_RESGATE, TipoDeCarro.PICAPE_DE_COMANDO}
						: u < 0.60 ? new TipoDeCarro[] {TipoDeCarro.CAMINHAO_TANQUE, TipoDeCarro.PICAPE_DE_COMANDO}
								: new TipoDeCarro[] {TipoDeCarro.PICAPE_DE_COMANDO};
				long sv = r.nextLong();
				for (TipoDeCarro t : ordem) {
					Item it = naBaia(p, v, ret, t, sv, sc, ocupadas);
					if (it != null) {
						l.add(it);
						break;
					}
				}
			}
		}
		// o auto-escada no meio-fio da fachada, nos quartéis da metrópole
		List<Carro> naFrente = new ArrayList<>();
		if (cidade != null && cidade.metropole()) {
			Item escada = escadaNaFachada(rodovias, p, sc);
			if (escada != null) {
				l.add(escada);
				naFrente.add(escada.carro());
			}
		}
		// a frota no meio-fio da fachada (FROTA_NA_FRENTE dos quartéis sem o caminhão de antes ali): o auto-resgate, o auto-tanque ou a picape
		SplittableRandom rf = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_FROTA ^ 0xF4E7EL));
		double uf = rf.nextDouble();
		double qual = rf.nextDouble();
		long sf = rf.nextLong();
		boolean comBombeiro = NaFrente.doPredio(rodovias, p).stream().anyMatch(c -> c.tipo() == TipoDeCarro.BOMBEIRO);
		if (!comBombeiro && uf < FROTA_NA_FRENTE) {
			TipoDeCarro t = qual < 0.35 ? TipoDeCarro.AUTO_RESGATE : qual < 0.65 ? TipoDeCarro.CAMINHAO_TANQUE : TipoDeCarro.PICAPE_DE_COMANDO;
			SplittableRandom q2 = new SplittableRandom(Povoados.mistura(sf));
			Carro molde = frota(t, 0, 0, 0, 0, sc, q2);
			Carro c = naFachada(rodovias, p, molde, (q2.nextDouble() - 0.5) * 4, naFrente);
			if (c != null) {
				if (t == TipoDeCarro.AUTO_RESGATE && q2.nextDouble() < PERSIANAS) {
					Object[] pa = persianasAbertas(c, q2);
					l.add(new Item((Carro) pa[0], (Mecanismo) pa[1], "na_frente_aberto"));
				} else {
					l.add(new Item(c, Mecanismo.REPOUSO, "na_frente"));
				}
			}
		}
		return List.copyOf(l);
	}

	/**
	 * O veículo no meio-fio da rua da fachada do quartel (o lugar do NaFrente: o meio da fachada, com o desvio, ou mais adiante), sem encostar nos
	 * carros da rua, no mobiliário, nos bloqueios, no veículo de antes da frente nem nos 'mais'; null se nada serve. O molde dá a pintura e os
	 * acessórios.
	 */
	static Carro naFachada(Rodovias rodovias, Predio p, Carro molde, double desvio, List<Carro> mais) {
		TipoDeCarro tipo = molde.tipo();
		int[] m = NaFrente.fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12)) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (q == null || Math.abs(q.lado()) > 12 || q.estacao() < 9 || q.estacao() > t.comprimento() - 9) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return null;
		}
		Via via = rua.via();
		int ladoDoPredio = pos.lado() >= 0 ? 1 : -1;
		double lado = ladoDoPredio * (via == Via.AVENIDA ? Math.min(4.4, via.meiaPista - tipo.largura / 32.0 - 0.1)
				: Math.min(1.55, via.meiaPista - tipo.largura / 32.0 + 0.05));
		Frota.Cidade fc = Frota.cidade(rodovias, rua);
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA : fc != null && fc.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		Frota.Sorteio so = new Frota.Sorteio(molde.cor(), molde.cor2(), molde.ferrugem(), molde.vidro(), 0, -1, -1, molde.extras(), false, 0,
				molde.semente());
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, rua));
		outros.addAll(NaFrente.doPredio(rodovias, p));
		outros.addAll(mais);
		Sinalizacao s = rodovias.sinalizacaoDe(rua);
		List<double[]> reservas = new ArrayList<>(s != null ? s.reservas(rua) : List.of());
		reservas.addAll(rodovias.reservasDosBloqueios(rua));
		int meiaFachada = (m[2] != 0 ? p.z1() - p.z0() : p.x1() - p.x0()) / 2;
		for (double passo : new double[] {0, 7, -7, 13, -13}) {
			if (Math.abs(desvio + passo) > Math.max(0, meiaFachada + 4)) {
				continue;
			}
			Carro c = Frota.naPista(rua, rodovias.greide(), rodovias.desgaste(), so, tipo, pos.estacao() + desvio + passo, lado, ladoDoPredio, lugar, fc);
			if (c == null || !c.deRodas() || Frota.encosta(c, rua, reservas) || NaFrente.encostaEmAlgum(c, outros)) {
				continue;
			}
			// a pintura e os acessórios do molde (a pista pinta pelo tipo: a frota é dos bombeiros da cidade)
			return c.comPintura(molde.cor(), molde.cor2(), molde.extras());
		}
		return null;
	}

	/** Um veículo da frota dentro da baia (de frente para o portão, a ponta a 0,4 dele), se cabe: o desenho do NoQuartel.naBaia. */
	static Item naBaia(Predio p, Volume v, Retangulo b, TipoDeCarro t, long semente, long cidade, Set<Long> ocupadas) {
		double[] f = NoQuartel.paraAFrente(p);
		double cx = (b.x0() + b.x1() + 1) / 2.0;
		double cz = (b.z0() + b.z1() + 1) / 2.0;
		double fundo = f[0] != 0 ? b.x1() - b.x0() + 1 : b.z1() - b.z0() + 1;
		double comp = t.comprimento / 16.0;
		if (comp + 0.4 > fundo) {
			return null;
		}
		double portaoX = f[0] > 0 ? b.x1() + 1 : f[0] < 0 ? b.x0() : cx;
		double portaoZ = f[1] > 0 ? b.z1() + 1 : f[1] < 0 ? b.z0() : cz;
		double meio = comp / 2 + 0.4;
		double x = f[0] != 0 ? portaoX - f[0] * meio : cx;
		double z = f[1] != 0 ? portaoZ - f[1] * meio : cz;
		float rumo = Trens.rumo(f[0], f[1]);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ t.ordinal()));
		Carro c = frota(t, x, z, p.piso() + 1, rumo, cidade, q);
		if (!NoQuartel.cabe(c, p, v, ocupadas)) {
			return null;
		}
		Mecanismo m = Mecanismo.REPOUSO;
		String cena = "na_baia";
		if (t == TipoDeCarro.AUTO_RESGATE && q.nextDouble() < PERSIANAS) {
			Object[] pa = persianasAbertas(c, q);
			c = (Carro) pa[0];
			m = (Mecanismo) pa[1];
			cena = "na_baia_aberto";
		}
		return new Item(c, m, cena);
	}

	/**
	 * O veículo da frota pintado e equipado (a pintura da cidade; os acessórios pelo sorteio dele): o auto-resgate (os espelhos, o giroflex em
	 * 80%, o holofote em 50%, a carga), o auto-tanque (o caminhão-tanque com as chamas, a faixa da cor da cidade, o giroflex em 80% e o carretel em
	 * 70%), a picape de comando (o giroflex em 85%, a caixa na caçamba em 50%, o santo antônio em 50%) e o auto-escada (o cesto em 75%, o giroflex
	 * em 80%). A ferrugem de serviço e o vidro trincado, de rodas.
	 */
	static Carro frota(TipoDeCarro t, double x, double z, double chao, float rumo, long cidade, SplittableRandom q) {
		Pinturas.Pintura p = Pinturas.bombeiros(cidade, q);
		int cor = p.cor();
		int cor2 = p.cor2();
		int e = 0;
		switch (t) {
			case AUTO_RESGATE -> {
				e |= q.nextDouble() < 0.8 ? t.bit("espelhos") : 0;
				e |= q.nextDouble() < 0.8 ? t.bit("giroflex") : 0;
				e |= q.nextDouble() < 0.5 ? t.bit("holofote") : 0;
				e |= q.nextDouble() < CHEIO ? t.bit("persianas_carga") : 0;
			}
			case CAMINHAO_TANQUE -> {
				cor2 = cor;
				e |= t.bit("socorro_chama_e") | t.bit("socorro_chama_d");
				e |= p.cor2() == 0xC8A640 ? t.bit("socorro_faixa_amarela") : t.bit("socorro_faixa_branca");
				e |= q.nextDouble() < 0.8 ? t.bit("socorro_giroflex") : 0;
				e |= q.nextDouble() < 0.7 ? t.bit("socorro_carretel") : 0;
				e |= q.nextDouble() < 0.8 ? t.bit("espelhos") : 0;
			}
			case PICAPE_DE_COMANDO -> {
				e |= q.nextDouble() < 0.85 ? t.bit("giroflex") : 0;
				e |= q.nextDouble() < 0.5 ? t.bit("caixa") : 0;
				e |= q.nextDouble() < 0.5 ? t.bit("santo_antonio") : 0;
			}
			case AUTO_ESCADA -> {
				e |= q.nextDouble() < 0.75 ? t.bit("cesto") : 0;
				e |= q.nextDouble() < 0.8 ? t.bit("giroflex") : 0;
			}
			default -> {
			}
		}
		int ferrugem = Pinturas.ferrugemDeServico(q);
		int vidro = q.nextDouble() < 0.6 ? 1 : 0;
		return new Carro(t, x, z, chao, rumo, 0, 0, Postura.Apoio.CHAO, cor, cor2, ferrugem, vidro, 0, -1, -1, 0, e, 0, q.nextLong());
	}

	/** O auto-escada no meio-fio da fachada do quartel da metrópole (ESCADA_NA_METROPOLE), na pose sorteada; null se não tem ou não coube. */
	static Item escadaNaFachada(Rodovias rodovias, Predio p, long cidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_ESCADA));
		if (r.nextDouble() >= ESCADA_NA_METROPOLE) {
			return null;
		}
		double pose = r.nextDouble();
		double desvio = (r.nextDouble() - 0.5) * 3;
		long sv = r.nextLong();
		TipoDeCarro tipo = TipoDeCarro.AUTO_ESCADA;
		int[] m = NaFrente.fachada(p);
		List<Trecho> trechos = rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : trechos) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (q == null || Math.abs(q.lado()) > 12 || q.estacao() < 9 || q.estacao() > t.comprimento() - 9) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return null;
		}
		Via via = rua.via();
		int ladoDoPredio = pos.lado() >= 0 ? 1 : -1;
		double lado = ladoDoPredio * (via == Via.AVENIDA ? Math.min(4.4, via.meiaPista - tipo.largura / 32.0 - 0.1)
				: Math.min(1.55, via.meiaPista - tipo.largura / 32.0 + 0.05));
		Frota.Cidade fc = Frota.cidade(rodovias, rua);
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA : Mistura.Lugar.RUA_METROPOLE;
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sv));
		Carro molde = frota(tipo, 0, 0, 0, 0, cidade, q);
		Frota.Sorteio so = new Frota.Sorteio(molde.cor(), molde.cor2(), molde.ferrugem(), molde.vidro(), 0, -1, -1, molde.extras(), false, 0,
				molde.semente());
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, rua));
		outros.addAll(NaFrente.doPredio(rodovias, p));
		Sinalizacao s = rodovias.sinalizacaoDe(rua);
		List<double[]> reservas = new ArrayList<>(s != null ? s.reservas(rua) : List.of());
		reservas.addAll(rodovias.reservasDosBloqueios(rua));
		int meiaFachada = (m[2] != 0 ? p.z1() - p.z0() : p.x1() - p.x0()) / 2;
		for (double passo : new double[] {0, 7, -7, 13, -13}) {
			if (Math.abs(desvio + passo) > Math.max(0, meiaFachada + 4)) {
				continue;
			}
			Carro c = Frota.naPista(rua, rodovias.greide(), rodovias.desgaste(), so, tipo, pos.estacao() + desvio + passo, lado, ladoDoPredio, lugar,
					fc);
			if (c == null || !c.deRodas() || Frota.encosta(c, rua, reservas) || NaFrente.encostaEmAlgum(c, outros)) {
				continue;
			}
			// a pintura e os acessórios do molde (a pista pinta pelo tipo: o auto-escada é dos bombeiros da cidade)
			return poseDaEscada(c.comPintura(molde.cor(), molde.cor2(), molde.extras()), p, m, pose, q);
		}
		return null;
	}

	/**
	 * A pose do auto-escada: RECOLHIDA (as sapatas em 30%), ERGUIDA de treino (a casa para a rua, 60 a 75 graus, o meio da extensão), ATÉ A
	 * JANELA (a casa para a fachada: a lança e a extensão que levam o cesto a meio bloco da fachada, na altura de um andar sorteado) ou ERGUIDA E
	 * TORTA (o último lance dobrado 35 graus, pendurado). A erguida pede as sapatas baixadas; o cesto fica de nível (a junta do cesto desfaz a
	 * lança).
	 */
	static Item poseDaEscada(Carro c, Predio p, int[] m, double pose, SplittableRandom q) {
		TipoDeCarro t = c.tipo();
		int sapatas = t.bit("sapatas_baixadas");
		if (pose < 0.55) {
			Carro n = q.nextDouble() < 0.3 ? c.comPintura(c.cor(), c.cor2(), c.extras() | sapatas) : c;
			return new Item(n, Mecanismo.REPOUSO, "recolhida");
		}
		Carro n = c.comPintura(c.cor(), c.cor2(), c.extras() | sapatas);
		// o lado do prédio no modelo: a direção +x do modelo no mundo contra a normal da fachada (para fora do prédio)
		Postura.Matriz mat = Postura.matriz(n);
		double[] o = mat.noMundo(0, 0, 0);
		double[] dx = mat.noMundo(1, 0, 0);
		double ladoX = (dx[0] - o[0]) * -m[2] + (dx[2] - o[2]) * -m[3];
		float paraOPredio = ladoX > 0 ? 90 : -90;
		if (pose < 0.75) {
			// de treino: virada para a rua (o lado de fora), de pé
			float lanca = (float) (60 + q.nextDouble() * 15);
			return new Item(n, Mecanismo.daBase9(new Mecanismo.Base9(-paraOPredio * (float) (0.6 + q.nextDouble() * 0.4), lanca, 0, -lanca, 0, 0, 0, 0,
					(float) (90 + q.nextDouble() * 120))), "erguida");
		}
		if (pose < 0.85) {
			// até a janela: a distância do pé da escada até a fachada e a altura do andar
			double distancia = Math.abs((c.x() - (m[0] + 0.5)) * m[2] + (c.z() - (m[1] + 0.5)) * m[3]) + 0.5;
			double horizontal = Math.max(1.0, distancia - 0.5 - 6 / 16.0) * 16;
			int andares = Math.max(2, p.andares());
			int andar = 1 + q.nextInt(Math.max(1, Math.min(7, andares - 1)));
			double alto = (andar * 4.0 + 1.2) * 16 - 46;
			double comprimento = Math.hypot(horizontal, alto);
			float lanca = (float) Math.toDegrees(Math.atan2(alto, horizontal));
			float extensao = (float) Math.max(0, Math.min(Mecanismo.Base9.EXTENSAO_MAXIMA, comprimento - 130));
			return new Item(n, Mecanismo.daBase9(new Mecanismo.Base9(paraOPredio, lanca, 0, -lanca, 0, 0, 0, 0, extensao)), "ate_a_janela");
		}
		// erguida e torta: a lança de pé, o último lance pendurado
		float lanca = (float) (45 + q.nextDouble() * 20);
		return new Item(n, Mecanismo.daBase9(new Mecanismo.Base9(paraOPredio * (float) q.nextDouble(), lanca, -35, -lanca + 35, 0, 0, 0, 0,
				(float) (60 + q.nextDouble() * 90))), "torta");
	}

	// ============================================================================================== o resgate na rodovia

	/**
	 * O caminhão do resgate na rodovia (o da 2C) que vira o AUTO-RESGATE (RESGATE_NA_RODOVIA deles): a mesma faixa e a mesma frente (recuado o
	 * que ele é mais comprido), a pintura da cidade, as persianas abertas em 70%. Null: fica o de antes.
	 */
	static Item doResgate(Rodovias rodovias, Carro bombeiro) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(bombeiro.semente() ^ SAL_DO_RESGATE));
		if (bombeiro.tipo() != TipoDeCarro.BOMBEIRO || r.nextDouble() >= RESGATE_NA_RODOVIA) {
			return null;
		}
		TipoDeCarro t = TipoDeCarro.AUTO_RESGATE;
		double recuo = (t.comprimento - bombeiro.tipo().comprimento) / 32.0;
		double yaw = Math.toRadians(bombeiro.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		Carro molde = frota(t, bombeiro.x() - fx * recuo, bombeiro.z() - fz * recuo, bombeiro.chao(), bombeiro.rumo(), bombeiro.cor() ^ 0xB0B0L, r);
		// a cor da cidade do caminhão de antes (o mesmo vermelho) e a faixa dele; a semente dele (a troca no lugar: a prova do limite o acha)
		Carro c = new Carro(t, molde.x(), molde.z(), molde.chao(), molde.rumo(), bombeiro.inclinacao(), 0, Postura.Apoio.CHAO, bombeiro.cor(),
				bombeiro.cor2(), bombeiro.ferrugem(), bombeiro.vidro(), 0, -1, -1, 0, molde.extras(), 0, bombeiro.semente());
		if (r.nextDouble() < 0.7) {
			Object[] pa = persianasAbertas(c, r);
			return new Item((Carro) pa[0], (Mecanismo) pa[1], "no_resgate_aberto");
		}
		return new Item(c, Mecanismo.REPOUSO, "no_resgate");
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}
}
