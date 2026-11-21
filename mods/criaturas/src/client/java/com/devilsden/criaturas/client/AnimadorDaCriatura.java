package com.devilsden.criaturas.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.joml.Vector3f;

import com.devilsden.criaturas.acoes.Acao;
import com.devilsden.criaturas.acoes.Esqueleto;
import com.devilsden.criaturas.acoes.JeitoDasAcoes;
import com.devilsden.criaturas.acoes.Passada;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Marcas;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/**
 * O ANIMADOR da criatura (a V3, 20/11/2026; o contrato da V0, a família V-c, o arquivo da V3): a cada quadro, depois do fenótipo
 * ({@link AplicaFenotipo}), põe o corpo inteiro, e a pose de partida da biblioteca fica de fora ({@code modelo.pose(null)}).
 * <ol>
 * <li><b>A ação da vez</b> (as {@link AcoesDaCriatura}, o JSON por ação): pela FASE (o sair da terra no EMERGINDO, o enterrar no ENTERRANDO e na
 * SUMIDA, o atordoado com o tremor em laço, o levantar de 1 s), pelo ÚLTIMO EVENTO ({@code criatura.ultimoEvento()}: o bote 100, o grito 101,
 * o aviso 102, o levantar 103, o recuo 104 com o tremor enquanto a marca RECUANDO durar, o sem efeito 105, o roer 106, o bater 107) ou pela
 * marca DE_PE; senão, A BASE: o rastejar (o corpo tocado pela FASE do passo) misturado com a espera (uma de 2, escolhida a cada parada) pela
 * velocidade. A troca mistura as duas pelo {@code "mistura"} do JSON; tudo SOMA no {@code KeyframeAnimations} (o peso é o {@code f} do
 * {@code animate}). Na fuga do fogo (FUGINDO), o debater soma por cima.</li>
 * <li><b>O esqueleto</b> ({@link Esqueleto}, a conta pura do {@code ModelPart}): a escalada (a raiz gira −90° com a marca ESCALANDO), o IK de 2
 * ossos dos APOIOS (a {@link Passada}: as fases pelo gene, o passo que não escorrega, o arco; a mão e o pé apontados), o balanço dos braços que
 * não são apoio e a CABEÇA que segue o jogador (o {@code cabecaYaw} e o {@code cabecaPitch} como giros no mundo, repartidos no pescoço e na
 * cabeça).</li>
 * </ol>
 * <b>Nada com cara de padrão</b> (os sais {@code 0xA1FA_03NN}; o {@link JeitoDasAcoes}): a velocidade das ações × 0,88 a 1,12 pela semente;
 * o LADO da criatura (o espelho, a esquerda pela direita, em metade das sementes), fixo, em TODA ação espelhável (as presas à fase, as de
 * evento, o de pé, a base e o debater: toda ação sai da base e volta a ela do mesmo lado, e a emenda não abre o espelho); a AMPLITUDE do
 * tremor × 0,7 a 1,3 pela semente, só no desvio em volta do fundo da parte do tremor ({@link #tocar}); a espera escolhida a cada parada; o
 * balanço dos braços soltos; o andar pelo gene da V2. Na vitrine ({@code dd_acao:<ação>}), a ação toca do lado da criatura, como no jogo, e o
 * {@code :espelho} mostra o outro lado.
 * <p>
 * Sem nenhuma ação lida (a pasta vazia, o JSON recusado), nada muda: a pose de partida da biblioteca fica.
 */
public final class AnimadorDaCriatura {
	static final long SAL_VELOCIDADE = 0xA1FA_0300L;
	static final long SAL_ESPERA = 0xA1FA_0304L;
	static final long SAL_BALANCO = 0xA1FA_0305L;
	static final long SAL_BALANCO_FORCA = 0xA1FA_0307L;
	static final long SAL_BALANCO_FASE = 0xA1FA_0308L;
	/**
	 * A VITRINE DAS AÇÕES (a prova da V3 no jogo, o roteiro {@code alpha-v3}): a criatura SEM IA (a vitrine do {@code /dd criatura vitrine})
	 * com o nome {@code dd_acao:<ação>} toca a ação em laço do LADO da criatura, como no jogo, e {@code :espelho} INVERTE o lado (na destra, a
	 * espelhada; na canhota, a sem espelho); {@code dd_acao:rastejar:<blocos/s>} e
	 * {@code dd_acao:debater:<blocos/s>} andam no lugar (a esteira), {@code dd_acao:espera} e {@code dd_acao:espera_baixa} param. Fora do
	 * comando, o jogador não tem criatura sem IA: no jogo de verdade, nada muda.
	 */
	static final String VITRINE = "dd_acao:";
	/** A pausa no fim de cada volta da vitrine (s). */
	static final float PAUSA_DA_VITRINE = 0.75F;
	/** A velocidade (blocos/s) da espera e a do andar inteiro: no meio, a mistura. */
	static final double PARADA = 0.15;
	static final double ANDANDO = 0.65;
	/** O giro do plano de dobra do cotovelo, no máximo (rad/s): ~570°/s, o lado troca em ~0,3 s sem pular. */
	static final double GIRO_DO_COTOVELO = 10.0;
	/** O giro no lugar também anda os apoios (o raio, px). */
	static final double RAIO_DO_GIRO = 10.0;
	/** A cabeça segue o jogador até ±70° de lado e ±35° de cima a baixo, repartidos no pescoço e na cabeça. */
	static final float CABECA_DE_LADO = 70.0F;
	static final float CABECA_DE_CIMA = 35.0F;
	static final String[] PESCOCO = {Ossos.PESCOCO_A, Ossos.PESCOCO_B, Ossos.CABECA};
	static final double[] PARTE_DA_CABECA = {0.25, 0.30, 0.45};
	/** O eixo da mão (pendurada: +Y) e o do pé (para a frente e um pouco para baixo: o pé do trailer) no espaço da parte em repouso. */
	static final double[] EIXO_DA_MAO = {0.0, 1.0, 0.0};
	static final double[] EIXO_DO_PE = {0.0, 0.196, -0.981};
	private static final Map<CriaturaDoVirus, Estado> ESTADOS = new WeakHashMap<>();
	private static final Map<ModelPart, Estrutura> ESTRUTURAS = new WeakHashMap<>();
	private static final Vector3f VETOR = new Vector3f();

	private AnimadorDaCriatura() {
	}

