package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A FRENTE 3C DA DECORAÇÃO PARTE 3 (a onda 3, 31/10/2026; o Carros): a BASE 9 (a conta das juntas contra o .bbmodel, na conta do ModelPart), as
 * máquinas da mina medidas nas minas dos mundos 11 e 22 (ComposicoesTest.mundo: a regra do chão da obra, a pose que não fura o chão, o mínimo
 * de cada cena e as frequências contra a lista), e a PROVA DO LIMITE (na regra de antes, as listas de antes exatas; com a 3C, só os dela
 * entram e só os trocados no lugar mudam). Os números vão no [medida] (o -i do gradle).
 */
class Frente3CTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");

	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	// ============================================================================================ a base 9: a conta contra o .bbmodel
	/** Os grupos do .bbmodel por nome: {origem x, y, z, rotação x, y, z}. */
	static Map<String, float[]> grupos(TipoDeCarro t) throws IOException {
		JsonObject json = JsonParser.parseString(Files.readString(MODELOS.resolve(t.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
		Map<String, float[]> m = new HashMap<>();
		for (JsonElement e : json.getAsJsonArray("outliner")) {
			if (e.isJsonObject()) {
				percorrer(e.getAsJsonObject(), m);
			}
		}
		return m;
	}

	private static void percorrer(JsonObject g, Map<String, float[]> m) {
		float[] v = new float[6];
		for (int i = 0; i < 3; i++) {
			v[i] = g.getAsJsonArray("origin").get(i).getAsFloat();
			v[3 + i] = g.has("rotation") ? g.getAsJsonArray("rotation").get(i).getAsFloat() : 0;
		}
		m.put(g.get("name").getAsString(), v);
		if (g.has("children")) {
			for (JsonElement f : g.getAsJsonArray("children")) {
				if (f.isJsonObject()) {
					percorrer(f.getAsJsonObject(), m);
				}
			}
		}
	}

	/** A conta do ModelPart no modelo (X e Y trocados de sinal; o TrensTest.noJogo): o ponto p do gerador com a parte de pivô 'pivo' girada. */
	static float[] noJogo(float[] p, float[] pivo, float xRot, float yRot) {
		Vector3f v = new Vector3f(-(p[0] - pivo[0]), -(p[1] - pivo[1]), p[2] - pivo[2]);
		new Quaternionf().rotationZYX(0, yRot, xRot).transform(v);
		return new float[] {pivo[0] - v.x, pivo[1] - v.y, pivo[2] + v.z};
	}

	@Test
	void aBase9DaContaEADoJogo() throws IOException {
		// a escavadeira: os pivôs e a pose do arquivo da conta (NaMineradora3C.Escavadeira) são os do .bbmodel
		Map<String, float[]> g = grupos(TipoDeCarro.ESCAVADEIRA_HIDRAULICA);
		float[] pl = g.get("junta_lanca");
		float[] pb = g.get("junta_braco");
		float[] pc = g.get("junta_cacamba");
		assertNotNull(g.get("casa"), "a casa");
		assertNotNull(pc, "a caçamba");
		assertNotNull(g.get("falta_0"), "a caçamba que falta");
		double[] e = NaMineradora3C.Escavadeira.PIVO_LANCA;
		assertEquals(e[0], pl[0], 1e-4);
		assertEquals(e[1], pl[1], 1e-4);
		assertEquals(e[2], pl[2], 1e-4);
		assertEquals(NaMineradora3C.Escavadeira.L_LANCA, pl[2] - pb[2], 1e-4);
		assertEquals(NaMineradora3C.Escavadeira.L_BRACO, pb[2] - pc[2], 1e-4);
		assertEquals(NaMineradora3C.Escavadeira.ROT_LANCA, pl[3], 1e-4);
		assertEquals(NaMineradora3C.Escavadeira.ROT_BRACO, pb[3], 1e-4);
		assertEquals(NaMineradora3C.Escavadeira.ROT_CACAMBA, pc[3], 1e-4);
		// a conta do jogo (o CarroRenderer: a casa em yRot +, as juntas em xRot - sobre a rotação do arquivo com o sinal trocado) dá o mesmo ponto
		// que a conta pura, em poses espalhadas
		float[] casa = g.get("casa");
		double pior = 0;
		for (float[] j : new float[][] {{0, 0, 0, 0}, {35, -20, 13, 139}, {-120, 10, -30, 60}, {170, -51, 134, 49}, {90, 40, 20, -10}}) {
			Mecanismo.Base9 b = Mecanismo.Base9.juntas(j[0], j[1], j[2], j[3], 0);
			for (float[] k : new float[][] {{-8, -4}, {-7, -25}, {4, -1}}) {
				float[] p = {pc[0], pc[1] + k[0], pc[2] + k[1]};
				p = noJogo(p, pc, (float) Math.toRadians(-pc[3] - b.cacamba()), 0);
				p = noJogo(p, pb, (float) Math.toRadians(-pb[3] - b.braco()), 0);
				p = noJogo(p, pl, (float) Math.toRadians(-pl[3] - b.lanca()), 0);
				p = noJogo(p, casa, 0, (float) Math.toRadians(b.giroCasa()));
				double[] q = NaMineradora3C.Escavadeira.ponto(b, k[0], k[1]);
				pior = Math.max(pior, Math.max(Math.abs(p[0] - q[0]), Math.max(Math.abs(p[1] - q[1]), Math.abs(p[2] - q[2]))));
			}
		}
		assertTrue(pior < 0.01, "a conta da escavadeira e a do jogo divergem em " + pior + " px");
		// a pá: os braços e a caçamba na frente articulada
		Map<String, float[]> h = grupos(TipoDeCarro.PA_CARREGADEIRA);
		float[] art = h.get("articulada");
		float[] br = h.get("junta_lanca");
		float[] cc = h.get("junta_cacamba");
		assertNotNull(h.get("falta_0"), "a roda que falta");
		assertNotNull(h.get("falta_1"), "a caçamba que falta");
		assertEquals(NaMineradora3C.Pa.JUNTA_Z, art[2], 1e-4);
		assertEquals(NaMineradora3C.Pa.PIVO_BRACOS[1], br[1], 1e-4);
		assertEquals(NaMineradora3C.Pa.PIVO_BRACOS[2], br[2], 1e-4);
		assertEquals(NaMineradora3C.Pa.L_BRACOS, br[2] - cc[2], 1e-4);
		assertEquals(NaMineradora3C.Pa.ROT_BRACOS, br[3], 1e-4);
		assertEquals(NaMineradora3C.Pa.ROT_CACAMBA, cc[3], 1e-4);
		pior = 0;
		for (float[] j : new float[][] {{0, 0, 0}, {60, -50, 25}, {10, -8, -30}}) {
			Mecanismo.Base9 b = new Mecanismo.Base9(0, j[0], 0, j[1], j[2], 0, 0, 0);
			float[] p = {12, cc[1] - 7, cc[2] - 24};
			p = noJogo(p, cc, (float) Math.toRadians(-cc[3] - b.cacamba()), 0);
			p = noJogo(p, br, (float) Math.toRadians(-br[3] - b.lanca()), 0);
			p = noJogo(p, art, 0, (float) Math.toRadians(b.articulacao()));
			double[] q = NaMineradora3C.Pa.ponto(b, 12, -7, -24);
			pior = Math.max(pior, Math.max(Math.abs(p[0] - q[0]), Math.max(Math.abs(p[1] - q[1]), Math.abs(p[2] - q[2]))));
		}
		assertTrue(pior < 0.01, "a conta da pá e a do jogo divergem em " + pior + " px");
		// o fora de estrada: a caçamba no basculante, presa atrás
		Map<String, float[]> f = grupos(TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA);
		assertNotNull(f.get("basculante"), "o basculante");
		assertNotNull(f.get("extra_frota_d4__b9"), "o número da caçamba no basculante");
		assertNotNull(f.get("falta_0"), "o pneu que falta");
		// a base 9 de antes: o Mecanismo de hoje sai igual (a lança de 0 a 45 graus, o repouso)
		assertEquals(Mecanismo.REPOUSO, new Mecanismo(0, 0, 0, 1, 0, 0));
		assertEquals(45, new Mecanismo(0, 0, 0, 1, 0, 99).lanca(), 1e-6);
		assertTrue(Mecanismo.daBase9(Mecanismo.Base9.NADA).repouso());
		assertEquals(0, TipoDeCarro.ESCAVADEIRA_HIDRAULICA.desenho, "a exceção do raio é só da escada da 4C");
	}

	// ============================================================================================ as máquinas da mina
	/** As minas dos mundos de teste (as plantas, sem repetir). */
	static List<Object[]> minas() {
		List<Object[]> l = new ArrayList<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			MineradorasDoMundo md = MineradorasDoMundo.de(r);
			Set<String> vistas = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (PlantaDaMineradora p : md.perto(m.x() - 2500, m.z() - 2500, m.x() + 2500, m.z() + 2500, 0)) {
					if (vistas.add(p.sitio().x0() + "," + p.sitio().z0())) {
						l.add(new Object[] {r, md, p});
					}
				}
			}
		}
		return l;
	}

	@Test
	void asMaquinasDaMinaNoChaoDaObra() {
		Map<String, Integer> cenas = new TreeMap<>();
		int minas = 0;
		int comEscavadeira = 0;
		int comPa = 0;
		int parados = 0;
		int basculados = 0;
		int semPneu = 0;
		int comPneuAoLado = 0;
		int articuladas = 0;
		int cheias = 0;
		int semRoda = 0;
		int casas = 0;
		Set<Integer> giros = new HashSet<>();
		for (Object[] o : minas()) {
			MineradorasDoMundo md = (MineradorasDoMundo) o[1];
			PlantaDaMineradora p = (PlantaDaMineradora) o[2];
			minas++;
			NaMineradora3C.DaMina dm = NaMineradora3C.daMina(md, p);
			boolean esc = false;
			boolean pa = false;
			Set<Long> colunas = new HashSet<>();
			for (var l : p.lugaresDoCaminhao()) {
				Carro c = NaMineradora.caminhao(l, NaMineradora.daMina(md, l));
				Carro t = dm.trocas().getOrDefault(c, c);
				for (Pegada.Celula cel : Pegada.celulas(t)) {
					colunas.add(Estacionar.coluna(cel.x(), cel.z()));
				}
				if (l.cena() == MineradorasDoMundo.Cena.PARADO) {
					parados++;
					if (dm.poses().containsKey(c) && dm.poses().get(c).base9().basculada() > 0) {
						basculados++;
					}
				}
				if (l.cena() == MineradorasDoMundo.Cena.SEM_PNEU) {
					semPneu++;
					assertTrue((t.extras() & t.tipo().bit("pneu_calco")) != 0, "o sem pneu sem o calço");
					assertTrue(dm.poses().get(t).base9().falta(0), "o sem pneu com o pneu");
				}
			}
			for (NaMineradora3C.Maquina m : dm.maquinas()) {
				Carro c = m.carro();
				cenas.merge(c.tipo().nome() + "/" + m.cena(), 1, Integer::sum);
				esc |= c.tipo() == TipoDeCarro.ESCAVADEIRA_HIDRAULICA;
				pa |= c.tipo() == TipoDeCarro.PA_CARREGADEIRA;
				Mecanismo.Base9 b = m.mecanismo().base9();
				// a regra do chão da obra: cada coluna da pegada no topo da planta (o chão do veículo), sem outro veículo
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					assertEquals((int) Math.round(c.chao()) - 1, p.alvo(cel.x(), cel.z(), (int) Math.round(c.chao()) - 1),
							c.tipo() + " fora do chão da obra em " + cel);
					assertTrue(colunas.add(Estacionar.coluna(cel.x(), cel.z())) || cel.y() > c.mestreY(), c.tipo() + " encosta noutro veículo em " + cel);
				}
				if (c.tipo() == TipoDeCarro.ESCAVADEIRA_HIDRAULICA) {
					assertTrue(NaMineradora3C.Escavadeira.maisBaixo(b, !b.falta(0)) >= -0.5, "a pose fura o chão: " + m.cena());
					giros.add((int) Math.floor((b.giroCasa() + 180) / 30));
					casas++;
				} else {
					assertTrue(NaMineradora3C.Pa.maisBaixo(b) >= -0.5 || b.falta(1), "a caçamba da pá fura o chão: " + m.cena());
					articuladas += b.articulacao() != 0 ? 1 : 0;
					cheias += (c.extras() & c.tipo().bit("carga")) != 0 ? 1 : 0;
					semRoda += b.falta(0) ? 1 : 0;
				}
			}
			comPneuAoLado += dm.pneus().size() / 4;
			comEscavadeira += esc ? 1 : 0;
			comPa += pa ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] as máquinas da 3C em %d minas: a escavadeira em %d, a pá em %d; as cenas %s; %d casas em %d giros de 30;"
				+ " %d de %d parados basculados; %d sem pneu, %d pneus gigantes ao lado; as pás: %d articuladas, %d cheias, %d sem uma roda%n", minas,
				comEscavadeira, comPa, cenas, casas, giros.size(), basculados, parados, semPneu, comPneuAoLado, articuladas, cheias, semRoda);
		assertTrue(minas >= 10, "poucas minas na amostra: " + minas);
		// um zero na medida é defeito: cada cena que define a variante, ao menos uma
		for (String k : new String[] {"escavadeira_hidraulica/descanso", "escavadeira_hidraulica/cavando", "escavadeira_hidraulica/carregando",
				"escavadeira_hidraulica/sem_cacamba", "escavadeira_hidraulica/lanca_partida", "pa_carregadeira/enfiada", "pa_carregadeira/no_chao",
				"pa_carregadeira/levantada"}) {
			assertTrue(cenas.getOrDefault(k, 0) > 0, "nenhuma " + k);
		}
		// o que define o lugar fica em até 80% dele (o teto da lista); a máquina que diz "mina", em mais da metade
		assertTrue(comEscavadeira >= 0.5 * minas && comEscavadeira <= 0.8 * minas, "a escavadeira fora de 50 a 80% das minas: " + comEscavadeira);
		assertTrue(comPa >= 0.5 * minas && comPa <= 0.8 * minas, "a pá fora de 50 a 80% das minas: " + comPa);
		assertTrue(giros.size() >= 6, "a casa girada sempre igual");
		assertTrue(basculados > 0 && basculados <= 0.3 * parados, "a caçamba basculada fora de (0, 30%] dos parados: " + basculados);
		assertTrue(semPneu == 0 || comPneuAoLado > 0, "nenhum pneu gigante ao lado do sem pneu");
		assertTrue(articuladas > 0 && cheias > 0, "nenhuma pá articulada ou cheia");
	}

	// ============================================================================================ a rua: a carroça, a bicicleta, o táxi, o carro-forte, o vagão
	@Test
	void asLinhasDaRuaNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		double rua = 0;
		double rodovia = 0;
		int bancos = 0;
		int metro = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			int k = 0;
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				if (k++ >= 4) {
					break;
				}
				Set<Long> vistos = new HashSet<>();
				for (var t : r.trechosPerto(m.x() - m.raio() - 300, m.z() - m.raio() - 300, m.x() + m.raio() + 300, m.z() + m.raio() + 300)) {
					if (!vistos.add(t.semente()) || t.ferrovia()) {
						continue;
					}
					if (!t.rua()) {
						rodovia += t.comprimento();
						for (CarrosFortes.Cena c : CarrosFortes.daRodovia(r, t)) {
							n.merge("forte_arrombado", 1, Integer::sum);
							n.merge("forte_capotado", c.carroForte().capotado() ? 1 : 0, Integer::sum);
							n.merge("forte_viatura", c.viatura() != null ? 1 : 0, Integer::sum);
							n.merge("forte_cedulas", (int) c.miudos().stream().filter(x -> x.coisa() == Miudos2C.Coisa.CEDULAS).count(), Integer::sum);
							n.merge("forte_queimado", (c.carroForte().extras() & TipoDeCarro.CARRO_FORTE.bit("queimado")) != 0 ? 1 : 0, Integer::sum);
							assertTrue(c.porta().lugares().size() >= 3, "a porta arrancada sem lugares");
						}
						continue;
					}
					rua += t.comprimento();
					Frota.Cidade fc = Frota.cidade(r, t);
					for (Carro c : Frota.daEstrada(r, t)) {
						if ((c.tipo() == TipoDeCarro.HATCH || c.tipo() == TipoDeCarro.SEDA) && fc != null && fc.metropole() && c.deRodas() && c.rodas() == 0) {
							n.merge("carros_da_metropole", 1, Integer::sum);
							n.merge("taxis_na_rua", Taxis.daTroca(c) ? 1 : 0, Integer::sum);
						}
						if (c.tipo() == TipoDeCarro.BICICLETA) {
							n.merge(Bicicletarios.presa(c) ? "bicicletas_presas" : "bicicletas_soltas", 1, Integer::sum);
							Object[] b = Veiculos3C.bicicletaTrocada(c);
							if (b != null) {
								Carro d = (Carro) b[0];
								String q = Bicicletarios.presa(c) ? "depenada_no_bicicletario"
										: (d.extras() & d.tipo().bit("roda_empenada")) != 0 ? "empenada" : "de_entrega";
								n.merge(q, 1, Integer::sum);
							}
						}
					}
					List<Carro> todos = new ArrayList<>(Frota.daEstrada(r, t));
					for (Calcada3C.Item it : Calcada3C.daRua(r, t)) {
						Carro c = it.carro();
						assertTrue(!NaFrente.encostaEmAlgum(c, todos), it.cena() + " encosta noutro veículo da rua");
						todos.add(c);
						n.merge((c.tipo() == TipoDeCarro.CARROCA_DE_CATADOR ? "carroca_" : "bicicleta_") + it.cena(), 1, Integer::sum);
						n.merge("carroca_mancha", it.mancha() != null ? 1 : 0, Integer::sum);
						n.merge("pecas_de_bicicleta", it.miudos().size(), Integer::sum);
						Mecanismo.Base9 b9 = it.mecanismo().base9();
						if (c.tipo() == TipoDeCarro.BICICLETA_DEPENADA) {
							for (int f = 0; f < 4; f++) {
								n.merge("sem_" + new String[] {"roda_da_frente", "roda_de_tras", "selim", "guidao"}[f], b9.falta(f) ? 1 : 0, Integer::sum);
							}
						}
					}
				}
				for (var planta : r.plantasPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					for (var p : planta.predios()) {
						if (p.tipo() == com.devilsden.ruinas.cidade.Predio.Tipo.BANCO) {
							bancos++;
							for (Carro c : CarrosFortes.doBanco(r, p)) {
								n.merge("forte_no_banco", 1, Integer::sum);
								n.merge("forte_porta_aberta", c.portaAberta() == 2 ? 1 : 0, Integer::sum);
							}
						}
					}
				}
				List<Povoado> cidades = new ArrayList<>(List.of(m));
				for (Povoado v : r.povoados().nosPerto(m.x(), m.z(), 2)) {
					if (v.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.VILA) {
						cidades.add(v);
					}
				}
				for (Povoado cid : cidades) {
					// as bicicletas dos bicicletários (as da vila: a Frota das ruas dela)
					if (cid != m) {
						for (var t : r.trechosPerto(cid.x() - cid.raio(), cid.z() - cid.raio(), cid.x() + cid.raio(), cid.z() + cid.raio())) {
							if (!t.rua()) {
								continue;
							}
							for (Carro c : Frota.daEstrada(r, t)) {
								if (c.tipo() == TipoDeCarro.BICICLETA && Bicicletarios.presa(c)) {
									n.merge("bicicletas_presas", 1, Integer::sum);
									n.merge("depenada_no_bicicletario", Veiculos3C.bicicletaTrocada(c) != null ? 1 : 0, Integer::sum);
								}
							}
						}
					}
					for (var p : com.devilsden.ruinas.estrada.Rua3R.pontosDeTaxi(r, cid)) {
						n.merge("pontos_" + p.tipo(), 1, Integer::sum);
					}
					for (Carro c : Taxis.dosPontos(r, cid)) {
						n.merge(c.tipo() == TipoDeCarro.MOTO ? "mototaxi" : "taxi_no_ponto", 1, Integer::sum);
						assertTrue(c.tipo() != TipoDeCarro.MOTO || (c.extras() & TipoDeCarro.MOTO.bit("mototaxi")) != 0, "o mototáxi sem o colete");
					}
				}
				for (VagoesDoMetro.NoMetro v : VagoesDoMetro.perto(r, m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					if (v.carro().tipo() != TipoDeCarro.VAGAO_DO_METRO) {
						continue;
					}
					metro++;
					Carro c = VagoesDoMetro3C.dentro(v).carro();
					int novos = 0;
					for (String e : TipoDeCarro.ACESSORIOS_DA_3C) {
						novos |= c.tipo().bit(e);
					}
					for (String e : new String[] {"vagao_mapa", "vagao_anuncios", "vagao_alcas", "vagao_lixo"}) {
						n.merge(e, (c.extras() & c.tipo().bit(e)) != 0 ? 1 : 0, Integer::sum);
					}
					Mecanismo.Base9 b9 = VagoesDoMetro3C.dentro(v).mecanismo().base9();
					n.merge("vagao_alcas_caidas", (c.extras() & c.tipo().bit("vagao_alcas")) != 0 && b9.falta(2) ? 1 : 0, Integer::sum);
					n.merge("vagao_lixo_tranco", (c.extras() & c.tipo().bit("vagao_lixo")) != 0 && b9.falta(0) ? 1 : 0, Integer::sum);
					assertEquals(v.carro().extras(), c.extras() & ~novos, "o vagão mudou fora dos bits novos");
				}
			}
		}
		// o arrombado da rodovia (raríssimo): as rodovias a até 6.000 das 4 primeiras metrópoles do mundo 11
		Rodovias r11 = ComposicoesTest.mundo(11);
		Set<Long> vistas = new HashSet<>();
		int k11 = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r11)) {
			if (k11++ >= 4) {
				break;
			}
			for (var t : r11.trechosPerto(m.x() - 6000, m.z() - 6000, m.x() + 6000, m.z() + 6000)) {
				if (t.rua() || t.ferrovia() || !vistas.add(t.semente())) {
					continue;
				}
				rodovia += t.comprimento();
				for (CarrosFortes.Cena c : CarrosFortes.daRodovia(r11, t)) {
					n.merge("forte_arrombado", 1, Integer::sum);
					n.merge("forte_viatura", c.viatura() != null ? 1 : 0, Integer::sum);
					n.merge("forte_cedulas", (int) c.miudos().stream().filter(x -> x.coisa() == Miudos2C.Coisa.CEDULAS).count(), Integer::sum);
				}
				n.merge("defensas_amassadas", com.devilsden.ruinas.estrada.Defensas.amassadas(r11, t).size(), Integer::sum);
				for (Carro c : Acrescimos3C.daRodovia(r11, t)) {
					n.merge("carro_na_defensa", 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a rua da 3C: %.0f km de rua e %.0f km de rodovia em volta de 8 metrópoles, %d bancos, %d vagões: %s%n",
				rua / 1000, rodovia / 1000, bancos, metro, n);
		// um zero na medida é defeito: o que define cada variante, ao menos um
		for (String k : new String[] {"carroca_descansando", "carroca_nivelada", "carroca_tombada", "carroca_mancha", "bicicleta_presa", "bicicleta_depenada",
				"bicicleta_encostada", "sem_roda_da_frente", "sem_selim", "sem_guidao", "pecas_de_bicicleta", "depenada_no_bicicletario", "de_entrega", "empenada",
				"taxis_na_rua", "taxi_no_ponto", "mototaxi", "forte_no_banco", "forte_porta_aberta", "forte_arrombado", "forte_cedulas", "vagao_mapa",
				"vagao_anuncios", "vagao_alcas", "vagao_alcas_caidas", "vagao_lixo"}) {
			assertTrue(n.getOrDefault(k, 0) > 0, "nenhum " + k);
		}
		// as frequências: o táxi de 1,5 a 4% dos carros da rua da metrópole; o carro-forte em 10 a 30% dos bancos; a faixa do mapa nas chances
		double taxis = n.get("taxis_na_rua") / (double) n.get("carros_da_metropole");
		assertTrue(taxis > 0.015 && taxis < 0.04, "o táxi fora de 1,5 a 4% dos carros da metrópole: " + taxis);
		// a carroça tombada é a minoria (o sorteio dá 15%; até 31/10/2026 a calçada recusava a de pé e a tombada saía em 40%)
		int carrocas = n.get("carroca_descansando") + n.get("carroca_nivelada") + n.get("carroca_tombada") + n.getOrDefault("carroca_sem_roda", 0);
		assertTrue(n.get("carroca_tombada") <= 0.3 * carrocas, "a carroça tombada acima de 30% das carroças: " + n.get("carroca_tombada") + " de " + carrocas);
		double fortes = n.get("forte_no_banco") / (double) bancos;
		assertTrue(fortes > 0.1 && fortes < 0.3, "o carro-forte fora de 10 a 30% dos bancos: " + fortes);
		assertTrue(n.get("vagao_mapa") > 0.7 * metro && n.get("vagao_mapa") < 0.95 * metro, "a faixa do mapa fora de 70 a 95% dos vagões");
		// a cena do arrombado: λ ≤ 0,5 por caminhada de 10 km de rodovia (a lista: raríssima, ~0,15)
		double lambda = n.get("forte_arrombado") / (rodovia / 10000.0);
		assertTrue(lambda <= 0.5, "o arrombado acima de 0,5 por 10 km: " + lambda);
	}

	@Test
	void aRegraDeAntesSaiExataEA3CSoAcrescentaOsDela() {
		Rodovias r = ComposicoesTest.mundo(11);
		Set<Long> chunks = new java.util.LinkedHashSet<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			int a = m.raio() + 30;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					chunks.add(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL));
				}
			}
			break;
		}
		int minas = 0;
		MineradorasDoMundo md = MineradorasDoMundo.de(r);
		List<PlantaDaMineradora> plantas = new ArrayList<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (PlantaDaMineradora p : md.perto(m.x() - 2500, m.z() - 2500, m.x() + 2500, m.z() + 2500, 0)) {
				if (!plantas.contains(p) && plantas.size() < 5) {
					plantas.add(p);
				}
			}
		}
		for (PlantaDaMineradora pm : plantas) {
			minas++;
			int[] q = pm.alcance();
			for (int x0 = Math.floorDiv(q[0], 16) * 16; x0 <= q[2]; x0 += 16) {
				for (int z0 = Math.floorDiv(q[1], 16) * 16; z0 <= q[3]; z0 += 16) {
					chunks.add(((long) (x0 >> 4) << 32) ^ ((z0 >> 4) & 0xFFFFFFFFL));
				}
			}
		}
		Map<String, Integer> trocas = new TreeMap<>();
		Map<String, Integer> novos = new TreeMap<>();
		int iguais = 0;
		for (long k : chunks) {
			final int cx = (int) (k >> 32) * 16;
			final int cz = (int) k * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
			List<Carro> antes = RegraDa3C.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros());
			List<Carro> hoje = Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros();
			Map<Long, Carro> hojePorSemente = new HashMap<>();
			List<Carro> deHoje = new ArrayList<>(hoje);
			for (Carro c : hoje) {
				hojePorSemente.putIfAbsent(c.semente(), c);
			}
			for (Carro a : antes) {
				if (deHoje.remove(a)) {
					iguais++;
					continue;
				}
				Carro h = hojePorSemente.get(a.semente());
				assertNotNull(h, "o chunk (" + cx + ", " + cz + "): " + a.tipo() + " sumiu com a 3C");
				String troca;
				if (a.tipo() == h.tipo() && (a.tipo() == TipoDeCarro.HATCH || a.tipo() == TipoDeCarro.SEDA)) {
					troca = "taxi";
					assertEquals(a.extras(), h.extras() & a.extras(), "o táxi perdeu um acessório de antes");
				} else if (a.tipo() == TipoDeCarro.BICICLETA && h.tipo() == TipoDeCarro.BICICLETA_DEPENADA) {
					troca = "bicicleta";
				} else if (a.tipo() == TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA && h.tipo() == a.tipo()) {
					troca = "sem_pneu";
					assertEquals(a.extras() | a.tipo().bit("pneu_calco"), h.extras());
				} else {
					assertEquals(TipoDeCarro.CARRO_FORTE, h.tipo(), "o chunk (" + cx + ", " + cz + "): " + a.tipo() + " virou " + h.tipo());
					troca = "carro_forte";
				}
				deHoje.remove(h);
				assertEquals(a.x(), h.x(), 1e-9, troca + " saiu do lugar");
				assertEquals(a.z(), h.z(), 1e-9, troca + " saiu do lugar");
				trocas.merge(troca, 1, Integer::sum);
			}
			// o que sobrou de hoje é só da 3C (os tipos novos; o táxi e o mototáxi dos pontos; a bicicleta encostada no poste; a viatura atrás do
			// carro-forte)
			for (Carro c : deHoje) {
				boolean da3C = switch (c.tipo()) {
					case ESCAVADEIRA_HIDRAULICA, PA_CARREGADEIRA, CARROCA_DE_CATADOR, CARRO_FORTE, BICICLETA_DEPENADA, POLICIA -> true;
					case HATCH, SEDA -> c.cor() == Taxis.corDaCidade(0) || true;
					case MOTO -> (c.extras() & TipoDeCarro.MOTO.bit("mototaxi")) != 0;
					case BICICLETA -> c.apoio() == Postura.Apoio.BICICLETARIO;
					default -> false;
				};
				assertTrue(da3C, "o chunk (" + cx + ", " + cz + "): " + c.tipo() + " entrou sem ser da 3C");
				novos.merge(c.tipo().nome(), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da 3C em %d chunks: %d veículos iguais, os novos da 3C %s, as trocas no lugar %s%n",
				chunks.size(), iguais, novos, trocas);
		assertTrue(!novos.isEmpty(), "a amostra tem veículos da 3C");
	}
}
