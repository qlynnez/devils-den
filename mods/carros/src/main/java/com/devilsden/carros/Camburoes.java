package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;

/**
 * O CAMBURÃO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.1, `camburao`, EM 2): a picape dupla da polícia com o XADREZ na
 * caçamba (TipoDeCarro.PICAPE_DUPLA com a pintura de camburão, Pinturas.camburao). TROCA viaturas, não aumenta (proposta do agente): a viatura da
 * FRENTE DA DELEGACIA em NA_DELEGACIA delas, 1 em 4 viaturas dos BLOQUEIOS policiais, NO_PRESIDIO das viaturas do pátio do presídio e, no pátio de
 * apreensão da delegacia, NO_PATIO (NoPatioDaDelegacia). O camburão fica na pose da viatura (o lugar, o rumo, a rolagem: o capotado e o de lado
 * da picape dupla) e só entra se a pegada dele, maior (80 x 30 px contra 68 x 28), não encosta em nenhum outro veículo do lugar nem nos vizinhos
 * (a Frota da rua, as motos da polícia) e cabe no desenho, quando o lugar é um lote; senão, a viatura fica. Num sorteio à parte (o SAL, pela
 * semente da viatura): nenhum sorteio de antes muda. Conta pura.
 */
public final class Camburoes {
	public static final long SAL = 0xCA77_0060L;
	static final double NA_DELEGACIA = 0.30;
	static final double NO_BLOQUEIO = 0.25;
	static final double NO_PRESIDIO = 0.25;
	static final double NO_PATIO = 0.10;
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();

	private Camburoes() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** A viatura vira o camburão? (o dado próprio, pela semente dela) */
	static boolean sorteia(Carro viatura, double chance) {
		return viatura.tipo() == TipoDeCarro.POLICIA && new SplittableRandom(Povoados.mistura(viatura.semente() ^ SAL)).nextDouble() < chance;
	}

