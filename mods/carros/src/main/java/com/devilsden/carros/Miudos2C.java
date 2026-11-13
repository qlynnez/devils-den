package com.devilsden.carros;

import java.util.SplittableRandom;

import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.world.level.block.state.BlockState;

/**
 * OS MIÚDOS DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026): os blocos pequenos que os lugares da 2C põem no chão, por último no chunk
 * (Estacionar, no passo dos miúdos: só na célula livre, com a face de cima firme embaixo; nada flutua): as MALAS NOVAS (a `mala_rigida`, AE 22:
 * a de bordo e a grande; a `bolsa_de_viagem`, AE 23), o CARRINHO DE BORDO (AE 38), o DESENCARCERADOR (EM 26), a BOLSA DE RESGATE (SA 37), a
 * mala de hoje e o CONE das Ruínas (os cones do resgate e do atendimento de solo). Conta pura: a coisa, a forma, a cor e o rumo.
 * <p>
 * AS MALAS NOVAS são um desenho compartilhado (a lista §4): a 2A (a fila do último voo, a restituição esquecida) e a 3I as emprestam pelo
 * BlocosCarros, como a decoração empresta a mala de hoje. A mistura das famílias (proposta do agente, a ficha AE 22 e 23): das malas novas, a
 * rígida em metade (a de bordo e a grande meio a meio), a bolsa de viagem em 30%, a mala de hoje no resto.
 */
public final class Miudos2C {
	/** O sal das malas novas (a troca da mala de hoje nos destroços e na carga: Destrocos2C). */
	public static final long SAL_DAS_MALAS = 0xCA77_006BL;

	/** O que o miúdo é. */
	public enum Coisa {
		MALA_DE_BORDO, MALA_GRANDE, BOLSA_DE_VIAGEM, CARRINHO_DE_BORDO, DESENCARCERADOR, BOLSA_DE_RESGATE, MALA, CONE,
		/** Os da frente 3C (31/10/2026; lab/gera_miudos_3c.py): as cédulas (a nota de dinheiro), o malote, o luminoso de táxi caído, a peça de bicicleta. */
		CEDULAS, MALOTE, LUMINOSO_DE_TAXI, PECA_DE_BICICLETA,
		/** Os da frente 4C (05/11/2026; lab/gera_miudos_4c.py): a caixa de isopor, o calço de roda, o rolo de mangueira, o cilindro de ar. */
		CAIXA_DE_ISOPOR, CALCO_DE_RODA, ROLO_DE_MANGUEIRA, CILINDRO_DE_AR,
		/** A 2ª parte da 4C (10/11/2026): o TAMBOR das Ruínas (o bloco delas, sem forma nem cor), debaixo do carro de treino. No fim: a decoração
		 * guarda o miúdo pelo ordinal (Mobiliar), e os de antes não andam. */
		TAMBOR,
		/** A 2ª parte da 4C (10/11/2026): a MESA DOBRÁVEL e a CADEIRA DE PLÁSTICO das Ruínas (os blocos delas), no atendimento de solo largado. */
		MESA_DOBRAVEL, CADEIRA_DE_PLASTICO,
		/** A 2ª parte da 4C (12/11/2026): o CARRINHO DE BORDO MEIO ENTERRADO na areia dos destroços (CarrinhoEnterrado; o bloco do BlocosCarros). */
		CARRINHO_ENTERRADO,
		/**
		 * A 2ª parte da 4C, a seção F (13/11/2026; MalasDa4C2, lab/gera_miudos_4c2.py): a MALA RÍGIDA RACHADA (a de bordo e a grande: as cores e
		 * as medidas da de hoje; de pé, deitada, estourada) e o ESTOJO DE VIOLÃO (fechado, aberto vazio, aberto com o violão), trocas no lugar das
		 * malas novas da 2C. No fim: a decoração guarda o miúdo pelo ordinal (Mobiliar), e os de antes não andam.
		 */
		MALA_DE_BORDO_RACHADA, MALA_GRANDE_RACHADA, ESTOJO_DE_VIOLAO
	}

	/** Um miúdo numa célula (a célula de cima do chão): a coisa, a forma (0 a 2), a cor (0 a 3) e o rumo (0 norte a 3 oeste). */
	public record Miudo(int x, int y, int z, Coisa coisa, int forma, int cor, int rumo) {
	}

	private Miudos2C() {
	}

	/**
	 * UMA MALA NOVA sorteada (a família, a forma e a cor), pelo sorteio 'r': a rígida de bordo (25%: de pé com o puxador erguido 35%, de pé 35%,
	 * deitada 30%; a preta 45%, o grafite 25%, o marinho 22%, a vermelha 8%), a rígida grande (25%: de pé 40%, deitada 40%, aberta como concha
	 * 20%; a preta 45%, a prata 25%, a embrulhada no filme verde 22%, a rosa 8%), a bolsa de viagem (30%: cheia 45%, murcha 35%, aberta 20%; a
	 * preta 30%, a marinho 25%, a esportiva 20%, a sacola xadrez 25%) e a mala de hoje (20%: deitada, de pé ou aberta; as 4 cores).
	 */
	public static Miudo mala(int x, int y, int z, int rumo, SplittableRandom r) {
		double u = r.nextDouble();
		double f = r.nextDouble();
		double c = r.nextDouble();
		if (u < 0.25) {
			return new Miudo(x, y, z, Coisa.MALA_DE_BORDO, f < 0.35 ? 0 : f < 0.7 ? 1 : 2, c < 0.45 ? 0 : c < 0.7 ? 1 : c < 0.92 ? 2 : 3, rumo);
		}
		if (u < 0.5) {
			return new Miudo(x, y, z, Coisa.MALA_GRANDE, f < 0.4 ? 0 : f < 0.8 ? 1 : 2, c < 0.45 ? 0 : c < 0.7 ? 1 : c < 0.92 ? 2 : 3, rumo);
		}
		if (u < 0.8) {
			return new Miudo(x, y, z, Coisa.BOLSA_DE_VIAGEM, f < 0.45 ? 0 : f < 0.8 ? 1 : 2, c < 0.3 ? 0 : c < 0.55 ? 1 : c < 0.75 ? 2 : 3, rumo);
		}
		return new Miudo(x, y, z, Coisa.MALA, (int) (f * 3), (int) (c * 4), rumo);
	}

