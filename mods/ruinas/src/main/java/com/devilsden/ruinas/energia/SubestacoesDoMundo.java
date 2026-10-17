package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.server.level.ServerLevel;

/**
 * AS SUBESTAÇÕES DAS CIDADES DE UM MUNDO (a atualização de variação, a frente 1E, 17/10/2026): o sítio de cada uma (SubestacoesDasCidades,
 * a conta pura, com o desenho), feitos uma vez e guardados, e o que o resto pergunta por retângulo (o contrato do plano da variação, §8.4): o
 * ocupa (a cerca, a mistura e o acesso), o reservado (o terreno reservado, inscrito no DevilsDenRuinas) e, para o dev e o medidor, as
 * subestacoes. Guardado DENTRO do Rodovias (Rodovias.sitioDaVariacao, como as bases e os presídios: um mapa fraco por Rodovias o prenderia
 * na memória); o cache por região de 256 é deste objeto.
 */
public final class SubestacoesDoMundo {
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	private final SubestacoesDasCidades conta;
	private final Map<Long, List<SubestacoesDasCidades.Sitio>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<SubestacoesDasCidades.Sitio>> mais) {
			return this.size() > 2048;
		}
	};

	private SubestacoesDoMundo(SubestacoesDasCidades conta) {
		this.conta = conta;
	}

	/** As subestações do mundo do Rodovias (guardadas no próprio Rodovias). */
	public static SubestacoesDoMundo de(Rodovias rodovias) {
		return rodovias.sitioDaVariacao(SubestacoesDoMundo.class, r -> new SubestacoesDoMundo(new SubestacoesDasCidades(r)));
	}

	/** As subestações do mundo do jogo (as do Rodovias dele). */
	public static SubestacoesDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** A conta dos sítios (a chance, o lugar, o desenho). */
	public SubestacoesDasCidades conta() {
		return this.conta;
	}

	/** As subestações cujo alcance (a cerca, a mistura e o acesso), alargado de 'folga', encosta no retângulo. */
	public List<SubestacoesDasCidades.Sitio> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<SubestacoesDasCidades.Sitio> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, SubestacoesDasCidades.Sitio> vistas = new LinkedHashMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (SubestacoesDasCidades.Sitio s : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(s.cidade().semente(), s);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = this.conta.sitiosPerto(x0, z0, x1, z1, folga);
		}
		List<SubestacoesDasCidades.Sitio> saida = new ArrayList<>();
		for (SubestacoesDasCidades.Sitio s : candidatas) {
			int[] a = s.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(s);
			}
		}
		return saida;
	}

	/** As subestações no retângulo (o dev e o medidor). */
	public List<SubestacoesDasCidades.Sitio> subestacoes(int x0, int z0, int x1, int z1) {
		return this.perto(x0, z0, x1, z1, 0);
	}

	/** O retângulo encosta numa subestação, no acesso dela ou na folga em volta? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return !this.perto(x0, z0, x1, z1, 0).isEmpty();
	}

	/** O retângulo encosta no terreno de alguma subestação (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return this.ocupa(x0, z0, x1, z1);
	}

	private List<SubestacoesDasCidades.Sitio> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<SubestacoesDasCidades.Sitio> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<SubestacoesDasCidades.Sitio> lista = List.copyOf(this.conta.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO));
		synchronized (this.porRegiao) {
			List<SubestacoesDasCidades.Sitio> antes = this.porRegiao.putIfAbsent(chave, lista);
			return antes != null ? antes : lista;
		}
	}
}
