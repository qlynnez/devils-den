package com.devilsden.ruinas.energia;

/**
 * AS LINHAS DE ALTA TENSÃO (a atualização de variação, a frente 1E; o esboço do commit de reserva, 16/10/2026: compila e não faz nada): a
 * linha ao longo da rodovia entre duas cidades com subestação, de um lado só, terminando nas subestações da franja (o plano da variação,
 * §5.4 D), pela conta pura.
 * <p>
 * Os sorteios: a semente com SAL_LINHA, nos canais 1980 a 1999 (reservados no plano §9.4: nenhum é de outra conta).
 */
public final class LinhasDeTransmissao {
	/** O sal das contas das linhas de alta tensão (plano §9.4); os canais 1980 a 1999. */
	public static final long SAL_LINHA = 0x11A4_DE7A_A5A0_1980L;
}
