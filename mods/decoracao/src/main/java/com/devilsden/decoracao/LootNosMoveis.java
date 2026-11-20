package com.devilsden.decoracao;

import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.TabelasDoLoot.Nivel;
import com.devilsden.ruinas.loot.TabelasDoLoot.Papel;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

/**
 * O LOOT NOS MÓVEIS FECHADOS (a L1 da Alpha jogável, o pacote 1, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l1p1.md;
 * o pedido do dono: "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter loot espalhado
 * ali dentro"). Um ajudante só, chamado onde o móvel nasce no mundo (o Mobiliar.por dos prédios, o Mobiliar.industria, o
 * InterioresDaBase.construir, o InterioresDoMetro.construir e a barricada do Rua3I) e na troca do baú da Construcao.
 * <p>
 * O QUE DECIDE: o móvel tem a ficha (o GuardaDaMobilia diz GUARDADO: os de hoje e os novos do pacote 2); está FECHADO (nem o aberto, nem o
 * tombado, nem o quebrado, nem a variante desenhada aberta ou arrombada: "o aberto é o vazio"); e o dado da posição passa na chance do
 * LUGAR (a Q37: de 20% no destruído a 35% no inteiro; 15% nos saqueados; 60% no paiol lacrado). A tabela é a do PAPEL do achado (o do
 * móvel, às vezes outro: a gaveta com os remédios, o facão no alto do guarda-roupa) no NÍVEL do lugar (TabelasDoLoot.doMovel); o cofre
 * fechado, o raro (TabelasDoLoot.COFRE_FECHADO).
 * <p>
 * A SEMENTE: a do mundo e a da posição do móvel, com os sais da faixa do pacote 1 da L1 (0xA1FA_1100 a 0xA1FA_117F; o pacote 2 tira de
 * 0xA1FA_1180 a 0xA1FA_11FF; o SaisTest): nenhum sorteio da decoração anda (a conta só lê o móvel e a posição), e nenhuma digital muda. A
 * semente da tabela nunca é 0 (o jogo trata a 0 como "sorteie qualquer uma"). Conta pura, salvo o gravar (a ficha no mundo).
 * <p>
 * Os números são PROPOSTA do agente (a lista); a medida no jogo acerta.
 */
public final class LootNosMoveis {
	/** O sal do lugar (a semente do mundo e a posição do móvel). */
	static final long SAL_DO_LOOT_DOS_MOVEIS = 0xA1FA_1101L;
	/** O sal do "o móvel tem algo?" (a chance do lugar). */
	static final long SAL_DO_TEM_ALGO_DO_MOVEL = 0xA1FA_1102L;
	/** O sal da semente da tabela (o LootTableSeed do móvel). */
	static final long SAL_DA_SEMENTE_DO_MOVEL = 0xA1FA_1103L;
	/** O sal do achado de outro papel (a gaveta com os remédios, o facão no guarda-roupa). */
	static final long SAL_DO_ACHADO_DO_MOVEL = 0xA1FA_1104L;
	/** O sal do estado do móvel que a rede de segurança põe no lugar do baú do jogo. */
	static final long SAL_DA_REDE = 0xA1FA_1105L;

	/** A chance do fechado no lugar inteiro (o estado 1): a Q37. */
	public static final double CHANCE_NO_INTEIRO = 0.35;
	/** A chance do fechado no lugar destruído (o estado 0): "o prédio destruído com menos". */
	public static final double CHANCE_NO_DESTRUIDO = 0.20;
	/** A chance no metrô (sem o estado). */
	public static final double CHANCE_NO_METRO = 0.25;
	/** A chance nos saqueados (a cena saqueada, a vendinha saqueada, o paiol arrombado, a partida às pressas). */
	public static final double CHANCE_NOS_SAQUEADOS = 0.15;
	/** A chance no paiol lacrado (tudo em ordem: o achado bom da base). */
	public static final double CHANCE_NO_PAIOL_LACRADO = 0.60;
	/** A chance na barricada dos moradores (a geladeira e o guarda-roupa de pé na pista, o Rua3I). */
	public static final double CHANCE_NA_BARRICADA = 0.20;
	/** A chance do cofre FECHADO ter a tabela do cofre (nem todo cofre fechado tem algo: nada com cara de padrão). */
	public static final double CHANCE_DO_COFRE_FECHADO = 0.80;
	/** A variante do cofre fechado e intacto (as 0 a 3 são as arrombadas: Escritorio4D.cofre). */
	public static final int COFRE_FECHADO = 4;

