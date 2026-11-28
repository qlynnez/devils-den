package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A PLANTA de uma vila (M3b, proposta do agente aprovada no roteiro): as ruas, os lotes com os
 * prédios, a praça e as explosões. Conta pura, feita uma vez por vila e guardada (Rodovias).
 *
 * - **Ruas em grade** dentro do círculo da vila, alinhadas ao mundo: uma cruz principal passando pelo
 *   centro e ruas paralelas a cada QUARTEIRAO (32 a 40 blocos, sorteado), cada uma até a borda do
 *   círculo, algumas mais curtas. As esquinas são CRUZAMENTOs; o centro é a própria vila, onde as
 *   rodovias chegam. A altura de cada esquina sai do chão e é combinada com as vizinhas para nenhuma
 *   rua subir mais que a subida máxima do greide; o centro fica na altura da vila.
 * - **A rua** tem 5 blocos de asfalto e 2 de calçada de cada lado (Estrada). O lote começa no 6º
 *   bloco a partir do meio da rua: sobra 1 de quintal entre a calçada e o prédio.
 * - **Os lotes** se enfileiram dos dois lados de cada rua, com 8 a 13 blocos de frente e 8 a 12 de
 *   fundo. As esquinas ficam com as ruas norte-sul. Fica fora o lote que sairia do círculo, que
 *   encostaria na praça ou numa rodovia.
 * - **Os prédios:** mais perto do centro, mais cheio e mais alto (sobrados); na borda, casas, muros
 *   e lotes vazios. O estilo sai dos pesos do bioma.
 * - **As explosões:** 2 + raio/40 esferas soltas pela vila, que arrancam pedaços dos prédios
 *   (Arquiteto) e espalham entulho.
 * - **O disco maior (a J2, 26/11/2026):** a grade enche o disco (o raio); as contas que sobem com o tamanho (as explosões, os
 *   estabelecimentos grandes) saem do raio SORTEADO vezes a escala da área (Povoado.pelaArea), e os limiares (o shopping, o
 *   hospital) leem o raio sorteado: a densidade e as proporções de antes.
 * - **Os estabelecimentos (M3c2):** os grandes (igreja, mercado, escola, delegacia, hospital,
 *   shopping, bombeiros, galpão) ocupam um quarteirão inteiro, de frente para a rua mais perto do
 *   centro; as lojas de rua, as farmácias e as lojas de conveniência ficam nos lotes de casa, mais na
 *   cruz das ruas principais e perto da praça.
 */
public final class PlantaDaVila implements Planta {
	/** Meia largura da rua com a calçada: as colunas de -4 a +4 do meio da rua. */
	public static final int MEIA_RUA = 4;
	/** O lote começa a este número de blocos do meio da rua. */
	public static final int RECUO = 6;
	/** Meio lado da praça do centro. */
	public static final int PRACA = 9;
	static final int LOTE_MINIMO = 8;

	private final Povoado vila;
	private final List<Trecho> ruas = new ArrayList<>();
	private final List<Predio> predios = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	/** Os quarteirões que sobraram livres dos estabelecimentos grandes, do mais perto do centro para fora (a feira escolhe entre eles). */
	private final List<ComercioDaCidade.Quarteirao> sobras = new ArrayList<>();
	/**
	 * Os LOTES VAZIOS (a decoração parte 3, a onda 4, a frente 4R, 06/11/2026: o terreno baldio): o lote que coube e ficou sem prédio, na
	 * ordem dos lotes. Nada muda por eles: é só a anotação (o contrato lotesVazios() e o posto de saúde, que toma um).
	 */
	private final List<PostosDeSaude.LoteVazio> vazios = new ArrayList<>();

	private PlantaDaVila(Povoado vila) {
		this.vila = vila;
	}

	public Povoado vila() {
		return this.vila;
	}

	public List<Trecho> ruas() {
		return Collections.unmodifiableList(this.ruas);
	}

	/** O nó (a esquina ou a ponta de rua) da planta no bloco (x, z), ou null: a ponta da cruz, para a rua da estação (M4A1b). */
	public Povoado esquina(int x, int z) {
		for (Trecho rua : this.ruas) {
			for (Povoado no : new Povoado[] {rua.a(), rua.b()}) {
				if (no.x() == x && no.z() == z) {
					return no;
				}
			}
		}
		return null;
	}

	@Override
	public List<Predio> predios() {
		return Collections.unmodifiableList(this.predios);
	}

	@Override
	public List<Explosao> explosoes() {
		return Collections.unmodifiableList(this.explosoes);
	}

	/**
	 * Os LOTES VAZIOS da vila (o CONTRATO da 4R, 06/11/2026: o terreno baldio, para a obra parada e para a decoração): o lote que coube e
	 * ficou sem prédio, menos o que o comércio (a feira) ou o posto de saúde tomou. Fora da 4R, a mesma conta (nada nasce por ela).
	 */
	public List<PostosDeSaude.LoteVazio> lotesVazios() {
		List<PostosDeSaude.LoteVazio> l = new ArrayList<>();
		for (PostosDeSaude.LoteVazio q : this.vazios) {
			boolean livre = true;
			for (Predio p : this.predios) {
				livre &= !p.encosta(q.x0(), q.z0(), q.x1(), q.z1(), 0);
			}
			if (livre) {
				l.add(q);
			}
		}
		return l;
	}

	/**
	 * A planta da vila. 'rodovias' são as rodovias que passam perto dela (nenhum lote encosta nelas);
	 * 'pesos' é o quanto cada Estilo aparece (na ordem de Estilo.values()), conforme o bioma.
	 */
	public static PlantaDaVila de(Povoado vila, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos) {
		return de(vila, povoados, greide, rodovias, pesos, true);
	}

