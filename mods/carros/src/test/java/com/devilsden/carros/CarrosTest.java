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
		return new Carro(tipo, 100.5, 200.5, 70, rumo, 0, capotado ? 180 : 0, Postura.Apoio.CHAO, 0xA8AAAC, 1, 0, 0, -1, -1, 0, 1);
	}

	@Test
	void oCarroOcupaOsBlocosDeleComACabineMaisAlta() {
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			for (float rumo : new float[] {0, 90, 180, 270, 37}) {
				List<Pegada.Celula> celulas = Pegada.celulas(carro(tipo, rumo, false));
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
				assertTrue(colunas.size() >= area * 0.8 && colunas.size() <= area * 2.2, tipo + " " + rumo + ": " + colunas.size() + " colunas para " + area);
				// a cabine passa de um bloco de altura; o teto, em oitavos, é a altura maior do tipo
				assertEquals((int) Math.ceil(tipo.alturaMaxima() / 2.0), maisAlta, tipo + " " + rumo);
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
				// o topo do asfalto no chão plano de 68: o bloco inteiro (69) ou a laje (68,5), conforme o
				// greide caia em 68 ou em 67,999... (a Estrada usa a mesma regra do meio bloco); o virado se
				// apoia na lateral, no teto ou no barranco, e o chão de referência é outro
				if (c.deRodas() && c.apoio() == Postura.Apoio.CHAO) {
					assertTrue(Math.abs(c.chao() - 69) < 1e-9 || Math.abs(c.chao() - 68.5) < 1e-9, "o chão do carro é o topo do asfalto: " + c.chao());
				}
				for (int j = k + 1; j < lista.size(); j++) {
					Carro o = lista.get(j);
					double dist = Math.hypot(o.x() - c.x(), o.z() - c.z());
					double minimo = (c.tipo().comprimento + o.tipo().comprimento) / 32.0;
					boolean ladoALado = Math.abs(Povoados.posicao(t, o.x(), o.z()).lado() - pos.lado()) > 2;
					assertTrue(dist >= minimo || ladoALado, "carros encostados: " + c + " e " + o);
				}
			}
		}
		System.out.printf("[medida] %.0f km de rodovia: %d carros (%.1f por km), %d em engarrafamentos, %d capotados; tipos %s%n", km, carros,
				carros / km, emFila, capotados, tipos);
		assertTrue(carros / km > 4 && carros / km < 14, "carros por km: " + carros / km);
		assertTrue(emFila > carros * 0.15, "engarrafamentos: " + emFila);
		assertTrue(capotados > 0, "nenhum capotado");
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
		for (int i = 0; i < 80; i++) {
			Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 0, 0, 500 + i);
			Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, i * 100, 120, 0, 600 + i);
			g.fixarAltura(a, 68);
			g.fixarAltura(b, 78);
			Trecho rua = Povoados.rua(a, b);
			for (Carro c : Frota.sortear(rua, g, d)) {
				// encosta no asfalto de verdade e não afunda: assentar de novo não mexe no carro
				assertEquals(c.chao(), Frota.assentar(c, rua, g, false).chao(), 1e-6, "o carro assentado: " + c);
				if (!c.deRodas()) {
					continue;
				}
				// a frente aponta para (-sen rumo, cos rumo): para +z é subir a rua (de 68 a 78)
				double paraFrente = Math.cos(Math.toRadians(c.rumo()));
				if (Math.abs(paraFrente) < 0.95) {
					continue;
				}
				// a frente (z = -L/2 do modelo) fica mais alta que a traseira quando o carro olha a subida
				Postura.Matriz m = Postura.matriz(c);
				double frente = m.noMundo(0, 0, -c.tipo().comprimento / 32.0)[1];
				double tras = m.noMundo(0, 0, c.tipo().comprimento / 32.0)[1];
				assertEquals(rampa * Math.signum(paraFrente), c.inclinacao(), 1.0, "a inclinação é a da rua: " + c);
				if (paraFrente > 0) {
					assertTrue(frente > tras, "de frente para a subida, a frente mais alta: " + c);
					subindo++;
				} else {
					assertTrue(frente < tras, "de costas para a subida, a frente mais baixa: " + c);
					descendo++;
				}
			}
		}
		assertTrue(subindo > 10 && descendo > 10, "carros nos dois sentidos: " + subindo + " e " + descendo);
	}

	@Test
	void asMedidasBatemComOsModelosDoBlockbench() throws IOException {
		for (TipoDeCarro tipo : TipoDeCarro.values()) {
			JsonObject json = JsonParser.parseString(Files.readString(MODELOS.resolve(tipo.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
			float minX = Float.MAX_VALUE;
			float maxX = -Float.MAX_VALUE;
			float minZ = Float.MAX_VALUE;
			float maxZ = -Float.MAX_VALUE;
			float maxY = 0;
			for (JsonElement e : json.getAsJsonArray("elements")) {
				JsonObject el = e.getAsJsonObject();
				minX = Math.min(minX, el.getAsJsonArray("from").get(0).getAsFloat());
				maxX = Math.max(maxX, el.getAsJsonArray("to").get(0).getAsFloat());
				minZ = Math.min(minZ, el.getAsJsonArray("from").get(2).getAsFloat());
				maxZ = Math.max(maxZ, el.getAsJsonArray("to").get(2).getAsFloat());
				maxY = Math.max(maxY, el.getAsJsonArray("to").get(1).getAsFloat());
			}
			assertEquals(tipo.largura, maxX - minX, 0.01, tipo + ": a largura");
			assertEquals(tipo.comprimento, maxZ - minZ, 0.01, tipo + ": o comprimento");
			assertEquals(tipo.alturaMaxima(), maxY, 0.01, tipo + ": a altura");
			List<String> grupos = new ArrayList<>();
			for (JsonElement g : json.getAsJsonArray("outliner").get(0).getAsJsonObject().getAsJsonArray("children")) {
				if (g.isJsonObject()) {
					grupos.add(g.getAsJsonObject().get("name").getAsString());
				}
			}
			assertTrue(grupos.containsAll(List.of("porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")), tipo + ": " + grupos);
		}
	}
}
