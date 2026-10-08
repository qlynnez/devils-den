package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.Function;

import net.minecraft.core.BlockPos;

/**
 * A MONTAGEM DO AVIÃO (M4A2a, 08/10/2026; o plano do M4A2, 2.2): o avião é um conjunto de SEÇÕES, cada uma um veículo (Carro) do tipo
 * dela, todas na pose do GRUPO rígido (o avião inteiro, ou a metade do avião partido): o meio de cada seção vai em P + M·o, com M a
 * pose do grupo (a Postura.Matriz: o rumo, a inclinação e a rolagem, sem o assento) e o o meio dela no espaço do avião (a
 * FamiliaDeAviao). A rolagem a mais da seção (o diedro, e o lado direito, que é o esquerdo + 180) só soma na rolagem, porque o Z é o
 * último giro da pose: não há ângulo a decompor. O tonel VIRADO 180 graus (a crítica, 12) fica com o rumo + 180, a inclinação e a
 * rolagem com o sinal trocado (M·Ry(180) = Ry(180 - (rumo + 180))·Rx(-inclinação)·Rz(rolagem)).
 * <p>
 * O meio de cada seção fica em múltiplos de 1/4096 de bloco (QUANTUM): a ficha do bloco guarda o meio em float, relativo ao bloco, e
 * com isso o Carro que o jogo refaz (CarroBlockEntity.carro) é exatamente o da montagem (as células e o dono de cada uma, abaixo, saem
 * iguais). As juntas ficam a menos de 0,004 px (o AvioesBaseTest confere pela conta do jogo).
 * <p>
 * O DONO DE CADA CÉLULA (a crítica, 4): duas seções que se encostam num plano dentro de uma coluna ganhariam, as duas, as mesmas células
 * (a regra dos 3 em 16 raios da Pegada), e quebrar uma apagaria um pedaço da outra. Aqui cada célula do avião tem um dono só: o que tem
 * mais raios naquela coluna; no empate, o da ORDEM menor (a ordem da seção no avião, que a ficha do bloco guarda). O jogo usa a mesma
 * regra para achar o bloco do meio do pedaço quebrado e para desmontar (ParteDoCarro). Conta pura.
 */
public final class Montagem {
	/** O passo do meio das seções (blocos): exato em float com a parte inteira até 2048. */
	public static final double QUANTUM = 1.0 / 4096;
	/** O sal da escolha das variantes dos tonéis (a ficha de cada seção: o plano, 6.4). */
	public static final long SAL_FICHA = 0xCA77_0014L;
	/** A chance de o tonel ficar virado 180 graus (a crítica, 12; proposta do agente). */
	public static final double VIRADO = 0.5;

	private Montagem() {
	}

	/**
	 * A pose rígida de um grupo: o ponto de referência do espaço do avião (o chão debaixo do meio do tonel da asa, no avião de rodas)
	 * no mundo, e o rumo, a inclinação e a rolagem do grupo (a convenção do Carro).
	 */
	public record Pose(double x, double y, double z, float rumo, float inclinacao, float rolagem) {
		/** A rotação do grupo (a da Postura, sem o assento: a da seção de avião). */
		public Postura.Matriz matriz() {
			Postura.Matriz m = new Postura.Matriz();
			m.girarY(180 - this.rumo);
			m.girarX(this.inclinacao);
			m.girarZ(-this.rolagem);
			return m;
		}

		/** O ponto do espaço do avião (px) no mundo. */
		public double[] noMundo(double px, double py, double pz) {
			double[] w = this.matriz().noMundo(px / 16.0, py / 16.0, pz / 16.0);
			return new double[] {this.x + w[0], this.y + w[1], this.z + w[2]};
		}
	}

	/**
	 * Uma parte do avião: a seção (o papel, o meio, a rolagem a mais, o lado), o tipo (a variante do tonel resolvida), a ordem (o
	 * desempate do dono da célula), se está virada 180 graus (o tonel) e os acessórios que a montagem liga (a cinta de cada junta, o
	 * trem, a ponta curva e as carenagens do lado certo).
	 */
	public record Parte(FamiliaDeAviao.Secao secao, TipoDeCarro tipo, int ordem, boolean virada, int extras) {
	}

