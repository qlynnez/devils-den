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
 * se enterra e sai a 16-24 blocos, fora da vista"). PRESA é: {@link #PRESA} tiques QUERENDO andar (o caminho com para onde ir, ou o passo do
 * corpo: o bote da caça vai sem caminho, desde o 7º expresso) sem chegar 0,5 bloco mais perto do alvo nem sair 1 bloco do lugar; a pausa do
 * aviso do bote não zera a conta. Não conta: parada de propósito (roendo, na borda do raio da fogueira, no golpe), atordoada, se enterrando. A medida (os tiques presa) fica no {@link EstadoDoAbrigo} para a V5
 * (o tempo presa nos interiores densos). Prioridade 1; uma vez só (o enterrar segue sozinho).
 */
public class SaidaDeEmergencia extends Goal {
	/** Presa por 2 s. */
	public static final int PRESA = 40;
	public static final int LONGE_MIN = 16;
	public static final int LONGE_MAX = 24;
	/** Quanto tempo sumida antes de sair longe. */
	public static final int SUMIDA = 30;
	/** Perto do alvo assim, ela está no golpe, não presa. */
	public static final double PERTO_DO_GOLPE = 2.5;

	private final CriaturaDoVirus c;
	private final EstadoDoAbrigo estado;
	private long marco = Long.MIN_VALUE;
	private long ultimaOlhada;
	private int querendo;
	private double distanciaNoMarco;
	private Vec3 lugarNoMarco = Vec3.ZERO;

	public SaidaDeEmergencia(CriaturaDoVirus c, EstadoDoAbrigo estado) {
		this.c = c;
		this.estado = estado;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		long agora = this.c.level().getGameTime();
		LivingEntity alvo = MetasDoAbrigo.alvo(this.c);
		if (alvo == null || !MetasDoAbrigo.cacando(this.c) || PonteDaEntidade.enterrando(this.c) || this.estado.roendo || this.naBordaDoCalor()) {
			this.marco = Long.MIN_VALUE;
			return false;
		}
		double d = this.c.distanceTo(alvo);
		Vec3 aqui = this.c.position();
		if (this.marco == Long.MIN_VALUE || d < this.distanciaNoMarco - 0.5 || aqui.distanceToSqr(this.lugarNoMarco) > 1.0 || d < PERTO_DO_GOLPE) {
			// andou, chegou mais perto, ou está no golpe: não está presa
			this.marco = agora;
			this.ultimaOlhada = agora;
			this.querendo = 0;
			this.distanciaNoMarco = d;
			this.lugarNoMarco = aqui;
			return false;
		}
		// só conta o tempo em que ela QUER andar (o caminho andando, ou o passo do corpo: o bote da caça vai sem caminho) e não sai do lugar;
		// a pausa do aviso antes do bote não zera a conta
		if (this.querAndar()) {
			this.querendo += (int) Math.min(20L, agora - this.ultimaOlhada);
		}
		this.ultimaOlhada = agora;
		if (this.querendo < PRESA) {
			return false;
		}
		this.estado.tiquesPresa += this.querendo;
		this.marco = Long.MIN_VALUE;
		return true;
	}

	/** Ela quer andar: o caminho tem para onde ir (o fim a mais de 1,5 bloco), ou o corpo tem o passo pedido (o andar e o bote da caça). */
	private boolean querAndar() {
		Path caminho = this.c.getNavigation().getPath();
		if (caminho != null && !caminho.isDone()) {
			Node fim = caminho.getEndNode();
			if (fim != null && this.c.position().distanceToSqr(fim.x + 0.5, fim.y, fim.z + 0.5) >= 1.5 * 1.5) {
				return true;
			}
		}
		return Math.abs(this.c.zza) > 0.01F || Math.abs(this.c.xxa) > 0.01F;
	}

	/** Na borda do raio de uma fogueira acesa (a espera de propósito: a fogueira a afasta). */
	private boolean naBordaDoCalor() {
		FontesDeCalor fontes = NavegacaoDaCriatura.fontes(this.c);
		return fontes != null && fontes.dentro(this.c.blockPosition(), CustosDoCaminho.raioDaFogueira(this.c.getSemente()) + 2) != null;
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
		// a 16 a 24 blocos de onde ela acha que ele está (a revisão independente, 21/11/2026: não do lugar de verdade), fora da vista dele
		Vec3 ponto = MetasDoAbrigo.ondeEle(this.c);
		@Nullable
		BlockPos destino = LugaresDeSair.longeForaDaVista(level, this.c, ponto != null ? ponto : this.c.position(), alvo, LONGE_MIN, LONGE_MAX);
		if (destino == null) {
			return;
		}
		if (PonteDaEntidade.enterrarEVoltar(this.c, SUMIDA, destino)) {
			this.estado.saidas++;
			AvisosDoAbrigo.avisar(this.c, AvisosDoAbrigo.Tipo.SAIDA_DE_EMERGENCIA, destino, PRESA);
		}
	}
}