	/** A mala nova da célula (x, y, z): o sorteio pela posição e pela semente de quem a põe (o mesmo em qualquer chunk). */
	public static Miudo mala(int x, int y, int z, int rumo, long semente) {
		long k = Povoados.mistura(semente ^ SAL_DAS_MALAS ^ (((long) x * 0x9E3779B97F4A7C15L) + ((long) z * 0xC2B2AE3D27D4EB4FL) + y));
		return mala(x, y, z, rumo, new SplittableRandom(k));
	}

	/** O estado do bloco do miúdo. */
	public static BlockState estado(Miudo m) {
		BlocoMiudo b = switch (m.coisa()) {
			case MALA_DE_BORDO -> BlocosCarros.MALA_DE_BORDO;
			case MALA_GRANDE -> BlocosCarros.MALA_GRANDE;
			case BOLSA_DE_VIAGEM -> BlocosCarros.BOLSA_DE_VIAGEM;
			case CARRINHO_DE_BORDO -> BlocosCarros.CARRINHO_DE_BORDO;
			case DESENCARCERADOR -> BlocosCarros.DESENCARCERADOR;
			case BOLSA_DE_RESGATE -> BlocosCarros.BOLSA_DE_RESGATE;
			case MALA -> BlocosCarros.MALA;
			case CEDULAS -> BlocosCarros.CEDULAS;
			case MALOTE -> BlocosCarros.MALOTE;
			case LUMINOSO_DE_TAXI -> BlocosCarros.LUMINOSO_DE_TAXI;
			case PECA_DE_BICICLETA -> BlocosCarros.PECA_DE_BICICLETA;
			case CAIXA_DE_ISOPOR -> BlocosCarros.CAIXA_DE_ISOPOR;
			case CALCO_DE_RODA -> BlocosCarros.CALCO_DE_RODA;
			case ROLO_DE_MANGUEIRA -> BlocosCarros.ROLO_DE_MANGUEIRA;
			case CILINDRO_DE_AR -> BlocosCarros.CILINDRO_DE_AR;
			case CARRINHO_ENTERRADO -> BlocosCarros.CARRINHO_ENTERRADO;
			case MALA_DE_BORDO_RACHADA -> BlocosCarros.MALA_DE_BORDO_RACHADA;
			case MALA_GRANDE_RACHADA -> BlocosCarros.MALA_GRANDE_RACHADA;
			case ESTOJO_DE_VIOLAO -> BlocosCarros.ESTOJO_DE_VIOLAO;
			case CONE, TAMBOR, MESA_DOBRAVEL, CADEIRA_DE_PLASTICO -> null;
		};
		if (m.coisa() == Coisa.TAMBOR) {
			return com.devilsden.ruinas.BlocosRuinas.TAMBOR.defaultBlockState();
		}
		if (m.coisa() == Coisa.MESA_DOBRAVEL || m.coisa() == Coisa.CADEIRA_DE_PLASTICO) {
			// os blocos das Ruínas pela FACING (o rumo, como no BlocoMiudo) e a FORMA (a mesa: 0 de pé, 2 tombada de lado; a cadeira: 0 de pé, 1
			// tombada de costas); a VARIANTE da cadeira é a cor (0 a branca encardida, 1 a verde)
			net.minecraft.core.Direction d = switch (m.rumo() & 3) {
				case 1 -> net.minecraft.core.Direction.EAST;
				case 2 -> net.minecraft.core.Direction.SOUTH;
				case 3 -> net.minecraft.core.Direction.WEST;
				default -> net.minecraft.core.Direction.NORTH;
			};
			if (m.coisa() == Coisa.MESA_DOBRAVEL) {
				return com.devilsden.ruinas.BlocosMilitares.MESA_DOBRAVEL.defaultBlockState().setValue(com.devilsden.ruinas.bloco.Letreiro.FACING, d)
						.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, m.forma() == 2 ? 2 : 0);
			}
			return com.devilsden.ruinas.BlocosDaIndustria.CADEIRA_DE_PLASTICO.defaultBlockState().setValue(com.devilsden.ruinas.bloco.Letreiro.FACING, d)
					.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, m.forma() == 1 ? 1 : 0)
					.setValue(com.devilsden.ruinas.bloco.PecaComVariante.VARIANTE, m.cor() & 1);
		}
		return b == null ? BlocosDaPolicia.CONE.defaultBlockState() : b.estado(m.forma(), m.cor(), m.rumo());
	}
}