	/**
	 * O acabamento de uma seção: a cor, a cor 2 e a variante da pintura 2, a ferrugem, o vidro, as rodas, os amassados, a porta
	 * (aberta e faltando, -1: nenhuma) e os acessórios a mais e a menos (por cima dos da montagem).
	 */
	public record Acabamento(int cor, int cor2, int variante, int ferrugem, int vidro, int rodas, int amassado, int portaAberta, int portaFaltando,
			int extrasMais, int extrasMenos) {
		public static Acabamento simples(int cor, int cor2, int variante, int ferrugem, int vidro) {
			return new Acabamento(cor, cor2, variante, ferrugem, vidro, 0, 0, -1, -1, 0, 0);
		}

		public Acabamento comAmassado(int a) {
			return new Acabamento(this.cor, this.cor2, this.variante, this.ferrugem, this.vidro, this.rodas, a, this.portaAberta, this.portaFaltando,
					this.extrasMais, this.extrasMenos);
		}

		public Acabamento comExtras(int mais, int menos) {
			return new Acabamento(this.cor, this.cor2, this.variante, this.ferrugem, this.vidro, this.rodas, this.amassado, this.portaAberta,
					this.portaFaltando, this.extrasMais | mais, this.extrasMenos | menos);
		}

		public Acabamento comRodas(int r) {
			return new Acabamento(this.cor, this.cor2, this.variante, this.ferrugem, this.vidro, r, this.amassado, this.portaAberta, this.portaFaltando,
					this.extrasMais, this.extrasMenos);
		}

		public Acabamento comPorta(int aberta, int faltando) {
			return new Acabamento(this.cor, this.cor2, this.variante, this.ferrugem, this.vidro, this.rodas, this.amassado, aberta, faltando,
					this.extrasMais, this.extrasMenos);
		}
	}

	/**
	 * As partes do avião de 'toneis' tonéis: a variante de cada tonel ("a" ou "b") e se ele vira, pela semente (o sal da ficha), e os
	 * acessórios da montagem: a CINTA de cada junta da fuselagem (uma só por junta: a da ponta de trás da seção da frente; a do tonel
	 * virado é a "cinta_frente" dele), o trem, a ponta curva (a "_cima" na asa esquerda, a "_baixo" na direita, que é a esquerda girada
	 * 180 graus) e as carenagens do lado certo.
	 */
	public static List<Parte> partes(FamiliaDeAviao f, int toneis, boolean pontaCurva, long semente) {
		SplittableRandom q = new SplittableRandom(semente ^ SAL_FICHA * 0x9E3779B97F4A7C15L);
		List<FamiliaDeAviao.Secao> secoes = f.secoes(toneis);
		List<Parte> partes = new ArrayList<>();
		List<TipoDeCarro> variantes = f.toneis();
		for (int i = 0; i < secoes.size(); i++) {
			FamiliaDeAviao.Secao s = secoes.get(i);
			TipoDeCarro tipo = s.tipo();
			boolean virada = false;
			if (tipo == null) {
				tipo = variantes.get(q.nextInt(variantes.size()));
				virada = s.viravel() && q.nextDouble() < VIRADO;
			}
			int extras = 0;
			switch (s.papel()) {
				case NARIZ -> extras |= tipo.bit("trem");
				case TONEL_ASA -> extras |= tipo.bit("trem_e") | tipo.bit("trem_d");
				case ASA_INT -> extras |= tipo.bit(s.lado() < 0 ? "carenagens_baixo" : "carenagens_cima");
				case ASA_EXT -> {
					extras |= tipo.bit(s.lado() < 0 ? "carenagens_baixo" : "carenagens_cima");
					if (pontaCurva) {
						extras |= tipo.bit(s.lado() < 0 ? "ponta_curva_cima" : "ponta_curva_baixo");
					}
				}
				default -> {
				}
			}
			partes.add(new Parte(s, tipo, i, virada, extras));
		}
		// as cintas: uma por junta, na seção da frente (a ponta de trás dela: a "cinta_frente" se ela está virada)
		for (int i = 0; i + 1 < partes.size(); i++) {
			Parte a = partes.get(i);
			Parte b = partes.get(i + 1);
			if (!a.secao().papel().daFuselagem() || !b.secao().papel().daFuselagem()) {
				continue;
			}
			int bit = a.tipo().bit(a.virada() ? "cinta_frente" : "cinta_tras");
			partes.set(i, new Parte(a.secao(), a.tipo(), a.ordem(), a.virada(), a.extras() | bit));
		}
		return partes;
	}

