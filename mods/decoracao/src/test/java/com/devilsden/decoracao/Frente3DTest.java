package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A FRENTE 3D (a decoração parte 3, a onda 3, 05/11/2026; a decoração de dentro: o comércio, a casa, a obra, a praça e a escola; a lista §3.9 e
 * §3.12 a §3.16). As provas:
 * <ul>
 * <li>AS DIGITAIS E O LIMITE: na regra de antes da 3D (RegraDa3D, que também desliga a varanda larga das Ruínas), as digitais do main
 * 2abd32d7 EXATAS (medidas num worktree temporário do main, com esta mesma amostra: os 20 tipos do DigitaisDa2STest, o esqueleto e o muro, o
 * terminal e o presídio); com a 3D, só os tipos dela mudam, e o LIMITE: nos cômodos que a 3D não refaz, todo móvel de antes continua no
 * lugar (o novo é da 3D; as trocas são as dela: o parquinho quebrado, o berço da 1D que sai do lado do quarto do bebê);</li>
 * <li>AS FREQUÊNCIAS MEDIDAS (as caras novas em 12% das lojas, o quarto de criança em 25% das casas de 2 quartos, o quintal vazio em 40 a 60%,
 * cada item na faixa dele, nenhum acima de 80%) e os MÍNIMOS (nenhum zero: cada linha, cada variante e cada lugar do ONDE na amostra);</li>
 * <li>A CONTA PASSA PELA REGRA DO MUNDO: o do chão no ar do Volume com o piso firme, o alto com o bloco de cima livre, o de parede (o armário
 * aéreo) com a parede de verdade atrás no bloco dele, a rede com o gancho nas duas pontas, o cordão das bandeirinhas de apoio a apoio no y
 * do alto do alambrado, o pendurado só debaixo do pedaço do alto;</li>
 * <li>A CENA (as bandeirinhas: no máximo uma por prédio, λ ≤ 0,5 por caminhada de 10 km) e o CUSTO (a conta da 3D no prédio).</li>
 * </ul>
 */
class Frente3DTest {
	/**
	 * A regra de antes da J2 (28/11/2026: o corrimão do corredor do hospital de 65% para 55%): as linhas das digitais desta classe são as de
	 * antes dela (a HOSPITAL mudava; a revisão da J2, wf_8c44b2d5-ccd); a prova da J2 é o medidor.
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaJ2() {
		RegraDaJ2.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaJ2() {
		RegraDaJ2.naLinhaDoTeste(false);
	}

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
	 * As provas desta classe rodam na regra de antes da autoauditoria final da decoração parte 3 (13/11/2026: os tetos do hospital, do
	 * interrogatório, da sala de curativo, do coreto e da área de serviço e a cadeira do chefe; a prova dela é o AutoauditoriaDecoracaoTest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaAutoauditoria() {
		RegraDaAutoauditoria.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaAutoauditoria() {
		RegraDaAutoauditoria.naLinhaDoTeste(false);
	}


	/** A regra de antes da 4A sai da linha do teste no fim de cada um (as provas desta classe que a ligam são as das frentes de antes). */
	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	/** As digitais do main 2abd32d7 (o worktree temporário do main, a mesma conta do DigitaisDa2STest), por tipo. */
	static final Map<Tipo, Long> DO_MAIN = Map.ofEntries(Map.entry(Tipo.MERCADO, 0x727546A7D1AC8730L), Map.entry(Tipo.FARMACIA, 0x47518A955C7A941AL),
			Map.entry(Tipo.LOJA, 0x65AB5789B2F113FAL), Map.entry(Tipo.CONVENIENCIA, 0x494F51DC23470A65L), Map.entry(Tipo.POSTO, 0x464029978051ECD6L),
			Map.entry(Tipo.HOSPITAL, 0x483AA9260FADA879L), Map.entry(Tipo.TORRE, 0x2CB3D70F696D7FFAL), Map.entry(Tipo.PARQUE, 0xF3AEBB902F9C9611L),
			Map.entry(Tipo.PRACA, 0xB7080FA5C8088368L), Map.entry(Tipo.SHOPPING, 0xB2F21B2E3DA6A058L), Map.entry(Tipo.ESCOLA, 0xF3E0081A7640E14CL),
			Map.entry(Tipo.IGREJA, 0x88D7EC2BC66A5C42L), Map.entry(Tipo.CASA, 0xC00B563EB07A046BL), Map.entry(Tipo.SOBRADO, 0x55DDAEBE3C140036L),
			Map.entry(Tipo.EDIFICIO, 0x5123AB879C7ECA6FL), Map.entry(Tipo.DELEGACIA, 0xE91E7A20A953CBD6L), Map.entry(Tipo.BOMBEIROS, 0xB37B1591E2A0142CL),
			Map.entry(Tipo.BANCO, 0x1D876DA096E13E37L), Map.entry(Tipo.OFICINA, 0x76A61560885838BFL), Map.entry(Tipo.FEIRA, 0xC11D7E80B012D7D1L));
	/** As do esqueleto e do muro (a amostra daqui: 60 de cada), do terminal e do presídio (a do Frente2ATest), no main 2abd32d7. */
	static final long ESQUELETO_DO_MAIN = 0x6FF277AD9C27DF21L;
	static final long MURO_DO_MAIN = 0x6FF277AD9C27DF21L;
	static final long TERMINAL_DO_MAIN = 0x4F0270E583A158F7L;
	static final long PRESIDIO_DO_MAIN = 0xDBD109E6EB459A9AL;
	/** Os tipos da amostra que a 3D muda de propósito (os lugares dos itens dela). */
	static final Set<Tipo> DA_3D = EnumSet.of(Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.PRACA, Tipo.PARQUE, Tipo.LOJA, Tipo.FARMACIA,
			Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.MERCADO, Tipo.ESCOLA, Tipo.SHOPPING, Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA, Tipo.BOMBEIROS, Tipo.TORRE,
			Tipo.HOSPITAL, Tipo.DELEGACIA, Tipo.IGREJA);
	/** Os blocos novos da 3D (o que pode aparecer nos cômodos que ela não refaz, pelo pós-passe dela) e o balcão do canto da padaria. */
	static final Set<Mobilia> NOVOS = EnumSet.of(Mobilia.BALCAO_REFRIGERADO, Mobilia.FORNO_DE_PADARIA, Mobilia.MANEQUIM_DESMONTADO,
			Mobilia.CEDULAS_ESPALHADAS, Mobilia.ARMARIO_AEREO, Mobilia.CADEIRA_DE_FIO, Mobilia.REDE_DE_DORMIR, Mobilia.CHURRASQUEIRA,
			Mobilia.BAU_DE_BRINQUEDOS, Mobilia.BRINQUEDOS_NO_CHAO, Mobilia.MESINHA_INFANTIL, Mobilia.BETONEIRA, Mobilia.CARRINHO_DE_MAO,
			Mobilia.MATERIAL_DE_OBRA, Mobilia.BANDEIRINHAS, Mobilia.LENHA_EMPILHADA, Mobilia.CARRINHO_AMBULANTE, Mobilia.ESTANTE_DE_PARTITURA);
	/** Os de hoje que a 3D troca no lugar (o balcão da estufa ao lado do forno no canto da padaria; as geladeiras do canto do açougue). */
	static final Set<Mobilia> TROCADOS = EnumSet.of(Mobilia.BALCAO, Mobilia.GELADEIRA_DE_BEBIDAS, Mobilia.BALANCO, Mobilia.ESCORREGADOR,
			Mobilia.GANGORRA, Mobilia.BERCO, Mobilia.CHURRASQUEIRA);

