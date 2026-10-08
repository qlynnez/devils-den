package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.ruinas.estrada.JuntasDoPoste.Forma;

/**
 * A CONFERÊNCIA DAS JUNTAS em toda parte (07/10/2026; o pedido do dono: "O bloco de poste horizontal não se liga ao
 * vertical, assim como o bloco do semáforo não se conecta ao poste horizontal... deveriam se unir de forma semelhante aos
 * trilhos, o que é crucial"). Uma grade de peças de poste, montada pelo teste de cada escritor a partir do PLANO dele (a
 * rotatória, o aeroporto, o metrô, a passagem de nível; nunca do mundo), e as regras:
 * 1. todo braço (o cano deitado na meia altura, a ponta, a abraçadeira, a partida) chega, ao longo do eixo, num cotovelo
 *    virado para ele ou numa cruz do mesmo eixo; a ponta livre do braço é a PONTA ou a PARTIDA virada para fora, nunca o
 *    cano cortado reto;
 * 2. todo cotovelo tem o braço na frente, o cano embaixo e nada do poste em cima; a cruz tem os dois braços;
 * 3. toda luminária está presa: no braço (a ponta ou a abraçadeira logo em cima), sentada no poste (o cano em pé embaixo)
 *    ou caída no chão (o chão embaixo); nenhuma no teto, solta;
 * 4. o cano em pé termina em alguma coisa: outro cano, o cotovelo, a cruz, o toco com as lascas, o poste torto, a luminária
 *    sentada ou o que o escritor põe em cima (o TOPO: a biruta, a luz de pista, o painel do totem). O cano cortado reto,
 *    com nada em cima, é o poste partido sem a quebra;
 * 5. nada fica em cima do toco;
 * 6. o pé do caído partido fica no chão e encosta no toco de trás, com as lascas para o mesmo lado (o da queda); o pé
 *    arrancado fica no chão sem toco atrás; todo cano caído fica no chão e, ao longo do eixo, chega no pé do caído.
 * O CHÃO é dito pelo teste (a célula CHAO: o calçamento, o pavimento em H). Os rumos: 0 norte, 1 leste, 2 sul, 3 oeste; no
 * braço reto e no cano caído, o rumo só dá o eixo (ímpar: X).
 */
public final class ConferenciaDasJuntas {
	/** O que há numa célula. */
	public enum Tipo {
		/** o cano em pé, reto */
		POSTE,
		/** o braço reto (o POSTE deitado na meia altura) */
		BRACO,
		/** uma peça do PecaDoPoste (a forma e o rumo) */
		PECA,
		/** o cano caído no chão (o PosteCaido) */
		CAIDO,
		/** a luminária (presa: 0 no teto, 1 no braço, 2 no poste, 3 no chão) */
		LUMINARIA,
		/** o poste torto (o batido, o dobrado) */
		TORTO,
		/** o que o escritor põe em cima do cano (a biruta, a luz de pista, o painel) */
		TOPO,
		/** o chão firme */
		CHAO
	}

	/** Uma célula: o tipo, a forma (na PECA), o rumo e, na luminária, onde ela está presa. */
	public record Celula(Tipo tipo, Forma forma, int rumo, int presa) {
	}

	private final Map<Long, Celula> celulas = new HashMap<>();
	private final Map<Long, int[]> lugares = new HashMap<>();

	private static long chave(int x, int y, int z) {
		return ((long) (x & 0x3FFFFF) << 42) | ((long) (y & 0xFFFFF) << 22) | (z & 0x3FFFFF);
	}

	public void por(int x, int y, int z, Tipo tipo, Forma forma, int rumo, int presa) {
		long k = chave(x, y, z);
		this.celulas.put(k, new Celula(tipo, forma, rumo & 3, presa));
		this.lugares.put(k, new int[] {x, y, z});
	}

	public void por(int x, int y, int z, Tipo tipo) {
		this.por(x, y, z, tipo, Forma.RETO, 0, 0);
	}

	/** A célula de uma peça do poste da conta (PostesDeLuz.Peca), com o pé em (x, y, z). */
	public void por(int x, int y, int z, PostesDeLuz.Peca c) {
		int px = x + c.dx();
		int py = y + c.dy();
		int pz = z + c.dz();
		switch (c.parte()) {
			case POSTE, BRACO, DEITADO -> {
				if (c.forma() != Forma.RETO) {
					this.por(px, py, pz, Tipo.PECA, c.forma(), c.rumo(), 0);
				} else {
					this.por(px, py, pz, c.parte() == PostesDeLuz.Parte.POSTE ? Tipo.POSTE : c.parte() == PostesDeLuz.Parte.BRACO ? Tipo.BRACO : Tipo.CAIDO,
							Forma.RETO, c.rumo(), 0);
				}
			}
			case LUMINARIA -> this.por(px, py, pz, Tipo.LUMINARIA, Forma.RETO, 0, c.presaNoBraco() ? 1 : 0);
			case LUMINARIA_CAIDA -> this.por(px, py, pz, Tipo.LUMINARIA, Forma.RETO, 0, 3);
			case TORTO -> this.por(px, py, pz, Tipo.TORTO, Forma.RETO, c.rumo(), 0);
		}
	}