	/**
	 * @param passo       o {@code limbSwing} (não usado: satura em 5 blocos/s; a fase do passo vem da distância de verdade)
	 * @param quantoPasso o {@code limbSwingAmount}
	 * @param idade       os tiques de vida com a fração do quadro
	 * @param cabecaYaw   o giro da cabeça em relação ao corpo (graus)
	 * @param cabecaPitch o olhar para cima e para baixo (graus)
	 */
	public static void animar(ModeloDaCriatura modelo, CriaturaDoVirus criatura, float passo, float quantoPasso, float idade, float cabecaYaw,
			float cabecaPitch) {
		AcoesDaCriatura.Pronta andar = AcoesDaCriatura.primeira("andar");
		if (andar == null) {
			return;
		}
		Estado s = ESTADOS.computeIfAbsent(criatura, k -> new Estado());
		ModelPart topo = modelo.root();
		Estrutura e = ESTRUTURAS.computeIfAbsent(topo, t -> Estrutura.de(modelo));
		long semente = criatura.getSemente();
		if (s.topo != topo) {
			s.configurar(criatura, e, topo, semente);
		}
		if (s.assento == null) {
			s.posturaDaV2(modelo, e, criatura, andar);
		}
		s.relogio(criatura, idade);
		s.trocar(desejada(criatura, s, idade, semente), idade);
		modelo.pose(null);

		float k = s.mistura(idade);
		Tocando ant = s.anterior;
		float wAtual = k;
		float wAnterior = ant == null ? 0.0F : 1.0F - k;
		float wBase = (s.atual.base() ? wAtual : 0.0F) + (ant != null && ant.base() ? wAnterior : 0.0F);
		// a cadeia que a V2 remontou com os nomes do trailer (outra geometria): a rotação assada do trailer não soma nela (a soma de Euler sobre
		// a pose de base dela não é uma rotação composta); fica a do fenótipo, e o IK dos alvos da ação a põe (o alvosDaAcao)
		float[] guardadas = new float[s.fixas.length * 3];
		for (int i = 0; i < s.fixas.length; i++) {
			ModelPart p = e.partes[s.fixas[i]];
			guardadas[3 * i] = p.xRot;
			guardadas[3 * i + 1] = p.yRot;
			guardadas[3 * i + 2] = p.zRot;
		}
		// a cadeia que é APOIO não leva o FK da base (os braços da barriga do trailer se debatem no rastejar): o IK dela parte da pose do
		// fenótipo, rígida; senão o plano de dobra de referência muda a cada quadro e o giro em volta do braço pula
		float[] apoiosAntes = new float[s.cadeiasDeApoio.length * 3];
		for (int i = 0; i < s.cadeiasDeApoio.length; i++) {
			ModelPart p = e.partes[s.cadeiasDeApoio[i]];
			apoiosAntes[3 * i] = p.xRot;
			apoiosAntes[3 * i + 1] = p.yRot;
			apoiosAntes[3 * i + 2] = p.zRot;
		}
		if (wBase > 1e-3F) {
			base(modelo, s, andar, idade, wBase);
		}
		for (int i = 0; i < s.cadeiasDeApoio.length; i++) {
			ModelPart p = e.partes[s.cadeiasDeApoio[i]];
			p.xRot = apoiosAntes[3 * i];
			p.yRot = apoiosAntes[3 * i + 1];
			p.zRot = apoiosAntes[3 * i + 2];
		}
		// a conta da V2 sobre o rastejar (a postura): o assento (a altura da raiz) e o jeito dos braços que não pisam, com o peso da base
		s.assentoAgora = wBase > 1e-3F ? s.assento[1] * wBase : 0.0F;
		if (wBase > 1e-3F && e.raiz >= 0) {
			e.partes[e.raiz].y += s.assentoAgora;
			for (Map.Entry<Integer, float[]> d : s.jeitos.entrySet()) {
				ModelPart p = e.partes[d.getKey()];
				float[] v = d.getValue();
				p.xRot += v[3] * wBase;
				p.yRot += v[4] * wBase;
				p.zRot += v[5] * wBase;
			}
		}
		if (!s.atual.base()) {
			tocar(modelo, s.atual, idade, wAtual, criatura);
		}
		if (ant != null && !ant.base() && wAnterior > 1e-3F) {
			tocar(modelo, ant, idade, wAnterior, criatura);
		}
		for (int i = 0; i < s.fixas.length; i++) {
			ModelPart p = e.partes[s.fixas[i]];
			p.xRot = guardadas[3 * i];
			p.yRot = guardadas[3 * i + 1];
			p.zRot = guardadas[3 * i + 2];
		}
		AcoesDaCriatura.Pronta debater = AcoesDaCriatura.primeira("fase:FUGINDO");
		if (debater != null && s.wDebater > 1e-3F) {
			boolean esp = debater.espelho() != null && JeitoDasAcoes.espelhoDoLado(semente, debater.acao());
			animar(modelo, debater.definicao(esp), debater.acao().tempo(idade / 20.0F, true), s.wDebater);
		}

		e.ler();
		Esqueleto q = e.esq;
		int raiz = e.raiz;
		if (raiz >= 0 && s.wEscala > 1e-3F) {
			q.rx[raiz] += -Math.PI / 2.0 * s.wEscala;
			q.z[raiz] -= 6.0 * s.wEscala;
			e.mexida[raiz] = true;
			e.posicaoMexida[raiz] = true;
			q.calcular();
		}
		double[] rRaiz = raiz >= 0 ? q.rotacao(raiz).clone() : new double[] {1, 0, 0, 0, 1, 0, 0, 0, 1};
		double[] pRaiz = raiz >= 0 ? q.pivo(raiz).clone() : new double[3];
		// o IK dos apoios vale com o peso da base e das ações que o pedem por baixo (o sem efeito; o debater é a fuga, por cima do andar)
		float wApoios = wBase + (!s.atual.base() && s.atual.pronta().acao().apoios() ? wAtual : 0.0F)
				+ (ant != null && !ant.base() && ant.pronta().acao().apoios() ? wAnterior : 0.0F);
		if (wApoios > 1e-3F) {
			apoios(e, s, criatura.genoma().passo(), rRaiz, pRaiz, Math.min(1.0F, wApoios));
		}
		if (wBase > 1e-3F) {
			soltos(e, s, semente, idade, rRaiz, wBase);
		}
		if (!s.atual.base()) {
			alvosDaAcao(e, s, s.atual, idade, criatura, rRaiz, pRaiz, wAtual);
		}
		if (ant != null && !ant.base() && wAnterior > 1e-3F) {
			alvosDaAcao(e, s, ant, idade, criatura, rRaiz, pRaiz, wAnterior);
		}
		float wCabeca = (s.atual.base() || s.atual.pronta.acao().cabecaLivre() ? wAtual : 0.0F)
				+ (ant != null && (ant.base() || ant.pronta.acao().cabecaLivre()) ? wAnterior : 0.0F);
		wCabeca *= 1.0F - s.wDebater;
		if (wCabeca > 1e-3F) {
			cabeca(e, rRaiz, cabecaYaw, cabecaPitch, wCabeca);
		}
		e.escrever();
	}

	// ---------------------------------------------------------------- a ação da vez

