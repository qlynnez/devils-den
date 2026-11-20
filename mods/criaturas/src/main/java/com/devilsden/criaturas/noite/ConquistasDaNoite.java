package com.devilsden.criaturas.noite;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;

/**
 * AS CONQUISTAS DA NOITE (a V5, pacote 1, 20/11/2026; a família V-adv; o pedido da V5, 4.9; a Q20 no padrão do plano): a aba "Devils Den"
 * ({@code data/devilsden_criaturas/advancements/noite/}) ensina as regras da noite. Os critérios são nossos (um {@code PlayerTrigger} do jogo
 * com o id nosso cada, o {@code SimpleCriterionTrigger} do jogo), registrados no começo do mod, antes de os dados carregarem:
 * <ul>
 * <li><b>Devils Den</b> (a raiz da aba): entrar no mundo Devils Den ({@link #ENTROU}, o {@code KitDaPrimeiraNoite});</li>
 * <li><b>A primeira noite</b>: a 1ª noite sobrevivida e contada; <b>Noite 7</b> e <b>Noite 30</b>: a sequência chega a 7 e a 30;</li>
 * <li><b>Ela voltou</b>: a criatura atordoada volta a andar a ≤ 32 blocos (ela não morre); <b>O fogo</b>: o atordoamento pelo fogo a ≤ 32
 * (a FUGINDO da V4; os dois pelo {@link #vigiar}, em todo mundo, a cada segundo);</li>
 * <li><b>A luz</b>: o 1º recuo do facho (a V4 chama {@link #recuouDoFacho}, que é dela: o facho e o recuo);</li>
 * <li><b>No escuro</b>: a noite sobrevivida com uma caçada (≥ 10 s com ela caçando o jogador) e sem luz na mão durante a caçada.</li>
 * </ul>
 * Os textos no lang (pt_br e en_us), PROPOSTA: o dono troca.
 */
public final class ConquistasDaNoite {
	public static final PlayerTrigger ENTROU = criterio("entrou_no_mundo");
	public static final PlayerTrigger PRIMEIRA_NOITE = criterio("primeira_noite");
	public static final PlayerTrigger ELA_VOLTOU = criterio("ela_voltou");
	public static final PlayerTrigger A_LUZ = criterio("a_luz");
	public static final PlayerTrigger O_FOGO = criterio("o_fogo");
	public static final PlayerTrigger NO_ESCURO = criterio("no_escuro");
	public static final PlayerTrigger NOITE_7 = criterio("noite_7");
	public static final PlayerTrigger NOITE_30 = criterio("noite_30");

	/** A última fase vista de cada criatura perto de um jogador (as passagens: atordoou, voltou). */
	private static final Map<UUID, Fase> ULTIMA = new HashMap<>();
	/** As atordoadas que ainda não voltaram a andar. */
	private static final Set<UUID> ATORDOADAS = new HashSet<>();

	private ConquistasDaNoite() {
	}

	private static PlayerTrigger criterio(String nome) {
		return CriteriaTriggers.register(new PlayerTrigger(DevilsDenCriaturas.id(nome)));
	}

	/** Registra os critérios (a carga da classe; o começo do mod, antes dos dados). */
	public static void registrar() {
		DevilsDenCriaturas.LOGGER.debug("[noite] os critérios das conquistas: {}", ENTROU.getId());
	}

	/** A V4 chama: a criatura recuou do facho do jogador (a luz na mão afasta). */
	public static void recuouDoFacho(ServerPlayer jogador) {
		A_LUZ.trigger(jogador);
	}

	/** O fim da noite sobrevivida e contada: a primeira noite, a 7, a 30 e o "No escuro". */
	static void aoSobreviver(ServerLevel level, ServerPlayer jogador, EstadoDaNoite.Jogador ej) {
		if (ej.sequencia >= 1) {
			PRIMEIRA_NOITE.trigger(jogador);
		}
		if (ej.sequencia >= 7) {
			NOITE_7.trigger(jogador);
		}
		if (ej.sequencia >= 30) {
			NOITE_30.trigger(jogador);
		}
		if (ej.tiquesDeCacada >= ParametrosDaNoite.NO_ESCURO_CACADA_MIN && !ej.luzNaCacada) {
			NO_ESCURO.trigger(jogador);
			RegistroDaNoite.evento(level, jogador, ej.degrauDaNoite, 0F, "conquista", -1.0, String.format(java.util.Locale.ROOT,
					"No escuro: %.0f s de caçada sem luz na mão", ej.tiquesDeCacada / (double) ParametrosDaNoite.SEGUNDO));
		}
	}

