package com.devilsden.ruinas.industria;

import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS PEÇAS DA 4R NOS LOTES DA INDÚSTRIA (a decoração parte 3, a onda 4, a frente 4R, 10/11/2026; ⚑ tudo proposta do agente), depois da 3O
 * (o Desenhos.planta chama), com o sorteio próprio (o SAL, os canais 2670 a 2689) e só no vazio; nada na regra de antes (RegraDa4R).
 * <ul>
 * <li>o TOMBADOR DE CAMINHÃO (IN 16 ◆): em 45% dos lotes de silos de GRÃOS (nunca o de cimento), ao lado da moega (do lado +u; sem lugar,
 * do −u, depois do caminhão de hoje): a plataforma de chapa xadrez de 4 × 16 com o fosso e a grelha na ponta do pivô; DEITADA (55%: a
 * placa no nível do chão), ERGUIDA (35%: a 22,5 graus para sempre, os dois cilindros esticados embaixo, o fosso à mostra com a grelha ou
 * sem ela) ou caída TORTA (10%: a placa torcida, um cilindro só); a mureta listrada do lado. O CONTRATO tombador(lote) para a 4C (o
 * caminhão em cima da erguida: o marco "tombador_*" no pivô);</li>
 * <li>a VÁLVULA DE VOLANTE (IN 10): o BARRILETE ao pé de 50% dos tanques da química (de 3 a 5 válvulas em fila no cano, as pontas em tubo ou a
 * de canto): fechada, aberta, sem o volante (o volante caído no chão do lado), a crosta branca seca;</li>
 * <li>o FARDO DE RECICLÁVEL (LA 12), o empréstimo: de 1 a 3 junto do portão de 25% dos armazéns (as quatro matérias e a sucata, empilhado
 * de 2, tombado, desmanchado).</li>
 * </ul>
 */
public final class Industria4R {
	/** O sal das peças da 4R nos lotes (os canais 2670 a 2689). */
	public static final long SAL = 0x0B3A_4E00_0004_2670L;
	static final int C_LOTE = 2670;
	/** As chances (⚑ as fichas): o tombador nos lotes de grãos, o barrilete por tanque, os fardos no armazém. */
	public static final double TOMBADOR = 0.45, BARRILETE = 0.50, FARDOS_NO_ARMAZEM = 0.25;
	/** O tombador: a largura e o comprimento da plataforma, a fila do fosso. */
	public static final int LARGURA_DO_TOMBADOR = 4, COMPRIMENTO_DO_TOMBADOR = 16, FOSSO = 2;
	/** A subida por bloco da plataforma erguida (22,5 graus: 16 × tg 22,5 = 6,63 px). */
	static final double SUBIDA = 16 * Math.tan(Math.toRadians(22.5));

	/** O estado do tombador. */
	public enum EstadoDoTombador { DEITADO, ERGUIDO, TORTO }

	/**
	 * O CONTRATO tombador (a 4R expõe, a 4C chama): no lote, a plataforma de u0 a u0 + 3 e do pivô v0 ao fim (v0 + 15 × sentido), o sentido
	 * da subida (+1 ou −1 em v), o estado e o ângulo (22,5 na erguida; 0 na deitada). O caminhão de frente para o alto, a traseira no pivô.
	 */
	public record Tombador(int u0, int v0, int sentido, EstadoDoTombador estado, double graus) {
	}

	private Industria4R() {
	}

	static SplittableRandom sorteio(long semente, int canal) {
		return new SplittableRandom(Povoados.mistura(semente ^ SAL ^ (long) canal * 0x9E37_79B9_7F4A_7C15L));
	}

