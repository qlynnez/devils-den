package com.devilsden.criaturas.noite;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

/**
 * O CONTEXTO DA NOITE de cada criatura posta pelo diretor (a V5, pacote 1, 20/11/2026): o que o diretor diz a ela e o que a caça e o abrigo da
 * V4 LEEM. É o contrato das ordens do diretor (o pedido da V5, seção 6): a noite N, a noite pesada, a pista da região, a contida, o papel, o
 * golpe do ensino e o atordoado do Fácil. Só o diretor ESCREVE.
 * <p>
 * <b>Com a V4 no ramo (o merge do {@code alpha-v4p1}, 20/11/2026 ~04:40):</b> o diretor escreve a noite N e a noite pesada na entidade (o
 * {@code setNoite} e o {@code setPesada}, que o abrigo lê) e manda a pista pelo {@code darPista}; o contexto guarda o resto, pela consulta. A
 * V4 lê a contida, a encenada e o atordoado do Fácil desde o commit {@code 1d10c052} (20/11/2026: o {@code Caca.perceber} não pega alvo novo
 * na contida, o {@code livre()} do {@code canUse} para as metas na encenada, o atordoado × 1,3 do {@code CriaturaDoVirus}; a revisão
 * independente, 21/11/2026, achou a frase velha aqui):
 * <ul>
 * <li>{@link #noite(CriaturaDoVirus)}: o degrau da noite (N1 só arranha e bate; da N2 abre a porta e rói); sem diretor (o {@code /summon},
 * o {@code /dd criatura invocar}), {@link #NOITE_SEM_DIRETOR};</li>
 * <li>{@link #pesada(CriaturaDoVirus)} e {@link #roer(CriaturaDoVirus)}: o roer × 1,3 na noite pesada;</li>
 * <li>{@link #pista(CriaturaDoVirus)}: a REGIÃO que o diretor deu à que procura (nunca o bloco; o raio em {@link #raioDaPista}); a busca da
 * V4 vai para lá;</li>
 * <li>{@link #contida(CriaturaDoVirus)}: a 2ª caçadora da N8 que espera (sem alvo, na PROCURA, com a pista longe): a V4 não a deixa
 * reengajar até o diretor soltar;</li>
 * <li>{@link #encenada(CriaturaDoVirus)}: o vulto e a revelação, que o diretor move sozinho: as metas da V4 não a movem (o {@code canUse}
 * falso);</li>
 * <li>{@link #golpe(CriaturaDoVirus, Entity, float)}: o golpe da caçada de ensino (o teto do dano, o de golpes e a trava da vida);</li>
 * <li>{@link #atordoado(CriaturaDoVirus)}: × 1,3 no tempo do atordoado no Fácil;</li>
 * <li>{@link #podeAssustar(CriaturaDoVirus)} (a J3, 26/11/2026): o susto que mata no escuro, escrito no nascer pelo papel (as encenadas
 * nunca; o ensino sim, desde a 1ª noite).</li>
 * </ul>
 * Mora na memória (a criatura nunca vai para o disco): o diretor tira quando ela sai do mundo, e tudo zera quando o servidor para.
 */
public final class ContextoDaNoite {
	/** A noite de quem nasceu sem o diretor (o {@code /summon}, o GameTest sem contexto): uma noite comum, da N3. */
	public static final int NOITE_SEM_DIRETOR = 3;

	/** O que o diretor diz de uma criatura. */
	public static final class Contexto {
		@Nullable
		public final UUID dono;
		@Nullable
		public final Vaga vaga;
		public final Papel papel;
		public int noite;
		public boolean pesada;
		public int dificuldade = ParametrosDaNoite.NORMAL;
		@Nullable
		public BlockPos pista;
		public double raioDaPista;
		public long pistaNoTique;
		public boolean contida;
		/** O teto do golpe (0: sem teto). */
		public float golpeMaximo;
		/** Os golpes da caçada de ensino (0: sem teto) e os que ela já deu: no último ela se enterra (a AA-1a, o A-10). */
		public int golpesMaximos;
		public int golpesDados;
		/**
		 * O SUSTO (a J3, 26/11/2026): ela pode dar o susto que mata no escuro (a {@code MetaDoSusto})? Escrito no nascer, pelo papel
		 * ({@link #assusta}): as encenadas (o vulto e a revelação) nunca; a caçadora, a espreitadora e o ENSINO sim. O ensino assusta pela
		 * decisão do dono de 22/11/2026 ("desde a 1ª noite": o {@code docs/design/04-ajustes-da-alpha.md}); a trava da vida dos GOLPES do
		 * ensino ({@link ContextoDaNoite#golpe}) segue: só o susto mata na N1.
		 */
		public boolean susto;

