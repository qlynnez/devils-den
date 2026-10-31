package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.InterioresDoMetro;
import com.devilsden.decoracao.Mobiliar;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.roteiro.Passo;
import com.devilsden.dev.roteiro.Roteiro;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoAeroporto;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;

/**
 * O CONSERTO DAS 5 FOTOS QUE FALHARAM NA ONDA 1 DA DECORAÇÃO PARTE 3 (25/10/2026; o pedido do dono em docs/design/01-capitulo-1-ambientacao.md,
 * "A volta ao Max e as decisões da onda 1 da decoração 3"), no mundo da SEMENTE 20261003 (o sal que o jogo tira dela, SementeDoJogo, e o
 * Rodovias inteiro no chão de relevo dos testes, o do VariedadeTest): os povoados, as rodovias, os aeroportos, os prédios e a decoração
 * saem como no jogo (o sorteio não lê o chão: a mina pequena da metrópole (4295, -5063) sai no mesmo núcleo que o /dd mineradora contar do
 * jogo mediu em 18/10/2026, e a torre de controle do aeroporto mais perto, onde o d3-dentro a achou); o que lê o chão (o sítio da mina, as
 * alturas) pode sair diferente no jogo. Os testes:
 * <ol>
 * <li>as CAUSAS das 5 falhas, cada uma com a prova (a busca de antes não acha, a de agora acha): o terminal mais perto além dos 8.000 da busca
 * dos prédios; a esteira pelo Rodovias.metropolesPerto, que só vê as 9 células do meio da caixa; o carro partido além dos 4.000; a mina
 * grande além dos 16.000; o metrô pela caixa de 512 em volta de quem chama;</li>
 * <li>o CHECK-IN dos terminais: o saguão do internacional que perdeu o teto (o alto cortado pelo estrago) não é cômodo, e fica sem o balcão (o
 * dono decide; o roteiro vai ao terminal que tem tudo);</li>
 * <li>o ROTEIRO d3-conserto passo a passo: de onde a câmera está em cada passo (o dd ir, ou a câmera do comando de antes), cada comando acha
 * o alvo; o lugar e a distância de cada um vão para a saída (o doc 05); as esperas cabem no executor; as quatro minas de cima têm arranjos
 * diferentes; o aeroporto inteiro é um terminal só.</li>
 * </ol>
 */
class ConsertoDaOnda1Test {
	static final long SEMENTE = 20261003L;
	/** A metrópole das rodadas de 18/10/2026 (o ponto de partida dos roteiros d3-*). */
	static final int PX = -2720;
	static final int PZ = -4573;
	/** O orçamento das esperas do roteiro (o do IrNaQuedaDaMetropoleTest: dos 20 minutos do executor, 12 de esperas). */
	static final double ORCAMENTO_DAS_ESPERAS_S = 12 * 60;
	static Rodovias mundo;

	@BeforeAll
	static void montar() throws IOException {
		mundo = VariedadeTest.mundo(SementeDoJogo.salDosVulcoes(SEMENTE));
	}

	@AfterAll
	static void soltar() {
		mundo = null;
	}

	static double distancia(Predio p, double px, double pz) {
		return Math.hypot((p.x0() + p.x1()) / 2.0 - px, (p.z0() + p.z1()) / 2.0 - pz);
	}

	static double segundos(long inicio) {
		return (System.nanoTime() - inicio) / 1e9;
	}

