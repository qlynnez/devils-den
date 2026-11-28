package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * A PLANTA de uma METRÓPOLE (M3c3, proposta do agente; o dono pediu, em 04/10/2026, "raramente,
 * colocar metrópoles, cidades grandes", e o roteiro do M3 pôs nelas os "prédios altos e quebrados").
 * Conta pura, feita uma vez por metrópole e guardada (Rodovias). É a planta da vila em escala maior:
 *
 * - **As ruas em grade** dentro do círculo (raio de 380 a 520; no jogo, desde a J2 de 26/11/2026, o disco de 433 a 593: a grade
 *   enche o disco maior, e as contas que sobem com o tamanho saem do raio SORTEADO vezes a escala da área, Povoado.pelaArea),
 *   com quarteirões de 46 a 57 blocos. A
 *   cruz do centro e cada terceira linha são AVENIDAS (15 blocos de uma calçada à outra, com o
 *   canteiro central); as outras, ruas como as da vila. A altura das esquinas é combinada como na
 *   vila, com a subida máxima mais suave (INCLINACAO), e o centro fica na altura da metrópole.
 * - **A rotatória** do centro (07/10/2026, Rotatoria; era a praça de calçada de 33 por 33): o anel onde as duas avenidas da
 *   cruz se encontram, a ilha com a fonte seca ou o monumento (Monumentos) e os cantos calçados do quadrado da praça (PRACA).
 * - **Os quarteirões inteiros**: perto da praça, as torres maiores (16 a 28 andares, com a praça seca
 *   em volta); depois, os estabelecimentos grandes (shopping, hospital, igreja, mercado, escola,
 *   delegacia, bombeiros), os parques secos e os estacionamentos; os galpões na borda.
 * - **Os lotes** dos dois lados das ruas, maiores que os da vila (12 a 22 de frente), por zona, do
 *   centro para fora: no centro, as TORRES de 10 a 24 andares e os edifícios altos; depois, os
 *   edifícios de apartamentos, as torres menores e o comércio; depois, os edifícios baixos, os
 *   sobrados e as casas; na borda, casas, galpões e lotes vazios.
 * - **O estrago**: as explosões são mais e mais altas (até 70 blocos acima do chão); o estado médio é
 *   mais baixo que o das vilas.
 * - **As rodovias que chegam** terminam na primeira rua da grade (vindo de fora), e essa rua fica na
 *   altura delas ali; dentro da cidade, só as ruas e as avenidas.
 * - **O chão aplainado** (chaoAplainado, posto pela Terraplenagem): entre as ruas, o chão segue a
 *   altura delas, um bloco acima do asfalto, como o quintal dos lotes; na borda do círculo, volta aos
 *   poucos ao chão natural.
 * ⛑ 06/10/2026, rodada 1 (m3c3-metropoles): as rodovias iam até a praça cortando os quarteirões na
 * diagonal, e sobrava uma faixa vazia no centro; e a cidade ficou sobre o morro natural, com montes de
 * terra entre a calçada e os prédios, o parque num caixote acima da rua e ruas de subida 1 em 3.
 * ⚑ Todos os números são proposta do agente, para o dono ajustar pelas fotos.
 */
public final class PlantaDaMetropole implements Planta {
	/** Meia largura da faixa da rua com a calçada (as colunas de -4 a +4 do meio) e da avenida (de -7 a +7). */
	public static final int MEIA_RUA = 4;
	public static final int MEIA_AVENIDA = 7;
	/** O lote começa a este número de blocos do meio da rua, e da avenida. */
	static final int RECUO = 6;
	static final int RECUO_AVENIDA = 9;
	/**
	 * Meio lado da praça do centro: o quadrado da ROTATÓRIA (07/10/2026, Rotatoria: o círculo de 43 a 47 blocos, até a calçada
	 * de fora) com os cantos calçados. Era 16 (a praça de 33 por 33 de calçada, que o dono achou "um bloco de cimento sem
	 * contexto"). Nenhum lote entra nele; os carros, o mobiliário e as rodas das calçadas ficam longe (a margem do centro).
	 */
	public static final int PRACA = 26;
	/** A cada quantas linhas de rua vem uma avenida (a linha do centro é avenida). */
	static final int CADA_AVENIDA = 3;
	static final int LOTE_MINIMO = 12;
	/** O fundo maior de um lote de rua (o resto do quarteirão fica para os quintais). */
	static final int FUNDO_MAXIMO = 20;
	/** A subida máxima das ruas da metrópole: 1 bloco a cada 12 andados (a da vila e a da rodovia é de 1 a cada 3). */
	public static final double INCLINACAO = 1.0 / 12;
	/** O chão aplainado vale inteiro até BORDA_DO_CHAO blocos antes da borda do círculo e volta ao natural até FORA_DO_CHAO depois dela. */
	public static final int BORDA_DO_CHAO = 24;
	public static final int FORA_DO_CHAO = 16;

	private final Povoado metropole;
	private final List<Trecho> ruas = new ArrayList<>();
	private final List<Predio> predios = new ArrayList<>();
	/** Os LOTES VAZIOS (a 4R, 06/11/2026: o terreno baldio): o lote que coube e ficou sem prédio, na ordem dos lotes; só a anotação. */
	private final List<PostosDeSaude.LoteVazio> vazios = new ArrayList<>();
	private final List<Explosao> explosoes = new ArrayList<>();
	/** O lado do quarteirão e quantas linhas de rua há de cada lado da linha do centro. */
	private int q;
	private int linhas;
	/** As esquinas de cada linha da grade, em ordem: as norte-sul ([i + linhas], x fixo) e as leste-oeste ([j + linhas], z fixo). */
	private final List<List<Povoado>> nosNS = new ArrayList<>();
	private final List<List<Povoado>> nosLO = new ArrayList<>();
	/** Ao longo de cada linha, a posição (no meio do bloco) e a altura do asfalto de cada esquina: o chão aplainado sai daqui. */
	private double[][][] alturasNS;
	private double[][][] alturasLO;
	/** O pedaço de pé de cada rodovia que termina aqui ({de, até}, em estações; a chave é a semente dela). */
	private final Map<Long, double[]> construidas = new HashMap<>();
	/** Até onde vai cada linha da grade, a partir do centro (como alturasNS e alturasLO, [i + linhas]). */
	private int[] meiaNS;
	private int[] meiaLO;
	/** O metrô (M4A1c, PlantaDoMetro; null na metrópole pequena) e os lotes reservados para os acessos dele ({x0, z0, x1, z1}). */
	private PlantaDoMetro metro;
	private final List<int[]> reservas = new ArrayList<>();
	/** A rotatória do centro (07/10/2026): no lugar da praça de calçada. */
	private Rotatoria rotatoria;
	/** A queda de avião dentro da metrópole (M4A2h, o passo 6): o plano da sorteada (com o sem lugar), ou null (as outras 19 de cada 20). */
	private QuedaNaMetropole.Plano queda;
	/** Quantos QUARTEIRÕES INTEIROS a planta pôs (a revisão da J2, 28/11/2026: a torre e o galpão também saem de lote, e o tipo não basta). */
	private int quarteiroesInteiros;
	/**
	 * Os QUARTEIRÕES INTEIROS a mais no MAPA DO JOGO (a revisão da J2, 28/11/2026), no fim da ordem: com a cota pela área, a ordem de 19
	 * saturava (de 12,4 para 13,3 por metrópole, ×1,08, contra o alvo de ×1,3). Só os tipos que já se repetem na ordem (nenhum 2º do que é um
	 * por cidade: o hospital, a igreja, a delegacia e os bombeiros), com as chances da revisão (a simulação dela: de 12,4 para 16,1, ×1,30).
	 * ⚑ Proposta da revisão. No mapa de antes, a ordem de antes.
	 */
	static final Tipo[] A_MAIS_NO_JOGO = {Tipo.TORRE, Tipo.PARQUE, Tipo.ESTACIONAMENTO, Tipo.MERCADO, Tipo.GALPAO, Tipo.ESCOLA, Tipo.SHOPPING};
	static final double[] CHANCE_A_MAIS_NO_JOGO = {0.7, 0.6, 0.6, 0.6, 0.6, 0.5, 0.4};

	private PlantaDaMetropole(Povoado metropole) {
		this.metropole = metropole;
	}

	public Povoado metropole() {
		return this.metropole;
	}

	public List<Trecho> ruas() {
		return Collections.unmodifiableList(this.ruas);
	}

	/** O nó (a esquina ou a ponta de rua) da planta no bloco (x, z), ou null: a ponta da cruz, para a rua do terminal (M4A1b). */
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
	 * Os LOTES VAZIOS da metrópole (o CONTRATO da 4R, 06/11/2026: o terreno baldio, para a obra parada e para a decoração): o lote que coube
	 * e ficou sem prédio, menos o que o posto de saúde tomou.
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
	 * A planta da metrópole. 'rodovias' são as que passam perto dela; 'pesos', os estilos do bioma do centro. Sem o aeroporto (o sítio null)
	 * e com as regras do jogo (QuedaNaMetropole.Regras.PADRAO: a queda em 1 de cada 20, pelo dado): a planta dos testes que não usam o
	 * Rodovias. O jogo passa pelo Rodovias.plantaDaMetropole (o sítio do aeroporto e a chave do mundo).
	 */
	public static PlantaDaMetropole de(Povoado metro, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos) {
		return de(metro, povoados, greide, rodovias, pesos, null, QuedaNaMetropole.Regras.PADRAO);
	}

	/**
	 * A planta da metrópole com o sítio do aeroporto dela ('sitio', ou null; pedido antes, como as rodovias: um computeIfAbsent nunca
	 * chama outro no mesmo mapa) e as regras da queda ('regras': a chave "todas" do mundo de teste; as regras desligadas só nas provas).
	 */
	public static PlantaDaMetropole de(Povoado metro, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos, Sitio sitio,
			QuedaNaMetropole.Regras regras) {
		return de(metro, povoados, greide, rodovias, pesos, sitio, regras, true);
	}

	/**
	 * A planta com o comércio (o banco e a oficina nos lotes trocados: a ressalva 5 do dono, 16/10/2026; ComercioDaCidade) ligado ou
	 * desligado ('comComercio' false: só as provas do limite da mudança e dos hashes de antes; sem ele, a planta é a de antes).
	 */
	public static PlantaDaMetropole de(Povoado metro, Povoados povoados, Greide greide, List<Trecho> rodovias, double[] pesos, Sitio sitio,
			QuedaNaMetropole.Regras regras, boolean comComercio) {
		PlantaDaMetropole planta = new PlantaDaMetropole(metro);
		long sm = metro.semente();
		int cx = metro.x();
		int cz = metro.z();
		int raio = metro.raio();
		int q = 46 + (int) (povoados.dado(sm, 1, 701) * 12);
		int linhas = Math.max(2, (raio - 24) / q);
		planta.q = q;
		planta.linhas = linhas;

		// 1. até onde vai cada linha (a da cruz, até a borda; as outras, quase até a borda do círculo)
		int[] meiaNS = new int[2 * linhas + 1];
		int[] meiaLO = new int[2 * linhas + 1];
		for (int i = -linhas; i <= linhas; i++) {
			double corda = Math.sqrt(Math.max(0, (double) raio * raio - (double) i * q * i * q));
			meiaNS[i + linhas] = i == 0 ? raio : (int) (corda * (0.85 + 0.15 * povoados.dado(sm, 2, i)));
			meiaLO[i + linhas] = i == 0 ? raio : (int) (corda * (0.85 + 0.15 * povoados.dado(sm, 3, i)));
		}
		planta.meiaNS = meiaNS;
		planta.meiaLO = meiaLO;

		// 2. as esquinas e as ruas (cada terceira linha, e a do centro, é avenida)
		Map<Long, Povoado> nos = new LinkedHashMap<>();
		for (int i = -linhas; i <= linhas; i++) {
			List<Povoado> aoLongo = new ArrayList<>();
			int x = cx + i * q;
			for (int j = -linhas; j <= linhas; j++) {
				if (Math.abs(j * q) <= meiaNS[i + linhas] && Math.abs(i * q) <= meiaLO[j + linhas]) {
					aoLongo.add(no(nos, metro, x, cz + j * q));
				}
			}
			planta.nosNS.add(planta.ligar(nos, metro, aoLongo, x, cz - meiaNS[i + linhas], x, cz + meiaNS[i + linhas], true, avenida(i)));
		}
		for (int j = -linhas; j <= linhas; j++) {
			List<Povoado> aoLongo = new ArrayList<>();
			int z = cz + j * q;
			for (int i = -linhas; i <= linhas; i++) {
				if (Math.abs(j * q) <= meiaNS[i + linhas] && Math.abs(i * q) <= meiaLO[j + linhas]) {
					aoLongo.add(no(nos, metro, cx + i * q, z));
				}
			}
			planta.nosLO.add(planta.ligar(nos, metro, aoLongo, cx - meiaLO[j + linhas], z, cx + meiaLO[j + linhas], z, false, avenida(j)));
		}

		// 2b. as rodovias que chegam terminam na primeira rua da grade, vindo de fora; as duas esquinas da rua
		// do encontro ficam presas na altura da rodovia ali (o perfil da rodovia não depende da planta)
		Map<Povoado, Double> presas = new HashMap<>();
		presas.put(metro, greide.alturaDoNo(metro));
		for (Trecho rodovia : rodovias) {
			boolean chegaNoFim = rodovia.b().equals(metro);
			if (!chegaNoFim && !rodovia.a().equals(metro)) {
				continue;
			}
			double[] encontro = planta.encontro(rodovia, chegaNoFim);
			if (encontro == null) {
				continue;
			}
			double h = greide.altura(rodovia, encontro[0]);
			Trecho rua = planta.ruas.get((int) encontro[1]);
			presas.putIfAbsent(rua.a(), h);
			presas.putIfAbsent(rua.b(), h);
			planta.construidas.put(rodovia.semente(),
					chegaNoFim ? new double[] {0, encontro[0]} : new double[] {encontro[0], rodovia.comprimento()});
		}

		// 3. a altura das esquinas: o chão, combinado com as vizinhas até nenhuma rua subir mais que INCLINACAO;
		// o centro (na altura da metrópole) e as esquinas das rodovias ficam presos
		Map<Povoado, Double> altura = new LinkedHashMap<>();
		for (Povoado no : nos.values()) {
			altura.put(no, presas.containsKey(no) ? presas.get(no) : (double) greide.chaoEm(no.x(), no.z()));
		}
		for (int volta = 0; volta < 400; volta++) {
			boolean mexeu = false;
			for (Trecho rua : planta.ruas) {
				double ha = altura.get(rua.a());
				double hb = altura.get(rua.b());
				double sobra = Math.abs(hb - ha) - rua.comprimento() * INCLINACAO;
				boolean presaA = presas.containsKey(rua.a());
				boolean presaB = presas.containsKey(rua.b());
				if (sobra <= 1e-9 || presaA && presaB) {
					continue;
				}
				mexeu = true;
				double sinal = Math.signum(hb - ha);
				if (presaA) {
					altura.put(rua.b(), hb - sinal * sobra);
				} else if (presaB) {
					altura.put(rua.a(), ha + sinal * sobra);
				} else {
					altura.put(rua.a(), ha + sinal * sobra / 2);
					altura.put(rua.b(), hb - sinal * sobra / 2);
				}
			}
			if (!mexeu) {
				break;
			}
		}
		altura.forEach((no, h) -> {
			if (!no.equals(metro)) {
				greide.fixarAltura(no, h);
			}
		});
		planta.alturasNS = alturasDasLinhas(planta.nosNS, altura, true);
		planta.alturasLO = alturasDasLinhas(planta.nosLO, altura, false);

		// 4. a rotatória do centro (07/10/2026: no lugar da praça de calçada; o centro dela é um Predio ROTATORIA), os quarteirões
		// inteiros e os lotes
		int alturaDoCentro = (int) Math.floor(greide.alturaDoNo(metro));
		double estadoDaCidade = 0.25 + 0.4 * povoados.dado(sm, 4, 0);
		planta.rotatoria = Rotatoria.de(planta, povoados, estadoDaCidade);
		planta.predios.add(planta.rotatoria.centro());
		List<int[]> perto = PlantaDaVila.indicesPerto(rodovias, cx, cz, raio);
		// das rodovias que terminam na grade, os lotes só se afastam do pedaço de pé
		for (int k = 0; k < rodovias.size(); k++) {
			double[] dePe = planta.construidas.get(rodovias.get(k).semente());
			if (dePe != null && perto.get(k) != null) {
				perto.set(k, dePe(perto.get(k), rodovias.get(k), dePe));
			}
		}
		planta.quarteiroes(povoados, q, linhas, altura, rodovias, perto, estadoDaCidade, pesos);
		// o metrô (M4A1c): as linhas, as estações e os lotes dos acessos, depois dos quarteirões e antes dos lotes (que
		// desviam das reservas: cabe)
		planta.metro = PlantaDoMetro.de(planta, povoados, r -> planta.cabeDoAcesso(r, rodovias, perto));
		if (planta.metro != null) {
			planta.reservas.addAll(planta.metro.reservas());
		}
		// o mobiliário dos cantos da rotatória, longe da escada do metrô que sobe neles
		planta.rotatoria.mobiliar(povoados, planta.reservas);
		for (int k = 0; k < planta.ruas.size(); k++) {
			planta.lotes(povoados, planta.ruas.get(k), q, altura, rodovias, perto, estadoDaCidade, pesos);
		}

		// 5. as explosões: mais e mais altas que as da vila; pela área (a J2: o raio sorteado vezes a escala da área do disco maior)
		int quantas = metro.pelaArea(8 + metro.raioSorteado() / 25, Povoados.Densidade.EXPLOSOES_DA_METROPOLE);
		for (int e = 0; e < quantas; e++) {
			double angulo = povoados.dado(sm, 5, e) * 2 * Math.PI;
			double distancia = Math.sqrt(povoados.dado(sm, 6, e)) * raio * 0.9;
			planta.explosoes.add(new Explosao(cx + Math.cos(angulo) * distancia, alturaDoCentro + 2 + povoados.dado(sm, 7, e) * 70,
					cz + Math.sin(angulo) * distancia, 8 + povoados.dado(sm, 8, e) * 14));
		}

		// 6. a queda de avião dentro da metrópole (M4A2h, 10/10/2026): em 1 de cada 20 (o dado da semente com o sal próprio, num canal só
		// dele: sem a queda, nada aqui muda). O plano troca as fichas dos prédios do degradê e tira as explosões da faixa antes de a planta
		// sair: todos os leitores seguem juntos (a crítica, 10)
		if (QuedaNaMetropole.tem(povoados, metro, regras)) {
			// a regra da J2 da fachada ANTES do plano (a revisão de 28/11/2026): o plano lê as fichas (as sementes) e fica com as finais; no
			// mapa de antes, nada
			FachadasDaJ2.naoRepetir(planta.predios, metro);
			planta.queda = QuedaNaMetropole.planejar(planta, povoados, greide, rodovias, sitio, regras);
		}

		// 7. o comércio (16/10/2026: a ressalva 5 do dono): o banco e a oficina nos lotes trocados, pelo dado de cada lote, com o sal próprio;
		// depois da queda (o plano dela não muda) e longe dela (o lote que ela toca fica como estava). Sem o comércio, nada aqui muda
		List<Predio> antesDoComercio = planta.queda() != null ? new ArrayList<>(planta.predios) : null;
		if (comComercio) {
			ComercioDaCidade.naMetropole(planta.predios, metro, povoados, planta.queda());
		}
		// 8. os postos de saúde (a 4R, 06/11/2026): de 2 a 4 nos lotes vazios longe do centro, no fim da lista dos prédios (os de antes ficam);
		// na metrópole com a queda de avião, nenhum (o plano dela leu os lotes de antes); sem a 4R, os lotes ficam vazios
		if (planta.queda() == null) {
			planta.predios.addAll(PostosDeSaude.naMetropole(metro, planta.lotesVazios()));
		}
		// 9. a regra da J2 da fachada (28/11/2026; FachadasDaJ2): no mapa do jogo, o prédio que repetiria a fachada de outro do mesmo tipo
		// à vista (fora a casa e o sobrado) sorteia de novo a semente; no mapa de antes, nada. Na metrópole com a queda de avião (a revisão de
		// 28/11/2026), a regra rodou antes do plano (o passo 6), que lê as fichas; o comércio veio depois, longe da queda, e só os prédios que
		// ele trocou passam por ela, contra todos os outros à vista. A sorteada sem lugar fica como as outras
		if (planta.queda() == null) {
			FachadasDaJ2.naoRepetir(planta.predios, metro);
		} else {
			FachadasDaJ2.naoRepetirSo(planta.predios, metro, FachadasDaJ2.trocados(antesDoComercio, planta.predios));
		}
		return planta;
	}

	/** Quantos QUARTEIRÕES INTEIROS a planta pôs (os estabelecimentos dos quarteirões livres; a revisão da J2, 28/11/2026). */
	public int quarteiroesInteiros() {
		return this.quarteiroesInteiros;
	}

	/**
	 * A queda de avião dentro da metrópole (M4A2h): o plano dela, ou null: as outras 19 de cada 20 metrópoles E a sorteada que não achou
	 * lugar em nenhum jeito (a segunda revisão da parte a, 10/10/2026: o plano sem lugar não tem linha, e a API dele não responde). É o
	 * contrato das partes b, c e d: queda() != null é a cidade com o avião, e a planta da sem lugar é a de antes (nada trocado, nada tirado).
	 */
	public QuedaNaMetropole.Plano queda() {
		return this.queda == null || this.queda.semLugar() ? null : this.queda;
	}

	/**
	 * O plano da metrópole SORTEADA, com o sem lugar (só as medidas e o /dd metropole quedas: os motivos das recusas). O plano sem lugar só
	 * responde o resumo (semLugar, recusas, motivos, jeitoSorteado, a família, a variante); a linha, os cortes, o chão e as zonas não.
	 */
	public QuedaNaMetropole.Plano quedaSorteada() {
		return this.queda;
	}

	/** O degradê da queda (M4A2h): as fichas novas (pela semente) no lugar das de antes, na mesma ordem da lista. */
	void trocarPredios(Map<Long, Predio> novos) {
		if (novos.isEmpty()) {
			return;
		}
		this.predios.replaceAll(p -> novos.getOrDefault(p.semente(), p));
	}

	/** As explosões que encostam na faixa da queda saem (M4A2h; o estudo da destruição, 9): só nesta cidade. */
	void tirarExplosoes(List<Explosao> tiradas) {
		this.explosoes.removeAll(tiradas);
	}

	/** A linha de número i (contando do centro) é avenida? */
	static boolean avenida(int i) {
		return Math.floorMod(i, CADA_AVENIDA) == 0;
	}

	/** O lado do quarteirão (a distância entre duas linhas da grade). */
	public int q() {
		return this.q;
	}

	/** O metrô da metrópole (M4A1c), ou null: só as metrópoles grandes têm (PlantaDoMetro.RAIO_MINIMO). */
	public PlantaDoMetro metro() {
		return this.metro;
	}

	/** Os lotes reservados para os acessos do metrô ({x0, z0, x1, z1}): nenhum prédio encosta neles. */
	public List<int[]> reservas() {
		return Collections.unmodifiableList(this.reservas);
	}

	/** A rotatória do centro (07/10/2026): o anel, a ilha com o centro, as bocas e os cantos da praça. */
	public Rotatoria rotatoria() {
		return this.rotatoria;
	}

	/**
	 * A altura do asfalto na linha k da grade (norteSul: a linha em x = cx + k·q), no ponto 'onde' dela (z ou x, no meio do
	 * bloco; depois da ponta, a da ponta); NaN se a linha não existe. É a mesma do Greide na rua dali (as esquinas em linha reta).
	 */
	public double alturaNaLinha(boolean norteSul, int k, double onde) {
		double[] h = naLinha(norteSul ? this.alturasNS : this.alturasLO, k + this.linhas, onde);
		return h == null ? Double.NaN : h[0];
	}

	/** Até onde vai a linha k da grade, a partir do centro (0 se ela não existe). */
	public int meiaDaLinha(boolean norteSul, int k) {
		int[] meias = norteSul ? this.meiaNS : this.meiaLO;
		double[][][] alturas = norteSul ? this.alturasNS : this.alturasLO;
		int i = k + this.linhas;
		return meias == null || i < 0 || i >= meias.length || alturas == null || alturas[i] == null ? 0 : meias[i];
	}

	/** O topo do chão aplainado em (x, z) dentro do círculo (até a borda menos BORDA_DO_CHAO): pela planta, sem o chão natural. */
	public int chaoDaPlanta(int x, int z) {
		return (int) Math.floor(this.asfaltoEm(x + 0.5, z + 0.5)) + 1;
	}

	/** O pedaço de pé da rodovia que termina nesta metrópole, em estações ({de, até}); null se ela não termina aqui. */
	public double[] rodoviaConstruida(Trecho rodovia) {
		double[] faixa = this.construidas.get(rodovia.semente());
		return faixa == null ? null : faixa.clone();
	}

	/**
	 * Onde a rodovia, vindo de fora, encontra a primeira rua da grade: {a estação na rodovia, o índice da
	 * rua}; null se não encontrar nenhuma.
	 */
	private double[] encontro(Trecho rodovia, boolean chegaNoFim) {
		double[] xs = rodovia.xs();
		double[] zs = rodovia.zs();
		double[] s = rodovia.s();
		int n = xs.length;
		double longe = this.metropole.raio() + 8;
		for (int passo = 0; passo + 1 < n; passo++) {
			int k0 = chegaNoFim ? passo : n - 1 - passo;
			int k1 = chegaNoFim ? passo + 1 : n - 2 - passo;
			if (this.metropole.distancia(xs[k1], zs[k1]) > longe) {
				continue;
			}
			double primeiro = 2;
			int qual = -1;
			for (int r = 0; r < this.ruas.size(); r++) {
				Trecho rua = this.ruas.get(r);
				int fim = rua.xs().length - 1;
				double u = cruzamento(xs[k0], zs[k0], xs[k1], zs[k1], rua.xs()[0], rua.zs()[0], rua.xs()[fim], rua.zs()[fim]);
				if (u < primeiro) {
					primeiro = u;
					qual = r;
				}
			}
			if (qual >= 0) {
				return new double[] {s[k0] + (s[k1] - s[k0]) * primeiro, qual};
			}
		}
		return null;
	}

	/** Onde o segmento P0→P1 cruza o segmento A→B: de 0 a 1 ao longo de P0→P1; 2 se não cruza. */
	static double cruzamento(double p0x, double p0z, double p1x, double p1z, double ax, double az, double bx, double bz) {
		double dx = p1x - p0x;
		double dz = p1z - p0z;
		double ex = bx - ax;
		double ez = bz - az;
		double den = dx * ez - dz * ex;
		if (Math.abs(den) < 1e-12) {
			return 2;
		}
		double t = ((ax - p0x) * ez - (az - p0z) * ex) / den;
		double u = ((ax - p0x) * dz - (az - p0z) * dx) / den;
		return t >= 0 && t <= 1 && u >= 0 && u <= 1 ? t : 2;
	}

	/** Os índices de 'perto' (ver Povoados.indicesPerto) que ficam no pedaço de pé da rodovia; null se nenhum. */
	private static int[] dePe(int[] perto, Trecho rodovia, double[] faixa) {
		double[] s = rodovia.s();
		int i0 = perto[0];
		int i1 = perto[1];
		while (i0 < i1 && s[i0 + 1] < faixa[0]) {
			i0++;
		}
		while (i1 > i0 && s[i1 - 1] > faixa[1]) {
			i1--;
		}
		return i0 < i1 ? new int[] {i0, i1} : null;
	}

	// ------------------------------------------------------------------------------- o chão aplainado
	/** Ao longo de cada linha, a posição (no meio do bloco) e a altura de cada esquina (null: linha sem rua). */
	private static double[][][] alturasDasLinhas(List<List<Povoado>> linhas, Map<Povoado, Double> altura, boolean norteSul) {
		double[][][] alturas = new double[linhas.size()][][];
		for (int k = 0; k < linhas.size(); k++) {
			List<Povoado> linha = linhas.get(k);
			if (linha.size() < 2) {
				continue;
			}
			double[] onde = new double[linha.size()];
			double[] h = new double[linha.size()];
			for (int m = 0; m < linha.size(); m++) {
				onde[m] = (norteSul ? linha.get(m).z() : linha.get(m).x()) + 0.5;
				h[m] = altura.get(linha.get(m));
			}
			alturas[k] = new double[][] {onde, h};
		}
		return alturas;
	}

	/**
	 * A altura do asfalto combinada das quatro linhas da grade em volta de (x, z): a de cada linha no ponto
	 * dela mais perto (passando da ponta da linha, a da ponta), com peso 1/d². Em cima da rua, é a altura
	 * dela; entre as ruas, uma superfície suave. NaN se não houver linha em volta.
	 */
	double asfaltoEm(double x, double z) {
		int cx = this.metropole.x();
		int cz = this.metropole.z();
		int i = Math.floorDiv((int) Math.floor(x) - cx, this.q);
		int j = Math.floorDiv((int) Math.floor(z) - cz, this.q);
		double soma = 0;
		double pesos = 0;
		for (int k = i; k <= i + 1; k++) {
			double[] h = naLinha(this.alturasNS, k + this.linhas, z);
			if (h != null) {
				double dx = x - (cx + k * this.q + 0.5);
				double dz = z - h[1];
				double peso = 1 / Math.max(0.25, dx * dx + dz * dz);
				soma += h[0] * peso;
				pesos += peso;
			}
		}
		for (int k = j; k <= j + 1; k++) {
			double[] h = naLinha(this.alturasLO, k + this.linhas, x);
			if (h != null) {
				double dz = z - (cz + k * this.q + 0.5);
				double dx = x - h[1];
				double peso = 1 / Math.max(0.25, dx * dx + dz * dz);
				soma += h[0] * peso;
				pesos += peso;
			}
		}
		return pesos == 0 ? Double.NaN : soma / pesos;
	}

	/** A altura na linha 'indice' no ponto dela mais perto de 'onde' (preso entre as pontas): {altura, onde}; null se não há linha. */
	private static double[] naLinha(double[][][] alturas, int indice, double onde) {
		if (alturas == null || indice < 0 || indice >= alturas.length || alturas[indice] == null) {
			return null;
		}
		double[] p = alturas[indice][0];
		double[] h = alturas[indice][1];
		int n = p.length;
		if (onde <= p[0]) {
			return new double[] {h[0], p[0]};
		}
		if (onde >= p[n - 1]) {
			return new double[] {h[n - 1], p[n - 1]};
		}
		int achado = java.util.Arrays.binarySearch(p, onde);
		int m = Math.min(n - 2, achado >= 0 ? achado : -achado - 2);
		double u = (onde - p[m]) / (p[m + 1] - p[m]);
		return new double[] {h[m] + (h[m + 1] - h[m]) * u, onde};
	}

	/**
	 * O topo do chão aplainado em (x, z): um bloco acima do asfalto combinado das ruas em volta
	 * (asfaltoEm), como o quintal dos lotes. Da borda do círculo menos BORDA_DO_CHAO até FORA_DO_CHAO
	 * além dela, volta aos poucos ao 'natural' (o topo do chão que já está ali); longe da grade, o natural.
	 */
	public int chaoAplainado(int x, int z, int natural) {
		double r = this.metropole.distancia(x + 0.5, z + 0.5);
		int raio = this.metropole.raio();
		if (r >= raio + FORA_DO_CHAO) {
			return natural;
		}
		double h = this.asfaltoEm(x + 0.5, z + 0.5);
		if (Double.isNaN(h)) {
			return natural;
		}
		double alvo = Math.floor(h) + 1;
		double u = Math.max(0, Math.min(1, (r - (raio - BORDA_DO_CHAO)) / (BORDA_DO_CHAO + FORA_DO_CHAO)));
		double volta = u * u * (3 - 2 * u);
		return (int) Math.round(alvo + (natural - alvo) * volta);
	}

	private static Povoado no(Map<Long, Povoado> nos, Povoado metro, int x, int z) {
		long chave = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
		return nos.computeIfAbsent(chave, k -> x == metro.x() && z == metro.z() ? metro
				: new Povoado(Povoados.Tipo.CRUZAMENTO, x, z, 0, Povoados.mistura(metro.semente() ^ Povoados.mistura(k * 31 + 7))));
	}

	/** Liga as esquinas de uma linha em ordem, mais os fins (se passarem 6 blocos da última esquina); devolve os nós da linha. */
	private List<Povoado> ligar(Map<Long, Povoado> nos, Povoado metro, List<Povoado> esquinas, int xa, int za, int xb, int zb,
			boolean norteSul, boolean avenida) {
		if (esquinas.isEmpty()) {
			return List.of();
		}
		List<Povoado> linha = new ArrayList<>();
		Povoado primeira = esquinas.get(0);
		Povoado ultima = esquinas.get(esquinas.size() - 1);
		if ((norteSul ? primeira.z() - za : primeira.x() - xa) >= 6) {
			linha.add(no(nos, metro, xa, za));
		}
		linha.addAll(esquinas);
		if ((norteSul ? zb - ultima.z() : xb - ultima.x()) >= 6) {
			linha.add(no(nos, metro, xb, zb));
		}
		for (int k = 0; k + 1 < linha.size(); k++) {
			this.ruas.add(avenida ? Povoados.avenida(linha.get(k), linha.get(k + 1)) : Povoados.rua(linha.get(k), linha.get(k + 1)));
		}
		return linha;
	}

	/** Meia largura da faixa da via (com a calçada) e o recuo dos lotes dela. */
	private static int meia(Trecho rua) {
		return rua.via() == Via.AVENIDA ? MEIA_AVENIDA : MEIA_RUA;
	}

	private static int recuo(Trecho rua) {
		return rua.via() == Via.AVENIDA ? RECUO_AVENIDA : RECUO;
	}

	private static int recuoDaLinha(int i) {
		return avenida(i) ? RECUO_AVENIDA : RECUO;
	}

	// --------------------------------------------------------------------------- os quarteirões inteiros
	/** Um quarteirão livre: o retângulo, a fachada, o piso e as distâncias. */
	private record Quadra(int[] r, Frente frente, int piso, double distanciaDaRua, double distanciaAoCentro) {
	}

	/**
	 * Os quarteirões inteiros (como os estabelecimentos da vila): o miolo entre as quatro ruas, menos o
	 * recuo de cada uma, de frente para a rua que existe mais perto do centro. Quantos: 6 + raio/60,
	 * sorteados numa lista em ordem (o shopping, o hospital, o parque, a igreja, o mercado, a escola, o
	 * estacionamento, a delegacia, os bombeiros e os galpões, e alguns de novo), cada um com a sua
	 * chance. Os galpões e os bombeiros ficam nos quarteirões de fora; os outros, nos de dentro.
	 */
	private void quarteiroes(Povoados povoados, int q, int linhas, Map<Povoado, Double> altura, List<Trecho> rodovias, List<int[]> perto,
			double estadoDaCidade, double[] pesos) {
		long sm = this.metropole.semente();
		int cx = this.metropole.x();
		int cz = this.metropole.z();
		List<Quadra> livres = new ArrayList<>();
		for (int i = -linhas; i < linhas; i++) {
			for (int j = -linhas; j < linhas; j++) {
				int x0 = cx + i * q + recuoDaLinha(i);
				int x1 = cx + (i + 1) * q - recuoDaLinha(i + 1);
				int z0 = cz + j * q + recuoDaLinha(j);
				int z1 = cz + (j + 1) * q - recuoDaLinha(j + 1);
				// o quarteirão do canto da praça perde a faixa dela e não fica de frente para a faixa
				boolean aparado = i >= -1 && i <= 0 && (j == 0 || j == -1);
				if (aparado && j == 0) {
					z0 = Math.max(z0, cz + PRACA + 2);
				}
				if (aparado && j == -1) {
					z1 = Math.min(z1, cz - PRACA - 2);
				}
				int[] r = {x0, z0, x1, z1};
				if (x1 - x0 < 14 || z1 - z0 < 14 || !this.cabe(r, rodovias, perto) || !PlantaDaVila.longeDasRodovias(r, rodovias, perto, 7.5)) {
					continue;
				}
				Quadra melhor = null;
				for (Frente f : Frente.values()) {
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
				// o quarteirão inteiro fica no piso da rua da frente; o chão aplainado em volta (asfaltoEm) não passa
				// 3 blocos acima nem abaixo dele. A faixa da praça, que mostrava o morro (M3c2), também é aplainada.
				boolean plano = true;
				for (int[] c : new int[][] {{x0, z0}, {x1, z0}, {x0, z1}, {x1, z1}, {(x0 + x1) / 2, (z0 + z1) / 2}}) {
					double h = this.asfaltoEm(c[0] + 0.5, c[1] + 0.5);
					plano &= !Double.isNaN(h) && Math.abs(Math.floor(h) + 1 - melhor.piso()) <= 3;
				}
				if (plano) {
					livres.add(melhor);
				}
			}
		}
		livres.sort(Comparator.comparingDouble(Quadra::distanciaAoCentro));
		// pela área (a J2): o raio sorteado vezes a escala da área do disco maior, a densidade de antes
		int quantos = Math.min(livres.size(), this.metropole.pelaArea(6 + this.metropole.raioSorteado() / 60, Povoados.Densidade.QUARTEIROES_INTEIROS));
		Tipo[] ordem = {Tipo.TORRE, Tipo.TORRE, Tipo.TORRE, Tipo.SHOPPING, Tipo.HOSPITAL, Tipo.PARQUE, Tipo.IGREJA, Tipo.MERCADO, Tipo.ESCOLA,
				Tipo.ESTACIONAMENTO, Tipo.DELEGACIA, Tipo.BOMBEIROS, Tipo.GALPAO, Tipo.GALPAO, Tipo.ESCOLA, Tipo.PARQUE, Tipo.SHOPPING,
				Tipo.ESTACIONAMENTO, Tipo.MERCADO};
		double[] chance = {1, 0.9, 0.8, 0.9, 0.85, 0.9, 0.8, 0.8, 0.8, 0.7, 0.7, 0.6, 0.7, 0.5, 0.5, 0.5, 0.4, 0.5, 0.5};
		// no mapa do jogo (a revisão da J2, 28/11/2026), a ordem ganha no fim os A_MAIS_NO_JOGO, cada um no seu dado, num canal novo do mesmo sal
		// (60 + j); no mapa de antes, a ordem e os dados de antes
		int deAntes = ordem.length;
		if (this.metropole.escalaDaArea() > 1) {
			ordem = java.util.Arrays.copyOf(ordem, deAntes + A_MAIS_NO_JOGO.length);
			chance = java.util.Arrays.copyOf(chance, deAntes + A_MAIS_NO_JOGO.length);
			System.arraycopy(A_MAIS_NO_JOGO, 0, ordem, deAntes, A_MAIS_NO_JOGO.length);
			System.arraycopy(CHANCE_A_MAIS_NO_JOGO, 0, chance, deAntes, A_MAIS_NO_JOGO.length);
		}
		for (int k = 0; k < ordem.length && !livres.isEmpty() && quantos > 0; k++) {
			Tipo tipo = ordem[k];
			if ((k < deAntes ? povoados.dado(sm, 30 + k, 702) : povoados.dado(sm, 60 + k - deAntes, 702)) >= chance[k]) {
				continue;
			}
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
			long semente = Povoados.mistura(sm ^ (0x3E7A0L + qd.r()[0] * 31L + qd.r()[1] * 131L));
			double estado = estado(povoados, semente, estadoDaCidade);
			Estilo estilo = Estabelecimentos.estilo(tipo, PlantaDaVila.estilo(pesos, povoados.dado(semente, 4, 311)), povoados.dado(semente, 9, 311));
			int andares = tipo == Tipo.TORRE ? 16 + (int) (povoados.dado(semente, 6, 311) * 13)
					: tipo == Tipo.HOSPITAL ? 4 + (int) (povoados.dado(semente, 6, 311) * 5)
					: tipo == Tipo.PARQUE || tipo == Tipo.ESTACIONAMENTO ? 0 : Estabelecimentos.andares(tipo, povoados.dado(semente, 6, 311));
			if (tipo == Tipo.TORRE) {
				estilo = Estabelecimentos.estilo(Tipo.SHOPPING, estilo, povoados.dado(semente, 11, 311));
			}
			this.predios.add(new Predio(tipo, qd.r()[0], qd.r()[1], qd.r()[2], qd.r()[3], andares, qd.piso(), estilo, qd.frente(), estado, semente));
			this.quarteiroesInteiros++;
		}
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

	// ------------------------------------------------------------------------------------ os lotes
	/**
	 * Os lotes dos dois lados de uma rua (ou avenida), com os prédios. O fundo de cada lado vai até o
	 * meio do quarteirão (menos 1): mais fundo entre duas ruas que entre a rua e a avenida. Na metade de
	 * dentro da cidade, o lote usa o fundo todo (as torres pedem 14 por 14).
	 */
	private void lotes(Povoados povoados, Trecho rua, int q, Map<Povoado, Double> altura, List<Trecho> rodovias, List<int[]> perto,
			double estadoDaCidade, double[] pesos) {
		Povoado a = rua.a();
		Povoado b = rua.b();
		boolean norteSul = a.x() == b.x();
		int sentido = norteSul ? Integer.signum(b.z() - a.z()) : Integer.signum(b.x() - a.x());
		int comprimento = (int) Math.round(rua.comprimento());
		int recuo = recuo(rua);
		int linha = norteSul ? Math.floorDiv(a.x() - this.metropole.x(), q) : Math.floorDiv(a.z() - this.metropole.z(), q);
		int margemA = this.margem(a, norteSul, FUNDO_MAXIMO);
		int margemB = this.margem(b, norteSul, FUNDO_MAXIMO);
		for (int lado = -1; lado <= 1; lado += 2) {
			int fundoMaximo = Math.min(FUNDO_MAXIMO, (q - recuo - recuoDaLinha(linha + lado)) / 2 - 1);
			int t = margemA;
			for (int indice = 0; t + LOTE_MINIMO <= comprimento - margemB; indice++) {
				long chave = lado * 7919L + indice * 104729L;
				int frente = Math.min(LOTE_MINIMO + (int) (povoados.dado(rua.semente(), chave, 711) * 11), comprimento - margemB - t);
				if (frente < LOTE_MINIMO) {
					break;
				}
				double meioDoLote = t + frente / 2.0;
				double[] centro = Povoados.pontoNaEstacao(rua, meioDoLote);
				boolean dentro = Math.hypot(centro[0] - this.metropole.x(), centro[1] - this.metropole.z()) < this.metropole.raio() * 0.55;
				int fundo = dentro ? fundoMaximo
						: 12 + (int) (povoados.dado(rua.semente(), chave, 712) * Math.max(1, fundoMaximo - 11));
				int[] r = norteSul
						? retangulo(a.x() + lado * recuo, a.x() + lado * (recuo + fundo - 1), a.z() + sentido * t, a.z() + sentido * (t + frente - 1))
						: retangulo(a.x() + sentido * t, a.x() + sentido * (t + frente - 1), a.z() + lado * recuo, a.z() + lado * (recuo + fundo - 1));
				if (this.cabe(r, rodovias, perto)) {
					double meio = t + frente / 2.0;
					double h = altura.get(a) + (altura.get(b) - altura.get(a)) * meio / rua.comprimento();
					Frente fachada = norteSul ? (lado > 0 ? Frente.OESTE : Frente.LESTE) : (lado > 0 ? Frente.NORTE : Frente.SUL);
					Predio p = this.predio(povoados, rua.semente() ^ chave, r, (int) Math.floor(h) + 1, fachada, estadoDaCidade, pesos,
							rua.via() == Via.AVENIDA);
					if (p != null) {
						this.predios.add(p);
					} else {
						// o lote vazio (a 4R: só a anotação)
						this.vazios.add(new PostosDeSaude.LoteVazio(r[0], r[1], r[2], r[3], (int) Math.floor(h) + 1, fachada, rua.semente() ^ chave,
								rua.via() == Via.AVENIDA, Math.hypot(centro[0] - this.metropole.x(), centro[1] - this.metropole.z()) / this.metropole.raio()));
					}
				}
				t += frente + 1 + (int) (povoados.dado(rua.semente(), chave, 713) * 2);
			}
		}
	}

	/** Quantos blocos deixar livres na ponta da rua: a outra rua (ou avenida), a praça ou o canto (que fica com a norte-sul). */
	private int margem(Povoado no, boolean norteSul, int fundoMaximo) {
		if (no.equals(this.metropole)) {
			return PRACA + 2;
		}
		Trecho cruzada = null;
		for (Trecho r : this.ruas) {
			if ((r.a().equals(no) || r.b().equals(no)) && (r.a().x() == r.b().x()) != norteSul) {
				cruzada = r;
				break;
			}
		}
		if (cruzada == null) {
			return 2;
		}
		return norteSul ? meia(cruzada) + 2 : recuo(cruzada) + fundoMaximo + 1;
	}

	private static int[] retangulo(int xa, int xb, int za, int zb) {
		return new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
	}

	/**
	 * O lote do acesso do metrô cabe? A regra dos lotes (cabe) na parte dele fora do quadrado da praça; dentro dele (07/10/2026,
	 * a rotatória), a escada passa debaixo do anel e da calçada (coberta: a PlantaDoMetro confere) e sobe nos cantos, onde a
	 * rotatória desvia o mobiliário dela. O lote do acesso é uma tira ao longo da avenida (as colunas 9 a 13 do eixo).
	 */
	private boolean cabeDoAcesso(int[] r, List<Trecho> rodovias, List<int[]> perto) {
		int cx = this.metropole.x();
		int cz = this.metropole.z();
		int p = PRACA + 1;
		if (r[2] < cx - p || r[0] > cx + p || r[3] < cz - p || r[1] > cz + p) {
			return this.cabe(r, rodovias, perto);
		}
		boolean dentroEmX = r[0] >= cx - p && r[2] <= cx + p;
		boolean dentroEmZ = r[1] >= cz - p && r[3] <= cz + p;
		if (dentroEmX && dentroEmZ) {
			return true;
		}
		if (dentroEmX) {
			int[] fora = r[1] < cz - p ? new int[] {r[0], r[1], r[2], cz - p - 1} : new int[] {r[0], cz + p + 1, r[2], r[3]};
			return this.cabe(fora, rodovias, perto);
		}
		if (dentroEmZ) {
			int[] fora = r[0] < cx - p ? new int[] {r[0], r[1], cx - p - 1, r[3]} : new int[] {cx + p + 1, r[1], r[2], r[3]};
			return this.cabe(fora, rodovias, perto);
		}
		return false;
	}

	/** O lote cabe: dentro do círculo, longe da praça, das ruas (com a calçada de cada uma), das rodovias e dos outros lotes. */
	private boolean cabe(int[] r, List<Trecho> rodovias, List<int[]> perto) {
		int cx = this.metropole.x();
		int cz = this.metropole.z();
		double limite = this.metropole.raio() - 2;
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
		// os lotes dos acessos do metrô (M4A1c): nenhum prédio encosta neles
		for (int[] q : this.reservas) {
			if (r[2] + 1 >= q[0] && r[0] - 1 <= q[2] && r[3] + 1 >= q[1] && r[1] - 1 <= q[3]) {
				return false;
			}
		}
		for (Trecho rua : this.ruas) {
			int folga = meia(rua) + 1;
			int xa = Math.min(rua.a().x(), rua.b().x()) - folga;
			int xb = Math.max(rua.a().x(), rua.b().x()) + folga;
			int za = Math.min(rua.a().z(), rua.b().z()) - folga;
			int zb = Math.max(rua.a().z(), rua.b().z()) + folga;
			if (r[2] >= xa && r[0] <= xb && r[3] >= za && r[1] <= zb) {
				return false;
			}
		}
		return PlantaDaVila.longeDasRodovias(r, rodovias, perto, MEIA_RUA + 3.5);
	}

	// ------------------------------------------------------------------------------- os prédios dos lotes
	/** O estado de um prédio: em volta do da cidade (±0,3); 10% sobram quase inteiros. */
	private static double estado(Povoados povoados, long semente, double estadoDaCidade) {
		return povoados.dado(semente, 7, 311) < 0.1 ? 0.85 + 0.12 * povoados.dado(semente, 8, 311)
				: Math.max(0.1, Math.min(0.95, estadoDaCidade + 0.6 * (povoados.dado(semente, 3, 311) - 0.5)));
	}

	/**
	 * O prédio do lote (ou null, lote vazio), pela zona (a distância ao centro, de 0 a 1):
	 * - até 0,28 (o centro): torre de 10 a 24 andares (50%), edifício de 8 a 14 (25%), esqueleto alto
	 *   (10%), comércio (10%);
	 * - até 0,55: torre de 8 a 14 (20%), edifício de 5 a 10 (40%), sobrado (15%), comércio (12%), esqueleto;
	 * - até 0,8: edifício de 4 a 7 (25%), sobrado (30%), casa (20%), comércio (8%), esqueleto, muro;
	 * - na borda: casa (40%), sobrado, galpão, muro e lotes vazios.
	 * Na avenida, o comércio dobra. A torre pede lote de 14 por 14; o galpão, de 15 por 15.
	 */
	private Predio predio(Povoados povoados, long semente, int[] r, int piso, Frente fachada, double estadoDaCidade, double[] pesos,
			boolean naAvenida) {
		double distancia = Math.hypot((r[0] + r[2]) / 2.0 - this.metropole.x(), (r[1] + r[3]) / 2.0 - this.metropole.z()) / this.metropole.raio();
		double s = povoados.dado(semente, 2, 311);
		double andar = povoados.dado(semente, 6, 311);
		double estado = estado(povoados, semente, estadoDaCidade);
		Estilo estilo = PlantaDaVila.estilo(pesos, povoados.dado(semente, 4, 311));
		int largura = r[2] - r[0] + 1;
		int fundo = r[3] - r[1] + 1;
		boolean grande = Math.min(largura, fundo) >= 14;
		double comercio = naAvenida ? 2 : 1;
		Tipo tipo;
		int andares;
		if (distancia < 0.28) {
			if (s < 0.5) {
				tipo = Tipo.TORRE;
				andares = 10 + (int) (andar * 15);
			} else if (s < 0.75) {
				tipo = Tipo.EDIFICIO;
				andares = 8 + (int) (andar * 7);
			} else if (s < 0.85) {
				tipo = Tipo.ESQUELETO;
				andares = 6 + (int) (andar * 10);
			} else if (s < 0.85 + 0.1 * comercio) {
				return this.comercio(povoados, semente, r, piso, fachada, estado, estilo);
			} else {
				return null;
			}
		} else if (distancia < 0.55) {
			if (s < 0.2) {
				tipo = Tipo.TORRE;
				andares = 8 + (int) (andar * 7);
			} else if (s < 0.6) {
				tipo = Tipo.EDIFICIO;
				andares = 5 + (int) (andar * 6);
			} else if (s < 0.75) {
				tipo = Tipo.SOBRADO;
				andares = 2 + (int) (andar * 3);
			} else if (s < 0.75 + 0.12 * comercio) {
				return this.comercio(povoados, semente, r, piso, fachada, estado, estilo);
			} else if (s < 0.97) {
				tipo = Tipo.ESQUELETO;
				andares = 3 + (int) (andar * 6);
			} else {
				return null;
			}
		} else if (distancia < 0.8) {
			if (s < 0.25) {
				tipo = Tipo.EDIFICIO;
				andares = 4 + (int) (andar * 4);
			} else if (s < 0.55) {
				tipo = Tipo.SOBRADO;
				andares = 2 + (int) (andar * 3);
			} else if (s < 0.75) {
				tipo = Tipo.CASA;
				andares = andar < 0.4 ? 2 : 1;
			} else if (s < 0.75 + 0.08 * comercio) {
				return this.comercio(povoados, semente, r, piso, fachada, estado, estilo);
			} else if (s < 0.92) {
				tipo = Tipo.ESQUELETO;
				andares = 2 + (int) (andar * 4);
			} else if (s < 0.97) {
				tipo = Tipo.MURO;
				andares = 0;
			} else {
				return null;
			}
		} else {
			if (s < 0.4) {
				tipo = Tipo.CASA;
				andares = andar < 0.35 ? 2 : 1;
			} else if (s < 0.5) {
				tipo = Tipo.SOBRADO;
				andares = 2 + (int) (andar * 2);
			} else if (s < 0.62) {
				tipo = Tipo.GALPAO;
				andares = 1;
			} else if (s < 0.77) {
				tipo = Tipo.MURO;
				andares = 0;
			} else if (s < 0.82) {
				tipo = Tipo.ESQUELETO;
				andares = 2 + (int) (andar * 3);
			} else {
				return null;
			}
		}
		if (tipo == Tipo.TORRE && !grande) {
			tipo = Tipo.EDIFICIO;
		}
		if (tipo == Tipo.GALPAO && Math.min(largura, fundo) < 15) {
			tipo = Tipo.CASA;
			andares = 1;
		}
		if (tipo == Tipo.TORRE || tipo == Tipo.GALPAO) {
			estilo = Estabelecimentos.estilo(tipo == Tipo.TORRE ? Tipo.SHOPPING : Tipo.GALPAO, estilo, povoados.dado(semente, 11, 311));
		} else if (tipo == Tipo.EDIFICIO && estilo == Estilo.MADEIRA) {
			estilo = Estilo.REBOCO;
		}
		return new Predio(tipo, r[0], r[1], r[2], r[3], andares, piso, estilo, fachada, estado, semente);
	}

	/** O comércio do lote: a loja de rua (65%), a conveniência (15%) ou a farmácia (20%). */
	private Predio comercio(Povoados povoados, long semente, int[] r, int piso, Frente fachada, double estado, Estilo estilo) {
		double t = povoados.dado(semente, 10, 311);
		Tipo loja = t < 0.65 ? Tipo.LOJA : t < 0.8 ? Tipo.CONVENIENCIA : Tipo.FARMACIA;
		return new Predio(loja, r[0], r[1], r[2], r[3], Estabelecimentos.andares(loja, povoados.dado(semente, 6, 311)), piso,
				Estabelecimentos.estilo(loja, estilo, povoados.dado(semente, 11, 311)), fachada, estado, semente);
	}
}
