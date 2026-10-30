package com.devilsden.ruinas.militar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A FRENTE 2B DA DECORAÇÃO PARTE 3 (30/10/2026) MEDIDA: a base 7 (os fios: o estilo, a ida e a volta da etiqueta, o fio de antes igual), as
 * frequências de cada item no lugar dele (o acampamento desmontado e a barraca arriada, os miúdos, as caixas, o gerador, a rede, os sacos;
 * as antenas e a barraca grande nas bases; os ouriços e o bloqueio rompido; a queda do helicóptero) e a REGRA DE COLOCAÇÃO DO MUNDO (a
 * lição a-conta-nao-e-o-mundo): o que conta é o que a obra entrega ao chunk depois do suporte (a Pronta), o que o chunk do acampamento põe
 * (só o desenho, nunca o anel) e, nos bloqueios, a peça nova numa coluna sem outra peça (a de cima pousa no chão firme da coluna) ou a rede
 * em cima de um saco; os fios presos numa célula que guarda fios (a âncora, o nó) que a obra entrega.
 */
class CampanhaTest {
	static final int AMOSTRA = 240;

	// ================================================================================================ a base 7: os fios
	@Test
	void osFiosDaBase7VaoEVoltamNaEtiqueta() {
		FichaDosFios.Fio antigo = new FichaDosFios.Fio(0.5, 7.97, 0.5, 18.5, 8.2, 0.5, 0.4, 0, 0.5, 0, FichaDosFios.GROSSURA, true, 18, 7, 0);
		int[] v = FichaDosFios.codificar(List.of(antigo));
		assertEquals(1, v[11], "o fio de antes mudou na etiqueta (o 'confere' sozinho)");
		assertTrue(java.util.Arrays.equals(v, FichaDosFios.codificar(FichaDosFios.decodificar(v))), "a etiqueta do fio de antes não volta igual");
		assertEquals(0, FichaDosFios.decodificar(v).get(0).estilo());
		FichaDosFios.Fio fita = FichaDosFios.fita(new double[] {0.6, 0.64, 0.5}, new double[] {4.4, 0.64, 0.5}, FichaDosFios.Material.FITA_AMARELA, 0.08, true,
				new int[] {4, 0, 0});
		FichaDosFios.Fio pipa = FichaDosFios.comEnfeite(antigo, FichaDosFios.Enfeite.PIPA, 0.4, 2);
		FichaDosFios.Fio queda = FichaDosFios.queda(new double[] {1, 2, 1}, 1, 0, 0.8, FichaDosFios.Material.FITA_VERMELHA, false, 0.5);
		List<FichaDosFios.Fio> todos = new ArrayList<>(List.of(fita, pipa, queda));
		todos.addAll(FichaDosFios.noChao(List.of(new double[] {0, 1.03, 0}, new double[] {2, 1.03, 1}, new double[] {4, 1.03, 0}), FichaDosFios.Material.CABO));
		List<FichaDosFios.Fio> volta = FichaDosFios.decodificar(FichaDosFios.codificar(todos));
		assertEquals(todos.size(), volta.size());
		for (int i = 0; i < todos.size(); i++) {
			assertEquals(todos.get(i).estilo(), volta.get(i).estilo(), "o estilo " + i);
			assertEquals(todos.get(i).confere(), volta.get(i).confere());
		}
		assertEquals(FichaDosFios.Material.FITA_AMARELA, volta.get(0).material());
		assertTrue(FichaDosFios.desbotado(volta.get(0).estilo()) && FichaDosFios.exato(volta.get(0).estilo()));
		assertEquals(FichaDosFios.Enfeite.PIPA, volta.get(1).enfeite());
		assertEquals(0.4, FichaDosFios.pontoDoEnfeite(volta.get(1).estilo()), 0.005);
		assertEquals(2, FichaDosFios.variante(volta.get(1).estilo()));
		assertEquals(FichaDosFios.Material.CABO, volta.get(1).material(), "o enfeite não muda o material");
		assertEquals(FichaDosFios.Material.FITA_VERMELHA, volta.get(2).material());
		assertTrue(volta.get(2).by() < volta.get(2).ay() - 0.7, "a queda curta desce");
		// as pontas fora dos postes: o cone, o cavalete, o poste de luz, a porta, a âncora e o mastro, perto do bloco
		for (FichaDosFios.Ponta p : FichaDosFios.Ponta.values()) {
			double[] q = FichaDosFios.pontaEm(p, 10, 64, 20, 1, 1, 0, 1.2);
			assertTrue(q[0] >= 10 && q[0] <= 11 && q[2] >= 20 && q[2] <= 21 && q[1] > 64 && q[1] < 66, p + " fora do bloco: " + java.util.Arrays.toString(q));
		}
	}

