package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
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
 * Os móveis dos interiores (a 1ª e a 2ª leva da decoração, 15/10/2026; o plano, seção 5), nos prédios desenhados pelas Ruínas sem o jogo: todo
 * móvel no AR do Volume, em cima do piso, fora das entradas e da escada, um por célula; a cama inteira; o caminho das entradas aberto; a
 * densidade dentro da faixa; o mesmo resultado duas vezes; e cada ambiente da leva com os móveis dele.
 */
class InterioresTest {
	/**
	 * A regra de antes da B4 dos ajustes da Alpha (22/11/2026: o passe final, nada dentro de nada): as provas desta classe afirmam o mundo de
	 * antes dela (as digitais, os limites, os mínimos); a prova da B4 é o NadaDentroDeNadaTest.
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaB4() {
		RegraDaSobreposicao.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaB4() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}

	/**
	 * As provas desta classe são as das frentes de antes, na regra de antes da 4S (12/11/2026: a 4S muda o hospital, a farmácia, a
	 * delegacia, o quartel, o presídio e os públicos do abrigo de mangueira; a prova dela é o Frente4STest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}

	static final Tipo[] TIPOS = {Tipo.MERCADO, Tipo.FARMACIA, Tipo.LOJA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.HOSPITAL, Tipo.TORRE, Tipo.PARQUE,
			Tipo.PRACA, Tipo.SHOPPING, Tipo.ESCOLA, Tipo.IGREJA, Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.DELEGACIA, Tipo.BOMBEIROS,
			// o comércio das cidades (16/10/2026)
			Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA};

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
			// a 2ª leva: os tamanhos do Estabelecimentos (o shopping, a escola, a igreja) e dos lotes das plantas (a casa, o edifício)
			case SHOPPING -> {
				lx = 30 + r.nextInt(11);
				lz = 32 + r.nextInt(9);
				andares = 2 + r.nextInt(2);
			}
			case ESCOLA -> {
				lx = 24 + r.nextInt(7);
				lz = 24 + r.nextInt(7);
				andares = 2 + r.nextInt(2);
			}
			case IGREJA -> {
				lx = 16 + r.nextInt(5);
				lz = 22 + r.nextInt(6);
				andares = 1;
			}
			case CASA, SOBRADO -> {
				lx = 8 + r.nextInt(6);
				lz = 10 + r.nextInt(6);
				andares = tipo == Tipo.CASA ? 1 + r.nextInt(2) : 2 + r.nextInt(3);
			}
			case EDIFICIO -> {
				lx = 14 + r.nextInt(9);
				lz = 14 + r.nextInt(9);
				andares = 4 + r.nextInt(5);
			}
			// o comércio (16/10/2026): o banco e a oficina nos lotes de casa da vila e da metrópole, a feira num quarteirão da vila
			case BANCO, OFICINA -> {
				lx = 10 + r.nextInt(11);
				lz = 10 + r.nextInt(10);
				andares = tipo == Tipo.BANCO && Math.min(lx, lz) >= 11 && r.nextBoolean() ? 2 : 1;
			}
			case FEIRA -> {
				lx = 15 + r.nextInt(14);
				lz = 15 + r.nextInt(14);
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
			int quantos = tipo == Tipo.TORRE || tipo == Tipo.HOSPITAL || tipo == Tipo.EDIFICIO || tipo == Tipo.SHOPPING ? 40 : 200;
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
		// a 2ª leva
		exige(porAmbiente, Ambiente.LOJA_DE_ROUPA, Mobilia.ARARA_DE_ROUPAS, Mobilia.MANEQUIM);
		exige(porAmbiente, Ambiente.ELETRONICOS, Mobilia.BALCAO_DE_VIDRO, Mobilia.TV_DE_TUBO);
		exige(porAmbiente, Ambiente.BAR, Mobilia.MESA_DE_BAR, Mobilia.CADEIRA_DE_PLASTICO, Mobilia.BALCAO_COM_CAIXA);
		exige(porAmbiente, Ambiente.RESTAURANTE, Mobilia.MESA_DE_RESTAURANTE, Mobilia.CADEIRA_DE_MADEIRA, Mobilia.FOGAO_INDUSTRIAL);
		exige(porAmbiente, Ambiente.LANCHONETE, Mobilia.BALCAO_COM_CAIXA, Mobilia.MESA_DE_LANCHONETE);
		exige(porAmbiente, Ambiente.SHOPPING, Mobilia.BANCO_DE_SHOPPING, Mobilia.ESCADA_ROLANTE, Mobilia.VASO_DE_PLANTA_SECA);
		exige(porAmbiente, Ambiente.PRACA_DE_ALIMENTACAO, Mobilia.MESA_DE_LANCHONETE, Mobilia.CADEIRA_DE_PLASTICO);
		exige(porAmbiente, Ambiente.ESCOLA, Mobilia.CARTEIRA, Mobilia.QUADRO_NEGRO, Mobilia.MESA_DO_PROFESSOR, Mobilia.ARMARIO_DE_ACO);
		exige(porAmbiente, Ambiente.IGREJA, Mobilia.BANCO_DE_IGREJA, Mobilia.ALTAR, Mobilia.CASTICAL);
		exige(porAmbiente, Ambiente.SALA, Mobilia.SOFA, Mobilia.TV_DE_TUBO);
		exige(porAmbiente, Ambiente.QUARTO, Mobilia.CAMA_DE_SOLTEIRO, Mobilia.CAMA_DE_CASAL, Mobilia.GUARDA_ROUPA, Mobilia.CRIADO_MUDO);
		exige(porAmbiente, Ambiente.COZINHA, Mobilia.FOGAO, Mobilia.GELADEIRA, Mobilia.PIA_DE_COZINHA);
		exige(porAmbiente, Ambiente.BANHEIRO, Mobilia.PRIVADA, Mobilia.PIA_DE_BANHEIRO);
		// a 3ª leva: a delegacia (com a cela de grade na sala grande), as celas pequenas e os bombeiros
		exige(porAmbiente, Ambiente.DELEGACIA, Mobilia.MESA_DE_ESCRITORIO, Mobilia.ARQUIVO_DE_ACO, Mobilia.ARMARIO_DE_ARMAS, Mobilia.BALCAO,
				Mobilia.GRADE_DE_CELA, Mobilia.PORTA_DE_CELA, Mobilia.BELICHE);
		exige(porAmbiente, Ambiente.BOMBEIROS, Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.MANGUEIRA_ENROLADA, Mobilia.CAPACETES_NO_GANCHO);
		// o comércio (16/10/2026): o salão da agência (a fila, a espera, os gerentes), a área dos caixas, a oficina mecânica e a feira
		exige(porAmbiente, Ambiente.AGENCIA, Mobilia.ORGANIZADOR_DE_FILA, Mobilia.CADEIRA_DE_ESPERA, Mobilia.MESA_DE_ESCRITORIO, Mobilia.ARQUIVO_DE_ACO);
		exige(porAmbiente, Ambiente.CAIXAS, Mobilia.CADEIRA_GIRATORIA, Mobilia.GAVETEIRO);
		exige(porAmbiente, Ambiente.MECANICA, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.PILHA_DE_PNEUS, Mobilia.COMPRESSOR_DE_AR, Mobilia.MOTOR_NO_CAVALETE,
				Mobilia.CARRINHO_DE_FERRAMENTAS, Mobilia.MACACO_HIDRAULICO);
		exige(porAmbiente, Ambiente.FEIRA, Mobilia.LIXO_ESPALHADO, Mobilia.CADEIRA_DE_PLASTICO);
		// a 4ª leva: a oficina do posto (e a conveniência dele), as caras novas da loja, o estoque do mercado, a enfermaria cheia e os
		// enfeites (o quadro, o vaso, a cortina)
		exige(porAmbiente, Ambiente.OFICINA, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.PILHA_DE_PNEUS, Mobilia.MACACO_HIDRAULICO,
				Mobilia.CARRINHO_DE_FERRAMENTAS);
		exige(porAmbiente, Ambiente.LAVANDERIA, Mobilia.MAQUINA_DE_LAVAR, Mobilia.CESTO_DE_ROUPA);
		exige(porAmbiente, Ambiente.CABELEIREIRO, Mobilia.BANCADA_COM_ESPELHO, Mobilia.CADEIRA_DE_CABELEIREIRO, Mobilia.SECADOR_DE_CABELO);
		exige(porAmbiente, Ambiente.DEPOSITO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.ENGRADADOS);
		exige(porAmbiente, Ambiente.ENFERMARIA, Mobilia.CAMA_HOSPITALAR, Mobilia.MONITOR_HOSPITALAR, Mobilia.BIOMBO, Mobilia.ARMARIO_DE_REMEDIOS);
		exige(porAmbiente, Ambiente.SALA, Mobilia.QUADRO_NA_PAREDE, Mobilia.CORTINA_RASGADA);
		exige(porAmbiente, Ambiente.RECEPCAO, Mobilia.QUADRO_NA_PAREDE, Mobilia.VASO_DECORATIVO);
		exige(porAmbiente, Ambiente.SHOPPING, Mobilia.VASO_DECORATIVO);
		// o posto: a loja de conveniência por dentro (a vendinha) e a oficina
		exige(porAmbiente, Ambiente.VENDINHA, Mobilia.BALCAO_COM_CAIXA, Mobilia.GELADEIRA_DE_BEBIDAS);
		System.out.println("[InterioresTest] os móveis por ambiente: " + porAmbiente);
	}

	static void exige(Map<Ambiente, Map<Mobilia, Integer>> porAmbiente, Ambiente a, Mobilia... moveis) {
		Map<Mobilia, Integer> dele = porAmbiente.getOrDefault(a, Map.of());
		for (Mobilia m : moveis) {
			assertTrue(dele.getOrDefault(m, 0) > 0, a + " sem nenhum " + m + ": " + dele);
		}
	}

	static void conferir(Predio p, Volume v, List<Interiores.Movel> moveis, Map<Ambiente, Map<Mobilia, Integer>> porAmbiente) {
		// a 3D (05/11/2026): os RESTOS do muro também são ao ar (o Comodos.aoAr)
		boolean aoAr = Ambiente.doTipo(p.tipo()) == Ambiente.PRACA || Ambiente.doTipo(p.tipo()) == Ambiente.FEIRA || Ambiente.doTipo(p.tipo()) == Ambiente.RESTOS;
		List<Comodo> comodos = Interiores.comodos(p, v);
		Ambiente[] ambientes = Interiores.ambientes(p, comodos);
		Map<Long, Interiores.Movel> porCelula = new HashMap<>();
		Set<Long> deParede = new HashSet<>();
		Set<Long> noTeto = new HashSet<>();
		for (Interiores.Movel m : moveis) {
			long chave = ((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z();
			int lx = m.x() - p.x0();
			int ly = m.y() - p.piso();
			int lz = m.z() - p.z0();
			if (m.mobilia() == Mobilia.BANDEIRINHAS && !Praca3D.noChaoDoCordao(m.variante())) {
				// a 3D (05/11/2026): o cordão das bandeirinhas no ar, no y do alto do alambrado (o Frente3DTest confere os apoios dele)
				assertTrue(!v.em(lx, ly, lz).solida(), "o cordão dentro de algo: " + m);
				continue;
			}
			if (m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO) {
				// a base 1 (a 2S, 30/10/2026): o pendurado no bloco DELE (o y é o dele), no ar do Volume com o bloco de baixo livre, debaixo
				// do teto em bloco inteiro (a face de baixo firme no mundo), um por célula
				assertTrue(noTeto.add(chave), "dois pendurados na mesma célula: " + m);
				// a base 2 (a 2A, 31/10/2026): o pendurado de parede (o painel no alto, a placa na parede), com a parede de verdade atrás na
				// altura dele e o ar no bloco dele
				if (m.mobilia().naParedeNaVariante(m.variante())) {
					assertTrue(!v.em(lx, ly, lz).solida(), "o de parede no alto dentro de algo: " + m);
					assertTrue(Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly, lz - Comodos.DZ[m.rumo()])), "o de parede no alto sem a parede atrás: " + m);
					continue;
				}
				int topo = m.mobilia().doTrilho() ? ly + 2 : ly + 1;
				assertTrue(v.em(lx, ly, lz) == Peca.AR && v.em(lx, ly - 1, lz) == Peca.AR, "o pendurado dentro de algo: " + m);
				assertTrue(InterioresDoAeroporto.tetoFirme(m.mobilia(), v.em(lx, topo, lz)), "o pendurado sem o teto firme: " + m + " em " + v.em(lx, topo, lz));
				continue;
			}
			// (a 3D, 05/11/2026: o armário aéreo caído no chão, a variante 6, é do chão)
			if (m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante())) {
				// o de parede da parte 2 (17/10/2026): no bloco de cima do piso, no ar do Volume, com a parede de verdade atrás, um por célula
				assertTrue(deParede.add(chave), "dois de parede na mesma célula: " + m);
				assertTrue(!v.em(lx, ly + 1, lz).solida(), "o de parede dentro de algo: " + m + " em " + v.em(lx, ly + 1, lz));
				assertTrue(Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly + 1, lz - Comodos.DZ[m.rumo()])), "o de parede sem a parede atrás: " + m);
				Comodo dele = null;
				Ambiente amb = null;
				for (int k = 0; k < comodos.size(); k++) {
					if (comodos.get(k).y == ly && comodos.get(k).contem(lx, lz)) {
						dele = comodos.get(k);
						amb = ambientes[k];
					}
				}
				assertTrue(dele != null && !dele.reservada[lz * v.largura + lx], "o de parede fora do cômodo ou numa entrada: " + m);
				porAmbiente.computeIfAbsent(amb, k -> new EnumMap<>(Mobilia.class)).merge(m.mobilia(), 1, Integer::sum);
				continue;
			}
			assertTrue(porCelula.put(chave, m) == null, "dois móveis na mesma célula: " + m);
			Peca aqui = v.em(lx, ly, lz);
			// a oficina do posto (a 4ª leva): o ar de dentro não é desenhado (o NADA), em cima do concreto
			boolean daOficina = aqui == Peca.NADA && v.em(lx, ly - 1, lz) == Peca.CONCRETO;
			// a 3D (05/11/2026): os pedaços a céu aberto do lote (o quintal, a quadra, o pátio, o coreto, os restos do muro) são o NADA do Volume
			// (o ar do mundo: a lição "o NADA do Volume também é ar")
			boolean aCeuAberto = false;
			for (Comodo c : comodos) {
				aCeuAberto |= c.aCeuAberto && c.y == ly && c.contem(lx, lz);
			}
			assertTrue(aoAr || aCeuAberto ? !aqui.solida() : aqui == Peca.AR || daOficina, "fora do ar do Volume: " + m + " em " + aqui);
			assertTrue(v.em(lx, ly - 1, lz).solida(), "voando: " + m);
			Comodo dele = null;
			Ambiente amb = null;
			for (int k = 0; k < comodos.size(); k++) {
				Comodo c = comodos.get(k);
				if (c.y == ly && c.contem(lx, lz)) {
					dele = c;
					amb = ambientes[k];
				}
			}
			assertTrue(dele != null, "fora de um cômodo: " + m);
			assertTrue(!dele.reservada[lz * v.largura + lx], "numa entrada ou perto da escada: " + m);
			if (m.estado() == Mobilia.Estado.TOMBADO) {
				assertTrue(m.mobilia().tomba, "tombado sem poder tombar: " + m);
			}
			if (m.mobilia().noBlocoDeCima()) {
				// o quadro (a 4ª leva) fica no bloco de cima do piso: a parede de verdade atrás DELE, não a janela que começa ali (a revisão da 2D)
				assertTrue(Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly + 1, lz - Comodos.DZ[m.rumo()])), "o quadro sem a parede atrás: " + m);
			}
			porAmbiente.computeIfAbsent(amb, k -> new EnumMap<>(Mobilia.class)).merge(m.mobilia(), 1, Integer::sum);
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
			assertTrue(ox >> 4 == m.x() >> 4 && oz >> 4 == m.z() >> 4, "o duplo atravessa a divisa de chunk (o Mobiliar não o põe): " + m);
		}
		// a B4 dos ajustes da Alpha (22/11/2026): NADA DENTRO DE NADA, como a do Frente3ITest (o de parede em cima do que passa do bloco), pela
		// caixa real de cada móvel (CaixasDaMobilia): nenhum par em que um entra no outro mais de 0,05 px, fora o de propósito (o print do dono:
		// o extintor 1 px dentro da cadeira de pressão)
		if (RegraDaSobreposicao.ativa()) {
			List<CaixasDaMobilia.Briga> brigas = CaixasDaMobilia.brigasDosMoveis(moveis);
			assertTrue(brigas.isEmpty(), () -> "objeto dentro de objeto: " + moveis.get(brigas.get(0).a()) + " x " + moveis.get(brigas.get(0).b()) + ", "
					+ brigas.get(0).px() + " px (e mais " + (brigas.size() - 1) + ")");
		}
		// o caminho e a densidade, cômodo a cômodo (a densidade do ambiente: o mercado e o galpão enchem mais, a 4ª leva)
		for (int kc = 0; kc < comodos.size(); kc++) {
			Comodo c = comodos.get(kc);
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
			assertTrue(fechados <= Math.max(2, Math.round(c.tamanho() * Interiores.Arranjo.densidade(p.estado(), ambientes[kc])) + 1),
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

	/** Os móveis de um cômodo (pelo y e pela célula). */
	static List<Interiores.Movel> doComodo(Predio p, Comodo c, List<Interiores.Movel> moveis) {
		List<Interiores.Movel> dele = new ArrayList<>();
		for (Interiores.Movel m : moveis) {
			if (m.y() - p.piso() == c.y && c.contem(m.x() - p.x0(), m.z() - p.z0())) {
				dele.add(m);
			}
		}
		return dele;
	}

