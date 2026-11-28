package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;

/**
 * A CÂMERA DA 2ª PARTE DA FRENTE 4C (a decoração parte 3, a onda 4, 10/11/2026; o /dd veiculos4c do devilsden_dev, as mesmas palavras ir, perto
 * e onde da 1ª parte): onde estão os cortes das frentes de antes que a 2ª parte pôs no mundo (o Veiculos4C2, o Pecas4C2, o
 * AtendimentoDeSolo.extrasDa4C2, o NaIndustria.picapeDoSaque e a viatura atrás do carro-forte arrombado do CarrosFortes), achados COM A MESMA
 * CONTA QUE O MUNDO PÕE: cada coisa pela função que o Estacionar (o veiculosDoChunk, o construir) e o NaIndustria chamam, com o lugar dela (a
 * rua, a rodovia, o prédio, o hidrante, o acesso do metrô, o aterro, o aeroporto, o marco do distrito), nunca uma conta paralela; o mundo só põe
 * por cima o filtro da queda na metrópole e o da coleta, como na 1ª parte (Veiculos4C.achar).
 * <p>
 * ⛑ A lição da 1ª parte (06/11/2026): o Rodovias.plantasPerto e o trechosPerto de um retângulo largo só veem as cidades perto do MEIO dele (o
 * Povoados.nosPerto do meio); a busca larga não via as cidades de longe. Aqui as cidades vêm célula a célula (o laço do
 * Veiculos4C.plantasDasCidades, sem o plantasPerto do retângulo inteiro: as ruínas e as plantas da beira da rodovia não têm nada da 2ª parte, e
 * calculá-las a 12.000 blocos custa), e as funções de cada lugar se chamam com o lugar de CADA cidade (as ruas dela, os prédios dela, a
 * sinalização dela), nunca com o retângulo da busca. As rodovias vêm da rede do Povoados (o alcance cresce com o retângulo: as mesmas do
 * Rodovias.trechosPerto do mundo, o mesmo Trecho guardado) e dos acessos dos aeroportos; os aeroportos, os aterros, os presídios e os distritos,
 * dos sítios deles (o perto de cada um aceita o retângulo largo).
 * <p>
 * Só sob a RegraDa4C2 (fora dela, nada). Sem conta na regra de antes: no jogo, a regra de antes suja as contas guardadas (a viatura atrás do
 * carro-forte, as caixas de antes); a prova do limite é do Frente4C2Test.
 */
public final class Busca4C2 {
	/** As coisas que a câmera procura (o /dd veiculos4c ir COISA ...): nenhuma tem o nome de uma do Veiculos4C.COISAS. */
	public static final List<String> COISAS = List.of("ambulancia_de_caixa", "treino_nos_tambores", "bicicleta_na_praca", "carro_no_hidrante",
			"viatura_atras", "moto_de_transito", "moto_de_resgate", "rede_do_caminhoneiro", "picape_do_saque", "caminhao_na_rampa", "carreta_tombada",
			"mesa_do_atendimento", "pilha_de_patinetes", "patinete_no_patamar", "porta_do_xadrez", "armario_aberto", "bicicleta_na_doca",
			"patinete_na_zona", "bicicleta_largada", "fora_de_estrada_na_oficina", "carrinho_enterrado", "onibus_articulado", "patinete_encostado",
			"mala_rachada", "estojo_de_violao", "helicoptero_no_heliponto", "carro_na_garagem", "carro_na_desabada", "bicicleta_na_garagem",
			"lixao_da_vila", "carcacas_empilhadas", "carroca_sem_roda", "carro_na_fita", "auto_de_linha_no_metro",
			// a frente F6 da rota nova (28/11/2026): as variações do articulado (Articulados.NA_BUSCA)
			"articulado_canivete", "articulado_rasgado", "articulado_desengatado", "articulado_tombado");

	/** O que vai até o fim da rua (a calçada, o carro na pista) e da rodovia: a rua mais longe do retângulo que isto não tem nada nele. */
	private static final int FOLGA_DA_RUA = TipoDeCarro.ALCANCE_DA_RUA + 24;

