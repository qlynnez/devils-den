package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Defensas;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua3R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS ACRÉSCIMOS +3C DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026), os contratos da 3R: os CARROS DA BARRICADA DOS MORADORES (o papel
 * CARRO_DA_BARRICADA: o carro atravessado, capotado ou de lado, onde a 3R deixou o lugar), a PICAPE DA INTERDIÇÃO do prédio caído (a picape de
 * comando dos bombeiros, vermelha, parada com a porta aberta: o Rua3R.interdicoes) e o CARRO BATIDO NA DEFENSA AMASSADA da rodovia (o
 * Defensas.amassadas, no molde do NoPoste: a frente amassada contra a defensa, em metade delas). Cada um pela pista de verdade (Frota.naPista,
 * o assento da Frota) e sem encostar na Frota da rua; um sorteio à parte (o sal SAL).
 */
public final class Acrescimos3C {
	public static final long SAL = 0xCA77_0079L;
	static final double CARRO_NA_DEFENSA = 0.5;
	private static final Map<Long, List<Carro>> DAS_CIDADES = new ConcurrentHashMap<>();
	private static final Map<Long, List<Carro>> DAS_RODOVIAS = new ConcurrentHashMap<>();

	private Acrescimos3C() {
	}

	static void esquecer() {
		DAS_CIDADES.clear();
		DAS_RODOVIAS.clear();
	}

	/** O veículo da pista na estação 's', no 'lado', girado 'giro' graus e rolado 'rolagem' (reassentado); null se não cabe. */
	static Carro naPista(Rodovias r, Trecho t, Frota.Sorteio so, TipoDeCarro tipo, double s, double lado, int sentido, double giro, float rolagem,
			Mistura.Lugar lugar, List<Carro> outros) {
		Carro c = Frota.naPista(t, r.greide(), r.desgaste(), so, tipo, s, lado, sentido, lugar, Frota.cidade(r, t));
		if (c == null) {
			return null;
		}
		if (giro != 0 || rolagem != 0) {
			c = Frota.assentarNaPista(c.comGiro((float) (c.rumo() + giro), c.inclinacao(), rolagem), t, r.greide(), r.desgaste());
			if (c == null) {
				return null;
			}
		}
		return NaFrente.encostaEmAlgum(c, outros) ? null : c;
	}

	/** Os carros da barricada e a picape da interdição da cidade, sorteados uma vez e guardados. */
	public static List<Carro> daCidade(Rodovias r, Povoado cidade) {
		if (!RegraDa3C.ativa()) {
			return List.of();
		}
		long k = ((long) cidade.x() << 32) ^ (cidade.z() & 0xFFFFFFFFL);
		if (DAS_CIDADES.size() > 4096) {
			DAS_CIDADES.clear();
		}
		return DAS_CIDADES.computeIfAbsent(k, kk -> sortearCidade(r, cidade, kk));
	}

