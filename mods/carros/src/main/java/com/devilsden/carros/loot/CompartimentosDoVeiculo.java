package com.devilsden.carros.loot;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.loot.Compartimento.Zona;
import com.devilsden.ruinas.loot.TabelasDoLoot;

import net.minecraft.resources.ResourceLocation;

/**
 * OS COMPARTIMENTOS DE CADA TIPO DE VEÍCULO E O LADO DO CLIQUE (a L2 da Alpha jogável, o pacote 1, 20/11/2026; a lista em
 * docs/design/estudos/alpha-jogavel/lista-l2.md, a seção 2). O dono: "qualquer tipo de veículo pode ter loot dentro dele"
 * (docs/design/03-alpha-jogavel.md:74). Entra todo tipo que tem um dentro (os bits de porta e de tampa do TipoDeCarro, ou o compartimento
 * desenhado: o salão do ônibus, a lona, o shelter); o que não tem um dentro fica fora (a bicicleta, o caça, o reboque, o tanque de líquido).
 * <p>
 * O LADO DO CLIQUE: o ponto clicado vai ao espaço do modelo pela pose da ficha (Postura.matriz: o rumo, a inclinação e a rolagem, a mesma
 * conta da Pegada); o z do modelo, em pixels do meio (a frente no z menor), contra o CORTE do tipo, diz se o clique foi por trás (z ≥ o
 * corte: o porta-malas, a caçamba, o baú, a rampa) ou pela frente e pelo lado (a cabine, o porta-luvas, o banco). O corte é o começo do
 * trecho de trás do perfil, com pelo menos meio bloco de traseira; nos de caixa inteira, a metade de trás (0); no caminhão-tanque, o fim
 * da cabine (atrás é o tanque, sem compartimento).
 * <p>
 * Conta pura, sem o mundo: o servidor (o abrir) e o cliente (o braço que mexe só quando há o que abrir) chamam a mesma. O pacote 1 tem os
 * carros, os de serviço, o ônibus, os caminhões, a moto e os militares; o pacote 2 (o avião por seção, os trens, os contêineres, as
 * máquinas) entra no {@link #de} sem mexer no resto.
 */
public final class CompartimentosDoVeiculo {
	/** Os lugares das telas que o jogo já tem: o funil (5), o 3 × 3 (9), o baú de 2 fileiras (18) e o de 3 (27). */
	public static final int[] TELAS = {5, 9, 18, 27};

	/** O corte de cada tipo (pixels do meio, ao longo do comprimento); o tipo fora da tabela usa a metade de trás (0). */
	private static final Map<TipoDeCarro, Integer> CORTE = new EnumMap<>(TipoDeCarro.class);

	static {
		// o começo do trecho de trás do perfil (TipoDeCarro: o hatch {25, 29}, o sedã {18, 34}, a picape {6, 37}, a picape dupla {13, 40}),
		// com pelo menos 8 px (meio bloco) de traseira: o hatch fica em 21
		CORTE.put(TipoDeCarro.HATCH, 21);
		CORTE.put(TipoDeCarro.SEDA, 18);
		CORTE.put(TipoDeCarro.PICAPE, 6);
		CORTE.put(TipoDeCarro.PICAPE_DUPLA, 13);
		CORTE.put(TipoDeCarro.POLICIA, 18);
		// as carrocerias abertas: a caçamba começa onde a cabine acaba ({-33, 64} e {-36, 68}); a lona e o shelter do militar, em -34
		CORTE.put(TipoDeCarro.CAMINHAO_ABERTO, -33);
		CORTE.put(TipoDeCarro.BASCULANTE, -36);
		CORTE.put(TipoDeCarro.CAMINHAO_MILITAR, -34);
		CORTE.put(TipoDeCarro.CAMINHAO_COM_SHELTER, -34);
		// o tanque: o corte é o fim da cabine ({-76, -48} e {-62, -36}); atrás dele, o líquido
		CORTE.put(TipoDeCarro.CAMINHAO_TANQUE, -48);
		CORTE.put(TipoDeCarro.CAMINHAO_TANQUE_MILITAR, -36);
		// os de caixa inteira (a van, a ambulância, o bombeiro, o caminhão-baú, a moto, o blindado): a metade de trás, o padrão
	}

