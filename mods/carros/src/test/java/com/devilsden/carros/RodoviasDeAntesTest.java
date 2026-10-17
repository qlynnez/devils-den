package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS RODOVIAS DE ANTES (16/10/2026, a revisão da 2ª rodada dos militares e das peças soltas): a prova de que o resto das rodovias gera
 * igual. No mundo 11 do ComposicoesTest, as rodovias a até raio + 420 das 115 metrópoles das 16 × 16 células (252 trechos): por trecho,
 * a FROTA inteira (os carros civis, com as reservas dos bloqueios militares), as PEÇAS SOLTAS de cada carro (a roda solta só pelo tipo, a
 * semente, as rodas, a ferrugem e o número de lugares: ela deitou DE PROPÓSITO, a ressalva 4 do dono, e o lugar da que era de pé mudou) e
 * os PNEUS DO ACOSTAMENTO (o chão, a ferrugem, as rodas, a semente e o número de lugares: o rumo e a rolagem mudaram de propósito, e o
 * comMeio empurra o x e o z de uns centésimos pela forma). O número foi tirado com esta mesma conta no main de ANTES da 2ª rodada (o commit
 * f19eb59, num worktree temporário) e neste ramo: os 252 trechos deram os mesmos três hashes um a um (em 3 deles as reservas dos bloqueios
 * militares mudaram com as bases novas, e mesmo assim a Frota saiu igual), e o número de todos junto é o mesmo. Se ele mudar, a Frota
 * ou as peças das rodovias de hoje mudaram.
 * <p>
 * AS TRÊS DIGITAIS (o commit de reserva da atualização de variação, 16/10/2026: o plano da variação §4 item 7; a crítica, ponto 6). Até ali o
 * teste afirmava uma digital só, a das três colunas juntas (a DIGITAL_DAS_RODOVIAS, 0x8CDB349FEDE6245CL); agora afirma uma por coluna, cada
 * uma o hash das linhas "a semente do trecho e o hash da coluna" dos 252 trechos, na mesma ordem e com as mesmas contas de cada coluna,
 * tiradas no commit de reserva. A de antes (as três colunas juntas) ainda sai impressa, e saiu igual (medido em 16/10/2026 com o commit de
 * reserva: os mesmos 252 trechos, 85 com bloqueio militar, e 5.046 carros; as três juntas, 0x8CDB349FEDE6245CL): a divisão e os esboços
 * não mudaram nada. Quem muda
 * qual, cada um com a prova do limite (o plano §10): a 1V muda a das peças; a 1E muda a da Frota (o NoPoste com os regimes) e também a das
 * peças (as peças do teste saem dos carros da Frota, e o carro do poste nasce dos postes): o conflito da DIGITAL_DAS_PECAS no merge da 1E é
 * esperado, e o integrador a refaz no main com as duas provas. A dos pneus não depende da Frota nem dos postes: fica igual na onda 1.
 */
class RodoviasDeAntesTest {
	/**
	 * A FROTA de cada rodovia (os carros civis, com as reservas dos bloqueios militares). Tirada no commit de reserva da atualização de
	 * variação (16/10/2026: 0xA0C92AE02A809713L, a FROTA_DE_ANTES) e mudada de propósito na 1E (17/10/2026: a rede da rodovia; 5.046 carros
	 * viraram 4.974: o carro de cada poste batido segue os postes da rede, e os carros que desviam das placas da rodovia, que desviam dos
	 * postes), com a prova do limite: naRegraDeAntesDosPostesAsDigitaisSaoAsDeAntes.
	 * <p>
	 * ⛑ 17/10/2026 (a costura da integração da onda 1: o Frota.daEstrada chama o NoPoste.semPosteNoMundo): de 0x1C3737F8AA497EB6L (a FROTA_DA_1E)
	 * para esta; 4.974 carros viraram 4.960: saíram os 14 batidos em postes que o mundo apaga (o bloqueio militar, o alcance de um sítio; 13 dos
	 * 252 trechos), e nada mais. A prova do limite: soSaemOsBatidosDosPostesQueOMundoApagou.
	 */
	static final long DIGITAL_DA_FROTA = 0xD1CB6FC5DF054B5FL;

