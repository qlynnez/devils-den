package com.devilsden.criaturas.noite;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.LongSupplier;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Marcas;
import com.devilsden.criaturas.noite.MenteDaNoite.Vaga;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;

import org.jetbrains.annotations.Nullable;

/**
 * O ESTADO DA NOITE, salvo com o mundo ({@code data/devilsden_noite.dat}; o molde do {@code EstadoDoClima} da Atmosfera). O esqueleto é da V0
 * (a criatura da noite de cada jogador); a V5 (pacote 1, 20/11/2026; a família V-d) o completou. As criaturas NUNCA vão para o disco (o
 * {@code disableSaving()}): o que dura entre um carregar e outro mora aqui.
 * <ul>
 * <li><b>O registro de cada vaga</b> (salvo; o {@link Registro} da V0), por jogador e por {@link Vaga} (a PRINCIPAL é a da V0, no mesmo
 * formato do NBT): a noite, a semente, as marcas, a volta mudada, o último alvo, o atordoado e as vezes. A mesma noite, a mesma semente: o
 * diretor a recria se o jogador volta de noite. Noite nova, semente nova (escolhida pela memória e pelo contexto).</li>
 * <li><b>O jogador</b> (salvo; o {@link Jogador} da V5): o degrau da escalada, as noites contadas e as abertas (a noite do calendário), a
 * sequência e o recorde, o kit, a vez da noite pesada, a âncora da atração por ficar, a memória das assinaturas vistas e a conta da noite
 * aberta (a presença, o Pacífico, o salto do relógio, o pego, a morte, a caçada sem luz, a revelação e o ensino já feitos).</li>
 * <li><b>As ativas e as encenadas</b> (NÃO salvas): o jogador → a vaga → a criatura viva; o vulto e a revelação no palco. Ao carregar o
 * mundo, zeram (as criaturas não voltaram do disco).</li>
 * </ul>
 */
public class EstadoDaNoite extends SavedData {
	static final String NOME = "devilsden_noite";

	/** O que se guarda de cada criatura da noite (a V0). */
	public static final class Registro {
		public long noite;
		public long semente;
		public byte marcas;
		public CompoundTag volta = Marcas.voltaVazia();
		@Nullable
		public BlockPos ultimoAlvo;
		/** Os tiques de atordoado que faltavam quando ela saiu do mundo (0: não estava). */
		public int atordoado;
		/** Quantas vezes ela foi posta nesta noite (a 1ª e as recriadas). */
		public int vezes;
		/**
		 * Os tiques que faltavam da SUMIDA da V4 (o enterrar e voltar) quando ela saiu do mundo (0: não estava): o chunk que descarrega com ela
		 * sumida perde o tempo, e o diretor a recria com o resto (o integrador, 20/11/2026 ~04:32).
		 */
		public int sumida;
	}

	/** O que se guarda de cada jogador (a V5). */
	public static final class Jogador {
		/** O degrau da escalada (começa em 1: a N1 encenada). */
		public int degrau = 1;
		public int noitesContadas;
		/**
		 * As noites ABERTAS (ele no mundo em algum segundo das 11.700 às 23.459): a noite do calendário dele, a 1ª é a 1
		 * ({@link #noiteDoCalendario}). A silenciosa (a Q26 no padrão: "nunca nas 2 primeiras noites") se filtra por ela, não pelo degrau, que o
		 * Difícil e a atração adiantam (a revisão independente, 21/11/2026). Os mundos de antes dela começam nas noites contadas.
		 */
		public int noitesAbertas;
		/** As noites sobrevividas seguidas (a do título; a morte zera) e o recorde. */
		public int sequencia;
		public int recorde;
		public boolean kit;
		/** A vez da próxima noite pesada (em noites contadas; −1: ainda não marcada) e a da última. */
		public int proximaPesada = -1;
		public int ultimaPesada = -1000;
		@Nullable
		public BlockPos ancora;
		public int ficou;
		/** As assinaturas que ele viu (a memória da V2: nunca uma vista de novo). */
		public Assinaturas.Memoria memoria = new Assinaturas.Memoria();
		/** A conta da noite aberta: o dia dela (Long.MIN_VALUE: nenhuma), a presença em tiques, o Pacífico, o salto, o pego, fechada. */
		public long diaDaConta = Long.MIN_VALUE;
		public int presenca;
		public boolean pacifico;
		public boolean salto;
		public boolean pego;
		/** Ele morreu nesta noite, por qualquer causa (a noite não é sobrevivida; a graça é só a do {@link #pego}). */
		public boolean morreu;
		public boolean fechada = true;
		public boolean pesadaHoje;
		public int degrauDaNoite = 1;
		public int tiquesDeCacada;
		public boolean luzNaCacada;
		/**
		 * A revelação e o ensino da noite aberta já feitos (o ensino conta desde que ela nasceu): a mente refeita depois de recarregar o mundo
		 * não os repete ({@code MenteDaNoite.retomar}; a revisão independente, 21/11/2026).
		 */
		public boolean revelacaoFeita;
		public boolean ensinoFeito;
		final EnumMap<Vaga, Registro> vagas = new EnumMap<>(Vaga.class);

