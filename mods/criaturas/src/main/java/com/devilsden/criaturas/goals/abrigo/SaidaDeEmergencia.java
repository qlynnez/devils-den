package com.devilsden.criaturas.goals.abrigo;

import java.util.EnumSet;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.FontesDeCalor;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/**
 * A SAÍDA DE EMERGÊNCIA (a V4, pacote 2; o plano da Alpha, 2.1 "A noite como jogo" 12: "presa por mais de ~2 s sem avançar para o alvo, ela
 * se enterra e sai a 16-24 blocos, fora da vista"). PRESA é: o caminho dela andando (a navegação tem para onde ir), e em {@link #PRESA}
 * tiques ela não chegou 0,5 bloco mais perto do alvo nem saiu 1 bloco do lugar. Não conta: parada de propósito (roendo, na borda do raio da
 * fogueira, no fim do caminho que não chega), atordoada, se enterrando. A medida (os tiques presa) fica no {@link EstadoDoAbrigo} para a V5
 * (o tempo presa nos interiores densos). Prioridade 1; uma vez só (o enterrar segue sozinho).
 */
public class SaidaDeEmergencia extends Goal {
	/** Presa por 2 s. */
	public static final int PRESA = 40;
	public static final int LONGE_MIN = 16;
	public static final int LONGE_MAX = 24;
	/** Quanto tempo sumida antes de sair longe. */
	public static final int SUMIDA = 30;

	private final CriaturaDoVirus c;
	private final EstadoDoAbrigo estado;
	private long marco = Long.MIN_VALUE;
	private double distanciaNoMarco;
	private Vec3 lugarNoMarco = Vec3.ZERO;

	public SaidaDeEmergencia(CriaturaDoVirus c, EstadoDoAbrigo estado) {
		this.c = c;
		this.estado = estado;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
	}

	@Override
	public boolean canUse() {
		long agora = this.c.level().getGameTime();
		LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
		if (alvo == null || !MetasDoAbrigo.cacando(this.c) || PonteDaEntidade.enterrando(this.c) || !this.andando()) {
			this.marco = Long.MIN_VALUE;
			return false;
		}
		double d = this.c.distanceTo(alvo);
		Vec3 aqui = this.c.position();
		if (this.marco == Long.MIN_VALUE || d < this.distanciaNoMarco - 0.5 || aqui.distanceToSqr(this.lugarNoMarco) > 1.0) {
			this.marco = agora;
			this.distanciaNoMarco = d;
			this.lugarNoMarco = aqui;
			return false;
		}
		if (agora - this.marco < PRESA) {
			return false;
		}
		this.estado.tiquesPresa += agora - this.marco;
		this.marco = Long.MIN_VALUE;
		return true;
	}

	/** O caminho dela anda: há para onde ir (o fim a mais de 1,5 bloco), e ela não está na borda do raio de uma fogueira acesa. */
	private boolean andando() {
		Path caminho = this.c.getNavigation().getPath();
		if (caminho == null || caminho.isDone()) {
			return false;
		}
		Node fim = caminho.getEndNode();
		if (fim == null || this.c.position().distanceToSqr(fim.x + 0.5, fim.y, fim.z + 0.5) < 1.5 * 1.5) {
			return false;
		}
		FontesDeCalor fontes = NavegacaoDaCriatura.fontes(this.c);
		return fontes == null || fontes.dentro(this.c.blockPosition(), CustosDoCaminho.raioDaFogueira(this.c.getSemente()) + 2) == null;
	}

	@Override
	public boolean canContinueToUse() {
		return false;
	}

	@Override
	public void start() {
		LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
		if (alvo == null || !(this.c.level() instanceof ServerLevel level)) {
			return;
		}
		@Nullable
		BlockPos destino = LugaresDeSair.longeForaDaVista(level, this.c, alvo, LONGE_MIN, LONGE_MAX);
		if (destino == null) {
			return;
		}
		this.c.getNavigation().stop();
		PonteDaEntidade.enterrarEVoltar(this.c, SUMIDA, destino);
		this.estado.saidas++;
		AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.SAIDA_DE_EMERGENCIA, destino, PRESA);
	}
}
