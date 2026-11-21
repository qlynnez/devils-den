package com.devilsden.carros.loot;

import java.text.Normalizer;
import java.util.Locale;

import net.minecraft.resources.ResourceLocation;

/**
 * Um COMPARTIMENTO de um tipo de veículo (a L2 da Alpha jogável, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md): o
 * nome (a chave na ficha), o título da tela, o lado por onde se abre, a tabela da TabelasDoLoot (as Ruínas), os lugares da tela (5, 9, 18
 * ou 27), a chance de ter loot (a Q37: de 15 a 45% pelo tipo; o vazio do compartimento inteiro é da L2) e se ele fica atrás da TAMPA do
 * desenho (abrir passa a ficha à porta aberta 2: o sinal do "já vasculhado").
 * <p>
 * Desde o pacote 2 (20/11/2026): 'aberto' são os bits dos acessórios do tipo que deixam o compartimento ABERTO no desenho (as folhas
 * abertas da ambulância de caixa, o contêiner aberto da carreta, a lateral rasgada do carro-forte): com um deles ligado na ficha, o
 * compartimento nasce vazio (o aberto é o vazio, a regra do dono; o PlanoDoLoot.chance).
 */
public record Compartimento(String nome, String titulo, Zona zona, ResourceLocation tabela, int lugares, double chance, boolean tampa, int aberto) {
	/** O compartimento que nenhum acessório abre (o do pacote 1). */
	public Compartimento(String nome, String titulo, Zona zona, ResourceLocation tabela, int lugares, double chance, boolean tampa) {
		this(nome, titulo, zona, tabela, lugares, chance, tampa, 0);
	}

	/** O prefixo das chaves de tradução dos títulos (o en_us.json e o pt_br.json do Carros). */
	public static final String PREFIXO_DA_CHAVE = "devilsden_carros.compartimento.";

	/**
	 * A CHAVE DE TRADUÇÃO do título da tela (a revisão independente da Alpha, 21/11/2026: o título ia fixo em português): o prefixo e o
	 * título sem acento, em minúsculas, com "_" no lugar do que não é letra nem número ("Porta-malas": porta_malas). Pelo título e não pelo
	 * nome, porque o mesmo nome tem dois títulos ("entrega": o baú de entrega da moto e a caixa de entrega). O texto de cada língua fica no
	 * en_us.json e no pt_br.json do Carros (o TitulosDosCompartimentosTest confere as duas).
	 */
	public String chave() {
		return chaveDoTitulo(this.titulo);
	}

	/** A chave de tradução de um título (a conta do {@link #chave}). */
	public static String chaveDoTitulo(String titulo) {
		String semAcento = Normalizer.normalize(titulo, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
		return PREFIXO_DA_CHAVE + semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
	}

	/** O mesmo, aberto também pelos acessórios 'bits' (os do TipoDeCarro.bit). */
	public Compartimento abertoPor(int bits) {
		return new Compartimento(this.nome, this.titulo, this.zona, this.tabela, this.lugares, this.chance, this.tampa, this.aberto | bits);
	}

	/**
	 * Por onde o compartimento se abre: POR TRÁS (o z do clique no modelo, em pixels do meio, maior ou igual ao corte do tipo), PELA FRENTE
	 * E PELO LADO (abaixo do corte), ou de qualquer lado (TODAS: o tipo de um compartimento só, o salão do ônibus, a cabine do jipe). Desde o
	 * pacote 2, a ALTURA, nas seções de avião: ABAIXO do piso da cabine (BAIXO: o porão) ou ACIMA dele (CIMA: a cabine, o bagageiro de mão,
	 * a cozinha de bordo).
	 */
	public enum Zona {
		TRAS, FRENTE, TODAS, BAIXO, CIMA
	}
}
