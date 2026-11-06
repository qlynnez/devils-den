package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.BooleanSupplier;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;

/**
 * A OBRA PARADA DA 3D (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026; a lista §3.15; as fichas LA 1, 3, 6 e CO 16; ⚑ os números são
 * proposta do agente, para o dono julgar nas fotos):
 * <ul>
 * <li>A OBRA (◆, betoneira): o ESQUELETO deixa de ser NENHUM (o tipo mais numeroso sem móvel; o Ambiente.doNome, na 3D): os cômodos dele (o
 * térreo e os andares com a laje em cima) recebem o MATERIAL DE OBRA (os sacos de cimento empedrados, o tijolo baiano, o bloco, as telhas
 * de fibrocimento, a pilha desmoronada; às vezes no pallet), o CARRINHO DE MÃO (de pé, com o entulho, a massa ou o saco; encostado de pé ou
 * de cabeça para baixo na parede; sem a roda), o entulho, as caixas e o lixo; e a BETONEIRA parada, uma por esqueleto, no térreo (doPredio);</li>
 * <li>OS RESTOS NO MURO (◆, restos_no_muro): o MURO (a casa derrubada até o contorno baixo) é os RESTOS, ao ar: no piso de dentro, de 1 a 4
 * móveis da casa que sobraram no entulho, sempre gastos e 60% tombados, colados nos montes (a cozinha junto da chaminé, o banheiro num
 * canto, o quarto, a sala, só um móvel e o lixo); nada em 40% dos muros; o carrinho de mão em 10%.</li>
 * </ul>
 * O saco empedrado do material de obra é o desenho compartilhado da lista §4 (o lab/decoracao3_3d.py: a 4A o usa nos miúdos dos silos).
 */
public final class Obra3D {
	/** Os ambientes de cada item novo da obra (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.BETONEIRA, EnumSet.of(Ambiente.OBRA),
			Mobilia.CARRINHO_DE_MAO, EnumSet.of(Ambiente.OBRA, Ambiente.RESTOS),
			Mobilia.MATERIAL_DE_OBRA, EnumSet.of(Ambiente.OBRA),
			// o entulho solto da 2S (o paiol) também no chão da obra e dos restos
			Mobilia.ENTULHO_SOLTO, EnumSet.of(Ambiente.OBRA, Ambiente.RESTOS));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** A betoneira: uma em 35% dos esqueletos, no térreo (a ficha LA 1). */
	static final double BETONEIRA = 0.35;
	/** O material e o carrinho por cômodo da obra (de 6 células ou mais): no esqueleto inteiro, ~2 de cada 3 com algum. */
	static final double MATERIAL_NA_OBRA = 0.35;
	static final double CARRINHO_NA_OBRA = 0.36;
	/** Os restos: 60% dos muros com algum móvel; o carrinho de mão em 10%. */
	static final double RESTOS = 0.60;
	static final double CARRINHO_NO_MURO = 0.10;
	/** O carrinho de mão na frente de trabalho do aterro (por coluna sem o lixo: 1 a 3 por aterro). */
	static final double CARRINHO_NO_ATERRO = 0.003;
	static final long CHAVE_DA_BETONEIRA = 0x3DB0_0001L;

	private Obra3D() {
	}

	/** A célula onde a ação pôs o móvel (a que não o tinha antes), ou -1 (o canto, o solto e a vitrine não dizem onde). */
	static int novo(Interiores.Arranjo a, Mobilia m, BooleanSupplier acao) {
		boolean[] tinha = new boolean[a.ocupa.length];
		for (int i : a.c.celulas) {
			tinha[i] = a.ocupa[i] == m;
		}
		if (!acao.getAsBoolean()) {
			return -1;
		}
		for (int i : a.c.celulas) {
			if (a.ocupa[i] == m && !tinha[i]) {
				return i;
			}
		}
		return -1;
	}

