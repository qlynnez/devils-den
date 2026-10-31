package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.BlocosDaLogistica;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.BlocosMilitares;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.RegraDa3R;
import com.devilsden.ruinas.estrada.FichaDosFios.Material;
import com.devilsden.ruinas.estrada.FichaDosFios.Ponta;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A RUA DA 3R (a decoração parte 3, a onda 3, a frente 3R, 31/10/2026; ⚑ os números são proposta do agente, para o dono julgar nas fotos):
 * as peças da 3R nas ruas das cidades e na beira das rodovias, numa conta À PARTE da Sinalizacao, dos Bloqueios e da coleta (que ela lê e
 * não muda), com o sal próprio (SAL_DA_RUA_3R, os canais 2430 a 2459), feita uma vez por cidade e por rodovia e guardada (o sitioDaVariacao
 * do Rodovias); o Mobiliario chama o construir no fim de cada chunk. Na RegraDa3R de antes, nada.
 * <ul>
 * <li>a FITA ZEBRADA (EM 5, a base 7 da 2B: o material FITA_VERMELHA e FITA_AMARELA, as pontas no cone e no cavalete): em 40% dos bloqueios
 * policiais, entre os cones e os cavaletes de pé vizinhos (esticada, frouxa, partida pendurada de um lado, caída no asfalto; desbotada em
 * 30%); e a INTERDIÇÃO na frente do prédio caído da metrópole (1 em ~8 desabamentos, no máximo uma por rua): os cavaletes nas pontas do
 * monte, os cones e a fita ao longo do meio-fio (com a picape dos bombeiros, que é do Carros pelo contrato interdicoes; só os cavaletes; só a
 * fita caída). O X da porta da delegacia é do Obras3R (o desenho dela);</li>
 * <li>o PONTO DE TÁXI (+3R, a linha do taxi, RU 20): as vagas pintadas na pista junto do meio-fio (3 a 6, o pictograma do carro) e a guarita
 * na calçada (inteira, sem a porta, tombada), na frente de 40% dos hospitais, das estações e dos shoppings e numa ou duas ruas de cada
 * metrópole; o PONTO DE MOTOTÁXI em 32% das praças das vilas (~23% cabem) (as vagas da moto e o banco); o CONTRATO pontosDeTaxi para a 3C (os carros,
 * as motos e a fila);</li>
 * <li>o CARTAZ NO POSTE (RU 35): o anel de papel na altura da mão em 25% dos postes de luz inteiros das avenidas do centro da metrópole e da
 * cruz da vila;</li>
 * <li>a CRUZ DE BEIRA DE ESTRADA (LA 19): na beira de fora do acostamento, perto de um poste batido (a posição dos batidos é a dos
 * PostesDeLuz, a mesma que o NoPoste do Carros lê), de uma curva ou solta, na coluna de fora do acostamento; uma, duas ou três, caída com as flores, a capelinha;</li>
 * <li>a BARRICADA DOS MORADORES (LA 40): a conta é dos Bloqueios (o tipo BARRICADA); aqui só se põem as peças dela.</li>
 * </ul>
 */
public final class Rua3R {
	/** O sal da rua da 3R (os canais 2430 a 2459). */
	public static final long SAL_DA_RUA_3R = 0xC1DA_DE03_0003_2430L;
	static final long C_FITA = 2430, C_PAR = 2431, C_JEITO_DA_FITA = 2432, C_INTERDICAO = 2433, C_TAXI = 2434, C_VAGAS = 2435, C_GUARITA = 2436,
			C_MOTOTAXI = 2437, C_POSTE = 2438, C_CRUZ = 2439, C_CRUZ_JEITO = 2440, C_RUA_DO_TAXI = 2441;

	/** As chances (⚑ a lista e as fichas): a fita no bloqueio, a interdição por desabamento, o ponto de táxi na frente, o mototáxi, o anel. */
	public static final double FITA_NO_BLOQUEIO = 0.40, INTERDICAO = 0.125, TAXI_NA_FRENTE = 0.40, MOTOTAXI_NA_PRACA = 0.32, CARTAZ_NO_POSTE = 0.25;

	// ----------------------------------------------------------------------------------------------- as peças (a conta pura: só números)
	/** O que a peça é (o estado do bloco sai na hora de pôr). */
	public static final int CONE = 0, CAVALETE = 1, PNEUS = 2, TAMBOR = 3, SACOS = 4, ENTULHO = 5, PALLET = 6, PORTAO = 7, ALAMBRADO = 8,
			GUARITA = 9, VAGA = 10, CRUZ = 11, BANCO = 12, LAJE_DE_ENTULHO = 13;
	/** Como a peça se põe: no chão firme (a laje da calçada vira o bloco inteiro), na pista pintada, por cima do de baixo (a pilha). */
	public static final int NO_CHAO = 0, PINTADA = 1, EM_CIMA = 2;

	/** Uma peça: a coluna, o que é, o rumo (0 norte, 1 leste, 2 sul, 3 oeste), o estado (o sentido é de cada coisa) e a regra de pôr. */
	public record Peca(int x, int z, int coisa, int rumo, int estado, int regra) {
	}

	/** Uma FITA entre duas pontas (cone ou cavalete): a ponta A guarda o nó, a de lá B; o jeito 0 esticada, 1 frouxa, 2 partida, 3 caída. */
	public record Fita(int ax, int az, int coisaA, int rumoA, int bx, int bz, int coisaB, int rumoB, int yB, boolean amarela, boolean desbotada, int jeito) {
	}

	public enum TipoDoPonto { TAXI, MOTOTAXI }

	/**
	 * O CONTRATO pontosDeTaxi (a 3R expõe, a 3C chama): o tipo, a rua (null na praça), a estação da primeira vaga e o comprimento (ao longo da
	 * rua), o lado (+1 ou −1) e a coluna das vagas (|lado| do meio delas), quantas vagas, a coluna (x, z) da primeira e o rumo da fila (para
	 * onde a fila anda), a guarita (x, z; o estado: 0 inteira, 1 sem a porta, 2 tombada; −1 sem guarita: o mototáxi).
	 */
	public record PontoDeTaxi(TipoDoPonto tipo, Trecho t, double estacao, double comprimento, int lado, double coluna, int vagas, int x, int z, int rumo,
			int guaritaX, int guaritaZ, int estadoDaGuarita) {
	}

	/** O CONTRATO interdicoes (para o Carros): a interdição na frente do prédio caído; o lugar da picape na pista (a estação, o lado, o giro). */
	public record Interdicao(Trecho t, double estacao, double lado, int jeito, boolean picape, double giro, int x, int z) {
	}

	/** A cidade da 3R: as peças, as fitas, os anéis dos postes, os pontos de táxi, as interdições; por chunk. */
	public static final class Cidade {
		final List<Peca> pecas = new ArrayList<>();
		final List<Fita> fitas = new ArrayList<>();
		final List<int[]> aneis = new ArrayList<>();
		final List<PontoDeTaxi> pontos = new ArrayList<>();
		final List<Interdicao> interdicoes = new ArrayList<>();
		final Map<Long, List<Peca>> pecasPorChunk = new HashMap<>();
		final Map<Long, List<Fita>> fitasPorChunk = new HashMap<>();
		final Map<Long, List<int[]>> aneisPorChunk = new HashMap<>();
		/** As contagens por onde (os testes e o /dd): "fita no bloqueio", "interdição", "táxi"... */
		public final Map<String, Integer> conta = new java.util.TreeMap<>();