	/** O nível da indústria (a categoria do galpão). */
	public static final Nivel NIVEL_DA_INDUSTRIA = Nivel.T1;
	/** O nível da base militar (o pedido: "a base militar (T4...)"). */
	public static final Nivel NIVEL_DA_BASE = Nivel.T4;
	/** O nível do metrô (o serviço público). */
	public static final Nivel NIVEL_DO_METRO = Nivel.T1;
	/** O lugar do metrô: o T1, sem o estado. */
	public static final Lugar NO_METRO = new Lugar(NIVEL_DO_METRO, CHANCE_NO_METRO);
	/** O lugar da barricada dos moradores na pista (o Rua3I.barricada: a geladeira e o guarda-roupa da casa): o T0, 20%. */
	public static final Lugar NA_BARRICADA = new Lugar(Nivel.T0, CHANCE_NA_BARRICADA);

	/** O achado de outro papel: o papel e a chance (o dado da posição). */
	record Achado(Papel papel, double chance) {
	}

	/**
	 * O ACHADO DE OUTRO PAPEL de cada móvel (PROPOSTA, aceita pelo integrador em 20/11/2026): a variedade dentro do papel, e os 25 papel × nível
	 * com móvel (sem ele, a ARMA de T0 a T2 e o REMÉDIO de T0 e de T4 ficariam sem nenhum). O móvel sem a linha guarda só o papel dele.
	 */
	static final Map<Mobilia, List<Achado>> ACHADOS = Map.ofEntries(
			// a caixinha de remédios no armário da cozinha
			Map.entry(Mobilia.ARMARIO_DE_COZINHA, List.of(new Achado(Papel.REMEDIO, 0.15))),
			// o facão no alto do guarda-roupa
			Map.entry(Mobilia.GUARDA_ROUPA, List.of(new Achado(Papel.ARMA, 0.08))),
			// o armário do segurança; o kit de primeiros socorros (a ressalva de 20/11/2026: o REMÉDIO de T3 sem nenhum móvel)
			Map.entry(Mobilia.ARMARIO_DE_ACO, List.of(new Achado(Papel.ARMA, 0.06), new Achado(Papel.REMEDIO, 0.06))),
			// o facão de mato do resgate; a marmita do plantão (a ressalva: a COMIDA de T2 sem nenhum móvel)
			Map.entry(Mobilia.ARMARIO_DE_BOMBEIRO, List.of(new Achado(Papel.ARMA, 0.12), new Achado(Papel.COMIDA, 0.10))),
			// o kit de primeiros socorros do soldado
			Map.entry(Mobilia.BAU_DE_PE_DE_CAMA, List.of(new Achado(Papel.REMEDIO, 0.15))),
			// a gaveta dos remédios
			Map.entry(Mobilia.GAVETEIRO, List.of(new Achado(Papel.REMEDIO, 0.15))),
			Map.entry(Mobilia.CRIADO_MUDO, List.of(new Achado(Papel.REMEDIO, 0.20))),
			// o lanche esquecido na gaveta do arquivo
			Map.entry(Mobilia.ARQUIVO_DE_ACO, List.of(new Achado(Papel.COMIDA, 0.08))),
			// a marmita guardada na geladeira das vacinas
			Map.entry(Mobilia.GELADEIRA_DE_VACINAS, List.of(new Achado(Papel.COMIDA, 0.10))),
			// o facão na bancada
			Map.entry(Mobilia.BANCADA_DE_FERRAMENTAS, List.of(new Achado(Papel.ARMA, 0.10))),
			// o tambor de mantimentos
			Map.entry(Mobilia.TAMBOR, List.of(new Achado(Papel.COMIDA, 0.15))));

	/**
	 * O lugar onde o móvel nasce: o NÍVEL (T0 a casa ... T4 a base), a CHANCE do fechado e, no paiol, o PAPEL de todos os guardados dele
	 * (null: o do achado de cada móvel).
	 */
	public record Lugar(Nivel nivel, double chance, @Nullable Papel papel) {
		public Lugar(Nivel nivel, double chance) {
			this(nivel, chance, null);
		}

