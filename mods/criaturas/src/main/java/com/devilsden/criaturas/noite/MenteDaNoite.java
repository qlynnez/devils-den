package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.entidade.MaquinaDaCriatura;
import com.devilsden.criaturas.noite.PlanoDaNoite.Cacada;
import com.devilsden.criaturas.noite.PlanoDaNoite.Queda;
import com.devilsden.criaturas.noite.PlanoDaNoite.Sinal;
import com.devilsden.nucleo.Medo;

import org.jetbrains.annotations.Nullable;

/**
 * A MENTE DO DIRETOR para UM jogador numa noite (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.1 a 4.12; o plano da Alpha, 2.1 "A noite como
 * jogo"): conta pura, um passo por segundo. O diretor do mundo ({@link DiretorDaNoite}) lhe dá o que vê ({@link Olhar}) e cumpre o que ela
 * pede ({@link Pedido}); as 1.000 noites do {@code MilNoitesTest} a rodam sem o jogo, com um mundo de brinquedo.
 * <p>
 * O que ela faz, pelo {@link PlanoDaNoite}:
 * <ul>
 * <li>o chamado do crepúsculo, o presságio da noite pesada, a revelação da N1, os sinais (o alarme falso a ≥ 120 s do outro), os vultos;</li>
 * <li>a caçada de ensino da N1 (acaba com a vista quebrada ≥ 4 s a ≥ 12 blocos, ou pelo tempo, e ela se enterra);</li>
 * <li><b>as caçadas que não param</b> (a lore: "não vai parar até isso conseguir te infectar"): o aviso de 5 a 12 s, o nascer, e daí até o
 * amanhecer. A mente nunca enterra nem recolhe uma caçadora antes das 23.000, salvo a graça; a que some do mundo volta depois do intervalo.
 * <b>A intensidade dosa a pista</b>: a que procura recebe a região (a 12 a 24 blocos do jogador, mais longe na intensidade alta) depois de um
 * intervalo maior na intensidade alta;</li>
 * <li>a espreitadora (N5+); as duas da N8 nunca a &lt; 24 do jogador juntas (a contida); o teto do grupo;</li>
 * <li>a intensidade (0 a 100), o {@code Medo} (só a subida; a queda é do cliente) e os pulsos de Escuridão só no auge. O vento da caçada
 * perto só nas ~80% que tiraram o Medo do aviso, e nunca na silenciosa (nem o do aviso: o diretor diz qual vaga é a silenciosa ANTES do
 * aviso, pela escolha da semente; a revisão independente, 21/11/2026);</li>
 * <li><b>a graça</b> ({@link #pego}): ela pegou o jogador (a morte por ela, ou fugindo dela): todas as dele se enterram; daí até o
 * amanhecer, só sinais.</li>
 * </ul>
 * Depois de recarregar o mundo, a mente refeita retoma o que já passou ({@link #retomar}: a revelação e o ensino feitos, a caçada sem luz).
 * O evento cuja hora passou há mais de {@link ParametrosDaNoite#ATRASO_MAXIMO} (o salto do relógio, a entrada tardia) não dispara: nada
 * em rajada. A caçada atrasada, sim (é o centro da noite): começa com o aviso curto.
 */
public final class MenteDaNoite {
	/** As vagas de criatura de um jogador numa noite. A ordem é a das caçadoras do plano (0, 1, 2) e depois a espreitadora. */
	public enum Vaga {
		PRINCIPAL, SEGUNDA, TERCEIRA, ESPREITA;

		private static final Vaga[] TODAS = values();

		public static Vaga da(int i) {
			return TODAS[i];
		}

		public boolean cacadora() {
			return this != ESPREITA;
		}
	}

	/** O papel da criatura posta (a V4 lê pelo {@code ContextoDaNoite}). */
	public enum Papel {
		REVELACAO, VULTO, ENSINO, CACADORA, ESPREITADORA
	}

	/** O estado de uma vaga. */
	public enum Estado {
		LIVRE, AVISO, NASCENDO, ATIVA, AUSENTE, ENCERRADA
	}

	/** O que a busca de lugar do nascer de uma vaga faz neste tique ({@link #daBusca}). */
	public enum DaBusca {
		SEGUE, ESPERA, SAI
	}

	/** O que a mente pede ao diretor do mundo. */
	public enum Tipo {
		CHAMADO, PRESSAGIO, SINAL, SINAL_FALSO, REAVISO, REVELACAO, VULTO, NASCER, NASCEU, CONTATO, SUMIU, PISTA, CONTER, SOLTAR, ENTERRAR, MEDO,
		ESCURIDAO, QUEDA_DO_VENTO
	}

	/** Um pedido: o tipo, a vaga e o papel (se há), o nível (o Medo), os tiques (o segurar, a Escuridão, o golpe), o raio (a pista) e o porquê. */
	public record Pedido(Tipo tipo, @Nullable Vaga vaga, @Nullable Papel papel, float nivel, int tiques, double raio, String porque) {
		static Pedido de(Tipo tipo, String porque) {
			return new Pedido(tipo, null, null, 0F, 0, 0.0, porque);
		}
	}

	/**
	 * O que o diretor vê de uma vaga: viva no mundo, a fase, a distância ao jogador, vista por ele, com o alvo nele, a linha livre entre os
	 * dois e se é a silenciosa (o {@code CriaturaDoVirus.silenciosa()}: nunca o vento da caçada).
	 */
	public record VagaVista(boolean viva, Fase fase, double distancia, boolean vista, boolean comAlvoNele, boolean linhaLivre, boolean silenciosa) {
		public static final VagaVista NENHUMA = new VagaVista(false, Fase.ESPREITA, Double.MAX_VALUE, false, false, false, false);

		/** A que não é a silenciosa. */
		public VagaVista(boolean viva, Fase fase, double distancia, boolean vista, boolean comAlvoNele, boolean linhaLivre) {
			this(viva, fase, distancia, vista, comAlvoNele, linhaLivre, false);
		}
	}

	/**
	 * O que o diretor vê a cada segundo.
	 *
	 * @param relogio          o relógio do dia (0 a 23.999)
	 * @param pacifico         a dificuldade é o Pacífico
	 * @param nascerLigado     o {@code doMobSpawning} (sem ele, só os sinais)
	 * @param presente         o jogador está no mundo, vivo, em sobrevivência
	 * @param vidaPerdida      a vida que ele perdeu no último segundo
	 * @param seguraLuz        uma luz na mão (a tocha, a lanterna)
	 * @param quaseGolpe       uma caçadora a ≤ 2,5 blocos e ele sem perder vida no segundo
	 * @param viuPerto         ele viu uma criatura dele a &lt; 16
	 * @param tetoDoGrupo      o teto de caçadoras do grupo dele ({@link Escalada#tetoDoGrupo})
	 * @param cacadorasDoGrupo as caçadoras do grupo agora (as vagas no aviso, nascendo ou ativas, a dele incluída)
	 * @param vagas            o que se vê de cada vaga, na ordem do {@link Vaga}
	 */
	public record Olhar(int relogio, boolean pacifico, boolean nascerLigado, boolean presente, float vidaPerdida, boolean seguraLuz,
			boolean quaseGolpe, boolean viuPerto, int tetoDoGrupo, int cacadorasDoGrupo, VagaVista[] vagas) {
	}

