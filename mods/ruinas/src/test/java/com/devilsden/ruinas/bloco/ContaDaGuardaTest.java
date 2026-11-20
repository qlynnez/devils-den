package com.devilsden.ruinas.bloco;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import net.minecraft.world.phys.AABB;

/**
 * A guarda do quadro (a G0 da Alpha, 20/11/2026): a conta pura, quadro a quadro, como o jogo a chama. Sem shader, o quadro é o START e
 * uma passada (o AFTER_SETUP do setupRender principal); com a sombra do Iris, o START, a passada da sombra (o setupRender que o Iris chama
 * com o frustum da sombra, antes do principal) e a passada principal. Os "BEs" são objetos quaisquer (a guarda os compara pela
 * identidade) e o campo de visão é um predicado sobre a caixa: nenhum registro do jogo é tocado.
 */
class ContaDaGuardaTest {
	private static final AABB PERTO = new AABB(0, 64, 0, 3, 67, 3);
	private static final AABB LONGE = new AABB(500, 64, 500, 503, 67, 503);
	/** O campo de visão da imagem: só o que está perto da câmera. */
	private static final Predicate<AABB> IMAGEM = caixa -> caixa.minX < 100;
	/** O campo de visão da sombra: o que está longe também (a sombra cai na imagem de coisas fora da tela). */
	private static final Predicate<AABB> SOMBRA = caixa -> true;

	@Test
	void semShaderUmaVezPorQuadro() {
		ContaDaGuarda conta = new ContaDaGuarda();
		Object cancela = new Object();
		for (int quadro = 0; quadro < 3; quadro++) {
			conta.comecarQuadro();
			conta.comecarPassada(IMAGEM);
			assertTrue(conta.desenhar(cancela, PERTO), "o 1º pedido do quadro " + quadro);
			// o mesmo BE pela 2ª lista do jogo (a global) no mesmo quadro: negado
			assertFalse(conta.desenhar(cancela, PERTO), "o 2º pedido do quadro " + quadro);
		}
	}

	@Test
	void oCampoDeVisaoDaPassadaDecide() {
		ContaDaGuarda conta = new ContaDaGuarda();
		conta.comecarQuadro();
		conta.comecarPassada(IMAGEM);
		assertTrue(conta.desenhar(new Object(), PERTO));
		assertFalse(conta.desenhar(new Object(), LONGE), "fora do campo de visão da imagem");
		// sem campo de visão (o frustum nulo), tudo à vista
		conta.comecarPassada(null);
		assertTrue(conta.desenhar(new Object(), LONGE));
	}

	@Test
	void comASombraDoIrisOBeVaiNasDuasPassadas() {
		ContaDaGuarda conta = new ContaDaGuarda();
		Object cancela = new Object();
		Object fios = new Object();
		Object aviaoLonge = new Object();
		for (int quadro = 0; quadro < 3; quadro++) {
			conta.comecarQuadro();
			// a sombra: o setupRender que o Iris chama antes do principal, e os BEs desenhados nela
			conta.comecarPassada(SOMBRA);
			assertTrue(conta.desenhar(cancela, PERTO), "a cancela na sombra, quadro " + quadro);
			assertTrue(conta.desenhar(fios, PERTO), "os fios na sombra, quadro " + quadro);
			assertTrue(conta.desenhar(aviaoLonge, LONGE), "o avião fora da tela faz sombra, quadro " + quadro);
			assertFalse(conta.desenhar(cancela, PERTO), "a cancela duas vezes na mesma sombra, quadro " + quadro);
			// a imagem: o setupRender principal abre outra passada
			conta.comecarPassada(IMAGEM);
			assertTrue(conta.desenhar(cancela, PERTO), "a cancela na imagem depois da sombra (o defeito de antes da G0), quadro " + quadro);
			assertTrue(conta.desenhar(fios, PERTO), "os fios na imagem depois da sombra, quadro " + quadro);
			assertFalse(conta.desenhar(aviaoLonge, LONGE), "o avião fora do campo de visão da imagem, quadro " + quadro);
			assertFalse(conta.desenhar(cancela, PERTO), "a cancela duas vezes na mesma imagem, quadro " + quadro);
		}
	}

	@Test
	void antesDaPassadaTudoAVistaUmaVez() {
		ContaDaGuarda conta = new ContaDaGuarda();
		Object be = new Object();
		conta.comecarQuadro();
		conta.comecarPassada(IMAGEM);
		assertFalse(conta.desenhar(be, LONGE));
		// o quadro seguinte, antes de qualquer setupRender: o campo de visão do quadro de antes não vale mais
		conta.comecarQuadro();
		assertTrue(conta.desenhar(be, LONGE));
		assertFalse(conta.desenhar(be, LONGE));
	}

	/** O cliente da guarda (no conjunto client, que os testes não carregam: o teste lê o código, como o LuzDaViaTest). */
	private static final Path CLIENTE = Path.of("src/client/java/com/devilsden/ruinas/client/GuardaDoQuadro.java");

	/**
	 * O cliente liga o START ao começo do quadro e o AFTER_SETUP a uma passada nova (o conserto da G0): se o AFTER_SETUP voltar a só guardar
	 * o frustum, a sombra do Iris volta a apagar da imagem a cancela, os fios e os aviões.
	 */
	@Test
	void oClienteAbreUmaPassadaEmCadaSetupRender() throws IOException {
		String fonte = Files.readString(CLIENTE, StandardCharsets.UTF_8).replace("\r\n", "\n");
		assertTrue(Pattern.compile("WorldRenderEvents\\.START\\.register\\([^;]*\\.comecarQuadro\\(\\)").matcher(fonte).find(),
				"o START não começa o quadro em " + CLIENTE);
		assertTrue(Pattern.compile("WorldRenderEvents\\.AFTER_SETUP\\.register\\([^;]*;[^;]*\\.comecarPassada\\(", Pattern.DOTALL).matcher(fonte).find(),
				"o AFTER_SETUP não abre uma passada nova em " + CLIENTE);
	}
}