	/**
	 * O alcance das buscas de cada coisa no /dd veiculos4c (os números são do devilsden_dev: IrNosVeiculos4C.DA_CIDADE, DOS_QUARTEIS e
	 * DOS_LUGARES; a classe aqui, um lugar só para o /dd e o Busca4C2Test).
	 */
	public enum Alcance {
		/** A calçada e as ruas das cidades (até 24.000 blocos). */
		DA_CIDADE,
		/** Os quartéis, as delegacias, os hospitais e as rodovias (até 48.000; as primeiras buscas curtas: o "perto" fica barato). */
		DOS_QUARTEIS,
		/** Os distritos, os aterros e os aeroportos (até 48.000; os sítios são raros, a primeira busca já é larga). */
		DOS_LUGARES
	}

	/**
	 * O alcance da coisa: as da calçada e das ruas (a ambulância de caixa, a bicicleta na praça, o carro no hidrante, a moto de trânsito, a pilha e
	 * o patinete do metrô) DA_CIDADE; as dos quartéis, das delegacias e dos hospitais (o treino, a moto de resgate, a porta do xadrez, o armário)
	 * e as das rodovias (a viatura atrás do carro-forte, a rede: a Frota das rodovias do quadrado inteiro) DOS_QUARTEIS; as dos distritos, dos
	 * aterros e dos aeroportos (a picape do saque, o caminhão na rampa, a carreta tombada, a mesa) DOS_LUGARES.
	 */
	public static Alcance alcance(String coisa) {
		return switch (coisa) {
			case "treino_nos_tambores", "moto_de_resgate", "porta_do_xadrez", "armario_aberto", "viatura_atras", "rede_do_caminhoneiro" -> Alcance.DOS_QUARTEIS;
			case "picape_do_saque", "caminhao_na_rampa", "carreta_tombada", "mesa_do_atendimento" -> Alcance.DOS_LUGARES;
			// a 2ª parte da 4C, a seção B (12/11/2026): as minas e as quedas no ermo, longe das cidades
			case "fora_de_estrada_na_oficina", "carrinho_enterrado" -> Alcance.DOS_LUGARES;
			// a seção F (13/11/2026): os destroços dos aeroportos e das quedas, as pistas de terra, os bloqueios militares (MalasDa4C2)
			case "mala_rachada", "estojo_de_violao" -> Alcance.DOS_LUGARES;
			// a seção I (13/11/2026): o helicóptero na laje do hospital (as garagens das casas ficam nas da cidade)
			case "helicoptero_no_heliponto" -> Alcance.DOS_QUARTEIS;
			// a seção J (13/11/2026): o lixão da vila, um sítio raro fora dela (LixaoDaVila4C2)
			case "lixao_da_vila", "carcacas_empilhadas", "carroca_sem_roda" -> Alcance.DOS_LUGARES;
			default -> Alcance.DA_CIDADE;
		};
	}

	/**
	 * O que a busca achou: o alvo da câmera; o veículo (o da porta é o primeiro lugar da peça solta, o do patinete também: o mundo põe o primeiro
	 * que serve); o miúdo (a mesa do atendimento; senão null); o dono (o camburão da porta arrancada; senão null). O teste confere o veículo
	 * contra o que o mundo põe no chunk dele.
	 */
	record Achado(Veiculos4C.Alvo alvo, Carro carro, Miudos2C.Miudo miudo, Carro dono) {
	}

	private Busca4C2() {
	}

	/**
	 * Os alvos da coisa no quadrado de lado 2 'raio' em volta de (px, pz), do mais perto para o mais longe (a mesma conta que o mundo põe).
	 * 'industrias': os distritos do mundo (o IndustriasDoMundo.de do jogo ou do teste; só a picape do saque lê; null: nenhuma picape).
	 */
	public static List<Veiculos4C.Alvo> achar(Rodovias r, IndustriasDoMundo industrias, String coisa, int px, int pz, int raio) {
		List<Veiculos4C.Alvo> l = new ArrayList<>();
		for (Achado a : achados(r, industrias, coisa, px, pz, raio)) {
			l.add(a.alvo());
		}
		return l;
	}

