package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.cidade.Rotatoria.Coluna;
import com.devilsden.ruinas.cidade.Rotatoria.Zona;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS CARROS DA ROTATÓRIA do centro da metrópole (07/10/2026; o pedido do dono pôs a rotatória no lugar da praça de calçada,
 * e a tarefa: os carros no anel, seguindo-o; nenhum na ilha, menos o que bateu nela). Proposta do agente, conta pura:
 * - no ANEL, de 0 a 4 carros por rotatória (nenhum 25%, um 30%, dois 25%, três 15%, quatro 5%), na faixa de dentro ou na de
 *   fora, no sentido do anel (anti-horário visto de cima, a mão direita), um pouco tortos; 20% deles batidos (girados, com a
 *   batida de frente ou de lado), nenhum virado (o anel é plano e curto);
 * - em 30% das rotatórias, um carro que BATEU NA ILHA: saiu do anel de frente para o meio-fio, de 40 a 70 graus, a frente
 *   amassada (a parede) quase encostada no meio-fio;
 * - os sorteios da cor, da ferrugem, dos vidros, das rodas e das portas são os da Frota (Frota.sorteio), com a mistura da
 *   avenida; o assento é a suspensão da Frota (apoiarNasRodas) no chão da própria rotatória (Rotatoria.coluna: o asfalto
 *   de meio em meio bloco, o buraco, a areia que tomou o anel);
 * - a trava: as rodas no asfalto (nenhuma no ar mais que a folga tolerável da Frota, 0,2), toda célula do carro (Pegada) no
 *   anel ou numa boca, numa coluna sem entulho nem objeto, e nenhum carro encostado noutro (as células com 1 de folga); o que
 *   não cabe anda pelo anel de meio em meio bloco (até 3 para cada lado) e, sem lugar, sai (a sequência do sorteio não muda).
 * Os carros das avenidas ficam fora da praça (a margem do centro da Frota): ninguém se sobrepõe. O sal é 0xCA77_0030; a conta
 * é por rotatória, guardada pela semente dela ("get, calcular fora, putIfAbsent").
 */
public final class NaRotatoria {
	static final long SAL = 0xCA77_0030L;
	private static final Map<Long, List<Carro>> GUARDADAS = new ConcurrentHashMap<>();
	/** Quantos carros no anel: as chances acumuladas de 0, 1, 2 e 3 (o resto, 4). */
	static final double[] QUANTOS = {0.25, 0.55, 0.80, 0.95};
	static final double BATIDO = 0.2;
	static final double NA_ILHA = 0.3;

