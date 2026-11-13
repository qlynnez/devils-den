package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A 2ª PARTE DA FRENTE 4C (a decoração parte 3, a onda 4, 10/11/2026; a RegraDa4C2): os cortes das frentes de antes que o dono mandou para a onda
 * 4, no lugar único do chunk (o Estacionar, depois da 4C da 1ª parte), cada um num sorteio à parte (os de antes não mudam; a prova é o
 * Frente4C2Test). Proposta do agente, os números da ficha de cada um:
 * <ul>
 * <li>A AMBULÂNCIA DE CAIXA NA RUA (o corte da 2C; a ficha SA 40: "30% das ambulâncias da Mistura"): a troca no lugar da van da Frota da rua e da
 * rodovia pela de caixa, pela semente dela (CAIXA_NA_RUA), só se a de caixa (mais comprida) cabe ali, sem encostar em ninguém do trecho nem no
 * mobiliário (as reservas).</li>
 * <li>OS TAMBORES DEBAIXO DO CARRO DE TREINO (o corte da 2C; a lista: "o de treino sobre os pneus ou os tambores"): em TREINO_NOS_TAMBORES dos
 * carros de treino do quartel (o NoQuartel da 2C), as 4 pilhas de 2 pneus saem e entram 4 tambores das Ruínas (o bloco TAMBOR, de 15 px), e o
 * carro sobe para cima deles.</li>
 * <li>A BICICLETA INFANTIL NA PRAÇA DA VILA (o corte da 4C da 1ª parte; a RU 16: "20% das praças"): no lote PRACA da vila, num chão livre do
 * desenho (o Vagas.cabe, com o coreto e os bancos), longe das motos do mototáxi.</li>
 * <li>O CARRO NO HIDRANTE TORTO (o corte da 1C; o plano-onda1 §3: "1 de cada 4 hidrantes tortos", o sal 0xCA77_0053): a conta do carro batido no
 * poste (o NoPoste, com o poste de mentira no lugar do hidrante e o sal dele): a frente amassada na forma do poste, de 45 a 70 graus da rua; em
 * NO_HIDRANTE dos tortos (os 25% da ficha davam 0,71 por 10 km de rua, acima do teto da cena).</li>
 * <li>A MOTO DE TRÂNSITO E A DE RESGATE (o corte da 1C): TRANSITO das motos da polícia da calçada na pintura de trânsito (o branco e o limão, no
 * lugar); e, em RESGATE_NO_QUARTEL dos quartéis, a moto de resgate na calçada da frente (a cor dos bombeiros com o branco, socorro_chama, socorro_cruz, os alforjes).</li>
 * <li>A REDE DO CAMINHONEIRO (o corte da 3D): REDE dos baús sozinhos e de rodas da rodovia com a rede_de_dormir armada debaixo.</li>
 * <li>O CAMINHÃO DE LIXO NA RAMPA DO ATERRO (o corte da 1C e da 3C): em NA_RAMPA dos aterros, o caminhão da plataforma (a mesma semente) vai à
 * rampa, assentado nas rodas pelo chão dela (o corpo inteiro inclinado); muda de lugar em vez de somar (a catraca do medidor).</li>
 * </ul>
 * As peças (a porta do xadrez, a pilha de patinetes, o patinete no patamar, o armário da van) estão no Pecas4C2; a carreta, a mesa e a cadeira do
 * atendimento de solo no AtendimentoDeSolo.extrasDa4C2; a picape do saque no NaIndustria; a viatura atrás do arrombado no CarrosFortes.
 */
