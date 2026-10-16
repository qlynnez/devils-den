package com.devilsden.ruinas.cidade;

import com.devilsden.ruinas.bloco.BancaDaFeira;
import com.devilsden.ruinas.bloco.CaixaEletronico;
import com.devilsden.ruinas.bloco.ColunaDoElevador;
import com.devilsden.ruinas.bloco.LonaDaFeira;
import com.devilsden.ruinas.bloco.PortaDoCofre;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * O ESTADO DOS BLOCOS DO COMÉRCIO na Construcao (a ressalva 5 do dono, 16/10/2026): as peças de várias partes saem pela VIZINHANÇA no
 * desenho (nunca no mundo: a coluna de um chunk concorda com a do vizinho, gere-se primeiro o que for), como as juntas do poste; e a FORMA
 * de cada peça sai da POSIÇÃO e da semente do prédio (nada sorteado aqui muda o desenho):
 * - o CAIXA ELETRÔNICO: a metade de cima é a que tem outro embaixo; a forma (aberto 60%, arrancado 40%) pela coluna, a mesma nas duas;
 * - a PORTA DO COFRE: a coluna 1 é a que tem outra à esquerda (a direita da frente girada é o rumo + 1), a fileira 1 a que tem outra embaixo;
 * - a COLUNA DO ELEVADOR: a de baixo sem coluna embaixo, a de cima sem coluna em cima, o resto o meio;
 * - a BANCA de pé: as frutas podres 38%, as secas 27%, vazia 20%, a balança 15% (proposta do agente); a TOMBADA e os CAIXOTES, as deles;
 * - a LONA: a cor pela peça; debaixo de outra lona, a aba pendurada (CAIDA); senão rasgada em 30%, inteira no resto.
 */
final class ComercioNaConstrucao {
	/** A chance de a lona de cima estar rasgada (proposta do agente). */
	static final double LONA_RASGADA = 0.3;
	/** A chance de o caixa eletrônico estar com a frente toda arrancada (o resto, o cofre aberto). */
	static final double CAIXA_ARRANCADO = 0.4;

	private ComercioNaConstrucao() {
	}

	/** A peça é do comércio e o estado dela depende da vizinhança ou da posição? */
	static boolean doComercio(Peca peca) {
		return switch (peca) {
			case CAIXA_ELETRONICO, PORTA_DO_COFRE, ELEVADOR, BANCA, BANCA_TOMBADA, CAIXOTES -> true;
			default -> peca.lona();
		};
	}

	/** O sorteio da posição (de 0 a 1), pela semente do prédio, a coluna e o sal. */
	static double dado(long semente, int x, int z, long sal) {
		long h = Povoados.mistura(semente ^ sal * 0x9E3779B97F4A7C15L ^ x * 0x632BE59BD9B4E019L ^ z * 0xBF58476D1CE4E5B9L);
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O estado do bloco (o de partida da Construcao, já virado para o rumo) com a parte e a forma. */
	static BlockState estado(Volume v, int lx, int ly, int lz, Peca peca, BlockState estado, long semente, int x, int z) {
		return switch (peca) {
			case CAIXA_ELETRONICO -> estado
					.setValue(CaixaEletronico.METADE, v.em(lx, ly - 1, lz) == Peca.CAIXA_ELETRONICO ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER)
					.setValue(CaixaEletronico.FORMA, dado(semente, x, z, 0xCA1A) < CAIXA_ARRANCADO ? CaixaEletronico.Forma.ARRANCADO
							: CaixaEletronico.Forma.ABERTO);
			case PORTA_DO_COFRE -> estado.setValue(PortaDoCofre.PARTE, parteDoCofre(v, lx, ly, lz));
			case ELEVADOR -> estado.setValue(ColunaDoElevador.PARTE, v.em(lx, ly - 1, lz) != Peca.ELEVADOR ? ColunaDoElevador.Parte.BAIXO
					: v.em(lx, ly + 1, lz) != Peca.ELEVADOR ? ColunaDoElevador.Parte.CIMA : ColunaDoElevador.Parte.MEIO);
			case BANCA -> estado.setValue(BancaDaFeira.FORMA, formaDaBanca(dado(semente, x * 31 + ly, z, 0xBA2CA)));
			case BANCA_TOMBADA -> estado.setValue(BancaDaFeira.FORMA, BancaDaFeira.Forma.TOMBADA);
			case CAIXOTES -> estado.setValue(BancaDaFeira.FORMA, BancaDaFeira.Forma.CHAO);
			default -> estado.setValue(LonaDaFeira.COR, cor(peca)).setValue(LonaDaFeira.FORMA, v.em(lx, ly + 1, lz).lona() ? LonaDaFeira.Forma.CAIDA
					: dado(semente, x * 31 + ly, z, 0x1092) < LONA_RASGADA ? LonaDaFeira.Forma.RASGADA : LonaDaFeira.Forma.INTEIRA);
		};
	}

	/** A forma da banca de pé pelo sorteio da posição. */
	static BancaDaFeira.Forma formaDaBanca(double u) {
		return u < 0.38 ? BancaDaFeira.Forma.PODRE : u < 0.65 ? BancaDaFeira.Forma.SECA : u < 0.85 ? BancaDaFeira.Forma.VAZIA
				: BancaDaFeira.Forma.BALANCA;
	}

	/** A cor do bloco da lona pela peça. */
	static LonaDaFeira.Cor cor(Peca peca) {
		return switch (peca) {
			case LONA_AZUL -> LonaDaFeira.Cor.AZUL;
			case LONA_LARANJA -> LonaDaFeira.Cor.LARANJA;
			case LONA_VERDE -> LonaDaFeira.Cor.VERDE;
			case LONA_AMARELA -> LonaDaFeira.Cor.AMARELA;
			default -> LonaDaFeira.Cor.VERMELHA;
		};
	}

	/**
	 * A parte da porta do cofre (0 a 3) pela vizinhança: a coluna 1 tem outra parte do mesmo rumo à esquerda (a direita é o rumo + 1, no
	 * sentido do relógio: a do bloco, PortaDoCofre.direitaDa), a fileira 1 tem outra embaixo.
	 */
	static int parteDoCofre(Volume v, int lx, int ly, int lz) {
		int rumo = v.rumo(lx, ly, lz);
		int direita = (rumo + 1) & 3;
		int ex = -Estabelecimentos.dx(direita);
		int ez = -Estabelecimentos.dz(direita);
		boolean temAEsquerda = v.em(lx + ex, ly, lz + ez) == Peca.PORTA_DO_COFRE && v.rumo(lx + ex, ly, lz + ez) == rumo;
		boolean temEmbaixo = v.em(lx, ly - 1, lz) == Peca.PORTA_DO_COFRE;
		return (temAEsquerda ? 1 : 0) + (temEmbaixo ? 2 : 0);
	}
}
