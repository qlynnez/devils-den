package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O AEROPORTO DA FRENTE 4C (a decoração parte 3, a onda 4, 05/11/2026; a lista §3.5), num sorteio à parte pela semente do aeroporto (os veículos
 * de hoje do NoAeroporto e do AtendimentoDeSolo e os aviões não mudam, a não ser a carreta trocada no lugar). Proposta do agente, os números das
 * fichas AE 27, AE 29, AE 34 e EM 38:
 * <ul>
 * <li>A CARRETA DE CONTÊINER (`carreta_de_conteiner`, AE 34): a carreta de bagagem de pé das FILAS vira a carreta de roletes (a MESMA caixa:
 * 54 x 26 px, o mesmo engate; nenhum vizinho anda) em NO_INTERNACIONAL das filas das posições largas (o jato largo) e NO_NACIONAL das outras;
 * com o contêiner fechado (45%), aberto com as malas (25%), o pallet com a rede (20%) ou vazia (10%); a tombada fica vazia.</li>
 * <li>O CCI (`cci_do_aeroporto`, EM 38): na FRENTE DO QUARTEL do aeroporto (o prédio BOMBEIROS da planta), de frente para o pátio, em
 * NO_QUARTEL deles; e PERTO DO AVIÃO DESTRUÍDO (o grau 3 ou o do fogo), de frente para ele, a 3 a 7 blocos da asa, em NO_DESTROCO deles;
 * o canhão do teto para a frente ou de lado, as portas abertas, o canhão do para-choque arrancado, os pneus no aro, ATOLADO (meio pneu na
 * areia, fora do pavimento). A cor é a do aeroporto (o amarelo-limão ou o vermelho). Sem fogo: o queimado de hoje.</li>
 * <li>OS CALÇOS (`calco_de_roda`, AE 29): na RODA DO NARIZ dos aviões parados nas posições (CALCOS deles): um na frente e um atrás da roda
 * (60%), o par amarrado (25%) ou o par solto (15%) ao lado; a cor do aeroporto.</li>
 * <li>A CAIXA DE ISOPOR (`caixa_de_isopor`, AE 27): junto da carreta de contêiner aberto ou do pallet (ISOPOR delas), de 1 a 2 no chão; a
 * restituição do terminal é da decoração (ela empresta o bloco).</li>
 * </ul>
 * Conta pura, guardada pelo aeroporto.
 */
public final class Aeroporto4C {
	public static final long SAL = 0xCA77_0087L;
	static final double NO_INTERNACIONAL = 0.40;
	static final double NO_NACIONAL = 0.15;
	static final double NO_QUARTEL = 0.70;
	static final double NO_DESTROCO = 0.45;
	static final double CALCOS = 0.40;
	static final double ISOPOR = 0.50;

	/** O que a 4C pôs num aeroporto: as trocas (pela semente da carreta de antes), os CCIs, os miúdos. */
	public record DoAeroporto(Map<Long, Carro> trocas, List<NoAeroporto.NoPatio> veiculos, List<Miudos2C.Miudo> miudos) {
		static final DoAeroporto NADA = new DoAeroporto(Map.of(), List.of(), List.of());
	}

	private static final Map<Long, DoAeroporto> GUARDADOS = new ConcurrentHashMap<>();