		public Contexto(@Nullable UUID dono, @Nullable Vaga vaga, Papel papel, int noite, boolean pesada, int dificuldade) {
			this.dono = dono;
			this.vaga = vaga;
			this.papel = papel;
			this.noite = noite;
			this.pesada = pesada;
			this.dificuldade = dificuldade;
			this.susto = assusta(papel);
		}
	}

	/** O papel que pode dar o susto (a J3): todos, menos as encenadas (o vulto e a revelação, que o diretor move e que nunca atacam). */
	public static boolean assusta(Papel papel) {
		return papel != Papel.VULTO && papel != Papel.REVELACAO;
	}

	/** A criatura pode dar o susto (a J3)? Sem o diretor (o {@code /summon}, os GameTests da V4), a noite comum, a N3: pode. */
	public static boolean podeAssustar(CriaturaDoVirus c) {
		return podeAssustar(de(c));
	}

	/** A conta pura do {@link #podeAssustar(CriaturaDoVirus)}: sem contexto, pode; com ele, o campo escrito no nascer. */
	public static boolean podeAssustar(@Nullable Contexto x) {
		return x == null || x.susto;
	}

	private static final Map<UUID, Contexto> POR_CRIATURA = new HashMap<>();
	/** O golpe do ensino não empurra (a 7ª onda): a resistência ao empurrão, só até o fim do tique em que ele saiu. */
	private static final UUID SEM_EMPURRAO = UUID.fromString("5e3b0c1a-a10e-4d7e-9a5f-0e5e1a5e0a10");
	private static final Set<LivingEntity> SEM_EMPURRAO_AGORA = new HashSet<>();

	private ContextoDaNoite() {
	}

	/** O contexto da criatura, ou null (nasceu sem o diretor). */
	@Nullable
	public static Contexto de(CriaturaDoVirus c) {
		return POR_CRIATURA.get(c.getUUID());
	}

	/** O degrau da noite dela. */
	public static int noite(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x == null ? NOITE_SEM_DIRETOR : x.noite;
	}

	public static boolean pesada(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x != null && x.pesada;
	}

	/** O multiplicador da velocidade do roer: × 1,3 na noite pesada. */
	public static double roer(CriaturaDoVirus c) {
		return pesada(c) ? ParametrosDaNoite.ROER_NA_PESADA : 1.0;
	}

	/** O multiplicador do tempo do atordoado: × 1,3 no Fácil. */
	public static double atordoado(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x != null && x.dificuldade == ParametrosDaNoite.FACIL ? ParametrosDaNoite.FACIL_ATORDOADO : 1.0;
	}

	/** A região que o diretor deu à que procura, ou null. */
	@Nullable
	public static BlockPos pista(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x == null ? null : x.pista;
	}

	public static double raioDaPista(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x == null ? 0.0 : x.raioDaPista;
	}

	/** A que espera (as duas da N8): a V4 não reengaja enquanto contida. */
	public static boolean contida(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x != null && x.contida;
	}

	/** O vulto e a revelação: o diretor a move; as metas da V4 ficam paradas. */
	public static boolean encenada(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x != null && (x.papel == Papel.VULTO || x.papel == Papel.REVELACAO);
	}

	@Nullable
	public static Papel papel(CriaturaDoVirus c) {
		Contexto x = de(c);
		return x == null ? null : x.papel;
	}

