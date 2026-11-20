package com.devilsden.ruinas.guardam;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.devilsden.ruinas.loot.TabelasDoLoot.Papel;

import net.minecraft.resources.ResourceLocation;

/**
 * OS BLOCOS DAS RUÍNAS QUE GUARDAM (a frente L3 da Alpha jogável, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l3.md): os
 * 23 candidatos, cada um com a decisão (guarda ou não) e a razão, e, nos que guardam, as formas que guardam (a propriedade do estado e os
 * valores, pelo nome serializado), a tabela da {@link TabelasDoLoot}, a chance do lugar e o valor da forma aberta (ou null: a marca no anexo
 * do chunk). A regra do dono: "Todos os blocos de decoração que, teoricamente, conseguem guardar um item dentro deles também vão ter loot"
 * (03-alpha-jogavel.md:74-75); o "não guarda" só com a razão do desenho.
 * <p>
 * Só dados (nenhum bloco do jogo aqui: o teste confere a lista sem o jogo); quem liga ao bloco de verdade é o {@link RuinasQueGuardam}. Tudo
 * além das palavras do dono é PROPOSTA do agente (as chances, as formas, os grupos); o número medido no jogo vale.
 */
public final class CandidatosDasRuinas {
	/** Como os blocos de um lugar se juntam: o sorteio é um só, no bloco-chave do grupo. */
	public enum Grupo {
		/** um bloco só */
		UM,
		/** a ponta da porta do contêiner: 2 de largura e 2 de altura (Conteiner) */
		PORTA_DO_CONTEINER,
		/** a grade de 3 × 2 (a banca de jornal, com o CIMA: 3 × 2 × 2; a caçamba de entulho): as partes 0 a 2 na frente, 3 a 5 atrás */
		GRADE_3X2,
		/** dois de alto (o guichê): o bloco-chave é o de baixo */
		DUAS_ALTURAS
	}

	/** Por onde o achado sai: a face clicada, a frente do bloco (a FACING) ou por cima. */
	public enum Saida {
		CLIQUE, FRENTE, CIMA
	}

	/**
	 * Uma forma que guarda.
	 *
	 * @param propriedade o nome da propriedade do estado (null: todo estado do bloco guarda)
	 * @param valores     os valores que guardam (o nome serializado: "0", "porta", "true"...)
	 * @param tabela      a tabela da {@link TabelasDoLoot}
	 * @param chance      a chance de o lugar ter algo (de 0 a 1)
	 * @param aberta      o valor da mesma propriedade depois de vasculhado (a forma aberta do desenho), ou null: a marca no anexo
	 */
	public record Forma(@Nullable String propriedade, List<String> valores, ResourceLocation tabela, double chance, @Nullable String aberta) {
		public Forma {
			valores = List.copyOf(valores);
		}

		/** O estado com este valor guarda? */
		public boolean guarda(@Nullable String valor) {
			return this.propriedade == null || valor != null && this.valores.contains(valor);
		}
	}

	/**
	 * Um candidato.
	 *
	 * @param id     o caminho do id (devilsden_ruinas:ID)
	 * @param guarda a decisão
	 * @param razao  o porquê (no que guarda, o que ele guarda; no que não guarda, a razão do desenho)
	 * @param grupo  como os blocos dele se juntam
	 * @param saida  por onde o achado sai
	 * @param formas as formas que guardam (vazia no que não guarda), na ordem em que se confere
	 */
	public record Candidato(String id, boolean guarda, String razao, Grupo grupo, Saida saida, List<Forma> formas) {
		public Candidato {
			formas = List.copyOf(formas);
		}
	}

	private static final ResourceLocation ARMA = TabelasDoLoot.vasculhar(Papel.ARMA);
	private static final ResourceLocation ROUPA = TabelasDoLoot.vasculhar(Papel.ROUPA);
	private static final ResourceLocation GERAL = TabelasDoLoot.vasculhar(Papel.GERAL);
	private static final ResourceLocation COMIDA = TabelasDoLoot.vasculhar(Papel.COMIDA);