	@Test
	void oMercadoCheioDeGondolasEmCorredoresComOsCaixasNaFrente() {
		// a 4ª leva (16/10/2026; a foto mostrou o mercado com pouca gôndola): o salão (o maior do térreo) com as gôndolas em corredores de
		// través da fachada e os caixas em fila perto dela; o fundo, o estoque
		SplittableRandom r = new SplittableRandom(4016);
		int saloes = 0;
		int celulas = 0;
		int gondolas = 0;
		int caixas = 0;
		int naFrente = 0;
		int deTraves = 0;
		for (int k = 0; k < 100; k++) {
			Predio p = predio(Tipo.MERCADO, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] amb = Interiores.ambientes(p, comodos);
			List<Interiores.Movel> moveis = Interiores.de(p, v);
			for (int c = 0; c < comodos.size(); c++) {
				if (amb[c] != Ambiente.MERCADO || comodos.get(c).tamanho() < 100) {
					continue;
				}
				Comodo cm = comodos.get(c);
				saloes++;
				celulas += cm.tamanho();
				int linha = Integer.MAX_VALUE;
				for (int i : cm.celulas) {
					linha = Math.min(linha, fundo(p, p.x0() + i % cm.largura, p.z0() + i / cm.largura));
				}
				int lado = switch (p.frente()) {
					case NORTE, SUL -> 1;
					case LESTE, OESTE -> 0;
				};
				for (Interiores.Movel m : doComodo(p, cm, moveis)) {
					if (m.mobilia() == Mobilia.GONDOLA) {
						gondolas++;
						deTraves += (m.rumo() & 1) == lado ? 1 : 0;
					} else if (m.mobilia() == Mobilia.CAIXA_DE_MERCADO) {
						caixas++;
						naFrente += fundo(p, m.x(), m.z()) - linha <= 5 ? 1 : 0;
					}
				}
			}
		}
		System.out.println("[InterioresTest] o mercado: " + saloes + " salões, " + gondolas + " gôndolas em " + celulas + " células ("
				+ deTraves + " de través), " + naFrente + " de " + caixas + " caixas na frente");
		assertTrue(saloes > 40, "poucos salões: " + saloes);
		assertTrue(gondolas >= celulas * 0.12, "pouca gôndola: " + gondolas + " em " + celulas);
		assertTrue(deTraves >= gondolas * 0.8, "as gôndolas fora dos corredores: " + deTraves + " de " + gondolas);
		assertTrue(caixas > saloes && naFrente >= caixas * 0.85, "os caixas longe da frente: " + naFrente + " de " + caixas);
	}

	@Test
	void aCasaPoeOBanheiroNoComodoDeUmaPortaEACozinhaPertoDaSala() {
		// a 4ª leva: o banheiro é o menor (até 12) de uma porta só, quando há um; a cozinha é o cômodo mais perto da sala
		SplittableRandom r = new SplittableRandom(4017);
		int banheiros = 0;
		int deUmaPorta = 0;
		int comCandidato = 0;
		int pares = 0;
		int perto = 0;
		for (int k = 0; k < 300; k++) {
			Predio p = predio(k % 3 == 0 ? Tipo.CASA : k % 3 == 1 ? Tipo.SOBRADO : Tipo.EDIFICIO, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] amb = Interiores.ambientes(p, comodos);
			for (int a = 0; a < comodos.size(); a++) {
				Comodo c = comodos.get(a);
				if (amb[a] == Ambiente.BANHEIRO) {
					banheiros++;
					boolean havia = false;
					for (int b = 0; b < comodos.size(); b++) {
						Comodo o = comodos.get(b);
						havia |= o.y == c.y && amb[b].daCasa() && amb[b] != Ambiente.SALA && o.tamanho() >= 4 && o.tamanho() <= 12 && o.portas == 1;
					}
					if (havia) {
						comCandidato++;
						deUmaPorta += c.portas == 1 ? 1 : 0;
					}
				}
				if (amb[a] != Ambiente.SALA) {
					continue;
				}
				for (int b = 0; b < comodos.size(); b++) {
					if (amb[b] != Ambiente.COZINHA || comodos.get(b).y != c.y) {
						continue;
					}
					pares++;
					int dc = Comodos.distancia(c, comodos.get(b));
					boolean melhor = true;
					for (int q = 0; q < comodos.size(); q++) {
						if (amb[q] == Ambiente.QUARTO && comodos.get(q).y == c.y && comodos.get(q).tamanho() >= 6) {
							melhor &= dc <= Comodos.distancia(c, comodos.get(q));
						}
					}
					perto += melhor ? 1 : 0;
				}
			}
		}
		System.out.println("[InterioresTest] a casa: " + banheiros + " banheiros; " + deUmaPorta + " de uma porta nos " + comCandidato
				+ " andares que tinham um assim; a cozinha mais perto da sala em " + perto + " de " + pares);
		assertTrue(banheiros > 50 && deUmaPorta == comCandidato, "o banheiro de mais de uma porta havendo o de uma: " + deUmaPorta + " de " + comCandidato);
		assertTrue(pares > 50 && perto == pares, "a cozinha longe da sala: " + perto + " de " + pares);
	}

