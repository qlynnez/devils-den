package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.militar.Bases.Porte;

/**
 * OS DESENHOS DA BASE MILITAR (16/10/2026; o plano em docs/design/estudos/expansao/militares.md, 1.1; tudo proposta do agente), numa
 * Obra do núcleo inteiro (a do pacote industria): u de través (a rua da portaria em uMeio), v da portaria (v = 0) para o fundo, y = 0 a
 * camada do chão (o asfalto, o concreto, a pintura, o cascalho, o chão queimado) e y ≥ 1 o que fica de pé. O que tem, pelo porte:
 * <ul>
 * <li>em toda base: a CERCA DUPLA (dois alambrados nos mourões, a 1 e a 4 da borda, com a CONCERTINA em cima e rolos dela no chão entre
 * os dois; os rasgos), a PORTARIA (a cancela de tubo, às vezes caída, o portão de uma folha só, as duas guaritas com o holofote apagado, os
 * sacos de areia, o mastro sem bandeira), a RUA da portaria, as TORRES DE VIGIA nos cantos (às vezes caída), os ALOJAMENTOS (2 andares),
 * o PAIOL (o bunker de concreto com a porta de aço), o PÁTIO das viaturas (as vagas pintadas, os veículos militares em fila: parados,
 * avariados e destruídos, o chão queimado debaixo destes) e as CASAMATAS de sacos de areia;</li>
 * <li>no batalhão e na base aérea: o HANGAR (a garagem e a oficina: o galpão de frente aberta), o HELIPONTO (a borda amarela e o H
 * branco: só a letra do heliponto, nenhuma palavra) com o helicóptero, o refeitório e os TANQUES de combustível deitados;</li>
 * <li>na base aérea: a PISTA curta de placas de concreto (as faixas brancas da cabeceira e o eixo tracejado) e o PÁTIO das aeronaves
 * com o avião de TRANSPORTE e às vezes o caça.</li>
 * </ul>
 * O ESTRAGO: um alojamento bombardeado (a cratera no prédio, o entulho, o chão queimado; sem fogo), a torre de vigia caída, os rasgos da
 * cerca. Depois de desenhada, o suporte (nada voando). Sem água, sem fogo, sem palavra, sem insígnia (o IndustriasTest e o
 * PlantaDaBaseTest conferem os materiais).
 */
public final class DesenhosDaBase {
	/** A altura da obra (a torre de vigia, 13, o hangar e os alojamentos cabem com folga). */
	public static final int ALTURA = 24;
	/** As cercas ficam a isto da borda do núcleo (a de fora e a de dentro). */
	public static final int CERCA_DE_FORA = 1;
	public static final int CERCA_DE_DENTRO = 4;
	/** A meia largura da rua da portaria (7 de asfalto). */
	public static final int MEIA_RUA = 3;

	/** Um veículo pedido: o tipo (o nome do TipoDeCarro; "TRANSPORTE" é o avião), o meio (u, v), a frente (0 a 3), o giro a mais, o grau e o comprimento do transporte. */
	public record Veiculo(String tipo, double u, double v, int face, float giro, int grau, int transporte) {
	}

	/** Um marco do desenho (para a câmera do dev). */
	public record Marco(String nome, double u, double v, int altura) {
	}

	/** O desenho: a obra pronta, os veículos, os marcos, os retângulos das partes ({u0, v0, u1, v1} com o nome) e a descrição. */
	public record Desenho(Obra.Pronta obra, List<Veiculo> veiculos, List<Marco> marcos, List<Parte> partes, String descricao) {
	}

	/** Uma parte posta (para os testes e o dev): o nome e o retângulo local, inclusivo. */
	public record Parte(String nome, int u0, int v0, int u1, int v1) {
	}

	private DesenhosDaBase() {
	}

	private static final class Prancheta {
		final Obra o;
		final SplittableRandom r;
		final int uMeio;
		final double falta;
		final List<Veiculo> veiculos = new ArrayList<>();
		final List<Marco> marcos = new ArrayList<>();
		final List<Parte> partes = new ArrayList<>();
		final List<String> texto = new ArrayList<>();

		Prancheta(Obra o, SplittableRandom r, int uMeio, double estado) {
			this.o = o;
			this.r = r;
			this.uMeio = uMeio;
			this.falta = 1 - estado;
		}

		/** O primeiro canto (u, v) onde cabe uma parte de w × d com a margem livre em volta, dentro da cerca de dentro; ou null. */
		int[] achar(int w, int d, int margem) {
			int u0 = CERCA_DE_DENTRO + 2;
			int v0 = CERCA_DE_DENTRO + 8;
			int u1 = this.o.lu - CERCA_DE_DENTRO - 3 - w;
			int v1 = this.o.lv - CERCA_DE_DENTRO - 3 - d;
			if (u1 < u0 || v1 < v0) {
				return null;
			}
			List<int[]> lugares = new ArrayList<>();
			for (int v = v0; v <= v1; v += 3) {
				for (int u = u0; u <= u1; u += 3) {
					lugares.add(new int[] {u, v});
				}
			}
			int inicio = this.r.nextInt(lugares.size());
			for (int k = 0; k < lugares.size(); k++) {
				int[] p = lugares.get((inicio + k) % lugares.size());
				if (this.livre(p[0] - margem, p[1] - margem, p[0] + w - 1 + margem, p[1] + d - 1 + margem)) {
					return p;
				}
			}
			return null;
		}

