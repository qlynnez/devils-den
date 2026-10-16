package com.devilsden.terra;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.world.level.WorldGenLevel;

/**
 * O TERRENO RESERVADO (11/10/2026, a primeira rodada no jogo da queda de avião dentro da metrópole, o M4A2h): onde as CICATRIZES DO
 * TERRENO que passam para os chunks vizinhos (a Cratera, até 13 blocos da origem, e o EspinhoDeRocha, até 14) não nascem. Quem reserva
 * é o mod que constrói depois, no último passo da geração (as Ruínas: o chão aplainado das metrópoles), por um gancho, sem a Terra saber
 * dele (a Terra não depende de ninguém).
 * <p>
 * O PORQUÊ: cada chunk põe as features dele na ordem dos passos (a cratera no LOCAL_MODIFICATIONS, a estrada no TOP_LAYER_MODIFICATION),
 * mas a feature de um chunk escreve nos vizinhos, e o vizinho pode já estar pronto. A cratera do vizinho gerado DEPOIS da cidade cava e
 * põe o escombro pelo heightmap da geração do chunk da cidade (o WORLD_SURFACE_WG, congelado no chão de antes da terraplenagem: o
 * ChunkStatus FEATURES só atualiza os heightmaps de depois das features): onde a cidade cortou o morro, o escombro (o cascalho, a rocha
 * destruída, a lama seca, o pedregulho) fica voando 1 a 6 blocos acima da rua, do núcleo da queda e dentro dos prédios; onde ela aterrou,
 * a tigela cava um vão escondido debaixo da rua. E o mundo depende da ordem dos chunks. Medido no mundo salvo da rodada (teste_m4a2h,
 * 11/10/2026): na cidade A, 177 blocos de terreno voando a até 8 da rua na faixa de 90 × 280 em volta da queda, os 13 "pendurados" e o
 * "solto" do no_mundo no sobrado rasgado e na loja ao lado (o cascalho, a rocha destruída e o pedregulho a 59, com o piso de tábuas a 56)
 * e o núcleo 1 a 3 acima da conta perto de T.
 * <p>
 * A reserva é pela conta (a planta das Ruínas: nada do mundo), e a cicatriz que encosta nela não nasce inteira (nunca meia cratera):
 * o mesmo mundo em qualquer ordem dos chunks. Sem nenhuma reserva inscrita (os testes, o mundo sem as Ruínas), tudo como antes.
 */
public final class TerrenoReservado {
	/** Uma reserva: o retângulo [x0, x1] × [z0, z1] (blocos, inclusive) encosta no terreno de quem reservou? */
	@FunctionalInterface
	public interface Reserva {
		boolean encosta(WorldGenLevel level, int x0, int z0, int x1, int z1);
	}

	/** As reservas, na ordem em que os mods se inscreveram (as Ruínas, no onInitialize). */
	public static final List<Reserva> RESERVAS = new CopyOnWriteArrayList<>();

	private TerrenoReservado() {
	}

	/** O retângulo encosta no terreno reservado por alguém? */
	public static boolean reservado(WorldGenLevel level, int x0, int z0, int x1, int z1) {
		for (Reserva r : RESERVAS) {
			if (r.encosta(level, x0, z0, x1, z1)) {
				return true;
			}
		}
		return false;
	}
}
