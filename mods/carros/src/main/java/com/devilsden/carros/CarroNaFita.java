package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Bloqueios.Papel;
import com.devilsden.ruinas.estrada.Bloqueios.Veiculo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua4R;
import com.devilsden.ruinas.estrada.Rua4R.FitaDePregos;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;

/**
 * O CARRO DA FILA PARADO EM CIMA DA FITA DE PREGOS (a 2ª parte da frente 4C, a seção H, 13/11/2026; a lista, a linha fita_de_pregos, EM 4: "o
 * carro da fila parado em cima com os pneus da frente no aro (o NoBloqueio, sem mudar o sorteio de antes)"; o CONTRATO Rua4R.fitasDePregos da
 * 4R). ⚑ Proposta do agente, para o dono julgar nas fotos:
 * <ul>
 * <li>A FILA QUE PASSOU PELA FITA (a TROCA NO LUGAR, sempre: a coerência): a 4R estica a fita de 3 a 8 blocos antes do cone mais longe, onde
 * a fila do NoBloqueio já estava (o 1º carro dela a ~12 do meio do bloqueio); medido nos mundos 11 e 22, 100 dos 157 carros da fila do lado da fita
 * ficavam em cima dela, 67 com os pneus inteiros. Cada carro da fila do lado da fita que passou as rodas da frente por cima dela (o eixo da
 * frente na fita ou depois dela) fica no lugar dele (a mesma semente, a mesma pose, o mesmo estado: o sorteio de antes não muda), com os pneus
 * no aro: "em_cima" (a fita debaixo dele) ou "passou" (a fita atrás dele). Quem parou antes da fita, e quem já estava no aro ou sem as rodas,
 * fica como está.</li>
 * <li>O CARRO NOVO (o raro): nas fitas sem a fila do lado delas (o bloqueio sem a fila, ou a fila do outro lado da rua), em NOVO_NA_FITA (o
 * sorteio à parte de cada bloqueio, o SAL_DA_FITA): um dos carros da fila (o hatch, o sedã, a picape, a van, a picape dupla; o sorteio dele pelo
 * SAL_DO_NOVO), parado com as rodas da frente em cima da fita (o eixo da frente no meio dela), virado para o bloqueio (até 4 graus torto),
 * assentado nas rodas pelo chão da rua; só onde o bloco do meio dele não cai numa célula da fita (o meio entra sempre: ele a apagaria) e ele não
 * encosta em ninguém (a lista que o mundo põe nos chunks dele) nem no mobiliário e na vala da 4R (as reservas da rua, menos as dos bloqueios).</li>
 * <li>OS PNEUS NO ARO são o jeito de hoje do Carro: as rodas 1, os quatro aros (o carro desce 1,5 px). Só a frente no aro pediria grupos novos
 * nas rodas dos modelos dos cinco tipos da fila e no renderizador (mudaria o desenho de todos os carros): ficaram os quatro (o que passou por
 * cima e parou; no mundo de 200 anos, o pneu de trás também não aguentou).</li>
 * <li>Na regra de antes da 4R, o contrato vem vazio e a cena some junto; fora da 2ª parte da 4C, nada.</li>
 * </ul>
 * Conta pura, guardada por bloqueio (a mesma em qualquer ordem dos chunks); o Estacionar chama o noChunk depois dos outros da 2ª parte.
 */
