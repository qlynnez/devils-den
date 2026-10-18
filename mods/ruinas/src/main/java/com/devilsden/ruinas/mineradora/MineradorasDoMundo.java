package com.devilsden.ruinas.mineradora;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.server.level.ServerLevel;

/**
 * AS MINERADORAS DE UM MUNDO (a decoração parte 3, a frente 1M; o esboço do commit de reserva da onda 1, 18/10/2026: compila e não faz nada): o que o resto pergunta por
 * retângulo (o contrato do plano-onda1): o mod Carros (o NaMineradora, da 1C: os lugaresDoCaminhao), o terreno reservado (o reservado,
 * inscrito no DevilsDenRuinas), o dev e o medidor (as minas). Guardado no Rodovias.sitioDaVariacao, como o aterro sanitário. A dona pode
 * acrescentar à API; trocar, só com o integrador. Por enquanto, nenhuma mineradora: tudo vazio.
 */
public final class MineradorasDoMundo {
	/** Nenhuma mineradora (o esboço: o que todo mundo recebe até a 1M). */
	public static final MineradorasDoMundo NENHUMA = new MineradorasDoMundo();

	/** A cena do caminhão fora de estrada na mina. */
	public enum Cena {
		/** Parado na linha de estacionamento, de frente para a leira. */
		PARADO,
		/** Com o rachão na caçamba. */
		CARREGADO,
		/** Sem um pneu, o eixo no calço. */
		SEM_PNEU,
		/** Na oficina, sem os pneus de trás, nos cavaletes. */
		NA_OFICINA,
		/** Tombado de lado na leira (um por mina, no máximo). */
		TOMBADO
	}

	/** O lugar de um caminhão fora de estrada: o meio (x, z), o chão y, o rumo, a cena e o número da frota pintado (de 1 a 99, um por mina). */
	public record LugarDoCaminhao(double x, double z, int y, float rumo, Cena cena, int frota) {
	}

	/** Uma mina (o dev e o medidor): o núcleo, o chão, a grande (3 a 5 bancadas) ou a pequena, o estado e a assinatura do desenho. */
	public record Mina(int x0, int z0, int x1, int z1, int y, boolean grande, double estado, String assinatura) {
	}

	private MineradorasDoMundo() {
	}

	/** As mineradoras do mundo do Rodovias. Por enquanto, nenhuma. */
	public static MineradorasDoMundo de(Rodovias rodovias) {
		return NENHUMA;
	}

	/** As mineradoras do mundo do jogo (as do Rodovias dele). */
	public static MineradorasDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** O retângulo encosta numa mina, no acesso dela ou na folga em volta? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return false;
	}

	/** O retângulo encosta no terreno de alguma mina (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return false;
	}

	/** Os lugares dos caminhões fora de estrada cujo meio cai no retângulo. */
	public List<LugarDoCaminhao> lugaresDoCaminhao(int x0, int z0, int x1, int z1) {
		return List.of();
	}

	/** As minas que encostam no retângulo. */
	public List<Mina> minas(int x0, int z0, int x1, int z1) {
		return List.of();
	}
}
