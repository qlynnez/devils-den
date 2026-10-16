package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O LIXO NAS RUAS (a 2ª leva da decoração, 15/10/2026; o pedido do dono de 08/10/2026: "além de lixo nas ruas e outros elementos"), sem o
 * jogo: em cada coluna de CALÇADA das ruas das cidades (a rua da vila e a avenida da metrópole; nunca a pista, o canteiro, a rodovia nem a
 * ferrovia: a mesma regra da Estrada, o Leito.faixa), com a chance CHANCE, um monte de lixo: os sacos, o lixo espalhado, o entulho, o pneu
 * solto, a caixa de papelão, a papelada. Tudo sai da posição (o sorteio pelo x e pelo z, com o sal do lixo): o chunk gerado antes ou depois
 * dá o mesmo. O Mobiliar põe no mundo onde o mundo tem ar e não há veículo; desde a 3ª leva (16/10/2026), também na calçada de laje de
 * meio bloco: lá o monte vira a camada fina (naLaje), desenhada meio bloco abaixo, em cima da laje. Os números são proposta do agente.
 */
public final class LixoNasRuas {
	/** A chance de cada coluna de calçada ter um monte de lixo. */
	static final double CHANCE = 0.04;
	static final long SAL = 0x11C0_DA_5_A0AL;

	private LixoNasRuas() {
	}

	/** Um monte de lixo: a coluna, o móvel e o rumo. */
	public record Lixo(int x, int z, Mobilia mobilia, int rumo, Leito leito) {
	}

	/** O que vai na calçada: os sacos (30%), o lixo espalhado (24%), o entulho (14%), o pneu (12%), a caixa (12%), a papelada (8%). */
	static Mobilia sortear(double u) {
		return u < 0.18 ? Mobilia.SACO_DE_LIXO : u < 0.30 ? Mobilia.SACOS_DE_LIXO : u < 0.54 ? Mobilia.LIXO_ESPALHADO : u < 0.68
				? Mobilia.ENTULHO_SOLTO : u < 0.80 ? Mobilia.PNEU_SOLTO : u < 0.92 ? Mobilia.CAIXA_DE_PAPELAO : Mobilia.PAPELADA;
	}

	/**
	 * O monte na calçada de meia-laje, meio bloco abaixo (em cima da laje): desde a 4ª leva (16/10/2026), cada um com o seu volume (o saco,
	 * os sacos, a caixa, o entulho, o pneu; antes tudo virava a camada fina); a papelada e o lixo espalhado, a camada.
	 */
	public static Mobilia naLaje(Mobilia m) {
		return switch (m) {
			case PAPELADA -> Mobilia.PAPELADA_NA_LAJE;
			case SACO_DE_LIXO -> Mobilia.SACO_NA_LAJE;
			case SACOS_DE_LIXO -> Mobilia.SACOS_NA_LAJE;
			case CAIXA_DE_PAPELAO -> Mobilia.CAIXA_NA_LAJE;
			case ENTULHO_SOLTO -> Mobilia.ENTULHO_NA_LAJE;
			case PNEU_SOLTO -> Mobilia.PNEU_NA_LAJE;
			default -> Mobilia.LIXO_NA_LAJE;
		};
	}

	static double dado(int x, int z, int canal) {
		long h = Povoados.mistura(SAL ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL) ^ ((long) canal << 56));
		return (h >>> 11) * 0x1.0p-53;
	}

	/**
	 * O lixo das calçadas no chunk de canto (x0, z0), entre os trechos dados. A coluna é de quem a Estrada dá (o menor |lado| entre as ruas e
	 * as RODOVIAS: onde a rua chega na rodovia, a pista da rodovia ganha da calçada da rua) e só vale a calçada de rua; perto do trilho, nada.
	 */
	public static List<Lixo> doChunk(List<Trecho> trechos, int x0, int z0) {
		List<Trecho> vias = new ArrayList<>();
		List<Trecho> trilhos = new ArrayList<>();
		boolean temRua = false;
		for (Trecho t : trechos) {
			if (t.ferrovia()) {
				trilhos.add(t);
			} else {
				vias.add(t);
				temRua |= t.rua();
			}
		}
		List<Lixo> saida = new ArrayList<>();
		if (!temRua) {
			return saida;
		}
		for (int x = x0; x < x0 + 16; x++) {
			for (int z = z0; z < z0 + 16; z++) {
				if (dado(x, z, 0) >= CHANCE) {
					continue;
				}
				Leito l = Leito.em(vias, x, z);
				if (l == null || !l.rua().rua() || l.faixa() != Leito.Faixa.CALCADA || (!trilhos.isEmpty() && Leito.em(trilhos, x, z) != null)) {
					continue;
				}
				saida.add(new Lixo(x, z, sortear(dado(x, z, 1)), (int) (dado(x, z, 2) * 4), l));
			}
		}
		return saida;
	}
}
