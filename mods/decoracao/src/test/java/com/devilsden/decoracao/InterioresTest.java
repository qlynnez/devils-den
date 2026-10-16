package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * Os móveis dos interiores (a 1ª leva da decoração, 15/10/2026; o plano, seção 5), nos prédios desenhados pelas Ruínas sem o jogo: todo
 * móvel no AR do Volume, em cima do piso, fora das entradas e da escada, um por célula; a cama inteira; o caminho das entradas aberto; a
 * densidade dentro da faixa; o mesmo resultado duas vezes; e cada ambiente da leva com os móveis dele.
 */
class InterioresTest {
	static final Tipo[] TIPOS = {Tipo.MERCADO, Tipo.FARMACIA, Tipo.LOJA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.HOSPITAL, Tipo.TORRE, Tipo.PARQUE,
			Tipo.PRACA};

	/** Um prédio do tipo, de tamanho e estado sorteados (os lotes como os das plantas: o pequeno de 8 a 13, o grande de 15 a 40). */
	static Predio predio(Tipo tipo, SplittableRandom r) {
		boolean pequeno = tipo == Tipo.LOJA || tipo == Tipo.FARMACIA || tipo == Tipo.CONVENIENCIA;
		int lx;
		int lz;
		int andares;
		switch (tipo) {
			case TORRE -> {
				lx = 22 + r.nextInt(10);
				lz = 22 + r.nextInt(10);
				andares = 8 + r.nextInt(8);
			}
			case PARQUE -> {
				lx = 24 + r.nextInt(16);
				lz = 24 + r.nextInt(16);
				andares = 0;
			}
			case PRACA -> {
				lx = 17 + r.nextInt(8);
				lz = lx;
				andares = 0;
			}
			default -> {
				lx = pequeno ? 8 + r.nextInt(6) : 15 + r.nextInt(26);
				lz = pequeno ? 10 + r.nextInt(6) : 15 + r.nextInt(26);
				andares = tipo == Tipo.HOSPITAL ? 2 + r.nextInt(5) : tipo == Tipo.LOJA && r.nextDouble() < 0.3 ? 2 : 1;
			}
		}
		return new Predio(tipo, 100, 200, 100 + lx - 1, 200 + lz - 1, andares, 70, Estilo.values()[r.nextInt(4)], Frente.values()[r.nextInt(4)],
				0.2 + 0.8 * r.nextDouble(), r.nextLong());
	}

	@Test
	void osMoveisRespeitamAsRegrasEmCadaTipo() {
		SplittableRandom r = new SplittableRandom(1510);
		Map<Ambiente, Map<Mobilia, Integer>> porAmbiente = new EnumMap<>(Ambiente.class);
		for (Tipo tipo : TIPOS) {
			int quantos = tipo == Tipo.TORRE || tipo == Tipo.HOSPITAL ? 40 : 200;
			int comMoveis = 0;
			for (int k = 0; k < quantos; k++) {
				Predio p = predio(tipo, r);
				Volume v = Arquiteto.projetar(p, List.of());
				List<Interiores.Movel> moveis = Interiores.de(p, v);
				assertEquals(moveis, Interiores.de(p, v), "o mesmo resultado duas vezes");
				if (!moveis.isEmpty()) {
					comMoveis++;
				}
				conferir(p, v, moveis, porAmbiente);
			}
			assertTrue(comMoveis >= quantos * 0.8, tipo + ": só " + comMoveis + " de " + quantos + " com móveis");
		}
		// cada ambiente da leva aparece, com os móveis que o fazem ler como ele
		exige(porAmbiente, Ambiente.ESCRITORIO, Mobilia.CADEIRA_GIRATORIA, Mobilia.ARQUIVO_DE_ACO, Mobilia.MESA_DE_BAIA, Mobilia.MESA_DE_ESCRITORIO);
		exige(porAmbiente, Ambiente.VENDINHA, Mobilia.BALCAO_COM_CAIXA, Mobilia.PRATELEIRA_DE_PAREDE, Mobilia.GELADEIRA_DE_BEBIDAS);
		exige(porAmbiente, Ambiente.MERCADO, Mobilia.GONDOLA, Mobilia.CAIXA_DE_MERCADO, Mobilia.CARRINHO_DE_COMPRAS, Mobilia.GELADEIRA_DE_BEBIDAS);
		exige(porAmbiente, Ambiente.FARMACIA, Mobilia.PRATELEIRA_DE_REMEDIOS, Mobilia.BALCAO_COM_CAIXA);
		exige(porAmbiente, Ambiente.RECEPCAO, Mobilia.CADEIRA_DE_ESPERA, Mobilia.BALCAO);
		exige(porAmbiente, Ambiente.ENFERMARIA, Mobilia.CAMA_HOSPITALAR, Mobilia.SUPORTE_DE_SORO);
		exige(porAmbiente, Ambiente.PRACA, Mobilia.BANCO_DE_PRACA, Mobilia.BALANCO, Mobilia.MESA_DE_JOGOS);
		System.out.println("[InterioresTest] os móveis por ambiente: " + porAmbiente);
	}

