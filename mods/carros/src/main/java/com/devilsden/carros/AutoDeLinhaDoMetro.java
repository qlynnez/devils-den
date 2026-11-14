package com.devilsden.carros;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Desabamento;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.estrada.Metro4R;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O AUTO DE LINHA PARADO NO TÚNEL DO METRÔ (a 2ª parte da frente 4C, a seção H, 13/11/2026; a lista, a linha via_do_metro, RU 27: "o auto de linha
 * parado no túnel com os cones"; o CONTRATO Metro4R.autoDeLinha da 4R, que marca a fileira em 15% das metrópoles com metrô; o terceiro trilho e
 * o sinal do túnel são dela). O veículo é o tipo novo AUTO_DE_LINHA_DO_METRO (lab/veiculos/auto_de_linha_do_metro.py: a cabine amarela pequena, a
 * plataforma de carga, os dois rodeiros na bitola, o giroflex), posto como os trens do metrô (o VagoesDoMetro: o chão é o topo do trilho; o
 * Estacionar o põe com o bloco do meio na célula mais baixa livre da coluna do meio, nunca no trilho). ⚑ Proposta do agente:
 * <ul>
 * <li>ONDE: em toda fileira que a 4R marca (a raridade é a dela); a via da 4R ou a outra da linha (o sorteio), o meio do veículo no meio da
 * fileira e, se ali não serve, andando pela linha de DESLIZES em DESLIZES; nunca na caixa da estação, no desabamento, na ponta, com uma roda em
 * cima do trilho arrancado ou do trilho sem o boleto; nunca encostado num vagão do metrô; o volume dele dentro do vão do metrô (o Vao do
 * VagoesDoMetro: a casca, a passarela, a luminária, o teto); nenhum cubo do desenho dentro do terceiro trilho da 4R (as peças dele no mundo).</li>
 * <li>AS RODAS NOS TRILHOS: cada rodeiro no topo do trilho debaixo dele (a via contínua, VagoesDoMetro.trilho); o veículo inclina pela diferença
 * (a rampa de até 1 em 8).</li>
 * <li>COMO ESTÁ: amarelo (70%) ou laranja; a ferrugem do metrô; o vidro inteiro 15%, trincado 45%, sem 40%; uma porta aberta em 24%; os amassados
 * de parado; o giroflex em 85%; o guindaste dobrado em 45%; a carga: os trilhos e os dormentes (25%), só os trilhos (20%), só os dormentes (15%), a
 * bobina de cabo (20%), vazia (20%); as caixas de ferramentas e os galões em 55%.</li>
 * <li>OS CONES em volta: NA VIA, os acessórios do modelo (o de pé na frente 75%, o deitado ao lado dele 40%, o de pé atrás 65%: o pé no topo dos
 * dormentes, entre os trilhos; só onde o dormente existe e fica na altura dele, longe dos vagões), porque o lastro em camadas e o trilho não
 * seguram um bloco de cone; e NA PASSARELA do lado dele (a coluna de fora da via, depois da do terceiro trilho), de 2 a 4 miúdos CONE (o cone de
 * pé dos bloqueios), na frente, atrás e ao lado, só na célula de ar com o chão firme do plano embaixo (a passarela de bloco inteiro: a de meia
 * laje, ~metade dos túneis, não segura o cone sem ele flutuar), longe dos sinais do túnel da 4R. Sem nenhum cone sorteado que sirva, o primeiro
 * da via que serve.</li>
 * </ul>
 * Na regra de antes da 4R, o contrato vem vazio e nada sai; fora da 2ª parte da 4C, nada. Conta pura, guardada pela semente do metrô.
 */
public final class AutoDeLinhaDoMetro {
	/** O veículo (o lado, o deslize, a pintura, a carga). */
	public static final long SAL_DO_AUTO = 0xCA77_00A2L;
	/** Os cones (quais lugares da passarela). */
	public static final long SAL_DOS_CONES = 0xCA77_00A3L;
	static final TipoDeCarro TIPO = TipoDeCarro.AUTO_DE_LINHA_DO_METRO;
	/** O quanto (fileiras) o veículo anda pela linha a partir da fileira da 4R quando ela não serve. */
	static final int[] DESLIZES = {0, 6, -6, 12, -12, 18, -18, 24, -24};
	static final double AMARELO = 0.70;
	static final double GIROFLEX = 0.85;
	static final double GUINDASTE = 0.45;
	static final double CAIXAS = 0.55;
	static final int CONES_DE = 2;
	static final int CONES_ATE = 4;
	/**
	 * Os CONES NA VIA (os acessórios do modelo, só de desenho: lab/veiculos/auto_de_linha_do_metro.py): o nome, o meio do pé no modelo (px: x, z;
	 * o pé 2 px abaixo do topo do trilho, no topo dos dormentes) e a chance (⚑ proposta: o de pé da frente, o deitado ao lado dele, o de pé de trás).
	 */
	static final String[] CONES_NA_VIA = {"cone_frente", "cone_frente_caido", "cone_tras"};
	static final double[][] PE_DOS_CONES = {{-4, -65}, {3, -54}, {3, 65}};
	static final double[] CHANCE_DOS_CONES = {0.75, 0.40, 0.65};
	/** O pé dos cones na via (px abaixo do topo do trilho: o topo dos dormentes, GeometriaDoTrilho.TRILHO_ALTO). */
	static final double PE_NA_VIA = -2;
	/** A folga (blocos) da conta do terceiro trilho: o cubo do desenho que entra menos que isto nele não conta (o encosto). */
	static final double FOLGA = 1e-3;