	/**
	 * A planta com o comércio (o banco, a oficina e a feira: a ressalva 5 do dono, 16/10/2026; ComercioDaCidade) ligado ou desligado
	 * ('comComercio' false: só as provas do limite da mudança e dos hashes de antes; a planta sem ele é a de antes, igual).
	 */
	public static PlantaDaVila de(Povoado vila, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos, boolean comComercio) {
		PlantaDaVila planta = new PlantaDaVila(vila);
		long sv = vila.semente();
		int cx = vila.x();
		int cz = vila.z();
		int raio = vila.raio();
		int quarteirao = 32 + (int) (povoados.dado(sv, 1, 101) * 9);
		int linhas = Math.max(1, (raio - 12) / quarteirao);

		// 1. até onde vai cada linha de rua (norte-sul i, em x = cx + i·q; leste-oeste j, em z = cz + j·q)
		int[] meiaNS = new int[2 * linhas + 1];
		int[] meiaLO = new int[2 * linhas + 1];
		for (int i = -linhas; i <= linhas; i++) {
			double corda = Math.sqrt(Math.max(0, (double) raio * raio - (double) i * quarteirao * i * quarteirao));
			meiaNS[i + linhas] = i == 0 ? raio : (int) (corda * (0.7 + 0.3 * povoados.dado(sv, 2, i)));
			meiaLO[i + linhas] = i == 0 ? raio : (int) (corda * (0.7 + 0.3 * povoados.dado(sv, 3, i)));
		}

		// 2. as esquinas e os fins de rua, e as ruas entre eles
		Map<Long, Povoado> nos = new LinkedHashMap<>();
		for (int i = -linhas; i <= linhas; i++) {
			List<Povoado> aoLongo = new ArrayList<>();
			int x = cx + i * quarteirao;
			for (int j = -linhas; j <= linhas; j++) {
				if (Math.abs(j * quarteirao) <= meiaNS[i + linhas] && Math.abs(i * quarteirao) <= meiaLO[j + linhas]) {
					aoLongo.add(no(nos, vila, x, cz + j * quarteirao));
				}
			}
			planta.ligar(nos, vila, aoLongo, x, cz - meiaNS[i + linhas], x, cz + meiaNS[i + linhas], true);
		}
		for (int j = -linhas; j <= linhas; j++) {
			List<Povoado> aoLongo = new ArrayList<>();
			int z = cz + j * quarteirao;
			for (int i = -linhas; i <= linhas; i++) {
				if (Math.abs(j * quarteirao) <= meiaNS[i + linhas] && Math.abs(i * quarteirao) <= meiaLO[j + linhas]) {
					aoLongo.add(no(nos, vila, cx + i * quarteirao, z));
				}
			}
			planta.ligar(nos, vila, aoLongo, cx - meiaLO[j + linhas], z, cx + meiaLO[j + linhas], z, false);
		}

		// 3. a altura de cada esquina: o chão, combinado com as vizinhas (a subida máxima do greide);
		// o centro fica preso na altura da vila, a mesma das rodovias que chegam nele
		Map<Povoado, Double> altura = new LinkedHashMap<>();
		for (Povoado no : nos.values()) {
			altura.put(no, no.equals(vila) ? greide.alturaDoNo(vila) : (double) greide.chaoEm(no.x(), no.z()));
		}
		for (int volta = 0; volta < 40; volta++) {
			for (Trecho rua : planta.ruas) {
				double ha = altura.get(rua.a());
				double hb = altura.get(rua.b());
				double sobra = Math.abs(hb - ha) - rua.comprimento() * Greide.INCLINACAO_MAXIMA;
				if (sobra <= 0) {
					continue;
				}
				double sinal = Math.signum(hb - ha);
				if (rua.a().equals(vila)) {
					altura.put(rua.b(), hb - sinal * sobra);
				} else if (rua.b().equals(vila)) {
					altura.put(rua.a(), ha + sinal * sobra);
				} else {
					altura.put(rua.a(), ha + sinal * sobra / 2);
					altura.put(rua.b(), hb - sinal * sobra / 2);
				}
			}
		}
		altura.forEach((no, h) -> {
			if (!no.equals(vila)) {
				greide.fixarAltura(no, h);
			}
		});

		// 4. a praça, os estabelecimentos grandes (um quarteirão cada) e os lotes
		int alturaDaVila = (int) Math.floor(greide.alturaDoNo(vila));
		planta.predios.add(new Predio(Tipo.PRACA, cx - PRACA, cz - PRACA, cx + PRACA, cz + PRACA, 0, alturaDaVila, Estilo.CONCRETO,
				Frente.NORTE, 1, sv));
		int fundoMaximo = Math.min(12, quarteirao / 2 - RECUO - 1);
		double estadoDaVila = 0.35 + 0.45 * povoados.dado(sv, 4, 0);
		List<int[]> perto = indicesPerto(rodovias, cx, cz, raio);
		planta.estabelecimentos(povoados, quarteirao, linhas, altura, greide, rodovias, perto, estadoDaVila, pesos);
		for (int k = 0; k < planta.ruas.size(); k++) {
			planta.lotes(povoados, planta.ruas.get(k), altura, rodovias, perto, fundoMaximo, estadoDaVila, pesos);
		}
		// 4b. o comércio (16/10/2026): a feira num quarteirão que sobrou (os lotes dele saem), o banco e a oficina nos lotes trocados; um sal
		// só dele: sem o comércio, nada aqui muda
		if (comComercio) {
			ComercioDaCidade.naVila(planta.predios, vila, povoados, planta.sobras, estadoDaVila);
		}

		// 4c. o coreto da praça (a 3R, 31/10/2026): a chance pela vocação da vila (a da igreja, a praça da matriz, mais); a marca é nos andares
		// da praça (1 o de telha, 2 o de chapa), que o Arquiteto lê; sem a 3R, a praça de antes
		if (RegraDa3R.ativa()) {
			int coreto = Obras3R.coretoDaPraca(sv, kit(vila, povoados, tentativa(vila, povoados)).vocacao().ordinal());
			if (coreto > 0) {
				for (int k = 0; k < planta.predios.size(); k++) {
					Predio q = planta.predios.get(k);
					if (q.tipo() == Tipo.PRACA) {
						planta.predios.set(k, new Predio(Tipo.PRACA, q.x0(), q.z0(), q.x1(), q.z1(), coreto, q.piso(), q.estilo(), q.frente(), q.estado(),
								q.semente()));
						break;
					}
				}
			}
		}

		// 4d. o posto de saúde (a 4R, 06/11/2026): na vila sem hospital, num lote vazio da cruz das ruas principais (no fim da lista dos
		// prédios: os de antes ficam nos mesmos lugares); sem a 4R, o lote fica vazio
		PostosDeSaude.naVila(vila, planta.predios, planta.lotesVazios());

		// 4e. a regra da J2 da fachada (28/11/2026; FachadasDaJ2): no mapa do jogo, o prédio que repetiria a fachada de outro do mesmo tipo
		// à vista (fora a casa e o sobrado) sorteia de novo a semente; no fim da lista (o comércio e o posto de saúde já entraram); no mapa
		// de antes, nada
		FachadasDaJ2.naoRepetir(planta.predios, vila);

		// 5. as explosões (pela área: a J2)
		int quantas = vila.pelaArea(2 + vila.raioSorteado() / 40, Povoados.Densidade.EXPLOSOES_DA_VILA);
		for (int e = 0; e < quantas; e++) {
			double angulo = povoados.dado(sv, 5, e) * 2 * Math.PI;
			double distancia = Math.sqrt(povoados.dado(sv, 6, e)) * raio * 0.9;
			planta.explosoes.add(new Explosao(cx + Math.cos(angulo) * distancia, alturaDaVila + 2 + povoados.dado(sv, 7, e) * 10,
					cz + Math.sin(angulo) * distancia, 7 + povoados.dado(sv, 8, e) * 9));
		}
		return planta;
	}

