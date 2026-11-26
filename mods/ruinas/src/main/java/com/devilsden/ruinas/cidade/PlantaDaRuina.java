package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.CorredorDoTrilho;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Uma RUÍNA solta no meio do nada (M3b): 1 a 3 prédios bem destruídos (estado de 0,1 a 0,5) e 1 ou 2
 * explosões que espalham entulho em volta, "pedaços destruídos que o jogador nem reconhece" (pedido
 * do dono). Cada prédio fica na altura do chão do seu centro. Nenhum encosta numa rodovia, nem (desde o M4A1a) no corredor
 * de um trilho (CorredorDoTrilho). No jogo, desde a J2 (26/11/2026), o disco da ruína é 30% maior na área (16 a 39) e os prédios e as
 * explosões vêm pela área (Povoado.pelaArea: os de 1 a 3 e os 1 ou 2 de antes vezes ~1,3, a densidade de antes).
 *
 * Desde a B2 dos ajustes da Alpha (22/11/2026, "duas casas sozinhas geradas na beira de uma montanha", o print do dono), o lugar de cada
 * prédio também olha o DECLIVE: o corte e o aterro de cada coluna do lote ficam até DECLIVE, conferidos nos cantos das células do gerador
 * (o assento); o piso é o do chão do centro quando cabe. O prédio que o declive recusa tenta outro lugar (até TENTATIVAS_NO_MORRO), e a
 * ruína que fica sem prédio guarda só o entulho das explosões.
 *
 * Desde o M3c2, 18% dos lugares de ruína têm, em vez disso, um ESTABELECIMENTO SOLTO (pedido do dono:
 * lojas de conveniência, postos, shoppings inteiros, hospitais, delegacias, mercados e escolas
 * "espalhados de tempos em tempos pelo mapa, como se realmente tudo em volta fosse completamente
 * evaporado e só sobrassem elas"): um só, mais inteiro (estado de 0,45 a 0,95), no chão plano do
 * centro (os cantos a até 5 blocos do piso). Se não couber, fica a ruína de sempre.
 * Conta pura, feita uma vez por ruína e guardada (Rodovias).
 */
public final class PlantaDaRuina implements Planta {
	/** A parte dos lugares de ruína que tem um estabelecimento solto (proposta do agente). */
	static final double SOLTO = 0.18;
	/**
	 * O DECLIVE do prédio da ruína (a B2, 22/11/2026; o padrão do integrador, o dono pode mudar): o corte e o aterro de cada coluna do lote
	 * ficam até isto (blocos). O mesmo do assento das quedas de avião (o CORTE_DO_ASSENTO do QuedasDoMundo) e do posto da rodovia.
	 */
	static final int DECLIVE = 4;
	/** As tentativas de lugar de cada prédio (as de antes da B2). */
	static final int TENTATIVAS = 8;
	/**
	 * As tentativas do prédio que o declive recusou numa das suas (a B2; no relevo do mundo do dono, o escopo mediu ~95% dos prédios de
	 * antes com 16 e o limite 4). ⚑ Proposta do agente: só esse prédio ganha as 8 a mais; o que só esbarra no livre (noutro prédio, numa
	 * rodovia, num trilho) fica com as 8 de antes. Assim, onde nenhum canto das células que cobrem o lote (com a folga) fica a mais de
	 * DECLIVE do piso de antes (o chão plano; o chão de ondas dos mundos das digitais, que varia até ~2 nos cantos), nada é recusado, o
	 * piso fica o de antes e a planta sai idêntica à de antes. Onde o piso de antes não cabe, o piso muda mesmo sem recusa (o meio do
	 * intervalo, no assento). Os sorteios das 8 primeiras são os de antes (k·131 + t·7 não colide até t = 15).
	 */
	static final int TENTATIVAS_NO_MORRO = 16;
	/** O lugar em que nenhum piso deixa o corte e o aterro até DECLIVE. */
	private static final int SEM_LUGAR = Integer.MIN_VALUE;

	private final Povoado ruina;
	private final List<Predio> predios = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	/** Os trilhos (o corredor deles: nenhum prédio nele); null sem a ferrovia. */
	private PerfilDoTrilho.FonteDeTrilhos trilhos;

	private PlantaDaRuina(Povoado ruina) {
		this.ruina = ruina;
	}

	public Povoado ruina() {
		return this.ruina;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return Collections.unmodifiableList(this.explosoes);
	}

	public static PlantaDaRuina de(Povoado ruina, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos) {
		return de(ruina, povoados, greide, rodovias, pesos, null);
	}

	/** Com a ferrovia (M4A1a): nenhum prédio encosta no corredor de um trilho (CorredorDoTrilho). */
	public static PlantaDaRuina de(Povoado ruina, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos,
			PerfilDoTrilho.FonteDeTrilhos trilhos) {
		return de(ruina, povoados, greide, rodovias, pesos, trilhos, true);
	}

	/**
	 * A REGRA DE ANTES da B2 (só as provas: a calibração e a contagem do PlantaDaRuinaTest; no jogo, nunca): as TENTATIVAS de antes e o
	 * piso no chão cru do meio do lote, sem o declive, como no main de antes (9307c7ee); o PlantaDaRuinaTest confere a digital dela com a
	 * tirada do main.
	 */
	static PlantaDaRuina deAntes(Povoado ruina, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos) {
		return de(ruina, povoados, greide, rodovias, pesos, null, false);
	}

	private static PlantaDaRuina de(Povoado ruina, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos,
			PerfilDoTrilho.FonteDeTrilhos trilhos, boolean comDeclive) {
		PlantaDaRuina planta = new PlantaDaRuina(ruina);
		planta.trilhos = trilhos;
		long sr = ruina.semente();
		List<int[]> perto = PlantaDaVila.indicesPerto(rodovias, ruina.x(), ruina.z(), ruina.raio() + 40);
		if (povoados.dado(sr, 9, 401) < SOLTO) {
			Predio solto = planta.solto(povoados, greide, rodovias, perto, pesos);
			if (solto != null) {
				planta.predios.add(solto);
				if (povoados.dado(sr, 10, 401) < 0.4) {
					planta.explosoes.add(new Explosao(solto.x0() + povoados.dado(sr, 11, 401) * solto.largura(), solto.piso() + 2,
							solto.z0() + povoados.dado(sr, 12, 401) * solto.profundidade(), 4 + povoados.dado(sr, 13, 401) * 4));
				}
				return planta;
			}
		}
		// a B2: o chão cru dos cantos das células do gerador, medido uma vez por ruína (as tentativas e os prédios repetem os cantos)
		Map<Long, Integer> cantos = new HashMap<>();
		// de 1 a 3 prédios, pela área (a J2: no disco maior da ruína, a densidade de antes; no mundo de antes, o mesmo número)
		int quantos = ruina.pelaArea(1 + (int) (povoados.dado(sr, 1, 401) * 3), Povoados.Densidade.PREDIOS_DA_RUINA);
		for (int k = 0; k < quantos; k++) {
			int tentativas = TENTATIVAS;
			for (int tentativa = 0; tentativa < tentativas; tentativa++) {
				long s = Povoados.mistura(sr ^ (k * 131L + tentativa * 7L));
				int largura = 7 + (int) (povoados.dado(s, 1, 402) * 6);
				int fundo = 7 + (int) (povoados.dado(s, 2, 402) * 6);
				double angulo = povoados.dado(s, 3, 402) * 2 * Math.PI;
				double distancia = povoados.dado(s, 4, 402) * Math.max(0, ruina.raio() - Math.max(largura, fundo) / 2.0);
				int x0 = (int) Math.floor(ruina.x() + Math.cos(angulo) * distancia - largura / 2.0);
				int z0 = (int) Math.floor(ruina.z() + Math.sin(angulo) * distancia - fundo / 2.0);
				int x1 = x0 + largura - 1;
				int z1 = z0 + fundo - 1;
				if (!planta.livre(x0, z0, x1, z1, rodovias, perto)) {
					continue;
				}
				int piso = greide.chaoEm((x0 + x1) / 2, (z0 + z1) / 2);
				if (comDeclive) {
					piso = assento(greide, cantos, x0, z0, x1, z1, piso);
					if (piso == SEM_LUGAR) {
						// a B2: o lote no morro fica para trás, e este prédio ganha as tentativas do morro
						tentativas = TENTATIVAS_NO_MORRO;
						continue;
					}
				}
				double sorteio = povoados.dado(s, 5, 402);
				Tipo tipo = sorteio < 0.45 ? Tipo.CASA : sorteio < 0.7 ? Tipo.ESQUELETO : Tipo.MURO;
				int andares = switch (tipo) {
					case CASA -> 1 + (int) (povoados.dado(s, 6, 402) * 2);
					case ESQUELETO -> 1 + (int) (povoados.dado(s, 6, 402) * 3);
					default -> 0;
				};
				Frente frente = Frente.values()[(int) (povoados.dado(s, 7, 402) * 4)];
				Estilo estilo = PlantaDaVila.estilo(pesos, povoados.dado(s, 8, 402));
				planta.predios.add(new Predio(tipo, x0, z0, x1, z1, andares, piso, estilo, frente, 0.1 + 0.4 * povoados.dado(s, 9, 402), s));
				break;
			}
		}
		int base = greide.chaoEm(ruina.x(), ruina.z());
		int explosoes = ruina.pelaArea(1 + (int) (povoados.dado(sr, 2, 401) * 2), Povoados.Densidade.EXPLOSOES_DA_RUINA);
		for (int e = 0; e < explosoes; e++) {
			double angulo = povoados.dado(sr, 3, 401 + e) * 2 * Math.PI;
			double distancia = povoados.dado(sr, 4, 401 + e) * ruina.raio() * 0.6;
			planta.explosoes.add(new Explosao(ruina.x() + Math.cos(angulo) * distancia, base + 1 + povoados.dado(sr, 5, 401 + e) * 4,
					ruina.z() + Math.sin(angulo) * distancia, 5 + povoados.dado(sr, 6, 401 + e) * 7));
		}
		return planta;
	}

	/**
	 * O PISO do prédio da ruína no lote (x0, z0)-(x1, z1), ou SEM_LUGAR (a B2, 22/11/2026: a ruína pendurada no morro). O chão cru é
	 * medido nos cantos das células de 4 do gerador (QuedasDoMundo.CELULA_DO_GERADOR) das colunas do lote com 1 bloco de folga (de x0 - 1
	 * a x1 + 1), cada canto uma vez por ruína ('cantos'), os 4 de fora primeiro. Só os cantos que limitam alguma dessas colunas: a coluna
	 * que cai num múltiplo de 4 é ela mesma um canto, e a fileira seguinte não entra (o i1 é o ceilDiv; a revisão da junção 30, 22/11/2026:
	 * o floorDiv + 1 media uma fileira a mais em +x e +z, a até 5 blocos do lote). Pela lição o-canto-da-celula-e-o-teto-da-coluna, o chão
	 * de cada coluna fica entre os cantos da célula dela: o piso a até DECLIVE de todos os cantos deixa o corte e o aterro de CADA coluna do
	 * lote e da folga até DECLIVE. O piso é o de antes ('hoje', o chão do meio do lote) quando ele cabe; senão, o meio entre o canto mais
	 * alto e o mais baixo (o nível do assento das quedas de avião); se os cantos variam mais que 2 × DECLIVE, nenhum piso cabe.
	 * O limite (a revisão da junção 30): o noodle do ermo fica fora do interpolated do final_density; um túnel dele que abre na superfície
	 * exatamente num canto rebaixa o chão cru desse canto, e as colunas de dentro da célula (sem o túnel) ficam acima dele. Se esse canto era
	 * o mais alto, o corte de uma coluna pode passar de DECLIVE pela fundura do túnel (até ~4). É raro; fica como o buraco que vem depois.
	 */
	private static int assento(Greide greide, Map<Long, Integer> cantos, int x0, int z0, int x1, int z1, int hoje) {
		int n = QuedasDoMundo.CELULA_DO_GERADOR;
		int i0 = Math.floorDiv(x0 - 1, n);
		int i1 = Math.floorDiv(x1 + 1 + n - 1, n);
		int j0 = Math.floorDiv(z0 - 1, n);
		int j1 = Math.floorDiv(z1 + 1 + n - 1, n);
		int[] faixa = {Integer.MAX_VALUE, Integer.MIN_VALUE};
		// os 4 cantos de fora primeiro (o lote no morro sai cedo); depois todos (os já medidos vêm do mapa)
		for (int[] c : new int[][] {{i0, j0}, {i1, j1}, {i1, j0}, {i0, j1}}) {
			if (!medir(greide, cantos, c[0] * n, c[1] * n, faixa)) {
				return SEM_LUGAR;
			}
		}
		for (int i = i0; i <= i1; i++) {
			for (int j = j0; j <= j1; j++) {
				if (!medir(greide, cantos, i * n, j * n, faixa)) {
					return SEM_LUGAR;
				}
			}
		}
		int menor = faixa[0];
		int maior = faixa[1];
		if (hoje - menor <= DECLIVE && maior - hoje <= DECLIVE) {
			return hoje;
		}
		return Math.floorDiv(maior + menor, 2);
	}

	/** O chão cru do canto (x, z), medido uma vez por ruína, entra na faixa {o menor, o maior}; false se ela passa de 2 × DECLIVE. */
	private static boolean medir(Greide greide, Map<Long, Integer> cantos, int x, int z, int[] faixa) {
		int y = cantos.computeIfAbsent(((long) x << 32) ^ (z & 0xFFFFFFFFL), c -> greide.chaoEm(x, z));
		faixa[0] = Math.min(faixa[0], y);
		faixa[1] = Math.max(faixa[1], y);
		return faixa[1] - faixa[0] <= 2 * DECLIVE;
	}

	/** O estabelecimento solto no centro da ruína, ou null se ali não cabe (rodovia perto, chão torto). */
	private Predio solto(Povoados povoados, Greide greide, List<Trecho> rodovias, List<int[]> perto, double[] pesos) {
		long s = Povoados.mistura(this.ruina.semente() ^ 0x50170L);
		Tipo tipo = Estabelecimentos.solto(povoados.dado(s, 1, 403));
		int[] lote = Estabelecimentos.lote(tipo, povoados.dado(s, 2, 403), povoados.dado(s, 3, 403));
		Frente frente = Frente.values()[(int) (povoados.dado(s, 4, 403) * 4)];
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? lote[1] : lote[0];
		int lz = troca ? lote[0] : lote[1];
		int x0 = this.ruina.x() - lx / 2;
		int z0 = this.ruina.z() - lz / 2;
		int[] r = {x0, z0, x0 + lx - 1, z0 + lz - 1};
		if (!PlantaDaVila.longeDasRodovias(r, rodovias, perto, 7.5) || !CorredorDoTrilho.longe(r, this.trilhos)) {
			return null;
		}
		int piso = greide.chaoEm(this.ruina.x(), this.ruina.z());
		for (int[] c : new int[][] {{r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
			if (Math.abs(greide.chaoEm(c[0], c[1]) - piso) > 5) {
				return null;
			}
		}
		Estilo estilo = Estabelecimentos.estilo(tipo, PlantaDaVila.estilo(pesos, povoados.dado(s, 5, 403)), povoados.dado(s, 6, 403));
		return new Predio(tipo, r[0], r[1], r[2], r[3], Estabelecimentos.andares(tipo, povoados.dado(s, 7, 403)), piso, estilo, frente,
				0.45 + 0.5 * povoados.dado(s, 8, 403), s);
	}

	/** O prédio cabe aqui: não encosta (com 2 de folga) noutro nem chega a 7,5 blocos de uma rodovia. */
	private boolean livre(int x0, int z0, int x1, int z1, List<Trecho> rodovias, List<int[]> perto) {
		for (Predio p : this.predios) {
			if (p.encosta(x0, z0, x1, z1, 2)) {
				return false;
			}
		}
		if (!CorredorDoTrilho.longe(new int[] {x0, z0, x1, z1}, this.trilhos)) {
			return false;
		}
		double mx = (x0 + x1 + 1) / 2.0;
		double mz = (z0 + z1 + 1) / 2.0;
		double[][] pontos = {{x0, z0}, {x1 + 1, z0}, {x0, z1 + 1}, {x1 + 1, z1 + 1}, {mx, mz}};
		for (int k = 0; k < rodovias.size(); k++) {
			if (perto.get(k) == null) {
				continue;
			}
			for (double[] p : pontos) {
				Povoados.Posicao pos = Povoados.posicao(rodovias.get(k), p[0], p[1], perto.get(k)[0], perto.get(k)[1]);
				if (pos != null && Math.abs(pos.lado()) < 7.5) {
					return false;
				}
			}
		}
		return true;
	}
}
