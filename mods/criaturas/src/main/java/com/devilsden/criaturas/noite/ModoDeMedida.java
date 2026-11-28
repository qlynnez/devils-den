package com.devilsden.criaturas.noite;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.goals.abrigo.EstadoDoAbrigo;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O MODO DE MEDIDA (a V5, pacote 2, a calibração, 20/11/2026; a família V-d; o pedido da V5, 4.P2.1; a crítica técnica M6: "a calibração com
 * o imune"). As noites medidas e o jogador sintético não podem morrer de verdade (a morte leva o jogador ao ponto de nascer e acaba a medida),
 * e a Resistência V das rodadas do pacote 1 mentia: nenhum golpe tirava vida, a cura não rodava e a fome não caía como cairia. Ligado
 * ({@code /dd criatura medida ligar}, ou o GameTest da calibração):
 * <ul>
 * <li><b>o golpe da criatura é VIRTUAL:</b> o {@code ALLOW_DAMAGE} conta o dano que seria (já com a armadura, a dureza, a proteção dos
 * encantamentos e a Resistência: o caminho do {@code LivingEntity.getDamageAfterArmorAbsorb} e do {@code getDamageAfterMagicAbsorb}) e devolve
 * falso. O golpe no escudo erguido passa ao jogo (o dano vai a zero no jogo, e o bote desarma o escudo como sempre). O dano virtual se acumula
 * por jogador; <b>a vida que vale</b> ({@link #vida}) é a do jogo menos ele, e é ela que o diretor lê (a intensidade: "+2 por ponto de vida
 * perdido"; o quase-golpe) e que o registro escreve;</li>
 * <li><b>a cura roda:</b> o dano virtual sara pelas regras do {@code FoodData.tick} (a fome ≥ 18 a cada 80 tiques; a saturação com a fome
 * cheia a cada 10), e cada ponto curado gasta a exaustão de verdade (6 por ponto): a fome cai como cairia;</li>
 * <li><b>a morte virtual:</b> a vida que vale chega a 0: conta no CSV ({@code morte_virtual}, com a causa), a vida e a fome voltam cheias (o
 * renascer), sem sair do lugar, e <b>a morte é a do jogo</b> ({@link #comoNoJogo}: o {@code MorteNaNoite.depois} com a fonte do golpe);</li>
 * <li><b>o resto do dano é real</b> (a fome, a queda, o fogo), com a morte CANCELADA pelo {@code ALLOW_DEATH}: a vida e a fome devolvidas, a
 * "morte" contada no CSV ({@code morte_cancelada}) e, também, a morte do jogo com a fonte dela.</li>
 * </ul>
 * <b>A morte do jogo</b> (desde 21/11/2026: a regra nova da V5-p1, a revisão independente): a sequência zera e, de noite, o diretor decide pelo
 * {@code DiretorDaNoite.morteDeNoite}: a graça SÓ quando ela o pegou (a fonte é a criatura, ou uma caçadora na CAÇA atrás dele a &lt; 16
 * blocos); nas outras mortes, a noite fica marcada ({@code morreu}: não sai como sobrevivida), a caçada segue e o degrau não desce. Antes, o
 * modo dava a graça em toda morte virtual de noite, e a morte cancelada não marcava nada: a medida não era a do jogo. No modo IMORTAL nada
 * disso: a morte só se conta, e a caçada segue (o tempo presa, o custo do tique).
 * O que o modo não reproduz: o empurrão do golpe, o desgaste da armadura e a janela de 10 tiques de invulnerabilidade que o golpe abre (o
 * golpe virtual não chega ao {@code hurt}; por isso, no ensino, cada golpe virtual fere e conta: a 8ª onda); o tranco vermelho na
 * tela. <b>O tempo presa</b> também mora aqui: com o modo ligado, a cada segundo, cada criatura do diretor em caça ou procura que QUER andar (o
 * caminho com o fim a mais de 1,5 bloco, ou o passo pedido ao corpo: a mesma regra da saída de emergência da V4) e não sai do lugar conta 1 s
 * presa; a cada minuto de perseguição dela, uma linha {@code presa} no CSV.
 */
public final class ModoDeMedida {
	/** A exaustão de cada ponto de vida curado (o {@code FoodData.tick}: 6). */
	public static final float EXAUSTAO_POR_PONTO = 6.0F;
	/** Andou menos que isto num segundo: não saiu do lugar. */
	public static final double PARADA = 0.25;
	/** O minuto de perseguição de cada linha {@code presa}. */
	public static final int MINUTO = 60;

	/** O que o modo guarda de um jogador. */
	public static final class DoJogador {
		/** O dano virtual acumulado (a vida que vale é a do jogo menos ele). */
		public float dano;
		public int golpes;
		public float danoTotal;
		/** (a J3) Os sustos (o tipo {@code devilsden_criaturas:susto}): contados à parte dos golpes, sem somar no {@link #danoTotal}. */
		public int sustos;
		public int mortesVirtuais;
		public int mortesCanceladas;
		/** O tique do jogo da última morte virtual (-1: nenhuma). */
		public long ultimaMorte = -1;
		int timerDaCura;
		public float curado;
	}

	/** O que o modo guarda de uma criatura (o tempo presa). */
	static final class DaCriatura {
		Vec3 antes;
		int segundosDeCaca;
		int segundosPresa;
		int presaNoMinuto;
	}

	private static boolean ligado;
	/** A morte virtual chama a graça do diretor (as noites medidas); desligada, só conta e enche a vida (o tempo presa, o custo do tique). */
	private static boolean graca = true;
	private static final Map<UUID, DoJogador> JOGADORES = new HashMap<>();
	private static final Map<UUID, DaCriatura> CRIATURAS = new HashMap<>();

	private ModoDeMedida() {
	}

	/** Os ganchos (o {@code DiretorDaNoite.iniciar} chama). */
	static void iniciar() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register(ModoDeMedida::permitirDano);
		ServerLivingEntityEvents.ALLOW_DEATH.register(ModoDeMedida::permitirMorte);
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> {
			ligado = false;
			JOGADORES.clear();
			CRIATURAS.clear();
		});
	}

	public static boolean ligado() {
		return ligado;
	}

	/** Liga (com a graça na morte virtual) ou desliga; ligar zera as contas. */
	public static void ligar(boolean sim) {
		ligar(sim, true);
	}

	/**
	 * Liga ou desliga; ligar zera as contas. {@code comGraca} falso (o {@code /dd criatura medida imortal}): a morte virtual só conta e enche a
	 * vida, sem a graça do diretor (a caçada segue: o tempo presa nos interiores e o custo do tique pedem a perseguição que não acaba).
	 */
	public static void ligar(boolean sim, boolean comGraca) {
		ligado = sim;
		graca = comGraca;
		JOGADORES.clear();
		CRIATURAS.clear();
		DevilsDenCriaturas.LOGGER.info("[noite] o modo de medida {}", !sim ? "desligado"
				: "LIGADO: o golpe da criatura é virtual, a morte é cancelada" + (comGraca ? "; a morte virtual chama a graça" : "; SEM a graça (imortal)"));
	}

	public static boolean comGraca() {
		return graca;
	}

	/** Uma linha para o {@code /dd criatura medida estado}: as contas de cada jogador. */
	public static String descrever(ServerPlayer j) {
		DoJogador d = JOGADORES.get(j.getUUID());
		if (d == null) {
			return String.format(Locale.ROOT, "%s: o modo %s; nenhum golpe ainda", j.getGameProfile().getName(), ligado ? "ligado" : "desligado");
		}
		return String.format(Locale.ROOT, "%s: o modo %s%s; a vida que vale %.1f (o dano virtual %.1f); %d golpes (%.1f de dano), %.1f curados; "
				+ "%d mortes virtuais, %d canceladas", j.getGameProfile().getName(), ligado ? "ligado" : "desligado", graca ? "" : " (imortal)", vida(j),
				d.dano, d.golpes, d.danoTotal, d.curado, d.mortesVirtuais, d.mortesCanceladas);
	}

	/** As contas do jogador no modo (null: nenhuma). */
	@Nullable
	public static DoJogador doJogador(UUID jogador) {
		return JOGADORES.get(jogador);
	}

	/** Esquece o jogador (o GameTest tira o jogador sintético no fim de cada caçada). */
	public static void esquecer(UUID jogador) {
		JOGADORES.remove(jogador);
	}

	/** A vida que vale: a do jogo, menos o dano virtual com o modo ligado. */
	public static float vida(ServerPlayer j) {
		if (!ligado) {
			return j.getHealth();
		}
		DoJogador d = JOGADORES.get(j.getUUID());
		return d == null ? j.getHealth() : Math.max(0F, j.getHealth() - d.dano);
	}

	// ---------------------------------------------------------------- o dano virtual

	static boolean permitirDano(LivingEntity entidade, DamageSource fonte, float quanto) {
		if (!ligado || !(entidade instanceof ServerPlayer j) || !(fonte.getEntity() instanceof CriaturaDoVirus c)) {
			return true;
		}
		if (j.isDamageSourceBlocked(fonte)) {
			// o escudo erguido: o jogo leva o dano a zero e o bote o desarma (a V4); nada de virtual
			return true;
		}
		float efetivo = depoisDaArmadura(j, fonte, quanto);
		golpe(j, c, efetivo, fonte);
		return false;
	}

	/**
	 * O dano que o jogo tiraria: a armadura e a dureza, a Resistência e a proteção dos encantamentos (o caminho do {@code actuallyHurt}), com
	 * as TAGS do tipo de dano como o jogo ({@code LivingEntity.getDamageAfterArmorAbsorb} e {@code getDamageAfterMagicAbsorb}, :1555-1598 do
	 * 1.20.1; a J3, 26/11/2026): o {@code bypasses_armor} pula a armadura, o {@code bypasses_effects} pula a Resistência e os encantamentos, o
	 * {@code bypasses_resistance} pula a Resistência, o {@code bypasses_enchantments} pula os encantamentos. O susto ({@code DanoDaCriatura.SUSTO})
	 * tem todas: o dano virtual dele é o dano inteiro, e a morte virtual conta (antes, a Resistência V zerava o dano virtual de qualquer fonte).
	 */
	public static float depoisDaArmadura(ServerPlayer j, DamageSource fonte, float quanto) {
		float d = quanto;
		if (!fonte.is(DamageTypeTags.BYPASSES_ARMOR)) {
			d = CombatRules.getDamageAfterAbsorb(d, (float) j.getArmorValue(), (float) j.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
		}
		if (fonte.is(DamageTypeTags.BYPASSES_EFFECTS)) {
			return d;
		}
		if (j.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !fonte.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
			int nivel = (j.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier() + 1) * 5;
			d = Math.max(d * (25 - nivel) / 25.0F, 0.0F);
		}
		if (d <= 0.0F || fonte.is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) {
			return Math.max(d, 0.0F);
		}
		int protecao = EnchantmentHelper.getDamageProtection(j.getArmorSlots(), fonte);
		if (protecao > 0) {
			d = CombatRules.getDamageAfterMagicAbsorb(d, (float) protecao);
		}
		return d;
	}

	/** Um golpe virtual de {@code dano} (já com a armadura) da criatura no jogador (a fonte: o tipo de dano dela, ou o genérico sem ela). */
	public static void golpe(ServerPlayer j, @Nullable CriaturaDoVirus c, float dano) {
		golpe(j, c, dano, c == null ? j.damageSources().generic() : j.damageSources().source(DanoDaCriatura.CHAVE, c));
	}

	/**
	 * O golpe virtual com a fonte de verdade dele (a do {@code doHurtTarget} da criatura): a morte do jogo a recebe igual. O SUSTO (a J3; a
	 * revisão independente, 28/11/2026) não é golpe: a linha {@code susto_virtual}, a conta {@link DoJogador#sustos} (a coluna {@code sustos}
	 * do CSV das arenas) e a causa "o susto" na morte virtual; os golpes e o dano total ficam só dos golpes.
	 */
	static void golpe(ServerPlayer j, @Nullable CriaturaDoVirus c, float dano, DamageSource fonte) {
		DoJogador d = JOGADORES.computeIfAbsent(j.getUUID(), u -> new DoJogador());
		boolean susto = fonte.is(DanoDaCriatura.SUSTO);
		d.dano += dano;
		if (susto) {
			d.sustos++;
		} else {
			d.golpes++;
			d.danoTotal += dano;
		}
		ServerLevel level = j.serverLevel();
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(level.getServer().overworld()).jogador(j.getUUID());
		float vale = vida(j);
		String semente = c == null ? "" : String.format(Locale.ROOT, "; a semente %d", c.getSemente());
		if (susto) {
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "susto_virtual", c == null ? -1.0 : c.distanceTo(j), String.format(Locale.ROOT,
					"o susto: %.1f de dano (a vida cheia: nada o segura); a vida que vale %.1f; susto %d%s", dano, vale, d.sustos, semente));
		} else {
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "golpe_virtual", c == null ? -1.0 : c.distanceTo(j), String.format(Locale.ROOT,
					"%.1f de dano (já com a armadura); a vida que vale %.1f; golpe %d%s", dano, vale, d.golpes, semente));
		}
		if (vale <= 0F) {
			morteVirtual(j, d, fonte, susto ? "o susto" : c == null ? "o golpe virtual" : "o golpe virtual da criatura");
		}
	}

	static void morteVirtual(ServerPlayer j, DoJogador d, DamageSource fonte, String causa) {
		ServerLevel level = j.serverLevel();
		d.mortesVirtuais++;
		d.ultimaMorte = level.getGameTime();
		d.dano = 0F;
		d.timerDaCura = 0;
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(level.getServer().overworld()).jogador(j.getUUID());
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "morte_virtual", -1.0, String.format(Locale.ROOT,
				"%s; a %dª morte virtual; %s; a vida e a fome voltam cheias (o renascer, no lugar)", causa, d.mortesVirtuais, comoTrata()));
		renascer(j);
		comoNoJogo(j, fonte);
	}

	/** O que a morte do modo faz no jogo, em palavras (o CSV). */
	static String comoTrata() {
		return graca ? "a morte do jogo (o MorteNaNoite: a sequência zera; de noite, a graça só se ela o pegou)"
				: "imortal: só se conta, a caçada segue e a sequência fica";
	}

	/**
	 * Com a graça ligada, a morte do modo É a morte do jogo: o {@code MorteNaNoite.depois} com a fonte dela (a sequência zera; de noite, o
	 * {@code DiretorDaNoite.morteDeNoite} decide a graça pela regra da V5-p1 e marca a noite). No modo imortal, nada. Nenhum atalho da graça
	 * aqui (o {@code MorteDoModoTest} confere): a regra mora num lugar só.
	 */
	static void comoNoJogo(ServerPlayer j, DamageSource fonte) {
		if (!graca) {
			return;
		}
		MorteNaNoite.depois(j.server.overworld(), j, fonte);
	}

	/** A vida e a fome cheias, sem sair do lugar (o renascer do modo). */
	static void renascer(ServerPlayer j) {
		j.setHealth(j.getMaxHealth());
		FoodData f = j.getFoodData();
		f.setFoodLevel(20);
		f.setSaturation(5.0F);
		f.setExhaustion(0.0F);
		j.clearFire();
	}

	// ---------------------------------------------------------------- a morte cancelada (o dano de verdade)

	static boolean permitirMorte(LivingEntity entidade, DamageSource fonte, float quanto) {
		if (!ligado || !(entidade instanceof ServerPlayer j)) {
			return true;
		}
		DoJogador d = JOGADORES.computeIfAbsent(j.getUUID(), u -> new DoJogador());
		d.mortesCanceladas++;
		d.dano = 0F;
		renascer(j);
		ServerLevel level = j.serverLevel();
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(level.getServer().overworld()).jogador(j.getUUID());
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "morte_cancelada", -1.0, String.format(Locale.ROOT,
				"por %s (o dano de verdade: %.1f); a %dª cancelada; a vida e a fome voltam cheias; %s", fonte.getMsgId(), quanto,
				d.mortesCanceladas, comoTrata()));
		comoNoJogo(j, fonte);
		return false;
	}

	// ---------------------------------------------------------------- o tique (a cura e o tempo presa)

	/** O tique do modo num mundo (o {@code DiretorDaNoite} chama no fim do tique dele). */
	static void tique(ServerLevel level, EstadoDaNoite estado) {
		if (!ligado) {
			return;
		}
		boolean natural = level.getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION);
		for (ServerPlayer j : level.players()) {
			DoJogador d = JOGADORES.get(j.getUUID());
			if (d != null && d.dano > 0F && j.isAlive()) {
				curar(j, d, natural);
			}
		}
		if (level.getGameTime() % ParametrosDaNoite.SEGUNDO == 0) {
			presa(level, estado);
		}
	}

	/** A cura do dano virtual pelas regras do {@code FoodData.tick} (a vida do jogo está cheia: o jogo não cura, então o modo cura). */
	static void curar(ServerPlayer j, DoJogador d, boolean natural) {
		FoodData f = j.getFoodData();
		boolean cheiaDeVerdade = j.getHealth() >= j.getMaxHealth();
		if (!natural || !cheiaDeVerdade) {
			// a vida do jogo também está ferida: o jogo cura a dele primeiro, e o modo espera
			d.timerDaCura = 0;
			return;
		}
		if (f.getSaturationLevel() > 0.0F && f.getFoodLevel() >= 20) {
			if (++d.timerDaCura >= 10) {
				float s = Math.min(f.getSaturationLevel(), EXAUSTAO_POR_PONTO);
				float pontos = Math.min(d.dano, s / EXAUSTAO_POR_PONTO);
				d.dano -= pontos;
				d.curado += pontos;
				j.causeFoodExhaustion(s);
				d.timerDaCura = 0;
			}
		} else if (f.getFoodLevel() >= 18) {
			if (++d.timerDaCura >= 80) {
				float pontos = Math.min(d.dano, 1.0F);
				d.dano -= pontos;
				d.curado += pontos;
				j.causeFoodExhaustion(EXAUSTAO_POR_PONTO);
				d.timerDaCura = 0;
			}
		} else {
			d.timerDaCura = 0;
		}
		if (d.dano < 0.001F) {
			d.dano = 0F;
		}
	}

	/** Uma vez por segundo: cada criatura do diretor em caça ou procura que quer andar e não sai do lugar conta 1 s presa. */
	static void presa(ServerLevel level, EstadoDaNoite estado) {
		for (UUID id : estado.todasAsAtivas()) {
			Entity e = level.getEntity(id);
			if (!(e instanceof CriaturaDoVirus c) || c.isRemoved()) {
				CRIATURAS.remove(id);
				continue;
			}
			Fase f = c.fase();
			DaCriatura dc = CRIATURAS.computeIfAbsent(id, u -> new DaCriatura());
			Vec3 aqui = c.position();
			if (f != Fase.CACA && f != Fase.PROCURA) {
				dc.antes = aqui;
				continue;
			}
			boolean presa = dc.antes != null && quer(c) && aqui.distanceTo(dc.antes) < PARADA;
			dc.antes = aqui;
			dc.segundosDeCaca++;
			if (presa) {
				dc.segundosPresa++;
				dc.presaNoMinuto++;
			}
			if (dc.segundosDeCaca % MINUTO == 0) {
				ServerPlayer j = c.dono() != null && level.getPlayerByUUID(c.dono()) instanceof ServerPlayer p ? p : null;
				EstadoDoAbrigo a = MetasDoAbrigo.estado(c);
				RegistroDaNoite.evento(level, j, ContextoDaNoite.noite(c), 0F, "presa", j == null ? -1.0 : c.distanceTo(j), String.format(Locale.ROOT,
						"%d s presa no minuto %d de perseguição (o total %d s em %d s); a V4: %d saídas de emergência, %d tiques presa; a semente %d",
						dc.presaNoMinuto, dc.segundosDeCaca / MINUTO, dc.segundosPresa, dc.segundosDeCaca, a == null ? 0 : a.saidas,
						a == null ? 0L : a.tiquesPresa, c.getSemente()));
				dc.presaNoMinuto = 0;
			}
		}
	}

	/** Ela quer andar: o caminho com o fim a mais de 1,5 bloco, ou o passo pedido ao corpo (a regra da saída de emergência da V4). */
	static boolean quer(CriaturaDoVirus c) {
		Path caminho = c.getNavigation().getPath();
		if (caminho != null && !caminho.isDone()) {
			Node fim = caminho.getEndNode();
			if (fim != null && c.position().distanceToSqr(fim.x + 0.5, fim.y, fim.z + 0.5) >= 1.5 * 1.5) {
				return true;
			}
		}
		return Math.abs(c.zza) > 0.01F || Math.abs(c.xxa) > 0.01F;
	}
}
