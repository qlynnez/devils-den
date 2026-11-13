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
 * <li>na base aérea (refeita em 16/10/2026, a ressalva do dono: "uma base militar das forças aéreas, onde a presença de tais veículos
 * seria mais marcante"): o AERÓDROMO do lado +u da rua (aerodromo): a PISTA de ~210 de placas de concreto, a pista de taxiamento, a LINHA
 * DE VOO com os CAÇAS EM FILA (alguns destruídos) e os HELICÓPTEROS no pátio, os HANGARES DOS CAÇAS de chapa em arco abertos para ela
 * com o caça dentro, a TORRE DE CONTROLE pequena e o PÁTIO DO TRANSPORTE com o avião; às vezes o caça na cabeceira;</li>
 * <li>em toda base, desde 16/10/2026 (a ressalva do dono das tendas): o ACAMPAMENTO dos soldados (Acampamento: as barracas de lona, o
 * ninho de metralhadora vazio, a mesa, as caixas, os galões, o varal, o lixo), depois de tudo (os sorteios de antes não mudam).</li>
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
			return this.achar(w, d, margem, this.r, false);
		}

		/**
		 * O mesmo, com o começo pelo sorteio 'q' (a frente 2B: o sorteio próprio, o de antes não anda) e longe também do RETÂNGULO de cada parte
		 * já posta (o acampamento tem células vazias na beira: a parte nova não encosta nele).
		 */
		int[] achar(int w, int d, int margem, SplittableRandom q) {
			return this.achar(w, d, margem, q, true);
		}

		private int[] achar(int w, int d, int margem, SplittableRandom q, boolean longeDasPartes) {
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
			int inicio = q.nextInt(lugares.size());
			for (int k = 0; k < lugares.size(); k++) {
				int[] p = lugares.get((inicio + k) % lugares.size());
				if (this.livre(p[0] - margem, p[1] - margem, p[0] + w - 1 + margem, p[1] + d - 1 + margem)
						&& (!longeDasPartes || this.longeDasPartes(p[0] - margem, p[1] - margem, p[0] + w - 1 + margem, p[1] + d - 1 + margem))) {
					return p;
				}
			}
			return null;
		}

		/** O retângulo não encosta no de nenhuma parte já posta? */
		boolean longeDasPartes(int u0, int v0, int u1, int v1) {
			for (Parte q : this.partes) {
				if (q.u0() <= u1 && u0 <= q.u1() && q.v0() <= v1 && v0 <= q.v1()) {
					return false;
				}
			}
			return true;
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
		// a base aérea: o aeródromo inteiro primeiro (fixo), do lado +u da rua (16/10/2026: a pista maior, a pista de taxiamento, a linha
		// de voo com os caças em fila, os hangares com o caça dentro, a torre de controle, os helicópteros e o pátio do transporte)
		if (porte == Porte.BASE_AEREA) {
			aerodromo(p);
		}
		// o pátio das viaturas primeiro (o maior e o que a base mais precisa), depois as partes, das grandes para as pequenas
		int[] vagas = switch (porte) {
			case POSTO -> new int[] {5, 1};
			case BATALHAO -> new int[] {7, 2};
			case BASE_AEREA -> new int[] {6, 2};
		};
		patio(p, vagas[0], vagas[1]);
		if (porte != Porte.POSTO) {
			// na base aérea, a garagem das viaturas (os caças têm os hangares do aeródromo)
			int hangares = 1;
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
		// o ACAMPAMENTO dos soldados (16/10/2026, depois de tudo: os sorteios de antes não mudam): as barracas de lona, o ninho de
		// metralhadora vazio, a mesa, as caixas, os galões, o varal e o lixo, num lugar livre, de frente para a portaria
		int acampamentos = switch (porte) {
			case POSTO -> 1;
			case BATALHAO -> 1 + r.nextInt(2);
			case BASE_AEREA -> 2;
		};
		int cor = r.nextDouble() < 0.6 ? 0 : 1;
		int feitos = 0;
		for (int i = 0; i < acampamentos; i++) {
			// o de duas barracas; sem lugar para ele (o batalhão é apertado), o de uma
			int la = Acampamento.COM_DUAS;
			int[] at = p.achar(la, Acampamento.FUNDO, 2);
			if (at == null) {
				la = Acampamento.COM_UMA;
				at = p.achar(la, Acampamento.FUNDO, 2);
			}
			if (at == null) {
				continue;
			}
			Campanha.Feito feito = Acampamento.desenhar(o, at[0], at[1], la, Acampamento.FUNDO, la == Acampamento.COM_DUAS ? 2 : 1, r.nextBoolean(), cor,
					p.falta, r);
			p.parte("acampamento", at[0], at[1], la, Acampamento.FUNDO);
			p.marcos.add(new Marco("acampamento", at[0] + la / 2.0, at[1] + 1, 1));
			// a frente 2B (30/10/2026): o acampamento desmontado e o ninho com a rede (os marcos do dev; nenhum na regra de antes)
			if (feito.desmontado()) {
				p.marcos.add(new Marco("acampamento_desmontado", at[0] + la / 2.0, at[1] + 7, 1));
			}
			if (feito.ninhoComRede() != null) {
				p.marcos.add(new Marco("ninho_com_rede", feito.ninhoComRede()[0], feito.ninhoComRede()[1], 2));
			}
			feitos++;
		}
		if (feitos > 0) {
			p.texto.add(feitos + " acampamento(s) com as barracas");
		}
		// a FRENTE 2B da decoração parte 3 (30/10/2026; depois de tudo, o sorteio próprio: os de antes não mudam; nada na regra de antes):
		// as antenas, a barraca grande, as casamatas e as guaritas, os ouriços da portaria e a rede no pátio
		if (!Campanha.deAntes()) {
			frente2B(p, porte, semente);
		}
		// a FRENTE 4R da decoração parte 3 (10/11/2026; depois de tudo, o sorteio próprio; nada na regra de antes): a pista de obstáculos, as
		// macas, os extintores e a cadeira da barraca de comando
		if (com.devilsden.ruinas.cidade.RegraDa4R.ativa()) {
			frente4R(p, porte);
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
			// o nome da guarita para a decoração (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; a 1F, os interiores da base): só o retângulo, nenhum
			// bloco nem sorteio
			p.parte("guarita", gu, gv, 4, 4);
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

	// ============================================================================================ o aeródromo da base aérea
	/** A pista da base aérea: a largura (16/10/2026: de 18 para 22) e a margem dela até a cerca de dentro. */
	static final int LARGURA_DA_PISTA = 22;
	/** A pista de taxiamento e a linha de voo (o pátio dos caças em fila), de través. */
	static final int TAXIAMENTO = 8;
	static final int LINHA_DE_VOO = 26;
	/** O fundo (de través) da fileira dos hangares dos caças e a largura (ao longo da pista) de cada um. */
	static final int FUNDO_DO_HANGAR = 18;
	static final int LARGURA_DO_HANGAR = 16;
	/** O passo da fila dos caças na linha de voo (o caça tem 9,5 de envergadura) e o dos helicópteros (o rotor tem ~17,6). */
	static final int PASSO_DOS_CACAS = 13;
	static final int PASSO_DOS_HELICOPTEROS = 19;
	/** As chances (proposta do agente): a vaga da linha de voo vazia, o caça no hangar, o helicóptero na vaga dele, o caça na cabeceira. */
	static final double VAGA_VAZIA = 0.15;
	static final double CACA_NO_HANGAR = 0.85;
	static final double HELICOPTERO_NO_PATIO = 0.85;
	static final double CACA_NA_CABECEIRA = 0.6;

	/**
	 * O AERÓDROMO da base aérea (16/10/2026; a ressalva do dono: "seria legal ter uma base militar das forças aéreas, onde a presença de
	 * tais veículos seria mais marcante"; tudo proposta do agente), do lado +u da rua da portaria, de través (de +u para dentro):
	 * <ul>
	 * <li>a PISTA de placas de concreto (LARGURA_DA_PISTA, quase de ponta a ponta do núcleo: ~210 blocos), a borda e as faixas brancas
	 * da cabeceira nas duas pontas, o eixo tracejado, as placas rachadas pelo estado;</li>
	 * <li>o acostamento de cascalho e a PISTA DE TAXIAMENTO de asfalto (a faixa amarela no meio), ligada à pista nas duas pontas e no
	 * meio;</li>
	 * <li>a LINHA DE VOO: o asfalto com as vagas pintadas e os CAÇAS EM FILA (o nariz para a pista; parados, avariados e alguns
	 * destruídos, de barriga, com o chão queimado debaixo), e na frente dela, os HELICÓPTEROS no pátio;</li>
	 * <li>os HANGARES DOS CAÇAS (a fileira atrás da linha de voo, abertos para ela: as paredes e o teto de chapa em arco, o caça dentro), a
	 * TORRE DE CONTROLE pequena (o fuste de concreto, a cabine de vidro quebrado, o teto de chapa, a antena e a escada de mão) e o PÁTIO DO
	 * TRANSPORTE (o avião de transporte parado, de frente para a pista, os tambores e os pallets da carga);</li>
	 * <li>e às vezes o CAÇA NA CABECEIRA da pista.</li>
	 * </ul>
	 * Todo o lado +u fica com o chão pintado (o asfalto, o concreto, o cascalho): o achar das outras partes não entra nele.
	 */
	static void aerodromo(Prancheta p) {
		Obra o = p.o;
		SplittableRandom r = p.r;
		// a pista
		int u1 = o.lu - CERCA_DE_DENTRO - 5;
		int u0 = u1 - LARGURA_DA_PISTA + 1;
		int v0 = CERCA_DE_DENTRO + 12;
		int v1 = o.lv - CERCA_DE_DENTRO - 5;
		int meio = (u0 + u1) / 2;
		for (int v = v0; v <= v1; v++) {
			for (int u = u0; u <= u1; u++) {
				boolean cabeceira = (v - v0 < 6 || v1 - v < 6) && (u - u0) % 3 == 1 && u > u0 + 1 && u < u1 - 1;
				boolean eixo = (u == meio || u == meio + 1) && (v - v0) % 12 < 6 && v - v0 > 10 && v1 - v > 10;
				boolean borda = u == u0 || u == u1;
				boolean rachada = o.dado(u / 2, 0, v / 2, 48) < 0.08 + 0.15 * p.falta;
				Material m = cabeceira || eixo || borda ? Material.PINTURA_BRANCA : rachada ? Material.CONCRETO_RACHADO : Material.PLACA_DE_CONCRETO;
				o.por(u, 0, v, m);
			}
		}
		p.parte("pista", u0, v0, u1 - u0 + 1, v1 - v0 + 1);
		p.marcos.add(new Marco("pista", meio + 1, (v0 + v1) / 2.0, 0));
		// o acostamento de cascalho (3) e a pista de taxiamento, ligada à pista nas pontas e no meio
		int tu1 = u0 - 4;
		int tu0 = tu1 - TAXIAMENTO + 1;
		int tv0 = v0 + 4;
		int tv1 = v1 - 4;
		for (int v = v0; v <= v1; v++) {
			for (int u = tu1 + 1; u < u0; u++) {
				o.por(u, 0, v, Material.CASCALHO);
			}
			for (int u = tu0; u <= tu1; u++) {
				boolean dentro = v >= tv0 && v <= tv1;
				boolean faixa = u == (tu0 + tu1) / 2 && v % 6 < 3;
				o.por(u, 0, v, !dentro ? Material.CASCALHO : faixa ? Material.PINTURA_AMARELA : Material.ASFALTO);
			}
		}
		int vMeio = (v0 + v1) / 2;
		for (int[] liga : new int[][] {{tv0, tv0 + 10}, {vMeio - 5, vMeio + 5}, {tv1 - 10, tv1}}) {
			for (int v = liga[0]; v <= liga[1]; v++) {
				for (int u = tu1 + 1; u < u0; u++) {
					o.por(u, 0, v, Material.ASFALTO);
				}
			}
		}
		p.parte("taxiamento", tu0, v0, u0 - tu0, v1 - v0 + 1);
		// a fileira dos hangares, a linha de voo e o pátio do transporte, entre a rua e a pista de taxiamento
		int lu1 = tu0 - 1;
		int lu0 = lu1 - LINHA_DE_VOO + 1;
		int hu1 = lu0 - 1;
		int hu0 = hu1 - FUNDO_DO_HANGAR + 1;
		int fimDaLinha = v0 + (v1 - v0) * 2 / 3;
		int pv0 = fimDaLinha + 4;
		// o chão de todo o lado de cá (o que não for pintado depois fica de concreto rachado e cascalho, em manchas)
		for (int v = v0; v <= v1; v++) {
			for (int u = hu0; u <= lu1; u++) {
				o.por(u, 0, v, o.dado(u / 4, 0, v / 4, 56) < 0.35 ? Material.CASCALHO : Material.CONCRETO_RACHADO);
			}
		}
		// a LINHA DE VOO: o asfalto e as vagas (a linha amarela de cada uma, de través), os helicópteros na frente e os caças em fila
		int cu = lu0 + LINHA_DE_VOO / 2 + 1;
		for (int v = v0; v <= fimDaLinha; v++) {
			for (int u = lu0; u <= lu1; u++) {
				o.por(u, 0, v, Material.ASFALTO);
			}
		}
		int vHeli = v0 + 2 * PASSO_DOS_HELICOPTEROS + 2;
		for (int k = 0; k < 2; k++) {
			double hv = v0 + 11 + PASSO_DOS_HELICOPTEROS * k;
			// o H do pátio (a letra do heliponto, sem palavra) e o círculo amarelo
			heliNoPatio(o, cu, (int) hv);
			if (r.nextDouble() < HELICOPTERO_NO_PATIO) {
				p.veiculos.add(new Veiculo("HELICOPTERO", cu + 0.5, hv + 0.5, 1 + 2 * r.nextInt(2), (float) (r.nextDouble() * 20 - 10),
						grauSorteado(r, p.falta), 0));
			}
		}
		p.marcos.add(new Marco("helicopteros", cu + 0.5, v0 + 11 + PASSO_DOS_HELICOPTEROS / 2.0, 3));
		int cacas = 0;
		int destruidos = 0;
		for (int v = vHeli + PASSO_DOS_CACAS / 2; v + PASSO_DOS_CACAS / 2 <= fimDaLinha; v += PASSO_DOS_CACAS) {
			for (int u = lu0 + 2; u <= lu1 - 2; u++) {
				if (u % 4 < 2) {
					o.por(u, 0, v - PASSO_DOS_CACAS / 2, Material.PINTURA_AMARELA);
				}
			}
			if (r.nextDouble() < VAGA_VAZIA) {
				continue;
			}
			// mais destruídos na linha de voo (o bombardeio pegou os caças parados): o destruído em 1 de cada 4 ou 5
			int grau = r.nextDouble() < 0.18 + 0.12 * p.falta ? 2 : grauSorteado(r, p.falta);
			float giro = (float) (grau == 2 ? r.nextDouble() * 24 - 12 : r.nextDouble() * 4 - 2);
			p.veiculos.add(new Veiculo("CACA", cu + 0.5, v + 0.5, 1, giro, grau, 0));
			cacas++;
			if (grau == 2) {
				destruidos++;
				for (int a = -7; a <= 7; a++) {
					for (int b = -4; b <= 4; b++) {
						if (o.dado(cu + a, 0, v + b, 57) < 0.6 - 0.04 * Math.abs(b)) {
							o.por(cu + a, 0, v + b, Material.CHAO_QUEIMADO);
						}
					}
				}
			}
		}
		p.parte("linha_de_voo", lu0, v0, LINHA_DE_VOO, fimDaLinha - v0 + 1);
		p.marcos.add(new Marco("linha_de_voo", cu + 0.5, (vHeli + fimDaLinha) / 2.0, 3));
		// os HANGARES DOS CAÇAS, atrás da linha de voo, abertos para ela
		int hangares = 0;
		int hv = vHeli;
		while (hv + LARGURA_DO_HANGAR - 1 <= fimDaLinha - 14 && hangares < 3) {
			hangarDoCaca(p, hu0, hv, hangares == 0);
			hangares++;
			hv += LARGURA_DO_HANGAR + 8;
		}
		// a TORRE DE CONTROLE, depois da fileira dos hangares, do lado da rua
		int torreV = Math.max(hv, fimDaLinha - 10);
		torreDeControle(p, hu0 + 1, torreV);
		// o PÁTIO DO TRANSPORTE: o asfalto da fileira dos hangares até a pista de taxiamento, o avião de frente para a pista
		for (int v = pv0; v <= v1 - 2; v++) {
			for (int u = hu0; u <= lu1; u++) {
				boolean guia = u == (hu0 + lu1) / 2 + 9 && v % 4 < 2;
				o.por(u, 0, v, guia ? Material.PINTURA_AMARELA : Material.ASFALTO);
			}
		}
		for (int v = pv0 + 6; v <= pv0 + 20; v++) {
			for (int u = lu1 + 1; u < tu0; u++) {
				o.por(u, 0, v, Material.ASFALTO);
			}
		}
		double tu = (hu0 + lu1 + 1) / 2.0 + 2;
		double tvm = (pv0 + v1 - 2 + 1) / 2.0;
		int comprimento = r.nextDouble() < 0.5 ? 2 : 1;
		int grauDoTransporte = r.nextDouble() < 0.4 + 0.3 * p.falta ? 1 : 0;
		p.veiculos.add(new Veiculo("TRANSPORTE", tu, tvm, 1, (float) (r.nextDouble() * 10 - 5), grauDoTransporte, comprimento));
		p.marcos.add(new Marco("transporte", tu, tvm, 4));
		// a carga largada no pátio (os tambores e os pallets, no canto de dentro)
		Desenhos.tambores(o, hu0 + 1, v1 - 6, 5, r);
		for (int k = 0; k < 3; k++) {
			o.porSeVazio(hu0 + 1 + 2 * k, 1, pv0 + 1, Material.PALLET, r.nextInt(4));
		}
		p.parte("patio_das_aeronaves", hu0, pv0, lu1 - hu0 + 1, v1 - 2 - pv0 + 1);
		// o caça na cabeceira (taxiando, o nariz para a portaria)
		if (r.nextDouble() < CACA_NA_CABECEIRA) {
			p.veiculos.add(new Veiculo("CACA", meio + 1, v1 - 16, 0, (float) (r.nextDouble() * 16 - 8), grauSorteado(r, p.falta), 0));
			p.marcos.add(new Marco("caca", meio + 1, v1 - 16, 2));
		}
		p.texto.add(String.format(Locale.ROOT, "a pista de %d, a linha de voo com %d caças (%d destruídos), %d hangares de caça, a torre de controle e o transporte %s",
				v1 - v0 + 1, cacas, destruidos, hangares, comprimento == 2 ? "longo" : "curto"));
	}

	/** O lugar do helicóptero no pátio: o círculo amarelo de raio 6 e o H branco no meio (a letra do heliponto, nenhuma palavra). */
	static void heliNoPatio(Obra o, int cu, int cv) {
		for (int a = -7; a <= 7; a++) {
			for (int b = -7; b <= 7; b++) {
				double d = Math.hypot(a, b);
				if (d > 5.5 && d < 6.6) {
					o.por(cu + a, 0, cv + b, Material.PINTURA_AMARELA);
				}
			}
		}
		for (int b = -2; b <= 2; b++) {
			o.por(cu - 2, 0, cv + b, Material.PINTURA_BRANCA);
			o.por(cu + 2, 0, cv + b, Material.PINTURA_BRANCA);
		}
		for (int a = -1; a <= 1; a++) {
			o.por(cu + a, 0, cv, Material.PINTURA_BRANCA);
		}
	}

	/**
	 * O HANGAR DO CAÇA (16/10/2026) em (u0, v0): FUNDO_DO_HANGAR de través × LARGURA_DO_HANGAR ao longo da pista, aberto do lado +u (a
	 * linha de voo): o piso de concreto, as paredes de chapa de 6 de altura nos lados e no fundo, o teto de chapa em ARCO (os degraus
	 * fechados, sem fresta) com os buracos do estado, o fundo do arco fechado, os tambores no canto e o CAÇA dentro, o nariz para fora.
	 */
	static void hangarDoCaca(Prancheta p, int u0, int v0, boolean marco) {
		Obra o = p.o;
		SplittableRandom r = p.r;
		int u1 = u0 + FUNDO_DO_HANGAR - 1;
		int v1 = v0 + LARGURA_DO_HANGAR - 1;
		int hw = 6;
		double vc = (v0 + v1) / 2.0;
		double raio = 10;
		double base = Math.sqrt(raio * raio - Math.pow(LARGURA_DO_HANGAR / 2.0, 2));
		int[] alto = new int[LARGURA_DO_HANGAR];
		for (int k = 0; k < LARGURA_DO_HANGAR; k++) {
			double dv = v0 + k - vc;
			alto[k] = hw + 1 + (int) Math.round(Math.sqrt(Math.max(0, raio * raio - dv * dv)) - base);
		}
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				o.por(u, 0, v, Material.CONCRETO);
			}
		}
		for (int y = 1; y <= hw; y++) {
			for (int u = u0; u <= u1; u++) {
				for (int v : new int[] {v0, v1}) {
					if (o.dado(u, y, v, 58) > 0.25 * p.falta) {
						o.por(u, y, v, Material.CHAPA);
					}
				}
			}
			for (int v = v0; v <= v1; v++) {
				o.por(u0, y, v, Material.CHAPA);
			}
		}
		for (int k = 0; k < LARGURA_DO_HANGAR; k++) {
			int v = v0 + k;
			// o degrau do arco desce até o vizinho mais baixo (a parede, nas beiradas): os degraus se encostam pela face, sem fresta
			int vizinho = Math.min(k > 0 ? alto[k - 1] : hw, k < LARGURA_DO_HANGAR - 1 ? alto[k + 1] : hw);
			int de = Math.max(hw + 1, Math.min(alto[k], vizinho));
			for (int u = u0; u <= u1; u++) {
				boolean buraco = u > u0 && o.dado(u / 3, 9, v / 3, 59) < p.falta * 0.45 && o.dado(u, alto[k], v, 60) < 0.8;
				for (int y = de; y <= alto[k]; y++) {
					if (!buraco || u == u1) {
						o.por(u, y, v, Material.CHAPA);
					}
				}
			}
			// o fundo do arco fechado
			for (int y = hw + 1; y < de; y++) {
				o.por(u0, y, v, Material.CHAPA);
			}
		}
		Desenhos.tambores(o, u0 + 1, v0 + 1, 2, r);
		if (r.nextDouble() < CACA_NO_HANGAR) {
			int grau = grauSorteado(r, p.falta * 0.5);
			p.veiculos.add(new Veiculo("CACA", u0 + 9.75, (v0 + v1 + 1) / 2.0, 1, (float) (r.nextDouble() * 4 - 2), Math.min(1, grau), 0));
		}
		p.parte("hangar_do_caca", u0, v0, FUNDO_DO_HANGAR, LARGURA_DO_HANGAR);
		if (marco) {
			p.marcos.add(new Marco("hangar_do_caca", u1 + 1, (v0 + v1 + 1) / 2.0, 3));
		}
	}

	/**
	 * A TORRE DE CONTROLE pequena (16/10/2026) em (u0, v0): o fuste de concreto de 5 × 5 com as janelas estreitas e a porta para a rua,
	 * a laje de 7 × 7 em y 11, a cabine de vidro (o quebrado e o vão, pelo estado) com os pilares nos cantos, o teto de chapa, a antena de
	 * tubo e a escada de mão por fora, do lado da rua.
	 */
	static void torreDeControle(Prancheta p, int u0, int v0) {
		Obra o = p.o;
		int a0 = u0 + 1;
		int b0 = v0 + 1;
		o.caixa(u0, 0, v0, u0 + 6, 0, v0 + 6, Material.CONCRETO);
		for (int y = 1; y <= 10; y++) {
			for (int a = 0; a < 5; a++) {
				for (int b = 0; b < 5; b++) {
					boolean borda = a == 0 || a == 4 || b == 0 || b == 4;
					if (!borda) {
						continue;
					}
					boolean janela = y % 4 == 2 && (a == 2 || b == 2) && y > 1;
					o.por(a0 + a, y, b0 + b, janela ? (o.dado(a, y, b, 61) < 0.5 ? Material.VIDRO_QUEBRADO : Material.NADA) : Material.CONCRETO,
							b == 0 || b == 4 ? 0 : 2);
				}
			}
		}
		// a porta para a rua (o lado −u) e a escada de mão por fora, no mesmo lado
		o.tirar(a0, 1, b0 + 2);
		o.tirar(a0, 2, b0 + 2);
		for (int y = 1; y <= 10; y++) {
			o.por(a0 - 1, y, b0 + 1, Material.ESCADA_DE_MAO, 3);
		}
		o.caixa(u0, 11, v0, u0 + 6, 11, v0 + 6, Material.CONCRETO);
		for (int y = 12; y <= 14; y++) {
			for (int a = 0; a < 7; a++) {
				for (int b = 0; b < 7; b++) {
					boolean canto = (a == 0 || a == 6) && (b == 0 || b == 6);
					boolean borda = a == 0 || a == 6 || b == 0 || b == 6;
					if (canto) {
						o.por(u0 + a, y, v0 + b, Material.CONCRETO);
					} else if (borda && y > 12) {
						double d = o.dado(a, y, b, 62);
						o.por(u0 + a, y, v0 + b, d < 0.3 * p.falta ? Material.NADA : d < 0.5 ? Material.VIDRO_QUEBRADO : Material.VIDRO,
								b == 0 || b == 6 ? 0 : 2);
					} else if (borda) {
						o.por(u0 + a, y, v0 + b, Material.CHAPA);
					}
				}
			}
		}
		o.caixa(u0, 15, v0, u0 + 6, 15, v0 + 6, Material.CHAPA);
		for (int y = 16; y <= 20; y++) {
			o.por(u0 + 3, y, v0 + 3, Material.TUBO, 1);
		}
		p.parte("torre_de_controle", u0 - 1, v0, 8, 7);
		p.marcos.add(new Marco("torre_de_controle", u0 + 3.5, v0 + 3.5, 13));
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

	// ================================================================================== a frente 2B da decoração parte 3 (30/10/2026)
	/**
	 * O QUE A FRENTE 2B PÕE NA BASE (depois de tudo; o sorteio próprio pela obra, Campanha.sorteio: os de antes não mudam), cada coisa no seu
	 * lugar livre e com a parte nova no FIM da lista (a decoração lê as partes pelo nome e pela ordem: as de antes ficam com o mesmo índice):
	 * as ANTENAS (o mastro estaiado com a casinha da sala de rádio, a parabólica, o radar: Antenas), a BARRACA GRANDE (BarracaGrande), o
	 * que muda nas CASAMATAS (a rede, os sacos, os miúdos: Campanha.ninho) e nos sacos das GUARITAS e da chicana, os OURIÇOS na frente da
	 * portaria e a REDE sobre uma vaga vazia do pátio.
	 */
	/**
	 * A FRENTE 4R (Militar4R): a PISTA DE OBSTÁCULOS (60% dos batalhões, 40% das bases aéreas; o retângulo livre de 28 × 9, 22 × 9 ou 18 × 8,
	 * longe das partes), as MACAS na barraca grande hospital, os EXTINTORES na beira dos helipontos e dos tanques, a CADEIRA na mesa da
	 * barraca de comando. As partes e os marcos novos para os testes e o dev.
	 */
	private static void frente4R(Prancheta p, Porte porte) {
		Obra o = p.o;
		SplittableRandom q = Militar4R.sorteio(o, 0, 0, Militar4R.C_BASE);
		double chance = porte == Porte.BATALHAO ? Militar4R.PISTA_NO_BATALHAO : porte == Porte.BASE_AEREA ? Militar4R.PISTA_NA_BASE_AEREA : 0;
		if (q.nextDouble() < chance) {
			for (int[] wd : new int[][] {{28, 9}, {22, 9}, {18, 8}}) {
				int[] at = p.achar(wd[0], wd[1], 1, q);
				if (at == null) {
					continue;
				}
				List<String> postos = Militar4R.pistaDeObstaculos(o, at[0], at[1], wd[0], wd[1], q);
				p.parte("pista_de_obstaculos", at[0], at[1], wd[0], wd[1]);
				p.marcos.add(new Marco("pista_de_obstaculos", at[0] + wd[0] / 2.0, at[1] + wd[1] / 2.0, 2));
				if (postos.contains("pórtico caído")) {
					p.marcos.add(new Marco("portico_caido", at[0] + wd[0] / 2.0, at[1] + wd[1] / 2.0, 2));
				}
				p.texto.add("a pista de obstáculos (" + String.join(", ", postos) + ")");
				break;
			}
		}
		for (Parte parte : List.copyOf(p.partes)) {
			switch (parte.nome()) {
				case "barraca_grande" -> {
					int macas = Militar4R.macasNaBarraca(o, parte.u0() + 1, parte.v0() + 2, parte.v1() - parte.v0() + 1 - 3, q);
					if (macas > 0) {
						p.marcos.add(new Marco("macas", parte.u0() + 4, (parte.v0() + parte.v1()) / 2.0, 1));
						p.texto.add(macas + " maca(s) na barraca hospital");
					}
					// a barraca de comando: a cadeira na frente das mesas emendadas (a coluna 2, de frente para a 3)
					int u0 = parte.u0() + 1;
					int v0 = parte.v0() + 2;
					if (o.em(u0 + 3, 1, v0 + 2) == Material.MESA_DOBRAVEL && o.em(u0 + 2, 3, v0 + 3) == Material.VARA) {
						for (int b : new int[] {2, 4}) {
							if (o.em(u0 + 2, 1, v0 + b) == Material.NADA && q.nextDouble() < 0.6) {
								o.por(u0 + 2, 1, v0 + b, Material.CADEIRA_DE_CAMPANHA, 1, Militar4R.cadeira(q, q.nextInt(2)));
							}
						}
					}
				}
				case "heliponto" -> {
					if (q.nextDouble() < Militar4R.EXTINTOR_NO_HELIPONTO && Militar4R.extintor(o, parte.u0() + 1, parte.v0() + 1, parte.u1() - 1, parte.v1() - 1, q)) {
						p.marcos.add(new Marco("extintor_no_heliponto", parte.u0() + 1, parte.v0() + 1, 1));
					}
				}
				case "tanques" -> {
					if (q.nextDouble() < Militar4R.EXTINTOR_NOS_TANQUES && Militar4R.extintor(o, parte.u0() - 1, parte.v0() - 1, parte.u1() + 1, parte.v1() + 1, q, true)) {
						p.marcos.add(new Marco("extintor_nos_tanques", parte.u0(), parte.v0(), 1));
					}
				}
				default -> {
				}
			}
		}
	}

	private static void frente2B(Prancheta p, Porte porte, long semente) {
		Obra o = p.o;
		SplittableRandom q = Campanha.sorteio(o, 0, 0, Campanha.C_BASE);
		int cor = q.nextDouble() < 0.6 ? 0 : 1;
		List<Parte> antes = List.copyOf(p.partes);
		// ---- o mastro estaiado e a casinha
		if (q.nextDouble() < Antenas.MASTRO) {
			// de 16 a 21 de alto (a ficha pedia 18 a 26; a obra da base tem 24 de altura, e o dipolo vai um acima do alto)
			int altura = 16 + q.nextInt(6);
			boolean caido = q.nextDouble() < Antenas.CAIDO + Antenas.CAIDO_NO_RUIM * p.falta;
			Antenas.Estado e = !caido ? Antenas.Estado.INTEIRO : q.nextBoolean() ? Antenas.Estado.PARTIDO : Antenas.Estado.CAIDO;
			int giro = q.nextInt(4);
			int queda0 = q.nextInt(4);
			// as tentativas: as âncoras a 8 com a casinha; a 6 com a casinha (a base apertada); a 6 e a 5 sem a casinha (o mastro sozinho)
			for (int[] tentativa : new int[][] {{8, 1}, {6, 1}, {6, 0}, {5, 0}}) {
				int raio = tentativa[0];
				boolean comCasinha = tentativa[1] == 1;
				int[][] an = Antenas.ancoras(0, 0, giro, raio);
				// o quadrante da casinha sem âncora dentro, e a queda num eixo sem âncora
				int[] quadrante = null;
				for (int[] s : new int[][] {{1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
					boolean livre = true;
					for (int[] a : an) {
						boolean dentroU = s[0] > 0 ? a[0] >= 1 && a[0] <= 10 : a[0] <= -1 && a[0] >= -10;
						boolean dentroV = s[1] > 0 ? a[1] >= 1 && a[1] <= 8 : a[1] <= -1 && a[1] >= -8;
						livre &= !(dentroU && dentroV);
					}
					if (livre) {
						quadrante = s;
						break;
					}
				}
				if (comCasinha && quadrante == null) {
					continue;
				}
				int queda = queda0;
				for (int k = 0; k < 4; k++) {
					int[] d = Antenas.passo(queda);
					boolean temAncora = false;
					for (int[] a : an) {
						temAncora |= d[0] != 0 ? a[1] == 0 && Integer.signum(a[0]) == d[0] : a[0] == 0 && Integer.signum(a[1]) == d[1];
					}
					if (!temAncora) {
						break;
					}
					queda = (queda + 1) & 3;
				}
				int[] r = Antenas.retangulo(0, 0, altura, e, queda, raio);
				// a casinha (8 × 6) no quadrante livre: de 2 a 9 do pé em u e de 2 a 7 em v
				int cu0 = quadrante != null && quadrante[0] > 0 ? 2 : -9;
				int cv0 = quadrante != null && quadrante[1] > 0 ? 2 : -7;
				if (comCasinha) {
					r[0] = Math.min(r[0], cu0 - 2);
					r[1] = Math.min(r[1], cv0 - 2);
					r[2] = Math.max(r[2], cu0 + 9);
					r[3] = Math.max(r[3], cv0 + 7);
				}
				int[] at = p.achar(r[2] - r[0] + 1, r[3] - r[1] + 1, 1, q);
				if (at == null) {
					continue;
				}
				int u = at[0] - r[0];
				int v = at[1] - r[1];
				Antenas.Mastro m = Antenas.mastro(o, u, v, altura, e, queda, giro, raio, q);
				boolean mapa = comCasinha && Antenas.casinha(o, u + cu0, v + cv0, p.falta, q);
				p.parte("antenas", at[0], at[1], r[2] - r[0] + 1, r[3] - r[1] + 1);
				if (comCasinha) {
					p.parte("sala_de_radio", u + cu0, v + cv0, 8, 6);
					p.marcos.add(new Marco("sala_de_radio", u + cu0 + 4, v + cv0 + 3, 2));
				}
				String nome = switch (e) {
					case INTEIRO -> "mastro";
					case PARTIDO -> "mastro_partido";
					case CAIDO -> "mastro_caido";
				};
				p.marcos.add(new Marco(nome, u + 0.5, v + 0.5, e == Antenas.Estado.INTEIRO ? altura / 2 : 2));
				p.texto.add(String.format(Locale.ROOT, "o %s de %d com %d estais%s%s", nome.replace('_', ' '), m.altura(), m.estais(),
						comCasinha ? " e a sala de rádio" : "", mapa ? " (o mapa na parede)" : ""));
				break;
			}
		}
		// ---- a parabólica (no batalhão e na base aérea) e o radar (na base aérea)
		if (porte != Porte.POSTO && q.nextDouble() < Antenas.PARABOLICA) {
			boolean rachada = q.nextDouble() < Antenas.CAIDO + Antenas.CAIDO_NO_RUIM * p.falta;
			int[] at = p.achar(7, 7, 1, q);
			if (at != null) {
				Antenas.parabolica(o, at[0] + 3, at[1] + 3, q.nextInt(4), rachada, q);
				p.parte("parabolica", at[0], at[1], 7, 7);
				p.marcos.add(new Marco(rachada ? "parabolica_rachada" : "parabolica", at[0] + 3.5, at[1] + 3.5, 4));
			}
		}
		if (porte == Porte.BASE_AEREA && q.nextDouble() < Antenas.RADAR) {
			boolean tombado = q.nextDouble() < Antenas.CAIDO + Antenas.CAIDO_NO_RUIM * p.falta;
			int[] at = p.achar(8, 9, 1, q);
			if (at != null) {
				Antenas.radar(o, at[0] + 2, at[1] + 1, tombado, q);
				p.parte("radar", at[0], at[1], 8, 9);
				p.marcos.add(new Marco(tombado ? "radar_tombado" : "radar", at[0] + 4, at[1] + 3, 5));
			}
		}
		// ---- a barraca grande
		double chance = porte == Porte.POSTO ? BarracaGrande.NO_POSTO : BarracaGrande.NO_BATALHAO;
		if (q.nextDouble() < chance) {
			int fundo = 8 + q.nextInt(3);
			BarracaGrande.Vocacao voc = BarracaGrande.Vocacao.values()[q.nextInt(3)];
			boolean arriada = q.nextDouble() < BarracaGrande.ARRIADA + BarracaGrande.ARRIADA_NO_RUIM * p.falta;
			boolean rasgada = q.nextDouble() < BarracaGrande.RASGADA;
			int[] at = p.achar(BarracaGrande.LARGURA + 2, fundo + 3, 1, q);
			if (at != null) {
				BarracaGrande.Feita b = BarracaGrande.desenhar(o, at[0] + 1, at[1] + 2, fundo, voc, arriada, rasgada, cor, q);
				p.parte("barraca_grande", at[0], at[1], BarracaGrande.LARGURA + 2, fundo + 3);
				p.marcos.add(new Marco("barraca_grande", at[0] + 4, at[1] + 2 + fundo / 2.0, 2));
				p.marcos.add(new Marco("barraca_" + voc.name().toLowerCase(Locale.ROOT), at[0] + 4, at[1] + 2 + fundo / 2.0, 2));
				if (b.arriada() || b.rasgada()) {
					p.marcos.add(new Marco(b.arriada() ? "barraca_arriada" : "barraca_rasgada", at[0] + 4, at[1] + 2 + fundo / 2.0, 2));
				}
				p.texto.add("a barraca grande (" + voc.name().toLowerCase(Locale.ROOT) + (b.arriada() ? ", arriada" : b.rasgada() ? ", rasgada" : "") + ")");
			}
		}
		// ---- as casamatas (o ninho de 5 × 4) e os sacos das guaritas e da chicana
		boolean casamataComRede = false;
		for (Parte c : antes) {
			if (c.nome().equals("casamata")) {
				boolean rede = Campanha.ninho(o, new Acampamento.Quadro(c.u0(), c.v0(), false, false, 4), 5, 4, cor, p.falta, q);
				if (rede && !casamataComRede) {
					p.marcos.add(new Marco("casamata_com_rede", c.u0() + 2.5, c.v0() + 2, 2));
					casamataComRede = true;
				}
			} else if (c.nome().equals("guarita")) {
				for (int u = c.u0(); u <= c.u1(); u++) {
					mudarSaco(o, u, 1, c.v0() - 1, p.falta, q);
				}
			}
		}
		for (int v : new int[] {CERCA_DE_DENTRO + 9, CERCA_DE_DENTRO + 13}) {
			for (int u = p.uMeio - MEIA_RUA; u <= p.uMeio + MEIA_RUA; u++) {
				mudarSaco(o, u, 1, v, p.falta, q);
			}
		}
		// ---- os ouriços na frente da portaria (de fora da cerca, nas duas beiras da rua: a fila torta, com os vãos)
		if (q.nextDouble() < Campanha.OURICOS_NA_PORTARIA) {
			int n = 0;
			for (int lado : new int[] {-1, 1}) {
				for (int k = MEIA_RUA + 2; k <= MEIA_RUA + 9; k++) {
					int u = p.uMeio + lado * k;
					if (q.nextDouble() < 0.45 || o.em(u, 1, 0).solido() || u < 0 || u >= o.lu) {
						continue;
					}
					o.por(u, 1, 0, Material.OURICO, q.nextInt(4), Campanha.escolha(q, 50, 20, 10, 12, 8));
					n++;
				}
			}
			if (n > 0) {
				p.marcos.add(new Marco("ouricos_da_portaria", p.uMeio + 0.5, 0.5, 1));
			}
		}
		// ---- a rede sobre uma vaga vazia do pátio (o veículo que saiu)
		if (q.nextDouble() < Campanha.REDE_NO_PATIO) {
			for (Parte c : antes) {
				if (!c.nome().equals("patio")) {
					continue;
				}
				int redes = 1 + (q.nextDouble() < 0.4 ? 1 : 0);
				int filas = (c.u1() - c.u0() + 1 - 2) / 11;
				int porFila = (c.v1() - c.v0() + 1 - 2) / 5;
				for (int f = 0; f < filas && redes > 0; f++) {
					for (int k = 0; k < porFila && redes > 0; k++) {
						int cu = c.u0() + 1 + 11 * f + 5;
						int cv = c.v0() + 1 + 5 * k + 2;
						boolean vazia = true;
						for (Veiculo vei : p.veiculos) {
							vazia &= !(Math.abs(vei.u() - (cu + 0.5)) < 4 && Math.abs(vei.v() - (cv + 0.5)) < 3);
						}
						if (!vazia || q.nextDouble() < 0.5) {
							continue;
						}
						for (int du : new int[] {-2, 2}) {
							for (int dv : new int[] {-1, 1}) {
								for (int y = 1; y <= 2; y++) {
									o.porSeVazio(cu + du, y, cv + dv, Material.VARA, 1);
								}
							}
						}
						for (int du = -2; du <= 2; du++) {
							for (int dv = -1; dv <= 1; dv++) {
								o.porSeVazio(cu + du, 3, cv + dv, Material.REDE, 0);
								if (o.em(cu + du, 3, cv + dv) == Material.REDE) {
									o.por(cu + du, 3, cv + dv, Material.REDE, q.nextInt(4), Material.rede(cor, q.nextDouble() < 0.08 ? 1 : 0));
								}
							}
						}
						p.marcos.add(new Marco("rede_no_patio", cu + 0.5, cv + 0.5, 3));
						redes--;
					}
				}
			}
		}
	}

	/** O saco de uma fiada só (a guarita, a chicana): a forma nova pelo sorteio (a baixa, a rasgada, a murcha), só onde há saco. */
	private static void mudarSaco(Obra o, int u, int y, int v, double falta, SplittableRandom q) {
		if (o.em(u, y, v) != Material.SACOS_DE_AREIA || o.em(u, y + 1, v).solido()) {
			return;
		}
		int f = Campanha.formaDoSaco(q, falta);
		if (f != 0) {
			o.por(u, y, v, Material.SACOS_DE_AREIA, Obra.dir(o.codigoEm(u, y, v)), f);
		}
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
