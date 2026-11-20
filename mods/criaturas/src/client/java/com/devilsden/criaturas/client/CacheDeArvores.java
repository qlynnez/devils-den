package com.devilsden.criaturas.client;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.corpo.GuardaDeArvores;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.MontagemDoFenotipo;
import com.devilsden.criaturas.corpo.Peca;
import com.devilsden.criaturas.corpo.Pele;
import com.devilsden.criaturas.corpo.Receita;
import com.devilsden.criaturas.corpo.Receitas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

/**
 * As ÁRVORES GUARDADAS dos indivíduos (a V1, pacote 2, 20/11/2026): uma por semente e volta ({@link GuardaDeArvores}), com o TETO de
 * {@link #TETO} e o descarte da mais velha pelo uso; a biblioteca relida (o F3+T) limpa tudo. Só o fio do desenho a usa.
 * <p>
 * A árvore é a receita (o corpo do trailer na forma do genoma) com a EDIÇÃO do fenótipo ({@link MontagemDoFenotipo}, o arquivo da V2) e a
 * pele dos genes ({@code Pele.doFenotipo}). A árvore que não monta (a peça que falta, o nome repetido) não deixa a criatura invisível: o log
 * diz o porquê (uma vez por receita), e ela sai com o corpo do trailer sem a edição; se nem ele monta (a biblioteca vazia), com a CAIXA DE
 * RESERVA, um bloco preto do tamanho dela rastejando.
 */
public final class CacheDeArvores {
	/** O teto das árvores guardadas (~300 KB cada pela conta: abaixo de ~20 MB). */
	public static final int TETO = 64;
	private static final GuardaDeArvores<ArvoreDaCriatura> GUARDA = new GuardaDeArvores<>(TETO);
	private static final Set<Receita> RECUSADAS = new HashSet<>();
	private static ArvoreDaCriatura reserva;
	private static int contadas;

	private CacheDeArvores() {
	}

	/** A árvore da criatura (a guardada, ou montada agora). */
	public static ArvoreDaCriatura de(CriaturaDoVirus criatura) {
		CompoundTag volta = criatura.volta();
		return GUARDA.obter(new GuardaDeArvores.Chave(criatura.getSemente(), volta.hashCode()), k -> montar(criatura.genoma(), volta));
	}

	private static ArvoreDaCriatura montar(Genoma genoma, CompoundTag volta) {
		Receita receita = Receitas.de(genoma, volta);
		Pele pele;
		try {
			pele = Pele.doFenotipo(Fenotipo.de(genoma, volta));
		} catch (RuntimeException e) {
			pele = Pele.NOMINAL;
		}
		try {
			ArvoreDaCriatura a = ArvoreDaCriatura.de(Montagem.montar(BibliotecaDePecas.pecas(), receita,
					rascunho -> MontagemDoFenotipo.montar(rascunho, genoma, volta)), pele);
			contadas++;
			if (contadas <= 12) {
				DevilsDenCriaturas.LOGGER.info("[{}] a árvore da semente {} ({}): {} partes, {} cubos, {} faces cortadas; as caixas {}/{}/{} e os "
						+ "vértices {}/{}/{} nos níveis 0/1/2; ~{} KB pela conta; {} guardadas", DevilsDenCriaturas.MOD_ID, genoma.semente(),
						String.join(" + ", receita.estados()), a.partes, a.cubos, a.facesCortadas, a.caixas[0], a.caixas[1], a.caixas[2], a.vertices[0],
						a.vertices[1], a.vertices[2], a.memoria / 1024, GUARDA.tamanho() + 1);
			}
			return a;
		} catch (RuntimeException e) {
			if (RECUSADAS.add(receita)) {
				DevilsDenCriaturas.LOGGER.error("[{}] a árvore da receita {} não montou: {}", DevilsDenCriaturas.MOD_ID, receita, e.getMessage());
			}
			try {
				return ArvoreDaCriatura.de(Montagem.montar(BibliotecaDePecas.pecas(), Receitas.doTrailer(genoma, volta)), pele);
			} catch (RuntimeException e2) {
				return reserva();
			}
		}
	}

	/** A caixa de reserva: um bloco preto do tamanho da criatura rastejando (14 × 10 × 24 px), no chão. */
	static ArvoreDaCriatura reserva() {
		if (reserva == null) {
			Montagem.CuboDoPlano caixa = new Montagem.CuboDoPlano("reserva", 0, 0, -7.0F, -10.0F, -12.0F, 14.0F, 10.0F, 24.0F,
					EnumSet.allOf(Direction.class), Montagem.Nivel.SEMPRE);
			Montagem.ParteDoPlano raiz = new Montagem.ParteDoPlano("raiz", null, 0.0F, Montagem.CHAO, 0.0F, 0.0F, 0.0F, 0.0F, List.of(caixa), true,
					Montagem.Nivel.SEMPRE, null, true);
			reserva = ArvoreDaCriatura.de(new Montagem.Plano(new Receita(List.of("reserva"), List.of()), List.of(raiz), Map.<String, Peca.Estado>of(), 0),
					Pele.NOMINAL);
		}
		return reserva;
	}

	/** Esvazia a guarda (a biblioteca relida). */
	public static void limpar() {
		GUARDA.limpar();
		RECUSADAS.clear();
		contadas = 0;
	}

	public static int guardadas() {
		return GUARDA.tamanho();
	}
}