	// ====================================================================================================== 1. as causas
	@Test
	void asCausasDasCincoFalhas() {
		StringBuilder t = new StringBuilder();
		// 1. o aeroporto por dentro: o terminal mais perto além dos 8.000 (a caixa da busca de todos os prédios não o pega)
		long t0 = System.nanoTime();
		List<IrNaDecoracao.NoPredio> terminais = IrNaDecoracao.terminais(mundo, PX, PZ, 32000);
		assertFalse(terminais.isEmpty());
		Predio maisPerto = terminais.get(0).predio();
		assertTrue(IrNaDecoracao.terminais(mundo, PX, PZ, 8000).isEmpty(), "um terminal na caixa de 8.000: a falha seria outra");
		int[] contados = {0};
		IrNaDecoracao.Achado saguao = IrNaDecoracao.achar(mundo, Ambiente.SAGUAO, null, null, 0, PX, PZ, contados);
		assertNotNull(saguao, "a busca dos terminais não achou o saguão");
		assertEquals(maisPerto.semente(), saguao.predio().semente(), "o saguão não é o do terminal mais perto");
		t.append(String.format(Locale.ROOT, "%n  1. o terminal mais perto (%d, %d)-(%d, %d), %d andares, a %.0f (a busca de antes ia a 8.000); o saguão achado em %.1f s",
				maisPerto.x0(), maisPerto.z0(), maisPerto.x1(), maisPerto.z1(), maisPerto.andares(), distancia(maisPerto, PX, PZ), segundos(t0)));
		// 2. a esteira: pelas metrópoles, a caixa de 16.000 da rodada (de onde ela chamou) vê 2 metrópoles, nenhuma com aeroporto; pelos aeroportos, acha
		int ex = -2861;
		int ez = -4422;
		int metropoles = 0;
		int comAeroporto = 0;
		for (PlantaDaMetropole pl : mundo.metropolesPerto(ex - 16000, ez - 16000, ex + 16000, ez + 16000, 2000)) {
			metropoles++;
			comAeroporto += mundo.aeroportos().planta(pl.metropole()) != null ? 1 : 0;
		}
		assertEquals(0, comAeroporto, "pela conta de antes, a esteira teria um aeroporto");
		assertTrue(metropoles <= 9, "o metropolesPerto viu mais que as células do meio");
		long t2 = System.nanoTime();
		List<IrNaCidade.Coisa> esteiras = IrNaCidade.perto(mundo, "esteira", ex, ez, IrNaCidade.alcance("esteira"));
		assertFalse(esteiras.isEmpty(), "a esteira pelos aeroportos não achou nenhuma");
		IrNaCidade.Coisa e0 = esteiras.get(0);
		t.append(String.format(Locale.ROOT, "%n  2. a esteira: a conta de antes via %d metrópoles e %d aeroportos; agora, %d esteiras a até %d, a mais perto em (%.0f, %.0f) a"
				+ " %.0f (%.1f s)", metropoles, comAeroporto, esteiras.size(), IrNaCidade.alcance("esteira"), e0.x(), e0.z(), Math.hypot(e0.x() - ex, e0.z() - ez),
				segundos(t2)));
		// 3. o carro partido: nenhum a até 4.000; o mais perto, na busca de 8.000
		assertTrue(IrNosVeiculos.achar(mundo, "metade", PX, PZ, 4000).isEmpty(), "um carro partido a até 4.000: a falha seria outra");
		long t3 = System.nanoTime();
		List<Carro> metades = IrNosVeiculos.nasBuscas(mundo, "metade", PX, PZ, 0);
		assertFalse(metades.isEmpty(), "nenhum carro partido nas buscas");
		Carro m0 = metades.get(0);
		double s3 = segundos(t3);
		long t3b = System.nanoTime();
		List<Carro> em16 = IrNosVeiculos.achar(mundo, "metade", PX, PZ, 16000);
		t.append(String.format(Locale.ROOT, "%n  3. o carro partido: 0 a até 4.000; o mais perto em (%.0f, %.0f) a %.0f (%.1f s); %d na caixa de 16.000 (%.1f s)", m0.x(),
				m0.z(), Math.hypot(m0.x() - PX, m0.z() - PZ), s3, em16.size(), segundos(t3b)));
		// 4. a mina grande: nenhuma a até 16.000; a mais perto, na de 32.000
		MineradorasDoMundo minas = MineradorasDoMundo.de(mundo);
		assertTrue(IrNaMineradora.comACena(minas, PX, PZ, 16000, "grande").isEmpty(), "uma grande a até 16.000: a falha seria outra");
		long t4 = System.nanoTime();
		List<PlantaDaMineradora> grandes = IrNaMineradora.nasBuscas(minas, "grande", PX, PZ, 0);
		assertFalse(grandes.isEmpty(), "nenhuma mina grande a até 32.000");
		int todas = IrNaMineradora.perto(minas, PX, PZ, 32000).size();
		t.append(String.format(Locale.ROOT, "%n  4. a mina grande: 0 a até 16.000; a mais perto, a da metrópole (%d, %d), a %.0f (%.1f s); na caixa de 32.000, %d minas e %d"
				+ " grandes", grandes.get(0).cidade().x(), grandes.get(0).cidade().z(), IrNaMineradora.distancia(grandes.get(0), PX, PZ), segundos(t4), todas,
				grandes.size()));
		// 5. o metrô: a caixa de antes (512 em volta de quem chama) não vê o metrô de quem está a 1.500 do meio da cidade; a de agora vê
		int fx = PX + 1500;
		PlantaDaMetropole cidade = mundo.plantaDaMetropole(IrNaCidade.metropolesNoRaio(mundo, PX, PZ, 10, 0).get(0));
		assertNotNull(cidade.metro(), "a metrópole das rodadas sem metrô");
		int deAntes = InterioresDoMetro.doMetro(cidade.metro(), fx - 512, PZ - 512, fx + 512, PZ + 512).size();
		List<IrNaDecoracaoDeFora.Achado> agora = IrNaDecoracaoDeFora.noMetro(null, mundo, fx, PZ, 4000);
		assertEquals(0, deAntes, "a caixa de antes já via o metrô");
		assertFalse(agora.isEmpty(), "o metrô sem os miúdos da decoração de fora");
		t.append(String.format(Locale.ROOT, "%n  5. o metrô da metrópole (%d, %d), raio %d: de (%d, %d), a caixa de antes acha 0 miúdos; a de agora, %d (o mais perto a %.0f)",
				PX, PZ, cidade.metropole().raio(), fx, PZ, agora.size(), agora.get(0).distancia()));
		System.out.println("[medida] as causas das 5 falhas, na semente " + SEMENTE + ":" + t);
	}

