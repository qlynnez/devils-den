package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS MALAS RACHADAS E O ESTOJO DE VIOLÃO (a 2ª parte da frente 4C, a seção F, 13/11/2026; o corte da 2C: a lista §3.5, `mala_rigida`, AE 22,
 * "rachada", e `bolsa_de_viagem`, AE 23, "o estojo de violão como forma"). Uma TROCA À PARTE, na MESMA CÉLULA, das malas novas da 2C que o
 * Carros põe no mundo (as que o Miudos2C.mala sorteia), no passo dos miúdos do Estacionar e do NaBase, por último no chunk:
 * <ul>
 * <li>os DESTROÇOS dos aviões (os miúdos do Avioes: as cenas dos aeroportos, as quedas na aproximação e no ermo, a queda na metrópole e as
 * pistas de terra; a mala de hoje que o Destrocos2C.trocar fez nova);</li>
 * <li>a CARGA espalhada dos carros com a variação (a mala da Carga que o Destrocos2C.trocar fez nova);</li>
 * <li>a CENA DO ATENDIMENTO DE SOLO (as malas caídas debaixo da porta do porão: AtendimentoDeSolo.cena) e os PERTENCES LARGADOS na revista do
 * bloqueio militar (NaBase2C.pertences), os dois no Estacionar.porMiudos2C.</li>
 * </ul>
 * O que muda (proposta do agente, pela medida do MalasDa4C2Test):
 * <ul>
 * <li>a RÍGIDA (a de bordo e a grande) RACHA em RACHADA delas: a rachada da mesma família, a mesma cor (as 4 da de hoje, na mesma ordem) e o
 * mesmo rumo, a forma pela de hoje: a de pé (a de bordo com o puxador erguido ou recolhido, a grande) fica de pé, com a racha na frente; a
 * deitada fica deitada, com a racha na tampa, ou ESTOURA (ESTOURADA delas: a tampa partida na beira, a roupa escorrendo até o chão, a lasca do
 * lado); a grande aberta como concha vira a estourada (as duas com a roupa para fora);</li>
 * <li>a BOLSA DE VIAGEM é um ESTOJO DE VIOLÃO em ESTOJO delas, com a forma e a cor pelas dela: a cheia é o estojo fechado, a murcha (a que
 * esvaziou) o aberto vazio (levaram o violão), a aberta (a roupa saindo) o aberto com o violão dentro; a preta é o preto, a marinho o marinho,
 * a esportiva o vinho e a sacola xadrez o cáqui;</li>
 * <li>a mala de hoje (o BlocoMiudo MALA), o carrinho de bordo e os outros miúdos não mudam.</li>
 * </ul>
 * O SORTEIO É À PARTE (o SAL, pela célula do miúdo: o mesmo em qualquer chunk e em qualquer ordem): o sorteio das malas de hoje (a família, a
 * forma e a cor do Miudos2C.mala, a metade que vira nova do Destrocos2C) não anda, nenhuma mala sai do lugar nem some, e a regra de pôr (a
 * célula livre, a face de cima firme embaixo) é a mesma: só o bloco muda. Fora da RegraDa4C2 (e na regra de antes dela), a mala de antes.
 * <p>
 * O TERMINAL NÃO TROCA: a decoração empresta as malas novas do terminal (a fila do último voo, a restituição esquecida) pelo Miudos2C.mala e
 * guarda o miúdo pelo ordinal (as Coisas novas estão no fim da enum, e o Mobiliar as leria). Se o terminal devesse trocar, a decoração chamaria o
 * trocar(m, sorteio) logo depois do Miudos2C.mala, com um sorteio dela À PARTE (uma semente nova pela célula, não o q.r da sala: os sorteios
 * seguintes da sala não andariam), e guardaria o ordinal do miúdo trocado.
 */
