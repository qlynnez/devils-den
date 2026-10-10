package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Avioes.Cena;
import com.devilsden.carros.Avioes.Contexto;
import com.devilsden.carros.Avioes.Mesa;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Marca;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Tipo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * OS AVIÕES CAÍDOS FORA DOS AEROPORTOS (M4A2f, 09/10/2026; o plano do M4A2, 5 e 8.3; o estudo da destruição, 4.2 e 6; o pedido do dono:
 * as partes "espalhadas pelo ambiente", e em 08/10/2026, "Sim, dentro e fora"). Conta pura, no nível 3: lê a queda das Ruínas
 * (QuedasDoMundo, o nível 2: onde, o tipo, o porte, o caminho, o destroço principal, o fogo, o buraco do nariz e as craterinhas) e põe o
 * avião com as CENAS DOS AEROPORTOS (CenasDosAvioes: a mesma ficha, a pintura, o desgaste, o queimado, as peças soltas e os miúdos) no
 * CHÃO DA QUEDA (ChaoDasQuedas: o topo de cada coluna do núcleo pela conta das Ruínas, o mesmo que o ChaoDaQueda escreve):
 * <ul>
 * <li>a QUEDA inteira: o destroçado (D3) ao longo do caminho, o tonel da asa no destroço principal (CenasDosAvioes.destrocado; a cauda de
 * pé em 60%);</li>
 * <li>a BARRIGA: o partido (D2) no fim do sulco, em 2 ou 3 grupos de barriga (CenasDosAvioes.partido; os pequenos capotam em metade);</li>
 * <li>o NARIZ cravado e a CAUDA de pé: CenasDasQuedas.</li>
 * </ul>
 * A SAÍDA (saida): se a cena do tipo não cabe, o chão já tem a marca (o ChaoDaQueda cavou o sulco, o buraco, as craterinhas e queimou
 * o fogo); para não ficar a cicatriz vazia, o destroçado (D3) ao longo do mesmo caminho e, se nem ele cabe, só as peças e os miúdos.
 * O FOGO é o da queda (o chão queimado é das Ruínas, como o do acidente do aeroporto: a cena é a ACIDENTE, e o mod Carros não queima o
 * chão dela); as seções e as peças perto dele ficam queimadas. MEIO COBERTOS (o estudo, 6.2: "o monte de areia em volta... posto pelo
 * Estacionar, calculado na conta"): em volta de uma parte das seções soltas e das peças, o MONTE (o chão do bioma, ou o queimado dentro
 * do fogo) nas células livres da camada de cima do chão, ao lado da pegada delas: a areia que o avião levantou cobre a beirada de baixo.
 * Nada entra no chão da conta; o monte é posto depois de tudo, só na célula livre, longe dos outros objetos.
 * <p>
 * OS SORTEIOS: os sais 0xCA77_0020 (a cena: a família, o comprimento, a ponta e a ficha) e 0xCA77_0021 (os montes), pela semente da
 * queda; a pintura pelo Montagem.SAL_FICHA. Calculado uma vez por queda e guardado ("get, calcular fora, putIfAbsent"); cada chunk põe
 * só o que é dele (Estacionar): a ordem dos chunks não muda nada.
 */
public final class Quedas {
	public static final long SAL_CENA = 0xCA77_0020L;
	public static final long SAL_MONTES = 0xCA77_0021L;
	/** As seções soltas e as peças meio cobertas pelo monte, e as células da beira que ganham o monte. */
	static final double MEIO_COBERTA = 0.35;
	static final double MONTE_NA_CELULA = 0.7;
	/** As vezes que a queda inteira tenta o campo, e os passos ao longo do caminho da barriga. */
	static final int VEZES = 3;
	static final double[] AO_LONGO = {0, 4, -4, 8, -8};
	/** O jeito do avião da saída (a contagem e a câmera): o destroçado ao longo do caminho, ou só as peças e os miúdos. */
	public static final String DESTROCADO_DE_SAIDA = "destrocado_de_saida";
	public static final String SO_AS_PECAS = "so_as_pecas";
	/** Onde o plano começa (os testes da saída): a cena do tipo, o destroçado de saída ou só as peças. */
	static final int PELA_CENA = 0;
	static final int PELO_DESTROCADO = 1;
	static final int PELAS_PECAS = 2;

	private static final Map<Long, Plano> GUARDADOS = new ConcurrentHashMap<>();

	private Quedas() {
	}

	/** Uma célula do MONTE (o chão do bioma, ou o chão queimado dentro do fogo da queda). */
	public record Monte(int x, int y, int z, boolean queimado) {
	}