	/**
	 * AS PEÇAS SOLTAS dos carros da Frota (a roda solta só pelo tipo, a semente, as rodas, a ferrugem e o número de lugares). Tirada no commit
	 * de reserva da atualização de variação (16/10/2026: 0x78098DD2303BE189L, a PECAS_DE_ANTES); mudou na 1V (17/10/2026: 0xBDC5F6060FFA9C10L, a
	 * PECAS_DA_1V: a frente arrancada no lugar do para-choque da frente do batido pesado, o radiador, as medidas novas da porta, do capô e das
	 * miudezas, a porta e a frente de cara no chão, o para-choque de trás pintado e o retrovisor na cor do carro, as engrenagens do caminhão sem
	 * rodas) e na 1E (17/10/2026: 0x912765FAFBC4698AL, as peças dos carros da Frota nova, no ramo dela, sem as peças da 1V).
	 * <p>
	 * ⛑ 17/10/2026 (a integração da onda 1, o merge da 1E; o conflito esperado: o plano da variação §7.1, a crítica, ponto 6): tirada de novo com o
	 * código juntado (as peças da 1V nos carros da Frota da 1E). As duas provas do limite estão no naRegraDeAntesDosPostesAsDigitaisSaoAsDeAntes: na
	 * regra de antes dos postes, a Frota e os pneus são os do commit de reserva, as peças são as da 1V e o sorteio delas o do commit de reserva (a
	 * prova da 1V); e, trecho a trecho, onde a Frota dos postes de hoje é a de antes, as peças também são (a prova da 1E: só mudaram as peças dos
	 * carros que os postes mudaram). No merge: 0x659A0367FA85CCA8L (a PECAS_DO_MERGE_DA_1E).
	 * <p>
	 * ⛑ 17/10/2026 (a costura da integração da onda 1, o semPosteNoMundo no Frota.daEstrada): esta; só saíram as peças dos 14 batidos tirados
	 * (soSaemOsBatidosDosPostesQueOMundoApagou: trecho a trecho, as peças só mudam onde a Frota mudou).
	 */
	static final long DIGITAL_DAS_PECAS = 0xFB6E897A144C08D0L;

	/**
	 * OS PNEUS DO ACOSTAMENTO (o chão, a ferrugem, as rodas, a semente e o número de lugares), tirada no commit de reserva da atualização de
	 * variação (16/10/2026) com a mesma conta. Não depende da Frota nem dos postes: fica igual na onda 1.
	 */
	static final long DIGITAL_DOS_PNEUS = 0x08CA2B613D93D4E8L;

	/**
	 * As digitais da REGRA DE ANTES dos postes (a atualização de variação, a frente 1E, 17/10/2026: a prova do limite do plano §10): as do
	 * commit de reserva. Com os postes de antes (RedeDaRodovia.naRegraDeAntes), a mesma conta dá estas três; com a rede, só a Frota e as peças
	 * mudam (as dos carros do poste: o NoPoste segue os postes), e a dos pneus fica.
	 * <p>
	 * ⛑ 17/10/2026 (a integração da onda 1): com as peças da 1V no código juntado, as peças da regra de antes dos postes são as da 1V
	 * (PECAS_DA_1V, a DIGITAL_DAS_PECAS do ramo dela), e o sorteio delas é o do commit de reserva (DIGITAL_DAS_PECAS_PELO_SORTEIO, a prova do
	 * limite da 1V). A PECAS_DE_ANTES (a do commit de reserva) fica para a história: é a que a 1E provou no ramo dela.
	 */
	static final long FROTA_DE_ANTES = 0xA0C92AE02A809713L;
	static final long PECAS_DE_ANTES = 0x78098DD2303BE189L;
	static final long PECAS_DA_1V = 0xBDC5F6060FFA9C10L;
	static final long PNEUS_DE_ANTES = 0x08CA2B613D93D4E8L;

	/**
	 * A PROVA DO LIMITE da 1V (17/10/2026): as mesmas peças das 252 rodovias só pelo SORTEIO de cada uma (o tipo, com a frente arrancada contada
	 * como o para-choque de onde veio; a semente; as rodas, a cor da porta e do capô, os acessórios das miudezas; a ferrugem; o número de lugares),
	 * sem o que mudou de propósito (o lugar, o rumo e a rolagem, que saem das medidas novas; a cor do para-choque e das miudezas) e sem as peças
	 * novas (o radiador, as engrenagens). Tirada no commit de reserva (bbb0562, 17/10/2026, num teste temporário) e igual no ramo da 1V: nenhuma
	 * peça a mais nem a menos, nenhum sorteio mudou. Desde a integração da onda 1, ela vale na regra de antes dos postes (com a rede, os carros do
	 * poste mudam, e o sorteio das peças deles também).
	 */
	static final long DIGITAL_DAS_PECAS_PELO_SORTEIO = 0x6BC7280C4BFE9A8FL;

