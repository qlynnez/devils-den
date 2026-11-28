package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.goals.abrigo.FugirDoCalor;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import org.jetbrains.annotations.Nullable;

/**
 * A ENCENAÇÃO do vulto e da revelação (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.3 e 4.6; o plano da Alpha, 2.1 "A noite como jogo",
 * itens 6 e 10): a criatura da noite (a mesma semente da caçada) sai da terra À VISTA, a 24 a 64 blocos (a revelação, 32 a 48), olha o
 * jogador e vai embora, e o diretor a move sozinho (as metas da V4 ficam paradas pelo {@link ContextoDaNoite#encenada}).
 * <p>
 * <b>O vulto sai da vista andando, nunca some no campo de visão:</b> depois de olhar, ou se enterra ali mesmo no chão mole (a animação do
 * enterrar é a saída à vista que o pedido aceita), ou anda para longe, para fora da vista e para o escuro ({@link LugarDeNascer#saida}); fora
 * da TELA de todos por {@link ParametrosDaNoite#FORA_DA_VISTA}, ela sai do mundo. Se em {@link ParametrosDaNoite#SAIDA_MAX} ainda está à
 * vista, se enterra. A revelação da N1 sempre rasteja para o escuro.
 * <p>
 * "Fora da tela" é o cone largo ({@link LugarDeNascer#naTela}, 80° para cada lado do olhar), não os 60° da {@code Visao}: com o campo de
 * visão alto, a borda da tela larga passa dos 60°, e ela sumia ali, à vista (a revisão independente, 21/11/2026). Os segundos à vista do
 * registro seguem os 60°.
 * <p>
 * <b>A cena no fogo</b> (a Q50 (b) do dono, a J4, 26/11/2026): o lugar perto do fogo serve e ganha nota. Antes de ir embora (andando ou se
 * enterrando), a encenada perto do fogo ou no raio de uma fogueira acesa (o {@code FugirDoCalor.calorAqui}: o anel do raio de 4 a 6 fora da
 * caixa do bônus perto do fogo, a revisão da J4) RECUA DO CALOR (a D8 (2)): o recuo da caça ({@code Caca.recuar}: a marca RECUANDO e o evento 104, a
 * ação "recuo" que já existe) de 1 a 2 s no lugar, olhando o jogador; o {@code FugirDoCalor} não age nela (o {@code livre()}). Cada
 * encenação conta para a medida do fogo ({@link LugarDeNascer#encenacoesNoFogo}).
 */
final class Encenacao {
	enum Passo {
		SAINDO_DA_TERRA, OLHANDO, RECUANDO, INDO, ENTERRANDO
	}

	final CriaturaDoVirus criatura;
	final UUID jogador;
	final Papel papel;
	final boolean chaoMole;
	final int olhar;
	@Nullable
	final MenteDaNoite mente;
	Passo passo = Passo.SAINDO_DA_TERRA;
	int tiques;
	int foraDaVista;
	int vistaTiques;
	/** Ela já recuou do calor (uma vez só), e por quantos tiques. */
	boolean recuou;
	int recuo;

	Encenacao(CriaturaDoVirus criatura, UUID jogador, Papel papel, boolean chaoMole, int olhar, @Nullable MenteDaNoite mente) {
		this.criatura = criatura;
		this.jogador = jogador;
		this.papel = papel;
		this.chaoMole = chaoMole;
		this.olhar = olhar;
		this.mente = mente;
		// a medida do fogo (a J4): a encenação que começa perto do fogo
		LugarDeNascer.contarEncenacao(criatura.level() instanceof ServerLevel s && LugarDeNascer.pertoDoFogo(s, criatura.blockPosition()));
	}

	/** Um tique; falso quando acabou (ela saiu do mundo ou ficou se enterrando). */
	boolean tique(ServerLevel level, RandomSource r) {
		CriaturaDoVirus c = this.criatura;
		if (c.isRemoved()) {
			return false;
		}
		ServerPlayer j = level.getPlayerByUUID(this.jogador) instanceof ServerPlayer p ? p : null;
		this.tiques++;
		if (j != null && c.vistaPor(j)) {
			this.vistaTiques++;
		}
		switch (this.passo) {
			case SAINDO_DA_TERRA -> {
				if (c.fase() != Fase.EMERGINDO) {
					this.passo = Passo.OLHANDO;
					this.tiques = 0;
				}
			}
			case OLHANDO -> {
				if (j != null) {
					olharPara(c, j);
				}
				if (this.tiques >= this.olhar) {
					if (!this.recuou && (LugarDeNascer.pertoDoFogo(level, c.blockPosition()) || FugirDoCalor.calorAqui(c) != null)) {
						this.recuar(level, j, r);
					} else {
						this.sair(level, j, r);
					}
				}
			}
			case RECUANDO -> {
				if (j != null) {
					olharPara(c, j);
				}
				if (this.tiques >= this.recuo) {
					this.sair(level, j, r);
				}
			}
			case INDO -> {
				boolean vista = vistaPorAlguem(level, c);
				this.foraDaVista = vista ? 0 : this.foraDaVista + 1;
				if (this.foraDaVista >= FORA_DA_VISTA) {
					this.registrar(level, j, "vulto_saiu", "saiu da vista andando e saiu do mundo");
					DiretorDaNoite.tirar(level, c);
					c.ordenar(Ordem.RECOLHER);
					return false;
				}
				if (this.tiques >= SAIDA_MAX || c.getNavigation().isDone()) {
					if (vista) {
						this.enterrar(level, j, "não saiu da vista a tempo: se enterra");
					} else {
						this.registrar(level, j, "vulto_saiu", "fora da vista: saiu do mundo");
						DiretorDaNoite.tirar(level, c);
						c.ordenar(Ordem.RECOLHER);
						return false;
					}
				}
			}
			case ENTERRANDO -> {
			}
		}
		return !c.isRemoved();
	}

