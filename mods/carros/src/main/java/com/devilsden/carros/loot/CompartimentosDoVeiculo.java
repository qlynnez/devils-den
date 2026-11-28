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
 * carros, os de serviço, o ônibus, os caminhões, a moto e os militares; o pacote 2 (20/11/2026; a lista-l2.md, a seção 3) entra no
 * {@link #de} sem mexer no resto: o avião por seção, os trens, os contêineres, as máquinas e as peças que guardam.
 * <p>
 * O AVIÃO POR SEÇÃO (o pacote 2): cada seção é uma ficha, e o clique num pedaço cai na seção dona da célula (o ParteDoCarro.acharMestre,
 * com a Montagem.ganha); o compartimento é o dela. Nos jatos, a ALTURA do clique no modelo (do eixo da fuselagem) contra o PISO da cabine
 * diz o porão (BAIXO) ou a cabine de passageiros (CIMA): o piso é o SOLEIRA dos modelos (lab/veiculos/_aviao.py, _jato_regional.py,
 * _jato_largo.py). O turbo-hélice não tem porão sob o piso, nem o tonel da asa dos jatos (a caixa da asa e o trem).
 */
public final class CompartimentosDoVeiculo {
	/** Os lugares das telas que o jogo já tem: o funil (5), o 3 × 3 (9), o baú de 2 fileiras (18) e o de 3 (27). */
	public static final int[] TELAS = {5, 9, 18, 27};

	/** O corte de cada tipo (pixels do meio, ao longo do comprimento); o tipo fora da tabela usa a metade de trás (0). */
	private static final Map<TipoDeCarro, Integer> CORTE = new EnumMap<>(TipoDeCarro.class);
	/** O piso da cabine das seções de avião que têm o porão embaixo (pixels do eixo da fuselagem; o SOLEIRA dos modelos). */
	private static final Map<TipoDeCarro, Integer> PISO = new EnumMap<>(TipoDeCarro.class);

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

		// o pacote 2: a cabine da locomotiva acaba em -92 ({-128, -92, 68}); atrás, a casa de máquinas
		CORTE.put(TipoDeCarro.LOCOMOTIVA, -92);
		// a porta do contêiner: o último bloco e meio (24 px) antes da traseira
		CORTE.put(TipoDeCarro.CONTEINER_20, 24);
		CORTE.put(TipoDeCarro.CONTEINER_40, 73);
		// as máquinas: o fim da cabine (o perfil de cada uma) ou o começo do compartimento de trás
		CORTE.put(TipoDeCarro.CARRO_FORTE, -24);
		CORTE.put(TipoDeCarro.CAMINHAO_DE_LIXO, -40);
		CORTE.put(TipoDeCarro.AMBULANCIA_DE_CAIXA, -22);
		CORTE.put(TipoDeCarro.AUTO_ESCADA, -48);
		CORTE.put(TipoDeCarro.AUTO_RESGATE, -40);
		CORTE.put(TipoDeCarro.CCI_DO_AEROPORTO, -52);
		CORTE.put(TipoDeCarro.PICAPE_DE_COMANDO, 13);
		CORTE.put(TipoDeCarro.HATCH_SEM_TETO, 21);
		CORTE.put(TipoDeCarro.SEDA_SEM_TETO, 18);
		CORTE.put(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, -19);
		CORTE.put(TipoDeCarro.ESCADA_DE_EMBARQUE, -34);
		CORTE.put(TipoDeCarro.REBOCADOR_DE_AVIOES, -30);
		CORTE.put(TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA, -38);
		CORTE.put(TipoDeCarro.PERFURATRIZ, -14);
		// a pá carregadeira: a frente é a caçamba e a lança; a cabine começa em -6
		CORTE.put(TipoDeCarro.PA_CARREGADEIRA, -6);

		// o piso da cabine dos jatos (o SOLEIRA, do eixo): o médio -7,6, o regional -9, o largo -10
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JM_NARIZ, TipoDeCarro.AVIAO_JM_TONEL_A, TipoDeCarro.AVIAO_JM_TONEL_B,
				TipoDeCarro.AVIAO_JM_TONEL_ASA, TipoDeCarro.AVIAO_JM_CAUDA}) {
			PISO.put(t, -8);
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JR_NARIZ, TipoDeCarro.AVIAO_JR_TONEL_A, TipoDeCarro.AVIAO_JR_TONEL_B,
				TipoDeCarro.AVIAO_JR_TONEL_ASA, TipoDeCarro.AVIAO_JR_CAUDA}) {
			PISO.put(t, -9);
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JL_NARIZ, TipoDeCarro.AVIAO_JL_TONEL_A, TipoDeCarro.AVIAO_JL_TONEL_B,
				TipoDeCarro.AVIAO_JL_TONEL_ASA, TipoDeCarro.AVIAO_JL_CAUDA}) {
			PISO.put(t, -10);
		}
	}

	private CompartimentosDoVeiculo() {
	}

	/** O corte do tipo, em pixels do meio (o z do modelo; a frente no z menor). */
	public static int corte(TipoDeCarro t) {
		return CORTE.getOrDefault(t, 0);
	}

	/** O piso da cabine da seção de avião (pixels do eixo da fuselagem: o y do modelo), ou null: o tipo não tem porão embaixo. */
	@Nullable
	public static Integer piso(TipoDeCarro t) {
		return PISO.get(t);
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
					// o pacote 2: a porta do xadrez aberta, ou arrancada (nenhuma das duas: a peça solta atrás dele), deixa o xadrez vazio
					tras = new Compartimento("xadrez", "Xadrez", Zona.TRAS, TabelasDoLoot.Veiculo.VIATURA.tabela(), 9, 0.40, true)
							.abertoPor(semPorta(t, extras, "xadrez", "xadrez_porta", "xadrez_porta_aberta"));
				} else if (tem(t, extras, "capota")) {
					tras = portaMalas(9, 0.40);
				} else {
					tras = cacamba(0.20);
				}
				yield List.of(tras, cabine());
			}
			case POLICIA -> List.of(new Compartimento("portamalas", "Porta-malas", Zona.TRAS, TabelasDoLoot.Veiculo.VIATURA.tabela(), 9, 0.40, true),
					cabine());
			case AMBULANCIA -> List.of(new Compartimento("armario", "Armário", Zona.TRAS, TabelasDoLoot.Veiculo.AMBULANCIA.tabela(), 9, 0.40, true)
					.abertoPor(t.bit("van_armario_aberto")), cabine());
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
					// o pacote 2: a porta do shelter aberta, no chão ou arrancada (a do destruído) deixa o shelter vazio
					? List.of(new Compartimento("shelter", "Shelter", Zona.TRAS, militar(), 18, 0.45, false)
							.abertoPor(semPorta(t, extras, "shelter", "shelter_porta", "shelter_porta_aberta", "shelter_porta_no_chao")), cabineMilitar())
					: List.of(cabineMilitar());

			// ---------------------------------------------------------------- o pacote 2: o avião por seção (a lista-l2.md, a seção 3)
			// os jatos (o médio, o regional, o largo): a cabine de passageiros em cima do piso, o porão embaixo
			case AVIAO_JM_NARIZ, AVIAO_JR_NARIZ, AVIAO_JL_NARIZ -> List.of(
					new Compartimento("cabine", "Cabine", Zona.CIMA, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.30, false), porao(18));
			case AVIAO_JM_TONEL_A, AVIAO_JM_TONEL_B, AVIAO_JR_TONEL_A, AVIAO_JR_TONEL_B, AVIAO_JL_TONEL_A, AVIAO_JL_TONEL_B -> List.of(
					bagageiroDeMao(Zona.CIMA), porao(27));
			// o tonel da asa: embaixo do piso é a caixa da asa e o trem, sem porão
			case AVIAO_JM_TONEL_ASA, AVIAO_JR_TONEL_ASA, AVIAO_JL_TONEL_ASA -> List.of(bagageiroDeMao(Zona.CIMA));
			case AVIAO_JM_CAUDA, AVIAO_JR_CAUDA, AVIAO_JL_CAUDA -> List.of(cozinhaDeBordo(Zona.CIMA), porao(27));
			// o turbo-hélice: o piso baixo, sem porão embaixo
			case AVIAO_TR_NARIZ -> List.of(new Compartimento("cabine", "Cabine", Zona.TODAS, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.30, false));
			case AVIAO_TR_TONEL_A, AVIAO_TR_TONEL_B, AVIAO_TR_TONEL_ASA -> List.of(bagageiroDeMao(Zona.TODAS));
			case AVIAO_TR_CAUDA -> List.of(cozinhaDeBordo(Zona.TODAS));
			// o teco-teco e o bimotor: a cabine inteira (os bancos e as malas atrás deles); a cauda deles é um cone vazio
			case AVIAO_TT_CABINE, AVIAO_TT_CABINE_B, AVIAO_BM_CABINE -> List.of(
					new Compartimento("cabine", "Cabine", Zona.TODAS, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.35, false));

			// ---------------------------------------------------------------- os trens e os contêineres
			case LOCOMOTIVA -> List.of(new Compartimento("cabine", "Cabine", Zona.FRENTE, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.35, false));
			case VAGAO_FECHADO -> List.of(new Compartimento("carga", "Carga", Zona.TODAS, TabelasDoLoot.CARGA, 27, 0.25, false));
			case VAGAO_DO_METRO -> List.of(new Compartimento("salao", "Salão", Zona.TODAS, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), 18, 0.30, false));
			case CONTEINER_20, CONTEINER_40 -> List.of(carga(0.30, true));

			// ---------------------------------------------------------------- as máquinas (uma por uma)
			case CARRO_FORTE -> List.of(
					new Compartimento("cofre", "Cofre", Zona.TRAS, TabelasDoLoot.Veiculo.CARRO_FORTE.tabela(), 9, 0.40, true).abertoPor(t.bit("lateral_rasgada")),
					new Compartimento("cabine", "Cabine", Zona.FRENTE, TabelasDoLoot.Veiculo.VIATURA.tabela(), 5, 0.30, false));
			case CAMINHAO_DE_LIXO -> List.of(new Compartimento("compactador", "Compactador", Zona.TRAS, TabelasDoLoot.LIXO, 9, 0.35, true),
					cabineDeTrabalho());
			case AMBULANCIA_DE_CAIXA -> List.of(new Compartimento("armario", "Armário", Zona.TRAS, TabelasDoLoot.Veiculo.AMBULANCIA.tabela(), 9, 0.40, false)
					.abertoPor(t.bit("folhas_abertas") | t.bit("porta_lateral_aberta")), cabine());
			case AUTO_ESCADA, CCI_DO_AEROPORTO -> List.of(armariosDoBombeiro(0.35), cabine());
			case AUTO_RESGATE -> List.of(armariosDoBombeiro(0.40), cabine());
			case PICAPE_DE_COMANDO -> List.of(tem(t, extras, "caixa")
					? new Compartimento("caixa", "Caixa de ferramentas", Zona.TRAS, TabelasDoLoot.Veiculo.BOMBEIRO.tabela(), 9, 0.35, false)
					: cacamba(0.20), cabine());
			case HATCH_SEM_TETO -> List.of(portaMalas(9, 0.30), portaLuvas(0.20));
			case SEDA_SEM_TETO -> List.of(portaMalas(9, 0.35), portaLuvas(0.20));
			// a caixa do meio do de 3 partes (a frente F6 da rota nova, 28/11/2026) guarda como as outras duas; a de trás tombada e a desengatada
			// também: o salão é de todo o lado (a zona TODAS) e o clique usa a pose inteira (noModelo: a rolagem e a arfagem)
			case ONIBUS_ARTICULADO, ONIBUS_ARTICULADO_TRAS, ONIBUS_ARTICULADO_MEIO -> List.of(
					new Compartimento("salao", "Salão", Zona.TODAS, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), 18, 0.40, false));
			case AUTO_DE_LINHA_DO_METRO -> tem(t, extras, "caixas")
					? List.of(new Compartimento("caixas", "Caixas", Zona.TRAS, TabelasDoLoot.CARGA, 9, 0.25, false), cabine())
					: List.of(cabine());
			case AUTO_DE_LINHA -> List.of(cabineDaMaquina(Zona.TODAS, 0.30));
			case REACH_STACKER -> List.of(cabineDaMaquina(Zona.TODAS, 0.25));
			case ESCAVADEIRA_HIDRAULICA -> List.of(cabineDaMaquina(Zona.TODAS, 0.20));
			case ESCADA_DE_EMBARQUE, REBOCADOR_DE_AVIOES, CAMINHAO_FORA_DE_ESTRADA, PERFURATRIZ -> List.of(cabineDaMaquina(Zona.FRENTE, 0.20));
			case PA_CARREGADEIRA -> List.of(cabineDaMaquina(Zona.TRAS, 0.20));
			// as que guardam só com o acessório (a cabine, as malas, o contêiner, a carga, o baú)
			case TRATOR_DE_BAGAGEM -> tem(t, extras, "cabine") ? List.of(cabineDaMaquina(Zona.TODAS, 0.20)) : List.of();
			case CARRETA_DE_BAGAGEM -> temAlgum(t, extras, "malas_frente", "malas_meio", "malas_tras") ? List.of(malas(0.40)) : List.of();
			case ESTEIRA_DE_PORAO -> temAlgum(t, extras, "malas_1", "malas_2", "malas_3") ? List.of(malas(0.35)) : List.of();
			case CARRETA_DE_CONTEINER -> {
				if (temAlgum(t, extras, "conteiner", "conteiner_aberto")) {
					yield List.of(conteinerDePorao().abertoPor(t.bit("conteiner_aberto")));
				}
				yield tem(t, extras, "pallet") ? List.of(new Compartimento("pallet", "Pallet", Zona.TODAS, TabelasDoLoot.CARGA, 9, 0.25, false))
						: List.of();
			}
			case PALETEIRA -> temAlgum(t, extras, "caixas", "sacos")
					? List.of(new Compartimento("carga", "Carga", Zona.TODAS, TabelasDoLoot.CARGA, 9, 0.20, false))
					: List.of();
			case MOTO_DA_POLICIA -> {
				if (tem(t, extras, "bauleto")) {
					yield List.of(new Compartimento("bauleto", "Bauleto", Zona.TODAS, TabelasDoLoot.Veiculo.VIATURA.tabela(), 5, 0.40, false));
				}
				yield temAlgum(t, extras, "alforje_d", "alforje_e")
						? List.of(new Compartimento("alforjes", "Alforjes", Zona.TODAS, TabelasDoLoot.Veiculo.VIATURA.tabela(), 5, 0.30, false))
						: List.of();
			}
			case BICICLETA_DEPENADA -> temAlgum(t, extras, "caixa", "caixa_aberta")
					? List.of(new Compartimento("entrega", "Caixa de entrega", Zona.TODAS, TabelasDoLoot.Veiculo.ENTREGA.tabela(), 5, 0.40, false)
							.abertoPor(t.bit("caixa_aberta")))
					: List.of();

			// ---------------------------------------------------------------- as peças que guardam
			case PECA_CONTEINER -> List.of(conteinerDePorao());
			case PECA_METADE_TRASEIRA -> List.of(
					new Compartimento("portamalas", "Porta-malas", Zona.TODAS, TabelasDoLoot.Veiculo.PORTAMALAS.tabela(), 9, 0.30, false));
			case PECA_METADE_DIANTEIRA -> List.of(
					new Compartimento("portaluvas", "Porta-luvas", Zona.TODAS, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, 0.20, false));
			case PECA_SHELTER -> List.of(new Compartimento("shelter", "Shelter", Zona.TODAS, militar(), 18, 0.45, false));

			// fora (sem um dentro; a razão de cada um na lista-l2.md): a bicicleta, o caça, o reboque, o tanque (o líquido), a gôndola, a
			// plataforma, as asas, a deriva, o profundor e o motor dos aviões, a cauda do teco-teco e a do bimotor, a empilhadeira, o
			// patinete, o gerador, a carroça, a bicicleta infantil e as 27 peças soltas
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
		double[] m = noModelo(c, x, y, z);
		Zona lado = m[2] * 16 >= corte(c.tipo()) ? Zona.TRAS : Zona.FRENTE;
		// a altura (o pacote 2: as seções dos jatos): abaixo do piso, o porão; o tipo sem piso fica com a de cima
		Integer piso = piso(c.tipo());
		Zona altura = piso != null && m[1] * 16 < piso ? Zona.BAIXO : Zona.CIMA;
		for (Compartimento k : ks) {
			if (k.zona() == lado || k.zona() == altura || k.zona() == Zona.TODAS) {
				return k;
			}
		}
		return null;
	}

	/** O z do ponto do mundo no modelo do veículo, em pixels do meio (a frente no z menor; a pose inteira da ficha). */
	public static double zDoClique(Carro c, double x, double y, double z) {
		return noModelo(c, x, y, z)[2] * 16;
	}

	/** O y do ponto do mundo no modelo, em pixels (do chão do veículo; na seção de avião, do eixo da fuselagem). */
	public static double yDoClique(Carro c, double x, double y, double z) {
		return noModelo(c, x, y, z)[1] * 16;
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

	private static boolean temAlgum(TipoDeCarro t, int extras, String... acessorios) {
		for (String a : acessorios) {
			if (tem(t, extras, a)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Os bits que deixam ABERTO o compartimento atrás de uma porta que o acessório desenha (o xadrez, o shelter): a porta aberta ou no chão
	 * ('abertas'), e, se o veículo não tem nenhuma das portas (a arrancada: a do destruído, a peça solta atrás do camburão), o próprio
	 * acessório 'dono' (que ele tem): o PlanoDoLoot.chance vê o bit ligado e esvazia. Com 'extras' -1 (todos), a porta fechada está lá.
	 */
	private static int semPorta(TipoDeCarro t, int extras, String dono, String fechada, String... abertas) {
		int bits = 0;
		for (String a : abertas) {
			bits |= t.bit(a);
		}
		if ((extras & (t.bit(fechada) | bits)) == 0) {
			bits |= t.bit(dono);
		}
		return bits;
	}

	private static Compartimento portaMalas(int lugares, double chance) {
		return new Compartimento("portamalas", "Porta-malas", Zona.TRAS, TabelasDoLoot.Veiculo.PORTAMALAS.tabela(), lugares, chance, true);
	}

	private static Compartimento portaLuvas() {
		return portaLuvas(0.30);
	}

	private static Compartimento portaLuvas(double chance) {
		return new Compartimento("portaluvas", "Porta-luvas", Zona.FRENTE, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, chance, false);
	}

	/** O porão do jato (embaixo do piso): as malas despachadas. */
	private static Compartimento porao(int lugares) {
		return new Compartimento("porao", "Porão", Zona.BAIXO, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), lugares, 0.35, false);
	}

	/** O bagageiro de mão (em cima das poltronas). */
	private static Compartimento bagageiroDeMao(Zona zona) {
		return new Compartimento("bagageiro", "Bagageiro", zona, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), 18, 0.40, false);
	}

	private static Compartimento cozinhaDeBordo(Zona zona) {
		return new Compartimento("cozinha", "Cozinha de bordo", zona, TabelasDoLoot.Veiculo.COZINHA_DE_BORDO.tabela(), 9, 0.40, false);
	}

	/** Os armários dos bombeiros (as persianas dos lados; sem a tampa do desenho). */
	private static Compartimento armariosDoBombeiro(double chance) {
		return new Compartimento("armarios", "Armários", Zona.TRAS, TabelasDoLoot.Veiculo.BOMBEIRO.tabela(), 9, chance, false);
	}

	/** A cabine do operador da máquina (o motorista de trabalho). */
	private static Compartimento cabineDaMaquina(Zona zona, double chance) {
		return new Compartimento("cabine", "Cabine", zona, TabelasDoLoot.Veiculo.CABINE.tabela(), 5, chance, false);
	}

	/** As malas que o acessório desenha (na carreta de bagagem, na esteira de porão). */
	private static Compartimento malas(double chance) {
		return new Compartimento("malas", "Malas", Zona.TODAS, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), 9, chance, false);
	}

	/** O contêiner de porão (o LD3: o solto, a PECA, e o da carreta). */
	private static Compartimento conteinerDePorao() {
		return new Compartimento("conteiner", "Contêiner", Zona.TODAS, TabelasDoLoot.Veiculo.BAGAGEIRO.tabela(), 18, 0.40, false);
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
