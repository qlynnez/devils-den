package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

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
 * A FRENTE 2A DA DECORAÇÃO PARTE 3 (a onda 2, 31/10/2026): as provas, na conta (a lição a-conta-nao-e-o-mundo: o Volume que a obra constrói,
 * a regra de colocação do mundo).
 * <ul>
 * <li>NA REGRA DE ANTES (RegraDa2A.naRegraDeAntes): os 20 tipos da amostra do InterioresTest saem com as digitais do main f4360468 (as de antes
 * da 2S e as do hospital e da farmácia com a 2S), exatas; o terminal e o presídio, as de antes deles (tiradas na regra de antes: o main não
 * tinha a do prédio mobiliado inteiro deles).</li>
 * <li>COM A 2A: só mudam a delegacia, o quartel, a casa e o sobrado (as marcas de altura) entre os 20, e o LIMITE: nos cômodos que a 2A não
 * refaz, todo móvel de antes continua no lugar (as trocas no lugar da 2A: a mesa chumbada na ilha, a central no lugar do arquivo, a variante
 * do organizador e do rádio na mesa), e o que é novo é da lista da 2A.</li>
 * <li>AS PEÇAS NOS LUGARES DELAS: cada linha aparece (um zero na medida é defeito), na faixa dela, só nos ambientes da lista dela.</li>
 * <li>A CONTA PASSA PELA REGRA DO MUNDO: o pendurado no teto com o ar e o teto firme, o da parede no alto com a parede atrás, o do chão no ar
 * do Volume com o piso firme, o alto com o bloco de cima livre.</li>
 * <li>O SAGUÃO A CÉU ABERTO: no terminal internacional com o alto cortado (o corte dos andares), o saguão vira cômodo e ganha o check-in; os
 * cômodos de antes saem iguais.</li>
 * </ul>
 */
