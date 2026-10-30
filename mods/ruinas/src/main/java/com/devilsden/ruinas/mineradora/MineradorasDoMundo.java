package com.devilsden.ruinas.mineradora;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.energia.LinhasDoMundo;
import com.devilsden.ruinas.energia.SubestacoesDasCidades;
import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.energia.TorresDaLinha;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.mineradora.Mineradoras.Sitio;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;

import net.minecraft.server.level.ServerLevel;

/**
 * AS MINERADORAS DE UM MUNDO (a decoração parte 3, a frente 1M, 18/10/2026): o sítio de cada mina (Mineradoras, a conta pura) e a planta
 * (PlantaDaMineradora), feitos uma vez e guardados, e o que o resto pergunta por retângulo (o contrato do plano-onda1): o mod Carros (o
 * NaMineradora, da 1C: os lugaresDoCaminhao), o terreno reservado (o reservado, inscrito no DevilsDenRuinas), o dev (IrNaMineradora) e o
 * medidor (as minas). Um objeto por Rodovias, guardado no próprio Rodovias (o Rodovias.sitioDaVariacao, como o aterro sanitário).
 * <p>
 * ⚑ A ordem de leitura (o nível 7): o sítio lê os povoados, a ferrovia, os aeroportos, as pistas, as quedas, os distritos (e os silos deles),
 * as bases e os bloqueios militares, os presídios, os postos, os ATERROS SANITÁRIOS, as SUBESTAÇÕES, as TORRES de alta tensão, o chão cru e a
 * altura do greide na junção; a planta lê o sítio, os postos perto do acesso e os sítios das outras minas. Nenhuma conta de antes lê as minas.
 * A dona pode acrescentar à API; trocar, só com o integrador.
 */
public final class MineradorasDoMundo {
	private static final int PLANTAS = 48;
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;
	/** A folga do ocupa em volta do alcance. */
	public static final int FOLGA_DO_OCUPA = 8;

	/** Nenhuma mineradora (o mundo sem a conta). */
	public static final MineradorasDoMundo NENHUMA = new MineradorasDoMundo(null, null, t -> List.of());

	/** A cena do caminhão fora de estrada na mina. */
	public enum Cena {
		/** Parado na linha de estacionamento, de frente para a leira. */
		PARADO,
		/** Com o rachão na caçamba. */
		CARREGADO,
		/** Sem um pneu, o eixo no calço. */
		SEM_PNEU,
		/** Na oficina, sem os pneus de trás, nos cavaletes. */
		NA_OFICINA,
		/** Tombado de lado na leira (um por mina, no máximo). */
		TOMBADO
	}

	/** O lugar de um caminhão fora de estrada: o meio (x, z), o chão y (o primeiro bloco de ar), o rumo (o yaw do jogo: 0 sul, 90 oeste), a cena e o número da frota pintado (de 1 a 99, um por mina). */
	public record LugarDoCaminhao(double x, double z, int y, float rumo, Cena cena, int frota) {
	}

	/** Uma mina (o dev e o medidor): o núcleo, o chão, a grande (3 a 5 bancadas) ou a pequena, o estado e a assinatura do desenho. */
	public record Mina(int x0, int z0, int x1, int z1, int y, boolean grande, double estado, String assinatura) {
	}

