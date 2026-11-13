package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.ColetaNoChunk;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * O PATINETE ENCOSTADO (a 2ª parte da frente 4C, a seção E, 13/11/2026; a RegraDa4C2; o corte da 1C, a linha `patinete` da lista, RU 14:
 * "deitado de lado (o mais comum); de pé no descanso; ENCOSTADO NA PAREDE, NO POSTE, NA LIXEIRA OU NO ARCO"): parte dos patinetes da calçada da
 * metrópole (o NaCalcada.daParte3, o molde NaCalcada.patinete: deitados ou de pé no descanso) que ficam JUNTO de uma coisa de pé vira, NO LUGAR
 * (a mesma semente: a pintura, a ferrugem, o visor, a bateria; a troca no lugar), o patinete DE PÉ SEM O DESCANSO, inclinado de lado até a
 * manopla do guidão encostar na coisa. O molde é o Bicicletarios (a bicicleta presa no arco: a inclinação de 6 a 10 graus, a conta do "para fora"
 * pelo volume na pose).
 * <ul>
 * <li>As COISAS DE PÉ: o POSTE DE LUZ inteiro ou o toco alto da mesma calçada (PostesDeLuz: a coluna da beira de fora dela, o cano de 4 px no
 * meio do bloco; o toco só onde o cano passa da manopla) e a LIXEIRA inteira da frente da casa (PontosDeColeta: o cesto de 12 x 8 px no poste,
 * na coluna do meio-fio ou na de dentro; só onde o pé dela fica no chão do patinete: na calçada de laje, a lixeira fica na sapata, meio bloco
 * acima, e o guidão bateria no poste dela, debaixo do cesto).</li>
 * <li>JUNTO: a coisa na mesma calçada, a até ALCANCE blocos do meio do patinete ao longo da rua; o encostado anda até lá (o guidão no meio da coisa,
 * com um desvio sorteado), o mais perto primeiro.</li>
 * <li>A POSE: de pé (a rolagem de INCLINACAO_MINIMA a INCLINACAO_MAXIMA graus para a DIREITA, o lado sem o descanso: o descanso aberto fica no ar,
 * e o que segura é a coisa), ao longo da rua, a frente virada até GIRO_NO_POSTE graus para a coisa (no poste: o meio dele sai da coluna do poste,
 * onde o bloco do meio, que o mundo põe sempre, comeria o cano), a manopla da direita a VAO da face da coisa.</li>
 * <li>As TRAVAS: as da calçada (o NaCalcada: a calçada da própria rua com a laje, as margens das esquinas, o mobiliário, o monte, a mesma
 * altura, a rodovia perto, os outros postes a 1,5) e mais as peças da 1R e da 2R (o hidrante, o orelhão, a banca, a estação), os pontos de
 * coleta (menos a própria lixeira) e todos os veículos da calçada e do meio-fio de antes (os do Pecas4C2.outrosDaCalcada, as pilhas, as
 * estações, a ambulância de caixa, a frente dos prédios). A roda no chão de verdade, nada dentro da coisa, o bloco do meio fora da coluna dela.</li>
 * </ul>
 * Ficam de fora (o relatório da seção E diz o porquê): o ARCO DO BICICLETÁRIO (só as vilas têm bicicletário, Sinalizacao, e os patinetes da calçada
 * são só da metrópole) e a PAREDE DO PRÉDIO (o lote começa a 1 bloco da beira da calçada; no meio fica a coluna do talude, cujo chão a conta não
 * sabe: o ChaoDaMetropole a proíbe pelo mesmo motivo; da calçada, o guidão não alcança a parede). Nenhum na metrópole da queda de avião (a queda
 * mexe no mobiliário dela: a lição do carro no hidrante). ⚑ Os números são proposta do agente; a palavra final é a foto no jogo.
 * <p>
 * Entra no mundo pelo gancho do Estacionar.veiculosDoChunk DEPOIS dos filtros da queda e da coleta (noChunk): o encostado na lixeira tem a
 * pegada na coluna dela (o guidão encosta no cesto; a caixa da colisão é o volume do patinete inteiro) e o filtro da coleta o tiraria; quem
 * confere os outros pontos de coleta é a conta daqui. Os pedaços na coluna da coisa só entram onde o bloco está livre (o Estacionar): nunca no
 * cano nem na lixeira.
 */
