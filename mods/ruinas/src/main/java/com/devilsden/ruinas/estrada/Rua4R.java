package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.PecaDeRua;
import com.devilsden.ruinas.cidade.Obras3R;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.PostosDeSaude;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A RUA DA 4R (a decoração parte 3, a onda 4, a frente 4R, 10/11/2026; ⚑ os números são proposta do agente, para o dono julgar nas fotos):
 * as peças da 4R nas ruas das cidades, numa conta À PARTE da Sinalizacao, dos Bloqueios, da coleta e da Rua3R (que ela lê e não muda), com o
 * sal próprio (SAL_DA_RUA_4R, os canais 2600 a 2639), feita uma vez por cidade e guardada (o sitioDaVariacao do Rodovias); a Estrada chama o
 * construir depois da Rua3R. Na RegraDa4R de antes (e no mundo sem a parte 3), nada.
 * <ul>
 * <li>a FITA DE PREGOS (EM 4): em 35% dos bloqueios policiais, atravessada na faixa de quem chega (na rua, a mão dele; na avenida, a faixa
 * inteira do sentido), de 3 a 6 blocos antes do cone mais longe; esticada com a ponta do cabo do lado do meio-fio, meio recolhida
 * (sanfonada na ponta), arrastada torta na ponta, partida em dois pedaços; desbotada em 30%. O CONTRATO fitasDePregos para a 4C (o carro
 * da fila em cima dela, com os pneus no aro);</li>
 * <li>os ESTADOS DO CONE E DO CAVALETE (EM 6): o bloqueio pela metade (20%: a pilha de cones na calçada junto das viaturas: de 2, 3 ou 4, a
 * tombada, a com um caído ao lado); o cavalete com o pisca (45% dos bloqueios: os de pé, inteiro ou de lente quebrada); o partido (15%: um
 * só); o cone esmagado no bloqueio da viatura batida (um só). Os cones e os cavaletes das pontas das fitas da 3R ficam como estão;</li>
 * <li>o PILARETE e o FRADE (RU 32): a fila na frente de 40% dos prédios grandes da metrópole (o shopping, o hospital, a torre, o banco), na
 * coluna do meio-fio, de 3 a 8 a cada 2 blocos; 20% das esquinas das avenidas (2 ou 3; os frades em 35% delas); o torto, o arrancado, o
 * caído, o frade rachado e o rolado;</li>
 * <li>a OBRA PARADA (RU 36): a VALA (1 a cada ~4,5 km de rua: na calçada 60%, na meia faixa da pista 40%) de 1 de largo, 1 ou 2 de fundo e
 * 4 a 10 de comprido, com as MANILHAS (2 a 4, uma dentro da vala, uma rachada), o monte de terra, os cones e os cavaletes; e o TAPUME
 * cercando a frente de 10% dos lotes vazios das zonas do meio da metrópole (o tapume da 3R, com o portão e os cartazes). O CONTRATO
 * obrasParadas para a 4D (os miúdos: o carrinho de mão, o material de obra) e as RESERVAS para o Carros (a Frota e a calçada desviam);</li>
 * <li>o PRESO NO FIO (LA 39), a parte da rua: a pipa (inteira ou só a armação) presa no alto de 2,5% dos postes das ruas das vilas, o tênis e a
 * sacola pendurados debaixo do braço. O enfeite no vão da rede de madeira é da FichaDosFios; a pipa na árvore da praça, do Obras4R.</li>
 * </ul>
 */
public final class Rua4R {
	/** O sal da rua da 4R (os canais 2600 a 2639). */
	public static final long SAL_DA_RUA_4R = 0x0B3A_4E00_0004_2600L;
	static final long C_FITA = 2600, C_FITA_JEITO = 2601, C_METADE = 2602, C_PISCA = 2603, C_PARTIDO = 2604, C_ESMAGADO = 2605, C_PILARETE = 2606,
			C_FILA = 2607, C_ESQUINA = 2608, C_VALA = 2609, C_VALA_JEITO = 2610, C_MANILHA = 2611, C_TAPUME = 2612, C_PIPA = 2613, C_PIPA_JEITO = 2614,
			C_CONE_DA_OBRA = 2615, C_FILA_JEITO = 2616;

	/** As chances (⚑ as fichas): a fita no bloqueio, o pela metade, o pisca, o partido, a fila de pilaretes na frente, a esquina, o tapume, a pipa no poste. */
	public static final double FITA_NO_BLOQUEIO = 0.35, PELA_METADE = 0.20, COM_PISCA = 0.45, CAVALETE_PARTIDO = 0.15, PILARETE_NA_FRENTE = 0.40,
			PILARETE_NA_ESQUINA = 0.11, TAPUME_NO_LOTE = 0.10, PIPA_NO_POSTE = 0.025;
	/** A vala: uma a cada VALA_A_CADA blocos de rua (⚑ a ficha: 1 a cada 3 a 6 km; λ ≤ 0,4 por caminhada). */
	public static final double VALA_A_CADA = 4500;

	// ----------------------------------------------------------------------------------------------- as peças (a conta pura)
	/** O que a peça é. */
	public static final int FITA = 0, PILHA = 1, CAVALETE_COM_PISCA = 2, ESMAGADO = 3, PILARETE = 4, MANILHA = 5, MONTE = 6, TAPUME = 7, PIPA = 8,
			CAVALETE = 9, CONE = 10, VALA = 11;
	/** Como a peça se põe: no chão firme, trocando o bloco de hoje (o cone, o cavalete), cavando, no fundo da vala, no poste, o tapume de 2. */
	public static final int NO_CHAO = 0, TROCA = 1, CAVA = 2, NA_VALA = 3, NO_POSTE = 4, DE_DOIS = 5;

	/**
	 * Uma peça: a coluna, o que é, o rumo (0 norte, 1 leste, 2 sul, 3 oeste), o estado (o sentido é de cada coisa), a regra, a âncora (o poste
	 * da pipa: ax, az) e o alto (no poste: 0 ao lado do alto, 1 debaixo do braço; na vala: o fundo).
	 */
	public record Peca(int x, int z, int coisa, int rumo, int estado, int regra, int ax, int az, int alto) {
		Peca(int x, int z, int coisa, int rumo, int estado, int regra) {
			this(x, z, coisa, rumo, estado, regra, x, z, 0);
		}
	}

	/**
	 * O CONTRATO fitasDePregos (a 4R expõe, a 4C chama): o bloqueio, a rua, a estação da fita, o lado de e até (do meio da via), o sentido de
	 * quem chega (+1 anda para o fim do trecho), o jeito (0 esticada, 1 meio recolhida, 2 arrastada torta, 3 partida), o rumo da rua e as
	 * células ({x, z, forma}, de dentro para o meio-fio).
	 */
	public record FitaDePregos(Bloqueios.Bloqueio bloqueio, Trecho t, double estacao, double ladoDe, double ladoAte, int chegada, int jeito, int rumo,
			List<int[]> celulas) {
	}

	public enum TipoDaObra { VALA_NA_CALCADA, VALA_NA_PISTA, TAPUME }

	/**
	 * O CONTRATO obrasParadas (a 4R expõe, a 4D chama: os miúdos da obra): o tipo, a rua (null no tapume), as estações de e até (na vala), o
	 * lado (+1 ou −1), o retângulo da obra (x0, z0, x1, z1: a vala, ou a fileira do tapume), o rumo da rua (ou da frente do lote), o fundo da
	 * vala e as células livres em volta onde cabe um miúdo ({x, z}: a calçada junto da vala, o lote atrás do tapume).
	 */
	public record ObraParada(TipoDaObra tipo, Trecho t, double estacao0, double estacao1, int lado, int x0, int z0, int x1, int z1, int rumo, int fundo,
			List<int[]> livres) {
	}

	/** A cidade da 4R: as peças, as fitas de pregos, as obras, as reservas por rua; por chunk. */
	public static final class Cidade {
		final List<Peca> pecas = new ArrayList<>();
		final List<FitaDePregos> fitas = new ArrayList<>();
		final List<ObraParada> obras = new ArrayList<>();
		final Map<Long, List<double[]>> reservas = new HashMap<>();
		final Map<Long, List<Peca>> pecasPorChunk = new HashMap<>();
		/** As contagens por onde (os testes e o /dd). */
		public final Map<String, Integer> conta = new java.util.TreeMap<>();

		void indexar() {
			for (Peca p : this.pecas) {
				this.pecasPorChunk.computeIfAbsent(Rua3R.chave(p.x() >> 4, p.z() >> 4), k -> new ArrayList<>()).add(p);
			}
		}

		public List<Peca> pecas() {
			return this.pecas;
		}

		public List<FitaDePregos> fitas() {
			return this.fitas;
		}

		public List<ObraParada> obras() {
			return this.obras;
		}
	}