		/** O mesmo lugar com outra chance. */
		public Lugar comChance(double outra) {
			return new Lugar(this.nivel, outra, this.papel);
		}
	}

	/** O que o móvel guarda: a tabela e a semente do sorteio (gravadas na ficha; o jogo sorteia na primeira abertura). */
	public record Plano(ResourceLocation tabela, long semente) {
	}

	private LootNosMoveis() {
	}

	// ------------------------------------------------------------------------------------------------------------------- o lugar

	/** A chance do fechado pelo estado do lugar (1 o inteiro, 0 o destruído): de 20 a 35% (a Q37). */
	public static double chance(double estado) {
		double e = Math.max(0, Math.min(1, estado));
		return CHANCE_NO_DESTRUIDO + (CHANCE_NO_INTEIRO - CHANCE_NO_DESTRUIDO) * e;
	}

	/**
	 * O nível do prédio pelo tipo (a categoria do Arquiteto, a mesma do baú da Construcao); o tipo sem categoria (a praça, o parque, a feira,
	 * os tanques, o pórtico, a plataforma, a rotatória) é o T1 (o serviço público).
	 */
	public static Nivel nivel(Predio.Tipo tipo) {
		String categoria = Arquiteto.categoriaDoLoot(tipo);
		Nivel n = categoria == null ? null : TabelasDoLoot.nivel(categoria);
		return n == null ? Nivel.T1 : n;
	}

	/** O lugar do prédio: o nível do tipo e a chance do estado dele. */
	public static Lugar doPredio(Predio p) {
		return new Lugar(nivel(p.tipo()), chance(p.estado()));
	}

	// ------------------------------------------------------------------------------------------------------------------- a conta

	/**
	 * O vazio pelo desenho: o estado aberto, tombado ou quebrado, e a variante desenhada aberta, arrombada ou sem o que guardar (o armário de
	 * aço 2 e 3, o de bombeiro 3 e 4, o baú de brinquedos 4 a 11, o guarda-volumes 6 a 11, a geladeira de vacinas 1, o cofre 0 a 3 e as dos
	 * guardados novos). ⚑ O contrato com o pacote 2 (o integrador, 20/11/2026): a regra é a do GuardaDaMobilia.vazioPeloDesenho (a costura do
	 * merge do alpha-l1p2, 20/11/2026; antes, a mesma regra para os 19 morava aqui).
	 */
	public static boolean vazioPeloDesenho(Mobilia m, Mobilia.Estado e, int variante) {
		return GuardaDaMobilia.vazioPeloDesenho(m, e, variante);
	}

	/** O quanto da chance a variante fechada deixa: a metade no guarda-volumes metade arrombado (as variantes 3 a 5); o resto, inteira. */
	static double daVariante(Mobilia m, int variante) {
		return m == Mobilia.GUARDA_VOLUMES && variante >= 3 && variante <= 5 ? 0.5 : 1.0;
	}

	/**
	 * O plano do móvel 'm' (no estado 'e', na variante) posto em (x, y, z) no mundo de semente 'sementeDoMundo', no 'lugar': a tabela e a
	 * semente, ou null (o vazio: sem a ficha, o vazio pelo desenho ou o dado que não passou). Sempre a mesma resposta no mesmo lugar.
	 */
	@Nullable
	public static Plano planejar(Mobilia m, Mobilia.Estado e, int variante, int x, int y, int z, long sementeDoMundo, @Nullable Lugar lugar) {
		if (lugar == null || !GuardaDaMobilia.temFicha(m) || vazioPeloDesenho(m, e, variante)) {
			return null;
		}
		long h = lugar(sementeDoMundo, x, y, z);
		boolean cofre = m == Mobilia.COFRE_ARROMBADO;
		double chance = cofre ? CHANCE_DO_COFRE_FECHADO : lugar.chance() * daVariante(m, variante);
		if (dado(h ^ SAL_DO_TEM_ALGO_DO_MOVEL) >= chance) {
			return null;
		}
		ResourceLocation tabela = cofre ? TabelasDoLoot.COFRE_FECHADO
				: TabelasDoLoot.doMovel(lugar.papel() != null ? lugar.papel() : papel(m, h), lugar.nivel());
		return new Plano(tabela, sementeDaTabela(h));
	}

