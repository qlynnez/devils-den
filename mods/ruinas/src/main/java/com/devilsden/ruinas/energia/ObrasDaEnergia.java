package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * AS SUBESTAÇÕES DAS CIDADES E AS TORRES DAS LINHAS NO CHUNK (a atualização de variação, a frente 1E, 17/10/2026). Um passo do
 * Estrada.place, depois do aterro sanitário (o nível 5 antes do 6) e antes das ruas (o acesso da subestação termina na beira da rodovia, na
 * altura da pista, e a Estrada faz o talude dela por cima), só nas colunas do chunk:
 * <ul>
 * <li>a SUBESTAÇÃO: o chão (a cerca e o acesso na altura da pista, o aterro com o bloco do chão, o corte com o "derrubar" das árvores, a
 * mistura voltando ao natural em MISTURA) e a obra (DesenhosDaEnergia), girada pela frente dela;</li>
 * <li>a TORRE: as árvores e o mato do pé saem (Estrada.limparAcima), cada sapata desce até o chão do mundo em concreto, e a obra
 * (TorresDaLinha) vai no lugar; a PONTA do mastro guarda os cabos dos dois meios-vãos (FiosBlockEntity).</li>
 * </ul>
 * Fora do alcance de alguma subestação e de alguma torre, nada: devolve false sem tocar no mundo. Pela conta: o mesmo em qualquer ordem
 * dos chunks.
 */
public final class ObrasDaEnergia {
	private ObrasDaEnergia() {
	}

	/** As subestações e as torres neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		boolean fez = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (SubestacoesDasCidades.Sitio s : SubestacoesDoMundo.de(rodovias).perto(x0, z0, x0 + 15, z0 + 15, 0)) {
			fez |= subestacao(level, pos, s, x0, z0);
		}
		LinhasDoMundo linhas = LinhasDoMundo.de(rodovias);
		for (LinhasDoMundo.TorreNaLinha t : linhas.torres(x0, z0, x0 + 15, z0 + 15, 0)) {
			fez |= torre(level, pos, linhas.conta(), t, x0, z0);
		}
		return fez;
	}

	/** A distância (em blocos, pelo maior eixo) da coluna ao retângulo {x0, z0, x1, z1}; 0 dentro. */
	static int fora(int[] r, int x, int z) {
		int dx = Math.max(0, Math.max(r[0] - x, x - r[2]));
		int dz = Math.max(0, Math.max(r[1] - z, z - r[3]));
		return Math.max(dx, dz);
	}

	private static boolean subestacao(WorldGenLevel level, BlockPos.MutableBlockPos pos, SubestacoesDasCidades.Sitio s, int x0, int z0) {
		int[] r = s.retangulo();
		int[] a = s.alcance();
		int y0 = s.colocada().y0();
		boolean fez = false;
		for (int x = Math.max(x0, a[0]); x <= Math.min(x0 + 15, a[2]); x++) {
			for (int z = Math.max(z0, a[1]); z <= Math.min(z0 + 15, a[3]); z++) {
				int d = fora(r, x, z);
				boolean acesso = fora(s.acesso(), x, z) == 0;
				if (d > SubestacoesDasCidades.MISTURA && !acesso) {
					continue;
				}
				int natural = Estrada.chao(level, pos, x, z);
				int alvo = d == 0 || acesso ? y0 : (int) Math.round(y0 + (natural - y0) * (d / (double) (SubestacoesDasCidades.MISTURA + 1)));
				if (alvo == natural && d > 0 && !acesso) {
					continue;
				}
				BlockState topo = level.getBlockState(pos.set(x, natural, z));
				if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty() || topo.isAir()) {
					topo = Blocks.GRAVEL.defaultBlockState();
				}
				BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
				BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
				for (int y = natural + 1; y < alvo; y++) {
					level.setBlock(pos.set(x, y, z), aterro, 2);
				}
				for (int y = natural; y > alvo; y--) {
					level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
				}
				Estrada.limparAcima(level, pos, x, alvo + 1, z);
				level.setBlock(pos.set(x, alvo, z), (d == 0 || acesso ? Blocks.GRAVEL.defaultBlockState() : topo), 2);
				fez = true;
			}
		}
		fez |= obra(level, pos, s.colocada(), x0, z0);
		return fez;
	}

	/** A obra posta nas colunas do chunk: cada célula pelo material, girada pela frente da colocada. */
	static boolean obra(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		int[] r = c.retangulo();
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int[] uv = c.local(x, z);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna == null) {
					continue;
				}
				for (int i = 0; i < coluna.length; i += 2) {
					int codigo = coluna[i + 1] & 0xFFFF;
					level.setBlock(pos.set(x, c.y0() + coluna[i], z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, c.y0() + coluna[i], z), 2);
					fez = true;
				}
			}
		}
		return fez;
	}

	private static boolean torre(WorldGenLevel level, BlockPos.MutableBlockPos pos, LinhasDeTransmissao conta, LinhasDoMundo.TorreNaLinha tl, int x0, int z0) {
		LinhasDeTransmissao.Torre torre = tl.torre();
		Colocada c = TorresDaLinha.colocada(torre);
		int[] r = c.retangulo();
		int y0 = torre.y0();
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int chao = Estrada.chao(level, pos, x, z);
				// o mato e as árvores do pé saem (o corte derruba a árvore inteira)
				Estrada.limparAcima(level, pos, x, Math.max(chao, y0) + 1, z);
				int[] uv = c.local(x, z);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna == null) {
					continue;
				}
				// o monte de vigas da torre partida (a coluna que começa em y = 1, sem a sapata) deita no chão desta coluna, não no chão do
				// meio da torre (a revisão da 1E, 17/10/2026: no morro, 17 de 110 células do monte ficavam até 3 blocos no ar)
				int desloca = torre.estado() == LinhasDeTransmissao.EstadoDaTorre.PARTIDA && coluna[0] == 1 ? chao - y0 : 0;
				for (int i = 0; i < coluna.length; i += 2) {
					int codigo = coluna[i + 1] & 0xFFFF;
					if (coluna[i] == 0 && Obra.material(codigo) == com.devilsden.ruinas.industria.Material.CONCRETO) {
						// a sapata: o concreto desce até o chão do mundo
						for (int y = chao + 1; y < y0; y++) {
							level.setBlock(pos.set(x, y, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
						}
					}
					level.setBlock(pos.set(x, y0 + coluna[i] + desloca, z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, y0 + coluna[i] + desloca, z), 2);
				}
				fez = true;
			}
		}
		int[] p = TorresDaLinha.ponta(torre);
		if (p[0] >= x0 && p[0] <= x0 + 15 && p[2] >= z0 && p[2] <= z0 + 15 && level.getBlockEntity(pos.set(p[0], p[1], p[2])) instanceof FiosBlockEntity be) {
			List<FichaDosFios.Fio> relativos = new ArrayList<>();
			for (FichaDosFios.Fio f : conta.cabos(tl.linha(), tl.indice())) {
				relativos.add(f.relativo(p[0], p[1], p[2]));
			}
			be.guardar(relativos);
		}
		return fez;
	}
}