	private Aeroporto4C() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** O que a 4C pôs no aeroporto, calculado uma vez e guardado. */
	public static DoAeroporto doAeroporto(PlantaDoAeroporto p, Rodovias r) {
		if (!RegraDa4C.ativa()) {
			return DoAeroporto.NADA;
		}
		long chave = p.sitio().semente();
		DoAeroporto g = GUARDADOS.get(chave);
		if (g != null) {
			return g;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		DoAeroporto novo = calcular(p, r);
		DoAeroporto antes = GUARDADOS.putIfAbsent(chave, novo);
		return antes != null ? antes : novo;
	}

	/** A lista do pátio com as trocas e os novos da 4C (os do chunk: o meio a até o ALCANCE). */
	static List<NoAeroporto.NoPatio> noPatio(Rodovias r, List<NoAeroporto.NoPatio> deAntes, int x0, int z0) {
		if (!RegraDa4C.ativa()) {
			return deAntes;
		}
		int a = TipoDeCarro.ALCANCE;
		List<NoAeroporto.NoPatio> saida = new ArrayList<>(deAntes.size());
		List<DoAeroporto> perto = new ArrayList<>();
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a, 0)) {
			perto.add(doAeroporto(p, r));
		}
		for (NoAeroporto.NoPatio v : deAntes) {
			Carro n = null;
			for (DoAeroporto d : perto) {
				n = d.trocas().get(v.carro().semente());
				if (n != null && n.tipo() == TipoDeCarro.CARRETA_DE_CONTEINER && v.carro().tipo() == TipoDeCarro.CARRETA_DE_BAGAGEM) {
					break;
				}
				n = null;
			}
			saida.add(n == null ? v : new NoAeroporto.NoPatio(n, v.mecanismo(), v.cena(), v.grupo(), v.posicao()));
		}
		for (DoAeroporto d : perto) {
			for (NoAeroporto.NoPatio v : d.veiculos()) {
				Carro c = v.carro();
				if (c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1) {
					saida.add(v);
				}
			}
		}
		return saida;
	}

	/** Os miúdos da 4C dos aeroportos que caem no chunk (os calços, as caixas de isopor). */
	static List<Miudos2C.Miudo> miudosPerto(Rodovias r, int x0, int z0) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		if (!RegraDa4C.ativa()) {
			return l;
		}
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - 16, z0 - 16, x0 + 31, z0 + 31, 0)) {
			for (Miudos2C.Miudo m : doAeroporto(p, r).miudos()) {
				if (Veiculos4C.noChunk(m.x(), m.z(), x0, z0)) {
					l.add(m);
				}
			}
		}
		return l;
	}

	static DoAeroporto calcular(PlantaDoAeroporto p, Rodovias rodovias) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.sitio().semente() ^ SAL));
		double chao = p.altura() + 1;
		Map<Long, Carro> trocas = new HashMap<>();
		List<NoAeroporto.NoPatio> veiculos = new ArrayList<>();
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		// o que já está no pátio: os veículos de hoje (as colunas deles), os aviões das posições (as células)
		Set<Long> ocupadas = new HashSet<>();
		List<NoAeroporto.NoPatio> deAntes = new ArrayList<>(NoAeroporto.doAeroporto(p));
		deAntes.addAll(AtendimentoDeSolo.doAeroporto(p).veiculos());
		for (NoAeroporto.NoPatio v : deAntes) {
			for (Pegada.Celula cel : Pegada.celulas(v.carro())) {
				ocupadas.add(Bombeiros4C.chave(cel.x(), cel.z()));
			}
		}
		Avioes.Plano plano = Avioes.doAeroporto(p, rodovias);
		Set<Long> doAviao = new HashSet<>();
		for (long k : plano.celulas()) {
			doAviao.add(k);
		}
		int corDoCalco = r.nextInt(4);
		boolean limao = r.nextDouble() < 0.6;
		// as carretas de contêiner (a troca no lugar da carreta de bagagem de pé da fila)
		List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
		for (NoAeroporto.NoPatio v : NoAeroporto.doAeroporto(p)) {
			Carro c = v.carro();
			if (v.cena() != NoAeroporto.Cena.FILA_DE_BAGAGEM || c.tipo() != TipoDeCarro.CARRETA_DE_BAGAGEM) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
			boolean largo = v.posicao() >= 0 && v.posicao() < lugares.size() && lugares.get(v.posicao()).tamanho() >= 40;
			if (q.nextDouble() >= (largo ? NO_INTERNACIONAL : NO_NACIONAL)) {
				continue;
			}
			TipoDeCarro t = TipoDeCarro.CARRETA_DE_CONTEINER;
			double u = q.nextDouble();
			int e = !c.deRodas() || u >= 0.90 ? 0 : t.bit(u < 0.45 ? "conteiner" : u < 0.70 ? "conteiner_aberto" : "pallet");
			int cor = new int[] {0x46525A, 0x3F5C80, 0xC8A23A, 0x6B6E72}[q.nextInt(4)];
			Carro n = new Carro(t, c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), c.rolagem(), c.apoio(), Veiculos3C.tom(cor, q), -1, c.ferrugem(),
					c.vidro(), c.rodas(), -1, -1, 0, e, c.fila(), c.semente());
			trocas.put(c.semente(), n);
			// a caixa de isopor no chão do lado da carreta aberta ou do pallet
			if ((e & (t.bit("conteiner_aberto") | t.bit("pallet"))) != 0 && q.nextDouble() < ISOPOR) {
				double[] dir = Trens.direita(Trens.frente(c.rumo()));
				int n0 = 1 + q.nextInt(2);
				for (int k = 0; k < n0; k++) {
					double lado = (k == 0 ? -1 : 1) * (1.4 + q.nextDouble() * 0.4);
					double ao = (q.nextDouble() - 0.5) * 1.6;
					double[] f = Trens.frente(c.rumo());
					miudo(p, c.x() + dir[0] * lado + f[0] * ao, c.z() + dir[1] * lado + f[1] * ao, chao, Miudos2C.Coisa.CAIXA_DE_ISOPOR, q.nextInt(3),
							q.nextInt(4), q.nextInt(4), ocupadas, doAviao, miudos);
				}
			}
		}
		// os calços na roda do nariz dos aviões parados nas posições
		for (Avioes.Aviao a : plano.avioes()) {
			if (a.cena() != Avioes.Cena.POSICAO || a.lugar() < 0 || a.lugar() >= lugares.size() || !AtendimentoDeSolo.FAMILIAS.containsKey(a.familia())) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(p.sitio().semente() ^ SAL ^ (a.lugar() + 1) * 0x9E3779B97F4A7C15L));
			if (q.nextDouble() >= CALCOS || a.grau() >= 2) {
				continue;
			}
			AtendimentoDeSolo.Referencia ref = new AtendimentoDeSolo.Referencia(p, lugares.get(a.lugar()), a);
			double roda = ref.medidas()[0];
			double v = q.nextDouble();
			if (v < 0.60) {
				// um na frente e um atrás da roda, a face alta para ela
				double[] fr = ref.em(roda - 0.9, 0);
				double[] tr = ref.em(roda + 0.9, 0);
				miudo(p, fr[0], fr[1], chao, Miudos2C.Coisa.CALCO_DE_RODA, 2, corDoCalco, facing(-ref.f()[0], -ref.f()[1]), ocupadas, doAviao, miudos);
				miudo(p, tr[0], tr[1], chao, Miudos2C.Coisa.CALCO_DE_RODA, 2, corDoCalco, facing(ref.f()[0], ref.f()[1]), ocupadas, doAviao, miudos);
			} else {
				double[] lado = ref.em(roda + (q.nextDouble() - 0.5), (q.nextBoolean() ? 1 : -1) * 1.3);
				miudo(p, lado[0], lado[1], chao, Miudos2C.Coisa.CALCO_DE_RODA, v < 0.85 ? 0 : 1, corDoCalco, q.nextInt(4), ocupadas, doAviao, miudos);
			}
		}
		// o CCI na frente do quartel do aeroporto
		for (Predio q : p.predios()) {
			if (q.tipo() != Predio.Tipo.BOMBEIROS) {
				continue;
			}
			SplittableRandom s = new SplittableRandom(Povoados.mistura(q.semente() ^ SAL));
			if (s.nextDouble() >= NO_QUARTEL) {
				continue;
			}
			int[] m = NaFrente.fachada(q);
			Carro molde = cci(chao, limao, s);
			double meio = molde.tipo().comprimento / 32.0 + 1.2;
			float rumo = Trens.rumo(m[2], m[3]);
			for (double ao : new double[] {0, 3, -3, 6, -6}) {
				double x = m[0] + 0.5 + m[2] * meio + (m[2] == 0 ? ao : 0);
				double z = m[1] + 0.5 + m[3] * meio + (m[3] == 0 ? ao : 0);
				Carro c = noLugar(molde, x, z, rumo, 0);
				if (cabe(p, c, ocupadas, doAviao)) {
					veiculos.add(new NoAeroporto.NoPatio(c, cciMecanismo(s, false), NoAeroporto.Cena.SOLTO, 2000 + veiculos.size(), -1));
					break;
				}
			}
		}
		// o CCI perto do avião destruído (o grau 3 ou o do fogo), de frente para ele
		for (Avioes.Aviao a : plano.avioes()) {
			if (a.grau() < 3 && !a.fogo() || a.centro() == null) {
				continue;
			}
			SplittableRandom s = new SplittableRandom(Povoados.mistura(p.sitio().semente() ^ SAL ^ (a.indice() + 7) * 0xC2B2AE3D27D4EB4FL));
			if (s.nextDouble() >= NO_DESTROCO) {
				continue;
			}
			Carro molde = cci(chao, limao, s);
			double ang0 = s.nextDouble() * Math.PI * 2;
			boolean posto = false;
			for (int k = 0; k < 12 && !posto; k++) {
				double ang = ang0 + k * Math.PI / 6;
				for (double d : new double[] {14, 18, 22}) {
					double x = a.centro()[0] + Math.cos(ang) * d;
					double z = a.centro()[a.centro().length - 1] + Math.sin(ang) * d;
					float rumo = Trens.rumo(-Math.cos(ang), -Math.sin(ang));
					boolean areia = !p.patio((int) Math.floor(x), (int) Math.floor(z));
					boolean atolado = areia && s.nextDouble() < 0.5;
					Carro c = noLugar(molde, x, z, rumo, atolado ? 0.35 : 0);
					if (cabe(p, c, ocupadas, doAviao)) {
						// o grupo 3000 em diante: o do destroço (o 2000, o do quartel: a câmera separa)
						veiculos.add(new NoAeroporto.NoPatio(c, cciMecanismo(s, true), NoAeroporto.Cena.SOLTO, 3000 + veiculos.size(), -1));
						posto = true;
						break;
					}
				}
			}
		}
		return new DoAeroporto(Map.copyOf(trocas), List.copyOf(veiculos), List.copyOf(miudos));
	}

	/** O CCI pela semente: a cor do aeroporto, as portas, o canhão do para-choque, os pneus. */
	static Carro cci(double chao, boolean limao, SplittableRandom s) {
		TipoDeCarro t = TipoDeCarro.CCI_DO_AEROPORTO;
		int cor = Veiculos3C.tom(limao ? 0xC8D43A : 0xB8302A, s);
		int e = (s.nextDouble() < 0.8 ? t.bit("canhao_baixo") : 0) | (s.nextDouble() < 0.7 ? t.bit("espelhos") : 0);
		int aberta = s.nextDouble() < 0.35 ? s.nextInt(2) : -1;
		int rodas = s.nextDouble() < 0.2 ? 1 : 0;
		int ferrugem = Pinturas.ferrugemDeServico(s);
		return new Carro(t, 0, 0, chao, 0, 0, 0, Postura.Apoio.CHAO, cor, -1, ferrugem, s.nextDouble() < 0.6 ? 1 : 0, rodas, aberta, -1, 0, e, 0,
				s.nextLong());
	}

	/** O canhão do teto: para a frente (a casa em 0) ou de lado (60 a 90 graus para um lado); no destroço, mais para a frente. */
	static Mecanismo cciMecanismo(SplittableRandom s, boolean noDestroco) {
		double u = s.nextDouble();
		float giro = u < (noDestroco ? 0.7 : 0.5) ? (float) ((s.nextDouble() - 0.5) * 20) : (float) ((s.nextBoolean() ? 1 : -1) * (60 + s.nextDouble() * 30));
		return Mecanismo.daBase9(new Mecanismo.Base9(giro, 0, 0, 0, 0, 0, 0, 0));
	}

	static Carro noLugar(Carro m, double x, double z, float rumo, double afunda) {
		return new Carro(m.tipo(), x, z, m.chao() - afunda, rumo, 0, 0, Postura.Apoio.CHAO, m.cor(), m.cor2(), m.ferrugem(), m.vidro(), m.rodas(),
				m.portaAberta(), m.portaFaltando(), 0, m.extras(), 0, m.semente());
	}

	/** Cabe: com o bloco do meio, as colunas dentro do aeroporto e no chão livre, fora das ocupadas e das células dos aviões. Passa a ocupar. */
	static boolean cabe(PlantaDoAeroporto p, Carro c, Set<Long> ocupadas, Set<Long> doAviao) {
		if (!Pegada.temMeio(c)) {
			return false;
		}
		Set<Long> minhas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			long k = Bombeiros4C.chave(cel.x(), cel.z());
			if (ocupadas.contains(k) || doAviao.contains(Montagem.chave(cel.x(), cel.y(), cel.z())) || !p.dentro(cel.x(), cel.z())
					|| !p.chaoLivre(cel.x(), cel.z()) || p.marca(cel.x(), cel.z()) != null && p.marca(cel.x(), cel.z()).sulco() != 0) {
				return false;
			}
			minhas.add(k);
		}
		ocupadas.addAll(minhas);
		return true;
	}

	/** Um miúdo no chão do pátio (a coluna no pátio e no chão livre, fora dos veículos e das células dos aviões). */
	static void miudo(PlantaDoAeroporto p, double x, double z, double chao, Miudos2C.Coisa coisa, int forma, int cor, int rumo, Set<Long> ocupadas,
			Set<Long> doAviao, List<Miudos2C.Miudo> saida) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		int y = (int) Math.floor(chao + 1e-6);
		long k = Bombeiros4C.chave(bx, bz);
		if (!p.patio(bx, bz) || !p.chaoLivre(bx, bz) || ocupadas.contains(k) || doAviao.contains(Montagem.chave(bx, y, bz))) {
			return;
		}
		ocupadas.add(k);
		saida.add(new Miudos2C.Miudo(bx, y, bz, coisa, forma, cor, rumo));
	}

	/** O rumo do bloco (0 norte a 3 oeste) que vira a face +z do modelo (a face alta do calço) para a direção (dx, dz). */
	static int facing(double dx, double dz) {
		if (Math.abs(dx) > Math.abs(dz)) {
			return dx > 0 ? 3 : 1;
		}
		return dz > 0 ? 0 : 2;
	}
}
