package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

/**
 * O PLANO DE UMA NOITE para um jogador (a V5, pacote 1, 20/11/2026; o plano da Alpha, 2.1 "A noite como jogo" e "O diretor da noite"): a hora
 * de cada coisa, sorteada de uma vez pela semente (o mundo, o jogador, o dia), conta pura. A mesma semente dá a mesma noite: depois de
 * recarregar o mundo no meio da noite, o diretor refaz o plano igual, e o que já passou não dispara de novo (o {@link #ATRASO_MAXIMO}).
 * <p>
 * O que o plano marca (as horas no relógio do dia):
 * <ul>
 * <li><b>a 1ª pista</b> ({@link #primeiraPista}): o 1º sinal, 30 a 90 s depois das 13.000 (N1 e N2: 60 a 150 s);</li>
 * <li><b>a revelação</b> da N1 ({@link #revelacao}): no crepúsculo, de 12.650 a 12.880 (pelo menos 15 s de busca antes das 13.200);</li>
 * <li><b>a caçada de ensino</b> da N1 ({@link #ensino}): nasce de 180 a 360 s depois das 13.000, dura 15 a 25 s, o golpe de 2 a 3;</li>
 * <li><b>as caçadas</b> ({@link #cacadas}): a hora do nascer de cada caçadora e o aviso antes (5 a 12 s; o Medo em ~80%);</li>
 * <li><b>a espreitadora</b> da N5 ({@link #espreita});</li>
 * <li><b>os vultos</b> ({@link #vultos}): 1 a 3, antes do aviso da 1ª caçada, 60 s entre dois;</li>
 * <li><b>os sinais</b> ({@link #sinais}): o 1º é a 1ª pista; um precursor antes de cada vulto e da espreitadora; os livres até 4 a 8 no
 * total (contado o aviso de cada caçada, que a mente toca na hora); o alarme falso (nenhuma criatura no mundo nem chegando em 60 s) a ≥ 120 a
 * 180 s do outro;</li>
 * <li><b>as quedas do vento sem caçada</b> ({@link #quedas}): 0 a 2, a ≥ 180 s uma da outra, fora da caçada.</li>
 * </ul>
 */
public final class PlanoDaNoite {
	public static final int SEM = -1;
	static final long SAL_PLANO = 0xA1FA_0500L;
	static final long SAL_GOLPES = 0xA1FA_0506L;

	/** Um sinal: a hora, se é alarme falso e de onde veio (a pista, o precursor, o livre). */
	public record Sinal(int relogio, boolean falso, String de) {
	}

	/** Uma caçadora: a vaga (0, 1, 2), a hora do nascer, os tiques do aviso antes e se o aviso leva o Medo. */
	public record Cacada(int vaga, int nascer, int aviso, boolean comMedo) {
		/** A hora em que o aviso começa. */
		public int comecoDoAviso() {
			return this.nascer - this.aviso;
		}
	}

	/** Uma queda do vento sem caçada: a hora e os tiques. */
	public record Queda(int relogio, int tiques) {
	}

	public final long semente;
	public final int degrau;
	public final int dificuldade;
	public final boolean pesada;
	public final int primeiraPista;
	public final int revelacao;
	@Nullable
	public final Cacada ensino;
	public final int ensinoDura;
	public final int ensinoGolpe;
	public final List<Cacada> cacadas;
	public final int espreita;
	public final int[] vultos;
	public final List<Sinal> sinais;
	public final List<Queda> quedas;
	/** O espaço entre dois alarmes falsos nesta noite (120 a 180 s). */
	public final int falsoEntre;

	private PlanoDaNoite(long semente, int degrau, int dificuldade, boolean pesada, int primeiraPista, int revelacao, @Nullable Cacada ensino,
			int ensinoDura, int ensinoGolpe, List<Cacada> cacadas, int espreita, int[] vultos, List<Sinal> sinais, List<Queda> quedas,
			int falsoEntre) {
		this.semente = semente;
		this.degrau = degrau;
		this.dificuldade = dificuldade;
		this.pesada = pesada;
		this.primeiraPista = primeiraPista;
		this.revelacao = revelacao;
		this.ensino = ensino;
		this.ensinoDura = ensinoDura;
		this.ensinoGolpe = ensinoGolpe;
		this.cacadas = List.copyOf(cacadas);
		this.espreita = espreita;
		this.vultos = vultos.clone();
		this.sinais = List.copyOf(sinais);
		this.quedas = List.copyOf(quedas);
		this.falsoEntre = falsoEntre;
	}

