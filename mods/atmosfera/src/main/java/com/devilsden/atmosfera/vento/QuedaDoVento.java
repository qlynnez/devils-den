package com.devilsden.atmosfera.vento;

import java.util.Random;

/**
 * A queda do vento (a S2 da Alpha jogável, o pacote 2, 20/11/2026): o quanto TODO o vento (a cama, a gêmea, o assobio e as rajadas)
 * cai agora, em dB, pelo {@code Medo} que o diretor da noite (a V5) manda ao cliente e pelo relógio do dia. Lógica pura.
 * <ul>
 * <li><b>O Medo</b> (o nível {@code m}, de 0 a 1, do {@code MedoNoCliente}, que a S2 só lê): "o vento cai 6 a 12 dB em 2 a 4 s quando o
 * Medo sobe" (o pedido S2). O alvo: 0 abaixo de 0,15; de 0 a 6 dB de 0,15 a 0,4 (a cauda da queda do Medo); de 6 a 12 dB de 0,4 (a
 * caçada perto, sem intensidade) a 0,85 (o aviso da caçada), vezes um fator do evento (0,8 a 1,0) e preso de 6 a 12: dois avisos não
 * caem igual. A cada subida de ≥ 0,05 (um evento novo), o ataque sorteia de 2 a 4 s; a volta é devagar (1,5 dB/s; abaixo de −20 dB,
 * 6 dB/s), seguindo a queda do próprio Medo (a meia-vida de 5 s).</li>
 * <li><b>O presságio da noite pesada:</b> {@code m} ≥ 0,88 no crepúsculo (o relógio de 11.500 a 12.900: nenhuma caçada antes das
 * 13.000, e o diretor manda 0,9 segurado 30 s às 12.000) = o vento morre de todo (o ganho 0) em 3 a 5 s. À noite, o mesmo nível é a
 * caçada perto e intensa: no máximo 12 dB.</li>
 * <li><b>O chamado do crepúsculo</b> (o som longe da V6, ~60 s antes das 13.000, às 11.800): "o vento abre espaço": a calmaria do
 * entardecer cai de 4 a 8 dB a partir de 11.740, fica 6 a 10 s e volta em 5 s; a profundidade e a duração mudam por dia. O diretor não
 * manda o Medo no chamado: a calmaria é pelo relógio.</li>
 * </ul>
 * Os sinais do diretor (a V5, o {@code ParametrosDaNoite}, 20/11/2026): 0,85 no aviso (em ~80% das caçadas; nunca na silenciosa), 0,9 por
 * 30 s no presságio, 0,7 por 4 a 8 s na queda sem caçada (≤ 1 a cada 3 min), 0,4 + 0,6 × a intensidade/100 na caçada a menos de 32 blocos
 * SÓ nas ~80% que tiraram o Medo do aviso, e NUNCA na silenciosa (a V5-p1, a revisão independente de 21/11/2026: o
 * {@code MenteDaNoite.cacadoraComVentoPerto}; o diretor diz qual vaga é a silenciosa antes do aviso). Nas outras ~20% e na silenciosa, o
 * vento não cai na caçada: o "às vezes sem ela, para não virar radar" do pedido S2. Se a V5 mudar as horas do presságio ou do chamado, ou
 * os níveis, as constantes daqui mudam junto (o contrato no doc 23, a 1.9).
 */
public final class QuedaDoVento {
	public static final float SEM_EFEITO = 0.15F;
	public static final float CACADA = 0.4F;
	public static final float AVISO = 0.85F;
	public static final float MIN_DB = 6F;
	public static final float MAX_DB = 12F;
	public static final float SUBIDA = 0.05F;
	public static final int ATAQUE_MIN = 40;
	public static final int ATAQUE_MAX = 80;

	public static final float PRESSAGIO = 0.88F;
	public static final int PRESSAGIO_DE = 11_500;
	public static final int PRESSAGIO_ATE = 12_900;
	public static final float MORTE_DB = 60F;
	public static final int ATAQUE_DA_MORTE_MIN = 60;
	public static final int ATAQUE_DA_MORTE_MAX = 100;

	public static final float VOLTA_DB_POR_S = 1.5F;
	public static final float VOLTA_FUNDA_DB_POR_S = 6F;
	public static final float FUNDO_DB = 20F;

	public static final int CHAMADO = 11_800;
	public static final int CHAMADO_ANTES = 60;
	public static final int CHAMADO_VOLTA = 100;
	public static final float CHAMADO_MIN_DB = 4F;
	public static final float CHAMADO_MAX_DB = 8F;
	public static final int CHAMADO_FICA_MIN = 120;
	public static final int CHAMADO_FICA_MAX = 200;
	static final long SAL_DA_PROFUNDIDADE = 0x2F6B3C1D8A9E4057L;
	static final long SAL_DA_DURACAO = 0x61C88647A1B2C3D5L;

	/** O que manda no alvo agora. */
	public enum Fonte {
		NADA, MEDO, PRESSAGIO, CHAMADO
	}