	/** O que toca agora: a fase, o último evento, a marca DE_PE ou a base. */
	static Tocando desejada(CriaturaDoVirus c, Estado s, float agora, long semente) {
		float vel = velocidade(semente);
		String[] vit = vitrine(c);
		if (vit != null && !BASE_DA_VITRINE.contains(vit[0])) {
			AcoesDaCriatura.Pronta p = AcoesDaCriatura.todas().get(vit[0]);
			if (p != null) {
				String nome = String.join(":", vit);
				if (!nome.equals(s.vitrine)) {
					s.vitrine = nome;
					s.desdeVitrine = agora;
				}
				float volta = (p.acao().duracao() + PAUSA_DA_VITRINE) * 20.0F;
				float inicio = s.desdeVitrine + volta * (float) Math.floor((agora - s.desdeVitrine) / volta);
				// a ação toca do LADO da criatura, como no jogo; o ":espelho" mostra o outro lado
				boolean esp = p.espelho() != null && JeitoDasAcoes.espelhoDoLado(semente, p.acao()) != List.of(vit).contains("espelho");
				return new Tocando(p, esp, inicio, 1.0F);
			}
		}
		switch (c.fase()) {
			case EMERGINDO:
				return daFase("fase:EMERGINDO", s.desdeFase, 1.0F, semente);
			case ENTERRANDO:
			case SUMIDA:
				return daFase("fase:ENTERRANDO", s.desdeEnterrar, 1.0F, semente);
			case ATORDOADA:
				return daFase("fase:ATORDOADA", s.desdeFase, vel, semente);
			case LEVANTANDO:
				return daFase("fase:LEVANTANDO", s.desdeFase, 1.0F, semente);
			default:
				break;
		}
		int te = c.tiqueDoUltimoEvento();
		if (te >= 0) {
			AcoesDaCriatura.Pronta p = AcoesDaCriatura.primeira("evento:" + (c.ultimoEvento() & 0xFF));
			// a ação que uma FASE também dispara (o levantar: o evento 103 e a LEVANTANDO) é da fase: o evento não a recomeça no fim dela
			if (p != null && p.acao().gatilhos().stream().noneMatch(g -> g.startsWith("fase:"))) {
				float dec = (agora - te) / 20.0F * vel;
				if (dec < p.acao().duracao() || segura(p.acao(), c)) {
					boolean esp = p.espelho() != null && JeitoDasAcoes.espelhoDoLado(semente, p.acao());
					return new Tocando(p, esp, te, vel);
				}
			}
		}
		if (Marcas.tem(c.marcas(), Marcas.DE_PE)) {
			AcoesDaCriatura.Pronta p = AcoesDaCriatura.primeira("marca:DE_PE");
			if (p != null) {
				return new Tocando(p, p.espelho() != null && JeitoDasAcoes.espelhoDoLado(semente, p.acao()), s.desdeDePe, vel);
			}
		}
		return Tocando.BASE;
	}

	/** As ações da vitrine que são da BASE (o andar e as esperas, pelo relógio) e não uma ação tocada. */
	static final List<String> BASE_DA_VITRINE = List.of("rastejar", "debater", "espera", "espera_baixa");

	/** O nome da vitrine em pedaços ({@code dd_acao:bote:espelho} → bote, espelho), ou null (a criatura com IA, sem o nome). */
	static String[] vitrine(CriaturaDoVirus c) {
		if (!c.isNoAi() || !c.hasCustomName()) {
			return null;
		}
		String n = c.getCustomName().getString();
		return n.startsWith(VITRINE) && n.length() > VITRINE.length() ? n.substring(VITRINE.length()).split(":") : null;
	}

	/**
	 * A ação presa à fase, do LADO da criatura ({@link JeitoDasAcoes#espelhoDoLado}: fixo pela semente, como toda ação; o sair da terra e o
	 * enterrar emendam na base do mesmo lado; o conserto da revisão independente e a 2ª onda, 21/11/2026: antes, nunca espelhava).
	 */
	private static Tocando daFase(String gatilho, float desde, float escala, long semente) {
		AcoesDaCriatura.Pronta p = AcoesDaCriatura.primeira(gatilho);
		return p == null ? Tocando.BASE : new Tocando(p, p.espelho() != null && JeitoDasAcoes.espelhoDoLado(semente, p.acao()), desde, escala);
	}

	/** A parte em laço vale enquanto a fase ou a marca do gatilho vale (o tremor do atordoado, o do recuo). */
	static boolean segura(Acao a, CriaturaDoVirus c) {
		return a.disparadaPor("fase:" + c.fase().name()) || a.disparadaPor("marca:RECUANDO") && Marcas.tem(c.marcas(), Marcas.RECUANDO);
	}

	/** A velocidade das ações da criatura: × 0,88 a 1,12 pela semente. */
	public static float velocidade(long semente) {
		return (float) (0.88 + 0.24 * Passada.fracao(semente, SAL_VELOCIDADE));
	}

	private static void base(ModeloDaCriatura m, Estado s, AcoesDaCriatura.Pronta andar, float agora, float wBase) {
		boolean lado = JeitoDasAcoes.canhota(s.semente);
		float wa = s.wAndar * wBase;
		if (wa > 1e-3F) {
			double f = s.u - Math.floor(s.u);
			animar(m, andar.definicao(lado), (float) (f * andar.acao().duracao()), wa);
		}
		float we = (1.0F - s.wAndar) * wBase;
		AcoesDaCriatura.Pronta esp = s.espera != null ? s.espera : andar;
		if (we > 1e-3F) {
			animar(m, esp.definicao(lado), esp.acao().tempo((agora - s.desdeEspera) / 20.0F, true), we);
		}
	}

	/**
	 * Toca a ação; na parte do TREMOR, só o desvio em torno do fundo escala pela amplitude da criatura ({@link JeitoDasAcoes#media}): o fundo
	 * × (1 − f) mais a ação × f, no mesmo tempo (tudo soma no {@code KeyframeAnimations}); a pose da queda e a deriva ficam inteiras.
	 */
	private static void tocar(ModeloDaCriatura m, Tocando t, float agora, float peso, CriaturaDoVirus c) {
		Acao a = t.pronta.acao(t.espelho);
		float dec = (agora - t.inicio) / 20.0F * t.escala;
		float tempo = a.tempo(dec, segura(a, c));
		AnimationDefinition fundo = t.pronta.definicaoDaMedia(t.espelho);
		float f = fundo == null ? 1.0F : JeitoDasAcoes.fatorDoTremor(a, tempo, dec, JeitoDasAcoes.amplitudeDoTremor(c.getSemente()));
		if (Math.abs(f - 1.0F) > 1e-4F) {
			animar(m, fundo, tempo, peso * (1.0F - f));
			animar(m, t.pronta.definicao(t.espelho), tempo, peso * f);
		} else {
			animar(m, t.pronta.definicao(t.espelho), tempo, peso);
		}
	}

	private static void animar(ModeloDaCriatura m, AnimationDefinition d, float t, float peso) {
		KeyframeAnimations.animate(m, d, (long) (t * 1000.0F), peso, VETOR);
	}

	// ---------------------------------------------------------------- o esqueleto: os apoios, os soltos, a cabeça