	/** O mesmo do achar, com o veículo e o miúdo de cada alvo (o Busca4C2Test). */
	static List<Achado> achados(Rodovias r, IndustriasDoMundo industrias, String coisa, int px, int pz, int raio) {
		if (!RegraDa4C2.ativa() || !COISAS.contains(coisa)) {
			return List.of();
		}
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		List<Achado> l = new ArrayList<>();
		switch (coisa) {
			case "ambulancia_de_caixa" -> ambulancias(r, x0, z0, x1, z1, l);
			case "rede_do_caminhoneiro" -> redes(r, x0, z0, x1, z1, l);
			case "viatura_atras" -> viaturas(r, x0, z0, x1, z1, l);
			case "moto_de_transito", "pilha_de_patinetes" -> naCalcada(r, coisa, x0, z0, x1, z1, l);
			case "treino_nos_tambores", "moto_de_resgate" -> nosQuarteis(r, coisa, x0, z0, x1, z1, l);
			case "bicicleta_na_praca" -> nasPracas(r, x0, z0, x1, z1, l);
			case "carro_no_hidrante" -> nosHidrantes(r, x0, z0, x1, z1, l);
			case "armario_aberto" -> nosHospitais(r, x0, z0, x1, z1, l);
			case "porta_do_xadrez" -> portas(r, x0, z0, x1, z1, l);
			case "patinete_no_patamar" -> nosPatamares(r, x0, z0, x1, z1, l);
			case "picape_do_saque" -> nasIndustrias(industrias, x0, z0, x1, z1, l);
			case "caminhao_na_rampa" -> nosAterros(r, x0, z0, x1, z1, l);
			case "fora_de_estrada_na_oficina" -> OficinaDaMina4C2.caminhoesPerto(r, x0, z0, x1, z1).forEach(c -> l.add(achado(c, "nos_cavaletes")));
			case "carrinho_enterrado" -> carrinhosEnterrados(r, x0, z0, x1, z1, l);
			case "bicicleta_na_doca", "patinete_na_zona", "bicicleta_largada" -> Compartilhados4C2.achar(r, cidades(r, x0, z0, x1, z1), coisa, x0, z0, x1, z1, l);
			case "onibus_articulado", "articulado_canivete", "articulado_rasgado", "articulado_desengatado", "articulado_tombado" ->
				Articulados.achados(r, coisa, x0, z0, x1, z1, l);
			// a seção E (13/11/2026): o patinete da calçada encostado no poste ou na lixeira (PatinetesEncostados), as metrópoles célula a célula
			case "patinete_encostado" -> PatinetesEncostados.achar(r, cidades(r, x0, z0, x1, z1), x0, z0, x1, z1, l);
			// a seção F (13/11/2026): as malas rachadas e o estojo de violão (MalasDa4C2: a mesma troca do passo dos miúdos), pelos sítios
			case "mala_rachada", "estojo_de_violao" -> MalasDa4C2.achar(r, coisa, x0, z0, x1, z1, l);
			// a seção H (13/11/2026): o carro da fila em cima da fita de pregos (CarroNaFita) e o auto de linha no túnel do metrô (AutoDeLinhaDoMetro),
			// as cidades célula a célula
			case "carro_na_fita" -> CarroNaFita.achar(r, cidades(r, x0, z0, x1, z1), x0, z0, x1, z1, l);
			case "auto_de_linha_no_metro" -> AutoDeLinhaDoMetro.achar(cidades(r, x0, z0, x1, z1), x0, z0, x1, z1, l);
			// a seção I (13/11/2026): o helicóptero no heliponto do hospital (Helipontos4C2) e o carro, o amassado e a bicicleta da garagem da casa
			// (Garagens4C2), as cidades célula a célula
			case "helicoptero_no_heliponto" -> Helipontos4C2.achar(r, cidades(r, x0, z0, x1, z1), x0, z0, x1, z1, l);
			case "carro_na_garagem", "carro_na_desabada", "bicicleta_na_garagem" -> Garagens4C2.achar(r, cidades(r, x0, z0, x1, z1), coisa, x0, z0, x1, z1, l);
			// a seção J (13/11/2026): as carcaças, a pilha e a carroça sem roda do lixão da vila (LixaoDaVila4C2: o primeiro lugar de cada uma), as
			// vilas célula a célula
			case "lixao_da_vila", "carcacas_empilhadas", "carroca_sem_roda" -> LixaoDaVila4C2.achar(r, coisa, x0, z0, x1, z1, l);
			default -> nosAeroportos(r, coisa, x0, z0, x1, z1, l);
		}
		// um lugar só uma vez (o quartel vizinho que encosta no retângulo do outro, o camburão de duas listas), dentro do quadrado, o mais perto
		// primeiro
		Set<String> vistos = new HashSet<>();
		List<Achado> saida = new ArrayList<>();
		for (Achado a : l) {
			Veiculos4C.Alvo v = a.alvo();
			if (Math.abs(v.x() - px) <= raio && Math.abs(v.z() - pz) <= raio && vistos.add(v.texto())) {
				saida.add(a);
			}
		}
		saida.sort((a, b) -> Double.compare(Math.hypot(a.alvo().x() - px, a.alvo().z() - pz), Math.hypot(b.alvo().x() - px, b.alvo().z() - pz)));
		return saida;
	}

