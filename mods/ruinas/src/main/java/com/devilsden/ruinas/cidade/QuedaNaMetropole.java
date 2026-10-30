package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.ruinas.cidade.FaixaDoAviao.Estado;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Golpe;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Lamina;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Medidas;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Parte;
import com.devilsden.ruinas.cidade.FaixaDoAviao.Variante;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * A QUEDA DE AVIÃO DENTRO DA METRÓPOLE (M4A2h-a, 10/10/2026; o PLANO da queda). O pedido do dono, de 10/10/2026
 * (docs/design/01-capitulo-1-ambientacao.md, "A queda de avião dentro das metrópoles"; a memória [[queda-na-metropole]]): "quando a
 * cidade já está de pé, simular realmente o avião caindo, levando tudo com ele e destruindo esse cenário", em 1 de cada 20 metrópoles; o
 * ermo fica como está; o resto da cidade em "degradê em volta do rasgo"; a silhueta do avião na fachada "em poucas quedas". O estudo e o
 * plano em docs/design/estudos/m4a2h/ (a crítica vence o plano onde eles divergem). ⚑ Todos os números que não são do dono são proposta
 * do agente, para calibrar na medida e julgar nas fotos.
 * <p>
 * É o PASSO 6 da planta da metrópole (PlantaDaMetropole.de, depois das explosões): conta pura, uma vez por cidade, sobre a planta pronta,
 * NENHUM BLOCO. Cada chunk escreve depois a parte dele da cidade já destruída (a geração escreve um chunk de cada vez: o avião caindo na
 * cidade pronta só sai igual em qualquer ordem de chunks como conta). Quem lê o plano (a API do Plano, que sai inteira daqui: as partes
 * b, c e d só leem): o corte dos prédios no Arquiteto (b), o chão e o mobiliário (c), o avião e os carros no mod Carros (d).
 * <ol>
 * <li>QUEM TEM: o dado da semente da metrópole com o sal próprio, no canal C_TEM (1650), contra CHANCE (1 em 20, o dono): só a ficha da
 * cidade; sem a queda, nenhum outro sorteio muda (as 19 de cada 20 iguais, bloco a bloco). A chave "todas" (Regras.todas: o mundo de
 * teste em que toda metrópole tem a queda; salva no mundo pela ChaveDaQuedaNaMetropole, só o mod dev liga) passa por cima do dado.</li>
 * <li>O AVIÃO: a família (o jato largo 40%, o médio 30%, o turbo-hélice 20%, o regional 10%; na cidade com aeroporto, metade das
 * quedas com a família do aeroporto e o destroço do lado dele), a variante (os tonéis e a envergadura: FaixaDoAviao), a força, o fogo.</li>
 * <li>O JEITO e o CAMINHO: pela avenida (35%), pela grade (45%) ou o mergulho (20%); até TENTATIVAS lugares, cada um com os sorteios dele
 * (a sequência não muda se um lugar não serve): o destroço principal planejado D num lugar aberto, o rumo, a descida, a rolagem, o
 * deslize; o toque T e a entrada E. Cada lugar passa pelo LONGE DE QUÊ (Regra) na UNIÃO do que a queda escreve ou põe (a crítica, 3): o
 * núcleo, os montes, os lugares das peças e a zona à frente de S, o campo do mergulho e o pé dos prédios onde caem as peças do voo.
 * Sem lugar no jeito sorteado, os outros jeitos (a crítica, 3: o jeito muda antes de a cidade ficar sem a queda).</li>
 * <li>O DEGRADÊ (o dono, 10/10/2026, e a crítica, 10): antes de ler os desenhos, os prédios tocados pelo caminho planejado ficam com o
 * estado × 0,5 a 0,8, e os de perto do rasgo (até o raio do bairro da família), × 0,6 a 0,8 diminuindo até 1 com a distância; a planta
 * troca as fichas antes de sair (todos os leitores seguem juntos).</li>
 * <li>A VARREDURA: o desenho CRU (Arquiteto.desenhoCru: o desenho de antes do estrago) dos prédios do caminho escolhido, bloco a bloco
 * contra a silhueta arrastada pela linha (o avião rígido: a asa chega num lugar depois do nariz, o da variante); as asas quebram
 * (a resistência W de cada uma), os motores saem (num prédio, com 6 blocos de miolo somados nele, ou de 20 a 60 depois de T), a força
 * se gasta SÓ NO CHÃO (de T em diante: o atrito e os blocos), e o avião para em S (D, ou antes).</li>
 * <li>AS CLASSES dos prédios (o estudo da destruição, 4.1, e a crítica, 1 e 5): o sopro, o alto cortado, o rasgo (só num prédio de até 20
 * de fundo; senão vira alto cortado), o arrasado, só a asa e a PARADA (S dentro do prédio). O só a asa SEM ARMAÇÃO é o arrasado da asa
 * (a crítica, 1: a fenda separa o prédio sem aço, e ele cai). O lote aberto (o parque, o estacionamento) onde a fuselagem passa no chão
 * fica arrasado, e o avião parado nele não é a parada no prédio. A silhueta (o dono: ~20% das quedas, prédios de até 6 andares, com uma
 * asa já perdida).</li>
 * <li>O CHÃO, OS MONTES, AS ZONAS: o núcleo (as colunas que o chão da queda reescreve, separado dos lugares das peças: a crítica, 2), a
 * marca de cada coluna e o topo, os montes, as zonas do mobiliário forçado (o estudo da destruição, 5.4), o fogo e o bairro, o índice por
 * chunk.</li>
 * <li>AS EXPLOSÕES da cidade que encostam na faixa ou no núcleo saem da lista da planta (só nesta cidade).</li>
 * </ol>
 * O DETERMINISMO (a crítica, 12): todo seno, cosseno, arco e potência pelo StrictMath (um teste lê o fonte); nenhuma iteração de HashMap
 * decide nada (as listas em ordem, os prédios pela semente); o hash de 500 planos fica fixo no QuedaNaMetropoleTest.
 */
public final class QuedaNaMetropole {
	// ================================================================================================== os sorteios
	/** O sal da queda na metrópole (conferido único entre os sais das Ruínas), sempre com a semente da metrópole. */
	public static final long SAL_QUEDA_NA_METROPOLE = 0x0E7A_C1DA_DE5A_1650L;
	/** 1650 a 1669: o plano (esta parte, a). O 1650 é o dado "tem queda", tirado antes de tudo. */
	public static final long C_TEM = 1650;
	public static final long C_JEITO = 1651;
	public static final long C_FAMILIA = 1652;
	public static final long C_VARIANTE = 1653;
	public static final long C_AEROPORTO = 1654;
	public static final long C_LUGAR = 1655;
	public static final long C_RUMO = 1656;
	public static final long C_DESCIDA = 1657;
	public static final long C_DESLIZE = 1658;
	public static final long C_FORCA = 1659;
	public static final long C_QUEBRA = 1660;
	public static final long C_PREDIO = 1661;
	public static final long C_ESTADO = 1662;
	public static final long C_FOGO = 1663;
	public static final long C_MARCAS = 1664;
	public static final long C_SILHUETA = 1665;
	public static final long C_CAUDA = 1666;
	public static final long C_OBJETO = 1667;
	public static final long C_ESTILHACOS = 1668;
	/** O ruído das colunas (a beira do sulco, a terra jogada, a beira do fogo). */
	public static final long R_MARCA = 1669;
	/** 1670 a 1679: RESERVADOS para os prédios cortados (a parte b: a queima do bairro com sorteio próprio, a crítica 17). */
	public static final long[] CANAIS_DOS_PREDIOS = {1670, 1671, 1672, 1673, 1674, 1675, 1676, 1677, 1678, 1679};
	/** 1680 a 1689: RESERVADOS para o chão e o mobiliário (a parte c). */
	public static final long[] CANAIS_DO_CHAO = {1680, 1681, 1682, 1683, 1684, 1685, 1686, 1687, 1688, 1689};
	/** 1690 a 1699: de reserva. */
	public static final long[] CANAIS_DE_RESERVA = {1690, 1691, 1692, 1693, 1694, 1695, 1696, 1697, 1698, 1699};
	/** Os pares (sal, canal) da queda na metrópole, com as faixas das partes b e c já reservadas (b e c não editam esta tabela). */
	public static final long[][] CANAIS = tabela();

	private static long[][] tabela() {
		List<long[]> t = new ArrayList<>();
		for (long c : new long[] {C_TEM, C_JEITO, C_FAMILIA, C_VARIANTE, C_AEROPORTO, C_LUGAR, C_RUMO, C_DESCIDA, C_DESLIZE, C_FORCA, C_QUEBRA,
				C_PREDIO, C_ESTADO, C_FOGO, C_MARCAS, C_SILHUETA, C_CAUDA, C_OBJETO, C_ESTILHACOS, R_MARCA}) {
			t.add(new long[] {SAL_QUEDA_NA_METROPOLE, c});
		}
		for (long[] faixa : new long[][] {CANAIS_DOS_PREDIOS, CANAIS_DO_CHAO, CANAIS_DE_RESERVA}) {
			for (long c : faixa) {
				t.add(new long[] {SAL_QUEDA_NA_METROPOLE, c});
			}
		}
		return t.toArray(new long[0][]);
	}

	// ======================================================================================== os números (proposta)
	/** A chance de uma metrópole ter a queda: 1 em 20 (o dono, 10/10/2026: ~6 por mundo de teste de 98 × 98 km, ~122 metrópoles). */
	public static final double CHANCE = 1.0 / 20;
	/** Os lugares que cada jeito tenta (QM:554; o estudo da cidade, 4.4: 351 de 351 no modelo do estudo). */
	public static final int TENTATIVAS = 48;
	/** Os jeitos acumulados: pela avenida 35%, pela grade 45%, o mergulho 20% (D 2.1). */
	static final double[] JEITOS = {0.35, 0.80};
	/** O destroço principal a 0,15 a 0,65 do raio (C 4.2). */
	static final double PERTO_DO_CENTRO = 0.15;
	static final double LONGE_DO_CENTRO = 0.65;
	/** O lugar do destroço principal, acumulado: a avenida com a avenida 50, com a rua 30, o parque ou o estacionamento 20 (C 4.2). */
	static final double[] LUGARES = {0.5, 0.8};
	/** As famílias, na ordem da FaixaDoAviao.MEDIDAS (o turbo-hélice, o regional, o médio, o largo), acumuladas: 20, 10, 30 e 40% (D 3.1). */
	static final double[] FAMILIAS = {0.20, 0.30, 0.60, 1.0};
	/** A família do aeroporto (a mistura do acidente da planta sem o teco-teco, QM:583-589): o regional (40, 29, 31) e o internacional. */
	static final double[] FAMILIAS_DO_REGIONAL = {0.40, 0.69, 1.0, 1.0};
	static final double[] FAMILIAS_DO_INTERNACIONAL = {0, 0, 0.5, 1.0};
	/** Na cidade com aeroporto, metade das quedas é do aeroporto: a família dele e D do lado dele (±60° do rumo da cerca, C 4.5). */
	static final double DO_AEROPORTO = 0.5;
	static final double LADO_DO_AEROPORTO = 60;
	/** A descida de cada jeito (graus): a avenida 5 a 10, a grade 4 a 8 (medido, C 4.3), o mergulho 25 a 50. */
	static final double[][] DESCIDA = {{5, 10}, {4, 8}, {25, 50}};
	/** O deslize planejado (de T a D) de cada família (C 4.1, o medido). */
	static final double[][] DESLIZE = {{70, 150}, {90, 180}, {110, 220}, {130, 250}};
	/** Na grade: 70% pelo lado do centro (o rumo do centro para D, ±30°) e sempre de 20 a 70° das linhas da grade (C 4.3, D 2.2). */
	static final double PELO_CENTRO = 0.7;
	static final double JANELA_DO_CENTRO = 30;
	static final double[] NA_GRADE = {20, 70};
	/** Na avenida (a crítica, 6): o voo torto de 4 a 12° e o deslize no eixo, afastado até 4 (a linha dobra em T). */
	static final double[] TORTO_DO_VOO = {4, 12};
	static final double AFASTADO = 4;
	/** A rolagem nos rasantes: até 20° (D 2.2). */
	static final double ROLAGEM = 20;
	/** A entrada: até a linha passar disto acima do chão, ou sair do círculo (C 4.1). */
	static final double ALTURA_DA_ENTRADA = 130;
	/**
	 * A força F, o atrito por bloco no chão e a resistência W de cada asa, por família (D 2.3: o ponto de partida), e o custo de cada bloco
	 * do prédio arrancado no chão (D 2.3: 1 no miolo, 0,5 na casca). ⛑ 10/10/2026, a calibração (QuedaNaMetropoleTest, as 351 metrópoles dos
	 * mundos 11, 22 e 33 com a chave): com a força do estudo, o avião chegava a D em 285 de 286 rasantes (a força gasta até D era 0,6 de F
	 * na mediana); com a força × 0,7, em 84%, mas parava dentro de um prédio em só 4,5% (o atrito era o grosso da conta, e o avião parava
	 * em qualquer lugar do deslize); com o atrito pela metade, de novo em quase todos. Os alvos (o plano, 4.3: S em D em 65 a 85%, dentro de
	 * um prédio em 10 a 20%) pedem os prédios mais caros que o atrito: o bloco custa o dobro do estudo e a força é a do estudo vezes o FATOR
	 * de cada jeito (na avenida o deslize corre na rua: o avião para na rua ou em D).
	 */
	static final double[][] FORCA = {{2000, 3000}, {2500, 3500}, {4500, 6500}, {8000, 12000}};
	static final double[] FATOR_DA_FORCA = {0.75, 0.68, 1};
	static final double[] ATRITO = {10, 12, 18, 28};
	static final double CUSTO_DO_MIOLO = 2;
	static final double CUSTO_DA_CASCA = 1;
	static final double[] RESISTENCIA_DA_ASA = {120, 120, 200, 350};
	/**
	 * O motor sai quando o miolo dele arranca isto de um prédio, somado por lado em todo o prédio (D 3.2: "quando bate num prédio na altura
	 * dele"; a segunda revisão, 10/10/2026: contado só dentro de cada grupo de mesmo τ, de um ou dois blocos, o motor nunca saía num prédio).
	 */
	static final int MOTOR_SOLTA = 6;
	/** O motor que chega ao chão sai de 20 a 60 depois de T (os riscos dos motores, D 5.1). */
	static final double[] MOTOR_NO_CHAO = {20, 60};
	/** Em T, cada asa que sobrou quebra na raiz nesta chance (D 3.2). */
	static final double QUEBRA_NA_RAIZ = 0.5;
	/** O fogo (D 6): 80% das quedas; o raio no tonel da asa e o bairro queimado por família; o tonel de 0,8 a 0,95 de T a S. */
	static final double COM_FOGO = 0.8;
	static final double[][] RAIO_DO_FOGO = {{10, 18}, {10, 18}, {16, 26}, {22, 35}};
	static final double[][] BAIRRO = {{30, 55}, {30, 55}, {45, 80}, {60, 110}};
	static final double[] CENTRO_DO_FOGO = {0.8, 0.95};
	/** A beira do fogo de 0,7 a 1,25 do raio pelo ruído do ângulo (D 6). */
	static final double[] BEIRA_DO_FOGO = {0.7, 1.25};
	/**
	 * O DEGRADÊ (o dono, 10/10/2026: "o caminho do avião arrasado, os quarteirões em volta mais destruídos e queimados, diminuindo com a
	 * distância; longe dele, a cidade normal"; os números de D 4.3 e 6, proposta para medir): o tocado × 0,5 a 0,8; o vizinho, até o raio do
	 * bairro da família a partir da beira da faixa, × 0,6 a 0,8 subindo até 1 (smoothstep); o rasgo conta onde a linha está a até
	 * LINHA_BAIXA do chão.
	 */
	static final double[] TOCADO = {0.5, 0.8};
	static final double[] VIZINHO = {0.6, 0.8};
	static final double LINHA_BAIXA = 30;
	static final double ESTADO_MINIMO = 0.05;
	/** O rasgo (C) só num prédio de até 20 de fundo ao longo da linha; senão vira o alto cortado (a regra do fundo, plano 3.5). */
	static final double FUNDO_DO_RASGO = 20;
	/** O alto cortado (B): o alto do prédio até a coroa da fuselagem mais isto. */
	static final double ACIMA_DA_COROA = 2;
	/** O arrasado (D): o fundo da fuselagem a até 4 do piso; a faixa da fuselagem mais 3 a 6 de cada lado vai ao piso (D 4.1). */
	static final double ARRASA_ATE = 4;
	static final double[] ALEM_DA_FUSELAGEM = {3, 6};
	/**
	 * A SILHUETA (o dono, 10/10/2026: "Sim, em poucas quedas": ~20%, só prédios de até 6 andares, quebrada de um lado): sorteada nesta chance
	 * entre as quedas em que o primeiro rasgo elegível existe (com armação, até 6 andares, uma asa perdida e a outra inteira). ⚑ Calibrada na
	 * medida (QuedaNaMetropoleTest, a variedade): a fração das quedas com a silhueta perto de 20%. ⛑ 10/10/2026, a segunda revisão (era
	 * 0,66): com o motor saindo no prédio que o arrancou, os rasgos caíram de 1.088 para 701 nas 609 quedas (o prédio golpeado só pelo motor
	 * que seguia preso deixou de ser rasgo), e a silhueta, de 20,4 para 14,8%.
	 */
	static final double SILHUETA = 0.9;
	static final int ANDARES_DA_SILHUETA = 6;
	/**
	 * A SILHUETA LEGÍVEL (a integração do M4A2h, 10/10/2026; o que a parte b viu nas prévias das fachadas, o doc 08, "Os prédios cortados":
	 * a deriva do jato largo, 11,3 acima do eixo, passava do telhado do prédio de até 6 andares, e pela avenida o avião batia na fachada
	 * quase de raspão, o desenho esticado). ⚑ Proposta do agente, pela medida: entre os rasgos elegíveis (até 6 andares, com armação, uma
	 * asa quebrada), a silhueta fica no de maior NOTA (Varredura.nota): 2, o eixo ENTRA NO LOTE DE FRENTE (por uma face a até
	 * ANGULO_DA_SILHUETA graus da normal: o desenho esticado no máximo 1/cos dele) com a DERIVA INTEIRA DEBAIXO DO TELHADO (em toda coluna
	 * que ela toca, o alto do desenho cru fica FOLGA_DA_DERIVA ou mais acima do bloco mais alto dela: o contorno fecha em cima); 1, só de
	 * frente; 0, os outros; o primeiro entre os de mesma nota. A quebra forçada da asa vale também quando o rasgo de asas inteiras tem a nota
	 * maior. Como regras duras, a fração do dono caía: a deriva debaixo do telhado deixava a silhueta em 2% das quedas (12 de 609: num prédio
	 * de até 6 andares o rasgo passa com o eixo alto, e a deriva, de 5,8 a 11,3 acima dele, chega ao telhado na maioria) e só de frente, em
	 * 11,7% (71 de 609; o QuedaNaMetropoleTest, 10/10/2026). Desligada (a Regra SILHUETA_LEGIVEL), a escolha de antes: o primeiro rasgo
	 * elegível.
	 */
	static final int FOLGA_DA_DERIVA = 1;
	static final double ANGULO_DA_SILHUETA = 45;
	/** A cauda (D 7.1): de pé 45%, deitada 30%, presa num prédio 25% (só num alto cortado de 3 a 8 andares antes de T; senão deitada). */
	static final double[] CAUDA = {0.45, 0.75};
	static final int[] ANDARES_DA_CAUDA = {3, 8};
	/** Longe de quê (blocos; a tabela 3.3 do plano, com a crítica, 3 e 4). */
	static final int BORDA = PlantaDaMetropole.BORDA_DO_CHAO;
	static final double PRACA = PlantaDaMetropole.PRACA + 4;
	static final double MONUMENTO = 17;
	static final double FOLGA_DO_MONUMENTO = 4;
	static final double ESTACAO = 12;
	static final double RESERVA = 2;
	static final double CRATERA_DO_METRO = 3;
	/** A meia largura do túnel e da caixa da estação de lado (a do estudo da cidade). */
	static final int TUNEL = 8;
	static final double RODOVIA = 16;
	static final double[] PRIMEIRO_TOQUE = {12, 70};
	static final int PREDIOS_ANTES_DO_TOQUE = 2;
	static final double ACIMA_DO_CHAO = 2;
	/**
	 * O chão cru (a crítica, 4b): da beira do chão aplainado até FORA_DO_CHAO e mais APROXIMACAO blocos, pelo teto das células do gerador
	 * (CELULA: os cantos nos múltiplos de 4) debaixo do eixo e da ponta da asa de baixo, a cada bloco (desde a revisão, 10/10/2026; antes,
	 * um canto só a cada PASSO_DO_CHAO_CRU, que ficou só para a prova).
	 */
	static final double APROXIMACAO = 200;
	static final double PASSO_DO_CHAO_CRU = 20;
	static final double FOLGA_DO_CHAO_CRU = 4;
	static final int CELULA = QuedasDoMundo.CELULA_DO_GERADOR;
	/** As marcas do chão (D 5.1). */
	static final double[] LARGURA_DO_SULCO = {4, 4, 5, 7};
	static final double[] FUNDO_DO_SULCO = {1, 2};
	static final double[] ANTES_DO_NARIZ = {4, 12};
	static final double TERRA_EMPURRADA = 0.7;
	static final double RISCO_DOS_MOTORES = 0.6;
	static final double RISCO_DA_PONTA = 0.7;
	static final double ROLAGEM_DO_RISCO = 8;
	static final double[] RISCO_ANTES_DE_T = {8, 25};
	static final double[] BACIA = {3, 6};
	static final double[] FUNDO_DA_BACIA = {1, 2};
	static final double[][] CRATERA = {{6, 10}, {6, 10}, {6, 10}, {10, 14}};
	static final double[] FUNDO_DA_CRATERA = {3, 6};
	static final double BEIRA_DA_CRATERA = 2;
	/**
	 * A LAJE SOLTA DA BEIRA (o plano, 4.5: "o asfalto: rachado em toda a faixa na rua; 15 a 30% em laje rachada, só na borda do núcleo"; a
	 * integração, 10/10/2026): na beira do núcleo onde o topo fica no asfalto rachado (a pista da rua, sem a terra jogada e sem a marca
	 * queimada), a laje de asfalto rachado solta em cima do topo, nesta fração (sorteada por queda) das colunas, pelo ruído de cada uma (o
	 * lajeSolta). A parte c a escreve e o
	 * chão do mod Carros (o ChaoDaMetropole) a conta como a laje da rua, meio bloco acima do topo: a peça deita em cima dela, e o miúdo não
	 * vai nela. ⚑ Proposta do agente.
	 */
	static final double[] LAJE_NA_BEIRA = {0.15, 0.30};
	/** O mergulho (D 4.1): o arrasado em volta da cratera até 10 a 25 além dela; a coroa até 1,6 vez, num cone de ±25° à frente. */
	static final double[] ARRASADO_DO_MERGULHO = {10, 25};
	static final double COROA_DO_MERGULHO = 1.6;
	static final double CONE_DO_MERGULHO = 25;
	static final double[] CAMPO_DO_MERGULHO = {40, 120};
	static final double[] ESTILHACOS = {5, 15};
	/** Os montes (D 5.2): o alto cortado a 0,3 a 1 vez a altura do corte além da fachada, de 2 a 5 de alto e raio de 4 a 10. */
	static final double[] MONTE_DO_ALTO = {0.3, 1.0};
	static final double[] ALTURA_DO_MONTE = {2, 5};
	static final double[] RAIO_DO_MONTE = {4, 10};
	static final double[] TRANSBORDA = {3, 12};
	static final double[] SAIDA_DO_RASGO = {1, 3};
	/** As zonas do mobiliário forçado (D 5.4): o voo baixo e a asa baixa a até 6 acima da rua. */
	static final double BAIXO = 6;
	/** Os motores jogados para a frente: até 0,15 do deslize além de S, de 6 a 20 de lado (D 7.1; a crítica, 3). */
	static final double ALEM_DE_S = 0.15;
	static final double LADO_DOS_MOTORES = 20;
	/** O sopro (A): a faixa passa de 1 a 6 acima, ou até 30 de lado (D 4.1). */
	static final double SOPRO_DE_LADO = 30;
	static final double SOPRO_ACIMA = 6;

	// ================================================================ a catástrofe (a primeira rodada no jogo, 11/10/2026; ⚑ proposta)
	/*
	 * A CATÁSTROFE (o dono: "muito destruída por conta da queda de um avião", "destruindo prédios e ruas. Vai ser realmente uma catástrofe",
	 * "um avião simplesmente passar rasgado e quebrar tudo no caminho dele"). A primeira rodada no jogo (11/10/2026) mostrou, de cima, uma
	 * faixa de terra estreita, reta e de largura constante cruzando a grade, como uma estrada de terra, e quase nenhum prédio destruído de
	 * verdade (a maioria A, o vidro, e E, a fenda fina da asa). Os números abaixo são proposta do agente, para o dono julgar nas fotos.
	 */
	/** Os canais da catástrofe, tirados da reserva (1690 a 1693; de 1694 a 1699 seguem de reserva). */
	static final long C_FAIXA = 1690;
	static final long C_LEQUE = 1691;
	static final long C_CHAMAS = 1692;
	/** O ruído das colunas da faixa larga (os materiais do chão dela, as manchas da laje). */
	static final long R_FAIXA = 1693;
	/**
	 * O IMPACTO (a zona do toque com a envergadura inteira que chegou a T, de cada lado): de IMPACTO_ATRAS × a meia envergadura antes de T
	 * (a asa baixa e a ponta encostam antes do nariz) a IMPACTO_FRENTE × ela depois (o avião ainda inteiro arrastando antes das asas
	 * quebrarem), sorteados por queda, mais largo no meio e afinando nas pontas até 1 − LENTE da envergadura.
	 */
	static final double[] IMPACTO_ATRAS = {0.20, 0.35};
	/**
	 * A envergadura do impacto nunca abaixo desta fração da inteira: a faixa da LARGURA DO AVIÃO onde ele bate (a asa de fora que quebrou
	 * nos prédios do voo vem rolando junto e bate no chão com ele; ⚑ proposta do agente, pela rodada: com a envergadura que chegou, o
	 * impacto do jato largo que perdeu as asas nas torres do voo ficava com 2 × 11 de largura, a fuselagem e os motores).
	 */
	static final double FRACAO_NO_TOQUE = 1.0;
	static final double[] IMPACTO_FRENTE = {0.60, 0.95};
	static final double LENTE = 0.35;
	/**
	 * A BEIRA da faixa larga, nada com cara de padrão: a onda de ± ONDA_DA_BEIRA da meia largura, com nós a cada PASSO_DA_BEIRA blocos ao longo
	 * da linha (um sorteio por lado), e o dente de ± DENTE_DA_BEIRA blocos de cada coluna.
	 */
	static final double ONDA_DA_BEIRA = 0.35;
	static final double PASSO_DA_BEIRA = 13;
	static final double DENTE_DA_BEIRA = 1.2;
	/**
	 * O LEQUE de destroços (só o chão, e o lote baixo de dentro dele): de T até além de S (ALEM_DE_S do deslize mais LEQUE_ALEM), a meia
	 * largura abrindo do raio da fuselagem mais LEQUE_NO_TOQUE até LEQUE_NO_FIM × a meia envergadura (pelo menos LEQUE_MINIMO), pela
	 * FORMA_DO_LEQUE: no fim, mais largo que a envergadura (os pedaços jogados para a frente e para os lados). No miolo
	 * dele (até MIOLO_DO_LEQUE da meia largura), o lote baixo (até ANDARES_DO_LEQUE andares, o parque, o estacionamento) fica arrasado: os
	 * pedaços jogados para a frente passam por cima das casas.
	 */
	static final double LEQUE_NO_TOQUE = 6;
	static final double LEQUE_NO_FIM = 2.4;
	static final double LEQUE_MINIMO = 28;
	static final double LEQUE_ALEM = 20;
	/** A forma do leque: a meia largura abre com a fração do comprimento elevada a isto (menos de 1: abre logo depois do impacto). */
	static final double FORMA_DO_LEQUE = 0.6;
	static final double MIOLO_DO_LEQUE = 0.7;
	static final int ANDARES_DO_LEQUE = 5;
	/**
	 * O ANEL DO VIDRO: a medida dos prédios sem golpe a até isto da beira da faixa larga (o vidro que a onda do Arquiteto leva; nenhuma
	 * classe a mais: a onda chega aos prédios sem corte, e o sopro A segue o do voo), e a folga da extensão da queda em volta da faixa.
	 */
	static final double ANEL_DO_SOPRO = 10;
	/** A folga da conta barata da faixa larga (Plano.longeDaFaixa): maior que o maior lote, para a fenda da parte b ter a distância de verdade. */
	static final double LONGE_DA_FAIXA = 64;
	/**
	 * O CHÃO DA FAIXA LARGA (as colunas dela no núcleo), pelo que fez cada marca, nunca em manchas iguais pelo chão todo (a lição
	 * a-mancha-grande-vira-pele-de-onca): os RISCOS, o ruído alongado no rumo (ESCALA_DO_RISCO ao longo e de lado; cada um com o fio dele), e
	 * nada redondo. A beira de BEIRA_DA_FAIXA blocos sem cavar; as VALETAS (o risco acima de VALETA) cavam 1 (os pedaços arrastados); no
	 * impacto, os RISCOS DAS ASAS (a até RISCO_DA_ASA de LUGAR_DO_RISCO da meia envergadura de cada lado) cavam 1; a TERRA JOGADA ao lado do
	 * sulco (a até TERRA_DO_SULCO da beira dele, em TERRA_JOGADA das colunas); no lote arrasado, o ENTULHO do prédio com os riscos de
	 * CONCRETO RACHADO (acima de CONCRETO_DA_FAIXA); na rua, o asfalto rachado e a calçada esmagada com o ENTULHO derramado nos riscos acima
	 * de ENTULHO_NA_RUA e a LAJE SOLTA de asfalto rachado nos riscos acima de LAJE_DA_FAIXA da pista (o asfalto arrancado em placas).
	 */
	static final double BEIRA_DA_FAIXA = 1.5;
	static final double[] ESCALA_DO_RISCO = {7, 1.8};
	static final double VALETA = 0.72;
	static final double RISCO_DA_ASA = 1.2;
	static final double LUGAR_DO_RISCO = 0.6;
	static final double TERRA_DO_SULCO = 3;
	/** Além da terra jogada do lado do sulco, mais isto sem valeta de cada lado (o chão plano das seções do avião). */
	static final double CHAO_DO_AVIAO = 4;
	static final double TERRA_JOGADA = 0.6;
	static final double CONCRETO_DA_FAIXA = 0.66;
	static final double ENTULHO_NA_RUA = 0.68;
	static final double LAJE_DA_FAIXA = 0.6;
	/**
	 * Os MONTES DO LEQUE (o entulho dos prédios arrasados e do avião, espalhado): um a cada AREA_POR_MONTE blocos² do leque, de
	 * MONTES_DO_LEQUE[0] a [1]; o raio e a altura de cada um, do menor ao maior (o maior no jato largo).
	 */
	static final double AREA_POR_MONTE = 160;
	static final int[] MONTES_DO_LEQUE = {10, 70};
	static final double[] RAIO_DO_LEQUE = {1.6, 3.6};
	static final double[] ALTURA_DO_LEQUE = {1.2, 3.0};
	/**
	 * As CHAMAS espalhadas (o combustível que vazou pelo caminho; só na queda com fogo): de CHAMAS[0] a [1] de T a S, cada uma de
	 * RAIO_DA_CHAMA × o raio do fogo, a até LADO_DA_CHAMA × a meia envergadura de lado; e as dos TANQUES DAS ASAS no impacto (uma de cada asa
	 * que chegou a T), de CHAMA_DA_ASA × o raio do fogo. A beira de cada uma pelo ruído (de 0,7 a 1,25 do raio). ⛑ 15/10/2026, a revisão da
	 * passada visual: com 0,45 a 0,85 (e 0,45 a 0,8 nas asas), as chamas do jato largo se juntavam num lençol preto uniforme (na prévia de
	 * cima da avenida, 6.856 colunas queimadas, quase metade do núcleo); menores, ficam manchas separadas.
	 */
	static final int[] CHAMAS = {5, 9};
	static final double[] RAIO_DA_CHAMA = {0.3, 0.55};
	static final double LADO_DA_CHAMA = 0.8;
	static final double[] CHAMA_DA_ASA = {0.3, 0.5};
	static final double ESCALA_DA_CHAMA = 7;
	/**
	 * A ASA ARRANCA PEDAÇOS DE ANDAR (não a fenda fina): em volta do plano da asa, a meia altura do rasgo vai de RASGO_NA_RAIZ (um andar)
	 * na raiz a RASGO_NA_PONTA na ponta, mais o dente de ± 1 de cada coluna; a casca (o concreto cai, o aço fica: o Balanco derruba o que
	 * ficou pendurado).
	 */
	static final double RASGO_NA_RAIZ = Predio.ALTURA_DO_ANDAR;
	static final double RASGO_NA_PONTA = 0.4 * Predio.ALTURA_DO_ANDAR;
	/** O DEGRADÊ FORTE: o tocado × 0,2 a 0,45, o vizinho × 0,3 a 0,55, até BAIRRO_DO_DEGRADE × o raio do bairro (a segunda passada, 15/10/2026). */
	static final double[] TOCADO_FORTE = {0.2, 0.45};
	static final double[] VIZINHO_FORTE = {0.3, 0.55};
	static final double BAIRRO_DO_DEGRADE = 2.0;
	/** O MERGULHO: o disco do arrasado irregular (± ONDA_DO_DISCO do raio pelo ângulo) e o leque à frente, de LEQUE_DO_MERGULHO × o raio dele. */
	static final double ONDA_DO_DISCO = 0.18;
	static final double[] LEQUE_DO_MERGULHO = {0.9, 1.8};
	/**
	 * A CAMA DA CAUDA DE PÉ (a catástrofe, 11/10/2026; Regra.CAMA_DA_CAUDA; ⚑ proposta do agente: a cauda de pé, o pedaço mais alto do avião,
	 * o que se vê de longe, quase nunca achava o chão plano dos 3 apoios: 8 de 52 nos rasantes do mundo 11, com a faixa larga sem a cama):
	 * nos rasantes com a cauda de pé, um retângulo do chão da faixa larga RASPADO PLANO (o topo de todas as colunas no nível da cama, a
	 * mediana das bases dela, o degrau de até 2), do grupo da cauda da variante mais FOLGA_DA_CAMA de cada lado, ao lado do sulco e dos
	 * riscos dos motores, na fração CAMA_NO_DESLIZE do deslize (atrás da fuselagem: a cauda solta fica para trás), do lado que cabe
	 * (CAMA_QUE_SERVE das colunas no chão da queda: a rua e a zona do arrasado). Sem laje solta, sem valeta e sem monte nela. O mod Carros
	 * tenta a cauda de pé nela primeiro.
	 */
	static final double FOLGA_DA_CAMA = 1.5;
	static final double[] CAMA_NO_DESLIZE = {0.68, 0.6, 0.76};
	static final double CAMA_QUE_SERVE = 0.9;

	// ===================================================================================================== os tipos
	/** O jeito de cair (D 2.1). */
	public enum Jeito { AVENIDA, GRADE, MERGULHO }

	/** O lugar do destroço principal planejado D (C 4.2). */
	public enum Lugar { AVENIDA_COM_AVENIDA, AVENIDA_COM_RUA, PARQUE_OU_ESTACIONAMENTO }

	/** As classes de prédio (D 4.1; a crítica, 5: a PARADA). A letra é a do estudo. */
	public enum Classe {
		SOPRO("A"), ALTO_CORTADO("B"), RASGO("C"), ARRASADO("D"), SO_A_ASA("E"), PARADA("P");

		public final String letra;

		Classe(String letra) {
			this.letra = letra;
		}

		/** O prédio tem golpe (o alto do sorteio dele fica desligado: a crítica, 17)? */
		public boolean golpe() {
			return this != SOPRO;
		}
	}

	/** Onde o avião parou. */
	public enum Parada { NO_DESTROCO, NO_PREDIO, NA_RUA }

