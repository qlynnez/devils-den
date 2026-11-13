package com.devilsden.ruinas.cidade;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O ARQUITETO desenha cada prédio inteiro (um Volume de peças) antes de ele ir para o mundo (M3c1,
 * pedido do dono de 06/10/2026: "a estrutura precisa parecer mais um prédio completo", "escadas
 * internas", "restos de vidro nas janelas", "restos de blocos dentro", "variações reais").
 *
 * O desenho sai sempre com a frente para o norte (z = 0) e depois gira para a rua do lote. Cada
 * prédio sorteia, pela própria semente, o tamanho do corpo dentro do lote, o telhado, o padrão das
 * janelas e os enfeites; nenhum sai igual ao vizinho.
 *
 * Depois do desenho, o estrago (no sistema do lote):
 * 1. o alto cai, com a borda irregular: nos prédios de andares (torre, edifício e esqueleto de 4 ou
 *    mais), pelo sorteio do estrago (ver estrago, ajuste do dono no M3c3); nos outros, abaixo do
 *    estado 0,6. Onde o concreto cai, nas lajes com viga fica a VIGA de aço; nos pilares, a coluna
 *    de aço ou o VERGALHÃO;
 * 1b. nos prédios de andares, as FERIDAS em qualquer andar e, às vezes, o DESABAMENTO de um lado;
 * 2. as explosões da planta arrancam pedaços (no miolo, até o aço);
 * 3. buracos nas paredes e nas lajes, e paredes gastas, mais quanto menor o estado;
 * 4. DESABAR: o que ficou sem ligação com o chão cai e vira entulho no andar de baixo. Nenhum
 *    bloco fica voando;
 * 4b. o monte de entulho do desabamento, na parte do lote a céu aberto (o resto vai para a rua);
 * 5. entulho em montes pelos pisos, mais nos prédios mais destruídos;
 * 6. os GUARDADOS com o loot (M3d): baús e barris em cima do piso, encostados numa parede (guardar).
 * Conta pura: só depende da ficha do prédio, das explosões e da semente (ArquitetoTest).
 * <p>
 * Na cidade da QUEDA DE AVIÃO (M4A2h-b, 10/10/2026; o plano do M4A2h, 3.5, com a crítica, 1, 2, 5, 13, 17 e 18): o prédio que a queda
 * tocou (NaQueda: o corte do plano, achado pelo Rodovias.volume) sai na ordem desenho → estrago (sem o alto do sorteio, se tem golpe) → o
 * CORTE da silhueta → a fuligem e o vidro → o núcleo vazio → desabar → o BALANÇO (Balanco) → o núcleo vazio de novo → os montes, o entulho,
 * as bombas e os guardados. Sem a queda, a sequência de antes, sem nenhum sorteio a mais (as 19 de cada 20 cidades iguais).
 */
public final class Arquiteto {
	static final int A = Predio.ALTURA_DO_ANDAR;

	/** O desenho e se ele tem armação de aço (o concreto que cai deixa vigas). */
	public record Desenho(Volume volume, boolean armacao) {
	}

	private Arquiteto() {
	}

	/** O prédio do lote, pronto: x a partir de x0, z a partir de z0, y a partir do piso. */
	public static Volume projetar(Predio p, List<Explosao> explosoes) {
		return projetar(p, explosoes, null, Set.of(), null);
	}

	/**
	 * O prédio do lote com o que a queda de avião dentro da metrópole fez nele (M4A2h-b; 'queda' null: o de sempre, igual ao projetar(p,
	 * explosoes) bloco a bloco). Quem acha a queda é o Rodovias.volume, antes de guardar o desenho: as 13 chamadas dele recebem o mesmo
	 * Volume, peça quem pedir primeiro.
	 */
	public static Volume projetar(Predio p, List<Explosao> explosoes, NaQueda queda) {
		return projetar(p, explosoes, queda, Set.of(), null);
	}

	/**
	 * O projetar inteiro: 'desligadas' são as regras do corte desligadas SÓ NAS PROVAS dos testes (RegraDoCorte; no jogo, nenhuma); 'etapas'
	 * (os testes; null no jogo) recebe cópias do desenho: na queda com golpe, o de depois do estrago e antes do corte (o "antes" do balanço);
	 * sempre, o pronto.
	 */
	static Volume projetar(Predio p, List<Explosao> explosoes, NaQueda queda, Set<RegraDoCorte> desligadas, List<Volume> etapas) {
		SplittableRandom r = new SplittableRandom(p.semente());
		Desenho desenho = desenho(p, r);
		Volume v = desenho.volume().girado(p.frente());
		// (a 3R troca o v no fim: o coreto pede um Volume mais alto)
		// só a prova do teste 5 (o sorteio próprio desligado): a semente da queda tirada do sorteio do prédio, sempre, mesmo sem a queda
		long sal = desligadas.contains(RegraDoCorte.SORTEIO_PROPRIO) ? r.nextLong() : 0;
		if (p.tipo() == Tipo.ROTATORIA) {
			// o centro da rotatória traz o próprio estrago (Monumentos); as explosões não o tocam, e nada fica voando
			desabar(v, r);
		} else if (p.tipo() != Tipo.PRACA) {
			CorteDoAviao c = queda == null ? null : new CorteDoAviao(queda, p, desenho.armacao(), desligadas, sal);
			// o alto do sorteio fica desligado só nos prédios com golpe (B a E e a parada), nunca no sopro nem no bairro (a crítica, 17)
			boolean semAlto = c != null && c.golpe() && !desligadas.contains(RegraDoCorte.ALTO_DESLIGADO);
			estragar(v, p, explosoes, desenho.armacao(), r, semAlto);
			boolean guardadosNoFim = c == null || !desligadas.contains(RegraDoCorte.GUARDADOS_NO_FIM);
			if (!guardadosNoFim) {
				// só a prova do teste 7: os guardados antes do corte (o corte tira o piso de baixo deles)
				guardar(v, p);
			}
			if (c == null) {
				desabar(v, r);
			} else {
				c.aplicar(v, r, etapas);
			}
			monteNoLote(v, p);
			if (c != null) {
				c.monte(v);
			}
			entulhoDentro(v, p.estado(), r);
			if (c != null) {
				// o leito da cauda presa limpo no fim (a integração do M4A2h): o monte e o entulho caem nas colunas abertas dele
				c.limparOLeito(v);
			}
			consertarBombas(v);
			// o banco (16/10/2026): o caixa eletrônico sem a outra metade e a porta do cofre sem os quatro quartos saem inteiros
			if (p.tipo() == Tipo.BANCO) {
				consertarComercio(v);
			}
			// a oficina (⛑ 16/10/2026, a revisão): o que o desabar deixou em cima do fosso ficaria voando sobre o buraco no mundo
			if (p.tipo() == Tipo.OFICINA) {
				taparOFosso(v);
			}
			if (guardadosNoFim) {
				guardar(v, p);
			}
			// a decoração parte 3 (a frente 1R, 18/10/2026): no terminal, a fileira do check-in vira ar (os balcões são da decoração), o anel de
			// chapa vira a esteira e entram os números pintados; DEPOIS de todo o sorteio do prédio (nada antes muda: só essas células)
			if (p.tipo() == Tipo.TERMINAL) {
				PrediosDoAeroporto.parte3(v, p);
			}
		}
		// a 3R (31/10/2026): depois de todo o estrago e de todo o sorteio do prédio, com o sal próprio: o andaime na frente do esqueleto (só
		// onde a fachada ficou de pé), o tapume na frente do muro, o coreto no meio da praça e do parque (o Volume ganha a altura do telhado
		// dele) e o lambe-lambe nas faces cegas (os colados). O desenho cru e o sorteio do estrago ficam os de antes: só as células da 3R mudam
		// (no prédio que a queda de avião pegou, nada da 3R: o núcleo e o corte ficam os da queda)
		v = queda != null ? v : Obras3R.depoisDoEstrago(v, p);
		// a 4R (06/11/2026): a garagem da casa, a porta giratória, a gaiola, a teresa, a torre de treino, o heliponto, a tabela, a cabine e a
		// pista de skate, com o sal próprio, depois de todo o estrago e das obras da 3R e antes da varanda larga da 3D (a rampa da garagem não a
		// recebe); só as células da 4R mudam; no prédio da queda, nada
		v = queda != null ? v : Obras4R.depoisDoEstrago(v, p);
		// a 3D (05/11/2026): a varanda larga da casa, o único gancho da frente 3D nas Ruínas (o sal próprio, depois de tudo: só as células
		// dela mudam; na regra de antes da 3D e no prédio da queda, nada)
		v = queda != null ? v : Varandas3D.depoisDoEstrago(v, p);
		if (etapas != null) {
			etapas.add(copia(v));
		}
		return v;
	}

	/**
	 * O DESENHO CRU do prédio (M4A2h, 10/10/2026; o plano, 3.5, e a crítica, 10): o desenho de antes de qualquer estrago, já girado para a
	 * rua (x a partir de x0, z a partir de z0, y a partir do piso), com a armação. É o mesmo desenho do projetar (a mesma semente, o mesmo
	 * sorteio do começo): a queda na metrópole o lê para achar o golpe na forma de verdade (o recuo das torres, o corpo dentro do lote). Ele
	 * não lê a queda: não há ciclo.
	 */
	public static Desenho desenhoCru(Predio p) {
		Desenho d = desenho(p, new SplittableRandom(p.semente()));
		return new Desenho(d.volume().girado(p.frente()), d.armacao());
	}

	/**
	 * O desenho cru SEM as peças da 2R (a decoração parte 3, a frente 2R, 30/10/2026: a sirene da torre e o poste de descida do quartel, as
	 * paredes de dentro do andar de cima da delegacia): o que a queda na metrópole varre e o medidor de variedade compara. As peças são miúdas
	 * (não mudam o golpe nem a silhueta), e os planos da queda e as silhuetas ficam os de antes; o corte do avião as leva como leva o resto.
	 */
	public static Desenho desenhoCruSemA2R(Predio p) {
		// e sem as da 3R (a frente 3R, 31/10/2026: o andaime do esqueleto, o tapume do muro, o coreto da praça e do parque): os mesmos leitores
		// leem o desenho de antes, e os planos da queda e as silhuetas ficam os de antes
		return RegraDa2R.naRegraDeAntes(() -> RegraDa3R.naRegraDeAntes(() -> desenhoCru(p)));
	}

	/** O desenho do tipo do prédio (de frente para o norte), pelo sorteio r (o começo do sorteio do projetar). */
	private static Desenho desenho(Predio p, SplittableRandom r) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int w = troca ? p.profundidade() : p.largura();
		int d = troca ? p.largura() : p.profundidade();
		return switch (p.tipo()) {
			case CASA -> casa(w, d, p.andares(), p.estado(), r);
			case SOBRADO -> sobrado(w, d, p.andares(), p.estado(), r);
			case ESQUELETO -> esqueleto(w, d, p.andares(), r);
			case MURO -> muro(w, d, p.estado(), r);
			case PRACA -> praca(w, d, r);
			case TORRE -> PrediosDaMetropole.torre(w, d, p.andares(), p.estado(), r);
			case EDIFICIO -> PrediosDaMetropole.edificio(w, d, p.andares(), p.estado(), r);
			case ESTACIONAMENTO -> PrediosDaMetropole.estacionamento(w, d, p.estado(), r);
			case PARQUE -> PrediosDaMetropole.parque(w, d, r);
			case TERMINAL, HANGAR, TORRE_DE_CONTROLE, TANQUES -> PrediosDoAeroporto.desenhar(p.tipo(), w, d, p.andares(), p.estado(), r);
			case ARMAZEM, PATIO_DE_CARGA, PORTICO, ESTACAO, PLATAFORMA -> PrediosDaFerrovia.desenhar(p.tipo(), w, d, p.andares(), p.estado(),
					p.semente(), r);
			case ROTATORIA -> Monumentos.desenhar(Monumentos.centro(p), w, d, p.estado(), r);
			case PRESIDIO -> PrediosDoPresidio.desenhar(w, d, p.andares(), p.estado(), p.semente(), r);
			case BANCO, OFICINA, FEIRA -> PrediosDoComercio.desenhar(p.tipo(), w, d, p.andares(), p.estado(), r);
			case BORRACHARIA -> Borracharias.desenhar(w, d, p.estilo(), p.estado(), p.semente());
			// o posto de saúde (a 4R, 06/11/2026)
			case POSTO_DE_SAUDE -> PostosDeSaude.desenhar(w, d, p.estado(), p.semente(), r);
			default -> Estabelecimentos.desenhar(p.tipo(), w, d, p.andares(), p.estado(), p.semente(), r);
		};
	}

	// ----------------------------------------------------------------------------------- a casa
	/**
	 * A CASA (1 ou 2 andares): quintal na frente, às vezes muro ou grade com portão; telhado de duas
	 * águas com telha (60%) ou laje com mureta; janelas simples, duplas ou altas; varanda, chaminé,
	 * ar-condicionado na parede, uma parede por dentro e, com 2 andares, a escada.
	 */
	private static Desenho casa(int w, int d, int andares, double estado, SplittableRandom r) {
		int frente = Math.min(1 + r.nextInt(3), d - 7);
		int lado = w >= 11 ? 1 : 0;
		int fundo = d - frente >= 9 ? r.nextInt(2) : 0;
		int bx0 = lado;
		int bx1 = w - 1 - lado;
		int bz0 = Math.max(0, frente);
		int bz1 = d - 1 - fundo;
		if (andares >= 2 && bz1 - bz0 < 7) {
			andares = 1;
		}
		boolean duasAguas = r.nextDouble() < 0.6;
		boolean cumeeiraEmX = r.nextBoolean();
		int topo = andares * A;
		Volume v = new Volume(w, topo + Math.max(bx1 - bx0, bz1 - bz0) / 2 + 5, d);
		quintal(v, w, d);
		corpo(v, bx0, bz0, bx1, bz1, topo, r.nextDouble() < 0.35);
		for (int k = 1; k < andares; k++) {
			laje(v, bx0, bz0, bx1, bz1, k * A, null);
		}
		janelas(v, r, bx0, bz0, bx1, bz1, andares, r.nextInt(3), estado);
		int meio = (bx0 + bx1) / 2;
		boolean portaLarga = bx1 - bx0 >= 8 && r.nextBoolean();
		porta(v, meio, bz0, portaLarga);
		if (bz0 >= 2 && r.nextDouble() < 0.35) {
			// a varanda: dois postes e a laje de telha sobre a porta
			int xa = meio - 1;
			int xb = meio + (portaLarga ? 2 : 1);
			for (int y = 1; y <= 2; y++) {
				v.por(xa, y, bz0 - 1, Peca.PILAR);
				v.por(xb, y, bz0 - 1, Peca.PILAR);
			}
			for (int x = xa; x <= xb; x++) {
				v.por(x, 3, bz0 - 1, Peca.TELHA_LAJE);
			}
		}
		int cobertura;
		if (duasAguas) {
			cobertura = duasAguas(v, bx0, bz0, bx1, bz1, topo, cumeeiraEmX);
			if (r.nextDouble() < 0.35) {
				// a chaminé, do térreo até passar do telhado
				int cx = bx1 - 1;
				int cz = bz1 - 1;
				for (int y = 1; y <= cobertura + 1; y++) {
					v.por(cx, y, cz, Peca.CHAMINE);
				}
			}
		} else {
			lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
			cobertura = topo + 1;
			if (r.nextDouble() < 0.3) {
				v.por(bx1 - 1, topo + 1, bz1 - 1, Peca.AR_CONDICIONADO);
			}
		}
		if (andares >= 2) {
			escadaria(v, bx0 + 1, bz1 - 2, 0, -1, 1, 0, andares - 1);
		}
		if (bz1 - bz0 >= 7 && bx1 - bx0 >= 5 && r.nextDouble() < 0.5) {
			// uma parede por dentro (a sala e o quarto), com a passagem no meio e longe da escada
			int pz = (bz0 + bz1) / 2 - 1;
			for (int x = bx0 + 3; x < bx1; x++) {
				for (int y = 1; y < A; y++) {
					v.por(x, y, pz, x == meio + 1 && y <= 2 ? Peca.AR : Peca.PAREDE);
				}
			}
		}
		if (lado >= 1 && r.nextDouble() < 0.25) {
			v.por(bx1 + 1, 3, (bz0 + bz1) / 2, Peca.AR_CONDICIONADO);
		}
		muroDoLote(v, w, d, bx0, bz0, bx1, bz1, meio, portaLarga, r);
		return new Desenho(v, false);
	}

	// --------------------------------------------------------------------------------- o sobrado
	/**
	 * O SOBRADO (2 a 4 andares) de estrutura de concreto: pilares a cada 3 ou 4 blocos, faixas de
	 * concreto na altura das lajes, janelas em faixa, em pares ou simples; às vezes sacadas com grade,
	 * loja no térreo (vitrine), ar-condicionado na fachada. A escada em zigue-zague vai até a laje,
	 * com a casinha da escada; em cima, caixa d'água, ar-condicionado e antena.
	 */
	private static Desenho sobrado(int w, int d, int andares, double estado, SplittableRandom r) {
		boolean sacadas = d >= 10 && r.nextDouble() < 0.45;
		int frente = sacadas ? 2 : 1;
		int lado = w >= 12 ? r.nextInt(2) : 0;
		int fundo = d - frente >= 10 ? 1 : 0;
		int bx0 = lado;
		int bx1 = w - 1 - lado;
		int bz0 = frente;
		int bz1 = d - 1 - fundo;
		int vao = 3 + r.nextInt(2);
		boolean faixa = r.nextDouble() < 0.6;
		boolean loja = r.nextDouble() < 0.35;
		int padrao = r.nextInt(3);
		int topo = andares * A;
		Volume v = new Volume(w, topo + 7, d);
		quintal(v, w, d);
		corpo(v, bx0, bz0, bx1, bz1, topo, false);
		// os pilares e as faixas na fachada
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				if (!borda) {
					continue;
				}
				boolean pilar = linha(x, bx0, bx1, vao) && linha(z, bz0, bz1, vao);
				for (int y = 1; y <= topo; y++) {
					if (pilar) {
						v.por(x, y, z, Peca.PILAR);
					} else if (y % A == 0 && faixa) {
						v.por(x, y, z, Peca.FAIXA);
					}
				}
			}
		}
		for (int k = 1; k <= andares; k++) {
			laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
		}
		janelasEntrePilares(v, r, bx0, bz0, bx1, bz1, andares, vao, padrao, estado, loja);
		int meio = (bx0 + bx1) / 2;
		if (loja) {
			// a vitrine do térreo: vidro entre os pilares da frente e a entrada larga no meio
			for (int x = bx0 + 1; x < bx1; x++) {
				if (linha(x, bx0, bx1, vao)) {
					continue;
				}
				for (int y = 1; y <= 3; y++) {
					v.por(x, y, bz0, Math.abs(x - meio) <= 1 && y <= 2 ? Peca.AR : vidro(r, true, estado));
				}
			}
		} else {
			porta(v, meio, bz0, bx1 - bx0 >= 9);
		}
		if (sacadas) {
			for (int k = 1; k < andares; k++) {
				for (int x0 = bx0; x0 < bx1; x0 += vao) {
					if (((x0 - bx0) / vao + k) % 2 != 0) {
						continue;
					}
					int x1 = Math.min(bx1, x0 + vao);
					for (int x = x0 + 1; x < x1; x++) {
						v.por(x, k * A, bz0 - 1, Peca.LAJE);
						v.por(x, k * A + 1, bz0 - 1, Peca.GRADE_X);
						v.por(x, k * A + 1, bz0, Peca.AR);
						v.por(x, k * A + 2, bz0, Peca.AR);
					}
				}
			}
		}
		if (r.nextDouble() < 0.4) {
			for (int k = 1; k < andares; k++) {
				int x = bx0 + 1 + r.nextInt(Math.max(1, bx1 - bx0 - 1));
				v.porSeVazio(x, k * A + 1, bz0 - 1, Peca.AR_CONDICIONADO);
			}
		}
		// a mureta antes da escada: a escada abre a laje do alto, e nada pode fechar o buraco depois
		lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		// a escada em zigue-zague até a laje, e a casinha dela em cima
		boolean aoLongoDeZ = bz1 - bz0 >= 7;
		int[] escada = aoLongoDeZ ? new int[] {bx0 + 1, bz1 - 2, 0, -1, 1, 0} : new int[] {bx1 - 2, bz1 - 1, -1, 0, 0, -1};
		escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		int[] casinha = casinha(v, escada, andares, topo);
		// o que fica na laje, fora da casinha
		if (r.nextDouble() < 0.5) {
			caixaDagua(v, bx1 - 3, bz0 + 1, topo, casinha);
		}
		if (r.nextDouble() < 0.4) {
			for (int n = 0; n < 1 + r.nextInt(3); n++) {
				int x = bx0 + 2 + r.nextInt(Math.max(1, bx1 - bx0 - 3));
				int z = bz0 + 1 + r.nextInt(Math.max(1, bz1 - bz0 - 2));
				if (!dentroDe(casinha, x, z)) {
					v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
				}
			}
		}
		if (r.nextDouble() < 0.25 && !dentroDe(casinha, bx1 - 1, bz1 - 1)) {
			for (int y = topo + 1; y <= topo + 4; y++) {
				v.por(bx1 - 1, y, bz1 - 1, Peca.VERGALHAO);
			}
		}
		if (bx1 - bx0 >= 8) {
			// a parede entre os apartamentos, com a porta de cada andar, longe da escada
			int px = aoLongoDeZ ? bx0 + 4 + (bx1 - bx0 - 4) / 2 : (bx0 + bx1) / 2;
			for (int k = 0; k < andares; k++) {
				for (int z = bz0 + 1; z < bz1; z++) {
					for (int y = k * A + 1; y < (k + 1) * A; y++) {
						if (!v.em(px, y, z).escada()) {
							v.por(px, y, z, z == bz0 + 2 && y <= k * A + 2 ? Peca.AR : Peca.PAREDE);
						}
					}
				}
			}
		}
		return new Desenho(v, true);
	}

	// ------------------------------------------------------------------------------- o esqueleto
	/**
	 * O ESQUELETO: só a estrutura de concreto, pilares em grade (também por dentro) e lajes com
	 * buracos; algumas paredes de enchimento nos andares de baixo, a escada e os vergalhões para fora
	 * no alto dos pilares.
	 */
	private static Desenho esqueleto(int w, int d, int andares, SplittableRandom r) {
		int bx0 = w >= 11 ? 1 : 0;
		int bx1 = w - 1 - bx0;
		int bz0 = 1;
		int bz1 = d - 1 - (d >= 10 ? 1 : 0);
		int vao = 3 + r.nextInt(2);
		int topo = andares * A;
		Volume v = new Volume(w, topo + 4, d);
		quintal(v, w, d);
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				v.por(x, 0, z, borda ? Peca.BASE : Peca.PISO);
				for (int y = 1; y <= topo; y++) {
					v.por(x, y, z, Peca.AR);
				}
				if (linha(x, bx0, bx1, vao) && linha(z, bz0, bz1, vao)) {
					for (int y = 1; y <= topo; y++) {
						v.por(x, y, z, Peca.PILAR);
					}
					for (int y = topo + 1; y <= topo + 1 + r.nextInt(2); y++) {
						v.por(x, y, z, Peca.VERGALHAO);
					}
				}
			}
		}
		for (int k = 1; k <= andares; k++) {
			laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz0; z <= bz1; z++) {
					if (v.em(x, k * A, z) == Peca.LAJE && r.nextDouble() < 0.15) {
						v.por(x, k * A, z, Peca.AR);
					}
				}
			}
		}
		// paredes de tijolo começadas nos andares de baixo
		for (int k = 0; k < Math.min(2, andares); k++) {
			for (int x = bx0 + 1; x < bx1; x++) {
				if (!linha(x, bx0, bx1, vao) && r.nextDouble() < 0.3) {
					for (int y = k * A + 1; y < (k + 1) * A - r.nextInt(2); y++) {
						v.por(x, y, bz1, Peca.PAREDE);
					}
				}
			}
		}
		boolean aoLongoDeZ = bz1 - bz0 >= 7;
		int[] escada = aoLongoDeZ ? new int[] {bx0 + 1, bz1 - 2, 0, -1, 1, 0} : new int[] {bx1 - 2, bz1 - 1, -1, 0, 0, -1};
		escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares - 1);
		return new Desenho(v, true);
	}

	// ------------------------------------------------------------------------------------ o muro
	/** O que sobrou de uma casa derrubada: o contorno baixo com falhas, o piso, entulho e, às vezes, a chaminé de pé. */
	private static Desenho muro(int w, int d, double estado, SplittableRandom r) {
		Volume v = new Volume(w, 7, d);
		quintal(v, w, d);
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = 1 + r.nextInt(2);
		int bz1 = d - 2;
		int altura = estado > 0.5 ? 2 : 1;
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				v.por(x, 0, z, borda ? Peca.BASE : Peca.PISO);
				if (borda && r.nextDouble() > 0.3) {
					for (int y = 1; y <= altura - (r.nextDouble() < 0.3 ? 1 : 0); y++) {
						v.por(x, y, z, r.nextDouble() < 0.3 ? Peca.PAREDE_GASTA : Peca.PAREDE);
					}
				} else if (!borda && r.nextDouble() < 0.3) {
					v.por(x, 1, z, Peca.ENTULHO);
					if (r.nextDouble() < 0.25) {
						v.por(x, 2, z, Peca.ENTULHO_LAJE);
					}
				}
			}
		}
		if (r.nextDouble() < 0.3) {
			for (int y = 1; y <= 3 + r.nextInt(3); y++) {
				v.por(bx1 - 1, y, bz1 - 1, Peca.CHAMINE);
			}
		}
		return new Desenho(v, false);
	}

	// ----------------------------------------------------------------------------------- a praça
	/** A PRAÇA: calçada com placas quebradas, o monumento no meio, bancos, canteiros com árvore morta e postes nos cantos. */
	private static Desenho praca(int w, int d, SplittableRandom r) {
		Volume v = new Volume(w, 8, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.08 ? Peca.ENTULHO : Peca.CALCADA);
			}
		}
		int cx = w / 2;
		int cz = d / 2;
		for (int x = cx - 1; x <= cx + 1; x++) {
			for (int z = cz - 1; z <= cz + 1; z++) {
				v.por(x, 1, z, Peca.BASE);
			}
		}
		int alturaDoMonumento = 2 + r.nextInt(3);
		for (int y = 2; y < 2 + alturaDoMonumento; y++) {
			v.por(cx, y, cz, Peca.PILAR);
		}
		v.por(cx, 2 + alturaDoMonumento, cz, r.nextBoolean() ? Peca.CHAPA : Peca.PILAR);
		// os bancos (escadas viradas para o monumento) e os canteiros
		int raio = Math.min(cx, cz) - 3;
		v.por(cx, 1, cz - raio, Peca.ESCADA_S);
		v.por(cx, 1, cz + raio, Peca.ESCADA_N);
		v.por(cx - raio, 1, cz, Peca.ESCADA_L);
		v.por(cx + raio, 1, cz, Peca.ESCADA_O);
		int[][] canteiros = {{cx - raio + 1, cz - raio + 1}, {cx + raio - 1, cz + raio - 1}, {cx - raio + 1, cz + raio - 1}, {cx + raio - 1, cz - raio + 1}};
		for (int[] c : canteiros) {
			if (r.nextDouble() < 0.7) {
				for (int y = 1; y <= 1 + r.nextInt(3); y++) {
					v.por(c[0], y, c[1], Peca.TRONCO);
				}
			}
		}
		int[][] postes = {{1, 1}, {w - 2, 1}, {1, d - 2}, {w - 2, d - 2}};
		for (int[] c : postes) {
			double s = r.nextDouble();
			int altura = s < 0.5 ? 5 : s < 0.8 ? 2 : 0;
			if (altura == 2) {
				// o partido: o alto rasgado, com as lascas (as juntas do poste, 07/10/2026); o lado delas sai do lugar e do
				// tamanho da praça, sem sortear (o resto do desenho não muda)
				Estabelecimentos.postePartido(v, c[0], c[1], altura, (c[0] * 7 + c[1] * 13 + w * 3 + d) & 3);
				continue;
			}
			for (int y = 1; y <= altura; y++) {
				v.por(c[0], y, c[1], Peca.POSTE);
			}
			if (altura == 5) {
				v.por(c[0], 6, c[1], Peca.LUMINARIA);
			}
		}
		return new Desenho(v, false);
	}

	// ------------------------------------------------------------------------------ as partes
	/** O chão do lote todo (o quintal, nivelado). */
	static void quintal(Volume v, int w, int d) {
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, Peca.CHAO);
			}
		}
	}

	/** O corpo: o piso, o ar de dentro e as paredes do contorno (os cantos são pilares; o rodapé, a primeira fileira de base). */
	static void corpo(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, boolean rodape) {
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				boolean canto = (x == bx0 || x == bx1) && (z == bz0 || z == bz1);
				v.por(x, 0, z, borda ? Peca.BASE : Peca.PISO);
				for (int y = 1; y <= topo; y++) {
					v.por(x, y, z, !borda ? Peca.AR : canto ? Peca.PILAR : y == 1 && rodape ? Peca.BASE : Peca.PAREDE);
				}
			}
		}
	}

	/** A laje no nível y, por dentro do contorno; com 'vao', nas linhas dos pilares ela leva viga. */
	static void laje(Volume v, int bx0, int bz0, int bx1, int bz1, int y, int[] vao) {
		for (int x = bx0 + 1; x < bx1; x++) {
			for (int z = bz0 + 1; z < bz1; z++) {
				Peca peca = Peca.LAJE;
				if (vao != null) {
					if (linha(z, bz0, bz1, vao[0])) {
						peca = Peca.LAJE_VIGA_X;
					} else if (linha(x, bx0, bx1, vao[0])) {
						peca = Peca.LAJE_VIGA_Z;
					}
				}
				v.por(x, y, z, peca);
			}
		}
	}

	/** Está numa linha de pilares? (a cada 'vao' a partir de a, e sempre em b) */
	static boolean linha(int c, int a, int b, int vao) {
		return c == a || c == b || (c - a) % vao == 0;
	}

	/** A laje do alto e a mureta em volta (com falhas). */
	static void lajeComMureta(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, SplittableRandom r) {
		for (int x = bx0 + 1; x < bx1; x++) {
			for (int z = bz0 + 1; z < bz1; z++) {
				if (v.em(x, topo, z) == Peca.AR) {
					v.por(x, topo, z, Peca.TELHADO);
				}
			}
		}
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				if (borda && r.nextDouble() > 0.12) {
					v.porSeVazio(x, topo + 1, z, Peca.PAREDE);
				}
			}
		}
	}

	/** Telhado de duas águas com telha, sobre as paredes; devolve a altura da cumeeira. */
	static int duasAguas(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, boolean cumeeiraEmX) {
		int cumeeira = topo;
		int comprimento = cumeeiraEmX ? bz1 - bz0 : bx1 - bx0;
		for (int i = 0; i <= comprimento; i++) {
			int sobe = Math.min(i, comprimento - i);
			int y = topo + 1 + sobe;
			boolean meio = i * 2 == comprimento;
			Peca telha = meio ? Peca.TELHA : i * 2 < comprimento ? (cumeeiraEmX ? Peca.TELHA_S : Peca.TELHA_L)
					: (cumeeiraEmX ? Peca.TELHA_N : Peca.TELHA_O);
			int outroInicio = cumeeiraEmX ? bx0 : bz0;
			int outroFim = cumeeiraEmX ? bx1 : bz1;
			for (int j = outroInicio; j <= outroFim; j++) {
				int x = cumeeiraEmX ? j : bx0 + i;
				int z = cumeeiraEmX ? bz0 + i : j;
				v.por(x, y, z, telha);
				boolean empena = j == outroInicio || j == outroFim;
				for (int yy = topo + 1; yy < y; yy++) {
					v.por(x, yy, z, empena ? Peca.PAREDE : Peca.AR);
				}
			}
			cumeeira = Math.max(cumeeira, y);
		}
		// o forro do último andar
		laje(v, bx0, bz0, bx1, bz1, topo, null);
		return cumeeira;
	}

	/** A porta da frente (1 ou 2 de largura, 2 de altura). */
	static void porta(Volume v, int meio, int bz0, boolean larga) {
		for (int y = 1; y <= 2; y++) {
			v.por(meio, y, bz0, Peca.AR);
			if (larga) {
				v.por(meio + 1, y, bz0, Peca.AR);
			}
		}
	}

	/** O vidro de uma janela: inteiro e sujo, quebrado ou sem nada (os inteiros sobram mais nos prédios inteiros). */
	static Peca vidro(SplittableRandom r, boolean paredeEmX, double estado) {
		double s = r.nextDouble();
		double inteiro = 0.12 + 0.3 * estado;
		if (s < inteiro) {
			return paredeEmX ? Peca.VIDRO_X : Peca.VIDRO_Z;
		}
		if (s < inteiro + 0.35) {
			return paredeEmX ? Peca.VIDRO_QUEBRADO_X : Peca.VIDRO_QUEBRADO_Z;
		}
		return Peca.AR;
	}

	/** As janelas da casa nas quatro paredes: 0 simples (1 a cada 3), 1 duplas (2 por 2), 2 altas (1 a cada 2, 2 de altura). */
	static void janelas(Volume v, SplittableRandom r, int bx0, int bz0, int bx1, int bz1, int andares, int padrao, double estado) {
		for (int k = 0; k < andares; k++) {
			for (int lado = 0; lado < 4; lado++) {
				boolean emX = lado < 2;
				int comprimento = emX ? bx1 - bx0 : bz1 - bz0;
				for (int u = 1; u < comprimento; u++) {
					boolean abre = switch (padrao) {
						case 0 -> u % 3 == 2;
						case 1 -> u % 4 == 1 || u % 4 == 2;
						default -> u % 2 == 1;
					};
					if (!abre) {
						continue;
					}
					int x = emX ? bx0 + u : (lado == 2 ? bx0 : bx1);
					int z = emX ? (lado == 0 ? bz0 : bz1) : bz0 + u;
					Peca vidro = vidro(r, emX, estado);
					for (int y = k * A + 2; y <= k * A + (padrao == 0 ? 2 : 3); y++) {
						v.por(x, y, z, vidro);
					}
				}
			}
		}
	}

	/** As janelas do sobrado, entre os pilares: 0 em faixa, 1 em pares, 2 simples; o térreo da loja fica de fora. */
	static void janelasEntrePilares(Volume v, SplittableRandom r, int bx0, int bz0, int bx1, int bz1, int andares, int vao, int padrao,
			double estado, boolean loja) {
		for (int k = 0; k < andares; k++) {
			for (int lado = 0; lado < 4; lado++) {
				if (k == 0 && lado == 0 && loja) {
					continue;
				}
				boolean emX = lado < 2;
				int inicio = emX ? bx0 : bz0;
				int fim = emX ? bx1 : bz1;
				for (int c = inicio + 1; c < fim; c++) {
					if (linha(c, inicio, fim, vao)) {
						continue;
					}
					int u = (c - inicio) % vao;
					boolean abre = switch (padrao) {
						case 0 -> true;
						case 1 -> u == 1 || u == vao - 1;
						default -> u == vao / 2;
					};
					if (!abre) {
						continue;
					}
					int x = emX ? c : (lado == 2 ? bx0 : bx1);
					int z = emX ? (lado == 0 ? bz0 : bz1) : c;
					Peca vidro = vidro(r, emX, estado);
					for (int y = k * A + 2; y <= k * A + 3; y++) {
						v.por(x, y, z, vidro);
					}
				}
			}
		}
	}

	/**
	 * Um lance de escada: 4 degraus de (x0, z0) andando (dx, dz), do nível 'base' ao de cima; abre a
	 * laje de cima sobre os 3 primeiros degraus (o 4º já é o nível da laje).
	 */
	static void lance(Volume v, int x0, int z0, int dx, int dz, int base) {
		Peca degrau = dz < 0 ? Peca.ESCADA_N : dz > 0 ? Peca.ESCADA_S : dx > 0 ? Peca.ESCADA_L : Peca.ESCADA_O;
		for (int k = 1; k <= A; k++) {
			int x = x0 + dx * (k - 1);
			int z = z0 + dz * (k - 1);
			v.por(x, base + k, z, degrau);
			if (k < A) {
				v.por(x, base + A, z, Peca.AR);
				for (int y = base + k + 1; y < base + A; y++) {
					v.por(x, y, z, Peca.AR);
				}
			}
		}
	}

	/**
	 * A escada em zigue-zague: os lances pares sobem de (x0, z0) andando (dx, dz); os ímpares, na raia
	 * ao lado (ox, oz), voltam no sentido contrário. Cada lance começa ao lado de onde o anterior chegou.
	 */
	static void escadaria(Volume v, int x0, int z0, int dx, int dz, int ox, int oz, int lances) {
		for (int f = 0; f < lances; f++) {
			if (f % 2 == 0) {
				lance(v, x0, z0, dx, dz, f * A);
			} else {
				lance(v, x0 + ox + dx * (A - 1), z0 + oz + dz * (A - 1), -dx, -dz, f * A);
			}
		}
	}

	/** A casinha da escada na laje, em volta das duas raias; devolve o retângulo dela (x0, z0, x1, z1). */
	static int[] casinha(Volume v, int[] escada, int andares, int topo) {
		int xa = Math.min(escada[0], escada[0] + escada[4] + escada[2] * (A - 1));
		int xb = Math.max(escada[0], escada[0] + escada[4] + escada[2] * (A - 1));
		int za = Math.min(escada[1], escada[1] + escada[5] + escada[3] * (A - 1));
		int zb = Math.max(escada[1], escada[1] + escada[5] + escada[3] * (A - 1));
		int x0 = xa - 1;
		int x1 = xb + 1;
		int z0 = za - 1;
		int z1 = zb + 1;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				for (int y = topo + 1; y <= topo + 3; y++) {
					if (borda) {
						v.por(x, y, z, Peca.PAREDE);
					} else if (!v.em(x, y, z).escada()) {
						v.por(x, y, z, Peca.AR);
					}
				}
				v.por(x, topo + 4, z, Peca.TELHADO);
			}
		}
		// a porta da casinha, para o lado de dentro da laje
		boolean aoLongoDeZ = escada[3] != 0;
		int px = aoLongoDeZ ? x1 : (x0 + x1) / 2;
		int pz = aoLongoDeZ ? (z0 + z1) / 2 : z0;
		v.por(px, topo + 1, pz, Peca.AR);
		v.por(px, topo + 2, pz, Peca.AR);
		return new int[] {x0, z0, x1, z1};
	}

	static boolean dentroDe(int[] ret, int x, int z) {
		return ret != null && x >= ret[0] - 1 && x <= ret[2] + 1 && z >= ret[1] - 1 && z <= ret[3] + 1;
	}

	/** A caixa d'água: 4 pernas de aço e o tanque de chapa 2×2×2 em cima. */
	static void caixaDagua(Volume v, int x0, int z0, int topo, int[] casinha) {
		for (int x = x0; x <= x0 + 1; x++) {
			for (int z = z0; z <= z0 + 1; z++) {
				if (dentroDe(casinha, x, z)) {
					return;
				}
			}
		}
		for (int x = x0; x <= x0 + 1; x++) {
			for (int z = z0; z <= z0 + 1; z++) {
				v.por(x, topo + 1, z, Peca.VIGA_Y);
				v.por(x, topo + 2, z, Peca.CHAPA);
				v.por(x, topo + 3, z, Peca.CHAPA);
			}
		}
	}

	/** O muro do lote (30%), a grade (20%) ou nada, com o portão na frente da porta. */
	private static void muroDoLote(Volume v, int w, int d, int bx0, int bz0, int bx1, int bz1, int meio, boolean portaLarga, SplittableRandom r) {
		double s = r.nextDouble();
		if (s >= 0.5) {
			return;
		}
		boolean grade = s < 0.2;
		int altura = !grade && r.nextBoolean() ? 2 : 1;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				boolean noCorpo = x >= bx0 && x <= bx1 && z >= bz0 && z <= bz1;
				boolean portao = z == 0 && (x == meio || (portaLarga && x == meio + 1) || x == meio - 1);
				if (!borda || noCorpo || portao || r.nextDouble() < 0.1) {
					continue;
				}
				if (grade) {
					v.por(x, 1, z, Peca.BASE);
					v.por(x, 2, z, z == 0 || z == d - 1 ? Peca.GRADE_X : Peca.GRADE_Z);
				} else {
					for (int y = 1; y <= altura; y++) {
						v.por(x, y, z, Peca.BASE);
					}
				}
			}
		}
	}

	// ------------------------------------------------------------------------------ o estrago
	/** O estrago do prédio, no sistema do lote (ver a doc da classe). */
	static void estragar(Volume v, Predio p, List<Explosao> explosoes, boolean armacao, SplittableRandom r) {
		estragar(v, p, explosoes, armacao, r, false);
	}

	/**
	 * O estrago; 'semAlto' (M4A2h-b: o prédio com golpe da queda) desliga o alto que cai do sorteio dele (o plano, 3.5, e a crítica, 17: senão o
	 * golpe a 80 blocos cairia num alto que o sorteio já tirou). As feridas e o desabamento de um lado ficam (o plano lê o mesmo desabamento).
	 */
	static void estragar(Volume v, Predio p, List<Explosao> explosoes, boolean armacao, SplittableRandom r, boolean semAlto) {
		double estado = p.estado();
		int alto = 0;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida()) {
						alto = y;
					}
				}
			}
		}
		// 1. o alto que caiu: a borda irregular por um ruído suave. O estabelecimento de 1 andar não perde o
		// alto (sumiria a cobertura do posto, a faixa do mercado): perde pedaços do teto
		boolean umAndar = p.tipo().estabelecimento() && p.andares() <= 1;
		boolean aberto = p.tipo() == Tipo.MURO || p.tipo() == Tipo.PARQUE || p.tipo() == Tipo.ESTACIONAMENTO;
		// no prédio de andares, o alto cai pelo sorteio (nem todos), e o aço acima do corte vai só de 4 a 14
		// blocos; dali para cima, caiu tudo. Nos outros, cai o alto de todos abaixo do estado 0,6.
		Estrago estrago = estrago(p);
		boolean cortaOAlto = !semAlto && (estrago != null ? estrago.alto() : estado < 0.6);
		if (cortaOAlto && !aberto && !umAndar) {
			double base = alto * (0.35 + 0.9 * Math.min(estado, 0.7));
			double[][] ruido = ruido(v.largura, v.profundidade, r);
			double[][] aco = estrago != null ? ruido(v.largura, v.profundidade, r) : null;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					double corte = base + (ruido[x][z] - 0.5) * alto * 0.5 * (1 - estado);
					double fimDoAco = aco == null ? Double.MAX_VALUE : corte + 4 + 10 * aco[x][z];
					for (int y = Math.max(1, (int) Math.ceil(corte)); y < v.altura; y++) {
						if (y > fimDoAco) {
							v.por(x, y, z, Peca.AR);
						} else {
							cortar(v, x, y, z, armacao, r);
						}
					}
				}
			}
		}
		if (estado < 0.6 && umAndar) {
			double[][] mancha = ruido(v.largura, v.profundidade, r);
			double limite = (0.6 - estado) * 0.9;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					if (mancha[x][z] >= limite) {
						continue;
					}
					for (int y = 3; y < v.altura; y++) {
						if (cobertura(v.em(x, y, z))) {
							v.por(x, y, z, Peca.AR);
						}
					}
				}
			}
		}
		// 1b. as feridas em qualquer andar e o desabamento de um lado (prédio de andares)
		int[] caixa = estrago == null ? null : caixaDoCorpo(v);
		if (caixa != null) {
			for (Ferida f : estrago.feridas()) {
				ferir(v, f, caixa, p.andares(), armacao, r);
			}
			if (estrago.desabamento() != null) {
				desabarUmLado(v, estrago.desabamento(), caixa, armacao, r);
			}
		}
		// 2. as explosões: no miolo, tudo; na casca, o concreto (fica o aço)
		for (Explosao e : explosoes) {
			double ex = e.x() - p.x0();
			double ey = e.y() - p.piso();
			double ez = e.z() - p.z0();
			// a explosão que não alcança a caixa do prédio fica de fora (a metrópole tem dezenas delas)
			double fx = Math.max(0, Math.max(-ex, ex - v.largura));
			double fy = Math.max(0, Math.max(-ey, ey - v.altura));
			double fz = Math.max(0, Math.max(-ez, ez - v.profundidade));
			if (fx * fx + fy * fy + fz * fz >= e.raio() * e.raio()) {
				continue;
			}
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int y = 1; y < v.altura; y++) {
						double dist = Math.sqrt((x + 0.5 - ex) * (x + 0.5 - ex) + (y + 0.5 - ey) * (y + 0.5 - ey) + (z + 0.5 - ez) * (z + 0.5 - ez));
						if (dist < e.raio() * 0.7) {
							if (v.em(x, y, z).solida()) {
								v.por(x, y, z, Peca.AR);
							}
						} else if (dist < e.raio()) {
							cortar(v, x, y, z, armacao, r);
						}
					}
				}
			}
		}
		// 3. buracos, paredes gastas e os ferros para fora no alto dos pilares cortados
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca peca = v.em(x, y, z);
					if (peca == Peca.PAREDE) {
						double s = r.nextDouble();
						if (s < (1 - estado) * 0.06) {
							v.por(x, y, z, Peca.AR);
						} else if (s < 0.2 + (1 - estado) * 0.3) {
							v.por(x, y, z, Peca.PAREDE_GASTA);
						}
					} else if ((peca == Peca.LAJE || peca == Peca.TELHADO) && r.nextDouble() < (1 - estado) * 0.12) {
						v.por(x, y, z, Peca.AR);
					} else if (painel(peca) && r.nextDouble() < (1 - estado) * 0.06) {
						v.por(x, y, z, Peca.AR);
					} else if (armacao && peca == Peca.PILAR && v.em(x, y + 1, z) == Peca.AR && y >= A && r.nextDouble() < 0.6) {
						for (int k = 1; k <= 1 + r.nextInt(2); k++) {
							if (v.em(x, y + k, z) == Peca.AR) {
								v.por(x, y + k, z, Peca.VERGALHAO);
							}
						}
					}
				}
			}
		}
	}

	// ------------------------------------------------------------------- o estrago do prédio de andares
	/**
	 * O sorteio do estrago de um prédio de andares (torre, edifício ou esqueleto de 4 andares ou mais).
	 * Ajuste do dono no M3c3 (06/10/2026): o aço não pode aparecer em todas as torres nem só no alto, "em
	 * literalmente qualquer andar"; um índice de destruição de 0 a 1 por prédio; e, "não muito
	 * frequentemente, mas também não tão raro a ponto de nunca ver", um prédio "que metade dele caiu", com
	 * o entulho no meio da rua. O índice de destruição é 1 − estado (o estado já é sorteado para cada
	 * prédio em volta do da cidade). Proposta do agente, para o dono ajustar pelas fotos:
	 * - o ALTO cai (fica o aço acima do corte): chance 1,1 × índice − 0,1, até 75%;
	 * - as FERIDAS (0,3 + 2,2 × índice, em média): de 1 a 3 andares de uma fachada, num andar qualquer,
	 *   perdem o concreto até 2 a 6 blocos para dentro (às vezes dobrando a quina); ficam as vigas, e os
	 *   andares de cima seguem presos no aço e no resto do prédio;
	 * - o DESABAMENTO de um lado (6 andares ou mais; chance 0,16 × índice − 0,01, até 15%): de 30% a 65%
	 *   do prédio, do lado da frente (60%) ou de um dos lados, cai a partir de um andar dos 70% de baixo,
	 *   com a quebra inclinada; o aço fica para fora na borda, e o entulho faz um monte no pé, que sai
	 *   do lote e entra na rua (Construcao).
	 * Sai de um sorteio próprio do prédio (não do desenho): a Construcao refaz o mesmo para o monte.
	 */
	record Estrago(boolean alto, List<Ferida> feridas, Desabamento desabamento) {
	}

	/** Uma ferida: a fachada (0 norte, 1 leste, 2 sul, 3 oeste), se dobra a quina, a altura (0 a 1), os andares, onde e o fundo. */
	record Ferida(int lado, boolean quina, double andar, int andares, double inicio, double comprimento, int fundo) {
	}

	/**
	 * O desabamento de um lado: a fachada (0 norte, 1 leste, 2 sul, 3 oeste), a fração do prédio que
	 * caiu, o andar da quebra, a inclinação dela (em andares) e o monte de entulho no pé, no mundo: o
	 * segmento ao longo da borda do lote, o raio e a altura.
	 */
	public record Desabamento(int lado, double fracao, int andar, double inclinacao, double ax, double az, double bx, double bz,
			double raio, double altura, long semente) {
		/** A altura do monte em (x, z), no mundo: mais alto perto da fachada, irregular; 0 longe dele. */
		public double monte(double x, double z) {
			double vx = this.bx - this.ax;
			double vz = this.bz - this.az;
			double tamanho = vx * vx + vz * vz;
			double u = tamanho == 0 ? 0 : Math.max(0, Math.min(1, ((x - this.ax) * vx + (z - this.az) * vz) / tamanho));
			double d = Math.hypot(x - (this.ax + vx * u), z - (this.az + vz * u));
			if (d >= this.raio) {
				return 0;
			}
			long h = Povoados.mistura(this.semente ^ (long) Math.floor(x) * 0x632BE59BD9B4E019L ^ (long) Math.floor(z) * 0x9E3779B97F4A7C15L);
			return this.altura * Math.pow(1 - d / this.raio, 1.3) * (0.7 + 0.6 * ((h >>> 11) * 0x1.0p-53));
		}

		/** O monte encosta no retângulo [x0, x1] × [z0, z1]? */
		public boolean encosta(int x0, int z0, int x1, int z1) {
			return Math.min(this.ax, this.bx) - this.raio <= x1 + 1 && Math.max(this.ax, this.bx) + this.raio >= x0
					&& Math.min(this.az, this.bz) - this.raio <= z1 + 1 && Math.max(this.az, this.bz) + this.raio >= z0;
		}
	}

	/** O sorteio do estrago do prédio de andares (ver Estrago); null para os outros, que seguem a regra do alto abaixo de 0,6. */
	static Estrago estrago(Predio p) {
		boolean deAndares = (p.tipo() == Tipo.TORRE || p.tipo() == Tipo.EDIFICIO || p.tipo() == Tipo.ESQUELETO) && p.andares() >= 4;
		if (!deAndares) {
			return null;
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ 0x0E57_2A60L));
		double indice = 1 - p.estado();
		boolean alto = q.nextDouble() < Math.max(0, Math.min(0.75, 1.1 * indice - 0.1));
		int quantas = (int) Math.floor(0.3 + 2.2 * indice + q.nextDouble());
		List<Ferida> feridas = new ArrayList<>();
		for (int k = 0; k < quantas; k++) {
			feridas.add(new Ferida(q.nextInt(4), q.nextDouble() < 0.35, q.nextDouble(), 1 + q.nextInt(3), q.nextDouble(),
					0.25 + 0.45 * q.nextDouble(), 2 + q.nextInt(5)));
		}
		Desabamento desabamento = null;
		if (p.andares() >= 6 && q.nextDouble() < Math.max(0, Math.min(0.15, 0.16 * indice - 0.01))) {
			int frente = switch (p.frente()) {
				case NORTE -> 0;
				case LESTE -> 1;
				case SUL -> 2;
				case OESTE -> 3;
			};
			double s = q.nextDouble();
			int lado = s < 0.6 ? frente : s < 0.8 ? (frente + 1) & 3 : (frente + 3) & 3;
			double fracao = 0.3 + 0.35 * q.nextDouble();
			int andar = 1 + q.nextInt(Math.max(1, (int) (p.andares() * 0.7) - 1));
			double inclinacao = 0.5 + 2 * q.nextDouble();
			int caidos = p.andares() - andar;
			double raio = Math.max(4, Math.min(10, 3 + caidos * 0.5));
			double altura = Math.max(2, Math.min(5, 1 + caidos * 0.25));
			// o monte: ao longo da borda do lote desse lado, meio bloco para fora, sem as pontas
			double ax;
			double az;
			double bx;
			double bz;
			switch (lado) {
				case 0 -> {
					ax = p.x0() + 2;
					bx = p.x1() - 1;
					az = p.z0() - 0.5;
					bz = az;
				}
				case 2 -> {
					ax = p.x0() + 2;
					bx = p.x1() - 1;
					az = p.z1() + 1.5;
					bz = az;
				}
				case 1 -> {
					az = p.z0() + 2;
					bz = p.z1() - 1;
					ax = p.x1() + 1.5;
					bx = ax;
				}
				default -> {
					az = p.z0() + 2;
					bz = p.z1() - 1;
					ax = p.x0() - 0.5;
					bx = ax;
				}
			}
			desabamento = new Desabamento(lado, fracao, andar, inclinacao, ax, az, bx, bz, raio, altura, q.nextLong());
		}
		return new Estrago(alto, feridas, desabamento);
	}

	/** O desabamento de um lado do prédio, ou null: o mesmo sorteio do Arquiteto (a Construcao põe o resto do monte na rua). */
	public static Desabamento desabamento(Predio p) {
		Estrago e = estrago(p);
		return e == null ? null : e.desabamento();
	}

	/** A caixa do corpo do prédio (x0, z0, x1, z1): o que há de sólido acima do térreo; null se não houver. */
	static int[] caixaDoCorpo(Volume v) {
		int[] caixa = {Integer.MAX_VALUE, Integer.MAX_VALUE, -1, -1};
		for (int y = A + 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida()) {
						caixa[0] = Math.min(caixa[0], x);
						caixa[1] = Math.min(caixa[1], z);
						caixa[2] = Math.max(caixa[2], x);
						caixa[3] = Math.max(caixa[3], z);
					}
				}
			}
		}
		return caixa[2] < 0 ? null : caixa;
	}

	/**
	 * A ferida: de 1 a 3 andares de uma fachada, a partir de um andar qualquer, perdem o concreto até 'fundo'
	 * blocos para dentro (ficam as vigas e as colunas de aço). A laje de cima vai junto (o andar de cima
	 * fica com o buraco e as vigas); a de baixo fica, para o entulho. Se dobra a quina, vai até ela e
	 * continua no lado vizinho.
	 */
	private static void ferir(Volume v, Ferida f, int[] caixa, int andares, boolean armacao, SplittableRandom r) {
		int k0 = Math.max(1, Math.min(andares - 1, (int) Math.round(f.andar() * (andares - 1))));
		int y0 = k0 * A + 1;
		int y1 = Math.min(v.altura - 1, (k0 + f.andares()) * A);
		boolean noComeco = f.inicio() < 0.5;
		ferirLado(v, f.lado(), f.quina() ? (noComeco ? 0 : 1) : f.inicio(), f.comprimento(), f.fundo(), y0, y1, caixa, armacao, r);
		if (f.quina()) {
			// o lado vizinho na quina: o começo das fachadas norte e sul é o oeste; o das leste e oeste, o norte
			boolean emX = f.lado() == 0 || f.lado() == 2;
			int vizinho = emX ? (noComeco ? 3 : 1) : (noComeco ? 0 : 2);
			boolean vizinhoNoComeco = f.lado() == 0 || f.lado() == 3;
			ferirLado(v, vizinho, vizinhoNoComeco ? 0 : 1, 0.2 + 0.2 * r.nextDouble(), f.fundo(), y0, y1, caixa, armacao, r);
		}
	}

	/** Um pedaço de fachada sem concreto: ao longo dela, de 'inicio' (0 a 1) por 'comprimento' (fração), e 'fundo' blocos para dentro. */
	private static void ferirLado(Volume v, int lado, double inicio, double comprimento, int fundo, int y0, int y1, int[] caixa, boolean armacao,
			SplittableRandom r) {
		boolean emX = lado == 0 || lado == 2;
		int a0 = emX ? caixa[0] : caixa[1];
		int a1 = emX ? caixa[2] : caixa[3];
		int tamanho = a1 - a0 + 1;
		int trecho = Math.min(tamanho, Math.max(3, (int) Math.round(comprimento * tamanho)));
		int s0 = a0 + (int) Math.round(inicio * (tamanho - trecho));
		for (int a = s0; a < s0 + trecho; a++) {
			int fundoAqui = Math.max(1, fundo + r.nextInt(3) - 1);
			// a borda de cima irregular: às vezes a laje de cima fica
			int topo = r.nextDouble() < 0.35 ? y1 - 1 - r.nextInt(2) : y1;
			for (int k = 0; k < fundoAqui; k++) {
				int x = switch (lado) {
					case 0, 2 -> a;
					case 1 -> caixa[2] - k;
					default -> caixa[0] + k;
				};
				int z = switch (lado) {
					case 0 -> caixa[1] + k;
					case 2 -> caixa[3] - k;
					default -> a;
				};
				if (!v.dentro(x, 0, z)) {
					continue;
				}
				for (int y = y0; y <= topo; y++) {
					cortar(v, x, y, z, armacao, r);
				}
			}
		}
	}

	/**
	 * O desabamento de um lado: a fatia do corpo desse lado cai acima da quebra, que sobe para dentro (a
	 * inclinação) e é irregular. Perto da borda que ficou (1 a 3 blocos), fica o aço para fora; em cima
	 * do toco, entulho.
	 */
	private static void desabarUmLado(Volume v, Desabamento dz, int[] caixa, boolean armacao, SplittableRandom r) {
		boolean emX = dz.lado() == 0 || dz.lado() == 2;
		int extensao = emX ? caixa[3] - caixa[1] + 1 : caixa[2] - caixa[0] + 1;
		int fatia = Math.max(2, (int) Math.round(dz.fracao() * extensao));
		double[][] ruido = ruido(v.largura, v.profundidade, r);
		double[][] borda = ruido(v.largura, v.profundidade, r);
		for (int x = caixa[0]; x <= caixa[2]; x++) {
			for (int z = caixa[1]; z <= caixa[3]; z++) {
				int deFora = switch (dz.lado()) {
					case 0 -> z - caixa[1];
					case 2 -> caixa[3] - z;
					case 1 -> caixa[2] - x;
					default -> x - caixa[0];
				};
				if (deFora >= fatia) {
					continue;
				}
				double t = (deFora + 0.5) / fatia;
				int quebra = Math.max(A + 1, (int) Math.round(dz.andar() * A + dz.inclinacao() * A * t + (ruido[x][z] - 0.5) * A * 0.8));
				boolean ponta = fatia - deFora <= 1 + (int) (borda[x][z] * 3);
				for (int y = quebra + 1; y < v.altura; y++) {
					if (ponta) {
						cortar(v, x, y, z, armacao, r);
					} else if (v.em(x, y, z) != Peca.AR) {
						v.por(x, y, z, Peca.AR);
					}
				}
				if (quebra + 1 < v.altura && v.em(x, quebra, z).solida() && v.em(x, quebra + 1, z) == Peca.AR && r.nextDouble() < 0.4) {
					v.por(x, quebra + 1, z, r.nextDouble() < 0.6 ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
		}
	}

	/**
	 * O monte de entulho do desabamento dentro do lote, onde o chão está a céu aberto (o recuo, a praça
	 * seca); o resto do monte, fora do lote, a Construcao põe na calçada e na rua.
	 */
	static void monteNoLote(Volume v, Predio p) {
		Desabamento dz = desabamento(p);
		if (dz == null) {
			return;
		}
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (!v.em(x, 0, z).solida()) {
					continue;
				}
				boolean aberto = true;
				for (int y = 1; y < v.altura && aberto; y++) {
					aberto = !v.em(x, y, z).solida();
				}
				if (!aberto) {
					continue;
				}
				double h = dz.monte(p.x0() + x + 0.5, p.z0() + z + 0.5);
				int n = (int) Math.floor(h);
				for (int y = 1; y <= n && y < v.altura; y++) {
					// como o da rua (Construcao.pedaco): quase sempre entulho, às vezes concreto ou uma viga caída
					long s = Povoados.mistura(dz.semente() ^ (p.x0() + x) * 0x632BE59BD9B4E019L ^ (p.piso() + y) * 0x9E3779B97F4A7C15L
							^ (p.z0() + z) * 0xBF58476D1CE4E5B9L);
					double u = (s >>> 11) * 0x1.0p-53;
					boolean emX = dz.lado() == 0 || dz.lado() == 2;
					v.por(x, y, z, u < 0.08 ? (emX ? Peca.VIGA_X : Peca.VIGA_Z) : u < 0.3 ? Peca.CONCRETO : Peca.ENTULHO);
				}
				if (h - n >= 0.5 && n + 1 < v.altura) {
					v.por(x, n + 1, z, Peca.ENTULHO_LAJE);
				}
			}
		}
	}

	// =========================================================== a queda de avião dentro da metrópole (M4A2h-b)
	/**
	 * As REGRAS do corte da queda (M4A2h-b, 10/10/2026). Cada uma pode ser desligada SÓ NA PROVA de um teste (o CorteDaQuedaTest: a regra
	 * desligada deixa passar o que ela proíbe), nunca no jogo:
	 * <ul>
	 * <li>CORTE_ANTES_DO_DESABAR: o corte vem antes do desabar e do balanço (desligada: depois deles, e o que o corte solta fica no ar);</li>
	 * <li>BALANCO: o balanço, o pedaço fino e a parede sozinha (Balanco; desligada: só o desabar);</li>
	 * <li>ALTO_DESLIGADO: o alto do sorteio fica desligado nos prédios com golpe (desligada: o alto do sorteio corta antes do avião);</li>
	 * <li>SORTEIO_PROPRIO: os sorteios da queda nos canais dela, 1670 a 1679 (desligada: a semente deles sai do sorteio do prédio, sempre,
	 * mesmo sem a queda, e as 19 de cada 20 cidades mudam);</li>
	 * <li>NUCLEO_VAZIO: as colunas do núcleo do chão ficam AR no lote (desligada: o desenho fica nelas);</li>
	 * <li>GUARDADOS_NO_FIM: os guardados depois do corte (desligada: antes dele, e o corte tira o piso de baixo);</li>
	 * <li>FOGO_QUE_SOBE: as plumas das aberturas (desligada: a esfera do PrediosDoAeroporto.queimar no lugar delas);</li>
	 * <li>ASA_SO_CASCA: a asa e a deriva só pelo cortar (a crítica, 1; desligada: como miolo, o aço também sai, e a fenda separa o prédio);</li>
	 * <li>FENDA: a fenda que abre para cima no arrasado de mais de 4 andares, em todo jeito (a crítica, 5b; desligada: o arrasado sobe reto do
	 * piso ao telhado, e o que fica fora dele fica de pé na altura inteira, o prédio cortado à faca);</li>
	 * <li>VIDRO_NAO_APOIA: o vidro não é apoio nem caminho no Balanco (desligada: o vidro segura a verga e a laje, e o vidro que a queda
	 * quebra derruba o que se apoiava nele, longe do corte);</li>
	 * <li>PASSO_DO_VIDRO: o vidro da queda (desligada: o vidro fica o do desenho; só para medir o que o passo do vidro derruba);</li>
	 * <li>ABERTURA_NA_PAREDE: a abertura do fogo tem parede de pé logo acima (desligada: a laje e o piso também contam, e cada andar aberto
	 * da face cortada vira uma abertura com a borda da laje queimada, uma listra preta por andar);</li>
	 * <li>ONDA_SEM_CORTE: a onda do vidro também nos prédios sem corte fora do bairro, a até ONDA[1] da linha (o naQueda; desligada: só o
	 * corte e o bairro, e o vidro ao lado do deslize fica inteiro na queda sem fogo);</li>
	 * <li>BEIRA_PELO_DESLIZE: a beira da fenda do arrasado que a linha pegou no voo segue pelo deslize, até onde o Plano.em arrasa o lote
	 * (desligada: a beira acaba em T, e a fenda sobe ao lado do arrasado do deslize, um degrau de pé ao lado da coluna arrasada);</li>
	 * <li>LEITO_DA_CAUDA (a integração do M4A2h, 10/10/2026): no prédio da cauda presa, o fundo do leito do plano desce até a laje do andar
	 * de baixo do corte, sem nada em cima (desligada: o topo do corte fica de paredes, de aço para fora e de lajes de andares diferentes, e a
	 * cauda presa não acha os 3 apoios);</li>
	 * <li>BEIRA_DO_LEITO (a revisão da integração, 11/10/2026; refeita na revisão dela): a beira do leito quebrada, em degraus que sobem para
	 * fora até a altura do corte, com a rampa de entulho, o contorno pelo ruído e o aço para fora (desligada: o leito de antes, o retângulo
	 * inteiro do plano à faca, de chão plano e paredes retas de 1 a 4 andares).</li>
	 * </ul>
	 */
	public enum RegraDoCorte { CORTE_ANTES_DO_DESABAR, BALANCO, ALTO_DESLIGADO, SORTEIO_PROPRIO, NUCLEO_VAZIO, GUARDADOS_NO_FIM, FOGO_QUE_SOBE,
		ASA_SO_CASCA, FENDA, VIDRO_NAO_APOIA, PASSO_DO_VIDRO, ABERTURA_NA_PAREDE, ONDA_SEM_CORTE, BEIRA_PELO_DESLIZE, LEITO_DA_CAUDA,
		BEIRA_DO_LEITO }

	/**
	 * O que a QUEDA DE AVIÃO DENTRO DA METRÓPOLE faz num prédio (M4A2h-b): o plano da queda, o corte do prédio (null: o prédio sem corte, no
	 * bairro queimado ou na onda do vidro) e se ele fica no bairro queimado (o lote a até o raio do bairro do centro do fogo). Achado pelo
	 * Rodovias.volume (naQueda), antes de guardar o desenho.
	 */
	public record NaQueda(QuedaNaMetropole.Plano plano, QuedaNaMetropole.Corte corte, boolean bairro) {
		/** O prédio tem golpe (B a E e a parada: o alto do sorteio fica desligado e o corte entra)? */
		public boolean golpe() {
			return this.corte != null && this.corte.classe().golpe();
		}
	}

	/**
	 * O que a queda faz no prédio p, ou null: a planta sem a queda, o prédio de fora da planta dela (o centro da rotatória, as vilas), o prédio
	 * sem corte fora do bairro queimado e longe da onda do vidro.
	 */
	public static NaQueda naQueda(QuedaNaMetropole.Plano plano, Predio p) {
		return naQueda(plano, p, Set.of());
	}

	/** O naQueda com as regras do corte desligadas (só nas provas: a ONDA_SEM_CORTE). */
	static NaQueda naQueda(QuedaNaMetropole.Plano plano, Predio p, Set<RegraDoCorte> desligadas) {
		if (plano == null || plano.cidade().porSemente.get(p.semente()) == null) {
			return null;
		}
		QuedaNaMetropole.Corte co = plano.corte(p);
		QuedaNaMetropole.Fogo f = plano.fogo();
		boolean bairro = f.tem() && distanciaAoLote(p, f.x(), f.z()) <= f.bairro();
		if (co == null && !bairro && (desligadas.contains(RegraDoCorte.ONDA_SEM_CORTE) || !naOnda(plano, p))) {
			return null;
		}
		return new NaQueda(plano, co, bairro);
	}

	/**
	 * A ONDA DO VIDRO pode chegar ao lote (⛑ 10/10/2026, a segunda revisão: a onda, D 4.3, só valia nos golpeados, no sopro do voo e no bairro,
	 * e o vidro dos prédios sem corte ao lado do deslize ficava inteiro na queda sem fogo)? O retângulo do lote a até ONDA[1] da linha, na
	 * horizontal: no deslize, a mesma distância da conta do vidro (o s e o l dele são horizontais); no voo, ONDA[1] × √(1 + sen² da descida),
	 * porque a conta do vidro mede o s do voo na horizontal, e a distância dela fica até esse fator abaixo da horizontal. O lote a mais não
	 * muda nada: o prédio sem corte fora do bairro só tem o passo do vidro (o desabar e o r seguem iguais), e o vidro longe da onda fica.
	 */
	static boolean naOnda(QuedaNaMetropole.Plano plano, Predio p) {
		double sT = plano.sToque();
		double sS = plano.sParada();
		double[] e = plano.entrada();
		double[] fimDoVoo = plano.eixo(Math.min(sT, sS));
		double sen = StrictMath.sin(plano.descida());
		if (distanciaAoSegmento(p, e[0], e[2], fimDoVoo[0], fimDoVoo[2]) <= ONDA[1] * Math.sqrt(1 + sen * sen)) {
			return true;
		}
		if (plano.jeito() == QuedaNaMetropole.Jeito.MERGULHO) {
			return false;
		}
		double[] t = plano.eixo(sT);
		double[] s = plano.eixo(Math.max(sT, sS));
		return distanciaAoSegmento(p, t[0], t[2], s[0], s[2]) <= ONDA[1];
	}

	/** A distância horizontal do ponto (x, z) ao lote (0 dentro dele). */
	static double distanciaAoLote(Predio p, double x, double z) {
		double dx = Math.max(0, Math.max(p.x0() - x, x - (p.x1() + 1)));
		double dz = Math.max(0, Math.max(p.z0() - z, z - (p.z1() + 1)));
		return Math.sqrt(dx * dx + dz * dz);
	}

	/** A distância horizontal do segmento a→b ao lote (a área [x0, x1 + 1] × [z0, z1 + 1]; 0 se ele toca o lote). */
	static double distanciaAoSegmento(Predio p, double ax, double az, double bx, double bz) {
		if (distanciaAoLote(p, ax, az) == 0 || distanciaAoLote(p, bx, bz) == 0) {
			return 0;
		}
		double x0 = p.x0();
		double z0 = p.z0();
		double x1 = p.x1() + 1;
		double z1 = p.z1() + 1;
		double[][] lados = {{x0, z0, x1, z0}, {x1, z0, x1, z1}, {x1, z1, x0, z1}, {x0, z1, x0, z0}};
		double d = Double.MAX_VALUE;
		for (double[] l : lados) {
			d = Math.min(d, QuedaNaMetropole.distSegSeg(ax, az, bx, bz, l[0], l[1], l[2], l[3]));
		}
		return d;
	}

	// ---- os números (⚑ proposta do agente, do estudo da destruição, 4.1 a 4.3 e 6, e da crítica; a calibrar nas fotos)
	/** Os canais da parte b: os 1670 a 1679 que a parte a reservou (QuedaNaMetropole.CANAIS_DOS_PREDIOS; a tabela não muda). */
	static final long C_CORTE = QuedaNaMetropole.CANAIS_DOS_PREDIOS[0];
	static final long C_FULIGEM = QuedaNaMetropole.CANAIS_DOS_PREDIOS[1];
	static final long C_VIDRO = QuedaNaMetropole.CANAIS_DOS_PREDIOS[2];
	static final long C_BAIRRO = QuedaNaMetropole.CANAIS_DOS_PREDIOS[3];
	static final long C_BALANCO = QuedaNaMetropole.CANAIS_DOS_PREDIOS[4];
	static final long C_FENDA = QuedaNaMetropole.CANAIS_DOS_PREDIOS[5];
	static final long C_PARADA = QuedaNaMetropole.CANAIS_DOS_PREDIOS[6];
	static final long C_MONTE = QuedaNaMetropole.CANAIS_DOS_PREDIOS[7];
	/** O alto cortado (B, D 4.1): a borda com ±1 de ruído em trechos de 2 a 4; o aço para fora 1 a 4; o ferro puxado em 30%, de 1 a 3. */
	static final int[] TRECHO_DA_BORDA = {2, 4};
	static final int[] ACO_PARA_FORA = {1, 4};
	/**
	 * A subida média da beira do leito da cauda presa por coluna, em blocos (⚑ proposta do agente, a revisão da revisão da integração,
	 * 11/10/2026: menos que um andar, A; com o ruído, o degrau de um andar ou mais fica raro).
	 */
	static final double SUBIDA_DA_BEIRA = 2.5;
	/**
	 * A margem plana em volta do leito da cauda presa, em blocos, antes da subida da beira (⚑ proposta do agente, a revisão da revisão da
	 * integração, 11/10/2026: com a subida desde a borda do leito, a presa do sobrado de 4 do mundo 22 saía dos 3 apoios nos 5 lugares do
	 * leito, com o vão das guardas de 2,2 a 3,5 blocos, o grupo da cauda girado apoiado na subida encostada no leito; com a margem, presa de
	 * novo, como com a beira de antes).
	 */
	static final double MARGEM_DO_LEITO = 1;
	static final double FERRO_PUXADO = 0.3;
	static final int[] VIGA_DEITADA = {1, 3};
	/**
	 * A BORDA QUEBRADA (proposta do agente): fora do prédio da silhueta, a beira do que o corte tirou se esfarela (o primeiro bloco em 45%, o
	 * segundo em 20%), para o furo não repetir o desenho do avião em todo rasgo e em toda fenda (o dono: a silhueta "em poucas quedas"; a
	 * lição nada-com-cara-de-padrao).
	 */
	static final double[] BORDA_QUEBRADA = {0.45, 0.2};
	/**
	 * A FENDA DO ARRASADO que abre para cima (a crítica, 5b): no arrasado de mais de 4 andares, dos dois lados da faixa, a quebra sobe a
	 * inclinação do desabamento (0,5 a 2,5 andares, AQ:923) a cada LARGURA_DA_QUEBRA blocos para longe dela; acima dela, cai (o aço fica de 1
	 * a 3 acima da quebra).
	 */
	static final int ANDARES_DA_FENDA = 4;
	/**
	 * As voltas do balanço com o desabar no prédio golpeado (até nada mais cair). ⛑ 11/10/2026, a catástrofe: com o degradê forte (o estado
	 * mais baixo, o estrago maior antes do corte), 4 voltas deixavam a parede sozinha que o último desabar criava em 36 blocos de 674
	 * golpeados (o CorteDaQuedaTest.nadaPendurado); com 16, o balanço chega ao fim (ou quase: o teste aceita até 30 blocos).
	 */
	static final int VOLTAS_DO_BALANCO = 16;
	static final double[] INCLINACAO = {0.5, 2.5};
	static final double LARGURA_DA_QUEBRA = 6;
	/**
	 * O FOGO NAS FACHADAS (D 6; a lição a-mancha-grande-vira-pele-de-onca: o fogo SOBE): de cada abertura, a pluma de 2 a 6 blocos para
	 * cima, a chance de 90% perto do centro do fogo a 20% na beira dele; abrindo 1 a cada 2, até 1 de cada lado (⚑ mais larga, as plumas das
	 * janelas vizinhas se juntavam numa parede inteira preta); na borda de cima de 70% dos rasgos, de 2 a 4; a coroa de 40% dos altos
	 * cortados, de 1 a 3.
	 */
	static final int[] PLUMA = {2, 6};
	static final double PLUMA_PERTO = 0.9;
	static final double PLUMA_NA_BEIRA = 0.2;
	static final double BORDA_DO_RASGO = 0.7;
	static final int[] QUEIMADOS_DO_RASGO = {2, 4};
	static final double COROA = 0.4;
	static final int[] QUEIMADOS_DA_COROA = {1, 3};
	/**
	 * O BAIRRO QUEIMADO (D 6): os telhados de telha e os toldos somem em 90% (perto do fogo) a 60% (na beira do bairro), as plumas em 60 a
	 * 30% das aberturas, o piso perto das aberturas queimado em 40 a 20%, o vidro vazio em 80%.
	 */
	static final double[] TELHADOS_DO_BAIRRO = {0.9, 0.6};
	static final double[] PLUMAS_DO_BAIRRO = {0.6, 0.3};
	static final double[] PISO_DO_BAIRRO = {0.4, 0.2};
	static final double VIDRO_DO_BAIRRO = 0.8;
	/**
	 * O VIDRO (D 4.3): na faixa e até 6 dela, e no raio do fogo, vazio 70 / quebrado 30; na onda (até 20 a 40 da linha, sorteado por prédio),
	 * inteiro 10 / quebrado 40 / vazio 50; além, o do desenho.
	 */
	static final double PERTO_DA_FAIXA = 6;
	static final double[] ONDA = {20, 40};

	/** Uma cópia do desenho (as peças e os rumos). */
	static Volume copia(Volume v) {
		Volume c = new Volume(v.largura, v.altura, v.profundidade);
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					c.por(x, y, z, v.em(x, y, z), v.rumo(x, y, z));
				}
			}
		}
		return c;
	}

	/** O vidro do desenho (o inteiro, o quebrado, o fumê). */
	static boolean vidro(Peca p) {
		return QuedaNaMetropole.Varredura.vidro(p);
	}

	/** O vão (a janela, a porta, o buraco): o que não é sólido, ou o vidro. */
	static boolean vao(Peca p) {
		return !p.solida() || vidro(p);
	}

	/** O que o fogo enegrece (vira o QUEIMADO, o concreto queimado: CO:364): a parede, o pilar, a laje, o piso, a chapa, o painel. */
	static boolean queima(Peca p) {
		return switch (p) {
			case PAREDE, PAREDE_GASTA, BASE, FAIXA, PILAR, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO, PISO, CALCADA, CHAPA, CONCRETO -> true;
			default -> painel(p);
		};
	}

	/** A parede da fachada: o que o fogo enegrece ou já enegreceu. */
	static boolean parede(Peca p) {
		return p == Peca.QUEIMADO || queima(p);
	}

	/** Da célula (x, y, z) para fora na direção (nx, nz), só há o que não é sólido até a borda do desenho (ela se vê de fora)? */
	static boolean visivel(Volume v, int x, int y, int z, int nx, int nz) {
		for (int k = 1;; k++) {
			int xx = x + nx * k;
			int zz = z + nz * k;
			if (!v.dentro(xx, y, zz)) {
				return true;
			}
			if (v.em(xx, y, zz).solida()) {
				return false;
			}
		}
	}

	/** O que fica deitado (a laje, o piso, o telhado, a calçada): a borda dele não é a parede de cima de uma abertura. */
	static boolean deitada(Peca p) {
		return switch (p) {
			case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, PISO, TELHADO, CALCADA -> true;
			default -> false;
		};
	}

	/**
	 * As ABERTURAS das paredes de fora (M4A2h-b, o fogo que sobe): o vão de cima de cada janela, porta ou buraco, com a parede DE PÉ logo
	 * acima dele, que se vê de fora numa direção (nx, nz) e tem o vão de dentro atrás: {x, y, z, nx, nz}. Debaixo da marquise ou da sacada (a
	 * parede atrás) não conta. ⛑ 10/10/2026, a revisão: com a laje e o piso contando como a parede de cima, cada andar aberto da face
	 * cortada virava uma abertura, e a pluma queimava só a borda da laje (o andar de cima é vão): uma listra preta por andar, em toda a face.
	 * A janela da fachada tem a faixa ou a parede em cima, nunca a laje (o corpo e a estrutura dos prédios).
	 */
	static List<int[]> aberturas(Volume v) {
		return aberturas(v, false);
	}

	/** As aberturas; 'lajeConta' só na prova do teste 8 (RegraDoCorte.ABERTURA_NA_PAREDE desligada: a laje e o piso contam). */
	static List<int[]> aberturas(Volume v, boolean lajeConta) {
		int[][] dirs = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		List<int[]> l = new ArrayList<>();
		for (int y = 1; y + 1 < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca cima = v.em(x, y + 1, z);
					if (!vao(v.em(x, y, z)) || !parede(cima) || !lajeConta && deitada(cima)) {
						continue;
					}
					for (int[] n : dirs) {
						if (v.dentro(x - n[0], y, z - n[1]) && vao(v.em(x - n[0], y, z - n[1])) && visivel(v, x, y, z, n[0], n[1])
								&& visivel(v, x, y + 1, z, n[0], n[1])) {
							l.add(new int[] {x, y, z, n[0], n[1]});
							break;
						}
					}
				}
			}
		}
		return l;
	}

	/**
	 * O núcleo vazio (o plano, 3.5; a crítica, 2): as colunas do lote em que 'nucleo' responde sim ficam AR do y 0 para cima (o chão da
	 * queda é do ObrasDaQueda, a parte c). O CorteDoAviao passa o núcleo do plano só onde o corte do prédio é o arrasado.
	 */
	static void esvaziarNucleo(Volume v, Predio p, java.util.function.BiPredicate<Integer, Integer> nucleo) {
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (!nucleo.test(p.x0() + x, p.z0() + z)) {
					continue;
				}
				for (int y = 0; y < v.altura; y++) {
					if (v.em(x, y, z) != Peca.NADA) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
	}

	/**
	 * O CORTE DO AVIÃO num prédio (M4A2h-b, 10/10/2026): o que a queda faz no desenho dele, entre o estrago e os montes (a ordem da doc da
	 * classe). Os sorteios saem dos canais da parte b (1670 a 1679) com a semente do prédio e a da queda: o sorteio do prédio (o r) só segue
	 * no desabar, no entulho e nos guardados, como sempre (a crítica, 17).
	 */
	private static final class CorteDoAviao {
		final NaQueda queda;
		final QuedaNaMetropole.Plano plano;
		final QuedaNaMetropole.Corte corte;
		final Predio p;
		final boolean armacao;
		final Set<RegraDoCorte> desligadas;
		final long base;
		/** O que o corte tirou de cada célula (0 nada, 1 a casca, 2 o miolo): a borda do rasgo queimada. */
		byte[] parte;
		/** No alto cortado, o y do corte em cada coluna (−1 fora dele): a coroa queimada. */
		int[] cortadoEm;

		CorteDoAviao(NaQueda queda, Predio p, boolean armacao, Set<RegraDoCorte> desligadas, long sal) {
			this.queda = queda;
			this.plano = queda.plano();
			this.corte = queda.corte();
			this.p = p;
			this.armacao = armacao;
			this.desligadas = desligadas;
			this.base = desligadas.contains(RegraDoCorte.SORTEIO_PROPRIO) ? sal : this.plano.semente();
		}

		boolean golpe() {
			return this.queda.golpe();
		}

		boolean liga(RegraDoCorte r) {
			return !this.desligadas.contains(r);
		}

		SplittableRandom sorteio(long canal) {
			return new SplittableRandom(Povoados.mistura(this.base ^ Povoados.mistura(this.p.semente() ^ canal * 0x9E3779B97F4A7C15L)));
		}

		/** Um sorteio de 0 a 1 pela posição (do mundo ou do lote) e pelo canal, sem estado. */
		double u(long canal, int x, int y, int z) {
			long h = Povoados.mistura(this.base ^ this.p.semente() * 0xBF58476D1CE4E5B9L ^ canal * 0x94D049BB133111EBL ^ x * 0x632BE59BD9B4E019L
					^ y * 0x9E3779B97F4A7C15L ^ z * 0xD6E8FEB86659FD93L);
			return (h >>> 11) * 0x1.0p-53;
		}

		/** A sequência da queda no desenho já estragado: o corte, o fogo e o vidro, o núcleo vazio, o desabar, o balanço, o núcleo de novo. */
		void aplicar(Volume v, SplittableRandom r, List<Volume> etapas) {
			Volume antes = this.golpe() || etapas != null ? copia(v) : null;
			if (etapas != null) {
				etapas.add(antes);
			}
			boolean antesDoDesabar = this.liga(RegraDoCorte.CORTE_ANTES_DO_DESABAR);
			if (!antesDoDesabar) {
				// só a prova do teste 1: a ordem errada (o corte depois do desabar e do balanço)
				this.estrutura(v, antes, r);
			}
			this.cortar(v);
			this.fogoEVidro(v);
			this.esvaziarNucleo(v);
			if (antesDoDesabar) {
				this.estrutura(v, antes, r);
			}
			this.esvaziarNucleo(v);
		}

		/** O desabar e, no prédio com golpe, o balanço (que solta mais, e o desabar de novo, até o balanço não derrubar nada). */
		void estrutura(Volume v, Volume antes, SplittableRandom r) {
			desabar(v, r);
			if (!this.golpe() || !this.liga(RegraDoCorte.BALANCO)) {
				return;
			}
			SplittableRandom q = this.sorteio(C_BALANCO);
			boolean vidroApoia = !this.liga(RegraDoCorte.VIDRO_NAO_APOIA);
			for (int volta = 0; volta < VOLTAS_DO_BALANCO && Balanco.aplicar(v, antes, q, vidroApoia) > 0; volta++) {
				desabar(v, r);
			}
		}

		void esvaziarNucleo(Volume v) {
			if (!this.liga(RegraDoCorte.NUCLEO_VAZIO) || this.corte == null || this.corte.classe() != QuedaNaMetropole.Classe.ARRASADO) {
				return;
			}
			Arquiteto.esvaziarNucleo(v, this.p, (x, z) -> this.plano.nucleo(x, z));
		}

		// ------------------------------------------------------------------------------------- o corte
		/**
		 * O CORTE (o plano, 3.4 e 3.5; a crítica, 1): o Plano.em de cada bloco sólido, pela classe; o miolo tira tudo, o aço também; a casca
		 * passa pelo cortar (o concreto cai, o aço fica). No alto cortado, a borda irregular, o aço para fora e o ferro puxado; no arrasado de
		 * mais de 4 andares, a fenda que abre para cima; na parada, a fachada da entrada desabada sobre o nariz; fora da silhueta, a borda
		 * quebrada.
		 */
		void cortar(Volume v) {
			QuedaNaMetropole.Corte co = this.corte;
			if (co == null || !co.classe().golpe()) {
				return;
			}
			int w = v.largura;
			int h = v.altura;
			int d = v.profundidade;
			byte[] parte = new byte[w * h * d];
			boolean asaComoMiolo = !this.liga(RegraDoCorte.ASA_SO_CASCA);
			for (int y = 1; y < h; y++) {
				for (int z = 0; z < d; z++) {
					for (int x = 0; x < w; x++) {
						if (!v.em(x, y, z).solida()) {
							continue;
						}
						int wx = this.p.x0() + x;
						int wy = this.p.piso() + y;
						int wz = this.p.z0() + z;
						FaixaDoAviao.Parte pt = this.plano.em(co, wx, wy, wz);
						if (pt == FaixaDoAviao.Parte.CASCA && asaComoMiolo) {
							FaixaDoAviao.Lamina l = this.plano.faixa(wx, wy, wz).lamina();
							if (l == FaixaDoAviao.Lamina.ASA || l == FaixaDoAviao.Lamina.DERIVA) {
								pt = FaixaDoAviao.Parte.MIOLO;
							}
						}
						parte[(y * d + z) * w + x] = (byte) pt.ordinal();
					}
				}
			}
			SplittableRandom q = this.sorteio(C_CORTE);
			int[] quebraDaFenda = null;
			if (co.classe() == QuedaNaMetropole.Classe.ALTO_CORTADO) {
				this.bordaDoAlto(v, parte);
				QuedaNaMetropole.Cauda ca = this.plano.cauda();
				if (ca.pose() == QuedaNaMetropole.PoseDaCauda.PRESA && ca.predio() == this.p.semente() && this.liga(RegraDoCorte.LEITO_DA_CAUDA)) {
					this.leitoDaCauda(v, parte, ca);
				}
			} else if (co.classe() == QuedaNaMetropole.Classe.ARRASADO && !co.separado() && this.p.andares() > ANDARES_DA_FENDA
					&& this.liga(RegraDoCorte.FENDA)) {
				// em todo jeito: no mergulho, em volta do disco do arrasado (⛑ 10/10/2026, a revisão: sem ela, o mergulho deixava a face
				// cortada à faca em cerca de metade dos arrasados de mais de 4 andares; o CorteDaQuedaTest.nadaCortadoAFaca)
				quebraDaFenda = this.fenda(v, parte);
			}
			if (!co.silhueta() && co.classe() != QuedaNaMetropole.Classe.ALTO_CORTADO) {
				this.bordaQuebrada(v, parte);
			}
			for (int y = 1; y < h; y++) {
				for (int z = 0; z < d; z++) {
					for (int x = 0; x < w; x++) {
						byte pt = parte[(y * d + z) * w + x];
						if (pt == 2) {
							v.por(x, y, z, Peca.AR);
						} else if (pt == 1) {
							Arquiteto.cortar(v, x, y, z, this.armacao, q);
						}
					}
				}
			}
			if (quebraDaFenda != null) {
				// o entulho em cima do toco, como no desabamento de um lado
				for (int x = 0; x < w; x++) {
					for (int z = 0; z < d; z++) {
						int qy = quebraDaFenda[z * w + x];
						if (qy > 0 && qy + 1 < h && v.em(x, qy, z).solida() && v.em(x, qy + 1, z) == Peca.AR && q.nextDouble() < 0.4) {
							v.por(x, qy + 1, z, q.nextDouble() < 0.6 ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
						}
					}
				}
			}
			// a rampa de entulho da beira do leito da cauda presa (o andar esmagado: beiraDoLeito)
			this.rampaDoLeito(v);
			if (co.classe() == QuedaNaMetropole.Classe.ALTO_CORTADO && this.armacao) {
				this.ferroPuxado(v);
			}
			if (co.classe() == QuedaNaMetropole.Classe.PARADA) {
				this.desabaAEntrada(v, q);
			}
			this.parte = parte;
		}

		/**
		 * O ALTO CORTADO (B, D 4.1): em cada coluna que a faixa pega, o que fica acima do primeiro bloco cortado sai (o alto que a faixa
		 * soltou cai; ⚑ 10/10/2026, a primeira medida: com a rolagem, a largura da faixa no plano de través girado deixava de fora o alto de
		 * algumas colunas da torre, de pé sobre o corte); o corte com ±1 de ruído em trechos de 2 a 4 (a borda irregular, o corte do prédio
		 * na mesma linha do vizinho) e o aço para fora de 1 a 4 acima dele; dali para cima, sai tudo.
		 */
		void bordaDoAlto(Volume v, byte[] parte) {
			int w = v.largura;
			int h = v.altura;
			int d = v.profundidade;
			this.cortadoEm = new int[w * d];
			java.util.Arrays.fill(this.cortadoEm, -1);
			int trecho = TRECHO_DA_BORDA[0] + (int) ((TRECHO_DA_BORDA[1] - TRECHO_DA_BORDA[0] + 1) * this.u(C_CORTE, 0, -1, 0));
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					int yc = -1;
					for (int y = 1; y < h && yc < 0; y++) {
						if (parte[(y * d + z) * w + x] != 0) {
							yc = y;
						}
					}
					if (yc < 0) {
						continue;
					}
					for (int y = yc + 1; y < h; y++) {
						int i = (y * d + z) * w + x;
						if (parte[i] == 0 && v.em(x, y, z).solida()) {
							parte[i] = 1;
						}
					}
					int wx = this.p.x0() + x;
					int wz = this.p.z0() + z;
					double ud = this.u(C_CORTE, Math.floorDiv(wx, trecho), -2, Math.floorDiv(wz, trecho));
					int c = yc;
					if (ud < 0.3 && yc - 1 >= 1 && v.em(x, yc - 1, z).solida()) {
						parte[((yc - 1) * d + z) * w + x] = 1;
						c = yc - 1;
					} else if (ud >= 0.7) {
						parte[(yc * d + z) * w + x] = 0;
						c = yc + 1;
					}
					int aco = ACO_PARA_FORA[0] + (int) ((ACO_PARA_FORA[1] - ACO_PARA_FORA[0] + 1) * this.u(C_CORTE, wx, -3, wz));
					for (int y = c + aco; y < h; y++) {
						int i = (y * d + z) * w + x;
						if (parte[i] == 1) {
							parte[i] = 2;
						}
					}
					this.cortadoEm[z * w + x] = c;
				}
			}
		}

		/**
		 * O LEITO DA CAUDA PRESA (a integração do M4A2h, 10/10/2026; o plano, 3.9: a cauda presa "pelos 3 pontos de baixo na laje que ficou"):
		 * no prédio da cauda presa, as colunas do leito do plano (QuedaNaMetropole.Cauda.noLeito) descem até a laje do andar logo abaixo do
		 * corte mais baixo do leito (o piso de um andar: o y múltiplo da altura do andar); tudo acima dela sai, o aço também (o cortadoEm fica
		 * logo acima da laje), e a laje fica. Sem isso, o topo do corte era de paredes, de vigas e pilares de aço para fora e de lajes de
		 * andares diferentes (a linha desce pelo prédio), e nenhuma das 19 caudas presas do mundo 11 achava os 3 apoios (o
		 * QuedasNaMetropoleTest). Em volta do leito, a BEIRA quebrada (beiraDoLeito; a regra BEIRA_DO_LEITO desligada: a beira de antes, o
		 * retângulo à faca).
		 */
		void leitoDaCauda(Volume v, byte[] parte, QuedaNaMetropole.Cauda ca) {
			int w = v.largura;
			int h = v.altura;
			int d = v.profundidade;
			boolean comBeira = this.liga(RegraDoCorte.BEIRA_DO_LEITO);
			int menor = Integer.MAX_VALUE;
			List<int[]> colunas = new ArrayList<>();
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					int wx = this.p.x0() + x;
					int wz = this.p.z0() + z;
					if (ca.noLeito(wx, wz)) {
						colunas.add(new int[] {x, z});
						int c = this.cortadoEm[z * w + x];
						if (c >= 0) {
							menor = Math.min(menor, c);
						}
					}
				}
			}
			if (colunas.isEmpty() || menor == Integer.MAX_VALUE) {
				return;
			}
			int nivel = Math.max(0, (menor - 1) / A * A);
			for (int[] c : colunas) {
				int x = c[0];
				int z = c[1];
				parte[(nivel * d + z) * w + x] = 0;
				for (int y = nivel + 1; y < h; y++) {
					if (v.em(x, y, z).solida()) {
						parte[(y * d + z) * w + x] = 2;
					}
				}
				this.cortadoEm[z * w + x] = nivel + 1;
			}
			this.leito = colunas;
			this.nivelDoLeito = nivel;
			if (comBeira) {
				this.beiraDoLeito(v, parte, ca, nivel);
			}
		}

		/**
		 * A BEIRA DO LEITO (⛑ a revisão da integração, 11/10/2026: o leito saía cortado à faca, o retângulo girado de chão plano e paredes
		 * retas de 1 a 4 andares, sem o aço para fora nem o ferro puxado, e no mapa de alturas uma vala reta de 11 a 12 colunas; o dono: nada
		 * com cara de padrão). Nas colunas do corpo do prédio (com a laje do leito debaixo) de 0 a BEIRA_DO_LEITO blocos fora do leito, o corte
		 * desce até a laje do leito na MARGEM_DO_LEITO e, dela para fora, até um DEGRAU QUE SOBE PARA FORA: a fração (fora − margem) / alcance
		 * do que o corte de antes ficava acima do leito (a coluna que a faixa não cortou, o telhado inteiro ao lado do leito mais largo que o
		 * furo, conta do alto dela), com ±1 bloco de ruído por coluna. O ALCANCE é o da subida de SUBIDA_DA_BEIRA blocos por coluna (o alto de
		 * antes dividido por ela), de 0,7 a 1,3 dele em manchas de 2 (o contorno pelo ruído), até a BEIRA_DO_LEITO menos a margem: a subida
		 * chega à coluna intocada sem a parede de andares (⛑ a revisão da revisão, 11/10/2026: com o alcance sorteado de 1 a 3 sem olhar o
		 * alto, a coluna intocada ficava logo atrás da última rebaixada com 2 a 3 andares de diferença, a parede reta só empurrada 1 ou 2
		 * colunas para fora). Do degrau para cima o concreto cai e o aço fica de 1 a 4
		 * (o ACO_PARA_FORA da borda do alto: a casca), e o ferro puxado dobra o de cima como no resto do corte (o cortadoEm). O ANDAR ESMAGADO
		 * escorre para cada degrau: o entulho da laje do leito até logo abaixo dele (a rampa; rampaDoLeito, depois do corte), e a beira sobe em
		 * rampa de entulho até os andares que ficaram. ⚑ Proposta do agente.
		 */
		void beiraDoLeito(Volume v, byte[] parte, QuedaNaMetropole.Cauda ca, int nivel) {
			int w = v.largura;
			int h = v.altura;
			int d = v.profundidade;
			double beira = QuedaNaMetropole.BEIRA_DO_LEITO;
			this.rampa = new ArrayList<>();
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					int wx = this.p.x0() + x;
					int wz = this.p.z0() + z;
					double fora = ca.foraDoLeito(wx, wz);
					if (fora <= 0 || fora > beira || !v.em(x, nivel, z).solida()) {
						continue;
					}
					int c = this.cortadoEm[z * w + x];
					for (int y = h - 1; c < 0 && y > nivel; y--) {
						if (v.em(x, y, z).solida()) {
							c = y + 1;
						}
					}
					if (c <= nivel + 1) {
						continue;
					}
					int alto = c - nivel - 1;
					// a margem plana em volta do leito, e dela para fora a subida
					double subida = fora - MARGEM_DO_LEITO;
					int degrau = nivel + 1;
					if (subida > 0) {
						double alcance = Math.min(beira - MARGEM_DO_LEITO, Math.max(1, alto / SUBIDA_DA_BEIRA
								* (0.7 + 0.6 * this.u(C_CORTE, Math.floorDiv(wx, 2), -6, Math.floorDiv(wz, 2)))));
						if (subida >= alcance) {
							continue;
						}
						degrau = Math.max(nivel + 1, nivel + 1 + (int) Math.round(alto * subida / alcance + (this.u(C_CORTE, wx, -7, wz) - 0.5) * 2));
					}
					if (degrau >= c) {
						continue;
					}
					int aco = ACO_PARA_FORA[0] + (int) ((ACO_PARA_FORA[1] - ACO_PARA_FORA[0] + 1) * this.u(C_CORTE, wx, -8, wz));
					for (int y = degrau; y < h; y++) {
						int i = (y * d + z) * w + x;
						if (v.em(x, y, z).solida()) {
							parte[i] = (byte) (y < degrau + aco ? Math.max(1, parte[i]) : 2);
						}
					}
					this.cortadoEm[z * w + x] = degrau;
					this.rampa.add(new int[] {x, z, degrau - 1});
				}
			}
		}

		/**
		 * A RAMPA DO LEITO (depois do corte): nas colunas da beira, o entulho do andar esmagado da laje do leito até logo abaixo do degrau,
		 * só no ar (nada do desenho sai: o baú, a escada, o vidro ficam) e em cima do firme (a laje e o que ficou); o de cima, a laje de
		 * entulho em metade. Desde a revisão da revisão (11/10/2026), em todo degrau, e não só no do andar logo acima do leito: o alto da
		 * coluna fica o do degrau, e não a laje do andar dele (a subida em degraus de um andar).
		 */
		void rampaDoLeito(Volume v) {
			if (this.rampa == null) {
				return;
			}
			for (int[] c : this.rampa) {
				int x = c[0];
				int z = c[1];
				for (int y = this.nivelDoLeito + 1; y <= c[2] && y < v.altura; y++) {
					if (v.em(x, y, z) != Peca.AR || !v.em(x, y - 1, z).solida()) {
						continue;
					}
					v.por(x, y, z, y == c[2] && this.u(C_CORTE, this.p.x0() + x, -9, this.p.z0() + z) < 0.5 ? Peca.ENTULHO_LAJE : Peca.ENTULHO);
				}
			}
		}

		/** As colunas do leito da cauda presa ({x, z} do desenho) e o y da laje dele; null sem o leito. */
		List<int[]> leito;
		int nivelDoLeito = -1;
		/** As colunas da rampa da beira do leito ({x, z, o y do alto do entulho}); null sem o leito. */
		List<int[]> rampa;

		/**
		 * O LEITO LIMPO no fim (depois do monte do desabamento, do monte da queda e do entulho de dentro, que caem nas colunas abertas): nada
		 * acima da laje, e a laje fechada onde tem o firme logo embaixo; o vão da escada e do poço (o ar embaixo) fica aberto, porque a laje
		 * nele ficaria pendurada (⛑ a integração: tampar o vão deixava 1 bloco pendurado no CorteDaQuedaTest.nadaPendurado). Sem o leito, nada.
		 */
		void limparOLeito(Volume v) {
			if (this.leito == null) {
				return;
			}
			int n = this.nivelDoLeito;
			for (int[] c : this.leito) {
				for (int y = n + 1; y < v.altura; y++) {
					if (v.em(c[0], y, c[1]) != Peca.AR && v.em(c[0], y, c[1]) != Peca.NADA) {
						v.por(c[0], y, c[1], Peca.AR);
					}
				}
				// a laje inteira onde ela tem o firme logo embaixo (o entulho que o desabar deixou no vão, o pedaço cortado); o vão da escada e do
				// poço (o ar embaixo) fica: a laje nele ficaria pendurada (o Balanco já rodou)
				Peca chao = v.em(c[0], n, c[1]);
				boolean apoiada = n == 0 || v.em(c[0], n - 1, c[1]).solida();
				if (apoiada && chao != Peca.LAJE && chao != Peca.LAJE_VIGA_X && chao != Peca.LAJE_VIGA_Z && chao != Peca.PISO && chao != Peca.PAREDE
						&& chao != Peca.PAREDE_GASTA && chao != Peca.PILAR && chao != Peca.BASE && chao != Peca.FAIXA && chao != Peca.QUEIMADO) {
					v.por(c[0], n, c[1], n == 0 ? Peca.PISO : Peca.LAJE);
				}
			}
		}

		/** O FERRO PUXADO (B com armação, D 4.1): em 30% das colunas de aço que ficaram para fora do corte, o alto dobra no rumo, de 1 a 3. */
		void ferroPuxado(Volume v) {
			double[] f = this.plano.rumoDoVoo();
			boolean emX = Math.abs(f[0]) >= Math.abs(f[1]);
			int dx = emX ? (f[0] < 0 ? -1 : 1) : 0;
			int dz = emX ? 0 : (f[1] < 0 ? -1 : 1);
			Peca viga = emX ? Peca.VIGA_X : Peca.VIGA_Z;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					int c = this.cortadoEm[z * v.largura + x];
					if (c < 0) {
						continue;
					}
					int topo = -1;
					for (int y = v.altura - 1; y >= c && topo < 0; y--) {
						if (v.em(x, y, z).solida()) {
							topo = y;
						}
					}
					int wx = this.p.x0() + x;
					int wz = this.p.z0() + z;
					if (topo < c || v.em(x, topo, z) != Peca.VIGA_Y || this.u(C_CORTE, wx, -4, wz) >= FERRO_PUXADO) {
						continue;
					}
					int n = VIGA_DEITADA[0] + (int) ((VIGA_DEITADA[1] - VIGA_DEITADA[0] + 1) * this.u(C_CORTE, wx, -5, wz));
					v.por(x, topo, z, viga);
					for (int i = 1; i < n && v.dentro(x + dx * i, topo, z + dz * i) && !v.em(x + dx * i, topo, z + dz * i).solida(); i++) {
						v.por(x + dx * i, topo, z + dz * i, viga);
					}
				}
			}
		}

		/**
		 * A FENDA QUE ABRE PARA CIMA (a crítica, 5b: o arrasado de mais de 4 andares, em todo jeito): para longe da beira do arrasado, a
		 * quebra sobe a inclinação (0,5 a 2,5 andares) a cada LARGURA_DA_QUEBRA blocos, com o ruído; acima dela cai, e o aço fica de 1 a 3
		 * acima. A beira: no rasante, a faixa do arrasado (a linha dentro do lote, da entrada à saída, mais a meia largura do arrasado), com uma
		 * inclinação de cada lado; no mergulho, o disco em volta da cratera (o mesmo do Plano.em: a cratera mais o arrasado do mergulho), com a
		 * inclinação pelo ângulo ao rumo do voo, da de trás à da frente, sem degrau (⛑ 10/10/2026, a revisão: o mergulho ficava de fora, e o
		 * disco cortava o prédio como um cilindro do piso ao telhado). No arrasado que a linha pegou no voo e que o Plano.em arrasa também
		 * pelo deslize (o lote que passa de T), a beira segue pelo deslize: a faixa de T ao último s arrasado do lote, com as pontas retas, e a
		 * inclinação do lado dela (⛑ 10/10/2026, a segunda revisão: a beira acabava em T, a entrada e a saída do corte, e a fenda subia com a
		 * distância a T ao lado do arrasado do deslize, um degrau de até 30 de pé ao lado da coluna arrasada). As lâminas finas que sobrarem o
		 * Balanco derruba. Devolve a quebra de cada coluna (0 fora da fenda).
		 */
		int[] fenda(Volume v, byte[] parte) {
			int w = v.largura;
			int h = v.altura;
			int d = v.profundidade;
			SplittableRandom q = this.sorteio(C_FENDA);
			double[] inclinacao = {entre(INCLINACAO, q.nextDouble()), entre(INCLINACAO, q.nextDouble())};
			double[][] ruido = ruido(w, d, q);
			double[][] borda = ruido(w, d, q);
			double[] a = this.corte.entrada();
			double[] b = this.corte.saida();
			double meia = this.corte.meiaDoArrasado();
			boolean mergulho = this.plano.jeito() == QuedaNaMetropole.Jeito.MERGULHO;
			double[] centro = this.plano.planejado();
			double disco = this.plano.cratera() + this.plano.arrasadoDoMergulho();
			double[] rumo = this.plano.rumoDoVoo();
			double[] peloDeslize = mergulho || !this.liga(RegraDoCorte.BEIRA_PELO_DESLIZE) ? null : this.arrasadoPeloDeslize(meia);
			int[] quebras = new int[w * d];
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					double px = this.p.x0() + x + 0.5;
					double pz = this.p.z0() + z + 0.5;
					double e;
					double incl;
					if (mergulho) {
						double ox = px - centro[0];
						double oz = pz - centro[1];
						double r = Math.sqrt(ox * ox + oz * oz);
						e = r - disco;
						double cos = r > 0 ? (ox * rumo[0] + oz * rumo[1]) / r : 0;
						incl = inclinacao[0] + (inclinacao[1] - inclinacao[0]) * (1 + cos) / 2;
					} else {
						e = QuedaNaMetropole.distSeg(px, pz, a[0], a[1], b[0], b[1]) - meia;
						incl = inclinacao[(b[0] - a[0]) * (pz - a[1]) - (b[1] - a[1]) * (px - a[0]) < 0 ? 0 : 1];
						if (peloDeslize != null) {
							// a faixa do deslize no plano de través dele (o s e o l horizontais), com as pontas retas: dentro dela, o arrasado
							double[] slh = this.plano.noPlanoDeTraves(1, px, 0, pz, Double.MAX_VALUE);
							double ds = Math.max(0, Math.max(peloDeslize[0] - slh[0], slh[0] - peloDeslize[1]));
							double dl = Math.max(0, Math.abs(slh[1]) - meia);
							double eDeslize = Math.sqrt(ds * ds + dl * dl);
							if (eDeslize < e) {
								e = eDeslize;
								incl = inclinacao[slh[1] < 0 ? 0 : 1];
							}
						}
					}
					if (this.corte.pelaFaixa()) {
						// o arrasado da FAIXA LARGA (a catástrofe, 11/10/2026): a fenda sobe a partir da beira dela (no mergulho, o disco irregular
						// no lugar do redondo: a mesma zona do Plano.em)
						double eFaixa = this.plano.foraDoArrasado(this.p, px, pz);
						e = mergulho ? eFaixa : Math.min(e, eFaixa);
					}
					if (e <= 0) {
						continue;
					}
					int quebra = (int) Math.max(1, Math.round(1 + incl * A * e / LARGURA_DA_QUEBRA + (ruido[x][z] - 0.5) * A * 0.8));
					int aco = 1 + (int) (borda[x][z] * 3);
					if (quebra + 1 >= h) {
						continue;
					}
					quebras[z * w + x] = quebra;
					for (int y = quebra + 1; y < h; y++) {
						int i = (y * d + z) * w + x;
						if (v.em(x, y, z).solida()) {
							parte[i] = (byte) Math.max(parte[i], y <= quebra + aco ? 1 : 2);
						}
					}
				}
			}
			return quebras;
		}

		/**
		 * O arrasado do DESLIZE no lote do arrasado que a linha pegou no voo (a entrada e a saída do corte vão só até T): {o menor s, o maior
		 * s} das colunas do lote que o Plano.em arrasa pelo deslize (o s até S, o l a até a meia largura do arrasado), ou null (o lote pegado
		 * no deslize, cuja entrada e saída já são as dele; o lote que não passa de T).
		 */
		double[] arrasadoPeloDeslize(double meia) {
			double sT = this.plano.sToque();
			if (this.corte.tau() >= sT || this.plano.sPlanejado() <= sT) {
				return null;
			}
			double sS = this.plano.sParada();
			double lo = Double.MAX_VALUE;
			double hi = -Double.MAX_VALUE;
			for (int x = this.p.x0(); x <= this.p.x1(); x++) {
				for (int z = this.p.z0(); z <= this.p.z1(); z++) {
					double[] slh = this.plano.noPlanoDeTraves(1, x + 0.5, 0, z + 0.5, 0);
					if (slh != null && slh[0] <= sS && Math.abs(slh[1]) <= meia) {
						lo = Math.min(lo, slh[0]);
						hi = Math.max(hi, slh[0]);
					}
				}
			}
			return lo > hi ? null : new double[] {lo, hi};
		}

		/**
		 * A BORDA QUEBRADA (fora do prédio da silhueta): a beira do que o corte tirou se esfarela, o primeiro bloco em BORDA_QUEBRADA[0], o
		 * segundo em BORDA_QUEBRADA[1] (pelo cortar: o aço fica).
		 */
		void bordaQuebrada(Volume v, byte[] parte) {
			int w = v.largura;
			int h = v.altura;
			int d = v.profundidade;
			int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
			byte[] anel = new byte[w * h * d];
			for (int volta = 0; volta < 2; volta++) {
				for (int y = 1; y < h; y++) {
					for (int z = 0; z < d; z++) {
						for (int x = 0; x < w; x++) {
							int i = (y * d + z) * w + x;
							if (parte[i] != 0 || anel[i] != 0 || !v.em(x, y, z).solida()) {
								continue;
							}
							boolean beira = false;
							for (int[] n : viz) {
								int xx = x + n[0];
								int yy = y + n[1];
								int zz = z + n[2];
								if (v.dentro(xx, yy, zz) && yy >= 1) {
									int j = (yy * d + zz) * w + xx;
									beira |= volta == 0 ? parte[j] != 0 : anel[j] == 1;
								}
							}
							if (beira && this.u(C_CORTE, this.p.x0() + x, this.p.piso() + y + 4096 * volta, this.p.z0() + z) < BORDA_QUEBRADA[volta]) {
								anel[i] = (byte) (volta + 1);
							}
						}
					}
				}
			}
			for (int i = 0; i < anel.length; i++) {
				if (anel[i] != 0) {
					parte[i] = 1;
				}
			}
		}

		/**
		 * A PARADA NO PRÉDIO (a crítica, 5a): o furo da fuselagem da fachada da entrada até S (o Plano.em), e os andares de cima do lado da
		 * entrada desabados sobre o nariz pelo desabamento de um lado (AQ:1047): o lado da entrada, a fração de quanto o nariz entrou mais 0,1
		 * (de 0,3 a 0,65, D 4.1), a quebra logo acima do furo (a coroa da fuselagem + 1), a inclinação de 0,5 a 2,5 andares.
		 */
		void desabaAEntrada(Volume v, SplittableRandom q) {
			int[] caixa = caixaDoCorpo(v);
			if (caixa == null) {
				return;
			}
			SplittableRandom s = this.sorteio(C_PARADA);
			double[] e = this.corte.entrada();
			double[] dist = {Math.abs(e[1] - this.p.z0()), Math.abs(e[0] - (this.p.x1() + 1)), Math.abs(e[1] - (this.p.z1() + 1)),
					Math.abs(e[0] - this.p.x0())};
			int lado = 0;
			for (int k = 1; k < 4; k++) {
				if (dist[k] < dist[lado]) {
					lado = k;
				}
			}
			double[] nariz = this.plano.parada();
			boolean emZ = lado == 0 || lado == 2;
			double fundo = emZ ? Math.abs(nariz[2] - e[1]) : Math.abs(nariz[0] - e[0]);
			int extensao = emZ ? caixa[3] - caixa[1] + 1 : caixa[2] - caixa[0] + 1;
			double fracao = Math.max(0.3, Math.min(0.65, fundo / Math.max(1, extensao) + 0.1));
			int andar = Math.max(1, (int) Math.ceil((2 * this.plano.medidas().raio() + 2) / A));
			Desabamento dz = new Desabamento(lado, fracao, andar, entre(INCLINACAO, s.nextDouble()), 0, 0, 0, 0, 0, 0, 0);
			desabarUmLado(v, dz, caixa, this.armacao, q);
		}

		// ------------------------------------------------------------------------------ o fogo e o vidro
		/**
		 * O VIDRO e o FOGO NAS FACHADAS (D 4.3 e 6): o vidro pela distância da faixa, da linha e do fogo; as plumas das aberturas (o fogo
		 * SOBE: nada embaixo); a borda de cima do rasgo e a coroa do alto cortado; no bairro queimado, os telhados, os toldos e o piso perto das
		 * aberturas.
		 */
		void fogoEVidro(Volume v) {
			if (this.liga(RegraDoCorte.PASSO_DO_VIDRO)) {
				this.vidro(v);
			}
			QuedaNaMetropole.Fogo f = this.plano.fogo();
			if (!f.tem()) {
				return;
			}
			double longe = distanciaAoLote(this.p, f.x(), f.z());
			// o fogo do tonel e as chamas espalhadas (a catástrofe, 11/10/2026: o Plano.chamas; sem elas, só o do tonel)
			boolean noFogo = false;
			for (double[] ch : this.plano.chamas()) {
				noFogo |= distanciaAoLote(this.p, ch[0], ch[1]) <= ch[2] * 1.25;
			}
			if (!noFogo && !this.queda.bairro()) {
				return;
			}
			if (!this.liga(RegraDoCorte.FOGO_QUE_SOBE)) {
				// só a prova do teste 8: a esfera do aeroporto (a mancha igual por todo lado) no lugar das plumas
				SplittableRandom q = this.sorteio(C_FULIGEM);
				int[] caixa = caixaDoCorpo(v);
				if (caixa != null) {
					for (int k = 0; k < 2 + q.nextInt(3); k++) {
						PrediosDoAeroporto.queimar(v, caixa[0] + q.nextInt(caixa[2] - caixa[0] + 1), 1 + q.nextInt(Math.max(1, v.altura - 2)),
								caixa[1] + q.nextInt(caixa[3] - caixa[1] + 1), 5 + q.nextInt(5), q);
					}
				}
				return;
			}
			double noBairro = Math.min(1, longe / Math.max(1, f.bairro()));
			if (this.queda.bairro()) {
				this.telhados(v, noBairro);
			}
			List<int[]> aberturas = aberturas(v, !this.liga(RegraDoCorte.ABERTURA_NA_PAREDE));
			double chanceDoBairro = this.queda.bairro() ? entre(PLUMAS_DO_BAIRRO, noBairro) : 0;
			for (int[] a : aberturas) {
				int wx = this.p.x0() + a[0];
				int wy = this.p.piso() + a[1];
				int wz = this.p.z0() + a[2];
				double chance = chanceDoBairro;
				if (this.plano.noFogo(wx, wz)) {
					// pela chama mais perto (o fogo do tonel ou uma espalhada)
					chance = Math.max(chance, PLUMA_PERTO - (PLUMA_PERTO - PLUMA_NA_BEIRA) * Math.min(1, this.plano.fogoEm(wx + 0.5, wz + 0.5)));
				}
				if (this.u(C_FULIGEM, wx, wy, wz) < chance) {
					this.pluma(v, a);
				}
			}
			if (this.queda.bairro()) {
				this.pisoQueimado(v, aberturas, entre(PISO_DO_BAIRRO, noBairro));
			}
			if (this.corte != null && this.parte != null && this.corte.classe() == QuedaNaMetropole.Classe.RASGO
					&& this.u(C_FULIGEM, 0, -1, 0) < BORDA_DO_RASGO) {
				this.bordaDoRasgo(v);
			}
			if (this.cortadoEm != null && this.u(C_FULIGEM, 0, -2, 0) < COROA) {
				this.coroa(v);
			}
		}

		/** Uma PLUMA: da parede logo acima da abertura, de 2 a 6 blocos para cima, abrindo 1 a cada 2 (até 1 de cada lado), só na fachada. */
		void pluma(Volume v, int[] a) {
			int x = a[0];
			int y = a[1];
			int z = a[2];
			int nx = a[3];
			int nz = a[4];
			int ux = nz != 0 ? 1 : 0;
			int uz = nx != 0 ? 1 : 0;
			int wx = this.p.x0() + x;
			int wy = this.p.piso() + y;
			int wz = this.p.z0() + z;
			int altura = PLUMA[0] + (int) ((PLUMA[1] - PLUMA[0] + 1) * this.u(C_FULIGEM, wx, wy + 8192, wz));
			for (int k = 1; k <= altura && y + k < v.altura; k++) {
				if (k > 1 && vao(v.em(x, y + k, z))) {
					// a pluma para na abertura de cima
					break;
				}
				int meia = Math.min(1, (k - 1) / 2);
				for (int t = -meia; t <= meia; t++) {
					int xx = x + t * ux;
					int zz = z + t * uz;
					if (!queima(v.em(xx, y + k, zz)) || !visivel(v, xx, y + k, zz, nx, nz)) {
						continue;
					}
					if (this.u(C_FULIGEM, this.p.x0() + xx, wy + k, this.p.z0() + zz) < 0.9 - 0.07 * (k - 1)) {
						v.por(xx, y + k, zz, Peca.QUEIMADO);
					}
				}
			}
		}

		/** A borda de cima do rasgo (a bola de fogo do tanque da asa): de 2 a 4 queimados logo acima do que o corte tirou, em cada coluna. */
		void bordaDoRasgo(Volume v) {
			int w = v.largura;
			int d = v.profundidade;
			int k = QUEIMADOS_DO_RASGO[0] + (int) ((QUEIMADOS_DO_RASGO[1] - QUEIMADOS_DO_RASGO[0] + 1) * this.u(C_FULIGEM, 0, -3, 0));
			for (int x = 0; x < w; x++) {
				for (int z = 0; z < d; z++) {
					int topo = -1;
					for (int y = v.altura - 1; y >= 1 && topo < 0; y--) {
						if (this.parte[(y * d + z) * w + x] != 0) {
							topo = y;
						}
					}
					for (int j = 1; topo > 0 && j <= k && topo + j < v.altura; j++) {
						if (queima(v.em(x, topo + j, z)) && this.u(C_FULIGEM, this.p.x0() + x, this.p.piso() + topo + j, this.p.z0() + z) < 0.85) {
							v.por(x, topo + j, z, Peca.QUEIMADO);
						}
					}
				}
			}
		}

		/** A coroa do alto cortado: de 1 a 3 queimados logo abaixo do corte, em cada coluna dele. */
		void coroa(Volume v) {
			int k = QUEIMADOS_DA_COROA[0] + (int) ((QUEIMADOS_DA_COROA[1] - QUEIMADOS_DA_COROA[0] + 1) * this.u(C_FULIGEM, 0, -4, 0));
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					int c = this.cortadoEm[z * v.largura + x];
					for (int j = 1; c > 0 && j <= k && c - j >= 1; j++) {
						if (queima(v.em(x, c - j, z)) && this.u(C_FULIGEM, this.p.x0() + x, this.p.piso() + c - j, this.p.z0() + z) < 0.85) {
							v.por(x, c - j, z, Peca.QUEIMADO);
						}
					}
				}
			}
		}

		/** Os telhados de telha e os toldos do bairro queimado somem, em manchas (o ruído suave do lote), na fração dada pela distância do fogo. */
		void telhados(Volume v, double noBairro) {
			SplittableRandom q = this.sorteio(C_BAIRRO);
			double[][] mancha = ruido(v.largura, v.profundidade, q);
			double fracao = entre(TELHADOS_DO_BAIRRO, noBairro);
			for (int y = 1; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						Peca pc = v.em(x, y, z);
						boolean telhado = switch (pc) {
							case TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE, TOLDO_VERMELHO, TOLDO_VERDE, TOLDO_AZUL -> true;
							default -> false;
						};
						if (telhado && mancha[x][z] < fracao) {
							v.por(x, y, z, Peca.AR);
						}
					}
				}
			}
		}

		/** O piso logo atrás das aberturas, no bairro queimado: o primeiro piso de baixo (até 3) enegrece, na chance dada. */
		void pisoQueimado(Volume v, List<int[]> aberturas, double chance) {
			for (int[] a : aberturas) {
				int x = a[0] - a[3];
				int z = a[2] - a[4];
				for (int y = a[1] - 1; y >= Math.max(0, a[1] - 3); y--) {
					Peca pc = v.em(x, y, z);
					if (!pc.solida()) {
						continue;
					}
					boolean piso = pc == Peca.PISO || pc == Peca.LAJE || pc == Peca.LAJE_VIGA_X || pc == Peca.LAJE_VIGA_Z;
					if (piso && this.u(C_BAIRRO, this.p.x0() + x, this.p.piso() + y, this.p.z0() + z) < chance) {
						v.por(x, y, z, Peca.QUEIMADO);
					}
					break;
				}
			}
		}

		/**
		 * O VIDRO (D 4.3): na faixa e até PERTO_DA_FAIXA dela, e no raio do fogo, vazio 70 / quebrado 30; na onda (até 20 a 40 da linha,
		 * sorteado por prédio), inteiro 10 / quebrado 40 / vazio 50; no bairro queimado, vazio 80; além, o do desenho.
		 */
		void vidro(Volume v) {
			double onda = entre(ONDA, this.u(C_VIDRO, 0, -1, 0));
			FaixaDoAviao.Medidas m = this.plano.medidas();
			FaixaDoAviao.Variante va = this.plano.variante();
			double meia = va.meiaEnvergadura();
			double fundo = FaixaDoAviao.fundo(m, va, FaixaDoAviao.inteiro(va));
			double topo = m.topoDaDeriva();
			boolean mergulho = this.plano.jeito() == QuedaNaMetropole.Jeito.MERGULHO;
			double sT = this.plano.sToque();
			double sS = this.plano.sParada();
			for (int y = 1; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						Peca pc = v.em(x, y, z);
						if (!Arquiteto.vidro(pc)) {
							continue;
						}
						int wx = this.p.x0() + x;
						int wy = this.p.piso() + y;
						int wz = this.p.z0() + z;
						double aFaixa = Double.MAX_VALUE;
						double aLinha = Double.MAX_VALUE;
						for (int seg = 0; seg < (mergulho ? 1 : 2); seg++) {
							double[] slh = this.plano.noPlanoDeTraves(seg, wx + 0.5, wy + 0.5, wz + 0.5, ONDA[1]);
							if (slh == null) {
								continue;
							}
							double s0 = seg == 0 ? 0 : sT;
							double s1 = seg == 0 ? Math.min(sT, sS) : sS;
							double ds = Math.max(0, Math.max(s0 - slh[0], slh[0] - s1));
							double dl = Math.max(0, Math.abs(slh[1]) - meia);
							double dh = Math.max(0, Math.max(fundo - slh[2], slh[2] - topo));
							aFaixa = Math.min(aFaixa, Math.sqrt(ds * ds + dl * dl + dh * dh));
							aLinha = Math.min(aLinha, Math.sqrt(ds * ds + slh[1] * slh[1] + slh[2] * slh[2]));
						}
						double uu = this.u(C_VIDRO, wx, wy, wz);
						Peca nova;
						if (aFaixa <= PERTO_DA_FAIXA || this.plano.noFogo(wx, wz)) {
							nova = uu < 0.7 ? Peca.AR : quebrado(pc);
						} else if (aLinha <= onda) {
							nova = uu < 0.5 ? Peca.AR : uu < 0.9 ? quebrado(pc) : pc;
						} else if (this.queda.bairro()) {
							nova = uu < VIDRO_DO_BAIRRO ? Peca.AR : pc;
						} else {
							continue;
						}
						if (nova != pc) {
							v.por(x, y, z, nova, v.rumo(x, y, z));
						}
					}
				}
			}
		}

		static Peca quebrado(Peca pc) {
			return switch (pc) {
				case VIDRO_X -> Peca.VIDRO_QUEBRADO_X;
				case VIDRO_Z -> Peca.VIDRO_QUEBRADO_Z;
				default -> pc;
			};
		}

		// ------------------------------------------------------------------------------------- o monte
		/**
		 * O MONTE DA QUEDA dentro do lote golpeado (o plano, 3.6; a crítica, 8: "uma função só, lida pelo Arquiteto dentro do lote e pelo
		 * ObrasDaQueda fora"): a altura do Plano.monte, onde o chão do lote está a céu aberto acima do monte; quase sempre entulho, às vezes
		 * concreto ou uma viga caída no rumo do avião.
		 */
		void monte(Volume v) {
			if (!this.golpe()) {
				return;
			}
			double[] f = this.corte.tau() >= this.plano.sToque() ? this.plano.rumoDoDeslize() : this.plano.rumoDoVoo();
			boolean emX = Math.abs(f[0]) >= Math.abs(f[1]);
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					int wx = this.p.x0() + x;
					int wz = this.p.z0() + z;
					double hh = this.plano.monte(wx, wz);
					if (hh <= 0 || !v.em(x, 0, z).solida()) {
						continue;
					}
					int n = (int) Math.floor(hh);
					boolean meia = hh - n >= 0.5;
					int topo = n + (meia ? 1 : 0);
					boolean coberto = false;
					for (int y = topo + 1; y < v.altura && !coberto; y++) {
						coberto = v.em(x, y, z).solida();
					}
					if (coberto) {
						continue;
					}
					for (int y = 1; y <= n && y < v.altura; y++) {
						if (v.em(x, y, z).solida()) {
							continue;
						}
						double u = this.u(C_MONTE, wx, this.p.piso() + y, wz);
						v.por(x, y, z, u < 0.08 ? (emX ? Peca.VIGA_X : Peca.VIGA_Z) : u < 0.3 ? Peca.CONCRETO : Peca.ENTULHO);
					}
					if (meia && n + 1 < v.altura && !v.em(x, n + 1, z).solida()) {
						v.por(x, n + 1, z, Peca.ENTULHO_LAJE);
					}
				}
			}
		}
	}

	static double entre(double[] faixa, double u) {
		return faixa[0] + (faixa[1] - faixa[0]) * u;
	}

	// ----------------------------------------------------------------------------- o loot (M3d)
	/**
	 * A categoria do loot do prédio (a tabela data/devilsden_ruinas/loot_tables/chests/CATEGORIA.json,
	 * gerada por lab/gera_loot.py); null para quem não guarda nada (a praça, o parque). Proposta do agente
	 * para o pedido do dono de 04/10/2026: "baús com itens comuns do jogo por tipo de prédio, trocados
	 * pelos itens próprios quando existirem".
	 */
	public static String categoriaDoLoot(Tipo tipo) {
		return switch (tipo) {
			case CASA, SOBRADO, EDIFICIO -> "casa";
			case TORRE -> "escritorio";
			case MERCADO, CONVENIENCIA -> "mercado";
			case FARMACIA, HOSPITAL -> "farmacia";
			case POSTO -> "posto";
			case DELEGACIA -> "delegacia";
			case PRESIDIO -> "presidio";
			case ESCOLA -> "escola";
			case SHOPPING, LOJA -> "shopping";
			case IGREJA -> "igreja";
			case BOMBEIROS -> "bombeiros";
			case GALPAO, ESTACIONAMENTO -> "galpao";
			case ESQUELETO -> "obra";
			case MURO -> "entulho";
			// o aeroporto (M4A1d), provisório como o resto: o terminal como o shopping, o hangar como o galpão, a torre como o escritório
			case TERMINAL -> "shopping";
			case HANGAR -> "galpao";
			// a borracharia de beira de estrada (a 3R, 31/10/2026): a oficina pequena
			case BORRACHARIA -> "galpao";
			// o posto de saúde (a 4R, 06/11/2026): a farmácia
			case POSTO_DE_SAUDE -> "farmacia";
			case TORRE_DE_CONTROLE -> "escritorio";
			// a ferrovia (M4A1b)
			case ARMAZEM, PATIO_DE_CARGA -> "galpao";
			case ESTACAO -> "escritorio";
			// o comércio (16/10/2026), provisório como o resto: a agência como o escritório, a oficina como o galpão; a feira não guarda
			case BANCO -> "escritorio";
			case OFICINA -> "galpao";
			case PRACA, PARQUE, TANQUES, PORTICO, PLATAFORMA, ROTATORIA, FEIRA -> null;
		};
	}

	/**
	 * Quantos guardados o prédio tinha, antes do estrago: pelo tipo e pelo tamanho, com sorteio (nem
	 * todo prédio tem; nenhum tipo tem sempre o mesmo número). No máximo 12.
	 */
	static int quantosGuardados(Predio p, SplittableRandom q) {
		double u = q.nextDouble();
		int andares = Math.max(1, p.andares());
		int n = switch (p.tipo()) {
			case CASA -> (u < 0.55 ? 1 : 0) + (andares >= 2 && u < 0.12 ? 1 : 0);
			case SOBRADO -> (int) Math.round(andares * (0.25 + 0.5 * u));
			case EDIFICIO -> (int) Math.round(andares * (0.15 + 0.3 * u));
			case TORRE -> (int) Math.round(andares * (0.12 + 0.25 * u));
			case ESQUELETO -> u < 0.25 ? 1 : 0;
			case MURO -> u < 0.2 ? 1 : 0;
			case LOJA -> 1 + (u < 0.35 ? 1 : 0);
			case FARMACIA, CONVENIENCIA -> 1 + (int) (u * 3);
			case POSTO, IGREJA -> 1 + (u < 0.5 ? 1 : 0);
			case MERCADO -> 3 + (int) (u * 4);
			case HOSPITAL -> 2 + (int) (andares * (0.3 + 0.4 * u));
			case DELEGACIA, BOMBEIROS -> 2 + (int) (u * 3);
			case PRESIDIO -> 3 + (int) (u * 5);
			case ESCOLA, GALPAO -> 2 + (int) (u * 4);
			case SHOPPING -> 4 + (int) (u * 7);
			case ESTACIONAMENTO -> u < 0.3 ? 1 : 0;
			case TERMINAL -> 4 + (int) (u * 9);
			case HANGAR -> 2 + (int) (u * 5);
			case BORRACHARIA -> u < 0.5 ? 1 : 0;
			case POSTO_DE_SAUDE -> 1 + (int) (u * 3);
			case TORRE_DE_CONTROLE -> 1 + (int) (u * 3);
			case ARMAZEM -> 3 + (int) (u * 5);
			case PATIO_DE_CARGA -> u < 0.3 ? 1 : 0;
			case ESTACAO -> 1 + (int) (u * 3);
			case BANCO -> 1 + (int) (u * 2) + (andares >= 2 ? 1 : 0);
			case OFICINA -> 1 + (int) (u * 3);
			case PRACA, PARQUE, TANQUES, PORTICO, PLATAFORMA, ROTATORIA, FEIRA -> 0;
		};
		return Math.min(12, n);
	}

	/** O mercado, a conveniência, o posto, o galpão, o estacionamento e os bombeiros guardam também em barris. */
	static boolean usaBarril(Tipo tipo) {
		return switch (tipo) {
			case MERCADO, CONVENIENCIA, POSTO, GALPAO, ESTACIONAMENTO, BOMBEIROS, HANGAR, ARMAZEM, PATIO_DE_CARGA, PRESIDIO, OFICINA -> true;
			default -> false;
		};
	}

	/**
	 * Os GUARDADOS (M3d): baús e barris onde sobrou piso, debaixo de um teto (menos no muro, a ruína sem
	 * teto), encostados numa parede, longe da escada, um por andar sorteado (depois repete). No prédio
	 * mais destruído, uma parte sumiu: cada um fica com a chance 0,45 + 0,55 × estado. Sorteio próprio
	 * do prédio: não mexe no resto do desenho.
	 */
	static void guardar(Volume v, Predio p) {
		if (categoriaDoLoot(p.tipo()) == null) {
			return;
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ 0x10_07L));
		int quantos = 0;
		for (int k = quantosGuardados(p, q); k > 0; k--) {
			if (q.nextDouble() < 0.45 + 0.55 * p.estado()) {
				quantos++;
			}
		}
		if (quantos == 0) {
			return;
		}
		// os lugares de cada andar (a altura do piso + 1)
		boolean teto = p.tipo() != Tipo.MURO;
		java.util.TreeMap<Integer, List<int[]>> porAndar = new java.util.TreeMap<>();
		for (int y = 1; y + 1 < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					int parede = lugarDeGuardar(v, x, y, z, teto);
					if (parede >= 0) {
						porAndar.computeIfAbsent(y, k -> new ArrayList<>()).add(new int[] {x, z, parede});
					}
				}
			}
		}
		if (porAndar.isEmpty()) {
			return;
		}
		List<Integer> andares = new ArrayList<>(porAndar.keySet());
		for (int i = andares.size() - 1; i > 0; i--) {
			int j = q.nextInt(i + 1);
			Integer troca = andares.get(i);
			andares.set(i, andares.get(j));
			andares.set(j, troca);
		}
		boolean barris = usaBarril(p.tipo());
		int postos = 0;
		for (int volta = 0; postos < quantos && volta < 12; volta++) {
			for (int a = 0; a < andares.size() && postos < quantos; a++) {
				int y = andares.get(a);
				List<int[]> lugares = porAndar.get(y);
				for (int tentativa = 0; tentativa < 6; tentativa++) {
					int[] c = lugares.get(q.nextInt(lugares.size()));
					// o lugar ainda está livre (outro guardado pode ter ocupado ao lado)?
					if (lugarDeGuardar(v, c[0], y, c[1], teto) < 0 || vizinhoGuardado(v, c[0], y, c[1])) {
						continue;
					}
					int rumo = (c[2] + 2) & 3;
					double s = q.nextDouble();
					if (barris && s < 0.6) {
						v.por(c[0], y, c[1], s < 0.18 ? Peca.BARRIL_DEITADO : Peca.BARRIL, rumo);
					} else {
						v.por(c[0], y, c[1], Peca.BAU, rumo);
					}
					postos++;
					break;
				}
			}
		}
	}

	/**
	 * Dá para guardar algo em (x, y, z)? O piso embaixo, o ar ali e em cima, um teto até 3 andares acima
	 * (se 'teto': o galpão e o átrio do shopping são altos), longe da escada e com uma parede ao lado. Devolve o lado da parede (0 norte, 1 leste,
	 * 2 sul, 3 oeste), ou -1.
	 */
	private static int lugarDeGuardar(Volume v, int x, int y, int z, boolean teto) {
		Peca chao = v.em(x, y - 1, z);
		boolean piso = chao == Peca.PISO || chao == Peca.LAJE || chao == Peca.LAJE_VIGA_X || chao == Peca.LAJE_VIGA_Z;
		// o vão: AR dentro do prédio; NADA no lote aberto (o muro), que a Construcao também deixa vazio
		if (!piso || v.em(x, y, z).solida() || v.em(x, y + 1, z).solida() || pertoDeEscada(v, x, y, z)) {
			return -1;
		}
		boolean coberto = !teto;
		for (int k = 2; k <= 3 * A && !coberto; k++) {
			coberto = v.em(x, y + k, z).solida();
		}
		if (!coberto) {
			return -1;
		}
		int[][] lados = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
		for (int lado = 0; lado < 4; lado++) {
			if (encostavel(v.em(x + lados[lado][0], y, z + lados[lado][1]))) {
				return lado;
			}
		}
		return -1;
	}

	/** Uma parede de verdade, para encostar (não o vidro, a grade, o portão nem a escada). */
	private static boolean encostavel(Peca peca) {
		return switch (peca) {
			case PAREDE, PAREDE_GASTA, BASE, PILAR, FAIXA, CONCRETO, CHAPA, PAINEL_VERMELHO, PAINEL_AZUL, PAINEL_VERDE, PAINEL_AMARELO,
					PAINEL_BRANCO -> true;
			default -> false;
		};
	}

	/** Já há um guardado colado (dois lado a lado viram o baú duplo do jogo). */
	private static boolean vizinhoGuardado(Volume v, int x, int y, int z) {
		for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
			Peca peca = v.em(x + d[0], y, z + d[1]);
			if (peca == Peca.BAU || peca == Peca.BARRIL || peca == Peca.BARRIL_DEITADO) {
				return true;
			}
		}
		return false;
	}

	/** O que é teto ou telhado (o estabelecimento de 1 andar perde em pedaços; as vigas ficam). */
	private static boolean cobertura(Peca peca) {
		return switch (peca) {
			case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO, TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE, CHAPA -> true;
			default -> painel(peca);
		};
	}

	static boolean painel(Peca peca) {
		return peca == Peca.PAINEL_VERMELHO || peca == Peca.PAINEL_AZUL || peca == Peca.PAINEL_VERDE || peca == Peca.PAINEL_AMARELO
				|| peca == Peca.PAINEL_BRANCO;
	}

	/** Tira o bloco: o concreto cai; na laje com viga, fica a viga; no pilar, às vezes a coluna de aço. */
	private static void cortar(Volume v, int x, int y, int z, boolean armacao, SplittableRandom r) {
		Peca atual = v.em(x, y, z);
		if (!atual.solida() || atual == Peca.CHAO) {
			return;
		}
		Peca resto = switch (atual) {
			case LAJE_VIGA_X -> armacao && r.nextDouble() < 0.8 ? Peca.VIGA_X : Peca.AR;
			case LAJE_VIGA_Z -> armacao && r.nextDouble() < 0.8 ? Peca.VIGA_Z : Peca.AR;
			case PILAR -> armacao && r.nextDouble() < 0.7 ? Peca.VIGA_Y : Peca.AR;
			case VIGA_X, VIGA_Y, VIGA_Z, VERGALHAO -> atual;
			default -> Peca.AR;
		};
		v.por(x, y, z, resto);
	}

	/** Um ruído suave de 0 a 1 na planta do lote (quadrados de 4 blocos interpolados). */
	static double[][] ruido(int w, int d, SplittableRandom r) {
		int gw = w / 4 + 2;
		int gd = d / 4 + 2;
		double[][] grade = new double[gw][gd];
		for (int i = 0; i < gw; i++) {
			for (int j = 0; j < gd; j++) {
				grade[i][j] = r.nextDouble();
			}
		}
		double[][] saida = new double[w][d];
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				double gx = x / 4.0;
				double gz = z / 4.0;
				int i = (int) gx;
				int j = (int) gz;
				double fx = gx - i;
				double fz = gz - j;
				double a = grade[i][j] + (grade[i + 1][j] - grade[i][j]) * fx;
				double b = grade[i][j + 1] + (grade[i + 1][j + 1] - grade[i][j + 1]) * fx;
				saida[x][z] = a + (b - a) * fz;
			}
		}
		return saida;
	}

	// ------------------------------------------------------------------------------- desabar
	/**
	 * DESABAR: o que não está ligado ao chão (pelas seis faces, até o y 0) cai. Um terço do que cai vira
	 * entulho em cima do primeiro bloco firme lá embaixo. Depois disso, nada fica voando.
	 */
	static void desabar(Volume v, SplittableRandom r) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] preso = new boolean[w * h * d];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[(z * w) + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] vizinhos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : vizinhos) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (!v.dentro(x, y, z)) {
					continue;
				}
				int i = (y * d + z) * w + x;
				if (!preso[i] && v.em(x, y, z).solida()) {
					preso[i] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		for (int y = 1; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = (y * d + z) * w + x;
					if (preso[i] || !v.em(x, y, z).solida()) {
						continue;
					}
					v.por(x, y, z, Peca.AR);
					if (r.nextDouble() < 0.33) {
						int yy = y - 1;
						while (yy > 0 && !(preso[(yy * d + z) * w + x] && v.em(x, yy, z).solida())) {
							yy--;
						}
						if (!v.em(x, yy + 1, z).solida() && yy + 1 < y) {
							v.por(x, yy + 1, z, Peca.ENTULHO);
							preso[((yy + 1) * d + z) * w + x] = true;
						}
					}
				}
			}
		}
	}

	/**
	 * O entulho pelos pisos, em MONTES: em cada andar, um monte para cada 6 blocos que a chance cobriria,
	 * cada um de raio 1 ou 2, mais alto no meio (o bloco inteiro e, às vezes, outro em cima) e com lajes
	 * na borda; e uns poucos pedaços soltos. Mais no prédio mais destruído; nunca em cima da escada nem
	 * colado nela.
	 * ⛑ 06/10/2026 — espalhado por igual (e depois com um ruído suave), o salão do shopping virou um campo
	 * de cubos soltos (rodadas 2 e 3 do m3c2): o que desaba junta em montes.
	 */
	static void entulhoDentro(Volume v, double estado, SplittableRandom r) {
		double chance = 0.03 + 0.14 * (1 - estado);
		for (int y = 0; y + 1 < v.altura; y++) {
			java.util.List<int[]> pisos = new java.util.ArrayList<>();
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (livreParaEntulho(v, x, y, z)) {
						pisos.add(new int[] {x, z});
					}
				}
			}
			if (pisos.isEmpty()) {
				continue;
			}
			for (int[] c : pisos) {
				if (r.nextDouble() < chance * 0.15) {
					v.por(c[0], y + 1, c[1], r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
			int montes = (int) Math.floor(pisos.size() * chance / 6.0 + r.nextDouble());
			for (int m = 0; m < montes; m++) {
				int[] c = pisos.get(r.nextInt(pisos.size()));
				int raio = 1 + r.nextInt(2);
				for (int dx = -raio; dx <= raio; dx++) {
					for (int dz = -raio; dz <= raio; dz++) {
						double d = Math.hypot(dx, dz);
						int x = c[0] + dx;
						int z = c[1] + dz;
						if (d > raio + 0.3 || !livreParaEntulho(v, x, y, z) || r.nextDouble() >= 0.9 - 0.3 * d) {
							continue;
						}
						boolean meio = dx == 0 && dz == 0;
						v.por(x, y + 1, z, meio || r.nextDouble() < 0.55 ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
						if (meio && v.em(x, y + 2, z) == Peca.AR) {
							v.por(x, y + 2, z, r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
						}
					}
				}
			}
		}
	}

	/** Dá para pôr entulho em cima deste bloco? (é piso, laje ou telhado, com ar em cima e longe da escada) */
	private static boolean livreParaEntulho(Volume v, int x, int y, int z) {
		Peca chao = v.em(x, y, z);
		boolean piso = chao == Peca.PISO || chao == Peca.LAJE || chao == Peca.LAJE_VIGA_X || chao == Peca.LAJE_VIGA_Z || chao == Peca.TELHADO;
		return piso && v.em(x, y + 1, z) == Peca.AR && !pertoDeEscada(v, x, y + 1, z);
	}

	/**
	 * A bomba de combustível tem dois blocos: a metade que ficou sem a outra (o estrago levou uma) sai
	 * também. No jogo, a metade sozinha sumiria no primeiro toque.
	 */
	static void consertarBombas(Volume v) {
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == Peca.BOMBA_BAIXO && (v.em(x, y + 1, z) != Peca.BOMBA_CIMA || v.rumo(x, y + 1, z) != v.rumo(x, y, z))) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == Peca.BOMBA_CIMA && v.em(x, y - 1, z) != Peca.BOMBA_BAIXO) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
	}

	/**
	 * As peças de várias partes do comércio (16/10/2026) que o estrago partiu saem inteiras: o CAIXA ELETRÔNICO sem a outra metade (como a
	 * bomba) e a PORTA DO COFRE fora de um quadrado de 2 × 2 do mesmo rumo (o disco não fica pela metade). Não sorteia nada.
	 */
	static void consertarComercio(Volume v) {
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) != Peca.CAIXA_ELETRONICO) {
						continue;
					}
					boolean emCima = v.em(x, y + 1, z) == Peca.CAIXA_ELETRONICO;
					boolean embaixo = v.em(x, y - 1, z) == Peca.CAIXA_ELETRONICO;
					// a de baixo pede a de cima; a de cima pede a de baixo; três empilhados não existem no desenho
					if (!emCima && !embaixo || emCima && embaixo) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		boolean mudou = true;
		while (mudou) {
			mudou = false;
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						if (v.em(x, y, z) == Peca.PORTA_DO_COFRE && !noQuadradoDoCofre(v, x, y, z)) {
							v.por(x, y, z, Peca.AR);
							mudou = true;
						}
					}
				}
			}
		}
	}

	/**
	 * O FOSSO da oficina (⛑ 16/10/2026, a revisão): no mundo, a Construcao cava o FOSSO (o piso e o bloco de baixo) e o degrau (o piso); no
	 * desenho eles são peças sólidas, e o desabar (o pedaço do telhado que a explosão soltou cai no primeiro sólido de baixo) pode deixar o
	 * entulho em cima deles, que no mundo voaria sobre o buraco (1 em ~1.500 oficinas com a explosão em cima do fosso, a medida da revisão).
	 * A célula do fosso com algo sólido em cima vira o ENTULHO que tapou o buraco ali. Não sorteia nada.
	 */
	static void taparOFosso(Volume v) {
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				Peca chao = v.em(x, 0, z);
				if ((chao == Peca.FOSSO || chao == Peca.FOSSO_DEGRAU) && v.em(x, 1, z).solida()) {
					v.por(x, 0, z, Peca.ENTULHO);
				}
			}
		}
	}

	/** A parte da porta do cofre está num quadrado de 2 × 2 de partes do mesmo rumo (no plano dela: a direita é o rumo + 1)? */
	private static boolean noQuadradoDoCofre(Volume v, int x, int y, int z) {
		int rumo = v.rumo(x, y, z);
		int dx = Estabelecimentos.dx((rumo + 1) & 3);
		int dz = Estabelecimentos.dz((rumo + 1) & 3);
		for (int a = -1; a <= 0; a++) {
			for (int b = -1; b <= 0; b++) {
				boolean todas = true;
				for (int i = 0; i <= 1 && todas; i++) {
					for (int j = 0; j <= 1 && todas; j++) {
						int px = x + dx * (a + i);
						int pz = z + dz * (a + i);
						int py = y + b + j;
						todas = v.em(px, py, pz) == Peca.PORTA_DO_COFRE && v.rumo(px, py, pz) == rumo;
					}
				}
				if (todas) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean pertoDeEscada(Volume v, int x, int y, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (v.em(x + dx, y + dy, z + dz).escada()) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
