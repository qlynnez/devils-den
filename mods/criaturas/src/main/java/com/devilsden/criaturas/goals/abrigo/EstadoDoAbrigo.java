package com.devilsden.criaturas.goals.abrigo;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.navegacao.AvaliadorDaCriatura;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.pathfinder.PathFinder;

/**
 * O ESTADO DO ABRIGO de uma criatura (a V4, pacote 2): o que as metas do abrigo dividem entre si e o que a V5 e os GameTests leem. Um anexo
 * da entidade, sem disco ({@link #TIPO}: ela nunca vai para o disco). Só no servidor.
 * <ul>
 * <li>os lugares evitados (a luz na brecha, a troca de lugar da N1), por 2 blocos em volta, até um tique;</li>
 * <li>o planejador da brecha (um {@code PathFinder} com o avaliador no modo brecha, só dela);</li>
 * <li>as contas: as batidas, os blocos roídos e o tempo de cada um, as portas, os vidros, as trocas de parede, as cavadas, as saídas de
 * emergência, as flechas, os tiques presa (a V5 mede o tempo presa nos interiores densos);</li>
 * </ul>
 */
public final class EstadoDoAbrigo {
	/** O anexo da entidade (sem disco). */
	public static final AttachmentType<EstadoDoAbrigo> TIPO = AttachmentRegistry.create(DevilsDenCriaturas.id("abrigo"));

	private record Evitado(BlockPos pos, long ate) {
	}

	private final List<Evitado> evitados = new ArrayList<>();
	@Nullable
	private PathFinder planejador;
	@Nullable
	private AvaliadorDaCriatura avaliadorDaBrecha;
	/** O "nunca" dos tiques abaixo (longe o bastante para a conta não estourar: o agora menos ele cabe num long). */
	static final long NUNCA = -1_000_000L;
	/** O tique em que o planejador não achou brecha (o cavar só tenta depois disso). */
	long semPlanoEm = NUNCA;
	/** O tique do último cavar ou da última volta pelas flechas (a espera entre um e outro). */
	long ultimaToca = NUNCA;
	/** O roer está agindo (a saída de emergência não conta o tempo parado na parede). */
	boolean roendo;
	/** Por que o último plano não achou brecha (o log de diagnóstico, a cada 10 s no máximo). */
	String motivo = "";
	long ultimoMotivoNoLog = NUNCA;

	/** As contas (os GameTests, o /dd e a V5). */
	public int batidas;
	public int roidos;
	public int portas;
	public int vidros;
	public int trocas;
	public int cavadas;
	public int saidas;
	public int flechas;
	public int fugas;
	public long tiquesPresa;
	/** O tique da 1ª rachadura (-1: nenhuma). */
	public long primeiraRachadura = -1;
	/** Os tiques de cada bloco roído, da 1ª rachadura dele até sair. */
	public final List<Integer> temposDeRoer = new ArrayList<>();
	/** Os blocos roídos, na ordem (o GameTest confere a troca de parede). */
	public final List<BlockPos> roidosOnde = new ArrayList<>();
	/** As células em que ela começou a rachar, na ordem. */
	public final List<BlockPos> rachadasOnde = new ArrayList<>();

	/**
	 * O gancho dos GameTests (a 8ª onda da revisão, 22/11/2026, o item 7): o "sem brecha" de outra causa num tique dado, como se uma olhada
	 * sem plano o tivesse posto, para conferir que a olhada seguinte pelo calor o desfaz. Só os testes chamam.
	 */
	public void armarCavarNoTeste(long tique) {
		this.semPlanoEm = tique;
	}

	/** Por que o último plano não achou brecha (o diagnóstico; vazio se achou). */
	public String motivo() {
		return this.motivo;
	}

	/** Evita o lugar (e 2 blocos em volta) até o tique dado. */
	public void evitar(BlockPos pos, long ate) {
		this.evitados.add(new Evitado(pos.immutable(), ate));
	}

	/** O lugar está a ≤ 2 blocos (em cada eixo) de um evitado ainda valendo? */
	public boolean evitado(BlockPos pos, long agora) {
		this.evitados.removeIf(e -> e.ate() < agora);
		for (Evitado e : this.evitados) {
			if (Math.abs(e.pos().getX() - pos.getX()) <= 2 && Math.abs(e.pos().getY() - pos.getY()) <= 2
					&& Math.abs(e.pos().getZ() - pos.getZ()) <= 2) {
				return true;
			}
		}
		return false;
	}

	/** O avaliador do modo brecha (criado na 1ª vez). */
	public AvaliadorDaCriatura avaliadorDaBrecha() {
		if (this.avaliadorDaBrecha == null) {
			this.avaliadorDaBrecha = new AvaliadorDaCriatura(true);
			this.avaliadorDaBrecha.setCanPassDoors(true);
			this.avaliadorDaBrecha.definirAbertura(TempoDeRoer::segundosParaAbrir);
		}
		return this.avaliadorDaBrecha;
	}

	/**
	 * O planejador da brecha: o teto de nós da navegação (o seguir × 16), que a busca da brecha dobra ({@code PlanoDaBrecha.PROFUNDIDADE}: a
	 * 8ª onda da revisão, 22/11/2026, o item 1).
	 */
	public PathFinder planejador(Mob mob) {
		if (this.planejador == null) {
			int maxNos = (int) Math.floor(mob.getAttributeValue(Attributes.FOLLOW_RANGE) * 16.0);
			this.planejador = new PathFinder(this.avaliadorDaBrecha(), maxNos);
		}
		return this.planejador;
	}
}
