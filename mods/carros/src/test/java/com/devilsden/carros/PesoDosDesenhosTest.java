package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

/**
 * O PESO DOS DESENHOS DOS AVIÕES (a revisão da B1 da rota nova, 28/11/2026): o que o DesenhoDoModelo guarda no jogo depois de desenhar os 48
 * aviões (os cubos e os pontos visíveis de cada tipo), medido pelo heap depois de um GC completo, com os guardados vazios e cheios. Antes da
 * revisão, o .bbmodel inteiro de cada avião ficava guardado (o JSONS: as árvores do gson, ~410 MB) até fechar o jogo; agora só o que o desenho
 * usa. Nenhuma checagem é de tempo nem de digital: só a memória.
 */
class PesoDosDesenhosTest {
	/** O teto do que os desenhos dos aviões guardam (PROPOSTA; o medido no doc 05). */
	static final double TETO_MB = 64;

	@AfterAll
	static void soltar() {
		DesenhoDoModelo.soltar();
	}

	@Test
	void osDesenhosDosAvioesGuardamSoOQueODesenhoUsa() throws IOException {
		DesenhoDoModelo.soltar();
		long vazio = usado();
		int avioes = 0;
		int cubos = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (t.aviao()) {
				cubos += DesenhoDoModelo.cubos(t).size();
				DesenhoDoModelo.pontosVisiveis(t);
				avioes++;
			}
		}
		double mb = (usado() - vazio) / 1048576.0;
		String linha = String.format(Locale.ROOT, "os desenhos dos %d aviões (%d cubos, os pontos visíveis): %.1f MB depois de um GC completo (o teto"
				+ " %.0f MB)", avioes, cubos, mb, TETO_MB);
		System.out.println("[medida] " + linha);
		assertTrue(avioes > 0 && mb < TETO_MB, linha);
	}

	/** O heap usado depois de um GC completo (o System.gc() do G1 é completo). */
	private static long usado() {
		for (int i = 0; i < 3; i++) {
			System.gc();
		}
		return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
	}
}
