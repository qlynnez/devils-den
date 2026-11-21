package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * A ORDEM DAS PASSADAS DO VEÍCULO COM O IRIS (a G0b da Alpha jogável, 20/11/2026): o grupo da fila de desenho do Iris em volta das passadas
 * de cada veículo (OrdemDasPassadas, usada pelo CarroRenderer). O Iris não está nos testes: o Grupavel daqui tem os mesmos métodos do
 * Groupable dele, e a Fila de mentira refaz a conta da ordem do Iris 1.7.6 como ela está no jar (o GraphTranslucencyRenderOrderManager: a
 * aresta só entre dois tipos pedidos em seguida DENTRO de um grupo; o Digraphs.toposort(grafo, false): a busca em profundidade nos vértices
 * na ordem em que entraram, e a lista dos terminados invertida). A mesma inversão foi rodada com as classes do próprio jar (a 09-os-carros,
 * "O desenho"); a prova no jogo são as fotos da G0b.
 */
public class OrdemDasPassadasTest {
	/** O papel do net.irisshaders.batchedentityrendering.impl.Groupable: os mesmos três métodos. */
	public interface Grupavel {
		void startGroup();

		boolean maybeStartGroup();

		void endGroup();
	}

	/** Uma fila do Iris de mentira: os pedidos de cada tipo de desenho e o grafo da ordem, como no jar. */
	public static class Fila implements Grupavel {
		final Map<String, Set<String>> arestas = new LinkedHashMap<>();
		final List<String> chamadas = new ArrayList<>();
		boolean noGrupo;
		String anterior;

		@Override
		public void startGroup() {
			if (this.noGrupo) {
				throw new IllegalStateException("Already in a group");
			}
			this.noGrupo = true;
			this.anterior = null;
		}

		@Override
		public boolean maybeStartGroup() {
			this.chamadas.add("maybeStartGroup");
			if (this.noGrupo) {
				return false;
			}
			this.noGrupo = true;
			this.anterior = null;
			return true;
		}

		@Override
		public void endGroup() {
			this.chamadas.add("endGroup");
			if (!this.noGrupo) {
				throw new IllegalStateException("Not in a group");
			}
			this.noGrupo = false;
			this.anterior = null;
		}

		/** O getBuffer: o tipo entra no grafo; dentro de um grupo, com a aresta do anterior para ele. */
		void pedir(String tipo) {
			this.arestas.computeIfAbsent(tipo, t -> new LinkedHashSet<>());
			if (this.noGrupo) {
				if (this.anterior != null && !this.anterior.equals(tipo)) {
					this.arestas.get(this.anterior).add(tipo);
				}
				this.anterior = tipo;
			}
		}

		/** A ordem do desenho no fim do quadro: a busca em profundidade, os terminados em pós-ordem, a lista invertida. */
		List<String> ordem() {
			List<String> terminados = new ArrayList<>();
			Set<String> vistos = new HashSet<>();
			for (String v : this.arestas.keySet()) {
				this.visitar(v, vistos, terminados);
			}
			List<String> ordem = new ArrayList<>(terminados);
			java.util.Collections.reverse(ordem);
			return ordem;
		}

		private void visitar(String v, Set<String> vistos, List<String> terminados) {
			if (vistos.add(v)) {
				for (String w : this.arestas.get(v)) {
					this.visitar(w, vistos, terminados);
				}
				terminados.add(v);
			}
		}
	}

	/** O BufferSourceWrapper do Iris com o shader: agrupa só se a fila de dentro agrupa. */
	public static final class Embrulho implements Grupavel {
		final Object dentro;

		Embrulho(Object dentro) {
			this.dentro = dentro;
		}

		@Override
		public void startGroup() {
			if (this.dentro instanceof Grupavel g) {
				g.startGroup();
			}
		}

		@Override
		public boolean maybeStartGroup() {
			return this.dentro instanceof Grupavel g && g.maybeStartGroup();
		}

		@Override
		public void endGroup() {
			if (this.dentro instanceof Grupavel g) {
				g.endGroup();
			}
		}
	}

	private static final Path DESENHISTA = Path.of("src/client/java/com/devilsden/carros/client/CarroRenderer.java");

	private static OrdemDasPassadas ordem() {
		return new OrdemDasPassadas(Grupavel.class.getName(), OrdemDasPassadasTest.class.getClassLoader());
	}

