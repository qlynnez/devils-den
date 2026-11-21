package com.devilsden.criaturas.noite;

import java.util.Locale;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

/**
 * A MORTE NA NOITE (a V5, pacote 1, 20/11/2026; a família V-adv; o pedido da V5, 4.2 e 4.10; a Q22 no padrão do plano). Depois da morte de um
 * jogador no mundo Devils Den (o {@code ServerLivingEntityEvents.AFTER_DEATH}, no fim do {@code die}, depois de cair o que ele carregava):
 * <ul>
 * <li><b>a sequência zera</b> (a de dia também: "a morte zera");</li>
 * <li><b>de noite</b> (12.600 a 23.459, no Overworld): <b>o que cai dura até o dia</b> (o {@code setExtendedLifetime}, 10 min, nos itens que
 * acabaram de cair a ≤ 3 blocos dele), e a noite não é sobrevivida. <b>A graça</b> (o {@link DiretorDaNoite#pego}) só quando ELA o pegou: a
 * morte pela criatura, ou com uma caçadora na CAÇA atrás dele a &lt; 16 blocos (a queda na fuga, o empurrão dela); todas as dele se
 * enterram (e, em grupo, a que o pegou), e daí até o amanhecer só sinais; a noite seguinte vem um degrau abaixo. Nas outras mortes de noite
 * (a queda longe dela, a fome, o fogo dele, o /kill), a caçada segue e o degrau não desce (a revisão independente, 21/11/2026; o plano, a
 * tabela da 2.1: "ela pegou o jogador"; a Q11 no padrão). A mensagem de morte pela criatura é a do tipo de dano da V0
 * ({@code death.attack.devilsden_criaturas.criatura}).</li>
 * </ul>
 */
public final class MorteNaNoite {
	private MorteNaNoite() {
	}

	static void depoisDaMorte(LivingEntity entidade, DamageSource fonte) {
		if (!(entidade instanceof ServerPlayer jogador)) {
			return;
		}
		ServerLevel mundo = jogador.server.overworld();
		if (!DevilsDenTerra.ehMundoDevilsDen(mundo)) {
			return;
		}
		depois(mundo, jogador, fonte);
	}

	/** A morte no mundo do diretor (o {@code TesteDoDiretor.morreu} a chama no mundo do GameTest, sem o portão do mundo Devils Den). */
	static void depois(ServerLevel mundo, ServerPlayer jogador, DamageSource fonte) {
		EstadoDaNoite estado = EstadoDaNoite.de(mundo);
		EstadoDaNoite.Jogador ej = estado.jogador(jogador.getUUID());
		int sequencia = ej.sequencia;
		ej.sequencia = 0;
		estado.setDirty();
		int r = JanelaDaNoite.relogio(mundo.getDayTime());
		boolean deNoite = jogador.level() == mundo && r >= ParametrosDaNoite.NOITE_DE && r <= ParametrosDaNoite.NOITE_ATE;
		CriaturaDoVirus quem = fonte.getEntity() instanceof CriaturaDoVirus c ? c : null;
		int itens = deNoite ? estenderItens(mundo, jogador.getBoundingBox()) : 0;
		RegistroDaNoite.evento(mundo, jogador, ej.degrauDaNoite, 0F, "morte", -1.0, String.format(Locale.ROOT,
				"%s%s; a sequência %d → 0%s", quem != null ? "pela criatura" : "por " + fonte.getMsgId(), deNoite ? ", de noite" : ", de dia",
				sequencia, deNoite ? String.format(Locale.ROOT, "; %d itens até o dia", itens) : ""));
		if (deNoite) {
			// a graça só se ela o pegou (a criatura, ou uma caçadora atrás dele a < 16): o diretor decide
			DiretorDaNoite.morteDeNoite(mundo, jogador, quem, fonte.getMsgId());
		}
	}

	/** O que acabou de cair perto (a idade até 2 tiques, a ≤ 3 blocos da caixa) dura até o dia: o {@code setExtendedLifetime}. */
	public static int estenderItens(ServerLevel level, AABB onde) {
		int n = 0;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, onde.inflate(ParametrosDaNoite.ITEM_DA_MORTE_RAIO))) {
			if (item.getAge() <= ParametrosDaNoite.ITEM_DA_MORTE_IDADE) {
				item.setExtendedLifetime();
				n++;
			}
		}
		return n;
	}
}