	// ============================================================================================ os lugares
	/**
	 * As plantas das vilas e das metrópoles que encostam no retângulo, célula a célula: o laço do Veiculos4C.plantasDasCidades (o círculo mais
	 * 40 encosta nele), sem o plantasPerto do retângulo inteiro.
	 */
	static List<Planta> cidades(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Planta> l = new ArrayList<>();
		Set<Long> vistas = new HashSet<>();
		int celula = Povoados.CELULA_VILA;
		for (int cx = Math.floorDiv(x0, celula) - 1; cx <= Math.floorDiv(x1, celula) + 1; cx++) {
			for (int cz = Math.floorDiv(z0, celula) - 1; cz <= Math.floorDiv(z1, celula) + 1; cz++) {
				Povoado no = r.povoados().noDaCelula(cx, cz);
				if (no == null || !vistas.add(no.semente())) {
					continue;
				}
				double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - x1));
				double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - z1));
				if (Math.hypot(dx, dz) > no.raio() + 40) {
					continue;
				}
				l.add(no.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(no) : r.planta(no));
			}
		}
		return l;
	}

	/** O povoado da planta da cidade (a vila ou a metrópole). */
	private static Povoado povoado(Planta p) {
		return p instanceof PlantaDaMetropole m ? m.metropole() : ((PlantaDaVila) p).vila();
	}

	/** As ruas das cidades ('soMetropoles': só as das metrópoles) que passam perto do retângulo. */
	private static List<Trecho> ruas(List<Planta> cidades, boolean soMetropoles, int x0, int z0, int x1, int z1) {
		List<Trecho> l = new ArrayList<>();
		for (Planta p : cidades) {
			List<Trecho> ruas = p instanceof PlantaDaMetropole m ? m.ruas() : soMetropoles ? List.of() : ((PlantaDaVila) p).ruas();
			for (Trecho t : ruas) {
				if (Povoados.indicesPerto(t, x0, z0, x1, z1, FOLGA_DA_RUA) != null) {
					l.add(t);
				}
			}
		}
		return l;
	}

	/**
	 * As rodovias que passam perto do retângulo: as da rede do Povoados (o alcance dele cresce com o retângulo; o Trecho é o mesmo guardado que o
	 * Rodovias.trechosPerto do mundo dá, região a região) e os acessos dos aeroportos (rodovias como as da rede).
	 */
	static List<Trecho> rodovias(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Trecho> todas = new ArrayList<>(r.povoados().trechosPerto(x0, z0, x1, z1, Rodovias.ALCANCE));
		todas.addAll(r.aeroportos().acessosPerto(x0, z0, x1, z1, Rodovias.ALCANCE));
		List<Trecho> l = new ArrayList<>();
		Set<Long> vistas = new HashSet<>();
		for (Trecho t : todas) {
			if (!t.rua() && !t.ferrovia() && vistas.add(t.semente()) && Povoados.indicesPerto(t, x0, z0, x1, z1, FOLGA_DA_RUA) != null) {
				l.add(t);
			}
		}
		return l;
	}

	/** O prédio fica fora do retângulo? */
	private static boolean fora(Predio p, int x0, int z0, int x1, int z1) {
		return p.x1() < x0 || p.x0() > x1 || p.z1() < z0 || p.z0() > z1;
	}

	/** O meio do veículo fica no retângulo? */
	private static boolean dentro(Carro c, int x0, int z0, int x1, int z1) {
		return c.x() >= x0 && c.x() <= x1 + 1 && c.z() >= z0 && c.z() <= z1 + 1;
	}

	/**
	 * O carro da Frota da rodovia está no pedaço de pé dela? (o Frota.perto: a rodovia que chega numa metrópole termina na primeira rua; o
	 * Rodovias.faixaConstruida pelo chunk do meio do carro, o mesmo do mundo). Na rua, sempre.
	 */
	private static boolean dePe(Rodovias r, Trecho t, Carro c) {
		if (t.rua()) {
			return true;
		}
		int x0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
		int z0 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
		double[] faixa = r.faixaConstruida(t, x0, z0, x0 + 15, z0 + 15);
		if (faixa == null) {
			return true;
		}
		double s = Povoados.posicao(t, c.x(), c.z()).estacao();
		return s >= faixa[0] && s <= faixa[1];
	}

	private static Achado achado(Carro c, String cena) {
		return new Achado(new Veiculos4C.Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(Locale.ROOT, "%s (%s) em (%.1f, %.1f, %.1f)",
				c.tipo().nome(), cena, c.x(), c.chao(), c.z())), c, null, null);
	}

	// ============================================================================================ cada coisa
	/** A ambulância de caixa: as vans da Frota das ruas das cidades e das rodovias (só as do pedaço de pé), pelo Veiculos4C2.ambulanciaDeCaixa. */
	private static void ambulancias(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		List<Trecho> trechos = ruas(cidades(r, x0, z0, x1, z1), false, x0, z0, x1, z1);
		trechos.addAll(rodovias(r, x0, z0, x1, z1));
		for (Trecho t : trechos) {
			for (Carro c : Frota.daEstrada(r, t)) {
				if (c.tipo() != TipoDeCarro.AMBULANCIA || !dentro(c, x0, z0, x1, z1) || !dePe(r, t, c)) {
					continue;
				}
				Carro caixa = Veiculos4C2.ambulanciaDeCaixa(r, t, c);
				if (caixa != null) {
					l.add(achado(caixa, t.rua() ? "na_rua" : "na_rodovia"));
				}
			}
		}
	}

	/**
	 * A rede do caminhoneiro: os baús da Frota das rodovias (só os do pedaço de pé; o que o carro-forte arrombado trocou sai antes, no
	 * Veiculos3C.noChunk), pelo Veiculos4C2.comRede.
	 */
	private static void redes(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Trecho t : rodovias(r, x0, z0, x1, z1)) {
			for (Carro c : Frota.daEstrada(r, t)) {
				if (c.tipo() != TipoDeCarro.CAMINHAO_BAU || !dentro(c, x0, z0, x1, z1) || !dePe(r, t, c) || doCarroForte(r, t, c)) {
					continue;
				}
				Carro rd = Veiculos4C2.comRede(c);
				if (rd != null) {
					l.add(achado(rd, "com_rede"));
				}
			}
		}
	}

	/** O caminhão que o carro-forte arrombado da rodovia trocou (o Veiculos3C.noChunk tira ele da lista do chunk). */
	private static boolean doCarroForte(Rodovias r, Trecho t, Carro c) {
		if (!CarrosFortes.daTroca(c)) {
			return false;
		}
		for (CarrosFortes.Cena cena : CarrosFortes.daRodovia(r, t)) {
			if (cena.sai() == c.semente()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A viatura batida atrás do carro-forte arrombado: as cenas das rodovias (CarrosFortes.daRodovia, com a tentativa da RegraDa4C2). ⛑ 10/11/2026
	 * (o Busca4C2Test: a viatura da cena fora da lista do chunk): o Veiculos3C.noChunk põe a viatura na lista ANTES do Veiculos4C.noChunk, que
	 * troca toda POLICIA da lista pela de acessórios (Viaturas4C.trocada); a do mundo é a trocada.
	 */
	private static void viaturas(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Trecho t : rodovias(r, x0, z0, x1, z1)) {
			for (CarrosFortes.Cena cena : CarrosFortes.daRodovia(r, t)) {
				if (cena.viatura() != null) {
					l.add(achado(Viaturas4C.trocada(cena.viatura()), "atras_do_carro_forte"));
				}
			}
		}
	}

	/**
	 * A moto de trânsito (as motos da polícia da calçada, NaCalcada.daParte3, pelo Veiculos4C2.deTransito) e a pilha de patinetes
	 * (Pecas4C2.daRua): as ruas das metrópoles (na vila, nenhuma das duas).
	 */
	private static void naCalcada(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Trecho t : ruas(cidades(r, x0, z0, x1, z1), true, x0, z0, x1, z1)) {
			if (coisa.equals("moto_de_transito")) {
				for (Carro c : NaCalcada.daParte3(r, t)) {
					if (c.tipo() != TipoDeCarro.MOTO_DA_POLICIA || !dentro(c, x0, z0, x1, z1)) {
						continue;
					}
					Carro tr = Veiculos4C2.deTransito(c);
					if (tr != null) {
						l.add(achado(tr, "de_transito"));
					}
				}
			} else {
				for (Carro c : Pecas4C2.daRua(r, t)) {
					if (dentro(c, x0, z0, x1, z1)) {
						l.add(achado(c, "de_" + Pecas4C2.patinetes(c)));
					}
				}
			}
		}
	}

	/**
	 * O carro de treino nos tambores (Veiculos4C2.treinos com o retângulo do quartel, como o Frente4C2Test) e a moto de resgate
	 * (Veiculos4C2.motoDeResgate): os quartéis das cidades e o dos aeroportos (o Estacionar vê os dois pelo plantasPerto).
	 */
	private static void nosQuarteis(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Achado> l) {
		List<Planta> plantas = new ArrayList<>(cidades(r, x0, z0, x1, z1));
		plantas.addAll(r.aeroportos().perto(x0, z0, x1, z1, 0));
		boolean treino = coisa.equals("treino_nos_tambores");
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BOMBEIROS || fora(p, x0, z0, x1, z1)) {
					continue;
				}
				if (treino) {
					for (Veiculos4C2.Treino tr : Veiculos4C2.treinos(r, p.x0(), p.z0(), p.x1(), p.z1())) {
						l.add(achado(tr.depois(), "nos_tambores"));
					}
				} else {
					for (Veiculos4C2.Item it : Veiculos4C2.motoDeResgate(r, planta, p)) {
						l.add(achado(it.carro(), it.cena()));
					}
				}
			}
		}
	}

	/** A bicicleta infantil na praça da vila (Veiculos4C2.naPraca; o lote PRACA da planta da vila). */
	private static void nasPracas(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Planta planta : cidades(r, x0, z0, x1, z1)) {
			if (!(planta instanceof PlantaDaVila)) {
				continue;
			}
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.PRACA || fora(p, x0, z0, x1, z1)) {
					continue;
				}
				for (Veiculos4C2.Item it : Veiculos4C2.naPraca(r, planta, p)) {
					l.add(achado(it.carro(), it.cena()));
				}
			}
		}
	}

	/** O carro batido no hidrante torto: os hidrantes da sinalização de cada cidade (os do Sinalizacao.hidrantesPerto), pelo Veiculos4C2.noHidrante. */
	private static void nosHidrantes(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Planta planta : cidades(r, x0, z0, x1, z1)) {
			for (Sinalizacao.Hidrante h : r.sinalizacao(povoado(planta)).hidrantes()) {
				if (h.estado() != 3 || h.x() < x0 || h.x() > x1 || h.z() < z0 || h.z() > z1) {
					continue;
				}
				Carro c = Veiculos4C2.noHidrante(r, h);
				if (c != null) {
					l.add(achado(c, "no_hidrante"));
				}
			}
		}
	}

	/** A van do socorro do hospital com o armário aberto (Pecas4C2.vanDoSocorro e comArmario: a troca no lugar do Pecas4C2.armarios). */
	private static void nosHospitais(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Planta planta : cidades(r, x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.HOSPITAL || !NaFrente.temCarros(p.tipo()) || fora(p, x0, z0, x1, z1)) {
					continue;
				}
				Carro van = Pecas4C2.vanDoSocorro(r, planta, p);
				Carro aberta = van == null ? null : Pecas4C2.comArmario(van);
				if (aberta != null) {
					l.add(achado(aberta, "armario_aberto"));
				}
			}
		}
	}

	/**
	 * A porta arrancada do xadrez no chão atrás do camburão (Pecas4C2.portaDoXadrez): os camburões das listas do chunk (os bloqueios das cidades,
	 * a frente e o pátio da delegacia, o presídio), os de porta arrancada (Pecas4C2.semPorta). O alvo é o primeiro lugar da peça (o mundo põe o
	 * primeiro que serve no chão de verdade: a porta pode cair num dos outros, a 1 a 3 blocos atrás do mesmo camburão).
	 */
	private static void portas(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		List<Carro> camburoes = new ArrayList<>();
		for (Planta planta : cidades(r, x0, z0, x1, z1)) {
			for (Bloqueios.Bloqueio b : r.bloqueios(povoado(planta)).lista()) {
				camburoes.addAll(Camburoes.doBloqueio(r, b));
			}
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.DELEGACIA || fora(p, x0, z0, x1, z1)) {
					continue;
				}
				if (NaFrente.temCarros(p.tipo())) {
					camburoes.addAll(Camburoes.daFrente(r, p, NaFrente.doPredio(r, p)));
				}
				camburoes.addAll(NoPatioDaDelegacia.doPredio(r, planta, p).veiculos());
			}
		}
		for (PlantaDoPresidio planta : r.presidios().perto(x0, z0, x1, z1, 0)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.PRESIDIO) {
					continue;
				}
				Supplier<Volume> desenho = () -> r.volume(p, planta.explosoes());
				camburoes.addAll(Camburoes.doPresidio(r, planta, p, desenho, NoPresidio.doPredio(planta, p, desenho)));
			}
		}
		for (Carro c : camburoes) {
			if (!Pecas4C2.semPorta(c) || !dentro(c, x0, z0, x1, z1)) {
				continue;
			}
			List<Carro> lugares = Pecas4C2.portaDoXadrez(c).lugares();
			if (!lugares.isEmpty()) {
				Achado a = achado(lugares.get(0), "do_xadrez");
				l.add(new Achado(a.alvo(), a.carro(), null, c));
			}
		}
	}

	/**
	 * O patinete nos patamares do acesso do metrô (Pecas4C2.noAcesso, como o doMetroPerto: a cidade da frota é a metrópole). O alvo é o primeiro
	 * lugar da peça (o do patamar do começo: o mundo põe o primeiro que serve).
	 */
	private static void nosPatamares(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Planta planta : cidades(r, x0, z0, x1, z1)) {
			if (!(planta instanceof PlantaDaMetropole p) || p.metro() == null) {
				continue;
			}
			PlantaDoMetro m = p.metro();
			Frota.Cidade cidade = new Frota.Cidade(p.metropole().semente(), true);
			for (PlantaDoMetro.Acesso a : m.acessos()) {
				if (a.x1() < x0 || a.x0() > x1 || a.z1() < z0 || a.z0() > z1) {
					continue;
				}
				for (Pecas4C2.Patamar pt : Pecas4C2.noAcesso(m, cidade, a)) {
					if (!pt.peca().lugares().isEmpty()) {
						l.add(achado(pt.peca().lugares().get(0), pt.emCima() ? "no_patamar_de_cima" : "no_patamar_de_baixo"));
					}
				}
			}
		}
	}

	/** A picape do saque do cobre no marco que a 3O publica nos distritos (NaIndustria.picapeDoSaque). */
	private static void nasIndustrias(IndustriasDoMundo industrias, int x0, int z0, int x1, int z1, List<Achado> l) {
		if (industrias == null) {
			return;
		}
		for (PlantaDaIndustria p : industrias.perto(x0, z0, x1, z1, 0)) {
			for (PlantaDaIndustria.Marco m : p.marcos()) {
				if (!m.nome().equals("picape_do_saque")) {
					continue;
				}
				Carro c = NaIndustria.picapeDoSaque(m);
				if (c != null) {
					l.add(achado(c, "do_saque"));
				}
			}
		}
	}

	/**
	 * O carrinho de bordo meio enterrado (a seção B, 12/11/2026; CarrinhoEnterrado): os carrinhos dos destroços das quedas que a areia engole
	 * (o sorteio da conta); se o chão dele é de areia, é o mundo que diz (a foto confere). O alvo é a célula do carrinho.
	 */
	private static void carrinhosEnterrados(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (Miudos2C.Miudo[] par : CarrinhoEnterrado.dasQuedasPerto(r, x0, z0, x1, z1)) {
			Miudos2C.Miudo e = par[1];
			String cena = e.forma() == 0 ? "de_pe" : e.forma() == 1 ? "inclinado" : "tombado";
			l.add(new Achado(new Veiculos4C.Alvo(e.x() + 0.5, e.y(), e.z() + 0.5, 0, String.format(Locale.ROOT, "carrinho_de_bordo_enterrado (%s) em (%d, %d, %d)",
					cena, e.x(), e.y(), e.z())), null, e, null));
		}
	}

	/** O caminhão de lixo na rampa do aterro (Veiculos4C2.naRampa: o que entra). */
	private static void nosAterros(Rodovias r, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (PlantaDoAterroSanitario p : AterrosSanitariosDoMundo.de(r).perto(x0, z0, x1, z1, 0)) {
			Veiculos4C2.Rampa rp = Veiculos4C2.naRampa(p);
			if (rp != null) {
				l.add(achado(rp.entra(), "na_rampa"));
			}
		}
	}

	/**
	 * A carreta de contêiner tombada e a mesa dobrável da cena largada do atendimento de solo (AtendimentoDeSolo.extrasDa4C2): a mesa; sem ela
	 * (a coluna dela não estava livre), a cadeira da mesma cena.
	 */
	private static void nosAeroportos(Rodovias r, String coisa, int x0, int z0, int x1, int z1, List<Achado> l) {
		for (PlantaDoAeroporto p : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
			AtendimentoDeSolo.Patio pt = AtendimentoDeSolo.extrasDa4C2(p, r);
			if (coisa.equals("carreta_tombada")) {
				for (NoAeroporto.NoPatio v : pt.veiculos()) {
					if (v.carro().tipo() == TipoDeCarro.CARRETA_DE_CONTEINER) {
						l.add(achado(v.carro(), "tombada"));
					}
				}
				continue;
			}
			Miudos2C.Miudo mesa = null;
			for (Miudos2C.Miudo m : pt.miudos()) {
				if (m.coisa() == Miudos2C.Coisa.MESA_DOBRAVEL || mesa == null && m.coisa() == Miudos2C.Coisa.CADEIRA_DE_PLASTICO) {
					mesa = m;
				}
			}
			if (mesa != null) {
				boolean deMesa = mesa.coisa() == Miudos2C.Coisa.MESA_DOBRAVEL;
				String cena = deMesa ? (mesa.forma() == 2 ? "tombada" : "de_pe") : (mesa.forma() == 1 ? "tombada" : "de_pe");
				l.add(new Achado(new Veiculos4C.Alvo(mesa.x() + 0.5, mesa.y(), mesa.z() + 0.5, 0, String.format(Locale.ROOT, "%s (%s) em (%d, %d, %d)",
						deMesa ? "mesa_dobravel" : "cadeira_de_plastico", cena, mesa.x(), mesa.y(), mesa.z())), null, mesa, null));
			}
		}
	}
}
