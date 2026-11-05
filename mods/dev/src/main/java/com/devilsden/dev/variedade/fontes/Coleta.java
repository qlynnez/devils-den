package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.LixoNasRuas;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A FONTE "lixo" (a autoauditoria 2A, 17/10/2026; o plano da variação §9.6): os pontos de coleta (PontosDeColeta: a lixeira das casas e a
 * caçamba do comércio, pelo modelo, pela forma e pelo rumo) e os FOCOS do lixo novo (LixoNasRuas.focosDoChunk, já com a cota), chunk a chunk,
 * como o mundo os põe. As famílias: "lixeira" e "cacamba" (a assinatura: o tipo, o modelo, o estado e o rumo; o rótulo: o modelo e a
 * forma), "foco" (cada coluna do lixo novo a até PERTO de um ponto de coleta), "sarjeta" (o miúdo da sarjeta e do meio da pista, longe
 * dos pontos: o "lixo que o vento junta" do LixoNasRuas, só na pista) e "foco_solto" (o lixo novo na CALÇADA longe de todo ponto: a
 * complementaridade, o limite é 0). O foco da lixeira vai a até 2 e o da caçamba a até 3 (LixoNasRuas): PERTO é 6, com a folga da caçamba.
 * A 3I (05/11/2026): o foco da caçamba de ENTULHO (a até 3 dela, que também é ponto de coleta) cai no "foco" pela mesma conta; os OBJETOS
 * PERDIDOS da calçada (o guarda-chuva e o calçado, LixoNasRuas, o passo 5 do plano da rua) são a família "perdido": não são lixo de ponto
 * nenhum (o sinal de quem fugiu, de propósito longe da lixeira), e contá-los no "foco_solto" furaria a complementaridade com o desenho.
 */
public final class Coleta implements Fonte {
	/** A distância do foco ao ponto de coleta mais perto que ainda conta como "do ponto" (blocos). */
	public static final double PERTO = 6;

	@Override
	public String nome() {
		return "lixo";
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		List<PontosDeColeta.Ponto> pontos = PontosDeColeta.perto(r, x0 - 16, z0 - 16, x1 + 16, z1 + 16);
		for (PontosDeColeta.Ponto q : pontos) {
			if (q.x() < x0 || q.x() > x1 || q.z() < z0 || q.z() > z1) {
				continue;
			}
			String tipo = q.tipo().name().toLowerCase(java.util.Locale.ROOT);
			long a = Povoados.mistura(Povoados.mistura(q.tipo().ordinal() * 31L + q.modelo()) * 31 + q.estado() * 7L + q.rumo());
			l.add(new Coisa(tipo, q.x() + 0.5, q.z() + 0.5, tipo + "_" + q.modelo() + "_" + PontosDeColeta.forma(q.estado()), a));
		}
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				int bx = cx << 4;
				int bz = cz << 4;
				for (LixoNasRuas.Lixo f : LixoNasRuas.focosDoChunk(r, r.trechosPerto(bx, bz, bx + 15, bz + 15), bx, bz)) {
					double melhor = Double.MAX_VALUE;
					for (PontosDeColeta.Ponto q : pontos) {
						melhor = Math.min(melhor, Math.hypot(f.x() - q.x(), f.z() - q.z()));
					}
					// longe de todo ponto: o miúdo da sarjeta e do meio da pista (o "lixo que o vento junta", LixoNasRuas, o passo 4 do plano da
					// rua: só na PISTA, com o teto de 1% dela) é do desenho; na calçada, seria o foco solto
					boolean naPista = f.leito() != null && f.leito().faixa() == Leito.Faixa.PISTA;
					boolean perdido = f.mobilia() == Mobilia.GUARDA_CHUVA || f.mobilia() == Mobilia.OBJETO_PERDIDO;
					String familia = perdido ? "perdido" : melhor <= PERTO ? "foco" : naPista ? "sarjeta" : "foco_solto";
					l.add(new Coisa(familia, f.x() + 0.5, f.z() + 0.5, f.mobilia().name(), Povoados.mistura(f.mobilia().ordinal() * 31L + f.rumo())));
				}
			}
		}
		return l;
	}
}
