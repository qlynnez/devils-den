package com.devilsden.ruinas.nether;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.nether.PopulacaoDoNether.Mob;
import com.devilsden.terra.RegrasDoNether;
import com.devilsden.terra.mixin.QuedaDoQueFoiPegoInvoker;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * O DESPAWN DA NOITE (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 5; o dono: "fora da render distance, à
 * noite, elas despawnam"). Uma vez por segundo, na janela da noite, cada mob marcado e carregado (os {@code vivos} do diretor, no máximo 60)
 * que está FORA DO ALCANCE DE RASTREIO de todo jogador do mundo (o espectador incluído: o servidor o rastreia como a qualquer um) sai do
 * mundo, com ou sem o {@code persistenceRequired}, depois de soltar no chão o que pegou.
 * <ul>
 * <li>o alcance é a conta do {@code ChunkMap.TrackedEntity.updatePlayer} (l. 1387-1402, no PLANO): a menor entre o
 * {@code getScaledTrackingDistance(clientTrackingRange × 16)} (128 o piglin, o hoglin e o wither; 160 o ghast; vezes a "distância das
 * entidades" no jogo de um jogador, o {@code entity-broadcast-range-percentage} no dedicado) e a distância de visão × 16 (com o
 * {@code Mth.clamp(v, 2, 32)} do {@code ChunkMap.setViewDistance}). Fora dele o cliente não tem a entidade: ninguém a vê sumir;</li>
 * <li>poupa o que o JOGADOR prendeu (a correção dos críticos): o nomeado, o amarrado, o montado e o que carrega alguém;</li>
 * <li>solta o que pegou: o {@code Mob.dropCustomDeathLoot} com o "pelo jogador" falso (só o equipamento com a queda garantida, o que ele
 * pegou do chão) e o inventário de 8 do piglin; sem a tabela de loot, sem XP.</li>
 * </ul>
 * O parado fora da simulação (a 5.3 da especificação) ficou FORA do padrão (a correção: ela tirava mobs dentro da distância de
 * renderização); é a pergunta 14.
 */
public final class DespawnDaNoite {
	/** A chave dos GameTests (o mundo dos testes no servidor sem jogador: tudo estaria "fora do alcance"). */
	public static volatile boolean ligado = true;
	/** As contagens desde que o servidor abriu (o {@code /dd nether noite estado} e o log). */
	static final Map<Mob, Integer> DESCARTADOS = new EnumMap<>(Mob.class);
	static int soltos;

	private DespawnDaNoite() {
	}

	// ---------------------------------------------------------------- a conta pura (o DespawnDaNoiteTest)

	/** O alcance de rastreio, em blocos: o do tipo (já em blocos) vezes a escala, no máximo a distância de visão (2 a 32) × 16. */
	public static int alcance(int alcanceDoTipoEmBlocos, int distanciaDeVisao, double escala) {
		return alcanceRastreio((int) (escala * alcanceDoTipoEmBlocos), distanciaDeVisao);
	}

	/** O alcance com o do tipo já escalado pelo servidor (o {@code getScaledTrackingDistance}). */
	public static int alcanceRastreio(int escalado, int distanciaDeVisao) {
		return Math.min(escalado, Mth.clamp(distanciaDeVisao, 2, 32) * 16);
	}

	/** Fora do alcance (no plano, o dy não conta, como o {@code ChunkMap})? */
	public static boolean foraDoAlcance(double dx, double dz, int alcance) {
		return dx * dx + dz * dz > (double) alcance * alcance;
	}

	/** Pode sair? Não o que o jogador prendeu: o nomeado, o amarrado, o montado, o que carrega alguém. */
	public static boolean podeSair(boolean nomeado, boolean amarrado, boolean montado, boolean carrega) {
		return !nomeado && !amarrado && !montado && !carrega;
	}

	// ---------------------------------------------------------------- no mundo

	public static boolean podeSair(net.minecraft.world.entity.Mob m) {
		return podeSair(m.hasCustomName(), m.isLeashed(), m.isPassenger(), m.isVehicle());
	}

	/** O alcance de rastreio deste mob neste servidor. */
	public static int alcanceDe(MinecraftServer servidor, net.minecraft.world.entity.Mob m) {
		return alcanceRastreio(servidor.getScaledTrackingDistance(m.getType().clientTrackingRange() * 16), servidor.getPlayerList().getViewDistance());
	}

	/** Quantos jogadores do mundo têm o mob no alcance de rastreio (o {@code /dd nether noite estado}). */
	public static int rastreadores(ServerLevel level, net.minecraft.world.entity.Mob m) {
		int alcance = alcanceDe(level.getServer(), m);
		int n = 0;
		for (ServerPlayer j : level.players()) {
			if (!foraDoAlcance(j.getX() - m.getX(), j.getZ() - m.getZ(), alcance)) {
				n++;
			}
		}
		return n;
	}

	/** O passo de um segundo: os marcados fora do alcance de todos saem. */
	static void passo(ServerLevel level, List<net.minecraft.world.entity.Mob> vivos) {
		if (!ligado) {
			return;
		}
		for (net.minecraft.world.entity.Mob m : vivos) {
			if (m.isRemoved() || !RegrasDoNether.marcado(m) || !podeSair(m) || rastreadores(level, m) > 0) {
				continue;
			}
			sair(level, m);
		}
	}

	/** Sai do mundo, soltando no chão o que pegou. Devolve quantos itens caíram. */
	public static int sair(ServerLevel level, net.minecraft.world.entity.Mob m) {
		net.minecraft.world.phys.AABB caixa = m.getBoundingBox().inflate(2.0);
		int antes = contarItens(level, caixa);
		((QuedaDoQueFoiPegoInvoker) m).devilsden$soltarOQuePegou(level.damageSources().generic(), 0, false);
		int caidos = contarItens(level, caixa) - antes;
		Mob tipo = DiretorDoNether.mobDe(m.getType());
		if (tipo != null) {
			DESCARTADOS.merge(tipo, 1, Integer::sum);
		}
		soltos += Math.max(0, caidos);
		m.discard();
		return Math.max(0, caidos);
	}

	static int contarItens(ServerLevel level, net.minecraft.world.phys.AABB caixa) {
		int n = 0;
		for (ItemEntity i : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			n += i.getItem().getCount();
		}
		return n;
	}

	/** As contagens (a cópia). */
	public static Map<Mob, Integer> descartados() {
		return new EnumMap<>(DESCARTADOS);
	}

	public static int soltos() {
		return soltos;
	}

	static void limpar() {
		DESCARTADOS.clear();
		soltos = 0;
		ligado = true;
	}
}