		@Nullable
		public Registro vaga(Vaga v) {
			return this.vagas.get(v);
		}

		/**
		 * A noite que abre (o anoitecer): mais uma noite do calendário, a atração por ficar (perto da âncora da noite de antes) e o degrau da
		 * noite. O {@code DiretorDaNoite.abrirNoite} a chama; o resto da conta (a âncora, a noite pesada) é dele.
		 */
		public void abrirNoite(boolean perto, int dificuldade) {
			this.noitesAbertas++;
			this.ficou = Escalada.ficou(this.ficou, perto);
			this.degrauDaNoite = Escalada.degrauDaNoite(this.degrau, dificuldade, this.ficou);
		}

		/** A noite do calendário do jogador (a 1ª é a 1): a que vai à escolha da V2 no filtro da silenciosa. */
		public int noiteDoCalendario() {
			return Math.max(1, this.noitesAbertas);
		}
	}

	private final Map<UUID, Jogador> jogadores = new HashMap<>();
	private final Map<UUID, EnumMap<Vaga, UUID>> ativas = new HashMap<>();
	private final Set<UUID> encenadas = new HashSet<>();

	public static EstadoDaNoite de(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(EstadoDaNoite::carregar, EstadoDaNoite::new, NOME);
	}

	private static EstadoDaNoite carregar(CompoundTag dados) {
		EstadoDaNoite estado = new EstadoDaNoite();
		ListTag lista = dados.getList("jogadores", Tag.TAG_COMPOUND);
		for (int i = 0; i < lista.size(); i++) {
			CompoundTag t = lista.getCompound(i);
			if (!t.hasUUID("jogador")) {
				continue;
			}
			Jogador j = new Jogador();
			if (t.contains("semente")) {
				j.vagas.put(Vaga.PRINCIPAL, lerRegistro(t));
			}
			ListTag vagas = t.getList("vagas", Tag.TAG_COMPOUND);
			for (int k = 0; k < vagas.size(); k++) {
				CompoundTag v = vagas.getCompound(k);
				for (Vaga vaga : Vaga.values()) {
					if (vaga.name().equals(v.getString("vaga"))) {
						j.vagas.put(vaga, lerRegistro(v));
					}
				}
			}
			if (t.contains("v5", Tag.TAG_COMPOUND)) {
				CompoundTag x = t.getCompound("v5");
				j.degrau = Math.max(1, x.getInt("degrau"));
				j.noitesContadas = x.getInt("noites_contadas");
				j.noitesAbertas = x.contains("noites_abertas") ? x.getInt("noites_abertas") : j.noitesContadas;
				j.sequencia = x.getInt("sequencia");
				j.recorde = x.getInt("recorde");
				j.kit = x.getBoolean("kit");
				j.proximaPesada = x.getInt("proxima_pesada");
				j.ultimaPesada = x.getInt("ultima_pesada");
				j.ancora = x.contains("ancora", Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(x.getCompound("ancora")) : null;
				j.ficou = x.getInt("ficou");
				j.memoria = Assinaturas.Memoria.deLongs(x.getLongArray("memoria"));
				j.diaDaConta = x.contains("dia_da_conta") ? x.getLong("dia_da_conta") : Long.MIN_VALUE;
				j.presenca = x.getInt("presenca");
				j.pacifico = x.getBoolean("pacifico");
				j.salto = x.getBoolean("salto");
				j.pego = x.getBoolean("pego");
				j.morreu = x.getBoolean("morreu");
				j.fechada = !x.contains("fechada") || x.getBoolean("fechada");
				j.pesadaHoje = x.getBoolean("pesada_hoje");
				j.degrauDaNoite = Math.max(1, x.getInt("degrau_da_noite"));
				j.tiquesDeCacada = x.getInt("tiques_de_cacada");
				j.luzNaCacada = x.getBoolean("luz_na_cacada");
				j.revelacaoFeita = x.getBoolean("revelacao_feita");
				j.ensinoFeito = x.getBoolean("ensino_feito");
			}
			estado.jogadores.put(t.getUUID("jogador"), j);
		}
		return estado;
	}

	private static Registro lerRegistro(CompoundTag t) {
		Registro r = new Registro();
		r.noite = t.getLong("noite");
		r.semente = t.getLong("semente");
		r.marcas = t.getByte("marcas");
		r.volta = t.contains("volta", Tag.TAG_COMPOUND) ? t.getCompound("volta") : Marcas.voltaVazia();
		r.ultimoAlvo = t.contains("ultimo_alvo", Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(t.getCompound("ultimo_alvo")) : null;
		r.atordoado = t.getInt("atordoado");
		r.vezes = t.getInt("vezes");
		r.sumida = t.getInt("sumida");
		return r;
	}

	private static void gravarRegistro(CompoundTag t, Registro r) {
		t.putLong("noite", r.noite);
		t.putLong("semente", r.semente);
		t.putByte("marcas", r.marcas);
		t.put("volta", r.volta.copy());
		if (r.ultimoAlvo != null) {
			t.put("ultimo_alvo", NbtUtils.writeBlockPos(r.ultimoAlvo));
		}
		t.putInt("atordoado", r.atordoado);
		t.putInt("vezes", r.vezes);
		if (r.sumida > 0) {
			t.putInt("sumida", r.sumida);
		}
	}

	@Override
	public CompoundTag save(CompoundTag dados) {
		ListTag lista = new ListTag();
		for (Map.Entry<UUID, Jogador> e : this.jogadores.entrySet()) {
			Jogador j = e.getValue();
			CompoundTag t = new CompoundTag();
			t.putUUID("jogador", e.getKey());
			Registro principal = j.vagas.get(Vaga.PRINCIPAL);
			if (principal != null) {
				// a principal no formato da V0 (o mesmo NBT de antes)
				gravarRegistro(t, principal);
			}
			ListTag vagas = new ListTag();
			for (Map.Entry<Vaga, Registro> v : j.vagas.entrySet()) {
				if (v.getKey() == Vaga.PRINCIPAL) {
					continue;
				}
				CompoundTag x = new CompoundTag();
				x.putString("vaga", v.getKey().name());
				gravarRegistro(x, v.getValue());
				vagas.add(x);
			}
			if (!vagas.isEmpty()) {
				t.put("vagas", vagas);
			}
			CompoundTag x = new CompoundTag();
			x.putInt("degrau", j.degrau);
			x.putInt("noites_contadas", j.noitesContadas);
			x.putInt("noites_abertas", j.noitesAbertas);
			x.putInt("sequencia", j.sequencia);
			x.putInt("recorde", j.recorde);
			x.putBoolean("kit", j.kit);
			x.putInt("proxima_pesada", j.proximaPesada);
			x.putInt("ultima_pesada", j.ultimaPesada);
			if (j.ancora != null) {
				x.put("ancora", NbtUtils.writeBlockPos(j.ancora));
			}
			x.putInt("ficou", j.ficou);
			x.putLongArray("memoria", j.memoria.paraLongs());
			if (j.diaDaConta != Long.MIN_VALUE) {
				x.putLong("dia_da_conta", j.diaDaConta);
			}
			x.putInt("presenca", j.presenca);
			x.putBoolean("pacifico", j.pacifico);
			x.putBoolean("salto", j.salto);
			x.putBoolean("pego", j.pego);
			x.putBoolean("morreu", j.morreu);
			x.putBoolean("fechada", j.fechada);
			x.putBoolean("pesada_hoje", j.pesadaHoje);
			x.putInt("degrau_da_noite", j.degrauDaNoite);
			x.putInt("tiques_de_cacada", j.tiquesDeCacada);
			x.putBoolean("luz_na_cacada", j.luzNaCacada);
			x.putBoolean("revelacao_feita", j.revelacaoFeita);
			x.putBoolean("ensino_feito", j.ensinoFeito);
			t.put("v5", x);
			lista.add(t);
		}
		dados.put("jogadores", lista);
		return dados;
	}

	// ---------------------------------------------------------------- o jogador (a V5)

	/** O jogador (cria se não há). */
	public Jogador jogador(UUID jogador) {
		return this.jogadores.computeIfAbsent(jogador, u -> new Jogador());
	}

	@Nullable
	public Jogador jogadorSe(UUID jogador) {
		return this.jogadores.get(jogador);
	}

	/** Os jogadores com conta (o {@code /dd criatura diretor}, o fechamento das noites). */
	public Map<UUID, Jogador> jogadores() {
		return this.jogadores;
	}

	// ---------------------------------------------------------------- os registros (a API da V0, a principal)

	/** O registro do jogador nesta noite (a vaga principal): o da mesma noite fica; noite nova, um registro novo com a semente nova. */
	public Registro registroDaNoite(UUID jogador, long noite, LongSupplier sementeNova) {
		return this.registroDaVaga(jogador, Vaga.PRINCIPAL, noite, sementeNova);
	}

	/** O registro de uma vaga nesta noite: o da mesma noite fica; noite nova, a semente nova. */
	public Registro registroDaVaga(UUID jogador, Vaga vaga, long noite, LongSupplier sementeNova) {
		Jogador j = this.jogador(jogador);
		Registro r = j.vagas.get(vaga);
		if (r == null || r.noite != noite) {
			r = new Registro();
			r.noite = noite;
			r.semente = sementeNova.getAsLong();
			j.vagas.put(vaga, r);
			this.setDirty();
		}
		return r;
	}

	/**
	 * O relógio VOLTOU (o {@code /time set} do 1.20.1 é absoluto: o day, o noon, o night e o midnight levam ao dia 0) para a noite
	 * {@code noite}: a conta de cada jogador dessa noite em diante se esquece (a noite que vem abre de novo e conta), e a semente de cada vaga
	 * também (a criatura que volta passa de novo pela escolha da V2, com a memória: nunca a mesma já vista). O diretor fecha antes as contas
	 * abertas (sem contar). A revisão independente, 21/11/2026.
	 * <p>
	 * A conta ABERTA da mesma noite, com o relógio ainda dentro dela ({@code dentroDaNoite}: o /time set night às 18.000 da noite aberta),
	 * FICA ({@link #mantemNaVolta}): a noite segue, marcada pelo salto (não conta), com as noites abertas, a atração, a graça e as sementes de
	 * antes (a reverificação, 21/11/2026, N8 e N18: fechar e reabrir somava +1 às noites abertas e à atração, apagava a graça e trocava a
	 * semente). Devolve os jogadores esquecidos (o diretor solta as mentes e as buscas deles).
	 */
	public Set<UUID> voltouORelogio(long noite, boolean dentroDaNoite) {
		Set<UUID> esquecidos = new HashSet<>();
		for (Map.Entry<UUID, Jogador> e : this.jogadores.entrySet()) {
			Jogador j = e.getValue();
			if (mantemNaVolta(j, noite, dentroDaNoite)) {
				j.salto = true;
				continue;
			}
			boolean esqueceu = false;
			if (j.diaDaConta != Long.MIN_VALUE && j.diaDaConta >= noite) {
				j.diaDaConta = Long.MIN_VALUE;
				j.fechada = true;
				esqueceu = true;
			}
			for (Registro r : j.vagas.values()) {
				if (r.noite >= noite) {
					r.noite = Long.MIN_VALUE;
					esqueceu = true;
				}
			}
			if (esqueceu) {
				esquecidos.add(e.getKey());
			}
		}
		this.setDirty();
		return esquecidos;
	}

	/** O relógio voltou para fora de qualquer noite aberta (o {@link #voltouORelogio(long, boolean)} sem a conta que fica). */
	public Set<UUID> voltouORelogio(long noite) {
		return this.voltouORelogio(noite, false);
	}

	/** A volta do relógio mantém a conta? Só a conta ABERTA da mesma noite, com o relógio ainda dentro dela. */
	public static boolean mantemNaVolta(Jogador j, long noite, boolean dentroDaNoite) {
		return dentroDaNoite && !j.fechada && j.diaDaConta == noite;
	}

	/** O registro da vaga principal (a V0). */
	@Nullable
	public Registro registro(UUID jogador) {
		Jogador j = this.jogadores.get(jogador);
		return j == null ? null : j.vagas.get(Vaga.PRINCIPAL);
	}

	// ---------------------------------------------------------------- as ativas

	/** A vaga principal tem criatura viva (a V0)? */
	public boolean temAtiva(UUID jogador) {
		return this.temAtiva(jogador, Vaga.PRINCIPAL);
	}

	public boolean temAtiva(UUID jogador, Vaga vaga) {
		EnumMap<Vaga, UUID> m = this.ativas.get(jogador);
		return m != null && m.containsKey(vaga);
	}

	/** A criatura viva da vaga principal (a V0). */
	public void ativar(UUID jogador, UUID criatura) {
		this.ativar(jogador, Vaga.PRINCIPAL, criatura);
	}

	public void ativar(UUID jogador, Vaga vaga, UUID criatura) {
		this.ativas.computeIfAbsent(jogador, u -> new EnumMap<>(Vaga.class)).put(vaga, criatura);
		Jogador j = this.jogadores.get(jogador);
		Registro r = j == null ? null : j.vagas.get(vaga);
		if (r != null) {
			r.vezes++;
			this.setDirty();
		}
	}

	/** O jogador → a criatura viva da vaga principal (só leitura; a V0). */
	public Map<UUID, UUID> ativas() {
		Map<UUID, UUID> m = new HashMap<>();
		for (Map.Entry<UUID, EnumMap<Vaga, UUID>> e : this.ativas.entrySet()) {
			UUID p = e.getValue().get(Vaga.PRINCIPAL);
			if (p != null) {
				m.put(e.getKey(), p);
			}
		}
		return m;
	}

	/** Todas as criaturas vivas das vagas de todos (o recolher, o enterrar). */
	public List<UUID> todasAsAtivas() {
		List<UUID> l = new ArrayList<>();
		for (EnumMap<Vaga, UUID> m : this.ativas.values()) {
			l.addAll(m.values());
		}
		return l;
	}

	/** A criatura ativa da vaga principal, se ainda está no mundo (a V0). */
	@Nullable
	public CriaturaDoVirus ativa(ServerLevel level, UUID jogador) {
		return this.ativa(level, jogador, Vaga.PRINCIPAL);
	}

	@Nullable
	public CriaturaDoVirus ativa(ServerLevel level, UUID jogador, Vaga vaga) {
		EnumMap<Vaga, UUID> m = this.ativas.get(jogador);
		UUID id = m == null ? null : m.get(vaga);
		Entity e = id == null ? null : level.getEntity(id);
		return e instanceof CriaturaDoVirus c && !c.isRemoved() ? c : null;
	}

	/** Solta a vaga (a criatura saiu do mundo). */
	public void soltar(UUID jogador, Vaga vaga) {
		EnumMap<Vaga, UUID> m = this.ativas.get(jogador);
		if (m != null) {
			m.remove(vaga);
			if (m.isEmpty()) {
				this.ativas.remove(jogador);
			}
		}
	}

	// ---------------------------------------------------------------- as encenadas (o vulto, a revelação)

	public void encenar(UUID criatura) {
		this.encenadas.add(criatura);
	}

	public void soltarEncenada(UUID criatura) {
		this.encenadas.remove(criatura);
	}

	public Set<UUID> encenadas() {
		return this.encenadas;
	}

	/**
	 * A cada segundo: a criatura que saiu do mundo (o chunk descarregou, o enterrar acabou, o /kill) sai da lista e do contexto; a viva passa
	 * ao registro o que muda nela (as marcas, a volta, o último alvo, o atordoado).
	 */
	public void atualizar(ServerLevel level) {
		Iterator<Map.Entry<UUID, EnumMap<Vaga, UUID>>> it = this.ativas.entrySet().iterator();
		while (it.hasNext()) {
			Map.Entry<UUID, EnumMap<Vaga, UUID>> e = it.next();
			Iterator<Map.Entry<Vaga, UUID>> iv = e.getValue().entrySet().iterator();
			while (iv.hasNext()) {
				Map.Entry<Vaga, UUID> v = iv.next();
				Entity entidade = level.getEntity(v.getValue());
				if (!(entidade instanceof CriaturaDoVirus c) || c.isRemoved()) {
					ContextoDaNoite.tirar(v.getValue());
					iv.remove();
					continue;
				}
				Jogador j = this.jogadores.get(e.getKey());
				Registro r = j == null ? null : j.vagas.get(v.getKey());
				if (r == null) {
					continue;
				}
				r.marcas = c.marcas();
				r.volta = c.volta();
				LivingEntity alvo = c.getTarget();
				if (alvo != null) {
					r.ultimoAlvo = alvo.blockPosition();
				}
				r.atordoado = c.fase() == Fase.ATORDOADA ? c.tiquesDaFase() : 0;
				r.sumida = c.fase() == Fase.SUMIDA ? c.tiquesDaFase() : 0;
				this.setDirty();
			}
			if (e.getValue().isEmpty()) {
				it.remove();
			}
		}
		this.encenadas.removeIf(id -> {
			Entity e = level.getEntity(id);
			boolean foi = !(e instanceof CriaturaDoVirus c) || c.isRemoved();
			if (foi) {
				ContextoDaNoite.tirar(id);
			}
			return foi;
		});
	}

	/** Esquece as ativas e as encenadas (depois de recolher todas). */
	public void soltarTodas() {
		for (UUID id : this.todasAsAtivas()) {
			ContextoDaNoite.tirar(id);
		}
		for (UUID id : this.encenadas) {
			ContextoDaNoite.tirar(id);
		}
		this.ativas.clear();
		this.encenadas.clear();
	}
}