public final class Veiculos4C2 {
	/** O sal do carro no hidrante (a reserva do plano-onda1 §3, a 1C). */
	public static final long SAL_DO_HIDRANTE = 0xCA77_0053L;
	public static final long SAL_DA_CAIXA = 0xCA77_008AL;
	public static final long SAL_DO_TREINO = 0xCA77_008BL;
	public static final long SAL_DA_PRACA = 0xCA77_008CL;
	static final double CAIXA_NA_RUA = 0.30;
	static final double TREINO_NOS_TAMBORES = 0.45;
	static final double NA_PRACA = 0.20;
	static final double NO_HIDRANTE = 0.15;
	public static final long SAL_DA_MOTO = 0xCA77_008DL;
	/** A pintura de trânsito (a ficha EM 1: "25% das motos da calçada"): a branca, as tampas e os alforjes no amarelo-limão. */
	static final double TRANSITO = 0.25;
	/** A moto de resgate na frente do quartel (a ficha EM 1: "só na frente do quartel, 20%"). */
	static final double RESGATE_NO_QUARTEL = 0.20;
	static final int BRANCO = 0xE6E6E2;
	static final int LIMAO = 0xC8D43A;
	static final int BRANCO_DO_RESGATE = 0xD8D6CE;
	public static final long SAL_DA_REDE = 0xCA77_008FL;
	/** A rede do caminhoneiro (o corte da 3D): no caminhão baú sozinho, de rodas, da Frota da rodovia (proposta do agente). */
	static final double REDE = 0.06;
	public static final long SAL_DA_RAMPA = 0xCA77_005BL;
	/** O caminhão do aterro na rampa (o corte da 3C/1C): em NA_RAMPA dos aterros, o da plataforma vai para o meio da rampa (o número é o mesmo). */
	static final double NA_RAMPA = 0.5;
	/** O tambor das Ruínas (o bloco de 11 x 15 x 11 px): o carro de treino em cima dele, sem as rodas. */
	static final double ALTURA_DO_TAMBOR = 15 / 16.0;

	/** Um veículo da 2ª parte e a cena dele (para as provas e a câmera). */
	public record Item(Carro carro, String cena) {
	}

	private static final Map<Long, Optional<Carro>> DOS_HIDRANTES = new ConcurrentHashMap<>();
	private static final Map<Long, List<Item>> DAS_PRACAS = new ConcurrentHashMap<>();
	private static final Map<Long, List<Item>> DOS_QUARTEIS = new ConcurrentHashMap<>();
	private static final Map<Long, Optional<Rampa>> DAS_RAMPAS = new ConcurrentHashMap<>();

	private Veiculos4C2() {
	}

	static void esquecer() {
		DOS_HIDRANTES.clear();
		DAS_PRACAS.clear();
		DOS_QUARTEIS.clear();
		DAS_RAMPAS.clear();
		OficinaDaMina4C2.esquecer();
		Pecas4C2.esquecer();
		Compartilhados4C2.esquecer();
		Articulados.esquecer();
		PatinetesEncostados.esquecer();
		// a seção I (13/11/2026): o helicóptero do heliponto e os veículos da garagem
		Helipontos4C2.esquecer();
		Garagens4C2.esquecer();
		// a seção J (13/11/2026): as carcaças e a carroça sem roda do lixão da vila
		LixaoDaVila4C2.esquecer();
		// a seção H (13/11/2026): o carro em cima da fita de pregos e o auto de linha do metrô
		CarroNaFita.esquecer();
		AutoDeLinhaDoMetro.esquecer();
	}

