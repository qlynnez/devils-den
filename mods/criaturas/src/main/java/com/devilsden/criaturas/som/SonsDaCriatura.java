package com.devilsden.criaturas.som;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

/**
 * Os GANCHOS DO SOM da criatura (o contrato da V0 com a V6; a família V-som): as 3 camadas pela distância, a voz por genoma, o timbre como
 * chance, a silenciosa sem som até &lt; 8 blocos, os passos com o material do chão.
 * <p>
 * Na V0, o SILÊNCIO: todos devolvem null ou não fazem nada (a criatura ainda não tem som; o "hostile hurt" do jogo não toca). A V6 enche os
 * corpos e registra os {@code SoundEvent} no {@link #registrar()} (chamado no {@code onInitialize} do mod).
 */
public final class SonsDaCriatura {
	private SonsDaCriatura() {
	}

	/** O registro dos sons (o {@code sounds.json} do mod). Na V0, nada. */
	public static void registrar() {
	}

	/** O som de ambiente (o {@code getAmbientSound}). */
	@Nullable
	public static SoundEvent ambiente(CriaturaDoVirus criatura) {
		return null;
	}

	/** O som da pancada (o {@code getHurtSound}). */
	@Nullable
	public static SoundEvent ferida(CriaturaDoVirus criatura, DamageSource fonte) {
		return null;
	}

	/** O passo (o {@code playStepSound}): a V6 toca o passo pelo material do chão. */
	public static void passo(CriaturaDoVirus criatura, BlockPos pos, BlockState chao) {
	}

	/**
	 * Um evento de entidade nosso chegou ao CLIENTE (o {@code handleEntityEvent}: o bote, o grito, o giro, o levantar; os ids em
	 * {@code EventosDaCriatura}). A V6 toca o som dele aqui ({@code level.playLocalSound}); a V3 lê o mesmo evento na criatura
	 * ({@code CriaturaDoVirus.ultimoEvento()}).
	 */
	public static void evento(CriaturaDoVirus criatura, byte evento) {
	}
}