	public Celula em(int x, int y, int z) {
		return this.celulas.get(chave(x, y, z));
	}

	private boolean e(int x, int y, int z, Tipo t) {
		Celula c = this.em(x, y, z);
		return c != null && c.tipo() == t;
	}

	private boolean peca(int x, int y, int z, Forma f) {
		Celula c = this.em(x, y, z);
		return c != null && c.tipo() == Tipo.PECA && c.forma() == f;
	}

	/** Um pedaço do braço (o reto, a ponta, a abraçadeira, a partida)? */
	private static boolean braco(Celula c) {
		return c != null && (c.tipo() == Tipo.BRACO
				|| c.tipo() == Tipo.PECA && (c.forma() == Forma.PONTA || c.forma() == Forma.ABRACADEIRA || c.forma() == Forma.PARTIDA));
	}

	/** O eixo da peça deitada: 1 ao longo de X, 0 ao longo de Z. */
	private static int eixo(Celula c) {
		return c.rumo() & 1;
	}

	/** O que segura o alto do cano em pé (regra 4). */
	private static boolean seguraOAlto(Celula c) {
		if (c == null) {
			return false;
		}
		return switch (c.tipo()) {
			case POSTE, TORTO, TOPO -> true;
			case PECA -> c.forma() == Forma.COTOVELO || c.forma() == Forma.CRUZ || c.forma() == Forma.TOCO;
			case LUMINARIA -> c.presa() == 2;
			default -> false;
		};
	}

	/** Os defeitos da grade (vazia: tudo ligado). */
	public List<String> defeitos() {
		List<String> d = new ArrayList<>();
		for (Map.Entry<Long, Celula> e : this.celulas.entrySet()) {
			int[] p = this.lugares.get(e.getKey());
			int x = p[0];
			int y = p[1];
			int z = p[2];
			Celula c = e.getValue();
			String onde = c + " em " + x + "," + y + "," + z;
			if (braco(c)) {
				this.braco(d, x, y, z, c, onde);
			}
			switch (c.tipo()) {
				case POSTE -> {
					if (!seguraOAlto(this.em(x, y + 1, z))) {
						d.add("o cano em pé cortado reto, sem nada em cima (o poste partido sem a quebra): " + onde);
					}
				}
				case LUMINARIA -> {
					boolean presa = switch (c.presa()) {
						case 1 -> this.peca(x, y + 1, z, Forma.PONTA) || this.peca(x, y + 1, z, Forma.ABRACADEIRA);
						case 2 -> this.e(x, y - 1, z, Tipo.POSTE);
						case 3 -> this.e(x, y - 1, z, Tipo.CHAO);
						default -> false;
					};
					if (!presa) {
						d.add("a luminária solta (presa " + c.presa() + " sem o braço, o poste ou o chão): " + onde);
					}
				}
				case CAIDO -> {
					if (!this.e(x, y - 1, z, Tipo.CHAO)) {
						d.add("o cano caído fora do chão: " + onde);
					}
					this.caido(d, x, y, z, c, onde);
				}
				case PECA -> this.pecaDoPoste(d, x, y, z, c, onde);
				default -> {
				}
			}
		}
		return d;
	}

	/** Regra 1: o braço chega num cotovelo (ou numa cruz) e a ponta livre é a ponta ou a partida. */
	private void braco(List<String> d, int x, int y, int z, Celula c, String onde) {
		int ex = eixo(c);
		boolean preso = false;
		for (int sentido : new int[] {1, -1}) {
			int rumo = ex == 1 ? (sentido > 0 ? 1 : 3) : (sentido > 0 ? 2 : 0);
			int[] s = JuntasDoPoste.passo(rumo);
			int cx = x;
			int cz = z;
			Celula ultima = c;
			while (true) {
				Celula n = this.em(cx + s[0], y, cz + s[1]);
				if (braco(n) && eixo(n) == ex) {
					cx += s[0];
					cz += s[1];
					ultima = n;
					continue;
				}
				if (n != null && n.tipo() == Tipo.PECA && n.forma() == Forma.COTOVELO) {
					int[] q = JuntasDoPoste.passo(n.rumo());
					if (q[0] == -s[0] && q[1] == -s[1]) {
						preso = true;
						break;
					}
				}
				if (n != null && n.tipo() == Tipo.PECA && n.forma() == Forma.CRUZ && eixo(n) == ex) {
					preso = true;
					break;
				}
				// a ponta livre deste lado: a última peça do braço é a ponta ou a partida, virada para fora
				boolean ponta = ultima.tipo() == Tipo.PECA && (ultima.forma() == Forma.PONTA || ultima.forma() == Forma.PARTIDA)
						&& JuntasDoPoste.passo(ultima.rumo())[0] == s[0] && JuntasDoPoste.passo(ultima.rumo())[1] == s[1];
				if (!ponta && ultima == c) {
					d.add("o braço acaba cortado reto (sem a ponta nem a partida): " + onde);
				}
				break;
			}
		}
		if (!preso) {
			d.add("o braço solto, sem o cotovelo do poste nem a cruz: " + onde);
		}
	}