	/** A 4R no lote pronto (depois da 3O), pela semente do lote. */
	static void noLote(Obra o, TipoDePlanta tipo, long semente, List<Desenhos.Marco> marcos) {
		if (!RegraDa4R.ativa()) {
			return;
		}
		SplittableRandom r = sorteio(semente, C_LOTE);
		switch (tipo) {
			case SILOS -> {
				// os grãos: o primeiro sorteio do lote (o Desenhos.silos) é o do cimento
				boolean cimento = new SplittableRandom(semente).nextBoolean();
				if (!cimento && r.nextDouble() < TOMBADOR) {
					tombador(o, r, marcos);
				}
			}
			case QUIMICA -> barriletes(o, r, marcos);
			case ARMAZEM -> {
				if (r.nextDouble() < FARDOS_NO_ARMAZEM) {
					fardosNoArmazem(o, semente, r, marcos);
				}
			}
			default -> {
			}
		}
	}

	// ============================================================================================ o tombador
	/** A moega dos silos (a conta do Desenhos.silos: as medidas do lote decidem; nenhum sorteio): {mu, mv}. */
	static int[] moega(Obra o) {
		int raio = 3;
		int diametro = 2 * raio + 1;
		int nu = Math.max(2, Math.min(5, (o.lu - 30) / diametro));
		int nv = o.lv >= 76 ? 3 : 2;
		int su0 = 6;
		int sv0 = o.lv - 6 - nv * diametro;
		int su1 = su0 + nu * diametro - 1;
		int gv = sv0 + raio + (nv - 1) * diametro / 2;
		int tu0 = su1 + 2;
		int tv0 = gv - 3;
		return new int[] {tu0 + 1, Math.max(6, tv0 - 30)};
	}

	/**
	 * O retângulo [u0, u0 + 3] × [v0 − FOSSO, v0 + 15] livre (nada de y 1 até o alto da obra: a CÉU ABERTO; o chão de y 0 é o do lote, sem
	 * obra)? A foto da rodada d3-4r_c (11/11/2026) achou a deitada dentro do galpão do lote (o livre de antes só pedia 3 de altura), com as
	 * estantes da 3I em volta: o caminhão da 4C não entra ali. O 'alto' fica como o mínimo (o erguido pede 8, a obra sempre passa disso).
	 */
	static boolean livre(Obra o, int u0, int v0, int sentido, int alto) {
		int va = sentido > 0 ? v0 - FOSSO : v0 - COMPRIMENTO_DO_TOMBADOR + 1;
		int vb = sentido > 0 ? v0 + COMPRIMENTO_DO_TOMBADOR - 1 : v0 + FOSSO;
		if (u0 - 1 < 1 || u0 + LARGURA_DO_TOMBADOR >= o.lu - 1 || va < 1 || vb >= o.lv - 1) {
			return false;
		}
		int topo = Math.max(alto, o.la - 1);
		for (int u = u0 - 1; u <= u0 + LARGURA_DO_TOMBADOR; u++) {
			for (int v = va; v <= vb; v++) {
				for (int y = 1; y <= topo; y++) {
					if (o.em(u, y, v) != Material.NADA) {
						return false;
					}
				}
				Material chao = o.em(u, 0, v);
				if (chao != Material.NADA && chao != Material.CONCRETO && chao != Material.ASFALTO && chao != Material.CASCALHO && chao != Material.CONCRETO_RACHADO) {
					return false;
				}
			}
		}
		return true;
	}