	static final class Cache {
		final Map<Long, Cidade> cidades = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Cidade> mais) {
				return this.size() > 48;
			}
		};
	}

	private Rua4R() {
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DA_RUA_4R ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	// ============================================================================================ as entradas
	/** A 4R da cidade (vila ou metrópole), feita uma vez e guardada; vazia fora da 4R. */
	public static Cidade daCidade(Rodovias r, Povoado c) {
		if (!RegraDa4R.ativa()) {
			return new Cidade();
		}
		Cache cache = r.sitioDaVariacao(Cache.class, x -> new Cache());
		synchronized (cache.cidades) {
			Cidade feita = cache.cidades.get(c.semente());
			if (feita != null) {
				return feita;
			}
		}
		Cidade nova = new Planejador(r, c).planejar();
		synchronized (cache.cidades) {
			Cidade antes = cache.cidades.putIfAbsent(c.semente(), nova);
			return antes != null ? antes : nova;
		}
	}

	/** O CONTRATO fitasDePregos da cidade (a 4C: o carro da fila em cima, os pneus no aro). */
	public static List<FitaDePregos> fitasDePregos(Rodovias r, Povoado cidade) {
		return daCidade(r, cidade).fitas();
	}

	/** O CONTRATO obrasParadas da cidade (a 4D: os miúdos da obra parada). */
	public static List<ObraParada> obrasParadas(Rodovias r, Povoado cidade) {
		return daCidade(r, cidade).obras();
	}

	/**
	 * As RESERVAS da 4R na rua ({estação de, até, lado de, até}: a vala na pista e a da calçada), para o Carros (a Frota e a calçada) descartar o
	 * carro e a moto que cairiam nelas; vazio fora da 4R e na rodovia.
	 */
	public static List<double[]> reservas(Rodovias r, Trecho t) {
		if (!RegraDa4R.ativa() || !t.rua() || t.ferrovia() || t.comprimento() < 44 || dado(t.semente(), 0, C_VALA) >= t.comprimento() / VALA_A_CADA) {
			return List.of();
		}
		for (Povoado no : r.povoados().nosPerto(t.a().x(), t.a().z(), 1)) {
			if ((no.tipo() == Povoados.Tipo.VILA || no.tipo() == Povoados.Tipo.METROPOLE) && no.distancia(t.a().x(), t.a().z()) <= no.raio() + 8
					&& r.sinalizacao(no).temARua(t)) {
				// a conta barata (12/11/2026: a 1ª conta da queda pagava a 4R da cidade inteira pela Frota, 421,9 ms contra a trava de 300): o
				// retângulo de cada uma das 8 tentativas da vala desta rua, pelo sorteio da rua só, sem o plano da cidade. A vala feita é uma
				// delas; as outras só tiram um carro a mais (o Frente4RTest confere que cada vala cabe numa reserva)
				List<double[]> l = new ArrayList<>();
				for (int k = 0; k < 8; k++) {
					double[] q = retanguloDaVala(t, Povoados.mistura(t.semente() ^ (k + 1) * 0x9E37L));
					if (q != null) {
						l.add(new double[] {q[0] - 2, q[1] + 2, q[2], q[3]});
					}
				}
				return l;
			}
		}
		return List.of();
	}

	/**
	 * O retângulo da vala da tentativa sv ({estação de, até, lado de, até}), o mesmo sorteio e a mesma conta do Planejador.vala (de pista ou de
	 * calçada, o lado, o comprimento, o começo), ou null quando a rua não tem folga: a conta pura das reservas.
	 */
	static double[] retanguloDaVala(Trecho t, long sv) {
		boolean naPista = dado(sv, 1, C_VALA_JEITO) < 0.40;
		int lado = dado(sv, 2, C_VALA_JEITO) < 0.5 ? 1 : -1;
		int comprimento = naPista ? 4 + (int) (dado(sv, 3, C_VALA_JEITO) * 5) : 4 + (int) (dado(sv, 3, C_VALA_JEITO) * 7);
		double folga = t.comprimento() - 28 - comprimento;
		if (folga <= 0) {
			return null;
		}
		double s0 = 14 + dado(sv, 5, C_VALA_JEITO) * folga;
		double s1 = s0 + comprimento;
		Via via = t.via();
		double colVala = lado * (naPista ? via.meiaPista - 0.5 : via.meiaPista + 1.5);
		double colManilha = lado * (via.meiaPista + 0.5);
		double colMonte = lado * (naPista ? via.meiaPista + 1.5 : via.meiaPista + 0.5);
		double colCone = lado * (via.meiaPista - 1.5);
		double lMin = Math.min(Math.min(colVala, colManilha), naPista ? colCone : colVala) - 0.6;
		double lMax = Math.max(Math.max(colVala, colManilha), naPista ? colCone : colVala) + 0.6;
		if (naPista) {
			lMin = Math.min(lMin, colMonte - 0.6);
			lMax = Math.max(lMax, colMonte + 0.6);
		}
		return new double[] {s0, s1, lMin, lMax};
	}

	// ============================================================================================ o planejador da cidade
	private static final class Planejador {
		final Rodovias r;
		final Povoado c;
		final boolean metropole;
		final Sinalizacao s;
		final Bloqueios bq;
		final List<Trecho> ruas;
		final List<Predio> predios;
		final List<PostosDeSaude.LoteVazio> vazios;
		final QuedaNaMetropole.Plano queda;
		final Set<Long> ocupadas = new HashSet<>();
		/** As pontas das fitas da 3R (o cone e o cavalete que seguram a fita: ficam como estão). */
		final Set<Long> pontas3R = new HashSet<>();
		final Cidade feita = new Cidade();

		Planejador(Rodovias r, Povoado c) {
			this.r = r;
			this.c = c;
			this.metropole = c.tipo() == Povoados.Tipo.METROPOLE;
			this.s = r.sinalizacao(c);
			this.bq = r.bloqueios(c);
			this.ruas = this.metropole ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			this.predios = this.metropole ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
			this.vazios = this.metropole ? r.plantaDaMetropole(c).lotesVazios() : r.planta(c).lotesVazios();
			this.queda = this.metropole ? r.plantaDaMetropole(c).queda() : null;
			for (List<Objeto> l : List.of(this.s.objetos(), this.s.parte3(), this.s.parte2R())) {
				for (Objeto o : l) {
					for (Bloco b : o.blocos()) {
						this.ocupadas.add(Rua3R.chave(b.x(), b.z()));
					}
				}
			}
			for (Bloqueios.Bloqueio b : this.bq.lista()) {
				for (Bloco k : b.blocos()) {
					this.ocupadas.add(Rua3R.chave(k.x(), k.z()));
				}
			}
			for (PontosDeColeta.Ponto p : PontosDeColeta.plano(r, c).pontos()) {
				int lados = p.tipo() == PontosDeColeta.Tipo.ENTULHO ? 3 : 1;
				for (int i = -1; i <= lados; i++) {
					for (int j = -1; j <= lados; j++) {
						this.ocupadas.add(Rua3R.chave(p.x() + i, p.z() + j));
					}
				}
			}
			Rua3R.Cidade c3 = Rua3R.daCidade(r, c);
			for (Rua3R.Peca p : c3.pecas()) {
				this.ocupadas.add(Rua3R.chave(p.x(), p.z()));
			}
			for (Rua3R.Fita f : c3.fitas()) {
				this.pontas3R.add(Rua3R.chave(f.ax(), f.az()));
				this.pontas3R.add(Rua3R.chave(f.bx(), f.bz()));
				this.ocupadas.add(Rua3R.chave(f.ax(), f.az()));
				this.ocupadas.add(Rua3R.chave(f.bx(), f.bz()));
			}
		}

		Cidade planejar() {
			this.bloqueios();
			if (this.metropole) {
				this.pilaretesNasFrentes();
				this.pilaretesNasEsquinas();
				this.tapumes();
			}
			this.valas();
			if (!this.metropole) {
				this.pipasNosPostes();
			}
			this.feita.indexar();
			return this.feita;
		}

		void contar(String onde) {
			this.feita.conta.merge(onde, 1, Integer::sum);
		}

		void por(Peca p) {
			this.feita.pecas.add(p);
			this.ocupadas.add(Rua3R.chave(p.x(), p.z()));
		}

		boolean naQueda(int x, int z) {
			if (this.queda == null) {
				return false;
			}
			QuedaNaMetropole.Zona zona = this.queda.zona(x, z);
			return zona != QuedaNaMetropole.Zona.FORA;
		}

		/** A célula (x, z) na faixa dada da rua t, livre (nada da conta de antes nela) e fora da queda. */
		boolean serve(Trecho t, int x, int z, Leito.Faixa faixa) {
			Leito le = Leito.em(List.of(t), x, z);
			return le != null && le.faixa() == faixa && !this.ocupadas.contains(Rua3R.chave(x, z)) && !this.naQueda(x, z);
		}

		static int[] celula(Trecho t, double s, double lado) {
			double[] w = Bloqueios.ponto(t, s, lado);
			return new int[] {(int) Math.floor(w[0]), (int) Math.floor(w[1])};
		}

		// ------------------------------------------------------------------------------------- os bloqueios: a fita de pregos e os estados
		void bloqueios() {
			for (Bloqueios.Bloqueio b : this.bq.lista()) {
				if (b.tipo() != Bloqueios.Tipo.POLICIA) {
					continue;
				}
				long sb = Povoados.mistura(b.t().semente() ^ Double.doubleToLongBits(b.estacao()));
				this.contar("bloqueio visto");
				if (dado(sb, 0, C_FITA) < FITA_NO_BLOQUEIO) {
					this.fitaDePregos(b, sb);
				}
				if (dado(sb, 0, C_METADE) < PELA_METADE) {
					this.pelaMetade(b, sb);
				}
				this.cavaletes(b, sb);
				this.esmagado(b, sb);
			}
		}

		void fitaDePregos(Bloqueios.Bloqueio b, long sb) {
			Trecho t = b.t();
			// os cones de cada lado: o de quem chega no sentido +1 fica antes do meio (a estação menor)
			List<double[]> mais = new ArrayList<>();
			List<double[]> menos = new ArrayList<>();
			for (Bloco k : b.blocos()) {
				if (k.coisa() != Coisa.CONE) {
					continue;
				}
				Posicao q = Povoados.posicao(t, k.x() + 0.5, k.z() + 0.5);
				if (q != null) {
					(q.estacao() < b.estacao() ? mais : menos).add(new double[] {q.estacao(), q.lado()});
				}
			}
			int chegada;
			if (!mais.isEmpty() && !menos.isEmpty()) {
				chegada = dado(sb, 1, C_FITA) < 0.5 ? 1 : -1;
			} else if (!mais.isEmpty()) {
				chegada = 1;
			} else if (!menos.isEmpty()) {
				chegada = -1;
			} else {
				return;
			}
			List<double[]> cones = chegada > 0 ? mais : menos;
			double longe = chegada > 0 ? Double.MAX_VALUE : -Double.MAX_VALUE;
			double l0 = Double.MAX_VALUE;
			double l1 = -Double.MAX_VALUE;
			for (double[] q : cones) {
				longe = chegada > 0 ? Math.min(longe, q[0]) : Math.max(longe, q[0]);
				l0 = Math.min(l0, q[1]);
				l1 = Math.max(l1, q[1]);
			}
			Via via = t.via();
			double de;
			double ate;
			if (via == Via.AVENIDA) {
				de = l0;
				ate = l1;
			} else {
				de = chegada > 0 ? 0.3 : -(via.meiaPista - 0.2);
				ate = chegada > 0 ? via.meiaPista - 0.2 : -0.3;
			}
			// o meio-fio fica do lado de |lado| maior: as células vão de dentro para fora
			boolean paraMais = Math.abs(ate) >= Math.abs(de);
			double dentro = paraMais ? de : ate;
			double fora = paraMais ? ate : de;
			if (Math.abs(fora - dentro) < 0.5) {
				return;
			}
			double passo = 0.5 * Math.signum(fora - dentro);
			int antes = 3 + (int) (dado(sb, 2, C_FITA) * 4);
			double[] dir = Povoados.direcaoNaEstacao(t, Math.max(0, Math.min(t.comprimento(), longe)));
			int rumoDaRua = Sinalizacao.rumo(dir[0], dir[1]);
			for (int tentativa = 0; tentativa < 3; tentativa++) {
				double sf = longe - chegada * (antes + tentativa);
				if (sf < 4 || sf > t.comprimento() - 4) {
					continue;
				}
				List<int[]> cel = new ArrayList<>();
				Set<Long> vistas = new HashSet<>();
				boolean cabe = true;
				for (double l = dentro; cabe && Math.abs(l - dentro) <= Math.abs(fora - dentro) + 1e-9; l += passo) {
					int[] x = celula(t, sf, l);
					if (!vistas.add(Rua3R.chave(x[0], x[1]))) {
						continue;
					}
					Leito le = Leito.em(List.of(t), x[0], x[1]);
					if (le == null || le.faixa() != Leito.Faixa.PISTA) {
						continue;
					}
					cabe = !this.ocupadas.contains(Rua3R.chave(x[0], x[1])) && !this.naQueda(x[0], x[1]);
					cel.add(x);
				}
				if (!cabe || cel.size() < 2) {
					continue;
				}
				// o jeito: 0 esticada (40%), 1 meio recolhida (20%), 2 arrastada torta (20%), 3 partida (20%)
				double u = dado(sb, 3, C_FITA_JEITO);
				int jeito = u < 0.40 ? 0 : u < 0.60 ? 1 : u < 0.80 ? 2 : 3;
				boolean desbotada = dado(sb, 4, C_FITA_JEITO) < 0.30;
				int[] a = cel.get(0);
				int[] o = cel.get(cel.size() - 1);
				int rumoFora = Sinalizacao.rumo(o[0] - a[0], o[1] - a[1]);
				int frente = (rumoFora + 3) & 3;
				if (((frente - rumoDaRua) & 1) != 0) {
					frente = rumoDaRua;
				}
				List<int[]> feitas = new ArrayList<>();
				int n = cel.size();
				int partida = n / 2;
				for (int i = 0; i < n; i++) {
					int forma = BlocosDa4R.FITA_ESTICADA;
					boolean ultima = i == n - 1;
					if (jeito == 3 && i == partida + 1 && !ultima) {
						continue;
					}
					if (ultima) {
						forma = jeito == 1 ? BlocosDa4R.FITA_SANFONADA : jeito == 2 ? BlocosDa4R.FITA_TORTA : BlocosDa4R.FITA_PONTA;
					} else if (jeito == 3 && i == partida) {
						forma = BlocosDa4R.FITA_PARTIDA;
					}
					int[] x = cel.get(i);
					int rumo = ultima ? frente : rumoDaRua;
					this.por(new Peca(x[0], x[1], FITA, rumo, forma | (desbotada ? 8 : 0), NO_CHAO));
					feitas.add(new int[] {x[0], x[1], forma});
				}
				this.feita.fitas.add(new FitaDePregos(b, t, sf, Math.min(de, ate), Math.max(de, ate), chegada, jeito, rumoDaRua, List.copyOf(feitas)));
				this.contar("fita de pregos, " + new String[] {"esticada", "meio recolhida", "arrastada torta", "partida"}[jeito]);
				if (desbotada) {
					this.contar("fita de pregos desbotada");
				}
				return;
			}
			this.contar("fita de pregos sem lugar");
		}

		/** O bloqueio pela metade: a pilha de cones na calçada, junto das viaturas (a do lado sorteado; a outra se não couber). */
		void pelaMetade(Bloqueios.Bloqueio b, long sb) {
			Trecho t = b.t();
			int lado0 = dado(sb, 1, C_METADE) < 0.5 ? 1 : -1;
			double[] dir = Povoados.direcaoNaEstacao(t, b.estacao());
			int rumoDaRua = Sinalizacao.rumo(dir[0], dir[1]);
			for (int k = 0; k < 6; k++) {
				int lado = k % 2 == 0 ? lado0 : -lado0;
				double si = b.estacao() + (k / 2 - 1) * 1.5 + (dado(sb, 2, C_METADE) - 0.5);
				double col = lado * (t.via().meiaPista + 0.5 + (k >= 4 ? 1 : 0));
				int[] x = celula(t, si, col);
				if (!this.serve(t, x[0], x[1], Leito.Faixa.CALCADA) || PostesDeLuz.perto(t, this.r.desgaste(), si, lado, 1.2)) {
					continue;
				}
				double u = dado(sb, 3, C_METADE);
				int forma = u < 0.25 ? BlocosDa4R.PILHA_2 : u < 0.50 ? BlocosDa4R.PILHA_3 : u < 0.70 ? BlocosDa4R.PILHA_4 : u < 0.85
						? BlocosDa4R.PILHA_TOMBADA : BlocosDa4R.PILHA_COM_UM_CAIDO;
				this.por(new Peca(x[0], x[1], PILHA, (rumoDaRua + (int) (dado(sb, 4, C_METADE) * 4)) & 3, forma, NO_CHAO));
				this.contar("bloqueio pela metade");
				this.contar("pilha " + new String[] {"de 2", "de 3", "de 4", "tombada", "com um caído"}[forma]);
				return;
			}
		}

		/** O cavalete com o pisca (inteiro ou de lente quebrada) e o partido (um só), nos de pé que não seguram fita. */
		void cavaletes(Bloqueios.Bloqueio b, long sb) {
			boolean pisca = dado(sb, 0, C_PISCA) < COM_PISCA;
			boolean partido = dado(sb, 0, C_PARTIDO) < CAVALETE_PARTIDO;
			if (!pisca && !partido) {
				return;
			}
			List<Bloco> dePe = new ArrayList<>();
			for (Bloco k : b.blocos()) {
				if (k.coisa() == Coisa.CAVALETE && k.estado() == 0 && !this.pontas3R.contains(Rua3R.chave(k.x(), k.z()))) {
					dePe.add(k);
				}
			}
			int quebrar = partido && !dePe.isEmpty() ? (int) (dado(sb, 1, C_PARTIDO) * dePe.size()) : -1;
			for (int i = 0; i < dePe.size(); i++) {
				Bloco k = dePe.get(i);
				int forma;
				if (i == quebrar) {
					forma = BlocosDa4R.CAVALETE_PARTIDO;
					this.contar("cavalete partido");
				} else if (pisca && dado(sb, 10 + i, C_PISCA) < 0.6) {
					forma = dado(sb, 30 + i, C_PISCA) < 0.75 ? BlocosDa4R.CAVALETE_PISCA : BlocosDa4R.CAVALETE_PISCA_QUEBRADO;
					this.contar(forma == BlocosDa4R.CAVALETE_PISCA ? "cavalete com o pisca" : "cavalete com o pisca quebrado");
				} else {
					continue;
				}
				this.feita.pecas.add(new Peca(k.x(), k.z(), CAVALETE_COM_PISCA, k.rumo(), forma, TROCA));
			}
		}

		/** O cone esmagado no bloqueio da viatura batida (um só: o caído, ou um de pé que não segura fita). */
		void esmagado(Bloqueios.Bloqueio b, long sb) {
			boolean batida = false;
			for (Bloqueios.Veiculo v : b.veiculos()) {
				batida |= v.papel() == Bloqueios.Papel.VIATURA_BATIDA;
			}
			if (!batida || dado(sb, 0, C_ESMAGADO) >= 0.7) {
				return;
			}
			Bloco escolhido = null;
			for (Bloco k : b.blocos()) {
				if (k.coisa() == Coisa.CONE && !this.pontas3R.contains(Rua3R.chave(k.x(), k.z())) && (escolhido == null || k.estado() == 1 && escolhido.estado() == 0)) {
					escolhido = k;
				}
			}
			if (escolhido != null) {
				this.feita.pecas.add(new Peca(escolhido.x(), escolhido.z(), ESMAGADO, escolhido.rumo(), BlocosDa4R.CONE_ESMAGADO, TROCA));
				this.contar("cone esmagado");
			}
		}

		// ------------------------------------------------------------------------------------- os pilaretes e os frades
		/** O estado de um pilarete da fila: o do jeito da fila, ou (pelo dado) torto, arrancado, caído; o frade rachado. */
		static int pilarete(int base, double u) {
			if (base >= BlocosDa4R.FRADE_CONE) {
				return u < 0.15 ? BlocosDa4R.FRADE_RACHADO : base;
			}
			return u < 0.08 ? BlocosDa4R.PILARETE_TORTO : u < 0.14 ? BlocosDa4R.PILARETE_ARRANCADO : u < 0.18 ? BlocosDa4R.PILARETE_CAIDO : base;
		}

		/** O jeito da fila: o pilarete listrado, o cinza, o frade de cone, de bola ou de cilindro. */
		static int jeitoDaFila(double u, boolean frades) {
			if (frades) {
				return u < 0.4 ? BlocosDa4R.FRADE_CONE : u < 0.7 ? BlocosDa4R.FRADE_BOLA : BlocosDa4R.FRADE_CILINDRO;
			}
			return u < 0.6 ? BlocosDa4R.PILARETE_LISTRADO : BlocosDa4R.PILARETE_CINZA;
		}

		/** A fila de pilaretes na coluna do meio-fio, de s0 a cada 2 blocos (n deles); diz quantos ficaram. */
		int fila(Trecho t, double s0, int sentido, int n, int lado, long semente, String onde, boolean frades) {
			double[] dir = Povoados.direcaoNaEstacao(t, Math.max(0, Math.min(t.comprimento(), s0)));
			int rumoDaRua = Sinalizacao.rumo(dir[0], dir[1]);
			int base = jeitoDaFila(dado(semente, 0, C_FILA), frades);
			int feitos = 0;
			for (int i = 0; i < n; i++) {
				double si = s0 + sentido * 2.0 * i;
				if (si < 3 || si > t.comprimento() - 3) {
					continue;
				}
				double col = lado * (t.via().meiaPista + 0.5);
				int estado = pilarete(base, dado(semente, 10 + i, C_FILA_JEITO));
				// o frade rolado: a meia bola um bloco fora da fila (para o lado do lote)
				if (base == BlocosDa4R.FRADE_BOLA && dado(semente, 40 + i, C_FILA_JEITO) < 0.10) {
					col = lado * (t.via().meiaPista + 1.5);
					estado = BlocosDa4R.FRADE_ROLADO;
				}
				int[] x = celula(t, si, col);
				if (!this.serve(t, x[0], x[1], Leito.Faixa.CALCADA) || PostesDeLuz.perto(t, this.r.desgaste(), si, lado, 1.2)
						|| this.r.desgaste().destruido(t, si)) {
					continue;
				}
				int rumo = estado == BlocosDa4R.PILARETE_CAIDO || estado == BlocosDa4R.PILARETE_TORTO
						? (int) (dado(semente, 20 + i, C_FILA) * 4) : rumoDaRua;
				this.por(new Peca(x[0], x[1], PILARETE, rumo, estado, NO_CHAO));
				this.contar("pilarete " + nomeDoPilarete(estado));
				feitos++;
			}
			if (feitos > 0) {
				this.contar(onde);
			}
			return feitos;
		}

		static String nomeDoPilarete(int estado) {
			return new String[] {"listrado", "cinza", "torto", "arrancado", "caído", "frade de cone", "frade de bola", "frade de cilindro", "frade rachado",
				"frade rolado"}[estado];
		}

		/** A fila na frente dos prédios grandes da metrópole (o shopping, o hospital, a torre, o banco), centrada na fachada. */
		void pilaretesNasFrentes() {
			for (Predio p : this.predios) {
				if (p.tipo() != Predio.Tipo.SHOPPING && p.tipo() != Predio.Tipo.HOSPITAL && p.tipo() != Predio.Tipo.TORRE && p.tipo() != Predio.Tipo.BANCO) {
					continue;
				}
				this.contar("prédio grande visto");
				if (dado(p.semente(), 0, C_PILARETE) >= PILARETE_NA_FRENTE) {
					continue;
				}
				Object[] achada = ruaDaFachada(p, this.ruas);
				if (achada == null) {
					continue;
				}
				Trecho t = (Trecho) achada[0];
				Posicao pos = (Posicao) achada[1];
				int n = 3 + (int) (dado(p.semente(), 1, C_PILARETE) * 6);
				double s0 = pos.estacao() - (n - 1);
				this.fila(t, s0, 1, n, pos.lado() >= 0 ? 1 : -1, Povoados.mistura(p.semente() ^ SAL_DA_RUA_4R), "pilaretes na frente " + nome(p.tipo()),
						false);
			}
		}

		static String nome(Predio.Tipo t) {
			return switch (t) {
				case SHOPPING -> "do shopping";
				case HOSPITAL -> "do hospital";
				case TORRE -> "da torre";
				default -> "do banco";
			};
		}

		/** As esquinas das avenidas: 2 ou 3 junto da ponta do trecho, de cada lado (os frades em 35%). */
		void pilaretesNasEsquinas() {
			for (Trecho t : this.ruas) {
				if (t.via() != Via.AVENIDA || t.comprimento() < 24) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					if (dado(t.semente(), k, C_ESQUINA) >= PILARETE_NA_ESQUINA) {
						continue;
					}
					boolean fim = k >= 2;
					int lado = (k & 1) == 0 ? 1 : -1;
					int n = 2 + (dado(t.semente(), 10 + k, C_ESQUINA) < 0.5 ? 1 : 0);
					boolean frades = dado(t.semente(), 20 + k, C_ESQUINA) < 0.35;
					double s0 = fim ? t.comprimento() - 3.5 : 3.5;
					this.fila(t, s0, fim ? -1 : 1, n, lado, Povoados.mistura(t.semente() ^ k * 0x51L), frades ? "frades na esquina" : "pilaretes na esquina",
							frades);
				}
			}
		}

		/** A rua da fachada do prédio (a paralela mais perto do meio dela) e a posição do meio nela (a conta da 3R). */
		static Object[] ruaDaFachada(Predio p, List<Trecho> ruas) {
			int cx = (p.x0() + p.x1()) / 2;
			int cz = (p.z0() + p.z1()) / 2;
			int[] f = switch (p.frente()) {
				case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
				case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
				case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
				case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
			};
			Trecho rua = null;
			Posicao pos = null;
			for (Trecho t : ruas) {
				Posicao q = Povoados.posicao(t, f[0] + 0.5, f[1] + 0.5);
				boolean paralela = t.a().x() == t.b().x() ? f[2] != 0 : f[3] != 0;
				if (q == null || !paralela || Math.abs(q.lado()) > t.via().borda + 3 || q.estacao() <= 0 || q.estacao() >= t.comprimento()) {
					continue;
				}
				if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
					rua = t;
					pos = q;
				}
			}
			return rua == null ? null : new Object[] {rua, pos};
		}

		// ------------------------------------------------------------------------------------- a obra parada: a vala e o tapume
		void valas() {
			for (Trecho t : this.ruas) {
				if (t.ferrovia() || t.comprimento() < 44) {
					continue;
				}
				this.contar("rua vista");
				if (dado(t.semente(), 0, C_VALA) >= t.comprimento() / VALA_A_CADA) {
					continue;
				}
				boolean feita = false;
				for (int k = 0; k < 8 && !feita; k++) {
					feita = this.vala(t, Povoados.mistura(t.semente() ^ (k + 1) * 0x9E37L));
				}
				if (!feita) {
					this.contar("vala sem lugar");
				}
			}
		}

		boolean vala(Trecho t, long sv) {
			boolean naPista = dado(sv, 1, C_VALA_JEITO) < 0.40;
			int lado = dado(sv, 2, C_VALA_JEITO) < 0.5 ? 1 : -1;
			int comprimento = naPista ? 4 + (int) (dado(sv, 3, C_VALA_JEITO) * 5) : 4 + (int) (dado(sv, 3, C_VALA_JEITO) * 7);
			int fundo = dado(sv, 4, C_VALA_JEITO) < 0.3 ? 2 : 1;
			double folga = t.comprimento() - 28 - comprimento;
			if (folga <= 0) {
				return false;
			}
			double s0 = 14 + dado(sv, 5, C_VALA_JEITO) * folga;
			double s1 = s0 + comprimento;
			Via via = t.via();
			double colVala = lado * (naPista ? via.meiaPista - 0.5 : via.meiaPista + 1.5);
			double colManilha = lado * (via.meiaPista + 0.5);
			double colMonte = lado * (naPista ? via.meiaPista + 1.5 : via.meiaPista + 0.5);
			double colCone = lado * (via.meiaPista - 1.5);
			double lMin = Math.min(Math.min(colVala, colManilha), naPista ? colCone : colVala) - 0.6;
			double lMax = Math.max(Math.max(colVala, colManilha), naPista ? colCone : colVala) + 0.6;
			if (naPista) {
				lMin = Math.min(lMin, colMonte - 0.6);
				lMax = Math.max(lMax, colMonte + 0.6);
			}
			for (double si = s0 - 3; si <= s1 + 3; si += 1) {
				if (this.r.desgaste().destruido(t, si) || PostesDeLuz.perto(t, this.r.desgaste(), si, lado, 1.2)) {
					return false;
				}
			}
			for (Sinalizacao.Ponto po : this.s.pontosDeOnibus(t)) {
				if (po.lado() == lado && po.estacao() < s1 + 4 && po.estacao() + po.comprimento() > s0 - 4) {
					return false;
				}
			}
			for (List<double[]> rs : List.of(this.s.reservas(t), this.bq.reservas(t))) {
				for (double[] res : rs) {
					if (res[0] < s1 + 3 && res[1] > s0 - 3 && res[2] < lMax && res[3] > lMin) {
						return false;
					}
				}
			}
			for (ObraParada o : this.feita.obras) {
				if (o.t() == t) {
					return false;
				}
			}
			double[] dir = Povoados.direcaoNaEstacao(t, (s0 + s1) / 2);
			int rumoDaRua = Sinalizacao.rumo(dir[0], dir[1]);
			Leito.Faixa faixaDaVala = naPista ? Leito.Faixa.PISTA : Leito.Faixa.CALCADA;
			List<Peca> minhas = new ArrayList<>();
			Set<Long> usadas = new HashSet<>();
			List<int[]> celulasDaVala = new ArrayList<>();
			for (int i = 0; i < comprimento; i++) {
				int[] x = celula(t, s0 + i + 0.5, colVala);
				if (!usadas.add(Rua3R.chave(x[0], x[1]))) {
					continue;
				}
				if (!this.serve(t, x[0], x[1], faixaDaVala)) {
					return false;
				}
				celulasDaVala.add(x);
				minhas.add(new Peca(x[0], x[1], VALA, rumoDaRua, 0, CAVA, x[0], x[1], fundo));
			}
			if (celulasDaVala.size() < 4) {
				return false;
			}
			// a manilha dentro da vala (a 2ª célula) e as de fora, em fila na coluna do meio-fio da calçada
			int manilhas = 2 + (int) (dado(sv, 6, C_MANILHA) * 3);
			int[] dentro = celulasDaVala.get(1);
			minhas.add(new Peca(dentro[0], dentro[1], MANILHA, rumoDaRua, dado(sv, 7, C_MANILHA) < 0.3 ? BlocosDa4R.MANILHA_RACHADA : BlocosDa4R.MANILHA_INTEIRA,
					NA_VALA));
			List<int[]> livres = new ArrayList<>();
			for (int i = 0; i < manilhas - 1; i++) {
				int[] x = celula(t, s0 + 1.5 + i, colManilha);
				if (!usadas.add(Rua3R.chave(x[0], x[1])) || !this.serve(t, x[0], x[1], Leito.Faixa.CALCADA)) {
					continue;
				}
				double u = dado(sv, 10 + i, C_MANILHA);
				int forma = i == 0 ? BlocosDa4R.MANILHA_RACHADA : u < 0.55 ? BlocosDa4R.MANILHA_INTEIRA : u < 0.8 ? BlocosDa4R.MANILHA_BOLSA
						: BlocosDa4R.MANILHA_QUEBRADA;
				minhas.add(new Peca(x[0], x[1], MANILHA, rumoDaRua, forma, NO_CHAO));
			}
			// o monte de terra tirada (2 colunas), junto do fim da vala
			for (int i = 0; i < 2; i++) {
				int[] x = celula(t, s1 - 1.5 + i, colMonte);
				if (usadas.add(Rua3R.chave(x[0], x[1])) && this.serve(t, x[0], x[1], Leito.Faixa.CALCADA)) {
					minhas.add(new Peca(x[0], x[1], MONTE, 0, 0, NO_CHAO));
				}
			}
			// os cones e os cavaletes: na pista, os cavaletes nas pontas da vala e os cones ao longo dela, do lado de dentro; na calçada, um cone em
			// cada ponta e o cavalete atravessado numa delas
			int quedas = 0;
			if (naPista) {
				for (int fimDaVala : new int[] {0, 1}) {
					int[] x = celula(t, fimDaVala == 0 ? s0 - 0.5 : s1 + 0.5, colVala);
					if (usadas.add(Rua3R.chave(x[0], x[1])) && this.serve(t, x[0], x[1], Leito.Faixa.PISTA)) {
						minhas.add(new Peca(x[0], x[1], CAVALETE, rumoDaRua, 0, NO_CHAO));
					}
				}
				for (double si = s0 + 0.5; si < s1; si += 2) {
					int[] x = celula(t, si, colCone);
					if (usadas.add(Rua3R.chave(x[0], x[1])) && this.serve(t, x[0], x[1], Leito.Faixa.PISTA)) {
						boolean caido = dado(sv, (long) (si * 10), C_CONE_DA_OBRA) < 0.2;
						quedas += caido ? 1 : 0;
						minhas.add(new Peca(x[0], x[1], CONE, caido ? (int) (dado(sv, (long) (si * 10), C_CONE_DA_OBRA + 1) * 4) : rumoDaRua, caido ? 1 : 0,
								NO_CHAO));
					}
				}
			} else {
				int[] a = celula(t, s0 - 0.5, colVala);
				int[] o = celula(t, s1 + 0.5, colVala);
				if (usadas.add(Rua3R.chave(a[0], a[1])) && this.serve(t, a[0], a[1], Leito.Faixa.CALCADA)) {
					minhas.add(new Peca(a[0], a[1], CONE, rumoDaRua, 0, NO_CHAO));
				}
				if (usadas.add(Rua3R.chave(o[0], o[1])) && this.serve(t, o[0], o[1], Leito.Faixa.CALCADA)) {
					minhas.add(new Peca(o[0], o[1], CAVALETE, rumoDaRua, dado(sv, 8, C_CONE_DA_OBRA) < 0.25 ? 1 : 0, NO_CHAO));
				}
			}
			// as células livres em volta (para os miúdos da 4D): a coluna da manilha e a do monte que sobraram, ao longo da vala
			for (double si = s0 + 0.5; si < s1; si += 1) {
				for (double col : new double[] {colManilha, colMonte}) {
					int[] x = celula(t, si, col);
					if (!usadas.contains(Rua3R.chave(x[0], x[1])) && this.serve(t, x[0], x[1], Leito.Faixa.CALCADA)) {
						livres.add(x);
						usadas.add(Rua3R.chave(x[0], x[1]));
					}
				}
			}
			for (Peca p : minhas) {
				this.por(p);
			}
			int[] a = celulasDaVala.get(0);
			int[] o = celulasDaVala.get(celulasDaVala.size() - 1);
			this.feita.obras.add(new ObraParada(naPista ? TipoDaObra.VALA_NA_PISTA : TipoDaObra.VALA_NA_CALCADA, t, s0, s1, lado, Math.min(a[0], o[0]),
					Math.min(a[1], o[1]), Math.max(a[0], o[0]), Math.max(a[1], o[1]), rumoDaRua, fundo, List.copyOf(livres)));
			this.feita.reservas.computeIfAbsent(t.semente(), k -> new ArrayList<>()).add(new double[] {s0 - 2, s1 + 2, lMin, lMax});
			this.contar(naPista ? "vala na pista" : "vala na calçada");
			this.contar("vala de fundo " + fundo);
			if (quedas > 0) {
				this.contar("vala com cone caído");
			}
			return true;
		}

		/** O tapume na frente de 10% dos lotes vazios das zonas do meio da metrópole (a fileira da frente; o portão no meio em 70%). */
		void tapumes() {
			for (PostosDeSaude.LoteVazio l : this.vazios) {
				if (l.distancia() < 0.3 || l.distancia() > 0.75) {
					continue;
				}
				this.contar("lote vazio do meio");
				if (dado(l.semente(), 0, C_TAPUME) >= TAPUME_NO_LOTE) {
					continue;
				}
				int rumo = switch (l.frente()) {
					case LESTE -> 1;
					case SUL -> 2;
					case OESTE -> 3;
					default -> 0;
				};
				List<int[]> fileira = new ArrayList<>();
				switch (l.frente()) {
					case NORTE -> {
						for (int x = l.x0(); x <= l.x1(); x++) {
							fileira.add(new int[] {x, l.z0()});
						}
					}
					case SUL -> {
						for (int x = l.x1(); x >= l.x0(); x--) {
							fileira.add(new int[] {x, l.z1()});
						}
					}
					case LESTE -> {
						for (int z = l.z0(); z <= l.z1(); z++) {
							fileira.add(new int[] {l.x1(), z});
						}
					}
					default -> {
						for (int z = l.z1(); z >= l.z0(); z--) {
							fileira.add(new int[] {l.x0(), z});
						}
					}
				}
				int n = fileira.size();
				boolean semVao = dado(l.semente(), 1, C_TAPUME) < 0.3;
				int vao0 = n / 2 - 1;
				int material = (int) (dado(l.semente(), 2, C_TAPUME) * 3);
				int feitos = 0;
				for (int i = 0; i < n; i++) {
					if (!semVao && (i == vao0 || i == vao0 + 1)) {
						continue;
					}
					if (dado(l.semente(), 10 + i, C_TAPUME) < 0.08) {
						continue;
					}
					int[] x = fileira.get(i);
					if (this.ocupadas.contains(Rua3R.chave(x[0], x[1])) || this.naQueda(x[0], x[1])) {
						continue;
					}
					int solta = dado(l.semente(), 40 + i, C_TAPUME) < 0.12 ? 1 : 0;
					int cartaz = Obras3R.cartazNoTapume(l.semente(), x[0], x[1]);
					this.por(new Peca(x[0], x[1], TAPUME, rumo, material | solta << 2 | cartaz << 3, DE_DOIS));
					feitos++;
				}
				if (feitos >= 3) {
					int[] a = fileira.get(0);
					int[] o = fileira.get(n - 1);
					List<int[]> livres = new ArrayList<>();
					// o lote atrás do tapume (a 2ª fileira), para os miúdos da 4D
					int[] dentro = Sinalizacao.passo((rumo + 2) & 3);
					for (int i = 1; i < n - 1; i += 2) {
						int[] x = fileira.get(i);
						livres.add(new int[] {x[0] + dentro[0], x[1] + dentro[1]});
					}
					this.feita.obras.add(new ObraParada(TipoDaObra.TAPUME, null, 0, 0, 0, Math.min(a[0], o[0]), Math.min(a[1], o[1]), Math.max(a[0], o[0]),
							Math.max(a[1], o[1]), rumo, 0, List.copyOf(livres)));
					this.contar("tapume no lote vazio");
					this.contar(semVao ? "tapume sem portão" : "tapume com portão");
				}
			}
		}

		// ------------------------------------------------------------------------------------- a pipa no poste da rua da vila
		void pipasNosPostes() {
			for (Trecho t : this.ruas) {
				double espaco = PostesDeLuz.espaco(t);
				for (long k = 0; k * espaco < t.comprimento(); k++) {
					PostesDeLuz.Poste p = PostesDeLuz.daEstacao(t, this.r.desgaste(), k);
					if (p == null || p.estado() != PostesDeLuz.Estado.INTEIRO) {
						continue;
					}
					this.contar("poste da vila visto");
					if (dado(t.semente(), k, C_PIPA) >= PIPA_NO_POSTE) {
						continue;
					}
					int fora = Sinalizacao.rumo(p.foraX(), p.foraZ());
					double u = dado(t.semente(), k, C_PIPA_JEITO);
					int forma = u < 0.45 ? BlocosDa4R.PIPA_INTEIRA : u < 0.70 ? BlocosDa4R.PIPA_ARMACAO : u < 0.90 ? BlocosDa4R.TENIS_PENDURADO
							: BlocosDa4R.SACOLA_PRESA;
					boolean debaixoDoBraco = forma == BlocosDa4R.TENIS_PENDURADO || forma == BlocosDa4R.SACOLA_PRESA;
					int rumo = debaixoDoBraco ? (fora + 2) & 3 : fora;
					int[] d = Sinalizacao.passo(rumo);
					int x = p.x() + d[0];
					int z = p.z() + d[1];
					if (this.ocupadas.contains(Rua3R.chave(x, z))) {
						continue;
					}
					// o rumo da peça: a pipa de costas para o poste (olhando para fora); o tênis e a sacola de través
					this.por(new Peca(x, z, PIPA, debaixoDoBraco ? (rumo + 1) & 3 : rumo, forma, NO_POSTE, p.x(), p.z(), debaixoDoBraco ? 1 : 0));
					this.contar("preso no poste, " + new String[] {"a pipa", "a armação", "o tênis", "a sacola"}[forma]);
				}
			}
		}
	}

	// ============================================================================================ o preso no fio (o enfeite no vão)
	/** A chance de um vão da rede de madeira perto da vila ter o enfeite: o vão em blocos sobre ENFEITE_A_CADA (⚑ a ficha: 1 a cada 1.500 a 3.000). */
	public static final double ENFEITE_A_CADA = 760;
	/** Perto da vila: a até o raio dela mais PERTO_DA_VILA. */
	public static final double PERTO_DA_VILA = 600;
	static final long C_PIPA_NO_FIO = 2617, C_PIPA_NO_FIO_JEITO = 2618;

	/**
	 * O fio do vão (de k menor, no poste p) que leva o enfeite, ou −1: só na 4R, só na rede de madeira, só perto de uma vila (uma ponta do
	 * trecho é vila e o poste fica a até o raio dela mais PERTO_DA_VILA), com a chance do tamanho do vão.
	 */
	public static int fioEnfeitado(Trecho t, PostesDeLuz.Poste p, long kMenor, double vao, int fios) {
		if (!RegraDa4R.ativa() || p.feitio() != PostesDeLuz.Feitio.MADEIRA || fios <= 0) {
			return -1;
		}
		boolean perto = false;
		for (Povoado no : new Povoado[] {t.a(), t.b()}) {
			perto |= no.tipo() == Povoados.Tipo.VILA && Math.hypot(p.x() - no.x(), p.z() - no.z()) <= no.raio() + PERTO_DA_VILA;
		}
		if (!perto || dado(t.semente(), kMenor, C_PIPA_NO_FIO) >= vao / ENFEITE_A_CADA) {
			return -1;
		}
		return (int) (dado(t.semente(), kMenor, C_PIPA_NO_FIO_JEITO) * fios);
	}

	/** O enfeite de um vão (pelo k menor): 0 a pipa, 1 a armação, 2 o tênis, 3 a sacola; e se a pipa tem a linha até o chão. */
	public static int enfeiteDoVao(Trecho t, long kMenor) {
		double u = dado(t.semente(), kMenor, C_PIPA_NO_FIO_JEITO + 100);
		return u < 0.40 ? 0 : u < 0.65 ? 1 : u < 0.90 ? 2 : 3;
	}

	/**
	 * O fio com o enfeite no meio-vão (o ponto de 0,55 a 0,95 do meio-vão: entre o poste e o meio do vão) e, na pipa (45%), a LINHA pendurada
	 * até o chão (a queda do ponto da rabiola).
	 */
	public static List<FichaDosFios.Fio> comOEnfeite(Trecho t, Greide g, FichaDosFios.Fio f, long kMenor, double s0, double s1) {
		int jeito = enfeiteDoVao(t, kMenor);
		FichaDosFios.Enfeite e = new FichaDosFios.Enfeite[] {FichaDosFios.Enfeite.PIPA, FichaDosFios.Enfeite.ARMACAO, FichaDosFios.Enfeite.TENIS,
			FichaDosFios.Enfeite.SACOLA}[jeito];
		double ponto = 0.55 + 0.4 * dado(t.semente(), kMenor, C_PIPA_NO_FIO_JEITO + 200);
		int variante = (int) (dado(t.semente(), kMenor, C_PIPA_NO_FIO_JEITO + 300) * 4);
		List<FichaDosFios.Fio> l = new ArrayList<>();
		l.add(FichaDosFios.comEnfeite(f, e, ponto, variante));
		if (e == FichaDosFios.Enfeite.PIPA && dado(t.semente(), kMenor, C_PIPA_NO_FIO_JEITO + 400) < 0.45) {
			double tt = f.ta() + (f.tb() - f.ta()) * ponto;
			double[] a = f.em(tt);
			double chao = FichaDosFios.chao(t, g, s0 + (s1 - s0) * tt);
			double desce = a[1] - 1.2 - chao;
			if (desce > 1) {
				double[] baixo = {a[0], a[1] - 1.2, a[2]};
				l.add(FichaDosFios.queda(baixo, f.bx() - f.ax(), f.bz() - f.az(), desce, FichaDosFios.Material.LINHA, false,
						dado(t.semente(), kMenor, C_PIPA_NO_FIO_JEITO + 500)));
			}
		}
		return l;
	}

	// ============================================================================================ o sinal de mastro da ferrovia
	/** O sinal caído no lastro, o torto e a lente quebrada (⚑ a ficha: o caído em 20%). */
	public static final double SINAL_CAIDO = 0.20, SINAL_TORTO = 0.12, LENTE_QUEBRADA = 0.25;
	static final long C_SINAL = 2619, C_SINAL_JEITO = 2620;

	/**
	 * Um SINAL DE MASTRO (LA 11) na beira da linha que chega na estação da vila: a coluna (x, z) no ombro de fora (o lado longe da vila), o
	 * rumo para quem chega (a cabeça olha para ele), o jeito da cabeça (0 de 3 lentes, 1 de 2, 2 o braço na horizontal, 3 o braço a 45 graus),
	 * caído (no lastro, a cabeça partida no chão), torto (o mastro dobrado, a cabeça no chão) e a lente quebrada.
	 */
	public record Sinal(int x, int z, int rumo, int jeito, boolean caido, boolean torto, boolean quebrada, int rumoDaLinha) {
	}

	static final class CacheDosSinais {
		final Map<Long, List<Sinal>> sinais = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, List<Sinal>> mais) {
				return this.size() > 128;
			}
		};
	}

	/** Os sinais de mastro da estação da vila (de cada lado da linha, o de entrada a 150 a 300 e o de aviso a 450 a 650), pela conta; vazio sem estação ou fora da 4R. */
	public static List<Sinal> sinaisDaEstacao(Rodovias r, Povoado vila) {
		if (!RegraDa4R.ativa()) {
			return List.of();
		}
		CacheDosSinais cache = r.sitioDaVariacao(CacheDosSinais.class, x -> new CacheDosSinais());
		synchronized (cache.sinais) {
			List<Sinal> feitos = cache.sinais.get(vila.semente());
			if (feitos != null) {
				return feitos;
			}
		}
		List<Sinal> l = new ArrayList<>();
		com.devilsden.ruinas.cidade.PlantaDaEstacao pe = r.plantaDaEstacao(vila);
		if (pe != null) {
			com.devilsden.ruinas.povoado.Estacoes.Estacao e = pe.estacao();
			Trecho t = e.trilho().trecho();
			// de cada lado, o sinal de entrada (a 150 a 300) e o de aviso, mais longe (a 450 a 650)
			for (int k : new int[] {-1, 1, -2, 2}) {
				long s = Povoados.mistura(e.semente() ^ (k + 3) * 0x51L);
				double longe = Math.abs(k) == 1 ? 150 + dado(s, 0, C_SINAL) * 150 : 450 + dado(s, 0, C_SINAL) * 200;
				double si = e.estacao() + Integer.signum(k) * longe;
				if (si < 12 || si > t.comprimento() - 12) {
					continue;
				}
				double meia = Via.FERROVIA.meiaPista + 0.7;
				double[] a = Bloqueios.ponto(t, si, meia);
				double[] b = Bloqueios.ponto(t, si, -meia);
				double[] w = Math.hypot(a[0] - vila.x(), a[1] - vila.z()) >= Math.hypot(b[0] - vila.x(), b[1] - vila.z()) ? a : b;
				double[] dir = Povoados.direcaoNaEstacao(t, si);
				int rumoParaFora = Sinalizacao.rumo(dir[0] * Integer.signum(k), dir[1] * Integer.signum(k));
				double u = dado(s, 1, C_SINAL_JEITO);
				int jeito = u < 0.45 ? 0 : u < 0.70 ? 1 : u < 0.85 ? 2 : 3;
				boolean caido = dado(s, 2, C_SINAL_JEITO) < SINAL_CAIDO;
				boolean torto = !caido && dado(s, 3, C_SINAL_JEITO) < SINAL_TORTO;
				boolean quebrada = dado(s, 4, C_SINAL_JEITO) < LENTE_QUEBRADA;
				l.add(new Sinal((int) Math.floor(w[0]), (int) Math.floor(w[1]), rumoParaFora, jeito, caido, torto, quebrada, Sinalizacao.rumo(dir[0], dir[1])));
			}
		}
		List<Sinal> pronto = List.copyOf(l);
		synchronized (cache.sinais) {
			List<Sinal> antes = cache.sinais.putIfAbsent(vila.semente(), pronto);
			return antes != null ? antes : pronto;
		}
	}

	/** O sinal no mundo, no chunk do pé (o mastro de pé, o torto ou o caído no lastro); só no ombro de lastro ou cascalho, com o céu livre. */
	static boolean sinal(WorldGenLevel level, BlockPos.MutableBlockPos pos, Sinal s, int x0, int z0) {
		int topo = Rua3R.topo(level, pos, s.x(), s.z());
		if (topo == Integer.MIN_VALUE) {
			return false;
		}
		BlockState chao = level.getBlockState(pos.set(s.x(), topo, s.z()));
		if (!chao.is(BlocosRuinas.LASTRO) && !chao.is(BlocosRuinas.CASCALHO) && !chao.is(BlocosRuinas.LASTRO_INCLINADO) && !chao.is(BlocosRuinas.CASCALHO_INCLINADO)) {
			return false;
		}
		for (int y = topo + 1; y <= topo + 7; y++) {
			if (!Rua3R.livre(level.getBlockState(pos.set(s.x(), y, s.z())))) {
				return false;
			}
		}
		Direction f = frente(s.rumo());
		if (s.caido()) {
			// deitado no lastro ao longo da linha (3 blocos) e a cabeça partida na ponta
			int[] d = Sinalizacao.passo(s.rumoDaLinha());
			for (int i = 0; i < 4; i++) {
				int x = s.x() + d[0] * i;
				int z = s.z() + d[1] * i;
				if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
					break;
				}
				int t = Rua3R.topo(level, pos, x, z);
				if (t == Integer.MIN_VALUE || Math.abs(t - topo) > 1 || !Rua3R.livre(level.getBlockState(pos.set(x, t + 1, z)))) {
					break;
				}
				BlockState b = i < 3 ? BlocosDa4R.MASTRO_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente(s.rumoDaLinha()))
						.setValue(BlocosDa4R.FORMA_5, BlocosDa4R.MASTRO_CAIDO)
						: BlocosDa4R.CABECA_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(BlocosDa4R.FORMA_6,
								BlocosDa4R.CABECA_NO_CHAO);
				level.setBlock(pos, b, 2);
			}
			return true;
		}
		level.setBlock(pos.set(s.x(), topo + 1, s.z()), BlocosDa4R.MASTRO_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
				.setValue(BlocosDa4R.FORMA_5, BlocosDa4R.MASTRO_PE), 2);
		if (s.torto()) {
			// o mastro dobrado logo acima do pé, a cabeça partida no chão ao lado
			level.setBlock(pos.set(s.x(), topo + 2, s.z()), BlocosDa4R.MASTRO_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDa4R.FORMA_5, BlocosDa4R.MASTRO_TORTO), 2);
			return true;
		}
		for (int y = topo + 2; y <= topo + 4; y++) {
			level.setBlock(pos.set(s.x(), y, s.z()), BlocosDa4R.MASTRO_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDa4R.FORMA_5, BlocosDa4R.MASTRO), 2);
		}
		level.setBlock(pos.set(s.x(), topo + 5, s.z()), BlocosDa4R.MASTRO_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
				.setValue(BlocosDa4R.FORMA_5, BlocosDa4R.MASTRO_ALTO), 2);
		int cabeca = s.quebrada() && s.jeito() <= 1 ? BlocosDa4R.CABECA_QUEBRADA : new int[] {BlocosDa4R.CABECA_3, BlocosDa4R.CABECA_2, BlocosDa4R.BRACO_HORIZONTAL,
			BlocosDa4R.BRACO_45}[s.jeito()];
		level.setBlock(pos.set(s.x(), topo + 6, s.z()), BlocosDa4R.CABECA_DO_SINAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
				.setValue(BlocosDa4R.FORMA_6, cabeca), 2);
		return true;
	}

	// ============================================================================================ o chunk
	/** As peças da 4R no chunk de canto (x0, z0): as das cidades perto e os sinais das estações perto; diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa4R.ativa()) {
			return false;
		}
		long k = Rua3R.chave(x0 >> 4, z0 >> 4);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Povoado no : Rua3R.cidadesPerto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			Cidade c = daCidade(rodovias, no);
			for (Peca p : c.pecasPorChunk.getOrDefault(k, List.of())) {
				fez |= por(level, pos, p);
			}
		}
		for (Povoado no : rodovias.povoados().nosPerto(x0 + 8, z0 + 8, 1)) {
			// o sinal de aviso fica a até 650 da estação, ao longo da linha (o filtro de raio + 420 deixava de fora os de aviso: a foto e o save
			// da rodada d3-4r_f, 12/11/2026, não tinham o sinal no lugar da conta)
			if (no.tipo() != Povoados.Tipo.VILA || no.distancia(x0 + 8, z0 + 8) > no.raio() + 1000) {
				continue;
			}
			for (Sinal s : sinaisDaEstacao(rodovias, no)) {
				if (s.x() >= x0 && s.x() <= x0 + 15 && s.z() >= z0 && s.z() <= z0 + 15) {
					fez |= sinal(level, pos, s, x0, z0);
				}
			}
		}
		// o lixão das vilas (Lixao4R), no chão do bioma da beira da rodovia
		fez |= Lixao4R.construir(level, x0, z0, rodovias);
		return fez;
	}

	/** Põe a peça pela regra dela. */
	static boolean por(WorldGenLevel level, BlockPos.MutableBlockPos pos, Peca p) {
		return switch (p.regra()) {
			case TROCA -> trocar(level, pos, p);
			case CAVA -> cavar(level, pos, p);
			case NA_VALA -> {
				int topo = Rua3R.topo(level, pos, p.x(), p.z());
				if (topo == Integer.MIN_VALUE || !level.getBlockState(pos.set(p.x(), topo, p.z())).is(Blocks.COARSE_DIRT)
						|| !Rua3R.livre(level.getBlockState(pos.set(p.x(), topo + 1, p.z())))) {
					yield false;
				}
				level.setBlock(pos, estado(p), 2);
				yield true;
			}
			case NO_POSTE -> noPoste(level, pos, p);
			case DE_DOIS -> {
				int topo = Rua3R.topo(level, pos, p.x(), p.z());
				if (topo == Integer.MIN_VALUE || !level.getBlockState(pos.set(p.x(), topo, p.z())).isFaceSturdy(level, pos, Direction.UP)
						|| !Rua3R.livre(level.getBlockState(pos.set(p.x(), topo + 1, p.z())))
						|| !Rua3R.livre(level.getBlockState(pos.set(p.x(), topo + 2, p.z())))) {
					yield false;
				}
				BlockState baixo = estado(p);
				level.setBlock(pos.set(p.x(), topo + 1, p.z()), baixo, 2);
				level.setBlock(pos.set(p.x(), topo + 2, p.z()), baixo.setValue(BlocosDaRua.CIMA, true), 2);
				yield true;
			}
			default -> noChao(level, pos, p);
		};
	}

	/** No chão firme (a regra da 3R: a laje da calçada vira o bloco inteiro, a laje de baixo da pista vira a dupla). */
	static boolean noChao(WorldGenLevel level, BlockPos.MutableBlockPos pos, Peca p) {
		int topo = Rua3R.topo(level, pos, p.x(), p.z());
		if (topo == Integer.MIN_VALUE) {
			return false;
		}
		BlockState chao = level.getBlockState(pos.set(p.x(), topo, p.z()));
		if (BlocosDaRua2R.lajeDeCalcada(chao)) {
			level.setBlock(pos, BlocosRuinas.CALCADA.defaultBlockState(), 2);
			chao = BlocosRuinas.CALCADA.defaultBlockState();
		} else if (chao.getBlock() instanceof SlabBlock && chao.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
			chao = chao.setValue(SlabBlock.TYPE, SlabType.DOUBLE);
			level.setBlock(pos, chao, 2);
		}
		if (!chao.isFaceSturdy(level, pos.set(p.x(), topo, p.z()), Direction.UP)) {
			return false;
		}
		if (!Rua3R.livre(level.getBlockState(pos.set(p.x(), topo + 1, p.z())))) {
			return false;
		}
		level.setBlock(pos, estado(p), 2);
		return true;
	}

	/** Troca o cone ou o cavalete do bloqueio (no mundo, perto do alto da coluna) pelo estado novo, com a mesma frente. */
	static boolean trocar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Peca p) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.x(), p.z()) - 1;
		for (int yy = y; yy > y - 6; yy--) {
			BlockState s = level.getBlockState(pos.set(p.x(), yy, p.z()));
			boolean alvo = p.coisa() == ESMAGADO ? s.is(BlocosDaPolicia.CONE) : s.is(BlocosDaPolicia.CAVALETE) && !s.getValue(PecaDeRua.CAIDO);
			if (alvo) {
				level.setBlock(pos, estado(p).setValue(HorizontalDirectionalBlock.FACING, s.getValue(HorizontalDirectionalBlock.FACING)), 2);
				return true;
			}
		}
		return false;
	}

	/** A vala: tira o chão da coluna até o fundo e deixa a terra embaixo (as paredes são o chão dos vizinhos). */
	static boolean cavar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Peca p) {
		int topo = Rua3R.topo(level, pos, p.x(), p.z());
		if (topo == Integer.MIN_VALUE || level.getBlockState(pos.set(p.x(), topo, p.z())).isAir()) {
			return false;
		}
		int fundo = Math.max(1, p.alto());
		for (int y = topo; y > topo - fundo; y--) {
			level.setBlock(pos.set(p.x(), y, p.z()), Blocks.AIR.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(p.x(), topo - fundo, p.z()), Blocks.COARSE_DIRT.defaultBlockState(), 2);
		return true;
	}

	/** A pipa ao lado do alto do poste (de costas para ele) ou o tênis e a sacola debaixo do braço; o poste lido no mundo. */
	static boolean noPoste(WorldGenLevel level, BlockPos.MutableBlockPos pos, Peca p) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.ax(), p.az()) - 1;
		int alto = Integer.MIN_VALUE;
		for (int yy = y; yy > y - 12; yy--) {
			BlockState s = level.getBlockState(pos.set(p.ax(), yy, p.az()));
			if (s.is(BlocosRuinas.POSTE) && s.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) {
				alto = yy;
				break;
			}
		}
		if (alto == Integer.MIN_VALUE) {
			return false;
		}
		int alvo = alto - 1;
		if (p.alto() == 1) {
			// debaixo do braço: o braço sai do alto do poste para a rua; na coluna da peça, o primeiro bloco de cima para baixo é ele, e a peça
			// pende logo embaixo (nada flutua: sem o braço, nada)
			int braco = Integer.MIN_VALUE;
			for (int yy = alto + 3; yy >= alto - 1; yy--) {
				if (!level.getBlockState(pos.set(p.x(), yy, p.z())).isAir()) {
					braco = yy;
					break;
				}
			}
			if (braco == Integer.MIN_VALUE) {
				return false;
			}
			alvo = braco - 1;
		}
		if (!level.getBlockState(pos.set(p.x(), alvo, p.z())).isAir()) {
			return false;
		}
		level.setBlock(pos, estado(p), 2);
		return true;
	}

	static Direction frente(int rumo) {
		return Rua3R.frente(rumo);
	}

	/** O estado do bloco da peça. */
	public static BlockState estado(Peca p) {
		Direction f = frente(p.rumo());
		return switch (p.coisa()) {
			case FITA -> BlocosDa4R.FITA_DE_PREGOS.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDa4R.FORMA_5, p.estado() & 7).setValue(BlocosDa4R.DESBOTADA, (p.estado() & 8) != 0);
			case PILHA, ESMAGADO -> BlocosDa4R.CONES.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(BlocosDa4R.FORMA_6, p.estado());
			case CAVALETE_COM_PISCA -> BlocosDa4R.CAVALETE_COM_PISCA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDa4R.FORMA_3, p.estado());
			case PILARETE -> BlocosDa4R.PILARETE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(BlocosDa4R.FORMA_10, p.estado());
			case MANILHA -> BlocosDa4R.MANILHA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(BlocosDa4R.FORMA_4, p.estado());
			case MONTE -> Blocks.COARSE_DIRT.defaultBlockState();
			case TAPUME -> BlocosDaRua3R.TAPUME.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(BlocosDaRua.CIMA, false)
					.setValue(BlocosDaRua3R.MATERIAL_3, Math.min(2, p.estado() & 3)).setValue(BlocosDaRua3R.ESTADO_2, p.estado() >> 2 & 1)
					.setValue(BlocosDaRua3R.CARTAZ_NO_TAPUME, Math.min(12, p.estado() >> 3));
			case PIPA -> BlocosDa4R.PIPA_PRESA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(BlocosDa4R.FORMA_5, p.estado());
			case CAVALETE -> BlocosDaPolicia.CAVALETE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(PecaDeRua.CAIDO, p.estado() == 1);
			case CONE -> BlocosDaPolicia.CONE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f).setValue(PecaDeRua.CAIDO, p.estado() == 1);
			default -> Blocks.AIR.defaultBlockState();
		};
	}
}