	/** A zona de uma coluna (o mobiliário forçado, D 5.4 com a coluna do núcleo do plano). */
	public enum Zona { NUCLEO, MONTE, VOO_BAIXO, ASA_BAIXA, FOGO, FORA }

	/** O objeto do mobiliário (o poste de luz, o semáforo, a placa, o abrigo do ponto, a árvore do canteiro). */
	public enum Objeto { POSTE, SEMAFORO, PLACA, ABRIGO, ARVORE }

	/** O estado forçado de um objeto (a parte c traduz para os estados de hoje: nenhum bloco novo). */
	public enum EstadoForcado { NAO_NASCE, SUMIDO, CAIDO, TOCO, ESTRUTURA, DESTRUIDO }

	/** O estado forçado e se é "no mínimo" (o fogo: o objeto fica assim ou pior). */
	public record Forcado(EstadoForcado estado, boolean noMinimo) {
	}

	/** O papel de um destroço do ar (a crítica, 7: as peças do ar só por um acontecimento). */
	public enum Papel { ASA_DE_FORA, ASA_INTEIRA, MOTOR }

	/** A pose da cauda (D 7.1 e 7.2). */
	public enum PoseDaCauda { DE_PE, DEITADA, PRESA }

	/** De onde vem um monte (D 5.2; o LEQUE, os montes espalhados no leque de destroços: a catástrofe, 11/10/2026). */
	public enum Origem { ALTO, ARRASADO, RASGO, LEQUE }

	/**
	 * As regras do longe de quê (a tabela 3.3 do plano com a crítica, 3 e 4) e as do caminho. Cada uma pode ser desligada SÓ PARA A PROVA de
	 * um teste (a regra desligada deixa passar o que ela proíbe): nunca no jogo. Desde a revisão da parte a (10/10/2026):
	 * DESLIZE_NA_AVENIDA (a crítica, 6: o deslize no eixo da avenida, a linha dobrando em T; desligada, o deslize segue o rumo torto do
	 * voo), TETO_DO_CHAO_CRU (o chão cru pelo teto de cada célula de 4 debaixo do eixo e da ponta da asa de baixo, célula a célula;
	 * desligada, a medida de antes: um canto só, a cada PASSO_DO_CHAO_CRU) e LOTE_ABERTO (o parque e o estacionamento onde a fuselagem
	 * passa no chão ficam arrasados, e o avião parado num deles não é a parada no prédio). Desde a segunda revisão (10/10/2026):
	 * MOTOR_NO_PREDIO (o miolo do motor somado por prédio e por lado através dos grupos de τ; desligada, a conta de antes: só dentro de
	 * cada grupo de mesmo τ, e o motor nunca saía num prédio), ASA_SEPARA (o só a asa sem armação é o arrasado da asa, a crítica, 1;
	 * desligada, fica só a asa) e PEGADA_DO_POSTE (o poste não nasce se o pé, o braço ou o caído encosta no núcleo ou num monte, o plano,
	 * 3.7; desligada, só o pé). Desde a parte c (10/10/2026): FUNDO_SOBRE_O_METRO (sobre a linha rasa do metrô, nenhuma marca cava mais que
	 * 1: o sulco, a bacia em T e os riscos; desligada, o fundo de cada marca, e a bacia de 2 abre o teto do túnel raso), PISO_DO_LOTE (a
	 * base do núcleo dentro de um lote é o piso dele; desligada, o chão da planta, e a beira do núcleo sai num degrau no chão do lote),
	 * ASFALTO_DA_RUA (a base na rua é o asfalto que a Estrada põe, o greide da rua; desligada, o chão da planta menos 1, que erra de 1 em 5%
	 * das colunas) e PONTAS_DO_SULCO (a beira fecha as pontas do sulco; desligada, só os lados, e o fundo encosta no chão de fora). Desde a
	 * integração (10/10/2026): SILHUETA_LEGIVEL (a silhueta no rasgo elegível de maior nota: de frente, ANGULO_DA_SILHUETA, e com a deriva
	 * debaixo do telhado, FOLGA_DA_DERIVA; desligada, o primeiro rasgo elegível, de raspão ou com a deriva do jato largo por cima do
	 * telhado) e FOGO_ATRAS_DO_NARIZ
	 * (o centro do fogo nunca mais perto de S que a ponta do nariz até o tonel da asa da variante; desligada, o sorteio de 0,8 a 0,95 de T a
	 * S, e o tonel do mod Carros, com o nariz até S, não chega ao centro) e LEITO_DA_CAUDA (a cauda presa só no alto cortado em que o eixo
	 * do voo atravessa o lote num trecho que a cabe, o leito; desligada, o último alto cortado de 3 a 8 andares, mesmo com o eixo ao lado, e
	 * sem leito nenhum: a Cauda sai com o meio NaN) e LAJE_SOLTA (a laje de asfalto rachado solta na beira do núcleo, LAJE_NA_BEIRA, só na
	 * pista sem a marca queimada; desligada, nenhuma). As duas últimas têm a prova no QuedaNaMetropoleTest.oLeitoEALajeDoPlano (o mod
	 * Carros prova o chão dele com a regra própria, a QuedasNaMetropole.Regra.LAJE_NA_BEIRA, que só desliga a conta da laje no
	 * ChaoDaMetropole). Desde a revisão da integração (11/10/2026): LAJE_NA_PISTA (a laje solta só onde o topo é o asfalto rachado: a pista,
	 * sem a marca queimada; desligada, a regra de antes, toda beira da rua, e a laje fica na calçada esmagada e no concreto queimado: a
	 * prova do ObrasDaQuedaTest.oTopoEUmSo). Desde a CATÁSTROFE (11/10/2026, a primeira rodada no jogo: a queda lia como uma estrada de terra
	 * estreita e reta, e não como "muito destruída"; ⚑ proposta do agente): FAIXA_LARGA (a faixa da envergadura no chão: o impacto com a
	 * envergadura inteira em T, a asa que ficou arrastando no deslize e o leque de destroços que abre até além de S, com a beira em onda;
	 * os lotes debaixo dela arrasados, o chão dela misturado e os montes do leque; desligada, a faixa de antes: só a fuselagem e o sulco),
	 * FOGO_ESPALHADO (as chamas ao longo do deslize e as dos tanques das asas no impacto, além do fogo do tonel; desligada, só o círculo de
	 * antes), DEGRADE_FORTE (o degradê mais forte: TOCADO_FORTE, VIZINHO_FORTE e o alcance BAIRRO_DO_DEGRADE; desligada, o de antes) e
	 * ASA_ARRANCA (a asa arranca pedaços de andar, o rasgo de RASGO_NA_RAIZ a RASGO_NA_PONTA de meia altura; desligada, a fenda fina de antes).
	 */
	public enum Regra { BORDA, PRACA, VOO_SOBRE_A_PRACA, ESTACOES, RESERVAS, CRATERA_LONGE_DO_METRO, RODOVIAS, LINHA_ACIMA_DO_CHAO, CHAO_CRU,
		RASANTES, FILTRO_DAS_EXPLOSOES, DEGRADE, DESLIZE_NA_AVENIDA, TETO_DO_CHAO_CRU, LOTE_ABERTO, MOTOR_NO_PREDIO, ASA_SEPARA, PEGADA_DO_POSTE,
		FUNDO_SOBRE_O_METRO, PISO_DO_LOTE, ASFALTO_DA_RUA, PONTAS_DO_SULCO, SILHUETA_LEGIVEL, FOGO_ATRAS_DO_NARIZ, LEITO_DA_CAUDA, LAJE_SOLTA,
		LAJE_NA_PISTA, FAIXA_LARGA, FOGO_ESPALHADO, DEGRADE_FORTE, ASA_ARRANCA, CAMA_DA_CAUDA }

	/**
	 * As REGRAS do plano: a chave "todas" (o mundo de teste da variedade: lida do mundo pelo Rodovias, nunca um estático), a chance, as
	 * tentativas, se o jeito muda quando o sorteado não acha lugar, as regras desligadas (só as provas), o jeito fixo (só a prova da
	 * variedade) e a força gasta no voo (só a prova do "para no chão").
	 */
	public record Regras(boolean todas, double chance, int tentativas, boolean trocarJeito, Set<Regra> desligadas, Jeito jeitoFixo,
			boolean forcaNoVoo) {
		public static final Regras PADRAO = new Regras(false, CHANCE, TENTATIVAS, true, Set.of(), null, false);

		public Regras {
			desligadas = Set.copyOf(desligadas);
		}

		public boolean liga(Regra r) {
			return !this.desligadas.contains(r);
		}

		/** O mundo da chave: toda metrópole tem a queda. */
		public Regras comTodas(boolean todas) {
			return new Regras(todas, this.chance, this.tentativas, this.trocarJeito, this.desligadas, this.jeitoFixo, this.forcaNoVoo);
		}

		public Regras sem(Regra... regras) {
			EnumSet<Regra> d = this.desligadas.isEmpty() ? EnumSet.noneOf(Regra.class) : EnumSet.copyOf(this.desligadas);
			Collections.addAll(d, regras);
			return new Regras(this.todas, this.chance, this.tentativas, this.trocarJeito, d, this.jeitoFixo, this.forcaNoVoo);
		}

		public Regras comTentativas(int tentativas, boolean trocarJeito) {
			return new Regras(this.todas, this.chance, tentativas, trocarJeito, this.desligadas, this.jeitoFixo, this.forcaNoVoo);
		}

		public Regras comJeito(Jeito jeito) {
			return new Regras(this.todas, this.chance, this.tentativas, this.trocarJeito, this.desligadas, jeito, this.forcaNoVoo);
		}

		public Regras comChance(double chance) {
			return new Regras(this.todas, chance, this.tentativas, this.trocarJeito, this.desligadas, this.jeitoFixo, this.forcaNoVoo);
		}

		public Regras comForcaNoVoo() {
			return new Regras(this.todas, this.chance, this.tentativas, this.trocarJeito, this.desligadas, this.jeitoFixo, true);
		}
	}

	/**
	 * Um MONTE de entulho fora do lote (D 5.2): o segmento atravessado ao rumo de (ax, az) a (bx, bz), o raio e a altura, a fórmula do
	 * Arquiteto.Desabamento.monte (pelo StrictMath), a origem e a semente do prédio. A altura que vale numa coluna é a do Plano.monte (a
	 * máscara: nunca num lote intocado, na praça, nas reservas do metrô, além do raio − 24 nem no núcleo).
	 */
	public record Monte(double ax, double az, double bx, double bz, double raio, double altura, Origem origem, long predio, long semente) {
		/** A altura do monte em (x, z), no mundo (o meio da coluna): mais alto perto do segmento, irregular; 0 longe dele. */
		public double altura(double x, double z) {
			double vx = this.bx - this.ax;
			double vz = this.bz - this.az;
			double tamanho = vx * vx + vz * vz;
			double u = tamanho == 0 ? 0 : Math.max(0, Math.min(1, ((x - this.ax) * vx + (z - this.az) * vz) / tamanho));
			double dx = x - (this.ax + vx * u);
			double dz = z - (this.az + vz * u);
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d >= this.raio) {
				return 0;
			}
			long h = Povoados.mistura(this.semente ^ (long) Math.floor(x) * 0x632BE59BD9B4E019L ^ (long) Math.floor(z) * 0x9E3779B97F4A7C15L);
			return this.altura * StrictMath.pow(1 - d / this.raio, 1.3) * (0.7 + 0.6 * ((h >>> 11) * 0x1.0p-53));
		}