	static void tombador(Obra o, SplittableRandom r, List<Desenhos.Marco> marcos) {
		int[] m = moega(o);
		int mu = m[0];
		int mv = m[1];
		double x = r.nextDouble();
		EstadoDoTombador estado = x < 0.55 ? EstadoDoTombador.DEITADO : x < 0.90 ? EstadoDoTombador.ERGUIDO : EstadoDoTombador.TORTO;
		int alto = estado == EstadoDoTombador.ERGUIDO ? 8 : 3;
		// ao lado da moega: do lado +u (a plataforma subindo para o fundo), ou do −u, depois do caminhão de hoje (o mu − 5); os lugares em volta,
		// do mais perto para o mais longe, nos dois sentidos
		int[] at = null;
		int[] dus = {6, 8, 10, -12, -14, 12, -16, 14, 16, -18, 18, -20, 20, -22, 22, -24, 24, -26};
		int[] dvs = {1, 4, -4, 8, -8, 12, -12, 16, -16, 20};
		for (int du : dus) {
			for (int dv : dvs) {
				for (int s : new int[] {1, -1}) {
					if (at == null && livre(o, mu + du, mv + dv, s, alto)) {
						at = new int[] {mu + du, mv + dv, s};
					}
				}
			}
		}
		if (at == null && estado != EstadoDoTombador.DEITADO) {
			// a erguida (ou a torta) sem o alto livre: a deitada, que só pede o chão
			estado = EstadoDoTombador.DEITADO;
			for (int du : dus) {
				for (int dv : dvs) {
					for (int s : new int[] {1, -1}) {
						if (at == null && livre(o, mu + du, mv + dv, s, 3)) {
							at = new int[] {mu + du, mv + dv, s};
						}
					}
				}
			}
		}
		if (at == null) {
			marcos.add(new Desenhos.Marco("tombador_sem_lugar", mu, mv, 0));
			return;
		}
		int u0 = at[0];
		int v0 = at[1];
		int s = at[2];
		boolean grelha = r.nextDouble() < 0.7;
		int dir = s > 0 ? 0 : 2;
		// o fosso na ponta do pivô (o chão do lote trocado: a grelha ou a cantoneira do fosso aberto)
		for (int k = 1; k <= FOSSO; k++) {
			for (int a = 0; a < LARGURA_DO_TOMBADOR; a++) {
				boolean aberto = estado != EstadoDoTombador.DEITADO && !grelha;
				o.por(u0 + a, 0, v0 - s * k, Material.TOMBADOR, 1, aberto ? BlocosDa4R.TOMBADOR_SEM_GRELHA : BlocosDa4R.TOMBADOR_GRELHA);
			}
		}
		for (int k = 0; k < COMPRIMENTO_DO_TOMBADOR; k++) {
			int v = v0 + s * k;
			for (int a = 0; a < LARGURA_DO_TOMBADOR; a++) {
				switch (estado) {
					case DEITADO -> o.por(u0 + a, 0, v, Material.TOMBADOR, dir, BlocosDa4R.TOMBADOR_DEITADO);
					case ERGUIDO -> {
						double h = 2 + k * SUBIDA;
						int y = 1 + (int) Math.floor(h / 16);
						int altura = (int) Math.floor(h - 16 * Math.floor(h / 16));
						o.por(u0 + a, y, v, Material.TOMBADOR_INCLINADO, dir, Math.min(15, altura));
					}
					case TORTO -> o.por(u0 + a, 1, v, Material.TOMBADOR, dir, BlocosDa4R.TOMBADOR_TORTO | (k % 3 == 0 ? 8 : 0));
				}
			}
		}
		// o chão debaixo da erguida e da torta: o concreto do fundo do fosso (a cava rasa da plataforma)
		if (estado != EstadoDoTombador.DEITADO) {
			for (int k = 0; k < COMPRIMENTO_DO_TOMBADOR; k++) {
				for (int a = 0; a < LARGURA_DO_TOMBADOR; a++) {
					o.por(u0 + a, 0, v0 + s * k, Material.CONCRETO);
				}
			}
			// na erguida, um cilindro debaixo de cada virada da placa (onde ela sobe um bloco: a célula de baixo encosta na placa de antes e na
			// de cima; nada fica solto no ar)
			if (estado == EstadoDoTombador.ERGUIDO) {
				for (int k = 1; k < COMPRIMENTO_DO_TOMBADOR; k++) {
					int yAntes = 1 + (int) Math.floor((2 + (k - 1) * SUBIDA) / 16);
					int yAgora = 1 + (int) Math.floor((2 + k * SUBIDA) / 16);
					if (yAgora > yAntes && o.em(u0 + 1, yAntes, v0 + s * k) == Material.NADA) {
						o.por(u0 + 1, yAntes, v0 + s * k, Material.TOMBADOR, dir, BlocosDa4R.TOMBADOR_CILINDRO);
					}
				}
			}
			// os cilindros esticados (a terceira célula, debaixo da placa: o tubo a 45 graus chega nela); na torta, um só
			int kc = 3;
			o.por(u0 + 1, 1, v0 + s * kc, Material.TOMBADOR, dir, BlocosDa4R.TOMBADOR_CILINDRO);
			if (estado == EstadoDoTombador.ERGUIDO) {
				o.por(u0 + 2, 1, v0 + s * kc, Material.TOMBADOR, dir, BlocosDa4R.TOMBADOR_CILINDRO);
			}
		}
		// a mureta listrada do lado de fora, junto do pivô (3 células)
		for (int k = 0; k < 3; k++) {
			o.por(u0 - 1, 1, v0 + s * k, Material.TOMBADOR, 3, BlocosDa4R.TOMBADOR_MURETA);
		}
		String nome = switch (estado) {
			case DEITADO -> "tombador_deitado";
			case ERGUIDO -> "tombador_erguido";
			case TORTO -> "tombador_torto";
		};
		marcos.add(new Desenhos.Marco(nome, u0 + LARGURA_DO_TOMBADOR / 2.0, v0 + 0.5, s));
		if (estado != EstadoDoTombador.DEITADO) {
			marcos.add(new Desenhos.Marco(grelha ? "tombador_com_grelha" : "tombador_sem_grelha", u0 + LARGURA_DO_TOMBADOR / 2.0, v0 - s * 1.0, s));
		}
	}