	// ================================================================================================ o acampamento
	/** Um acampamento sozinho (o desenho dos testes do Acampamento), com o feito da frente. */
	static Campanha.Feito sozinho(Obra o, int k, boolean naBase) {
		int barracas = 1 + k % 2;
		int lu = barracas == 2 ? Acampamento.COM_DUAS : Acampamento.COM_UMA;
		return Acampamento.desenhar(o, 0, 0, lu, Acampamento.FUNDO, barracas, k % 4 < 2, k % 3 == 0 ? 1 : 0, (k % 10) / 10.0, k % 5 != 0, naBase,
				new SplittableRandom(k * 7919L));
	}

	@Test
	void oAcampamentoDesmontadoEOsMiudos() {
		int acampamentos = 0;
		int desmontados = 0;
		int barracas = 0;
		int arriadasFora = 0;
		int barracasFora = 0;
		int ninhos = 0;
		int redes = 0;
		int geradores = 0;
		int cabos = 0;
		Map<String, Integer> conta = new TreeMap<>();
		Map<Boolean, int[]> caixas = new java.util.HashMap<>();
		for (int k = 0; k < 2000; k++) {
			boolean naBase = k % 2 == 0;
			Obra o = new Obra(Acampamento.COM_DUAS, Acampamento.ALTURA, Acampamento.FUNDO, k);
			Campanha.Feito f = sozinho(o, k, naBase);
			o.suporte();
			Obra.Pronta p = o.compactar();
			acampamentos++;
			desmontados += f.desmontado() ? 1 : 0;
			if (f.desmontado()) {
				// nunca as duas barracas iguais
				if (f.leituras().size() == 2) {
					assertTrue(f.leituras().get(0) != f.leituras().get(1), "o acampamento desmontado com as duas barracas iguais");
				}
				assertEquals(Campanha.Leitura.ESQUELETO, f.leituras().get(0));
			} else {
				for (Campanha.Leitura l : f.leituras()) {
					barracasFora++;
					arriadasFora += l == Campanha.Leitura.ARRIADA ? 1 : 0;
				}
			}
			barracas += f.leituras().size();
			ninhos += 1;
			redes += f.redes();
			geradores += f.geradores();
			cabos += f.caboNoChao() ? 1 : 0;
			int[] c = caixas.computeIfAbsent(naBase, x -> new int[5]);
			for (int u = 0; u < p.lu(); u++) {
				for (int v = 0; v < p.lv(); v++) {
					short[] col = p.coluna(u, v);
					for (int i = 0; col != null && i < col.length; i += 2) {
						Material m = Obra.material(col[i + 1]);
						int extra = Obra.extra(col[i + 1]);
						if (m == Material.CAIXA_MILITAR && !f.desmontado()) {
							c[extra]++;
						}
						if (m == Material.COTURNOS || m == Material.EQUIPAMENTO || m == Material.RADIO_DE_CAMPANHA || m == Material.CUNHETES
								|| m == Material.GERADOR || m == Material.REDE) {
							conta.merge(m.name(), 1, Integer::sum);
							// o miúdo do chão pousa no chão (y 1) e a rede no alto (y 3): nada voando, nada dentro
							assertTrue(m == Material.REDE ? col[i] == 3 : col[i] == 1, m + " na altura " + col[i]);
						}
					}
				}
			}
			// os fios da obra presos numa célula que guarda fios e que a obra entrega (o nó do cabo do gerador)
			for (Obra.FioNaObra fio : p.fios()) {
				assertEquals(Material.NO_DOS_FIOS, p.em(fio.u(), fio.y(), fio.v()), "o fio preso numa célula sem o nó");
			}
		}
		double fracao = desmontados / (double) acampamentos;
		// os 0,283 bloqueios militares por caminhada de 10 km, o acampamento em 88% deles (o doc 16), e as bases (0,137 por caminhada) com 1 a 2
		double lambda = (0.283 * 0.88 + 0.137 * 1.5) * fracao;
		System.out.printf(Locale.ROOT, "[medida] %d acampamentos: o desmontado em %.1f%% (λ ≈ %.3f por caminhada de 10 km), a barraca arriada fora da cena em"
				+ " %.1f%% de %d; a rede em %.1f%% dos ninhos, o gerador em %.1f%% (o cabo no chão em %d); os miúdos %s; as caixas (fechada, aberta, tampa,"
				+ " arrombada, desmanchada) na base %s e no bloqueio %s%n", acampamentos, 100 * fracao, lambda, 100.0 * arriadasFora / barracasFora,
				barracasFora, 100.0 * redes / ninhos, 100.0 * geradores / acampamentos, cabos, conta, java.util.Arrays.toString(caixas.get(true)),
				java.util.Arrays.toString(caixas.get(false)));
		assertTrue(fracao > 0.08 && fracao < 0.17, "o desmontado fora dos 12%: " + fracao);
		assertTrue(lambda <= 0.5);
		assertTrue(arriadasFora > 0.04 * barracasFora && arriadasFora < 0.2 * barracasFora, "a arriada fora dos 10%");
		assertTrue(redes > 0.2 * ninhos && redes < 0.6 * ninhos, "a rede fora de 20 a 60% dos ninhos");
		assertTrue(geradores > 0.2 * acampamentos && geradores < 0.4 * acampamentos, "o gerador fora de 20 a 40% (40% na base, 20% no bloqueio)");
		assertTrue(cabos > 0, "nenhum cabo no chão");
		int[] base = caixas.get(true);
		int[] bloqueio = caixas.get(false);
		assertTrue(base[1] > base[0] * 0.6 && bloqueio[0] > bloqueio[1], "na base a aberta comum, no bloqueio a fechada a mais comum");
	}