	private static void apoios(Estrutura e, Estado s, Genoma.Passo passo, double[] rRaiz, double[] pRaiz, double peso) {
		Esqueleto q = e.esq;
		double[] a = new double[4];
		for (int k = 0; k < s.apoios.size(); k++) {
			Passada.Apoio ap = s.apoios.get(k);
			int[] cad = e.cadeias.get(ap.encaixe());
			Integer punho = e.punhos.get(ap.encaixe());
			if (cad == null || punho == null) {
				continue;
			}
			double[] casa = s.casas[k];
			if (ap.manco()) {
				double balanco = 0.5 + 0.5 * Math.sin(2.0 * Math.PI * s.u);
				a[0] = casa[0];
				a[1] = casa[1] - passo.altura() * (1.6 + 0.4 * balanco);
				a[2] = casa[2] - 2.0;
				a[3] = 1.0;
			} else {
				if (Double.isNaN(s.comprimentos[k])) {
					s.comprimentos[k] = comprimento(q, cad, punho);
				}
				// a casa e o passo ao alcance do ombro de agora, alisados (o ombro balança com a bacia: nada de tremer)
				double[] o = q.pivo(cad[0]);
				double[] ombro = Esqueleto.aplicar(Esqueleto.transposta(rRaiz), new double[] {o[0] - pRaiz[0], o[1] - pRaiz[1], o[2] - pRaiz[2]});
				double[] aj = new double[3];
				if (!s.pisa[k]) {
					continue;                                // o chão longe demais: o braço não pisa (fica no jeito dele)
				}
				double sk = Passada.aoAlcance(casa, ombro, s.comprimentos[k], s.sAtual, aj);
				if (s.casasAj[k] == null) {
					s.casasAj[k] = aj;
					s.passos[k] = sk;
				} else {
					for (int i = 0; i < 3; i++) {
						s.casasAj[k][i] += (aj[i] - s.casasAj[k][i]) * 0.1;
					}
					s.passos[k] += (sk - s.passos[k]) * 0.1;
				}
				double nk = Passada.noChaoDoApoio(passo.noChao(), s.sAtual, s.passos[k]);
				Passada.alvo(s.u, ap.fase(), nk, s.passos[k] * s.wAndar, passo.altura() * s.wAndar, s.casasAj[k], a);
			}
			double[] alvo = noMundo(rRaiz, pRaiz, a[0], a[1] - s.assentoAgora, a[2]);
			double[] polo = Esqueleto.aplicar(rRaiz, s.polos[k]);
			q.ik(cad, punho, alvo, polo, peso, s.lado(ap.encaixe()), s.giroMax());
			double phi = Math.toRadians(ap.perna() ? 25.0 * a[3] : -85.0 + 45.0 * a[3]);
			double[] eixo = ap.perna() ? EIXO_DO_PE : EIXO_DA_MAO;
			double[] dir = Esqueleto.aplicar(rRaiz, girarEmX(eixo, phi));
			q.apontar(punho, eixo, dir, peso);
			e.mexida[cad[0]] = true;
			e.mexida[cad[Math.min(cad.length - 1, (cad.length + 1) / 2)]] = true;
			e.mexida[punho] = true;
		}
	}

	/**
	 * O IK das ações pelos {@code "alvos"} (o punho onde o assado o punha): em TODAS as cadeias na ação {@code "ik": "alvos"} (o JSON não
	 * traz a rotação delas); nas outras, só nas cadeias que NÃO são as do trailer (a V2 monta outra cadeia com os mesmos nomes e outra
	 * geometria: a rotação assada da cadeia do trailer não leva o punho ao lugar), e a do trailer fica com a rotação do Blender, exata. O
	 * encaixe novo da V2 (sem trilha própria) segue a do encaixe do trailer mais perto ({@link #TRILHA_DO_ENCAIXE}).
	 */
	private static void alvosDaAcao(Estrutura e, Estado s, Tocando t, float agora, CriaturaDoVirus c, double[] rRaiz, double[] pRaiz, double peso) {
		Acao a = t.pronta().acao(t.espelho());
		if (a.alvos().isEmpty()) {
			return;
		}
		float dec = (agora - t.inicio()) / 20.0F * t.escala();
		float tempo = a.tempo(dec, segura(a, c));
		Acao fundo = t.pronta().media(t.espelho());
		float f = fundo == null ? 1.0F : JeitoDasAcoes.fatorDoTremor(a, tempo, dec, JeitoDasAcoes.amplitudeDoTremor(c.getSemente()));
		float[] v = new float[3];
		float[] vf = new float[3];
		double[] rt = Esqueleto.transposta(rRaiz);
		for (Map.Entry<String, int[]> k : e.cadeias.entrySet()) {
			String enc = k.getKey();
			int[] cad = k.getValue();
			Integer punho = e.punhos.get(enc);
			boolean doTrailer = s.doTrailer.getOrDefault(enc, true);
			if (punho == null || !e.partes[cad[0]].visible || !a.ikDosAlvos() && doTrailer) {
				continue;
			}
			// a trilha do encaixe; o encaixe novo da V2 segue a do encaixe do trailer mais perto, deslocada pela diferença entre os ombros
			String trilha = a.alvos().containsKey(enc) ? enc : TRILHA_DO_ENCAIXE.get(enc);
			float[][] chaves = trilha == null ? null : a.alvos().get(trilha);
			if (chaves == null) {
				continue;
			}
			com.devilsden.criaturas.acoes.LeitorDeAcoes.avaliar(chaves, tempo, v);
			float[][] fundoDoAlvo = fundo == null ? null : fundo.alvos().get(trilha);
			if (Math.abs(f - 1.0F) > 1e-4F && fundoDoAlvo != null) {
				com.devilsden.criaturas.acoes.LeitorDeAcoes.avaliar(fundoDoAlvo, tempo, vf);
				for (int i = 0; i < 3; i++) {
					v[i] = vf[i] + f * (v[i] - vf[i]);
				}
			}
			double[] alvo = noMundo(rRaiz, pRaiz, v[0], v[1], v[2]);
			if (!trilha.equals(enc)) {
				int[] dela = e.cadeias.get(trilha);
				if (dela == null) {
					continue;
				}
				double[] d = Esqueleto.menos(e.esq.pivo(cad[0]), e.esq.pivo(dela[0]));
				alvo = new double[] {alvo[0] + d[0], alvo[1] + d[1], alvo[2] + d[2]};
			}
			double[] local = Esqueleto.aplicar(rt, Esqueleto.menos(alvo, pRaiz));
			e.esq.ik(cad, punho, alvo, Esqueleto.aplicar(rRaiz, Passada.polo(enc, local)), peso, s.lado(enc), s.giroMax());
			e.mexida[cad[0]] = true;
			e.mexida[cad[Math.min(cad.length - 1, (cad.length + 1) / 2)]] = true;
		}
	}

	/** A trilha que o encaixe novo da V2 segue nas ações (o encaixe do trailer mais perto: as costas e o peito pelo ombro, o quadril pelo pé). */
	static final Map<String, String> TRILHA_DO_ENCAIXE = Map.of("d_e", "a_e", "d_d", "a_d", "e_e", "pe_e", "e_d", "pe_d", "f", "a_e", "g", "a_d",
			"c_e", "b_e", "c_d", "b_d");

	/** O comprimento da cadeia (px): a parte de cima e a de baixo do IK, cada uma do pivô ao pivô (rígidas: não dependem da pose). */
	static double comprimento(Esqueleto q, int[] cad, int punho) {
		if (cad.length == 1) {
			return Esqueleto.dist(q.pivo(punho), q.pivo(cad[0]));
		}
		int m = (cad.length + 1) / 2;
		return Esqueleto.dist(q.pivo(cad[m]), q.pivo(cad[0])) + Esqueleto.dist(q.pivo(punho), q.pivo(cad[m]));
	}