		boolean livre(int u0, int v0, int u1, int v1) {
			if (u0 < CERCA_DE_DENTRO + 1 || v0 < CERCA_DE_DENTRO + 1 || u1 > this.o.lu - CERCA_DE_DENTRO - 2 || v1 > this.o.lv - CERCA_DE_DENTRO - 2) {
				return false;
			}
			for (int v = v0; v <= v1; v++) {
				for (int u = u0; u <= u1; u++) {
					for (int y = 0; y <= 6; y++) {
						if (this.o.em(u, y, v) != Material.NADA) {
							return false;
						}
					}
				}
			}
			return true;
		}

		void parte(String nome, int u0, int v0, int w, int d) {
			this.partes.add(new Parte(nome, u0, v0, u0 + w - 1, v0 + d - 1));
		}
	}

	/**
	 * O desenho da base do porte, num núcleo de lu (de través) × lv (da portaria para o fundo), com a rua da portaria em uMeio, pela
	 * semente e pelo estado (de 0 a 1, o que sobrou).
	 */
	public static Desenho desenhar(Porte porte, int lu, int lv, int uMeio, long semente, double estado) {
		Obra o = new Obra(lu, ALTURA, lv, semente);
		Prancheta p = new Prancheta(o, new SplittableRandom(semente), uMeio, estado);
		SplittableRandom r = p.r;
		// a rua da portaria (de ponta a ponta, menos o fundo) e o pátio da frente
		int fimDaRua = lv - CERCA_DE_DENTRO - 6;
		for (int v = 0; v <= fimDaRua; v++) {
			for (int u = uMeio - MEIA_RUA; u <= uMeio + MEIA_RUA; u++) {
				boolean faixa = u == uMeio && v % 6 < 3 && v > CERCA_DE_DENTRO + 4;
				o.por(u, 0, v, faixa ? Material.PINTURA_AMARELA : Material.ASFALTO);
			}
		}
		p.marcos.add(new Marco("inteira", lu / 2.0, lv / 2.0, 0));
		cercas(p);
		portaria(p);
		// as torres de vigia nos cantos de dentro (as do fundo primeiro)
		int torres = switch (porte) {
			case POSTO -> 1;
			case BATALHAO -> 2;
			case BASE_AEREA -> 2 + r.nextInt(2);
		};
		// os cantos do fundo; na base aérea, os do lado −u (o +u é da pista) e o meio dele
		int[][] cantos = porte == Porte.BASE_AEREA
				? new int[][] {{CERCA_DE_DENTRO + 2, lv - CERCA_DE_DENTRO - 7}, {CERCA_DE_DENTRO + 2, CERCA_DE_DENTRO + 8}, {CERCA_DE_DENTRO + 2, lv / 2}}
				: new int[][] {{CERCA_DE_DENTRO + 2, lv - CERCA_DE_DENTRO - 7}, {lu - CERCA_DE_DENTRO - 7, lv - CERCA_DE_DENTRO - 7}};
		int caidas = 0;
		for (int i = 0; i < torres; i++) {
			int[] c = cantos[i];
			boolean caida = r.nextDouble() < 0.12 + 0.3 * p.falta;
			torre(p, c[0], c[1], caida);
			caidas += caida ? 1 : 0;
		}
		// a base aérea: a pista e o pátio das aeronaves primeiro (fixos), do lado +u
		if (porte == Porte.BASE_AEREA) {
			pista(p);
		}
		// o pátio das viaturas primeiro (o maior e o que a base mais precisa), depois as partes, das grandes para as pequenas
		int[] vagas = switch (porte) {
			case POSTO -> new int[] {5, 1};
			case BATALHAO -> new int[] {7, 2};
			case BASE_AEREA -> new int[] {6, 2};
		};
		patio(p, vagas[0], vagas[1]);
		if (porte != Porte.POSTO) {
			int hangares = porte == Porte.BASE_AEREA ? 1 + r.nextInt(2) : 1;
			for (int i = 0; i < hangares; i++) {
				hangar(p, porte);
			}
			int helipontos = porte == Porte.BASE_AEREA ? 2 + r.nextInt(2) : 1 + r.nextInt(2);
			for (int i = 0; i < helipontos; i++) {
				heliponto(p, i);
			}
		}
		int alojamentos = switch (porte) {
			case POSTO -> 1 + r.nextInt(2);
			case BATALHAO -> 2 + r.nextInt(3);
			case BASE_AEREA -> 3 + r.nextInt(3);
		};
		List<Parte> predios = new ArrayList<>();
		for (int i = 0; i < alojamentos; i++) {
			Parte a = predio(p, "alojamento", 18 + 2 * r.nextInt(3), 9, 2, Material.REBOCO);
			if (a != null) {
				predios.add(a);
			}
		}
		if (porte != Porte.POSTO) {
			Parte refeitorio = predio(p, "refeitorio", 16, 12, 2, Material.TIJOLO);
			if (refeitorio != null) {
				predios.add(refeitorio);
			}
			int tanques = porte == Porte.BASE_AEREA ? 3 : 2;
			tanques(p, tanques);
		}
		paiol(p);
		int casamatas = switch (porte) {
			case POSTO -> 2;
			case BATALHAO -> 3;
			case BASE_AEREA -> 4;
		};
		for (int i = 0; i < casamatas; i++) {
			casamata(p);
		}
		// o ESTRAGO: um alojamento bombardeado (em 45% das bases, mais no estado ruim)
		boolean bombardeado = !predios.isEmpty() && r.nextDouble() < 0.3 + 0.3 * p.falta;
		if (bombardeado) {
			Parte alvo = predios.get(r.nextInt(predios.size()));
			int cu = r.nextBoolean() ? alvo.u0() + 2 : alvo.u1() - 2;
			int cv = (alvo.v0() + alvo.v1()) / 2;
			cratera(p, cu, 6, cv, 5 + r.nextInt(3));
			p.marcos.add(new Marco("bombardeado", cu + 0.5, cv + 0.5, 4));
		}
		int tiradas = o.suporte();
		String descricao = String.format(Locale.ROOT, "%s: %s; %d torre(s)%s%s; estado %.2f (%d soltas tiradas)", porte.name().toLowerCase(Locale.ROOT),
				String.join(", ", p.texto), torres, caidas > 0 ? ", " + caidas + " caída(s)" : "", bombardeado ? ", um prédio bombardeado" : "",
				estado, tiradas);
		return new Desenho(o.compactar(), List.copyOf(p.veiculos), List.copyOf(p.marcos), List.copyOf(p.partes), descricao);
	}