	/**
	 * As de ANTES DA COSTURA (a integração da onda 1, 17/10/2026): a Frota do ramo da 1E (4.974 carros) e as peças do merge da 1E (as da 1V nos
	 * carros da Frota da 1E), sem o NoPoste.semPosteNoMundo no Frota.daEstrada (o NoPoste.semConferirOMundo).
	 */
	static final long FROTA_DA_1E = 0x1C3737F8AA497EB6L;
	static final long PECAS_DO_MERGE_DA_1E = 0x659A0367FA85CCA8L;

	/** A medida de hoje (os postes de hoje, com a costura), tirada uma vez num mundo novo e dividida pelos três testes (cada uma custa ~20 s). */
	private static Medida hoje;

	private static synchronized Medida hoje() {
		if (hoje == null) {
			Frota.esquecer();
			hoje = medir(ComposicoesTest.mundo(11), "");
			Frota.esquecer();
		}
		return hoje;
	}

	@Test
	void aFrotaEAsPecasDasRodoviasSaemIguais() {
		long[] d = hoje().digitais();
		assertAll(() -> assertEquals(DIGITAL_DA_FROTA, d[0], "a Frota das rodovias de hoje mudou"),
				() -> assertEquals(DIGITAL_DAS_PECAS, d[1], "as peças soltas dos carros das rodovias de hoje mudaram"),
				() -> assertEquals(DIGITAL_DOS_PNEUS, d[2], "os pneus do acostamento das rodovias de hoje mudaram"));
	}

