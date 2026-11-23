package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.militar.Bases.Porte;

/**
 * AS DIGITAIS DA FRENTE 2S (a decoração parte 3, a onda 2, 30/10/2026). As de antes foram tiradas no main f2bf2cf2 (com a 2B, a 2R e a 2C),
 * antes de a frente mexer (o aMedidaDeAntes da primeira passada): o prédio MOBILIADO inteiro (os móveis, os emprestados, o ambiente final de
 * cada cômodo e a cena) de cada tipo da amostra do InterioresTest, e os interiores das 120 bases do InterioresDaBaseTest. A PROVA: na regra
 * de antes da 2S (RegraDa2S.naRegraDeAntes), as de antes EXATAS; com a frente, só o hospital e a farmácia mudam, e o LIMITE: nos cômodos que
 * não são setor nem têm a cena da 2S, todo móvel de antes continua no lugar (o que é novo é da 2S); nas bases, só o alojamento e o paiol.
 */
class DigitaisDa2STest {
	/**
	 * A regra de antes da B4 dos ajustes da Alpha (22/11/2026: o passe final, nada dentro de nada): as provas desta classe afirmam o mundo de
	 * antes dela (as digitais, os limites, os mínimos); a prova da B4 é o NadaDentroDeNadaTest.
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaB4() {
		RegraDaSobreposicao.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaB4() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}


	/**
	 * As provas desta classe são as da frente dela, na regra de antes da 4A (06/11/2026: a 4A muda o terminal, as bases e a indústria; a prova
	 * dela é o Frente4ATest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	/** As digitais de antes da 2S, por tipo (o main f2bf2cf2). */
	static final Map<Tipo, Long> DE_ANTES = Map.ofEntries(Map.entry(Tipo.CASA, 0xC00B563EB07A046BL), Map.entry(Tipo.SOBRADO, 0x33A8963F275B2700L),
			Map.entry(Tipo.PRACA, 0xB7080FA5C8088368L), Map.entry(Tipo.TORRE, 0x2CB3D70F696D7FFAL), Map.entry(Tipo.EDIFICIO, 0x5123AB879C7ECA6FL),
			Map.entry(Tipo.PARQUE, 0x3DC8432853E951BEL), Map.entry(Tipo.LOJA, 0x65AB5789B2F113FAL), Map.entry(Tipo.FARMACIA, 0xA661F1D3287059B9L),
			Map.entry(Tipo.CONVENIENCIA, 0x494F51DC23470A65L), Map.entry(Tipo.POSTO, 0x464029978051ECD6L), Map.entry(Tipo.MERCADO, 0x727546A7D1AC8730L),
			Map.entry(Tipo.HOSPITAL, 0xD99EB51A8F1EA97EL), Map.entry(Tipo.DELEGACIA, 0xE0E5CF5E7F6BE1DAL), Map.entry(Tipo.ESCOLA, 0xF3E0081A7640E14CL),
			Map.entry(Tipo.SHOPPING, 0xB2F21B2E3DA6A058L), Map.entry(Tipo.IGREJA, 0x88D7EC2BC66A5C42L), Map.entry(Tipo.BOMBEIROS, 0x495B9D99E61C8792L),
			Map.entry(Tipo.BANCO, 0x1D876DA096E13E37L), Map.entry(Tipo.OFICINA, 0x76A61560885838BFL), Map.entry(Tipo.FEIRA, 0xC11D7E80B012D7D1L));
	/** A digital de antes dos interiores das 120 bases. */
	static final long BASES_DE_ANTES = 0x3165D4F87550BA00L;
	/** Os tipos que a 2S muda de propósito (os lugares dos itens dela). */
	static final Set<Tipo> DA_2S = EnumSet.of(Tipo.HOSPITAL, Tipo.FARMACIA);
	/** O que a 2S acrescenta nos cômodos que não são setor (o pós-passe dela; a cena muda o cômodo dela). */
	static final Set<Mobilia> NOVOS_DA_2S = EnumSet.of(Mobilia.REGUA_DE_GASES, Mobilia.CORTINA_DE_TRILHO, Mobilia.FAIXA_GUIA_NO_PISO,
			Mobilia.CARRO_DE_LIMPEZA, Mobilia.REMEDIOS_ESPALHADOS);