		void indexar() {
			for (Peca p : this.pecas) {
				this.pecasPorChunk.computeIfAbsent(chave(p.x() >> 4, p.z() >> 4), k -> new ArrayList<>()).add(p);
			}
			for (Fita f : this.fitas) {
				this.fitasPorChunk.computeIfAbsent(chave(f.ax() >> 4, f.az() >> 4), k -> new ArrayList<>()).add(f);
			}
			for (int[] a : this.aneis) {
				this.aneisPorChunk.computeIfAbsent(chave(a[0] >> 4, a[1] >> 4), k -> new ArrayList<>()).add(a);
			}
		}

		public List<Peca> pecas() {
			return this.pecas;
		}

		public List<Fita> fitas() {
			return this.fitas;
		}

		/** Os anéis de cartaz nos postes: {x, z, imagem, estado (1 rasgado), rumo}. */
		public List<int[]> aneis() {
			return this.aneis;
		}

		public List<PontoDeTaxi> pontos() {
			return this.pontos;
		}

		public List<Interdicao> interdicoes() {
			return this.interdicoes;
		}
	}

	/** A rodovia da 3R: as cruzes (as peças). */
	public static final class DaRodovia {
		final List<Peca> pecas = new ArrayList<>();
		final Map<Long, List<Peca>> porChunk = new HashMap<>();
		/** Os motivos de cada cruz: "batido", "curva", "solta". */
		public final Map<String, Integer> conta = new java.util.TreeMap<>();

		public List<Peca> pecas() {
			return this.pecas;
		}
	}

