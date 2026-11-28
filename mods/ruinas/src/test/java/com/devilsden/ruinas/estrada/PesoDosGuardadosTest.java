package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/**
 * O PESO DOS GUARDADOS DO RODOVIAS (a frente B1 da rota nova, 28/11/2026): o peso estimado de cada guardado por bytes (o PesoDosGuardados)
 * contra o MEDIDO, o heap depois de um GC completo com o guardado cheio menos o heap com ele esvaziado. O mundo 11 com tudo (o
 * HashDeAntes.comTudo): as 5 cidades do hash, até 12 metrópoles e 40 vilas das primeiras células, as ruínas, os volumes de até 200 prédios por cidade, as
 * sinalizações, os bloqueios, as sinalizações das rodovias perto das cidades e as plantas. Os guardados se esvaziam na ordem do
 * Rodovias.guardadosPorBytes (os volumes e as sinalizações antes das plantas que eles leem). A razão estimado ÷ medido de cada guardado com
 * mais de 4 MB medidos fica entre 0,5 e 2 (a conta barata erra para os dois lados; o orçamento é escrito em cima dela). Nenhuma checagem é
 * de tempo nem de digital: só a memória.
 */
class PesoDosGuardadosTest {
	@Test
	void oPesoEstimadoDeCadaGuardadoBateComOMedido() {
		Rodovias r = HashDeAntes.comTudo();
		Povoados p = r.povoados();
		List<Povoado> cidades = new ArrayList<>(HashDeAntes.cidades(r));
		for (int cx = 0; cx < 8; cx++) {
			for (int cz = 0; cz < 8 && cidades.size() < 12; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null && !cidades.contains(m)) {
					cidades.add(m);
				}
			}
		}
		for (int cx = 0; cx < 24 && cidades.size() < 52; cx++) {
			for (int cz = 0; cz < 24 && cidades.size() < 52; cz++) {
				Povoado v = p.noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA && !cidades.contains(v)) {
					cidades.add(v);
				}
			}
		}
		encher(r, p, cidades);
		List<String> linhas = new ArrayList<>();
		long antes = usado();
		for (GuardadoPorBytes<Long, ?> g : r.guardadosPorBytes()) {
			long n = g.tamanho();
			long estimado = g.bytes();
			g.esquecer();
			long depois = usado();
			long medido = antes - depois;
			antes = depois;
			double razao = medido > 0 ? (double) estimado / medido : Double.NaN;
			String linha = String.format(Locale.ROOT, "%s: %d valores, estimado %.1f MB, medido %.1f MB (razão %.2f; %.1f KB medidos por valor; o"
					+ " orçamento %d MB)", g.nome(), n, estimado / 1048576.0, medido / 1048576.0, razao, n > 0 ? medido / 1024.0 / n : 0,
					g.orcamento() >> 20);
			linhas.add(linha);
			System.out.println("[medida] o peso dos guardados do Rodovias, " + linha);
			if (medido > 4L << 20) {
				assertTrue(razao >= 0.5 && razao <= 2, linha);
			}
		}
		assertTrue(linhas.size() == 8, String.join("\n", linhas));
	}

	/** Enche os guardados: as plantas das cidades e das ruínas, os volumes, as sinalizações, os bloqueios e as sinalizações das rodovias. */
	private static void encher(Rodovias r, Povoados p, List<Povoado> cidades) {
		for (Povoado c : cidades) {
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			int n = 0;
			for (Predio predio : planta.predios()) {
				if (n++ >= 200) {
					break;
				}
				r.volume(predio, planta.explosoes());
			}
			r.sinalizacao(c);
			r.bloqueios(c);
			int raio = c.raio() + 600;
			for (Trecho t : r.trechosPerto(c.x() - raio, c.z() - raio, c.x() + raio, c.z() + raio)) {
				if (!t.rua() && !t.ferrovia()) {
					r.sinalizacaoDaRodovia(t);
				}
			}
		}
		for (int cx = 0; cx < 24; cx++) {
			for (int cz = 0; cz < 24; cz++) {
				Povoado ruina = p.ruinaDaCelula(cx, cz);
				if (ruina != null) {
					r.plantaDaRuina(ruina);
				}
			}
		}
	}

	/** O heap usado depois de um GC completo (o System.gc() do G1 é completo; três para o que sobrou da finalização). */
	private static long usado() {
		for (int i = 0; i < 3; i++) {
			System.gc();
		}
		return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed();
	}
}