	private static List<Carro> sortearCidade(Rodovias r, Povoado cidade, long k) {
		List<Carro> l = new ArrayList<>();
		for (Bloqueios.Barricada b : r.bloqueios(cidade).barricadas()) {
			List<Carro> outros = new ArrayList<>(Frota.daEstrada(r, b.t()));
			for (Bloqueios.Veiculo v : b.carros()) {
				if (v.papel() != Bloqueios.Papel.CARRO_DA_BARRICADA) {
					continue;
				}
				SplittableRandom q = new SplittableRandom(Povoados.mistura(v.semente() ^ SAL));
				Frota.Sorteio so = Frota.sorteio(q, 0, false);
				TipoDeCarro tipo = new TipoDeCarro[] {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN}[q.nextInt(4)];
				so = new Frota.Sorteio(Veiculos3C.tom(so.cor(), q), so.cor2(), Math.max(2, so.ferrugem()), 2, q.nextDouble() < 0.5 ? 2 : 1, -1, so.portaFaltando(), 0,
						false,
						so.giro(), so.semente());
				float rolagem = q.nextDouble() < 0.5 ? 180 : (q.nextBoolean() ? 90 : -90);
				Carro c = naPista(r, b.t(), so, tipo, v.estacao(), v.lado(), v.sentido() == 0 ? 1 : v.sentido(), v.giro(), rolagem, Mistura.Lugar.RUA_VILA,
						outros);
				if (c != null) {
					outros.add(c);
					l.add(c);
				}
			}
		}
		for (Rua3R.Interdicao in : Rua3R.interdicoes(r, cidade)) {
			if (!in.picape() || in.t() == null) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(k ^ ((long) in.x() * 31 + in.z()) ^ SAL));
			Frota.Sorteio so = Frota.sorteio(q, 0, false);
			// o vermelho exato (a busca do /dd o reconhece por ele); o branco com o tom
			int branco = Veiculos3C.tom(0xE6E6E0, q);
			so = new Frota.Sorteio(0xB0302A, branco, so.ferrugem(), so.vidro(), 0, 0, -1, 0, false, so.giro(), so.semente());
			Carro c = naPista(r, in.t(), so, TipoDeCarro.PICAPE_DUPLA, in.estacao(), in.lado(), 1, in.giro(), 0, Mistura.Lugar.RUA_METROPOLE,
					new ArrayList<>(Frota.daEstrada(r, in.t())));
			if (c != null) {
				l.add(c.comPintura(0xB0302A, branco, 0));
			}
		}
		return List.copyOf(l);
	}

	/** Os carros batidos nas defensas amassadas da rodovia 't', sorteados uma vez e guardados. */
	public static List<Carro> daRodovia(Rodovias r, Trecho t) {
		if (!RegraDa3C.ativa() || t.rua() || t.ferrovia()) {
			return List.of();
		}
		if (DAS_RODOVIAS.size() > 8192) {
			DAS_RODOVIAS.clear();
		}
		return DAS_RODOVIAS.computeIfAbsent(t.semente(), k -> sortearRodovia(r, t));
	}

	private static List<Carro> sortearRodovia(Rodovias r, Trecho t) {
		List<double[]> amassadas = Defensas.amassadas(r, t);
		if (amassadas.isEmpty()) {
			return List.of();
		}
		List<Carro> l = new ArrayList<>();
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(r, t));
		for (double[] a : amassadas) {
			// o lado entra no sorteio: a defensa amassada dos dois lados na mesma estação (a ponte) dava o mesmo carro duas vezes, com a mesma
			// semente, um em cada lado (o medidor da variedade: "veículos com a ficha idêntica")
			SplittableRandom q = new SplittableRandom(Povoados.mistura(t.semente() ^ Double.doubleToLongBits(a[0]) ^ (a[1] >= 0 ? 0x51DE_0001L : 0x51DE_0002L) ^ SAL));
			if (q.nextDouble() >= CARRO_NA_DEFENSA) {
				continue;
			}
			Frota.Sorteio so = Frota.sorteio(q, 0, false);
			so = new Frota.Sorteio(Veiculos3C.tom(so.cor(), q), so.cor2(), Math.max(1, so.ferrugem()), q.nextDouble() < 0.5 ? 1 : 2, so.rodas(), -1, -1, 0,
					false, so.giro(),
					so.semente());
			TipoDeCarro tipo = q.nextBoolean() ? TipoDeCarro.HATCH : TipoDeCarro.SEDA;
			int lado = a[1] >= 0 ? 1 : -1;
			double borda = t.via().meiaPista - 1.0;
			int sentido = q.nextBoolean() ? 1 : -1;
			// a frente virada para a defensa (20 a 35 graus), encostada nela
			double giro = sentido * lado * (20 + q.nextDouble() * 15);
			Carro c = naPista(r, t, so, tipo, a[0], lado * borda, sentido, giro, 0, Mistura.Lugar.RODOVIA, outros);
			if (c == null) {
				continue;
			}
			int batido = Amassado.com(c.amassado(), Amassado.Zona.FRENTE, 2 + q.nextInt(2));
			// ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3, o item B.4, a volta do integrador): a frente batida passa por fora do
			// Amassado.coerente; no sem rodas, a quina baixava o para-choque para dentro do chão. Agora pelo Amassado.frenteSemChao (sem sorteio);
			// na regra de antes da autoauditoria, como era
			if (RegraDaAutoauditoria.ativa()) {
				batido = Amassado.frenteSemChao(c, batido);
			}
			c = c.comAmassado(batido);
			outros.add(c);
			l.add(c);
		}
		return List.copyOf(l);
	}

	/** Os acréscimos cujo meio fica no retângulo (alargado do alcance da rua). */
	public static List<Carro> perto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		if (!RegraDa3C.ativa()) {
			return l;
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Povoado c : r.povoados().nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), Math.max(1, (Math.max(x1 - x0, z1 - z0) / 2 + 3000) / com.devilsden.ruinas.povoado.Povoados.CELULA_VILA + 1))) {
			if (c.tipo() != Povoados.Tipo.VILA && c.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - a - c.x(), c.x() - x1 - a));
			double dz = Math.max(0, Math.max(z0 - a - c.z(), c.z() - z1 - a));
			if (Math.hypot(dx, dz) > c.raio() + 24) {
				continue;
			}
			for (Carro v : daCidade(r, c)) {
				if (v.x() >= x0 - a && v.x() <= x1 + 1 + a && v.z() >= z0 - a && v.z() <= z1 + 1 + a) {
					l.add(v);
				}
			}
		}
		for (Trecho t : r.trechosPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			for (Carro v : daRodovia(r, t)) {
				if (v.x() >= x0 - a && v.x() <= x1 + 1 + a && v.z() >= z0 - a && v.z() <= z1 + 1 + a) {
					l.add(v);
				}
			}
		}
		return l;
	}
}
