package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O COMÉRCIO DAS CIDADES (a ressalva 5 do dono, 17/10/2026: "gostaria de adicionar bancos e oficinas mecânicas nas cidades, além de
 * adicionar uma estrutura com ocorrência baixa nas cidades menores: as 'feirinhas', onde geralmente são vendidas frutas, comida, etc."). O
 * desenho de cada um sai de frente para o norte (a rua); o Arquiteto gira e estraga. Tudo sorteado pela semente do prédio: dois do mesmo
 * tipo não saem iguais. ⚑ As medidas, as chances e o que cada um tem são PROPOSTA do agente:
 * <ul>
 * <li>o BANCO (a agência): a fachada sóbria de pedra lisa com as pilastras de concreto e a faixa colorida sem letra; a porta de vidro
 * quebrada com a marquise; os CAIXAS ELETRÔNICOS arrombados embutidos na fachada; o salão com as janelas gradeadas; o BALCÃO dos caixas
 * atravessado, de concreto com o vidro em cima e a portinha dos funcionários; atrás dele, o COFRE num canto do fundo, de paredes de
 * concreto, com as GAVETAS abertas e vazias forrando as paredes e a PORTA REDONDA aberta, em pé na área dos caixas; na metrópole, às vezes
 * o andar de cima (os escritórios), com a escada atrás do balcão; o ar-condicionado na laje;</li>
 * <li>a OFICINA mecânica: o pátio de concreto na frente; o galpão de rua (a parede baixa e a chapa até o alto, o telhado de chapa, o
 * concreto liso nas vagas e o piso nos lados) com 1 a 3 PORTÕES de enrolar (aberto, amassado e meio descido, ou arrancado), a faixa colorida em cima; o FOSSO de inspeção numa
 * vaga, o ELEVADOR de duas colunas noutra; o escritório no canto da frente, com a janela e a porta para a rua; os pneus e os tambores;</li>
 * <li>a FEIRA (a feirinha, num quarteirão das vilas): o largo de calçada com as fileiras de BARRACAS de frente para os corredores (os canos
 * nos cantos, a LONA desbotada em cima, às vezes a aba pendurada, o toldo rasgado), as BANCAS de caixotes com as frutas podres ou secas, a
 * balança, os caixotes no chão; as barracas caídas (a lona no chão, a banca tombada) e as vagas vazias; os pallets nos becos, as árvores
 * mortas nos cantos e os postes.</li>
 * </ul>
 */
public final class PrediosDoComercio {
	static final int A = Predio.ALTURA_DO_ANDAR;
	static final int N = Estabelecimentos.N;
	static final int L = Estabelecimentos.L;
	static final int S = Estabelecimentos.S;
	static final int O = Estabelecimentos.O;
	/** O lote mínimo do banco (10 de frente, 9 de fundo: o lote mais fundo da vila de quarteirão curto tem 9) e da oficina. */
	public static final int BANCO_FRENTE = 10;
	public static final int BANCO_FUNDO = 9;
	public static final int OFICINA_FRENTE = 10;
	public static final int OFICINA_FUNDO = 9;
	/** O quarteirão mínimo da feira (os dois lados). */
	public static final int FEIRA_MINIMA = 15;

	private PrediosDoComercio() {
	}

	/** O desenho cabe no lote (largura na fachada 'w', fundo 'd')? */
	public static boolean cabe(Tipo tipo, int w, int d) {
		return switch (tipo) {
			case BANCO -> w >= BANCO_FRENTE && d >= BANCO_FUNDO;
			case OFICINA -> w >= OFICINA_FRENTE && d >= OFICINA_FUNDO;
			case FEIRA -> w >= FEIRA_MINIMA && d >= FEIRA_MINIMA;
			default -> false;
		};
	}

	static Desenho desenhar(Tipo tipo, int w, int d, int andares, double estado, SplittableRandom r) {
		return switch (tipo) {
			case BANCO -> banco(w, d, andares, estado, r);
			case OFICINA -> oficina(w, d, estado, r);
			case FEIRA -> feira(w, d, estado, r);
			default -> throw new IllegalArgumentException("não é do comércio: " + tipo);
		};
	}

	// ============================================================================================================== o banco
	/** A faixa colorida da agência (sem letra, sem logo): o azul 35%, o vermelho 25%, o amarelo 20%, o verde 15%, o branco 5%. */
	static Peca corDoBanco(SplittableRandom r) {
		double s = r.nextDouble();
		return s < 0.35 ? Peca.PAINEL_AZUL : s < 0.6 ? Peca.PAINEL_VERMELHO : s < 0.8 ? Peca.PAINEL_AMARELO : s < 0.95 ? Peca.PAINEL_VERDE
				: Peca.PAINEL_BRANCO;
	}

	private static Desenho banco(int w, int d, int andares, double estado, SplittableRandom r) {
		// o corpo: até 16 de largura (o lote largo da metrópole fica com o corredor do lado) e até 15 de fundo (o resto é o quintal)
		int bw = w > 16 ? 13 + r.nextInt(4) : w;
		int bx0 = w > bw && r.nextBoolean() ? w - bw : 0;
		int bx1 = bx0 + bw - 1;
		int bz0 = 1;
		int bz1 = Math.min(d - 1, bz0 + 14);
		int topo = andares * A;
		Volume v = new Volume(w, topo + 3, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			v.por(x, 0, 0, Peca.CALCADA);
			for (int z = bz0; z <= bz1; z++) {
				if (x < bx0 || x > bx1) {
					v.por(x, 0, z, Peca.CONCRETO);
				}
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		for (int k = 1; k < andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, null);
		}
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		int ix0 = bx0 + 1;
		int ix1 = bx1 - 1;
		int iz0 = bz0 + 1;
		int iz1 = bz1 - 1;
		int iw = ix1 - ix0 + 1;
		int id = iz1 - iz0 + 1;

		// ---- o cofre: num canto do fundo, de concreto, a porta redonda na parede de dentro
		int hd = Math.max(3, Math.min(id - 3, (int) Math.round(id * 0.42)));
		int zc = iz0 + hd;
		boolean cofreAEsquerda = r.nextBoolean();
		int vw = 2 + (iw >= 12 ? 1 : 0) + (iw >= 15 ? 1 : 0);
		int vz0 = Math.max(zc, iz1 - 6);
		int vxa = cofreAEsquerda ? ix0 : ix1 - vw + 1;
		int vxb = cofreAEsquerda ? ix0 + vw - 1 : ix1;
		int sx = cofreAEsquerda ? vxb + 1 : vxa - 1;
		int passo = cofreAEsquerda ? 1 : -1;
		for (int y = 1; y < A; y++) {
			for (int z = vz0; z <= iz1; z++) {
				v.por(sx, y, z, Peca.CONCRETO);
			}
			for (int x = Math.min(vxa, sx); x <= Math.max(vxb, sx); x++) {
				v.por(x, y, vz0, Peca.CONCRETO);
			}
		}
		for (int x = vxa; x <= vxb; x++) {
			for (int z = vz0 + 1; z <= iz1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		// as gavetas abertas e vazias: na parede de fora (do lado do prédio) e, no cofre de 3 de fundo ou mais, na do fundo
		int colunaDeFora = cofreAEsquerda ? vxa : vxb;
		for (int y = 1; y < A; y++) {
			for (int z = vz0 + 1; z <= iz1; z++) {
				v.por(colunaDeFora, y, z, Peca.GAVETAS_DO_COFRE, cofreAEsquerda ? L : O);
			}
			if (iz1 - vz0 >= 3) {
				for (int x = vxa; x <= vxb; x++) {
					if (x != colunaDeFora) {
						v.por(x, y, iz1, Peca.GAVETAS_DO_COFRE, N);
					}
				}
			}
		}
		// a boca da porta (2 × 2) na parede de dentro, junto da parede da frente do cofre; a porta aberta a 90 graus, a dobradiça na
		// beira de trás da boca: o disco fica na fileira de trás dela, para fora do cofre
		int oz0 = vz0 + 1;
		for (int z = oz0; z <= oz0 + 1; z++) {
			for (int y = 1; y <= 2; y++) {
				v.por(sx, y, z, Peca.AR);
			}
		}
		// ⛑ 17/10/2026 (a revisão): a dobradiça do modelo fica na beira da coluna 0 (a oeste do disco virado para o norte); com o cofre à
		// direita, o disco virado para o norte deixava a dobradiça na ponta de fora, longe da parede. Virado para o sul, a coluna 0 é a
		// colada na parede (a face de fora, com o volante, olha o fundo, como a porta que abre para fora de verdade)
		int rumoDaPorta = cofreAEsquerda ? N : S;
		for (int k = 1; k <= 2; k++) {
			for (int y = 1; y <= 2; y++) {
				v.por(sx + passo * k, y, oz0 + 1, Peca.PORTA_DO_COFRE, rumoDaPorta);
			}
		}

		// ---- o balcão dos caixas: atravessado em zc, de concreto com o vidro em cima até o teto; a portinha dos funcionários na ponta
		int ca = vz0 == zc ? (cofreAEsquerda ? sx + 1 : ix0) : ix0;
		int cb = vz0 == zc ? (cofreAEsquerda ? ix1 : sx - 1) : ix1;
		int portinha = cofreAEsquerda ? cb : ca;
		for (int x = ca; x <= cb; x++) {
			if (x == portinha) {
				for (int y = 1; y < A; y++) {
					v.por(x, y, zc, Peca.AR);
				}
				continue;
			}
			v.por(x, 1, zc, Peca.CONCRETO);
			for (int y = 2; y < A; y++) {
				Estabelecimentos.vidraca(v, x, y, zc, true, false, estado, r);
			}
		}

		// ---- a escada (o andar de cima): atrás do balcão, encostada na parede do lado da portinha, subindo para a frente
		if (andares >= 2 && iz1 - zc >= 4) {
			Arquiteto.lance(v, portinha, iz1, 0, -1, 0);
		}

		// ---- a fachada: a pedra lisa, as pilastras, a faixa colorida, a porta de vidro quebrada, os caixas e as janelas
		Peca faixa = corDoBanco(r);
		for (int x = bx0; x <= bx1; x++) {
			for (int y = 1; y <= topo + 1; y++) {
				if (v.em(x, y, bz0) == Peca.PAREDE) {
					v.por(x, y, bz0, Peca.PEDRA_LISA);
				}
			}
		}
		int n = bx1 - bx0 - 1;
		int porta = bx0 + 1 + (n - 2) / 2;
		boolean caixasAEsquerda = r.nextBoolean();
		int caixas = n >= 12 ? 3 : 2;
		// as pilastras ao lado da porta e no meio das janelas
		for (int y = 1; y <= topo; y++) {
			v.por(porta - 1, y, bz0, Peca.PILAR);
			v.por(porta + 2, y, bz0, Peca.PILAR);
		}
		for (int x = bx0; x <= bx1; x++) {
			v.por(x, A, bz0, faixa);
		}
		// a porta: as duas folhas de vidro (uma arrancada; a outra quebrada ainda no lugar, ou sumida) e a bandeira de vidro em cima
		boolean folha = r.nextDouble() < 0.5;
		for (int y = 1; y <= 2; y++) {
			v.por(porta, y, bz0, Peca.AR);
			v.por(porta + 1, y, bz0, folha ? Peca.VIDRO_QUEBRADO_X : Peca.AR);
		}
		v.por(porta, 3, bz0, Peca.VIDRO_QUEBRADO_X);
		v.por(porta + 1, 3, bz0, r.nextDouble() < 0.4 ? Peca.AR : Peca.VIDRO_QUEBRADO_X);
		// os caixas eletrônicos (dois blocos de alto, a tela para a rua), do lado deles; a pedra em cima
		int c0 = caixasAEsquerda ? porta - 1 - caixas : porta + 3;
		for (int k = 0; k < caixas; k++) {
			int x = c0 + k;
			if (x <= bx0 || x >= bx1) {
				continue;
			}
			v.por(x, 1, bz0, Peca.CAIXA_ELETRONICO, N);
			v.por(x, 2, bz0, Peca.CAIXA_ELETRONICO, N);
			v.por(x, 3, bz0, Peca.PEDRA_LISA);
		}
		// a marquise de concreto sobre a porta e os caixas (a meia laje presa na fachada)
		int m0 = Math.min(porta, c0) - 1;
		int m1 = Math.max(porta + 1, c0 + caixas - 1) + 1;
		for (int x = Math.max(bx0, m0); x <= Math.min(bx1, m1); x++) {
			v.por(x, 3, 0, Peca.LAJE_DE_CONCRETO);
		}
		// as janelas do salão: o resto da fachada do térreo (o vidro fumê ou o sujo), com uma pilastra a cada 3
		boolean fume = r.nextDouble() < 0.55;
		for (int x = bx0 + 1; x < bx1; x++) {
			if (v.em(x, 1, bz0) != Peca.PEDRA_LISA) {
				continue;
			}
			boolean pilastra = (x - bx0) % 4 == 0;
			for (int y = 1; y <= 3; y++) {
				if (pilastra) {
					v.por(x, y, bz0, Peca.PILAR);
				} else if (y >= 2) {
					Estabelecimentos.vidraca(v, x, y, bz0, true, fume, estado, r);
				}
			}
		}
		// as janelas gradeadas do salão nos lados (o banco tem grade) e as do andar de cima em todo o contorno
		for (int lado : new int[] {bx0, bx1}) {
			for (int z = iz0; z < zc; z += 2) {
				v.por(lado, 2, z, Peca.GRADE_Z);
				v.por(lado, 3, z, Peca.GRADE_Z);
			}
		}
		for (int k = 1; k < andares; k++) {
			for (int x = bx0 + 1; x < bx1; x++) {
				if ((x - bx0) % 3 != 0) {
					for (int y = k * A + 2; y <= k * A + 3; y++) {
						Estabelecimentos.vidraca(v, x, y, bz0, true, fume, estado, r);
						Estabelecimentos.vidraca(v, x, y, bz1, true, false, estado, r);
					}
				}
			}
			for (int z = bz0 + 1; z < bz1; z++) {
				if ((z - bz0) % 3 != 0) {
					for (int y = k * A + 2; y <= k * A + 3; y++) {
						Estabelecimentos.vidraca(v, bx0, y, z, false, false, estado, r);
						Estabelecimentos.vidraca(v, bx1, y, z, false, false, estado, r);
					}
				}
			}
		}
		// o ar-condicionado na laje
		for (int k = 1 + r.nextInt(3); k > 0; k--) {
			int x = bx0 + 2 + r.nextInt(Math.max(1, bw - 4));
			int z = bz0 + 2 + r.nextInt(Math.max(1, bz1 - bz0 - 3));
			v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
		}
		return new Desenho(v, false);
	}

	// ============================================================================================================ a oficina
	private static Desenho oficina(int w, int d, double estado, SplittableRandom r) {
		// o pátio de concreto da frente (cabe um carro de lado a partir de 4) e o galpão até o fundo; no lote largo, o corredor do lado
		int pz = d >= 15 ? 4 + r.nextInt(Math.min(3, d - 14)) : d >= 12 ? 2 : 1;
		int bw = w >= 16 ? w - 1 - r.nextInt(2) : w;
		int bx0 = w > bw && r.nextBoolean() ? w - bw : 0;
		int bx1 = bx0 + bw - 1;
		int bz0 = pz;
		int bz1 = d - 1;
		int h = 6;
		Volume v = new Volume(w, h + 2, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (z < bz0 || x < bx0 || x > bx1) {
					v.por(x, 0, z, r.nextDouble() < 0.05 ? Peca.CHAO : Peca.CONCRETO);
				}
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, h - 1, false);
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				// o piso de dentro (o concreto do estilo: a oficina é de concreto ou de reboco); onde fica o guardado e o entulho
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				if (!borda) {
					v.por(x, 0, z, Peca.PISO);
				}
				for (int y = 3; y < h; y++) {
					if (v.em(x, y, z) == Peca.PAREDE) {
						v.por(x, y, z, Peca.CHAPA);
					}
				}
				// o telhado de chapa por cima de tudo
				v.por(x, h, z, Peca.CHAPA);
			}
		}
		// as vagas: 1 a 3 portões de 4, com o pilar entre eles, de um lado da fachada; o resto é o escritório (ou parede)
		int vao = bx1 - bx0 - 1;
		int baias = Math.max(1, Math.min(3, (vao + 1) / 5));
		boolean daEsquerda = r.nextBoolean();
		int ocupado = baias * 5 - 1;
		int b0 = daEsquerda ? bx0 + 1 : bx1 - ocupado;
		int[] inicio = new int[baias];
		for (int b = 0; b < baias; b++) {
			inicio[b] = b0 + 5 * b;
			if (b > 0) {
				for (int y = 1; y < h; y++) {
					v.por(inicio[b] - 1, y, bz0, Peca.PILAR);
				}
			}
			portao(v, inicio[b], inicio[b] + 3, bz0, r);
			// o chão da vaga é o concreto liso (o entulho do estrago cai só no piso dos lados e do fundo: a vaga fica livre para o carro)
			for (int x = inicio[b]; x <= inicio[b] + 3; x++) {
				for (int z = bz0 + 1; z < bz1; z++) {
					v.por(x, 0, z, Peca.CONCRETO);
				}
			}
		}
		// a faixa colorida em cima dos portões (sem letra)
		Peca faixa = Estabelecimentos.corDePainel(r);
		for (int x = bx0; x <= bx1; x++) {
			v.por(x, h - 1, bz0, faixa);
		}
		// o fosso numa vaga e o elevador noutra (a vaga só: o fosso em 70%, senão o elevador)
		int fundo = bz1 - 1;
		int fosso = baias >= 2 ? r.nextInt(baias) : r.nextDouble() < 0.7 ? 0 : -1;
		int elevador = baias >= 2 ? (fosso + 1 + r.nextInt(baias - 1)) % baias : fosso < 0 ? 0 : -1;
		if (fosso >= 0) {
			int fx = inicio[fosso] + 1 + r.nextInt(2);
			int z0 = bz0 + 2;
			int comprimento = Math.min(5, fundo - z0 - 1);
			if (comprimento >= 3) {
				for (int z = z0; z < z0 + comprimento - 1; z++) {
					v.por(fx, 0, z, Peca.FOSSO);
				}
				v.por(fx, 0, z0 + comprimento - 1, Peca.FOSSO_DEGRAU);
			}
		}
		if (elevador >= 0) {
			int ez = bz0 + Math.max(2, Math.min(4, (fundo - bz0) / 2));
			for (int y = 1; y <= 3; y++) {
				v.por(inicio[elevador], y, ez, Peca.ELEVADOR, L);
				v.por(inicio[elevador] + 3, y, ez, Peca.ELEVADOR, O);
			}
		}
		// o escritório no canto da frente que sobrou (4 de largura ou mais: 3 de sala e a parede): a janela e a porta para a rua, a porta
		// para a oficina
		int s0 = daEsquerda ? b0 + ocupado + 1 : bx0 + 1;
		int s1 = daEsquerda ? bx1 - 1 : b0 - 1;
		if (s1 - s0 + 1 >= 4 && bz1 - bz0 >= 6) {
			int ex0 = daEsquerda ? s1 - 2 : s0;
			int ex1 = ex0 + 2;
			int ez1 = bz0 + 4;
			int lateral = daEsquerda ? ex0 - 1 : ex1 + 1;
			for (int y = 1; y < A; y++) {
				for (int z = bz0 + 1; z <= ez1; z++) {
					if (lateral > bx0 && lateral < bx1) {
						v.por(lateral, y, z, Peca.PAREDE);
					}
				}
				for (int x = Math.min(ex0, lateral); x <= Math.max(ex1, lateral); x++) {
					v.por(x, y, ez1, Peca.PAREDE);
				}
			}
			for (int x = ex0; x <= ex1; x++) {
				for (int z = bz0 + 1; z < ez1; z++) {
					v.por(x, 0, z, Peca.PISO);
					v.por(x, A, z, Peca.LAJE);
				}
			}
			// a porta da rua e a janela do escritório na fachada; a porta para a oficina na parede do fundo dele
			int pr = daEsquerda ? ex1 : ex0;
			v.por(pr, 1, bz0, Peca.AR);
			v.por(pr, 2, bz0, Peca.AR);
			for (int x = ex0; x <= ex1; x++) {
				if (x != pr) {
					Estabelecimentos.vidraca(v, x, 2, bz0, true, false, estado, r);
				}
			}
			int pf = daEsquerda ? ex0 : ex1;
			v.por(pf, 1, ez1, Peca.AR);
			v.por(pf, 2, ez1, Peca.AR);
		}
		// as janelas altas dos lados e do fundo
		for (int z = bz0 + 2; z < bz1 - 1; z += 3) {
			Estabelecimentos.vidraca(v, bx0, h - 2, z, false, false, estado, r);
			Estabelecimentos.vidraca(v, bx1, h - 2, z, false, false, estado, r);
		}
		for (int x = bx0 + 2; x < bx1 - 1; x += 3) {
			Estabelecimentos.vidraca(v, x, h - 2, bz1, true, false, estado, r);
		}
		// os pneus empilhados e os tambores encostados no fundo e nos lados (fora das vagas)
		Estabelecimentos.espalhar(v, Peca.PNEUS, 2 + r.nextInt(3), bx0 + 1, fundo, bx1 - 1, fundo, 2, r);
		Estabelecimentos.espalhar(v, Peca.TAMBOR, 1 + r.nextInt(3), bx0 + 1, fundo - 1, bx1 - 1, fundo, 1, r);
		// no pátio da frente, os pneus velhos e um tambor encostados na fachada, fora da frente dos portões
		if (bz0 >= 2) {
			int p0 = daEsquerda ? b0 + ocupado : 0;
			int p1 = daEsquerda ? w - 1 : b0 - 1;
			Estabelecimentos.espalhar(v, Peca.PNEUS, 1 + r.nextInt(3), p0, bz0 - 1, p1, bz0 - 1, 3, r);
			Estabelecimentos.espalhar(v, Peca.TAMBOR, r.nextInt(2), p0, bz0 - 1, p1, bz0 - 1, 1, r);
		}
		return new Desenho(v, true);
	}

	/**
	 * O PORTÃO de enrolar da vaga (de a0 a a1 na parede z = fixo, 4 de alto): ABERTO (45%: só a última lâmina em cima, enrolado), AMASSADO
	 * (35%: meio descido, torto e furado, a beira de baixo irregular) ou ARRANCADO (20%: o vão aberto, um pedaço amassado pendurado).
	 */
	static void portao(Volume v, int a0, int a1, int fixo, SplittableRandom r) {
		double s = r.nextDouble();
		for (int a = a0; a <= a1; a++) {
			for (int y = 1; y <= 4; y++) {
				Peca peca = Peca.AR;
				if (s < 0.45) {
					peca = y == 4 ? Peca.PORTAO : Peca.AR;
				} else if (s < 0.8) {
					peca = y >= 3 || y == 2 && r.nextDouble() < 0.45 ? Peca.PORTAO_AMASSADO : Peca.AR;
				} else if (y == 4 && r.nextDouble() < 0.4) {
					peca = Peca.PORTAO_AMASSADO;
				}
				v.por(a, y, fixo, peca, L);
			}
		}
	}

	// ============================================================================================================== a feira
	/** As cores da lona, desbotadas. */
	private static final Peca[] LONAS = {Peca.LONA_AZUL, Peca.LONA_LARANJA, Peca.LONA_VERDE, Peca.LONA_AMARELA, Peca.LONA_VERMELHA};

	/** O quadro da feira: as fileiras correm em 'u'; as barracas ficam de frente para os corredores, em 't'. */
	private record Quadro(Volume v, boolean emX) {
		int x(int u, int t) {
			return this.emX ? u : t;
		}

		int z(int u, int t) {
			return this.emX ? t : u;
		}

		/** O rumo do lado +t (1) ou -t (-1). */
		int rumo(int sinal) {
			return this.emX ? (sinal > 0 ? S : N) : (sinal > 0 ? L : O);
		}

		void por(int u, int y, int t, Peca peca, int rumo) {
			this.v.por(this.x(u, t), y, this.z(u, t), peca, rumo);
		}

		void por(int u, int y, int t, Peca peca) {
			this.v.por(this.x(u, t), y, this.z(u, t), peca);
		}

		Peca em(int u, int y, int t) {
			return this.v.em(this.x(u, t), y, this.z(u, t));
		}
	}

	private static Desenho feira(int w, int d, double estado, SplittableRandom r) {
		Volume v = new Volume(w, 8, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.08 ? Peca.CHAO : Peca.CALCADA);
			}
		}
		boolean emX = w >= d;
		Quadro q = new Quadro(v, emX);
		int lu = emX ? w : d;
		int lt = emX ? d : w;
		int m = 2;
		// as filas duplas: a barraca (2), o corredor (3), a barraca (2) e o beco (2) até a próxima
		int filas = Math.max(1, (lt - 2 * m + 2) / 9);
		int total = filas * 9 - 2;
		int t0 = (lt - total) / 2;
		double caida = 0.1 + 0.2 * (1 - estado);
		double vazia = 0.06 + 0.06 * (1 - estado);
		for (int f = 0; f < filas; f++) {
			int ta = t0 + 9 * f;
			// a fileira de cá (a frente em ta + 1, de frente para +t) e a de lá (a frente em ta + 5, de frente para -t)
			fileira(q, m, lu - m - 1, ta + 1, ta, 1, caida, vazia, estado, r);
			fileira(q, m, lu - m - 1, ta + 5, ta + 6, -1, caida, vazia, estado, r);
			// o beco atrás (os pallets, os caixotes), menos depois da última
			if (f + 1 < filas) {
				int tb = ta + 7 + r.nextInt(2);
				for (int k = 1 + r.nextInt(3); k > 0; k--) {
					int u = m + r.nextInt(Math.max(1, lu - 2 * m));
					if (!q.em(u, 1, tb).solida()) {
						double s = r.nextDouble();
						q.por(u, 1, tb, s < 0.4 ? Peca.PALLET_PILHA : s < 0.7 ? Peca.PALLET_VAZIO : Peca.CAIXOTES, r.nextInt(4));
					}
				}
			}
		}
		// as árvores mortas nos cantos (os canteiros de terra) e os postes no meio de dois lados
		int[][] cantos = {{1, 1}, {w - 2, 1}, {1, d - 2}, {w - 2, d - 2}};
		for (int[] c : cantos) {
			if (r.nextDouble() < 0.6 && !v.em(c[0], 1, c[1]).solida()) {
				v.por(c[0], 0, c[1], Peca.CHAO);
				for (int y = 1; y <= 2 + r.nextInt(2); y++) {
					v.por(c[0], y, c[1], Peca.TRONCO);
				}
			}
		}
		int[][] postes = emX ? new int[][] {{w / 2, 0}, {w / 2, d - 1}} : new int[][] {{0, d / 2}, {w - 1, d / 2}};
		for (int[] c : postes) {
			if (v.em(c[0], 1, c[1]).solida()) {
				continue;
			}
			double s = r.nextDouble();
			if (s < 0.5) {
				for (int y = 1; y <= 5; y++) {
					v.por(c[0], y, c[1], Peca.POSTE);
				}
				v.por(c[0], 6, c[1], Peca.LUMINARIA);
			} else if (s < 0.85) {
				Estabelecimentos.postePartido(v, c[0], c[1], 2 + r.nextInt(2), r.nextInt(4));
			}
		}
		return new Desenho(v, false);
	}

	/**
	 * Uma fileira de barracas de u0 a u1: a frente (a banca) em tf, o fundo em tb, de frente para o corredor do lado 'sinal' (+t ou -t).
	 * Cada barraca tem 3 ou 4 de largura (às vezes 1 de folga até a próxima): de pé, caída (o vento e o tempo) ou a vaga vazia.
	 */
	private static void fileira(Quadro q, int u0, int u1, int tf, int tb, int sinal, double caida, double vazia, double estado,
			SplittableRandom r) {
		int u = u0;
		while (u + 2 <= u1) {
			int largura = Math.min(u1 - u + 1, r.nextDouble() < 0.55 ? 3 : 4);
			if (largura < 3) {
				break;
			}
			double s = r.nextDouble();
			if (s < vazia) {
				vaga(q, u, u + largura - 1, tf, tb, sinal, r);
			} else if (s < vazia + caida) {
				barracaCaida(q, u, u + largura - 1, tf, tb, sinal, r);
			} else {
				barraca(q, u, u + largura - 1, tf, tb, sinal, estado, r);
			}
			u += largura + (r.nextDouble() < 0.3 ? 1 : 0);
		}
	}

	/** A barraca de pé: os quatro canos, as bancas na frente, os caixotes atrás, a lona em cima (às vezes a aba e o toldo rasgado). */
	private static void barraca(Quadro q, int ua, int ub, int tf, int tb, int sinal, double estado, SplittableRandom r) {
		Peca lona = LONAS[r.nextInt(LONAS.length)];
		int rumo = q.rumo(sinal);
		for (int t : new int[] {tf, tb}) {
			for (int y = 1; y <= 2; y++) {
				q.por(ua, y, t, Peca.POSTE);
				q.por(ub, y, t, Peca.POSTE);
			}
		}
		for (int u = ua + 1; u < ub; u++) {
			q.por(u, 1, tf, r.nextDouble() < 0.06 ? Peca.BANCA_TOMBADA : Peca.BANCA, rumo);
			double s = r.nextDouble();
			if (s < 0.45) {
				q.por(u, 1, tb, Peca.CAIXOTES, r.nextInt(4));
			} else if (s < 0.7) {
				q.por(u, 1, tb, Peca.BANCA, rumo);
			}
		}
		// a lona: o teto da barraca e, em 60%, a beira por cima do corredor; os furos (mais no feira mais acabada)
		int ta = tf + sinal;
		boolean beira = r.nextDouble() < 0.6;
		double furo = 0.06 + 0.15 * (1 - estado);
		boolean toldo = beira && r.nextDouble() < 0.2;
		Peca corDoToldo = r.nextBoolean() ? Peca.TOLDO_VERMELHO : r.nextBoolean() ? Peca.TOLDO_VERDE : Peca.TOLDO_AZUL;
		for (int u = ua; u <= ub; u++) {
			for (int t : beira ? new int[] {tb, tf, ta} : new int[] {tb, tf}) {
				boolean doCano = (u == ua || u == ub) && t != ta;
				if (!doCano && r.nextDouble() < furo) {
					continue;
				}
				if (t == ta && toldo) {
					q.por(u, 3, t, corDoToldo, rumo);
				} else {
					q.por(u, 3, t, lona, rumo);
				}
			}
		}
		// a aba pendurada na beira de fora (debaixo da lona): de 1 a 3 pedaços
		if (r.nextDouble() < 0.3) {
			int t = beira ? ta : tf;
			int de = ua + r.nextInt(ub - ua + 1);
			for (int u = de; u <= Math.min(ub, de + r.nextInt(3)); u++) {
				if (q.em(u, 3, t).lona() && !q.em(u, 2, t).solida()) {
					q.por(u, 2, t, lona, rumo);
				}
			}
		}
	}

	/** A barraca caída: um ou dois canos de pé (às vezes partidos), a lona no chão, a banca tombada e os caixotes espalhados. */
	private static void barracaCaida(Quadro q, int ua, int ub, int tf, int tb, int sinal, SplittableRandom r) {
		Peca lona = LONAS[r.nextInt(LONAS.length)];
		int rumo = q.rumo(sinal);
		int[][] canos = {{ua, tf}, {ub, tf}, {ua, tb}, {ub, tb}};
		int dePe = 1 + r.nextInt(2);
		for (int k = 0; k < dePe; k++) {
			int[] c = canos[r.nextInt(4)];
			q.por(c[0], 1, c[1], Peca.POSTE);
			if (r.nextBoolean()) {
				q.por(c[0], 2, c[1], Peca.TOCO_DO_POSTE, r.nextInt(4));
			}
		}
		int banca = ua + 1 + r.nextInt(ub - ua - 1);
		q.por(banca, 1, tf, Peca.BANCA_TOMBADA, rumo);
		for (int u = ua; u <= ub; u++) {
			for (int t : new int[] {tf, tb, tf + sinal}) {
				if (q.em(u, 1, t).solida()) {
					continue;
				}
				double s = r.nextDouble();
				if (s < 0.55) {
					q.por(u, 1, t, lona, rumo);
				} else if (s < 0.7) {
					q.por(u, 1, t, Peca.CAIXOTES, r.nextInt(4));
				}
			}
		}
	}

	/** A vaga vazia: o feirante não veio (ou levaram tudo): um ou dois montes de caixotes. */
	private static void vaga(Quadro q, int ua, int ub, int tf, int tb, int sinal, SplittableRandom r) {
		for (int k = 1 + r.nextInt(2); k > 0; k--) {
			int u = ua + r.nextInt(ub - ua + 1);
			int t = r.nextBoolean() ? tf : tb;
			if (!q.em(u, 1, t).solida()) {
				q.por(u, 1, t, Peca.CAIXOTES, r.nextInt(4));
			}
		}
	}
}