	/** O valor no passo QUANTUM. */
	public static double quantizar(double v) {
		return Math.rint(v / QUANTUM) * QUANTUM;
	}

	/** O Carro da parte na pose do grupo, com o acabamento ('semente': a do avião; a da seção é ela com a ordem). */
	public static Carro carro(Parte p, Pose pose, Acabamento a, long semente) {
		FamiliaDeAviao.Secao s = p.secao();
		double[] w = pose.noMundo(s.x(), s.y(), s.z());
		float rumo = pose.rumo();
		float incl = pose.inclinacao();
		float rol = pose.rolagem() + s.rolagem();
		if (p.virada()) {
			rumo = rumo + 180;
			incl = -incl;
			rol = -pose.rolagem() + s.rolagem();
		}
		int extras = (p.extras() | a.extrasMais()) & ~a.extrasMenos();
		extras = TipoDeCarro.comVariantePintura2(extras, a.variante());
		return new Carro(p.tipo(), quantizar(w[0]), quantizar(w[2]), quantizar(w[1]), normalizar(rumo), incl, normalizar(rol), Postura.Apoio.CHAO, a.cor(),
				a.cor2(), a.ferrugem(), a.vidro(), a.rodas(), a.portaAberta(), a.portaFaltando(), a.amassado() & Amassado.ZONAS, extras, 0,
				semente ^ ((long) p.ordem() * 0x2545F4914F6CDD1DL));
	}

	/** O ângulo entre -180 e 180 (a rolagem do capotado fica perto de ±180: o Postura.Jeito lê o valor absoluto). */
	static float normalizar(float graus) {
		float g = graus % 360;
		if (g > 180) {
			g -= 360;
		} else if (g <= -180) {
			g += 360;
		}
		return g;
	}

	/** O avião inteiro: as partes e o Carro de cada uma, na mesma ordem. */
	public static List<Carro> montar(FamiliaDeAviao f, int toneis, boolean pontaCurva, long semente, Pose pose, Function<Parte, Acabamento> acabamento) {
		List<Carro> saida = new ArrayList<>();
		for (Parte p : partes(f, toneis, pontaCurva, semente)) {
			saida.add(carro(p, pose, acabamento.apply(p), semente));
		}
		return saida;
	}

	/** O meio do avião no mundo (o "grupo" da ficha do bloco: a distância do desenho conta dele). */
	public static double[] centro(FamiliaDeAviao f, int toneis, Pose pose) {
		double[] c = f.centro(toneis);
		return pose.noMundo(c[0], c[1], c[2]);
	}

	// ============================================================================================= o dono de cada célula

	/**
	 * Quem fica com a célula disputada: 'a' ganha de 'b' se tem mais raios na coluna, ou, no empate, a ordem menor. A mesma regra no
	 * jogo (ParteDoCarro) e aqui.
	 */
	public static boolean ganha(int raiosA, int ordemA, int raiosB, int ordemB) {
		return raiosA > raiosB || raiosA == raiosB && ordemA < ordemB;
	}

	/** A chave da célula (a do BlockPos). */
	public static long chave(int x, int y, int z) {
		return BlockPos.asLong(x, y, z);
	}