	// ====================================================================================================== o metrô das fotos
	/**
	 * O METRÔ DAS FOTOS (o conserto do metrô, 30/10/2026): no d3-conserto do integrador, as fotos do metrô (de 3 blocos) não mostraram nenhum
	 * miúdo, e o save (teste_d3_conserto) não tinha nenhum miúdo de chão nas 106 seções do metrô, só 4 relógios de parede: as duas estações
	 * vistas têm o piso em meio bloco (a laje de calçada de baixo em y 55 e 58) e o miúdo pedia a face firme embaixo; o da via ficava no ar
	 * (a base 10 dava o y do ar de cima do lastro). Agora cada miúdo de chão a até 64 blocos do ponto das fotos assenta no plano do chunk dele
	 * (InterioresDoMetro.assentaNoPlano: o que o ObrasDoMetro constrói), e nenhum é da via; a lista dos 10 mais perto são os índices do roteiro.
	 */
	@Test
	void oMetroDasFotosAssenta() {
		PlantaDaMetropole cidade = mundo.plantaDaMetropole(IrNaCidade.metropolesNoRaio(mundo, PX, PZ, 10, 0).get(0));
		List<IrNaDecoracaoDeFora.Achado> l = IrNaDecoracaoDeFora.noMetro(null, mundo, PX, PZ, 4000);
		int perto = 0;
		int finas = 0;
		StringBuilder t = new StringBuilder();
		for (int i = 0; i < l.size(); i++) {
			Interiores.Movel m = l.get(i).m();
			if (i < 10) {
				t.append(String.format(Locale.ROOT, "%n  %d. %s em (%d, %d, %d)", i, l.get(i).texto(), m.x(), m.y(), m.z()));
			}
			if (m.mobilia().naParede() || Math.hypot(m.x() - PX, m.z() - PZ) > 64) {
				continue;
			}
			perto++;
			if (m.mobilia().naLaje()) {
				finas++;
			}
			assertTrue(InterioresDoMetro.assentaNoPlano(m, PlanoDoMetro.doChunk(cidade.metro(), m.x() & ~15, m.z() & ~15)), "não assenta no plano: " + m);
		}
		System.out.println("[medida] o metrô das fotos: " + l.size() + " miúdos na cidade; " + perto + " de chão a até 64 do ponto das fotos, todos"
				+ " assentados (" + finas + " na camada fina da meia-laje); os 10 mais perto:" + t);
		assertTrue(perto > 0 && finas > 0, "o metrô das fotos sem miúdo de chão perto, ou sem a camada fina");
		assertTrue(l.size() >= 10, "o roteiro pede o metrô 9");
	}

