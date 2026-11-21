package com.devilsden.carros.loot;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.carros.Carro;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.resources.ResourceLocation;

/**
 * O PLANO DO LOOT DE UM VEÍCULO (a L2 da Alpha jogável, o pacote 1, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md,
 * a seção 1): para cada compartimento do tipo, a tabela da TabelasDoLoot e a semente do sorteio, ou nada (o vazio). Gravado na ficha onde
 * ela nasce (as 4 linhas do Estacionar) ou, no veículo de antes da L2, na primeira abertura: a mesma conta, a mesma resposta.
 * <p>
 * O QUE DECIDE: o tipo (a chance do compartimento, de 15 a 45%: a Q37) e o estado da ficha (a proposta da pesquisa-loot.md §5.6): o
 * compartimento atrás da tampa já aberta nasce vazio ("o aberto é o vazio"); uma porta aberta ou faltando (a 0 ou a 1) tira 30 pontos
 * de todos; o destroço (sem as rodas; a ferrugem 4 e 5 do avião) fica com no máximo 7%. ⛑ 21/11/2026 (a revisão independente da Alpha):
 * a tampa aberta (a porta 2) só esvaziava o compartimento dela na lista, mas o código também tirava os 30 pontos dos outros; vale a lista. O LUGAR (a viatura na delegacia) não chega às 4 linhas do
 * Estacionar: a lista-l2.md, a seção 6.
 * <p>
 * A SEMENTE: a do mundo e a da posição do bloco da ficha, com os sais da faixa da L2 (0xA1FA_12NN, o SaisTest): nenhum sorteio da geração
 * anda (a conta só lê a ficha e a posição), e nenhuma digital do Carros muda. Conta pura.
 */
public final class PlanoDoLoot {
	/** O sal do lugar (o mundo e a posição do bloco da ficha). */
	public static final long SAL_DO_LOOT_DOS_VEICULOS = 0xA1FA_1201L;
	/** O sal do "o compartimento tem algo?" (a chance). */
	public static final long SAL_DO_TEM_ALGO_DO_VEICULO = 0xA1FA_1202L;
	/** O sal da semente da tabela (o LootTableSeed do compartimento). */
	public static final long SAL_DA_SEMENTE_DO_VEICULO = 0xA1FA_1203L;
	/** Os pontos de vazio que uma porta aberta ou faltando acrescenta (a pesquisa-loot.md §5.6). */
	public static final double VAZIO_DA_PORTA = 0.30;
	/** A chance máxima do destroço (de 90 a 95% vazio). */
	public static final double CHANCE_DO_DESTROCO = 0.07;

	/** O plano de um compartimento: a tabela e a semente, ou a tabela null (o vazio). */
	public record Plano(Compartimento compartimento, @Nullable ResourceLocation tabela, long semente) {
	}

	private PlanoDoLoot() {
	}

	/**
	 * O plano de cada compartimento do veículo 'c' (a ficha) cujo bloco da ficha está em 'posicao' (o BlockPos.asLong) no mundo de semente
	 * 'sementeDoMundo'. 'cheio': todo compartimento com a tabela (a vitrine e os testes do dev), sem a chance nem o estado.
	 */
	public static List<Plano> planejar(Carro c, long sementeDoMundo, long posicao, boolean cheio) {
		List<Compartimento> ks = CompartimentosDoVeiculo.de(c.tipo(), c.extras());
		List<Plano> planos = new ArrayList<>(ks.size());
		long lugar = lugar(sementeDoMundo, posicao);
		for (Compartimento k : ks) {
			boolean tem = cheio || temAlgo(lugar, k, chance(k, c));
			planos.add(new Plano(k, tem ? k.tabela() : null, tem ? sementeDaTabela(lugar, k) : 0L));
		}
		return planos;
	}

	/**
	 * A chance de o compartimento ter algo, pelo tipo (a do compartimento) e pelo estado da ficha. Desde o pacote 2 (20/11/2026): o
	 * acessório que deixa o compartimento aberto no desenho (Compartimento.aberto: as folhas abertas, o contêiner aberto, a lateral rasgada,
	 * a porta do xadrez ou do shelter aberta ou arrancada) também esvazia, e o carro-forte queimado é destroço.
	 */
	public static double chance(Compartimento k, Carro c) {
		if (k.tampa() && c.portaAberta() == 2) {
			// a tampa já estava aberta: o de dentro já foi levado
			return 0;
		}
		if ((c.extras() & k.aberto()) != 0) {
			// o acessório deixa o compartimento aberto: o aberto é o vazio
			return 0;
		}
		double p = k.chance();
		// uma porta aberta ou faltando (a 0 ou a 1); a tampa (a 2) só esvazia o compartimento dela, acima
		if (c.portaAberta() == 0 || c.portaAberta() == 1 || c.portaFaltando() >= 0) {
			p = Math.max(p - VAZIO_DA_PORTA, p / 5);
		}
		if (destroco(c)) {
			p = Math.min(p, CHANCE_DO_DESTROCO);
		}
		return p;
	}

	/**
	 * O destroço: sem as rodas (a carcaça despida do lixão, a lataria no chão), a ferrugem do destroço e do queimado (a seção de avião) ou
	 * o acessório "queimado" (o carro-forte da 3C, desde o pacote 2).
	 */
	public static boolean destroco(Carro c) {
		return c.rodas() == 2 || c.ferrugem() >= 4 || (c.extras() & c.tipo().bit("queimado")) != 0;
	}

	/** A semente do lugar: o mundo e a posição do bloco da ficha, com o sal da L2. */
	public static long lugar(long sementeDoMundo, long posicao) {
		return Povoados.mistura(sementeDoMundo ^ posicao * 0x9E3779B97F4A7C15L ^ SAL_DO_LOOT_DOS_VEICULOS);
	}

	/** O compartimento tem algo? A chance, pela semente do lugar e pelo nome do compartimento (sempre a mesma resposta no mesmo lugar). */
	static boolean temAlgo(long lugar, Compartimento k, double chance) {
		if (chance >= 1.0) {
			return true;
		}
		long u = Povoados.mistura(lugar ^ SAL_DO_TEM_ALGO_DO_VEICULO ^ k.nome().hashCode() * 0xC2B2AE3D27D4EB4FL);
		return (u >>> 11) * 0x1.0p-53 < chance;
	}

	/** A semente da tabela do compartimento (nunca 0: o jogo trata a semente 0 como "sorteie qualquer uma"). */
	static long sementeDaTabela(long lugar, Compartimento k) {
		long s = Povoados.mistura(lugar ^ SAL_DA_SEMENTE_DO_VEICULO ^ k.nome().hashCode() * 0x165667B19E3779F9L);
		return s == 0 ? 1 : s;
	}
}
