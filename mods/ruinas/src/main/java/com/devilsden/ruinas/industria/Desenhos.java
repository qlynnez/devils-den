package com.devilsden.ruinas.industria;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;

/**
 * OS DESENHOS DAS PLANTAS INDUSTRIAIS (M4A5, 16/10/2026; o mapa dos componentes do plano, 1.1 e 1.2; tudo proposta do agente), numa Obra
 * do lote inteiro: u ao longo da frente, v o fundo (v = 0 na rua), y = 0 o chão do distrito (a camada do chão: o piso de concreto, o
 * cascalho, as listras de segurança) e y ≥ 1 o que fica de pé.
 * <ul>
 * <li>METALÚRGICA: o galpão de DENTE DE SERRA (as paredes de chapa sobre a base de tijolo, os vidros inclinados virados para a rua, a
 * ponte rolante com a corrente), a CHAMINÉ de tijolo (às vezes partida a meia altura, o pedaço caído no pátio), o ALTO-FORNO frio (o
 * casco, os três regeneradores, o coletor de pó, as tubulações e a ESTEIRA inclinada do carregamento) ou o pátio de sucata;</li>
 * <li>QUÍMICA: os TANQUES (de pé, na bacia de contenção SECA, e deitados nos berços), as TORRES de processo (as plataformas de grade, a
 * escada de mão), a TUBOVIA (o pórtico de tubos entre as partes), o mastro do FLARE apagado e a cobertura do carregamento;</li>
 * <li>SILOS: a bateria de silos (de chapa com o cone, os de grãos; de concreto com a galeria, os de cimento), a torre do elevador, a
 * MOEGA e a ESTEIRA até o alto da torre; no cimento, o FORNO deitado nos pilares e o pó cinza no chão;</li>
 * <li>SUBESTAÇÃO: o cascalho, o alambrado, os TRANSFORMADORES (as aletas, os isoladores), os PÓRTICOS com as correntes e os barramentos,
 * a TORRE de transmissão e a casa de comando;</li>
 * <li>a ENTRADA do distrito: a guarita, a cancela, o escritório (de 2 a 3 andares, as janelas em fita), o refeitório, a caixa d'água
 * elevada (vazia) e o estacionamento.</li>
 * </ul>
 * Em todo lote: a DOCA (os pallets, os tambores, os pneus, os contêineres) e as listras amarelas e pretas no chão (listra, nunca
 * palavra). O ESTRAGO pelo estado do lote (de 0 a 1, o que sobrou): as telhas e os vidros que faltam, a chapa arrancada, o canto do
 * prédio desabado, a chaminé partida, o silo rachado, o tanque amassado; o que soltou no ar sai no suporte da Obra (nada voando). Sem
 * água (os tanques, a bacia e a caixa d'água vazios), sem fogo, sem letreiro.
 */
public final class Desenhos {
	/** A altura da obra de um lote (a chaminé mais alta, 50, e a torre de transmissão, 36, cabem). */
	public static final int ALTURA = 60;

	/** Um veículo pedido pelo desenho: o tipo (o nome do TipoDeCarro do mod Carros), o meio (u, v contínuos) e a frente (0 a 3). */
	public record Veiculo(String tipo, double u, double v, int face) {
	}

	/** Um MARCO do desenho (para a câmera do dev): o nome da coisa, o meio dela (u, v contínuos) e a altura dela. */
	public record Marco(String nome, double u, double v, int altura) {
	}

	/** O que o desenho de um lote devolve além dos blocos: os veículos, os marcos e a descrição. */
	public record Lote(Obra.Pronta obra, List<Veiculo> veiculos, List<Marco> marcos, String descricao) {
	}

	private Desenhos() {
	}

	/** O lote da planta do tipo, de U × V, com a semente e o estado. */
	public static Lote planta(TipoDePlanta tipo, int lu, int lv, long semente, double estado) {
		return planta(tipo, lu, lv, semente, estado, true);
	}

	/** O mesmo; sem a subestação da planta só na prova do limite (o PlantaDaIndustriaTest: o resto do lote sai igual). */
	static Lote planta(TipoDePlanta tipo, int lu, int lv, long semente, double estado, boolean comSubestacao) {
		return planta(tipo, lu, lv, semente, estado, comSubestacao, false);
	}

	/** O lote da planta com o SAQUE DO COBRE (a frente 3O: a PlantaDaIndustria escolhe no máximo um lote por distrito). */
	public static Lote plantaComSaque(TipoDePlanta tipo, int lu, int lv, long semente, double estado) {
		return planta(tipo, lu, lv, semente, estado, true, true);
	}

	static Lote planta(TipoDePlanta tipo, int lu, int lv, long semente, double estado, boolean comSubestacao, boolean saque) {
		Obra o = new Obra(lu, ALTURA, lv, semente);
		SplittableRandom r = new SplittableRandom(semente);
		List<Veiculo> veiculos = new ArrayList<>();
		List<Marco> marcos = new ArrayList<>();
		String descricao = switch (tipo) {
			case METALURGICA -> metalurgica(o, r, estado, veiculos, marcos);
			case QUIMICA -> quimica(o, r, estado, veiculos, marcos);
			case SILOS -> silos(o, r, estado, veiculos, marcos);
			case SUBESTACAO -> subestacao(o, r, estado, veiculos, marcos);
			case ARMAZEM -> armazem(o, r, estado, veiculos, marcos);
		};
		if (tipo != TipoDePlanta.SUBESTACAO) {
			preencher(o, r, estado, veiculos);
		}
		if (comSubestacao && (tipo == TipoDePlanta.METALURGICA || tipo == TipoDePlanta.QUIMICA || tipo == TipoDePlanta.SILOS)) {
			// a subestação da planta (a atualização de variação, a frente 1E): a última peça, num sorteio próprio (nunca o r do lote)
			subestacaoDaPlanta(o, semente, estado, veiculos, marcos);
		}
		o.suporte();
		if (RegraDa3O.ativa()) {
			// a indústria por fora da 3O (a decoração parte 3, 31/10/2026): depois do suporte, num sorteio próprio e só no vazio; o segundo
			// suporte só pode tirar o que ela pôs (o de antes já estava preso)
			Obras3O.noLote(o, tipo, semente, estado, veiculos, marcos, saque);
			o.suporte();
		}
		// a 4R (a decoração parte 3, a onda 4, 10/11/2026): o tombador, o barrilete e os fardos, depois da 3O, no vazio e com o sorteio próprio;
		// sem o suporte depois (a plataforma erguida sobe em degraus: as células dela se encostam pela quina); nada na regra de antes
		Industria4R.noLote(o, tipo, semente, marcos);
		return new Lote(o.compactar(), List.copyOf(veiculos), List.copyOf(marcos), descricao);
	}

	// ============================================================================================== a metalúrgica
	private static String metalurgica(Obra o, SplittableRandom r, double estado, List<Veiculo> veiculos, List<Marco> marcos) {
		int lu = o.lu;
		int lv = o.lv;
		boolean forno = lv >= 72 && lu >= 68 && r.nextDouble() < 0.6;
		int fundoDeTras = forno ? 30 : 20;
		int dente = r.nextBoolean() ? 6 : 8;
		int fundo = Math.max(2 * dente, (lv - 8 - fundoDeTras) / dente * dente);
		int u0 = 4;
		int w = lu - 8;
		int v0 = 7;
		Material base = r.nextBoolean() ? Material.TIJOLO : Material.CONCRETO;
		galpaoSerra(o, u0, v0, w, fundo, 8, dente, base, r, estado);
		marcos.add(new Marco("galpao", u0 + w / 2.0, v0 + fundo / 2.0, 11));
		// a doca da frente: os pallets, os tambores e a empilhadeira, entre a rua e o portão
		listras(o, u0, 1, u0 + w - 1, 2);
		pallets(o, u0 + 2, 3, 6, 2, r);
		tambores(o, u0 + w - 9, 3, 5, r);
		veiculos.add(new Veiculo("EMPILHADEIRA", u0 + 11.5, 4.5, r.nextInt(4)));
		veiculos.add(new Veiculo(r.nextBoolean() ? "CAMINHAO_ABERTO" : "CAMINHAO_BAU", u0 + w / 2.0 + 6, 4.0, r.nextBoolean() ? 1 : 3));
		// o fundo: a chaminé e o alto-forno ou o pátio de sucata
		int vt = v0 + fundo + 3;
		int chU = forno ? lu - 8 : 8 + r.nextInt(Math.max(1, lu / 3));
		int chV = vt + 7;
		int altura = 32 + r.nextInt(17);
		boolean partida = r.nextDouble() < 0.35 + 0.5 * (1 - estado);
		// o pedaço caído vai para o lado mais livre: ao longo de u, longe da borda; com o alto-forno, para o fundo (+v)
		int queda = forno ? 2 : chU < lu / 2 ? 1 : 3;
		int livre = forno ? lv - 2 - chV : chU < lu / 2 ? lu - 2 - chU : chU - 2;
		chamine(o, chU, chV, altura, partida, queda, livre, r);
		marcos.add(new Marco("chamine", chU + 0.5, chV + 0.5, altura / 2));
		if (forno) {
			int cu = 30;
			int cv = vt + 8;
			altoForno(o, cu, cv, r, estado);
			marcos.add(new Marco("alto_forno", cu + 0.5, cv + 0.5, 16));
			listras(o, 2, vt, 6, vt + 4);
		} else {
			int s0 = chU < lu / 2 ? chU + (partida ? 30 : 8) : 4;
			int s1 = chU < lu / 2 ? lu - 4 : chU - (partida ? 30 : 8);
			if (s1 - s0 > 8) {
				sucata(o, s0, vt + 2, s1, Math.min(lv - 3, vt + 14), r);
				conteineres(o, s0, Math.min(lv - 4, vt + 15), s1, r, 2);
			}
		}
		return String.format(java.util.Locale.ROOT, "metalúrgica: o galpão de dente de serra %d x %d (dente %d), a chaminé de %d%s%s", w, fundo, dente,
				altura, partida ? " partida" : "", forno ? ", o alto-forno" : ", o pátio de sucata");
	}

