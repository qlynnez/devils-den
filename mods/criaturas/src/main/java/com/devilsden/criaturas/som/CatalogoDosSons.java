package com.devilsden.criaturas.som;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * O CATÁLOGO DOS SONS DA CRIATURA (a V6 da Alpha jogável, 20/11/2026; a {@code lista-v6.md}): os NOMES dos eventos (o que o Java toca) e as
 * camadas de cada um. Conta pura, sem o jogo (o teste o confere contra o {@code sounds.json}).
 * <p>
 * O que cada evento TOCA (os cortes das tomadas, o tom e o peso de cada entrada) é DADO: a lista {@code lab/criaturas/sons_da_criatura.json},
 * que o {@code lab/sons_da_criatura.py} transforma nos .ogg, no {@code sounds.json} e nos créditos. Trocar um som (as tomadas novas do dono,
 * a reserva CC0, os sons do jogo por referência: o portão da licença, a Q15) não muda nenhuma linha daqui. O evento novo, sim: a linha no
 * {@link Som} e o evento na lista.
 */
public final class CatalogoDosSons {
	/** As camadas pela distância de quem ouve (a lista-v6, 2): o arquivo de cada uma é o mesmo corte, filtrado. */
	public enum Camada {
		/** abaixo de 16 blocos: o corte inteiro */
		PERTO("perto", 24),
		/** de 16 a 32: o passa-baixa de 4 kHz */
		MEDIO("medio", 48),
		/** de 32 a 96, o alcance fixo: o passa-baixa de 1,2 kHz */
		LONGE("longe", 96);

		private final String nome;
		private final int atenuacao;

		Camada(String nome, int atenuacao) {
			this.nome = nome;
			this.atenuacao = atenuacao;
		}

		/** O nome no {@code sounds.json} e na pasta dos .ogg. */
		public String nome() {
			return this.nome;
		}

		/** O {@code attenuation_distance} das entradas (a atenuação linear do OpenAL vai a zero nesta distância). */
		public int atenuacao() {
			return this.atenuacao;
		}
	}

	private static final Set<Camada> TRES = EnumSet.allOf(Camada.class);
	private static final Set<Camada> PERTO_E_MEDIO = EnumSet.of(Camada.PERTO, Camada.MEDIO);
	private static final Set<Camada> SO_PERTO = EnumSet.of(Camada.PERTO);
	private static final Set<Camada> SO_LONGE = EnumSet.of(Camada.LONGE);

	/** Os sons. O nome do evento no {@code sounds.json} é {@code criatura.<nome>.<camada>}; a legenda, {@code subtitles.devilsden_criaturas.<nome>}. */
	public enum Som {
		/** a voz da faixa dos estalos (a parada, a da caça, a da procura) */
		VOZ_ESTALOS("voz.estalos", TRES, false),
		VOZ_RESPIRACAO("voz.respiracao", TRES, false),
		VOZ_GEMIDO("voz.gemido", TRES, false),
		VOZ_ASPERA("voz.aspera", TRES, false),
		/** o alarme ("achou você") da família: o aviso do bote (o evento 102) nas que têm o gene */
		ALARME_FAMILIA("alarme.familia", PERTO_E_MEDIO, false),
		/** o alarme só dela: a entrada é o gene {@code alarme} (0 a 15) */
		ALARME_PROPRIO("alarme.proprio", PERTO_E_MEDIO, false),
		BOTE("bote", PERTO_E_MEDIO, false),
		GRITO("grito", TRES, false),
		LEVANTAR("levantar", PERTO_E_MEDIO, false),
		RECUO("recuo", PERTO_E_MEDIO, false),
		/** o golpe sem efeito (o evento 105): o baque surdo */
		SEM_EFEITO("sem_efeito", SO_PERTO, false),
		FERIDA("ferida", PERTO_E_MEDIO, false),
		ATORDOADO("atordoado", PERTO_E_MEDIO, false),
		QUEIMAR("queimar", PERTO_E_MEDIO, false),
		/** o sair da terra (a voz; a terra é o som do jogo por referência) */
		TERRA("terra", TRES, false),
		ENTERRAR("enterrar", PERTO_E_MEDIO, false),
		/** a camada molhada do passo (o gene {@code passo}: MOLHADO, SECO, ESTALADO), somada ao passo do material do chão */
		PASSO_MOLHADO("passo.molhado", SO_PERTO, false),
		PASSO_SECO("passo.seco", SO_PERTO, false),
		PASSO_ESTALADO("passo.estalado", SO_PERTO, false),
		/** o roer e o arranhar do abrigo (a V4, pacote 2: no servidor) */
		ROER("roer", SO_PERTO, false),
		ARRANHAR("arranhar", SO_PERTO, false),
		/** os sons do diretor (a V5: o pacote direto ao jogador da noite, com o volume que já cobre a distância: a atenuação 16) */
		DIRETOR_CHAMADO("diretor.chamado", SO_LONGE, true),
		DIRETOR_LONGE("diretor.longe", SO_LONGE, true),
		DIRETOR_AVISO("diretor.aviso", SO_LONGE, true),
		DIRETOR_PRESSAGIO("diretor.pressagio", SO_LONGE, true),
		/**
		 * (a J3, 26/11/2026) O susto que mata no escuro: o impacto grave, por baixo da voz dela, só no ouvido da vítima (o
		 * {@code client/SustoNaTela}, sem posição). Feito por código no lab (o ruído e o baque: a lição o-som-organico-nao-sai-do-codigo),
		 * com as variantes que a cena escolhe pela semente.
		 */
		SUSTO_IMPACTO("susto.impacto", SO_PERTO, false),
		/** (a J3) O chiado do susto (o ruído que sobe), junto do impacto; feito por código no lab, com as variantes da cena. */
		SUSTO_CHIADO("susto.chiado", SO_PERTO, false);

		private final String nome;
		private final Set<Camada> camadas;
		private final boolean doDiretor;

		Som(String nome, Set<Camada> camadas, boolean doDiretor) {
			this.nome = nome;
			this.camadas = camadas;
			this.doDiretor = doDiretor;
		}

		public String nome() {
			return this.nome;
		}

		public Set<Camada> camadas() {
			return this.camadas;
		}

		/** Do diretor (a V5): a atenuação do {@code sounds.json} é a do jogo (16) e o alcance é o variável (16 × o volume). */
		public boolean doDiretor() {
			return this.doDiretor;
		}

		public boolean tem(Camada c) {
			return this.camadas.contains(c);
		}

		/** O caminho do evento ({@code criatura.voz.gemido.longe}). */
		public String evento(Camada c) {
			return "criatura." + this.nome + "." + c.nome();
		}

		/** A chave da legenda (uma por som, a mesma nas camadas). */
		public String legenda() {
			return "subtitles.devilsden_criaturas." + this.nome;
		}
	}

	private CatalogoDosSons() {
	}

	/** Todos os eventos ({@code criatura.<som>.<camada>}), na ordem do {@link Som} e da {@link Camada}. */
	public static List<String> eventos() {
		List<String> l = new ArrayList<>();
		for (Som s : Som.values()) {
			for (Camada c : Camada.values()) {
				if (s.tem(c)) {
					l.add(s.evento(c));
				}
			}
		}
		return l;
	}
}
