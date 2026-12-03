package com.devilsden.terra;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

/**
 * A NOITE DOS MOBS DO NETHER (o Topo do Nether, etapa 4, 02/12/2026; a especificação em
 * docs/design/estudos/topo-do-nether/04-etapa4-especificacao.md, seções 2 e 3.1, com o quadro das decisões e as correções dos críticos). O
 * que é comum aos mods: a JANELA pelo relógio (a conta pura), os ESTADOS de cada mob marcado e os abrigos reservados.
 * <p>
 * A janela segue a {@code JanelaDaNoite} das criaturas (que o terra não enxerga; o {@code AsDuasNoitesTest} do criaturas prova que as duas não
 * se separam): o relógio é o {@code dayTime} módulo 24.000, nunca o {@code isNight()}. A fuga de cada mob começa em
 * {@link #PANICO_INICIO} + a rampa dele (o hash do UUID, de 0 a 299) e acaba em {@link #SAIDA_INICIO} + a saída dele (de 0 a 539: a correção
 * dos críticos, cabe antes de 24.000). Fora disso, por qualquer caminho (o sono, o {@code /time set}), a noite dele acabou.
 * <p>
 * Os estados moram só na memória (um {@code WeakHashMap}); o condutor (o {@code FugaDoNether} das Ruínas) os move, solta a reserva no
 * {@code ENTITY_UNLOAD} ({@link #esquecer}) e limpa tudo no {@code SERVER_STOPPED} ({@link #limpar}).
 */
public final class NoiteDoNether {
	public static final int DIA = 24_000;
	/** O começo do pânico: o começo do crepúsculo da etapa 1 (PROPOSTA; 30 s antes da revelação dos pesadelos, 12.600). */
	public static final int PANICO_INICIO = 12_000;
	/** A rampa do começo: cada mob em PANICO_INICIO + floorMod(hash, 300) (PROPOSTA). */
	public static final int PANICO_RAMPA = 300;
	/** O fim da noite das criaturas (= {@code JanelaDaNoite.FIM}). */
	public static final int FIM = 23_459;
	/** A saída: de 23.460 em diante, cada um em SAIDA_INICIO + floorMod(hash, 540) (PROPOSTA; 23.460 + 539 = 23.999). */
	public static final int SAIDA_INICIO = FIM + 1;
	public static final int SAIDA_RAMPA = DIA - SAIDA_INICIO;
	/** O acuado: o jogador a até tanto do mob abrigado é alvo (PROPOSTA). */
	public static final double ACUADO = 6.0;
	/**
	 * A janela do revide (a revisão de 03/12/2026): o jogador que feriu o mob segue alvo por tanto, contado do golpe. São os 200 tiques que o
	 * {@code HoglinAi.wasHurtBy} (l. 218) dá ao {@code ATTACK_TARGET}; o {@code getLastHurtByMob} do jogo some em 100 (o {@code LivingEntity},
	 * l. 432-433) e o hoglin não tem o {@code ANGRY_AT}.
	 */
	public static final int REVIDE = 200;
	/** Os pés a até tanto do lugar: abrigado (pela POSIÇÃO, a correção dos críticos). */
	public static final double CHEGOU = 1.5;

	/** O relógio forçado dos GameTests (o mod dev; null: o relógio do mundo). */
	@Nullable
	public static volatile Long relogioDosTestes;

	/** Os estados de um mob marcado (a tabela 3.1). */
	public enum Estado {
		DIA, BUSCANDO, FUGINDO, ABRIGADO, SEM_ABRIGO, SAINDO, SUBINDO;

		/** Um estado da fuga (não o dia nem a saída): o filtro da luta vale. */
		public boolean daFuga() {
			return this != DIA && this != SAINDO;
		}
	}

	/** O que o condutor guarda de cada mob (só na memória). */
	public static final class Info {
		public Estado estado = Estado.DIA;
		/** O lugar (os pés) reservado, ou null. */
		@Nullable
		public BlockPos abrigo;
		/** O destino de agora (o abrigo, o povoado, o céu aberto), ou null. */
		@Nullable
		public BlockPos destino;
		public double velocidade = 1.0;
		/** A velocidade do destino de agora (a meta do wither a lê). */
		public double velocidadeAgora = 1.0;
		/** A luz do céu e a de bloco do abrigo (o {@code /dd nether noite estado}). */
		public int ceuDoAbrigo = -1;
		public int blocoDoAbrigo = -1;
		/** O progresso da corrida (o preso no caminho: a 3ª rodada do pânico, 03/12/2026). */
		public double ultimoX;
		public double ultimoZ;
		public long progressoEm;
		/** O último golpe do pesadelo já visto (o wither e o ghast, pelo {@code getLastHurtByMobTimestamp}). */
		public int golpeVisto = Integer.MIN_VALUE;
		/** O último jogador que feriu o mob e até que tique (o jogo) o revide vale (a {@link NoiteDoNether#REVIDE}). */
		@Nullable
		public UUID revideDe;
		public long revideAte = Long.MIN_VALUE;
		/**
		 * A geração das buscas (a revisão de 03/12/2026): sobe a cada busca largada no meio (o golpe do pesadelo, a recusa, a saída); a busca da
		 * fila com outra geração se descarta (nunca duas do mesmo mob concluindo).
		 */
		public int geracao;
		/** O preso que troca de lugar sem sair do bloco (a revisão de 03/12/2026): quantas vezes e onde. */
		public int presoTrocas;
		public double presoX;
		public double presoZ;
		public long desde;
		public long buscandoDesde;
		public long abrigouEm = -1;
		/** O tique em que o pânico desta noite começou (para o tempo até abrigar). */
		public long panicoEm = -1;
		public int buscasSemLugar;
		public boolean emBusca;
		public long proximaBusca;
		/** O número da noite (o dia do relógio) em que o som já tocou. */
		public long somNaNoite = Long.MIN_VALUE;
		/** O HUNTED_RECENTLY foi posto pela noite (sai na saída). */
		public boolean cacaPresa;
		/** De quem ele foge agora (o pesadelo que o feriu), ou null. */
		@Nullable
		public UUID longeDe;
		/** Os lugares recusados nesta noite (o caminho que não chegou). */
		public final List<BlockPos> recusados = new ArrayList<>();