	// ================================================================================================ a cerca e a portaria
	/**
	 * A CERCA DUPLA: o alambrado de 2 de altura nos mourões (o tubo de pé a cada 4) com a concertina em cima, a 1 e a 4 da borda, aberta
	 * na rua da portaria; os rolos de concertina no chão entre as duas; os RASGOS pelo dado da coluna (o pano que falta, às vezes o
	 * mourão junto).
	 */
	static void cercas(Prancheta p) {
		Obra o = p.o;
		for (int k : new int[] {CERCA_DE_FORA, CERCA_DE_DENTRO}) {
			int u0 = k;
			int v0 = k;
			int u1 = o.lu - 1 - k;
			int v1 = o.lv - 1 - k;
			for (int u = u0; u <= u1; u++) {
				for (int v : new int[] {v0, v1}) {
					boolean portao = v == v0 && Math.abs(u - p.uMeio) <= MEIA_RUA + 1;
					if (!portao) {
						alambrado(p, u, v, 0, (u - u0) % 4 == 0 || u == u1);
					}
				}
			}
			for (int v = v0 + 1; v < v1; v++) {
				for (int u : new int[] {u0, u1}) {
					alambrado(p, u, v, 2, (v - v0) % 4 == 0);
				}
			}
		}
		// os rolos no chão entre as cercas (na faixa de 2 entre elas)
		for (int u = CERCA_DE_FORA + 1; u < o.lu - CERCA_DE_FORA - 1; u++) {
			for (int v : new int[] {CERCA_DE_FORA + 1 + (u % 2), o.lv - CERCA_DE_FORA - 2 - (u % 2)}) {
				boolean naRua = Math.abs(u - p.uMeio) <= MEIA_RUA + 1 && v < CERCA_DE_DENTRO;
				if (!naRua && o.dado(u / 3, 0, v, 40) < 0.55) {
					o.porSeVazio(u, 1, v, Material.CONCERTINA, 0);
				}
			}
		}
		for (int v = CERCA_DE_FORA + 1; v < o.lv - CERCA_DE_FORA - 1; v++) {
			for (int u : new int[] {CERCA_DE_FORA + 1 + (v % 2), o.lu - CERCA_DE_FORA - 2 - (v % 2)}) {
				if (o.dado(u, 0, v / 3, 41) < 0.55) {
					o.porSeVazio(u, 1, v, Material.CONCERTINA, 2);
				}
			}
		}
	}

	/** Uma coluna do alambrado: o mourão ou o pano (o painel ao longo de 'eixo'), a concertina em cima; o rasgo pelo dado. */
	private static void alambrado(Prancheta p, int u, int v, int eixo, boolean mourao) {
		Obra o = p.o;
		double rasgo = o.dado(u / 3, 1, v / 3, 42);
		if (rasgo < 0.06 + 0.12 * p.falta) {
			// o rasgo: o pano no chão às vezes (deitado, a grade) e a concertina caída
			if (o.dado(u, 1, v, 43) < 0.4) {
				o.porSeVazio(u, 1, v, Material.CONCERTINA, eixo);
			}
			return;
		}
		for (int y = 1; y <= 2; y++) {
			if (mourao) {
				o.por(u, y, v, Material.TUBO, 1);
			} else {
				o.por(u, y, v, Material.ALAMBRADO, eixo);
			}
		}
		if (o.dado(u, 3, v, 44) < 0.85) {
			o.por(u, 3, v, mourao ? Material.TUBO : Material.CONCERTINA, mourao ? 1 : eixo);
		}
	}