	private NaRotatoria() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADAS.clear();
	}

	/** Os carros das rotatórias cujo quadrado encosta no retângulo (alargado do alcance de um veículo), com o meio dentro dele. */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> perto = new ArrayList<>();
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (PlantaDaMetropole p : rodovias.metropolesPerto(x0, z0, x1, z1, 0)) {
			Rotatoria r = p.rotatoria();
			if (r == null || !r.encosta(x0 - a, z0 - a, x1 + a, z1 + a)) {
				continue;
			}
			for (Carro c : daRotatoria(r, p.metropole().semente())) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					perto.add(c);
				}
			}
		}
		return perto;
	}

	/** Os carros da rotatória, sorteados uma vez e guardados. */
	public static List<Carro> daRotatoria(Rotatoria r, long cidade) {
		List<Carro> guardados = GUARDADAS.get(r.semente());
		if (guardados != null) {
			return guardados;
		}
		if (GUARDADAS.size() > 512) {
			GUARDADAS.clear();
		}
		List<Carro> feitos = List.copyOf(sortear(r, cidade));
		List<Carro> antes = GUARDADAS.putIfAbsent(r.semente(), feitos);
		return antes != null ? antes : feitos;
	}

	/** O sorteio dos carros da rotatória (conta pura: o NaRotatoriaTest). */
	static List<Carro> sortear(Rotatoria r, long cidade) {
		SplittableRandom q = new SplittableRandom(Povoados.mistura(r.semente() ^ SAL));
		double u = q.nextDouble();
		int quantos = 4;
		for (int i = 0; i < QUANTOS.length; i++) {
			if (u < QUANTOS[i]) {
				quantos = i;
				break;
			}
		}
		Frota.Cidade dona = new Frota.Cidade(cidade, true);
		List<Carro> carros = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		for (int i = 0; i < quantos; i++) {
			// todos os sorteios do carro antes de conferir o lugar
			double angulo = q.nextDouble() * 2 * Math.PI;
			boolean dentro = q.nextBoolean();
			TipoDeCarro tipo = Mistura.sortear(Mistura.Lugar.AVENIDA, q.nextDouble());
			boolean batido = q.nextDouble() < BATIDO;
			Frota.Sorteio so = Frota.sorteio(q, 0, batido);
			double raio = r.ilha() + 0.5 + (dentro ? 2.0 : 6.0);
			// como a Frota: anda pelo anel de meio em meio bloco (até 3 para cada lado) procurando onde as rodas assentem
			for (int k = 0; k <= 12; k++) {
				double d = (k + 1) / 2 * 0.5 * (k % 2 == 0 ? 1 : -1);
				Carro c = noAnel(r, so, tipo, angulo + d / raio, raio, batido, dona);
				if (c != null && cabe(r, c, ocupadas, false)) {
					carros.add(c);
					break;
				}
			}
		}
		// o que bateu na ilha
		boolean naIlha = q.nextDouble() < NA_ILHA;
		double angulo = q.nextDouble() * 2 * Math.PI;
		double giro = 40 + 30 * q.nextDouble();
		TipoDeCarro tipo = Mistura.sortear(Mistura.Lugar.AVENIDA, q.nextDouble());
		Frota.Sorteio so = Frota.sorteio(q, 0, true);
		if (naIlha && !tipo.comprido() && !tipo.categoria.duasRodas()) {
			Carro c = batidoNaIlha(r, so, tipo, angulo, giro, dona, ocupadas);
			if (c != null) {
				carros.add(c);
			}
		}
		return carros;
	}

	/** O carro no anel, na posição do ângulo e do raio, no sentido do anel (com o giro do sorteio). */
	private static Carro noAnel(Rotatoria r, Frota.Sorteio so, TipoDeCarro tipo, double angulo, double raio, boolean batido, Frota.Cidade dona) {
		double x = r.cx() + 0.5 + raio * Math.cos(angulo);
		double z = r.cz() + 0.5 + raio * Math.sin(angulo);
		// a tangente do anel no sentido do trânsito: (v, −u) normalizado
		double fx = Math.sin(angulo);
		double fz = -Math.cos(angulo);
		Frota.Sorteio s = so.doTipo(tipo, Mistura.Lugar.AVENIDA, dona, r.semente());
		double giro = s.giro();
		if (batido && tipo.comprido()) {
			giro = ((((giro % 360) + 360) % 360) / 180 - 1) * 25;
		}
		SplittableRandom q = new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD0L));
		Amassado.Situacao situacao = Amassado.Situacao.PARADO;
		boolean direita = false;
		if (batido) {
			double rel = ((giro % 360) + 360) % 360;
			boolean atravessado = rel >= 50 && rel <= 130 || rel >= 230 && rel <= 310;
			situacao = atravessado ? Amassado.Situacao.ATRAVESSADO : Amassado.Situacao.DE_FRENTE;
			direita = rel < 180;
		}
		float rumo = (float) (Math.toDegrees(Math.atan2(-fx, fz)) + giro);
		int amassado = Amassado.daPostura(Amassado.sortear(situacao, q, direita), 0, Postura.Apoio.CHAO, q);
		Carro c = Amassado.coerente(s.em(tipo, x, z, topo(r, x, z), rumo, 0, 0, Postura.Apoio.CHAO, amassado, 0), q);
		return assentar(r, c);
	}

	/**
	 * O carro que bateu na ilha: de frente para o meio-fio, 'giro' graus para dentro da tangente, a frente amassada (a parede);
	 * recua de 0,05 em 0,05 bloco até nenhuma célula dele entrar no meio-fio (fica quase encostado).
	 */
	private static Carro batidoNaIlha(Rotatoria r, Frota.Sorteio so, TipoDeCarro tipo, double angulo, double giro, Frota.Cidade dona,
			Set<Long> ocupadas) {
		double tx = Math.sin(angulo);
		double tz = -Math.cos(angulo);
		double nx = -Math.cos(angulo);
		double nz = -Math.sin(angulo);
		double g = Math.toRadians(giro);
		double fx = tx * Math.cos(g) + nx * Math.sin(g);
		double fz = tz * Math.cos(g) + nz * Math.sin(g);
		double meio = tipo.comprimento / 32.0;
		double px = r.cx() + 0.5 + (r.ilha() + 0.6) * Math.cos(angulo);
		double pz = r.cz() + 0.5 + (r.ilha() + 0.6) * Math.sin(angulo);
		Frota.Sorteio s = so.doTipo(tipo, Mistura.Lugar.AVENIDA, dona, r.semente());
		SplittableRandom q = new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD0L));
		int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.DE_FRENTE, q, false), 0, Postura.Apoio.CHAO, q);
		amassado = Amassado.com(amassado, Amassado.Zona.FRENTE, Amassado.PAREDE);
		float rumo = (float) Math.toDegrees(Math.atan2(-fx, fz));
		for (double recua = 0; recua <= 2.5; recua += 0.05) {
			double x = px - fx * (meio + recua);
			double z = pz - fz * (meio + recua);
			Carro c = Amassado.coerente(s.em(tipo, x, z, topo(r, x, z), rumo, 0, 0, Postura.Apoio.CHAO, amassado, 0),
					new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD1L)));
			c = assentar(r, c);
			if (cabe(r, c, ocupadas, true)) {
				return c;
			}
		}
		return null;
	}

	/** A suspensão da Frota no chão da rotatória. */
	static Carro assentar(Rotatoria r, Carro c) {
		return Frota.apoiarNasRodas(c, (x, z) -> topo(r, x, z), (bx, bz) -> topoDaColuna(r, bx, bz));
	}

	/** O topo do chão da rotatória debaixo do ponto (x, z) (o anel, a boca, a calçada, o meio-fio); NaN fora dela. */
	static double topo(Rotatoria r, double x, double z) {
		return topoDaColuna(r, (int) Math.floor(x), (int) Math.floor(z));
	}

	private static double topoDaColuna(Rotatoria r, int bx, int bz) {
		Coluna c = r.coluna(bx, bz);
		return c == null ? Double.NaN : c.topo();
	}

	/**
	 * A trava: toda célula do carro (Pegada) numa coluna do anel ou de uma boca, limpa (sem entulho nem objeto), e nenhuma a
	 * menos de 1 bloco de outro carro ('ocupadas', as colunas dos já postos; se cabe, as dele entram). O que
	 * bateu na ilha ('ilha') também não entra no meio-fio.
	 */
	static boolean cabe(Rotatoria r, Carro c, Set<Long> ocupadas, boolean ilha) {
		// as rodas no asfalto: nenhuma no ar mais que a folga tolerável da Frota (o degrau de meia laje debaixo de uma ponta)
		double[] folgas = Frota.folgas(c, (x, z) -> topo(r, x, z));
		if (folgas != null) {
			for (double f : folgas) {
				if (Double.isNaN(f) || f > Frota.FOLGA_TOLERAVEL) {
					return false;
				}
			}
		}
		Set<Long> minhas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			Coluna col = r.coluna(cel.x(), cel.z());
			if (col == null || col.zona() != Zona.ANEL && col.zona() != Zona.BOCA || !col.limpo()) {
				return false;
			}
			minhas.add(chave(cel.x(), cel.z()));
		}
		for (long k : minhas) {
			int x = (int) (k >> 32);
			int z = (int) k;
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (ocupadas.contains(chave(x + dx, z + dz))) {
						return false;
					}
				}
			}
		}
		ocupadas.addAll(minhas);
		return true;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}
}
