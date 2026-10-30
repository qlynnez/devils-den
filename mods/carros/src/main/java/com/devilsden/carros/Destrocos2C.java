package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS DESTROÇOS E OS HANGARES DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026):
 * <ul>
 * <li>AS MALAS NOVAS nos destroços dos aviões (as cenas dos aeroportos, as quedas no ermo e na metrópole: os miúdos do Avioes) e na carga
 * espalhada dos carros (Carga): metade das malas de hoje vira uma das famílias novas (a lista §3.5, `mala_rigida` e `bolsa_de_viagem`, AE 22 e
 * 23; Miudos2C.mala), na MESMA célula: a posição, o chão e a regra de pôr não mudam, só o bloco (MALA_NOVA delas);</li>
 * <li>O CARRINHO DE BORDO (a lista §3.5, AE 38) nos destroços: CARRINHO das chapas retorcidas (que só os destroçados e os partidos espalham)
 * vira o carrinho de serviço de bordo, de pé fechado, aberto ou tombado com as gavetinhas, na mesma célula;</li>
 * <li>O MOTOR NO BERÇO (a lista §3.5, `motor_no_berco`, AE 37): em MOTOR dos hangares do aeroporto, o berço com o turbofan (sem a carenagem,
 * com ela em 30%, com a lona rasgada em 20%) ou VAZIO (25%: alguém levou o motor), num canto do hangar, longe do avião dele.</li>
 * </ul>
 * Cada um num sorteio à parte (a posição e o SAL): o Avioes, a Carga e o NoAeroporto saem iguais.
 */
public final class Destrocos2C {
	public static final long SAL = 0xCA77_006AL;
	public static final long SAL_DO_HANGAR = 0xCA77_0067L;
	static final double MALA_NOVA = 0.5;
	static final double CARRINHO = 0.12;
	static final double MOTOR = 0.40;
	static final double BERCO_VAZIO = 0.25;

	private static final Map<Long, List<Carro>> HANGARES = new ConcurrentHashMap<>();

	private Destrocos2C() {
	}

	static void esquecer() {
		HANGARES.clear();
	}

	private static SplittableRandom dado(int x, int y, int z, long sal) {
		return new SplittableRandom(Povoados.mistura(sal ^ ((long) x * 0x9E3779B97F4A7C15L) ^ ((long) z * 0xC2B2AE3D27D4EB4FL) ^ y * 0x165667B19E3779F9L));
	}

	/** O miúdo dos destroços com a 2C: a mala que vira uma das novas, a chapa que vira o carrinho de bordo; null: fica o de hoje. */
	public static Miudos2C.Miudo trocar(Avioes.Miudo m) {
		if (!RegraDa2C.ativa()) {
			return null;
		}
		SplittableRandom r = dado(m.x(), m.y(), m.z(), SAL);
		double u = r.nextDouble();
		if (m.chapa()) {
			if (u >= CARRINHO) {
				return null;
			}
			double f = r.nextDouble();
			return new Miudos2C.Miudo(m.x(), m.y(), m.z(), Miudos2C.Coisa.CARRINHO_DE_BORDO, f < 0.2 ? 0 : f < 0.45 ? 1 : 2, r.nextInt(4), m.rumo());
		}
		if (u >= MALA_NOVA) {
			return null;
		}
		Miudos2C.Miudo n = Miudos2C.mala(m.x(), m.y(), m.z(), m.rumo(), r);
		return n.coisa() == Miudos2C.Coisa.MALA ? null : n;
	}

	/** A mala da carga espalhada com a 2C (metade vira uma das novas, na mesma célula); null: fica a de hoje. */
	public static Miudos2C.Miudo trocar(Carga.Peca p) {
		if (!RegraDa2C.ativa() || p.bloco() != Carga.Bloco.MALA) {
			return null;
		}
		SplittableRandom r = dado(p.x(), p.y(), p.z(), SAL ^ 0xCA16AL);
		if (r.nextDouble() >= MALA_NOVA) {
			return null;
		}
		Miudos2C.Miudo n = Miudos2C.mala(p.x(), p.y(), p.z(), p.rumo(), r);
		return n.coisa() == Miudos2C.Coisa.MALA ? null : n;
	}