	// ====================================================================================================== 2. o check-in
	/**
	 * O CHECK-IN DOS TERMINAIS: o balcão só entra no saguão que é cômodo (o Comodos pede o teto a até 12 blocos); o saguão do internacional que
	 * perdeu o teto (o alto cortado pelo estrago do Arquiteto) fica a céu aberto, sem o cômodo, e a partição do térreo (o saguão, a revista e
	 * a restituição) cai na ala: sem balcão. A prova: todo terminal sem o teto em toda a fileira não tem balcão (o de parte do teto, o estragado,
 * pode ter alguns).
	 */
	@Test
	void oCheckInSoNoSaguaoComTeto() {
		Map<String, Integer> conta = new TreeMap<>();
		for (IrNaDecoracao.NoPredio n : IrNaDecoracao.terminais(mundo, PX, PZ, 32000)) {
			Predio p = n.predio();
			Volume v = mundo.volume(p, n.planta().explosoes());
			List<int[]> fileira = PrediosDoAeroporto.fileiraDoCheckIn(p);
			if (fileira.isEmpty()) {
				continue;
			}
			// as células da fileira com algo sólido em cima (o teto do saguão, a até a altura do desenho)
			int comTeto = 0;
			for (int[] f : fileira) {
				boolean teto = false;
				for (int y = 2; y < v.altura; y++) {
					teto |= v.em(f[0], y, f[1]).solida();
				}
				comTeto += teto ? 1 : 0;
			}
			// a frente 2A (31/10/2026; o acréscimo do dono, a lista §1.2): o saguão a céu aberto ganha o check-in; na regra de antes dela, nenhum
			int balcoes = 0;
			for (Interiores.Movel m : Interiores.mobiliado(p, v).moveis()) {
				balcoes += m.mobilia() == Mobilia.BALCAO_DE_CHECK_IN ? 1 : 0;
			}
			int balcoesAntes = 0;
			for (Interiores.Movel m : com.devilsden.decoracao.RegraDa2A.naRegraDeAntes(() -> Interiores.mobiliado(p, v)).moveis()) {
				balcoesAntes += m.mobilia() == Mobilia.BALCAO_DE_CHECK_IN ? 1 : 0;
			}
			String teto = comTeto == 0 ? "o saguão sem teto" : comTeto < fileira.size() ? "o saguão com parte do teto" : "o saguão com teto";
			conta.merge(p.andares() + " andares, " + teto + ", " + (balcoes > 0 ? "com" : "sem") + " o check-in (antes da 2A: " + (balcoesAntes > 0 ? "com" : "sem") + ")", 1, Integer::sum);
			if (comTeto == 0) {
				assertEquals(0, balcoesAntes, "o check-in no saguão sem teto na regra de antes da 2A: " + p);
				assertTrue(balcoes >= 0.8 * fileira.size(), "o saguão a céu aberto sem o check-in: " + balcoes + " de " + fileira.size() + " em " + p);
			}
		}
		System.out.println("[medida] o check-in nos terminais a até 32.000 de (" + PX + ", " + PZ + "): " + conta);
	}

	// ====================================================================================================== 3. o roteiro
	/** Um passo do roteiro que procura: o que achou, o lugar, a distância de onde a câmera estava, a câmera depois e a coisa achada. */
	record Achado(String texto, double x, double z, double distancia, double[] camera, Object coisa) {
	}