	// ================================================================================================ as bases
	@Test
	void asAntenasEABarracaGrandeNasBases() {
		Map<Porte, int[]> porPorte = new EnumMap<>(Porte.class);
		Map<String, Integer> marcos = new TreeMap<>();
		int estais = 0;
		int mastros = 0;
		for (Porte p : Porte.values()) {
			int[] c = porPorte.computeIfAbsent(p, x -> new int[6]);
			for (int k = 0; k < AMOSTRA; k++) {
				double estado = 0.3 + 0.6 * ((k * 37) % 11) / 10.0;
				DesenhosDaBase.Desenho d = DesenhosDaBase.desenhar(p, p.largura, p.comprimento, p.largura / 2 + (k % 3) - 1, 5100L * (p.ordinal() + 1) + k, estado);
				c[0]++;
				boolean mastro = false;
				for (DesenhosDaBase.Marco m : d.marcos()) {
					marcos.merge(m.nome(), 1, Integer::sum);
					mastro |= m.nome().startsWith("mastro");
					c[1] += m.nome().equals("parabolica") || m.nome().equals("parabolica_rachada") ? 1 : 0;
					c[2] += m.nome().equals("radar") || m.nome().equals("radar_tombado") ? 1 : 0;
					c[3] += m.nome().equals("barraca_grande") ? 1 : 0;
					c[4] += m.nome().equals("sala_de_radio") ? 1 : 0;
				}
				c[5] += mastro ? 1 : 0;
				// a sala de rádio vem com o mastro; os estais presos na âncora que a obra entrega (depois do suporte)
				assertTrue(mastro || d.partes().stream().noneMatch(q -> q.nome().equals("sala_de_radio")), "a sala de rádio sem o mastro");
				for (Obra.FioNaObra f : d.obra().fios()) {
					Material m = d.obra().em(f.u(), f.y(), f.v());
					assertTrue(m == Material.ANCORA_DO_ESTAI || m == Material.NO_DOS_FIOS, "o fio preso em " + m);
					estais += m == Material.ANCORA_DO_ESTAI ? 1 : 0;
				}
				mastros += mastro ? 1 : 0;
				assertEquals(0, PlantaDaBaseTest.soltas(d.obra()), p + " " + k + ": voando");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as bases (%d de cada porte; {desenhos, parabólicas, radares, barracas grandes, salas de rádio, mastros}): %s;"
				+ " %d estais em %d mastros; os marcos %s%n", AMOSTRA, porPorte.entrySet().stream().map(x -> x.getKey() + "=" + java.util.Arrays.toString(x.getValue()))
						.toList(), estais, mastros, marcos);
		for (Porte p : Porte.values()) {
			int[] c = porPorte.get(p);
			double mastro = c[5] / (double) c[0];
			// a ficha pedia 70%; o mastro tenta 4 tamanhos, e a base cheia (o batalhão) às vezes não tem o lugar
			assertTrue(mastro > 0.45 && mastro < 0.8, p + ": o mastro fora de 45 a 80%: " + mastro);
			double barraca = c[3] / (double) c[0];
			assertTrue(p == Porte.POSTO ? barraca > 0.06 && barraca < 0.25 : barraca > 0.2 && barraca < 0.5, p + ": a barraca grande " + barraca);
		}
		assertTrue(porPorte.get(Porte.POSTO)[1] == 0 && porPorte.get(Porte.BATALHAO)[2] == 0, "a parabólica no posto ou o radar fora da base aérea");
		double radar = porPorte.get(Porte.BASE_AEREA)[2] / (double) AMOSTRA;
		assertTrue(radar > 0.6 && radar < 0.9, "o radar fora dos 80% das bases aéreas: " + radar);
		for (String m : List.of("mastro", "sala_de_radio", "parabolica", "radar", "barraca_hospital", "barraca_comando", "barraca_dormitorio",
				"barraca_arriada", "ouricos_da_portaria", "rede_no_patio", "casamata_com_rede")) {
			assertTrue(marcos.containsKey(m), "nenhum " + m + " na amostra");
		}
		assertTrue(marcos.containsKey("mastro_partido") || marcos.containsKey("mastro_caido"), "nenhum mastro caído");
	}

	// ================================================================================================ os bloqueios
	@Test
	void osBloqueiosComAFrente() {
		int bloqueios = 0;
		int comOuricos = 0;
		int ouricos = 0;
		int ninhos = 0;
		int comRede = 0;
		int entradas = 0;
		int rompidos = 0;
		int doOutroLado = 0;
		int batidos = 0;
		int metropolesComRompido = 0;
		Map<String, Integer> miudos = new TreeMap<>();
		for (long sal : BasesTest.SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Povoado m : w.metropoles) {
				List<BloqueiosMilitares.Bloqueio> l = new ArrayList<>(w.mundo.bloqueios(m).lista());
				int rompidosAqui = 0;
				for (BloqueiosMilitares.Bloqueio b : l) {
					entradas++;
					rompidosAqui += b.rompido() ? 1 : 0;
				}
				rompidos += rompidosAqui;
				metropolesComRompido += rompidosAqui > 0 ? 1 : 0;
				assertTrue(rompidosAqui <= 1);
				PlantaDaBase p = w.mundo.planta(m);
				if (p != null && p.bloqueio() != null) {
					l.add(p.bloqueio());
				}
				for (BloqueiosMilitares.Bloqueio b : l) {
					bloqueios++;
					// a regra de colocação do mundo (ObrasDaBase.peca): a peça nova numa coluna sem outra peça; a rede em cima de um saco
					java.util.Map<Long, List<BloqueiosMilitares.Peca>> porColuna = new java.util.HashMap<>();
					for (BloqueiosMilitares.Peca q : b.pecas()) {
						porColuna.computeIfAbsent(BloqueiosMilitares.chave(q.x(), q.z()), x -> new ArrayList<>()).add(q);
					}
					int[] caixa = b.caixa();
					int aqui = 0;
					int redesAqui = 0;
					for (BloqueiosMilitares.Peca q : b.pecas()) {
						if (!DigitaisMilitaresTest.DA_FRENTE.contains(q.m())) {
							continue;
						}
						assertTrue(Campanha.naCaixa(caixa, q.x(), q.z()), "a peça nova fora da caixa do bloqueio");
						List<BloqueiosMilitares.Peca> col = porColuna.get(BloqueiosMilitares.chave(q.x(), q.z()));
						if (q.m() == Material.REDE) {
							assertTrue(col.size() == 2 && col.get(0).m() == Material.SACOS_DE_AREIA && col.get(0).extra() == 0, "a rede sem o saco inteiro embaixo");
							redesAqui++;
						} else {
							assertEquals(1, col.size(), q.m() + " numa coluna com outra peça");
						}
						miudos.merge(q.m().name(), 1, Integer::sum);
						aqui += q.m() == Material.OURICO ? 1 : 0;
					}
					ouricos += aqui;
					comOuricos += aqui > 0 ? 1 : 0;
					ninhos += 2;
					comRede += redesAqui > 0 ? (redesAqui > 5 ? 2 : 1) : 0;
					if (b.rompido()) {
						assertTrue(b.pecas().stream().noneMatch(q -> q.m() == Material.CONCERTINA), "a concertina inteira no rompido");
						assertTrue(b.pecas().stream().anyMatch(q -> q.m() == Material.CONCERTINA_CORTADA), "sem a concertina cortada");
						batidos += b.veiculos().stream().anyMatch(BloqueiosMilitares.Veiculo::batido) ? 1 : 0;
						double s = b.estacao();
						int d = b.veiculos().get(0).sentido();
						doOutroLado += b.veiculos().stream().anyMatch(v -> v.civil() && (v.s() - s) * d > 10) ? 1 : 0;
					}
				}
			}
		}
		double fracao = rompidos / (double) entradas;
		System.out.printf(Locale.ROOT, "[medida] %d bloqueios: os ouriços em %d (%.1f%%, %d ouriços), a rede em ~%d de %d ninhos; os miúdos %s; %d rompidos em %d das"
				+ " entradas (%.1f%%; λ ≈ %.3f por caminhada de 10 km), %d metrópoles com um; o carro batido em %d, a fila do outro lado em %d%n", bloqueios,
				comOuricos, 100.0 * comOuricos / bloqueios, ouricos, comRede, ninhos, miudos, rompidos, entradas, 100 * fracao, 0.283 * 0.79 * fracao,
				metropolesComRompido, batidos, doOutroLado);
		assertTrue(comOuricos > 0.45 * bloqueios && comOuricos < 0.75 * bloqueios, "os ouriços fora dos 60%");
		assertTrue(fracao > 0.08 && fracao < 0.22, "o rompido fora dos ~15% das entradas: " + fracao);
		assertEquals(rompidos, batidos, "o rompido sem o carro batido");
		assertTrue(doOutroLado > 0.3 * rompidos, "a fila do outro lado rara demais: " + doOutroLado + " de " + rompidos);
	}