	@Test
	void aEnfermariaComAsCamasEOsAparelhos() {
		// a 4ª leva (a foto mostrou o quarto vazio): a enfermaria de 20 ou mais tem uma cama a cada 12 células, no mínimo, e a cama tem o
		// soro ou o monitor ao lado
		SplittableRandom r = new SplittableRandom(4018);
		int quartos = 0;
		int celulas = 0;
		int camas = 0;
		int aparelhos = 0;
		for (int k = 0; k < 40; k++) {
			Predio p = predio(Tipo.HOSPITAL, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			// a onda 2 (a 2S, 30/10/2026): a enfermaria é a do ambiente FINAL (os setores do hospital refazem as outras salas)
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			List<Interiores.Movel> moveis = mob.moveis();
			for (int c = 0; c < comodos.size(); c++) {
				if (mob.ambientes().get(c) != Ambiente.ENFERMARIA || comodos.get(c).tamanho() < 20) {
					continue;
				}
				quartos++;
				celulas += comodos.get(c).tamanho();
				for (Interiores.Movel m : doComodo(p, comodos.get(c), moveis)) {
					camas += m.mobilia() == Mobilia.CAMA_HOSPITALAR && !m.pes() ? 1 : 0;
					aparelhos += m.mobilia() == Mobilia.SUPORTE_DE_SORO || m.mobilia() == Mobilia.MONITOR_HOSPITALAR ? 1 : 0;
				}
			}
		}
		System.out.println("[InterioresTest] a enfermaria: " + camas + " camas e " + aparelhos + " aparelhos em " + quartos + " quartos ("
				+ celulas + " células)");
		assertTrue(quartos > 50 && camas * 12 >= celulas, "poucas camas: " + camas + " em " + celulas);
		assertTrue(aparelhos >= camas * 0.7, "as camas sem o soro nem o monitor: " + aparelhos + " de " + camas);
	}

	@Test
	void osTiposDaLevaTemAmbienteEOsOutrosNao() {
		for (Tipo t : new Tipo[] {Tipo.TORRE, Tipo.LOJA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.MERCADO, Tipo.FARMACIA, Tipo.HOSPITAL, Tipo.PARQUE,
				Tipo.PRACA, Tipo.SHOPPING, Tipo.TERMINAL, Tipo.ESCOLA, Tipo.IGREJA, Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.DELEGACIA,
				Tipo.BOMBEIROS}) {
			assertNotEquals(Ambiente.NENHUM, Ambiente.doTipo(t), t.name());
		}
		// a 3ª leva: a tabela é pelo NOME (o tipo novo das Ruínas sem a linha reprova aqui, não mais na compilação)
		for (Tipo t : Tipo.values()) {
			assertTrue(Ambiente.conhecido(t.name()), t + " sem linha no Ambiente.POR_NOME");
		}
		// o presídio do M4A3 (ainda não existe no main) já tem a linha: liga sozinho quando o tipo nascer
		assertEquals(Ambiente.CELA, Ambiente.doNome("PRESIDIO"));
		assertEquals(Ambiente.NENHUM, Ambiente.doNome("NAO_EXISTE"));
	}

	@Test
	void aRecepcaoComAsCadeirasViradasParaOBalcao() {
		// o retoque da 3ª leva: cada cadeira de espera da recepção olha para o lado do balcão (o produto do rumo com o vetor até o meio dele
		// é positivo), e o balcão olha para as cadeiras
		SplittableRandom r = new SplittableRandom(1016);
		int cadeiras = 0;
		int viradas = 0;
		for (int k = 0; k < 60; k++) {
			Predio p = predio(Tipo.HOSPITAL, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] amb = Interiores.ambientes(p, comodos);
			List<Interiores.Movel> moveis = Interiores.de(p, v);
			for (int c = 0; c < comodos.size(); c++) {
				if (amb[c] != Ambiente.RECEPCAO) {
					continue;
				}
				Comodo cm = comodos.get(c);
				double bx = 0;
				double bz = 0;
				int nb = 0;
				List<Interiores.Movel> dele = new ArrayList<>();
				for (Interiores.Movel m : moveis) {
					if (m.y() - p.piso() == cm.y && cm.contem(m.x() - p.x0(), m.z() - p.z0())) {
						dele.add(m);
						if (m.mobilia() == Mobilia.BALCAO || m.mobilia() == Mobilia.BALCAO_COM_CAIXA) {
							bx += m.x();
							bz += m.z();
							nb++;
						}
					}
				}
				if (nb == 0) {
					continue;
				}
				bx /= nb;
				bz /= nb;
				for (Interiores.Movel m : dele) {
					if (m.mobilia() == Mobilia.CADEIRA_DE_ESPERA && m.estado() != Mobilia.Estado.TOMBADO) {
						cadeiras++;
						viradas += Comodos.DX[m.rumo()] * (bx - m.x()) + Comodos.DZ[m.rumo()] * (bz - m.z()) > 0 ? 1 : 0;
					}
				}
			}
		}
		assertTrue(cadeiras > 20 && viradas >= cadeiras * 0.85, "as cadeiras da recepção de costas para o balcão: " + viradas + " de " + cadeiras);
	}

	@Test
	void aCelaDeGradeFechaComAPortaAberta() {
		// a cela de grade da delegacia: toda porta de cela tem a grade dos dois lados (na mesma linha) e o miolo atrás dela chega à porta
		SplittableRandom r = new SplittableRandom(4040);
		int portas = 0;
		int fechadas = 0;
		for (int k = 0; k < 200; k++) {
			Predio p = predio(Tipo.DELEGACIA, r);
			Map<Long, Interiores.Movel> porCelula = new HashMap<>();
			List<Interiores.Movel> moveis = Interiores.de(p, Arquiteto.projetar(p, List.of()));
			for (Interiores.Movel m : moveis) {
				porCelula.put(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z(), m);
			}
			for (Interiores.Movel m : moveis) {
				if (m.mobilia() != Mobilia.PORTA_DE_CELA) {
					continue;
				}
				portas++;
				int lado = (m.rumo() + 1) & 3;
				int grades = 0;
				for (int s : new int[] {1, -1}) {
					Interiores.Movel g = porCelula.get(((long) (m.x() + s * Comodos.DX[lado]) << 40) ^ ((long) m.y() << 20) ^ (m.z() + s * Comodos.DZ[lado]));
					grades += g != null && g.mobilia() == Mobilia.GRADE_DE_CELA ? 1 : 0;
				}
				fechadas += grades >= 1 ? 1 : 0;
			}
		}
		assertTrue(portas > 10 && fechadas == portas, "a porta da cela solta: " + fechadas + " de " + portas);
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

	@Test
	void osRetoquesDaPrimeiraLeva() {
		SplittableRandom r = new SplittableRandom(1610);
		// o escritório "salas": as mesas agrupadas (a mesa com outra mesa colada)
		int mesas = 0;
		int agrupadas = 0;
		for (int k = 0; k < 40; k++) {
			Predio p = predio(Tipo.TORRE, r);
			Map<Long, Interiores.Movel> porCelula = new HashMap<>();
			List<Interiores.Movel> moveis = Interiores.de(p, Arquiteto.projetar(p, List.of()));
			for (Interiores.Movel m : moveis) {
				porCelula.put(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z(), m);
			}
			for (Interiores.Movel m : moveis) {
				if (m.mobilia() != Mobilia.MESA_DE_ESCRITORIO) {
					continue;
				}
				mesas++;
				for (int d = 0; d < 4; d++) {
					Interiores.Movel v = porCelula.get(((long) (m.x() + Comodos.DX[d]) << 40) ^ ((long) m.y() << 20) ^ (m.z() + Comodos.DZ[d]));
					if (v != null && v.mobilia() == Mobilia.MESA_DE_ESCRITORIO) {
						agrupadas++;
						break;
					}
				}
			}
		}
		assertTrue(mesas > 0 && agrupadas >= mesas * 0.5, "as mesas soltas: " + agrupadas + " agrupadas de " + mesas);
		// a recepção: o balcão da caixa perto da fachada (a até 4 da beira do cômodo do lado da frente)
		int balcoes = 0;
		int perto = 0;
		for (int k = 0; k < 40; k++) {
			Predio p = predio(Tipo.HOSPITAL, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] amb = Interiores.ambientes(p, comodos);
			List<Interiores.Movel> moveis = Interiores.de(p, v);
			for (int c = 0; c < comodos.size(); c++) {
				if (amb[c] != Ambiente.RECEPCAO) {
					continue;
				}
				Comodo cm = comodos.get(c);
				int linha = Integer.MAX_VALUE;
				for (int i : cm.celulas) {
					linha = Math.min(linha, fundo(p, p.x0() + i % cm.largura, p.z0() + i / cm.largura));
				}
				for (Interiores.Movel m : moveis) {
					if (m.mobilia() == Mobilia.BALCAO_COM_CAIXA && m.y() - p.piso() == cm.y && cm.contem(m.x() - p.x0(), m.z() - p.z0())) {
						balcoes++;
						perto += fundo(p, m.x(), m.z()) - linha <= 4 ? 1 : 0;
					}
				}
			}
		}
		assertTrue(balcoes > 0 && perto >= balcoes * 0.7, "o balcão longe da porta: " + perto + " de " + balcoes);
		// as prateleiras encostam também no vidro
		int noVidro = 0;
		for (int k = 0; k < 200; k++) {
			Predio p = predio(k % 2 == 0 ? Tipo.CONVENIENCIA : Tipo.FARMACIA, r);
			Volume v = Arquiteto.projetar(p, List.of());
			for (Interiores.Movel m : Interiores.de(p, v)) {
				if (m.mobilia() == Mobilia.PRATELEIRA_DE_PAREDE || m.mobilia() == Mobilia.PRATELEIRA_DE_REMEDIOS) {
					Peca atras = v.em(m.x() - p.x0() - Comodos.DX[m.rumo()], m.y() - p.piso(), m.z() - p.z0() - Comodos.DZ[m.rumo()]);
					noVidro += Comodos.vidro(atras) ? 1 : 0;
				}
			}
		}
		assertTrue(noVidro > 0, "nenhuma prateleira no vidro");
	}

	/** A distância de (x, z) até a beira do lote do lado da fachada. */
	private static int fundo(Predio p, int x, int z) {
		return switch (p.frente()) {
			case NORTE -> z - p.z0();
			case SUL -> p.z1() - z;
			case LESTE -> p.x1() - x;
			case OESTE -> x - p.x0();
		};
	}

	// ===================================================================================== a parte 2 (a frente 2D, 17/10/2026)

	/**
	 * A DIGITAL dos móveis das RECEITAS de antes (tirada na base da onda 2, o ramo variacao/reserva-onda2 em 8259b42e, antes da frente 2D, com
	 * o Interiores.de de então: 0xD4500E78B75EBA7A em 162.067 móveis): a parte 2 é um pós-passe e os cômodos aprovados não mudam.
	 */
	static final long DIGITAL_DAS_RECEITAS_DE_ANTES = 0xD4500E78B75EBA7AL;
	/**
	 * A DIGITAL das receitas com os oito arranjos do posto (a integração da onda 2, 17/10/2026: a 2P muda o desenho do posto de propósito,
	 * e o andar de cima do SOBRADO do posto é a casa do dono, a costura no Interiores). A prova do limite: na regra de antes do posto
	 * (Estabelecimentos.naRegraDeAntes, todo posto no CLASSICO) a conta dá a de antes, exata (naRegraDeAntesDoPostoAsReceitasSaoAsDeAntes).
	 * Medida na integração: 0xB24015796F1595AB em 161.327 móveis (na regra de antes, 0xD4500E78B75EBA7A em 162.067).
	 */
	static final long DIGITAL_DAS_RECEITAS = 0xB24015796F1595ABL;
	/**
	 * A DIGITAL das receitas COM A 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026; ◆): o poste de descida no fundo da garagem do
	 * quartel e as paredes de dentro do andar de cima da delegacia (as Ruínas) mudam os móveis só desses dois. Na regra de antes da 2R
	 * (RegraDa2R), a DIGITAL_DAS_RECEITAS e a DIGITAL_DAS_RECEITAS_DE_ANTES exatas; o comA2RSoMudamOQuartelEADelegacia confere tipo a tipo.
	 */
	static final long DIGITAL_DAS_RECEITAS_COM_A_2R = 0x242CE44FF1F3CE23L;

	/** A amostra das provas da parte 2: os tipos do TIPOS (40 dos grandes, 200 dos outros), com a semente de cada tipo. */
	private interface PorPredio {
		void ver(Predio p, Volume v);
	}

	/**
	 * A amostra na regra de antes da 2A (a decoração parte 3, a onda 2, 31/10/2026): as provas da parte 2 e da 1D (o limite do pós-passe, as
	 * faixas da parte 3) são as delas; as da 2A (a delegacia, o quartel, o terminal, o presídio, a casa) estão no Frente2ATest.
	 */
	private static void amostraSemA2A(PorPredio f) {
		// e na regra de antes da 3D (05/11/2026): ela refaz as caras novas da loja e o quarto de criança e troca no lugar as geladeiras do canto
		// do açougue (as provas dela estão no Frente3DTest)
		// e na de antes da 4A (06/11/2026): a mochila no quarto, a lixeira seletiva e o terminal cortado (as provas dela: o Frente4ATest)
		RegraDa2A.naRegraDeAntes(() -> RegraDa3D.naRegraDeAntes(() -> RegraDa4A.naRegraDeAntes(() -> {
			amostra(f);
			return null;
		})));
	}

	private static void amostra(PorPredio f) {
		for (Tipo tipo : TIPOS) {
			SplittableRandom r = new SplittableRandom(2026_10_17L ^ tipo.name().hashCode());
			int quantos = tipo == Tipo.TORRE || tipo == Tipo.HOSPITAL || tipo == Tipo.EDIFICIO || tipo == Tipo.SHOPPING ? 40 : 200;
			for (int k = 0; k < quantos; k++) {
				Predio p = predio(tipo, r);
				f.ver(p, Arquiteto.projetar(p, List.of()));
			}
		}
	}

	@Test
	void asReceitasDeHojeNaoMudam() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// a prova do limite (o plano §6.2 e §10): os móveis antes do pós-passe dão a digital de antes da frente (com os postos de hoje)
		int[] n = {0};
		// a 2R (30/10/2026) muda o quartel e a delegacia de propósito: a prova da parte 2 é na regra de antes dela
		// e a 3R (31/10/2026: o coreto muda a praça e o parque de propósito; o comA3RSoMudamAPracaEOParque)
		long h = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> digitalDasReceitas(n)));
		System.out.println("[InterioresTest] a digital das receitas: 0x" + Long.toHexString(h).toUpperCase() + " em " + n[0] + " móveis");
		assertEquals(DIGITAL_DAS_RECEITAS, h, "as receitas de hoje mudaram (a parte 2 é só o pós-passe)");
			return null;
		});
	}

	@Test
	void comA2RSoMudamOQuartelEADelegacia() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		int[] n = {0};
		// na regra de antes da 3R (o coreto: o comA3RSoMudamAPracaEOParque)
		long h = com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> digitalDasReceitas(n));
		System.out.println("[InterioresTest] a digital das receitas com a 2R: 0x" + Long.toHexString(h).toUpperCase() + " em " + n[0] + " móveis");
		// tipo a tipo: com a 2R e na regra de antes dela, só o quartel e a delegacia mudam
		Map<Tipo, Long> hoje = new EnumMap<>(Tipo.class);
		Map<Tipo, Long> antes = new EnumMap<>(Tipo.class);
		for (Tipo tipo : TIPOS) {
			hoje.put(tipo, com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> digitalDoTipo(tipo)));
			antes.put(tipo, com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> digitalDoTipo(tipo))));
		}
		List<Tipo> mudaram = new ArrayList<>();
		for (Tipo tipo : TIPOS) {
			if (!hoje.get(tipo).equals(antes.get(tipo))) {
				mudaram.add(tipo);
				assertTrue(tipo == Tipo.DELEGACIA || tipo == Tipo.BOMBEIROS, "a 2R mudou os móveis de " + tipo);
			}
		}
		System.out.println("[InterioresTest] com a 2R, os móveis mudaram só em " + mudaram);
		assertEquals(DIGITAL_DAS_RECEITAS_COM_A_2R, h, "as receitas com a 2R mudaram");
			return null;
		});
	}

	/** A digital das receitas com a 3R (o coreto na praça e no parque; a do comA2R... na regra de antes da 3R). */
	static final long DIGITAL_DAS_RECEITAS_COM_A_3R = 0xBD8BFA62484D1A60L;

	/**
	 * A PROVA DO LIMITE da 3R na decoração (31/10/2026): tipo a tipo, com a 3R e na regra de antes dela, só a praça e o parque mudam (o coreto no
	 * meio, que a decoração mobília como a PRACA: a 3D põe o que vai dentro e em volta); o resto, móvel a móvel, igual.
	 */
	@Test
	void comA3RSoMudamAPracaEOParque() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		int[] n = {0};
		long h = digitalDasReceitas(n);
		System.out.println("[InterioresTest] a digital das receitas com a 3R: 0x" + Long.toHexString(h).toUpperCase() + " em " + n[0] + " móveis");
		List<Tipo> mudaram = new ArrayList<>();
		for (Tipo tipo : TIPOS) {
			if (digitalDoTipo(tipo) != com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> digitalDoTipo(tipo))) {
				mudaram.add(tipo);
				assertTrue(tipo == Tipo.PRACA || tipo == Tipo.PARQUE, "a 3R mudou os móveis de " + tipo);
			}
		}
		System.out.println("[InterioresTest] com a 3R, os móveis mudaram só em " + mudaram);
		if (DIGITAL_DAS_RECEITAS_COM_A_3R != 0L) {
			assertEquals(DIGITAL_DAS_RECEITAS_COM_A_3R, h, "as receitas com a 3R mudaram");
		}
			return null;
		});
	}

	/** A digital dos móveis de antes do pós-passe de um tipo só (a mesma amostra do digitalDasReceitas). */
	private static long digitalDoTipo(Tipo tipo) {
		long h = 0x2D0A_D161_7A15L ^ tipo.ordinal();
		SplittableRandom r = new SplittableRandom(2026_10_17L ^ tipo.name().hashCode());
		int quantos = tipo == Tipo.TORRE || tipo == Tipo.HOSPITAL || tipo == Tipo.EDIFICIO || tipo == Tipo.SHOPPING ? 40 : 200;
		for (int k = 0; k < quantos; k++) {
			Predio p = predio(tipo, r);
			for (Interiores.Movel m : Interiores.deAntes(p, Arquiteto.projetar(p, List.of()))) {
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.x() * 1_000_003L + m.y() * 1009L + m.z());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.mobilia().name().hashCode() * 7L + m.rumo());
			}
		}
		return h;
	}

	@Test
	void naRegraDeAntesDoPostoAsReceitasSaoAsDeAntes() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// a prova do limite da costura da onda 2: o que mudou nas receitas é só o arranjo do posto (e a casa do dono no sobrado dele)
		int[] n = {0};
		long h = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.Estabelecimentos.naRegraDeAntes(
				() -> digitalDasReceitas(n))));
		System.out.println("[InterioresTest] na regra de antes do posto: 0x" + Long.toHexString(h).toUpperCase() + " em " + n[0] + " móveis");
		assertEquals(DIGITAL_DAS_RECEITAS_DE_ANTES, h, "na regra de antes do posto, as receitas não dão a digital de antes");
			return null;
		});
	}

	/** A conta da digital das receitas (os móveis antes do pós-passe) na amostra; 'n' recebe quantos móveis. */
	private static long digitalDasReceitas(int[] n) {
		long[] h = {0x2D0A_D161_7A15L};
		amostra((p, v) -> {
			for (Interiores.Movel m : Interiores.deAntes(p, v)) {
				h[0] = com.devilsden.ruinas.povoado.Povoados.mistura(h[0] * 31 + m.x());
				h[0] = com.devilsden.ruinas.povoado.Povoados.mistura(h[0] * 31 + m.y());
				h[0] = com.devilsden.ruinas.povoado.Povoados.mistura(h[0] * 31 + m.z());
				h[0] = com.devilsden.ruinas.povoado.Povoados.mistura(h[0] * 31 + m.mobilia().name().hashCode());
				h[0] = com.devilsden.ruinas.povoado.Povoados.mistura(h[0] * 31 + m.rumo() * 7 + m.estado().ordinal() * 2 + (m.pes() ? 1 : 0));
				assertEquals(0, m.variante(), "a receita com variante: " + m);
				n[0]++;
			}
		});
		return h[0];
	}

	/** As trocas no lugar que o pós-passe pode fazer (o de antes -> o novo, na mesma célula e no mesmo rumo). */
	private static final Map<Mobilia, Set<Mobilia>> TROCAS = Map.of(Mobilia.CADEIRA_GIRATORIA, Set.of(Mobilia.CADEIRA_DE_DIRETOR),
			Mobilia.CADEIRA_DE_MADEIRA, Set.of(Mobilia.CADEIRA_DE_DIRETOR), Mobilia.ARQUIVO_DE_ACO, Set.of(Mobilia.ARQUIVO_REVIRADO),
			Mobilia.CADEIRA_DE_ESPERA, Set.of(Mobilia.CADEIRA_EM_LONGARINA),
			// a parte 3 (a 1D, 18/10/2026): o buffet no lugar do balcão liso do restaurante e do refeitório
			Mobilia.BALCAO, Set.of(Mobilia.BUFFET));
	/** O que o pós-passe pode pôr no chão onde não havia nada (os outros da parte 2 vão na parede, no teto ou são emprestados). */
	private static final Set<Mobilia> NOVOS_DO_CHAO = Set.of(Mobilia.CADEIRA_FIXA, Mobilia.CADEIRA_DE_DIRETOR, Mobilia.BOTIJAO_DE_GAS,
			Mobilia.PAPEIS_ESPALHADOS, Mobilia.LIVROS_CAIDOS,
			// a mesa do chefe (a ilha do chefe na sala pequena sem mesa e no salão do andar aberto)
			Mobilia.MESA_DE_ESCRITORIO,
			// a parte 3 (a 1D): os novos do chão (a maca, o colchão, as prateleiras caídas, os produtos, o berço) e os das cenas novas (o entulho
			// e o lixo do teto caído, os cacos da última rodada)
			Mobilia.MACA, Mobilia.COLCHAO_NO_CHAO, Mobilia.PRATELEIRAS_CAIDAS, Mobilia.PRODUTOS_NO_CHAO, Mobilia.BERCO, Mobilia.ENTULHO_SOLTO,
			Mobilia.LIXO_ESPALHADO, Mobilia.GARRAFAS_QUEBRADAS,
			// e o canto de serviço da cozinha (o tanque e a máquina de lavar ao lado); a fileira do buffet no restaurante (a revisão da 1D)
			Mobilia.TANQUE_DE_LAVAR, Mobilia.MAQUINA_DE_LAVAR, Mobilia.BUFFET,
			// a onda 2 (a 2S, 30/10/2026): os do chão do pós-passe dela fora dos setores (os remédios, a faixa-guia, o carrinho da limpeza)
			Mobilia.REMEDIOS_ESPALHADOS, Mobilia.FAIXA_GUIA_NO_PISO, Mobilia.CARRO_DE_LIMPEZA);

	@Test
	void oPosPasseSoTrocaNoLugarEAcrescenta() {
		// o limite do pós-passe: todo móvel das receitas continua na célula dele, no mesmo rumo, o mesmo ou trocado pela lista; o estado só
		// muda na troca e na cena; a variante só nos móveis que a têm; o que é novo no chão é da lista; o mesmo resultado duas vezes. A única
		// saída: o quadro sem a parede de verdade atrás dele no bloco de cima do piso (a janela começa ali: a revisão da 2D)
		int[] trocados = {0};
		int[] novos = {0};
		int[] variados = {0};
		int[] quadros = new int[2];
		long[] nanos = new long[2];
		amostraSemA2A((p, v) -> {
			long t0 = System.nanoTime();
			Interiores.deAntes(p, v);
			long t1 = System.nanoTime();
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			nanos[0] += t1 - t0;
			nanos[1] += System.nanoTime() - t1;
			assertEquals(mob, Interiores.mobiliado(p, v), "o mesmo resultado duas vezes");
			Map<Long, Interiores.Movel> depois = new HashMap<>();
			for (Interiores.Movel m : mob.moveis()) {
				// a base 1 (a 2S): o pendurado no teto não é do chão
				if (!m.mobilia().naParede() && !(m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO)) {
					assertTrue(depois.put(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z(), m) == null, "dois no chão da mesma célula: " + m);
				}
				assertTrue(m.variante() < m.mobilia().variantes(), "a variante fora do móvel: " + m);
			}
			Set<Long> deAntes = new HashSet<>();
			// a parte 3: a área de serviço é refeita (o quarto pequeno colado na cozinha troca a receita): as células dela ficam de fora; a
			// onda 2 (a 2S): os setores do hospital também (refeitos com a receita do setor), e o cômodo da cena da 2S (a cena o refaz)
			Set<Long> refeitas = new HashSet<>();
			List<Comodo> cs = Interiores.comodos(p, v);
			for (int k = 0; k < cs.size(); k++) {
				boolean cenaDa2S = k == mob.comodoDaCena() && (mob.cena() == Interiores.Cena.FARMACIA_SAQUEADA || mob.cena() == Interiores.Cena.CORREDOR_LOTADO);
				if (mob.ambientes().get(k) == Ambiente.AREA_DE_SERVICO || InterioresDaSaude.SETORES.contains(mob.ambientes().get(k)) || cenaDa2S) {
					for (int i : cs.get(k).celulas) {
						refeitas.add(((long) (p.x0() + i % cs.get(k).largura) << 40) ^ ((long) (p.piso() + cs.get(k).y) << 20) ^ (p.z0() + i / cs.get(k).largura));
					}
				}
			}
			for (Interiores.Movel a : Interiores.deAntes(p, v)) {
				long chave = ((long) a.x() << 40) ^ ((long) a.y() << 20) ^ a.z();
				if (refeitas.contains(chave)) {
					continue;
				}
				if (a.mobilia().noBlocoDeCima()) {
					quadros[0]++;
					int lx = a.x() - p.x0() - Comodos.DX[a.rumo()];
					int lz = a.z() - p.z0() - Comodos.DZ[a.rumo()];
					if (!Comodos.encostavel(v.em(lx, a.y() - p.piso() + 1, lz))) {
						// o quadro no ar sai (e a célula dele fica livre para o pós-passe: o que vier é conferido como novo)
						quadros[1]++;
						assertTrue(depois.get(chave) == null || depois.get(chave).mobilia() != a.mobilia(), "o quadro no ar ficou: " + a);
						continue;
					}
				}
				deAntes.add(chave);
				Interiores.Movel d = depois.get(chave);
				assertTrue(d != null, "o móvel das receitas sumiu: " + a);
				boolean troca = d.mobilia() != a.mobilia();
				assertTrue(!troca || TROCAS.getOrDefault(a.mobilia(), Set.of()).contains(d.mobilia()), "a troca fora da lista: " + a + " -> " + d);
				assertTrue(d.rumo() == a.rumo() && d.pes() == a.pes(), "o móvel das receitas girou: " + a + " -> " + d);
				// a parte 3: o aberto e o quebrado (os estados novos) mudam o estado de qualquer cômodo
				boolean novoEstado = d.estado() == Mobilia.Estado.ABERTO || d.estado() == Mobilia.Estado.QUEBRADO;
				assertTrue(troca || mob.cena() != null || novoEstado || d.estado() == a.estado(), "o estado mudou fora da troca e da cena: " + a + " -> " + d);
				trocados[0] += troca ? 1 : 0;
				variados[0] += d.variante() != 0 ? 1 : 0;
			}
			for (Map.Entry<Long, Interiores.Movel> e : depois.entrySet()) {
				if (!deAntes.contains(e.getKey()) && !refeitas.contains(e.getKey())) {
					assertTrue(NOVOS_DO_CHAO.contains(e.getValue().mobilia()), "o novo do chão fora da lista: " + e.getValue());
					novos[0]++;
				}
			}
		});
		// o custo só é impresso (o plano §2.3, item 4): as receitas sozinhas e as receitas com o pós-passe, na mesma amostra
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] o pós-passe: %d trocados no lugar, %d com a variante, %d novos no chão, %d de %d quadros no ar tirados; o custo: as receitas %.0f ms, com o pós-passe %.0f ms%n",
				trocados[0], variados[0], novos[0], quadros[1], quadros[0], nanos[0] / 1e6, nanos[1] / 1e6);
		assertTrue(trocados[0] > 0 && variados[0] > 0 && novos[0] > 0, "o pós-passe não fez nada");
	}

	/** O que a parte 2 pôs num cômodo: os móveis novos (do chão e de parede) e os emprestados. */
	private record NoComodo(Ambiente ambiente, int tamanho, int dasReceitas, Set<Mobilia> novos, Set<Interiores.Emprestimo> emprestados) {
	}

	/** Os cômodos da amostra com o que a parte 2 pôs em cada um (o ambiente: o final, com a diretoria). */
	private static List<NoComodo> comodosDaAmostra() {
		List<NoComodo> lista = new ArrayList<>();
		Set<Mobilia> daParte2 = EnumSet.copyOf(Interiores.ONDE.keySet());
		amostra((p, v) -> {
			List<Comodo> comodos = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			List<Interiores.Movel> antes = Interiores.deAntes(p, v);
			for (int k = 0; k < comodos.size(); k++) {
				Comodo c = comodos.get(k);
				int dasReceitas = doComodo(p, c, antes).size();
				Set<Mobilia> novos = EnumSet.noneOf(Mobilia.class);
				for (Interiores.Movel m : doComodo(p, c, mob.moveis())) {
					if (daParte2.contains(m.mobilia())) {
						novos.add(m.mobilia());
					}
				}
				Set<Interiores.Emprestimo> emp = EnumSet.noneOf(Interiores.Emprestimo.class);
				for (Interiores.Emprestado e : mob.emprestados()) {
					if (e.y() - p.piso() == c.y && c.contem(e.x() - p.x0(), e.z() - p.z0())) {
						emp.add(e.qual());
					}
				}
				lista.add(new NoComodo(mob.ambientes().get(k), c.tamanho(), dasReceitas, novos, emp));
			}
		});
		return lista;
	}

	@Test
	void osItensNovosNasFaixasESoNosAmbientesDeles() {
		// o plano §6.2: cada item novo em 20 a 60% dos cômodos do ambiente dele (os cômodos com móveis das receitas e de 6 células ou mais);
		// nenhum acima de 80%, salvo o que define o ambiente (o espelho no banheiro, a cadeira do chefe na diretoria); o raro (o arquivo
		// revirado: a cena) abaixo de 10%; e nenhum fora da lista dele (a complementaridade)
		List<NoComodo> lista = comodosDaAmostra();
		Map<Ambiente, Integer> total = new EnumMap<>(Ambiente.class);
		Map<String, Integer> com = new java.util.TreeMap<>();
		for (NoComodo c : lista) {
			for (Mobilia m : c.novos()) {
				assertTrue(Interiores.ONDE.get(m).contains(c.ambiente()), m + " fora dos ambientes dele: " + c.ambiente());
			}
			for (Interiores.Emprestimo e : c.emprestados()) {
				assertTrue(Interiores.ONDE_EMPRESTADO.get(e).contains(c.ambiente()), e + " fora dos ambientes dele: " + c.ambiente());
			}
			if (c.dasReceitas() == 0 || c.tamanho() < 6) {
				continue;
			}
			total.merge(c.ambiente(), 1, Integer::sum);
			for (Mobilia m : c.novos()) {
				com.merge(m + "@" + c.ambiente(), 1, Integer::sum);
			}
			for (Interiores.Emprestimo e : c.emprestados()) {
				com.merge(e + "@" + c.ambiente(), 1, Integer::sum);
			}
		}
		StringBuilder fora = new StringBuilder();
		StringBuilder relato = new StringBuilder();
		for (Map.Entry<Mobilia, Set<Ambiente>> e : Interiores.ONDE.entrySet()) {
			for (Ambiente a : e.getValue()) {
				fora.append(faixa(e.getKey().name(), a, com, total, relato));
			}
		}
		for (Map.Entry<Interiores.Emprestimo, Set<Ambiente>> e : Interiores.ONDE_EMPRESTADO.entrySet()) {
			for (Ambiente a : e.getValue()) {
				fora.append(faixa(e.getKey().name(), a, com, total, relato));
			}
		}
		System.out.println("[InterioresTest] a parte 2 por ambiente (cômodos com o item / cômodos): " + relato);
		assertTrue(fora.isEmpty(), "fora da faixa: " + fora);
	}

	/** Confere a fração de um item num ambiente (só com 50 cômodos ou mais na amostra: com menos, o acaso passa de 7 pontos); o defeito ou "". */
	private static String faixa(String item, Ambiente a, Map<String, Integer> com, Map<Ambiente, Integer> total, StringBuilder relato) {
		int t = total.getOrDefault(a, 0);
		int c = com.getOrDefault(item + "@" + a, 0);
		if (t < 50) {
			return "";
		}
		double f = c / (double) t;
		relato.append(String.format(java.util.Locale.ROOT, " %s@%s=%.0f%%(%d)", item, a, 100 * f, t));
		double min = 0.20;
		double max = 0.60;
		if (item.equals("ARQUIVO_REVIRADO")) {
			min = 0;
			max = 0.10;
		} else if (item.equals("ESPELHO_DE_BANHEIRO") || item.equals("CADEIRA_DE_DIRETOR") && a == Ambiente.DIRETORIA) {
			// o que define o ambiente: até 100% (a cadeira fixa da visita não define a diretoria: ela entra onde a densidade da receita ainda
			// deixa, 24% das diretorias numa amostra 4 vezes maior, a revisão da 2D; fica na faixa de todos)
			min = 0.40;
			max = 1.0;
		} else if (item.equals("CADEIRA_DE_DIRETOR")) {
			// o delegado e o gerente: um por prédio (a conta é a do aCadeiraDoChefeUmaPorEscritorio); aqui só não sobra
			min = 0;
			max = 0.6;
		}
		return f < min - 1e-9 || f > max + 1e-9 ? String.format(java.util.Locale.ROOT, " %s@%s=%.0f%% (de %.0f a %.0f%%)", item, a, 100 * f, 100 * min,
				100 * max) : "";
	}

	@Test
	void aCadeiraDoChefeUmaPorEscritorio() {
		// o plano §6.2: a cadeira do chefe uma por escritório (o andar de escritórios da torre; a delegacia e o banco inteiros), em 40 a 70%
		// deles
		SplittableRandom r = new SplittableRandom(2017);
		int andares = 0;
		int comChefe = 0;
		for (int k = 0; k < 60; k++) {
			Predio p = predio(Tipo.TORRE, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			Map<Integer, Integer> porAndar = new HashMap<>();
			for (int c = 0; c < comodos.size(); c++) {
				if (mob.ambientes().get(c) == Ambiente.ESCRITORIO || mob.ambientes().get(c) == Ambiente.DIRETORIA) {
					porAndar.putIfAbsent(comodos.get(c).y, 0);
				}
			}
			for (Interiores.Movel m : mob.moveis()) {
				if (m.mobilia() == Mobilia.CADEIRA_DE_DIRETOR) {
					porAndar.merge(m.y() - p.piso(), 1, Integer::sum);
				}
			}
			for (int q : porAndar.values()) {
				assertTrue(q <= 1, "duas cadeiras de chefe no mesmo andar");
				andares++;
				comChefe += q;
			}
		}
		int predios = 0;
		int chefes = 0;
		for (int k = 0; k < 300; k++) {
			Predio p = predio(k % 2 == 0 ? Tipo.DELEGACIA : Tipo.BANCO, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			int q = 0;
			for (int c = 0; c < comodos.size(); c++) {
				Ambiente a = mob.ambientes().get(c);
				if (a == Ambiente.DELEGACIA || a == Ambiente.AGENCIA) {
					for (Interiores.Movel m : doComodo(p, comodos.get(c), mob.moveis())) {
						q += m.mobilia() == Mobilia.CADEIRA_DE_DIRETOR ? 1 : 0;
					}
				}
			}
			assertTrue(q <= 1, "dois chefes na delegacia ou no banco (fora das diretorias dos andares)");
			predios++;
			chefes += q;
		}
		double f1 = comChefe / (double) andares;
		double f2 = chefes / (double) predios;
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] a cadeira do chefe: %d de %d andares de escritório (%.0f%%); %d de %d delegacias e bancos (%.0f%%)%n",
				comChefe, andares, 100 * f1, chefes, predios, 100 * f2);
		assertTrue(f1 >= 0.40 && f1 <= 0.70, "a diretoria fora de 40 a 70% dos andares: " + f1);
		assertTrue(f2 >= 0.40 && f2 <= 0.70, "o chefe fora de 40 a 70% das delegacias e dos bancos: " + f2);
	}

	@Test
	void aSalaSaqueadaFicaRara() {
		// a crítica, ponto 12: a sala saqueada entre a metade e o dobro do alvo por cômodo elegível (de 16 ou mais), no máximo uma por prédio;
		// o λ por caminhada de 10 km sai da contagem do ER §3 (o escritório, 118 cômodos na vista de 64) e tem de ficar em 0,5 ou menos
		SplittableRandom r = new SplittableRandom(2018);
		int elegiveis = 0;
		int escritorios = 0;
		int escritorios16 = 0;
		int cenas = 0;
		for (int k = 0; k < 1500; k++) {
			Tipo t = k % 5 == 0 ? Tipo.DELEGACIA : k % 5 == 1 ? Tipo.BANCO : Tipo.TORRE;
			Predio p = predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			for (int c = 0; c < comodos.size(); c++) {
				Ambiente a = mob.ambientes().get(c);
				boolean deEscritorio = a == Ambiente.ESCRITORIO || a == Ambiente.DIRETORIA;
				escritorios += deEscritorio ? 1 : 0;
				if (comodos.get(c).tamanho() >= 16 && (deEscritorio || a == Ambiente.DELEGACIA || a == Ambiente.AGENCIA || a == Ambiente.CAIXAS)) {
					elegiveis++;
					escritorios16 += deEscritorio ? 1 : 0;
				}
			}
			if (mob.cena() == Interiores.Cena.SALA_SAQUEADA) {
				cenas++;
				assertTrue(mob.comodoDaCena() >= 0 && comodos.get(mob.comodoDaCena()).tamanho() >= 16, "a cena num cômodo pequeno");
				int revirados = 0;
				for (Interiores.Movel m : doComodo(p, comodos.get(mob.comodoDaCena()), mob.moveis())) {
					revirados += m.mobilia() == Mobilia.ARQUIVO_REVIRADO || m.mobilia() == Mobilia.PAPEIS_ESPALHADOS ? 1 : 0;
				}
				assertTrue(revirados > 0, "a sala saqueada sem nada revirado");
			}
		}
		double taxa = cenas / (double) elegiveis;
		double lambda = 118.0 * escritorios16 / Math.max(1, escritorios) * taxa * elegiveis / Math.max(1, escritorios16);
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] a sala saqueada: %d em %d cômodos elegíveis (%.2f%%; o alvo %.2f%%); λ ≈ %.2f por 10 km%n",
				cenas, elegiveis, 100 * taxa, 100 * Interiores.SALA_SAQUEADA, lambda);
		assertTrue(taxa >= Interiores.SALA_SAQUEADA / 2 && taxa <= Interiores.SALA_SAQUEADA * 2, "a sala saqueada fora da faixa: " + taxa);
		assertTrue(lambda <= 0.5, "a sala saqueada não é rara: λ " + lambda);
	}

	@Test
	void asVariantesDaMesaEDaCadeira() {
		// a mesa de escritório: o monitor de hoje em ~55% (50 a 62%), cada uma das outras 5 aparece; a cadeira giratória nas 3 cores; o balcão
		// e a mesa de bar com as variantes deles
		int[] mesa = new int[7];
		int[] cadeira = new int[3];
		int[] balcao = new int[4];
		int[] bar = new int[2];
		amostra((p, v) -> {
			for (Interiores.Movel m : Interiores.de(p, v)) {
				switch (m.mobilia()) {
					case MESA_DE_ESCRITORIO -> mesa[m.variante()]++;
					case CADEIRA_GIRATORIA -> cadeira[m.variante()]++;
					case BALCAO -> balcao[m.variante()]++;
					case MESA_DE_BAR -> bar[m.variante()]++;
					default -> {
					}
				}
			}
		});
		int mesas = java.util.Arrays.stream(mesa).sum();
		System.out.println("[InterioresTest] as variantes: a mesa " + java.util.Arrays.toString(mesa) + ", a giratória " + java.util.Arrays.toString(cadeira)
				+ ", o balcão " + java.util.Arrays.toString(balcao) + ", a mesa de bar " + java.util.Arrays.toString(bar));
		assertTrue(mesa[0] >= 0.50 * mesas && mesa[0] <= 0.62 * mesas, "o monitor fora de ~55% das mesas: " + mesa[0] + " de " + mesas);
		for (int[] t : new int[][] {mesa, cadeira, balcao, bar}) {
			for (int q : t) {
				assertTrue(q > 0, "uma variante que nunca sai: " + java.util.Arrays.toString(t));
			}
		}
	}

	@Test
	void osEmprestadosNoLugar() {
		// a luminária no bloco debaixo do teto (sólido em cima, o ar nela) ou caída no chão livre; o varal de parede a parede no bloco de cima;
		// a mala no chão de um cômodo; nenhum emprestado em cima de outro
		int[] q = new int[3];
		amostra((p, v) -> {
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			Set<Long> chao = new HashSet<>();
			for (Interiores.Movel m : mob.moveis()) {
				if (!m.mobilia().naParede()) {
					chao.add(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z());
				}
			}
			Set<Long> vistos = new HashSet<>();
			for (Interiores.Emprestado e : mob.emprestados()) {
				int lx = e.x() - p.x0();
				int ly = e.y() - p.piso() + e.acima();
				int lz = e.z() - p.z0();
				assertTrue(vistos.add(((long) e.x() << 40) ^ ((long) (e.y() + e.acima()) << 20) ^ e.z()), "dois emprestados no mesmo bloco: " + e);
				assertTrue(!v.em(lx, ly, lz).solida(), "o emprestado dentro de algo: " + e + " em " + v.em(lx, ly, lz));
				if (e.acima() == 0) {
					assertTrue(v.em(lx, ly - 1, lz).solida() && !chao.contains(((long) e.x() << 40) ^ ((long) e.y() << 20) ^ e.z()),
							"o emprestado do chão voando ou em cima de um móvel: " + e);
				}
				switch (e.qual()) {
					case LUMINARIA_DE_TETO -> {
						q[0]++;
						if (e.forma() < 2) {
							assertTrue(e.acima() >= 2 && v.em(lx, ly + 1, lz).solida(), "a luminária longe do teto: " + e);
						} else {
							assertEquals(0, e.acima(), "a luminária caída fora do chão");
						}
					}
					case VARAL -> {
						q[1]++;
						assertEquals(1, e.acima(), "o varal fora do bloco de cima do piso");
					}
					case MALA -> {
						q[2]++;
						assertEquals(0, e.acima(), "a mala fora do chão");
					}
				}
			}
		});
		System.out.println("[InterioresTest] os emprestados: " + q[0] + " luminárias, " + q[1] + " varais (blocos), " + q[2] + " malas");
		assertTrue(q[0] > 0 && q[1] > 0 && q[2] > 0, "um emprestado que nunca sai");
	}

	// ===================================================================================== a parte 3 (a frente 1D, 18/10/2026)

	/** Os móveis novos da 1D e os ambientes de cada um (a união das tabelas das famílias dela: o aeroporto, o comércio, a casa). */
	static final Map<Mobilia, Set<Ambiente>> ONDE_DA_1D = juntar(InterioresDoAeroporto.ONDE, InterioresDoComercio.ONDE, InterioresDaCasa.ONDE);

	@SafeVarargs
	private static Map<Mobilia, Set<Ambiente>> juntar(Map<Mobilia, Set<Ambiente>>... tabelas) {
		Map<Mobilia, Set<Ambiente>> u = new EnumMap<>(Mobilia.class);
		for (Map<Mobilia, Set<Ambiente>> t : tabelas) {
			t.forEach((m, onde) -> u.computeIfAbsent(m, k -> EnumSet.noneOf(Ambiente.class)).addAll(onde));
		}
		return u;
	}

	/** O que a parte 3 viu em cada cômodo da amostra: o ambiente final, o tamanho, os novos da 1D, os estados e as variantes. */
	private record DaParteTres(Ambiente ambiente, int tamanho, int dasReceitas, Set<Mobilia> novos, int abrem, int abertos, int quebram,
			int quebrados, int gondolas, int quebradas, int ultimos, int caidas, int caixas, int arrombadas, boolean produtos) {
	}

	private static List<DaParteTres> parteTresDaAmostra(Map<Predio, Interiores.Mobiliado> cenas) {
		List<DaParteTres> lista = new ArrayList<>();
		amostra((p, v) -> {
			List<Comodo> comodos = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			if (mob.cena() != null) {
				cenas.put(p, mob);
			}
			List<Interiores.Movel> antes = Interiores.deAntes(p, v);
			for (int k = 0; k < comodos.size(); k++) {
				Comodo c = comodos.get(k);
				Set<Mobilia> novos = EnumSet.noneOf(Mobilia.class);
				int[] q = new int[10];
				boolean produtos = false;
				Map<Long, Interiores.Movel> porCelula = new HashMap<>();
				for (Interiores.Movel m : doComodo(p, c, mob.moveis())) {
					if (!m.mobilia().naParede()) {
						porCelula.put(((long) m.x() << 32) ^ m.z(), m);
					}
				}
				for (Interiores.Movel m : doComodo(p, c, mob.moveis())) {
					if (ONDE_DA_1D.containsKey(m.mobilia())) {
						novos.add(m.mobilia());
					}
					produtos |= m.mobilia() == Mobilia.PRODUTOS_NO_CHAO;
					if (m.mobilia().abre() && m.estado() != Mobilia.Estado.TOMBADO) {
						q[0]++;
						q[1] += m.estado() == Mobilia.Estado.ABERTO ? 1 : 0;
					}
					if (m.mobilia().quebra() && !m.pes() && m.estado() != Mobilia.Estado.TOMBADO) {
						q[2]++;
						q[3] += m.estado() == Mobilia.Estado.QUEBRADO ? 1 : 0;
					}
					if (m.mobilia() == Mobilia.GONDOLA && m.estado() != Mobilia.Estado.TOMBADO) {
						q[4]++;
						boolean quebrada = m.variante() >= 1 && m.variante() <= 3;
						q[5] += quebrada ? 1 : 0;
						q[6] += m.variante() >= 4 ? 1 : 0;
						if (quebrada) {
							// as prateleiras caídas na frente (ou atrás) da gôndola quebrada
							for (int s : new int[] {1, -1}) {
								Interiores.Movel f = porCelula.get(((long) (m.x() + s * Comodos.DX[m.rumo()]) << 32) ^ (m.z() + s * Comodos.DZ[m.rumo()]));
								if (f != null && f.mobilia() == Mobilia.PRATELEIRAS_CAIDAS) {
									q[7]++;
									break;
								}
							}
						}
					}
					if (m.mobilia() == Mobilia.BALCAO_COM_CAIXA || m.mobilia() == Mobilia.CAIXA_DE_MERCADO) {
						q[8]++;
						q[9] += m.variante() > 0 ? 1 : 0;
					}
				}
				lista.add(new DaParteTres(mob.ambientes().get(k), c.tamanho(), doComodo(p, c, antes).size(), novos, q[0], q[1], q[2], q[3], q[4], q[5],
						q[6], q[7], q[8], q[9], produtos));
			}
		});
		return lista;
	}

	@Test
	void aParteTresNasFaixasESoNosAmbientesDela() {
		// a lista §7.1: cada item novo em 20 a 60% dos cômodos dele (os cômodos com móveis das receitas e de 6 ou mais; o que define o cômodo,
		// até 80%: o tanque na área de serviço); nenhum fora da lista dele (a complementaridade); o berço é medido por casa (aAreaDeServicoEOBerco)
		Map<Predio, Interiores.Mobiliado> cenas = new HashMap<>();
		List<DaParteTres> lista = RegraDa2A.naRegraDeAntes(() -> parteTresDaAmostra(cenas));
		Map<Ambiente, Integer> total = new EnumMap<>(Ambiente.class);
		Map<String, Integer> com = new java.util.TreeMap<>();
		for (DaParteTres c : lista) {
			for (Mobilia m : c.novos()) {
				// a onda 2 (a 2S): a lista dele é a união das famílias (a maca de rodas da 1D também no corredor e na triagem da 2S)
				assertTrue(Interiores.ONDE_DA_PARTE_3.get(m).contains(c.ambiente()), m + " fora dos ambientes dele: " + c.ambiente());
			}
			if (c.dasReceitas() == 0 || c.tamanho() < 6) {
				continue;
			}
			total.merge(c.ambiente(), 1, Integer::sum);
			for (Mobilia m : c.novos()) {
				com.merge(m + "@" + c.ambiente(), 1, Integer::sum);
			}
		}
		StringBuilder fora = new StringBuilder();
		StringBuilder relato = new StringBuilder();
		for (Map.Entry<Mobilia, Set<Ambiente>> e : ONDE_DA_1D.entrySet()) {
			for (Ambiente a : e.getValue()) {
				int t = total.getOrDefault(a, 0);
				int n = com.getOrDefault(e.getKey() + "@" + a, 0);
				// o berço é medido por casa e as prateleiras caídas por gôndola quebrada (oMercadoQuebradoNasFaixas: só nascem com ela)
				if (t < 50 || e.getKey() == Mobilia.BERCO || e.getKey() == Mobilia.PRATELEIRAS_CAIDAS) {
					continue;
				}
				double f = n / (double) t;
				relato.append(String.format(java.util.Locale.ROOT, " %s@%s=%.0f%%(%d)", e.getKey(), a, 100 * f, t));
				double min = 0.20;
				double max = e.getKey() == Mobilia.TANQUE_DE_LAVAR && a == Ambiente.AREA_DE_SERVICO ? 0.80 : 0.60;
				if (f < min - 1e-9 || f > max + 1e-9) {
					fora.append(String.format(java.util.Locale.ROOT, " %s@%s=%.0f%% (de %.0f a %.0f%%)", e.getKey(), a, 100 * f, 100 * min, 100 * max));
				}
			}
		}
		System.out.println("[InterioresTest] a parte 3 por ambiente (cômodos com o item / cômodos): " + relato);
		assertTrue(fora.isEmpty(), "fora da faixa: " + fora);
	}

	@Test
	void osEstadosAbertoEQuebrado() {
		// a lista 3.14: o aberto em 25 a 40% dos que abrem, o quebrado em 5 a 15% dos que quebram (pela conta da amostra: de 20 a 45% e de 4 a
		// 18%); a cama quebrada nas duas metades; nenhum aberto nem quebrado nos que não os têm desenhados
		Map<Predio, Interiores.Mobiliado> cenas = new HashMap<>();
		int[] q = new int[4];
		for (DaParteTres c : parteTresDaAmostra(cenas)) {
			q[0] += c.abrem();
			q[1] += c.abertos();
			q[2] += c.quebram();
			q[3] += c.quebrados();
		}
		amostraSemA2A((p, v) -> {
			Map<Long, Interiores.Movel> porCelula = new HashMap<>();
			for (Interiores.Movel m : Interiores.de(p, v)) {
				assertTrue(m.estado() != Mobilia.Estado.ABERTO || m.mobilia().abre(), "aberto sem abrir: " + m);
				assertTrue(m.estado() != Mobilia.Estado.QUEBRADO || m.mobilia().quebra(), "quebrado sem quebrar: " + m);
				if (!m.mobilia().naParede()) {
					porCelula.put(((long) m.x() << 32) ^ m.z() ^ ((long) m.y() << 50), m);
				}
			}
			for (Interiores.Movel m : porCelula.values()) {
				if (m.mobilia().duplo() && !m.pes()) {
					Interiores.Movel pe = porCelula.get(((long) (m.x() + Comodos.DX[m.rumo()]) << 32) ^ (m.z() + Comodos.DZ[m.rumo()]) ^ ((long) m.y() << 50));
					assertTrue(pe != null && pe.estado() == m.estado(), "a cama com as metades em estados diferentes: " + m + " e " + pe);
				}
			}
		});
		double aberto = q[1] / (double) Math.max(1, q[0]);
		double quebrado = q[3] / (double) Math.max(1, q[2]);
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] os estados da parte 3: o aberto em %d de %d (%.0f%%), o quebrado em %d de %d (%.0f%%)%n",
				q[1], q[0], 100 * aberto, q[3], q[2], 100 * quebrado);
		assertTrue(aberto >= 0.20 && aberto <= 0.45, "o aberto fora de 20 a 45%: " + aberto);
		assertTrue(quebrado >= 0.04 && quebrado <= 0.18, "o quebrado fora de 4 a 18%: " + quebrado);
	}

	@Test
	void oMercadoQuebradoNasFaixas() {
		// a lista 3.12: a gôndola com o andar caído em 40 a 55% dos salões com gôndola; os últimos produtos em 30 a 45% das gôndolas inteiras;
		// as prateleiras caídas na frente de 85% das quebradas (de 70 a 100%); os produtos em 35 a 50% dos salões; o caixa arrombado em 20 a
		// 35% dos caixas (fora das cenas)
		Map<Predio, Interiores.Mobiliado> cenas = new HashMap<>();
		int saloes = 0;
		int comQuebrada = 0;
		int comProdutos = 0;
		int[] g = new int[6];
		for (DaParteTres c : parteTresDaAmostra(cenas)) {
			if (c.ambiente() != Ambiente.MERCADO && c.ambiente() != Ambiente.VENDINHA && c.ambiente() != Ambiente.DEPOSITO) {
				continue;
			}
			g[4] += c.caixas();
			g[5] += c.arrombadas();
			if (c.gondolas() == 0 || c.tamanho() < 6) {
				continue;
			}
			saloes++;
			comQuebrada += c.quebradas() > 0 ? 1 : 0;
			comProdutos += c.produtos() ? 1 : 0;
			g[0] += c.gondolas();
			g[1] += c.quebradas();
			g[2] += c.ultimos();
			g[3] += c.caidas();
		}
		double quebradas = comQuebrada / (double) saloes;
		double ultimos = g[2] / (double) Math.max(1, g[0] - g[1]);
		double caidas = g[3] / (double) Math.max(1, g[1]);
		double produtos = comProdutos / (double) saloes;
		double arrombadas = g[5] / (double) Math.max(1, g[4]);
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] o mercado: %d salões com gôndola, a quebrada em %.0f%%, os últimos em %.0f%% das gôndolas, "
				+ "as caídas na frente de %.0f%% das quebradas, os produtos em %.0f%% dos salões, o caixa arrombado em %.0f%% (%d caixas)%n", saloes,
				100 * quebradas, 100 * ultimos, 100 * caidas, 100 * produtos, 100 * arrombadas, g[4]);
		assertTrue(saloes >= 50, "poucos salões com gôndola: " + saloes);
		assertTrue(quebradas >= 0.40 && quebradas <= 0.55, "a gôndola quebrada fora de 40 a 55% dos salões: " + quebradas);
		assertTrue(ultimos >= 0.30 && ultimos <= 0.45, "os últimos produtos fora de 30 a 45%: " + ultimos);
		assertTrue(caidas >= 0.70, "as prateleiras caídas na frente de poucas quebradas: " + caidas);
		assertTrue(produtos >= 0.35 && produtos <= 0.50, "os produtos no chão fora de 35 a 50% dos salões: " + produtos);
		assertTrue(arrombadas >= 0.20 && arrombadas <= 0.35, "o caixa arrombado fora de 20 a 35%: " + arrombadas);
	}

	@Test
	void asCenasNovasFicamRaras() {
		// a lista §1 e 3.12: o mercado saqueado em 3% dos salões de mercado, a última rodada em 5% dos bares, o teto caído no cômodo com o buraco;
		// no máximo uma cena por prédio (a sala saqueada não muda: aSalaSaqueadaFicaRara); o λ de cada uma por caminhada de 10 km pela conta
		// do estudo da repetição (ER §2: ~4,5 mercados, ~4,8 bares e ~830 cômodos mobiliados a até 64 por caminhada) fica em 0,5 ou menos
		SplittableRandom r = new SplittableRandom(2026_10_18L);
		int mercados = 0;
		int bares = 0;
		// a revisão da 1D (18/10/2026): a última rodada é de 5% dos bares COM MESA (sem a mesa de bar não há a cena); o λ conta todos os bares
		int baresComMesa = 0;
		int[] cenas = new int[4];
		int comodos = 0;
		int comBuraco = 0;
		for (int k = 0; k < 3000; k++) {
			Tipo t = k % 3 == 0 ? Tipo.MERCADO : k % 3 == 1 ? Tipo.LOJA : Tipo.EDIFICIO;
			Predio p = predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> cs = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			int nCenas = mob.cena() == null ? 0 : 1;
			for (int c = 0; c < cs.size(); c++) {
				Ambiente a = mob.ambientes().get(c);
				comodos += a != Ambiente.NENHUM ? 1 : 0;
				if (a == Ambiente.MERCADO && cs.get(c).tamanho() >= 25) {
					mercados++;
				}
				if (a == Ambiente.BAR && cs.get(c).tamanho() >= 8) {
					bares++;
					baresComMesa += doComodo(p, cs.get(c), mob.moveis()).stream().anyMatch(m -> m.mobilia() == Mobilia.MESA_DE_BAR) ? 1 : 0;
				}
				if (a != Ambiente.NENHUM && cs.get(c).tamanho() >= 6 && Interiores.buracos(cs.get(c)) >= 2) {
					comBuraco++;
				}
			}
			if (mob.cena() != null) {
				cenas[mob.cena().ordinal()]++;
				assertTrue(mob.comodoDaCena() >= 0, "a cena sem o cômodo");
			}
			if (mob.cena() == Interiores.Cena.ULTIMA_RODADA) {
				// a revisão da 1D: as garrafas em todas as mesas da cena (nenhuma manca nem tombada)
				for (Interiores.Movel m : doComodo(p, cs.get(mob.comodoDaCena()), mob.moveis())) {
					assertTrue(m.mobilia() != Mobilia.MESA_DE_BAR || m.variante() == 1 && (m.estado() == Mobilia.Estado.INTEIRO
							|| m.estado() == Mobilia.Estado.GASTO), "a mesa da última rodada sem as garrafas: " + m);
				}
			}
			assertTrue(nCenas <= 1, "duas cenas no prédio");
		}
		double mercado = cenas[Interiores.Cena.MERCADO_SAQUEADO.ordinal()] / (double) Math.max(1, mercados);
		double rodada = cenas[Interiores.Cena.ULTIMA_RODADA.ordinal()] / (double) Math.max(1, baresComMesa);
		double teto = cenas[Interiores.Cena.TETO_CAIDO.ordinal()] / (double) Math.max(1, comBuraco);
		double lambdaMercado = 4.5 * mercado;
		double lambdaRodada = 4.8 * cenas[Interiores.Cena.ULTIMA_RODADA.ordinal()] / (double) Math.max(1, bares);
		double lambdaTeto = 830.0 * comBuraco / Math.max(1, comodos) * teto;
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] as cenas novas: o mercado saqueado em %d de %d salões (%.1f%%, λ ≈ %.2f); a última rodada em %d de %d "
				+ "bares com mesa (%.1f%%; %d bares ao todo, λ ≈ %.2f); o teto caído em %d de %d cômodos com o buraco (%.1f%%; %.1f%% dos cômodos têm o buraco; λ ≈ %.2f)%n",
				cenas[Interiores.Cena.MERCADO_SAQUEADO.ordinal()], mercados, 100 * mercado, lambdaMercado, cenas[Interiores.Cena.ULTIMA_RODADA.ordinal()], baresComMesa,
				100 * rodada, bares, lambdaRodada, cenas[Interiores.Cena.TETO_CAIDO.ordinal()], comBuraco, 100 * teto, 100.0 * comBuraco / Math.max(1, comodos), lambdaTeto);
		assertTrue(mercado >= Interiores.MERCADO_SAQUEADO / 2 && mercado <= Interiores.MERCADO_SAQUEADO * 2, "o mercado saqueado fora da faixa: " + mercado);
		assertTrue(rodada >= Interiores.ULTIMA_RODADA / 2 && rodada <= Interiores.ULTIMA_RODADA * 2, "a última rodada fora da faixa: " + rodada);
		assertTrue(cenas[Interiores.Cena.TETO_CAIDO.ordinal()] > 0, "o teto caído nunca sai");
		assertTrue(lambdaMercado <= 0.5 && lambdaRodada <= 0.5 && lambdaTeto <= 0.5, "uma cena nova não é rara");
	}

	@Test
	void aAreaDeServicoEOBerco() {
		// a prova da 1D, na regra de antes da 3D (05/11/2026: o berço do quarto do bebê e a conta dos quartos com o de criança são do
		// Frente3DTest.oBercoDaCasaComOQuartoDeCrianca)
		RegraDa3D.naRegraDeAntes(() -> {
			aAreaDeServicoEOBercoDa1D();
			return null;
		});
	}

	private static void aAreaDeServicoEOBercoDa1D() {
		// a área de serviço (o cômodo pequeno colado na cozinha: rara nas casas desenhadas, o quarto fica em cima) com o tanque, quando há uma;
		// o canto de serviço na cozinha (a faixa dele é a de todos: aParteTresNasFaixas); o berço em 20 a 35% das casas com dois quartos ou mais
		// (a casa e o sobrado inteiros; o edifício andar a andar), no quarto
		SplittableRandom r = new SplittableRandom(2026_10_19L);
		int areas = 0;
		int comTanque = 0;
		int casas = 0;
		int comBerco = 0;
		for (int k = 0; k < 900; k++) {
			Tipo t = k % 3 == 0 ? Tipo.CASA : k % 3 == 1 ? Tipo.SOBRADO : Tipo.EDIFICIO;
			Predio p = predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> cs = Interiores.comodos(p, v);
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			Map<Integer, int[]> porCasa = new HashMap<>();
			for (int c = 0; c < cs.size(); c++) {
				Ambiente a = mob.ambientes().get(c);
				List<Interiores.Movel> dele = doComodo(p, cs.get(c), mob.moveis());
				if (a == Ambiente.AREA_DE_SERVICO) {
					areas++;
					comTanque += dele.stream().anyMatch(m -> m.mobilia() == Mobilia.TANQUE_DE_LAVAR) ? 1 : 0;
				}
				int[] casa = porCasa.computeIfAbsent(t == Tipo.EDIFICIO ? cs.get(c).y : 0, y -> new int[2]);
				if (a == Ambiente.QUARTO) {
					casa[0]++;
				}
				for (Interiores.Movel m : dele) {
					if (m.mobilia() == Mobilia.BERCO) {
						assertEquals(Ambiente.QUARTO, a, "o berço fora do quarto");
						casa[1]++;
					}
				}
			}
			for (int[] casa : porCasa.values()) {
				if (casa[0] >= 2) {
					casas++;
					assertTrue(casa[1] <= 1, "dois berços na mesma casa");
					comBerco += casa[1];
				}
			}
		}
		double tanque = comTanque / (double) Math.max(1, areas);
		double berco = comBerco / (double) Math.max(1, casas);
		System.out.printf(java.util.Locale.ROOT, "[InterioresTest] a área de serviço: %d, com o tanque em %.0f%%; o berço em %d de %d casas de dois quartos (%.0f%%)%n",
				areas, 100 * tanque, comBerco, casas, 100 * berco);
		assertTrue(areas >= 1 && tanque >= 0.5, "a área de serviço sem o tanque: " + comTanque + " de " + areas);
		assertTrue(berco >= 0.20 && berco <= 0.35, "o berço fora de 20 a 35% das casas de dois quartos: " + berco);
	}
}
