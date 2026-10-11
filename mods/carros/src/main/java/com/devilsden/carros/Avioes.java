package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;

/**
 * OS AVIÕES NOS AEROPORTOS (M4A2e2, 08/10/2026; o plano do M4A2, 5 e 6, com a crítica; o pedido do dono: os aviões comerciais por tipo
 * de voo, a ferrugem, os amassados e a "literal destruição deles, onde as partes ficarão espalhadas pelo ambiente"). Conta pura, no
 * nível 3 (o mod Carros lê a planta do aeroporto das Ruínas; ela nunca lê o mod Carros): os lugares de avião da planta (as posições do
 * pátio, os hangares grandes, a aviação geral na frente dos hangarzinhos, a taxiway, a pista, fora da pista), os acidentes dela, o
 * ponto de parada do nariz (paradaDoNariz: a crítica, 21), o chão dos destroços (chaoDoDestroco, firmeParaDestroco: a crítica, 2 e 6),
 * a mobília com a altura (objetosEm) e o desenho dos hangares (o Volume do prédio, como as paleteiras). O NoAeroporto lê os aviões
 * daqui (a escada na porta de verdade); daqui nunca se leem os veículos do NoAeroporto (só a ficha do caminhão de serviço,
 * NoAeroporto.veiculo, para o caminhão-tanque debaixo da asa, e os deslizes de meio bloco).
 * <p>
 * CADA AVIÃO é uma família registrada (FamiliasDeAviao; a planta e as cenas pedem pelo id, e a família que ainda não existe cai no
 * jato_medio: as partes b, c e d registram as outras), num comprimento, com a ponta curva ou sem, o esquema de pintura
 * (PinturasDeAviao), o GRAU de destruição (D0 parado, D1 avariado, D2 partido, D3 destroçado) e o FOGO, montado pelas seções (Montagem)
 * e posto pela pose dos 3 apoios (PoseNosApoios) no chão da planta (ChaoDosAvioes). O que cada grau faz está no CenasDosAvioes. Em
 * volta, as PEÇAS SOLTAS (os 8 tipos PECA: a roda, as pernas do trem, as poltronas, o contêiner, o painel, a porta, o escombro), os
 * BLOCOS MIÚDOS (a mala e a chapa retorcida) e o CHÃO QUEIMADO das cenas com fogo (o do acidente é da planta: a crítica, 8).
 * <p>
 * NADA SE ENCOSTA E CADA CÉLULA TEM UM DONO SÓ (a crítica, 4 e 5): cada objeto entra só se as células dele (as do avião pelo
 * Montagem.donos, as da peça pela Pegada) não são de ninguém, a caixa com a altura (CaixaAlta) fica a FOLGA das outras e da mobília
 * alta (com a cerca), a coluna do meio de cada seção tem uma célula dela (o bloco que desenha), nenhuma coluna que a colisão corta fica
 * sem célula do grupo (a LISTRA: desde a revisão de 08/10/2026, em toda pose), e todo apoio fica no chão firme (as duas hipóteses de
 * bioma iguais) fora da mobília; nada em lote (menos o hangar do avião, pelo desenho dele, no piso dele), na rua, e, fora das posições,
 * no pátio (o dos veículos do pátio). O que não cabe tenta outra vez (um quarto de bloco ao lado, outro lugar perto, a ponta sem a
 * curva, a família menor) ou fica de fora.
 * <p>
 * OS SORTEIOS: os sais 0xCA77_0013 (as cenas: cada lugar o dele, pela semente do aeroporto, misturada), 0xCA77_0014 (a ficha e a
 * pintura de cada seção: Montagem.SAL_FICHA), 0xCA77_0015 (os destroços: as peças e os miúdos) e 0xCA77_0016 (a aviação geral).
 * Cada lugar sorteia tudo antes de conferir: a sequência não muda se algo não couber. Tudo é calculado uma vez por aeroporto e
 * guardado ("get, calcular fora, putIfAbsent"); cada chunk põe só as células dele (Estacionar): a ordem dos chunks não muda nada.
 * Os números são proposta do agente (o plano, 5; a crítica, 14 e 16): a palavra final é a foto no jogo e o dono.
 */
public final class Avioes {
	public static final long SAL_CENAS = 0xCA77_0013L;
	public static final long SAL_DESTROCOS = 0xCA77_0015L;
	public static final long SAL_AVIACAO_GERAL = 0xCA77_0016L;
	/** O sal da escada embutida do jato regional na porta 1E aberta (CenasDosAvioes.escadaEmbutida; a integração do M4A2, 08/10/2026). */
	public static final long SAL_ESCADA = 0xCA77_0017L;
	/** A distância mínima entre as caixas de dois objetos (blocos): a do pátio (NoAeroporto.FOLGA). */
	public static final double FOLGA = 0.3;
	/**
	 * O maior vão debaixo da face de baixo de uma peça (blocos: o contrato das cenas, CenasDosAvioes.VAO_DA_PECA), para quem confere o mundo
	 * pelo desenho (o no_mundo do /dd metropole queda contar, 11/10/2026).
	 */
	public static final double VAO_DA_PECA = CenasDosAvioes.VAO_DA_PECA;

	// ---------------------------------------------------------------------------- as chances (proposta do agente; o plano, 5)
	/** A lotação das posições (sorteada uma vez por aeroporto): de 20 a 85% no regional, de 30 a 95% no internacional. */
	static final double[] LOTACAO_REGIONAL = {0.20, 0.85};
	static final double[] LOTACAO_INTERNACIONAL = {0.30, 0.95};
	/** As famílias da posição: {id, peso} (o internacional também o jato_largo). */
	static final Object[][] POSICAO_REGIONAL = {{"turboelice_regional", 0.40}, {"jato_regional", 0.30}, {"jato_medio", 0.30}};
	static final Object[][] POSICAO_INTERNACIONAL = {{"jato_medio", 0.40}, {"jato_regional", 0.12}, {"turboelice_regional", 0.03},
		{"jato_largo", 0.45}};
	/** Os comprimentos (curto, médio, longo) do jato_medio no regional e no internacional; das outras famílias, iguais. */
	static final double[] COMPRIMENTOS_REGIONAL = {0.30, 0.55, 0.15};
	static final double[] COMPRIMENTOS_INTERNACIONAL = {0.25, 0.50, 0.25};
	/** A ponta curva da asa (o jato_largo: a ponta longa, 45%). */
	static final double PONTA_CURVA = 0.60;
	static final double PONTA_LONGA = 0.45;
	/** Os graus (D0, D1, D2, D3) de cada lugar; o D2 e o D3 vezes (1,5 - o estado do aeroporto). */
	static final double[] GRAUS_POSICAO = {0.70, 0.25, 0.05, 0};
	static final double[] GRAUS_HANGAR = {0.60, 0.30, 0.10, 0};
	static final double[] GRAUS_AVIACAO_GERAL = {0.60, 0.30, 0.10, 0};
	static final double[] GRAUS_TAXIWAY = {0.40, 0.40, 0.20, 0};
	static final double[] GRAUS_PISTA = {0, 0.30, 0.40, 0.30};
	static final double[] GRAUS_FORA = {0, 0, 0.50, 0.50};
	/** O fogo: no avião da posição (e perto de uma explosão do terminal), no partido da taxiway, na pista, fora dela, no esmagado. */
	static final double FOGO_POSICAO = 0.05;
	static final double FOGO_PERTO_DA_EXPLOSAO = 0.50;
	static final double EXPLOSAO_PERTO = 15;
	static final double FOGO_TAXIWAY = 0.15;
	static final double FOGO_PISTA = 0.25;
	static final double FOGO_FORA = 0.40;
	static final double FOGO_ESMAGADO = 0.30;
	static final double FOGO_AVIACAO_GERAL = 0.10;
	/** Os lugares que têm avião: a taxiway (e um segundo na fila), a pista, fora da pista, o hangar grande, a aviação geral. */
	static final double TAXIWAY = 0.40;
	static final double SEGUNDO_NA_FILA = 0.25;
	static final double PISTA = 0.30;
	static final double FORA_DA_PISTA = 0.20;
	static final double HANGAR = 0.50;
	static final double AVIACAO_GERAL = 0.55;
	/** As famílias do hangar e da aviação geral ({id, peso}; o teco-teco do hangar regional vem em grupo de 2 a 4). */
	static final Object[][] HANGAR_REGIONAL = {{"teco_teco", 0.30}, {"bimotor", 0.20}, {"turboelice_regional", 0.30}, {"jato_regional", 0.20}};
	static final Object[][] HANGAR_INTERNACIONAL = {{"jato_medio", 0.35}, {"jato_regional", 0.25}, {"turboelice_regional", 0.20}, {"bimotor", 0.10},
		{"teco_teco", 0.10}};
	static final Object[][] DA_AVIACAO_GERAL = {{"teco_teco", 0.65}, {"bimotor", 0.35}};
	/** As famílias pequenas (a aviação geral e o hangar: sem elas registradas, o lugar fica vazio, não cai no jato_medio). */
	static final Set<String> PEQUENAS = Set.of("teco_teco", "bimotor");
	/**
	 * A família que substitui a que ainda não foi registrada (as partes b, c e d do plano) e a última tentativa da posição e da taxiway
	 * (tentativas: o avião sorteado que não coube).
	 */
	static final String RESERVA = "jato_medio";