	/** Os caches no Rodovias (o sitioDaVariacao: o Rodovias não muda). */
	static final class Cache {
		final Map<Long, Cidade> cidades = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Cidade> mais) {
				return this.size() > 48;
			}
		};
		final Map<Long, DaRodovia> rodovias = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, DaRodovia> mais) {
				return this.size() > 256;
			}
		};
	}

	private Rua3R() {
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DA_RUA_3R ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	// ============================================================================================ as entradas
	/** A 3R da cidade (vila ou metrópole), feita uma vez e guardada; vazia fora da 3R. */
	public static Cidade daCidade(Rodovias r, Povoado c) {
		if (!RegraDa3R.ativa()) {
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

	/** A 3R da rodovia (as cruzes), feita uma vez e guardada; vazia fora da 3R e nas ruas. */
	public static DaRodovia daRodovia(Rodovias r, Trecho t) {
		if (!RegraDa3R.ativa() || t.rua() || t.ferrovia()) {
			return new DaRodovia();
		}
		Cache cache = r.sitioDaVariacao(Cache.class, x -> new Cache());
		synchronized (cache.rodovias) {
			DaRodovia feita = cache.rodovias.get(t.semente());
			if (feita != null) {
				return feita;
			}
		}
		DaRodovia nova = cruzes(r, t);
		synchronized (cache.rodovias) {
			DaRodovia antes = cache.rodovias.putIfAbsent(t.semente(), nova);
			return antes != null ? antes : nova;
		}
	}

	/** O CONTRATO pontosDeTaxi da cidade (a 3C: os carros, as motos e a fila). */
	public static List<PontoDeTaxi> pontosDeTaxi(Rodovias r, Povoado cidade) {
		return daCidade(r, cidade).pontos();
	}

	/** O CONTRATO interdicoes da metrópole (o Carros: a picape de comando dos bombeiros parada com a porta aberta). */
	public static List<Interdicao> interdicoes(Rodovias r, Povoado cidade) {
		return daCidade(r, cidade).interdicoes();
	}

	/** As vilas e as metrópoles cujo círculo (mais 24) encosta no retângulo. */
	static List<Povoado> cidadesPerto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Povoado> perto = new ArrayList<>();
		for (Povoado no : r.povoados().nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), 1)) {
			if (no.tipo() != Povoados.Tipo.VILA && no.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - x1));
			double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - z1));
			if (Math.hypot(dx, dz) <= no.raio() + 24) {
				perto.add(no);
			}
		}
		return perto;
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
		final QuedaNaMetropole.Plano queda;
		final Set<Long> ocupadas = new HashSet<>();
		final Cidade feita = new Cidade();

		Planejador(Rodovias r, Povoado c) {
			this.r = r;
			this.c = c;
			this.metropole = c.tipo() == Povoados.Tipo.METROPOLE;
			this.s = r.sinalizacao(c);
			this.bq = r.bloqueios(c);
			this.ruas = this.metropole ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			this.predios = this.metropole ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
			this.queda = this.metropole ? r.plantaDaMetropole(c).queda() : null;
			for (List<Objeto> l : List.of(this.s.objetos(), this.s.parte3(), this.s.parte2R())) {
				for (Objeto o : l) {
					for (Bloco b : o.blocos()) {
						this.ocupadas.add(chave(b.x(), b.z()));
					}
				}
			}
			for (Bloqueios.Bloqueio b : this.bq.lista()) {
				for (Bloco k : b.blocos()) {
					this.ocupadas.add(chave(k.x(), k.z()));
				}
			}
			for (PontosDeColeta.Ponto p : PontosDeColeta.plano(r, c).pontos()) {
				int lados = p.tipo() == PontosDeColeta.Tipo.ENTULHO ? 3 : 1;
				for (int i = -1; i <= lados; i++) {
					for (int j = -1; j <= lados; j++) {
						this.ocupadas.add(chave(p.x() + i, p.z() + j));
					}
				}
			}
		}

		Cidade planejar() {
			this.fitasDosBloqueios();
			this.barricadas();
			if (this.metropole) {
				this.interdicoes();
			}
			this.pontosDeTaxi();
			if (!this.metropole) {
				this.mototaxi();
			}
			this.aneis();
			this.feita.indexar();
			return this.feita;
		}

		void contar(String onde) {
			this.feita.conta.merge(onde, 1, Integer::sum);
		}

		// ------------------------------------------------------------------------------------- a fita no bloqueio
		void fitasDosBloqueios() {
			List<Bloqueios.Bloqueio> lista = this.bq.lista();
			for (int i = 0; i < lista.size(); i++) {
				Bloqueios.Bloqueio b = lista.get(i);
				long sb = Povoados.mistura(b.t().semente() ^ Double.doubleToLongBits(b.estacao()));
				if (dado(sb, 0, C_FITA) >= FITA_NO_BLOQUEIO) {
					continue;
				}
				boolean amarela = dado(sb, 1, C_FITA) < 0.4;
				boolean desbotada = dado(sb, 2, C_FITA) < 0.3;
				List<Bloco> dePe = new ArrayList<>();
				for (Bloco k : b.blocos()) {
					if ((k.coisa() == Coisa.CONE || k.coisa() == Coisa.CAVALETE) && k.estado() == 0) {
						dePe.add(k);
					}
				}
				int feitas = 0;
				for (int k = 0; k + 1 < dePe.size(); k++) {
					Bloco a = dePe.get(k);
					Bloco o = dePe.get(k + 1);
					double d = Math.hypot(a.x() - o.x(), a.z() - o.z());
					if (d < 1.5 || d > 6.5 || dado(sb, 10 + k, C_PAR) >= 0.75) {
						continue;
					}
					int yB = yDaPista(b.t(), o.x(), o.z());
					if (yB == Integer.MIN_VALUE) {
						continue;
					}
					double u = dado(sb, 20 + k, C_JEITO_DA_FITA);
					int jeito = u < 0.35 ? 0 : u < 0.68 ? 1 : u < 0.85 ? 2 : 3;
					this.feita.fitas.add(new Fita(a.x(), a.z(), coisaDe(a), a.rumo(), o.x(), o.z(), coisaDe(o), o.rumo(), yB, amarela, desbotada, jeito));
					this.contar("fita no bloqueio, " + new String[] {"esticada", "frouxa", "partida", "caída"}[jeito]);
					feitas++;
				}
				if (feitas > 0) {
					this.contar("bloqueio com fita");
				}
			}
		}

		int coisaDe(Bloco b) {
			return b.coisa() == Coisa.CONE ? CONE : CAVALETE;
		}

		/** O y do bloco em cima da pista na coluna (x, z) pela conta (MIN no meio bloco: a laje, onde o cone não fica). */
		int yDaPista(Trecho t, int x, int z) {
			Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
			if (q == null) {
				return Integer.MIN_VALUE;
			}
			double altura = this.r.greide().altura(t, Math.max(0, Math.min(t.comprimento(), q.estacao())));
			int h = (int) Math.floor(altura);
			return altura - h >= 0.5 ? Integer.MIN_VALUE : h + 1;
		}

		/** O y do bloco em cima da calçada pela conta (a laje vira o bloco inteiro: a peça fica no alto dela). */
		int yDaCalcada(Trecho t, int x, int z) {
			Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
			double altura = this.r.greide().altura(t, Math.max(0, Math.min(t.comprimento(), q.estacao())));
			return (int) Math.ceil(Leito.topoDaCalcada(this.r.desgaste(), x, z, altura) - 1e-9);
		}

		// ------------------------------------------------------------------------------------- a barricada (as peças da conta dos Bloqueios)
		void barricadas() {
			for (Bloqueios.Barricada b : this.bq.barricadas()) {
				this.feita.pecas.addAll(b.pecas());
				this.contar("barricada, " + b.jeito().name().toLowerCase(java.util.Locale.ROOT));
				for (Peca p : b.pecas()) {
					this.ocupadas.add(chave(p.x(), p.z()));
				}
			}
		}

		// ------------------------------------------------------------------------------------- a interdição do prédio caído
		void interdicoes() {
			Set<Long> ruasComInterdicao = new HashSet<>();
			int k = 0;
			for (Predio p : this.predios) {
				Arquiteto.Desabamento d = Arquiteto.desabamento(p);
				if (d == null) {
					continue;
				}
				k++;
				if (dado(p.semente(), 0, C_INTERDICAO) >= INTERDICAO) {
					continue;
				}
				double mx = (d.ax() + d.bx()) / 2;
				double mz = (d.az() + d.bz()) / 2;
				Trecho rua = null;
				Posicao pos = null;
				for (Trecho t : this.ruas) {
					Posicao q = Povoados.posicao(t, mx, mz);
					if (q == null || q.estacao() <= 10 || q.estacao() >= t.comprimento() - 10 || Math.abs(q.lado()) > t.via().borda + d.raio() + 3) {
						continue;
					}
					if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
						rua = t;
						pos = q;
					}
				}
				if (rua == null || !ruasComInterdicao.add(rua.semente())) {
					continue;
				}
				Posicao pa = Povoados.posicao(rua, d.ax(), d.az());
				Posicao pb = Povoados.posicao(rua, d.bx(), d.bz());
				if (pa == null || pb == null) {
					continue;
				}
				int lado = pos.lado() >= 0 ? 1 : -1;
				double s0 = Math.min(pa.estacao(), pb.estacao()) - 2.5;
				double s1 = Math.max(pa.estacao(), pb.estacao()) + 2.5;
				if (s0 < 6 || s1 > rua.comprimento() - 6) {
					continue;
				}
				double colunaDoMeioFio = lado * (rua.via().meiaPista + 0.5);
				double u = dado(p.semente(), 1, C_INTERDICAO);
				int jeito = u < 0.35 ? 0 : u < 0.75 ? 1 : 2;
				boolean amarela = dado(p.semente(), 2, C_INTERDICAO) < 0.35;
				boolean desbotada = jeito == 2 || dado(p.semente(), 3, C_INTERDICAO) < 0.3;
				int rumoDaRua = Sinalizacao.rumo(Povoados.direcaoNaEstacao(rua, (s0 + s1) / 2)[0], Povoados.direcaoNaEstacao(rua, (s0 + s1) / 2)[1]);
				// as peças ao longo do meio-fio: os cavaletes nas pontas e os cones no meio (só na da picape), na calçada, longe do monte
				List<int[]> dePe = new ArrayList<>();
				int n = Math.max(2, (int) Math.round((s1 - s0) / 3.0));
				for (int i = 0; i <= n; i++) {
					double si = s0 + (s1 - s0) * i / n;
					boolean ponta = i == 0 || i == n;
					if (!ponta && jeito != 0) {
						continue;
					}
					double[] w = Bloqueios.ponto(rua, si, colunaDoMeioFio);
					int x = (int) Math.floor(w[0]);
					int z = (int) Math.floor(w[1]);
					Leito le = Leito.em(List.of(rua), x, z);
					if (le == null || le.faixa() != Leito.Faixa.CALCADA || this.ocupadas.contains(chave(x, z)) || d.monte(x + 0.5, z + 0.5) > 0.6
							|| PostesDeLuz.perto(rua, this.r.desgaste(), si, lado, 1.2) || this.naQueda(x, z)) {
						continue;
					}
					int coisa = ponta ? CAVALETE : CONE;
					boolean caido = jeito == 2 && dado(p.semente(), 10 + i, C_INTERDICAO) < 0.6;
					this.feita.pecas.add(new Peca(x, z, coisa, ponta ? rumoDaRua : rumoDaRua, caido ? 1 : 0, NO_CHAO));
					this.ocupadas.add(chave(x, z));
					if (!caido) {
						dePe.add(new int[] {x, z, coisa, rumoDaRua});
					}
				}
				if (dePe.size() < 2 && jeito != 2) {
					continue;
				}
				for (int i = 0; i + 1 < dePe.size(); i++) {
					int[] a = dePe.get(i);
					int[] o = dePe.get(i + 1);
					int yB = this.yDaCalcada(rua, o[0], o[1]);
					this.feita.fitas.add(new Fita(a[0], a[1], a[2], a[3], o[0], o[1], o[2], o[3], yB, amarela, desbotada, jeito == 2 ? 3 : 1));
				}
				if (jeito == 2 && dePe.size() < 2) {
					// só a fita caída: do primeiro ao último ponto da linha, no chão (o nó guarda; a ponta de lá não confere)
					double[] wa = Bloqueios.ponto(rua, s0, colunaDoMeioFio);
					double[] wb = Bloqueios.ponto(rua, s1, colunaDoMeioFio);
					int ax = (int) Math.floor(wa[0]);
					int az = (int) Math.floor(wa[1]);
					int bx = (int) Math.floor(wb[0]);
					int bz = (int) Math.floor(wb[1]);
					Leito la = Leito.em(List.of(rua), ax, az);
					if (la != null && la.faixa() == Leito.Faixa.CALCADA && !this.ocupadas.contains(chave(ax, az))) {
						this.feita.fitas.add(new Fita(ax, az, -1, rumoDaRua, bx, bz, -1, rumoDaRua, this.yDaCalcada(rua, bx, bz), amarela, true, 3));
					}
				}
				double sm = (s0 + s1) / 2;
				double ladoDaPicape = lado * (rua.via().meiaPista - 1.4);
				double[] w = Bloqueios.ponto(rua, sm, ladoDaPicape);
				this.feita.interdicoes.add(new Interdicao(rua, sm, ladoDaPicape, jeito, jeito == 0, 8 * lado, (int) Math.floor(w[0]), (int) Math.floor(w[1])));
				this.contar("interdição, " + new String[] {"com a picape", "só os cavaletes", "só a fita caída"}[jeito]);
			}
			this.feita.conta.put("desabamentos", k);
		}

		boolean naQueda(int x, int z) {
			if (this.queda == null) {
				return false;
			}
			QuedaNaMetropole.Zona zona = this.queda.zona(x, z);
			return zona == QuedaNaMetropole.Zona.NUCLEO || zona == QuedaNaMetropole.Zona.MONTE;
		}

		// ------------------------------------------------------------------------------------- o ponto de táxi e o de mototáxi
		void pontosDeTaxi() {
			int k = 0;
			for (Predio p : this.predios) {
				if (p.tipo() != Predio.Tipo.HOSPITAL && p.tipo() != Predio.Tipo.ESTACAO && p.tipo() != Predio.Tipo.SHOPPING) {
					continue;
				}
				if (dado(p.semente(), 0, C_TAXI) >= TAXI_NA_FRENTE) {
					continue;
				}
				Object[] achada = this.ruaDaFachada(p, this.ruas);
				if (achada == null) {
					continue;
				}
				Trecho t = (Trecho) achada[0];
				Posicao pos = (Posicao) achada[1];
				if (this.ponto(t, pos.estacao(), pos.lado() >= 0 ? 1 : -1, p.semente(), "na frente " + nome(p.tipo()))) {
					k++;
				}
			}
			com.devilsden.ruinas.cidade.PlantaDaEstacao pe = this.r.plantaDaEstacao(this.c);
			if (pe != null) {
				for (Predio p : pe.predios()) {
					if (p.tipo() != Predio.Tipo.ESTACAO) {
						continue;
					}
					this.contar("estação vista");
					if (dado(p.semente(), 0, C_TAXI) >= TAXI_NA_FRENTE) {
						continue;
					}
					List<Trecho> todas = new ArrayList<>(pe.ruas());
					todas.addAll(this.ruas);
					// a estação olha para a plataforma: o ponto fica na rua mais perto do prédio, de qualquer lado dele
					Object[] achada = this.ruaMaisPerto(p, todas);
					if (achada == null) {
						this.contar("estação sem rua perto");
					}
					if (achada != null) {
						Trecho t = (Trecho) achada[0];
						Posicao pos = (Posicao) achada[1];
						if (this.ponto(t, pos.estacao(), pos.lado() >= 0 ? 1 : -1, p.semente(), "na frente " + nome(p.tipo()), 3)) {
							k++;
						}
					}
				}
			}
			if (this.metropole) {
				// as ruas da metrópole: um ou dois pontos soltos (nas avenidas e nas ruas largas do centro)
				int soltos = 1 + (dado(this.c.semente(), 0, C_RUA_DO_TAXI) < 0.4 ? 1 : 0);
				List<Trecho> boas = new ArrayList<>();
				for (Trecho t : this.ruas) {
					if (t.comprimento() >= 60 && !t.a().equals(this.c) && !t.b().equals(this.c)) {
						boas.add(t);
					}
				}
				for (int i = 0; i < soltos && !boas.isEmpty(); i++) {
					for (int tentativa = 0; tentativa < 12; tentativa++) {
						Trecho t = boas.get((int) (dado(this.c.semente(), 10 * i + tentativa, C_RUA_DO_TAXI + 100) * boas.size()));
						double si = 20 + dado(this.c.semente(), 10 * i + tentativa, C_RUA_DO_TAXI + 200) * (t.comprimento() - 40);
						int lado = dado(this.c.semente(), 10 * i + tentativa, C_RUA_DO_TAXI + 300) < 0.5 ? 1 : -1;
						if (this.ponto(t, si, lado, Povoados.mistura(this.c.semente() ^ (i * 31L + tentativa)), "na rua da metrópole")) {
							break;
						}
					}
				}
			}
		}

		String nome(Predio.Tipo t) {
			return t == Predio.Tipo.HOSPITAL ? "do hospital" : t == Predio.Tipo.ESTACAO ? "da estação" : "do shopping";
		}

		/** O ponto de táxi na rua t, centrado na estação sm, do lado 'lado': as vagas na pista e a guarita na calçada; diz se coube. */
		boolean ponto(Trecho t, double sm, int lado, long semente, String onde) {
			return this.ponto(t, sm, lado, semente, onde, 9);
		}

		/** O mesmo, com a margem das pontas da rua ('margem': 9 nas ruas da cidade; 3 na rua de acesso da estação, de 12 a 29). */
		boolean ponto(Trecho t, double sm, int lado, long semente, String onde, int margem) {
			int vagas = 3 + (int) (dado(semente, 0, C_VAGAS) * 4);
			// a rua curta (o acesso da estação): menos vagas, até 2
			while (vagas > 2 && vagas * 4.0 + 2 * margem + 2 > t.comprimento()) {
				vagas--;
			}
			double comprimento = vagas * 4.0;
			double s0 = Math.max(margem, Math.min(t.comprimento() - margem - comprimento, sm - comprimento / 2));
			double s1 = s0 + comprimento;
			if (s0 < margem || s1 > t.comprimento() - margem) {
				return false;
			}
			for (double si = s0 - 2; si <= s1 + 2; si += 2) {
				if (this.r.desgaste().destruido(t, si)) {
					return false;
				}
			}
			for (Sinalizacao.Ponto po : this.s.pontosDeOnibus(t)) {
				if (po.lado() == lado && po.estacao() < s1 + 4 && po.estacao() + po.comprimento() > s0 - 4) {
					return false;
				}
			}
			double coluna = t.via().meiaPista - 0.6;
			for (double[] res : this.s.reservas(t)) {
				if (res[0] < s1 + 1 && res[1] > s0 - 1 && res[2] < lado * coluna + 1 && res[3] > lado * coluna - 1) {
					return false;
				}
			}
			for (double[] res : this.r.reservasDosBloqueios(t)) {
				if (res[0] < s1 + 2 && res[1] > s0 - 2) {
					return false;
				}
			}
			// as células das vagas: a faixa junto do meio-fio, a cada bloco (o pictograma no meio de cada vaga, o canto na ponta)
			List<Peca> minhas = new ArrayList<>();
			Set<Long> usadas = new HashSet<>();
			double[] dir = Povoados.direcaoNaEstacao(t, sm);
			int rumoDaRua = Sinalizacao.rumo(dir[0], dir[1]);
			int rumoDaCalcada = Sinalizacao.rumo(-dir[1] * lado, dir[0] * lado);
			int paraOMeio = (rumoDaCalcada + 2) & 3;
			for (int v = 0; v < vagas; v++) {
				for (int i = 0; i < 4; i++) {
					double si = s0 + v * 4 + i + 0.5;
					double[] w = Bloqueios.ponto(t, si, lado * coluna);
					int x = (int) Math.floor(w[0]);
					int z = (int) Math.floor(w[1]);
					if (!usadas.add(chave(x, z))) {
						continue;
					}
					Leito le = Leito.em(List.of(t), x, z);
					if (le == null || le.faixa() != Leito.Faixa.PISTA || this.ocupadas.contains(chave(x, z)) || this.naQueda(x, z)) {
						return false;
					}
					int forma;
					int rumo;
					if (i == 2) {
						forma = BlocosDaRua3R.VAGA_CARRO;
						rumo = rumoDaRua;
					} else if (i == 0) {
						// o canto: a linha do lado do meio da rua e a do começo da vaga (o canto do desenho tem a de cima e a da esquerda)
						int atras = (rumoDaRua + 2) & 3;
						forma = BlocosDaRua3R.VAGA_CANTO;
						rumo = atras == ((paraOMeio + 3) & 3) ? paraOMeio : (paraOMeio + 1) & 3;
						if (atras != ((paraOMeio + 3) & 3)) {
							forma = BlocosDaRua3R.VAGA_LADO;
							rumo = paraOMeio;
						}
					} else {
						forma = BlocosDaRua3R.VAGA_LADO;
						rumo = paraOMeio;
					}
					boolean apagada = dado(semente, v * 8L + i, C_VAGAS + 1) < 0.35;
					minhas.add(new Peca(x, z, VAGA, rumo, forma | (apagada ? 1 : 0) << 3, PINTADA));
				}
			}
			// a guarita na calçada, junto da primeira vaga (o meio-fio), virada para a rua
			double sg = s0 + 1.5;
			double[] wg = Bloqueios.ponto(t, sg, lado * (t.via().meiaPista + 1.0));
			int gx = (int) Math.floor(wg[0]);
			int gz = (int) Math.floor(wg[1]);
			Leito lg = Leito.em(List.of(t), gx, gz);
			double ug = dado(semente, 0, C_GUARITA);
			int estado = ug < 0.55 ? BlocosDaRua3R.GUARITA_INTEIRA : ug < 0.85 ? BlocosDaRua3R.GUARITA_SEM_PORTA : BlocosDaRua3R.GUARITA_TOMBADA;
			boolean guarita = lg != null && lg.faixa() == Leito.Faixa.CALCADA && !this.ocupadas.contains(chave(gx, gz)) && !this.naQueda(gx, gz)
					&& !PostesDeLuz.perto(t, this.r.desgaste(), sg, lado, 1.5);
			int[] seg = Sinalizacao.passo(rumoDaRua);
			if (guarita && estado == BlocosDaRua3R.GUARITA_TOMBADA) {
				// tombada: deitada ao longo da calçada (a de cima na célula seguinte)
				Leito l2 = Leito.em(List.of(t), gx + seg[0], gz + seg[1]);
				guarita = l2 != null && l2.faixa() == Leito.Faixa.CALCADA && !this.ocupadas.contains(chave(gx + seg[0], gz + seg[1]));
			}
			if (!guarita) {
				return false;
			}
			if (estado == BlocosDaRua3R.GUARITA_TOMBADA) {
				minhas.add(new Peca(gx, gz, GUARITA, rumoDaRua, estado, NO_CHAO));
				minhas.add(new Peca(gx + seg[0], gz + seg[1], GUARITA, rumoDaRua, estado | 4, NO_CHAO));
			} else {
				minhas.add(new Peca(gx, gz, GUARITA, (rumoDaCalcada + 2) & 3, estado, NO_CHAO));
				minhas.add(new Peca(gx, gz, GUARITA, (rumoDaCalcada + 2) & 3, estado | 4, EM_CIMA));
			}
			for (Peca p : minhas) {
				this.ocupadas.add(chave(p.x(), p.z()));
			}
			this.feita.pecas.addAll(minhas);
			double[] w0 = Bloqueios.ponto(t, s0 + 0.5, lado * coluna);
			this.feita.pontos.add(new PontoDeTaxi(TipoDoPonto.TAXI, t, s0, comprimento, lado, coluna, vagas, (int) Math.floor(w0[0]), (int) Math.floor(w0[1]),
					rumoDaRua, gx, gz, estado));
			this.contar("táxi " + onde);
			this.contar("guarita " + new String[] {"inteira", "sem a porta", "tombada"}[estado]);
			return true;
		}

		/** A rua da fachada do prédio (a paralela mais perto do meio dela) e a posição do meio nela (a conta da coleta). */
		Object[] ruaDaFachada(Predio p, List<Trecho> ruas) {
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

		/** A rua mais perto do meio do prédio (de qualquer lado; a 25 ou menos da beira dele) e a posição do meio nela, ou null. */
		Object[] ruaMaisPerto(Predio p, List<Trecho> ruas) {
			double cx = (p.x0() + p.x1() + 1) / 2.0;
			double cz = (p.z0() + p.z1() + 1) / 2.0;
			double meio = Math.max(p.largura(), p.profundidade()) / 2.0;
			Trecho rua = null;
			Posicao pos = null;
			for (Trecho t : ruas) {
				Posicao q = Povoados.posicao(t, cx, cz);
				if (q == null || q.estacao() <= 2 || q.estacao() >= t.comprimento() - 2 || Math.abs(q.lado()) > meio + t.via().borda + 25) {
					continue;
				}
				if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
					rua = t;
					pos = q;
				}
			}
			return rua == null ? null : new Object[] {rua, pos};
		}

		/** O ponto de mototáxi na praça da vila: as vagas da moto em fila na beira e o banco de madeira. */
		void mototaxi() {
			if (dado(this.c.semente(), 0, C_MOTOTAXI) >= MOTOTAXI_NA_PRACA) {
				return;
			}
			Predio praca = null;
			for (Predio p : this.predios) {
				if (p.tipo() == Predio.Tipo.PRACA) {
					praca = p;
				}
			}
			if (praca == null) {
				return;
			}
			int motos = 2 + (int) (dado(this.c.semente(), 1, C_MOTOTAXI) * 4);
			int lado0 = (int) (dado(this.c.semente(), 2, C_MOTOTAXI) * 4);
			for (int k = 0; k < 4; k++) {
				int lado = (lado0 + k) & 3;
				// a fila na 2ª fileira da beira, a partir do canto (os postes ficam nos cantos), a moto de frente para fora
				int[] dentro = Sinalizacao.passo((lado + 2) & 3);
				int[] ao = Sinalizacao.passo((lado + 1) & 3);
				int[] canto = switch (lado) {
					case 0 -> new int[] {praca.x0() + 3, praca.z0()};
					case 1 -> new int[] {praca.x1(), praca.z0() + 3};
					case 2 -> new int[] {praca.x1() - 3, praca.z1()};
					default -> new int[] {praca.x0(), praca.z1() - 3};
				};
				List<Peca> minhas = new ArrayList<>();
				boolean cabe = true;
				for (int i = 0; i <= motos && cabe; i++) {
					int x = canto[0] + dentro[0] + ao[0] * i;
					int z = canto[1] + dentro[1] + ao[1] * i;
					cabe = !this.ocupadas.contains(chave(x, z)) && praca.contem(x, z);
					if (i < motos) {
						minhas.add(new Peca(x, z, VAGA, lado, BlocosDaRua3R.VAGA_MOTO | (dado(this.c.semente(), 10 + i, C_MOTOTAXI) < 0.3 ? 1 : 0) << 3,
								PINTADA));
					} else {
						minhas.add(new Peca(x, z, BANCO, (lado + 2) & 3, 0, NO_CHAO));
					}
				}
				if (!cabe) {
					continue;
				}
				this.feita.pecas.addAll(minhas);
				for (Peca p : minhas) {
					this.ocupadas.add(chave(p.x(), p.z()));
				}
				int x0 = canto[0] + dentro[0];
				int z0 = canto[1] + dentro[1];
				this.feita.pontos.add(new PontoDeTaxi(TipoDoPonto.MOTOTAXI, null, 0, motos, lado, 0, motos, x0, z0, (lado + 1) & 3, -1, -1, -1));
				this.contar("mototáxi na praça");
				return;
			}
		}

		// ------------------------------------------------------------------------------------- o cartaz no poste
		void aneis() {
			for (Trecho t : this.ruas) {
				boolean doCentro = this.metropole ? t.via() == Via.AVENIDA && Math.hypot(t.a().x() - this.c.x(), t.a().z() - this.c.z()) < this.c.raio() * 0.55
						: t.a().equals(this.c) || t.b().equals(this.c);
				if (!doCentro) {
					continue;
				}
				double espaco = PostesDeLuz.espaco(t);
				for (long k = 0; k * espaco < t.comprimento(); k++) {
					PostesDeLuz.Poste p = PostesDeLuz.daEstacao(t, this.r.desgaste(), k);
					if (p == null || p.estado() != PostesDeLuz.Estado.INTEIRO || dado(t.semente(), k, C_POSTE) >= CARTAZ_NO_POSTE || this.naQueda(p.x(), p.z())) {
						continue;
					}
					int imagem = (int) (dado(t.semente(), k, C_POSTE + 100) * BlocosDaRua3R.IMAGENS_DO_PAINEL);
					int rasgado = dado(t.semente(), k, C_POSTE + 200) < 0.4 ? 1 : 0;
					int rumo = Sinalizacao.rumo(-p.dirZ() * p.lado(), p.dirX() * p.lado());
					this.feita.aneis.add(new int[] {p.x(), p.z(), imagem, rasgado, (rumo + 2) & 3});
					this.contar("cartaz no poste");
				}
			}
		}
	}

	// ============================================================================================ as cruzes da rodovia
	/**
	 * As CRUZES de uma rodovia (⚑ a ficha: 1 a cada 15 a 25 km, λ ~0,5 por caminhada de 10 km; metade perto de uma curva, de uma ponte ou
	 * de um batido no poste; a capelinha em 25%): perto de um poste BATIDO (7% de cada um: a posição é a dos PostesDeLuz, a que o NoPoste
	 * do Carros lê), numa curva (a cada 400, a direção virando mais de 12 graus em 80: 20%) e solta (a cada 1.000: 2,5%); a 1 bloco da beira de
	 * fora do acostamento, de frente para a pista; nunca a menos de 300 de outra.
	 */
	static DaRodovia cruzes(Rodovias r, Trecho t) {
		DaRodovia feita = new DaRodovia();
		List<double[]> candidatas = new ArrayList<>();
		double espaco = PostesDeLuz.espaco(t);
		List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, r.desgaste());
		for (long k = 0; k * espaco < t.comprimento(); k++) {
			PostesDeLuz.Poste p = PostesDeLuz.daEstacao(t, r.desgaste(), pedacos, k);
			if (p != null && p.estado() == PostesDeLuz.Estado.BATIDO && dado(t.semente(), k, C_CRUZ) < 0.07) {
				candidatas.add(new double[] {p.estacao() + 3 + dado(t.semente(), k, C_CRUZ + 1) * 5, p.lado(), 0});
			}
		}
		for (int k = 1; (k + 1) * 400 < t.comprimento(); k++) {
			double s = k * 400;
			double[] a = Povoados.direcaoNaEstacao(t, s - 40);
			double[] b = Povoados.direcaoNaEstacao(t, s + 40);
			double angulo = Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, a[0] * b[0] + a[1] * b[1]))));
			if (angulo > 12 && dado(t.semente(), k, C_CRUZ + 2) < 0.2) {
				candidatas.add(new double[] {s, dado(t.semente(), k, C_CRUZ + 3) < 0.5 ? 1 : -1, 1});
			}
		}
		for (int k = 1; (k + 1) * 1000 < t.comprimento(); k++) {
			if (dado(t.semente(), k, C_CRUZ + 4) < 0.025) {
				candidatas.add(new double[] {k * 1000 + dado(t.semente(), k, C_CRUZ + 5) * 600, dado(t.semente(), k, C_CRUZ + 6) < 0.5 ? 1 : -1, 2});
			}
		}
		candidatas.sort((x, y) -> Double.compare(x[0], y[0]));
		double ultima = -1e9;
		int i = 0;
		for (double[] cd : candidatas) {
			double s = cd[0];
			i++;
			if (s < 150 || s > t.comprimento() - 150 || s - ultima < 300 || r.desgaste().destruido(t, s)) {
				continue;
			}
			int lado = (int) cd[1];
			// no acostamento, na coluna de fora (o chão firme da Estrada; no talude, a escada e a laje recusavam a cruz)
			double[] w = Bloqueios.ponto(t, s, lado * (t.via().borda - 0.5));
			// o bloco cujo meio a Estrada põe nessa coluna (na pista na diagonal, o bloco do ponto pode cair na pista ou no talude)
			int[] col = colunaDeFora(t, (int) Math.floor(w[0]), (int) Math.floor(w[1]), lado);
			if (col == null) {
				feita.conta.merge("sem a coluna de fora", 1, Integer::sum);
				continue;
			}
			int x = col[0];
			int z = col[1];
			if (Defensas.naCidadeDaPonta(t, x + 0.5, z + 0.5)) {
				feita.conta.merge("na cidade da ponta (não nasce)", 1, Integer::sum);
				continue;
			}
			// a coluna é a mesma da defensa: onde ela está, a cruz não nasce (a 6ª rodada de fotos achou a cruz caída recusada pela lâmina)
			if (temDefensa(r, t, s, lado, x, z)) {
				feita.conta.merge("na defensa (não nasce)", 1, Integer::sum);
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, s);
			int paraAPista = Sinalizacao.rumo(dir[1] * lado, -dir[0] * lado);
			long sc = Povoados.mistura(t.semente() ^ (long) (s * 16));
			double u = dado(sc, 0, C_CRUZ_JEITO);
			int forma = u < 0.25 ? BlocosDaRua3R.CRUZ_DE_MADEIRA : u < 0.35 ? BlocosDaRua3R.CRUZ_DE_CANO : u < 0.45 ? BlocosDaRua3R.CRUZ_SEM_TINTA
					: u < 0.60 ? BlocosDaRua3R.DUAS_CRUZES : u < 0.75 ? BlocosDaRua3R.CRUZ_CAIDA : u < 0.90 ? BlocosDaRua3R.CAPELINHA
							: BlocosDaRua3R.CAPELINHA_SEM_VIDRO;
			feita.pecas.add(new Peca(x, z, CRUZ, paraAPista, forma, NO_CHAO));
			if (forma == BlocosDaRua3R.DUAS_CRUZES && dado(sc, 1, C_CRUZ_JEITO) < 0.5) {
				// a terceira, ao lado (ao longo da pista)
				int[] ao = Sinalizacao.passo(Sinalizacao.rumo(dir[0], dir[1]));
				if (naColunaDeFora(t, x + ao[0], z + ao[1], lado)) {
					feita.pecas.add(new Peca(x + ao[0], z + ao[1], CRUZ, paraAPista, BlocosDaRua3R.CRUZ_SEM_TINTA, NO_CHAO));
					feita.conta.merge("três cruzes", 1, Integer::sum);
				}
			}
			feita.conta.merge(new String[] {"perto de um batido", "na curva", "solta"}[(int) cd[2]], 1, Integer::sum);
			feita.conta.merge("forma " + forma, 1, Integer::sum);
			ultima = s;
		}
		for (Peca p : feita.pecas) {
			feita.porChunk.computeIfAbsent(chave(p.x() >> 4, p.z() >> 4), k -> new ArrayList<>()).add(p);
		}
		return feita;
	}

	/** O meio do bloco (x, z) está na coluna de fora do acostamento do lado (|lado| em [borda − 1, borda): a coluna da defensa)? */
	static boolean naColunaDeFora(Trecho t, int x, int z, int lado) {
		double a = Povoados.posicao(t, x + 0.5, z + 0.5).lado() * lado;
		return a >= t.via().borda - 1 && a < t.via().borda;
	}

	/** O bloco da coluna de fora do acostamento mais perto de (x, z), entre os 9 em volta (o do meio primeiro); null se nenhum. */
	static int[] colunaDeFora(Trecho t, int x, int z, int lado) {
		int[] melhor = null;
		double erro = Double.MAX_VALUE;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				double a = Povoados.posicao(t, x + dx + 0.5, z + dz + 0.5).lado() * lado;
				if (a >= t.via().borda - 1 && a < t.via().borda) {
					double e = Math.abs(a - (t.via().borda - 0.5)) + 0.3 * (Math.abs(dx) + Math.abs(dz));
					if (e < erro) {
						erro = e;
						melhor = new int[] {x + dx, z + dz};
					}
				}
			}
		}
		return melhor;
	}

	/** A defensa (a Defensas, pelo chão cru do greide) está na coluna de fora do acostamento desta estação e deste lado? */
	static boolean temDefensa(Rodovias r, Trecho t, double s, int lado, int x, int z) {
		int h = (int) Math.floor(r.greide().altura(t, s));
		int chao = r.greide().chaoEm(x, z);
		Defensas.Onde onde = Defensas.onde(t, s, h, chao, Leito.ponte(h, chao));
		return onde != null && Defensas.temNoPedaco(t, s, lado, onde) && Defensas.forma(t, s, lado) >= 0;
	}

	// ============================================================================================ o chunk
	/** As peças da 3R no chunk de canto (x0, z0): as das cidades perto e as das rodovias que passam; diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa3R.ativa()) {
			return false;
		}
		int cx = x0 >> 4;
		int cz = z0 >> 4;
		long k = chave(cx, cz);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Povoado no : cidadesPerto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			Cidade c = daCidade(rodovias, no);
			for (Peca p : c.pecasPorChunk.getOrDefault(k, List.of())) {
				fez |= por(level, pos, p);
			}
			for (int[] a : c.aneisPorChunk.getOrDefault(k, List.of())) {
				fez |= anel(level, pos, a);
			}
			for (Fita f : c.fitasPorChunk.getOrDefault(k, List.of())) {
				fez |= fita(level, pos, f, x0, z0);
			}
		}
		for (Trecho t : rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (Peca p : daRodovia(rodovias, t).porChunk.getOrDefault(k, List.of())) {
				fez |= por(level, pos, p);
			}
		}
		return fez;
	}

	/** O topo firme da coluna (pula o ar e as plantas; na água, MIN). */
	static int topo(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z) {
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		BlockState s = level.getBlockState(pos.set(x, topo, z));
		while (topo > level.getMinBuildHeight() && (s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty())) {
			topo--;
			s = level.getBlockState(pos.set(x, topo, z));
		}
		return s.getFluidState().isEmpty() ? topo : Integer.MIN_VALUE;
	}

	static boolean livre(BlockState s) {
		return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty();
	}

	/** Põe a peça pela regra dela (o chão firme, a pista pintada, em cima do de baixo). */
	static boolean por(WorldGenLevel level, BlockPos.MutableBlockPos pos, Peca p) {
		int topo = topo(level, pos, p.x(), p.z());
		if (topo == Integer.MIN_VALUE) {
			return false;
		}
		BlockState chao = level.getBlockState(pos.set(p.x(), topo, p.z()));
		if (p.regra() == PINTADA) {
			boolean laje = chao.getBlock() instanceof SlabBlock && chao.getValue(SlabBlock.TYPE) == SlabType.BOTTOM;
			if (!laje && !chao.isFaceSturdy(level, pos, Direction.UP)) {
				return false;
			}
			if (!livre(level.getBlockState(pos.set(p.x(), topo + 1, p.z())))) {
				return false;
			}
			level.setBlock(pos, estado(p).setValue(BlocosDaRua2R.LAJE, laje), 2);
			return true;
		}
		if (p.regra() == EM_CIMA) {
			// a de cima (a guarita, a pilha): em cima da de baixo, que já está no mundo (a peça de baixo vem antes na lista)
			BlockState embaixo = chao;
			if (!embaixo.is(estado(p).getBlock()) && !embaixo.is(BlocosRuinas.PNEUS) && !embaixo.is(BlocosDaLogistica.PALLET)) {
				return false;
			}
			if (!livre(level.getBlockState(pos.set(p.x(), topo + 1, p.z())))) {
				return false;
			}
			level.setBlock(pos, estado(p), 2);
			return true;
		}
		// no chão firme: a laje da calçada (a de hoje e a dos lotes) vira o bloco inteiro de calçada, e a peça fica em cima; a laje de baixo da
		// pista (a rua de meio bloco: a 1ª revisão das fotos achou a barricada sumida nela) vira a laje dupla do mesmo material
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
		if (!livre(level.getBlockState(pos.set(p.x(), topo + 1, p.z())))) {
			return false;
		}
		level.setBlock(pos, estado(p), 2);
		return true;
	}

	static Direction frente(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}

	/** O estado do bloco da peça. */
	public static BlockState estado(Peca p) {
		Direction f = frente(p.rumo());
		return switch (p.coisa()) {
			case CONE -> BlocosDaPolicia.CONE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(com.devilsden.ruinas.bloco.PecaDeRua.CAIDO, p.estado() == 1);
			case CAVALETE -> BlocosDaPolicia.CAVALETE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(com.devilsden.ruinas.bloco.PecaDeRua.CAIDO, p.estado() == 1);
			case PNEUS -> BlocosRuinas.PNEUS.defaultBlockState();
			case TAMBOR -> BlocosRuinas.TAMBOR.defaultBlockState();
			case SACOS -> BlocosMilitares.SACOS_DE_AREIA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f);
			case ENTULHO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case LAJE_DE_ENTULHO -> BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
			case PALLET -> BlocosDaLogistica.PALLET.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f);
			case PORTAO -> painel(BlocosRuinas.PORTA_DE_ACO, (p.rumo() & 1) == 1);
			case ALAMBRADO -> painel(BlocosRuinas.ALAMBRADO, (p.rumo() & 1) == 1);
			case GUARITA -> BlocosDaRua3R.GUARITA_DE_TAXI.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDaRua.CIMA, (p.estado() & 4) != 0).setValue(BlocosDaRua3R.ESTADO_3, p.estado() & 3);
			case VAGA -> BlocosDaRua3R.VAGA_PINTADA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDaRua3R.FORMA_5, p.estado() & 7).setValue(BlocosDaRua3R.APAGADA, (p.estado() & 8) != 0);
			case CRUZ -> BlocosDaRua3R.CRUZ_DE_BEIRA_DE_ESTRADA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f)
					.setValue(BlocosDaRua3R.FORMA_7, p.estado());
			case BANCO -> BlocosRuinas.BANCO_DO_PONTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f);
			default -> BlocosRuinas.ENTULHO.defaultBlockState();
		};
	}

	/** O painel de grade (o portão de casa arrancado, o alambrado) correndo ao longo do eixo x (emX) ou do z: as ligações dos dois lados. */
	static BlockState painel(Block b, boolean emX) {
		BlockState s = b.defaultBlockState();
		return emX ? s.setValue(net.minecraft.world.level.block.IronBarsBlock.EAST, true).setValue(net.minecraft.world.level.block.IronBarsBlock.WEST, true)
				: s.setValue(net.minecraft.world.level.block.IronBarsBlock.NORTH, true).setValue(net.minecraft.world.level.block.IronBarsBlock.SOUTH, true);
	}

	/** O anel de cartaz no 2º bloco do poste de luz (o de baixo é o pé): troca o cano de pé pelo cano com o anel. */
	static boolean anel(WorldGenLevel level, BlockPos.MutableBlockPos pos, int[] a) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, a[0], a[1]) - 1;
		int fundo = level.getMinBuildHeight();
		// desce até o cano de pé mais baixo
		int baixo = Integer.MIN_VALUE;
		for (int yy = y; yy > Math.max(fundo, y - 14); yy--) {
			BlockState s = level.getBlockState(pos.set(a[0], yy, a[1]));
			if (s.is(BlocosRuinas.POSTE) && s.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y) {
				baixo = yy;
			} else if (baixo != Integer.MIN_VALUE) {
				break;
			}
		}
		if (baixo == Integer.MIN_VALUE) {
			return false;
		}
		BlockState alvo = level.getBlockState(pos.set(a[0], baixo + 1, a[1]));
		if (!alvo.is(BlocosRuinas.POSTE) || alvo.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
			return false;
		}
		level.setBlock(pos, BlocosDaRua3R.CARTAZ_NO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente(a[4]))
				.setValue(BlocosDaRua3R.IMAGEM_12, a[2]).setValue(BlocosDaRua3R.ESTADO_2, a[3]), 2);
		return true;
	}

	/** O y do bloco da ponta (o cone ou o cavalete) na coluna, lido no mundo; MIN se não há. */
	static int pontaNoMundo(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int coisa) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
		for (int yy = y; yy > y - 6; yy--) {
			BlockState s = level.getBlockState(pos.set(x, yy, z));
			if (coisa == CONE && s.is(BlocosDaPolicia.CONE) || coisa == CAVALETE && s.is(BlocosDaPolicia.CAVALETE)) {
				return yy;
			}
		}
		return Integer.MIN_VALUE;
	}

	/** A fita: o nó dos fios em cima da ponta A guarda o fio (esticado, frouxo, partido ou caído); a ponta de lá, no mundo ou pela conta. */
	static boolean fita(WorldGenLevel level, BlockPos.MutableBlockPos pos, Fita f, int x0, int z0) {
		int yA;
		if (f.coisaA() < 0) {
			int t = topo(level, pos, f.ax(), f.az());
			if (t == Integer.MIN_VALUE) {
				return false;
			}
			yA = t + 1;
		} else {
			yA = pontaNoMundo(level, pos, f.ax(), f.az(), f.coisaA());
			if (yA == Integer.MIN_VALUE) {
				return false;
			}
		}
		boolean aqui = f.bx() >= x0 && f.bx() <= x0 + 15 && f.bz() >= z0 && f.bz() <= z0 + 15;
		int yB = f.yB();
		if (aqui && f.coisaB() >= 0) {
			int lido = pontaNoMundo(level, pos, f.bx(), f.bz(), f.coisaB());
			yB = lido == Integer.MIN_VALUE ? yB : lido;
		}
		int ny = yA + 1;
		if (!level.getBlockState(pos.set(f.ax(), ny, f.az())).isAir()) {
			return false;
		}
		Material m = f.amarela() ? Material.FITA_AMARELA : Material.FITA_VERMELHA;
		double dx = f.bx() - f.ax();
		double dz = f.bz() - f.az();
		List<FichaDosFios.Fio> fios = new ArrayList<>();
		if (f.jeito() == 3) {
			// caída: no chão, de uma ponta à outra (um pouco torta no meio)
			double mx = (f.ax() + f.bx()) / 2.0 + 0.5 + (Math.floorMod(f.ax() * 31 + f.bz(), 5) - 2) * 0.15;
			double mz = (f.az() + f.bz()) / 2.0 + 0.5;
			int ym = Math.min(yA, yB);
			fios.addAll(FichaDosFios.noChao(List.of(new double[] {f.ax() + 0.5, yA + 0.03, f.az() + 0.5}, new double[] {mx, ym + 0.03, mz},
					new double[] {f.bx() + 0.5, yB + 0.03, f.bz() + 0.5}), m));
		} else {
			double[] a = FichaDosFios.pontaEm(f.coisaA() == CONE ? Ponta.CONE : Ponta.CAVALETE, f.ax(), yA, f.az(), f.rumoA(), dx, dz, 0);
			double[] b = FichaDosFios.pontaEm(f.coisaB() == CONE ? Ponta.CONE : Ponta.CAVALETE, f.bx(), yB, f.bz(), f.rumoB(), -dx, -dz, 0);
			if (f.jeito() == 2) {
				// partida: o pedaço que pende da ponta A até perto do chão (o resto sumiu)
				fios.add(FichaDosFios.queda(a, dx, dz, 0.55, m, f.desbotada(), 0.5));
			} else {
				fios.add(FichaDosFios.fita(a, b, m, f.jeito() == 0 ? 0.012 : 0.07, f.desbotada(), new int[] {f.bx(), yB, f.bz()}));
			}
		}
		level.setBlock(pos, BlocosDaEnergia.NO_DOS_FIOS.defaultBlockState(), 2);
		if (level.getBlockEntity(pos) instanceof FiosBlockEntity be) {
			List<FichaDosFios.Fio> rel = new ArrayList<>();
			for (FichaDosFios.Fio fio : fios) {
				rel.add(fio.relativo(f.ax(), ny, f.az()));
			}
			be.guardar(rel);
		}
		return true;
	}
}
