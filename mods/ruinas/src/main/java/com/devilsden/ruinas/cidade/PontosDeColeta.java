package com.devilsden.ruinas.cidade;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * OS PONTOS DE COLETA DO LIXO (a atualização de variação, a frente 1L; o esboço do commit de reserva, 16/10/2026: compila e não faz nada):
 * as lixeiras de metal na frente das casas e as caçambas verdes do comércio, o plano pela conta (o mesmo em qualquer ordem dos chunks). A
 * 1L o preenche; os blocos são do BlocosDaColeta, e quem os põe no chunk é o ColetaNoChunk. Chamam (o contrato do plano da variação, §8.1):
 * o NaColeta e o filtro da coleta do Estacionar (mod Carros, frente 1V), o LixoNasRuas (mod Decoração, 1L) e o dev (IrNaColeta). A dona
 * pode acrescentar à API; trocar, só com o integrador.
 * <p>
 * Os sorteios: a semente com SAL_COLETA, nos canais 1900 a 1919 (reservados no plano §9.4: nenhum é de outra conta).
 * Por enquanto, nenhum ponto: o perto devolve a lista vazia.
 */
public final class PontosDeColeta {
	/** O sal das contas da coleta (plano §9.4); os canais 1900 a 1919. */
	public static final long SAL_COLETA = 0xC01E_7A5A_1001_1900L;

	/** A lixeira de casa ou a caçamba do comércio. */
	public enum Tipo {
		LIXEIRA, CACAMBA
	}

	/**
	 * Um ponto de coleta: o bloco (x, z), o y (o topo da calçada ou da pista pela conta), o tipo, o modelo, o estado, o rumo e se fica na
	 * pista (a caçamba encostada no meio-fio ou rolada no meio da rua).
	 */
	public record Ponto(int x, int z, int y, Tipo tipo, int modelo, int estado, int rumo, boolean naPista) {
	}

	private PontosDeColeta() {
	}

	/** Os pontos de coleta cujo bloco cai no retângulo (y: o topo da calçada ou da pista pela conta). Por enquanto, nenhum. */
	public static List<Ponto> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		return List.of();
	}
}
