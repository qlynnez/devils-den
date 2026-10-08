package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.NaFerrovia.Cena;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.carros.Trens.NaVia;
import com.devilsden.ruinas.cidade.PlantaDoTerminal;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.FerroviaNoChao;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * OS TRENS E O MAQUINÁRIO NO MUNDO (M4A1b, parte 2: o mod Carros, o nível 3; lê a planta do terminal, o nível 2, e o perfil e
 * as obras dos trilhos; ninguém do Ruínas lê isto). Os pedidos do dono (06/10/2026): "Trens e maquinário: esparsos, muitas
 * vezes descarrilados e enferrujados... a cada 10 galpões de estoque, 2 trens e 2 maquinários; bem menos frequentes que os
 * carros"; "Todas as estruturas devem apresentar efeitos de decadência e destruição"; D4 (07/10/2026): os galpões só no pátio da
 * metrópole. O resto é proposta do agente (o estudo dos trens, 4 e 5, e o dos pátios, 5.2; a crítica do M4A1, 2.7):
 * <ul>
 * <li>QUANTOS: os do lugar (a metrópole com terminal), da planta: PlantaDoTerminal.trens() composições e maquinasSoltas()
 * máquinas (o pórtico, o maquinário que sobra, já é blocos). Todos acham lugar: cada cena tem as outras de reserva, e o pátio
 * aceita a composição encurtada.</li>
 * <li>ONDE FICA CADA TREM (o dado do lugar): no PÁTIO 35% (PARADO numa via livre, 40% deles na via de carga, junto do cais; sem
 * locomotiva, os VAGOES_SOLTOS), DESCARRILADO na garganta 20% (os primeiros com o truque da frente fora do trilho, na agulha),
 * e na LINHA 45%, de LINHA_DE a LINHA_ATE blocos da ponta dela no pátio (no máximo até o meio menos 100: o outro lado é da
 * outra metrópole): a SANFONA em 60% e PARADO NA_LINHA em 40%. Uns 47% descarrilados ("muitas vezes descarrilados"). Na
 * linha, só no LEITO, longe das pontes, dos túneis, das passagens (LONGE_DAS_ZONAS além da zona de cada uma), de outro
 * trilho, das rodovias e das reservas (as estações); a sanfona prefere logo depois de um pedaço arrancado (a causa e o efeito).</li>
 * <li>A COMPOSIÇÃO: 1 locomotiva (65%), 2 (25%, a segunda de costas em metade) ou nenhuma (10%; no pátio, 30%); de 4 a 14
 * vagões na linha, de 2 a 12 no pátio, de 2 a 7 na garganta; o trem de um tipo só (55%) ou misto (o fechado 30, o tanque 20,
 * a gôndola 25, a plataforma 25); a plataforma com dois contêineres de 20 pés (35%), um de 40 (35%), um de 20 (15%) ou vazia;
 * o fechado com a porta corrida em 30%. A pintura, a ferrugem (Pinturas.daFerrovia: a companhia é a da linha) e os amassados de
 * cada um.</li>
 * <li>NO TRILHO, o chão é o topo do trilho debaixo dos truques (Trens.naVia); FORA DELE, o chão da construção (Trens.Chao): a
 * coroa, o ombro, a berma e o talude. O truque arrancado (TRUQUE) fica jogado ao lado (o pedido do dono de peças perto).</li>
 * <li>AS MÁQUINAS (Maquinas): a EMPILHADEIRA no deque de uma doca, a REACH_STACKER num corredor junto das pilhas, o
 * AUTO_DE_LINHA numa via do pátio ou na linha perto dele.</li>
 * <li>NADA SE ENCOSTA: o retângulo de cada veículo (Trens.Caixa) fica a FOLGA dos outros do lugar (o teste dos eixos
 * separados), fora dos lotes do terminal (menos as máquinas, que são deles) e longe das rodovias.</li>
 * </ul>
 * OS SORTEIOS: SplittableRandom com os sais próprios (SAL_LUGAR, SAL_VEICULO, SAL_SANFONA e o das máquinas,
 * Maquinas.SAL_MAQUINA), pela semente da metrópole (nunca a crua). Tudo é guardado pela semente da metrópole ("get, calcular
 * fora, putIfAbsent"): a ordem dos chunks não muda nada.
 */
public final class Composicoes {
	// ------------------------------------------------------------------------- onde fica cada trem (proposta do agente)
	static final double NO_PATIO = 0.35;
	static final double NA_GARGANTA = 0.20;
	static final double SANFONA = 0.60;
	/** No pátio, a via de carga (junto do cais) em primeiro lugar nesta parte dos trens parados. */
	static final double NO_CAIS = 0.4;
	/** Na linha: de LINHA_DE a LINHA_ATE blocos da ponta dela no pátio, de PASSO_DA_BUSCA em PASSO_DA_BUSCA, numa ordem embaralhada. */
	static final double LINHA_DE = 400;
	static final double LINHA_ATE = 3000;
	/** Até onde (blocos, do terminal) os veículos de um lugar podem ficar: o fim da busca na linha e a curva dela (as ferramentas). */
	public static final double ALCANCE_DOS_TRENS = LINHA_ATE + 600;
	static final double PASSO_DA_BUSCA = 40;
	/** Longe das zonas de passagem (além da meia zona), das pontes e dos túneis; entre duas cenas na mesma linha. */
	static final double LONGE_DAS_ZONAS = 30;
	static final double LONGE_DAS_OBRAS = 16;
	static final double ENTRE_CENAS = 60;
	/** A folga entre os retângulos de dois veículos (o teste dos eixos separados). */
	static final double FOLGA = 0.3;
	/**
	 * A sanfona: os cantos a até isto do eixo (o que rolou do aterro, até ROLOU); o maior vão entre a base de um veículo fora do
	 * trilho e o chão (a seção do trilho já dá ~0,6: a coroa no T, a berma 8 px abaixo e o chão ao lado; o vagão deitado por cima
	 * da valeta da berma).
	 */
	static final double NO_EIXO = 11;
	static final double ROLOU = 16;
	static final double VARIACAO = 0.85;
	/**
	 * A sanfona só onde o trilho não fica no corte (o topo do lastro até CORTE_DA_SANFONA abaixo do natural do perfil: a parede do
	 * corte não deixa o vagão sair) nem num aterro alto (até ATERRO_DA_SANFONA acima: no aterro de 3 ou mais, o que saiu rola até
	 * o pé dele).
	 */
	static final double CORTE_DA_SANFONA = 1.0;
	static final double ATERRO_DA_SANFONA = 4.5;
	/** O que a busca do chunk alarga: os terminais (o pátio, a garganta, os lotes) e as linhas (a sanfona e o veículo). */
	static final double ALCANCE_DO_LUGAR = 240;
	static final double FAIXA_DA_LINHA = 28;
	/** A busca das metrópoles donas de uma linha, em volta das pontas dela (a chave fica a até ~770 do para-choque). */
	static final double DONO_DA_LINHA = 900;

	static final long SAL_LUGAR = 0xCA77_000CL;
	static final long SAL_VEICULO = 0xCA77_000DL;
	static final long SAL_SANFONA = 0xCA77_000EL;

	private static final Map<Long, List<NaFerrovia>> LUGARES = new ConcurrentHashMap<>();
	private static final Map<Long, List<Dono>> DONOS = new ConcurrentHashMap<>();

	private Composicoes() {
	}

	// ======================================================================================= o que o mundo lê
	/**
	 * Os veículos da ferrovia cujo meio fica no retângulo (alargado do ALCANCE do maior veículo): os dos lugares com o terminal
	 * perto e os das linhas que passam perto (os trens de cada metrópole ficam nas linhas que saem do pátio dela).
	 */
	public static List<NaFerrovia> perto(Rodovias r, int x0, int z0, int x1, int z1) {
		Map<Long, Povoado> lugares = new TreeMap<>();
		for (PlantaDoTerminal p : r.terminaisPerto(x0, z0, x1, z1, ALCANCE_DO_LUGAR)) {
			Povoado m = p.terminal().metropole();
			lugares.put(m.semente(), m);
		}
		for (Trilho t : r.ferrovias().trilhosPerto(x0, z0, x1, z1, FAIXA_DA_LINHA)) {
			if (t.papel() != Papel.LINHA) {
				continue;
			}
			// só a metrópole da ponta de onde o chunk fica a até ALCANCE_DOS_TRENS ao longo da linha (os trens dela ficam ali)
			Posicao q = Trens.posicao(t.trecho(), (x0 + x1 + 1) / 2.0, (z0 + z1 + 1) / 2.0);
			for (Dono d : donosDaLinha(r, t)) {
				double daqui = d.desdeAqui() ? q.estacao() : t.trecho().comprimento() - q.estacao();
				if (daqui <= ALCANCE_DOS_TRENS) {
					lugares.put(d.metropole().semente(), d.metropole());
				}
			}
		}
		List<NaFerrovia> saida = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE;
		for (Povoado m : lugares.values()) {
			PlantaDoTerminal p = r.plantaDoTerminal(m);
			if (p == null) {
				continue;
			}
			for (NaFerrovia v : doLugar(r, p)) {
				Carro c = v.carro();
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(v);
				}
			}
		}
		return saida;
	}

	/** Os veículos da ferrovia do lugar (a metrópole do terminal), calculados uma vez e guardados. */
	public static List<NaFerrovia> doLugar(Rodovias r, PlantaDoTerminal p) {
		long chave = p.terminal().metropole().semente();
		List<NaFerrovia> guardados = LUGARES.get(chave);
		if (guardados != null) {
			return guardados;
		}
		if (LUGARES.size() > 1024) {
			LUGARES.clear();
		}
		List<NaFerrovia> feitos = calcular(r, p);
		List<NaFerrovia> antes = LUGARES.putIfAbsent(chave, feitos);
		return antes != null ? antes : feitos;
	}

	/** Esquece o que foi guardado (os testes da ordem dos chunks: um mundo novo, outra ordem). */
	static void esquecer() {
		LUGARES.clear();
		DONOS.clear();
	}

	/** Uma metrópole (com terminal) dona de uma ponta da linha: se a linha sai do pátio dela pela estação 0. */
	record Dono(Povoado metropole, boolean desdeAqui) {
	}

	/** As metrópoles (com terminal) cujos trens podem ficar na linha: as das pontas dela, pela semente do trilho. */
	static List<Dono> donosDaLinha(Rodovias r, Trilho t) {
		List<Dono> guardados = DONOS.get(t.semente());
		if (guardados != null) {
			return guardados;
		}
		List<Dono> saida = new ArrayList<>();
		Trecho tr = t.trecho();
		int n = tr.xs().length - 1;
		for (double[] p : new double[][] {{tr.xs()[0], tr.zs()[0]}, {tr.xs()[n], tr.zs()[n]}}) {
			int x = (int) Math.floor(p[0]);
			int z = (int) Math.floor(p[1]);
			for (Terminais.Terminal tt : r.ferrovias().terminaisPerto(x, z, x, z, DONO_DA_LINHA)) {
				Povoado m = tt.metropole();
				if (saida.stream().anyMatch(d -> d.metropole().equals(m))) {
					continue;
				}
				for (Povoado o : r.ferrovias().ligadas(m)) {
					Ferrovias.Linha l = r.ferrovias().linha(m, o);
					if (l != null && l.trilho().semente() == t.semente()) {
						saida.add(new Dono(m, l.de().equals(m)));
						break;
					}
				}
			}
		}
		if (DONOS.size() > 4096) {
			DONOS.clear();
		}
		List<Dono> antes = DONOS.putIfAbsent(t.semente(), List.copyOf(saida));
		return antes != null ? antes : List.copyOf(saida);
	}

	/** O cálculo do lugar, sem guardar (os testes comparam duas contas). */
	static List<NaFerrovia> calcular(Rodovias r, PlantaDoTerminal p) {
		return List.copyOf(conta(r, p).veiculos);
	}

	/** A conta inteira do lugar (os veículos e as medidas: as trocas de cena e as composições encurtadas). */
	static Lugar conta(Rodovias r, PlantaDoTerminal p) {
		Lugar l = new Lugar(r, p);
		for (int i = 0; i < p.trens(); i++) {
			l.trem(i);
		}
		Maquinas.por(l, p.maquinasSoltas());
		return l;
	}

	// ====================================================================================== as composições
	/** Um veículo da composição: o tipo, se está de costas (a segunda locomotiva) e a semente dele. */
	record Membro(TipoDeCarro tipo, boolean deCostas, long semente) {
		/** O passo (blocos, de engate a engate). */
		double passo() {
			return this.tipo.passo / 16.0;
		}
	}

	/** O comprimento (blocos) da composição, de engate a engate. */
	static double comprimento(List<Membro> c) {
		double l = 0;
		for (Membro m : c) {
			l += m.passo();
		}
		return l;
	}

	/** Os tipos de vagão do trem misto e o peso de cada um (o estudo dos trens, 5.1). */
	private static final TipoDeCarro[] VAGOES = {TipoDeCarro.VAGAO_FECHADO, TipoDeCarro.VAGAO_TANQUE, TipoDeCarro.GONDOLA, TipoDeCarro.PLATAFORMA};
	private static final double[] PESOS_DOS_VAGOES = {0.30, 0.20, 0.25, 0.25};

	private static TipoDeCarro vagao(double u) {
		for (int i = 0; i < VAGOES.length; i++) {
			u -= PESOS_DOS_VAGOES[i];
			if (u < 0) {
				return VAGOES[i];
			}
		}
		return VAGOES[VAGOES.length - 1];
	}

	/**
	 * A composição (da cabeça para a cauda): as locomotivas na frente e os vagões. 'onde': 0 o pátio, 1 a garganta, 2 a linha.
	 * A cabeça é o primeiro.
	 */
	static List<Membro> compor(SplittableRandom r, int onde, long semente) {
		double ul = r.nextDouble();
		int locomotivas = onde == 0 ? (ul < 0.30 ? 0 : ul < 0.80 ? 1 : 2) : (ul < 0.10 ? 0 : ul < 0.75 ? 1 : 2);
		double meio = (r.nextDouble() + r.nextDouble()) / 2;
		int vagoes = onde == 2 ? 4 + (int) (meio * 11) : onde == 0 ? 2 + (int) (meio * 11) : 2 + (int) (meio * 6);
		boolean unitario = r.nextDouble() < 0.55;
		TipoDeCarro dele = vagao(r.nextDouble());
		boolean costas = r.nextBoolean();
		List<Membro> c = new ArrayList<>();
		for (int i = 0; i < locomotivas; i++) {
			c.add(new Membro(TipoDeCarro.LOCOMOTIVA, i == 1 && costas, Povoados.mistura(semente ^ (i + 1) * 0x51A7_C0DEL)));
		}
		for (int i = 0; i < vagoes; i++) {
			TipoDeCarro t = unitario ? dele : vagao(r.nextDouble());
			c.add(new Membro(t, false, Povoados.mistura(semente ^ (i + 101) * 0x51A7_C0DEL)));
		}
		return c;
	}

	// =========================================================================================== o lugar
	/** Uma linha do lugar: o trilho e se ele sai do pátio pela estação 0 (senão, pela última). */
	record Linha(Trilho trilho, boolean desdeAqui) {
		/** A estação do trilho a 'daqui' blocos da ponta do pátio. */
		double estacao(double daqui) {
			return this.desdeAqui ? daqui : this.trilho.trecho().comprimento() - daqui;
		}

		/** A distância (blocos, ao longo) da estação até a ponta do pátio. */
		double daqui(double estacao) {
			return this.desdeAqui ? estacao : this.trilho.trecho().comprimento() - estacao;
		}
	}

	/** Um lugar na linha achado pela busca: a linha, a estação de referência e o sentido. */
	record NaLinha(Linha linha, double estacao, int sentido) {
	}

	/** O estado sorteado de um veículo (antes do lugar): a pintura, a ferrugem, o vidro, as portas, os amassados de parado e a carga. */
	record Ficha(int cor, int cor2, int extras, int ferrugem, int vidro, int portaAberta, int portaFaltando, int amassado, float corrida, int carga,
			long semente) {
	}

	/** A ficha do veículo pela semente dele (sorteio próprio, SAL_VEICULO), com a companhia da linha. */
	static Ficha ficha(TipoDeCarro t, long semente, long companhia) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(semente ^ SAL_VEICULO));
		Pinturas.Pintura p = Pinturas.daFerrovia(t, companhia, q);
		int ferrugem = Pinturas.ferrugemDaFerrovia(q);
		boolean temVidro = t == TipoDeCarro.LOCOMOTIVA || t == TipoDeCarro.AUTO_DE_LINHA || t == TipoDeCarro.REACH_STACKER;
		double uv = q.nextDouble();
		int vidro = !temVidro ? 0 : uv < 0.15 ? 0 : uv < 0.60 ? 1 : 2;
		double ua = q.nextDouble();
		double chanceAberta = switch (t) {
			case VAGAO_FECHADO -> 0.30;
			case CONTEINER_20, CONTEINER_40 -> 0.20;
			case LOCOMOTIVA, AUTO_DE_LINHA, REACH_STACKER -> 0.15;
			case VAGAO_TANQUE -> 0.10;
			default -> 0;
		};
		int aberta = -1;
		if (ua < chanceAberta) {
			int portas = t.portas;
			if ((portas & TipoDeCarro.TAMPA) != 0 && (portas & 3) == 0) {
				aberta = 2;
			} else if ((portas & 3) != 0) {
				aberta = (portas & 3) == 3 ? (q.nextBoolean() ? 0 : 1) : (portas & 1) != 0 ? 0 : 1;
			}
		}
		int faltando = (t == TipoDeCarro.LOCOMOTIVA || t == TipoDeCarro.AUTO_DE_LINHA) && q.nextDouble() < 0.06 ? (q.nextBoolean() ? 0 : 1) : -1;
		if (faltando == aberta) {
			aberta = -1;
		}
		int amassado = t.filtrar(Amassado.sortear(Amassado.Situacao.PARADO, q, q.nextBoolean()));
		float corrida = (float) (0.2 + 0.8 * q.nextDouble());
		double uc = q.nextDouble();
		int carga = t != TipoDeCarro.PLATAFORMA ? 0 : uc < 0.35 ? 1 : uc < 0.70 ? 2 : uc < 0.85 ? 3 : 0;
		return new Ficha(p.cor(), p.cor2(), p.extras(), ferrugem, vidro, aberta, faltando, amassado, corrida, carga, q.nextLong());
	}

	/** O Carro da ficha no lugar, com os amassados dados (já filtrados pelo tipo) e as coerências (Amassado.coerente). */
	static Carro carro(TipoDeCarro t, Ficha f, double x, double z, double chao, float rumo, float inclinacao, float rolagem, Postura.Apoio apoio,
			int rodas, int amassado) {
		Carro c = new Carro(t, x, z, chao, rumo, inclinacao, rolagem, apoio, f.cor(), f.cor2(), f.ferrugem(), f.vidro(), rodas, f.portaAberta(),
				f.portaFaltando(), t.filtrar(amassado), f.extras(), 0, f.semente());
		return Amassado.coerente(c, new SplittableRandom(f.semente()));
	}

	/**
	 * A conta de um lugar: os veículos já postos, os retângulos deles (o teste dos eixos separados), as estações ocupadas de cada
	 * trilho (pela semente) e as linhas da metrópole.
	 */
	static final class Lugar {
		final Rodovias r;
		final FerroviaNoChao f;
		final PlantaDoTerminal p;
		final Povoado m;
		final long semente;
		final List<NaFerrovia> veiculos = new ArrayList<>();
		final List<Caixa> caixas = new ArrayList<>();
		final Map<Long, List<double[]>> ocupado = new HashMap<>();
		final List<Linha> linhas = new ArrayList<>();
		final List<Trilho> doPatio;
		final Trens.Chao chaoDoPatio;
		final long companhia;
		/** Quantas vezes a composição teve de ir para outra cena, ou encurtar (as medidas). */
		int trocas;
		int encurtadas;
		/** Por que uma cena não coube (as medidas): 0 a sanfona sem lugar na linha, 1 a cabeça dela não coube, 2 o trem na linha sem lugar, 3 a garganta. */
		final int[] falhas = new int[4];
		int grupo;

		Lugar(Rodovias r, PlantaDoTerminal p) {
			this.r = r;
			this.f = r.ferroviaNoChao();
			this.p = p;
			this.m = p.terminal().metropole();
			this.semente = Povoados.mistura(this.m.semente() ^ SAL_LUGAR);
			for (Povoado o : r.ferrovias().ligadas(this.m)) {
				Ferrovias.Linha l = r.ferrovias().linha(this.m, o);
				if (l != null) {
					this.linhas.add(new Linha(l.trilho(), l.de().equals(this.m)));
				}
			}
			this.doPatio = p.terminal().patio().trilhos();
			this.chaoDoPatio = new Trens.Chao(this.f, this.doPatio);
			this.companhia = this.linhas.isEmpty() ? p.terminal().patio().semente() : this.linhas.get(0).trilho().semente();
		}

		// ------------------------------------------------------------------------------- o que já está posto
		/** A caixa encosta em algum veículo já posto (a menos de FOLGA), ou num lote do terminal ('lotes')? */
		boolean encosta(Caixa c, List<Caixa> tambem, boolean lotes) {
			for (Caixa o : this.caixas) {
				if (c.cruza(o, FOLGA)) {
					return true;
				}
			}
			for (Caixa o : tambem) {
				if (c.cruza(o, FOLGA)) {
					return true;
				}
			}
			if (lotes) {
				for (Predio q : this.p.predios()) {
					Caixa lote = new Caixa((q.x0() + q.x1() + 1) / 2.0, (q.z0() + q.z1() + 1) / 2.0, 1, 0, (q.x1() - q.x0() + 1) / 2.0,
							(q.z1() - q.z0() + 1) / 2.0);
					if (c.cruza(lote, 0)) {
						return true;
					}
				}
			}
			return false;
		}

		/** As estações [de, até] do trilho estão livres (a 'folga' das cenas já postas nele)? */
		boolean livre(Trilho t, double de, double ate, double folga) {
			for (double[] o : this.ocupado.getOrDefault(t.semente(), List.of())) {
				if (ate + folga > o[0] && de - folga < o[1]) {
					return false;
				}
			}
			return true;
		}

		void ocupar(Trilho t, double de, double ate) {
			this.ocupado.computeIfAbsent(t.semente(), k -> new ArrayList<>()).add(new double[] {Math.min(de, ate), Math.max(de, ate)});
		}

		/** Põe os veículos de uma cena (já conferidos). */
		void por(List<NaFerrovia> cena) {
			for (NaFerrovia v : cena) {
				this.veiculos.add(v);
				if (!carregado(v)) {
					this.caixas.add(Trens.caixa(v.carro()));
				}
			}
		}

		/** O contêiner em cima da plataforma não entra no teste dos eixos (ele fica em cima de outro, de propósito). */
		private static boolean carregado(NaFerrovia v) {
			return v.emCima();
		}

		// ------------------------------------------------------------------------------------------ um trem
		void trem(int i) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(this.semente ^ (i + 1) * 0x9E37_79B9_7F4A_7C15L));
			double u = r.nextDouble();
			int modo = u < NO_PATIO ? 0 : u < NO_PATIO + NA_GARGANTA ? 1 : r.nextDouble() < SANFONA ? 3 : 2;
			int onde = modo == 0 ? 0 : modo == 1 ? 1 : 2;
			List<Membro> comp = compor(r, onde, Povoados.mistura(this.semente ^ (i + 1) * 0x7E3A_5EEDL));
			long sementeDaCena = r.nextLong();
			int g = this.grupo++;
			// a cena sorteada e, se ela não cabe, as outras (o trem sempre acha lugar: o pátio aceita a composição encurtada)
			// a sanfona que não cabe descarrila na garganta (descarrilado continua descarrilado)
			int[] ordem = switch (modo) {
				case 3 -> new int[] {3, 1, 2, 0};
				case 2 -> new int[] {2, 3, 1, 0};
				case 1 -> new int[] {1, 0};
				default -> new int[] {0, 1};
			};
			for (int k = 0; k < ordem.length; k++) {
				SplittableRandom rc = new SplittableRandom(Povoados.mistura(sementeDaCena ^ ordem[k]));
				boolean feito = switch (ordem[k]) {
					case 3 -> this.sanfona(comp, rc, g);
					case 2 -> this.naLinha(comp, rc, g);
					case 1 -> this.naGarganta(comp, rc, g);
					default -> this.noPatio(comp, rc, g, false);
				};
				if (feito) {
					this.trocas += k > 0 ? 1 : 0;
					return;
				}
			}
			this.trocas++;
			this.noPatio(comp, new SplittableRandom(sementeDaCena), g, true);
		}

		// ------------------------------------------------------------------------------------------- o pátio
		/** As retas livres das vias do pátio, numa ordem: a via de carga primeiro em NO_CAIS, o resto embaralhado. */
		List<PlantaDoTerminal.ViaLivre> vias(SplittableRandom r, boolean cais) {
			List<PlantaDoTerminal.ViaLivre> todas = new ArrayList<>(this.p.vias());
			embaralhar(todas, r);
			if (cais) {
				List<PlantaDoTerminal.ViaLivre> primeiro = new ArrayList<>();
				for (PlantaDoTerminal.ViaLivre v : todas) {
					for (Trilho c : this.p.terminal().patio().cargas()) {
						if (c.semente() == v.trilho().semente()) {
							primeiro.add(v);
						}
					}
				}
				todas.removeAll(primeiro);
				primeiro.addAll(todas);
				return primeiro;
			}
			return todas;
		}

		/** Os pedaços livres da reta da via (sem o trilho arrancado nem a areia, longe das cenas já postas), {de, até}. */
		List<double[]> pedacos(PlantaDoTerminal.ViaLivre v, boolean qualquer) {
			ObrasDoTrilho o = this.f.obras(v.trilho());
			List<double[]> saida = new ArrayList<>();
			double de = Double.NaN;
			for (double s = v.s0(); s <= v.s1() + 1e-9; s += 1) {
				boolean bom = (qualquer || inteiro(o, s)) && this.livre(v.trilho(), s, s, 3);
				if (bom && Double.isNaN(de)) {
					de = s;
				}
				if ((!bom || s + 1 > v.s1() + 1e-9) && !Double.isNaN(de)) {
					double ate = bom ? s : s - 1;
					if (ate > de) {
						saida.add(new double[] {de, ate});
					}
					de = Double.NaN;
				}
			}
			return saida;
		}

		/** O trem PARADO numa via livre do pátio (sem locomotiva, os VAGOES_SOLTOS); encurtado se não cabe inteiro. */
		boolean noPatio(List<Membro> comp, SplittableRandom r, int g, boolean forcar) {
			List<PlantaDoTerminal.ViaLivre> vias = this.vias(r, r.nextDouble() < NO_CAIS);
			double u = r.nextDouble();
			int sentido = r.nextBoolean() ? 1 : -1;
			List<Membro> c = new ArrayList<>(comp);
			while (!c.isEmpty()) {
				double l = comprimento(c);
				for (PlantaDoTerminal.ViaLivre v : vias) {
					for (double[] pd : this.pedacos(v, forcar)) {
						if (pd[1] - pd[0] < l + 1) {
							continue;
						}
						// perto do para-choque (o fim da reta) na maior parte das vezes
						double ate = pd[1] - u * u * (pd[1] - pd[0] - l - 1);
						List<NaFerrovia> cena = this.naVia(c, v.trilho(), sentido > 0 ? ate : ate - l, sentido, g, cenaDoPatio(c));
						if (cena != null) {
							this.por(cena);
							this.ocupar(v.trilho(), ate - l - 2, ate + 2);
							this.encurtadas += c.size() < comp.size() ? 1 : 0;
							return true;
						}
					}
				}
				// não cabe: tira o último vagão (fica ao menos um veículo)
				if (c.size() == 1) {
					break;
				}
				c.remove(c.size() - 1);
			}
			return false;
		}

		private static Cena cenaDoPatio(List<Membro> c) {
			for (Membro m : c) {
				if (m.tipo() == TipoDeCarro.LOCOMOTIVA) {
					return Cena.PARADO;
				}
			}
			return Cena.VAGOES_SOLTOS;
		}

		/**
		 * A composição nos trilhos da via, a cabeça com o engate da frente na estação 'cabeca' e a frente para o 'sentido', os
		 * outros atrás dela; null se algum encosta num veículo já posto ou num lote.
		 */
		List<NaFerrovia> naVia(List<Membro> c, Trilho t, double cabeca, int sentido, int g, Cena cena) {
			List<NaFerrovia> saida = new ArrayList<>();
			List<Caixa> minhas = new ArrayList<>();
			double s = cabeca;
			for (Membro mb : c) {
				double meio = s - sentido * mb.passo() / 2;
				int sv = mb.deCostas() ? -sentido : sentido;
				NaVia nv = Trens.naVia(this.f, t, mb.tipo(), meio, sv);
				Ficha fi = ficha(mb.tipo(), mb.semente(), this.companhia);
				Carro carro = carro(mb.tipo(), fi, nv.x(), nv.z(), nv.chao(), nv.rumo(), nv.inclinacao(), 0, Postura.Apoio.CHAO, 0, fi.amassado());
				Caixa cx = Trens.caixa(carro);
				if (this.encosta(cx, minhas, true)) {
					return null;
				}
				minhas.add(cx);
				saida.add(new NaFerrovia(carro, mecanismo(mb.tipo(), fi, nv, 0), cena, g, t, meio, sv));
				saida.addAll(carga(carro, fi, cena, g));
				s -= sentido * mb.passo();
			}
			return saida;
		}

		// ---------------------------------------------------------------------------------------- a garganta
		/**
		 * DESCARRILADO na garganta: a composição na via principal, a cabeça na agulha virada para a garganta (saindo do pátio), e
		 * os primeiros (1 a 3) com o truque da frente fora do trilho, cada vez menos; às vezes um deles sem o truque, que fica
		 * jogado ao lado. Encurtada se não cabe.
		 */
		boolean naGarganta(List<Membro> comp, SplittableRandom r, int g) {
			PlantaDoTerminal.ViaLivre principal = this.p.vias().get(0);
			Trilho t = principal.trilho();
			ObrasDoTrilho o = this.f.obras(t);
			double cabeca = 5 + 13 * r.nextDouble();
			int fora = 1 + r.nextInt(3);
			double desvio = 0.4 + 0.6 * r.nextDouble();
			int lado = r.nextBoolean() ? 1 : -1;
			int semTruque = r.nextDouble() < 0.3 ? r.nextInt(fora) : -1;
			List<Membro> c = new ArrayList<>(comp);
			double fim = t.trecho().comprimento() - 2;
			while (c.size() >= 2) {
				double l = comprimento(c);
				boolean cabe = cabeca + l <= fim && this.livre(t, cabeca - 2, cabeca + l + 2, 0);
				for (double s = cabeca; cabe && s <= cabeca + l; s += 1) {
					cabe = inteiro(o, s);
				}
				if (cabe) {
					List<NaFerrovia> cena = this.descarrilado(c, t, cabeca, -1, Math.min(fora, c.size()), desvio, lado, semTruque, g, Cena.DESCARRILADO,
							this.chaoDoPatio, r);
					if (cena != null) {
						this.por(cena);
						this.ocupar(t, cabeca - 2, cabeca + l + 2);
						this.encurtadas += c.size() < comp.size() ? 1 : 0;
						return true;
					}
				}
				c.remove(c.size() - 1);
			}
			this.falhas[3]++;
			return false;
		}

		/**
		 * A composição na via com os 'fora' primeiros com o truque da frente fora do trilho (o desvio de cada um cai até 1/fora do
		 * primeiro), o 'semTruque' sem ele (o truque jogado ao lado, um TRUQUE); os outros nos trilhos. A cabeça com o engate da
		 * frente na estação 'cabeca', virada para o 'sentido'. Null se algo encosta.
		 */
		List<NaFerrovia> descarrilado(List<Membro> c, Trilho t, double cabeca, int sentido, int fora, double desvio, int lado, int semTruque, int g,
				Cena cena, Trens.Chao chao, SplittableRandom r) {
			List<NaFerrovia> saida = new ArrayList<>();
			List<Caixa> minhas = new ArrayList<>();
			double s = cabeca;
			for (int j = 0; j < c.size(); j++) {
				Membro mb = c.get(j);
				double meio = s - sentido * mb.passo() / 2;
				int sv = mb.deCostas() ? -sentido : sentido;
				Ficha fi = ficha(mb.tipo(), mb.semente(), this.companhia);
				NaVia nv;
				Mecanismo mec;
				float rolagem = 0;
				int amassado = fi.amassado();
				boolean noTrilho = j >= fora;
				boolean arrancou = j == semTruque && mb.tipo().categoria == TipoDeCarro.Categoria.TREM;
				int ladoDoVeiculo = 0;
				if (noTrilho) {
					nv = Trens.naVia(this.f, t, mb.tipo(), meio, sv);
					mec = mecanismo(mb.tipo(), fi, nv, 0);
				} else {
					// o truque da frente do veículo (o de trás de quem anda, se ele está de costas), para o lado da normal do trecho
					double d = lado * desvio * (1 - (double) j / Math.max(1, fora));
					float torto = (float) ((r.nextBoolean() ? 1 : -1) * (5 + 15 * r.nextDouble()));
					nv = Trens.comAFrenteFora(this.f, t, mb.tipo(), meio, sv, d, arrancou, torto);
					int soltos = arrancou ? 1 : 0;
					mec = mecanismo(mb.tipo(), fi, nv, soltos);
					// o lado em que ele saiu, pela direita do veículo
					double[] dv = Povoados.direcaoNaEstacao(t.trecho(), meio);
					double[] dir = Trens.direita(Trens.frente(nv.rumo()));
					ladoDoVeiculo = (-dv[1] * lado) * dir[0] + (dv[0] * lado) * dir[1] >= 0 ? 1 : -1;
					// a rolagem pequena para o lado de baixo (positiva desce o lado direito; a plataforma não: os contêineres)
					if (mb.tipo() != TipoDeCarro.PLATAFORMA && d != 0) {
						rolagem = (float) (ladoDoVeiculo * (1 + 2 * r.nextDouble()));
					}
					if (j == 0 && mb.tipo() == TipoDeCarro.LOCOMOTIVA) {
						double ub = r.nextDouble();
						amassado = Amassado.mais(amassado, Amassado.Zona.FRENTE, ub < 0.6 ? Amassado.PAREDE : ub < 0.85 ? Amassado.LEVE : 0);
					}
				}
				Carro carro = carro(mb.tipo(), fi, nv.x(), nv.z(), nv.chao(), nv.rumo(), nv.inclinacao(), rolagem, Postura.Apoio.CHAO, 0, amassado);
				Caixa cx = Trens.caixa(carro);
				if (this.encosta(cx, minhas, true)) {
					return null;
				}
				minhas.add(cx);
				saida.add(new NaFerrovia(carro, mec, cena, g, noTrilho ? t : null, noTrilho ? meio : Double.NaN, noTrilho ? sv : 0));
				saida.addAll(carga(carro, fi, cena, g));
				if (arrancou) {
					// o truque arrancado, jogado ao lado do vagão, do lado em que ele saiu
					NaFerrovia solto = this.truqueSolto(carro, ladoDoVeiculo, chao, cena, g, minhas, r);
					if (solto != null) {
						minhas.add(Trens.caixa(solto.carro()));
						saida.add(solto);
					}
				}
				s -= sentido * mb.passo();
			}
			return saida;
		}

		/**
		 * O TRUQUE arrancado do vagão 'de', jogado de 1 a 3,5 blocos do lado dele ('lado' pela normal do trecho; 0: qualquer), perto
		 * de uma das pontas, de pé (65%) ou de lado; null se não acha lugar que não encoste em nada.
		 */
		NaFerrovia truqueSolto(Carro de, int lado, Trens.Chao chao, Cena cena, int g, List<Caixa> tambem, SplittableRandom r) {
			boolean deLado = r.nextDouble() < 0.35;
			return this.aoLado(de, TipoDeCarro.TRUQUE, Povoados.mistura(de.semente() ^ 0x7E0_C0L), lado, deLado, (float) (r.nextDouble() * 360), chao,
					cena, g, tambem, r);
		}

		/**
		 * Uma peça jogada ao lado do veículo 'de' (o truque arrancado, o contêiner que caiu da plataforma): a 1 a 3,5 blocos do lado
		 * dele ('lado' pela direita do veículo; 0: qualquer), perto de uma das pontas, de pé ou 'deLado', no rumo 'giro' (e outros,
		 * de 30 em 30, se não cabe); null se não acha lugar que não encoste em nada.
		 */
		NaFerrovia aoLado(Carro de, TipoDeCarro tipo, long semente, int lado, boolean deLado, float giro, Trens.Chao chao, Cena cena, int g,
				List<Caixa> tambem, SplittableRandom r) {
			double[] f = Trens.frente(de.rumo());
			double[] d = Trens.direita(f);
			Caixa cd = Trens.caixa(de);
			Ficha fi = ficha(tipo, semente, this.companhia);
			double ponta = (r.nextBoolean() ? 1 : -1) * Math.max(0, cd.meio() - tipo.comprimento / 32.0 - 0.5);
			for (int k = 0; k < 6; k++) {
				int ld = lado != 0 && k < 3 ? lado : (k & 1) == 0 ? 1 : -1;
				double afasta = cd.meia() + tipo.largura / 32.0 + 1 + 2.5 * r.nextDouble();
				double x = cd.x() + f[0] * ponta + d[0] * afasta * ld;
				double z = cd.z() + f[1] * ponta + d[1] * afasta * ld;
				Carro t = chao.apoiar(carro(tipo, fi, x, z, 0, (giro + 30 * k) % 360, 0, deLado ? 90 : 0, Postura.Apoio.CHAO, 0, fi.amassado()), VARIACAO,
						false);
				if (t == null) {
					continue;
				}
				Caixa cx = Trens.caixa(t);
				if (this.encosta(cx, tambem, true) || cx.cruza(cd, FOLGA)) {
					continue;
				}
				return new NaFerrovia(t, Mecanismo.REPOUSO, cena, g, null, Double.NaN, 0);
			}
			return null;
		}

		// ------------------------------------------------------------------------------------------ na linha
		/** O trem PARADO NA_LINHA, nos trilhos, numa linha do lugar. */
		boolean naLinha(List<Membro> comp, SplittableRandom r, int g) {
			double l = comprimento(comp);
			NaLinha nl = this.procurar(r, l, 0, 4, LINHA_DE, LINHA_ATE, true, false);
			if (nl == null) {
				this.falhas[2]++;
				return false;
			}
			List<NaFerrovia> cena = this.naVia(comp, nl.linha().trilho(), nl.estacao(), nl.sentido(), g, Cena.NA_LINHA);
			if (cena == null) {
				return false;
			}
			this.por(cena);
			this.ocupar(nl.linha().trilho(), nl.estacao(), nl.estacao() - nl.sentido() * l);
			return true;
		}

		/**
		 * A busca na linha (as linhas do lugar numa ordem embaralhada; as estações de PASSO_DA_BUSCA em PASSO_DA_BUSCA, de 'de' a
		 * 'ate' blocos da ponta do pátio, também embaralhadas): a estação de referência e o sentido em que o pedaço [ref − sentido·
		 * atras, ref + sentido·frente] serve (Lugar.serve), com 'meiaLargura' de cada lado. Na sanfona ('sanfona'), primeiro logo
		 * depois dos pedaços arrancados (o trem que descarrilou ali).
		 */
		NaLinha procurar(SplittableRandom r, double atras, double frente, double meiaLargura, double de, double ate, boolean inteira,
				boolean sanfona) {
			List<Linha> linhas = new ArrayList<>(this.linhas);
			embaralhar(linhas, r);
			for (Linha l : linhas) {
				double comprimento = l.trilho().trecho().comprimento();
				double limite = Math.min(ate, comprimento / 2 - 100);
				if (limite < de) {
					continue;
				}
				List<double[]> candidatos = new ArrayList<>();
				if (sanfona) {
					List<double[]> logoDepois = new ArrayList<>();
					for (ObrasDoTrilho.Arrancado a : this.f.obras(l.trilho()).arrancados()) {
						int sv = r.nextBoolean() ? 1 : -1;
						double sd = (sv > 0 ? a.s1() : a.s0()) + sv * (4 + 8 * r.nextDouble());
						logoDepois.add(new double[] {sd, sv});
					}
					embaralhar(logoDepois, r);
					candidatos.addAll(logoDepois);
				}
				List<double[]> regulares = new ArrayList<>();
				for (double d = de; d <= limite; d += PASSO_DA_BUSCA) {
					regulares.add(new double[] {l.estacao(d), r.nextBoolean() ? 1 : -1});
				}
				embaralhar(regulares, r);
				candidatos.addAll(regulares);
				for (double[] cd : candidatos) {
					int sv = (int) cd[1];
					double a = cd[0] - sv * atras;
					double b = cd[0] + sv * frente;
					double lo = Math.min(a, b);
					double hi = Math.max(a, b);
					double dLo = Math.min(l.daqui(lo), l.daqui(hi));
					double dHi = Math.max(l.daqui(lo), l.daqui(hi));
					if (dLo < de || dHi > limite) {
						continue;
					}
					if (this.serve(l.trilho(), lo, hi, meiaLargura, inteira, sanfona)) {
						return new NaLinha(l, cd[0], sv);
					}
				}
			}
			return null;
		}

		/**
		 * O pedaço [lo, hi] da linha serve para uma cena: tudo LEITO (sem ponte nem túnel a LONGE_DAS_OBRAS), longe das zonas de
		 * passagem (LONGE_DAS_ZONAS além de cada uma), sem a areia; 'inteira', sem o trilho arrancado; 'rente' (a sanfona), sem o
		 * corte nem o aterro alto (CORTE_DA_SANFONA, ATERRO_DA_SANFONA); livre das outras cenas; sem outro trilho, rodovia nem
		 * reserva (as estações) a 'meiaLargura' do eixo.
		 */
		boolean serve(Trilho t, double lo, double hi, double meiaLargura, boolean inteira, boolean rente) {
			ObrasDoTrilho o = this.f.obras(t);
			double comprimento = t.trecho().comprimento();
			if (lo < 0 || hi > comprimento || !this.livre(t, lo, hi, ENTRE_CENAS)) {
				return false;
			}
			for (double s = lo; rente && s <= hi + 8; s += 8) {
				double sm = Math.min(s, hi);
				double aterro = o.perfil().altura(sm) - o.perfil().natural(sm);
				if (aterro < -CORTE_DA_SANFONA || aterro > ATERRO_DA_SANFONA) {
					return false;
				}
			}
			for (ObrasDoTrilho.Zona z : o.zonas()) {
				if (hi > z.sTrilho() - z.zona() - LONGE_DAS_ZONAS && lo < z.sTrilho() + z.zona() + LONGE_DAS_ZONAS) {
					return false;
				}
			}
			for (double s = Math.max(0, lo - LONGE_DAS_OBRAS); s <= Math.min(comprimento, hi + LONGE_DAS_OBRAS); s += 2) {
				if (o.perfil().obra(s) != PerfilDoTrilho.Obra.LEITO || o.ponte(s) != null || o.tunel(s) != null) {
					return false;
				}
			}
			for (double s = lo; s <= hi; s += 1) {
				if (inteira ? !inteiro(o, s) : coberto(o, s)) {
					return false;
				}
			}
			// o envelope do pedaço, com a meia largura
			double x0 = Double.MAX_VALUE;
			double z0 = Double.MAX_VALUE;
			double x1 = -Double.MAX_VALUE;
			double z1 = -Double.MAX_VALUE;
			for (double s = lo; s <= hi + 4; s += 4) {
				double[] p = Povoados.pontoNaEstacao(t.trecho(), Math.min(s, hi));
				x0 = Math.min(x0, p[0]);
				z0 = Math.min(z0, p[1]);
				x1 = Math.max(x1, p[0]);
				z1 = Math.max(z1, p[1]);
			}
			int ax0 = (int) Math.floor(x0 - meiaLargura);
			int az0 = (int) Math.floor(z0 - meiaLargura);
			int ax1 = (int) Math.ceil(x1 + meiaLargura);
			int az1 = (int) Math.ceil(z1 + meiaLargura);
			for (Trilho outro : this.r.ferrovias().trilhosPerto(ax0, az0, ax1, az1, 2)) {
				if (outro.semente() != t.semente()) {
					return false;
				}
			}
			for (Trecho rod : this.r.povoados().trechosPerto(ax0, az0, ax1, az1, rodoviaLonge())) {
				if (Povoados.indicesPerto(rod, ax0, az0, ax1, az1, rod.via().borda + 4) != null) {
					return false;
				}
			}
			return !this.r.ferrovias().reservado(ax0, az0, ax1, az1, 2);
		}

		private static double rodoviaLonge() {
			return Povoados.Via.AVENIDA.borda + 4;
		}

		// ------------------------------------------------------------------------------------------- a sanfona
		/**
		 * A SANFONA (o estudo dos trens, 4.3): o comboio quebrado em zigue-zague fora do trilho, numa linha do lugar. A cabeça
		 * correu de 5 a 25 blocos além do ponto e saiu de 2,5 a 7 para o lado de fora da curva (na reta, sorteado), o nariz de 8
		 * a 30 graus para fora; de 2 a 7 atrás dela, cada um com a frente no engate de trás do anterior (35%: o engate quebrou, um
		 * vão de 1 a 5), o giro alternando de lado (de 20 a 65 graus, menos a cada um); o que não cabe (o teste dos eixos
		 * separados, os cantos a até NO_EIXO do eixo, o chão sem degrau) tenta menos giro, o outro lado, recuado, e por fim reto
		 * no eixo; sem lugar, a sanfona acaba ali. O resto da composição fica nos trilhos atrás, desengatado de 1 a 4, o primeiro
		 * com o truque da frente fora (Lugar.descarrilado). Os de lado (45% da cabeça, 30% dos outros), o que rolou o aterro (o
		 * aterro de 3 ou mais: tombado ou capotado no pé dele), o capotado (3%), os truques arrancados (TRUQUE jogado ao lado) e os
		 * contêineres que caíram da plataforma deitada.
		 */
		boolean sanfona(List<Membro> comp, SplittableRandom r, int g) {
			double l = comprimento(comp);
			NaLinha nl = this.procurar(r, l + 20, 40, 18, LINHA_DE, LINHA_ATE, false, true);
			if (nl == null) {
				this.falhas[0]++;
				return false;
			}
			Sanfona s = new Sanfona(this, nl, comp, g, new SplittableRandom(Povoados.mistura(r.nextLong() ^ SAL_SANFONA)));
			List<NaFerrovia> cena = s.montar();
			if (cena == null) {
				this.falhas[1]++;
				return false;
			}
			this.por(cena);
			double[] faixa = s.faixa();
			this.ocupar(nl.linha().trilho(), faixa[0], faixa[1]);
			return true;
		}
	}

	// ====================================================================================== as peças comuns
	/** O trilho fica inteiro na estação (sem o pedaço arrancado nem a areia)? */
	static boolean inteiro(ObrasDoTrilho o, double s) {
		return o.arrancado(s) == null && !coberto(o, s);
	}

	/**
	 * A areia pode cobrir a via ali? A célula é coberta se o dado dela fica abaixo de CHANCE_COBERTURA vezes a chance do bioma (até
	 * 1,6 no arenoso): sem saber o bioma, conta como coberta toda célula que algum bioma cobriria.
	 */
	static boolean coberto(ObrasDoTrilho o, double s) {
		return o.cobre(s) > 0 && o.sorteDaCobertura(s) < ObrasDoTrilho.CHANCE_COBERTURA * 1.6;
	}

	/**
	 * As peças que se mexem: o giro e a inclinação dos truques (os de trilho com truque: a inclinação segue o trilho debaixo dos
	 * eixos, a via contínua), os soltos, a corrida da porta do fechado.
	 */
	static Mecanismo mecanismo(TipoDeCarro t, Ficha f, float giroFrente, float giroTras, int soltos) {
		boolean truques = t.categoria == TipoDeCarro.Categoria.TREM;
		float corrida = t.corre > 0 ? f.corrida() : 1;
		return new Mecanismo(truques ? giroFrente : 0, truques ? giroTras : 0, truques ? soltos : 0, corrida, 0, 0);
	}

	/** O mesmo, com o giro e a inclinação dos truques da pose no trilho (Trens.NaVia). */
	static Mecanismo mecanismo(TipoDeCarro t, Ficha f, Trens.NaVia nv, int soltos) {
		boolean truques = t.categoria == TipoDeCarro.Categoria.TREM;
		float corrida = t.corre > 0 ? f.corrida() : 1;
		return new Mecanismo(truques ? nv.giroDaFrente() : 0, truques ? nv.giroDeTras() : 0, truques ? soltos : 0, corrida, 0, 0,
				truques ? nv.inclinaDaFrente() : 0, truques ? nv.inclinaDeTras() : 0);
	}

	/**
	 * A carga da plataforma (os contêineres como veículos, em cima do piso dela: CONTEINER_20 e CONTEINER_40; a ficha.carga):
	 * dois de 20 pés (nos engates das travas, a ±49 px), um de 40 no meio ou um de 20 numa das pontas. Só na plataforma de rodas
	 * (a deitada derruba a carga: a sanfona põe os caídos).
	 */
	static List<NaFerrovia> carga(Carro plataforma, Ficha f, Cena cena, int g) {
		if (plataforma.tipo() != TipoDeCarro.PLATAFORMA || f.carga() == 0 || !plataforma.deRodas()) {
			return List.of();
		}
		double[] meios = switch (f.carga()) {
			case 1 -> new double[] {-PONTA_DO_20, PONTA_DO_20};
			case 2 -> new double[] {0};
			default -> new double[] {(f.semente() & 1) == 0 ? -PONTA_DO_20 : PONTA_DO_20};
		};
		List<NaFerrovia> saida = new ArrayList<>();
		for (int i = 0; i < meios.length; i++) {
			TipoDeCarro t = f.carga() == 2 ? TipoDeCarro.CONTEINER_40 : TipoDeCarro.CONTEINER_20;
			long sc = Povoados.mistura(f.semente() ^ (i + 1) * 0xC0_7E1L);
			Ficha fc = ficha(t, sc, 0);
			// o meio do fundo do contêiner no piso da plataforma (o modelo: o piso em y = PISO px)
			double[] w = Trens.noMundo(plataforma, 0, PISO_DA_PLATAFORMA / 16.0, meios[i] / 16.0);
			// a porta para um lado ou para o outro (o contêiner virado: a inclinação e a rolagem trocam de sinal)
			boolean virado = (sc & 2) != 0;
			float rumo = virado ? (plataforma.rumo() + 180) % 360 : plataforma.rumo();
			float inclinacao = virado ? -plataforma.inclinacao() : plataforma.inclinacao();
			float rolagem = virado ? -plataforma.rolagem() : plataforma.rolagem();
			Carro c = carro(t, fc, w[0], w[2], w[1], rumo, inclinacao, rolagem, Postura.Apoio.CHAO, 0, fc.amassado());
			saida.add(new NaFerrovia(c, Mecanismo.REPOUSO, cena, g, null, Double.NaN, 0, true));
		}
		return saida;
	}

	/** O piso da plataforma (px acima do topo do trilho) e o meio do contêiner de 20 pés nas travas (px do meio dela). */
	static final double PISO_DA_PLATAFORMA = 20;
	static final double PONTA_DO_20 = 49;

	/** Embaralha a lista com o sorteio (Fisher-Yates). */
	static <T> void embaralhar(List<T> l, SplittableRandom r) {
		for (int i = l.size() - 1; i > 0; i--) {
			int j = r.nextInt(i + 1);
			T a = l.get(i);
			l.set(i, l.get(j));
			l.set(j, a);
		}
	}

	/** A estação do trilho debaixo de (x, z). */
	static double estacao(Trilho t, double x, double z) {
		Posicao q = Trens.posicao(t.trecho(), x, z);
		return q == null ? 0 : q.estacao();
	}
}
