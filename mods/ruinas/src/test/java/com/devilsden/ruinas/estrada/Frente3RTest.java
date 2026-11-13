package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDaRua3R;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Borracharias;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Obras3R;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.RegraDa3R;
import com.devilsden.ruinas.cidade.RegraDasRespostas;
import com.devilsden.ruinas.cidade.Varandas3D;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A FRENTE 3R (a decoração parte 3, a onda 3, 31/10/2026): as 10 linhas, cada uma no lugar dela, com a raridade medida e o mínimo do que
 * define cada variante (um zero é defeito), e a prova do limite: na regra de antes (RegraDa3R), nada da 3R; com ela, nos desenhos só mudam
 * o esqueleto (o andaime), o muro (o tapume), a praça e o parque (o coreto), célula a célula. O mundo 11 no chão de relevo (o
 * HashDeAntes.comTudo), as 5 cidades do hash e mais vilas e metrópoles; as rodovias entre elas. Nenhuma checagem é de tempo (o custo sai no
 * texto).
 */
class Frente3RTest {
	/** A digital dos 300 desenhos do hash com a 3R (a do HidrantesTest com a 2R, mais o andaime, o tapume e o coreto). */
	static final long DIGITAL_DOS_DESENHOS_COM_A_3R = 0x304AD94AE1E4A9B1L;

	private static Rodovias mundo;
	private static List<Povoado> cidades;
	private static List<Trecho> rodovias;

	/** Solta o mundo das 137 cidades no fim da classe: a suíte das Ruínas roda num executor só (1.536 MB), e o mundo guardado faltou
	 * no fim dela (o build de 31/10/2026 15:55 caiu sem memória). */
	@AfterAll
	static synchronized void soltar() {
		mundo = null;
		cidades = null;
		rodovias = null;
	}