	private static Povoado no(Map<Long, Povoado> nos, Povoado vila, int x, int z) {
		long chave = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		return nos.computeIfAbsent(chave, k -> x == vila.x() && z == vila.z() ? vila
				: new Povoado(Povoados.Tipo.CRUZAMENTO, x, z, 0, Povoados.mistura(vila.semente() ^ Povoados.mistura(k))));
	}

	/** Liga as esquinas de uma linha em ordem, mais os fins de rua (se passarem 6 blocos da última esquina). */
	private void ligar(Map<Long, Povoado> nos, Povoado vila, List<Povoado> esquinas, int xa, int za, int xb, int zb, boolean norteSul) {
		if (esquinas.isEmpty()) {
			return;
		}
		List<Povoado> linha = new ArrayList<>();
		Povoado primeira = esquinas.get(0);
		Povoado ultima = esquinas.get(esquinas.size() - 1);
		if ((norteSul ? primeira.z() - za : primeira.x() - xa) >= 6) {
			linha.add(no(nos, vila, xa, za));
		}
		linha.addAll(esquinas);
		if ((norteSul ? zb - ultima.z() : xb - ultima.x()) >= 6) {
			linha.add(no(nos, vila, xb, zb));
		}
		for (int k = 0; k + 1 < linha.size(); k++) {
			this.ruas.add(Povoados.rua(linha.get(k), linha.get(k + 1)));
		}
	}

	/** Um quarteirão livre para um estabelecimento grande: o retângulo, a fachada, o piso e as distâncias. */
	private record Quadra(int[] r, Frente frente, int piso, double distanciaDaRua, double distanciaAoCentro) {
	}

