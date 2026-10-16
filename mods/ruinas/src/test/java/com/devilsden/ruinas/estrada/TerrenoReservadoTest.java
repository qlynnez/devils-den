package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O TERRENO RESERVADO (11/10/2026, a primeira rodada no jogo da queda na metrópole: o TerrenoReservado da Terra, a reserva das Ruínas,
 * Rodovias.chaoDeMetropoleEncosta). A cratera e o espinho do leito seco passam até 13 e 14 blocos para os chunks vizinhos; o vizinho já
 * pronto (a cidade aplainada, o núcleo da queda, os prédios) ficava com o escombro voando no chão de antes da terraplenagem, conforme a
 * ordem dos chunks. Cada teste com a prova pela produção:
 * 1. a reserva é o chão aplainado inteiro de toda metrópole (o círculo mais PlantaDaMetropole.FORA_DO_CHAO: toda coluna que a
 *    Terraplenagem pode mudar) e nada além dele; a prova: a reserva só do círculo (a folga 0) deixa de fora colunas que a terraplenagem
 *    muda;
 * 2. a cratera e o espinho perguntam à reserva com o alcance inteiro antes do primeiro bloco (o fonte da Terra: as features só o jogo
 *    roda); a prova: o fonte sem a pergunta, ou com o retângulo menor, reprova.
 */
class TerrenoReservadoTest {
	static final double[] PESOS = {25, 25, 25, 25};

