package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;
import com.devilsden.criaturas.goals.caca.RedeDoSusto;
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
 * dura mora no {@link EstadoDaNoite}; a mente e as buscas, só na memória (o plano se refaz igual pela semente depois de recarregar o mundo, e
 * a mente refeita retoma o que já passou: a revelação, o ensino e a caçada sem luz).
 * <p>
 * Os consertos da revisão independente (21/11/2026): a silenciosa pela noite do calendário; quem sai do jogo leva as dele (o
 * {@code DISCONNECT}); o relógio que volta reabre a noite; a graça só quando ELA o pegou, e em grupo também a que o pegou se enterra; a mente
 * que recarrega não repete o que passou; o cone largo nas decisões de tirar do mundo; a mente solta no fim da noite; a encenação fora da luz
 * e do fogo; o vento da caçada só nas ~80% e nunca na silenciosa; o vidro da S0 nos sinais.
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
		/** A noite em que uma busca inteira do ensino do jogador não achou lugar: a seguinte vai sem a linha do chão (o poço, a 10ª onda). */
		final Map<UUID, Long> ensinoSemLinha = new HashMap<>();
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
		/** O lugar da encenação fora do olhar, só na linha livre: dispara quando ele vira para lá (a 7ª onda, o A-11a). */
		@Nullable
		LugarDeNascer.Achado guardado;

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
		// a J3 (26/11/2026): a regra de jogo do susto que mata no escuro (o registro no carregar da classe)
		ParametrosDoSusto.iniciar();
		ServerTickEvents.END_WORLD_TICK.register(DiretorDaNoite::tique);
		ServerTickEvents.END_WORLD_TICK.register(ConquistasDaNoite::vigiar);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> KitDaPrimeiraNoite.aoEntrar(handler.player));
		ServerTickEvents.END_SERVER_TICK.register(servidor -> ContextoDaNoite.devolverOEmpurrao());
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> saiu(handler.player));
		ServerLivingEntityEvents.AFTER_DEATH.register(MorteNaNoite::depoisDaMorte);
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> {
			MUNDOS.clear();
			ContextoDaNoite.limpar();
			ConquistasDaNoite.limpar();
			RedeDoSusto.limpar();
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
		if (ej.fechada && ej.diaDaConta == dia) {
			// a conta desta noite já fechou: às 23.459 o passo roda no mesmo tique, depois do fecharTodas, e não refaz a mente solta no fechar
			return;
		}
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
			vagas[v.ordinal()] = new VagaVista(true, c.fase(), d, vista, c.getTarget() == j, c.hasLineOfSight(j), c.silenciosa());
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
		// a mente refeita depois de recarregar começa daqui ({@code MenteDaNoite.retomar}): o que já passou não volta, a caçada soma
		ej.tiquesDeCacada = mente.tiquesDeCacada();
		ej.luzNaCacada = mente.luzNaCacada();
		ej.revelacaoFeita = mente.revelacaoFeita();
		ej.ensinoFeito = mente.ensinoFeito();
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
		ej.morreu = false;
		ej.fechada = false;
		ej.tiquesDeCacada = 0;
		ej.luzNaCacada = false;
		ej.revelacaoFeita = false;
		ej.ensinoFeito = false;
		BlockPos aqui = j.blockPosition();
		boolean perto = ej.ancora != null && ej.ancora.closerThan(aqui, ATRACAO_PERTO);
		int dificuldade = level.getDifficulty().getId();
		// a noite do calendário (+1), a atração por ficar e o degrau da noite
		ej.abrirNoite(perto, dificuldade);
		if (!perto) {
			ej.ancora = aqui;
		}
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
				"abre a noite %d: degrau %d (o do jogador %d, ficou %d%s)%s; a noite %d do jogador; sequência %d, recorde %d, noites contadas %d",
				dia, ej.degrauDaNoite, ej.degrau, ej.ficou, dificuldade == DIFICIL ? ", o Difícil" : "", ej.pesadaHoje ? "; a NOITE PESADA" : "",
				ej.noiteDoCalendario(), ej.sequencia, ej.recorde, ej.noitesContadas));
	}

	static MenteDaNoite mente(ServerLevel level, DoMundo m, EstadoDaNoite.Jogador ej, ServerPlayer j, long dia) {
		UUID u = j.getUUID();
		MenteDaNoite mente = m.mentes.get(u);
		Long d = m.diaDaMente.get(u);
		if (mente == null || d == null || d != dia) {
			PlanoDaNoite plano = PlanoDaNoite.gerar(sementeDaNoite(level, u, dia), ej.degrauDaNoite, level.getDifficulty().getId(), ej.pesadaHoje);
			mente = new MenteDaNoite(plano, ej.pego);
			// a mente refeita (o mundo recarregado, o /dd criatura noite) retoma o que já passou nesta noite (a revisão independente, 21/11/2026)
			mente.retomar(ej.revelacaoFeita, ej.ensinoFeito, ej.tiquesDeCacada, ej.luzNaCacada);
			// a silenciosa vem sem o aviso: a semente da vaga se escolhe ao pedir o aviso, e a mente sabe se é ela
			mente.silenciosasPor(v -> silenciosaDaNoite(level, u, v));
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
		// a morte de noite (qualquer uma) não deixa a noite ser sobrevivida; só a dela (a graça) desce o degrau
		boolean sobreviveu = contou && !ej.pego && !ej.morreu;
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
						sobreviveu ? "SOBREVIVIDA" : contou ? (ej.pego ? "contada (pego)" : "contada (morreu)") : natural ? "NÃO CONTOU"
								: "fechada sem a borda (não conta)", 100.0 * ej.presenca / TIQUES_DA_NOITE, ej.pacifico ? ", passou pelo Pacífico" : "",
						ej.salto ? ", com comando de tempo" : "", ej.pego ? ", pego" : ej.morreu ? ", morreu (sem ela)" : "", degrauAntes, ej.degrau,
						ej.sequencia, ej.recorde));
		if (j != null && sobreviveu) {
			TitulosDaNoite.fim(j, ej.sequencia, ej.recorde);
			m.ultimoTitulo.put(u, "fim " + ej.sequencia + " " + ej.recorde);
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "titulo", -1.0, String.format(Locale.ROOT, "Noite %d sobrevivida — recorde: %d",
					ej.sequencia, ej.recorde));
			ConquistasDaNoite.aoSobreviver(level, j, ej);
		}
		// a mente, o dia dela e a vida de antes saem com a noite (a revisão independente, 21/11/2026: o DoMundo crescia com cada jogador que
		// passou uma noite); o último título fica para quem está no jogo (o GameTest o lê depois do fim)
		m.mentes.remove(u);
		m.diaDaMente.remove(u);
		m.vidaAntes.remove(u);
		if (j == null) {
			m.ultimoTitulo.remove(u);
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
	 * não contar (a de hoje, e a que abrir hoje depois do salto); o salto de dia, fora da noite, não mexe na noite que vem. O relógio que VOLTA
	 * ({@link #voltouORelogio}) se trata antes, saia ou não da noite.
	 */
	static void marcarSalto(ServerLevel level, EstadoDaNoite estado, DoMundo m, long antes, long dt) {
		int rAntes = JanelaDaNoite.relogio(antes);
		int rDepois = JanelaDaNoite.relogio(dt);
		boolean dentroAntes = rAntes >= NOITE_DE && rAntes <= NOITE_ATE;
		boolean dentroDepois = rDepois >= NOITE_DE && rDepois <= NOITE_ATE;
		// dentro da noite, a marca do dia; o relógio que volta para fora dela a esquece (a reverificação, N17)
		m.saltoNoDia = Escalada.saltoNoDia(m.saltoNoDia, antes, dt);
		if (dt < antes) {
			voltouORelogio(level, estado, m, antes, dt, dentroDepois);
		}
		if (!dentroAntes && !dentroDepois) {
			return;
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

	/**
	 * O relógio VOLTOU (a revisão independente, 21/11/2026: o achado 0 de "diretor-da-noite"). O {@code /time set} do 1.20.1 é absoluto: o
	 * day, o noon, o night e o midnight levam ao dia 0, e o número da noite que vem pode ser o de uma conta que já fechou. As contas abertas
	 * fecham sem contar (o salto); as contas e as sementes das vagas dessa noite em diante se esquecem ({@link EstadoDaNoite#voltouORelogio}):
	 * a noite que vem abre de novo, conta e sorteia criaturas novas pela escolha da V2, com a memória (nunca a mesma já vista). As mentes e as
	 * buscas dos esquecidos saem (as de lá estavam consumidas). A volta DENTRO da noite aberta (o relógio ainda nela) não fecha nem reabre a
	 * conta: a noite segue, marcada pelo salto ({@link EstadoDaNoite#mantemNaVolta}; a reverificação, N8 e N18).
	 */
	static void voltouORelogio(ServerLevel level, EstadoDaNoite estado, DoMundo m, long antes, long dt, boolean dentroDaNoite) {
		long noite = JanelaDaNoite.noite(dt);
		int ficam = 0;
		for (Map.Entry<UUID, EstadoDaNoite.Jogador> e : estado.jogadores().entrySet()) {
			EstadoDaNoite.Jogador ej = e.getValue();
			if (EstadoDaNoite.mantemNaVolta(ej, noite, dentroDaNoite)) {
				// a noite segue: os prazos da mente andam com o relógio (o aviso de 5 a 12 s, o ensino de 15 a 25 s; a 2ª reverificação, D9)
				MenteDaNoite mente = m.mentes.get(e.getKey());
				if (mente != null) {
					mente.relogioVoltou((int) Math.min(antes - dt, (long) JanelaDaNoite.DIA));
				}
				if (JanelaDaNoite.relogio(dt) < JanelaDaNoite.CACADAS_INICIO) {
					// a volta para o crepúsculo (a 4ª reverificação): a busca do vulto que rodava sai (o vulto já passou e não se repete; de
					// 12.600 a 12.999, só a revelação põe criatura)
					UUID u = e.getKey();
					m.buscas.removeIf(b -> b.jogador.equals(u) && b.tipo == TipoDeBusca.VULTO);
				}
				ficam++;
				continue;
			}
			if (!ej.fechada && ej.diaDaConta != Long.MIN_VALUE && ej.diaDaConta >= noite) {
				ej.salto = true;
				fechar(level, estado, m, e.getKey(), ej, level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p ? p : null, false);
			}
		}
		Set<UUID> esquecidos = estado.voltouORelogio(noite, dentroDaNoite);
		for (UUID u : esquecidos) {
			m.mentes.remove(u);
			m.diaDaMente.remove(u);
		}
		m.buscas.removeIf(b -> esquecidos.contains(b.jogador));
		RegistroDaNoite.evento(level, null, 0, 0F, "salto", -1.0, String.format(Locale.ROOT,
				"o relógio voltou do dia %d (relógio %d) ao dia %d (relógio %d): as contas e as sementes da noite %d em diante se esquecem (%d); %d "
						+ "na noite aberta seguem, sem contar", JanelaDaNoite.noite(antes), JanelaDaNoite.relogio(antes), noite, JanelaDaNoite.relogio(dt),
				noite, esquecidos.size(), ficam));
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
			case VULTO -> trocarBusca(m, buscaDoVulto(u, agora));
			case NASCER -> {
				// o nascer de novo do ensino com a busca de antes ainda de pé: ela venceu sem lugar (a mente pede de novo nos mesmos 15 s)
				if (p.papel() == Papel.ENSINO && m.buscas.stream().anyMatch(b -> b.jogador.equals(u) && b.papel == Papel.ENSINO)) {
					m.ensinoSemLinha.put(u, JanelaDaNoite.noite(level.getDayTime()));
				}
				trocarBusca(m, new Busca(u, TipoDeBusca.CACADA, p.vaga(), p.papel(), p.tiques(), agora + NASCER_ESPERA, agora + NASCER_PREFERIR));
			}
			case CONTATO -> RegistroDaNoite.evento(level, j, degrau, intensidade, "contato", p.raio(), String.format(Locale.ROOT,
					"%s chegou a < 16, %.1f s depois de nascer", nome(p.vaga()), p.tiques() / (double) SEGUNDO));
			case SUMIU -> RegistroDaNoite.evento(level, j, degrau, intensidade, "sumiu", -1.0, nome(p.vaga())
					+ " saiu do mundo (o chunk, a saída de emergência); volta depois do intervalo");
			case PISTA -> {
				CriaturaDoVirus c = estado.ativa(level, u, p.vaga());
				ContextoDaNoite.Contexto x = c == null ? null : ContextoDaNoite.de(c);
				if (x != null) {
					// a pista exata (o raio 0, a do ensino) são os pés dele, não o chão de cima da coluna (a 10ª onda, o achado 1: o andar de cima)
					x.pista = p.raio() <= 0.0 ? j.blockPosition() : pontoA(level, j, p.raio(), level.random);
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

	/**
	 * Os sinais: o aviso e a volta (o som longe, da V6), o sinal de verdade (perto dela) e o alarme falso (longe, no mundo). Devolve o lugar
	 * do som. O sinal de verdade soa perto de uma criatura dele que SOA: nunca no lugar da silenciosa (sem som até &lt; 8 blocos: nem a voz
	 * dela, a do {@code SonsDoDiretor}, nem o mundo em volta dela); só com a silenciosa no mundo, ele vai longe dela, ao acaso em volta do
	 * jogador, como o alarme falso (a V6 achou ao consertar os sons dela, 21/11/2026).
	 */
	static Vec3 sinal(ServerLevel level, EstadoDaNoite estado, DoMundo m, MenteDaNoite mente, ServerPlayer j, Pedido p) {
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
			CriaturaDoVirus perto = falso ? null : algumaQueSoa(level, estado, m, j.getUUID());
			boolean soSilenciosa = !falso && perto == null && algumaDele(level, estado, m, j.getUUID()) != null;
			centro = perto != null ? perto.position() : SinaisDaNoite.longeDo(j, r, SINAL_PERTO, SINAL_LONGE);
			String mundo = SinaisDaNoite.doMundo(level, j, centro, r);
			if (mundo != null) {
				feito = mundo;
			} else {
				boolean tocou = SonsDoDiretor.tocar(j, SonsDoDiretor.Som.LONGE, centro, 2.5F, 1.0F);
				feito = tocou ? "o som longe" : "o som longe (mudo até a V6)";
			}
			if (soSilenciosa) {
				feito += " (longe da silenciosa: nunca no lugar dela)";
			}
		}
		RegistroDaNoite.evento(level, j, mente.plano.degrau, mente.intensidade(), evento, centro.distanceTo(j.position()), feito + "; " + p.porque());
		return centro;
	}

	// ---------------------------------------------------------------- as buscas e o nascer

	/**
	 * A busca do lugar do vulto do plano: a faixa de sempre até o preferir; depois a larga, o olhar inteiro e o lugar guardado fora do
	 * olhar, até 30 s (a 7ª onda, o A-11a: quem olhava para perto não ganhava o vulto).
	 */
	static Busca buscaDoVulto(UUID u, long agora) {
		return new Busca(u, TipoDeBusca.VULTO, Vaga.PRINCIPAL, Papel.VULTO, 0, agora + VULTO_ESPERA, agora + ENCENAR_BUSCA / 2);
	}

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
			if (b.tipo == TipoDeBusca.CACADA) {
				// a 3ª reverificação (21/11/2026): a mente diz se a busca segue (a vaga ainda espera o nascer, nas caçadas), espera (a busca que
				// já rodava na volta para o crepúsculo: nada nasce antes das 13.000) ou sai (a vaga virou ausente: nada põe a criatura nela; e,
				// desde a 4ª, depois das 22.500: na madrugada nada nasce)
				MenteDaNoite mente = m.mentes.get(b.jogador);
				MenteDaNoite.DaBusca d = mente == null ? MenteDaNoite.DaBusca.SAI : mente.daBusca(b.vaga, JanelaDaNoite.relogio(dt));
				if (d == MenteDaNoite.DaBusca.SAI) {
					it.remove();
					continue;
				}
				if (d == MenteDaNoite.DaBusca.ESPERA) {
					continue;
				}
			} else if (b.tipo == TipoDeBusca.VULTO) {
				// a 8ª onda: o vulto também sai depois das 22.500 (na madrugada nada nasce) e com a principal em uso (o aviso da caçada)
				MenteDaNoite mv = m.mentes.get(b.jogador);
				int rv = JanelaDaNoite.relogio(dt);
				if ((mv == null ? rv > JanelaDaNoite.CACADAS_FIM : mv.daBuscaDoVulto(rv) == MenteDaNoite.DaBusca.SAI)) {
					it.remove();
					continue;
				}
			}
			if (b.tipo == TipoDeBusca.CACADA && b.vaga == Vaga.PRINCIPAL && encerrarEncenacoes(level, m, b.jogador, "a caçada vai nascer")) {
				// a criatura da noite ainda está no palco (o vulto): o nascer espera ela sair
				continue;
			}
			if (agora > b.limite) {
				boolean nasceu = b.melhor != null && nascerOuEncenar(level, estado, m, j, b, b.melhor);
				if (!nasceu) {
					if (b.papel == Papel.ENSINO) {
						m.ensinoSemLinha.put(b.jogador, JanelaDaNoite.noite(dt));
					}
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
			// sem lugar à vista na faixa até o preferir, a encenação alarga a faixa em vez de desistir (a 7ª onda, o A-11: a 1ª noite sempre
			// mostra); o à vista, o escuro e o céu atrás seguem valendo
			boolean largo = b.melhor == null && agora >= b.preferirAte;
			boolean encenacao = b.tipo != TipoDeBusca.CACADA;
			boolean vulto = b.tipo == TipoDeBusca.VULTO;
			int perto = vulto ? (largo ? VULTO_PERTO_LARGO : VULTO_PERTO) : largo ? REVELACAO_PERTO_LARGO : REVELACAO_PERTO;
			int longe = vulto ? (largo ? VULTO_LONGE_LARGO : VULTO_LONGE) : largo ? REVELACAO_LONGE_LARGO : REVELACAO_LONGE;
			boolean crep = !vulto || crepusculo;
			// e (o A-11a) o cone do sorteio alarga ao olhar inteiro, e 1 em cada 3 sorteios (o 2º dos 3 de cada busca por tique)
			// vai a toda a volta, para o lugar GUARDADO fora do
			// olhar, que dispara quando ele vira para lá: sempre à vista; o ensino nasce de 24 a 32 até a metade da busca (o A-11b)
			if (encenacao && b.melhor == null && b.guardado != null) {
				// reconferido antes de disparar (a 8ª onda): o chão, a caixa e o chunk que tica; se mudou, esquece
				BlockPos g = b.guardado.pos();
				if (!level.isPositionEntityTicking(g) || !LugarDeNascer.serve(level, g, false)) {
					b.guardado = null;
				} else {
					b.melhor = LugarDeNascer.avaliarEncenacao(level, j, g, perto, crep);
				}
			}
			boolean ensinoPerto = b.papel == Papel.ENSINO && agora < b.limite - NASCER_ESPERA / 2;
			boolean semLinha = Long.valueOf(JanelaDaNoite.noite(dt)).equals(m.ensinoSemLinha.get(b.jogador));
			for (int i = 0; i < k; i++) {
				boolean fora = encenacao && largo && i % 2 == 1;
				// o ensino só nasce onde o chão leva até ele (o A-11d: a ravina da AA-1b); a altura dele só até a metade da busca (o telhado)
				LugarDeNascer.Achado a = encenacao
						? LugarDeNascer.daEncenacao(level, j, level.random, perto, longe, crep, fora ? 180.0 : largo ? CONE_LARGO : CONE_DA_ENCENACAO,
								!fora)
						: b.papel == Papel.ENSINO ? LugarDeNascer.doEnsino(level, j, level.random, ensinoPerto ? ENSINO_NASCE_PERTO : NASCER_PERTO,
								ensinoPerto ? ENSINO_NASCE_LONGE : NASCER_LONGE, ensinoPerto, semLinha)
								: LugarDeNascer.daCacada(level, j, level.random, NASCER_PERTO, NASCER_LONGE);
				if (a != null && fora && (b.guardado == null || a.nota() > b.guardado.nota())) {
					b.guardado = a;
				} else if (a != null && !fora && (b.melhor == null || a.nota() > b.melhor.nota())) {
					b.melhor = a;
				}
			}
			int boa = b.tipo == TipoDeBusca.CACADA ? 2 : 5;
			if (b.melhor != null && (agora >= b.preferirAte || b.melhor.nota() >= boa)) {
				if (nascerOuEncenar(level, estado, m, j, b, b.melhor)) {
					it.remove();
				} else {
					b.melhor = null;
					b.guardado = null;
				}
			}
		}
		// o orçamento girando (a 8ª onda): com 3 ou mais buscas, a que entrou por último também sorteia
		if (m.buscas.size() > 2) {
			Collections.rotate(m.buscas, -1);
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
			SelecaoPeloContexto.Escolha e = escolher(level, ej, j, vaga, dia, papel == Papel.CACADORA);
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
			// e os golpes: de 2 a 3 pela semente da noite (o ensino forçado fora da N1, o mínimo); no último ela se enterra (a AA-1a, o A-10)
			x.golpesMaximos = mente != null && mente.plano.ensinoGolpes() > 0 ? mente.plano.ensinoGolpes() : ENSINO_GOLPES_MIN;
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
			SelecaoPeloContexto.Escolha e = escolher(level, ej, j, Vaga.PRINCIPAL, dia, false);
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

	/**
	 * A semente escolhida pela V2 (a memória do jogador e o contexto do lugar), a partir da semente da noite e da vaga. O degrau da noite vai
	 * ao peso do crescer; a noite do calendário (as noites abertas), ao filtro da silenciosa (a revisão independente, 21/11/2026).
	 */
	static SelecaoPeloContexto.Escolha escolher(ServerLevel level, EstadoDaNoite.Jogador ej, ServerPlayer j, Vaga vaga, long dia,
			boolean cacadora) {
		long base = sementeNova(level, j.getUUID(), dia) ^ Genomas.mistura(SAL_VAGA + vaga.ordinal());
		SelecaoPeloContexto.Contexto ctx = LugarDeNascer.contexto(level, j, ej.degrauDaNoite, ej.noiteDoCalendario());
		// a criatura da noite com o ensino (a N1: a revelação, os vultos e o ensino são a mesma, a da principal): nunca a que espreita nem a
		// paciente (o A-11d); a caçadora posta na principal (o GameTest) fica como era
		MenteDaNoite mente = mundo(level).mentes.get(j.getUUID());
		boolean ensino = vaga == Vaga.PRINCIPAL && !cacadora && mente != null && mente.plano.ensino != null;
		return SelecaoPeloContexto.escolher(base, ctx, ej.memoria, ensino);
	}

	/**
	 * A vaga terá a silenciosa nesta noite? A mente pergunta ao pedir o aviso: a semente da vaga se escolhe AGORA (o registro da noite; o
	 * nascer depois a reaproveita), e a silenciosa vem sem o Medo do aviso e sem o vento da caçada (o plano 2.3; a Q40 no padrão).
	 */
	static boolean silenciosaDaNoite(ServerLevel level, UUID u, Vaga vaga) {
		ServerPlayer j = level.getPlayerByUUID(u) instanceof ServerPlayer p ? p : null;
		if (j == null) {
			return false;
		}
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		EstadoDaNoite.Jogador ej = estado.jogador(u);
		long dia = JanelaDaNoite.noite(level.getDayTime());
		boolean[] nova = { false };
		String[] porque = { "" };
		EstadoDaNoite.Registro reg = estado.registroDaVaga(u, vaga, dia, () -> {
			SelecaoPeloContexto.Escolha e = escolher(level, ej, j, vaga, dia, false);
			nova[0] = true;
			porque[0] = e.porque();
			return e.semente();
		});
		boolean silenciosa = Genomas.sortear(reg.semente).temperamento() == Temperamento.SILENCIOSA;
		if (nova[0]) {
			MenteDaNoite mente = mundo(level).mentes.get(u);
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, mente == null ? 0F : mente.intensidade(), "escolha", -1.0, String.format(Locale.ROOT,
					"%s: a semente %d escolhida no aviso%s; %s", nome(vaga), reg.semente, silenciosa ? " (a SILENCIOSA: sem o Medo do aviso e sem o vento)"
							: "", porque[0]));
		}
		return silenciosa;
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

	/** Uma criatura dele no mundo (a de uma vaga ou a encenada), a silenciosa também. */
	@Nullable
	static CriaturaDoVirus algumaDele(ServerLevel level, EstadoDaNoite estado, DoMundo m, UUID u) {
		return algumaDele(level, estado, m, u, false);
	}

	/** Uma criatura dele no mundo que SOA (a de uma vaga ou a encenada, nunca a silenciosa), para o sinal de verdade soar perto dela. */
	@Nullable
	static CriaturaDoVirus algumaQueSoa(ServerLevel level, EstadoDaNoite estado, DoMundo m, UUID u) {
		return algumaDele(level, estado, m, u, true);
	}

	@Nullable
	static CriaturaDoVirus algumaDele(ServerLevel level, EstadoDaNoite estado, DoMundo m, UUID u, boolean soAQueSoa) {
		for (Vaga v : Vaga.values()) {
			CriaturaDoVirus c = estado.ativa(level, u, v);
			if (c != null && !(soAQueSoa && c.silenciosa())) {
				return c;
			}
		}
		for (Encenacao e : m.encenacoes) {
			if (e.jogador.equals(u) && !e.criatura.isRemoved() && !(soAQueSoa && e.criatura.silenciosa())) {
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

	/**
	 * O jogador morreu de noite (o {@link MorteNaNoite}; a revisão independente, 21/11/2026: o achado 2 de "diretor-da-noite"): a graça só
	 * quando ELA o pegou (o plano, a tabela da 2.1: "ela pegou o jogador"; a Q11 no padrão): a morte pela criatura, ou com uma caçadora na CAÇA
	 * atrás dele a &lt; {@link ParametrosDaNoite#CHEGOU} blocos (a queda na fuga, o empurrão dela: a fonte vem sem a criatura). Nas outras
	 * mortes (a queda longe dela, a fome, o fogo dele, o /kill), a caçada segue e o degrau não desce; a noite não é sobrevivida (o
	 * {@code morreu}), e a sequência zera de todo jeito (o {@code MorteNaNoite}).
	 */
	static void morteDeNoite(ServerLevel level, ServerPlayer j, @Nullable CriaturaDoVirus quemMatou, String causa) {
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		DoMundo m = mundo(level);
		EstadoDaNoite.Jogador ej = estado.jogador(j.getUUID());
		abrirNoite(level, estado, m, ej, j, JanelaDaNoite.noite(level.getDayTime()));
		ej.morreu = true;
		estado.setDirty();
		CriaturaDoVirus perto = quemMatou != null ? null : cacandoPerto(level, estado, j);
		if (quemMatou != null) {
			pego(level, j, "ela o alcançou", quemMatou);
		} else if (perto != null) {
			pego(level, j, String.format(Locale.ROOT, "morreu (%s) fugindo dela, a %.1f blocos", causa, perto.distanceTo(j)), perto);
		} else {
			MenteDaNoite mente = m.mentes.get(j.getUUID());
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, mente == null ? 0F : mente.intensidade(), "morte_sem_ela", -1.0, String.format(
					Locale.ROOT, "morreu (%s) sem ela por perto: nada de graça, a caçada segue e o degrau não desce", causa));
		}
	}

	/** Uma criatura do diretor na CAÇA atrás do jogador (o alvo nele) a &lt; {@link ParametrosDaNoite#CHEGOU} blocos, ou null. */
	@Nullable
	static CriaturaDoVirus cacandoPerto(ServerLevel level, EstadoDaNoite estado, ServerPlayer j) {
		CriaturaDoVirus melhor = null;
		double d2 = CHEGOU * CHEGOU;
		for (UUID id : estado.todasAsAtivas()) {
			if (level.getEntity(id) instanceof CriaturaDoVirus c && !c.isRemoved() && c.fase() == Fase.CACA && c.getTarget() == j
					&& c.distanceToSqr(j) < d2) {
				d2 = c.distanceToSqr(j);
				melhor = c;
			}
		}
		return melhor;
	}

	/** A graça sem a criatura que o pegou (o {@code /dd}, os GameTests de antes). */
	static void pego(ServerLevel level, ServerPlayer j, String porque) {
		pego(level, j, porque, null);
	}

	/**
	 * Ela o pegou: a graça. As dele se enterram, e também a que o pegou e toda criatura do diretor com ele como alvo, de quem for (em grupo, a
	 * caçadora de outro jogador: a revisão independente, 21/11/2026, o achado 3 de "diretor-da-noite"); daí até o amanhecer, só sinais
	 * ({@link #emGraca}: a V4 não o escolhe como alvo novo).
	 */
	static void pego(ServerLevel level, ServerPlayer j, String porque, @Nullable CriaturaDoVirus quemPegou) {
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
		// as dos outros: a que o pegou e as que o caçam (o alvo nele)
		int outras = 0;
		for (UUID id : estado.todasAsAtivas()) {
			if (level.getEntity(id) instanceof CriaturaDoVirus c && !c.isRemoved() && !u.equals(c.dono()) && (c == quemPegou || c.getTarget() == j)) {
				c.ordenar(Ordem.ENTERRAR);
				outras++;
			}
		}
		if (quemPegou != null && !quemPegou.isRemoved() && quemPegou.dono() == null) {
			// a que nasceu sem o diretor (o /summon) também se enterra
			quemPegou.ordenar(Ordem.ENTERRAR);
			outras++;
		}
		if (outras > 0) {
			RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "enterrar", -1.0, String.format(Locale.ROOT,
					"a graça: %d de outro jogador (a que o pegou e as que o caçavam) se enterram", outras));
		}
	}

	/**
	 * O jogador está na graça agora (ela o pegou nesta noite e a noite não fechou)? A V4 pula quem está na graça ao escolher um alvo novo (o
	 * {@code Caca.acharQuemVe}): em grupo, a caçadora de outro jogador não o caça de novo até o amanhecer (a revisão independente, 21/11/2026).
	 */
	public static boolean emGraca(ServerLevel level, UUID jogador) {
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(level).jogadorSe(jogador);
		return ej != null && ej.pego && !ej.fechada && ej.diaDaConta == JanelaDaNoite.noite(level.getDayTime());
	}

	/**
	 * O SILÊNCIO ANTES DO SUSTO (a J3, 26/11/2026; o pedido da J3, item 7): o vento morre de vez. Só o diretor escreve o Medo (o contrato do
	 * {@code Medo} do núcleo): a {@code MetaDoSusto} chama aqui no começo do aviso, e o Medo vai a {@link ParametrosDoSusto#MEDO_DO_SILENCIO}
	 * (1,0), segurado por {@code tiques} (o aviso, o bote e o susto). A mente do jogador fica sabendo ({@code MenteDaNoite.medoDoSusto}): ela
	 * não manda um nível menor por cima enquanto o cliente segura o 1,0. A graça (a morte) zera o Medo, como hoje.
	 */
	public static void silencioDoSusto(ServerPlayer j, int tiques) {
		Medo.enviar(j, ParametrosDoSusto.MEDO_DO_SILENCIO, tiques);
		ServerLevel level = j.server.overworld();
		MenteDaNoite mente = mundo(level).mentes.get(j.getUUID());
		if (mente != null) {
			mente.medoDoSusto(JanelaDaNoite.relogio(level.getDayTime()), ParametrosDoSusto.MEDO_DO_SILENCIO, tiques);
		}
		doSusto(j, "medo", -1.0, String.format(Locale.ROOT, "%.2f segurado %.1f s (o silêncio antes do susto)", ParametrosDoSusto.MEDO_DO_SILENCIO,
				tiques / (double) SEGUNDO));
	}

	/**
	 * Uma linha do susto no registro da noite (o {@code [noite] susto ...} do log e o CSV do {@code /dd criatura registrar}), com o degrau e a
	 * intensidade do jogador (a J3). O estado e a mente vêm do mundo do diretor (o principal do servidor, como no {@code ModoDeMedida}); a luz
	 * da linha, do mundo do jogador.
	 */
	public static void doSusto(ServerPlayer j, String evento, double distancia, String detalhe) {
		ServerLevel diretor = j.server.overworld();
		EstadoDaNoite.Jogador ej = EstadoDaNoite.de(diretor).jogadorSe(j.getUUID());
		MenteDaNoite mente = mundo(diretor).mentes.get(j.getUUID());
		RegistroDaNoite.evento(j.serverLevel(), j, ej == null ? 0 : ej.degrauDaNoite, mente == null ? 0F : mente.intensidade(), evento, distancia,
				detalhe);
	}

	/**
	 * O jogador saiu do jogo (o {@code ServerPlayConnectionEvents.DISCONNECT}; a revisão independente, 21/11/2026: o achado 1 de
	 * "criatura-nucleo"): as dele se enterram (fora da janela, saem na hora), e as buscas e as encenações dele saem. Sem isso, a caçadora dele
	 * seguia no mundo sem a mente e caçava outro jogador, fora do teto do grupo. A mente fica durante a noite: quem volta acha a vaga vazia, e
	 * a criatura volta pelo aviso de volta (a caçada não para); fora da noite, a mente e o resto dele saem do {@link DoMundo}.
	 */
	static void saiu(ServerPlayer j) {
		for (Map.Entry<ServerLevel, DoMundo> e : List.copyOf(MUNDOS.entrySet())) {
			saiu(e.getKey(), e.getValue(), j);
		}
	}

	static void saiu(ServerLevel level, DoMundo m, ServerPlayer j) {
		UUID u = j.getUUID();
		EstadoDaNoite estado = EstadoDaNoite.de(level);
		long dt = level.getDayTime();
		boolean naJanela = JanelaDaNoite.podeHaver(dt);
		int n = 0;
		for (Vaga v : Vaga.values()) {
			CriaturaDoVirus c = estado.ativa(level, u, v);
			if (c == null) {
				continue;
			}
			n++;
			if (naJanela) {
				c.ordenar(Ordem.ENTERRAR);
			} else {
				estado.soltar(u, v);
				ContextoDaNoite.tirar(c.getUUID());
				c.ordenar(Ordem.RECOLHER);
			}
		}
		Iterator<Encenacao> it = m.encenacoes.iterator();
		while (it.hasNext()) {
			Encenacao e = it.next();
			if (!e.jogador.equals(u)) {
				continue;
			}
			if (!e.criatura.isRemoved()) {
				n++;
				if (naJanela) {
					e.criatura.getNavigation().stop();
					e.criatura.ordenar(Ordem.ENTERRAR);
				} else {
					tirar(level, e.criatura);
					e.criatura.ordenar(Ordem.RECOLHER);
				}
			}
			it.remove();
		}
		m.buscas.removeIf(b -> b.jogador.equals(u));
		int r = JanelaDaNoite.relogio(dt);
		boolean naNoite = r >= MENTE_DE && r <= JanelaDaNoite.FIM;
		if (!naNoite) {
			m.mentes.remove(u);
			m.diaDaMente.remove(u);
			m.vidaAntes.remove(u);
			m.ultimoTitulo.remove(u);
		}
		if (n > 0 || naNoite) {
			EstadoDaNoite.Jogador ej = estado.jogadorSe(u);
			RegistroDaNoite.evento(level, j, ej == null ? 0 : ej.degrauDaNoite, 0F, "saiu", -1.0, String.format(Locale.ROOT,
					"saiu do jogo: %d dele %s%s", n, naJanela ? "se enterram" : "saem do mundo", naNoite ? "; a mente fica até ele voltar ou a noite fechar" : ""));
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
		RegistroDaNoite.evento(level, j, ej.degrauDaNoite, 0F, "degrau", -1.0, String.format(Locale.ROOT,
				"o /dd criatura noite: o degrau %d (o degrau desta noite %d; a noite %d do calendário)", ej.degrau, ej.degrauDaNoite,
				ej.noiteDoCalendario()));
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
		if (ej.fechada && ej.diaDaConta == JanelaDaNoite.noite(dt)) {
			return "a noite já fechou: nada";
		}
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
				// a hora de verdade (a 3ª reverificação): no crepúsculo, nada nasce antes das 13.000; e (a 4ª e a 5ª) de 22.372 em diante o
				// nascer pode não caber até as 22.500 (o passo a cada segundo e os 10 tiques da busca que só aceita o lugar bom), quando nada
				// nasce: o aviso nem começa, para a mensagem não prometer o que não vem
				int r = JanelaDaNoite.relogio(dt);
				int nasce = MenteDaNoite.nascerDoForcado(r);
				if (nasce == PlanoDaNoite.SEM) {
					return "tarde: depois das 22.500 nada nasce, e o aviso de agora não chegaria ao nascer a tempo: nada começou";
				}
				List<Pedido> l = mente.forcar(Vaga.PRINCIPAL, p, r);
				if (l.isEmpty()) {
					return "a vaga principal está em uso (ou a graça): nada";
				}
				for (Pedido x : l) {
					cumprir(level, estado, m, ej, mente, j, x);
				}
				String quando = nasce == r + AVISO_MIN ? "nasce em 5 s"
						: nasce == JanelaDaNoite.CACADAS_INICIO ? "no crepúsculo: nasce às 13.000, quando as caçadas começam"
								: "no crepúsculo: o reaviso às 13.000, quando as caçadas começam, e o nascer às "
										+ String.format(Locale.ROOT, "%,d", nasce).replace(',', '.');
				return "o aviso da " + (p == Papel.ENSINO ? "caçada de ensino" : "caçada") + " (" + quando + ")";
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
			l.add(String.format(Locale.ROOT, "%s: degrau %d (o desta noite %d%s; a noite %d do calendário), sequência %d, recorde %d, noites contadas "
					+ "%d, a próxima pesada em %d, ficou %d, a memória %d, a presença %.0f%%%s%s%s", j.getGameProfile().getName(), ej.degrau,
					ej.degrauDaNoite, ej.pesadaHoje ? ", PESADA" : "", ej.noiteDoCalendario(), ej.sequencia, ej.recorde, ej.noitesContadas,
					ej.proximaPesada, ej.ficou, ej.memoria.quantas(),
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