	/** As contas da noite (o {@code /dd criatura diretor}, o registro e as 1.000 noites). */
	public static final class Contagem {
		public int chamados, pressagios, sinais, falsos, sinaisPulados, reavisos, avisos, avisosComMedo, avisosDaSilenciosa, revelacoes,
				revelacoesPuladas, vultos, vultosPulados, pedidosDeNascer, nascimentos, nascerForaDaJanela, contatos, sumicos, pistas, contidas,
				enterros, enterrosDeCacadora, ensinos, medos, medosDaCacada, escuridoes, quedas, quedasPuladas, gracas, adiadasPeloGrupo;
	}

	static final long SAL_MENTE = 0xA1FA_0502L;

	public final PlanoDaNoite plano;
	public final Contagem contagem = new Contagem();
	private final Sorte sorte;
	private final int n = Vaga.TODAS.length;
	private final Estado[] estado = new Estado[this.n];
	private final Papel[] papel = new Papel[this.n];
	private final int[] ate = new int[this.n];
	/** A hora em que a vaga ficou ativa; no aviso, a hora em que o aviso (ou o reaviso) começou. */
	private final int[] desde = new int[this.n];
	private final int[] pistaEm = new int[this.n];
	private final boolean[] contato = new boolean[this.n];
	private final boolean[] medoDoAviso = new boolean[this.n];
	private final int[] medoAvisoAte = new int[this.n];
	/** A vaga tirou o vento da caçada (as ~80% do Medo do aviso, sorteadas no plano; não a silenciosa): fica até o amanhecer, na volta também. */
	private final boolean[] medoDaCacada = new boolean[this.n];
	/** A criatura da vaga é a silenciosa (o diretor diz antes do aviso, pela semente escolhida; ou a vista diz). */
	private final boolean[] silenciosa = new boolean[this.n];
	/** Qual vaga terá a silenciosa nesta noite (o diretor escolhe a semente da vaga ao pedir o aviso); sem o diretor, nenhuma. */
	private Predicate<Vaga> qualSilenciosa = v -> false;
	private final boolean[] contida = new boolean[this.n];
	private final boolean[] adiada = new boolean[this.n];
	/**
	 * A vaga que o relógio encerrou (o amanhecer, ou a desistência depois das 22.500): o estado de antes, e o relógio abaixo do qual a volta
	 * do relógio a devolve ({@link #reabrirNaVolta}). Nulo: nenhum.
	 */
	private final Estado[] antesDoFim = new Estado[this.n];
	private final int[] voltaAbaixoDe = new int[this.n];
	private VagaVista[] vistas;

	private boolean chamado;
	private boolean pressagio;
	private boolean revelacaoFeita;
	private boolean ensinoFeito;
	private boolean graca;
	private int proxSinal;
	private int proxVulto;
	private int proxQueda;
	private int ensinoAte = PlanoDaNoite.SEM;
	private int vistaQuebrada;
	/** A de ensino já o viu (a linha livre) ou chegou a < 16: só então o jogador pode "quebrar a vista". */
	private boolean ensinoViu;
	private int ultimoFalso = PlanoDaNoite.SEM;
	private int ultimaQueda = PlanoDaNoite.SEM;
	private float intensidade;
	private int vistaCooldown;
	private int quaseCooldown;
	private int escuridaoCooldown;
	private float medoEnviado;
	private int medoSegurarAte = PlanoDaNoite.SEM;
	private int pressagioAte = PlanoDaNoite.SEM;
	private int quedaAte = PlanoDaNoite.SEM;
	private int tiquesDeCacada;
	private boolean luzNaCacada;
	private int ultimoRelogio = PlanoDaNoite.SEM;
	private final String[] razoes = new String[8];
	private int razaoN;

	/**
	 * @param plano o plano da noite
	 * @param graca se o jogador já foi pego nesta noite (a mente refeita depois de recarregar o mundo)
	 */
	public MenteDaNoite(PlanoDaNoite plano, boolean graca) {
		this.plano = plano;
		this.sorte = new Sorte(plano.semente ^ SAL_MENTE);
		this.graca = graca;
		for (int i = 0; i < this.n; i++) {
			this.estado[i] = Estado.LIVRE;
			this.papel[i] = i == Vaga.ESPREITA.ordinal() ? Papel.ESPREITADORA : Papel.CACADORA;
			this.medoAvisoAte[i] = PlanoDaNoite.SEM;
		}
		this.vistas = new VagaVista[this.n];
		Arrays.fill(this.vistas, VagaVista.NENHUMA);
		if (graca) {
			for (int i = 0; i < this.n; i++) {
				this.estado[i] = Estado.ENCERRADA;
			}
		}
	}

	/**
	 * A mente refeita no meio da noite (o mundo recarregado, o servidor reiniciado: a mente não é salva) retoma o que já passou, do
	 * {@code EstadoDaNoite}: a revelação e o ensino feitos não se repetem, e a caçada (os tiques e a luz na mão) soma ao que já havia (a
	 * conquista "No escuro"). A revisão independente, 21/11/2026.
	 */
	public void retomar(boolean revelacaoFeita, boolean ensinoFeito, int tiquesDeCacada, boolean luzNaCacada) {
		this.revelacaoFeita |= revelacaoFeita;
		this.ensinoFeito |= ensinoFeito;
		this.tiquesDeCacada = Math.max(this.tiquesDeCacada, tiquesDeCacada);
		this.luzNaCacada |= luzNaCacada;
	}

	/** O diretor diz qual vaga terá a silenciosa nesta noite (ele escolhe a semente da vaga ao pedir o aviso). */
	public void silenciosasPor(Predicate<Vaga> qual) {
		this.qualSilenciosa = qual != null ? qual : v -> false;
	}

	// ---------------------------------------------------------------- o passo

	/** Um passo (um segundo): o que ela pede ao mundo. */
	public List<Pedido> passo(Olhar o) {
		List<Pedido> out = new ArrayList<>();
		int r = o.relogio();
		this.ultimoRelogio = r;
		this.vistas = o.vagas().clone();
		if (o.pacifico()) {
			// no Pacífico o diretor enterra todas (a V0) e nada nasce; a noite não conta (o estado do jogador)
			return out;
		}
		boolean amanhecer = r >= JanelaDaNoite.CAVAR_INICIO;
		boolean podeNascer = o.nascerLigado() && !this.graca && !amanhecer;
		this.reabrirNaVolta(r);
		for (Vaga v : Vaga.TODAS) {
			this.olharVaga(v, r, out);
		}
		if (amanhecer) {
			for (int i = 0; i < this.n; i++) {
				if (this.estado[i] != Estado.ENCERRADA) {
					this.guardarOFim(i, JanelaDaNoite.CAVAR_INICIO);
					this.estado[i] = Estado.ENCERRADA;
				}
			}
		}
		this.chamado(o, r, out);
		this.pressagio(r, out);
		this.revelacao(r, podeNascer, out);
		this.sinais(r, out);
		this.vultos(r, podeNascer, out);
		this.ensino(r, podeNascer, out);
		this.fimDoEnsino(r, out);
		for (Cacada c : this.plano.cacadas) {
			this.cacada(c, o, r, podeNascer, out);
		}
		this.espreita(r, podeNascer, out);
		for (int i = 0; i < this.n; i++) {
			this.progredir(i, r, podeNascer, out);
		}
		this.contida(r, out);
		this.intensidade(o, r);
		if (this.emCacada()) {
			this.tiquesDeCacada += SEGUNDO;
			if (o.seguraLuz()) {
				this.luzNaCacada = true;
			}
		}
		this.quedas(r, out);
		this.medo(r, out);
		this.escuridao(r, out);
		for (Pedido p : out) {
			this.razao(r, p);
		}
		return out;
	}

