package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O carro batido no poste (NoPoste, o pedido do dono de 07/10/2026): cada um encosta o meio da frente amassada no poste
 * batido dele, torto de 45 a 70 graus (NoPoste.MENOR a MAIOR), de rodas no chão, sem encostar em outro veículo nem no
 * mobiliário das ruas, e a mesma conta dá o mesmo carro. Nas rodovias do CarrosTest, na metrópole de raio 460 e nas
 * vilas do SinalizacaoTest.
 */
class NoPosteTest {
	private static final Povoados POVOADOS = new Povoados(4242, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};

	/** Um trecho com o que a Frota recebe dele. */
	private record Caso(String onde, Trecho t, Greide g, Desgaste d, Frota.Cidade cidade, List<double[]> reservas, List<Sinalizacao.Ponto> pontos,
			List<Trecho> ruas, NaCalcada.Bairro bairro) {
		/** Os carros do trecho como o daEstrada os faz (na cidade, o batido só onde o poste é da rua: NoPoste.conferir). */
		List<Carro> carros() {
			List<Carro> carros = Frota.sortear(this.t, this.g, this.d, this.cidade, this.reservas, this.pontos);
			NoPoste.conferir(this.t, this.bairro, carros);
			return carros;
		}
	}

	/** As 40 rodovias do CarrosTest, as ruas da metrópole de raio 460 e as das 13 vilas do SinalizacaoTest. */
	static List<Caso> casos() {
		List<Caso> casos = new ArrayList<>();
		Greide plano = new Greide((x, z) -> 68);
		Desgaste d = new Desgaste(POVOADOS);
		for (int i = 0; i < 40; i++) {
			Trecho t = POVOADOS.trecho(new Povoado(Povoados.Tipo.VILA, i * 5000, 0, 100, 10 + i), new Povoado(Povoados.Tipo.VILA, i * 5000 + 3000, 1500,
					100, 1000 + i));
			casos.add(new Caso("rodovia", t, plano, d, null, List.of(), List.of(), List.of(), null));
		}
		Povoados sal = new Povoados(91, (x, z) -> false);
		Povoado metro = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
		Trecho rodovia = sal.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), metro);
		Greide gm = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		Desgaste dm = new Desgaste(sal);
		PlantaDaMetropole planta = PlantaDaMetropole.de(metro, sal, gm, List.of(rodovia), PESOS);
		Sinalizacao sinais = Sinalizacao.daMetropole(planta, sal, gm, dm, List.of(rodovia));
		Frota.Cidade cidade = new Frota.Cidade(metro.semente(), true);
		NaCalcada.Bairro bairro = NaCalcada.daMetropole(planta, List.of(rodovia), sinais);
		for (Trecho t : planta.ruas()) {
			casos.add(new Caso("metrópole", t, gm, dm, cidade, sinais.reservas(t), sinais.pontosDeOnibus(t), planta.ruas(), bairro));
		}
		Povoados salDaVila = new Povoados(77, (x, z) -> false);
		Greide gv = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
		Desgaste dv = new Desgaste(salDaVila);
		for (int i = -1; i < 12; i++) {
			Povoado vila = i < 0 ? new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242)
					: new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i);
			List<Trecho> rodovias = i < 0 ? List.of(salDaVila.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), vila)) : List.of();
			PlantaDaVila pv = PlantaDaVila.de(vila, salDaVila, gv, rodovias, PESOS);
			Sinalizacao sv = Sinalizacao.daVila(pv, salDaVila, gv, dv, rodovias);
			NaCalcada.Bairro bv = NaCalcada.daVila(pv, rodovias, sv);
			for (Trecho t : pv.ruas()) {
				casos.add(new Caso("vilas", t, gv, dv, new Frota.Cidade(vila.semente(), false), sv.reservas(t), sv.pontosDeOnibus(t), pv.ruas(), bv));
			}
		}
		return casos;
	}

	@Test
	void oBatidoEncostaNoPosteSemEncostarEmNada() {
		Map<String, int[]> porLugar = new TreeMap<>();
		Map<String, Integer> tipos = new TreeMap<>();
		Map<String, Double> km = new TreeMap<>();
		int angulos = 0;
		double somaDosAngulos = 0;
		for (Caso k : casos()) {
			Trecho t = k.t();
			List<Carro> carros = k.carros();
			assertEquals(carros, k.carros(), "o mesmo trecho, os mesmos carros");
			km.merge(k.onde(), t.comprimento() / 1000, Double::sum);
			int[] n = porLugar.computeIfAbsent(k.onde(), x -> new int[3]);
			List<PostesDeLuz.Poste> batidos = new ArrayList<>();
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, k.d())) {
				if (p.estado() == PostesDeLuz.Estado.BATIDO) {
					batidos.add(p);
				}
			}
			n[0] += batidos.size();
			for (Carro c : carros) {
				if (!NoPoste.batidoNoPoste(c)) {
					continue;
				}
				n[1]++;
				tipos.merge(c.tipo().nome(), 1, Integer::sum);
				assertTrue(NoPoste.podeBater(c.tipo()), "um tipo que não bate no poste: " + c);
				assertTrue(c.deRodas(), "o batido no poste não está de rodas: " + c);
				// o meio da frente amassada (o recuo do meio da forma do poste) encosta na superfície do poste
				double r = Math.toRadians(c.rumo());
				double fx = -Math.sin(r);
				double fz = Math.cos(r);
				double frente = c.tipo().comprimento / 32.0 - Amassado.recuo(Amassado.Zona.FRENTE, Amassado.POSTE, 1) / 16.0;
				double mx = c.x() + fx * frente;
				double mz = c.z() + fz * frente;
				PostesDeLuz.Poste dele = null;
				for (PostesDeLuz.Poste p : batidos) {
					if (Math.hypot(p.x() + 0.5 - mx, p.z() + 0.5 - mz) < 0.5) {
						dele = p;
					}
				}
				assertNotNull(dele, "o batido longe de um poste batido: " + c);
				// o tronco de madeira da rede da rodovia (a atualização de variação, 17/10/2026) é mais grosso: 3 pixels de raio
				double raio = dele.feitio() == PostesDeLuz.Feitio.MADEIRA ? 3 / 16.0 : 2 / 16.0;
				assertEquals(raio, Math.hypot(dele.x() + 0.5 - mx, dele.z() + 0.5 - mz), 0.01, "a frente não encosta no poste: " + c);
				// torto de 45 a 70 graus com a rua (NoPoste.MENOR a MAIOR), o nariz para o lado do poste
				double angulo = Math.toDegrees(Math.acos(Math.min(1, Math.abs(fx * dele.dirX() + fz * dele.dirZ()))));
				assertTrue(angulo > NoPoste.MENOR - 0.5 && angulo < NoPoste.MAIOR + 0.5, "o ângulo com a rua: " + angulo);
				assertTrue(fx * dele.foraX() + fz * dele.foraZ() > 0, "o nariz para o lado de dentro: " + c);
				angulos++;
				somaDosAngulos += angulo;
				// as rodas no chão, nada em cima do mobiliário nem de outro veículo
				double[] f = Frota.folgas(c, t, k.g(), k.d());
				for (double v : f) {
					assertTrue(Double.isNaN(v) || v <= Frota.FOLGA_MAXIMA && v > -0.02, "uma roda fora do chão (" + v + "): " + c);
				}
				assertFalse(Frota.encosta(c, t, k.reservas()), "em cima do mobiliário: " + c);
				List<Carro> outros = new ArrayList<>(carros);
				outros.remove(c);
				assertFalse(NaFrente.encostaEmAlgum(c, outros), "encostado em outro veículo: " + c);
				assertEquals(dele.x(), NoPoste.poste(c)[0], "a coluna do poste, de volta do carro");
				assertEquals(dele.z(), NoPoste.poste(c)[1], "a coluna do poste, de volta do carro");
				// na cidade, o poste é da calçada da própria rua (a Estrada põe o poste nela)
				if (!k.ruas().isEmpty()) {
					Leito l = Leito.em(k.ruas(), dele.x(), dele.z());
					if (l != null && l.rua().semente() == t.semente() && l.faixa() == Leito.Faixa.CALCADA) {
						n[2]++;
					}
				}
			}
		}
		StringBuilder s = new StringBuilder();
		porLugar.forEach((onde, n) -> s.append(String.format("%s (%.0f km): %d postes batidos, %d com o carro%s; ", onde, km.get(onde), n[0], n[1],
				onde.equals("rodovia") ? "" : ", " + n[2] + " na calçada da própria rua")));
		System.out.printf("[medida] o carro batido no poste: %s ângulo médio %.0f graus; tipos %s%n", s, somaDosAngulos / Math.max(1, angulos), tipos);
		int[] rodovia = porLugar.get("rodovia");
		assertTrue(rodovia[1] > rodovia[0] * 0.3, "na rodovia, poucos postes batidos com o carro: " + rodovia[1] + " de " + rodovia[0]);
		for (String cidade : List.of("metrópole", "vilas")) {
			int[] n = porLugar.get(cidade);
			assertTrue(n[1] > n[0] * 0.3, "poucos postes batidos com o carro na " + cidade + ": " + n[1] + " de " + n[0]);
			assertEquals(n[1], n[2], "um batido com o poste fora da calçada da rua dele na " + cidade);
		}
	}

	/**
	 * O BATIDO DO POSTE QUE O MUNDO APAGOU SAI (a revisão da 1E, 17/10/2026): nas rodovias do mundo 11 perto das metrópoles (a escolha do
	 * RodoviasDeAntesTest), a Frota tem carros batidos em postes que a rede da rodovia apaga no mundo (RedeDaRodovia.apagaNoMundo: o bloqueio
	 * militar, o alcance de um sítio); o NoPoste.semPosteNoMundo tira esses e só esses.
	 * <p>
	 * ⛑ 17/10/2026 (a costura da integração da onda 1): o Frota.daEstrada o chama, logo depois do NoTrilho.conferir. A prova de que só esses
	 * carros mudaram: trecho a trecho, a Frota do mundo é a de antes da costura (o NoPoste.semConferirOMundo) menos os batidos dos postes
	 * apagados, na mesma ordem, e nenhum batido que fica encosta num poste apagado.
	 */
	@Test
	void oBatidoDoPosteQueOMundoApagouSai() {
		com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(11);
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				int a = m.raio() + 420;
				for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
					if (!t.rua() && !t.ferrovia()) {
						trechos.put(t.semente(), t);
					}
				}
			}
		}
		Frota.esquecer();
		Map<Long, List<Carro>> semConferir = NoPoste.semConferirOMundo(() -> {
			Map<Long, List<Carro>> m = new TreeMap<>();
			for (Trecho t : trechos.values()) {
				m.put(t.semente(), new ArrayList<>(Frota.daEstrada(r, t)));
			}
			return m;
		});
		Frota.esquecer();
		int batidos = 0;
		int tirados = 0;
		for (Trecho t : trechos.values()) {
			List<Carro> antes = semConferir.get(t.semente());
			List<Carro> esperada = new ArrayList<>(antes);
			NoPoste.semPosteNoMundo(r, t, esperada);
			List<Carro> carros = Frota.daEstrada(r, t);
			assertEquals(esperada, carros, "a Frota do trecho " + t.semente() + " não é a de antes da costura menos os batidos dos postes apagados");
			for (Carro c : antes) {
				if (carros.contains(c)) {
					continue;
				}
				assertTrue(NoPoste.batidoNoPoste(c), "saiu um carro que não é batido: " + c);
				tirados++;
			}
			for (Carro c : carros) {
				if (!NoPoste.batidoNoPoste(c)) {
					continue;
				}
				batidos++;
				int[] q = NoPoste.poste(c);
				for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
					if (p.estado() == PostesDeLuz.Estado.BATIDO && Math.abs(p.x() - q[0]) <= 1 && Math.abs(p.z() - q[1]) <= 1) {
						assertFalse(com.devilsden.ruinas.estrada.RedeDaRodovia.apagaNoMundo(r, p), "o carro batido num poste que o mundo apagou: " + c);
					}
				}
			}
		}
		Frota.esquecer();
		System.out.println("[medida] o batido do poste que o mundo apagou: " + tirados + " tirados, " + batidos + " batidos ficam");
		assertTrue(tirados > 0 && batidos > 100, "tirados " + tirados + ", batidos " + batidos);
	}
}