	/** O CONTRATO tombador do lote (a 4C: o caminhão em cima da erguida), pelo marco; null se o lote não tem. */
	public static Tombador tombador(Desenhos.Lote lote) {
		for (Desenhos.Marco m : lote.marcos()) {
			EstadoDoTombador e = switch (m.nome()) {
				case "tombador_deitado" -> EstadoDoTombador.DEITADO;
				case "tombador_erguido" -> EstadoDoTombador.ERGUIDO;
				case "tombador_torto" -> EstadoDoTombador.TORTO;
				default -> null;
			};
			if (e != null) {
				return new Tombador((int) Math.floor(m.u() - LARGURA_DO_TOMBADOR / 2.0), (int) Math.floor(m.v()), m.altura() >= 0 ? 1 : -1, e,
						e == EstadoDoTombador.ERGUIDO ? 22.5 : 0);
			}
		}
		return null;
	}

	// ============================================================================================ o barrilete da química
	/** O barrilete ao pé de cada tanque (achado pela escada de mão e a parede de chapa): de 3 a 5 válvulas no cano do lado +u. */
	static void barriletes(Obra o, SplittableRandom r, List<Desenhos.Marco> marcos) {
		int feitos = 0;
		for (int v = 1; v < o.lv - 2; v++) {
			for (int u = 1; u < o.lu - 1; u++) {
				if (o.em(u, 1, v) != Material.ESCADA_DE_MAO || o.em(u, 1, v + 1) != Material.CHAPA || o.em(u, 0, v) == Material.NADA) {
					continue;
				}
				// a parede de lá: a primeira chapa depois do vão de dentro
				int w = v + 2;
				while (w < o.lv && o.em(u, 1, w) == Material.NADA) {
					w++;
				}
				if (w >= o.lv || o.em(u, 1, w) != Material.CHAPA) {
					continue;
				}
				int raio = (w - (v + 1)) / 2;
				int cv = v + 1 + raio;
				// o sorteio de cada tanque pela posição dele (o tanque que não cabe não muda o dos outros)
				SplittableRandom rt = sorteio(Povoados.mistura(o.dado(u, 0, cv, C_LOTE + 1) > 0.5 ? u * 31L + cv : u * 37L + cv * 7L), C_LOTE + 2);
				if (rt.nextDouble() >= BARRILETE) {
					continue;
				}
				if (barrilete(o, u + raio + 2, cv, rt)) {
					feitos++;
					marcos.add(new Desenhos.Marco("barrilete", u + raio + 2.5, cv + 0.5, 1));
				}
			}
		}
		if (feitos == 0) {
			marcos.add(new Desenhos.Marco("barrilete_sem_lugar", 0, 0, 0));
		}
	}