	/**
	 * As células de cada seção do avião, já com um dono só (a crítica, 4): para cada seção, o conjunto das chaves das células que são
	 * dela. 'ordens': a ordem de cada seção (a da Parte).
	 */
	public static List<Set<Long>> donos(List<Carro> secoes, int[] ordens) {
		Map<Long, int[]> melhor = new HashMap<>();
		List<List<long[]>> todas = new ArrayList<>();
		for (int i = 0; i < secoes.size(); i++) {
			List<long[]> lista = new ArrayList<>();
			for (int[] c : Pegada.celulasComRaios(secoes.get(i))) {
				long k = chave(c[0], c[1], c[2]);
				lista.add(new long[] {k, c[4]});
				int[] atual = melhor.get(k);
				if (atual == null || ganha(c[4], ordens[i], atual[1], ordens[atual[0]])) {
					melhor.put(k, new int[] {i, c[4]});
				}
			}
			todas.add(lista);
		}
		List<Set<Long>> saida = new ArrayList<>();
		for (int i = 0; i < secoes.size(); i++) {
			Set<Long> minhas = new HashSet<>();
			for (long[] c : todas.get(i)) {
				if (melhor.get(c[0])[0] == i) {
					minhas.add(c[0]);
				}
			}
			saida.add(minhas);
		}
		return saida;
	}

	/**
	 * As células que o desmontar da seção 'c' tira (ParteDoCarro.desmontar; 'ordem': a dela, Integer.MAX_VALUE sem grupo): as da
	 * Pegada dela ({x, y, z, altura, raios}), menos as que uma das 'vizinhas' (com as 'ordens' delas) também tem e ganha (a regra do
	 * dono, ganha: o mesmo que donos). Cada vizinha entra uma vez só, a Pegada dela com os raios num mapa (só nas colunas da seção), e
	 * só a que pode encostar: as colunas dela (o meio ± o raio da ficha, o canto mais longe das caixas; sem raio, ± ALCANCE) tocam as da
	 * seção. ⛑ 08/10/2026, a
	 * revisão do M4A2a: o desmontar refazia a Pegada inteira de cada vizinha para cada célula da seção (de 1.500 a 2.200 Pegadas por
	 * seção quebrada; de 46 a 143 ms na linha do servidor, com as 13 vizinhas do avião médio).
	 */
	public static List<int[]> queSaem(Carro c, int ordem, List<Carro> vizinhas, int[] ordens) {
		List<int[]> minhas = Pegada.celulasComRaios(c);
		if (vizinhas.isEmpty() || minhas.isEmpty()) {
			return minhas;
		}
		int x0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z0 = Integer.MAX_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int[] cel : minhas) {
			x0 = Math.min(x0, cel[0]);
			x1 = Math.max(x1, cel[0]);
			z0 = Math.min(z0, cel[2]);
			z1 = Math.max(z1, cel[2]);
		}
		List<Map<Long, Integer>> mapas = new ArrayList<>();
		List<Integer> ordensDelas = new ArrayList<>();
		for (int i = 0; i < vizinhas.size(); i++) {
			Carro o = vizinhas.get(i);
			double r = o.tipo().raio > 0 ? o.tipo().raio / 16.0 + 0.01 : TipoDeCarro.ALCANCE;
			if (Math.floor(o.x() + r) < x0 || Math.floor(o.x() - r) > x1 || Math.floor(o.z() + r) < z0 || Math.floor(o.z() - r) > z1) {
				continue;
			}
			Map<Long, Integer> raios = new HashMap<>();
			// só as colunas da vizinha que caem nas da seção (a Pegada dela recortada)
			for (int[] cel : Pegada.celulasComRaios(o, x0, x1, z0, z1)) {
				raios.put(chave(cel[0], cel[1], cel[2]), cel[4]);
			}
			mapas.add(raios);
			ordensDelas.add(ordens[i]);
		}
		List<int[]> saem = new ArrayList<>();
		for (int[] cel : minhas) {
			long k = chave(cel[0], cel[1], cel[2]);
			boolean deOutra = false;
			for (int j = 0; j < mapas.size() && !deOutra; j++) {
				Integer r = mapas.get(j).get(k);
				deOutra = r != null && ganha(r, ordensDelas.get(j), cel[4], ordem);
			}
			if (!deOutra) {
				saem.add(cel);
			}
		}
		return saem;
	}
}
