package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A PLANTA DE UMA BASE MILITAR (16/10/2026), feita uma vez a partir do sítio (Bases) e guardada (BasesDoMundo): a OBRA do núcleo inteiro
 * (DesenhosDaBase, posta pela Colocada da indústria com a frente para a portaria), o ACESSO escolhido (a reta da portaria até a beira da
 * rodovia, com a altura da junção), o BLOQUEIO MILITAR do acesso (BloqueiosMilitares.noAcesso: sempre, perto da rodovia), o ESTADO, os
 * VEÍCULOS pedidos pelo desenho (no mundo) e os MARCOS (a câmera do dev). E o que cada coluna é (chao): o núcleo, o acesso e o talude
 * dele, a mistura. Conta pura: o chunk (ObrasDaBase) e o mod Carros (NaBase) só leem.
 */
public final class PlantaDaBase {
	public static final double MEIO_ACESSO = 3.5;
	public static final double TALUDE_DO_ACESSO = 6;
	public static final int FOLGA_DO_ACESSO = (int) Math.ceil(MEIO_ACESSO + TALUDE_DO_ACESSO) + 1;
	/** O estado da base (o que sobrou), de ESTADO[0] a ESTADO[1]. */
	static final double[] ESTADO = {0.3, 0.9};
	/** O bloqueio do acesso fica a isto da junção (ou mais perto, no acesso curto). */
	static final double BLOQUEIO_NO_ACESSO = 26;

	public enum Chao {
		FORA, MISTURA, NUCLEO, ACESSO, TALUDE
	}

	/**
	 * Um veículo no mundo: o tipo (o nome do TipoDeCarro; "TRANSPORTE" é o avião, com o comprimento), o meio, o chão (o topo do bloco
	 * debaixo), o rumo do jogo (0 sul, 90 oeste), o grau, a semente e a semente da base (a pintura dela).
	 */
	public record Veiculo(String tipo, double x, double z, double chao, float rumo, int grau, int transporte, long semente) {
	}

	public record Marco(String nome, double x, double z, double y, float rumo) {
	}

	private final Sitio sitio;
	private final double[] acesso;
	private final int alturaDaJuncao;
	private final double estado;
	private final Colocada obra;
	private final DesenhosDaBase.Desenho desenho;
	private final List<Veiculo> veiculos = new ArrayList<>();
	private final List<Marco> marcos = new ArrayList<>();
	private final BloqueiosMilitares.Bloqueio bloqueio;

