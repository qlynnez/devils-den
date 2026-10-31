package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLongArray;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.CorredorDoTrilho;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Os POSTOS DE GASOLINA da beira de uma rodovia (M3c2): o dono pediu postos "espalhados de tempos em
 * tempos pelo mapa", e o roteiro do M3c os pôs "soltos pelo caminho". Proposta do agente:
 * - em cada ponta que chega numa vila (ou metrópole), 60% de chance de um posto logo antes da
 *   entrada, de 35 a 125 blocos depois da borda dela;
 * - no caminho, metade de chance a cada 1.600 blocos.
 * O posto fica de um lado, com a fachada para a pista, e o pátio começa a RECUO blocos do meio dela
 * (logo depois do acostamento), na altura do asfalto. Fica fora onde a pista sobe mais de 3 blocos em
 * 24, onde o chão foge mais de 4 blocos do asfalto (aterro, corte, ponte), onde a estrada sumiu ali
 * perto (Desgaste), perto de outra rodovia, de uma vila, de uma ruína, numa região vulcânica ou no corredor de um trilho (o
 * M4A1a: CorredorDoTrilho, até Trilho.folga() do eixo).
 * ⛑ 06/10/2026 — com 50%, 1/3, 2 e 3, a 1a rodada no Leito Seco aceitou 6 de 18 candidatos (o chão
 * torto tirou 6, a pista inclinada 3): só 1 posto a 4 km da vila de teste.
 * Conta pura, feita uma vez por rodovia e guardada (Rodovias).
 */
public final class PlantaDaRodovia implements Planta {
	static final double CADA = 1600;
	static final double CHANCE_NO_CAMINHO = 0.5;
	static final double CHANCE_NA_ENTRADA = 0.6;
	/** O pátio começa a esta distância do meio da pista (o acostamento vai até 4,5). */
	static final double RECUO = 5;

	/** Os candidatos a posto e por que ficaram fora, somados no mundo todo (para acertar pelo jogo: /dd estabelecimentos). */
	private static final String[] MOTIVOS = {"candidatos", "na ponta ou com a estrada destruída", "sem lugar do lado", "pista inclinada",
			"chão longe do asfalto", "perto de outra coisa", "postos"};
	private static final AtomicLongArray CONTAGEM = new AtomicLongArray(MOTIVOS.length);

	private final Trecho rodovia;
	private final List<Predio> predios = new ArrayList<>();
	/** Os trilhos (o corredor deles: nenhum lote nele); null sem a ferrovia. */
	private PerfilDoTrilho.FonteDeTrilhos trilhos;

	private PlantaDaRodovia(Trecho rodovia) {
		this.rodovia = rodovia;
	}

	public Trecho rodovia() {
		return this.rodovia;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return List.of();
	}

	public static PlantaDaRodovia de(Trecho t, Povoados povoados, Greide greide, Desgaste desgaste) {
		return de(t, povoados, greide, desgaste, null);
	}

	/** Com a ferrovia (M4A1a): o lote que encosta no corredor de um trilho (CorredorDoTrilho) fica fora ("perto de outra coisa"). */
	public static PlantaDaRodovia de(Trecho t, Povoados povoados, Greide greide, Desgaste desgaste, PerfilDoTrilho.FonteDeTrilhos trilhos) {
		PlantaDaRodovia planta = new PlantaDaRodovia(t);
		planta.trilhos = trilhos;
		// o acesso do aeroporto (M4A1d: uma ponta é a porta da cerca, um CRUZAMENTO) é curto: sem posto
		if (t.rua() || t.a().tipo() == Povoados.Tipo.CRUZAMENTO || t.b().tipo() == Povoados.Tipo.CRUZAMENTO) {
			return planta;
		}
		double comprimento = t.comprimento();
		for (int ponta = 0; ponta < 2; ponta++) {
			Povoado no = ponta == 0 ? t.a() : t.b();
			if (povoados.dado(t.semente(), ponta, 501) >= CHANCE_NA_ENTRADA) {
				continue;
			}
			double s = no.raio() + 35 + povoados.dado(t.semente(), ponta, 502) * 90;
			planta.tentar(povoados, greide, desgaste, ponta == 0 ? s : comprimento - s, ponta);
		}
		for (int k = 0; (k + 1) * CADA < comprimento; k++) {
			if (povoados.dado(t.semente(), k, 503) < CHANCE_NO_CAMINHO) {
				planta.tentar(povoados, greide, desgaste, k * CADA + 400 + povoados.dado(t.semente(), k, 504) * 800, 10 + k);
			}
		}
		// a borracharia de beira de estrada (a 3R, 31/10/2026): um lugar novo, depois dos postos, com o sal próprio, no fim da lista (os postos
		// e o sorteio deles ficam os de antes; quem lê os prédios da rodovia (a cerca, as placas, a pista de terra) foge dela como foge do posto)
		if (RegraDa3R.ativa()) {
			planta.borracharias(povoados, greide, desgaste);
		}
		return planta;
	}

