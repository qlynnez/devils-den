package com.devilsden.criaturas.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * O ESTADO QUE UMA BUSCA DE CAMINHO MUDA NA NAVEGAÇÃO (21/11/2026, o pedido do integrador depois do 11º expresso; a família V-f, a sonda do
 * abrigo): o {@code PathNavigation.createPath} acha o caminho e, mesmo sem andar, troca o alvo do caminho, o alcance e o relógio de travado
 * ({@code PathNavigation.java:154-158} e {@code resetStuckTimeout}, :317-322). A sonda ({@code MetasDoAbrigo.sondar}) guarda os seis antes da
 * busca e os repõe depois. Só a leitura e a escrita dos campos: nenhuma lógica do jogo muda aqui.
 */
@Mixin(PathNavigation.class)
public interface EstadoDoCaminhoAcessor {
	@Accessor("targetPos")
	void devilsden$setTargetPos(@Nullable BlockPos alvo);

	@Accessor("reachRange")
	int devilsden$getReachRange();

	@Accessor("reachRange")
	void devilsden$setReachRange(int alcance);

	@Accessor("timeoutCachedNode")
	Vec3i devilsden$getTimeoutCachedNode();

	@Accessor("timeoutCachedNode")
	void devilsden$setTimeoutCachedNode(Vec3i no);

	@Accessor("timeoutTimer")
	long devilsden$getTimeoutTimer();

	@Accessor("timeoutTimer")
	void devilsden$setTimeoutTimer(long tiques);

	@Accessor("timeoutLimit")
	double devilsden$getTimeoutLimit();

	@Accessor("timeoutLimit")
	void devilsden$setTimeoutLimit(double limite);

	@Accessor("isStuck")
	boolean devilsden$getIsStuck();

	@Accessor("isStuck")
	void devilsden$setIsStuck(boolean travada);
}