	private PlantaDaBase(Sitio s, double[] acesso, int alturaDaJuncao, Povoados povoados, List<int[]> lotes, BloqueiosMilitares.Leitura ler) {
		this.sitio = s;
		this.acesso = acesso;
		this.alturaDaJuncao = alturaDaJuncao;
		long semente = s.semente();
		int h = s.altura();
		this.estado = ESTADO[0] + (ESTADO[1] - ESTADO[0]) * povoados.dado(semente, 0, Bases.C_ESTADO);
		// a obra do núcleo inteiro, de frente para a portaria (v = a, da portaria para o fundo)
		int[] r = {s.x0(), s.z0(), s.x1(), s.z1()};
		Frente frente = s.emX() ? (s.portariaNoMenor() ? Frente.OESTE : Frente.LESTE) : (s.portariaNoMenor() ? Frente.NORTE : Frente.SUL);
		int largura = s.porte().largura;
		int comprimento = s.porte().comprimento;
		Colocada prova = new Colocada(new Obra.Pronta(largura, 1, comprimento, new short[largura * comprimento][]), r[0], r[1], h, frente);
		int[] meio = s.noMundo(0, 0);
		int uMeio = prova.local(meio[0], meio[1])[0];
		this.desenho = DesenhosDaBase.desenhar(s.porte(), largura, comprimento, uMeio, Povoados.mistura(semente ^ 0xBA5E_0B4AL), this.estado);
		this.obra = new Colocada(this.desenho.obra(), r[0], r[1], h, frente);
		long sv = Povoados.mistura(semente ^ Bases.C_VEICULOS);
		int i = 0;
		for (DesenhosDaBase.Veiculo v : this.desenho.veiculos()) {
			double[] p = this.obra.mundo(v.u(), v.v());
			float yaw = PlantaDaIndustria.yaw(this.obra.rumo(v.face())) + v.giro();
			this.veiculos.add(new Veiculo(v.tipo(), p[0], p[1], h + 1, yaw, v.grau(), v.transporte(), Povoados.mistura(sv ^ (i + 1) * 0x9E3779B97F4A7C15L)));
			i++;
		}
		float paraAPortaria = PlantaDaIndustria.yaw(this.obra.rumo(0));
		for (DesenhosDaBase.Marco m : this.desenho.marcos()) {
			double[] p = this.obra.mundo(m.u(), m.v());
			this.marcos.add(new Marco(m.nome(), p[0], p[1], h + m.altura(), paraAPortaria));
		}
		// o bloqueio do acesso: perto da junção (na estrada da base)
		if (acesso != null) {
			double[] j = {acesso[2], acesso[3]};
			double[] porta = {acesso[0], acesso[1]};
			double l = Math.hypot(porta[0] - j[0], porta[1] - j[1]);
			double dist = Math.max(14, Math.min(BLOQUEIO_NO_ACESSO, l - 30));
			this.bloqueio = BloqueiosMilitares.noAcesso(s.cidade(), j, porta, dist, Povoados.mistura(semente ^ Bases.C_BLOQUEIO),
					(x, z) -> this.alturaDoAcesso(x, z), ler == null ? null : this.terrenoDoAcesso(ler, lotes));
			this.marcos.add(new Marco("bloqueio", this.bloqueio.x() + 0.5, this.bloqueio.z() + 0.5, this.bloqueio.y() + 1,
					(float) Math.toDegrees(Math.atan2(-(porta[0] - j[0]), porta[1] - j[1]))));
			this.marcos.add(new Marco("acesso", j[0], j[1], alturaDaJuncao + 1, (float) Math.toDegrees(Math.atan2(-(porta[0] - j[0]), porta[1] - j[1]))));
		} else {
			this.bloqueio = null;
		}
	}

	/** A cópia da planta 'p' sem o bloqueio do acesso (semOBloqueio). */
	private PlantaDaBase(PlantaDaBase p) {
		this.sitio = p.sitio;
		this.acesso = p.acesso;
		this.alturaDaJuncao = p.alturaDaJuncao;
		this.estado = p.estado;
		this.obra = p.obra;
		this.desenho = p.desenho;
		this.veiculos.addAll(p.veiculos);
		for (Marco m : p.marcos) {
			if (!m.nome().equals("bloqueio")) {
				this.marcos.add(m);
			}
		}
		this.bloqueio = null;
	}

	/**
	 * A mesma planta SEM o bloqueio do acesso (a regra da J2, 28/11/2026, BasesDoMundo.nasce: o bloqueio que faria o 3º a até 512 não
	 * nasce, e "no acesso da base, a base fica sem o bloqueio dela"): a obra, o acesso (o asfalto e o talude), o estado, os veículos e os
	 * marcos ficam os mesmos; só o bloqueio e o marco dele saem.
	 */
	PlantaDaBase semOBloqueio() {
		return new PlantaDaBase(this);
	}