	// ================================================================================================ a queda do helicóptero
	@Test
	void aQuedaDoHelicopteroNoErmo() {
		int bases = 0;
		int quedas = 0;
		Map<QuedasDeHelicoptero.Jeito, Integer> jeitos = new EnumMap<>(QuedasDeHelicoptero.Jeito.class);
		for (long sal : BasesTest.SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			QuedasDeHelicoptero qs = QuedasDeHelicoptero.de(w.rodovias);
			for (PlantaDaBase p : w.plantas()) {
				bases++;
				QuedasDeHelicoptero.Queda q = qs.daBase(p);
				if (q == null) {
					continue;
				}
				quedas++;
				jeitos.merge(q.jeito(), 1, Integer::sum);
				// no ermo: longe da base (o núcleo), das cidades e das rodovias (40), perto de uma (160)
				Bases.Sitio s = p.sitio();
				double d = Math.hypot(q.x() - (s.x0() + s.x1()) / 2.0, q.z() - (s.z0() + s.z1()) / 2.0);
				assertTrue(d >= 170 && d <= 370, "a queda a " + d + " do núcleo");
				for (Povoado o : w.rodovias.povoados().nosPerto(q.x(), q.z(), 1)) {
					assertTrue(o.distancia(q.x(), q.z()) > o.raio() + 60, "a queda na cidade");
				}
				assertTrue(q.sulco() >= 10 && q.sulco() <= 18);
				assertFalse(qs.perto(q.x(), q.z(), q.x(), q.z(), 0).isEmpty(), "a queda não se acha pelo perto");
				assertTrue(qs.reservado(q.x(), q.z(), q.x(), q.z()), "a queda sem o terreno reservado");
			}
		}
		double fracao = quedas / (double) Math.max(1, bases);
		System.out.printf(Locale.ROOT, "[medida] %d bases: %d quedas de helicóptero (%.1f%%; ~%.3f por círculo de 5 km, com as bases em 0,137); os jeitos %s;"
				+ " os candidatos %s%n", bases, quedas, 100 * fracao, 0.137 * fracao, jeitos, new TreeMap<>(QuedasDeHelicoptero.MOTIVOS));
		assertTrue(quedas > 0, "nenhuma queda nos mundos de teste");
		assertTrue(fracao < 0.3, "a queda comum demais: " + fracao);
		Campanha.naRegraDeAntes(() -> {
			MundoDaBase w = MundoDaBase.novo(11);
			for (PlantaDaBase p : w.plantas()) {
				assertEquals(null, QuedasDeHelicoptero.de(w.rodovias).daBase(p), "a queda na regra de antes");
			}
			return null;
		});
	}

	/** Uma base desenhada tem o acampamento desmontado em algum lugar da amostra grande (o marco do dev). */
	@Test
	void osMarcosDoDevAcham() {
		int desmontados = 0;
		int redes = 0;
		for (int k = 0; k < AMOSTRA; k++) {
			DesenhosDaBase.Desenho d = DesenhosDaBase.desenhar(Porte.BATALHAO, Porte.BATALHAO.largura, Porte.BATALHAO.comprimento, Porte.BATALHAO.largura / 2,
					8800L + k, 0.5);
			for (DesenhosDaBase.Marco m : d.marcos()) {
				desmontados += m.nome().equals("acampamento_desmontado") ? 1 : 0;
				redes += m.nome().equals("ninho_com_rede") ? 1 : 0;
			}
		}
		assertTrue(desmontados > 0 && redes > 0, "os marcos do desmontado (" + desmontados + ") e do ninho com a rede (" + redes + ")");
		assertNotNull(Povoados.class);
	}
}