	/** Os vultos (uma cópia). */
	public int[] vultos() {
		return this.vultos.clone();
	}

	/** Quantos sinais a noite tem ao todo: os do plano e um aviso por caçada (e o do ensino). */
	public int sinaisPlanejados() {
		return this.sinais.size() + this.cacadas.size() + (this.ensino != null ? 1 : 0);
	}

	/** A 1ª hora em que alguma caçadora de verdade (não a de ensino) começa o aviso, ou {@link #SEM}. */
	public int primeiroAviso() {
		int t = Integer.MAX_VALUE;
		for (Cacada c : this.cacadas) {
			t = Math.min(t, c.comecoDoAviso());
		}
		return t == Integer.MAX_VALUE ? SEM : t;
	}

	/**
	 * Há criatura dele no mundo ou chegando em 60 s nesta hora (pelo plano)? É o que separa o sinal de verdade do alarme falso. A caçadora e
	 * a espreitadora ficam até o amanhecer; o ensino, o vulto e a revelação, só o tempo deles.
	 */
	public boolean temCriatura(int t) {
		int pa = this.primeiroAviso();
		if (pa != SEM && t >= pa - IMINENTE) {
			return true;
		}
		if (this.espreita != SEM && t >= this.espreita - IMINENTE) {
			return true;
		}
		if (this.ensino != null && t >= this.ensino.comecoDoAviso() - IMINENTE
				&& t <= this.ensino.nascer() + this.ensinoDura + 3 * SEGUNDO) {
			return true;
		}
		for (int v : this.vultos) {
			if (t >= v - IMINENTE && t <= v + 12 * SEGUNDO) {
				return true;
			}
		}
		return this.revelacao != SEM && t >= this.revelacao - IMINENTE && t <= this.revelacao + 20 * SEGUNDO;
	}

