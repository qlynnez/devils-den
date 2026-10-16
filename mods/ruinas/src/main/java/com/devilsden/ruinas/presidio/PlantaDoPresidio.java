package com.devilsden.ruinas.presidio;

import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Roteador;
import com.devilsden.ruinas.presidio.Presidios.Sitio;

/**
 * A PLANTA DE UM PRESÍDIO FORA DA CIDADE (16/10/2026), feita uma vez a partir do sítio (Presidios) e guardada (PresidiosDoMundo): o PRÉDIO
 * (o Predio PRESIDIO do lote inteiro: a cerca de fora, a faixa de segurança, a esplanada com o bloqueio policial e o presídio murado de
 * sempre, PrediosDoPresidio; a Construcao o põe no mundo como todo prédio, pelo Rodovias.plantasPerto, e o mod Decoração mobilia as celas
 * pelo tipo), o ACESSO escolhido (a reta da portaria de fora até a beira da rodovia, com a altura da junção) e o que cada coluna é (chao):
 * o núcleo em H, o acesso e o talude dele, a mistura. Sem explosões (o estrago é o do prédio). Conta pura: o chunk (ObrasDoPresidio) e o mod
 * Carros (NoPresidio) só leem.
 */
public final class PlantaDoPresidio implements Planta {
	/** O acesso de fora: 7 de asfalto, como o da esplanada (PrediosDoPresidio.MEIO_ACESSO), e o talude dele. */
	public static final double MEIO_ACESSO = PrediosDoPresidio.MEIO_ACESSO + 0.5;
	public static final double TALUDE_DO_ACESSO = 6;
	public static final int FOLGA_DO_ACESSO = (int) Math.ceil(MEIO_ACESSO + TALUDE_DO_ACESSO) + 1;

	public enum Chao {
		FORA, MISTURA, NUCLEO, ACESSO, TALUDE
	}

	private final Sitio sitio;
	private final double[] acesso;
	private final Predio predio;

	private PlantaDoPresidio(Sitio s, double[] acesso, Povoados povoados) {
		this.sitio = s;
		this.acesso = acesso;
		long semente = Povoados.mistura(s.semente() ^ (s.x0() * 31L + s.z0() * 131L));
		Estilo estilo = povoados.dado(semente, 9, 311) < 0.7 ? Estilo.CONCRETO : Estilo.REBOCO;
		this.predio = new Predio(Predio.Tipo.PRESIDIO, s.x0(), s.z0(), s.x1(), s.z1(), s.andares(), s.altura(), estilo, s.frente(), s.estado(), semente);
	}

	/**
	 * A planta do sítio: o acesso é o primeiro candidato que não passa perto de 'lotesAEvitar' ({x0, z0, x1, z1}); sem nenhum, null (o
	 * presídio fica sem acesso, como a base: nunca o asfalto por dentro do lote de outro).
	 */
	public static PlantaDoPresidio de(Sitio s, Povoados povoados, List<int[]> lotesAEvitar) {
		double[] escolhido = null;
		for (double[] a : s.acessos()) {
			boolean livre = true;
			for (int[] l : lotesAEvitar) {
				if (cruza(a, l, MEIO_ACESSO + TALUDE_DO_ACESSO)) {
					livre = false;
					break;
				}
			}
			if (livre) {
				escolhido = a;
				break;
			}
		}
		return new PlantaDoPresidio(s, escolhido, povoados);
	}

	/** O acesso {px, pz, kx, kz, jx, jz, ...} (a portaria, a curva, a junção) passa a menos de 'folga' do retângulo l? */
	public static boolean cruza(double[] a, int[] l, double folga) {
		for (int k = 0; k <= 2; k += 2) {
			double comprimento = Math.hypot(a[k + 2] - a[k], a[k + 3] - a[k + 1]);
			int n = (int) Math.ceil(comprimento);
			for (int i = 0; i <= n; i++) {
				double t = n == 0 ? 0 : (double) i / n;
				if (Industrias.distancia(l[0], l[1], l[2], l[3], a[k] + (a[k + 2] - a[k]) * t, a[k + 1] + (a[k + 3] - a[k + 1]) * t) < folga) {
					return true;
				}
			}
		}
		return false;
	}

	/** O comprimento do acesso {px, pz, kx, kz, jx, jz, ...}: a saída reta da portaria até a curva, mais a reta da curva até a junção. */
	public static double comprimento(double[] a) {
		return Math.hypot(a[2] - a[0], a[3] - a[1]) + Math.hypot(a[4] - a[2], a[5] - a[3]);
	}

	/** Soma ao alcance a {x0, z0, x1, z1} os três pontos do acesso, com a folga do asfalto e do talude. */
	static void somarAoAlcance(int[] a, double[] t) {
		int f = FOLGA_DO_ACESSO;
		for (int k = 0; k <= 4; k += 2) {
			a[0] = Math.min(a[0], (int) Math.floor(t[k]) - f);
			a[1] = Math.min(a[1], (int) Math.floor(t[k + 1]) - f);
			a[2] = Math.max(a[2], (int) Math.floor(t[k]) + f);
			a[3] = Math.max(a[3], (int) Math.floor(t[k + 1]) + f);
		}
	}

	@Override
	public List<Predio> predios() {
		return List.of(this.predio);
	}

	@Override
	public List<Explosao> explosoes() {
		return List.of();
	}

