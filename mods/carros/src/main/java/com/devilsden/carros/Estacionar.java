package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.BlocosDaLogistica;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Põe os carros no mundo (M4a), chunk a chunk, depois das estradas e dos prédios (o gancho
 * Estrada.DEPOIS das Ruínas): os das estradas (Frota), os da rotatória do centro da metrópole (NaRotatoria, 07/10/2026), os
 * dos estacionamentos e dos postos (Vagas) e o da frente dos prédios (NaFrente).
 * Cada chunk põe só os blocos dele: o do meio do carro (com a ficha) e os pedaços; assim o carro sai
 * inteiro, gere-se primeiro o chunk que for. Um pedaço só entra onde há ar, planta ou entulho (não
 * derruba poste nem muro); o do meio entra sempre.
 * Desde o M4A1b, depois dos carros, os TRENS E AS MÁQUINAS (Composicoes: a ficha e o Mecanismo). O trem é a exceção que
 * fica EM CIMA da via (o NoTrilho é dos carros): o chão dele é o topo do trilho, e a célula mais baixa da coluna do meio cai
 * no bloco do trilho (o trilho do pátio fica no nível 0, com o topo 3 px acima do bloco de baixo). O bloco do meio dele vai
 * na célula MAIS BAIXA LIVRE da coluna do meio (ar, planta, entulho ou um pedaço de outro veículo), ou, sem nenhuma livre (o
 * veículo baixo deitado), na camada do lastro ou do cascalho debaixo dele: nunca apaga o trilho, o cais nem o carro que já
 * estava ali. A ficha guarda o meio em relação ao bloco: o desenho não muda.
 * Desde o M4A1c, por fim, OS TRENS PARADOS DO METRÔ (VagoesDoMetro): debaixo da terra, no túnel e nas estações que o
 * ObrasDoMetro acabou de fazer neste chunk (o metrô vem antes dos ganchos DEPOIS, no Estrada.place); o mesmo jeito dos trens
 * da ferrovia (o bloco do meio na célula mais baixa livre da coluna do meio: nunca no trilho, na plataforma nem no concreto).
 * Os carros da rua nunca descem ao metrô (a Frota só conhece as ruas), e os vagões do metrô só existem nele.
 * Desde o ajuste do M4A1 (07/10/2026), também OS VEÍCULOS DO PÁTIO DO AEROPORTO (NoAeroporto: o caminhão da escada, com a escada
 * no Mecanismo, o trator e as carretas de bagagem) e AS PALETEIRAS dos terminais de carga e dos mercados (Paleteiras), do mesmo
 * jeito que os trens: o bloco do meio na célula mais baixa livre da coluna do meio, os pedaços só onde está livre.
 * Desde o M4A2e2 (08/10/2026), OS AVIÕES DOS AEROPORTOS (Avioes, antes dos veículos do pátio): cada seção só nas células que são dela
 * (o Grupo: um dono por célula), as peças soltas como os veículos, e por último o chão queimado das cenas com fogo (o concreto
 * queimado no pavimento, o chão queimado na terra: os blocos do aeroporto, só no bloco de cima firme que não é de veículo) e os blocos
 * miúdos (a mala e a chapa retorcida: só na célula livre, em cima de bloco firme).
 * Desde o M4A2h-d (10/10/2026), A QUEDA DE AVIÃO DENTRO DA METRÓPOLE (QuedasNaMetropole): o FILTRO ÚNICO tira das listas de antes (a
 * Frota, a rotatória, as vagas, a frente dos prédios, as paleteiras) todo veículo no núcleo, num monte, no voo baixo ou na asa baixa da
 * queda, ou encostado no avião ou num jogado; o avião vai no laço dos aviões, os carros jogados depois das paleteiras e os montes de
 * meio cobrir por último. Na cidade sem a queda (e fora dela), nada muda.
 * Desde 16/10/2026, AS PEÇAS SOLTAS (JuntoDosCarros: a roda, a porta, o capô, o para-choque e as miudezas junto dos carros, o pneu do
 * acostamento e as pilhas de pneus dos postos), depois de todos os veículos do chunk: cada uma de um chunk só, no chão de um topo só, nas
 * células livres. Os carros não mudam (as peças são acréscimo).
 * Desde a atualização de variação (17/10/2026, a frente 1V; o plano da variação §5.2): o DECORADOR (Variacoes.aplicar: a bagagem no teto, a
 * bicicleta em cima, a moto na caçamba, o baú de entrega) na Frota, na rotatória e nas vagas, depois de elas saírem como antes; o CAMINHÃO DE
 * LIXO (NaColeta) no meio-fio das ruas de comércio; o FILTRO ÚNICO DA COLETA (a crítica do plano, ponto 8: todo veículo de antes cuja pegada
 * encosta numa lixeira ou caçamba do PontosDeColeta sai, junto do filtro da queda); o que caiu dos virados (Variacoes.caidos) com as peças; e a
 * CARGA espalhada (Carga: as malas, os tambores e os pallets) no passo dos miúdos, por último.
 */
public final class Estacionar implements Estrada.DepoisDasRuinas {
	/**
	 * Os veículos de antes do chunk (os carros e as paleteiras), já sem os que a queda na metrópole e a coleta engolem; e, desde a atualização
	 * de variação (17/10/2026), os que têm uma VARIAÇÃO (os decorados da Frota, da rotatória e das vagas com a variação, e os caminhões de lixo):
	 * a carga deles (Carga) e o que caiu (Variacoes.caidos) saem daqui; a decoração lê as manchas pela Carga.
	 */
	public record DeAntes(List<Carro> carros, List<Paleteiras.Paleteira> paleteiras, List<Carro> comVariacao, Map<Carro, Mecanismo> poses,
			List<NaMineradora3C.Pneu> pneus, List<Miudos2C.Miudo> miudos3C) {
		public DeAntes(List<Carro> carros, List<Paleteiras.Paleteira> paleteiras, List<Carro> comVariacao) {
			this(carros, paleteiras, comVariacao, Map.of(), List.of(), List.of());
		}

		/** A pose (a base 9) do veículo: a da 3C, ou o repouso. */
		public Mecanismo pose(Carro c) {
			Mecanismo m = this.poses.get(c);
			return m == null ? Mecanismo.REPOUSO : m;
		}
	}

	/**
	 * OS VEÍCULOS DE ANTES do chunk de (x0, z0), na ordem em que o construir os põe: a Frota das estradas, a rotatória, as vagas dos
	 * estacionamentos e dos postos, a frente dos prédios, e as paleteiras dos terminais e dos mercados; e o FILTRO ÚNICO da queda na
	 * metrópole (M4A2h-d: QuedasNaMetropole.engole) tirando deles todo veículo no núcleo, num monte, no voo baixo, na asa baixa, no avião
	 * ou num jogado das quedas de 'metropole' (NoChunk.NADA: nenhuma, e nada sai). Conta pura: o construir e o teste do filtro
	 * (QuedasNaMetropoleTest.nenhumCarroDeAntesNaFaixa) chamam esta mesma (⛑ 10/10/2026, a revisão: o teste refazia as listas numa cópia,
	 * e o filtro podia sair daqui com ele verde).
	 */
	public static DeAntes veiculosDoChunk(Rodovias rodovias, int x0, int z0, QuedasNaMetropole.NoChunk metropole) {
		return veiculosDoChunk(rodovias, x0, z0, metropole, true);
	}