public final class PatinetesEncostados {
	/** O sal do encostado (a faixa da seção E). */
	public static final long SAL_DO_ENCOSTADO = 0xCA77_0095L;
	/**
	 * A chance de o patinete que tem a coisa ao lado virar o encostado (proposta do agente; a medida, 13/11/2026: dos que cabem, a fração fica
	 * abaixo dos 60% da ficha: o PatinetesEncostadosTest).
	 */
	static final double ENCOSTADO = 0.5;
	/** Junto: a coisa a até isto (blocos, ao longo da rua) do meio do patinete, na mesma calçada. */
	public static final double ALCANCE = 3.0;
	/** A inclinação de lado (graus), sorteada entre as duas: a da bicicleta presa no arco (Bicicletarios). */
	static final double INCLINACAO_MINIMA = 6;
	static final double INCLINACAO_MAXIMA = 10;
	/**
	 * O giro da frente para o poste (graus): de GIRO_NO_POSTE a GIRO_NO_POSTE + 4, e mais 4 e 8 se o bloco do meio cair na coluna do poste. O cano
	 * fica no meio do bloco (6 px da beira): reto, o meio do patinete inclinado (a sombra dele) ficava de 0 a 0,6 px dentro da coluna do poste.
	 */
	static final double GIRO_NO_POSTE = 8;
	/** O giro na lixeira (graus, para um lado ou o outro: a face do cesto fica de 3 a 4,5 px da beira do bloco, o meio sai da coluna dela). */
	static final double GIRO_NA_LIXEIRA = 3;
	/** O vão (blocos) entre a manopla e a face da coisa: encostada, sem entrar nela (o do Bicicletarios). */
	static final double VAO = 0.02;
	/** A folga do volume até o meio-fio e até a beira de fora da calçada (blocos; a do NaCalcada). */
	private static final double FOLGA = 0.05;
	/** Longe dos outros postes de luz do mesmo lado (blocos, ao longo da rua; a do NaCalcada). */
	private static final double LONGE_DO_POSTE = 1.5;
	/** A manopla fica na altura da face da coisa com esta folga em cima e embaixo (blocos: 1/4 de px). */
	private static final double FOLGA_NA_ALTURA = 0.25 / 16;
	/** A meia largura do cano do poste de luz (o bloco Poste: de 6 a 10 px). */
	private static final double CANO = 2 / 16.0;
	/**
	 * A LIXEIRA de cada modelo (o lab/gera_coleta.py; o cesto ao longo da rua, a FACING para ela), em px a partir do meio do bloco: o quanto a
	 * face vem para fora (a protrusão: a suspensa, o prisma estreito de 3 a 13; a de grade, a borda de ferro da boca de 3,7 a 12,3; a com tampa, a
	 * chapa de 3,5 a 12,5), a meia largura ao longo da rua em que a face vale (a suspensa só no prisma estreito, de 4,5 a 11,5) e a altura do
	 * cesto acima do pé do bloco (de y0 a y0 + 8; a de grade, de 7).
	 */
	private static final double[][] LIXEIRA = {{5, 3.5, 13, 21}, {4.3, 6, 12, 19}, {4.5, 6, 11, 19}};
	/** Os 4 cantos de fora da manopla da DIREITA (lab/veiculos/patinete.py: x 3 a 4,5, y 18 a 19, z -5,5 a -4,5), em blocos. */
	private static final double[][] MANOPLA = {{4.5 / 16, 18 / 16.0, -5.5 / 16}, {4.5 / 16, 19 / 16.0, -5.5 / 16}, {4.5 / 16, 18 / 16.0, -4.5 / 16},
			{4.5 / 16, 19 / 16.0, -4.5 / 16}};

	/** As coisas de pé em que o patinete encosta. */
	public enum Coisa {
		POSTE, LIXEIRA
	}

	/**
	 * Uma coisa de pé da calçada: a coisa, a coluna (bx, bz), a estação do meio dela, o lado da rua (+1 ou -1), o |lado| do meio dela, o quanto a
	 * face vem para fora do meio (blocos), a meia largura da face ao longo da rua, o pé (o y do bloco de baixo) e a face de 'baixo' a 'alto' acima
	 * dele (blocos), e o modelo (a lixeira; -1 o poste).
	 */
	record CoisaDePe(Coisa coisa, int bx, int bz, double estacao, int lado, double a, double protrusao, double meiaLargura, int pe, double baixo, double alto,
			int modelo) {
	}

	/** O patinete da calçada que virou o encostado: o de antes, o encostado, a coisa e a coluna dela. */
	public record Item(Carro antes, Carro encostado, Coisa coisa, int bx, int bz) {
	}

	private static final Map<Long, List<Item>> DAS_RUAS = new ConcurrentHashMap<>();

	private PatinetesEncostados() {
	}

	/** Esquece os encostados guardados (o mundo novo: o Veiculos4C2.esquecer; os testes). */
	static void esquecer() {
		DAS_RUAS.clear();
	}

	/** O patinete está encostado (de pé, apoiado no poste ou na lixeira)? Os da calçada, da zona e do metrô ficam no chão ou no descanso. */
	public static boolean encostado(Carro c) {
		return c.tipo() == TipoDeCarro.PATINETE && c.apoio() == Postura.Apoio.POSTE;
	}