	/** As passadas de um veículo como o CarroRenderer: o grupo aberto, os tipos na ordem dele, o grupo fechado. */
	private static void veiculo(OrdemDasPassadas o, Fila fila, String... tipos) {
		Object aberta = o.abrir(fila, () -> fila);
		try {
			for (String t : tipos) {
				fila.pedir(t);
			}
		} finally {
			o.fechar(aberta);
		}
	}

	@Test
	void semOIrisOuComAChaveNadaMuda() {
		OrdemDasPassadas semIris = new OrdemDasPassadas("net.irisshaders.batchedentityrendering.impl.NaoExiste", OrdemDasPassadasTest.class.getClassLoader());
		OrdemDasPassadas desligada = new OrdemDasPassadas(null, OrdemDasPassadasTest.class.getClassLoader());
		Fila fila = new Fila();
		for (OrdemDasPassadas o : List.of(semIris, desligada)) {
			assertFalse(o.ativa());
			assertFalse(o.agrupa(fila));
			assertNull(o.abrir(fila, () -> fila));
			o.fechar(null);
		}
		assertTrue(fila.chamadas.isEmpty(), "sem o Iris, nenhuma chamada na fila: " + fila.chamadas);
		assertTrue(ordem().ativa(), "com a interface no caminho de classes, a ordem liga");
	}

	@Test
	void abreOGrupoDaFilaEFechaDepois() {
		OrdemDasPassadas o = ordem();
		Fila fila = new Fila();
		assertTrue(o.agrupa(fila));
		Object aberta = o.abrir(fila, () -> {
			throw new AssertionError("a fila do desenhista abriu: a principal não é pedida");
		});
		assertSame(fila, aberta);
		assertTrue(fila.noGrupo);
		o.fechar(aberta);
		assertFalse(fila.noGrupo);
		assertEquals(List.of("maybeStartGroup", "endGroup"), fila.chamadas);
	}

	@Test
	void oGrupoJaAbertoNaoEFechadoAqui() {
		// o grupo de quem chamou (uma entidade que desenhasse o bloco): o maybeStartGroup devolve falso, e o grupo dele continua aberto
		OrdemDasPassadas o = ordem();
		Fila fila = new Fila();
		fila.startGroup();
		Object aberta = o.abrir(fila, () -> fila);
		assertNull(aberta);
		o.fechar(aberta);
		assertTrue(fila.noGrupo);
		assertEquals(List.of("maybeStartGroup"), fila.chamadas);
	}

	@Test
	void naRachaduraOGrupoAbreNaFilaPrincipal() {
		// o bloco quebrando: o jogo (e o Sodium) passa uma função em volta da fila principal (não agrupa), e o BufferSourceWrapper do shader
		// em volta dela devolve falso; os pedidos chegam na principal, e é nela que o grupo abre
		OrdemDasPassadas o = ordem();
		Fila principal = new Fila();
		Object funcao = new Object();
		assertSame(principal, o.abrir(funcao, () -> principal));
		o.fechar(principal);
		assertSame(principal, o.abrir(new Embrulho(funcao), () -> principal));
		o.fechar(principal);
		assertFalse(principal.noGrupo);
		// o embrulho em volta da principal (o shader, sem a rachadura): abre nela pelo embrulho
		Embrulho embrulho = new Embrulho(principal);
		assertSame(embrulho, o.abrir(embrulho, () -> principal));
		assertTrue(principal.noGrupo);
		o.fechar(embrulho);
		assertFalse(principal.noGrupo);
	}