	/**
	 * A PORTARIA: a cancela de tubo na cerca de fora (às vezes caída), o portão de uma folha na de dentro (a outra no chão ou sumida), as
	 * duas guaritas com o holofote apagado no teto, as barreiras de sacos de areia dos dois lados da rua e o mastro sem bandeira.
	 */
	static void portaria(Prancheta p) {
		Obra o = p.o;
		SplittableRandom r = p.r;
		int m = p.uMeio;
		int pe = m - MEIA_RUA - 1;
		o.por(pe, 1, CERCA_DE_FORA, Material.TUBO, 1);
		o.por(pe, 2, CERCA_DE_FORA, Material.TUBO, 1);
		boolean caida = r.nextDouble() < 0.25 + 0.4 * p.falta;
		for (int k = 1; k <= 2 * MEIA_RUA + 1; k++) {
			if (caida) {
				o.porSeVazio(pe + k, 1, CERCA_DE_FORA + 1, Material.TUBO, 0);
			} else {
				o.por(pe + k, 2, CERCA_DE_FORA, Material.TUBO, 0);
			}
		}
		// o portão de dentro: uma folha fechada até o meio; a outra no chão (deitada) ou sumida
		for (int u = m - MEIA_RUA - 1; u <= m; u++) {
			o.por(u, 1, CERCA_DE_DENTRO, Material.PORTAO, 0);
			o.por(u, 2, CERCA_DE_DENTRO, Material.PORTAO, 0);
		}
		// as guaritas de 4 × 4 logo depois da cerca de dentro, dos dois lados da rua
		for (int lado : new int[] {-1, 1}) {
			int gu = lado < 0 ? m - MEIA_RUA - 6 : m + MEIA_RUA + 3;
			int gv = CERCA_DE_DENTRO + 2;
			Desenhos.predioSimples(o, gu, gv, 4, 4, 1, Material.CONCRETO, p.falta * 0.5, r);
			o.por(gu + (lado < 0 ? 3 : 0), 5, gv, Material.HOLOFOTE, 0);
			// os sacos de areia na frente da guarita, de frente para a portaria
			for (int u = gu; u <= gu + 3; u++) {
				o.porSeVazio(u, 1, gv - 1, Material.SACOS_DE_AREIA, 0);
			}
		}
		// as barreiras de sacos de areia em chicana na rua, logo depois das guaritas
		int sv = CERCA_DE_DENTRO + 9;
		for (int u = m - MEIA_RUA; u <= m; u++) {
			o.por(u, 1, sv, Material.SACOS_DE_AREIA, 0);
		}
		for (int u = m; u <= m + MEIA_RUA; u++) {
			o.por(u, 1, sv + 4, Material.SACOS_DE_AREIA, 0);
		}
		// o mastro (sem bandeira: a regra dos símbolos)
		int mu = m + MEIA_RUA + 9;
		for (int y = 1; y <= 9; y++) {
			o.por(mu, y, CERCA_DE_DENTRO + 3, Material.TUBO, 1);
		}
		o.por(mu, 0, CERCA_DE_DENTRO + 3, Material.CONCRETO);
		p.marcos.add(new Marco("portaria", m + 0.5, CERCA_DE_DENTRO + 1, 2));
		p.texto.add("a portaria (a cancela" + (caida ? " caída" : "") + ", as guaritas, os sacos de areia)");
	}

