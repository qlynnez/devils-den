package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.MenteDaNoite;
import com.devilsden.criaturas.noite.MenteDaNoite.Olhar;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.MenteDaNoite.Pedido;
import com.devilsden.criaturas.noite.MenteDaNoite.Tipo;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;
import com.devilsden.criaturas.noite.MenteDaNoite.VagaVista;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.ParametrosDaNoite.Degrau;
import com.devilsden.criaturas.noite.PlanoDaNoite;

import org.junit.jupiter.api.Test;

/**
 * OS DEGRAUS COMO DADO E O SEGURAR DO MEDO (a V5, pacote 2, a calibração, 20/11/2026; a lista da V5, V5-P2-06 e V5-18). Sem o jogo:
 * <ul>
 * <li>o arquivo {@code degraus.csv} do jar carrega, e a escalada da 1.2 do plano está nele (a N1 só a de ensino; a N2 com caçada em parte das
 * noites; da N3 uma por noite; a espreitadora da N5; duas caçando da N8);</li>
 * <li>o arquivo quebrado não sobe calado (o cabeçalho, as colunas, a ordem, o mínimo acima do máximo, a chance, a espreita);</li>
 * <li>o Medo da caçada perto: com a caçadora parada a 10 blocos por 60 s e a intensidade parada, a mente manda o Medo ~1 vez a cada 9 s (o
 * pacote 1 media ~1 a cada 3 s com o segurar de 2 s).</li>
 * </ul>
 */
class DegrausDaNoiteTest {
	@Test
	void oArquivoDoJarCarregaComAEscalada() {
		Degrau[] d = new Degrau[8];
		for (int n = 1; n <= 8; n++) {
			d[n - 1] = ParametrosDaNoite.degrau(n);
			assertEquals(n, d[n - 1].n(), "o degrau " + n);
		}
		assertEquals(0.0, d[0].chanceDeCacada(), "a N1 só tem a caçada de ensino (à parte)");
		assertEquals(0, d[0].cacadoras(), "a N1 sem caçadora da tabela");
		assertTrue(d[1].chanceDeCacada() > 0.0 && d[1].chanceDeCacada() < 1.0, "a N2 com caçada em parte das noites");
		for (int n = 3; n <= 8; n++) {
			assertEquals(1.0, d[n - 1].chanceDeCacada(), "da N3, uma caçada por noite: N" + n);
			assertTrue(d[n - 1].cacadoras() >= 1, "da N3, ao menos uma caçadora: N" + n);
		}
		for (int n = 1; n <= 8; n++) {
			assertEquals(n >= 5, d[n - 1].espreita(), "a espreitadora da N5: N" + n);
		}
		assertEquals(2, d[7].cacadoras(), "duas caçando da N8");
		assertEquals(d[7], ParametrosDaNoite.degrau(30), "acima do último, o último");
		assertEquals(d[0], ParametrosDaNoite.degrau(0), "abaixo do 1, o 1");
	}

	static List<String> arquivo(String... dados) {
		List<String> l = new ArrayList<>();
		l.add("# um comentário");
		l.add(ParametrosDaNoite.COLUNAS_DOS_DEGRAUS);
		l.addAll(Arrays.asList(dados));
		return l;
	}