	@Test
	void naOrdemDoIrisAPinturaVemPrimeiro() {
		// dois veículos de tipos diferentes e um terceiro do 1º tipo com outra ferrugem, como numa rua: com o grupo, cada tipo de desenho sai
		// depois do que vinha antes dele no veículo (a pintura, a pintura 2, os detalhes, a ferrugem)
		String[] hatch = {"hatch_pintura", "hatch_detalhes_inteiro", "hatch_ferrugem_1"};
		String[] onibus = {"onibus_pintura", "onibus_pintura2", "onibus_detalhes_trincado", "onibus_ferrugem_2"};
		String[] hatch2 = {"hatch_pintura", "hatch_detalhes_inteiro", "hatch_ferrugem_3"};
		Fila comGrupo = new Fila();
		OrdemDasPassadas o = ordem();
		veiculo(o, comGrupo, hatch);
		veiculo(o, comGrupo, onibus);
		veiculo(o, comGrupo, hatch2);
		List<String> certa = comGrupo.ordem();
		for (String[] v : List.of(hatch, onibus, hatch2)) {
			for (int i = 1; i < v.length; i++) {
				assertTrue(certa.indexOf(v[i - 1]) < certa.indexOf(v[i]), v[i - 1] + " antes de " + v[i] + ": " + certa);
			}
		}
		// o defeito da G0 (sem o grupo): os tipos soltos saem na ordem INVERSA da 1ª vez no quadro, a pintura por último
		Fila semGrupo = new Fila();
		OrdemDasPassadas desligada = new OrdemDasPassadas(null, OrdemDasPassadasTest.class.getClassLoader());
		veiculo(desligada, semGrupo, hatch);
		veiculo(desligada, semGrupo, onibus);
		veiculo(desligada, semGrupo, hatch2);
		List<String> invertida = semGrupo.ordem();
		assertTrue(invertida.indexOf("hatch_pintura") > invertida.indexOf("hatch_ferrugem_1"), "sem o grupo, a pintura cobre a ferrugem: " + invertida);
		assertTrue(invertida.indexOf("onibus_pintura") > invertida.indexOf("onibus_pintura2"), "sem o grupo, a pintura cobre a pintura 2: " + invertida);
	}

	@Test
	void oErroNoGrupoDesligaEOVeiculoContinuaSendoDesenhado() {
		OrdemDasPassadas o = ordem();
		Fila quebrada = new Fila() {
			@Override
			public boolean maybeStartGroup() {
				throw new IllegalStateException("o Iris mudou");
			}
		};
		assertNull(o.abrir(quebrada, () -> quebrada));
		assertFalse(o.ativa(), "depois do erro, a ordem se desliga (o desenho de antes)");
		assertNull(o.abrir(new Fila(), () -> null));
	}

	@Test
	void oDesenhistaAgrupaTodasAsPassadas() throws IOException {
		String fonte = Files.readString(DESENHISTA, StandardCharsets.UTF_8).replace("\r\n", "\n");
		// todo pedido de fila do desenhista mora nas passadas
		int corpo = fonte.indexOf("private static void passadas(");
		assertTrue(corpo > 0, "o CarroRenderer tem as passadas");
		int fim = fonte.indexOf("\n\t}\n", corpo);
		String passadas = fonte.substring(corpo, fim);
		Matcher pedidos = Pattern.compile("getBuffer\\(").matcher(fonte);
		int total = 0;
		while (pedidos.find()) {
			total++;
			assertTrue(pedidos.start() > corpo && pedidos.start() < fim, "um getBuffer fora das passadas, na posição " + pedidos.start());
		}
		assertEquals(5, total, "a pintura, a pintura 2, os detalhes, o destroço ou o queimado, a ferrugem");
		assertTrue(passadas.contains("RenderType.entityCutoutNoCull(m.pintura)"));
		// e as passadas só são chamadas de dentro do grupo: abrir antes, fechar no finally
		Matcher desenhar = Pattern.compile(
				"private static void desenhar\\([^)]*\\) \\{\\n\\t\\tObject grupo = ORDEM\\.abrir\\(buffers, CarroRenderer::filaPrincipal\\);\\n\\t\\ttry \\{\\n"
						+ "\\t\\t\\tpassadas\\(m, be, pose, buffers, luz, overlay\\);\\n\\t\\t\\} finally \\{\\n\\t\\t\\tORDEM\\.fechar\\(grupo\\);\\n\\t\\t\\}")
				.matcher(fonte);
		assertTrue(desenhar.find(), "o desenhar abre o grupo, chama as passadas e fecha no finally");
		assertEquals(1, fonte.split("passadas\\(m, be, pose, buffers, luz, overlay\\)", -1).length - 1, "as passadas só pelo desenhar");
		assertTrue(fonte.contains("!Boolean.getBoolean(\"devilsden.semOrdemNoIris\")")
				&& fonte.contains("ORDEM_NO_IRIS ? OrdemDasPassadas.GRUPO_DO_IRIS : null"), "a chave desliga pela interface nula");
	}
}
