package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Cena;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.LugarDoCaminhao;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo.Mina;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O CAMINHÃO FORA DE ESTRADA NA MINERADORA (a decoração parte 3, a frente 1C, 18/10/2026; a linha caminhao_fora_de_estrada da lista, IN 36, e
 * o plano-onda1 §4.3). A mina é das Ruínas (a frente 1M): o contrato MineradorasDoMundo dá os LUGARES dos caminhões (o meio, o chão, o rumo, a
 * cena e o NÚMERO DA FROTA, de 1 a 99, um por caminhão da mina: a resposta 1 do dono, os números valem em qualquer lugar). Daqui, cada lugar
 * vira o caminhão: a pintura da frota da mina (Pinturas.foraDeEstrada, pela semente da mina: os caminhões de uma mina combinam), o número
 * pintado (os acessórios frota_d* e frota_u*: numero), a carga de rachão no CARREGADO e a pose da cena:
 * <ul>
 * <li>PARADO e CARREGADO: de rodas, no chão do lugar;</li>
 * <li>TOMBADO: deitado de lado (a rolagem de 90 graus, para um lado ou o outro pela semente), na leira;</li>
 * <li>SEM_PNEU e NA_OFICINA ficam PARADOS nesta onda (o pneu e os cavaletes pedem o pneu_gigante e a base 9: o corte do plano-onda1).</li>
 * </ul>
 * Conta pura pelo lugar (o sal SAL): o mesmo lugar dá o mesmo caminhão em qualquer chunk. Sem a mina no mundo (o contrato vazio), nada.
 */
public final class NaMineradora {
	/** O sal do caminhão da mina (o plano-onda1 §2.4). */
	public static final long SAL = 0xCA77_0052L;
	/** Até onde (blocos) do meio do caminhão uma célula dele vai (140 x 64 px). */
	static final int ALCANCE = (int) Math.ceil(Math.hypot(70, 32) / 16.0) + 1;

	private NaMineradora() {
	}

	/** Os caminhões cujo meio fica no retângulo (alargado do alcance deles), das minas do mundo. */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		return perto(MineradorasDoMundo.de(rodovias), x0, z0, x1, z1);
	}

	/** O mesmo, com as minas dadas (o teste passa as dele). */
	static List<Carro> perto(MineradorasDoMundo minas, int x0, int z0, int x1, int z1) {
		int a = ALCANCE;
		List<Carro> perto = new ArrayList<>();
		for (LugarDoCaminhao l : minas.lugaresDoCaminhao(x0 - a, z0 - a, x1 + a, z1 + a)) {
			perto.add(caminhao(l, daMina(minas, l)));
		}
		return perto;
	}

	/** A semente da mina do lugar (a frota: a cor), pelo canto da mina que tem o caminhão; sem a mina (o teste), a do lugar. */
	static long daMina(MineradorasDoMundo minas, LugarDoCaminhao l) {
		int x = (int) Math.floor(l.x());
		int z = (int) Math.floor(l.z());
		for (Mina m : minas.minas(x - 1, z - 1, x + 1, z + 1)) {
			return Povoados.mistura(((long) m.x0() << 32) ^ (m.z0() & 0xFFFFFFFFL) ^ SAL);
		}
		return chave(l);
	}

	private static long chave(LugarDoCaminhao l) {
		return Povoados.mistura(Double.doubleToLongBits(l.x()) * 31 ^ Double.doubleToLongBits(l.z()) ^ SAL);
	}

	/** O caminhão do lugar ('mina': a semente da frota). Conta pura. */
	public static Carro caminhao(LugarDoCaminhao l, long mina) {
		TipoDeCarro t = TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA;
		SplittableRandom r = new SplittableRandom(chave(l));
		Frota.Sorteio so = Frota.sorteio(r, 0, false);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(so.semente() ^ SAL));
		Pinturas.Pintura pp = Pinturas.foraDeEstrada(mina, q);
		int extras = numero(t, l.frota());
		if (l.cena() == Cena.CARREGADO) {
			extras |= t.bit("carga");
		}
		float rolagem = l.cena() == Cena.TOMBADO ? ((so.semente() & 1) == 0 ? 90 : -90) : 0;
		int amassado = l.cena() == Cena.TOMBADO ? Amassado.com(0, rolagem > 0 ? Amassado.Zona.LADO_D : Amassado.Zona.LADO_E, Amassado.RASPADA) : 0;
		return new Carro(t, l.x(), l.z(), l.y(), l.rumo(), 0, rolagem, Postura.Apoio.CHAO, pp.cor(), pp.cor2(), so.ferrugem(), so.vidro(), 0, -1, -1,
				t.filtrar(amassado), extras, 0, so.semente());
	}

	/**
	 * Os acessórios do NÚMERO DA FROTA (de 1 a 99): a unidade sempre ("frota_u" e o algarismo), a dezena a partir de 10 ("frota_d"); fora
	 * disso, nenhum (o caminhão sem número).
	 */
	public static int numero(TipoDeCarro t, int frota) {
		if (frota < 1 || frota > 99) {
			return 0;
		}
		int e = t.bit("frota_u" + frota % 10);
		if (frota >= 10) {
			e |= t.bit("frota_d" + frota / 10);
		}
		return e;
	}

	/** O número da frota que os acessórios mostram (0: nenhum). */
	public static int numeroPintado(Carro c) {
		int n = 0;
		for (int d = 0; d < 10; d++) {
			if ((c.extras() & c.tipo().bit("frota_d" + d)) != 0) {
				n += 10 * d;
			}
			if ((c.extras() & c.tipo().bit("frota_u" + d)) != 0) {
				n += d;
			}
		}
		return n;
	}
}