	// ================================================================================================ as partes
	/**
	 * A TORRE DE VIGIA de 4 × 4 em (u0, v0): as quatro pernas de viga, a treliça no meio, o piso de grade a 9, a cabine de tábuas com o
	 * teto de chapa, o holofote e a escada de mão no poste da frente. CAÍDA: deitada ao longo de u (as pernas no chão, o teto e a cabine
	 * espalhados na ponta).
	 */
	static void torre(Prancheta p, int u0, int v0, boolean caida) {
		Obra o = p.o;
		if (caida) {
			int dir = u0 > o.lu / 2 ? -1 : 1;
			for (int k = 0; k < 11; k++) {
				int u = u0 + 1 + dir * k;
				o.porSeVazio(u, 1, v0, Material.VIGA, 0);
				o.porSeVazio(u, 1, v0 + 3, Material.VIGA, 0);
			}
			int ponta = u0 + 1 + dir * 11;
			for (int b = 0; b <= 3; b++) {
				o.porSeVazio(ponta, 1, v0 + b, Material.CHAPA, 0);
				o.porSeVazio(ponta + dir, 1, v0 + b, p.o.dado(ponta, 1, v0 + b, 45) < 0.5 ? Material.TABUAS : Material.ENTULHO, 0);
			}
			for (int a = 0; a <= 3; a++) {
				for (int b = 0; b <= 3; b++) {
					o.por(u0 + a, 0, v0 + b, Material.CONCRETO_RACHADO);
				}
			}
			p.parte("torre", Math.min(u0, ponta + dir), v0, 13, 4);
			p.marcos.add(new Marco("torre", u0 + 2, v0 + 2, 1));
			return;
		}
		for (int a : new int[] {0, 3}) {
			for (int b : new int[] {0, 3}) {
				o.por(u0 + a, 0, v0 + b, Material.CONCRETO);
				for (int y = 1; y <= 8; y++) {
					o.por(u0 + a, y, v0 + b, Material.VIGA, 1);
				}
			}
		}
		for (int k = 1; k <= 2; k++) {
			o.por(u0 + k, 4, v0, Material.TRELICA_CRUZ, 0);
			o.por(u0 + k, 4, v0 + 3, Material.TRELICA_CRUZ, 0);
			o.por(u0, 4, v0 + k, Material.TRELICA_CRUZ, 2);
			o.por(u0 + 3, 4, v0 + k, Material.TRELICA_CRUZ, 2);
		}
		for (int a = 0; a <= 3; a++) {
			for (int b = 0; b <= 3; b++) {
				o.por(u0 + a, 9, v0 + b, Material.GRADE_DE_PISO);
			}
		}
		for (int a = 0; a <= 3; a++) {
			for (int b = 0; b <= 3; b++) {
				boolean borda = a == 0 || a == 3 || b == 0 || b == 3;
				boolean canto = (a == 0 || a == 3) && (b == 0 || b == 3);
				if (canto) {
					o.por(u0 + a, 10, v0 + b, Material.VIGA, 1);
					o.por(u0 + a, 11, v0 + b, Material.VIGA, 1);
				} else if (borda && o.dado(u0 + a, 10, v0 + b, 46) > 0.2 * p.falta) {
					o.por(u0 + a, 10, v0 + b, Material.TABUAS);
				}
				if (o.dado(u0 + a, 12, v0 + b, 47) > 0.35 * p.falta) {
					o.por(u0 + a, 12, v0 + b, Material.CHAPA);
				}
			}
		}
		o.por(u0 + 1, 11, v0, Material.HOLOFOTE, 0);
		// a escada de mão: o poste do meio da frente e a escada na frente dele
		for (int y = 1; y <= 8; y++) {
			o.por(u0 + 1, y, v0, Material.VIGA, 1);
			o.por(u0 + 1, y, v0 - 1, Material.ESCADA_DE_MAO, 0);
		}
		p.parte("torre", u0, v0 - 1, 4, 5);
		p.marcos.add(new Marco("torre", u0 + 2, v0 + 2, 10));
	}

	/**
	 * A PISTA da base aérea, do lado +u: as placas de concreto (18 de largura), as faixas brancas da cabeceira nas duas pontas, o eixo
	 * tracejado; ao lado, o PÁTIO das aeronaves (o asfalto com a faixa amarela de guia), com o avião de transporte e às vezes o caça.
	 */
	static void pista(Prancheta p) {
		Obra o = p.o;
		SplittableRandom r = p.r;
		int u1 = o.lu - CERCA_DE_DENTRO - 4;
		int u0 = u1 - 17;
		int v0 = CERCA_DE_DENTRO + 16;
		int v1 = o.lv - CERCA_DE_DENTRO - 5;
		int meio = (u0 + u1) / 2;
		for (int v = v0; v <= v1; v++) {
			for (int u = u0; u <= u1; u++) {
				boolean cabeceira = (v - v0 < 5 || v1 - v < 5) && (u - u0) % 3 == 1 && u > u0 + 1 && u < u1 - 1;
				boolean eixo = (u == meio || u == meio + 1) && (v - v0) % 10 < 5 && v - v0 > 8 && v1 - v > 8;
				boolean borda = u == u0 || u == u1;
				boolean rachada = o.dado(u / 2, 0, v / 2, 48) < 0.08 + 0.15 * p.falta;
				Material m = cabeceira || eixo || borda ? Material.PINTURA_BRANCA : rachada ? Material.CONCRETO_RACHADO : Material.PLACA_DE_CONCRETO;
				o.por(u, 0, v, m);
			}
		}
		p.parte("pista", u0, v0, u1 - u0 + 1, v1 - v0 + 1);
		p.marcos.add(new Marco("pista", meio + 1, (v0 + v1) / 2.0, 0));
		// o pátio das aeronaves, do lado de dentro da pista, no meio do comprimento
		int pu1 = u0 - 2;
		int pu0 = pu1 - 35;
		int pv0 = (v0 + v1) / 2 - 22;
		int pv1 = pv0 + 43;
		for (int v = pv0; v <= pv1; v++) {
			for (int u = pu0; u <= pu1; u++) {
				boolean guia = v == (pv0 + pv1) / 2 && u % 4 < 2;
				o.por(u, 0, v, guia ? Material.PINTURA_AMARELA : Material.ASFALTO);
			}
		}
		// a ligação do pátio com a pista
		for (int u = pu1 + 1; u < u0; u++) {
			for (int v = pv0 + 10; v <= pv1 - 10; v++) {
				o.por(u, 0, v, Material.ASFALTO);
			}
		}
		p.parte("patio_das_aeronaves", pu0, pv0, pu1 - pu0 + 1, pv1 - pv0 + 1);
		// o transporte parado no pátio, de frente para a pista (o nariz para +u), e às vezes o caça na cabeceira
		int comprimento = r.nextDouble() < 0.5 ? 2 : 1;
		int grau = r.nextDouble() < 0.4 + 0.3 * p.falta ? 1 : 0;
		p.veiculos.add(new Veiculo("TRANSPORTE", (pu0 + pu1 + 1) / 2.0, (pv0 + pv1 + 1) / 2.0, 1, (float) (r.nextDouble() * 10 - 5), grau, comprimento));
		p.marcos.add(new Marco("transporte", (pu0 + pu1 + 1) / 2.0, (pv0 + pv1 + 1) / 2.0, 4));
		if (r.nextDouble() < 0.6) {
			p.veiculos.add(new Veiculo("CACA", meio + 1, v1 - 14, 2, (float) (r.nextDouble() * 16 - 8), grauSorteado(r, p.falta), 0));
			p.marcos.add(new Marco("caca", meio + 1, v1 - 14, 2));
		}
		p.texto.add("a pista de " + (v1 - v0 + 1) + " com o transporte " + (comprimento == 2 ? "longo" : "curto"));
	}

