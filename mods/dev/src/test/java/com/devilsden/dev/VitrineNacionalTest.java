package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.carros.Carro;
import com.devilsden.carros.DesenhoDoModelo;
import com.devilsden.carros.FamiliaDeAviao;
import com.devilsden.carros.FamiliasNacionais;
import com.devilsden.carros.Montagem;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.PinturasDeAviao;
import com.devilsden.carros.TipoDeCarro;

import net.minecraft.core.BlockPos;

/**
 * A vitrine do NACIONAL (M4A2c, 08/10/2026; /dd aviao vitrine nacional), pela conta, sem o jogo: cada cena cabe no quadro dela (60 x 72
 * blocos, até AR de altura, as células até um bloco abaixo do chão) e cada seção tem o bloco do meio numa célula dela; o desenho (o
 * DesenhoDoModelo: os cantos dos cubos dos .bbmodel que o CarroRenderer mostra) não entra no chão mais que 0,06 bloco, as seções não se
 * cruzam; cada cena tem o esquema nacional dela (a cena k, o NA(k+1)), a ferrugem dela, e a escada embutida só na cena 1.
 */
class VitrineNacionalTest {
	private static final double ABAIXO = 0.06;

	/** As cenas fora do quadro, sem o bloco do meio, com o desenho no chão ou com seções que se cruzam. */
	private static List<String> problemas(int k, VitrineDosAvioes.Cena c, List<Set<Long>> donos, double cx, double y, double cz) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < c.secoes.size(); i++) {
			Carro s = c.secoes.get(i);
			boolean meio = false;
			for (long q : donos.get(i)) {
				int x = BlockPos.getX(q);
				int z = BlockPos.getZ(q);
				meio |= x == s.mestreX() && z == s.mestreZ();
				if (Math.abs(x + 0.5 - cx) > VitrineDosAvioes.SX / 2.0 || Math.abs(z + 0.5 - cz) > VitrineDosAvioes.SZ / 2.0
						|| BlockPos.getY(q) < y - 1 || BlockPos.getY(q) > y + VitrineDosAvioes.AR) {
					p.add(k + " " + s.tipo() + ": a célula " + x + "," + BlockPos.getY(q) + "," + z + " fora do quadro da cena");
					break;
				}
			}
			if (!meio || !Pegada.temMeio(s)) {
				p.add(k + " " + s.tipo() + ": sem o bloco do meio");
			}
			for (DesenhoDoModelo.Canto canto : DesenhoDoModelo.cantosDesenhados(s)) {
				if (canto.p()[1] - y < -ABAIXO) {
					p.add(String.format(Locale.ROOT, "%d %s/%s: %.3f do chão", k, s.tipo(), canto.cubo(), canto.p()[1] - y));
					break;
				}
			}
		}
		List<List<DesenhoDoModelo.Caixa3>> caixas = new ArrayList<>();
		for (Carro s : c.secoes) {
			caixas.add(DesenhoDoModelo.caixas(s));
		}
		for (int i = 0; i < c.secoes.size(); i++) {
			for (int j = i + 1; j < c.secoes.size(); j++) {
				double d = DesenhoDoModelo.penetracao(caixas.get(i), caixas.get(j));
				if (d > 0.02 / 16) {
					p.add(String.format(Locale.ROOT, "%d %s e %s: %.3f uma na outra", k, c.secoes.get(i).tipo(), c.secoes.get(j).tipo(), d));
				}
			}
		}
		return p;
	}

	@Test
	void asCenasCabemNadaEntraNoChaoEAsSecoesNaoSeCruzam() {
		FamiliaDeAviao f = FamiliasNacionais.jatoRegional();
		assertNotNull(f);
		List<String> problemas = new ArrayList<>();
		double y = 64;
		for (int k = 0; k < VitrineNacional.CENAS.length; k++) {
			double cx = 100.5 + k * VitrineDosAvioes.SX;
			double cz = 200.5;
			long t0 = System.nanoTime();
			VitrineDosAvioes.Cena c = VitrineNacional.cena(k, f, cx, y, cz);
			List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
			System.out.println(String.format(Locale.ROOT, "[vitrine nacional] cena %d (%s): %d seções, a conta em %.1f ms", k, VitrineNacional.CENAS[k],
					c.secoes.size(), (System.nanoTime() - t0) / 1e6));
			problemas.addAll(problemas(k, c, donos, cx, y, cz));
		}
		DesenhoDoModelo.soltar();
		assertEquals(List.of(), problemas);
		// a prova: a cena 4 (o nariz no chão) 0,3 bloco mais baixa, e conferida no quadro da cena do lado
		VitrineDosAvioes.Cena c = VitrineNacional.cena(4, f, 100.5, y, 200.5);
		List<Set<Long>> donos = Montagem.donos(c.secoes, c.ordens.stream().mapToInt(Integer::intValue).toArray());
		assertTrue(!problemas(4, c, donos, 100.5 + VitrineDosAvioes.SX, y, 200.5).isEmpty(), "a prova do quadro");
		VitrineDosAvioes.Cena baixa = new VitrineDosAvioes.Cena();
		for (int i = 0; i < c.secoes.size(); i++) {
			Carro s = c.secoes.get(i);
			baixa.secao(s.comLugar(s.x(), s.z(), s.chao() - 0.3), c.ordens.get(i), c.centros.get(i));
		}
		assertTrue(!problemas(4, baixa, Montagem.donos(baixa.secoes, baixa.ordens.stream().mapToInt(Integer::intValue).toArray()), 100.5, y, 200.5).isEmpty(),
				"a prova do chão");
	}

	/** O esquema, a ferrugem e a escada de cada cena. */
	private static List<String> cada(int k, VitrineDosAvioes.Cena c, PinturasDeAviao.Esquema e, int ferrugem) {
		List<String> p = new ArrayList<>();
		int escadas = 0;
		boolean corpo = false;
		for (Carro s : c.secoes) {
			int f = s.ferrugem();
			boolean certa = ferrugem > 0 ? f == ferrugem : k == 6 ? f == PinturasDeAviao.DESTROCO : f >= 1 && f <= 3;
			if (!certa) {
				p.add(k + " " + s.tipo() + ": a ferrugem " + f);
				break;
			}
			escadas += (s.extras() & s.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA)) != 0 ? 1 : 0;
			// o corpo do esquema, desbotado pelo Pinturas.tom (±12 por canal, mais a poeira) ou pelo calor
			int cor = s.cor();
			int alvo = ferrugem == PinturasDeAviao.QUEIMADO ? PinturasDeAviao.queimada(e.corpo()) : e.corpo();
			if (s.tipo() == TipoDeCarro.AVIAO_JR_TONEL_ASA) {
				int dif = 0;
				for (int sh = 0; sh <= 16; sh += 8) {
					dif = Math.max(dif, Math.abs(((cor >> sh) & 255) - ((alvo >> sh) & 255)));
				}
				corpo = dif <= 40;
			}
		}
		if (escadas != (k == 1 ? 1 : 0)) {
			p.add(k + ": " + escadas + " escadas embutidas (a cena 1 tem uma, as outras nenhuma)");
		}
		if (k != 6 && !corpo) {
			p.add(k + ": o corpo do tonel da asa longe do " + e.nome());
		}
		return p;
	}

	@Test
	void cadaCenaTemOEsquemaNacionalDelaEAFerrugemDela() {
		FamiliaDeAviao f = FamiliasNacionais.jatoRegional();
		List<PinturasDeAviao.Esquema> esquemas = FamiliasNacionais.esquemas();
		assertEquals(VitrineNacional.CENAS.length, esquemas.size(), "uma cena por esquema nacional");
		List<String> problemas = new ArrayList<>();
		for (int k = 0; k < VitrineNacional.CENAS.length; k++) {
			problemas.addAll(cada(k, VitrineNacional.cena(k, f, 100.5 + k * VitrineDosAvioes.SX, 64, 200.5), esquemas.get(k), VitrineNacional.FERRUGEM_DAS_CENAS[k]));
		}
		DesenhoDoModelo.soltar();
		assertEquals(List.of(), problemas);
		// a prova: a cena 2 (sem a escada) conferida como a 1, e a cena 0 com o esquema da cena 2
		assertTrue(!cada(1, VitrineNacional.cena(2, f, 100.5, 64, 200.5), esquemas.get(2), VitrineNacional.FERRUGEM_DAS_CENAS[2]).isEmpty(), "a prova da escada");
		assertTrue(!cada(0, VitrineNacional.cena(0, f, 100.5, 64, 200.5), esquemas.get(2), VitrineNacional.FERRUGEM_DAS_CENAS[0]).isEmpty(), "a prova do esquema");
	}
}