	/**
	 * Sorteia o plano.
	 *
	 * @param semente     a semente da noite (o mundo, o jogador, o dia; o diretor a mistura)
	 * @param degrau      o degrau DESTA noite (já com o Difícil e a atração)
	 * @param dificuldade o id do {@code Difficulty} ({@link ParametrosDaNoite#PACIFICO} a {@link ParametrosDaNoite#DIFICIL})
	 * @param pesada      se é a noite pesada (a conta do {@link Escalada#pesada})
	 */
	public static PlanoDaNoite gerar(long semente, int degrau, int dificuldade, boolean pesada) {
		Sorte s = new Sorte(semente ^ SAL_PLANO);
		int n = Math.max(1, degrau);
		Degrau d = ParametrosDaNoite.degrau(n);
		boolean ehPesada = pesada && n >= PESADA_DESDE;
		final int noite = JanelaDaNoite.CACADAS_INICIO;

		int primeira = noite + s.entre(d.primeiraPistaMin(), d.primeiraPistaMax()) * SEGUNDO;
		int revelacao = n == 1 ? s.entre(REVELACAO_DE, REVELACAO_ATE) : SEM;

		Cacada ensino = null;
		int ensinoDura = 0;
		int ensinoGolpe = 0;
		if (n == 1) {
			int nascer = noite + s.entre(ENSINO_DE, ENSINO_ATE);
			ensino = new Cacada(0, nascer, s.entre(AVISO_MIN, AVISO_MAX), s.chance(AVISO_COM_MEDO));
			ensinoDura = s.entre(ENSINO_DURA_MIN, ENSINO_DURA_MAX);
			ensinoGolpe = s.entre(ENSINO_GOLPE_MIN, ENSINO_GOLPE_MAX);
		}

		List<Cacada> cacadas = new ArrayList<>();
		double chance = Escalada.chanceDeCacada(n, dificuldade, ehPesada);
		if (chance > 0.0 && s.chance(chance)) {
			int quantas = Escalada.cacadoras(n, ehPesada);
			int t = noite + s.entre(d.cacadaMin(), d.cacadaMax()) * SEGUNDO;
			for (int i = 0; i < quantas; i++) {
				if (i > 0) {
					t += s.entre(OUTRA_DEPOIS_MIN, OUTRA_DEPOIS_MAX);
				}
				cacadas.add(new Cacada(i, t, s.entre(AVISO_MIN, AVISO_MAX), s.chance(AVISO_COM_MEDO)));
			}
		}
		int espreita = d.espreita() && dificuldade != PACIFICO
				? Math.max(noite + s.entre(ESPREITA_DE, ESPREITA_ATE), primeira + VULTO_DEPOIS_DA_PISTA + PRECURSOR_MAX)
				: SEM;

		// os vultos: depois da 1ª pista, antes do aviso da 1ª caçada; na N1, longe do ensino
		int inicio = primeira + VULTO_DEPOIS_DA_PISTA;
		int fim = VULTOS_ATE;
		if (!cacadas.isEmpty()) {
			fim = Math.min(fim, cacadas.get(0).comecoDoAviso() - VULTO_ANTES_DA_CACADA);
		}
		int quantos = s.entre(d.vultosMin(), d.vultosMax());
		int[] vultos = sortearVultos(s, quantos, inicio, fim, ensino, ensinoDura);

		PlanoDaNoite rascunho = new PlanoDaNoite(semente, n, dificuldade, ehPesada, primeira, revelacao, ensino, ensinoDura, ensinoGolpe, cacadas,
				espreita, vultos, List.of(), List.of(), 0);
		int falsoEntre = s.entre(FALSO_ENTRE_MIN, FALSO_ENTRE_MAX);
		List<Sinal> sinais = sortearSinais(s, rascunho, falsoEntre);
		List<Queda> quedas = sortearQuedas(s, rascunho);
		return new PlanoDaNoite(semente, n, dificuldade, ehPesada, primeira, revelacao, ensino, ensinoDura, ensinoGolpe, cacadas, espreita, vultos,
				sinais, quedas, falsoEntre);
	}

	/** Os vultos no intervalo [inicio, fim], 60 s entre dois, longe do ensino; se não cabem todos, cabe ao menos 1 (no começo da janela). */
	static int[] sortearVultos(Sorte s, int quantos, int inicio, int fim, @Nullable Cacada ensino, int ensinoDura) {
		List<Integer> l = new ArrayList<>();
		if (fim < inicio) {
			fim = inicio;
		}
		for (int i = 0; i < quantos; i++) {
			for (int tentativa = 0; tentativa < 200; tentativa++) {
				int t = s.entre(inicio, fim);
				if (perto(l, t, VULTOS_ENTRE)) {
					continue;
				}
				if (ensino != null && t >= ensino.comecoDoAviso() - VULTOS_ENTRE && t <= ensino.nascer() + ensinoDura + VULTOS_ENTRE) {
					continue;
				}
				l.add(t);
				break;
			}
		}
		if (l.isEmpty()) {
			l.add(inicio);
		}
		Collections.sort(l);
		return l.stream().mapToInt(Integer::intValue).toArray();
	}