	/** O camburão no lugar da viatura: a picape dupla na mesma pose, a farda da cidade, os acessórios do camburão, o estado da viatura. */
	static Carro noLugarDe(Carro v, long cidade, boolean metropole) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(v.semente() ^ SAL ^ 0x7147_2C01L));
		q.nextDouble();
		Pinturas.Pintura p = Pinturas.camburao(cidade, metropole, q);
		// a porta aberta da viatura (a do motorista) vale na picape dupla; o porta-malas (a tampa da caçamba) fica fechado: o xadrez está em cima
		int aberta = v.portaAberta() == 2 ? -1 : v.portaAberta();
		return new Carro(TipoDeCarro.PICAPE_DUPLA, v.x(), v.z(), v.chao(), v.rumo(), v.inclinacao(), v.rolagem(), v.apoio(), p.cor(), p.cor2(), v.ferrugem(),
				v.vidro(), v.rodas(), aberta, v.portaFaltando(), TipoDeCarro.PICAPE_DUPLA.filtrar(v.amassado()), p.extras(), 0, v.semente());
	}

	/** É um camburão? (a picape dupla com o xadrez) */
	public static boolean camburao(Carro c) {
		return c.tipo() == TipoDeCarro.PICAPE_DUPLA && (c.extras() & TipoDeCarro.PICAPE_DUPLA.bit("xadrez")) != 0;
	}

	/**
	 * As viaturas de um LUGAR ('doLugar': a lista inteira dele) com as trocas: cada viatura sorteada vira o camburão se ele cabe ('cabe': o desenho
	 * do lote ou as reservas da rua) sem encostar nos outros veículos do lugar (já com as trocas de antes dele) nem nos 'vizinhos'.
	 */
	static List<Carro> trocar(List<Carro> doLugar, double chance, long cidade, boolean metropole, List<Carro> vizinhos, BiPredicate<Carro, Carro> cabe) {
		if (!RegraDa2C.ativa() || doLugar.isEmpty()) {
			return doLugar;
		}
		List<Carro> saida = new ArrayList<>(doLugar);
		for (int i = 0; i < saida.size(); i++) {
			Carro v = saida.get(i);
			if (!sorteia(v, chance)) {
				continue;
			}
			Carro c = noLugarDe(v, cidade, metropole);
			List<Carro> outros = new ArrayList<>(saida);
			outros.remove(i);
			outros.addAll(vizinhos);
			if (Pegada.temMeio(c) && cabe.test(c, v) && !NaFrente.encostaEmAlgum(c, outros)) {
				saida.set(i, c);
			}
		}
		return List.copyOf(saida);
	}

	// ============================================================================================== os lugares

	/** A frente da delegacia (o NaFrente: a viatura e o ônibus de presos), com a troca; guardada pelo prédio. */
	static List<Carro> daFrente(Rodovias rodovias, Predio p, List<Carro> daFrente) {
		if (p.tipo() != Predio.Tipo.DELEGACIA || !RegraDa2C.ativa() || daFrente.stream().noneMatch(c -> c.tipo() == TipoDeCarro.POLICIA)) {
			return daFrente;
		}
		return guardado(p.semente() ^ 0xF7E1_7EL, () -> {
			int[] m = NaFrente.fachada(p);
			List<Carro> vizinhos = new ArrayList<>(MotosDaPolicia.daDelegacia(rodovias, p));
			List<Trecho> ruas = rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12);
			for (Trecho t : ruas) {
				vizinhos.addAll(Frota.daEstrada(rodovias, t));
			}
			Frota.Cidade cidade = ruas.isEmpty() ? null : Frota.cidade(rodovias, ruas.get(0));
			long sc = cidade != null ? cidade.semente() : p.semente();
			boolean metro = cidade != null && cidade.metropole();
			return trocar(daFrente, NA_DELEGACIA, sc, metro, vizinhos, (c, v) -> naRua(rodovias, ruas, c, v));
		});
	}

	/**
	 * O camburão na rua não encosta em nenhuma reserva de trecho perto (o mobiliário, os bloqueios) que a viatura de hoje no lugar dele não
	 * encosta. ⛑ 30/10/2026 (o diagnóstico do mundo da semente 20261003: nenhum camburão nos bloqueios a até 32.000): a viatura do bloqueio fica
	 * DENTRO da reserva do próprio bloqueio (as 19 de 10 bloqueios), e a regra "nenhuma reserva" nunca deixava trocar; agora só valem as
	 * reservas novas (a pegada maior do camburão em cima de um poste, de um banco, de outro bloqueio).
	 */
	private static boolean naRua(Rodovias rodovias, List<Trecho> ruas, Carro c, Carro deHoje) {
		for (Trecho t : ruas) {
			com.devilsden.ruinas.estrada.Sinalizacao s = rodovias.sinalizacaoDe(t);
			List<double[]> r = new ArrayList<>(s != null ? s.reservas(t) : List.of());
			r.addAll(rodovias.reservasDosBloqueios(t));
			for (double[] k : r) {
				List<double[]> uma = List.<double[]>of(k);
				if (Frota.encosta(c, t, uma) && !Frota.encosta(deHoje, t, uma)) {
					return false;
				}
			}
		}
		return true;
	}

	/** Os carros dos bloqueios policiais perto (o NoBloqueio.perto), com a troca de cada bloqueio inteiro. */
	static List<Carro> dosBloqueiosPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		if (!RegraDa2C.ativa()) {
			return NoBloqueio.perto(rodovias, x0, z0, x1, z1);
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		List<Carro> perto = new ArrayList<>();
		for (Bloqueio b : rodovias.bloqueiosDasCidadesPerto(x0 - 40, z0 - 40, x1 + 40, z1 + 40, 24)) {
			for (Carro c : doBloqueio(rodovias, b)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					perto.add(c);
				}
			}
		}
		return perto;
	}

	/** Os carros de um bloqueio policial com a troca (guardados pelo bloqueio). */
	static List<Carro> doBloqueio(Rodovias rodovias, Bloqueio b) {
		List<Carro> deAntes = NoBloqueio.doBloqueio(b, rodovias);
		long chave = b.t().semente() ^ Double.doubleToLongBits(b.estacao()) * 31;
		return guardado(chave ^ 0xB10C_2C00L, () -> {
			List<Carro> vizinhos = new ArrayList<>(MotosDaPolicia.doBloqueio(rodovias, b));
			vizinhos.addAll(Frota.daEstrada(rodovias, b.t()));
			Frota.Cidade cidade = Frota.cidade(rodovias, b.t());
			long sc = cidade != null ? cidade.semente() : b.t().semente();
			return trocar(deAntes, NO_BLOQUEIO, sc, cidade != null && cidade.metropole(), vizinhos, (c, v) -> naRua(rodovias, List.of(b.t()), c, v));
		});
	}

	/** Os veículos do presídio (o NoPresidio), com a troca das viaturas do pátio e do bloqueio da esplanada; guardados pelo prédio. */
	static List<Carro> doPresidio(Rodovias rodovias, Planta planta, Predio p, Supplier<Volume> desenho, List<Carro> doPresidio) {
		if (!RegraDa2C.ativa() || doPresidio.stream().noneMatch(c -> c.tipo() == TipoDeCarro.POLICIA)) {
			return doPresidio;
		}
		return guardado(p.semente() ^ 0x9E51_2C00L, () -> {
			long cidade = planta instanceof PlantaDoPresidio pp ? pp.cidade().semente() : p.semente();
			Volume v = desenho.get();
			List<Carro> motos = MotosDaPolicia.doPresidio(rodovias, planta, p);
			return trocar(doPresidio, NO_PRESIDIO, cidade, true, motos, (c, deHoje) -> Vagas.cabe(c, p, v, List.of()));
		});
	}

	private static List<Carro> guardado(long chave, Supplier<List<Carro>> conta) {
		if (GUARDADOS.size() > 4096) {
			GUARDADOS.clear();
		}
		List<Carro> g = GUARDADOS.get(chave);
		if (g != null) {
			return g;
		}
		List<Carro> novo = conta.get();
		List<Carro> antes = GUARDADOS.putIfAbsent(chave, novo);
		return antes != null ? antes : novo;
	}
}
