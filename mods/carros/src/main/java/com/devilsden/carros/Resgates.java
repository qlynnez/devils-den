package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O RESGATE INTERROMPIDO NA RODOVIA (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.2, `carro_do_teto_cortado` e
 * `desencarcerador`, EM 39 e EM 26): a primeira cena da rodovia. O carro de rodas sozinho com a frente batida pesada (o hatch ou o sedã da Frota
 * de uma rodovia, os mesmos que o CarroPartido olha, e nunca um que parte) vira, em CHANCE deles, o CARRO DO TETO CORTADO
 * (HATCH_SEM_TETO, SEDA_SEM_TETO: o teto, as colunas e as portas tirados, o para-brisa dobrado no capô; na cor, na ferrugem, nas rodas e na frente
 * amassada dele), e em volta: o TETO jogado na frente dele, na faixa (PECA_TETO_DE_CARRO), uma ou duas PORTAS caídas (PECA_PORTA_DE_CARRO), o
 * DESENCARCERADOR no chão do lado (o alargador, o cortador ou o conjunto com a motobomba), 3 a 5 CONES das Ruínas e, em COM_O_CAMINHAO deles, o
 * caminhão de bombeiro ou a ambulância de caixa do resgate parado atrás. Proposta do agente: λ ≈ 0,07 por caminhada de 10 km (o teto da ficha,
 * 0,1). O sorteio é à parte (o SAL, pela semente do carro): a Frota não muda; o carro sai e entra a cena (a troca, como o CarroPartido).
 */
public final class Resgates {
	public static final long SAL = 0xCA77_0063L;
	static final double CHANCE = 0.06;
	static final double COM_O_CAMINHAO = 0.5;
	static final double TETO_VIRADO = 0.6;

	/** A cena de um resgate: o carro de antes (a semente), os veículos (o cortado, o teto, as portas, o caminhão) e os miúdos. */
	public record Cena(long carro, List<Carro> veiculos, List<Miudos2C.Miudo> miudos) {
	}

	/** A troca do chunk: os carros que saem e as cenas que entram. */
	public record Troca(Set<Long> saem, List<Carro> veiculos, List<Miudos2C.Miudo> miudos) {
	}

	private static final Map<Long, List<Cena>> GUARDADAS = new ConcurrentHashMap<>();

	private Resgates() {
	}

	static void esquecer() {
		GUARDADAS.clear();
	}