	/** O barrilete em (bu, cv): as válvulas de cv − n/2 a cv + n/2 no cano ao longo de v, as pontas em tubo (ou a de canto); diz se coube. */
	static boolean barrilete(Obra o, int bu, int cv, SplittableRandom r) {
		int n = 3 + r.nextInt(3);
		int va = cv - n / 2 - 1;
		int vb = va + n + 1;
		if (bu < 1 || bu + 1 >= o.lu || va < 1 || vb >= o.lv - 1) {
			return false;
		}
		for (int v = va; v <= vb; v++) {
			if (o.em(bu, 1, v) != Material.NADA || o.em(bu, 2, v) != Material.NADA || o.em(bu, 0, v) == Material.NADA) {
				return false;
			}
		}
		boolean crosta = r.nextDouble() < 0.3;
		// as pontas: o tubo deitado ao longo de v, ou a de canto (o cano que sobe do chão e vira para o barrilete)
		for (int ponta : new int[] {va, vb}) {
			if (r.nextDouble() < 0.3) {
				o.por(bu, 1, ponta, Material.VALVULA, ponta == va ? 2 : 0, BlocosDa4R.VALVULA_DE_CANTO | (crosta ? 8 : 0));
			} else {
				o.por(bu, 1, ponta, Material.TUBO, 2);
			}
		}
		for (int v = va + 1; v < vb; v++) {
			double x = r.nextDouble();
			int forma = x < 0.45 ? BlocosDa4R.VALVULA_FECHADA : x < 0.75 ? BlocosDa4R.VALVULA_ABERTA : BlocosDa4R.VALVULA_SEM_VOLANTE;
			o.por(bu, 1, v, Material.VALVULA, 0, forma | (crosta ? 8 : 0));
			// o volante caído no chão do lado (a metade das sem volante)
			if (forma == BlocosDa4R.VALVULA_SEM_VOLANTE && r.nextDouble() < 0.5 && o.em(bu + 1, 1, v) == Material.NADA && o.em(bu + 1, 0, v) != Material.NADA) {
				o.por(bu + 1, 1, v, Material.VALVULA, r.nextInt(4), BlocosDa4R.VOLANTE_NO_CHAO);
			}
		}
		return true;
	}

	// ============================================================================================ os fardos no armazém
	/** De 1 a 3 FARDOS junto do portão do armazém (a conta do Desenhos.armazem: o galpão em (4, 8), o portão no meio), longe da empilhadeira. */
	static void fardosNoArmazem(Obra o, long semente, SplittableRandom r, List<Desenhos.Marco> marcos) {
		int w = Math.min(o.lu - 8, 30 + new SplittableRandom(semente).nextInt(16));
		int pu = 4 + w / 2 - 2;
		int quantos = 1 + r.nextInt(3);
		int materia = r.nextInt(5);
		int feitos = 0;
		int[] us = r.nextBoolean() ? new int[] {pu - 2, pu - 3, pu - 4} : new int[] {pu + 6, pu + 7, pu + 8};
		for (int u : us) {
			if (feitos >= quantos) {
				break;
			}
			int v = 7;
			if (o.em(u, 1, v) != Material.NADA || o.em(u, 2, v) != Material.NADA) {
				continue;
			}
			double x = r.nextDouble();
			if (x < 0.15) {
				o.por(u, 1, v, Material.FARDO_ESTRAGADO, r.nextInt(4), materia);
			} else {
				o.por(u, 1, v, Material.FARDO_PRENSADO, r.nextInt(4), materia | (x > 0.9 ? 8 : 0));
				// empilhado de 2 (30% dos inteiros)
				if (x < 0.45 && o.em(u, 2, v) == Material.NADA) {
					o.por(u, 2, v, Material.FARDO_PRENSADO, r.nextInt(4), materia);
				}
			}
			feitos++;
		}
		if (feitos > 0) {
			marcos.add(new Desenhos.Marco("fardos", us[0] + 0.5, 7.5, 1));
		}
	}
}
