package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A SAÚDE DA FRENTE 4S (a decoração parte 3, a onda 4, 12/11/2026; a lista §3.4; as fichas SA 1, 2, 5, 9, 10, 11, 12, 16, 17, 20, 21, 22, 25,
 * 27, 28, 29, 30, 31, 34 e 35). Tudo é proposta do agente; a palavra final é a foto no jogo.
 * <ul>
 * <li>OS SETORES QUE A 2S DEIXOU PARA A ONDA 4 (os cortes da 2S; o setoresDe): com os setores da 2S feitos, no térreo, a sala que sobrou como
 * enfermaria mais perto da recepção (depois da triagem) vira o RAIO_X; as mais do fundo, o NECROTERIO e a LAVANDERIA_HOSPITALAR (esta, sem
 * sobra no térreo, a do fundo do último andar). Sem sobra, o RAIO_X toma o último consultório do térreo (de 3 ou mais). Cada sala promovida é
 * refeita com a receita dela e o sorteio da 4S (as outras não andam): o aparelho de raio-x, as lavadoras e a câmara fria definem o lugar.</li>
 * <li>OS ITENS NOVOS (o pós-passe da 4S, com o sorteio próprio de cada cômodo; os de antes não andam): a cadeira de pressão, a geladeira de
 * vacinas e o expositor na farmácia (e o expositor na conveniência); o corrimão, o porta-prontuários, o carro de medicação e a fila de
 * cadeiras de rodas dobradas no corredor e na recepção; o leito de UTI (a cama erguida, as bombas, o desfibrilador: as variantes dos de hoje,
 * trocados no lugar), o respirador e o lavabo na UTI; o carrinho de curativo, a cadeira de coleta e a balança na triagem e no consultório;
 * o carro de anestesia, o lavabo e o carrinho de instrumental no centro cirúrgico; o negatoscópio no consultório e no raio-x; a lixeira de
 * pedal em todo cômodo da saúde.</li>
 * </ul>
 * Tudo só com a RegraDa4S ativa.
 */
public final class Saude4S {
	/** O sal da 4S na saúde (o sorteio próprio de cada cômodo e os dados do hospital; único na decoração: o grep dos SAL). */
	static final long SAL = 0x5A4D_DEC0_4500_4501L;
	/** As chaves dos sorteios num cômodo (a receita do setor; o pós-passe). */
	static final long CHAVE_DA_RECEITA = 0x4501L;
	static final long CHAVE_DO_POS_PASSE = 0x4502L;

	/** Os setores da 4S (os ambientes que a regra promove). */
	public static final Set<Ambiente> SETORES = EnumSet.of(Ambiente.RAIO_X, Ambiente.LAVANDERIA_HOSPITALAR, Ambiente.NECROTERIO);

	/** Os cômodos da saúde (a lixeira de pedal: "todos os lugares de saúde"). */
	static final Set<Ambiente> DA_SAUDE = EnumSet.of(Ambiente.FARMACIA, Ambiente.RECEPCAO, Ambiente.ENFERMARIA, Ambiente.CORREDOR_DO_HOSPITAL,
			Ambiente.TRIAGEM, Ambiente.CONSULTORIO, Ambiente.LABORATORIO, Ambiente.FARMACIA_INTERNA, Ambiente.CENTRO_CIRURGICO, Ambiente.UTI,
			Ambiente.RAIO_X, Ambiente.LAVANDERIA_HOSPITALAR, Ambiente.NECROTERIO, Ambiente.ESPERA_DO_POSTO, Ambiente.SALA_DE_VACINA,
			Ambiente.SALA_DE_CURATIVO, Ambiente.ODONTOLOGIA, Ambiente.FARMACIA_BASICA);
	/** As salas do POSTO DE SAÚDE que a 4R desenha vazias e a 4S mobília (o consultório do posto é o CONSULTORIO da 2S, com a receita dela). */
	static final Set<Ambiente> DO_POSTO = EnumSet.of(Ambiente.ESPERA_DO_POSTO, Ambiente.SALA_DE_VACINA, Ambiente.SALA_DE_CURATIVO,
			Ambiente.ODONTOLOGIA, Ambiente.FARMACIA_BASICA);