	/**
	 * A variante do material de obra: na loja e na obra, os sacos de cimento empedrados (a pilha de 4 camadas, a de 2, o desfeito, o leque),
	 * o tijolo baiano (a pilha, a metade), o bloco de concreto, as telhas, a desmoronada (só na obra) e os do pallet.
	 */
	static int varianteDoMaterial(SplittableRandom r, boolean daLoja) {
		double u = r.nextDouble();
		if (daLoja) {
			return u < 0.25 ? 0 : u < 0.35 ? 1 : u < 0.55 ? 4 : u < 0.65 ? 6 : u < 0.78 ? 7 : u < 0.9 ? 9 : 10;
		}
		return u < 0.2 ? 0 : u < 0.32 ? 1 : u < 0.44 ? 2 : u < 0.52 ? 3 : u < 0.64 ? 4 : u < 0.72 ? 5 : u < 0.8 ? 6 : u < 0.86 ? 7 : u < 0.95 ? 8 : 9;
	}

	/**
	 * O CARRINHO DE MÃO: encostado na parede (de pé, as alças para cima, ou de cabeça para baixo, como se guarda) em 'encostado'; senão solto,
	 * vazio, com o entulho, a massa empedrada, o saco de cimento ou sem a roda (o estado pelo sorteio: o tombado é o de lado).
	 */
	static boolean carrinho(Interiores.Arranjo a, SplittableRandom r, double encostado) {
		if (r.nextDouble() < encostado) {
			int[] e = a.corrida(Mobilia.CARRINHO_DE_MAO, 1);
			if (e != null) {
				int i = e[1] * a.w + e[0];
				a.variante[i] = r.nextDouble() < 0.5 ? 4 : 5;
				if (a.estado[i] == Mobilia.Estado.TOMBADO) {
					a.estado[i] = Mobilia.Estado.GASTO;
				}
				return true;
			}
		}
		int i = novo(a, Mobilia.CARRINHO_DE_MAO, () -> a.solto(Mobilia.CARRINHO_DE_MAO));
		if (i < 0) {
			return false;
		}
		double u = r.nextDouble();
		a.variante[i] = u < 0.3 ? 0 : u < 0.55 ? 1 : u < 0.72 ? 2 : u < 0.88 ? 3 : 6;
		return true;
	}