	/**
	 * O terreno do acampamento do bloqueio do acesso (16/10/2026): o chão da coluna como a planta vai deixar (o alvo, pelo chão cru da
	 * leitura) e o lugar: fora do núcleo (a 4 dele), longe das rodovias (o talude delas), das cidades, dos trilhos e dos lotes a evitar (os
	 * postos e as outras bases).
	 */
	private BloqueiosMilitares.Terreno terrenoDoAcesso(BloqueiosMilitares.Leitura ler, List<int[]> lotes) {
		PlantaDaBase eu = this;
		double longeDaRodovia = com.devilsden.ruinas.povoado.Povoados.Via.RODOVIA.borda + com.devilsden.ruinas.estrada.Estrada.TALUDE + 1;
		double[] a = this.acesso;
		int x0 = (int) Math.floor(Math.min(a[0], a[2])) - 40;
		int z0 = (int) Math.floor(Math.min(a[1], a[3])) - 40;
		int x1 = (int) Math.ceil(Math.max(a[0], a[2])) + 40;
		int z1 = (int) Math.ceil(Math.max(a[1], a[3])) + 40;
		List<com.devilsden.ruinas.povoado.Povoados.Trecho> rodovias = ler.rodoviasPerto(x0, z0, x1, z1, 16);
		return new BloqueiosMilitares.Terreno() {
			@Override
			public int chao(int x, int z) {
				return eu.alvo(x, z, ler.chao(x, z));
			}

			@Override
			public double daVia(int x, int z) {
				return eu.distanciaAoAcesso(x + 0.5, z + 0.5);
			}

			@Override
			public boolean serve(int x, int z) {
				double px = x + 0.5;
				double pz = z + 0.5;
				// a distância ao próprio acesso é do acampamento (daVia: o desenho a BEIRA_DO_ACAMPAMENTO, o anel a ANEL_LONGE_DA_VIA; 17/10/2026)
				if (eu.sitio.distanciaAoNucleo(px, pz) < 4) {
					return false;
				}
				for (com.devilsden.ruinas.povoado.Povoados.Trecho o : rodovias) {
					com.devilsden.ruinas.povoado.Povoados.Posicao pos = Povoados.posicao(o, px, pz);
					if (pos != null && Math.abs(pos.lado()) < longeDaRodovia) {
						return false;
					}
				}
				for (int[] l : lotes) {
					if (Industrias.distancia(l[0], l[1], l[2], l[3], px, pz) < 3) {
						return false;
					}
				}
				for (com.devilsden.ruinas.povoado.Povoados.Povoado o : ler.cidadesPerto(px, pz)) {
					if (o.distancia(px, pz) < o.raio() + 30) {
						return false;
					}
				}
				return !ler.trilhoPerto(px, pz, BloqueiosMilitares.LONGE_DO_TRILHO);
			}
		};
	}

	/** A planta do sítio sem o acampamento do bloqueio do acesso (os testes de antes). */
	public static PlantaDaBase de(Sitio s, Povoados povoados, List<int[]> lotesAEvitar, ToIntFunction<double[]> alturaDaJuncao) {
		return de(s, povoados, lotesAEvitar, alturaDaJuncao, null);
	}

	/**
	 * A planta do sítio: o acesso é o primeiro candidato que não passa perto de 'lotesAEvitar' ({x0, z0, x1, z1}); a leitura do mundo (o
	 * chão cru, as rodovias, as cidades, os trilhos) dá o lugar do acampamento do bloqueio do acesso (null: sem acampamento).
	 */
	public static PlantaDaBase de(Sitio s, Povoados povoados, List<int[]> lotesAEvitar, ToIntFunction<double[]> alturaDaJuncao,
			BloqueiosMilitares.Leitura ler) {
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
		int yj = escolhido == null ? s.altura() : alturaDaJuncao.applyAsInt(escolhido);
		return new PlantaDaBase(s, escolhido, yj, povoados, lotesAEvitar, ler);
	}

	static boolean cruza(double[] a, int[] l, double folga) {
		double comprimento = Math.hypot(a[2] - a[0], a[3] - a[1]);
		int n = (int) Math.ceil(comprimento);
		for (int i = 0; i <= n; i++) {
			double t = n == 0 ? 0 : (double) i / n;
			if (Industrias.distancia(l[0], l[1], l[2], l[3], a[0] + (a[2] - a[0]) * t, a[1] + (a[3] - a[1]) * t) < folga) {
				return true;
			}
		}
		return false;
	}