	/**
	 * O plano de uma queda: a queda (as Ruínas), o plano dos aviões (as seções, as peças, os miúdos; um avião só, ou nenhum se não coube) e
	 * os montes.
	 */
	public record Plano(Queda queda, Avioes.Plano avioes, List<Monte> montes) {
		/** O avião da queda (o resumo), ou null se não coube. */
		public Avioes.Aviao aviao() {
			return this.avioes.avioes().isEmpty() ? null : this.avioes.avioes().get(0);
		}
	}

	/** O que o chunk põe das quedas: o que vai junto com os aviões dos aeroportos (as seções, as peças, os miúdos) e os montes. */
	public record NoChunk(Avioes.NoChunk avioes, List<Monte> montes) {
		/** Os aviões dos aeroportos com os das quedas (o Estacionar põe tudo do mesmo jeito). */
		public Avioes.NoChunk junto(Avioes.NoChunk dosAeroportos) {
			if (this.avioes.vazio()) {
				return dosAeroportos;
			}
			List<Avioes.Secao> s = new ArrayList<>(dosAeroportos.secoes());
			s.addAll(this.avioes.secoes());
			List<Avioes.PecaSolta> p = new ArrayList<>(dosAeroportos.pecas());
			p.addAll(this.avioes.pecas());
			List<Avioes.Miudo> m = new ArrayList<>(dosAeroportos.miudos());
			m.addAll(this.avioes.miudos());
			List<int[]> q = new ArrayList<>(dosAeroportos.queimar());
			q.addAll(this.avioes.queimar());
			return new Avioes.NoChunk(s, p, m, q);
		}

