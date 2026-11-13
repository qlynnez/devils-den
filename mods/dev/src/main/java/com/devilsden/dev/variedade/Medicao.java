package com.devilsden.dev.variedade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.JuntoDosCarros;
import com.devilsden.carros.NaOficina;
import com.devilsden.carros.NoPoste;
import com.devilsden.carros.QuedasNaMetropole;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.decoracao.Ambiente;
import com.devilsden.dev.variedade.Caminhadas.Caminho;
import com.devilsden.dev.variedade.Caminhadas.Vista;
import com.devilsden.ruinas.cidade.Monumentos;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDaRuina;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;

/**
 * A MEDIÇÃO do medidor de repetição (a atualização de variação, frente 2P, 17/10/2026; portada das três sondas da fase 0; o estudo, ER §1 a
 * §5): o que uma caminhada vê (as estruturas e as raras, os veículos, os cômodos e as fontes das frentes), contado por família com as
 * assinaturas; o resumo de muitas caminhadas (a média, o máximo, os distintos, a maior multiplicidade, as caminhadas com repetição); e o
 * censo do mundo (os pontos das raras, para os círculos de 5 km). Conta pura: nada aqui afirma tempo (o custo só é impresso).
 */
public final class Medicao {
	private Medicao() {
	}

	// ============================================================================================ a contagem
	/** Uma família de coisas vistas: as assinaturas (em níveis) de cada exemplar. */
	public static final class Familia {
		public final List<long[]> exemplares = new ArrayList<>();

		public void por(long... niveis) {
			this.exemplares.add(niveis);
		}

		public int n() {
			return this.exemplares.size();
		}

		public int distintos(int k) {
			Set<Long> s = new HashSet<>();
			for (long[] e : this.exemplares) {
				s.add(e[Math.min(k, e.length - 1)]);
			}
			return s.size();
		}

		public int maior(int k) {
			Map<Long, Integer> m = new HashMap<>();
			int maior = 0;
			for (long[] e : this.exemplares) {
				maior = Math.max(maior, m.merge(e[Math.min(k, e.length - 1)], 1, Integer::sum));
			}
			return maior;
		}

		/** A parte dos exemplares nas 'quantas' assinaturas mais comuns do nível k. */
		public double top(int k, int quantas) {
			Map<Long, Integer> m = new HashMap<>();
			for (long[] e : this.exemplares) {
				m.merge(e[Math.min(k, e.length - 1)], 1, Integer::sum);
			}
			List<Integer> l = new ArrayList<>(m.values());
			l.sort(Collections.reverseOrder());
			int soma = 0;
			for (int i = 0; i < Math.min(quantas, l.size()); i++) {
				soma += l.get(i);
			}
			return this.exemplares.isEmpty() ? 0 : soma / (double) this.exemplares.size();
		}
	}

	/** O que uma caminhada viu: as contagens (por chave) e as famílias (por nome), e os rótulos de cada família (para o relatório). */
	public static final class Visto {
		public final Map<String, Integer> contagem = new TreeMap<>();
		public final Map<String, Familia> familias = new TreeMap<>();
		public final Map<String, Integer> rotulos = new TreeMap<>();
		public double km;

		public void contar(String k, int n) {
			this.contagem.merge(k, n, Integer::sum);
		}

		public Familia familia(String k) {
			return this.familias.computeIfAbsent(k, x -> new Familia());
		}

		public void rotulo(String k) {
			this.rotulos.merge(k, 1, Integer::sum);
		}
	}