		/** A caixa {x0, z0, x1, z1} (colunas) que o monte pode tocar. */
		public int[] caixa() {
			return new int[] {(int) Math.floor(Math.min(this.ax, this.bx) - this.raio), (int) Math.floor(Math.min(this.az, this.bz) - this.raio),
					(int) Math.floor(Math.max(this.ax, this.bx) + this.raio), (int) Math.floor(Math.max(this.az, this.bz) + this.raio)};
		}
	}

	/**
	 * Um DESTROÇO DO AR (a crítica, 7): a asa de fora (onde quebrou pela resistência), a asa inteira (quebrou na raiz em T) ou o motor (num
	 * prédio, ou no chão depois de T). O lado, o τ (o nariz na linha quando aconteceu), o ponto (x, y, z) do meio da peça quando soltou e o
	 * prédio onde aconteceu (a semente; 0 no chão) e onde a peça cai (caiX, caiZ: a coluna livre mais perto, fora dos lotes, da praça, das
	 * reservas do metrô e do raio − 24, a até QUEDA_DA_PECA; NaN se não há: a peça fica no prédio, a parte d decide). As peças do chão (a
	 * fuselagem, a cauda que fica, o trem, o tonel, o nariz) são da parte d, na escala de T a S.
	 */
	public record Destroco(Papel papel, int lado, double tau, double x, double y, double z, long predio, double caiX, double caiZ) {
	}

	/** Até onde a peça do ar procura a coluna livre onde cai (blocos, a partir de onde soltou). */
	static final int QUEDA_DA_PECA = 14;

	/**
	 * A cauda: a pose e, presa, o prédio (a semente; 0 nas outras) e o LEITO dela (a integração, 10/10/2026): o retângulo do lote, no meio do
	 * trecho em que o eixo do voo o atravessa, ao longo do rumo do voo (rumoX, rumoZ), de meia comprida e meia larga, onde o corte do prédio
	 * desce até a laje do andar de baixo (a parte b, Arquiteto) e a cauda se deita pelos 3 apoios (a parte d); o meio NaN sem o leito.
	 */
	public record Cauda(PoseDaCauda pose, long predio, double x, double z, double rumoX, double rumoZ, double meiaComprida, double meiaLarga) {
		static Cauda sem(PoseDaCauda pose) {
			return new Cauda(pose, 0, Double.NaN, Double.NaN, 0, 0, 0, 0);
		}

		/** A coluna (x, z) fica no leito (o chão plano onde a cauda se deita)? */
		public boolean noLeito(int x, int z) {
			return this.foraDoLeito(x, z) <= 0;
		}

		/**
		 * Quanto a coluna (x, z) fica fora do retângulo do leito, em blocos (o maior entre o de ao longo do rumo e o de través): 0 ou menos,
		 * dentro; de 0 a BEIRA_DO_LEITO, a BEIRA irregular em volta dele que a parte b quebra (Arquiteto; a revisão da integração,
		 * 11/10/2026); +infinito sem o leito.
		 */
		public double foraDoLeito(int x, int z) {
			if (Double.isNaN(this.x)) {
				return Double.POSITIVE_INFINITY;
			}
			double dx = x + 0.5 - this.x;
			double dz = z + 0.5 - this.z;
			return Math.max(Math.abs(dx * this.rumoX + dz * this.rumoZ) - this.meiaComprida, Math.abs(-dx * this.rumoZ + dz * this.rumoX) - this.meiaLarga);
		}
	}

	/**
	 * A folga do leito da cauda presa em volta do grupo dela (a cauda, a deriva e os profundores da variante: FaixaDoAviao.Variante), em
	 * blocos, ao longo e de lado (⚑ proposta do agente: o giro de até 12° da cauda e os passos do mod Carros no leito; ⛑ 10/10/2026, a sonda
	 * da integração: com o leito da largura da fuselagem, o profundor e a empenagem em T do turbo-hélice batiam no aço para fora do corte
	 * em volta, e a cauda não encostava).
	 */
	static final double FOLGA_DO_LEITO = 2;
	/**
	 * A BEIRA do leito (⛑ a revisão da integração, 11/10/2026: o leito saía cortado à faca, um retângulo girado de chão plano e paredes retas
	 * de 1 a 4 andares, sem o aço para fora: a sonda achou o vizinho de fora 1 andar ou mais acima em 77 a 97% das colunas da beira): de 0
	 * a BEIRA_DO_LEITO blocos fora do retângulo, a beira que a parte b quebra em degraus que sobem para fora, com a rampa de entulho e o aço
	 * para fora (⚑ proposta do agente; ⛑ a revisão da revisão, 11/10/2026: de 3 para 6, a margem plana de 1, Arquiteto.MARGEM_DO_LEITO, e o
	 * alcance da subida de 3 a 4 andares em degraus de menos de um andar, Arquiteto.SUBIDA_DA_BEIRA). O retângulo fica inteiro plano: com o
	 * fundo menor que ele (o grupo da cauda com 1 de folga), a cena não achou a presa em nenhuma das 3 quedas dos mundos 11, 22 e 33 (o
	 * centro de massa do grupo não é o meio do retângulo).
	 */
	public static final double BEIRA_DO_LEITO = 6;

	/** O fogo: se tem, o centro (o tonel da asa, no chão), o raio e o raio do bairro queimado. */
	public record Fogo(boolean tem, double x, double z, double raio, double bairro) {
	}

	/**
	 * A MARCA de uma coluna do núcleo (D 5.1): quanto o topo fica acima (+) ou abaixo (−) da base (o asfalto na rua, o chão da planta fora
	 * dela), se a base é a rua, se o topo é a terra revirada (o sulco, a bacia, a cratera, a beira com a terra jogada), se é a beira do núcleo
	 * (a laje rachada só aqui), se está queimado (o raio do fogo ou o rastro do combustível) e se é do CHÃO DA FAIXA LARGA (o impacto, a asa
	 * no deslize, o leque; a catástrofe, 11/10/2026: as valetas, a terra jogada, o chão rachado, a laje solta nas manchas da pista).
	 */
	public record Marca(int delta, boolean rua, boolean revirada, boolean beira, boolean queimado, boolean leque) {
	}

	/**
	 * O CORTE de um prédio tocado (a ficha da queda para o Arquiteto da parte b): a classe, se o desenho tem armação, o primeiro τ, o pedaço
	 * da linha que passa pelo lote (sMin, sMax), a caixa dos blocos golpeados {x0, y0, z0, x1, y1, z1} (mundo), quantos blocos de miolo e
	 * de casca, o fundo da faixa (o y do mundo mais baixo dos golpes) e a altura do corte acima do piso, a entrada e a saída da linha no
	 * lote ({x, z}), a meia largura do arrasado (a faixa da fuselagem mais 3 a 6), o estado da silhueta no prédio, se a silhueta fica (o
	 * dono: ~20% das quedas), se o alto do prédio sai inteiro acima do fundo da faixa (o alto cortado e a regra do fundo) e se é o ARRASADO
	 * DA ASA ('separado': a crítica, 1, "o E sem armação é um arrasado": na casa, na lojinha, na igreja e no muro, sem aço, a fenda da asa
	 * separa o prédio e ele cai; o Plano.em tira tudo do lote do fundo da fenda para cima, e o entulho vai para o monte do arrasado) e se é
	 * ARRASADO PELA FAIXA LARGA ('pelaFaixa': a catástrofe, 11/10/2026: o lote debaixo do impacto, da asa que arrasta no deslize ou, baixo,
	 * no miolo do leque; no mergulho, o disco irregular e o miolo do leque à frente): a zona do arrasado dele é também a da faixa
	 * (Plano.foraDoArrasado), e a fenda que abre para cima da parte b sobe a partir da beira dela.
	 */
	public record Corte(Predio predio, Classe classe, boolean armacao, double tau, double sMin, double sMax, int[] caixa, int miolo, int casca,
			int fundo, double alturaDoCorte, double[] entrada, double[] saida, double meiaDoArrasado, Estado estado, boolean silhueta,
			boolean ateOAlto, boolean separado, boolean pelaFaixa) {
		/** O alto do sorteio do prédio fica desligado (a crítica, 17: só nos prédios com golpe, nunca no sopro nem no bairro). */
		public boolean altoDesligado() {
			return this.classe.golpe();
		}
	}

	/** O que a queda tem perto de um chunk (o índice: o passo de cada chunk custa o das colunas dele). */
	public record NoChunk(long chave, byte[] zonas, List<Corte> cortes, List<Monte> montes, boolean nucleo) {
		/** A zona da coluna (x, z) do chunk. */
		public Zona zona(int x, int z) {
			return Zona.values()[this.zonas[(z & 15) * 16 + (x & 15)]];
		}
	}

	/** Um lugar recusado: a tentativa, o jeito e o motivo. */
	public record Recusa(int tentativa, Jeito jeito, String motivo) {
	}

	private QuedaNaMetropole() {
	}

	// ======================================================================================================== quem tem
	/** A semente da queda da metrópole (com o sal próprio: nunca a semente crua). */
	public static long semente(Povoado m) {
		return Povoados.mistura(m.semente() ^ SAL_QUEDA_NA_METROPOLE);
	}

	/**
	 * O dado "tem queda" da metrópole (de 0 a 1), no canal C_TEM: só a ficha dela (a mesma conta do HashDeAntes dos testes, escolhida
	 * antes da queda: o dado(semente, C_TEM, 0)).
	 */
	public static double dado(Povoados povoados, Povoado m) {
		return povoados.dado(semente(m), C_TEM, 0);
	}

	/** A metrópole tem a queda? O dado contra a chance, ou a chave "todas" do mundo de teste. */
	public static boolean tem(Povoados povoados, Povoado m, Regras regras) {
		return m.tipo() == Povoados.Tipo.METROPOLE && (regras.todas() || dado(povoados, m) < regras.chance());
	}

	// ================================================================================================== a conta toda
	/**
	 * O plano da queda da metrópole (o passo 6 da PlantaDaMetropole.de, só quando ela tem a queda): o caminho, o degradê (a planta troca as
	 * fichas aqui, antes de ler os desenhos), a varredura, as classes, o chão, os montes, as zonas, o índice e o filtro das explosões (a
	 * planta tira as que encostam). 'rodovias' são as que chegam (com o acesso do aeroporto); 'sitio', o aeroporto da cidade (ou null).
	 */
	static Plano planejar(PlantaDaMetropole planta, Povoados povoados, Greide greide, List<Trecho> rodovias, Sitio sitio, Regras regras) {
		long t0 = System.nanoTime();
		Cidade c = new Cidade(planta, povoados, greide, rodovias, sitio, regras);
		Sorteio s = Sorteio.de(c);
		List<Recusa> recusas = new ArrayList<>();
		List<Predio> originais = new ArrayList<>(planta.predios());
		Caminho caminho = null;
		Varredura v = null;
		Map<Long, Predio> novos = Map.of();
		Map<Long, double[]> trocados = new LinkedHashMap<>();
		long nanosDaVarredura = 0;
		double msDoCaminho;
		Jeito[] ordem = ordemDosJeitos(s.jeito);
		int jeitosTentados = 0;
		for (Jeito j : ordem) {
			if (j != s.jeito && !regras.trocarJeito()) {
				break;
			}
			jeitosTentados++;
			for (int t = 0; t < regras.tentativas() && caminho == null; t++) {
				int indice = j.ordinal() * 1000 + t;
				Object r = Caminho.tentar(c, s, j, indice);
				if (!(r instanceof Caminho ok)) {
					recusas.add(new Recusa(t, j, (String) r));
					continue;
				}
				long tv = System.nanoTime();
				// o degradê (o dono e a crítica, 10): as fichas novas antes de os desenhos crus serem lidos; a planta só as troca quando o
				// lugar fica (abaixo)
				Map<Long, double[]> estes = new LinkedHashMap<>();
				Map<Long, Predio> fichas = regras.liga(Regra.DEGRADE) ? degrade(c, s, ok, estes) : Map.of();
				if (!fichas.isEmpty()) {
					List<Predio> lista = new ArrayList<>(originais.size());
					for (Predio p : originais) {
						lista.add(fichas.getOrDefault(p.semente(), p));
					}
					c.atualizarPredios(lista);
				}
				Varredura w = Varredura.fazer(c, s, ok);
				nanosDaVarredura += System.nanoTime() - tv;
				// os rasantes: 2 prédios ou mais golpeados acima do térreo antes de T, no desenho (as caixas acharam; o desenho confere: o
				// recuo das torres e o corpo dentro do lote podem deixar a linha passar sem tocar)
				if (ok.jeito != Jeito.MERGULHO && regras.liga(Regra.RASANTES) && w.acimaDoTerreo(ok) < PREDIOS_ANTES_DO_TOQUE) {
					recusas.add(new Recusa(t, j, "rasante_sem_predios_no_desenho"));
					c.atualizarPredios(originais);
					continue;
				}
				caminho = ok;
				v = w;
				novos = fichas;
				trocados = estes;
			}
			if (caminho != null) {
				break;
			}
		}
		// o caminho: as tentativas nas caixas (sem as varreduras)
		msDoCaminho = (System.nanoTime() - t0 - nanosDaVarredura) / 1e6;
		if (caminho == null) {
			return Plano.semLugar(c, s, recusas, msDoCaminho);
		}
		// a planta troca as fichas do degradê antes de sair: todos os leitores seguem juntos (a crítica, 10)
		planta.trocarPredios(novos);
		Plano plano = new Plano(c, s, caminho, v, recusas, jeitosTentados, trocados, msDoCaminho);
		// as explosões da cidade que encostam na faixa varrida ou no núcleo saem (D 9), só nesta cidade
		if (regras.liga(Regra.FILTRO_DAS_EXPLOSOES)) {
			List<Explosao> tiradas = new ArrayList<>();
			for (Explosao e : planta.explosoes()) {
				if (plano.encosta(e)) {
					tiradas.add(e);
				}
			}
			planta.tirarExplosoes(tiradas);
			plano.explosoesTiradas.addAll(tiradas);
		}
		plano.msDoPlano = (System.nanoTime() - t0) / 1e6;
		return plano;
	}

	/** O jeito sorteado primeiro; depois os outros, na ordem do enum. */
	static Jeito[] ordemDosJeitos(Jeito primeiro) {
		Jeito[] o = new Jeito[3];
		o[0] = primeiro;
		int k = 1;
		for (Jeito j : Jeito.values()) {
			if (j != primeiro) {
				o[k++] = j;
			}
		}
		return o;
	}

	// ================================================================================================ a cidade (a entrada)
	/** O que o plano lê da planta pronta, uma vez: os prédios num índice, as ruas, o metrô, as rodovias de pé, o aeroporto. */
	static final class Cidade {
		final PlantaDaMetropole planta;
		final Povoados povoados;
		final Greide greide;
		final Regras regras;
		final Povoado m;
		final int cx;
		final int cz;
		final int raio;
		final long semente;
		final Sitio sitio;
		/** O índice dos prédios por quadrado de GRADE (a lista de cada quadrado em ordem de semente). */
		static final int GRADE = 32;
		Map<Long, List<Predio>> grade = new HashMap<>();
		Map<Long, Predio> porSemente = new HashMap<>();
		List<Predio> predios = new ArrayList<>();
		/** As ruas como retângulos de colunas {x0, z0, x1, z1} (a calçada inclusive) e se é avenida. */
		final List<int[]> ruas = new ArrayList<>();
		/** As estações (a caixa e o túnel, de lado ±TUNEL), as reservas e os afundamentos, as linhas (o túnel e se é rasa). */
		final List<int[]> estacoes = new ArrayList<>();
		final List<int[]> reservas = new ArrayList<>();
		final List<int[]> tuneis = new ArrayList<>();
		/** Os pontos do pedaço de pé das rodovias que chegam (com o acesso do aeroporto), dentro do círculo: {x, z, meia largura}. */
		final List<double[]> rodovias = new ArrayList<>();
		/** O chão no centro (a praça, o monumento) e o rumo do centro para o aeroporto (rad; NaN sem aeroporto). */
		final double chaoDoCentro;
		final double rumoDoAeroporto;
		long medidasDoChaoCru;
		/** O chão cru dos cantos das células do gerador já medidos (cada canto uma vez por cidade; só a busca, nunca a ordem, sai daqui). */
		final Map<Long, Integer> cantosDoChaoCru = new HashMap<>();
		/** Os lugares candidatos a D de cada jeito ({a lista dos pontos, a dos tipos}), achados uma vez. */
		final Map<Jeito, Object[]> lugares = new java.util.EnumMap<>(Jeito.class);

		Cidade(PlantaDaMetropole planta, Povoados povoados, Greide greide, List<Trecho> rodovias, Sitio sitio, Regras regras) {
			this.planta = planta;
			this.povoados = povoados;
			this.greide = greide;
			this.regras = regras;
			this.m = planta.metropole();
			this.cx = this.m.x();
			this.cz = this.m.z();
			this.raio = this.m.raio();
			this.semente = semente(this.m);
			this.sitio = sitio;
			this.atualizarPredios(planta.predios());
			for (Trecho t : planta.ruas()) {
				int meia = t.via() == Via.AVENIDA ? PlantaDaMetropole.MEIA_AVENIDA : PlantaDaMetropole.MEIA_RUA;
				this.ruas.add(new int[] {Math.min(t.a().x(), t.b().x()) - meia, Math.min(t.a().z(), t.b().z()) - meia,
						Math.max(t.a().x(), t.b().x()) + meia, Math.max(t.a().z(), t.b().z()) + meia, t.via() == Via.AVENIDA ? 1 : 0});
			}
			PlantaDoMetro metro = planta.metro();
			if (metro != null) {
				for (PlantaDoMetro.Estacao e : metro.estacoes()) {
					PlantaDoMetro.Linha l = metro.linhas().get(e.linha());
					this.estacoes.add(retangulo(l.x(e.s() - PlantaDoMetro.MEIA_CAIXA, -TUNEL), l.z(e.s() - PlantaDoMetro.MEIA_CAIXA, -TUNEL),
							l.x(e.s() + PlantaDoMetro.MEIA_CAIXA, TUNEL), l.z(e.s() + PlantaDoMetro.MEIA_CAIXA, TUNEL)));
				}
				for (PlantaDoMetro.Linha l : metro.linhas()) {
					int[] r = retangulo(l.x(l.de(), -TUNEL), l.z(l.de(), -TUNEL), l.x(l.ate(), TUNEL), l.z(l.ate(), TUNEL));
					this.tuneis.add(new int[] {r[0], r[1], r[2], r[3], l.classe() == PlantaDoMetro.Classe.RASA ? 1 : 0});
				}
				for (int[] a : metro.afundamentos()) {
					this.reservas.add(new int[] {a[0], a[1], a[2], a[3]});
				}
			}
			for (int[] r : planta.reservas()) {
				this.reservas.add(r.clone());
			}
			for (Trecho t : rodovias) {
				double[] dePe = planta.rodoviaConstruida(t);
				if (dePe == null) {
					continue;
				}
				double meia = t.via().borda + 2;
				for (int i = 0; i < t.xs().length; i++) {
					if (t.s()[i] < dePe[0] - 4 || t.s()[i] > dePe[1] + 4) {
						continue;
					}
					double dx = t.xs()[i] - this.cx;
					double dz = t.zs()[i] - this.cz;
					if (Math.sqrt(dx * dx + dz * dz) <= this.raio + 8) {
						this.rodovias.add(new double[] {t.xs()[i], t.zs()[i], meia});
					}
				}
			}
			this.chaoDoCentro = planta.chaoDaPlanta(this.cx, this.cz);
			if (sitio != null) {
				int[] cerca = sitio.cerca();
				this.rumoDoAeroporto = StrictMath.atan2((cerca[1] + cerca[3]) / 2.0 - this.cz, (cerca[0] + cerca[2]) / 2.0 - this.cx);
			} else {
				this.rumoDoAeroporto = Double.NaN;
			}
		}

		/** O índice dos prédios (sem o centro da rotatória), refeito depois do degradê (as fichas novas). */
		void atualizarPredios(List<Predio> lista) {
			this.grade = new HashMap<>();
			this.porSemente = new HashMap<>();
			this.predios = new ArrayList<>();
			for (Predio p : lista) {
				if (p.tipo() == Predio.Tipo.ROTATORIA) {
					continue;
				}
				this.predios.add(p);
				this.porSemente.put(p.semente(), p);
				for (int gx = Math.floorDiv(p.x0(), GRADE); gx <= Math.floorDiv(p.x1(), GRADE); gx++) {
					for (int gz = Math.floorDiv(p.z0(), GRADE); gz <= Math.floorDiv(p.z1(), GRADE); gz++) {
						this.grade.computeIfAbsent(chave(gx, gz), k -> new ArrayList<>()).add(p);
					}
				}
			}
		}

		double dado(long k, long canal) {
			return this.povoados.dado(this.semente, k, canal);
		}

		/** O chão cru do mundo num canto (x, z) das células do gerador (os múltiplos de CELULA), medido uma vez. */
		int cantoDoChaoCru(int x, int z) {
			Integer y = this.cantosDoChaoCru.get(chave(x, z));
			if (y == null) {
				y = this.greide.chaoEm(x, z);
				this.medidasDoChaoCru++;
				this.cantosDoChaoCru.put(chave(x, z), y);
			}
			return y;
		}

		/**
		 * O TETO do chão cru na célula (ci, cj) do gerador: o maior dos 4 cantos (a lição o-canto-da-celula-e-o-teto-da-coluna: o chão de
		 * toda coluna da célula fica abaixo dele).
		 */
		int tetoDaCelula(int ci, int cj) {
			int x = ci * CELULA;
			int z = cj * CELULA;
			return Math.max(Math.max(this.cantoDoChaoCru(x, z), this.cantoDoChaoCru(x + CELULA, z)),
					Math.max(this.cantoDoChaoCru(x, z + CELULA), this.cantoDoChaoCru(x + CELULA, z + CELULA)));
		}

		/** O chão da planta em (x, z) (o topo do chão aplainado: a superfície do asfalto da rua). */
		int chao(double x, double z) {
			return this.planta.chaoDaPlanta((int) Math.floor(x), (int) Math.floor(z));
		}

		/** O prédio cujo lote tem a coluna (x, z), ou null. */
		Predio loteEm(int x, int z) {
			List<Predio> l = this.grade.get(chave(Math.floorDiv(x, GRADE), Math.floorDiv(z, GRADE)));
			if (l != null) {
				for (Predio p : l) {
					if (p.contem(x, z)) {
						return p;
					}
				}
			}
			return null;
		}

		/** Os prédios cujo lote encosta no retângulo (sem repetir; pela semente). */
		List<Predio> prediosEm(double x0, double z0, double x1, double z1) {
			Map<Long, Predio> achados = new TreeMap<>();
			for (int gx = (int) Math.floor(x0 / GRADE); gx <= (int) Math.floor(x1 / GRADE); gx++) {
				for (int gz = (int) Math.floor(z0 / GRADE); gz <= (int) Math.floor(z1 / GRADE); gz++) {
					List<Predio> l = this.grade.get(chave(gx, gz));
					if (l == null) {
						continue;
					}
					for (Predio p : l) {
						if (p.x1() + 1 >= x0 && p.x0() <= x1 && p.z1() + 1 >= z0 && p.z0() <= z1) {
							achados.put(p.semente(), p);
						}
					}
				}
			}
			return new ArrayList<>(achados.values());
		}

		/**
		 * O ASFALTO da rua em (x, z) como a Estrada o põe (o y do bloco da pista: o greide da rua que fica com a coluna, pela regra do Leito, a
		 * mesma da Estrada e do mobiliário), ou Integer.MIN_VALUE (a coluna não é da faixa de nenhuma rua). Desde a parte c (10/10/2026): o
		 * chão da planta menos 1 (o asfalto combinado das quatro linhas da grade, PM:471) fica de 1 abaixo a 1 acima do da Estrada em 5% das
		 * colunas da rua no núcleo, e a beira do núcleo saía num degrau.
		 */
		int asfalto(int x, int z) {
			Leito l = this.leito(x, z);
			if (l == null || l.faixa() == Leito.Faixa.FORA) {
				return Integer.MIN_VALUE;
			}
			return (int) Math.floor(this.greide.altura(l.rua(), l.estacao()));
		}

		/** O Leito da coluna entre as ruas da planta que podem chegar até ela (a regra da Estrada), ou null. */
		Leito leito(int x, int z) {
			List<Trecho> perto = new ArrayList<>(4);
			List<Trecho> todas = this.planta.ruas();
			int m = Estrada.TALUDE + 1;
			for (int i = 0; i < this.ruas.size(); i++) {
				int[] r = this.ruas.get(i);
				if (x >= r[0] - m && x <= r[2] + m && z >= r[1] - m && z <= r[3] + m) {
					perto.add(todas.get(i));
				}
			}
			return perto.isEmpty() ? null : Leito.em(perto, x, z);
		}

		/** A coluna é da PISTA de uma rua (a faixa do Leito, a mesma que a parte c lê para o asfalto rachado do núcleo)? */
		boolean pista(int x, int z) {
			Leito l = this.leito(x, z);
			return l != null && l.faixa() == Leito.Faixa.PISTA;
		}

		/** A coluna é de uma rua ou avenida da cidade (a pista, o canteiro, a calçada)? */
		boolean rua(int x, int z) {
			for (int[] r : this.ruas) {
				if (x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) {
					return true;
				}
			}
			return false;
		}

		/** A coluna fica no quadrado da praça (mais 4)? */
		boolean naPraca(double x, double z) {
			return Math.abs(x - this.cx - 0.5) <= PRACA + 0.5 && Math.abs(z - this.cz - 0.5) <= PRACA + 0.5;
		}

		/** A distância do centro. */
		double doCentro(double x, double z) {
			double dx = x - this.cx;
			double dz = z - this.cz;
			return Math.sqrt(dx * dx + dz * dz);
		}

		/** A coluna fica perto do pedaço de pé de uma rodovia que chega (a meia largura dela mais RODOVIA)? */
		boolean naRodovia(int x, int z) {
			for (double[] p : this.rodovias) {
				double dx = x + 0.5 - p[0];
				double dz = z + 0.5 - p[1];
				if (Math.sqrt(dx * dx + dz * dz) <= p[2] + RODOVIA) {
					return true;
				}
			}
			return false;
		}

		/** A coluna fica numa reserva do metrô (o acesso, o afundamento), alargada de RESERVA? */
		boolean emReserva(int x, int z) {
			for (int[] res : this.reservas) {
				if (x >= res[0] - RESERVA && x <= res[2] + RESERVA && z >= res[1] - RESERVA && z <= res[3] + RESERVA) {
					return true;
				}
			}
			return false;
		}

		/**
		 * Onde cai a peça do ar que soltou em (x, z): a coluna livre mais perto (fora dos lotes, da praça, das reservas e do raio − 24), em
		 * anéis de distância crescente, numa ordem fixa; {NaN, NaN} se nenhuma a até QUEDA_DA_PECA.
		 */
		double[] queda(double x, double z) {
			int bx = (int) Math.floor(x);
			int bz = (int) Math.floor(z);
			for (int r = 0; r <= QUEDA_DA_PECA; r++) {
				double melhor = Double.MAX_VALUE;
				int[] achou = null;
				for (int dx = -r; dx <= r; dx++) {
					for (int dz = -r; dz <= r; dz++) {
						if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
							continue;
						}
						int px = bx + dx;
						int pz = bz + dz;
						if (this.loteEm(px, pz) != null || this.regras.liga(Regra.PRACA) && this.naPraca(px + 0.5, pz + 0.5)
								|| this.regras.liga(Regra.RESERVAS) && this.emReserva(px, pz)
								|| this.regras.liga(Regra.BORDA) && this.doCentro(px + 0.5, pz + 0.5) > this.raio - BORDA
								|| this.regras.liga(Regra.RODOVIAS) && this.naRodovia(px, pz)) {
							continue;
						}
						double d = dx * dx + dz * dz;
						if (d < melhor) {
							melhor = d;
							achou = new int[] {px, pz};
						}
					}
				}
				if (achou != null) {
					return new double[] {achou[0] + 0.5, achou[1] + 0.5};
				}
			}
			return new double[] {Double.NaN, Double.NaN};
		}
	}

	static long chave(int a, int b) {
		return ((long) a << 32) ^ (b & 0xFFFFFFFFL);
	}

	/** O lote ABERTO (o parque e o estacionamento): sem corpo de prédio, o lugar aberto que D pode ser (C 4.2). */
	static boolean aberto(Predio p) {
		return p != null && (p.tipo() == Predio.Tipo.PARQUE || p.tipo() == Predio.Tipo.ESTACIONAMENTO);
	}

	static int[] retangulo(int xa, int za, int xb, int zb) {
		return new int[] {Math.min(xa, xb), Math.min(za, zb), Math.max(xa, xb), Math.max(za, zb)};
	}

	static double smooth(double t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}

	static double entre(double[] faixa, double u) {
		return faixa[0] + (faixa[1] - faixa[0]) * u;
	}

	/** Um sorteio de 0 a 1 sem estado, pela semente, dois inteiros e o canal (a faixa larga: a catástrofe, 11/10/2026). */
	static double h01(long semente, long a, long b, long canal) {
		long h = Povoados.mistura(semente ^ a * 0x632BE59BD9B4E019L ^ b * 0x9E3779B97F4A7C15L ^ canal * 0xD6E8FEB86659FD93L);
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O RUÍDO SUAVE de uma dimensão em t (de −1 a 1): um sorteio em cada inteiro, ligados pelo smoothstep; 'fio' separa as ondas. */
	static double onda(long semente, double t, long canal, long fio) {
		long i = (long) Math.floor(t);
		double f = smooth(t - i);
		long s = semente ^ fio * 0xBF58476D1CE4E5B9L;
		double a = 2 * h01(s, i, 0, canal) - 1;
		double b = 2 * h01(s, i + 1, 0, canal) - 1;
		return a + (b - a) * f;
	}

	/** A MANCHA: o ruído suave de duas dimensões em (u, v) (de 0 a 1): um sorteio em cada canto inteiro, ligados pelo smoothstep. */
	static double mancha(long semente, double u, double v, long canal, long fio) {
		long i = (long) Math.floor(u);
		long j = (long) Math.floor(v);
		double fu = smooth(u - i);
		double fv = smooth(v - j);
		long s = semente ^ fio * 0xBF58476D1CE4E5B9L;
		double a = h01(s, i, j, canal);
		double b = h01(s, i + 1, j, canal);
		double c = h01(s, i, j + 1, canal);
		double d = h01(s, i + 1, j + 1, canal);
		double ab = a + (b - a) * fu;
		double cd = c + (d - c) * fu;
		return ab + (cd - ab) * fv;
	}

	// ============================================================================================== a geometria
	/** A distância do ponto (px, pz) ao segmento a→b. */
	static double distSeg(double px, double pz, double ax, double az, double bx, double bz) {
		double vx = bx - ax;
		double vz = bz - az;
		double l2 = vx * vx + vz * vz;
		double t = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * vx + (pz - az) * vz) / l2));
		double dx = px - ax - t * vx;
		double dz = pz - az - t * vz;
		return Math.sqrt(dx * dx + dz * dz);
	}

	static boolean cruza(double ax, double az, double bx, double bz, double cx, double cz, double dx, double dz) {
		double d1 = (dx - cx) * (az - cz) - (dz - cz) * (ax - cx);
		double d2 = (dx - cx) * (bz - cz) - (dz - cz) * (bx - cx);
		double d3 = (bx - ax) * (cz - az) - (bz - az) * (cx - ax);
		double d4 = (bx - ax) * (dz - az) - (bz - az) * (dx - ax);
		return d1 * d2 < 0 && d3 * d4 < 0;
	}

	static double distSegSeg(double ax, double az, double bx, double bz, double cx, double cz, double dx, double dz) {
		if (cruza(ax, az, bx, bz, cx, cz, dx, dz)) {
			return 0;
		}
		return Math.min(Math.min(distSeg(ax, az, cx, cz, dx, dz), distSeg(bx, bz, cx, cz, dx, dz)),
				Math.min(distSeg(cx, cz, ax, az, bx, bz), distSeg(dx, dz, ax, az, bx, bz)));
	}

	/** A distância entre o retângulo de colunas {x0, z0, x1, z1} (a área [x0, x1 + 1] × [z0, z1 + 1]) e o segmento a→b. */
	static double distRet(int[] r, double ax, double az, double bx, double bz) {
		double x0 = r[0];
		double z0 = r[1];
		double x1 = r[2] + 1;
		double z1 = r[3] + 1;
		if (ax >= x0 && ax <= x1 && az >= z0 && az <= z1 || bx >= x0 && bx <= x1 && bz >= z0 && bz <= z1) {
			return 0;
		}
		double d = Double.MAX_VALUE;
		double[][] lados = {{x0, z0, x1, z0}, {x1, z0, x1, z1}, {x1, z1, x0, z1}, {x0, z1, x0, z0}};
		for (double[] l : lados) {
			d = Math.min(d, distSegSeg(ax, az, bx, bz, l[0], l[1], l[2], l[3]));
		}
		return d;
	}

	/** Uma CÁPSULA: o segmento a→b alargado de r (a união do que a queda escreve ou põe é feita delas). */
	record Capsula(double ax, double az, double bx, double bz, double r) {
		double distancia(double px, double pz) {
			return distSeg(px, pz, this.ax, this.az, this.bx, this.bz) - this.r;
		}

		double distancia(int[] ret) {
			return distRet(ret, this.ax, this.az, this.bx, this.bz) - this.r;
		}

		/** O ponto mais longe do centro (cx, cz). */
		double longe(double cx, double cz) {
			double a = Math.sqrt((this.ax - cx) * (this.ax - cx) + (this.az - cz) * (this.az - cz));
			double b = Math.sqrt((this.bx - cx) * (this.bx - cx) + (this.bz - cz) * (this.bz - cz));
			return Math.max(a, b) + this.r;
		}

		/** A cápsula que cobre o lote do prédio alargado de 'folga' (o segmento no meio do lado maior). */
		static Capsula daCaixa(Predio p, double folga) {
			double x0 = p.x0();
			double z0 = p.z0();
			double x1 = p.x1() + 1;
			double z1 = p.z1() + 1;
			double w = x1 - x0;
			double h = z1 - z0;
			if (w >= h) {
				double zc = (z0 + z1) / 2;
				return new Capsula(x0 + h / 2, zc, x1 - h / 2, zc, h / 2 * Math.sqrt(2) + folga);
			}
			double xc = (x0 + x1) / 2;
			return new Capsula(xc, z0 + w / 2, xc, z1 - w / 2, w / 2 * Math.sqrt(2) + folga);
		}
	}

	// ================================================================================================== os sorteios
	/** Os sorteios da queda (tirados antes de qualquer lugar): o jeito, o avião, a força, as quebras, o fogo, as marcas, a cauda. */
	static final class Sorteio {
		Jeito jeito;
		boolean doAeroporto;
		int familia;
		Medidas medidas;
		Variante variante;
		double forca;
		double atrito;
		double resistencia;
		double[] motorNoChao = new double[2];
		boolean[] quebraNaRaiz = new boolean[2];
		boolean comFogo;
		double centroDoFogo;
		double raioDoFogo;
		double bairro;
		double[] beiraDoFogo = new double[6];
		boolean silhueta;
		double cauda;
		double fundoDoSulco;
		boolean terraEmpurrada;
		double alturaDaTerra;
		boolean riscosDosMotores;
		boolean riscoDaPonta;
		double riscoAntes;
		double bacia;
		double fundoDaBacia;
		double antesDoNariz;
		double cratera;
		double fundoDaCratera;
		double arrasadoDoMergulho;
		double campoDoMergulho;
		int estilhacos;
		double[][] rastro;

		static Sorteio de(Cidade c) {
			Sorteio s = new Sorteio();
			double uj = c.dado(0, C_JEITO);
			s.jeito = c.regras.jeitoFixo() != null ? c.regras.jeitoFixo() : uj < JEITOS[0] ? Jeito.AVENIDA : uj < JEITOS[1] ? Jeito.GRADE : Jeito.MERGULHO;
			s.doAeroporto = c.sitio != null && c.dado(0, C_AEROPORTO) < DO_AEROPORTO;
			double[] mistura = !s.doAeroporto ? FAMILIAS
					: c.sitio.classe() == Aeroportos.Classe.INTERNACIONAL ? FAMILIAS_DO_INTERNACIONAL : FAMILIAS_DO_REGIONAL;
			double uf = c.dado(0, C_FAMILIA);
			s.familia = 0;
			while (s.familia < mistura.length - 1 && uf >= mistura[s.familia]) {
				s.familia++;
			}
			s.medidas = FaixaDoAviao.MEDIDAS.get(s.familia);
			List<Variante> vs = FaixaDoAviao.VARIANTES.get(s.familia);
			s.variante = vs.get(Math.min(vs.size() - 1, (int) (c.dado(0, C_VARIANTE) * vs.size())));
			s.forca = entre(FORCA[s.familia], c.dado(0, C_FORCA));
			s.atrito = ATRITO[s.familia];
			s.resistencia = RESISTENCIA_DA_ASA[s.familia];
			for (int i = 0; i < 2; i++) {
				s.motorNoChao[i] = entre(MOTOR_NO_CHAO, c.dado(1 + i, C_QUEBRA));
				s.quebraNaRaiz[i] = c.dado(3 + i, C_QUEBRA) < QUEBRA_NA_RAIZ;
			}
			s.comFogo = c.dado(0, C_FOGO) < COM_FOGO;
			s.centroDoFogo = entre(CENTRO_DO_FOGO, c.dado(1, C_FOGO));
			s.raioDoFogo = entre(RAIO_DO_FOGO[s.familia], c.dado(2, C_FOGO));
			s.bairro = entre(BAIRRO[s.familia], c.dado(3, C_FOGO));
			for (int i = 0; i < s.beiraDoFogo.length; i++) {
				s.beiraDoFogo[i] = c.dado(4 + i, C_FOGO);
			}
			s.silhueta = c.dado(0, C_SILHUETA) < SILHUETA;
			s.cauda = c.dado(0, C_CAUDA);
			s.fundoDoSulco = c.dado(0, C_MARCAS) < 0.5 ? FUNDO_DO_SULCO[0] : FUNDO_DO_SULCO[1];
			s.terraEmpurrada = c.dado(1, C_MARCAS) < TERRA_EMPURRADA;
			s.alturaDaTerra = c.dado(2, C_MARCAS) < 0.5 ? 1 : 2;
			s.riscosDosMotores = s.familia > 0 && c.dado(3, C_MARCAS) < RISCO_DOS_MOTORES;
			s.riscoDaPonta = c.dado(4, C_MARCAS) < RISCO_DA_PONTA;
			s.riscoAntes = entre(RISCO_ANTES_DE_T, c.dado(5, C_MARCAS));
			s.bacia = entre(BACIA, c.dado(6, C_MARCAS));
			s.fundoDaBacia = c.dado(7, C_MARCAS) < 0.5 ? FUNDO_DA_BACIA[0] : FUNDO_DA_BACIA[1];
			s.antesDoNariz = entre(ANTES_DO_NARIZ, c.dado(8, C_MARCAS));
			s.cratera = entre(CRATERA[s.familia], c.dado(9, C_MARCAS));
			s.fundoDaCratera = entre(FUNDO_DA_CRATERA, c.dado(10, C_MARCAS));
			s.arrasadoDoMergulho = entre(ARRASADO_DO_MERGULHO, c.dado(11, C_MARCAS));
			s.campoDoMergulho = entre(CAMPO_DO_MERGULHO, c.dado(12, C_MARCAS));
			s.estilhacos = (int) Math.round(entre(ESTILHACOS, c.dado(13, C_MARCAS)));
			// o rastro do combustível (D 6): de 2 a 6 manchas de 6 a 20, ao longo do sulco ({o começo de 0 a 1, o comprimento})
			int manchas = 2 + (int) (c.dado(14, C_MARCAS) * 5);
			s.rastro = new double[manchas][];
			for (int i = 0; i < manchas; i++) {
				s.rastro[i] = new double[] {c.dado(20 + 2 * i, C_MARCAS), 6 + 14 * c.dado(21 + 2 * i, C_MARCAS)};
			}
			s.lajeNaBeira = entre(LAJE_NA_BEIRA, c.dado(15, C_MARCAS));
			// a catástrofe (11/10/2026): os canais próprios, tirados depois de todos (nenhum sorteio de antes muda)
			s.impactoAtras = entre(IMPACTO_ATRAS, c.dado(0, C_FAIXA));
			s.impactoFrente = entre(IMPACTO_FRENTE, c.dado(1, C_FAIXA));
			return s;
		}

		/** A fração das colunas da beira do núcleo na rua com a laje solta de asfalto rachado (LAJE_NA_BEIRA). */
		double lajeNaBeira;
		/** O impacto da faixa larga: antes e depois de T, em meias envergaduras (IMPACTO_ATRAS, IMPACTO_FRENTE). */
		double impactoAtras;
		double impactoFrente;

		/** A meia envergadura inteira. */
		double meia() {
			return this.variante.meiaEnvergadura();
		}
	}

	// ================================================================================================== o caminho
	/**
	 * Um CAMINHO (um lugar que passou no longe de quê): o jeito, o lugar de D, a linha (E, T, D; os rumos do voo e do deslize, a descida,
	 * a rolagem), o deslize planejado e o que a conta das caixas achou (os prédios tocados no voo e no deslize, o primeiro toque).
	 */
	static final class Caminho {
		Jeito jeito;
		Lugar lugar;
		int tentativa;
		/** D, o destroço principal planejado (x, z). */
		double dx;
		double dz;
		/** T, o toque no chão (x, z) e o eixo da fuselagem ali (ty). */
		double tx;
		double tz;
		double ty;
		/** E, a entrada (x, z, o eixo). */
		double ex;
		double ez;
		double ey;
		/** O rumo do voo e o do deslize (unitários). */
		double fx;
		double fz;
		double sx;
		double sz;
		double alfa;
		double tanA;
		double rolagem;
		double kRolagem;
		/** O voo (horizontal, de E a T) e o deslize planejado (de T a D). */
		double voo;
		double deslize;
		/** O 3D do voo: o rumo (com a descida) e o "para cima" do plano de través. */
		double f3x;
		double f3y;
		double f3z;
		double ux;
		double uy;
		double uz;
		/** O chão da planta ao longo do deslize, a cada bloco (o eixo fica no chão mais o raio). */
		int[] chaoDoDeslize = new int[0];
		/** As caixas: os prédios tocados no voo e no deslize (as sementes), e a altura do primeiro toque acima da rua. */
		List<Predio> tocadosNoVoo = new ArrayList<>();
		List<Predio> tocadosNoDeslize = new ArrayList<>();
		double primeiroToque = Double.NaN;
		int acimaDoTerreo;
		/**
		 * A UNIÃO (as cápsulas): o que a queda escreve ou põe no chão (tudo: o deslize com as peças e os motores jogados além de S, o campo
		 * do mergulho, os montes previstos, o núcleo), os montes previstos (das caixas: o alto cortado, a saída do rasgo, o arrasado que
		 * transborda) e o que cava (o núcleo: o sulco com o arrasado, a bacia, os riscos, a terra empurrada, a cratera). As peças do voo (a
		 * asa de fora, o motor) caem num lugar escolhido depois da varredura, sempre num lugar que pode (Cidade.queda).
		 */
		List<Capsula> escreve = new ArrayList<>();
		List<Capsula> montes = new ArrayList<>();
		List<Capsula> cava = new ArrayList<>();
		/** O fim do caminho (D, mais o que vai além de S: os motores). */
		double fim() {
			return this.voo + this.deslize;
		}

		/** O ponto (x, z) no plano horizontal do voo: {s, l} (s de E, l para a direita). */
		double[] voo2d(double px, double pz) {
			double vx = px - this.ex;
			double vz = pz - this.ez;
			return new double[] {vx * this.fx + vz * this.fz, vx * -this.fz + vz * this.fx};
		}

		/** O ponto (x, z) da linha em s (do voo, de E; do deslize, de T). */
		double[] ponto(double s) {
			if (s <= this.voo) {
				return new double[] {this.ex + this.fx * s, this.ez + this.fz * s};
			}
			return new double[] {this.tx + this.sx * (s - this.voo), this.tz + this.sz * (s - this.voo)};
		}

		/** O eixo da fuselagem em s (o y): no voo, a reta da descida; no deslize, o chão da planta mais o raio. */
		double eixo(double s, double raio) {
			if (s <= this.voo) {
				return this.ty + (this.voo - s) * this.tanA;
			}
			int i = (int) Math.floor(s - this.voo);
			if (this.chaoDoDeslize.length == 0) {
				return this.ty;
			}
			return this.chaoDoDeslize[Math.max(0, Math.min(this.chaoDoDeslize.length - 1, i))] + raio;
		}

		/** A rolagem em s (rad): a sorteada, indo a 0 nos últimos kRolagem blocos antes de T; no deslize, 0. */
		double rolagem(double s) {
			if (s >= this.voo || this.kRolagem <= 0) {
				return 0;
			}
			return this.rolagem * Math.max(0, Math.min(1, (this.voo - s) / this.kRolagem));
		}

		/**
		 * O ponto do mundo no plano de través do VOO: {s, l, h} (s horizontal, de E; l para a direita; h para cima, já desfeita a rolagem),
		 * ou null fora do voo (com 'folga' blocos além das pontas).
		 */
		double[] noVoo(double px, double py, double pz, double folga) {
			double vx = px - this.ex;
			double vy = py - this.ey;
			double vz = pz - this.ez;
			double t = vx * this.f3x + vy * this.f3y + vz * this.f3z;
			double s = t * Math.sqrt(1 - this.f3y * this.f3y);
			if (s < -folga || s > this.voo + folga) {
				return null;
			}
			double wx = vx - t * this.f3x;
			double wy = vy - t * this.f3y;
			double wz = vz - t * this.f3z;
			double l = wx * -this.fz + wz * this.fx;
			double h = wx * this.ux + wy * this.uy + wz * this.uz;
			double phi = this.rolagem(s);
			if (phi == 0) {
				return new double[] {s, l, h};
			}
			double c = StrictMath.cos(phi);
			double sn = StrictMath.sin(phi);
			return new double[] {s, l * c - h * sn, l * sn + h * c};
		}

		/** O ponto no plano de través do DESLIZE (o eixo segue o chão da planta): {s, l, h}, ou null fora dele. */
		double[] noDeslize(double px, double py, double pz, double raio, double folga) {
			if (this.deslize <= 0) {
				return null;
			}
			double vx = px - this.tx;
			double vz = pz - this.tz;
			double t = vx * this.sx + vz * this.sz;
			if (t < -folga || t > this.deslize + folga) {
				return null;
			}
			double l = vx * -this.sz + vz * this.sx;
			double s = this.voo + t;
			return new double[] {s, l, py - this.eixo(Math.max(this.voo, s), raio)};
		}

		/**
		 * Tenta um lugar (a tentativa 'indice' do jeito 'j'): todos os sorteios dele primeiro; depois a linha e o longe de quê. Devolve o
		 * Caminho, ou o motivo da recusa (String).
		 */
		static Object tentar(Cidade c, Sorteio so, Jeito j, int indice) {
			Caminho k = new Caminho();
			k.jeito = j;
			k.tentativa = indice;
			long b = (long) indice * 16;
			double uLugar = c.dado(b, C_LUGAR);
			double uEscolha = c.dado(b + 1, C_LUGAR);
			double uCentro = c.dado(b, C_RUMO);
			double uJanela = c.dado(b + 1, C_RUMO);
			double uLivre = c.dado(b + 2, C_RUMO);
			double uTorto = c.dado(b + 3, C_RUMO);
			double uLadoDoTorto = c.dado(b + 4, C_RUMO);
			double uSentido = c.dado(b + 5, C_RUMO);
			double uDescida = c.dado(b, C_DESCIDA);
			double uRolagem = c.dado(b + 1, C_DESCIDA);
			double uLadoDaRolagem = c.dado(b + 2, C_DESCIDA);
			double uDeslize = c.dado(b, C_DESLIZE);
			double uAfastadoT = c.dado(b + 1, C_DESLIZE);
			double uAfastadoD = c.dado(b + 2, C_DESLIZE);
			double raioM = so.medidas.raio();
			double meia = so.meia();
			// 1. o lugar de D (os candidatos do jeito, achados uma vez por plano)
			Object[] doJeito = c.lugares.computeIfAbsent(j, jj -> {
				List<double[]> cs = new ArrayList<>();
				List<Lugar> ts = new ArrayList<>();
				lugares(c, so, jj, cs, ts);
				return new Object[] {cs, ts};
			});
			@SuppressWarnings("unchecked")
			List<double[]> candidatos = (List<double[]>) doJeito[0];
			@SuppressWarnings("unchecked")
			List<Lugar> tipos = (List<Lugar>) doJeito[1];
			if (candidatos.isEmpty()) {
				return "sem_candidato";
			}
			int escolhido;
			if (j == Jeito.AVENIDA) {
				escolhido = Math.min(candidatos.size() - 1, (int) (uEscolha * candidatos.size()));
			} else {
				Lugar quer = uLugar < LUGARES[0] ? Lugar.AVENIDA_COM_AVENIDA : uLugar < LUGARES[1] ? Lugar.AVENIDA_COM_RUA : Lugar.PARQUE_OU_ESTACIONAMENTO;
				List<Integer> desse = new ArrayList<>();
				for (int i = 0; i < tipos.size(); i++) {
					if (tipos.get(i) == quer) {
						desse.add(i);
					}
				}
				if (desse.isEmpty()) {
					for (int i = 0; i < tipos.size(); i++) {
						desse.add(i);
					}
				}
				escolhido = desse.get(Math.min(desse.size() - 1, (int) (uEscolha * desse.size())));
			}
			double[] d = candidatos.get(escolhido);
			k.lugar = tipos.get(escolhido);
			k.dx = d[0];
			k.dz = d[1];
			// 2. o rumo, a descida, a rolagem e o deslize
			double[] faixaDaDescida = DESCIDA[j.ordinal()];
			k.alfa = Math.toRadians(entre(faixaDaDescida, uDescida));
			k.tanA = StrictMath.tan(k.alfa);
			k.rolagem = j == Jeito.MERGULHO ? 0 : Math.toRadians(ROLAGEM * uRolagem) * (uLadoDaRolagem < 0.5 ? -1 : 1);
			// o rasgo encolhe antes de desistir (T 4.2): da metade das tentativas em diante, o deslize sai da metade de baixo da faixa
			// (⛑ 10/10/2026, medido: nas cidades grandes com metrô, a grade gastava as 48 com o deslize longo cruzando as estações)
			double encolhe = indice % 1000 >= TENTATIVAS / 2 ? 0.5 : 1;
			k.deslize = j == Jeito.MERGULHO ? 0 : entre(DESLIZE[so.familia], uDeslize * encolhe);
			double rumo;
			if (j == Jeito.AVENIDA) {
				// d[2], d[3]: o rumo da avenida para fora do centro (unitário); o deslize no eixo, afastado até AFASTADO, e o voo torto
				double ax = d[2];
				double az = d[3];
				if (d[4] < 0 && uSentido < 0.5) {
					ax = -ax;
					az = -az;
				}
				double oT = (uAfastadoT * 2 - 1) * AFASTADO;
				double oD = (uAfastadoD * 2 - 1) * AFASTADO;
				double nx = -az;
				double nz = ax;
				double ddx = d[0] + nx * oD;
				double ddz = d[1] + nz * oD;
				double ttx = d[0] - ax * k.deslize + nx * oT;
				double ttz = d[1] - az * k.deslize + nz * oT;
				double len = Math.sqrt((ddx - ttx) * (ddx - ttx) + (ddz - ttz) * (ddz - ttz));
				k.sx = (ddx - ttx) / len;
				k.sz = (ddz - ttz) / len;
				k.dx = ddx;
				k.dz = ddz;
				k.deslize = len;
				double torto = Math.toRadians(entre(TORTO_DO_VOO, uTorto)) * (uLadoDoTorto < 0.5 ? -1 : 1);
				double base = StrictMath.atan2(k.sz, k.sx);
				rumo = base + torto;
				// T fica na avenida (a linha da avenida vai até a ponta dela)
				if (!naAvenida(c, ttx, ttz, d)) {
					return "fim_da_avenida";
				}
				if (!c.regras.liga(Regra.DESLIZE_NA_AVENIDA)) {
					// só a prova do teste (a crítica, 6): a linha reta, sem a dobra em T, o deslize com o rumo torto do voo até D
					k.sx = StrictMath.cos(rumo);
					k.sz = StrictMath.sin(rumo);
					ttx = k.dx - k.sx * k.deslize;
					ttz = k.dz - k.sz * k.deslize;
				}
				k.tx = ttx;
				k.tz = ttz;
			} else if (j == Jeito.GRADE) {
				// da metade das tentativas em diante, o rumo livre (o rumo pelo centro leva o deslize para a praça e para as estações do miolo)
				if (uCentro < PELO_CENTRO && encolhe == 1) {
					double base = StrictMath.atan2(k.dz - (c.cz + 0.5), k.dx - (c.cx + 0.5));
					rumo = naGrade(base + Math.toRadians(-JANELA_DO_CENTRO + 2 * JANELA_DO_CENTRO * uJanela), base);
				} else {
					int quarto = (int) (uLivre * 4);
					double dentro = (uLivre * 4 - quarto);
					rumo = Math.toRadians(90 * quarto + NA_GRADE[0] + (NA_GRADE[1] - NA_GRADE[0]) * dentro);
				}
				k.sx = StrictMath.cos(rumo);
				k.sz = StrictMath.sin(rumo);
				k.tx = k.dx - k.sx * k.deslize;
				k.tz = k.dz - k.sz * k.deslize;
			} else {
				rumo = 2 * Math.PI * uLivre;
				k.sx = StrictMath.cos(rumo);
				k.sz = StrictMath.sin(rumo);
				k.tx = k.dx;
				k.tz = k.dz;
			}
			k.fx = StrictMath.cos(rumo);
			k.fz = StrictMath.sin(rumo);
			// 3. o toque e a entrada: o eixo em T, com o ponto mais baixo da silhueta no chão; E de T para trás
			Estado inteiro = FaixaDoAviao.inteiro(so.variante);
			double fundo0 = FaixaDoAviao.fundo(so.medidas, so.variante, inteiro);
			int chaoT = c.chao(k.tx, k.tz);
			k.ty = chaoT - fundo0;
			double voo = 0;
			while (voo < 2000) {
				double x = k.tx - k.fx * (voo + 1);
				double z = k.tz - k.fz * (voo + 1);
				if (c.doCentro(x, z) > c.raio) {
					break;
				}
				double altura = k.ty + (voo + 1) * k.tanA - c.chao(x, z);
				voo++;
				if (altura > ALTURA_DA_ENTRADA) {
					break;
				}
			}
			k.voo = voo;
			k.ex = k.tx - k.fx * voo;
			k.ez = k.tz - k.fz * voo;
			k.ey = k.ty + voo * k.tanA;
			// o 3D do voo
			double horizontal = StrictMath.cos(k.alfa);
			k.f3x = k.fx * horizontal;
			k.f3y = -StrictMath.sin(k.alfa);
			k.f3z = k.fz * horizontal;
			double rx = -k.fz;
			double rz = k.fx;
			// u = r × f
			k.ux = 0 * k.f3z - rz * k.f3y;
			k.uy = rz * k.f3x - rx * k.f3z;
			k.uz = rx * k.f3y - 0 * k.f3x;
			// a rolagem vai a 0 antes de T: a ponta desce no máximo metade do que a linha sobe (D 5.1: o risco da ponta é marca)
			k.kRolagem = j == Jeito.MERGULHO ? 0 : Math.max(30, 2 * meia * Math.abs(StrictMath.sin(k.rolagem)) / Math.max(1e-9, k.tanA));
			// o chão do deslize
			if (k.deslize > 0) {
				int n = (int) Math.ceil(k.deslize) + 2;
				k.chaoDoDeslize = new int[n];
				for (int i = 0; i < n; i++) {
					k.chaoDoDeslize[i] = c.chao(k.tx + k.sx * (i + 0.5), k.tz + k.sz * (i + 0.5));
				}
			}
			// 4. as caixas: os prédios tocados no voo e no deslize, o primeiro toque, os montes previstos
			String caixas = k.caixas(c, so);
			if (caixas != null) {
				return caixas;
			}
			// 5. o longe de quê
			return k.longeDeQue(c, so);
		}

		/** O rumo r (rad) dentro da janela do centro e a 20 a 70° da grade: o mais perto dentro da janela (determinístico). */
		static double naGrade(double r, double base) {
			double graus = Math.toDegrees(r);
			double resto = ((graus % 90) + 90) % 90;
			if (resto >= NA_GRADE[0] && resto <= NA_GRADE[1]) {
				return r;
			}
			// o limite mais perto (20 ou 70 do mesmo quarto, ou 70 do anterior / 20 do seguinte)
			double quarto = Math.floor(graus / 90) * 90;
			double[] opcoes = {quarto + NA_GRADE[0], quarto + NA_GRADE[1], quarto - 90 + NA_GRADE[1], quarto + 90 + NA_GRADE[0]};
			double melhor = opcoes[0];
			for (double o : opcoes) {
				if (Math.abs(o - graus) < Math.abs(melhor - graus)) {
					melhor = o;
				}
			}
			return Math.toRadians(melhor);
		}

		/** O ponto (x, z) fica na avenida do candidato d (a mesma linha da grade, dentro da ponta dela)? */
		static boolean naAvenida(Cidade c, double x, double z, double[] d) {
			boolean norteSul = Math.abs(d[3]) > 0.5;
			int k = (int) Math.round(norteSul ? (d[0] - 0.5 - c.cx) / c.planta.q() : (d[1] - 0.5 - c.cz) / c.planta.q());
			int meia = c.planta.meiaDaLinha(norteSul, k);
			double ao = norteSul ? z - c.cz : x - c.cx;
			return meia > 0 && Math.abs(ao) <= meia - 4;
		}

		/**
		 * Os lugares candidatos a D (C 4.2): as esquinas da grade (a avenida com a avenida, a avenida com a rua) e os parques e os
		 * estacionamentos, a 0,15 a 0,65 do raio; na avenida (o jeito), as esquinas de uma avenida, com o rumo dela para fora do centro.
		 * Na queda do aeroporto, só os do lado dele (±60° do rumo do centro para a cerca). Na ordem fixa (das ruas da planta).
		 * Cada candidato: {x, z, o rumo da avenida (x, z; só no jeito pela avenida), o sentido (−1: escolher)}.
		 */
		static void lugares(Cidade c, Sorteio so, Jeito j, List<double[]> saida, List<Lugar> tipos) {
			int q = c.planta.q();
			Map<Long, Boolean> vistos = new LinkedHashMap<>();
			for (Trecho t : c.planta.ruas()) {
				for (Povoado no : new Povoado[] {t.a(), t.b()}) {
					int i = (int) Math.round((no.x() - c.cx) / (double) q);
					int k = (int) Math.round((no.z() - c.cz) / (double) q);
					if (no.x() != c.cx + i * q || no.z() != c.cz + k * q || i == 0 && k == 0) {
						continue;
					}
					double x = no.x() + 0.5;
					double z = no.z() + 0.5;
					double r = c.doCentro(x, z) / c.raio;
					if (r < PERTO_DO_CENTRO || r > LONGE_DO_CENTRO || !doLadoDoAeroporto(c, so, x, z) || !longeDoMetro(c, so, x, z)) {
						continue;
					}
					boolean ai = PlantaDaMetropole.avenida(i);
					boolean ak = PlantaDaMetropole.avenida(k);
					if (j == Jeito.AVENIDA) {
						// cada avenida que passa pela esquina, uma vez (a esquina e a direção)
						if (ai && vistos.putIfAbsent(chave(no.x(), no.z()) * 2, true) == null) {
							// a avenida norte-sul (x fixo): o rumo em z, para fora do centro
							double sentido = k == 0 ? 0 : Math.signum(k);
							saida.add(new double[] {x, z, 0, sentido == 0 ? 1 : sentido, sentido == 0 ? -1 : 1});
							tipos.add(ak ? Lugar.AVENIDA_COM_AVENIDA : Lugar.AVENIDA_COM_RUA);
						}
						if (ak && vistos.putIfAbsent(chave(no.x(), no.z()) * 2 + 1, true) == null) {
							double sentido = i == 0 ? 0 : Math.signum(i);
							saida.add(new double[] {x, z, sentido == 0 ? 1 : sentido, 0, sentido == 0 ? -1 : 1});
							tipos.add(ai ? Lugar.AVENIDA_COM_AVENIDA : Lugar.AVENIDA_COM_RUA);
						}
						continue;
					}
					if ((ai || ak) && vistos.putIfAbsent(chave(no.x(), no.z()), true) == null) {
						saida.add(new double[] {x, z, 0, 0, 0});
						tipos.add(ai && ak ? Lugar.AVENIDA_COM_AVENIDA : Lugar.AVENIDA_COM_RUA);
					}
				}
			}
			if (j == Jeito.AVENIDA) {
				return;
			}
			for (Predio p : c.predios) {
				if (p.tipo() != Predio.Tipo.PARQUE && p.tipo() != Predio.Tipo.ESTACIONAMENTO) {
					continue;
				}
				double x = (p.x0() + p.x1() + 1) / 2.0;
				double z = (p.z0() + p.z1() + 1) / 2.0;
				double r = c.doCentro(x, z) / c.raio;
				if (r >= PERTO_DO_CENTRO && r <= LONGE_DO_CENTRO && doLadoDoAeroporto(c, so, x, z) && longeDoMetro(c, so, x, z)) {
					saida.add(new double[] {x, z, 0, 0, 0});
					tipos.add(Lugar.PARQUE_OU_ESTACIONAMENTO);
				}
			}
		}

		/**
		 * O candidato a D fica longe das estações e das reservas do metrô (o núcleo cava em D: o lugar que a regra recusaria sempre não
		 * gasta tentativa; 10/10/2026, medido: as cidades grandes com metrô gastavam as 48 da grade nas esquinas com estação)?
		 */
		static boolean longeDoMetro(Cidade c, Sorteio so, double x, double z) {
			double nucleo = so.medidas.raio() + 1 + ALEM_DA_FUSELAGEM[1];
			for (int[] e : c.estacoes) {
				if (distRet(e, x, z, x, z) <= ESTACAO + nucleo) {
					return false;
				}
			}
			for (int[] r : c.reservas) {
				if (distRet(r, x, z, x, z) <= RESERVA + nucleo) {
					return false;
				}
			}
			return true;
		}

		static boolean doLadoDoAeroporto(Cidade c, Sorteio so, double x, double z) {
			if (!so.doAeroporto || Double.isNaN(c.rumoDoAeroporto)) {
				return true;
			}
			double r = StrictMath.atan2(z - c.cz, x - c.cx);
			double d = Math.abs(Math.IEEEremainder(r - c.rumoDoAeroporto, 2 * Math.PI));
			return d <= Math.toRadians(LADO_DO_AEROPORTO);
		}

		/** O fundo da silhueta girada no voo em s (o y do mundo): o eixo mais o ponto mais baixo (a crítica, 3). */
		double fundoNoVoo(Sorteio so, double s) {
			return this.eixo(s, so.medidas.raio()) + FaixaDoAviao.fundoGirado(so.medidas, so.variante, FaixaDoAviao.inteiro(so.variante),
					this.rolagem(s));
		}

		/**
		 * As CAIXAS (as fichas dos prédios, sem desenho): os tocados no voo (o alto da caixa acima do fundo da faixa) e no deslize (o lote na
		 * faixa), o primeiro toque, quantos acima do térreo, e a UNIÃO do que a queda escreve ou põe (as cápsulas): o deslize com a zona dos
		 * motores além de D, o núcleo e o arrasado, a bacia, a cratera, o campo do mergulho, os montes previstos e o pé dos prédios tocados.
		 * Devolve o motivo da recusa, ou null.
		 */
		String caixas(Cidade c, Sorteio so) {
			double meia = so.meia();
			double raio = so.medidas.raio();
			double rx = -this.fz;
			double rz = this.fx;
			Map<Long, Double> toques = new TreeMap<>();
			// o voo: os prédios da faixa (a caixa do lote, o alto da caixa)
			double x0 = Math.min(this.ex, this.tx) - meia - 2;
			double z0 = Math.min(this.ez, this.tz) - meia - 2;
			double x1 = Math.max(this.ex, this.tx) + meia + 2;
			double z1 = Math.max(this.ez, this.tz) + meia + 2;
			List<double[]> ordem = new ArrayList<>();
			for (Predio p : c.prediosEm(x0, z0, x1, z1)) {
				double[] proj = projetar(p, this.ex, this.ez, this.fx, this.fz, rx, rz);
				if (proj[1] < 0 || proj[0] > this.voo || proj[3] < -meia - 1 || proj[2] > meia + 1) {
					continue;
				}
				double sFim = Math.min(this.voo, proj[1]);
				double sIni = Math.max(0, proj[0]);
				double alto = p.piso() + p.altura() + (p.tipo() == Predio.Tipo.TORRE ? 14 : 4);
				double fundoFim = this.fundoNoVoo(so, sFim);
				if (alto <= fundoFim) {
					continue;
				}
				// o toque: onde a linha encontra o alto (ou entra pela lateral)
				double fundoIni = this.fundoNoVoo(so, sIni);
				double sToque = fundoIni <= alto ? sIni : sIni + (fundoIni - alto) / Math.max(1e-9, this.tanA);
				double fundoToque = Math.min(fundoIni, alto);
				this.tocadosNoVoo.add(p);
				ordem.add(new double[] {sToque, fundoToque - p.piso(), p.semente()});
				toques.put(p.semente(), sToque);
				if (fundoToque - p.piso() > Predio.ALTURA_DO_ANDAR) {
					this.acimaDoTerreo++;
				}
				// o monte previsto do alto cortado: o alto da caixa até a coroa + 2, ou o prédio fundo (a regra do fundo)
				double coroa = this.eixo(sToque, raio) + raio + ACIMA_DA_COROA;
				double fundoAoLongo = proj[1] - proj[0];
				double[] saida = this.ponto(Math.min(this.voo, proj[1]));
				double corte = Math.max(0, fundoToque - p.piso());
				double meiaDoMonte = Math.min(meia, (proj[3] - proj[2]) / 2) + RAIO_DO_MONTE[1];
				if (alto <= coroa || fundoAoLongo > FUNDO_DO_RASGO) {
					this.montes.add(new Capsula(saida[0] + this.fx * MONTE_DO_ALTO[0] * corte, saida[1] + this.fz * MONTE_DO_ALTO[0] * corte,
							saida[0] + this.fx * corte, saida[1] + this.fz * corte, meiaDoMonte));
				} else {
					this.montes.add(new Capsula(saida[0], saida[1], saida[0] + this.fx * 4, saida[1] + this.fz * 4, 6));
				}
			}
			ordem.sort(Comparator.comparingDouble(a -> a[0]));
			if (!ordem.isEmpty()) {
				this.primeiroToque = ordem.get(0)[1];
			}
			// o deslize: os lotes na faixa (a fuselagem arrasa, as asas no chão)
			if (this.deslize > 0) {
				double sx0 = Math.min(this.tx, this.dx) - meia - 2;
				double sz0 = Math.min(this.tz, this.dz) - meia - 2;
				double sx1 = Math.max(this.tx, this.dx) + meia + 2;
				double sz1 = Math.max(this.tz, this.dz) + meia + 2;
				double nrx = -this.sz;
				double nrz = this.sx;
				for (Predio p : c.prediosEm(sx0, sz0, sx1, sz1)) {
					double[] proj = projetar(p, this.tx, this.tz, this.sx, this.sz, nrx, nrz);
					if (proj[1] < 0 || proj[0] > this.deslize || proj[3] < -meia - 1 || proj[2] > meia + 1) {
						continue;
					}
					if (!toques.containsKey(p.semente())) {
						this.tocadosNoDeslize.add(p);
					}
					// o arrasado transborda para a frente (D 5.2)
					if (proj[3] >= -raio - 1 - ALEM_DA_FUSELAGEM[1] && proj[2] <= raio + 1 + ALEM_DA_FUSELAGEM[1]) {
						double[] saida = this.ponto(this.voo + Math.min(this.deslize, proj[1]));
						this.montes.add(new Capsula(saida[0], saida[1], saida[0] + this.sx * TRANSBORDA[1], saida[1] + this.sz * TRANSBORDA[1],
								raio + 1 + ALEM_DA_FUSELAGEM[1] + 2));
					}
				}
			}
			// a união do chão: o deslize com os motores jogados além de D, o núcleo (o arrasado e os riscos), a bacia, a cratera
			double lado = Math.max(meia, LADO_DOS_MOTORES) + 2;
			double alem = ALEM_DE_S * this.deslize + 5;
			if (this.jeito != Jeito.MERGULHO) {
				this.escreve.add(new Capsula(this.tx, this.tz, this.dx + this.sx * alem, this.dz + this.sz * alem, lado));
				double nucleo = Math.max(raio + 1 + ALEM_DA_FUSELAGEM[1], so.medidas.motorLado() + 2);
				this.cava.add(new Capsula(this.tx, this.tz, this.dx, this.dz, nucleo));
				this.cava.add(new Capsula(this.tx, this.tz, this.tx, this.tz, BACIA[1] + 1));
				this.cava.add(new Capsula(this.dx + this.sx * 3, this.dz + this.sz * 3, this.dx + this.sx * 3, this.dz + this.sz * 3, 4));
				// o risco da ponta da asa (antes de T), do lado da asa de baixo
				this.cava.add(new Capsula(this.tx - this.fx * RISCO_ANTES_DE_T[1], this.tz - this.fz * RISCO_ANTES_DE_T[1], this.tx, this.tz,
						meia + 1));
			} else {
				double arrasado = so.cratera + so.arrasadoDoMergulho;
				this.escreve.add(new Capsula(this.dx, this.dz, this.dx, this.dz, arrasado + 2));
				this.escreve.add(new Capsula(this.dx, this.dz, this.dx + this.fx * so.campoDoMergulho, this.dz + this.fz * so.campoDoMergulho, meia + 2));
				this.cava.add(new Capsula(this.dx, this.dz, this.dx, this.dz, so.cratera + BEIRA_DA_CRATERA));
			}
			this.escreve.addAll(this.montes);
			this.escreve.addAll(this.cava);
			return null;
		}

		/**
		 * O LONGE DE QUÊ (a tabela 3.3 do plano, na união: a crítica, 3 e 4). Devolve o motivo da recusa, ou null (o lugar serve). A medida do
		 * chão cru (a crítica, 4b) só na tentativa que já passou no resto.
		 */
		Object longeDeQue(Cidade c, Sorteio so) {
			Regras r = c.regras;
			int[] praca = {c.cx - (int) PRACA, c.cz - (int) PRACA, c.cx + (int) PRACA, c.cz + (int) PRACA};
			for (Capsula k : this.escreve) {
				if (r.liga(Regra.BORDA) && k.longe(c.cx + 0.5, c.cz + 0.5) > c.raio - BORDA) {
					return "borda";
				}
				if (r.liga(Regra.PRACA) && k.distancia(praca) <= 0) {
					return "praca";
				}
			}
			// as reservas dos acessos do metrô e os afundamentos: o núcleo e os montes longe delas (as peças, os jogados e os miúdos só vão
			// onde o lugarDePeca deixa: nunca nas reservas)
			if (r.liga(Regra.RESERVAS)) {
				List<Capsula> chao = new ArrayList<>(this.cava);
				chao.addAll(this.montes);
				for (Capsula k : chao) {
					for (int[] res : c.reservas) {
						if (k.distancia(res) <= RESERVA) {
							return "reserva_do_metro";
						}
					}
				}
			}
			// as rodovias que chegam (o pedaço de pé, com o acesso do aeroporto): o chão da queda longe delas (o pé dos prédios fica fora: os
			// lotes já ficam longe das rodovias, PM:793)
			if (r.liga(Regra.RODOVIAS)) {
				for (Capsula k : this.escreve) {
					for (double[] p : c.rodovias) {
						if (k.distancia(p[0], p[1]) <= RODOVIA + p[2]) {
							return "rodovia";
						}
					}
				}
			}
			if (r.liga(Regra.ESTACOES)) {
				for (Capsula k : this.cava) {
					for (int[] e : c.estacoes) {
						if (k.distancia(e) <= ESTACAO) {
							return "estacao_do_metro";
						}
					}
				}
			}
			if (this.jeito == Jeito.MERGULHO && r.liga(Regra.CRATERA_LONGE_DO_METRO)) {
				for (int[] t : c.tuneis) {
					if (distRet(t, this.dx, this.dz, this.dx, this.dz) <= so.cratera + BEIRA_DA_CRATERA + CRATERA_DO_METRO) {
						return "cratera_no_metro";
					}
				}
			}
			// o voo sobre a praça: o ponto mais baixo da silhueta girada a 17 + 4 ou mais acima do chão do centro
			double meia = so.meia();
			for (double s = 0; s <= this.voo; s += 1) {
				double[] p = this.ponto(s);
				double rx = -this.fz;
				double rz = this.fx;
				boolean sobre = false;
				for (int lado = -1; lado <= 1 && !sobre; lado++) {
					sobre = c.naPraca(p[0] + rx * meia * lado, p[1] + rz * meia * lado);
				}
				double fundo = this.fundoNoVoo(so, s);
				if (sobre && r.liga(Regra.VOO_SOBRE_A_PRACA) && fundo < c.chaoDoCentro + MONUMENTO + FOLGA_DO_MONUMENTO) {
					return "voo_baixo_na_praca";
				}
				// a linha acima do chão (a crítica, 4a): dentro do raio − 24, o fundo a 2 ou mais acima do chão da planta (perto de T, a fração
				// da subida da linha: o avião chega ao chão em T)
				if (r.liga(Regra.LINHA_ACIMA_DO_CHAO) && c.doCentro(p[0], p[1]) <= c.raio - BORDA) {
					double exigido = Math.min(ACIMA_DO_CHAO, 0.4 * (this.voo - s) * this.tanA);
					if (fundo < c.chao(p[0], p[1]) + exigido - 1e-9) {
						return "linha_no_chao";
					}
				}
			}
			if (this.jeito != Jeito.MERGULHO && r.liga(Regra.RASANTES)) {
				if (this.acimaDoTerreo < PREDIOS_ANTES_DO_TOQUE) {
					return "rasante_sem_predios";
				}
				if (Double.isNaN(this.primeiroToque) || this.primeiroToque < PRIMEIRO_TOQUE[0] || this.primeiroToque > PRIMEIRO_TOQUE[1]) {
					return "primeiro_toque";
				}
			}
			// o chão cru (a crítica, 4b): da beira do chão aplainado para fora, até FORA_DO_CHAO e mais APROXIMACAO, a linha de antes de E
			if (r.liga(Regra.CHAO_CRU)) {
				double sBorda = Double.NaN;
				for (double s = 0; s <= this.voo; s += 1) {
					double[] p = this.ponto(s);
					if (c.doCentro(p[0], p[1]) <= c.raio - BORDA) {
						sBorda = s;
						break;
					}
				}
				if (!Double.isNaN(sBorda)) {
					double fundo0 = FaixaDoAviao.fundoGirado(so.medidas, so.variante, FaixaDoAviao.inteiro(so.variante), this.rolagem);
					double limite = -(APROXIMACAO + PlantaDaMetropole.FORA_DO_CHAO + BORDA + 64);
					if (r.liga(Regra.TETO_DO_CHAO_CRU)) {
						if (this.chaoCruPeloTeto(c, so, sBorda, limite, fundo0)) {
							return "chao_cru";
						}
					} else {
						// só a prova do teste: a medida de antes da revisão, um canto só da célula a cada PASSO_DO_CHAO_CRU (um piso)
						for (double s = sBorda; s >= limite; s -= PASSO_DO_CHAO_CRU) {
							double x = this.ex + this.fx * s;
							double z = this.ez + this.fz * s;
							if (c.doCentro(x, z) > c.raio + PlantaDaMetropole.FORA_DO_CHAO + APROXIMACAO) {
								break;
							}
							int cru = c.cantoDoChaoCru(Math.floorDiv((int) Math.floor(x), CELULA) * CELULA, Math.floorDiv((int) Math.floor(z), CELULA) * CELULA);
							double fundo = this.ty + (this.voo - s) * this.tanA + fundo0;
							if (fundo < cru + ACIMA_DO_CHAO + FOLGA_DO_CHAO_CRU) {
								return "chao_cru";
							}
						}
					}
				}
			}
			return this;
		}

		/**
		 * O CHÃO CRU PELO TETO (a crítica, 4b, e a lição o-canto-da-celula-e-o-teto-da-coluna; a revisão da parte a, 10/10/2026): a linha de
		 * antes de E, a cada bloco de sBorda para trás, contra o TETO de cada célula de 4 do gerador debaixo do EIXO e debaixo da PONTA DA ASA
		 * DE BAIXO (a rolagem para o lado dela; sem rolagem, o ponto mais baixo fica no eixo e nos motores, perto dele): o maior dos 4 cantos,
		 * acima do qual nenhuma coluna da célula passa. Cada célula conta uma vez, na primeira passada (a de s maior: a linha mais baixa
		 * sobre ela), e cada canto é medido uma vez por cidade. A linha recusada passa a menos de ACIMA_DO_CHAO + FOLGA_DO_CHAO_CRU do teto
		 * de uma célula. É um teto nas duas linhas; entre elas (o meio da asa) não há medida: um pico estreito ali seria um piso.
		 */
		boolean chaoCruPeloTeto(Cidade c, Sorteio so, double sBorda, double limite, double fundo0) {
			int lado = this.rolagem > 0 ? 1 : this.rolagem < 0 ? -1 : 0;
			double ponta = so.meia() * StrictMath.cos(this.rolagem);
			Set<Long> vistas = new HashSet<>();
			for (double s = sBorda; s >= limite; s -= 1) {
				double x = this.ex + this.fx * s;
				double z = this.ez + this.fz * s;
				if (c.doCentro(x, z) > c.raio + PlantaDaMetropole.FORA_DO_CHAO + APROXIMACAO) {
					break;
				}
				double fundo = this.ty + (this.voo - s) * this.tanA + fundo0;
				for (int linha = 0; linha <= (lado == 0 ? 0 : 1); linha++) {
					// a ponta de baixo: l = lado × ponta, l para a direita (−fz, fx)
					double px = linha == 0 ? x : x - this.fz * lado * ponta;
					double pz = linha == 0 ? z : z + this.fx * lado * ponta;
					int ci = Math.floorDiv((int) Math.floor(px), CELULA);
					int cj = Math.floorDiv((int) Math.floor(pz), CELULA);
					if (!vistas.add(chave(ci, cj))) {
						continue;
					}
					if (fundo < c.tetoDaCelula(ci, cj) + ACIMA_DO_CHAO + FOLGA_DO_CHAO_CRU) {
						return true;
					}
				}
			}
			return false;
		}
	}

	/**
	 * A projeção da caixa do lote no rumo (fx, fz) a partir de (ox, oz): {s mínimo, s máximo, lado mínimo, lado máximo} (lado na normal
	 * (rx, rz)), pelos 4 cantos da área [x0, x1 + 1] × [z0, z1 + 1].
	 */
	static double[] projetar(Predio p, double ox, double oz, double fx, double fz, double rx, double rz) {
		double[] r = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] c : new double[][] {{p.x0(), p.z0()}, {p.x1() + 1, p.z0()}, {p.x0(), p.z1() + 1}, {p.x1() + 1, p.z1() + 1}}) {
			double vx = c[0] - ox;
			double vz = c[1] - oz;
			double s = vx * fx + vz * fz;
			double l = vx * rx + vz * rz;
			r[0] = Math.min(r[0], s);
			r[1] = Math.max(r[1], s);
			r[2] = Math.min(r[2], l);
			r[3] = Math.max(r[3], l);
		}
		return r;
	}

	// ================================================================================================== o degradê
	/**
	 * O DEGRADÊ (o dono, 10/10/2026, a resposta 2; a crítica, 10): as fichas novas (pela semente) e, em 'trocados', {o estado de antes, o
	 * novo, 1 se tocado, a distância à beira do rasgo sobre o raio do bairro}. Os tocados pelo caminho planejado (nas caixas: o voo e o deslize até D; no mergulho, o arrasado em volta da cratera) ficam com
	 * o estado × TOCADO; os outros, a até o raio do bairro da família da beira do RASGO (a linha a até LINHA_BAIXA do chão e o deslize),
	 * × VIZINHO subindo até 1 (smoothstep).
	 */
	static Map<Long, Predio> degrade(Cidade c, Sorteio so, Caminho k, Map<Long, double[]> trocados) {
		Map<Long, Predio> novos = new LinkedHashMap<>();
		Map<Long, Boolean> tocados = new HashMap<>();
		for (Predio p : k.tocadosNoVoo) {
			tocados.put(p.semente(), true);
		}
		for (Predio p : k.tocadosNoDeslize) {
			tocados.put(p.semente(), true);
		}
		// o rasgo: do ponto em que a linha fica a até LINHA_BAIXA do chão até D (os segmentos), e o raio dele (a meia envergadura)
		List<double[]> rasgo = new ArrayList<>();
		double sBaixo = k.voo;
		for (double s = 0; s <= k.voo; s += 1) {
			double[] p = k.ponto(s);
			if (k.fundoNoVoo(so, s) - c.chao(p[0], p[1]) <= LINHA_BAIXA) {
				sBaixo = s;
				break;
			}
		}
		double[] a = k.ponto(sBaixo);
		rasgo.add(new double[] {a[0], a[1], k.tx, k.tz});
		if (k.deslize > 0) {
			rasgo.add(new double[] {k.tx, k.tz, k.dx, k.dz});
		}
		double meia = so.meia();
		// o DEGRADÊ FORTE (a catástrofe, 11/10/2026): o tocado e o vizinho mais destruídos, e o vizinho até mais longe
		boolean forte = c.regras.liga(Regra.DEGRADE_FORTE);
		double[] fatorDoTocado = forte ? TOCADO_FORTE : TOCADO;
		double[] fatorDoVizinho = forte ? VIZINHO_FORTE : VIZINHO;
		double alcance = so.bairro * (forte ? BAIRRO_DO_DEGRADE : 1);
		double arrasado = k.jeito == Jeito.MERGULHO ? so.cratera + so.arrasadoDoMergulho : 0;
		for (Predio p : c.predios) {
			double m;
			double ux = c.dado(p.semente(), C_ESTADO);
			boolean tocado = tocados.containsKey(p.semente())
					|| arrasado > 0 && distRet(new int[] {p.x0(), p.z0(), p.x1(), p.z1()}, k.dx, k.dz, k.dx, k.dz) <= arrasado;
			double d = 0;
			if (tocado) {
				m = entre(fatorDoTocado, ux);
			} else {
				d = Double.MAX_VALUE;
				int[] ret = {p.x0(), p.z0(), p.x1(), p.z1()};
				for (double[] seg : rasgo) {
					d = Math.min(d, distRet(ret, seg[0], seg[1], seg[2], seg[3]) - meia);
				}
				if (arrasado > 0) {
					d = Math.min(d, distRet(ret, k.dx, k.dz, k.dx, k.dz) - arrasado);
				}
				d = Math.max(0, d);
				if (d >= alcance) {
					continue;
				}
				double kk = entre(fatorDoVizinho, ux);
				m = kk + (1 - kk) * smooth(d / alcance);
			}
			double novo = Math.max(ESTADO_MINIMO, p.estado() * m);
			if (novo >= p.estado()) {
				continue;
			}
			trocados.put(p.semente(), new double[] {p.estado(), novo, tocado ? 1 : 0, d / alcance});
			novos.put(p.semente(), new Predio(p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), p.andares(), p.piso(), p.estilo(), p.frente(), novo,
					p.semente()));
		}
		return novos;
	}

	// ================================================================================================== a varredura
	/** Um golpe da varredura: o τ (o nariz na linha), o prédio, a célula do desenho, a lâmina e o lado, o l e a parte da silhueta inteira. */
	record Toque(double tau, int predio, int celula, int lamina, int lado, double l, int parte, boolean aco) {
	}

	/** Um acontecimento no estado da silhueta: a partir de depois de τ, o estado novo. */
	record Mudanca(double tau, Estado estado) {
	}

	/** O que a varredura achou de cada prédio golpeado. */
	static final class Golpeado {
		final Predio predio;
		final boolean armacao;
		final int[] topoDaColuna;
		final int largura;
		int miolo;
		int casca;
		int mioloDaFuselagemBaixo;
		boolean fuselagem;
		boolean motor;
		boolean deriva;
		boolean asa;
		double tau = Double.MAX_VALUE;
		double ultimoTau = -Double.MAX_VALUE;
		double sMin = Double.MAX_VALUE;
		double sMax = -Double.MAX_VALUE;
		int[] caixa = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		double coroa = -Double.MAX_VALUE;
		int altoGolpeado = Integer.MIN_VALUE;
		/** O miolo do motor arrancado deste prédio, por lado ({o esquerdo, o direito}), somado através dos grupos de τ. */
		final int[] motorMiolo = new int[2];
		/** O y do mundo do bloco mais alto que a DERIVA tocou em cada coluna do desenho (Integer.MIN_VALUE: nenhum); null sem a deriva. */
		int[] derivaAlta;
		Estado estado;

		Golpeado(Predio p, boolean armacao, int[] topoDaColuna, int largura) {
			this.predio = p;
			this.armacao = armacao;
			this.topoDaColuna = topoDaColuna;
			this.largura = largura;
		}

		/**
		 * A FOLGA DA DERIVA (a silhueta legível, a integração): nas colunas que a deriva tocou, o menor (o alto do desenho cru da coluna menos
		 * o bloco mais alto da deriva ali); 1 ou mais, o telhado fica inteiro em cima dela; 0, ela chega ao alto da coluna (passa por cima do
		 * telhado). NaN: a deriva não tocou o prédio (o voo alto passou por cima dele).
		 */
		double folgaDaDeriva() {
			if (this.derivaAlta == null) {
				return Double.NaN;
			}
			int menor = Integer.MAX_VALUE;
			for (int i = 0; i < this.derivaAlta.length; i++) {
				if (this.derivaAlta[i] != Integer.MIN_VALUE) {
					menor = Math.min(menor, this.topoDaColuna[i] + this.predio.piso() - this.derivaAlta[i]);
				}
			}
			return menor == Integer.MAX_VALUE ? Double.NaN : menor;
		}
	}

	/**
	 * O ÂNGULO DA ENTRADA (graus; a silhueta legível, a integração): entre o rumo (fx, fz) da reta que passa por (ox, oz) e a normal da face
	 * do lote por onde ela entra nele (o lote é a caixa das colunas x0..x1, z0..z1); 0, de frente; perto de 90, de raspão (o desenho na
	 * fachada esticado 1/cos). NaN: a reta não entra no lote (o eixo passa ao lado dele) ou nasce dentro dele.
	 */
	static double anguloDaEntrada(Predio p, double ox, double oz, double fx, double fz) {
		double perto = -Double.MAX_VALUE;
		double longe = Double.MAX_VALUE;
		int face = -1;
		double[][] eixos = {{ox, fx, p.x0(), p.x1() + 1}, {oz, fz, p.z0(), p.z1() + 1}};
		for (int i = 0; i < 2; i++) {
			double o = eixos[i][0];
			double f = eixos[i][1];
			if (Math.abs(f) < 1e-12) {
				if (o < eixos[i][2] || o > eixos[i][3]) {
					return Double.NaN;
				}
				continue;
			}
			double t1 = (eixos[i][2] - o) / f;
			double t2 = (eixos[i][3] - o) / f;
			if (Math.min(t1, t2) > perto) {
				perto = Math.min(t1, t2);
				face = i;
			}
			longe = Math.min(longe, Math.max(t1, t2));
		}
		if (face < 0 || perto > longe || perto < 0) {
			return Double.NaN;
		}
		return Math.toDegrees(StrictMath.acos(Math.min(1, Math.abs(face == 0 ? fx : fz))));
	}

	/** A varredura: as mudanças do estado da silhueta, onde o avião parou, os prédios golpeados e os destroços do ar. */
	static final class Varredura {
		final List<Mudanca> mudancas = new ArrayList<>();
		final Map<Long, Golpeado> golpeados = new TreeMap<>();
		final List<Destroco> destrocos = new ArrayList<>();
		Cidade cidade;
		/** A asa de um lado quebrou no ar antes do rasgo da silhueta (a varredura de novo). */
		boolean quebraDaSilhueta;
		/** A força do avião (a sorteada vezes o fator do jeito). */
		double forca;
		double parada;
		double forcaQueSobrou;
		long blocosLidos;
		int desenhosLidos;

		/**
		 * A VARREDURA (o plano, 3.4; a crítica, 1 e 7): o desenho cru de cada prédio que a faixa inteira pode pegar, os blocos sólidos (o
		 * vidro não conta: o desenho dele muda com o estado), cada lâmina que passa por cada bloco no τ dela (o nariz na linha quando ela
		 * chega ali), em ordem de τ; cada grupo de mesmo τ com o estado de antes dele.
		 */
		static Varredura fazer(Cidade c, Sorteio so, Caminho k) {
			Varredura v = new Varredura();
			v.cidade = c;
			Medidas m = so.medidas;
			Variante va = so.variante;
			double[] atras = {0, va.motor(), va.asa(), va.deriva()};
			Estado inteiro = FaixaDoAviao.inteiro(va);
			double meia = so.meia();
			double fim = k.fim();
			// os candidatos: os lotes que a faixa inteira (até D) pode tocar
			double margem = meia + 2;
			double x0 = Math.min(Math.min(k.ex, k.tx), k.dx) - margem;
			double z0 = Math.min(Math.min(k.ez, k.tz), k.dz) - margem;
			double x1 = Math.max(Math.max(k.ex, k.tx), k.dx) + margem;
			double z1 = Math.max(Math.max(k.ez, k.tz), k.dz) + margem;
			List<Predio> candidatos = c.prediosEm(x0, z0, x1, z1);
			List<Golpeado> lista = new ArrayList<>();
			List<Toque> toques = new ArrayList<>();
			double topoDaSilhueta = m.topoDaDeriva() + 1;
			double fundoDaSilhueta = FaixaDoAviao.fundo(m, va, inteiro) - 1.5;
			for (Predio p : candidatos) {
				double[] projVoo = projetar(p, k.ex, k.ez, k.fx, k.fz, -k.fz, k.fx);
				double[] projDes = k.deslize > 0 ? projetar(p, k.tx, k.tz, k.sx, k.sz, -k.sz, k.sx) : null;
				boolean noVoo = projVoo[1] >= -2 && projVoo[0] <= k.voo + 2 && projVoo[3] >= -meia - 2 && projVoo[2] <= meia + 2;
				boolean noDes = projDes != null && projDes[1] >= -2 && projDes[0] <= k.deslize + 2 && projDes[3] >= -meia - 2 && projDes[2] <= meia + 2;
				if (!noVoo && !noDes) {
					continue;
				}
				if (noVoo && !noDes) {
					// a caixa toda abaixo da faixa (a linha alta)
					double sFim = Math.min(k.voo, projVoo[1]);
					double alto = p.piso() + p.altura() + (p.tipo() == Predio.Tipo.TORRE ? 14 : 6);
					if (alto < k.eixo(sFim, m.raio()) - meia - 2) {
						continue;
					}
				}
				Arquiteto.Desenho cru = Arquiteto.desenhoCruSemA2R(p);
				v.desenhosLidos++;
				Volume vol = cru.volume();
				int[] topo = new int[vol.largura * vol.profundidade];
				int indice = lista.size();
				// a faixa só passa por algumas fileiras do prédio: o y da linha no pedaço dela que cruza o lote (o voo e o deslize), mais a
				// silhueta inteira girada (a rolagem até ROLAGEM)
				double folgaY = meia * StrictMath.sin(Math.toRadians(ROLAGEM)) + m.topoDaDeriva() + 4;
				double yBaixo = Double.MAX_VALUE;
				double yAlto = -Double.MAX_VALUE;
				if (noVoo) {
					double s0 = Math.max(0, Math.min(k.voo, projVoo[0] - meia));
					double s1 = Math.max(0, Math.min(k.voo, projVoo[1] + meia));
					yBaixo = Math.min(yBaixo, k.eixo(s1, m.raio()) - folgaY);
					yAlto = Math.max(yAlto, k.eixo(s0, m.raio()) + folgaY);
				}
				if (noDes) {
					yBaixo = Math.min(yBaixo, p.piso() - 4);
					yAlto = Math.max(yAlto, p.piso() + 4 + m.raio() + folgaY);
				}
				for (int y = 1; y < vol.altura; y++) {
					boolean naFaixa = p.piso() + y >= yBaixo && p.piso() + y <= yAlto;
					for (int z = 0; z < vol.profundidade; z++) {
						for (int x = 0; x < vol.largura; x++) {
							Peca pc = vol.em(x, y, z);
							if (!pc.solida() || vidro(pc)) {
								continue;
							}
							topo[z * vol.largura + x] = y;
							if (!naFaixa) {
								continue;
							}
							v.blocosLidos++;
							double wx = p.x0() + x + 0.5;
							double wy = p.piso() + y + 0.5;
							double wz = p.z0() + z + 0.5;
							int celula = (y * vol.profundidade + z) * vol.largura + x;
							boolean aco = aco(pc);
							for (int seg = 0; seg < 2; seg++) {
								double[] slh = seg == 0 ? k.noVoo(wx, wy, wz, 0) : k.noDeslize(wx, wy, wz, m.raio(), 0);
								if (slh == null || slh[2] < fundoDaSilhueta || slh[2] > topoDaSilhueta || Math.abs(slh[1]) > meia + 1) {
									continue;
								}
								adicionar(toques, m, va, inteiro, slh, indice, celula, aco, atras, fim);
							}
						}
					}
				}
				lista.add(new Golpeado(p, cru.armacao(), topo, vol.largura));
			}
			toques.sort(Comparator.comparingDouble(Toque::tau).thenComparingInt(Toque::predio).thenComparingInt(Toque::celula)
					.thenComparingInt(Toque::lamina).thenComparingInt(Toque::lado));
			v.varrer(c, so, k, lista, toques, atras, null);
			// a silhueta (o dono: "quebrada de um lado", com uma asa já perdida): sem um rasgo elegível com uma asa só quebrada, a asa de um lado
			// quebra no ar logo antes do primeiro rasgo elegível com as duas inteiras (a varredura de novo, com os mesmos toques)
			Golpeado comUma = so.silhueta && k.jeito != Jeito.MERGULHO ? v.candidatoDaSilhueta(k, so, 1) : null;
			Golpeado alvo = so.silhueta && k.jeito != Jeito.MERGULHO ? v.candidatoDaSilhueta(k, so, 0) : null;
			// a quebra forçada também quando o rasgo de asas inteiras tem a nota maior que o de uma asa quebrada (a silhueta legível, a
			// integração: o de frente antes do de raspão)
			if (alvo != null && (comUma == null || nota(alvo, k, c.regras) > nota(comUma, k, c.regras))) {
				Varredura w = new Varredura();
				w.cidade = c;
				w.desenhosLidos = v.desenhosLidos;
				w.blocosLidos = v.blocosLidos;
				List<Golpeado> nova = new ArrayList<>();
				for (Golpeado g : lista) {
					nova.add(new Golpeado(g.predio, g.armacao, g.topoDaColuna, g.largura));
				}
				int lado = c.dado(1, C_SILHUETA) < 0.5 ? -1 : 1;
				w.varrer(c, so, k, nova, toques, atras, new double[] {alvo.tau - 0.5, 2, lado < 0 ? 0 : 1});
				w.quebraDaSilhueta = true;
				return w;
			}
			return v;
		}

		/** Quantos prédios golpeados no voo (antes de T) o corte deixa acima do térreo (o golpe mais baixo a mais de um andar do piso). */
		int acimaDoTerreo(Caminho k) {
			int n = 0;
			for (Golpeado g : this.golpeados.values()) {
				if (g.tau < k.voo && g.caixa[1] != Integer.MAX_VALUE && g.caixa[1] - g.predio.piso() > Predio.ALTURA_DO_ANDAR) {
					n++;
				}
			}
			return n;
		}

		/**
		 * O primeiro prédio golpeado (em ordem de τ) que pode ter a silhueta (o dono: até 6 andares; com armação, para os andares de cima
		 * ficarem presos no aço: a crítica, 1), um rasgo (a fuselagem passa pelo prédio abaixo do alto, sem arrasar, num prédio de até 20 de
		 * fundo, antes de S) com 'quebradas' asas quebradas ali; ou null.
		 */
		Golpeado candidatoDaSilhueta(Caminho k, Sorteio so, int quebradas) {
			List<Golpeado> emOrdem = new ArrayList<>(this.golpeados.values());
			emOrdem.sort(Comparator.comparingDouble((Golpeado g) -> g.tau).thenComparingLong(g -> g.predio.semente()));
			double inteira = so.meia();
			Golpeado primeiro = null;
			for (Golpeado g : emOrdem) {
				Predio p = g.predio;
				double[] proj = projetar(p, k.ex, k.ez, k.fx, k.fz, -k.fz, k.fx);
				boolean rasgo = (g.fuselagem || g.motor || g.deriva) && g.mioloDaFuselagemBaixo == 0 && g.altoGolpeado > g.coroa
						&& proj[1] - proj[0] <= FUNDO_DO_RASGO && g.ultimoTau < this.parada - 6;
				if (!rasgo || p.andares() > ANDARES_DA_SILHUETA || !g.armacao) {
					continue;
				}
				Estado e = FaixaDoAviao.inteiro(so.variante);
				for (Mudanca m : this.mudancas) {
					if (m.tau() < g.tau) {
						e = m.estado();
					}
				}
				int q = (e.meiaEsquerda() < inteira - 1 ? 1 : 0) + (e.meiaDireita() < inteira - 1 ? 1 : 0);
				// a SILHUETA LEGÍVEL (a integração): o de maior nota (de frente com a deriva debaixo do telhado, de frente, os outros), o
				// primeiro entre os de mesma nota
				if (q == quebradas && (primeiro == null || nota(g, k, this.cidade.regras) > nota(primeiro, k, this.cidade.regras))) {
					primeiro = g;
				}
			}
			return primeiro;
		}

		/**
		 * A NOTA DA SILHUETA no prédio (SILHUETA_LEGIVEL, a integração, 10/10/2026): 2 de frente com a deriva inteira debaixo do telhado, 1 só de
		 * frente, 0 os outros (de raspão, ou com o eixo ao lado do lote); 0 sempre com a regra desligada (o primeiro, como antes).
		 */
		static int nota(Golpeado g, Caminho k, Regras regras) {
			if (!regras.liga(Regra.SILHUETA_LEGIVEL) || !deFrente(g, k, regras)) {
				return 0;
			}
			return derivaDebaixo(g) ? 2 : 1;
		}

		/**
		 * A SILHUETA DE FRENTE no prédio (SILHUETA_LEGIVEL, a integração, 10/10/2026): o eixo entra no lote a até ANGULO_DA_SILHUETA da
		 * normal da face (pelo voo, ou pelo deslize quando o prédio é golpeado depois de T). A regra desligada (só a prova) aceita todos.
		 */
		static boolean deFrente(Golpeado g, Caminho k, Regras regras) {
			if (!regras.liga(Regra.SILHUETA_LEGIVEL)) {
				return true;
			}
			boolean noDeslize = g.tau >= k.voo && k.deslize > 0;
			double angulo = noDeslize ? anguloDaEntrada(g.predio, k.tx, k.tz, k.sx, k.sz) : anguloDaEntrada(g.predio, k.ex, k.ez, k.fx, k.fz);
			return !Double.isNaN(angulo) && angulo <= ANGULO_DA_SILHUETA;
		}

		/** A DERIVA INTEIRA DEBAIXO DO TELHADO do prédio (a folga dela, FOLGA_DA_DERIVA ou mais: o contorno fecha em cima)? */
		static boolean derivaDebaixo(Golpeado g) {
			double folga = g.folgaDaDeriva();
			return !Double.isNaN(folga) && folga >= FOLGA_DA_DERIVA;
		}

		/** O bloco é vidro (o desenho dele muda com o estado do prédio: a varredura não o conta). */
		static boolean vidro(Peca p) {
			return p == Peca.VIDRO_X || p == Peca.VIDRO_Z || p == Peca.VIDRO_QUEBRADO_X || p == Peca.VIDRO_QUEBRADO_Z || p == Peca.VIDRO_FUME;
		}

		/** O bloco é aço (o cortar o deixa: a viga, o vergalhão, a laje com viga vira viga). */
		static boolean aco(Peca p) {
			return p == Peca.VIGA_X || p == Peca.VIGA_Y || p == Peca.VIGA_Z || p == Peca.VERGALHAO;
		}

		/** Os toques de cada lâmina da silhueta inteira no ponto {s, l, h} (o τ de cada uma: s mais onde ela fica atrás do nariz). */
		static void adicionar(List<Toque> toques, Medidas m, Variante va, Estado inteiro, double[] slh, int predio, int celula, boolean aco,
				double[] atras, double fim) {
			double s = slh[0];
			double l = slh[1];
			double h = slh[2];
			double rf = Math.sqrt(l * l + h * h);
			if (rf <= m.raio() + 1) {
				toques.add(new Toque(s, predio, celula, 0, 0, l, rf <= m.raio() ? 2 : 1, aco));
			}
			for (int lado = -1; lado <= 1; lado += 2) {
				double dl = l - lado * m.motorLado();
				double dh = h - m.motorAltura();
				double rm = Math.sqrt(dl * dl + dh * dh);
				if (rm <= m.motorRaio() + 1) {
					toques.add(new Toque(s + atras[1], predio, celula, 1, lado, l, rm <= m.motorRaio() ? 2 : 1, aco));
				}
			}
			int lado = l < 0 ? -1 : 1;
			double a = Math.abs(l);
			if (a <= inteiro.meia(lado) && a >= m.inicioDaAsa() && Math.abs(h - FaixaDoAviao.meioDaAsa(m, va, a)) <= FaixaDoAviao.meiaEspessura(m, va, a)) {
				toques.add(new Toque(s + atras[2], predio, celula, 2, lado, l, 1, aco));
			}
			if (a <= FaixaDoAviao.MEIA_DERIVA && h >= m.raio() && h <= m.topoDaDeriva()) {
				toques.add(new Toque(s + atras[3], predio, celula, 3, 0, l, 1, aco));
			}
		}

		/**
		 * A varredura em ordem de τ: cada grupo de mesmo τ com o estado de antes dele (as mudanças valem DEPOIS do τ delas: a mesma regra do
		 * Plano.faixa); o bloco sai na primeira lâmina que o tira (o miolo tira tudo; a casca tira o que não é aço); a força se gasta só de T
		 * em diante (os blocos e o atrito); as asas quebram pela resistência, os motores saem num prédio ou no chão; o avião para onde a força
		 * acaba, ou em D.
		 */
		void varrer(Cidade c, Sorteio so, Caminho k, List<Golpeado> lista, List<Toque> toques, double[] atras, double[] quebraForcada) {
			Medidas m = so.medidas;
			Estado estado = FaixaDoAviao.inteiro(so.variante);
			double meiaInteira = so.meia();
			double sT = k.voo;
			boolean mergulho = k.jeito == Jeito.MERGULHO;
			boolean noVoo = c.regras.forcaNoVoo();
			double fimDaLinha = mergulho ? sT : k.fim();
			double forca = so.forca * FATOR_DA_FORCA[k.jeito.ordinal()];
			this.forca = forca;
			double custo = 0;
			double[] contaDaAsa = new double[2];
			// o motor sai num prédio pelo miolo dele somado no prédio inteiro (Golpeado.motorMiolo, através dos grupos de τ); a regra desligada
			// (só a prova) volta à conta de antes, só dentro de cada grupo de mesmo τ (o τ é contínuo: um ou dois blocos por grupo)
			boolean motorPorPredio = c.regras.liga(Regra.MOTOR_NO_PREDIO);
			// os acontecimentos marcados: a quebra na raiz em T e os motores no chão (de 20 a 60 depois de T)
			List<double[]> marcados = new ArrayList<>();
			if (!mergulho) {
				for (int i = 0; i < 2; i++) {
					// a quebra na raiz em T só na grade: na avenida ("o piloto tentou a avenida", D 2.1), as asas de fora quebram nas
					// fachadas dos dois lados, pela resistência (o funil em V; ⛑ 10/10/2026, a prévia: com a quebra na raiz em T, o deslize
					// da avenida saía limpo, sem nenhuma fachada cortada)
					if (k.jeito == Jeito.GRADE) {
						marcados.add(new double[] {sT, 0, i});
					}
					marcados.add(new double[] {sT + so.motorNoChao[i], 1, i});
				}
			}
			if (quebraForcada != null) {
				marcados.add(quebraForcada);
			}
			marcados.sort(Comparator.comparingDouble(a -> a[0]));
			int proximoMarcado = 0;
			Map<Long, Integer> celulas = new HashMap<>();
			this.parada = fimDaLinha;
			boolean parou = mergulho;
			int i = 0;
			while (i < toques.size()) {
				double tau = toques.get(i).tau();
				if (tau > fimDaLinha) {
					break;
				}
				// o atrito antes deste τ: a força acabou entre o grupo de antes e este
				if (!mergulho && tau > sT && forca - custo - so.atrito * (tau - sT) <= 0) {
					this.parada = Math.max(sT, sT + (forca - custo) / so.atrito);
					parou = true;
					break;
				}
				while (proximoMarcado < marcados.size() && marcados.get(proximoMarcado)[0] < tau) {
					estado = this.marcado(estado, marcados.get(proximoMarcado++), so, k, meiaInteira);
				}
				int j = i;
				double[] menorL = {Double.MAX_VALUE, Double.MAX_VALUE};
				int[] predioDaAsa = {-1, -1};
				Map<Integer, Integer> motorNoPredio = new TreeMap<>();
				boolean gasta = !mergulho && (tau >= sT || noVoo);
				while (j < toques.size() && toques.get(j).tau() == tau) {
					Toque t = toques.get(j++);
					boolean vale = switch (t.lamina()) {
						case 1 -> estado.motor(t.lado());
						case 2 -> Math.abs(t.l()) <= estado.meia(t.lado());
						default -> true;
					};
					if (!vale) {
						continue;
					}
					long chave = ((long) t.predio() << 32) | (t.celula() & 0xFFFFFFFFL);
					int antes = celulas.getOrDefault(chave, 0);
					if (antes == 2) {
						continue;
					}
					boolean sai = t.parte() == 2 || !t.aco();
					celulas.put(chave, sai ? 2 : 1);
					if (sai) {
						if (gasta) {
							custo += t.parte() == 2 ? CUSTO_DO_MIOLO : CUSTO_DA_CASCA;
						}
						if (t.lamina() == 2) {
							int ix = t.lado() < 0 ? 0 : 1;
							contaDaAsa[ix]++;
							menorL[ix] = Math.min(menorL[ix], Math.abs(t.l()));
							predioDaAsa[ix] = t.predio();
						}
					}
					if (t.lamina() == 1 && t.parte() == 2) {
						lista.get(t.predio()).motorMiolo[t.lado() < 0 ? 0 : 1]++;
						motorNoPredio.merge(t.lado() * (t.predio() + 1), 1, Integer::sum);
					}
					this.registrar(lista.get(t.predio()), t, k, m);
				}
				// as quebras das asas (a resistência) e os motores que bateram (valem depois deste τ)
				for (int ix = 0; ix < 2; ix++) {
					int lado = ix == 0 ? -1 : 1;
					if (contaDaAsa[ix] > so.resistencia && estado.meia(lado) > m.motorLado() + 2) {
						double nova = Math.max(m.motorLado() + 2, menorL[ix] - 0.5);
						if (nova < estado.meia(lado)) {
							this.destrocoDaAsa(Papel.ASA_DE_FORA, lado, tau, estado.meia(lado), nova, so, k, predioDaAsa[ix], lista);
							estado = estado.comMeia(lado, nova);
							this.mudancas.add(new Mudanca(tau, estado));
						}
						contaDaAsa[ix] = 0;
					}
				}
				for (Map.Entry<Integer, Integer> e : motorNoPredio.entrySet()) {
					int lado = e.getKey() < 0 ? -1 : 1;
					Golpeado gm = lista.get(Math.abs(e.getKey()) - 1);
					int miolo = motorPorPredio ? gm.motorMiolo[lado < 0 ? 0 : 1] : e.getValue();
					if (miolo >= MOTOR_SOLTA && estado.motor(lado)) {
						this.destrocoDoMotor(lado, tau, so, k, gm.predio.semente());
						estado = estado.semMotor(lado);
						this.mudancas.add(new Mudanca(tau, estado));
					}
				}
				i = j;
				if (gasta && forca - custo - (tau > sT ? so.atrito * (tau - sT) : 0) <= 0) {
					this.parada = tau;
					parou = true;
					break;
				}
			}
			if (!parou) {
				// sem mais blocos: o atrito até D
				this.parada = Math.min(fimDaLinha, Math.max(sT, sT + (forca - custo) / so.atrito));
			}
			// os marcados até a parada (a asa inteira, o motor no chão)
			while (proximoMarcado < marcados.size() && marcados.get(proximoMarcado)[0] < this.parada) {
				estado = this.marcado(estado, marcados.get(proximoMarcado++), so, k, meiaInteira);
			}
			this.forcaQueSobrou = forca - custo - Math.max(0, this.parada - sT) * so.atrito;
			for (Golpeado g : lista) {
				if (g.tau <= this.parada) {
					this.golpeados.put(g.predio.semente(), g);
				}
			}
		}

		/**
		 * Um acontecimento marcado ({τ, o tipo, o índice do lado}): 0 a quebra na raiz em T, 1 o motor no chão, 2 a asa de fora que quebrou
		 * no ar antes do rasgo da silhueta (até o motor + 2).
		 */
		Estado marcado(Estado estado, double[] mk, Sorteio so, Caminho k, double meiaInteira) {
			int lado = mk[2] < 0.5 ? -1 : 1;
			int ix = (int) mk[2];
			if (mk[1] > 1.5) {
				double nova = so.medidas.motorLado() + 2;
				if (estado.meia(lado) > nova) {
					this.destrocoDaAsa(Papel.ASA_DE_FORA, lado, mk[0], estado.meia(lado), nova, so, k, -1, null);
					estado = estado.comMeia(lado, nova);
					this.mudancas.add(new Mudanca(mk[0], estado));
				}
			} else if (mk[1] < 0.5) {
				if (so.quebraNaRaiz[ix] && estado.meia(lado) > 0) {
					this.destrocoDaAsa(Papel.ASA_INTEIRA, lado, mk[0], estado.meia(lado), 0, so, k, -1, null);
					estado = estado.comMeia(lado, 0);
					if (estado.motor(lado)) {
						estado = estado.semMotor(lado);
					}
					this.mudancas.add(new Mudanca(mk[0], estado));
				}
			} else if (estado.motor(lado)) {
				this.destrocoDoMotor(lado, mk[0], so, k, 0);
				estado = estado.semMotor(lado);
				this.mudancas.add(new Mudanca(mk[0], estado));
			}
			return estado;
		}

		void destrocoDaAsa(Papel papel, int lado, double tau, double antes, double depois, Sorteio so, Caminho k, int predio, List<Golpeado> lista) {
			double s = tau - so.variante.asa();
			double[] p = k.ponto(Math.max(0, s));
			double meio = (antes + depois) / 2;
			double rx = s <= k.voo ? -k.fz : -k.sz;
			double rz = s <= k.voo ? k.fx : k.sx;
			double y = k.eixo(Math.max(0, s), so.medidas.raio()) + FaixaDoAviao.meioDaAsa(so.medidas, so.variante, meio);
			long semente = predio >= 0 && lista != null ? lista.get(predio).predio.semente() : 0;
			double x = p[0] + rx * lado * meio;
			double z = p[1] + rz * lado * meio;
			double[] cai = this.cidade.queda(x, z);
			this.destrocos.add(new Destroco(papel, lado, tau, x, y, z, semente, cai[0], cai[1]));
		}

		void destrocoDoMotor(int lado, double tau, Sorteio so, Caminho k, long predio) {
			double s = tau - so.variante.motor();
			double[] p = k.ponto(Math.max(0, s));
			double rx = s <= k.voo ? -k.fz : -k.sz;
			double rz = s <= k.voo ? k.fx : k.sx;
			double y = k.eixo(Math.max(0, s), so.medidas.raio()) + so.medidas.motorAltura();
			double x = p[0] + rx * lado * so.medidas.motorLado();
			double z = p[1] + rz * lado * so.medidas.motorLado();
			double[] cai = this.cidade.queda(x, z);
			this.destrocos.add(new Destroco(Papel.MOTOR, lado, tau, x, y, z, predio, cai[0], cai[1]));
		}

		/** Registra o toque no prédio (a caixa, as lâminas, o primeiro τ, a coroa da faixa ali). */
		void registrar(Golpeado g, Toque t, Caminho k, Medidas m) {
			Predio p = g.predio;
			int lx = t.celula() % g.largura;
			int resto = t.celula() / g.largura;
			int prof = p.profundidade();
			int lz = resto % prof;
			int y = resto / prof;
			int wx = p.x0() + lx;
			int wy = p.piso() + y;
			int wz = p.z0() + lz;
			g.caixa[0] = Math.min(g.caixa[0], wx);
			g.caixa[1] = Math.min(g.caixa[1], wy);
			g.caixa[2] = Math.min(g.caixa[2], wz);
			g.caixa[3] = Math.max(g.caixa[3], wx);
			g.caixa[4] = Math.max(g.caixa[4], wy);
			g.caixa[5] = Math.max(g.caixa[5], wz);
			if (t.parte() == 2) {
				g.miolo++;
			} else {
				g.casca++;
			}
			switch (t.lamina()) {
				case 0 -> {
					g.fuselagem = true;
					if (t.parte() == 2 && y <= ARRASA_ATE) {
						g.mioloDaFuselagemBaixo++;
					}
					double s = t.tau();
					g.coroa = Math.max(g.coroa, k.eixo(Math.max(0, Math.min(s, k.fim())), m.raio()) + m.raio() + ACIMA_DA_COROA);
				}
				case 1 -> g.motor = true;
				case 2 -> g.asa = true;
				default -> {
					g.deriva = true;
					if (g.derivaAlta == null) {
						g.derivaAlta = new int[g.topoDaColuna.length];
						java.util.Arrays.fill(g.derivaAlta, Integer.MIN_VALUE);
					}
					int ix = lz * g.largura + lx;
					g.derivaAlta[ix] = Math.max(g.derivaAlta[ix], wy);
				}
			}
			g.altoGolpeado = Math.max(g.altoGolpeado, g.topoDaColuna[lz * g.largura + lx] + p.piso());
			if (t.tau() < g.tau) {
				g.tau = t.tau();
			}
			g.ultimoTau = Math.max(g.ultimoTau, t.tau());
		}
	}

	// ======================================================================================================= o plano
	/**
	 * O PLANO DA QUEDA de uma metrópole: a API inteira que as partes b, c e d leem (o plano, 2.2). Imutável depois de feito (o índice por
	 * chunk e as listas). As coordenadas são as do mundo; s é a distância horizontal ao longo da linha a partir de E (o voo até T, o
	 * deslize depois); τ é onde está o nariz.
	 */
	public static final class Plano {
		private final Povoado metropole;
		private final long semente;
		private final Sorteio sorteio;
		private final Caminho caminho;
		private final List<Recusa> recusas;
		private final int jeitosTentados;
		private final Map<Long, double[]> estadosTrocados;
		private final List<Mudanca> mudancas;
		private final double parada;
		private final Parada ondeParou;
		private final List<Corte> cortes = new ArrayList<>();
		private final Map<Long, Corte> porSemente = new HashMap<>();
		private final List<Monte> montes = new ArrayList<>();
		private final List<Destroco> destrocos;
		private final Cauda cauda;
		private final Fogo fogo;
		private final List<QuedasDoMundo.Ponto> pontos = new ArrayList<>();
		private final List<double[]> estilhacos = new ArrayList<>();
		final List<Explosao> explosoesTiradas = new ArrayList<>();
		private final Map<Long, NoChunk> indice = new HashMap<>();
		private final int[] extensao;
		private final Cidade cidade;
		private final boolean semLugar;
		private final double msDoCaminho;
		double msDoPlano;
		private final long blocosLidos;
		private final int desenhosLidos;
		private final double forcaQueSobrou;
		private final boolean quebraDaSilhueta;
		private final double forca;
		/** O núcleo: o fim do sulco (s), a largura dele, as linhas dos riscos dos motores ({s0, s1, lado}). */
		private final double fimDoSulco;
		private final double larguraDoSulco;
		private final double[][] riscos;
		private final int ladoDoRisco;
		private final double[] centroDaBacia;
		private final double[] terra;
		/**
		 * A FAIXA LARGA (a catástrofe, 11/10/2026; Regra.FAIXA_LARGA): se vale nesta queda, a meia envergadura de cada lado que chegou a T
		 * ({a esquerda, a direita}), o impacto {de, até} (em blocos de T ao longo da linha), o fim do leque (de T; no mergulho, de D) e a meia
		 * largura dele no fim, e as CHAMAS espalhadas ({x, z, raio}, sem o fogo do tonel).
		 */
		private final boolean faixaLarga;
		private final double[] meiaNoToque;
		private final double[] impacto;
		private final double fimDoLeque;
		private final double lequeNoFim;
		private final List<double[]> chamas;
		/** A CAMA DA CAUDA DE PÉ ({x, z, o rumo x, z, a meia comprida, a meia larga, o nível}), ou null (CAMA_DA_CAUDA). */
		private final double[] cama;

		private Plano(Cidade c, Sorteio s, List<Recusa> recusas, double msDoCaminho) {
			this.metropole = c.m;
			this.semente = c.semente;
			this.sorteio = s;
			this.caminho = null;
			this.recusas = List.copyOf(recusas);
			this.jeitosTentados = 3;
			this.estadosTrocados = Map.of();
			this.mudancas = List.of();
			this.parada = 0;
			this.ondeParou = null;
			this.destrocos = List.of();
			this.cauda = null;
			this.fogo = new Fogo(false, 0, 0, 0, 0);
			this.extensao = new int[] {0, 0, -1, -1};
			this.cidade = c;
			this.semLugar = true;
			this.msDoCaminho = msDoCaminho;
			this.blocosLidos = 0;
			this.desenhosLidos = 0;
			this.forcaQueSobrou = 0;
			this.quebraDaSilhueta = false;
			this.forca = 0;
			this.fimDoSulco = 0;
			this.larguraDoSulco = 0;
			this.riscos = new double[0][];
			this.ladoDoRisco = 0;
			this.centroDaBacia = null;
			this.terra = null;
			this.faixaLarga = false;
			this.meiaNoToque = new double[2];
			this.impacto = new double[2];
			this.fimDoLeque = 0;
			this.lequeNoFim = 0;
			this.chamas = List.of();
			this.cama = null;
		}

		static Plano semLugar(Cidade c, Sorteio s, List<Recusa> recusas, double ms) {
			return new Plano(c, s, recusas, ms);
		}

		Plano(Cidade c, Sorteio s, Caminho k, Varredura v, List<Recusa> recusas, int jeitosTentados, Map<Long, double[]> trocados,
				double msDoCaminho) {
			this.metropole = c.m;
			this.semente = c.semente;
			this.sorteio = s;
			this.caminho = k;
			this.recusas = List.copyOf(recusas);
			this.jeitosTentados = jeitosTentados;
			this.estadosTrocados = Collections.unmodifiableMap(trocados);
			this.mudancas = List.copyOf(v.mudancas);
			this.parada = v.parada;
			this.destrocos = List.copyOf(v.destrocos);
			this.cidade = c;
			this.semLugar = false;
			this.msDoCaminho = msDoCaminho;
			this.blocosLidos = v.blocosLidos;
			this.desenhosLidos = v.desenhosLidos;
			this.forcaQueSobrou = v.forcaQueSobrou;
			this.quebraDaSilhueta = v.quebraDaSilhueta;
			this.forca = v.forca;
			Medidas m = s.medidas;
			boolean mergulho = k.jeito == Jeito.MERGULHO;
			// onde parou
			double[] pS = k.ponto(this.parada);
			Predio noLote = c.loteEm((int) Math.floor(pS[0]), (int) Math.floor(pS[1]));
			Golpeado dentro = noLote == null ? null : v.golpeados.get(noLote.semente());
			// o parque e o estacionamento não têm térreo nem fachada que desaba sobre o nariz: o avião parado num deles parou no aberto (a
			// revisão da parte a, 10/10/2026: o lote fica arrasado, LOTE_ABERTO)
			boolean noPredio = !mergulho && dentro != null && dentro.fuselagem && dentro.ultimoTau >= this.parada - 6
					&& !(c.regras.liga(Regra.LOTE_ABERTO) && aberto(noLote));
			this.ondeParou = mergulho || this.parada >= k.fim() - 1e-6 ? Parada.NO_DESTROCO : noPredio ? Parada.NO_PREDIO : Parada.NA_RUA;
			// o núcleo
			this.larguraDoSulco = LARGURA_DO_SULCO[s.familia];
			this.fimDoSulco = mergulho ? k.voo : Math.max(k.voo, this.parada - s.antesDoNariz);
			this.riscos = new double[s.riscosDosMotores && !mergulho ? 2 : 0][];
			if (this.riscos.length > 0) {
				for (int ix = 0; ix < 2; ix++) {
					int lado = ix == 0 ? -1 : 1;
					double solto = k.voo + s.motorNoChao[ix];
					for (Destroco d : this.destrocos) {
						if (d.papel() == Papel.MOTOR && d.lado() == lado || d.papel() == Papel.ASA_INTEIRA && d.lado() == lado) {
							solto = Math.min(solto, Math.max(k.voo, d.tau()));
						}
					}
					this.riscos[ix] = new double[] {k.voo, Math.min(solto, this.parada), lado};
				}
			}
			this.ladoDoRisco = !mergulho && s.riscoDaPonta && Math.abs(Math.toDegrees(k.rolagem)) >= ROLAGEM_DO_RISCO ? (k.rolagem > 0 ? 1 : -1) : 0;
			this.centroDaBacia = mergulho ? null : new double[] {k.tx, k.tz};
			double[] frente = k.ponto(this.parada);
			double[] rumoFinal = mergulho ? new double[] {k.fx, k.fz} : new double[] {k.sx, k.sz};
			this.terra = !mergulho && s.terraEmpurrada && this.ondeParou != Parada.NO_PREDIO
					? new double[] {frente[0] + rumoFinal[0] * 3, frente[1] + rumoFinal[1] * 3} : null;
			if (mergulho) {
				this.pontos.add(new QuedasDoMundo.Ponto(k.dx, k.dz, QuedasDoMundo.Impacto.CRATERINHA, s.cratera, s.fundoDaCratera, 0));
			} else {
				this.pontos.add(new QuedasDoMundo.Ponto(k.tx, k.tz, QuedasDoMundo.Impacto.CRATERINHA, s.bacia, s.fundoDaBacia, 0));
			}
			// o fogo: o tonel da asa, de 0,8 a 0,95 de T a S (no mergulho, na cratera), e nunca mais perto de S que a ponta do nariz até o tonel
			// da asa da variante (FOGO_ATRAS_DO_NARIZ: com o nariz até S, o tonel não chega mais à frente; ⛑ 10/10/2026, a integração: o centro
			// sorteado sem saber do avião deixava o tonel da asa do mod Carros além de meio raio dele em ~metade das quedas com fogo)
			if (s.comFogo) {
				double sFogo = k.voo + s.centroDoFogo * Math.max(0, this.parada - k.voo);
				if (c.regras.liga(Regra.FOGO_ATRAS_DO_NARIZ)) {
					sFogo = Math.max(k.voo, Math.min(sFogo, this.parada - s.variante.tonel()));
				}
				double[] f = mergulho ? new double[] {k.dx, k.dz} : k.ponto(sFogo);
				this.fogo = new Fogo(true, f[0], f[1], s.raioDoFogo, s.bairro);
			} else {
				this.fogo = new Fogo(false, pS[0], pS[1], 0, s.bairro);
			}
			// os estilhaços do mergulho (a coroa: o cone de ±25° à frente)
			if (mergulho) {
				double arrasado = s.cratera + s.arrasadoDoMergulho;
				for (int i = 0; i < s.estilhacos; i++) {
					double ang = StrictMath.atan2(k.fz, k.fx) + Math.toRadians(CONE_DO_MERGULHO) * (2 * c.dado(4 * i, C_ESTILHACOS) - 1);
					double dist = arrasado + (COROA_DO_MERGULHO - 1) * arrasado * c.dado(4 * i + 1, C_ESTILHACOS);
					double x = k.dx + StrictMath.cos(ang) * dist;
					double z = k.dz + StrictMath.sin(ang) * dist;
					double y = c.chao(x, z) + 2 + 18 * c.dado(4 * i + 2, C_ESTILHACOS);
					this.estilhacos.add(new double[] {x, y, z, 1.5 + 1.5 * c.dado(4 * i + 3, C_ESTILHACOS)});
				}
			}
			// a FAIXA LARGA (a catástrofe, 11/10/2026): a envergadura que chegou a T (nunca menos que FRACAO_NO_TOQUE da inteira: a asa de fora
			// que quebrou no voo cai junto, rolando), o impacto, o leque e as chamas
			this.faixaLarga = c.regras.liga(Regra.FAIXA_LARGA);
			Estado chegou = this.estado(k.voo);
			double minimo = FRACAO_NO_TOQUE * s.meia();
			this.meiaNoToque = mergulho ? new double[] {s.meia(), s.meia()}
					: new double[] {Math.max(minimo, chegou.meiaEsquerda()), Math.max(minimo, chegou.meiaDireita())};
			double meiaMax = Math.max(this.meiaNoToque[0], this.meiaNoToque[1]);
			this.impacto = new double[] {-s.impactoAtras * meiaMax, s.impactoFrente * meiaMax};
			double dS = Math.max(0, this.parada - k.voo);
			this.fimDoLeque = mergulho ? s.campoDoMergulho : dS + ALEM_DE_S * dS + LEQUE_ALEM;
			this.lequeNoFim = Math.max(LEQUE_MINIMO, LEQUE_NO_FIM * s.meia());
			this.chamas = this.espalhar(c, s, k);
			// os cortes (as classes)
			this.classificar(c, s, k, v);
			// a cauda
			this.cauda = this.cauda(c, s, k);
			// a cama da cauda de pé (a catástrofe): depois das classes (o chão da queda nos lotes) e da cauda
			this.cama = this.faixaLarga && !mergulho && this.cauda.pose() == PoseDaCauda.DE_PE && c.regras.liga(Regra.CAMA_DA_CAUDA)
					? this.camaDaCauda(c, s, k) : null;
			// os montes
			this.montes(c, s, k);
			// a extensão e o índice por chunk
			this.extensao = this.extensao(c, s, k);
			this.indexar();
		}

		// --------------------------------------------------------------------------------------- as classes
		private void classificar(Cidade c, Sorteio s, Caminho k, Varredura v) {
			Medidas m = s.medidas;
			boolean mergulho = k.jeito == Jeito.MERGULHO;
			double[] pS = k.ponto(this.parada);
			double arrasado = mergulho ? s.cratera + s.arrasadoDoMergulho : 0;
			Map<Long, Golpeado> golpeados = new TreeMap<>(v.golpeados);
			// no mergulho, os prédios do arrasado em volta da cratera e os dos estilhaços (lidos aqui: o desenho cru deles, sem a varredura)
			Map<Long, Classe> forcadas = new HashMap<>();
			if (mergulho) {
				// o disco redondo de antes (com a faixa larga, o disco irregular dela, abaixo)
				for (Predio p : this.faixaLarga ? List.<Predio>of() : c.prediosEm(k.dx - arrasado, k.dz - arrasado, k.dx + arrasado, k.dz + arrasado)) {
					if (distRet(new int[] {p.x0(), p.z0(), p.x1(), p.z1()}, k.dx, k.dz, k.dx, k.dz) <= arrasado) {
						forcadas.put(p.semente(), Classe.ARRASADO);
					}
				}
				for (double[] e : this.estilhacos) {
					for (Predio p : c.prediosEm(e[0] - e[3], e[2] - e[3], e[0] + e[3], e[2] + e[3])) {
						if (e[1] - e[3] <= p.piso() + p.altura() + 4 && distRet(new int[] {p.x0(), p.z0(), p.x1(), p.z1()}, e[0], e[2], e[0], e[2]) <= e[3]) {
							forcadas.putIfAbsent(p.semente(), Classe.SO_A_ASA);
						}
					}
				}
			} else if (c.regras.liga(Regra.LOTE_ABERTO) && this.parada > k.voo) {
				// o LOTE ABERTO (o parque, o estacionamento; a revisão da parte a, 10/10/2026): onde a faixa da fuselagem passa no chão (de T a
				// S), ele fica arrasado, golpeado ou não (as árvores, a fonte, os postes e a guarita vão ao chão com o sulco). Sem isso, o lote
				// em que a força acabou nas árvores virava a PARADA, o de S = D virava o alto cortado, e o núcleo, as peças e os miúdos não
				// entravam no lugar aberto onde o avião parou (o podeCavar e o lugarDePeca só aceitam o arrasado)
				double alcance = m.raio() + 1;
				for (Predio p : c.prediosEm(Math.min(k.tx, pS[0]) - alcance, Math.min(k.tz, pS[1]) - alcance, Math.max(k.tx, pS[0]) + alcance,
						Math.max(k.tz, pS[1]) + alcance)) {
					if (aberto(p) && distRet(new int[] {p.x0(), p.z0(), p.x1(), p.z1()}, k.tx, k.tz, pS[0], pS[1]) <= alcance) {
						forcadas.put(p.semente(), Classe.ARRASADO);
					}
				}
			}
			// a FAIXA LARGA (a catástrofe, 11/10/2026): o lote em que ela arrasa alguma coluna (o impacto, a asa no deslize, o disco irregular do
			// mergulho e, no lote baixo, o miolo do leque) fica arrasado, com a zona dela; o lote da parada no prédio fica a parada
			Set<Long> pelaFaixa = new HashSet<>();
			if (this.faixaLarga) {
				double[] cx = this.caixaDaFaixa(0);
				for (Predio p : c.prediosEm(cx[0], cx[1], cx[2], cx[3])) {
					if (!mergulho && this.ondeParou == Parada.NO_PREDIO && p.contem((int) Math.floor(pS[0]), (int) Math.floor(pS[1]))) {
						continue;
					}
					if (this.arrasaAlgo(p)) {
						forcadas.put(p.semente(), Classe.ARRASADO);
						pelaFaixa.add(p.semente());
					}
				}
			}
			for (Map.Entry<Long, Classe> f : new TreeMap<>(forcadas).entrySet()) {
				if (!golpeados.containsKey(f.getKey())) {
					Predio p = c.porSemente.get(f.getKey());
					Arquiteto.Desenho cru = Arquiteto.desenhoCruSemA2R(p);
					Golpeado g = new Golpeado(p, cru.armacao(), new int[cru.volume().largura * cru.volume().profundidade], cru.volume().largura);
					if (mergulho) {
						g.tau = k.voo;
						g.ultimoTau = k.voo;
					} else {
						// onde o deslize entra e sai do lote (até S)
						double[] projDes = projetar(p, k.tx, k.tz, k.sx, k.sz, -k.sz, k.sx);
						g.tau = k.voo + Math.max(0, Math.min(k.deslize, projDes[0]));
						g.ultimoTau = Math.max(g.tau, Math.min(this.parada, k.voo + Math.min(k.deslize, projDes[1])));
					}
					golpeados.put(f.getKey(), g);
				}
			}
			// a candidata à silhueta (o índice em this.cortes; −1 nenhuma) e a nota dela (a integração, 10/10/2026: Varredura.nota)
			int candidata = -1;
			int notaDaCandidata = -1;
			List<Golpeado> emOrdem = new ArrayList<>(golpeados.values());
			emOrdem.sort(Comparator.comparingDouble((Golpeado g) -> g.tau).thenComparingLong(g -> g.predio.semente()));
			for (Golpeado g : emOrdem) {
				Predio p = g.predio;
				Classe classe;
				boolean separado = false;
				double[] projVoo = projetar(p, k.ex, k.ez, k.fx, k.fz, -k.fz, k.fx);
				double fundoAoLongo = projVoo[1] - projVoo[0];
				boolean noLote = p.contem((int) Math.floor(pS[0]), (int) Math.floor(pS[1]));
				if (!mergulho && noLote && this.ondeParou == Parada.NO_PREDIO) {
					classe = Classe.PARADA;
				} else if (forcadas.get(p.semente()) == Classe.ARRASADO || g.mioloDaFuselagemBaixo > 0) {
					classe = Classe.ARRASADO;
				} else if (g.fuselagem || g.motor || g.deriva) {
					if (g.altoGolpeado <= g.coroa || fundoAoLongo > FUNDO_DO_RASGO) {
						classe = Classe.ALTO_CORTADO;
					} else {
						classe = Classe.RASGO;
					}
				} else if (g.asa && !g.armacao && !aberto(p) && c.regras.liga(Regra.ASA_SEPARA)) {
					// o E SEM ARMAÇÃO É UM ARRASADO (a crítica, 1; o plano, 4.4): sem o aço que segura os andares de cima, a fenda da asa separa
					// o prédio e ele cai (o desabar da parte b o derrubaria do mesmo jeito); o núcleo, os montes e os lugares das peças seguem
					// a classe. O parque e o estacionamento não têm o que cair
					classe = Classe.ARRASADO;
					separado = true;
				} else {
					classe = Classe.SO_A_ASA;
				}
				boolean ateOAlto = classe == Classe.ALTO_CORTADO && g.altoGolpeado > g.coroa;
				Estado estado = this.estado(g.tau);
				boolean silhueta = false;
				if (classe == Classe.RASGO && !mergulho && s.silhueta && p.andares() <= ANDARES_DA_SILHUETA && g.armacao) {
					double inteira = s.meia();
					boolean esq = estado.meiaEsquerda() < inteira - 1;
					boolean dir = estado.meiaDireita() < inteira - 1;
					// a candidata: a SILHUETA LEGÍVEL (a integração) fica na de maior nota (de frente com a deriva debaixo do telhado, de
					// frente, as outras), a primeira entre as de mesma nota (desligada a regra, a primeira, como antes)
					int nota = Varredura.nota(g, k, c.regras);
					if (esq != dir && nota > notaDaCandidata) {
						candidata = this.cortes.size();
						notaDaCandidata = nota;
					}
				}
				// a entrada e a saída da linha no lote: no voo pela projeção do voo; no deslize, pela do deslize (até S)
				double sIn;
				double sOut;
				if (mergulho) {
					sIn = Math.max(0, Math.min(k.voo, projVoo[0]));
					sOut = k.voo;
				} else if (g.tau >= k.voo && k.deslize > 0) {
					double[] projDes = projetar(p, k.tx, k.tz, k.sx, k.sz, -k.sz, k.sx);
					sIn = k.voo + Math.max(0, projDes[0]);
					sOut = k.voo + Math.min(Math.min(k.deslize, projDes[1]), this.parada - k.voo);
				} else {
					sIn = Math.max(0, projVoo[0]);
					sOut = Math.min(k.voo, projVoo[1]);
				}
				double[] entrada = k.ponto(sIn);
				double[] saida = k.ponto(Math.max(sIn, sOut));
				int fundo = g.caixa[1] == Integer.MAX_VALUE ? p.piso() + 1 : g.caixa[1];
				double meiaDoArrasado = m.raio() + 1 + entre(ALEM_DA_FUSELAGEM, c.dado(p.semente(), C_PREDIO));
				int[] caixa = g.caixa[0] == Integer.MAX_VALUE ? new int[] {p.x0(), p.piso() + 1, p.z0(), p.x1(), p.piso() + 1, p.z1()} : g.caixa.clone();
				Corte corte = new Corte(p, classe, g.armacao, g.tau, sIn, Math.max(sIn, sOut), caixa, g.miolo, g.casca, fundo, fundo - p.piso(),
						entrada, saida, meiaDoArrasado, estado, silhueta, ateOAlto, separado, classe == Classe.ARRASADO && pelaFaixa.contains(p.semente()));
				this.cortes.add(corte);
				this.porSemente.put(p.semente(), corte);
			}
			if (candidata >= 0) {
				// a silhueta na candidata de maior nota
				Corte co = this.cortes.get(candidata);
				Corte com = new Corte(co.predio(), co.classe(), co.armacao(), co.tau(), co.sMin(), co.sMax(), co.caixa(), co.miolo(), co.casca(), co.fundo(),
						co.alturaDoCorte(), co.entrada(), co.saida(), co.meiaDoArrasado(), co.estado(), true, co.ateOAlto(), co.separado(), co.pelaFaixa());
				this.cortes.set(candidata, com);
				this.porSemente.put(co.predio().semente(), com);
			}
			// o sopro: os prédios perto da faixa no voo (até 30 de lado, ou a faixa de 1 a 6 acima do alto), sem golpe
			double meia = s.meia();
			double margem = meia + SOPRO_DE_LADO;
			double x0 = Math.min(k.ex, k.tx) - margem;
			double z0 = Math.min(k.ez, k.tz) - margem;
			double x1 = Math.max(k.ex, k.tx) + margem;
			double z1 = Math.max(k.ez, k.tz) + margem;
			for (Predio p : c.prediosEm(x0, z0, x1, z1)) {
				if (this.porSemente.containsKey(p.semente())) {
					continue;
				}
				double[] proj = projetar(p, k.ex, k.ez, k.fx, k.fz, -k.fz, k.fx);
				if (proj[1] < 0 || proj[0] > Math.min(k.voo, this.parada) || proj[3] < -margem || proj[2] > margem) {
					continue;
				}
				double sFim = Math.max(0, Math.min(k.voo, proj[1]));
				double fundo = k.fundoNoVoo(s, sFim);
				double alto = p.piso() + p.altura() + 2;
				boolean deLado = proj[3] >= -margem && proj[2] <= margem;
				boolean logoAcima = fundo - alto <= SOPRO_ACIMA && fundo - alto >= -m.topoDaDeriva() - m.raio();
				if (deLado && (logoAcima || Math.max(Math.abs(proj[2]), Math.abs(proj[3])) > meia && fundo - alto <= SOPRO_DE_LADO)) {
					Corte corte = new Corte(p, Classe.SOPRO, false, Double.NaN, proj[0], proj[1], new int[] {p.x0(), p.piso(), p.z0(), p.x1(), p.piso(), p.z1()},
							0, 0, p.piso(), 0, k.ponto(Math.max(0, proj[0])), k.ponto(Math.min(k.voo, Math.max(0, proj[1]))), 0,
							this.estado(Math.max(0, proj[0])), false, false, false, false);
					this.cortes.add(corte);
					this.porSemente.put(p.semente(), corte);
				}
			}
		}

		private Cauda cauda(Cidade c, Sorteio s, Caminho k) {
			if (s.cauda < CAUDA[0]) {
				return Cauda.sem(PoseDaCauda.DE_PE);
			}
			if (s.cauda < CAUDA[1] || k.jeito == Jeito.MERGULHO) {
				return Cauda.sem(PoseDaCauda.DEITADA);
			}
			// o LEITO (a integração, 10/10/2026): o eixo do voo passa pelo lote num trecho que cabe a cauda (desligado, LEITO_DA_CAUDA: o prédio
			// de antes, o último alto cortado de 3 a 8 andares antes de T, mesmo com o eixo ao lado do lote, e sem leito nenhum: ⛑ a revisão
			// da integração, a regra desligada ainda devolvia o leito do último alto cortado quando ele tinha um)
			double meiaComprida = s.variante.comprimentoDaCauda() / 2 + FOLGA_DO_LEITO;
			double meiaLarga = s.variante.meiaDaCauda() + FOLGA_DO_LEITO;
			boolean comLeito = c.regras.liga(Regra.LEITO_DA_CAUDA);
			Corte melhor = null;
			double[] leito = null;
			for (Corte co : this.cortes) {
				if (co.classe() != Classe.ALTO_CORTADO || co.tau() >= k.voo || co.predio().andares() < ANDARES_DA_CAUDA[0]
						|| co.predio().andares() > ANDARES_DA_CAUDA[1] || melhor != null && co.tau() <= melhor.tau()) {
					continue;
				}
				double[] l = comLeito ? leitoNoLote(co.predio(), k, meiaComprida, meiaLarga) : null;
				if (l != null || !comLeito) {
					melhor = co;
					leito = l;
				}
			}
			if (melhor == null) {
				return Cauda.sem(PoseDaCauda.DEITADA);
			}
			if (leito == null) {
				return new Cauda(PoseDaCauda.PRESA, melhor.predio().semente(), Double.NaN, Double.NaN, k.fx, k.fz, 0, 0);
			}
			return new Cauda(PoseDaCauda.PRESA, melhor.predio().semente(), leito[0], leito[1], k.fx, k.fz, meiaComprida, meiaLarga);
		}

		/**
		 * O meio do LEITO DA CAUDA no lote: no trecho em que o eixo do voo (de E, no rumo do voo) atravessa o lote, antes de T, o ponto mais perto
		 * do meio do trecho em que o retângulo do leito (meia comprida ao longo do rumo, meia larga de lado) cabe inteiro no CORPO do prédio
		 * (as colunas do desenho cru com peça do primeiro andar para cima: ⛑ 10/10/2026, a sonda da integração, o leito pelo meio do trecho
		 * no lote pegava o quintal, 11 a 42 colunas no chão, e a cauda ficava na beira, sem os 3 apoios); {x, z}, ou null.
		 */
		static double[] leitoNoLote(Predio p, Caminho k, double meiaComprida, double meiaLarga) {
			double perto = -Double.MAX_VALUE;
			double longe = Double.MAX_VALUE;
			double[][] eixos = {{k.ex, k.fx, p.x0(), p.x1() + 1}, {k.ez, k.fz, p.z0(), p.z1() + 1}};
			for (double[] e : eixos) {
				if (Math.abs(e[1]) < 1e-12) {
					if (e[0] < e[2] || e[0] > e[3]) {
						return null;
					}
					continue;
				}
				double t1 = (e[2] - e[0]) / e[1];
				double t2 = (e[3] - e[0]) / e[1];
				perto = Math.max(perto, Math.min(t1, t2));
				longe = Math.min(longe, Math.max(t1, t2));
			}
			longe = Math.min(longe, k.voo);
			if (longe - perto < 2 * meiaComprida || perto < 0) {
				return null;
			}
			Volume v = Arquiteto.desenhoCruSemA2R(p).volume();
			double meio = (perto + longe) / 2;
			for (int passo = 0; meio - passo >= perto + meiaComprida || meio + passo <= longe - meiaComprida; passo++) {
				for (int lado = -1; lado <= 1; lado += 2) {
					double t = meio + lado * passo;
					if (t < perto + meiaComprida || t > longe - meiaComprida) {
						continue;
					}
					double cx = k.ex + k.fx * t;
					double cz = k.ez + k.fz * t;
					if (leitoNoCorpo(p, v, cx, cz, k.fx, k.fz, meiaComprida, meiaLarga)) {
						return new double[] {cx, cz};
					}
					if (passo == 0) {
						break;
					}
				}
			}
			return null;
		}

		/** A peça do desenho cru no nível de um andar é a laje dele, firme por cima (a laje, a parede, o pilar, a faixa, a base, o piso)? */
		static boolean lajeDoAndar(Peca p) {
			return switch (p) {
				case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, PISO, PAREDE, PAREDE_GASTA, PILAR, FAIXA, BASE, CONCRETO -> true;
				default -> false;
			};
		}

		/**
		 * O retângulo do leito (o meio, o rumo, as meias) cabe inteiro no CORPO do prédio: cada coluna dele no lote e com a laje de todo andar
		 * no desenho cru (lajeDoAndar), num prédio de 2 andares ou mais?
		 */
		static boolean leitoNoCorpo(Predio p, Volume v, double cx, double cz, double rx, double rz, double meiaComprida, double meiaLarga) {
			int r = (int) Math.ceil(Math.sqrt(meiaComprida * meiaComprida + meiaLarga * meiaLarga));
			for (int x = (int) Math.floor(cx) - r; x <= (int) Math.floor(cx) + r; x++) {
				for (int z = (int) Math.floor(cz) - r; z <= (int) Math.floor(cz) + r; z++) {
					double dx = x + 0.5 - cx;
					double dz = z + 0.5 - cz;
					if (Math.abs(dx * rx + dz * rz) > meiaComprida || Math.abs(-dx * rz + dz * rx) > meiaLarga) {
						continue;
					}
					if (!p.contem(x, z)) {
						return false;
					}
					// a laje de todo andar (o vão da escada e do poço atravessa os andares: a laje do leito não teria o meio; ⛑ a sonda, o
					// leito no vão do hospital e do edifício, a cauda com a face de baixo sobre ele)
					for (int y = Predio.ALTURA_DO_ANDAR; y < Predio.ALTURA_DO_ANDAR * p.andares() && y < v.altura; y += Predio.ALTURA_DO_ANDAR) {
						if (!lajeDoAndar(v.em(x - p.x0(), y, z - p.z0()))) {
							return false;
						}
					}
					if (p.andares() < 2) {
						return false;
					}
				}
			}
			return true;
		}

		// ---------------------------------------------------------------------------------------- os montes
		private void montes(Cidade c, Sorteio s, Caminho k) {
			Medidas m = s.medidas;
			for (Corte co : this.cortes) {
				Predio p = co.predio();
				double u1 = c.dado(p.semente() ^ 0x1L, C_PREDIO);
				double u2 = c.dado(p.semente() ^ 0x2L, C_PREDIO);
				double u3 = c.dado(p.semente() ^ 0x3L, C_PREDIO);
				long semente = Povoados.mistura(this.semente ^ p.semente());
				double rumoX;
				double rumoZ;
				double meiaAcross;
				if (co.tau() > k.voo && k.jeito != Jeito.MERGULHO) {
					rumoX = k.sx;
					rumoZ = k.sz;
				} else {
					rumoX = k.fx;
					rumoZ = k.fz;
				}
				double nx = -rumoZ;
				double nz = rumoX;
				double[] saida = co.saida();
				switch (co.classe()) {
					case ALTO_CORTADO -> {
						double corte = Math.max(2, co.alturaDoCorte());
						double dist = entre(MONTE_DO_ALTO, u1) * corte;
						meiaAcross = Math.min(Math.max(co.estado().meiaEsquerda(), co.estado().meiaDireita()),
								Math.max(Math.abs(co.caixa()[3] - co.caixa()[0]), Math.abs(co.caixa()[5] - co.caixa()[2])) / 2.0) * 0.5;
						double mx = saida[0] + rumoX * dist;
						double mz = saida[1] + rumoZ * dist;
						this.montes.add(new Monte(mx - nx * meiaAcross, mz - nz * meiaAcross, mx + nx * meiaAcross, mz + nz * meiaAcross,
								entre(RAIO_DO_MONTE, u2), entre(ALTURA_DO_MONTE, u3), Origem.ALTO, p.semente(), semente));
					}
					case ARRASADO -> {
						if (k.jeito == Jeito.MERGULHO) {
							continue;
						}
						double transborda = entre(TRANSBORDA, u1);
						double mx = saida[0] + rumoX * transborda / 2;
						double mz = saida[1] + rumoZ * transborda / 2;
						meiaAcross = co.meiaDoArrasado();
						this.montes.add(new Monte(mx - nx * meiaAcross, mz - nz * meiaAcross, mx + nx * meiaAcross, mz + nz * meiaAcross, transborda,
								2 + 2 * u3, Origem.ARRASADO, p.semente(), semente));
					}
					case RASGO -> {
						double raio = 3 + 2 * u2;
						this.montes.add(new Monte(saida[0] - nx, saida[1] - nz, saida[0] + nx, saida[1] + nz, raio, entre(SAIDA_DO_RASGO, u3), Origem.RASGO,
								p.semente(), semente));
					}
					default -> {
					}
				}
			}
			if (this.faixaLarga) {
				this.montesDoLeque(c, s, k);
			}
			this.montes.sort(Comparator.comparingLong(Monte::predio).thenComparing(Monte::origem));
			// o índice dos montes por quadrado de 16 (a catástrofe, 11/10/2026: os montes do leque e dos arrasados da faixa larga passam de
			// cem numa queda, e o monte de cada coluna percorria a lista inteira, com a caixa de cada um refeita)
			for (int i = 0; i < this.montes.size(); i++) {
				int[] b = this.montes.get(i).caixa();
				for (int qx = Math.floorDiv(b[0], 16); qx <= Math.floorDiv(b[2], 16); qx++) {
					for (int qz = Math.floorDiv(b[1], 16); qz <= Math.floorDiv(b[3], 16); qz++) {
						this.montesPorQuadro.computeIfAbsent(chave(qx, qz), kk -> new ArrayList<>()).add(new int[] {b[0], b[1], b[2], b[3], i});
					}
				}
			}
		}

		// ---------------------------------------------------------------------------------------- a extensão e o índice
		private int[] extensao(Cidade c, Sorteio s, Caminho k) {
			double margem = s.meia() + SOPRO_DE_LADO + 4;
			double x0 = Math.min(Math.min(k.ex, k.tx), k.dx);
			double z0 = Math.min(Math.min(k.ez, k.tz), k.dz);
			double x1 = Math.max(Math.max(k.ex, k.tx), k.dx);
			double z1 = Math.max(Math.max(k.ez, k.tz), k.dz);
			double alem = ALEM_DE_S * k.deslize + LADO_DOS_MOTORES + TRANSBORDA[1];
			x0 = Math.min(x0, k.dx - alem);
			z0 = Math.min(z0, k.dz - alem);
			x1 = Math.max(x1, k.dx + alem);
			z1 = Math.max(z1, k.dz + alem);
			if (k.jeito == Jeito.MERGULHO) {
				double r = (s.cratera + s.arrasadoDoMergulho) * COROA_DO_MERGULHO + s.campoDoMergulho;
				x0 = Math.min(x0, k.dx - r);
				z0 = Math.min(z0, k.dz - r);
				x1 = Math.max(x1, k.dx + r);
				z1 = Math.max(z1, k.dz + r);
			}
			if (this.fogo.tem()) {
				double r = this.fogo.raio() * BEIRA_DO_FOGO[1] + 1;
				x0 = Math.min(x0, this.fogo.x() - r);
				z0 = Math.min(z0, this.fogo.z() - r);
				x1 = Math.max(x1, this.fogo.x() + r);
				z1 = Math.max(z1, this.fogo.z() + r);
			}
			for (Monte mo : this.montes) {
				int[] b = mo.caixa();
				x0 = Math.min(x0, b[0]);
				z0 = Math.min(z0, b[1]);
				x1 = Math.max(x1, b[2]);
				z1 = Math.max(z1, b[3]);
			}
			// a catástrofe (11/10/2026): as chamas espalhadas e a faixa larga
			for (double[] ch : this.chamas) {
				double r = ch[2] * BEIRA_DO_FOGO[1] + 1;
				x0 = Math.min(x0, ch[0] - r);
				z0 = Math.min(z0, ch[1] - r);
				x1 = Math.max(x1, ch[0] + r);
				z1 = Math.max(z1, ch[1] + r);
			}
			if (this.faixaLarga) {
				double[] b = this.caixaDaFaixa(ANEL_DO_SOPRO);
				x0 = Math.min(x0, b[0]);
				z0 = Math.min(z0, b[1]);
				x1 = Math.max(x1, b[2]);
				z1 = Math.max(z1, b[3]);
			}
			return new int[] {(int) Math.floor(x0 - margem), (int) Math.floor(z0 - margem), (int) Math.floor(x1 + margem), (int) Math.floor(z1 + margem)};
		}

		private void indexar() {
			int cx0 = Math.floorDiv(this.extensao[0], 16);
			int cz0 = Math.floorDiv(this.extensao[1], 16);
			int cx1 = Math.floorDiv(this.extensao[2], 16);
			int cz1 = Math.floorDiv(this.extensao[3], 16);
			for (int cx = cx0; cx <= cx1; cx++) {
				for (int cz = cz0; cz <= cz1; cz++) {
					byte[] zonas = new byte[256];
					boolean algo = false;
					boolean nucleo = false;
					for (int lz = 0; lz < 16; lz++) {
						for (int lx = 0; lx < 16; lx++) {
							Zona z = this.zonaPelaConta(cx * 16 + lx, cz * 16 + lz);
							zonas[lz * 16 + lx] = (byte) z.ordinal();
							algo |= z != Zona.FORA;
							nucleo |= z == Zona.NUCLEO;
						}
					}
					List<Corte> cs = new ArrayList<>();
					for (Corte co : this.cortes) {
						Predio p = co.predio();
						if (p.x1() >= cx * 16 && p.x0() <= cx * 16 + 15 && p.z1() >= cz * 16 && p.z0() <= cz * 16 + 15) {
							cs.add(co);
						}
					}
					List<Monte> ms = new ArrayList<>();
					for (Monte mo : this.montes) {
						int[] b = mo.caixa();
						if (b[2] >= cx * 16 && b[0] <= cx * 16 + 15 && b[3] >= cz * 16 && b[1] <= cz * 16 + 15) {
							ms.add(mo);
						}
					}
					if (algo || !cs.isEmpty() || !ms.isEmpty()) {
						this.indice.put(chave(cx, cz), new NoChunk(chave(cx, cz), zonas, List.copyOf(cs), List.copyOf(ms), nucleo));
					}
				}
			}
		}

		// ======================================================================= a faixa larga (a catástrofe, 11/10/2026)
		/*
		 * A FAIXA LARGA (Regra.FAIXA_LARGA; ⚑ proposta do agente, pela primeira rodada no jogo: a queda lia como uma estrada de terra estreita,
		 * reta e de largura constante). O lugar dela é uma conta pura da coluna, na LINHA DA FAIXA (naFaixa: a ao longo dela a partir de T, a
		 * reta do voo antes de T e o deslize depois; l de lado), feita de pedaços, cada um com a beira em onda (ondaDaBeira, um sorteio por lado)
		 * e o dente de cada coluna (dente):
		 * - o IMPACTO: de impacto[0] a impacto[1], a meia envergadura que chegou a T de cada lado, mais larga no meio (a LENTE);
		 * - a ASA NO DESLIZE: a coluna a do deslize é varrida pela asa quando o nariz está em T + a + a asa atrás dele; a meia envergadura daquele
		 *   lado nesse τ (o estado do plano: a asa que quebrou na resistência encolhe), até a parada;
		 * - o LEQUE: de T até o fim do leque, a meia largura abrindo do raio da fuselagem mais LEQUE_NO_TOQUE até lequeNoFim (pela raiz quadrada:
		 *   abre logo, como o leque de destroços de verdade);
		 * - no MERGULHO: o DISCO do arrasado irregular (ONDA_DO_DISCO pela direção) e o leque à frente, no rumo do voo, até o campo.
		 * O que ARRASA (o lote fica do piso para cima no arrasado): o impacto, a asa no deslize, o disco e, só no lote baixo (até
		 * ANDARES_DO_LEQUE, o parque, o estacionamento, o muro), o MIOLO do leque (MIOLO_DO_LEQUE da largura). O CHÃO (o núcleo da faixa larga,
		 * onde a parte c reescreve a coluna: a rua e a zona do arrasado dos lotes) é a faixa inteira, com o leque.
		 */

		/** O ponto (px, pz) na linha da faixa: {a, l} (a de T; antes dele pela reta do voo, depois pelo deslize; no mergulho, de D pelo voo). */
		private double[] naFaixa(double px, double pz) {
			Caminho k = this.caminho;
			double vx = px - k.tx;
			double vz = pz - k.tz;
			double noVoo = vx * k.fx + vz * k.fz;
			if (k.jeito == Jeito.MERGULHO || noVoo < 0) {
				return new double[] {noVoo, vx * -k.fz + vz * k.fx};
			}
			return new double[] {vx * k.sx + vz * k.sz, vx * -k.sz + vz * k.sx};
		}

		/** O ponto do mundo {x, z} a 'a' ao longo da linha da faixa e 'l' de lado (o inverso do naFaixa). */
		private double[] daFaixa(double a, double l) {
			Caminho k = this.caminho;
			if (k.jeito == Jeito.MERGULHO || a < 0) {
				return new double[] {k.tx + k.fx * a - k.fz * l, k.tz + k.fz * a + k.fx * l};
			}
			return new double[] {k.tx + k.sx * a - k.sz * l, k.tz + k.sz * a + k.sx * l};
		}

		/** O dente da beira na coluna (x, z): de −DENTE_DA_BEIRA a DENTE_DA_BEIRA. */
		private double dente(int x, int z) {
			return DENTE_DA_BEIRA * (2 * h01(this.semente, x, z, R_FAIXA) - 1);
		}

		/** A onda da beira do pedaço 'fio' do lado de 'l' em 'a' (de 1 − ONDA_DA_BEIRA a 1 + ONDA_DA_BEIRA). */
		private double ondaDaBeira(double a, double l, long fio) {
			return 1 + ONDA_DA_BEIRA * onda(this.semente, a / PASSO_DA_BEIRA, C_FAIXA, fio * 2 + (l < 0 ? 0 : 1));
		}

		/** Quanto (a, l) fica fora do IMPACTO (blocos; 0 ou menos, dentro); +infinito longe dele. */
		private double foraDoImpacto(double a, double l) {
			double de = this.impacto[0];
			double ate = this.impacto[1];
			if (a < de - 3 || a > ate + 3) {
				return Double.POSITIVE_INFINITY;
			}
			double meio = (de + ate) / 2;
			double t = Math.max(-1, Math.min(1, (a - meio) / Math.max(1, (ate - de) / 2)));
			double w = this.meiaNoToque[l < 0 ? 0 : 1] * (1 - LENTE * t * t) * this.ondaDaBeira(a, l, 1);
			return Math.max(Math.abs(l) - w, Math.max(de - a, a - ate));
		}

		/** Quanto (a, l) fica fora da ASA NO DESLIZE (a envergadura daquele lado quando a asa passou por a); +infinito sem a asa ali. */
		private double foraDaAsa(double a, double l) {
			if (a < 0 || this.caminho.deslize <= 0) {
				return Double.POSITIVE_INFINITY;
			}
			double tau = this.caminho.voo + a + this.sorteio.variante.asa();
			if (tau > this.parada) {
				return Double.POSITIVE_INFINITY;
			}
			double w = this.estado(tau).meia(l < 0 ? -1 : 1);
			if (w <= this.sorteio.medidas.raio() + 1) {
				return Double.POSITIVE_INFINITY;
			}
			return Math.abs(l) - w * this.ondaDaBeira(a, l, 2);
		}

		/** A meia largura do LEQUE em a (sem a onda). */
		private double meiaDoLeque(double a) {
			double u = Math.max(0, Math.min(1, a / Math.max(1, this.fimDoLeque)));
			if (this.caminho.jeito == Jeito.MERGULHO) {
				return (this.sorteio.cratera + this.sorteio.arrasadoDoMergulho) * entre(LEQUE_DO_MERGULHO, u);
			}
			double w0 = this.sorteio.medidas.raio() + LEQUE_NO_TOQUE;
			double w = w0 + (this.lequeNoFim - w0) * StrictMath.pow(u, FORMA_DO_LEQUE);
			// a PONTA do leque (a segunda passada, 15/10/2026): além de S o leque fecha em arco (nunca a ponta reta de uma estrada cortada)
			double dS = Math.max(0, this.parada - this.caminho.voo);
			if (a > dS && this.fimDoLeque > dS) {
				double v = Math.min(1, (a - dS) / (this.fimDoLeque - dS));
				w *= Math.sqrt(Math.max(0, 1 - v * v * 0.85));
			}
			return w;
		}

		/** Quanto (a, l) fica fora do LEQUE ('miolo': a fração da largura, 1 o leque inteiro, MIOLO_DO_LEQUE o miolo). */
		private double foraDoLeque(double a, double l, double miolo) {
			if (a < -3 || a > this.fimDoLeque + 3) {
				return Double.POSITIVE_INFINITY;
			}
			double w = this.meiaDoLeque(a) * miolo * this.ondaDaBeira(a, l, 3);
			return Math.max(Math.abs(l) - w, Math.max(-a, a - this.fimDoLeque));
		}

		/** Quanto (px, pz) fica fora do DISCO irregular do arrasado do mergulho. */
		private double foraDoDisco(double px, double pz) {
			double dx = px - this.caminho.dx;
			double dz = pz - this.caminho.dz;
			double r = Math.sqrt(dx * dx + dz * dz);
			double raio = this.sorteio.cratera + this.sorteio.arrasadoDoMergulho;
			if (r > raio * (1 + ONDA_DO_DISCO) + 3) {
				return r - raio * (1 + ONDA_DO_DISCO);
			}
			// a onda pela DIREÇÃO (o ruído suave do ponto no círculo de raio 3: sem arco tangente)
			double ux = r > 0 ? dx / r : 1;
			double uz = r > 0 ? dz / r : 0;
			double w = raio * (1 + ONDA_DO_DISCO * (2 * mancha(this.semente, 3 * ux, 3 * uz, C_FAIXA, 5) - 1));
			return r - w;
		}

		/** O lote é BAIXO para o miolo do leque (até ANDARES_DO_LEQUE andares, o parque, o estacionamento, o muro)? */
		static boolean baixo(Predio p) {
			return p.andares() <= ANDARES_DO_LEQUE || aberto(p) || p.tipo() == Predio.Tipo.MURO;
		}

		/**
		 * Quanto a coluna (px, pz) fica fora da FAIXA LARGA (o chão: o impacto, a asa no deslize e o leque; no mergulho, o disco e o leque à
		 * frente), em blocos, com a beira em onda e o dente da coluna; 0 ou menos, dentro. +infinito sem a faixa larga (a regra desligada).
		 */
		public double foraDaFaixa(double px, double pz) {
			if (!this.faixaLarga || this.caminho == null || this.longeDaFaixa(px, pz)) {
				return Double.POSITIVE_INFINITY;
			}
			double[] al = this.naFaixa(px, pz);
			double d;
			if (this.caminho.jeito == Jeito.MERGULHO) {
				d = Math.min(this.foraDoDisco(px, pz), this.foraDoLeque(al[0], al[1], 1));
			} else {
				d = Math.min(Math.min(this.foraDoImpacto(al[0], al[1]), this.foraDaAsa(al[0], al[1])), this.foraDoLeque(al[0], al[1], 1));
			}
			return d + this.dente((int) Math.floor(px), (int) Math.floor(pz));
		}

		/**
		 * Quanto a coluna (px, pz) do lote p fica fora do que a FAIXA LARGA ARRASA nele (o impacto, a asa no deslize, o disco e, no lote baixo,
		 * o miolo do leque), em blocos; 0 ou menos, dentro. É a zona do arrasado do lote 'pelaFaixa' (o Plano.em e a fenda que abre para cima
		 * da parte b, que sobe a partir desta beira). +infinito sem a faixa larga.
		 */
		public double foraDoArrasado(Predio p, double px, double pz) {
			if (!this.faixaLarga || this.caminho == null || this.longeDaFaixa(px, pz)) {
				return Double.POSITIVE_INFINITY;
			}
			double[] al = this.naFaixa(px, pz);
			double miolo = baixo(p) ? this.foraDoLeque(al[0], al[1], MIOLO_DO_LEQUE) : Double.POSITIVE_INFINITY;
			double d;
			if (this.caminho.jeito == Jeito.MERGULHO) {
				d = Math.min(this.foraDoDisco(px, pz), miolo);
			} else {
				d = Math.min(Math.min(this.foraDoImpacto(al[0], al[1]), this.foraDaAsa(al[0], al[1])), miolo);
			}
			return d + this.dente((int) Math.floor(px), (int) Math.floor(pz));
		}

		/**
		 * A coluna fica longe da faixa larga, fora da caixa dela alargada de LONGE_DA_FAIXA (a conta barata antes da de cada pedaço; a distância
		 * de verdade só vale até essa folga, que cobre o maior lote em volta: a fenda da parte b sobe pela distância)?
		 */
		private boolean longeDaFaixa(double px, double pz) {
			double[] b = this.caixaRapida;
			if (b == null) {
				b = this.caixaDaFaixa(LONGE_DA_FAIXA);
				this.caixaRapida = b;
			}
			return px < b[0] || px > b[2] || pz < b[1] || pz > b[3];
		}

		/** A caixa da conta barata (caixaDaFaixa alargada de LONGE_DA_FAIXA), feita na primeira pergunta: a conta é a mesma em toda thread. */
		private volatile double[] caixaRapida;

		/** A faixa larga arrasa alguma coluna do lote? */
		private boolean arrasaAlgo(Predio p) {
			for (int x = p.x0(); x <= p.x1(); x++) {
				for (int z = p.z0(); z <= p.z1(); z++) {
					if (this.foraDoArrasado(p, x + 0.5, z + 0.5) <= 0) {
						return true;
					}
				}
			}
			return false;
		}

		/** Alguma coluna do lote fica a até 'folga' da faixa larga? */
		public boolean pertoDaFaixa(Predio p, double folga) {
			for (int x = p.x0(); x <= p.x1(); x++) {
				for (int z = p.z0(); z <= p.z1(); z++) {
					if (this.foraDaFaixa(x + 0.5, z + 0.5) <= folga) {
						return true;
					}
				}
			}
			return false;
		}

		/** A caixa {x0, z0, x1, z1} que a faixa larga pode tocar, alargada de 'folga'. */
		private double[] caixaDaFaixa(double folga) {
			double meia = Math.max(Math.max(this.meiaNoToque[0], this.meiaNoToque[1]), this.lequeNoFim) * (1 + ONDA_DA_BEIRA) + DENTE_DA_BEIRA + 2 + folga;
			double de;
			double ate;
			if (this.caminho.jeito == Jeito.MERGULHO) {
				double r = (this.sorteio.cratera + this.sorteio.arrasadoDoMergulho) * Math.max(1 + ONDA_DO_DISCO, LEQUE_DO_MERGULHO[1] * (1 + ONDA_DA_BEIRA));
				meia = Math.max(meia, r + DENTE_DA_BEIRA + 2 + folga);
				de = -meia;
				ate = this.fimDoLeque + 3 + folga;
			} else {
				de = this.impacto[0] - 3 - folga;
				ate = Math.max(this.impacto[1], this.fimDoLeque) + 3 + folga;
			}
			double[] b = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			// as pontas e T nos dois rumos (na avenida, a linha dobra em T)
			for (double a : new double[] {Math.min(de, -1e-9), -1e-9, 0, Math.max(ate, 0)}) {
				for (double l : new double[] {-meia, meia}) {
					double[] pp = this.daFaixa(a, l);
					b[0] = Math.min(b[0], pp[0]);
					b[1] = Math.min(b[1], pp[1]);
					b[2] = Math.max(b[2], pp[0]);
					b[3] = Math.max(b[3], pp[1]);
				}
			}
			return b;
		}

		/**
		 * As CHAMAS espalhadas (FOGO_ESPALHADO; só na queda com fogo): de CHAMAS[0] a [1] de T a S (no mergulho, no leque à frente), cada uma
		 * de RAIO_DA_CHAMA × o raio do fogo, a até LADO_DA_CHAMA × a meia envergadura de lado; e, nos rasantes, as dos TANQUES DAS ASAS no
		 * impacto (uma de cada asa que chegou a T). {x, z, raio}.
		 */
		private List<double[]> espalhar(Cidade c, Sorteio s, Caminho k) {
			if (!s.comFogo || !c.regras.liga(Regra.FOGO_ESPALHADO)) {
				return List.of();
			}
			List<double[]> l = new ArrayList<>();
			boolean mergulho = k.jeito == Jeito.MERGULHO;
			double comprimento = mergulho ? this.fimDoLeque * 0.8 : Math.max(0, this.parada - k.voo);
			int n = CHAMAS[0] + (int) Math.min(CHAMAS[1] - CHAMAS[0], c.dado(0, C_CHAMAS) * (CHAMAS[1] - CHAMAS[0] + 1));
			for (int i = 0; i < n && comprimento > 2; i++) {
				double a = comprimento * (i + 0.15 + 0.7 * c.dado(1 + 4 * i, C_CHAMAS)) / n;
				double lado = (2 * c.dado(2 + 4 * i, C_CHAMAS) - 1) * (mergulho ? this.meiaDoLeque(a) * 0.6 : LADO_DA_CHAMA * s.meia());
				double[] p = this.daFaixa(a, lado);
				l.add(new double[] {p[0], p[1], s.raioDoFogo * entre(RAIO_DA_CHAMA, c.dado(3 + 4 * i, C_CHAMAS))});
			}
			if (!mergulho) {
				for (int ix = 0; ix < 2; ix++) {
					if (this.meiaNoToque[ix] <= s.medidas.raio() + 2) {
						continue;
					}
					double a = entre(this.impacto, 0.4 + 0.3 * c.dado(40 + ix, C_CHAMAS));
					double lado = (ix == 0 ? -1 : 1) * 0.55 * this.meiaNoToque[ix];
					double[] p = this.daFaixa(a, lado);
					l.add(new double[] {p[0], p[1], s.raioDoFogo * entre(CHAMA_DA_ASA, c.dado(42 + ix, C_CHAMAS))});
				}
			}
			return List.copyOf(l);
		}

		/**
		 * Os MONTES DO LEQUE (a catástrofe; Origem.LEQUE): o entulho dos prédios arrasados e do avião espalhado no leque (no mergulho, no leque à
		 * frente), um a cada AREA_POR_MONTE blocos² dele, de MONTES_DO_LEQUE[0] a [1], cada um um segmento curto no rumo, do raio e da altura
		 * sorteados (maiores nas famílias maiores). A máscara é a de todo monte (Plano.monte: nunca num lote intocado, na praça, nas reservas
		 * do metrô, na rodovia, além do raio − 24 nem no núcleo de antes); o chão da faixa larga deixa a coluna do monte para ele.
		 */
		private void montesDoLeque(Cidade c, Sorteio s, Caminho k) {
			boolean mergulho = k.jeito == Jeito.MERGULHO;
			double area = 0;
			for (double a = 0; a <= this.fimDoLeque; a += 2) {
				area += 2 * 2 * this.meiaDoLeque(a);
			}
			int n = (int) Math.max(MONTES_DO_LEQUE[0], Math.min(MONTES_DO_LEQUE[1], Math.round(area / AREA_POR_MONTE)));
			double escala = 0.7 + 0.1 * s.familia;
			double rx = mergulho ? k.fx : k.sx;
			double rz = mergulho ? k.fz : k.sz;
			for (int i = 0; i < n; i++) {
				double a = this.fimDoLeque * c.dado(4 * i, C_LEQUE);
				double lado = (2 * c.dado(4 * i + 1, C_LEQUE) - 1) * this.meiaDoLeque(a) * 0.85;
				double raio = entre(RAIO_DO_LEQUE, c.dado(4 * i + 2, C_LEQUE)) * escala;
				double altura = entre(ALTURA_DO_LEQUE, c.dado(4 * i + 3, C_LEQUE)) * escala;
				double[] p = this.daFaixa(a, lado);
				if (this.cama != null && this.foraDaCama(p[0], p[1]) <= raio + 1) {
					// nenhum monte na cama da cauda
					continue;
				}
				double meio = raio * 0.5;
				this.montes.add(new Monte(p[0] - rx * meio, p[1] - rz * meio, p[0] + rx * meio, p[1] + rz * meio, raio, altura, Origem.LEQUE, 0,
						Povoados.mistura(this.semente ^ C_LEQUE * 0x9E3779B97F4A7C15L ^ i)));
			}
		}

		/**
		 * A ALTURA BRUTA dos montes na coluna (o maior de todos, sem a máscara): o chão da faixa larga deixa a coluna do monte para ele (sem
		 * ler o Plano.monte, que lê o núcleo: nenhum ciclo).
		 */
		private double alturaBruta(int x, int z) {
			double h = 0;
			for (int[] b : this.montesPorQuadro.getOrDefault(chave(Math.floorDiv(x, 16), Math.floorDiv(z, 16)), List.of())) {
				if (x < b[0] || x > b[2] || z < b[1] || z > b[3]) {
					continue;
				}
				h = Math.max(h, this.montes.get(b[4]).altura(x + 0.5, z + 0.5));
			}
			return h;
		}

		/** O índice dos montes por quadrado de 16: {x0, z0, x1, z1, o índice na lista}, em ordem. */
		private final Map<Long, List<int[]>> montesPorQuadro = new HashMap<>();

		/**
		 * O RASGO DA ASA no bloco (x, y, z) (ASA_ARRANCA; a catástrofe, 11/10/2026: a asa arranca pedaços de andar, e não a fenda fina): em volta
		 * do plano da asa (o meio dela em cada l), a meia altura de RASGO_NA_RAIZ na raiz a RASGO_NA_PONTA na ponta, mais a espessura da asa e o
		 * dente de ± 1 de cada coluna, onde a asa daquele lado ainda estava (o estado no τ dela, até a parada). A casca (o concreto cai, o aço
		 * fica); FORA longe da asa.
		 */
		private Parte rasgoDaAsa(int x, int y, int z) {
			Caminho k = this.caminho;
			Medidas m = this.sorteio.medidas;
			Variante va = this.sorteio.variante;
			double limite = k.jeito == Jeito.MERGULHO ? k.voo : this.parada;
			double inteira = this.sorteio.meia();
			double dente = 2 * h01(this.semente, x, z, R_FAIXA + 16) - 1;
			for (int seg = 0; seg < 2; seg++) {
				double[] slh = seg == 0 ? k.noVoo(x + 0.5, y + 0.5, z + 0.5, 0) : k.noDeslize(x + 0.5, y + 0.5, z + 0.5, m.raio(), 0);
				if (slh == null) {
					continue;
				}
				double a = Math.abs(slh[1]);
				int lado = slh[1] < 0 ? -1 : 1;
				double tau = slh[0] + va.asa();
				if (tau > limite || a < m.inicioDaAsa() || a > this.estado(tau).meia(lado)) {
					continue;
				}
				double fracao = Math.min(1, a / Math.max(1, inteira));
				double meiaAltura = FaixaDoAviao.meiaEspessura(m, va, a) + RASGO_NA_RAIZ + (RASGO_NA_PONTA - RASGO_NA_RAIZ) * fracao + dente;
				if (Math.abs(slh[2] - FaixaDoAviao.meioDaAsa(m, va, a)) <= meiaAltura) {
					return Parte.CASCA;
				}
			}
			return Parte.FORA;
		}

		/**
		 * A CAMA DA CAUDA DE PÉ (CAMA_DA_CAUDA): nas frações CAMA_NO_DESLIZE do deslize, do lado sorteado primeiro, o retângulo ao lado do sulco
		 * e dos riscos dos motores em que CAMA_QUE_SERVE das colunas ficam no chão da queda (podeCavar, longe das rodovias); o nível, a
		 * mediana das bases delas. Null sem lugar.
		 */
		private double[] camaDaCauda(Cidade c, Sorteio s, Caminho k) {
			double dS = this.parada - k.voo;
			Variante va = s.variante;
			double meiaComprida = va.comprimentoDaCauda() / 2 + FOLGA_DA_CAMA;
			double meiaLarga = va.meiaDaCauda() + FOLGA_DA_CAMA;
			if (dS < 2 * meiaComprida + 4) {
				return null;
			}
			double dentro = Math.max(this.larguraDoSulco / 2 + 1.5, s.medidas.motorLado() + 1.5);
			int primeiro = c.dado(2, C_FAIXA) < 0.5 ? -1 : 1;
			for (double fracao : CAMA_NO_DESLIZE) {
				double a = Math.max(meiaComprida + 2, fracao * dS);
				for (int sinal : new int[] {primeiro, -primeiro}) {
					double l = sinal * (dentro + meiaLarga);
					double[] centro = this.daFaixa(a, l);
					double[] cama = {centro[0], centro[1], k.sx, k.sz, meiaComprida, meiaLarga, 0};
					List<Integer> bases = new ArrayList<>();
					int total = 0;
					int r = (int) Math.ceil(Math.sqrt(meiaComprida * meiaComprida + meiaLarga * meiaLarga)) + 1;
					for (int x = (int) Math.floor(centro[0]) - r; x <= (int) Math.floor(centro[0]) + r; x++) {
						for (int z = (int) Math.floor(centro[1]) - r; z <= (int) Math.floor(centro[1]) + r; z++) {
							if (foraDoRetangulo(cama, x + 0.5, z + 0.5) > 0) {
								continue;
							}
							total++;
							if (this.podeCavar(x, z) && !c.naRodovia(x, z) && !this.pertoDoTunel(x, z)) {
								bases.add(this.base(x, z));
							}
						}
					}
					if (total > 0 && bases.size() >= CAMA_QUE_SERVE * total) {
						Collections.sort(bases);
						cama[6] = bases.get(bases.size() / 2);
						return cama;
					}
				}
			}
			return null;
		}

		/** Quanto (px, pz) fica fora do retângulo {x, z, rumo x, z, meia comprida, meia larga} (0 ou menos, dentro). */
		static double foraDoRetangulo(double[] r, double px, double pz) {
			double dx = px - r[0];
			double dz = pz - r[1];
			return Math.max(Math.abs(dx * r[2] + dz * r[3]) - r[4], Math.abs(-dx * r[3] + dz * r[2]) - r[5]);
		}

		/** Quanto (px, pz) fica fora da cama da cauda (+infinito sem ela). */
		private double foraDaCama(double px, double pz) {
			return this.cama == null ? Double.POSITIVE_INFINITY : foraDoRetangulo(this.cama, px, pz);
		}

		/** A CAMA DA CAUDA DE PÉ (a catástrofe: o mod Carros tenta a cauda de pé nela primeiro): {x, z, rumo x, z, meia comprida, meia larga, nível}, ou null. */
		public double[] camaDaCauda() {
			return this.cama == null ? null : this.cama.clone();
		}

		// ======================================================================= o fogo (com as chamas espalhadas)
		/** As CHAMAS: o fogo do tonel primeiro (sem fogo, nenhuma) e as espalhadas, {x, z, raio}. */
		public List<double[]> chamas() {
			if (!this.fogo.tem()) {
				return List.of();
			}
			List<double[]> l = new ArrayList<>(this.chamas.size() + 1);
			l.add(new double[] {this.fogo.x(), this.fogo.z(), this.fogo.raio()});
			for (double[] ch : this.chamas) {
				l.add(ch.clone());
			}
			return l;
		}

		/**
		 * Os ALCANCES do fogo, chama a chama ({x, z, o alcance}: o raio vezes a beira mais larga; o fogo do tonel primeiro, com o mesmo
		 * alcanceDoFogo de antes): onde o noFogo ainda pode valer. A parte c acha o tom da pista de cada rua por eles.
		 */
		public List<double[]> alcancesDoFogo() {
			List<double[]> l = this.chamas();
			for (double[] ch : l) {
				ch[2] = ch[2] * BEIRA_DO_FOGO[1];
			}
			return l;
		}

		/**
		 * O RISCO da coluna (x, z) no chão da faixa larga (de 0 a 1): o ruído alongado no rumo da linha (ESCALA_DO_RISCO ao longo e de lado),
		 * um por 'fio' (0 as valetas, 1 a laje solta, 2 o concreto rachado do lote, 3 o entulho derramado na rua): as marcas dos pedaços
		 * arrastados ficam em riscos, nunca em manchas redondas.
		 */
		public double riscoDaFaixa(int x, int z, long fio) {
			double[] al = this.naFaixa(x + 0.5, z + 0.5);
			return mancha(this.semente, al[0] / ESCALA_DO_RISCO[0], al[1] / ESCALA_DO_RISCO[1], R_FAIXA, fio);
		}

		/** A coluna do chão da faixa larga na rua com o ENTULHO derramado em cima (o risco 3 acima de ENTULHO_NA_RUA)? */
		public boolean entulhoNaRua(int x, int z) {
			return this.riscoDaFaixa(x, z, 3) > ENTULHO_NA_RUA;
		}

		/** A coluna do chão da faixa larga no lote arrasado com o CONCRETO RACHADO (o risco 2 acima de CONCRETO_DA_FAIXA; senão, o entulho)? */
		public boolean concretoNoLote(int x, int z) {
			return this.riscoDaFaixa(x, z, 2) > CONCRETO_DA_FAIXA;
		}

		/** A coluna fica numa das chamas espalhadas (a beira pelo ruído, de 0,7 a 1,25 do raio)? */
		private boolean nasChamas(int x, int z) {
			for (double[] ch : this.chamas) {
				double dx = x + 0.5 - ch[0];
				double dz = z + 0.5 - ch[1];
				double d2 = dx * dx + dz * dz;
				double r = ch[2] * BEIRA_DO_FOGO[1];
				if (d2 > r * r) {
					continue;
				}
				double beira = ch[2] * entre(BEIRA_DO_FOGO, mancha(this.semente, x / ESCALA_DA_CHAMA, z / ESCALA_DA_CHAMA, C_CHAMAS, 7));
				if (d2 <= beira * beira) {
					return true;
				}
			}
			return false;
		}

		/**
		 * O FOGO EM (x, z): a menor distância a uma chama sobre o raio dela (o fogo do tonel e as espalhadas; 0 no centro, 1 na beira);
		 * +infinito sem fogo. A parte b sobe as plumas pela chama mais perto (a chance de 90% no centro a 20% na beira).
		 */
		public double fogoEm(double x, double z) {
			double melhor = Double.POSITIVE_INFINITY;
			for (double[] ch : this.chamas()) {
				double dx = x - ch[0];
				double dz = z - ch[1];
				melhor = Math.min(melhor, Math.sqrt(dx * dx + dz * dz) / Math.max(1, ch[2]));
			}
			return melhor;
		}

		// ======================================================================================= a API: o resumo
		public Povoado metropole() {
			return this.metropole;
		}

		public long semente() {
			return this.semente;
		}

		/**
		 * Nenhum lugar serviu em nenhum jeito (um defeito que a contagem mostra: a meta é nunca). O plano sem lugar não sai pelo queda() da
		 * planta (null: a planta é a de antes), só pelo quedaSorteada() das medidas; dele, só o resumo responde (semLugar, recusas, motivos,
		 * jeito, jeitoSorteado, familia, medidas, variante, doAeroporto, metropole, semente).
		 */
		public boolean semLugar() {
			return this.semLugar;
		}

		public Jeito jeito() {
			return this.caminho == null ? this.sorteio.jeito : this.caminho.jeito;
		}

		/** O jeito sorteado (o caminho pode ter vindo de outro, se o sorteado não achou lugar). */
		public Jeito jeitoSorteado() {
			return this.sorteio.jeito;
		}

		/** A família (o id do mod Carros) e a variante (os tonéis, a envergadura). */
		public String familia() {
			return this.sorteio.medidas.porte();
		}

		public Medidas medidas() {
			return this.sorteio.medidas;
		}

		public Variante variante() {
			return this.sorteio.variante;
		}

		public boolean doAeroporto() {
			return this.sorteio.doAeroporto;
		}

		/** A cidade lida pelo plano (os testes e a prévia: o índice dos lotes, as ruas, o metrô). */
		Cidade cidade() {
			return this.cidade;
		}

		/** A silhueta foi sorteada (a chance SILHUETA; ela só fica se houver o rasgo elegível). */
		public boolean silhuetaSorteada() {
			return this.sorteio.silhueta;
		}

		/** A asa de um lado quebrou no ar antes do rasgo da silhueta (sem um rasgo elegível com uma asa só quebrada). */
		public boolean quebraDaSilhueta() {
			return this.quebraDaSilhueta;
		}

		public Lugar lugar() {
			return this.caminho == null ? null : this.caminho.lugar;
		}

		/** A tentativa que achou (dentro do jeito: de 0 a TENTATIVAS − 1) e quantos jeitos foram tentados. */
		public int tentativa() {
			return this.caminho == null ? -1 : this.caminho.tentativa % 1000;
		}

		public int jeitosTentados() {
			return this.jeitosTentados;
		}

		public List<Recusa> recusas() {
			return this.recusas;
		}

		/** Os motivos das recusas, contados. */
		public Map<String, Integer> motivos() {
			Map<String, Integer> m = new TreeMap<>();
			for (Recusa r : this.recusas) {
				m.merge(r.motivo(), 1, Integer::sum);
			}
			return m;
		}

		// ======================================================================================= a API: a linha
		/** E, a entrada: {x, y, z} do eixo. */
		public double[] entrada() {
			return new double[] {this.caminho.ex, this.caminho.ey, this.caminho.ez};
		}

		/** T, o toque no chão: {x, y, z} do eixo. */
		public double[] toque() {
			return new double[] {this.caminho.tx, this.caminho.ty, this.caminho.tz};
		}

		/** D, o destroço principal planejado: {x, z}. */
		public double[] planejado() {
			return new double[] {this.caminho.dx, this.caminho.dz};
		}

		/** S, onde o nariz parou: {x, y, z} do eixo. */
		public double[] parada() {
			double[] p = this.caminho.ponto(this.parada);
			return new double[] {p[0], this.caminho.eixo(this.parada, this.sorteio.medidas.raio()), p[1]};
		}

		/** s de S, de T e de D (a distância horizontal desde E). */
		public double sParada() {
			return this.parada;
		}

		public double sToque() {
			return this.caminho.voo;
		}

		public double sPlanejado() {
			return this.caminho.fim();
		}

		public Parada ondeParou() {
			return this.ondeParou;
		}

		/** O rumo do voo e o do deslize ({x, z}, unitários; na avenida, a linha dobra em T). */
		public double[] rumoDoVoo() {
			return new double[] {this.caminho.fx, this.caminho.fz};
		}

		public double[] rumoDoDeslize() {
			return new double[] {this.caminho.sx, this.caminho.sz};
		}

		/** A descida (rad) e a rolagem sorteada (rad; positiva: a asa direita para baixo; vai a 0 antes de T). */
		public double descida() {
			return this.caminho.alfa;
		}

		public double rolagem() {
			return this.caminho.rolagem;
		}

		public double rolagem(double s) {
			return this.caminho.rolagem(s);
		}

		/** O ponto {x, y, z} do eixo da fuselagem em s. */
		public double[] eixo(double s) {
			double[] p = this.caminho.ponto(s);
			return new double[] {p[0], this.caminho.eixo(s, this.sorteio.medidas.raio()), p[1]};
		}

		/** O estado da silhueta com o nariz em τ (as quebras e os motores de antes de τ). */
		public Estado estado(double tau) {
			Estado e = FaixaDoAviao.inteiro(this.sorteio.variante);
			for (Mudanca m : this.mudancas) {
				if (m.tau() < tau) {
					e = m.estado();
				}
			}
			return e;
		}

		/** As mudanças do estado da silhueta, em ordem de τ: {τ, a meia esquerda, a direita, o motor esquerdo, o direito}. */
		public List<double[]> mudancas() {
			List<double[]> l = new ArrayList<>();
			for (Mudanca m : this.mudancas) {
				Estado e = m.estado();
				l.add(new double[] {m.tau(), e.meiaEsquerda(), e.meiaDireita(), e.motorEsquerdo() ? 1 : 0, e.motorDireito() ? 1 : 0});
			}
			return l;
		}

		/**
		 * O GOLPE DA SILHUETA ARRASTADA no bloco (x, y, z) do mundo (o meio dele): cada lâmina no τ dela (o nariz até S), com o estado de antes
		 * dele; a mais forte (o miolo antes da casca). É a mesma conta da varredura (o golpe que o Arquiteto aplica no prédio: a parte b).
		 */
		public Golpe faixa(int x, int y, int z) {
			Caminho k = this.caminho;
			Medidas m = this.sorteio.medidas;
			Variante va = this.sorteio.variante;
			double[] atras = {0, va.motor(), va.asa(), va.deriva()};
			Golpe melhor = Golpe.NADA;
			for (int seg = 0; seg < 2; seg++) {
				double[] slh = seg == 0 ? k.noVoo(x + 0.5, y + 0.5, z + 0.5, 0) : k.noDeslize(x + 0.5, y + 0.5, z + 0.5, m.raio(), 0);
				if (slh == null) {
					continue;
				}
				Golpe g = this.golpe(m, va, slh, atras);
				if (g.parte().ordinal() > melhor.parte().ordinal()) {
					melhor = g;
				}
			}
			return melhor;
		}

		private Golpe golpe(Medidas m, Variante va, double[] slh, double[] atras) {
			double s = slh[0];
			double l = slh[1];
			double h = slh[2];
			double limite = this.caminho.jeito == Jeito.MERGULHO ? this.caminho.voo : this.parada;
			Golpe melhor = Golpe.NADA;
			double rf = Math.sqrt(l * l + h * h);
			if (rf <= m.raio() + 1 && s <= limite) {
				melhor = new Golpe(Lamina.FUSELAGEM, 0, rf <= m.raio() ? Parte.MIOLO : Parte.CASCA);
				if (melhor.parte() == Parte.MIOLO) {
					return melhor;
				}
			}
			for (int lado = -1; lado <= 1; lado += 2) {
				double tau = s + atras[1];
				if (tau > limite || !this.estado(tau).motor(lado)) {
					continue;
				}
				double dl = l - lado * m.motorLado();
				double dh = h - m.motorAltura();
				double rm = Math.sqrt(dl * dl + dh * dh);
				if (rm <= m.motorRaio()) {
					return new Golpe(Lamina.MOTOR, lado, Parte.MIOLO);
				}
				if (rm <= m.motorRaio() + 1 && melhor.parte() == Parte.FORA) {
					melhor = new Golpe(Lamina.MOTOR, lado, Parte.CASCA);
				}
			}
			if (melhor.toca()) {
				return melhor;
			}
			int lado = l < 0 ? -1 : 1;
			double a = Math.abs(l);
			double tauAsa = s + atras[2];
			if (tauAsa <= limite && a <= this.estado(tauAsa).meia(lado) && a >= m.inicioDaAsa()
					&& Math.abs(h - FaixaDoAviao.meioDaAsa(m, va, a)) <= FaixaDoAviao.meiaEspessura(m, va, a)) {
				return new Golpe(Lamina.ASA, lado, Parte.CASCA);
			}
			if (s + atras[3] <= limite && a <= FaixaDoAviao.MEIA_DERIVA && h >= m.raio() && h <= m.topoDaDeriva()) {
				return new Golpe(Lamina.DERIVA, 0, Parte.CASCA);
			}
			return Golpe.NADA;
		}

		// ======================================================================================= a API: os prédios
		/** Os cortes (as classes de cada prédio tocado, o sopro inclusive), em ordem de τ (o sopro no fim). */
		public List<Corte> cortes() {
			return Collections.unmodifiableList(this.cortes);
		}

		/** O corte do prédio (pela semente), ou null: o prédio não foi tocado. */
		public Corte corte(Predio p) {
			return this.porSemente.get(p.semente());
		}

		public Corte corte(long semente) {
			return this.porSemente.get(semente);
		}

		/**
		 * Os estados trocados pelo degradê: a semente → {o de antes, o novo, 1 se o prédio foi tocado pelo caminho planejado (× TOCADO) ou 0
		 * (o vizinho), a distância à beira do rasgo sobre o raio do bairro (0 no tocado)}.
		 */
		public Map<Long, double[]> estadosTrocados() {
			return this.estadosTrocados;
		}

		/**
		 * O que o corte do prédio faz no bloco (x, y, z) do mundo (a parte b aplica no desenho, depois do estragar e antes do desabar): a
		 * silhueta arrastada (faixa) e, pela classe, o alto cortado (tudo acima do fundo da faixa, dentro da largura dela), o arrasado (a faixa
		 * da fuselagem mais 3 a 6 de cada lado, até o piso), o arrasado da asa (o E sem armação: o lote inteiro do fundo da fenda para cima),
		 * o arrasado do mergulho (o disco em volta da cratera) e os estilhaços.
		 */
		public Parte em(Corte co, int x, int y, int z) {
			Predio p = co.predio();
			if (!p.contem(x, z) || y <= p.piso() || co.classe() == Classe.SOPRO) {
				return Parte.FORA;
			}
			Caminho k = this.caminho;
			Medidas m = this.sorteio.medidas;
			Parte parte = this.faixa(x, y, z).parte();
			if (parte == Parte.MIOLO) {
				return parte;
			}
			if (co.classe() == Classe.ALTO_CORTADO) {
				double[] slh = k.noVoo(x + 0.5, y + 0.5, z + 0.5, 0);
				if (slh != null && slh[0] <= Math.min(k.voo, this.parada)) {
					double fundo = this.fundoEm(slh);
					if (!Double.isNaN(fundo) && slh[2] >= fundo) {
						return Math.abs(slh[1]) <= m.raio() + 1 ? Parte.MIOLO : Parte.CASCA;
					}
				}
			}
			if (co.classe() == Classe.ARRASADO) {
				// o arrasado da asa (o E sem armação, a crítica, 1): o que a fenda separou cai, o lote inteiro do fundo dela para cima
				if (co.separado() && y >= co.fundo()) {
					return Parte.MIOLO;
				}
				// o arrasado da FAIXA LARGA (a catástrofe, 11/10/2026): o impacto, a asa no deslize, o disco irregular, o miolo do leque
				if (co.pelaFaixa() && this.foraDoArrasado(p, x + 0.5, z + 0.5) <= 0) {
					return Parte.MIOLO;
				}
				if (k.jeito == Jeito.MERGULHO) {
					double dx = x + 0.5 - k.dx;
					double dz = z + 0.5 - k.dz;
					if (!this.faixaLarga && Math.sqrt(dx * dx + dz * dz) <= this.sorteio.cratera + this.sorteio.arrasadoDoMergulho) {
						return Parte.MIOLO;
					}
				} else {
					double[] slh = k.noDeslize(x + 0.5, y + 0.5, z + 0.5, m.raio(), 0);
					double[] voo = k.noVoo(x + 0.5, y + 0.5, z + 0.5, 0);
					if (slh != null && slh[0] <= this.parada && Math.abs(slh[1]) <= co.meiaDoArrasado()
							|| voo != null && voo[0] <= Math.min(k.voo, this.parada) && Math.abs(voo[1]) <= co.meiaDoArrasado()
									&& voo[2] >= this.fundoEm(new double[] {voo[0], 0, voo[2]}) - ARRASA_ATE) {
						return Parte.MIOLO;
					}
				}
			}
			for (double[] e : this.estilhacos) {
				double dx = x + 0.5 - e[0];
				double dy = y + 0.5 - e[1];
				double dz = z + 0.5 - e[2];
				if (dx * dx + dy * dy + dz * dz <= e[3] * e[3]) {
					return Parte.MIOLO;
				}
			}
			// a ASA ARRANCA pedaços de andar (a catástrofe): no prédio só da asa (E), em volta da fenda fina, o rasgo de até um andar de cada lado
			// (a casca). ⛑ No rasgo (C), no alto cortado (B) e no arrasado (D), o rasgo largo derrubava os andares de cima do rasgo (de 81 para
			// 56% de pé: a crítica, 1), deixava paredes sozinhas no alto cortado e o degrau ao lado do arrasado (o CorteDaQuedaTest)
			if (parte == Parte.FORA && co.classe() == Classe.SO_A_ASA && this.cidade.regras.liga(Regra.ASA_ARRANCA)) {
				return this.rasgoDaAsa(x, y, z);
			}
			return parte;
		}

		/** O fundo da silhueta no lado l do ponto {s, l, h} do voo, com o estado de lá (NaN onde nenhuma lâmina passa). */
		private double fundoEm(double[] slh) {
			Medidas m = this.sorteio.medidas;
			double tau = Math.abs(slh[1]) <= m.raio() + 1 ? slh[0] : slh[0] + this.sorteio.variante.asa();
			return FaixaDoAviao.fundoEm(m, this.sorteio.variante, this.estado(tau), slh[1]);
		}

		/**
		 * O ponto do mundo (x, y, z) no plano de través da linha (M4A2h-b, 10/10/2026: a parte b mede ali a distância do vidro à faixa e o lado
		 * da fenda do arrasado; a menor extensão da API): {s, l, h} no VOO (o segmento 0: s de E, l para a direita, h para cima, desfeita a
		 * rolagem) ou no DESLIZE (o segmento 1: h a partir do eixo no chão), ou null fora do segmento (com 'folga' blocos além das pontas). É a
		 * mesma conta do faixa(...).
		 */
		double[] noPlanoDeTraves(int segmento, double x, double y, double z, double folga) {
			return segmento == 0 ? this.caminho.noVoo(x, y, z, folga) : this.caminho.noDeslize(x, y, z, this.sorteio.medidas.raio(), folga);
		}

		/** Os estilhaços do mergulho: {x, y, z, raio}. */
		public List<double[]> estilhacos() {
			return Collections.unmodifiableList(this.estilhacos);
		}

		// ======================================================================================= a API: o chão
		/** O NÚCLEO: a coluna que o chão da queda reescreve (o sulco com a beira, a bacia, a cratera, os riscos, a terra empurrada)? */
		public boolean nucleo(int x, int z) {
			return this.marcaPelaConta(x, z) != null;
		}

		/** A marca da coluna do núcleo, ou null (fora do núcleo). */
		public Marca marca(int x, int z) {
			return this.marcaPelaConta(x, z);
		}

		/**
		 * A base da coluna: o asfalto (o y do bloco da pista) na rua, o piso do lote (o y do chão do prédio: a Construcao aplaina o lote nele, e o
		 * arrasado o deixa) dentro de um lote, o chão da planta fora deles. ⛑ 10/10/2026, a parte c: dentro do lote era o chão da planta, que
		 * fica de 3 abaixo a 3 acima do piso (medido: 14% das colunas do núcleo nos lotes a 2 ou mais dele, nas 61 primeiras quedas do mundo 11),
		 * e a beira do núcleo saía um degrau de até 4 no chão do lote arrasado (o ObrasDaQuedaTest, o limiar).
		 */
		public int base(int x, int z) {
			Predio lote = this.cidade.regras.liga(Regra.PISO_DO_LOTE) ? this.cidade.loteEm(x, z) : null;
			if (lote != null) {
				return lote.piso();
			}
			boolean rua = this.cidade.rua(x, z);
			if (rua && this.cidade.regras.liga(Regra.ASFALTO_DA_RUA)) {
				int asfalto = this.cidade.asfalto(x, z);
				if (asfalto != Integer.MIN_VALUE) {
					return asfalto;
				}
			}
			return this.cidade.planta.chaoDaPlanta(x, z) - (rua ? 1 : 0);
		}

		/** O TOPO da coluna do núcleo (o y do bloco de cima): a base mais a marca; fora do núcleo, Integer.MIN_VALUE. */
		public int topo(int x, int z) {
			Marca mk = this.marcaPelaConta(x, z);
			return mk == null ? Integer.MIN_VALUE : this.base(x, z) + mk.delta();
		}

		/**
		 * A LAJE SOLTA DA BEIRA (LAJE_NA_BEIRA; a integração, 10/10/2026): a coluna do núcleo tem, em cima do topo, a laje de asfalto rachado
		 * solta? Só na beira, onde o topo fica no ASFALTO RACHADO: a PISTA da rua (a faixa do Leito, a mesma regra da parte c para o material
		 * do topo), sem a terra jogada (a marca 0) e sem a marca queimada (o topo queimado é o concreto queimado, e não há laje queimada); na
		 * fração sorteada da queda, pelo ruído da coluna (o segundo, à parte do da beira). A parte c escreve a laje no y topo + 1; o mod
		 * Carros conta o chão meio bloco acima do topo. ⛑ A revisão da integração (11/10/2026): só com a rua da marca, a sonda achou 63% das
		 * lajes fora do asfalto (na calçada esmagada 180, no concreto queimado 176, no chão 7, de 577 nas 60 primeiras quedas).
		 */
		public boolean lajeSolta(int x, int z) {
			Marca mk = this.marcaPelaConta(x, z);
			Regras r = this.cidade.regras;
			if (mk != null && mk.leque() && this.cama != null && this.foraDaCama(x + 0.5, z + 0.5) <= 0) {
				// a cama da cauda de pé fica sem a laje solta
				return false;
			}
			if (mk != null && mk.leque()) {
				// o CHÃO DA FAIXA LARGA (a catástrofe, 11/10/2026): o asfalto arrancado em placas, nas manchas da pista (sem a terra, a valeta, o
				// morrinho e o queimado)
				return r.liga(Regra.LAJE_SOLTA) && mk.rua() && !mk.revirada() && mk.delta() == 0 && !mk.queimado() && this.cidade.pista(x, z)
						&& !this.entulhoNaRua(x, z) && this.riscoDaFaixa(x, z, 1) > LAJE_DA_FAIXA;
			}
			boolean naPista = r.liga(Regra.LAJE_NA_PISTA);
			if (mk == null || !mk.beira() || !mk.rua() || mk.revirada() || mk.delta() != 0 || naPista && mk.queimado() || !r.liga(Regra.LAJE_SOLTA)) {
				return false;
			}
			return this.cidade.povoados.dado(this.semente ^ chave(x, z) * 0x632BE59BD9B4E019L, 1, R_MARCA) < this.sorteio.lajeNaBeira
					&& (!naPista || this.cidade.pista(x, z));
		}

		/** A coluna pode ser do chão da queda (a máscara do longe de quê e dos lotes: a crítica, 2)? */
		private boolean podeCavar(int x, int z) {
			Cidade c = this.cidade;
			Regras r = c.regras;
			if (r.liga(Regra.BORDA) && c.doCentro(x + 0.5, z + 0.5) > c.raio - BORDA) {
				return false;
			}
			if (r.liga(Regra.PRACA) && c.naPraca(x + 0.5, z + 0.5)) {
				return false;
			}
			if (r.liga(Regra.RESERVAS) && this.emReserva(x, z)) {
				return false;
			}
			if (r.liga(Regra.ESTACOES)) {
				for (int[] e : c.estacoes) {
					if (x >= e[0] - ESTACAO && x <= e[2] + ESTACAO && z >= e[1] - ESTACAO && z <= e[3] + ESTACAO) {
						return false;
					}
				}
			}
			Predio lote = c.loteEm(x, z);
			if (lote != null) {
				Corte co = this.porSemente.get(lote.semente());
				if (co == null || co.classe() != Classe.ARRASADO) {
					return false;
				}
				// só na zona do arrasado do lote
				return this.naZonaDoArrasado(co, x, z);
			}
			return true;
		}

		private boolean emReserva(int x, int z) {
			return this.cidade.emReserva(x, z);
		}

		private boolean naZonaDoArrasado(Corte co, int x, int z) {
			Caminho k = this.caminho;
			// a zona da FAIXA LARGA no lote arrasado por ela (a catástrofe, 11/10/2026: a mesma do Plano.em)
			if (co.pelaFaixa() && this.foraDoArrasado(co.predio(), x + 0.5, z + 0.5) <= 0) {
				return true;
			}
			if (k.jeito == Jeito.MERGULHO) {
				double dx = x + 0.5 - k.dx;
				double dz = z + 0.5 - k.dz;
				return !this.faixaLarga && Math.sqrt(dx * dx + dz * dz) <= this.sorteio.cratera + this.sorteio.arrasadoDoMergulho;
			}
			// até a coluna do nariz (o meio dela passa de S por até ~0,7 bloco; a revisão, 10/10/2026: a coluna de S = D, no fim do deslize,
			// ficava fora do arrasado do lote e não era lugar de peça)
			double[] slh = k.noDeslize(x + 0.5, 0, z + 0.5, this.sorteio.medidas.raio(), 1);
			if (slh != null && slh[0] <= this.parada + 1 && Math.abs(slh[1]) <= co.meiaDoArrasado()) {
				return true;
			}
			double[] voo = k.voo2d(x + 0.5, z + 0.5);
			return voo[0] >= k.voo - 4 && voo[0] <= k.voo + 0.5 && Math.abs(voo[1]) <= co.meiaDoArrasado();
		}

		/** A marca da coluna (a conta, sem o índice), ou null fora do núcleo. */
		Marca marcaPelaConta(int x, int z) {
			Caminho k = this.caminho;
			if (k == null) {
				return null;
			}
			Sorteio s = this.sorteio;
			double px = x + 0.5;
			double pz = z + 0.5;
			int delta = 0;
			boolean no = false;
			boolean revirada = false;
			boolean beira = false;
			boolean queimado = false;
			double ruido = this.ruido(x, z);
			if (k.jeito == Jeito.MERGULHO) {
				double dx = px - k.dx;
				double dz = pz - k.dz;
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d <= s.cratera) {
					no = true;
					revirada = true;
					delta = -(int) Math.round(s.fundoDaCratera * (1 - (d / s.cratera) * (d / s.cratera)));
				} else if (d <= s.cratera + BEIRA_DA_CRATERA) {
					no = true;
					revirada = true;
					beira = true;
					delta = ruido < 0.5 ? 1 : 2;
				}
			} else {
				double raio = s.medidas.raio();
				double[] slh = k.noDeslize(px, 0, pz, raio, 1);
				double meiaSulco = this.larguraDoSulco / 2;
				if (slh != null && (slh[0] < k.voo || slh[0] > this.fimDoSulco) && slh[0] >= k.voo - 1 && slh[0] <= this.fimDoSulco + 1
						&& Math.abs(slh[1]) <= meiaSulco + 1 && this.cidade.regras.liga(Regra.PONTAS_DO_SULCO)) {
					// as PONTAS do sulco fechadas pela beira (⛑ 10/10/2026, a parte c: a beira só corria dos lados, e o fundo de 2 do começo e do
					// fim do sulco encostava direto no chão de fora; no canteiro da avenida, o degrau de 3 a 4: o ObrasDaQuedaTest, o limiar)
					no = true;
					beira = true;
					revirada = ruido < 0.7;
					delta = revirada ? 1 : 0;
				} else if (slh != null && slh[0] >= k.voo && slh[0] <= this.fimDoSulco) {
					double a = Math.abs(slh[1]);
					if (a <= meiaSulco) {
						no = true;
						revirada = true;
						delta = -(int) s.fundoDoSulco;
					} else if (a <= meiaSulco + 1) {
						no = true;
						beira = true;
						revirada = ruido < 0.7;
						delta = revirada ? 1 : 0;
					}
					// o rastro do combustível (D 6)
					double u = (slh[0] - k.voo) / Math.max(1, this.fimDoSulco - k.voo);
					for (double[] r : s.rastro) {
						double ini = r[0] * 0.8;
						double comp = r[1] / Math.max(1, this.fimDoSulco - k.voo);
						if (u >= ini && u <= ini + comp && a <= meiaSulco + 1) {
							queimado = true;
						}
					}
				}
				// os riscos dos motores (2 de largura, 1 de fundo)
				for (double[] ri : this.riscos) {
					if (slh != null && slh[0] >= ri[0] && slh[0] <= ri[1] && Math.abs(slh[1] - ri[2] * s.medidas.motorLado()) <= 1) {
						if (!no) {
							no = true;
							revirada = true;
							delta = -1;
						}
					}
				}
				// o risco da ponta da asa: 1 × 1, de 8 a 25 antes de T, do lado da asa de baixo
				if (this.ladoDoRisco != 0) {
					double[] voo = k.voo2d(px, pz);
					if (voo[0] >= k.voo - s.riscoAntes && voo[0] <= k.voo
							&& Math.abs(voo[1] - this.ladoDoRisco * Math.min(s.meia(), this.estado(voo[0] + s.variante.asa())
									.meia(this.ladoDoRisco))) <= 0.5 && !no) {
						no = true;
						revirada = true;
						delta = -1;
					}
				}
				// a bacia em T
				if (this.centroDaBacia != null) {
					double dx = px - this.centroDaBacia[0];
					double dz = pz - this.centroDaBacia[1];
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d <= s.bacia) {
						int fundo = -(int) Math.round(s.fundoDaBacia * (1 - (d / s.bacia) * (d / s.bacia)));
						if (!no || fundo < delta) {
							delta = Math.min(no ? delta : 0, fundo);
						}
						no = true;
						revirada = true;
					}
				}
				// a terra empurrada na frente do nariz
				if (this.terra != null) {
					double dx = px - this.terra[0];
					double dz = pz - this.terra[1];
					double d = Math.sqrt(dx * dx + dz * dz);
					if (d <= 3) {
						int alto = (int) Math.round(s.alturaDaTerra * (1 - d / 3.5));
						if (!no || alto > delta) {
							delta = Math.max(no ? delta : 0, alto);
						}
						no = true;
						revirada = true;
					}
				}
			}
			boolean leque = false;
			if (!no && this.cama != null && this.foraDaCama(px, pz) <= 0 && !this.cidade.naRodovia(x, z)) {
				// a CAMA DA CAUDA DE PÉ (a catástrofe): o chão raspado plano no nível dela, o degrau de até 2 (vence o monte: a coluna é do núcleo)
				no = true;
				leque = true;
				delta = Math.max(-2, Math.min(2, (int) this.cama[6] - this.base(x, z)));
			}
			if (!no && this.faixaLarga) {
				// O CHÃO DA FAIXA LARGA (a catástrofe, 11/10/2026): o impacto, a asa no deslize e o leque (no mergulho, o disco e o leque à frente),
				// na rua e na zona do arrasado dos lotes (o podeCavar, abaixo), longe das rodovias que chegam; a coluna do monte fica para ele
				double fora = this.foraDaFaixa(px, pz);
				if (fora <= 0 && this.alturaBruta(x, z) < 0.5 && !this.cidade.naRodovia(x, z)) {
					no = true;
					leque = true;
					if (fora > -BEIRA_DA_FAIXA) {
						// a beira: sem cavar e sem a terra (nenhum degrau novo contra o chão de fora: o chão de antes rachado)
						beira = true;
					} else {
						double[] al = this.naFaixa(px, pz);
						// a valeta longe da terra empurrada e da bacia (o degrau entre elas passaria de 2)
						boolean livre = (this.terra == null || StrictMath.hypot(px - this.terra[0], pz - this.terra[1]) > 6)
								&& (this.centroDaBacia == null || StrictMath.hypot(px - this.centroDaBacia[0], pz - this.centroDaBacia[1]) > s.bacia + 2);
						boolean noImpacto = k.jeito != Jeito.MERGULHO && al[0] >= this.impacto[0] && al[0] <= this.impacto[1];
						boolean riscoDaAsa = noImpacto
								&& Math.abs(Math.abs(al[1]) - LUGAR_DO_RISCO * this.meiaNoToque[al[1] < 0 ? 0 : 1]) <= RISCO_DA_ASA;
						boolean aoLadoDoSulco = k.jeito != Jeito.MERGULHO && al[0] >= 0 && al[0] <= this.fimDoSulco - k.voo
								&& Math.abs(al[1]) <= this.larguraDoSulco / 2 + 1 + TERRA_DO_SULCO;
						// nenhuma valeta perto dos túneis do metrô (a cratera e o que cava ficam a CRATERA_DO_METRO ou mais deles)
						livre &= !this.pertoDoTunel(x, z);
						// o CHÃO DO AVIÃO ao lado do sulco sem valeta (as seções do mod Carros deitam ao longo da linha: o chão mole as recusa)
						livre &= k.jeito == Jeito.MERGULHO || Math.abs(al[1]) > this.larguraDoSulco / 2 + 1 + TERRA_DO_SULCO + CHAO_DO_AVIAO;
						if (livre && (riscoDaAsa || this.riscoDaFaixa(x, z, 0) > VALETA)) {
							revirada = true;
							delta = -1;
						} else {
							revirada = aoLadoDoSulco && ruido < TERRA_JOGADA;
						}
					}
				}
			}
			if (!no || !this.podeCavar(x, z)) {
				return null;
			}
			// sobre a linha rasa do metrô (o teto do túnel a 2 ou mais abaixo do asfalto: doc 11, "As faixas"), nada cava mais que 1, o sulco, a
			// bacia ou os riscos (⛑ 10/10/2026, a parte c: só o sulco tinha a regra, e a bacia em T, de 1 a 2 de fundo, cavava 2 em cima do
			// túnel raso em 11 colunas das 61 primeiras quedas do mundo 11; a regra FUNDO_SOBRE_O_METRO desligada, só a prova do teste)
			if (delta < -1 && this.cidade.regras.liga(Regra.FUNDO_SOBRE_O_METRO) && this.sobreLinhaRasa(x, z)) {
				delta = -1;
			}
			queimado |= this.noFogo(x, z);
			return new Marca(delta, this.cidade.rua(x, z), revirada, beira, queimado, leque);
		}

		/** A coluna fica a menos de CRATERA_DO_METRO + 1 de um túnel do metrô (a caixa do túnel com o lado, ±TUNEL)? */
		private boolean pertoDoTunel(int x, int z) {
			double m = CRATERA_DO_METRO + 1;
			for (int[] t : this.cidade.tuneis) {
				if (x >= t[0] - m && x <= t[2] + m && z >= t[1] - m && z <= t[3] + m) {
					return true;
				}
			}
			return false;
		}

		/** A coluna fica em cima de uma linha rasa do metrô (o sulco ali com 1 de fundo: o teto do túnel fica 2 abaixo do asfalto)? */
		private boolean sobreLinhaRasa(int x, int z) {
			for (int[] t : this.cidade.tuneis) {
				if (t[4] == 1 && x >= t[0] - 1 && x <= t[2] + 1 && z >= t[1] - 1 && z <= t[3] + 1) {
					return true;
				}
			}
			return false;
		}

		/** O ruído da coluna (de 0 a 1), pela semente da queda. */
		double ruido(int x, int z) {
			return this.cidade.povoados.dado(this.semente ^ chave(x, z) * 0x632BE59BD9B4E019L, 0, R_MARCA);
		}

		// ======================================================================================= a API: os montes
		public List<Monte> montes() {
			return Collections.unmodifiableList(this.montes);
		}

		/**
		 * A ALTURA DO MONTE na coluna (x, z) (blocos, com fração; a parte c põe Math.round dela): a maior dos montes, com a máscara: nunca no
		 * núcleo, num lote intocado (só nos lotes golpeados: CO:489), na praça, nas reservas do metrô nem além do raio − 24.
		 */
		public double monte(int x, int z) {
			double h = this.alturaBruta(x, z);
			if (h <= 0 || !this.podeMonte(x, z, true)) {
				return 0;
			}
			return h;
		}

		/** O podeMonte; 'conferirMarca' falso quando quem chama já sabe que a coluna não é do núcleo (o zonaPelaConta: a marca, uma vez só). */
		private boolean podeMonte(int x, int z, boolean conferirMarca) {
			Cidade c = this.cidade;
			Regras r = c.regras;
			if (r.liga(Regra.BORDA) && c.doCentro(x + 0.5, z + 0.5) > c.raio - BORDA) {
				return false;
			}
			if (r.liga(Regra.PRACA) && c.naPraca(x + 0.5, z + 0.5)) {
				return false;
			}
			if (r.liga(Regra.RESERVAS) && this.emReserva(x, z)) {
				return false;
			}
			if (r.liga(Regra.RODOVIAS) && this.naRodovia(x, z)) {
				return false;
			}
			Predio lote = c.loteEm(x, z);
			if (lote != null) {
				Corte co = this.porSemente.get(lote.semente());
				if (co == null || !co.classe().golpe()) {
					return false;
				}
			}
			return !conferirMarca || this.marcaPelaConta(x, z) == null;
		}

		private boolean naRodovia(int x, int z) {
			return this.cidade.naRodovia(x, z);
		}

		// ======================================================================================= a API: as zonas e o mobiliário
		/** A zona da coluna (pelo índice). */
		public Zona zona(int x, int z) {
			NoChunk n = this.indice.get(chave(Math.floorDiv(x, 16), Math.floorDiv(z, 16)));
			return n == null ? Zona.FORA : n.zona(x, z);
		}

		/** A zona da coluna pela conta (sem o índice: o teste confere os dois). */
		public Zona zonaPelaConta(int x, int z) {
			if (this.caminho == null) {
				return Zona.FORA;
			}
			if (this.marcaPelaConta(x, z) != null) {
				return Zona.NUCLEO;
			}
			// o monte (a marca já conferida: nula)
			double h = this.alturaBruta(x, z);
			if (h > 0 && Math.round(h) >= 1 && this.podeMonte(x, z, false)) {
				return Zona.MONTE;
			}
			Caminho k = this.caminho;
			Sorteio s = this.sorteio;
			Medidas m = s.medidas;
			double px = x + 0.5;
			double pz = z + 0.5;
			int chao = this.cidade.chao(px, pz);
			// o voo baixo: a faixa da fuselagem com a barriga a até BAIXO acima da rua, antes de T; a asa baixa, a até BAIXO também
			{
				double[] v2 = k.voo2d(px, pz);
				double sv = v2[0];
				double lv = v2[1];
				if (sv >= 0 && sv <= Math.min(k.voo, this.parada)) {
					double barriga = k.eixo(sv, m.raio()) - m.raio();
					if (Math.abs(lv) <= m.raio() + 1 && barriga - chao <= BAIXO) {
						return Zona.VOO_BAIXO;
					}
					double tauAsa = sv + s.variante.asa();
					int lado = lv < 0 ? -1 : 1;
					double a = Math.abs(lv);
					if (tauAsa <= this.parada && a <= this.estado(tauAsa).meia(lado) && a >= m.inicioDaAsa()) {
						double asa = k.eixo(sv, m.raio()) + FaixaDoAviao.meioDaAsa(m, s.variante, a) - FaixaDoAviao.meiaEspessura(m, s.variante, a)
								- lado * a * StrictMath.sin(k.rolagem(sv));
						if (asa - chao <= BAIXO) {
							return Zona.ASA_BAIXA;
						}
					}
				}
			}
			if (k.deslize > 0) {
				double[] slh = k.noDeslize(px, 0, pz, m.raio(), 0);
				if (slh != null) {
					double tauAsa = slh[0] + s.variante.asa();
					int lado = slh[1] < 0 ? -1 : 1;
					double a = Math.abs(slh[1]);
					if (slh[0] <= this.parada && a <= m.raio() + 1) {
						return Zona.VOO_BAIXO;
					}
					if (tauAsa <= this.parada && a <= this.estado(tauAsa).meia(lado)) {
						return Zona.ASA_BAIXA;
					}
				}
			}
			if (this.noFogo(x, z)) {
				return Zona.FOGO;
			}
			return Zona.FORA;
		}

		/**
		 * O ESTADO FORÇADO do objeto do mobiliário em (x, z) (o estudo da destruição, 5.4, com a coluna "no núcleo" do plano), ou null (o
		 * estado de hoje). O sorteio pela posição do objeto (o canal C_OBJETO).
		 */
		public Forcado estadoDoObjeto(Objeto o, int x, int z) {
			Zona zona = this.zona(x, z);
			double u = this.cidade.povoados.dado(this.semente ^ chave(x, z) * 0x9E3779B97F4A7C15L, o.ordinal(), C_OBJETO);
			return forcado(o, zona, u);
		}

		/** A tabela 4.8 do plano: o objeto na zona, pelo sorteio u. */
		static Forcado forcado(Objeto o, Zona zona, double u) {
			if (zona == Zona.NUCLEO || zona == Zona.MONTE) {
				return new Forcado(EstadoForcado.NAO_NASCE, false);
			}
			if (zona == Zona.VOO_BAIXO) {
				return switch (o) {
					case POSTE -> new Forcado(u < 0.5 ? EstadoForcado.SUMIDO : EstadoForcado.CAIDO, false);
					case SEMAFORO -> new Forcado(u < 0.5 ? EstadoForcado.CAIDO : EstadoForcado.SUMIDO, false);
					case PLACA -> new Forcado(u < 0.6 ? EstadoForcado.SUMIDO : EstadoForcado.CAIDO, false);
					case ABRIGO -> new Forcado(u < 0.7 ? EstadoForcado.SUMIDO : EstadoForcado.DESTRUIDO, false);
					case ARVORE -> new Forcado(u < 0.7 ? EstadoForcado.NAO_NASCE : EstadoForcado.TOCO, false);
				};
			}
			if (zona == Zona.ASA_BAIXA) {
				return switch (o) {
					case POSTE -> new Forcado(u < 0.4 ? EstadoForcado.TOCO : u < 0.8 ? EstadoForcado.CAIDO : EstadoForcado.SUMIDO, false);
					case SEMAFORO -> new Forcado(u < 0.4 ? EstadoForcado.ESTRUTURA : u < 0.8 ? EstadoForcado.CAIDO : EstadoForcado.SUMIDO, false);
					case PLACA -> new Forcado(u < 0.4 ? EstadoForcado.TOCO : u < 0.8 ? EstadoForcado.CAIDO : EstadoForcado.SUMIDO, false);
					case ABRIGO -> new Forcado(u < 0.5 ? EstadoForcado.DESTRUIDO : EstadoForcado.ESTRUTURA, false);
					case ARVORE -> new Forcado(u < 0.5 ? EstadoForcado.TOCO : EstadoForcado.NAO_NASCE, false);
				};
			}
			if (zona == Zona.FOGO) {
				return switch (o) {
					case POSTE, PLACA -> new Forcado(o == Objeto.POSTE ? EstadoForcado.TOCO : EstadoForcado.CAIDO, true);
					case SEMAFORO, ABRIGO -> new Forcado(EstadoForcado.ESTRUTURA, true);
					case ARVORE -> null;
				};
			}
			return null;
		}

		/**
		 * O POSTE DE LUZ DA RUA como a queda o deixa (o plano, 2.2, 3.7 e 4.8; a segunda revisão da parte a, 10/10/2026), ou null: NÃO NASCE.
		 * O braço do inteiro passa até 2 blocos para o chunk vizinho e o caído deita 4 ao longo da rua: decidido aqui, pela conta, sai igual
		 * em qualquer ordem de chunks (o estadoDoObjeto olha só a coluna do pé). Pela ordem:
		 * <ol>
		 * <li>o estado forçado da zona do PÉ (a tabela 4.8, o objeto POSTE: no núcleo e no monte não nasce; no voo baixo, na asa baixa e no
		 * fogo, o sumido, o caído ou o toco; o "no mínimo" do fogo deixa o poste que já estava assim ou pior); o toco novo, de 1 a 3 de alto
		 * (o do batido fica);</li>
		 * <li>o CAÍDO (o forçado ou o de antes) cujo comprimento encosta no núcleo ou num monte deita PARA FORA, para o outro lado da rua (a
		 * direção e o lado trocados: o "fora" fica o mesmo); se os dois lados encostam, fica o toco;</li>
		 * <li>a PEGADA (as colunas das PostesDeLuz.pecas: o pé, o braço do inteiro, o caído) que ainda encosta no núcleo ou num monte: não nasce
		 * (o apagaPoste).</li>
		 * </ol>
		 * Fora das zonas e longe do núcleo, o mesmo poste. A parte c chama aqui no passo dos postes (o Estrada.place, ao lado do apagaPoste da
		 * ferrovia), e o NoPoste do Carros lê o mesmo (o carro batido só no poste que nasce).
		 */
		public PostesDeLuz.Poste estadoDoPoste(PostesDeLuz.Poste p) {
			Forcado f = this.estadoDoObjeto(Objeto.POSTE, p.x(), p.z());
			PostesDeLuz.Poste q = p;
			if (f != null) {
				if (f.estado() == EstadoForcado.NAO_NASCE) {
					return null;
				}
				PostesDeLuz.Estado novo = switch (f.estado()) {
					case SUMIDO -> PostesDeLuz.Estado.SUMIDO;
					case CAIDO -> PostesDeLuz.Estado.CAIDO;
					default -> PostesDeLuz.Estado.TOCO;
				};
				if (!f.noMinimo() || p.estado().ordinal() < novo.ordinal()) {
					q = this.posteCom(p, novo);
				}
			}
			if (!this.cidade.regras.liga(Regra.PEGADA_DO_POSTE)) {
				// só a prova: a regra de antes, só a coluna do pé (o estadoDoObjeto)
				return q;
			}
			if (q.estado() == PostesDeLuz.Estado.CAIDO && this.encostaNoNucleo(q)) {
				PostesDeLuz.Poste virado = new PostesDeLuz.Poste(q.k(), q.estacao(), -q.lado(), q.x(), q.z(), -q.dirX(), -q.dirZ(), q.estado(), q.toco(),
						q.forte());
				q = this.encostaNoNucleo(virado) ? this.posteCom(q, PostesDeLuz.Estado.TOCO) : virado;
			}
			return this.encostaNoNucleo(q) ? null : q;
		}

		/** O poste não nasce (o estadoDoPoste é null: o pé, o braço ou o caído encosta no núcleo ou num monte)? */
		public boolean apagaPoste(PostesDeLuz.Poste p) {
			return this.estadoDoPoste(p) == null;
		}

		/** O poste no estado novo: a altura do toco (o do batido fica; o novo, de 1 a 3 pelo sorteio da coluna), o caído 1, o sumido 0. */
		private PostesDeLuz.Poste posteCom(PostesDeLuz.Poste p, PostesDeLuz.Estado estado) {
			int toco = switch (estado) {
				case TOCO -> p.estado() == PostesDeLuz.Estado.BATIDO || p.estado() == PostesDeLuz.Estado.TOCO ? p.toco()
						: Math.min(3, 1 + (int) (3 * this.cidade.povoados.dado(this.semente ^ chave(p.x(), p.z()) * 0x9E3779B97F4A7C15L,
								Objeto.values().length, C_OBJETO)));
				case CAIDO -> 1;
				case SUMIDO -> 0;
				default -> p.toco();
			};
			return new PostesDeLuz.Poste(p.k(), p.estacao(), p.lado(), p.x(), p.z(), p.dirX(), p.dirZ(), estado, toco, false);
		}

		/** Alguma coluna da pegada do poste (as das PostesDeLuz.pecas dele) é do núcleo ou de um monte? */
		private boolean encostaNoNucleo(PostesDeLuz.Poste p) {
			for (PostesDeLuz.Peca pc : PostesDeLuz.pecas(p)) {
				Zona z = this.zona(p.x() + pc.dx(), p.z() + pc.dz());
				if (z == Zona.NUCLEO || z == Zona.MONTE) {
					return true;
				}
			}
			return false;
		}

		/** O carro de pegada [x0, x1] × [z0, z1] sai da rua (o núcleo, um monte, o voo baixo ou a asa baixa: a crítica, 11)? */
		public boolean engole(int x0, int z0, int x1, int z1) {
			for (int x = x0; x <= x1; x++) {
				for (int z = z0; z <= z1; z++) {
					Zona zo = this.zona(x, z);
					if (zo != Zona.FORA && zo != Zona.FOGO) {
						return true;
					}
				}
			}
			return false;
		}

		/**
		 * A coluna serve para pôr uma PEÇA do avião, um carro jogado ou um miúdo (a crítica, 2: separado do núcleo)? Na faixa do deslize e na
		 * zona à frente de S até o último motor (no mergulho, o campo e o arrasado), aberta para o céu depois do corte: a rua, o núcleo, a zona
		 * do arrasado de um lote; nunca num lote intocado, na praça, nas reservas nem além do raio − 24.
		 */
		public boolean lugarDePeca(int x, int z) {
			Caminho k = this.caminho;
			Cidade c = this.cidade;
			Medidas m = this.sorteio.medidas;
			double px = x + 0.5;
			double pz = z + 0.5;
			boolean naFaixa;
			if (k.jeito == Jeito.MERGULHO) {
				double dx = px - k.dx;
				double dz = pz - k.dz;
				double d = Math.sqrt(dx * dx + dz * dz);
				double[] voo = k.voo2d(px, pz);
				naFaixa = d <= this.sorteio.cratera + this.sorteio.arrasadoDoMergulho
						|| voo[0] >= k.voo && voo[0] <= k.voo + this.sorteio.campoDoMergulho && Math.abs(voo[1]) <= this.sorteio.meia();
			} else {
				double[] slh = k.noDeslize(px, 0, pz, m.raio(), ALEM_DE_S * k.deslize + 10);
				naFaixa = slh != null && slh[0] >= k.voo - 10 && slh[0] <= this.parada + ALEM_DE_S * (this.parada - k.voo) + 5
						&& Math.abs(slh[1]) <= Math.max(this.sorteio.meia(), LADO_DOS_MOTORES) + 2;
			}
			// a faixa larga inteira (a catástrofe, 11/10/2026: o impacto, a asa no deslize, o leque, o disco e o leque do mergulho)
			naFaixa |= this.foraDaFaixa(px, pz) <= 0;
			if (!naFaixa) {
				return false;
			}
			if (c.regras.liga(Regra.BORDA) && c.doCentro(px, pz) > c.raio - BORDA || c.regras.liga(Regra.PRACA) && c.naPraca(px, pz)
					|| c.regras.liga(Regra.RESERVAS) && this.emReserva(x, z) || c.regras.liga(Regra.RODOVIAS) && this.naRodovia(x, z)) {
				return false;
			}
			Predio lote = c.loteEm(x, z);
			if (lote != null) {
				Corte co = this.porSemente.get(lote.semente());
				return co != null && co.classe() == Classe.ARRASADO && this.naZonaDoArrasado(co, x, z);
			}
			return true;
		}

		/**
		 * A coluna é da ZONA DO ARRASADO de um lote (o que o corte leva do piso para cima: o lote fica aberto para o céu no piso)? Fora dos
		 * lotes e no lote sem o arrasado, não. Desde a parte c (10/10/2026, a revisão): o chão queimado entra no lote arrasado (a mesma zona
		 * do podeCavar e do lugarDePeca).
		 */
		public boolean noArrasado(int x, int z) {
			Predio lote = this.cidade.loteEm(x, z);
			if (lote == null) {
				return false;
			}
			Corte co = this.porSemente.get(lote.semente());
			return co != null && co.classe() == Classe.ARRASADO && this.naZonaDoArrasado(co, x, z);
		}

		/**
		 * A coluna fica na MÁSCARA DAS PEÇAS (o lugarDePeca sem a faixa)? Fora da borda (o raio − 24), da praça, das reservas do metrô e do
		 * pedaço de pé das rodovias; num lote, só na zona do arrasado de um prédio arrasado. Acrescentado pela parte d (M4A2h-d, 10/10/2026:
		 * a API das partes b, c e d é só leitura, e o acréscimo é o menor que serve): as peças do ar caem fora da faixa do deslize (o
		 * Destroco, caiX e caiZ: a coluna livre do Cidade.queda, fora dos lotes), e o chão do avião da cidade no mod Carros (o
		 * ChaoDaMetropole) precisa da mesma máscara em toda a extensão da queda, não só na faixa.
		 */
		public boolean naMascara(int x, int z) {
			Cidade c = this.cidade;
			double px = x + 0.5;
			double pz = z + 0.5;
			if (this.caminho == null || c.regras.liga(Regra.BORDA) && c.doCentro(px, pz) > c.raio - BORDA || c.regras.liga(Regra.PRACA) && c.naPraca(px, pz)
					|| c.regras.liga(Regra.RESERVAS) && this.emReserva(x, z) || c.regras.liga(Regra.RODOVIAS) && this.naRodovia(x, z)) {
				return false;
			}
			Predio lote = c.loteEm(x, z);
			if (lote != null) {
				Corte co = this.porSemente.get(lote.semente());
				return co != null && co.classe() == Classe.ARRASADO && this.naZonaDoArrasado(co, x, z);
			}
			return true;
		}

		/** O campo de peças do mergulho (de 40 a 120 à frente da cratera); 0 nos rasantes (a parte d, M4A2h-d: o campo do avião da cidade). */
		public double campoDoMergulho() {
			return this.caminho != null && this.caminho.jeito == Jeito.MERGULHO ? this.sorteio.campoDoMergulho : 0;
		}

		// ======================================================================================= a API: o ar, a cauda, o fogo
		/** Os destroços do ar (a asa de fora, a asa inteira, o motor), em ordem de τ. */
		public List<Destroco> destrocos() {
			return this.destrocos;
		}

		public Cauda cauda() {
			return this.cauda;
		}

		/** Os pontos de impacto (a bacia em T nos rasantes; a cratera no mergulho): os do QuedasDoMundo, para as cenas do mod Carros. */
		public List<QuedasDoMundo.Ponto> pontos() {
			return Collections.unmodifiableList(this.pontos);
		}

		public Fogo fogo() {
			return this.fogo;
		}

		/**
		 * O ALCANCE do fogo: a maior distância do centro em que o noFogo ainda pode valer (o raio vezes a beira mais larga), 0 sem fogo. Desde a
		 * parte c (10/10/2026, a revisão): o tom da pista queimada é um por rua, pelo pedaço dela a até aqui.
		 */
		public double alcanceDoFogo() {
			return this.fogo.tem() ? this.fogo.raio() * BEIRA_DO_FOGO[1] : 0;
		}

		/** A coluna fica no fogo (o raio com a beira de 0,7 a 1,25 pelo ruído do ângulo)? */
		public boolean noFogo(int x, int z) {
			if (!this.fogo.tem()) {
				return false;
			}
			// as chamas espalhadas (a catástrofe, 11/10/2026: FOGO_ESPALHADO)
			if (!this.chamas.isEmpty() && this.nasChamas(x, z)) {
				return true;
			}
			double dx = x + 0.5 - this.fogo.x();
			double dz = z + 0.5 - this.fogo.z();
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d > this.fogo.raio() * BEIRA_DO_FOGO[1]) {
				return false;
			}
			if (d < this.fogo.raio() * BEIRA_DO_FOGO[0]) {
				return true;
			}
			double ang = StrictMath.atan2(dz, dx);
			double[] b = this.sorteio.beiraDoFogo;
			double soma = 0;
			for (int k = 0; k < 3; k++) {
				soma += StrictMath.cos((k + 2) * ang + 2 * Math.PI * b[k]) * (0.5 + 0.5 * b[k + 3]);
			}
			double u = 0.5 + soma / 3.0;
			return d <= this.fogo.raio() * entre(BEIRA_DO_FOGO, Math.max(0, Math.min(1, u)));
		}

		/** A coluna fica no bairro queimado (a até o raio do bairro do centro do fogo)? A parte b queima os prédios dali (sorteio próprio). */
		public boolean noBairro(int x, int z) {
			if (!this.fogo.tem()) {
				return false;
			}
			double dx = x + 0.5 - this.fogo.x();
			double dz = z + 0.5 - this.fogo.z();
			return Math.sqrt(dx * dx + dz * dz) <= this.fogo.bairro();
		}

		/** As explosões da cidade que saíram (encostavam na faixa ou no núcleo). */
		public List<Explosao> explosoesTiradas() {
			return Collections.unmodifiableList(this.explosoesTiradas);
		}

		// ======================================================================================= o índice, a extensão, o custo
		/** O que a queda tem perto do chunk (cx, cz), ou null (nada). */
		public NoChunk porChunk(int cx, int cz) {
			return this.indice.get(chave(cx, cz));
		}

		/** Os chunks com algo da queda (as chaves, em ordem). */
		public List<Long> chunks() {
			List<Long> l = new ArrayList<>(this.indice.keySet());
			Collections.sort(l);
			return l;
		}

		/** A caixa {x0, z0, x1, z1} de tudo o que a queda escreve ou põe (e das zonas). */
		public int[] extensao() {
			return this.extensao.clone();
		}

		/** O custo: o caminho (as tentativas, só as fichas) e o plano inteiro (ms), os blocos lidos dos desenhos crus e os desenhos. */
		public double msDoCaminho() {
			return this.msDoCaminho;
		}

		public double msDoPlano() {
			return this.msDoPlano;
		}

		public long blocosLidos() {
			return this.blocosLidos;
		}

		public int desenhosLidos() {
			return this.desenhosLidos;
		}

		/** As medidas do chão cru que o plano pediu (a crítica, 4b: só na tentativa que achou e nas recusadas pelo chão cru). */
		public long medidasDoChaoCru() {
			return this.cidade.medidasDoChaoCru;
		}

		public double forcaQueSobrou() {
			return this.forcaQueSobrou;
		}

		public double forca() {
			return this.forca;
		}

		/** O primeiro toque nas caixas: a altura acima da rua. */
		public double primeiroToque() {
			return this.caminho.primeiroToque;
		}

		/** A UNIÃO do caminho nas caixas (as cápsulas {ax, az, bx, bz, r}): o que escreve ou põe, e o que cava (o teste confere). */
		public List<double[]> uniao(boolean soOQueCava) {
			List<double[]> l = new ArrayList<>();
			for (Capsula k : soOQueCava ? this.caminho.cava : this.caminho.escreve) {
				l.add(new double[] {k.ax(), k.az(), k.bx(), k.bz(), k.r()});
			}
			return l;
		}

		/** O voo (horizontal, de E a T) e o deslize planejado (de T a D). */
		public double voo() {
			return this.caminho.voo;
		}

		public double deslize() {
			return this.caminho.deslize;
		}

		/** O raio do fogo, o do bairro, a cratera, o arrasado do mergulho e o sulco (os números sorteados, para as medidas). */
		public double cratera() {
			return this.sorteio.cratera;
		}

		public double arrasadoDoMergulho() {
			return this.sorteio.arrasadoDoMergulho;
		}

		public double larguraDoSulco() {
			return this.larguraDoSulco;
		}

		/** A explosão encosta na faixa varrida (a silhueta inteira até S) ou no núcleo? */
		boolean encosta(Explosao e) {
			Caminho k = this.caminho;
			Medidas m = this.sorteio.medidas;
			double meia = this.sorteio.meia();
			double limite = k.jeito == Jeito.MERGULHO ? k.voo : this.parada;
			for (int seg = 0; seg < 2; seg++) {
				double[] slh = seg == 0 ? k.noVoo(e.x(), e.y(), e.z(), e.raio()) : k.noDeslize(e.x(), e.y(), e.z(), m.raio(), e.raio());
				if (slh == null) {
					continue;
				}
				double ds = Math.max(0, Math.max(-slh[0], slh[0] - limite));
				double dl = Math.max(0, Math.abs(slh[1]) - meia);
				double dh = Math.max(0, Math.max(slh[2] - m.topoDaDeriva(), FaixaDoAviao.fundo(m, this.sorteio.variante,
						FaixaDoAviao.inteiro(this.sorteio.variante)) - slh[2]));
				if (Math.sqrt(ds * ds + dl * dl + dh * dh) <= e.raio()) {
					return true;
				}
			}
			// o núcleo: a esfera chega ao chão perto dele
			for (Capsula c : k.cava) {
				double d = c.distancia(e.x(), e.z());
				if (d <= e.raio() && e.y() - e.raio() <= this.cidade.chao(e.x(), e.z()) + 2) {
					return true;
				}
			}
			// o chão da FAIXA LARGA (a catástrofe, 11/10/2026): a esfera que chega ao chão em cima de uma coluna do núcleo (as cápsulas das
			// caixas são as do núcleo de antes, mais estreito)
			if (this.faixaLarga && e.y() - e.raio() <= this.cidade.chao(e.x(), e.z()) + 2
					&& e.x() + e.raio() >= this.extensao[0] && e.x() - e.raio() <= this.extensao[2] && e.z() + e.raio() >= this.extensao[1]
					&& e.z() - e.raio() <= this.extensao[3]) {
				for (int x = (int) Math.floor(e.x() - e.raio()); x <= e.x() + e.raio(); x++) {
					for (int z = (int) Math.floor(e.z() - e.raio()); z <= e.z() + e.raio(); z++) {
						if (e.distancia(x, z) <= e.raio() && this.nucleo(x, z)) {
							return true;
						}
					}
				}
			}
			return false;
		}

		/** O RESUMO do plano para o hash (o teste: o hash de 500 planos fixo no fim da parte a; sem os tempos). */
		public List<Object> assinatura() {
			List<Object> a = new ArrayList<>();
			a.add(this.semente);
			a.add(this.semLugar);
			a.add(this.recusas);
			if (this.caminho == null) {
				return a;
			}
			a.add(this.jeito());
			a.add(this.familia());
			a.add(this.variante());
			a.add(this.lugar());
			a.add(this.entrada());
			a.add(this.toque());
			a.add(this.planejado());
			a.add(this.parada);
			a.add(this.ondeParou);
			a.add(this.mudancas());
			a.add(this.cortes);
			a.add(this.montes);
			a.add(this.destrocos);
			a.add(this.cauda);
			a.add(this.fogo);
			a.add(this.pontos);
			a.add(this.estilhacos);
			a.add(new TreeMap<>(this.estadosTrocados));
			a.add(this.explosoesTiradas);
			return a;
		}

		@Override
		public String toString() {
			if (this.caminho == null) {
				return String.format(java.util.Locale.ROOT, "queda na metrópole (%d, %d): sem lugar", this.metropole.x(), this.metropole.z());
			}
			double[] d = this.planejado();
			double[] s = this.parada();
			return String.format(java.util.Locale.ROOT, "queda na metrópole (%d, %d): %s, %s, D em (%.0f, %.0f), S em (%.0f, %.0f) %s", this.metropole.x(),
					this.metropole.z(), this.jeito(), this.familia(), d[0], d[1], s[0], s[2], this.ondeParou);
		}
	}
}