	/**
	 * A cada segundo, em todo mundo: as criaturas a ≤ 32 de algum jogador. O atordoado (a ATORDOADA, ou a FUGINDO do fogo da V4) marca a
	 * criatura; quando ela volta a andar (a CACA, a PROCURA ou a ESPREITA: depois do levantar, ou da SUMIDA e do sair da terra), "Ela voltou"
	 * aos jogadores a ≤ 32 dela. A entrada na FUGINDO (o degrau do fogo da V4), ou a ATORDOADA com o último dano de fogo, dá "O fogo".
	 */
	static void vigiar(ServerLevel level) {
		if (level.getGameTime() % ParametrosDaNoite.SEGUNDO != 0 || level.players().isEmpty()) {
			return;
		}
		Set<CriaturaDoVirus> perto = new HashSet<>();
		for (ServerPlayer j : level.players()) {
			if (!j.isSpectator()) {
				perto.addAll(level.getEntitiesOfClass(CriaturaDoVirus.class, j.getBoundingBox().inflate(ParametrosDaNoite.CONQUISTA_PERTO)));
			}
		}
		for (CriaturaDoVirus c : perto) {
			Fase agora = c.fase();
			Fase antes = ULTIMA.put(c.getUUID(), agora);
			if (antes == agora) {
				continue;
			}
			boolean atordoou = atordoada(agora) && (antes == null || !atordoada(antes));
			boolean queimou = atordoou && (agora == Fase.FUGINDO || peloFogo(c));
			boolean voltou = !atordoou && ATORDOADAS.contains(c.getUUID()) && (agora == Fase.CACA || agora == Fase.PROCURA || agora == Fase.ESPREITA);
			if (atordoou) {
				ATORDOADAS.add(c.getUUID());
			}
			if (voltou) {
				ATORDOADAS.remove(c.getUUID());
			}
			if (!voltou && !atordoou) {
				continue;
			}
			for (ServerPlayer j : jogadoresPerto(level, c)) {
				if (voltou) {
					ELA_VOLTOU.trigger(j);
				} else if (queimou) {
					O_FOGO.trigger(j);
				}
			}
			DamageSource d = c.getLastDamageSource();
			RegistroDaNoite.evento(level, null, ContextoDaNoite.noite(c), 0F, voltou ? "volta" : "atordoamento", -1.0, voltou
					? "ela voltou a andar (" + agora.name().toLowerCase(java.util.Locale.ROOT) + "; a semente " + c.getSemente() + ")"
					: "atordoada" + (queimou ? " pelo fogo" : d == null ? "" : " por " + d.getMsgId()) + " (a semente " + c.getSemente() + ")");
		}
		if (level.getGameTime() % (60L * ParametrosDaNoite.SEGUNDO) == 0) {
			Set<UUID> vivas = new HashSet<>();
			for (CriaturaDoVirus c : perto) {
				vivas.add(c.getUUID());
			}
			ULTIMA.keySet().retainAll(vivas);
			ATORDOADAS.retainAll(vivas);
		}
	}

	/** O atordoado de qualquer degrau: a ATORDOADA (o acumulado, o grande) ou a FUGINDO (o fogo da V4). */
	static boolean atordoada(Fase f) {
		return f == Fase.ATORDOADA || f == Fase.FUGINDO;
	}

	static boolean peloFogo(CriaturaDoVirus c) {
		DamageSource d = c.getLastDamageSource();
		return (d != null && d.is(DamageTypeTags.IS_FIRE)) || c.isOnFire();
	}

	static List<ServerPlayer> jogadoresPerto(ServerLevel level, CriaturaDoVirus c) {
		double d2 = ParametrosDaNoite.CONQUISTA_PERTO * ParametrosDaNoite.CONQUISTA_PERTO;
		return level.players().stream().filter(j -> !j.isSpectator() && j.distanceToSqr(c) <= d2).toList();
	}

	static void limpar() {
		ULTIMA.clear();
		ATORDOADAS.clear();
	}
}