	/** O grau do veículo: o parado 55%, o avariado 30% e o destruído 15% (mais no estado ruim). */
	static int grauSorteado(SplittableRandom r, double falta) {
		double u = r.nextDouble();
		double destruido = 0.1 + 0.15 * falta;
		double avariado = 0.25 + 0.15 * falta;
		return u < destruido ? 2 : u < destruido + avariado ? 1 : 0;
	}

	/** O HANGAR (a garagem e a oficina): o galpão de frente aberta com o pátio de asfalto na frente e um veículo nele às vezes. */
	static void hangar(Prancheta p, Porte porte) {
		int w = porte == Porte.BASE_AEREA ? 30 : 26;
		int d = porte == Porte.BASE_AEREA ? 26 : 22;
		int[] at = p.achar(w, d + 8, 2);
		if (at == null) {
			return;
		}
		Obra o = p.o;
		int u0 = at[0];
		int v0 = at[1] + 8;
		Desenhos.galpaoSimples(o, u0, v0, w, d, 8, Material.CHAPA, p.r, 1 - p.falta);
		// a frente toda aberta (o vão do hangar)
		for (int u = u0 + 1; u < u0 + w - 1; u++) {
			for (int y = 1; y <= 7; y++) {
				o.tirar(u, y, v0);
			}
		}
		for (int u = u0; u < u0 + w; u++) {
			for (int v = at[1]; v < v0; v++) {
				o.por(u, 0, v, Material.ASFALTO);
			}
		}
		p.parte("hangar", u0, at[1], w, d + 8);
		p.marcos.add(new Marco("hangar", u0 + w / 2.0, v0 + d / 2.0, 4));
		String[] tipos = porte == Porte.BASE_AEREA && p.r.nextDouble() < 0.5 ? new String[] {"HELICOPTERO"} : new String[] {"CAMINHAO_MILITAR", "BLINDADO", "JIPE"};
		String t = tipos[p.r.nextInt(tipos.length)];
		p.veiculos.add(new Veiculo(t, u0 + w / 2.0, v0 + d / 2.0, 0, (float) (p.r.nextDouble() * 10 - 5), grauSorteado(p.r, p.falta), 0));
		if (p.r.nextDouble() < 0.5) {
			p.veiculos.add(new Veiculo("JIPE", u0 + 4.5, at[1] + 4, 0, (float) (p.r.nextDouble() * 30 - 15), grauSorteado(p.r, p.falta), 0));
		}
		p.texto.add("o hangar de " + w + " x " + d);
	}

	/**
	 * O HELIPONTO de 17 × 17: o concreto, a borda amarela, o H branco (a letra do heliponto, como o do hospital; nenhuma palavra) e o anel
	 * de cascalho em volta (a folga do rotor); o helicóptero em cima (inteiro, avariado ou tombado) em 75%.
	 */
	static void heliponto(Prancheta p, int i) {
		int lado = 17;
		int[] at = p.achar(lado + 4, lado + 4, 1);
		if (at == null) {
			return;
		}
		Obra o = p.o;
		int u0 = at[0] + 2;
		int v0 = at[1] + 2;
		for (int a = -2; a < lado + 2; a++) {
			for (int b = -2; b < lado + 2; b++) {
				o.por(u0 + a, 0, v0 + b, Material.CASCALHO);
			}
		}
		for (int a = 0; a < lado; a++) {
			for (int b = 0; b < lado; b++) {
				boolean borda = a == 0 || b == 0 || a == lado - 1 || b == lado - 1;
				boolean h = (a == 5 || a == 11) && b >= 4 && b <= 12 || a > 5 && a < 11 && b == 8;
				o.por(u0 + a, 0, v0 + b, borda ? Material.PINTURA_AMARELA : h ? Material.PINTURA_BRANCA
						: o.dado(a, 0, b, 49) < 0.1 + 0.2 * p.falta ? Material.CONCRETO_RACHADO : Material.CONCRETO);
			}
		}
		p.parte("heliponto", at[0], at[1], lado + 4, lado + 4);
		p.marcos.add(new Marco("heliponto", u0 + lado / 2.0, v0 + lado / 2.0, 2));
		if (p.r.nextDouble() < 0.75) {
			p.veiculos.add(new Veiculo("HELICOPTERO", u0 + lado / 2.0, v0 + lado / 2.0, p.r.nextInt(4), (float) (p.r.nextDouble() * 30 - 15),
					grauSorteado(p.r, p.falta), 0));
		}
		p.texto.add("o heliponto " + (i + 1));
	}