	/**
	 * O mesmo; 'coleta': com o filtro da coleta (as provas dos testes tiram: o desvio dos pontos de coleta é a costura com a frente do lixo, e
	 * a prova de que o resto não mudou não pode depender dela).
	 */
	static DeAntes veiculosDoChunk(Rodovias rodovias, int x0, int z0, QuedasNaMetropole.NoChunk metropole, boolean coleta) {
		// a Frota, a rotatória e as vagas saem como antes e passam pelo decorador das variações (a atualização de variação, 17/10/2026); os
		// outros lugares (a frente dos prédios, a oficina, o presídio, os bloqueios) não passam
		Set<Carro> doDecorador = Collections.newSetFromMap(new IdentityHashMap<>());
		// a frente 3C: as poses da base 9 de cada veículo e os pneus gigantes ao lado
		Map<Carro, Mecanismo> poses = new java.util.HashMap<>();
		List<NaMineradora3C.Pneu> pneus = new ArrayList<>();
		List<Miudos2C.Miudo> miudos3C = new ArrayList<>();
		List<Carro> carros = new ArrayList<>(decorar(Frota.perto(rodovias, x0, z0, x0 + 15, z0 + 15), doDecorador));
		// os do anel da rotatória do centro da metrópole e o que bateu na ilha (07/10/2026)
		carros.addAll(decorar(NaRotatoria.perto(rodovias, x0, z0, x0 + 15, z0 + 15), doDecorador));
		// as viaturas e a fila dos bloqueios policiais (M4A3): passam pelo filtro único da queda, como os outros
		// a frente 2C (30/10/2026): o CAMBURÃO no lugar de 1 em 4 viaturas dos bloqueios (Camburoes: a lista do bloqueio inteiro, com a troca; sem
		// a 2C, a mesma do NoBloqueio)
		carros.addAll(Camburoes.dosBloqueiosPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// as paleteiras (o ajuste do M4A1): as dos terminais de carga e, no laço dos prédios, as dos mercados
		List<Paleteiras.Paleteira> paleteiras = new ArrayList<>(Paleteiras.dosTerminaisPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// os dos estacionamentos e dos postos que encostam no chunk (o carro não passa da cerca do lote)
		for (Planta planta : rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (Vagas.temCarros(p.tipo()) && p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					carros.addAll(decorar(Vagas.doPredio(p, () -> rodovias.volume(p, planta.explosoes())), doDecorador));
				}
				// o veículo na frente do prédio (a viatura na delegacia...): no meio-fio, a até 12 blocos da fachada
				if (NaFrente.temCarros(p.tipo()) && p.encosta(x0, z0, x0 + 15, z0 + 15, 12 + TipoDeCarro.ALCANCE_DA_RUA)) {
					List<Carro> daFrente = NaFrente.doPredio(rodovias, p);
					// a frente 2C (30/10/2026): o camburão na frente da delegacia; a ambulância de caixa, a marquise e o socorro do hospital
					if (p.tipo() == Predio.Tipo.DELEGACIA) {
						daFrente = Camburoes.daFrente(rodovias, p, daFrente);
					} else if (p.tipo() == Predio.Tipo.HOSPITAL) {
						daFrente = NoHospital.doPredio(rodovias, planta, p, daFrente).veiculos();
					}
					carros.addAll(daFrente);
				}
				// o ônibus de presos e as viaturas no pátio do presídio (M4A3); desde 16/10/2026, fora da cidade, também as viaturas do bloqueio
				// e os carros largados na esplanada dele
				if (p.tipo() == Predio.Tipo.PRESIDIO && p.encosta(x0, z0, x0 + 15, z0 + 15, TipoDeCarro.ALCANCE_DA_RUA)) {
					java.util.function.Supplier<com.devilsden.ruinas.cidade.Volume> desenho = () -> rodovias.volume(p, planta.explosoes());
					// a frente 2C (30/10/2026): o camburão no lugar de 25% das viaturas do presídio
					for (Carro c : Camburoes.doPresidio(rodovias, planta, p, desenho, NoPresidio.doPredio(planta, p, desenho))) {
						int a = TipoDeCarro.ALCANCE_DA_RUA;
						if (c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1) {
							carros.add(c);
						}
					}
				}
				// os carros desmontados da oficina mecânica (16/10/2026): em cima do fosso, entre as colunas do elevador e no pátio da frente
				if (p.tipo() == Predio.Tipo.OFICINA && p.encosta(x0, z0, x0 + 15, z0 + 15, TipoDeCarro.ALCANCE_DA_RUA)) {
					for (Carro c : NaOficina.doPredio(p, () -> rodovias.volume(p, planta.explosoes()))) {
						int a = TipoDeCarro.ALCANCE_DA_RUA;
						if (c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1) {
							carros.add(c);
						}
					}
				}
				if (p.tipo() == Predio.Tipo.MERCADO && p.encosta(x0, z0, x0 + 15, z0 + 15, 4)) {
					paleteiras.addAll(Paleteiras.doMercadoPerto(p, () -> rodovias.volume(p, planta.explosoes()), x0, z0, x0 + 15, z0 + 15));
				}
			}
		}
		// o caminhão de lixo no meio-fio das ruas de comércio (a atualização de variação, 17/10/2026): passa pelos filtros, como os outros
		carros.addAll(NaColeta.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// a decoração parte 3 (18/10/2026, a frente 1C; o plano-onda1 §4.3), cada um num sorteio à parte (nada de antes muda): o CARRO PARTIDO AO
		// MEIO (o sedã da rodovia que parte sai e as duas metades entram), as MOTOS DA POLÍCIA (a frente da delegacia, os bloqueios, o pátio do
		// presídio), os PATINETES e as motos da polícia da CALÇADA da metrópole, o CAMINHÃO FORA DE ESTRADA da mina e o CAMINHÃO DE LIXO do
		// aterro; passam pelos filtros, como os outros
		if (!SEM_A_PARTE_3.get()) {
			CarroPartido.Troca troca = CarroPartido.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
			if (!troca.partidos().isEmpty()) {
				carros.removeIf(c -> c.tipo() == TipoDeCarro.SEDA && troca.partidos().contains(c.semente()));
				carros.addAll(troca.metades());
			}
			carros.addAll(MotosDaPolicia.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
			carros.addAll(NaCalcada.parte3Perto(rodovias, x0, z0, x0 + 15, z0 + 15));
			carros.addAll(NaMineradora.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
			carros.addAll(NoAterroSanitario.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
			// a frente 2C (30/10/2026; a RegraDa2C): o RESGATE INTERROMPIDO na rodovia (o carro batido de frente sai e entra o do teto cortado com a
			// cena: o teto, as portas, o caminhão), o PÁTIO DE APREENSÃO da delegacia, o CAMINHÃO NA BAIA e o CARRO DE TREINO do quartel; passam
			// pelos filtros, como os outros
			if (RegraDa2C.ativa()) {
				Resgates.Troca resgates = Resgates.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
				if (!resgates.saem().isEmpty()) {
					carros.removeIf(c -> (c.tipo() == TipoDeCarro.HATCH || c.tipo() == TipoDeCarro.SEDA) && resgates.saem().contains(c.semente()));
				}
				carros.addAll(resgates.veiculos());
				carros.addAll(NoPatioDaDelegacia.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
				carros.addAll(NoQuartel.perto(rodovias, x0, z0, x0 + 15, z0 + 15).veiculos());
			}
			// a frente 3C (31/10/2026; a RegraDa3C): as MÁQUINAS DA MINA (a escavadeira e a pá carregadeira, com a pose da base 9), o fora de
			// estrada de antes com a caçamba basculada e o sem pneu com o calço (a troca no lugar), os pneus gigantes ao lado; passam pelos
			// filtros, como os outros
			if (RegraDa3C.ativa()) {
				Veiculos3C.noChunk(rodovias, x0, z0, carros, poses, pneus, miudos3C);
			}
			// a frente 4C (05/11/2026; a RegraDa4C): as TROCAS NO LUGAR (a viatura com os acessórios, as persianas abertas do caminhão de
			// bombeiro, o auto-resgate do resgate na rodovia) e os veículos NOVOS dos quartéis, do aeroporto, da mina e da calçada (Veiculos4C),
			// com as poses da base 9 e os miúdos; passam pelos filtros, como os outros
			if (RegraDa4C.ativa()) {
				Veiculos4C.noChunk(rodovias, x0, z0, carros, poses, miudos3C);
			}
			// a 2ª parte da 4C (10/11/2026; a RegraDa4C2): os cortes das frentes de antes (a ambulância de caixa na rua, os tambores do carro de
			// treino, a bicicleta infantil na praça, o carro no hidrante torto: Veiculos4C2); passam pelos filtros, como os outros
			if (RegraDa4C2.ativa()) {
				Veiculos4C2.noChunk(rodovias, x0, z0, carros, poses, miudos3C);
				// o fora de estrada na oficina da mina (12/11/2026; OficinaDaMina4C2): sem os pneus de trás, nos cavaletes (a troca no lugar)
				OficinaDaMina4C2.noChunk(rodovias, x0, z0, carros, poses);
				// as peças da 2ª parte (Pecas4C2): a van do socorro com o armário aberto (no lugar) e a pilha de patinetes na calçada
				Pecas4C2.noChunk(rodovias, x0, z0, carros);
				// as estações dos compartilhados (12/11/2026; Compartilhados4C2): a bicicleta da frota na garra da doca, os patinetes da zona, a largada
				Compartilhados4C2.noChunk(rodovias, x0, z0, carros, poses);
				// o ônibus articulado (12/11/2026; Articulados): as duas caixas no lugar do ônibus da rua da metrópole, a sanfona na pose da de trás
				Articulados.noChunk(rodovias, x0, z0, carros, poses);
				// a seção I (13/11/2026; os contratos da 4R): o helicóptero de resgate no heliponto do hospital e o carro e a bicicleta na garagem da casa
				Helipontos4C2.noChunk(rodovias, x0, z0, carros);
				Garagens4C2.noChunk(rodovias, x0, z0, carros);
				// a seção H (13/11/2026; o contrato Rua4R.fitasDePregos): o carro da fila parado em cima da fita de pregos, as rodas no aro (CarroNaFita)
				CarroNaFita.noChunk(rodovias, x0, z0, carros);
			}
		}
		// a queda de avião dentro da metrópole (M4A2h-d): o FILTRO ÚNICO tira todo veículo de antes (a Frota, a rotatória, as vagas, a frente
		// dos prédios, as motos e as bicicletas, as paleteiras) que encosta no núcleo, num monte, no voo baixo, na asa baixa, no avião ou
		// num jogado. Sem a queda perto, nada muda
		if (!metropole.planos().isEmpty()) {
			carros.removeIf(metropole::engole);
			paleteiras.removeIf(p -> metropole.engole(p.carro()));
		}
		// o FILTRO ÚNICO DA COLETA (a atualização de variação, 17/10/2026; a crítica do plano, ponto 8): todo veículo de antes (a Frota com as
		// motos e as bicicletas da calçada, a rotatória, as vagas, a frente dos prédios, a oficina, o presídio, os bloqueios, as paleteiras)
		// cuja pegada encosta numa lixeira ou numa caçamba do PontosDeColeta (da frente do lixo) sai. Sem pontos perto, nada muda
		Set<Long> daColeta = coleta ? colunasDaColeta(rodovias, x0, z0) : Set.of();
		if (!daColeta.isEmpty()) {
			carros.removeIf(c -> encostaNaColeta(c, daColeta));
			paleteiras.removeIf(p -> encostaNaColeta(p.carro(), daColeta));
		}
		// a 2ª parte da 4C, a seção E (13/11/2026; PatinetesEncostados): o patinete da calçada encostado no poste ou na lixeira, no lugar dele;
		// depois dos dois filtros: a pegada do encostado na lixeira tem a coluna dela (o guidão no cesto), e a conta dele confere os outros pontos
		if (RegraDa4C2.ativa()) {
			PatinetesEncostados.noChunk(rodovias, x0, z0, carros);
		}
		List<Carro> comVariacao = new ArrayList<>();
		for (Carro c : carros) {
			if (c.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO || doDecorador.contains(c) && Variacoes.escolha(c) != null) {
				comVariacao.add(c);
			}
		}
		return new DeAntes(carros, paleteiras, comVariacao, poses.isEmpty() ? Map.of() : poses, pneus, miudos3C);
	}

	/** Está na regra de antes da parte 3 do Carros (a RegraDa2C lê: a 2C também fica de fora)? */
	static boolean semAParte3Agora() {
		return SEM_A_PARTE_3.get();
	}

	/** A regra de antes da decoração parte 3 (a frente 1C, 18/10/2026): o veiculosDoChunk sem os veículos dela (as provas dos testes). */
	private static final ThreadLocal<Boolean> SEM_A_PARTE_3 = ThreadLocal.withInitial(() -> false);

	/**
	 * A conta na REGRA DE ANTES DA PARTE 3: o veiculosDoChunk sem o carro partido, as motos da polícia, os patinetes, o fora de estrada e o
	 * caminhão do aterro (a prova do limite: as digitais dos veículos de antes dos chunks, as de antes).
	 */
	static <T> T semAParte3(java.util.function.Supplier<T> conta) {
		boolean antes = SEM_A_PARTE_3.get();
		SEM_A_PARTE_3.set(true);
		try {
			return conta.get();
		} finally {
			SEM_A_PARTE_3.set(antes);
		}
	}

	/** Os carros decorados (Variacoes.aplicar), guardados no conjunto dos que passaram pelo decorador (pela identidade). */
	private static List<Carro> decorar(List<Carro> deAntes, Set<Carro> doDecorador) {
		List<Carro> decorados = Variacoes.aplicar(deAntes);
		doDecorador.addAll(decorados);
		return decorados;
	}

	/** A chave da coluna (x, z) (os pontos de coleta e as pegadas). */
	static long coluna(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** As colunas dos pontos de coleta perto do chunk (a lixeira, a caçamba e o lado dela: NaColeta.colunas), ou vazio. */
	static Set<Long> colunasDaColeta(Rodovias rodovias, int x0, int z0) {
		int a = TipoDeCarro.ALCANCE + 1;
		List<PontosDeColeta.Ponto> pontos = PontosDeColeta.perto(rodovias, x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a);
		return pontos.isEmpty() ? Set.of() : NaColeta.colunas(pontos);
	}

	/** Alguma coluna da pegada do veículo é a de um ponto de coleta? */
	static boolean encostaNaColeta(Carro c, Set<Long> colunas) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (colunas.contains(coluna(cel.x(), cel.z()))) {
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		// a queda de avião dentro da metrópole (M4A2h-d): o avião vai no laço dos aviões; os jogados depois das paleteiras; os montes por
		// último; o filtro único fica no veiculosDoChunk
		QuedasNaMetropole.NoChunk metropole = QuedasNaMetropole.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		DeAntes deAntes = veiculosDoChunk(rodovias, x0, z0, metropole);
		List<Carro> carros = deAntes.carros();
		List<Paleteiras.Paleteira> paleteiras = deAntes.paleteiras();
		// os trens e as máquinas (M4A1b): depois dos carros, com o bloco do meio fora do trilho e do cais (Composicoes)
		List<NaFerrovia> daFerrovia = Composicoes.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		// a 2ª parte da 4C, a seção H (13/11/2026; AutoDeLinhaDoMetro): o auto de linha parado no túnel do metrô onde a 4R o marca, posto como os trens
		if (RegraDa4C2.ativa()) {
			daFerrovia = new ArrayList<>(daFerrovia);
			daFerrovia.addAll(AutoDeLinhaDoMetro.doChunk(rodovias, x0, z0));
		}
		// os trens parados do metrô (M4A1c): os das metrópoles que encostam no chunk (as mesmas do ObrasDoMetro)
		List<VagoesDoMetro.NoMetro> doMetro = VagoesDoMetro.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		// a frente 3C (31/10/2026): o vagão por dentro (os acessórios novos, num sorteio à parte de cada vagão)
		doMetro = VagoesDoMetro3C.dentro(doMetro);
		// os aviões dos aeroportos (M4A2e2): as seções, as peças soltas, os blocos miúdos e o chão queimado das cenas com fogo
		Avioes.NoChunk avioes = Avioes.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		// as quedas de avião fora dos aeroportos (M4A2f): junto com os aviões dos aeroportos; os montes de areia em volta, por último
		Quedas.NoChunk quedas = Quedas.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		avioes = quedas.junto(avioes);
		// os teco-tecos das pistas de terra perto das cidades sem aeroporto (M4A2g): somados aos dos aeroportos, o mesmo laço
		avioes = NasPistasDeTerra.somar(avioes, rodovias, x0, z0, x0 + 15, z0 + 15);
		// a queda de avião dentro da metrópole (M4A2h-d): o avião no laço dos aviões
		avioes = metropole.junto(avioes);
		// os veículos do pátio dos aeroportos (o ajuste do M4A1)
		List<NoAeroporto.NoPatio> doAeroporto = new ArrayList<>(NoAeroporto.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// a frente 2C (30/10/2026): o gerador de solo, o rebocador, a esteira de porão, a barra solta (o AtendimentoDeSolo) e os motores no berço
		// dos hangares (Destrocos2C), depois dos de hoje; os miúdos dela (os cones, as malas, o desencarcerador, a bolsa de resgate) por último
		doAeroporto.addAll(AtendimentoDeSolo.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// a frente 4C (05/11/2026): a carreta de contêiner no lugar da carreta de bagagem da fila (a mesma caixa) e o CCI do quartel do aeroporto e
		// do destroço (Aeroporto4C); sem a 4C, os de antes
		if (RegraDa4C.ativa()) {
			doAeroporto = new ArrayList<>(Aeroporto4C.noPatio(rodovias, doAeroporto, x0, z0));
		}
		// a 2ª parte da 4C (10/11/2026): a carreta tombada da cena largada, depois de todos (AtendimentoDeSolo.extrasDa4C2)
		if (RegraDa4C2.ativa()) {
			doAeroporto.addAll(AtendimentoDeSolo.perto4C2(rodovias, x0, z0, x0 + 15, z0 + 15));
		}
		List<Carro> dosHangares = Destrocos2C.hangaresPerto(rodovias, x0, z0, x0 + 15, z0 + 15);
		List<Miudos2C.Miudo> miudos2C = miudos2C(rodovias, x0, z0);
		// a frente 4C: os calços na roda do nariz e as caixas de isopor do pátio
		if (RegraDa4C.ativa()) {
			miudos2C.addAll(Aeroporto4C.miudosPerto(rodovias, x0, z0));
		}
		// a 2ª parte da 4C: a mesa e a cadeira da cena largada
		if (RegraDa4C2.ativa()) {
			miudos2C.addAll(AtendimentoDeSolo.miudosPerto4C2(rodovias, x0, z0, x0 + 15, z0 + 15));
			// a seção H (13/11/2026): os cones em volta do auto de linha do metrô, na passarela do túnel (AutoDeLinhaDoMetro)
			miudos2C.addAll(AutoDeLinhaDoMetro.conesDoChunk(rodovias, x0, z0));
		}
		// as peças soltas junto dos carros, os pneus do acostamento e as pilhas dos postos (16/10/2026, JuntoDosCarros): os candidatos
		// (a conta pura); quem entra se decide depois de todos os veículos do chunk postos (o noChunk, no fim)
		// os carros da oficina mecânica (16/10/2026) têm as peças dela (as rodas deitadas, o capô, as pilhas de pneus: NaOficina), não as da ficha
		List<JuntoDosCarros.Solta> pecasSoltas = JuntoDosCarros.candidatos(rodovias, x0, z0, NaOficina.foraDasOficinas(rodovias, x0, z0, carros));
		pecasSoltas.addAll(NaOficina.pecasPerto(rodovias, x0, z0));
		// a frente 3C (31/10/2026): a porta arrancada do carro-forte da rodovia, deitada atrás dele (o mundo escolhe o lugar que serve)
		if (RegraDa3C.ativa()) {
			pecasSoltas.addAll(Veiculos3C.pecasSoltas(rodovias, x0, z0));
		}
		// a 2ª parte da 4C (10/11/2026; Pecas4C2): a porta arrancada do xadrez atrás do camburão e os patinetes nos patamares do metrô
		if (RegraDa4C2.ativa()) {
			pecasSoltas.addAll(Pecas4C2.pecasSoltas(rodovias, x0, z0, carros));
		}
		// o que caiu dos virados com a bicicleta em cima ou a moto na caçamba (a atualização de variação, 17/10/2026): a bicicleta e a moto
		// deitadas do lado, postas como as peças
		for (Carro c : deAntes.comVariacao()) {
			pecasSoltas.addAll(Variacoes.caidos(c));
		}
		// a carga espalhada dos veículos com a variação (as malas, os tambores, os pallets: Carga), as do chunk; posta por último
		List<Carga.Peca> carga = Carga.doChunk(deAntes.comVariacao(), x0, z0);
		// a coleta (a crítica do plano, ponto 8): nenhuma peça nem carga numa coluna de lixeira ou de caçamba
		Set<Long> daColeta = colunasDaColeta(rodovias, x0, z0);
		if (!daColeta.isEmpty()) {
			pecasSoltas = semAColeta(pecasSoltas, daColeta);
			carga.removeIf(c -> daColeta.contains(coluna(c.x(), c.z())));
		}
		if (!metropole.planos().isEmpty()) {
			// ⛑ 16/10/2026 (a revisão): todos os lugares, não só o sorteado (a reserva também não cai na faixa da queda); tirar a peça inteira
			// num chunk só nunca a põe duas vezes (o noChunk para no primeiro lugar de outro chunk)
			pecasSoltas.removeIf(p -> p.lugares().stream().anyMatch(metropole::engole));
		}
		// a 2ª parte da 4C, a seção J (13/11/2026; LixaoDaVila4C2): as carcaças e a carroça sem roda do lixão da vila cujo chunk dono é este (o lixão
		// fica longe das ruas: o chunk dele quase nunca tem outro veículo, e o "nada a pôr" o pularia)
		List<LixaoDaVila4C2.Plano> doLixao = RegraDa4C2.ativa() ? LixaoDaVila4C2.doChunk(rodovias, x0, z0) : List.of();
		if (carros.isEmpty() && daFerrovia.isEmpty() && doMetro.isEmpty() && doAeroporto.isEmpty() && paleteiras.isEmpty() && avioes.vazio()
				&& dosHangares.isEmpty() && miudos2C.isEmpty()
				&& quedas.montes().isEmpty() && metropole.jogados().isEmpty() && metropole.montes().isEmpty() && pecasSoltas.isEmpty() && carga.isEmpty()
				&& doLixao.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Carro c : carros) {
			// ⛑ 13/11/2026 (a autoauditoria final da decoração parte 3, o item B.6; a volta do integrador): o que entra em cada célula sai da conta
			// pura do celulasDoCarro (o bloco do meio, as partes, a fita debaixo do carro), pelo que o mundo tem em cada célula
			WorldGenLevel mundo = level;
			for (Map.Entry<Pegada.Celula, Boolean> e : celulasDoCarro(c, x0, z0,
					k -> livre(mundo.getBlockState(new BlockPos(k.x(), k.y(), k.z()))),
					k -> doTrilho(mundo.getBlockState(new BlockPos(k.x(), k.y(), k.z()))),
					k -> mundo.getBlockState(new BlockPos(k.x(), k.y(), k.z())).is(com.devilsden.ruinas.BlocosDa4R.FITA_DE_PREGOS)).entrySet()) {
				Pegada.Celula cel = e.getKey();
				boolean mestre = e.getValue();
				pos.set(cel.x(), cel.y(), cel.z());
				BlockState estado = (mestre ? BlocosCarros.CARRO : BlocosCarros.PARTE).defaultBlockState().setValue(ParteDoCarro.ALTURA, cel.altura());
				level.setBlock(pos, estado, 2);
				if (mestre && level.getBlockEntity(pos) instanceof CarroBlockEntity be) {
					// a pose da base 9 (a frente 3C): a da máquina da mina, a do caminhão basculado; o repouso nos outros
					be.guardar(c, deAntes.pose(c));
					// a L2 da Alpha (20/11/2026): o plano do loot dos compartimentos, pela semente do mundo e a posição (nenhum sorteio daqui anda)
					be.planejarLoot(level.getSeed());
				}
				fez = true;
			}
			// a peça baixa da 2C sem célula na coluna do meio (deitada na meia laje da pista): o bloco do meio na célula de cima, a do ar
			Pegada.Celula meio = Pegada.temMeio(c) ? null : celulaDoMeio(c);
			if (meio != null && meio.x() >= x0 && meio.x() <= x0 + 15 && meio.z() >= z0 && meio.z() <= z0 + 15
					&& livre(level.getBlockState(pos.set(meio.x(), meio.y(), meio.z())))) {
				level.setBlock(pos, BlocosCarros.CARRO.defaultBlockState().setValue(ParteDoCarro.ALTURA, meio.altura()), 2);
				if (level.getBlockEntity(pos) instanceof CarroBlockEntity be) {
					be.guardar(c);
					be.planejarLoot(level.getSeed());
				}
				fez = true;
			}
		}
		for (NaFerrovia v : daFerrovia) {
			fez |= colocar(level, v.carro(), v.mecanismo(), x0, z0, pos);
		}
		for (VagoesDoMetro.NoMetro v : doMetro) {
			fez |= colocar(level, v.carro(), v.mecanismo(), x0, z0, pos);
		}
		// os aviões antes dos veículos do pátio (o plano do M4A2, 6.3): cada seção só nas células que são dela (o grupo)
		for (Avioes.Secao s : avioes.secoes()) {
			fez |= colocar(level, s.carro(), Mecanismo.REPOUSO, x0, z0, pos, s.grupo());
		}
		for (Avioes.PecaSolta p : avioes.pecas()) {
			fez |= colocar(level, p.carro(), Mecanismo.REPOUSO, x0, z0, pos);
		}
		for (NoAeroporto.NoPatio v : doAeroporto) {
			fez |= colocar(level, v.carro(), v.mecanismo(), x0, z0, pos);
		}
		for (Paleteiras.Paleteira v : paleteiras) {
			fez |= colocar(level, v.carro(), Mecanismo.REPOUSO, x0, z0, pos);
		}
		for (Carro c : dosHangares) {
			fez |= colocar(level, c, Mecanismo.REPOUSO, x0, z0, pos);
		}
		// os carros jogados da queda na metrópole (M4A2h-d): depois do avião, como os veículos do pátio
		for (Avioes.PecaSolta j : metropole.jogados()) {
			fez |= colocar(level, j.carro(), Mecanismo.REPOUSO, x0, z0, pos);
		}
		// as peças soltas (16/10/2026, JuntoDosCarros): depois de todos os veículos do chunk, só onde o chão é um só e as células estão
		// livres (o mundo responde: ChaoDoMundo); cada peça é de um chunk só
		for (Carro p : JuntoDosCarros.noChunk(pecasSoltas, carros, x0, z0, new ChaoDoMundo(level, x0, z0))) {
			fez |= colocar(level, p, Mecanismo.REPOUSO, x0, z0, pos);
		}
		// a 2ª parte da 4C, a seção J (13/11/2026; LixaoDaVila4C2): as carcaças, a de cima da pilha e a carroça sem roda do lixão no chão do mundo
		// (o primeiro lugar que serve; a de cima antes da de baixo) e as peças soltas delas, depois das de antes
		for (LixaoDaVila4C2.Posto p : LixaoDaVila4C2.noChunk(doLixao, carros, x0, z0, new ChaoDoMundo(level, x0, z0))) {
			fez |= colocar(level, p.carro(), p.mecanismo(), x0, z0, pos);
		}
		// o chão queimado das cenas com fogo (o do acidente é da planta) e, por último, os blocos miúdos
		fez |= queimar(level, avioes.queimar(), pos);
		fez |= miudos(level, avioes.miudos(), pos);
		fez |= carga(level, carga, pos);
		fez |= porMiudos2C(level, miudos2C, pos);
		fez |= porPneus(level, deAntes.pneus(), pos);
		// a 2ª parte da 4C (12/11/2026): os pneus gigantes de pé encostados na parede da oficina da mina (OficinaDaMina4C2)
		fez |= OficinaDaMina4C2.porPneus(level, rodovias, x0, z0, pos);
		fez |= porMiudos2C(level, deAntes.miudos3C(), pos);
		fez |= quedas.montes(level, pos);
		fez |= metropole.montes(level, pos);
		return fez;
	}

	/**
	 * O CHÃO QUEIMADO das cenas dos aviões com fogo (M4A2e2; a crítica do M4A2, 8): o bloco de cima da coluna vira o concreto queimado (o
	 * pavimento) ou o chão queimado (a terra), os blocos do aeroporto (BlocosDoAeroporto), só se ele está de pé (a face de cima firme) e não
	 * é de um veículo; as colunas vêm do Avioes (só as do chunk, só no chão que a conta conhece).
	 */
	private static boolean queimar(WorldGenLevel level, List<int[]> colunas, BlockPos.MutableBlockPos pos) {
		boolean fez = false;
		for (int[] c : colunas) {
			BlockState aqui = level.getBlockState(pos.set(c[0], c[1], c[2]));
			if (aqui.isAir() || aqui.is(BlocosCarros.CARRO) || aqui.is(BlocosCarros.PARTE) || !aqui.isFaceSturdy(level, pos, Direction.UP)) {
				continue;
			}
			level.setBlock(pos, (c[3] == 1 ? BlocosDoAeroporto.CONCRETO_QUEIMADO : BlocosDoAeroporto.CHAO_QUEIMADO).defaultBlockState(), 2);
			fez = true;
		}
		return fez;
	}

	/**
	 * Os BLOCOS MIÚDOS dos destroços (M4A2e2: a mala e a chapa retorcida, BlocoMiudo), por último: só onde a célula está livre (o ar, a
	 * planta: nunca um pedaço de veículo) e o bloco de baixo tem a face de cima firme (nada flutua).
	 */
	private static boolean miudos(WorldGenLevel level, List<Avioes.Miudo> miudos, BlockPos.MutableBlockPos pos) {
		boolean fez = false;
		for (Avioes.Miudo m : miudos) {
			BlockState aqui = level.getBlockState(pos.set(m.x(), m.y(), m.z()));
			if (!(aqui.isAir() || aqui.canBeReplaced()) || aqui.is(BlocosCarros.PARTE)) {
				continue;
			}
			BlockState baixo = level.getBlockState(pos.set(m.x(), m.y() - 1, m.z()));
			if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
				continue;
			}
			BlocoMiudo b = m.chapa() ? BlocosCarros.CHAPA_RETORCIDA : BlocosCarros.MALA;
			// a frente 2C (30/10/2026): metade das malas vira uma das novas e uma parte das chapas vira o carrinho de bordo, na mesma célula
			Miudos2C.Miudo novo = Destrocos2C.trocar(m);
			// a 2ª parte da 4C (12/11/2026): o carrinho de bordo em chão de areia, às vezes meio enterrado (CarrinhoEnterrado)
			novo = CarrinhoEnterrado.naAreia(novo, baixo);
			// a 2ª parte da 4C, a seção F (13/11/2026): a rígida nova às vezes rachada, a bolsa às vezes um estojo de violão (MalasDa4C2)
			novo = MalasDa4C2.trocar(novo);
			level.setBlock(pos.set(m.x(), m.y(), m.z()), novo != null ? Miudos2C.estado(novo) : b.estado(m.forma(), m.cor(), m.rumo()), 2);
			fez = true;
		}
		return fez;
	}

	/**
	 * A CARGA ESPALHADA dos veículos com a variação (a atualização de variação, 17/10/2026; Carga): a mala (o BlocoMiudo de hoje, na forma e na
	 * cor sorteadas), o tambor e o pallet das Ruínas; como os miúdos, só onde a célula está livre (o ar, a planta: nunca um pedaço de veículo) e o
	 * bloco de baixo tem a face de cima firme (nada flutua).
	 */
	private static boolean carga(WorldGenLevel level, List<Carga.Peca> pecas, BlockPos.MutableBlockPos pos) {
		boolean fez = false;
		for (Carga.Peca p : pecas) {
			BlockState aqui = level.getBlockState(pos.set(p.x(), p.y(), p.z()));
			if (!(aqui.isAir() || aqui.canBeReplaced()) || aqui.is(BlocosCarros.PARTE)) {
				continue;
			}
			BlockState baixo = level.getBlockState(pos.set(p.x(), p.y() - 1, p.z()));
			if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
				continue;
			}
			// a 2ª parte da 4C, a seção F (13/11/2026): a nova da 2C, às vezes rachada ou um estojo de violão (MalasDa4C2)
			Miudos2C.Miudo nova = MalasDa4C2.trocar(Destrocos2C.trocar(p));
			BlockState estado = nova != null ? Miudos2C.estado(nova) : switch (p.bloco()) {
				case MALA -> BlocosCarros.MALA.estado(p.forma(), p.cor(), p.rumo());
				case TAMBOR -> BlocosRuinas.TAMBOR.defaultBlockState();
				case PALLET -> BlocosDaLogistica.PALLET.defaultBlockState();
			};
			level.setBlock(pos.set(p.x(), p.y(), p.z()), estado, 2);
			fez = true;
		}
		return fez;
	}

	/**
	 * Os MIÚDOS DA FRENTE 2C que caem no chunk (30/10/2026): os do resgate na rodovia, os do quartel (o desencarcerador do treino), a bolsa do
	 * socorro do hospital e os do atendimento de solo (os cones, as malas debaixo do porão).
	 */
	static List<Miudos2C.Miudo> miudos2C(Rodovias rodovias, int x0, int z0) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return l;
		}
		l.addAll(Resgates.perto(rodovias, x0, z0, x0 + 15, z0 + 15).miudos());
		l.addAll(NoQuartel.perto(rodovias, x0, z0, x0 + 15, z0 + 15).miudos());
		l.addAll(NoHospital.miudosPerto(rodovias, x0, z0));
		l.addAll(AtendimentoDeSolo.miudosPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		return l;
	}

	/**
	 * O PNEU GIGANTE DEITADO da 3O ao lado do caminhão sem pneu e da pá sem uma roda (a frente 3C, 31/10/2026; o contrato da 3O,
	 * BlocosDaMineradora.PNEU_GIGANTE: o bloco de 4 partes, a variante é a parte, a forma 3 a 5 do deitado), como o NaMineradora3C achou: só na
	 * célula livre, com o chão de baixo firme.
	 */
	static boolean porPneus(WorldGenLevel level, List<NaMineradora3C.Pneu> pneus, BlockPos.MutableBlockPos pos) {
		boolean fez = false;
		for (NaMineradora3C.Pneu p : pneus) {
			BlockState aqui = level.getBlockState(pos.set(p.x(), p.y(), p.z()));
			if (!(aqui.isAir() || aqui.canBeReplaced()) || aqui.is(BlocosCarros.PARTE) || aqui.is(BlocosCarros.CARRO)) {
				continue;
			}
			if (!level.getBlockState(pos.set(p.x(), p.y() - 1, p.z())).isFaceSturdy(level, pos, Direction.UP)) {
				continue;
			}
			BlockState pneu = com.devilsden.ruinas.BlocosDaMineradora.PNEU_GIGANTE.defaultBlockState()
					.setValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING, Direction.NORTH)
					.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, p.forma())
					.setValue(com.devilsden.ruinas.bloco.PecaComVariante.VARIANTE, p.parte());
			level.setBlock(pos.set(p.x(), p.y(), p.z()), pneu, 2);
			fez = true;
		}
		return fez;
	}

	/** Os miúdos da 2C, como os de hoje: só na célula livre (o ar, a planta: nunca um pedaço de veículo), com a face de cima firme embaixo. */
	static boolean porMiudos2C(WorldGenLevel level, List<Miudos2C.Miudo> miudos, BlockPos.MutableBlockPos pos) {
		boolean fez = false;
		for (Miudos2C.Miudo m : miudos) {
			// ⛑ 30/10/2026 (a 3ª rodada de fotos da 2C: os pertences de um bloqueio na encosta, 3 das 9 malas no chão): a conta dá o y do lugar
			// (a pista, o pátio); fora dele o chão sobe e desce, e a mala procura a célula livre de chão firme a até 2 dele, a mais perto primeiro
			for (int dy : DESVIOS_DO_MIUDO) {
				int y = m.y() + dy;
				BlockState aqui = level.getBlockState(pos.set(m.x(), y, m.z()));
				if (!(aqui.isAir() || aqui.canBeReplaced()) || aqui.is(BlocosCarros.PARTE)) {
					continue;
				}
				BlockState baixo = level.getBlockState(pos.set(m.x(), y - 1, m.z()));
				if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
					continue;
				}
				// a 2ª parte da 4C, a seção F (13/11/2026): as malas do atendimento de solo e dos pertences do bloqueio, às vezes rachadas ou um
				// estojo de violão (MalasDa4C2: os outros miúdos não trocam)
				level.setBlock(pos.set(m.x(), y, m.z()), Miudos2C.estado(MalasDa4C2.trocar(m)), 2);
				fez = true;
				break;
			}
		}
		return fez;
	}

	/**
	 * O BLOCO DO MEIO que o mundo põe para o veículo (a ficha: o CarroBlockEntity, que desenha o modelo na altura do chão dele, o dy): a célula da
	 * coluna do meio (a de sempre, Pegada.celulas); ou, para a PEÇA da frente 2C que não tem célula nenhuma nessa coluna, a célula de cima, a do
	 * ar (Pegada.mestreY), com a altura 1. ⛑ 30/10/2026 (a revisão do integrador: o teto e as portas do resgate na rodovia não nasciam no jogo):
	 * a pista do jogo sobe em meia laje (o asfalto de baixo em y, a laje de cima até y + 0,5); a peça de 4 px deitada nela vai de y + 0,5 a y +
	 * 0,75, não chega à metade de célula nenhuma (Pegada.varrer: a célula conta da metade de baixo para cima) e ficava sem bloco do meio, e o
	 * construir não punha nada. A conta dos testes (o chão de mentira, inteiro) não tinha a meia laje. Null: o veículo não tem bloco do meio.
	 */
	static Pegada.Celula celulaDoMeio(Carro c) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (cel.x() == c.mestreX() && cel.z() == c.mestreZ() && cel.y() == c.mestreY()) {
				return cel;
			}
		}
		if (RegraDa2C.ativa() && c.tipo().categoria == TipoDeCarro.Categoria.PECA) {
			return new Pegada.Celula(c.mestreX(), c.mestreY(), c.mestreZ(), 1);
		}
		return null;
	}

	/**
	 * O QUE ENTRA EM CADA CÉLULA DO CARRO c no chunk (x0, z0): a célula e se ela leva o bloco do meio (o CARRO, com o desenho) ou uma parte
	 * (a PARTE), na ordem em que o construir põe; a célula que não está no mapa fica como está. A conta do laço do construir, pura (a
	 * autoauditoria final, B.6, a volta do integrador): 'livre', 'trilho' e 'fita' dizem o que o mundo tem em cada célula. A regra de antes:
	 * as partes só no livre; o bloco do meio sempre, menos em cima da via. O B.6: com a célula do meio em cima da FITA DE PREGOS, o bloco do
	 * meio sobe para a primeira célula de cima da coluna do meio (acimaDaFita) e a fita fica; no carro baixo (a célula de cima é a do ar, que
	 * não é dele), só se ela estiver livre: senão, o de antes (o bloco do meio na célula da fita). Nenhum carro fica sem o bloco do meio.
	 */
	static Map<Pegada.Celula, Boolean> celulasDoCarro(Carro c, int x0, int z0, java.util.function.Predicate<Pegada.Celula> livre,
			java.util.function.Predicate<Pegada.Celula> trilho, java.util.function.Predicate<Pegada.Celula> fita) {
		Map<Pegada.Celula, Boolean> saida = new java.util.LinkedHashMap<>();
		List<Pegada.Celula> celulas = Pegada.celulas(c);
		Pegada.Celula doMeio = new Pegada.Celula(c.mestreX(), c.mestreY(), c.mestreZ(), 0);
		Pegada.Celula acima = null;
		if (RegraDaAutoauditoria.ativa() && c.mestreX() >= x0 && c.mestreX() <= x0 + 15 && c.mestreZ() >= z0 && c.mestreZ() <= z0 + 15 && fita.test(doMeio)) {
			acima = acimaDaFita(c);
			// o carro baixo com a célula de cima ocupada: o de antes (nunca sem o bloco do meio)
			if (!celulas.contains(acima) && !livre.test(acima)) {
				acima = null;
			}
		}
		for (Pegada.Celula cel : celulas) {
			if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15) {
				continue;
			}
			boolean mestre = acima != null ? cel.equals(acima) : cel.x() == c.mestreX() && cel.y() == c.mestreY() && cel.z() == c.mestreZ();
			if (!mestre && !livre.test(cel)) {
				continue;
			}
			// a célula do meio entra sempre, menos em cima da via (M4A1a): o NoTrilho já tira esse carro da Frota; isto é a trava
			if (mestre && trilho.test(cel)) {
				continue;
			}
			saida.put(cel, mestre);
		}
		// a B.6: a célula de cima da fita que não é do carro (o carro baixo, a do ar livre) entra depois, como a peça baixa da 2C
		if (acima != null && !celulas.contains(acima)) {
			saida.put(acima, true);
		}
		return saida;
	}