public final class MalasDa4C2 {
	public static final long SAL = 0xCA77_0097L;
	/**
	 * A mala rígida nova (a de bordo e a grande) que racha (proposta do agente pela medida: a curva do MalasDa4C2Test, 13/11/2026). As cenas têm
	 * ~4,6 rígidas novas (a queda na metrópole, ~7): a 25% por mala, a conta dava ao menos uma rachada em 63% das cenas com a rígida (os
	 * pertences, 70%; a metrópole, 80%), o detalhe de quase todas; a 15%, a conta dá 47% (de 17% na carga a 63% na metrópole, a maior), e o
	 * sorteio dos dois mundos de teste deu 99 rachadas em 749 rígidas, em 63 das 163 cenas (39%).
	 */
	static final double RACHADA = 0.15;
	/** A rígida deitada que racha e ESTOURA, em vez de só rachar (a grande aberta estoura sempre). */
	static final double ESTOURADA = 0.4;
	/**
	 * A bolsa de viagem que é um estojo de violão (proposta do agente pela medida: a 10%, a conta dá o estojo em 28% das cenas com a bolsa; o
	 * sorteio dos dois mundos de teste, 39 estojos em 445 bolsas, em 33 das 135 cenas: 24%).
	 */
	static final double ESTOJO = 0.10;

	/** As coisas que a câmera procura (o /dd veiculos4c ir COISA ...: a Busca4C2). */
	static final String RACHADA_NA_BUSCA = "mala_rachada";
	static final String ESTOJO_NA_BUSCA = "estojo_de_violao";

	/**
	 * Os lugares só de miúdos da vitrine da 4C (o /dd veiculos4c vitrine: a VitrineDa4C, no fim da fila), pelo nome: os 3 jeitos de cada um, na
	 * fila da frente e, em outra cor, na de trás (vitrine).
	 */
	public static final List<String> VITRINE = List.of("a mala de bordo rachada: de pé, deitada e estourada",
			"a mala grande rachada: de pé, deitada e estourada", "o estojo de violão: fechado, aberto vazio e aberto com o violão");

	private MalasDa4C2() {
	}