	// ================================================================================================= a amostra

	/** O prédio da amostra: os do InterioresTest; o esqueleto e o muro nos lotes de casa (8 a 14 por 10 a 16; o esqueleto de 2 a 4 andares). */
	static Predio predioDa3D(Tipo t, SplittableRandom r) {
		if (t == Tipo.ESQUELETO || t == Tipo.MURO) {
			int lx = 8 + r.nextInt(7);
			int lz = 10 + r.nextInt(7);
			int andares = t == Tipo.ESQUELETO ? 2 + r.nextInt(3) : 1;
			return new Predio(t, 100, 200, 100 + lx - 1, 200 + lz - 1, andares, 70, Estilo.values()[r.nextInt(4)], Frente.values()[r.nextInt(4)],
					0.2 + 0.8 * r.nextDouble(), r.nextLong());
		}
		return InterioresTest.predio(t, r);
	}

	/** A digital do tipo (60 prédios, o texto do DigitaisDa2STest: os móveis, os emprestados, os ambientes e a cena). */
	static long digitalDoTipo(Tipo t) {
		SplittableRandom r = new SplittableRandom(0x3D_2026L ^ t.ordinal());
		StringBuilder s = new StringBuilder();
		for (int k = 0; k < 60; k++) {
			s.append(DigitaisDa2STest.texto(predioDa3D(t, r)));
		}
		return DigitaisDa2STest.fnv(s.toString());
	}

	/** Um prédio visto: o Volume, os cômodos, os ambientes finais e o mobiliado. */
	record Visto(Predio p, Volume v, List<Comodo> comodos, Interiores.Mobiliado mob) {
		Ambiente ambiente(int k) {
			return k >= 0 && k < this.mob.ambientes().size() ? this.mob.ambientes().get(k) : Ambiente.NENHUM;
		}

		/** O cômodo do móvel (o y do piso dele, ou o do ar até 2 acima: a rede, o cordão), ou -1. */
		int comodo(Interiores.Movel m) {
			for (int k = 0; k < this.comodos.size(); k++) {
				Comodo c = this.comodos.get(k);
				int dy = m.y() - this.p.piso() - c.y;
				if (dy >= 0 && dy <= 2 && c.contem(m.x() - this.p.x0(), m.z() - this.p.z0())) {
					return k;
				}
			}
			return -1;
		}
	}

