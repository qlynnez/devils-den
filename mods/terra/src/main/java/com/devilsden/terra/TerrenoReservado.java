package com.devilsden.terra;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.util.RandomSource;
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

	/**
	 * AS RESERVAS DA ROTA NOVA (a B4, 28/11/2026): o terreno dos lugares novos (a megalópole da 8.4a, os sítios da 9.1), onde os LAGOS não
	 * nascem: os de lava do jogo (o da superfície, o subterrâneo e a fonte de lava) e os nossos (o magma radioativo, os contaminados, os do
	 * vulcão), pelo filtro ForaDaReserva no fim do lugar de cada um (lab/gera_terra.py). Num sítio de ~3.900 chunks no ermo cairiam ~20 lagos
	 * de lava e ~6 de magma (o plano da rota nova, 3.2), e o dono não quer fogo nem lava no conteúdo novo.
	 * <p>
	 * VAZIA até a 8.4a e a 9.1, que se inscrevem só com a chave da rota nova (o mundo novo): o mundo de hoje fica igual, porque a lista vazia
	 * não barra nada e o filtro não gasta o sorteio. É separada da RESERVAS de cima: aquela barra as cicatrizes (a cratera, o espinho) nas
	 * obras de hoje, e pôr os lagos nela mudaria o mundo de hoje.
	 */
	public static final List<Reserva> RESERVAS_DA_ROTA_NOVA = new CopyOnWriteArrayList<>();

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

	/**
	 * A DECISÃO DO FILTRO DOS LAGOS (o ForaDaReserva, devilsden_terra:fora_da_reserva), pura, para os testes (o ForaDaReserva não se cria
	 * fora do jogo: o PlacementModifier pede o Bootstrap): o lago no ponto (x, z), com a caixa [x + x0, x + x1] × [z + z0, z + z1], fica FORA
	 * da reserva da rota nova? O 'sorte' é o sorteio que o jogo passa ao filtro, e a decisão NÃO o usa: o lugar do lago segue com o mesmo
	 * sorteio (um filtro que usa o sorteio, como o RarityFilter, gasta; este não). Com a lista vazia, sempre sim. O ReservaDosLagosTest
	 * confere a caixa, a lista e o sorteio.
	 */
	public static boolean lagoForaDaReserva(WorldGenLevel level, RandomSource sorte, int x, int z, int x0, int z0, int x1, int z1) {
		return !reservadoNaRotaNova(level, x + x0, z + z0, x + x1, z + z1);
	}

	/** O retângulo encosta no terreno de um lugar novo da rota nova (a lista RESERVAS_DA_ROTA_NOVA; só os lagos a leem)? */
	public static boolean reservadoNaRotaNova(WorldGenLevel level, int x0, int z0, int x1, int z1) {
		for (Reserva r : RESERVAS_DA_ROTA_NOVA) {
			if (r.encosta(level, x0, z0, x1, z1)) {
				return true;
			}
		}
		return false;
	}
}
