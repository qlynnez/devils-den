package com.devilsden.ruinas.energia;

import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.server.level.ServerLevel;

/**
 * AS LINHAS DE ALTA TENSÃO DE UM MUNDO (a atualização de variação, a frente 1E; o esboço do commit de reserva, 16/10/2026: compila e não faz
 * nada): as linhas (LinhasDeTransmissao) e as torres de cada uma, feitas uma vez e guardadas, e o que o resto pergunta por retângulo (o
 * contrato do plano da variação, §8.4): o ocupa, o reservado (o terreno reservado do pé das torres, inscrito no DevilsDenRuinas) e, para o
 * dev e o medidor, as torres (a 1E as acrescenta). O cache é próprio (o Rodovias não muda). ⚠ O BasesDoMundo e o PresidiosDoMundo ficam
 * guardados DENTRO do Rodovias (Rodovias.bases, Rodovias.presidios); um mapa fraco por Rodovias, o jeito do IndustriasDoMundo, prende o
 * Rodovias na memória se o valor guardado o capturar (o aviso do BasesDoMundo). A dona pode acrescentar à API; trocar, só com o integrador.
 * <p>
 * Por enquanto, nenhuma linha: tudo vazio.
 */
public final class LinhasDoMundo {
	/** Nenhuma linha (o esboço: o que todo mundo recebe até a 1E). */
	private static final LinhasDoMundo NENHUMA = new LinhasDoMundo();

	private LinhasDoMundo() {
	}

	/** As linhas do mundo do Rodovias. Por enquanto, nenhuma. */
	public static LinhasDoMundo de(Rodovias rodovias) {
		return NENHUMA;
	}

	/** As linhas do mundo do jogo (as do Rodovias dele). */
	public static LinhasDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** O retângulo encosta numa torre (o pé e a folga em volta)? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return false;
	}

	/** O retângulo encosta no terreno do pé de alguma torre (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return false;
	}
}