	/** O sorteio da troca da célula (x, y, z): o mesmo em qualquer chunk. */
	private static SplittableRandom dado(int x, int y, int z) {
		return new SplittableRandom(Povoados.mistura(SAL ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL) ^ y * 0x165667B19E3779F9L));
	}

	/** A coisa é das que trocam (a rígida de bordo, a grande, a bolsa de viagem)? */
	static boolean daTroca(Miudos2C.Coisa c) {
		return c == Miudos2C.Coisa.MALA_DE_BORDO || c == Miudos2C.Coisa.MALA_GRANDE || c == Miudos2C.Coisa.BOLSA_DE_VIAGEM;
	}

	/**
	 * A TROCA DA MALA NOVA 'm' (o gancho do mundo: o Estacionar, no passo dos destroços, da carga e dos miúdos da 2C): a rachada ou o estojo, na
	 * mesma célula, pelo sorteio da célula; senão (o sorteio, a coisa que não troca, fora da RegraDa4C2), o mesmo 'm'. Null fica null.
	 */
	public static Miudos2C.Miudo trocar(Miudos2C.Miudo m) {
		if (m == null || !daTroca(m.coisa()) || !RegraDa4C2.ativa()) {
			return m;
		}
		return trocar(m, dado(m.x(), m.y(), m.z()));
	}

	/**
	 * A troca pelo sorteio 'r' (dois números, sempre: a chance e a estourada). O mesmo 'm' quando não troca. É o que a decoração chamaria se o
	 * terminal devesse trocar (com um sorteio dela à parte; hoje não chama).
	 */
	public static Miudos2C.Miudo trocar(Miudos2C.Miudo m, SplittableRandom r) {
		if (m == null || !daTroca(m.coisa()) || !RegraDa4C2.ativa()) {
			return m;
		}
		double u = r.nextDouble();
		double e = r.nextDouble();
		if (m.coisa() == Miudos2C.Coisa.BOLSA_DE_VIAGEM) {
			// a cheia é o fechado, a murcha o aberto vazio, a aberta o aberto com o violão: a forma e a cor da bolsa, os índices do estojo
			return u < ESTOJO ? new Miudos2C.Miudo(m.x(), m.y(), m.z(), Miudos2C.Coisa.ESTOJO_DE_VIOLAO, m.forma(), m.cor(), m.rumo()) : m;
		}
		if (u >= RACHADA) {
			return m;
		}
		boolean deBordo = m.coisa() == Miudos2C.Coisa.MALA_DE_BORDO;
		// a de bordo: 0 de pé com o puxador erguido, 1 de pé, 2 deitada; a grande: 0 de pé, 1 deitada, 2 aberta como concha
		boolean dePe = deBordo ? m.forma() < 2 : m.forma() == 0;
		boolean aberta = !deBordo && m.forma() == 2;
		int forma = dePe ? 0 : aberta || e < ESTOURADA ? 2 : 1;
		return new Miudos2C.Miudo(m.x(), m.y(), m.z(), deBordo ? Miudos2C.Coisa.MALA_DE_BORDO_RACHADA : Miudos2C.Coisa.MALA_GRANDE_RACHADA, forma, m.cor(),
				m.rumo());
	}

	/** A mala dos destroços como o mundo a põe (o Estacionar.miudos): a nova da 2C (Destrocos2C.trocar) e a troca daqui; null: a mala de hoje. */
	static Miudos2C.Miudo doDestroco(Avioes.Miudo m) {
		return m.chapa() ? null : trocar(Destrocos2C.trocar(m));
	}

	/** O nome do jeito do miúdo trocado (a busca, a medida): "de_pe", "deitada", "estourada"; "fechado", "aberto_vazio", "com_violao". */
	static String jeito(Miudos2C.Miudo m) {
		if (m.coisa() == Miudos2C.Coisa.ESTOJO_DE_VIOLAO) {
			return m.forma() == 0 ? "fechado" : m.forma() == 1 ? "aberto_vazio" : "com_violao";
		}
		return m.forma() == 0 ? "de_pe" : m.forma() == 1 ? "deitada" : "estourada";
	}

	// ============================================================================================== a busca do /dd veiculos4c
	/**
	 * A busca da câmera (a Busca4C2: "mala_rachada", as duas rachadas; "estojo_de_violao"), com a MESMA CONTA que o mundo põe: os destroços dos
	 * aviões dos aeroportos (Avioes.doAeroporto) e as malas da cena do atendimento de solo (AtendimentoDeSolo.doAeroporto), as quedas na
	 * aproximação e no ermo (Quedas.daQueda), as pistas de terra (NasPistasDeTerra.daPista) e os pertences dos bloqueios militares das entradas
	 * (NaBase2C.doBloqueio), todos pelos sítios deles (o perto de cada um aceita o retângulo largo). A queda na metrópole e a carga dos carros
	 * também trocam no mundo, mas a busca não as procura (a planta da metrópole e a Frota das ruas, a 48.000 blocos, custam). O alvo é a célula
	 * do miúdo.
	 */
	static void achar(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		boolean estojo = coisa.equals(ESTOJO_NA_BUSCA);
		if (!estojo && !coisa.equals(RACHADA_NA_BUSCA)) {
			return;
		}
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
			for (Avioes.Miudo m : Avioes.doAeroporto(p, r).miudos()) {
				juntar(doDestroco(m), estojo, "nos destroços do aeroporto", x0, z0, x1, z1, l);
			}
			for (Miudos2C.Miudo m : AtendimentoDeSolo.doAeroporto(p).miudos()) {
				juntar(trocar(m), estojo, "no atendimento de solo", x0, z0, x1, z1, l);
			}
		}
		for (Queda q : r.quedas().perto(x0, z0, x1, z1, 0)) {
			for (Avioes.Miudo m : Quedas.daQueda(q, r).avioes().miudos()) {
				juntar(doDestroco(m), estojo, "na queda", x0, z0, x1, z1, l);
			}
		}
		for (PlantaDaPista p : r.pistas().perto(x0, z0, x1, z1, 0)) {
			for (Avioes.Miudo m : NasPistasDeTerra.daPista(p, r).miudos()) {
				juntar(doDestroco(m), estojo, "na pista de terra", x0, z0, x1, z1, l);
			}
		}
		for (BloqueiosMilitares.Bloqueio b : BasesDoMundo.de(r).bloqueiosPerto(x0, z0, x1, z1, 0)) {
			for (Miudos2C.Miudo m : NaBase2C.doBloqueio(b, NaBase.doBloqueio(b, r)).miudos()) {
				juntar(trocar(m), estojo, "nos pertences do bloqueio militar", x0, z0, x1, z1, l);
			}
		}
	}

	/** O miúdo trocado entra na busca se é o da coisa (o estojo, ou uma das rachadas) e cai no retângulo. */
	private static void juntar(Miudos2C.Miudo m, boolean estojo, String onde, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		if (m == null || m.x() < x0 || m.x() > x1 || m.z() < z0 || m.z() > z1) {
			return;
		}
		boolean ehEstojo = m.coisa() == Miudos2C.Coisa.ESTOJO_DE_VIOLAO;
		boolean ehRachada = m.coisa() == Miudos2C.Coisa.MALA_DE_BORDO_RACHADA || m.coisa() == Miudos2C.Coisa.MALA_GRANDE_RACHADA;
		if (estojo ? !ehEstojo : !ehRachada) {
			return;
		}
		String texto = String.format(Locale.ROOT, "%s (%s, %s) em (%d, %d, %d)", m.coisa().name().toLowerCase(Locale.ROOT), jeito(m), onde, m.x(), m.y(),
				m.z());
		l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(m.x() + 0.5, m.y(), m.z() + 0.5, 0, texto), null, m, null));
	}

	// ============================================================================================== a vitrine
	/**
	 * Os miúdos do lugar 'nome' da vitrine (um dos VITRINE; senão, nenhum), em volta do meio (x, z) dele, no chão y: os 3 jeitos (as formas 0 a
	 * 2) na fila da frente (o +z: o lado da câmera da vista diagonal e da do lado, com o rumo 90 do item), a 2 blocos um do outro; a mala de pé
	 * com a racha (a face norte do modelo) virada para a câmera (o rumo 2), a deitada e a estourada com o rasgo do lado dela; o estojo ao comprido
	 * da fila (o rumo 1). Na fila de trás, os mesmos jeitos em outra cor e de outro rumo.
	 */
	public static List<Miudos2C.Miudo> vitrine(String nome, int x, int y, int z) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		int k = VITRINE.indexOf(nome);
		if (k < 0) {
			return l;
		}
		Miudos2C.Coisa coisa = k == 0 ? Miudos2C.Coisa.MALA_DE_BORDO_RACHADA : k == 1 ? Miudos2C.Coisa.MALA_GRANDE_RACHADA : Miudos2C.Coisa.ESTOJO_DE_VIOLAO;
		// as cores da frente e de trás: a de bordo vermelha e preta, a grande prata e embrulhada, o estojo preto e vinho
		int[] frente = {3, 1, 0};
		int[] tras = {0, 2, 2};
		for (int f = 0; f < 3; f++) {
			l.add(new Miudos2C.Miudo(x - 2 + 2 * f, y, z + 1, coisa, f, frente[k], k == 2 ? 1 : 2));
			l.add(new Miudos2C.Miudo(x - 2 + 2 * f, y, z - 1, coisa, f, tras[k], k == 2 ? 3 : f == 0 ? 3 : 0));
		}
		return l;
	}
}
