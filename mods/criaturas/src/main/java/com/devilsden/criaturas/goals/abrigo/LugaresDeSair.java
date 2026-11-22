package com.devilsden.criaturas.goals.abrigo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.FontesDeCalor;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;
import com.devilsden.criaturas.noite.LugarDeNascer;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * ONDE ELA SAI DA TERRA (a V4, pacote 2; as trapaças do plano da Alpha, 2.1 "A noite como jogo" 12, e a lista, F): o destino do enterrar.
 * Nunca no raio de uma fogueira acesa (a fraqueza), só em chunk que tica, sem carregar nada.
 * <ul>
 * <li>{@link #pertoDoAlvo}: o buraco e o túnel: a célula livre mais perto do jogador (a ≤ 2 blocos, onde o corpo dela cabe e não pega o
 * dele); senão o chão mole a ≤ 2 blocos dele (ela sai de dentro da terra, imune a sufocar: nada do mundo muda); no túnel, qualquer chão
 * que se pode roer;</li>
 * <li>{@link #longeForaDaVista}: a saída de emergência: a 16 a 24 blocos do alvo, no chão, fora da TELA dele ({@link #visto}: o cone de 80°),
 * de preferência no escuro;</li>
 * <li>{@link #doOutroLado}: as flechas do alto: a 4 a 8 blocos do alvo, do lado oposto ao dela.</li>
 * </ul>
 */
public final class LugaresDeSair {
	private LugaresDeSair() {
	}

	/** O corpo dela cabe em pé ali, com chão embaixo? */
	static boolean cabe(ServerLevel level, CriaturaDoVirus c, BlockPos pos) {
		if (!level.isPositionEntityTicking(pos)) {
			return false;
		}
		AABB caixa = c.getDimensions(c.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(pos));
		return level.noCollision(c, caixa) && temChao(level, c, pos.below());
	}

	/**
	 * Há chão para ela em {@code pos}? A colisão com ela no contexto (a folha encostada some para ela: o {@code PortaAbertaMixin}), e a porta e
	 * o alçapão ABERTOS nunca são chão (a folha de pé não segura ninguém em cima; a 8ª onda da revisão, 22/11/2026, o item 5: o alçapão
	 * aberto do piso contava como chão pela colisão sem o contexto, e ela saía em cima dele e caía pelo vão).
	 */
	static boolean temChao(ServerLevel level, CriaturaDoVirus c, BlockPos pos) {
		BlockState chao = level.getBlockState(pos);
		if (chao.hasProperty(BlockStateProperties.OPEN) && chao.getValue(BlockStateProperties.OPEN)
				&& (chao.getBlock() instanceof DoorBlock || chao.getBlock() instanceof TrapDoorBlock)) {
			return false;
		}
		return !chao.getCollisionShape(level, pos, CollisionContext.of(c)).isEmpty();
	}

	/** No raio de uma fogueira acesa? */
	static boolean noCalor(CriaturaDoVirus c, BlockPos pos) {
		FontesDeCalor fontes = NavegacaoDaCriatura.fontes(c);
		return fontes != null && fontes.dentro(pos, CustosDoCaminho.raioDaFogueira(c.getSemente())) != null;
	}

	/**
	 * O buraco e o túnel: a célula livre mais perto de onde ela acha que ele está ({@code ponto}, o {@code MetasDoAbrigo.ondeEle}; a ≤ 2 blocos,
	 * sem pegar o corpo dele, o de verdade: ela não sai de dentro dele), senão o chão mole a ≤ 2 blocos; com {@code qualquerChao}, também a
	 * pedra (o que se pode roer: a dureza abaixo de 10). Null: nenhum lugar.
	 */
	@Nullable
	public static BlockPos pertoDoAlvo(ServerLevel level, CriaturaDoVirus c, Vec3 ponto, LivingEntity alvo, boolean qualquerChao) {
		BlockPos centro = BlockPos.containing(ponto);
		AABB corpoDele = alvo.getBoundingBox();
		List<BlockPos> livres = new ArrayList<>();
		List<BlockPos> moles = new ArrayList<>();
		List<BlockPos> duros = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(centro.offset(-2, -1, -2), centro.offset(2, 1, 2))) {
			if (!level.isPositionEntityTicking(p) || noCalor(c, p)) {
				continue;
			}
			AABB caixa = c.getDimensions(c.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(p));
			if (caixa.intersects(corpoDele)) {
				continue;
			}
			BlockState aqui = level.getBlockState(p);
			if (level.noCollision(c, caixa)) {
				if (temChao(level, c, p.below())) {
					livres.add(p.immutable());
				}
			} else if (p.getY() == centro.getY() && aqui.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
				moles.add(p.immutable());
			} else if (qualquerChao && p.getY() == centro.getY() && TempoDeRoer.faixa(aqui.getDestroySpeed(level, p)) != TempoDeRoer.Faixa.NUNCA) {
				duros.add(p.immutable());
			}
		}
		Comparator<BlockPos> perto = Comparator.comparingDouble(p -> p.distSqr(centro));
		for (List<BlockPos> lista : List.of(livres, moles, duros)) {
			if (!lista.isEmpty()) {
				lista.sort(perto);
				return lista.get(0);
			}
		}
		return null;
	}

	/**
	 * A saída de emergência: a {@code min} a {@code max} blocos de onde ela acha que ele está ({@code centro}, o {@code MetasDoAbrigo.ondeEle}),
	 * no chão, fora da vista dele (o jogador de verdade: ela não sai à vista dele), de preferência no escuro.
	 */
	@Nullable
	public static BlockPos longeForaDaVista(ServerLevel level, CriaturaDoVirus c, Vec3 centro, LivingEntity alvo, int min, int max) {
		BlockPos melhor = null;
		int melhorLuz = Integer.MAX_VALUE;
		for (int tentativa = 0; tentativa < 32; tentativa++) {
			double angulo = c.getRandom().nextDouble() * Math.PI * 2.0;
			double raio = min + c.getRandom().nextDouble() * (max - min);
			int x = Mth.floor(centro.x + Math.cos(angulo) * raio);
			int z = Mth.floor(centro.z + Math.sin(angulo) * raio);
			BlockPos p = chaoPerto(level, c, new BlockPos(x, Mth.floor(centro.y), z), 6);
			if (p == null || noCalor(c, p) || visto(alvo, p)) {
				continue;
			}
			int luz = level.getBrightness(LightLayer.BLOCK, p);
			if (luz < melhorLuz) {
				melhorLuz = luz;
				melhor = p;
				if (luz < CustosDoCaminho.LUZ_QUE_CUSTA) {
					break;
				}
			}
		}
		return melhor;
	}

	/** As flechas do alto: a 4 a 8 blocos do alvo, do lado oposto ao dela, no chão; de preferência fora da vista dele. */
	@Nullable
	public static BlockPos doOutroLado(ServerLevel level, CriaturaDoVirus c, LivingEntity alvo) {
		Vec3 dela = c.position().subtract(alvo.position());
		double base = Math.atan2(-dela.z, -dela.x);
		BlockPos visto = null;
		for (int tentativa = 0; tentativa < 24; tentativa++) {
			double angulo = base + (c.getRandom().nextDouble() - 0.5) * Math.PI * 0.8;
			double raio = 4.0 + c.getRandom().nextDouble() * 4.0;
			int x = Mth.floor(alvo.getX() + Math.cos(angulo) * raio);
			int z = Mth.floor(alvo.getZ() + Math.sin(angulo) * raio);
			BlockPos p = chaoPerto(level, c, new BlockPos(x, alvo.getBlockY(), z), 12);
			if (p == null || noCalor(c, p)) {
				continue;
			}
			if (!visto(alvo, p)) {
				return p;
			}
			if (visto == null) {
				visto = p;
			}
		}
		return visto;
	}

	/** O lugar em pé mais perto de {@code p} na mesma coluna, a ≤ {@code faixa} blocos para cima ou para baixo. */
	@Nullable
	static BlockPos chaoPerto(ServerLevel level, CriaturaDoVirus c, BlockPos p, int faixa) {
		for (int d = 0; d <= faixa; d++) {
			BlockPos abaixo = p.below(d);
			if (cabe(level, c, abaixo)) {
				return abaixo;
			}
			BlockPos acima = p.above(d);
			if (d > 0 && cabe(level, c, acima)) {
				return acima;
			}
		}
		return null;
	}

	/**
	 * O alvo (um jogador) pode ter o lugar na TELA? A até 96 blocos do olho (a {@code Visao}), no cone de 80° do
	 * {@link LugarDeNascer#naTela} e sem bloco no caminho (a forma VISUAL: o vidro deixa ver). A revisão independente (21/11/2026), o pedido
	 * do integrador: o "fora da vista" da saída de emergência e das flechas do alto é o fora da TELA, o mesmo cone da V5 no tirar do mundo e no
	 * nascer (e da V4-p1 no rondar e no reaparecer); os 60° da {@code Visao.viu} de antes caíam dentro da tela com o FOV de 90 a 110 ou numa
	 * tela 21:9.
	 */
	public static boolean visto(LivingEntity alvo, BlockPos p) {
		if (!(alvo instanceof ServerPlayer jogador)) {
			return false;
		}
		Vec3 ponto = Vec3.atCenterOf(p).add(0.0, 0.1, 0.0);
		Vec3 olho = jogador.getEyePosition();
		if (olho.distanceToSqr(ponto) > Visao.DISTANCIA_QUADRADA || !LugarDeNascer.naTela(olho, jogador.getViewVector(1.0F), ponto)) {
			return false;
		}
		// o ClipContext do 1.20.1 pede a entidade (a nula derrubou o servidor na rodada 1 da V5)
		return jogador.level().clip(new ClipContext(olho, ponto, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, jogador)).getType()
				== HitResult.Type.MISS;
	}
}
