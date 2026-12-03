package com.devilsden.criaturas.goals.caca;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura;
import com.devilsden.criaturas.entidade.Ordem;
import com.devilsden.criaturas.entidade.Visao;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.mixin.AlvoDaAranhaAcessor;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.navegacao.CustosDoCaminho;
import com.devilsden.criaturas.navegacao.FontesDeCalor;
import com.devilsden.criaturas.navegacao.NavegacaoDaCriatura;
import com.devilsden.criaturas.noite.ContextoDaNoite;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.criaturas.percepcao.Percepcao;
import com.devilsden.criaturas.percepcao.RaiosDaEscuta;
import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * A CAÇA DE UMA CRIATURA: o que ela percebe, lembra e decide (a V4, pacote 1, a família V-e; o plano da Alpha, 2.1 "A noite como jogo" e
 * "O atordoamento no lugar da morte, e a volta mudada"; a {@code lista-v4p1.md}). Um por criatura, só no servidor, criado na 1ª vez que se
 * pede ({@code CriaturaDoVirus.caca()}: as metas nascem dentro do construtor do {@code Mob}, antes dos campos).
 * <ul>
 * <li><b>A percepção</b> (a cada 4 tiques): ela vê o jogador pela luz nele ({@link Percepcao}); na CACA, vendo, segue o jogador; sem ver,
 * vai ao último ponto conhecido; sem perceber por {@link NumerosDaCaca#memoria} tiques E a ≥ {@link NumerosDaCaca#distanciaDePerder}
 * blocos, o perde (a PROCURA). A caçada não para: só o atordoado, o amanhecer (o diretor) ou o sol.</li>
 * <li><b>A pista</b>: o que ela ouviu ({@link #ouviu}) e a região que o diretor apontou ({@link #darPista}); a busca vai até lá.</li>
 * <li><b>A presença</b>: o tempo à vista dele a menos de 12 blocos, sem recuar, até o {@link NumerosDaCaca#presenca}: então o bote pelo
 * flanco, mesmo no facho. Não há "recolher" por presença.</li>
 * <li><b>Os degraus do atordoado</b> ({@link #degrauDe}): o fogo; o dano grande (≥ 40 em ≤ 100 tiques, ou explosão); o acumulado. A
 * IMUNIDADE de 8 a 15 s pela mesma classe (o DANO ou o FOGO) desde a volta, com o golpe "sem efeito" ({@link #imune}).</li>
 * <li><b>A volta mudada</b> pelas regras da V2: a marca do atordoar no começo ({@link #marcarOAtordoar}: a crosta, o toco novo) e a do
 * levantar na volta ({@link #registrarVolta}: o toco que vira broto, o broto que cresce); a QUEIMADA no fogo. Na volta ela retoma o último
 * alvo, se ele está fora da graça ({@link #aoVoltar}).</li>
 * <li><b>O sol</b>: fora da faixa da noite do relógio e com o céu à vista, grita e se enterra (sai do mundo).</li>
 * </ul>
 */
public final class Caca {
	/** A classe da causa para a imunidade. */
	public enum Classe {
		/** a espada, a flecha, a explosão: o acumulado e o grande */
		DANO,
		/** o fogo e o calor */
		FOGO
	}

	/** O dano grande: este dano, ou mais, em {@link #JANELA_DO_DANO} tiques (a barra inteira em 5 s). */
	public static final float DANO_GRANDE = 40.0F;
	public static final int JANELA_DO_DANO = 100;
	/** O dano grande: a queda antes de se enterrar e o tempo todo fora (15 a 30 s). */
	public static final int GRANDE_QUEDA_MIN = 40;
	public static final int GRANDE_QUEDA_MAX = 60;
	public static final int GRANDE_TOTAL_MIN = 300;
	public static final int GRANDE_TOTAL_MAX = 600;
	/** O fogo: a fuga (1,5 a 3 s) e o tempo sumida (45 a 120 s, × 0,75 a cada vez na mesma noite, mínimo 20 s). */
	public static final int FUGA_MIN = 30;
	public static final int FUGA_MAX = 60;
	public static final int FOGO_MIN = 900;
	public static final int FOGO_MAX = 2400;
	public static final double FOGO_REPETE = 0.75;
	public static final int FOGO_PISO = 400;
	/** A imunidade pela mesma classe, desde a volta: de 8 a 15 s. */
	public static final int IMUNE_MIN = 160;
	public static final int IMUNE_MAX = 300;
	/** O evento do "sem efeito": no máximo 1 a cada 10 tiques. */
	public static final int SEM_EFEITO_A_CADA = 10;
	/** A percepção roda a cada 4 tiques. */
	public static final int PERCEBE_A_CADA = 4;
	/** A presença conta a menos de 12 blocos. */
	public static final double PRESENCA_PERTO = 12.0;
	/** Na ESPREITA (rondando para o diretor), ela só caça quem ela percebe a até 6 blocos. */
	public static final double ESPREITA_CACA_A = 6.0;
	/** Na volta, ela retoma o último alvo a até 64 blocos, se ele está fora da graça ({@link #retomavel}). */
	public static final double RETOMA_ATE = 64.0;
	/** Quem anda para longe dela a 2 blocos/s ou mais foge (o bote sem o aviso parado e sem o recobrar). */
	public static final double FOGE_DESDE = 0.1;
	/** A barulhenta: o grito ao achar o alvo a mais de 16 blocos e a cada 15 a 25 s caçando. */
	public static final double GRITO_DE_LONGE = 16.0;
	public static final int GRITO_MIN = 300;
	public static final int GRITO_MAX = 500;
	/** A paciente: perdido o jogador, espera parada de 5 a 10 s antes de procurar. */
	public static final int ESPERA_MIN = 100;
	public static final int ESPERA_MAX = 200;

	private final CriaturaDoVirus c;
	@Nullable
	private NumerosDaCaca numeros;
	private long sementeDosNumeros;

	// a percepção e a memória
	private boolean alvoVisto;
	private long ultimoVisto = Long.MIN_VALUE / 2;
	@Nullable
	private Vec3 ultimaPosicao;
	@Nullable
	private UUID ultimoAlvo;
	/** O alvo de que a memória fala (o alvo trocado por fora recomeça a memória). */
	@Nullable
	private UUID alvoDaMemoria;
	// a pista (o som, o diretor)
	@Nullable
	private Vec3 pista;
	private long tiqueDaPista = Long.MIN_VALUE / 2;
	private boolean pistaNova;
	// a presença
	private int presenca;
	// o recuo do facho e o bote (a meta da investida escreve)
	private long recuoAte = -1;
	private long recuoLivreEm = -1;
	private boolean emBote;
	/** (a J3) No passo do susto da {@link MetaDoSusto} (ela de pé no rosto dele): daqui só o fogo nela salva (o {@code pedirAtordoado}). */
	private boolean noSusto;
	private long ultimoAviso = -1;
	private long ultimoBote = -1;
	// a imunidade e o dano recente
	private long imuneDanoAte = -1;
	private long imuneFogoAte = -1;
	private long ultimoSemEfeito = Long.MIN_VALUE / 2;
	private final long[] tiquesDoDano = new long[16];
	private final float[] quantosDoDano = new float[16];
	private int proximoDano;
	// os fogos sem a volta mudada (a Q14 desligada)
	private int fogosSemAVolta;
	// o alvo em movimento (a posição a cada tique e a velocidade suavizada, em blocos por tique): quem foge
	@Nullable
	private Vec3 posDoAlvoAntes;
	private Vec3 velDoAlvo = Vec3.ZERO;
	private long tiqueDoAlvo = Long.MIN_VALUE;
	// a barulhenta e a paciente
	private long proximoGrito = -1;
	private long esperaAte = -1;
	// o tique do mundo de agora (o relógio da caça)
	private long agora;
	// a presa (o Topo do Nether, etapa 4: o mob do Nether fora do abrigo; a {@link Presa}, a {@link MetaDaPresa})
	@Nullable
	private java.lang.ref.WeakReference<Mob> presa;
	private long presaDesde;
	private long presaLivreEm = -1;

	public Caca(CriaturaDoVirus criatura) {
		this.c = criatura;
	}

	// ---------------------------------------------------------------- os números

	/** Os números desta criatura (refeitos se a semente mudou). */
	public NumerosDaCaca numeros() {
		Genoma g = this.c.genoma();
		if (this.numeros == null || this.sementeDosNumeros != g.semente()) {
			this.numeros = NumerosDaCaca.de(g);
			this.sementeDosNumeros = g.semente();
		}
		return this.numeros;
	}

	public JeitoDaCaca jeito() {
		return this.numeros().jeito();
	}

	/** O modificador da navegação para a velocidade dada em blocos/s, com o atributo de agora. */
	public double modificador(double blocosPorSegundo) {
		return NumerosDaCaca.modificador(blocosPorSegundo, this.c.getAttributeValue(Attributes.MOVEMENT_SPEED));
	}

	/** O modificador da caça, freado na luz de bloco ≥ 8 nos pés dela. */
	public double modificadorDaCaca() {
		boolean claro = this.c.level().getBrightness(LightLayer.BLOCK, this.c.blockPosition()) >= Percepcao.CLARO_DESDE;
		return this.modificador(this.numeros().cacaNaLuz(claro));
	}

	// ---------------------------------------------------------------- o tique

	/** Um tique do servidor (o {@code CriaturaDoVirus.tick}, antes da máquina): a percepção, a perda, a presença, o grito, o sol. */
	public void tique() {
		this.agora = this.c.level().getGameTime();
		if (this.recuoAte >= 0 && this.agora >= this.recuoAte) {
			this.recuoAte = -1;
			this.c.setMarcas(Marcas.com(this.c.marcas(), Marcas.RECUANDO, false));
		}
		Fase f = this.c.fase();
		if (this.agora % 20 == 0 && f != Fase.ENTERRANDO && f != Fase.SUMIDA && f != Fase.EMERGINDO && this.soNoCeuDeDia()) {
			// o sol: grita e se enterra (sai do mundo); a marca do sol (a V2: nada fica)
			this.c.emitir(EventosDaCriatura.GRITO);
			this.marcarOAtordoar(Marcas.Causa.SOL);
			this.c.ordenar(Ordem.ENTERRAR);
			return;
		}
		if (!f.andando()) {
			this.presenca = 0;
			this.emBote = false;
			this.posDoAlvoAntes = null;
			this.presa = null;
			return;
		}
		this.seguirOAlvo();
		if ((this.agora + this.c.getId()) % PERCEBE_A_CADA == 0) {
			this.perceber(f);
		}
		this.pensarNaPresa(f);
		if (f == Fase.CACA && this.jeito() == JeitoDaCaca.BARULHENTA && this.c.getTarget() != null && this.agora >= this.proximoGrito) {
			this.gritar();
		}
	}

	private void perceber(Fase f) {
		if (ContextoDaNoite.encenada(this.c)) {
			// o vulto e a revelação (a V5): o diretor a move e decide; a caça não percebe nem reengaja
			this.alvoVisto = false;
			return;
		}
		RandomSource r = this.c.getRandom();
		LivingEntity alvo = this.c.getTarget();
		if (alvo != null && (!alvo.isAlive() || alvo.level() != this.c.level() || (alvo instanceof Player p && !Percepcao.alvoValido(p)))) {
			this.c.setTarget(null);
			alvo = null;
		}
		if (alvo != null && !alvo.getUUID().equals(this.alvoDaMemoria)) {
			// o alvo novo que ela não achou sozinha (o diretor ao pô-la, a volta, o comando): ela começa sabendo onde ele estava agora
			this.alvoDaMemoria = alvo.getUUID();
			this.ultimaPosicao = alvo.position();
			this.ultimoVisto = this.agora;
		}
		boolean ve = alvo instanceof Player p && Percepcao.ve(this.c, p);
		// a contida (a 2ª caçadora da N8 que espera, a V5) não pega alvo novo até o diretor soltar
		if (!ve && !ContextoDaNoite.contida(this.c)) {
			Player outro = this.acharQuemVe(f == Fase.ESPREITA ? ESPREITA_CACA_A : Double.MAX_VALUE);
			if (outro != null && outro != alvo) {
				boolean longe = outro.distanceTo(this.c) > GRITO_DE_LONGE;
				this.c.setTarget(outro);
				this.alvoDaMemoria = outro.getUUID();
				alvo = outro;
				ve = true;
				if (longe && this.jeito() == JeitoDaCaca.BARULHENTA) {
					this.gritar();
				}
			}
		}
		this.alvoVisto = ve;
		if (ve && this.presa != null) {
			// o jogador vem primeiro (a escolha 5 da especificação 04-etapa4)
			this.largarAPresa();
		}
		if (ve) {
			this.ultimoVisto = this.agora;
			this.ultimaPosicao = alvo.position();
			this.ultimoAlvo = alvo.getUUID();
			this.esperaAte = -1;
			if (f == Fase.ESPREITA && alvo.distanceTo(this.c) > ESPREITA_CACA_A) {
				// rondando para o diretor: vê e vigia, mas só caça quem chega a 6 blocos
				return;
			}
			if (f != Fase.CACA) {
				this.c.ordenar(Ordem.CACAR);
				DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[caca] achou %s a %.1f blocos (%s, a luz %d, na mão %d): semente %d",
						alvo.getName().getString(), alvo.distanceTo(this.c), f, Percepcao.luzNosOlhos(this.c.level(), alvo),
						Percepcao.luzNaMao(alvo), this.c.getSemente()));
			}
			this.contarPresenca(alvo);
			return;
		}
		if (this.presenca > 0) {
			this.presenca = Math.max(0, this.presenca - 1);
		}
		if (f == Fase.CACA && alvo != null) {
			// sem perceber: perde depois da memória, se está longe; a pista nova vira o último ponto
			if (this.pistaNova && this.pista != null) {
				this.ultimaPosicao = this.pista;
			}
			NumerosDaCaca n = this.numeros();
			if (this.agora - this.ultimoVisto >= n.memoria() && alvo.distanceTo(this.c) >= n.distanciaDePerder()) {
				if (this.pista == null || this.tiqueDaPista < this.ultimoVisto) {
					this.pista = this.ultimaPosicao;
					this.tiqueDaPista = this.agora;
				}
				this.pistaNova = true;
				if (this.jeito() == JeitoDaCaca.PACIENTE) {
					this.esperaAte = this.agora + ESPERA_MIN + r.nextInt(ESPERA_MAX - ESPERA_MIN + 1);
				}
				this.c.ordenar(Ordem.PROCURAR);
				DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[caca] perdeu %s a %.1f blocos: procura (semente %d)",
						alvo.getName().getString(), alvo.distanceTo(this.c), this.c.getSemente()));
			}
		}
	}

	// ---------------------------------------------------------------- a presa (o Topo do Nether, etapa 4, 02/12/2026)

	/** A presa de agora (o mob do Nether), ou null. */
	@Nullable
	public Mob presa() {
		Mob p = this.presa == null ? null : this.presa.get();
		return p == null || p.isRemoved() ? null : p;
	}

	/**
	 * A presa vale AGORA (o {@code canContinueToUse} da {@link MetaDaPresa}, a cada tique; a correção dos críticos: ela cai no tique em que o
	 * jogador é percebido)? A fase, o jogador percebido, a presa viva e fora do abrigo (pela posição), o teto de 15 s e, na ESPREITA, ela fora
	 * da tela de todos.
	 */
	public boolean presaVale() {
		Mob p = this.presa();
		if (p == null) {
			return false;
		}
		Fase f = this.c.fase();
		return Presa.continua(f, this.alvoVisto, p.isAlive() && p.level() == this.c.level(), NoiteDoNether.abrigado(p),
				this.c.level().getGameTime() - this.presaDesde, f == Fase.ESPREITA && this.elaNaTela());
	}

	private void largarAPresa() {
		this.presa = null;
		this.presaLivreEm = this.agora + Presa.PRESA_ESPERA;
	}

	/** Ela pode estar na tela de algum jogador (os pés e a altura dos olhos, o cone largo de 80°: a regra da V5)? */
	private boolean elaNaTela() {
		return MetaDeRondar.vistoPorAlguem(this.c.level(), this.c.position())
				|| MetaDeRondar.vistoPorAlguem(this.c.level(), this.c.getEyePosition().subtract(0.0, 0.6, 0.0));
	}

	/** A presa, a cada tique: larga a que não vale; a cada 20 tiques, sem presa e sem jogador percebido, escolhe a mais perto que ela vê. */
	private void pensarNaPresa(Fase f) {
		if (this.presa != null) {
			if (!this.presaVale()) {
				this.largarAPresa();
			}
			return;
		}
		if (this.agora < this.presaLivreEm || (this.agora + this.c.getId()) % Presa.OLHA_A_CADA != 0) {
			return;
		}
		if (!Presa.podeCacar(f, this.alvoVisto, ContextoDaNoite.encenada(this.c), ContextoDaNoite.contida(this.c), ContextoDaNoite.papel(this.c))
				|| !RegrasDoNether.ativo(this.c.level())) {
			return;
		}
		boolean espreita = f == Fase.ESPREITA;
		if (espreita && this.elaNaTela()) {
			return;
		}
		boolean elaNaFogueira = this.noRaioDaFogueira(this.c.position());
		List<Mob> perto = this.c.level().getEntitiesOfClass(Mob.class, this.c.getBoundingBox().inflate(Presa.CAIXA), RegrasDoNether::doNether);
		perto.sort(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(this.c)));
		for (Mob m : perto) {
			boolean naTela = espreita && (MetaDeRondar.vistoPorAlguem(this.c.level(), m.position())
					|| MetaDeRondar.vistoPorAlguem(this.c.level(), m.getEyePosition().subtract(0.0, 0.6, 0.0)));
			if (Presa.candidata(f, true, m.isAlive(), NoiteDoNether.abrigado(m), Percepcao.veMob(this.c, m), naTela,
					elaNaFogueira || this.noRaioDaFogueira(m.position()))) {
				this.presa = new java.lang.ref.WeakReference<>(m);
				this.presaDesde = this.agora;
				NoiteDoNether.presasEscolhidas++;
				DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[caca] presa: %s a %.1f blocos (%s): semente %d",
						m.getType().toShortString(), m.distanceTo(this.c), f, this.c.getSemente()));
				return;
			}
		}
	}

	/** A posição do alvo a cada tique e a velocidade dele, suavizada (o jogador sintético anda pelo {@code move}: a posição é a verdade). */
	private void seguirOAlvo() {
		LivingEntity alvo = this.c.getTarget();
		if (alvo == null) {
			this.posDoAlvoAntes = null;
			this.velDoAlvo = Vec3.ZERO;
			return;
		}
		Vec3 p = alvo.position();
		if (this.posDoAlvoAntes != null && this.agora == this.tiqueDoAlvo + 1) {
			Vec3 v = p.subtract(this.posDoAlvoAntes);
			this.velDoAlvo = v.lengthSqr() > 4.0 ? Vec3.ZERO : this.velDoAlvo.scale(0.6).add(v.scale(0.4));
		} else {
			this.velDoAlvo = Vec3.ZERO;
		}
		this.posDoAlvoAntes = p;
		this.tiqueDoAlvo = this.agora;
	}

	/**
	 * O alvo FOGE: anda para longe dela a {@link #FOGE_DESDE} blocos por tique ou mais (2 blocos/s; a calibração da V5-p2: contra quem foge, o
	 * aviso parado e o recobrar a faziam perder distância a cada ciclo, e o corredor nunca era pego).
	 */
	public boolean alvoFoge() {
		LivingEntity alvo = this.c.getTarget();
		if (alvo == null) {
			return false;
		}
		double dx = alvo.getX() - this.c.getX();
		double dz = alvo.getZ() - this.c.getZ();
		double d = Math.sqrt(dx * dx + dz * dz);
		if (d < 1.0E-3) {
			return false;
		}
		return (this.velDoAlvo.x * dx + this.velDoAlvo.z * dz) / d >= FOGE_DESDE;
	}

	/**
	 * O jogador que ela vê, o mais perto, até {@code ate} blocos; null se nenhum. Quem está na graça (uma criatura o pegou nesta noite: a V5,
	 * {@code DiretorDaNoite.emGraca}) não é escolhido: em grupo, a caçadora de outro jogador não volta a caçá-lo até o amanhecer (a revisão
	 * independente, 21/11/2026).
	 */
	@Nullable
	private Player acharQuemVe(double ate) {
		Player melhor = null;
		double melhorD = ate * ate;
		ServerLevel mundo = this.c.level() instanceof ServerLevel s ? s : null;
		for (Player p : this.c.level().players()) {
			double d = p.distanceToSqr(this.c);
			if (d < melhorD && d <= Percepcao.CLARO_MAX * Percepcao.CLARO_MAX && (mundo == null || !DiretorDaNoite.emGraca(mundo, p.getUUID()))
					&& Percepcao.ve(this.c, p)) {
				melhor = p;
				melhorD = d;
			}
		}
		return melhor;
	}

	/** A presença: à vista dele a menos de 12 blocos, sem recuar. */
	private void contarPresenca(LivingEntity alvo) {
		if (alvo instanceof ServerPlayer sp && !this.recuando() && alvo.distanceTo(this.c) < PRESENCA_PERTO && Visao.viu(sp, this.c)) {
			this.presenca += PERCEBE_A_CADA;
		} else if (this.presenca > 0) {
			this.presenca = Math.max(0, this.presenca - 1);
		}
	}

	private void gritar() {
		this.c.emitir(EventosDaCriatura.GRITO);
		this.proximoGrito = this.agora + GRITO_MIN + this.c.getRandom().nextInt(GRITO_MAX - GRITO_MIN + 1);
	}

	/**
	 * O sol: em qualquer mundo com o dia (a entidade não depende do mundo Devils Den, a regra da V0), o relógio fora da faixa da noite (a
	 * {@code JanelaDaNoite}) e o céu à vista dos olhos. O GameTest roda de dia no mundo plano: o teste com criatura ao ar livre põe a noite.
	 */
	private boolean soNoCeuDeDia() {
		return this.c.level() instanceof ServerLevel s && !s.dimensionType().hasFixedTime() && !JanelaDaNoite.podeHaver(s.getDayTime())
				&& s.canSeeSky(BlockPos.containing(this.c.getEyePosition()));
	}

	// ---------------------------------------------------------------- a escuta e a pista do diretor

	/**
	 * Ela ouviu um barulho em {@code pos} (o {@code OuvidoDaCriatura}): a pista. Sem o alvo à vista, o ponto vira o último conhecido; quem
	 * espreitava vai procurar. {@code quem}: o jogador que fez o barulho, se é de jogador (ela não sabe quem: só o ponto).
	 */
	public void ouviu(Vec3 pos, RaiosDaEscuta.Tipo tipo, @Nullable Player quem, double raio, double distancia) {
		Fase f = this.c.fase();
		if (!f.andando() || (f == Fase.CACA && this.alvoVisto)) {
			return;
		}
		if (ContextoDaNoite.contida(this.c) || ContextoDaNoite.encenada(this.c)) {
			// a contida não reengaja pelo som, e a encenada é do diretor (a V5)
			return;
		}
		this.pista = pos;
		this.tiqueDaPista = this.c.level().getGameTime();
		this.pistaNova = true;
		if (f == Fase.CACA) {
			this.ultimaPosicao = pos;
		} else if (f == Fase.ESPREITA) {
			this.c.ordenar(Ordem.PROCURAR);
		}
	}

	/** A pista da região que o diretor apontou (a V5): o ponto ao acaso a 12 a 24 blocos do jogador, nunca o bloco dele. */
	public void darPista(BlockPos regiao) {
		this.pista = Vec3.atBottomCenterOf(regiao);
		this.tiqueDaPista = this.c.level().getGameTime();
		this.pistaNova = true;
		if (this.c.fase() == Fase.CACA && !this.alvoVisto) {
			this.ultimaPosicao = this.pista;
		}
	}

	/** A pista de agora (o som, o diretor, o último visto), ou null. */
	@Nullable
	public Vec3 pista() {
		return this.pista != null ? this.pista : this.ultimaPosicao;
	}

	/** Há pista nova desde a última vez que a busca a pegou? (e a marca como pega) */
	public boolean pegarPistaNova() {
		boolean nova = this.pistaNova;
		this.pistaNova = false;
		return nova;
	}

	// ---------------------------------------------------------------- o que as metas leem

	public boolean alvoVisto() {
		return this.alvoVisto;
	}

	@Nullable
	public Vec3 ultimaPosicao() {
		return this.ultimaPosicao;
	}

	/** A presença estourou: o bote pelo flanco, mesmo no facho. */
	public boolean presencaEstourou() {
		return this.presenca >= this.numeros().presenca();
	}

	public int presenca() {
		return this.presenca;
	}

	/** Zera a presença (o bote, o atordoado). */
	public void zerarPresenca() {
		this.presenca = 0;
	}

	/** A paciente está esperando parada antes de procurar? */
	public boolean esperando() {
		return this.esperaAte >= 0 && this.c.level().getGameTime() < this.esperaAte;
	}

	public boolean recuando() {
		return this.recuoAte >= 0;
	}

	/** Pode recuar do facho agora (o intervalo entre um recuo e outro acabou)? */
	public boolean podeRecuar() {
		return this.c.level().getGameTime() >= this.recuoLivreEm;
	}

	/** O recuo do facho: {@code tiques} recuando (a marca RECUANDO, o evento 104), e o intervalo até o próximo. */
	public void recuar(int tiques, int intervalo) {
		long t = this.c.level().getGameTime();
		this.recuoAte = t + tiques;
		this.recuoLivreEm = t + tiques + intervalo;
		this.c.setMarcas(Marcas.com(this.c.marcas(), Marcas.RECUANDO, true));
		this.c.emitir(EventosDaCriatura.RECUO);
	}

	/** O tique do último aviso e do último bote (−1: nenhum): o {@code /dd} e os GameTests conferem o aviso antes do bote. */
	public long ultimoAviso() {
		return this.ultimoAviso;
	}

	public long ultimoBote() {
		return this.ultimoBote;
	}

	/** A investida avisa (o giro, 12 a 20 tiques antes do bote). */
	public void marcarAviso() {
		this.ultimoAviso = this.c.level().getGameTime();
	}

	/** No bote (o {@code canDisableShield}: o golpe do bote desarma o escudo). */
	public boolean emBote() {
		return this.emBote;
	}

	/** (a J3) No passo do susto (a {@link MetaDoSusto} escreve): só o fogo a atordoa ({@code CriaturaDoVirus.pedirAtordoado}). */
	public boolean noSusto() {
		return this.noSusto;
	}

	void setNoSusto(boolean noSusto) {
		this.noSusto = noSusto;
	}

	public void setEmBote(boolean emBote) {
		if (emBote && !this.emBote) {
			this.ultimoBote = this.c.level().getGameTime();
		}
		this.emBote = emBote;
	}

	// ---------------------------------------------------------------- o dano, os degraus e a imunidade

	/** A classe da causa para a imunidade: o fogo e o calor, ou o resto. */
	public static Classe classe(DamageSource fonte) {
		return fonte.is(DamageTypeTags.IS_FIRE) ? Classe.FOGO : Classe.DANO;
	}

	/** Imune agora a esta classe (desde a volta, de 8 a 15 s)? */
	public boolean imune(Classe classe) {
		long t = this.c.level().getGameTime();
		return classe == Classe.FOGO ? t < this.imuneFogoAte : t < this.imuneDanoAte;
	}

	/** O golpe "sem efeito": o evento 105 (o baque surdo da V6), no máximo 1 a cada 10 tiques. */
	public void semEfeito() {
		long t = this.c.level().getGameTime();
		if (t - this.ultimoSemEfeito >= SEM_EFEITO_A_CADA) {
			this.ultimoSemEfeito = t;
			this.c.emitir(EventosDaCriatura.SEM_EFEITO);
		}
	}

	/** Guarda o dano que entrou (a janela do dano grande). */
	public void registrarDano(float quanto) {
		this.tiquesDoDano[this.proximoDano] = this.c.level().getGameTime();
		this.quantosDoDano[this.proximoDano] = quanto;
		this.proximoDano = (this.proximoDano + 1) % this.tiquesDoDano.length;
	}

	/** O dano dos últimos {@link #JANELA_DO_DANO} tiques. */
	public float danoNaJanela() {
		long t = this.c.level().getGameTime();
		float soma = 0.0F;
		for (int i = 0; i < this.tiquesDoDano.length; i++) {
			if (this.quantosDoDano[i] > 0.0F && t - this.tiquesDoDano[i] <= JANELA_DO_DANO) {
				soma += this.quantosDoDano[i];
			}
		}
		return soma;
	}

	/** O degrau da causa: o fogo (qualquer dano de fogo ou calor), o grande (explosão, ou ≥ 40 na janela) ou o acumulado. */
	public MaquinaDaCriatura.Degrau degrauDe(@Nullable DamageSource fonte) {
		if (fonte != null && fonte.is(DamageTypeTags.IS_FIRE)) {
			return MaquinaDaCriatura.Degrau.FOGO;
		}
		if ((fonte != null && fonte.is(DamageTypeTags.IS_EXPLOSION)) || this.danoNaJanela() >= DANO_GRANDE) {
			return MaquinaDaCriatura.Degrau.GRANDE;
		}
		return MaquinaDaCriatura.Degrau.ACUMULADO;
	}

	/** O tempo sumida do fogo: de 45 a 120 s × 0,75 elevado às vezes anteriores na mesma noite, mínimo 20 s (conta pura). */
	public static int tiquesDoFogo(int base, int fogosAntes) {
		return Math.max(FOGO_PISO, (int) Math.round(base * Math.pow(FOGO_REPETE, Math.max(0, fogosAntes))));
	}

	/** O tempo sumida do dano grande, para o total (da queda à volta) ficar no sorteado de 300 a 600 tiques. */
	public static int tiquesSumidaDoGrande(int total, int queda) {
		return Math.max(20, total - queda - MaquinaDaCriatura.TIQUES_ENTERRANDO - MaquinaDaCriatura.TIQUES_EMERGINDO);
	}

	/**
	 * Quantos atordoados pelo fogo ela já teve nesta noite: as queimas da VOLTA (a V2 as conta no {@code Marcas.aoAtordoar}; a VOLTA viaja no
	 * {@code EstadoDaNoite}, e a recriada na mesma noite lembra); com a volta mudada desligada (a Q14), a conta desta criatura.
	 */
	public int fogosNaNoite() {
		return Genomas.Q14_VOLTA_MUDADA ? Marcas.queimas(this.c.volta()) : this.fogosSemAVolta;
	}

	/** O atordoado começou: a presença, o recuo e o bote zeram. */
	public void aoAtordoar() {
		this.presenca = 0;
		this.emBote = false;
		if (this.recuoAte >= 0) {
			this.recuoAte = -1;
			this.c.setMarcas(Marcas.com(this.c.marcas(), Marcas.RECUANDO, false));
		}
		LivingEntity alvo = this.c.getTarget();
		if (alvo != null) {
			this.ultimoAlvo = alvo.getUUID();
			if (this.ultimaPosicao == null) {
				this.ultimaPosicao = alvo.position();
			}
		}
	}

	/** A causa da V2 para o degrau (o acumulado, o grande, o fogo). */
	public static Marcas.Causa causaDe(MaquinaDaCriatura.Degrau degrau) {
		return switch (degrau) {
			case FOGO -> Marcas.Causa.FOGO;
			case GRANDE -> Marcas.Causa.GRANDE;
			default -> Marcas.Causa.ACUMULADO;
		};
	}

	/**
	 * A MARCA DO ATORDOAR (a V2, no COMEÇO do atordoado): o fogo seca a crosta e conta a queima; o grande tira um braço (o toco novo); o
	 * acumulado e o sol não marcam na hora. Liga a QUEIMADA no fogo.
	 */
	public void marcarOAtordoar(Marcas.Causa causa) {
		this.c.setVolta(Marcas.aoAtordoar(this.c.volta(), this.c.genoma(), causa));
		if (causa == Marcas.Causa.FOGO) {
			this.fogosSemAVolta++;
			this.c.setMarcas(Marcas.com(this.c.marcas(), Marcas.QUEIMADA, true));
		}
	}

	/**
	 * A VOLTA MUDADA (a V2, no levantar: o LEVANTOU do acumulado e o sair da terra do grande e do fogo): +1 volta, o toco novo vira toco, e um
	 * crescimento (o toco vira broto, o broto cresce, nasce um broto). "Ao voltar do atordoamento ela não é a mesma."
	 */
	public void registrarVolta(MaquinaDaCriatura.Degrau degrau) {
		if (degrau == MaquinaDaCriatura.Degrau.NENHUM) {
			return;
		}
		this.c.setVolta(Marcas.aoLevantar(this.c.volta(), this.c.genoma()));
	}

	/**
	 * Ela voltou a andar depois de um atordoado ou de um enterrar: a imunidade pela classe do degrau (de 8 a 15 s) e o alvo de volta (o
	 * último, se vivo, a até 64 blocos e fora da graça: a CACA; senão a PROCURA no último ponto). Quem está na graça
	 * ({@code DiretorDaNoite.emGraca}) não volta a ser alvo, nem o de agora nem o último (a reverificação, 21/11/2026, N24).
	 */
	public void aoVoltar(MaquinaDaCriatura.Degrau degrau) {
		RandomSource r = this.c.getRandom();
		long t = this.c.level().getGameTime();
		int imune = IMUNE_MIN + r.nextInt(IMUNE_MAX - IMUNE_MIN + 1);
		if (degrau == MaquinaDaCriatura.Degrau.FOGO) {
			this.imuneFogoAte = t + imune;
		} else if (degrau == MaquinaDaCriatura.Degrau.ACUMULADO || degrau == MaquinaDaCriatura.Degrau.GRANDE) {
			this.imuneDanoAte = t + imune;
		}
		LivingEntity alvo = this.c.getTarget();
		if (alvo instanceof Player p && this.naGraca(p)) {
			// na graça (ela ou outra o pegou nesta noite): ninguém o caça até o amanhecer, nem na volta
			this.c.setTarget(null);
			alvo = null;
		}
		if ((alvo == null || !alvo.isAlive()) && this.ultimoAlvo != null) {
			Player p = this.c.level().getPlayerByUUID(this.ultimoAlvo);
			if (this.retomavel(p)) {
				this.c.setTarget(p);
				alvo = p;
			}
		}
		if (alvo != null && alvo.isAlive()) {
			// ela retoma a caçada de onde ele está agora (a volta é a caça de novo; o "logo em seguida, ela volta a te perseguir")
			this.ultimaPosicao = alvo.position();
			this.ultimoVisto = t;
			this.c.ordenar(Ordem.CACAR);
		} else if (this.ultimaPosicao != null) {
			this.pista = this.ultimaPosicao;
			this.tiqueDaPista = t;
			this.pistaNova = true;
			this.c.ordenar(Ordem.PROCURAR);
		}
	}

	/**
	 * Para o caminho de vez, para a caça assumir o movimento (o aviso parado, o bote direto, o recobrar): o {@code stop()} e, na navegação da
	 * aranha (a que escala), o destino guardado, que ela seguiria empurrando o controle de movimento a cada tique ({@code AlvoDaAranhaAcessor}).
	 * Chamado A CADA TIQUE dessas fases: qualquer {@code createPath} na navegação da aranha (a sonda do abrigo, {@code MetasDoAbrigo.alcanca})
	 * guarda o destino de novo.
	 */
	public void pararANavegacao() {
		PathNavigation navegacao = this.c.getNavigation();
		navegacao.stop();
		if (navegacao instanceof WallClimberNavigation aranha) {
			((AlvoDaAranhaAcessor) aranha).devilsden$setPathToPosition(null);
		}
	}

	/** Apaga só o destino guardado da aranha, sem parar o caminho de agora (ela segue o caminho até o fim e para lá, sem ir reto depois). */
	public void apagarDestinoDaAranha() {
		if (this.c.getNavigation() instanceof WallClimberNavigation aranha) {
			((AlvoDaAranhaAcessor) aranha).devilsden$setPathToPosition(null);
		}
	}

	// ---------------------------------------------------------------- a fogueira acesa (a revisão independente, 21/11/2026)

	/** O raio da fogueira acesa para ela: o mesmo do caminho (de 4 a 6 blocos, pela semente: {@code CustosDoCaminho.raioDaFogueira}). */
	public int raioDaFogueira() {
		return CustosDoCaminho.raioDaFogueira(this.c.getSemente());
	}

	/** As fogueiras acesas perto dela e do alvo (a lista da navegação, refeita a cada 10 tiques; vazia se a navegação não é a nossa). */
	private List<BlockPos> fogueiras() {
		FontesDeCalor fontes = NavegacaoDaCriatura.fontes(this.c);
		return fontes == null ? List.of() : fontes.fogueiras();
	}

	/** O ponto está no raio de uma fogueira acesa? A conta do caminho (a célula do ponto e a da fogueira, {@code dentroDoRaio}). */
	public boolean noRaioDaFogueira(Vec3 ponto) {
		BlockPos p = BlockPos.containing(ponto);
		int raio = this.raioDaFogueira();
		for (BlockPos f : this.fogueiras()) {
			if (CustosDoCaminho.dentroDoRaio(p.getX(), p.getY(), p.getZ(), f.getX(), f.getY(), f.getZ(), raio)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A FOGUEIRA SEGURA O ALVO: ele está no raio de uma fogueira acesa, ou a reta dela até ele passa pelo raio. Então nada de aviso nem de
	 * bote: o raio de 4 a 6 blocos fecha os nós do caminho, mas o bote vai pelo controle do corpo, sem caminho, e entrava no raio (a
	 * revisão independente, 21/11/2026; o plano: "a fogueira acesa e alimentada afasta num raio de 4 a 6 blocos enquanto queima").
	 */
	public boolean fogueiraSegura(LivingEntity alvo) {
		int raio = this.raioDaFogueira();
		List<BlockPos> lista = this.fogueiras();
		if (lista.isEmpty()) {
			return false;
		}
		BlockPos dele = alvo.blockPosition();
		Vec3 de = this.c.position();
		Vec3 ate = alvo.position();
		for (BlockPos f : lista) {
			if (CustosDoCaminho.dentroDoRaio(dele.getX(), dele.getY(), dele.getZ(), f.getX(), f.getY(), f.getZ(), raio)) {
				return true;
			}
			if (distanciaAoSegmentoSq(new Vec3(f.getX() + 0.5, f.getY(), f.getZ() + 0.5), de, ate) <= (double) raio * raio) {
				return true;
			}
		}
		return false;
	}

	/** O quadrado da distância do ponto ao segmento de {@code a} a {@code b}. */
	public static double distanciaAoSegmentoSq(Vec3 p, Vec3 a, Vec3 b) {
		Vec3 ab = b.subtract(a);
		double l2 = ab.lengthSqr();
		double t = l2 < 1.0E-9 ? 0.0 : Math.max(0.0, Math.min(1.0, p.subtract(a).dot(ab) / l2));
		return p.distanceToSqr(a.add(ab.scale(t)));
	}

	/** O ponto, ou, se ele cai no raio de uma fogueira acesa, o mesmo rumo a partir dela até 1,5 bloco além do raio (o flanco por fora). */
	public Vec3 foraDoRaio(Vec3 ponto) {
		int raio = this.raioDaFogueira();
		Vec3 p = ponto;
		for (BlockPos f : this.fogueiras()) {
			BlockPos b = BlockPos.containing(p);
			if (!CustosDoCaminho.dentroDoRaio(b.getX(), b.getY(), b.getZ(), f.getX(), f.getY(), f.getZ(), raio)) {
				continue;
			}
			Vec3 meio = new Vec3(f.getX() + 0.5, p.y, f.getZ() + 0.5);
			Vec3 rumo = p.subtract(meio);
			if (rumo.lengthSqr() < 1.0E-6) {
				rumo = this.c.position().subtract(meio).multiply(1.0, 0.0, 1.0);
			}
			if (rumo.lengthSqr() < 1.0E-6) {
				rumo = new Vec3(1.0, 0.0, 0.0);
			}
			p = meio.add(rumo.normalize().scale(raio + 1.5));
		}
		return p;
	}

	/** As metas da caça podem movê-la? Não quando o diretor a encena (o vulto, a revelação: a V5 a move sozinha). */
	public boolean livre() {
		return !ContextoDaNoite.encenada(this.c);
	}

	/**
	 * O alvo para a volta: o de agora, se vivo; senão o último, se é jogador válido a até 64 blocos; null se nenhum. Quem está na graça
	 * ({@code DiretorDaNoite.emGraca}) não volta a ser alvo, nem o de agora nem o último (a reverificação, 21/11/2026, N11 e N24).
	 */
	@Nullable
	public LivingEntity alvoParaAVolta() {
		LivingEntity alvo = this.c.getTarget();
		if (alvo != null && alvo.isAlive() && alvo.level() == this.c.level() && !(alvo instanceof Player p && this.naGraca(p))) {
			return alvo;
		}
		if (this.ultimoAlvo != null) {
			Player p = this.c.level().getPlayerByUUID(this.ultimoAlvo);
			if (this.retomavel(p)) {
				return p;
			}
		}
		return null;
	}

	/** O último alvo serve para a volta: jogador válido, fora da graça e a até {@link #RETOMA_ATE} blocos. */
	private boolean retomavel(@Nullable Player p) {
		return p != null && Percepcao.alvoValido(p) && !this.naGraca(p) && p.distanceTo(this.c) <= RETOMA_ATE;
	}

	/** O jogador está na graça (uma criatura o pegou nesta noite: a V5, {@code DiretorDaNoite.emGraca})? */
	private boolean naGraca(Player p) {
		return this.c.level() instanceof ServerLevel s && DiretorDaNoite.emGraca(s, p.getUUID());
	}

	/** O tempo que falta de imunidade da classe (0: nenhuma). Para o {@code /dd} e os testes. */
	public int imuneAinda(Classe classe) {
		long t = this.c.level().getGameTime();
		return (int) Math.max(0, (classe == Classe.FOGO ? this.imuneFogoAte : this.imuneDanoAte) - t);
	}
}
