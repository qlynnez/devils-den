package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * OS VEÍCULOS PARADOS DOS DISTRITOS INDUSTRIAIS (M4A5, 16/10/2026): os que os desenhos pediram (PlantaDaIndustria.veiculos: a
 * empilhadeira e o caminhão na doca da metalúrgica e do armazém, o caminhão-tanque na cobertura da química, o basculante ou o caminhão
 * aberto na moega dos silos, a picape da subestação, os carros no estacionamento da entrada), pela API de hoje: o tipo de hoje, sem modelo
 * novo, a pintura da doca (Pinturas.de, Lugar.DOCA; o carro da vaga, Lugar.VAGA; a empilhadeira e a paleteira, a da logística), a ferrugem
 * de serviço, os amassados de parado e o bloco do meio que desliza até achar a coluna livre (NoAeroporto.comMeio). Posto pelo gancho
 * Estrada.DEPOIS, depois do Estacionar, só as células do chunk e só onde está livre (Estacionar.colocar).
 */
public final class NaIndustria implements Estrada.DepoisDasRuinas {
	static final long SAL_DA_INDUSTRIA = 0xCA77_0A55L;

	/** Os veículos dos distritos com alguma célula no retângulo (conta pura). */
	public static List<Carro> perto(IndustriasDoMundo mundo, int x0, int z0, int x1, int z1) {
		List<Carro> saida = new ArrayList<>();
		int folga = TipoDeCarro.ALCANCE_DA_RUA + 8;
		for (PlantaDaIndustria p : mundo.perto(x0 - folga, z0 - folga, x1 + folga, z1 + folga, 0)) {
			for (PlantaDaIndustria.Veiculo v : p.veiculos()) {
				if (v.x() < x0 - folga || v.x() > x1 + folga || v.z() < z0 - folga || v.z() > z1 + folga) {
					continue;
				}
				Carro c = montar(v);
				if (c != null) {
					saida.add(c);
				}
			}
			// a 2ª parte da 4C (10/11/2026; a RegraDa4C2; o corte da 3C): a PICAPE DO SAQUE do cobre no marco que a 3O publica (o rombo da cerca)
			if (RegraDa4C2.ativa()) {
				for (PlantaDaIndustria.Marco m : p.marcos()) {
					if (!m.nome().equals("picape_do_saque") || m.x() < x0 - folga || m.x() > x1 + folga || m.z() < z0 - folga || m.z() > z1 + folga) {
						continue;
					}
					Carro c = picapeDoSaque(m);
					if (c != null) {
						saida.add(c);
					}
				}
			}
		}
		return saida;
	}

	/** O sal da picape do saque (a 2ª parte da 4C). */
	static final long SAL_DO_SAQUE = 0xCA77_008EL;

	/**
	 * A PICAPE DO SAQUE (a 2ª parte da 4C, 10/11/2026; a lista §3.7 da 3O: "a picape dos ladrões com o cabo enrolado na caçamba"): a picape da
	 * rua no marco (o meio, em cima do piso do sítio, o rumo para a rua do lote), na cor de um carro qualquer, com o ROLO DE CABO na caçamba e, em 40%,
	 * a porta do motorista aberta (a fuga). O meio desliza até achar a coluna livre (NoAeroporto.DESLIZES); null se não acha.
	 */
	static Carro picapeDoSaque(PlantaDaIndustria.Marco m) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(SAL_DO_SAQUE ^ Double.doubleToLongBits(m.x()) * 31 ^ Double.doubleToLongBits(m.z())));
		Frota.Sorteio so = Frota.sorteio(q, 0, false);
		TipoDeCarro t = TipoDeCarro.PICAPE;
		int aberta = q.nextDouble() < 0.4 ? 0 : -1;
		for (double[] d : NoAeroporto.DESLIZES) {
			// ⛑ 10/11/2026 (a 1ª foto no jogo: a picape enterrada até o teto): o y do marco de altura 0 é o do PISO do sítio (a obra da 3O conta a
			// altura 1 como o primeiro bloco de ar); o chão do carro é o de cima dele
			Carro c = new Carro(t, m.x() + d[0], m.z() + d[1], m.y() + 1, m.rumo(), 0, 0, Postura.Apoio.CHAO, so.cor(), so.cor2(), so.ferrugem(), so.vidro(), 0,
					aberta, -1, 0, t.bit("cacamba_rolo"), 0, so.semente());
			if (Pegada.temMeio(c)) {
				return c;
			}
		}
		return null;
	}

	/** O veículo pedido, montado (null se o tipo não existe ou não achou a coluna do meio). */
	public static Carro montar(PlantaDaIndustria.Veiculo v) {
		TipoDeCarro t;
		try {
			t = TipoDeCarro.valueOf(v.tipo());
		} catch (IllegalArgumentException e) {
			return null;
		}
		if (t == TipoDeCarro.EMPILHADEIRA || t == TipoDeCarro.PALETEIRA) {
			return NoAeroporto.comMeio(t, v.semente(), v.x(), v.z(), v.chao(), v.rumo(), 0, 0, true);
		}
		for (double[] d : NoAeroporto.DESLIZES) {
			Carro c = deServico(t, v.semente(), v.x() + d[0], v.z() + d[1], v.chao(), v.rumo());
			if (Pegada.temMeio(c)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * O caminhão ou o carro parado: a pintura da doca (o carro da vaga, a da vaga), a ferrugem de serviço, o vidro e as rodas como os do
	 * pátio do aeroporto, os amassados de parado; o sorteio próprio pela semente (SAL_DA_INDUSTRIA).
	 */
	static Carro deServico(TipoDeCarro t, long semente, double x, double z, double chao, float rumo) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_DA_INDUSTRIA));
		Mistura.Lugar lugar = t.categoria == TipoDeCarro.Categoria.CARRO ? Mistura.Lugar.VAGA : Mistura.Lugar.DOCA;
		Pinturas.Pintura p = Pinturas.de(t, lugar, semente, false, q);
		int ferrugem = Pinturas.ferrugemDeServico(q);
		double uv = q.nextDouble();
		int vidro = uv < 0.2 ? 0 : uv < 0.65 ? 1 : 2;
		double ur = q.nextDouble();
		int rodas = ur < 0.5 ? 0 : ur < 0.85 ? 1 : 2;
		int amassado = t.filtrar(Amassado.sortear(Amassado.Situacao.PARADO, q, q.nextBoolean()));
		Carro c = new Carro(t, x, z, chao, rumo, 0, 0, Postura.Apoio.CHAO, p.cor(), p.cor2(), ferrugem, vidro, rodas, -1, -1, amassado, p.extras(), 0,
				q.nextLong());
		return Amassado.coerente(c, new SplittableRandom(c.semente()));
	}

	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Carro> carros = perto(IndustriasDoMundo.de(level.getLevel()), x0, z0, x0 + 15, z0 + 15);
		if (carros.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Carro c : carros) {
			fez |= Estacionar.colocar(level, c, Mecanismo.REPOUSO, x0, z0, pos, null);
		}
		return fez;
	}
}