	private static final Map<Long, Plano> GUARDADOS = new ConcurrentHashMap<>();

	private Avioes() {
	}

	// ============================================================================================== o que o mundo lê

	/** Onde fica a cena do avião (o lugar da planta, ou o acidente dela). */
	public enum Cena {
		POSICAO, HANGAR, AVIACAO_GERAL, TAXIWAY, PISTA, FORA_DA_PISTA, ACIDENTE
	}

	/**
	 * Uma SEÇÃO de avião posta: o Carro, a ordem dela no avião (o desempate do dono da célula), o meio do grupo rígido dela (o avião, a
	 * metade do partido, a própria seção solta: a distância do desenho conta dele), as células que são dela e o avião (o índice).
	 */
	public record Secao(Carro carro, int ordem, double[] centro, Set<Long> celulas, Set<Long> chunks, int aviao) {
		public Estacionar.Grupo grupo() {
			return new Estacionar.Grupo(this.centro, this.ordem, this.celulas);
		}
	}

	/** Uma PEÇA solta (os tipos PECA, e o caminhão-tanque debaixo da asa), as células dela e o avião de onde ela veio. */
	public record PecaSolta(Carro carro, Set<Long> celulas, Set<Long> chunks, int aviao) {
	}

	/** Um BLOCO MIÚDO (a mala ou a chapa retorcida: BlocoMiudo) na célula de cima do chão: a forma, a cor e o rumo (0 norte a 3 oeste). */
	public record Miudo(int x, int y, int z, boolean chapa, int forma, int cor, int rumo, int aviao) {
	}

	/** O FOGO de uma cena (o chão queimado em volta: Estacionar): o centro, o raio, o hangar do esmagado (o piso dele) ou null. */
	public record Fogo(double x, double z, double raio, long semente, Predio hangar, int aviao) {
	}

	/**
	 * Um AVIÃO (o resumo da cena: a contagem, os testes, a câmera e o NoAeroporto): a cena, o lugar (o índice nos lugaresDeAviao; -1 no
	 * acidente), a família e o comprimento, o grau (0 a 3), o fogo, o jeito (o que aconteceu: "inteiro", "nariz_no_chao", "partido"...), o
	 * esquema da pintura, a ferrugem, o meio, a soleira da porta 1E no mundo ({x, y, z}: o NoAeroporto põe a escada nela; null se a porta
	 * não ficou onde a família diz), se a porta 1E está ABERTA (a folha girada para fora, ~0,8 m do casco, às vezes com o escorregador
	 * até o chão: nenhum dos dois tem caixa da colisão, e a escada não vai nela; ⛑ 08/10/2026, a revisão da e2: 3 das 8 escadas na porta
	 * de 60 aeroportos ficavam numa porta aberta), o vetor para fora da porta ({x, z}), o chão debaixo dela, os apoios no mundo ({x, y, z}
	 * de cada um, o vão ao chão no 4º: negativo quando o avião desceu até o desenho encostar e o apoio ficou dentro do chão) e quantas
	 * seções e peças.
	 */
	public record Aviao(int indice, Cena cena, int lugar, String familia, int toneis, int grau, boolean fogo, String jeito, String esquema,
			int ferrugem, double[] centro, float rumo, double[] soleira, boolean portaAberta, double[] fora, double chaoDaPorta, List<double[]> apoios,
			int secoes, int pecas) {
	}

	/**
	 * O plano de um aeroporto: os aviões, as seções, as peças, os miúdos, os fogos, as células e as caixas de tudo, os motivos do que não
	 * coube, os lugares que sortearam um avião (por tipo de lugar: o teste das chances e a contagem), o custo da conta (ms) e o de cada
	 * fase.
	 */
	public record Plano(PlantaDoAeroporto planta, List<Aviao> avioes, List<Secao> secoes, List<PecaSolta> pecas, List<Miudo> miudos, List<Fogo> fogos,
			Set<Long> celulas, List<CaixaAlta> caixas, Map<String, Integer> recusas, Map<String, Integer> sorteados, double ms,
			Map<String, Double> tempos) {
		/**
		 * As caixas e as células das cenas das posições (o NoAeroporto confere os veículos do pátio contra elas), com a caixa livre do que
		 * desce ao chão sem a caixa da colisão (o escorregador e a escada embutida: CenasDosAvioes.semCaixa; ⛑ 08/10/2026, a integração do
		 * M4A2: a fila de bagagem podia parar dentro da lona do escorregador ou da escada do jato regional).
		 */
		public List<CaixaAlta> caixasDasPosicoes() {
			List<CaixaAlta> c = new ArrayList<>();
			for (Secao s : this.secoes) {
				if (this.avioes.get(s.aviao()).cena() == Cena.POSICAO) {
					c.add(CaixaAlta.de(s.carro()));
					CaixaAlta livre = CenasDosAvioes.semCaixa(s.carro());
					if (livre != null) {
						c.add(livre);
					}
				}
			}
			for (PecaSolta s : this.pecas) {
				if (this.avioes.get(s.aviao()).cena() == Cena.POSICAO) {
					c.add(CaixaAlta.de(s.carro()));
				}
			}
			return c;
		}
	}

	/** O que o chunk põe: as seções e as peças que têm células nele, os miúdos dele e as colunas a queimar ({x, y, z, pavimento}). */
	public record NoChunk(List<Secao> secoes, List<PecaSolta> pecas, List<Miudo> miudos, List<int[]> queimar) {
		public boolean vazio() {
			return this.secoes.isEmpty() && this.pecas.isEmpty() && this.miudos.isEmpty() && this.queimar.isEmpty();
		}
	}

	/** A chave do chunk de uma célula. */
	static long chunk(int x, int z) {
		return (((long) (x >> 4)) << 32) ^ ((z >> 4) & 0xFFFFFFFFL);
	}