	/**
	 * O golpe da caçada de ensino da N1 ("ela vem, bate de 2 a 3 e vai embora": o doc 21 8.9; a AA-1a, o A-10, 22/11/2026): o teto do dano (2
	 * a 3), o teto de golpes (2 a 3, pela semente da noite: no último ela se enterra, e o golpe a mais não sai) e a trava da vida (o golpe
	 * nunca tira o último ponto, nem com a vida que vale do modo de medida, nem com o × 1,5 do Difícil). Fora do ensino, o dano de sempre.
	 */
	public static float golpe(CriaturaDoVirus c, Entity alvo, float dano) {
		Contexto x = de(c);
		float vida = alvo instanceof ServerPlayer j ? ModoDeMedida.vida(j) : alvo instanceof LivingEntity v ? v.getHealth() : Float.MAX_VALUE;
		int antes = x == null ? 0 : x.golpesDados;
		// conta o golpe que FERE (a 8ª onda, a decisão do integrador): na janela de invulnerabilidade dele (os 10 tiques depois de outro
		// dano, de qualquer fonte: o golpe dela, a queda, o fogo, a fome) o golpe do ensino sai com 0 (não fere e não conta); o que o
		// escudo segura também não conta (o jogo o leva a 0). No modo de medida, o golpe virtual não abre a janela: cada um fere e conta
		boolean naJanela = alvo instanceof LivingEntity v && v.invulnerableTime > 10;
		boolean noEscudo = !naJanela && alvo instanceof Player p && p.isDamageSourceBlocked(c.damageSources().source(DanoDaCriatura.CHAVE, c));
		float d = golpe(x, dano, vida, c.level().getDifficulty() == Difficulty.HARD ? 1.5F : 1F, !naJanela);
		if (noEscudo && x != null && x.golpesDados > antes) {
			x.golpesDados--;
		}
		if (!empurra(x) && alvo instanceof LivingEntity v) {
			// sem o empurrão de 0,4 do jogo (a 7ª onda: com a vida em 1,0 pela trava, ele o jogava da beira de uma queda, e a queda matava)
			AttributeInstance r = v.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
			if (r != null && r.getModifier(SEM_EMPURRAO) == null) {
				r.addTransientModifier(new AttributeModifier(SEM_EMPURRAO, "o golpe do ensino não empurra", 1.0,
						AttributeModifier.Operation.ADDITION));
				SEM_EMPURRAO_AGORA.add(v);
			}
		}
		if (x != null && x.golpesMaximos > 0 && antes < x.golpesMaximos && x.golpesDados >= x.golpesMaximos) {
			// o último golpe: ela se enterra (a ordem de sempre do fim do ensino), sem ficar perto dele sem bater
			c.ordenar(Ordem.ENTERRAR);
		}
		return d;
	}

	/**
	 * A conta pura do golpe ({@link #golpe(CriaturaDoVirus, Entity, float)}): o dano que sai, com os tetos do ensino; conta o golpe dado.
	 * {@code escala}: o que o jogo multiplica no golpe de quem não é jogador (1,5 no Difícil).
	 */
	public static float golpe(@Nullable Contexto x, float dano, float vidaDoAlvo, float escala) {
		return golpe(x, dano, vidaDoAlvo, escala, true);
	}

	/** A conta pura; {@code conta} falso: o golpe que cai na janela de invulnerabilidade dele sai com 0 (não fere) e não conta. */
	public static float golpe(@Nullable Contexto x, float dano, float vidaDoAlvo, float escala, boolean conta) {
		if (x == null) {
			return dano;
		}
		float d = x.golpeMaximo > 0F ? Math.min(dano, x.golpeMaximo) : dano;
		if (x.golpesMaximos <= 0) {
			return d;
		}
		if (x.golpesDados >= x.golpesMaximos) {
			return 0F;
		}
		if (!conta) {
			return 0F;
		}
		x.golpesDados++;
		return Math.min(d, Math.max(0F, (vidaDoAlvo - 1F) / escala));
	}

	/** O golpe dela empurra? O do ensino não (a 7ª onda; a regra "deu medo sem matar?" do doc 21 8.9); os outros, como no jogo. */
	public static boolean empurra(@Nullable Contexto x) {
		return x == null || x.golpesMaximos <= 0;
	}

	/** No fim de cada tique do servidor: o empurrão volta a quem o golpe do ensino o tirou. */
	public static void devolverOEmpurrao() {
		for (LivingEntity v : SEM_EMPURRAO_AGORA) {
			AttributeInstance r = v.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
			if (r != null) {
				r.removeModifier(SEM_EMPURRAO);
			}
		}
		SEM_EMPURRAO_AGORA.clear();
	}

	/** Para os GameTests da V4: a criatura sem diretor ganha a noite N (a tabela das portas e do roer). */
	public static void definirNoite(CriaturaDoVirus c, int noite, boolean pesada) {
		Contexto x = de(c);
		if (x == null) {
			x = new Contexto(null, null, Papel.CACADORA, noite, pesada, ParametrosDaNoite.NORMAL);
			POR_CRIATURA.put(c.getUUID(), x);
		}
		x.noite = noite;
		x.pesada = pesada;
		c.setNoite(noite);
		c.setPesada(pesada);
	}

	static void por(CriaturaDoVirus c, Contexto x) {
		POR_CRIATURA.put(c.getUUID(), x);
	}

	static void tirar(UUID criatura) {
		POR_CRIATURA.remove(criatura);
	}

	static void limpar() {
		POR_CRIATURA.clear();
		SEM_EMPURRAO_AGORA.clear();
	}

	/** Quantos contextos vivos (o {@code /dd criatura diretor}). */
	static int quantos() {
		return POR_CRIATURA.size();
	}

	/** Esquece os contextos das criaturas que saíram do mundo. */
	static void esquecerAs(java.util.function.Predicate<UUID> foi) {
		POR_CRIATURA.keySet().removeIf(foi);
	}
}