	/** O jogador foi pego (morreu de noite): a graça. Todas as dele se enterram; daí até o amanhecer, só sinais. */
	public List<Pedido> pego(int r, String porque) {
		List<Pedido> out = new ArrayList<>();
		if (this.graca) {
			return out;
		}
		this.graca = true;
		this.contagem.gracas++;
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			Estado e = this.estado[i];
			if (e == Estado.ATIVA || e == Estado.NASCENDO || this.vistas[i].viva()) {
				out.add(new Pedido(Tipo.ENTERRAR, v, this.papel[i], 0F, 0, 0.0, "a graça: " + porque));
				this.contagem.enterros++;
			}
			this.estado[i] = Estado.ENCERRADA;
			this.medoAvisoAte[i] = PlanoDaNoite.SEM;
		}
		this.pressagioAte = PlanoDaNoite.SEM;
		this.quedaAte = PlanoDaNoite.SEM;
		this.medoEnviado = 0F;
		this.medoSegurarAte = r;
		out.add(new Pedido(Tipo.MEDO, null, null, 0F, 0, 0.0, "a graça"));
		for (Pedido p : out) {
			this.razao(r, p);
		}
		return out;
	}

	// ---------------------------------------------------------------- as vagas

	private void olharVaga(Vaga v, int r, List<Pedido> out) {
		int i = v.ordinal();
		VagaVista vv = this.vistas[i];
		switch (this.estado[i]) {
			case NASCENDO -> {
				if (vv.viva()) {
					this.estado[i] = Estado.ATIVA;
					this.desde[i] = r;
					this.contato[i] = false;
					this.pistaEm[i] = 0;
					this.contida[i] = false;
					if (this.papel[i] == Papel.ENSINO) {
						// os 15 a 25 s contam do contato (a 7ª onda, o A-11: nascida a ~50 blocos e lenta, ela se enterrava antes de chegar);
						// até lá, o teto de segurança
						this.ensinoAte = r + MaquinaDaCriatura.TIQUES_EMERGINDO + ENSINO_TETO;
						this.vistaQuebrada = 0;
						this.ensinoViu = false;
					}
					if (this.medoDoAviso[i]) {
						this.medoAvisoAte[i] = r + AVISO_SEGURA_DEPOIS;
					}
					this.silenciosa[i] |= vv.silenciosa();
					this.contagem.nascimentos++;
					out.add(new Pedido(Tipo.NASCEU, v, this.papel[i], 0F, 0, vv.distancia(), "nasceu"));
				}
			}
			case ATIVA -> {
				if (!vv.viva()) {
					this.contagem.sumicos++;
					if (this.papel[i] == Papel.ENSINO) {
						this.estado[i] = Estado.ENCERRADA;
						this.ensinoFeito = true;
					} else {
						this.estado[i] = Estado.AUSENTE;
						this.ate[i] = r + this.intervalo(VOLTA_MIN, VOLTA_MAX);
					}
					this.contida[i] = false;
					out.add(new Pedido(Tipo.SUMIU, v, this.papel[i], 0F, 0, 0.0, "saiu do mundo"));
				} else if (!this.contato[i] && vv.distancia() < CHEGOU) {
					this.contato[i] = true;
					this.contagem.contatos++;
					if (this.papel[i] == Papel.ENSINO) {
						this.ensinoAte = Math.min(this.ensinoAte, r + this.duraDoEnsino());
					}
					if (this.medoAvisoAte[i] != PlanoDaNoite.SEM) {
						this.medoAvisoAte[i] = Math.min(this.medoAvisoAte[i], r);
					}
					out.add(new Pedido(Tipo.CONTATO, v, this.papel[i], 0F, r - this.desde[i], vv.distancia(), "chegou a < 16"));
				}
			}
			default -> {
			}
		}
	}

	/**
	 * A busca de lugar do nascer de uma vaga (o diretor pergunta a cada tique; a 3ª reverificação, 21/11/2026): segue só se a mente ainda
	 * espera o nascer dessa vaga e o relógio está nas caçadas. Antes das 13.000 (a busca que já rodava na volta para o crepúsculo), espera.
	 * Se a vaga não espera mais o nascer (virou ausente na volta, desistiu, a graça), sai: nada põe no mundo a criatura de uma vaga ausente.
	 * Depois das 22.500 também sai (a 4ª reverificação: na madrugada nada nasce; a vaga desiste no fim do prazo dela).
	 */
	public DaBusca daBusca(Vaga v, int r) {
		if (this.estado[v.ordinal()] != Estado.NASCENDO || r > JanelaDaNoite.CACADAS_FIM) {
			return DaBusca.SAI;
		}
		return r < JanelaDaNoite.CACADAS_INICIO ? DaBusca.ESPERA : DaBusca.SEGUE;
	}

	/**
	 * A busca de lugar do vulto (a 8ª onda): sai depois das 22.500 (de 22.501 a 22.999 nada nasce) e com a principal em uso (o aviso, o
	 * nascer, a ativa: o vulto não sai no meio do aviso da caçada); senão, segue.
	 */
	public DaBusca daBuscaDoVulto(int r) {
		Estado e = this.estado[Vaga.PRINCIPAL.ordinal()];
		return r > JanelaDaNoite.CACADAS_FIM || e == Estado.AVISO || e == Estado.NASCENDO || e == Estado.ATIVA ? DaBusca.SAI : DaBusca.SEGUE;
	}

	/**
	 * A hora em que nasce a criatura do aviso forçado no relógio {@code r} ({@link #forcar}, o {@code /dd criatura encenar}): no fim do
	 * aviso curto; no crepúsculo, às 13.000 (o aviso que cabe nos 12 s) ou 5 s depois do reaviso das 13.000 ({@link #esperarAsCacadas}).
	 * {@link PlanoDaNoite#SEM} quando o aviso não chega ao nascer dentro das caçadas (a 4ª e a 5ª reverificação): o passo é a cada segundo,
	 * e a busca do nascer só aceita o lugar bom nos {@link ParametrosDaNoite#NASCER_PREFERIR} tiques do começo e sai às 22.501 (o
	 * {@link #daBusca}); então, de 22.372 em diante, o nascer pode não caber até as 22.500, quando nada mais nasce.
	 */
	public static int nascerDoForcado(int r) {
		if (r + AVISO_MIN + SEGUNDO - 1 + NASCER_PREFERIR > JanelaDaNoite.CACADAS_FIM) {
			return PlanoDaNoite.SEM;
		}
		if (r + AVISO_MIN >= JanelaDaNoite.CACADAS_INICIO) {
			return r + AVISO_MIN;
		}
		return cabeAteAsCacadas(r) ? JanelaDaNoite.CACADAS_INICIO : JanelaDaNoite.CACADAS_INICIO + REAVISO;
	}

	/** O aviso começado em {@code comeco} ainda cabe nos 12 s se a criatura nascer às 13.000? */
	private static boolean cabeAteAsCacadas(int comeco) {
		return JanelaDaNoite.CACADAS_INICIO - comeco <= AVISO_MAX;
	}

	/** A vaga está em uso (o aviso, o nascer, a criatura viva)? */
	public boolean ocupada(Vaga v) {
		int i = v.ordinal();
		Estado e = this.estado[i];
		return e == Estado.AVISO || e == Estado.NASCENDO || e == Estado.ATIVA || this.vistas[i].viva();
	}

	private void iniciarAviso(int i, Papel p, int ate, boolean comMedo, int r, List<Pedido> out, String porque) {
		// a silenciosa vem sem o aviso (o plano 2.3; a Q40 no padrão): o diretor escolhe a semente da vaga agora e diz se é ela
		boolean sil = Vaga.da(i).cacadora() && this.qualSilenciosa.test(Vaga.da(i));
		this.silenciosa[i] = sil;
		if (sil) {
			comMedo = false;
			this.contagem.avisosDaSilenciosa++;
		}
		this.medoDaCacada[i] = comMedo;
		this.estado[i] = Estado.AVISO;
		this.papel[i] = p;
		this.ate[i] = ate;
		this.desde[i] = r;
		// o aviso novo (o forcar numa vaga encerrada) apaga o fim guardado dela: a volta do relógio não a reabre com o papel novo (a 4ª
		// reverificação: o encenar ensino na vaga da caçadora encerrada a fazia voltar como a de ensino)
		this.antesDoFim[i] = null;
		this.medoDoAviso[i] = comMedo;
		this.medoAvisoAte[i] = comMedo ? ate + AVISO_SEGURA_DEPOIS : PlanoDaNoite.SEM;
		this.adiada[i] = false;
		this.contagem.avisos++;
		if (comMedo) {
			this.contagem.avisosComMedo++;
		}
		this.contagem.sinais++;
		out.add(new Pedido(Tipo.SINAL, Vaga.da(i), p, comMedo ? MEDO_AVISO : 0F, ate - r, 0.0, porque));
	}

	private void pedirNascer(int i, int r, List<Pedido> out) {
		this.estado[i] = Estado.NASCENDO;
		this.ate[i] = r + NASCER_ESPERA;
		this.contagem.pedidosDeNascer++;
		if (r < JanelaDaNoite.CACADAS_INICIO || r > JanelaDaNoite.CACADAS_FIM) {
			this.contagem.nascerForaDaJanela++;
		}
		int golpe = this.papel[i] == Papel.ENSINO ? (this.plano.ensinoGolpe > 0 ? this.plano.ensinoGolpe : ENSINO_GOLPE_MIN) : 0;
		out.add(new Pedido(Tipo.NASCER, Vaga.da(i), this.papel[i], 0F, golpe, 0.0, "nascer: " + this.papel[i].name().toLowerCase(Locale.ROOT)));
	}

	// ---------------------------------------------------------------- os eventos do plano

	private void chamado(Olhar o, int r, List<Pedido> out) {
		if (this.chamado || r < CHAMADO) {
			return;
		}
		this.chamado = true;
		if (r - CHAMADO <= ATRASO_MAXIMO && o.presente() && r < JanelaDaNoite.CACADAS_INICIO) {
			this.contagem.chamados++;
			out.add(Pedido.de(Tipo.CHAMADO, "o chamado do crepúsculo"));
		}
	}

	private void pressagio(int r, List<Pedido> out) {
		if (!this.plano.pesada || this.pressagio || r < PRESSAGIO) {
			return;
		}
		this.pressagio = true;
		if (r - PRESSAGIO <= ATRASO_MAXIMO && !this.graca) {
			this.pressagioAte = r + PRESSAGIO_SEGURA;
			this.contagem.pressagios++;
			out.add(Pedido.de(Tipo.PRESSAGIO, "o presságio da noite pesada: o vento morre"));
		}
	}

	private void revelacao(int r, boolean podeNascer, List<Pedido> out) {
		if (this.plano.revelacao == PlanoDaNoite.SEM || this.revelacaoFeita || r < this.plano.revelacao) {
			return;
		}
		this.revelacaoFeita = true;
		if (r <= JanelaDaNoite.REVELACAO_FIM && podeNascer && !this.ocupada(Vaga.PRINCIPAL)) {
			this.contagem.revelacoes++;
			out.add(new Pedido(Tipo.REVELACAO, Vaga.PRINCIPAL, Papel.REVELACAO, 0F, 0, 0.0, "a revelação da 1ª noite"));
		} else {
			this.contagem.revelacoesPuladas++;
		}
	}

	private void sinais(int r, List<Pedido> out) {
		List<Sinal> l = this.plano.sinais;
		while (this.proxSinal < l.size() && l.get(this.proxSinal).relogio() <= r) {
			Sinal s = l.get(this.proxSinal++);
			if (r - s.relogio() > ATRASO_MAXIMO) {
				this.contagem.sinaisPulados++;
				continue;
			}
			boolean falso = s.falso() || this.graca;
			if (falso && this.ultimoFalso != PlanoDaNoite.SEM && r - this.ultimoFalso < FALSO_ENTRE_MIN) {
				this.contagem.sinaisPulados++;
				continue;
			}
			if (falso) {
				this.ultimoFalso = r;
				this.contagem.falsos++;
			}
			this.contagem.sinais++;
			out.add(Pedido.de(falso ? Tipo.SINAL_FALSO : Tipo.SINAL, s.de()));
		}
	}

	private void vultos(int r, boolean podeNascer, List<Pedido> out) {
		int[] vs = this.plano.vultos;
		while (this.proxVulto < vs.length && vs[this.proxVulto] <= r) {
			int t = vs[this.proxVulto++];
			if (r - t > ATRASO_MAXIMO || !podeNascer || this.ocupada(Vaga.PRINCIPAL) || r > JanelaDaNoite.CACADAS_FIM) {
				this.contagem.vultosPulados++;
				continue;
			}
			this.contagem.vultos++;
			out.add(new Pedido(Tipo.VULTO, Vaga.PRINCIPAL, Papel.VULTO, 0F, 0, 0.0, "o vulto"));
		}
	}

	/** O começo da caçada de ensino da N1 (o plano): o aviso. O resto é o caminho de toda vaga ({@link #progredir}). */
	private void ensino(int r, boolean podeNascer, List<Pedido> out) {
		Cacada c = this.plano.ensino;
		int i = Vaga.PRINCIPAL.ordinal();
		if (c == null || this.ensinoFeito || this.estado[i] != Estado.LIVRE) {
			return;
		}
		if (podeNascer && r >= c.comecoDoAviso() && r <= JanelaDaNoite.CACADAS_FIM && !this.vistas[i].viva()) {
			this.iniciarAviso(i, Papel.ENSINO, Math.max(c.nascer(), r + AVISO_MIN), c.comMedo(), r, out, "o aviso do ensino: o som longe");
		}
	}

	/** O começo de uma caçadora do plano: o aviso (com o teto do grupo). */
	private void cacada(Cacada c, Olhar o, int r, boolean podeNascer, List<Pedido> out) {
		int i = c.vaga();
		if (this.estado[i] != Estado.LIVRE || !podeNascer || r < c.comecoDoAviso() || r > JanelaDaNoite.CACADAS_FIM || this.vistas[i].viva()) {
			return;
		}
		if (o.cacadorasDoGrupo() >= o.tetoDoGrupo()) {
			if (!this.adiada[i]) {
				this.adiada[i] = true;
				this.contagem.adiadasPeloGrupo++;
			}
			return;
		}
		this.iniciarAviso(i, Papel.CACADORA, Math.max(c.nascer(), r + AVISO_MIN), c.comMedo(), r, out, "o aviso da caçada: o som longe");
	}

	/** O começo da espreitadora (N5+): nasce sem aviso, para rondar. */
	private void espreita(int r, boolean podeNascer, List<Pedido> out) {
		int i = Vaga.ESPREITA.ordinal();
		if (this.plano.espreita == PlanoDaNoite.SEM || this.estado[i] != Estado.LIVRE) {
			return;
		}
		if (podeNascer && r >= this.plano.espreita && r <= JanelaDaNoite.CACADAS_FIM && !this.vistas[i].viva()) {
			this.papel[i] = Papel.ESPREITADORA;
			this.pedirNascer(i, r, out);
		}
	}

	/**
	 * O caminho de toda vaga, depois de começada: o aviso vira o nascer; sem lugar em 15 s, o nascer de novo; a caçadora ativa recebe a pista
	 * dosada; a que sumiu do mundo volta depois do intervalo (a caçadora com o aviso curto; a espreitadora direto). Antes das 13.000 (a volta
	 * do relógio para o crepúsculo) e depois de 22.500, nada nasce.
	 */
	private void progredir(int i, int r, boolean podeNascer, List<Pedido> out) {
		switch (this.estado[i]) {
			case AVISO -> {
				if (r >= this.ate[i] && podeNascer && r <= JanelaDaNoite.CACADAS_FIM) {
					if (r >= JanelaDaNoite.CACADAS_INICIO) {
						this.pedirNascer(i, r, out);
					} else {
						this.esperarAsCacadas(i, true);
					}
				} else if (r > JanelaDaNoite.CACADAS_FIM) {
					this.desistir(i, r);
				}
			}
			case NASCENDO -> {
				if (r >= this.ate[i]) {
					if (r > JanelaDaNoite.CACADAS_FIM || !podeNascer) {
						this.desistir(i, r);
					} else if (r < JanelaDaNoite.CACADAS_INICIO) {
						this.esperarAsCacadas(i, false);
					} else {
						this.pedirNascer(i, r, out);
					}
				}
			}
			case ATIVA -> {
				if (this.papel[i] == Papel.CACADORA) {
					this.pista(i, r, out);
				} else if (this.papel[i] == Papel.ENSINO && !this.contato[i]) {
					// a de ensino SABE onde ele está até o contato (o A-11d, 22/11/2026, junto da linha do chão do LugarDeNascer.doEnsino):
					// a pista exata a cada segundo, como a revelação sabe onde ele olha; a perdida não fica só com a pista da hora da perda
					out.add(new Pedido(Tipo.PISTA, Vaga.da(i), Papel.ENSINO, 0F, 0, 0.0, "o ensino sabe onde ele está, até o contato"));
				}
			}
			case AUSENTE -> {
				if (podeNascer && r >= this.ate[i] && r >= JanelaDaNoite.CACADAS_INICIO && r <= JanelaDaNoite.CACADAS_FIM) {
					if (this.papel[i] == Papel.ESPREITADORA) {
						this.pedirNascer(i, r, out);
					} else {
						this.estado[i] = Estado.AVISO;
						this.ate[i] = r + REAVISO;
						this.desde[i] = r;
						this.medoDoAviso[i] = false;
						this.medoAvisoAte[i] = PlanoDaNoite.SEM;
						this.contagem.reavisos++;
						out.add(new Pedido(Tipo.REAVISO, Vaga.da(i), this.papel[i], 0F, REAVISO, 0.0, "a volta: o som longe"));
					}
				}
			}
			default -> {
			}
		}
	}

	/**
	 * A volta do relógio para o crepúsculo (12.600 a 12.999, ainda a noite aberta) com o prazo vencido (a 3ª reverificação, 21/11/2026):
	 * nada nasce antes das 13.000. O aviso que ainda cabe nos 12 s espera e ela nasce às 13.000; o que não cabe, e o nascer que não achou
	 * lugar, esperam ausentes, e às 13.000 vem o reaviso curto (5 s, a V5-09) e o nascer (a espreitadora, direto).
	 */
	private void esperarAsCacadas(int i, boolean noAviso) {
		if (!noAviso || !cabeAteAsCacadas(this.desde[i])) {
			this.estado[i] = Estado.AUSENTE;
		}
		this.ate[i] = JanelaDaNoite.CACADAS_INICIO;
	}

	/** Sem lugar nem tempo: a vaga encerra a noite (o ensino conta como feito). */
	private void desistir(int i, int r) {
		if (r > JanelaDaNoite.CACADAS_FIM) {
			this.guardarOFim(i, JanelaDaNoite.CACADAS_FIM + 1);
		}
		this.estado[i] = Estado.ENCERRADA;
		if (this.papel[i] == Papel.ENSINO) {
			this.ensinoFeito = true;
		}
	}

	/** Guarda o estado da vaga que o relógio encerra, para a volta do relógio (fora da graça; a de ensino não volta). */
	private void guardarOFim(int i, int voltaAbaixoDe) {
		if (!this.graca && this.papel[i] != Papel.ENSINO) {
			this.antesDoFim[i] = this.estado[i];
			this.voltaAbaixoDe[i] = voltaAbaixoDe;
		}
	}

	/**
	 * A volta do relógio que tira a noite do fim (a 3ª reverificação, 21/11/2026: antes, as vagas que o amanhecer ou a desistência depois das
	 * 22.500 encerraram ficavam encerradas, e a noite seguia minutos sem caçada): fora da graça, a vaga que estava livre volta livre (a caçada
	 * do plano começa na hora dela), e a que estava em uso volta ausente, pelo reaviso curto depois do intervalo de sempre (a que ainda está
	 * no mundo, a meio de se enterrar, fica como estava).
	 */
	private void reabrirNaVolta(int r) {
		for (int i = 0; i < this.n; i++) {
			Estado antes = this.antesDoFim[i];
			if (antes == null || this.graca || this.estado[i] != Estado.ENCERRADA || r >= this.voltaAbaixoDe[i]) {
				continue;
			}
			this.antesDoFim[i] = null;
			if (antes == Estado.LIVRE || this.vistas[i].viva()) {
				this.estado[i] = antes;
			} else {
				this.estado[i] = Estado.AUSENTE;
				this.ate[i] = r + this.intervalo(VOLTA_MIN, VOLTA_MAX);
			}
		}
	}

	/** O fim da caçada de ensino (a do plano da N1 ou a forçada): a vista quebrada ≥ 4 s a ≥ 12 blocos, ou o tempo; ela se enterra. */
	private void fimDoEnsino(int r, List<Pedido> out) {
		int i = Vaga.PRINCIPAL.ordinal();
		if (this.papel[i] != Papel.ENSINO || this.estado[i] != Estado.ATIVA) {
			return;
		}
		VagaVista vv = this.vistas[i];
		// ela nasce fora da vista (de propósito): o "quebrar a vista" só conta depois de ela o ter visto ou chegado a < 16 (a rodada 2 da V5,
		// 20/11/2026: sem isso, o ensino acabava 4 s depois de nascer, ainda saindo da terra)
		if (vv.linhaLivre() || vv.distancia() < CHEGOU) {
			this.ensinoViu = true;
		}
		if (this.ensinoViu && vv.distancia() >= ENSINO_LONGE && !vv.linhaLivre()) {
			this.vistaQuebrada += SEGUNDO;
		} else {
			this.vistaQuebrada = 0;
		}
		boolean quebrou = this.vistaQuebrada >= ENSINO_VISTA_QUEBRADA;
		if (quebrou || r >= this.ensinoAte) {
			this.estado[i] = Estado.ENCERRADA;
			this.ensinoFeito = true;
			this.contagem.ensinos++;
			this.contagem.enterros++;
			out.add(new Pedido(Tipo.ENTERRAR, Vaga.PRINCIPAL, Papel.ENSINO, 0F, 0, 0.0,
					quebrou ? "o fim do ensino: a vista quebrada" : "o fim do ensino: o tempo"));
		}
	}

	/**
	 * Força uma caçada agora (o {@code /dd criatura encenar caca|ensino}): a vaga entra no aviso curto, com o Medo, e segue o caminho de
	 * sempre (o nascer, a pista, o fim do ensino). Devolve o pedido do aviso (o som longe), ou nada se a vaga está em uso.
	 */
	public List<Pedido> forcar(Vaga v, Papel p, int r) {
		List<Pedido> out = new ArrayList<>();
		int i = v.ordinal();
		if (this.ocupada(v) || this.graca) {
			return out;
		}
		if (p == Papel.ENSINO) {
			this.ensinoFeito = false;
		}
		this.iniciarAviso(i, p, r + AVISO_MIN, true, r, out, "forçada pelo /dd criatura encenar");
		for (Pedido x : out) {
			this.razao(r, x);
		}
		return out;
	}

	/** Os 15 a 25 s do ensino (os do plano; o ensino forçado fora da N1, a média). */
	private int duraDoEnsino() {
		return this.plano.ensinoDura > 0 ? this.plano.ensinoDura : (ENSINO_DURA_MIN + ENSINO_DURA_MAX) / 2;
	}

	/**
	 * Adota a criatura viva de uma vaga (a mente refeita no meio da noite pelo {@code /dd criatura noite}): a vaga fica ATIVA com o papel
	 * dela, e o caminho de sempre segue (a pista, a contida, o fim do ensino).
	 */
	public void adotar(Vaga v, Papel p, int r) {
		int i = v.ordinal();
		this.estado[i] = Estado.ATIVA;
		this.papel[i] = p;
		this.desde[i] = r;
		// a de ensino adotada também conta do contato (o teto até lá; a conferência da 7ª onda)
		this.contato[i] = p != Papel.ENSINO;
		this.pistaEm[i] = 0;
		this.silenciosa[i] = v.cacadora() && this.qualSilenciosa.test(v);
		this.medoDaCacada[i] = this.medoDoPlano(i, p) && !this.silenciosa[i];
		if (p == Papel.ENSINO) {
			this.ensinoAte = r + ENSINO_TETO;
			this.ensinoViu = true;
		}
	}

	/**
	 * Para o GameTest do poço (a 10ª onda): a vaga espera o nascer com o papel dado, como depois do pedido de nascer, com o prazo de 2 buscas
	 * (o GameTest tem o doMobSpawning desligado: a mente não pede o nascer, e o GameTest pede as buscas).
	 */
	public void esperarONascer(Vaga v, Papel p, int r) {
		int i = v.ordinal();
		this.estado[i] = Estado.NASCENDO;
		this.papel[i] = p;
		this.ate[i] = r + 2 * NASCER_ESPERA;
	}

	/** O sorteio do plano para o Medo da vaga (o do aviso, ~80%). */
	private boolean medoDoPlano(int i, Papel p) {
		if (p == Papel.ENSINO) {
			return this.plano.ensino != null && this.plano.ensino.comMedo();
		}
		for (Cacada c : this.plano.cacadas) {
			if (c.vaga() == i) {
				return c.comMedo();
			}
		}
		return false;
	}

	/**
	 * O relógio VOLTOU {@code delta} tiques DENTRO da noite aberta (o /time set; a conta fica, a V5-AA-18): os prazos da mente andam junto
	 * com ele, e o que faltava de cada um fica (a 2ª reverificação, 21/11/2026, D9: com os prazos na hora velha, a de aviso nascia minutos
	 * depois do aviso, sem aviso novo, e a de ensino caçava minutos). Andam: o aviso e o nascer (o {@code ate}), a volta da ausente, a pista,
	 * o fim do ensino, o Medo segurado, o presságio, a queda do vento, os intervalos (o último alarme falso, a última queda, as esperas da
	 * intensidade e da Escuridão) e a hora em que cada uma ficou ativa. O plano não muda: o que já passou não se repete (os índices), e o que
	 * ainda vem chega na hora dele. No passo seguinte (a 3ª reverificação): a volta para o crepúsculo não põe criatura antes das 13.000
	 * ({@link #esperarAsCacadas}), e a volta que sai do fim devolve as vagas que o relógio encerrou ({@link #reabrirNaVolta}).
	 */
	public void relogioVoltou(int delta) {
		if (delta <= 0) {
			return;
		}
		for (int i = 0; i < this.n; i++) {
			this.ate[i] -= delta;
			this.desde[i] -= delta;
			if (this.pistaEm[i] != 0) {
				this.pistaEm[i] = Math.max(1, this.pistaEm[i] - delta);
			}
			this.medoAvisoAte[i] = antes(this.medoAvisoAte[i], delta);
		}
		this.ensinoAte = antes(this.ensinoAte, delta);
		this.ultimoFalso = antes(this.ultimoFalso, delta);
		this.ultimaQueda = antes(this.ultimaQueda, delta);
		this.vistaCooldown -= delta;
		this.quaseCooldown -= delta;
		this.escuridaoCooldown -= delta;
		this.medoSegurarAte = antes(this.medoSegurarAte, delta);
		this.pressagioAte = antes(this.pressagioAte, delta);
		this.quedaAte = antes(this.quedaAte, delta);
		this.ultimoRelogio = antes(this.ultimoRelogio, delta);
	}

	/** O prazo {@code delta} tiques antes (o "sem prazo" fica). */
	private static int antes(int prazo, int delta) {
		return prazo == PlanoDaNoite.SEM ? prazo : prazo - delta;
	}

	/**
	 * A que sumiu do mundo no meio de um tempo dela (a SUMIDA da V4, o atordoado: o chunk descarregou) volta quando o tempo dela acabaria, e
	 * não depois do intervalo de sempre.
	 */
	public void voltarEm(Vaga v, int relogio) {
		int i = v.ordinal();
		if (this.estado[i] == Estado.AUSENTE) {
			this.ate[i] = relogio;
		}
	}

	/** A pista dosada: a que procura recebe a região depois do intervalo, renovada enquanto procura. */
	private void pista(int i, int r, List<Pedido> out) {
		if (this.contida[i]) {
			return;
		}
		VagaVista vv = this.vistas[i];
		if (vv.fase() == Fase.PROCURA) {
			if (this.pistaEm[i] == 0) {
				this.pistaEm[i] = r + this.intervalo(PISTA_INTERVALO_MIN, PISTA_INTERVALO_MAX);
			} else if (r >= this.pistaEm[i]) {
				double raio = this.raioDaPista();
				this.pistaEm[i] = r + this.sorte.entre(PISTA_RENOVA_MIN, PISTA_RENOVA_MAX);
				this.contagem.pistas++;
				out.add(new Pedido(Tipo.PISTA, Vaga.da(i), this.papel[i], 0F, 0, raio,
						String.format(Locale.ROOT, "a pista a %.0f blocos (intensidade %.0f)", raio, this.intensidade)));
			}
		} else {
			this.pistaEm[i] = 0;
		}
	}

	/** As duas caçadoras nunca a &lt; 24 do jogador juntas (da N8): a mais longe fica contida, com a pista a 28 a 40. */
	private void contida(int r, List<Pedido> out) {
		if (this.plano.degrau < CONTIDA_DESDE) {
			return;
		}
		int perto = -1;
		int outra = -1;
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			if (!v.cacadora() || this.estado[i] != Estado.ATIVA || this.contida[i]) {
				continue;
			}
			VagaVista vv = this.vistas[i];
			if (vv.viva() && vv.fase() == Fase.CACA && vv.comAlvoNele() && vv.distancia() < CONTIDA_PERTO) {
				if (perto < 0 || vv.distancia() < this.vistas[perto].distancia()) {
					outra = perto;
					perto = i;
				} else if (outra < 0 || vv.distancia() < this.vistas[outra].distancia()) {
					outra = i;
				}
			}
		}
		if (perto >= 0 && outra >= 0) {
			this.contida[outra] = true;
			this.contagem.contidas++;
			double raio = this.sorte.entre(CONTIDA_PISTA_PERTO, CONTIDA_PISTA_LONGE);
			out.add(new Pedido(Tipo.CONTER, Vaga.da(outra), this.papel[outra], 0F, 0, raio, "as duas a < 24: a mais longe espera"));
		}
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			if (!this.contida[i]) {
				continue;
			}
			boolean outraPerto = false;
			for (Vaga w : Vaga.TODAS) {
				int j = w.ordinal();
				VagaVista vw = this.vistas[j];
				if (j != i && w.cacadora() && !this.contida[j] && this.estado[j] == Estado.ATIVA && vw.viva() && vw.fase() == Fase.CACA
						&& vw.distancia() < CONTIDA_PERTO) {
					outraPerto = true;
				}
			}
			if (!outraPerto || this.estado[i] != Estado.ATIVA) {
				this.contida[i] = false;
				out.add(new Pedido(Tipo.SOLTAR, v, this.papel[i], 0F, 0, 0.0, "a outra se afastou: volta a caçar"));
			}
		}
	}

	// ---------------------------------------------------------------- a intensidade, o Medo, a Escuridão, o vento

	private void intensidade(Olhar o, int r) {
		float d = INT_POR_VIDA * Math.max(0F, o.vidaPerdida());
		if (o.viuPerto() && r >= this.vistaCooldown) {
			d += INT_VISTA_PERTO;
			this.vistaCooldown = r + INT_VISTA_A_CADA;
		}
		if (this.emCacada()) {
			d += INT_CACADA;
		}
		if (o.quaseGolpe() && r >= this.quaseCooldown) {
			d += INT_QUASE_GOLPE;
			this.quaseCooldown = r + INT_QUASE_A_CADA;
		}
		if (!this.algumaPerto(INT_LONGE)) {
			d += INT_SEM_CRIATURA;
		}
		this.intensidade = Math.max(0F, Math.min(INTENSIDADE_MAX, this.intensidade + d));
	}

	/** Alguma caçadora viva caça o jogador agora (na CACA, com o alvo nele)? */
	public boolean emCacada() {
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			VagaVista vv = this.vistas[i];
			if (v.cacadora() && this.estado[i] == Estado.ATIVA && vv.viva() && vv.fase() == Fase.CACA && vv.comAlvoNele()) {
				return true;
			}
		}
		return false;
	}

	private boolean algumaPerto(double d) {
		for (VagaVista vv : this.vistas) {
			if (vv.viva() && vv.distancia() < d) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Uma caçadora ativa a &lt; {@code d} que dá o vento da caçada: só a vaga que tirou o Medo do aviso (as ~80% do plano: o vento não vira
	 * radar, a Q40 no padrão) e nunca a silenciosa (a revisão independente, 21/11/2026).
	 */
	private boolean cacadoraComVentoPerto(double d) {
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			VagaVista vv = this.vistas[i];
			if (v.cacadora() && this.estado[i] == Estado.ATIVA && vv.viva() && vv.distancia() < d && this.medoDaCacada[i] && !this.silenciosa[i]
					&& !vv.silenciosa()) {
				return true;
			}
		}
		return false;
	}

	private boolean cacadoraEmUso() {
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			Estado e = this.estado[i];
			if (v.cacadora() && (e == Estado.AVISO || e == Estado.NASCENDO || e == Estado.ATIVA)) {
				return true;
			}
		}
		return false;
	}

	private void quedas(int r, List<Pedido> out) {
		List<Queda> l = this.plano.quedas;
		while (this.proxQueda < l.size() && l.get(this.proxQueda).relogio() <= r) {
			Queda q = l.get(this.proxQueda++);
			if (r - q.relogio() > ATRASO_MAXIMO || this.cacadoraEmUso() || this.graca
					|| (this.ultimaQueda != PlanoDaNoite.SEM && r - this.ultimaQueda < QUEDAS_ENTRE)) {
				this.contagem.quedasPuladas++;
				continue;
			}
			this.ultimaQueda = r;
			this.quedaAte = r + q.tiques();
			this.contagem.quedas++;
			out.add(new Pedido(Tipo.QUEDA_DO_VENTO, null, null, MEDO_QUEDA, q.tiques(), 0.0, "o vento cai sem caçada"));
		}
	}

	private void medo(int r, List<Pedido> out) {
		float desejado = 0F;
		int segura = 0;
		String porque = null;
		for (int i = 0; i < this.n; i++) {
			Estado e = this.estado[i];
			if (this.medoDoAviso[i] && this.medoAvisoAte[i] != PlanoDaNoite.SEM && r < this.medoAvisoAte[i]
					&& (e == Estado.AVISO || e == Estado.NASCENDO || e == Estado.ATIVA) && MEDO_AVISO > desejado) {
				desejado = MEDO_AVISO;
				segura = this.medoAvisoAte[i] - r;
				porque = "o aviso: o vento cai";
			}
		}
		if (this.pressagioAte != PlanoDaNoite.SEM && r < this.pressagioAte && MEDO_PRESSAGIO > desejado) {
			desejado = MEDO_PRESSAGIO;
			segura = this.pressagioAte - r;
			porque = "o presságio";
		}
		if (this.quedaAte != PlanoDaNoite.SEM && r < this.quedaAte && MEDO_QUEDA > desejado) {
			desejado = MEDO_QUEDA;
			segura = this.quedaAte - r;
			porque = "a queda do vento";
		}
		boolean daCacada = false;
		if (this.cacadoraComVentoPerto(INT_LONGE)) {
			float c = MEDO_CACADA_BASE + MEDO_CACADA_INTENSIDADE * this.intensidade / INTENSIDADE_MAX;
			if (c > desejado) {
				desejado = c;
				segura = MEDO_CACADA_SEGURA;
				porque = "a caçada";
				daCacada = true;
			}
		}
		if (desejado > 0F && desejado >= this.medoNoCliente(r) + MEDO_SUBIDA) {
			this.medoEnviado = desejado;
			this.medoSegurarAte = r + segura;
			this.contagem.medos++;
			if (daCacada) {
				this.contagem.medosDaCacada++;
			}
			out.add(new Pedido(Tipo.MEDO, null, null, desejado, segura, 0.0, porque));
		}
	}

	/** O nível que o cliente tem agora, pela conta dele: segura o tempo pedido e cai à metade a cada meia-vida ({@code Medo}). */
	public float medoNoCliente(int r) {
		if (this.medoSegurarAte == PlanoDaNoite.SEM) {
			return 0F;
		}
		if (r <= this.medoSegurarAte) {
			return this.medoEnviado;
		}
		double v = this.medoEnviado * Math.pow(0.5, (r - this.medoSegurarAte) / (double) Medo.MEIA_VIDA_TIQUES);
		return v < Medo.PISO ? 0F : (float) v;
	}

	/**
	 * O silêncio do susto (a J3, 26/11/2026): o diretor mandou o Medo {@code nivel} segurado por {@code tiques} fora do passo da mente
	 * ({@code DiretorDaNoite.silencioDoSusto}). O cliente TROCA o nível dele pelo recebido ({@code MedoNoCliente.receber}), então a conta
	 * do cliente passa a ser exatamente essa; a mente só manda na subida ({@link #medoNoCliente} + a subida) e não põe um nível menor por cima
	 * do silêncio.
	 */
	public void medoDoSusto(int r, float nivel, int tiques) {
		this.medoEnviado = nivel;
		this.medoSegurarAte = r + Math.max(0, tiques);
	}

	/** Os pulsos de Escuridão: só no auge (a intensidade ≥ 85 e a caçadora já chegou, a ≤ 12), nunca como aviso de aproximação. */
	private void escuridao(int r, List<Pedido> out) {
		if (this.intensidade < ESCURIDAO_INTENSIDADE || r < this.escuridaoCooldown) {
			return;
		}
		for (Vaga v : Vaga.TODAS) {
			int i = v.ordinal();
			VagaVista vv = this.vistas[i];
			if (v.cacadora() && this.estado[i] == Estado.ATIVA && this.contato[i] && vv.viva() && vv.fase() == Fase.CACA
					&& vv.distancia() <= ESCURIDAO_PERTO) {
				int tiques = this.sorte.entre(ESCURIDAO_MIN, ESCURIDAO_MAX);
				this.escuridaoCooldown = r + ESCURIDAO_ENTRE;
				this.contagem.escuridoes++;
				out.add(new Pedido(Tipo.ESCURIDAO, v, this.papel[i], 0F, tiques, 0.0, "o auge"));
				return;
			}
		}
	}

	// ---------------------------------------------------------------- as contas

	/** Um intervalo dosado: de a a b × (1 + intensidade/100). */
	int intervalo(int a, int b) {
		return (int) Math.round(this.sorte.entre(a, b) * (1.0 + this.intensidade / INTENSIDADE_MAX));
	}

	/** O raio da pista agora: de 12 (intensidade 0) a 24 (intensidade 100). */
	public double raioDaPista() {
		return raioDaPista(this.intensidade);
	}

	public static double raioDaPista(float intensidade) {
		return PISTA_PERTO + (PISTA_LONGE - PISTA_PERTO) * Math.max(0F, Math.min(INTENSIDADE_MAX, intensidade)) / INTENSIDADE_MAX;
	}

	private void razao(int r, Pedido p) {
		this.razoes[this.razaoN++ % this.razoes.length] = String.format(Locale.ROOT, "%d: %s%s (%s)", r, p.tipo().name().toLowerCase(Locale.ROOT),
				p.vaga() != null ? " " + p.vaga().name().toLowerCase(Locale.ROOT) : "", p.porque());
	}

	/** As últimas decisões, da mais velha à mais nova. */
	public List<String> razoes() {
		List<String> l = new ArrayList<>();
		for (int k = 0; k < this.razoes.length; k++) {
			String s = this.razoes[(this.razaoN + k) % this.razoes.length];
			if (s != null) {
				l.add(s);
			}
		}
		return l;
	}

	public Estado estado(Vaga v) {
		return this.estado[v.ordinal()];
	}

	/** O prazo da vaga no relógio do dia (o fim do aviso, a hora de nascer de novo, a volta da ausente): o GameTest confere a volta. */
	public int prazo(Vaga v) {
		return this.ate[v.ordinal()];
	}

	public Papel papel(Vaga v) {
		return this.papel[v.ordinal()];
	}

	public boolean contida(Vaga v) {
		return this.contida[v.ordinal()];
	}

	public float intensidade() {
		return this.intensidade;
	}

	/** Para o teste: põe a intensidade. */
	void definirIntensidade(float i) {
		this.intensidade = Math.max(0F, Math.min(INTENSIDADE_MAX, i));
	}

	public boolean graca() {
		return this.graca;
	}

	public int tiquesDeCacada() {
		return this.tiquesDeCacada;
	}

	public boolean luzNaCacada() {
		return this.luzNaCacada;
	}

	/** A revelação desta noite já passou (feita ou pulada): a mente refeita não a repete. */
	public boolean revelacaoFeita() {
		return this.revelacaoFeita;
	}

	/** O ensino desta noite já aconteceu: acabou, ou a criatura dele já nasceu (a mente refeita não o recomeça). */
	public boolean ensinoFeito() {
		int i = Vaga.PRINCIPAL.ordinal();
		return this.ensinoFeito || (this.papel[i] == Papel.ENSINO && this.estado[i] == Estado.ATIVA);
	}

	public int ultimoRelogio() {
		return this.ultimoRelogio;
	}
}
