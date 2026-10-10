package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.Function;

import com.devilsden.carros.Avioes.Aviao;
import com.devilsden.carros.Avioes.Contexto;
import com.devilsden.carros.Avioes.Lote;
import com.devilsden.carros.Avioes.Mesa;
import com.devilsden.carros.CenasDosAvioes.Ficha;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Impacto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Ponto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;

/**
 * AS CENAS DAS QUEDAS QUE AS CENAS DOS AEROPORTOS NÃO TÊM (M4A2f, 09/10/2026; Quedas; o estudo da destruição, 4.2, "o que caiu do céu").
 * A queda inteira e a barriga são as do aeroporto (CenasDosAvioes.destrocado e partido); estas duas são novas, com as mesmas peças (a
 * seção solta, o grupo deitado, a peça, o miúdo) e o mesmo contrato (o desenho encosta no chão da conta, um dono por célula, nada se
 * encosta). ⚑ Proposta do agente.
 * <ul>
 * <li>O NARIZ CRAVADO: a seção do nariz (a cabine dos pequenos) cravada no buraco que ela abriu (o buraco da QuedasDoMundo: o fundo
 * plano, do comprimento da seção), inclinada na inclinação da queda (de 20 a 35 graus), a frente dela de 0,4 a 3 blocos atrás da parede
 * da frente do buraco e a ponta no fundo: nada entra no chão (o buraco é do chão: o ChaoDaQueda o cavou), e a ponta fica pelo menos 1
 * bloco abaixo da superfície (senão a seção ficou em cima do buraco, e a cena tenta outra inclinação ou outro recuo). O resto do avião
 * espalhado atrás, ao longo do caminho (as seções soltas, rasgadas), as peças e os miúdos.</li>
 * <li>A CAUDA DE PÉ ("o que caiu do céu"): a cauda, a deriva e os profundores juntos, de pé no destroço principal (pelos 3 pontos de
 * baixo, como a cauda de pé do destroçado), e de 1 a 2 pedaços sozinhos, cada um na craterinha dele (um motor, a asa de fora, um tonel);
 * umas peças e uns miúdos em volta. O resto do avião caiu longe dali (não está na cena).</li>
 * </ul>
 */
final class CenasDasQuedas {
	/** Os recuos da ponta do nariz atrás da parede da frente (blocos) e as inclinações a mais (graus) que o nariz cravado tenta. */
	static final double[] RECUOS = {0.4, 0.9, 1.5, 2.2, 3.0};
	static final double[] INCLINACOES = {0, 3, -3, 6, -6};
	/** A ponta do nariz fica ao menos isto abaixo da superfície (blocos): cravada, e não em cima do buraco. */
	static final double CRAVADA = 1.0;
	/** As peças e os miúdos do nariz cravado e da cauda de pé ({de, até}). */
	static final int[] PECAS_DO_NARIZ = {6, 14};
	static final int[] MIUDOS_DO_NARIZ = {15, 40};
	static final int[] PECAS_DA_CAUDA = {2, 5};
	static final int[] MIUDOS_DA_CAUDA = {6, 20};

	private CenasDasQuedas() {
	}

	/**
	 * O LUGAR DA QUEDA que as cenas daqui leem (M4A2h-d, 10/10/2026; o plano do M4A2h, 3.9: "o cravado e o caiu do céu passam a receber os
	 * pontos de impacto (QuedasDoMundo.Ponto, público), não a Queda do ermo"): a direção ({x, z}, unitária), a inclinação da queda (graus),
	 * o primeiro toque e o comprimento do caminho, o destroço principal (o centro do fogo) e o raio do fogo, os pontos de impacto (o
	 * primeiro, o buraco do nariz; as craterinhas) e a SUPERFÍCIE na coluna (o topo do chão planejado mais 1, sem a marca: o nariz cravado
	 * fica abaixo dela). A queda do ermo (doErmo) e a queda na metrópole (QuedasNaMetropole) dão os seus; o ermo sai igual (o hash de antes:
	 * QuedasTest.osPlanosDoErmoSaoOsDeAntes).
	 */
	interface Lugar {
		double[] direcao();

		double inclinacao();

		double[] toque();

		double comprimento();

		double[] principal();