	/** Regras 2, 5 e 6 nas peças. */
	private void pecaDoPoste(List<String> d, int x, int y, int z, Celula c, String onde) {
		int[] q = JuntasDoPoste.passo(c.rumo());
		switch (c.forma()) {
			case COTOVELO -> {
				Celula frente = this.em(x + q[0], y, z + q[1]);
				if (!braco(frente) || eixo(frente) != (c.rumo() & 1)) {
					d.add("o cotovelo sem o braço na frente: " + onde);
				}
				if (!this.e(x, y - 1, z, Tipo.POSTE)) {
					d.add("o cotovelo sem o cano embaixo: " + onde);
				}
				Celula acima = this.em(x, y + 1, z);
				if (acima != null && (acima.tipo() == Tipo.POSTE || acima.tipo() == Tipo.PECA)) {
					d.add("o cotovelo com o poste continuando em cima: " + onde);
				}
			}
			case CRUZ -> {
				Celula a = this.em(x + q[0], y, z + q[1]);
				Celula b = this.em(x - q[0], y, z - q[1]);
				if (!braco(a) || !braco(b)) {
					d.add("a cruz sem os dois braços: " + onde);
				}
			}
			case TOCO -> {
				Celula acima = this.em(x, y + 1, z);
				if (seguraOAlto(acima)) {
					d.add("alguma coisa em pé em cima do toco: " + onde);
				}
			}
			case CAIDO_PARTIDO -> {
				if (!this.e(x, y - 1, z, Tipo.CHAO)) {
					d.add("o pé do caído fora do chão: " + onde);
				}
				Celula toco = this.em(x - q[0], y, z - q[1]);
				if (toco == null || toco.tipo() != Tipo.PECA || toco.forma() != Forma.TOCO) {
					d.add("o pé do caído partido sem o toco atrás: " + onde);
				} else if (toco.rumo() != c.rumo()) {
					d.add("as lascas do toco não olham para o lado da queda: " + onde);
				}
			}
			case CAIDO_ARRANCADO -> {
				if (!this.e(x, y - 1, z, Tipo.CHAO)) {
					d.add("o pé do caído arrancado fora do chão: " + onde);
				}
				if (this.peca(x - q[0], y, z - q[1], Forma.TOCO)) {
					d.add("o caído arrancado com o toco atrás: " + onde);
				}
			}
			default -> {
			}
		}
	}

	/** Regra 6: o cano caído chega, ao longo do eixo, no pé do caído (o partido ou o arrancado). */
	private void caido(List<String> d, int x, int y, int z, Celula c, String onde) {
		int ex = eixo(c);
		for (int sentido : new int[] {1, -1}) {
			int rumo = ex == 1 ? (sentido > 0 ? 1 : 3) : (sentido > 0 ? 2 : 0);
			int[] s = JuntasDoPoste.passo(rumo);
			int cx = x;
			int cz = z;
			while (true) {
				Celula n = this.em(cx + s[0], y, cz + s[1]);
				if (n != null && n.tipo() == Tipo.CAIDO && eixo(n) == ex) {
					cx += s[0];
					cz += s[1];
					continue;
				}
				if (n != null && n.tipo() == Tipo.PECA && (n.forma() == Forma.CAIDO_PARTIDO || n.forma() == Forma.CAIDO_ARRANCADO) && eixo(n) == ex) {
					return;
				}
				break;
			}
		}
		d.add("o cano caído solto, longe do pé do caído: " + onde);
	}

	/** A contagem das peças, para as medidas dos testes. */
	public Map<String, Integer> contagem() {
		Map<String, Integer> m = new TreeMap<>();
		for (Celula c : this.celulas.values()) {
			String nome = switch (c.tipo()) {
				case PECA -> c.forma().name().toLowerCase();
				case LUMINARIA -> switch (c.presa()) {
					case 1 -> "luminárias no braço";
					case 2 -> "luminárias no poste";
					case 3 -> "luminárias caídas";
					default -> "luminárias no teto";
				};
				case CHAO -> null;
				default -> c.tipo().name().toLowerCase();
			};
			if (nome != null) {
				m.merge(nome, 1, Integer::sum);
			}
		}
		return m;
	}
}
