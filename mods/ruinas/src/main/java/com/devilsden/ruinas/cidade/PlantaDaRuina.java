package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.CorredorDoTrilho;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Uma RUÍNA solta no meio do nada (M3b): 1 a 3 prédios bem destruídos (estado de 0,1 a 0,5) e 1 ou 2
 * explosões que espalham entulho em volta, "pedaços destruídos que o jogador nem reconhece" (pedido
 * do dono). Cada prédio fica na altura do chão do seu centro. Nenhum encosta numa rodovia, nem (desde o M4A1a) no corredor
 * de um trilho (CorredorDoTrilho).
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
		int quantos = 1 + (int) (povoados.dado(sr, 1, 401) * 3);
		for (int k = 0; k < quantos; k++) {
			for (int tentativa = 0; tentativa < 8; tentativa++) {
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
				double sorteio = povoados.dado(s, 5, 402);
				Tipo tipo = sorteio < 0.45 ? Tipo.CASA : sorteio < 0.7 ? Tipo.ESQUELETO : Tipo.MURO;
				int andares = switch (tipo) {
					case CASA -> 1 + (int) (povoados.dado(s, 6, 402) * 2);
					case ESQUELETO -> 1 + (int) (povoados.dado(s, 6, 402) * 3);
					default -> 0;
				};
				int piso = greide.chaoEm((x0 + x1) / 2, (z0 + z1) / 2);
				Frente frente = Frente.values()[(int) (povoados.dado(s, 7, 402) * 4)];
				Estilo estilo = PlantaDaVila.estilo(pesos, povoados.dado(s, 8, 402));
				planta.predios.add(new Predio(tipo, x0, z0, x1, z1, andares, piso, estilo, frente, 0.1 + 0.4 * povoados.dado(s, 9, 402), s));
				break;
			}
		}
		int base = greide.chaoEm(ruina.x(), ruina.z());
		int explosoes = 1 + (int) (povoados.dado(sr, 2, 401) * 2);
		for (int e = 0; e < explosoes; e++) {
			double angulo = povoados.dado(sr, 3, 401 + e) * 2 * Math.PI;
			double distancia = povoados.dado(sr, 4, 401 + e) * ruina.raio() * 0.6;
			planta.explosoes.add(new Explosao(ruina.x() + Math.cos(angulo) * distancia, base + 1 + povoados.dado(sr, 5, 401 + e) * 4,
					ruina.z() + Math.sin(angulo) * distancia, 5 + povoados.dado(sr, 6, 401 + e) * 7));
		}
		return planta;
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
