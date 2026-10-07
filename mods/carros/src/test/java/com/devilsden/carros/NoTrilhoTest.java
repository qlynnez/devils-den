package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PassagensDaRodovia;
import com.devilsden.ruinas.estrada.PerfilDoTrilho;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * Os carros e o trilho (M4A1a, rodada 2): em 400 rodovias de mentira que cruzam uma linha reta (em ângulos de 25 a 90°,
 * num chão que sobe devagar, com a laje), nenhum carro fica em cima da via, a não ser o de rodas no asfalto, com a
 * célula do meio acima do bloco do trilho embutido (o Estacionar põe a célula do meio sempre: ela nunca apaga o trilho);
 * nenhum batido num poste que não nasce; e as reservas da cancela entram nas da rodovia.
 */
class NoTrilhoTest {
	private static final Povoados POVOADOS = new Povoados(4242, (x, z) -> false);

	/** A linha reta de (0, 0) a (6000, 0). */
	private static Trilho linha() {
		List<Perna> pernas = List.of(new Perna(0, 0, 0, 6000, 0));
		Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, 0, 0, 0, 77);
		Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, 6000, 0, 0, 78);
		return new Trilho(Roteador.trecho(a, b, 76, pernas), Papel.LINHA, 0, pernas, 3.5, 3.5, null, 0, 0, 65, 65);
	}

	/** Uma rodovia reta de (x0, z0) a (x1, z1), com um ponto a cada 4 blocos, entre duas vilas de mentira. */
	private static Trecho rodovia(long semente, double x0, double z0, double x1, double z1) {
		double l = Math.hypot(x1 - x0, z1 - z0);
		int n = (int) Math.ceil(l / 4) + 1;
		double[] xs = new double[n];
		double[] zs = new double[n];
		double[] s = new double[n];
		for (int i = 0; i < n; i++) {
			double u = (double) i / (n - 1);
			xs[i] = x0 + (x1 - x0) * u;
			zs[i] = z0 + (z1 - z0) * u;
			s[i] = l * u;
		}
		Povoado a = new Povoado(Povoados.Tipo.VILA, (int) x0, (int) z0, 100, semente ^ 7);
		Povoado b = new Povoado(Povoados.Tipo.VILA, (int) x1, (int) z1, 100, semente ^ 9);
		return new Trecho(a, b, semente, xs, zs, s, Via.RODOVIA);
	}

	@Test
	void nenhumCarroEmCimaDaVia() {
		Greide g = new Greide((x, z) -> 64 + Math.floorDiv(x + 2 * z, 37));
		Desgaste d = new Desgaste(POVOADOS);
		Trilho t = linha();
		PerfilDoTrilho.FonteDeTrilhos fonte = (x0, z0, x1, z1, folga) -> Povoados.indicesPerto(t.trecho(), x0, z0, x1, z1, folga) != null
				? List.of(t) : List.of();
		int naVia = 0;
		int ficaram = 0;
		int sairam = 0;
		int reservas = 0;
		for (int i = 0; i < 400; i++) {
			double xc = 500 + 12.5 * i;
			double ang = Math.toRadians(25 + (i * 37) % 66);
			double dx = 1000 * Math.cos(ang);
			double dz = 1000 * Math.sin(ang);
			Trecho r = rodovia(9000 + i, xc - dx, -dz, xc + dx, dz);
			PassagensDaRodovia p = PassagensDaRodovia.de(r, fonte, POVOADOS, g, d);
			reservas += p.reservas().size();
			List<Carro> carros = new ArrayList<>(Frota.sortear(r, g, d));
			List<Carro> antes = new ArrayList<>(carros);
			NoTrilho.conferir(r, g, p, carros);
			for (Carro c : antes) {
				boolean via = NoTrilho.naVia(c, List.of(t));
				naVia += via ? 1 : 0;
				if (!carros.contains(c)) {
					sairam++;
					assertTrue(via || NoPoste.batidoNoPoste(c), "saiu um carro longe da via");
					continue;
				}
				if (!via) {
					continue;
				}
				ficaram++;
				assertTrue(c.deRodas() && c.apoio() == Postura.Apoio.CHAO, "um carro virado ou enterrado em cima da via: " + c);
				assertTrue(c.mestreY() > NoTrilho.blocoDoTrilho(r, g, c.mestreX(), c.mestreZ()), "a célula do meio apagaria o trilho: " + c);
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					assertTrue(cel.y() > NoTrilho.blocoDoTrilho(r, g, cel.x(), cel.z()) - 1, "uma célula dentro do asfalto: " + c);
				}
			}
			for (Carro c : carros) {
				if (NoPoste.batidoNoPoste(c)) {
					int[] q = NoPoste.poste(c);
					assertFalse(p.apagaPoste(q[0], q[1], null, 0), "batido num poste que não nasce");
				}
			}
		}
		assertTrue(naVia > 5, "poucos carros na via para conferir: " + naVia);
		assertTrue(reservas > 400, "a cancela sem reservas");
		System.out.printf(Locale.ROOT, "[medida] os carros na via em 400 passagens: %d na via, %d ficaram (de rodas no asfalto), %d saíram%n", naVia,
				ficaram, sairam);
	}
}