	static long fnv(String s) {
		long h = 0xcbf29ce484222325L;
		for (byte b : s.getBytes(StandardCharsets.UTF_8)) {
			h ^= b & 0xFF;
			h *= 0x100000001b3L;
		}
		return h;
	}

	/** Quantos prédios de cada tipo (o hospital, a farmácia e a loja mais: são os lugares da frente). */
	static int quantos(Tipo t) {
		return t == Tipo.HOSPITAL ? 60 : t == Tipo.FARMACIA ? 120 : t == Tipo.TORRE || t == Tipo.EDIFICIO || t == Tipo.SHOPPING ? 20 : 40;
	}

	/** Os prédios da amostra de cada tipo (o sorteio do InterioresTest, com a semente própria). */
	static Map<Tipo, List<Predio>> amostra() {
		SplittableRandom r = new SplittableRandom(0x25_2026L);
		Map<Tipo, List<Predio>> m = new EnumMap<>(Tipo.class);
		for (Tipo t : InterioresTest.TIPOS) {
			List<Predio> l = new ArrayList<>();
			for (int k = 0; k < quantos(t); k++) {
				l.add(InterioresTest.predio(t, r));
			}
			m.put(t, l);
		}
		return m;
	}

	/** O texto do prédio mobiliado (os componentes um a um: o Mobiliado pode ganhar componentes sem mudar a digital). */
	static String texto(Predio p) {
		Volume v = Arquiteto.projetar(p, List.of());
		Interiores.Mobiliado m = Interiores.mobiliado(p, v);
		return m.moveis() + "|" + m.emprestados() + "|" + m.ambientes() + "|" + m.cena() + "|" + m.comodoDaCena() + "\n";
	}

	static Map<Tipo, Long> digitaisDosPredios(Map<Tipo, List<Predio>> amostra) {
		Map<Tipo, Long> d = new EnumMap<>(Tipo.class);
		for (Map.Entry<Tipo, List<Predio>> e : amostra.entrySet()) {
			StringBuilder s = new StringBuilder();
			for (Predio p : e.getValue()) {
				s.append(texto(p));
			}
			d.put(e.getKey(), fnv(s.toString()));
		}
		return d;
	}