		double raioDoFogo();

		List<Ponto> pontos();

		double superficie(int x, int z);

		/**
		 * A fração do resto do avião que o nariz cravado precisa pôr (a do ermo, metade; a da cidade, menos: o chão dela é picado, e o resto
		 * espalhado atrás do nariz cai em boa parte nos lotes de pé).
		 */
		default double resto() {
			return 0.5;
		}
	}

	/** O lugar de uma queda do ermo (a Queda das Ruínas, como sempre). */
	static Lugar doErmo(Queda q) {
		return new Lugar() {
			@Override
			public double[] direcao() {
				return q.direcao();
			}

			@Override
			public double inclinacao() {
				return q.inclinacao();
			}

			@Override
			public double[] toque() {
				return q.toque();
			}

			@Override
			public double comprimento() {
				return q.comprimento();
			}

			@Override
			public double[] principal() {
				return q.principal();
			}

			@Override
			public double raioDoFogo() {
				return q.raioDoFogo();
			}

			@Override
			public List<Ponto> pontos() {
				return q.pontos();
			}

			@Override
			public double superficie(int x, int z) {
				return q.alvoLiso(x, z) + 1;
			}
		};
	}

	/** A seção solta 'p' no meio, girada (rumo, inclinação, rolagem), com o acabamento: o Carro na origem (como o CenasDosAvioes.secaoSolta). */
	static Carro solta(Ficha fi, Montagem.Parte p, Montagem.Acabamento a, float rumo, float incl, float rol) {
		FamiliaDeAviao.Secao s = p.secao();
		FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(s.papel(), s.tipo(), 0, 0, 0, s.rolagem(), s.lado(), s.viravel());
		return Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), new Montagem.Pose(0, 0, 0, rumo, incl, rol),
				Intermunicipais.coerente(p, a), fi.semente);
	}

	// ================================================================================================== o nariz cravado

	/** O NARIZ CRAVADO (a classe, acima). Devolve se pôs. */
	static boolean cravado(Mesa m, Ficha fi, Queda q) {
		return cravado(m, fi, doErmo(q), Contexto.FORA);
	}

	/** O mesmo, no lugar dado (a queda do ermo ou a da metrópole: Lugar) e no contexto. */
	static boolean cravado(Mesa m, Ficha fi, Lugar q, Contexto ctx) {
		Ponto buraco = q.pontos().isEmpty() ? null : q.pontos().get(0);
		Montagem.Parte nariz = CenasDosAvioes.parte(fi.partes, Papel.NARIZ, 0);
		if (buraco == null || buraco.impacto() != Impacto.BURACO || nariz == null) {
			m.recusa("nariz_sem_buraco");
			return false;
		}
		double[] dir = q.direcao();
		float rumo = Trens.rumo(dir[0], dir[1]);
		SplittableRandom qq = fi.q;
		Function<Montagem.Parte, Montagem.Acabamento> base = CenasDosAvioes.acabamento(fi);
		Montagem.Acabamento a = CenasDosAvioes.soltaRasgada(fi, nariz, base.apply(nariz), qq);
		float rol = (float) ((qq.nextDouble() - 0.5) * 12);
		double superficie = q.superficie((int) Math.floor(buraco.x()), (int) Math.floor(buraco.z()));
		Lote l = new Lote(CenasDosAvioes.chao(m, ctx));
		boolean cravou = false;
		fora:
		for (double mais : INCLINACOES) {
			float incl = (float) -(q.inclinacao() + mais);
			Carro c = solta(fi, nariz, a, rumo, incl, rol);
			double[] pts = CenasDosAvioes.desenho(c);
			// a frente (o ponto do desenho mais à frente, no rumo: a ponta do radome, ou a hélice) fica 'recuo' atrás da parede da frente
			// do buraco (nada dele encosta na parede nem na terra jogada na frente dela); o ponto mais baixo, a ponta cravada
			int frente = 0;
			int baixo = 0;
			for (int k = 3; k < pts.length; k += 3) {
				if (pts[k] * dir[0] + pts[k + 2] * dir[1] > pts[frente] * dir[0] + pts[frente + 2] * dir[1]) {
					frente = k;
				}
				if (pts[k + 1] < pts[baixo + 1]) {
					baixo = k;
				}
			}
			double adiante = pts[frente] * dir[0] + pts[frente + 2] * dir[1];
			for (double recuo : RECUOS) {
				double wx = Montagem.quantizar(buraco.x() - dir[0] * (adiante + recuo));
				double wz = Montagem.quantizar(buraco.z() - dir[1] * (adiante + recuo));
				double chao = CenasDosAvioes.peloDesenho(m, pts, wx, wz, CenasDosAvioes.ENTERRADA, ctx);
				if (Double.isNaN(chao)) {
					m.recusa("nariz_no_chao_mole");
					continue;
				}
				if (chao + pts[baixo + 1] > superficie - CRAVADA) {
					m.recusa("nariz_em_cima_do_buraco");
					continue;
				}
				Carro posta = c.comLugar(wx, wz, Montagem.quantizar(chao));
				if (Avioes.encostaNaCaixa(m, l, CaixaAlta.de(posta))) {
					continue;
				}
				int ini = l.tamanho();
				l.grupo(List.of(posta), List.of(nariz.ordem()), new double[] {posta.x(), posta.chao(), posta.z()});
				if (Avioes.cabem(m, l, ini, ctx)) {
					cravou = true;
					break fora;
				}
			}
		}
		if (!cravou) {
			return false;
		}
		// o resto, espalhado atrás do buraco ao longo do caminho (do primeiro toque até 85% dele), de lado a σ = 5
		double[] s = q.toque();
		double comp = q.comprimento();
		int pedidas = 0;
		int postas = 0;
		for (Montagem.Parte p : fi.partes) {
			if (p == nariz) {
				continue;
			}
			pedidas++;
			double t = 0.85 * qq.nextDouble();
			double g = CenasDosAvioes.gauss(qq) * 5;
			double x = s[0] + dir[0] * comp * t - dir[1] * g;
			double z = s[1] + dir[1] * comp * t + dir[0] * g;
			Montagem.Acabamento ap = CenasDosAvioes.soltaRasgada(fi, p, base.apply(p), qq);
			float[] giro = CenasDosAvioes.giroDaSolta(fi, p, ap, qq, rumo);
			if (CenasDosAvioes.secaoSolta(m, l, fi, p, ap, giro[0], giro[1], giro[2], x, z, 8, ctx)) {
				postas++;
			}
		}
		if (postas < pedidas * q.resto()) {
			m.recusa("nariz_sem_o_resto");
			return false;
		}
		pecasEMiudos(m, l, fi, q, s, dir, comp, 0, 1, 6, PECAS_DO_NARIZ, MIUDOS_DO_NARIZ, ctx);
		Aviao av = CenasDosAvioes.resumo(m, fi, "cravado", new double[] {buraco.x(), superficie, buraco.z()}, rumo, null, null, Double.NaN, null, false);
		return Avioes.por(m, l, av, ctx);
	}

	/**
	 * As peças e os miúdos ao longo do caminho (de t0 a t1, de lado a σ), sorteados como no destroçado: a peça queimada perto do fogo (o
	 * círculo da queda), nenhuma peça nos pequenos (CenasDosAvioes.semPecas).
	 */
	static void pecasEMiudos(Mesa m, Lote l, Ficha fi, Lugar q, double[] s, double[] dir, double comp, double t0, double t1, double sigma, int[] pecas,
			int[] miudos, Contexto ctx) {
		SplittableRandom qp = new SplittableRandom(fi.q.nextLong());
		int np = CenasDosAvioes.semPecas(fi) ? 0 : pecas[0] + qp.nextInt(pecas[1] - pecas[0] + 1);
		boolean largo = FamiliasInternacionais.JATO_LARGO.equals(fi.f.id());
		double[] fogo = q.principal();
		for (int k = 0; k < np; k++) {
			CenasDosAvioes.Pedido pe = CenasDosAvioes.pedido(fi, qp, false, largo);
			long semente = qp.nextLong();
			float rr = (float) (qp.nextDouble() * 360);
			for (int tent = 0; tent < 4; tent++) {
				double t = t0 + (t1 - t0) * qp.nextDouble();
				double g = CenasDosAvioes.gauss(qp) * sigma;
				double x = s[0] + dir[0] * comp * t - dir[1] * g;
				double z = s[1] + dir[1] * comp * t + dir[0] * g;
				boolean queima = fi.fogo && Math.hypot(x - fogo[0], z - fogo[1]) < q.raioDoFogo() * 1.25;
				if (CenasDosAvioes.peca(m, l, pe.tipo(), x, z, rr, pe.rolagem(), pe.rodas(), pe.extras(), pe.cor(), CenasDosAvioes.ferrugemDaPeca(fi, queima),
						semente, ctx, Double.NaN)) {
					break;
				}
			}
		}
		SplittableRandom qm = new SplittableRandom(fi.q.nextLong());
		int nm = miudos[0] + qm.nextInt(miudos[1] - miudos[0] + 1);
		List<double[]> pts = new ArrayList<>();
		for (int k = 0; k < nm; k++) {
			double t = t0 + (t1 - t0) * qm.nextDouble();
			double g = CenasDosAvioes.gauss(qm) * sigma;
			pts.add(new double[] {s[0] + dir[0] * comp * t - dir[1] * g, s[1] + dir[1] * comp * t + dir[0] * g});
		}
		CenasDosAvioes.miudos(m, l, qm, pts, ctx);
	}

	// ================================================================================================== a saída: só as peças

	/**
	 * SÓ AS PEÇAS E OS MIÚDOS (o fim da saída do Quedas: nem a cena do tipo nem o destroçado couberam) ao longo do caminho inteiro, de
	 * lado a σ = 8: as quantidades do nariz cravado (nenhuma peça nos pequenos, só os miúdos). Põe se algo coube; o resumo do avião fica no
	 * destroço principal, para a contagem e a câmera.
	 */
	static boolean soAsPecas(Mesa m, Ficha fi, Queda q) {
		return soAsPecas(m, fi, doErmo(q), Contexto.FORA);
	}

	/** O mesmo, no lugar dado (a queda do ermo ou a da metrópole: Lugar) e no contexto. */
	static boolean soAsPecas(Mesa m, Ficha fi, Lugar q, Contexto ctx) {
		Lote l = new Lote(CenasDosAvioes.chao(m, ctx));
		double[] dir = q.direcao();
		pecasEMiudos(m, l, fi, q, q.toque(), dir, q.comprimento(), 0, 1, 8, PECAS_DO_NARIZ, MIUDOS_DO_NARIZ, ctx);
		if (l.tamanho() == 0 && l.miudos.isEmpty()) {
			m.recusa("so_as_pecas_sem_lugar");
			return false;
		}
		double[] pr = q.principal();
		Aviao av = CenasDosAvioes.resumo(m, fi, Quedas.SO_AS_PECAS, new double[] {pr[0], CenasDosAvioes.chao(m, ctx).altura(pr[0], pr[1]), pr[1]}, Trens.rumo(dir[0], dir[1]),
				null, null, Double.NaN, null, false);
		return Avioes.por(m, l, av, ctx);
	}

	// ================================================================================================== a cauda de pé

	/** A CAUDA DE PÉ, "o que caiu do céu" (a classe, acima). Devolve se pôs. */
	static boolean caiuDoCeu(Mesa m, Ficha fi, Queda q) {
		return caiuDoCeu(m, fi, doErmo(q), Contexto.FORA);
	}

	/** O mesmo, no lugar dado (a queda do ermo ou a da metrópole: Lugar) e no contexto. */
	static boolean caiuDoCeu(Mesa m, Ficha fi, Lugar q, Contexto ctx) {
		List<Montagem.Parte> cauda = new ArrayList<>();
		for (Montagem.Parte p : fi.partes) {
			Papel papel = p.secao().papel();
			if (papel == Papel.CAUDA || papel == Papel.DERIVA || papel == Papel.PROFUNDOR) {
				cauda.add(p);
			}
		}
		if (CenasDosAvioes.parte(cauda, Papel.CAUDA, 0) == null || CenasDosAvioes.parte(cauda, Papel.DERIVA, 0) == null) {
			m.recusa("cauda_sem_deriva");
			return false;
		}
		double[] dir = q.direcao();
		float rumo = Trens.rumo(dir[0], dir[1]);
		SplittableRandom qq = fi.q;
		Function<Montagem.Parte, Montagem.Acabamento> base = CenasDosAvioes.acabamento(fi);
		Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
			Montagem.Acabamento a = base.apply(p);
			int am = p.secao().papel() == Papel.CAUDA ? CenasDosAvioes.com(0, p, Amassado.Zona.FRENTE, "ruptura") : 0;
			return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(am), -1, -1, 0,
					CenasDosAvioes.bits(p.tipo(), "cinta_frente", "cinta_tras"));
		};
		double[] pr = q.principal();
		Lote l = new Lote(CenasDosAvioes.chao(m, ctx));
		boolean emPe = false;
		for (int vez = 0; vez < CenasDosAvioes.CAUDA_DE_PE + 2 && !emPe; vez++) {
			double ang = qq.nextDouble() * 2 * Math.PI;
			double r = vez * 1.5;
			float rg = (float) (rumo + (qq.nextDouble() - 0.5) * 80);
			PoseNosApoios.Resultado res = CenasDosAvioes.deitar(m, cauda, ac, pr[0] + Math.cos(ang) * r, pr[1] + Math.sin(ang) * r, rg, false, ctx);
			if (CenasDosAvioes.apoiosDoDeitado(m, res, ctx) == null || !CenasDosAvioes.contatosFirmes(m, res, cauda, ac, ctx)) {
				m.recusa("cauda_de_pe_sem_apoio");
				continue;
			}
			Montagem.Pose pose = CenasDosAvioes.encostar(m, fi, cauda, res.pose(), ac, ctx);
			if (pose == null) {
				m.recusa("cauda_de_pe_no_chao_mole");
				continue;
			}
			emPe = CenasDosAvioes.deslizarGrupo(m, l, fi, cauda, pose, ac, CenasDosAvioes.corpo(cauda), ctx) != null;
		}
		if (!emPe) {
			return false;
		}
		// os pedaços sozinhos, cada um na craterinha dele: os motores primeiro, depois a asa de fora, os tonéis, a asa de dentro, o nariz
		List<Montagem.Parte> pedacos = new ArrayList<>();
		for (Papel papel : new Papel[] {Papel.MOTOR, Papel.ASA_EXT, Papel.TONEL, Papel.TONEL_ASA, Papel.ASA_INT, Papel.NARIZ}) {
			for (Montagem.Parte p : fi.partes) {
				if (p.secao().papel() == papel) {
					pedacos.add(p);
				}
			}
		}
		int k = 0;
		for (Ponto c : q.pontos()) {
			if (c.impacto() != Impacto.CRATERINHA || k >= pedacos.size()) {
				continue;
			}
			// um pedaço de cada papel: o segundo motor e a outra asa ficam de fora (caíram longe)
			Montagem.Parte p = pedacos.get(k);
			k = proximoPapel(pedacos, k);
			Montagem.Acabamento a = CenasDosAvioes.soltaRasgada(fi, p, base.apply(p), qq);
			float[] giro = CenasDosAvioes.giroDaSolta(fi, p, a, qq, rumo);
			CenasDosAvioes.secaoSolta(m, l, fi, p, a, giro[0], giro[1], giro[2], c.x(), c.z(), c.raio() + 6, ctx);
		}
		double[] s = q.toque();
		pecasEMiudos(m, l, fi, q, s, dir, q.comprimento(), 0, 1, 8, PECAS_DA_CAUDA, MIUDOS_DA_CAUDA, ctx);
		double y = CenasDosAvioes.chao(m, ctx).altura(pr[0], pr[1]);
		Aviao av = CenasDosAvioes.resumo(m, fi, "cauda_de_pe", new double[] {pr[0], y, pr[1]}, rumo, null, null, Double.NaN, null, false);
		return Avioes.por(m, l, av, ctx);
	}

	/** O índice do primeiro pedaço de outro papel depois de 'k' (ou o tamanho da lista). */
	static int proximoPapel(List<Montagem.Parte> pedacos, int k) {
		Papel papel = pedacos.get(k).secao().papel();
		int i = k + 1;
		while (i < pedacos.size() && pedacos.get(i).secao().papel() == papel) {
			i++;
		}
		return i;
	}
}