	private static void soltos(Estrutura e, Estado s, long semente, float agora, double[] rRaiz, double peso) {
		Esqueleto q = e.esq;
		for (String enc : s.soltos) {
			int[] cad = e.cadeias.get(enc);
			if (cad == null) {
				continue;
			}
			long h = semente ^ ((long) enc.hashCode() << 17);
			double hz = 0.4 + 0.3 * Passada.fracao(h, SAL_BALANCO);
			double amp = Math.toRadians(6.0 + 6.0 * Passada.fracao(h, SAL_BALANCO_FORCA));
			double fase = 2.0 * Math.PI * Passada.fracao(h, SAL_BALANCO_FASE);
			double ang = amp * Math.sin(2.0 * Math.PI * hz * agora / 20.0 + fase) * peso;
			for (int i = 0; i < Math.min(2, cad.length); i++) {
				q.girarNoMundo(cad[i], noEspacoDaRaiz(rRaiz, Esqueleto.eixoAngulo(new double[] {1, 0, 0}, i == 0 ? ang : -0.6 * ang)));
				q.calcular();
				e.mexida[cad[i]] = true;
			}
		}
	}

	private static void cabeca(Estrutura e, double[] rRaiz, float yaw, float pitch, double peso) {
		Esqueleto q = e.esq;
		double ay = Math.toRadians(Mth.clamp(yaw, -CABECA_DE_LADO, CABECA_DE_LADO));
		double ax = Math.toRadians(Mth.clamp(pitch, -CABECA_DE_CIMA, CABECA_DE_CIMA));
		for (int i = 0; i < PESCOCO.length; i++) {
			int o = q.indice(PESCOCO[i]);
			if (o < 0) {
				continue;
			}
			double p = PARTE_DA_CABECA[i] * peso;
			double[] r = new double[9];
			double[] ry = Esqueleto.eixoAngulo(new double[] {0, 1, 0}, ay * p);
			double[] rx = Esqueleto.eixoAngulo(new double[] {1, 0, 0}, ax * p);
			vezes(ry, rx, r);
			q.girarNoMundo(o, noEspacoDaRaiz(rRaiz, r));
			q.calcular();
			e.mexida[o] = true;
		}
	}

	/** R no espaço da raiz levada ao mundo: Rraiz·R·Rraizᵀ. */
	static double[] noEspacoDaRaiz(double[] rRaiz, double[] r) {
		double[] t = new double[9];
		double[] s = new double[9];
		vezes(rRaiz, r, t);
		vezes(t, Esqueleto.transposta(rRaiz), s);
		return s;
	}

	static double[] noMundo(double[] rRaiz, double[] pRaiz, double x, double y, double z) {
		double[] v = Esqueleto.aplicar(rRaiz, new double[] {x, y, z});
		return new double[] {pRaiz[0] + v[0], pRaiz[1] + v[1], pRaiz[2] + v[2]};
	}

	/** O eixo girado em volta de X (o ângulo positivo leva o +Y para +Z). */
	static double[] girarEmX(double[] v, double a) {
		double c = Math.cos(a);
		double s = Math.sin(a);
		return new double[] {v[0], c * v[1] - s * v[2], s * v[1] + c * v[2]};
	}