	// ============================================================================================== o gancho do Estacionar
	/**
	 * O gancho do veiculosDoChunk (depois dos filtros da queda e da coleta): cada patinete da calçada de 'carros' que virou o encostado é trocado
	 * por ele, no mesmo lugar da lista (o encostado anda até ALCANCE e meio bloco: os chunks que têm uma célula dele têm o de antes na lista, pela
	 * margem da rua do NaCalcada.parte3Perto).
	 */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		if (!RegraDa4C2.ativa()) {
			return;
		}
		Map<Long, Item> trocas = null;
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() != TipoDeCarro.PATINETE || encostado(c)) {
				continue;
			}
			if (trocas == null) {
				trocas = new HashMap<>();
				int a = TipoDeCarro.ALCANCE_DA_RUA;
				for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
					if (t.rua()) {
						for (Item it : daRua(rodovias, t)) {
							trocas.put(it.antes().semente(), it);
						}
					}
				}
			}
			Item it = trocas.get(c.semente());
			if (it != null && it.antes().equals(c)) {
				carros.set(i, it.encostado());
			}
		}
	}

	// ============================================================================================== a rua
	/** Os encostados da rua 't' (só as da metrópole têm patinete na calçada), sorteados uma vez e guardados. */
	public static List<Item> daRua(Rodovias rodovias, Trecho t) {
		if (!t.rua()) {
			return List.of();
		}
		if (DAS_RUAS.size() > 8192) {
			DAS_RUAS.clear();
		}
		List<Item> g = DAS_RUAS.get(t.semente());
		if (g != null) {
			return g;
		}
		List<Item> novos = sortear(rodovias, t);
		List<Item> antes = DAS_RUAS.putIfAbsent(t.semente(), novos);
		return antes != null ? antes : novos;
	}

	/** A rua reta ao longo de x ou de z (a metrópole é uma grade; a diagonal fica de fora, como a estação da 2R). */
	static boolean reta(Trecho t) {
		return t.a().x() == t.b().x() || t.a().z() == t.b().z();
	}

	/** O bairro da rua, se ela é de uma metrópole sem a queda de avião e reta; senão null. */
	static NaCalcada.Bairro bairro(Rodovias rodovias, Trecho t) {
		if (!t.rua() || !reta(t)) {
			return null;
		}
		NaCalcada.Bairro b = NaCalcada.bairro(rodovias, t);
		return b == null || !b.metropole() || b.queda() != null ? null : b;
	}

	private static List<Item> sortear(Rodovias rodovias, Trecho t) {
		List<Carro> patinetes = new ArrayList<>();
		for (Carro c : NaCalcada.daParte3(rodovias, t)) {
			if (c.tipo() == TipoDeCarro.PATINETE) {
				patinetes.add(c);
			}
		}
		if (patinetes.isEmpty()) {
			return List.of();
		}
		NaCalcada.Bairro b = bairro(rodovias, t);
		if (b == null) {
			return List.of();
		}
		List<CoisaDePe> coisas = null;
		Contexto ctx = null;
		List<Item> l = new ArrayList<>();
		for (Carro p : patinetes) {
			// todos os sorteios primeiro (a sequência não muda se a coisa não serve)
			SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_ENCOSTADO));
			double u = q.nextDouble();
			double inclinacao = INCLINACAO_MINIMA + (INCLINACAO_MAXIMA - INCLINACAO_MINIMA) * q.nextDouble();
			double uGiro = q.nextDouble();
			double uDesvio = q.nextDouble();
			if (u >= ENCOSTADO) {
				continue;
			}
			if (coisas == null) {
				coisas = coisasDaRua(rodovias, t, b);
			}
			List<CoisaDePe> junto = junto(t, p, coisas);
			if (junto.isEmpty()) {
				continue;
			}
			if (ctx == null) {
				ctx = new Contexto(rodovias, t, b);
			}
			// o de antes que a coleta tira (a pegada numa lixeira ou numa caçamba) não está no mundo: nada a trocar
			if (ctx.naColeta(p, null)) {
				continue;
			}
			for (CoisaDePe k : junto) {
				Carro e = encostarNa(ctx, p, k, inclinacao, uGiro, uDesvio);
				if (e != null) {
					l.add(new Item(p, e, k.coisa(), k.bx(), k.bz()));
					ctx.trocar(p, e);
					break;
				}
			}
		}
		return List.copyOf(l);
	}

	/** As coisas de pé da rua 't' em que o patinete encosta: os postes de luz inteiros e os tocos, as lixeiras inteiras da calçada dela. */
	static List<CoisaDePe> coisasDaRua(Rodovias rodovias, Trecho t, NaCalcada.Bairro b) {
		List<CoisaDePe> l = new ArrayList<>();
		Via via = t.via();
		for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, rodovias.desgaste())) {
			// o inteiro (o cano reto até o cotovelo, 5 blocos) e o toco (sem a meia ponta das lascas de cima)
			if (p.estado() != PostesDeLuz.Estado.INTEIRO && p.estado() != PostesDeLuz.Estado.TOCO) {
				continue;
			}
			Povoados.Posicao q = Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5);
			if (q == null || Leito.faixa(via, Math.abs(q.lado())) != Leito.Faixa.CALCADA || rodovias.desgaste().ruido(p.x(), p.z(), 2.0, 14) < Leito.SEM_CALCADA) {
				continue;
			}
			int pe = pe(rodovias, t, p.x(), p.z(), q.estacao());
			if (b.noMonte(p.x(), p.z()) || b.explosaoPerto(p.x(), pe, p.z())) {
				continue;
			}
			double alto = p.estado() == PostesDeLuz.Estado.INTEIRO ? PostesDeLuz.ALTURA - 1 : p.toco() - 0.5;
			l.add(new CoisaDePe(Coisa.POSTE, p.x(), p.z(), q.estacao(), q.lado() >= 0 ? 1 : -1, Math.abs(q.lado()), CANO, CANO, pe, 0, alto, -1));
		}
		int x0 = Math.min(t.a().x(), t.b().x()) - 8;
		int z0 = Math.min(t.a().z(), t.b().z()) - 8;
		int x1 = Math.max(t.a().x(), t.b().x()) + 8;
		int z1 = Math.max(t.a().z(), t.b().z()) + 8;
		for (PontosDeColeta.Ponto p : PontosDeColeta.perto(rodovias, x0, z0, x1, z1)) {
			if (p.tipo() != PontosDeColeta.Tipo.LIXEIRA || p.naPista() || PontosDeColeta.forma(p.estado()) != PontosDeColeta.INTEIRA) {
				continue;
			}
			Leito le = Leito.em(b.vizinhas(t), p.x(), p.z());
			if (le == null || le.rua().semente() != t.semente() || le.faixa() != Leito.Faixa.CALCADA || b.noMonte(p.x(), p.z())
					|| b.explosaoPerto(p.x(), p.y(), p.z())) {
				continue;
			}
			double[] g = LIXEIRA[Math.max(0, Math.min(2, p.modelo()))];
			l.add(new CoisaDePe(Coisa.LIXEIRA, p.x(), p.z(), le.estacao(), le.lado() >= 0 ? 1 : -1, Math.abs(le.lado()), g[0] / 16, g[1] / 16, p.y(), g[2] / 16,
					g[3] / 16, p.modelo()));
		}
		return l;
	}

	/** O pé do poste da calçada (o y do bloco de baixo dele: em cima da sapata, que a Estrada põe no lugar da laje, ou da calçada sem ela). */
	private static int pe(Rodovias rodovias, Trecho t, int x, int z, double s) {
		double h = rodovias.greide().altura(t, Math.max(0, Math.min(t.comprimento(), s)));
		return (int) Math.ceil(Leito.topoDaCalcada(rodovias.desgaste(), x, z, h) - 1e-9);
	}

	/** As coisas de 'coisas' junto do patinete 'p' (a mesma calçada, a até ALCANCE blocos ao longo da rua), a mais perto primeiro. */
	static List<CoisaDePe> junto(Trecho t, Carro p, List<CoisaDePe> coisas) {
		Povoados.Posicao pp = Povoados.posicao(t, p.x(), p.z());
		List<CoisaDePe> l = new ArrayList<>();
		if (pp == null) {
			return l;
		}
		int lado = pp.lado() >= 0 ? 1 : -1;
		for (CoisaDePe k : coisas) {
			if (k.lado() == lado && Math.abs(k.estacao() - pp.estacao()) <= ALCANCE) {
				l.add(k);
			}
		}
		l.sort((a, c) -> Double.compare(Math.abs(a.estacao() - pp.estacao()), Math.abs(c.estacao() - pp.estacao())));
		return l;
	}

	/** As coisas de pé junto do patinete 'p' da calçada da rua 't' (a medida: os que têm a coisa ao lado), sem o sorteio. */
	static List<CoisaDePe> juntoDe(Rodovias rodovias, Trecho t, Carro p) {
		NaCalcada.Bairro b = bairro(rodovias, t);
		return b == null ? List.of() : junto(t, p, coisasDaRua(rodovias, t, b));
	}

	// ============================================================================================== o lugar
	/**
	 * O que a conta da rua confere: o bairro, as reservas do mobiliário (as de antes, as dos bloqueios e as da 1R), as colunas das peças da 1R e
	 * da 2R, os postes da rua e os veículos de antes que ninguém daqui encosta (os 'ocupados': o patinete que virou o encostado sai e o encostado
	 * entra).
	 */
	static final class Contexto {
		final Rodovias rodovias;
		final Trecho t;
		final NaCalcada.Bairro b;
		final double de;
		final double ate;
		final List<double[]> reservas = new ArrayList<>();
		final Set<Long> pecas = new HashSet<>();
		final List<PostesDeLuz.Poste> postes;
		final List<Carro> ocupados;

		Contexto(Rodovias rodovias, Trecho t, NaCalcada.Bairro b) {
			this.rodovias = rodovias;
			this.t = t;
			this.b = b;
			this.de = b.margem(t.a(), t);
			this.ate = t.comprimento() - b.margem(t.b(), t);
			Sinalizacao s = rodovias.sinalizacaoDe(t);
			if (s != null) {
				this.reservas.addAll(s.reservas(t));
				this.reservas.addAll(s.reservasDaParte3(t));
				// as peças da 1R e da 2R (o hidrante, o orelhão, a sirene, a banca, o abrigo, a estação): as colunas dos blocos de pé
				List<Sinalizacao.Objeto> l = new ArrayList<>(s.parte3());
				l.addAll(s.parte2R());
				for (Sinalizacao.Objeto o : l) {
					for (Sinalizacao.Bloco bl : o.blocos()) {
						Sinalizacao.Coisa c = bl.coisa();
						if (c != Sinalizacao.Coisa.LIVRE && c != Sinalizacao.Coisa.SAPATA && c != Sinalizacao.Coisa.PLATAFORMA && c != Sinalizacao.Coisa.PINTURA_NO_CHAO) {
							this.pecas.add(chave(bl.x(), bl.z()));
						}
					}
				}
			}
			this.reservas.addAll(rodovias.reservasDosBloqueios(t));
			this.postes = PostesDeLuz.doTrecho(t, rodovias.desgaste());
			this.ocupados = outros(rodovias, t);
		}

		/** O patinete 'antes' virou 'depois': sai da lista dos ocupados e o encostado entra. */
		void trocar(Carro antes, Carro depois) {
			this.ocupados.remove(antes);
			this.ocupados.add(depois);
		}

		/** Alguma coluna da pegada de 'c' é de um ponto de coleta (menos a coluna 'menos', a da lixeira em que ele encosta)? */
		boolean naColeta(Carro c, long[] menos) {
			int a = 3;
			int x0 = (int) Math.floor(c.x()) - a;
			int z0 = (int) Math.floor(c.z()) - a;
			Set<Long> colunas = NaColeta.colunas(PontosDeColeta.perto(this.rodovias, x0, z0, x0 + 2 * a, z0 + 2 * a));
			if (menos != null) {
				colunas.remove(chave((int) menos[0], (int) menos[1]));
			}
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				if (colunas.contains(chave(cel.x(), cel.z()))) {
					return true;
				}
			}
			return false;
		}
	}

	/**
	 * Os veículos de antes da rua 't' e do meio-fio dela que o encostado não encosta: os da calçada (o Pecas4C2.outrosDaCalcada: a Frota, a parte 3,
	 * a 3C, a 4C, as motos da polícia, o mototáxi, a moto de resgate, o carro do hidrante), as pilhas de patinetes, as coisas das estações dos
	 * compartilhados, a ambulância de caixa no lugar da van e os do meio-fio da frente dos prédios (a conta do Compartilhados4C2.doMeioFioPerto, na
	 * rua inteira). O articulado (o Articulados) lê a lista do chunk, com o encostado: ele é quem desvia.
	 */
	static List<Carro> outros(Rodovias rodovias, Trecho t) {
		List<Carro> l = new ArrayList<>(Pecas4C2.outrosDaCalcada(rodovias, t));
		l.addAll(Pecas4C2.daRua(rodovias, t));
		for (Compartilhados4C2.Item it : Compartilhados4C2.daRua(rodovias, t)) {
			l.add(it.carro());
		}
		for (Carro c : Frota.daEstrada(rodovias, t)) {
			if (c.tipo() == TipoDeCarro.AMBULANCIA) {
				Carro caixa = Veiculos4C2.ambulanciaDeCaixa(rodovias, t, c);
				if (caixa != null) {
					l.add(caixa);
				}
			}
		}
		int m = 16;
		int x0 = Math.min(t.a().x(), t.b().x()) - m;
		int z0 = Math.min(t.a().z(), t.b().z()) - m;
		int x1 = Math.max(t.a().x(), t.b().x()) + m;
		int z1 = Math.max(t.a().z(), t.b().z()) + m;
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (!NaFrente.temCarros(p.tipo()) || !p.encosta(x0, z0, x1, z1, 12 + TipoDeCarro.ALCANCE_DA_RUA)) {
					continue;
				}
				List<Carro> daFrente = NaFrente.doPredio(rodovias, p);
				if (p.tipo() == Predio.Tipo.DELEGACIA) {
					daFrente = Camburoes.daFrente(rodovias, p, daFrente);
				} else if (p.tipo() == Predio.Tipo.HOSPITAL) {
					daFrente = NoHospital.doPredio(rodovias, planta, p, daFrente).veiculos();
				}
				l.addAll(daFrente);
			}
		}
		l.addAll(CarrosFortes.dosBancosPerto(rodovias, x0, z0, x1, z1));
		for (Bombeiros4C.Item it : Bombeiros4C.perto(rodovias, x0, z0, x1, z1)) {
			l.add(it.carro());
		}
		l.addAll(NaColeta.perto(rodovias, x0, z0, x1, z1));
		return l;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * O patinete 'p' encostado na coisa 'k' (a inclinação e os dados do giro e do desvio já sorteados), ou null se não cabe. A rua é reta: a
	 * direção dela é a mesma em toda a estação; o patinete fica do lado da rua (para dentro da coisa: o poste e a lixeira de dentro) ou do lado de
	 * fora (a lixeira do meio-fio).
	 */
	static Carro encostarNa(Contexto ctx, Carro p, CoisaDePe k, double inclinacao, double uGiro, double uDesvio) {
		Trecho t = ctx.t;
		Via via = t.via();
		double[] dir = Povoados.direcaoNaEstacao(t, Math.max(0, Math.min(t.comprimento(), k.estacao())));
		// o patinete fica do lado de dentro (para a rua) da coisa da coluna de fora da calçada, e do lado de fora da coisa do meio-fio
		int dentro = k.a() > (via.meiaPista + via.borda) / 2 ? 1 : -1;
		// n: do patinete para a coisa (o +|lado| do lado dela vezes 'dentro')
		double nx = -dir[1] * k.lado() * dentro;
		double nz = dir[0] * k.lado() * dentro;
		double cx = k.bx() + 0.5;
		double cz = k.bz() + 0.5;
		double[] giros = k.coisa() == Coisa.POSTE ? new double[] {GIRO_NO_POSTE + 4 * uGiro, GIRO_NO_POSTE + 4 + 4 * uGiro, GIRO_NO_POSTE + 8 + 4 * uGiro}
				: new double[] {(2 * uGiro - 1) * GIRO_NA_LIXEIRA, 0};
		double meia = Math.max(0, k.meiaLargura() - 0.75 / 16);
		double[] desvios = {(2 * uDesvio - 1) * meia, 0};
		for (double giro : giros) {
			for (double desvio : desvios) {
				// a face do lado do patinete, no ponto ao longo da rua em que a manopla encosta
				double fx = cx - nx * k.protrusao() + dir[0] * desvio;
				double fz = cz - nz * k.protrusao() + dir[1] * desvio;
				Carro c = encostado(p, dir[0], dir[1], nx, nz, fx, fz, inclinacao, giro, 0);
				Carro posto = conferir(ctx, p, k, c);
				if (posto != null) {
					return posto;
				}
			}
		}
		return null;
	}

	/**
	 * A POSE do encostado (sem o chão: só o lugar): de pé, inclinado 'inclinacao' graus para a direita (a rolagem positiva desce o lado direito, +X:
	 * o alto vai para a direita), ao longo de (ax, az) com o lado direito para (nx, nz) (do patinete para a coisa), a frente virada 'giro' graus
	 * para a coisa; a manopla da direita a VAO da face, que passa por (fx, fz) com a normal (nx, nz), e o meio dela, ao longo, em (fx, fz).
	 */
	static Carro encostado(Carro molde, double ax, double az, double nx, double nz, double fx, double fz, double inclinacao, double giro, double chao) {
		float rumo = (float) Math.toDegrees(Math.atan2(-ax, az));
		if (paraACoisa(rumo, 0, nx, nz, 1, 0, 0) < 0) {
			rumo += 180;
		}
		// a frente para a coisa: o sinal do giro que leva a frente (o -Z do modelo) para ela
		float mais = rumo + (float) giro;
		float menos = rumo - (float) giro;
		rumo = paraACoisa(mais, 0, nx, nz, 0, 0, -1) >= paraACoisa(menos, 0, nx, nz, 0, 0, -1) ? mais : menos;
		Carro c = new Carro(TipoDeCarro.PATINETE, 0, 0, chao, rumo, 0, (float) inclinacao, Postura.Apoio.POSTE, molde.cor(), molde.cor2(), molde.ferrugem(),
				molde.vidro(), molde.rodas(), -1, -1, 0, molde.extras(), 0, molde.semente());
		Postura.Matriz m = Postura.matriz(c);
		double fora = -Double.MAX_VALUE;
		double aoLongo = 0;
		for (double[] v : MANOPLA) {
			double[] w = m.noMundo(v[0], v[1], v[2]);
			fora = Math.max(fora, w[0] * nx + w[2] * nz);
			aoLongo += (w[0] * ax + w[2] * az) / MANOPLA.length;
		}
		double sa = fx * ax + fz * az - aoLongo;
		double sn = fx * nx + fz * nz - VAO - fora;
		return c.comLugar(sa * ax + sn * nx, sa * az + sn * nz, chao);
	}

	/** O quanto o ponto (x, y, z) do modelo (o meio, na pose do rumo e da rolagem dados, de pé) anda para (nx, nz) em relação ao meio. */
	private static double paraACoisa(float rumo, float rolagem, double nx, double nz, double x, double y, double z) {
		Carro c = new Carro(TipoDeCarro.PATINETE, 0, 0, 0, rumo, 0, rolagem, Postura.Apoio.POSTE, 0, -1, 0, 0, 0, -1, -1, 0, 0, 0, 0);
		Postura.Matriz m = Postura.matriz(c);
		double[] w = m.noMundo(x, y, z);
		double[] o = m.noMundo(0, 0, 0);
		return (w[0] - o[0]) * nx + (w[2] - o[2]) * nz;
	}

	/**
	 * A manopla da direita do encostado 'c' no mundo: {o ponto dela que vai mais para (nx, nz), medido ao longo de (nx, nz); o y mais baixo; o mais
	 * alto} (blocos).
	 */
	static double[] manopla(Carro c, double nx, double nz) {
		Postura.Matriz m = Postura.matriz(c);
		double mais = -Double.MAX_VALUE;
		double baixo = Double.MAX_VALUE;
		double alto = -Double.MAX_VALUE;
		for (double[] v : MANOPLA) {
			double[] w = m.noMundo(v[0], v[1], v[2]);
			mais = Math.max(mais, (c.x() + w[0]) * nx + (c.z() + w[2]) * nz);
			baixo = Math.min(baixo, c.chao() + w[1]);
			alto = Math.max(alto, c.chao() + w[1]);
		}
		return new double[] {mais, baixo, alto};
	}

	/**
	 * O encostado 'c' (o lugar, sem o chão) confere: as colunas dele (menos a da coisa) na calçada desta rua com a laje, no mesmo topo, sem o monte,
	 * o piso do mobiliário, a queda, as peças da 1R e da 2R; o bloco do meio fora da coluna da coisa e acima da laje; a manopla na altura da face;
	 * o volume na calçada entre as margens; longe dos outros postes, das reservas, da rodovia, da boca das outras ruas, da explosão; nenhum ponto de
	 * coleta (menos a lixeira dele) e nenhum veículo de antes. Devolve o encostado no chão, ou null.
	 */
	static Carro conferir(Contexto ctx, Carro p, CoisaDePe k, Carro c) {
		Trecho t = ctx.t;
		NaCalcada.Bairro b = ctx.b;
		long daCoisa = chave(k.bx(), k.bz());
		if (c.mestreX() == k.bx() && c.mestreZ() == k.bz()) {
			return null;
		}
		// as colunas
		Set<Long> vistas = new HashSet<>();
		List<int[]> colunas = new ArrayList<>();
		colunas.add(new int[] {c.mestreX(), c.mestreZ()});
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			colunas.add(new int[] {cel.x(), cel.z()});
		}
		double topo = Double.NaN;
		List<Trecho> vizinhas = b.vizinhas(t);
		for (int[] col : colunas) {
			long ch = chave(col[0], col[1]);
			if (ch == daCoisa || !vistas.add(ch)) {
				continue;
			}
			Leito leito = Leito.em(vizinhas, col[0], col[1]);
			if (leito == null || leito.rua().semente() != t.semente() || leito.faixa() != Leito.Faixa.CALCADA
					|| ctx.rodovias.desgaste().ruido(col[0], col[1], 2.0, 14) < Leito.SEM_LAJE || b.noMonte(col[0], col[1]) || b.noPiso(col[0], col[1])
					|| b.naQueda(col[0], col[1]) || ctx.pecas.contains(ch)) {
				return null;
			}
			double aqui = Leito.topoDaCalcada(ctx.rodovias.desgaste(), col[0], col[1],
					ctx.rodovias.greide().altura(t, Math.max(0, Math.min(t.comprimento(), leito.estacao()))));
			if (!Double.isNaN(topo) && Math.abs(aqui - topo) > 1e-9) {
				return null;
			}
			topo = aqui;
		}
		if (Double.isNaN(topo)) {
			return null;
		}
		// em cima da calçada; o bloco do meio (que o Estacionar põe sempre) acima da laje, como o do NaCalcada: a caixa da colisão do inclinado
		// desce meio px abaixo da roda (o canto de baixo do lado da coisa)
		c = c.comChao(topo);
		if (c.mestreY() < Math.ceil(topo - 1e-9)) {
			c = c.comChao(topo + 0.07);
			if (c.mestreY() < Math.ceil(topo - 1e-9)) {
				return null;
			}
		}
		if (!Pegada.temMeio(c)) {
			return null;
		}
		// a manopla na altura da face da coisa (no poste, o cano; na lixeira, o cesto): nem por baixo do cesto, nem por cima
		double[] mao = manopla(c, 0, 0);
		if (mao[1] < k.pe() + k.baixo() + FOLGA_NA_ALTURA || mao[2] > k.pe() + k.alto() - FOLGA_NA_ALTURA) {
			return null;
		}
		// o volume inteiro na calçada deste lado, entre as margens
		double[] faixa = faixa(c, t, k.lado(), ctx.de, ctx.ate);
		if (faixa == null) {
			return null;
		}
		for (PostesDeLuz.Poste poste : ctx.postes) {
			if (poste.lado() != k.lado() || k.coisa() == Coisa.POSTE && poste.x() == k.bx() && poste.z() == k.bz()) {
				continue;
			}
			double fim = poste.estado() == PostesDeLuz.Estado.CAIDO ? poste.estacao() + PostesDeLuz.CAIDO + 0.5 : poste.estacao();
			if (faixa[0] < fim + LONGE_DO_POSTE && faixa[1] > poste.estacao() - LONGE_DO_POSTE) {
				return null;
			}
		}
		if (Frota.encosta(c, t, ctx.reservas) || b.pertoDeRodovia(c.x(), c.z(), NaCalcada.LONGE_DA_RODOVIA) || !b.longeDasOutras(t, c.x(), c.z())
				|| b.explosaoPerto(c.mestreX(), c.chao(), c.mestreZ())) {
			return null;
		}
		if (ctx.naColeta(c, k.coisa() == Coisa.LIXEIRA ? new long[] {k.bx(), k.bz()} : null)) {
			return null;
		}
		List<Carro> semEle = new ArrayList<>(ctx.ocupados);
		semEle.remove(p);
		return NaFrente.encostaEmAlgum(c, semEle) ? null : c;
	}

	/**
	 * A faixa {estação de, até} que o volume ocupa, se ele fica todo na calçada do lado 'lado' (do meio-fio à beira de fora, com a FOLGA) e entre
	 * as margens; null se não (a conta do NaCalcada.faixaNaCalcada).
	 */
	private static double[] faixa(Carro c, Trecho t, int lado, double de, double ate) {
		Postura.Matriz m = Postura.matriz(c);
		double s0 = Double.MAX_VALUE;
		double s1 = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				Povoados.Posicao q = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
				if (q == null) {
					return null;
				}
				double a = q.lado() * lado;
				if (a < t.via().meiaPista + FOLGA || a > t.via().borda - FOLGA || q.estacao() < de || q.estacao() > ate) {
					return null;
				}
				s0 = Math.min(s0, q.estacao());
				s1 = Math.max(s1, q.estacao());
			}
		}
		return new double[] {s0, s1};
	}

	// ============================================================================================== a busca do /dd (Busca4C2)
	/**
	 * A busca da câmera (o /dd veiculos4c, pela Busca4C2): os encostados das ruas das metrópoles de 'cidades' (as plantas célula a célula da
	 * Busca4C2.cidades) que passam perto do retângulo, pela mesma conta do mundo (o daRua).
	 */
	static void achar(Rodovias r, List<Planta> cidades, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		int folga = TipoDeCarro.ALCANCE_DA_RUA + 24;
		for (Planta p : cidades) {
			if (!(p instanceof PlantaDaMetropole m)) {
				continue;
			}
			for (Trecho t : m.ruas()) {
				if (Povoados.indicesPerto(t, x0, z0, x1, z1, folga) == null) {
					continue;
				}
				for (Item it : daRua(r, t)) {
					Carro c = it.encostado();
					if (c.x() < x0 || c.x() > x1 + 1 || c.z() < z0 || c.z() > z1 + 1) {
						continue;
					}
					String onde = it.coisa() == Coisa.POSTE ? "no poste" : "na lixeira";
					l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(Locale.ROOT,
							"patinete (encostado %s, %.1f graus) em (%.1f, %.1f, %.1f)", onde, c.rolagem(), c.x(), c.chao(), c.z())), c, null, null));
				}
			}
		}
	}

	// ============================================================================================== a vitrine do /dd (VitrineDa4C)
	/** Um item da vitrine: o encostado e a cena (o nome). */
	public record NaVitrine(Carro carro, String cena) {
	}

	/** Os blocos de mentira da vitrine (o cano do poste, a lixeira), pelo encostado de cada item: {x, y, z, o que é (0 o cano, 1 a lixeira)}. */
	private static final Map<Carro, List<int[]>> DA_VITRINE = new ConcurrentHashMap<>();

	/**
	 * Os encostados da vitrine do /dd veiculos4c (o devilsden_dev, VitrineDa4C), um a cada 'passo' blocos a partir de (x, z), no chão 'y', ao longo
	 * de z (o rumo da fileira não importa: o encostado se vira para a coisa): o patinete encostado num POSTE DE MENTIRA (3 blocos do cano, a coluna
	 * ao lado dele), na cor da frota verde-limão com a bateria; e o encostado numa LIXEIRA DE GRADE de mentira, no laranja sem a bateria. Os blocos
	 * de mentira vão pelo porDaVitrine.
	 */
	public static List<NaVitrine> vitrine(double x, double passo, double z, int y, float rumo) {
		List<NaVitrine> l = new ArrayList<>();
		TipoDeCarro pt = TipoDeCarro.PATINETE;
		int[] cores = {0x7CA644, 0xD0702A};
		for (int i = 0; i < 2; i++) {
			// a coisa na coluna à direita (+x) do meio do lugar; o patinete do lado de -x, ao longo de z
			int bx = (int) Math.floor(x + i * passo) + 1;
			int bz = (int) Math.floor(z);
			boolean poste = i == 0;
			double protrusao = poste ? CANO : LIXEIRA[1][0] / 16;
			Carro molde = new Carro(pt, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, cores[i], -1, 1 + i, 0, 0, -1, -1, 0, poste ? pt.bit("bateria") : 0, 0,
					0xE5C0_0001L + i);
			Carro c = encostado(molde, 0, 1, 1, 0, bx + 0.5 - protrusao, bz + 0.5, 8, poste ? GIRO_NO_POSTE + 2 : 0, y);
			List<int[]> blocos = new ArrayList<>();
			if (poste) {
				for (int k = 0; k < 3; k++) {
					blocos.add(new int[] {bx, y + k, bz, 0});
				}
			} else {
				blocos.add(new int[] {bx, y, bz, 1});
			}
			DA_VITRINE.put(c, List.copyOf(blocos));
			l.add(new NaVitrine(c, poste ? "patinete encostado num poste (o cano de mentira), inclinado 8 graus, a frente virada para ele"
					: "patinete encostado numa lixeira de grade (de mentira), inclinado 8 graus, sem a bateria"));
		}
		return l;
	}

	/**
	 * Os blocos de mentira do encostado 'c' da vitrine (o cano do poste de luz; a lixeira de grade, a FACING para o patinete), antes dele (o
	 * Estacionar.colocar só põe os pedaços onde está livre, como no mundo). Nada para os outros veículos.
	 */
	public static void porDaVitrine(WorldGenLevel level, Carro c, BlockPos.MutableBlockPos pos) {
		List<int[]> blocos = c == null ? null : DA_VITRINE.get(c);
		if (blocos == null) {
			return;
		}
		for (int[] bl : blocos) {
			if (bl[3] == 0) {
				level.setBlock(pos.set(bl[0], bl[1], bl[2]), com.devilsden.ruinas.BlocosRuinas.POSTE.defaultBlockState(), 2);
			} else {
				// a lixeira de grade inteira, a ferrugem 2, sem a sacola; a frente (o norte do modelo) para o patinete, o -x: o rumo 3 (oeste)
				PontosDeColeta.Ponto ponto = new PontosDeColeta.Ponto(bl[0], bl[2], bl[1], PontosDeColeta.Tipo.LIXEIRA, 1, PontosDeColeta.INTEIRA | 1 << 2, 3,
						false);
				level.setBlock(pos.set(bl[0], bl[1], bl[2]), ColetaNoChunk.estado(ponto), 2);
			}
		}
	}
}