	/**
	 * O PÁTIO DAS VIATURAS: o asfalto com as vagas pintadas (as linhas amarelas), 'porFila' vagas de 5 ao longo da rua em 'filas' filas de
	 * 11 de través; os veículos militares (o jipe, o caminhão, o blindado) atravessados para a rua, 25% das vagas vazias; o chão queimado
	 * debaixo do destruído.
	 */
	static void patio(Prancheta p, int porFila, int filas) {
		int w = filas * 11 + 2;
		int d = porFila * 5 + 2;
		int[] at = p.achar(w, d, 2);
		if (at == null) {
			return;
		}
		Obra o = p.o;
		int u0 = at[0];
		int v0 = at[1];
		for (int u = u0; u < u0 + w; u++) {
			for (int v = v0; v < v0 + d; v++) {
				boolean linha = (v - v0 - 1) % 5 == 0 && (u - u0 - 1) % 11 != 0 && (u - u0 - 1) % 11 < 9;
				o.por(u, 0, v, linha ? Material.PINTURA_AMARELA : o.dado(u / 3, 0, v / 3, 50) < 0.15 ? Material.CASCALHO : Material.ASFALTO);
			}
		}
		String[] tipos = {"JIPE", "JIPE", "CAMINHAO_MILITAR", "CAMINHAO_MILITAR", "BLINDADO", "JIPE", "CAMINHAO_MILITAR"};
		int postos = 0;
		for (int f = 0; f < filas; f++) {
			for (int k = 0; k < porFila; k++) {
				if (p.r.nextDouble() < 0.25) {
					continue;
				}
				String t = tipos[p.r.nextInt(tipos.length)];
				int grau = grauSorteado(p.r, p.falta);
				double cu = u0 + 1 + 11 * f + 5.5;
				double cv = v0 + 1 + 5 * k + 2.5;
				float giro = (float) (grau == 2 ? p.r.nextDouble() * 40 - 20 : p.r.nextDouble() * 6 - 3);
				p.veiculos.add(new Veiculo(t, cu, cv, (cu < p.uMeio) == (f % 2 == 0) ? 1 : 3, giro, grau, 0));
				postos++;
				if (grau == 2) {
					for (int a = -3; a <= 3; a++) {
						for (int b = -1; b <= 1; b++) {
							if (o.dado((int) cu + a, 0, (int) cv + b, 51) < 0.7) {
								o.por((int) cu + a, 0, (int) cv + b, Material.CHAO_QUEIMADO);
							}
						}
					}
				}
			}
		}
		p.parte("patio", u0, v0, w, d);
		p.marcos.add(new Marco("patio", u0 + w / 2.0, v0 + d / 2.0, 1));
		p.texto.add("o pátio com " + postos + " viaturas");
	}

	/** Um prédio simples (o alojamento, o refeitório) num lugar livre: devolve a parte (null se não coube). */
	static Parte predio(Prancheta p, String nome, int w, int d, int andares, Material parede) {
		int[] at = p.achar(w, d + 2, 2);
		if (at == null) {
			return null;
		}
		Desenhos.predioSimples(p.o, at[0], at[1] + 2, w, d, andares, parede, p.falta, p.r);
		// a calçada de concreto na frente
		for (int u = at[0]; u < at[0] + w; u++) {
			for (int v = at[1]; v < at[1] + 2; v++) {
				p.o.por(u, 0, v, Material.CONCRETO_RACHADO);
			}
		}
		Parte parte = new Parte(nome, at[0], at[1], at[0] + w - 1, at[1] + d + 1);
		p.partes.add(parte);
		p.marcos.add(new Marco(nome, at[0] + w / 2.0, at[1] + 2 + d / 2.0, 4 * andares));
		p.texto.add("o " + nome + " de " + andares + " andares");
		return parte;
	}