	private static void vezes(double[] a, double[] b, double[] s) {
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				s[3 * i + j] = a[3 * i] * b[j] + a[3 * i + 1] * b[3 + j] + a[3 * i + 2] * b[6 + j];
			}
		}
	}

	// ---------------------------------------------------------------- o que toca, o estado da criatura e a estrutura da árvore

	/** Uma ação tocando: a pronta (null: a base), o espelho, o começo (tiques) e a escala do tempo. */
	record Tocando(AcoesDaCriatura.Pronta pronta, boolean espelho, float inicio, float escala) {
		static final Tocando BASE = new Tocando(null, false, 0.0F, 1.0F);

		boolean base() {
			return this.pronta == null;
		}

		boolean mesma(Tocando o) {
			if (this.base() || o.base()) {
				return this.base() && o.base();
			}
			return this.pronta == o.pronta && this.espelho == o.espelho && Math.abs(this.inicio - o.inicio) < 0.5F;
		}
	}

	/** O estado de uma criatura no cliente (o relógio das fases, a fase do passo, as misturas). */
	static final class Estado {
		ModelPart topo;
		List<Passada.Apoio> apoios = List.of();
		double[][] casas = new double[0][];
		double[][] polos = new double[0][];
		/** O comprimento da cadeia de cada apoio (px; NaN até o 1º quadro com o esqueleto). */
		double[] comprimentos = new double[0];
		/** A casa ao alcance (alisada) e o meio passo de cada apoio. */
		double[][] casasAj = new double[0][];
		/** O apoio pisa (o chão ao alcance, decidido uma vez por árvore no rastejar parado). */
		boolean[] pisa = new boolean[0];
		/** O lado da dobra de cada cadeia no quadro anterior (a coerência no tempo do IK). */
		final Map<String, double[]> lados = new HashMap<>();

		double[] lado(String encaixe) {
			return this.lados.computeIfAbsent(encaixe, k -> new double[3]);
		}

		/** O tempo do último quadro (s), para o giro limitado do plano de dobra. */
		double dtQuadro = 1.0 / 60.0;

		/** O giro máximo do plano de dobra neste quadro: {@link #GIRO_DO_COTOVELO} × o tempo do quadro (o mesmo quadro de novo: 0). */
		double giroMax() {
			return GIRO_DO_COTOVELO * this.dtQuadro;
		}
		double[] passos = new double[0];
		List<String> soltos = List.of();
		/** A cadeia de cada encaixe é a do trailer (o fenótipo e a árvore): a das ações fica com a rotação assada; a outra, com o IK dos alvos. */
		Map<String, Boolean> doTrailer = Map.of();
		/** As partes das cadeias que não são as do trailer (os segmentos e a mão): a ação assada não mexe nelas. */
		int[] fixas = new int[0];
		/** As partes das cadeias que são apoio (os segmentos e o punho): o FK da base não mexe nelas. */
		int[] cadeiasDeApoio = new int[0];
		/** O assento da V2 sobre o rastejar (o delta da raiz: x, y, z em px; xRot, yRot, zRot); null até o 1º quadro da árvore. */
		float[] assento;
		/** O assento deste quadro (× o peso da base): os alvos dos apoios o descontam (o chão de verdade não sobe com a raiz). */
		float assentoAgora;
		/** O jeito da V2 de cada parte dos braços que não pisam (o índice da parte → o delta). */
		Map<Integer, float[]> jeitos = Map.of();
		float ultimaIdade = Float.NaN;
		double ultimoX;
		double ultimoZ;
		double ultimoGiro;
		double u;
		double vel;
		double sAtual = 10.0;
		float wAndar;
		boolean andava;
		int paradas;
		AcoesDaCriatura.Pronta espera;
		float desdeEspera;
		Fase fase;
		float desdeFase;
		float desdeEnterrar = -100000.0F;
		boolean dePe;
		float desdeDePe;
		Tocando atual = Tocando.BASE;
		Tocando anterior;
		float trocaEm = -100000.0F;
		float wDebater;
		float wEscala;
		long semente;
		String vitrine;
		float desdeVitrine;

		/** Os apoios, as casas e os polos da árvore da vez (a árvore muda com a semente e a volta): a conta pura da {@link Passada}. */
		void configurar(CriaturaDoVirus c, Estrutura e, ModelPart topo, long semente) {
			this.topo = topo;
			this.semente = semente;
			this.assento = null;
			Genoma g = c.genoma();
			Fenotipo f;
			try {
				f = Fenotipo.de(g, c.volta());
			} catch (RuntimeException ex) {
				f = null;
			}
			Passada.Escolha esc = Passada.escolher(g, f, e::visivel);
			// a cadeia do trailer pela GEOMETRIA da árvore (o fenótipo diz o que a V2 quer; a árvore, o que está montado)
			Map<String, Boolean> geo = new HashMap<>();
			for (String enc : esc.doTrailer().keySet()) {
				geo.put(enc, e.doTrailer(enc));
			}
			this.apoios = Passada.fases(esc.apoios(), g.passo().ordem(), esc.manco(), semente);
			this.soltos = esc.soltos();
			this.doTrailer = Map.copyOf(geo);
			List<Integer> fx = new ArrayList<>();
			for (Map.Entry<String, Boolean> d : geo.entrySet()) {
				int[] cad = e.cadeias.get(d.getKey());
				Integer punho = e.punhos.get(d.getKey());
				if (!d.getValue() && cad != null && punho != null) {
					for (int i : cad) {
						fx.add(i);
					}
					fx.add(punho);
				}
			}
			this.fixas = fx.stream().mapToInt(Integer::intValue).toArray();
			List<Integer> ca = new ArrayList<>();
			for (String enc : esc.apoios()) {
				int[] cad = e.cadeias.get(enc);
				Integer punho = e.punhos.get(enc);
				if (cad != null && punho != null) {
					for (int i : cad) {
						ca.add(i);
					}
					ca.add(punho);
				}
			}
			this.cadeiasDeApoio = ca.stream().mapToInt(Integer::intValue).toArray();
			this.casas = new double[esc.apoios().size()][];
			this.polos = new double[esc.apoios().size()][];
			this.comprimentos = new double[esc.apoios().size()];
			java.util.Arrays.fill(this.comprimentos, Double.NaN);
			this.casasAj = new double[esc.apoios().size()][];
			this.passos = new double[esc.apoios().size()];
			this.pisa = new boolean[esc.apoios().size()];
			java.util.Arrays.fill(this.pisa, true);
			for (int k = 0; k < esc.apoios().size(); k++) {
				String enc = esc.apoios().get(k);
				this.casas[k] = Passada.casa(enc, geo.getOrDefault(enc, true));
				this.polos[k] = Passada.polo(enc, this.casas[k]);
			}
			this.escolherEspera();
		}

		/**
		 * A POSTURA DA V2 (a {@code MontagemDoFenotipo.postura}, a conta pura dela) sobre o rastejar do animador no começo da volta: o corpo posto
		 * como a V2 o lê (os pais e as caixas pelo {@code visit} da árvore), a postura, e as partes devolvidas como estavam. Ficam o ASSENTO (só a
		 * altura da raiz: nada enterrado, nada flutuando, a regra do dono) e o JEITO dos braços inteiros que não pisam (o erguido, o para a frente,
		 * o caído, o encolhido); os apoios são do IK do animador. Uma vez por árvore.
		 */
		void posturaDaV2(ModeloDaCriatura modelo, Estrutura e, CriaturaDoVirus c, AcoesDaCriatura.Pronta andar) {
			this.assento = new float[6];
			this.jeitos = Map.of();
			float[][] antes = new float[e.partes.length][];
			for (int i = 0; i < e.partes.length; i++) {
				ModelPart p = e.partes[i];
				antes[i] = new float[] {p.x, p.y, p.z, p.xRot, p.yRot, p.zRot};
			}
			try {
				KeyframeAnimations.animate(modelo, andar.definicao(JeitoDasAcoes.canhota(c.getSemente())), 0L, 1.0F, VETOR);
				ArvoreDaCriatura arvore = CacheDeArvores.de(c);
				Map<String, String> pais = new HashMap<>();
				Map<String, List<float[]>> caixas = new HashMap<>();
				arvore.topo.visit(new com.mojang.blaze3d.vertex.PoseStack(), (pose, caminho, indice, cubo) -> {
					String pai = null;
					for (String n : caminho.split("/")) {
						if (n.isEmpty()) {
							continue;
						}
						pais.putIfAbsent(n, pai);
						pai = n;
					}
					if (pai != null) {
						caixas.computeIfAbsent(pai, k -> new ArrayList<>()).add(new float[] {cubo.minX, cubo.minY, cubo.minZ, cubo.maxX, cubo.maxY, cubo.maxZ});
					}
				});
				Map<String, com.devilsden.criaturas.corpo.MontagemDoFenotipo.No> corpo = new HashMap<>();
				for (Map.Entry<String, String> pe : pais.entrySet()) {
					ModelPart p = modelo.parte(pe.getKey()).orElse(null);
					if (p != null) {
						corpo.put(pe.getKey(), new com.devilsden.criaturas.corpo.MontagemDoFenotipo.No(pe.getValue(), p.x, p.y, p.z, p.xRot, p.yRot, p.zRot,
								p.xScale, p.yScale, p.zScale, p.visible, p.skipDraw, caixas.getOrDefault(pe.getKey(), List.of())));
					}
				}
				// quem pisa: o chão ao alcance de cada apoio, do ombro no rastejar parado (uma vez; o ombro balança com a bacia)
				e.ler();
				int raiz = e.raiz;
				if (raiz >= 0) {
					double[] rr = e.esq.rotacao(raiz).clone();
					double[] pr = e.esq.pivo(raiz).clone();
					for (int k = 0; k < this.apoios.size(); k++) {
						String enc = this.apoios.get(k).encaixe();
						int[] cad = e.cadeias.get(enc);
						Integer punho = e.punhos.get(enc);
						if (cad == null || punho == null) {
							continue;
						}
						double[] o = e.esq.pivo(cad[0]);
						double[] ombro = Esqueleto.aplicar(Esqueleto.transposta(rr), new double[] {o[0] - pr[0], o[1] - pr[1], o[2] - pr[2]});
						this.comprimentos[k] = comprimento(e.esq, cad, punho);
						this.pisa[k] = Passada.pisa(this.casas[k], ombro, this.comprimentos[k]);
					}
				}
				Map<String, float[]> d = com.devilsden.criaturas.corpo.MontagemDoFenotipo.postura(corpo, c.genoma(), Fenotipo.de(c.genoma(), c.volta()),
						false);
				float[] r = d.get(Ossos.RAIZ);
				if (r != null) {
					this.assento = new float[] {0.0F, r[1], 0.0F, 0.0F, 0.0F, 0.0F};
				}
				Map<Integer, float[]> j = new HashMap<>();
				for (String enc : this.soltos) {
					for (Map.Entry<String, float[]> x : d.entrySet()) {
						if (Acao.daCadeia(x.getKey(), enc)) {
							int i = e.esq.indice(x.getKey());
							if (i >= 0) {
								j.put(i, x.getValue());
							}
						}
					}
				}
				this.jeitos = Map.copyOf(j);
			} catch (RuntimeException ex) {
				com.devilsden.criaturas.DevilsDenCriaturas.LOGGER.error("[{}] a postura da V2 sobre o rastejar (a semente {}) não saiu: {}",
						com.devilsden.criaturas.DevilsDenCriaturas.MOD_ID, c.getSemente(), ex.toString());
			} finally {
				for (int i = 0; i < e.partes.length; i++) {
					ModelPart p = e.partes[i];
					float[] a = antes[i];
					p.x = a[0];
					p.y = a[1];
					p.z = a[2];
					p.xRot = a[3];
					p.yRot = a[4];
					p.zRot = a[5];
				}
			}
		}

		/** O relógio: a fase do jogo (quando começou), as marcas, a velocidade de verdade e a fase do passo. */
		void relogio(CriaturaDoVirus c, float idade) {
			Fase f = c.fase();
			if (f != this.fase) {
				if (this.fase == null) {
					this.desdeFase = f == Fase.EMERGINDO ? 0.0F : f == Fase.ENTERRANDO ? idade : idade - 2000.0F;
				} else {
					this.desdeFase = idade;
				}
				if (f == Fase.ENTERRANDO) {
					this.desdeEnterrar = this.desdeFase;
				} else if (f == Fase.SUMIDA && this.fase != Fase.ENTERRANDO) {
					this.desdeEnterrar = idade - 2000.0F;
				}
				this.fase = f;
			}
			boolean dp = Marcas.tem(c.marcas(), Marcas.DE_PE);
			if (dp && !this.dePe) {
				this.desdeDePe = idade;
			}
			this.dePe = dp;
			float fr = Mth.clamp(idade - c.tickCount, 0.0F, 1.0F);
			double x = Mth.lerp(fr, c.xo, c.getX());
			double z = Mth.lerp(fr, c.zo, c.getZ());
			double giro = Mth.rotLerp(fr, c.yBodyRotO, c.yBodyRot);
			if (Float.isNaN(this.ultimaIdade) || idade < this.ultimaIdade || idade - this.ultimaIdade > 10.0F) {
				this.ultimoX = x;
				this.ultimoZ = z;
				this.ultimoGiro = giro;
				this.ultimaIdade = idade;
				return;
			}
			float dtT = idade - this.ultimaIdade;
			if (dtT <= 1e-4F) {
				this.dtQuadro = 0.0;                   // o mesmo quadro (a sombra do shader): nada anda duas vezes, nem o cotovelo
				return;
			}
			double dt = dtT / 20.0;
			this.dtQuadro = Math.min(0.1, dt);
			double dx = x - this.ultimoX;
			double dz = z - this.ultimoZ;
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d > 3.0) {
				d = 0.0;                               // o salto (o teletransporte, o recriar perto do jogador)
			}
			double rad = Math.toRadians(giro);
			double frente = dx * -Math.sin(rad) + dz * Math.cos(rad);
			double sinal = frente < -0.3 * d ? -1.0 : 1.0;
			double dGiro = Math.toRadians(Mth.wrapDegrees(giro - this.ultimoGiro));
			String[] vit = vitrine(c);
			boolean naVitrine = vit != null && BASE_DA_VITRINE.contains(vit[0]);
			if (naVitrine) {
				double esteira = 0.0;
				if (vit[0].equals("rastejar") || vit[0].equals("debater")) {
					esteira = 3.0;
					try {
						esteira = vit.length > 1 ? Double.parseDouble(vit[1]) : esteira;
					} catch (NumberFormatException ex) {
						esteira = 3.0;
					}
				} else if (this.espera == null || !this.espera.acao().nome().equals(vit[0])) {
					this.espera = AcoesDaCriatura.todas().get(vit[0]);
					this.desdeEspera = idade;
				}
				d = esteira * dt;
				sinal = 1.0;
				dGiro = 0.0;
			}
			double v = d / dt;
			this.vel += (v - this.vel) * (1.0 - Math.exp(-dt / 0.12));
			Genoma g = c.genoma();
			Genoma.Passo p = g.passo();
			double vPx = Passada.emPx(this.vel, g.escala());
			this.sAtual = Passada.passoEfetivo(p.comprimento(), vPx, p.noChao(), Passada.voltasMaximas(p.cadencia()));
			double dPx = Passada.emPx(d, g.escala()) + Math.abs(dGiro) * RAIO_DO_GIRO;
			this.u += sinal * dPx / Passada.porVolta(this.sAtual, p.noChao());
			double girando = Math.abs(dGiro) / dt;
			double alvo = Math.max(Mth.clamp((this.vel - PARADA) / (ANDANDO - PARADA), 0.0, 1.0), Mth.clamp(girando - 0.5, 0.0, 1.0));
			this.wAndar += (float) ((alvo - this.wAndar) * (1.0 - Math.exp(-dt / 0.15)));
			if (this.andava && this.wAndar < 0.05F && !naVitrine) {
				this.andava = false;
				this.paradas++;
				this.escolherEspera();
				this.desdeEspera = idade;
			} else if (!this.andava && this.wAndar > 0.5F) {
				this.andava = true;
			}
			float quer = f == Fase.FUGINDO || naVitrine && vit[0].equals("debater") ? 1.0F : 0.0F;
			this.wDebater += (float) ((quer - this.wDebater) * (1.0 - Math.exp(-dt / 0.15)));
			float escala = c.onClimbable() ? 1.0F : 0.0F;
			this.wEscala += (float) ((escala - this.wEscala) * (1.0 - Math.exp(-dt / 0.2)));
			this.ultimoX = x;
			this.ultimoZ = z;
			this.ultimoGiro = giro;
			this.ultimaIdade = idade;
		}

		void escolherEspera() {
			List<AcoesDaCriatura.Pronta> l = AcoesDaCriatura.por("espera");
			this.espera = l.isEmpty() ? null : l.get((int) Long.remainderUnsigned(Passada.mistura(this.semente ^ SAL_ESPERA ^ this.paradas), l.size()));
		}

		void trocar(Tocando quer, float agora) {
			if (quer.mesma(this.atual)) {
				return;
			}
			this.anterior = this.atual;
			this.atual = quer;
			this.trocaEm = agora;
		}

		/** O peso da ação da vez na troca (o resto é da anterior): a mistura de entrada dela, ou a de saída da anterior na volta à base. */
		float mistura(float agora) {
			float tempo;
			if (this.atual.base()) {
				tempo = this.anterior != null && !this.anterior.base() ? this.anterior.pronta.acao().sai() : 0.25F;
			} else {
				tempo = this.atual.pronta.acao().entra();
			}
			float k = tempo <= 1e-4F ? 1.0F : Mth.clamp((agora - this.trocaEm) / 20.0F / tempo, 0.0F, 1.0F);
			k = k * k * (3.0F - 2.0F * k);
			if (k >= 1.0F) {
				this.anterior = null;
			}
			return k;
		}
	}

	/**
	 * A estrutura de uma árvore (guardada pela parte de cima, que ela NÃO guarda: a chave do {@code WeakHashMap} sai com a árvore): o esqueleto puro com as partes na mesma ordem, os pais achados pelo
	 * {@code hasChild} (uma vez por árvore), as cadeias de cada encaixe ({@code braco_<e>_1..n} e o punho {@code mao_<e>}; as pernas
	 * {@code coxa}, {@code canela} e o punho {@code pe}).
	 */
	static final class Estrutura {
		final Esqueleto esq;
		final ModelPart[] partes;
		final int raiz;
		final Map<String, int[]> cadeias = new LinkedHashMap<>();
		final Map<String, Integer> punhos = new HashMap<>();
		final boolean[] mexida;
		final boolean[] posicaoMexida;

		private Estrutura(Esqueleto esq, ModelPart[] partes) {
			this.esq = esq;
			this.partes = partes;
			this.raiz = esq.indice(Ossos.RAIZ);
			this.mexida = new boolean[partes.length];
			this.posicaoMexida = new boolean[partes.length];
			for (String enc : Genoma.ENCAIXES) {
				List<Integer> segs = new ArrayList<>();
				for (int n = 1; esq.indice(Ossos.braco(enc, n)) >= 0; n++) {
					segs.add(esq.indice(Ossos.braco(enc, n)));
				}
				int mao = esq.indice(Ossos.mao(enc));
				if (!segs.isEmpty() && mao >= 0) {
					this.cadeias.put(enc, segs.stream().mapToInt(Integer::intValue).toArray());
					this.punhos.put(enc, mao);
				}
			}
			for (String lado : new String[] {"e", "d"}) {
				int coxa = esq.indice("coxa_" + lado);
				int canela = esq.indice("canela_" + lado);
				int pe = esq.indice("pe_" + lado);
				if (coxa >= 0 && canela >= 0 && pe >= 0) {
					this.cadeias.put("pe_" + lado, new int[] {coxa, canela});
					this.punhos.put("pe_" + lado, pe);
				}
			}
		}

		static Estrutura de(ModeloDaCriatura modelo) {
			ModelPart topo = modelo.root();
			List<String> nomes = new ArrayList<>();
			Map<String, ModelPart> partes = new HashMap<>();
			for (String n : modelo.partes()) {
				if (n.contains("__")) {
					continue;
				}
				modelo.parte(n).ifPresent(p -> {
					nomes.add(n);
					partes.put(n, p);
				});
			}
			List<String> pais = new ArrayList<>();
			for (String n : nomes) {
				String pai = null;
				if (!topo.hasChild(n)) {
					for (String p : nomes) {
						if (!p.equals(n) && partes.get(p).hasChild(n)) {
							pai = p;
							break;
						}
					}
				}
				pais.add(pai);
			}
			Esqueleto esq = Esqueleto.de(nomes, pais);
			ModelPart[] porIndice = new ModelPart[esq.tamanho()];
			for (int i = 0; i < esq.tamanho(); i++) {
				porIndice[i] = partes.get(esq.nome(i));
			}
			return new Estrutura(esq, porIndice);
		}

		/**
		 * A cadeia do encaixe é a do TRAILER: as pernas sempre; o braço, se tem o número de segmentos do trailer e cada pivô (o PartPose do
		 * segmento no espaço do anterior, e o da mão) é o da peça {@code corpo_trailer} da biblioteca (as regras do leitor: −(o − po) em X e
		 * Y, o − po em Z), a 0,05 px. A V2 que remonta a cadeia com os mesmos nomes muda os pivôs: aí a ação vai pelo IK dos alvos.
		 */
		boolean doTrailer(String encaixe) {
			if (encaixe.startsWith("pe_")) {
				return true;
			}
			int[] cad = this.cadeias.get(encaixe);
			Integer punho = this.punhos.get(encaixe);
			com.devilsden.criaturas.corpo.Peca corpo = BibliotecaDePecas.pecas().get(com.devilsden.criaturas.corpo.Receitas.CORPO);
			if (cad == null || punho == null || corpo == null || !Ossos.ENCAIXES.contains(encaixe) || cad.length != Ossos.ossosDoBraco(encaixe)) {
				return corpo == null;
			}
			Map<String, float[]> origens = new HashMap<>();
			for (com.devilsden.criaturas.corpo.Peca.Grupo gr : corpo.grupos()) {
				origens(gr, origens);
			}
			for (int k = 1; k <= cad.length; k++) {
				String nome = k < cad.length ? Ossos.braco(encaixe, k + 1) : Ossos.mao(encaixe);
				float[] o = origens.get(nome);
				float[] po = origens.get(Ossos.braco(encaixe, k));
				ModelPart parte = this.partes[k < cad.length ? cad[k] : punho];
				if (o == null || po == null) {
					return false;
				}
				net.minecraft.client.model.geom.PartPose ip = parte.getInitialPose();
				if (Math.abs(ip.x + (o[0] - po[0])) > 0.05F || Math.abs(ip.y + (o[1] - po[1])) > 0.05F || Math.abs(ip.z - (o[2] - po[2])) > 0.05F) {
					return false;
				}
			}
			return true;
		}

		private static void origens(com.devilsden.criaturas.corpo.Peca.Grupo g, Map<String, float[]> saida) {
			saida.put(g.nome(), g.origem());
			for (com.devilsden.criaturas.corpo.Peca.Grupo f : g.filhos()) {
				origens(f, saida);
			}
		}

		/** A cadeia do encaixe existe e se vê (o 1º segmento, depois do fenótipo e da forma). */
		boolean visivel(String encaixe) {
			int[] c = this.cadeias.get(encaixe);
			return c != null && this.partes[c[0]].visible;
		}

		/** Copia as partes do modelo (como o quadro as deixou até aqui) para o esqueleto e calcula. */
		void ler() {
			for (int i = 0; i < this.partes.length; i++) {
				ModelPart p = this.partes[i];
				this.esq.local(i, p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale);
				this.mexida[i] = false;
				this.posicaoMexida[i] = false;
			}
			this.esq.calcular();
		}

		/** Devolve às partes a rotação (e a posição, na raiz da escalada) que o esqueleto mudou. */
		void escrever() {
			for (int i = 0; i < this.partes.length; i++) {
				if (!this.mexida[i]) {
					continue;
				}
				ModelPart p = this.partes[i];
				p.xRot = (float) this.esq.rx[i];
				p.yRot = (float) this.esq.ry[i];
				p.zRot = (float) this.esq.rz[i];
				if (this.posicaoMexida[i]) {
					p.x = (float) this.esq.x[i];
					p.y = (float) this.esq.y[i];
					p.z = (float) this.esq.z[i];
				}
			}
		}
	}
}
