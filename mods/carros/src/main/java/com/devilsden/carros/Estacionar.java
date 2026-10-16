package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Planta;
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
 */
public final class Estacionar implements Estrada.DepoisDasRuinas {
	/** Os veículos de antes do chunk (os carros e as paleteiras), já sem os que a queda na metrópole engole. */
	public record DeAntes(List<Carro> carros, List<Paleteiras.Paleteira> paleteiras) {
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
		List<Carro> carros = new ArrayList<>(Frota.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// os do anel da rotatória do centro da metrópole e o que bateu na ilha (07/10/2026)
		carros.addAll(NaRotatoria.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// as viaturas e a fila dos bloqueios policiais (M4A3): passam pelo filtro único da queda, como os outros
		carros.addAll(NoBloqueio.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// as paleteiras (o ajuste do M4A1): as dos terminais de carga e, no laço dos prédios, as dos mercados
		List<Paleteiras.Paleteira> paleteiras = new ArrayList<>(Paleteiras.dosTerminaisPerto(rodovias, x0, z0, x0 + 15, z0 + 15));
		// os dos estacionamentos e dos postos que encostam no chunk (o carro não passa da cerca do lote)
		for (Planta planta : rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Predio p : planta.predios()) {
				if (Vagas.temCarros(p.tipo()) && p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					carros.addAll(Vagas.doPredio(p, () -> rodovias.volume(p, planta.explosoes())));
				}
				// o veículo na frente do prédio (a viatura na delegacia...): no meio-fio, a até 12 blocos da fachada
				if (NaFrente.temCarros(p.tipo()) && p.encosta(x0, z0, x0 + 15, z0 + 15, 12 + TipoDeCarro.ALCANCE_DA_RUA)) {
					carros.addAll(NaFrente.doPredio(rodovias, p));
				}
				// o ônibus de presos e as viaturas no pátio do presídio (M4A3); desde 17/10/2026, fora da cidade, também as viaturas do bloqueio
				// e os carros largados na esplanada dele
				if (p.tipo() == Predio.Tipo.PRESIDIO && p.encosta(x0, z0, x0 + 15, z0 + 15, TipoDeCarro.ALCANCE_DA_RUA)) {
					for (Carro c : NoPresidio.doPredio(planta, p, () -> rodovias.volume(p, planta.explosoes()))) {
						int a = TipoDeCarro.ALCANCE_DA_RUA;
						if (c.x() >= x0 - a && c.x() <= x0 + 15 + a + 1 && c.z() >= z0 - a && c.z() <= z0 + 15 + a + 1) {
							carros.add(c);
						}
					}
				}
				// os carros desmontados da oficina mecânica (17/10/2026): em cima do fosso, entre as colunas do elevador e no pátio da frente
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
		// a queda de avião dentro da metrópole (M4A2h-d): o FILTRO ÚNICO tira todo veículo de antes (a Frota, a rotatória, as vagas, a frente
		// dos prédios, as motos e as bicicletas, as paleteiras) que encosta no núcleo, num monte, no voo baixo, na asa baixa, no avião ou
		// num jogado. Sem a queda perto, nada muda
		if (!metropole.planos().isEmpty()) {
			carros.removeIf(metropole::engole);
			paleteiras.removeIf(p -> metropole.engole(p.carro()));
		}
		return new DeAntes(carros, paleteiras);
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
		// os trens parados do metrô (M4A1c): os das metrópoles que encostam no chunk (as mesmas do ObrasDoMetro)
		List<VagoesDoMetro.NoMetro> doMetro = VagoesDoMetro.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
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
		List<NoAeroporto.NoPatio> doAeroporto = NoAeroporto.perto(rodovias, x0, z0, x0 + 15, z0 + 15);
		// as peças soltas junto dos carros, os pneus do acostamento e as pilhas dos postos (16/10/2026, JuntoDosCarros): os candidatos
		// (a conta pura); quem entra se decide depois de todos os veículos do chunk postos (o noChunk, no fim)
		// os carros da oficina mecânica (17/10/2026) têm as peças dela (as rodas deitadas, o capô, as pilhas de pneus: NaOficina), não as da ficha
		List<JuntoDosCarros.Solta> pecasSoltas = JuntoDosCarros.candidatos(rodovias, x0, z0, NaOficina.foraDasOficinas(rodovias, x0, z0, carros));
		pecasSoltas.addAll(NaOficina.pecasPerto(rodovias, x0, z0));
		if (!metropole.planos().isEmpty()) {
			// ⛑ 16/10/2026 (a revisão): todos os lugares, não só o sorteado (a reserva também não cai na faixa da queda); tirar a peça inteira
			// num chunk só nunca a põe duas vezes (o noChunk para no primeiro lugar de outro chunk)
			pecasSoltas.removeIf(p -> p.lugares().stream().anyMatch(metropole::engole));
		}
		if (carros.isEmpty() && daFerrovia.isEmpty() && doMetro.isEmpty() && doAeroporto.isEmpty() && paleteiras.isEmpty() && avioes.vazio()
				&& quedas.montes().isEmpty() && metropole.jogados().isEmpty() && metropole.montes().isEmpty() && pecasSoltas.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Carro c : carros) {
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				if (cel.x() < x0 || cel.x() > x0 + 15 || cel.z() < z0 || cel.z() > z0 + 15) {
					continue;
				}
				boolean mestre = cel.x() == c.mestreX() && cel.y() == c.mestreY() && cel.z() == c.mestreZ();
				pos.set(cel.x(), cel.y(), cel.z());
				if (!mestre && !livre(level.getBlockState(pos))) {
					continue;
				}
				// a célula do meio entra sempre, menos em cima da via (M4A1a): o NoTrilho já tira esse carro da Frota; isto é a trava
				if (mestre && doTrilho(level.getBlockState(pos))) {
					continue;
				}
				BlockState estado = (mestre ? BlocosCarros.CARRO : BlocosCarros.PARTE).defaultBlockState().setValue(ParteDoCarro.ALTURA, cel.altura());
				level.setBlock(pos, estado, 2);
				if (mestre && level.getBlockEntity(pos) instanceof CarroBlockEntity be) {
					be.guardar(c);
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
		// os carros jogados da queda na metrópole (M4A2h-d): depois do avião, como os veículos do pátio
		for (Avioes.PecaSolta j : metropole.jogados()) {
			fez |= colocar(level, j.carro(), Mecanismo.REPOUSO, x0, z0, pos);
		}
		// as peças soltas (16/10/2026, JuntoDosCarros): depois de todos os veículos do chunk, só onde o chão é um só e as células estão
		// livres (o mundo responde: ChaoDoMundo); cada peça é de um chunk só
		for (Carro p : JuntoDosCarros.noChunk(pecasSoltas, carros, x0, z0, new ChaoDoMundo(level, x0, z0))) {
			fez |= colocar(level, p, Mecanismo.REPOUSO, x0, z0, pos);
		}
		// o chão queimado das cenas com fogo (o do acidente é da planta) e, por último, os blocos miúdos
		fez |= queimar(level, avioes.queimar(), pos);
		fez |= miudos(level, avioes.miudos(), pos);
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
			level.setBlock(pos.set(m.x(), m.y(), m.z()), b.estado(m.forma(), m.cor(), m.rumo()), 2);
			fez = true;
		}
		return fez;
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
				} else {
					be.guardar(c, mecanismo);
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
