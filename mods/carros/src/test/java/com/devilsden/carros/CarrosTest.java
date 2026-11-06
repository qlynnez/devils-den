package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Os carros abandonados do M4a: onde ficam (Frota nas estradas, Vagas nos estacionamentos e nos postos),
 * os blocos que ocupam (Pegada) e se as medidas de cada tipo batem com o modelo do Blockbench que
 * lab/gera_carros.py escreve.
 */
class CarrosTest {
	private static final Povoados POVOADOS = new Povoados(4242, (x, z) -> false);
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");

	private static Carro carro(TipoDeCarro tipo, float rumo, boolean capotado) {
		return new Carro(tipo, 100.5, 200.5, 70, rumo, 0, capotado ? 180 : 0, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
	}

	@Test
	void oCarroOcupaOsBlocosDeleComACabineMaisAlta() {
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			// a seção de avião (M4A2a; a crítica do M4A2, 1): a colisão nas caixas explícitas e sem o assento, com a origem no meio
			// da seção (não no chão): o AvioesBaseTest confere o equivalente; o helicóptero e o caça (M4A4), de caixas, o MilitaresTest
			if (tipo.deCaixas()) {
				continue;
			}
			for (float rumo : new float[] {0, 90, 180, 270, 37}) {
				// as peças soltas dos carros (16/10/2026): a roda de pé e o para-choque, de 4 px, caem entre as retas da Pegada no meio do
				// bloco; quem as põe (JuntoDosCarros.comMeio) as empurra até a coluna do meio ter a célula
				Carro posto = JuntoDosCarros.TIPOS.contains(tipo) ? JuntoDosCarros.comMeio(carro(tipo, rumo, false)) : carro(tipo, rumo, false);
				List<Pegada.Celula> celulas = Pegada.celulas(posto);
				Set<Long> colunas = new HashSet<>();
				int maisAlta = 0;
				boolean temMestre = false;
				for (Pegada.Celula c : celulas) {
					colunas.add(((long) c.x() << 32) ^ (c.z() & 0xFFFFFFFFL));
					maisAlta = Math.max(maisAlta, (c.y() - 70) * 8 + c.altura());
					temMestre |= c.x() == 100 && c.y() == 70 && c.z() == 200;
				}
				double area = tipo.comprimento / 16.0 * tipo.largura / 16.0;
				assertTrue(temMestre, tipo + " sem o bloco do meio");
				// a bicicleta (1,1 m²) girada cobre 3 ou 4 colunas
				assertTrue(colunas.size() >= area * 0.8 && colunas.size() <= area * 2.2 + 3, tipo + " " + rumo + ": " + colunas.size() + " colunas para " + area);
				// o teto, em oitavos, é a altura da base do tipo (sem os acessórios)
				assertEquals((int) Math.ceil(tipo.alturaDaBase() / 2.0), maisAlta, tipo + " " + rumo);
			}
		}
	}

	@Test
	void oCarroCapotadoTemAAlturaToda() {
		List<Pegada.Celula> celulas = Pegada.celulas(carro(TipoDeCarro.SEDA, 0, true));
		int baixas = 0;
		for (Pegada.Celula c : celulas) {
			if (c.y() == 70 && c.altura() < 8) {
				baixas++;
			}
		}
		assertEquals(0, baixas, "o capotado tem o teto no chão: nada baixo");
	}

	@Test
	void naRodoviaOsCarrosFicamNaPistaSemEncostarEComEngarrafamentos() {
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		int carros = 0;
		int emFila = 0;
		int capotados = 0;
		int suspensos = 0;
		int noAr = 0;
		double km = 0;
		Map<TipoDeCarro, Integer> tipos = new TreeMap<>();
		for (int i = 0; i < 40; i++) {
			Povoado a = new Povoado(Povoados.Tipo.VILA, i * 5000, 0, 100, 10 + i);
			Povoado b = new Povoado(Povoados.Tipo.VILA, i * 5000 + 3000, 1500, 100, 1000 + i);
			Trecho t = POVOADOS.trecho(a, b);
			km += t.comprimento() / 1000;
			List<Carro> lista = Frota.sortear(t, g, d);
			assertEquals(lista, Frota.sortear(t, g, d), "o mesmo trecho, os mesmos carros");
			for (int k = 0; k < lista.size(); k++) {
				Carro c = lista.get(k);
				carros++;
				emFila += c.fila() > 0 ? 1 : 0;
				capotados += c.capotado() ? 1 : 0;
				tipos.merge(c.tipo(), 1, Integer::sum);
				Povoados.Posicao pos = Povoados.posicao(t, c.x(), c.z());
				assertTrue(Math.abs(pos.lado()) <= Povoados.Via.RODOVIA.borda + 0.3, "carro fora da pista: " + pos.lado());
				// no chão plano de 68, o topo do asfalto é o bloco inteiro (69) ou a laje (68,5), conforme o greide caia em
				// 68 ou em 67,999... (a Estrada usa a mesma regra do meio bloco), e o acostamento é o bloco inteiro: as rodas
				// encostam nele (Frota.apoiarNasRodas); o virado se apoia na lateral, no teto ou no barranco
				// (o carro sem rodas deita a lataria na quina do degrau: os cantos podem ficar no ar)
				if (Frota.temSuspensao(c) && !Frota.naLataria(c)) {
					assertTrue(Frota.folgaDasRodas(c, t, g, d) < 0.35, "uma roda no ar: " + c);
					suspensos++;
					noAr += Frota.folgaDasRodas(c, t, g, d) > Frota.FOLGA_MAXIMA ? 1 : 0;
				}
				for (int j = k + 1; j < lista.size(); j++) {
					Carro o = lista.get(j);
					double dist = Math.hypot(o.x() - c.x(), o.z() - c.z());
					double minimo = (c.tipo().comprimento + o.tipo().comprimento) / 32.0;
					boolean ladoALado = Math.abs(Povoados.posicao(t, o.x(), o.z()).lado() - pos.lado()) > 2;
					// os da fila que bateram ficam encostados de propósito (naFilaABatidaEncosta confere o vão)
					boolean engavetados = Amassado.encostado(c.amassado()) && Amassado.encostado(o.amassado());
					assertTrue(dist >= minimo || ladoALado || engavetados, "carros encostados: " + c + " e " + o);
				}
			}
		}
		System.out.printf("[medida] %.0f km de rodovia: %d carros (%.1f por km), %d em engarrafamentos, %d capotados; tipos %s%n", km, carros,
				carros / km, emFila, capotados, tipos);
		assertTrue(carros / km > 4 && carros / km < 14, "carros por km: " + carros / km);
		assertTrue(emFila > carros * 0.15, "engarrafamentos: " + emFila);
		assertTrue(capotados > 0, "nenhum capotado");
		System.out.printf("[medida] na rodovia, %d de %d veículos de rodas com uma roda a mais de %.2f bloco do asfalto%n", noAr, suspensos,
				Frota.FOLGA_MAXIMA);
		assertTrue(noAr < suspensos * 0.05, "rodas no ar na rodovia: " + noAr + " de " + suspensos);
	}