	/**
	 * O comando de busca do roteiro, a partir de (px, pz): o achado, ou null se o comando não é de busca. Falha se não acha (o comando faria o
	 * "só há" do chat, e a foto sairia do lugar errado).
	 */
	static Achado procurar(String comando, double px, double pz) {
		String[] a = comando.split(" ");
		int x = (int) Math.floor(px);
		int z = (int) Math.floor(pz);
		if (a.length < 5 || !a[0].equals("dd") || !a[2].equals("ir")) {
			return null;
		}
		switch (a[1]) {
			case "decoracao" -> {
				Mobilia foco = a.length > 5 ? Mobilia.valueOf(a[5].toUpperCase(Locale.ROOT)) : null;
				int[] c = {0};
				IrNaDecoracao.Achado d = IrNaDecoracao.achar(mundo, Ambiente.valueOf(a[3].toUpperCase(Locale.ROOT)), null, foco, Integer.parseInt(a[4]), x, z, c);
				assertNotNull(d, comando + ": só há " + c[0]);
				Predio p = d.predio();
				// a câmera fica dentro do cômodo: o próximo passo procura de dentro do prédio (o meio dele)
				double[] cam = {(p.x0() + p.x1()) / 2.0, p.piso() + d.comodo().y, (p.z0() + p.z1()) / 2.0};
				return new Achado(String.format(Locale.ROOT, "%s (%d, %d)-(%d, %d), o cômodo de %d células no andar y %d", p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(),
						d.comodo().tamanho(), d.comodo().y), cam[0], cam[2], distancia(p, px, pz), cam, p);
			}
			case "cidade" -> {
				List<IrNaCidade.Coisa> l = IrNaCidade.perto(mundo, a[3], x, z, IrNaCidade.alcance(a[3]));
				int i = Integer.parseInt(a[4]);
				assertTrue(i < l.size(), comando + ": só há " + l.size());
				IrNaCidade.Coisa c = l.get(i);
				double[] cam = IrNaColeta.posicao(new double[] {c.x(), c.y(), c.z()}, IrNaCidade.yaw(c), a[5], Integer.parseInt(a[6]), Integer.parseInt(a[7]));
				return new Achado(c.texto(), c.x(), c.z(), Math.hypot(c.x() - px, c.z() - pz), cam, c);
			}
			case "veiculos" -> {
				int i = Integer.parseInt(a[4]);
				List<Carro> l = IrNosVeiculos.nasBuscas(mundo, a[3], x, z, i);
				assertTrue(i < l.size(), comando + ": só há " + l.size());
				Carro c = l.get(i);
				double[] cam = IrNaColeta.posicao(new double[] {c.x(), c.chao(), c.z()}, c.rumo(), a[5], Integer.parseInt(a[6]), Integer.parseInt(a[7]));
				return new Achado(c.tipo().nome() + " (" + IrNosVeiculos.jeito(c) + ")", c.x(), c.z(), Math.hypot(c.x() - px, c.z() - pz), cam, c);
			}
			case "mineradora" -> {
				int i = Integer.parseInt(a[4]);
				List<PlantaDaMineradora> l = IrNaMineradora.nasBuscas(MineradorasDoMundo.de(mundo), a[3], x, z, i);
				assertTrue(i < l.size(), comando + ": só há " + l.size());
				PlantaDaMineradora p = l.get(i);
				PlantaDaMineradora.Marco k = IrNaMineradora.marco(p, a[3], x, z);
				double[] cam = IrNaColeta.posicao(new double[] {k.x(), k.y(), k.z()}, k.rumo(), a[5], Integer.parseInt(a[6]), Integer.parseInt(a[7]));
				return new Achado(String.format(Locale.ROOT, "a mina %s da metrópole (%d, %d), o arranjo %s, o marco %s", p.sitio().grande() ? "grande" : "pequena",
						p.cidade().x(), p.cidade().z(), p.arranjo(), k.nome()), k.x(), k.z(), Math.hypot(k.x() - px, k.z() - pz), cam, p);
			}
			case "decoracao_fora" -> {
				assertEquals("metro", a[3], "só o metrô no roteiro do conserto: " + comando);
				int i = Integer.parseInt(a[4]);
				List<IrNaDecoracaoDeFora.Achado> l = IrNaDecoracaoDeFora.noMetro(null, mundo, x, z, 4000);
				if (l.size() <= i) {
					l = IrNaDecoracaoDeFora.noMetro(null, mundo, x, z, 16000);
				}
				assertTrue(i < l.size(), comando + ": só há " + l.size());
				Interiores.Movel m = l.get(i).m();
				double[] cam = IrNaDecoracaoDeFora.camera(m, a[5], Integer.parseInt(a[6]), Integer.parseInt(a[7]));
				return new Achado(l.get(i).texto() + " em y " + m.y(), m.x() + 0.5, m.z() + 0.5, l.get(i).distancia(), cam, m);
			}
			default -> {
				return null;
			}
		}
	}