	public Sitio sitio() {
		return this.sitio;
	}

	public int altura() {
		return this.sitio.altura();
	}

	public double estado() {
		return this.estado;
	}

	public Colocada obra() {
		return this.obra;
	}

	public DesenhosDaBase.Desenho desenho() {
		return this.desenho;
	}

	public List<Veiculo> veiculos() {
		return this.veiculos;
	}

	public List<Marco> marcos() {
		return this.marcos;
	}

	/** O bloqueio militar do acesso (null: a base ficou sem acesso ou, no mapa do jogo, a regra da J2 não o deixou nascer: semOBloqueio). */
	public BloqueiosMilitares.Bloqueio bloqueio() {
		return this.bloqueio;
	}

	public double[] acesso() {
		return this.acesso;
	}

	public int alturaDaJuncao() {
		return this.alturaDaJuncao;
	}

	/** O que a base mexe {x0, z0, x1, z1}: o núcleo com a mistura e o acesso escolhido com o talude. */
	public int[] alcance() {
		Sitio s = this.sitio;
		int[] a = {s.x0() - Bases.MISTURA, s.z0() - Bases.MISTURA, s.x1() + Bases.MISTURA, s.z1() + Bases.MISTURA};
		if (this.acesso != null) {
			int f = FOLGA_DO_ACESSO;
			a[0] = Math.min(a[0], (int) Math.floor(Math.min(this.acesso[0], this.acesso[2])) - f);
			a[1] = Math.min(a[1], (int) Math.floor(Math.min(this.acesso[1], this.acesso[3])) - f);
			a[2] = Math.max(a[2], (int) Math.floor(Math.max(this.acesso[0], this.acesso[2])) + f);
			a[3] = Math.max(a[3], (int) Math.floor(Math.max(this.acesso[1], this.acesso[3])) + f);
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
		if (this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5) <= Bases.MISTURA) {
			return Chao.MISTURA;
		}
		return Chao.FORA;
	}

	public double distanciaAoAcesso(double px, double pz) {
		if (this.acesso == null) {
			return Double.MAX_VALUE;
		}
		return Roteador.distanciaAoSegmento(px, pz, this.acesso[0], this.acesso[1], this.acesso[2], this.acesso[3]);
	}

	/** A altura do asfalto do acesso no ponto contínuo (de H na portaria até a da junção). */
	public int alturaDoAcesso(double px, double pz) {
		double[] a = this.acesso;
		if (a == null) {
			return this.altura();
		}
		double dx = a[2] - a[0];
		double dz = a[3] - a[1];
		double l2 = dx * dx + dz * dz;
		double t = l2 < 1e-9 ? 0 : Math.max(0, Math.min(1, ((px - a[0]) * dx + (pz - a[1]) * dz) / l2));
		return (int) Math.round(this.altura() + (this.alturaDaJuncao - this.altura()) * t);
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
				int alvoDaMistura = fora <= Bases.MISTURA ? this.misturado(fora, natural) : natural;
				return (int) Math.round(base + (alvoDaMistura - base) * t);
			}
			default -> {
				return this.misturado(this.sitio.distanciaAoNucleo(x + 0.5, z + 0.5), natural);
			}
		}
	}

	private int misturado(double d, int natural) {
		double t = suave(d / Bases.MISTURA);
		return (int) Math.round(this.altura() + (natural - this.altura()) * t);
	}

	private static double suave(double u) {
		double t = Math.max(0, Math.min(1, u));
		return t * t * (3 - 2 * t);
	}

	@Override
	public String toString() {
		return String.format(Locale.ROOT, "%s: %s; %s; %d veículos", this.sitio, this.desenho.descricao(),
				this.acesso == null ? "sem acesso" : String.format(Locale.ROOT, "o acesso de %.0f blocos (a junção em y %d)",
						Math.hypot(this.acesso[2] - this.acesso[0], this.acesso[3] - this.acesso[1]), this.alturaDaJuncao),
				this.veiculos.size());
	}
}
