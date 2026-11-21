package com.devilsden.graficos;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/**
 * Os 5 DEGRAUS da "Qualidade gráfica" (a G3 da Alpha jogável, 21/11/2026; o pedido do dono: "do mais realista ao mais básico", como um
 * jogo da Steam, docs/design/03-alpha-jogavel.md:91-94; a tabela da 2.4 do plano da Alpha, os valores de partida que a medida na 680M acerta).
 * Conta pura: nenhum tipo do jogo (o cliente traduz cada valor para a opção do jogo, do Sodium e do Iris no AplicaDegrau).
 * <p>
 * <b>O terror igual para todos</b> (a regra do dono, Q44 e Q49): o degrau NUNCA toca a distância de simulação, a distância das entidades
 * nem o brilho (o TerrorIgualTest lê o código do aplicar). A noite é a do alvo medido (a G1). A distância de desenho nunca desce de
 * {@link #CHUNKS_MINIMOS}: o servidor só manda uma entidade ao jogador até {@code viewDistance × 16} blocos (ChunkMap.java:1390), e no mundo
 * de um jogador a viewDistance é a distância de desenho do cliente (IntegratedServer.java:96-100): com 6, a criatura é vista a 96 blocos
 * (o Visao.DISTANCIA da V0) como nos outros degraus.
 * <p>
 * Os fatores do Desenho (o núcleo) por tipo, sobre as distâncias de hoje (os veículos 128, os aviões 256, os fios 128 nos postes e 256 nas
 * torres, a cancela 96): a tabela da 2.4 dá os blocos dos veículos, dos aviões e dos fios; a cancela segue os veículos (PROPOSTA da G3).
 */
public enum Degrau {
	MINIMO("minimo", null, 6, Graficos.RAPIDOS, Particulas.MINIMAS, Nuvens.NAO, false, 0, Qualidade.RAPIDA, Qualidade.RAPIDA, false,
			0.5, 0.5, 0.5, 0.5),
	BAIXO("baixo", "BAIXO", 8, Graficos.DETALHADOS, Particulas.REDUZIDAS, Nuvens.RAPIDAS, false, 1, Qualidade.DETALHADA, Qualidade.RAPIDA, true,
			0.75, 0.625, 0.75, 0.75),
	MEDIO("medio", "MEDIO", 10, Graficos.DETALHADOS, Particulas.TODAS, Nuvens.RAPIDAS, true, 2, Qualidade.DETALHADA, Qualidade.DETALHADA, true,
			1.0, 1.0, 1.0, 1.0),
	ALTO("alto", "ALTO", 12, Graficos.DETALHADOS, Particulas.TODAS, Nuvens.DETALHADAS, true, 2, Qualidade.DETALHADA, Qualidade.DETALHADA, true,
			1.0, 1.0, 1.0, 1.0),
	ULTRA("ultra", "ULTRA", 16, Graficos.DETALHADOS, Particulas.TODAS, Nuvens.DETALHADAS, true, 3, Qualidade.DETALHADA, Qualidade.DETALHADA, true,
			1.25, 1.0, 2.0, 1.25);

	/** A menor distância de desenho de um degrau: a criatura vista a 96 blocos (ChunkMap.java:1390). */
	public static final int CHUNKS_MINIMOS = 6;
	/** O degrau padrão até a escolha (o options.txt do YOSBR): o Baixo, a sugestão das placas integradas. */
	public static final Degrau PADRAO = BAIXO;

	/** Os gráficos do jogo (o Fabuloso nunca: o Iris o recusa com shader). */
	public enum Graficos {
		RAPIDOS,
		DETALHADOS
	}

	/** As partículas do jogo. */
	public enum Particulas {
		TODAS,
		REDUZIDAS,
		MINIMAS
	}

	/** As nuvens do jogo. */
	public enum Nuvens {
		NAO,
		RAPIDAS,
		DETALHADAS
	}

	/** A qualidade de uma opção do Sodium (a chuva, as folhas). */
	public enum Qualidade {
		RAPIDA,
		DETALHADA
	}

	/** O nome curto (o graficos.json, o comando, a chave de tradução). */
	public final String nome;
	/** O perfil do shader da G1 ({@code profile.<perfil>} no shaders.properties); null = sem shader. */
	public final String perfil;
	/** A distância de desenho, em chunks. */
	public final int chunks;
	public final Graficos graficos;
	public final Particulas particulas;
	public final Nuvens nuvens;
	/** As sombras das entidades do jogo (as manchas redondas debaixo delas). */
	public final boolean sombrasDasEntidades;
	/** A transição de biomas (o biomeBlendRadius), de 0 a 7. */
	public final int transicaoDeBiomas;
	/** O Sodium: a chuva e as folhas. */
	public final Qualidade chuva;
	public final Qualidade folhas;
	/** O Sodium: a vinheta. */
	public final boolean vinheta;
	/** Os fatores do Desenho do núcleo (1,0 = a distância de hoje). */
	public final double fatorVeiculo;
	public final double fatorAviao;
	public final double fatorFios;
	public final double fatorCancela;

	Degrau(String nome, String perfil, int chunks, Graficos graficos, Particulas particulas, Nuvens nuvens, boolean sombrasDasEntidades,
			int transicaoDeBiomas, Qualidade chuva, Qualidade folhas, boolean vinheta, double fatorVeiculo, double fatorAviao, double fatorFios,
			double fatorCancela) {
		this.nome = nome;
		this.perfil = perfil;
		this.chunks = chunks;
		this.graficos = graficos;
		this.particulas = particulas;
		this.nuvens = nuvens;
		this.sombrasDasEntidades = sombrasDasEntidades;
		this.transicaoDeBiomas = transicaoDeBiomas;
		this.chuva = chuva;
		this.folhas = folhas;
		this.vinheta = vinheta;
		this.fatorVeiculo = fatorVeiculo;
		this.fatorAviao = fatorAviao;
		this.fatorFios = fatorFios;
		this.fatorCancela = fatorCancela;
	}

	/** Com shader? (o Mínimo é só o Sodium.) */
	public boolean comShader() {
		return this.perfil != null;
	}

	/** O Ultra pede placa forte (a sombra dos veículos: os BEs na sombra do shader, só no perfil ULTRA). */
	public boolean pedePlacaForte() {
		return this == ULTRA;
	}

	/** A chave de tradução do nome ("devilsden_graficos.degrau.baixo"). */
	public String chave() {
		return "devilsden_graficos.degrau." + this.nome;
	}

	/** O degrau pelo nome curto, com ou sem acento, em qualquer caixa ("Médio", "medio", "MEDIO"); vazio se não há. */
	public static Optional<Degrau> porNome(String texto) {
		if (texto == null) {
			return Optional.empty();
		}
		String limpo = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
		for (Degrau d : values()) {
			if (d.nome.equals(limpo)) {
				return Optional.of(d);
			}
		}
		return Optional.empty();
	}
}