	/** O carro do teto cortado (o molde, sem lugar): a pintura e o estado do sorteio comum; 'rodas': 0 com os pneus, 2 sem (o de treino). */
	static Carro cortado(TipoDeCarro t, SplittableRandom q, Frota.Cidade cidade, long dono, int rodas) {
		Frota.Sorteio s = Frota.sorteio(q, 0, false).doTipo(t == TipoDeCarro.HATCH_SEM_TETO ? TipoDeCarro.HATCH : TipoDeCarro.SEDA, Mistura.Lugar.VAGA,
				cidade, dono);
		return new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, s.cor(), -1, Math.max(2, s.ferrugem()), 2, rodas, -1, -1, 0, 0, 0, s.semente());
	}

	/** O carro da Frota vira o resgate? (o hatch ou o sedã de rodas, sozinho, a frente batida pesada; nunca o que parte) */
	static boolean resgate(Carro c) {
		if (c.tipo() != TipoDeCarro.SEDA && c.tipo() != TipoDeCarro.HATCH || !c.deRodas() || c.fila() > 0 || CarroPartido.partido(c)) {
			return false;
		}
		int f = c.amassado(Amassado.Zona.FRENTE);
		if (f != Amassado.PAREDE && f != Amassado.QUINA_E && f != Amassado.QUINA_D && f != 7) {
			return false;
		}
		return (Povoados.mistura(c.semente() ^ SAL) >>> 11) * 0x1.0p-53 < CHANCE;
	}

	/** As cenas de resgate de uma rodovia (guardadas pelo trecho): uma por carro que vira resgate. */
	static List<Cena> daRodovia(Rodovias rodovias, Trecho t) {
		if (GUARDADAS.size() > 4096) {
			GUARDADAS.clear();
		}
		List<Cena> g = GUARDADAS.get(t.semente());
		if (g != null) {
			return g;
		}
		List<Carro> frota = Frota.daEstrada(rodovias, t);
		List<Cena> cenas = new ArrayList<>();
		for (Carro c : frota) {
			if (resgate(c)) {
				cenas.add(cena(rodovias, t, c, frota));
			}
		}
		List<Cena> novas = List.copyOf(cenas);
		List<Cena> antes = GUARDADAS.putIfAbsent(t.semente(), novas);
		return antes != null ? antes : novas;
	}

	/** A cena de um carro: o cortado no lugar dele e o que fica em volta (o que encostaria noutro carro da rodovia fica de fora). */
	static Cena cena(Rodovias rodovias, Trecho t, Carro c, List<Carro> frota) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL ^ 0x2E5C_A7EL));
		TipoDeCarro tipo = c.tipo() == TipoDeCarro.HATCH ? TipoDeCarro.HATCH_SEM_TETO : TipoDeCarro.SEDA_SEM_TETO;
		Carro cortado = new Carro(tipo, c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), 0, Postura.Apoio.CHAO, c.cor(), -1, c.ferrugem(), 2, c.rodas(), -1,
				-1, tipo.filtrar(c.amassado()), 0, 0, c.semente());
		List<Carro> veiculos = new ArrayList<>();
		veiculos.add(cortado);
		List<Carro> outros = new ArrayList<>(frota);
		outros.remove(c);
		outros.add(cortado);
		double yaw = Math.toRadians(c.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		// a direita do carro (o acostamento, na rodovia de mão dupla: o lado de fora do sentido dele)
		double dx = -fz;
		double dz = fx;
		boolean temCaminhao = r.nextDouble() < COM_O_CAMINHAO;
		boolean doBombeiro = r.nextDouble() < 0.6;
		boolean viradoTeto = r.nextDouble() < TETO_VIRADO;
		int portas = 1 + r.nextInt(2);
		int cones = 3 + r.nextInt(3);
		int forma = r.nextInt(3);
		int cor = r.nextInt(4);
		long st = r.nextLong();
		// o teto jogado NA FRENTE do carro, na faixa dele (a até meio bloco para um lado ou o outro), torto, virado em TETO_VIRADO. ⛑ 30/10/2026 (a
		// 4ª rodada de fotos): do lado direito, a 2,5 a 3,5 blocos do meio, ele caía fora do asfalto, na altura da pista, e sumia no chão do
		// acostamento
		double ld = r.nextDouble() - 0.5;
		double frente = c.tipo().comprimento / 32.0 + 1.4;
		Carro teto = new Carro(TipoDeCarro.PECA_TETO_DE_CARRO, c.x() + fx * frente + dx * ld, c.z() + fz * frente + dz * ld, c.chao(),
				(float) (c.rumo() + (r.nextDouble() - 0.5) * 60), 0, viradoTeto ? 180 : 0, Postura.Apoio.CHAO, c.cor(), -1, c.ferrugem(), 0, 0, -1, -1, 0,
				0, 0, st);
		porSeCabe(Frota.assentarNaPista(teto, t, rodovias.greide(), rodovias.desgaste()), veiculos, outros);
		// as portas caídas (de cara ou de costas), dos dois lados
		for (int k = 0; k < portas; k++) {
			double lado = k == 0 ? -1.8 : 1.6;
			double ao = (r.nextDouble() - 0.5) * 2;
			Carro porta = new Carro(TipoDeCarro.PECA_PORTA_DE_CARRO, c.x() + dx * lado + fx * ao, c.z() + dz * lado + fz * ao, c.chao(),
					(float) (c.rumo() + 90 + (r.nextDouble() - 0.5) * 50), 0, 0, Postura.Apoio.CHAO, c.cor(), -1, c.ferrugem(), 0, 0, -1, -1, 0, 0, 0,
					r.nextLong());
			porSeCabe(Frota.assentarNaPista(porta, t, rodovias.greide(), rodovias.desgaste()), veiculos, outros);
		}
		// o caminhão (ou a ambulância de caixa do resgate) parado atrás, na mesma faixa, a 1 bloco do carro
		if (temCaminhao) {
			TipoDeCarro tc = doBombeiro ? TipoDeCarro.BOMBEIRO : TipoDeCarro.AMBULANCIA_DE_CAIXA;
			Frota.Cidade cidade = Frota.cidade(rodovias, t);
			long sc = cidade != null ? cidade.semente() : t.semente();
			double atras = (tc.comprimento + c.tipo().comprimento) / 32.0 + 1.2;
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL ^ 0xCA41L));
			Carro caminhao;
			if (tc == TipoDeCarro.BOMBEIRO) {
				Pinturas.Pintura p = Pinturas.de(TipoDeCarro.BOMBEIRO, Mistura.Lugar.RODOVIA, sc, false, q);
				caminhao = new Carro(tc, c.x() - fx * atras, c.z() - fz * atras, c.chao(), c.rumo(), c.inclinacao(), 0, Postura.Apoio.CHAO, p.cor(), p.cor2(),
						2, 1, 0, -1, -1, 0, p.extras(), 0, q.nextLong());
			} else {
				Pinturas.Pintura p = Pinturas.ambulanciaDeCaixa(sc, true, q);
				int ex = tc.bit("folhas_abertas") | tc.bit("porta_lateral_aberta") | tc.bit("giroflex") | tc.bit("armario_1");
				caminhao = new Carro(tc, c.x() - fx * atras, c.z() - fz * atras, c.chao(), c.rumo(), c.inclinacao(), 0, Postura.Apoio.CHAO, p.cor(), p.cor2(),
						2, 1, 0, -1, -1, 0, ex, 0, q.nextLong());
			}
			porSeCabe(Frota.assentarNaPista(caminhao, t, rodovias.greide(), rodovias.desgaste()), veiculos, outros);
		}
		// os miúdos: o desencarcerador do lado esquerdo do carro (o motorista), os cones em volta. ⛑ 30/10/2026 (a 2ª revisão do integrador: o
		// desencarcerador do resgate nunca nascia no jogo): cada um só numa coluna que o mundo aceita, a de topo INTEIRO (chaoInteiro: a pista
		// que sobe em meia laje tem o topo em y + 0,5, e o miúdo não flutua nela; o acostamento e o chão de fora são de bloco inteiro), na célula
		// de cima dele; o desencarcerador no primeiro dos lugares em volta do carro que serve, o cone um pouco mais longe se o dele não serve
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		Greide greide = rodovias.greide();
		double[][] lugares = {{-1.8, 0.8}, {-1.8, -1.0}, {-2.6, 0}, {1.6, 1.2}, {2.4, 0.4}, {2.4, -1.2}, {-3.2, 1.0}, {3.2, 0}, {-3.6, -1.4}, {3.8, 1.6}};
		for (double[] la : lugares) {
			int bx = (int) Math.floor(c.x() + dx * la[0] + fx * la[1]);
			int bz = (int) Math.floor(c.z() + dz * la[0] + fz * la[1]);
			Integer y = chaoInteiro(t, greide, bx, bz);
			if (y == null) {
				continue;
			}
			Miudos2C.Miudo d = new Miudos2C.Miudo(bx, y, bz, Miudos2C.Coisa.DESENCARCERADOR, forma, cor, rumoDoBloco(c.rumo() + 90));
			if (!emAlgum(d, veiculos) && !emAlgum(d, frota)) {
				miudos.add(d);
				break;
			}
		}
		if (miudos.isEmpty()) {
			// nenhum dos lugares serve (a meia laje em volta toda): a coluna de topo inteiro mais perto do lado do motorista, a até 6 blocos dele
			int cx = (int) Math.floor(c.x() - dx * 1.8);
			int cz = (int) Math.floor(c.z() - dz * 1.8);
			Miudos2C.Miudo melhor = null;
			int menor = Integer.MAX_VALUE;
			for (int ox = -6; ox <= 6; ox++) {
				for (int oz = -6; oz <= 6; oz++) {
					Integer y = ox * ox + oz * oz < menor ? chaoInteiro(t, greide, cx + ox, cz + oz) : null;
					if (y == null) {
						continue;
					}
					Miudos2C.Miudo d = new Miudos2C.Miudo(cx + ox, y, cz + oz, Miudos2C.Coisa.DESENCARCERADOR, forma, cor, rumoDoBloco(c.rumo() + 90));
					if (!emAlgum(d, veiculos) && !emAlgum(d, frota)) {
						melhor = d;
						menor = ox * ox + oz * oz;
					}
				}
			}
			if (melhor != null) {
				miudos.add(melhor);
			}
		}
		for (int k = 0; k < cones; k++) {
			double ang = Math.toRadians(c.rumo() + 30 + k * (300.0 / cones));
			for (double dist : new double[] {3.5 + (k % 2) * 0.8, 4.6 + (k % 2) * 0.8}) {
				int x = (int) Math.floor(c.x() - Math.sin(ang) * dist);
				int z = (int) Math.floor(c.z() + Math.cos(ang) * dist);
				Integer y = chaoInteiro(t, greide, x, z);
				if (y != null) {
					miudos.add(new Miudos2C.Miudo(x, y, z, Miudos2C.Coisa.CONE, 0, 0, 0));
					break;
				}
			}
		}
		miudos.removeIf(m -> emAlgum(m, veiculos) || emAlgum(m, frota));
		return new Cena(c.semente(), List.copyOf(veiculos), List.copyOf(miudos));
	}

	/**
	 * A altura do miúdo na coluna (bx, bz) da rodovia: a célula de cima do topo, se o topo do que apoia ali é INTEIRO (Frota.apoio: a pista, o
	 * acostamento, o barranco); null na meia laje (o topo em y + 0,5: o miúdo flutuaria, o mundo não o põe) e onde nada apoia.
	 */
	static Integer chaoInteiro(Trecho t, Greide greide, int bx, int bz) {
		double a = Frota.apoio(t, greide, bx, bz, true);
		if (Double.isNaN(a) || Math.abs(a - Math.rint(a)) > 1e-6) {
			return null;
		}
		return (int) Math.rint(a);
	}

	/** O rumo do bloco (0 norte a 3 oeste) mais perto do rumo do jogo (0 sul, 90 oeste, 180 norte, 270 leste). */
	static int rumoDoBloco(double rumo) {
		int k = (int) Math.round(((rumo % 360) + 360) % 360 / 90.0) & 3;
		// o rumo do jogo 0 (o sul) é o bloco 2; 90 (o oeste) o 3; 180 (o norte) o 0; 270 (o leste) o 1
		return (k + 2) & 3;
	}

	private static boolean emAlgum(Miudos2C.Miudo m, List<Carro> carros) {
		for (Carro c : carros) {
			if (Math.hypot(c.x() - m.x(), c.z() - m.z()) > 12) {
				continue;
			}
			if (colunas(c).contains(chave(m.x(), m.z()))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * As colunas da pegada do veículo: as das células dele no chão inteiro de baixo. ⛑ 30/10/2026 (a revisão do integrador): a peça baixa
	 * deitada na meia laje da pista (o teto, a porta) não tem célula nenhuma (Pegada.varrer), mas ocupa as colunas; sem isto, o desencarcerador
	 * caía debaixo da porta e uma peça podia cair em cima da outra.
	 */
	static Set<Long> colunas(Carro c) {
		Set<Long> s = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c.comChao(Math.floor(c.chao())))) {
			s.add(chave(cel.x(), cel.z()));
		}
		return s;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** Põe o veículo se a pegada dele não encosta em nenhum dos 'outros' (e passa a ser um deles). */
	private static void porSeCabe(Carro c, List<Carro> postos, List<Carro> outros) {
		if (c == null || !Pegada.temMeio(c) && c.tipo().categoria != TipoDeCarro.Categoria.PECA) {
			return;
		}
		Set<Long> minhas = colunas(c);
		for (Carro o : outros) {
			if (Math.hypot(o.x() - c.x(), o.z() - c.z()) <= 16 && !java.util.Collections.disjoint(minhas, colunas(o))) {
				return;
			}
		}
		postos.add(c);
		outros.add(c);
	}

	/** A troca do chunk: os resgates das rodovias perto (o mesmo pedaço de pé da Frota.perto, como o CarroPartido). */
	public static Troca perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		Set<Long> saem = new HashSet<>();
		List<Carro> veiculos = new ArrayList<>();
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return new Troca(saem, veiculos, miudos);
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Trecho t : rodovias.trechosPerto(x0 - 12, z0 - 12, x1 + 12, z1 + 12)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (Cena cena : daRodovia(rodovias, t)) {
				Carro c = cena.veiculos().get(0);
				double[] dePe = rodovias.faixaConstruida(t, x0, z0, x1, z1);
				double s = Povoados.posicao(t, c.x(), c.z()).estacao();
				if (dePe != null && (s < dePe[0] || s > dePe[1])) {
					continue;
				}
				if (c.x() >= x0 - a - 12 && c.x() <= x1 + a + 13 && c.z() >= z0 - a - 12 && c.z() <= z1 + a + 13) {
					saem.add(cena.carro());
					for (Carro v : cena.veiculos()) {
						if (v.x() >= x0 - a && v.x() <= x1 + a + 1 && v.z() >= z0 - a && v.z() <= z1 + a + 1) {
							veiculos.add(v);
						}
					}
					for (Miudos2C.Miudo m : cena.miudos()) {
						if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
							miudos.add(m);
						}
					}
				}
			}
		}
		return new Troca(saem, veiculos, miudos);
	}
}