	/** O PAIOL: o bunker de concreto de 9 × 7 (as paredes grossas, o teto, a porta de aço de 2), com os sacos de areia nos cantos da frente e a terra nos lados. */
	static void paiol(Prancheta p) {
		int w = 9;
		int d = 7;
		int[] at = p.achar(w + 2, d + 3, 2);
		if (at == null) {
			return;
		}
		Obra o = p.o;
		int u0 = at[0] + 1;
		int v0 = at[1] + 2;
		o.caixa(u0, 0, v0, u0 + w - 1, 0, v0 + d - 1, Material.CONCRETO);
		o.paredes(u0, 1, v0, u0 + w - 1, 3, v0 + d - 1, Material.CONCRETO);
		o.caixa(u0, 4, v0, u0 + w - 1, 4, v0 + d - 1, Material.CONCRETO);
		int pu = u0 + w / 2;
		for (int y = 1; y <= 2; y++) {
			o.por(pu, y, v0, Material.PORTAO, 0);
			o.por(pu - 1, y, v0, Material.PORTAO, 0);
		}
		// a terra dos lados e do fundo (meio enterrado: o entulho em rampa) e os sacos de areia nos cantos da frente
		for (int v = v0; v < v0 + d; v++) {
			o.porSeVazio(u0 - 1, 1, v, Material.ENTULHO, 0);
			o.porSeVazio(u0 + w, 1, v, Material.ENTULHO, 0);
		}
		for (int u = u0; u < u0 + w; u++) {
			o.porSeVazio(u, 1, v0 + d, Material.ENTULHO, 0);
		}
		for (int k = 0; k < 3; k++) {
			o.porSeVazio(u0 + k, 1, v0 - 2, Material.SACOS_DE_AREIA, 0);
			o.porSeVazio(u0 + w - 1 - k, 1, v0 - 2, Material.SACOS_DE_AREIA, 0);
		}
		p.parte("paiol", at[0], at[1], w + 2, d + 3);
		p.marcos.add(new Marco("paiol", u0 + w / 2.0, v0 + d / 2.0, 3));
		p.texto.add("o paiol");
	}

	/** Os TANQUES de combustível deitados nos berços de concreto (vazios), lado a lado, com os tambores perto. */
	static void tanques(Prancheta p, int n) {
		int w = 11;
		int d = 6 * n;
		int[] at = p.achar(w, d, 2);
		if (at == null) {
			return;
		}
		Obra o = p.o;
		for (int i = 0; i < n; i++) {
			int cv = at[1] + 2 + 6 * i;
			for (int b = -2; b <= 2; b++) {
				o.por(at[0] + 1, 1, cv + b, Material.CONCRETO);
				o.por(at[0] + 9, 1, cv + b, Material.CONCRETO);
			}
			o.cilindroEmU(at[0], at[0] + 10, 4, cv, 2, Material.CHAPA);
		}
		Desenhos.tambores(o, at[0] + 2, at[1] + d, 4, p.r);
		p.parte("tanques", at[0], at[1], w, d);
		p.marcos.add(new Marco("tanques", at[0] + w / 2.0, at[1] + d / 2.0, 3));
		p.texto.add(n + " tanques de combustível");
	}

	/** A CASAMATA de sacos de areia: o U de 5 × 4 com 2 fiadas (a frente para a portaria) e às vezes o holofote no canto. */
	static void casamata(Prancheta p) {
		int[] at = p.achar(5, 4, 2);
		if (at == null) {
			return;
		}
		Obra o = p.o;
		int u0 = at[0];
		int v0 = at[1];
		for (int y = 1; y <= 2; y++) {
			for (int u = u0; u < u0 + 5; u++) {
				o.por(u, y, v0, Material.SACOS_DE_AREIA, 0);
			}
			for (int v = v0 + 1; v < v0 + 3; v++) {
				o.por(u0, y, v, Material.SACOS_DE_AREIA, 1);
				o.por(u0 + 4, y, v, Material.SACOS_DE_AREIA, 1);
			}
		}
		if (p.r.nextDouble() < 0.4) {
			o.por(u0 + 4, 3, v0, Material.HOLOFOTE, 0);
		}
		p.parte("casamata", u0, v0, 5, 4);
		p.marcos.add(new Marco("casamata", u0 + 2.5, v0 + 2, 2));
	}

	/**
	 * A CRATERA da bomba no meio de (cu, cy, cv), de raio R: tira o que estava na esfera (o prédio aberto), o chão queimado no fundo (só
	 * a camada do chão, sem fogo) e o entulho espalhado em volta.
	 */
	static void cratera(Prancheta p, int cu, int cy, int cv, int raio) {
		Obra o = p.o;
		for (int du = -raio; du <= raio; du++) {
			for (int dv = -raio; dv <= raio; dv++) {
				for (int dy = -raio; dy <= raio; dy++) {
					int y = cy + dy;
					if (y >= 1 && du * du + dv * dv + dy * dy <= raio * raio + o.dado(cu + du, y, cv + dv, 52) * raio) {
						o.tirar(cu + du, y, cv + dv);
					}
				}
				double d = Math.hypot(du, dv);
				if (d <= raio * 0.9 && o.dado(cu + du, 0, cv + dv, 53) < 0.8) {
					o.por(cu + du, 0, cv + dv, Material.CHAO_QUEIMADO);
				}
				boolean naRua = o.em(cu + du, 0, cv + dv) == Material.ASFALTO || o.em(cu + du, 0, cv + dv) == Material.PINTURA_AMARELA;
				if (!naRua && d > raio * 0.5 && d <= raio + 2 && o.dado(cu + du, 1, cv + dv, 54) < 0.35) {
					o.porSeVazio(cu + du, 1, cv + dv, o.dado(cu + du, 2, cv + dv, 55) < 0.5 ? Material.ENTULHO : Material.LAJE_ENTULHO, 0);
				}
			}
		}
	}
}