	/**
	 * O papel do achado do móvel no lugar 'h' (o lugar(...)): o do GuardaDaMobilia (o pacote 2 é dono dele) ou, pelo dado da posição, o
	 * outro do ACHADOS.
	 */
	public static Papel papel(Mobilia m, long h) {
		List<Achado> achados = ACHADOS.get(m);
		if (achados != null) {
			// um dado só para os achados do móvel: cada um na sua faixa, em seguida (as chances somam menos de 1)
			double u = dado(h ^ SAL_DO_ACHADO_DO_MOVEL);
			double ate = 0;
			for (Achado a : achados) {
				ate += a.chance();
				if (u < ate) {
					return a.papel();
				}
			}
		}
		return doGuarda(GuardaDaMobilia.papel(m));
	}

	/** O papel da tabela pelo papel do GuardaDaMobilia (os mesmos nomes; um papel novo que a L0 ainda não tem vira o GERAL). */
	static Papel doGuarda(GuardaDaMobilia.Papel p) {
		for (Papel q : Papel.values()) {
			if (q.name().equals(p.name())) {
				return q;
			}
		}
		return Papel.GERAL;
	}

	/**
	 * A TROCA (a L1): a gravação do baú da Construcao com a tabela de um dos 14 de hoje vira a do papel do achado do móvel 'm' no MESMO nível
	 * (o da categoria), com a MESMA semente; sem tabela (o saqueado), ou com um id que não é dos 14, fica como está. Devolve uma cópia.
	 */
	public static CompoundTag trocarTabela(CompoundTag conteudo, Mobilia m, long sementeDoMundo, int x, int y, int z) {
		if (!conteudo.contains(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, 8) || !GuardaDaMobilia.temFicha(m)) {
			return conteudo;
		}
		Nivel n = TabelasDoLoot.nivel(ResourceLocation.tryParse(conteudo.getString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG)));
		if (n == null) {
			return conteudo;
		}
		CompoundTag t = conteudo.copy();
		t.putString(RandomizableContainerBlockEntity.LOOT_TABLE_TAG, TabelasDoLoot.doMovel(papel(m, lugar(sementeDoMundo, x, y, z)), n).toString());
		return t;
	}

	/** O estado do móvel que a rede de segurança põe no lugar do baú (o gasto em 60%; nunca tombado). */
	static Mobilia.Estado estadoDaRede(long sementeDoMundo, int x, int y, int z) {
		return dado(lugar(sementeDoMundo, x, y, z) ^ SAL_DA_REDE) < 0.6 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	/** A semente do lugar: o mundo e a posição do móvel, com o sal da L1. */
	static long lugar(long sementeDoMundo, int x, int y, int z) {
		return Povoados.mistura(sementeDoMundo ^ BlockPos.asLong(x, y, z) * 0x9E3779B97F4A7C15L ^ SAL_DO_LOOT_DOS_MOVEIS);
	}

	/** A semente da tabela do móvel (nunca 0). */
	static long sementeDaTabela(long h) {
		long s = Povoados.mistura(h ^ SAL_DA_SEMENTE_DO_MOVEL);
		return s == 0 ? 1 : s;
	}

	/** Um dado em [0, 1) da semente. */
	static double dado(long semente) {
		return (Povoados.mistura(semente) >>> 11) * 0x1.0p-53;
	}

	// ------------------------------------------------------------------------------------------------------------------- o mundo

	/**
	 * Grava o plano do móvel recém-posto em 'pos' na ficha dele (a tabela e a semente; o jogo sorteia na primeira abertura). Na geração, o
	 * getBlockEntity cria a ficha pendente ("DUMMY") do bloco; nunca o getItem aqui (o sorteio sem o mundo do bloco quebraria). Diz se gravou.
	 */
	public static boolean gravar(WorldGenLevel level, BlockPos pos, Mobilia m, Mobilia.Estado e, int variante, @Nullable Lugar lugar) {
		if (lugar == null || !GuardaDaMobilia.temFicha(m)) {
			return false;
		}
		Plano p = planejar(m, e, variante, pos.getX(), pos.getY(), pos.getZ(), level.getSeed(), lugar);
		if (p == null || !(level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity ficha)) {
			return false;
		}
		ficha.setLootTable(p.tabela(), p.semente());
		return true;
	}
}
