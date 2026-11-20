package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.noite.MenteDaNoite.Estado;
import com.devilsden.criaturas.noite.MenteDaNoite.Olhar;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;
import com.devilsden.criaturas.noite.MenteDaNoite.Pedido;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;
import com.devilsden.criaturas.noite.MenteDaNoite.VagaVista;
import com.devilsden.nucleo.Medo;
import com.devilsden.terra.DevilsDenTerra;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * O DIRETOR DA NOITE (o esqueleto da V0; a V5, pacote 1, 20/11/2026, a família V-d, o completou; o pedido da V5, seção 4; o plano da Alpha, 2.1
 * "A noite como jogo" e "O diretor da noite: nosso, não o nascer dos biomas"). Roda no fim do tique de cada mundo, SÓ no Overworld do mundo
 * Devils Den. É a COLA entre o mundo e a {@link MenteDaNoite} (a conta pura, uma por jogador e por noite, sobre o {@link PlanoDaNoite}):
 * <ol>
 * <li><b>o relógio:</b> o salto (o comando de tempo: a noite não conta); a borda das 13.000 (o título "Noite N") e a das 23.459 (o fechamento:
 * a sequência, o recorde, o degrau, as conquistas, o título "Noite N sobrevivida");</li>
 * <li><b>a faixa</b> (a V0): fora de [12.600, 23.459] ou com a regra {@link #REGRA} desligada, RECOLHE todas na hora; no fim da noite e no
 * Pacífico, todas se ENTERRAM;</li>
 * <li><b>a mente de cada jogador</b>, uma vez por segundo (cada jogador na sua fase do segundo), de 11.700 a 23.459: o que se vê (as vagas, a
 * vida perdida, a luz na mão, o grupo) vira o {@link Olhar}, e os pedidos dela viram o mundo: os sinais, o chamado, o {@code Medo}, a
 * Escuridão, as buscas do nascer e da encenação, a pista, a contida, o enterrar;</li>
 * <li><b>as buscas</b> ({@link LugarDeNascer}), espalhadas: até {@link #LUGARES_POR_TIQUE} lugares por tique, SÓ em chunk que tica; a
 * semente escolhida pela memória e pelo contexto ({@link SelecaoPeloContexto}) ANTES do {@code addFreshEntity};</li>
 * <li><b>as encenações</b> ({@link Encenacao}): o vulto e a revelação, que saem da vista andando.</li>
 * </ol>
 * O {@code SemMobsComunsMixin} e as listas vazias dos biomas ficam: só as nossas criaturas nascem. A criatura nunca vai para o disco: o que
 * dura mora no {@link EstadoDaNoite}; a mente e as buscas, só na memória (o plano se refaz igual pela semente depois de recarregar o mundo).
 */
public final class DiretorDaNoite {
	/** A regra {@code /gamerule criaturasDaNoite}: ligada; os roteiros antigos que entram na noite a desligam. */
	public static final GameRules.Key<GameRules.BooleanValue> REGRA = GameRuleRegistry.register("criaturasDaNoite", GameRules.Category.SPAWNING,
			GameRuleFactory.createBooleanRule(true));

	static final long SAL_SEMENTE = 0xA1FA_0003L;
	static final long SAL_VAGA = 0xA1FA_0503L;
	static final long SAL_PESADA = 0xA1FA_0504L;
	static final long SAL_NOITE = 0xA1FA_0505L;

	public static final int DISTANCIA_MIN = NASCER_PERTO;
	public static final int DISTANCIA_MAX = NASCER_LONGE;
	/** Os lugares tentados por tique (a busca espalhada), somadas todas as buscas. */
	public static final int LUGARES_POR_TIQUE = 6;
	public static final double LONGE_DO_NASCER = LONGE_DO_PONTO_DE_NASCER;
	static final int ATUALIZA_A_CADA = 20;

	/** O que o diretor guarda de um mundo enquanto roda (não salvo). */
	static final class DoMundo {
		final Map<UUID, MenteDaNoite> mentes = new HashMap<>();
		final Map<UUID, Long> diaDaMente = new HashMap<>();
		final List<Busca> buscas = new ArrayList<>();
		final List<Encenacao> encenacoes = new ArrayList<>();
		final Map<UUID, Float> vidaAntes = new HashMap<>();
		final Map<UUID, String> ultimoTitulo = new HashMap<>();
		long dayTimeAntes = Long.MIN_VALUE;
		long saltoNoDia = Long.MIN_VALUE;
	}

	enum TipoDeBusca {
		CACADA, VULTO, REVELACAO
	}

	/** Uma busca de lugar, espalhada por tiques: a do nascer de uma vaga ou a de uma encenação. */
	static final class Busca {
		final UUID jogador;
		final TipoDeBusca tipo;
		final Vaga vaga;
		final Papel papel;
		final int golpe;
		final long limite;
		final long preferirAte;
		@Nullable
		LugarDeNascer.Achado melhor;

		Busca(UUID jogador, TipoDeBusca tipo, Vaga vaga, Papel papel, int golpe, long limite, long preferirAte) {
			this.jogador = jogador;
			this.tipo = tipo;
			this.vaga = vaga;
			this.papel = papel;
			this.golpe = golpe;
			this.limite = limite;
			this.preferirAte = preferirAte;
		}
	}

	private static final Map<ServerLevel, DoMundo> MUNDOS = new WeakHashMap<>();

	private DiretorDaNoite() {
	}

	public static void iniciar() {
		ConquistasDaNoite.registrar();
		ModoDeMedida.iniciar();
		ServerTickEvents.END_WORLD_TICK.register(DiretorDaNoite::tique);
		ServerTickEvents.END_WORLD_TICK.register(ConquistasDaNoite::vigiar);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> KitDaPrimeiraNoite.aoEntrar(handler.player));
		ServerLivingEntityEvents.AFTER_DEATH.register(MorteNaNoite::depoisDaMorte);
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> {
			MUNDOS.clear();
			ContextoDaNoite.limpar();
			ConquistasDaNoite.limpar();
		});
	}

	static DoMundo mundo(ServerLevel level) {
		return MUNDOS.computeIfAbsent(level, l -> new DoMundo());
	}

	static void tique(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD || !DevilsDenTerra.ehMundoDevilsDen(level)) {
			return;
		}
		tiqueNoMundo(level);
	}

	/** O tique do diretor num mundo (o GameTest o chama direto no mundo plano, pelo {@link TesteDoDiretor}). */
	static void tiqueNoMundo(ServerLevel level) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DoMundo m = mundo(level);
		long dt = level.getDayTime();
		long antes = m.dayTimeAntes;
		m.dayTimeAntes = dt;
		if (antes != Long.MIN_VALUE && dt - antes != 0 && dt - antes != 1) {
			marcarSalto(level, estado, m, antes, dt);
		}
		if (antes != Long.MIN_VALUE && dt - antes == 1) {
			if (TitulosDaNoite.passou(antes, dt, TITULO_COMECO)) {
				titulosDoComeco(level, estado, m);
			}
			if (TitulosDaNoite.passou(antes, dt, TITULO_FIM)) {
				fecharTodas(level, estado, m);
			}
		}
		if (level.getGameTime() % ATUALIZA_A_CADA == 0) {
			fecharAtrasadas(level, estado, m, dt);
		}
		boolean regra = level.getGameRules().getBoolean(REGRA);
		boolean pacifico = level.getDifficulty() == Difficulty.PEACEFUL;
		boolean podeHaver = JanelaDaNoite.podeHaver(dt);
		if (!podeHaver || !regra) {
			recolherTodas(level, estado);
			m.buscas.clear();
			m.encenacoes.clear();
		} else if (pacifico || JanelaDaNoite.cavar(dt)) {
			ordenarTodas(level, estado, Ordem.ENTERRAR);
			m.buscas.clear();
		}
		if (level.getGameTime() % ATUALIZA_A_CADA == 0) {
			estado.atualizar(level);
		}
		int r = JanelaDaNoite.relogio(dt);
		if (regra && r >= MENTE_DE && r <= JanelaDaNoite.FIM) {
			for (ServerPlayer j : List.copyOf(level.players())) {
				if (!j.isSpectator() && Math.floorMod(level.getGameTime() + fase(j.getUUID()), (long) SEGUNDO) == 0) {
					passoDoJogador(level, estado, m, j, dt, pacifico);
				}
			}
		}
		if (regra && podeHaver && !pacifico) {
			buscar(level, estado, m, dt);
			m.encenacoes.removeIf(e -> !e.tique(level, level.random));
		}
		// (a V5, pacote 2) o modo de medida: a cura do dano virtual e o tempo presa
		ModoDeMedida.tique(level, estado);
	}

	/** A fase do segundo de cada jogador (espalha as mentes pelos tiques). */
	static int fase(UUID jogador) {
		return Math.floorMod(jogador.hashCode(), SEGUNDO);
	}

	// ---------------------------------------------------------------- a noite de cada jogador

	static void passoDoJogador(ServerLevel level, EstadoDaNoite estado, DoMundo m, ServerPlayer j, long dt, boolean pacifico) {
		UUID u = j.getUUID();
		long dia = JanelaDaNoite.noite(dt);
		int r = JanelaDaNoite.relogio(dt);
		EstadoDaNoite.Jogador ej = estado.jogador(u);
		abrirNoite(level, estado, m, ej, j, dia);
		MenteDaNoite mente = mente(level, m, ej, j, dia);
		boolean presente = j.isAlive() && j.gameMode.getGameModeForPlayer().isSurvival();
		if (r >= NOITE_DE && r <= NOITE_ATE) {
			if (presente) {
				ej.presenca += SEGUNDO;
			}
			if (pacifico) {
				ej.pacifico = true;
			}
			estado.setDirty();
		}
		// (a V5, pacote 2) com o modo de medida, a vida que vale (a do jogo menos o dano virtual)
		float vida = ModoDeMedida.vida(j);
		Float vidaAntes = m.vidaAntes.put(u, vida);
		float perdida = vidaAntes == null ? 0F : Math.max(0F, vidaAntes - vida);
		VagaVista[] vagas = new VagaVista[Vaga.values().length];
		boolean viuPerto = false;
		boolean quase = false;
		for (Vaga v : Vaga.values()) {
			CriaturaDoVirus c = estado.ativa(level, u, v);
			if (c == null) {
				vagas[v.ordinal()] = VagaVista.NENHUMA;
				continue;
			}
			double d = c.distanceTo(j);
			boolean vista = c.vistaPor(j);
			vagas[v.ordinal()] = new VagaVista(true, c.fase(), d, vista, c.getTarget() == j, c.hasLineOfSight(j));
			if (vista) {
				lembrar(level, estado, ej, mente, j, c);
				viuPerto |= d < INT_PERTO;
			}
			quase |= v.cacadora() && c.fase() == Fase.CACA && d <= QUASE_GOLPE && perdida <= 0F;
		}
		for (Encenacao e : m.encenacoes) {
			if (e.jogador.equals(u) && !e.criatura.isRemoved() && e.criatura.vistaPor(j)) {
				lembrar(level, estado, ej, mente, j, e.criatura);
				viuPerto |= e.criatura.distanceTo(j) < INT_PERTO;
			}
		}
		int[] grupo = grupo(level, m, j);
		Olhar o = new Olhar(r, pacifico, level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING), presente, perdida, seguraLuz(j), quase,
				viuPerto, grupo[0], grupo[1], vagas);
		for (Pedido p : mente.passo(o)) {
			cumprir(level, estado, m, ej, mente, j, p);
			if (p.tipo() == MenteDaNoite.Tipo.SUMIU && p.vaga() != null) {
				// a que saiu do mundo sumida (a V4) ou atordoada volta quando o tempo dela acabaria
				EstadoDaNoite.Registro reg = ej.vaga(p.vaga());
				int falta = reg == null ? 0 : Math.max(reg.sumida, reg.atordoado);
				if (falta > 0) {
					mente.voltarEm(p.vaga(), r + falta);
					RegistroDaNoite.evento(level, j, mente.plano.degrau, mente.intensidade(), "sumiu", -1.0, String.format(Locale.ROOT,
							"%s saiu do mundo %s: volta em %.1f s, o resto do tempo dela", nome(p.vaga()), reg.sumida > 0 ? "sumida" : "atordoada",
							falta / (double) SEGUNDO));
					reg.sumida = 0;
					reg.atordoado = 0;
				}
			}
		}
		ej.tiquesDeCacada = mente.tiquesDeCacada();
		ej.luzNaCacada = mente.luzNaCacada();
	}

	/** Abre a conta da noite do jogador (o degrau da noite, a atração, a noite pesada); fecha a anterior que ficou aberta. */
	static void abrirNoite(ServerLevel level, EstadoDaNoite estado, DoMundo m, EstadoDaNoite.Jogador ej, ServerPlayer j, long dia) {
		if (ej.diaDaConta == dia) {
			return;
		}
		if (!ej.fechada && ej.diaDaConta != Long.MIN_VALUE) {
			fechar(level, estado, m, j.getUUID(), ej, j, false);
		}
		ej.diaDaConta = dia;
		ej.presenca = 0;
		ej.pacifico = false;
		ej.salto = m.saltoNoDia == dia;
		ej.pego = false;
		ej.fechada = false;
		ej.tiquesDeCacada = 0;
		ej.luzNaCacada = false;
		BlockPos aqui = j.blockPosition();
		boolean perto = ej.ancora != null && ej.ancora.closerThan(aqui, ATRACAO_PERTO);
		ej.ficou = Escalada.ficou(ej.ficou, perto);
		if (!perto) {
			ej.ancora = aqui;
		}
		int dificuldade = level.getDifficulty().getId();
		ej.degrauDaNoite = Escalada.degrauDaNoite(ej.degrau, dificuldade, ej.ficou);
		Sorte s = new Sorte(Genomas.mistura(level.getSeed() ^ SAL_PESADA ^ misturaDoJogador(j.getUUID()) ^ Genomas.mistura(dia)));
		if (ej.degrauDaNoite >= PESADA_DESDE && ej.proximaPesada < 0) {
			ej.proximaPesada = Escalada.primeiraPesada(ej.noitesContadas, s);
		}
		ej.pesadaHoje = Escalada.pesada(ej.degrauDaNoite, ej.noitesContadas, ej.proximaPesada, ej.ultimaPesada);
		if (ej.pesadaHoje) {
			ej.ultimaPesada = ej.noitesContadas;
			ej.proximaPesada = Escalada.proximaPesada(ej.noitesContadas, s);
		}
		estado.setDirty();
		m.mentes.remove(j.getUUID());
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "noite", -1.0, String.format(Locale.ROOT,
				"abre a noite %d: degrau %d (o do jogador %d, ficou %d%s)%s; sequência %d, recorde %d, noites contadas %d", dia, ej.degrauDaNoite,
				ej.degrau, ej.ficou, dificuldade == DIFICIL ? ", o Difícil" : "", ej.pesadaHoje ? "; a NOITE PESADA" : "", ej.sequencia, ej.recorde,
				ej.noitesContadas));
	}

	static MenteDaNoite mente(ServerLevel level, DoMundo m, EstadoDaNoite.Jogador ej, ServerPlayer j, long dia) {
		UUID u = j.getUUID();
		MenteDaNoite mente = m.mentes.get(u);
		Long d = m.diaDaMente.get(u);
		if (mente == null || d == null || d != dia) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(sementeDaNoite(level, u, dia), ej.degrauDaNoite, level.getDifficulty().getId(), ej.pesadaHoje);
			mente = new MenteDaNoite(plano, ej.pego);
			m.mentes.put(u, mente);
			m.diaDaMente.put(u, dia);
			// a mente refeita no meio da noite (o /dd criatura noite) adota as que já estão no mundo
			EstadoDaNoite estado = EstadoDaNoite.de(level);
			for (Vaga v : Vaga.values()) {
				CriaturaDoVirus c = estado.ativa(level, u, v);
				Papel p = c == null ? null : ContextoDaNoite.papel(c);
				if (p != null && !ej.pego) {
					mente.adotar(v, p, JanelaDaNoite.relogio(level.getDayTime()));
				}
			}
			RegistroDaNoite.evento(level, j, plano.degrau, 0F, "plano", -1.0, plano.resumo());
		}
		return mente;
	}

	/**
	 * Fecha a conta da noite: contou (≥ 90% presente, em sobrevivência, sem o Pacífico, sem comando de tempo, e pela borda natural)? sobreviveu
	 * (contou e não foi pego)? O degrau, as noites contadas, a sequência e o recorde; o título e as conquistas a quem sobreviveu.
	 */
	static void fechar(ServerLevel level, EstadoDaNoite estado, DoMundo m, UUID u, EstadoDaNoite.Jogador ej, @Nullable ServerPlayer j,
			boolean natural) {
		if (ej.fechada) {
			return;
		}
		ej.fechada = true;
		boolean contou = natural && Escalada.contou(ej.presenca, ej.pacifico, ej.salto);
		boolean sobreviveu = contou && !ej.pego;
		if (contou) {
			ej.noitesContadas++;
		}
		int degrauAntes = ej.degrau;
		ej.degrau = Escalada.proximoDegrau(ej.degrau, contou, ej.pego);
		if (sobreviveu) {
			ej.sequencia++;
			ej.recorde = Math.max(ej.recorde, ej.sequencia);
		}
		estado.setDirty();
		MenteDaNoite mente = m.mentes.get(u);
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, mente == null ? 0F : mente.intensidade(), "fim_da_noite", -1.0,
				String.format(Locale.ROOT, "a noite %d %s: presença %.0f%%%s%s%s; o degrau %d → %d; a sequência %d, o recorde %d", ej.diaDaConta,
						sobreviveu ? "SOBREVIVIDA" : contou ? "contada (pego)" : natural ? "NÃO CONTOU" : "fechada sem a borda (não conta)",
						100.0 * ej.presenca / TIQUES_DA_NOITE, ej.pacifico ? ", passou pelo Pacífico" : "", ej.salto ? ", com comando de tempo" : "",
						ej.pego ? ", pego" : "", degrauAntes, ej.degrau, ej.sequencia, ej.recorde));
		if (j != null && sobreviveu) {
			TitulosDaNoite.fim(j, ej.sequencia, ej.recorde);
			m.ultimoTitulo.put(u, "fim " + ej.sequencia + " " + ej.recorde);
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "titulo", -1.0, String.format(Locale.ROOT, "Noite %d sobrevivida — recorde: %d",
					ej.sequencia, ej.recorde));
			ConquistasDaNoite.aoSobreviver(level, j, ej);
		}
	}

	/** A borda natural das 23.459: fecha a noite de todos os que têm a conta aberta. */
	static void fecharTodas(ServerLevel level, EstadoDaNoite estado, DoMundo m) {
		long dia = JanelaDaNoite.noite(level.getDayTime());
		for (Map.Entry<UUID, EstadoDaNoite.Jogador> e : estado.jogadores().entrySet()) {
			EstadoDaNoite.Jogador ej = e.getValue();
			if (!ej.fechada && ej.diaDaConta == dia) {
				fechar(level, estado, m, e.getKey(), ej, level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p ? p : null, true);
			}
		}
	}

	/** As contas que ficaram abertas: o dia mudou, ou o relógio saiu da noite por salto. Fecham sem contar. */
	static void fecharAtrasadas(ServerLevel level, EstadoDaNoite estado, DoMundo m, long dt) {
		long dia = JanelaDaNoite.noite(dt);
		int r = JanelaDaNoite.relogio(dt);
		boolean naNoite = r >= MENTE_DE && r <= JanelaDaNoite.FIM;
		for (Map.Entry<UUID, EstadoDaNoite.Jogador> e : estado.jogadores().entrySet()) {
			EstadoDaNoite.Jogador ej = e.getValue();
			if (!ej.fechada && ej.diaDaConta != Long.MIN_VALUE && (ej.diaDaConta != dia || !naNoite)) {
				fechar(level, estado, m, e.getKey(), ej, level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p ? p : null, false);
			}
		}
	}

	/**
	 * O relógio saltou (o {@code /time}, outro mod). O salto que cai DENTRO da noite (12.600 a 23.459) ou sai de dentro dela faz a noite aberta
	 * não contar (a de hoje, e a que abrir hoje depois do salto); o salto de dia, fora da noite, não mexe na noite que vem.
	 */
	static void marcarSalto(ServerLevel level, EstadoDaNoite estado, DoMundo m, long antes, long dt) {
		int rAntes = JanelaDaNoite.relogio(antes);
		int rDepois = JanelaDaNoite.relogio(dt);
		boolean dentroAntes = rAntes >= NOITE_DE && rAntes <= NOITE_ATE;
		boolean dentroDepois = rDepois >= NOITE_DE && rDepois <= NOITE_ATE;
		if (!dentroAntes && !dentroDepois) {
			return;
		}
		if (dentroDepois) {
			m.saltoNoDia = JanelaDaNoite.noite(dt);
		}
		boolean algum = false;
		for (EstadoDaNoite.Jogador ej : estado.jogadores().values()) {
			if (!ej.fechada) {
				ej.salto = true;
				algum = true;
			}
		}
		if (algum) {
			estado.setDirty();
			RegistroDaNoite.evento(level, null, 0, 0F, "salto", -1.0, String.format(Locale.ROOT,
					"o relógio saltou de %d para %d: a noite aberta não conta", JanelaDaNoite.relogio(antes), JanelaDaNoite.relogio(dt)));
		}
	}

	/** A borda das 13.000: "Noite N" a cada jogador (N = a sequência dele + 1). */
	static void titulosDoComeco(ServerLevel level, EstadoDaNoite estado, DoMundo m) {
		for (ServerPlayer j : level.players()) {
			if (j.isSpectator()) {
				continue;
			}
			EstadoDaNoite.Jogador ej = estado.jogador(j.getUUID());
			int n = ej.sequencia + 1;
			TitulosDaNoite.comeco(j, n);
			m.ultimoTitulo.put(j.getUUID(), "comeco " + n);
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "titulo", -1.0, "Noite " + n);
		}
	}

	// ---------------------------------------------------------------- os pedidos da mente

	static void cumprir(ServerLevel level, EstadoDaNoite estado, DoMundo m, EstadoDaNoite.Jogador ej, MenteDaNoite mente, ServerPlayer j,
			Pedido p) {
		UUID u = j.getUUID();
		int degrau = mente.plano.degrau;
		float intensidade = mente.intensidade();
		long agora = level.getGameTime();
		switch (p.tipo()) {
			case CHAMADO -> {
				Vec3 onde = new Vec3(j.getX() - 48.0, j.getY() + 8.0, j.getZ() + (level.random.nextDouble() - 0.5) * 32.0);
				boolean tocou = SonsDoDiretor.tocar(j, SonsDoDiretor.Som.CHAMADO, onde, 3.5F, 0.9F);
				RegistroDaNoite.evento(level, j, degrau, intensidade, "chamado", 48.0, tocou ? "o som longe, no pôr do sol" : "o som longe (mudo até a V6)");
			}
			case PRESSAGIO -> {
				Vec3 onde = SinaisDaNoite.longeDo(j, level.random, 48.0, 64.0);
				boolean tocou = SonsDoDiretor.tocar(j, SonsDoDiretor.Som.PRESSAGIO, onde, 4.0F, 0.8F);
				RegistroDaNoite.evento(level, j, degrau, intensidade, "pressagio", -1.0, "a noite pesada: o vento morre no pôr do sol"
						+ (tocou ? "; o som longe" : ""));
			}
			case SINAL, SINAL_FALSO, REAVISO -> sinal(level, estado, m, mente, j, p);
			case REVELACAO -> {
				int r = JanelaDaNoite.relogio(level.getDayTime());
				long limite = agora + Math.max(SEGUNDO, JanelaDaNoite.REVELACAO_FIM - r);
				trocarBusca(m, new Busca(u, TipoDeBusca.REVELACAO, Vaga.PRINCIPAL, Papel.REVELACAO, 0, limite, agora + 2 * SEGUNDO));
			}
			case VULTO -> trocarBusca(m, new Busca(u, TipoDeBusca.VULTO, Vaga.PRINCIPAL, Papel.VULTO, 0, agora + ENCENAR_BUSCA,
					agora + ENCENAR_BUSCA / 2));
			case NASCER -> trocarBusca(m, new Busca(u, TipoDeBusca.CACADA, p.vaga(), p.papel(), p.tiques(), agora + NASCER_ESPERA, agora + 10));
			case CONTATO -> RegistroDaNoite.evento(level, j, degrau, intensidade, "contato", p.raio(), String.format(Locale.ROOT,
					"%s chegou a < 16, %.1f s depois de nascer", nome(p.vaga()), p.tiques() / (double) SEGUNDO));
			case SUMIU -> RegistroDaNoite.evento(level, j, degrau, intensidade, "sumiu", -1.0, nome(p.vaga())
					+ " saiu do mundo (o chunk, a saída de emergência); volta depois do intervalo");
			case PISTA -> {
				CriaturaDoVirus c = estado.ativa(level, u, p.vaga());
				ContextoDaNoite.Contexto x = c == null ? null : ContextoDaNoite.de(c);
				if (x != null) {
					x.pista = pontoA(level, j, p.raio(), level.random);
					x.raioDaPista = p.raio();
					x.pistaNoTique = agora;
					c.darPista(x.pista);
					RegistroDaNoite.evento(level, j, degrau, intensidade, "pista", c.distanceTo(j), String.format(Locale.ROOT, "%s: %s, em (%d, %d, %d)",
							nome(p.vaga()), p.porque(), x.pista.getX(), x.pista.getY(), x.pista.getZ()));
				}
			}
			case CONTER -> {
				CriaturaDoVirus c = estado.ativa(level, u, p.vaga());
				ContextoDaNoite.Contexto x = c == null ? null : ContextoDaNoite.de(c);
				if (c != null && x != null) {
					Vec3 oposto = c.position().subtract(j.position()).multiply(1.0, 0.0, 1.0).normalize().scale(p.raio()).add(j.position());
					c.setTarget(null);
					c.ordenar(Ordem.PROCURAR);
					x.contida = true;
					x.pista = BlockPos.containing(oposto);
					x.raioDaPista = p.raio();
					x.pistaNoTique = agora;
					c.darPista(x.pista);
					RegistroDaNoite.evento(level, j, degrau, intensidade, "contida", c.distanceTo(j), nome(p.vaga()) + ": " + p.porque());
				}
			}
			case SOLTAR -> {
				CriaturaDoVirus c = estado.ativa(level, u, p.vaga());
				ContextoDaNoite.Contexto x = c == null ? null : ContextoDaNoite.de(c);
				if (c != null && x != null) {
					x.contida = false;
					c.setTarget(j);
					c.ordenar(Ordem.CACAR);
					RegistroDaNoite.evento(level, j, degrau, intensidade, "solta", c.distanceTo(j), nome(p.vaga()) + ": " + p.porque());
				}
			}
			case ENTERRAR -> {
				m.buscas.removeIf(b -> b.jogador.equals(u) && b.tipo == TipoDeBusca.CACADA && b.vaga == p.vaga());
				CriaturaDoVirus c = estado.ativa(level, u, p.vaga());
				if (c != null) {
					c.ordenar(Ordem.ENTERRAR);
				}
				RegistroDaNoite.evento(level, j, degrau, intensidade, "enterrar", c == null ? -1.0 : c.distanceTo(j), nome(p.vaga()) + ": " + p.porque());
			}
			case MEDO -> {
				Medo.enviar(j, p.nivel(), p.tiques());
				RegistroDaNoite.evento(level, j, degrau, intensidade, "medo", -1.0, String.format(Locale.ROOT, "%.2f segurado %.1f s (%s)", p.nivel(),
						p.tiques() / (double) SEGUNDO, p.porque()));
			}
			case ESCURIDAO -> {
				j.addEffect(new MobEffectInstance(MobEffects.DARKNESS, p.tiques(), 0, false, false, false));
				RegistroDaNoite.evento(level, j, degrau, intensidade, "escuridao", -1.0, String.format(Locale.ROOT, "o pulso de %.1f s (%s)",
						p.tiques() / (double) SEGUNDO, p.porque()));
			}
			case QUEDA_DO_VENTO -> RegistroDaNoite.evento(level, j, degrau, intensidade, "queda_do_vento", -1.0, String.format(Locale.ROOT,
					"o vento cai por %.1f s, sem caçada", p.tiques() / (double) SEGUNDO));
			case NASCEU -> {
			}
		}
	}

	/** Os sinais: o aviso e a volta (o som longe, da V6), o sinal de verdade (perto dela) e o alarme falso (longe, no mundo). */
	static void sinal(ServerLevel level, EstadoDaNoite estado, DoMundo m, MenteDaNoite mente, ServerPlayer j, Pedido p) {
		RandomSource r = level.random;
		boolean aviso = p.tipo() == MenteDaNoite.Tipo.REAVISO || p.vaga() != null;
		boolean falso = p.tipo() == MenteDaNoite.Tipo.SINAL_FALSO;
		String evento = aviso ? "aviso" : falso ? "alarme_falso" : "sinal";
		Vec3 centro;
		String feito;
		if (aviso) {
			centro = SinaisDaNoite.longeDo(j, r, 40.0, 48.0);
			boolean tocou = SonsDoDiretor.tocar(j, SonsDoDiretor.Som.AVISO, centro, 3.0F, 1.0F);
			feito = tocou ? "o som longe" : "o som longe (mudo até a V6)";
		} else {
			CriaturaDoVirus perto = falso ? null : algumaDele(level, estado, m, j.getUUID());
			centro = perto != null ? perto.position() : SinaisDaNoite.longeDo(j, r, SINAL_PERTO, SINAL_LONGE);
			String mundo = SinaisDaNoite.doMundo(level, j, centro, r);
			if (mundo != null) {
				feito = mundo;
			} else {
				boolean tocou = SonsDoDiretor.tocar(j, SonsDoDiretor.Som.LONGE, centro, 2.5F, 1.0F);
				feito = tocou ? "o som longe" : "o som longe (mudo até a V6)";
			}
		}
		RegistroDaNoite.evento(level, j, mente.plano.degrau, mente.intensidade(), evento, centro.distanceTo(j.position()), feito + "; " + p.porque());
	}

	// ---------------------------------------------------------------- as buscas e o nascer

	/** Põe a busca, trocando a que já havia para a mesma vaga do mesmo jogador (o pedido de novo). */
	static void trocarBusca(DoMundo m, Busca nova) {
		m.buscas.removeIf(b -> b.jogador.equals(nova.jogador) && b.tipo == nova.tipo && b.vaga == nova.vaga);
		m.buscas.add(nova);
	}

	static void buscar(ServerLevel level, EstadoDaNoite estado, DoMundo m, long dt) {
		int orcamento = LUGARES_POR_TIQUE;
		long agora = level.getGameTime();
		boolean crepusculo = JanelaDaNoite.revelacao(dt);
		Iterator<Busca> it = m.buscas.iterator();
		while (it.hasNext()) {
			Busca b = it.next();
			ServerPlayer j = level.getPlayerByUUID(b.jogador) instanceof ServerPlayer p ? p : null;
			if (j == null || !j.isAlive() || j.isSpectator()) {
				it.remove();
				continue;
			}
			if (b.tipo == TipoDeBusca.CACADA && b.vaga == Vaga.PRINCIPAL && encerrarEncenacoes(level, m, b.jogador, "a caçada vai nascer")) {
				// a criatura da noite ainda está no palco (o vulto): o nascer espera ela sair
				continue;
			}
			if (agora > b.limite) {
				boolean nasceu = b.melhor != null && nascerOuEncenar(level, estado, m, j, b, b.melhor);
				if (!nasceu) {
					MenteDaNoite mente = m.mentes.get(b.jogador);
					RegistroDaNoite.evento(level, j, mente == null ? 0 : mente.plano.degrau, mente == null ? 0F : mente.intensidade(), "sem_lugar", -1.0,
							b.tipo.name().toLowerCase(Locale.ROOT) + " " + nome(b.vaga) + ": nenhum lugar serviu a tempo");
				}
				it.remove();
				continue;
			}
			if (orcamento <= 0) {
				continue;
			}
			int k = Math.min(orcamento, 3);
			orcamento -= k;
			for (int i = 0; i < k; i++) {
				LugarDeNascer.Achado a = switch (b.tipo) {
					case CACADA -> LugarDeNascer.daCacada(level, j, level.random);
					case VULTO -> LugarDeNascer.daEncenacao(level, j, level.random, VULTO_PERTO, VULTO_LONGE, crepusculo);
					case REVELACAO -> LugarDeNascer.daEncenacao(level, j, level.random, REVELACAO_PERTO, REVELACAO_LONGE, true);
				};
				if (a != null && (b.melhor == null || a.nota() > b.melhor.nota())) {
					b.melhor = a;
				}
			}
			int boa = b.tipo == TipoDeBusca.CACADA ? 2 : 5;
			if (b.melhor != null && (agora >= b.preferirAte || b.melhor.nota() >= boa)) {
				if (nascerOuEncenar(level, estado, m, j, b, b.melhor)) {
					it.remove();
				} else {
					b.melhor = null;
				}
			}
		}
	}

	static boolean nascerOuEncenar(ServerLevel level, EstadoDaNoite estado, DoMundo m, ServerPlayer j, Busca b, LugarDeNascer.Achado a) {
		return b.tipo == TipoDeBusca.CACADA ? nascer(level, estado, m, j, b.vaga, b.papel, b.golpe, a) : encenar(level, estado, m, j, b.papel, a);
	}

	/** Põe a criatura de uma vaga (a caçadora, a de ensino, a espreitadora) no lugar achado. */
	static boolean nascer(ServerLevel level, EstadoDaNoite estado, DoMundo m, ServerPlayer j, Vaga vaga, Papel papel, int golpe,
			LugarDeNascer.Achado a) {
		return nascerA(level, estado, m, j, vaga, papel, golpe, a) != null;
	}

	/**
	 * O {@link #nascer} que devolve a criatura posta (null: não coube ou o mundo a recusou). A V5, pacote 2: o GameTest da calibração guarda a
	 * criatura que nasceu (o {@code EstadoDaNoite.ativa} só a acha depois que o chunk dela carrega: antes disso, ele dizia "não nasceu").
	 */
	@Nullable
	static CriaturaDoVirus nascerA(ServerLevel level, EstadoDaNoite estado, DoMundo m, ServerPlayer j, Vaga vaga, Papel papel, int golpe,
			LugarDeNascer.Achado a) {
		UUID u = j.getUUID();
		long dia = JanelaDaNoite.noite(level.getDayTime());
		EstadoDaNoite.Jogador ej = estado.jogador(u);
		MenteDaNoite mente = m.mentes.get(u);
		String[] porque = { "a mesma criatura da noite" };
		EstadoDaNoite.Registro reg = estado.registroDaVaga(u, vaga, dia, () -> {
			SelecaoPeloContexto.Escolha e = escolher(level, ej, j, vaga, dia);
			porque[0] = e.porque();
			return e.semente();
		});
		CriaturaDoVirus c = criar(level, j, a.pos(), reg);
		if (c == null) {
			return null;
		}
		c.setTarget(j);
		c.emergir();
		c.ordenar(papel == Papel.ESPREITADORA ? Ordem.RONDAR : Ordem.CACAR);
		ContextoDaNoite.Contexto x = new ContextoDaNoite.Contexto(u, vaga, papel, ej.degrauDaNoite, ej.pesadaHoje, level.getDifficulty().getId());
		if (papel == Papel.ENSINO && golpe > 0) {
			// o golpe do ensino (2 a 3) no lugar do da semente (o modificador da V4 sobre a base 4): sem os modificadores, a base é o golpe
			x.golpeMaximo = golpe;
			AttributeInstance dano = c.getAttribute(Attributes.ATTACK_DAMAGE);
			if (dano != null) {
				dano.removeModifiers();
				dano.setBaseValue(golpe);
			}
		}
		aplicar(c, x);
		if (!level.addFreshEntity(c)) {
			ContextoDaNoite.tirar(c.getUUID());
			return null;
		}
		estado.ativar(u, vaga, c.getUUID());
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, mente == null ? 0F : mente.intensidade(), "nascimento", c.distanceTo(j), String.format(
				Locale.ROOT, "%s (%s): semente %d, assinatura %d, vez %d; %s; %s", nome(vaga), papel.name().toLowerCase(Locale.ROOT), reg.semente,
				Assinaturas.de(c.genoma()), reg.vezes, a.porque(), porque[0]));
		return c;
	}

	/** Põe o vulto ou a revelação: a criatura da noite (a semente da vaga principal), sem alvo, que sai da terra à vista. */
	static boolean encenar(ServerLevel level, EstadoDaNoite estado, DoMundo m, ServerPlayer j, Papel papel, LugarDeNascer.Achado a) {
		UUID u = j.getUUID();
		if (estado.temAtiva(u, Vaga.PRINCIPAL)) {
			return false;
		}
		long dia = JanelaDaNoite.noite(level.getDayTime());
		EstadoDaNoite.Jogador ej = estado.jogador(u);
		MenteDaNoite mente = m.mentes.get(u);
		String[] porque = { "a mesma criatura da noite" };
		EstadoDaNoite.Registro reg = estado.registroDaVaga(u, Vaga.PRINCIPAL, dia, () -> {
			SelecaoPeloContexto.Escolha e = escolher(level, ej, j, Vaga.PRINCIPAL, dia);
			porque[0] = e.porque();
			return e.semente();
		});
		CriaturaDoVirus c = criar(level, j, a.pos(), reg);
		if (c == null) {
			return false;
		}
		c.emergir();
		c.ordenar(Ordem.RONDAR);
		aplicar(c, new ContextoDaNoite.Contexto(u, null, papel, ej.degrauDaNoite, ej.pesadaHoje, level.getDifficulty().getId()));
		if (!level.addFreshEntity(c)) {
			ContextoDaNoite.tirar(c.getUUID());
			return false;
		}
		estado.encenar(c.getUUID());
		Sorte s = new Sorte(c.getSemente() ^ level.getGameTime());
		int olhar = papel == Papel.REVELACAO ? s.entre(REVELACAO_OLHA_MIN, REVELACAO_OLHA_MAX) : s.entre(VULTO_OLHA_MIN, VULTO_OLHA_MAX);
		m.encenacoes.add(new Encenacao(c, u, papel, a.chaoMole(), olhar, mente));
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, mente == null ? 0F : mente.intensidade(), papel == Papel.REVELACAO ? "revelacao" : "vulto",
				c.distanceTo(j), String.format(Locale.ROOT, "%s; olha %.1f s; semente %d; %s", a.porque(), olhar / (double) SEGUNDO, reg.semente,
						porque[0]));
		return true;
	}

	/** A criatura com a semente e as marcas do registro, nos pés do lugar, olhando o jogador; null se não cabe ali. */
	@Nullable
	static CriaturaDoVirus criar(ServerLevel level, ServerPlayer j, BlockPos lugar, EstadoDaNoite.Registro reg) {
		CriaturaDoVirus c = CriaturaDoVirus.TIPO.create(level);
		if (c == null) {
			return null;
		}
		double dx = j.getX() - (lugar.getX() + 0.5);
		double dz = j.getZ() - (lugar.getZ() + 0.5);
		float olhar = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
		c.moveTo(lugar.getX() + 0.5, lugar.getY(), lugar.getZ() + 0.5, olhar, 0.0F);
		c.setYHeadRot(olhar);
		c.setYBodyRot(olhar);
		// a semente ANTES do addFreshEntity: o cliente recebe a semente no 1º pacote e monta o corpo certo
		c.setSemente(reg.semente);
		c.recriar(reg.marcas, reg.volta);
		c.setDono(j.getUUID());
		if (!level.noCollision(c)) {
			return null;
		}
		return c;
	}

	/**
	 * O que o diretor diz à criatura: a noite N e a noite pesada na entidade (o contrato com a V4: o {@code setNoite} e o {@code setPesada}, que
	 * o abrigo lê) e o resto no {@link ContextoDaNoite} (o papel, a pista, a contida, o golpe do ensino, o atordoado do Fácil).
	 */
	static void aplicar(CriaturaDoVirus c, ContextoDaNoite.Contexto x) {
		ContextoDaNoite.por(c, x);
		c.setNoite(x.noite);
		c.setPesada(x.pesada);
	}

	/** A semente escolhida pela V2 (a memória do jogador e o contexto do lugar), a partir da semente da noite e da vaga. */
	static SelecaoPeloContexto.Escolha escolher(ServerLevel level, EstadoDaNoite.Jogador ej, ServerPlayer j, Vaga vaga, long dia) {
		long base = sementeNova(level, j.getUUID(), dia) ^ Genomas.mistura(SAL_VAGA + vaga.ordinal());
		SelecaoPeloContexto.Contexto ctx = LugarDeNascer.contexto(level, j, ej.degrauDaNoite);
		return SelecaoPeloContexto.escolher(base, ctx, ej.memoria);
	}

	/** O jogador viu a criatura: a assinatura entra na memória dele (a próxima noite nunca a repete). */
	static void lembrar(ServerLevel level, EstadoDaNoite estado, EstadoDaNoite.Jogador ej, MenteDaNoite mente, ServerPlayer j, CriaturaDoVirus c) {
		long a = Assinaturas.de(c.genoma());
		if (ej.memoria.viu(a)) {
			estado.setDirty();
			RegistroDaNoite.evento(level, j, mente.plano.degrau, mente.intensidade(), "memoria", c.distanceTo(j), String.format(Locale.ROOT,
					"viu a assinatura %d (%s; a semente %d); a memória tem %d", a, Assinaturas.texto(a), c.getSemente(), ej.memoria.quantas()));
		}
	}

	/** O teto de caçadoras do grupo do jogador (os jogadores a &lt; 16) e as caçadoras em uso no grupo. */
	static int[] grupo(ServerLevel level, DoMundo m, ServerPlayer j) {
		int n = 0;
		int maior = 1;
		int emUso = 0;
		double perto = GRUPO_PERTO * GRUPO_PERTO;
		for (ServerPlayer q : level.players()) {
			if (q.isSpectator() || !q.isAlive() || q.distanceToSqr(j) > perto) {
				continue;
			}
			n++;
			MenteDaNoite mq = m.mentes.get(q.getUUID());
			if (mq == null) {
				continue;
			}
			maior = Math.max(maior, mq.plano.cacadas.size());
			for (Vaga v : Vaga.values()) {
				Estado e = mq.estado(v);
				if (v.cacadora() && (e == Estado.AVISO || e == Estado.NASCENDO || e == Estado.ATIVA)) {
					emUso++;
				}
			}
		}
		return new int[] { Escalada.tetoDoGrupo(maior, Math.max(1, n)), emUso };
	}

	/** Uma luz na mão (o item de um bloco que acende: a tocha, a lanterna). */
	static boolean seguraLuz(ServerPlayer j) {
		return luz(j.getMainHandItem()) || luz(j.getOffhandItem());
	}

	static boolean luz(ItemStack s) {
		return s.getItem() instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission() > 0;
	}

	/** Um ponto no chão a {@code raio} blocos do jogador, ao acaso (a pista: a região, nunca o bloco). */
	static BlockPos pontoA(ServerLevel level, ServerPlayer j, double raio, RandomSource r) {
		double a = r.nextDouble() * Math.PI * 2.0;
		int x = Mth.floor(j.getX() + Math.cos(a) * raio);
		int z = Mth.floor(j.getZ() + Math.sin(a) * raio);
		BlockPos chao = LugarDeNascer.acharChao(level, x, j.getBlockY(), z, false);
		return chao != null ? chao : new BlockPos(x, j.getBlockY(), z);
	}

	/** Uma criatura dele no mundo (a de uma vaga ou a encenada), para o sinal de verdade soar perto dela. */
	@Nullable
	static CriaturaDoVirus algumaDele(ServerLevel level, EstadoDaNoite estado, DoMundo m, UUID u) {
		for (Vaga v : Vaga.values()) {
			CriaturaDoVirus c = estado.ativa(level, u, v);
			if (c != null) {
				return c;
			}
		}
		for (Encenacao e : m.encenacoes) {
			if (e.jogador.equals(u) && !e.criatura.isRemoved()) {
				return e.criatura;
			}
		}
		return null;
	}

	/** Encerra as encenações vivas do jogador; devolve se ainda há alguma no mundo (o nascer espera). */
	static boolean encerrarEncenacoes(ServerLevel level, DoMundo m, UUID u, String porque) {
		boolean alguma = false;
		for (Encenacao e : m.encenacoes) {
			if (e.jogador.equals(u) && !e.criatura.isRemoved()) {
				e.encerrar(level, porque);
				alguma |= !e.criatura.isRemoved();
			}
		}
		return alguma;
	}

	/** Tira a encenada do estado e do contexto (antes do RECOLHER). */
	static void tirar(ServerLevel level, CriaturaDoVirus c) {
		EstadoDaNoite.de(level).soltarEncenada(c.getUUID());
		ContextoDaNoite.tirar(c.getUUID());
	}

	static String nome(@Nullable Vaga v) {
		return v == null ? "-" : v.name().toLowerCase(Locale.ROOT);
	}

	// ---------------------------------------------------------------- a API (a V0, os comandos, a morte, a V4)

	/** Recolhe todas as criaturas do diretor NA HORA (a ordem RECOLHER: as das vagas e as encenadas) e esquece as listas. */
	public static void recolherTodas(ServerLevel level, EstadoDaNoite estado) {
		List<UUID> todas = new ArrayList<>(estado.todasAsAtivas());
		todas.addAll(estado.encenadas());
		if (todas.isEmpty()) {
			return;
		}
		int n = 0;
		for (UUID id : todas) {
			Entity e = level.getEntity(id);
			if (e instanceof CriaturaDoVirus c && !c.isRemoved()) {
				c.ordenar(Ordem.RECOLHER);
				n++;
			}
		}
		estado.soltarTodas();
		DevilsDenCriaturas.LOGGER.info("[noite] recolhidas {} criaturas (relógio {})", n, JanelaDaNoite.relogio(level.getDayTime()));
	}

	/** Dá a mesma ordem a todas as criaturas do diretor (as das vagas e as encenadas). */
	public static void ordenarTodas(ServerLevel level, EstadoDaNoite estado, Ordem ordem) {
		List<UUID> todas = new ArrayList<>(estado.todasAsAtivas());
		todas.addAll(estado.encenadas());
		for (UUID id : todas) {
			Entity e = level.getEntity(id);
			if (e instanceof CriaturaDoVirus c && !c.isRemoved()) {
				c.ordenar(ordem);
			}
		}
	}

	/** O jogador morreu de noite (o {@link MorteNaNoite}): a graça. As dele se enterram; daí até o amanhecer, só sinais. */
	static void pego(ServerLevel level, ServerPlayer j, String porque) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DoMundo m = mundo(level);
		long dt = level.getDayTime();
		UUID u = j.getUUID();
		EstadoDaNoite.Jogador ej = estado.jogador(u);
		abrirNoite(level, estado, m, ej, j, JanelaDaNoite.noite(dt));
		ej.pego = true;
		estado.setDirty();
		m.buscas.removeIf(b -> b.jogador.equals(u));
		encerrarEncenacoes(level, m, u, "a graça");
		MenteDaNoite mente = m.mentes.get(u);
		if (mente != null) {
			for (Pedido p : mente.pego(JanelaDaNoite.relogio(dt), porque)) {
				cumprir(level, estado, m, ej, mente, j, p);
			}
		} else {
			for (Vaga v : Vaga.values()) {
				CriaturaDoVirus c = estado.ativa(level, u, v);
				if (c != null) {
					c.ordenar(Ordem.ENTERRAR);
				}
			}
		}
	}

	/** A V4 chama quando o roer abre a brecha (o registro: "brecha aberta em X s"). */
	public static void brechaAberta(CriaturaDoVirus c, BlockPos onde, int segundos) {
		if (!(c.level() instanceof ServerLevel level)) {
			return;
		}
		ServerPlayer j = c.dono() != null && level.getPlayerByUUID(c.dono()) instanceof ServerPlayer p ? p : null;
		RegistroDaNoite.evento(level, j, ContextoDaNoite.noite(c), 0F, "brecha", j == null ? -1.0 : c.distanceTo(j), String.format(Locale.ROOT,
				"a brecha aberta em %d s, em (%d, %d, %d)", segundos, onde.getX(), onde.getY(), onde.getZ()));
	}

	/** O {@code /dd criatura noite N}: o degrau do jogador; com a noite aberta, a mente se refaz com ele (o que já passou não volta). */
	public static void definirDegrau(ServerLevel level, ServerPlayer j, int degrau) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DoMundo m = mundo(level);
		EstadoDaNoite.Jogador ej = estado.jogador(j.getUUID());
		ej.degrau = Math.max(1, Math.min(DEGRAU_MAX, degrau));
		ej.degrauDaNoite = Escalada.degrauDaNoite(ej.degrau, level.getDifficulty().getId(), ej.ficou);
		estado.setDirty();
		m.mentes.remove(j.getUUID());
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "degrau", -1.0, "o /dd criatura noite: o degrau " + ej.degrau + " (a noite " + ej.degrauDaNoite
				+ ")");
	}

	/** O {@code /dd criatura encenar}: o sinal, o vulto, a revelação, a caçada ou a de ensino, agora. Devolve o que fez. */
	public static String encenarAgora(ServerLevel level, ServerPlayer j, String tipo) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DoMundo m = mundo(level);
		long dt = level.getDayTime();
		if (!JanelaDaNoite.podeHaver(dt)) {
			return "fora da noite (relógio " + JanelaDaNoite.relogio(dt) + "): nada";
		}
		EstadoDaNoite.Jogador ej = estado.jogador(j.getUUID());
		abrirNoite(level, estado, m, ej, j, JanelaDaNoite.noite(dt));
		MenteDaNoite mente = mente(level, m, ej, j, JanelaDaNoite.noite(dt));
		long agora = level.getGameTime();
		switch (tipo) {
			case "sinal" -> {
				sinal(level, estado, m, mente, j, new Pedido(MenteDaNoite.Tipo.SINAL_FALSO, null, null, 0F, 0, 0.0, "o /dd criatura encenar"));
				return "um sinal do mundo";
			}
			case "vulto" -> {
				trocarBusca(m, new Busca(j.getUUID(), TipoDeBusca.VULTO, Vaga.PRINCIPAL, Papel.VULTO, 0, agora + 3 * ENCENAR_BUSCA, agora + ENCENAR_BUSCA));
				return "a busca do lugar do vulto";
			}
			case "revelacao" -> {
				trocarBusca(m, new Busca(j.getUUID(), TipoDeBusca.REVELACAO, Vaga.PRINCIPAL, Papel.REVELACAO, 0, agora + 3 * ENCENAR_BUSCA,
						agora + ENCENAR_BUSCA));
				return "a busca do lugar da revelação";
			}
			case "caca", "ensino" -> {
				Papel p = tipo.equals("caca") ? Papel.CACADORA : Papel.ENSINO;
				List<Pedido> l = mente.forcar(Vaga.PRINCIPAL, p, JanelaDaNoite.relogio(dt));
				if (l.isEmpty()) {
					return "a vaga principal está em uso (ou a graça): nada";
				}
				for (Pedido x : l) {
					cumprir(level, estado, m, ej, mente, j, x);
				}
				return "o aviso da " + (p == Papel.ENSINO ? "caçada de ensino" : "caçada") + " (nasce em 5 s)";
			}
			default -> {
				return "o tipo é um de: sinal, vulto, revelacao, caca, ensino";
			}
		}
	}

	/** Uma linha por jogador para o {@code /dd criatura diretor}: o que o diretor decidiu e por quê. */
	public static List<String> descrever(ServerLevel level) {
		List<String> l = new ArrayList<>();
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DoMundo m = mundo(level);
		long dt = level.getDayTime();
		l.add(String.format(Locale.ROOT, "relógio %d (%s), a regra %s, %s; buscas %d, encenações %d, contextos %d", JanelaDaNoite.relogio(dt),
				JanelaDaNoite.momento(dt), level.getGameRules().getBoolean(REGRA) ? "ligada" : "desligada", level.getDifficulty().getKey(),
				m.buscas.size(), m.encenacoes.size(), ContextoDaNoite.quantos()));
		for (ServerPlayer j : level.players()) {
			EstadoDaNoite.Jogador ej = estado.jogador(j.getUUID());
			l.add(String.format(Locale.ROOT, "%s: degrau %d (a noite %d%s), sequência %d, recorde %d, noites contadas %d, a próxima pesada em %d, "
					+ "ficou %d, a memória %d, a presença %.0f%%%s%s%s", j.getGameProfile().getName(), ej.degrau, ej.degrauDaNoite,
					ej.pesadaHoje ? ", PESADA" : "", ej.sequencia, ej.recorde, ej.noitesContadas, ej.proximaPesada, ej.ficou, ej.memoria.quantas(),
					100.0 * ej.presenca / TIQUES_DA_NOITE, ej.pacifico ? ", o Pacífico" : "", ej.salto ? ", o salto" : "", ej.pego ? ", PEGO" : ""));
			MenteDaNoite mente = m.mentes.get(j.getUUID());
			if (mente == null) {
				l.add("  sem a mente (fora da noite)");
				continue;
			}
			StringBuilder vagas = new StringBuilder();
			for (Vaga v : Vaga.values()) {
				CriaturaDoVirus c = estado.ativa(level, j.getUUID(), v);
				vagas.append(String.format(Locale.ROOT, " %s=%s/%s%s", nome(v), mente.estado(v).name().toLowerCase(Locale.ROOT),
						mente.papel(v).name().toLowerCase(Locale.ROOT), c == null ? "" : String.format(Locale.ROOT, "(%s a %.0f)",
								c.fase().name().toLowerCase(Locale.ROOT), c.distanceTo(j))));
			}
			MenteDaNoite.Contagem k = mente.contagem;
			l.add(String.format(Locale.ROOT, "  o plano: %s", mente.plano.resumo()));
			l.add(String.format(Locale.ROOT, "  intensidade %.0f, o Medo no cliente %.2f; as vagas:%s", mente.intensidade(),
					mente.medoNoCliente(JanelaDaNoite.relogio(dt)), vagas));
			l.add(String.format(Locale.ROOT, "  até agora: %d sinais (%d falsos, %d pulados), %d vultos (%d pulados), %d nascimentos, %d contatos, "
					+ "%d pistas, %d enterros, %d Medos, %d Escuridões", k.sinais, k.falsos, k.sinaisPulados, k.vultos, k.vultosPulados, k.nascimentos,
					k.contatos, k.pistas, k.enterros, k.medos, k.escuridoes));
			for (String razao : mente.razoes()) {
				l.add("  " + razao);
			}
		}
		return l;
	}

	/** A semente nova da noite: a semente do mundo, o jogador e o número da noite (a V0). */
	static long sementeNova(ServerLevel level, UUID jogador, long noite) {
		return Genomas.mistura(level.getSeed() ^ SAL_SEMENTE ^ misturaDoJogador(jogador) ^ Genomas.mistura(noite));
	}

	/** A semente do plano da noite do jogador. */
	static long sementeDaNoite(ServerLevel level, UUID jogador, long noite) {
		return Genomas.mistura(level.getSeed() ^ SAL_NOITE ^ misturaDoJogador(jogador) ^ Genomas.mistura(noite));
	}

	static long misturaDoJogador(UUID jogador) {
		return Genomas.mistura(jogador.getMostSignificantBits() ^ Long.rotateLeft(jogador.getLeastSignificantBits(), 17));
	}

	/** A entidade é uma criatura do diretor? (para o {@code /dd criatura contar}) */
	public static boolean doDiretor(Entity e) {
		return e instanceof CriaturaDoVirus c && c.dono() != null;
	}
}