	private CompartimentosDoVeiculo() {
	}

	/** O corte do tipo, em pixels do meio (o z do modelo; a frente no z menor). */
	public static int corte(TipoDeCarro t) {
		return CORTE.getOrDefault(t, 0);
	}

	/**
	 * Os compartimentos do veículo, pelo tipo e pelos acessórios ('extras', os bits da ficha): a picape dupla com a capota ou com o xadrez do
	 * camburão, o caminhão aberto com os caixotes ou a lona, a moto com o bauleto ou o baú de entrega, o caminhão com o shelter. Vazia: o tipo
	 * não tem um dentro (ou é do pacote 2).
	 */
	public static List<Compartimento> de(TipoDeCarro t, int extras) {
		return switch (t) {
			case HATCH -> List.of(portaMalas(9, 0.40), portaLuvas());
			case SEDA -> List.of(portaMalas(9, 0.45), portaLuvas());
			case PICAPE -> List.of(cacamba(0.20), cabine());
			case VAN -> List.of(new Compartimento("carga", "Carga", Zona.TRAS, TabelasDoLoot.Veiculo.PORTAMALAS.tabela(), 18, 0.45, true), cabine());
			case PICAPE_DUPLA -> {
				Compartimento tras;
				if (tem(t, extras, "xadrez")) {
					tras = new Compartimento("xadrez", "Xadrez", Zona.TRAS, TabelasDoLoot.Veiculo.VIATURA.tabela(), 9, 0.40, true);
				} else if (tem(t, extras, "capota")) {
					tras = portaMalas(9, 0.40);
				} else {
					tras = cacamba(0.20);
				}
				yield List.of(tras, cabine());
			}
			case POLICIA -> List.of(new Compartimento("portamalas", "Porta-malas", Zona.TRAS, TabelasDoLoot.Veiculo.VIATURA.tabela(), 9, 0.40, true),
					cabine());
			case AMBULANCIA -> List.of(new Compartimento("armario", "Armário", Zona.TRAS, TabelasDoLoot.Veiculo.AMBULANCIA.tabela(), 9, 0.40, true),
					cabine());
			case BOMBEIRO -> List.of(new Compartimento("armarios", "Armários", Zona.TRAS, TabelasDoLoot.Veiculo.BOMBEIRO.tabela(), 9, 0.40, true),
					cabine());
			case ONIBUS -> List.of(new Compartimento("salao", "Salão", Zona.TODAS, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), 18, 0.45, false));
			case CAMINHAO_BAU -> List.of(carga(0.15, true), cabineDeTrabalho());
			case CAMINHAO_TANQUE -> List.of(cabineDeTrabalho());
			case CAMINHAO_ABERTO -> List.of(tem(t, extras, "caixotes") || tem(t, extras, "lona") ? carga(0.25, true) : cacamba(0.20),
					cabineDeTrabalho());
			case BASCULANTE -> List.of(cacamba(0.15), cabineDeTrabalho());
			case MOTO -> {
				// a tampa da moto é o banco (TipoDeCarro: portas(4)); o baú de entrega troca o bauleto (Variacoes), e a moto sem nenhum abre o
				// banco de qualquer lado
				if (tem(t, extras, "entrega")) {
					yield List.of(new Compartimento("entrega", "Baú de entrega", Zona.TRAS, TabelasDoLoot.Veiculo.ENTREGA.tabela(), 5, 0.45, false),
							banco(Zona.FRENTE));
				}
				if (tem(t, extras, "bau")) {
					yield List.of(new Compartimento("bauleto", "Bauleto", Zona.TRAS, TabelasDoLoot.Veiculo.BAULETO.tabela(), 5, 0.40, false),
							banco(Zona.FRENTE));
				}
				yield List.of(banco(Zona.TODAS));
			}
			case JIPE, HELICOPTERO -> List.of(new Compartimento("cabine", "Cabine", Zona.TODAS, militar(), 9, 0.45, false));
			case CAMINHAO_MILITAR -> List.of(new Compartimento("lona", "Lona", Zona.TRAS, militar(), 18, 0.45, true), cabineMilitar());
			case BLINDADO -> List.of(new Compartimento("rampa", "Rampa", Zona.TRAS, militar(), 18, 0.45, true));
			case CAMINHAO_TANQUE_MILITAR -> List.of(cabineMilitar());
			case CAMINHAO_COM_SHELTER -> tem(t, extras, "shelter")
					? List.of(new Compartimento("shelter", "Shelter", Zona.TRAS, militar(), 18, 0.45, false), cabineMilitar())
					: List.of(cabineMilitar());
			// fora no pacote 1: a bicicleta, o caça e o reboque (sem um dentro); o avião, os trens, os contêineres, as máquinas e as peças (o
			// pacote 2, a lista-l2.md, seção 3)
			default -> List.of();
		};
	}

	/**
	 * O compartimento do clique no ponto (x, y, z) do mundo (o hit do jogo), ou null: o tipo não tem um dentro, ou o lado clicado não tem
	 * compartimento (a traseira do caminhão-tanque, a frente do blindado).
	 */
	@Nullable
	public static Compartimento doClique(Carro c, double x, double y, double z) {
		List<Compartimento> ks = de(c.tipo(), c.extras());
		if (ks.isEmpty()) {
			return null;
		}
		Zona lado = zDoClique(c, x, y, z) >= corte(c.tipo()) ? Zona.TRAS : Zona.FRENTE;
		for (Compartimento k : ks) {
			if (k.zona() == lado || k.zona() == Zona.TODAS) {
				return k;
			}
		}
		return null;
	}

	/** O z do ponto do mundo no modelo do veículo, em pixels do meio (a frente no z menor; a pose inteira da ficha). */
	public static double zDoClique(Carro c, double x, double y, double z) {
		return noModelo(c, x, y, z)[2] * 16;
	}

	/** O ponto do mundo no espaço do modelo (blocos, relativo ao meio do veículo no chão): a inversa da pose (Postura.Matriz.noModelo). */
	public static double[] noModelo(Carro c, double x, double y, double z) {
		return Postura.matriz(c).noModelo(x - c.x(), y - c.chao(), z - c.z());
	}

	/** O ponto do modelo (blocos, relativo ao meio do veículo no chão) no mundo: o de onde o comando e o GameTest clicam. */
	public static double[] noMundo(Carro c, double x, double y, double z) {
		double[] w = Postura.matriz(c).noMundo(x, y, z);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	/** Os lugares de tela que valem: a menor das 4 telas que recebe 'n' lugares (acima de 27, a de 27). */
	public static int tela(int n) {
		for (int t : TELAS) {
			if (n <= t) {
				return t;
			}
		}
		return TELAS[TELAS.length - 1];
	}

	private static boolean tem(TipoDeCarro t, int extras, String acessorio) {
		return (extras & t.bit(acessorio)) != 0;
	}

	private static Compartimento portaMalas(int lugares, double chance) {
		return new Compartimento("portamalas", "Porta-malas", Zona.TRAS, TabelasDoLoot.Veiculo.PORTAMALAS.tabela(), lugares, chance, true);
	}

	private static Compartimento portaLuvas() {
		return new Compartimento("portaluvas", "Porta-luvas", Zona.FRENTE, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.30, false);
	}

	private static Compartimento cabine() {
		return new Compartimento("cabine", "Cabine", Zona.FRENTE, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.30, false);
	}

	/** A cabine dos caminhões (o motorista de trabalho: um pouco menos). */
	private static Compartimento cabineDeTrabalho() {
		return new Compartimento("cabine", "Cabine", Zona.FRENTE, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.25, false);
	}

	private static Compartimento cabineMilitar() {
		return new Compartimento("cabine", "Cabine", Zona.FRENTE, militar(), 5, 0.35, false);
	}

	private static Compartimento cacamba(double chance) {
		return new Compartimento("cacamba", "Caçamba", Zona.TRAS, TabelasDoLoot.Veiculo.CACAMBA.tabela(), 9, chance, true);
	}

	private static Compartimento carga(double chance, boolean tampa) {
		return new Compartimento("carga", "Carga", Zona.TRAS, TabelasDoLoot.CARGA, 27, chance, tampa);
	}

	private static Compartimento banco(Zona zona) {
		return new Compartimento("banco", "Banco", zona, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.25, true);
	}

	private static ResourceLocation militar() {
		return TabelasDoLoot.Veiculo.MILITAR.tabela();
	}
}