	@Test
	void oArquivoQuebradoNaoSobeCalado() {
		Degrau[] ok = ParametrosDaNoite.degrausDe(arquivo("1,60,150,1,2,0.0,0,0,0,nao", "", "2,60,150,1,3,0.70,240,360,1,nao"));
		assertEquals(2, ok.length);
		assertFalse(ok[1].espreita());
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(List.of("n,errado", "1,60,150,1,2,0.0,0,0,0,nao")),
				"o cabeçalho errado");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("1,60,150,1,2,0.0,0,0,nao")), "9 colunas");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("2,60,150,1,2,0.0,0,0,0,nao")), "fora da ordem");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("1,150,60,1,2,0.0,0,0,0,nao")), "o mínimo acima");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("1,60,150,1,2,1.5,0,0,0,nao")), "a chance");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("1,60,150,1,2,0.0,0,0,0,talvez")), "a espreita");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("1,60,150,1,2,0.0,0,0,9,nao")), "o teto");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo("1,60,150,1,2,0.0,100,600,1,nao")),
				"a caçada depois das 22.500");
		assertThrows(IllegalStateException.class, () -> ParametrosDaNoite.degrausDe(arquivo()), "nenhum degrau");
	}

	@Test
	void oMedoDaCacadaPertoNaoMandaACada3s() {
		// a caçadora que tirou o Medo do aviso (as ~80% do plano): desde a revisão independente (21/11/2026) só ela tem o vento da caçada perto
		// (a semente 77 é das ~20% sem ele; a 1ª com ele a partir dela)
		PlanoDaNoite plano = null;
		for (long k = 77L; plano == null || !plano.cacadas.get(0).comMedo(); k++) {
			plano = PlanoDaNoite.gerar(Genomas.mistura(k), 3, ParametrosDaNoite.NORMAL, false);
		}
		MenteDaNoite m = new MenteDaNoite(plano, false);
		int r0 = 13_500;
		m.adotar(Vaga.PRINCIPAL, Papel.CACADORA, r0);
		VagaVista[] v = new VagaVista[Vaga.values().length];
		Arrays.fill(v, VagaVista.NENHUMA);
		// a caçadora parada a 10 blocos, vista, com o alvo nele, sem ferir: a intensidade sobe +1/s até o teto e para lá
		v[Vaga.PRINCIPAL.ordinal()] = new VagaVista(true, Fase.CACA, 10.0, true, true, true);
		int medos = 0;
		int medosNoTeto = 0;
		for (int s = 0; s < 240; s++) {
			int r = r0 + s * ParametrosDaNoite.SEGUNDO;
			List<Pedido> p = m.passo(new Olhar(r, false, true, true, 0F, false, false, false, 3, 1, v));
			for (Pedido x : p) {
				if (x.tipo() == Tipo.MEDO) {
					medos++;
					if (s >= 180) {
						medosNoTeto++;
					}
				}
			}
		}
		// com a intensidade no teto (os últimos 60 s), o nível pedido é o mesmo: só o segurar e a meia-vida decidem a próxima vez
		int segundosAteONovo = ParametrosDaNoite.MEDO_CACADA_SEGURA / ParametrosDaNoite.SEGUNDO;
		assertTrue(medosNoTeto >= 60 / (segundosAteONovo + 3) && medosNoTeto <= 60 / segundosAteONovo + 1,
				"o Medo no teto da intensidade: " + medosNoTeto + " envios em 60 s (o total " + medos + ")");
		assertTrue(medosNoTeto <= 8, "o Medo ainda manda a cada ~3 s: " + medosNoTeto + " em 60 s");
	}

	/**
	 * A hora da 1ª caçadora por degrau (a lista da V5, V5-09; a reverificação de 21/11/2026, o N27): em 1.000 planos de cada degrau (o Normal, com
	 * e sem a noite pesada), a 1ª caçadora nasce DENTRO da faixa da lista, em segundos depois das 13.000: a N2 de 240 a 360, a N3 de 180 a 300,
	 * da N4 em diante de 150 a 300; e os planos usam a faixa inteira (as pontas a ≤ 10 s). As faixas estão AQUI de propósito (o contrato da lista):
	 * a troca no {@code degraus.csv} ou no {@code PlanoDaNoite} que tirar o nascer da faixa derruba o teste, e a lista e o código voltam a andar
	 * juntos.
	 */
	@Test
	void aPrimeiraCacadoraNasceNaFaixaDaLista() {
		int[][] faixas = { { 2, 240, 360 }, { 3, 180, 300 }, { 4, 150, 300 }, { 5, 150, 300 }, { 6, 150, 300 }, { 7, 150, 300 }, { 8, 150, 300 },
				{ 12, 150, 300 } };
		for (int[] f : faixas) {
			int degrau = f[0];
			for (boolean pesada : new boolean[] { false, true }) {
				int min = Integer.MAX_VALUE;
				int max = Integer.MIN_VALUE;
				int comCacada = 0;
				for (int k = 0; k < 1_000; k++) {
					PlanoDaNoite p = PlanoDaNoite.gerar(Genomas.mistura(0xA1FA_05C0L + 7_919L * k + 104_729L * degrau), degrau, ParametrosDaNoite.NORMAL,
							pesada);
					if (p.cacadas.isEmpty()) {
						continue;
					}
					comCacada++;
					int nascer = p.cacadas.get(0).nascer();
					int depois = nascer - 13_000;
					assertEquals(0, depois % ParametrosDaNoite.SEGUNDO, "a hora não cai num segundo inteiro: N" + degrau);
					int s = depois / ParametrosDaNoite.SEGUNDO;
					assertTrue(s >= f[1] && s <= f[2], "a 1ª caçadora da N" + degrau + (pesada ? " pesada" : "") + " nasceu " + s
							+ " s depois das 13.000 (a faixa da lista: " + f[1] + " a " + f[2] + ")");
					min = Math.min(min, s);
					max = Math.max(max, s);
				}
				assertTrue(comCacada > (degrau == 2 ? 600 : 990), "poucos planos com caçada na N" + degrau + ": " + comCacada);
				assertTrue(min <= f[1] + 10 && max >= f[2] - 10, "a N" + degrau + " não usa a faixa inteira: de " + min + " a " + max + " s");
			}
		}
	}
}
