package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Põe os carros no mundo (M4a), chunk a chunk, depois das estradas e dos prédios (o gancho
 * Estrada.DEPOIS das Ruínas): os das estradas (Frota), os dos estacionamentos e dos postos (Vagas) e o da
 * frente dos prédios (NaFrente).
 * Cada chunk põe só os blocos dele: o do meio do carro (com a ficha) e os pedaços; assim o carro sai
 * inteiro, gere-se primeiro o chunk que for. Um pedaço só entra onde há ar, planta ou entulho (não
 * derruba poste nem muro); o do meio entra sempre.
 */
public final class Estacionar implements Estrada.DepoisDasRuinas {
	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Carro> carros = new ArrayList<>(Frota.perto(rodovias, x0, z0, x0 + 15, z0 + 15));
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
			}
		}
		if (carros.isEmpty()) {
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
		return fez;
	}

	/** É um bloco da via (o trilho, o da curva, o embutido na pista, o para-choque)? A célula do meio do carro não o apaga. */
	private static boolean doTrilho(BlockState estado) {
		return estado.is(BlocosRuinas.TRILHO) || estado.is(BlocosRuinas.TRILHO_NA_CURVA) || estado.is(BlocosRuinas.TRILHO_NA_PASSAGEM)
				|| estado.is(BlocosRuinas.PARA_CHOQUE);
	}

	/** Dá para pôr um pedaço do carro aqui? (ar, planta, entulho ou a laje de entulho) */
	private static boolean livre(BlockState estado) {
		return estado.isAir() || estado.canBeReplaced() || estado.is(BlocosRuinas.ENTULHO) || estado.is(BlocosRuinas.LAJE_DE_ENTULHO);
	}
}