	public Sitio sitio() {
		return this.sitio;
	}

	/** A metrópole dona do presídio (a farda das viaturas). */
	public Povoado cidade() {
		return this.sitio.cidade();
	}

	/** O prédio do lote inteiro (o Predio PRESIDIO). */
	public Predio predio() {
		return this.predio;
	}

	/** A altura H do núcleo (o piso do prédio). */
	public int altura() {
		return this.sitio.altura();
	}

	/**
	 * O acesso escolhido {px, pz, kx, kz, jx, jz, semente do trecho, estação, altura da junção} (a portaria de fora, a curva, a junção na
	 * beira da rodovia), ou null (o presídio sem acesso).
	 */
	public double[] acesso() {
		return this.acesso;
	}

	public int alturaDaJuncao() {
		return this.acesso == null ? this.altura() : (int) this.acesso[8];
	}

	/** O que o presídio mexe {x0, z0, x1, z1}: o núcleo com a mistura e o acesso escolhido com o talude. */
	public int[] alcance() {
		Sitio s = this.sitio;
		int[] a = {s.x0() - Presidios.MISTURA, s.z0() - Presidios.MISTURA, s.x1() + Presidios.MISTURA, s.z1() + Presidios.MISTURA};
		if (this.acesso != null) {
			somarAoAlcance(a, this.acesso);
		}
		return a;
	}

	/** O que a coluna é. */
	public Chao chao(int x, int z) {
		if (this.sitio.noNucleo(x, z)) {
			return Chao.NUCLEO;
		}
		double d = this.distanciaAoAcesso(x + 0.5, z + 0.5);
		if (d <= MEIO_ACESSO) {
			return Chao.ACESSO;
		}
		if (d <= MEIO_ACESSO + TALUDE_DO_ACESSO) {
			return Chao.TALUDE;
		}
		if (this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5) <= Presidios.MISTURA) {
			return Chao.MISTURA;
		}
		return Chao.FORA;
	}

	public double distanciaAoAcesso(double px, double pz) {
		double[] a = this.acesso;
		if (a == null) {
			return Double.MAX_VALUE;
		}
		return Math.min(Roteador.distanciaAoSegmento(px, pz, a[0], a[1], a[2], a[3]), Roteador.distanciaAoSegmento(px, pz, a[2], a[3], a[4], a[5]));
	}

	/**
	 * A altura do asfalto do acesso no ponto contínuo: de H na portaria de fora até a da junção, em rampa pelo comprimento (a saída reta e
	 * a reta até a rodovia), no trecho mais perto do ponto.
	 */
	public int alturaDoAcesso(double px, double pz) {
		double[] a = this.acesso;
		if (a == null) {
			return this.altura();
		}
		double l1 = Math.hypot(a[2] - a[0], a[3] - a[1]);
		double total = comprimento(a);
		boolean noPrimeiro = Roteador.distanciaAoSegmento(px, pz, a[0], a[1], a[2], a[3]) <= Roteador.distanciaAoSegmento(px, pz, a[2], a[3], a[4], a[5]);
		int k = noPrimeiro ? 0 : 2;
		double dx = a[k + 2] - a[k];
		double dz = a[k + 3] - a[k + 1];
		double l2 = dx * dx + dz * dz;
		double t = l2 < 1e-9 ? 0 : Math.max(0, Math.min(1, ((px - a[k]) * dx + (pz - a[k + 1]) * dz) / l2));
		double ao = noPrimeiro ? t * l1 : l1 + t * Math.sqrt(l2);
		double u = total < 1e-9 ? 0 : ao / total;
		return (int) Math.round(this.altura() + (this.alturaDaJuncao() - this.altura()) * u);
	}

	/** O y do topo do chão da coluna, dado o natural: H no núcleo; o acesso, o talude e a mistura voltando ao natural. */
	public int alvo(int x, int z, int natural) {
		switch (this.chao(x, z)) {
			case FORA -> {
				return natural;
			}
			case NUCLEO -> {
				return this.altura();
			}
			case ACESSO -> {
				return this.alturaDoAcesso(x + 0.5, z + 0.5);
			}
			case TALUDE -> {
				double d = this.distanciaAoAcesso(x + 0.5, z + 0.5);
				double t = suave((d - MEIO_ACESSO) / TALUDE_DO_ACESSO);
				int base = this.alturaDoAcesso(x + 0.5, z + 0.5);
				double fora = this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5);
				int alvoDaMistura = fora <= Presidios.MISTURA ? this.misturado(fora, natural) : natural;
				return (int) Math.round(base + (alvoDaMistura - base) * t);
			}
			default -> {
				return this.misturado(this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5), natural);
			}
		}
	}

	private int misturado(double d, int natural) {
		double t = suave(d / Presidios.MISTURA);
		return (int) Math.round(this.altura() + (natural - this.altura()) * t);
	}

	private static double suave(double u) {
		double t = Math.max(0, Math.min(1, u));
		return t * t * (3 - 2 * t);
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "%s: o miolo %d x %d, %d andares, estado %.2f; %s", this.sitio, this.sitio.larguraDoMiolo(), this.sitio.fundoDoMiolo(),
				this.sitio.andares(), this.sitio.estado(), this.acesso == null ? "sem acesso" : String.format(Locale.ROOT,
						"o acesso de %.0f blocos (a junção em y %d)", comprimento(this.acesso), this.alturaDaJuncao()));
	}
}
