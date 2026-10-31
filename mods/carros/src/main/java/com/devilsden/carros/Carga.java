package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A CARGA DOS VEÍCULOS (a atualização de variação, a frente 1V, 17/10/2026; o pedido do dono de 16/10/2026: "a carga espalhada no chão em volta
 * do veículo", e o item 7, "a variação de veículos deve conversar com a variação de decoração/ambiente": "a bagagem espalhada ao lado do carro").
 * O contrato do plano da variação, §8.3: as MALAS (o BlocoMiudo de hoje: deitada, de pé ou aberta com a roupa, em 4 cores), os TAMBORES e os
 * PALLETS (das Ruínas) que o Estacionar põe no passo dos miúdos em volta dos veículos das variações, e as MANCHAS {x, z, raio, tipo, as células
 * ocupadas} que a decoração enche com os objetos dela (o papel, as sacolas, as caixas: a frente 1L, o LixoNasRuas ou o Mobiliar), fora das células
 * que o Carros enche. Conta pura, pela semente de cada veículo (o sal SAL): a mesma em qualquer chunk e em qualquer ordem dos ganchos.
 * <p>
 * Quem tem carga (Variacoes.escolha): o carro da BAGAGEM NO TETO (de rodas, 35% com uma ou duas malas caídas do lado; o virado, de 2 a 5 malas
 * espalhadas em volta, 40% abertas), o PORTA-MALAS ABERTO com a carga (de 1 a 3 malas atrás; a da picape é a MUDANÇA), o CAMINHÃO VIRADO com a
 * carga (o aberto, os tambores; o baú e os caixotes, os pallets: a MERCADORIA) e o CAMINHÃO DE LIXO de tampa levantada (o LIXO caído atrás, que
 * a decoração enche: os sacos, as sacolas). Os números são PROPOSTA do agente; o teto da carga espalhada é 1 cena por 10 km (o plano, §5.2).
 */
public final class Carga {
	/** O sal da carga (plano §9.4). */
	public static final long SAL = 0xCA77_0041L;
	/** A mala caída do carro da bagagem de rodas; a aberta (com a roupa). */
	static final double MALA_CAIDA = 0.35;
	static final double MALA_ABERTA = 0.4;
	/**
	 * O raio maior da mancha (blocos): a do virado cerca o carro inteiro; o centro dela fica a menos de 3 do meio do veículo, e o veículo é achado
	 * pelos chunks a até 8 dele (Frota.perto): a mancha que encosta num chunk é vista nele.
	 */
	static final double RAIO_MAXIMO = 5.0;

	/** O que a carga espalhada é. */
	public enum Tipo {
		BAGAGEM, MUDANCA, MERCADORIA, LIXO,
		/**
		 * A frente 2C (30/10/2026): o SOCORRO INTERROMPIDO atrás da ambulância do hospital (NoHospital: o gancho para a 2S pôr a maca de rodas e o
		 * cilindro de oxigênio) e a REVISTA dos pertences largados no bloqueio militar (NaBase2C: as caixas, as sacolas, os papéis, o colchão).
		 */
		SOCORRO, REVISTA
	}

	/** Uma mancha de carga no chão: o círculo (x, z, raio), o tipo, a semente e as células que o Carros enche ('ocupadas': {x, y, z}). */
	public record Mancha(double x, double z, double raio, Tipo tipo, long semente, List<int[]> ocupadas) {
	}

	/** O bloco de uma peça da carga: a MALA (BlocoMiudo do Carros), o TAMBOR e o PALLET (das Ruínas). */
	public enum Bloco {
		MALA, TAMBOR, PALLET
	}

	/** Uma peça da carga numa célula: o bloco, a forma (a mala: 0 deitada, 1 de pé, 2 aberta), a cor (a mala: 0 a 3) e o rumo (0 a 3). */
	public record Peca(int x, int y, int z, Bloco bloco, int forma, int cor, int rumo) {
	}

	/** A carga de um veículo: as peças (as células) e a mancha (ou null). */
	public record DoVeiculo(List<Peca> pecas, Mancha mancha) {
		static final DoVeiculo NADA = new DoVeiculo(List.of(), null);
	}

	private Carga() {
	}

	/** As manchas cujo círculo encosta no chunk, de qualquer veículo (também do chunk vizinho); 'ocupadas': as células que o Carros enche. */
	public static List<Mancha> manchasPerto(Rodovias rodovias, int x0, int z0, QuedasNaMetropole.NoChunk metropole) {
		List<Mancha> l = manchas(Estacionar.veiculosDoChunk(rodovias, x0, z0, metropole).comVariacao(), x0, z0);
		// a frente 2C (30/10/2026): o socorro dos hospitais e a revista dos bloqueios militares (sem a 2C, nenhuma)
		if (RegraDa2C.ativa()) {
			l = new ArrayList<>(l);
			l.addAll(NoHospital.manchasPerto(rodovias, x0, z0));
			l.addAll(NaBase2C.manchasPerto(rodovias, x0, z0));
		}
		// a frente 3C (31/10/2026): a carga espalhada da carroça tombada (sem a 3C, nenhuma)
		if (RegraDa3C.ativa()) {
			l = new ArrayList<>(l);
			l.addAll(Veiculos3C.manchasPerto(rodovias, x0, z0));
		}
		return l;
	}

	/**
	 * O mesmo, dos veículos com a variação que quem chama já tem (Estacionar.DeAntes.comVariacao: a decoração que já pediu o veiculosDoChunk não
	 * precisa pedir de novo).
	 */
	public static List<Mancha> manchas(List<Carro> comVariacao, int x0, int z0) {
		List<Mancha> saida = new ArrayList<>();
		for (Carro c : comVariacao) {
			Mancha m = doVeiculo(c).mancha();
			if (m == null) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - m.x(), m.x() - (x0 + 16)));
			double dz = Math.max(0, Math.max(z0 - m.z(), m.z() - (z0 + 16)));
			if (Math.hypot(dx, dz) <= m.raio()) {
				saida.add(m);
			}
		}
		return saida;
	}

	/** As peças da carga dos veículos com a variação que caem no chunk de (x0, z0) (cada peça é uma célula: o chunk dela a põe). */
	public static List<Peca> doChunk(List<Carro> comVariacao, int x0, int z0) {
		List<Peca> saida = new ArrayList<>();
		for (Carro c : comVariacao) {
			for (Peca p : doVeiculo(c).pecas()) {
				if (p.x() >= x0 && p.x() <= x0 + 15 && p.z() >= z0 && p.z() <= z0 + 15) {
					saida.add(p);
				}
			}
		}
		return saida;
	}

	/** O sorteio da carga do veículo (pela semente dele). */
	private static SplittableRandom sorteio(Carro c) {
		return new SplittableRandom(Povoados.mistura(c.semente() ^ SAL));
	}

	/**
	 * A CARGA DE UM VEÍCULO (conta pura): as peças e a mancha da variação dele (Variacoes.escolha), ou NADA. As peças ficam fora das colunas do
	 * veículo, cada uma numa célula (sem repetir), no chão do veículo; o Estacionar só as põe onde a célula está livre e o bloco de baixo tem a
	 * face de cima firme (nada flutua).
	 */
	public static DoVeiculo doVeiculo(Carro c) {
		if (c.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO) {
			return c.portaAberta() == 2 ? lixo(c) : DoVeiculo.NADA;
		}
		Variacoes.Variacao v = Variacoes.escolha(c);
		if (v == null) {
			return DoVeiculo.NADA;
		}
		SplittableRandom q = sorteio(c);
		double u = q.nextDouble();
		return switch (v) {
			case BAGAGEM_NO_TETO -> Variacoes.preso(c) ? (u < MALA_CAIDA ? espalhar(c, q, Bloco.MALA, 1 + q.nextInt(2), 0, Tipo.BAGAGEM)
					: DoVeiculo.NADA) : espalhar(c, q, Bloco.MALA, 2 + q.nextInt(4), 0, Tipo.BAGAGEM);
			case CARGA_ESPALHADA -> switch (c.tipo()) {
				case CAMINHAO_ABERTO -> espalhar(c, q, (c.extras() & c.tipo().bit("tambores")) != 0 ? Bloco.TAMBOR : Bloco.PALLET, 3 + q.nextInt(4), 0,
						Tipo.MERCADORIA);
				case CAMINHAO_BAU -> espalhar(c, q, Bloco.PALLET, 3 + q.nextInt(4), 0, Tipo.MERCADORIA);
				case PICAPE -> espalhar(c, q, Bloco.MALA, 1 + q.nextInt(3), -1, Tipo.MUDANCA);
				default -> espalhar(c, q, Bloco.MALA, 1 + q.nextInt(3), -1, Tipo.BAGAGEM);
			};
			default -> DoVeiculo.NADA;
		};
	}

	/**
	 * Espalha 'n' peças do bloco em volta do veículo: 'onde' 0, dos dois lados (e, no virado, também na frente e atrás); -1, atrás (o porta-malas).
	 * A mancha cobre as peças, com a borda de 1,5 bloco.
	 */
	private static DoVeiculo espalhar(Carro c, SplittableRandom q, Bloco bloco, int n, int onde, Tipo tipo) {
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		Set<Long> doVeiculo = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			doVeiculo.add(chave(cel.x(), cel.z()));
		}
		int y = (int) Math.floor(c.chao() + 0.5);
		int lado = q.nextBoolean() ? 1 : -1;
		boolean virado = !Variacoes.preso(c);
		List<Peca> pecas = new ArrayList<>();
		Set<Long> usadas = new HashSet<>();
		double sx = 0;
		double sz = 0;
		for (int i = 0; i < n * 3 && pecas.size() < n; i++) {
			double a;
			double b;
			double qa = q.nextDouble();
			double qb = q.nextDouble();
			if (onde < 0) {
				// atrás do porta-malas: de 0,6 a 2,5 blocos da traseira, na largura do veículo
				a = k.a0() - 0.6 - 1.9 * qa;
				b = k.b0() + (k.b1() - k.b0()) * qb;
			} else if (virado && i % 3 == 2) {
				// o virado espalha também na frente e atrás
				a = (qa < 0.5 ? k.a0() - 0.6 - 1.6 * qb : k.a1() + 0.6 + 1.6 * qb);
				b = k.b0() + (k.b1() - k.b0()) * q.nextDouble();
			} else {
				// do lado (o virado, dos dois)
				int ld = virado && i % 2 == 1 ? -lado : lado;
				a = k.a0() + (k.a1() - k.a0()) * qa;
				b = ld > 0 ? k.b1() + 0.6 + 1.9 * qb : k.b0() - 0.6 - 1.9 * qb;
			}
			double x = k.cx() + k.fx() * a + k.dx() * b;
			double z = k.cz() + k.fz() * a + k.dz() * b;
			int bx = (int) Math.floor(x);
			int bz = (int) Math.floor(z);
			long ch = chave(bx, bz);
			if (doVeiculo.contains(ch) || !usadas.add(ch)) {
				continue;
			}
			int forma = bloco == Bloco.MALA ? (q.nextDouble() < MALA_ABERTA ? 2 : q.nextDouble() < 0.75 ? 0 : 1) : 0;
			int cor = bloco == Bloco.MALA ? q.nextInt(4) : 0;
			pecas.add(new Peca(bx, y, bz, bloco, forma, cor, q.nextInt(4)));
			sx += bx + 0.5;
			sz += bz + 0.5;
		}
		if (pecas.isEmpty()) {
			return DoVeiculo.NADA;
		}
		double mx = sx / pecas.size();
		double mz = sz / pecas.size();
		double raio = 1.5;
		List<int[]> ocupadas = new ArrayList<>();
		for (Peca p : pecas) {
			raio = Math.max(raio, Math.hypot(p.x() + 0.5 - mx, p.z() + 0.5 - mz) + 1.5);
			ocupadas.add(new int[] {p.x(), p.y(), p.z()});
		}
		return new DoVeiculo(List.copyOf(pecas), new Mancha(mx, mz, Math.min(raio, RAIO_MAXIMO), tipo, q.nextLong(), List.copyOf(ocupadas)));
	}

	/** O LIXO caído atrás do caminhão de lixo de tampa levantada (só a mancha: a decoração põe os sacos e as sacolas). */
	private static DoVeiculo lixo(Carro c) {
		JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
		SplittableRandom q = sorteio(c);
		double a = k.a0() - 1.4 - 0.6 * q.nextDouble();
		double b = (k.b0() + k.b1()) / 2 + (q.nextDouble() - 0.5);
		double x = k.cx() + k.fx() * a + k.dx() * b;
		double z = k.cz() + k.fz() * a + k.dz() * b;
		return new DoVeiculo(List.of(), new Mancha(x, z, 2.2 + 0.6 * q.nextDouble(), Tipo.LIXO, q.nextLong(), List.of()));
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}
}
