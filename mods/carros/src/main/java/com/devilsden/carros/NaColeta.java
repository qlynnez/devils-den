package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O CAMINHÃO DE LIXO NAS RUAS (a atualização de variação, a frente 1V, 17/10/2026; o pedido do dono de 16/10/2026, item 2: "o caminhão de lixo";
 * o plano da variação, §5.2 D; o estudo dos veículos, §5). O caminhão é um SERVIÇO, não uma raridade: por cidade, λ = metros de rua / 50 km
 * (a metrópole de raio 460, ~26 km de rua: 0,52; a vila: 0,10; até o conserto das raras, 17/10/2026, 1 por 20 km), no máximo MAXIMO; parado no MEIO-FIO de uma rua de COMÉRCIO (a frente de uma
 * loja, de uma farmácia, de uma conveniência, de um mercado, de um banco, de uma oficina ou de uma feira: a fachada, como o NaFrente; desde a
 * costura da integração da onda 1, 17/10/2026, primeiro os prédios com uma CAÇAMBA do PontosDeColeta junto da fachada: o caminhão junto da
 * caçamba, o "junto de uma caçamba" do plano); nunca encostado num carro da Frota, no
 * mobiliário, no veículo da frente do prédio (o dele e o dos vizinhos), nas pontas do trecho nem num ponto de coleta (PontosDeColeta). As cenas: a tampa fechada (50%), levantada com os sacos caídos atrás (35%: a mancha LIXO da
 * Carga, que a decoração enche) e batido ou virado (15%). A pintura é a da coleta da cidade (Pinturas.daColeta): os caminhões de uma cidade
 * combinam. Conta pura, guardada por cidade (a semente dela, o sal SAL): os dois chunks concordam. Proposta do agente.
 */
public final class NaColeta {
	/** O sal do caminhão de lixo (o plano, §9.4). */
	public static final long SAL = 0xCA77_0042L;
	/**
	 * Os caminhões por cidade: λ da metrópole de raio 460 (a área de rua cresce com o raio ao quadrado) e da vila; o máximo por cidade.
	 * ⛑ 17/10/2026 (o conserto das raras da autoauditoria 2A; o pedido do dono, item 8): de 1 por 20 km de rua (1,3 e 0,25) para 1 por 50 km
	 * (0,52 e 0,10); a caminhada de 10 km do VariedadeTest cheio dava 1,08, acima do teto de 0,8. Os de antes ficam na regra de antes
	 * (Variacoes.naRegraDeAntes): com o mesmo sorteio, o λ menor dá n menor ou igual, e os caminhões da cidade são os primeiros de antes.
	 */
	static final double POR_METROPOLE = 0.52;
	static final double RAIO_DE_REFERENCIA = 460;
	static final double POR_VILA = 0.10;
	static final double POR_METROPOLE_DE_ANTES = 1.3;
	static final double POR_VILA_DE_ANTES = 0.25;
	static final int MAXIMO = 3;
	/** As cenas: a tampa fechada e a levantada; o resto, batido ou virado. */
	static final double TAMPA_FECHADA = 0.5;
	static final double TAMPA_LEVANTADA = 0.35;
	/** Do batido ou virado, o virado (de lado). */
	static final double VIRADO = 0.35;
	/** Os prédios de comércio (a rua onde o caminhão para). */
	static final Set<Predio.Tipo> COMERCIO = Set.of(Predio.Tipo.LOJA, Predio.Tipo.FARMACIA, Predio.Tipo.CONVENIENCIA, Predio.Tipo.MERCADO,
			Predio.Tipo.BANCO, Predio.Tipo.OFICINA, Predio.Tipo.FEIRA);
	/** Até onde (blocos) do meio do caminhão uma célula dele vai (o alcance dele, 136 x 40 px). */
	static final int ALCANCE = (int) Math.ceil(Math.hypot(68, 26) / 16.0) + 1;
	/** Até onde (blocos, em x e em z) do meio da fachada uma caçamba conta como "junto" do prédio (a costura da I1; proposta do agente). */
	static final int JUNTO = 12;
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();

	private NaColeta() {
	}