	@Test
	void oRoteiroAchaCadaAlvo() throws IOException {
		List<Passo> passos = Roteiro.ler(Files.readAllLines(Path.of("roteiros", "d3-conserto.txt"), StandardCharsets.UTF_8));
		double px = 0;
		double pz = 0;
		double esperas = 0;
		int longe = 0;
		Set<String> fotos = new HashSet<>();
		List<String> arranjos = new ArrayList<>();
		Set<Long> terminais = new HashSet<>();
		StringBuilder t = new StringBuilder();
		for (Passo p : passos) {
			switch (p.acao()) {
				case "esperar" -> esperas += p.inteiro(0) / 20.0;
				case "foto" -> assertTrue(fotos.add(p.texto(0)), "a foto repetida: " + p.texto(0));
				case "comando" -> {
					String c = p.resto(0);
					if (c.startsWith("dd ir ")) {
						String[] a = c.split(" ");
						double nx = Integer.parseInt(a[2]);
						double nz = Integer.parseInt(a[3]);
						longe += Math.hypot(nx - px, nz - pz) > 2000 ? 1 : 0;
						px = nx;
						pz = nz;
						t.append(String.format(Locale.ROOT, "%n  linha %d: %s", p.linha(), c));
						continue;
					}
					long t0 = System.nanoTime();
					Achado a = procurar(c, px, pz);
					if (a == null) {
						continue;
					}
					t.append(String.format(Locale.ROOT, "%n  linha %d: %s -> %s, em (%.0f, %.0f), a %.0f blocos; a câmera em (%.0f, %.0f, %.0f) (%.1f s)", p.linha(), c,
							a.texto(), a.x(), a.z(), a.distancia(), a.camera()[0], a.camera()[1], a.camera()[2], segundos(t0)));
					longe += a.distancia() > 2000 ? 1 : 0;
					if (a.coisa() instanceof PlantaDaMineradora m && c.contains(" cima ")) {
						arranjos.add(m.arranjo() + (m.sitio().grande() ? " (a grande)" : ""));
					}
					if (a.coisa() instanceof Predio pr && pr.tipo() == Predio.Tipo.TERMINAL) {
						terminais.add(pr.semente());
					}
					px = a.camera()[0];
					pz = a.camera()[2];
				}
				default -> {
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o roteiro d3-conserto: %d fotos, %.1f min de esperas, %d lugares longe; as minas de cima: %s%s%n", fotos.size(),
				esperas / 60, longe, arranjos, t);
		assertTrue(esperas <= ORCAMENTO_DAS_ESPERAS_S, "as esperas passam do orçamento: " + esperas + " s");
		assertEquals(1, terminais.size(), "o aeroporto do roteiro em mais de um terminal: " + terminais);
		assertEquals(4, arranjos.size(), "as minas de cima: " + arranjos);
		Set<String> diferentes = new HashSet<>();
		for (String a : arranjos) {
			diferentes.add(a.replace(" (a grande)", ""));
		}
		assertEquals(4, diferentes.size(), "duas minas do roteiro com o mesmo arranjo: " + arranjos);
		assertTrue(fotos.size() >= 20, "poucas fotos: " + fotos.size());
	}
}
