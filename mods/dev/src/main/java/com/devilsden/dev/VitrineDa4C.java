package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Militares;
import com.devilsden.carros.Pinturas;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

/**
 * A VITRINE DA FRENTE 4C (a decoração parte 3, a onda 4, 06/11/2026): os veículos e as poses da 4C lado a lado no ar, num chão de pedra, para a
 * foto de cada um (o roteiro d3-4c): na semente das rodadas, as delegacias e os quartéis da metrópole perto não têm a viatura carregada, as
 * persianas, a frota nem o auto-escada (o Veiculos4CNasBuscasTest: a 24.000 blocos, só a persiana e a picape), e as poses raríssimas (o
 * auto-escada até a janela) ficam longe; o que o mundo põe perto tem a foto no mundo. As poses são as da conta (Bombeiros4C.poseDaEscada,
 * persianasAbertas, NaMineradora4C, Aeroporto4C.cciMecanismo): os mesmos números da base 9 que o mundo guarda.
 * <p>
 * A 2ª PARTE DA 4C (10/11/2026; os cortes das frentes de antes), do item 39 em diante (os de antes não andam): a moto de resgate e a de trânsito,
 * o baú com a rede de dormir, a picape do saque com o rolo de cabo, a van do socorro com o armário aberto, a ambulância de caixa, a porta do
 * xadrez, as pilhas de 2, 3 e 4 patinetes, a carreta de contêiner tombada, o carro de treino nos 4 tambores (os miúdos TAMBOR nas células das
 * pilhas de pneus, a conta do NoQuartel e do Veiculos4C2.treinos) e, num lugar só de miúdos (o item sem veículo), a mesa dobrável e a cadeira de
 * plástico de pé e tombadas (as formas e as cores do AtendimentoDeSolo.extrasDa4C2).
 * <pre>
 * /dd veiculos4c vitrine            monta a fileira (60 blocos ao sul da da 3C, no y 150; 39 itens desde 06/11/2026, 52 desde 10/11/2026)
 * /dd veiculos4c vitrine ver K VISTA DIST ALT
 * </pre>
 */
final class VitrineDa4C {
	static final int X0 = -2320;
	static final int Y = 150;
	static final int Z = -4633;
	static final int PASSO = 28;
	static final int MEIO = 12;
	private static final long BASE = 0xBA5E_0004CL;
	/**
	 * As cores da 2ª parte que o pacote do Carros não publica (Veiculos4C2: BRANCO, LIMAO, BRANCO_DO_RESGATE; ALTURA_DO_TAMBOR): repetidas aqui,
	 * a conferir se mudarem lá.
	 */
	private static final int BRANCO = 0xE6E6E2;
	private static final int LIMAO = 0xC8D43A;
	private static final int BRANCO_DO_RESGATE = 0xD8D6CE;
	private static final double ALTURA_DO_TAMBOR = 15 / 16.0;

	/** Um item da vitrine: o veículo (no lugar dele na fileira; null no lugar só de miúdos) e a pose. */
	record Item(Carro carro, Mecanismo mecanismo, String nome) {
	}

	private VitrineDa4C() {
	}

	private static Carro carro(TipoDeCarro t, int k, int cor, int cor2, int extras, int aberta, int rodas) {
		return new Carro(t, X0 + k * PASSO + 0.5, Z + 0.5, Y, 90, 0, 0, Postura.Apoio.CHAO, cor, cor2, 1, 0, rodas, aberta, -1, 0, extras, 0,
				31L * k + 4007);
	}

	private static int bits(TipoDeCarro t, String... nomes) {
		int e = 0;
		for (String n : nomes) {
			e |= t.bit(n);
		}
		return e;
	}

	/** O militar pelo Militares.montar (a pintura e a camuflagem da base), com os acessórios pedidos e sem os sorteados de antes. */
	private static Carro militar(TipoDeCarro t, int k, String... nomes) {
		Carro c = Militares.montar(t, X0 + k * PASSO + 0.5, Z + 0.5, Y, 90, 0, BASE, 31L * k + 4007);
		int sorteados = 0;
		for (int i = 0; i < t.quantosExtras(); i++) {
			if (t.semSorteio(i)) {
				sorteados |= 1 << i;
			}
		}
		return c.comPintura(c.cor(), c.cor2(), (c.extras() & ~sorteados) | bits(t, nomes));
	}

	/** O militar com os acessórios pedidos, tirando antes os de antes da lista 'sem' (o rotor, a cauda, a lona). */
	private static Carro militarSem(TipoDeCarro t, int k, String[] sem, String... nomes) {
		Carro c = militar(t, k, nomes);
		return c.comPintura(c.cor(), c.cor2(), (c.extras() & ~bits(t, sem)) | bits(t, nomes));
	}

