package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS BLOQUEIOS MILITARES (16/10/2026): "bem menos frequentes que as da polícia" (a meta do plano: ~1 para cada 8; a contagem da polícia
 * pela regra dela, 1 + raio / 150 por metrópole mais o do presídio, e 25% das vilas, com o aproveitamento medido no BloqueiosTest: 94% nas
 * metrópoles, 17,5% das vilas); só nas rodovias, de DE a ATE da borda da metrópole, nunca dentro de uma cidade nem perto de um posto; a fila
 * civil antes, na mão de quem chegava; as reservas da Frota cobrindo os veículos; um em cada acesso de base, na estrada dela; o mesmo
 * plano em qualquer ordem.
 */
class BloqueiosMilitaresTest {
	static final long[] SAIS = BasesTest.SAIS;

	/** A polícia esperada no mundo (a regra do Bloqueios com o aproveitamento medido): as metrópoles e as vilas da área. */
	static double policia(MundoDaBase w) {
		double n = 0;
		for (Povoado m : w.metropoles) {
			n += (1 + m.raio() / 150 + 0.425) * 0.94;
		}
		int vilas = 0;
		for (int cx = 0; cx < MundoDaBase.LADO / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < MundoDaBase.LADO / Povoados.CELULA_VILA; cz++) {
				Povoado p = w.rodovias.povoados().noDaCelula(cx, cz);
				if (p != null && p.tipo() == Povoados.Tipo.VILA) {
					vilas++;
				}
			}
		}
		return n + vilas * Bloqueios.CHANCE_NA_VILA * 0.7;
	}

	@Test
	void bemMenosQueOsDaPolicia() {
		int entradas = 0;
		int dasBases = 0;
		int pedidos = 0;
		double policia = 0;
		Map<String, Integer> recusas = new TreeMap<>();
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			policia += policia(w);
			for (Povoado m : w.metropoles) {
				BloqueiosMilitares b = w.mundo.bloqueios(m);
				entradas += b.lista().size();
				pedidos += BloqueiosMilitares.pedidos(m, w.rodovias.povoados(), w.mundo.leitura());
				b.recusas().forEach((k, v) -> recusas.merge(k, v, Integer::sum));
			}
			for (PlantaDaBase p : w.plantas()) {
				dasBases += p.bloqueio() != null ? 1 : 0;
			}
		}
		int militares = entradas + dasBases;
		double razao = militares / policia;
		System.out.printf(Locale.ROOT, "[medida] os bloqueios militares: %d nas entradas (de %d pedidos) e %d nos acessos das bases = %d; a polícia esperada"
				+ " %.0f; a razão 1 para %.1f; as recusas %s%n", entradas, pedidos, dasBases, militares, policia, 1 / razao, recusas);
		assertTrue(razao >= 1.0 / 12 && razao <= 1.0 / 5, "a razão fora de ~1/8: 1 para " + 1 / razao);
		assertTrue(entradas > dasBases / 2, "poucos nas entradas");
	}

	@Test
	void naRodoviaForaDasCidadesLongeDosPostos() {
		int conferidos = 0;
		int fila = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					conferir(w, m, b);
					conferidos++;
					fila += (int) b.veiculos().stream().filter(BloqueiosMilitares.Veiculo::civil).count();
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bloqueios das entradas conferidos, %d carros na fila%n", conferidos, fila);
		assertTrue(conferidos > 5);
	}

	static void conferir(MundoDaBase w, Povoado c, BloqueiosMilitares.Bloqueio b) {
		Trecho t = b.t();
		assertNotNull(t);
		assertFalse(t.rua() || t.ferrovia(), "fora da rodovia");
		assertTrue(t.a().equals(c) || t.b().equals(c), "a rodovia não chega na metrópole");
		double[] meio = BloqueiosMilitares.ponto(t, b.estacao(), 0);
		double d = c.distancia(meio[0], meio[1]) - c.raio();
		assertTrue(d >= BloqueiosMilitares.DE - 1 && d <= BloqueiosMilitares.ATE + 3, "a distância da borda: " + d);
		for (BloqueiosMilitares.Peca p : b.pecas()) {
			Povoados.Posicao pos = Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5);
			assertTrue(Math.abs(pos.lado()) <= BloqueiosMilitares.BORDA + 3.5, "a peça longe da pista: " + pos.lado());
			for (Povoado o : w.rodovias.povoados().nosPerto(p.x(), p.z(), 1)) {
				assertTrue(o.distancia(p.x(), p.z()) > o.raio() + 40, "a peça dentro de uma cidade");
			}
			for (int[] q : w.mundo.leitura().postos(t)) {
				assertTrue(Industrias.distancia(q[0], q[1], q[2], q[3], p.x(), p.z()) >= 20, "a peça perto de um posto");
			}
			// desde a frente 2B da decoração parte 3 (30/10/2026): os ouriços, a rede, os miúdos, o gerador e as peças do bloqueio rompido
			assertTrue(p.m() == Material.CONCERTINA || p.m() == Material.BARREIRA || p.m() == Material.SACOS_DE_AREIA || p.m() == Material.HOLOFOTE
					|| DigitaisMilitaresTest.DA_FRENTE.contains(p.m()), "a peça de outro material: " + p.m());
		}
		int sentido = t.b().equals(c) ? 1 : -1;
		boolean caminhao = false;
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			assertEquals(sentido, v.sentido());
			caminhao |= v.tipo().equals("CAMINHAO_MILITAR");
			for (double[] r : b.reservas()) {
				assertTrue(v.s() - 3 >= r[0] && v.s() + 3 <= r[1], "o veículo fora da reserva");
			}
			// o bloqueio rompido (a frente 2B, 30/10/2026): o primeiro da fila batido na barreira e a fila do outro lado, depois dos militares
			if (v.civil() && !b.rompido()) {
				assertTrue((v.s() - b.estacao()) * sentido < -10, "a fila depois do bloqueio");
				assertTrue(v.lado() * sentido > 0, "a fila na contramão");
			}
		}
		assertTrue(caminhao, "sem o caminhão atravessado");
		assertFalse(w.mundo.reservas(t).isEmpty(), "a Frota não recebe a reserva");
	}

	@Test
	void umEmCadaAcessoDeBaseNaEstradaDela() {
		int n = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (PlantaDaBase p : w.plantas()) {
				if (p.acesso() == null) {
					continue;
				}
				BloqueiosMilitares.Bloqueio b = p.bloqueio();
				assertNotNull(b, "a base com acesso sem o bloqueio");
				assertEquals("base", b.onde());
				for (BloqueiosMilitares.Peca q : b.pecas()) {
					double dist = p.distanciaAoAcesso(q.x() + 0.5, q.z() + 0.5);
					assertTrue(dist <= PlantaDaBase.MEIO_ACESSO + PlantaDaBase.TALUDE_DO_ACESSO, "a peça fora da estrada da base: " + dist);
					assertFalse(p.sitio().noNucleo(q.x(), q.z()), "a peça dentro do núcleo");
				}
				for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
					assertTrue(p.distanciaAoAcesso(v.x(), v.z()) <= PlantaDaBase.MEIO_ACESSO, "o veículo fora do asfalto do acesso");
					assertFalse(p.sitio().distanciaAoNucleo(v.x(), v.z()) < 5, "o veículo na portaria");
				}
				n++;
			}
		}
		System.out.println("[medida] " + n + " bloqueios nos acessos das bases conferidos");
		assertTrue(n > 5);
	}

	/**
	 * ⛑ 16/10/2026 (a ressalva do dono: "senti a falta da adição de algumas tendas improvisadas dos soldados"): O ACAMPAMENTO ao lado da
	 * via, atrás dos sacos de areia. Toda coluna do desenho longe da pista (a 8 do eixo ou mais: os sacos vão até MEIA + 3), a do anel do
	 * talude a ANEL_LONGE_DA_VIA ou mais, fora das cidades, longe dos postos e das outras rodovias; no acesso da base, fora do núcleo; a
	 * obra sem nada voando, só com os materiais do acampamento (sem água, sem fogo), com ao menos uma barraca (a lona) e o ninho (os sacos).
	 * ⛑ 17/10/2026 (a frente 1C): o nível é o do terreno (a até DESNIVEL_DO_ACAMPAMENTO do asfalto), o chão do desenho a até
	 * VARIACAO_DO_ACAMPAMENTO dele, e o acampamento em 80% ou mais dos bloqueios das entradas (o plano da variação, §5.1; antes 86%).
	 */
	@Test
	void oAcampamentoFicaAtrasDosSacosForaDaPista() {
		int entradas = 0;
		int comAcampamento = 0;
		int dasBases = 0;
		int dasBasesCom = 0;
		int duas = 0;
		int acima = 0;
		int abaixo = 0;
		int comRampa = 0;
		Map<String, Integer> recusas = new TreeMap<>();
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				BloqueiosMilitares bm = w.mundo.bloqueios(m);
				bm.recusas().forEach((k, v) -> {
					if (k.startsWith("acampamento")) {
						recusas.merge(k, v, Integer::sum);
					}
				});
				for (BloqueiosMilitares.Bloqueio b : bm.lista()) {
					entradas++;
					comRampa += b.rampa().isEmpty() ? 0 : 1;
					for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
						comAcampamento++;
						duas += a.obra().lu() == Acampamento.COM_DUAS + 2 * BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO
								|| a.obra().lv() == Acampamento.COM_DUAS + 2 * BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO ? 1 : 0;
						acima += a.y0() > b.y() ? 1 : 0;
						abaixo += a.y0() < b.y() ? 1 : 0;
						conferirAcampamento(a, b.y(), (x, z) -> BloqueiosMilitares.chaoDepoisDaRodovia(b.t(), x, z, w.mundo.leitura()));
						int[] r = a.retangulo();
						for (int x = r[0]; x <= r[2]; x++) {
							for (int z = r[1]; z <= r[3]; z++) {
								Povoados.Posicao pos = Povoados.posicao(b.t(), x + 0.5, z + 0.5);
								int[] uv = a.local(x, z);
								double minimo = noDesenho(a, uv) ? BloqueiosMilitares.BEIRA_DO_ACAMPAMENTO - 0.5 : BloqueiosMilitares.ANEL_LONGE_DA_VIA;
								assertTrue(pos == null || Math.abs(pos.lado()) >= minimo - 1e-9, () -> "o acampamento em cima da pista: " + pos.lado());
								for (Povoado o : w.rodovias.povoados().nosPerto(x, z, 1)) {
									assertTrue(o.distancia(x, z) > o.raio() + 25, "o acampamento dentro de uma cidade");
								}
								for (int[] q : w.mundo.leitura().postos(b.t())) {
									assertTrue(Industrias.distancia(q[0], q[1], q[2], q[3], x + 0.5, z + 0.5) >= 3, "o acampamento num posto");
								}
							}
						}
					}
				}
			}
			for (PlantaDaBase p : w.plantas()) {
				if (p.bloqueio() == null) {
					continue;
				}
				dasBases++;
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : p.bloqueio().acampamentos()) {
					dasBasesCom++;
					conferirAcampamento(a, p.bloqueio().y(), (x, z) -> p.alvo(x, z, w.mundo.leitura().chao(x, z)));
					int[] r = a.retangulo();
					for (int x = r[0]; x <= r[2]; x++) {
						for (int z = r[1]; z <= r[3]; z++) {
							assertFalse(p.sitio().noNucleo(x, z), "o acampamento do acesso dentro do núcleo");
							double minimo = noDesenho(a, a.local(x, z)) ? BloqueiosMilitares.BEIRA_DO_ACAMPAMENTO - 1 : BloqueiosMilitares.ANEL_LONGE_DA_VIA;
							assertTrue(p.distanciaAoAcesso(x + 0.5, z + 0.5) >= minimo - 1e-9, "o acampamento no acesso");
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o acampamento: %d de %d bloqueios das entradas (%.0f%%; %d com duas barracas; %d acima do asfalto, %d com a"
				+ " rampa; %d abaixo), %d de %d nos acessos das bases; as recusas %s%n", comAcampamento, entradas, 100.0 * comAcampamento / entradas, duas, acima,
				comRampa, abaixo, dasBasesCom, dasBases, recusas);
		assertTrue(comAcampamento >= 0.8 * entradas, "o acampamento em menos de 80% dos bloqueios das entradas");
		assertTrue(dasBasesCom > dasBases / 3, "poucos acampamentos nos acessos");
	}

	/** A célula local (u, v) é do desenho (não do anel do talude)? */
	static boolean noDesenho(com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a, int[] uv) {
		return BloqueiosMilitares.noAnel(uv[0], uv[1], a.obra().lu(), a.obra().lv(), BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO) == 0;
	}

	private static void conferirAcampamento(com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a, int nivel, java.util.function.IntBinaryOperator chao) {
		assertTrue(Math.abs(a.y0() - nivel) <= BloqueiosMilitares.DESNIVEL_DO_ACAMPAMENTO, "o nível do acampamento longe do asfalto");
		assertEquals(0, PlantaDaBaseTest.soltas(a.obra()), "o acampamento com blocos voando");
		java.util.Set<Material> vistos = java.util.EnumSet.noneOf(Material.class);
		for (int u = 0; u < a.obra().lu(); u++) {
			for (int v = 0; v < a.obra().lv(); v++) {
				short[] c = a.obra().coluna(u, v);
				if (c == null) {
					continue;
				}
				assertTrue(noDesenho(a, new int[] {u, v}), "uma célula do acampamento no anel do talude");
				for (int i = 0; i < c.length; i += 2) {
					vistos.add(com.devilsden.ruinas.industria.Obra.material(c[i + 1]));
				}
			}
		}
		// desde a frente 2B da decoração parte 3 (30/10/2026): a rede, os miúdos (os coturnos, o equipamento, o rádio, os cunhetes), o gerador e o
		// nó dos fios do cabo dele
		java.util.Set<Material> doAcampamento = java.util.EnumSet.of(Material.LONA, Material.VARA, Material.CATRE, Material.MESA_DOBRAVEL,
				Material.GALOES, Material.CAIXA_MILITAR, Material.VARAL, Material.LIXO_DE_ACAMPAMENTO, Material.SACOS_DE_AREIA, Material.REDE,
				Material.COTURNOS, Material.EQUIPAMENTO, Material.RADIO_DE_CAMPANHA, Material.CUNHETES, Material.GERADOR, Material.NO_DOS_FIOS,
				// a frente 4R (10/11/2026): a cadeira de campanha na mesa e no ninho
				Material.CADEIRA_DE_CAMPANHA);
		assertTrue(doAcampamento.containsAll(vistos), "o acampamento com outro material: " + vistos);
		assertTrue(vistos.contains(Material.LONA) && vistos.contains(Material.SACOS_DE_AREIA), "sem a barraca ou sem o ninho: " + vistos);
		int[] r = a.retangulo();
		for (int x = r[0]; x <= r[2]; x++) {
			for (int z = r[1]; z <= r[3]; z++) {
				if (noDesenho(a, a.local(x, z))) {
					assertTrue(Math.abs(chao.applyAsInt(x, z) - a.y0()) <= BloqueiosMilitares.VARIACAO_DO_ACAMPAMENTO, "o chão do acampamento torto");
				}
			}
		}
	}

	/** Todo acampamento dos mundos 11 e 22 com o bloqueio dele e o chão da conta das colunas (o da rodovia, ou o da planta da base). */
	record ComOChao(BloqueiosMilitares.Bloqueio b, com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a, java.util.function.IntBinaryOperator chao) {
	}

	static List<ComOChao> todosOsAcampamentos() {
		List<ComOChao> l = new ArrayList<>();
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
						l.add(new ComOChao(b, a, (x, z) -> BloqueiosMilitares.chaoDepoisDaRodovia(b.t(), x, z, w.mundo.leitura())));
					}
				}
				PlantaDaBase p = w.mundo.planta(m);
				if (p != null && p.bloqueio() != null) {
					for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : p.bloqueio().acampamentos()) {
						l.add(new ComOChao(p.bloqueio(), a, (x, z) -> p.alvo(x, z, w.mundo.leitura().chao(x, z))));
					}
				}
			}
		}
		return l;
	}

	/**
	 * O chão de cada coluna em volta do acampamento depois do chunk, pela conta (o ObrasDaBase.acampamento e o rampa): no desenho, o nível;
	 * no anel, o chão preso a d do nível; na rampa, o y dela; fora, o chão da conta. 'velho': a regra de antes (o desenho no nível do
	 * ASFALTO, com o chão a até ObrasDaBase.APLAINA aplainado, sem anel nem rampa), para a prova.
	 */
	static int depois(ComOChao c, int x, int z, boolean velho, Map<Long, Integer> rampa) {
		int cru = c.chao().applyAsInt(x, z);
		int[] r = c.a().retangulo();
		if (x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) {
			int[] uv = c.a().local(x, z);
			int d = BloqueiosMilitares.noAnel(uv[0], uv[1], c.a().obra().lu(), c.a().obra().lv(), BloqueiosMilitares.TALUDE_DO_ACAMPAMENTO);
			if (velho) {
				return d == 0 && Math.abs(cru - c.b().y()) <= ObrasDaBase.APLAINA ? c.b().y() : cru;
			}
			int y = c.a().y0();
			return d == 0 ? (Math.abs(cru - y) <= ObrasDaBase.APLAINA ? y : cru) : Math.max(y - d, Math.min(y + d, cru));
		}
		Integer y = velho ? null : rampa.get(BloqueiosMilitares.chave(x, z));
		return y != null ? y : cru;
	}

	/**
	 * ⛑ 17/10/2026 (a frente 1C; o dono: "a tenda aparece literalmente enfincada dentro dos blocos de areia"; as fotos de 16/10/2026: o
	 * acampamento num buraco de paredes retas de ~3 blocos, na rodovia num corte): NENHUMA PAREDE NA BEIRA do acampamento. Em todo
	 * acampamento dos mundos 11 e 22 (os das entradas e os dos acessos das bases), o chão depois do chunk (a conta: o desenho no nível, o
	 * anel de 1 para 1, a rampa) não tem degrau de 2 ou mais entre duas colunas vizinhas que o acampamento mexeu, a não ser o que o chão
	 * de antes já tinha. A prova: a regra de antes (o desenho no nível do asfalto) deixa paredes de 2 ou mais em vários deles.
	 */
	@Test
	void aBeiraDoAcampamentoDesceEmTalude() {
		int acampamentos = 0;
		int paredes = 0;
		int paredesDeAntes = 0;
		int comParedeDeAntes = 0;
		int mexidas = 0;
		int maiorDeAntes = 0;
		for (ComOChao c : todosOsAcampamentos()) {
			acampamentos++;
			Map<Long, Integer> rampa = new java.util.HashMap<>();
			for (int[] q : c.b().rampa()) {
				rampa.put(BloqueiosMilitares.chave(q[0], q[1]), q[2]);
			}
			int[] r = c.a().retangulo();
			int antes = 0;
			for (int x = r[0] - 2; x <= r[2] + 2; x++) {
				for (int z = r[1] - 2; z <= r[3] + 2; z++) {
					for (int[] dd : new int[][] {{1, 0}, {0, 1}}) {
						int x2 = x + dd[0];
						int z2 = z + dd[1];
						int cru1 = c.chao().applyAsInt(x, z);
						int cru2 = c.chao().applyAsInt(x2, z2);
						int natural = Math.abs(cru1 - cru2);
						int a1 = depois(c, x, z, false, rampa);
						int a2 = depois(c, x2, z2, false, rampa);
						boolean mexeu = a1 != cru1 || a2 != cru2 || dentro(r, x, z) || dentro(r, x2, z2);
						mexidas += a1 != cru1 ? 1 : 0;
						if (mexeu && Math.abs(a1 - a2) >= 2 && Math.abs(a1 - a2) > natural) {
							paredes++;
							System.out.printf(Locale.ROOT, "[achado] a parede de %d na beira do acampamento %s (%s) em %d,%d-%d,%d%n", Math.abs(a1 - a2),
									java.util.Arrays.toString(r), c.b().onde(), x, z, x2, z2);
						}
						int v1 = depois(c, x, z, true, rampa);
						int v2 = depois(c, x2, z2, true, rampa);
						if (Math.abs(v1 - v2) >= 2 && Math.abs(v1 - v2) > natural) {
							antes++;
							maiorDeAntes = Math.max(maiorDeAntes, Math.abs(v1 - v2));
						}
					}
				}
			}
			paredesDeAntes += antes;
			comParedeDeAntes += antes > 0 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a beira de %d acampamentos: %d paredes de 2 ou mais (%d colunas mexidas pelo anel e pela rampa); a prova,"
				+ " a regra de antes no mesmo lugar: %d paredes em %d acampamentos (a maior de %d)%n", acampamentos, paredes, mexidas, paredesDeAntes,
				comParedeDeAntes, maiorDeAntes);
		assertTrue(acampamentos > 50);
		assertEquals(0, paredes, "parede na beira do acampamento");
		assertTrue(comParedeDeAntes > 0, "a prova: a regra de antes não deixou parede nenhuma");
	}

	private static boolean dentro(int[] r, int x, int z) {
		return x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3];
	}

	/**
	 * ⛑ 17/10/2026 (a frente 1C): A RAMPA da pista até o acampamento mais alto que o asfalto: só nele; cada coluna dela a até 1 do chão
	 * da conta (o caminho alisado, não a vala), o degrau de 1 no máximo entre duas colunas dela, nenhuma numa peça do bloqueio; e ela sai em
	 * 2/3 ou mais deles (sem ela, a frente do acampamento já fica a até 1 e 2 dele: o talude da via é o caminho; a ponta de quem sai
	 * deslocada para o meio do bloqueio cai na parede dos sacos).
	 */
	@Test
	void aRampaSobeDaPistaAteOAcampamento() {
		int acima = 0;
		int comRampa = 0;
		int colunas = 0;
		for (ComOChao c : todosOsAcampamentos()) {
			if (c.a().y0() <= c.b().y()) {
				assertTrue(c.b().rampa().isEmpty(), "a rampa sem o acampamento acima da via");
				continue;
			}
			acima++;
			if (c.b().rampa().isEmpty()) {
				continue;
			}
			comRampa++;
			java.util.Set<Long> pecas = new java.util.HashSet<>();
			for (BloqueiosMilitares.Peca p : c.b().pecas()) {
				pecas.add(BloqueiosMilitares.chave(p.x(), p.z()));
			}
			Map<Long, Integer> rampa = new java.util.HashMap<>();
			for (int[] q : c.b().rampa()) {
				colunas++;
				assertTrue(Math.abs(q[2] - c.chao().applyAsInt(q[0], q[1])) <= 1, "a rampa cavando ou aterrando mais de 1");
				assertFalse(pecas.contains(BloqueiosMilitares.chave(q[0], q[1])), "a rampa numa peça do bloqueio");
				rampa.put(BloqueiosMilitares.chave(q[0], q[1]), q[2]);
			}
			for (int[] q : c.b().rampa()) {
				for (int[] dd : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					Integer y = rampa.get(BloqueiosMilitares.chave(q[0] + dd[0], q[1] + dd[1]));
					assertTrue(y == null || Math.abs(y - q[2]) <= 1, "o degrau de mais de 1 na rampa");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a rampa: %d dos %d acampamentos acima da via (%d colunas)%n", comRampa, acima, colunas);
		assertTrue(acima > 0 && comRampa >= acima * 2 / 3, "poucos acampamentos acima da via com a rampa");
	}

	/**
	 * ⛑ 17/10/2026 (a frente 1C; a foto do dono: os sacos de areia do acostamento em escada): OS SACOS DOS NINHOS NUM NÍVEL SÓ. Em todo
	 * bloqueio dos mundos 11 e 22, todo saco de areia das peças fica no nível do acostamento no meio do bloqueio (o y dele) e com a altura
	 * da parede (o topo de todos igual), o chão da conta da coluna a até PILHA_DO_NINHO dele (o nicho e o calço do chunk), e nenhum saco
	 * sozinho (sem outro nas 8 colunas em volta). A prova: a regra de antes (cada saco no chão da própria coluna) deixa o topo da mesma
	 * parede em alturas diferentes (a escada) em vários bloqueios.
	 */
	@Test
	void osSacosDosNinhosFicamNumNivelSo() {
		int bloqueios = 0;
		int sacos = 0;
		int[] nicho = new int[2 * BloqueiosMilitares.PILHA_DO_NINHO + 1];
		int emEscadaAntes = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			List<Object[]> todos = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					todos.add(new Object[] {b, (java.util.function.IntBinaryOperator) (x, z) -> BloqueiosMilitares.chaoDepoisDaRodovia(b.t(), x, z,
							w.mundo.leitura())});
				}
				PlantaDaBase p = w.mundo.planta(m);
				if (p != null && p.bloqueio() != null) {
					todos.add(new Object[] {p.bloqueio(), (java.util.function.IntBinaryOperator) (x, z) -> p.alvo(x, z, w.mundo.leitura().chao(x, z))});
				}
			}
			for (Object[] o : todos) {
				BloqueiosMilitares.Bloqueio b = (BloqueiosMilitares.Bloqueio) o[0];
				java.util.function.IntBinaryOperator chao = (java.util.function.IntBinaryOperator) o[1];
				bloqueios++;
				java.util.Set<Long> colunas = new java.util.HashSet<>();
				java.util.Set<Integer> toposDeAntes = new java.util.HashSet<>();
				for (BloqueiosMilitares.Peca p : b.pecas()) {
					if (p.m() == Material.SACOS_DE_AREIA) {
						colunas.add(BloqueiosMilitares.chave(p.x(), p.z()));
					}
				}
				for (BloqueiosMilitares.Peca p : b.pecas()) {
					if (p.m() != Material.SACOS_DE_AREIA) {
						assertEquals(BloqueiosMilitares.NO_CHAO, p.nivel(), "a peça fora do chão firme: " + p);
						continue;
					}
					sacos++;
					assertEquals(b.y(), p.nivel(), "o saco fora do nível da parede");
					assertEquals(BloqueiosMilitares.PILHA_DO_NINHO, p.pilha(), "o saco com outra altura");
					int dif = chao.applyAsInt(p.x(), p.z()) - p.nivel();
					assertTrue(Math.abs(dif) <= BloqueiosMilitares.PILHA_DO_NINHO, "o saco voando ou enterrado: " + dif);
					nicho[dif + BloqueiosMilitares.PILHA_DO_NINHO]++;
					boolean encostado = false;
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							encostado |= (dx != 0 || dz != 0) && colunas.contains(BloqueiosMilitares.chave(p.x() + dx, p.z() + dz));
						}
					}
					assertTrue(encostado, "o saco sozinho");
					toposDeAntes.add(chao.applyAsInt(p.x(), p.z()) + p.pilha());
				}
				emEscadaAntes += toposDeAntes.size() > 2 ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os sacos dos ninhos de %d bloqueios: %d sacos (antes 2870, com as pontas de 1); o chão da conta menos o nível"
				+ " (de -%d a +%d: o calço e o nicho): %s; a prova, a regra de antes: %d bloqueios com o topo dos sacos em 3 alturas ou mais%n", bloqueios, sacos,
				BloqueiosMilitares.PILHA_DO_NINHO, BloqueiosMilitares.PILHA_DO_NINHO, java.util.Arrays.toString(nicho), emEscadaAntes);
		assertTrue(sacos > 1500, "poucos sacos sobraram");
		assertTrue(emEscadaAntes > 0, "a prova: a regra de antes não deixou escada nenhuma");
	}

	/**
	 * ⛑ 17/10/2026 (a frente 1C; "a tenda aparece literalmente enfincada dentro dos blocos de areia"): DENTRO DO ACAMPAMENTO, nenhuma célula
	 * de lona, vara, catre ou mesa na coluna de um saco do ninho (nem em cima dele), e a barraca a pelo menos 1 do ninho (nenhuma dessas
	 * células nas 8 colunas em volta de um saco). Nos acampamentos dos bloqueios dos mundos 11 e 22, nos de dentro das bases (os desenhos
	 * dos mundos e 60 de cada porte) e no desenho sozinho (as duas barracas e a uma, os dois lados de chegada, 200 sementes). A prova: uma
	 * lona posta encostada num saco é achada.
	 */
	@Test
	void nenhumaBarracaEncostaNoNinho() {
		int acampamentos = 0;
		for (ComOChao c : todosOsAcampamentos()) {
			acampamentos++;
			assertEquals(0, encostadas(c.a().obra(), 0, 0, c.a().obra().lu() - 1, c.a().obra().lv() - 1), "a barraca encostada no ninho");
		}
		for (Bases.Porte porte : Bases.Porte.values()) {
			for (int k = 0; k < 60; k++) {
				DesenhosDaBase.Desenho d = DesenhosDaBase.desenhar(porte, porte.largura, porte.comprimento, porte.largura / 2 + (k % 3) - 1,
						7000L * (porte.ordinal() + 1) + k, k % 2 == 0 ? 0.3 : 0.9);
				for (DesenhosDaBase.Parte q : d.partes()) {
					if (q.nome().equals("acampamento")) {
						acampamentos++;
						assertEquals(0, encostadas(d.obra(), q.u0(), q.v0(), q.u1(), q.v1()), porte + " " + k + ": a barraca encostada no ninho");
					}
				}
			}
		}
		for (int k = 0; k < 200; k++) {
			int barracas = 1 + k % 2;
			int lu = barracas == 2 ? Acampamento.COM_DUAS : Acampamento.COM_UMA;
			com.devilsden.ruinas.industria.Obra o = new com.devilsden.ruinas.industria.Obra(lu, Acampamento.ALTURA, Acampamento.FUNDO, k);
			Acampamento.desenhar(o, 0, 0, lu, Acampamento.FUNDO, barracas, k % 4 < 2, k % 3 == 0 ? 1 : 0, (k % 10) / 10.0, k % 5 != 0,
					new java.util.SplittableRandom(k));
			o.suporte();
			acampamentos++;
			assertEquals(0, encostadas(o.compactar(), 0, 0, lu - 1, Acampamento.FUNDO - 1), "o desenho " + k + ": a barraca encostada no ninho");
		}
		com.devilsden.ruinas.industria.Obra prova = new com.devilsden.ruinas.industria.Obra(6, 4, 6, 1);
		prova.por(2, 1, 2, Material.SACOS_DE_AREIA);
		prova.por(3, 1, 3, Material.LONA);
		assertEquals(1, encostadas(prova.compactar(), 0, 0, 5, 5), "a prova: a lona encostada no saco não foi achada");
		System.out.printf(Locale.ROOT, "[medida] %d acampamentos sem a barraca no ninho (os dos bloqueios, os das bases e o desenho sozinho)%n", acampamentos);
	}

	/** As células de lona, vara, catre e mesa a menos de 2 colunas (Chebyshev) de um saco de areia, no retângulo [u0, u1] × [v0, v1] da obra. */
	static int encostadas(com.devilsden.ruinas.industria.Obra.Pronta o, int u0, int v0, int u1, int v1) {
		java.util.Set<Long> sacos = new java.util.HashSet<>();
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				short[] c = o.coluna(u, v);
				for (int i = 0; c != null && i < c.length; i += 2) {
					if (com.devilsden.ruinas.industria.Obra.material(c[i + 1]) == Material.SACOS_DE_AREIA) {
						sacos.add(BloqueiosMilitares.chave(u, v));
					}
				}
			}
		}
		int n = 0;
		for (int u = u0; u <= u1; u++) {
			for (int v = v0; v <= v1; v++) {
				short[] c = o.coluna(u, v);
				for (int i = 0; c != null && i < c.length; i += 2) {
					Material m = com.devilsden.ruinas.industria.Obra.material(c[i + 1]);
					if (m != Material.LONA && m != Material.VARA && m != Material.CATRE && m != Material.MESA_DOBRAVEL) {
						continue;
					}
					// a vara da rede do ninho (a frente 2B, 30/10/2026) fica em cima do saco de propósito: não é a da barraca
					if (m == Material.VARA && sacos.contains(BloqueiosMilitares.chave(u, v))) {
						continue;
					}
					boolean perto = false;
					for (int du = -1; du <= 1; du++) {
						for (int dv = -1; dv <= 1; dv++) {
							perto |= sacos.contains(BloqueiosMilitares.chave(u + du, v + dv));
						}
					}
					n += perto ? 1 : 0;
				}
			}
		}
		return n;
	}

	// ================================================================== a atualização de variação, frente 1C (17/10/2026)
	/**
	 * A DIGITAL DOS BLOQUEIOS MILITARES SEM O ACAMPAMENTO E SEM OS SACOS DOS NINHOS (o plano da variação, §10, a crítica ponto 5): de todo
	 * bloqueio dos mundos 11 e 22 (os das entradas e os dos acessos das bases), o lugar (a cidade, o trecho, a estação, o meio; o y só nas
	 * entradas: o do acesso da base é a altura do acesso, que o conserto do double muda de propósito), as peças menos os sacos de areia dos
	 * ninhos dos acostamentos, os veículos (o tipo, o grau, a semente, a fila civil, o lugar e o giro; o chão do acesso da base fica fora
	 * pelo mesmo motivo) e as reservas da Frota. Tirada no main em bbb0562 ANTES da frente 1C: o acampamento e os sacos mudam de propósito
	 * (os itens 1 e 2), o resto não.
	 */
	static final long DIGITAL_DOS_BLOQUEIOS_DE_ANTES = 0xA5082F9B4550BC59L;
	/**
	 * Desde a frente 2B da decoração parte 3 (30/10/2026): as peças novas (os ouriços, a rede em cima da parede, os miúdos atrás dela, o
	 * gerador) e o bloqueio rompido (no máximo um por metrópole) mudam a digital de propósito; a prova (na regra de antes, a de antes exata;
	 * o que muda é só da frente) está no DigitaisMilitaresTest.
	 */
	static final long DIGITAL_DOS_BLOQUEIOS = 0x41788F012BC87DA5L;
	/**
	 * A DIGITAL DOS PRESÍDIOS DOS MUNDOS 11 E 22 (a assinatura de cada sítio, os acessos candidatos com eles): o presídio desvia a junção do
	 * acesso da caixa dos bloqueios militares (Presidios.ACESSO_LONGE_DO_BLOQUEIO), e a caixa tem o acampamento. Tirada no main em bbb0562
	 * ANTES da frente 1C: o acampamento mudou de lugar e de tamanho, e o presídio não pode mudar (a §10: os sítios de antes iguais, menos a
	 * junção do acesso das bases e dos distritos).
	 */
	static final long DIGITAL_DOS_PRESIDIOS = 0xF02EC1471E42E937L;

	@Test
	void osBloqueiosSemOAcampamentoESemOsSacosSaemIguais() {
		List<Object> bloqueios = new ArrayList<>();
		List<Object> presidios = new ArrayList<>();
		int n = 0;
		int sacos = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				for (BloqueiosMilitares.Bloqueio b : w.mundo.bloqueios(m).lista()) {
					bloqueios.add(retratoSemOAcampamento(b));
					n++;
					sacos += (int) b.pecas().stream().filter(p -> p.m() == Material.SACOS_DE_AREIA).count();
				}
				PlantaDaBase p = w.mundo.planta(m);
				if (p != null && p.bloqueio() != null) {
					bloqueios.add(retratoSemOAcampamento(p.bloqueio()));
					n++;
					sacos += (int) p.bloqueio().pecas().stream().filter(q -> q.m() == Material.SACOS_DE_AREIA).count();
				}
				com.devilsden.ruinas.presidio.Presidios.Sitio s = w.rodovias.presidios().presidios().sitio(m);
				presidios.add(m.semente() + " " + (s == null ? "-" : s.assinatura()));
			}
		}
		long hb = com.devilsden.ruinas.cidade.HashDeAntes.hash(bloqueios);
		long hp = com.devilsden.ruinas.cidade.HashDeAntes.hash(presidios);
		System.out.printf(Locale.ROOT, "[medida] os bloqueios militares de antes: %d bloqueios (%d sacos dos ninhos, fora da digital), a digital 0x%016XL"
				+ " (a de antes 0x%016XL); %d metrópoles, os presídios 0x%016XL (a de antes 0x%016XL)%n", n, sacos, hb, DIGITAL_DOS_BLOQUEIOS, presidios.size(), hp,
				DIGITAL_DOS_PRESIDIOS);
		assertTrue(n > 20);
		assertEquals(DIGITAL_DOS_BLOQUEIOS, hb, "os bloqueios militares mudaram fora do acampamento e dos sacos dos ninhos");
		assertEquals(DIGITAL_DOS_PRESIDIOS, hp, "os presídios mudaram");
	}

	/** O bloqueio sem o acampamento e sem os sacos de areia dos ninhos (a digital de antes). */
	static String retratoSemOAcampamento(BloqueiosMilitares.Bloqueio b) {
		StringBuilder s = new StringBuilder();
		s.append(b.onde()).append(' ').append(b.cidade().x()).append(',').append(b.cidade().z()).append(' ').append(b.t() == null ? "-" : b.t().semente())
				.append(' ').append(b.estacao()).append(' ').append(b.x()).append(',').append(b.z());
		if (b.t() != null) {
			s.append(" y").append(b.y());
		}
		for (BloqueiosMilitares.Peca p : b.pecas()) {
			if (p.m() != Material.SACOS_DE_AREIA) {
				s.append(" [").append(p.x()).append(',').append(p.z()).append(' ').append(p.m()).append(' ').append(p.rumo()).append(' ').append(p.pilha())
						.append(']');
			}
		}
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			s.append(" {").append(v.tipo()).append(' ').append(v.grau()).append(' ').append(v.semente()).append(' ').append(v.civil()).append(' ')
					.append(v.s()).append(' ').append(v.lado()).append(' ').append(v.sentido()).append(' ').append(v.giro()).append(' ').append(v.x())
					.append(' ').append(v.z()).append(' ').append(v.rumo()).append('}');
		}
		for (double[] r : b.reservas()) {
			s.append(' ').append(java.util.Arrays.toString(r));
		}
		return s.toString();
	}

	/**
	 * O p90 da conta quente medido em 17/10/2026 (16,6 ms; com a mediana 2,3 e o maior 24,9; a trava do teste é 10 vezes isto).
	 */
	static final double LIMITE_QUENTE_P90 = 17;

	/**
	 * O CUSTO dos bloqueios de uma metrópole, a conta fria (17/10/2026, a frente 1C: o acampamento novo procura mais lugares e lê o chão de
	 * cada coluna do desenho, com o talude da rodovia): num mundo novo, o tempo de BasesDoMundo.bloqueios de cada metrópole. Só impresso
	 * (nenhum teste novo afirma tempo, o plano da variação 2.3); reprova só acima de 10 vezes o medido em 17/10/2026 (LIMITE_QUENTE_P90).
	 * ⛑ 17/10/2026 (a revisão da 1C): no JOGO o que pesa são as MEDIDAS DO CHÃO CRU (cada ler.chao é um Greide.chaoEm, ~2 ms; no teste o relevo
	 * de mentira é de graça): a conta de cada metrópole dos mundos 11 e 22 de novo, com a leitura que conta (Contando), só impressa.
	 */
	@Test
	void oCustoDosBloqueiosDeUmaMetropole() {
		MundoDaBase w = MundoDaBase.novo(SAIS[0]);
		List<Double> ms = new ArrayList<>();
		int bloqueios = 0;
		for (Povoado m : w.metropoles) {
			long t0 = System.nanoTime();
			bloqueios += w.mundo.bloqueios(m).lista().size();
			ms.add((System.nanoTime() - t0) / 1e6);
		}
		Collections.sort(ms);
		double soma = ms.stream().mapToDouble(Double::doubleValue).sum();
		// a conta de novo, com o mundo já quente (o greide, o desgaste, a sinalização e os sítios prontos): o que é dos bloqueios e do acampamento
		BasesDoMundo outro = BasesDoMundo.criar(w.rodovias);
		List<Double> quente = new ArrayList<>();
		for (Povoado m : w.metropoles) {
			long t0 = System.nanoTime();
			outro.bloqueios(m);
			quente.add((System.nanoTime() - t0) / 1e6);
		}
		Collections.sort(quente);
		double somaQuente = quente.stream().mapToDouble(Double::doubleValue).sum();
		System.out.printf(Locale.ROOT, "[medida] o custo dos bloqueios de %d metrópoles (%d bloqueios, com o acampamento): a conta fria, a mediana %.2f ms, p90"
				+ " %.2f, o maior %.2f, o total %.0f ms; com o mundo quente (só os bloqueios e o acampamento), a mediana %.2f ms, p90 %.2f, o maior %.2f, o"
				+ " total %.0f ms%n", ms.size(), bloqueios, ms.get(ms.size() / 2), ms.get(ms.size() * 9 / 10), ms.get(ms.size() - 1), soma,
				quente.get(quente.size() / 2), quente.get(quente.size() * 9 / 10), quente.get(quente.size() - 1), somaQuente);
		assertTrue(quente.get(quente.size() * 9 / 10) < 10 * LIMITE_QUENTE_P90, "o p90 quente passou de 10 vezes o medido");
		// as medidas do chão cru (a revisão da 1C): a conta dos bloqueios de cada metrópole dos dois mundos, com o resto já pronto
		List<Long> porMetropole = new ArrayList<>();
		List<Long> comBloqueio = new ArrayList<>();
		long medidas = 0;
		int nos = 0;
		for (long sal : SAIS) {
			MundoDaBase m2 = MundoDaBase.de(sal);
			for (Povoado m : m2.metropoles) {
				m2.mundo.bloqueios(m);
			}
			for (Povoado m : m2.metropoles) {
				Contando c = new Contando(m2.mundo.leitura());
				int n = BloqueiosMilitares.daMetropole(m, m2.rodovias.povoados(), c).lista().size();
				nos += n;
				medidas += c.chao;
				porMetropole.add(c.chao);
				if (n > 0) {
					comBloqueio.add(c.chao);
				}
			}
		}
		Collections.sort(porMetropole);
		Collections.sort(comBloqueio);
		System.out.printf(Locale.ROOT, "[medida] o chão cru dos bloqueios (no jogo, ~2 ms cada medida): %d medidas em %d metrópoles (%d bloqueios); por"
				+ " metrópole a mediana %d, p90 %d, a maior %d; nas com bloqueio a mediana %d, p90 %d, a maior %d (~%.1f s no jogo); %.0f por bloqueio%n", medidas,
				porMetropole.size(), nos, porMetropole.get(porMetropole.size() / 2), porMetropole.get(porMetropole.size() * 9 / 10),
				porMetropole.get(porMetropole.size() - 1), comBloqueio.get(comBloqueio.size() / 2), comBloqueio.get(comBloqueio.size() * 9 / 10),
				comBloqueio.get(comBloqueio.size() - 1), comBloqueio.get(comBloqueio.size() - 1) * 0.002, (double) medidas / Math.max(1, nos));
	}

	/** A leitura que conta as medidas do chão cru (a revisão da 1C, 17/10/2026: no jogo, cada ler.chao é um Greide.chaoEm, ~2 ms). */
	static final class Contando implements BloqueiosMilitares.Leitura {
		final BloqueiosMilitares.Leitura ler;
		long chao;

		Contando(BloqueiosMilitares.Leitura ler) {
			this.ler = ler;
		}

		@Override
		public List<com.devilsden.ruinas.povoado.Povoados.Trecho> rodoviasPerto(int x0, int z0, int x1, int z1, double folga) {
			return this.ler.rodoviasPerto(x0, z0, x1, z1, folga);
		}

		@Override
		public double altura(com.devilsden.ruinas.povoado.Povoados.Trecho t, double s) {
			return this.ler.altura(t, s);
		}

		@Override
		public int chao(int x, int z) {
			this.chao++;
			return this.ler.chao(x, z);
		}

		@Override
		public boolean destruido(com.devilsden.ruinas.povoado.Povoados.Trecho t, double s) {
			return this.ler.destruido(t, s);
		}

		@Override
		public List<int[]> postos(com.devilsden.ruinas.povoado.Povoados.Trecho t) {
			return this.ler.postos(t);
		}

		@Override
		public List<double[]> reservasDaSinalizacao(com.devilsden.ruinas.povoado.Povoados.Trecho t) {
			return this.ler.reservasDaSinalizacao(t);
		}

		@Override
		public List<int[]> evitar(int x0, int z0, int x1, int z1, double folga) {
			return this.ler.evitar(x0, z0, x1, z1, folga);
		}

		@Override
		public boolean trilhoPerto(double x, double z, double folga) {
			return this.ler.trilhoPerto(x, z, folga);
		}

		@Override
		public List<Povoado> cidadesPerto(double x, double z) {
			return this.ler.cidadesPerto(x, z);
		}
	}

	@Test
	void oMesmoPlanoEmQualquerOrdem() {
		MundoDaBase w = MundoDaBase.novo(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles);
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			deTras.put(m.semente(), retrato(w.mundo.bloqueios(m)));
		}
		MundoDaBase u = MundoDaBase.de(SAIS[0]);
		Map<Long, String> daFrente = new TreeMap<>();
		for (Povoado m : u.metropoles) {
			daFrente.put(m.semente(), retrato(u.mundo.bloqueios(m)));
		}
		assertEquals(daFrente, deTras);
	}

	private static String retrato(BloqueiosMilitares b) {
		StringBuilder s = new StringBuilder();
		for (BloqueiosMilitares.Bloqueio x : b.lista()) {
			s.append(x.x()).append(',').append(x.z()).append(' ').append(x.pecas()).append(' ');
			for (BloqueiosMilitares.Veiculo v : x.veiculos()) {
				s.append(v.tipo()).append(v.s()).append(v.lado()).append(v.semente()).append(' ');
			}
			// o acampamento (a revisão, 16/10/2026): o lugar, o nível, a frente e as células
			for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : x.acampamentos()) {
				s.append(java.util.Arrays.toString(a.retangulo())).append(a.y0()).append(a.frente()).append(java.util.Arrays.deepHashCode(a.obra().colunas()))
						.append(' ');
			}
			// a rampa (17/10/2026)
			s.append(java.util.Arrays.deepToString(x.rampa().toArray())).append(' ');
		}
		return s.toString();
	}

	/**
	 * ⛑ 16/10/2026 (a revisão do acampamento): nenhum acampamento dos bloqueios (das entradas e dos acessos das bases) encosta num prédio
	 * do mundo (as ruínas soltas, as vilas, os postos e os prédios da beira das rodovias: o Rodovias.plantasPerto), com 1 de folga: o
	 * acampamento aplaina o chão e limpa o que está em cima (a ruína ficava cortada ao meio, com a barraca dentro).
	 */
	@Test
	void oAcampamentoNaoEncostaEmPredio() {
		int acampamentos = 0;
		int encostados = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			List<BloqueiosMilitares.Bloqueio> todos = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				todos.addAll(w.mundo.bloqueios(m).lista());
			}
			for (PlantaDaBase p : w.plantas()) {
				if (p.bloqueio() != null) {
					todos.add(p.bloqueio());
				}
			}
			for (BloqueiosMilitares.Bloqueio b : todos) {
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
					acampamentos++;
					int[] r = a.retangulo();
					for (com.devilsden.ruinas.cidade.Planta pl : w.rodovias.plantasPerto(r[0], r[1], r[2], r[3])) {
						for (com.devilsden.ruinas.cidade.Predio pr : pl.predios()) {
							if (pr.encosta(r[0], r[1], r[2], r[3], 1)) {
								encostados++;
								System.out.printf(Locale.ROOT, "[achado] o acampamento %s do bloqueio (%s) %d,%d encosta no prédio %s %d,%d-%d,%d%n",
										java.util.Arrays.toString(r), b.onde(), b.x(), b.z(), pr.tipo(), pr.x0(), pr.z0(), pr.x1(), pr.z1());
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acampamentos, %d encostando num prédio%n", acampamentos, encostados);
		assertTrue(acampamentos > 20);
		assertEquals(0, encostados, "acampamento encostando num prédio");
	}

	/**
	 * ⛑ 16/10/2026 (a revisão do acampamento): TODO CHUNK que tem uma coluna do acampamento acha o bloqueio dele (o
	 * BasesDoMundo.bloqueiosPerto que o ObrasDaBase.pecas pergunta), o das entradas e o dos acessos das bases. O acampamento do acesso vai
	 * a até ~26 do eixo da estrada da base, e o alcance da planta só a 11: o chunk de fora do alcance não achava a planta, e a parte de
	 * lá do acampamento não nascia (a barraca cortada na divisa do chunk).
	 */
	@Test
	void todoChunkDoAcampamentoAchaOBloqueio() {
		int acampamentos = 0;
		int chunks = 0;
		int perdidos = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			List<BloqueiosMilitares.Bloqueio> todos = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				todos.addAll(w.mundo.bloqueios(m).lista());
			}
			for (PlantaDaBase p : w.plantas()) {
				if (p.bloqueio() != null) {
					todos.add(p.bloqueio());
				}
			}
			for (BloqueiosMilitares.Bloqueio b : todos) {
				for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a : b.acampamentos()) {
					acampamentos++;
					int[] r = a.retangulo();
					for (int cx = Math.floorDiv(r[0], 16); cx <= Math.floorDiv(r[2], 16); cx++) {
						for (int cz = Math.floorDiv(r[1], 16); cz <= Math.floorDiv(r[3], 16); cz++) {
							chunks++;
							boolean achou = false;
							for (BloqueiosMilitares.Bloqueio q : w.mundo.bloqueiosPerto(cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15, 0)) {
								for (com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada a2 : q.acampamentos()) {
									achou |= java.util.Arrays.equals(a2.retangulo(), r) && a2.y0() == a.y0();
								}
							}
							if (!achou) {
								perdidos++;
								System.out.printf(Locale.ROOT, "[achado] o chunk %d,%d não acha o bloqueio (%s) %d,%d do acampamento %s%n", cx, cz, b.onde(), b.x(),
										b.z(), java.util.Arrays.toString(r));
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acampamentos em %d chunks: %d chunks sem o bloqueio%n", acampamentos, chunks, perdidos);
		assertTrue(acampamentos > 20);
		assertEquals(0, perdidos, "chunk do acampamento sem o bloqueio");
	}
}