	/** A receita da obra da 3D (o esqueleto; os restos do muro são feitos com o Volume: restos). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		if (amb == Ambiente.OBRA) {
			obra(a, n);
		}
	}

	/**
	 * A OBRA (um cômodo do esqueleto): as pilhas de material (1 a 3, em MATERIAL_NA_OBRA dos cômodos: soltas e nos cantos dos pilares), o
	 * carrinho de mão (em CARRINHO_NA_OBRA: encostado em 40%), o entulho solto, o saco de lixo, as caixas, o lixo espalhado.
	 */
	static void obra(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		if (n < 6) {
			return;
		}
		if (r.nextDouble() < MATERIAL_NA_OBRA) {
			for (int k = 1 + r.nextInt(n >= 30 ? 3 : 2); k > 0; k--) {
				int v = varianteDoMaterial(r, false);
				boolean noCanto = r.nextBoolean();
				int i = novo(a, Mobilia.MATERIAL_DE_OBRA, () -> noCanto ? a.canto(Mobilia.MATERIAL_DE_OBRA) : a.solto(Mobilia.MATERIAL_DE_OBRA));
				if (i >= 0) {
					a.variante[i] = v;
				}
			}
		}
		if (r.nextDouble() < CARRINHO_NA_OBRA) {
			carrinho(a, r, 0.4);
		}
		for (int k = r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.ENTULHO_SOLTO);
		}
		if (r.nextDouble() < 0.25) {
			a.solto(Mobilia.SACO_DE_LIXO);
		}
		if (r.nextDouble() < 0.2) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (r.nextDouble() < 0.3) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/**
	 * A BETONEIRA da obra (depois de tudo, o prédio inteiro): no esqueleto, em BETONEIRA deles, uma no maior cômodo do térreo, solta (longe do
	 * pilar); a cor e o estado pela variante (de boca para cima com o concreto empedrado, de boca para baixo com o monte na frente, tombada com a
	 * panela solta, sem o motor).
	 */
	static void doPredio(Predio p, List<Comodo> comodos, Interiores.Sala[] salas) {
		if (p.tipo() != Predio.Tipo.ESQUELETO || Interiores3D.dado(p.semente(), CHAVE_DA_BETONEIRA) >= BETONEIRA) {
			return;
		}
		int maior = -1;
		for (int k = 0; k < salas.length; k++) {
			Interiores.Sala s = salas[k];
			if (s != null && s.ambiente == Ambiente.OBRA && s.c.y == 1 && s.c.tamanho() >= 8 && (maior < 0 || s.c.tamanho() > salas[maior].c.tamanho())) {
				maior = k;
			}
		}
		if (maior < 0) {
			return;
		}
		Interiores.Sala s = salas[maior];
		Interiores.Arranjo q = new Interiores.Arranjo(s.a, Interiores3D.sorteio(p.semente(), s.c, CHAVE_DA_BETONEIRA));
		SplittableRandom r = q.r;
		for (int t = 0; t < 14; t++) {
			int i = s.c.celulas[r.nextInt(s.c.celulas.length)];
			if (s.c.paredes[i] != 0) {
				continue;
			}
			if (q.por(i % s.w, i / s.w, Mobilia.BETONEIRA, r.nextInt(4))) {
				double u = r.nextDouble();
				s.a.variante[i] = u < 0.22 ? 0 : u < 0.4 ? 1 : u < 0.5 ? 2 : u < 0.65 ? 3 : u < 0.75 ? 4 : u < 0.85 ? 5 : u < 0.93 ? 6 : 7;
				s.a.estado[i] = s.a.estado[i] == Mobilia.Estado.TOMBADO ? Mobilia.Estado.GASTO : s.a.estado[i];
				return;
			}
		}
	}

	// ============================================================================================ os restos no muro

	/** A peça do Volume é um monte de entulho, a chaminé ou a parede do contorno (o que segura o móvel que sobrou)? */
	private static boolean monte(Peca e) {
		return e == Peca.ENTULHO || e == Peca.ENTULHO_LAJE || e == Peca.CHAMINE || e == Peca.PAREDE || e == Peca.PAREDE_GASTA;
	}