	/**
	 * Os sinais: a 1ª pista; o precursor de cada vulto e da espreitadora (10 a 40 s antes, a ≥ 40 s de outro sinal; se não cabe, o sinal
	 * vizinho faz o papel); os livres até o total de 4 a 8 (contado o aviso de cada caçada). O livre sem criatura por perto é alarme falso, a ≥
	 * {@code falsoEntre} do outro (se não couber, a ≥ 120 s).
	 */
	static List<Sinal> sortearSinais(Sorte s, PlanoDaNoite p, int falsoEntre) {
		List<Sinal> l = new ArrayList<>();
		List<Integer> avisos = new ArrayList<>();
		for (Cacada c : p.cacadas) {
			avisos.add(c.comecoDoAviso());
		}
		if (p.ensino != null) {
			avisos.add(p.ensino.comecoDoAviso());
		}
		l.add(new Sinal(p.primeiraPista, !p.temCriatura(p.primeiraPista), "a 1ª pista"));
		// os precursores
		List<Integer> eventos = new ArrayList<>();
		for (int v : p.vultos) {
			eventos.add(v);
		}
		if (p.espreita != SEM) {
			eventos.add(p.espreita);
		}
		Collections.sort(eventos);
		for (int e : eventos) {
			if (temSinalEm(l, avisos, e - PRECURSOR_MAX, e)) {
				continue;
			}
			for (int tentativa = 0; tentativa < 40; tentativa++) {
				int t = e - s.entre(PRECURSOR_MIN, PRECURSOR_MAX);
				if (t > p.primeiraPista && livre(l, avisos, t)) {
					l.add(new Sinal(t, false, "o precursor"));
					break;
				}
			}
		}
		int alvo = s.entre(SINAIS_MIN, SINAIS_MAX);
		int planejados = l.size() + avisos.size();
		if (planejados > SINAIS_MAX) {
			// muitos obrigatórios (a noite cheia): os precursores do fim saem até caber
			l.sort((a, b) -> Integer.compare(a.relogio(), b.relogio()));
			while (l.size() + avisos.size() > SINAIS_MAX && l.size() > 1) {
				l.remove(l.size() - 1);
			}
		}
		int faltam = alvo - (l.size() + avisos.size());
		int de = p.primeiraPista + SINAIS_ENTRE;
		// o mínimo (4) encaixado da esquerda: o espaço do alarme falso (≥ 120 s) não deixa o acaso sobrar lugar numa noite vazia
		int minimo = Math.max(0, SINAIS_MIN - (l.size() + avisos.size()));
		int cursor = de + s.entre(0, 30 * SEGUNDO);
		for (int i = 0; i < minimo && faltam > 0; i++) {
			int t = varrer(l, avisos, p, cursor, FALSO_ENTRE_MIN);
			if (t == SEM) {
				break;
			}
			l.add(new Sinal(t, !p.temCriatura(t), "livre"));
			cursor = t + s.entre(0, 20 * SEGUNDO);
			faltam--;
		}
		// os de sobra, ao acaso (o que não couber fica de fora: o mínimo já está)
		for (int i = 0; i < faltam; i++) {
			boolean posto = false;
			for (int passada = 0; passada < 2 && !posto; passada++) {
				int espaco = passada == 0 ? falsoEntre : FALSO_ENTRE_MIN;
				for (int tentativa = 0; tentativa < 300; tentativa++) {
					int t = s.entre(de, SINAIS_ATE);
					if (!livre(l, avisos, t)) {
						continue;
					}
					boolean falso = !p.temCriatura(t);
					if (falso && falsoPerto(l, t, espaco)) {
						continue;
					}
					l.add(new Sinal(t, falso, "livre"));
					posto = true;
					break;
				}
			}
		}
		l.sort((a, b) -> Integer.compare(a.relogio(), b.relogio()));
		return l;
	}

	/** O 1º lugar livre a partir de {@code desde} (de segundo em segundo), com o alarme falso a ≥ {@code espaco} do outro; ou {@link #SEM}. */
	static int varrer(List<Sinal> l, List<Integer> avisos, PlanoDaNoite p, int desde, int espaco) {
		for (int t = desde; t <= SINAIS_ATE; t += SEGUNDO) {
			if (!livre(l, avisos, t)) {
				continue;
			}
			if (!p.temCriatura(t) && falsoPerto(l, t, espaco)) {
				continue;
			}
			return t;
		}
		return SEM;
	}

