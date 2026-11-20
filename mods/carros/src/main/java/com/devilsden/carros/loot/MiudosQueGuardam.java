package com.devilsden.carros.loot;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.TabelasDoLoot.Papel;

import net.minecraft.resources.ResourceLocation;

/**
 * OS MIÚDOS DO CARROS QUE GUARDAM (a L2 da Alpha jogável, o pacote 2, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md,
 * a seção 3): a mala, as malas novas e as rachadas, a bolsa de viagem, a bolsa de resgate, o carrinho de bordo (o de pé e o enterrado), a
 * caixa de isopor, o malote e o estojo de violão. O dono: "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro
 * deles também vão ter loot" (docs/design/03-alpha-jogavel.md:74-75). Os outros miúdos (a chapa retorcida, o desencarcerador, as cédulas,
 * o luminoso de táxi, a peça de bicicleta, o calço, o rolo de mangueira, o cilindro de ar) não guardam nada.
 * <p>
 * Cada um VASCULHA pelo Vasculhar da L0 (o BlocoMiudo.use): o clique solta até 3 pilhas da tabela do papel (a chance é do lugar) e passa à
 * FORMA ABERTA do desenho, ou marca no anexo do chunk quando o desenho não tem forma aberta (a mala de bordo, o carrinho enterrado). A
 * forma que já é aberta, murcha, estourada ou espalhada é o VAZIO PELO DESENHO (o aberto é o vazio): o clique responde "Já foi revirado."
 * sem sortear. Conta pura: o nome do bloco (o do registro, sem o mod) dá a regra.
 */
public final class MiudosQueGuardam {
	/**
	 * A regra de um miúdo: a tabela do vasculhar, a chance de o lugar ter algo, a forma que ele vira depois de vasculhado (-1: nenhuma, a
	 * marca vai ao anexo do chunk) e as formas que já são o vazio pelo desenho (os bits 1 << forma).
	 */
	public record Regra(ResourceLocation tabela, double chance, int formaAberta, int vazias) {
		/** A forma 'f' já é o vazio pelo desenho? */
		public boolean vazia(int f) {
			return (this.vazias & (1 << f)) != 0;
		}
	}

	private static final Map<String, Regra> REGRAS = new LinkedHashMap<>();

	static {
		ResourceLocation roupa = TabelasDoLoot.vasculhar(Papel.ROUPA);
		ResourceLocation comida = TabelasDoLoot.vasculhar(Papel.COMIDA);
		ResourceLocation geral = TabelasDoLoot.vasculhar(Papel.GERAL);
		ResourceLocation remedio = TabelasDoLoot.vasculhar(Papel.REMEDIO);
		// as malas: a roupa (as formas no lab/gera_destrocos.py, lab/gera_miudos_2c.py e lab/gera_miudos_4c2.py)
		REGRAS.put("mala", new Regra(roupa, 0.30, 2, 1 << 2));
		REGRAS.put("mala_de_bordo", new Regra(roupa, 0.30, -1, 0));
		REGRAS.put("mala_grande", new Regra(roupa, 0.35, 2, 1 << 2));
		REGRAS.put("mala_de_bordo_rachada", new Regra(roupa, 0.25, 2, 1 << 2));
		REGRAS.put("mala_grande_rachada", new Regra(roupa, 0.25, 2, 1 << 2));
		// a bolsa de viagem: cheia, murcha (vazia), aberta com a roupa saindo
		REGRAS.put("bolsa_de_viagem", new Regra(roupa, 0.35, 2, 1 << 1 | 1 << 2));
		// a mochila de resgate: fechada, aberta com os bolsos abertos, tombada de lado (fechada)
		REGRAS.put("bolsa_de_resgate", new Regra(remedio, 0.30, 1, 1 << 1));
		// o carrinho de bordo: fechado, com a porta aberta (as prateleiras vazias), tombado com as gavetinhas espalhadas
		REGRAS.put("carrinho_de_bordo", new Regra(comida, 0.40, 1, 1 << 1 | 1 << 2));
		// o meio enterrado na areia: de pé, inclinado, tombado (as portas presas na areia: sem forma aberta)
		REGRAS.put("carrinho_de_bordo_enterrado", new Regra(comida, 0.25, -1, 0));
		// a caixa de isopor: fechada com a fita, aberta, quebrada com os farelos
		REGRAS.put("caixa_de_isopor", new Regra(comida, 0.45, 1, 1 << 1 | 1 << 2));
		// o malote do carro-forte: fechado, aberto e vazio (murcho), rasgado
		REGRAS.put("malote", new Regra(geral, 0.35, 1, 1 << 1 | 1 << 2));
		// o estojo de violão: fechado, aberto vazio, aberto com o violão
		REGRAS.put("estojo_de_violao", new Regra(geral, 0.25, 2, 1 << 1 | 1 << 2));
	}

	/** Os miúdos que não guardam nada (a lista: a razão de cada um). */
	public static final List<String> FORA = List.of("chapa_retorcida", "desencarcerador", "cedulas", "luminoso_de_taxi", "peca_de_bicicleta",
			"calco_de_roda", "rolo_de_mangueira", "cilindro_de_ar");

	private MiudosQueGuardam() {
	}

	/** A regra do miúdo pelo nome do bloco (o caminho do registro, sem o "devilsden_carros:"), ou null: ele não guarda. */
	@Nullable
	public static Regra de(String nome) {
		return REGRAS.get(nome);
	}

	/** Os nomes dos que guardam, na ordem da lista. */
	public static List<String> nomes() {
		return List.copyOf(REGRAS.keySet());
	}
}