	// ============================================================================================== o hangar
	/** Os motores no berço dos hangares dos aeroportos perto (o meio no retângulo alargado do ALCANCE). */
	public static List<Carro> hangaresPerto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Carro> saida = new ArrayList<>();
		if (!RegraDa2C.ativa()) {
			return saida;
		}
		int a = TipoDeCarro.ALCANCE;
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			for (Carro c : doAeroporto(p, r)) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(c);
				}
			}
		}
		return saida;
	}

	/** Os motores dos hangares de um aeroporto, uma vez e guardados. */
	public static List<Carro> doAeroporto(PlantaDoAeroporto p, Rodovias rodovias) {
		long chave = p.sitio().semente();
		List<Carro> g = HANGARES.get(chave);
		if (g != null) {
			return g;
		}
		if (HANGARES.size() > 256) {
			HANGARES.clear();
		}
		List<Carro> novo = List.copyOf(calcular(p, rodovias));
		List<Carro> antes = HANGARES.putIfAbsent(chave, novo);
		return antes != null ? antes : novo;
	}

	/**
	 * O berço num canto do hangar (o quadrado do lugar, a 2,5 da beira), girado ao longo dele; só se a caixa (com a altura) fica longe das dos
	 * aviões, nenhuma célula numa célula de avião, as colunas no chão livre do pátio da planta.
	 */
	static List<Carro> calcular(PlantaDoAeroporto p, Rodovias rodovias) {
		List<Carro> saida = new ArrayList<>();
		Avioes.Plano plano = Avioes.doAeroporto(p, rodovias);
		List<CaixaAlta> avioes = plano.caixas();
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.sitio().semente() ^ SAL_DO_HANGAR));
		TipoDeCarro t = TipoDeCarro.PECA_MOTOR_DE_AVIAO;
		List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
		for (int k = 0; k < lugares.size(); k++) {
			PlantaDoAeroporto.Lugar l = lugares.get(k);
			double u = r.nextDouble();
			double ue = r.nextDouble();
			double uc = r.nextDouble();
			double ul = r.nextDouble();
			long sv = r.nextLong();
			if (l.onde() != Onde.HANGAR || l.tamanho() < 24 || u >= MOTOR) {
				continue;
			}
			com.devilsden.ruinas.cidade.Predio hangar = null;
			for (com.devilsden.ruinas.cidade.Predio q : p.predios()) {
				if (q.tipo() == com.devilsden.ruinas.cidade.Predio.Tipo.HANGAR && q.contem((int) Math.floor(l.x()), (int) Math.floor(l.z()))) {
					hangar = q;
				}
			}
			if (hangar == null) {
				continue;
			}
			com.devilsden.ruinas.cidade.Volume v = rodovias.volume(hangar, p.explosoes());
			int ex = ue < BERCO_VAZIO ? 0 : t.bit("motor") | (uc < 0.3 ? t.bit("carenagem") : 0) | (ul < 0.2 ? t.bit("lona") : 0);
			double[] f = Trens.frente(l.rumo());
			double[] d = Trens.direita(f);
			double meia = l.tamanho() / 2.0 - 3.5;
			SplittableRandom q = new SplittableRandom(Povoados.mistura(sv));
			for (int tentativa = 0; tentativa < 12; tentativa++) {
				double a = (q.nextBoolean() ? 1 : -1) * (meia - q.nextDouble() * 3);
				double b = (q.nextBoolean() ? 1 : -1) * (meia - q.nextDouble() * 3);
				double x = l.x() + f[0] * a + d[0] * b;
				double z = l.z() + f[1] * a + d[1] * b;
				float rumo = (float) (l.rumo() + (q.nextBoolean() ? 0 : 90) + (q.nextDouble() - 0.5) * 16);
				Carro c = new Carro(t, x, z, hangar.piso() + 1, rumo, 0, 0, Postura.Apoio.CHAO, 0xC8A23A, -1, 2, 0, 0, -1, -1, 0, ex, 0, q.nextLong());
				if (!Vagas.cabe(c, hangar, v, List.of())) {
					continue;
				}
				Caixa k2 = Trens.caixa(c);
				if (NoAeroporto.encostaNosAvioes(avioes, k2, c, Mecanismo.REPOUSO, 0.3)) {
					continue;
				}
				boolean celula = false;
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					celula |= plano.celulas().contains(Montagem.chave(cel.x(), cel.y(), cel.z()));
				}
				if (!celula) {
					saida.add(c);
					break;
				}
			}
		}
		return saida;
	}
}
