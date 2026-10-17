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
	 * A FROTA de cada rodovia (os carros civis, com as reservas dos bloqueios militares), tirada no commit de reserva da atualização de
	 * variação (16/10/2026) com a mesma conta. Muda na 1E (o NoPoste com os regimes), com a prova do limite.
	 */
	static final long DIGITAL_DA_FROTA = 0xA0C92AE02A809713L;

	/**
	 * AS PEÇAS SOLTAS dos carros da Frota (a roda solta só pelo tipo, a semente, as rodas, a ferrugem e o número de lugares), tirada no commit
	 * de reserva da atualização de variação (16/10/2026) com a mesma conta. Muda na 1V (as peças reconhecíveis) e na 1E (as peças dos carros
	 * do poste), cada uma com a prova do limite; o integrador a refaz no merge da 1E.
	 * <p>
	 * ⛑ 17/10/2026 (a 1V; o plano §10, a crítica, ponto 5): mudou DE PROPÓSITO (a de antes, 0x78098DD2303BE189L): a frente arrancada no lugar do
	 * para-choque da frente do batido pesado (as medidas e a cor dela), o radiador, as medidas novas da porta, do capô e das miudezas (os lugares
	 * saem delas), a porta e a frente de cara no chão, o para-choque de trás pintado e o retrovisor na cor do carro, as engrenagens do caminhão
	 * sem rodas. A prova do limite é a DIGITAL_DAS_PECAS_PELO_SORTEIO.
	 */
	static final long DIGITAL_DAS_PECAS = 0xBDC5F6060FFA9C10L;

	/**
	 * A PROVA DO LIMITE da DIGITAL_DAS_PECAS (17/10/2026, a 1V): as mesmas peças das 252 rodovias só pelo SORTEIO de cada uma (o tipo, com a frente
	 * arrancada contada como o para-choque de onde veio; a semente; as rodas, a cor da porta e do capô, os acessórios das miudezas; a ferrugem; o
	 * número de lugares), sem o que mudou de propósito (o lugar, o rumo e a rolagem, que saem das medidas novas; a cor do para-choque e das
	 * miudezas) e sem as peças novas (o radiador, as engrenagens). Tirada no commit de reserva (bbb0562, 17/10/2026, num teste temporário) e igual
	 * neste ramo: nenhuma peça a mais nem a menos, nenhum sorteio mudou.
	 */
	static final long DIGITAL_DAS_PECAS_PELO_SORTEIO = 0x6BC7280C4BFE9A8FL;

	/**
	 * OS PNEUS DO ACOSTAMENTO (o chão, a ferrugem, as rodas, a semente e o número de lugares), tirada no commit de reserva da atualização de
	 * variação (16/10/2026) com a mesma conta. Não depende da Frota nem dos postes: fica igual na onda 1.
	 */
	static final long DIGITAL_DOS_PNEUS = 0x08CA2B613D93D4E8L;

	@Test
	void aFrotaEAsPecasDasRodoviasSaemIguais() {
		long t0 = System.nanoTime();
		Rodovias r = ComposicoesTest.mundo(11);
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
		int carros = 0;
		int comMilitar = 0;
		for (Trecho t : trechos.values()) {
			List<Carro> daFrota = Frota.daEstrada(r, t);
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
		}
		long juntas = HashDeAntes.hash(new ArrayList<Object>(linhas));
		long frota = HashDeAntes.hash(new ArrayList<Object>(frotas));
		long asPecas = HashDeAntes.hash(new ArrayList<Object>(dasPecas));
		long osPneus = HashDeAntes.hash(new ArrayList<Object>(dosPneus));
		long peloSorteio = HashDeAntes.hash(new ArrayList<Object>(pelaSorte));
		System.out.printf(Locale.ROOT, "[medida] as rodovias de antes: %d metrópoles, %d rodovias (%d com bloqueio militar), %d carros; as impressões "
				+ "digitais: a Frota 0x%016XL, as peças 0x%016XL, os pneus 0x%016XL (as três juntas, a digital de antes do commit de reserva: "
				+ "0x%016XL); as peças pelo sorteio (a prova do limite da 1V) 0x%016XL; %.1f s%n", metropoles, trechos.size(), comMilitar, carros, frota,
				asPecas, osPneus, juntas, peloSorteio, (System.nanoTime() - t0) / 1e9);
		assertTrue(trechos.size() > 200 && carros > 1000, "poucas rodovias ou poucos carros");
		assertAll(() -> assertEquals(DIGITAL_DA_FROTA, frota, "a Frota das rodovias de hoje mudou"),
				() -> assertEquals(DIGITAL_DAS_PECAS, asPecas, "as peças soltas dos carros das rodovias de hoje mudaram"),
				() -> assertEquals(DIGITAL_DOS_PNEUS, osPneus, "os pneus do acostamento das rodovias de hoje mudaram"),
				() -> assertEquals(DIGITAL_DAS_PECAS_PELO_SORTEIO, peloSorteio, "o sorteio das peças soltas mudou (a prova do limite da 1V)"));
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