	static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = HashDeAntes.comTudo();
			cidades = new ArrayList<>(HashDeAntes.cidades(mundo));
			Povoados p = mundo.povoados();
			for (int cx = 0; cx < 48 && cidades.size() < 125; cx++) {
				for (int cz = 0; cz < 48 && cidades.size() < 125; cz++) {
					Povoado v = p.noDaCelula(cx, cz);
					if (v != null && v.tipo() == Povoados.Tipo.VILA && !cidades.contains(v)) {
						cidades.add(v);
					}
				}
			}
			for (int cx = 0; cx < 16 && cidades.size() < 137; cx++) {
				for (int cz = 0; cz < 16 && cidades.size() < 137; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null && !cidades.contains(m) && !HashDeAntes.temQueda(p, m)) {
						cidades.add(m);
					}
				}
			}
			Set<Long> vistas = new HashSet<>();
			rodovias = new ArrayList<>();
			for (Povoado c : cidades) {
				for (Trecho t : mundo.rodoviasDaCidade(c)) {
					if (!t.rua() && !t.ferrovia() && vistas.add(t.semente())) {
						rodovias.add(t);
					}
				}
			}
		}
		return mundo;
	}

	static Planta planta(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
	}

	static double km() {
		double m = 0;
		for (Trecho t : rodovias) {
			m += t.comprimento();
		}
		return m / 1000;
	}

	// ============================================================================================ a regra de antes e o limite
	@Test
	void naRegraDeAntesNadaDa3RNasce() {
		Rodovias r = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(r);
		RegraDa3R.naRegraDeAntes(() -> {
			for (Povoado c : cs) {
				Rua3R.Cidade rc = Rua3R.daCidade(r, c);
				assertTrue(rc.pecas().isEmpty() && rc.fitas().isEmpty() && rc.pontos().isEmpty() && rc.aneis().isEmpty(), "a rua da 3R na regra de antes");
				assertTrue(r.bloqueios(c).barricadas().isEmpty(), "a barricada na regra de antes");
				for (PontosDeColeta.Ponto q : PontosDeColeta.plano(r, c).pontos()) {
					assertTrue(q.tipo() != PontosDeColeta.Tipo.ENTULHO, "a caçamba de entulho na regra de antes");
				}
				for (Predio p : planta(r, c).predios()) {
					assertTrue(p.tipo() != Predio.Tipo.PRACA || p.andares() == 0, "a praça marcada com o coreto na regra de antes");
					Volume v = Arquiteto.projetar(p, List.of());
					assertEquals(0, Obras3R.pecas(v), "uma peça da 3R no desenho de " + p.tipo() + " na regra de antes");
					assertTrue(v.colados().isEmpty(), "um cartaz colado na regra de antes");
					assertFalse(Obras3R.portaLacrada(p), "a porta lacrada na regra de antes");
				}
				for (Trecho t : r.rodoviasDaCidade(c)) {
					if (!t.rua() && !t.ferrovia()) {
						for (Predio p : r.plantaDaRodovia(t).predios()) {
							assertTrue(p.tipo() != Predio.Tipo.BORRACHARIA, "a borracharia na regra de antes");
						}
						assertTrue(Rua3R.daRodovia(r, t).pecas().isEmpty(), "a cruz na regra de antes");
						assertTrue(Defensas.amassadas(r, t).isEmpty(), "a defensa na regra de antes");
					}
				}
			}
			return null;
		});
	}

	/**
	 * O LIMITE nos desenhos: os mesmos prédios com e sem a 3R (cada regra no seu Rodovias), célula a célula: só o esqueleto (as células do
	 * andaime), o muro (as do tapume) e a praça e o parque (o meio do coreto, a até 5 do centro) mudam; o resto igual. E a digital dos 300
	 * desenhos do hash com a 3R.
	 */
	@Test
	void soOsLugaresDa3RMudamNosDesenhos() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Rodovias com = HashDeAntes.comTudo();
		Rodovias sem = RegraDa3R.naRegraDeAntes(HashDeAntes::comTudo);
		List<Povoado> cs = HashDeAntes.cidades(com);
		Map<String, Integer> mudaram = new TreeMap<>();
		int iguais = 0;
		for (Povoado c : cs) {
			List<Predio> ps = planta(com, c).predios();
			List<Predio> psAntes = RegraDa3R.naRegraDeAntes(() -> planta(sem, c).predios());
			assertEquals(ps.size(), psAntes.size(), "a lista dos prédios mudou");
			for (int i = 0; i < ps.size(); i++) {
				Predio p = ps.get(i);
				Predio q = psAntes.get(i);
				assertEquals(q.tipo(), p.tipo());
				assertEquals(q.x0(), p.x0());
				assertEquals(q.z0(), p.z0());
				// os dois na regra de antes da varanda larga da 3D (05/11/2026: ela pula a coluna do cartaz colado da 3R; o limite dela é o
				// Varandas3DTest)
				Volume vc = Varandas3D.naRegraDeAntes(() -> Arquiteto.projetar(p, planta(com, c).explosoes()));
				Volume vs = Varandas3D.naRegraDeAntes(() -> RegraDa3R.naRegraDeAntes(() -> Arquiteto.projetar(q, planta(sem, c).explosoes())));
				int dif = 0;
				int cx = vc.largura / 2;
				int cz = vc.profundidade / 2;
				for (int y = 0; y < Math.max(vc.altura, vs.altura); y++) {
					for (int z = 0; z < vc.profundidade; z++) {
						for (int x = 0; x < vc.largura; x++) {
							if (vc.em(x, y, z) == vs.em(x, y, z)) {
								continue;
							}
							dif++;
							boolean doCoreto = (p.tipo() == Predio.Tipo.PRACA || p.tipo() == Predio.Tipo.PARQUE) && Math.abs(x - cx) <= 5 && Math.abs(z - cz) <= 5;
							boolean minha = Obras3R.pecas(soUma(vc, x, y, z)) > 0;
							assertTrue(doCoreto || minha && (p.tipo() == Predio.Tipo.ESQUELETO || p.tipo() == Predio.Tipo.MURO),
									"mudou fora do lugar da 3R: " + p.tipo() + " em " + x + "," + y + "," + z + ": " + vs.em(x, y, z) + " -> " + vc.em(x, y, z));
						}
					}
				}
				if (dif > 0) {
					mudaram.merge(p.tipo().name(), 1, Integer::sum);
				} else {
					iguais++;
				}
			}
		}
		System.out.println("[3R] o limite: mudaram " + mudaram + ", iguais " + iguais);
		assertTrue(iguais > 0 && !mudaram.isEmpty());
		// na regra de antes da varanda larga da 3D (05/11/2026: a casa muda de propósito; o Varandas3DTest)
		long digital = HashDeAntes.hash(Varandas3D.naRegraDeAntes(() -> HashDeAntes.desenhos(com, cs)));
		System.out.printf("[3R] a digital dos 300 desenhos com a 3R: 0x%016XL%n", digital);
		if (DIGITAL_DOS_DESENHOS_COM_A_3R != 0L) {
			assertEquals(DIGITAL_DOS_DESENHOS_COM_A_3R, digital, "os 300 desenhos com a 3R mudaram");
		}
			return null;
		});
	}

	private static Volume soUma(Volume v, int x, int y, int z) {
		Volume u = new Volume(1, 1, 1);
		u.por(0, 0, 0, v.em(x, y, z));
		return u;
	}

	// ============================================================================================ o andaime, o tapume, o coreto, o cartaz
	@Test
	void oAndaimeOTapumeOCoretoEOCartaz() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int esqueletos = 0;
		int comAndaime = 0;
		int muros = 0;
		int comTapume = 0;
		int tapumeComCartaz = 0;
		int pracas = 0;
		int comCoreto = 0;
		int parques = 0;
		int parquesComCoreto = 0;
		Map<String, int[]> cartaz = new TreeMap<>();
		Map<Integer, Integer> formas = new TreeMap<>();
		int rasgadosEmCima = 0;
		int delegacias = 0;
		int lacradas = 0;
		for (Povoado c : cidades) {
			Planta pl = planta(r, c);
			for (Predio p : pl.predios()) {
				if (p.tipo() == Predio.Tipo.DELEGACIA) {
					delegacias++;
					lacradas += Obras3R.portaLacrada(p) ? 1 : 0;
				}
				boolean olha = p.tipo() == Predio.Tipo.ESQUELETO || p.tipo() == Predio.Tipo.MURO || p.tipo() == Predio.Tipo.PRACA || p.tipo() == Predio.Tipo.PARQUE
						|| p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO;
				if (!olha) {
					continue;
				}
				Volume v = r.volume(p, pl.explosoes());
				if (p.tipo() == Predio.Tipo.ESQUELETO && p.andares() >= 2) {
					esqueletos++;
					Obras3R.JeitoDoAndaime j = Obras3R.andaime(p);
					if (j != null) {
						comAndaime++;
						conta.merge("andaime " + j, 1, Integer::sum);
						int telas = v.contar(Peca.ANDAIME_TELA) + v.contar(Peca.ANDAIME_FURADA);
						int tiras = v.contar(Peca.ANDAIME_TIRAS);
						int caidos = v.contar(Peca.ANDAIME_TUBOS_NO_CHAO) + v.contar(Peca.ANDAIME_PRANCHAS_NO_CHAO) + v.contar(Peca.ANDAIME_TELA_EMBOLADA);
						int quadros = v.contar(Peca.ANDAIME) + telas + tiras;
						assertTrue(quadros > 0, "o andaime sem quadro nenhum: " + j);
						// o que define cada jeito
						if (j == Obras3R.JeitoDoAndaime.DESABADO && caidos > 0) {
							conta.merge("andaime desabado com o caído no chão", 1, Integer::sum);
						}
						if (j == Obras3R.JeitoDoAndaime.TELA_EM_CIMA && tiras > 0 && telas > 0) {
							conta.merge("andaime com a tela só em cima e as tiras", 1, Integer::sum);
						}
						if (j == Obras3R.JeitoDoAndaime.SEM_TELA && telas == 0 && tiras == 0) {
							conta.merge("andaime sem a tela", 1, Integer::sum);
						}
						conta.merge("tela " + new String[] {"verde", "azul", "laranja"}[Obras3R.corDaTela(p.semente())], 1, Integer::sum);
					}
				}
				if (p.tipo() == Predio.Tipo.MURO) {
					muros++;
					if (v.contar(Peca.TAPUME) > 0) {
						comTapume++;
						for (int x = 0; x < v.largura; x++) {
							for (int z = 0; z < v.profundidade; z++) {
								if (v.em(x, 1, z) == Peca.TAPUME && Obras3R.cartazNoTapume(p.semente(), p.x0() + x, p.z0() + z) > 0) {
									tapumeComCartaz++;
									x = v.largura;
									break;
								}
							}
						}
					}
				}
				if (p.tipo() == Predio.Tipo.PRACA) {
					pracas++;
					if (p.andares() >= 1) {
						comCoreto++;
						assertTrue(v.contar(Peca.CORETO_PISO) > 0, "o coreto sem o piso");
						conta.merge("coreto " + Obras3R.estadoDoCoreto(p.semente()) + (p.andares() == 2 ? " de chapa" : " de telha"), 1, Integer::sum);
						coretoDefine(v, p, conta);
					}
				}
				if (p.tipo() == Predio.Tipo.PARQUE) {
					parques++;
					if (Obras3R.coretoNoParque(p)) {
						parquesComCoreto++;
						assertTrue(v.contar(Peca.CORETO_PISO) > 0, "o coreto do parque sem o piso");
						coretoDefine(v, p, conta);
					}
				}
				int[] cc = cartaz.computeIfAbsent(p.tipo().name(), k -> new int[2]);
				cc[0]++;
				if (!v.colados().isEmpty()) {
					cc[1]++;
				}
				for (Volume.Marca m : v.colados()) {
					int forma = m.valor() >> 5 & 7;
					formas.merge(forma, 1, Integer::sum);
					rasgadosEmCima += forma == BlocosDaRua3R.CARTAZ_RASGADO && m.y() > 1 ? 1 : 0;
					assertTrue(v.dentro(m.x(), m.y(), m.z()) && !v.em(m.x(), m.y(), m.z()).solida(), "o cartaz numa célula ocupada");
				}
			}
		}
		System.out.println("[3R] andaime " + comAndaime + "/" + esqueletos + ", tapume " + comTapume + "/" + muros + " (com cartaz " + tapumeComCartaz
				+ "), coreto na praça " + comCoreto + "/" + pracas + ", no parque " + parquesComCoreto + "/" + parques + ", porta lacrada " + lacradas + "/"
				+ delegacias);
		System.out.println("[3R] " + conta);
		StringBuilder t = new StringBuilder("[3R] o cartaz por tipo (com/todos):");
		cartaz.forEach((k, v) -> t.append(' ').append(k).append(' ').append(v[1]).append('/').append(v[0]));
		System.out.println(t + "; as formas " + formas);
		// as raridades (⚑ a lista: 20 a 60% dos lugares de cada item)
		assertTrue(comAndaime >= esqueletos * 0.2 && comAndaime <= esqueletos * 0.6, "o andaime fora de 20 a 60% dos esqueletos");
		assertTrue(comTapume >= muros * 0.2 && comTapume <= muros * 0.6, "o tapume fora de 20 a 60% dos muros");
		assertTrue(comCoreto >= pracas * 0.2 && comCoreto <= pracas * 0.6, "o coreto fora de 20 a 60% das praças");
		assertTrue(parquesComCoreto > 0, "nenhum coreto no parque");
		assertTrue(tapumeComCartaz >= comTapume * 0.2 && tapumeComCartaz <= comTapume * 0.6, "o cartaz fora de 20 a 60% dos tapumes");
		assertTrue(lacradas > 0 && lacradas <= delegacias * 0.3, "a porta lacrada fora de (0, 30%] das delegacias");
		for (String tipo : new String[] {"MURO", "CASA"}) {
			int[] cc = cartaz.get(tipo);
			assertTrue(cc[1] >= cc[0] * 0.2 && cc[1] <= cc[0] * 0.6, "o cartaz fora de 20 a 60% de " + tipo + ": " + cc[1] + "/" + cc[0]);
		}
		for (int f = 0; f < 6; f++) {
			assertTrue(formas.getOrDefault(f, 0) > 0, "nenhum cartaz da forma " + f);
		}
		assertEquals(0, rasgadosEmCima, "o rasgado até a altura da mão fora da altura da mão");
		// o mínimo do que define cada variante
		for (String k : new String[] {"andaime desabado com o caído no chão", "andaime com a tela só em cima e as tiras", "andaime sem a tela",
				"coreto sem o telhado e as telhas no piso", "coreto meio desabado", "coreto faltando colunas", "coreto com a grade arrancada", "coreto de chapa",
				"coreto inteiro com o telhado"}) {
			assertTrue(conta.getOrDefault(k, 0) > 0, "nenhum " + k);
		}
	}

	/** O que define cada estado do coreto, contado no desenho pronto. */
	private static void coretoDefine(Volume v, Predio p, Map<String, Integer> conta) {
		int cx = v.largura / 2;
		int cz = v.profundidade / 2;
		int telhado = 0;
		int noPiso = 0;
		int colunas = 0;
		int tocos = 0;
		int grade = 0;
		int chapa = 0;
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				for (int y = 1; y < v.altura; y++) {
					Peca e = v.em(cx + dx, y, cz + dz);
					if (y >= 5 && (e == Peca.TELHA_N || e == Peca.TELHA_S || e == Peca.TELHA_L || e == Peca.TELHA_O || e == Peca.TELHA || e == Peca.TELHA_LAJE
							|| e == Peca.CHAPA)) {
						telhado++;
						chapa += e == Peca.CHAPA ? 1 : 0;
					}
					if (y == 2 && (e == Peca.TELHA_LAJE || e == Peca.ENTULHO_LAJE || e == Peca.CHAPA)) {
						noPiso++;
					}
					colunas += e == Peca.CORETO_COLUNA ? 1 : 0;
					tocos += e == Peca.CORETO_TOCO ? 1 : 0;
					grade += e == Peca.GRADE_X || e == Peca.GRADE_Z ? 1 : 0;
				}
			}
		}
		Obras3R.EstadoDoCoreto e = Obras3R.estadoDoCoreto(p.semente());
		if (e == Obras3R.EstadoDoCoreto.SEM_TELHADO && telhado == 0 && noPiso > 0) {
			conta.merge("coreto sem o telhado e as telhas no piso", 1, Integer::sum);
		}
		if (e == Obras3R.EstadoDoCoreto.MEIO_DESABADO && telhado > 0 && noPiso > 0) {
			conta.merge("coreto meio desabado", 1, Integer::sum);
		}
		if (e == Obras3R.EstadoDoCoreto.FALTANDO_COLUNAS && colunas < 8 * 2) {
			conta.merge("coreto faltando colunas", 1, Integer::sum);
		}
		if (e == Obras3R.EstadoDoCoreto.GRADE_ARRANCADA && grade < 12) {
			conta.merge("coreto com a grade arrancada", 1, Integer::sum);
		}
		if (chapa > 0) {
			conta.merge("coreto de chapa", 1, Integer::sum);
		}
		if (e == Obras3R.EstadoDoCoreto.INTEIRO && telhado > 20) {
			conta.merge("coreto inteiro com o telhado", 1, Integer::sum);
		}
		conta.merge("coreto tocos", tocos, Integer::sum);
	}

	// ============================================================================================ a rua: a fita, a barricada, o táxi, a caçamba
	@Test
	void aRuaDa3R() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int vilas = 0;
		int bloqueios = 0;
		int bloqueiosComFita = 0;
		int esqueletos = 0;
		int comCacamba = 0;
		int muros = 0;
		int murosComCacamba = 0;
		Map<Integer, Integer> estados = new TreeMap<>();
		double caminhadasNasVilas = 0;
		int barricadas = 0;
		long ms = 0;
		for (Povoado c : cidades) {
			boolean metropole = c.tipo() == Povoados.Tipo.METROPOLE;
			vilas += metropole ? 0 : 1;
			long t0 = System.nanoTime();
			Rua3R.Cidade rc = Rua3R.daCidade(r, c);
			ms += (System.nanoTime() - t0) / 1_000_000;
			rc.conta.forEach((k, v) -> conta.merge(k, v, Integer::sum));
			Bloqueios bq = r.bloqueios(c);
			bloqueios += bq.lista().size();
			Set<Long> comFita = new HashSet<>();
			for (Rua3R.Fita f : rc.fitas()) {
				for (Bloqueios.Bloqueio b : bq.lista()) {
					for (com.devilsden.ruinas.estrada.Sinalizacao.Bloco k : b.blocos()) {
						if (k.x() == f.ax() && k.z() == f.az()) {
							comFita.add(b.t().semente() ^ Double.doubleToLongBits(b.estacao()));
						}
					}
				}
			}
			bloqueiosComFita += comFita.size();
			for (Bloqueios.Barricada b : bq.barricadas()) {
				barricadas++;
				assertFalse(metropole, "a barricada na metrópole");
				assertTrue(bq.lista().isEmpty(), "a barricada na vila do bloqueio policial");
				conta.merge("barricada " + b.jeito(), 1, Integer::sum);
				assertFalse(b.pecas().isEmpty(), "a barricada sem peça");
				if (b.jeito() == Bloqueios.JeitoDaBarricada.CARROS) {
					assertFalse(b.carros().isEmpty(), "a barricada dos carros sem o lugar do carro");
				}
				if (b.jeito() == Bloqueios.JeitoDaBarricada.MOVEIS) {
					assertFalse(b.moveis().isEmpty(), "a barricada dos móveis sem o lugar dos móveis");
				}
				// as reservas da barricada estão nas do trecho (a Frota descarta o carro ali)
				assertTrue(bq.reservas(b.t()).containsAll(b.reservas()), "a reserva da barricada fora das do trecho");
			}
			for (Rua3R.PontoDeTaxi p : rc.pontos()) {
				if (p.tipo() == Rua3R.TipoDoPonto.TAXI) {
					// as vagas na pista junto do meio-fio e a guarita na calçada (o chão que a Estrada faz)
					Leito lg = Leito.em(List.of(p.t()), p.guaritaX(), p.guaritaZ());
					assertNotNull(lg);
					assertEquals(Leito.Faixa.CALCADA, lg.faixa(), "a guarita fora da calçada");
				}
			}
			for (Rua3R.Peca p : rc.pecas()) {
				if (p.coisa() == Rua3R.VAGA && !metropole && rc.pontos().stream().anyMatch(q -> q.tipo() == Rua3R.TipoDoPonto.MOTOTAXI)) {
					continue;
				}
				if (p.coisa() == Rua3R.VAGA) {
					Leito le = Leito.em(ruasPerto(r, c, p.x(), p.z()), p.x(), p.z());
					assertTrue(le != null && le.faixa() == Leito.Faixa.PISTA, "a vaga pintada fora da pista");
				}
			}
			for (PontosDeColeta.Ponto q : PontosDeColeta.plano(r, c).pontos()) {
				if (q.tipo() == PontosDeColeta.Tipo.ENTULHO) {
					estados.merge(q.estado(), 1, Integer::sum);
					conta.merge(q.naPista() ? "caçamba na pista" : "caçamba na calçada", 1, Integer::sum);
					assertEquals(6, PontosDeColeta.celulas(q).stream().filter(k -> k[2] >= 0).count());
				}
			}
			for (Predio p : planta(r, c).predios()) {
				boolean tem = false;
				for (PontosDeColeta.Ponto q : PontosDeColeta.plano(r, c).pontos()) {
					if (q.tipo() == PontosDeColeta.Tipo.ENTULHO && p.encosta(q.x(), q.z(), q.x(), q.z(), 6)) {
						tem = true;
					}
				}
				if (p.tipo() == Predio.Tipo.ESQUELETO) {
					esqueletos++;
					comCacamba += tem ? 1 : 0;
				} else if (p.tipo() == Predio.Tipo.MURO) {
					muros++;
					murosComCacamba += tem ? 1 : 0;
				}
			}
			// a caminhada de 10 km cruza ~1 vila a cada 2 km: a barricada por caminhada
			caminhadasNasVilas += metropole ? 0 : 1 / 5.0;
		}
		System.out.println("[3R] a rua: " + conta + "; bloqueios com fita " + bloqueiosComFita + "/" + bloqueios + "; caçamba no esqueleto " + comCacamba + "/"
				+ esqueletos + ", no muro " + murosComCacamba + "/" + muros + ", estados " + estados + "; barricadas " + barricadas + " em " + vilas
				+ " vilas; o plano das " + cidades.size() + " cidades em " + ms + " ms");
		assertTrue(bloqueiosComFita >= bloqueios * 0.2 && bloqueiosComFita <= bloqueios * 0.6, "a fita fora de 20 a 60% dos bloqueios");
		for (String k : new String[] {"fita no bloqueio, esticada", "fita no bloqueio, frouxa", "fita no bloqueio, partida", "fita no bloqueio, caída",
				"interdição, com a picape", "interdição, só os cavaletes", "táxi na frente do hospital", "táxi na rua da metrópole", "guarita inteira",
				"guarita sem a porta", "guarita tombada", "mototáxi na praça", "cartaz no poste", "caçamba na pista", "caçamba na calçada"}) {
			assertTrue(conta.getOrDefault(k, 0) > 0, "nenhum(a) " + k);
		}
		// o táxi da estação: só onde a estação de passageiros existe (a planta da estação; a amostra tem poucas: o Rua3RNasBuscasTest a acha no mundo)
		if (conta.getOrDefault("estação vista", 0) >= 6) {
			assertTrue(conta.getOrDefault("táxi na frente da estação", 0) > 0, "nenhum táxi na frente de " + conta.get("estação vista") + " estações");
		}
		assertTrue(barricadas > 0, "nenhuma barricada");
		assertTrue(barricadas / caminhadasNasVilas <= 0.5, "a barricada passa de λ 0,5 por caminhada");
		// a resposta do dono (01/11/2026): a caçamba sobe de 18% (291 de 1.579 na amostra) para ~20% dos esqueletos; o muro fica como está (7%)
		assertTrue(comCacamba >= esqueletos * 0.19 && comCacamba <= esqueletos * 0.22, "a caçamba fora de 19 a 22% dos esqueletos: " + comCacamba + " de "
				+ esqueletos);
		assertTrue(murosComCacamba >= muros * 0.03 && murosComCacamba <= muros * 0.2, "a caçamba fora da faixa nos muros");
		for (int e = 0; e < 5; e++) {
			assertTrue(estados.getOrDefault(e, 0) > 0, "nenhuma caçamba no estado " + e);
		}
	}

	/**
	 * A RESPOSTA DO DONO (01/11/2026; o conserto de 05/11/2026): a caçamba de entulho de 18% para ~20% dos esqueletos, o muro como está. O
	 * LIMITE, nas 70 primeiras cidades da amostra (as 5 do hash, as vilas e as metrópoles): na RegraDasRespostas de antes, os pontos de coleta
	 * de hoje; com ela, todos os pontos de antes iguais (a lixeira, a caçamba do comércio, a caçamba de entulho do esqueleto e a do muro) e só
	 * entram caçambas de entulho, cada uma na frente de um esqueleto; a rua da 3R (as peças, as fitas, os anéis e os pontos de táxi) só muda a
	 * até 4 blocos de uma caçamba nova (a 3R foge das células delas).
	 */
	@Test
	void aRespostaDoDonoSoAcrescentaCacambasNosEsqueletos() {
		Rodovias com = mundo();
		Rodovias sem = RegraDasRespostas.naRegraDeAntes(HashDeAntes::comTudo);
		int deAntes = 0;
		int novas = 0;
		int pecasIguais = 0;
		int pecasMudaram = 0;
		for (Povoado c : cidades.subList(0, Math.min(70, cidades.size()))) {
			List<PontosDeColeta.Ponto> antes = RegraDasRespostas.naRegraDeAntes(() -> PontosDeColeta.plano(sem, c).pontos());
			List<PontosDeColeta.Ponto> hoje = PontosDeColeta.plano(com, c).pontos();
			Set<PontosDeColeta.Ponto> h = new HashSet<>(hoje);
			for (PontosDeColeta.Ponto q : antes) {
				assertTrue(h.contains(q), "um ponto de coleta de antes mudou com a resposta: " + q);
				deAntes++;
			}
			Set<PontosDeColeta.Ponto> a = new HashSet<>(antes);
			List<PontosDeColeta.Ponto> asNovas = new ArrayList<>();
			for (PontosDeColeta.Ponto q : hoje) {
				if (a.contains(q)) {
					continue;
				}
				assertEquals(PontosDeColeta.Tipo.ENTULHO, q.tipo(), "um ponto novo que não é a caçamba de entulho: " + q);
				boolean doEsqueleto = false;
				for (Predio p : planta(com, c).predios()) {
					doEsqueleto |= p.tipo() == Predio.Tipo.ESQUELETO && p.encosta(q.x(), q.z(), q.x(), q.z(), 6);
				}
				assertTrue(doEsqueleto, "a caçamba nova longe de um esqueleto: " + q);
				asNovas.add(q);
				novas++;
			}
			// a rua da 3R: o que muda fica em volta de uma caçamba nova
			Rua3R.Cidade ra = RegraDasRespostas.naRegraDeAntes(() -> Rua3R.daCidade(sem, c));
			Rua3R.Cidade rh = Rua3R.daCidade(com, c);
			List<int[]> deAntesDaRua = new ArrayList<>();
			List<int[]> deHojeDaRua = new ArrayList<>();
			Set<String> chavesAntes = new HashSet<>();
			Set<String> chavesHoje = new HashSet<>();
			for (Rua3R.Peca p : ra.pecas()) {
				chavesAntes.add("peca " + p);
				deAntesDaRua.add(new int[] {p.x(), p.z()});
			}
			for (Rua3R.Peca p : rh.pecas()) {
				chavesHoje.add("peca " + p);
				deHojeDaRua.add(new int[] {p.x(), p.z()});
			}
			for (Rua3R.Fita f : ra.fitas()) {
				chavesAntes.add("fita " + f);
			}
			for (Rua3R.Fita f : rh.fitas()) {
				chavesHoje.add("fita " + f);
			}
			for (int[] k : ra.aneis()) {
				chavesAntes.add("anel " + java.util.Arrays.toString(k));
			}
			for (int[] k : rh.aneis()) {
				chavesHoje.add("anel " + java.util.Arrays.toString(k));
			}
			for (Rua3R.PontoDeTaxi p : ra.pontos()) {
				chavesAntes.add("taxi " + p.tipo() + " " + p.x() + " " + p.z() + " " + p.rumo() + " " + p.vagas() + " " + p.guaritaX() + " " + p.guaritaZ() + " "
						+ p.estadoDaGuarita());
			}
			for (Rua3R.PontoDeTaxi p : rh.pontos()) {
				chavesHoje.add("taxi " + p.tipo() + " " + p.x() + " " + p.z() + " " + p.rumo() + " " + p.vagas() + " " + p.guaritaX() + " " + p.guaritaZ() + " "
						+ p.estadoDaGuarita());
			}
			Set<String> sairam = new HashSet<>(chavesAntes);
			sairam.removeAll(chavesHoje);
			Set<String> entraram = new HashSet<>(chavesHoje);
			entraram.removeAll(chavesAntes);
			pecasIguais += chavesAntes.size() - sairam.size();
			pecasMudaram += sairam.size() + entraram.size();
			for (Rua3R.Peca p : ra.pecas()) {
				if (sairam.contains("peca " + p)) {
					assertTrue(pertoDeUma(asNovas, p.x(), p.z(), 4), "uma peça da 3R saiu longe das caçambas novas: " + p);
				}
			}
			for (Rua3R.Peca p : rh.pecas()) {
				if (entraram.contains("peca " + p)) {
					assertTrue(pertoDeUma(asNovas, p.x(), p.z(), 4), "uma peça da 3R entrou longe das caçambas novas: " + p);
				}
			}
			for (Rua3R.Fita f : ra.fitas()) {
				if (sairam.contains("fita " + f)) {
					assertTrue(pertoDeUma(asNovas, f.ax(), f.az(), 4) || pertoDeUma(asNovas, f.bx(), f.bz(), 4), "uma fita saiu longe das caçambas novas: " + f);
				}
			}
			for (Rua3R.Fita f : rh.fitas()) {
				if (entraram.contains("fita " + f)) {
					assertTrue(pertoDeUma(asNovas, f.ax(), f.az(), 4) || pertoDeUma(asNovas, f.bx(), f.bz(), 4), "uma fita entrou longe das caçambas novas: " + f);
				}
			}
			for (String k : sairam) {
				assertFalse(k.startsWith("taxi ") || k.startsWith("anel "), "um ponto de táxi ou um anel mudou com a resposta: " + k);
			}
			for (String k : entraram) {
				assertFalse(k.startsWith("taxi ") || k.startsWith("anel "), "um ponto de táxi ou um anel mudou com a resposta: " + k);
			}
		}
		System.out.println("[3R] a resposta do dono: " + novas + " caçambas novas nos esqueletos; " + deAntes + " pontos de coleta de antes iguais; a rua da 3R: "
				+ pecasIguais + " iguais, " + pecasMudaram + " mudaram (todas a até 4 blocos de uma caçamba nova)");
		assertTrue(novas > 0, "nenhuma caçamba nova com a resposta");
	}

	private static boolean pertoDeUma(List<PontosDeColeta.Ponto> l, int x, int z, int d) {
		for (PontosDeColeta.Ponto q : l) {
			for (int[] k : PontosDeColeta.celulas(q)) {
				if (Math.abs(k[0] - x) <= d && Math.abs(k[1] - z) <= d) {
					return true;
				}
			}
		}
		return false;
	}

	private static List<Trecho> ruasPerto(Rodovias r, Povoado c, int x, int z) {
		List<Trecho> l = new ArrayList<>();
		for (Trecho t : c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas()) {
			Povoados.Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
			if (q != null && Math.abs(q.lado()) < t.via().borda + 1 && q.estacao() >= 0 && q.estacao() <= t.comprimento()) {
				l.add(t);
			}
		}
		return l;
	}

	// ============================================================================================ a rodovia: a borracharia, a cruz, a defensa
	@Test
	void aRodoviaDa3R() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int borracharias = 0;
		int cruzes = 0;
		long ms = 0;
		for (Trecho t : rodovias) {
			List<Predio> ps = r.plantaDaRodovia(t).predios();
			List<Predio> postos = new ArrayList<>();
			for (Predio p : ps) {
				if (p.tipo() == Predio.Tipo.POSTO) {
					postos.add(p);
				}
			}
			for (Predio p : ps) {
				if (p.tipo() != Predio.Tipo.BORRACHARIA) {
					continue;
				}
				borracharias++;
				conta.merge("borracharia " + Borracharias.jeito(p.semente()), 1, Integer::sum);
				Povoados.Posicao pp = Povoados.posicao(t, (p.x0() + p.x1() + 1) / 2.0, (p.z0() + p.z1() + 1) / 2.0);
				for (Predio q : postos) {
					Povoados.Posicao pq = Povoados.posicao(t, (q.x0() + q.x1() + 1) / 2.0, (q.z0() + q.z1() + 1) / 2.0);
					assertTrue(Math.abs(pq.estacao() - pp.estacao()) >= Borracharias.LONGE - 1, "a borracharia perto de um posto");
				}
				// o chão perto do piso nos cantos (a conta do lugar) e o pneu-placa no desenho
				for (int[] k : new int[][] {{p.x0(), p.z0()}, {p.x1(), p.z1()}, {p.x0(), p.z1()}, {p.x1(), p.z0()}}) {
					assertTrue(Math.abs(r.greide().chaoEm(k[0], k[1]) - p.piso()) <= 3, "o chão do lote longe do piso");
				}
				Volume v = r.volume(p, List.of());
				assertTrue(v.contar(Peca.PNEU_PLACA) + v.contar(Peca.PNEU_PLACA_CAIDO) == 1, "a borracharia sem o pneu-placa");
				if (Borracharias.jeito(p.semente()) == Borracharias.Jeito.DESABADA && v.contar(Peca.CHAPA) > 0) {
					conta.merge("borracharia desabada com o telhado no chão", 1, Integer::sum);
				}
			}
			long t0 = System.nanoTime();
			Rua3R.DaRodovia rd = Rua3R.daRodovia(r, t);
			ms += (System.nanoTime() - t0) / 1_000_000;
			rd.conta.forEach((k, v) -> conta.merge(k, v, Integer::sum));
			for (Rua3R.Peca p : rd.pecas()) {
				cruzes++;
				Povoados.Posicao q = Povoados.posicao(t, p.x() + 0.5, p.z() + 0.5);
				assertTrue(Math.abs(q.lado()) >= t.via().borda - 1 && Math.abs(q.lado()) < t.via().borda, "a cruz fora da coluna de fora do acostamento");
			}
		}
		double caminhadas = km() / 10;
		System.out.printf("[3R] a rodovia: %.0f km em %d rodovias; %d borracharias (λ %.2f por caminhada de 10 km), %d cruzes (λ %.2f); %s; as cruzes em %d ms%n",
				km(), rodovias.size(), borracharias, borracharias / caminhadas, cruzes, cruzes / caminhadas, conta, ms);
		assertTrue(borracharias > 0 && borracharias / caminhadas <= 1.0, "a borracharia fora de (0, 1] por caminhada");
		assertTrue(cruzes > 0 && cruzes / caminhadas <= 0.6, "a cruz fora de (0, 0,6] por caminhada");
		for (String k : new String[] {"borracharia INTEIRA", "borracharia DESABADA", "borracharia SO_A_PLACA", "borracharia PATIO_VAZIO",
				"borracharia desabada com o telhado no chão", "perto de um batido", "forma 3", "forma 4", "forma 5", "forma 6"}) {
			assertTrue(conta.getOrDefault(k, 0) > 0, "nenhum(a) " + k);
		}
		// a defensa: as formas pela conta pura (os pedaços de 8) e o onde pelo chão cru (a cada 64, o meio do pedaço)
		Map<String, Integer> defensa = new TreeMap<>();
		int comDefensa = 0;
		int pedidos = 0;
		for (Trecho t : rodovias) {
			for (double s = 40; s < t.comprimento() - 40; s += 64) {
				for (int lado : new int[] {-1, 1}) {
					double[] w = Bloqueios.ponto(t, s, lado * (t.via().borda - 0.5));
					int h = (int) Math.floor(r.greide().altura(t, s));
					int chao = r.greide().chaoEm((int) Math.floor(w[0]), (int) Math.floor(w[1]));
					Defensas.Onde onde = Defensas.onde(t, s, h, chao, Leito.ponte(h, chao));
					if (onde == null) {
						continue;
					}
					pedidos++;
					if (Defensas.temNoPedaco(t, s, lado, onde)) {
						comDefensa++;
						defensa.merge(onde.name(), 1, Integer::sum);
					}
				}
			}
			for (double s = 12; s < t.comprimento() - 12; s += 1) {
				defensa.merge("forma " + Defensas.forma(t, s, 1), 1, Integer::sum);
			}
		}
		System.out.println("[3R] a defensa: " + comDefensa + " de " + pedidos + " pedaços que pedem; " + defensa);
		assertTrue(comDefensa > 0 && defensa.getOrDefault("PONTE", 0) + defensa.getOrDefault("ATERRO", 0) > 0, "nenhuma defensa na ponte nem no aterro");
		for (int f : new int[] {BlocosDaRua3R.DEFENSA_INTEIRA, BlocosDaRua3R.DEFENSA_AMASSADA, BlocosDaRua3R.LAMINA_NO_CHAO, BlocosDaRua3R.POSTE_TORTO,
				BlocosDaRua3R.SO_O_POSTE, BlocosDaRua3R.PENDURADA, -1}) {
			assertTrue(defensa.getOrDefault("forma " + f, 0) > 0, "nenhuma defensa da forma " + f);
		}
		assertNull(RegraDa3R.naRegraDeAntes(() -> Defensas.naColuna(new Estrada.Coluna(rodovias.get(0), 50, rodovias.get(0).via().borda - 0.5, 80), 80, 60,
				false, r.desgaste())), "a defensa na regra de antes");
	}
}
