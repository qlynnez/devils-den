package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuartelEDelegacia;
import com.devilsden.ruinas.cidade.QuartelEDelegacia.Retangulo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O QUARTEL DOS BOMBEIROS DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026), nos retângulos da base 11 (QuartelEDelegacia, a 2R):
 * <ul>
 * <li>O CAMINHÃO NA BAIA (a lista §3.2, `caminhao_na_baia`, EM 30): em NA_BAIA dos quartéis, cada baia sorteia o estado (proposta do agente,
 * a ficha): o CAMINHÃO dentro, de frente para o portão (40%; no máximo um por quartel: o caminhão de bombeiro de hoje se a baia tem o fundo dele,
 * senão a ambulância de caixa do resgate), a baia VAZIA COM A MANCHA de óleo e os calços (40%; a mancha e os calços são da decoração: o contrato
 * `baias`, abaixo) e a VAZIA (20%). O caminhão sem as rodas, no eixo, em SEM_RODAS. A porta da baia (fechada, meio aberta, sem porta) é a do
 * desenho de hoje. ⚑ Com a resposta do dono (01/11/2026, o conserto de 05/11/2026: ~15 de 25 cenas com o caminhão), a cena vai a
 * NA_BAIA_COM_LUGAR dos quartéis onde ele cabe em alguma baia e a NA_BAIA_SEM_LUGAR dos outros, e a cena com lugar sem o caminhão do sorteio
 * o recebe na primeira baia onde cabe (RegraDasRespostas).</li>
 * <li>O CARRO DE TREINO (a lista §3.2, `carro_do_teto_cortado`, EM 39): em TREINO dos quartéis com o pátio de trás, o hatch ou o sedã do teto
 * cortado SEM AS RODAS em cima de 4 PILHAS DE PNEUS (as PECA_PNEUS_EMPILHADOS de hoje, de 2 pneus), o teto jogado ao lado (virado ou não), uma
 * porta caída e, em metade deles, o DESENCARCERADOR no chão.</li>
 * </ul>
 * Só onde cabe no desenho do mundo (Vagas.cabe) e sem encostar num anterior. Num sorteio à parte (o SAL): nada de antes muda. Conta pura, guardada.
 */
public final class NoQuartel {
	public static final long SAL = 0xCA77_0062L;
	static final double NA_BAIA = 0.40;
	/**
	 * A CENA DAS BAIAS COM A RESPOSTA DO DONO (01/11/2026: o caminhão de bombeiro na baia "pode subir para 15 a cada 25 cenas"; eram 5 de 25): o
	 * caminhão só cabe nas baias fundas (o de bombeiro pede 8,4 blocos; a ambulância de caixa, 6,65), e só ~36% dos quartéis têm uma. A cena
	 * prefere o quartel onde ele cabe (NA_BAIA_COM_LUGAR) e rareia no que não cabe (NA_BAIA_SEM_LUGAR): o total das cenas fica perto dos 40% de
	 * antes, e a cena com lugar sempre tem o caminhão (o Frente2CTest mede ~60% das cenas). Na RegraDasRespostas de antes, o NA_BAIA.
	 */
	static final double NA_BAIA_COM_LUGAR = 0.68;
	static final double NA_BAIA_SEM_LUGAR = 0.26;
	static final double CAMINHAO = 0.40;
	static final double COM_MANCHA = 0.40;
	static final double SEM_RODAS = 0.15;
	static final double TREINO = 0.30;
	static final double DESENCARCERADOR_NO_TREINO = 0.5;

	/** O estado de uma baia (o contrato com a decoração: a mancha e os calços na VAZIA_COM_MANCHA). */
	public enum EstadoDaBaia {
		CAMINHAO, VAZIA_COM_MANCHA, VAZIA
	}

	/** Uma baia do quartel: o retângulo (a base 11), o estado e o veículo (ou null). */
	public record Baia(Retangulo retangulo, EstadoDaBaia estado, Carro veiculo) {
	}

	/** O que a 2C pôs num quartel: as baias (vazio: o quartel sem a cena), os veículos e os miúdos (o desencarcerador do treino). */
	public record Quartel(List<Baia> baias, List<Carro> veiculos, List<Miudos2C.Miudo> miudos) {
		static final Quartel NADA = new Quartel(List.of(), List.of(), List.of());
	}

	private static final Map<Long, Quartel> GUARDADOS = new ConcurrentHashMap<>();