	/** As quedas do vento sem caçada: 0 a 2, fora da caçada e longe dos outros eventos, ≥ 180 s uma da outra. */
	static List<Queda> sortearQuedas(Sorte s, PlanoDaNoite p) {
		List<Queda> l = new ArrayList<>();
		int quantas = s.entre(0, QUEDAS_MAX);
		int fim = p.primeiroAviso() == SEM ? SINAIS_ATE : p.primeiroAviso() - 30 * SEGUNDO;
		int de = JanelaDaNoite.CACADAS_INICIO + 60 * SEGUNDO;
		for (int i = 0; i < quantas; i++) {
			for (int tentativa = 0; tentativa < 100; tentativa++) {
				if (fim <= de) {
					break;
				}
				int t = s.entre(de, fim);
				if (p.temCriatura(t) || p.temCriatura(t + 30 * SEGUNDO)) {
					continue;
				}
				boolean longe = true;
				for (Queda q : l) {
					if (Math.abs(q.relogio() - t) < QUEDAS_ENTRE) {
						longe = false;
					}
				}
				if (longe) {
					l.add(new Queda(t, s.entre(QUEDA_MIN, QUEDA_MAX)));
					break;
				}
			}
		}
		l.sort((a, b) -> Integer.compare(a.relogio(), b.relogio()));
		return l;
	}

	static boolean perto(List<Integer> l, int t, int espaco) {
		for (int x : l) {
			if (Math.abs(x - t) < espaco) {
				return true;
			}
		}
		return false;
	}

	/** O lugar t está a ≥ 40 s de todo sinal e de todo aviso? */
	static boolean livre(List<Sinal> l, List<Integer> avisos, int t) {
		for (Sinal x : l) {
			if (Math.abs(x.relogio() - t) < SINAIS_ENTRE) {
				return false;
			}
		}
		for (int a : avisos) {
			if (Math.abs(a - t) < SINAIS_ENTRE) {
				return false;
			}
		}
		return true;
	}

	static boolean temSinalEm(List<Sinal> l, List<Integer> avisos, int de, int ate) {
		for (Sinal x : l) {
			if (x.relogio() >= de && x.relogio() <= ate) {
				return true;
			}
		}
		for (int a : avisos) {
			if (a >= de && a <= ate) {
				return true;
			}
		}
		return false;
	}

	static boolean falsoPerto(List<Sinal> l, int t, int espaco) {
		for (Sinal x : l) {
			if (x.falso() && Math.abs(x.relogio() - t) < espaco) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Quantos golpes a caçada de ensino dá, de 2 a 3, pela semente da noite (0 sem o ensino): no último ela se enterra (a AA-1a, o A-10: o
	 * "golpe de 2 a 3" era só o teto do dano, e ela batia até o fim dos 15 a 25 s). Numa sorte à parte, sem mexer nos sorteios do plano.
	 */
	public int ensinoGolpes() {
		return this.ensino == null ? 0 : new Sorte(this.semente ^ SAL_GOLPES).entre(ENSINO_GOLPES_MIN, ENSINO_GOLPES_MAX);
	}

	/** Uma linha para o {@code /dd criatura diretor}. */
	public String resumo() {
		StringBuilder b = new StringBuilder();
		b.append(String.format(Locale.ROOT, "N%d%s; 1ª pista %d", this.degrau, this.pesada ? " (pesada)" : "", this.primeiraPista));
		if (this.revelacao != SEM) {
			b.append("; revelação ").append(this.revelacao);
		}
		if (this.ensino != null) {
			b.append(String.format(Locale.ROOT, "; ensino %d (%d s, golpe %d)", this.ensino.nascer(), this.ensinoDura / SEGUNDO, this.ensinoGolpe));
		}
		for (Cacada c : this.cacadas) {
			b.append(String.format(Locale.ROOT, "; caçadora %d às %d (aviso %d s%s)", c.vaga() + 1, c.nascer(), c.aviso() / SEGUNDO,
					c.comMedo() ? ", Medo" : ""));
		}
		if (this.espreita != SEM) {
			b.append("; espreitadora ").append(this.espreita);
		}
		b.append("; vultos ").append(Arrays.toString(this.vultos));
		b.append("; sinais ").append(this.sinaisPlanejados());
		b.append("; quedas do vento ").append(this.quedas.size());
		return b.toString();
	}
}