	/**
	 * Os veículos da 2ª parte do chunk de (x0, z0): troca no lugar os de antes (a ambulância da rua, o carro de treino com as pilhas de pneus),
	 * soma os novos em 'carros' e os miúdos (os tambores; só os do chunk).
	 */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros, Map<Carro, Mecanismo> poses, List<Miudos2C.Miudo> miudos) {
		int a = TipoDeCarro.ALCANCE_DA_RUA + 2;
		// a ambulância de caixa na rua: as vans da Frota dos trechos perto, pela semente
		Map<Long, Trecho> daFrota = new HashMap<>();
		Set<Long> bausDaRodovia = new HashSet<>();
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
			if (t.ferrovia()) {
				continue;
			}
			for (Carro c : Frota.daEstrada(rodovias, t)) {
				if (c.tipo() == TipoDeCarro.AMBULANCIA) {
					daFrota.put(c.semente(), t);
				} else if (c.tipo() == TipoDeCarro.CAMINHAO_BAU && !t.rua()) {
					bausDaRodovia.add(c.semente());
				}
			}
		}
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() == TipoDeCarro.CAMINHAO_BAU && bausDaRodovia.contains(c.semente())) {
				Carro r = comRede(c);
				if (r != null) {
					carros.set(i, r);
				}
				continue;
			}
			if (c.tipo() != TipoDeCarro.AMBULANCIA) {
				continue;
			}
			Trecho t = daFrota.get(c.semente());
			if (t == null) {
				continue;
			}
			Carro caixa = ambulanciaDeCaixa(rodovias, t, c);
			if (caixa != null) {
				carros.set(i, caixa);
			}
		}
		// os tambores debaixo do carro de treino (as pilhas de pneus saem, os tambores entram, o carro sobe)
		List<Miudos2C.Miudo> tambores = new ArrayList<>();
		for (Treino tr : treinos(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			int k = carros.indexOf(tr.antes());
			if (k >= 0) {
				carros.set(k, tr.depois());
			}
			carros.removeAll(tr.pilhas());
			tambores.addAll(tr.tambores());
		}
		for (Miudos2C.Miudo m : tambores) {
			if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
				miudos.add(m);
			}
		}
		// a pintura de trânsito nas motos da polícia da calçada (as da 1C, NaCalcada.daParte3), pela semente
		Set<Long> daCalcada = new HashSet<>();
		for (Trecho t : rodovias.trechosPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
			if (t.rua()) {
				for (Carro c : NaCalcada.daParte3(rodovias, t)) {
					if (c.tipo() == TipoDeCarro.MOTO_DA_POLICIA) {
						daCalcada.add(c.semente());
					}
				}
			}
		}
		for (int i = 0; i < carros.size(); i++) {
			Carro c = carros.get(i);
			if (c.tipo() == TipoDeCarro.MOTO_DA_POLICIA && daCalcada.contains(c.semente())) {
				Carro tr = deTransito(c);
				if (tr != null) {
					carros.set(i, tr);
				}
			}
		}
		// a moto de resgate na frente do quartel
		for (Item it : quarteisPerto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
		}
		// o caminhão do aterro na rampa (sai o da plataforma, entra o da rampa: o mesmo número)
		for (Rampa rp : rampasPerto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.remove(rp.sai());
			if (!carros.contains(rp.entra())) {
				carros.add(rp.entra());
			}
		}
		// a bicicleta infantil na praça da vila e o carro no hidrante torto
		for (Item it : pracasPerto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
		}
		for (Item it : hidrantesPerto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			carros.add(it.carro());
		}
	}

	// ============================================================================================== a ambulância de caixa na rua
	/** A de caixa no lugar da van 'amb' da Frota do trecho 't' (a mesma pose, a pintura da de caixa), ou null (o sorteio, ou não cabe). */
	static Carro ambulanciaDeCaixa(Rodovias rodovias, Trecho t, Carro amb) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(amb.semente() ^ SAL_DA_CAIXA));
		if (q.nextDouble() >= CAIXA_NA_RUA || !amb.deRodas() || amb.fila() > 0) {
			return null;
		}
		TipoDeCarro tc = TipoDeCarro.AMBULANCIA_DE_CAIXA;
		Frota.Cidade cidade = Frota.cidade(rodovias, t);
		Pinturas.Pintura p = Pinturas.ambulanciaDeCaixa(cidade != null ? cidade.semente() : t.semente(), false, q);
		boolean abertas = amb.portaAberta() == 2 || q.nextDouble() < 0.2;
		int ex = abertas ? tc.bit("folhas_abertas") : tc.bit("folhas_fechadas");
		ex |= q.nextDouble() < 0.2 ? tc.bit("porta_lateral_aberta") : tc.bit("porta_lateral_fechada");
		int armarios = q.nextDouble() < 0.5 ? 0 : 1 + q.nextInt(3);
		for (int k = 1; k <= armarios; k++) {
			ex |= tc.bit("armario_" + k);
		}
		ex |= q.nextDouble() < 0.8 ? tc.bit("giroflex") : 0;
		ex |= q.nextDouble() < 0.6 ? tc.bit("maca") : 0;
		Carro caixa = new Carro(tc, amb.x(), amb.z(), amb.chao(), amb.rumo(), amb.inclinacao(), amb.rolagem(), amb.apoio(), p.cor(), p.cor2(),
				amb.ferrugem(), amb.vidro(), amb.rodas(), -1, -1, tc.filtrar(amb.amassado()), ex, 0, amb.semente());
		caixa = Frota.assentarNaPista(caixa, t, rodovias.greide(), rodovias.desgaste());
		if (caixa == null || !caixa.deRodas() || !Pegada.temMeio(caixa)) {
			return null;
		}
		// sem encostar em ninguém do trecho (menos ela mesma) nem nas reservas do mobiliário
		List<Carro> outros = new ArrayList<>();
		for (Carro o : Frota.daEstrada(rodovias, t)) {
			if (o.semente() != amb.semente()) {
				outros.add(o);
			}
		}
		if (t.rua()) {
			outros.addAll(NaCalcada.daParte3(rodovias, t));
		}
		Sinalizacao s = rodovias.sinalizacaoDe(t);
		List<double[]> res = new ArrayList<>(s != null ? s.reservas(t) : List.of());
		res.addAll(rodovias.reservasDosBloqueios(t));
		if (Frota.encosta(caixa, t, res) || NaFrente.encostaEmAlgum(caixa, outros)) {
			return null;
		}
		return caixa;
	}

	// ============================================================================================== o caminhão de lixo na rampa do aterro
	/** O caminhão que sai (o da plataforma) e o que entra (o mesmo, no meio da rampa, o corpo inteiro inclinado). */
	record Rampa(Carro sai, Carro entra) {
	}

	/** As rampas dos aterros perto (o aterro que encosta no retângulo alargado). */
	static List<Rampa> rampasPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Rampa> l = new ArrayList<>();
		int a = NaColeta.ALCANCE;
		for (com.devilsden.ruinas.residuos.PlantaDoAterroSanitario p : com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(rodovias).perto(x0 - a,
				z0 - a, x1 + a, z1 + a, 0)) {
			if (DAS_RAMPAS.size() > 1024) {
				DAS_RAMPAS.clear();
			}
			DAS_RAMPAS.computeIfAbsent(p.cidade().semente(), k -> Optional.ofNullable(naRampa(p))).ifPresent(l::add);
		}
		return l;
	}

	/**
	 * O caminhão do aterro 'p' na RAMPA (NA_RAMPA dos aterros; a lista: "o corpo inteiro inclinado"): o da plataforma (a mesma pintura e a mesma
	 * semente), de tampa fechada, no lugar da rampa que o aterro publica (o meio dela, o rumo ao longo), assentado nas rodas pelo chão da rampa
	 * (os degraus de 1 bloco: a suspensão da Frota dá a inclinação). Null se não sorteou, não tem rampa ou não assenta.
	 */
	static Rampa naRampa(com.devilsden.ruinas.residuos.PlantaDoAterroSanitario p) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.cidade().semente() ^ SAL_DA_RAMPA));
		if (q.nextDouble() >= NA_RAMPA) {
			return null;
		}
		com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.LugarDoCaminhao rampa = null;
		com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.LugarDoCaminhao plataforma = null;
		for (com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.LugarDoCaminhao l : p.lugaresDoCaminhao()) {
			if (l.cena() == com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.Cena.RAMPA) {
				rampa = l;
			} else if (l.cena() == com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.Cena.PLATAFORMA) {
				plataforma = l;
			}
		}
		if (rampa == null || plataforma == null) {
			return null;
		}
		Carro sai = null;
		for (Carro c : NoAterroSanitario.daPlanta(p)) {
			if (Math.abs(c.x() - plataforma.x()) < 1e-6 && Math.abs(c.z() - plataforma.z()) < 1e-6) {
				sai = c;
			}
		}
		if (sai == null) {
			return null;
		}
		TipoDeCarro t = sai.tipo();
		int extras = NaColeta.acessorios(t, new SplittableRandom(Povoados.mistura(sai.semente() ^ SAL_DA_RAMPA)), false);
		Carro c = new Carro(t, rampa.x(), rampa.z(), rampa.y(), rampa.rumo(), 0, 0, Postura.Apoio.CHAO, sai.cor(), sai.cor2(), sai.ferrugem(), sai.vidro(),
				0, -1, -1, 0, extras, 0, sai.semente());
		int natural = rampa.y() - 1;
		Carro assentado = Frota.apoiarNasRodas(c, (x, z) -> p.alvo((int) Math.floor(x), (int) Math.floor(z), natural) + 1.0,
				(bx, bz) -> p.alvo(bx, bz, natural) + 1.0);
		if (assentado == null || !assentado.deRodas() || !Pegada.temMeio(assentado)) {
			return null;
		}
		return new Rampa(sai, assentado);
	}

	// ============================================================================================== a rede do caminhoneiro
	/** O baú sozinho e de rodas da rodovia com a rede armada debaixo (REDE deles, pela semente), ou null. */
	static Carro comRede(Carro c) {
		if (c.fila() > 0 || !c.deRodas()) {
			return null;
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DA_REDE));
		if (q.nextDouble() >= REDE) {
			return null;
		}
		return c.comPintura(c.cor(), c.cor2(), c.extras() | TipoDeCarro.CAMINHAO_BAU.bit("rede_de_dormir"));
	}

	// ============================================================================================== os tambores do carro de treino
	/** O carro de treino de antes, o de agora (em cima dos tambores), as pilhas de pneus que saem e os tambores (miúdos) que entram. */
	record Treino(Carro antes, Carro depois, List<Carro> pilhas, List<Miudos2C.Miudo> tambores) {
	}

	/** Os carros de treino dos quartéis perto que vão para os tambores (o sorteio pela semente do carro). */
	static List<Treino> treinos(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Treino> l = new ArrayList<>();
		List<Carro> doQuartel = NoQuartel.perto(rodovias, x0, z0, x1, z1).veiculos();
		for (Carro c : doQuartel) {
			if (c.tipo() != TipoDeCarro.HATCH_SEM_TETO && c.tipo() != TipoDeCarro.SEDA_SEM_TETO || c.rodas() != 2) {
				continue;
			}
			// as 4 pilhas dele: as sementes do NoQuartel.treino (a do carro com o eixo e o lado)
			Set<Long> sementes = new HashSet<>();
			for (int eixo : new int[] {c.tipo().eixoFrente, c.tipo().eixoTras}) {
				for (int lado : new int[] {-1, 1}) {
					sementes.add(c.semente() ^ (eixo * 31L + lado));
				}
			}
			List<Carro> pilhas = new ArrayList<>();
			for (Carro o : doQuartel) {
				if (o.tipo() == TipoDeCarro.PECA_PNEUS_EMPILHADOS && sementes.contains(o.semente())) {
					pilhas.add(o);
				}
			}
			if (pilhas.size() != 4) {
				continue;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DO_TREINO));
			if (q.nextDouble() >= TREINO_NOS_TAMBORES) {
				continue;
			}
			// o carro sobe da pilha de pneus (meio bloco) para o tambor (15 px): o chão das pilhas é o piso de cima do pátio
			double piso = pilhas.get(0).chao();
			Carro depois = c.comChao(piso + ALTURA_DO_TAMBOR);
			List<Miudos2C.Miudo> tambores = new ArrayList<>();
			Set<Long> celulas = new HashSet<>();
			for (Carro ph : pilhas) {
				int bx = (int) Math.floor(ph.x());
				int bz = (int) Math.floor(ph.z());
				if (celulas.add(((long) bx << 32) ^ (bz & 0xFFFFFFFFL))) {
					tambores.add(new Miudos2C.Miudo(bx, (int) Math.floor(piso + 1e-6), bz, Miudos2C.Coisa.TAMBOR, 0, 0, 0));
				}
			}
			l.add(new Treino(c, depois, pilhas, List.copyOf(tambores)));
		}
		return l;
	}

	// ============================================================================================== as pinturas da moto da polícia
	/** A moto da calçada na pintura de trânsito (TRANSITO delas, pela semente): a branca, as tampas e os alforjes no limão; ou null. */
	static Carro deTransito(Carro c) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_DA_MOTO));
		if (q.nextDouble() >= TRANSITO) {
			return null;
		}
		return c.comPintura(Veiculos3C.tom(BRANCO, q), LIMAO, c.extras());
	}

	/** As motos de resgate dos quartéis perto (o quartel que encosta no retângulo alargado). */
	static List<Item> quarteisPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA + 14;
		for (Planta planta : rodovias.plantasPerto(x0 - a, z0 - a, x1 + a, z1 + a)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.BOMBEIROS || p.x1() < x0 - a || p.x0() > x1 + a || p.z1() < z0 - a || p.z0() > z1 + a) {
					continue;
				}
				if (DOS_QUARTEIS.size() > 2048) {
					DOS_QUARTEIS.clear();
				}
				l.addAll(DOS_QUARTEIS.computeIfAbsent(p.semente(), k -> motoDeResgate(rodovias, planta, p)));
			}
		}
		return l;
	}

	/**
	 * A moto de resgate na calçada da fachada do quartel (RESGATE_NO_QUARTEL deles; a conta da moto da delegacia, MotosDaPolicia.naCalcada):
	 * a vermelha dos bombeiros, as tampas e os alforjes brancos com a cruz, a chama no tanque. Nada se não cabe (a frota da 4C na frente dele, as
	 * motos e os patinetes da calçada contam).
	 */
	static List<Item> motoDeResgate(Rodovias rodovias, Planta planta, Predio p) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_MOTO));
		if (r.nextDouble() >= RESGATE_NO_QUARTEL) {
			return List.of();
		}
		double desvio = (3 + r.nextDouble() * 5) * (r.nextBoolean() ? 1 : -1);
		int[] m = NaFrente.fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12)) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (!t.rua() || q == null || Math.abs(q.lado()) > 12) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return List.of();
		}
		List<Carro> outros = new ArrayList<>(NaFrente.doPredio(rodovias, p));
		outros.addAll(NaCalcada.daParte3(rodovias, rua));
		for (Bombeiros4C.Item it : Bombeiros4C.doQuartel(rodovias, planta, p)) {
			outros.add(it.carro());
		}
		Frota.Cidade cidade = Frota.cidade(rodovias, rua);
		TipoDeCarro t = TipoDeCarro.MOTO_DA_POLICIA;
		for (int k : new int[] {1, -1}) {
			SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_MOTO ^ k));
			List<Carro> l = MotosDaPolicia.naCalcada(rodovias, rua, pos.estacao() + k * desvio, pos.lado() >= 0 ? 1 : -1, false, q, outros);
			if (l.isEmpty()) {
				continue;
			}
			List<Item> itens = new ArrayList<>();
			for (Carro c : l) {
				Pinturas.Pintura pb = Pinturas.bombeiros(cidade != null ? cidade.semente() : p.semente(), q);
				int e = c.extras() | t.bit("alforje_e") | t.bit("alforje_d") | t.bit("socorro_chama") | t.bit("socorro_cruz");
				itens.add(new Item(c.comPintura(pb.cor(), BRANCO_DO_RESGATE, e), "moto_de_resgate"));
			}
			return List.copyOf(itens);
		}
		return List.of();
	}

	// ============================================================================================== a bicicleta infantil na praça
	/** As bicicletas das praças das vilas perto (o lote PRACA que encosta no retângulo alargado). */
	static List<Item> pracasPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		for (Planta planta : rodovias.plantasPerto(x0 - 2, z0 - 2, x1 + 2, z1 + 2)) {
			if (!(planta instanceof PlantaDaVila)) {
				continue;
			}
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.PRACA || p.x1() < x0 - 2 || p.x0() > x1 + 2 || p.z1() < z0 - 2 || p.z0() > z1 + 2) {
					continue;
				}
				if (DAS_PRACAS.size() > 2048) {
					DAS_PRACAS.clear();
				}
				l.addAll(DAS_PRACAS.computeIfAbsent(p.semente(), k -> naPraca(rodovias, planta, p)));
			}
		}
		return l;
	}

	/** A bicicleta da praça 'p' (NA_PRACA das praças): num chão livre do desenho, longe das motos do mototáxi; nada se não cabe. */
	static List<Item> naPraca(Rodovias rodovias, Planta planta, Predio p) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_PRACA));
		if (q.nextDouble() >= NA_PRACA) {
			return List.of();
		}
		Volume v = rodovias.volume(p, planta.explosoes());
		Object[] molde = Calcada4C.bicicleta(q);
		Carro m0 = (Carro) molde[0];
		List<Carro> motos = Taxis.dosPontosPerto(rodovias, p.x0() - 4, p.z0() - 4, p.x1() + 4, p.z1() + 4);
		for (int tenta = 0; tenta < 24; tenta++) {
			double x = p.x0() + 2 + q.nextDouble() * (p.x1() - p.x0() - 3);
			double z = p.z0() + 2 + q.nextDouble() * (p.z1() - p.z0() - 3);
			float rumo = (float) (q.nextDouble() * 360);
			Carro c = new Carro(m0.tipo(), x, z, p.piso() + 1, rumo, 0, m0.rolagem(), Postura.Apoio.CHAO, m0.cor(), -1, m0.ferrugem(), 0, 0, -1, -1, 0,
					m0.extras(), 0, Povoados.mistura(p.semente() ^ SAL_DA_PRACA ^ tenta));
			if (Pegada.temMeio(c) && Vagas.cabe(c, p, v, List.of()) && !NaFrente.encostaEmAlgum(c, motos)) {
				return List.of(new Item(c, (String) molde[1]));
			}
		}
		return List.of();
	}

	// ============================================================================================== o carro no hidrante torto
	/** Os carros dos hidrantes tortos perto (o hidrante no retângulo alargado do alcance do carro). */
	static List<Item> hidrantesPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Item> l = new ArrayList<>();
		int a = 8;
		for (Sinalizacao.Hidrante h : Sinalizacao.hidrantesPerto(rodovias, x0 - a, z0 - a, x1 + a, z1 + a)) {
			if (h.estado() != 3) {
				continue;
			}
			long k = ((long) h.x() << 32) ^ (h.z() & 0xFFFFFFFFL);
			if (DOS_HIDRANTES.size() > 8192) {
				DOS_HIDRANTES.clear();
			}
			Optional<Carro> c = DOS_HIDRANTES.computeIfAbsent(k, kk -> Optional.ofNullable(noHidrante(rodovias, h)));
			c.ifPresent(carro -> l.add(new Item(carro, "no_hidrante")));
		}
		return l;
	}

	/** O carro batido no hidrante 'h' (NO_HIDRANTE dos tortos), ou null: o sorteio, sem rua, ou não cabe. */
	static Carro noHidrante(Rodovias rodovias, Sinalizacao.Hidrante h) {
		// ⛑ 13/11/2026 (o QuedasNaMetropoleTest do build inteiro: 8 batidos num poste que a queda deixa sem nascer; com só a extensão da queda,
		// ainda 1 na beira dela): nada no hidrante da metrópole com a queda de avião (1 em 20: a queda mexe no mobiliário dela, e o batido
		// precisa do que bateu de pé)
		for (com.devilsden.ruinas.cidade.Planta pl : Veiculos4C.plantasDasCidades(rodovias, h.x(), h.z(), h.x(), h.z())) {
			if (pl instanceof com.devilsden.ruinas.cidade.PlantaDaMetropole m && m.queda() != null) {
				return null;
			}
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(SAL_DO_HIDRANTE ^ (((long) h.x() << 32) ^ (h.z() & 0xFFFFFFFFL))));
		if (q.nextDouble() >= NO_HIDRANTE) {
			return null;
		}
		// a rua do hidrante: a de menor |lado| que tem o hidrante na calçada dela
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : rodovias.trechosPerto(h.x() - 12, h.z() - 12, h.x() + 12, h.z() + 12)) {
			if (!t.rua()) {
				continue;
			}
			Povoados.Posicao p = Povoados.posicao(t, h.x() + 0.5, h.z() + 0.5);
			if (p == null || p.estacao() < 0 || p.estacao() > t.comprimento() || Math.abs(p.lado()) > 12) {
				continue;
			}
			if (pos == null || Math.abs(p.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = p;
			}
		}
		if (rua == null) {
			return null;
		}
		int lado = pos.lado() >= 0 ? 1 : -1;
		PostesDeLuz.Poste poste = new PostesDeLuz.Poste(Povoados.mistura(SAL_DO_HIDRANTE ^ h.x() * 31L ^ h.z()), pos.estacao(), lado, h.x(), h.z(),
				pos.dirX(), pos.dirZ(), PostesDeLuz.Estado.BATIDO, 0, false, PostesDeLuz.Feitio.MADEIRA);
		// as reservas do mobiliário, menos a do próprio hidrante (o carro encosta nele)
		Sinalizacao s = rodovias.sinalizacaoDe(rua);
		List<double[]> res = new ArrayList<>();
		for (double[] r : s != null ? s.reservas(rua) : List.<double[]>of()) {
			if (pos.estacao() >= r[0] - 1 && pos.estacao() <= r[1] + 1 && pos.lado() >= r[2] - 1 && pos.lado() <= r[3] + 1) {
				continue;
			}
			res.add(r);
		}
		res.addAll(rodovias.reservasDosBloqueios(rua));
		Carro c = NoPoste.noPoste(rua, rodovias.greide(), rodovias.desgaste(), Frota.cidade(rodovias, rua), res, poste, SAL_DO_HIDRANTE);
		if (c == null) {
			return null;
		}
		List<Carro> outros = new ArrayList<>(Frota.daEstrada(rodovias, rua));
		outros.addAll(NaCalcada.daParte3(rodovias, rua));
		for (Calcada4C.Item it : Calcada4C.daRua(rodovias, rua)) {
			outros.add(it.carro());
		}
		return NaFrente.encostaEmAlgum(c, outros) ? null : c;
	}
}