	@Test
	void naRuaOsCarrosFicamJuntoAoMeioFio() {
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		int carros = 0;
		int noMeioFio = 0;
		for (int i = 0; i < 60; i++) {
			Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 77 + i);
			Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 400, 0, 177 + i);
			g.fixarAltura(a, 68);
			g.fixarAltura(b, 68);
			Trecho rua = Povoados.rua(a, b);
			for (Carro c : Frota.sortear(rua, g, d)) {
				// o batido no poste sobe na calçada de propósito (o NoPosteTest confere)
				if (NoPoste.batidoNoPoste(c)) {
					continue;
				}
				carros++;
				double lado = Math.abs(Povoados.posicao(rua, c.x(), c.z()).lado());
				assertTrue(lado <= Povoados.Via.RUA.meiaPista, "carro fora do asfalto da rua: " + lado);
				noMeioFio += lado > 1.4 ? 1 : 0;
			}
		}
		System.out.printf("[medida] 24 km de rua: %d carros, %d junto ao meio-fio%n", carros, noMeioFio);
		assertTrue(carros > 150 && noMeioFio > carros / 2, carros + " carros, " + noMeioFio + " no meio-fio");
	}

	@Test
	void naPracaDoCentroNaoHaCarro() {
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		int carros = 0;
		for (int i = 0; i < 80; i++) {
			boolean metropole = i % 2 == 0;
			Povoado centro = new Povoado(metropole ? Povoados.Tipo.METROPOLE : Povoados.Tipo.VILA, i * 1000, 0, 400, 300 + i);
			boolean emX = i % 4 < 2;
			Povoado esquina = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 1000 + (emX ? 120 : 0), emX ? 0 : 120, 0, 900 + i);
			g.fixarAltura(centro, 68);
			g.fixarAltura(esquina, 68);
			Trecho t = metropole ? Povoados.avenida(centro, esquina) : Povoados.rua(centro, esquina);
			int praca = metropole ? PlantaDaMetropole.PRACA : PlantaDaVila.PRACA;
			for (Carro c : Frota.sortear(t, g, d)) {
				carros++;
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					assertFalse(Math.abs(cel.x() - centro.x()) <= praca && Math.abs(cel.z() - centro.z()) <= praca, "carro na praça: " + c);
				}
			}
		}
		assertTrue(carros > 40, "carros nas ruas do centro: " + carros);
	}

	private static Predio lote(Predio.Tipo tipo, int largura, int fundo, Predio.Frente frente, long semente) {
		int andares = tipo == Predio.Tipo.SHOPPING ? 2 : tipo == Predio.Tipo.MERCADO || tipo == Predio.Tipo.POSTO ? 1 : 0;
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + fundo - 1, andares, 70, Predio.Estilo.CONCRETO, frente, 0.6, semente);
	}

	@Test
	void nosEstacionamentosOsCarrosFicamNasVagasENosPostosJuntoDasBombas() {
		SplittableRandom r = new SplittableRandom(5);
		Predio.Tipo[] tipos = {Predio.Tipo.ESTACIONAMENTO, Predio.Tipo.MERCADO, Predio.Tipo.SHOPPING, Predio.Tipo.POSTO};
		int vagas = 0;
		int nasVagas = 0;
		int bombas = 0;
		int nosPostos = 0;
		Set<Predio.Frente> frentes = new HashSet<>();
		for (int i = 0; i < 320; i++) {
			Predio.Tipo tipo = tipos[i % tipos.length];
			Predio.Frente frente = Predio.Frente.values()[r.nextInt(4)];
			boolean posto = tipo == Predio.Tipo.POSTO;
			Predio p = posto ? lote(tipo, 18 + r.nextInt(9), 16 + r.nextInt(5), frente, r.nextLong())
					: lote(tipo, 20 + r.nextInt(21), 20 + r.nextInt(21), frente, r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			List<Carro> lista = Vagas.sortear(p, v);
			assertEquals(lista, Vagas.sortear(p, v), "o mesmo lote, os mesmos carros");
			if (posto) {
				bombas += v.contar(Peca.BOMBA_BAIXO);
				nosPostos += lista.size();
			} else {
				vagas += Vagas.vagas(v).size();
				nasVagas += lista.size();
			}
			for (Carro c : lista) {
				assertEquals(71, c.chao(), 1e-9, "no chão do lote");
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					int x = cel.x() - p.x0();
					int y = cel.y() - p.piso();
					int z = cel.z() - p.z0();
					assertTrue(v.dentro(x, 0, z), "carro fora do lote: " + c);
					assertFalse(v.em(x, y, z).solida(), "carro dentro de " + v.em(x, y, z) + ": " + c);
					assertTrue(v.em(x, 0, z).solida(), "carro sem chão: " + c);
				}
				// ao comprido da vaga (ou da ilha das bombas): o rumo a menos de 6 graus de um múltiplo de 90
				double resto = ((c.rumo() % 90) + 90) % 90;
				assertTrue(resto < 6 || resto > 84, "torto na vaga: " + c.rumo());
				if (posto) {
					double bomba = Double.MAX_VALUE;
					for (int x = 0; x < v.largura; x++) {
						for (int z = 0; z < v.profundidade; z++) {
							if (v.em(x, 2, z) == Peca.BOMBA_BAIXO) {
								bomba = Math.min(bomba, Math.hypot(p.x0() + x + 0.5 - c.x(), p.z0() + z + 0.5 - c.z()));
							}
						}
					}
					assertTrue(bomba < 3.5, "carro longe das bombas: " + bomba);
				}
				frentes.add(frente);
			}
		}
		System.out.printf("[medida] 240 lotes com vagas: %d vagas, %d carros (%.0f%%); 80 postos: %d bombas, %d carros%n", vagas, nasVagas,
				100.0 * nasVagas / vagas, bombas, nosPostos);
		assertTrue(nasVagas > vagas * 0.12 && nasVagas < vagas * 0.4, "lotação: " + nasVagas + " de " + vagas);
		assertTrue(nosPostos > bombas * 0.12 && nosPostos < bombas * 0.45, "nos postos: " + nosPostos + " de " + bombas);
		assertEquals(4, frentes.size(), "carros nos lotes virados para os quatro lados: " + frentes);
	}

	@Test
	void asCoresSaoAsDaVidaReal() {
		// o pedido do dono (06/10/2026): branco, prata, preto e cinza quase sempre; vermelho e azul raros; verde,
		// laranja, roxo e rosa infinitamente menos frequentes
		SplittableRandom r = new SplittableRandom(9);
		Map<Integer, Integer> conta = new TreeMap<>();
		int n = 100000;
		for (int i = 0; i < n; i++) {
			conta.merge(Frota.corComum(r), 1, Integer::sum);
		}
		int neutras = conta.get(0xD8D6CE) + conta.get(0xA9ABAD) + conta.get(0x2E2F31) + conta.get(0x6B6E72);
		int raras = conta.get(0x8E3328) + conta.get(0x3F5C80);
		int rarissimas = n - neutras - raras;
		System.out.printf("[medida] cores em %d carros: neutras %.1f%%, vermelho e azul %.1f%%, as outras %.1f%%%n", n, 100.0 * neutras / n,
				100.0 * raras / n, 100.0 * rarissimas / n);
		assertTrue(neutras > n * 0.88, "branco, prata, preto e cinza: " + neutras);
		assertTrue(raras > n * 0.04 && raras < n * 0.09, "vermelho e azul: " + raras);
		assertTrue(rarissimas > 0 && rarissimas < n * 0.03, "verde, laranja, roxo e rosa: " + rarissimas);
		assertEquals(Frota.PALETA.length, conta.size(), "todas as cores aparecem");
	}

	@Test
	void naSubidaOCarroSegueARuaEEncostaNoAsfaltoSemAfundar() {
		// ⛑ 06/10/2026 — o dono: na subida, o carro parecia "invertido, levitando sobre a rua"
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		int subindo = 0;
		int descendo = 0;
		double rampa = Math.toDegrees(Math.atan(10.0 / 120));
		double somaDaInclinacao = 0;
		int inclinados = 0;
		for (int i = 0; i < 80; i++) {
			Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 500 + i);
			Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 120, 0, 600 + i);
			g.fixarAltura(a, 68);
			g.fixarAltura(b, 78);
			Trecho rua = Povoados.rua(a, b);
			for (Carro c : Frota.sortear(rua, g, d)) {
				// encosta no asfalto de verdade e não afunda: assentar de novo não mexe no carro
				assertEquals(c.chao(), Frota.assentarNaPista(c, rua, g, d).chao(), 1e-6, "o carro assentado: " + c);
				if (!c.deRodas()) {
					continue;
				}
				// a frente aponta para (-sen rumo, cos rumo): para +z é subir a rua (de 68 a 78)
				double paraFrente = Math.cos(Math.toRadians(c.rumo()));
				if (Math.abs(paraFrente) < 0.95) {
					continue;
				}
				// a rua sobe em degraus de meio bloco e o veículo se apoia nas rodas (⛑ 07/10/2026): num degrau só, fica
				// plano; com as rodas em dois degraus, inclinado do tanto deles. A frente (z = -L/2 do modelo) nunca fica
				// mais baixa que a traseira quando ele olha a subida, e a inclinação média dos veículos é a da rua
				Postura.Matriz m = Postura.matriz(c);
				double frente = m.noMundo(0, 0, -c.tipo().comprimento / 32.0)[1];
				double tras = m.noMundo(0, 0, c.tipo().comprimento / 32.0)[1];
				if (Frota.temSuspensao(c) && !Frota.naLataria(c)) {
					assertTrue(Frota.folgaDasRodas(c, rua, g, d) <= 0.35, "uma roda no ar: " + c);
					somaDaInclinacao += c.inclinacao() * Math.signum(paraFrente);
					inclinados++;
				}
				if (paraFrente > 0) {
					assertTrue(frente >= tras - 1e-6, "de frente para a subida, a frente não fica mais baixa: " + c);
					subindo++;
				} else {
					assertTrue(frente <= tras + 1e-6, "de costas para a subida, a frente não fica mais alta: " + c);
					descendo++;
				}
			}
		}
		assertTrue(subindo > 10 && descendo > 10, "carros nos dois sentidos: " + subindo + " e " + descendo);
		System.out.printf("[medida] na rua de rampa %.1f graus, a inclinação média dos veículos de rodas: %.1f graus (%d)%n", rampa,
				somaDaInclinacao / inclinados, inclinados);
		assertEquals(rampa, somaDaInclinacao / inclinados, 1.5, "a inclinação média é a da rua");
	}

	/** Os elementos (pelo uuid) e o nome do grupo de cada um, percorrendo o "outliner" do .bbmodel. */
	private static Map<String, String> grupoDeCadaElemento(JsonObject json) {
		Map<String, String> dono = new TreeMap<>();
		List<JsonObject> pilha = new ArrayList<>();
		for (JsonElement g : json.getAsJsonArray("outliner")) {
			pilha.add(g.getAsJsonObject());
		}
		while (!pilha.isEmpty()) {
			JsonObject g = pilha.remove(pilha.size() - 1);
			for (JsonElement f : g.getAsJsonArray("children")) {
				if (f.isJsonPrimitive()) {
					dono.put(f.getAsString(), g.get("name").getAsString());
				} else {
					pilha.add(f.getAsJsonObject());
				}
			}
		}
		return dono;
	}

	/** Os grupos girados (e os filhos deles) e os dos acessórios (extra_* e os filhos). */
	private static void gruposEspeciais(JsonObject g, boolean girado, boolean acessorio, Set<String> girados, Set<String> acessorios) {
		String nome = g.get("name").getAsString();
		boolean gi = girado;
		if (g.has("rotation")) {
			for (JsonElement v : g.getAsJsonArray("rotation")) {
				gi |= Math.abs(v.getAsFloat()) > 1e-4;
			}
		}
		// os engates dos trens (M4A1b) também ficam fora do comprimento: o passo, de engate a engate, é outra medida
		// (TipoDeCarro.passo; o TrensTest confere)
		boolean ac = acessorio || nome.startsWith("extra_") || nome.equals("engates");
		if (gi) {
			girados.add(nome);
		}
		if (ac) {
			acessorios.add(nome);
		}
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonObject()) {
				gruposEspeciais(f.getAsJsonObject(), gi, ac, girados, acessorios);
			}
		}
	}

	/** A "casa" da base 9 e tudo o que está nela (a parte só de desenho do tipo com a exceção do raio), nos 'girados'. */
	private static void soDesenho(JsonObject g, boolean dentro, Set<String> girados) {
		String nome = g.get("name").getAsString();
		boolean d = dentro || nome.equals("casa");
		if (d) {
			girados.add(nome);
		}
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonObject()) {
				soDesenho(f.getAsJsonObject(), d, girados);
			}
		}
	}

	private static JsonObject modelo(TipoDeCarro tipo) throws IOException {
		return JsonParser.parseString(Files.readString(MODELOS.resolve(tipo.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/** A forma do grupo ("carro__frente_2" -> 2), ou 0 (a geometria normal, fora das zonas). */
	private static int formaDoGrupo(String grupo, String zona) {
		String sufixo = "__" + zona + "_";
		int i = grupo.lastIndexOf(sufixo);
		return i < 0 ? -1 : Integer.parseInt(grupo.substring(i + sufixo.length()));
	}

	private static boolean normal(String grupo) {
		return !grupo.matches(".*__(frente|traseira|teto|lado_e|lado_d)_[1-9]$");
	}

	@Test
	void asMedidasBatemComOsModelosDoBlockbench() throws IOException {
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			// a seção de avião (M4A2a): as placas giradas, a meia escala e sem os grupos do carro; o AvioesBaseTest confere
			if (tipo.deCaixas()) {
				continue;
			}
			JsonObject json = modelo(tipo);
			Map<String, String> grupos = grupoDeCadaElemento(json);
			Set<String> girados = new HashSet<>();
			Set<String> acessorios = new HashSet<>();
			gruposEspeciais(json.getAsJsonArray("outliner").get(0).getAsJsonObject(), false, false, girados, acessorios);
			// ⛑ 05/11/2026 (a frente 4C): a parte SÓ DE DESENHO da base 9 (a exceção do raio: TipoDeCarro.desenho; o META "foraDaCaixa" do lab), a
			// "casa" e o que vem nela (a escada do auto-escada, a torre da perfuratriz, o canhão do CCI), fica de fora da medida como a girada: no
			// arquivo ela está na pose de repouso, mas a colisão não a conta (a ficha, tipos_java)
			if (tipo.desenho > 0) {
				soDesenho(json.getAsJsonArray("outliner").get(0).getAsJsonObject(), false, girados);
			}
			float minX = Float.MAX_VALUE;
			float maxX = -Float.MAX_VALUE;
			float minZ = Float.MAX_VALUE;
			float maxZ = -Float.MAX_VALUE;
			float maxY = 0;
			for (JsonElement e : json.getAsJsonArray("elements")) {
				JsonObject el = e.getAsJsonObject();
				// só a geometria normal: as formas amassadas e os adesivos passam da caixa, por desenho; os cubos dos grupos
				// girados (o quadro da bicicleta) ficam de fora, porque o from/to não está girado
				String grupo = grupos.getOrDefault(el.get("uuid").getAsString(), "carro");
				if (!normal(grupo) || girados.contains(grupo)) {
					continue;
				}
				// os acessórios (os espelhos passam da largura, o impulsor do comprimento) só contam na altura
				if (acessorios.contains(grupo)) {
					maxY = Math.max(maxY, el.getAsJsonArray("to").get(1).getAsFloat());
					continue;
				}
				minX = Math.min(minX, el.getAsJsonArray("from").get(0).getAsFloat());
				maxX = Math.max(maxX, el.getAsJsonArray("to").get(0).getAsFloat());
				minZ = Math.min(minZ, el.getAsJsonArray("from").get(2).getAsFloat());
				maxZ = Math.max(maxZ, el.getAsJsonArray("to").get(2).getAsFloat());
				maxY = Math.max(maxY, el.getAsJsonArray("to").get(1).getAsFloat());
			}
			assertEquals(tipo.largura, maxX - minX, 0.01, tipo + ": a largura");
			assertEquals(tipo.comprimento, maxZ - minZ, 0.01, tipo + ": o comprimento");
			assertEquals(tipo.alturaMaxima(), maxY, 0.01, tipo + ": a altura");
			List<String> filhos = new ArrayList<>();
			for (JsonElement g : json.getAsJsonArray("outliner").get(0).getAsJsonObject().getAsJsonArray("children")) {
				if (g.isJsonObject()) {
					filhos.add(g.getAsJsonObject().get("name").getAsString());
				}
			}
			assertTrue(filhos.containsAll(List.of("porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")), tipo + ": " + filhos);
		}
	}

	@Test
	void asFormasDosAmassadosBatemComOModelo() throws IOException {
		// cada zona tem todas as formas que a ficha conhece; a ponta de cada fatia da frente e da traseira recua o
		// que o TipoDeCarro.recuo diz (trava o gerador e o jogo juntos; a frente reta não recua); o teto afundado desce o
		// que o tipo diz
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			// a seção de avião (M4A2a): as formas pelo papel (AmassadoDoAviao, o FORMAS_AVIAO); o AvioesBaseTest confere
			if (tipo.deCaixas()) {
				continue;
			}
			JsonObject json = modelo(tipo);
			Map<String, String> grupos = grupoDeCadaElemento(json);
			Set<String> nomes = new HashSet<>(grupos.values());
			double meio = tipo.largura / 2.0;
			for (Amassado.Zona z : Amassado.Zona.values()) {
				for (int f = 1; f < Amassado.formas(z); f++) {
					String sufixo = "__" + z.nome() + "_" + f;
					assertEquals(tipo.temForma(z, f), nomes.stream().anyMatch(n -> n.endsWith(sufixo)), tipo + ": a forma " + sufixo);
				}
			}
			for (Amassado.Zona z : new Amassado.Zona[] {Amassado.Zona.FRENTE, Amassado.Zona.TRASEIRA}) {
				boolean frente = z == Amassado.Zona.FRENTE;
				// a ponta de cada canto (o menor z da frente, o maior da traseira), em cada forma
				double[][] ponta = new double[Amassado.formas(z)][3];
				for (double[] p : ponta) {
					java.util.Arrays.fill(p, frente ? Double.MAX_VALUE : -Double.MAX_VALUE);
				}
				for (JsonElement e : json.getAsJsonArray("elements")) {
					JsonObject el = e.getAsJsonObject();
					int f = formaDoGrupo(grupos.getOrDefault(el.get("uuid").getAsString(), ""), z.nome());
					String nome = el.get("name").getAsString();
					float[] de = numeros(el, "from");
					float[] ate = numeros(el, "to");
					// o para-choque (e a placa, presa nele), os adesivos (planos) e as peças finas aparadas não marcam a ponta
					if (f < 0 || nome.startsWith("para_choque") || nome.startsWith("placa__") || de[2] == ate[2] || ate[0] - de[0] <= 1.01) {
						continue;
					}
					double t = ((de[0] + ate[0]) / 2 + meio) / (2 * meio);
					int canto = t < 0.36 ? 0 : t < 0.64 ? 1 : 2;
					ponta[f][canto] = frente ? Math.min(ponta[f][canto], de[2]) : Math.max(ponta[f][canto], ate[2]);
				}
				for (int f = 1; f < Amassado.formas(z); f++) {
					for (int canto = 0; canto < 3; canto++) {
						if (!tipo.temForma(z, f) || Math.abs(ponta[0][canto]) > 1e6 || Math.abs(ponta[f][canto]) > 1e6) {
							continue;
						}
						double recuo = frente ? ponta[f][canto] - ponta[0][canto] : ponta[0][canto] - ponta[f][canto];
						assertEquals(tipo.recuo(z, f, canto), recuo, 0.05, tipo + " " + z + " forma " + f + " canto " + canto);
					}
				}
			}
			if (tipo.frenteReta) {
				// ⛑ 07/10/2026 — a frente reta batida não recua (lab/amassados.py, frente_reta): toda forma mostra o para-choque
				// fora do lugar (pendurado, no chão ou dobrado em V), um cubo girado
				boolean[] fora = new boolean[Amassado.formas(Amassado.Zona.FRENTE)];
				for (JsonElement e : json.getAsJsonArray("elements")) {
					JsonObject el = e.getAsJsonObject();
					int f = formaDoGrupo(grupos.getOrDefault(el.get("uuid").getAsString(), ""), "frente");
					if (f > 0 && el.get("name").getAsString().startsWith("para_choque_f") && el.has("rotation")) {
						for (JsonElement v : el.getAsJsonArray("rotation")) {
							fora[f] |= Math.abs(v.getAsFloat()) > 1e-3;
						}
					}
				}
				for (int f = 1; f < fora.length; f++) {
					assertTrue(fora[f], tipo + ": a frente reta na forma " + f + " sem o para-choque fora do lugar");
				}
				conferirOAvanco(tipo, json, grupos);
			} else {
				for (int f = 0; f < Amassado.formas(Amassado.Zona.FRENTE); f++) {
					assertEquals(0, tipo.avanco(f), tipo + ": o avanço fora da frente reta");
				}
			}
			// o teto: o alto do teto afundado e do torto
			double[] alto = new double[Amassado.formas(Amassado.Zona.TETO)];
			for (JsonElement e : json.getAsJsonArray("elements")) {
				JsonObject el = e.getAsJsonObject();
				int f = formaDoGrupo(grupos.getOrDefault(el.get("uuid").getAsString(), ""), "teto");
				float[] ate = numeros(el, "to");
				float[] de = numeros(el, "from");
				if (f >= 0 && de[1] != ate[1]) {
					alto[f] = Math.max(alto[f], ate[1]);
				}
			}
			if (tipo.temForma(Amassado.Zona.TETO, Amassado.AFUNDADO)) {
				assertEquals(tipo.afundaTeto, alto[0] - alto[Amassado.AFUNDADO], 0.05, tipo + ": o teto afundado");
				assertEquals(1, alto[0] - alto[Amassado.TETO_E], 0.05, tipo + ": o teto torto");
			}
		}
	}

	/**
	 * ⛑ 07/10/2026 (a revisão do M4A1c) — o VAGÃO DO METRÔ não passa da caixa da colisão em nenhuma forma: a trava do lugar
	 * (VagoesDoMetro.Vao) confere a caixa (com a PELE em cima) contra o vão do metrô, a 0,0625 da borda da plataforma, e os
	 * outros tipos podem passar dela por desenho (asMedidasBatemComOsModelosDoBlockbench). Os cantos girados de todo elemento
	 * de todo grupo (as formas amassadas, os acessórios, os adesivos; menos os engates, que são o passo): de lado e nas pontas,
	 * dentro da caixa; em cima, até a PELE (o vinco do teto leve, um adesivo a 0,3 px da chapa). Antes, a cornija do teto leve
	 * girava para fora (24 px) e a tinta raspada ficava a 23,3 px.
	 */
	@Test
	void oVagaoDoMetroNaoPassaDaCaixaEmNenhumaForma() throws IOException {
		TipoDeCarro tipo = TipoDeCarro.VAGAO_DO_METRO;
		JsonObject json = modelo(tipo);
		Map<String, String> grupos = grupoDeCadaElemento(json);
		double meio = tipo.largura / 2.0;
		double ponta = tipo.comprimento / 2.0;
		double alto = tipo.alturaMaxima();
		double pele = VagoesDoMetro.PELE * 16;
		double[] maior = new double[3];
		int elementos = 0;
		for (JsonElement e : json.getAsJsonArray("elements")) {
			JsonObject el = e.getAsJsonObject();
			if (grupos.getOrDefault(el.get("uuid").getAsString(), "carro").equals("engates")) {
				continue;
			}
			elementos++;
			String nome = grupos.get(el.get("uuid").getAsString()) + "/" + el.get("name").getAsString();
			for (double[] p : cantosGirados(el)) {
				maior[0] = Math.max(maior[0], Math.abs(p[0]));
				maior[1] = Math.max(maior[1], p[1]);
				maior[2] = Math.max(maior[2], Math.abs(p[2]));
				assertTrue(Math.abs(p[0]) <= meio + 1e-3, nome + ": passa do lado (" + Math.abs(p[0]) + " px)");
				assertTrue(Math.abs(p[2]) <= ponta + 1e-3, nome + ": passa da ponta (" + Math.abs(p[2]) + " px)");
				assertTrue(p[1] <= alto + pele + 1e-3, nome + ": passa do alto (" + p[1] + " px)");
			}
		}
		assertTrue(elementos > 1000, "os elementos: " + elementos);
		System.out.printf("[medida] o vagão do metrô, %d elementos de todas as formas: até %.2f px de lado, %.2f px na ponta e %.2f px de alto (a caixa: "
				+ "%.1f, %.1f e %.1f)%n", elementos, maior[0], maior[2], maior[1], meio, ponta, alto);
	}

	/** Os grupos do .bbmodel pelo nome (percorrendo o "outliner"). */
	private static Map<String, JsonObject> gruposPorNome(JsonObject json) {
		Map<String, JsonObject> saida = new TreeMap<>();
		List<JsonObject> pilha = new ArrayList<>();
		for (JsonElement g : json.getAsJsonArray("outliner")) {
			pilha.add(g.getAsJsonObject());
		}
		while (!pilha.isEmpty()) {
			JsonObject g = pilha.remove(pilha.size() - 1);
			saida.put(g.get("name").getAsString(), g);
			for (JsonElement f : g.getAsJsonArray("children")) {
				if (f.isJsonObject()) {
					pilha.add(f.getAsJsonObject());
				}
			}
		}
		return saida;
	}

	@Test
	void asFolhasDaPortaDoOnibusDobramParaDentro() throws IOException {
		// ⛑ 07/10/2026 — o dono: a porta do ônibus abria como a de um carro, "enquanto um ônibus normalmente abre para
		// dentro, em duas partes". Cada folha aberta gira o TipoDeCarro.giroDaFolha em Y no modelo; a conta do jogo (o X
		// invertido: o ponto a (dx, dz) da dobradiça vai para (cos·dx - sen·dz, sen·dx + cos·dz) no gerador) leva os
		// cantos da folha para dentro do veículo, sem sair do vão da porta, e as duas folhas não se cruzam
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			JsonObject json = modelo(tipo);
			Map<String, JsonObject> porNome = gruposPorNome(json);
			assertEquals(tipo.portasDobraveis, porNome.containsKey("porta_direita_f0"), tipo + ": as folhas das portas");
			if (!tipo.portasDobraveis) {
				continue;
			}
			Map<String, String> grupos = grupoDeCadaElemento(json);
			for (String porta : new String[] {"porta_esquerda", "porta_direita"}) {
				double vao0 = Double.MAX_VALUE;
				double vao1 = -Double.MAX_VALUE;
				double[][] aberta = new double[2][];
				List<Double> zs = new ArrayList<>();
				for (int folha = 0; folha < 2; folha++) {
					String nome = porta + "_f" + folha;
					float[] o = new float[3];
					for (int i = 0; i < 3; i++) {
						o[i] = porNome.get(nome).getAsJsonArray("origin").get(i).getAsFloat();
					}
					double ang = TipoDeCarro.giroDaFolha(folha);
					double cos = Math.cos(ang);
					double sen = Math.sin(ang);
					double maisDentro = Double.MAX_VALUE;
					aberta[folha] = new double[] {Double.MAX_VALUE, -Double.MAX_VALUE};
					int pecas = 0;
					for (JsonElement e : json.getAsJsonArray("elements")) {
						JsonObject el = e.getAsJsonObject();
						String g = grupos.getOrDefault(el.get("uuid").getAsString(), "");
						// as peças da folha na forma normal (as do lado amassado giram junto, por desenho)
						if (!(g.equals(nome) || g.startsWith(nome + "__")) || !normal(g)) {
							continue;
						}
						pecas++;
						float[] de = numeros(el, "from");
						float[] ate = numeros(el, "to");
						vao0 = Math.min(vao0, de[2]);
						vao1 = Math.max(vao1, ate[2]);
						for (float x : new float[] {de[0], ate[0]}) {
							for (float z : new float[] {de[2], ate[2]}) {
								double dx = x - o[0];
								double dz = z - o[2];
								double xa = o[0] + cos * dx - sen * dz;
								double za = o[2] + sen * dx + cos * dz;
								assertTrue(Math.abs(xa) <= Math.abs(o[0]) + 0.5, tipo + " " + nome + ": um canto da folha aberta sai do veículo (x " + xa + ")");
								maisDentro = Math.min(maisDentro, Math.abs(xa));
								aberta[folha][0] = Math.min(aberta[folha][0], za);
								aberta[folha][1] = Math.max(aberta[folha][1], za);
								zs.add(za);
							}
						}
					}
					assertTrue(pecas > 3, tipo + " " + nome + ": a folha sem peças");
					assertTrue(maisDentro < Math.abs(o[0]) - 6, tipo + " " + nome + ": a folha aberta não entra no veículo (" + maisDentro + ")");
				}
				for (double z : zs) {
					assertTrue(z >= vao0 - 0.5 && z <= vao1 + 0.5, tipo + " " + porta + ": a folha aberta sai do vão (z " + z + ")");
				}
				assertTrue(aberta[0][1] < aberta[1][0], tipo + " " + porta + ": as duas folhas abertas se cruzam");
			}
		}
	}

	/**
	 * ⛑ 07/10/2026 (a revisão) — o que a frente reta batida solta (o para-choque no chão ou pendurado, a grade pendurada,
	 * a aba da chapa) passa da ponta, e a caixa da colisão tem de contar (o para-choque no chão passava 21 px da frente
	 * do ônibus, e a fila, a Pegada e o mobiliário não o viam). Os cantos de cada cubo de volume da forma, girados como o
	 * Blockbench e o jogo giram: o TipoDeCarro.avanco diz quanto passa e até que altura (arredondados para cima), e a
	 * caixa da frente chega lá.
	 */
	private static void conferirOAvanco(TipoDeCarro tipo, JsonObject json, Map<String, String> grupos) {
		int formas = Amassado.formas(Amassado.Zona.FRENTE);
		double z0 = Double.MAX_VALUE;
		double[] avanco = new double[formas];
		double[] alto = new double[formas];
		List<Object[]> daFrente = new ArrayList<>();
		for (JsonElement e : json.getAsJsonArray("elements")) {
			JsonObject el = e.getAsJsonObject();
			int f = formaDoGrupo(grupos.getOrDefault(el.get("uuid").getAsString(), ""), "frente");
			float[] de = numeros(el, "from");
			float[] ate = numeros(el, "to");
			// os adesivos e os vidros (planos) não contam
			if (f < 0 || de[0] == ate[0] || de[1] == ate[1] || de[2] == ate[2]) {
				continue;
			}
			double[][] cantos = cantosGirados(el);
			if (f == 0) {
				for (double[] p : cantos) {
					z0 = Math.min(z0, p[2]);
				}
			} else {
				daFrente.add(new Object[] {f, cantos});
			}
		}
		for (Object[] par : daFrente) {
			int f = (Integer) par[0];
			double[][] cantos = (double[][]) par[1];
			double menor = Double.MAX_VALUE;
			double maior = -Double.MAX_VALUE;
			for (double[] p : cantos) {
				menor = Math.min(menor, p[2]);
				maior = Math.max(maior, p[1]);
			}
			if (z0 - menor > 0.05) {
				avanco[f] = Math.max(avanco[f], z0 - menor);
				alto[f] = Math.max(alto[f], maior);
			}
		}
		for (int f = 1; f < formas; f++) {
			String onde = tipo + " frente forma " + f + ": o avanço " + avanco[f] + " até " + alto[f] + ", a ficha " + tipo.avanco(f) + " até "
					+ tipo.altoDoAvanco(f);
			if (avanco[f] <= 0.05) {
				assertEquals(0, tipo.avanco(f), onde);
				continue;
			}
			assertTrue(tipo.avanco(f) >= avanco[f] - 0.05 && tipo.avanco(f) <= avanco[f] + 1, onde);
			assertTrue(tipo.altoDoAvanco(f) >= alto[f] - 0.05 && tipo.altoDoAvanco(f) <= alto[f] + 1, onde);
			// a caixa da frente chega até a ponta da peça solta (de rodas, com os pneus)
			double frente = Double.MAX_VALUE;
			for (double[] k : tipo.caixas(0, Amassado.com(0, Amassado.Zona.FRENTE, f), 0)) {
				frente = Math.min(frente, k[2]);
			}
			assertTrue(frente <= (z0 - avanco[f]) / 16.0 + 1e-6, onde + "; a caixa vai até " + frente * 16);
		}
	}

	/** Os oito cantos do elemento do .bbmodel, girados em volta do "origin" como o Blockbench guarda: Rz·Ry·Rx, em graus. */
	private static double[][] cantosGirados(JsonObject el) {
		float[] de = numeros(el, "from");
		float[] ate = numeros(el, "to");
		double[] r = el.has("rotation") ? new double[] {Math.toRadians(numeros(el, "rotation")[0]), Math.toRadians(numeros(el, "rotation")[1]),
				Math.toRadians(numeros(el, "rotation")[2])} : new double[3];
		float[] o = el.has("rotation") ? numeros(el, "origin") : new float[3];
		double[][] cantos = new double[8][];
		for (int i = 0; i < 8; i++) {
			double x = ((i & 1) == 0 ? de[0] : ate[0]) - o[0];
			double y = ((i & 2) == 0 ? de[1] : ate[1]) - o[1];
			double z = ((i & 4) == 0 ? de[2] : ate[2]) - o[2];
			// Rx
			double y1 = y * Math.cos(r[0]) - z * Math.sin(r[0]);
			double z1 = y * Math.sin(r[0]) + z * Math.cos(r[0]);
			// Ry
			double x2 = x * Math.cos(r[1]) + z1 * Math.sin(r[1]);
			double z2 = -x * Math.sin(r[1]) + z1 * Math.cos(r[1]);
			// Rz
			double x3 = x2 * Math.cos(r[2]) - y1 * Math.sin(r[2]);
			double y3 = x2 * Math.sin(r[2]) + y1 * Math.cos(r[2]);
			cantos[i] = new double[] {x3 + o[0], y3 + o[1], z2 + o[2]};
		}
		return cantos;
	}

	private static float[] numeros(JsonObject el, String chave) {
		float[] n = new float[3];
		for (int i = 0; i < 3; i++) {
			n[i] = el.getAsJsonArray(chave).get(i).getAsFloat();
		}
		return n;
	}

	@Test
	void aFichaGuardaOAmassado() {
		SplittableRandom r = new SplittableRandom(3);
		for (int i = 0; i < 2000; i++) {
			int a = r.nextBoolean() ? Amassado.ENCOSTADO : 0;
			int[] formas = new int[5];
			for (Amassado.Zona z : Amassado.Zona.values()) {
				formas[z.ordinal()] = r.nextInt(Amassado.formas(z));
				a = Amassado.com(a, z, formas[z.ordinal()]);
			}
			for (Amassado.Zona z : Amassado.Zona.values()) {
				assertEquals(formas[z.ordinal()], Amassado.forma(a, z), "a forma de " + z);
			}
			assertEquals((a & Amassado.ENCOSTADO) != 0, Amassado.encostado(a));
		}
	}

	/** Os carros de rodovia, rua, avenida e lote que os testes já montam. */
	private static List<Carro> muitosCarros(List<Carro> deEstrada, List<Carro> deLote) {
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		for (int i = 0; i < 80; i++) {
			Povoado a = new Povoado(Povoados.Tipo.VILA, i * 5000, 0, 100, 10 + i);
			Povoado b = new Povoado(Povoados.Tipo.VILA, i * 5000 + 3000, 1500, 100, 1000 + i);
			deEstrada.addAll(Frota.sortear(POVOADOS.trecho(a, b), g, d));
		}
		for (int i = 0; i < 120; i++) {
			Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 77 + i);
			Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 400, 0, 177 + i);
			g.fixarAltura(a, 68);
			g.fixarAltura(b, 68);
			deEstrada.addAll(Frota.sortear(i % 3 == 0 ? Povoados.avenida(a, b) : Povoados.rua(a, b), g, d));
		}
		SplittableRandom r = new SplittableRandom(5);
		Predio.Tipo[] tipos = {Predio.Tipo.ESTACIONAMENTO, Predio.Tipo.MERCADO, Predio.Tipo.SHOPPING, Predio.Tipo.POSTO};
		for (int i = 0; i < 320; i++) {
			Predio.Tipo tipo = tipos[i % tipos.length];
			Predio.Frente frente = Predio.Frente.values()[r.nextInt(4)];
			Predio p = tipo == Predio.Tipo.POSTO ? lote(tipo, 18 + r.nextInt(9), 16 + r.nextInt(5), frente, r.nextLong())
					: lote(tipo, 20 + r.nextInt(21), 20 + r.nextInt(21), frente, r.nextLong());
			deLote.addAll(Vagas.sortear(p, Arquiteto.projetar(p, List.of())));
		}
		List<Carro> todos = new ArrayList<>(deEstrada);
		todos.addAll(deLote);
		return todos;
	}

	@Test
	void osAmassadosVariamSemCaraDePadrao() {
		List<Carro> deEstrada = new ArrayList<>();
		List<Carro> deLote = new ArrayList<>();
		List<Carro> todos = muitosCarros(deEstrada, deLote);
		int amassados = 0;
		int pesados = 0;
		Map<String, Integer> combinacoes = new TreeMap<>();
		for (Carro c : deEstrada) {
			if (Amassado.algum(c.amassado())) {
				amassados++;
			}
			boolean pesado = false;
			for (Amassado.Zona z : Amassado.Zona.values()) {
				pesado |= Amassado.pesado(c.amassado(), z);
			}
			pesados += pesado ? 1 : 0;
		}
		int lote = 0;
		for (Carro c : deLote) {
			lote += Amassado.algum(c.amassado()) ? 1 : 0;
		}
		int comAlgum = 0;
		for (Carro c : todos) {
			int zonas = 0;
			for (Amassado.Zona z : Amassado.Zona.values()) {
				int f = c.amassado(z);
				if (f != 0) {
					zonas++;
					combinacoes.merge(z.nome() + "_" + f, 1, Integer::sum);
				}
			}
			comAlgum += zonas > 0 ? 1 : 0;
			assertTrue(zonas < 5, "as cinco zonas amassadas: " + c);
			if (c.capotado()) {
				assertTrue(c.amassado(Amassado.Zona.TETO) != 0, "capotado com o teto inteiro: " + c);
			}
		}
		System.out.printf("[medida] amassados: %d de %d carros de estrada (%.0f%%), %d pesados (%.0f%%); nos lotes %d de %d (%.0f%%); formas %s%n", amassados,
				deEstrada.size(), 100.0 * amassados / deEstrada.size(), pesados, 100.0 * pesados / deEstrada.size(), lote, deLote.size(),
				100.0 * lote / deLote.size(), combinacoes);
		assertTrue(amassados > deEstrada.size() * 0.15 && amassados < deEstrada.size() * 0.40, "amassados na estrada: " + amassados);
		assertTrue(pesados > deEstrada.size() * 0.04 && pesados < deEstrada.size() * 0.20, "pesados na estrada: " + pesados);
		assertTrue(lote > deLote.size() * 0.04 && lote < deLote.size() * 0.20, "amassados nos lotes: " + lote);
		for (Amassado.Zona z : Amassado.Zona.values()) {
			for (int f = 1; f < Amassado.formas(z); f++) {
				// a frente na forma do poste é a do batido no poste (NoPoste, 07/10/2026)
				assertTrue(combinacoes.containsKey(z.nome() + "_" + f), "a forma " + z.nome() + "_" + f + " nunca aparece: " + combinacoes);
			}
		}
		for (Map.Entry<String, Integer> e : combinacoes.entrySet()) {
			assertTrue(e.getValue() < comAlgum * 0.3, "uma forma em mais de 30% dos amassados: " + e);
		}
	}

	@Test
	void asCoerenciasDoAmassado() {
		List<Carro> todos = muitosCarros(new ArrayList<>(), new ArrayList<>());
		// a frente dos compridos: de rodas com os pneus, só com os aros, sem as rodas e virados; a batida e a do poste
		Map<String, Integer> frentes = new TreeMap<>();
		for (Carro c : todos) {
			int a = c.amassado();
			if (c.tipo().frenteReta) {
				String jeito = !c.deRodas() ? "virado" : c.rodas() == 0 ? "pneus" : c.rodas() == 1 ? "aros" : "sem_rodas";
				int f = c.amassado(Amassado.Zona.FRENTE);
				frentes.merge(jeito + (f == Amassado.NADA ? "" : f == Amassado.POSTE ? "_poste" : "_batida"), 1, Integer::sum);
			}
			// (no ônibus as duas portas ficam à direita: TipoDeCarro.ladoDaPorta)
			assertFalse(c.portaAberta() == 0 && Amassado.pesado(a, c.tipo().ladoDaPorta(0)), "a porta esquerda aberta no lado amassado: " + c);
			assertFalse(c.portaAberta() == 1 && Amassado.pesado(a, c.tipo().ladoDaPorta(1)), "a porta direita aberta no lado amassado: " + c);
			assertFalse(c.portaAberta() == 2 && Amassado.pesado(a, Amassado.Zona.TRASEIRA), "o porta-malas aberto na traseira amassada: " + c);
			assertFalse(c.vidro() == 0 && c.amassado(Amassado.Zona.TETO) == Amassado.AFUNDADO, "o vidro inteiro no teto afundado: " + c);
			// ⛑ 07/10/2026 (a revisão) — o para-choque solto da frente reta (pendurado ou no chão) só no veículo de rodas no
			// chão, com os pneus ou os aros: o virado e o sem rodas ficam com a frente do poste (Amassado.frenteSemChao)
			int frente = c.amassado(Amassado.Zona.FRENTE);
			assertFalse(c.tipo().frenteReta && (!c.deRodas() || c.rodas() == 2) && frente != Amassado.NADA && frente != Amassado.POSTE,
					"a frente reta virada ou sem rodas com o para-choque solto: " + c);
		}
		System.out.printf("[medida] a frente dos compridos (%d veículos): %s%n", frentes.values().stream().mapToInt(Integer::intValue).sum(), frentes);
	}

	@Test
	void naFilaABatidaEncosta() {
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		int pares = 0;
		for (int i = 0; i < 80; i++) {
			Povoado a = new Povoado(Povoados.Tipo.VILA, i * 5000, 0, 100, 10 + i);
			Povoado b = new Povoado(Povoados.Tipo.VILA, i * 5000 + 3000, 1500, 100, 1000 + i);
			Trecho t = POVOADOS.trecho(a, b);
			List<Carro> lista = Frota.sortear(t, g, d);
			for (int k = 0; k + 1 < lista.size(); k++) {
				Carro c = lista.get(k);
				Carro o = lista.get(k + 1);
				if (c.fila() == 0 || o.fila() == 0 || !Amassado.encostado(c.amassado()) || !Amassado.encostado(o.amassado())) {
					continue;
				}
				double[] dir = Povoados.direcaoNaEstacao(t, Povoados.posicao(t, o.x(), o.z()).estacao());
				double vao = Frota.alcance(o, dir)[0] - Frota.alcance(c, dir)[1];
				assertTrue(vao > -0.05, "os da fila se sobrepõem: " + vao + "\n" + c + "\n" + o);
				if (vao < 0.15) {
					pares++;
					// quem bateu: a frente do de trás e a traseira do da frente (o sentido diz quem está atrás)
					boolean temFrente = c.amassado(Amassado.Zona.FRENTE) != 0 || o.amassado(Amassado.Zona.FRENTE) != 0;
					boolean temTraseira = c.amassado(Amassado.Zona.TRASEIRA) != 0 || o.amassado(Amassado.Zona.TRASEIRA) != 0;
					// a moto e a bicicleta não amassam: o par delas pode ficar só encostado (o ônibus e o caminhão amassam a
					// frente desde 07/10/2026: a frente reta)
					boolean podem = c.tipo().temForma(Amassado.Zona.FRENTE, Amassado.LEVE) || o.tipo().temForma(Amassado.Zona.FRENTE, Amassado.LEVE);
					assertTrue(temFrente || temTraseira || !podem, "o par encostado sem amassado na ponta: " + c + " e " + o);
				}
			}
		}
		System.out.printf("[medida] pares encostados nas filas de 80 rodovias: %d%n", pares);
		assertTrue(pares > 3, "nenhum engavetamento: " + pares);
	}

	@Test
	void naMetropoleOOnibusParaNoPontoENenhumCarroFicaNoMobiliario() {
		// a metrópole do SinalizacaoTest (raio 460, sal 91): os carros das ruas com as reservas e os pontos de ônibus
		Povoados sal = new Povoados(91, (x, z) -> false);
		Povoado metro = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		Trecho rodovia = sal.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), metro);
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		Desgaste d = new Desgaste(sal);
		PlantaDaMetropole planta = PlantaDaMetropole.de(metro, sal, g, List.of(rodovia), new double[] {25, 25, 25, 25});
		Sinalizacao sinais = Sinalizacao.daMetropole(planta, sal, g, d, List.of(rodovia));
		Frota.Cidade cidade = new Frota.Cidade(metro.semente(), true);
		int carros = 0;
		int pontos = 0;
		int onibusNoPonto = 0;
		int tirados = 0;
		Set<Integer> coresDosOnibus = new HashSet<>();
		for (Trecho rua : planta.ruas()) {
			List<double[]> reservas = sinais.reservas(rua);
			List<Sinalizacao.Ponto> ponto = sinais.pontosDeOnibus(rua);
			pontos += ponto.size();
			List<Carro> sem = Frota.sortear(rua, g, d, cidade);
			List<Carro> com = Frota.sortear(rua, g, d, cidade, reservas, ponto);
			tirados += Math.max(0, sem.size() - com.size());
			for (Carro c : com) {
				carros++;
				boolean noPonto = false;
				if (c.tipo() == TipoDeCarro.ONIBUS) {
					coresDosOnibus.add(c.cor() & 0xF0F0F0);
					Povoados.Posicao p = Povoados.posicao(rua, c.x(), c.z());
					for (Sinalizacao.Ponto pt : ponto) {
						if (Math.abs(p.estacao() - pt.estacao() - pt.comprimento() / 2.0) < 1.1 && Math.signum(p.lado()) == pt.lado()) {
							onibusNoPonto++;
							noPonto = true;
						}
					}
				}
				// o ônibus do ponto fica ao lado do abrigo de propósito
				assertTrue(noPonto || !Frota.encosta(c, rua, reservas), "carro em cima do mobiliário: " + c);
			}
		}
		System.out.printf("[medida] metrópole de raio 460: %d carros nas ruas, %d pontos de ônibus, %d ônibus parados no ponto, %d carros a menos (o mobiliário e o ônibus)%n",
				carros, pontos, onibusNoPonto, tirados);
		// o veículo na frente do prédio dele: o tipo certo, no meio-fio da rua da fachada, sem encostar em ninguém
		Map<String, Integer> naFrente = new TreeMap<>();
		Map<String, Integer> predios = new TreeMap<>();
		// (cada prédio da metrópole em 40 sorteios: a semente muda, o lugar fica)
		Map<String, List<Carro>> daRua = new java.util.HashMap<>();
		for (Predio p0 : planta.predios()) {
			if (!NaFrente.temCarros(p0.tipo())) {
				continue;
			}
			for (int k = 0; k < 40; k++) {
				Predio p = new Predio(p0.tipo(), p0.x0(), p0.z0(), p0.x1(), p0.z1(), p0.andares(), p0.piso(), p0.estilo(), p0.frente(), p0.estado(),
						p0.semente() ^ (k * 0x9E37_79B9_7F4A_7C15L));
				predios.merge(p.tipo().name(), 1, Integer::sum);
				for (Carro c : NaFrente.sortear(p, planta.ruas(), g, d, t -> cidade,
						t -> daRua.computeIfAbsent(Long.toString(t.semente()), x -> Frota.sortear(t, g, d, cidade, sinais.reservas(t), sinais.pontosDeOnibus(t))),
						sinais::reservas)) {
					naFrente.merge(p.tipo().name() + ":" + c.tipo().nome(), 1, Integer::sum);
					int[] m = NaFrente.fachada(p);
					assertTrue(Math.hypot(c.x() - m[0], c.z() - m[1]) < 14, "longe da fachada: " + c + " de " + p);
					assertFalse(p.contem((int) Math.floor(c.x()), (int) Math.floor(c.z())), "dentro do lote: " + c);
				}
			}
		}
		System.out.printf("[medida] na frente dos prédios da metrópole (40 sorteios de cada): %s, de %s%n", naFrente, predios);
		assertTrue(naFrente.getOrDefault("DELEGACIA:policia", 0) > predios.getOrDefault("DELEGACIA", 0) * 0.08, "viaturas nas delegacias: " + naFrente);
		assertTrue(naFrente.getOrDefault("HOSPITAL:ambulancia", 0) > predios.getOrDefault("HOSPITAL", 0) * 0.08, "ambulâncias nos hospitais: " + naFrente);
		assertTrue(naFrente.getOrDefault("ESCOLA:onibus", 0) > predios.getOrDefault("ESCOLA", 0) * 0.05, "escolares nas escolas: " + naFrente);
		assertTrue(pontos > 20, "pontos de ônibus: " + pontos);
		assertTrue(onibusNoPonto > 0 && onibusNoPonto < pontos * 0.35, "ônibus no ponto: " + onibusNoPonto + " de " + pontos);
		assertTrue(carros > 200, "carros nas ruas da metrópole: " + carros);
	}

	/**
	 * O quanto os pontos de contato (as rodas, ou os cantos da lataria) ficam acima do asfalto debaixo deles (blocos;
	 * negativo: enterrados): {o mais alto, o mais baixo}, ou {-MAX, MAX} se o veículo não se apoia neles.
	 */
	private static double[] folgaDasRodas(Carro c, Trecho t, Greide g, Desgaste d) {
		double maior = -Double.MAX_VALUE;
		double menor = Double.MAX_VALUE;
		double[] f = Frota.folgas(c, t, g, d);
		if (f != null) {
			for (double v : f) {
				if (!Double.isNaN(v)) {
					maior = Math.max(maior, v);
					menor = Math.min(menor, v);
				}
			}
		}
		return new double[] {maior, menor};
	}

	@Test
	void asRodasEncostamNoAsfalto() {
		// ⛑ 07/10/2026 — o dono: o ônibus da avenida "parece estar levitando", a roda traseira fora do asfalto. O asfalto
		// sobe em degraus de meio bloco; o veículo comprido apoiado no degrau mais alto ficava com a outra ponta no ar
		Povoados sal = new Povoados(91, (x, z) -> false);
		Povoado metro = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		Trecho rodovia = sal.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), metro);
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		Desgaste d = new Desgaste(sal);
		PlantaDaMetropole planta = PlantaDaMetropole.de(metro, sal, g, List.of(rodovia), new double[] {25, 25, 25, 25});
		Frota.Cidade cidade = new Frota.Cidade(metro.semente(), true);
		Map<String, int[]> porTipo = new TreeMap<>();
		int total = 0;
		int noAr = 0;
		double pior = 0;
		Carro oPior = null;
		for (Trecho rua : planta.ruas()) {
			for (Carro c : Frota.sortear(rua, g, d, cidade)) {
				if (!Frota.temSuspensao(c) || Frota.naLataria(c)) {
					continue;
				}
				double[] f = folgaDasRodas(c, rua, g, d);
				if (f[0] == -Double.MAX_VALUE) {
					continue;
				}
				int[] n = porTipo.computeIfAbsent(c.tipo().nome(), k -> new int[2]);
				n[0]++;
				if (f[0] > Frota.FOLGA_MAXIMA) {
					n[1]++;
				}
				assertTrue(f[1] > -0.02, "uma roda dentro do asfalto: " + c);
				total++;
				noAr += f[0] > Frota.FOLGA_MAXIMA ? 1 : 0;
				if (f[0] > pior) {
					pior = f[0];
					oPior = c;
				}
			}
		}
		StringBuilder s = new StringBuilder();
		porTipo.forEach((k, v) -> s.append(k).append(' ').append(v[1]).append('/').append(v[0]).append(", "));
		System.out.printf("[medida] na metrópole, veículos com uma roda a mais de %.2f bloco do asfalto, por tipo (no ar/de rodas): %s a pior %.2f bloco: %s%n",
				Frota.FOLGA_MAXIMA, s, pior, oPior);
		assertTrue(noAr < total * 0.05, "veículos com uma roda no ar: " + noAr + " de " + total);
		assertTrue(pior < 0.35, "a roda mais no ar: " + pior);
	}

	@Test
	void oBatidoNaSubidaApoiaAsQuatroRodas() {
		// ⛑ 06/10/2026, a revisão: com o sinal da rolagem trocado, o batido de lado para a subida ficava com uma roda
		// no ar. A rua norte-sul sobe de 68 a 78 em 120: os quatro cantos de baixo seguem o plano da rua
		Greide g = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		int conferidos = 0;
		int noAr = 0;
		for (int i = 0; i < 400; i++) {
			Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 500 + i);
			Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 120, 0, 600 + i);
			g.fixarAltura(a, 68);
			g.fixarAltura(b, 78);
			Trecho rua = Povoados.rua(a, b);
			for (Carro c : Frota.sortear(rua, g, d)) {
				// a moto e a bicicleta ficam inclinadas no descanso, de propósito
				if (!Frota.temSuspensao(c) || Frota.naLataria(c) || Math.abs(Math.sin(Math.toRadians(c.rumo()))) < 0.5) {
					continue;
				}
				// ⛑ 07/10/2026: a rua sobe em degraus de meio bloco, e o batido torto se apoia nas rodas, de um degrau ou de
				// dois: nenhuma roda entra no asfalto, e quase todas encostam
				double[] f = folgaDasRodas(c, rua, g, d);
				assertTrue(f[1] > -0.02, "uma roda dentro do asfalto (" + f[1] + "): " + c);
				assertTrue(f[0] <= 0.35, "uma roda no ar (" + f[0] + "): " + c);
				noAr += f[0] > Frota.FOLGA_MAXIMA ? 1 : 0;
				conferidos++;
			}
		}
		assertTrue(conferidos > 5, "batidos de lado na subida: " + conferidos);
		assertTrue(noAr <= conferidos * 0.1, "batidos com uma roda no ar: " + noAr + " de " + conferidos);
	}
}