	private static void exige(Map<Ambiente, Map<Mobilia, Integer>> porAmbiente, Ambiente a, Mobilia... moveis) {
		Map<Mobilia, Integer> dele = porAmbiente.getOrDefault(a, Map.of());
		for (Mobilia m : moveis) {
			assertTrue(dele.getOrDefault(m, 0) > 0, a + " sem nenhum " + m + ": " + dele);
		}
	}

	private static void conferir(Predio p, Volume v, List<Interiores.Movel> moveis, Map<Ambiente, Map<Mobilia, Integer>> porAmbiente) {
		boolean aoAr = Ambiente.doTipo(p.tipo()) == Ambiente.PRACA;
		List<Comodo> comodos = aoAr ? Comodos.aoAr(v) : Comodos.de(v);
		Map<Long, Interiores.Movel> porCelula = new HashMap<>();
		for (Interiores.Movel m : moveis) {
			long chave = ((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z();
			assertTrue(porCelula.put(chave, m) == null, "dois móveis na mesma célula: " + m);
			int lx = m.x() - p.x0();
			int ly = m.y() - p.piso();
			int lz = m.z() - p.z0();
			Peca aqui = v.em(lx, ly, lz);
			assertTrue(aoAr ? !aqui.solida() : aqui == Peca.AR, "fora do ar do Volume: " + m + " em " + aqui);
			assertTrue(v.em(lx, ly - 1, lz).solida(), "voando: " + m);
			Comodo dele = null;
			for (Comodo c : comodos) {
				if (c.y == ly && c.contem(lx, lz)) {
					dele = c;
				}
			}
			assertTrue(dele != null, "fora de um cômodo: " + m);
			assertTrue(!dele.reservada[lz * v.largura + lx], "numa entrada ou perto da escada: " + m);
			if (m.estado() == Mobilia.Estado.TOMBADO) {
				assertTrue(m.mobilia().tomba, "tombado sem poder tombar: " + m);
			}
			porAmbiente.computeIfAbsent(Interiores.ambiente(p, dele), k -> new EnumMap<>(Mobilia.class)).merge(m.mobilia(), 1, Integer::sum);
		}
		// a cama: a cabeceira tem os pés à frente, no rumo dela, e o pé tem a cabeceira atrás
		for (Interiores.Movel m : moveis) {
			if (!m.mobilia().duplo()) {
				continue;
			}
			int s = m.pes() ? -1 : 1;
			int ox = m.x() + s * Comodos.DX[m.rumo()];
			int oz = m.z() + s * Comodos.DZ[m.rumo()];
			Interiores.Movel outra = porCelula.get(((long) ox << 40) ^ ((long) m.y() << 20) ^ oz);
			assertTrue(outra != null && outra.mobilia() == m.mobilia() && outra.pes() != m.pes() && outra.rumo() == m.rumo(), "a cama partida: " + m);
		}
		// o caminho e a densidade, cômodo a cômodo
		for (Comodo c : comodos) {
			int livres = 0;
			int fechados = 0;
			boolean[] passa = new boolean[c.reservada.length];
			for (int i : c.celulas) {
				Interiores.Movel m = porCelula.get(((long) (p.x0() + i % c.largura) << 40) ^ ((long) (p.piso() + c.y) << 20) ^ (p.z0() + i / c.largura));
				passa[i] = m == null || m.mobilia().passavel();
				if (passa[i]) {
					livres++;
				} else {
					fechados++;
				}
			}
			if (fechados == 0) {
				continue;
			}
			assertTrue(fechados <= Math.max(2, Math.round(c.tamanho() * Interiores.Arranjo.densidade(p.estado())) + 1),
					"denso demais: " + fechados + " em " + c.tamanho());
			Set<Integer> vistos = new HashSet<>();
			List<Integer> fila = new ArrayList<>();
			for (int i : c.celulas) {
				if (c.entrada[i] && passa[i]) {
					vistos.add(i);
					fila.add(i);
				}
			}
			if (fila.isEmpty()) {
				continue;
			}
			for (int k = 0; k < fila.size(); k++) {
				int i = fila.get(k);
				for (int d = 0; d < 4; d++) {
					int nx = i % c.largura + Comodos.DX[d];
					int nz = i / c.largura + Comodos.DZ[d];
					int ni = nz * c.largura + nx;
					if (c.contem(nx, nz) && passa[ni] && vistos.add(ni)) {
						fila.add(ni);
					}
				}
			}
			assertTrue(vistos.size() >= Interiores.CAMINHO * livres - 1e-9, "o caminho fechado: " + vistos.size() + " de " + livres);
		}
	}

	@Test
	void osTiposDaLevaTemAmbienteEOsOutrosNao() {
		for (Tipo t : new Tipo[] {Tipo.TORRE, Tipo.LOJA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.MERCADO, Tipo.FARMACIA, Tipo.HOSPITAL, Tipo.PARQUE,
				Tipo.PRACA}) {
			assertNotEquals(Ambiente.NENHUM, Ambiente.doTipo(t), t.name());
		}
		for (Tipo t : Tipo.values()) {
			// o switch sem default já obriga a linha; isto só lê todos (o tipo novo sem linha nem compila)
			Ambiente.doTipo(t);
		}
		Predio casa = predio(Tipo.MERCADO, new SplittableRandom(3));
		Predio semNada = new Predio(Tipo.CASA, casa.x0(), casa.z0(), casa.x1(), casa.z1(), 1, 70, Estilo.REBOCO, Frente.NORTE, 1, 7);
		assertTrue(Interiores.de(semNada, Arquiteto.projetar(semNada, List.of())).isEmpty(), "a casa fica para a 2ª leva");
	}

	@Test
	void oPredioMaisDestruidoTemMenosMoveisEMaisTombados() {
		SplittableRandom r = new SplittableRandom(77);
		double[] porCelula = new double[2];
		int[] tombados = new int[2];
		int[] total = new int[2];
		for (int k = 0; k < 120; k++) {
			Predio base = predio(Tipo.MERCADO, r);
			for (int e = 0; e < 2; e++) {
				Predio p = new Predio(base.tipo(), base.x0(), base.z0(), base.x1(), base.z1(), base.andares(), base.piso(), base.estilo(), base.frente(),
						e == 0 ? 0.25 : 0.95, base.semente());
				List<Interiores.Movel> m = Interiores.de(p, Arquiteto.projetar(p, List.of()));
				total[e] += m.size();
				porCelula[e] += m.size() / (double) (p.largura() * p.profundidade());
				for (Interiores.Movel x : m) {
					tombados[e] += x.estado() == Mobilia.Estado.TOMBADO ? 1 : 0;
				}
			}
		}
		assertTrue(porCelula[0] < porCelula[1], "o destruído com mais móveis por célula");
		assertTrue(tombados[0] / (double) total[0] > tombados[1] / (double) total[1], "o destruído com menos tombados");
	}
}