	static List<Item> itens() {
		List<Item> l = new ArrayList<>();
		// a viatura com os acessórios (Viaturas4C): o giroflex de antes, a antena, o farol, o microfone com a porta aberta, o colete
		TipoDeCarro pm = TipoDeCarro.POLICIA;
		l.add(new Item(carro(pm, l.size(), 0xE6E6E2, 0x2A3550, bits(pm, "giroflex", "viatura_antena", "viatura_farol_frente", "viatura_microfone",
				"viatura_colete_capo"), 0, 0), Mecanismo.REPOUSO, "viatura: a antena, o farol, o microfone na porta aberta, o colete no capô"));
		l.add(new Item(carro(pm, l.size(), 0xE6E6E2, 0x2A3550, bits(pm, "viatura_antena_torta", "viatura_farol_lado", "viatura_giroflex_torto",
				"viatura_colete_teto"), -1, 0), Mecanismo.REPOUSO, "viatura: a antena torta, o farol de lado, o giroflex torto, o colete no teto"));
		l.add(new Item(carro(pm, l.size(), 0x2E2E30, 0xE6E6E2, bits(pm, "viatura_antena_partida", "viatura_giroflex_pendurado"), -1, 0),
				Mecanismo.REPOUSO, "viatura: a antena partida, o giroflex pendurado"));
		// as persianas abertas (Bombeiros4C.persianasAbertas: a base 9, as que faltam) e a carga
		Pinturas.Pintura vermelho = Pinturas.bombeiros(0xC1DADEL, new SplittableRandom(0x4C1L));
		TipoDeCarro bo = TipoDeCarro.BOMBEIRO;
		l.add(new Item(carro(bo, l.size(), vermelho.cor(), vermelho.cor2(), bits(bo, "persianas_carga"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1 << 1)), "caminhão de bombeiro: uma persiana aberta, cheio"));
		l.add(new Item(carro(bo, l.size(), vermelho.cor(), vermelho.cor2(), bits(bo, "persianas_carga"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 0b0111)), "caminhão de bombeiro: três de um lado, cheio"));
		l.add(new Item(carro(bo, l.size(), vermelho.cor(), vermelho.cor2(), 0, -1, 0), Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 0xFF)),
				"caminhão de bombeiro: todas abertas, vazio"));
		// a frota
		TipoDeCarro ar = TipoDeCarro.AUTO_RESGATE;
		l.add(new Item(carro(ar, l.size(), vermelho.cor(), vermelho.cor2(), bits(ar, "persianas_carga", "giroflex", "holofote", "espelhos"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 0b0111_0000)), "auto-resgate: as persianas da direita abertas, cheio"));
		TipoDeCarro ct = TipoDeCarro.CAMINHAO_TANQUE;
		l.add(new Item(carro(ct, l.size(), vermelho.cor(), 0xD8D6CE, bits(ct, "socorro_chama_e", "socorro_chama_d", "socorro_faixa_branca",
				"socorro_giroflex", "socorro_carretel", "espelhos"), -1, 0), Mecanismo.REPOUSO, "auto-tanque: a chama, a faixa, o giroflex, o carretel"));
		TipoDeCarro pc = TipoDeCarro.PICAPE_DE_COMANDO;
		l.add(new Item(carro(pc, l.size(), vermelho.cor(), vermelho.cor2(), bits(pc, "caixa", "giroflex", "santo_antonio"), 0, 0), Mecanismo.REPOUSO,
				"picape de comando: a caixa na caçamba, o giroflex, a porta aberta"));
		// o auto-escada (Bombeiros4C.poseDaEscada): recolhida, erguida, até a janela, torta
		TipoDeCarro ae = TipoDeCarro.AUTO_ESCADA;
		int escada = bits(ae, "cesto", "giroflex", "sapatas_baixadas");
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0), Mecanismo.REPOUSO,
				"auto-escada: recolhida, as sapatas baixadas, o cesto"));
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(-72, 68, 0, -68, 0, 0, 0, 0, 150)), "auto-escada: erguida, estendida"));
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(90, 58, 0, -58, 0, 0, 0, 0, 230)), "auto-escada: até a janela (a casa virada, a extensão)"));
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(35, 55, -35, -20, 0, 0, 0, 0, 110)), "auto-escada: erguida e torta (o último lance dobrado)"));
		// o CCI (Aeroporto4C.cciMecanismo): o canhão do teto de lado, as portas abertas, sem o canhão do para-choque; o vermelho nos aros
		TipoDeCarro cci = TipoDeCarro.CCI_DO_AEROPORTO;
		l.add(new Item(carro(cci, l.size(), 0xC8D43A, -1, bits(cci, "espelhos"), 0, 0), Mecanismo.daBase9(new Mecanismo.Base9(75, 0, 0, 0, 0, 0, 0, 0)),
				"CCI: o canhão do teto de lado, a porta aberta, o do para-choque arrancado"));
		l.add(new Item(carro(cci, l.size(), 0xB8302A, -1, bits(cci, "canhao_baixo", "espelhos"), -1, 1), Mecanismo.REPOUSO,
				"CCI: o canhão para a frente, os pneus no aro"));
		// os militares novos
		l.add(new Item(militar(TipoDeCarro.CAMINHAO_TANQUE_MILITAR, l.size(), "mangueira_puxada", "tampas_abertas", "espelhos"), Mecanismo.REPOUSO,
				"caminhão-tanque militar: a mangueira puxada, as bocas abertas"));
		l.add(new Item(militar(TipoDeCarro.CAMINHAO_COM_SHELTER, l.size(), "shelter", "shelter_mastro", "shelter_racks", "shelter_porta"),
				Mecanismo.REPOUSO, "shelter das comunicações: o mastro deitado, as antenas"));
		l.add(new Item(militar(TipoDeCarro.CAMINHAO_COM_SHELTER, l.size(), "shelter", "shelter_cruz", "shelter_macas", "shelter_porta_aberta"),
				Mecanismo.REPOUSO, "shelter da ambulância: a cruz, as macas, a porta aberta"));
		TipoDeCarro ps = TipoDeCarro.PECA_SHELTER;
		Pinturas.Pintura oliva = Pinturas.militar(ps, BASE, new SplittableRandom(0x4C2L));
		l.add(new Item(new Carro(ps, X0 + l.size() * PASSO + 0.5, Z + 0.5, Y, 90, 0, 0, Postura.Apoio.CHAO, oliva.cor(), oliva.cor2(), 2, 0, 0, -1, -1, 0,
				(oliva.extras() & ~bits(ps, "cruz", "mastro")) | ps.bit("mastro"), 0, 0x4C3L), Mecanismo.REPOUSO, "o shelter apeado nos macacos"));
		l.add(new Item(militar(TipoDeCarro.REBOQUE_MILITAR, l.size(), "torre_de_luz_de_pe"), Mecanismo.REPOUSO,
				"reboque: a torre de luz em pé, nas patolas"));
		l.add(new Item(militar(TipoDeCarro.REBOQUE_MILITAR, l.size(), "cozinha"), Mecanismo.REPOUSO, "reboque: a cozinha de campanha"));
		// a mina (NaMineradora4C.perfuratriz e pipa)
		TipoDeCarro pf = TipoDeCarro.PERFURATRIZ;
		l.add(new Item(carro(pf, l.size(), 0xC8A030, -1, bits(pf, "hastes", "numero"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(90, 0, 0, 0, 0, 25, 0, 0)), "perfuratriz: a torre torta, caída para um lado"));
		l.add(new Item(carro(pf, l.size(), 0xD07A2A, -1, bits(pf, "hastes_no_chao"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 90, 0, 0, 84)), "perfuratriz: a torre deitada (o transporte), as hastes no chão"));
		l.add(new Item(carro(ct, l.size(), 0xC8A030, 0xD8D6CE, bits(ct, "rega_barra_caida", "rega_pivo", "rega_canhao_lado", "rega_mangueira", "rega_po",
				"espelhos"), -1, 0), Mecanismo.REPOUSO, "caminhão-pipa: a barra caída, o canhão de lado, a mangueira caída"));
		// ⛑ 06/11/2026 (a 2ª rodada: no jogo, a base perto da metrópole das rodadas não é a do teste, e a busca longa no jogo leva minutos): os da
		// base e do aeroporto que ficaram sem foto do mundo, a partir do item 24 (os de antes não andam)
		TipoDeCarro he = TipoDeCarro.HELICOPTERO;
		String[] rotores = {"rotor", "rotor_torto", "cauda", "cauda_partida"};
		l.add(new Item(militarSem(he, l.size(), rotores, "cauda", "travas_rotor", "travas_capas"), Mecanismo.REPOUSO,
				"helicóptero amarrado: as pás nas meias, as cordas, as capas"));
		Carro resgate = militarSem(he, l.size(), rotores, "cauda", "rotor", "socorro_cruz", "socorro_macas", "socorro_guincho");
		l.add(new Item(resgate.comEstado(resgate.vidro(), 1, -1, resgate.amassado()), Mecanismo.REPOUSO,
				"helicóptero de resgate: a cruz, as macas, o guincho, a porta aberta"));
		l.add(new Item(militarSem(he, l.size(), rotores, "cauda_partida", "travas_escora", "rotor"), Mecanismo.REPOUSO,
				"helicóptero de cauda partida, escorado"));
		TipoDeCarro pa = TipoDeCarro.PECA_PA_DO_ROTOR;
		Pinturas.Pintura daPa = Pinturas.militar(he, BASE, new SplittableRandom(0x4C4L));
		for (String jeito : new String[] {"inteira", "partida", "cavaletes"}) {
			l.add(new Item(new Carro(pa, X0 + l.size() * PASSO + 0.5, Z + 0.5, Y, 90, 0, 0, Postura.Apoio.CHAO, daPa.cor(), -1, 2, 0, 0, -1, -1, 0,
					pa.bit(jeito), 0, 0x4C5L + l.size()), Mecanismo.REPOUSO, "a pá do rotor solta: " + jeito));
		}
		TipoDeCarro jp = TipoDeCarro.JIPE;
		l.add(new Item(militar(jp, l.size(), "transmissao_antena"), Mecanismo.REPOUSO, "jipe com a antena de chicote"));
		l.add(new Item(militar(jp, l.size(), "sapa_ferramentas"), Mecanismo.REPOUSO, "jipe com a pá e a picareta"));
		l.add(new Item(militarSem(jp, l.size(), new String[] {"santo_antonio", "capota", "galoes"}, "socorro_macas", "socorro_cruz"), Mecanismo.REPOUSO,
				"jipe ambulância: as macas e a cruz"));
		TipoDeCarro cm = TipoDeCarro.CAMINHAO_MILITAR;
		l.add(new Item(militar(cm, l.size(), "tropa_mochilas"), Mecanismo.REPOUSO, "caminhão militar com as mochilas"));
		l.add(new Item(militarSem(cm, l.size(), new String[] {"lona", "lona_rasgada"}, "tropa_lona_enrolada", "tropa_mochilas"), Mecanismo.REPOUSO,
				"caminhão militar com a lona enrolada"));
		Carro caida = militar(cm, l.size(), "tropa_carga_caida");
		l.add(new Item(caida.comEstado(caida.vidro(), 2, -1, caida.amassado()), Mecanismo.REPOUSO, "caminhão militar com a carga caída pela guarda"));
		TipoDeCarro cc = TipoDeCarro.CARRETA_DE_CONTEINER;
		l.add(new Item(carro(cc, l.size(), 0x46525A, -1, cc.bit("conteiner"), -1, 0), Mecanismo.REPOUSO, "carreta de contêiner: o contêiner fechado"));
		l.add(new Item(carro(cc, l.size(), 0x3F5C80, -1, cc.bit("conteiner_aberto"), -1, 0), Mecanismo.REPOUSO,
				"carreta de contêiner: o aberto com as malas, as caixas de isopor e os calços no chão"));
		l.add(new Item(carro(cc, l.size(), 0xC8A23A, -1, cc.bit("pallet"), -1, 0), Mecanismo.REPOUSO, "carreta de contêiner: o pallet com a rede"));
		// ⛑ 10/11/2026 (a 2ª PARTE DA 4C): os cortes das frentes de antes, a partir do item 39 (os de antes não andam). As motos no cavalete (de pé,
		// como a da calçada que para nele): a de resgate da frente do quartel (Veiculos4C2.motoDeResgate: o vermelho dos bombeiros, as tampas e os
		// alforjes brancos com a cruz, a chama no tanque) e a de trânsito da calçada (Veiculos4C2.deTransito: a branca, as tampas e os alforjes
		// no limão)
		TipoDeCarro mp = TipoDeCarro.MOTO_DA_POLICIA;
		int noCavalete = bits(mp, "cavalete", "para_brisa", "giroflex", "sirene", "alforje_e", "alforje_d");
		l.add(new Item(carro(mp, l.size(), vermelho.cor(), BRANCO_DO_RESGATE, noCavalete | bits(mp, "socorro_chama", "socorro_cruz"), -1, 0),
				Mecanismo.REPOUSO, "moto de resgate: a cruz nos alforjes brancos, a chama no tanque"));
		l.add(new Item(carro(mp, l.size(), BRANCO, LIMAO, noCavalete | bits(mp, "bauleto", "antena"), -1, 0), Mecanismo.REPOUSO,
				"moto de trânsito: a branca, as tampas e os alforjes no limão"));
		// o baú da rodovia com a rede armada debaixo (Veiculos4C2.comRede) e a picape do saque do cobre (NaIndustria.picapeDoSaque: o rolo de cabo
		// na caçamba, a porta do motorista aberta)
		TipoDeCarro bau = TipoDeCarro.CAMINHAO_BAU;
		l.add(new Item(carro(bau, l.size(), 0xD8D6CE, 0x2A4A78, bits(bau, "espelhos", "defletor", "rede_de_dormir"), -1, 0), Mecanismo.REPOUSO,
				"caminhão baú: a rede de dormir armada debaixo"));
		TipoDeCarro pk = TipoDeCarro.PICAPE;
		l.add(new Item(carro(pk, l.size(), 0x8C2A24, -1, pk.bit("cacamba_rolo"), 0, 0), Mecanismo.REPOUSO,
				"picape do saque: o rolo de cabo na caçamba, a porta aberta"));
		// a van do socorro interrompido com a porta de trás aberta e o armário de dentro aberto (Pecas4C2.comArmario) e a ambulância de caixa da rua
		// (Veiculos4C2.ambulanciaDeCaixa: as folhas de trás e a porta do lado abertas, os 3 armários, a maca)
		TipoDeCarro amb = TipoDeCarro.AMBULANCIA;
		l.add(new Item(carro(amb, l.size(), 0xE8E8E4, 0xB8302A, bits(amb, "giroflex", "van_armario_aberto"), 2, 0), Mecanismo.REPOUSO,
				"van do socorro: a porta de trás aberta, o armário de dentro aberto"));
		TipoDeCarro ac = TipoDeCarro.AMBULANCIA_DE_CAIXA;
		Pinturas.Pintura daCaixa = Pinturas.ambulanciaDeCaixa(0xC1DADEL, false, new SplittableRandom(0x4C6L));
		l.add(new Item(carro(ac, l.size(), daCaixa.cor(), daCaixa.cor2(), bits(ac, "folhas_abertas", "porta_lateral_aberta", "armario_1", "armario_2",
				"armario_3", "giroflex", "maca"), -1, 0), Mecanismo.REPOUSO, "ambulância de caixa: as folhas de trás e a porta do lado abertas, os armários, a maca"));
		// as peças: a porta arrancada do xadrez (Pecas4C2.portaDoXadrez: na cor da farda do camburão) e as pilhas de 2, 3 e 4 patinetes de aluguel
		// (Pecas4C2.pilha: o 1º e o 3º num tom, o 2º e o 4º noutro)
		Pinturas.Pintura farda = Pinturas.camburao(0xC1DADEL, true, new SplittableRandom(0x4C7L));
		l.add(new Item(carro(TipoDeCarro.PECA_PORTA_DO_XADREZ, l.size(), farda.cor(), -1, 0, -1, 0), Mecanismo.REPOUSO,
				"a porta do xadrez arrancada, deitada no chão"));
		TipoDeCarro pp = TipoDeCarro.PECA_PILHA_DE_PATINETES;
		for (int n = 2; n <= 4; n++) {
			int ex = (n >= 3 ? pp.bit("patinete_3") : 0) | (n >= 4 ? pp.bit("patinete_4") : 0);
			l.add(new Item(carro(pp, l.size(), 0x7CA644, 0x86B04E, ex, -1, 0), Mecanismo.REPOUSO, "a pilha de " + n + " patinetes"));
		}
		// a carreta de contêiner vazia tombada da cena largada (AtendimentoDeSolo.extrasDa4C2: a rolagem 90, o amarelo do pátio)
		l.add(new Item(carro(cc, l.size(), 0xC8A23A, -1, 0, -1, 0).comAngulos(0, 90), Mecanismo.REPOUSO, "carreta de contêiner tombada, vazia"));
		// o carro de treino dos bombeiros nos 4 tambores (Veiculos4C2.treinos: o cortado sem as rodas, 15 px acima do chão; os tambores são os
		// miúdos, abaixo)
		TipoDeCarro hs = TipoDeCarro.HATCH_SEM_TETO;
		l.add(new Item(new Carro(hs, X0 + l.size() * PASSO + 0.5, Z + 0.5, Y + ALTURA_DO_TAMBOR, 90, 0, 0, Postura.Apoio.CHAO, 0x5A6E8C, -1, 2, 2, 2, -1, -1, 0,
				0, 0, 31L * l.size() + 4007), Mecanismo.REPOUSO, "carro de treino nos 4 tambores (o teto cortado, sem as rodas)"));
		// a mesa e a cadeira do atendimento de solo largado: só os miúdos (o item sem veículo)
		l.add(new Item(null, Mecanismo.REPOUSO, "a mesa dobrável e a cadeira de plástico, de pé e tombadas"));
		// as estações dos compartilhados (12/11/2026; Compartilhados4C2.vitrine): a presa, as três depenadas (a de sem a roda de trás na arfagem
		// da conta), o patinete de pé e o deitado e a largada, nas 4 cores da frota da 2R
		for (com.devilsden.carros.Compartilhados4C2.Item it : com.devilsden.carros.Compartilhados4C2.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y, 90)) {
			l.add(new Item(it.carro(), it.pose() != null ? it.pose() : Mecanismo.REPOUSO, it.cena()));
		}
		// o ônibus articulado (12/11/2026; Articulados.vitrine): a caixa da frente e a de trás com a sanfona girada, cada uma no seu lugar
		for (com.devilsden.carros.Articulados.NaVitrine it : com.devilsden.carros.Articulados.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y, 90)) {
			l.add(new Item(it.carro(), it.pose(), it.cena()));
		}
		// a seção B (12/11/2026): o fora de estrada da oficina da mina sem os pneus de trás, nos cavaletes (OficinaDaMina4C2: o acessório
		// tras_nos_cavaletes e a base 9 sem o falta_1) e, na frente dele, os 3 carrinhos de bordo meio enterrados na areia (os miúdos, abaixo)
		TipoDeCarro fe = TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA;
		l.add(new Item(carro(fe, l.size(), 0xC8A23A, 0xC8A23A, bits(fe, "tras_nos_cavaletes", "frota_d4", "frota_u7"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1 << 1)),
				"fora de estrada na oficina: sem os pneus de trás, nos cavaletes; os carrinhos de bordo meio enterrados na frente"));
		// a seção E (13/11/2026; PatinetesEncostados.vitrine): o patinete encostado num poste de mentira (o cano de 3 blocos) e numa lixeira de
		// grade (os blocos de mentira, pelo porDaVitrine no montar), inclinado para a coisa, a manopla nela
		for (com.devilsden.carros.PatinetesEncostados.NaVitrine it : com.devilsden.carros.PatinetesEncostados.vitrine(X0 + l.size() * PASSO + 0.5, PASSO,
				Z + 0.5, Y, 90)) {
			l.add(new Item(it.carro(), Mecanismo.REPOUSO, it.cena()));
		}
		// a seção F (13/11/2026; MalasDa4C2.VITRINE): a mala de bordo rachada, a grande rachada e o estojo de violão, os 3 jeitos de cada um, cada
		// um num lugar só de miúdos (o item sem veículo; os miúdos no miudos(), pelo nome do item)
		for (String nome : com.devilsden.carros.MalasDa4C2.VITRINE) {
			l.add(new Item(null, Mecanismo.REPOUSO, nome));
		}
		// a seção I (13/11/2026): o helicóptero de resgate no H de mentira com as luzes (Helipontos4C2.vitrine: o de rotor inteiro e o amarrado) e,
		// da garagem da casa, o carro amassado de cima e a bicicleta encostada na parede de mentira (Garagens4C2.vitrine); os blocos de mentira
		// pelo porDaVitrine de cada um, no montar
		for (com.devilsden.carros.Helipontos4C2.NaVitrine it : com.devilsden.carros.Helipontos4C2.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y,
				90)) {
			l.add(new Item(it.carro(), Mecanismo.REPOUSO, it.cena()));
		}
		for (com.devilsden.carros.Garagens4C2.NaVitrine it : com.devilsden.carros.Garagens4C2.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y, 90)) {
			l.add(new Item(it.carro(), Mecanismo.REPOUSO, it.cena()));
		}
		// a seção J (13/11/2026; LixaoDaVila4C2.vitrine): as carcaças do lixão (o hatch despido, o sedã capotado, a picape de lado, a pilha) e a
		// carroça sem roda tombada no eixo (a cheia e a vazia); a de cima da pilha, a porta, as rodas, pelo porDaVitrine de cada um, no montar
		for (com.devilsden.carros.LixaoDaVila4C2.NaVitrine it : com.devilsden.carros.LixaoDaVila4C2.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y,
				90)) {
			l.add(new Item(it.carro(), it.pose(), it.cena()));
		}
		// a seção H (13/11/2026): o carro da fila em cima da fita de pregos, as rodas no aro (CarroNaFita.vitrine: o hatch e a picape dupla; a fita
		// pelo porDaVitrine, no montar) e o auto de linha do metrô nos três jeitos de carregar (AutoDeLinhaDoMetro.vitrine; os cones no miudos())
		for (Carro c : com.devilsden.carros.CarroNaFita.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y, 90)) {
			l.add(new Item(c, Mecanismo.REPOUSO, c.tipo().nome() + " em cima da fita de pregos, as rodas no aro"));
		}
		String[] cargas = {"os trilhos, os dormentes, o guindaste e as caixas", "a bobina de cabo e as caixas, a porta aberta", "vazio, sem o giroflex"};
		List<Carro> autos = com.devilsden.carros.AutoDeLinhaDoMetro.vitrine(X0 + l.size() * PASSO + 0.5, PASSO, Z + 0.5, Y, 90);
		for (int i = 0; i < autos.size(); i++) {
			l.add(new Item(autos.get(i), Mecanismo.REPOUSO, "auto de linha do metrô: " + cargas[i]));
		}
		return l;
	}

	/**
	 * Os miúdos da vitrine: as caixas de isopor (a fila de cima) e os calços (a de baixo), as 3 formas, no chão de pedra ao lado da carreta
	 * de contêiner aberto (o item 37), do lado da câmera da vista "diagonal" (o +z, com o rumo 90); desde 10/11/2026 (a 2ª parte), os tambores
	 * debaixo do carro de treino e a mesa e a cadeira no lugar sem veículo.
	 */
	static List<com.devilsden.carros.Miudos2C.Miudo> miudos() {
		int k = 37;
		int x = X0 + k * PASSO;
		List<com.devilsden.carros.Miudos2C.Miudo> l = new ArrayList<>();
		com.devilsden.carros.Miudos2C.Coisa isopor = com.devilsden.carros.Miudos2C.Coisa.CAIXA_DE_ISOPOR;
		com.devilsden.carros.Miudos2C.Coisa calco = com.devilsden.carros.Miudos2C.Coisa.CALCO_DE_RODA;
		for (int f = 0; f < 3; f++) {
			l.add(new com.devilsden.carros.Miudos2C.Miudo(x - 1 + 2 * f, Y, Z + 3, isopor, f, f, f));
			l.add(new com.devilsden.carros.Miudos2C.Miudo(x + 2 * f, Y, Z + 4, calco, f, f, f));
		}
		// a 2ª parte (10/11/2026): os tambores debaixo do carro de treino e a mesa e a cadeira no lugar sem veículo (achados pelo item, não pelo
		// número: a fila pode crescer)
		List<Item> itens = itens();
		for (int i = 0; i < itens.size(); i++) {
			Carro c = itens.get(i).carro();
			if (c != null && c.tipo() == TipoDeCarro.HATCH_SEM_TETO) {
				tambores(c, l);
			} else if (c == null && itens.get(i).nome().startsWith("a mesa")) {
				mesaECadeira(X0 + i * PASSO, l);
			}
		}
		// a seção B (12/11/2026): os carrinhos de bordo meio enterrados (CarrinhoEnterrado: de pé, inclinado e tombado, as cores 0 a 2) na frente
		// do fora de estrada da oficina, do lado da câmera da vista "diagonal" (o +z), cada um na areia queimada (o montar a põe embaixo)
		for (int i = 0; i < itens.size(); i++) {
			Carro c = itens.get(i).carro();
			if (c != null && c.tipo() == TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA) {
				for (int f = 0; f < 3; f++) {
					l.add(new com.devilsden.carros.Miudos2C.Miudo(X0 + i * PASSO - 3 + 3 * f, Y, Z + 5, com.devilsden.carros.Miudos2C.Coisa.CARRINHO_ENTERRADO, f,
							f, f));
				}
			}
		}
		// a seção F (13/11/2026): as malas rachadas e o estojo de violão (MalasDa4C2.vitrine) nos lugares só de miúdos deles, pelo nome do item
		for (int i = 0; i < itens.size(); i++) {
			if (itens.get(i).carro() == null) {
				l.addAll(com.devilsden.carros.MalasDa4C2.vitrine(itens.get(i).nome(), X0 + i * PASSO, Y, Z));
			}
		}
		// a seção H (13/11/2026): os dois cones do auto de linha do metrô, um na frente e um atrás dele (AutoDeLinhaDoMetro.conesDaVitrine)
		for (Item it : itens) {
			l.addAll(com.devilsden.carros.AutoDeLinhaDoMetro.conesDaVitrine(it.carro()));
		}
		return l;
	}

	/**
	 * Os 4 tambores debaixo do carro de treino: nas células das 4 pilhas de pneus de antes (a conta do NoQuartel.treino: o eixo da frente e o de
	 * trás, a 0,75 de cada lado; o Veiculos4C2.treinos põe o tambor na célula de cada pilha), no chão da vitrine.
	 */
	private static void tambores(Carro c, List<com.devilsden.carros.Miudos2C.Miudo> l) {
		double yaw = Math.toRadians(c.rumo());
		double fx = -Math.sin(yaw);
		double fz = Math.cos(yaw);
		for (int eixo : new int[] {c.tipo().eixoFrente, c.tipo().eixoTras}) {
			for (int lado : new int[] {-1, 1}) {
				double a = eixo / 16.0;
				double b = lado * 0.75;
				l.add(new com.devilsden.carros.Miudos2C.Miudo((int) Math.floor(c.x() + fx * a - fz * b), Y, (int) Math.floor(c.z() + fz * a + fx * b),
						com.devilsden.carros.Miudos2C.Coisa.TAMBOR, 0, 0, 0));
			}
		}
	}

	/**
	 * A mesa dobrável (a forma 0 de pé, a 2 tombada de lado) e a cadeira de plástico (a forma 0 de pé, a 1 tombada de costas; a cor 0 a branca, a
	 * 1 a verde), virada para a mesa como na cena (o rumo dela mais 2): as duas mesas na fila de trás e as quatro cadeiras na da frente, do lado
	 * da câmera da vista "diagonal" (o +z), no lugar de meio 'x'.
	 */
	private static void mesaECadeira(int x, List<com.devilsden.carros.Miudos2C.Miudo> l) {
		com.devilsden.carros.Miudos2C.Coisa mesa = com.devilsden.carros.Miudos2C.Coisa.MESA_DOBRAVEL;
		com.devilsden.carros.Miudos2C.Coisa cadeira = com.devilsden.carros.Miudos2C.Coisa.CADEIRA_DE_PLASTICO;
		l.add(new com.devilsden.carros.Miudos2C.Miudo(x - 2, Y, Z - 1, mesa, 0, 0, 0));
		l.add(new com.devilsden.carros.Miudos2C.Miudo(x + 2, Y, Z - 1, mesa, 2, 0, 1));
		l.add(new com.devilsden.carros.Miudos2C.Miudo(x - 3, Y, Z + 1, cadeira, 0, 0, 2));
		l.add(new com.devilsden.carros.Miudos2C.Miudo(x - 1, Y, Z + 1, cadeira, 0, 1, 2));
		l.add(new com.devilsden.carros.Miudos2C.Miudo(x + 1, Y, Z + 1, cadeira, 1, 0, 3));
		l.add(new com.devilsden.carros.Miudos2C.Miudo(x + 3, Y, Z + 1, cadeira, 1, 1, 3));
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		// o K da vitrine é o "indice" da câmera do /dd (IrNaColeta.camera: INDICE VISTA DIST ALT)
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos4c").then(Commands.literal("vitrine").executes(VitrineDa4C::montar)
				.then(Commands.literal("ver").then(IrNaColeta.camera(VitrineDa4C::ver))))));
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<Item> l = itens();
		List<com.devilsden.carros.Miudos2C.Miudo> miudos = miudos();
		for (int k = 0; k < l.size(); k++) {
			int cx = X0 + k * PASSO;
			for (int x = cx - MEIO; x <= cx + MEIO; x++) {
				for (int z = Z - MEIO; z <= Z + MEIO; z++) {
					level.setBlock(pos.set(x, Y - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int y = Y; y < Y + 8; y++) {
						level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			Item it = l.get(k);
			for (com.devilsden.carros.Miudos2C.Miudo m : miudos) {
				if (Math.abs(m.x() - cx) <= MEIO) {
					level.setBlock(pos.set(m.x(), m.y(), m.z()), com.devilsden.carros.Miudos2C.estado(m), 2);
					// o carrinho meio enterrado (a seção B, 12/11/2026) afunda na areia queimada de baixo, não na pedra do chão da vitrine
					if (m.coisa() == com.devilsden.carros.Miudos2C.Coisa.CARRINHO_ENTERRADO) {
						level.setBlock(pos.set(m.x(), m.y() - 1, m.z()), com.devilsden.terra.BlocosTerra.AREIA_QUEIMADA.defaultBlockState(), 2);
					}
				}
			}
			if (it.carro() == null) {
				continue;
			}
			// a seção E (13/11/2026): o poste e a lixeira de mentira do patinete encostado, antes dele (nada para os outros itens)
			com.devilsden.carros.PatinetesEncostados.porDaVitrine(level, it.carro(), pos);
			// a seção I (13/11/2026): o H pintado e as luzes debaixo do helicóptero, a parede da bicicleta encostada (nada para os outros)
			com.devilsden.carros.Helipontos4C2.porDaVitrine(level, it.carro(), pos);
			com.devilsden.carros.Garagens4C2.porDaVitrine(level, it.carro(), pos);
			// a seção J (13/11/2026): a de cima da pilha (antes da de baixo, como no mundo), a porta e as rodas no chão (nada para os outros)
			com.devilsden.carros.LixaoDaVila4C2.porDaVitrine(level, it.carro(), pos);
			// a seção H (13/11/2026): a fita de pregos debaixo das rodas da frente do carro da fita (nada para os outros)
			com.devilsden.carros.CarroNaFita.porDaVitrine(level, it.carro(), pos);
			for (int chx = Math.floorDiv(cx - MEIO, 16); chx <= Math.floorDiv(cx + MEIO, 16); chx++) {
				for (int chz = Math.floorDiv(Z - MEIO, 16); chz <= Math.floorDiv(Z + MEIO, 16); chz++) {
					Estacionar.colocar(level, it.carro(), it.mecanismo(), chx * 16, chz * 16, pos, null);
				}
			}
		}
		String texto = "[dd] veiculos4c vitrine: " + l.size() + " itens de (" + X0 + ", " + Y + ", " + Z + ") a cada " + PASSO + " blocos em x";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int k = IntegerArgumentType.getInteger(ctx, "indice");
		List<Item> l = itens();
		if (k >= l.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vitrine tem " + l.size() + " itens"));
			return 0;
		}
		Item it = l.get(k);
		// o lugar só de miúdos (a mesa e a cadeira, 10/11/2026): o meio dele, de frente como os veículos (o rumo 90)
		double x = it.carro() != null ? it.carro().x() : X0 + k * PASSO + 0.5;
		double z = it.carro() != null ? it.carro().z() : Z + 0.5;
		float rumo = it.carro() != null ? it.carro().rumo() : 90;
		return IrNaColeta.voar(ctx, jogador, new double[] {x, Y, z}, rumo, it.nome(), "veiculos4c vitrine " + k);
	}
}