	/**
	 * O GALPÃO DE DENTE DE SERRA de w × fundo a partir de (u0, v0): as paredes (a base de 2 fiadas e a chapa até hw, a faixa de janelas
	 * nas laterais), os portões na frente, os pilares e as vigas sob cada dente, o telhado em serra (a escada de telha descendo para o
	 * fundo, o vidro na face de pé virada para a rua), as empenas, a ponte rolante com a corrente, as máquinas; o estrago (as telhas e os
	 * vidros que faltam em manchas, a chapa arrancada, o fundo desabado no estado baixo).
	 */
	static void galpaoSerra(Obra o, int u0, int v0, int w, int fundo, int hw, int dente, Material base, SplittableRandom r, double estado) {
		int u1 = u0 + w - 1;
		int v1 = v0 + fundo - 1;
		double falta = 1 - estado;
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				o.por(u, 0, v, o.dado(u, 0, v, 1) < 0.2 + falta * 0.3 ? Material.CONCRETO_RACHADO : Material.CONCRETO);
			}
		}
		// as paredes
		for (int y = 1; y <= hw; y++) {
			for (int u = u0; u <= u1; u++) {
				for (int v : new int[] {v0, v1}) {
					o.por(u, y, v, parede(o, u, y, v, base, falta));
				}
			}
			for (int v = v0; v <= v1; v++) {
				for (int u : new int[] {u0, u1}) {
					boolean janela = y >= hw - 3 && y <= hw - 2 && (v - v0) % 3 != 0;
					o.por(u, y, v, janela ? vidro(o, u, y, v, falta) : parede(o, u, y, v, base, falta), janela ? 2 : 0);
				}
			}
		}
		// os portões na frente (5 de largura, 6 de altura), um aberto às vezes
		int portoes = w >= 60 ? 3 : 2;
		for (int k = 1; k <= portoes; k++) {
			int pu = u0 + w * k / (portoes + 1) - 2;
			boolean aberto = r.nextDouble() < 0.4;
			for (int u = pu; u < pu + 5; u++) {
				for (int y = 1; y <= 6; y++) {
					o.por(u, y, v0, aberto || o.dado(u, y, v0, 2) < falta * 0.4 ? Material.NADA : Material.PORTAO, 0);
				}
			}
		}
		// os dentes
		int dentes = fundo / dente;
		int desabados = estado < 0.45 ? 1 + r.nextInt(Math.max(1, dentes / 3)) : 0;
		for (int k = 0; k < dentes; k++) {
			int vk = v0 + k * dente;
			boolean desabado = k >= dentes - desabados;
			for (int j = 0; j < dente; j++) {
				int v = vk + j;
				if (v > v1) {
					break;
				}
				int y = hw + 3 - j * 3 / dente;
				for (int u = u0; u <= u1; u++) {
					if (desabado) {
						continue;
					}
					// as manchas sem telha: o dado grosso (de 6 em 6) e o fino
					boolean buraco = o.dado(u / 6, 7, v / 6, 3) < falta * 0.8 && o.dado(u, y, v, 4) < 0.85;
					if (!buraco) {
						o.por(u, y, v, Material.ESCADA_TELHA, 0);
					}
					if (j == 0 && u > u0 && u < u1) {
						o.por(u, hw + 1, v, vidro(o, u, hw + 1, v, falta), 0);
						o.por(u, hw + 2, v, vidro(o, u, hw + 2, v, falta), 0);
					}
				}
				// as empenas: a chapa até a serra
				for (int u : new int[] {u0, u1}) {
					for (int yy = hw + 1; yy < y; yy++) {
						if (!desabado) {
							o.por(u, yy, v, parede(o, u, yy, v, Material.CHAPA, falta));
						}
					}
				}
			}
			// a viga sob o dente e os pilares
			for (int u = u0; u <= u1; u++) {
				if (!desabado || o.dado(u, hw, vk, 5) < 0.3) {
					o.por(u, hw, vk, Material.VIGA, 0);
				}
			}
			for (int u = u0 + 8; u < u1; u += 8) {
				for (int y = 1; y < hw; y++) {
					o.por(u, y, vk, Material.VIGA, 1);
				}
			}
			if (desabado) {
				// o entulho do telhado que caiu: as telhas, a chapa e as vigas no chão
				for (int u = u0 + 1; u < u1; u++) {
					for (int v = vk; v < Math.min(v1, vk + dente); v++) {
						double d = o.dado(u, 1, v, 6);
						if (d < 0.35) {
							o.por(u, 1, v, d < 0.12 ? Material.CHAPA : d < 0.25 ? Material.LAJE_TELHA : Material.LAJE_ENTULHO);
						} else if (d < 0.38) {
							o.por(u, 1, v, Material.VIGA, 0);
						}
					}
				}
				for (int y = 4; y <= hw; y++) {
					for (int v = vk; v < Math.min(v1 + 1, vk + dente); v++) {
						if (o.dado(u0, y, v, 8) < 0.6) {
							o.tirar(u0, y, v);
						}
						if (o.dado(u1, y, v, 8) < 0.6) {
							o.tirar(u1, y, v);
						}
					}
				}
			}
		}
		// a ponte rolante: os trilhos ao longo de v, a ponte ao longo de u, a corrente com o gancho
		int vp = v0 + 2 + r.nextInt(Math.max(1, fundo - 4));
		for (int v = v0 + 1; v < v1; v++) {
			o.por(u0 + 1, hw - 1, v, Material.VIGA, 2);
			o.por(u1 - 1, hw - 1, v, Material.VIGA, 2);
		}
		for (int u = u0 + 1; u <= u1 - 1; u++) {
			o.por(u, hw - 1, vp, Material.VIGA, 0);
		}
		int ug = u0 + 3 + r.nextInt(Math.max(1, w - 6));
		for (int y = hw - 2; y >= hw - 4; y--) {
			o.por(ug, y, vp, Material.CORRENTE, 1);
		}
		o.por(ug, hw - 5, vp, Material.CHAPA);
		// as máquinas (as caixas de chapa em fila) e o entulho do chão
		for (int u = u0 + 4; u < u1 - 4; u += 7) {
			for (int v = v0 + 5; v < v1 - 4; v += 9) {
				if (o.dado(u, 0, v, 9) < 0.55) {
					o.caixa(u, 1, v, u + 1, 2, v + 2, Material.CHAPA);
					o.por(u + 1, 3, v + 1, Material.GRADE, 0);
				}
			}
		}
		for (int u = u0 + 1; u < u1; u++) {
			for (int v = v0 + 1; v < v1; v++) {
				if (!o.em(u, 1, v).solido() && o.dado(u, 1, v, 10) < 0.02 + falta * 0.05) {
					o.por(u, 1, v, o.dado(u, 2, v, 10) < 0.5 ? Material.LAJE_ENTULHO : Material.LAJE_TELHA);
				}
			}
		}
	}

	/** A parede: a base de 2 fiadas e a chapa em cima; com o estrago, a chapa que falta (em manchas de 4) e a base rachada. */
	public static Material parede(Obra o, int u, int y, int v, Material base, double falta) {
		if (y <= 2) {
			return base == Material.CONCRETO && o.dado(u, y, v, 11) < falta * 0.5 ? Material.CONCRETO_RACHADO : base;
		}
		boolean buraco = o.dado(u / 4, y / 3, v / 4, 12) < falta * 0.45 && o.dado(u, y, v, 13) < 0.8;
		return buraco ? Material.NADA : base == Material.CHAPA || y > 2 ? Material.CHAPA : base;
	}

	/** O vidro: o sujo, o quebrado ou nenhum, pelo estado. */
	public static Material vidro(Obra o, int u, int y, int v, double falta) {
		double d = o.dado(u, y, v, 14);
		return d < 0.25 + falta * 0.5 ? Material.NADA : d < 0.55 + falta * 0.3 ? Material.VIDRO_QUEBRADO : Material.VIDRO;
	}

	/**
	 * A CHAMINÉ de tijolo de pé em (cu, cv): a base de concreto, o fuste (raio 3 até 40% e 2 em cima), o anel de concreto no alto; partida,
	 * o alto irregular a 45% a 65% da altura e o pedaço caído deitado no chão para o lado 'queda' (1 +u, 3 −u, 2 +v, 0 −v), em gomos, no
	 * máximo até 'livre' blocos do meio.
	 */
	static void chamine(Obra o, int cu, int cv, int altura, boolean partida, int queda, int livre, SplittableRandom r) {
		o.caixa(cu - 3, 0, cv - 3, cu + 3, 2, cv + 3, Material.CONCRETO);
		int topo = partida ? (int) (altura * (0.45 + 0.2 * r.nextDouble())) : altura;
		for (int y = 3; y <= topo; y++) {
			int raio = y < altura * 0.4 ? 3 : 2;
			// o ombro: onde o fuste afina, o anel de baixo fecha até o de cima (sem ele, o de cima não encosta no de baixo)
			int fora = y - 1 < altura * 0.4 ? 3 : 2;
			Material m = !partida && y >= topo - 1 ? Material.CONCRETO : Material.TIJOLO;
			for (int du = -fora; du <= fora; du++) {
				for (int dv = -fora; dv <= fora; dv++) {
					if (!Obra.noDisco(du, dv, fora) || Obra.noDisco(du, dv, raio - 1)) {
						continue;
					}
					if (partida && y > topo - 4 && o.dado(cu + du, y, cv + dv, 15) < (y - topo + 4) / 5.0) {
						continue;
					}
					o.por(cu + du, y, cv + dv, m);
				}
			}
		}
		if (!partida) {
			return;
		}
		// o pedaço caído: o fuste deitado, em gomos, com o entulho em volta
		int comprimento = Math.min((int) ((altura - topo) * 0.8), livre - 8);
		int du = queda == 1 ? 1 : queda == 3 ? -1 : 0;
		int dv = queda == 2 ? 1 : queda == 0 ? -1 : 0;
		int inicio = 6;
		for (int i = 0; i < comprimento; i++) {
			if (o.dado(i, 0, 0, 16) < 0.12) {
				continue;
			}
			int pu = cu + du * (inicio + i);
			int pv = cv + dv * (inicio + i);
			for (int a = -2; a <= 2; a++) {
				for (int b = -2; b <= 2; b++) {
					if (!Obra.noDisco(a, b, 2) || Obra.noDisco(a, b, 1)) {
						continue;
					}
					int y = 3 + b;
					if (y < 1 || o.dado(pu + a, y, pv, 17) < 0.15) {
						continue;
					}
					if (du != 0) {
						o.por(pu, y, pv + a, Material.TIJOLO);
					} else {
						o.por(pu + a, y, pv, Material.TIJOLO);
					}
				}
			}
		}
		for (int k = 0; k < 40; k++) {
			int pu = cu + du * (4 + r.nextInt(Math.max(1, comprimento + 4))) + (du == 0 ? r.nextInt(9) - 4 : r.nextInt(5) - 2);
			int pv = cv + dv * (4 + r.nextInt(Math.max(1, comprimento + 4))) + (dv == 0 ? r.nextInt(9) - 4 : r.nextInt(5) - 2);
			o.porSeVazio(pu, 1, pv, r.nextBoolean() ? Material.ENTULHO : Material.LAJE_ENTULHO, 0);
		}
	}

	/**
	 * O ALTO-FORNO frio em (cu, cv): o cadinho de concreto, o casco de chapa afinando para cima, as plataformas de grade, o alto com as
	 * tubulações descendo ao coletor de pó (nos pés de viga), os três regeneradores atrás (os cilindros com a cúpula), o tubo do ar quente
	 * e a ESTEIRA inclinada do carregamento chegando ao alto pelo lado −u.
	 */
	static void altoForno(Obra o, int cu, int cv, SplittableRandom r, double estado) {
		double falta = 1 - estado;
		o.cilindro(cu, cv, 6, 0, 0, Material.CONCRETO, false, false);
		o.cilindro(cu, cv, 5, 1, 4, Material.CONCRETO, true, false);
		for (int y = 5; y <= 30; y++) {
			int raio = y <= 18 ? 5 : y <= 25 ? 4 : 3;
			int antes = y - 1 <= 18 ? 5 : y - 1 <= 25 ? 4 : 3;
			for (int du = -antes; du <= antes; du++) {
				for (int dv = -antes; dv <= antes; dv++) {
					boolean ombro = antes != raio;
					if (Obra.noDisco(du, dv, antes) && !Obra.noDisco(du, dv, raio - 1) && (ombro || o.dado(cu + du, y, cv + dv, 18) > falta * 0.15)) {
						o.por(cu + du, y, cv + dv, Material.CHAPA);
					}
				}
			}
		}
		o.cilindro(cu, cv, 3, 31, 31, Material.CHAPA, false, false);
		// as plataformas de grade em volta (y 12 e 20) e a do alto, com o guarda-corpo
		for (int py : new int[] {12, 20}) {
			int raio = py == 12 ? 7 : 6;
			for (int du = -raio; du <= raio; du++) {
				for (int dv = -raio; dv <= raio; dv++) {
					if (Obra.noDisco(du, dv, raio) && !Obra.noDisco(du, dv, raio - 2)) {
						o.porSeVazio(cu + du, py, cv + dv, Material.GRADE_DE_PISO, 0);
					}
				}
			}
		}
		for (int du = -4; du <= 4; du++) {
			for (int dv = -4; dv <= 4; dv++) {
				o.porSeVazio(cu + du, 31, cv + dv, Material.GRADE_DE_PISO, 0);
				if (Math.abs(du) == 4 || Math.abs(dv) == 4) {
					o.por(cu + du, 32, cv + dv, Material.GRADE, Math.abs(dv) == 4 ? 0 : 2);
				}
			}
		}
		// as tubulações do alto até o coletor de pó (+u)
		for (int y = 32; y <= 37; y++) {
			o.por(cu + 2, y, cv, Material.TUBO, 1);
			o.por(cu - 2, y, cv, Material.TUBO, 1);
		}
		for (int u = cu - 2; u <= cu + 10; u++) {
			o.por(u, 38, cv, Material.TUBO, 0);
		}
		for (int y = 21; y <= 37; y++) {
			o.por(cu + 10, y, cv, Material.TUBO, 1);
		}
		int pu = cu + 10;
		o.cilindro(pu, cv, 2, 9, 20, Material.CHAPA, true, true);
		o.cilindro(pu, cv, 2, 9, 9, Material.CHAPA, false, false);
		o.por(pu, 8, cv, Material.CHAPA);
		for (int a : new int[] {-1, 1}) {
			for (int b : new int[] {-1, 1}) {
				for (int y = 1; y <= 8; y++) {
					o.por(pu + a, y, cv + b, Material.VIGA, 1);
				}
			}
		}
		// os três regeneradores atrás (+v), a cúpula e o tubo do ar quente
		for (int k = -1; k <= 1; k++) {
			int ru = cu + 7 * k;
			int rv = cv + 10;
			o.cilindro(ru, rv, 3, 1, 22, Material.CHAPA, true, false);
			o.cilindro(ru, rv, 3, 23, 23, Material.CHAPA, false, false);
			o.cilindro(ru, rv, 2, 24, 24, Material.CHAPA, false, false);
			o.cilindro(ru, rv, 1, 25, 25, Material.CHAPA, false, false);
		}
		for (int u = cu - 7; u <= cu + 7; u++) {
			o.por(u, 12, cv + 6, Material.TUBO, 0);
		}
		for (int v = cv + 4; v <= cv + 6; v++) {
			o.por(cu, 12, v, Material.TUBO, 2);
		}
		// a esteira inclinada do carregamento, do chão (−u) ao alto
		esteira(o, cu - 26, 1, cv, cu - 4, 31, cv, true);
		// a moega do pé da esteira
		moega(o, cu - 30, cv - 2);
	}

	/**
	 * A ESTEIRA reta de (ua, ya, va) a (ub, yb, vb), ao longo de u ('emU') ou de v: a correia de chapa, o guarda-corpo dos dois lados e
	 * os pés de viga a cada 5 passos até o chão.
	 */
	static void esteira(Obra o, int ua, int ya, int va, int ub, int yb, int vb, boolean emU) {
		int n = emU ? Math.abs(ub - ua) : Math.abs(vb - va);
		for (int i = 0; i <= n; i++) {
			double t = n == 0 ? 0 : (double) i / n;
			int u = (int) Math.round(ua + (ub - ua) * t);
			int v = (int) Math.round(va + (vb - va) * t);
			int y = (int) Math.round(ya + (yb - ya) * t);
			int yAntes = i == 0 ? y : (int) Math.round(ya + (yb - ya) * (double) (i - 1) / n);
			for (int yy = Math.min(y, yAntes); yy <= y; yy++) {
				o.por(u, yy, v, Material.CHAPA);
			}
			if (emU) {
				o.porSeVazio(u, y + 1, v - 1, Material.GRADE, 0);
				o.porSeVazio(u, y + 1, v + 1, Material.GRADE, 0);
			} else {
				o.porSeVazio(u - 1, y + 1, v, Material.GRADE, 2);
				o.porSeVazio(u + 1, y + 1, v, Material.GRADE, 2);
			}
			if (i % 5 == 2 && y > 2) {
				for (int yy = 1; yy < y; yy++) {
					if (emU) {
						o.porSeVazio(u, yy, v - 1, Material.VIGA, 1);
						o.porSeVazio(u, yy, v + 1, Material.VIGA, 1);
					} else {
						o.porSeVazio(u - 1, yy, v, Material.VIGA, 1);
						o.porSeVazio(u + 1, yy, v, Material.VIGA, 1);
					}
				}
			}
		}
	}

	/** A MOEGA em (u0, v0): o funil de chapa (4 × 4, o fundo afunilado) nos quatro pés de viga. */
	static void moega(Obra o, int u0, int v0) {
		for (int a : new int[] {0, 3}) {
			for (int b : new int[] {0, 3}) {
				for (int y = 1; y <= 4; y++) {
					o.por(u0 + a, y, v0 + b, Material.VIGA, 1);
				}
			}
		}
		o.caixa(u0 + 1, 4, v0 + 1, u0 + 2, 4, v0 + 2, Material.CHAPA);
		o.paredes(u0, 5, v0, u0 + 3, 7, v0 + 3, Material.CHAPA);
	}

	/** O pátio de SUCATA em [u0, u1] × [v0, v1]: os montes de chapa, de viga, de vergalhão e de entulho (até 3 de altura). */
	public static void sucata(Obra o, int u0, int v0, int u1, int v1, SplittableRandom r) {
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				o.por(u, 0, v, Material.CASCALHO);
				double n = o.dado(u / 4, 0, v / 4, 19) * 0.7 + o.dado(u, 0, v, 20) * 0.3;
				int h = n < 0.45 ? 0 : n < 0.65 ? 1 : n < 0.82 ? 2 : 3;
				for (int y = 1; y <= h; y++) {
					double d = o.dado(u, y, v, 21);
					o.por(u, y, v, d < 0.45 ? Material.CHAPA : d < 0.6 ? Material.VIGA : d < 0.8 ? Material.ENTULHO : Material.TAMBOR, d < 0.6 ? r.nextInt(2) * 2 : 0);
				}
			}
		}
	}

	// ============================================================================================== a química
	private static String quimica(Obra o, SplittableRandom r, double estado, List<Veiculo> veiculos, List<Marco> marcos) {
		int lu = o.lu;
		int lv = o.lv;
		double falta = 1 - estado;
		// a bacia dos tanques no fundo
		int bv0 = lv / 2 + 2;
		int bv1 = lv - 4;
		int bu0 = 4;
		int bu1 = lu - 5;
		bacia(o, bu0, bv0, bu1, bv1);
		marcos.add(new Marco("tanques", (bu0 + bu1) / 2.0, (bv0 + bv1) / 2.0, 6));
		int raio = 4 + r.nextInt(3);
		int passo = 2 * raio + 5;
		int tanques = 0;
		for (int cu = bu0 + raio + 3; cu + raio + 2 <= bu1; cu += passo) {
			for (int cv = bv0 + raio + 3; cv + raio + 2 <= bv1; cv += passo) {
				int h = 6 + r.nextInt(7);
				tanque(o, cu, cv, raio, h, falta, r);
				tanques++;
			}
		}
		// a tubovia entre o fundo e a frente, ao longo de u
		int tv = bv0 - 6;
		tubovia(o, 4, lu - 5, tv, 6, falta);
		// as torres de processo e o flare na frente
		int torres = 2 + r.nextInt(3);
		int maisAlta = 0;
		for (int k = 0; k < torres; k++) {
			int cu = 10 + k * Math.max(8, (lu - 34) / Math.max(1, torres));
			int cv = 12 + r.nextInt(Math.max(1, tv - 20));
			int rr = r.nextDouble() < 0.6 ? 1 : 2;
			int h = 22 + r.nextInt(19);
			maisAlta = Math.max(maisAlta, h);
			torre(o, cu, cv, rr, h, falta);
			if (k == 0) {
				marcos.add(new Marco("torre", cu + 0.5, cv + 0.5, h / 2));
			}
			// o tubo da torre até a tubovia
			for (int v = cv + rr + 1; v < tv - 2; v++) {
				o.porSeVazio(cu, 7, v, Material.TUBO, 2);
			}
			for (int y = 1; y <= 6; y++) {
				o.porSeVazio(cu, y, tv - 3, Material.VIGA, 1);
			}
		}
		// os tanques deitados nos berços
		int du0 = lu - 24;
		for (int k = 0; k < 2; k++) {
			tanqueDeitado(o, du0, Math.min(lu - 11, du0 + 12 + r.nextInt(5)), 8 + 6 * k, 2);
		}
		int fu = lu - 7;
		int fv = 4 + r.nextInt(3);
		flare(o, fu, fv, 30 + r.nextInt(11));
		marcos.add(new Marco("flare", fu + 0.5, fv + 0.5, 18));
		// a cobertura do carregamento (os pilares e a laje de chapa) com o caminhão-tanque
		int cu0 = 4;
		for (int a : new int[] {0, 9}) {
			for (int b : new int[] {1, 6}) {
				for (int y = 1; y <= 5; y++) {
					o.por(cu0 + a, y, b, Material.VIGA, 1);
				}
			}
		}
		for (int u = cu0; u <= cu0 + 9; u++) {
			for (int v = 1; v <= 6; v++) {
				if (o.dado(u, 6, v, 22) > falta * 0.5) {
					o.por(u, 6, v, Material.CHAPA);
				}
			}
		}
		for (int y = 3; y <= 5; y++) {
			o.por(cu0 + 4, y, 6, Material.TUBO, 1);
		}
		listras(o, cu0, 0, cu0 + 9, 0);
		veiculos.add(new Veiculo("CAMINHAO_TANQUE", cu0 + 5.0, 3.6, r.nextBoolean() ? 1 : 3));
		tambores(o, cu0 + 12, 2, 7, r);
		pallets(o, cu0 + 12, 6, 3, 1, r);
		return String.format(java.util.Locale.ROOT, "química: %d tanques de raio %d na bacia seca, %d torres (a mais alta %d), a tubovia, o flare", tanques, raio,
				torres, maisAlta);
	}

	/** A BACIA de contenção seca: o muro baixo de concreto (2 de altura) e o chão de concreto rachado dentro. */
	static void bacia(Obra o, int u0, int v0, int u1, int v1) {
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				o.por(u, 0, v, o.dado(u, 0, v, 23) < 0.4 ? Material.CONCRETO_RACHADO : Material.CONCRETO);
			}
		}
		o.paredes(u0, 1, v0, u1, 2, v1, Material.CONCRETO);
		// a escada de concreto por cima do muro, na frente
		o.por((u0 + u1) / 2, 1, v0 - 1, Material.ESCADA_CONCRETO, 2);
	}

	/**
	 * O TANQUE de pé em (cu, cv), de raio r e altura h: a casca de chapa, o teto (o disco e o cone baixo), a base de concreto, a escada
	 * de mão e o guarda-corpo; amassado (pelo estado): a chapa de um lado empurrada para dentro.
	 */
	static void tanque(Obra o, int cu, int cv, int raio, int h, double falta, SplittableRandom r) {
		o.cilindro(cu, cv, raio + 1, 0, 0, Material.CONCRETO, false, false);
		o.cilindro(cu, cv, raio, 1, h, Material.CHAPA, true, false);
		o.cilindro(cu, cv, raio, h + 1, h + 1, Material.CHAPA, false, false);
		if (raio >= 4) {
			o.cilindro(cu, cv, raio - 2, h + 2, h + 2, Material.CHAPA, false, false);
		}
		for (int y = 1; y <= h + 1; y++) {
			o.por(cu, y, cv - raio - 1, Material.ESCADA_DE_MAO, 0);
		}
		if (r.nextDouble() < 0.3 + falta * 0.6) {
			// o amassado: um lado (+u ou −u) para dentro, numa altura sorteada
			int lado = r.nextBoolean() ? 1 : -1;
			int ym = 2 + r.nextInt(Math.max(1, h - 3));
			for (int y = ym - 1; y <= ym + 1; y++) {
				for (int dv = -1; dv <= 1; dv++) {
					int u = cu + lado * raio;
					if (o.em(u, y, cv + dv) == Material.CHAPA) {
						o.tirar(u, y, cv + dv);
						o.por(u - lado, y, cv + dv, Material.CHAPA);
					}
				}
			}
		}
	}

	/** O TANQUE DEITADO ao longo de u, de u0 a u1, no v 'cv', de raio r, nos berços de concreto das pontas. */
	static void tanqueDeitado(Obra o, int u0, int u1, int cv, int raio) {
		int cy = raio + 2;
		o.cilindroEmU(u0, u1, cy, cv, raio, Material.CHAPA);
		for (int u : new int[] {u0 + 2, u1 - 2}) {
			for (int v = cv - raio + 1; v <= cv + raio - 1; v++) {
				for (int y = 1; y <= 1 + (Math.abs(v - cv) == raio - 1 ? 1 : 0); y++) {
					o.por(u, y, v, Material.CONCRETO);
				}
			}
		}
	}

	/**
	 * A TORRE de processo em (cu, cv), de raio r (1 ou 2) e altura h: a saia de concreto, a coluna de chapa, as plataformas de grade a
	 * cada 8 com o guarda-corpo, a escada de mão na frente e o topo.
	 */
	static void torre(Obra o, int cu, int cv, int raio, int h, double falta) {
		o.cilindro(cu, cv, raio + 1, 0, 0, Material.CONCRETO, false, false);
		o.cilindro(cu, cv, raio, 1, 3, Material.CONCRETO, false, false);
		o.cilindro(cu, cv, raio, 4, h, Material.CHAPA, false, false);
		for (int py = 8; py < h - 2; py += 8) {
			for (int du = -raio - 2; du <= raio + 2; du++) {
				for (int dv = -raio - 2; dv <= raio + 2; dv++) {
					boolean anel = Math.max(Math.abs(du), Math.abs(dv)) > raio;
					if (!anel) {
						continue;
					}
					if (o.dado(cu + du, py, cv + dv, 24) < falta * 0.35) {
						continue;
					}
					o.porSeVazio(cu + du, py, cv + dv, Material.GRADE_DE_PISO, 0);
					if (Math.max(Math.abs(du), Math.abs(dv)) == raio + 2) {
						o.porSeVazio(cu + du, py + 1, cv + dv, Material.GRADE, Math.abs(dv) == raio + 2 ? 0 : 2);
					}
				}
			}
		}
		for (int y = 1; y <= h; y++) {
			o.por(cu, y, cv - raio - 1, Material.ESCADA_DE_MAO, 0);
		}
		o.por(cu, h + 1, cv, Material.TUBO, 1);
		o.por(cu, h + 2, cv, Material.TUBO, 1);
	}

	/**
	 * A TUBOVIA ao longo de u (de u0 a u1) no v 'cv', de altura h: os pórticos de viga a cada 6 (as pernas, a travessa em h e em h + 3),
	 * os tubos (três em cima da travessa de baixo, dois na de cima); o estrago tira gomos dos tubos.
	 */
	static void tubovia(Obra o, int u0, int u1, int cv, int h, double falta) {
		for (int u = u0; u <= u1; u += 6) {
			for (int y = 1; y <= h + 3; y++) {
				o.por(u, y, cv - 2, Material.VIGA, 1);
				o.por(u, y, cv + 2, Material.VIGA, 1);
			}
			for (int v = cv - 1; v <= cv + 1; v++) {
				o.por(u, h, v, Material.VIGA, 2);
				o.por(u, h + 3, v, Material.VIGA, 2);
			}
			o.por(u, 0, cv - 2, Material.CONCRETO);
			o.por(u, 0, cv + 2, Material.CONCRETO);
		}
		for (int u = u0; u <= u1; u++) {
			boolean gomo = o.dado(u / 5, h, cv, 25) < falta * 0.35;
			for (int v = cv - 1; v <= cv + 1; v++) {
				if (!gomo || v == cv) {
					o.porSeVazio(u, h + 1, v, Material.TUBO, 0);
				}
			}
			if (!gomo) {
				o.porSeVazio(u, h + 4, cv - 1, Material.TUBO, 0);
				o.porSeVazio(u, h + 4, cv + 1, Material.TUBO, 0);
			}
		}
	}

	/** O mastro do FLARE apagado em (cu, cv): a treliça de 3 × 3 (as pernas de viga, as treliças nas faces), a plataforma e a ponta. */
	static void flare(Obra o, int cu, int cv, int h) {
		o.caixa(cu - 2, 0, cv - 2, cu + 2, 0, cv + 2, Material.CONCRETO);
		for (int y = 1; y <= h; y++) {
			for (int a : new int[] {-1, 1}) {
				for (int b : new int[] {-1, 1}) {
					o.por(cu + a, y, cv + b, Material.VIGA, 1);
				}
			}
			Material t = y % 2 == 0 ? Material.TRELICA_SOBE : Material.TRELICA_DESCE;
			o.por(cu, y, cv - 1, t, 0);
			o.por(cu, y, cv + 1, t, 0);
			o.por(cu - 1, y, cv, t, 2);
			o.por(cu + 1, y, cv, t, 2);
		}
		for (int a = -2; a <= 2; a++) {
			for (int b = -2; b <= 2; b++) {
				o.porSeVazio(cu + a, h, cv + b, Material.GRADE_DE_PISO, 0);
			}
		}
		for (int y = h + 1; y <= h + 4; y++) {
			o.por(cu, y, cv, Material.TUBO, 1);
		}
		o.por(cu, h + 5, cv, Material.CHAPA);
	}

	// ============================================================================================== os silos
	private static String silos(Obra o, SplittableRandom r, double estado, List<Veiculo> veiculos, List<Marco> marcos) {
		int lu = o.lu;
		int lv = o.lv;
		double falta = 1 - estado;
		boolean cimento = r.nextBoolean();
		int raio = 3;
		int diametro = 2 * raio + 1;
		int nu = Math.max(2, Math.min(5, (lu - 30) / diametro));
		int nv = lv >= 76 ? 3 : 2;
		int h = 20 + r.nextInt(11);
		int su0 = 6;
		int sv0 = lv - 6 - nv * diametro;
		Material m = cimento ? Material.CONCRETO : Material.CHAPA;
		int rachado = r.nextDouble() < 0.3 + falta * 0.5 ? r.nextInt(nu * nv) : -1;
		int k = 0;
		for (int i = 0; i < nu; i++) {
			for (int j = 0; j < nv; j++) {
				int cu = su0 + raio + i * diametro;
				int cv = sv0 + raio + j * diametro;
				silo(o, cu, cv, raio, h, m, !cimento, k == rachado, r);
				k++;
			}
		}
		int su1 = su0 + nu * diametro - 1;
		// a galeria de cima (cimento: a caixa de chapa; grãos: a passarela de viga e grade)
		int gv = sv0 + raio + (nv - 1) * diametro / 2;
		for (int u = su0 + raio; u <= su1 - raio + 8; u++) {
			if (cimento) {
				for (int v = gv - 1; v <= gv + 1; v++) {
					o.por(u, h + 2, v, Material.CHAPA);
					o.por(u, h + 4, v, Material.CHAPA);
				}
				o.por(u, h + 3, gv - 1, o.dado(u, h + 3, gv, 26) < 0.3 ? Material.VIDRO_QUEBRADO : Material.CHAPA, 0);
				o.por(u, h + 3, gv + 1, o.dado(u, h + 3, gv + 2, 26) < 0.3 ? Material.VIDRO_QUEBRADO : Material.CHAPA, 0);
			} else {
				o.por(u, h + 4, gv, Material.VIGA, 0);
				o.porSeVazio(u, h + 5, gv - 1, Material.GRADE, 0);
				o.porSeVazio(u, h + 5, gv + 1, Material.GRADE, 0);
			}
		}
		// a torre do elevador na ponta da bateria (+u)
		int tu0 = su1 + 2;
		int tv0 = gv - 3;
		int th = h + 10;
		torreDoElevador(o, tu0, tv0, 6, th, cimento ? Material.CONCRETO : Material.CHAPA, falta);
		marcos.add(new Marco("silos", (su0 + su1) / 2.0, sv0 + nv * diametro / 2.0, h / 2));
		marcos.add(new Marco("elevador", tu0 + 3.0, tv0 + 3.0, th / 2));
		// a moega na frente e a esteira até o alto da torre (ao longo de v)
		int mu = tu0 + 1;
		int mv = Math.max(6, tv0 - 30);
		moega(o, mu, mv);
		esteira(o, mu + 2, 8, mv + 4, mu + 2, th - 2, tv0 - 1, false);
		listras(o, mu - 3, mv - 3, mu + 6, mv - 2);
		veiculos.add(new Veiculo(cimento ? "BASCULANTE" : "CAMINHAO_ABERTO", mu - 5.0, mv + 2.0, r.nextBoolean() ? 0 : 2));
		String extra = "";
		if (cimento) {
			// o forno deitado nos pilares, com a torre do pré-aquecedor na ponta, e o pó cinza no chão
			int fv = 10;
			int fu0 = 6;
			int fu1 = Math.min(lu - 12, fu0 + 26 + r.nextInt(8));
			o.cilindroEmU(fu0, fu1, 4, fv, 2, Material.CHAPA);
			marcos.add(new Marco("forno", (fu0 + fu1) / 2.0, fv + 0.5, 4));
			for (int u = fu0 + 3; u < fu1; u += 7) {
				o.caixa(u, 1, fv - 1, u + 1, 1, fv + 1, Material.CONCRETO);
			}
			for (int a : new int[] {0, 4}) {
				for (int b : new int[] {-2, 2}) {
					for (int y = 1; y <= 18; y++) {
						o.por(fu0 - 6 + a, y, fv + b, Material.VIGA, 1);
					}
				}
			}
			for (int y = 6; y <= 18; y += 4) {
				o.cilindro(fu0 - 4, fv, 1, y, y + 2, Material.CHAPA, false, false);
			}
			for (int u = fu0 - 6; u <= fu0 - 2; u++) {
				o.por(u, 18, fv - 2, Material.VIGA, 0);
				o.por(u, 18, fv + 2, Material.VIGA, 0);
			}
			for (int u = 2; u < lu - 2; u++) {
				for (int v = 2; v < lv - 2; v++) {
					if (!o.em(u, 0, v).solido() && o.dado(u / 3, 0, v / 3, 27) < 0.35 && o.dado(u, 0, v, 28) < 0.8) {
						o.por(u, 0, v, Material.CASCALHO);
					}
				}
			}
			extra = ", o forno deitado e o pó";
		}
		pallets(o, 4, 2, 4, 2, r);
		return String.format(java.util.Locale.ROOT, "silos de %s: %d x %d de raio %d e altura %d%s, a torre de %d%s", cimento ? "cimento" : "grãos", nu, nv,
				raio, h, rachado >= 0 ? " (um rachado)" : "", th, extra);
	}

	/**
	 * O SILO em (cu, cv), de raio r e altura h: a casca, o teto (o cone de chapa ou a laje de concreto) e, rachado, a fenda de pé (a
	 * coluna da casca que falta de 30% a 80% da altura, alargando no meio) com o entulho no pé.
	 */
	static void silo(Obra o, int cu, int cv, int raio, int h, Material m, boolean cone, boolean rachado, SplittableRandom r) {
		o.cilindro(cu, cv, raio + 1, 0, 0, Material.CONCRETO, false, false);
		o.cilindro(cu, cv, raio, 1, h, m, true, false);
		if (cone) {
			for (int k = 0; k < raio; k++) {
				o.cilindro(cu, cv, raio - k, h + 1 + k, h + 1 + k, m, false, false);
			}
		} else {
			o.cilindro(cu, cv, raio, h + 1, h + 1, m, false, false);
		}
		if (rachado) {
			double ang = r.nextDouble() * 2 * Math.PI;
			int du = (int) Math.round(Math.cos(ang) * raio);
			int dv = (int) Math.round(Math.sin(ang) * raio);
			int y0 = (int) (h * 0.3);
			int y1 = (int) (h * 0.8);
			for (int y = y0; y <= y1; y++) {
				o.tirar(cu + du, y, cv + dv);
				if (y > (y0 + y1) / 2 - 3 && y < (y0 + y1) / 2 + 3) {
					o.tirar(cu + du + (dv != 0 ? 1 : 0), y, cv + dv + (du != 0 ? 1 : 0));
				}
			}
			int fu = cu + (int) Math.round(Math.cos(ang) * (raio + 2));
			int fv = cv + (int) Math.round(Math.sin(ang) * (raio + 2));
			for (int a = -1; a <= 1; a++) {
				for (int b = -1; b <= 1; b++) {
					o.porSeVazio(fu + a, 1, fv + b, Material.ENTULHO, 0);
				}
			}
			o.porSeVazio(fu, 2, fv, Material.LAJE_ENTULHO, 0);
		}
	}

	/** A TORRE DO ELEVADOR de w × w em (u0, v0), de altura h: as paredes com as frestas de vidro a cada 4, o teto e a casinha de cima. */
	static void torreDoElevador(Obra o, int u0, int v0, int w, int h, Material m, double falta) {
		int u1 = u0 + w - 1;
		int v1 = v0 + w - 1;
		for (int y = 1; y <= h; y++) {
			for (int u = u0; u <= u1; u++) {
				for (int v = v0; v <= v1; v++) {
					boolean borda = u == u0 || u == u1 || v == v0 || v == v1;
					if (!borda) {
						continue;
					}
					boolean fresta = y % 4 == 2 && (u == u0 + w / 2 || v == v0 + w / 2);
					o.por(u, y, v, fresta ? vidro(o, u, y, v, falta) : m, u == u0 || u == u1 ? 2 : 0);
				}
			}
		}
		o.caixa(u0, h + 1, v0, u1, h + 1, v1, m);
		o.paredes(u0 + 1, h + 2, v0 + 1, u1 - 1, h + 3, v1 - 1, Material.CHAPA);
		o.caixa(u0 + 1, h + 4, v0 + 1, u1 - 1, h + 4, v1 - 1, Material.CHAPA);
		for (int y = 1; y <= 3; y++) {
			o.por(u0 + w / 2, y, v0, Material.NADA);
		}
	}

	// ============================================================================================== a subestação
	private static String subestacao(Obra o, SplittableRandom r, double estado, List<Veiculo> veiculos, List<Marco> marcos) {
		int lu = o.lu;
		int lv = o.lv;
		double falta = 1 - estado;
		for (int u = 1; u < lu - 1; u++) {
			for (int v = 1; v < lv - 1; v++) {
				o.por(u, 0, v, Material.CASCALHO);
			}
		}
		// o alambrado em volta, com os mourões e o portão aberto na frente
		int portao = lu / 2;
		for (int u = 1; u < lu - 1; u++) {
			for (int v = 1; v < lv - 1; v++) {
				boolean borda = u == 1 || u == lu - 2 || v == 1 || v == lv - 2;
				if (!borda || v == 1 && Math.abs(u - portao) <= 3) {
					continue;
				}
				boolean mourao = (u + v) % 4 == 0 || (u == 1 || u == lu - 2) && (v == 1 || v == lv - 2);
				for (int y = 1; y <= 3; y++) {
					if (mourao) {
						o.por(u, y, v, Material.TUBO, 1);
					} else if (o.dado(u, y, v, 29) > falta * 0.4) {
						o.por(u, y, v, Material.ALAMBRADO, v == 1 || v == lv - 2 ? 0 : 2);
					}
				}
			}
		}
		// os pórticos e os barramentos no meio, os transformadores na frente deles, a torre no fundo
		int va = lv / 2 - 6;
		int vb = lv / 2 + 4;
		int ua = 6;
		int ub = lu - 7;
		portico(o, ua, ub, va, 10, falta);
		portico(o, ua, ub, vb, 10, falta);
		for (int u = ua + 3; u < ub; u += 3) {
			for (int v = va + 1; v < vb; v++) {
				if (o.dado(u, 7, v / 4, 30) > falta * 0.3) {
					o.porSeVazio(u, 7, v, Material.TUBO, 2);
				}
			}
		}
		int transformadores = Math.max(2, Math.min(4, (lu - 12) / 9));
		for (int k = 0; k < transformadores; k++) {
			int tu = 6 + k * ((lu - 12) / transformadores);
			transformador(o, tu, va - 8, falta, r);
			if (k == 0) {
				marcos.add(new Marco("transformador", tu + 1.5, va - 6.0, 3));
			}
		}
		torreDeTransmissao(o, lu / 2, lv - 10, 28 + r.nextInt(9), falta, r);
		marcos.add(new Marco("torre_de_transmissao", lu / 2 + 0.5, lv - 9.5, 16));
		predioSimples(o, lu - 13, 4, 8, 6, 1, Material.CONCRETO, falta, r);
		veiculos.add(new Veiculo("PICAPE", portao + 0.5, 6.5, 0));
		return String.format(java.util.Locale.ROOT, "subestação: %d transformadores, dois pórticos com os barramentos, a torre de transmissão", transformadores);
	}

	/** O TRANSFORMADOR em (u0, v0): a base de concreto, o tanque de chapa 3 × 3 × 4, as aletas de grade dos lados, os três isoladores. */
	public static void transformador(Obra o, int u0, int v0, double falta, SplittableRandom r) {
		o.caixa(u0 - 2, 0, v0 - 1, u0 + 4, 0, v0 + 5, Material.CONCRETO);
		o.caixa(u0, 1, v0, u0 + 2, 4, v0 + 4, Material.CHAPA);
		for (int v = v0; v <= v0 + 4; v++) {
			for (int y = 1; y <= 4; y++) {
				o.por(u0 - 1, y, v, Material.GRADE, 2);
				o.por(u0 + 3, y, v, Material.GRADE, 2);
			}
		}
		for (int v : new int[] {v0, v0 + 2, v0 + 4}) {
			if (r.nextDouble() > falta * 0.5) {
				for (int y = 5; y <= 7; y++) {
					o.por(u0 + 1, y, v, Material.TUBO, 1);
				}
			}
		}
		o.cilindroEmU(u0, u0 + 2, 6, v0 + 3, 1, Material.CHAPA);
	}

	/** O PÓRTICO ao longo de u (de ua a ub) no v 'cv', de altura h: as pernas de viga, as duas travessas e as correntes dos isoladores. */
	public static void portico(Obra o, int ua, int ub, int cv, int h, double falta) {
		for (int u = ua; u <= ub; u += Math.max(1, (ub - ua) / 2)) {
			for (int y = 1; y <= h; y++) {
				o.por(u, y, cv, Material.VIGA, 1);
			}
			o.por(u, 0, cv, Material.CONCRETO);
		}
		for (int u = ua; u <= ub; u++) {
			o.por(u, h, cv, Material.VIGA, 0);
			o.por(u, h - 3, cv, Material.VIGA, 0);
		}
		for (int u = ua + 3; u < ub; u += 3) {
			if (o.dado(u, h, cv, 31) > falta * 0.3) {
				o.por(u, h - 4, cv, Material.CORRENTE, 1);
				o.por(u, h - 5, cv, Material.CORRENTE, 1);
			}
		}
	}

	/**
	 * A TORRE DE TRANSMISSÃO em (cu, cv), de altura h: as quatro pernas de viga afinando da base (± 3) até ± 1 a 70% da altura, os anéis
	 * de travamento a cada 5, o mastro de cima, os dois braços (ao longo de u) com as correntes dos isoladores; o estrago tira um braço.
	 * A mesma torre do lote SUBESTACAO, das subestações das cidades e das linhas de alta tensão (a atualização de variação, 17/10/2026: um
	 * desenho por objeto real; corpoDaTorre e bracosDaTorre).
	 */
	static void torreDeTransmissao(Obra o, int cu, int cv, int h, double falta, SplittableRandom r) {
		corpoDaTorre(o, cu, cv, h, h);
		boolean semBraco = r.nextDouble() < falta * 0.6;
		bracosDaTorre(o, cu, cv, h, semBraco, false);
	}

	/**
	 * O CORPO da torre de transmissão de altura h (as pernas, os anéis e o mastro), até a altura 'ate' (a torre partida e a que só tem as
	 * pernas param antes; o mastro só na inteira): as sapatas de concreto no pé das pernas.
	 */
	public static void corpoDaTorre(Obra o, int cu, int cv, int h, int ate) {
		int meio = (int) (h * 0.7);
		int wAntes = 3;
		for (int y = 1; y <= Math.min(h, ate); y++) {
			int w = y >= meio ? 1 : 3 - (int) Math.round(2.0 * (y - 1) / Math.max(1, meio - 1));
			for (int a : new int[] {-1, 1}) {
				for (int b : new int[] {-1, 1}) {
					o.por(cu + a * w, y, cv + b * w, Material.VIGA, 1);
					if (w != wAntes) {
						// a perna entra: o degrau liga a de baixo à de cima (o canto de antes e os dois do meio)
						o.por(cu + a * wAntes, y, cv + b * wAntes, Material.VIGA, 1);
						o.por(cu + a * wAntes, y, cv + b * w, Material.VIGA, 1);
						o.por(cu + a * w, y, cv + b * wAntes, Material.VIGA, 1);
					}
				}
			}
			wAntes = w;
			if (y % 5 == 0 || y == meio) {
				for (int k = -w; k <= w; k++) {
					o.por(cu + k, y, cv - w, Material.VIGA, 0);
					o.por(cu + k, y, cv + w, Material.VIGA, 0);
					o.por(cu - w, y, cv + k, Material.VIGA, 2);
					o.por(cu + w, y, cv + k, Material.VIGA, 2);
				}
			}
			o.por(cu - 3, 0, cv - 3, Material.CONCRETO);
			o.por(cu + 3, 0, cv - 3, Material.CONCRETO);
			o.por(cu - 3, 0, cv + 3, Material.CONCRETO);
			o.por(cu + 3, 0, cv + 3, Material.CONCRETO);
		}
		if (ate >= h) {
			for (int y = h + 1; y <= h + 3; y++) {
				o.por(cu, y, cv, Material.VIGA, 1);
			}
		}
	}

	/**
	 * A TAMPA do alto da torre (a revisão da 1E, 17/10/2026): o anel de y = h e o meio dele, que ligam o mastro (de h + 1 a h + 3) às pernas.
	 * Sem ela, o mastro fica a um bloco do braço de cima, solto, e o Obra.suporte o tira, com a PONTA_DA_TORRE que guarda os cabos: a torre da
	 * linha e a de chegada da subestação a chamam depois do corpoDaTorre; a do lote SUBESTACAO de antes não (fica igual).
	 */
	public static void tampaDaTorre(Obra o, int cu, int cv, int h) {
		for (int k = -1; k <= 1; k++) {
			o.por(cu + k, h, cv - 1, Material.VIGA, 0);
			o.por(cu + k, h, cv + 1, Material.VIGA, 0);
			o.por(cu - 1, h, cv + k, Material.VIGA, 2);
			o.por(cu + 1, h, cv + k, Material.VIGA, 2);
		}
		o.por(cu, h, cv, Material.VIGA, 1);
	}

	/** O alcance dos dois braços da torre (o de cima e o de baixo); na diagonal, o passo de cada um em u e em v. */
	public static final int[] ALCANCE_DOS_BRACOS = {5, 7};
	public static final int[] ALCANCE_NA_DIAGONAL = {4, 5};

	/**
	 * Os BRAÇOS da torre (o de cima em h − 1 e o de baixo em h − 6) com as correntes dos isoladores nas pontas: ao longo de u, ou na
	 * DIAGONAL (de (−a, −a) a (+a, +a): a VIGA_DIAGONAL de canto a canto, para a linha que corre na diagonal); 'semBraco' tira a ponta +u do
	 * braço de baixo. Devolve as pontas onde os cabos prendem {u, y, v} (o pé da corrente; null na que falta), na ordem: o de cima −, o de
	 * cima +, o de baixo −, o de baixo +.
	 */
	public static int[][] bracosDaTorre(Obra o, int cu, int cv, int h, boolean semBraco, boolean diagonal) {
		int[][] pontas = new int[4][];
		int i = 0;
		for (int by : new int[] {h - 1, h - 6}) {
			int alcance = diagonal ? (by == h - 1 ? ALCANCE_NA_DIAGONAL[0] : ALCANCE_NA_DIAGONAL[1]) : by == h - 1 ? ALCANCE_DOS_BRACOS[0] : ALCANCE_DOS_BRACOS[1];
			for (int k = -alcance; k <= alcance; k++) {
				if (semBraco && by == h - 6 && k > 1) {
					continue;
				}
				if (diagonal) {
					// a viga diagonal virada para o norte corre de noroeste a sudeste (o modelo: lab/gera_energia.py), a diagonal (+u, +v) da obra.
					// Só onde está vazio (a revisão da 1E, 17/10/2026): nas pernas (k = ±1) a perna fica inteira, e a viga encosta nela pelo canto.
					// As vigas da diagonal só se tocam pelos cantos: quem as chama as põe DEPOIS do Obra.suporte (as 6 vizinhas não as ligam)
					o.porSeVazio(cu + k, by, cv + k, Material.VIGA_DIAGONAL, 0);
				} else {
					o.por(cu + k, by, cv, Material.VIGA, 0);
				}
			}
			for (int k : new int[] {-alcance, alcance}) {
				if (semBraco && by == h - 6 && k > 0) {
					pontas[i++] = null;
					continue;
				}
				int u = cu + k;
				int v = diagonal ? cv + k : cv;
				o.por(u, by - 1, v, Material.CORRENTE, 1);
				o.por(u, by - 2, v, Material.CORRENTE, 1);
				pontas[i++] = new int[] {u, by - 2, v};
			}
		}
		return pontas;
	}

	// ============================================================================================== a subestação de cada planta
	/** As formas da subestação pequena (a de cada planta e a das vilas: um desenho por objeto real). */
	public enum FormaDaSubestacao { CABINE, PATIO, POSTE_H }

	/** O sal do sorteio da subestação da planta (a atualização de variação: os canais 1820 a 1829 da indústria, reservados e sem uso). */
	static final long SAL_DA_SUBESTACAO_DA_PLANTA = 0x5B57_0820_0000_1820L;
	/** A chance de cada forma na planta: a cabine 45%, o pátio 40%, o H de dois postes 15% (o plano §5.4 E). */
	static final double[] CHANCES_DA_FORMA = {0.45, 0.85, 1.0};

	/** O tamanho {u, v} de cada forma (com o porte: 0 o pequeno, 1 o grande). */
	public static int[] tamanho(FormaDaSubestacao f, int porte) {
		return switch (f) {
			case CABINE -> new int[] {9 + 2 * porte, 11 + 2 * porte};
			case PATIO -> new int[] {12 + 4 * porte, 10 + 2 * porte};
			case POSTE_H -> new int[] {6 + porte, 4 + porte};
		};
	}

	/** O retângulo [u0, v0] × [u0 + tu − 1, v0 + tv − 1] (com 1 de folga) não tem nada de y = 1 a 8 (o chão de y = 0 pode ter)? */
	private static boolean vazio(Obra o, int u0, int v0, int tu, int tv) {
		if (u0 < 2 || v0 < 2 || u0 + tu + 1 >= o.lu - 1 || v0 + tv + 1 >= o.lv - 1) {
			return false;
		}
		for (int u = u0 - 1; u <= u0 + tu; u++) {
			for (int v = v0 - 1; v <= v0 + tv; v++) {
				for (int y = 1; y <= 8; y++) {
					if (o.em(u, y, v) != Material.NADA) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * A SUBESTAÇÃO DA PLANTA (a atualização de variação, a frente 1E, 17/10/2026; o pedido do dono: "uma subestação própria dentro de cada
	 * planta industrial"; o plano §5.4 E): a última peça do lote, num sorteio próprio (a semente do lote com o SAL_DA_SUBESTACAO_DA_PLANTA:
	 * o r do lote não anda, e o resto do lote fica igual), num canto VAZIO sorteado (os quatro cantos numa ordem sorteada, depois a beira do
	 * lote de 4 em 4, depois qualquer vão livre de dentro, de 3 em 3): a forma sorteada (a cabine 45%, o pátio 40%, o H 15%) e, se ela não
	 * couber em lugar nenhum, a outra que couber (na ordem: a cabine, o pátio, o H). Os
	 * veículos do lote em cima dela saem. Sem lugar nenhum (o lote cheio), nenhuma: o PlantaDaIndustriaTest mede.
	 */
	static void subestacaoDaPlanta(Obra o, long semente, double estado, List<Veiculo> veiculos, List<Marco> marcos) {
		SplittableRandom q = new SplittableRandom(semente ^ SAL_DA_SUBESTACAO_DA_PLANTA);
		double u = q.nextDouble();
		int primeira = u < CHANCES_DA_FORMA[0] ? 0 : u < CHANCES_DA_FORMA[1] ? 1 : 2;
		int canto0 = q.nextInt(4);
		boolean espelhada = q.nextBoolean();
		long desenho = q.nextLong();
		FormaDaSubestacao[] formas = FormaDaSubestacao.values();
		List<FormaDaSubestacao> ordem = new ArrayList<>();
		ordem.add(formas[primeira]);
		for (FormaDaSubestacao f : formas) {
			if (f != formas[primeira]) {
				ordem.add(f);
			}
		}
		for (FormaDaSubestacao f : ordem) {
			int[] t = tamanho(f, 0);
			List<int[]> lugares = new ArrayList<>();
			for (int c = 0; c < 4; c++) {
				int canto = (canto0 + c) & 3;
				lugares.add(new int[] {(canto & 1) == 0 ? 3 : o.lu - 3 - t[0], (canto & 2) == 0 ? 3 : o.lv - 3 - t[1]});
			}
			// depois a beira do lote (o fundo e os lados) e, por último, qualquer vão livre de dentro
			for (int a = 3; a + t[0] + 3 < o.lu; a += 4) {
				lugares.add(new int[] {a, o.lv - 3 - t[1]});
			}
			for (int b = 3; b + t[1] + 3 < o.lv; b += 4) {
				lugares.add(new int[] {3, b});
				lugares.add(new int[] {o.lu - 3 - t[0], b});
			}
			for (int b = 3; b + t[1] + 3 < o.lv; b += 3) {
				for (int a = 3; a + t[0] + 3 < o.lu; a += 3) {
					lugares.add(new int[] {a, b});
				}
			}
			for (int[] l : lugares) {
				if (!vazio(o, l[0], l[1], t[0], t[1])) {
					continue;
				}
				subestacaoPequena(o, l[0], l[1], f, 0, espelhada, 1 - estado, new SplittableRandom(desenho));
				veiculos.removeIf(v -> v.u() > l[0] - 3 && v.u() < l[0] + t[0] + 3 && v.v() > l[1] - 3 && v.v() < l[1] + t[1] + 3);
				marcos.add(new Marco("subestacao_da_planta_" + f.name().toLowerCase(java.util.Locale.ROOT), l[0] + t[0] / 2.0, l[1] + t[1] / 2.0, 4));
				return;
			}
		}
	}

	/**
	 * A SUBESTAÇÃO PEQUENA em (u0, v0) (a frente em v0: o portão), da forma e do porte, espelhada ou não (o lado da porta e do
	 * transformador): a CABINE de concreto com a veneziana de grade e o transformador cercado atrás; o PÁTIO de alambrado com 1 ou 2
	 * transformadores e o pórtico; o H de dois postes com a plataforma e o transformador em cima. O estrago pela 'falta'. Devolve as pontas
	 * onde a linha chega {u, y, v} (o alto do pórtico, dos postes ou do mastro da cabine).
	 */
	public static List<int[]> subestacaoPequena(Obra o, int u0, int v0, FormaDaSubestacao f, int porte, boolean espelhada, double falta, SplittableRandom r) {
		int[] t = tamanho(f, porte);
		int u1 = u0 + t[0] - 1;
		int v1 = v0 + t[1] - 1;
		List<int[]> chegada = new ArrayList<>();
		switch (f) {
			case CABINE -> {
				// a cabine na frente (5 × 4, 1 andar), a veneziana de grade num lado, o pátio cercado do transformador atrás
				int cw = 5 + porte;
				int cu = espelhada ? u1 - cw + 1 : u0;
				predioSimples(o, cu, v0, cw, 4, 1, Material.CONCRETO, falta, r);
				for (int y = 1; y <= 2; y++) {
					o.por(espelhada ? cu : cu + cw - 1, y, v0 + 2, Material.GRADE, 2);
				}
				int tv = v0 + 5;
				for (int u = u0; u <= u1; u++) {
					for (int v = tv; v <= v1; v++) {
						o.por(u, 0, v, Material.CASCALHO);
						boolean borda = u == u0 || u == u1 || v == v1;
						if (borda) {
							for (int y = 1; y <= 2; y++) {
								if ((u + v) % 4 == 0) {
									o.por(u, y, v, Material.TUBO, 1);
								} else if (r.nextDouble() > falta * 0.4) {
									o.por(u, y, v, Material.ALAMBRADO, v == v1 ? 0 : 2);
								}
							}
						}
					}
				}
				int tu = espelhada ? u0 + 2 : u1 - 4;
				// o transformador e, atrás dele, o mastro de chegada da linha. No porte pequeno (o pátio de 6), o transformador fica 1 mais
				// para a frente e o mastro vai na cerca do fundo (a revisão da 1E, 17/10/2026: antes o mastro atravessava o tanque e o
				// conservador, e o tanque comia a cerca do fundo)
				int tz = porte == 0 ? tv : tv + 1;
				int mv = porte == 0 ? v1 : v1 - 1;
				transformador(o, tu, tz, falta, r);
				for (int y = 1; y <= 7; y++) {
					o.por(tu + 1, y, mv, Material.TUBO, 1);
				}
				o.por(tu + 1, 7, mv, Material.VIGA, 0);
				chegada.add(new int[] {tu + 1, 7, mv});
			}
			case PATIO -> {
				for (int u = u0; u <= u1; u++) {
					for (int v = v0; v <= v1; v++) {
						o.por(u, 0, v, Material.CASCALHO);
						boolean borda = u == u0 || u == u1 || v == v0 || v == v1;
						if (!borda || v == v0 && Math.abs(u - (u0 + u1) / 2) <= 1) {
							continue;
						}
						for (int y = 1; y <= 2; y++) {
							if ((u + v) % 4 == 0 || (u == u0 || u == u1) && (v == v0 || v == v1)) {
								o.por(u, y, v, Material.TUBO, 1);
							} else if (r.nextDouble() > falta * 0.4) {
								o.por(u, y, v, Material.ALAMBRADO, v == v0 || v == v1 ? 0 : 2);
							}
						}
					}
				}
				int n = porte == 1 || r.nextBoolean() ? 2 : 1;
				for (int k = 0; k < n; k++) {
					int tu = espelhada ? u1 - 5 - k * 6 : u0 + 2 + k * 6;
					if (tu >= u0 + 2 && tu + 3 <= u1 - 1) {
						transformador(o, tu, v0 + 2, falta, r);
					}
				}
				int pv = v1 - 2;
				portico(o, u0 + 2, u1 - 2, pv, 6, falta);
				chegada.add(new int[] {u0 + 2, 6, pv});
				chegada.add(new int[] {(u0 + u1) / 2, 6, pv});
				chegada.add(new int[] {u1 - 2, 6, pv});
			}
			case POSTE_H -> {
				// os dois postes de concreto (o tubo) a 3 de distância, a plataforma de grade no meio da altura e o transformador em cima dela
				int pa = espelhada ? u1 - 1 : u0 + 1;
				int pb = espelhada ? pa - 3 : pa + 3;
				int pv = v0 + t[1] / 2;
				for (int y = 0; y <= 8 + porte; y++) {
					o.por(pa, y, pv, y == 0 ? Material.CONCRETO : Material.TUBO, 1);
					o.por(pb, y, pv, y == 0 ? Material.CONCRETO : Material.TUBO, 1);
				}
				int lo = Math.min(pa, pb);
				for (int u = lo; u <= lo + 3; u++) {
					o.por(u, 4, pv, Material.GRADE_DE_PISO);
					o.por(u, 8 + porte, pv, Material.VIGA, 0);
				}
				o.caixa(lo + 1, 5, pv, lo + 2, 6, pv, Material.CHAPA);
				if (r.nextDouble() > falta * 0.5) {
					o.por(lo + 1, 7, pv, Material.TUBO, 1);
				}
				chegada.add(new int[] {lo, 8 + porte, pv});
				chegada.add(new int[] {lo + 3, 8 + porte, pv});
			}
		}
		return chegada;
	}

	// ============================================================================================== o armazém e o preenchimento
	/**
	 * O ARMAZÉM (o lote que sobra do lado mais curto da espinha: não é uma das plantas, é o depósito comum delas): um ou dois galpões de
	 * telhado de duas águas com a doca, os contêineres e os pallets.
	 */
	private static String armazem(Obra o, SplittableRandom r, double estado, List<Veiculo> veiculos, List<Marco> marcos) {
		int lu = o.lu;
		int lv = o.lv;
		int w = Math.min(lu - 8, 30 + r.nextInt(16));
		int d = Math.min(lv - 24, 20 + r.nextInt(10));
		galpaoSimples(o, 4, 8, w, d, 7, r.nextBoolean() ? Material.TIJOLO : Material.CONCRETO, r, estado);
		marcos.add(new Marco("armazem", 4 + w / 2.0, 8 + d / 2.0, 6));
		listras(o, 4, 2, 4 + w - 1, 3);
		pallets(o, 6, 5, Math.max(1, w / 4), 1, r);
		veiculos.add(new Veiculo("EMPILHADEIRA", 4 + w / 2.0, 5.5, r.nextBoolean() ? 1 : 3));
		if (lu - w - 12 >= 14) {
			veiculos.add(new Veiculo("CAMINHAO_BAU", 4 + w + 6.0, 9.0, 2));
		}
		conteineres(o, 4, lv - 6, lu - 5, r, 2);
		return String.format(java.util.Locale.ROOT, "o armazém: o galpão de %d x %d, a doca, os contêineres", w, d);
	}

	/**
	 * O GALPÃO SIMPLES de w × d em (u0, v0): as paredes (a base de 2 fiadas e a chapa até hw), o portão na frente, o telhado de duas águas
	 * (a cumeeira ao longo de u: a escada de telha subindo da frente e do fundo até o meio, as empenas de chapa); o estrago tira as telhas
	 * em manchas e a chapa das paredes.
	 */
	public static void galpaoSimples(Obra o, int u0, int v0, int w, int d, int hw, Material base, SplittableRandom r, double estado) {
		int u1 = u0 + w - 1;
		int v1 = v0 + d - 1;
		double falta = 1 - estado;
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				o.por(u, 0, v, Material.CONCRETO);
			}
		}
		for (int y = 1; y <= hw; y++) {
			for (int u = u0; u <= u1; u++) {
				o.por(u, y, v0, parede(o, u, y, v0, base, falta));
				o.por(u, y, v1, parede(o, u, y, v1, base, falta));
			}
			for (int v = v0; v <= v1; v++) {
				o.por(u0, y, v, parede(o, u0, y, v, base, falta));
				o.por(u1, y, v, parede(o, u1, y, v, base, falta));
			}
		}
		int pu = u0 + w / 2 - 2;
		boolean aberto = r.nextDouble() < 0.5;
		for (int u = pu; u < pu + 5; u++) {
			for (int y = 1; y <= 5; y++) {
				o.por(u, y, v0, aberto ? Material.NADA : Material.PORTAO, 0);
			}
		}
		int meio = (v0 + v1) / 2;
		for (int v = v0; v <= v1; v++) {
			int sobe = Math.min(v - v0, v1 - v) / 2;
			int y = hw + 1 + sobe;
			int face = v <= meio ? 2 : 0;
			for (int u = u0; u <= u1; u++) {
				boolean buraco = o.dado(u / 5, 9, v / 5, 35) < falta * 0.7 && o.dado(u, y, v, 36) < 0.85;
				if (!buraco) {
					o.por(u, y, v, Material.ESCADA_TELHA, face);
				}
			}
			for (int u : new int[] {u0, u1}) {
				for (int yy = hw + 1; yy < y; yy++) {
					o.por(u, yy, v, Material.CHAPA);
				}
			}
		}
		for (int u = u0 + 6; u < u1; u += 6) {
			for (int v = v0 + 1; v < v1; v++) {
				o.por(u, hw, v, Material.VIGA, 2);
			}
		}
	}

	/** A coluna (u, v) está livre (nada de y = 0 a 4)? */
	private static boolean livre(Obra o, int u0, int v0, int u1, int v1) {
		if (u0 < 1 || v0 < 1 || u1 >= o.lu - 1 || v1 >= o.lv - 1) {
			return false;
		}
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				for (int y = 0; y <= 4; y++) {
					if (o.em(u, y, v) != Material.NADA) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * O PREENCHIMENTO do que sobrou de vazio no lote (o desenho deixa o fundo e os lados largos): nos retângulos livres, de cima para baixo,
	 * o galpão simples (o grande), a fila de contêineres, o pátio de sucata, os pallets e os tambores (os pequenos); um pouco fica vazio
	 * (o pátio de concreto).
	 */
	static void preencher(Obra o, SplittableRandom r, double estado, List<Veiculo> veiculos) {
		int[][] tamanhos = {{30, 20}, {22, 14}, {14, 8}, {9, 6}};
		for (int[] t : tamanhos) {
			for (int v = 2; v + t[1] + 2 < o.lv; v += 4) {
				for (int u = 2; u + t[0] + 2 < o.lu; u += 4) {
					if (!livre(o, u - 2, v - 2, u + t[0] + 1, v + t[1] + 1)) {
						continue;
					}
					double d = r.nextDouble();
					if (t[0] >= 22 && d < 0.6) {
						galpaoSimples(o, u, v, t[0], t[1], 6 + r.nextInt(3), r.nextBoolean() ? Material.TIJOLO : Material.CONCRETO, r, estado);
						pallets(o, u + 1, v - 2, t[0] / 3, 1, r);
					} else if (t[0] >= 14 && d < 0.75) {
						conteineres(o, u, v + 1, u + t[0], r, 2);
						conteineres(o, u, v + 4, u + t[0], r, 1);
					} else if (t[0] >= 14 && d < 0.9) {
						sucata(o, u, v, u + t[0] - 1, v + t[1] - 1, r);
					} else if (d < 0.7) {
						pallets(o, u, v, t[0] / 2, Math.max(1, t[1] / 3), r);
						tambores(o, u + 1, v + t[1] - 3, 4, r);
					} else {
						// o pátio vazio: marcado no chão para o preenchimento não voltar aqui
						o.por(u, 0, v, Material.CONCRETO_RACHADO);
						o.por(u + t[0] - 1, 0, v + t[1] - 1, Material.CONCRETO_RACHADO);
						for (int a = u; a < u + t[0]; a += 3) {
							o.por(a, 0, v + t[1] / 2, Material.CONCRETO_RACHADO);
						}
						for (int b = v; b < v + t[1]; b += 3) {
							o.por(u + t[0] / 2, 0, b, Material.CONCRETO_RACHADO);
						}
					}
				}
			}
		}
	}

	// ============================================================================================== os prédios e a mobília
	/**
	 * O PRÉDIO SIMPLES (o escritório, o refeitório, a guarita, a casa de comando) de w × d em (u0, v0), de 'andares' (4 de pé-direito):
	 * os pilares nos cantos e a cada 4, as paredes, as janelas em fita (o vidro sujo, o quebrado ou nenhum), as lajes, a platibanda, a
	 * porta na frente (v0); com o estrago, um canto de cima desabado (o entulho no pé).
	 */
	public static void predioSimples(Obra o, int u0, int v0, int w, int d, int andares, Material parede, double falta, SplittableRandom r) {
		int u1 = u0 + w - 1;
		int v1 = v0 + d - 1;
		o.caixa(u0, 0, v0, u1, 0, v1, Material.CONCRETO);
		for (int f = 0; f < andares; f++) {
			int base = 4 * f;
			for (int y = base + 1; y <= base + 3; y++) {
				for (int u = u0; u <= u1; u++) {
					for (int v = v0; v <= v1; v++) {
						boolean borda = u == u0 || u == u1 || v == v0 || v == v1;
						if (!borda) {
							continue;
						}
						boolean pilar = (u == u0 || u == u1) && (v == v0 || v == v1) || (v == v0 || v == v1) && (u - u0) % 4 == 0
								|| (u == u0 || u == u1) && (v - v0) % 4 == 0;
						boolean janela = !pilar && y >= base + 2;
						Material m = pilar ? Material.CONCRETO : janela ? vidro(o, u, y, v, falta) : parede;
						o.por(u, y, v, m, v == v0 || v == v1 ? 0 : 2);
					}
				}
			}
			o.caixa(u0, base + 4, v0, u1, base + 4, v1, Material.CONCRETO);
		}
		int topo = 4 * andares;
		o.paredes(u0, topo + 1, v0, u1, topo + 1, v1, parede);
		int pu = u0 + w / 2;
		o.por(pu, 1, v0, Material.NADA);
		o.por(pu, 2, v0, Material.NADA);
		o.por(pu, 3, v0, Material.CONCRETO);
		if (andares > 1 && r.nextDouble() < 0.3 + falta) {
			// o canto de cima desabado (do 2º andar para cima) e o entulho no pé
			boolean emU0 = r.nextBoolean();
			boolean emV0 = r.nextBoolean();
			int cw = Math.max(3, w / 2);
			int cd = Math.max(3, d / 2);
			int a0 = emU0 ? u0 : u1 - cw + 1;
			int b0 = emV0 ? v0 : v1 - cd + 1;
			for (int y = 5; y <= topo + 1; y++) {
				for (int u = a0; u < a0 + cw; u++) {
					for (int v = b0; v < b0 + cd; v++) {
						if (y > 5 + (int) (o.dado(u, 0, v, 32) * 3)) {
							o.tirar(u, y, v);
						}
					}
				}
			}
			int fu = emU0 ? u0 - 2 : u1 + 2;
			for (int v = b0; v < b0 + cd; v++) {
				for (int k = 0; k < 2; k++) {
					o.porSeVazio(fu + (emU0 ? k : -k), 1, v, o.dado(fu, 1, v, 33) < 0.5 ? Material.ENTULHO : Material.LAJE_ENTULHO, 0);
				}
			}
		}
	}

	/** Os PALLETS em grade (nu × nv, com um vão entre eles) a partir de (u0, v0): a forma e a frente sorteadas, alguns empilhados. */
	public static void pallets(Obra o, int u0, int v0, int nu, int nv, SplittableRandom r) {
		for (int i = 0; i < nu; i++) {
			for (int j = 0; j < nv; j++) {
				if (r.nextDouble() < 0.2) {
					continue;
				}
				o.por(u0 + 2 * i, 1, v0 + 2 * j, Material.PALLET, r.nextInt(4), r.nextInt(11));
			}
		}
	}

	/** Os TAMBORES largados perto de (u0, v0): até 'n', alguns caídos uns sobre os outros (só em cima de outro tambor). */
	public static void tambores(Obra o, int u0, int v0, int n, SplittableRandom r) {
		for (int k = 0; k < n; k++) {
			int u = u0 + r.nextInt(5);
			int v = v0 + r.nextInt(3);
			if (o.em(u, 1, v) == Material.TAMBOR && r.nextDouble() < 0.4) {
				o.porSeVazio(u, 2, v, Material.TAMBOR, 0);
			} else {
				o.porSeVazio(u, 1, v, r.nextDouble() < 0.2 ? Material.PNEUS : Material.TAMBOR, 0);
			}
		}
	}

	/** Os CONTÊINERES ao longo de u de u0 até u1 (6 × 2 × 2 cada, às vezes 2 empilhados), no v0 (2 de fundo), a cor sorteada. */
	public static void conteineres(Obra o, int u0, int v0, int u1, SplittableRandom r, int maxPilha) {
		for (int u = u0; u + 5 <= u1; u += 7) {
			if (r.nextDouble() < 0.25) {
				continue;
			}
			int pilha = 1 + r.nextInt(maxPilha);
			for (int k = 0; k < pilha; k++) {
				int cor = r.nextInt(6);
				boolean portaEmU0 = r.nextBoolean();
				for (int a = 0; a < 6; a++) {
					boolean ponta = portaEmU0 ? a == 0 : a == 5;
					for (int b = 0; b < 2; b++) {
						for (int y = 1 + 2 * k; y <= 2 + 2 * k; y++) {
							o.por(u + a, y, v0 + b, ponta ? Material.CONTEINER_PORTA : Material.CONTEINER, portaEmU0 ? 3 : 1, cor);
						}
					}
				}
			}
		}
	}

	/** As LISTRAS amarelas e pretas no chão (a camada y = 0) de [u0, u1] × [v0, v1], na diagonal (listra, nunca palavra). */
	public static void listras(Obra o, int u0, int v0, int u1, int v1) {
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				o.por(u, 0, v, Math.floorMod(u + v, 4) < 2 ? Material.PINTURA_AMARELA : Material.ASFALTO);
			}
		}
	}

	/** A CAIXA D'ÁGUA ELEVADA (vazia) em (cu, cv), de altura h: as quatro pernas, as treliças no meio, a plataforma, o tanque e a escada. */
	public static void caixaDagua(Obra o, int cu, int cv, int h) {
		for (int a : new int[] {-2, 2}) {
			for (int b : new int[] {-2, 2}) {
				for (int y = 1; y < h; y++) {
					o.por(cu + a, y, cv + b, Material.VIGA, 1);
				}
				o.por(cu + a, 0, cv + b, Material.CONCRETO);
			}
		}
		for (int y = 3; y < h; y += 4) {
			for (int k = -1; k <= 1; k++) {
				Material t = Material.TRELICA_CRUZ;
				o.por(cu + k, y, cv - 2, t, 0);
				o.por(cu + k, y, cv + 2, t, 0);
				o.por(cu - 2, y, cv + k, t, 2);
				o.por(cu + 2, y, cv + k, t, 2);
			}
		}
		for (int a = -3; a <= 3; a++) {
			for (int b = -3; b <= 3; b++) {
				o.por(cu + a, h, cv + b, Material.GRADE_DE_PISO);
			}
		}
		o.cilindro(cu, cv, 2, h + 1, h + 4, Material.CHAPA, true, true);
		for (int y = 1; y < h; y++) {
			o.por(cu, y, cv - 3, Material.ESCADA_DE_MAO, 0);
		}
	}

	// ============================================================================================== a entrada
	/**
	 * A ENTRADA do distrito numa obra de 'largura' (u: de través da espinha, do lado −1 para o +1, com o meio da espinha em 'meio') por
	 * 'fundo' (v: da portaria para dentro): a guarita e a cancela na espinha, o escritório e o refeitório do lado −1, a caixa d'água e os
	 * postes do estacionamento do lado +1, os carros nas vagas.
	 */
	public static Lote entrada(int largura, int fundo, int meio, int ladoDoEstacionamento, long semente, double estado) {
		Obra o = new Obra(largura, 32, fundo, semente);
		SplittableRandom r = new SplittableRandom(semente);
		double falta = 1 - estado;
		List<Veiculo> veiculos = new ArrayList<>();
		List<Marco> marcos = new ArrayList<>();
		int rua = Industrias.MEIA_RUA;
		int fora = Industrias.MARGEM;
		// a guarita do lado oposto ao estacionamento, logo depois da cerca, e a cancela de través na espinha
		int gu = ladoDoEstacionamento > 0 ? meio - rua - 5 : meio + rua + 2;
		predioSimples(o, gu, fora, 3, 3, 1, Material.REBOCO, falta, r);
		int cv = fora + 1;
		int pe = ladoDoEstacionamento > 0 ? meio - rua - 1 : meio + rua + 1;
		o.por(pe, 1, cv, Material.TUBO, 1);
		boolean caida = r.nextDouble() < 0.3 + falta * 0.5;
		int sentido = pe < meio ? 1 : -1;
		for (int k = 1; k <= 2 * rua; k++) {
			if (caida) {
				o.porSeVazio(pe + sentido * k, 1, cv + 1, Material.TUBO, 0);
			} else {
				o.por(pe + sentido * k, 2, cv, Material.TUBO, 0);
			}
		}
		if (!caida) {
			o.por(pe, 2, cv, Material.TUBO, 1);
		}
		// o escritório (2 a 3 andares) e o refeitório do lado da guarita
		int andares = 2 + r.nextInt(2);
		int ew = 14 + 2 * r.nextInt(4);
		int ed = 10;
		int eu = ladoDoEstacionamento > 0 ? meio - rua - 3 - ew : meio + rua + 3;
		int ev = fora + 6;
		if (eu >= 1 && eu + ew < largura - 1) {
			predioSimples(o, eu, ev, ew, ed, andares, r.nextBoolean() ? Material.REBOCO : Material.TIJOLO, falta, r);
			marcos.add(new Marco("escritorio", eu + ew / 2.0, ev + ed / 2.0, 2 * andares));
		}
		int rw = 12;
		int ru = ladoDoEstacionamento > 0 ? meio - rua - 3 - rw : meio + rua + 3;
		int rv = ev + ed + 5;
		if (ru >= 1 && ru + rw < largura - 1 && rv + 8 < fundo) {
			predioSimples(o, ru, rv, rw, 8, 1, Material.TIJOLO, falta, r);
		}
		// do outro lado: os postes do estacionamento, os carros e a caixa d'água no fundo
		int s0 = ladoDoEstacionamento > 0 ? meio + rua + 2 : 2;
		int s1 = ladoDoEstacionamento > 0 ? largura - 3 : meio - rua - 2;
		for (int u = s0 + 3; u < s1; u += 12) {
			for (int y = 1; y <= 5; y++) {
				if (y <= 2 + (int) (o.dado(u, 0, 0, 34) * 6)) {
					o.por(u, y, fora + 18, Material.TUBO, 1);
				}
			}
		}
		for (int u = s0; u <= s1; u++) {
			for (int v = fora + 3; v <= fora + 31; v++) {
				boolean vaga = (v >= fora + 10 && v <= fora + 14 || v >= fora + 32 - 4) && Math.floorMod(u - s0, 3) == 0;
				o.por(u, 0, v, vaga ? Material.PINTURA_AMARELA : Material.ASFALTO);
			}
		}
		for (int u = s0 + 1; u + 2 < s1; u += 3) {
			for (int fila : new int[] {fora + 8, fora + 26}) {
				if (r.nextDouble() < 0.35) {
					veiculos.add(new Veiculo(r.nextDouble() < 0.5 ? "HATCH" : r.nextDouble() < 0.6 ? "SEDA" : "PICAPE", u + 1.0, fila + 2.5,
							r.nextBoolean() ? 0 : 2));
				}
			}
		}
		int cu = ladoDoEstacionamento > 0 ? s1 - 4 : s0 + 4;
		if (fundo - 6 > fora + 33) {
			caixaDagua(o, cu, fundo - 6, 12 + r.nextInt(5));
			marcos.add(new Marco("caixa_dagua", cu + 0.5, fundo - 5.5, 12));
		}
		o.suporte();
		return new Lote(o.compactar(), List.copyOf(veiculos), List.copyOf(marcos), "a entrada: a guarita, a cancela" + (caida ? " caída" : "") + ", o escritório de " + andares
				+ " andares, o refeitório, a caixa d'água, o estacionamento");
	}
}