		/**
		 * Os MONTES do chunk, por último (depois dos miúdos): só na célula livre (o ar, a planta: nunca um pedaço de veículo nem um miúdo)
		 * em cima de bloco firme; o chão do bioma (Estrada.chaoDoBioma: a areia queimada no deserto, o cascalho, a lama seca, a terra
		 * grossa) ou o chão queimado. Diz se pôs algum.
		 */
		public boolean montes(WorldGenLevel level, BlockPos.MutableBlockPos pos) {
			boolean fez = false;
			for (Monte k : this.montes) {
				BlockState aqui = level.getBlockState(pos.set(k.x(), k.y(), k.z()));
				if (!aqui.canBeReplaced() || aqui.is(BlocosCarros.PARTE) || aqui.is(BlocosCarros.CARRO) || !aqui.getFluidState().isEmpty()) {
					continue;
				}
				BlockState baixo = level.getBlockState(pos.set(k.x(), k.y() - 1, k.z()));
				if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
					continue;
				}
				BlockState bloco = k.queimado() ? BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState()
						: Estrada.chaoDoBioma(level, pos.set(k.x(), k.y(), k.z())).defaultBlockState();
				level.setBlock(pos.set(k.x(), k.y(), k.z()), bloco, 2);
				fez = true;
			}
			return fez;
		}
	}

	/** O que as quedas perto põem no chunk de (x0, z0) a (x1, z1). */
	public static NoChunk perto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Avioes.Secao> secoes = new ArrayList<>();
		List<Avioes.PecaSolta> pecas = new ArrayList<>();
		List<Avioes.Miudo> miudos = new ArrayList<>();
		List<Monte> montes = new ArrayList<>();
		for (Queda q : r.quedas().perto(x0, z0, x1, z1, 2)) {
			NoChunk n = noChunk(daQueda(q, r), x0, z0, x1, z1);
			secoes.addAll(n.avioes().secoes());
			pecas.addAll(n.avioes().pecas());
			miudos.addAll(n.avioes().miudos());
			montes.addAll(n.montes());
		}
		return new NoChunk(new Avioes.NoChunk(secoes, pecas, miudos, List.of()), montes);
	}

	/** O que o plano de uma queda põe no chunk (o teste da ordem dos chunks confere por aqui). */
	static NoChunk noChunk(Plano pl, int x0, int z0, int x1, int z1) {
		Avioes.NoChunk a = Avioes.noChunk(pl.avioes(), x0, z0, x1, z1);
		List<Monte> montes = new ArrayList<>();
		for (Monte k : pl.montes()) {
			if (k.x() >= x0 && k.x() <= x1 && k.z() >= z0 && k.z() <= z1) {
				montes.add(k);
			}
		}
		return new NoChunk(a, montes);
	}

	/** O plano da queda, calculado uma vez e guardado. */
	public static Plano daQueda(Queda q, Rodovias r) {
		long mundo = Avioes.mundo(r);
		long chave = q.semente() ^ mundo * 0x9E3779B97F4A7C15L;
		Plano guardado = GUARDADOS.get(chave);
		if (guardado != null) {
			return guardado;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		Plano feito = calcular(q, mundo);
		Plano antes = GUARDADOS.putIfAbsent(chave, feito);
		return antes != null ? antes : feito;
	}

	/** Esquece o que foi guardado (o fim de cada classe de teste). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/**
	 * O plano da queda (sem guardar): a família pelo porte (a que não existe cai no jato_medio), o comprimento e a ponta pelo sal da cena,
	 * o grau pelo tipo (a barriga D2; o resto D3) e o fogo da queda; a cena do tipo (ou a saída); depois, os montes.
	 */
	static Plano calcular(Queda q, long mundo) {
		return calcular(q, mundo, PELA_CENA);
	}

	/** O mesmo, começando por 'desde' (PELA_CENA no jogo; os testes forçam a saída). */
	static Plano calcular(Queda q, long mundo, int desde) {
		return calcular(q, mundo, desde, CenasDosAvioes.ORDEM_DE_SEMPRE);
	}

	/**
	 * O mesmo, com a ordem do destroçado dada (M4A2h-d, 10/10/2026): a de sempre no jogo (CenasDosAvioes.tDoPapel); a prova do
	 * QuedasTest.oErmoNaoMudaComAOrdemDaCidade passa a da cidade (QuedasNaMetropole.ordem).
	 */
	static Plano calcular(Queda q, long mundo, int desde, java.util.function.Function<FamiliaDeAviao.Papel, double[]> ordem) {
		long t0 = System.nanoTime();
		ChaoDasQuedas chao = new ChaoDasQuedas(q);
		long semente = Povoados.mistura(q.semente() ^ SAL_CENA);
		Mesa m = new Mesa(chao, semente, mundo, q.internacional(), Avioes.corDaCidade(q.cidade() != 0 ? q.cidade() : q.semente()));
		SplittableRandom r = m.sorteio(SAL_CENA, 0);
		double uComprimento = r.nextDouble();
		boolean ponta = r.nextDouble() < ("jato_largo".equals(q.porte()) ? Avioes.PONTA_LONGA : Avioes.PONTA_CURVA);
		long sementeDoAviao = r.nextLong();
		FamiliaDeAviao f = Avioes.familia(q.porte());
		int n = Avioes.comprimento(f, q.internacional() ? Avioes.COMPRIMENTOS_INTERNACIONAL : Avioes.COMPRIMENTOS_REGIONAL, uComprimento);
		int grau = switch (q.tipo()) {
			case BARRIGA -> 2;
			default -> 3;
		};
		CenasDosAvioes.Ficha fi = CenasDosAvioes.ficha(m, f, n, ponta, sementeDoAviao, grau, q.raioDoFogo() > 0, Cena.ACIDENTE, -1);
		m.sorteado("queda_" + q.tipo().name().toLowerCase(java.util.Locale.ROOT));
		double[] s = q.toque();
		double[] d = q.direcao();
		double[] p = q.principal();
		boolean posto = false;
		if (desde == PELA_CENA) {
			switch (q.tipo()) {
				case QUEDA -> {
					for (int v = 0; v < VEZES && !posto; v++) {
						posto = CenasDosAvioes.destrocado(m, fi, s[0], s[1], d[0], d[1], q.comprimento(), p, Contexto.FORA, "queda", ordem);
					}
				}
				case BARRIGA -> {
					float rumo = Trens.rumo(d[0], d[1]);
					for (double a : AO_LONGO) {
						if (CenasDosAvioes.partido(m, fi, p[0] + d[0] * a, p[1] + d[1] * a, rumo, d, Contexto.FORA)) {
							posto = true;
							break;
						}
					}
				}
				case NARIZ -> posto = CenasDasQuedas.cravado(m, fi, q);
				default -> posto = CenasDasQuedas.caiuDoCeu(m, fi, q);
			}
			if (!posto) {
				m.recusa("queda_" + q.tipo().name().toLowerCase(java.util.Locale.ROOT));
			}
		}
		if (!posto) {
			// a SAÍDA (⛑ 09/10/2026, a revisão do M4A2f: no QuedasTest, 1 barriga de 105 quedas não cabia, e o chão ficava com o sulco e o
			// fogo sem avião nenhum): a ficha D3 (a mesma pintura; a da barriga era D2), o destroçado ao longo do mesmo caminho (a queda
			// inteira já o tentou), e senão só as peças e os miúdos
			CenasDosAvioes.Ficha d3 = grau == 3 ? fi
					: CenasDosAvioes.ficha(m, f, n, ponta, sementeDoAviao, 3, q.raioDoFogo() > 0, Cena.ACIDENTE, -1);
			boolean tentou = q.tipo() == Tipo.QUEDA && desde == PELA_CENA;
			for (int v = 0; v < VEZES && !posto && !tentou && desde <= PELO_DESTROCADO; v++) {
				posto = CenasDosAvioes.destrocado(m, d3, s[0], s[1], d[0], d[1], q.comprimento(), p, Contexto.FORA, DESTROCADO_DE_SAIDA, ordem);
			}
			if (!posto) {
				posto = CenasDasQuedas.soAsPecas(m, d3, q);
			}
			if (!posto) {
				m.recusa("queda_sem_saida");
			}
		}
		Map<String, Double> tempos = new TreeMap<>();
		Avioes.Plano pl = Avioes.plano(m, (System.nanoTime() - t0) / 1e6, tempos);
		return new Plano(q, pl, montes(q, chao, pl));
	}

	/**
	 * Os MONTES: em volta de MEIO_COBERTA das seções soltas (as que são o grupo delas sozinhas) e das peças, sorteadas pelo sal dos montes;
	 * nas colunas vizinhas da pegada delas (as 8 em volta de cada coluna dela, fora dela), a célula de cima do chão da conta em
	 * MONTE_NA_CELULA, se ela é livre (de nenhum objeto, de nenhum miúdo), no núcleo, e não encosta em nenhum OUTRO objeto (a caixa com a
	 * altura a 0,05). Queimado no chão queimado da queda.
	 */
	static List<Monte> montes(Queda q, ChaoDasQuedas chao, Avioes.Plano pl) {
		List<Monte> saida = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(Povoados.mistura(q.semente() ^ SAL_MONTES));
		// os objetos: as seções soltas (o centro do grupo é só delas) e as peças
		Map<double[], Integer> porGrupo = new java.util.IdentityHashMap<>();
		for (Avioes.Secao s : pl.secoes()) {
			porGrupo.merge(s.centro(), 1, Integer::sum);
		}
		List<Set<Long>> celulas = new ArrayList<>();
		List<CaixaAlta> caixas = new ArrayList<>();
		for (Avioes.Secao s : pl.secoes()) {
			celulas.add(s.celulas());
			caixas.add(CaixaAlta.de(s.carro()));
		}
		for (Avioes.PecaSolta s : pl.pecas()) {
			celulas.add(s.celulas());
			caixas.add(CaixaAlta.de(s.carro()));
		}
		Set<Long> miudos = new HashSet<>();
		for (Avioes.Miudo mi : pl.miudos()) {
			miudos.add(Montagem.chave(mi.x(), mi.y(), mi.z()));
		}
		Set<Long> postos = new HashSet<>();
		int nSecoes = pl.secoes().size();
		for (int i = 0; i < celulas.size(); i++) {
			boolean solta = i >= nSecoes || porGrupo.get(pl.secoes().get(i).centro()) == 1;
			double u = r.nextDouble();
			long sm = r.nextLong();
			if (!solta || u >= MEIO_COBERTA) {
				continue;
			}
			SplittableRandom rc = new SplittableRandom(sm);
			Set<Long> minhas = new HashSet<>();
			for (long k : celulas.get(i)) {
				minhas.add(Avioes.coluna(BlockPos.getX(k), BlockPos.getZ(k)));
			}
			List<long[]> vizinhas = new ArrayList<>();
			for (long c : new java.util.TreeSet<>(minhas)) {
				int x = (int) (c >> 32);
				int z = (int) c;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						long v = Avioes.coluna(x + dx, z + dz);
						if (!minhas.contains(v)) {
							vizinhas.add(new long[] {x + dx, z + dz});
						}
					}
				}
			}
			for (long[] v : vizinhas) {
				int x = (int) v[0];
				int z = (int) v[1];
				boolean sorteio = rc.nextDouble() < MONTE_NA_CELULA;
				int[] col = chao.coluna(x, z);
				if (!sorteio || col == null) {
					continue;
				}
				int y = col[1] + 1;
				long cel = Montagem.chave(x, y, z);
				if (pl.celulas().contains(cel) || miudos.contains(cel) || !postos.add(cel)) {
					continue;
				}
				CaixaAlta bloco = new CaixaAlta(new Trens.Caixa(x + 0.5, z + 0.5, 0, 1, 0.5, 0.5), y, y + 1);
				boolean encosta = false;
				for (int j = 0; j < caixas.size() && !encosta; j++) {
					encosta = j != i && bloco.cruza(caixas.get(j), 0.05);
				}
				if (encosta) {
					postos.remove(cel);
					continue;
				}
				Marca mk = q.marca(x, z);
				saida.add(new Monte(x, y, z, mk != null && mk.fuligem()));
			}
		}
		return Collections.unmodifiableList(saida);
	}
}