	static long digitalDasBases() {
		StringBuilder s = new StringBuilder();
		for (Porte p : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				s.append(DigitalDosInterioresDaBaseTest.texto(InterioresDaBaseTest.base(p, k)));
			}
		}
		return fnv(s.toString());
	}

	@Test
	void naRegraDeAntesAsDigitaisSaoAsDeAntes() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// a 2A (31/10/2026) muda a delegacia, o quartel e o sobrado: a regra de antes da 2S é também a de antes da 2A
		// (e a da 3D, 05/11/2026: ela muda a casa, a loja, a escola, a praça, o banco e o mercado; o Frente3DTest)
		Map<Tipo, Long> d = RegraDa3D.naRegraDeAntes(() -> RegraDa2S.naRegraDeAntes(() -> RegraDa2A.naRegraDeAntes(
				() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> digitaisDosPredios(amostra())))));
		for (Tipo t : InterioresTest.TIPOS) {
			assertEquals(DE_ANTES.get(t), d.get(t), t + ": na regra de antes da 2S, a digital de antes");
		}
		long bases = RegraDa3D.naRegraDeAntes(() -> RegraDa2S.naRegraDeAntes(DigitaisDa2STest::digitalDasBases));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes da 2S: os 20 tipos e as bases (0x%016XL) iguais aos de antes%n", bases);
		assertEquals(BASES_DE_ANTES, bases, "as bases na regra de antes da 2S");
			return null;
		});
	}

	@Test
	void comA2SSoMudamOHospitalEAFarmacia() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// a 2A (31/10/2026) muda a delegacia, o quartel e o sobrado: a prova da 2S é na regra de antes da 2A (a da 2A é o Frente2ATest)
		// (e na regra de antes da 3D, 05/11/2026: a prova da 3D é o Frente3DTest)
		Map<Tipo, Long> d = RegraDa3D.naRegraDeAntes(() -> RegraDa2A.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(
				() -> digitaisDosPredios(amostra()))));
		List<Tipo> mudaram = new ArrayList<>();
		for (Tipo t : InterioresTest.TIPOS) {
			if (!DE_ANTES.get(t).equals(d.get(t))) {
				mudaram.add(t);
				assertTrue(DA_2S.contains(t), "a 2S mudou os móveis de " + t);
				System.out.printf(Locale.ROOT, "[medida] com a 2S: %s 0x%016XL%n", t, d.get(t));
			}
		}
		assertEquals(DA_2S, EnumSet.copyOf(mudaram), "a 2S não mudou o hospital e a farmácia: " + mudaram);
		long bases = digitalDasBases();
		System.out.printf(Locale.ROOT, "[medida] com a 2S: as bases 0x%016XL; mudaram só %s%n", bases, mudaram);
		assertTrue(bases != BASES_DE_ANTES, "a 2S não mudou as bases");
			return null;
		});
	}

	/** A chave de um móvel no mundo (o lugar e o móvel: o de parede divide a célula com o do chão). */
	private static String chave(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia();
	}

	/** A célula de um móvel (só o lugar). */
	private static String celula(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z();
	}

	@Test
	void oLimiteNoHospitalENaFarmacia() {
		// nos cômodos que não são setor e não têm a cena da 2S, todo móvel de antes (o mesmo lugar, o mesmo móvel, o rumo, o estado e a
		// variante) continua; o que é novo é da lista da 2S; os emprestados de antes iguais
		int iguais = 0;
		int novos = 0;
		int refeitos = 0;
		for (Map.Entry<Tipo, List<Predio>> e : amostra().entrySet()) {
			if (!DA_2S.contains(e.getKey())) {
				continue;
			}
			for (Predio p : e.getValue()) {
				Volume v = Arquiteto.projetar(p, List.of());
				Interiores.Mobiliado antes = RegraDa2S.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
				Interiores.Mobiliado agora = Interiores.mobiliado(p, v);
				List<Comodo> comodos = Interiores.comodos(p, v);
				Map<String, Interiores.Movel> deAgora = new HashMap<>();
				for (Interiores.Movel m : agora.moveis()) {
					deAgora.put(chave(m), m);
				}
				for (int k = 0; k < comodos.size(); k++) {
					Comodo c = comodos.get(k);
					boolean setor = InterioresDaSaude.SETORES.contains(agora.ambientes().get(k));
					boolean cena = k == agora.comodoDaCena() && (agora.cena() == Interiores.Cena.FARMACIA_SAQUEADA
							|| agora.cena() == Interiores.Cena.CORREDOR_LOTADO);
					// a cena da 1D que a 2S tirou do prédio (uma por prédio: a da 2S veio antes) também é do limite
					boolean cenaDeAntes = k == antes.comodoDaCena();
					if (setor || cena || cenaDeAntes) {
						refeitos++;
						continue;
					}
					assertEquals(antes.ambientes().get(k), agora.ambientes().get(k), p.tipo() + ": o ambiente de um cômodo de antes mudou");
					for (Interiores.Movel m : InterioresTest.doComodo(p, c, antes.moveis())) {
						Interiores.Movel n = deAgora.get(chave(m));
						assertEquals(m, n, p.tipo() + ": um móvel de antes mudou");
						iguais++;
					}
					List<Interiores.Movel> dele = InterioresTest.doComodo(p, c, agora.moveis());
					novos += dele.size() - InterioresTest.doComodo(p, c, antes.moveis()).size();
					for (Interiores.Movel m : dele) {
						if (!antes.moveis().contains(m)) {
							assertTrue(NOVOS_DA_2S.contains(m.mobilia()), p.tipo() + ": o novo fora da lista da 2S: " + m);
						}
					}
				}
				for (Interiores.Emprestado x : antes.emprestados()) {
					boolean deSetor = false;
					for (int k = 0; k < comodos.size(); k++) {
						Comodo c = comodos.get(k);
						deSetor |= (InterioresDaSaude.SETORES.contains(agora.ambientes().get(k)) || k == agora.comodoDaCena() || k == antes.comodoDaCena())
								&& x.y() - p.piso() == c.y && c.contem(x.x() - p.x0(), x.z() - p.z0());
					}
					assertTrue(deSetor || agora.emprestados().contains(x), p.tipo() + ": um emprestado de antes sumiu: " + x);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 2S: %d móveis de antes iguais, %d novos nos cômodos de antes, %d cômodos refeitos (setores e cenas)%n",
				iguais, novos, refeitos);
		assertTrue(iguais > 1000 && novos > 0 && refeitos > 0, "o limite não mediu nada");
	}

	@Test
	void oLimiteNasBases() {
		// fora do alojamento e do paiol, os cômodos e os móveis de antes iguais; no alojamento e no paiol, os móveis de antes no lugar (a roupa
		// de cama é a variante, o estado muda na partida e no paiol); os novos são da 2S
		Set<Mobilia> novosDaBase = EnumSet.of(Mobilia.BAU_DE_PE_DE_CAMA, Mobilia.COLCHAO_NO_CHAO, Mobilia.PAPEIS_ESPALHADOS, Mobilia.ENTULHO_SOLTO,
				Mobilia.LIXO_ESPALHADO);
		int iguais = 0;
		int mexidos = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				final int kk = k;
				InterioresDaBase.Mobiliada antes = RegraDa2S.naRegraDeAntes(() -> InterioresDaBaseTest.base(p, kk));
				InterioresDaBase.Mobiliada agora = InterioresDaBaseTest.base(p, k);
				assertEquals(antes.comodos().size(), agora.comodos().size(), "a 2S mudou os cômodos da base");
				Map<String, Interiores.Movel> deAgora = new HashMap<>();
				Set<String> celulasDeAntes = new java.util.HashSet<>();
				for (Interiores.Movel m : agora.moveis()) {
					deAgora.put(chave(m), m);
				}
				for (Interiores.Movel m : antes.moveis()) {
					celulasDeAntes.add(celula(m));
				}
				for (int i = 0; i < antes.moveis().size(); i++) {
					Interiores.Movel m = antes.moveis().get(i);
					Ambiente a = antes.ambientes().get(i);
					Interiores.Movel n = deAgora.get(chave(m));
					assertTrue(n != null && n.mobilia() == m.mobilia() && n.rumo() == m.rumo(), p + " " + k + ": um móvel de antes saiu do lugar: " + m);
					if (a == Ambiente.ALOJAMENTO || a == Ambiente.PAIOL) {
						mexidos++;
					} else {
						assertEquals(m, n, p + " " + k + ": um móvel de antes fora do alojamento e do paiol mudou");
						iguais++;
					}
				}
				for (Interiores.Movel n : agora.moveis()) {
					if (!antes.moveis().contains(n)) {
						assertTrue(celulasDeAntes.contains(celula(n)) || novosDaBase.contains(n.mobilia()), p + " " + k + ": o novo fora da lista da 2S: " + n);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 2S nas bases: %d móveis de antes iguais fora do alojamento e do paiol, %d no alojamento e no paiol (no lugar)%n",
				iguais, mexidos);
		assertTrue(iguais > 500 && mexidos > 100, "o limite das bases não mediu nada");
	}
}
