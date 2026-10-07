package com.devilsden.ruinas.estrada;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A ferrovia de um mundo, do lado do chão (M4A1a, rodada 2): o que a construção no chunk (PlanoDaFerrovia, Trilhos) e os
 * vizinhos dela (os postes, as plantas, a Sinalizacao, os carros) leem, guardado. Um por mundo, no Rodovias, ao lado da
 * malha (Ferrovias) e do perfil (PerfilDoTrilho):
 * - as OBRAS e o ESTRAGO de cada trilho (ObrasDoTrilho), pela semente dele;
 * - as PASSAGENS de cada rodovia (PassagensDaRodovia), pela semente dela.
 * Os mapas seguem "get, calcular fora, putIfAbsent" (plano §3.8: nunca computeIfAbsent, a conta de um pede a de outro) e
 * guardam pela semente, nunca pela identidade do Trecho (§3.6). Conta pura: os testes montam um com fontes de mentira.
 */
public final class FerroviaNoChao {
	/** Mais que isto guardados, e o mais velho sai. */
	private static final int GUARDADOS = 2048;

	private final Povoados povoados;
	private final Greide greide;
	private final Desgaste desgaste;
	private final PerfilDoTrilho.FonteDeTrilhos trilhos;
	private final PerfilDoTrilho perfil;
	private final Map<Long, ObrasDoTrilho> obras = lru();
	private final Map<Long, PassagensDaRodovia> passagens = lru();

	public FerroviaNoChao(Povoados povoados, Greide greide, Desgaste desgaste, PerfilDoTrilho.FonteDeTrilhos trilhos, PerfilDoTrilho perfil) {
		this.povoados = povoados;
		this.greide = greide;
		this.desgaste = desgaste;
		this.trilhos = trilhos;
		this.perfil = perfil;
	}

	private static <V> Map<Long, V> lru() {
		return new LinkedHashMap<>(256, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, V> mais) {
				return this.size() > GUARDADOS;
			}
		};
	}

	public Povoados povoados() {
		return this.povoados;
	}

	public Greide greide() {
		return this.greide;
	}

	public Desgaste desgaste() {
		return this.desgaste;
	}

	public PerfilDoTrilho perfil() {
		return this.perfil;
	}

	/** Os trilhos (linhas, vias dos pátios e ramais) a até 'folga' do retângulo (Ferrovias.trilhosPerto). */
	public List<Trilho> trilhosPerto(int x0, int z0, int x1, int z1, double folga) {
		return this.trilhos.perto(x0, z0, x1, z1, folga);
	}

	/** A fonte dos trilhos (para as plantas: o corredor). */
	public PerfilDoTrilho.FonteDeTrilhos fonteDeTrilhos() {
		return this.trilhos;
	}

	/** As obras e o estrago do trilho, calculados uma vez (o perfil dele é calculado junto, se ainda não foi). */
	public ObrasDoTrilho obras(Trilho t) {
		synchronized (this.obras) {
			ObrasDoTrilho guardada = this.obras.get(t.semente());
			if (guardada != null) {
				return guardada;
			}
		}
		ObrasDoTrilho o = ObrasDoTrilho.de(t, this.perfil.perfil(t), this.povoados, this.greide);
		synchronized (this.obras) {
			ObrasDoTrilho antes = this.obras.putIfAbsent(t.semente(), o);
			return antes != null ? antes : o;
		}
	}

	/** As passagens da rodovia (só geometria e o greide dela), calculadas uma vez. */
	public PassagensDaRodovia passagens(Trecho rodovia) {
		synchronized (this.passagens) {
			PassagensDaRodovia guardada = this.passagens.get(rodovia.semente());
			if (guardada != null) {
				return guardada;
			}
		}
		PassagensDaRodovia p = PassagensDaRodovia.de(rodovia, this.trilhos, this.povoados, this.greide, this.desgaste);
		synchronized (this.passagens) {
			PassagensDaRodovia antes = this.passagens.putIfAbsent(rodovia.semente(), p);
			return antes != null ? antes : p;
		}
	}
}