	private NoQuartel() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	/** O que a 2C pôs no quartel (o prédio BOMBEIROS da planta), sorteado uma vez e guardado. */
	public static Quartel doPredio(Rodovias rodovias, Planta planta, Predio p) {
		if (p.tipo() != Predio.Tipo.BOMBEIROS || !RegraDa2C.ativa()) {
			return Quartel.NADA;
		}
		if (GUARDADOS.size() > 2048) {
			GUARDADOS.clear();
		}
		Quartel g = GUARDADOS.get(p.semente());
		if (g != null) {
			return g;
		}
		Quartel novo = sortear(p, rodovias.volume(p, planta.explosoes()), NoPatioDaDelegacia.cidadeDa(planta, p.semente()));
		Quartel antes = GUARDADOS.putIfAbsent(p.semente(), novo);
		return antes != null ? antes : novo;
	}

	/** O contrato com a decoração (a GARAGEM dos bombeiros, a 2A): o estado de cada baia do quartel (vazio: o quartel sem a cena). */
	public static List<Baia> baias(Rodovias rodovias, Planta planta, Predio p) {
		return doPredio(rodovias, planta, p).baias();
	}

	/** Os veículos e os miúdos dos quartéis perto do chunk. */
	static Quartel perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		if (!RegraDa2C.ativa()) {
			return Quartel.NADA;
		}
		List<Carro> veiculos = new ArrayList<>();
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BOMBEIROS || !p.encosta(x0, z0, x1, z1, a)) {
					continue;
				}
				Quartel q = doPredio(rodovias, planta, p);
				for (Carro c : q.veiculos()) {
					if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
						veiculos.add(c);
					}
				}
				for (Miudos2C.Miudo m : q.miudos()) {
					if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
						miudos.add(m);
					}
				}
			}
		}
		return new Quartel(List.of(), veiculos, miudos);
	}

	/** A conta pura (o teste chama esta com o desenho do mundo). */
	static Quartel sortear(Predio p, Volume v, Frota.Cidade cidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		double uCena = r.nextDouble();
		boolean treino = r.nextDouble() < TREINO;
		long sb = r.nextLong();
		long st = r.nextLong();
		List<Baia> baias = new ArrayList<>();
		List<Carro> veiculos = new ArrayList<>();
		List<Miudos2C.Miudo> miudos = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		// o sorteio de cada baia (o de antes, na ordem das baias: o estado e a semente do veículo)
		List<Retangulo> retangulos = QuartelEDelegacia.baiasDoQuartel(p, v);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sb));
		double[] us = new double[retangulos.size()];
		long[] svs = new long[retangulos.size()];
		for (int i = 0; i < us.length; i++) {
			us[i] = q.nextDouble();
			svs[i] = q.nextLong();
		}
		// a resposta do dono (RegraDasRespostas): a primeira baia onde o caminhão cabe (ou nenhuma) muda a chance da cena
		boolean resposta = com.devilsden.ruinas.cidade.RegraDasRespostas.ativa();
		int lugar = -1;
		if (resposta) {
			for (int i = 0; i < us.length && lugar < 0; i++) {
				if (naBaia(p, v, retangulos.get(i), svs[i], cidade, new HashSet<>()) != null) {
					lugar = i;
				}
			}
		}
		boolean naBaia = uCena < (!resposta ? NA_BAIA : lugar >= 0 ? NA_BAIA_COM_LUGAR : NA_BAIA_SEM_LUGAR);
		if (naBaia) {
			boolean jaTemCaminhao = false;
			for (int i = 0; i < us.length; i++) {
				Retangulo b = retangulos.get(i);
				double u = us[i];
				long sv = svs[i];
				EstadoDaBaia e = u < CAMINHAO ? EstadoDaBaia.CAMINHAO : u < CAMINHAO + COM_MANCHA ? EstadoDaBaia.VAZIA_COM_MANCHA : EstadoDaBaia.VAZIA;
				Carro c = null;
				if (e == EstadoDaBaia.CAMINHAO) {
					c = jaTemCaminhao ? null : naBaia(p, v, b, sv, cidade, ocupadas);
					if (c == null) {
						e = EstadoDaBaia.VAZIA_COM_MANCHA;
					} else {
						jaTemCaminhao = true;
						veiculos.add(c);
					}
				}
				baias.add(new Baia(b, e, c));
			}
			// a cena com lugar e sem o caminhão do sorteio: ele entra na primeira baia onde cabe (a mancha ou a vazia dela some)
			if (resposta && !jaTemCaminhao && lugar >= 0) {
				Retangulo b = retangulos.get(lugar);
				Carro c = naBaia(p, v, b, svs[lugar], cidade, ocupadas);
				if (c != null) {
					veiculos.add(c);
					baias.set(lugar, new Baia(b, EstadoDaBaia.CAMINHAO, c));
				}
			}
		}
		if (treino) {
			Retangulo patio = QuartelEDelegacia.patioDeTrasDoQuartel(p, v);
			if (patio != null) {
				treino(p, v, patio, new SplittableRandom(Povoados.mistura(st)), cidade, veiculos, miudos, ocupadas);
			}
		}
		return new Quartel(List.copyOf(baias), List.copyOf(veiculos), List.copyOf(miudos));
	}

	/** A direção da frente do prédio no mundo (a fachada): o portão das baias fica para lá. */
	static double[] paraAFrente(Predio p) {
		return switch (p.frente()) {
			case NORTE -> new double[] {0, -1};
			case SUL -> new double[] {0, 1};
			case LESTE -> new double[] {1, 0};
			case OESTE -> new double[] {-1, 0};
		};
	}

	/**
	 * O veículo dentro da baia, de frente para o portão, no meio da largura dela, a ponta da frente a 0,4 do portão: o caminhão de bombeiro se a
	 * baia tem o fundo dele, senão a ambulância de caixa do resgate; null se nenhum cabe.
	 */
	static Carro naBaia(Predio p, Volume v, Retangulo b, long semente, Frota.Cidade cidade, Set<Long> ocupadas) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL));
		double[] f = paraAFrente(p);
		boolean semRodas = q.nextDouble() < SEM_RODAS;
		long s1 = q.nextLong();
		// o portão é o lado do retângulo para a frente do prédio
		double cx = (b.x0() + b.x1() + 1) / 2.0;
		double cz = (b.z0() + b.z1() + 1) / 2.0;
		double fundo = f[0] != 0 ? b.x1() - b.x0() + 1 : b.z1() - b.z0() + 1;
		double portaoX = f[0] > 0 ? b.x1() + 1 : f[0] < 0 ? b.x0() : cx;
		double portaoZ = f[1] > 0 ? b.z1() + 1 : f[1] < 0 ? b.z0() : cz;
		float rumo = Trens.rumo(f[0], f[1]);
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.BOMBEIRO, TipoDeCarro.AMBULANCIA_DE_CAIXA}) {
			double comp = t.comprimento / 16.0;
			if (comp + 0.4 > fundo) {
				continue;
			}
			double meio = comp / 2 + 0.4;
			double x = f[0] != 0 ? portaoX - f[0] * meio : cx;
			double z = f[1] != 0 ? portaoZ - f[1] * meio : cz;
			SplittableRandom qp = new SplittableRandom(Povoados.mistura(s1 ^ t.ordinal()));
			Carro c;
			if (t == TipoDeCarro.BOMBEIRO) {
				Pinturas.Pintura pp = Pinturas.de(t, Mistura.Lugar.VAGA, cidade.semente(), cidade.metropole(), qp);
				c = new Carro(t, x, z, p.piso() + 1, rumo, 0, 0, Postura.Apoio.CHAO, pp.cor(), pp.cor2(), 2, 1, semRodas ? 2 : 0, -1, -1, 0, pp.extras(), 0,
						qp.nextLong());
			} else {
				Pinturas.Pintura pp = Pinturas.ambulanciaDeCaixa(cidade.semente(), true, qp);
				int ex = t.bit("folhas_fechadas") | t.bit("porta_lateral_fechada") | t.bit("maca") | (qp.nextDouble() < 0.8 ? t.bit("giroflex") : 0);
				c = new Carro(t, x, z, p.piso() + 1, rumo, 0, 0, Postura.Apoio.CHAO, pp.cor(), pp.cor2(), 2, 1, semRodas ? 2 : 0, -1, -1, 0, ex, 0,
						qp.nextLong());
			}
			if (cabe(c, p, v, ocupadas)) {
				return c;
			}
		}
		return null;
	}

	/** Cabe no desenho do mundo, com o bloco do meio, sem encostar nas ocupadas (e passa a ocupar). */
	static boolean cabe(Carro c, Predio p, Volume v, Set<Long> ocupadas) {
		if (!Pegada.temMeio(c) && c.tipo().categoria != TipoDeCarro.Categoria.PECA || !Vagas.cabe(c, p, v, List.of())) {
			return false;
		}
		Set<Long> minhas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			long k = ((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL);
			if (ocupadas.contains(k)) {
				return false;
			}
			minhas.add(k);
		}
		ocupadas.addAll(minhas);
		return true;
	}

	/**
	 * O CARRO DE TREINO no pátio de trás: o cortado sem rodas em cima de 4 pilhas de 2 pneus (8 px: o carro sobe meio bloco), ao comprido do
	 * pátio, no meio; o teto ao lado, uma porta caída e o desencarcerador. O que não cabe fica de fora (o carro sem lugar: nada).
	 */
	static void treino(Predio p, Volume v, Retangulo r, SplittableRandom q, Frota.Cidade cidade, List<Carro> veiculos, List<Miudos2C.Miudo> miudos,
			Set<Long> ocupadas) {
		TipoDeCarro t = q.nextBoolean() ? TipoDeCarro.HATCH_SEM_TETO : TipoDeCarro.SEDA_SEM_TETO;
		Carro molde = Resgates.cortado(t, q, cidade, p.semente(), 2);
		boolean virado = q.nextDouble() < Resgates.TETO_VIRADO;
		boolean comFerramenta = q.nextDouble() < DESENCARCERADOR_NO_TREINO;
		int forma = q.nextInt(3);
		int cor = q.nextInt(4);
		boolean emX = r.eixo() == 0;
		float rumo = emX ? 90 : 0;
		double chao = p.piso() + 1;
		double cx = (r.x0() + r.x1() + 1) / 2.0;
		double cz = (r.z0() + r.z1() + 1) / 2.0;
		double comp = t.comprimento / 16.0;
		double longo = emX ? r.x1() - r.x0() + 1 : r.z1() - r.z0() + 1;
		double curto = emX ? r.z1() - r.z0() + 1 : r.x1() - r.x0() + 1;
		if (longo < comp + 1 || curto < 3) {
			return;
		}
		for (double d : new double[] {0, 1, -1, 2, -2}) {
			double x = emX ? cx + d : cx;
			double z = emX ? cz : cz + d;
			Carro carro = new Carro(t, x, z, chao + 0.5, rumo, 0, 0, Postura.Apoio.CHAO, molde.cor(), -1, molde.ferrugem(), 2, 2, -1, -1, 0, 0, 0,
					molde.semente());
			List<Carro> pilhas = new ArrayList<>();
			double yaw = Math.toRadians(rumo);
			double fx = -Math.sin(yaw);
			double fz = Math.cos(yaw);
			for (int eixo : new int[] {t.eixoFrente, t.eixoTras}) {
				for (int lado : new int[] {-1, 1}) {
					double a = eixo / 16.0;
					double b = lado * 0.75;
					pilhas.add(new Carro(TipoDeCarro.PECA_PNEUS_EMPILHADOS, x + fx * a - fz * b, z + fz * a + fx * b, chao, 0, 0, 0, Postura.Apoio.CHAO, 0x2A2A2A,
							-1, 1, 0, 0, -1, -1, 0, 0, 0, molde.semente() ^ (eixo * 31L + lado)));
				}
			}
			// o carro primeiro (a pegada dele já cobre as colunas das pilhas: as pilhas entram debaixo, sem conferir as ocupadas)
			Set<Long> antes = new HashSet<>(ocupadas);
			if (!cabe(carro, p, v, ocupadas)) {
				continue;
			}
			veiculos.add(carro);
			veiculos.addAll(pilhas);
			// o teto ao lado (de um lado do carro, a 2,5 do meio), uma porta caída do outro
			double dx = -fz;
			double dz = fx;
			Carro teto = new Carro(TipoDeCarro.PECA_TETO_DE_CARRO, x + dx * 2.6, z + dz * 2.6, chao, rumo + 12, 0, virado ? 180 : 0, Postura.Apoio.CHAO,
					molde.cor(), -1, molde.ferrugem(), 0, 0, -1, -1, 0, 0, 0, molde.semente() ^ 0x7E70L);
			if (cabe(teto, p, v, ocupadas)) {
				veiculos.add(teto);
			}
			Carro porta = new Carro(TipoDeCarro.PECA_PORTA_DE_CARRO, x - dx * 2.2, z - dz * 2.2, chao, rumo + 80, 0, 0, Postura.Apoio.CHAO, molde.cor(), -1,
					molde.ferrugem(), 0, 0, -1, -1, 0, 0, 0, molde.semente() ^ 0x9077AL);
			if (cabe(porta, p, v, ocupadas)) {
				veiculos.add(porta);
			}
			if (comFerramenta) {
				int mx = (int) Math.floor(x - dx * 2.2 + fx * 1.8);
				int mz = (int) Math.floor(z - dz * 2.2 + fz * 1.8);
				long k = ((long) mx << 32) ^ (mz & 0xFFFFFFFFL);
				if (!ocupadas.contains(k)) {
					miudos.add(new Miudos2C.Miudo(mx, p.piso() + 1, mz, Miudos2C.Coisa.DESENCARCERADOR, forma, cor, Resgates.rumoDoBloco(rumo + 90)));
				}
			}
			antes.clear();
			return;
		}
	}
}