	/** Esquece os caminhões guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os caminhões de lixo cujo meio fica no retângulo (alargado do alcance deles), das cidades que encostam nele. */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> perto = new ArrayList<>();
		int a = ALCANCE;
		for (Povoado p : rodovias.povoados().nosPerto((x0 + x1) / 2, (z0 + z1) / 2, 1)) {
			double dx = Math.max(0, Math.max(x0 - p.x(), p.x() - x1));
			double dz = Math.max(0, Math.max(z0 - p.z(), p.z() - z1));
			if (Math.hypot(dx, dz) > p.raio() + 60 + a) {
				continue;
			}
			for (Carro c : daCidade(rodovias, p)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					perto.add(c);
				}
			}
		}
		return perto;
	}

	/** Os caminhões de lixo de uma cidade (a vila ou a metrópole), sorteados uma vez e guardados. */
	public static List<Carro> daCidade(Rodovias rodovias, Povoado cidade) {
		if (cidade.tipo() != Povoados.Tipo.VILA && cidade.tipo() != Povoados.Tipo.METROPOLE) {
			return List.of();
		}
		if (GUARDADOS.size() > 2048) {
			GUARDADOS.clear();
		}
		List<Carro> guardados = GUARDADOS.get(cidade.semente());
		if (guardados != null) {
			return guardados;
		}
		List<Carro> novos = sortear(rodovias, cidade);
		GUARDADOS.put(cidade.semente(), novos);
		return novos;
	}

	/**
	 * Quantos caminhões a cidade tem (o sorteio de Poisson com o λ dela, no máximo MAXIMO). O λ é pela área: o da metrópole pelo raio do
	 * disco ao quadrado; o da vila, desde a J2 (26/11/2026: os povoados 30% maiores na área), vezes a escala da área do disco maior (a conta
	 * "metros de rua ÷ 50 km": a rua cresce com a área). No mundo de antes, a escala é 1 e o λ é o de antes.
	 */
	static int quantos(Povoado cidade, SplittableRandom r) {
		boolean antes = Variacoes.deAntes();
		double lambda = cidade.tipo() == Povoados.Tipo.METROPOLE ? (antes ? POR_METROPOLE_DE_ANTES : POR_METROPOLE) * Math.pow(cidade.raio() / RAIO_DE_REFERENCIA, 2)
				: (antes ? POR_VILA_DE_ANTES : POR_VILA) * cidade.escalaDaArea();
		double limite = Math.exp(-lambda);
		double p = r.nextDouble();
		int n = 0;
		while (p > limite && n < MAXIMO) {
			n++;
			p *= r.nextDouble();
		}
		return n;
	}

	private static List<Carro> sortear(Rodovias rodovias, Povoado cidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(cidade.semente() ^ SAL));
		int n = quantos(cidade, r);
		if (n == 0) {
			return List.of();
		}
		Planta planta = cidade.tipo() == Povoados.Tipo.METROPOLE ? rodovias.plantaDaMetropole(cidade) : rodovias.planta(cidade);
		// os prédios de comércio, numa ordem sorteada (a chave de cada um pela semente dele)
		List<Predio> comercio = new ArrayList<>();
		for (Predio p : planta.predios()) {
			if (COMERCIO.contains(p.tipo())) {
				comercio.add(p);
			}
		}
		comercio.sort(Comparator.comparingLong(p -> Povoados.mistura(p.semente() ^ SAL)));
		// ⛑ 17/10/2026 (a costura da integração da onda 1; o plano da variação §5.5, "o caminhão junto das caçambas"): os prédios com uma caçamba
		// junto da fachada vêm primeiro, na mesma ordem sorteada (o sort é estável); a cidade sem caçamba fica com a ordem de antes
		List<PontosDeColeta.Ponto> cacambas = new ArrayList<>();
		for (PontosDeColeta.Ponto q : PontosDeColeta.plano(rodovias, cidade).pontos()) {
			if (q.tipo() == PontosDeColeta.Tipo.CACAMBA) {
				cacambas.add(q);
			}
		}
		comercio.sort(Comparator.comparingInt(p -> juntoDeUmaCacamba(p, cacambas) ? 0 : 1));
		List<Carro> caminhoes = new ArrayList<>();
		for (Predio p : comercio) {
			if (caminhoes.size() >= n) {
				break;
			}
			Carro c = naFrente(rodovias, cidade, p, caminhoes, daFrenteDosVizinhos(rodovias, planta, p));
			if (c != null) {
				caminhoes.add(c);
			}
		}
		return List.copyOf(caminhoes);
	}

	/**
	 * O caminhão no meio-fio da rua da fachada do prédio (a mais perto e paralela, como o NaFrente), no meio da fachada ou 6 e 12 blocos para um
	 * lado ou o outro, longe das pontas do trecho (margem); o primeiro lugar que não encosta no mobiliário, nos carros da rua, no veículo da frente
	 * do prédio nem no dos vizinhos ('dosVizinhos': daFrenteDosVizinhos), noutro caminhão nem num ponto de coleta; null se nenhum serve.
	 */
	static Carro naFrente(Rodovias rodovias, Povoado cidade, Predio p, List<Carro> outrosCaminhoes, List<Carro> dosVizinhos) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ 0x7E1L));
		double uCena = r.nextDouble();
		double uVirado = r.nextDouble();
		double desvio = (r.nextDouble() - 0.5) * 3;
		Frota.Sorteio sorteio = Frota.sorteio(r, 0, false);
		int[] m = NaFrente.fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12)) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (!t.rua() || q == null || Math.abs(q.lado()) > 12 || q.estacao() < 10 || q.estacao() > t.comprimento() - 10) {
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
		TipoDeCarro tipo = TipoDeCarro.CAMINHAO_DE_LIXO;
		Via via = rua.via();
		int ladoDoPredio = pos.lado() >= 0 ? 1 : -1;
		double lado = ladoDoPredio * (via == Via.AVENIDA ? Math.min(4.4, via.meiaPista - tipo.largura / 32.0 - 0.1)
				: Math.min(1.55, via.meiaPista - tipo.largura / 32.0 + 0.05));
		// as rodas e as portas do parado: com as rodas (o caminhão de serviço), a tampa pela cena
		int aberta = uCena >= TAMPA_FECHADA && uCena < TAMPA_FECHADA + TAMPA_LEVANTADA ? 2 : -1;
		sorteio = new Frota.Sorteio(sorteio.cor(), sorteio.cor2(), sorteio.ferrugem(), sorteio.vidro(), 0, aberta, -1, 0, false, sorteio.giro(),
				sorteio.semente());
		Frota.Cidade daRua = Frota.cidade(rodovias, rua);
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA : cidade.tipo() == Povoados.Tipo.METROPOLE ? Mistura.Lugar.RUA_METROPOLE
				: Mistura.Lugar.RUA_VILA;
		Sinalizacao s = rodovias.sinalizacaoDe(rua);
		List<double[]> reservas = new ArrayList<>(s != null ? s.reservas(rua) : List.of());
		reservas.addAll(rodovias.reservasDosBloqueios(rua));
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, rua));
		outros.addAll(NaFrente.doPredio(rodovias, p));
		outros.addAll(dosVizinhos);
		outros.addAll(outrosCaminhoes);
		int meiaFachada = (m[2] != 0 ? p.z1() - p.z0() : p.x1() - p.x0()) / 2;
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ SAL));
		Pinturas.Pintura pintura = Pinturas.daColeta(cidade.semente(), q);
		int extras = acessorios(tipo, q, aberta == 2);
		boolean batido = uCena >= TAMPA_FECHADA + TAMPA_LEVANTADA;
		// o caminhão inteiro longe das pontas do trecho (⛑ 17/10/2026, a revisão da 1V: o passo para trás da fachada perto da esquina punha a traseira
		// no cruzamento, onde ninguém confere os carros da outra rua)
		double meio = tipo.comprimento / 32.0;
		double de = margem(rua.a()) + meio;
		double ate = rua.comprimento() - margem(rua.b()) - meio;
		for (double passo : new double[] {0, 6, -6, 12, -12}) {
			if (Math.abs(desvio + passo) > Math.max(2, meiaFachada + 2)) {
				continue;
			}
			double estacao = pos.estacao() + desvio + passo;
			if (estacao < de || estacao > ate) {
				continue;
			}
			Carro c = Frota.naPista(rua, rodovias.greide(), rodovias.desgaste(), sorteio, tipo, estacao, lado, ladoDoPredio, lugar, daRua);
			if (c == null) {
				continue;
			}
			c = c.comPintura(pintura.cor(), pintura.cor2(), extras);
			if (batido) {
				c = batido(c, rua, rodovias, uVirado < VIRADO);
			}
			if (!Frota.encosta(c, rua, reservas) && !NaFrente.encostaEmAlgum(c, outros) && !naColeta(c, rodovias)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * Os veículos da FRENTE DOS PRÉDIOS VIZINHOS (o NaFrente: a viatura da delegacia, a van da loja, o carro da oficina), das fachadas a até 48
	 * blocos da deste: o caminhão no passo de 6 ou 12 blocos chega na frente do vizinho (⛑ 17/10/2026, a revisão da 1V: só o do próprio prédio
	 * era conferido, e o caminhão podia entrar no carro do vizinho).
	 */
	static List<Carro> daFrenteDosVizinhos(Rodovias rodovias, Planta planta, Predio p) {
		int[] m = NaFrente.fachada(p);
		List<Carro> saida = new ArrayList<>();
		for (Predio q : planta.predios()) {
			if (q == p || !NaFrente.temCarros(q.tipo())) {
				continue;
			}
			int[] f = NaFrente.fachada(q);
			if (Math.abs(f[0] - m[0]) + Math.abs(f[1] - m[1]) <= 48) {
				saida.addAll(NaFrente.doPredio(rodovias, q));
			}
		}
		return saida;
	}

	/**
	 * A margem (blocos) do trecho na ponta do nó, a mesma do Frota.margem das ruas: a praça da metrópole e a da vila, e o cruzamento (9). O meio do
	 * caminhão fica a mais que isto e meio comprimento dele da ponta.
	 */
	static double margem(Povoado no) {
		return switch (no.tipo()) {
			case METROPOLE -> PlantaDaMetropole.PRACA * Math.sqrt(2) + 4;
			case VILA -> PlantaDaVila.PRACA * Math.sqrt(2) + 4;
			default -> 9;
		};
	}

	/**
	 * Os acessórios do caminhão (o lugar sorteia: a chance da ficha é 0): os espelhos, o giroflex, o quebra-sol, o basculador e os sacos na boca
	 * de carga (15%, só com a tampa abaixada: ⛑ 17/10/2026, a revisão da 1V; a boca sobe com a tampa, e os sacos da tampa levantada são os que
	 * caíram atrás, a mancha LIXO da Carga que a decoração enche).
	 */
	static int acessorios(TipoDeCarro t, SplittableRandom q, boolean tampaLevantada) {
		int e = 0;
		e |= q.nextDouble() < 0.8 ? t.bit("espelhos") : 0;
		e |= q.nextDouble() < 0.7 ? t.bit("giroflex") : 0;
		e |= q.nextDouble() < 0.3 ? t.bit("quebra_sol") : 0;
		e |= q.nextDouble() < 0.6 ? t.bit("basculador") : 0;
		double us = q.nextDouble();
		e |= !tampaLevantada && us < 0.15 ? t.bit("sacos") : 0;
		return e;
	}

	/** O caminhão batido (a frente reta amassada: a parede) ou virado de lado (assentado na pista). */
	private static Carro batido(Carro c, Trecho rua, Rodovias rodovias, boolean virado) {
		int a = c.tipo().filtrar(Amassado.com(c.amassado(), Amassado.Zona.FRENTE, Amassado.PAREDE));
		Carro b = c.comEstado(c.vidro() == 0 ? 1 : c.vidro(), -1, -1, a);
		if (!virado) {
			return b;
		}
		float rolagem = (c.semente() & 1) == 0 ? 90 : -90;
		return Frota.assentarNaPista(b.comAngulos(0, rolagem), rua, rodovias.greide(), rodovias.desgaste());
	}

	/** Alguma caçamba fica a até JUNTO (em x e em z) do meio da fachada do prédio? */
	static boolean juntoDeUmaCacamba(Predio p, List<PontosDeColeta.Ponto> cacambas) {
		int[] m = NaFrente.fachada(p);
		for (PontosDeColeta.Ponto q : cacambas) {
			if (Math.abs(q.x() - m[0]) <= JUNTO && Math.abs(q.z() - m[1]) <= JUNTO) {
				return true;
			}
		}
		return false;
	}

	/** O caminhão encosta (alguma coluna dele) num ponto de coleta (a lixeira ou a caçamba da frente do lixo)? */
	static boolean naColeta(Carro c, Rodovias rodovias) {
		List<PontosDeColeta.Ponto> pontos = PontosDeColeta.perto(rodovias, (int) Math.floor(c.x()) - ALCANCE, (int) Math.floor(c.z()) - ALCANCE,
				(int) Math.floor(c.x()) + ALCANCE, (int) Math.floor(c.z()) + ALCANCE);
		return !pontos.isEmpty() && Estacionar.encostaNaColeta(c, colunas(pontos));
	}

	/** As colunas ocupadas pelos pontos de coleta (a lixeira, a sua; a caçamba, a sua e a do lado para onde ela olha). */
	static Set<Long> colunas(List<PontosDeColeta.Ponto> pontos) {
		Set<Long> s = new HashSet<>();
		int[][] rumos = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		for (PontosDeColeta.Ponto p : pontos) {
			s.add(Estacionar.coluna(p.x(), p.z()));
			// a caçamba de entulho (a 3R, 31/10/2026: o gancho mínimo no Carros): as 6 células dela e o entulho da tombada
			if (p.tipo() == PontosDeColeta.Tipo.ENTULHO) {
				for (int[] c : PontosDeColeta.celulas(p)) {
					s.add(Estacionar.coluna(c[0], c[1]));
				}
			}
			if (p.tipo() == PontosDeColeta.Tipo.CACAMBA) {
				int[] d = rumos[Math.floorMod(p.rumo(), 4)];
				s.add(Estacionar.coluna(p.x() + d[0], p.z() + d[1]));
			}
		}
		return s;
	}
}
