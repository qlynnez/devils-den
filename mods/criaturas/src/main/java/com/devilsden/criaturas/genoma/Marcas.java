package com.devilsden.criaturas.genoma;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.criaturas.genoma.Genoma.Braco;
import com.devilsden.criaturas.genoma.Genoma.Broto;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * As MARCAS da criatura, sincronizadas com o cliente (a Alpha jogável; o plano da Alpha, 2.1 "O atordoamento no lugar da morte, e a volta
 * mudada"; o formato 2 da volta é da V2, pacote 1, 20/11/2026).
 * <p>
 * <b>Os bits</b> do {@code BYTE} sincronizado ({@code CriaturaDoVirus.marcas()}), o contrato da V0: o que o desenho e o som precisam saber
 * agora (escalando, atordoada, recuando, no teto, queimada) e a postura ({@link #DE_PE}, que troca a caixa). Bit novo vai no fim (o
 * {@code 1 << 6}); a V2 não precisou de nenhum.
 * <p>
 * <b>A VOLTA MUDADA</b>, um {@code COMPOUND_TAG} sincronizado ({@code CriaturaDoVirus.volta()}): o que cada atordoamento deixou no corpo. O
 * dono: "ela volta a te perseguir" ({@code docs/design/03-alpha-jogavel.md:41}) e "nunca [...] a mesma criatura duas vezes" ({@code :53-55}):
 * ela volta a MESMA na mesma noite, mas mudada (a pergunta Q14, o padrão sim; {@link Genomas#Q14_VOLTA_MUDADA}). O formato 2:
 * <ul>
 * <li>{@value #VOLTA_FORMATO}: 2 (o 1 da V0 só tinha as voltas e se lê igual: o que falta é zero);</li>
 * <li>{@value #VOLTA_VOLTAS}: os atordoamentos que acabaram (o levantar);</li>
 * <li>{@value #VOLTA_MEMBROS}: 12 bytes, um por encaixe ({@link Genoma#ENCAIXES}): {@link #COMO_O_GENOMA}, {@link #TOCO},
 * {@link #BROTO} ou {@link #TOCO_NOVO};</li>
 * <li>{@value #VOLTA_CRESCE}: 12 bytes, de 0 a 100: o quanto o broto do encaixe cresceu (o que volta, o que nasceu na volta, ou além do
 * crescimento de partida o do genoma);</li>
 * <li>{@value #VOLTA_CROSTA}: de 0 a 100, o quanto do corpo virou crosta seca (o fogo); {@value #VOLTA_QUEIMAS} e {@value #VOLTA_GRANDES}:
 * quantas vezes o fogo e o dano grande a atordoaram.</li>
 * </ul>
 * <b>As regras</b> (a V4 aplica): {@link #aoAtordoar} no começo do atordoado (pela causa) e {@link #aoLevantar} no LEVANTOU (no lugar do
 * {@link #maisUmaVolta} da V0). Cada escolha sai da semente e das contagens (nada do {@code RandomSource}): o servidor, o cliente e o
 * {@code EstadoDaNoite} da V5 têm a mesma volta. Toda mudança devolve uma CÓPIA nova (o dado sincronizado só se manda quando o valor muda).
 */
public final class Marcas {
	public static final byte ESCALANDO = 1;
	public static final byte ATORDOADA = 1 << 1;
	public static final byte RECUANDO = 1 << 2;
	public static final byte NO_TETO = 1 << 3;
	public static final byte QUEIMADA = 1 << 4;
	/** A postura: de pé (a caixa de 2,2) ou rastejando (a de 1,25, o padrão). Não é marca da volta. */
	public static final byte DE_PE = 1 << 5;

	public static final String VOLTA_FORMATO = "formato";
	public static final String VOLTA_VOLTAS = "voltas";
	public static final String VOLTA_MEMBROS = "membros";
	public static final String VOLTA_CRESCE = "cresce";
	public static final String VOLTA_CROSTA = "crosta";
	public static final String VOLTA_QUEIMAS = "queimas";
	public static final String VOLTA_GRANDES = "grandes";
	public static final int FORMATO_DA_V0 = 1;
	/** O formato da volta da V2. */
	public static final int FORMATO = 2;

	/** O estado do membro do encaixe: como o genoma (o braço inteiro, o broto do genoma ou nada). */
	public static final byte COMO_O_GENOMA = 0;
	/** O braço perdido virou toco (desde uma volta antes). */
	public static final byte TOCO = 1;
	/** Um broto que cresce: o braço que volta (do toco) ou um broto novo num encaixe livre. */
	public static final byte BROTO = 2;
	/** O braço perdido neste atordoamento (vira {@link #TOCO} no levantar). */
	public static final byte TOCO_NOVO = 3;

	/** O fogo: a crosta cresce de 20 a 40 a cada atordoamento pelo fogo (o teto 100). */
	public static final int CROSTA_MIN = 20;
	public static final int CROSTA_MAX = 40;
	/** O broto que nasce (do toco ou num encaixe livre): de 15 a 30%; o que cresce: +20 a 40 por volta. */
	public static final int BROTO_NASCE_MIN = 15;
	public static final int BROTO_NASCE_MAX = 30;
	public static final int BROTO_CRESCE_MIN = 20;
	public static final int BROTO_CRESCE_MAX = 40;

	static final long SAL_VOLTA = 0xA1FA_0230L;
	static final long SAL_ATORDOAR = 0xA1FA_0231L;

	/** A causa do atordoamento (a V4 a tira da fonte do dano: o {@code IS_FIRE}, o dano grande, o sol; o resto é o acumulado). */
	public enum Causa {
		/** O dano acumulado (4 a 8 s): nada na hora. */
		ACUMULADO,
		/** O dano grande (15 a 30 s, se enterra): um braço vira toco. */
		GRANDE,
		/** O fogo e o calor (45 a 120 s): a crosta seca. */
		FOGO,
		/** O sol: ela se enterra e sai do mundo; nada fica. */
		SOL
	}

	private Marcas() {
	}

	public static boolean tem(byte marcas, byte marca) {
		return (marcas & marca) != 0;
	}

	public static byte com(byte marcas, byte marca, boolean ligada) {
		return (byte) (ligada ? marcas | marca : marcas & ~marca);
	}

	// ---------------------------------------------------------------- a volta: o formato

	/** A volta de quem nunca foi atordoada (o formato 2, sem nada mudado: os vetores só entram quando mudam). */
	public static CompoundTag voltaVazia() {
		CompoundTag volta = new CompoundTag();
		volta.putInt(VOLTA_FORMATO, FORMATO);
		volta.putInt(VOLTA_VOLTAS, 0);
		return volta;
	}

	/**
	 * Uma volta a mais, SÓ a contagem (o contrato da V0; uma CÓPIA nova). A V4 troca por {@link #aoLevantar(CompoundTag, Genoma)}, que conta e
	 * muda o corpo.
	 */
	public static CompoundTag maisUmaVolta(CompoundTag volta) {
		CompoundTag nova = volta.copy();
		if (!nova.contains(VOLTA_FORMATO)) {
			nova.putInt(VOLTA_FORMATO, FORMATO_DA_V0);
		}
		nova.putInt(VOLTA_VOLTAS, nova.getInt(VOLTA_VOLTAS) + 1);
		return nova;
	}

	public static int voltas(CompoundTag volta) {
		return volta.getInt(VOLTA_VOLTAS);
	}

	/** O estado do membro do encaixe {@code i} (o índice em {@link Genoma#ENCAIXES}). */
	public static byte membro(CompoundTag volta, int i) {
		byte[] m = volta.getByteArray(VOLTA_MEMBROS);
		return i < m.length ? m[i] : COMO_O_GENOMA;
	}

	/** O quanto o broto do encaixe {@code i} cresceu (0 a 100). */
	public static int cresce(CompoundTag volta, int i) {
		byte[] c = volta.getByteArray(VOLTA_CRESCE);
		return i < c.length ? c[i] : 0;
	}

	/** A crosta, de 0 a 100. */
	public static int crosta(CompoundTag volta) {
		return Math.max(0, Math.min(100, volta.getInt(VOLTA_CROSTA)));
	}

	public static int queimas(CompoundTag volta) {
		return volta.getInt(VOLTA_QUEIMAS);
	}

	public static int grandes(CompoundTag volta) {
		return volta.getInt(VOLTA_GRANDES);
	}

	/** A volta é legível? (o formato 1 ou o 2; os vetores com 12 bytes ou ausentes) */
	public static boolean legivel(CompoundTag volta) {
		int f = volta.getInt(VOLTA_FORMATO);
		if (f != FORMATO_DA_V0 && f != FORMATO) {
			return false;
		}
		for (String chave : new String[] {VOLTA_MEMBROS, VOLTA_CRESCE}) {
			if (volta.contains(chave) && (!volta.contains(chave, Tag.TAG_BYTE_ARRAY) || volta.getByteArray(chave).length != Genoma.ENCAIXES.size())) {
				return false;
			}
		}
		return true;
	}

	// ---------------------------------------------------------------- as regras

	/**
	 * A marca do ATORDOAR (a V4 chama no começo do atordoado, com a causa): o fogo seca a crosta (+20 a 40, o teto 100); o dano grande tira um
	 * braço inteiro (vira {@link #TOCO_NOVO}; nunca o último inteiro); o acumulado e o sol não marcam na hora. Uma CÓPIA nova.
	 */
	public static CompoundTag aoAtordoar(CompoundTag volta, Genoma g, Causa causa) {
		CompoundTag nova = comoFormato2(volta);
		if (!Genomas.Q14_VOLTA_MUDADA) {
			return nova;
		}
		int queimas = queimas(nova);
		int grandes = grandes(nova);
		Genomas.Sorteio r = new Genomas.Sorteio(g.semente() ^ Genomas.mistura(voltas(nova) * 0x10001L + queimas * 0x101L + grandes
				+ ((long) causa.ordinal() << 40)), SAL_ATORDOAR);
		switch (causa) {
			case FOGO -> {
				int crosta = Math.min(100, crosta(nova) + CROSTA_MIN + r.ate(CROSTA_MAX - CROSTA_MIN + 1));
				nova.putInt(VOLTA_CROSTA, crosta);
				nova.putInt(VOLTA_QUEIMAS, queimas + 1);
			}
			case GRANDE -> {
				byte[] membros = vetor(nova, VOLTA_MEMBROS);
				byte[] cresce = vetor(nova, VOLTA_CRESCE);
				List<Integer> inteiros = new ArrayList<>();
				for (Braco b : g.bracos()) {
					int i = Genoma.indiceDoEncaixe(b.encaixe());
					if (membros[i] == COMO_O_GENOMA) {
						inteiros.add(i);
					}
				}
				if (inteiros.size() >= 2) {
					int i = inteiros.get(r.ate(inteiros.size()));
					membros[i] = TOCO_NOVO;
					cresce[i] = 0;
					nova.putByteArray(VOLTA_MEMBROS, membros);
					nova.putByteArray(VOLTA_CRESCE, cresce);
				}
				nova.putInt(VOLTA_GRANDES, grandes + 1);
			}
			case ACUMULADO, SOL -> {
			}
		}
		return nova;
	}

	/**
	 * A marca do LEVANTAR (a V4 chama no LEVANTOU, no lugar do {@link #maisUmaVolta}): +1 volta; o toco novo vira toco; e UM crescimento, na
	 * ordem: (1) um toco de antes vira broto (15 a 30%); (2) senão um broto que volta (ou que nasceu numa volta) cresce +20 a 40 (no 100, o braço
	 * do genoma voltou inteiro; o broto de encaixe livre para no 100); (3) senão um broto do genoma cresce +20 a 40 (até o 100); (4) senão nasce um
	 * broto num encaixe livre (15 a 30%). "Ao voltar do atordoamento ela não é a mesma." Uma CÓPIA nova.
	 */
	public static CompoundTag aoLevantar(CompoundTag volta, Genoma g) {
		CompoundTag nova = comoFormato2(volta);
		int voltas = voltas(nova) + 1;
		nova.putInt(VOLTA_VOLTAS, voltas);
		if (!Genomas.Q14_VOLTA_MUDADA) {
			return nova;
		}
		byte[] membros = vetor(nova, VOLTA_MEMBROS);
		byte[] cresce = vetor(nova, VOLTA_CRESCE);
		boolean[] novos = new boolean[membros.length];
		for (int i = 0; i < membros.length; i++) {
			if (membros[i] == TOCO_NOVO) {
				membros[i] = TOCO;
				novos[i] = true;
			}
		}
		Genomas.Sorteio r = new Genomas.Sorteio(g.semente() ^ Genomas.mistura(voltas), SAL_VOLTA);
		int quanto = BROTO_CRESCE_MIN + r.ate(BROTO_CRESCE_MAX - BROTO_CRESCE_MIN + 1);
		int nasce = BROTO_NASCE_MIN + r.ate(BROTO_NASCE_MAX - BROTO_NASCE_MIN + 1);
		List<Integer> l = new ArrayList<>();
		// (1) o toco de antes vira broto
		for (int i = 0; i < membros.length; i++) {
			if (membros[i] == TOCO && !novos[i]) {
				l.add(i);
			}
		}
		if (!l.isEmpty()) {
			int i = l.get(r.ate(l.size()));
			membros[i] = BROTO;
			cresce[i] = (byte) nasce;
			return gravar(nova, membros, cresce);
		}
		// (2) o broto que volta (ou que nasceu numa volta) cresce
		for (int i = 0; i < membros.length; i++) {
			if (membros[i] == BROTO && cresce[i] < 100) {
				l.add(i);
			}
		}
		if (!l.isEmpty()) {
			int i = l.get(r.ate(l.size()));
			int c = Math.min(100, cresce[i] + quanto);
			cresce[i] = (byte) c;
			if (c >= 100 && g.temBraco(Genoma.ENCAIXES.get(i))) {
				// o braço voltou inteiro
				membros[i] = COMO_O_GENOMA;
				cresce[i] = 0;
			}
			return gravar(nova, membros, cresce);
		}
		// (3) um broto do genoma cresce
		for (Broto b : g.brotos()) {
			int i = Genoma.indiceDoEncaixe(b.encaixe());
			if (membros[i] == COMO_O_GENOMA && cresce[i] < tetoDoBroto(b)) {
				l.add(i);
			}
		}
		if (!l.isEmpty()) {
			int i = l.get(r.ate(l.size()));
			Broto b = g.broto(Genoma.ENCAIXES.get(i));
			cresce[i] = (byte) Math.min(tetoDoBroto(b), cresce[i] + quanto);
			return gravar(nova, membros, cresce);
		}
		// (4) nasce um broto num encaixe livre (sem braço, sem broto do genoma)
		for (int i = 0; i < membros.length; i++) {
			String e = Genoma.ENCAIXES.get(i);
			if (membros[i] == COMO_O_GENOMA && !g.temBraco(e) && g.broto(e) == null) {
				l.add(i);
			}
		}
		if (!l.isEmpty()) {
			int i = l.get(r.ate(l.size()));
			membros[i] = BROTO;
			cresce[i] = (byte) nasce;
		}
		return gravar(nova, membros, cresce);
	}

	/** O crescimento de um broto do genoma com o que ele cresceu nas voltas (0 a 1). */
	public static float crescimentoDoBroto(Broto b, int cresce) {
		return Math.min(1.0F, b.crescimento() + cresce / 100.0F);
	}

	/**
	 * O quanto o broto do genoma ainda pode crescer nas voltas (o teto do {@value #VOLTA_CRESCE} dele): arredondado para CIMA, para que o broto
	 * no teto chegue a 1 e saia da fila (arredondado para baixo, o broto "quase cheio" ficava candidato para sempre sem crescer).
	 */
	static int tetoDoBroto(Broto b) {
		return (int) Math.ceil((1.0F - b.crescimento()) * 100.0F - 1e-3F);
	}

	/** A volta no formato 2 (uma cópia; a da V0 ganha o formato). */
	static CompoundTag comoFormato2(CompoundTag volta) {
		CompoundTag nova = volta == null ? voltaVazia() : volta.copy();
		nova.putInt(VOLTA_FORMATO, FORMATO);
		return nova;
	}

	/** O vetor de 12 bytes da chave (uma cópia; o {@code getByteArray} devolve o vetor da própria tag). */
	static byte[] vetor(CompoundTag volta, String chave) {
		byte[] v = new byte[Genoma.ENCAIXES.size()];
		byte[] lido = volta.getByteArray(chave);
		System.arraycopy(lido, 0, v, 0, Math.min(lido.length, v.length));
		return v;
	}

	static CompoundTag gravar(CompoundTag volta, byte[] membros, byte[] cresce) {
		volta.putByteArray(VOLTA_MEMBROS, membros);
		volta.putByteArray(VOLTA_CRESCE, cresce);
		return volta;
	}
}