	/**
	 * A célula do bloco do meio do carro cuja célula do meio está em cima da FITA DE PREGOS (a autoauditoria final, B.6): a primeira célula da
	 * coluna do meio acima dela (Pegada.celulas); no carro sem célula de cima (o baixo), a do ar de cima, com a altura 1 (nunca null: quem decide
	 * se ela entra é o celulasDoCarro, que volta ao de antes quando ela não está livre).
	 */
	static Pegada.Celula acimaDaFita(Carro c) {
		Pegada.Celula melhor = null;
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (cel.x() == c.mestreX() && cel.z() == c.mestreZ() && cel.y() > c.mestreY() && (melhor == null || cel.y() < melhor.y())) {
				melhor = cel;
			}
		}
		// o carro baixo (o hatch no aro: a célula de cima tem menos da metade dele) não tem célula acima na coluna do meio: a do ar de cima, com a
		// altura 1 (o jeito da peça baixa da 2C, o celulaDoMeio)
		return melhor != null ? melhor : new Pegada.Celula(c.mestreX(), c.mestreY() + 1, c.mestreZ(), 1);
	}

	/** Os desvios de altura que o miúdo da 2C tenta, do y da conta para fora. */
	private static final int[] DESVIOS_DO_MIUDO = {0, 1, -1, 2, -2};

	/** As peças sem os lugares que caem numa coluna de ponto de coleta (a peça sem nenhum lugar sai). */
	static List<JuntoDosCarros.Solta> semAColeta(List<JuntoDosCarros.Solta> pecas, Set<Long> daColeta) {
		List<JuntoDosCarros.Solta> saida = new ArrayList<>();
		for (JuntoDosCarros.Solta s : pecas) {
			List<Carro> lugares = new ArrayList<>(s.lugares());
			lugares.removeIf(c -> encostaNaColeta(c, daColeta));
			if (!lugares.isEmpty()) {
				saida.add(lugares.size() == s.lugares().size() ? s : new JuntoDosCarros.Solta(List.copyOf(lugares)));
			}
		}
		return saida;
	}

	/**
	 * O GRUPO de uma seção de avião (M4A2a): o meio do avião no mundo (a ficha guarda: a distância do desenho), a ordem da seção (o
	 * desempate do dono da célula) e as CÉLULAS que são dela (Montagem.donos: a crítica, 4; null: todas).
	 */
	public record Grupo(double[] centro, int ordem, Set<Long> celulas) {
	}

	/**
	 * Um veículo da ferrovia (ou um vagão do metrô) no chunk: os pedaços onde está livre e o bloco do meio na célula mais baixa
	 * livre da coluna do meio (ou num pedaço de outro veículo: o contêiner em cima da plataforma), com a ficha e o Mecanismo. A
	 * coluna do meio é de um chunk só, e o que já está nela (o trilho, o lastro, o cais, o metrô, os carros) foi posto antes,
	 * neste chunk: a conta não depende da ordem dos chunks.
	 */
	private static boolean colocar(WorldGenLevel level, Carro c, Mecanismo mecanismo, int x0, int z0, BlockPos.MutableBlockPos pos) {
		return colocar(level, c, mecanismo, x0, z0, pos, null);
	}

	/**
	 * O mesmo, para a seção de avião (M4A2a; público: o Avioes da parte e2 e a vitrine do devilsden_dev): só as células que são dela
	 * (o grupo; as outras são de uma seção vizinha) e o bloco do meio numa delas, com o meio do avião e a ordem na ficha. Sem grupo,
	 * todas as células (o de antes).
	 */
	public static boolean colocar(WorldGenLevel level, Carro c, Mecanismo mecanismo, int x0, int z0, BlockPos.MutableBlockPos pos, Grupo grupo) {
		List<Pegada.Celula> celulas = new ArrayList<>(Pegada.celulas(c));
		if (grupo != null && grupo.celulas() != null) {
			celulas.removeIf(cel -> !grupo.celulas().contains(Montagem.chave(cel.x(), cel.y(), cel.z())));
		}
		int mx = c.mestreX();
		int mz = c.mestreZ();
		boolean noChunk = mx >= x0 && mx <= x0 + 15 && mz >= z0 && mz <= z0 + 15;
		Pegada.Celula mestre = null;
		if (noChunk) {
			List<Pegada.Celula> daColuna = new ArrayList<>();
			for (Pegada.Celula cel : celulas) {
				if (cel.x() == mx && cel.z() == mz) {
					daColuna.add(cel);
				}
			}
			daColuna.sort((a, b) -> Integer.compare(a.y(), b.y()));
			for (Pegada.Celula cel : daColuna) {
				BlockState aqui = level.getBlockState(pos.set(cel.x(), cel.y(), cel.z()));
				if (livre(aqui) || aqui.is(BlocosCarros.PARTE)) {
					mestre = cel;
					break;
				}
			}
			// nenhuma livre (o veículo baixo deitado no lastro): a camada do lastro ou do cascalho debaixo dele (também o inclinado,
			// a beira da via desde 08/10/2026); nunca o trilho
			for (int i = 0; i < daColuna.size() && mestre == null; i++) {
				Pegada.Celula cel = daColuna.get(i);
				BlockState aqui = level.getBlockState(pos.set(cel.x(), cel.y(), cel.z()));
				if (aqui.is(BlocosRuinas.LASTRO) || aqui.is(BlocosRuinas.CASCALHO) || aqui.is(BlocosRuinas.LASTRO_INCLINADO)
						|| aqui.is(BlocosRuinas.CASCALHO_INCLINADO)) {
					mestre = cel;
				}
			}
		}
		boolean fez = false;
		for (Pegada.Celula cel : celulas) {
			if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15) {
				continue;
			}
			boolean eMestre = cel.equals(mestre);
			pos.set(cel.x(), cel.y(), cel.z());
			if (!eMestre && !livre(level.getBlockState(pos))) {
				continue;
			}
			BlockState estado = (eMestre ? BlocosCarros.CARRO : BlocosCarros.PARTE).defaultBlockState().setValue(ParteDoCarro.ALTURA, cel.altura());
			level.setBlock(pos, estado, 2);
			if (eMestre && level.getBlockEntity(pos) instanceof CarroBlockEntity be) {
				if (grupo != null) {
					be.guardar(c, mecanismo, grupo.centro(), grupo.ordem());
					be.planejarLoot(level.getSeed());
				} else {
					be.guardar(c, mecanismo);
					be.planejarLoot(level.getSeed());
				}
			}
			fez = true;
		}
		return fez;
	}

	/**
	 * O CHÃO DO MUNDO para as peças soltas (JuntoDosCarros.Chao), só no chunk de (x0, z0): o topo da coluna é o do primeiro bloco de cima
	 * para baixo que não é livre (o ar, a planta e o entulho ficam: a peça os toma), a partir de 2 acima da altura pedida e até 3 abaixo;
	 * ele precisa ter a forma de colisão cheia no chão (de canto a canto em x e em z, do pé dele para cima: o bloco inteiro, o meio bloco),
	 * e nunca ser de outro veículo. A célula livre da peça é só a do ar, da planta e do entulho (o cone e o cavalete do bloqueio ficam).
	 */
	private static final class ChaoDoMundo implements JuntoDosCarros.Chao {
		private final WorldGenLevel level;
		private final int x0;
		private final int z0;
		private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		ChaoDoMundo(WorldGenLevel level, int x0, int z0) {
			this.level = level;
			this.x0 = x0;
			this.z0 = z0;
		}

		@Override
		public double topo(int bx, int bz, double perto) {
			if (bx < this.x0 || bx > this.x0 + 15 || bz < this.z0 || bz > this.z0 + 15) {
				return Double.NaN;
			}
			int base = (int) Math.floor(perto);
			for (int y = base + 2; y >= base - 3; y--) {
				BlockState aqui = this.level.getBlockState(this.pos.set(bx, y, bz));
				if (livreParaPeca(aqui)) {
					continue;
				}
				if (aqui.is(BlocosCarros.CARRO) || aqui.is(BlocosCarros.PARTE)) {
					return Double.NaN;
				}
				VoxelShape forma = aqui.getCollisionShape(this.level, this.pos);
				if (forma.isEmpty()) {
					return Double.NaN;
				}
				AABB k = forma.bounds();
				if (k.minX > 0.01 || k.maxX < 0.99 || k.minZ > 0.01 || k.maxZ < 0.99 || k.minY > 0.01) {
					return Double.NaN;
				}
				// ⛑ 16/10/2026 (a revisão das peças): a caixa cheia não basta; a FACE DE CIMA tem de ser inteira (a escada, o caldeirão, o funil
				// e a cerca de canto a canto têm a caixa cheia e o topo vazado: a peça ficava no ar sobre o degrau de baixo)
				if (Shapes.joinIsNotEmpty(Shapes.box(0, k.maxY - 1.0E-3, 0, 1, k.maxY, 1), forma, BooleanOp.ONLY_FIRST)) {
					return Double.NaN;
				}
				return y + k.maxY;
			}
			return Double.NaN;
		}

		@Override
		public boolean livre(int x, int y, int z) {
			return livreParaPeca(this.level.getBlockState(this.pos.set(x, y, z)));
		}
	}

	/** A peça solta toma o ar, a planta e o entulho (não o cone, o cavalete e a barreira do bloqueio, como o carro). */
	private static boolean livreParaPeca(BlockState estado) {
		return estado.isAir() || estado.canBeReplaced() || estado.is(BlocosRuinas.ENTULHO) || estado.is(BlocosRuinas.LAJE_DE_ENTULHO);
	}

	/** É um bloco da via (o trilho, o da curva, o embutido na pista, o para-choque)? A célula do meio do carro não o apaga. */
	private static boolean doTrilho(BlockState estado) {
		return estado.is(BlocosRuinas.TRILHO) || estado.is(BlocosRuinas.TRILHO_NA_CURVA) || estado.is(BlocosRuinas.TRILHO_NA_PASSAGEM)
				|| estado.is(BlocosRuinas.PARA_CHOQUE);
	}

	/**
	 * Dá para pôr um pedaço do carro aqui? (ar, planta, entulho ou a laje de entulho; desde a revisão do M4A3, 16/10/2026, também o cone, o
	 * cavalete e a barreira do bloqueio policial: o NoBloqueioTest mediu 6 de 778 peças dentro de uma viatura ou de um carro da fila, que
	 * ficavam atravessando a lataria; agora o pedaço do carro toma o lugar delas)
	 */
	private static boolean livre(BlockState estado) {
		return estado.isAir() || estado.canBeReplaced() || estado.is(BlocosRuinas.ENTULHO) || estado.is(BlocosRuinas.LAJE_DE_ENTULHO)
				|| estado.is(BlocosDaPolicia.CONE) || estado.is(BlocosDaPolicia.CAVALETE) || estado.is(BlocosDaPolicia.BARREIRA);
	}
}