		public void soltar() {
			this.abrigo = null;
			this.destino = null;
			this.ceuDoAbrigo = -1;
			this.blocoDoAbrigo = -1;
		}
	}

	private static final Map<Mob, Info> INFOS = new WeakHashMap<>();
	/** As contagens da noite (o {@code /dd nether noite estado}). */
	public static int presasEscolhidas;
	public static int mortosPorPesadelo;
	public static int mortosAbrigados;

	private NoiteDoNether() {
	}

	// ---------------------------------------------------------------- a janela (a conta pura)

	public static int relogio(long dayTime) {
		return (int) Math.floorMod(dayTime, (long) DIA);
	}

	/** O número da noite (o dia do relógio). */
	public static long numero(long dayTime) {
		return Math.floorDiv(dayTime, (long) DIA);
	}

	/** A janela da noite dos mobs do Nether: o relógio em [12.000, 23.459]. O diretor não põe nela. */
	public static boolean noite(long dayTime) {
		int r = relogio(dayTime);
		return r >= PANICO_INICIO && r <= FIM;
	}

	public static int rampa(int hash) {
		return Math.floorMod(hash, PANICO_RAMPA);
	}

	public static int saida(int hash) {
		return Math.floorMod(hash, SAIDA_RAMPA);
	}

	/** O mob deste hash está em pânico neste relógio? A rampa dele já passou e a saída dele ainda não. */
	public static boolean emPanico(int hash, long dayTime) {
		int r = relogio(dayTime);
		return r >= PANICO_INICIO + rampa(hash) && r < SAIDA_INICIO + saida(hash);
	}

	/**
	 * A passagem pelo relógio (a máquina pura, a tabela 3.1): fora do pânico, todo estado da fuga vira SAINDO (a correção: por qualquer
	 * caminho); no pânico, o DIA e o SAINDO viram BUSCANDO (o ghast: SUBINDO). Os outros passos (achou, chegou, falhou) são do condutor.
	 */
	public static Estado pelaHora(Estado atual, boolean panico, boolean ghast) {
		if (!panico) {
			return atual.daFuga() ? Estado.SAINDO : atual;
		}
		if (atual == Estado.DIA || atual == Estado.SAINDO) {
			return ghast ? Estado.SUBINDO : Estado.BUSCANDO;
		}
		return atual;
	}

	/** O relógio que vale neste mundo: o do tipo do ermo; o forçado dos GameTests; senão o meio-dia (nada da noite age). */
	public static long relogioDe(Level level) {
		Long t = relogioDosTestes;
		if (t != null) {
			return t;
		}
		return DevilsDenTerra.ehTipoDoErmo(level) ? level.getDayTime() : 6_000L;
	}

	// ---------------------------------------------------------------- os estados

	public static Info info(Mob mob) {
		return INFOS.computeIfAbsent(mob, m -> new Info());
	}

	@Nullable
	public static Info infoSeHouver(Mob mob) {
		return INFOS.get(mob);
	}

	public static Estado estado(Mob mob) {
		Info i = INFOS.get(mob);
		return i == null ? Estado.DIA : i.estado;
	}

	/** O mob em fuga (um estado da fuga)? */
	public static boolean emPanico(Mob mob) {
		return estado(mob).daFuga();
	}

	/** O mob está abrigado pela POSIÇÃO: o estado, o lugar, e os pés a até 1,5 dele (a correção dos críticos). */
	public static boolean abrigado(Mob mob) {
		Info i = INFOS.get(mob);
		return i != null && i.estado == Estado.ABRIGADO && i.abrigo != null && pertoDoLugar(mob, i.abrigo);
	}

	public static boolean pertoDoLugar(Mob mob, BlockPos lugar) {
		double dx = mob.getX() - (lugar.getX() + 0.5);
		double dz = mob.getZ() - (lugar.getZ() + 0.5);
		double dy = mob.getY() - lugar.getY();
		return dx * dx + dz * dz <= CHEGOU * CHEGOU && Math.abs(dy) <= 1.0;
	}

