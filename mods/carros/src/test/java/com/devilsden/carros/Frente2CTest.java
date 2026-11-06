package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuartelEDelegacia;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FRENTE 2C DA DECORAÇÃO PARTE 3 (a onda 2, 30/10/2026; o Carros): as frequências de cada lugar no mundo 11 (ComposicoesTest.mundo: as
 * metrópoles, os aeroportos, as bases, as rodovias), contra a lista (o raro fica raro); a regra do mundo para cada veículo posto (o desenho do lote
 * com o Vagas.cabe, a caixa do pátio do aeroporto, nada encostado); e a PROVA DO LIMITE: na regra de antes (RegraDa2C.naRegraDeAntes), os
 * veículos de cada chunk são os de antes, exatos; com a 2C, só os dela entram e só as viaturas, as ambulâncias e os carros do resgate trocam, e
 * todo veículo novo sai inteiro (cada chunk com uma célula dele o lista). Os números vão no [medida] (o -i do gradle).
 */
class Frente2CTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	private static Set<Long> colunas(Carro c) {
		Set<Long> s = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			s.add(chave(cel.x(), cel.z()));
		}
		return s;
	}

	private static boolean dividem(Carro a, Carro b) {
		Set<Long> s = colunas(a);
		s.retainAll(colunas(b));
		return !s.isEmpty();
	}

	@Test
	void naCidadeOCamburaoOPatioAsBaiasOTreinoEOHospital() {
		Rodovias r = ComposicoesTest.mundo(11);
		int delegacias = 0;
		int comViatura = 0;
		int camburoes = 0;
		int comPatio = 0;
		int patios = 0;
		int veiculosNoPatio = 0;
		Map<NoPatioDaDelegacia.Arranjo, Integer> arranjos = new HashMap<>();
		int quarteis = 0;
		int comBaias = 0;
		int comCena = 0;
		int caminhoes = 0;
		Map<NoQuartel.EstadoDaBaia, Integer> estados = new HashMap<>();
		int comPatioDoQuartel = 0;
		int treinos = 0;
		int hospitais = 0;
		int comAmbulancia = 0;
		int caixas = 0;
		int marquises = 0;
		int socorros = 0;
		int presidios = 0;
		int camburoesNoPresidio = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			PlantaDaMetropole planta = r.plantaDaMetropole(m);
			for (Predio p : planta.predios()) {
				Volume v = null;
				if (p.tipo() == Predio.Tipo.DELEGACIA) {
					delegacias++;
					List<Carro> frente = NaFrente.doPredio(r, p);
					if (frente.stream().anyMatch(c -> c.tipo() == TipoDeCarro.POLICIA)) {
						comViatura++;
						List<Carro> com = Camburoes.daFrente(r, p, frente);
						camburoes += (int) com.stream().filter(Camburoes::camburao).count();
						assertEquals(frente.size(), com.size(), "a troca não aumenta");
					}
					v = r.volume(p, planta.explosoes());
					if (QuartelEDelegacia.patioDeTrasDaDelegacia(p, v) != null) {
						comPatio++;
					}
					NoPatioDaDelegacia.Patio pt = NoPatioDaDelegacia.doPredio(r, planta, p);
					if (pt.arranjo() != null) {
						patios++;
						arranjos.merge(pt.arranjo(), 1, Integer::sum);
						veiculosNoPatio += pt.veiculos().size();
						conferirNoLote(pt.veiculos(), p, v);
					}
				}
				if (p.tipo() == Predio.Tipo.BOMBEIROS) {
					quarteis++;
					v = r.volume(p, planta.explosoes());
					if (!QuartelEDelegacia.baiasDoQuartel(p, v).isEmpty()) {
						comBaias++;
					}
					if (QuartelEDelegacia.patioDeTrasDoQuartel(p, v) != null) {
						comPatioDoQuartel++;
					}
					NoQuartel.Quartel q = NoQuartel.doPredio(r, planta, p);
					comCena += q.baias().isEmpty() ? 0 : 1;
					for (NoQuartel.Baia b : q.baias()) {
						estados.merge(b.estado(), 1, Integer::sum);
						if (b.veiculo() != null) {
							caminhoes++;
							assertTrue(b.retangulo().contem((int) Math.floor(b.veiculo().x()), (int) Math.floor(b.veiculo().z())), "o caminhão na baia dele");
						}
					}
					treinos += q.veiculos().stream().anyMatch(c -> c.tipo() == TipoDeCarro.HATCH_SEM_TETO || c.tipo() == TipoDeCarro.SEDA_SEM_TETO) ? 1 : 0;
					List<Carro> grandes = q.veiculos().stream().filter(c -> c.tipo().categoria != TipoDeCarro.Categoria.PECA).toList();
					conferirNoLote(grandes, p, v);
				}
				if (p.tipo() == Predio.Tipo.HOSPITAL) {
					hospitais++;
					List<Carro> frente = NaFrente.doPredio(r, p);
					if (!frente.isEmpty()) {
						comAmbulancia++;
						NoHospital.Frente f = NoHospital.doPredio(r, planta, p, frente);
						Carro a = f.veiculos().get(0);
						caixas += a.tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA ? 1 : 0;
						marquises += f.naMarquise() ? 1 : 0;
						socorros += f.socorro() != null ? 1 : 0;
						if (f.naMarquise()) {
							v = v != null ? v : r.volume(p, planta.explosoes());
							assertTrue(Vagas.cabe(a, p, v, List.of()), "a ambulância da marquise cabe no desenho do mundo");
						}
					}
				}
			}
		}
		// ⛑ 30/10/2026 (o diagnóstico do mundo da semente 20261003): os bloqueios das cidades e os presídios, cada um uma vez (a viatura do
		// bloqueio fica dentro da reserva do próprio bloqueio: a troca só olha as reservas que a de hoje não encosta)
		Set<Long> vistos = new HashSet<>();
		int viaturasNoBloqueio = 0;
		int camburoesNoBloqueio = 0;
		int viaturasNoPresidio = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			int a = m.raio() + 200;
			for (Bloqueios.Bloqueio b : r.bloqueiosDasCidadesPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 24)) {
				if (!vistos.add(b.t().semente() ^ Double.doubleToLongBits(b.estacao()))) {
					continue;
				}
				List<Carro> deHoje = NoBloqueio.doBloqueio(b, r);
				List<Carro> com = Camburoes.doBloqueio(r, b);
				assertEquals(deHoje.size(), com.size(), "a troca do bloqueio não aumenta");
				viaturasNoBloqueio += (int) deHoje.stream().filter(c -> c.tipo() == TipoDeCarro.POLICIA).count();
				camburoesNoBloqueio += (int) com.stream().filter(Camburoes::camburao).count();
			}
			for (com.devilsden.ruinas.cidade.Planta pl : r.plantasPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a)) {
				for (Predio p : pl.predios()) {
					if (p.tipo() != Predio.Tipo.PRESIDIO || !vistos.add(p.semente())) {
						continue;
					}
					presidios++;
					java.util.function.Supplier<Volume> desenho = () -> r.volume(p, pl.explosoes());
					List<Carro> deHoje = NoPresidio.doPredio(pl, p, desenho);
					viaturasNoPresidio += (int) deHoje.stream().filter(c -> c.tipo() == TipoDeCarro.POLICIA).count();
					camburoesNoPresidio += (int) Camburoes.doPresidio(r, pl, p, desenho, deHoje).stream().filter(Camburoes::camburao).count();
				}
			}
		}
		System.out.printf("[medida] delegacias %d (com a viatura na frente %d, o camburão %d); com o pátio de trás %d, o pátio de apreensão %d"
				+ " (%s), %d veículos%n", delegacias, comViatura, camburoes, comPatio, patios, arranjos, veiculosNoPatio);
		System.out.printf("[medida] os bloqueios das cidades: %d viaturas, %d camburões; %d presídios: %d viaturas, %d camburões%n", viaturasNoBloqueio,
				camburoesNoBloqueio, presidios, viaturasNoPresidio, camburoesNoPresidio);
		System.out.printf("[medida] quartéis %d (com as baias %d, a cena %d, os caminhões %d, as baias %s; o pátio de trás %d, o treino %d)%n",
				quarteis, comBaias, comCena, caminhoes, estados, comPatioDoQuartel, treinos);
		System.out.printf("[medida] hospitais %d (a ambulância na frente %d: a de caixa %d, na marquise %d, o socorro %d)%n", hospitais, comAmbulancia,
				caixas, marquises, socorros);
		assertTrue(camburoes > 0 && camburoes <= comViatura * 0.5, "o camburão troca ~30% das viaturas da frente");
		assertTrue(camburoesNoBloqueio > 0 && camburoesNoBloqueio <= viaturasNoBloqueio * 0.45, "o camburão troca ~25% das viaturas dos bloqueios");
		assertTrue(patios > 0 && patios <= delegacias * 0.4, "o pátio de apreensão é ocasional");
		assertTrue(caminhoes > 0, "algum caminhão na baia");
		// a resposta do dono (01/11/2026): o caminhão na baia em ~15 de 25 cenas (eram 5 de 25); a cena perto dos 40% de antes
		assertTrue(caminhoes >= comCena * 0.45 && caminhoes <= comCena * 0.75, "o caminhão fora de 45 a 75% das cenas: " + caminhoes + " de " + comCena);
		assertTrue(comCena >= comBaias * 0.3 && comCena <= comBaias * 0.55, "a cena fora de 30 a 55% dos quartéis com as baias: " + comCena + " de " + comBaias);
		assertTrue(caixas + marquises > 0, "alguma ambulância da 2C");
	}

	/**
	 * A RESPOSTA DO DONO NAS BAIAS (01/11/2026; o conserto de 05/11/2026): o LIMITE. Nos quartéis das metrópoles do mundo 11, a conta do quartel
	 * na RegraDasRespostas de antes e com ela: o treino (o carro cortado, as pilhas, o teto, a porta) e os miúdos iguais; o caminhão de antes
	 * fica, na mesma baia e igual; o que muda são só as baias (a cena que entra ou sai, o caminhão novo no lugar da mancha ou da vazia).
	 */
	@Test
	void aRespostaDoDonoSoMudaAsBaias() {
		Rodovias r = ComposicoesTest.mundo(11);
		int quarteis = 0;
		int iguais = 0;
		int cenasAntes = 0;
		int cenasHoje = 0;
		int caminhoesAntes = 0;
		int caminhoesHoje = 0;
		int ganharam = 0;
		int perderam = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			PlantaDaMetropole planta = r.plantaDaMetropole(m);
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BOMBEIROS) {
					continue;
				}
				quarteis++;
				Volume v = r.volume(p, planta.explosoes());
				Frota.Cidade cidade = NoPatioDaDelegacia.cidadeDa(planta, p.semente());
				NoQuartel.Quartel antes = com.devilsden.ruinas.cidade.RegraDasRespostas.naRegraDeAntes(() -> NoQuartel.sortear(p, v, cidade));
				NoQuartel.Quartel hoje = NoQuartel.sortear(p, v, cidade);
				Set<Carro> nasBaiasAntes = new HashSet<>();
				Set<Carro> nasBaiasHoje = new HashSet<>();
				for (NoQuartel.Baia b : antes.baias()) {
					if (b.veiculo() != null) {
						nasBaiasAntes.add(b.veiculo());
						assertTrue(hoje.baias().contains(b), "o caminhão de antes saiu da baia dele: " + b);
					}
				}
				for (NoQuartel.Baia b : hoje.baias()) {
					if (b.veiculo() != null) {
						nasBaiasHoje.add(b.veiculo());
					}
				}
				assertEquals(antes.veiculos().stream().filter(c -> !nasBaiasAntes.contains(c)).toList(),
						hoje.veiculos().stream().filter(c -> !nasBaiasHoje.contains(c)).toList(), "o treino mudou com a resposta");
				assertEquals(antes.miudos(), hoje.miudos(), "os miúdos do treino mudaram com a resposta");
				cenasAntes += antes.baias().isEmpty() ? 0 : 1;
				cenasHoje += hoje.baias().isEmpty() ? 0 : 1;
				caminhoesAntes += nasBaiasAntes.size();
				caminhoesHoje += nasBaiasHoje.size();
				ganharam += antes.baias().isEmpty() && !hoje.baias().isEmpty() ? 1 : 0;
				perderam += !antes.baias().isEmpty() && hoje.baias().isEmpty() ? 1 : 0;
				iguais += antes.equals(hoje) ? 1 : 0;
			}
		}
		System.out.printf("[medida] a resposta nas baias: %d quartéis (%d iguais); as cenas %d -> %d (%d entraram, %d saíram); os caminhões %d -> %d%n",
				quarteis, iguais, cenasAntes, cenasHoje, ganharam, perderam, caminhoesAntes, caminhoesHoje);
		assertTrue(caminhoesHoje > caminhoesAntes && iguais > 0, "a resposta não mudou as baias");
	}

	/** Cada veículo dentro do lote, no desenho do mundo (Vagas.cabe), sem dividir coluna com outro (as pilhas de pneus ficam debaixo do carro). */
	private static void conferirNoLote(List<Carro> l, Predio p, Volume v) {
		for (int i = 0; i < l.size(); i++) {
			Carro a = l.get(i);
			if (a.tipo() == TipoDeCarro.PECA_PNEUS_EMPILHADOS) {
				continue;
			}
			assertTrue(Vagas.cabe(a, p, v, List.of()), a + ": cabe no desenho do mundo");
			for (int j = i + 1; j < l.size(); j++) {
				if (l.get(j).tipo() != TipoDeCarro.PECA_PNEUS_EMPILHADOS) {
					assertFalse(dividem(a, l.get(j)), a + " encosta em " + l.get(j));
				}
			}
		}
	}

	@Test
	void oResgateNaRodoviaERaro() {
		Rodovias r = ComposicoesTest.mundo(11);
		Set<Long> vistos = new HashSet<>();
		double km = 0;
		int cenas = 0;
		int comCaminhao = 0;
		int miudos = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (Trecho t : r.trechosPerto(m.x() - 3000, m.z() - 3000, m.x() + 3000, m.z() + 3000)) {
				if (t.rua() || t.ferrovia() || !vistos.add(t.semente())) {
					continue;
				}
				km += t.comprimento() / 1000.0;
				for (Resgates.Cena c : Resgates.daRodovia(r, t)) {
					cenas++;
					comCaminhao += c.veiculos().stream().anyMatch(v -> v.tipo() == TipoDeCarro.BOMBEIRO || v.tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA) ? 1 : 0;
					miudos += c.miudos().size();
					Carro cortado = c.veiculos().get(0);
					assertTrue(cortado.tipo() == TipoDeCarro.HATCH_SEM_TETO || cortado.tipo() == TipoDeCarro.SEDA_SEM_TETO, "o primeiro é o cortado");
					List<Carro> frota = new ArrayList<>(Frota.daEstrada(r, t));
					frota.removeIf(v -> v.semente() == c.carro());
					for (Carro v : c.veiculos()) {
						assertFalse(NaFrente.encostaEmAlgum(v, frota), v + ": encosta num carro da rodovia");
					}
				}
			}
		}
		double lambda = km > 0 ? cenas / (km / 10) : 0;
		System.out.printf("[medida] o resgate interrompido: %d cenas em %.0f km de rodovia (λ = %.3f por 10 km), %d com o caminhão, %d miúdos%n", cenas, km,
				lambda, comCaminhao, miudos);
		assertTrue(cenas > 0, "algum resgate");
		assertTrue(lambda <= 0.2, "o resgate é raríssimo (a ficha: λ ≤ 0,1; a margem da amostra)");
	}

	@Test
	void oAtendimentoDeSoloNosAeroportos() {
		Rodovias r = ComposicoesTest.mundo(11);
		int aeroportos = 0;
		int comCena = 0;
		int posicoes = 0;
		Map<TipoDeCarro, Integer> tipos = new HashMap<>();
		int engatados = 0;
		int esteirasErguidas = 0;
		int miudos = 0;
		int motores = 0;
		Set<Long> vistos = new HashSet<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (PlantaDoAeroporto p : r.aeroportos().perto(m.x() - 2000, m.z() - 2000, m.x() + 2000, m.z() + 2000, 0)) {
				if (!vistos.add(p.sitio().semente())) {
					continue;
				}
				aeroportos++;
				AtendimentoDeSolo.Patio pt = AtendimentoDeSolo.doAeroporto(p);
				comCena += pt.posicaoDaCena() >= 0 ? 1 : 0;
				posicoes += (int) p.lugaresDeAviao().stream().filter(l -> l.onde() == PlantaDoAeroporto.Onde.POSICAO).count();
				List<Caixa> deHoje = new ArrayList<>();
				for (NoAeroporto.NoPatio v : NoAeroporto.doAeroporto(p)) {
					deHoje.add(NoAeroporto.caixa(v.carro(), v.mecanismo()));
				}
				for (NoAeroporto.NoPatio v : pt.veiculos()) {
					tipos.merge(v.carro().tipo(), 1, Integer::sum);
					engatados += v.carro().tipo() == TipoDeCarro.REBOCADOR_DE_AVIOES && (v.carro().extras() & TipoDeCarro.REBOCADOR_DE_AVIOES.bit("barra_frente")) != 0
							? 1 : 0;
					esteirasErguidas += v.carro().tipo() == TipoDeCarro.ESTEIRA_DE_PORAO && v.mecanismo().lanca() > 0 ? 1 : 0;
					Caixa k = NoAeroporto.caixa(v.carro(), v.mecanismo());
					for (Caixa o : deHoje) {
						assertFalse(k.cruza(o, 0.05), v.carro() + ": encosta num veículo de hoje do pátio");
					}
					assertTrue(Pegada.temMeio(v.carro()), "o bloco do meio");
				}
				miudos += pt.miudos().size();
				motores += Destrocos2C.doAeroporto(p, r).size();
			}
		}
		System.out.printf("[medida] %d aeroportos (%d posições; a cena em %d): %s; engatados %d, esteiras erguidas %d, %d miúdos; %d motores no berço"
				+ " nos hangares%n", aeroportos, posicoes, comCena, tipos, engatados, esteirasErguidas, miudos, motores);
		// ⛑ 30/10/2026 (a 2ª revisão do integrador: "um zero na medida é defeito"): o mínimo de cada linha do atendimento no mundo de amostra
		assertTrue(aeroportos > 0, "algum aeroporto");
		assertTrue(tipos.getOrDefault(TipoDeCarro.GERADOR_DE_SOLO, 0) > 0, "algum gerador");
		assertTrue(tipos.getOrDefault(TipoDeCarro.REBOCADOR_DE_AVIOES, 0) > 0, "algum rebocador");
		assertTrue(engatados > 0, "algum rebocador engatado pela barra na roda do nariz");
		assertTrue(tipos.getOrDefault(TipoDeCarro.PECA_BARRA_DE_REBOQUE, 0) > 0, "alguma barra solta");
		assertTrue(tipos.getOrDefault(TipoDeCarro.ESTEIRA_DE_PORAO, 0) > 0, "alguma esteira");
		assertTrue(esteirasErguidas > 0, "alguma esteira erguida na porta do porão");
		assertTrue(comCena > 0, "alguma cena do atendimento parado");
		assertTrue(motores > 0, "algum motor no berço");
	}

	@Test
	void oCacaEmManutencaoEOsPertencesNasBases() {
		int bases = 0;
		int cacas = 0;
		int comAcessorio = 0;
		int noMacaco = 0;
		int pecas = 0;
		int bloqueios = 0;
		int comPertences = 0;
		int malas = 0;
		Set<Long> vistos = new HashSet<>();
		// os mundos 11 e 22 (o 11 não tem base aérea: os caças vêm do 22; o MilitaresSemSobreposicaoTest usa os dois)
		for (long sal : new long[] {11, 22}) {
		Rodovias r = ComposicoesTest.mundo(sal);
		BasesDoMundo mundo = BasesDoMundo.de(r);
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (PlantaDaBase p : mundo.perto(m.x() - 4000, m.z() - 4000, m.x() + 4000, m.z() + 4000, 0)) {
				if (!vistos.add(p.sitio().semente())) {
					continue;
				}
				bases++;
				List<Carro> antes = NaBase.daBase(p);
				NaBase2C.DaBase d = NaBase2C.daBase(p, antes);
				TipoDeCarro t = TipoDeCarro.CACA;
				int novos = 0;
				for (Carro c : d.veiculos()) {
					if (c.tipo() == t) {
						cacas++;
						int do2C = c.extras() & (t.bit("trem_calcos") | t.bit("trem_macaco") | t.bit("tubeira_aberta") | t.bit("vedacoes")
								| t.bit("vedacao_do_canopi") | t.bit("via_escada"));
						comAcessorio += do2C != 0 ? 1 : 0;
						noMacaco += (c.extras() & t.bit("trem_macaco")) != 0 ? 1 : 0;
					}
					if (c.tipo().categoria == TipoDeCarro.Categoria.PECA) {
						pecas++;
						novos++;
					}
				}
				assertEquals(antes.size() + novos, d.veiculos().size(), "a 2C só acrescenta as peças do hangar");
				for (int i = 0; i < d.veiculos().size(); i++) {
					for (int j = i + 1; j < d.veiculos().size(); j++) {
						Carro a = d.veiculos().get(i);
						Carro b = d.veiculos().get(j);
						if (a.tipo().categoria == TipoDeCarro.Categoria.PECA || b.tipo().categoria == TipoDeCarro.Categoria.PECA) {
							assertFalse(dividem(a, b), a + " encosta em " + b);
						}
					}
				}
			}
			for (BloqueiosMilitares.Bloqueio b : mundo.bloqueiosPerto(m.x() - 4000, m.z() - 4000, m.x() + 4000, m.z() + 4000, 0)) {
				if (b.t() == null || !"entrada".equals(b.onde()) || b.rompido() || !vistos.add(b.t().semente() ^ Double.doubleToLongBits(b.estacao()))) {
					continue;
				}
				bloqueios++;
				NaBase2C.DaBase d = NaBase2C.doBloqueio(b, NaBase.doBloqueio(b, r));
				if (d.mancha() != null) {
					comPertences++;
					malas += d.miudos().size();
				}
			}
		}
		}
		System.out.printf("[medida] %d bases: %d caças (%d com os acessórios de solo, %d no macaco), %d peças no hangar do caça; %d bloqueios das"
				+ " entradas: os pertences em %d (%d malas)%n", bases, cacas, comAcessorio, noMacaco, pecas, bloqueios, comPertences, malas);
		// ⛑ 30/10/2026 (a 2ª revisão do integrador: "um zero na medida é defeito"): o mínimo de cada linha nas bases da amostra
		assertTrue(cacas > 0 && comAcessorio > 0, "algum caça em manutenção");
		assertTrue(noMacaco > 0, "algum caça no macaco tripé");
		assertTrue(pecas > 0, "alguma peça no hangar do caça");
		assertTrue(comPertences > 0 && malas > 0, "algum bloqueio com os pertences largados");
		assertTrue(comPertences <= Math.max(2, bloqueios * 0.45), "os pertences são raros");
	}

	@Test
	void asMalasNovasNaMesmaCelula() {
		int novas = 0;
		int carrinhos = 0;
		for (int k = 0; k < 4000; k++) {
			Avioes.Miudo m = new Avioes.Miudo(k * 7, 64, k * 13, k % 3 == 0, k % 3, k % 4, k % 4, 0);
			Miudos2C.Miudo n = Destrocos2C.trocar(m);
			if (n != null) {
				assertEquals(m.x(), n.x());
				assertEquals(m.y(), n.y());
				assertEquals(m.z(), n.z());
				novas += m.chapa() ? 0 : 1;
				carrinhos += n.coisa() == Miudos2C.Coisa.CARRINHO_DE_BORDO ? 1 : 0;
			}
			assertEquals(null, RegraDa2C.naRegraDeAntes(() -> Destrocos2C.trocar(m)), "na regra de antes, a mala de hoje");
		}
		System.out.printf("[medida] das %d malas, %d viram uma das novas; das %d chapas, %d viram o carrinho de bordo%n", 4000 - 1334, novas, 1334, carrinhos);
		assertTrue(novas > 800 && novas < 1700, "metade das malas, menos a de hoje sorteada (20%)");
		assertTrue(carrinhos > 0, "algum carrinho de bordo (a 2ª revisão do integrador: o mínimo de cada linha)");
	}

	@Test
	void aRegraDeAntesSaiExataEA2CSoAcrescentaOsDela() {
		Rodovias r = ComposicoesTest.mundo(11);
		Set<Long> chunks = new LinkedHashSet<>();
		int metro = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			if (metro++ >= 2) {
				break;
			}
			int a = m.raio() + 40;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					chunks.add(chave(x0 >> 4, z0 >> 4));
				}
			}
		}
		// e em volta de 20 resgates da rodovia
		int resgates = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (Trecho t : r.trechosPerto(m.x() - 3000, m.z() - 3000, m.x() + 3000, m.z() + 3000)) {
				if (t.rua() || t.ferrovia() || resgates >= 20) {
					continue;
				}
				for (Resgates.Cena c : Resgates.daRodovia(r, t)) {
					resgates++;
					Carro v = c.veiculos().get(0);
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							chunks.add(chave(Math.floorDiv((int) v.x(), 16) + dx, Math.floorDiv((int) v.z(), 16) + dz));
						}
					}
				}
			}
		}
		int trocados = 0;
		int novos = 0;
		Map<Carro, Set<Long>> listados = new HashMap<>();
		for (long k : chunks) {
			final int cx = (int) (k >> 32) * 16;
			final int cz = (int) k * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
			// ⛑ 06/11/2026 (a frente 4C): a prova da 2C na regra de antes da 4C (a frota dos bombeiros nas baias vazias, a perfuratriz e o
			// pipa da mina e as trocas no lugar dela leem o que as frentes de antes puseram; a prova da 4C é o Frente4CTest)
			List<Carro> antes = RegraDa4C.naRegraDeAntes(() -> RegraDa2C.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros()));
			List<Carro> hoje = RegraDa4C.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros());
			Set<Carro> da2C = new HashSet<>(NoPatioDaDelegacia.perto(r, cx, cz, cx + 15, cz + 15));
			da2C.addAll(NoQuartel.perto(r, cx, cz, cx + 15, cz + 15).veiculos());
			Resgates.Troca rt = Resgates.perto(r, cx, cz, cx + 15, cz + 15);
			da2C.addAll(rt.veiculos());
			Map<Long, Carro> deHojePorSemente = new HashMap<>();
			for (Carro c : hoje) {
				if (!da2C.contains(c)) {
					deHojePorSemente.put(c.semente(), c);
				}
			}
			int deHojeConferidos = 0;
			for (Carro a : antes) {
				if (hoje.contains(a)) {
					deHojeConferidos++;
					continue;
				}
				if ((a.tipo() == TipoDeCarro.HATCH || a.tipo() == TipoDeCarro.SEDA) && rt.saem().contains(a.semente())) {
					trocados++;
					continue;
				}
				Carro h = deHojePorSemente.get(a.semente());
				assertNotNull(h, "o chunk (" + cx + ", " + cz + "): " + a + " sumiu com a 2C");
				boolean camburao = a.tipo() == TipoDeCarro.POLICIA && Camburoes.camburao(h);
				boolean ambulancia = a.tipo() == TipoDeCarro.AMBULANCIA && (h.tipo() == TipoDeCarro.AMBULANCIA || h.tipo() == TipoDeCarro.AMBULANCIA_DE_CAIXA);
				assertTrue(camburao || ambulancia, "o chunk (" + cx + ", " + cz + "): " + a + " virou " + h);
				trocados++;
				deHojeConferidos++;
			}
			assertEquals(hoje.size() - da2C.stream().filter(hoje::contains).count(), deHojeConferidos,
					"o chunk (" + cx + ", " + cz + "): só os da 2C entram");
			for (Carro v : hoje) {
				if (!da2C.contains(v)) {
					continue;
				}
				novos++;
				listados.computeIfAbsent(v, x -> new HashSet<>()).add(k);
			}
		}
		// inteiro: todo chunk da amostra com uma célula do veículo o lista
		int inteiros = 0;
		for (Map.Entry<Carro, Set<Long>> e : listados.entrySet()) {
			Set<Long> dasCelulas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(e.getKey())) {
				dasCelulas.add(chave(Math.floorDiv(cel.x(), 16), Math.floorDiv(cel.z(), 16)));
			}
			if (!chunks.containsAll(dasCelulas)) {
				continue;
			}
			assertTrue(e.getValue().containsAll(dasCelulas), e.getKey() + ": não sai inteiro (chunks sem ele)");
			inteiros++;
		}
		System.out.printf("[medida] a prova do limite em %d chunks: %d veículos da 2C (%d conferidos inteiros), %d trocados (o camburão, a ambulância,"
				+ " o resgate)%n", chunks.size(), novos, inteiros, trocados);
		assertTrue(novos > 0, "a amostra tem veículos da 2C");
	}

	@Test
	void asPecasDoResgateTemOBlocoDoMeioNoChaoQueAObraFaz() {
		// ⛑ 30/10/2026 (a revisão do integrador): o teto e as portas do resgate na rodovia não nasciam no jogo (o save teste_d3_2c_f: nenhum bloco
		// carro na frente do carro cortado). A pista do jogo sobe em MEIA LAJE (o asfalto de baixo em y, a laje até y + 0,5); a peça baixa
		// assentada nela (o teto de 4 px, a porta deitada) vai de y + 0,5 a y + 0,75 e não chega à metade de célula nenhuma: sem a célula da coluna
		// do meio, e o mundo (o Estacionar.construir) só punha o veículo com o bloco do meio. O chão dos testes é inteiro (a conta tinha as
		// peças): aqui cada veículo da cena também na meia laje da obra (o y + 0,5), pela regra do mundo (Estacionar.celulaDoMeio)
		Rodovias r = ComposicoesTest.mundo(11);
		Set<Long> vistos = new HashSet<>();
		int veiculos = 0;
		int pecas = 0;
		int semCelulaNaLaje = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			for (Trecho t : r.trechosPerto(m.x() - 3000, m.z() - 3000, m.x() + 3000, m.z() + 3000)) {
				if (t.rua() || t.ferrovia() || !vistos.add(t.semente())) {
					continue;
				}
				for (Resgates.Cena cena : Resgates.daRodovia(r, t)) {
					// as colunas da cena (a pegada no chão inteiro: a peça baixa na meia laje não tem célula, mas ocupa a coluna): nenhum veículo
					// em cima do outro, nenhum miúdo (o desencarcerador, os cones) debaixo de um veículo
					Set<Long> ocupadas = new HashSet<>();
					for (Carro v : cena.veiculos()) {
						Set<Long> dele = Resgates.colunas(v);
						assertTrue(java.util.Collections.disjoint(ocupadas, dele), v + ": em cima de outro veículo da cena");
						ocupadas.addAll(dele);
					}
					for (Miudos2C.Miudo mi : cena.miudos()) {
						assertFalse(ocupadas.contains(chave(mi.x(), mi.z())), mi + ": debaixo de um veículo da cena");
					}
					for (Carro v : cena.veiculos()) {
						for (double h : new double[] {v.chao(), Math.floor(v.chao()) + 0.5}) {
							Carro p = v.comChao(h);
							veiculos++;
							pecas += p.tipo().categoria == TipoDeCarro.Categoria.PECA ? 1 : 0;
							// a regra de antes do mundo (só a célula da coluna do meio): a peça baixa na meia laje fica sem ela
							if (!Pegada.temMeio(p)) {
								semCelulaNaLaje++;
								assertEquals(TipoDeCarro.Categoria.PECA, p.tipo().categoria, p + ": sem a célula do meio e não é peça");
							}
							Pegada.Celula meio = Estacionar.celulaDoMeio(p);
							assertNotNull(meio, p + ": sem o bloco do meio (o mundo não o põe)");
							// o bloco do meio colado no desenho: na célula do chão dele ou na de cima, nunca debaixo da pista nem longe dela
							assertTrue(meio.y() >= Math.floor(h) && meio.y() <= Math.floor(h) + 1, p + ": o bloco do meio em y " + meio.y());
							assertEquals(p.mestreX(), meio.x(), "o bloco do meio na coluna do meio");
							assertEquals(p.mestreZ(), meio.z(), "o bloco do meio na coluna do meio");
						}
					}
				}
			}
		}
		System.out.printf("[medida] o resgate no chão que a obra faz: %d veículos (%d peças), no chão da conta e na meia laje; %d sem a célula da"
				+ " coluna do meio (todos peças baixas na meia laje: o bloco do meio vai na célula de cima)%n", veiculos, pecas, semCelulaNaLaje);
		assertTrue(semCelulaNaLaje > 0, "a meia laje tira a célula do meio das peças baixas (o caso do jogo; sem ele o teste não prova nada)");
	}

	@Test
	void osMiudosDoResgateCaemNumaCelulaQueOMundoAceita() {
		// ⛑ 30/10/2026 (a 2ª revisão do integrador): o desencarcerador do resgate da rodovia nunca nascia no jogo. O mundo só põe o miúdo na célula
		// de cima de um topo INTEIRO (Estacionar.porMiudos2C: a face de cima do bloco de baixo firme, nada flutua); a pista que sobe em MEIA LAJE
		// tem o topo em y + 0,5 (Frota.apoio: o degrau), e o miúdo planejado em cima dela some. Aqui, cada miúdo planejado de cada cena (o
		// desencarcerador e os cones) cai numa coluna de apoio inteiro, na célula logo acima dele (o y do miúdo é o topo), e toda cena tem o
		// desencarcerador
		Set<Long> vistos = new HashSet<>();
		int cenas = 0;
		int miudos = 0;
		int comDesencarcerador = 0;
		int colunasEmMeiaLaje = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (Trecho t : r.trechosPerto(m.x() - 3000, m.z() - 3000, m.x() + 3000, m.z() + 3000)) {
					if (t.rua() || t.ferrovia() || !vistos.add(t.semente())) {
						continue;
					}
					for (Resgates.Cena cena : Resgates.daRodovia(r, t)) {
						cenas++;
						Carro carro = cena.veiculos().get(0);
						// o caso do jogo existe na amostra: as colunas em volta do carro com o topo de meio bloco
						for (int dx = -4; dx <= 4; dx++) {
							for (int dz = -4; dz <= 4; dz++) {
								double a = Frota.apoio(t, r.greide(), (int) Math.floor(carro.x()) + dx, (int) Math.floor(carro.z()) + dz, true);
								colunasEmMeiaLaje += !Double.isNaN(a) && Math.abs(a - Math.rint(a)) > 1e-6 ? 1 : 0;
							}
						}
						boolean des = false;
						for (Miudos2C.Miudo mi : cena.miudos()) {
							miudos++;
							des |= mi.coisa() == Miudos2C.Coisa.DESENCARCERADOR;
							double a = Frota.apoio(t, r.greide(), mi.x(), mi.z(), true);
							assertFalse(Double.isNaN(a), mi + ": numa coluna que não apoia nada (fora da estrada)");
							assertEquals(a, mi.y(), 1e-6, mi + ": não está em cima de um topo inteiro (o topo da coluna é " + a + ": o mundo não o põe)");
						}
						comDesencarcerador += des ? 1 : 0;
					}
				}
			}
		}
		System.out.printf("[medida] os miúdos do resgate no chão que a obra faz: %d cenas, %d miúdos, todos em cima de um topo inteiro; o"
				+ " desencarcerador em %d; %d colunas de meia laje em volta dos carros (o caso do jogo)%n", cenas, miudos, comDesencarcerador,
				colunasEmMeiaLaje);
		assertTrue(colunasEmMeiaLaje > 0, "a amostra tem a meia laje em volta de algum carro (sem ela o teste não prova nada)");
		assertEquals(cenas, comDesencarcerador, "toda cena do resgate tem o desencarcerador");
	}
}
