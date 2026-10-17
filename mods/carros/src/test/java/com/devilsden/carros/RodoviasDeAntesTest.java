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
	 */
	static final long DIGITAL_DA_FROTA = 0x1C3737F8AA497EB6L;

	/**
	 * AS PEÇAS SOLTAS dos carros da Frota (a roda solta só pelo tipo, a semente, as rodas, a ferrugem e o número de lugares). Tirada no commit
	 * de reserva da atualização de variação (16/10/2026: 0x78098DD2303BE189L, a PECAS_DE_ANTES); muda na 1V (as peças reconhecíveis) e na 1E
	 * (17/10/2026: as peças dos carros da Frota nova), cada uma com a prova do limite; o integrador a refaz no merge da 1E (o conflito
	 * esperado: a crítica, ponto 6).
	 */
	static final long DIGITAL_DAS_PECAS = 0x912765FAFBC4698AL;

	/**
	 * OS PNEUS DO ACOSTAMENTO (o chão, a ferrugem, as rodas, a semente e o número de lugares), tirada no commit de reserva da atualização de
	 * variação (16/10/2026) com a mesma conta. Não depende da Frota nem dos postes: fica igual na onda 1.
	 */
	static final long DIGITAL_DOS_PNEUS = 0x08CA2B613D93D4E8L;

	/**
	 * As digitais da REGRA DE ANTES dos postes (a atualização de variação, a frente 1E, 17/10/2026: a prova do limite do plano §10): as do
	 * commit de reserva. Com os postes de antes (RedeDaRodovia.naRegraDeAntes), a mesma conta dá estas três; com a rede, só a Frota e as peças
	 * mudam (as dos carros do poste: o NoPoste segue os postes), e a dos pneus fica.
	 */
	static final long FROTA_DE_ANTES = 0xA0C92AE02A809713L;
	static final long PECAS_DE_ANTES = 0x78098DD2303BE189L;
	static final long PNEUS_DE_ANTES = 0x08CA2B613D93D4E8L;

	@Test
	void aFrotaEAsPecasDasRodoviasSaemIguais() {
		Frota.esquecer();
		long[] d = medir(ComposicoesTest.mundo(11), "");
		Frota.esquecer();
		assertAll(() -> assertEquals(DIGITAL_DA_FROTA, d[0], "a Frota das rodovias de hoje mudou"),
				() -> assertEquals(DIGITAL_DAS_PECAS, d[1], "as peças soltas dos carros das rodovias de hoje mudaram"),
				() -> assertEquals(DIGITAL_DOS_PNEUS, d[2], "os pneus do acostamento das rodovias de hoje mudaram"));
	}

	/**
	 * A PROVA DO LIMITE da rede da rodovia (a 1E, 17/10/2026): na regra de antes dos postes (RedeDaRodovia.naRegraDeAntes: o lado alternado, o
	 * passo de 36, os cortes de antes, nenhum de madeira), a mesma conta dá as três digitais do commit de reserva. Então tudo o que a Frota e
	 * as peças mudaram veio dos postes (o NoPoste: os carros do poste, os que saíram para eles e as peças deles; as placas da rodovia, que
	 * desviam dos postes, e os carros que desviam delas).
	 */
	@Test
	void naRegraDeAntesDosPostesAsDigitaisSaoAsDeAntes() {
		Frota.esquecer();
		long[] d = com.devilsden.ruinas.estrada.RedeDaRodovia.naRegraDeAntes(() -> medir(ComposicoesTest.mundo(11), " (na regra de antes dos postes)"));
		Frota.esquecer();
		assertAll(() -> assertEquals(FROTA_DE_ANTES, d[0], "a Frota na regra de antes dos postes não é a de antes"),
				() -> assertEquals(PECAS_DE_ANTES, d[1], "as peças na regra de antes dos postes não são as de antes"),
				() -> assertEquals(PNEUS_DE_ANTES, d[2], "os pneus na regra de antes dos postes não são os de antes"));
	}

	/** As três digitais {a Frota, as peças, os pneus} das rodovias do mundo, impressas com o rótulo. */
	static long[] medir(Rodovias r, String rotulo) {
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
		int carros = 0;
		int comMilitar = 0;
		for (Trecho t : trechos.values()) {
			List<Carro> daFrota = Frota.daEstrada(r, t);
			carros += daFrota.size();
			comMilitar += mundo.reservas(t).isEmpty() ? 0 : 1;
			List<Object> pecas = new ArrayList<>();
			for (Carro c : daFrota) {
				for (JuntoDosCarros.Solta s : JuntoDosCarros.doCarro(c)) {
					Carro p = s.primeiro();
					boolean roda = p.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO || p.tipo() == TipoDeCarro.PECA_RODA;
					pecas.add(roda ? List.of(p.tipo().name(), p.semente(), p.rodas(), p.ferrugem(), s.lugares().size()) : s);
				}
			}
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
		}
		long juntas = HashDeAntes.hash(new ArrayList<Object>(linhas));
		long frota = HashDeAntes.hash(new ArrayList<Object>(frotas));
		long asPecas = HashDeAntes.hash(new ArrayList<Object>(dasPecas));
		long osPneus = HashDeAntes.hash(new ArrayList<Object>(dosPneus));
		System.out.printf(Locale.ROOT, "[medida] as rodovias de antes%s: %d metrópoles, %d rodovias (%d com bloqueio militar), %d carros; as impressões "
				+ "digitais: a Frota 0x%016XL, as peças 0x%016XL, os pneus 0x%016XL (as três juntas, a digital de antes do commit de reserva: "
				+ "0x%016XL); %.1f s%n", rotulo, metropoles, trechos.size(), comMilitar, carros, frota, asPecas, osPneus, juntas, (System.nanoTime() - t0) / 1e9);
		assertTrue(trechos.size() > 200 && carros > 1000, "poucas rodovias ou poucos carros");
		return new long[] {frota, asPecas, osPneus};
	}
}