	/**
	 * Os ambientes de cada móvel da 4S na saúde (a complementaridade: o Frente4STest reprova o móvel fora da lista dele; o
	 * Interiores.ONDE_DA_PARTE_3 junta). Os de hoje com a variante nova contam só nos lugares da 4S (a cadeira de rodas dobrada, a cama de UTI,
	 * o soro com as bombas, o carrinho com o desfibrilador: a lista deles é a da variante).
	 */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.CADEIRA_DE_PRESSAO, EnumSet.of(Ambiente.FARMACIA)),
			Map.entry(Mobilia.GELADEIRA_DE_VACINAS, EnumSet.of(Ambiente.FARMACIA, Ambiente.FARMACIA_INTERNA, Ambiente.LABORATORIO,
					Ambiente.SALA_DE_VACINA, Ambiente.FARMACIA_BASICA)),
			Map.entry(Mobilia.EXPOSITOR_GIRATORIO, EnumSet.of(Ambiente.FARMACIA, Ambiente.VENDINHA)),
			Map.entry(Mobilia.CORRIMAO_DE_PAREDE, EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL)),
			Map.entry(Mobilia.PORTA_PRONTUARIOS, EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.RECEPCAO, Ambiente.UTI, Ambiente.ESPERA_DO_POSTO)),
			Map.entry(Mobilia.CARRO_DE_MEDICACAO, EnumSet.of(Ambiente.CORREDOR_DO_HOSPITAL, Ambiente.FARMACIA_INTERNA, Ambiente.UTI)),
			Map.entry(Mobilia.RESPIRADOR, EnumSet.of(Ambiente.UTI, Ambiente.TRIAGEM)),
			Map.entry(Mobilia.CARRINHO_DE_CURATIVO, EnumSet.of(Ambiente.TRIAGEM, Ambiente.CONSULTORIO, Ambiente.CENTRO_CIRURGICO,
					Ambiente.SALA_DE_VACINA, Ambiente.SALA_DE_CURATIVO, Ambiente.ODONTOLOGIA)),
			Map.entry(Mobilia.NEGATOSCOPIO, EnumSet.of(Ambiente.CONSULTORIO, Ambiente.RAIO_X)),
			Map.entry(Mobilia.APARELHO_DE_RAIO_X, EnumSet.of(Ambiente.RAIO_X)),
			Map.entry(Mobilia.CADEIRA_DE_COLETA, EnumSet.of(Ambiente.LABORATORIO, Ambiente.TRIAGEM, Ambiente.SALA_DE_VACINA)),
			Map.entry(Mobilia.CARRO_DE_ANESTESIA, EnumSet.of(Ambiente.CENTRO_CIRURGICO)),
			Map.entry(Mobilia.LAVABO_CIRURGICO, EnumSet.of(Ambiente.CENTRO_CIRURGICO, Ambiente.UTI)),
			Map.entry(Mobilia.LAVADORA_INDUSTRIAL, EnumSet.of(Ambiente.LAVANDERIA_HOSPITALAR, Ambiente.LAVANDERIA_DO_PRESIDIO)),
			Map.entry(Mobilia.CAMARA_FRIA_DE_GAVETAS, EnumSet.of(Ambiente.NECROTERIO)),
			Map.entry(Mobilia.BALANCA_ANTROPOMETRICA, EnumSet.of(Ambiente.TRIAGEM, Ambiente.CONSULTORIO)),
			Map.entry(Mobilia.LIXEIRA_DE_PEDAL, EnumSet.copyOf(DA_SAUDE)),
			// a maca de rodas da 1D no necrotério (o corpo que esperava a gaveta)
			Map.entry(Mobilia.MACA, EnumSet.of(Ambiente.NECROTERIO)),
			// o posto de saúde (13/11/2026): a cadeira de dentista na odontologia; a maca de exame da 2S na sala de curativo; a TV da espera
			Map.entry(Mobilia.CADEIRA_DE_DENTISTA, EnumSet.of(Ambiente.ODONTOLOGIA)),
			Map.entry(Mobilia.MACA_DE_EXAME, EnumSet.of(Ambiente.SALA_DE_CURATIVO)),
			Map.entry(Mobilia.TV_NO_SUPORTE, EnumSet.of(Ambiente.ESPERA_DO_POSTO)));

	// ---------------------------------------------------------------------------------------- as chances (proposta do agente)
	static final double RAIO_X_NO_HOSPITAL = 0.6;
	static final double NECROTERIO_NO_HOSPITAL = 0.45;
	static final double LAVANDERIA_NO_HOSPITAL = 0.5;
	/** O que define o lugar (até 80%: o aparelho no raio-x, as lavadoras na lavanderia, a câmara fria no necrotério). */
	static final double DEFINE = 0.78;
	/** A maca de exame na sala de curativo (o que não define a sala: até 60%; a autoauditoria final, 13/11/2026: era 0,75). */
	static final double MACA_NO_CURATIVO = 0.55;
	/** O sorteio das receitas das salas do posto (a chave do cômodo; a 4S refaz as salas que a 4R desenha vazias). */
	static final long CHAVE_DO_POSTO = 0x4503L;
	static final double PRONTUARIOS_NA_ESPERA = 0.3;
	static final double TV_NA_ESPERA = 0.4;
	static final double PRESSAO_NA_FARMACIA = 0.35;
	static final double GELADEIRA_NA_FARMACIA = 0.3;
	static final double GELADEIRA_NA_INTERNA = 0.4;
	static final double GELADEIRA_NO_LABORATORIO = 0.25;
	static final double EXPOSITOR_NA_FARMACIA = 0.35;
	static final double EXPOSITOR_NA_CONVENIENCIA = 0.25;
	/**
	 * O corrimão de parede no corredor do hospital: 55% dos corredores (a J2, 28/11/2026: era 65%, acima do teto de 60% da regra do dono para
	 * o item que não define o cômodo; o medidor cheio no mapa do jogo o viu em 0,707). Na regra de antes da J2 (as digitais de antes), 65%.
	 */
	static final double CORRIMAO_NO_CORREDOR = 0.55;
	static final double CORRIMAO_NO_CORREDOR_DE_ANTES = 0.65;
	static final double PRONTUARIOS_NO_CORREDOR = 0.4;
	static final double PRONTUARIOS_NA_RECEPCAO = 0.3;
	static final double PRONTUARIOS_NA_UTI = 0.35;
	static final double MEDICACAO_NO_CORREDOR = 0.3;
	static final double MEDICACAO_NA_INTERNA = 0.4;
	static final double MEDICACAO_NA_UTI = 0.35;
	static final double DOBRADAS_NO_CORREDOR = 0.3;
	static final double DOBRADAS_NA_RECEPCAO = 0.35;
	static final double LEITO_DE_UTI = 0.75;
	/** A UTI que recebe os leitos (o sorteio do cômodo, antes das camas): com as camas a 75%, ~76% das UTIs saem com o leito. */
	static final double UTI_COM_LEITOS = 0.9;
	static final double LEITO_NA_TRIAGEM = 0.3;
	static final double RESPIRADOR_NA_UTI = 0.55;
	static final double RESPIRADOR_NA_TRIAGEM = 0.25;
	static final double CURATIVO_NA_TRIAGEM = 0.4;
	static final double CURATIVO_NO_CONSULTORIO = 0.3;
	static final double INSTRUMENTAL_NO_CENTRO = 0.45;
	static final double NEGATOSCOPIO_NO_CONSULTORIO = 0.4;
	static final double NEGATOSCOPIO_NO_RAIO_X = 0.55;
	static final double COLETA_NO_LABORATORIO = 0.45;
	static final double COLETA_NA_TRIAGEM = 0.2;
	static final double ANESTESIA_NO_CENTRO = 0.55;
	static final double LAVABO_NO_CENTRO = 0.45;
	static final double LAVABO_NA_UTI = 0.25;
	static final double BALANCA_NA_TRIAGEM = 0.35;
	static final double BALANCA_NO_CONSULTORIO = 0.2;
	static final double LIXEIRA = 0.45;

	private Saude4S() {
	}

	/** O sorteio da 4S num cômodo da saúde (a chave diz qual: a receita, o pós-passe). */
	static SplittableRandom sorteio(long semente, Comodo c, long chave) {
		return Interiores4S.sorteio(SAL, semente, c, chave);
	}

	// ================================================================================================= a regra dos setores

	/**
	 * Os SETORES de cada cômodo do hospital com a 4S (na ordem do Interiores.comodos): os da 2S (InterioresDaSaude.setoresDe) e, por cima, o
	 * RAIO_X, o NECROTERIO e a LAVANDERIA_HOSPITALAR. Conta pura, o mesmo em qualquer ordem dos chunks (o dev e o teste a leem). Fora do
	 * hospital, ou na regra de antes, os da 2S.
	 */
	public static Ambiente[] setoresDe(Predio p, List<Comodo> comodos, Ambiente[] base) {
		Ambiente[] a = InterioresDaSaude.setoresDe(p, comodos, base);
		if (!RegraDa4S.ativa() || p.tipo() != Predio.Tipo.HOSPITAL) {
			return a;
		}
		long semente = p.semente();
		int recepcao = -1;
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] == Ambiente.RECEPCAO) {
				recepcao = k;
			}
		}
		// as sobras: as salas que a 2S deixou como enfermaria (de 6 ou mais), no térreo e no último andar
		List<Integer> terreo = new ArrayList<>();
		List<Integer> consultorios = new ArrayList<>();
		int ultimo = 0;
		for (int k = 0; k < comodos.size(); k++) {
			if (base[k] == Ambiente.ENFERMARIA && comodos.get(k).tamanho() >= 6) {
				ultimo = Math.max(ultimo, (comodos.get(k).y - 1) / Predio.ALTURA_DO_ANDAR);
			}
		}
		List<Integer> deCima = new ArrayList<>();
		for (int k = 0; k < comodos.size(); k++) {
			Comodo c = comodos.get(k);
			if (base[k] != Ambiente.ENFERMARIA || c.tamanho() < 6) {
				continue;
			}
			int andar = (c.y - 1) / Predio.ALTURA_DO_ANDAR;
			if (andar == 0 && a[k] == Ambiente.ENFERMARIA) {
				terreo.add(k);
			} else if (andar == 0 && a[k] == Ambiente.CONSULTORIO) {
				consultorios.add(k);
			} else if (andar > 0 && andar == ultimo && a[k] == Ambiente.ENFERMARIA) {
				deCima.add(k);
			}
		}
		if (recepcao >= 0) {
			Comodo r = comodos.get(recepcao);
			Comparator<Integer> perto = Comparator.comparingInt((Integer k) -> Comodos.distancia(r, comodos.get(k))).thenComparingInt(k -> k);
			terreo.sort(perto);
			consultorios.sort(perto);
			deCima.sort(perto);
		}
		// o RAIO_X: a sobra mais perto da recepção (de 8 ou mais: a mesa de dois blocos); sem ela, o último consultório (de 3 ou mais)
		if (Interiores.dado(semente, SAL, 0x4A10_0001L) < RAIO_X_NO_HOSPITAL) {
			int k = -1;
			for (int t : terreo) {
				if (comodos.get(t).tamanho() >= 8) {
					k = t;
					break;
				}
			}
			if (k < 0 && consultorios.size() >= 3 && comodos.get(consultorios.get(consultorios.size() - 1)).tamanho() >= 8) {
				k = consultorios.get(consultorios.size() - 1);
			}
			if (k >= 0) {
				a[k] = Ambiente.RAIO_X;
				terreo.remove(Integer.valueOf(k));
			}
		}
		// o NECROTERIO e a LAVANDERIA: as sobras mais do fundo do térreo (a lavanderia, sem sobra, a do fundo do último andar)
		if (Interiores.dado(semente, SAL, 0x4A10_0002L) < NECROTERIO_NO_HOSPITAL && !terreo.isEmpty()) {
			a[terreo.remove(terreo.size() - 1)] = Ambiente.NECROTERIO;
		}
		if (Interiores.dado(semente, SAL, 0x4A10_0003L) < LAVANDERIA_NO_HOSPITAL) {
			if (!terreo.isEmpty()) {
				a[terreo.remove(terreo.size() - 1)] = Ambiente.LAVANDERIA_HOSPITALAR;
			} else if (!deCima.isEmpty()) {
				a[deCima.get(deCima.size() - 1)] = Ambiente.LAVANDERIA_HOSPITALAR;
			}
		}
		return a;
	}

	/**
	 * Promove os setores da 4S (o gancho no Interiores4S.refazer): a sala de cada setor novo é refeita com a receita dele e o sorteio da 4S, e
	 * a regra do mundo (o bloco de cima, a célula da frente) vale nela; as outras salas não andam.
	 */
	static void setores(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.HOSPITAL) {
			return;
		}
		Ambiente[] setor = setoresDe(p, comodos, base);
		for (int k = 0; k < comodos.size(); k++) {
			if (!SETORES.contains(setor[k]) || salas[k] == null) {
				continue;
			}
			Comodo c = comodos.get(k);
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, sorteio(p.semente(), c, CHAVE_DA_RECEITA), p.frente(), setor[k]);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			receita(a, setor[k], c.tamanho());
			Interiores4S.regraDoMundo(v, a);
			salas[k] = new Interiores.Sala(a, p, salas[k].v, setor[k]);
			salas[k].semQuadroNoAr();
		}
	}

	// ================================================================================================= o posto de saúde

	/**
	 * O POSTO DE SAÚDE POR DENTRO (a lista §3.4, SA 33; a 4R desenha o posto e as salas, que nascem VAZIAS: o contrato
	 * PostosDeSaude.salas, a zona do Comodos4R): a 4S refaz cada sala do posto com a receita dela e o sorteio da 4S do cômodo (as
	 * receitas de sempre e o consultório, que é o CONSULTORIO da 2S com a receita dela, não andam). Na regra de antes, nada (as salas vazias).
	 */
	static void posto(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.POSTO_DE_SAUDE) {
			return;
		}
		for (int k = 0; k < comodos.size(); k++) {
			if (!DO_POSTO.contains(base[k])) {
				continue;
			}
			Comodo c = comodos.get(k);
			Interiores.Arranjo a = new Interiores.Arranjo(c, p.estado(), false, sorteio(p.semente(), c, CHAVE_DO_POSTO), p.frente(), base[k]);
			a.mundoX = p.x0();
			a.mundoZ = p.z0();
			receitaDoPosto(a, base[k], c.tamanho());
			Interiores4S.regraDoMundo(v, a);
			salas[k] = new Interiores.Sala(a, p, salas[k] != null ? salas[k].v : v, base[k]);
			salas[k].semQuadroNoAr();
		}
	}

	/** A receita da sala do posto (o refazer da 4S). */
	static void receitaDoPosto(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			// a ESPERA: a recepção de hoje (o balcão a 2 passos da porta, virado para as cadeiras de espera em fileiras, os vasos, o bebedouro,
			// a cadeira de rodas, a papelada); o porta-prontuários e a TV vêm no pós-passe
			case ESPERA_DO_POSTO -> Interiores.recepcao(a, n);
			case SALA_DE_VACINA -> vacina(a, n);
			case SALA_DE_CURATIVO -> curativo(a, n);
			case ODONTOLOGIA -> odontologia(a, n);
			case FARMACIA_BASICA -> farmaciaBasica(a, n);
			default -> {
			}
		}
	}

	/**
	 * A SALA DE VACINA: a GELADEIRA DE VACINAS encostada (o que define, em DEFINE: inteira com os frascos vazios ou entreaberta e vazia), a
	 * mesa com a cadeira, a cadeira de coleta, o carrinho de curativo, o armário de remédios.
	 */
	private static void vacina(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < DEFINE && a.corrida(Mobilia.GELADEIRA_DE_VACINAS, 1) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.7, 0.3);
			}
		}
		if (n >= 6 && a.r.nextDouble() < 0.6) {
			a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, 1, Mobilia.CADEIRA_GIRATORIA, 0.8);
		}
		if (a.r.nextDouble() < 0.4 && a.corrida(Mobilia.CADEIRA_DE_COLETA, 1) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.6, 0.25, 0.15);
			}
		}
		if (a.r.nextDouble() < 0.3 && a.corrida(Mobilia.CARRINHO_DE_CURATIVO, 1) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.7, 0.1, 0.2);
			}
		}
		if (a.r.nextDouble() < 0.3) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
	}

	/**
	 * A SALA DE CURATIVO: o CARRINHO DE CURATIVO (o que define, em DEFINE: o de curativo, o vazio), a maca de exame encostada, o soro, o
	 * armário de remédios.
	 */
	private static void curativo(Interiores.Arranjo a, int n) {
		// a autoauditoria final (13/11/2026): a maca em MACA_NO_CURATIVO (era 0,75: 78% das salas na amostra cheia; o que não define o
		// cômodo vai até 60%: quem o define é o carrinho); o mesmo dado
		if (a.r.nextDouble() < (RegraDaAutoauditoria.ativa() ? MACA_NO_CURATIVO : 0.75)) {
			a.corrida(Mobilia.MACA_DE_EXAME, 1);
		}
		if (a.r.nextDouble() < DEFINE && a.corrida(Mobilia.CARRINHO_DE_CURATIVO, 1) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.75, 0, 0.25);
			}
		}
		if (a.r.nextDouble() < 0.35) {
			a.corrida(Mobilia.SUPORTE_DE_SORO, 1);
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
	}

	/**
	 * A ODONTOLOGIA: a CADEIRA DE DENTISTA (o que define, em DEFINE; de dois blocos, a cabeceira na parede ou solta: a verde-água e a azul,
	 * o refletor pendurado, sem o refletor, o vinil rasgado), o carrinho de instrumental, o armário de remédios, a mesa com a cadeira.
	 */
	private static void odontologia(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < DEFINE && (a.duploNaParede(Mobilia.CADEIRA_DE_DENTISTA) || a.duploSolto(Mobilia.CADEIRA_DE_DENTISTA))) {
			int v = Interiores4S.pesos(a.r, 0.3 * (0.6 + 0.4 * a.estadoDoPredio), 0.3 * (0.6 + 0.4 * a.estadoDoPredio), 0.1, 0.1, 0.1, 0.1);
			for (int i : a.c.celulas) {
				if (a.ocupa[i] == Mobilia.CADEIRA_DE_DENTISTA) {
					a.variante[i] = v;
				}
			}
		}
		if (a.r.nextDouble() < 0.5 && a.corrida(Mobilia.CARRINHO_DE_CURATIVO, 1) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.15, 0.7, 0.15);
			}
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (n >= 8 && a.r.nextDouble() < 0.3) {
			a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, 1, Mobilia.CADEIRA_GIRATORIA, 0.8);
		}
	}

	/**
	 * A FARMÁCIA BÁSICA: as PRATELEIRAS DE REMÉDIO na parede (o que define: 1 ou 2 fileiras), o balcão, o armário de remédios, a geladeira de
	 * vacinas, as caixas.
	 */
	private static void farmaciaBasica(Interiores.Arranjo a, int n) {
		for (int k = 1 + (n >= 10 && a.r.nextDouble() < 0.5 ? 1 : 0); k > 0; k--) {
			a.corrida(Mobilia.PRATELEIRA_DE_REMEDIOS, 2 + a.r.nextInt(3));
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.BALCAO, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
		if (a.r.nextDouble() < 0.25 && a.corrida(Mobilia.GELADEIRA_DE_VACINAS, 1) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.6, 0.4);
			}
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	// ================================================================================================= as receitas dos setores

	/** A receita do setor da 4S (o refazer; o Interiores.mobiliar também a chama). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case RAIO_X -> raioX(a, n);
			case LAVANDERIA_HOSPITALAR, LAVANDERIA_DO_PRESIDIO -> lavanderia(a, n, amb == Ambiente.LAVANDERIA_DO_PRESIDIO);
			case NECROTERIO -> necroterio(a, n);
			default -> {
			}
		}
	}

	/** A variante pelo estado do prédio: o desgaste ('estragos' as variantes de estrago, com o peso de cada uma) pesa mais no destruído. */
	private static int estrago(Interiores.Arranjo a, double inteiro, double... estragos) {
		double[] p = new double[estragos.length + 1];
		p[0] = inteiro * (0.6 + 0.4 * a.estadoDoPredio);
		System.arraycopy(estragos, 0, p, 1, estragos.length);
		return Interiores4S.pesos(a.r, p);
	}

	/**
	 * O RAIO-X: o APARELHO (a mesa de dois blocos com a coluna do tubo: o que define a sala, em DEFINE), a cabeceira na parede e os pés para
	 * o meio; o completo, o cabeçote pendurado, a coluna tombada sobre a mesa, só a mesa; o biombo de chumbo, a mesa do comando com a
	 * giratória, a cadeira de rodas, o armário. O negatoscópio na parede vem no pós-passe.
	 */
	private static void raioX(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < DEFINE && (a.duploNaParede(Mobilia.APARELHO_DE_RAIO_X) || a.duploSolto(Mobilia.APARELHO_DE_RAIO_X))) {
			int v = estrago(a, 0.6, 0.16, 0.12, 0.12);
			for (int i : a.c.celulas) {
				if (a.ocupa[i] == Mobilia.APARELHO_DE_RAIO_X) {
					a.variante[i] = v;
				}
			}
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.BIOMBO);
		}
		if (n >= 10 && a.r.nextDouble() < 0.5) {
			a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, 1, Mobilia.CADEIRA_GIRATORIA, 0.8);
		}
		if (a.r.nextDouble() < 0.35) {
			a.corrida(Mobilia.CADEIRA_DE_RODAS, 1);
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
	}

	/**
	 * A LAVANDERIA (a do hospital e a do presídio): as LAVADORAS INDUSTRIAIS em fila numa parede (o que define, em DEFINE: de 1 a 3), cada uma
	 * fechada, com a porta aberta, o vidro estilhaçado ou a porta caída; os cestos de roupa, o balcão de dobrar, a prateleira, as caixas (no
	 * presídio, os tambores e as mesas compridas).
	 */
	private static void lavanderia(Interiores.Arranjo a, int n, boolean presidio) {
		if (a.r.nextDouble() < DEFINE && a.corrida(Mobilia.LAVADORA_INDUSTRIAL, 1 + a.r.nextInt(n >= 16 ? 3 : 2)) != null) {
			for (int[] e : a.daCorrida) {
				a.variante[e[1] * a.w + e[0]] = estrago(a, 0.62, 0.14, 0.12, 0.08);
			}
		}
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			if (!a.canto(Mobilia.CESTO_DE_ROUPA)) {
				a.solto(Mobilia.CESTO_DE_ROUPA);
			}
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(presidio ? Mobilia.MESA_DE_REFEITORIO : Mobilia.BALCAO, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.4) {
			a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(presidio ? Mobilia.TAMBOR : Mobilia.CAIXA_DE_PAPELAO);
		}
	}

	/**
	 * O NECROTÉRIO: a CÂMARA FRIA DE GAVETAS na parede (o que define, em DEFINE: 1, ou 2 lado a lado no de 12 ou mais), cada uma fechada ou
	 * com as gavetas abertas (a bandeja puxada avança na célula da frente: a regra do mundo a confere), com o saco preto fechado ou aberto com o
	 * esqueleto (a resposta 3 do dono), o lençol dobrado ou a porta caída; a maca de rodas, o armário.
	 */
	private static void necroterio(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < DEFINE && a.corrida(Mobilia.CAMARA_FRIA_DE_GAVETAS, n >= 12 && a.r.nextDouble() < 0.45 ? 2 : 1) != null) {
			for (int[] e : a.daCorrida) {
				int i = e[1] * a.w + e[0];
				// 0 fechada; 1 a de baixo aberta; 2 a do meio com o saco fechado; 3 as duas; 4 a porta caída; 5 o lençol; 6 o saco aberto
				a.variante[i] = estrago(a, 0.42, 0.12, 0.14, 0.07, 0.09, 0.07, 0.09);
				int fx = e[0] + Comodos.DX[e[2]];
				int fz = e[1] + Comodos.DZ[e[2]];
				if (a.variante[i] != 0 && a.variante[i] != 4) {
					if (a.livre(fx, fz) && !a.c.entrada[fz * a.w + fx]) {
						a.c.reservada[fz * a.w + fx] = true;
					} else {
						a.variante[i] = 0;
					}
				}
			}
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.MACA, 1);
		}
		if (a.r.nextDouble() < 0.35) {
			a.corrida(Mobilia.ARMARIO_DE_REMEDIOS, 1);
		}
	}

	// ================================================================================================= o pós-passe da 4S

	/** O pós-passe da 4S na saúde (no cômodo, com o sorteio da 4S): cada item nos lugares da lista dele. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		Ambiente am = s.ambiente;
		if (!DA_SAUDE.contains(am) && am != Ambiente.VENDINHA) {
			return;
		}
		SplittableRandom r = q.r;
		int n = s.c.tamanho();
		switch (am) {
			case FARMACIA -> {
				if (r.nextDouble() < PRESSAO_NA_FARMACIA) {
					cadeiraDePressao(s, q);
				}
				if (r.nextDouble() < GELADEIRA_NA_FARMACIA) {
					geladeira(s, q);
				}
				if (r.nextDouble() < EXPOSITOR_NA_FARMACIA) {
					expositor(s, q, cena == Interiores.Cena.FARMACIA_SAQUEADA);
				}
			}
			case VENDINHA -> {
				if ((p.tipo() == Predio.Tipo.CONVENIENCIA || p.tipo() == Predio.Tipo.POSTO) && r.nextDouble() < EXPOSITOR_NA_CONVENIENCIA) {
					expositor(s, q, false);
				}
			}
			case FARMACIA_INTERNA -> {
				if (r.nextDouble() < GELADEIRA_NA_INTERNA) {
					geladeira(s, q);
				}
				if (r.nextDouble() < MEDICACAO_NA_INTERNA) {
					carroDeMedicacao(s, q);
				}
			}
			case LABORATORIO -> {
				if (r.nextDouble() < GELADEIRA_NO_LABORATORIO) {
					geladeira(s, q);
				}
				if (r.nextDouble() < COLETA_NO_LABORATORIO) {
					cadeiraDeColeta(s, q);
				}
			}
			case CORREDOR_DO_HOSPITAL -> {
				if (r.nextDouble() < PRONTUARIOS_NO_CORREDOR) {
					portaProntuarios(s, q);
				}
				if (r.nextDouble() < MEDICACAO_NO_CORREDOR) {
					carroDeMedicacao(s, q);
				}
				if (r.nextDouble() < DOBRADAS_NO_CORREDOR) {
					dobradas(s, q);
				}
				// o corrimão por último: as células da parede que sobraram
				if (r.nextDouble() < (RegraDaJ2.ativa() ? CORRIMAO_NO_CORREDOR : CORRIMAO_NO_CORREDOR_DE_ANTES)) {
					corrimao(s, q);
				}
			}
			case RECEPCAO -> {
				if (r.nextDouble() < PRONTUARIOS_NA_RECEPCAO) {
					portaProntuarios(s, q);
				}
				if (r.nextDouble() < DOBRADAS_NA_RECEPCAO) {
					dobradas(s, q);
				}
			}
			case UTI -> {
				// (13/11/2026, a passada de juiz: a troca é cama a cama, e a UTI com 2 a 4 camas saía com o leito em 84% delas, acima dos 80%
				// do que define; agora a UTI sorteia antes, pelo dado dela, se recebe os leitos: os sorteios das camas continuam iguais)
				leitos(s, q, LEITO_DE_UTI, Interiores.dado(p.semente(), SAL, (long) s.c.celulas[0] * 0x9E3779B97F4A7C15L ^ (long) s.c.y * 0x1E17_0001L)
						< UTI_COM_LEITOS);
				if (r.nextDouble() < RESPIRADOR_NA_UTI) {
					respirador(s, q);
				}
				if (r.nextDouble() < PRONTUARIOS_NA_UTI) {
					portaProntuarios(s, q);
				}
				if (r.nextDouble() < MEDICACAO_NA_UTI) {
					carroDeMedicacao(s, q);
				}
				if (r.nextDouble() < LAVABO_NA_UTI) {
					lavabo(s, q);
				}
			}
			case TRIAGEM -> {
				leitos(s, q, LEITO_NA_TRIAGEM, true);
				if (r.nextDouble() < RESPIRADOR_NA_TRIAGEM) {
					respirador(s, q);
				}
				if (r.nextDouble() < CURATIVO_NA_TRIAGEM) {
					carrinhoDeCurativo(s, q, false);
				}
				if (r.nextDouble() < COLETA_NA_TRIAGEM) {
					cadeiraDeColeta(s, q);
				}
				if (r.nextDouble() < BALANCA_NA_TRIAGEM) {
					balanca(s, q);
				}
			}
			case CONSULTORIO -> {
				if (r.nextDouble() < CURATIVO_NO_CONSULTORIO) {
					carrinhoDeCurativo(s, q, false);
				}
				if (r.nextDouble() < NEGATOSCOPIO_NO_CONSULTORIO) {
					negatoscopio(s, q);
				}
				if (r.nextDouble() < BALANCA_NO_CONSULTORIO) {
					balanca(s, q);
				}
			}
			case CENTRO_CIRURGICO -> {
				if (r.nextDouble() < ANESTESIA_NO_CENTRO) {
					carroDeAnestesia(s, q);
				}
				if (r.nextDouble() < LAVABO_NO_CENTRO) {
					lavabo(s, q);
				}
				if (r.nextDouble() < INSTRUMENTAL_NO_CENTRO) {
					carrinhoDeCurativo(s, q, true);
				}
			}
			case RAIO_X -> {
				if (r.nextDouble() < NEGATOSCOPIO_NO_RAIO_X) {
					negatoscopio(s, q);
				}
			}
			case ESPERA_DO_POSTO -> {
				if (r.nextDouble() < PRONTUARIOS_NA_ESPERA) {
					portaProntuarios(s, q);
				}
				if (n >= 8 && r.nextDouble() < TV_NA_ESPERA) {
					s.naParedeDaParteTres(Mobilia.TV_NO_SUPORTE, q, r.nextDouble() < 0.85 ? 0 : 1);
				}
			}
			default -> {
			}
		}
		if (DA_SAUDE.contains(am) && n >= 4 && r.nextDouble() < LIXEIRA) {
			lixeira(s, q);
		}
	}

	/** A CADEIRA DE PRESSÃO perto da entrada da farmácia, encostada: o petróleo ou o vinho; sem o anel (20%). */
	private static void cadeiraDePressao(Interiores.Sala s, Interiores.Arranjo q) {
		int cor = q.r.nextInt(2);
		int v = q.r.nextDouble() < 0.2 ? 2 + cor : cor;
		Interiores4S.encostado(s, q, Mobilia.CADEIRA_DE_PRESSAO, v, 4);
	}

	/** A GELADEIRA DE VACINAS encostada: inteira, ou entreaberta e vazia (30%; mais no destruído). */
	private static void geladeira(Interiores.Sala s, Interiores.Arranjo q) {
		int v = q.r.nextDouble() < 0.2 + 0.25 * (1 - q.estadoDoPredio) ? 1 : 0;
		Interiores4S.encostado(s, q, Mobilia.GELADEIRA_DE_VACINAS, v, -1);
	}

	/**
	 * O EXPOSITOR GIRATÓRIO solto no salão (o pinheirinho fica longe da parede, perto do balcão): com os óculos, com os pentes, meio vazio;
	 * TOMBADO com os óculos no chão (8%; na farmácia saqueada, 45%).
	 */
	private static void expositor(Interiores.Sala s, Interiores.Arranjo q, boolean saqueada) {
		double u = q.r.nextDouble();
		int v = u < (saqueada ? 0.45 : 0.08) ? 4 : Interiores4S.pesos(q.r, 0.4, 0.3, 0.15, 0.15);
		List<Integer> livres = new ArrayList<>();
		for (int i : s.c.celulas) {
			if (s.c.paredes[i] == 0 && s.c.vidros[i] == 0 && q.livre(i % s.w, i / s.w)) {
				livres.add(i);
			}
		}
		for (int t = 0; t < 8 && !livres.isEmpty(); t++) {
			int i = livres.get(q.r.nextInt(livres.size()));
			if (Interiores4S.por(s, q, i % s.w, i / s.w, Mobilia.EXPOSITOR_GIRATORIO, q.r.nextInt(4), Interiores4S.gastoOuInteiro(q), v)) {
				return;
			}
		}
	}

	/** O PORTA-PRONTUÁRIOS na parede (cheio, meio vazio, vazio) ou caído no chão com as pastas (10%: a variante do chão). */
	private static void portaProntuarios(Interiores.Sala s, Interiores.Arranjo q) {
		int v = Interiores4S.pesos(q.r, 0.55, 0.25, 0.1, 0.1);
		if (v == 3) {
			Interiores4S.solto(s, q, Mobilia.PORTA_PRONTUARIOS, 3);
		} else {
			Interiores4S.naParede(s, q, Mobilia.PORTA_PRONTUARIOS, v);
		}
	}

	/** O CARRO DE MEDICAÇÃO encostado: fechado, com as gavetinhas puxadas, vazio. */
	private static void carroDeMedicacao(Interiores.Sala s, Interiores.Arranjo q) {
		Interiores4S.encostado(s, q, Mobilia.CARRO_DE_MEDICACAO, estrago(q, 0.6, 0.25, 0.15), -1);
	}

	/**
	 * A FILA DE CADEIRAS DE RODAS DOBRADAS (SA 10, a variante da de hoje): de 2 a 4 encostadas lado a lado numa parede (as de pé; às vezes
	 * duas no mesmo lugar), e às vezes uma caída de lado no chão.
	 */
	private static void dobradas(Interiores.Sala s, Interiores.Arranjo q) {
		int[] e = Interiores4S.encostado(s, q, Mobilia.CADEIRA_DE_RODAS, 1, -1);
		if (e == null) {
			return;
		}
		int postas = 1;
		int quantas = 2 + q.r.nextInt(3);
		int parede = 1 << ((e[2] + 2) & 3);
		for (int lado : new int[] {(e[2] + 1) & 3, (e[2] + 3) & 3}) {
			int x = e[0];
			int z = e[1];
			while (postas < quantas) {
				x += Comodos.DX[lado];
				z += Comodos.DZ[lado];
				if (!s.c.contem(x, z) || (s.c.paredes[z * s.w + x] & parede) == 0
						|| !Interiores4S.por(s, q, x, z, Mobilia.CADEIRA_DE_RODAS, e[2], Interiores4S.gastoOuInteiro(q), q.r.nextDouble() < 0.25 ? 2 : 1)) {
					break;
				}
				postas++;
			}
		}
		if (q.r.nextDouble() < 0.25) {
			Interiores4S.solto(s, q, Mobilia.CADEIRA_DE_RODAS, 3);
		}
	}

	/**
	 * O CORRIMÃO DE PAREDE com o bate-maca (SA 9): nas células livres do corredor com a parede de verdade atrás, em trechos seguidos ao longo
	 * da parede (as vizinhas emendam: as pontas dobram para a parede); o estilo do corredor (o cromado com a faixa bege, ou o bege com a
	 * azul); o rachado, a ponta solta caída e só os suportes, às vezes. Sem colisão: não fecha o caminho nem conta na densidade.
	 */
	private static void corrimao(Interiores.Sala s, Interiores.Arranjo q) {
		int estilo = q.r.nextDouble() < 0.6 ? 0 : 1;
		boolean[] posto = new boolean[s.a.ocupa.length];
		int[] rumo = new int[s.a.ocupa.length];
		for (int i : s.c.celulas) {
			int x = i % s.w;
			int z = i / s.w;
			if (!q.livre(x, z) || s.emprestada[i] || s.c.entrada[i] || q.r.nextDouble() < 0.15) {
				continue;
			}
			for (int k = 0; k < 4; k++) {
				if ((s.c.paredes[i] & (1 << k)) != 0) {
					posto[i] = true;
					rumo[i] = (k + 2) & 3;
					break;
				}
			}
		}
		for (int i : s.c.celulas) {
			if (!posto[i]) {
				continue;
			}
			int x = i % s.w;
			int z = i / s.w;
			int r = rumo[i];
			boolean direita = vizinho(s, posto, rumo, x + Comodos.DX[(r + 1) & 3], z + Comodos.DZ[(r + 1) & 3], r);
			boolean esquerda = vizinho(s, posto, rumo, x + Comodos.DX[(r + 3) & 3], z + Comodos.DZ[(r + 3) & 3], r);
			int ponta = direita && esquerda ? 0 : direita ? 1 : esquerda ? 2 : 3;
			int v = estilo * 4 + ponta;
			double u = q.r.nextDouble() * (0.5 + 0.5 * q.estadoDoPredio);
			if (ponta == 0 && estilo == 0 && u < 0.05) {
				v = 8;
			} else if (ponta == 0 && estilo == 0 && u < 0.08) {
				v = 9;
			} else if (u < 0.1) {
				v = 10;
			}
			Interiores4S.por(s, q, x, z, Mobilia.CORRIMAO_DE_PAREDE, r, Interiores4S.gastoOuInteiro(q), v);
		}
	}

	private static boolean vizinho(Interiores.Sala s, boolean[] posto, int[] rumo, int x, int z, int r) {
		return s.c.contem(x, z) && posto[z * s.w + x] && rumo[z * s.w + x] == r;
	}

	/**
	 * O LEITO DE UTI (SA 16, as variantes dos de hoje, TROCADOS NO LUGAR): a cama hospitalar erguida com as grades (e a com uma grade
	 * baixada), o soro com 2 ou 3 bombas de infusão, o carrinho de emergência com o desfibrilador em cima ou caído. Na UTI, o que a define; na
	 * triagem (a emergência), menos.
	 */
	private static void leitos(Interiores.Sala s, Interiores.Arranjo q, double chance, boolean comLeitos) {
		boolean uti = s.ambiente == Ambiente.UTI;
		for (int i : s.onde(Mobilia.CAMA_HOSPITALAR)) {
			if (s.a.pes[i] || s.a.variante[i] != 0 || q.r.nextDouble() >= chance) {
				continue;
			}
			int v = q.r.nextDouble() < 0.25 ? 2 : 1;
			if (!comLeitos) {
				continue;
			}
			s.a.variante[i] = v;
			int px = i % s.w + Comodos.DX[s.a.rumo[i]];
			int pz = i / s.w + Comodos.DZ[s.a.rumo[i]];
			if (s.c.contem(px, pz) && s.a.ocupa[pz * s.w + px] == Mobilia.CAMA_HOSPITALAR && s.a.pes[pz * s.w + px]) {
				s.a.variante[pz * s.w + px] = v;
			}
		}
		for (int i : s.onde(Mobilia.SUPORTE_DE_SORO)) {
			if (s.a.variante[i] == 0 && q.r.nextDouble() < (uti ? 0.6 : 0.3)) {
				s.a.variante[i] = q.r.nextDouble() < 0.6 ? 1 : 2;
			}
		}
		for (int i : s.onde(Mobilia.CARRINHO_DE_EMERGENCIA)) {
			if (s.a.variante[i] == 0 && s.a.estado[i] != Mobilia.Estado.TOMBADO && q.r.nextDouble() < (uti ? 0.6 : 0.45)) {
				s.a.variante[i] = q.r.nextDouble() < 0.78 ? 1 : 2;
			}
		}
	}

	/** O RESPIRADOR ao lado da cabeceira de uma cama (senão encostado): inteiro com os tubos em laço, os tubos soltos no chão, sem o braço. */
	private static void respirador(Interiores.Sala s, Interiores.Arranjo q) {
		int v = estrago(q, 0.6, 0.25, 0.15);
		for (int i : s.onde(Mobilia.CAMA_HOSPITALAR)) {
			if (!s.a.pes[i] && Interiores4S.aoLado(s, q, i, Mobilia.RESPIRADOR, v)) {
				return;
			}
		}
		Interiores4S.encostado(s, q, Mobilia.RESPIRADOR, v, -1);
	}

	/** O CARRINHO DE CURATIVO (o de curativo, o de instrumental do centro cirúrgico, o vazio), encostado ou ao lado da maca e da mesa. */
	private static void carrinhoDeCurativo(Interiores.Sala s, Interiores.Arranjo q, boolean centro) {
		int v = centro ? Interiores4S.pesos(q.r, 0.15, 0.7, 0.15) : Interiores4S.pesos(q.r, 0.7, 0.15, 0.15);
		List<Integer> perto = new ArrayList<>(s.onde(Mobilia.MACA_DE_EXAME));
		perto.addAll(s.onde(Mobilia.MESA_CIRURGICA));
		perto.addAll(s.onde(Mobilia.CAMA_HOSPITALAR));
		for (int i : perto) {
			if (!s.a.pes[i] && Interiores4S.aoLado(s, q, i, Mobilia.CARRINHO_DE_CURATIVO, v)) {
				return;
			}
		}
		Interiores4S.encostado(s, q, Mobilia.CARRINHO_DE_CURATIVO, v, -1);
	}

	/** O NEGATOSCÓPIO na parede (vazio, o tórax, a mão, o joelho, rachado) ou o filme caído no chão (a variante do chão). */
	private static void negatoscopio(Interiores.Sala s, Interiores.Arranjo q) {
		int v = Interiores4S.pesos(q.r, 0.25, 0.28, 0.15, 0.15, 0.1, 0.07);
		if (v == 5) {
			Interiores4S.solto(s, q, Mobilia.NEGATOSCOPIO, 5);
		} else {
			Interiores4S.naParede(s, q, Mobilia.NEGATOSCOPIO, v);
		}
	}

	/** A CADEIRA DE COLETA encostada: com uma prancha, com as duas, a prancha solta. */
	private static void cadeiraDeColeta(Interiores.Sala s, Interiores.Arranjo q) {
		Interiores4S.encostado(s, q, Mobilia.CADEIRA_DE_COLETA, Interiores4S.pesos(q.r, 0.55, 0.3, 0.15), -1);
	}

	/** O CARRO DE ANESTESIA ao lado da cabeceira da mesa cirúrgica (senão encostado): inteiro, o fole murcho, sem o monitor. */
	private static void carroDeAnestesia(Interiores.Sala s, Interiores.Arranjo q) {
		int v = estrago(q, 0.65, 0.2, 0.15);
		for (int i : s.onde(Mobilia.MESA_CIRURGICA)) {
			if (!s.a.pes[i] && Interiores4S.aoLado(s, q, i, Mobilia.CARRO_DE_ANESTESIA, v)) {
				return;
			}
		}
		Interiores4S.encostado(s, q, Mobilia.CARRO_DE_ANESTESIA, v, -1);
	}

	/**
	 * O LAVABO CIRÚRGICO perto da porta (a até 3 passos da entrada), na parede: 1, ou 2 a 3 emendados (a esquerda, o meio, a direita); sem
	 * a torneira, amassado, às vezes.
	 */
	private static void lavabo(Interiores.Sala s, Interiores.Arranjo q) {
		int quantos = q.r.nextDouble() < 0.4 ? 1 : 2 + q.r.nextInt(2);
		int[] e = Interiores4S.encostado(s, q, Mobilia.LAVABO_CIRURGICO, 0, 3);
		if (e == null) {
			return;
		}
		List<int[]> fila = new ArrayList<>();
		fila.add(e);
		int parede = 1 << ((e[2] + 2) & 3);
		// a direita do modelo (o +x dele) é o rumo + 1; a fila cresce para a direita
		int dir = (e[2] + 1) & 3;
		int x = e[0];
		int z = e[1];
		while (fila.size() < quantos) {
			x += Comodos.DX[dir];
			z += Comodos.DZ[dir];
			if (!s.c.contem(x, z) || (s.c.paredes[z * s.w + x] & parede) == 0
					|| !Interiores4S.por(s, q, x, z, Mobilia.LAVABO_CIRURGICO, e[2], Interiores4S.gastoOuInteiro(q), 0)) {
				break;
			}
			fila.add(new int[] {x, z, e[2]});
		}
		for (int k = 0; k < fila.size(); k++) {
			int[] f = fila.get(k);
			int v = fila.size() == 1 ? 0 : k == 0 ? 1 : k == fila.size() - 1 ? 3 : 2;
			if (fila.size() == 1) {
				double u = q.r.nextDouble();
				v = u < 0.12 ? 4 : u < 0.22 ? 5 : 0;
			}
			s.a.variante[f[1] * s.w + f[0]] = v;
		}
	}

	/** A BALANÇA ANTROPOMÉTRICA encostada: inteira, sem a haste, com os cursores caídos. */
	private static void balanca(Interiores.Sala s, Interiores.Arranjo q) {
		Interiores4S.encostado(s, q, Mobilia.BALANCA_ANTROPOMETRICA, estrago(q, 0.7, 0.15, 0.15), -1);
	}

	/** A LIXEIRA DE PEDAL encostada (num canto, se der): a branca, a de inox, a de tampa vermelha (o infectante), as abertas com o saco. */
	private static void lixeira(Interiores.Sala s, Interiores.Arranjo q) {
		boolean infectante = s.ambiente == Ambiente.CENTRO_CIRURGICO || s.ambiente == Ambiente.UTI || s.ambiente == Ambiente.LABORATORIO
				|| s.ambiente == Ambiente.NECROTERIO || s.ambiente == Ambiente.TRIAGEM;
		int v = Interiores4S.pesos(q.r, 0.4, 0.2, infectante ? 0.35 : 0.12, 0.1, 0.05);
		Interiores4S.encostado(s, q, Mobilia.LIXEIRA_DE_PEDAL, v, -1);
	}
}