	/** Solta a reserva e esquece o mob (o ENTITY_UNLOAD: a morte, o descarte, o chunk descarregado). */
	public static void esquecer(Mob mob) {
		INFOS.remove(mob);
	}

	/** O SERVER_STOPPED: nada atravessa de um save para outro. */
	public static void limpar() {
		INFOS.clear();
		presasEscolhidas = 0;
		mortosPorPesadelo = 0;
		mortosAbrigados = 0;
	}

	/** Os mobs com estado guardado (a cópia). */
	public static List<Mob> comEstado() {
		return new ArrayList<>(INFOS.keySet());
	}

	/** Há um abrigo reservado (de um dono vivo e carregado, neste mundo) a menos de {@code raio} de {@code p}, fora o do {@code exceto}? */
	public static boolean abrigoOcupadoPerto(ServerLevel level, BlockPos p, double raio, @Nullable Mob exceto) {
		double r2 = raio * raio;
		for (Map.Entry<Mob, Info> e : INFOS.entrySet()) {
			Mob m = e.getKey();
			BlockPos a = e.getValue().abrigo;
			if (a == null || m == exceto || m.isRemoved() || m.level() != level) {
				continue;
			}
			if (a.distSqr(p) < r2) {
				return true;
			}
		}
		return false;
	}

	public static boolean abrigoOcupadoPerto(ServerLevel level, BlockPos p, double raio) {
		return abrigoOcupadoPerto(level, p, raio, null);
	}

	// ---------------------------------------------------------------- a luta (as injeções e o condutor)

	/**
	 * O alvo é permitido à noite (a seção 3.2, com a correção "sempre hostil")? Fora da fuga, tudo. Na fuga, só o JOGADOR: o do revide (o
	 * {@code ANGRY_AT} do piglin, o último que o feriu, e a janela própria de {@link #REVIDE} tiques) e, no estado ABRIGADO, o que está a até
	 * {@link #ACUADO} do LUGAR reservado (a revisão de 03/12/2026: a conta é do jogador ao abrigo, não ao mob; o mob que saiu atrás dele larga o
	 * alvo quando o jogador se afasta do abrigo, e o condutor o puxa de volta; o jogador cruzado na rua longe do abrigo não é alvo). O nemesis,
	 * o hoglin da caça e o jogador novo, não.
	 */
	public static boolean alvoPermitido(Mob mob, @Nullable LivingEntity alvo) {
		if (alvo == null || !mob.getTags().contains(RegrasDoNether.MARCA)) {
			return true;
		}
		Estado e = estado(mob);
		if (!e.daFuga()) {
			return true;
		}
		if (!(alvo instanceof Player)) {
			return false;
		}
		if (alvo == mob.getLastHurtByMob()) {
			return true;
		}
		Info i = INFOS.get(mob);
		if (i != null && i.revideDe != null && i.revideDe.equals(alvo.getUUID()) && mob.level().getGameTime() <= i.revideAte) {
			return true;
		}
		// o getMemoryInternal: null no mob sem a memória registrada (o wither e o ghast; o getMemory lançaria)
		java.util.Optional<UUID> raiva = mob.getBrain().getMemoryInternal(MemoryModuleType.ANGRY_AT);
		if (raiva != null && raiva.isPresent() && raiva.get().equals(alvo.getUUID())) {
			return true;
		}
		return e == Estado.ABRIGADO && i != null && i.abrigo != null
				&& alvo.distanceToSqr(i.abrigo.getX() + 0.5, i.abrigo.getY(), i.abrigo.getZ() + 0.5) <= ACUADO * ACUADO;
	}

	/** Um jogador feriu o mob marcado (o {@code wasHurtBy} do cérebro; o condutor para o wither e o ghast): o revide vale por {@link #REVIDE}. */
	public static void feridoPorJogador(Mob mob, Player jogador) {
		Info i = INFOS.get(mob);
		if (i == null || !i.estado.daFuga()) {
			return;
		}
		i.revideDe = jogador.getUUID();
		i.revideAte = mob.level().getGameTime() + REVIDE;
	}

	/** Um pesadelo feriu o mob (a injeção do {@code wasHurtBy}): ele busca de novo, longe do pesadelo. */
	public static void feridoPorPesadelo(Mob mob, LivingEntity pesadelo) {
		Info i = info(mob);
		i.longeDe = pesadelo.getUUID();
		if (i.estado == Estado.ABRIGADO || i.estado == Estado.FUGINDO || i.estado == Estado.SEM_ABRIGO) {
			i.estado = Estado.BUSCANDO;
			i.recusados.add(i.abrigo == null ? mob.blockPosition() : i.abrigo);
			i.soltar();
			// a revisão de 03/12/2026: a busca que estava na fila (o SEM_ABRIGO e o BUSCANDO a pedem) fica velha pela geração; a nova não
			// convive com ela
			i.geracao++;
			i.emBusca = false;
		}
	}
}