class Frente2ATest {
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
	 * As provas desta classe rodam na regra de antes da autoauditoria final da decoração parte 3 (13/11/2026: os tetos do hospital, do
	 * interrogatório, da sala de curativo, do coreto e da área de serviço e a cadeira do chefe; a prova dela é o AutoauditoriaDecoracaoTest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaAutoauditoria() {
		RegraDaAutoauditoria.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaAutoauditoria() {
		RegraDaAutoauditoria.naLinhaDoTeste(false);
	}


	/** A regra de antes da 4A sai da linha do teste no fim de cada um (as provas desta classe que a ligam são as das frentes de antes). */
	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	/** As digitais do main f4360468 (o DigitaisDa2STest: as de antes da 2S e as do hospital e da farmácia com a 2S). */
	static Map<Tipo, Long> doMain() {
		Map<Tipo, Long> m = new EnumMap<>(DigitaisDa2STest.DE_ANTES);
		m.put(Tipo.HOSPITAL, 0x483AA9260FADA879L);
		m.put(Tipo.FARMACIA, 0x47518A955C7A941AL);
		return m;
	}

	/** As de antes do terminal e do presídio (o prédio mobiliado inteiro, na regra de antes da 2A). */
	static final long TERMINAL_DE_ANTES = 0x53DBB7D3109E653BL;
	static final long PRESIDIO_DE_ANTES = 0x0F7154152A0556B1L;
	/** Os tipos da amostra do InterioresTest que a 2A muda de propósito. */
	static final Set<Tipo> DA_2A = EnumSet.of(Tipo.DELEGACIA, Tipo.BOMBEIROS, Tipo.CASA, Tipo.SOBRADO);
	/** As peças novas da 2A (o que pode aparecer nos cômodos que ela não refaz). */
	static final Set<Mobilia> NOVOS = EnumSet.of(Mobilia.MESA_DE_INTERROGATORIO, Mobilia.CENTRAL_DE_RADIO, Mobilia.QUADRO_DE_INVESTIGACAO,
			Mobilia.RISCOS_NA_PAREDE, Mobilia.EPI_DE_PRONTIDAO, Mobilia.ROUPA_DE_PROTECAO_QUIMICA, Mobilia.ESTEIRA_DE_BAGAGEM,
			Mobilia.ESTEIRA_DE_RAIO_X, Mobilia.BANDEJAS_DA_REVISTA, Mobilia.PORTICO_DETECTOR, Mobilia.BALCAO_DO_PORTAO, Mobilia.PAINEL_DE_PALHETAS,
			Mobilia.MONITOR_DE_VOO, Mobilia.PLACA_DE_PICTOGRAMA, Mobilia.CARRINHO_DE_BAGAGEM, Mobilia.ORGANIZADOR_DE_FILA,
			// as fotos caídas embaixo do quadro despencado (os papéis espalhados da parte 2)
			Mobilia.PAPEIS_ESPALHADOS);

	// ================================================================================================= as amostras

	static Predio predio(Tipo tipo, int lx, int lz, int andares, SplittableRandom r) {
		Frente f = Frente.values()[r.nextInt(4)];
		boolean troca = f == Frente.LESTE || f == Frente.OESTE;
		int wx = troca ? lz : lx;
		int wz = troca ? lx : lz;
		return new Predio(tipo, 1000, 2000, 1000 + wx - 1, 2000 + wz - 1, andares, 64, Estilo.values()[r.nextInt(4)], f, 0.2 + 0.75 * r.nextDouble(),
				r.nextLong());
	}

	/** O presídio (o lote do sítio do QuartelEDelegaciaTest: de 52 a 68 por 77 a 91; 2 ou 3 andares). */
	static Predio presidio(SplittableRandom r) {
		return predio(Tipo.PRESIDIO, 52 + r.nextInt(17), 77 + r.nextInt(15), 2 + r.nextInt(2), r);
	}

	/** A delegacia de 1 ou de 2 andares (a de 2 com as paredes de cima da 2R). */
	static Predio delegacia(SplittableRandom r) {
		Predio b = InterioresTest.predio(Tipo.DELEGACIA, r);
		int andares = r.nextDouble() < 0.5 ? 1 : 2;
		return new Predio(Tipo.DELEGACIA, b.x0(), b.z0(), b.x1(), b.z1(), andares, b.piso(), b.estilo(), b.frente(), b.estado(), b.semente());
	}

	static List<Predio> amostra(Tipo t, int n, long sal) {
		SplittableRandom r = new SplittableRandom(0x2A_2026L ^ sal);
		List<Predio> l = new ArrayList<>();
		for (int k = 0; k < n; k++) {
			l.add(switch (t) {
				case TERMINAL -> InterioresDoAeroportoTest.terminal(r);
				case PRESIDIO -> presidio(r);
				case DELEGACIA -> delegacia(r);
				default -> InterioresTest.predio(t, r);
			});
		}
		return l;
	}

	static long digital(List<Predio> l) {
		StringBuilder s = new StringBuilder();
		for (Predio p : l) {
			s.append(DigitaisDa2STest.texto(p));
		}
		return DigitaisDa2STest.fnv(s.toString());
	}

	// ================================================================================================= as digitais e o limite

	@Test
	void naRegraDeAntesAsDigitaisDoMain() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// (e na regra de antes da 3D, 05/11/2026: a prova da 3D é o Frente3DTest)
		Map<Tipo, Long> d = RegraDa3D.naRegraDeAntes(() -> RegraDa2A.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(
				() -> DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra()))));
		Map<Tipo, Long> main = doMain();
		for (Tipo t : InterioresTest.TIPOS) {
			assertEquals(main.get(t), d.get(t), t + ": na regra de antes da 2A, a digital do main");
		}
		long terminal = RegraDa3D.naRegraDeAntes(() -> RegraDa2A.naRegraDeAntes(() -> digital(amostra(Tipo.TERMINAL, 24, 1))));
		long presidio = RegraDa3D.naRegraDeAntes(() -> RegraDa2A.naRegraDeAntes(() -> digital(amostra(Tipo.PRESIDIO, 24, 2))));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes da 2A: os 20 tipos iguais aos do main; o terminal 0x%016XL, o presídio 0x%016XL%n",
				terminal, presidio);
		if (TERMINAL_DE_ANTES != 0) {
			assertEquals(TERMINAL_DE_ANTES, terminal, "o terminal na regra de antes da 2A");
			assertEquals(PRESIDIO_DE_ANTES, presidio, "o presídio na regra de antes da 2A");
		}
			return null;
		});
	}

	@Test
	void comA2ASoMudamOsLugaresDela() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<Tipo, Long> d = RegraDa3D.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(
				() -> DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra())));
		Map<Tipo, Long> main = doMain();
		List<Tipo> mudaram = new ArrayList<>();
		for (Tipo t : InterioresTest.TIPOS) {
			if (!main.get(t).equals(d.get(t))) {
				mudaram.add(t);
				System.out.printf(Locale.ROOT, "[medida] com a 2A: %s 0x%016XL%n", t, d.get(t));
				assertTrue(DA_2A.contains(t), "a 2A mudou os móveis de " + t);
			}
		}
		assertTrue(mudaram.contains(Tipo.DELEGACIA) && mudaram.contains(Tipo.BOMBEIROS), "a 2A não mudou a delegacia e o quartel: " + mudaram);
		System.out.printf(Locale.ROOT, "[medida] com a 2A: o terminal 0x%016XL, o presídio 0x%016XL%n", digital(amostra(Tipo.TERMINAL, 24, 1)),
				digital(amostra(Tipo.PRESIDIO, 24, 2)));
			return null;
		});
	}

	/** A chave de um móvel (o lugar e o móvel). */
	private static String lugar(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z();
	}

	/** O móvel de antes que a 2A pode ter trocado no lugar: o 'agora' é a troca permitida dele? */
	private static boolean troca(Interiores.Movel antes, Interiores.Movel agora) {
		if (antes.rumo() != agora.rumo() && !(antes.mobilia() == Mobilia.ESTEIRA_DE_BAGAGEM)) {
			return false;
		}
		Mobilia a = antes.mobilia();
		Mobilia b = agora.mobilia();
		return a == Mobilia.MESA_DE_ESCRITORIO && (b == Mobilia.MESA_DE_INTERROGATORIO || b == a && agora.variante() == 6)
				|| a == Mobilia.ARQUIVO_DE_ACO && b == Mobilia.CENTRAL_DE_RADIO
				|| a == Mobilia.ORGANIZADOR_DE_FILA && b == a
				|| a == Mobilia.CADEIRA_DE_MADEIRA && b == a && agora.estado() == Mobilia.Estado.TOMBADO;
	}

	@Test
	void oLimite() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// nos cômodos que a 2A não refaz (nem a cena dela, nem os pedaços a céu aberto), todo móvel de antes continua (o lugar, o móvel, o rumo,
		// o estado e a variante; ou a troca no lugar da 2A), e o que é novo é da lista da 2A; os emprestados de antes ficam
		int iguais = 0;
		int trocados = 0;
		int novos = 0;
		int refeitos = 0;
		List<Predio> todos = new ArrayList<>();
		for (Tipo t : new Tipo[] {Tipo.DELEGACIA, Tipo.BOMBEIROS, Tipo.CASA, Tipo.SOBRADO, Tipo.TERMINAL, Tipo.PRESIDIO}) {
			todos.addAll(amostra(t, t == Tipo.CASA || t == Tipo.SOBRADO ? 60 : 30, 3 + t.ordinal()));
		}
		for (Predio p : todos) {
			Volume v = Arquiteto.projetar(p, List.of());
			Interiores.Mobiliado antes = RegraDa2A.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
			Interiores.Mobiliado agora = Interiores.mobiliado(p, v);
			List<Comodo> comodosDeAntes = RegraDa2A.naRegraDeAntes(() -> Interiores.comodos(p, v));
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] base = Interiores.ambientes(p, comodos);
			InterioresDaEmergencia.Promocao pr = InterioresDaEmergencia.promocao(p, v, comodos, base);
			Map<String, Interiores.Movel> deAgora = new HashMap<>();
			for (Interiores.Movel m : agora.moveis()) {
				deAgora.put(lugar(m) + "," + m.mobilia().noTeto() + "," + m.mobilia().naParede(), m);
			}
			for (int k = 0; k < comodosDeAntes.size(); k++) {
				Comodo c = comodosDeAntes.get(k);
				boolean refeito = pr.refazer()[k] || k == agora.comodoDaCena() && agora.cena() == Interiores.Cena.FILA_DO_ULTIMO_VOO
						|| k == antes.comodoDaCena() && antes.comodoDaCena() != agora.comodoDaCena();
				if (refeito) {
					refeitos++;
					continue;
				}
				assertEquals(antes.ambientes().get(k), agora.ambientes().get(k), p.tipo() + ": o ambiente de um cômodo de antes mudou");
				for (Interiores.Movel m : InterioresTest.doComodo(p, c, antes.moveis())) {
					Interiores.Movel n = deAgora.get(lugar(m) + "," + m.mobilia().noTeto() + "," + m.mobilia().naParede());
					if (n != null && !n.equals(m) && troca(m, n)) {
						trocados++;
						continue;
					}
					assertEquals(m, n, p.tipo() + ": um móvel de antes mudou (" + agora.ambientes().get(k) + ")");
					iguais++;
				}
				for (Interiores.Movel m : InterioresTest.doComodo(p, c, agora.moveis())) {
					if (!antes.moveis().contains(m) && deAgora.containsValue(m)) {
						boolean deAntesNoLugar = false;
						for (Interiores.Movel a : InterioresTest.doComodo(p, c, antes.moveis())) {
							deAntesNoLugar |= lugar(a).equals(lugar(m)) && troca(a, m);
						}
						if (!deAntesNoLugar) {
							novos++;
							assertTrue(NOVOS.contains(m.mobilia()), p.tipo() + ": o novo fora da lista da 2A: " + m + " em " + agora.ambientes().get(k));
						}
					}
				}
			}
			// os pedaços a céu aberto vêm depois dos de antes; o carrinho de bebê do terminal (um por terminal) pode ir para eles
			for (Interiores.Emprestado x : antes.emprestados()) {
				boolean deRefeito = false;
				for (int k = 0; k < comodosDeAntes.size(); k++) {
					Comodo c = comodosDeAntes.get(k);
					deRefeito |= (pr.refazer()[k] || k == agora.comodoDaCena() || k == antes.comodoDaCena()) && x.y() - p.piso() == c.y
							&& c.contem(x.x() - p.x0(), x.z() - p.z0());
				}
				assertTrue(deRefeito || agora.emprestados().contains(x), p.tipo() + ": um emprestado de antes sumiu: " + x);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 2A: %d móveis de antes iguais, %d trocados no lugar, %d novos nos cômodos de antes, %d cômodos refeitos%n",
				iguais, trocados, novos, refeitos);
		assertTrue(iguais > 3000 && novos > 0 && refeitos > 0 && trocados > 0, "o limite não mediu nada");
	}

	// ================================================================================================= as peças, a regra do mundo

	/** Um prédio da amostra das peças: os móveis, o Volume e os cômodos com o ambiente final. */
	record Visto(Predio p, Volume v, List<Comodo> comodos, Interiores.Mobiliado mob) {
	}

	static List<Visto> vistos(Tipo t, int n, long sal) {
		List<Visto> l = new ArrayList<>();
		for (Predio p : amostra(t, n, sal)) {
			Volume v = Arquiteto.projetar(p, List.of());
			l.add(new Visto(p, v, Interiores.comodos(p, v), Interiores.mobiliado(p, v)));
		}
		return l;
	}

	@Test
	void asPecasNosLugaresDelas() {
		// por ambiente: em quantos cômodos (de 6 células ou mais) cada peça aparece; e a complementaridade (a peça só nos ambientes dela)
		Map<Ambiente, Integer> comodosPor = new EnumMap<>(Ambiente.class);
		Map<Ambiente, Map<Mobilia, Integer>> pecas = new EnumMap<>(Ambiente.class);
		Map<String, Integer> conta = new TreeMap<>();
		int terminais = 0;
		int internacionais = 0;
		int comPainel = 0;
		int comFila = 0;
		int saguoes = 0;
		int comEsteira = 0;
		int portoes = 0;
		int balcoesDoPortao = 0;
		Map<Mobilia, Set<Ambiente>> onde = Interiores.ONDE_DA_PARTE_3;
		List<Visto> todos = new ArrayList<>();
		todos.addAll(vistos(Tipo.TERMINAL, 60, 11));
		todos.addAll(vistos(Tipo.DELEGACIA, 80, 12));
		todos.addAll(vistos(Tipo.BOMBEIROS, 80, 13));
		todos.addAll(vistos(Tipo.PRESIDIO, 40, 14));
		todos.addAll(vistos(Tipo.CASA, 120, 15));
		for (Visto x : todos) {
			Predio p = x.p();
			boolean terminal = p.tipo() == Tipo.TERMINAL;
			if (terminal) {
				terminais++;
				internacionais += p.andares() >= 3 ? 1 : 0;
				comFila += x.mob().cena() == Interiores.Cena.FILA_DO_ULTIMO_VOO ? 1 : 0;
				boolean painel = false;
				for (Interiores.Movel m : x.mob().moveis()) {
					painel |= m.mobilia() == Mobilia.PAINEL_DE_PALHETAS && m.estado() != Mobilia.Estado.TOMBADO;
				}
				comPainel += painel ? 1 : 0;
				for (com.devilsden.ruinas.cidade.Volume.Marca mc : Arquiteto.desenhoCru(p).volume().marcas()) {
					portoes += mc.tipo() == com.devilsden.ruinas.cidade.Volume.PORTAO ? 1 : 0;
				}
			}
			for (int k = 0; k < x.comodos().size() && k < x.mob().ambientes().size(); k++) {
				Comodo c = x.comodos().get(k);
				Ambiente a = x.mob().ambientes().get(k);
				List<Interiores.Movel> dele = InterioresTest.doComodo(p, c, x.mob().moveis());
				// os pendurados e os do alto: o y é o do bloco deles; o cômodo é o da coluna, no andar dele
				for (Interiores.Movel m : x.mob().moveis()) {
					int ly = m.y() - p.piso();
					if ((m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO) && ly > c.y && ly < c.y + Predio.ALTURA_DO_ANDAR * 3
							&& c.contem(m.x() - p.x0(), m.z() - p.z0()) && !dele.contains(m)) {
						boolean deOutro = false;
						for (Comodo o : x.comodos()) {
							deOutro |= o != c && o.y > c.y && o.y <= ly && o.contem(m.x() - p.x0(), m.z() - p.z0());
						}
						if (!deOutro) {
							dele = new ArrayList<>(dele);
							dele.add(m);
						}
					}
				}
				Set<Mobilia> aqui = EnumSet.noneOf(Mobilia.class);
				for (Interiores.Movel m : dele) {
					aqui.add(m.mobilia());
					// os papéis espalhados são da parte 2 (a tabela dela, o InterioresTest)
					if (onde.containsKey(m.mobilia()) && NOVOS.contains(m.mobilia()) && m.mobilia() != Mobilia.PAPEIS_ESPALHADOS) {
						assertTrue(onde.get(m.mobilia()).contains(a), m.mobilia() + " fora dos ambientes dele: " + a + " em " + p.tipo());
					}
					if (terminal && m.mobilia() == Mobilia.BALCAO_DO_PORTAO) {
						balcoesDoPortao++;
					}
				}
				if (c.tamanho() < 6) {
					continue;
				}
				comodosPor.merge(a, 1, Integer::sum);
				for (Mobilia m : aqui) {
					pecas.computeIfAbsent(a, z -> new EnumMap<>(Mobilia.class)).merge(m, 1, Integer::sum);
				}
				if (a == Ambiente.SAGUAO && c.tamanho() >= 12 && !c.lugares.isEmpty()) {
					saguoes++;
					comEsteira += aqui.contains(Mobilia.ESTEIRA_DE_BAGAGEM) ? 1 : 0;
				}
			}
			for (Interiores.Movel m : x.mob().moveis()) {
				if (NOVOS.contains(m.mobilia()) || m.mobilia() == Mobilia.MESA_DE_ESCRITORIO && m.variante() == 6) {
					conta.merge(m.mobilia().id() + " v" + m.variante() + (m.estado() == Mobilia.Estado.TOMBADO ? " tombado" : ""), 1, Integer::sum);
				}
			}
		}
		System.out.println("[medida] os cômodos por ambiente: " + comodosPor);
		System.out.println("[medida] as peças da 2A por ambiente (cômodos com a peça): " + pecas);
		System.out.println("[medida] as peças e as variantes: " + conta);
		System.out.printf(Locale.ROOT, "[medida] %d terminais (%d internacionais): o painel em %d, a fila do último voo em %d; a esteira em %d de %d saguões com a fileira; %d balcões do portão em %d portões%n",
				terminais, internacionais, comPainel, comFila, comEsteira, saguoes, balcoesDoPortao, portoes);
		// um zero na medida é defeito: cada linha aparece na amostra, na faixa da ficha
		exige(pecas, Ambiente.SAGUAO, Mobilia.ESTEIRA_DE_BAGAGEM, Mobilia.CARRINHO_DE_BAGAGEM, Mobilia.MONITOR_DE_VOO, Mobilia.PLACA_DE_PICTOGRAMA,
				Mobilia.ORGANIZADOR_DE_FILA);
		exige(pecas, Ambiente.REVISTA, Mobilia.ESTEIRA_DE_RAIO_X, Mobilia.PORTICO_DETECTOR, Mobilia.BANDEJAS_DA_REVISTA);
		exige(pecas, Ambiente.ESPERA, Mobilia.BALCAO_DO_PORTAO);
		exige(pecas, Ambiente.RESTITUICAO, Mobilia.CARRINHO_DE_BAGAGEM);
		exige(pecas, Ambiente.GARAGEM_DOS_BOMBEIROS, Mobilia.EPI_DE_PRONTIDAO, Mobilia.ROUPA_DE_PROTECAO_QUIMICA, Mobilia.ARMARIO_DE_BOMBEIRO);
		exige(pecas, Ambiente.PLANTAO, Mobilia.CENTRAL_DE_RADIO);
		exige(pecas, Ambiente.DELEGACIA, Mobilia.MESA_DE_INTERROGATORIO, Mobilia.CENTRAL_DE_RADIO, Mobilia.QUADRO_DE_INVESTIGACAO);
		exige(pecas, Ambiente.INTERROGATORIO, Mobilia.MESA_DE_INTERROGATORIO);
		exige(pecas, Ambiente.CELA, Mobilia.RISCOS_NA_PAREDE);
		exige(pecas, Ambiente.QUARTO, Mobilia.RISCOS_NA_PAREDE);
		exige(pecas, Ambiente.ALOJAMENTO_DOS_BOMBEIROS, Mobilia.BELICHE);
		exige(pecas, Ambiente.ADMINISTRACAO, Mobilia.ARQUIVO_DE_ACO);
		assertTrue(comodosPor.getOrDefault(Ambiente.OFICINA_DO_PRESIDIO, 0) > 0, "nenhuma oficina do presídio");
		assertTrue(comPainel > 0 && comPainel <= 0.7 * terminais, "o painel de palhetas fora da faixa: " + comPainel + " de " + terminais);
		assertTrue(comEsteira >= 0.5 * saguoes && comEsteira <= 0.95 * saguoes, "a esteira de bagagem fora de 50 a 95% dos saguões: " + comEsteira + " de " + saguoes);
		assertTrue(balcoesDoPortao > 0 && balcoesDoPortao <= portoes, "o balcão do portão: " + balcoesDoPortao + " em " + portoes + " portões");
		faixa(pecas, comodosPor, Ambiente.GARAGEM_DOS_BOMBEIROS, Mobilia.EPI_DE_PRONTIDAO, 0.3, 0.8);
		faixa(pecas, comodosPor, Ambiente.CELA, Mobilia.RISCOS_NA_PAREDE, 0.15, 0.6);
		faixa(pecas, comodosPor, Ambiente.REVISTA, Mobilia.PORTICO_DETECTOR, 0.3, 0.95);
	}

	static void exige(Map<Ambiente, Map<Mobilia, Integer>> pecas, Ambiente a, Mobilia... moveis) {
		InterioresTest.exige(pecas, a, moveis);
	}

	static void faixa(Map<Ambiente, Map<Mobilia, Integer>> pecas, Map<Ambiente, Integer> comodos, Ambiente a, Mobilia m, double min, double max) {
		int n = comodos.getOrDefault(a, 0);
		int k = pecas.getOrDefault(a, Map.of()).getOrDefault(m, 0);
		assertTrue(n > 0 && k >= min * n && k <= max * n, m + " em " + k + " de " + n + " cômodos de " + a + " (a faixa de " + min + " a " + max + ")");
	}

	@Test
	void aContaPassaPelaRegraDoMundo() {
		// o pendurado no teto: o ar nele e no de baixo, o teto em bloco inteiro em cima; o de parede no alto: o ar nele e a parede de verdade
		// atrás; o do chão: o ar do Volume, o piso firme; o que passa de 1 bloco, o bloco de cima livre; o de dois blocos, as duas metades
		int teto = 0;
		int alto = 0;
		int chao = 0;
		int duplos = 0;
		List<Visto> todos = new ArrayList<>();
		todos.addAll(vistos(Tipo.TERMINAL, 40, 21));
		todos.addAll(vistos(Tipo.DELEGACIA, 40, 22));
		todos.addAll(vistos(Tipo.BOMBEIROS, 40, 23));
		todos.addAll(vistos(Tipo.PRESIDIO, 24, 24));
		for (Visto x : todos) {
			Predio p = x.p();
			Volume v = x.v();
			InterioresTest.conferir(p, v, x.mob().moveis(), new EnumMap<>(Ambiente.class));
			for (Interiores.Movel m : x.mob().moveis()) {
				if (!NOVOS.contains(m.mobilia())) {
					continue;
				}
				int lx = m.x() - p.x0();
				int ly = m.y() - p.piso();
				int lz = m.z() - p.z0();
				if (m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO) {
					if (m.mobilia().naParedeNaVariante(m.variante())) {
						assertTrue(!v.em(lx, ly, lz).solida() && Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly, lz - Comodos.DZ[m.rumo()])),
								"o do alto sem a parede: " + m);
						alto++;
					} else {
						assertTrue(v.em(lx, ly, lz) == Peca.AR && v.em(lx, ly - 1, lz) == Peca.AR && InterioresDoAeroporto.tetoFirme(m.mobilia(), v.em(lx, ly + 1, lz)),
								"o pendurado sem o teto: " + m);
						teto++;
					}
					continue;
				}
				if (m.mobilia().naParede()) {
					assertTrue(!v.em(lx, ly + 1, lz).solida() && Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly + 1, lz - Comodos.DZ[m.rumo()])),
							"o de parede sem a parede: " + m);
					continue;
				}
				assertTrue(!v.em(lx, ly, lz).solida() && v.em(lx, ly - 1, lz).solida(), "o do chão fora do ar ou sem o piso: " + m);
				if (m.mobilia().precisaDoDeCima()) {
					assertTrue(!v.em(lx, ly + 1, lz).solida(), "o alto debaixo de algo: " + m);
				}
				if (m.mobilia().duplo() && !m.pes()) {
					int px = lx + Comodos.DX[m.rumo()];
					int pz = lz + Comodos.DZ[m.rumo()];
					assertTrue(!v.em(px, ly, pz).solida() && v.em(px, ly - 1, pz).solida(), "os pés do raio-x fora do ar: " + m);
					duplos++;
				}
				chao++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra do mundo na conta: %d pendurados no teto, %d na parede no alto, %d no chão (%d raio-x de dois blocos)%n",
				teto, alto, chao, duplos);
		assertTrue(teto > 0 && alto > 0 && chao > 0 && duplos > 0, "a regra do mundo não mediu nada");
	}

	// ================================================================================================= o saguão a céu aberto

	/** O terminal com o ALTO CORTADO (o corte dos andares: tudo de y = 2A + 1 para cima vira ar; as alas ficam com a laje delas). */
	static Volume semOAlto(Predio p) {
		Volume v = Arquiteto.projetar(p, List.of());
		for (int y = 2 * Predio.ALTURA_DO_ANDAR + 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida()) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		return v;
	}

	@Test
	void oSaguaoACeuAberto() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// nos internacionais com o alto cortado: na regra de antes, nenhum cômodo tem a fileira (e nenhum balcão); com a 2A, o saguão a céu aberto
		// ganha o check-in em 80% dos lugares, gasto pelo tempo; os cômodos de antes saem iguais (os pedaços novos vêm no fim)
		SplittableRandom r = new SplittableRandom(0x2A_CE0L);
		int terminais = 0;
		int lugares = 0;
		int balcoes = 0;
		int gastos = 0;
		int moveisNovos = 0;
		int iguais = 0;
		for (int k = 0; terminais < 12 && k < 200; k++) {
			Predio p = InterioresDoAeroportoTest.terminal(r);
			if (p.andares() < 3) {
				continue;
			}
			Volume v = semOAlto(p);
			List<Comodo> antes = RegraDa2A.naRegraDeAntes(() -> Interiores.comodos(p, v));
			List<int[]> fileira = InterioresDoAeroporto.fileiraDoContrato(p);
			boolean coberto = false;
			for (Comodo c : antes) {
				for (int[] f : fileira) {
					coberto |= c.y == 1 && c.contem(f[0], f[1]);
				}
			}
			if (coberto || fileira.isEmpty()) {
				continue;
			}
			terminais++;
			Interiores.Mobiliado mAntes = RegraDa2A.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
			Interiores.Mobiliado mAgora = Interiores.mobiliado(p, v);
			assertTrue(mAntes.moveis().stream().noneMatch(m -> m.mobilia() == Mobilia.BALCAO_DE_CHECK_IN), "o check-in sem teto na regra de antes");
			List<Comodo> agora = Interiores.comodos(p, v);
			assertTrue(agora.size() > antes.size(), "o saguão a céu aberto não virou cômodo: " + p);
			lugares += fileira.size();
			for (int c = antes.size(); c < agora.size(); c++) {
				Comodo cm = agora.get(c);
				assertTrue(cm.aCeuAberto, "o pedaço novo sem a marca do céu aberto");
				for (Interiores.Movel m : InterioresTest.doComodo(p, cm, mAgora.moveis())) {
					moveisNovos++;
					balcoes += m.mobilia() == Mobilia.BALCAO_DE_CHECK_IN ? 1 : 0;
					gastos += m.estado() != Mobilia.Estado.INTEIRO ? 1 : 0;
				}
			}
			// as receitas dos cômodos de antes (os pedaços novos vêm no fim: o sorteio delas não anda)
			List<Interiores.Movel> deAntes = RegraDa2A.naRegraDeAntes(() -> Interiores.deAntes(p, v));
			List<Interiores.Movel> deAgora = Interiores.deAntes(p, v);
			assertEquals(deAntes, deAgora.subList(0, deAntes.size()), "as receitas dos cômodos de antes mudaram no saguão a céu aberto");
			iguais += deAntes.size();
		}
		System.out.printf(Locale.ROOT, "[medida] o saguão a céu aberto: %d internacionais com o alto cortado; o check-in em %d de %d lugares da fileira; %d de %d móveis gastos ou tombados; %d móveis das receitas de antes iguais%n",
				terminais, balcoes, lugares, gastos, moveisNovos, iguais);
		assertTrue(terminais >= 6, "poucos terminais sem o teto na amostra: " + terminais);
		assertTrue(balcoes >= 0.8 * lugares, "o check-in do saguão a céu aberto: " + balcoes + " de " + lugares);
		assertTrue(gastos >= 0.7 * moveisNovos, "os móveis a céu aberto não estão gastos: " + gastos + " de " + moveisNovos);
	}
}
