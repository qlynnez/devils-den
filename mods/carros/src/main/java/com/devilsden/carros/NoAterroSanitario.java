package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.Cena;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;

/**
 * O CAMINHÃO DE LIXO NO ATERRO SANITÁRIO (a decoração parte 3, a frente 1C, 18/10/2026; a pendência da variação aprovada pelo dono, o plano
 * da variação §5.2: "1 a 3 caminhões de lixo na rampa e na frente de trabalho do aterro"). O aterro é das Ruínas (o residuos, da frente 1L):
 * a planta dá os LUGARES dos caminhões (PlantaDoAterroSanitario.lugaresDoCaminhao: a rampa, a plataforma da frente de trabalho e, no aterro
 * gasto, o tombado perto do pé da rampa). Daqui, o CAMINHAO_DE_LIXO na cor da coleta da cidade dona do aterro (Pinturas.daColeta: o mesmo das
 * ruas dela), com os acessórios do NaColeta:
 * <ul>
 * <li>a PLATAFORMA (a frente de trabalho, no topo do maciço): a tampa LEVANTADA em TAMPA_LEVANTADA (o despejo; a mancha do lixo atrás é da
 * Carga, que a decoração enche), senão fechada;</li>
 * <li>o TOMBADO: deitado de lado no chão do pé do aterro, o lado de baixo raspado;</li>
 * <li>a RAMPA fica para a onda 3: o corpo inteiro inclinado pede a base 9 (o Mecanismo de hoje só inclina os truques).</li>
 * </ul>
 * Conta pura, guardada pela cidade dona do aterro (o sal SAL): os dois chunks concordam. Entram nos veículos de antes do chunk (os filtros, a
 * Carga e a contagem do medidor, na catraca do caminhão de lixo dos veiculos_raros).
 */
public final class NoAterroSanitario {
	/** O sal do caminhão do aterro (o plano da variação §9.4, reservado; o plano-onda1 §2.4). */
	public static final long SAL = 0xCA77_0043L;
	/** O caminhão da frente de trabalho com a tampa levantada (o despejo). */
	static final double TAMPA_LEVANTADA = 0.6;
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();

	private NoAterroSanitario() {
	}

	/** Esquece os caminhões guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os caminhões dos aterros cujo meio fica no retângulo (alargado do alcance deles). */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		int a = NaColeta.ALCANCE;
		List<Carro> perto = new ArrayList<>();
		for (PlantaDoAterroSanitario p : AterrosSanitariosDoMundo.de(rodovias).perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (Carro c : daPlanta(p)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					perto.add(c);
				}
			}
		}
		return perto;
	}

	/** Os caminhões de um aterro, sorteados uma vez e guardados. */
	public static List<Carro> daPlanta(PlantaDoAterroSanitario p) {
		if (GUARDADOS.size() > 1024) {
			GUARDADOS.clear();
		}
		long chave = p.cidade().semente();
		List<Carro> g = GUARDADOS.get(chave);
		if (g != null) {
			return g;
		}
		List<Carro> novos = sortear(p.cidade().semente(), p.lugaresDoCaminhao());
		List<Carro> antes = GUARDADOS.putIfAbsent(chave, novos);
		return antes != null ? antes : novos;
	}

	/** Os caminhões dos lugares do aterro da cidade (a conta pura: o teste chama esta). */
	static List<Carro> sortear(long cidade, List<LugarDoCaminhao> lugares) {
		List<Carro> caminhoes = new ArrayList<>();
		TipoDeCarro t = TipoDeCarro.CAMINHAO_DE_LIXO;
		for (LugarDoCaminhao l : lugares) {
			if (l.cena() == Cena.RAMPA) {
				continue;
			}
			SplittableRandom r = new SplittableRandom(Povoados.mistura(cidade ^ SAL ^ (l.cena().ordinal() + 1L) * 0x9E37_79B9_7F4A_7C15L));
			Frota.Sorteio so = Frota.sorteio(r, 0, false);
			SplittableRandom q = new SplittableRandom(Povoados.mistura(so.semente() ^ SAL));
			Pinturas.Pintura pp = Pinturas.daColeta(cidade, q);
			boolean tombado = l.cena() == Cena.TOMBADO;
			boolean levantada = !tombado && q.nextDouble() < TAMPA_LEVANTADA;
			int extras = NaColeta.acessorios(t, q, levantada);
			float rolagem = tombado ? ((so.semente() & 1) == 0 ? 90 : -90) : 0;
			int amassado = tombado ? t.filtrar(Amassado.com(0, rolagem > 0 ? Amassado.Zona.LADO_D : Amassado.Zona.LADO_E, Amassado.RASPADA)) : 0;
			caminhoes.add(new Carro(t, l.x(), l.z(), l.y(), l.rumo(), 0, rolagem, Postura.Apoio.CHAO, pp.cor(), pp.cor2(), so.ferrugem(), so.vidro(),
					0, levantada ? 2 : -1, -1, amassado, extras, 0, so.semente()));
		}
		return List.copyOf(caminhoes);
	}
}