	/**
	 * A PROVA DO LIMITE da rede da rodovia (a 1E, 17/10/2026): na regra de antes dos postes (RedeDaRodovia.naRegraDeAntes: o lado alternado, o
	 * passo de 36, os cortes de antes, nenhum de madeira), a mesma conta dá as digitais de antes. Então tudo o que a Frota e as peças mudaram veio
	 * dos postes (o NoPoste: os carros do poste, os que saíram para eles e as peças deles; as placas da rodovia, que desviam dos postes, e os
	 * carros que desviam delas).
	 * <p>
	 * ⛑ 17/10/2026 (a integração da onda 1, as duas provas da DIGITAL_DAS_PECAS): na regra de antes dos postes, a Frota e os pneus são os do commit
	 * de reserva, as peças são as da 1V (PECAS_DA_1V) e o sorteio delas é o do commit de reserva (a prova da 1V: o código juntado dá, nos postes de
	 * antes, exatamente o ramo da 1V); e, trecho a trecho contra os postes de hoje (num mundo novo, sem guardados), os pneus são os mesmos em todos e,
	 * onde a Frota é a mesma, as peças também (a prova da 1E: as peças saem dos carros da Frota, e só mudaram as dos trechos que os postes mudaram).
	 */
	@Test
	void naRegraDeAntesDosPostesAsDigitaisSaoAsDeAntes() {
		Frota.esquecer();
		Rodovias deAntes = ComposicoesTest.mundo(11);
		Medida antes = com.devilsden.ruinas.estrada.RedeDaRodovia.naRegraDeAntes(() -> medir(deAntes, " (na regra de antes dos postes)"));
		Frota.esquecer();
		Medida hoje = hoje();
		long[] d = antes.digitais();
		assertAll(() -> assertEquals(FROTA_DE_ANTES, d[0], "a Frota na regra de antes dos postes não é a de antes"),
				() -> assertEquals(PECAS_DA_1V, d[1], "as peças na regra de antes dos postes não são as da 1V"),
				() -> assertEquals(PNEUS_DE_ANTES, d[2], "os pneus na regra de antes dos postes não são os de antes"),
				() -> assertEquals(DIGITAL_DAS_PECAS_PELO_SORTEIO, d[3], "o sorteio das peças soltas na regra de antes dos postes mudou (a prova da 1V)"));
		assertEquals(antes.porTrecho().keySet(), hoje.porTrecho().keySet(), "os trechos mudaram com os postes");
		int mudaram = 0;
		for (Map.Entry<Long, long[]> e : antes.porTrecho().entrySet()) {
			long[] a = e.getValue();
			long[] h = hoje.porTrecho().get(e.getKey());
			assertEquals(a[2], h[2], "os pneus do trecho " + e.getKey() + " mudaram com os postes");
			if (a[0] == h[0]) {
				assertEquals(a[1], h[1], "as peças do trecho " + e.getKey() + " mudaram sem a Frota dele mudar");
			} else {
				mudaram++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as rodovias de antes, trecho a trecho: %d de %d com a Frota mudada pelos postes (as peças mudam só nelas)%n",
				mudaram, antes.porTrecho().size());
		assertTrue(mudaram > 0 && mudaram < antes.porTrecho().size(), "a prova precisa de trechos mudados e de trechos iguais");
	}

	/**
	 * A PROVA DA COSTURA (a integração da onda 1, 17/10/2026: o Frota.daEstrada chama o NoPoste.semPosteNoMundo, a linha que a 1E deixou para
	 * ela): sem ele, a Frota e as peças são as do merge da 1E; com ele, trecho a trecho, a Frota é a de antes menos alguns carros batidos no poste
	 * (o resto na mesma ordem; quais e por quê, o NoPosteTest.oBatidoDoPosteQueOMundoApagouSai: os postes que o mundo apaga), as peças só mudam
	 * onde a Frota mudou, e os pneus não mudam.
	 */
	@Test
	void soSaemOsBatidosDosPostesQueOMundoApagou() {
		Frota.esquecer();
		Rodovias semConferir = ComposicoesTest.mundo(11);
		Medida antes = NoPoste.semConferirOMundo(() -> medir(semConferir, " (sem o semPosteNoMundo)"));
		Frota.esquecer();
		Medida hoje = hoje();
		long[] d = antes.digitais();
		assertAll(() -> assertEquals(FROTA_DA_1E, d[0], "a Frota sem o semPosteNoMundo não é a da 1E"),
				() -> assertEquals(PECAS_DO_MERGE_DA_1E, d[1], "as peças sem o semPosteNoMundo não são as do merge da 1E"),
				() -> assertEquals(PNEUS_DE_ANTES, d[2], "os pneus sem o semPosteNoMundo não são os de antes"));
		int mudaram = 0;
		int tirados = 0;
		for (Map.Entry<Long, List<Carro>> e : antes.frotas().entrySet()) {
			List<Carro> a = e.getValue();
			List<Carro> h = hoje.frotas().get(e.getKey());
			List<Carro> ficam = new ArrayList<>();
			for (Carro c : a) {
				if (h.contains(c)) {
					ficam.add(c);
				} else {
					assertTrue(NoPoste.batidoNoPoste(c), "saiu da Frota um carro que não é batido no poste: " + c);
					tirados++;
				}
			}
			assertEquals(ficam, h, "a Frota do trecho " + e.getKey() + " ganhou ou trocou carros com a costura");
			long[] ha = antes.porTrecho().get(e.getKey());
			long[] hh = hoje.porTrecho().get(e.getKey());
			assertEquals(ha[2], hh[2], "os pneus do trecho " + e.getKey() + " mudaram com a costura");
			if (ha[0] == hh[0]) {
				assertEquals(ha[1], hh[1], "as peças do trecho " + e.getKey() + " mudaram sem a Frota dele mudar");
			} else {
				mudaram++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a costura (o semPosteNoMundo no Frota.daEstrada): %d carros batidos no poste saíram, em %d dos %d trechos%n",
				tirados, mudaram, antes.frotas().size());
		assertTrue(tirados > 0, "a prova precisa de um batido tirado");
	}

	/**
	 * Uma medida das rodovias: as digitais {a Frota, as peças, os pneus, as peças pelo sorteio}, e por trecho (a semente) os hashes {a Frota,
	 * as peças, os pneus} e a Frota.
	 */
	record Medida(long[] digitais, Map<Long, long[]> porTrecho, Map<Long, List<Carro>> frotas) {
	}

	/** A medida das rodovias do mundo (as digitais impressas com o rótulo). */
	static Medida medir(Rodovias r, String rotulo) {
		long t0 = System.nanoTime();
		BasesDoMundo mundo = BasesDoMundo.de(r);
		Map<Long, Trecho> trechos = new TreeMap<>();
		int metropoles = 0;
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				metropoles++;
				int a = m.raio() + 420;
				for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
					if (!t.rua() && !t.ferrovia()) {
						trechos.put(t.semente(), t);
					}
				}
			}
		}
		List<String> linhas = new ArrayList<>();
		List<String> frotas = new ArrayList<>();
		List<String> dasPecas = new ArrayList<>();
		List<String> dosPneus = new ArrayList<>();
		List<String> pelaSorte = new ArrayList<>();
		Map<Long, long[]> porTrecho = new TreeMap<>();
		Map<Long, List<Carro>> asFrotas = new TreeMap<>();
		int carros = 0;
		int comMilitar = 0;
		for (Trecho t : trechos.values()) {
			List<Carro> daFrota = new ArrayList<>(Frota.daEstrada(r, t));
			asFrotas.put(t.semente(), daFrota);
			carros += daFrota.size();
			comMilitar += mundo.reservas(t).isEmpty() ? 0 : 1;
			List<Object> pecas = new ArrayList<>();
			List<Object> sorteio = new ArrayList<>();
			for (Carro c : daFrota) {
				for (JuntoDosCarros.Solta s : JuntoDosCarros.doCarro(c)) {
					Carro p = s.primeiro();
					boolean roda = p.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO || p.tipo() == TipoDeCarro.PECA_RODA;
					pecas.add(roda ? List.of(p.tipo().name(), p.semente(), p.rodas(), p.ferrugem(), s.lugares().size()) : s);
					Object o = pelaSorte(s);
					if (o != null) {
						sorteio.add(o);
					}
				}
			}
			pelaSorte.add(String.format(Locale.ROOT, "%d %016X", t.semente(), HashDeAntes.hash(sorteio)));
			List<Object> pneus = new ArrayList<>();
			for (JuntoDosCarros.Solta s : JuntoDosCarros.daRodovia(t, r.greide(), r.desgaste())) {
				for (Carro p : s.lugares()) {
					pneus.add(List.of(p.tipo().name(), Double.doubleToLongBits(p.chao()), p.ferrugem(), p.rodas(), p.semente(), s.lugares().size()));
				}
			}
			long hFrota = HashDeAntes.hash(new ArrayList<Object>(daFrota));
			long hPecas = HashDeAntes.hash(pecas);
			long hPneus = HashDeAntes.hash(pneus);
			linhas.add(String.format(Locale.ROOT, "%d %016X %016X %016X", t.semente(), hFrota, hPecas, hPneus));
			frotas.add(String.format(Locale.ROOT, "%d %016X", t.semente(), hFrota));
			dasPecas.add(String.format(Locale.ROOT, "%d %016X", t.semente(), hPecas));
			dosPneus.add(String.format(Locale.ROOT, "%d %016X", t.semente(), hPneus));
			porTrecho.put(t.semente(), new long[] {hFrota, hPecas, hPneus});
		}
		long juntas = HashDeAntes.hash(new ArrayList<Object>(linhas));
		long frota = HashDeAntes.hash(new ArrayList<Object>(frotas));
		long asPecas = HashDeAntes.hash(new ArrayList<Object>(dasPecas));
		long osPneus = HashDeAntes.hash(new ArrayList<Object>(dosPneus));
		long peloSorteio = HashDeAntes.hash(new ArrayList<Object>(pelaSorte));
		System.out.printf(Locale.ROOT, "[medida] as rodovias de antes%s: %d metrópoles, %d rodovias (%d com bloqueio militar), %d carros; as impressões "
				+ "digitais: a Frota 0x%016XL, as peças 0x%016XL, os pneus 0x%016XL (as três juntas, a digital de antes do commit de reserva: "
				+ "0x%016XL); as peças pelo sorteio (a prova do limite da 1V) 0x%016XL; %.1f s%n", rotulo, metropoles, trechos.size(), comMilitar, carros,
				frota, asPecas, osPneus, juntas, peloSorteio, (System.nanoTime() - t0) / 1e9);
		assertTrue(trechos.size() > 200 && carros > 1000, "poucas rodovias ou poucos carros");
		return new Medida(new long[] {frota, asPecas, osPneus, peloSorteio}, porTrecho, asFrotas);
	}

	/**
	 * Uma peça só pelo sorteio (a prova do limite da 1V, 17/10/2026): a roda pelo tipo, a semente, as rodas, a ferrugem e o número de lugares;
	 * a porta e o capô também pela cor; a frente arrancada como o para-choque de onde veio (a semente, a ferrugem, os lugares); as miudezas pelos
	 * acessórios. As peças novas (o radiador, as engrenagens) ficam de fora (null).
	 */
	static Object pelaSorte(JuntoDosCarros.Solta s) {
		Carro p = s.primeiro();
		int n = s.lugares().size();
		return switch (p.tipo()) {
			case PECA_RODA_DE_CARRO, PECA_RODA -> List.of(p.tipo().name(), p.semente(), p.rodas(), p.ferrugem(), n);
			case PECA_PORTA_DE_CARRO, PECA_CAPO -> List.of(p.tipo().name(), p.semente(), p.cor(), p.ferrugem(), n);
			case PECA_PARA_CHOQUE, PECA_FRENTE_DE_CARRO -> List.of("PECA_PARA_CHOQUE", p.semente(), p.ferrugem(), n);
			case PECA_MIUDEZAS -> List.of(p.tipo().name(), p.semente(), p.extras(), p.ferrugem(), n);
			default -> null;
		};
	}
}
