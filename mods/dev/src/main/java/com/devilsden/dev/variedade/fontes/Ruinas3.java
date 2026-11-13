package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.Obras3R;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.CercaDaRodovia;
import com.devilsden.ruinas.estrada.Defensas;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua3R;
import com.devilsden.ruinas.estrada.Rua4R;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.militar.QuedasDeHelicoptero;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FONTE "ruinas3" (a autoauditoria final da decoração parte 3, 13/11/2026): o que as frentes das Ruínas (a 2R, a 3R, a 3O, a 4R e a 2B)
 * puseram e se lista sem gerar o mundo, pelos contratos públicos delas:
 * <ul>
 * <li>a CIDADE (uma conta por cidade, indexada por chunk: o PorChunk): a sirene, a banca, o abrigo de alvenaria e a estação de aluguel da
 * 2R (o Sinalizacao.parte2R) e as tampas; a fita zebrada, a interdição, o cartaz no anel do poste, o ponto de táxi e a barricada da 3R; as
 * peças da rua da 4R (a fita de pregos, os cones, os cavaletes, o pilarete, o frade, a pipa no poste), a obra parada e os sinais de mastro;
 * e, pelos prédios (os sorteios baratos, sem o Volume), a garagem embutida, o andaime, a porta lacrada e o coreto do parque;</li>
 * <li>a RODOVIA (uma conta por trecho): a cruz, a defensa amassada, a porteira da cerca e o abrigo de alvenaria da beira;</li>
 * <li>as OBRAS RARAS (a base, o distrito, a mina): os marcos das frentes ("base:NOME", "industria:NOME", "mina:NOME"), o bloqueio militar
 * rompido e a queda do helicóptero.</li>
 * </ul>
 * O rótulo é o jeito (o estado, a forma, a variante); a assinatura junta o jeito e o rumo: o mesmo jeito duas vezes na caminhada é a
 * repetição. As cenas raras (a barricada, a interdição, a obra parada, a queda do helicóptero, o saque do cobre) dizem o λ por caminhada.
 */
public final class Ruinas3 implements Fonte {
	private static final PorChunk DA_CIDADE = new PorChunk(48);
	private static final PorChunk DA_RODOVIA = new PorChunk(256);
	/** Os nomes das coisas da rua da 4R (o Rua4R.Peca.coisa). */
	static final String[] DA_4R = {"fita", "pilha_de_cones", "cavalete_com_pisca", "cone_esmagado", "pilarete", "manilha", "monte", "tapume", "preso_no_poste",
		"cavalete", "cone", "vala"};

	@Override
	public String nome() {
		return "ruinas3";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (Planta pl : r.plantasPerto(x0, z0, x1, z1)) {
			Povoado c = pl instanceof PlantaDaVila v ? v.vila() : pl instanceof PlantaDaMetropole m ? m.metropole() : null;
			if (c != null) {
				l.addAll(DA_CIDADE.no(r, c.semente(), x0, z0, x1, z1, () -> daCidade(r, pl, c)));
			}
		}
		for (Trecho t : r.trechosPerto(x0, z0, x1, z1)) {
			if (!t.rua() && !t.ferrovia()) {
				l.addAll(DA_RODOVIA.no(r, t.semente(), x0, z0, x1, z1, () -> daRodovia(r, t)));
			}
		}
		for (PlantaDaBase b : r.bases().perto(x0, z0, x1, z1, 0)) {
			for (PlantaDaBase.Marco m : b.marcos()) {
				dentro(l, x0, z0, x1, z1, "base:" + m.nome(), m.x(), m.z(), m.nome(), m.rumo());
			}
		}
		for (BloqueiosMilitares.Bloqueio b : r.bases().bloqueiosPerto(x0, z0, x1, z1, 0)) {
			if (b.rompido()) {
				dentro(l, x0, z0, x1, z1, "bloqueio_rompido", b.x(), b.z(), b.onde(), 0);
			}
		}
		for (QuedasDeHelicoptero.Queda q : QuedasDeHelicoptero.de(r).perto(x0, z0, x1, z1, 0)) {
			dentro(l, x0, z0, x1, z1, "queda_de_helicoptero", q.x(), q.z(), q.jeito() + (q.radio() ? "_com_radio" : ""), Math.round(q.rumo()));
		}
		for (PlantaDaIndustria d : IndustriasDoMundo.de(r, r.vulcoes()).perto(x0, z0, x1, z1, 0)) {
			for (PlantaDaIndustria.Marco m : d.marcos()) {
				dentro(l, x0, z0, x1, z1, "industria:" + m.nome(), m.x(), m.z(), m.nome() + ":" + m.doLote(), m.rumo());
			}
		}
		for (PlantaDaMineradora p : Mineradora.de(r).perto(x0, z0, x1, z1, 0)) {
			for (PlantaDaMineradora.Marco m : p.marcos()) {
				dentro(l, x0, z0, x1, z1, "mina:" + m.nome(), m.x(), m.z(), m.nome(), m.rumo());
			}
		}
		return l;
	}