	/** Os 23 candidatos, na ordem da lista (lista-l3.md, a seção 2). */
	public static final List<Candidato> TODOS = List.of(
			guarda("conteiner", "a porta FECHADA guarda a carga (2 x 2 por contêiner: um sorteio, abre as 4); o lado é a chapa e a aberta mostra o "
					+ "escuro vazio", Grupo.PORTA_DO_CONTEINER, Saida.FRENTE, forma("parte", List.of("porta"), TabelasDoLoot.CARGA, 0.10, "aberta")),
			guarda("caixa_militar", "a fechada (forma 0) guarda o armamento da base; a aberta, a da tampa no chão, a arrombada e a desmanchada "
					+ "mostram o vazio", Grupo.UM, Saida.CLIQUE, forma("forma", List.of("0"), ARMA, 0.35, "1")),
			nao("cunhetes_vazios", "o nome e o desenho dizem vazias (as latas de munição vazias)"),
			guarda("equipamento_de_soldado", "a mochila fechada (formas 0 e 1) e o saco de lona (2) guardam; o capacete (3 a 5) é a peça, não "
					+ "guarda nada, e o de boca para cima mostra o vazio", Grupo.UM, Saida.CLIQUE,
					forma("forma", List.of("0", "1"), ARMA, 0.20, null), forma("forma", List.of("2"), ROUPA, 0.25, null)),
			nao("galoes", "é líquido (o galão de combustível)"),
			guarda("gavetas_do_cofre", "as portinhas FECHADAS da textura (~30% das 16) guardam o raro do banco; as abertas são o vazio",
					Grupo.UM, Saida.CLIQUE, forma(null, List.of(), GERAL, 0.08, null)),
			nao("porta_do_cofre", "é a porta (redonda, aberta a 90 graus): o de dentro do cofre são as gavetas"),
			nao("caixa_eletronico", "o desenho é o cofre vazio (a porta arrancada da dobradiça, ou a frente toda arrancada); o dinheiro não é loot "
					+ "da Alpha"),
			guarda("porta_objetos", "o fechado (estado 0) guarda o que se deixou na porta giratória; o aberto mostra o miolo vazio", Grupo.UM,
					Saida.CLIQUE, forma("estado", List.of("0"), GERAL, 0.25, "1")),
			nao("gaiola_de_botijoes", "o conteúdo são os botijões desenhados (a cheia, a metade) ou nada (a vazia, a aberta, a tombada, a "
					+ "amassada); o botijão não é loot da Alpha"),
			lixeira("lixeira_suspensa"),
			lixeira("lixeira_de_grade"),
			lixeira("lixeira_com_tampa"),
			guarda("cacamba_de_lixo", "a inteira e a gasta (a tampa fechada ou entreaberta) guardam o lixo; a tombada e a sem tampa mostram o "
					+ "dentro escuro e vazio", Grupo.UM, Saida.CLIQUE, forma("estado", List.of("inteira", "gasta"), TabelasDoLoot.LIXO, 0.60, null)),
			guarda("cacamba_de_entulho", "a cheia, a metade, a tombada e a furada têm o entulho à mostra (quase sempre nada); a vazia mostra o "
					+ "fundo enferrujado", Grupo.GRADE_3X2, Saida.CIMA, forma("estado", List.of("0", "1", "3", "4"), TabelasDoLoot.ENTULHO, 0.50, null)),
			nao("tambor", "o tambor de óleo é líquido"),
			nao("contentor_ibc", "o desenho diz vazio (o tanque de 1.000 L; líquido)"),
			nao("bombona", "o desenho diz vazia (o barril de 200 L; líquido)"),
			nao("latao_de_leite", "o desenho diz vazio (o latão de leite; líquido)"),
			guarda("banca_de_jornal", "a fechada (as portas abaixadas) guarda e passa à aberta e revirada (as 12); a queimada, fechada, guarda o "
					+ "pouco que o fogo deixou; a aberta, a arrombada e a só armação mostram o vazio", Grupo.GRADE_3X2, Saida.FRENTE,
					forma("estado", List.of("0"), GERAL, 0.40, "1"), forma("estado", List.of("3"), GERAL, 0.10, null)),
			guarda("banca_da_feira", "os caixotes mostram o de dentro: a fruta seca (a seca e a da balança) é comida, a podre (a podre, a tombada "
					+ "e a do chão) é o lixo; a vazia mostra o fundo dos caixotes", Grupo.UM, Saida.CLIQUE,
					forma("forma", List.of("seca"), COMIDA, 0.30, "vazia"), forma("forma", List.of("balanca"), COMIDA, 0.20, null),
					forma("forma", List.of("podre"), TabelasDoLoot.LIXO, 0.40, null),
					forma("forma", List.of("tombada", "chao"), TabelasDoLoot.LIXO, 0.30, null)),
			nao("maquina_de_bilhetes", "o de dentro é o bilhete e a moeda (papel e dinheiro, fora do loot da Alpha); a arrombada mostra o cofre "
					+ "vazio"),
			guarda("guiche", "o vidro inteiro ou trincado fecha a concha do troco e o balcão (o que o bilheteiro deixou, raro); sem o vidro, a "
					+ "bilheteria aberta e revirada", Grupo.DUAS_ALTURAS, Saida.CLIQUE, forma("estado", List.of("0", "1"), GERAL, 0.10, null)));

	private CandidatosDasRuinas() {
	}

	/** Os que guardam, na ordem da lista. */
	public static List<Candidato> queGuardam() {
		return TODOS.stream().filter(Candidato::guarda).toList();
	}

	/** O candidato pelo caminho do id, ou null. */
	@Nullable
	public static Candidato de(String id) {
		for (Candidato c : TODOS) {
			if (c.id().equals(id)) {
				return c;
			}
		}
		return null;
	}

	private static Candidato guarda(String id, String razao, Grupo grupo, Saida saida, Forma... formas) {
		return new Candidato(id, true, razao, grupo, saida, List.of(formas));
	}

	private static Candidato nao(String id, String razao) {
		return new Candidato(id, false, razao, Grupo.UM, Saida.CLIQUE, List.of());
	}

	private static Candidato lixeira(String id) {
		return guarda(id, "a CHEIA (a sacola dentro) guarda o lixo, em qualquer estado; a vazia mostra o cesto vazio", Grupo.UM, Saida.CLIQUE,
				forma("cheia", List.of("true"), TabelasDoLoot.LIXO, 0.60, "false"));
	}

	private static Forma forma(@Nullable String propriedade, List<String> valores, ResourceLocation tabela, double chance, @Nullable String aberta) {
		return new Forma(propriedade, valores, tabela, chance, aberta);
	}
}