	/** O mundo de mentira dos testes das quedas (o chão de relevo calibrado pelo jogo). */
	static Rodovias mundo() {
		Povoados p = new Povoados(Povoados.mistura(22L ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
		return new Rodovias(p, RelevoDeMentira::chao, Ferrovias.SEM_VULCOES, (x, z) -> PESOS, false);
	}

	/** As metrópoles das células de (de, de) a (ate, ate). */
	static List<Povoado> metropoles(Povoados p, int de, int ate) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = de; cx <= ate; cx++) {
			for (int cz = de; cz <= ate; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	// ======================================================================================================== 1. a reserva
	@Test
	void aReservaEOChaoAplainadoInteiro() {
		Rodovias r = mundo();
		List<Povoado> ms = metropoles(r.povoados(), -2, 2);
		assertTrue(ms.size() >= 5, "poucas metrópoles: " + ms.size());
		int dentro = 0;
		int fora = 0;
		int mudadas = 0;
		int mudadasForaDoCirculo = 0;
		long nanos = 0;
		int perguntas = 0;
		for (Povoado m : ms) {
			PlantaDaMetropole planta = r.plantaDaMetropole(m);
			for (int k = 0; k < 64; k++) {
				double ang = 2 * Math.PI * k / 64;
				// as distâncias do centro: o meio, o chão aplainado inteiro, a borda, a volta ao natural, o fim da reserva e longe
				for (double d : new double[] {0, m.raio() - PlantaDaMetropole.BORDA_DO_CHAO, m.raio(), m.raio() + 8, m.raio() + PlantaDaMetropole.FORA_DO_CHAO - 1,
						m.raio() + PlantaDaMetropole.FORA_DO_CHAO + 4, m.raio() + 60}) {
					int x = (int) Math.floor(m.x() + d * Math.cos(ang));
					int z = (int) Math.floor(m.z() + d * Math.sin(ang));
					// a distância da terraplenagem (o meio da coluna: PlantaDaMetropole.chaoAplainado)
					double dc = m.distancia(x + 0.5, z + 0.5);
					long t0 = System.nanoTime();
					boolean reservada = r.chaoDeMetropoleEncosta(x, z, x, z);
					nanos += System.nanoTime() - t0;
					perguntas++;
					boolean perto = dc <= m.raio() + PlantaDaMetropole.FORA_DO_CHAO;
					// o chão que a terraplenagem pode mudar (o natural de mentira, longe do alvo): a coluna tem de estar reservada
					int natural = planta.chaoDaPlanta(x, z) + 40;
					boolean muda = planta.chaoAplainado(x, z, natural) != natural;
					if (muda) {
						mudadas++;
						assertTrue(reservada, "a coluna (" + x + ", " + z + ") que a terraplenagem muda fora da reserva");
						mudadasForaDoCirculo += r.metropolesPerto(x, z, x, z, 0).isEmpty() ? 1 : 0;
					}
					if (perto) {
						dentro++;
						assertTrue(reservada, "a coluna (" + x + ", " + z + ") a " + dc + " do centro, raio " + m.raio() + ", fora da reserva");
					} else if (d > m.raio() + PlantaDaMetropole.FORA_DO_CHAO + 3) {
						fora++;
						boolean outra = false;
						for (Povoado o : ms) {
							outra |= o != m && o.distancia(x + 0.5, z + 0.5) <= o.raio() + PlantaDaMetropole.FORA_DO_CHAO + 3;
						}
						if (!outra) {
							assertFalse(reservada, "a coluna (" + x + ", " + z + ") longe de toda metrópole reservada");
						}
					}
				}
			}
		}
		// o retângulo inteiro de uma cratera de fora que encosta no chão aplainado (a borda dela a 1 bloco dele) fica reservado
		Povoado m = ms.get(0);
		int cx = m.x() + m.raio() + PlantaDaMetropole.FORA_DO_CHAO + 13;
		assertTrue(r.chaoDeMetropoleEncosta(cx - 13, m.z() - 13, cx + 13, m.z() + 13), "a cratera de fora que encosta no chão aplainado");
		assertFalse(r.chaoDeMetropoleEncosta(cx - 13 + 4, m.z() - 13, cx + 13 + 4, m.z() + 13), "a cratera a 4 blocos dele");
		System.out.printf(Locale.ROOT, "[medida] o terreno reservado: %d metrópoles, %d colunas a até o raio + %d (todas reservadas), %d longe (nenhuma); "
				+ "%d colunas que a terraplenagem muda, %d delas fora do círculo (a prova: a reserva só do círculo as perde); %.4f ms por pergunta%n",
				ms.size(), dentro, PlantaDaMetropole.FORA_DO_CHAO, fora, mudadas, mudadasForaDoCirculo, nanos / 1e6 / perguntas);
		assertTrue(mudadas > 100 && fora > 100, "a amostra não pegou o chão aplainado e o longe");
		// a prova: a reserva só do círculo (a folga 0) deixa de fora colunas que a terraplenagem muda (a volta ao natural, até FORA_DO_CHAO)
		assertTrue(mudadasForaDoCirculo > 0, "a prova da reserva não pega: nenhuma coluna mudada fora do círculo");
	}

	// =========================================================================================== 2. as cicatrizes perguntam
	/**
	 * A guarda do fonte de uma cicatriz da Terra: o place pergunta ao TerrenoReservado.reservado ANTES do primeiro bloco (o setBlock e a
	 * chamada que escreve, 'escreve'), com o retângulo do alcance inteiro em volta da origem ('menos' e 'mais': o texto depois do getX() e
	 * do getZ() da origem), e sai sem nada quando reservado. As violações (vazio: nenhuma).
	 */
	static List<String> guarda(String fonte, String origem, String menos, String mais, String escreve) {
		List<String> erros = new ArrayList<>();
		int place = fonte.indexOf("public boolean place(");
		if (place < 0) {
			erros.add("o place não foi achado");
			return erros;
		}
		int pergunta = fonte.indexOf("TerrenoReservado.reservado(", place);
		if (pergunta < 0) {
			erros.add("o place não pergunta à reserva");
			return erros;
		}
		for (String w : new String[] {".setBlock(", escreve}) {
			int bloco = fonte.indexOf(w, place);
			if (bloco >= 0 && bloco < pergunta) {
				erros.add("o place escreve (" + w + ") antes de perguntar à reserva");
			}
		}
		String args = fonte.substring(pergunta, fonte.indexOf(")) {", pergunta));
		for (String a : new String[] {".getX() " + menos, ".getZ() " + menos, ".getX() " + mais, ".getZ() " + mais}) {
			if (!args.contains(origem + a)) {
				erros.add("o retângulo da pergunta não é o alcance inteiro (falta " + origem + a + "): " + args);
			}
		}
		int retorno = fonte.indexOf("return false;", pergunta);
		if (retorno < 0 || retorno > fonte.indexOf("}", pergunta)) {
			erros.add("a cicatriz reservada não sai antes do resto");
		}
		return erros;
	}

	@Test
	void asCicatrizesPerguntamAntesDeEscrever() throws IOException {
		Path terra = Path.of("..", "terra", "src", "main", "java", "com", "devilsden", "terra");
		String cratera = Files.readString(terra.resolve("Cratera.java"), StandardCharsets.UTF_8);
		String espinho = Files.readString(terra.resolve("EspinhoDeRocha.java"), StandardCharsets.UTF_8);
		List<String> erros = new ArrayList<>(guarda(cratera, "centro", "- raio - 4", "+ raio + 4", ".setBlock("));
		erros.addAll(guarda(espinho, "origem", "- ALCANCE", "+ ALCANCE", "this.placa("));
		System.out.printf(Locale.ROOT, "[medida] as cicatrizes perguntam à reserva: %d violações%n", erros.size());
		assertEquals(List.of(), erros);
		// as provas: a cratera sem a pergunta (a de antes) e com o retângulo só da tigela (sem a borda e os pedaços em volta, até raio + 4);
		// o espinho que pergunta depois das placas
		String semPergunta = cratera.replace("TerrenoReservado.reservado(", "Boolean.valueOf(");
		String soATigela = cratera.replace("centro.getX() - raio - 4, centro.getZ() - raio - 4, centro.getX() + raio + 4, centro.getZ() + raio + 4",
				"centro.getX() - raio, centro.getZ() - raio, centro.getX() + raio, centro.getZ() + raio");
		assertTrue(!soATigela.equals(cratera), "a prova da tigela não acha o retângulo");
		int i = espinho.indexOf("		// o grupo inteiro longe do terreno reservado");
		int j = espinho.indexOf("		// Todas as placas do grupo");
		int k = espinho.indexOf("		return true;", j);
		assertTrue(i > 0 && j > i && k > j, "a prova do espinho não acha os trechos");
		String depois = espinho.substring(0, i) + espinho.substring(j, k) + espinho.substring(i, j) + espinho.substring(k);
		assertFalse(guarda(semPergunta, "centro", "- raio - 4", "+ raio + 4", ".setBlock(").isEmpty(), "a prova: a cratera sem a pergunta passou");
		assertFalse(guarda(soATigela, "centro", "- raio - 4", "+ raio + 4", ".setBlock(").isEmpty(), "a prova: a cratera com o retângulo da tigela passou");
		assertFalse(guarda(depois, "origem", "- ALCANCE", "+ ALCANCE", "this.placa(").isEmpty(), "a prova: o espinho que pergunta depois das placas passou");
	}
}
