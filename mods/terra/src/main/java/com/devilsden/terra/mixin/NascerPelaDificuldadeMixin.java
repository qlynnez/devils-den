package com.devilsden.terra.mixin;

import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.NascerDoMundo;
import com.devilsden.terra.ProtecaoDoInicio;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.ServerLevelData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O PONTO DO MUNDO NOVO PELA DIFICULDADE (a frente J1 dos ajustes da Alpha, 26/11/2026). O jogo escolhe o ponto de nascer no
 * MinecraftServer.setInitialSpawn (private static, só no mundo novo: o createLevels o chama quando o level.dat não está inicializado),
 * perto de (0,0) pelo clima e por uma espiral de chunks até o chão firme; ali as grades das Ruínas não garantem cidade nenhuma (a
 * metrópole mais perto fica, na mediana, a 4,0 km: o escopo, G1). Aqui, no HEAD e cancelável:
 * <ul>
 * <li>só no mundo do Devils Den (o terreno ermo) e fora do mundo de depuração;</li>
 * <li>a escolha do NascerDoMundo (as Ruínas) diz os pés; nula, ausente ou com erro, segue o caminho do jogo;</li>
 * <li>grava o ponto e põe a regra spawnRadius em 0, só se ela estiver no padrão (10): sem isso, o jogo espalha o jogador por 10 blocos e,
 * em cada coluna, o põe no bloco mais alto (o telhado, o topo do poste); com 0, o 1º nascer e todo renascer sem cama caem no ponto.</li>
 * </ul>
 * O Baú bônus fica sem efeito como sempre (o bonus_chest.json do Devils Den é no_op). Um save existente nunca passa por aqui.
 */
@Mixin(MinecraftServer.class)
public abstract class NascerPelaDificuldadeMixin {
	/** O padrão do jogo da regra spawnRadius. */
	private static final int RAIO_PADRAO = 10;

	@Inject(method = "setInitialSpawn", at = @At("HEAD"), cancellable = true)
	private static void devilsden$nascerPelaDificuldade(ServerLevel level, ServerLevelData dados, boolean bauBonus, boolean depuracao,
			CallbackInfo ci) {
		if (depuracao || !DevilsDenTerra.ehMundoDevilsDen(level)) {
			return;
		}
		// a bolha dos 100 blocos (o Topo do Nether, etapa 2): marcada aqui, antes da escolha, para valer nos dois ramos (o ponto escolhido e o
		// caminho do jogo); o setInitialSpawn só roda no mundo novo, e o ci.cancel() abaixo impediria um TAIL
		ProtecaoDoInicio.marcar(level);
		NascerDoMundo.Escolha escolha = NascerDoMundo.escolha();
		if (escolha == null) {
			return;
		}
		NascerDoMundo.Ponto ponto;
		try {
			ponto = escolha.escolher(level);
		} catch (RuntimeException e) {
			DevilsDenTerra.LOGGER.error("[nascer] a escolha do ponto falhou: segue o caminho do jogo", e);
			return;
		}
		if (ponto == null) {
			return;
		}
		dados.setSpawn(ponto.pes(), ponto.angulo());
		GameRules.IntegerValue raio = level.getGameRules().getRule(GameRules.RULE_SPAWN_RADIUS);
		if (raio.get() == RAIO_PADRAO) {
			raio.set(0, level.getServer());
		}
		ci.cancel();
	}
}