	/** Põe a coisa se o lugar cai no retângulo. */
	static void dentro(List<Coisa> l, int x0, int z0, int x1, int z1, String familia, double x, double z, String rotulo, double rumo) {
		if (x >= x0 && x < x1 + 1 && z >= z0 && z < z1 + 1) {
			l.add(new Coisa(familia, x, z, rotulo, Povoados.mistura(rotulo.hashCode() * 31L + Math.round(rumo))));
		}
	}

	static Coisa coisa(String familia, double x, double z, String rotulo, long rumo) {
		return new Coisa(familia, x, z, rotulo, Povoados.mistura(rotulo.hashCode() * 31L + rumo));
	}

	/** As coisas da cidade inteira (a 2R, a 3R e a 4R, e os sorteios dos prédios). */
	static List<Coisa> daCidade(Rodovias r, Planta pl, Povoado c) {
		List<Coisa> l = new ArrayList<>();
		Sinalizacao s = r.sinalizacao(c);
		for (Sinalizacao.Objeto o : s.parte2R()) {
			String familia = o.tipo().name().toLowerCase(Locale.ROOT);
			String[] partes = o.estado().split(", ");
			l.add(coisa(familia, o.x() + 0.5, o.z() + 0.5, familia + "_" + partes[0], o.rumo()));
		}
		for (Sinalizacao.Tampa t : s.tampas()) {
			l.add(coisa("tampa", t.x() + 0.5, t.z() + 0.5, "tampa_" + t.forma() + "_" + t.estado() + "_" + t.poco(), t.rumo()));
		}
		Rua3R.Cidade c3 = Rua3R.daCidade(r, c);
		for (Rua3R.Fita f : c3.fitas()) {
			l.add(coisa("fita_zebrada", f.ax() + 0.5, f.az() + 0.5, "fita_" + f.jeito() + (f.amarela() ? "_amarela" : "") + (f.desbotada() ? "_desbotada" : ""),
					f.rumoA()));
		}
		for (Rua3R.Interdicao i : c3.interdicoes()) {
			l.add(coisa("interdicao", i.x() + 0.5, i.z() + 0.5, "interdicao_" + i.jeito() + (i.picape() ? "_com_picape" : ""), Math.round(i.giro())));
		}
		for (int[] a : c3.aneis()) {
			l.add(coisa("cartaz_no_poste", a[0] + 0.5, a[1] + 0.5, "anel_" + a[2] + "_" + a[3], a[4]));
		}
		for (Rua3R.PontoDeTaxi p : Rua3R.pontosDeTaxi(r, c)) {
			l.add(coisa("ponto_de_taxi", p.x() + 0.5, p.z() + 0.5, p.tipo() + "_" + p.vagas() + "_" + p.estadoDaGuarita(), p.rumo()));
		}
		Bloqueios b = r.bloqueios(c);
		for (Bloqueios.Barricada br : b.barricadas()) {
			l.add(coisa("barricada", br.x() + 0.5, br.z() + 0.5, "barricada_" + br.jeito() + "_" + br.pecas().size() + "_" + br.carros().size(), 0));
		}
		Rua4R.Cidade c4 = Rua4R.daCidade(r, c);
		for (Rua4R.Peca p : c4.pecas()) {
			String nome = p.coisa() >= 0 && p.coisa() < DA_4R.length ? DA_4R[p.coisa()] : "coisa_" + p.coisa();
			l.add(coisa("rua4r:" + nome, p.x() + 0.5, p.z() + 0.5, nome + "_" + p.estado(), p.rumo()));
		}
		for (Rua4R.FitaDePregos f : c4.fitas()) {
			int[] cel = f.celulas().isEmpty() ? new int[] {0, 0} : f.celulas().get(0);
			l.add(coisa("fita_de_pregos", cel[0] + 0.5, cel[1] + 0.5, "fita_de_pregos_" + f.jeito(), f.rumo()));
		}
		for (Rua4R.ObraParada o : c4.obras()) {
			// a assinatura da obra parada: o tipo, o tamanho e o rumo, e as peças dela (a manilha, o monte, os cones, o tapume) no lugar delas (a 1ª
			// medida cheia achou um par igual só pelo tipo e o tamanho: o arranjo inteiro é o que o jogador vê)
			List<String> pecas = new ArrayList<>();
			for (Rua4R.Peca p : c4.pecas()) {
				if (p.x() >= o.x0() - 1 && p.x() <= o.x1() + 1 && p.z() >= o.z0() - 1 && p.z() <= o.z1() + 1) {
					pecas.add(p.coisa() + "@" + (p.x() - o.x0()) + "," + (p.z() - o.z0()) + "," + p.estado() + "," + p.rumo());
				}
			}
			java.util.Collections.sort(pecas);
			String jeito = o.tipo().name().toLowerCase(Locale.ROOT) + "_" + (o.x1() - o.x0() + 1) + "x" + (o.z1() - o.z0() + 1);
			l.add(new Coisa("obra_parada", (o.x0() + o.x1()) / 2.0 + 0.5, (o.z0() + o.z1()) / 2.0 + 0.5, jeito,
					Povoados.mistura((jeito + pecas).hashCode() * 31L + o.rumo())));
		}
		if (c.tipo() == Povoados.Tipo.VILA) {
			for (Rua4R.Sinal sn : Rua4R.sinaisDaEstacao(r, c)) {
				l.add(coisa("sinal_de_mastro", sn.x() + 0.5, sn.z() + 0.5, "sinal_" + sn.jeito() + (sn.caido() ? "_caido" : "") + (sn.torto() ? "_torto" : "")
						+ (sn.quebrada() ? "_quebrada" : ""), sn.rumo()));
			}
		}
		// os sorteios dos prédios (sem o Volume: o lugar é o meio do prédio)
		for (Predio p : pl.predios()) {
			double mx = (p.x0() + p.x1()) / 2.0 + 0.5;
			double mz = (p.z0() + p.z1()) / 2.0 + 0.5;
			switch (p.tipo()) {
				// (a garagem embutida da 4R conta na decoracao3_dentro: a presença dela pede o Volume da casa)
				case ESQUELETO -> {
					l.add(coisa("lugar:esqueleto", mx, mz, "esqueleto", 0));
					Obras3R.JeitoDoAndaime j = Obras3R.andaime(p);
					if (j != null) {
						l.add(coisa("andaime", mx, mz, "andaime_" + j, p.frente().ordinal()));
					}
				}
				case DELEGACIA -> {
					l.add(coisa("lugar:delegacia", mx, mz, "delegacia", 0));
					if (Obras3R.portaLacrada(p)) {
						l.add(coisa("porta_lacrada", mx, mz, "porta_lacrada", p.frente().ordinal()));
					}
				}
				case PARQUE -> {
					l.add(coisa("lugar:parque", mx, mz, "parque", 0));
					if (Obras3R.coretoNoParque(p)) {
						l.add(coisa("coreto_no_parque", mx, mz, "coreto", p.frente().ordinal()));
					}
				}
				default -> {
				}
			}
		}
		return l;
	}