	// ======================================================================================= as estruturas
	/** As estruturas e as raras do caminho (a sonda das Ruínas: as plantas, as bases, os distritos, as quedas, os bloqueios, os sinais). */
	public static void estruturas(Rodovias r, IndustriasDoMundo ind, Caminho c, Vista vista, Visto visto) {
		Map<Planta, Boolean> plantas = new IdentityHashMap<>();
		Map<Long, PlantaDaBase> bases = new TreeMap<>();
		Map<Long, PlantaDaIndustria> distritos = new TreeMap<>();
		Map<Long, QuedasDoMundo.Queda> quedas = new TreeMap<>();
		Map<String, Bloqueios.Bloqueio> policiais = new TreeMap<>();
		Map<String, BloqueiosMilitares.Bloqueio> militares = new TreeMap<>();
		Map<Planta, Boolean> plantasLonge = new IdentityHashMap<>();
		Map<Long, PlantaDoAterroSanitario> aterros = new TreeMap<>();
		Map<Long, com.devilsden.ruinas.estrada.Lixao4R.Lixao> lixoes = new TreeMap<>();
		for (long k : vista.ladrilhosLonge) {
			int x0 = (int) (k >> 32) * 256;
			int z0 = (int) k * 256;
			int x1 = x0 + 255;
			int z1 = z0 + 255;
			if (vista.ladrilhos.contains(k)) {
				for (Planta p : r.plantasPerto(x0, z0, x1, z1)) {
					plantas.put(p, true);
				}
				for (Bloqueios.Bloqueio b : r.bloqueiosPerto(x0, z0, x1, z1)) {
					policiais.put(b.t().semente() + ":" + b.estacao(), b);
				}
			}
			for (PlantaDaBase b : r.bases().perto(x0, z0, x1, z1, 0)) {
				bases.put(b.sitio().cidade().semente(), b);
			}
			if (ind != null) {
				for (PlantaDaIndustria d : ind.perto(x0, z0, x1, z1, 0)) {
					distritos.put(d.sitio().cidade().semente(), d);
				}
			}
			for (QuedasDoMundo.Queda q : r.quedas().perto(x0, z0, x1, z1, 0)) {
				quedas.put(q.semente(), q);
			}
			for (BloqueiosMilitares.Bloqueio b : r.bases().bloqueiosPerto(x0, z0, x1, z1, 0)) {
				militares.put(b.onde() + ":" + b.x() + ":" + b.z(), b);
			}
			for (var a : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
				plantasLonge.put(a, true);
			}
			for (var a : r.pistas().perto(x0, z0, x1, z1, 0)) {
				plantasLonge.put(a, true);
			}
			for (var a : r.presidios().perto(x0, z0, x1, z1, 0)) {
				plantasLonge.put(a, true);
			}
			for (PlantaDoAterroSanitario a : AterrosSanitariosDoMundo.de(r).perto(x0, z0, x1, z1, 0)) {
				aterros.put(a.sitio().semente(), a);
			}
			// o lixão da vila (a 4R, 10/11/2026: as raras de longe), pelo retângulo da mancha
			for (com.devilsden.ruinas.estrada.Lixao4R.Lixao l : com.devilsden.ruinas.estrada.Lixao4R.perto(r, x0, z0, x1, z1, 0)) {
				lixoes.put(l.vila().semente(), l);
			}
		}
		for (com.devilsden.ruinas.estrada.Lixao4R.Lixao l : lixoes.values()) {
			if (vista.ve(l.x0(), l.z0(), l.x1(), l.z1())) {
				visto.contar("rara:lixao", 1);
			}
			if (vista.veDeLonge(l.x0(), l.z0(), l.x1(), l.z1())) {
				visto.contar("longe:lixao", 1);
			}
		}
		// o aterro sanitário regional (a 2A, 17/10/2026: "o aterro raro como o presídio"), pela cerca do sítio; a forma na família "aterro"
		for (PlantaDoAterroSanitario a : aterros.values()) {
			AterrosSanitarios.Sitio s = a.sitio();
			if (vista.ve(s.x0(), s.z0(), s.x1(), s.z1())) {
				visto.contar("rara:aterro_sanitario", 1);
			}
			if (vista.veDeLonge(s.x0(), s.z0(), s.x1(), s.z1())) {
				visto.contar("longe:aterro_sanitario", 1);
				visto.familia("aterro").por(Povoados.mistura((s.niveis() + "_" + a.lagoas() + "_" + s.frente()).hashCode() * 31L + s.largura() * 1009L + s.fundo()));
			}
		}
		// as raras, de perto (VISTA) e de longe (VISTA_LONGE), pela caixa de cada sítio
		for (Planta p : plantasLonge.keySet()) {
			int[] cx = caixa(p.predios());
			String nome = p instanceof PlantaDoAeroporto a ? "aeroporto_" + a.sitio().classe() : p instanceof PlantaDaPista ? "pista_de_terra" : "presidio";
			if (p instanceof PlantaDaPista pp) {
				cx = pp.sitio().alcance();
			}
			if (p instanceof PlantaDoPresidio pr) {
				Presidios.Sitio s = pr.sitio();
				cx = new int[] {s.x0(), s.z0(), s.x1(), s.z1()};
			}
			if (cx == null) {
				continue;
			}
			if (vista.ve(cx[0], cx[1], cx[2], cx[3])) {
				visto.contar("rara:" + nome, 1);
			}
			if (vista.veDeLonge(cx[0], cx[1], cx[2], cx[3])) {
				visto.contar("longe:" + nome, 1);
				if (p instanceof PlantaDaPista pp) {
					visto.familia("pista_de_terra").por(pp.sitio().arranjo().hashCode());
				}
			}
		}
		// os povoados e os prédios do caminho
		Set<Long> cidades = new HashSet<>();
		Set<Long> predios = new HashSet<>();
		for (Planta p : plantas.keySet()) {
			if (p instanceof PlantaDaVila v) {
				if (vista.veCirculo(v.vila().x(), v.vila().z(), v.vila().raio()) && cidades.add(v.vila().semente())) {
					visto.contar("povoado:vila", 1);
					visto.rotulo("kit_da_vila:" + Assinaturas.kit(v.predios()));
					visto.familia("kit_da_vila").por(Assinaturas.kit(v.predios()).hashCode(), Assinaturas.kitSemComercio(v.predios()).hashCode());
				}
			} else if (p instanceof PlantaDaMetropole m) {
				Povoado mp = m.metropole();
				if (vista.veCirculo(mp.x(), mp.z(), mp.raio()) && cidades.add(mp.semente())) {
					visto.contar("povoado:metropole", 1);
					if (m.queda() != null) {
						visto.contar("rara:queda_na_metropole", 1);
					}
				}
			} else if (p instanceof PlantaDaRuina rp) {
				Povoado ru = rp.ruina();
				if (vista.veCirculo(ru.x(), ru.z(), ru.raio()) && cidades.add(ru.semente())) {
					visto.contar("povoado:ruina", 1);
				}
			}
			for (Predio q : p.predios()) {
				if (!vista.ve(q.x0(), q.z0(), q.x1(), q.z1()) || !predios.add(q.semente())) {
					continue;
				}
				String chave = q.tipo().name();
				visto.contar("predio:" + chave, 1);
				if (q.tipo() == Tipo.ROTATORIA) {
					visto.familia("centro_da_rotatoria").por(Monumentos.centro(q).ordinal());
					continue;
				}
				if (q.tipo() == Tipo.PRACA) {
					continue;
				}
				Volume cru = Assinaturas.desenho(q);
				long[] s = Assinaturas.estrutura(q, cru).niveis();
				visto.familia(chave).por(s);
				visto.familia("TODOS").por(s);
				if (q.tipo() == Tipo.POSTO) {
					String arranjo = Assinaturas.arranjoDoPosto(q, cru);
					visto.rotulo("arranjo_do_posto:" + arranjo);
					visto.familia("arranjo_do_posto").por(arranjo.hashCode());
				}
			}
		}
		for (PlantaDaBase b : bases.values()) {
			Bases.Sitio s = b.sitio();
			if (vista.ve(s.x0(), s.z0(), s.x1(), s.z1())) {
				visto.contar("rara:base_" + s.porte(), 1);
			}
			if (vista.veDeLonge(s.x0(), s.z0(), s.x1(), s.z1())) {
				visto.contar("longe:base", 1);
				Map<String, Integer> partes = new TreeMap<>();
				for (var pa : b.desenho().partes()) {
					partes.merge(pa.nome().replaceAll("[0-9_]+$", ""), 1, Integer::sum);
				}
				visto.familia("base").por(Assinaturas.obra(b.desenho().obra()), (s.porte() + partes.toString()).hashCode());
			}
		}
		for (PlantaDaIndustria d : distritos.values()) {
			Industrias.Sitio s = d.sitio();
			if (vista.ve(s.x0(), s.z0(), s.x1(), s.z1())) {
				visto.contar("rara:distrito_industrial", 1);
			}
			if (vista.veDeLonge(s.x0(), s.z0(), s.x1(), s.z1())) {
				visto.contar("longe:distrito_industrial", 1);
				List<String> tipos = new ArrayList<>();
				long h = 0;
				for (PlantaDaIndustria.LoteNoMundo l : d.lotes()) {
					tipos.add(l.tipo().name());
					long o = Assinaturas.obra(l.colocada().obra());
					h = Assinaturas.mix(h, o);
					visto.familia("lote_industrial").por(o);
				}
				Collections.sort(tipos);
				visto.familia("distrito").por(h, tipos.toString().hashCode());
			}
		}
		for (QuedasDoMundo.Queda q : quedas.values()) {
			int[] cx = q.caixa();
			if (vista.ve(cx[0], cx[1], cx[2], cx[3])) {
				visto.contar("rara:queda_" + q.onde(), 1);
			}
			if (vista.veDeLonge(cx[0], cx[1], cx[2], cx[3])) {
				visto.contar("longe:queda", 1);
				visto.familia("queda").por((q.onde() + ":" + q.tipo() + ":" + q.porte()).hashCode());
			}
		}
		for (Bloqueios.Bloqueio b : policiais.values()) {
			if (vista.ve(b.x(), b.z(), b.x(), b.z())) {
				visto.contar("bloqueio:policial", 1);
			}
		}
		for (BloqueiosMilitares.Bloqueio b : militares.values()) {
			int[] cx = b.caixa();
			if (!vista.veDeLonge(cx[0], cx[1], cx[2], cx[3])) {
				continue;
			}
			if (vista.ve(cx[0], cx[1], cx[2], cx[3])) {
				visto.contar("bloqueio:militar", 1);
				visto.contar("bloqueio:militar_com_acampamento", b.acampamentos().isEmpty() ? 0 : 1);
			}
			visto.contar("longe:bloqueio_militar", 1);
			long hAc = 0;
			for (PlantaDaIndustria.Colocada a : b.acampamentos()) {
				hAc = Assinaturas.mix(hAc, Assinaturas.obra(a.obra()));
				visto.familia("acampamento").por(Assinaturas.obra(a.obra()), Assinaturas.kitDaObra(a.obra(), Set.of("LONA")).hashCode());
			}
			Map<String, Integer> tipos = new TreeMap<>();
			for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
				tipos.merge(v.civil() ? "CIVIL" : v.tipo(), 1, Integer::sum);
			}
			Map<String, Integer> semFila = new TreeMap<>(tipos);
			semFila.remove("CIVIL");
			visto.familia("bloqueio_militar").por(Assinaturas.mix(hAc, tipos.toString().hashCode()), (semFila + ":" + b.acampamentos().size()).hashCode());
		}
	}

	static int[] caixa(List<Predio> predios) {
		if (predios.isEmpty()) {
			return null;
		}
		int[] c = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		for (Predio p : predios) {
			c[0] = Math.min(c[0], p.x0());
			c[1] = Math.min(c[1], p.z0());
			c[2] = Math.max(c[2], p.x1());
			c[3] = Math.max(c[3], p.z1());
		}
		return c;
	}

	// ========================================================================================== os veículos
	/**
	 * Os veículos a até VISTA_PERTO do caminho, pelo Estacionar.veiculosDoChunk (o que o chunk põe; a sonda dos carros): a família "veiculo"
	 * (idêntico, gêmeo, parecido; só os da rua e os militares), as cenas (o batido no poste, o virado, o engarrafamento pela soma de 1/fila)
	 * e as peças soltas candidatas.
	 */
	public static void veiculos(Rodovias r, Vista vista, Visto visto) {
		Map<String, Carro> vistos = new HashMap<>();
		int candidatas = 0;
		for (long k : vista.chunks) {
			int x0 = (int) (k >> 32) * 16;
			int z0 = (int) k * 16;
			QuedasNaMetropole.NoChunk metro = QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15);
			List<Carro> doChunk = Estacionar.veiculosDoChunk(r, x0, z0, metro).carros();
			for (Carro c : doChunk) {
				if (c.mestreX() >> 4 == x0 >> 4 && c.mestreZ() >> 4 == z0 >> 4 && vista.vePerto(c.x(), c.z())) {
					vistos.putIfAbsent(c.semente() + ":" + c.mestreX() + ":" + c.mestreZ(), c);
				}
			}
			for (JuntoDosCarros.Solta s : JuntoDosCarros.candidatos(r, x0, z0, NaOficina.foraDasOficinas(r, x0, z0, doChunk))) {
				Carro c = s.primeiro();
				if (c.mestreX() >> 4 == x0 >> 4 && c.mestreZ() >> 4 == z0 >> 4 && vista.vePerto(c.x(), c.z())) {
					candidatas++;
				}
			}
		}
		Familia f = visto.familia("veiculo");
		double engarrafamentos = 0;
		List<String> chaves = new ArrayList<>(vistos.keySet());
		Collections.sort(chaves);
		for (String chave : chaves) {
			Carro c = vistos.get(chave);
			if (!c.tipo().categoria.daRua() && !c.tipo().militar()) {
				continue;
			}
			f.por(Assinaturas.veiculo(c));
			visto.contar("veiculo:" + c.tipo().name(), 1);
			if (c.fila() > 0) {
				engarrafamentos += 1.0 / c.fila();
			}
			if (NoPoste.batidoNoPoste(c)) {
				visto.contar("cena:batido_no_poste", 1);
			}
			boolean duasRodas = c.tipo() == TipoDeCarro.MOTO || c.tipo() == TipoDeCarro.BICICLETA;
			if (!duasRodas && !c.deRodas()) {
				visto.contar("cena:virado", 1);
			}
		}
		visto.contar("veiculos", f.n());
		visto.contar("cena:engarrafamento_x100", (int) Math.round(100 * engarrafamentos));
		visto.contar("pecas_candidatas", candidatas);
	}

	// =========================================================================================== os cômodos
	/** Os cômodos mobiliados dos prédios das vilas e das metrópoles a até VISTA_PERTO do caminho: a família "comodo:AMBIENTE". */
	public static void comodos(Rodovias r, Vista vista, Visto visto) {
		Map<Planta, Boolean> plantas = new IdentityHashMap<>();
		for (long k : vista.ladrilhos) {
			int x0 = (int) (k >> 32) * 256;
			int z0 = (int) k * 256;
			for (Planta p : r.plantasPerto(x0, z0, x0 + 255, z0 + 255)) {
				if (p instanceof PlantaDaVila || p instanceof PlantaDaMetropole) {
					plantas.put(p, true);
				}
			}
		}
		Set<Long> predios = new HashSet<>();
		for (Planta pl : plantas.keySet()) {
			for (Predio p : pl.predios()) {
				if (!vista.vePerto(p.x0(), p.z0(), p.x1(), p.z1()) || !predios.add(p.semente()) || Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM) {
					continue;
				}
				for (Map.Entry<Ambiente, long[]> e : Assinaturas.comodos(p, r.volume(p, pl.explosoes()))) {
					visto.familia("comodo:" + e.getKey().name()).por(e.getValue());
				}
			}
		}
	}

	// ============================================================================================== as fontes
	/**
	 * As coisas das fontes das frentes a até VISTA_PERTO do caminho: a família "fonte:NOME:FAMILIA" (a assinatura) e o rótulo. A fonte é
	 * chamada chunk a chunk, nos chunks a até VISTA_PERTO (a 2A, 17/10/2026: os veículos e os cômodos custam por chunk, e os ladrilhos de
	 * 256 em volta do caminho são ~5 vezes a área; a coisa a até VISTA_PERTO cai sempre num desses chunks).
	 */
	public static void fontes(Rodovias r, Vista vista, Visto visto, List<Fonte> fontes) {
		for (Fonte fonte : fontes) {
			Map<String, Fonte.Coisa> unicas = new TreeMap<>();
			for (long k : vista.chunks) {
				int x0 = (int) (k >> 32) * 16;
				int z0 = (int) k * 16;
				for (Fonte.Coisa c : fonte.coisas(r, x0, z0, x0 + 15, z0 + 15)) {
					if (vista.vePerto(c.x(), c.z())) {
						unicas.putIfAbsent(String.format(Locale.ROOT, "%s:%.2f:%.2f", c.familia(), c.x(), c.z()), c);
					}
				}
			}
			Map<String, List<Fonte.Coisa>> porFamilia = new TreeMap<>();
			for (Fonte.Coisa c : unicas.values()) {
				visto.familia("fonte:" + fonte.nome() + ":" + c.familia()).por(c.assinatura());
				visto.contar("fonte:" + fonte.nome() + ":" + c.familia(), 1);
				visto.rotulo("fonte:" + fonte.nome() + ":" + c.familia() + ":" + c.rotulo());
				porFamilia.computeIfAbsent(c.familia(), k -> new ArrayList<>()).add(c);
			}
			// a mesma família perto (a 2A, 17/10/2026: "nenhuma rara perto de outra da mesma família"): os pares a até PERTO_DA_MESMA, só
			// nas famílias pequenas da caminhada (as raras; as comuns, como os focos e as torres, não contam)
			for (Map.Entry<String, List<Fonte.Coisa>> e : porFamilia.entrySet()) {
				List<Fonte.Coisa> l = e.getValue();
				if (l.size() < 2 || l.size() > 40) {
					continue;
				}
				int pares = 0;
				for (int i = 0; i < l.size(); i++) {
					for (int j = i + 1; j < l.size(); j++) {
						pares += Math.hypot(l.get(i).x() - l.get(j).x(), l.get(i).z() - l.get(j).z()) <= PERTO_DA_MESMA ? 1 : 0;
					}
				}
				visto.contar("par:fonte:" + fonte.nome() + ":" + e.getKey(), pares);
			}
		}
	}

	/** A distância em que duas coisas raras da mesma família contam como "perto" (a vista de 160 do estudo: o que se vê de um ponto). */
	public static final double PERTO_DA_MESMA = 160;

	/** Tudo o que a caminhada vê: as estruturas, e (se pedidos) os veículos, os cômodos e as fontes. */
	public static Visto ver(Rodovias r, IndustriasDoMundo ind, Caminho c, boolean veiculos, boolean comodos, List<Fonte> fontes) {
		Visto visto = new Visto();
		visto.km = c.comprimento() / 1000;
		Vista vista = new Vista(c.pontos());
		estruturas(r, ind, c, vista, visto);
		if (veiculos) {
			veiculos(r, vista, visto);
		}
		if (comodos) {
			comodos(r, vista, visto);
		}
		fontes(r, vista, visto, fontes);
		return visto;
	}

	// =============================================================================================== o resumo
	/** O resumo de muitas caminhadas: por chave, os valores; por família, {n, distintos por nível, maior por nível}. */
	public static final class Resumo {
		public final List<Visto> caminhadas = new ArrayList<>();
		public final Map<String, Familia> acervo = new TreeMap<>();
		public final Map<String, Integer> rotulos = new TreeMap<>();

		public void por(Visto v) {
			this.caminhadas.add(v);
			for (var e : v.familias.entrySet()) {
				this.acervo.computeIfAbsent(e.getKey(), k -> new Familia()).exemplares.addAll(e.getValue().exemplares);
			}
			for (var e : v.rotulos.entrySet()) {
				this.rotulos.merge(e.getKey(), e.getValue(), Integer::sum);
			}
		}

		public int n() {
			return this.caminhadas.size();
		}

		/** A média da contagem por caminhada. */
		public double media(String k) {
			double s = 0;
			for (Visto v : this.caminhadas) {
				s += v.contagem.getOrDefault(k, 0);
			}
			return this.caminhadas.isEmpty() ? 0 : s / this.caminhadas.size();
		}

		/** As chaves das contagens que começam com o prefixo (em qualquer caminhada), em ordem (a 2A, 17/10/2026). */
		public java.util.SortedSet<String> chaves(String prefixo) {
			java.util.TreeSet<String> s = new java.util.TreeSet<>();
			for (Visto v : this.caminhadas) {
				for (String k : v.contagem.keySet()) {
					if (k.startsWith(prefixo)) {
						s.add(k);
					}
				}
			}
			return s;
		}

		/** A soma das contagens cuja chave começa com o prefixo, numa caminhada. */
		public static int soma(Visto v, String prefixo) {
			int s = 0;
			for (var e : v.contagem.entrySet()) {
				if (e.getKey().startsWith(prefixo)) {
					s += e.getValue();
				}
			}
			return s;
		}

		/** O maior valor da contagem (pelo prefixo) numa caminhada. */
		public int maximo(String prefixo) {
			int m = 0;
			for (Visto v : this.caminhadas) {
				m = Math.max(m, soma(v, prefixo));
			}
			return m;
		}

		/** Em quantas caminhadas a contagem (pelo prefixo) chega a 'pelo menos'. */
		public int caminhadasCom(String prefixo, int peloMenos) {
			int n = 0;
			for (Visto v : this.caminhadas) {
				n += soma(v, prefixo) >= peloMenos ? 1 : 0;
			}
			return n;
		}

		/** Os vistos médios da família por caminhada. */
		public double vistos(String familia) {
			double s = 0;
			for (Visto v : this.caminhadas) {
				Familia f = v.familias.get(familia);
				s += f == null ? 0 : f.n();
			}
			return this.caminhadas.isEmpty() ? 0 : s / this.caminhadas.size();
		}

		/** As repetições médias da família no nível (n − distintos, por caminhada). */
		public double repeticoes(String familia, int nivel) {
			double s = 0;
			for (Visto v : this.caminhadas) {
				Familia f = v.familias.get(familia);
				s += f == null ? 0 : f.n() - f.distintos(nivel);
			}
			return this.caminhadas.isEmpty() ? 0 : s / this.caminhadas.size();
		}

		/** Os repetidos ÷ os vistos da família no nível (a soma das caminhadas). */
		public double razao(String familia, int nivel) {
			double vistos = this.vistos(familia);
			return vistos == 0 ? 0 : this.repeticoes(familia, nivel) / vistos;
		}

		/** A maior multiplicidade da família no nível, numa caminhada. */
		public int maior(String familia, int nivel) {
			int m = 0;
			for (Visto v : this.caminhadas) {
				Familia f = v.familias.get(familia);
				m = Math.max(m, f == null ? 0 : f.maior(nivel));
			}
			return m;
		}

		/** O maior número de repetidos (n − distintos) da família no nível, numa caminhada. */
		public int maiorRepeticao(String familia, int nivel) {
			int m = 0;
			for (Visto v : this.caminhadas) {
				Familia f = v.familias.get(familia);
				m = Math.max(m, f == null ? 0 : f.n() - f.distintos(nivel));
			}
			return m;
		}

		/** Em quantas caminhadas a família repete no nível. */
		public int caminhadasComRepeticao(String familia, int nivel) {
			int n = 0;
			for (Visto v : this.caminhadas) {
				Familia f = v.familias.get(familia);
				n += f != null && f.n() > f.distintos(nivel) ? 1 : 0;
			}
			return n;
		}
	}

	// ================================================================================================ o censo
	static void ponto(Map<String, List<double[]>> pontos, String k, double x, double z) {
		pontos.computeIfAbsent(k, c -> new ArrayList<>()).add(new double[] {x, z});
	}

	/**
	 * OS PONTOS DO CENSO no quadrado (x0, z0)-(x1, z1) (a sonda: o centro de cada coisa): as metrópoles, as vilas, as ruínas, as bases, os
	 * distritos, os presídios, os aeroportos, as pistas de terra, os bloqueios militares, as quedas na metrópole e fora, os bloqueios
	 * policiais, os bancos, as oficinas, as feiras, os postos e os km de rodovia.
	 */
	public static Map<String, List<double[]>> pontos(Rodovias r, IndustriasDoMundo ind, int x0, int z0, int x1, int z1) {
		Povoados pv = r.povoados();
		Map<String, List<double[]>> pontos = new TreeMap<>();
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(x1, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(z1, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = pv.metropoleDaCelula(cx, cz);
				if (m == null || m.x() < x0 || m.x() > x1 || m.z() < z0 || m.z() > z1) {
					continue;
				}
				ponto(pontos, "metropole", m.x(), m.z());
				Bases.Sitio b = r.bases().bases().sitio(m);
				if (b != null) {
					ponto(pontos, "base", (b.x0() + b.x1()) / 2.0, (b.z0() + b.z1()) / 2.0);
					PlantaDaBase pb = r.bases().planta(m);
					if (pb != null && pb.bloqueio() != null) {
						ponto(pontos, "bloqueio_militar", pb.bloqueio().x(), pb.bloqueio().z());
					}
				}
				if (ind != null) {
					Industrias.Sitio d = ind.industrias().sitio(m);
					if (d != null) {
						ponto(pontos, "distrito_industrial", (d.x0() + d.x1()) / 2.0, (d.z0() + d.z1()) / 2.0);
					}
				}
				Presidios.Sitio pr = r.presidios().presidios().sitio(m);
				if (pr != null) {
					ponto(pontos, "presidio", (pr.x0() + pr.x1()) / 2.0, (pr.z0() + pr.z1()) / 2.0);
				}
				Aeroportos.Sitio a = r.aeroportos().aeroportos().sitio(m);
				if (a != null) {
					ponto(pontos, "aeroporto", a.cx(), a.cz());
				}
				Pistas.Sitio ps = r.pistas().pistas().sitio(m);
				if (ps != null) {
					int[] al = ps.alcance();
					ponto(pontos, "pista_de_terra", (al[0] + al[2]) / 2.0, (al[1] + al[3]) / 2.0);
				}
				for (BloqueiosMilitares.Bloqueio bm : r.bases().bloqueios(m).lista()) {
					ponto(pontos, "bloqueio_militar", bm.x(), bm.z());
				}
				PlantaDaMetropole pm = r.plantaDaMetropole(m);
				if (pm.queda() != null) {
					ponto(pontos, "queda_na_metropole", m.x(), m.z());
				}
				for (Bloqueios.Bloqueio bp : r.bloqueios(m).lista()) {
					ponto(pontos, "bloqueio_policial", bp.x(), bp.z());
				}
				for (Predio q : pm.predios()) {
					if (q.tipo() == Tipo.BANCO || q.tipo() == Tipo.OFICINA || q.tipo() == Tipo.FEIRA) {
						ponto(pontos, q.tipo().name().toLowerCase(Locale.ROOT), (q.x0() + q.x1()) / 2.0, (q.z0() + q.z1()) / 2.0);
					}
				}
			}
		}
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_VILA); cx <= Math.floorDiv(x1, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_VILA); cz <= Math.floorDiv(z1, Povoados.CELULA_VILA); cz++) {
				Povoado v = pv.noDaCelula(cx, cz);
				if (v == null || v.tipo() != Povoados.Tipo.VILA || v.x() < x0 || v.x() > x1 || v.z() < z0 || v.z() > z1) {
					continue;
				}
				ponto(pontos, "vila", v.x(), v.z());
				Pistas.Sitio ps = r.pistas().pistas().sitio(v);
				if (ps != null) {
					int[] al = ps.alcance();
					ponto(pontos, "pista_de_terra", (al[0] + al[2]) / 2.0, (al[1] + al[3]) / 2.0);
				}
				for (Bloqueios.Bloqueio bp : r.bloqueios(v).lista()) {
					ponto(pontos, "bloqueio_policial", bp.x(), bp.z());
				}
				for (Predio q : r.planta(v).predios()) {
					if (q.tipo() == Tipo.BANCO || q.tipo() == Tipo.OFICINA || q.tipo() == Tipo.FEIRA) {
						ponto(pontos, q.tipo().name().toLowerCase(Locale.ROOT), (q.x0() + q.x1()) / 2.0, (q.z0() + q.z1()) / 2.0);
					}
				}
			}
		}
		for (int cx = Math.floorDiv(x0, Povoados.CELULA_RUINA); cx <= Math.floorDiv(x1, Povoados.CELULA_RUINA); cx++) {
			for (int cz = Math.floorDiv(z0, Povoados.CELULA_RUINA); cz <= Math.floorDiv(z1, Povoados.CELULA_RUINA); cz++) {
				Povoado ru = pv.ruinaDaCelula(cx, cz);
				if (ru == null || ru.x() < x0 || ru.x() > x1 || ru.z() < z0 || ru.z() > z1) {
					continue;
				}
				ponto(pontos, "ruina", ru.x(), ru.z());
			}
		}
		for (Trecho t : pv.trechosPerto(x0, z0, x1, z1, 0)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (double s = 500; s < t.comprimento(); s += 1000) {
				double[] p = Povoados.pontoNaEstacao(t, s);
				if (p[0] >= x0 && p[0] <= x1 && p[1] >= z0 && p[1] <= z1) {
					ponto(pontos, "km_de_rodovia", p[0], p[1]);
				}
			}
			for (Predio q : r.plantaDaRodovia(t).predios()) {
				double mx = (q.x0() + q.x1()) / 2.0;
				double mz = (q.z0() + q.z1()) / 2.0;
				if (mx >= x0 && mx <= x1 && mz >= z0 && mz <= z1) {
					ponto(pontos, "posto", mx, mz);
				}
			}
		}
		for (PlantaDoAterroSanitario a : AterrosSanitariosDoMundo.de(r).perto(x0, z0, x1, z1, 0)) {
			AterrosSanitarios.Sitio s = a.sitio();
			double mx = (s.x0() + s.x1()) / 2.0;
			double mz = (s.z0() + s.z1()) / 2.0;
			if (mx >= x0 && mx <= x1 && mz >= z0 && mz <= z1) {
				ponto(pontos, "aterro_sanitario", mx, mz);
			}
		}
		for (QuedasDoMundo.Queda q : r.quedas().perto(x0, z0, x1, z1, 0)) {
			int[] cx = q.caixa();
			double mx = (cx[0] + cx[2]) / 2.0;
			double mz = (cx[1] + cx[3]) / 2.0;
			if (mx >= x0 && mx <= x1 && mz >= z0 && mz <= z1) {
				ponto(pontos, "queda_fora", mx, mz);
			}
		}
		return pontos;
	}

	/**
	 * Conta, em cada círculo de 'raio' em volta dos centros, os pontos de cada família, e junta em 'acumulado' (por família, uma contagem
	 * por círculo, na ordem: os círculos de outro mundo vão depois). 'antes' é quantos círculos o acumulado já tinha (a família que não
	 * aparecia ganha os zeros deles).
	 */
	public static void contar(Map<String, List<Integer>> acumulado, int antes, Map<String, List<double[]>> pontos, List<double[]> centros, double raio) {
		Set<String> familias = new java.util.TreeSet<>(acumulado.keySet());
		familias.addAll(pontos.keySet());
		for (String f : familias) {
			List<Integer> l = acumulado.computeIfAbsent(f, k -> new ArrayList<>());
			while (l.size() < antes) {
				l.add(0);
			}
			List<double[]> ps = pontos.getOrDefault(f, List.of());
			for (double[] c : centros) {
				int n = 0;
				for (double[] p : ps) {
					n += Math.hypot(p[0] - c[0], p[1] - c[1]) <= raio ? 1 : 0;
				}
				l.add(n);
			}
		}
	}

	/** O censo dos círculos contados: por família, {a média, o p10, a mediana, o p90, o máximo, a parte com 1 ou mais, a parte com 2 ou mais}. */
	public static Map<String, double[]> censo(Map<String, List<Integer>> acumulado) {
		Map<String, double[]> censo = new TreeMap<>();
		for (var e : acumulado.entrySet()) {
			int[] n = e.getValue().stream().mapToInt(Integer::intValue).toArray();
			if (n.length == 0) {
				continue;
			}
			int[] o = n.clone();
			java.util.Arrays.sort(o);
			double media = java.util.Arrays.stream(n).average().orElse(0);
			long um = java.util.Arrays.stream(n).filter(k -> k >= 1).count();
			long dois = java.util.Arrays.stream(n).filter(k -> k >= 2).count();
			censo.put(e.getKey(), new double[] {media, o[o.length / 10], o[o.length / 2], o[o.length * 9 / 10], o[o.length - 1], um / (double) n.length,
				dois / (double) n.length});
		}
		return censo;
	}
}
