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
 * Os móveis dos interiores (a 1ª e a 2ª leva da decoração, 15/10/2026; o plano, seção 5), nos prédios desenhados pelas Ruínas sem o jogo: todo
 * móvel no AR do Volume, em cima do piso, fora das entradas e da escada, um por célula; a cama inteira; o caminho das entradas aberto; a
 * densidade dentro da faixa; o mesmo resultado duas vezes; e cada ambiente da leva com os móveis dele.
 */
class InterioresTest {
	static final Tipo[] TIPOS = {Tipo.MERCADO, Tipo.FARMACIA, Tipo.LOJA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.HOSPITAL, Tipo.TORRE, Tipo.PARQUE,
			Tipo.PRACA, Tipo.SHOPPING, Tipo.ESCOLA, Tipo.IGREJA, Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.DELEGACIA, Tipo.BOMBEIROS,
			// o comércio das cidades (17/10/2026)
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
			// o comércio (17/10/2026): o banco e a oficina nos lotes de casa da vila e da metrópole, a feira num quarteirão da vila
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
		// o comércio (17/10/2026): o salão da agência (a fila, a espera, os gerentes), a área dos caixas, a oficina mecânica e a feira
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

	private static void exige(Map<Ambiente, Map<Mobilia, Integer>> porAmbiente, Ambiente a, Mobilia... moveis) {
		Map<Mobilia, Integer> dele = porAmbiente.getOrDefault(a, Map.of());
		for (Mobilia m : moveis) {
			assertTrue(dele.getOrDefault(m, 0) > 0, a + " sem nenhum " + m + ": " + dele);
		}
	}

	private static void conferir(Predio p, Volume v, List<Interiores.Movel> moveis, Map<Ambiente, Map<Mobilia, Integer>> porAmbiente) {
		boolean aoAr = Ambiente.doTipo(p.tipo()) == Ambiente.PRACA || Ambiente.doTipo(p.tipo()) == Ambiente.FEIRA;
		List<Comodo> comodos = Interiores.comodos(p, v);
		Ambiente[] ambientes = Interiores.ambientes(p, comodos);
		Map<Long, Interiores.Movel> porCelula = new HashMap<>();
		for (Interiores.Movel m : moveis) {
			long chave = ((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z();
			assertTrue(porCelula.put(chave, m) == null, "dois móveis na mesma célula: " + m);
			int lx = m.x() - p.x0();
			int ly = m.y() - p.piso();
			int lz = m.z() - p.z0();
			Peca aqui = v.em(lx, ly, lz);
			// a oficina do posto (a 4ª leva): o ar de dentro não é desenhado (o NADA), em cima do concreto
			boolean daOficina = aqui == Peca.NADA && v.em(lx, ly - 1, lz) == Peca.CONCRETO;
			assertTrue(aoAr ? !aqui.solida() : aqui == Peca.AR || daOficina, "fora do ar do Volume: " + m + " em " + aqui);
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
	private static List<Interiores.Movel> doComodo(Predio p, Comodo c, List<Interiores.Movel> moveis) {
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
			Ambiente[] amb = Interiores.ambientes(p, comodos);
			List<Interiores.Movel> moveis = Interiores.de(p, v);
			for (int c = 0; c < comodos.size(); c++) {
				if (amb[c] != Ambiente.ENFERMARIA || comodos.get(c).tamanho() < 20) {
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
}