	private final Mineradoras minas;
	private final Povoados povoados;
	private final Function<Trecho, List<Predio>> postos;
	private final Map<Long, Optional<PlantaDaMineradora>> plantas = new ConcurrentHashMap<>();
	private final Map<Long, List<PlantaDaMineradora>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<PlantaDaMineradora>> mais) {
			return this.size() > 2048;
		}
	};

	/** As minas de um mundo de conta: a Mineradoras pronta e os postos de cada rodovia (o acesso desvia deles). */
	public MineradorasDoMundo(Mineradoras minas, Povoados povoados, Function<Trecho, List<Predio>> postos) {
		this.minas = minas;
		this.povoados = povoados;
		this.postos = postos;
	}

	/** As mineradoras do mundo do Rodovias (guardadas no próprio Rodovias: Rodovias.sitioDaVariacao). */
	public static MineradorasDoMundo de(Rodovias rodovias) {
		return rodovias.sitioDaVariacao(MineradorasDoMundo.class, MineradorasDoMundo::criar);
	}

	/** As mineradoras do mundo do jogo (as do Rodovias dele). */
	public static MineradorasDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** As minas de um Rodovias novo (só o de(Rodovias) chama, pelo sitioDaVariacao: um por mundo). */
	static MineradorasDoMundo criar(Rodovias r) {
		Pistas pistas = r.pistas().pistas();
		QuedasDoMundo quedas = r.quedas();
		Industrias.Caixas dasPistas = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Pistas.Sitio s : pistas.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		Industrias.Caixas dasQuedas = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (QuedasDoMundo.Queda q : quedas.perto(x0, z0, x1, z1, folga)) {
				c.add(q.caixa());
			}
			return c;
		};
		Function<Trecho, List<Predio>> postos = t -> r.plantaDaRodovia(t).predios();
		Industrias.Caixas dosPostos = (x0, z0, x1, z1, folga) -> IndustriasDoMundo.postosPerto(r.povoados(), postos, x0, z0, x1, z1, folga);
		Industrias industrias = new Industrias(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm, dasPistas,
				dasQuedas, dosPostos);
		Industrias.Caixas dosDistritos = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Industrias.Sitio s : industrias.sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		BasesDoMundo militares = r.bases();
		Industrias.Caixas dasBases = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (Bases.Sitio s : militares.bases().sitiosPerto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		Industrias.Caixas dosBloqueios = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (BloqueiosMilitares.Bloqueio b : militares.bloqueiosPerto(x0, z0, x1, z1, folga)) {
				c.add(b.caixa());
			}
			return c;
		};
		Presidios presidios = r.presidios().presidios();
		Industrias.Caixas dosPresidios = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			if (presidios != null) {
				for (Presidios.Sitio s : presidios.sitiosPerto(x0, z0, x1, z1, folga)) {
					c.add(s.alcance());
				}
			}
			return c;
		};
		// o nível 7: os aterros sanitários (o nível 5), as subestações e o pé das torres (o 6)
		AterrosSanitarios aterros = AterrosSanitariosDoMundo.de(r).aterros();
		Industrias.Caixas dosAterros = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			if (aterros != null) {
				for (AterrosSanitarios.Sitio s : aterros.sitiosPerto(x0, z0, x1, z1, folga)) {
					c.add(s.alcance());
				}
			}
			return c;
		};
		SubestacoesDoMundo subestacoes = SubestacoesDoMundo.de(r);
		Industrias.Caixas dasSubestacoes = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (SubestacoesDasCidades.Sitio s : subestacoes.perto(x0, z0, x1, z1, folga)) {
				c.add(s.alcance());
			}
			return c;
		};
		LinhasDoMundo linhas = LinhasDoMundo.de(r);
		Industrias.Caixas dasTorres = (x0, z0, x1, z1, folga) -> {
			List<int[]> c = new ArrayList<>();
			for (LinhasDoMundo.TorreNaLinha t : linhas.torres(x0, z0, x1, z1, folga)) {
				c.add(TorresDaLinha.retangulo(t.torre().x(), t.torre().z(), t.torre().giro()));
			}
			return c;
		};
		Mineradoras m = new Mineradoras(r.povoados(), r.ferrovias(), r.aeroportos().aeroportos(), r.vulcoes(), r.greide()::chaoEm,
				j -> alturaDaJuncao(r.povoados(), r.greide(), r.desgaste(), j), dasPistas, dasQuedas, dosDistritos, dasBases, dosPresidios, dosPostos,
				dosBloqueios, dosAterros, dasSubestacoes, dasTorres, c -> comSilos(industrias, c));
		return new MineradorasDoMundo(m, r.povoados(), postos);
	}

	/** O distrito industrial da cidade tem a planta dos silos (a pedreira de calcário que alimentava o forno)? */
	static boolean comSilos(Industrias industrias, Povoado c) {
		Industrias.Sitio s = industrias.sitio(c);
		if (s == null) {
			return false;
		}
		for (Industrias.LoteLocal l : s.desenho().lotes()) {
			if (l.tipo() == Industrias.TipoDePlanta.SILOS) {
				return true;
			}
		}
		return false;
	}

	/** A altura do asfalto da rodovia na junção do acesso candidato (o jeito do aterro): SEM_JUNCAO se o trecho não é achado ou sumiu ali. */
	static int alturaDaJuncao(Povoados povoados, Greide greide, Desgaste desgaste, double[] a) {
		Trecho t = trechoDaJuncao(povoados, a);
		if (t == null) {
			return Mineradoras.SEM_JUNCAO;
		}
		double meia = PlantaDaMineradora.MEIO_ACESSO + PlantaDaMineradora.TALUDE_DO_ACESSO + 2;
		for (double e = a[7] - meia; e <= a[7] + meia; e += 1) {
			if (desgaste.destruido(t, e)) {
				return Mineradoras.SEM_JUNCAO;
			}
		}
		return (int) Math.floor(greide.altura(t, a[7]));
	}

	/** O trecho da rodovia da junção do acesso candidato, ou null (a semente comparada como double: o acesso guarda só 53 bits). */
	static Trecho trechoDaJuncao(Povoados povoados, double[] a) {
		int x = (int) Math.floor(a[4]);
		int z = (int) Math.floor(a[5]);
		for (Trecho t : povoados.trechosPerto(x - 16, z - 16, x + 16, z + 16, 16)) {
			if (!t.rua() && !t.ferrovia() && (double) t.semente() == a[6]) {
				return t;
			}
		}
		return null;
	}

	/** A conta dos sítios (null na NENHUMA). */
	public Mineradoras minas() {
		return this.minas;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	/** A planta da mina da cidade (null se ela não tem), feita uma vez e guardada. */
	public PlantaDaMineradora planta(Povoado cidade) {
		if (this.minas == null) {
			return null;
		}
		Sitio s = this.minas.sitio(cidade);
		return s == null ? null : this.planta(s);
	}

	private PlantaDaMineradora planta(Sitio s) {
		if (RegraDoArranjo.antes()) {
			// a regra de antes (só as provas) nunca lê nem guarda: a guardada é a de hoje, e a de antes guardada valeria para quem viesse depois
			// (a ordem dos testes; a revisão do arranjo, 30/10/2026)
			return this.nova(s);
		}
		long chave = s.cidade().semente();
		Optional<PlantaDaMineradora> guardada = this.plantas.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		if (this.plantas.size() > PLANTAS) {
			this.plantas.clear();
		}
		PlantaDaMineradora p = PlantaDaMineradora.de(s, this.povoados, this.lotesAEvitar(s));
		Optional<PlantaDaMineradora> antes = this.plantas.putIfAbsent(chave, Optional.of(p));
		return antes != null ? antes.orElse(null) : p;
	}

	/** A planta do sítio feita de novo, sem guardar (só as provas da digital, na regra de antes do arranjo: RegraDoArranjo). */
	PlantaDaMineradora nova(Sitio s) {
		return PlantaDaMineradora.de(s, this.povoados, this.lotesAEvitar(s));
	}

	/** O que o acesso não atravessa: o núcleo com a mistura das OUTRAS minas e os postos perto dos acessos candidatos. */
	private List<int[]> lotesAEvitar(Sitio s) {
		List<int[]> lotes = new ArrayList<>();
		if (s.acessos().isEmpty()) {
			return lotes;
		}
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] t : s.acessos()) {
			for (int k = 0; k <= 4; k += 2) {
				c[0] = Math.min(c[0], t[k]);
				c[1] = Math.min(c[1], t[k + 1]);
				c[2] = Math.max(c[2], t[k]);
				c[3] = Math.max(c[3], t[k + 1]);
			}
		}
		int m = Mineradoras.MISTURA;
		for (Sitio o : this.minas.sitiosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 16)) {
			if (o.cidade().semente() != s.cidade().semente()) {
				lotes.add(new int[] {o.x0() - m, o.z0() - m, o.x1() + m, o.z1() + m});
			}
		}
		for (Trecho t : this.povoados.trechosPerto((int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3]), 64)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (Predio p : this.postos.apply(t)) {
				lotes.add(new int[] {p.x0(), p.z0(), p.x1(), p.z1()});
			}
		}
		return lotes;
	}

	/** As plantas cujo alcance (o núcleo, a mistura e o acesso), alargado de 'folga', encosta no retângulo. */
	public List<PlantaDaMineradora> perto(int x0, int z0, int x1, int z1, double folga) {
		if (this.minas == null) {
			return List.of();
		}
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<PlantaDaMineradora> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, PlantaDaMineradora> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (PlantaDaMineradora p : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(p.cidade().semente(), p);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = new ArrayList<>();
			for (Sitio s : this.minas.sitiosPerto(x0, z0, x1, z1, folga)) {
				candidatas.add(this.planta(s));
			}
		}
		List<PlantaDaMineradora> saida = new ArrayList<>();
		for (PlantaDaMineradora p : candidatas) {
			int[] a = p.alcance();
			if (a[0] - folga <= x1 && a[2] + folga >= x0 && a[1] - folga <= z1 && a[3] + folga >= z0) {
				saida.add(p);
			}
		}
		return saida;
	}

	/** O retângulo encosta numa mina, no acesso dela ou na folga em volta (FOLGA_DO_OCUPA)? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return !this.perto(x0, z0, x1, z1, FOLGA_DO_OCUPA).isEmpty();
	}

	/** O retângulo encosta no terreno de alguma mina (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return this.minas != null && !this.minas.sitiosPerto(x0, z0, x1, z1, 0).isEmpty();
	}

	/** Os lugares dos caminhões fora de estrada cujo meio cai no retângulo. */
	public List<LugarDoCaminhao> lugaresDoCaminhao(int x0, int z0, int x1, int z1) {
		List<LugarDoCaminhao> saida = new ArrayList<>();
		for (PlantaDaMineradora p : this.perto(x0, z0, x1, z1, 0)) {
			for (LugarDoCaminhao l : p.lugaresDoCaminhao()) {
				if (l.x() >= x0 && l.x() < x1 + 1 && l.z() >= z0 && l.z() < z1 + 1) {
					saida.add(l);
				}
			}
		}
		return saida;
	}

	/** As minas que encostam no retângulo (o núcleo; o dev e o medidor). */
	public List<Mina> minas(int x0, int z0, int x1, int z1) {
		List<Mina> saida = new ArrayList<>();
		for (PlantaDaMineradora p : this.perto(x0, z0, x1, z1, 0)) {
			Sitio s = p.sitio();
			if (s.x0() <= x1 && s.x1() >= x0 && s.z0() <= z1 && s.z1() >= z0) {
				// a assinatura do desenho: a forma, o arranjo (o conserto da onda 1, 25/10/2026) e o tamanho
				saida.add(new Mina(s.x0(), s.z0(), s.x1(), s.z1(), s.altura(), s.grande(), s.estado(), p.forma() + "_" + p.arranjo() + "_" + s.largura() + "x"
						+ s.fundo()));
			}
		}
		return saida;
	}

	private List<PlantaDaMineradora> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<PlantaDaMineradora> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<PlantaDaMineradora> lista = new ArrayList<>();
		for (Sitio s : this.minas.sitiosPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO)) {
			lista.add(this.planta(s));
		}
		List<PlantaDaMineradora> imutavel = List.copyOf(lista);
		synchronized (this.porRegiao) {
			List<PlantaDaMineradora> antes = this.porRegiao.putIfAbsent(chave, imutavel);
			return antes != null ? antes : imutavel;
		}
	}
}