	/**
	 * O auto de linha no túnel: o veículo, os cones (os miúdos, no mundo pelo passo dos miúdos do Estacionar), a linha (o número), a via (o lado do
	 * eixo dela), o sentido (+1: a frente para as fileiras maiores), a fileira do meio (com fração), o deslize (fileiras, a partir da da 4R) e a carga.
	 */
	public record NoTunel(Carro carro, List<Miudos2C.Miudo> cones, int linha, int via, int sentido, double s, int deslize, String carga) {
	}

	private static final Map<Long, Optional<NoTunel>> GUARDADOS = new ConcurrentHashMap<>();

	private AutoDeLinhaDoMetro() {
	}

	static void esquecer() {
		GUARDADOS.clear();
	}

	// ============================================================================================== o que o mundo lê
	/** Os autos de linha das metrópoles que encostam no retângulo (as do ObrasDoMetro), com o meio no retângulo alargado do ALCANCE. */
	public static List<NoTunel> perto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<NoTunel> l = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return l;
		}
		int a = TipoDeCarro.ALCANCE;
		for (PlantaDaMetropole p : r.metropolesPerto(x0, z0, x1, z1, 0)) {
			PlantaDoMetro m = p.metro();
			if (m == null || !m.encosta(x0 - a, z0 - a, x1 + a, z1 + a)) {
				continue;
			}
			doMetro(m).ifPresent(v -> {
				Carro c = v.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					l.add(v);
				}
			});
		}
		return l;
	}

	/** O auto de linha das metrópoles perto do chunk de (x0, z0), como os trens da ferrovia (a cena AUTO_DE_LINHA; o Estacionar o põe). */
	static List<NaFerrovia> doChunk(Rodovias r, int x0, int z0) {
		List<NaFerrovia> l = new ArrayList<>();
		for (NoTunel v : perto(r, x0, z0, x0 + 15, z0 + 15)) {
			l.add(new NaFerrovia(v.carro(), Mecanismo.REPOUSO, NaFerrovia.Cena.AUTO_DE_LINHA, -1, null, Double.NaN, 0));
		}
		return l;
	}

	/** Os cones do chunk de (x0, z0) (só os dele: o passo dos miúdos põe a lista inteira). */
	static List<Miudos2C.Miudo> conesDoChunk(Rodovias r, int x0, int z0) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		for (NoTunel v : perto(r, x0, z0, x0 + 15, z0 + 15)) {
			for (Miudos2C.Miudo m : v.cones()) {
				if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
					l.add(m);
				}
			}
		}
		return l;
	}

	/** O auto de linha do metrô, feito uma vez e guardado pela semente dele (vazio: a 4R não marcou, ou nenhum lugar serve). */
	public static Optional<NoTunel> doMetro(PlantaDoMetro m) {
		if (!RegraDa4C2.ativa() || m == null) {
			return Optional.empty();
		}
		Optional<NoTunel> g = GUARDADOS.get(m.semente());
		if (g != null) {
			return g;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		Optional<NoTunel> feito = Optional.ofNullable(calcular(m));
		Optional<NoTunel> antes = GUARDADOS.putIfAbsent(m.semente(), feito);
		return antes != null ? antes : feito;
	}

	// ============================================================================================== a conta
	/** O auto de linha do metrô (a conta pura, sem guardar), ou null. */
	static NoTunel calcular(PlantaDoMetro m) {
		return calcular(m, null);
	}

	/** O mesmo; 'motivos' (os testes; null no mundo) recebe por que cada lugar tentado não serviu. */
	static NoTunel calcular(PlantaDoMetro m, List<String> motivos) {
		Metro4R.AutoDeLinha a = Metro4R.autoDeLinha(m);
		if (a == null) {
			return null;
		}
		Linha l = null;
		for (Linha li : m.linhas()) {
			if (li.numero() == a.linha()) {
				l = li;
			}
		}
		if (l == null) {
			return null;
		}
		// a ficha: todos os sorteios antes do lugar
		SplittableRandom q = new SplittableRandom(Povoados.mistura(m.semente() ^ SAL_DO_AUTO));
		int cor = Pinturas.tom(q.nextDouble() < AMARELO ? 0xC8A23A : 0xC0702C, q);
		int ferrugem = Pinturas.ferrugemDoMetro(q);
		double uv = q.nextDouble();
		int vidro = uv < 0.15 ? 0 : uv < 0.60 ? 1 : 2;
		double ua = q.nextDouble();
		int aberta = ua < 0.12 ? 0 : ua < 0.24 ? 1 : -1;
		int faltando = q.nextDouble() < 0.06 ? (aberta == 0 ? 1 : 0) : -1;
		int amassado = TIPO.filtrar(Amassado.sortear(Amassado.Situacao.PARADO, q, q.nextBoolean()));
		int extras = q.nextDouble() < GIROFLEX ? TIPO.bit("giroflex") : 0;
		extras |= q.nextDouble() < GUINDASTE ? TIPO.bit("guindaste") : 0;
		double uc = q.nextDouble();
		String carga;
		if (uc < 0.25) {
			extras |= TIPO.bit("carga_trilhos") | TIPO.bit("carga_dormentes");
			carga = "trilhos_e_dormentes";
		} else if (uc < 0.45) {
			extras |= TIPO.bit("carga_trilhos");
			carga = "trilhos";
		} else if (uc < 0.60) {
			extras |= TIPO.bit("carga_dormentes");
			carga = "dormentes";
		} else if (uc < 0.80) {
			extras |= TIPO.bit("carga_bobina");
			carga = "bobina";
		} else {
			carga = "vazia";
		}
		extras |= q.nextDouble() < CAIXAS ? TIPO.bit("caixas") : 0;
		int sentido = q.nextBoolean() ? 1 : -1;
		boolean outraVia = q.nextBoolean();
		int cones = CONES_DE + q.nextInt(CONES_ATE - CONES_DE + 1);
		int naVia = 0;
		for (int k = 0; k < CONES_NA_VIA.length; k++) {
			naVia |= q.nextDouble() < CHANCE_DOS_CONES[k] ? TIPO.bit(CONES_NA_VIA[k]) : 0;
		}
		long semente = q.nextLong();
		Carro ficha = new Carro(TIPO, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, cor, -1, ferrugem, vidro, 0, aberta, faltando, amassado, extras, 0, semente);
		// a via: a da 4R (o lado do trilho que ela achou) ou a outra; o lugar: a fileira dela e, se não serve, andando pela linha
		int v0 = (l.classe() == Classe.RASA ? VagoesDoMetro.VIA_RASA : VagoesDoMetro.VIA_FUNDA) * (a.lado() < 0 ? -1 : 1);
		int[] vias = outraVia ? new int[] {-v0, v0} : new int[] {v0, -v0};
		VagoesDoMetro.Vao vao = new VagoesDoMetro.Vao(m);
		List<VagoesDoMetro.Volume> trens = new ArrayList<>();
		for (VagoesDoMetro.NoMetro v : VagoesDoMetro.daMetropole(m)) {
			trens.add(VagoesDoMetro.Volume.de(v.carro()));
		}
		for (int d : DESLIZES) {
			for (int via : vias) {
				double meio = a.s() + 0.5 + d;
				Carro c = noTrilho(l, via, sentido, meio, ficha);
				String porQue = porQue(m, l, via, c, vao, trens);
				if (porQue != null) {
					if (motivos != null) {
						motivos.add(porQue);
					}
					continue;
				}
				// os cones de bloco na passarela e os cones na via: cada um da via só onde o dormente debaixo dele existe e fica na altura do pé dele,
				// e nenhum vagão está ali; sem nenhum cone (nem o sorteado da via serve, nem a passarela é de bloco inteiro), o primeiro da via que
				// serve (a cena é "com os cones em volta")
				List<Miudos2C.Miudo> naPassarela = cones(m, l, via, sentido, meio, cones, semente);
				int comCones = c.extras();
				for (int k = 0; k < CONES_NA_VIA.length; k++) {
					int bit = TIPO.bit(CONES_NA_VIA[k]);
					if ((naVia & bit) != 0 && coneNaVia(m, l, via, c, PE_DOS_CONES[k], vao, trens)) {
						comCones |= bit;
					}
				}
				for (int k = 0; k < CONES_NA_VIA.length && comCones == c.extras() && naPassarela.isEmpty(); k++) {
					if (coneNaVia(m, l, via, c, PE_DOS_CONES[k], vao, trens)) {
						comCones |= TIPO.bit(CONES_NA_VIA[k]);
					}
				}
				Carro comOsCones = c.comPintura(c.cor(), c.cor2(), comCones);
				if (comCones != c.extras() && !noTerceiroTrilho(m, comOsCones)) {
					c = comOsCones;
				}
				return new NoTunel(c, naPassarela, l.numero(), via, sentido, meio, d, carga);
			}
		}
		return null;
	}

	/**
	 * O veículo nos trilhos da via (o lado do eixo dela), com o meio na fileira 'meio' (com fração) e a frente para 'sentido': cada rodeiro no topo
	 * do trilho debaixo dele (a meia distância encurta pelo cosseno da inclinação: duas voltas bastam, como os pivôs do VagoesDoMetro).
	 */
	static Carro noTrilho(Linha l, int via, int sentido, double meio, Carro f) {
		double meia = TIPO.truque / 16.0;
		double m2 = meia;
		double hA = 0;
		double hB = 0;
		double inc = 0;
		for (int volta = 0; volta < 4; volta++) {
			hA = VagoesDoMetro.trilho(l, meio + sentido * m2);
			hB = VagoesDoMetro.trilho(l, meio - sentido * m2);
			inc = Math.asin(Math.max(-1, Math.min(1, (hA - hB) / (2 * meia))));
			m2 = meia * Math.cos(inc);
		}
		double[] p = VagoesDoMetro.mundo(l, meio, via);
		// a porta do lado da passarela (a de fora da via) não abre: aberta, ela entraria no bloco da passarela (de 1,5 bloco do eixo da via e até
		// 21 px acima do topo do trilho; a porta aberta vai a 1,7 bloco, de 12 a 36 px)
		double[] dir = Trens.direita(VagoesDoMetro.direcao(l, sentido));
		double[] u = VagoesDoMetro.lateral(l);
		int daPassarela = (dir[0] * u[0] + dir[1] * u[1]) * Integer.signum(via) > 0 ? 1 : 0;
		int aberta = f.portaAberta() == daPassarela ? -1 : f.portaAberta();
		Carro c = new Carro(TIPO, p[0], p[1], (hA + hB) / 2, VagoesDoMetro.rumo(l, sentido), (float) Math.toDegrees(inc), 0, Postura.Apoio.CHAO, f.cor(),
				f.cor2(), f.ferrugem(), f.vidro(), 0, aberta, f.portaFaltando(), f.amassado(), f.extras(), 0, f.semente());
		return Amassado.coerente(c, new SplittableRandom(f.semente()));
	}

	/**
	 * Por que o veículo não serve ali (null: serve)? As fileiras dele longe do fim da linha, das caixas das estações, dos desabamentos; cada roda em
	 * cima do trilho inteiro (o plano da coluna da via com o boleto, fora dos arrancados); o volume no vão do metrô; longe dos vagões; nenhum cubo
	 * dentro do terceiro trilho da 4R.
	 */
	static String porQue(PlantaDoMetro m, Linha l, int via, Carro c, VagoesDoMetro.Vao vao, List<VagoesDoMetro.Volume> trens) {
		double[] faixa = VagoesDoMetro.aoLongo(l, c);
		int de = (int) Math.floor(faixa[0]);
		int ate = (int) Math.floor(faixa[1] - 1e-9);
		if (de < l.de() + VagoesDoMetro.LONGE_DO_FIM || ate > l.ate() - VagoesDoMetro.LONGE_DO_FIM) {
			return "o fim da linha";
		}
		for (Estacao e : m.estacoesDa(l.numero())) {
			if (ate >= e.s() - PlantaDoMetro.MEIA_CAIXA - 2 && de <= e.s() + PlantaDoMetro.MEIA_CAIXA + 2) {
				return "a estação";
			}
		}
		for (Desabamento d : m.desabamentos()) {
			if (d.linha() == l.numero() && ate >= d.s0() - 2 && de <= d.s1() + 2) {
				return "o desabamento";
			}
		}
		// as rodas: cada rodeiro em cima do trilho inteiro (o boleto no plano da coluna da via, nenhum pedaço arrancado debaixo da roda)
		double meio = VagoesDoMetro.fileira(l, c.x(), c.z());
		double meia = TIPO.truque / 16.0;
		double raio = TIPO.raioDaRoda / 16.0;
		for (double eixo : new double[] {meio - meia, meio + meia}) {
			for (int s = (int) Math.floor(eixo - raio); s <= (int) Math.floor(eixo + raio); s++) {
				if (m.arrancadoEm(l.numero(), s) != null || !trilhoInteiro(vao, l, s, via)) {
					return "o trilho sem o boleto";
				}
			}
		}
		if (!vao.cabe(c, VagoesDoMetro.AFUNDA_NO_TRILHO)) {
			return "o vão do metrô";
		}
		VagoesDoMetro.Volume eu = VagoesDoMetro.Volume.de(c);
		for (VagoesDoMetro.Volume o : trens) {
			if (eu.encosta(o)) {
				return "um vagão";
			}
		}
		return noTerceiroTrilho(m, c) ? "o terceiro trilho" : null;
	}

	/** A coluna da via na fileira s tem o TRILHO com o boleto (o estado inteiro: nem só os dormentes, nem só o lastro)? */
	static boolean trilhoInteiro(VagoesDoMetro.Vao vao, Linha l, int s, int via) {
		return estadoDaVia(vao, l, s, via) == PlanoDoMetro.TRILHO_INTEIRO;
	}

	/** O estado do TRILHO na coluna da via na fileira s (TRILHO_INTEIRO, SO_DORMENTES, SO_LASTRO), ou -1 (sem o trilho no plano). */
	static int estadoDaVia(VagoesDoMetro.Vao vao, Linha l, int s, int via) {
		Coluna col = vao.coluna(l.x(s, via), l.z(s, via));
		int estado = -1;
		if (col != null) {
			for (Faixa f : col.faixas()) {
				if (f.material() == PlanoDoMetro.Material.TRILHO) {
					estado = PlanoDoMetro.estadoDoTrilho(f.v());
				}
			}
		}
		return estado;
	}

	/**
	 * O cone na via com o meio do pé em 'pe' (px do modelo: x, z) serve? O pé dele no mundo (na pose do veículo) fica em fileiras da via com os
	 * dormentes (o trilho inteiro ou só os dormentes, fora dos arrancados e longe do fim), a até 1 px do topo dos dormentes dali (nada flutuando,
	 * nada enterrado), e nenhum vagão está ali.
	 */
	static boolean coneNaVia(PlantaDoMetro m, Linha l, int via, Carro c, double[] pe, VagoesDoMetro.Vao vao, List<VagoesDoMetro.Volume> trens) {
		double[] w = DesenhoDoModelo.noMundo(c, new double[] {pe[0], PE_NA_VIA, pe[1]});
		double s = VagoesDoMetro.fileira(l, w[0], w[2]);
		for (int f = (int) Math.floor(s - 6 / 16.0); f <= (int) Math.floor(s + 6 / 16.0); f++) {
			int estado = estadoDaVia(vao, l, f, via);
			if (f < l.de() + VagoesDoMetro.LONGE_DO_FIM || f > l.ate() - VagoesDoMetro.LONGE_DO_FIM || m.arrancadoEm(l.numero(), f) != null
					|| estado != PlanoDoMetro.TRILHO_INTEIRO && estado != PlanoDoMetro.SO_DORMENTES) {
				return false;
			}
		}
		if (Math.abs(w[1] - (VagoesDoMetro.trilho(l, s) + PE_NA_VIA / 16)) > 1 / 16.0) {
			return false;
		}
		double[] fr = VagoesDoMetro.direcao(l, 1);
		Trens.Caixa k = new Trens.Caixa(w[0], w[2], fr[0], fr[1], 7 / 16.0, 7 / 16.0);
		for (VagoesDoMetro.Volume o : trens) {
			if (o.caixa().cruza(k, 0.1)) {
				return false;
			}
		}
		return true;
	}

	// ============================================================================================== o terceiro trilho (as peças da 4R)
	/**
	 * As caixas (px no bloco, o desenho olhando para o norte: lab/r4_transporte.py, terceiro) das peças do terceiro trilho de cada forma (o estado da
	 * 4R: 0 inteiro com a tábua, 1 sem a tábua, 2 a tábua caída no lastro, 3 arrancado, 4 torto): {x0, y0, z0, x1, y1, z1}. As giradas (o trilho
	 * torto, a tábua caída) pelo envelope delas.
	 */
	static double[][] pecasDoTerceiro(int forma) {
		// o B.5 nas caixas: com as duas regras da autoauditoria (a das Ruínas, que põe o nível e o desenho no mundo, e a do Carros: na regra de
		// antes do Carros, o auto de linha sai como no main; a reverificação do integrador, 14/11/2026)
		if (com.devilsden.ruinas.RegraDaAutoauditoria.ativa() && RegraDaAutoauditoria.ativa()) {
			return pecasDoTerceiroNaBeira(forma);
		}
		List<double[]> l = new ArrayList<>();
		for (int x : new int[] {1, 7, 13}) {
			l.add(new double[] {x, 0, 11, x + 2, 3, 14});
		}
		if (forma == 4) {
			// o trilho torto: girado 22,5 graus em y em volta de (8, 12,5)
			l.add(girado(new double[] {0, 3, 11.5, 16, 5, 13.5}, 8, 12.5));
		} else if (forma != 3) {
			l.add(new double[] {0, 3, 11.5, 16, 5, 13.5});
		}
		if (forma == 0) {
			l.add(new double[] {0, 6, 10, 16, 7, 15});
			l.add(new double[] {3, 5, 14, 4, 6, 15});
			l.add(new double[] {12, 5, 14, 13, 6, 15});
		} else if (forma == 2) {
			// a tábua caída no lastro, girada 22,5 graus em volta de (8, 5,5)
			l.add(girado(new double[] {1, 0, 3, 15, 1, 8}, 8, 5.5));
		}
		return l.toArray(new double[0][]);
	}

	/**
	 * As caixas das peças do terceiro trilho no desenho NOVO (a autoauditoria final, a volta do integrador, 13/11/2026; o lab/r4_transporte.py,
	 * terceiro): do lado de fora do trilho de fora da via, de 5 a 10 px (o trilho de fora corre de 11 a 13 px, no lado da via da coluna da
	 * beira; o desenho de antes punha o terceiro trilho de 11 a 14, em cima dele quando o B.5 subiu o nível): os isoladores de 6,5 a 9,5, o
	 * trilho de 7 a 9 (o torto, de 6 a 8, girado em volta de z 7), a tábua de 5 a 10 com os suportes nos isoladores de fora, a tábua caída de
	 * 1,5 a 3,5 girada em volta de z 2,5.
	 */
	static double[][] pecasDoTerceiroNaBeira(int forma) {
		List<double[]> l = new ArrayList<>();
		// a reverificação do integrador (14/11/2026): os isoladores até 3,5 (o topo fora do plano dos dormentes da via), a tábua deitada no
		// trilho (de 5 a 6, longe da corda do truque dos vagões) e a tábua caída de 1 a 3 (fora da laje do lastro da via)
		for (int x : new int[] {1, 7, 13}) {
			l.add(new double[] {x, 0, 6.5, x + 2, 3.5, 9.5});
		}
		if (forma == 4) {
			l.add(girado(new double[] {0, 3, 6, 16, 5, 8}, 8, 7));
		} else if (forma != 3) {
			l.add(new double[] {0, 3, 7, 16, 5, 9});
		}
		if (forma == 0) {
			l.add(new double[] {0, 5, 5, 16, 6, 10});
			l.add(new double[] {1.5, 3.5, 6.5, 2.5, 5, 7});
			l.add(new double[] {13.5, 3.5, 6.5, 14.5, 5, 7});
		} else if (forma == 2) {
			l.add(girado(new double[] {4, 1, 1.5, 12, 3, 3.5}, 8, 2.5));
		}
		return l.toArray(new double[0][]);
	}

	/** O envelope da caixa girada 22,5 graus em y em volta de (cx, cz). */
	private static double[] girado(double[] k, double cx, double cz) {
		double c = Math.cos(Math.toRadians(22.5));
		double s = Math.sin(Math.toRadians(22.5));
		double[] e = {Double.MAX_VALUE, k[1], Double.MAX_VALUE, -Double.MAX_VALUE, k[4], -Double.MAX_VALUE};
		for (int i = 0; i < 4; i++) {
			double x = ((i & 1) == 0 ? k[0] : k[3]) - cx;
			double z = ((i & 2) == 0 ? k[2] : k[5]) - cz;
			double gx = cx + x * c - z * s;
			double gz = cz + x * s + z * c;
			e[0] = Math.min(e[0], gx);
			e[3] = Math.max(e[3], gx);
			e[2] = Math.min(e[2], gz);
			e[5] = Math.max(e[5], gz);
		}
		return e;
	}

	/**
	 * As caixas do terceiro trilho t ({x, y, z, forma, s, linha, rumo para fora, ...}: Metro4R.terceirosDoPlano) no mundo (blocos): o desenho
	 * girado pela facing dele (o rumo para fora; a do bloco da 4R gira o modelo como o blockstate: 90 graus por passo, no sentido do relógio visto
	 * de cima).
	 */
	static List<double[]> caixasDoTerceiro(int[] t) {
		List<double[]> l = new ArrayList<>();
		int giro = t[6] & 3;
		// a autoauditoria final (13/11/2026, o item B.5): o desenho sobe o nível da peça (t[9], o BlocosDa4R.NIVEL_16), com o lastro embaixo
		int nivel = t.length > 9 && RegraDaAutoauditoria.ativa() ? t[9] : 0;
		if (nivel > 0) {
			l.add(new double[] {t[0], t[1], t[2], t[0] + 1, t[1] + nivel / 16.0, t[2] + 1});
		}
		for (double[] k : pecasDoTerceiro(t[3])) {
			double[] a = noBloco(k[0], k[2], giro);
			double[] b = noBloco(k[3], k[5], giro);
			l.add(new double[] {t[0] + Math.min(a[0], b[0]) / 16, t[1] + (k[1] + nivel) / 16, t[2] + Math.min(a[1], b[1]) / 16, t[0] + Math.max(a[0], b[0]) / 16,
				t[1] + (k[4] + nivel) / 16, t[2] + Math.max(a[1], b[1]) / 16});
		}
		return l;
	}

	/** O ponto (x, z) do desenho (px no bloco) girado 'giro' passos de 90 graus (0 norte, 1 leste, 2 sul, 3 oeste), como o blockstate. */
	static double[] noBloco(double x, double z, int giro) {
		return switch (giro) {
			case 1 -> new double[] {16 - z, x};
			case 2 -> new double[] {16 - x, 16 - z};
			case 3 -> new double[] {z, 16 - x};
			default -> new double[] {x, z};
		};
	}

	/** Algum cubo do desenho do veículo (os que o jogo desenha nele: o envelope dos cantos no mundo) entra numa peça do terceiro trilho da 4R? */
	static boolean noTerceiroTrilho(PlantaDoMetro m, Carro c) {
		List<double[]> pecas = terceirosPerto(m, c);
		if (pecas.isEmpty()) {
			return false;
		}
		for (double[] k : cubosNoMundo(c)) {
			for (double[] p : pecas) {
				if (k[0] < p[3] - FOLGA && k[3] > p[0] + FOLGA && k[1] < p[4] - FOLGA && k[4] > p[1] + FOLGA && k[2] < p[5] - FOLGA && k[5] > p[2] + FOLGA) {
					return true;
				}
			}
		}
		return false;
	}

	/** As caixas (no mundo) das peças do terceiro trilho dos chunks das colunas do veículo, a até 1 bloco dele. */
	static List<double[]> terceirosPerto(PlantaDoMetro m, Carro c) {
		Set<Long> colunas = new HashSet<>();
		Set<Long> chunks = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					colunas.add(((long) (cel.x() + dx) << 32) ^ ((cel.z() + dz) & 0xFFFFFFFFL));
					chunks.add(((long) Math.floorDiv(cel.x() + dx, 16) << 32) ^ (Math.floorDiv(cel.z() + dz, 16) & 0xFFFFFFFFL));
				}
			}
		}
		List<double[]> l = new ArrayList<>();
		for (long k : chunks) {
			int cx = (int) (k >> 32) * 16;
			int cz = (int) k * 16;
			for (int[] t : Metro4R.terceirosDoPlano(m, PlanoDoMetro.doChunk(m, cx, cz))) {
				if (colunas.contains(((long) t[0] << 32) ^ (t[2] & 0xFFFFFFFFL))) {
					l.addAll(caixasDoTerceiro(t));
				}
			}
		}
		return l;
	}

	/** O comprimento (px no modelo) dos pedaços do cubo comprido na conta do terceiro trilho (cubosNoMundo, com os consertos da autoauditoria). */
	static final double PEDACO = 4;

	/**
	 * O envelope no mundo de cada cubo que o jogo desenha no veículo (os oito cantos postos na pose): {x0, y0, z0, x1, y1, z1}. ⛑ A reverificação
	 * do integrador (14/11/2026): o envelope de um cubo comprido do veículo inclinado sobe e desce o comprimento inteiro dele (o painel do lado
	 * do auto de linha, de 6 blocos, na rampa de 4,9 graus: 8 px), e a conta achava o isolador do terceiro trilho dentro dele com o painel 6 px
	 * acima; com os consertos (a RegraDaAutoauditoria do Carros), o cubo vai em pedaços de até PEDACO px ao longo do lado mais comprido, o
	 * envelope de cada um. Na regra de antes, o envelope inteiro (o do main).
	 */
	static List<double[]> cubosNoMundo(Carro c) {
		List<double[]> l = new ArrayList<>();
		boolean emPedacos = RegraDaAutoauditoria.ativa();
		try {
			for (DesenhoDoModelo.Cubo k : DesenhoDoModelo.cubos(c.tipo())) {
				if (!DesenhoDoModelo.desenhado(k, c)) {
					continue;
				}
				float[] de = k.de();
				float[] ate = k.ate();
				int eixo = 0;
				for (int i = 1; i < 3; i++) {
					if (Math.abs(ate[i] - de[i]) > Math.abs(ate[eixo] - de[eixo])) {
						eixo = i;
					}
				}
				int partes = emPedacos ? Math.max(1, (int) Math.ceil(Math.abs(ate[eixo] - de[eixo]) / PEDACO - 1e-9)) : 1;
				for (int j = 0; j < partes; j++) {
					double a0 = de[eixo] + (ate[eixo] - de[eixo]) * j / (double) partes;
					double a1 = de[eixo] + (ate[eixo] - de[eixo]) * (j + 1) / (double) partes;
					double[] e = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
					for (int i = 0; i < 8; i++) {
						double[] q = {(i & 1) == 0 ? de[0] : ate[0], (i & 2) == 0 ? de[1] : ate[1], (i & 4) == 0 ? de[2] : ate[2]};
						q[eixo] = ((i >> eixo) & 1) == 0 ? a0 : a1;
						double[] w = DesenhoDoModelo.noMundo(c, k.conta(q[0], q[1], q[2]));
						for (int t = 0; t < 3; t++) {
							e[t] = Math.min(e[t], w[t]);
							e[t + 3] = Math.max(e[t + 3], w[t]);
						}
					}
					l.add(e);
				}
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return l;
	}

	// ============================================================================================== os cones
	/**
	 * Os cones na passarela do lado do veículo (a coluna da via mais 2 para fora: a do terceiro trilho fica entre elas), na frente e atrás dele (a 1
	 * e a 2,5 fileiras das pontas) e ao lado do meio: os 'quantos' primeiros lugares que servem, na ordem sorteada (SAL_DOS_CONES). Serve a célula
	 * de ar do plano com o chão firme embaixo (o topo inteiro de um bloco que não é a via), longe dos sinais do túnel da 4R.
	 */
	static List<Miudos2C.Miudo> cones(PlantaDoMetro m, Linha l, int via, int sentido, double meio, int quantos, long semente) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_DOS_CONES));
		double meioComprimento = TIPO.comprimento / 32.0;
		double frente = meio + sentido * meioComprimento;
		double tras = meio - sentido * meioComprimento;
		List<Double> lugares = new ArrayList<>(List.of(frente + sentido * 1.0, tras - sentido * 1.0, frente + sentido * 2.5, tras - sentido * 2.5, meio));
		Composicoes.embaralhar(lugares, q);
		int passarela = via + 2 * Integer.signum(via);
		VagoesDoMetro.Vao vao = new VagoesDoMetro.Vao(m);
		List<Miudos2C.Miudo> l2 = new ArrayList<>();
		Set<Integer> fileiras = new HashSet<>();
		for (double u : lugares) {
			if (l2.size() >= quantos) {
				break;
			}
			int s = (int) Math.floor(u);
			if (!fileiras.add(s) || Math.floorMod(s - l.de(), Metro4R.SINAL_A_CADA) >= Metro4R.SINAL_A_CADA / 2 - 1
					&& Math.floorMod(s - l.de(), Metro4R.SINAL_A_CADA) <= Metro4R.SINAL_A_CADA / 2 + 1) {
				continue;
			}
			int x = l.x(s, passarela);
			int z = l.z(s, passarela);
			Coluna col = vao.coluna(x, z);
			if (col == null) {
				continue;
			}
			int y0 = (int) Math.floor(VagoesDoMetro.trilho(l, s + 0.5));
			for (int y = y0; y <= y0 + 3; y++) {
				double[] aqui = VagoesDoMetro.solido(col, y);
				double[] baixo = VagoesDoMetro.solido(col, y - 1);
				if (aqui == null && baixo != null && baixo[1] >= 1 - 1e-9 && baixo[2] == 0) {
					l2.add(new Miudos2C.Miudo(x, y, z, Miudos2C.Coisa.CONE, 0, 0, q.nextInt(4)));
					break;
				}
			}
		}
		return List.copyOf(l2);
	}

	// ============================================================================================== a busca (o /dd veiculos4c)
	/** Os autos de linha dos metrôs das metrópoles da busca, com o meio no retângulo (a mesma conta do mundo). */
	static void achar(List<Planta> cidades, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		for (Planta p : cidades) {
			if (!(p instanceof PlantaDaMetropole pm) || pm.metro() == null) {
				continue;
			}
			doMetro(pm.metro()).ifPresent(v -> {
				Carro c = v.carro();
				if (c.x() >= x0 && c.x() <= x1 + 1 && c.z() >= z0 && c.z() <= z1 + 1) {
					l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(Locale.ROOT,
							"auto de linha no túnel do metrô (a linha %d, a via %d, %s, %d cones) em (%.1f, %.1f, %.1f)", v.linha(), v.via(), v.carga(),
							v.cones().size(), c.x(), c.chao(), c.z())), c, null, null));
				}
			});
		}
	}

	// ============================================================================================== a vitrine (VitrineDa4C)
	/**
	 * Os itens da vitrine (os jeitos de carregar): os trilhos e os dormentes com o guindaste e as caixas (amarelo), a bobina com as caixas (laranja,
	 * a porta aberta) e a plataforma vazia sem o giroflex (amarelo, o vidro trincado); o chão do modelo no chão da vitrine.
	 */
	public static List<Carro> vitrine(double x0, int passo, double z, double y, float rumo) {
		String[][] cargas = {{"giroflex", "guindaste", "carga_trilhos", "carga_dormentes", "caixas"}, {"giroflex", "carga_bobina", "caixas"}, {}};
		int[] cores = {0xC8A23A, 0xC0702C, 0xC8A23A};
		List<Carro> l = new ArrayList<>();
		for (int i = 0; i < cargas.length; i++) {
			int e = 0;
			for (String n : cargas[i]) {
				e |= TIPO.bit(n);
			}
			l.add(new Carro(TIPO, x0 + i * passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, cores[i], -1, 1 + i % 2, i == 2 ? 1 : 0, 0, i == 1 ? 1 : -1, -1, 0,
					e, 0, 0xA7D0L + i));
		}
		return l;
	}

	/** Os dois cones da vitrine do auto de linha: um na frente e um atrás dele, no chão (o item da vitrine, pelo rumo). */
	public static List<Miudos2C.Miudo> conesDaVitrine(Carro c) {
		List<Miudos2C.Miudo> l = new ArrayList<>();
		if (c == null || c.tipo() != TIPO) {
			return l;
		}
		double yaw = Math.toRadians(c.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double a = TIPO.comprimento / 32.0 + 1.2;
		for (int k : new int[] {-1, 1}) {
			l.add(new Miudos2C.Miudo((int) Math.floor(c.x() + fx * a * k), (int) Math.floor(c.chao() + 1e-6), (int) Math.floor(c.z() + fz * a * k),
					Miudos2C.Coisa.CONE, 0, 0, 0));
		}
		return l;
	}
}