	private final Random sorte;
	private float queda;
	private float alvo;
	private float nivelDoEvento;
	private float fatorDoEvento = 1F;
	private int ataqueDoEvento = (ATAQUE_MIN + ATAQUE_MAX) / 2;
	private int ataqueDaMorte = (ATAQUE_DA_MORTE_MIN + ATAQUE_DA_MORTE_MAX) / 2;
	private Fonte fonte = Fonte.NADA;
	private int eventos;

	public QuedaDoVento(Random sorte) {
		this.sorte = sorte;
	}

	/** Anda {@code dt} tiques com o Medo {@code medo} e o relógio do dia {@code dayTime}; devolve a queda em dB (0 ou mais). */
	public float avancar(double dt, float medo, long dayTime) {
		float m = Math.max(0F, Math.min(1F, Float.isNaN(medo) ? 0F : medo));
		if (m >= this.nivelDoEvento + SUBIDA) {
			this.nivelDoEvento = m;
			this.fatorDoEvento = 0.8F + 0.2F * this.sorte.nextFloat();
			this.ataqueDoEvento = ATAQUE_MIN + this.sorte.nextInt(ATAQUE_MAX - ATAQUE_MIN + 1);
			this.ataqueDaMorte = ATAQUE_DA_MORTE_MIN + this.sorte.nextInt(ATAQUE_DA_MORTE_MAX - ATAQUE_DA_MORTE_MIN + 1);
			this.eventos++;
		} else if (m < this.nivelDoEvento) {
			this.nivelDoEvento = m;
		}
		int r = HoraDoVento.relogio(dayTime);
		Fonte f;
		float a;
		if (m >= PRESSAGIO && r >= PRESSAGIO_DE && r < PRESSAGIO_ATE) {
			a = MORTE_DB;
			f = Fonte.PRESSAGIO;
		} else {
			a = alvoDoMedo(m, this.fatorDoEvento);
			f = a > 0F ? Fonte.MEDO : Fonte.NADA;
		}
		float c = chamado(dayTime);
		if (c > a) {
			a = c;
			f = Fonte.CHAMADO;
		}
		this.alvo = a;
		this.fonte = f;
		if (dt <= 0) {
			return this.queda;
		}
		if (a > this.queda) {
			float porTique = switch (f) {
				case PRESSAGIO -> MORTE_DB / this.ataqueDaMorte;
				case CHAMADO -> 0.5F;
				default -> Math.max(a / this.ataqueDoEvento, 0.01F);
			};
			this.queda = Math.min(a, this.queda + (float) (porTique * dt));
		} else if (a < this.queda) {
			float porSegundo = this.queda > FUNDO_DB ? VOLTA_FUNDA_DB_POR_S : VOLTA_DB_POR_S;
			this.queda = Math.max(a, this.queda - (float) (porSegundo / 20.0 * dt));
		}
		return this.queda;
	}

	/** O alvo pelo Medo (fora do presságio), em dB. */
	public static float alvoDoMedo(float m, float fatorDoEvento) {
		if (m < SEM_EFEITO) {
			return 0F;
		}
		if (m < CACADA) {
			return MIN_DB * (m - SEM_EFEITO) / (CACADA - SEM_EFEITO);
		}
		float base = MIN_DB + (MAX_DB - MIN_DB) * Math.min(1F, (m - CACADA) / (AVISO - CACADA));
		return Math.max(MIN_DB, Math.min(MAX_DB, base * fatorDoEvento));
	}

	/** A calmaria do chamado do crepúsculo, em dB, pelo relógio (a profundidade e a duração pelo número do dia). */
	public static float chamado(long dayTime) {
		int r = HoraDoVento.relogio(dayTime);
		int inicio = CHAMADO - CHAMADO_ANTES;
		if (r < inicio) {
			return 0F;
		}
		long dia = HoraDoVento.noiteNumero(dayTime);
		float profundidade = CHAMADO_MIN_DB + (float) (RuidoSuave.no(dia, SAL_DA_PROFUNDIDADE) * (CHAMADO_MAX_DB - CHAMADO_MIN_DB));
		int fica = CHAMADO_FICA_MIN + (int) (RuidoSuave.no(dia, SAL_DA_DURACAO) * (CHAMADO_FICA_MAX - CHAMADO_FICA_MIN));
		int fimDoPlato = CHAMADO + fica;
		int fim = fimDoPlato + CHAMADO_VOLTA;
		if (r >= fim) {
			return 0F;
		}
		if (r < CHAMADO) {
			return profundidade * (r - inicio) / CHAMADO_ANTES;
		}
		if (r < fimDoPlato) {
			return profundidade;
		}
		return profundidade * (1F - (r - fimDoPlato) / (float) CHAMADO_VOLTA);
	}

	/** A queda agora, em dB (0 ou mais). */
	public float queda() {
		return this.queda;
	}

	/** O alvo de agora, em dB. */
	public float alvo() {
		return this.alvo;
	}

	/** O ganho linear agora: 10^(−queda/20), e 0 quando o vento morreu (o presságio). */
	public float ganho() {
		if (this.queda >= MORTE_DB - 0.5F) {
			return 0F;
		}
		return (float) Math.pow(10.0, -this.queda / 20.0);
	}

	public Fonte fonte() {
		return this.fonte;
	}

	/** Quantas subidas do Medo (eventos novos) houve. */
	public int eventos() {
		return this.eventos;
	}
}
