package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeSet;
import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * OS VEÍCULOS MILITARES (M4A4, 15/10/2026; o pedido do dono de 08/10/2026: "bases militares e os veículos associados: jeeps,
 * helicópteros, aviões militares e caminhões militares"; o plano: docs/design/estudos/expansao/militares.md, 1.2). Esta é a API para
 * as etapas seguintes (a base, o bloqueio das rodovias, a queda militar): elas escolhem o ponto, o rumo e o estado, e daqui sai o
 * veículo pronto, como o Estacionar faz com os carros:
 * <pre>
 * Carro c = Militares.montar(TipoDeCarro.JIPE, x, z, chao, rumo, grau, semente_da_base, semente_do_veiculo);   // conta pura
 * Militares.colocar(level, c, x0, z0);            // no gancho Estrada.DEPOIS: só as células do chunk (x0, z0)
 * Militares.Transporte t = Militares.transporte(2, x, z, chao, rumo, grau, semente_da_base, semente);  // o avião de transporte
 * t.colocar(level, x0, z0);                        // as seções dele no chunk
 * </pre>
 * Os tipos (Categoria.MILITAR, fora da rua: a Mistura nunca os sorteia) são o JIPE, o CAMINHAO_MILITAR, o BLINDADO, o HELICOPTERO e
 * o CACA; o avião de TRANSPORTE é a família do turbo-hélice regional (Intermunicipais.TURBOELICE: o curto, n = 1, e o longo, n = 2) com
 * a pintura militar (sem tipo novo). A pintura é o Pinturas.militar (a família de cor e a camuflagem pela semente da base: os veículos
 * da mesma base combinam).
 * <p>
 * O GRAU (o estado; proposta do agente): 0 o PARADO (abandonado em fila no pátio: a ferrugem, os pneus murchos às vezes, o vidro
 * trincado), 1 o AVARIADO (sem as rodas em parte, a porta aberta ou faltando, os amassados da batida; o rotor torto; o caça sem o
 * canopi) e 2 o DESTRUÍDO (sem rodas, os amassados pesados; os de terra virados em 35% e o helicóptero deitado de lado em 40%, sem o
 * rotor; o caça de barriga; o rotor e a cauda partidos). Sem fogo nem lava (a regra do dono): o destruído é o queimado de antes, não a
 * chama. Tudo sai de sorteios à parte pela semente do veículo; a mesma conta dá sempre o mesmo veículo.
 */
public final class Militares {
	/** Os tipos militares (os de terra e as aeronaves), na ordem do enum. */
	public static final List<TipoDeCarro> TIPOS = List.of(TipoDeCarro.JIPE, TipoDeCarro.CAMINHAO_MILITAR, TipoDeCarro.BLINDADO, TipoDeCarro.HELICOPTERO,
			TipoDeCarro.CACA);
	/** O grau maior (0 parado, 1 avariado, 2 destruído). */
	public static final int DESTRUIDO = 2;
	/** Os sais dos sorteios do veículo militar (a família 0xA4_00xx: a base e a camuflagem são 0xA4_0001 a 0xA4_0003, no Pinturas). */
	static final long SAL_ESTADO = 0xA4_0010L;
	static final long SAL_PINTURA = 0xA4_0011L;
	static final long SAL_TRANSPORTE = 0xA4_0012L;

	private Militares() {
	}

	/** É um tipo militar? */
	public static boolean militar(TipoDeCarro t) {
		return t != null && t.militar();
	}

	/**
	 * O VEÍCULO MILITAR no ponto (x, z: o meio dele, em blocos; 'chao': a altura do chão firme debaixo dele, o topo do bloco), virado
	 * para o 'rumo' (o yaw do jogo: 0 sul, 90 oeste, 180 norte, 270 leste), no 'grau' (0 a 2), com a pintura da base ('base') e o resto
	 * pela 'semente'. Conta pura: a mesma entrada dá o mesmo veículo. O chão é plano debaixo dele (o pátio da base, a pista).
	 */
	public static Carro montar(TipoDeCarro tipo, double x, double z, double chao, float rumo, int grau, long base, long semente) {
		if (!militar(tipo)) {
			throw new IllegalArgumentException(tipo + " não é um tipo militar");
		}
		int g = Math.max(0, Math.min(DESTRUIDO, grau));
		SplittableRandom q = new SplittableRandom(semente ^ SAL_ESTADO * 0x9E3779B97F4A7C15L);
		Pinturas.Pintura p = Pinturas.militar(tipo, base, new SplittableRandom(semente ^ SAL_PINTURA * 0x9E3779B97F4A7C15L));
		int extras = p.extras();
		int ferrugem = ferrugem(g, q);
		int vidro = sorteio(q, VIDRO[g]);
		int rodas = sorteio(q, RODAS[g]);
		double vp = q.nextDouble();
		int aberta = vp < ABERTA[g] ? (tipo.portas & 3) == 3 ? q.nextInt(2) : (tipo.portas & TipoDeCarro.TAMPA) != 0 ? 2 : -1 : -1;
		int faltando = vp >= ABERTA[g] && vp < ABERTA[g] + FALTANDO[g] && (tipo.portas & 3) == 3 ? q.nextInt(2) : -1;
		float rolagem = 0;
		boolean aeronave = tipo.deCaixas();
		if (!aeronave && g == DESTRUIDO && q.nextDouble() < VIRA) {
			rolagem = q.nextDouble() < 0.3 ? 180 : q.nextBoolean() ? 90 : -90;
		}
		if (tipo == TipoDeCarro.HELICOPTERO && g == DESTRUIDO && q.nextDouble() < DEITA_O_HELICOPTERO) {
			rolagem = q.nextBoolean() ? 90 : -90;
		}
		extras = estragar(tipo, extras, g, rolagem, q);
		if (aeronave) {
			// as aeronaves não têm rodas no grupo (o trem do caça é um acessório) nem amassam
			rodas = 0;
		}
		int amassado = 0;
		if (!aeronave) {
			Amassado.Situacao s = g == 0 ? Amassado.Situacao.PARADO : q.nextBoolean() ? Amassado.Situacao.DE_FRENTE : Amassado.Situacao.ATRAVESSADO;
			amassado = Amassado.sortear(s, q, q.nextBoolean());
			amassado = Amassado.daPostura(amassado, rolagem, Postura.Apoio.CHAO, q);
		}
		Carro c = new Carro(tipo, x, z, chao, rumo, 0, rolagem, Postura.Apoio.CHAO, p.cor(), p.cor2(), ferrugem, vidro, rodas, aberta, faltando,
				amassado, extras, 0, semente);
		return Amassado.coerente(c, q);
	}

	/** O mesmo, com o grau pela semente (o parado 60%, o avariado 30%, o destruído 10%) e a pintura pela própria semente. */
	public static Carro montar(TipoDeCarro tipo, double x, double z, double chao, float rumo, long semente) {
		double u = new SplittableRandom(semente ^ 0xA4_0013L).nextDouble();
		return montar(tipo, x, z, chao, rumo, u < 0.6 ? 0 : u < 0.9 ? 1 : 2, semente, semente);
	}

	// os sorteios do estado, por grau (proposta do agente)
	private static final double[][] VIDRO = {{0.40, 0.45, 0.15}, {0.15, 0.45, 0.40}, {0.0, 0.30, 0.70}};
	private static final double[][] RODAS = {{0.70, 0.20, 0.10}, {0.30, 0.40, 0.30}, {0.0, 0.30, 0.70}};
	private static final double[] ABERTA = {0.08, 0.25, 0.10};
	private static final double[] FALTANDO = {0.02, 0.10, 0.30};
	/** O de terra destruído que virou (capotado 30%, de lado 70%). */
	static final double VIRA = 0.35;
	/** O helicóptero destruído deitado de lado (sem o rotor). */
	static final double DEITA_O_HELICOPTERO = 0.4;

	private static int sorteio(SplittableRandom q, double[] pesos) {
		double u = q.nextDouble();
		for (int i = 0; i < pesos.length; i++) {
			u -= pesos[i];
			if (u < 0) {
				return i;
			}
		}
		return pesos.length - 1;
	}

	/** A ferrugem pelo grau: a de serviço (pouca 25%, média 40%, muita 35%) no parado; um grau a mais no avariado em 40% e no destruído. */
	private static int ferrugem(int g, SplittableRandom q) {
		int f = Pinturas.ferrugemDeServico(q);
		if (g == 2 || g == 1 && q.nextDouble() < 0.4) {
			f = Math.min(3, f + 1);
		}
		return f;
	}

	/**
	 * Os acessórios pelo estado: o virado perde os do teto (TipoDeCarro.extrasDoTeto) e a capota e o para-brisa do jipe; o avariado e
	 * o destruído entortam ou arrancam o rotor, partem a cauda, perdem o canopi, o trem do caça (de barriga) e a lona; o helicóptero
	 * deitado fica sem o rotor (as pás entrariam no chão). Depois, as regras de novo (Pinturas.coerenteMilitar).
	 */
	static int estragar(TipoDeCarro t, int extras, int g, float rolagem, SplittableRandom q) {
		int e = extras;
		boolean virado = Math.abs(rolagem) >= 20;
		if (virado) {
			e &= ~t.extrasDoTeto;
			e &= ~(t.bit("capota") | t.bit("para_brisa") | t.bit("rotor") | t.bit("rotor_torto"));
		}
		if (g >= 1) {
			if ((e & t.bit("rotor")) != 0 && q.nextDouble() < (g == 1 ? 0.5 : 0.8)) {
				e = (e & ~t.bit("rotor")) | (q.nextDouble() < 0.6 && !virado ? t.bit("rotor_torto") : 0);
			}
			if ((e & t.bit("canopi")) != 0 && q.nextDouble() < 0.5) {
				e = (e & ~t.bit("canopi")) | (q.nextBoolean() ? t.bit("canopi_aberto") : 0);
			}
			if ((e & t.bit("lona")) != 0 && q.nextDouble() < 0.5) {
				e = (e & ~t.bit("lona")) | t.bit("lona_rasgada");
			}
		}
		if (g == DESTRUIDO) {
			if ((e & t.bit("cauda")) != 0 && q.nextDouble() < 0.6) {
				e = (e & ~t.bit("cauda")) | (q.nextDouble() < 0.7 ? t.bit("cauda_partida") : 0);
			}
			// o caça destruído fica de barriga (sem o trem); o capô de lona e a rede vão embora com o resto
			e &= ~(t.bit("trem") | t.bit("canopi"));
			if (q.nextDouble() < 0.5) {
				e &= ~(t.bit("lona") | t.bit("lona_rasgada") | t.bit("capota"));
			}
		}
		return Pinturas.coerenteMilitar(t, e, q);
	}

	// ================================================================================================= pôr no mundo

	/**
	 * Põe o veículo militar no chunk de (x0, z0): só as células dele, o bloco do meio com a ficha (a porta de correr do helicóptero toda
	 * aberta quando a ficha diz: o Mecanismo.REPOUSO). É o mesmo do Estacionar (o pedaço só onde está livre: o ar, a planta, o entulho);
	 * quem chama é o gancho Estrada.DEPOIS de cada chunk, como o Estacionar. Devolve se pôs algum bloco.
	 */
	public static boolean colocar(WorldGenLevel level, Carro c, int x0, int z0) {
		return Estacionar.colocar(level, c, Mecanismo.REPOUSO, x0, z0, new BlockPos.MutableBlockPos(), null);
	}

	/** Os chunks (ChunkPos.asLong) que as células do veículo tocam: quem põe fora da geração (a vitrine) chama o colocar em cada um. */
	public static Set<Long> chunks(Carro c) {
		Set<Long> s = new TreeSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			s.add(ChunkPos.asLong(cel.x() >> 4, cel.z() >> 4));
		}
		return s;
	}

	/** Põe o veículo inteiro (todos os chunks que ele toca: os comandos do devilsden_dev; na geração, o colocar de cada chunk). */
	public static boolean colocarInteiro(WorldGenLevel level, Carro c) {
		boolean fez = false;
		for (long ch : chunks(c)) {
			fez |= colocar(level, c, ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16);
		}
		return fez;
	}

	// ======================================================================================== o avião de transporte

	/**
	 * O AVIÃO DE TRANSPORTE montado: as seções (com a ordem e as células que são de cada uma, Montagem.donos), o meio do avião no mundo
	 * (o grupo da ficha) e o comprimento (1 o curto, 2 o longo).
	 */
	public record Transporte(List<Carro> secoes, int[] ordens, double[] centro, List<Set<Long>> donos, int comprimento) {
		/** Põe as seções no chunk de (x0, z0) (cada uma só nas células dela: o Estacionar com o grupo). */
		public boolean colocar(WorldGenLevel level, int x0, int z0) {
			boolean fez = false;
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int i = 0; i < this.secoes.size(); i++) {
				Estacionar.Grupo g = new Estacionar.Grupo(this.centro, this.ordens[i], this.donos.get(i));
				fez |= Estacionar.colocar(level, this.secoes.get(i), Mecanismo.REPOUSO, x0, z0, pos, g);
			}
			return fez;
		}

		/** Os chunks que as células do avião tocam. */
		public Set<Long> chunks() {
			Set<Long> s = new TreeSet<>();
			for (Set<Long> d : this.donos) {
				for (long k : d) {
					s.add(ChunkPos.asLong(BlockPos.getX(k) >> 4, BlockPos.getZ(k) >> 4));
				}
			}
			return s;
		}

		/** Põe o avião inteiro (os comandos do devilsden_dev). */
		public boolean colocarInteiro(WorldGenLevel level) {
			boolean fez = false;
			for (long ch : this.chunks()) {
				fez |= this.colocar(level, ChunkPos.getX(ch) * 16, ChunkPos.getZ(ch) * 16);
			}
			return fez;
		}
	}

	/**
	 * O AVIÃO DE TRANSPORTE (o plano: "a família turboélice de hoje com a pintura militar: nenhum modelo novo"): o turbo-hélice regional
	 * de 'comprimento' 1 (o curto) ou 2 (o longo), parado nas três rodas no chão plano 'chao', o meio em (x, z), no 'rumo'; 'grau' 0 ou 1
	 * (o desgaste do Intermunicipais.acabamento: a ferrugem, os vidros, as hélices; o de barriga e o partido ficam para as cenas das
	 * próximas etapas). A pintura é a militar: o corpo, a asa e a nacele na mesma cor (o cinza-azulado, o oliva ou o cinza da base),
	 * sem a faixa da companhia (a variante 0 da pintura 2).
	 */
	public static Transporte transporte(int comprimento, double x, double z, double chao, float rumo, int grau, long base, long semente) {
		FamiliaDeAviao f = FamiliasDeAviao.porId(Intermunicipais.TURBOELICE);
		int n = Math.max(1, Math.min(2, comprimento));
		int g = Math.max(0, Math.min(1, grau));
		Pinturas.Pintura pintura = Pinturas.militar(TipoDeCarro.CACA, base, new SplittableRandom(semente ^ SAL_TRANSPORTE * 0x9E3779B97F4A7C15L));
		int cor = pintura.cor();
		Function<Montagem.Parte, Montagem.Acabamento> civil = Intermunicipais.acabamento(f, n, semente, g, false, PinturasDeAviao.Classe.REGIONAL, cor,
				base);
		Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
			Montagem.Acabamento a = civil.apply(p);
			return new Montagem.Acabamento(cor, cor, PinturasDeAviao.SEM, a.ferrugem(), a.vidro(), a.rodas(), a.amassado(), a.portaAberta(),
					a.portaFaltando(), a.extrasMais(), a.extrasMenos());
		};
		List<Montagem.Parte> partes = Montagem.partes(f, n, false, semente);
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(f, n, Intermunicipais.apoiosDeRodas(), List.of(), null, PoseNosApoios.guardas(partes, ac),
				(px, pz) -> chao, x, z, rumo, PoseNosApoios.Faixa.PARADO);
		Montagem.Pose pose = r.pose();
		double[] centro = Montagem.centro(f, n, pose);
		List<Carro> secoes = new ArrayList<>();
		int[] ordens = new int[partes.size()];
		for (int i = 0; i < partes.size(); i++) {
			Montagem.Parte p = partes.get(i);
			secoes.add(Montagem.carro(p, pose, ac.apply(p), semente));
			ordens[i] = p.ordem();
		}
		return new Transporte(secoes, ordens, centro, Montagem.donos(secoes, ordens), n);
	}
}