	/** Perto do fogo, antes de ir: o recuo do calor (a marca RECUANDO e o evento 104, pela caça), de 1 a 2 s, no lugar. */
	private void recuar(ServerLevel level, @Nullable ServerPlayer j, RandomSource r) {
		this.recuou = true;
		this.recuo = RECUO_DA_ENCENACAO_MIN + r.nextInt(RECUO_DA_ENCENACAO_MAX - RECUO_DA_ENCENACAO_MIN + 1);
		this.criatura.getNavigation().stop();
		this.criatura.caca().recuar(this.recuo, 0);
		this.passo = Passo.RECUANDO;
		this.tiques = 0;
		this.registrar(level, j, "vulto_recuou", String.format(Locale.ROOT, "recua do calor por %.1f s antes de ir", this.recuo / (double) SEGUNDO));
	}

	/** Depois de olhar: se enterra no chão mole (o vulto, metade das vezes) ou anda para fora da vista. */
	private void sair(ServerLevel level, @Nullable ServerPlayer j, RandomSource r) {
		if (this.papel == Papel.VULTO && this.chaoMole && r.nextBoolean()) {
			this.enterrar(level, j, "se enterra no chão mole");
			return;
		}
		BlockPos destino = j == null ? null : LugarDeNascer.saida(level, this.criatura, j, r);
		if (destino == null) {
			this.enterrar(level, j, "sem saída fora da vista: se enterra");
			return;
		}
		this.criatura.getNavigation().moveTo(destino.getX() + 0.5, destino.getY(), destino.getZ() + 0.5, SAIDA_VELOCIDADE);
		this.passo = Passo.INDO;
		this.tiques = 0;
		this.registrar(level, j, "vulto_saiu", String.format(Locale.ROOT, "anda para (%d, %d, %d), fora da vista e para o escuro", destino.getX(),
				destino.getY(), destino.getZ()));
	}

	private void enterrar(ServerLevel level, @Nullable ServerPlayer j, String porque) {
		this.passo = Passo.ENTERRANDO;
		this.criatura.getNavigation().stop();
		this.criatura.ordenar(Ordem.ENTERRAR);
		this.registrar(level, j, "vulto_saiu", porque);
	}

	/** O diretor precisa da vaga (a caçada vai nascer) ou a noite acabou: fora da vista, sai do mundo; à vista, se enterra. */
	void encerrar(ServerLevel level, String porque) {
		if (this.criatura.isRemoved() || this.passo == Passo.ENTERRANDO) {
			return;
		}
		ServerPlayer j = level.getPlayerByUUID(this.jogador) instanceof ServerPlayer p ? p : null;
		if (vistaPorAlguem(level, this.criatura)) {
			this.enterrar(level, j, porque + ": se enterra");
		} else {
			this.registrar(level, j, "vulto_saiu", porque + ": fora da vista, saiu do mundo");
			DiretorDaNoite.tirar(level, this.criatura);
			this.criatura.ordenar(Ordem.RECOLHER);
		}
	}

	private void registrar(ServerLevel level, @Nullable ServerPlayer j, String evento, String detalhe) {
		double d = j == null ? -1.0 : this.criatura.distanceTo(j);
		int degrau = this.mente == null ? ContextoDaNoite.noite(this.criatura) : this.mente.plano.degrau;
		float intensidade = this.mente == null ? 0F : this.mente.intensidade();
		RegistroDaNoite.evento(level, j, degrau, intensidade, evento, d, String.format(Locale.ROOT, "%s (%s; à vista %.1f s)",
				detalhe, this.papel.name().toLowerCase(Locale.ROOT), this.vistaTiques / (double) SEGUNDO));
	}

	static void olharPara(CriaturaDoVirus c, ServerPlayer j) {
		c.getLookControl().setLookAt(j, 30.0F, 30.0F);
		float yaw = (float) (Mth.atan2(j.getZ() - c.getZ(), j.getX() - c.getX()) * Mth.RAD_TO_DEG) - 90.0F;
		c.setYRot(yaw);
		c.setYBodyRot(yaw);
	}

	/** Ela pode estar na tela de alguém (o cone largo, sem bloco no caminho): a decisão de tirar do mundo só sai fora da tela de todos. */
	static boolean vistaPorAlguem(ServerLevel level, CriaturaDoVirus c) {
		for (ServerPlayer p : level.players()) {
			if (!p.isSpectator() && LugarDeNascer.naTelaDe(p, c)) {
				return true;
			}
		}
		return false;
	}
}
