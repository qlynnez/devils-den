package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O CAMINHÃO DE LIXO NAS RUAS (a atualização de variação, a frente 1V, 17/10/2026; o plano da variação §5.2 D): nas 115 metrópoles e nas vilas de
 * 8 x 8 células de vila do mundo 11, os caminhões por cidade (no máximo 3; a média contra o λ da cidade), o λ por 10 km de rua (o teto 0,8), o
 * lugar (no meio-fio da rua de comércio, sem encostar no mobiliário nem nos carros da rua), a pintura da coleta da cidade (os da mesma cidade
 * combinam), as cenas (a tampa fechada, levantada, batido ou virado) e a conta pura (a mesma depois de esquecer). E o FILTRO DA COLETA (a crítica,
 * ponto 8), pela conta: o veículo que encosta numa coluna de ponto de coleta sai; a caçamba ocupa a coluna dela e a do lado para onde olha.
 */
class NaColetaTest {
	/** Os guardados dos veículos são esquecidos antes e depois (outra classe pode ter guardado os de um mundo com as mesmas sementes). */
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void osCaminhoesDasCidades() {
		long t0 = System.nanoTime();
		Rodovias r = ComposicoesTest.mundo(11);
		List<Povoado> metropoles = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					metropoles.add(m);
				}
			}
		}
		List<Povoado> vilas = new ArrayList<>();
		for (int cx = 0; cx < 24; cx++) {
			for (int cz = 0; cz < 24; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA) {
					vilas.add(v);
				}
			}
		}
		int[] porMetropole = new int[4];
		int[] porVila = new int[4];
		int caminhoes = 0;
		int fechada = 0;
		int levantada = 0;
		int virado = 0;
		int batido = 0;
		double kmDeRua = 0;
		int naAmostra = 0;
		int juntos = 0;
		for (List<Povoado> cidades : List.of(metropoles, vilas)) {
			for (Povoado p : cidades) {
				List<Carro> doLugar = NaColeta.daCidade(r, p);
				assertTrue(doLugar.size() <= NaColeta.MAXIMO, p + ": " + doLugar.size());
				(p.tipo() == Povoados.Tipo.METROPOLE ? porMetropole : porVila)[doLugar.size()]++;
				if (p.tipo() == Povoados.Tipo.METROPOLE && naAmostra < 20) {
					naAmostra++;
					Set<Long> vistos = new HashSet<>();
					for (Trecho t : r.trechosPerto(p.x() - p.raio(), p.z() - p.raio(), p.x() + p.raio(), p.z() + p.raio())) {
						if (t.rua() && vistos.add(t.semente())) {
							kmDeRua += t.comprimento() / 1000.0;
						}
					}
				}
				int corDaCaixa = -1;
				for (Carro c : doLugar) {
					caminhoes++;
					assertEquals(TipoDeCarro.CAMINHAO_DE_LIXO, c.tipo());
					conferirOLugar(r, c);
					// ⛑ 17/10/2026 (a costura da integração da onda 1): junto de uma caçamba (o meio do caminhão a até 16 dela, em x e em z)
					int cx = (int) Math.floor(c.x());
					int cz = (int) Math.floor(c.z());
					for (com.devilsden.ruinas.cidade.PontosDeColeta.Ponto q : com.devilsden.ruinas.cidade.PontosDeColeta.perto(r, cx - 16, cz - 16, cx + 16, cz + 16)) {
						if (q.tipo() == com.devilsden.ruinas.cidade.PontosDeColeta.Tipo.CACAMBA) {
							juntos++;
							break;
						}
					}
					// a caixa na cor da coleta da cidade: os da mesma cidade combinam (o tom e a poeira de cada um)
					if (corDaCaixa >= 0) {
						for (int k = 0; k <= 16; k += 8) {
							assertTrue(Math.abs((corDaCaixa >> k & 255) - (c.cor2() >> k & 255)) <= 50, p + ": as cores da coleta da cidade");
						}
					}
					corDaCaixa = c.cor2();
					if (!c.deRodas()) {
						virado++;
					} else if (Amassado.algum(c.amassado())) {
						batido++;
					} else if (c.portaAberta() == 2) {
						levantada++;
						// ⛑ 17/10/2026 (a revisão da 1V): a boca de carga sobe com a tampa; os sacos dela são os caídos atrás (a mancha), não os da boca
						assertTrue((c.extras() & c.tipo().bit("sacos")) == 0, "a tampa levantada com os sacos na boca (que subiu)");
						assertTrue(Carga.doVeiculo(c).mancha() != null && Carga.doVeiculo(c).mancha().tipo() == Carga.Tipo.LIXO, "a mancha do lixo");
					} else {
						fechada++;
					}
				}
			}
		}
		int nasMetropoles = porMetropole[1] + 2 * porMetropole[2] + 3 * porMetropole[3];
		double media = nasMetropoles / (double) metropoles.size();
		double mediaVila = (porVila[1] + 2 * porVila[2] + 3 * porVila[3]) / (double) Math.max(1, vilas.size());
		// o λ por 10 km de rua: a média por metrópole pela média dos km de rua das 20 da amostra
		double lambda = media / (kmDeRua / naAmostra) * 10;
		System.out.printf(Locale.ROOT, "[medida] o caminhão de lixo: %d metrópoles %s (média %.2f; %.1f km de rua por metrópole: λ %.2f por 10 km de rua), %d "
				+ "vilas %s (média %.2f); %d caminhões (%d junto de uma caçamba): a tampa fechada %d, levantada %d, batido %d, virado %d; %.1f s%n",
				metropoles.size(), java.util.Arrays.toString(porMetropole), media, kmDeRua / naAmostra, lambda, vilas.size(), java.util.Arrays.toString(porVila),
				mediaVila, caminhoes, juntos, fechada, levantada, batido, virado, (System.nanoTime() - t0) / 1e9);
		// ⛑ 17/10/2026 (o conserto das raras: 1 por 50 km de rua; antes, 1 por 20 km, a média 1,21 e 0,22): o λ de 0,52 e 0,10 com a folga da amostra
		assertTrue(media > 0.3 && media < 0.9, "a média por metrópole: " + media);
		assertTrue(mediaVila > 0.02 && mediaVila < 0.2, "a média por vila: " + mediaVila);
		assertTrue(lambda <= 0.8, "o λ por 10 km de rua: " + lambda);
		assertTrue(fechada > levantada && levantada > batido + virado && batido + virado > 0, "as cenas");
		// ⛑ 17/10/2026 (a costura da integração da onda 1): a maioria junto de uma caçamba (medido: 167 de 215)
		assertTrue(juntos * 2 > caminhoes, "junto de uma caçamba: " + juntos + " de " + caminhoes);
		// a conta pura: a mesma depois de esquecer
		Povoado m = metropoles.get(0);
		List<Carro> antes = NaColeta.daCidade(r, m);
		NaColeta.esquecer();
		assertEquals(antes, NaColeta.daCidade(r, m), "a mesma conta");
	}

	/** O caminhão está no meio-fio de uma rua (perto da beira da pista), sem encostar no mobiliário nem nos carros dela. */
	private static void conferirOLugar(Rodovias r, Carro c) {
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : r.trechosPerto((int) c.x() - 8, (int) c.z() - 8, (int) c.x() + 8, (int) c.z() + 8)) {
			Povoados.Posicao q = Povoados.posicao(t, c.x(), c.z());
			if (t.rua() && q != null && (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado()))) {
				rua = t;
				pos = q;
			}
		}
		assertTrue(rua != null && Math.abs(pos.lado()) <= rua.via().meiaPista + 1, c + ": fora da rua");
		// ⛑ 17/10/2026 (a revisão da 1V): o caminhão inteiro longe das pontas do trecho (o cruzamento, a praça), com o deslize de 1,5 do Frota.naPista
		double meio = c.tipo().comprimento / 32.0;
		assertTrue(pos.estacao() - meio >= NaColeta.margem(rua.a()) - 1.6 && pos.estacao() + meio <= rua.comprimento() - NaColeta.margem(rua.b()) + 1.6,
				c + ": na ponta do trecho (" + pos.estacao() + " de " + rua.comprimento() + ")");
		Sinalizacao s = r.sinalizacaoDe(rua);
		List<double[]> reservas = new ArrayList<>(s != null ? s.reservas(rua) : List.of());
		assertFalse(Frota.encosta(c, rua, reservas), c + ": no mobiliário");
		assertFalse(NaFrente.encostaEmAlgum(c, Frota.daEstrada(r, rua)), c + ": num carro da rua");
		// ⛑ 17/10/2026 (a revisão da 1V): nem no veículo da frente de nenhum prédio perto (o do vizinho também)
		List<Carro> daFrente = new ArrayList<>();
		for (com.devilsden.ruinas.cidade.Planta planta : r.plantasPerto((int) c.x() - 40, (int) c.z() - 40, (int) c.x() + 40, (int) c.z() + 40)) {
			for (com.devilsden.ruinas.cidade.Predio q : planta.predios()) {
				daFrente.addAll(NaFrente.doPredio(r, q));
			}
		}
		assertFalse(NaFrente.encostaEmAlgum(c, daFrente), c + ": no veículo da frente de um prédio");
	}

	@Test
	void oFiltroDaColetaPelaConta() {
		Carro c = new Carro(TipoDeCarro.SEDA, 100.5, 200.5, 64, 0, 0, 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		Set<Long> colunas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			colunas.add(Estacionar.coluna(cel.x(), cel.z()));
		}
		long dentro = colunas.iterator().next();
		assertTrue(Estacionar.encostaNaColeta(c, Set.of(dentro)), "a coluna do carro");
		assertFalse(Estacionar.encostaNaColeta(c, Set.of(Estacionar.coluna(130, 230))), "longe");
		// a caçamba ocupa a coluna dela e a do lado para onde olha; a lixeira, só a dela
		Set<Long> cacamba = NaColeta.colunas(List.of(new PontosDeColeta.Ponto(10, 20, 64, PontosDeColeta.Tipo.CACAMBA, 0, 0, 1, false)));
		assertEquals(Set.of(Estacionar.coluna(10, 20), Estacionar.coluna(11, 20)), cacamba);
		Set<Long> lixeira = NaColeta.colunas(List.of(new PontosDeColeta.Ponto(10, 20, 64, PontosDeColeta.Tipo.LIXEIRA, 0, 0, 1, false)));
		assertEquals(Set.of(Estacionar.coluna(10, 20)), lixeira);
		// as peças: o lugar numa coluna da coleta sai; a peça sem lugar sai inteira
		JuntoDosCarros.Solta s = new JuntoDosCarros.Solta(List.of(c, c.comLugar(130.5, 230.5, 64)));
		List<JuntoDosCarros.Solta> sem = Estacionar.semAColeta(List.of(s), Set.of(dentro));
		assertEquals(1, sem.size());
		assertEquals(1, sem.get(0).lugares().size());
		assertTrue(Estacionar.semAColeta(List.of(new JuntoDosCarros.Solta(List.of(c))), Set.of(dentro)).isEmpty());
	}
}
