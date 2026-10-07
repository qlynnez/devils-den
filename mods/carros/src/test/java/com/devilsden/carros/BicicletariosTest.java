package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * As bicicletas presas nos bicicletários das vilas (pedido do dono de 07/10/2026: "bicicletários (estruturas de ferro)
 * nas cidades menores"): ficam ao lado do arco, quase em pé, inclinadas para ele e encostadas no cano, sem entrar nele,
 * na altura dele (nunca acima do pé do arco); o bloco do meio nunca cai num arco; nada se sobrepõe; a bicicleta solta
 * continua deitada. As vilas são as do SinalizacaoTest (sal 77, as 13), e mais OUTRAS para a medida.
 */
class BicicletariosTest {
	private static final Povoados VILA_SAL = new Povoados(77, (x, z) -> false);
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	private static final Trecho RODOVIA_DA_VILA = VILA_SAL.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);
	private static final double[] PESOS = {25, 25, 25, 25};
	/** As vilas a mais da medida da bicicleta presa (as 13 dão menos de 10 bicicletas presas). */
	private static final int OUTRAS = 150;

	/** Os veículos de uma rua da vila, com os bicicletários dela. */
	private record Rua(Trecho t, List<Carro> carros, List<Sinalizacao.Bicicletario> bicicletarios, Set<Long> arcos, Greide greide, Desgaste desgaste) {
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** As ruas das 13 vilas, cada uma com os veículos sorteados (com as reservas, os pontos e os bicicletários). */
	private static List<Rua> ruas() {
		return ruas(0);
	}

	/** As ruas das 13 vilas e de mais 'outras' (em outros lugares: as 13 dão poucas bicicletas presas para medir). */
	private static List<Rua> ruas(int outras) {
		List<Rua> ruas = new ArrayList<>();
		List<Povoado> vilas = new ArrayList<>(List.of(VILA));
		for (int i = 0; i < 12; i++) {
			vilas.add(new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i));
		}
		for (int i = 0; i < outras; i++) {
			vilas.add(new Povoado(Povoados.Tipo.VILA, -30000 + i * 4096, -9000 - (i % 7) * 4096, 100 + (i % 12) * 4, 7100 + i));
		}
		for (Povoado v : vilas) {
			List<Trecho> rodovias = v.equals(VILA) ? List.of(RODOVIA_DA_VILA) : List.of();
			Greide g = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
			Desgaste d = new Desgaste(VILA_SAL);
			PlantaDaVila planta = PlantaDaVila.de(v, VILA_SAL, g, rodovias, PESOS);
			Sinalizacao sinais = Sinalizacao.daVila(planta, VILA_SAL, g, d, rodovias);
			Set<Long> arcos = new HashSet<>();
			for (Sinalizacao.Objeto o : sinais.objetos()) {
				for (Sinalizacao.Bloco b : o.blocos()) {
					if (b.coisa() == Sinalizacao.Coisa.BICICLETARIO) {
						arcos.add(chave(b.x(), b.z()));
					}
				}
			}
			Frota.Cidade cidade = new Frota.Cidade(v.semente(), false);
			for (Trecho t : planta.ruas()) {
				List<Carro> carros = Frota.sortear(t, g, d, cidade, sinais.reservas(t), sinais.pontosDeOnibus(t), sinais.bicicletarios(t));
				ruas.add(new Rua(t, carros, sinais.bicicletarios(t), arcos, g, d));
			}
		}
		return ruas;
	}

	/** O bicicletário da rua em que a bicicleta presa está (o do lado dela, com a estação dela no meio dos arcos). */
	private static Sinalizacao.Bicicletario doBicicletario(Rua r, Carro c) {
		Posicao p = Povoados.posicao(r.t(), c.x(), c.z());
		for (Sinalizacao.Bicicletario b : r.bicicletarios()) {
			if (Math.signum(p.lado()) == b.lado() && p.estacao() >= b.estacao() - 0.5 && p.estacao() <= b.estacao() + b.comprimento() - 0.5) {
				return b;
			}
		}
		return null;
	}

	@Test
	void aBicicletaPresaFicaEncostadaNoArco() {
		int presas = 0;
		int bicicletarios = 0;
		int comDuas = 0;
		int semBicicleta = 0;
		int soltas = 0;
		double menor = Double.MAX_VALUE;
		double maior = -Double.MAX_VALUE;
		int noPe = 0;
		int meioAbaixo = 0;
		List<Rua> todas = ruas(OUTRAS);
		for (Rua r : todas) {
			bicicletarios += r.bicicletarios().size();
			List<Carro> daRua = new ArrayList<>();
			for (Carro c : r.carros()) {
				if (!Bicicletarios.presa(c)) {
					daRua.add(c);
					if (c.tipo() == TipoDeCarro.BICICLETA) {
						// a solta continua deitada: ninguém a segura em pé
						assertTrue(Math.abs(c.rolagem()) > 80, "bicicleta solta em pé: " + c);
						soltas++;
					}
				}
			}
			for (Sinalizacao.Bicicletario b : r.bicicletarios()) {
				int nesta = 0;
				for (Carro c : r.carros()) {
					nesta += Bicicletarios.presa(c) && doBicicletario(r, c) == b ? 1 : 0;
				}
				comDuas += nesta == 2 ? 1 : 0;
				semBicicleta += nesta == 0 ? 1 : 0;
				assertTrue(nesta <= 2);
			}
			for (Carro c : r.carros()) {
				if (!Bicicletarios.presa(c)) {
					continue;
				}
				presas++;
				Trecho t = r.t();
				Sinalizacao.Bicicletario b = doBicicletario(r, c);
				assertNotNull(b, "bicicleta presa longe de um bicicletário: " + c);
				// quase em pé, inclinada de 6 a 10 graus para o arco, ao longo da rua
				assertTrue(c.deRodas() && Math.abs(c.rolagem()) >= 6 - 1e-3 && Math.abs(c.rolagem()) <= 10 + 1e-3, "a inclinação: " + c.rolagem());
				Postura.Matriz m = Postura.matriz(c);
				double[] alto = m.noMundo(0, 1, 0);
				double[] baixo = m.noMundo(0, 0, 0);
				double altoFora = b.lado() * Povoados.posicao(t, c.x() + alto[0], c.z() + alto[2]).lado();
				double baixoFora = b.lado() * Povoados.posicao(t, c.x() + baixo[0], c.z() + baixo[2]).lado();
				assertTrue(altoFora > baixoFora + 0.05, "a bicicleta inclinada para longe do arco: " + c);
				double[] dir = Povoados.direcaoNaEstacao(t, Povoados.posicao(t, c.x(), c.z()).estacao());
				double alinhado = Math.abs(-Math.sin(Math.toRadians(c.rumo())) * dir[0] + Math.cos(Math.toRadians(c.rumo())) * dir[1]);
				assertTrue(alinhado > Math.cos(Math.toRadians(3)), "a bicicleta atravessada na calçada: " + c.rumo());
				// encostada no cano, sem entrar nele; inteira na calçada
				double cano = b.coluna() - 0.5 + Bicicletarios.FRENTE_DO_ARCO;
				double fora = Bicicletarios.alcanceParaFora(c, t, b.lado());
				menor = Math.min(menor, cano - fora);
				maior = Math.max(maior, cano - fora);
				assertTrue(fora <= cano + 1e-6 && fora >= cano - 0.05, "a bicicleta longe do cano ou dentro dele: " + (cano - fora));
				assertTrue(Bicicletarios.alcanceParaDentro(c, t, b.lado()) >= t.via().meiaPista, "a bicicleta na pista: " + c);
				// o bloco do meio na coluna do meio-fio, na calçada, nunca num arco
				Posicao mestre = Povoados.posicao(t, c.mestreX() + 0.5, c.mestreZ() + 0.5);
				assertEquals(b.coluna() - 1, Math.abs(mestre.lado()), 1e-9, "o bloco do meio fora da coluna do meio-fio: " + c);
				assertEquals(Leito.Faixa.CALCADA, Leito.faixa(t.via(), Math.abs(mestre.lado())));
				assertFalse(r.arcos().contains(chave(c.mestreX(), c.mestreZ())), "o bloco do meio da bicicleta em cima do arco: " + c);
				// em pé na calçada (o topo dela, com a laje ou sem), só ao lado de arco inteiro
				assertEquals(Leito.topoDaCalcada(r.desgaste(), c.mestreX(), c.mestreZ(), r.greide().altura(t, mestre.estacao())), c.chao(), 1e-9);
				assertTrue(Bicicletarios.emArcosInteiros(b, Povoados.posicao(t, c.x(), c.z()).estacao()), "presa num arco torto ou caído: " + c);
				// na altura do arco mais perto (⛑ 07/10/2026, a revisão: a de meio bloco ou um bloco ACIMA do pé dele encostava
				// no ar, o guidão por cima do cano): o pé dele (a sapata, ou a calçada sem a laje) no chão dela ou meio bloco acima
				double s = Povoados.posicao(t, c.x(), c.z()).estacao();
				int i = (int) Math.max(0, Math.min(b.comprimento() - 1, Math.round(s - b.estacao())));
				double[] pa = Povoados.pontoNaEstacao(t, b.estacao() + i);
				int ax = (int) Math.floor(pa[0] - dir[1] * b.lado() * b.coluna());
				int az = (int) Math.floor(pa[1] + dir[0] * b.lado() * b.coluna());
				assertTrue(r.arcos().contains(chave(ax, az)), "o arco mais perto fora do bicicletário: " + ax + ", " + az);
				double pe = Math.ceil(Leito.topoDaCalcada(r.desgaste(), ax, az, r.greide().altura(t, b.estacao() + i)) - 1e-9);
				assertTrue(pe >= c.chao() - 1e-9 && pe <= c.chao() + 0.5 + 1e-9, "a bicicleta fora da altura do arco: chão " + c.chao() + ", pé do arco " + pe);
				noPe += Math.abs(pe - c.chao()) < 1e-9 ? 1 : 0;
				meioAbaixo += Math.abs(pe - c.chao() - 0.5) < 1e-9 ? 1 : 0;
				// nada se sobrepõe: nenhum veículo da rua nos blocos dela; a outra do mesmo bicicletário, ao longo da rua, sem encostar
				assertFalse(NaFrente.encostaEmAlgum(c, daRua), "a bicicleta presa em cima de um veículo: " + c);
				for (Carro o : r.carros()) {
					if (o != c && Bicicletarios.presa(o) && doBicicletario(r, o) == b) {
						double[] a1 = Frota.alcance(c, dir);
						double[] a2 = Frota.alcance(o, dir);
						assertTrue(a1[1] <= a2[0] + 1e-6 || a2[1] <= a1[0] + 1e-6, "as duas bicicletas do bicicletário se sobrepõem");
					}
				}
			}
		}
		System.out.printf("[medida] %d vilas: %d bicicletários (%d sem bicicleta, %d com duas), %d bicicletas presas (%d no chão do pé do arco, %d meio bloco abaixo), %d soltas (deitadas); do cano ao volume dela: %.3f a %.3f bloco%n",
				13 + OUTRAS, bicicletarios, semBicicleta, comDuas, presas, noPe, meioAbaixo, soltas, menor, maior);
		assertTrue(presas >= 30, "bicicletas presas: " + presas);
		assertTrue(semBicicleta > 0, "bicicleta em todo bicicletário (nada com cara de padrão)");
	}

	@Test
	void mesmaRuaMesmasBicicletas() {
		List<Rua> a = ruas();
		List<Rua> b = ruas();
		for (int i = 0; i < a.size(); i++) {
			assertEquals(a.get(i).carros(), b.get(i).carros());
		}
	}
}
