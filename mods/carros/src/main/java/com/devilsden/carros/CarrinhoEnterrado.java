package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O CARRINHO DE BORDO MEIO ENTERRADO NA AREIA (a 2ª parte da frente 4C, 12/11/2026; o corte da 2C: a lista §3.5, `carrinho_de_bordo`, AE 38,
 * "meio enterrado na areia"). O carrinho de hoje nasce da chapa retorcida dos destroços (o Destrocos2C.trocar: as cenas dos aeroportos, as
 * quedas no ermo e na metrópole), na célula de cima do chão, no passo dos miúdos do Estacionar. Daqui, em ENTERRADO dos carrinhos que ficam em
 * CHÃO DE AREIA, ele vira o BlocosCarros.CARRINHO_ENTERRADO, na mesma célula, com a mesma cor e o mesmo rumo: o de pé (o fechado e o aberto de
 * hoje) afunda reto ou inclinado, meio a meio; o tombado afunda deitado. O modelo desce para dentro do bloco de baixo (o pedaço enterrado fica
 * na areia) e tem o montinho da areia empurrada em volta (lab/gera_miudos_4c2.py): nada flutua, e nada passa da célula dele em x e z (o destroço
 * do lado não é atravessado).
 * <p>
 * O QUE DIZ QUE O CHÃO É DE AREIA é o MUNDO: o bloco de baixo da célula, lido na hora de pôr (a tag minecraft:sand; no Devils Den, a areia
 * queimada do deserto queimado, que o mod Terra põe na tag: o chão da queda é o que já era o do lugar, ChaoDaQueda). A conta não sabe o bioma
 * (o plano da queda vale nas duas hipóteses de chão); por isso o sorteio é só a chance (pela posição do carrinho e o SAL), e a areia se confere
 * no mundo: a frequência no mundo é a ENTERRADO vezes a parte dos carrinhos em chão de areia. Fora da RegraDa4C2, o carrinho de hoje.
 */
public final class CarrinhoEnterrado {
	public static final long SAL = 0xCA77_0096L;
	/** Os carrinhos em chão de areia que ficam meio enterrados (proposta do agente: a areia fofa engole metade). */
	static final double ENTERRADO = 0.5;
	/** O de pé que afunda inclinado, em vez de reto. */
	static final double INCLINADO = 0.5;

	private CarrinhoEnterrado() {
	}

	/**
	 * O carrinho de bordo 'carrinho' (o do Destrocos2C) meio enterrado, se a areia o engole (ENTERRADO deles, pela posição); null: fica o de hoje
	 * (e fora da RegraDa4C2, sempre).
	 */
	public static Miudos2C.Miudo enterrado(Miudos2C.Miudo carrinho) {
		if (carrinho == null || carrinho.coisa() != Miudos2C.Coisa.CARRINHO_DE_BORDO || !RegraDa4C2.ativa()) {
			return null;
		}
		SplittableRandom r = new SplittableRandom(Povoados.mistura(SAL ^ ((long) carrinho.x() * 0x9E3779B97F4A7C15L) ^ ((long) carrinho.z() * 0xC2B2AE3D27D4EB4FL)
				^ carrinho.y() * 0x165667B19E3779F9L));
		if (r.nextDouble() >= ENTERRADO) {
			return null;
		}
		// o de pé (o fechado e o aberto) afunda reto ou inclinado; o tombado, deitado
		int forma = carrinho.forma() == 2 ? 2 : r.nextDouble() < INCLINADO ? 1 : 0;
		return new Miudos2C.Miudo(carrinho.x(), carrinho.y(), carrinho.z(), Miudos2C.Coisa.CARRINHO_ENTERRADO, forma, carrinho.cor(), carrinho.rumo());
	}

	/**
	 * O gancho do passo dos miúdos do Estacionar: o miúdo que o Destrocos2C deu para a chapa ('novo', ou null) e o bloco de baixo da célula; o
	 * carrinho em chão de areia (a tag minecraft:sand) vira o meio enterrado em ENTERRADO deles. Fora da RegraDa4C2, ou sem areia, o mesmo 'novo'.
	 */
	public static Miudos2C.Miudo naAreia(Miudos2C.Miudo novo, BlockState baixo) {
		if (novo == null || novo.coisa() != Miudos2C.Coisa.CARRINHO_DE_BORDO || !RegraDa4C2.ativa() || !baixo.is(BlockTags.SAND)) {
			return novo;
		}
		Miudos2C.Miudo e = enterrado(novo);
		return e != null ? e : novo;
	}

	/** Os carrinhos de bordo dos destroços de uma queda (as chapas que o Destrocos2C troca), na conta: o mundo põe cada um na célula dele. */
	public static List<Miudos2C.Miudo> carrinhosDaQueda(Queda q, Rodovias r) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		for (Avioes.Miudo m : Quedas.daQueda(q, r).avioes().miudos()) {
			Miudos2C.Miudo n = Destrocos2C.trocar(m);
			if (n != null && n.coisa() == Miudos2C.Coisa.CARRINHO_DE_BORDO) {
				l.add(n);
			}
		}
		return l;
	}

	/**
	 * Os carrinhos das quedas que encostam no retângulo que ficam meio enterrados SE o chão for de areia (a busca do /dd: a areia é do mundo, e a
	 * foto confere), cada um com o de hoje (o par: {o de hoje, o enterrado}).
	 */
	public static List<Miudos2C.Miudo[]> dasQuedasPerto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Miudos2C.Miudo[]> l = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return l;
		}
		for (Queda q : r.quedas().perto(x0, z0, x1, z1, 0)) {
			for (Miudos2C.Miudo c : carrinhosDaQueda(q, r)) {
				Miudos2C.Miudo e = enterrado(c);
				if (e != null && c.x() >= x0 && c.x() <= x1 && c.z() >= z0 && c.z() <= z1) {
					l.add(new Miudos2C.Miudo[] {c, e});
				}
			}
		}
		return l;
	}
}