public final class CarroNaFita {
	/** O sorteio da cena (de cada bloqueio com a fita). */
	public static final long SAL_DA_FITA = 0xCA77_00A0L;
	/** O carro novo (o tipo, a pintura, o estado), quando a fila não chega à fita. */
	public static final long SAL_DO_NOVO = 0xCA77_00A1L;
	/** A chance do CARRO NOVO nas fitas sem a fila do lado delas (⚑ proposta: "raro dentro dos bloqueios com fita"). */
	static final double NOVO_NA_FITA = 0.35;
	/** O eixo da frente que fica a até isto (blocos: o raio da roda) antes do meio da fita já pôs a roda em cima dela. */
	static final double RODA_NA_FITA = 0.25;
	/** Os carros comuns da fila (os do NoBloqueio). */
	private static final TipoDeCarro[] DA_FILA = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN,
		TipoDeCarro.HATCH, TipoDeCarro.PICAPE_DUPLA};

	/**
	 * A cena: o carro da fila que sai (null: o carro novo), o que entra (as rodas no aro), o bloqueio, a fita e o jeito ("em_cima" e "passou": a troca
	 * no lugar do carro da fila; "novo").
	 */
	public record Cena(Carro sai, Carro entra, Bloqueio bloqueio, FitaDePregos fita, String jeito) {
	}

	private static final Map<Long, List<Cena>> GUARDADAS = new ConcurrentHashMap<>();
	/** A conta de uma cena pede a lista dos chunks do carro (o Estacionar), e ela não pede de volta as cenas (o noChunk não faz nada). */
	private static final ThreadLocal<Boolean> CALCULANDO = ThreadLocal.withInitial(() -> false);
	/** Os carros que entram e os que saem, pela semente (as provas: naFita, saiu). */
	private static final Map<Long, Carro> QUE_ENTRAM = new ConcurrentHashMap<>();
	private static final Map<Long, Carro> QUE_SAEM = new ConcurrentHashMap<>();

	private CarroNaFita() {
	}

	static void esquecer() {
		GUARDADAS.clear();
		QUE_ENTRAM.clear();
		QUE_SAEM.clear();
	}

	/** O carro é o de uma cena (o que entra em cima da fita)? */
	public static boolean naFita(Carro c) {
		return c != null && c.equals(QUE_ENTRAM.get(c.semente()));
	}

	/** O carro é o da fila que uma cena trocou (entra o mesmo, no lugar, com os pneus no aro: a mesma semente)? */
	static boolean saiu(Carro c) {
		return c != null && c.equals(QUE_SAEM.get(c.semente()));
	}

	// ============================================================================================== o chunk
	/** As cenas do chunk de (x0, z0): tira da lista os carros da fila que saem e põe os que entram (o meio no alcance do chunk). */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		if (CALCULANDO.get() || !RegraDa4C2.ativa()) {
			return;
		}
		int a = TipoDeCarro.ALCANCE_DA_RUA;
		for (Cena c : perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			if (c.sai() != null) {
				carros.remove(c.sai());
			}
			Carro e = c.entra();
			if (e.x() >= x0 - a && e.x() <= x0 + 15 + a + 1 && e.z() >= z0 - a && e.z() <= z0 + 15 + a + 1 && !carros.contains(e)) {
				carros.add(e);
			}
		}
	}

	/** As cenas dos bloqueios policiais perto do retângulo (o bloqueio a até 40 dele: a fila e a fita ficam a até ~25 do meio). */
	static List<Cena> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Cena> l = new ArrayList<>();
		for (Povoado c : cidadesPerto(rodovias, x0 - 40, z0 - 40, x1 + 40, z1 + 40)) {
			for (Bloqueio b : rodovias.bloqueios(c).lista()) {
				if (b.tipo() != Bloqueios.Tipo.POLICIA || b.x() < x0 - 40 || b.x() > x1 + 40 || b.z() < z0 - 40 || b.z() > z1 + 40) {
					continue;
				}
				l.addAll(daCidade(rodovias, c, b));
			}
		}
		return l;
	}

	/** As vilas e as metrópoles cujo círculo (mais 24) encosta no retângulo (o Rodovias.bloqueiosDasCidadesPerto, com o povoado de cada uma). */
	static List<Povoado> cidadesPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Povoado> l = new ArrayList<>();
		for (Povoado no : rodovias.povoados().nosPerto((x0 + x1) / 2, (z0 + z1) / 2, 1)) {
			if (no.tipo() != Povoados.Tipo.VILA && no.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - x1));
			double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - z1));
			if (Math.hypot(dx, dz) <= no.raio() + 24) {
				l.add(no);
			}
		}
		return l;
	}

	/** As cenas do bloqueio b da cidade c, feitas uma vez e guardadas. */
	static List<Cena> daCidade(Rodovias rodovias, Povoado c, Bloqueio b) {
		long chave = Povoados.mistura(b.t().semente() ^ Double.doubleToLongBits(b.estacao()) * 31 ^ SAL_DA_FITA);
		List<Cena> g = GUARDADAS.get(chave);
		if (g != null) {
			return g;
		}
		if (GUARDADAS.size() > 4096) {
			GUARDADAS.clear();
		}
		List<Cena> feitas = List.copyOf(cena(rodovias, c, b));
		for (Cena x : feitas) {
			QUE_ENTRAM.put(x.entra().semente(), x.entra());
			if (x.sai() != null) {
				QUE_SAEM.put(x.sai().semente(), x.sai());
			}
		}
		List<Cena> antes = GUARDADAS.putIfAbsent(chave, feitas);
		return antes != null ? antes : feitas;
	}

	// ============================================================================================== a cena
	/** As cenas do bloqueio b (a conta pura): vazio sem a fita, fora da 2ª parte, na regra de antes da 4R, ou quando nenhum carro serve. */
	static List<Cena> cena(Rodovias rodovias, Povoado cidade, Bloqueio b) {
		if (!RegraDa4C2.ativa()) {
			return List.of();
		}
		FitaDePregos f = null;
		for (FitaDePregos x : Rua4R.fitasDePregos(rodovias, cidade)) {
			if (x.bloqueio() == b || x.bloqueio().t().semente() == b.t().semente() && x.bloqueio().estacao() == b.estacao()) {
				f = x;
			}
		}
		if (f == null || f.celulas().isEmpty()) {
			return List.of();
		}
		// todos os sorteios antes do lugar (a mesma cena em qualquer ordem)
		SplittableRandom q = new SplittableRandom(Povoados.mistura(Povoados.mistura(b.t().semente() ^ Double.doubleToLongBits(b.estacao())) ^ SAL_DA_FITA));
		boolean novo = q.nextDouble() < NOVO_NA_FITA;
		long sementeDoNovo = q.nextLong();
		Trecho t = b.t();
		double sf = meioDaFita(f);
		int chegada = f.chegada();
		List<Carro> doBloqueio = Camburoes.doBloqueio(rodovias, b);
		// os carros da fila do lado da fita (a semente que o NoBloqueio dá a cada veículo do plano)
		List<Carro> daFila = new ArrayList<>();
		for (Veiculo v : b.veiculos()) {
			if (v.papel() != Papel.FILA || v.sentido() != chegada) {
				continue;
			}
			long s = NoBloqueio.sementeDe(v);
			for (Carro c : doBloqueio) {
				if (c.semente() == s) {
					daFila.add(c);
				}
			}
		}
		List<Cena> l = new ArrayList<>();
		if (!daFila.isEmpty()) {
			// a fila do lado da fita: quem passou as rodas da frente por cima dela fica no lugar, com os pneus no aro (a troca no lugar; quem parou
			// antes da fita fica como está)
			for (Carro c : daFila) {
				String jeito = passouPelaFita(t, c, sf, chegada);
				if (jeito == null || c.rodas() != 0 || !c.deRodas()) {
					continue;
				}
				Carro noAro = new Carro(c.tipo(), c.x(), c.z(), c.chao(), c.rumo(), 0, 0, Postura.Apoio.CHAO, c.cor(), c.cor2(), c.ferrugem(), c.vidro(), 1,
						c.portaAberta(), c.portaFaltando(), c.amassado(), c.extras(), c.fila(), c.semente());
				noAro = Frota.assentarNaPista(noAro, t, rodovias.greide(), rodovias.desgaste());
				if (noAro != null && noAro.deRodas() && Pegada.temMeio(noAro)) {
					l.add(new Cena(c, noAro, b, f, jeito));
				}
			}
			return l;
		}
		if (!novo) {
			return l;
		}
		// a fila não chega à fita (o bloqueio sem a fila, ou a fila do outro lado da rua): o carro novo (um dos da fila), no meio da faixa da fita
		SplittableRandom n = new SplittableRandom(Povoados.mistura(sementeDoNovo ^ SAL_DO_NOVO));
		TipoDeCarro tipo = DA_FILA[n.nextInt(DA_FILA.length)];
		Frota.Sorteio s = Frota.sorteio(n, 0, false);
		float giro = n.nextInt(9) - 4;
		int amassado = Amassado.sortear(Amassado.Situacao.PARADO, n, n.nextBoolean());
		Frota.Cidade cf = Frota.cidade(rodovias, t);
		Mistura.Lugar lugar = t.via() == Via.AVENIDA ? Mistura.Lugar.AVENIDA
				: cf != null && cf.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		s = s.doTipo(tipo, lugar, cf, t.semente());
		Carro molde = new Carro(tipo, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, s.cor(), s.cor2(), s.ferrugem(), s.vidro(), 1, s.portaAberta(),
				s.portaFaltando(), tipo.filtrar(amassado), s.extras(), 0, s.semente());
		molde = Amassado.coerente(molde, new SplittableRandom(Povoados.mistura(s.semente() ^ SAL_DO_NOVO)));
		Carro entra = emCima(rodovias, t, f, sf, chegada, (f.ladoDe() + f.ladoAte()) / 2, giro, molde);
		if (entra != null && !encosta(rodovias, b, t, null, entra)) {
			l.add(new Cena(null, entra, b, f, "novo"));
		}
		return l;
	}

	/** O meio da fita ao longo da rua (a estação): o das células dela (o desenho fica no meio do bloco). */
	static double meioDaFita(FitaDePregos f) {
		double sf = 0;
		for (int[] k : f.celulas()) {
			sf += Povoados.posicao(f.t(), k[0] + 0.5, k[1] + 0.5).estacao();
		}
		return sf / f.celulas().size();
	}

	/**
	 * O carro da fila (que anda no sentido 'chegada') passou as rodas da frente por cima da fita (o eixo da frente na fita ou depois dela, a até
	 * o raio de uma roda)? "em_cima": a fita ficou debaixo dele (entre o eixo da frente e o para-choque de trás); "passou": ela ficou para trás (as
	 * quatro passaram); null: ele parou antes dela.
	 */
	static String passouPelaFita(Trecho t, Carro c, double sf, int chegada) {
		double yaw = Math.toRadians(c.rumo());
		double a = -c.tipo().eixoFrente / 16.0;
		double sEixo = Povoados.posicao(t, c.x() - Math.sin(yaw) * a, c.z() + Math.cos(yaw) * a).estacao();
		double sMeio = Povoados.posicao(t, c.x(), c.z()).estacao();
		double sTras = sMeio - chegada * c.tipo().comprimento / 32.0;
		if ((sEixo - sf) * chegada < -RODA_NA_FITA) {
			return null;
		}
		return (sf - sTras) * chegada >= 0 ? "em_cima" : "passou";
	}

	/** O rumo (o do jogo) de quem anda na rua no sentido dado, na estação s. */
	static float rumoDaRua(Trecho t, double s, int sentido) {
		double[] dir = Povoados.direcaoNaEstacao(t, Math.max(0, Math.min(t.comprimento(), s)));
		return (float) Math.toDegrees(Math.atan2(-dir[0] * sentido, dir[1] * sentido));
	}

	/**
	 * O carro 'molde' (o tipo, a pintura, o estado, as rodas no aro) parado com o eixo da frente no meio da fita (a estação sf), na faixa 'lado',
	 * virado para quem chega (mais o giro), assentado nas rodas pela rua; null se não assenta (a roda no ar, o bloco do meio numa célula da fita).
	 */
	static Carro emCima(Rodovias rodovias, Trecho t, FitaDePregos f, double sf, int chegada, double lado, float giro, Carro molde) {
		TipoDeCarro tipo = molde.tipo();
		// o eixo da frente fica a -eixoFrente px na frente do meio do carro, para o lado de quem chega
		double s = sf - chegada * (-tipo.eixoFrente / 16.0);
		if (s < 4 || s > t.comprimento() - 4) {
			return null;
		}
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double x = p[0] - dir[1] * lado;
		double z = p[1] + dir[0] * lado;
		float rumo = (float) (((rumoDaRua(t, s, chegada) + giro) % 360 + 360) % 360);
		Carro c = new Carro(tipo, x, z, Frota.degrau(rodovias.greide().altura(t, s)), rumo, 0, 0, Postura.Apoio.CHAO, molde.cor(), molde.cor2(),
				molde.ferrugem(), molde.vidro(), 1, molde.portaAberta(), molde.portaFaltando(), molde.amassado(), molde.extras(), molde.fila(),
				molde.semente());
		c = Frota.assentarNaPista(c, t, rodovias.greide(), rodovias.desgaste());
		if (c == null || !c.deRodas() || !Pegada.temMeio(c) || Frota.folgaDasRodas(c, t, rodovias.greide(), rodovias.desgaste()) > Frota.FOLGA_MAXIMA) {
			return null;
		}
		// o bloco do meio entra sempre: numa célula da fita, ele a apagaria
		for (int[] k : f.celulas()) {
			if (k[0] == c.mestreX() && k[1] == c.mestreZ()) {
				return null;
			}
		}
		return c;
	}

	/**
	 * O carro em cima da fita encosta em alguém ou no mobiliário? Os veículos: a LISTA QUE O MUNDO PÕE nos chunks que ele ocupa (o
	 * Estacionar.veiculosDoChunk, sem o filtro da coleta: o que ele tiraria conta também), menos o carro da fila que sai, calculada sem as cenas
	 * desta classe (a trava CALCULANDO: a conta não pede a si mesma) e sem os articulados (o Articulados.semOsArticulados: o articulado confere
	 * depois o carro daqui, e nunca o contrário; assim a ordem dos chunks não muda nada). O mobiliário e a vala: as reservas da rua (menos as dos
	 * bloqueios, onde a fila sempre ficou).
	 */
	static boolean encosta(Rodovias rodovias, Bloqueio b, Trecho t, Carro sai, Carro c) {
		Set<Long> chunks = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			chunks.add(((long) Math.floorDiv(cel.x(), 16) << 32) ^ (Math.floorDiv(cel.z(), 16) & 0xFFFFFFFFL));
		}
		List<Carro> outros = new ArrayList<>();
		boolean antes = CALCULANDO.get();
		CALCULANDO.set(true);
		try {
			Articulados.semOsArticulados(() -> {
				for (long k : chunks) {
					int cx = (int) (k >> 32) * 16;
					int cz = (int) k * 16;
					QuedasNaMetropole.NoChunk queda = QuedasNaMetropole.perto(rodovias, cx, cz, cx + 15, cz + 15);
					if (queda.engole(c)) {
						outros.add(c);
					}
					outros.addAll(Estacionar.veiculosDoChunk(rodovias, cx, cz, queda, false).carros());
				}
				return null;
			});
		} finally {
			CALCULANDO.set(antes);
		}
		outros.removeIf(o -> o.equals(sai));
		if (outros.contains(c) || NaFrente.encostaEmAlgum(c, outros)) {
			return true;
		}
		Sinalizacao s = rodovias.sinalizacaoDe(t);
		List<double[]> res = new ArrayList<>(s != null ? s.reservas(t) : List.of());
		res.addAll(Rua4R.reservas(rodovias, t));
		return Frota.encosta(c, t, res);
	}

	// ============================================================================================== a busca (o /dd veiculos4c)
	/** As cenas das cidades da busca (os bloqueios delas no retângulo), para a Busca4C2 (a mesma conta do mundo). */
	static void achar(Rodovias r, List<Planta> cidades, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		Set<Long> vistas = new HashSet<>();
		for (Planta p : cidades) {
			Povoado c = p instanceof PlantaDaMetropole m ? m.metropole() : ((PlantaDaVila) p).vila();
			if (!vistas.add(c.semente())) {
				continue;
			}
			for (Bloqueio b : r.bloqueios(c).lista()) {
				if (b.tipo() != Bloqueios.Tipo.POLICIA || b.x() < x0 - 40 || b.x() > x1 + 40 || b.z() < z0 - 40 || b.z() > z1 + 40) {
					continue;
				}
				for (Cena cena : daCidade(r, c, b)) {
					Carro e = cena.entra();
					if (e.x() >= x0 && e.x() <= x1 + 1 && e.z() >= z0 && e.z() <= z1 + 1) {
						l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(e.x(), e.chao(), e.z(), e.rumo(), String.format(Locale.ROOT,
								"%s na fita de pregos (%s, as rodas no aro) em (%.1f, %.1f, %.1f)", e.tipo().nome(), cena.jeito(), e.x(), e.chao(), e.z())),
								e, null, null));
					}
				}
			}
		}
	}

	// ============================================================================================== a vitrine (VitrineDa4C)
	/** Os itens da vitrine: o carro da fila em cima da fita esticada (o hatch e a picape dupla), as rodas no aro, o rumo dado. */
	public static List<Carro> vitrine(double x0, int passo, double z, double y, float rumo) {
		List<Carro> l = new ArrayList<>();
		TipoDeCarro[] tipos = {TipoDeCarro.HATCH, TipoDeCarro.PICAPE_DUPLA};
		int[] cores = {0x6E2A26, 0x3E4A5A};
		for (int i = 0; i < tipos.length; i++) {
			l.add(new Carro(tipos[i], x0 + i * passo, z, y, rumo, 0, 0, Postura.Apoio.CHAO, cores[i], -1, 2, 1, 1, -1, -1, 0, 0, 0, 0xF17AL + i));
		}
		return l;
	}

	/**
	 * A fita de pregos esticada debaixo das rodas da frente do carro da vitrine (o mesmo bloco da 4R, a facing da rua): a fileira de 3 células
	 * atravessada, no eixo da frente; nada para os outros itens.
	 */
	public static void porDaVitrine(WorldGenLevel level, Carro c, BlockPos.MutableBlockPos pos) {
		if (c == null || c.rodas() != 1 || c.tipo().categoria != TipoDeCarro.Categoria.CARRO || c.semente() < 0xF17AL || c.semente() > 0xF17AL + 8) {
			return;
		}
		double yaw = Math.toRadians(c.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		double a = -c.tipo().eixoFrente / 16.0;
		double cx = c.x() + fx * a;
		double cz = c.z() + fz * a;
		// a facing da fita é o rumo da rua (Rua4R: o desenho atravessa a facing): o carro ao longo de x pede a fita ao longo de z
		Direction facing = Math.abs(fx) > Math.abs(fz) ? Direction.EAST : Direction.NORTH;
		for (int k = -1; k <= 1; k++) {
			int bx = (int) Math.floor(cx - fz * k);
			int bz = (int) Math.floor(cz + fx * k);
			level.setBlock(pos.set(bx, (int) Math.floor(c.chao() + 1e-6), bz), BlocosDa4R.FITA_DE_PREGOS.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, facing).setValue(BlocosDa4R.FORMA_5, k == 1 ? BlocosDa4R.FITA_PONTA : BlocosDa4R.FITA_ESTICADA), 2);
		}
	}
}