	/** As borracharias da rodovia (Borracharias): a cada CADA blocos, a chance; longe dos postos, de outra e das cidades (LONGE). */
	private void borracharias(Povoados povoados, Greide greide, Desgaste desgaste) {
		Trecho t = this.rodovia;
		double comprimento = t.comprimento();
		int postos = this.predios.size();
		for (int k = 0; (k + 1) * Borracharias.CADA < comprimento; k++) {
			if (Borracharias.dado(t.semente(), k, Borracharias.C_LUGAR) >= Borracharias.CHANCE) {
				continue;
			}
			double s = k * Borracharias.CADA + 300 + Borracharias.dado(t.semente(), k, Borracharias.C_LUGAR + 100) * (Borracharias.CADA - 600);
			if (s < t.a().raio() + Borracharias.LONGE || s > comprimento - t.b().raio() - Borracharias.LONGE) {
				continue;
			}
			boolean longe = true;
			for (int i = 0; i < this.predios.size() && longe; i++) {
				Predio q = this.predios.get(i);
				Povoados.Posicao pq = Povoados.posicao(t, (q.x0() + q.x1() + 1) / 2.0, (q.z0() + q.z1() + 1) / 2.0);
				longe = pq == null || Math.abs(pq.estacao() - s) >= Borracharias.LONGE;
			}
			if (longe) {
				this.borracharia(povoados, greide, desgaste, s, k, postos);
			}
		}
	}