	/**
	 * Os estabelecimentos grandes (M3c2): cada um no miolo de um quarteirão (entre as quatro ruas, menos
	 * o recuo), de frente para a rua que existe mais perto do centro. Fica fora o quarteirão que sai do
	 * círculo, que uma rodovia corta e o de morro (o chão a mais de 6 blocos do piso); o do canto da praça
	 * perde a faixa dela. Quantos: 1 + raio/45, sorteados em ordem (igreja, mercado, escola, delegacia,
	 * hospital, shopping, bombeiros, galpão), cada um com a sua chance. Os do centro ficam nos
	 * quarteirões de dentro; o galpão e os bombeiros, nos de fora. ⚑ Proposta do agente.
	 */
	private void estabelecimentos(Povoados povoados, int q, int linhas, Map<Povoado, Double> altura, Greide greide, List<Trecho> rodovias,
			List<int[]> perto, double estadoDaVila, double[] pesos) {
		long sv = this.vila.semente();
		int cx = this.vila.x();
		int cz = this.vila.z();
		List<Quadra> livres = new ArrayList<>();
		for (int i = -linhas; i < linhas; i++) {
			for (int j = -linhas; j < linhas; j++) {
				int x0 = cx + i * q + RECUO;
				int x1 = cx + (i + 1) * q - RECUO;
				int z0 = cz + j * q + RECUO;
				int z1 = cz + (j + 1) * q - RECUO;
				// o quarteirão do canto da praça perde a faixa dela (fica uma faixa de chão entre a rua e o lote)
				boolean aparado = i >= -1 && i <= 0 && (j == 0 || j == -1);
				if (aparado && j == 0) {
					z0 = Math.max(z0, cz + PRACA + 2);
				}
				if (aparado && j == -1) {
					z1 = Math.min(z1, cz - PRACA - 2);
				}
				int[] r = {x0, z0, x1, z1};
				if (x1 - x0 < 14 || z1 - z0 < 14 || !this.cabe(r, rodovias, perto) || !longeDasRodovias(r, rodovias, perto, MEIA_RUA + 3.5)) {
					continue;
				}
				Quadra melhor = null;
				for (Frente f : Frente.values()) {
					// o aparado não fica de frente para a faixa de chão: fica para a outra rua principal
					if (aparado && (j == 0 ? f == Frente.NORTE : f == Frente.SUL)) {
						continue;
					}
					boolean norteSul = f == Frente.LESTE || f == Frente.OESTE;
					int linha = switch (f) {
						case NORTE -> cz + j * q;
						case SUL -> cz + (j + 1) * q;
						case OESTE -> cx + i * q;
						case LESTE -> cx + (i + 1) * q;
					};
					int meio = norteSul ? (z0 + z1) / 2 : (x0 + x1) / 2;
					Trecho rua = this.ruaAoLongo(norteSul, linha, meio);
					if (rua == null) {
						continue;
					}
					double t = norteSul ? Math.abs(meio - rua.a().z()) : Math.abs(meio - rua.a().x());
					double h = altura.get(rua.a()) + (altura.get(rua.b()) - altura.get(rua.a())) * t / rua.comprimento();
					double distanciaDaRua = Math.abs(linha - (norteSul ? cx : cz));
					if (melhor == null || distanciaDaRua < melhor.distanciaDaRua()) {
						melhor = new Quadra(r, f, (int) Math.floor(h) + 1, distanciaDaRua, Math.hypot((x0 + x1) / 2.0 - cx, (z0 + z1) / 2.0 - cz));
					}
				}
				if (melhor == null) {
					continue;
				}
				boolean plano = true;
				for (int[] c : new int[][] {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}, {(x0 + x1) / 2, (z0 + z1) / 2}}) {
					plano &= Math.abs(greide.chaoEm(c[0], c[1]) - melhor.piso()) <= 6;
				}
				// ⛑ 06/10/2026 — na 1a rodada do M3c2, a faixa de chão do quarteirão aparado era um morro de 5 blocos
				// na frente da delegacia: o aparado só vale onde a faixa é plana
				if (aparado) {
					int zFaixa = j == 0 ? (cz + MEIA_RUA + 1 + z0) / 2 : (z1 + cz - MEIA_RUA - 1) / 2;
					for (int x = x0; x <= x1; x += 4) {
						plano &= Math.abs(greide.chaoEm(x, zFaixa) - melhor.piso()) <= 1;
					}
				}
				if (plano) {
					livres.add(melhor);
				}
			}
		}
		livres.sort(Comparator.comparingDouble(Quadra::distanciaAoCentro));
		int quantos = Math.min(livres.size(), quantosEstabelecimentos(this.vila));
		// os da BASE (a revisão da J2, 28/11/2026): os n = 1 + raio sorteado/45 primeiros saem como antes, com o hospital e o shopping; as
		// vagas a mais da área (pelaArea) seguem a ordem e pulam os dois (soNaBase: a fração de vilas com cada um fica a de antes, o pedido 3.4)
		int daBase = Math.min(quantos, baseDosEstabelecimentos(this.vila));
		Tipo[] ordem = {Tipo.IGREJA, Tipo.MERCADO, Tipo.ESCOLA, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.SHOPPING, Tipo.BOMBEIROS, Tipo.GALPAO};
		double[] chance = {0.8, 0.9, 0.85, 0.6, 0.45, 0.25, 0.35, 0.4};
		// a vocação da vila (a decoração parte 3, a frente 1R, 18/10/2026): a ordem e as chances de cada vila, com o sal próprio; na regra de
		// antes (as provas), as de sempre
		boolean comVocacao = !RegraDaParte3.antes();
		int tentativa = comVocacao ? tentativa(this.vila, povoados) : 0;
		if (comVocacao) {
			Kit kit = kit(this.vila, povoados, tentativa);
			ordem = kit.ordem();
			chance = kit.chance();
		}
		// os escolhidos (até 'quantos', na ordem do sorteio) e, com a vocação, os quarteirões pegos na ordem de antes (a igreja primeiro, o mais
		// perto do centro; o galpão e os bombeiros, os de fora): cada tipo fica no lugar de sempre, só o conjunto muda. Na regra de antes, os
		// mesmos sorteios e a mesma ordem de antes
		List<Tipo> escolhidos = new ArrayList<>();
		if (comVocacao) {
			// a revisão da J2 (28/11/2026): a planta é o planejado (com a regra da 1R nas vagas a mais), na ordem, cortado pelos quarteirões
			// livres; no mapa de antes, o mesmo laço de antes (as vagas são as da base)
			List<Tipo> planejados = planejadoEmOrdem(this.vila, povoados, tentativa, quantosEstabelecimentos(this.vila), kitsDasVizinhas(this.vila, povoados, 0));
			escolhidos.addAll(planejados.subList(0, Math.min(quantos, planejados.size())));
		} else {
			for (int k = 0; k < ordem.length && escolhidos.size() < quantos; k++) {
				Tipo tipo = ordem[k];
				double sorte = povoados.dado(sv, 20 + k, 501);
				if (!cabe(tipo, this.vila) || sorte >= chance[k] || escolhidos.size() >= daBase && soNaBase(tipo)) {
					continue;
				}
				escolhidos.add(tipo);
			}
		}
		if (comVocacao) {
			List<Tipo> deAntes = List.of(Tipo.IGREJA, Tipo.MERCADO, Tipo.ESCOLA, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.SHOPPING, Tipo.BOMBEIROS, Tipo.GALPAO);
			escolhidos.sort(Comparator.comparingInt(deAntes::indexOf));
		}
		for (Tipo tipo : escolhidos) {
			if (livres.isEmpty()) {
				break;
			}
			// o de dentro pega o quarteirão mais perto do centro que tenha o fundo que ele pede (a escola, a quadra;
			// o mercado e o shopping, o estacionamento); o galpão e os bombeiros, o mais longe
			boolean deFora = tipo == Tipo.GALPAO || tipo == Tipo.BOMBEIROS;
			int fundoMinimo = tipo == Tipo.ESCOLA || tipo == Tipo.SHOPPING ? 22 : tipo == Tipo.MERCADO ? 19 : 0;
			Quadra qd = null;
			for (int n = 0; n < livres.size() && qd == null; n++) {
				Quadra candidata = livres.get(deFora ? livres.size() - 1 - n : n);
				int[] c = candidata.r();
				int fundo = candidata.frente() == Frente.NORTE || candidata.frente() == Frente.SUL ? c[3] - c[1] + 1 : c[2] - c[0] + 1;
				if (fundo >= fundoMinimo) {
					qd = candidata;
				}
			}
			if (qd == null) {
				qd = livres.get(deFora ? livres.size() - 1 : 0);
			}
			livres.remove(qd);
			quantos--;
			long semente = Povoados.mistura(sv ^ (0x5E5E1L + qd.r()[0] * 31L + qd.r()[1] * 131L));
			double estado = povoados.dado(semente, 7, 311) < 0.12 ? 0.9 + 0.07 * povoados.dado(semente, 8, 311)
					: Math.max(0.25, Math.min(0.95, estadoDaVila + 0.5 * (povoados.dado(semente, 3, 311) - 0.5)));
			Estilo estilo = Estabelecimentos.estilo(tipo, estilo(pesos, povoados.dado(semente, 4, 311)), povoados.dado(semente, 9, 311));
			int andares = Estabelecimentos.andares(tipo, povoados.dado(semente, 6, 311));
			this.predios.add(new Predio(tipo, qd.r()[0], qd.r()[1], qd.r()[2], qd.r()[3], andares, qd.piso(), estilo, qd.frente(), estado, semente));
		}
		// os que sobraram (o comércio, 16/10/2026: a feira escolhe entre eles; só a lista, nada sorteado aqui)
		for (Quadra qd : livres) {
			this.sobras.add(new ComercioDaCidade.Quarteirao(qd.r(), qd.frente(), qd.piso()));
		}
	}

	// ------------------------------------------------------------------------- a vocação da vila (a decoração parte 3, a frente 1R, 18/10/2026)
	/**
	 * A VOCAÇÃO da vila (o plano da variação, §6.3 C; a lista, a pendência do kit da vila; ⚑ os números são proposta do agente): o que a vila
	 * tem de marco no sorteio, e em que ordem o resto. A da ESTRADA (o mercado e a delegacia: a vila de passagem), a da IGREJA, a da
	 * FEIRA (o mercado e o shopping) e a da ESCOLA (a escola e o hospital). Os escolhidos pegam os quarteirões na ordem de antes (a igreja
	 * primeiro, o mais perto do centro): cada tipo fica no lugar de sempre e só o conjunto muda (o medidor, 18/10/2026: com a ordem da
	 * vocação também nos quarteirões, a forma da igreja e a silhueta do galpão passavam a se repetir mais). Depois do primeiro, os vizinhos da lista trocam de lugar dois a dois
	 * (40% cada par), pela semente; e nenhuma vila fica com o kit planejado de uma vizinha (as das 8 células em volta) que manda nela (a de
	 * prioridade maior pela semente): ela tenta a próxima vocação, até 8 vezes. O sal é o SAL_VOCACAO (os canais 2060 a 2079).
	 */
	public enum Vocacao { ESTRADA, IGREJA, FEIRA, ESCOLA }

	/** O sal da vocação (o plano da variação, 9.4: os canais 2060 a 2079; 2080 a 2099 de reserva). */
	public static final long SAL_VOCACAO = 0x70CA_CA0D_A71A_2060L;
	static final int C_VOCACAO = 2060, C_TROCA = 2061, C_SORTEIO = 2062, C_PRIORIDADE = 2063;
	/** Quantas vocações a vila tenta até achar um kit que nenhuma vizinha que manda nela tem. */
	static final int TENTATIVAS = 8;
	private static final Tipo[][] ORDEM = {
		{Tipo.MERCADO, Tipo.DELEGACIA, Tipo.ESCOLA, Tipo.IGREJA, Tipo.BOMBEIROS, Tipo.GALPAO, Tipo.HOSPITAL, Tipo.SHOPPING},
		{Tipo.IGREJA, Tipo.MERCADO, Tipo.ESCOLA, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.GALPAO, Tipo.BOMBEIROS, Tipo.SHOPPING},
		{Tipo.MERCADO, Tipo.SHOPPING, Tipo.IGREJA, Tipo.ESCOLA, Tipo.GALPAO, Tipo.DELEGACIA, Tipo.HOSPITAL, Tipo.BOMBEIROS},
		{Tipo.ESCOLA, Tipo.MERCADO, Tipo.IGREJA, Tipo.HOSPITAL, Tipo.DELEGACIA, Tipo.SHOPPING, Tipo.BOMBEIROS, Tipo.GALPAO}};
	private static final double[][] CHANCE = {
		{0.95, 0.70, 0.80, 0.75, 0.45, 0.40, 0.30, 0.15},
		{0.95, 0.90, 0.80, 0.45, 0.40, 0.30, 0.30, 0.20},
		{0.95, 0.40, 0.80, 0.80, 0.35, 0.40, 0.30, 0.25},
		{0.95, 0.90, 0.80, 0.50, 0.40, 0.25, 0.30, 0.25}};
	/** As tentativas já achadas, por mundo (os povoados) e pela semente da vila (a conta das vizinhas é recursiva: cada uma, uma vez). */
	private static final java.util.Map<Povoados, java.util.Map<Long, Integer>> TENTATIVAS_ACHADAS = new java.util.WeakHashMap<>();

	/** A ordem e as chances dos estabelecimentos grandes de uma vila, e a vocação. */
	public record Kit(Vocacao vocacao, Tipo[] ordem, double[] chance) {
	}

	static double dadoDaVocacao(Povoado vila, Povoados povoados, long b, long canal) {
		return povoados.dado(Povoados.mistura(vila.semente() ^ SAL_VOCACAO), b, canal);
	}

	/** O kit da vila na tentativa t: a vocação (a sorteada, mais t), a ordem com os vizinhos trocados e as chances. */
	public static Kit kit(Povoado vila, Povoados povoados, int t) {
		int v = ((int) (dadoDaVocacao(vila, povoados, 0, C_VOCACAO) * 4) + t) % 4;
		Tipo[] ordem = ORDEM[v].clone();
		double[] chance = CHANCE[v].clone();
		for (int i = 1; i + 1 < ordem.length; i++) {
			if (dadoDaVocacao(vila, povoados, t * 16L + i, C_TROCA) < 0.4) {
				Tipo a = ordem[i];
				ordem[i] = ordem[i + 1];
				ordem[i + 1] = a;
				double c = chance[i];
				chance[i] = chance[i + 1];
				chance[i + 1] = c;
				i++;
			}
		}
		return new Kit(Vocacao.values()[v], ordem, chance);
	}

	/**
	 * Os estabelecimentos grandes que a vila PLANEJA na tentativa t (a conta do estabelecimentos sem a planta: os quarteirões livres
	 * bastando; quando faltam, a vila fica com os primeiros): o conjunto, ordenado pelo nome.
	 */
	public static java.util.SortedSet<String> kitPlanejado(Povoado vila, Povoados povoados, int t) {
		return nomes(planejadoEmOrdem(vila, povoados, t, quantosEstabelecimentos(vila), kitsDasVizinhas(vila, povoados, 0)));
	}

	/** Os kits completos guardados, por mundo e pela semente da vila (a conta das vizinhas é recursiva: cada uma, uma vez). */
	private static final java.util.Map<Povoados, java.util.Map<Long, java.util.SortedSet<String>>> KITS_COMPLETOS = new java.util.WeakHashMap<>();

	/**
	 * Os KITS COMPLETOS das vizinhas de prioridade maior (a regra da 1R no mapa do jogo, a reverificação da J2, 28/11/2026): a vaga a mais
	 * que completaria o kit igual ao de uma delas é pulada. No mapa de antes não há vaga a mais, e a regra não entra.
	 */
	static java.util.Set<java.util.SortedSet<String>> kitsDasVizinhas(Povoado vila, Povoados povoados, int fundo) {
		java.util.Set<java.util.SortedSet<String>> l = new java.util.HashSet<>();
		if (quantosEstabelecimentos(vila) <= baseDosEstabelecimentos(vila) || fundo >= 40) {
			return l;
		}
		long minha = prioridade(vila, povoados);
		for (Povoado u : vizinhas(vila, povoados)) {
			long dela = prioridade(u, povoados);
			if (dela > minha || dela == minha && u.semente() > vila.semente()) {
				l.add(kitCompleto(u, povoados, fundo + 1));
			}
		}
		return l;
	}

	/** O kit completo da vila (o planejado na tentativa dela, com a regra da 1R), guardado. */
	private static java.util.SortedSet<String> kitCompleto(Povoado vila, Povoados povoados, int fundo) {
		synchronized (KITS_COMPLETOS) {
			java.util.SortedSet<String> achado = KITS_COMPLETOS.computeIfAbsent(povoados, k -> new java.util.HashMap<>()).get(vila.semente());
			if (achado != null) {
				return achado;
			}
		}
		java.util.SortedSet<String> kit = nomes(planejadoEmOrdem(vila, povoados, tentativa(vila, povoados), quantosEstabelecimentos(vila),
				kitsDasVizinhas(vila, povoados, fundo)));
		synchronized (KITS_COMPLETOS) {
			KITS_COMPLETOS.computeIfAbsent(povoados, k -> new java.util.HashMap<>()).put(vila.semente(), kit);
		}
		return kit;
	}

	private static java.util.SortedSet<String> nomes(List<Tipo> tipos) {
		java.util.SortedSet<String> l = new java.util.TreeSet<>();
		for (Tipo tipo : tipos) {
			l.add(tipo.name());
		}
		return l;
	}

	/**
	 * O planejado EM ORDEM (a ordem da escolha) com até 'quantos': os da base (com o hospital e o shopping) e as vagas a mais, que pulam os
	 * dois (soNaBase) e, na última vaga, o tipo que completaria o kit igual a um dos 'proibidos' (os kits completos das vizinhas de
	 * prioridade maior: a regra da 1R). A planta pega o começo desta lista, cortado pelos quarteirões livres.
	 */
	static List<Tipo> planejadoEmOrdem(Povoado vila, Povoados povoados, int t, int quantos, java.util.Set<java.util.SortedSet<String>> proibidos) {
		Kit kit = kit(vila, povoados, t);
		List<Tipo> l = new ArrayList<>();
		java.util.SortedSet<String> nomes = new java.util.TreeSet<>();
		int daBase = Math.min(quantos, baseDosEstabelecimentos(vila));
		for (int k = 0; k < kit.ordem().length && l.size() < quantos; k++) {
			Tipo tipo = kit.ordem()[k];
			if (!cabe(tipo, vila) || l.size() >= daBase && soNaBase(tipo)
					|| dadoDaVocacao(vila, povoados, t * 16L + k, C_SORTEIO) >= kit.chance()[k]) {
				continue;
			}
			if (l.size() >= daBase && l.size() == quantos - 1 && !proibidos.isEmpty()) {
				java.util.SortedSet<String> completo = new java.util.TreeSet<>(nomes);
				completo.add(tipo.name());
				if (proibidos.contains(completo)) {
					continue;
				}
			}
			l.add(tipo);
			nomes.add(tipo.name());
		}
		return l;
	}

	/**
	 * O kit da BASE na tentativa t: os n = 1 + raio sorteado/45 primeiros do planejado (a revisão da J2, 28/11/2026: o número de antes da
	 * área). A tentativa das vizinhas lê este: a vocação e a base de cada vila ficam as de antes no mapa do jogo. No mapa de antes, é o
	 * planejado.
	 */
	public static java.util.SortedSet<String> kitDaBase(Povoado vila, Povoados povoados, int t) {
		return planejado(vila, povoados, t, baseDosEstabelecimentos(vila));
	}

	/** O planejado com até 'quantos': os da base (com o hospital e o shopping) e as vagas a mais, que pulam os dois (soNaBase). */
	private static java.util.SortedSet<String> planejado(Povoado vila, Povoados povoados, int t, int quantos) {
		return nomes(planejadoEmOrdem(vila, povoados, t, quantos, java.util.Set.of()));
	}

	/**
	 * Quantos estabelecimentos grandes a vila planeja: 1 + raio/45, pelo raio SORTEADO e pela área (a J2: no disco maior, a densidade de
	 * antes; o planejado e o feito com o mesmo número).
	 */
	static int quantosEstabelecimentos(Povoado vila) {
		return vila.pelaArea(baseDosEstabelecimentos(vila), Povoados.Densidade.ESTABELECIMENTOS_DA_VILA);
	}

	/** Os da BASE: 1 + raio/45, pelo raio SORTEADO (o número de antes da área; a revisão da J2, 28/11/2026). */
	static int baseDosEstabelecimentos(Povoado vila) {
		return 1 + vila.raioSorteado() / 45;
	}

	/**
	 * Só nas vagas da BASE (a revisão da J2, 28/11/2026): o hospital e o shopping, os de limiar e um por vila. As vagas a mais da área
	 * (pelaArea) os pulam: a fração de vilas com cada um fica a de antes (o pedido 3.4); os outros tipos crescem com a área.
	 */
	static boolean soNaBase(Tipo tipo) {
		return tipo == Tipo.HOSPITAL || tipo == Tipo.SHOPPING;
	}

	/** O estabelecimento cabe no porte da vila? O shopping a partir do raio 120 e o hospital a partir do 100, o raio SORTEADO (a J2). */
	static boolean cabe(Tipo tipo, Povoado vila) {
		return !(tipo == Tipo.SHOPPING && vila.raioSorteado() < 120 || tipo == Tipo.HOSPITAL && vila.raioSorteado() < 100);
	}

	/** As vilas das 8 células de vila em volta (sem ela). */
	static List<Povoado> vizinhas(Povoado vila, Povoados povoados) {
		List<Povoado> l = new ArrayList<>();
		for (Povoado p : povoados.nosPerto(vila.x(), vila.z(), 1)) {
			if (p.tipo() == Povoados.Tipo.VILA && !p.equals(vila)) {
				l.add(p);
			}
		}
		return l;
	}

	/** A prioridade da vila (a que tem a maior manda: as outras desviam do kit dela). */
	private static long prioridade(Povoado vila, Povoados povoados) {
		return Povoados.mistura(vila.semente() ^ SAL_VOCACAO ^ C_PRIORIDADE);
	}

	/**
	 * A tentativa da vila: a primeira cujo kit da BASE (kitDaBase: o de antes da área, a revisão da J2, 28/11/2026) nenhuma vizinha de
	 * prioridade maior tem (a conta delas antes, recursiva, guardada). No mapa de antes, o kit da base é o planejado.
	 */
	public static int tentativa(Povoado vila, Povoados povoados) {
		return tentativa(vila, povoados, 0);
	}

	private static int tentativa(Povoado vila, Povoados povoados, int fundo) {
		synchronized (TENTATIVAS_ACHADAS) {
			Integer achada = TENTATIVAS_ACHADAS.computeIfAbsent(povoados, k -> new java.util.HashMap<>()).get(vila.semente());
			if (achada != null) {
				return achada;
			}
		}
		long minha = prioridade(vila, povoados);
		java.util.Set<java.util.SortedSet<String>> proibidos = new java.util.HashSet<>();
		if (fundo < 40) {
			for (Povoado u : vizinhas(vila, povoados)) {
				long dela = prioridade(u, povoados);
				if (dela > minha || dela == minha && u.semente() > vila.semente()) {
					proibidos.add(kitDaBase(u, povoados, tentativa(u, povoados, fundo + 1)));
				}
			}
		}
		int t = 0;
		while (t < TENTATIVAS - 1 && proibidos.contains(kitDaBase(vila, povoados, t))) {
			t++;
		}
		synchronized (TENTATIVAS_ACHADAS) {
			TENTATIVAS_ACHADAS.computeIfAbsent(povoados, k -> new java.util.HashMap<>()).put(vila.semente(), t);
		}
		return t;
	}

	/** A rua que passa ao longo da linha (x, se norteSul; senão, z) cobrindo o ponto 'meio' da outra coordenada. */
	private Trecho ruaAoLongo(boolean norteSul, int linha, int meio) {
		for (Trecho rua : this.ruas) {
			if (norteSul ? rua.a().x() != linha || rua.b().x() != linha : rua.a().z() != linha || rua.b().z() != linha) {
				continue;
			}
			int a = norteSul ? rua.a().z() : rua.a().x();
			int b = norteSul ? rua.b().z() : rua.b().x();
			if (meio >= Math.min(a, b) && meio <= Math.max(a, b)) {
				return rua;
			}
		}
		return null;
	}

	/**
	 * O retângulo está longe das rodovias: todas as colunas do contorno, e a do meio, a mais de 'folga'
	 * do meio da pista. (Os 9 pontos do 'cabe' bastam para o lote pequeno; o grande pede o contorno.)
	 */
	static boolean longeDasRodovias(int[] r, List<Trecho> rodovias, List<int[]> perto, double folga) {
		for (int k = 0; k < rodovias.size(); k++) {
			int[] faixa = perto.get(k);
			if (faixa == null) {
				continue;
			}
			Trecho t = rodovias.get(k);
			for (int x = r[0]; x <= r[2]; x++) {
				for (int z = r[1]; z <= r[3]; z++) {
					boolean contorno = x == r[0] || x == r[2] || z == r[1] || z == r[3];
					boolean meio = x == (r[0] + r[2]) / 2 && z == (r[1] + r[3]) / 2;
					if (!contorno && !meio) {
						continue;
					}
					Povoados.Posicao pos = Povoados.posicao(t, x + 0.5, z + 0.5, faixa[0], faixa[1]);
					if (pos != null && Math.abs(pos.lado()) <= folga) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** Os lotes dos dois lados de uma rua, com os prédios. */
	private void lotes(Povoados povoados, Trecho rua, Map<Povoado, Double> altura, List<Trecho> rodovias, List<int[]> perto,
			int fundoMaximo, double estadoDaVila, double[] pesos) {
		Povoado a = rua.a();
		Povoado b = rua.b();
		boolean norteSul = a.x() == b.x();
		int sentido = norteSul ? Integer.signum(b.z() - a.z()) : Integer.signum(b.x() - a.x());
		int comprimento = (int) Math.round(rua.comprimento());
		int margemA = this.margem(a, norteSul, fundoMaximo);
		int margemB = this.margem(b, norteSul, fundoMaximo);
		boolean principal = norteSul ? a.x() == this.vila.x() : a.z() == this.vila.z();
		for (int lado = -1; lado <= 1; lado += 2) {
			int t = margemA;
			for (int indice = 0; t + LOTE_MINIMO <= comprimento - margemB; indice++) {
				long chave = lado * 7919L + indice * 104729L;
				int frente = Math.min(LOTE_MINIMO + (int) (povoados.dado(rua.semente(), chave, 301) * 6), comprimento - margemB - t);
				if (frente < LOTE_MINIMO) {
					break;
				}
				int fundo = 8 + (int) (povoados.dado(rua.semente(), chave, 302) * (fundoMaximo - 7));
				int[] r = norteSul
						? retangulo(a.x() + lado * RECUO, a.x() + lado * (RECUO + fundo - 1), a.z() + sentido * t, a.z() + sentido * (t + frente - 1))
						: retangulo(a.x() + sentido * t, a.x() + sentido * (t + frente - 1), a.z() + lado * RECUO, a.z() + lado * (RECUO + fundo - 1));
				if (this.cabe(r, rodovias, perto)) {
					double meio = t + frente / 2.0;
					double h = altura.get(a) + (altura.get(b) - altura.get(a)) * meio / rua.comprimento();
					Frente fachada = norteSul ? (lado > 0 ? Frente.OESTE : Frente.LESTE) : (lado > 0 ? Frente.NORTE : Frente.SUL);
					Predio p = this.predio(povoados, rua.semente() ^ chave, r, (int) Math.floor(h) + 1, fachada, estadoDaVila, pesos, principal);
					if (p != null) {
						this.predios.add(p);
					} else {
						// o lote vazio (a 4R: só a anotação)
						double distancia = Math.hypot((r[0] + r[2]) / 2.0 - this.vila.x(), (r[1] + r[3]) / 2.0 - this.vila.z()) / this.vila.raio();
						this.vazios.add(new PostosDeSaude.LoteVazio(r[0], r[1], r[2], r[3], (int) Math.floor(h) + 1, fachada, rua.semente() ^ chave, principal,
								distancia));
					}
				}
				t += frente + 1 + (int) (povoados.dado(rua.semente(), chave, 303) * 2);
			}
		}
	}

	/** Quantos blocos deixar livres na ponta da rua: a outra rua, a praça ou o canto (que fica com a norte-sul). */
	private int margem(Povoado no, boolean norteSul, int fundoMaximo) {
		if (no.equals(this.vila)) {
			return PRACA + 2;
		}
		boolean esquina = this.ruas.stream().anyMatch(r -> (r.a().equals(no) || r.b().equals(no)) && (r.a().x() == r.b().x()) != norteSul);
		if (!esquina) {
			return 2;
		}
		return norteSul ? MEIA_RUA + 2 : RECUO + fundoMaximo + 1;
	}

	private static int[] retangulo(int xa, int xb, int za, int zb) {
		return new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
	}

	/** O lote cabe: dentro do círculo, longe da praça, das rodovias e dos outros lotes. */
	private boolean cabe(int[] r, List<Trecho> rodovias, List<int[]> perto) {
		int cx = this.vila.x();
		int cz = this.vila.z();
		double limite = this.vila.raio() - 2;
		for (int[] canto : new int[][] {{r[0], r[1]}, {r[2], r[1]}, {r[0], r[3]}, {r[2], r[3]}}) {
			if (Math.hypot(canto[0] - cx, canto[1] - cz) > limite) {
				return false;
			}
		}
		if (r[2] >= cx - PRACA - 1 && r[0] <= cx + PRACA + 1 && r[3] >= cz - PRACA - 1 && r[1] <= cz + PRACA + 1) {
			return false;
		}
		for (Predio outro : this.predios) {
			if (outro.encosta(r[0], r[1], r[2], r[3], 1)) {
				return false;
			}
		}
		// ⛑ 04/10/2026 — a rua sem saída de uma linha pode terminar dentro dos lotes da rua perpendicular
		// (PlantaDaVilaTest): o lote não pode encostar na faixa de nenhuma rua (calçada e 1 de quintal).
		for (Trecho rua : this.ruas) {
			int folga = MEIA_RUA + 1;
			int xa = Math.min(rua.a().x(), rua.b().x()) - folga;
			int xb = Math.max(rua.a().x(), rua.b().x()) + folga;
			int za = Math.min(rua.a().z(), rua.b().z()) - folga;
			int zb = Math.max(rua.a().z(), rua.b().z()) + folga;
			if (r[2] >= xa && r[0] <= xb && r[3] >= za && r[1] <= zb) {
				return false;
			}
		}
		double mx = (r[0] + r[2]) / 2.0;
		double mz = (r[1] + r[3]) / 2.0;
		double[][] pontos = {{r[0], r[1]}, {r[2] + 1, r[1]}, {r[0], r[3] + 1}, {r[2] + 1, r[3] + 1}, {mx, mz}, {mx, r[1]}, {mx, r[3] + 1},
				{r[0], mz}, {r[2] + 1, mz}};
		for (int k = 0; k < rodovias.size(); k++) {
			int[] faixa = perto.get(k);
			if (faixa == null) {
				continue;
			}
			for (double[] p : pontos) {
				Povoados.Posicao pos = Povoados.posicao(rodovias.get(k), p[0], p[1], faixa[0], faixa[1]);
				if (pos != null && Math.abs(pos.lado()) < MEIA_RUA + 0.5 + 3) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * O prédio do lote (ou null, lote vazio): mais cheio e mais alto perto do centro. Desde o M3c2, parte
	 * dos lotes vira comércio: 45% na cruz das ruas principais (até 0,7 do raio), 22% perto do centro e
	 * 6% no resto; a loja de rua (62%), a de conveniência (18%) ou a farmácia (20%).
	 */
	private Predio predio(Povoados povoados, long semente, int[] r, int piso, Frente fachada, double estadoDaVila, double[] pesos,
			boolean principal) {
		double distancia = Math.hypot((r[0] + r[2]) / 2.0 - this.vila.x(), (r[1] + r[3]) / 2.0 - this.vila.z()) / this.vila.raio();
		double sorteio = povoados.dado(semente, 1, 311);
		double tipo = povoados.dado(semente, 2, 311);
		// ⛑ 04/10/2026 — com ±0,2 em volta do estado da vila, quase nenhum prédio ficou com telhado (1a
		// rodada do m3b-vilas, vista de cima). Agora a variação é maior, e 12% sobram quase inteiros.
		double estado = povoados.dado(semente, 7, 311) < 0.12 ? 0.9 + 0.07 * povoados.dado(semente, 8, 311)
				: Math.max(0.1, Math.min(0.95, estadoDaVila + 0.6 * (povoados.dado(semente, 3, 311) - 0.5)));
		Estilo estilo = estilo(pesos, povoados.dado(semente, 4, 311));
		if (sorteio >= 0.88 - 0.35 * distancia) {
			return povoados.dado(semente, 5, 311) < 0.35 ? new Predio(Tipo.MURO, r[0], r[1], r[2], r[3], 0, piso, estilo, fachada, estado, semente)
					: null;
		}
		Tipo escolhido;
		if (distancia < 0.4) {
			escolhido = tipo < 0.45 ? Tipo.SOBRADO : tipo < 0.8 ? Tipo.CASA : Tipo.ESQUELETO;
		} else if (distancia < 0.75) {
			escolhido = tipo < 0.6 ? Tipo.CASA : tipo < 0.85 ? Tipo.SOBRADO : Tipo.ESQUELETO;
		} else {
			escolhido = tipo < 0.75 ? Tipo.CASA : tipo < 0.9 ? Tipo.ESQUELETO : Tipo.SOBRADO;
		}
		double andares = povoados.dado(semente, 6, 311);
		double comercio = principal && distancia < 0.7 ? 0.45 : distancia < 0.45 ? 0.22 : 0.06;
		if (povoados.dado(semente, 9, 311) < comercio) {
			double t = povoados.dado(semente, 10, 311);
			Tipo loja = t < 0.62 ? Tipo.LOJA : t < 0.8 ? Tipo.CONVENIENCIA : Tipo.FARMACIA;
			return new Predio(loja, r[0], r[1], r[2], r[3], Estabelecimentos.andares(loja, andares), piso,
					Estabelecimentos.estilo(loja, estilo, povoados.dado(semente, 11, 311)), fachada, estado, semente);
		}
		int n = switch (escolhido) {
			case CASA -> andares < 0.35 ? 2 : 1;
			case SOBRADO -> 2 + (int) (andares * 3);
			default -> 2 + (int) (andares * 4);
		};
		return new Predio(escolhido, r[0], r[1], r[2], r[3], n, piso, estilo, fachada, estado, semente);
	}

	/** O estilo sorteado pelos pesos (na ordem de Estilo.values()). */
	static Estilo estilo(double[] pesos, double sorteio) {
		double total = 0;
		for (double p : pesos) {
			total += p;
		}
		double soma = 0;
		Estilo[] estilos = Estilo.values();
		for (int i = 0; i < estilos.length; i++) {
			soma += pesos[i] / total;
			if (sorteio < soma) {
				return estilos[i];
			}
		}
		return estilos[estilos.length - 1];
	}

	/** Para cada rodovia, os pontos dela perto da vila (ou null), para as contas de distância. */
	static List<int[]> indicesPerto(List<Trecho> rodovias, int cx, int cz, int raio) {
		List<int[]> perto = new ArrayList<>();
		for (Trecho t : rodovias) {
			perto.add(Povoados.indicesPerto(t, cx - raio, cz - raio, cx + raio, cz + raio, 16));
		}
		return perto;
	}
}