	/** Os prédios da amostra de um tipo, um a um (nada guardado: o teste roda com 512 MB). */
	static void vistos(Tipo t, int n, long sal, java.util.function.Consumer<Visto> f) {
		SplittableRandom r = new SplittableRandom(0x3D3D_0000L ^ sal * 0x9E3779B97F4A7C15L ^ t.ordinal());
		for (int k = 0; k < n; k++) {
			Predio p = predioDa3D(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			f.accept(new Visto(p, v, Interiores.comodos(p, v), Interiores.mobiliado(p, v)));
		}
	}

	/** Os tipos da amostra grande e quantos de cada (os lugares da 3D, com mais casas, lojas e escolas). */
	static final Object[][] QUANTOS = {{Tipo.CASA, 700}, {Tipo.SOBRADO, 300}, {Tipo.EDIFICIO, 120}, {Tipo.ESQUELETO, 300}, {Tipo.MURO, 300},
			{Tipo.PRACA, 240}, {Tipo.PARQUE, 120}, {Tipo.ESCOLA, 400}, {Tipo.BANCO, 240}, {Tipo.LOJA, 2000}, {Tipo.MERCADO, 160}, {Tipo.SHOPPING, 24},
			{Tipo.FEIRA, 120}, {Tipo.OFICINA, 160}, {Tipo.CONVENIENCIA, 120}, {Tipo.FARMACIA, 80}, {Tipo.POSTO, 80}};

	/** A amostra grande, prédio a prédio, com o tipo (nada guardado). */
	static void grande(java.util.function.BiConsumer<Tipo, Visto> f) {
		for (Object[] q : QUANTOS) {
			Tipo t = (Tipo) q[0];
			vistos(t, (Integer) q[1], 1, x -> f.accept(t, x));
		}
	}

	// ================================================================================================= as digitais e o limite

	@Test
	void naRegraDeAntesAsDigitaisDoMain() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<Tipo, Long> d = RegraDa3D.naRegraDeAntes(() -> DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra()));
		StringBuilder s = new StringBuilder();
		for (Tipo t : InterioresTest.TIPOS) {
			s.append(String.format(Locale.ROOT, "%s 0x%016XL ", t, d.get(t)));
		}
		long esqueleto = RegraDa3D.naRegraDeAntes(() -> digitalDoTipo(Tipo.ESQUELETO));
		long muro = RegraDa3D.naRegraDeAntes(() -> digitalDoTipo(Tipo.MURO));
		long terminal = RegraDa3D.naRegraDeAntes(() -> Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1)));
		long presidio = RegraDa3D.naRegraDeAntes(() -> Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2)));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes da 3D: %s; o esqueleto 0x%016XL, o muro 0x%016XL, o terminal 0x%016XL, o presídio 0x%016XL%n",
				s, esqueleto, muro, terminal, presidio);
		for (Tipo t : InterioresTest.TIPOS) {
			assertEquals(DO_MAIN.get(t), d.get(t), t + ": na regra de antes da 3D, a digital do main");
		}
		assertEquals(ESQUELETO_DO_MAIN, esqueleto, "o esqueleto na regra de antes da 3D");
		assertEquals(MURO_DO_MAIN, muro, "o muro na regra de antes da 3D");
		assertEquals(TERMINAL_DO_MAIN, terminal, "o terminal na regra de antes da 3D");
		assertEquals(PRESIDIO_DO_MAIN, presidio, "o presídio na regra de antes da 3D");
			return null;
		});
	}

	@Test
	void comA3DSoMudamOsLugaresDela() {
		Map<Tipo, Long> d = DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra());
		List<Tipo> mudaram = new ArrayList<>();
		for (Tipo t : InterioresTest.TIPOS) {
			if (!DO_MAIN.get(t).equals(d.get(t))) {
				mudaram.add(t);
				System.out.printf(Locale.ROOT, "[medida] com a 3D: %s 0x%016XL%n", t, d.get(t));
				assertTrue(DA_3D.contains(t), "a 3D mudou os móveis de " + t);
			}
		}
		System.out.println("[medida] com a 3D, mudaram " + mudaram);
		for (Tipo t : List.of(Tipo.CASA, Tipo.SOBRADO, Tipo.LOJA, Tipo.ESCOLA, Tipo.PRACA, Tipo.BANCO, Tipo.MERCADO)) {
			assertTrue(mudaram.contains(t), "a 3D não mudou " + t);
		}
		assertTrue(digitalDoTipo(Tipo.ESQUELETO) != ESQUELETO_DO_MAIN && digitalDoTipo(Tipo.MURO) != MURO_DO_MAIN, "a 3D não mudou o esqueleto e o muro");
	}

	/** A chave de um móvel no lugar (o lugar e o móvel: o de parede divide a célula com o do chão). */
	private static String chave(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia();
	}

	/**
	 * O LIMITE: nos cômodos que a 3D não refaz (os de antes que seguem com o ambiente de antes), todo móvel de antes continua no lugar (o mesmo
	 * móvel, o mesmo rumo), menos as trocas da 3D (o parquinho quebrado e virado, as geladeiras e o balcão dos cantos do mercado, a
	 * churrasqueira da churrascaria, o berço da 1D na casa do quarto do bebê); e o que é novo nesses cômodos é da 3D.
	 */
	@Test
	void oLimiteNosComodosQueA3DNaoRefaz() {
		// a 4S (13/11/2026) põe peças no pós-passe dos cômodos que a 3D não refaz (a cadeira de pressão da farmácia, o corrimão, o abrigo):
		// esta prova é na regra de antes dela (a da 4S é o Frente4STest)
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		int conferidos = 0;
		int novos = 0;
		Map<Mobilia, Integer> trocas = new TreeMap<>();
		for (Tipo t : List.of(Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.LOJA, Tipo.MERCADO, Tipo.ESCOLA, Tipo.PRACA, Tipo.PARQUE, Tipo.BANCO,
				Tipo.SHOPPING, Tipo.FEIRA, Tipo.OFICINA, Tipo.CONVENIENCIA, Tipo.FARMACIA, Tipo.POSTO, Tipo.HOSPITAL, Tipo.DELEGACIA, Tipo.BOMBEIROS,
				Tipo.IGREJA, Tipo.TORRE)) {
			SplittableRandom r = new SplittableRandom(0x3D_11_2026L ^ t.ordinal());
			int n = t == Tipo.TORRE || t == Tipo.HOSPITAL || t == Tipo.EDIFICIO || t == Tipo.SHOPPING ? 12 : 60;
			for (int k = 0; k < n; k++) {
				Predio p = predioDa3D(t, r);
				Volume vAntes = RegraDa3D.naRegraDeAntes(() -> Arquiteto.projetar(p, List.of()));
				Interiores.Mobiliado antes = RegraDa3D.naRegraDeAntes(() -> Interiores.mobiliado(p, vAntes));
				List<Comodo> cAntes = RegraDa3D.naRegraDeAntes(() -> Interiores.comodos(p, vAntes));
				Volume v = Arquiteto.projetar(p, List.of());
				Interiores.Mobiliado hoje = Interiores.mobiliado(p, v);
				Visto vh = new Visto(p, v, Interiores.comodos(p, v), hoje);
				// os cômodos de antes seguem na mesma ordem no começo da lista (os pedaços ao ar da 3D vão no fim)
				for (int c = 0; c < cAntes.size(); c++) {
					assertTrue(c < vh.comodos().size() && java.util.Arrays.equals(cAntes.get(c).celulas, vh.comodos().get(c).celulas)
							&& cAntes.get(c).y == vh.comodos().get(c).y, t + ": o cômodo " + c + " de antes mudou");
				}
				Set<String> deHoje = new HashSet<>();
				for (Interiores.Movel m : hoje.moveis()) {
					deHoje.add(chave(m));
				}
				Set<String> deAntes = new HashSet<>();
				Visto va = new Visto(p, vAntes, cAntes, antes);
				for (Interiores.Movel m : antes.moveis()) {
					deAntes.add(chave(m));
					int c = va.comodo(m);
					boolean refeito = c >= 0 && hoje.ambientes().get(c) != antes.ambientes().get(c);
					if (refeito || deHoje.contains(chave(m))) {
						conferidos += refeito ? 0 : 1;
						continue;
					}
					assertTrue(TROCADOS.contains(m.mobilia()) || t == Tipo.MURO || t == Tipo.ESQUELETO, t + ": o móvel de antes saiu de um cômodo que a 3D não refaz: " + m);
					trocas.merge(m.mobilia(), 1, Integer::sum);
				}
				for (Interiores.Movel m : hoje.moveis()) {
					if (deAntes.contains(chave(m))) {
						continue;
					}
					int c = vh.comodo(m);
					boolean da3D = c >= cAntes.size() || c >= 0 && hoje.ambientes().get(c) != antes.ambientes().get(c);
					if (!da3D) {
						assertTrue(NOVOS.contains(m.mobilia()) || TROCADOS.contains(m.mobilia()), t + ": o novo num cômodo que a 3D não refaz não é dela: " + m);
						novos++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 3D: %d móveis de antes no lugar nos cômodos que ela não refaz, %d novos dela neles, as trocas %s%n",
				conferidos, novos, trocas);
		assertTrue(conferidos > 10000 && novos > 0, "a amostra do limite é pequena");
			return null;
		});
	}

	// ================================================================================================= as frequências e os mínimos

	@Test
	void asFrequenciasMedidas() {
		// as caras novas (a fração das lojas que viram padaria, açougue e material de construção), o quarto de criança (a fração das casas e dos
		// sobrados com 2 quartos de 6 ou mais), os pedaços ao ar (o quintal vazio, 40 a 60%) e o que vai em cada lugar
		int[] n = new int[4];
		Map<Ambiente, Integer> caras = new EnumMap<>(Ambiente.class);
		Map<Ambiente, int[]> aoAr = new EnumMap<>(Ambiente.class);
		Map<String, Integer> itens = new TreeMap<>();
		Map<String, Integer> lugares = new TreeMap<>();
		// por prédio (a obra parada, o muro, a casa, a praça, a escola, o banco): a fração dos prédios do tipo com cada bloco novo; e a casa
		// com o quintal todo vazio (todos os pedaços dele)
		Map<String, int[]> porPredio = new TreeMap<>();
		int[] casas = new int[2];
		grande((t, x) -> {
			if (EnumSet.of(Tipo.ESQUELETO, Tipo.MURO, Tipo.CASA, Tipo.SOBRADO, Tipo.PRACA, Tipo.PARQUE, Tipo.ESCOLA, Tipo.BANCO).contains(t)) {
				Set<Mobilia> tem = EnumSet.noneOf(Mobilia.class);
				for (Interiores.Movel m : x.mob().moveis()) {
					tem.add(m.mobilia());
				}
				for (Mobilia m : NOVOS) {
					int[] c = porPredio.computeIfAbsent(t + " com " + m, q -> new int[2]);
					c[1]++;
					c[0] += tem.contains(m) ? 1 : 0;
				}
			}
			if (t == Tipo.CASA || t == Tipo.SOBRADO) {
				boolean quintal = false;
				boolean vazio = true;
				for (int k = 0; k < x.comodos().size(); k++) {
					if (x.ambiente(k) != Ambiente.QUINTAL) {
						continue;
					}
					quintal = true;
					for (Interiores.Movel m : x.mob().moveis()) {
						vazio &= x.comodo(m) != k;
					}
				}
				if (quintal) {
					casas[0]++;
					casas[1] += vazio ? 1 : 0;
				}
			}
			if (t == Tipo.LOJA) {
				n[0]++;
				for (Ambiente a : x.mob().ambientes()) {
					if (a == Ambiente.PADARIA || a == Ambiente.ACOUGUE || a == Ambiente.MATERIAL_DE_CONSTRUCAO) {
						caras.merge(a, 1, Integer::sum);
					}
				}
			}
			if (t == Tipo.CASA || t == Tipo.SOBRADO) {
				int quartos = 0;
				for (int k = 0; k < x.comodos().size(); k++) {
					Ambiente a = x.ambiente(k);
					quartos += (a == Ambiente.QUARTO || a == Ambiente.QUARTO_DE_CRIANCA) && x.comodos().get(k).tamanho() >= 6 ? 1 : 0;
				}
				if (quartos >= 2) {
					n[1]++;
					n[2] += x.mob().ambientes().contains(Ambiente.QUARTO_DE_CRIANCA) ? 1 : 0;
				}
			}
			Map<Integer, Set<Mobilia>> porComodo = new HashMap<>();
			for (Interiores.Movel m : x.mob().moveis()) {
				porComodo.computeIfAbsent(x.comodo(m), k -> EnumSet.noneOf(Mobilia.class)).add(m.mobilia());
			}
			for (int k = 0; k < x.comodos().size(); k++) {
				Ambiente a = x.ambiente(k);
				lugares.merge(a.name(), 1, Integer::sum);
				Set<Mobilia> tem = porComodo.getOrDefault(k, Set.of());
				for (Mobilia m : tem) {
					itens.merge(a.name() + "/" + m.name(), 1, Integer::sum);
				}
				if (a.aoArDa3D()) {
					int[] c = aoAr.computeIfAbsent(a, q -> new int[2]);
					c[0]++;
					c[1] += tem.isEmpty() ? 1 : 0;
				}
			}
		});
		for (Map.Entry<String, int[]> e : porPredio.entrySet()) {
			if (e.getValue()[0] > 0) {
				System.out.printf(Locale.ROOT, "[medida]   por prédio: %s em %d de %d (%.1f%%)%n", e.getKey(), e.getValue()[0], e.getValue()[1],
						100.0 * e.getValue()[0] / e.getValue()[1]);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as casas com o quintal todo vazio: %d de %d (%.1f%%)%n", casas[1], casas[0], 100.0 * casas[1] / casas[0]);
		int comCara = caras.values().stream().mapToInt(Integer::intValue).sum();
		System.out.printf(Locale.ROOT, "[medida] as caras novas: %d de %d lojas (%.1f%%): %s%n", comCara, n[0], 100.0 * comCara / n[0], caras);
		System.out.printf(Locale.ROOT, "[medida] o quarto de criança: %d de %d casas de 2 quartos (%.1f%%)%n", n[2], n[1], 100.0 * n[2] / n[1]);
		for (Map.Entry<Ambiente, int[]> e : aoAr.entrySet()) {
			System.out.printf(Locale.ROOT, "[medida] o ao ar %s: %d pedaços, %d vazios (%.0f%%)%n", e.getKey(), e.getValue()[0], e.getValue()[1],
					100.0 * e.getValue()[1] / e.getValue()[0]);
		}
		// cada item novo nos lugares dele: a fração dos cômodos daquele ambiente que o têm; nenhum acima de 80%
		List<String> altos = new ArrayList<>();
		for (Map.Entry<String, Integer> e : itens.entrySet()) {
			String[] am = e.getKey().split("/");
			if (!NOVOS.contains(Mobilia.valueOf(am[1]))) {
				continue;
			}
			int l = lugares.get(am[0]);
			double f = (double) e.getValue() / l;
			System.out.printf(Locale.ROOT, "[medida]   %s em %d de %d %s (%.1f%%)%n", am[1], e.getValue(), l, am[0], 100 * f);
			if (f > 0.8 && l >= 20) {
				altos.add(e.getKey() + " " + Math.round(100 * f) + "%");
			}
		}
		assertTrue(comCara > 0.08 * n[0] && comCara < 0.16 * n[0], "as caras novas fora de 12%: " + comCara + " de " + n[0]);
		assertEquals(3, caras.size(), "uma cara nova sem nenhuma loja: " + caras);
		assertTrue(n[2] > 0.17 * n[1] && n[2] < 0.33 * n[1], "o quarto de criança fora de 25%");
		int[] quintal = aoAr.get(Ambiente.QUINTAL);
		assertTrue(quintal != null && quintal[1] >= 0.4 * quintal[0] && quintal[1] <= 0.6 * quintal[0], "o quintal vazio fora de 40 a 60%");
		assertTrue(casas[1] >= 0.4 * casas[0] && casas[1] <= 0.6 * casas[0], "a casa com o quintal todo vazio fora de 40 a 60%");
		assertTrue(altos.isEmpty(), "acima de 80%: " + altos);
	}

	/**
	 * O BERÇO DA CASA com o quarto de criança: um por casa (o da 1D no quarto do casal ou no maior; o da 3D no quarto do bebê; nunca os dois),
	 * só no quarto e no quarto de criança, na faixa da 1D (20 a 35% das casas de dois quartos, contando o de criança) mais o do bebê.
	 */
	@Test
	void oBercoDaCasaComOQuartoDeCrianca() {
		int[] n = new int[3];
		List<String> ruins = new ArrayList<>();
		grande((t, x) -> {
			if (t != Tipo.CASA && t != Tipo.SOBRADO && t != Tipo.EDIFICIO) {
				return;
			}
			Map<Integer, int[]> porCasa = new HashMap<>();
			for (int c = 0; c < x.comodos().size(); c++) {
				int[] casa = porCasa.computeIfAbsent(t == Tipo.EDIFICIO ? x.comodos().get(c).y : 0, y -> new int[3]);
				Ambiente a = x.ambiente(c);
				casa[0] += a == Ambiente.QUARTO || a == Ambiente.QUARTO_DE_CRIANCA ? 1 : 0;
			}
			for (Interiores.Movel m : x.mob().moveis()) {
				if (m.mobilia() != Mobilia.BERCO) {
					continue;
				}
				int c = x.comodo(m);
				Ambiente a = x.ambiente(c);
				if (a != Ambiente.QUARTO && a != Ambiente.QUARTO_DE_CRIANCA) {
					ruins.add("o berço fora do quarto: " + a);
					continue;
				}
				int[] casa = porCasa.get(t == Tipo.EDIFICIO ? x.comodos().get(c).y : 0);
				casa[1]++;
				casa[2] += a == Ambiente.QUARTO_DE_CRIANCA ? 1 : 0;
			}
			for (int[] casa : porCasa.values()) {
				if (casa[1] > 1) {
					ruins.add("dois berços na mesma casa");
				}
				if (casa[0] >= 2) {
					n[0]++;
					n[1] += casa[1];
					n[2] += casa[2];
				}
			}
		});
		double f = (double) n[1] / n[0];
		System.out.printf(Locale.ROOT, "[medida] o berço com a 3D: em %d de %d casas de dois quartos (%.1f%%), %d no quarto do bebê%n", n[1], n[0],
				100 * f, n[2]);
		assertTrue(ruins.isEmpty(), "o berço: " + ruins);
		assertTrue(f >= 0.20 && f <= 0.40 && n[2] > 0, "o berço fora da faixa com a 3D: " + f);
	}

	/** As escolas das cenas (a amostra das bandeirinhas, que são raríssimas). */
	static final int ESCOLAS_DAS_CENAS = 3000;

	/** A cena das bandeirinhas: no máximo uma por prédio; a fração das escolas com ela e o λ por caminhada. */
	@Test
	void aCenaFicaRaraEOCordaoVaiDeApoioAApoio() {
		int[] n = new int[5];
		List<String> ruins = new ArrayList<>();
		vistos(Tipo.ESCOLA, ESCOLAS_DAS_CENAS, 7, x -> {
			n[0]++;
			n[1] += x.mob().ambientes().contains(Ambiente.QUADRA) ? 1 : 0;
			if (x.mob().cena() != Interiores.Cena.BANDEIRINHAS) {
				for (Interiores.Movel m : x.mob().moveis()) {
					if (m.mobilia() == Mobilia.BANDEIRINHAS || m.mobilia() == Mobilia.LENHA_EMPILHADA) {
						ruins.add("as bandeirinhas fora da cena: " + m);
					}
				}
				return;
			}
			n[2]++;
			Predio p = x.p();
			Volume v = x.v();
			Set<Long> doAlto = new HashSet<>();
			for (Interiores.Movel m : x.mob().moveis()) {
				if (m.mobilia() != Mobilia.BANDEIRINHAS) {
					continue;
				}
				int lx = m.x() - p.x0();
				int ly = m.y() - p.piso();
				int lz = m.z() - p.z0();
				int c = x.comodo(m);
				if (x.ambiente(c) != Ambiente.QUADRA) {
					ruins.add("o cordão fora da quadra: " + m);
				}
				if (Praca3D.noChaoDoCordao(m.variante())) {
					if (v.em(lx, ly, lz).solida() || !v.em(lx, ly - 1, lz).solida()) {
						ruins.add("o embolado fora do chão: " + m);
					}
					continue;
				}
				if (v.em(lx, ly, lz).solida()) {
					ruins.add("o cordão dentro de algo: " + m);
				}
				if (m.variante() == Praca3D.PENDURADO) {
					if (!doAlto.contains(((long) lx << 32) ^ lz)) {
						ruins.add("o pendurado sem o pedaço do alto em cima: " + m);
					}
					n[4]++;
					continue;
				}
				if (m.variante() == Praca3D.PENDURADO_DO_ALTO) {
					doAlto.add(((long) lx << 32) ^ lz);
				}
				// a ponta (e o pendurado do alto) encosta no apoio: o lado oeste do modelo (o rumo + 3) é o apoio, no y do cordão
				int q = m.variante() % 6;
				if (q == Praca3D.PONTA || m.variante() == Praca3D.PENDURADO_DO_ALTO) {
					int lado = (m.rumo() + 3) & 3;
					if (!Praca3D.apoio(v.em(lx + Comodos.DX[lado], ly, lz + Comodos.DZ[lado]))) {
						ruins.add("a ponta do cordão sem o apoio: " + m);
					}
				}
				n[3]++;
			}
		});
		// a caminhada de 10 km: ~1,8 escola por caminhada (as escolas das vilas e das metrópoles a até 64 blocos do caminho; ⚑ estimativa do
		// agente, a partir do estudo da repetição) — o λ é a fração das escolas com a cena vezes isso
		double fracao = (double) n[2] / n[0];
		double lambda = fracao * 1.8;
		System.out.printf(Locale.ROOT, "[medida] as bandeirinhas: %d cenas em %d escolas (%d com a quadra; %.2f%%), %d pedaços do cordão, %d pendurados; λ ≈ %.3f por caminhada%n",
				n[2], n[0], n[1], 100 * fracao, n[3], n[4], lambda);
		assertTrue(ruins.isEmpty(), "o cordão: " + ruins.subList(0, Math.min(10, ruins.size())));
		assertTrue(n[2] > 0 && n[3] > 0, "a cena não apareceu na amostra");
		assertTrue(lambda <= 0.5, "as bandeirinhas não ficaram raras: λ " + lambda);
	}

	/** Os MÍNIMOS: cada bloco novo e cada variante dele na amostra (a grande e a das cenas), e cada lugar do ONDE da 3D com o item. */
	@Test
	void osMinimosNaoTemZero() {
		Map<Mobilia, int[]> variantes = new EnumMap<>(Mobilia.class);
		Map<Mobilia, Set<Ambiente>> onde = new EnumMap<>(Mobilia.class);
		Map<Ambiente, Integer> lugares = new EnumMap<>(Ambiente.class);
		java.util.function.Consumer<Visto> contar = x -> {
			for (Ambiente a : x.mob().ambientes()) {
				lugares.merge(a, 1, Integer::sum);
			}
			for (Interiores.Movel m : x.mob().moveis()) {
				Mobilia mo = m.mobilia();
				if (!NOVOS.contains(mo) && mo != Mobilia.CAMA_DE_SOLTEIRO && mo != Mobilia.BALANCO && mo != Mobilia.ESCORREGADOR && mo != Mobilia.GANGORRA) {
					continue;
				}
				variantes.computeIfAbsent(mo, q -> new int[16])[m.variante()]++;
				onde.computeIfAbsent(mo, q -> EnumSet.noneOf(Ambiente.class)).add(x.ambiente(x.comodo(m)));
			}
		};
		grande((t, x) -> contar.accept(x));
		vistos(Tipo.ESCOLA, ESCOLAS_DAS_CENAS, 7, contar);
		// e mais edifícios: a área de serviço da 1D (o armário aéreo nela) só nasce nos apartamentos, e rara
		vistos(Tipo.EDIFICIO, 400, 9, contar);
		List<String> zeros = new ArrayList<>();
		for (Mobilia m : NOVOS) {
			int[] v = variantes.get(m);
			System.out.printf(Locale.ROOT, "[medida] %s: as variantes %s; em %s%n", m, v == null ? "[]" : java.util.Arrays.toString(v), onde.get(m));
			for (int k = 0; k < m.variantes(); k++) {
				if (v == null || v[k] == 0) {
					zeros.add(m + " " + k);
				}
			}
		}
		for (Mobilia m : List.of(Mobilia.CAMA_DE_SOLTEIRO, Mobilia.BALANCO, Mobilia.ESCORREGADOR, Mobilia.GANGORRA)) {
			int[] v = variantes.get(m);
			System.out.printf(Locale.ROOT, "[medida] %s (as de hoje com as novas): %s%n", m, v == null ? "[]" : java.util.Arrays.toString(v));
			for (int k = 1; k < m.variantes(); k++) {
				if (v == null || v[k] == 0) {
					zeros.add(m + " " + k);
				}
			}
		}
		// cada lugar do ONDE da 3D (o comércio, a casa, a obra, a praça) com o item
		for (Map.Entry<Mobilia, Set<Ambiente>> e : Interiores3D.onde().entrySet()) {
			if (!NOVOS.contains(e.getKey())) {
				continue;
			}
			for (Ambiente a : e.getValue()) {
				if (!onde.getOrDefault(e.getKey(), Set.of()).contains(a)) {
					zeros.add(e.getKey() + " em " + a + " (" + lugares.getOrDefault(a, 0) + " lugares)");
				}
			}
		}
		// e nenhum fora da tabela (a complementaridade)
		for (Map.Entry<Mobilia, Set<Ambiente>> e : onde.entrySet()) {
			Set<Ambiente> pode = Interiores.ONDE_DA_PARTE_3.get(e.getKey());
			if (pode == null) {
				continue;
			}
			for (Ambiente a : e.getValue()) {
				assertTrue(pode.contains(a), e.getKey() + " fora da tabela dele: em " + a);
			}
		}
		assertTrue(zeros.isEmpty(), "os zeros da medida: " + zeros);
	}

	// ================================================================================================= a regra do mundo

	/** A regra do mundo do móvel da 3D no Volume (o Mobiliar): vazio se aceita, ou o motivo. */
	static String recusa(Predio p, Volume v, Interiores.Movel m) {
		int lx = m.x() - p.x0();
		int ly = m.y() - p.piso();
		int lz = m.z() - p.z0();
		if (m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante())) {
			// o armário aéreo: o ar no bloco de cima e a parede de verdade atrás dele
			return !v.em(lx, ly + 1, lz).solida() && Comodos.encostavel(v.em(lx - Comodos.DX[m.rumo()], ly + 1, lz - Comodos.DZ[m.rumo()])) ? ""
					: "o de parede sem a parede atrás";
		}
		if (m.mobilia() == Mobilia.BANDEIRINHAS && !Praca3D.noChaoDoCordao(m.variante())) {
			return !v.em(lx, ly, lz).solida() ? "" : "o cordão dentro de algo";
		}
		if (v.em(lx, ly, lz).solida() || !v.em(lx, ly - 1, lz).solida()) {
			return "o do chão fora do ar ou sem o piso";
		}
		if (m.mobilia().precisaDoDeCima() && v.em(lx, ly + 1, lz).solida()) {
			return "o alto debaixo de algo";
		}
		if (m.mobilia() == Mobilia.REDE_DE_DORMIR && (m.variante() == 0 || m.variante() == 3 || m.variante() == 5)) {
			// a ponta da rede: o gancho no bloco de cima, do lado oeste do modelo (o rumo + 3)
			int lado = (m.rumo() + 3) & 3;
			if (!Casa3D.gancho(v.em(lx + Comodos.DX[lado], ly + 1, lz + Comodos.DZ[lado]))) {
				return "a ponta da rede sem o gancho";
			}
		}
		if (m.mobilia() == Mobilia.CARRINHO_DE_MAO && m.variante() == 4) {
			// o encostado: a parede atrás (as alças nela)
			int atras = (m.rumo() + 2) & 3;
			if (!Comodos.encostavel(v.em(lx + Comodos.DX[atras], ly, lz + Comodos.DZ[atras]))
					&& !Comodos.encostavel(v.em(lx + Comodos.DX[atras], ly + 1, lz + Comodos.DZ[atras]))) {
				return "o carrinho encostado sem a parede";
			}
		}
		if (m.mobilia() == Mobilia.MANEQUIM_DESMONTADO && m.variante() >= 7) {
			// o caído contra o vidro: a vidraça na frente
			if (!Comodos.vidro(v.em(lx + Comodos.DX[m.rumo()], ly, lz + Comodos.DZ[m.rumo()]))
					&& !Comodos.vidro(v.em(lx + Comodos.DX[m.rumo()], ly + 1, lz + Comodos.DZ[m.rumo()]))) {
				return "o manequim caído sem a vidraça";
			}
		}
		return "";
	}

	@Test
	void aContaPassaPelaRegraDoMundo() {
		Map<String, int[]> conta = new TreeMap<>();
		List<String> recusados = new ArrayList<>();
		grande((t, x) -> {
			Predio p = x.p();
			Volume v = x.v();
			InterioresTest.conferir(p, v, x.mob().moveis(), new EnumMap<>(Ambiente.class));
			for (Interiores.Movel m : x.mob().moveis()) {
				if (!NOVOS.contains(m.mobilia())) {
					continue;
				}
				int[] c = conta.computeIfAbsent(m.mobilia().name(), q -> new int[2]);
				c[0]++;
				String r = recusa(p, v, m);
				if (r.isEmpty()) {
					c[1]++;
				} else {
					recusados.add(r + ": " + m + " em " + t);
				}
			}
		});
		StringBuilder t = new StringBuilder();
		for (Map.Entry<String, int[]> e : conta.entrySet()) {
			t.append(String.format(Locale.ROOT, " %s %d/%d", e.getKey(), e.getValue()[1], e.getValue()[0]));
		}
		System.out.println("[medida] a regra do mundo na conta da 3D (aceitos/postos):" + t);
		assertTrue(recusados.isEmpty(), "a regra do mundo recusa: " + recusados.subList(0, Math.min(10, recusados.size())));
		assertTrue(conta.size() >= 15, "poucos blocos novos na amostra: " + conta.keySet());
	}

	/**
	 * O CARRINHO DE MÃO NO ATERRO (o "onde" à parte da linha carrinho_de_mao): na frente de trabalho dos aterros do mundo de teste 11, só nas
	 * colunas que ficam sem o lixo (o lixo de antes não anda), na chance do Obra3D; na regra de antes, nenhum.
	 */
	@Test
	void oCarrinhoDeMaoNoAterro() {
		com.devilsden.ruinas.estrada.Rodovias r = LixoNasRuasTest.mundo();
		int[] n = new int[4];
		for (int[] f : com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(r).frentesDeTrabalho(-24000, -24000, 24000, 24000)) {
			n[0]++;
			for (int x = f[0]; x <= f[2]; x++) {
				for (int z = f[1]; z <= f[3]; z++) {
					n[1]++;
					boolean semLixo = LixoNasRuas.dado(x, z, LixoNasRuas.C_FRENTE) >= 0.22;
					n[2] += semLixo && Obra3D.carrinhoNoAterro(x, z) ? 1 : 0;
					int xx = x;
					int zz = z;
					n[3] += semLixo && RegraDa3D.naRegraDeAntes(() -> Obra3D.carrinhoNoAterro(xx, zz)) ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o carrinho de mão no aterro: %d frentes de trabalho, %d colunas, %d carrinhos (%.2f por frente); na regra de antes, %d%n",
				n[0], n[1], n[2], (double) n[2] / Math.max(1, n[0]), n[3]);
		assertTrue(n[0] > 0 && n[2] > 0, "nenhum carrinho de mão nas frentes de trabalho");
		assertEquals(0, n[3], "o carrinho no aterro na regra de antes");
	}

	/** O CUSTO: a conta do prédio mobiliado com a 3D e sem ela (os mesmos prédios), a média por prédio. */
	@Test
	void oCustoDaConta() {
		List<Predio> l = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(0x3DC0_57L);
		for (Tipo t : List.of(Tipo.CASA, Tipo.SOBRADO, Tipo.LOJA, Tipo.ESCOLA, Tipo.PRACA, Tipo.MERCADO, Tipo.BANCO, Tipo.ESQUELETO, Tipo.MURO)) {
			for (int k = 0; k < 40; k++) {
				l.add(predioDa3D(t, r));
			}
		}
		for (int volta = 0; volta < 2; volta++) {
			long a0 = System.nanoTime();
			for (Predio p : l) {
				RegraDa3D.naRegraDeAntes(() -> Interiores.mobiliado(p, Arquiteto.projetar(p, List.of())));
			}
			long a1 = System.nanoTime();
			for (Predio p : l) {
				Interiores.mobiliado(p, Arquiteto.projetar(p, List.of()));
			}
			long a2 = System.nanoTime();
			double antes = (a1 - a0) / 1e6 / l.size();
			double hoje = (a2 - a1) / 1e6 / l.size();
			// só a medida (nenhum teste novo afirma tempo: a máquina carregada mente)
			System.out.printf(Locale.ROOT, "[medida] o custo (volta %d): %.2f ms por prédio sem a 3D, %.2f com ela (%+.0f%%)%n", volta, antes, hoje,
					100 * (hoje / antes - 1));
		}
	}
}
