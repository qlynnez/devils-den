package com.devilsden.decoracao;

import java.util.Locale;

/**
 * Os MÓVEIS da decoração (a 1ª leva, 15/10/2026), sem o jogo: o nome do bloco (o id em minúsculas), se tomba (o estado TOMBADO: o móvel
 * caído de frente), se é DUPLO (dois blocos: a cama hospitalar, a cabeceira e os pés), se é PASSÁVEL (a papelada e a cesta: não fecham o
 * caminho) e a ALTURA do formato (px). A ORDEM é a do lab/gera_decoracao.py (o BlocosDaDecoracaoTest confere os arquivos de cada um).
 * ⚑ Os novos entram no FIM.
 */
public enum Mobilia {
	// o escritório
	MESA_DE_ESCRITORIO(false, 12), MESA_DE_BAIA(false, 16), CADEIRA_GIRATORIA(true, 14), ARQUIVO_DE_ACO(true, 15), BEBEDOURO_DE_GALAO(true, 16),
	COPIADORA(false, 11), VASO_DE_PLANTA_SECA(true, 14), QUADRO_BRANCO(true, 14), PAPELADA(false, 1),
	// a vendinha e a loja
	BALCAO(false, 14), BALCAO_COM_CAIXA(false, 16), PRATELEIRA_DE_PAREDE(true, 16), FREEZER_HORIZONTAL(false, 11),
	GELADEIRA_DE_BEBIDAS(true, 16), ENGRADADOS(true, 14), BANQUINHO(true, 10),
	// o mercado
	GONDOLA(true, 16), CAIXA_DE_MERCADO(false, 12), CARRINHO_DE_COMPRAS(true, 15), CESTA(false, 5), BANCA_DE_CAIXOTES(false, 11),
	// a farmácia
	PRATELEIRA_DE_REMEDIOS(true, 16), BALANCA_DE_FARMACIA(true, 16), CADEIRA_DE_ESPERA(true, 14),
	// o hospital
	CAMA_HOSPITALAR(false, 11), CADEIRA_DE_RODAS(true, 15), SUPORTE_DE_SORO(true, 16), BIOMBO(true, 15), ARMARIO_DE_REMEDIOS(true, 16),
	CARRINHO_DE_EMERGENCIA(true, 14), CILINDRO_DE_OXIGENIO(true, 15), MONITOR_HOSPITALAR(true, 16),
	// a praça
	BANCO_DE_PRACA(false, 13), LIXEIRA_DE_POSTE(true, 14), BALANCO(false, 16), ESCORREGADOR(false, 16), GANGORRA(false, 7),
	MESA_DE_JOGOS(false, 12), BEBEDOURO_SECO(false, 13);

	/** Pode tombar (há o modelo deitado)? */
	public final boolean tomba;
	/** A altura do formato do bloco (px). */
	public final int altura;

	Mobilia(boolean tomba, int altura) {
		this.tomba = tomba;
		this.altura = altura;
	}

	/** O nome do bloco (devilsden_decoracao:id). */
	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	/** Dois blocos (a cabeceira na parede e os pés à frente)? */
	public boolean duplo() {
		return this == CAMA_HOSPITALAR;
	}

	/** Não fecha o caminho (a camada da papelada, a cesta baixa: o jogador passa por cima)? */
	public boolean passavel() {
		return this == PAPELADA || this == CESTA;
	}

	/** O estado do móvel: o de sempre (já velho), o gasto e o tombado. */
	public enum Estado {
		INTEIRO, GASTO, TOMBADO
	}
}
