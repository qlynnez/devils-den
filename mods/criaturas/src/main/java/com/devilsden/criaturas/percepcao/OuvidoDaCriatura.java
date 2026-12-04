package com.devilsden.criaturas.percepcao;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.terra.RegrasDoNether;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.GameEventTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O OUVIDO DA CRIATURA (a V4, pacote 1; o plano da Alpha, 2.1 "A noite como jogo", item 2; a {@code lista-v4p1.md}, P-04 a P-06): ela ouve
 * os eventos do jogo (o passo, o pouso, o bloco, o contêiner, o comer, a luta) com a regra das vibrações que o jogador conhece (agachado, o
 * passo não conta; a lã tapa), cada um até o raio do {@link RaiosDaEscuta}.
 * <p>
 * Por que não o {@code VibrationSystem} do Warden: (1) ele manda a partícula da vibração do ponto até o ouvinte
 * ({@code VibrationSystem.java:285-287}): o jogador veria o rastro chegando à criatura; (2) o despacho do jogo só procura ouvintes nas
 * seções a até o raio de notificação do evento, 16 blocos ({@code GameEventDispatcher.java:20-48}; {@code GameEvent.java:73}): a corrida a
 * 24 e a explosão a 48 não chegariam. Aqui, o {@code OuvidoDoMundoMixin} chama {@link #ouvir} no começo do
 * {@code ServerLevel.gameEvent}, e as criaturas carregadas (a lista pelos eventos da Fabric) ouvem pelo próprio raio.
 * <p>
 * O MATERIAL do contêiner e da porta sai do tipo de som do bloco (o do jogo e os do núcleo, {@link SonsDosMateriais}); quando a S0 trouxer o
 * {@code MateriaisDaMobilia}, a troca é no {@link #classe(BlockState)}.
 */
public final class OuvidoDaCriatura {
	/** As criaturas carregadas nos mundos do servidor (a lista fraca: a que some sem o aviso sai sozinha). Só o fio do servidor mexe. */
	private static final Set<CriaturaDoVirus> CARREGADAS = Collections.newSetFromMap(new WeakHashMap<>());
	/** A tradução de cada evento do jogo para o tipo de barulho (o passo à parte). */
	private static final Map<GameEvent, RaiosDaEscuta.Tipo> TIPOS = new IdentityHashMap<>();

	static {
		TIPOS.put(GameEvent.STEP, RaiosDaEscuta.Tipo.PASSO);
		TIPOS.put(GameEvent.HIT_GROUND, RaiosDaEscuta.Tipo.POUSO);
		TIPOS.put(GameEvent.SWIM, RaiosDaEscuta.Tipo.NADO);
		TIPOS.put(GameEvent.SPLASH, RaiosDaEscuta.Tipo.NADO);
		TIPOS.put(GameEvent.ELYTRA_GLIDE, RaiosDaEscuta.Tipo.NADO);
		TIPOS.put(GameEvent.BLOCK_PLACE, RaiosDaEscuta.Tipo.BLOCO);
		TIPOS.put(GameEvent.BLOCK_DESTROY, RaiosDaEscuta.Tipo.BLOCO);
		TIPOS.put(GameEvent.PRIME_FUSE, RaiosDaEscuta.Tipo.BLOCO);
		TIPOS.put(GameEvent.TELEPORT, RaiosDaEscuta.Tipo.BLOCO);
		TIPOS.put(GameEvent.NOTE_BLOCK_PLAY, RaiosDaEscuta.Tipo.BLOCO);
		TIPOS.put(GameEvent.BLOCK_ATTACH, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.BLOCK_DETACH, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.BLOCK_ACTIVATE, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.BLOCK_DEACTIVATE, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.ENTITY_PLACE, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.FLUID_PLACE, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.FLUID_PICKUP, RaiosDaEscuta.Tipo.MEXER);
		TIPOS.put(GameEvent.CONTAINER_OPEN, RaiosDaEscuta.Tipo.CONTEINER);
		TIPOS.put(GameEvent.CONTAINER_CLOSE, RaiosDaEscuta.Tipo.CONTEINER);
		TIPOS.put(GameEvent.BLOCK_OPEN, RaiosDaEscuta.Tipo.PORTA);
		TIPOS.put(GameEvent.BLOCK_CLOSE, RaiosDaEscuta.Tipo.PORTA);
		TIPOS.put(GameEvent.EAT, RaiosDaEscuta.Tipo.COMER);
		TIPOS.put(GameEvent.DRINK, RaiosDaEscuta.Tipo.COMER);
		TIPOS.put(GameEvent.ENTITY_DAMAGE, RaiosDaEscuta.Tipo.LUTA);
		TIPOS.put(GameEvent.ENTITY_DIE, RaiosDaEscuta.Tipo.LUTA);
		TIPOS.put(GameEvent.ENTITY_INTERACT, RaiosDaEscuta.Tipo.MIUDO);
		TIPOS.put(GameEvent.ENTITY_MOUNT, RaiosDaEscuta.Tipo.MIUDO);
		TIPOS.put(GameEvent.ENTITY_DISMOUNT, RaiosDaEscuta.Tipo.MIUDO);
		TIPOS.put(GameEvent.EQUIP, RaiosDaEscuta.Tipo.MIUDO);
		TIPOS.put(GameEvent.SHEAR, RaiosDaEscuta.Tipo.MIUDO);
		TIPOS.put(GameEvent.ITEM_INTERACT_FINISH, RaiosDaEscuta.Tipo.MIUDO);
		TIPOS.put(GameEvent.PROJECTILE_SHOOT, RaiosDaEscuta.Tipo.TIRO);
		TIPOS.put(GameEvent.PROJECTILE_LAND, RaiosDaEscuta.Tipo.FLECHA);
		TIPOS.put(GameEvent.EXPLODE, RaiosDaEscuta.Tipo.EXPLOSAO);
		TIPOS.put(GameEvent.INSTRUMENT_PLAY, RaiosDaEscuta.Tipo.EXPLOSAO);
	}

	private OuvidoDaCriatura() {
	}

	/** A lista das carregadas pelos eventos da Fabric (chamado no registro da criatura, uma vez). */
	public static void iniciar() {
		ServerEntityEvents.ENTITY_LOAD.register((entidade, mundo) -> {
			if (entidade instanceof CriaturaDoVirus c) {
				CARREGADAS.add(c);
			}
		});
		ServerEntityEvents.ENTITY_UNLOAD.register((entidade, mundo) -> {
			if (entidade instanceof CriaturaDoVirus c) {
				CARREGADAS.remove(c);
			}
		});
	}

	/** O tipo de barulho do evento do jogo, ou null (ela não ouve). */
	@Nullable
	public static RaiosDaEscuta.Tipo tipo(GameEvent evento) {
		return TIPOS.get(evento);
	}

	/**
	 * Um evento do jogo no mundo (o {@code OuvidoDoMundoMixin}, no começo do {@code ServerLevel.gameEvent}). As criaturas carregadas neste
	 * mundo que o ouvem recebem a pista ({@code Caca.ouviu}).
	 */
	public static void ouvir(ServerLevel level, GameEvent evento, Vec3 pos, GameEvent.Context contexto) {
		if (CARREGADAS.isEmpty()) {
			return;
		}
		RaiosDaEscuta.Tipo tipo = TIPOS.get(evento);
		if (tipo == null) {
			return;
		}
		Entity fonte = contexto.sourceEntity();
		if (fonte instanceof CriaturaDoVirus || doNether(fonte) || criaturaNova(fonte) || !valido(evento, contexto)) {
			return;
		}
		Player quem = responsavel(fonte);
		if (quem != null && !Percepcao.alvoValido(quem)) {
			// o criativo e o espectador não são caça: o barulho deles não chama
			return;
		}
		double maximo = RaiosDaEscuta.raioMaximo(tipo);
		List<CriaturaDoVirus> perto = null;
		for (CriaturaDoVirus c : CARREGADAS) {
			if (c.level() == level && !c.isRemoved() && c.getEyePosition().distanceToSqr(pos) <= maximo * maximo) {
				if (perto == null) {
					perto = new ArrayList<>(2);
				}
				perto.add(c);
			}
		}
		if (perto == null) {
			return;
		}
		boolean correndo = fonte != null && fonte.isSprinting();
		RaiosDaEscuta.Classe material = RaiosDaEscuta.peloMaterial(tipo) ? classe(contexto.affectedState() != null ? contexto.affectedState()
				: level.getBlockState(BlockPos.containing(pos))) : RaiosDaEscuta.Classe.OUTRO;
		double raio = RaiosDaEscuta.raio(tipo, correndo, material);
		for (CriaturaDoVirus c : perto) {
			double d = c.getEyePosition().distanceTo(pos);
			if (d <= raio && !ocluido(level, pos, c.getEyePosition())) {
				c.ouviu(pos, tipo, quem, raio, d);
			}
		}
	}

	/**
	 * O barulho é de um mob do Nether (a tag {@code #devilsden_terra:do_nether}), dele ou do projétil dele (a flecha do piglin, a bola de fogo
	 * do ghast)? O Topo do Nether, etapa 2 (02/12/2026; a correção dos críticos): as cidades ficam cheias de piglins, e sem isto a caçada ao
	 * jogador se perderia atrás do barulho deles. O ataque dos pesadelos aos mobs do Nether é da etapa 4 (eles miram pela mesma tag).
	 */
	public static boolean doNether(@Nullable Entity fonte) {
		if (fonte instanceof Projectile projetil && projetil.getOwner() != null) {
			fonte = projetil.getOwner();
		}
		return fonte != null && RegrasDoNether.doNether(fonte);
	}

	/**
	 * O barulho é de uma das criaturas novas (a tag {@code #devilsden_terra:criaturas_novas}: o dragão deformado, a gárgula e o anjo adormecido;
	 * as criaturas novas, 04/12/2026, a especificação 08, seção 5)? Os pesadelos seguem o barulho do jogador, não o passo do anjo nem o golpe
	 * da gárgula: o mesmo motivo do descarte dos 4 do Nether.
	 */
	public static boolean criaturaNova(@Nullable Entity fonte) {
		if (fonte instanceof Projectile projetil && projetil.getOwner() != null) {
			fonte = projetil.getOwner();
		}
		return fonte != null && RegrasDoNether.criaturaNova(fonte);
	}

	/** A regra do jogo para a vibração valer ({@code VibrationSystem.User.isValidVibration}, {@code :376-401}): agachado, o espectador, a lã. */
	static boolean valido(GameEvent evento, GameEvent.Context contexto) {
		Entity e = contexto.sourceEntity();
		if (e != null) {
			if (e.isSpectator()) {
				return false;
			}
			if (e.isSteppingCarefully() && evento.is(GameEventTags.IGNORE_VIBRATIONS_SNEAKING)) {
				return false;
			}
			if (e.dampensVibrations()) {
				return false;
			}
		}
		return contexto.affectedState() == null || !contexto.affectedState().is(BlockTags.DAMPENS_VIBRATIONS);
	}

	/** O jogador que fez o barulho: ele mesmo, ou o dono do projétil; null se o barulho não é de jogador (a explosão do mundo, o pistão). */
	@Nullable
	static Player responsavel(@Nullable Entity fonte) {
		if (fonte instanceof Player p) {
			return p;
		}
		if (fonte instanceof Projectile projetil && projetil.getOwner() instanceof Player dono) {
			return dono;
		}
		return null;
	}

	/** A lã no caminho tapa (a regra do jogo, {@code VibrationSystem.Listener.isOccluded}, {@code :239-252}). */
	static boolean ocluido(ServerLevel level, Vec3 de, Vec3 ate) {
		Vec3 a = new Vec3(Mth.floor(de.x) + 0.5, Mth.floor(de.y) + 0.5, Mth.floor(de.z) + 0.5);
		Vec3 b = new Vec3(Mth.floor(ate.x) + 0.5, Mth.floor(ate.y) + 0.5, Mth.floor(ate.z) + 0.5);
		for (Direction direcao : Direction.values()) {
			Vec3 lado = a.relative(direcao, 1.0E-5F);
			if (level.isBlockInLine(new ClipBlockStateContext(lado, b, estado -> estado.is(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType()
					!= HitResult.Type.BLOCK) {
				return false;
			}
		}
		return true;
	}

	/** A classe do material do bloco, pelo tipo de som (o do jogo e os do núcleo). A troca para o {@code MateriaisDaMobilia} é aqui. */
	public static RaiosDaEscuta.Classe classe(BlockState estado) {
		return classe(estado.getSoundType());
	}

	public static RaiosDaEscuta.Classe classe(SoundType tipo) {
		if (tipo == SoundType.METAL || tipo == SoundType.ANVIL || tipo == SoundType.CHAIN || tipo == SoundType.LANTERN
				|| tipo == SoundType.COPPER || tipo == SoundType.NETHERITE_BLOCK) {
			return RaiosDaEscuta.Classe.METAL;
		}
		if (tipo == SoundType.WOOD || tipo == SoundType.BAMBOO_WOOD || tipo == SoundType.NETHER_WOOD || tipo == SoundType.CHERRY_WOOD
				|| tipo == SoundType.WOOL || tipo == SoundType.LADDER || tipo == SoundType.SCAFFOLDING || tipo == SoundType.BAMBOO
				|| tipo == SoundType.HANGING_SIGN || tipo == SoundType.NETHER_WOOD_HANGING_SIGN || tipo == SoundType.BAMBOO_WOOD_HANGING_SIGN
				|| tipo == SoundType.CHERRY_WOOD_HANGING_SIGN) {
			return RaiosDaEscuta.Classe.MADEIRA_OU_TECIDO;
		}
		// os tipos de som novos do núcleo (a S0): o material que o tem
		for (Material m : Material.values()) {
			if (SonsDosMateriais.tipo(m) == tipo) {
				return RaiosDaEscuta.classe(m);
			}
		}
		return RaiosDaEscuta.Classe.OUTRO;
	}
}
