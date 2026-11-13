package com.devilsden.carros;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * A MEMÓRIA DOS TESTES DO CARROS (a autoauditoria final da decoração parte 3, 13/11/2026, o item B.8): o executor dos testes é um só para
 * as classes (o forkEvery de 40 o renova), e o Carros guarda contas de mundo em mapas estáticos pela semente (a frota da cidade, os
 * bairros, as cenas das frentes, os planos dos aviões, das quedas e das pistas de terra), que seguram as plantas e os volumes do mundo da
 * classe que os encheu. Muitas classes não soltam (o DevilsDenCarros.esquecerOMundo) e os planos dos aviões, das quedas e das pistas de
 * terra ninguém solta. Esta extensão (registrada sozinha: o junit-platform.properties e o META-INF/services dos testes) solta tudo depois de
 * cada classe: nenhum teste muda (as contas são puras: a próxima classe refaz o que precisa).
 */
public class EsquecerDepoisDaClasse implements AfterAllCallback {
	@Override
	public void afterAll(ExtensionContext contexto) {
		DevilsDenCarros.esquecerOMundo();
		Avioes.esquecer();
		Quedas.esquecer();
		NasPistasDeTerra.esquecer();
	}
}