	/** Uma borracharia na estação s (o molde do tentar do posto: o lote fora da pista, a pista plana, o chão perto do asfalto, longe de tudo). */
	private void borracharia(Povoados povoados, Greide greide, Desgaste desgaste, double s, long k, int postos) {
		Trecho t = this.rodovia;
		if (desgaste.destruido(t, s) || desgaste.destruido(t, s - 20) || desgaste.destruido(t, s + 20)) {
			return;
		}
		long semente = Povoados.mistura(t.semente() ^ Borracharias.SAL_DAS_BORRACHARIAS ^ Povoados.mistura(k * 0x9E37L + 0xB0AAL));
		int lado = Borracharias.dado(semente, 0, Borracharias.C_LADO) < 0.5 ? 1 : -1;
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double nx = -dir[1] * lado;
		double nz = dir[0] * lado;
		Frente frente = Math.abs(nx) >= Math.abs(nz) ? nx > 0 ? Frente.OESTE : Frente.LESTE : nz > 0 ? Frente.NORTE : Frente.SUL;
		int[] lote = Borracharias.lote(semente);
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? lote[1] : lote[0];
		int lz = troca ? lote[0] : lote[1];
		int[] faixa = Povoados.indicesPerto(t, p[0] - 60, p[1] - 60, p[0] + 60, p[1] + 60, 0);
		if (faixa == null) {
			return;
		}
		int[] r = null;
		for (int passo = 0; passo < 12 && r == null; passo++) {
			double d = Borracharias.RECUO + passo + (troca ? lx : lz) / 2.0;
			int mx = (int) Math.floor(p[0] + nx * d);
			int mz = (int) Math.floor(p[1] + nz * d);
			int[] c = {mx - lx / 2, mz - lz / 2, mx - lx / 2 + lx - 1, mz - lz / 2 + lz - 1};
			if (doLado(t, c, faixa, lado, Borracharias.RECUO)) {
				r = c;
			}
		}
		if (r == null) {
			return;
		}
		double h = greide.altura(t, s);
		if (Math.abs(greide.altura(t, s + 10) - greide.altura(t, s - 10)) > 2) {
			return;
		}
		int piso = (int) Math.floor(h);
		for (int[] c : new int[][] {{(r[0] + r[2]) / 2, (r[1] + r[3]) / 2}, {r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
			if (Math.abs(greide.chaoEm(c[0], c[1]) - piso) > 3) {
				return;
			}
		}
		if (!this.longeDeTudo(povoados, r) || !CorredorDoTrilho.longe(r, this.trilhos)) {
			return;
		}
		double estado = 0.8 + 0.15 * Borracharias.dado(semente, 0, Borracharias.C_ESTADO);
		this.predios.add(new Predio(Tipo.BORRACHARIA, r[0], r[1], r[2], r[3], 1, piso, Borracharias.estilo(semente), frente, estado, semente));
	}

	/** "candidatos 40, ... postos 12": o que aconteceu com os candidatos a posto até agora, neste jogo. */
	public static String motivos() {
		StringBuilder texto = new StringBuilder();
		for (int i = 0; i < MOTIVOS.length; i++) {
			texto.append(i == 0 ? "" : ", ").append(MOTIVOS[i]).append(' ').append(CONTAGEM.get(i));
		}
		return texto.toString();
	}

	private void tentar(Povoados povoados, Greide greide, Desgaste desgaste, double s, long chave) {
		Trecho t = this.rodovia;
		CONTAGEM.incrementAndGet(0);
		if (s < 100 || s > t.comprimento() - 100 || desgaste.destruido(t, s) || desgaste.destruido(t, s - 25) || desgaste.destruido(t, s + 25)) {
			CONTAGEM.incrementAndGet(1);
			return;
		}
		long semente = Povoados.mistura(t.semente() ^ Povoados.mistura(chave * 0x9E37L + 0x9057L));
		int lado = povoados.dado(semente, 0, 601) < 0.5 ? 1 : -1;
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double nx = -dir[1] * lado;
		double nz = dir[0] * lado;
		// a fachada olha para a pista: a direção da rosa dos ventos mais perto de (-nx, -nz)
		Frente frente = Math.abs(nx) >= Math.abs(nz) ? nx > 0 ? Frente.OESTE : Frente.LESTE : nz > 0 ? Frente.NORTE : Frente.SUL;
		int[] lote = Estabelecimentos.lote(Tipo.POSTO, povoados.dado(semente, 1, 601), povoados.dado(semente, 2, 601));
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? lote[1] : lote[0];
		int lz = troca ? lote[0] : lote[1];
		int[] faixa = Povoados.indicesPerto(t, p[0] - 90, p[1] - 90, p[0] + 90, p[1] + 90, 0);
		if (faixa == null) {
			CONTAGEM.incrementAndGet(2);
			return;
		}
		// empurra o lote para fora da pista até o contorno inteiro ficar do lado certo, a RECUO ou mais
		int[] r = null;
		for (int passo = 0; passo < 16 && r == null; passo++) {
			double d = RECUO + passo + (troca ? lx : lz) / 2.0;
			int mx = (int) Math.floor(p[0] + nx * d);
			int mz = (int) Math.floor(p[1] + nz * d);
			int[] c = {mx - lx / 2, mz - lz / 2, mx - lx / 2 + lx - 1, mz - lz / 2 + lz - 1};
			if (doLado(t, c, faixa, lado)) {
				r = c;
			}
		}
		if (r == null) {
			CONTAGEM.incrementAndGet(2);
			return;
		}
		// a pista quase plana na frente do posto, e o chão perto da altura do asfalto (no meio e nos cantos)
		double h = greide.altura(t, s);
		if (Math.abs(greide.altura(t, s + 12) - greide.altura(t, s - 12)) > 3) {
			CONTAGEM.incrementAndGet(3);
			return;
		}
		int piso = (int) Math.floor(h);
		for (int[] c : new int[][] {{(r[0] + r[2]) / 2, (r[1] + r[3]) / 2}, {r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
			if (Math.abs(greide.chaoEm(c[0], c[1]) - piso) > 4) {
				CONTAGEM.incrementAndGet(4);
				return;
			}
		}
		if (!this.longeDeTudo(povoados, r) || !CorredorDoTrilho.longe(r, this.trilhos)) {
			CONTAGEM.incrementAndGet(5);
			return;
		}
		CONTAGEM.incrementAndGet(6);
		double estado = 0.35 + 0.55 * povoados.dado(semente, 3, 601);
		Estilo estilo = Estabelecimentos.estilo(Tipo.POSTO, Estilo.CONCRETO, povoados.dado(semente, 4, 601));
		this.predios.add(new Predio(Tipo.POSTO, r[0], r[1], r[2], r[3], 1, piso, estilo, frente, estado, semente));
	}

	/** Todo o contorno do lote fica do lado 'lado' da pista, a RECUO ou mais do meio dela. */
	private static boolean doLado(Trecho t, int[] r, int[] faixa, int lado) {
		return doLado(t, r, faixa, lado, RECUO);
	}

	/** O contorno do lote do lado 'lado', a 'recuo' ou mais do meio da pista (a borracharia, a 3R: mais longe que o posto). */
	private static boolean doLado(Trecho t, int[] r, int[] faixa, int lado, double recuo) {
		for (int x = r[0]; x <= r[2]; x++) {
			for (int z = r[1]; z <= r[3]; z++) {
				if (x != r[0] && x != r[2] && z != r[1] && z != r[3]) {
					continue;
				}
				Povoados.Posicao pos = Povoados.posicao(t, x + 0.5, z + 0.5, faixa[0], faixa[1]);
				if (pos == null || pos.lado() * lado < recuo) {
					return false;
				}
			}
		}
		return true;
	}

	/** Longe das outras rodovias (7,5), das vilas e metrópoles (20 além do raio), das ruínas (30 além), dos vulcões e dos outros postos. */
	private boolean longeDeTudo(Povoados povoados, int[] r) {
		int mx = (r[0] + r[2]) / 2;
		int mz = (r[1] + r[3]) / 2;
		if (povoados.proibido(mx, mz) || povoados.proibido(r[0], r[1]) || povoados.proibido(r[2], r[3])) {
			return false;
		}
		for (Predio outro : this.predios) {
			if (outro.encosta(r[0], r[1], r[2], r[3], 8)) {
				return false;
			}
		}
		for (Trecho outra : povoados.trechosPerto(r[0], r[1], r[2], r[3], 20)) {
			if (outra.a().equals(this.rodovia.a()) && outra.b().equals(this.rodovia.b())) {
				continue;
			}
			int[] faixa = Povoados.indicesPerto(outra, r[0], r[1], r[2], r[3], 20);
			if (faixa != null && !PlantaDaVila.longeDasRodovias(r, List.of(outra), List.of(faixa), 7.5)) {
				return false;
			}
		}
		for (Povoado no : povoados.nosPerto(mx, mz, 1)) {
			if (distancia(r, no.x(), no.z()) < no.raio() + 20) {
				return false;
			}
		}
		int cx = Math.floorDiv(mx, Povoados.CELULA_RUINA);
		int cz = Math.floorDiv(mz, Povoados.CELULA_RUINA);
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Povoado ruina = povoados.ruinaDaCelula(cx + i, cz + j);
				if (ruina != null && distancia(r, ruina.x(), ruina.z()) < ruina.raio() + 30) {
					return false;
				}
			}
		}
		return true;
	}

	/** A distância do ponto (x, z) até o retângulo (0 dentro). */
	private static double distancia(int[] r, int x, int z) {
		double dx = Math.max(0, Math.max(r[0] - x, x - r[2]));
		double dz = Math.max(0, Math.max(r[1] - z, z - r[3]));
		return Math.hypot(dx, dz);
	}
}
