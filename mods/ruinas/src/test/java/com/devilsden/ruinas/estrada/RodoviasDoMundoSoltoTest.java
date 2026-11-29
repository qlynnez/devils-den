package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * O MUNDO SOLTO (a revisão da B1 da rota nova, 28/11/2026): as provas sem o jogo de que nada estático segura um Rodovias depois de ele sair
 * de uso. Um mapa fraco cujo valor lê a chave nunca solta (o IndustriasDoMundo.POR_MUNDO dos testes, até a B1; o Rodovias.POR_MUNDO do
 * jogo, até a revisão): por isso cada prova confere, por uma WeakReference, que o objeto sai depois de um GC completo (o System.gc() num
 * laço com limite). O controle positivo prova que a conferência enxerga o defeito. A prova no jogo é o roteiro b1-mundos (o doc 05).
 */
class RodoviasDoMundoSoltoTest {
	@AfterEach
	void esquecer() {
		Rodovias.esquecerOsMundos();
	}

	/** O controle: o mapa fraco cujo valor lê a chave segura a chave (o defeito que as outras provas reprovam). */
	@Test
	void oMapaFracoCujoValorLeAChaveNuncaSolta() {
		Map<Object, Supplier<Object>> fraco = new WeakHashMap<>();
		WeakReference<Object> chave = colocar(fraco);
		assertFalse(soltou(chave), "o controle: a chave lida pelo valor ficou viva");
		fraco.clear();
		assertTrue(soltou(chave), "o controle: depois do clear, a chave sai");
	}

	private static WeakReference<Object> colocar(Map<Object, Supplier<Object>> fraco) {
		Object chave = new Object();
		fraco.put(chave, () -> chave);
		return new WeakReference<>(chave);
	}

	/**
	 * O jogo: o Rodovias do mundo, guardado no Rodovias.POR_MUNDO pelo mundo, com o chão do greide lendo o mundo (como o Rodovias.de lê o
	 * ServerLevel): fica vivo enquanto o servidor roda, e sai, junto com o mundo, no esquecerOsMundos (o SERVER_STOPPED).
	 */
	@Test
	void oRodoviasDoMundoSaiQuandoOServidorPara() {
		WeakReference<?>[] refs = abrirUmMundo();
		assertFalse(soltou(refs[0]), "o mundo aberto segue vivo pelo Rodovias.POR_MUNDO (o valor lê a chave)");
		Rodovias.esquecerOsMundos();
		assertTrue(soltou(refs[0]), "o mundo saiu depois do esquecerOsMundos");
		assertTrue(soltou(refs[1]), "o Rodovias saiu depois do esquecerOsMundos");
	}

	private static WeakReference<?>[] abrirUmMundo() {
		Object mundo = new Object();
		Rodovias r = new Rodovias(new Povoados(11, (x, z) -> false), (x, z) -> 64 + (mundo.hashCode() & 0), nenhumVulcao(), (x, z) -> PESOS);
		IndustriasDoMundo.de(r, nenhumVulcao());
		synchronized (Rodovias.class) {
			Rodovias.mundosAbertos().put(mundo, r);
		}
		return new WeakReference<?>[] {new WeakReference<>(mundo), new WeakReference<>(r)};
	}

	/**
	 * Os testes: o Rodovias de um teste sai depois de pedir os distritos, as subestações, os aterros e as plantas das rodovias (o
	 * IndustriasDoMundo e os sítios da variação ficam no próprio Rodovias, pelo sitioDaVariacao). Reprova um mapa estático que segure o
	 * Rodovias, como o IndustriasDoMundo.POR_MUNDO de antes da B1 (64 a 88% das amostras do JFR no executor do Carros).
	 */
	@Test
	void oRodoviasDeUmTesteSaiDepoisDeUsado() {
		WeakReference<Rodovias> r = usarUmMundo();
		assertTrue(soltou(r), "o Rodovias de um teste ficou vivo: um mapa estático o segura (o doc 05, a memória dos testes)");
	}

	private static WeakReference<Rodovias> usarUmMundo() {
		Rodovias r = new Rodovias(new Povoados(11, (x, z) -> false), RelevoDeMentira::chao, nenhumVulcao(), (x, z) -> PESOS);
		IndustriasDoMundo.de(r, nenhumVulcao()).reservado(0, 0, 255, 255);
		SubestacoesDoMundo.de(r);
		AterrosSanitariosDoMundo.de(r);
		for (Povoados.Trecho t : r.trechosPerto(-2048, -2048, 2048, 2048)) {
			if (!t.rua() && !t.ferrovia()) {
				r.plantaDaRodovia(t);
			}
		}
		return new WeakReference<>(r);
	}

	/** Os pesos dos estilos (os dos testes; o piso do bioma pede o jogo carregado). */
	private static final double[] PESOS = {0.35, 0.3, 0.2, 0.15};

	private static Ferrovias.Vulcoes nenhumVulcao() {
		return (x0, z0, x1, z1) -> List.of();
	}

	/** O objeto saiu depois de um GC completo? Até 20 voltas de System.gc() (cada uma com 20 ms para os fracos se limparem). */
	static boolean soltou(WeakReference<?> w) {
		for (int i = 0; i < 20 && w.get() != null; i++) {
			System.gc();
			try {
				Thread.sleep(20);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}
		return w.get() == null;
	}
}