	/**
	 * OS RESTOS (o muro, depois da receita: o Volume): em RESTOS dos muros, no piso de dentro do contorno (o PISO embaixo), o jeito que sobrou:
	 * a cozinha (o fogão e a geladeira junto da chaminé, a pia), o banheiro (a privada e a pia de pé num canto), o quarto (a cama de solteiro e
	 * o guarda-roupa), a sala (o sofá e a TV), só um móvel e o lixo; todos gastos e 60% tombados, colados nos montes; e o carrinho de mão em
	 * CARRINHO_NO_MURO. O lixo espalhado e a papelada em volta.
	 */
	static void restos(Interiores.Sala s) {
		Interiores.Arranjo a = s.a;
		SplittableRandom r = a.r;
		List<int[]> colados = new ArrayList<>();
		List<int[]> naChamine = new ArrayList<>();
		int dentro = 0;
		for (int i : s.c.celulas) {
			if (s.c.piso[i] != Peca.PISO) {
				continue;
			}
			dentro++;
			int x = i % s.w;
			int z = i / s.w;
			for (int k = 0; k < 4; k++) {
				Peca e = s.v.em(x + Comodos.DX[k], s.c.y, z + Comodos.DZ[k]);
				if (monte(e) && a.livre(x, z)) {
					colados.add(new int[] {x, z, (k + 2) & 3});
					if (e == Peca.CHAMINE) {
						naChamine.add(new int[] {x, z, (k + 2) & 3});
					}
				}
			}
		}
		if (dentro < 4) {
			return;
		}
		if (r.nextDouble() < CARRINHO_NO_MURO) {
			carrinho(a, r, 0.0);
		}
		if (r.nextDouble() >= RESTOS || colados.isEmpty()) {
			return;
		}
		double u = r.nextDouble();
		List<Mobilia> moveis = new ArrayList<>();
		boolean cozinha = u < 0.25 || !naChamine.isEmpty() && u < 0.4;
		if (cozinha) {
			moveis.add(Mobilia.FOGAO);
			moveis.add(Mobilia.GELADEIRA);
			if (r.nextDouble() < 0.5) {
				moveis.add(Mobilia.PIA_DE_COZINHA);
			}
		} else if (u < 0.4) {
			moveis.add(Mobilia.PRIVADA);
			if (r.nextDouble() < 0.6) {
				moveis.add(Mobilia.PIA_DE_BANHEIRO);
			}
		} else if (u < 0.6) {
			moveis.add(Mobilia.CAMA_DE_SOLTEIRO);
			if (r.nextDouble() < 0.6) {
				moveis.add(Mobilia.GUARDA_ROUPA);
			}
		} else if (u < 0.8) {
			moveis.add(Mobilia.SOFA);
			if (r.nextDouble() < 0.6) {
				moveis.add(Mobilia.TV_DE_TUBO);
			}
		} else {
			Mobilia[] um = {Mobilia.GELADEIRA, Mobilia.SOFA, Mobilia.MESA_DE_JANTAR, Mobilia.CADEIRA_DE_MADEIRA, Mobilia.TV_DE_TUBO, Mobilia.GUARDA_ROUPA,
					Mobilia.FOGAO};
			moveis.add(um[r.nextInt(um.length)]);
		}
		for (Mobilia m : moveis) {
			List<int[]> lugares = m == Mobilia.FOGAO || m == Mobilia.GELADEIRA ? (naChamine.isEmpty() ? colados : naChamine) : colados;
			boolean pos = false;
			for (int t = 0; t < 8 && !pos && !lugares.isEmpty(); t++) {
				int[] e = lugares.get(r.nextInt(lugares.size()));
				pos = m.duplo() ? a.porDuplo(e[0], e[1], m, e[2]) : a.por(e[0], e[1], m, e[2]);
				if (pos) {
					int i = e[1] * s.w + e[0];
					// sempre gastos e 60% tombados (o que tomba; os outros, gastos)
					a.estado[i] = m.tomba && r.nextDouble() < 0.6 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO;
					if (m.duplo()) {
						int j = (e[1] + Comodos.DZ[e[2]]) * s.w + e[0] + Comodos.DX[e[2]];
						a.estado[i] = Mobilia.Estado.GASTO;
						a.estado[j] = Mobilia.Estado.GASTO;
					}
				}
			}
			// a chaminé cheia: o seguinte vai ao lado dela, nos colados
			naChamine.removeIf(e -> !a.livre(e[0], e[1]));
		}
		for (int i : s.c.celulas) {
			if (s.c.piso[i] == Peca.PISO && a.livre(i % s.w, i / s.w) && r.nextDouble() < 0.12) {
				a.por(i % s.w, i / s.w, r.nextDouble() < 0.7 ? Mobilia.LIXO_ESPALHADO : Mobilia.PAPELADA, r.nextInt(4));
			}
		}
	}

	/** O carrinho de mão na coluna da frente de trabalho do aterro que ficou sem o lixo (na 3D; 1 a 3 por aterro): o dado da coluna. */
	public static boolean carrinhoNoAterro(int x, int z) {
		return RegraDa3D.ativa() && Interiores.dado((long) x * 73856093L ^ (long) z * 19349663L, Interiores3D.SAL, 0xA7E0_0001L) < CARRINHO_NO_ATERRO;
	}
}