	/** As coisas da rodovia inteira (a 3R, a 3O e a 2R da beira). */
	static List<Coisa> daRodovia(Rodovias r, Trecho t) {
		List<Coisa> l = new ArrayList<>();
		for (Rua3R.Peca p : Rua3R.daRodovia(r, t).pecas()) {
			if (p.coisa() == 11) { // o Rua3R.CRUZ
				l.add(coisa("cruz", p.x() + 0.5, p.z() + 0.5, "cruz_" + p.estado(), p.rumo()));
			}
		}
		for (double[] a : Defensas.amassadas(r, t)) {
			double[] q = com.devilsden.ruinas.estrada.Bloqueios.ponto(t, a[0], a[1] * 6);
			l.add(coisa("defensa_amassada", q[0], q[1], "amassada", 0));
		}
		for (CercaDaRodovia.Porteira p : CercaDaRodovia.plano(r, t).porteiras()) {
			l.add(coisa("porteira", p.ax() + 0.5, p.az() + 0.5, "porteira_" + p.estado(), p.eixo()));
		}
		for (Sinalizacao.Objeto o : r.sinalizacaoDaRodovia(t).parte2R()) {
			String[] partes = o.estado().split(", ");
			l.add(coisa("abrigo_da_rodovia", o.x() + 0.5, o.z() + 0.5, "abrigo_" + partes[0], o.rumo()));
		}
		return l;
	}
}
