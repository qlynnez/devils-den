package com.devilsden.ruinas.residuos;

/**
 * OS ATERROS SANITÁRIOS (a atualização de variação, a frente 1L; o esboço do commit de reserva, 16/10/2026: compila e não faz nada): o
 * sítio de cada aterro pela conta pura, regional, só nas metrópoles (o plano da variação, §5.3 F). "Aterro" sozinho é o aterro da estrada:
 * este é sempre o aterro sanitário.
 * <p>
 * Os sorteios (este e a PlantaDoAterroSanitario): a semente com SAL_ATERRO_SANITARIO, nos canais 1920 a 1934 (o sítio) e 1935 a 1959 (o
 * desenho e os ruídos), reservados no plano §9.4: nenhum é de outra conta.
 */
public final class AterrosSanitarios {
	/** O sal das contas do aterro sanitário (plano §9.4): os canais 1920 a 1934 o sítio, 1935 a 1959 o desenho e os ruídos. */
	public static final long SAL_ATERRO_SANITARIO = 0xA7E2_205A_417A_1920L;
}
