package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.server.level.ServerLevel;

/**
 * AS LINHAS DE ALTA TENSÃO DE UM MUNDO (a atualização de variação, a frente 1E, 17/10/2026): a linha de cada rodovia (LinhasDeTransmissao, a
 * conta pura) e as torres dela, feitas uma vez e guardadas, e o que o resto pergunta por retângulo (o contrato do plano da variação, §8.4): o
 * ocupa (o pé de uma torre com a folga), o reservado (o terreno reservado do pé, inscrito no DevilsDenRuinas) e, para o dev e o medidor, as
 * torres. Guardado DENTRO do Rodovias (Rodovias.sitioDaVariacao, como as bases e os presídios); o nível 6: lê as subestações e todos os
 * sítios de antes, e ninguém lê as linhas (só o escritor, a reserva e o dev).
 */
public final class LinhasDoMundo {
	/** Uma torre de uma linha (a linha e o índice nela). */
	public record TorreNaLinha(LinhasDeTransmissao.Linha linha, int indice) {
		public LinhasDeTransmissao.Torre torre() {
			return this.linha.torres().get(this.indice);
		}
	}

	/** A folga em volta do pé da torre (o ocupa e o reservado). */
	static final int FOLGA = 3;

	private final LinhasDeTransmissao conta;
	private final Map<Long, Optional<LinhasDeTransmissao.Linha>> linhas = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, Optional<LinhasDeTransmissao.Linha>> mais) {
			return this.size() > 1024;
		}
	};

	private LinhasDoMundo(LinhasDeTransmissao conta) {
		this.conta = conta;
	}

	/** As linhas do mundo do Rodovias (guardadas no próprio Rodovias). */
	public static LinhasDoMundo de(Rodovias rodovias) {
		return rodovias.sitioDaVariacao(LinhasDoMundo.class, r -> new LinhasDoMundo(new LinhasDeTransmissao(SubestacoesDoMundo.de(r).conta())));
	}

	/** As linhas do mundo do jogo (as do Rodovias dele). */
	public static LinhasDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	public LinhasDeTransmissao conta() {
		return this.conta;
	}

	/** A linha da rodovia (null se ela não tem), feita uma vez e guardada. */
	public LinhasDeTransmissao.Linha linha(Trecho t) {
		synchronized (this.linhas) {
			Optional<LinhasDeTransmissao.Linha> g = this.linhas.get(t.semente());
			if (g != null) {
				return g.orElse(null);
			}
		}
		LinhasDeTransmissao.Linha l = this.conta.linha(t);
		synchronized (this.linhas) {
			this.linhas.putIfAbsent(t.semente(), Optional.ofNullable(l));
		}
		return l;
	}

	/** As torres cujo pé (com a folga) encosta no retângulo alargado de 'folga'. */
	public List<TorreNaLinha> torres(int x0, int z0, int x1, int z1, double folga) {
		List<TorreNaLinha> saida = new ArrayList<>();
		double f = folga + FOLGA;
		for (Trecho t : this.conta.rodovias().povoados().trechosPerto(x0 - 120, z0 - 120, x1 + 120, z1 + 120, 0)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			LinhasDeTransmissao.Linha l = this.linha(t);
			if (l == null) {
				continue;
			}
			for (int i = 0; i < l.torres().size(); i++) {
				LinhasDeTransmissao.Torre torre = l.torres().get(i);
				int[] r = TorresDaLinha.retangulo(torre.x(), torre.z(), torre.giro());
				if (r[0] - f <= x1 && r[2] + f >= x0 && r[1] - f <= z1 && r[3] + f >= z0) {
					saida.add(new TorreNaLinha(l, i));
				}
			}
		}
		return saida;
	}

	/** As torres no retângulo (o dev e o medidor). */
	public List<TorreNaLinha> torres(int x0, int z0, int x1, int z1) {
		return this.torres(x0, z0, x1, z1, 0);
	}

	/** O retângulo encosta numa torre (o pé e a folga em volta)? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return !this.torres(x0, z0, x1, z1, 0).isEmpty();
	}

	/** O retângulo encosta no terreno do pé de alguma torre (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return this.ocupa(x0, z0, x1, z1);
	}
}