	/** O que os aviões dos aeroportos perto põem no chunk de (x0, z0) a (x1, z1). */
	public static NoChunk perto(Rodovias r, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE + 64;
		List<Secao> secoes = new ArrayList<>();
		List<PecaSolta> pecas = new ArrayList<>();
		List<Miudo> miudos = new ArrayList<>();
		List<int[]> queimar = new ArrayList<>();
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			NoChunk n = noChunk(doAeroporto(p, r), x0, z0, x1, z1);
			secoes.addAll(n.secoes());
			pecas.addAll(n.pecas());
			miudos.addAll(n.miudos());
			queimar.addAll(n.queimar());
		}
		return new NoChunk(secoes, pecas, miudos, queimar);
	}

	/** O que o plano de um aeroporto põe no chunk de (x0, z0) a (x1, z1) (o AvioesTest confere a ordem dos chunks por aqui). */
	static NoChunk noChunk(Plano pl, int x0, int z0, int x1, int z1) {
		List<Secao> secoes = new ArrayList<>();
		List<PecaSolta> pecas = new ArrayList<>();
		List<Miudo> miudos = new ArrayList<>();
		List<int[]> queimar = new ArrayList<>();
		long k = chunk(x0, z0);
		for (Secao s : pl.secoes()) {
			if (s.chunks().contains(k)) {
				secoes.add(s);
			}
		}
		for (PecaSolta s : pl.pecas()) {
			if (s.chunks().contains(k)) {
				pecas.add(s);
			}
		}
		for (Miudo m : pl.miudos()) {
			if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
				miudos.add(m);
			}
		}
		ChaoDosAvioes chao = null;
		for (Fogo f : pl.fogos()) {
			if (f.x() + f.raio() * 1.3 < x0 || f.x() - f.raio() * 1.3 > x1 + 1 || f.z() + f.raio() * 1.3 < z0 || f.z() - f.raio() * 1.3 > z1 + 1) {
				continue;
			}
			chao = chao == null ? new ChaoDosAvioes(pl.planta()) : chao;
			queimar.addAll(queimadas(pl.planta(), chao, f, x0, z0, x1, z1));
		}
		return new NoChunk(secoes, pecas, miudos, queimar);
	}

	/**
	 * As colunas do chunk que o fogo queima: no círculo dele (a beira irregular: de 0,7 a 1,25 do raio, pelo ruído de cada coluna), só no
	 * chão que a conta conhece e firme (as duas hipóteses de bioma iguais), fora dos lotes e das ruas (no esmagado, o piso do hangar dele),
	 * fora do chão que a planta já queimou e fora da DUNA (a coluna que a areia ou a cobertura cobre em qualquer das duas hipóteses:
	 * PlantaDoAeroporto.cobertaPelaDuna, a regra da e1, a duna por cima do queimado; ⛑ 08/10/2026, a revisão da e2: 909 das 12.925
	 * colunas queimadas de 60 aeroportos eram de duna, e o concreto queimado saía no meio da areia): {x, y do bloco de cima, z, 1 no
	 * pavimento (o concreto queimado) ou 0 na terra (o chão queimado)}.
	 */
	static List<int[]> queimadas(PlantaDoAeroporto p, ChaoDosAvioes chao, Fogo f, int x0, int z0, int x1, int z1) {
		List<int[]> saida = new ArrayList<>();
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				double d = Math.hypot(x + 0.5 - f.x(), z + 0.5 - f.z());
				if (d > f.raio() * 1.25 || d > f.raio() * (0.7 + 0.55 * ruido(x, z, f.semente()))) {
					continue;
				}
				if (f.hangar() != null) {
					if (f.hangar().contem(x, z) && x > f.hangar().x0() && x < f.hangar().x1() && z > f.hangar().z0() && z < f.hangar().z1()) {
						saida.add(new int[] {x, f.hangar().piso(), z, 1});
					}
					continue;
				}
				int[] c = chao.coluna(x, z);
				if (c == null || c[0] != c[1] || chao.proibida(x, z, null, true) || chao.naDuna(x, z)) {
					continue;
				}
				PlantaDoAeroporto.Superficie s = p.dentro(x, z) ? p.superficie(x, z) : null;
				if (s != null && s.fuligem()) {
					continue;
				}
				PlantaDoAeroporto.Marca mk = p.marca(x, z);
				if (mk != null && mk.fuligem()) {
					continue;
				}
				saida.add(new int[] {x, c[1], z, s != null && s.pavimento() ? 1 : 0});
			}
		}
		return saida;
	}

	/** Um ruído de 0 a 1 por coluna, suave (a grade de 3, interpolada), pela semente: a beira do chão queimado. */
	static double ruido(int x, int z, long semente) {
		double gx = x / 3.0;
		double gz = z / 3.0;
		int ix = (int) Math.floor(gx);
		int iz = (int) Math.floor(gz);
		double fx = gx - ix;
		double fz = gz - iz;
		double a = dado(ix, iz, semente);
		double b = dado(ix + 1, iz, semente);
		double c = dado(ix, iz + 1, semente);
		double d = dado(ix + 1, iz + 1, semente);
		double fxs = fx * fx * (3 - 2 * fx);
		double fzs = fz * fz * (3 - 2 * fz);
		return (a * (1 - fxs) + b * fxs) * (1 - fzs) + (c * (1 - fxs) + d * fxs) * fzs;
	}

	private static double dado(int x, int z, long semente) {
		return (Povoados.mistura(semente ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL) >>> 11) * 0x1.0p-53;
	}

	/** O plano do aeroporto, calculado uma vez e guardado (os hangares pelo desenho de verdade: o Volume do Rodovias). */
	public static Plano doAeroporto(PlantaDoAeroporto p, Rodovias r) {
		long mundo = mundo(r);
		long chave = p.sitio().semente() ^ mundo * 0x9E3779B97F4A7C15L;
		Plano guardado = GUARDADOS.get(chave);
		if (guardado != null) {
			return guardado;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		Plano feito = calcular(p, mundo, q -> r.volume(q, p.explosoes()), false);
		Plano antes = GUARDADOS.putIfAbsent(chave, feito);
		return antes != null ? antes : feito;
	}

	/**
	 * Os aviões das POSIÇÕES do pátio (só a fase das posições: a mesma conta e os mesmos sorteios do plano inteiro, que começa por ela;
	 * as cores com o mundo 0). É o que o NoAeroporto lê: a porta de verdade de cada avião, as caixas e as células deles. Sem guardar: quem
	 * lê guarda o resultado dele (o NoAeroporto guarda o pátio inteiro; ⛑ 08/10/2026, guardado aqui também, segurava a planta de cada
	 * aeroporto: os testes do mod passaram da memória).
	 */
	public static Plano dasPosicoes(PlantaDoAeroporto p) {
		return calcular(p, 0, null, true);
	}

	/**
	 * Os pontos do DESENHO dos carros no mundo ({x, y, z} seguidos num vetor só; CenasDosAvioes.desenho): o que o jogador vê, pelo qual as
	 * cenas apoiam cada objeto no chão (o assento pelo desenho). O no_mundo do /dd metropole queda contar confere os apoios por aqui
	 * (11/10/2026: pelas células, a peça encostada na laje de meio bloco ficava com a célula de baixo vazia, e o vão de 1 bloco era só a
	 * célula).
	 */
	public static double[] desenhoNoMundo(List<Carro> carros) {
		return CenasDosAvioes.desenho(carros, true);
	}

	/** Esquece o que foi guardado (os testes da ordem dos chunks e o fim de cada classe de teste). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/**
	 * A semente do mundo para as companhias (PinturasDeAviao.escolher: as nacionais e as internacionais que o mundo escolhe são as
	 * mesmas em todos os aeroportos dele): o dado dos povoados do mundo, num canal próprio.
	 */
	static long mundo(Rodovias r) {
		return (long) (r.povoados().dado(0, 0, SAL_CENAS) * (1L << 53));
	}

	// ============================================================================================== a conta

	/** O que se põe num aeroporto (a mesa): o chão, o que já foi posto e as contas. */
	static final class Mesa {
		final PlantaDoAeroporto p;
		final ChaoDosAvioes chao;
		final long semente;
		final long mundo;
		final boolean internacional;
		final double fatorDoEstado;
		final int corDaCidade;
		final Function<Predio, Volume> volumes;
		final Set<Long> ocupadas = new HashSet<>();
		final List<CaixaAlta> caixas = new ArrayList<>();
		final List<Aviao> avioes = new ArrayList<>();
		final List<Secao> secoes = new ArrayList<>();
		final List<PecaSolta> pecas = new ArrayList<>();
		final List<Miudo> miudos = new ArrayList<>();
		final List<Fogo> fogos = new ArrayList<>();
		final Map<String, Integer> recusas = new TreeMap<>();
		final Map<String, Integer> sorteados = new TreeMap<>();
		/**
		 * Os TOMBOS NO CHÃO DO LUGAR (CenasDosAvioes.noChaoDoLugar: a seção solta tombada sobre o degrau) que a mesa ainda paga: sem limite
		 * no aeroporto, no ermo e na pista de terra; a queda na metrópole põe o teto dela (QuedasNaMetropole.TOMBOS_NO_LUGAR: o custo).
		 */
		int tombosDoLugar = Integer.MAX_VALUE;
		/**
		 * A PEÇA APOIADA (11/10/2026, a primeira rodada no jogo da queda na metrópole): a peça solta só fica com o centro de massa em cima do
		 * que encosta no chão (CenasDosAvioes.apoiadaNoChao, a regra da seção solta). Só a queda na metrópole a liga
		 * (QuedasNaMetropole.Regra.PECA_APOIADA): o aeroporto, o ermo e a pista de terra ficam como estão.
		 */
		boolean pecaApoiada;

		Mesa(PlantaDoAeroporto p, long mundo, Function<Predio, Volume> volumes) {
			this.p = p;
			this.chao = new ChaoDosAvioes(p);
			this.semente = Povoados.mistura(p.sitio().semente() ^ SAL_CENAS);
			this.mundo = mundo;
			this.internacional = p.sitio().classe() == Aeroportos.Classe.INTERNACIONAL;
			this.fatorDoEstado = 1.5 - p.estado();
			this.corDaCidade = corDaCidade(p.sitio().metropole().semente());
			this.volumes = volumes;
		}

		/**
		 * A mesa de uma queda fora do aeroporto (M4A2f, 09/10/2026; Quedas): o chão dela, a semente das cenas, a classe da pintura e a cor
		 * da cidade; sem planta e sem hangar (as cenas da queda pedem o grau direto).
		 */
		Mesa(ChaoDosAvioes chao, long semente, long mundo, boolean internacional, int corDaCidade) {
			this.p = null;
			this.chao = chao;
			this.semente = semente;
			this.mundo = mundo;
			this.internacional = internacional;
			this.fatorDoEstado = 1;
			this.corDaCidade = corDaCidade;
			this.volumes = null;
		}

		/**
		 * A mesa de FORA do aeroporto (M4A2g, 09/10/2026: a pista de terra, NasPistasDeTerra), sem a planta dele: o chão dado, a semente (já
		 * com o sal de quem pede), o estado (o fator do D2 e do D3), a cidade (a cor da companhia local) e os desenhos dos prédios.
		 */
		Mesa(ChaoDosAvioes chao, long semente, long mundo, double estado, long cidade, Function<Predio, Volume> volumes) {
			this.p = null;
			this.chao = chao;
			this.semente = semente;
			this.mundo = mundo;
			this.internacional = false;
			this.fatorDoEstado = 1.5 - estado;
			this.corDaCidade = corDaCidade(cidade);
			this.volumes = volumes;
		}

		void recusa(String motivo) {
			this.recusas.merge(motivo, 1, Integer::sum);
		}

		/** O lugar sorteou um avião (o tipo de lugar): antes de conferir se ele cabe. */
		void sorteado(String onde) {
			this.sorteados.merge(onde, 1, Integer::sum);
		}

		/** O sorteio de um lugar (a semente do aeroporto com o sal e o índice, misturada). */
		SplittableRandom sorteio(long sal, int i) {
			return new SplittableRandom(Povoados.mistura(this.semente ^ sal ^ (i + 1L) * 0x9E37_79B9_7F4A_7C15L));
		}
	}

	/** A cor do ônibus da cidade (a mesma conta do Pinturas.daCidade com o sal 0x0B05): a cor 2 da companhia local. */
	static int corDaCidade(long cidade) {
		double u = (Povoados.mistura(cidade ^ 0x0B05) >>> 11) * 0x1.0p-53;
		return Pinturas.CIDADE[(int) (u * Pinturas.CIDADE.length)];
	}

	/**
	 * O plano inteiro de um aeroporto (sem guardar: os testes comparam duas contas). As fases, nesta ordem (cada uma vê o que as de antes
	 * puseram): as POSIÇÕES do pátio, o ACIDENTE da planta, a PISTA, a TAXIWAY, FORA DA PISTA, os HANGARES (só com o desenho deles:
	 * 'volumes' null, sem hangar) e a AVIAÇÃO GERAL. 'soPosicoes': só a primeira (o NoAeroporto).
	 */
	static Plano calcular(PlantaDoAeroporto p, long mundo, Function<Predio, Volume> volumes, boolean soPosicoes) {
		long t0 = System.nanoTime();
		Mesa m = new Mesa(p, mundo, volumes);
		List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
		Map<String, Double> tempos = new TreeMap<>();
		long t = System.nanoTime();
		posicoes(m, lugares);
		t = marcar(tempos, "posicoes", t);
		if (!soPosicoes) {
			acidentes(m);
			t = marcar(tempos, "acidente", t);
			for (int i = 0; i < lugares.size(); i++) {
				PlantaDoAeroporto.Lugar l = lugares.get(i);
				switch (l.onde()) {
					case PISTA -> pista(m, l, i);
					case TAXIWAY -> taxiway(m, l, i);
					case FORA_DA_PISTA -> fora(m, l, i);
					default -> {
					}
				}
			}
			t = marcar(tempos, "pista_taxiway_fora", t);
			if (volumes != null) {
				for (int i = 0; i < lugares.size(); i++) {
					if (lugares.get(i).onde() == Onde.HANGAR) {
						hangar(m, lugares.get(i), i);
					}
				}
			}
			t = marcar(tempos, "hangares", t);
			int k = 0;
			for (int i = 0; i < lugares.size(); i++) {
				if (lugares.get(i).onde() == Onde.AVIACAO_GERAL) {
					aviacaoGeral(m, lugares.get(i), i, k++);
				}
			}
			marcar(tempos, "aviacao_geral", t);
		}
		return plano(m, (System.nanoTime() - t0) / 1e6, tempos);
	}

	/** O plano do que está na mesa (o AvioesTest também põe uma cena sozinha numa mesa e confere o plano dela). */
	static Plano plano(Mesa m, double ms, Map<String, Double> tempos) {
		return new Plano(m.p, List.copyOf(m.avioes), List.copyOf(m.secoes), List.copyOf(m.pecas), List.copyOf(m.miudos), List.copyOf(m.fogos),
				Collections.unmodifiableSet(new HashSet<>(m.ocupadas)), List.copyOf(m.caixas), Collections.unmodifiableMap(new TreeMap<>(m.recusas)),
				Collections.unmodifiableMap(new TreeMap<>(m.sorteados)), ms, Collections.unmodifiableMap(new TreeMap<>(tempos)));
	}

	/** Soma o tempo desde 't' (ms) na fase e devolve o agora. */
	private static long marcar(Map<String, Double> tempos, String fase, long t) {
		long agora = System.nanoTime();
		tempos.merge(fase, (agora - t) / 1e6, Double::sum);
		return agora;
	}

	// ============================================================================================ as famílias e os graus

	/** A família pelo id; a que não está registrada cai na RESERVA (o jato_medio). */
	static FamiliaDeAviao familia(String id) {
		FamiliaDeAviao f = FamiliasDeAviao.porId(id);
		return f != null ? f : FamiliasDeAviao.porId(RESERVA);
	}

	/** O id sorteado da tabela {id, peso} (os pesos somam 1; 'u' de 0 a 1). */
	static String sortear(Object[][] tabela, double u) {
		double soma = 0;
		for (Object[] t : tabela) {
			soma += (Double) t[1];
			if (u < soma) {
				return (String) t[0];
			}
		}
		return (String) tabela[tabela.length - 1][0];
	}

	/** O comprimento (quantos tonéis) pelo peso do curto, do médio e do longo ('u' de 0 a 1). */
	static int comprimento(FamiliaDeAviao f, double[] pesos, double u) {
		List<Integer> c = f.comprimentos();
		int qual = u < pesos[0] ? 0 : u < pesos[0] + pesos[1] ? 1 : 2;
		return qual == 0 ? c.get(0) : qual == 1 ? c.get(c.size() / 2) : c.get(c.size() - 1);
	}

	/** O grau (0 a 3) pelos pesos do lugar, com o D2 e o D3 vezes o fator do estado do aeroporto (o resto, na mesma proporção). */
	static int grau(double[] pesos, double fator, double u) {
		double[] g = pesos.clone();
		double alto = (g[2] + g[3]) * fator;
		double baixo = g[0] + g[1];
		if (baixo > 0 && alto < 1) {
			double escala = (1 - alto) / baixo;
			g[0] *= escala;
			g[1] *= escala;
			g[2] *= fator;
			g[3] *= fator;
		}
		double soma = g[0] + g[1] + g[2] + g[3];
		double v = u * soma;
		for (int i = 0; i < 4; i++) {
			if (v < g[i]) {
				return i;
			}
			v -= g[i];
		}
		return 3;
	}

	// ================================================================================================ as posições

	/**
	 * As POSIÇÕES do pátio (o plano, 5): a lotação do aeroporto sorteada uma vez; em cada posição ocupada, a família pela classe, o
	 * comprimento, a ponta, o grau e o fogo, todos sorteados antes. O nariz para no ponto da planta (paradaDoNariz), o avião no eixo da
	 * posição (até 0,6 bloco para o lado, 2 graus torto). O que não cabe (o widebody de 60 m na posição de 48: o dono, "a vaga do lado
	 * fica vazia ou recebe um avião menor") tenta sem a ponta, depois o jato_medio, depois fica vazio.
	 */
	static void posicoes(Mesa m, List<PlantaDoAeroporto.Lugar> lugares) {
		SplittableRandom geral = m.sorteio(SAL_CENAS, -1);
		double[] faixa = m.internacional ? LOTACAO_INTERNACIONAL : LOTACAO_REGIONAL;
		double lotacao = faixa[0] + (faixa[1] - faixa[0]) * geral.nextDouble();
		int k = 0;
		for (int i = 0; i < lugares.size(); i++) {
			PlantaDoAeroporto.Lugar l = lugares.get(i);
			if (l.onde() != Onde.POSICAO) {
				continue;
			}
			SplittableRandom r = m.sorteio(SAL_CENAS, 1000 + k++);
			boolean tem = r.nextDouble() < lotacao;
			String id = sortear(m.internacional ? POSICAO_INTERNACIONAL : POSICAO_REGIONAL, r.nextDouble());
			double uComprimento = r.nextDouble();
			boolean ponta = r.nextDouble() < ("jato_largo".equals(id) ? PONTA_LONGA : PONTA_CURVA);
			int grau = grau(GRAUS_POSICAO, m.fatorDoEstado, r.nextDouble());
			double uFogo = r.nextDouble();
			double lateral = (r.nextDouble() - 0.5) * 1.2;
			double adiante = (r.nextDouble() - 0.5) * 1.5;
			float torto = (float) ((r.nextDouble() - 0.5) * 4);
			long semente = r.nextLong();
			if (!tem) {
				continue;
			}
			m.sorteado("posicao");
			double parada = m.p.paradaDoNariz(l);
			double[] f = Trens.frente(l.rumo());
			double[] d = Trens.direita(f);
			double[] nariz = {l.x() + f[0] * (parada + adiante) + d[0] * lateral, l.z() + f[1] * (parada + adiante) + d[1] * lateral};
			boolean perto = explosaoDoTerminalPerto(m.p, nariz[0], nariz[1]);
			boolean fogo = uFogo < (perto ? FOGO_PERTO_DA_EXPLOSAO : FOGO_POSICAO);
			float rumo = (float) ((l.rumo() + torto + 360) % 360);
			// as tentativas: a família sorteada com a ponta sorteada; sem a ponta; o jato_medio (a reserva); nada
			double[] pesos = m.internacional ? COMPRIMENTOS_INTERNACIONAL : COMPRIMENTOS_REGIONAL;
			boolean posto = false;
			for (Object[] t : tentativas(familia(id), pesos, uComprimento, ponta)) {
				FamiliaDeAviao ft = (FamiliaDeAviao) t[0];
				int n = (Integer) t[1];
				CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, ft, n, (Boolean) t[2], semente, grau, fogo, Cena.POSICAO, i);
				// o meio de referência (o chão debaixo do tonel da asa) atrás do nariz: o nariz na parada
				double zNariz = CenasDosAvioes.pontaDoNariz(ft, n);
				double[] ref = {nariz[0] + f[0] * zNariz / 16.0, nariz[1] + f[1] * zNariz / 16.0};
				if (CenasDosAvioes.porNoLugar(m, ficha, ref[0], ref[1], rumo, null, true)) {
					posto = true;
					break;
				}
			}
			if (!posto) {
				m.recusa("posicao");
			}
		}
	}

	/** Uma explosão do terminal fica a até EXPLOSAO_PERTO (na horizontal) do ponto? */
	static boolean explosaoDoTerminalPerto(PlantaDoAeroporto p, double x, double z) {
		for (Explosao e : p.explosoes()) {
			for (Predio q : p.predios()) {
				if (q.tipo() == Predio.Tipo.TERMINAL && q.contem((int) Math.floor(e.x()), (int) Math.floor(e.z()))
						&& Math.hypot(e.x() - x, e.z() - z) <= EXPLOSAO_PERTO) {
					return true;
				}
			}
		}
		return false;
	}

	// ================================================================================================ o acidente

	/**
	 * O ACIDENTE da planta (PlantaDoAeroporto.acidentes; o plano, 5): o porte é o id da família (a que não existe cai na reserva); a
	 * saída pelo fim da pista, D1 ou D2 (meio a meio); a queda antes da pista, D3; na pista, D2 ou D3. O fogo é o da planta (o raio dela; o
	 * chão queimado também é dela), e o tonel da asa vai no centro do fogo (o destroço principal: a crítica, 8).
	 */
	static void acidentes(Mesa m) {
		int i = 0;
		for (PlantaDoAeroporto.Acidente a : m.p.acidentes()) {
			SplittableRandom r = m.sorteio(SAL_CENAS, 5000 + i);
			double uGrau = r.nextDouble();
			double uComprimento = r.nextDouble();
			boolean ponta = r.nextDouble() < PONTA_CURVA;
			long semente = r.nextLong();
			int grau = switch (a.tipo()) {
				case SAIDA_DE_PISTA -> uGrau < 0.5 ? 1 : 2;
				case QUEDA_ANTES -> 3;
				case NA_PISTA -> uGrau < 0.5 ? 2 : 3;
			};
			boolean fogo = a.raioDoFogo() > 0;
			m.sorteado("acidente");
			FamiliaDeAviao f = familia(a.porte());
			int n = comprimento(f, m.internacional ? COMPRIMENTOS_INTERNACIONAL : COMPRIMENTOS_REGIONAL, uComprimento);
			CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, ponta, semente, grau, fogo, Cena.ACIDENTE, -1);
			if (!CenasDosAvioes.porNoAcidente(m, ficha, a)) {
				m.recusa("acidente");
			}
			i++;
		}
	}

	// ======================================================================================== a pista, a taxiway e fora

	/** A PISTA (30% dos aeroportos): D1, D2 ou D3; encostado numa cratera da fileira, o D3 "atingido", espalhado em volta dela. */
	static void pista(Mesa m, PlantaDoAeroporto.Lugar l, int i) {
		SplittableRandom r = m.sorteio(SAL_CENAS, i);
		boolean tem = r.nextDouble() < PISTA;
		String id = sortear(m.internacional ? POSICAO_INTERNACIONAL : POSICAO_REGIONAL, r.nextDouble());
		double uComprimento = r.nextDouble();
		boolean ponta = r.nextDouble() < PONTA_CURVA;
		int grau = grau(GRAUS_PISTA, m.fatorDoEstado, r.nextDouble());
		boolean fogo = r.nextDouble() < FOGO_PISTA;
		long semente = r.nextLong();
		if (!tem) {
			return;
		}
		m.sorteado("pista");
		FamiliaDeAviao f = familia(id);
		int n = comprimento(f, m.internacional ? COMPRIMENTOS_INTERNACIONAL : COMPRIMENTOS_REGIONAL, uComprimento);
		// a cratera da fileira que o avião encosta (o comprimento dele a partir do meio do lugar, mais o raio dela)
		PlantaDoAeroporto.Cratera atingido = null;
		double meio = CenasDosAvioes.meioComprimento(f, n);
		for (PlantaDoAeroporto.Cratera c : m.p.crateras()) {
			if (c.tipo() == 0 && Math.hypot(c.x() - l.x(), c.z() - l.z()) < meio + c.raio()) {
				atingido = c;
				break;
			}
		}
		CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, ponta, semente, atingido != null ? 3 : Math.max(1, grau), fogo, Cena.PISTA, i);
		boolean posto = atingido != null ? CenasDosAvioes.porAtingido(m, ficha, atingido, l)
				: CenasDosAvioes.porNoLugar(m, ficha, l.x(), l.z(), (float) l.rumo(), null, false);
		if (!posto) {
			m.recusa("pista");
		}
	}

	/** A TAXIWAY (40%): D0, D1 ou D2, no eixo dela; em 25%, um segundo na fila, atrás do primeiro. */
	static void taxiway(Mesa m, PlantaDoAeroporto.Lugar l, int i) {
		SplittableRandom r = m.sorteio(SAL_CENAS, i);
		boolean tem = r.nextDouble() < TAXIWAY;
		boolean segundo = r.nextDouble() < SEGUNDO_NA_FILA;
		String[] ids = {sortear(m.internacional ? POSICAO_INTERNACIONAL : POSICAO_REGIONAL, r.nextDouble()),
			sortear(m.internacional ? POSICAO_INTERNACIONAL : POSICAO_REGIONAL, r.nextDouble())};
		double[] uComprimento = {r.nextDouble(), r.nextDouble()};
		boolean[] ponta = {r.nextDouble() < PONTA_CURVA, r.nextDouble() < PONTA_CURVA};
		int[] graus = {grau(GRAUS_TAXIWAY, m.fatorDoEstado, r.nextDouble()), grau(GRAUS_TAXIWAY, m.fatorDoEstado, r.nextDouble())};
		double[] uFogo = {r.nextDouble(), r.nextDouble()};
		double vao = 12 + 18 * r.nextDouble();
		long[] sementes = {r.nextLong(), r.nextLong()};
		if (!tem) {
			return;
		}
		m.sorteado("taxiway");
		if (segundo) {
			m.sorteado("taxiway_segundo");
		}
		double[] f = Trens.frente(l.rumo());
		double atras = 0;
		double[] pesos = m.internacional ? COMPRIMENTOS_INTERNACIONAL : COMPRIMENTOS_REGIONAL;
		for (int k = 0; k < (segundo ? 2 : 1); k++) {
			boolean fogo = graus[k] >= 2 && uFogo[k] < FOGO_TAXIWAY;
			// as tentativas da posição: a família sorteada, sem a ponta, e a reserva (⛑ 08/10/2026, a integração do M4A2: o jato_largo de 60
			// m não cabe na maioria das taxiways, a asa no pátio ou no lote; com o jato_medio só, cabiam 13 de 21)
			double meio = 0;
			boolean posto = false;
			for (Object[] t : tentativas(familia(ids[k]), pesos, uComprimento[k], ponta[k])) {
				FamiliaDeAviao fam = (FamiliaDeAviao) t[0];
				int n = (Integer) t[1];
				CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, fam, n, (Boolean) t[2], sementes[k], graus[k], fogo, Cena.TAXIWAY, i);
				meio = CenasDosAvioes.meioComprimento(fam, n);
				double x = l.x() - f[0] * (atras + (k > 0 ? meio : 0));
				double z = l.z() - f[1] * (atras + (k > 0 ? meio : 0));
				if (CenasDosAvioes.porNoLugar(m, ficha, x, z, (float) l.rumo(), null, false)) {
					posto = true;
					break;
				}
			}
			if (!posto) {
				m.recusa("taxiway");
				break;
			}
			atras += (k > 0 ? 2 : 1) * meio + vao;
		}
	}

	/**
	 * As tentativas de um avião que não coube (a posição e a taxiway): {a família, o comprimento, a ponta}: a sorteada com a ponta sorteada,
	 * sem a ponta, e a RESERVA (o jato_medio) sem a ponta.
	 */
	static List<Object[]> tentativas(FamiliaDeAviao fam, double[] pesos, double uComprimento, boolean ponta) {
		List<Object[]> t = new ArrayList<>();
		t.add(new Object[] {fam, comprimento(fam, pesos, uComprimento), ponta});
		if (ponta) {
			t.add(new Object[] {fam, comprimento(fam, pesos, uComprimento), false});
		}
		FamiliaDeAviao reserva = familia(RESERVA);
		if (fam != reserva) {
			t.add(new Object[] {reserva, comprimento(reserva, pesos, uComprimento), false});
		}
		return t;
	}

	/**
	 * FORA DA PISTA (20%): D2 (o partido, cada metade de barriga pelos 3 pontos de baixo) ou D3 (o destroçado), fogo em 40%. O plano (5)
	 * pedia "o nariz enterrado na terra, de -4 a -6 graus": não foi feito (⛑ 08/10/2026, a revisão da e2; proposta do agente que mudou):
	 * o contrato da e2 é que nada entra no chão (o ponto mais baixo do desenho encosta nele, nas duas hipóteses de bioma), e o nariz
	 * enterrado pede uma exceção a ele (a ponta abaixo do chão, sem célula dentro dele); fica para a foto no jogo e o dono.
	 */
	static void fora(Mesa m, PlantaDoAeroporto.Lugar l, int i) {
		SplittableRandom r = m.sorteio(SAL_CENAS, i);
		boolean tem = r.nextDouble() < FORA_DA_PISTA;
		String id = sortear(m.internacional ? POSICAO_INTERNACIONAL : POSICAO_REGIONAL, r.nextDouble());
		double uComprimento = r.nextDouble();
		boolean ponta = r.nextDouble() < PONTA_CURVA;
		int grau = grau(GRAUS_FORA, m.fatorDoEstado, r.nextDouble());
		boolean fogo = r.nextDouble() < FOGO_FORA;
		long semente = r.nextLong();
		if (!tem) {
			return;
		}
		m.sorteado("fora_da_pista");
		FamiliaDeAviao f = familia(id);
		int n = comprimento(f, m.internacional ? COMPRIMENTOS_INTERNACIONAL : COMPRIMENTOS_REGIONAL, uComprimento);
		CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, ponta, semente, Math.max(2, grau), fogo, Cena.FORA_DA_PISTA, i);
		if (!CenasDosAvioes.porNoLugar(m, ficha, l.x(), l.z(), (float) l.rumo(), null, false)) {
			m.recusa("fora_da_pista");
		}
	}

	// ============================================================================================ o hangar e a aviação geral

	/**
	 * O HANGAR grande (50% deles): a família pela classe (os teco-tecos do regional em grupo de 2 a 4), dentro dele pelo desenho de
	 * verdade (o Volume: nada nas paredes, nas colunas, na oficina, nos tambores; o portão fechado segura o avião dentro); o nariz para o
	 * portão. No HANGAR DESABADO (a explosão no meio do teto: 30% dos grandes), o "esmagado": D1 ou D2, o teto da fuselagem afundado, a
	 * deriva partida e de 2 a 4 escombros do teto por cima e em volta.
	 */
	static void hangar(Mesa m, PlantaDoAeroporto.Lugar l, int i) {
		SplittableRandom r = m.sorteio(SAL_CENAS, i);
		boolean tem = r.nextDouble() < HANGAR;
		String id = sortear(m.internacional ? HANGAR_INTERNACIONAL : HANGAR_REGIONAL, r.nextDouble());
		double uComprimento = r.nextDouble();
		boolean ponta = r.nextDouble() < PONTA_CURVA;
		int grau = grau(GRAUS_HANGAR, m.fatorDoEstado, r.nextDouble());
		boolean uEsmagado = r.nextDouble() < 0.5;
		boolean fogo = r.nextDouble() < FOGO_ESMAGADO;
		int quantos = 2 + r.nextInt(3);
		long semente = r.nextLong();
		if (!tem) {
			return;
		}
		Predio hangar = null;
		for (Predio q : m.p.predios()) {
			if (q.tipo() == Predio.Tipo.HANGAR && q.contem((int) Math.floor(l.x()), (int) Math.floor(l.z()))) {
				hangar = q;
			}
		}
		if (hangar == null || m.volumes == null) {
			return;
		}
		m.sorteado("hangar");
		boolean desabado = false;
		for (Explosao e : m.p.explosoes()) {
			desabado |= hangar.contem((int) Math.floor(e.x()), (int) Math.floor(e.z()));
		}
		boolean pequena = PEQUENAS.contains(id);
		if (pequena && FamiliasDeAviao.porId(id) == null) {
			m.recusa("hangar_sem_familia");
			return;
		}
		FamiliaDeAviao f = familia(id);
		int n = comprimento(f, m.internacional ? COMPRIMENTOS_INTERNACIONAL : COMPRIMENTOS_REGIONAL, uComprimento);
		int g = desabado ? (uEsmagado ? 1 : 2) : grau;
		Volume v = m.volumes.apply(hangar);
		// só os teco-tecos vêm em grupo (o plano, 5: "teco-tecos (2 a 4 juntos) 30, bimotor 20"; ⛑ 08/10/2026, a revisão da e2: o
		// bimotor também vinha em grupo, assim que a parte b o registrasse)
		int vezes = "teco_teco".equals(id) && !m.internacional ? quantos : 1;
		int postos = 0;
		for (int k = 0; k < vezes; k++) {
			long s = semente ^ (k * 0x2545F4914F6CDD1DL);
			CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, ponta, s, g, desabado && fogo, Cena.HANGAR, i);
			ficha.esmagado = desabado;
			ficha.escombros = desabado ? quantos : 0;
			if (CenasDosAvioes.porNoHangar(m, ficha, l, hangar, v, k, vezes)) {
				postos++;
			}
		}
		if (postos == 0) {
			m.recusa("hangar");
		}
	}

	/** O desenho do hangar deixa a célula livre? (dentro do lote: nada de pé no Volume, ou só o entulho; fora dele, sim) */
	static boolean livreNoHangar(Predio hangar, Volume v, int x, int y, int z) {
		if (!hangar.contem(x, z)) {
			return true;
		}
		Peca q = v.em(x - hangar.x0(), y - hangar.piso(), z - hangar.z0());
		return !q.solida() || q == Peca.ENTULHO;
	}

	/**
	 * A célula (x, y, z) fica livre no desenho do prédio de um andar da queda na metrópole (Contexto.andares)? Fora do lote, sim; dentro,
	 * só no bloco vazio do desenho: ao contrário do hangar esmagado, o ENTULHO do prédio conta (⛑ 10/10/2026, o contrato do
	 * QuedasNaMetropoleTest: o motor e a roda postos no térreo da parada com as células dentro do entulho dele, a coluna sem o chão de
	 * verdade).
	 */
	static boolean livreNoPredio(Predio p, Volume v, int x, int y, int z) {
		return !p.contem(x, z) || !v.em(x - p.x0(), y - p.piso(), z - p.z0()).solida();
	}

	/** O piso do hangar está de pé na coluna (a célula 0 do desenho é sólida)? */
	static boolean pisoNoHangar(Predio hangar, Volume v, int x, int z) {
		return !hangar.contem(x, z) || v.em(x - hangar.x0(), 0, z - hangar.z0()).solida();
	}

	/**
	 * A AVIAÇÃO GERAL (55% dos lugares; o plano, 5): o teco-teco (65%) ou o bimotor (35%) amarrado na frente do hangarzinho, o nariz
	 * para ele ou para a taxiway (o lugar da planta); D0, D1 ou D2 (o virado pelo vento ou o capotado de nariz). Sem as famílias pequenas
	 * registradas (as partes b do plano), o lugar fica vazio: o jato não cabe ali.
	 */
	static void aviacaoGeral(Mesa m, PlantaDoAeroporto.Lugar l, int i, int k) {
		SplittableRandom r = m.sorteio(SAL_AVIACAO_GERAL, k);
		boolean tem = r.nextDouble() < AVIACAO_GERAL;
		String id = sortear(DA_AVIACAO_GERAL, r.nextDouble());
		double uComprimento = r.nextDouble();
		int grau = grau(GRAUS_AVIACAO_GERAL, m.fatorDoEstado, r.nextDouble());
		double uFogo = r.nextDouble();
		boolean fogo = grau >= 2 && uFogo < FOGO_AVIACAO_GERAL;
		long semente = r.nextLong();
		if (!tem) {
			return;
		}
		m.sorteado("aviacao_geral");
		FamiliaDeAviao f = FamiliasDeAviao.porId(id);
		if (f == null) {
			m.recusa("aviacao_geral_sem_familia");
			return;
		}
		int n = comprimento(f, COMPRIMENTOS_REGIONAL, uComprimento);
		CenasDosAvioes.Ficha ficha = CenasDosAvioes.ficha(m, f, n, false, semente, grau, fogo, Cena.AVIACAO_GERAL, i);
		if (!CenasDosAvioes.porNoLugar(m, ficha, l.x(), l.z(), (float) l.rumo(), null, false)) {
			m.recusa("aviacao_geral");
		}
	}

	// ============================================================================================ pôr na mesa

	/**
	 * Onde o objeto vai: o hangar do avião (e o desenho dele: Volume) ou nenhum, se pode ficar no pátio (só na fase das posições) e, desde
	 * o M4A2h-d (10/10/2026; a crítica do plano do M4A2h, 8: "o chão do avião é de duas dimensões" e o Contexto tinha um hangar só), os
	 * ANDARES dos prédios onde a cena se apoia (a queda na metrópole: a cauda presa na laje cortada de um prédio, o nariz dentro do térreo
	 * da parada, o rastro no piso de um rasgo, a peça do ar que ficou no prédio). Cada andar abre o lote do prédio para a cena, no nível
	 * dele (o chão de cada coluna do lote é o do desenho naquele andar: ChaoDosAvioes.em), com o desenho como colisão (o caso do hangar,
	 * para vários prédios). Sem andares (o aeroporto, o ermo, a pista de terra), o de antes.
	 */
	record Contexto(Predio hangar, Volume volume, boolean patio, List<Andar> andares) {
		static final Contexto FORA = new Contexto(null, null, false);
		static final Contexto PATIO = new Contexto(null, null, true);

		Contexto(Predio hangar, Volume volume, boolean patio) {
			this(hangar, volume, patio, List.of());
		}

		Contexto {
			andares = List.copyOf(andares);
		}

		/** O mesmo contexto com mais um andar (o de um prédio que já tem andar fica o de antes). */
		Contexto com(Andar a) {
			if (this.andarDe(a.predio()) != null) {
				return this;
			}
			List<Andar> l = new ArrayList<>(this.andares);
			l.add(a);
			return new Contexto(this.hangar, this.volume, this.patio, l);
		}

		/** O andar do prédio (pela semente), ou null. */
		Andar andarDe(Predio p) {
			for (Andar a : this.andares) {
				if (a.predio().semente() == p.semente()) {
					return a;
				}
			}
			return null;
		}

		/** O andar do prédio cujo lote tem a coluna (x, z), ou null. */
		Andar andarEm(int x, int z) {
			for (Andar a : this.andares) {
				if (a.predio().contem(x, z)) {
					return a;
				}
			}
			return null;
		}
	}

	/**
	 * O ANDAR de um prédio onde uma cena se apoia (M4A2h-d, 10/10/2026; a crítica do plano do M4A2h, 8): o prédio, o desenho dele (o Volume
	 * do Rodovias: cortado pela queda depois da parte b do M4A2h) e o y do mundo do bloco em que a cena se apoia, no máximo (o chão de cada
	 * coluna do lote é o bloco firme mais alto do desenho até ele; Integer.MAX_VALUE: o alto do que ficou, a laje cortada).
	 */
	record Andar(Predio predio, Volume volume, int nivel) {
	}

	/**
	 * Um LOTE: o que entra junto (um avião e o que vai com ele). Cada objeto guarda as células dele (as seções de um grupo rígido pelo
	 * Montagem.donos do grupo; as peças, a Pegada inteira), menos as que ficam dentro do chão (o bloco do chão fica lá: nada entra nelas, e
	 * a coluna do meio precisa de uma célula de verdade para o bloco que desenha), a caixa com a altura e se tem LISTRA (listra: uma
	 * coluna que a colisão dele corta sem célula nenhuma do grupo); a conferência é de um objeto por vez (o que não cabe sai) e, no fim,
	 * de todos (por).
	 */
	static final class Lote {
		final ChaoDosAvioes chao;
		final List<Carro> carros = new ArrayList<>();
		final List<Integer> ordens = new ArrayList<>();
		final List<double[]> centros = new ArrayList<>();
		final List<Integer> grupos = new ArrayList<>();
		final List<Boolean> secao = new ArrayList<>();
		final List<Set<Long>> cels = new ArrayList<>();
		final List<CaixaAlta> caixas = new ArrayList<>();
		final List<Boolean> listradas = new ArrayList<>();
		final List<Miudo> miudos = new ArrayList<>();
		/** Os objetos que podem encostar nos outros do lote (o escombro deitado em cima do avião esmagado; as células, não). */
		final Set<Integer> encostados = new HashSet<>();
		/**
		 * As caixas livres do que desce ao chão sem a caixa da colisão (o escorregador, a escada embutida: CenasDosAvioes.semCaixa): nada do
		 * lote nem de depois se põe ali (encostaNaCaixa; na mesa, por), e elas não descem sobre o que já está na mesa nem na mobília
		 * (livresDoLote, no caber do avião e no por).
		 */
		final List<CaixaAlta> semCaixa = new ArrayList<>();
		Fogo fogo;
		int proximo;

		Lote(ChaoDosAvioes chao) {
			this.chao = chao;
		}

		/**
		 * As células menos as de dentro do chão: até o topo de baixo das duas hipóteses de bioma (a caixa da colisão fica abaixo do
		 * desenho na peça fina deitada; o AvioesTest achou a deriva e o profundor com a única célula da coluna do meio no bloco do chão).
		 */
		Set<Long> foraDoChao(Set<Long> cels) {
			Set<Long> s = new HashSet<>();
			for (long k : cels) {
				int[] c = this.chao.coluna(BlockPos.getX(k), BlockPos.getZ(k));
				if (c == null || BlockPos.getY(k) > c[0]) {
					s.add(k);
				}
			}
			return s;
		}

		/** As seções de um grupo rígido (o avião, a metade do partido, uma seção solta), com o meio dele; devolve o grupo. */
		int grupo(List<Carro> cs, List<Integer> os, double[] centro) {
			int g = this.proximo++;
			int[] o = new int[os.size()];
			for (int k = 0; k < o.length; k++) {
				o[k] = os.get(k);
			}
			List<Set<Long>> donos = Montagem.donos(cs, o);
			// as colunas do grupo: a união das Pegadas das seções dele (os donos repartem as mesmas células)
			Set<Long> colunas = new HashSet<>();
			for (Set<Long> d : donos) {
				for (long k : d) {
					colunas.add(coluna(BlockPos.getX(k), BlockPos.getZ(k)));
				}
			}
			for (int k = 0; k < cs.size(); k++) {
				this.carros.add(cs.get(k));
				this.ordens.add(os.get(k));
				this.centros.add(centro);
				this.grupos.add(g);
				this.secao.add(true);
				this.cels.add(this.foraDoChao(donos.get(k)));
				this.caixas.add(CaixaAlta.de(cs.get(k)));
				this.listradas.add(listra(cs.get(k), colunas));
			}
			return g;
		}

		/** Uma peça solta (cada uma o grupo dela). */
		void peca(Carro c) {
			Set<Long> s = new HashSet<>();
			Set<Long> colunas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				s.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
				colunas.add(coluna(cel.x(), cel.z()));
			}
			this.carros.add(c);
			this.ordens.add(-1);
			this.centros.add(null);
			this.grupos.add(this.proximo++);
			this.secao.add(false);
			this.cels.add(this.foraDoChao(s));
			this.caixas.add(CaixaAlta.de(c));
			this.listradas.add(listra(c, colunas));
		}

		int tamanho() {
			return this.carros.size();
		}

		/** Tira os objetos do índice 'desde' em diante (o que não coube). */
		void cortar(int desde) {
			while (this.carros.size() > desde) {
				int k = this.carros.size() - 1;
				this.carros.remove(k);
				this.ordens.remove(k);
				this.centros.remove(k);
				this.grupos.remove(k);
				this.secao.remove(k);
				this.cels.remove(k);
				this.caixas.remove(k);
				this.listradas.remove(k);
				this.encostados.remove(k);
			}
		}

		/** A célula já é de algum objeto do lote ou de algum miúdo dele? */
		boolean tem(long celula) {
			for (Set<Long> s : this.cels) {
				if (s.contains(celula)) {
					return true;
				}
			}
			for (Miudo mi : this.miudos) {
				if (Montagem.chave(mi.x(), mi.y(), mi.z()) == celula) {
					return true;
				}
			}
			return false;
		}
	}

	/** A chave da coluna (x, z). */
	static long coluna(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * A LISTRA (a crítica do M4A2, 5; ⛑ 08/10/2026, a revisão da e2: nas poses de verdade, 37 colunas de 503 grupos em 60 aeroportos, a
	 * asa de fora, o profundor e a asa de dentro nas colunas da beira, até no D0 inteiro): alguma coluna que a colisão de 'c' corta (3 ou
	 * mais dos 16 raios de pé: a regra da Pegada) fica sem célula nenhuma de 'colunas' (as do grupo rígido dele: a união das Pegadas)? A
	 * coluna cortada pela peça fina na metade de cima de um bloco não dá célula (a Pegada vai do meio bloco de baixo ao topo), e o
	 * jogador atravessa o desenho ali. A mesma varredura da Pegada (as caixas nos cantos, os raios no meio dos quartos), só nas colunas
	 * fora do grupo.
	 */
	static boolean listra(Carro c, Set<Long> colunas) {
		Postura.Matriz m = Postura.matriz(c);
		double[][] caixas = c.tipo().caixas(c.rodas(), c.amassado(), c.extras());
		double minX = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE;
		double minZ = Double.MAX_VALUE;
		double maxZ = -Double.MAX_VALUE;
		for (double[] k : caixas) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				minX = Math.min(minX, w[0]);
				maxX = Math.max(maxX, w[0]);
				minZ = Math.min(minZ, w[2]);
				maxZ = Math.max(maxZ, w[2]);
			}
		}
		double[] d = m.direcaoNoModelo(0, 1, 0);
		for (int bx = (int) Math.floor(c.x() + minX); bx <= (int) Math.floor(c.x() + maxX); bx++) {
			for (int bz = (int) Math.floor(c.z() + minZ); bz <= (int) Math.floor(c.z() + maxZ); bz++) {
				if (colunas.contains(coluna(bx, bz))) {
					continue;
				}
				int acertos = 0;
				for (int i = 0; i < 4 && acertos < 3; i++) {
					for (int j = 0; j < 4 && acertos < 3; j++) {
						if (Pegada.cortar(m.noModelo(bx + (i + 0.5) / 4 - c.x(), 0, bz + (j + 0.5) / 4 - c.z()), d, caixas) != null) {
							acertos++;
						}
					}
				}
				if (acertos >= 3) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O objeto 'k' do lote cabe? As células dele: a coluna do meio tem uma (o bloco que desenha), nenhuma é de outro objeto (da mesa ou
	 * de outro grupo do lote), nenhuma numa coluna proibida (o lote do prédio, a rua; fora das posições, o pátio) e, no hangar, nada no
	 * desenho dele; nenhuma LISTRA (listra). A caixa com a altura a FOLGA das outras (da mesa e dos outros grupos do lote) e da mobília
	 * alta (com a cerca). Null: cabe; senão, o motivo.
	 */
	static String confere(Mesa m, Lote l, int k, Contexto ctx) {
		Carro c = l.carros.get(k);
		Set<Long> minhas = l.cels.get(k);
		if (minhas.isEmpty()) {
			return "sem_celula";
		}
		// o chão no contexto (os andares dos prédios da cena: a queda na metrópole; sem andares, o da mesa)
		ChaoDosAvioes chao = m.chao.em(ctx);
		boolean meio = false;
		for (long ch : minhas) {
			int x = BlockPos.getX(ch);
			int y = BlockPos.getY(ch);
			int z = BlockPos.getZ(ch);
			meio |= x == c.mestreX() && z == c.mestreZ();
			if (m.ocupadas.contains(ch)) {
				return "celula_ocupada";
			}
			if (chao.proibida(x, z, ctx.hangar(), ctx.patio())) {
				return "coluna_proibida";
			}
			if (ctx.hangar() != null && !livreNoHangar(ctx.hangar(), ctx.volume(), x, y, z)) {
				return "no_desenho_do_hangar";
			}
			Andar andar = ctx.andares().isEmpty() ? null : ctx.andarEm(x, z);
			if (andar != null && !livreNoPredio(andar.predio(), andar.volume(), x, y, z)) {
				return "no_desenho_do_predio";
			}
		}
		if (!meio) {
			return "sem_bloco_do_meio";
		}
		if (l.listradas.get(k)) {
			return "listra";
		}
		int g = l.grupos.get(k);
		for (int j = 0; j < l.carros.size(); j++) {
			if (j == k || l.grupos.get(j) == g) {
				continue;
			}
			Set<Long> outras = l.cels.get(j);
			for (long ch : minhas) {
				if (outras.contains(ch)) {
					return "celula_de_outro_grupo";
				}
			}
		}
		for (Miudo mi : l.miudos) {
			if (minhas.contains(Montagem.chave(mi.x(), mi.y(), mi.z()))) {
				return "celula_de_um_miudo";
			}
		}
		CaixaAlta ca = l.caixas.get(k);
		for (CaixaAlta o : m.caixas) {
			if (ca.cruza(o, FOLGA)) {
				return "encosta";
			}
		}
		for (int j = 0; j < l.carros.size(); j++) {
			boolean pode = l.encostados.contains(k) || l.encostados.contains(j);
			if (j != k && l.grupos.get(j) != g && !pode && ca.cruza(l.caixas.get(j), FOLGA)) {
				return "encosta_no_lote";
			}
		}
		double[] e = ca.caixa().envelope();
		for (CaixaAlta o : chao.mobilia((int) Math.floor(e[0]) - 1, (int) Math.floor(e[1]) - 1, (int) Math.floor(e[2]) + 1, (int) Math.floor(e[3]) + 1)) {
			if (ca.cruza(o, 0.05)) {
				return "mobilia";
			}
		}
		return null;
	}

	/**
	 * A caixa com a altura encosta (a FOLGA) numa da mesa ou do lote? A conta barata, antes da Pegada: o que encosta não pede as células
	 * (a seção solta e a peça que tentam o lugar de novo).
	 */
	static boolean encostaNaCaixa(Mesa m, Lote l, CaixaAlta ca) {
		for (CaixaAlta o : m.caixas) {
			if (ca.cruza(o, FOLGA)) {
				m.recusa("encosta");
				return true;
			}
		}
		for (int j = 0; j < l.tamanho(); j++) {
			if (!l.encostados.contains(j) && ca.cruza(l.caixas.get(j), FOLGA)) {
				m.recusa("encosta_no_lote");
				return true;
			}
		}
		for (CaixaAlta o : l.semCaixa) {
			if (ca.cruza(o, FOLGA)) {
				m.recusa("encosta_no_escorregador");
				return true;
			}
		}
		return false;
	}

	/**
	 * A CAIXA LIVRE (o escorregador, a escada embutida: CenasDosAvioes.semCaixa) desce sobre o que já está na mesa (as seções, as peças
	 * e as caixas livres dos aviões postos, a FOLGA) ou na mobília alta (com a cerca, a 0,05: a regra do confere)? O motivo, ou null.
	 * ⛑ 09/10/2026, a revisão da integração do M4A2: só o que vinha depois via a caixa livre (encostaNaCaixa, a mesa), e o escorregador
	 * podia descer sobre a peça ou a seção de um avião já posto.
	 */
	static String livreEncosta(Mesa m, CaixaAlta livre) {
		for (CaixaAlta o : m.caixas) {
			if (livre.cruza(o, FOLGA)) {
				return "escorregador_encosta";
			}
		}
		double[] e = livre.caixa().envelope();
		for (CaixaAlta o : m.chao.mobilia((int) Math.floor(e[0]) - 1, (int) Math.floor(e[1]) - 1, (int) Math.floor(e[2]) + 1, (int) Math.floor(e[3]) + 1)) {
			if (livre.cruza(o, 0.05)) {
				return "escorregador_na_mobilia";
			}
		}
		return null;
	}

	/** As caixas livres do lote (Lote.semCaixa) descem sobre algo da mesa ou da mobília (livreEncosta)? O motivo, ou null. */
	static String livresDoLote(Mesa m, Lote l) {
		for (CaixaAlta livre : l.semCaixa) {
			String motivo = livreEncosta(m, livre);
			if (motivo != null) {
				return motivo;
			}
		}
		return null;
	}

	/** Os objetos do lote do índice 'desde' em diante cabem? Senão, saem (e o motivo vai na contagem). */
	static boolean cabem(Mesa m, Lote l, int desde, Contexto ctx) {
		return caber(m, l, desde, ctx) == null;
	}

	/** O mesmo, com o motivo de quem não coube (null: cabem); com o avião ('desde' 0), também as caixas livres dele (livresDoLote). */
	static String caber(Mesa m, Lote l, int desde, Contexto ctx) {
		if (desde == 0) {
			String motivo = livresDoLote(m, l);
			if (motivo != null) {
				m.recusa(motivo);
				l.cortar(desde);
				return motivo;
			}
		}
		for (int k = desde; k < l.tamanho(); k++) {
			String motivo = confere(m, l, k, ctx);
			if (motivo != null) {
				m.recusa(motivo);
				l.cortar(desde);
				return motivo;
			}
		}
		return null;
	}

	/**
	 * Põe o lote na mesa, se tudo cabe (senão, nada: o motivo na contagem). 'aviao' é o resumo (o índice dele vira o de cada objeto).
	 * Devolve se pôs.
	 */
	static boolean por(Mesa m, Lote l, Aviao aviao, Contexto ctx) {
		String livres = livresDoLote(m, l);
		if (livres != null) {
			m.recusa(livres);
			return false;
		}
		for (int k = 0; k < l.tamanho(); k++) {
			String motivo = confere(m, l, k, ctx);
			if (motivo != null) {
				m.recusa(motivo);
				return false;
			}
		}
		int indice = m.avioes.size();
		int secoes = 0;
		int pecas = 0;
		for (int k = 0; k < l.tamanho(); k++) {
			Set<Long> ch = new HashSet<>();
			for (long c : l.cels.get(k)) {
				ch.add(chunk(BlockPos.getX(c), BlockPos.getZ(c)));
			}
			Carro c = l.carros.get(k);
			ch.add(chunk(c.mestreX(), c.mestreZ()));
			Set<Long> minhas = Collections.unmodifiableSet(new HashSet<>(l.cels.get(k)));
			if (l.secao.get(k)) {
				m.secoes.add(new Secao(c, l.ordens.get(k), l.centros.get(k), minhas, Set.copyOf(ch), indice));
				secoes++;
			} else {
				m.pecas.add(new PecaSolta(c, minhas, Set.copyOf(ch), indice));
				pecas++;
			}
			m.ocupadas.addAll(l.cels.get(k));
			m.caixas.add(l.caixas.get(k));
		}
		m.caixas.addAll(l.semCaixa);
		for (Miudo mi : l.miudos) {
			m.miudos.add(new Miudo(mi.x(), mi.y(), mi.z(), mi.chapa(), mi.forma(), mi.cor(), mi.rumo(), indice));
			m.ocupadas.add(Montagem.chave(mi.x(), mi.y(), mi.z()));
		}
		if (l.fogo != null) {
			Fogo f = l.fogo;
			m.fogos.add(new Fogo(f.x(), f.z(), f.raio(), f.semente(), f.hangar(), indice));
		}
		m.avioes.add(new Aviao(indice, aviao.cena(), aviao.lugar(), aviao.familia(), aviao.toneis(), aviao.grau(), aviao.fogo(), aviao.jeito(),
				aviao.esquema(), aviao.ferrugem(), aviao.centro(), aviao.rumo(), aviao.soleira(), aviao.portaAberta(), aviao.fora(), aviao.chaoDaPorta(),
				aviao.apoios(), secoes, pecas));
		return true;
	}
}

