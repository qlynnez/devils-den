package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.IntBinaryOperator;

import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador.Obstaculo;

/**
 * A MALHA FERROVIÁRIA (M4A1a, rodada 1: a conta pura). Pedido do dono (03/10/2026, "transportes"): ferrovias ligando
 * as grandes cidades, com desvios que levam às cidades menores. Decisões do dono de 07/10/2026 (plano-m4a1a.md, D2):
 * "A linha deve terminar em um pátio fora da cidade [...]; mantenha cerca de 3 pátios a cada 10 metrópoles." O resto é
 * proposta do agente, pelo estudo de 06/10/2026 (juiz.md, trilho.md, critica.md), com os números medidos.
 *
 * 1. QUEM TEM TREM: a metrópole com dado(sal do trem, 0, 1000) < FRACAO_COM_TREM. Só elas entram na malha.
 * 2. QUEM LIGA COM QUEM (entre as com trem): o par (m, o) é uma linha se d(m, o) ≤ LIGACAO_MAXIMA, se nenhuma outra
 *    metrópole com trem fica mais perto das duas que elas entre si (o grafo de vizinhança relativa, RNG), e se o é a
 *    vizinha com trem mais perto de m (ou m a de o), ou com 50% (o dado do par). A conta é simétrica.
 * 3. O PÁTIO (só terminal, D2), UM SÓ POR METRÓPOLE (rodada 2, 07/10/2026: "mantenha cerca de 3 pátios a cada 10
 *    metrópoles"): reto e radial fora do círculo, de raio + PORTA até raio + PORTA + PATIO, no rumo octilinear que
 *    menos entorta as ligações (a soma dos quadrados dos ângulos até cada outra metrópole, mais PENALIDADE_DIAGONAL na
 *    diagonal) entre os que passam nos testes (longe de vulcão, vila, metrópole e rodovia, a 15° das saídas das
 *    rodovias). A via principal vai da garganta G (a ponta de fora) até o para-choque, e 1 a 4 vias laterais saem dela
 *    em escada. A altura H é plana: a mediana do chão cru em 9 pontos do eixo, mais 1 (o topo do lastro fica no topo do
 *    chão).
 * 3a. O TRONCO e as CHAVES: com 2 ligações ou mais, a principal continua reta para fora da garganta (o tronco, papel
 *    PATIO, plano em H), e cada linha sai dele pela sua chave: a ligação mais de frente (até ANGULO_DA_RETA) segue reta
 *    pela ponta do tronco; as outras saem pelo lado delas, numa curva de 45° (raio RAIO_DA_CHAVE), as mais de trás mais
 *    perto da garganta, a ENTRE_CHAVES uma da outra (as do mesmo lado correm paralelas a 90 blocos). A linha não divide
 *    trilho com outra: começa um passo antes da chave, em cima do tronco (o passo reto dá a dobra na coluna da chave), e
 *    na coluna disputada ganha do tronco (LINHA > PATIO): quem perde as colunas da agulha é o tronco que segue. A altura
 *    na chave é H dos dois lados: o tronco é plano, e a linha fica plana em H nos PONTA_PLANA blocos de cada ponta,
 *    enquanto os dormentes dela tocam os dele. Com uma ligação só, não há tronco: a linha sai reta da garganta.
 * 4. A LINHA: da chave de uma ponta até a da outra, pelo Roteador (A* octilinear na grade de 128, desviando de vilas,
 *    metrópoles, pátios e vulcões, com custo perto das rodovias) e o arco em cordas. Não existe se o pátio de uma ponta
 *    não coube, se a ligação ficou sem chave (mais de CHAVES_POR_LADO de um lado), se a rota não sai, ou se algum ponto
 *    passa a mais de DESVIO_MAXIMO do segmento entre as pontas. A metrópole com trem cujas linhas todas falharam fica sem
 *    pátio; o tronco acaba na chave mais longe que tem linha.
 * 5. O RAMAL ("quando houver um desvio, ele levará a uma cidade menor"): 30% das vilas cuja linha mais perto passa
 *    entre raio + 700 e 2.500 do centro ganham um ramal, que sai da linha pela corda de 1/4 (a agulha) e termina numa
 *    porta cardeal a raio + 48 da vila (deslizada até 32 de lado), com 160 blocos retos e planos (a plataforma da
 *    estação do M4A1b). O ramal que cruzaria outro de semente menor não existe. A vila mais perto que raio + 400 fica
 *    "ao lado" (aoLado, um dado para as estações do M4A1b).
 * 6. As TRAVAS do traçado: a linha mais de 1,5 vez a reta entre as gargantas (o ramal, 2 vezes a reta da agulha à
 *    porta) não existe. A busca dos nós (e dos pátios planejados) de cada rota cobre o desvio dela mais
 *    ALCANCE_DO_PATIO: nenhum pátio que a rota alcança fica fora do obstáculo e da trava.
 *
 * LOCALIDADE (a ordem dos chunks não muda nada), refeita para LIGACAO_MAXIMA = 16.384:
 * - o centro de uma metrópole fica a pelo menos MARGEM_METROPOLE = 380 + 6.144/16 = 764 da borda do seu quadrado
 *   (Povoados.sortear), então duas metrópoles a mais de N quadrados uma da outra ficam a mais de N·6.144 + 2·764. Com
 *   BUSCA = 3: 3·6.144 + 1.528 = 19.960 > 16.384. As testemunhas do RNG ficam a menos de d de m, e a vizinha mais perto
 *   de o importa só se m for mais perto que ela: a busca de ±3 quadrados (49 sorteios) em volta de m e de o é exata;
 * - todo ponto da linha fica a até DESVIO_MAXIMO do segmento entre as pontas dela, que ficam no tronco, a até 593 (o
 *   Povoados.MAIOR_DISCO, o disco do mapa do jogo) + 48 + 320 + TRONCO_MAXIMO dos centros, e o pátio com o tronco fica a até isso
 *   do centro: tudo de um par (a linha e os dois pátios) fica a até ALCANCE_DO_PAR = 3.441 do segmento entre os centros. Um ponto do
 *   retângulo perto dessa linha fica a até LIGACAO_MAXIMA/2 + ALCANCE_DO_PAR = 11.633 de uma das pontas: varrer os quadrados de metrópole do
 *   retângulo alargado disso acha toda linha (na região de 256 com a folga de 64, ±2 quadrados em volta do da região);
 * - o pátio de m (o tronco aparado na última chave com linha) depende das linhas de m, e as linhas só leem os pátios
 *   PLANEJADOS (o rumo, o tronco inteiro e as chaves, que saem de ligadas(m), das rodovias e do chão): sem ciclo;
 * - o ramal fica inteiro a até RAMAL_ALCANCE da vila dele (a trava): as vilas dos quadrados do retângulo alargado
 *   disso bastam. O ramal lê as linhas, e os ramais de semente menor a até 2·RAMAL_ALCANCE (a dependência só desce na
 *   semente: não há ciclo, e o valor não depende de quem pede primeiro); as linhas nunca leem os ramais.
 * Os pares são guardados pela semente; a lista de uma região sai ordenada (Desenho.PRIORIDADE).
 *
 * OS SORTEIOS (plano §3.1): todo dado usa uma semente com sal próprio (o par já é misturado com SAL_LINHA), nos canais
 * 1000 a 1099 (a tabela CANAIS; FerroviasTest confere os pares). Os caches seguem "get, calcular fora, putIfAbsent".
 * Conta pura, sem nada do Minecraft: o chão (para H) e os vulcões vêm de fora (Rodovias.de).
 */
public final class Ferrovias {
	// ------------------------------------------------------------------ a rede (proposta do agente, medida)
	/**
	 * A fração das metrópoles com trem (proposta do agente, 07/10/2026; a constante para mudar se a leitura de "3 pátios
	 * a cada 10 metrópoles" estiver errada). Medido (FerroviasTest, 07/10/2026, 5 mundos de 98 × 98 km com os vulcões,
	 * 609 metrópoles): com 0,31 e LIGACAO_MAXIMA 16.384, 30,7% das metrópoles têm trem e 29,7% ficam com pátio, um só
	 * cada (0,30 pátio por metrópole; na rodada 1, com um pátio por linha, eram 1,55 cada e 0,46 por metrópole); 3,5% das
	 * ligações ficam sem linha (rota, pátio ou altura). A simulação
	 * só da topologia (scratchpad/ferro_m4a1a/topo_trem.py, 5 sais, 1.130 metrópoles) dava, com linha antes das
	 * falhas: 0,30 → 27,1 / 31,0 / 31,6% e 0,35 → 32,7 / 36,6 / 37,3% com 12.288 / 16.384 / 20.480 de ligação máxima;
	 * com 0,34 no Java, 33,3% com pátio.
	 */
	public static final double FRACAO_COM_TREM = 0.31;
	/**
	 * A ligação mais longa (proposta do agente): com 1/3 das metrópoles, a vizinha com trem fica ~1,8× mais longe. Na
	 * simulação, 16.384 é o joelho: de 12.288 para 16.384 a fração com linha sobe 4 pontos; de 16.384 para 20.480, 0,6.
	 */
	public static final double LIGACAO_MAXIMA = 16384;
	static final double CHANCE_LINHA = 0.5;
	/** O centro de uma metrópole fica a pelo menos isto da borda do quadrado dela (Povoados.sortear: raio 380 + 6.144/16). */
	static final int MARGEM_METROPOLE = 380 + Povoados.CELULA_METROPOLE / 16;
	/** O mesmo da vila (raio 90 + 2.048/16). */
	static final int MARGEM_VILA = 90 + Povoados.CELULA_VILA / 16;
	/** Quantos quadrados de metrópole em volta de m a conta da rede olha (a prova está no comentário da classe). */
	static final int BUSCA = (int) Math.ceil((LIGACAO_MAXIMA - 2.0 * MARGEM_METROPOLE) / Povoados.CELULA_METROPOLE);

	// ------------------------------------------------------------------ o pátio
	/** A porta do pátio (o para-choque) fica a raio + PORTA do centro; o pátio tem PATIO blocos (226 passos na diagonal). */
	public static final int PORTA = 48;
	public static final int PATIO = 320;
	/** O pátio, mais isto de linha reta depois dele, passa nos testes de obstáculo. */
	static final int DEPOIS_DO_PATIO = 256;
	/** Na escolha do rumo do pátio, a diagonal paga isto (graus): as pontas da cruz de avenidas são N, L, S e O. */
	static final double PENALIDADE_DIAGONAL = 30;
	/** O pátio fica a pelo menos isto (graus) das saídas das rodovias da metrópole, medido em raio + PORTA. */
	static final double ANGULO_DAS_SAIDAS = 15;
	/** Nenhum ponto de rodovia a menos disto (mais a meia largura) do pátio. */
	static final double LONGE_DA_RODOVIA = 24;
	/**
	 * As vias laterais: de 1 a VIAS_ATE; a primeira agulha a PRIMEIRA_AGULHA passos da garganta, e cada via seguinte sai da
	 * anterior ENTRE_AGULHAS passos depois do FIM da corda dela (as agulhas do mesmo lado ficam a 16 + 16 = 32 passos no
	 * eixo, 21 + 16 = 37 na diagonal).
	 */
	static final int VIAS_ATE = 4;
	static final int PRIMEIRA_AGULHA = 24;
	static final int ENTRE_AGULHAS = 16;
	/** As agulhas do lado esquerdo começam um pouco depois: duas agulhas na mesma coluna da principal ficariam confusas. */
	static final int ESQUERDA_DEPOIS = 8;
	/** A meia largura de uma via (o lastro e a berma: Via.FERROVIA). */
	public static final double MEIA_LARGURA = Povoados.Via.FERROVIA.borda;

	// ------------------------------------------------------------------ o tronco e as chaves (um pátio por metrópole)
	/**
	 * As chaves do tronco (blocos ao longo dele, desde a garganta; proposta do agente, 07/10/2026): a primeira de um lado
	 * a PRIMEIRA_CHAVE, as do outro lado ENTRE_CHAVES/2 depois (duas agulhas na mesma coluna ficariam confusas), e as do
	 * mesmo lado a ENTRE_CHAVES uma da outra: as linhas saem a 45° e correm paralelas a ENTRE_CHAVES·sen 45° = 90 blocos
	 * (nunca a 4 ou 8, que leria como erro). A linha que segue reta começa DEPOIS_DA_ULTIMA depois da última chave de lado.
	 */
	static final int PRIMEIRA_CHAVE = 64;
	static final int ENTRE_CHAVES = 128;
	static final int DEPOIS_DA_ULTIMA = 64;
	/** Mais ligações que isto de um lado do pátio ficam sem chave (e sem linha). */
	static final int CHAVES_POR_LADO = 3;
	/** O tronco mais comprido (blocos): a última chave do lado que começa depois, mais DEPOIS_DA_ULTIMA. */
	public static final int TRONCO_MAXIMO = PRIMEIRA_CHAVE + ENTRE_CHAVES / 2 + (CHAVES_POR_LADO - 1) * ENTRE_CHAVES + DEPOIS_DA_ULTIMA;
	/** O raio da curva de 45° de cada chave de lado (fixo: a curva começa na chave). */
	static final double RAIO_DA_CHAVE = 300;
	/** A ligação mais de frente do pátio sai reta pela ponta do tronco se o ângulo dela (visto da garganta) for até isto. */
	static final double ANGULO_DA_RETA = 67.5;
	/**
	 * A trava do próprio pátio: nos primeiros e nos últimos LIVRE_DO_CORPO blocos a linha pode encostar no corpo do pátio
	 * (ela sai da garganta), e nos primeiros e nos últimos LIVRE_DO_TRONCO, no tronco (a curva da chave só se afasta 29
	 * blocos em 128). Depois disso, nada de passar por cima do próprio pátio.
	 */
	static final double LIVRE_DO_CORPO = 48;
	static final double LIVRE_DO_TRONCO = 240;

	// ------------------------------------------------------------------ a linha
	/** Os discos que a rota não atravessa: vila, metrópole de fora, as metrópoles das pontas, os pátios dos outros, vulcão. */
	static final double FOLGA_VILA = 64;
	static final double FOLGA_METROPOLE = 100;
	static final double FOLGA_PONTA = 30;
	static final double FOLGA_PATIO = 40;
	static final double FOLGA_VULCAO = 640;
	/** A trava depois do desenho: nenhum ponto a menos de raio + isto de uma vila, ou de uma metrópole que não é ponta. */
	static final double FINAL_VILA = 48;
	static final double FINAL_METROPOLE = 40;
	/** Nenhum ponto da linha a mais disto do segmento entre as gargantas: é o que segura a prova de localidade. */
	public static final double DESVIO_MAXIMO = 2000;
	/**
	 * A linha mais longa que isto vezes a reta entre as gargantas não existe (⛑ 07/10/2026, o mapa de teste: duas
	 * metrópoles a 1,1 km uma da outra, com os pátios na diagonal, davam uma linha em "S" com 2,5 vezes a reta). A rota
	 * normal fica em ~1,07 (p95 1,22, medido pela pragmática em 06/10/2026).
	 */
	static final double SINUOSIDADE_MAXIMA = 1.5;
	/** A reta antes da garganta de chegada (blocos): a linha chega reta no pátio. */
	static final int RETA_FINAL = 400;
	/** Perto da rodovia (plano §3.9): a rota paga PENALIDADE_RODOVIA por bloco andado a menos de PERTO_DA_RODOVIA dela, menos cruzando a 45° ou mais. */
	static final double PERTO_DA_RODOVIA = 48;
	static final double PENALIDADE_RODOVIA = 4;
	/** A subida máxima do trilho (o PerfilDoTrilho; a linha cujas pontas não cabem nela não existe). */
	public static final double SUBIDA_LINHA = 1.0 / 40;
	public static final double SUBIDA_RAMAL = 1.0 / 30;
	/**
	 * A linha fica plana em H nos primeiros e nos últimos PONTA_PLANA blocos (o PerfilDoTrilho; ⛑ 07/10/2026, a revisão):
	 * na chave de lado ela sai do tronco pela corda de 14°, e os dormentes dela só se separam dos do tronco com ~11 blocos
	 * (como os do ramal na agulha, PerfilDoTrilho.SEGUE_A_MAE). Presa em H só no ponto da ponta, ela já subia ou descia a
	 * 1 em 40 em cima do tronco: na malha de teste do PerfilDoTrilhoTest, 35 de 84 pontas ficavam 2 ou 4 px fora de H, um
	 * degrau na junção. Na saída reta (pela ponta do tronco ou pela garganta), é só o pátio seguindo plano mais 16 blocos.
	 */
	public static final double PONTA_PLANA = 16;

	// ------------------------------------------------------------------ o ramal
	static final double CHANCE_RAMAL = 0.3;
	/**
	 * A vila com uma linha a menos de raio + AO_LADO fica "ao lado"; o ramal é para as de raio + RAMAL_MINIMO até
	 * RAMAL_MAXIMO (do centro). ⛑ 07/10/2026, o mapa de teste: a partir de raio + 400 (o juiz), o ramal da vila logo
	 * depois do "ao lado" não tinha espaço para sair a 45° e chegar reto na porta (a plataforma e a reta final pedem
	 * ~raio + 340 só para elas) e dava uma volta inteira, cruzando a si mesmo.
	 */
	public static final double AO_LADO = 400;
	static final double RAMAL_MINIMO = 700;
	static final double RAMAL_MAXIMO = 2500;
	/**
	 * O ramal mais longo que isto vezes a reta da agulha à porta não existe (medido em 07/10/2026 no FerroviasTest, com as
	 * travas do ramal: média 1,12; p95 1,36; o maior 1,79).
	 */
	static final double SINUOSIDADE_DO_RAMAL = 2;
	/** A agulha fica recuada da projeção da vila: min(RECUO_AGULHA, 0,7·(d − raio − PORTA)); a LONGE_DA_PONTA das pontas da linha. */
	static final double RECUO_AGULHA = 1200;
	static final double LONGE_DA_PONTA = 520;
	/** A plataforma: os últimos PLATAFORMA blocos do ramal, retos, radiais e planos. */
	public static final int PLATAFORMA = 160;
	/** A porta da vila desliza até isto de lado (meia grade do ramal): o ramal chega reto, sem o "S" no fim. */
	static final int DESLIZE_DA_PORTA = Roteador.GRADE_RAMAL / 2;
	/** O raio da curva da agulha (fixo: a curva começa no ponto da agulha) e o dos outros arcos do ramal. */
	static final double RAIO_AGULHA = 224;
	static final double RAIO_RAMAL_DE = 192;
	static final double RAIO_RAMAL_ATE = 300;
	/** Nenhum ponto do ramal a mais disto da vila dele (a trava que segura a localidade). */
	static final double RAMAL_ALCANCE = 4000;
	/** Nenhum nó da rota do ramal a mais disto do segmento entre o fim da curva da agulha e a porta da vila. */
	static final double DESVIO_DO_RAMAL = 1500;
	/** A plataforma fica a pelo menos isto (mais a meia largura) das rodovias; nos últimos FIM_DO_RAMAL, só cruzamento a 45° ou mais. */
	static final double PLATAFORMA_LONGE_DA_RODOVIA = 16;
	static final double FIM_DO_RAMAL = 400;
	static final double ANGULO_NO_FIM = 45;

	// ------------------------------------------------------------------ as regiões
	static final int REGIAO = 256;
	static final double FOLGA_REGIAO = 64;
	/**
	 * Tudo de um par (a linha e os dois pátios, com o tronco) fica a até isto do segmento entre os centros. O raio da maior metrópole é o do
	 * mapa do jogo (o Povoados.MAIOR_DISCO, 593; a revisão da J2, 28/11/2026: com os 520 de antes, a ponta da linha no tronco podia passar ~41
	 * blocos do teto). É busca: a saída do mapa de antes não muda (o pedaço de cada trilho é conferido depois, no indicesPerto).
	 */
	static final double ALCANCE_DO_PAR = DESVIO_MAXIMO + Povoados.MAIOR_DISCO + PORTA + PATIO + TRONCO_MAXIMO + 32;
	/** Um ponto perto de uma linha fica a até isto de uma das pontas. */
	static final double ALCANCE_DA_LINHA = LIGACAO_MAXIMA / 2 + ALCANCE_DO_PAR;
	/**
	 * A busca dos nós de uma rota (e com eles os pátios planejados, que viram obstáculo e trava) cobre o desvio dela mais
	 * isto (⛑ 07/10/2026, a revisão): o pátio planejado de uma metrópole fica a até 520 (o raio maior) + PORTA + PATIO +
	 * TRONCO_MAXIMO do centro dela; a trava do tronco pega a 2·MEIA_LARGURA + 4 do eixo, e o obstáculo dele tem mais
	 * FOLGA_PATIO e a folga do nó (0,75·GRADE_LINHA). Com a margem de antes (o desvio mais 700 na linha, só o desvio no
	 * ramal, e os 600 do nosEm), o tronco de uma metrópole a até 47 blocos da borda da busca (747 no ramal) ficava fora da
	 * trava, e a linha que o cruzasse não ganharia passagem (o PerfilDoTrilho ignora o PATIO).
	 */
	static final double ALCANCE_DO_PATIO = 520 + PORTA + PATIO + TRONCO_MAXIMO + 2 * MEIA_LARGURA + 4 + FOLGA_PATIO + 0.75 * Roteador.GRADE_LINHA;

	// ------------------------------------------------------------------ os sorteios (plano §3.1)
	static final long SAL_TREM = 0x7E3AF3C0D1A50001L;
	static final long SAL_LINHA = 0xF32207A11L;
	static final long SAL_PATIO = 0xBA7109A71L;
	/** Só para a semente do tronco (não é sorteio: nenhum dado usa este sal). */
	static final long SAL_TRONCO = 0x7E0C0C4A7EL;
	static final long SAL_RAMAL = 0x7A3A1D35AL;
	static final long C_COM_TREM = 1000;
	static final long C_LINHA = 1001;
	static final long C_CURVA = 1002;
	static final long C_RAIO = 1003;
	static final long C_VIAS = 1004;
	static final long C_LADO_DAS_VIAS = 1005;
	static final long C_RAMAL = 1006;
	static final long C_SENTIDO = 1007;
	static final long C_RAIO_RAMAL = 1008;
	static final long C_CURVA_RAMAL = 1009;
	/** Os pares (sal, canal) dos sorteios da ferrovia: nenhum se repete (FerroviasTest). O par da linha já leva o SAL_LINHA. */
	public static final long[][] CANAIS = {{SAL_TREM, C_COM_TREM}, {SAL_LINHA, C_LINHA}, {SAL_LINHA, C_CURVA}, {SAL_LINHA, C_RAIO},
			{SAL_PATIO, C_VIAS}, {SAL_PATIO, C_LADO_DAS_VIAS}, {SAL_RAMAL, C_RAMAL}, {SAL_RAMAL, C_SENTIDO}, {SAL_RAMAL, C_RAIO_RAMAL},
			{SAL_RAMAL, C_CURVA_RAMAL}};

	/** Os centros dos vulcões no retângulo (Rodovias.de passa os do Vulcoes, da Terra): {x, z}. */
	@FunctionalInterface
	public interface Vulcoes {
		List<double[]> centros(double x0, double z0, double x1, double z1);
	}

	/** Um mundo sem vulcões (os testes, e os Rodovias feitos sem eles). */
	public static final Vulcoes SEM_VULCOES = (x0, z0, x1, z1) -> List.of();

	/** O papel do trilho, na ordem da prioridade na coluna disputada (Desenho.PRIORIDADE). */
	public enum Papel { LINHA, PATIO, RAMAL }

	/**
	 * O que o chunk, o perfil e as plantas recebem de um trilho: o eixo (o Trecho, Via.FERROVIA), as pernas (o Desenho),
	 * quanto ele ocupa de cada lado do eixo (esquerda: lado < 0 do Povoados.posicao; direita: lado > 0), e:
	 * - 'ordem': 0 na linha e no ramal; no pátio, 0 o tronco, 1 a via principal e 2, 3... as laterais (a principal ganha a
	 *   coluna das laterais);
	 * - 'mae', 'agulha' e 'sentido': o trilho de onde este sai, a estação dele onde sai, e se sai andando para as estações
	 *   maiores (+1) ou menores (-1) da mãe; null, 0 e 0 na linha, no tronco e na via principal (a linha que sai do tronco
	 *   é achada pelo Patio: ela começa e termina em cima do tronco, ou na garganta);
	 * - 'alturaA' e 'alturaB': o topo do lastro preso nas pontas (o H dos pátios; no ramal, o da plataforma na ponta B, e
	 *   NaN na A, que sai do perfil da mãe).
	 */
	public record Trilho(Trecho trecho, Papel papel, int ordem, List<Perna> pernas, double meiaEsquerda, double meiaDireita, Trilho mae,
			double agulha, int sentido, double alturaA, double alturaB) {
		public long semente() {
			return this.trecho.semente();
		}

		/** Até onde do eixo nada mais nasce (a berma, o talude de 16 e 2,5 de folga): 22 na linha. */
		public double folga() {
			return Math.max(this.meiaEsquerda, this.meiaDireita) + 16 + 2.5;
		}
	}

	/**
	 * O PÁTIO terminal da metrópole, um só (plano §3.3; rodada 2): a via principal (da garganta G, a ponta de fora, até o
	 * para-choque), as vias laterais (cada uma um Trilho de papel PATIO), a meia largura do conjunto de cada lado do eixo
	 * da principal e a altura plana H (o topo do lastro). Mais: a metrópole, o rumo (de 0 a 7, para fora) e o TRONCO (a
	 * continuação reta da principal para fora da garganta, papel PATIO, ordem 0, plano em H, de onde as linhas saem pelas
	 * chaves; null com uma linha só, que sai da garganta).
	 * Desde o M4A1b, as VIAS DE CARGA do terminal (Terminais: 0 a 2, uma por lado de carga; cada uma mais uma via do pátio,
	 * em escada depois das laterais do lado dela, com o para-choque), que não entram nas meias larguras (a rota não as lê).
	 */
	public record Patio(Trilho principal, List<Trilho> vias, double meiaEsquerda, double meiaDireita, double H, Povoado metropole, int rumo,
			Trilho tronco, List<Trilho> cargas) {
		public long semente() {
			return this.principal.semente();
		}

		/** A principal, as laterais, as vias de carga e o tronco. */
		public List<Trilho> trilhos() {
			List<Trilho> todos = new ArrayList<>();
			todos.add(this.principal);
			todos.addAll(this.vias);
			todos.addAll(this.cargas);
			if (this.tronco != null) {
				todos.add(this.tronco);
			}
			return todos;
		}

		/** O meio do eixo da principal, {x, z}. */
		public double[] meio() {
			Trecho t = this.principal.trecho();
			return Povoados.pontoNaEstacao(t, t.comprimento() / 2);
		}

		/** O bloco da garganta (a ponta de fora da principal, onde o tronco começa). */
		public int[] garganta() {
			Perna p = this.principal.pernas().get(0);
			return new int[] {p.x0(), p.z0()};
		}

		/** O bloco da ponta de fora do tronco (a garganta, sem tronco). */
		public int[] pontaDoTronco() {
			if (this.tronco == null) {
				return this.garganta();
			}
			Perna p = this.tronco.pernas().get(0);
			return new int[] {p.x1(), p.z1()};
		}
	}

	/** Uma linha entre duas metrópoles: 'de' é a "menor" das duas (Povoados.menor), e o trilho vai da chave dela até a da outra. */
	public record Linha(long semente, Povoado de, Povoado ate, Trilho trilho) {
	}

	/** A vila "ao lado" de uma linha: a linha, a estação dela mais perto do centro da vila e a distância. */
	public record AoLado(Trilho linha, double estacao, double distancia) {
	}

	/**
	 * A CHAVE de uma ligação no tronco do pátio: para quem; o lado (0: segue reta pela ponta do tronco, ou sai da garganta
	 * sem tronco; +1 ou -1: sai para o rumo k + lado); a estação dela no tronco (passos desde a garganta: a agulha, ou a
	 * ponta do tronco na reta); a ponta da linha (um passo antes da agulha, em cima do tronco; na reta, a ponta do tronco);
	 * o rumo em que a linha sai (k + lado); o vértice da curva de 45° (no eixo do tronco; null na reta); e onde o A*
	 * começa (depois da curva inteira, para a primeira perna dele caber o arco da chave; na reta, a ponta).
	 */
	private record Chave(Povoado para, int lado, int passos, int[] ponta, int rumoFora, int[] vertice, int[] inicio) {
		/** Onde a rota que CHEGA por esta chave termina: o vértice da curva (de lado) ou a ponta (na reta). */
		int[] alvo() {
			return this.lado != 0 ? this.vertice : this.ponta;
		}
	}

	/** O pátio PLANEJADO de uma metrópole: o pátio com o tronco inteiro e as chaves das ligações (pela semente da outra). */
	private record Plano(Patio patio, Map<Long, Chave> chaves) {
	}

	private final Povoados povoados;
	private final IntBinaryOperator chao;
	private final Vulcoes vulcoes;
	private final Guardados<Long, Optional<Povoado>> vizinhas = new Guardados<>(8192);
	private final Guardados<Long, List<Povoado>> ligadas = new Guardados<>(4096);
	private final Guardados<Long, Optional<Plano>> planos = new Guardados<>(1024);
	private final Guardados<Long, Optional<Patio>> patiosFeitos = new Guardados<>(1024);
	private final Guardados<Long, Optional<Linha>> linhas = new Guardados<>(512);
	private final Guardados<Long, Optional<Trilho>> ramais = new Guardados<>(4096);
	private final Guardados<Long, List<Trilho>> linhasPorRegiao = new Guardados<>(4096);
	private final Guardados<Long, List<Trilho>> trilhosPorRegiao = new Guardados<>(4096);
	/** O terminal de carga (M4A1b): o do pátio planejado (as reservas) e o do pátio final, pela semente da metrópole. */
	private final Guardados<Long, Optional<Terminais.Terminal>> terminaisPlanejados = new Guardados<>(1024);
	private final Guardados<Long, Optional<Terminais.Terminal>> terminais = new Guardados<>(1024);
	/** As estações das vilas (M4A1b, nível 1). */
	private final Estacoes estacoes = new Estacoes(this);

	/**
	 * 'chao': a altura do bloco do topo do chão cru em (x, z) (o mesmo do Greide; mede a altura plana dos pátios e das
	 * plataformas). 'vulcoes': os centros dos vulcões (a rota fica a FOLGA_VULCAO deles).
	 */
	public Ferrovias(Povoados povoados, IntBinaryOperator chao, Vulcoes vulcoes) {
		this.povoados = povoados;
		this.chao = chao;
		this.vulcoes = vulcoes;
	}

	public Povoados povoados() {
		return this.povoados;
	}

	// ======================================================================================== a rede
	/** A metrópole tem trem? (o dado com o sal do trem: nunca a semente crua) */
	public boolean comTrem(Povoado m) {
		return m.tipo() == Tipo.METROPOLE && this.povoados.dado(Povoados.mistura(m.semente() ^ SAL_TREM), 0, C_COM_TREM) < FRACAO_COM_TREM;
	}

	/** A semente do par (a mesma pedida de qualquer ponta): também é a semente do trilho da linha. */
	static long semente(Povoado a, Povoado b) {
		Povoado p = Povoados.menor(a, b);
		Povoado q = p.equals(a) ? b : a;
		return Povoados.mistura(p.semente() ^ Povoados.mistura(q.semente()) ^ SAL_LINHA);
	}

	/** As metrópoles com trem nos quadrados a até 'alcance' do quadrado de (x, z), pela semente. */
	List<Povoado> comTremEm(int x, int z, int alcance) {
		int cx = Math.floorDiv(x, Povoados.CELULA_METROPOLE);
		int cz = Math.floorDiv(z, Povoados.CELULA_METROPOLE);
		List<Povoado> saida = new ArrayList<>();
		for (int i = -alcance; i <= alcance; i++) {
			for (int j = -alcance; j <= alcance; j++) {
				Povoado m = this.povoados.metropoleDaCelula(cx + i, cz + j);
				if (m != null && this.comTrem(m)) {
					saida.add(m);
				}
			}
		}
		saida.sort(Comparator.comparingLong(Povoado::semente));
		return saida;
	}

	/** A metrópole com trem mais perto de m (até LIGACAO_MAXIMA; no empate, a de semente menor), ou null. */
	Povoado vizinha(Povoado m) {
		Optional<Povoado> guardada = this.vizinhas.get(m.semente());
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Povoado melhor = null;
		double menor = Double.MAX_VALUE;
		for (Povoado o : this.comTremEm(m.x(), m.z(), BUSCA)) {
			double d = m.distancia(o.x(), o.z());
			if (o.equals(m) || d > LIGACAO_MAXIMA) {
				continue;
			}
			if (d < menor || d == menor && o.semente() < melhor.semente()) {
				menor = d;
				melhor = o;
			}
		}
		return this.vizinhas.guardar(m.semente(), Optional.ofNullable(melhor)).orElse(null);
	}

	/** As metrópoles ligadas a m por uma linha (antes do traçado: a linha pode ainda não sair), pela semente do par. */
	public List<Povoado> ligadas(Povoado m) {
		if (!this.comTrem(m)) {
			return List.of();
		}
		List<Povoado> guardada = this.ligadas.get(m.semente());
		if (guardada != null) {
			return guardada;
		}
		List<Povoado> perto = this.comTremEm(m.x(), m.z(), BUSCA);
		Povoado vm = this.vizinha(m);
		List<Povoado> saida = new ArrayList<>();
		for (Povoado o : perto) {
			if (o.equals(m)) {
				continue;
			}
			double d = m.distancia(o.x(), o.z());
			if (d > LIGACAO_MAXIMA || !rng(m, o, d, perto)) {
				continue;
			}
			boolean essencial = o.equals(vm) || m.equals(this.vizinha(o));
			if (essencial || this.povoados.dado(semente(m, o), 0, C_LINHA) < CHANCE_LINHA) {
				saida.add(o);
			}
		}
		saida.sort(Comparator.comparingLong(o -> semente(m, o)));
		return this.ligadas.guardar(m.semente(), List.copyOf(saida));
	}

	/** Nenhuma outra metrópole com trem fica mais perto de m e de o que elas entre si? */
	private static boolean rng(Povoado m, Povoado o, double d, List<Povoado> perto) {
		for (Povoado w : perto) {
			if (!w.equals(m) && !w.equals(o) && Math.max(w.distancia(m.x(), m.z()), w.distancia(o.x(), o.z())) < d) {
				return false;
			}
		}
		return true;
	}

	// ======================================================================================= o pátio
	/**
	 * O pátio PLANEJADO de m (um só por metrópole): o rumo, o pátio com o tronco inteiro e as chaves de todas as ligações.
	 * Sai só de ligadas(m), das rodovias, dos povoados, dos vulcões e do chão (para H): as linhas leem só isto, nunca o
	 * pátio final (que depende delas). Null se m não tem ligação ou se nenhum rumo coube.
	 */
	private Plano plano(Povoado m) {
		List<Povoado> lig = this.ligadas(m);
		if (lig.isEmpty()) {
			return null;
		}
		Optional<Plano> guardado = this.planos.get(m.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		// o pátio, o tronco e o caminho obrigado das chaves (até ~940 blocos da garganta) ficam dentro disto
		double alcance = m.raio() + PORTA + PATIO + TRONCO_MAXIMO + 1100;
		int x0 = (int) Math.floor(m.x() - alcance);
		int z0 = (int) Math.floor(m.z() - alcance);
		int x1 = (int) Math.ceil(m.x() + alcance);
		int z1 = (int) Math.ceil(m.z() + alcance);
		List<Trecho> rodovias = this.povoados.trechosPerto(x0, z0, x1, z1, 0);
		List<Double> saidas = saidas(m, rodovias);
		List<Povoado> nos = this.nosEm(x0, z0, x1, z1);
		List<double[]> vulcoes = this.vulcoes.centros(x0 - FOLGA_VULCAO, z0 - FOLGA_VULCAO, x1 + FOLGA_VULCAO, z1 + FOLGA_VULCAO);
		long sp = Povoados.mistura(m.semente() ^ SAL_PATIO);
		int vias = Math.min(VIAS_ATE, 1 + (int) (this.povoados.dado(sp, 0, C_VIAS) * VIAS_ATE));
		int direita = Math.min(vias, (int) (this.povoados.dado(sp, 1, C_LADO_DAS_VIAS) * (vias + 1)));
		// o primeiro rumo (na ordem do custo) em que o pátio cabe e nenhuma chave tem o caminho fechado; senão, o que fecha menos
		int melhorK = -1;
		int menosFechadas = Integer.MAX_VALUE;
		for (int k : rumos(m, lig)) {
			Map<Long, Chave> chaves = new LinkedHashMap<>();
			int tronco = chaves(m, k, lig, chaves);
			if (!this.cabe(m, k, vias, direita, tronco, rodovias, saidas, nos, vulcoes)) {
				continue;
			}
			int fechadas = 0;
			for (Chave c : chaves.values()) {
				fechadas += this.livre(m, c, nos, vulcoes) ? 0 : 1;
			}
			if (fechadas < menosFechadas) {
				menosFechadas = fechadas;
				melhorK = k;
				if (fechadas == 0) {
					break;
				}
			}
		}
		Plano achado = null;
		if (melhorK >= 0) {
			Map<Long, Chave> chaves = new LinkedHashMap<>();
			int tronco = chaves(m, melhorK, lig, chaves);
			// os lados de carga do terminal (M4A1b, Terminais: só geometria; a rota não os lê)
			int[] cargas = Terminais.lados(this.povoados, m, melhorK, vias, direita, rodovias, nos, vulcoes);
			achado = new Plano(this.patio(m, melhorK, sp, vias, direita, tronco, cargas), Collections.unmodifiableMap(chaves));
		}
		return this.planos.guardar(m.semente(), Optional.ofNullable(achado)).orElse(null);
	}

	/**
	 * O caminho que a linha da chave c é obrigada a fazer está livre? É o que o A* não escolhe: na chave de lado, o eixo
	 * da agulha até o vértice e a diagonal dele até 2 nós da grade depois da curva (antes disso o A* não vira) ou a reta
	 * final de quem chega (RETA_FINAL); na reta, o mesmo a partir da ponta. Livre: longe de vulcão, de vila e de outra
	 * metrópole (o disco da rota mais a folga do nó, 0,75 da grade) e fora do proibido. ⛑ 07/10/2026, a primeira medida
	 * do pátio único (FerroviasTest): sem isto, 10,4% das ligações ficavam sem linha, e em 14 das 21 rotas que não saíam
	 * havia um vulcão (13) ou uma vila (1) nesse caminho; com isto, 3,5%, como no pátio por linha.
	 */
	private boolean livre(Povoado m, Chave c, List<Povoado> nos, List<double[]> vulcoes) {
		double folgaDoNo = 0.75 * Roteador.GRADE_LINHA;
		List<int[]> pontos = new ArrayList<>();
		pontos.add(c.ponta());
		int kf = c.rumoFora();
		int[] f = Roteador.RUMO[kf];
		int[] de = c.lado() != 0 ? c.vertice() : c.ponta();
		if (c.lado() != 0) {
			pontos.add(de);
		}
		int depois = c.lado() != 0 ? Roteador.corte(kf, RAIO_DA_CHAVE) + 1 : 0;
		int n = Math.max(depois + 2 * Roteador.GRADE_LINHA, passosDe(kf, RETA_FINAL));
		pontos.add(new int[] {de[0] + f[0] * n, de[1] + f[1] * n});
		for (int i = 0; i + 1 < pontos.size(); i++) {
			double ax = pontos.get(i)[0] + 0.5;
			double az = pontos.get(i)[1] + 0.5;
			double bx = pontos.get(i + 1)[0] + 0.5;
			double bz = pontos.get(i + 1)[1] + 0.5;
			for (double[] v : vulcoes) {
				if (Roteador.distanciaAoSegmento(v[0], v[1], ax, az, bx, bz) < FOLGA_VULCAO + folgaDoNo) {
					return false;
				}
			}
			for (Povoado no : nos) {
				if (no.equals(m)) {
					continue;
				}
				double folga = no.raio() + (no.tipo() == Tipo.VILA ? FOLGA_VILA : FOLGA_METROPOLE) + folgaDoNo;
				if (Roteador.distanciaAoSegmento(no.x() + 0.5, no.z() + 0.5, ax, az, bx, bz) < folga) {
					return false;
				}
			}
			double l = Math.hypot(bx - ax, bz - az);
			for (double t = 0; t <= l; t += 8) {
				if (this.povoados.proibido((int) Math.floor(ax + (bx - ax) * t / l), (int) Math.floor(az + (bz - az) * t / l))) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Os 8 rumos do pátio, na ordem do custo: a soma, pelas ligações, do quadrado do ângulo entre o rumo e a direção da
	 * outra metrópole (mais PENALIDADE_DIAGONAL na diagonal: as pontas da cruz de avenidas são N, L, S e O). O quadrado
	 * puxa para a direção média das ligações, e com duas ligações opostas escolhe o rumo de través (as duas viram 90°)
	 * em vez de uma de frente e a outra dando a volta na cidade. Com uma ligação só, é o rumo mais perto dela.
	 */
	static List<Integer> rumos(Povoado m, List<Povoado> lig) {
		double[] custo = new double[8];
		for (int k = 0; k < 8; k++) {
			for (Povoado o : lig) {
				double d = diferenca(k * 45.0, Math.toDegrees(Math.atan2(o.z() - m.z(), o.x() - m.x()))) + ((k & 1) == 1 ? PENALIDADE_DIAGONAL : 0);
				custo[k] += d * d;
			}
		}
		Integer[] ordem = {0, 1, 2, 3, 4, 5, 6, 7};
		Arrays.sort(ordem, Comparator.comparingDouble((Integer k) -> custo[k]).thenComparingInt(k -> k));
		return List.of(ordem);
	}

	/**
	 * As chaves das ligações de m com o pátio no rumo k (em 'saida', pela semente da outra metrópole); devolve o
	 * comprimento do tronco em passos (0: sem tronco). Com uma ligação só, ela sai reta da garganta. Com mais: a ligação
	 * mais de frente (o menor ângulo visto da garganta, até ANGULO_DA_RETA) segue reta pela ponta do tronco; as outras
	 * saem pelo lado do ângulo delas (positivo: o rumo k + 1), as mais de trás mais perto da garganta (assim as linhas do
	 * mesmo lado não se cruzam ao sair); mais de CHAVES_POR_LADO num lado ficam sem chave.
	 */
	static int chaves(Povoado m, int k, List<Povoado> lig, Map<Long, Chave> saida) {
		int[] g = garganta(m, k);
		int[] u = Roteador.RUMO[k];
		int n = lig.size();
		if (n == 1) {
			saida.put(lig.get(0).semente(), new Chave(lig.get(0), 0, 0, g, k, null, g));
			return 0;
		}
		double[] fi = new double[n];
		int reta = -1;
		for (int i = 0; i < n; i++) {
			Povoado o = lig.get(i);
			double dx = o.x() - g[0];
			double dz = o.z() - g[1];
			fi[i] = Math.toDegrees(Math.atan2(u[0] * dz - u[1] * dx, u[0] * dx + u[1] * dz));
			if (Math.abs(fi[i]) <= ANGULO_DA_RETA && (reta < 0 || Math.abs(fi[i]) < Math.abs(fi[reta]))) {
				reta = i;
			}
		}
		int ultima = 0;
		int corte = Roteador.corte(k, RAIO_DA_CHAVE);
		for (int lado : new int[] {1, -1}) {
			List<Integer> deste = new ArrayList<>();
			for (int i = 0; i < n; i++) {
				if (i != reta && (fi[i] >= 0 ? 1 : -1) == lado) {
					deste.add(i);
				}
			}
			deste.sort(Comparator.comparingDouble((Integer i) -> -Math.abs(fi[i])).thenComparingInt(i -> i));
			int kf = (k + lado) & 7;
			int[] f = Roteador.RUMO[kf];
			int depois = Roteador.corte(kf, RAIO_DA_CHAVE) + 1;
			for (int j = 0; j < deste.size() && j < CHAVES_POR_LADO; j++) {
				Povoado o = lig.get(deste.get(j));
				int e = passosDe(k, PRIMEIRA_CHAVE + (lado < 0 ? ENTRE_CHAVES / 2 : 0) + j * ENTRE_CHAVES);
				int[] ponta = {g[0] + u[0] * (e - 1), g[1] + u[1] * (e - 1)};
				int[] v = {g[0] + u[0] * (e + corte), g[1] + u[1] * (e + corte)};
				int[] w = {v[0] + f[0] * depois, v[1] + f[1] * depois};
				saida.put(o.semente(), new Chave(o, lado, e, ponta, kf, v, w));
				ultima = Math.max(ultima, e);
			}
		}
		if (reta < 0) {
			return ultima;
		}
		int fim = ultima + passosDe(k, DEPOIS_DA_ULTIMA);
		int[] t = {g[0] + u[0] * fim, g[1] + u[1] * fim};
		saida.put(lig.get(reta).semente(), new Chave(lig.get(reta), 0, fim, t, k, null, t));
		return fim;
	}

	/** A diferença entre dois ângulos (graus), de 0 a 180. */
	static double diferenca(double a, double b) {
		double d = Math.abs(a - b) % 360;
		return d > 180 ? 360 - d : d;
	}

	/** Os ângulos (graus) em que as rodovias de m cruzam o círculo de raio + PORTA. */
	private static List<Double> saidas(Povoado m, List<Trecho> rodovias) {
		List<Double> saida = new ArrayList<>();
		for (Trecho t : rodovias) {
			boolean comecaEmM = t.a().equals(m);
			if (!comecaEmM && !t.b().equals(m)) {
				continue;
			}
			int n = t.xs().length;
			for (int i = 0; i < n; i++) {
				int k = comecaEmM ? i : n - 1 - i;
				if (m.distancia(t.xs()[k], t.zs()[k]) >= m.raio() + PORTA) {
					saida.add(Math.toDegrees(Math.atan2(t.zs()[k] - m.z(), t.xs()[k] - m.x())));
					break;
				}
			}
		}
		return saida;
	}

	/** O bloco da porta do pátio de m no rumo k: a raio + PORTA do centro. */
	static int[] porta(Povoado m, int k, double distancia) {
		int[] u = Roteador.RUMO[k];
		double l = Math.hypot(u[0], u[1]);
		return new int[] {(int) Math.floor(m.x() + 0.5 + distancia * u[0] / l), (int) Math.floor(m.z() + 0.5 + distancia * u[1] / l)};
	}

	/** O bloco da garganta do pátio de m no rumo k: a porta mais PATIO blocos para fora. */
	static int[] garganta(Povoado m, int k) {
		int[] p = porta(m, k, m.raio() + PORTA);
		int[] u = Roteador.RUMO[k];
		int n = passosDe(k, PATIO);
		return new int[] {p[0] + u[0] * n, p[1] + u[1] * n};
	}

	/** Quantos passos do rumo k dão 'blocos' blocos (o eixo, 1 bloco por passo; a diagonal, √2). */
	static int passosDe(int k, double blocos) {
		return (int) Math.round((k & 1) == 0 ? blocos : blocos / Math.sqrt(2));
	}

	/** A distância entre as vias laterais: 4 blocos no eixo, (3, 3) na diagonal. */
	static double espaco(int k) {
		return (k & 1) == 0 ? 4 : 3 * Math.sqrt(2);
	}

	/**
	 * O pátio de m no rumo k, com o tronco de 'tronco' passos, passa nos testes? O corpo, o tronco e mais linha reta
	 * depois dele (DEPOIS_DO_PATIO, ou metade disso depois do tronco comprido) ficam longe de vulcão, vila, metrópole e
	 * rodovia, fora do proibido, e o rumo a 15° ou mais das saídas das rodovias de m.
	 */
	private boolean cabe(Povoado m, int k, int vias, int direita, int tronco, List<Trecho> rodovias, List<Double> saidas, List<Povoado> nos,
			List<double[]> vulcoes) {
		for (double s : saidas) {
			if (diferenca(k * 45.0, s) < ANGULO_DAS_SAIDAS) {
				return false;
			}
		}
		int[] p = porta(m, k, m.raio() + PORTA);
		int[] u = Roteador.RUMO[k];
		int n = passosDe(k, PATIO + Math.max(DEPOIS_DO_PATIO, tronco * Math.hypot(u[0], u[1]) + DEPOIS_DO_PATIO / 2.0));
		double ax = p[0] + 0.5;
		double az = p[1] + 0.5;
		double bx = ax + u[0] * n;
		double bz = az + u[1] * n;
		for (double[] v : vulcoes) {
			if (Roteador.distanciaAoSegmento(v[0], v[1], ax, az, bx, bz) < FOLGA_VULCAO) {
				return false;
			}
		}
		for (Povoado no : nos) {
			if (no.equals(m)) {
				continue;
			}
			double folga = no.raio() + (no.tipo() == Tipo.VILA ? FOLGA_VILA : FOLGA_METROPOLE);
			if (Roteador.distanciaAoSegmento(no.x() + 0.5, no.z() + 0.5, ax, az, bx, bz) < folga) {
				return false;
			}
		}
		double meia = MEIA_LARGURA + Math.max(direita, vias - direita) * espaco(k);
		double longe = LONGE_DA_RODOVIA + meia;
		for (Trecho t : rodovias) {
			for (int i = 0; i < t.xs().length; i++) {
				double x = t.xs()[i];
				double z = t.zs()[i];
				if (x < Math.min(ax, bx) - longe || x > Math.max(ax, bx) + longe || z < Math.min(az, bz) - longe || z > Math.max(az, bz) + longe) {
					continue;
				}
				if (Roteador.distanciaAoSegmento(x, z, ax, az, bx, bz) < longe) {
					return false;
				}
			}
		}
		for (int i = 0; i <= n; i += 8) {
			if (this.povoados.proibido(p[0] + u[0] * i, p[1] + u[1] * i)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O pátio de m no rumo k: a principal, as laterais em escada, as meias larguras, H, o tronco de 'tronco' passos e as vias
	 * de carga dos 'cargas' (os lados +1 ou −1, na ordem do Terminais.lados): cada uma é a próxima lateral do lado dela, com a
	 * ordem depois de todas as laterais (as sementes das laterais não mudam).
	 */
	private Patio patio(Povoado m, int k, long sp, int vias, int direita, int tronco, int[] cargas) {
		int[] p = porta(m, k, m.raio() + PORTA);
		int[] u = Roteador.RUMO[k];
		int ke = (k + 4) & 7;
		int[] e = Roteador.RUMO[ke];
		int n = passosDe(k, PATIO);
		int gx = p[0] + u[0] * n;
		int gz = p[1] + u[1] * n;
		// H: a mediana do chão cru em 9 pontos do eixo, de P a G; o topo do lastro fica no topo do chão
		int[] medidas = new int[9];
		for (int i = 0; i <= 8; i++) {
			int a = n * i / 8;
			medidas[i] = this.chao.applyAsInt(p[0] + u[0] * a, p[1] + u[1] * a);
		}
		Arrays.sort(medidas);
		double h = medidas[4] + 1;
		List<Perna> pernas = List.of(new Perna(gx, gz, 4 * ke, n, 0));
		Trecho eixo = Roteador.trecho(no(gx, gz, sp ^ 1), no(p[0], p[1], sp ^ 2), sp, pernas);
		Trilho principal = new Trilho(eixo, Papel.PATIO, 1, pernas, MEIA_LARGURA, MEIA_LARGURA, null, 0, 0, h, h);
		List<Trilho> laterais = new ArrayList<>();
		boolean eixoReto = (ke & 1) == 0;
		int cordas = eixoReto ? 4 : 6;
		int aoLongo = eixoReto ? 16 : 21;
		int ordem = 2;
		// onde a próxima via de cada lado sairia (a via de carga): {x, z, ao}, a mãe e a estação da agulha nela
		int[][] proxima = new int[2][];
		Trilho[] maeDaProxima = new Trilho[2];
		double[] agulhaDaProxima = new double[2];
		for (int lado : new int[] {1, -1}) {
			int quantas = lado > 0 ? direita : vias - direita;
			int c32 = Math.floorMod(4 * ke + lado, 32);
			int[] c = Roteador.vetor(c32);
			int ao = PRIMEIRA_AGULHA + (lado < 0 ? ESQUERDA_DEPOIS : 0);
			int x = gx + e[0] * ao;
			int z = gz + e[1] * ao;
			Trilho mae = principal;
			double agulha = ao * Math.hypot(e[0], e[1]);
			for (int j = 0; j < quantas; j++) {
				long sv = Povoados.mistura(sp ^ (0x51DEL * ordem));
				int bx = x + c[0] * cordas;
				int bz = z + c[1] * cordas;
				int resto = n - ao - aoLongo;
				List<Perna> pv = new ArrayList<>();
				Perna s = new Perna(x, z, c32, cordas, 0);
				pv.add(s);
				pv.add(new Perna(bx, bz, 4 * ke, resto, s.comprimento()));
				Trecho tv = Roteador.trecho(no(x, z, sv ^ 1), no(bx + e[0] * resto, bz + e[1] * resto, sv ^ 2), sv, pv);
				Trilho via = new Trilho(tv, Papel.PATIO, ordem++, List.copyOf(pv), MEIA_LARGURA, MEIA_LARGURA, mae, agulha, 1, h, h);
				laterais.add(via);
				// a próxima sai desta, ENTRE_AGULHAS depois do fim da corda
				mae = via;
				agulha = s.comprimento() + ENTRE_AGULHAS * Math.hypot(e[0], e[1]);
				ao += aoLongo + ENTRE_AGULHAS;
				x = bx + e[0] * ENTRE_AGULHAS;
				z = bz + e[1] * ENTRE_AGULHAS;
			}
			int i = lado > 0 ? 0 : 1;
			proxima[i] = new int[] {x, z, ao};
			maeDaProxima[i] = mae;
			agulhaDaProxima[i] = agulha;
		}
		// as vias de carga (M4A1b, Terminais): a próxima lateral de cada lado de carga, com a ordem depois de todas as laterais
		List<Trilho> deCarga = new ArrayList<>();
		for (int lado : cargas) {
			int i = lado > 0 ? 0 : 1;
			int x = proxima[i][0];
			int z = proxima[i][1];
			int resto = n - proxima[i][2] - aoLongo;
			long sv = Povoados.mistura(sp ^ (0x51DEL * ordem));
			int c32 = Math.floorMod(4 * ke + lado, 32);
			int[] c = Roteador.vetor(c32);
			int bx = x + c[0] * cordas;
			int bz = z + c[1] * cordas;
			List<Perna> pv = new ArrayList<>();
			Perna s = new Perna(x, z, c32, cordas, 0);
			pv.add(s);
			pv.add(new Perna(bx, bz, 4 * ke, resto, s.comprimento()));
			Trecho tv = Roteador.trecho(no(x, z, sv ^ 1), no(bx + e[0] * resto, bz + e[1] * resto, sv ^ 2), sv, pv);
			deCarga.add(new Trilho(tv, Papel.PATIO, ordem++, List.copyOf(pv), MEIA_LARGURA, MEIA_LARGURA, maeDaProxima[i], agulhaDaProxima[i], 1, h, h));
		}
		double meiaDireita = MEIA_LARGURA + direita * espaco(k);
		double meiaEsquerda = MEIA_LARGURA + (vias - direita) * espaco(k);
		return new Patio(principal, List.copyOf(laterais), meiaEsquerda, meiaDireita, h, m, k, tronco > 0 ? tronco(gx, gz, k, tronco, sp, h) : null,
				List.copyOf(deCarga));
	}

	/**
	 * O tronco: a principal continuada reta para fora da garganta (gx, gz), 'passos' passos no rumo k, plano em h. A
	 * semente leva o comprimento: o tronco aparado (pátio) e o inteiro (plano) nunca têm a mesma.
	 */
	private static Trilho tronco(int gx, int gz, int k, int passos, long sp, double h) {
		int[] u = Roteador.RUMO[k];
		long st = Povoados.mistura(Povoados.mistura(sp ^ SAL_TRONCO) + passos);
		List<Perna> pernas = List.of(new Perna(gx, gz, 4 * k, passos, 0));
		Trecho t = Roteador.trecho(no(gx, gz, st ^ 1), no(gx + u[0] * passos, gz + u[1] * passos, st ^ 2), st, pernas);
		return new Trilho(t, Papel.PATIO, 0, pernas, MEIA_LARGURA, MEIA_LARGURA, null, 0, 0, h, h);
	}

	/** Um nó sintético (a ponta de um trilho): não é povoado, só o lugar e uma semente. */
	private static Povoado no(int x, int z, long semente) {
		return new Povoado(Tipo.CRUZAMENTO, x, z, 0, semente);
	}

	/**
	 * O PÁTIO de m (um só), ou null: o planejado, com o tronco aparado na chave mais longe que tem linha (sem toco de
	 * trilho morto depois dela). Sem nenhuma linha que saiu, m fica sem pátio.
	 */
	public Patio patio(Povoado m) {
		if (!this.comTrem(m)) {
			return null;
		}
		Optional<Patio> guardado = this.patiosFeitos.get(m.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Patio p = this.calcularPatio(m);
		return this.patiosFeitos.guardar(m.semente(), Optional.ofNullable(p)).orElse(null);
	}

	private Patio calcularPatio(Povoado m) {
		Plano plano = this.plano(m);
		if (plano == null) {
			return null;
		}
		int ate = -1;
		for (Povoado o : this.ligadas(m)) {
			Chave c = plano.chaves().get(o.semente());
			if (c != null && this.linha(m, o) != null) {
				ate = Math.max(ate, c.passos());
			}
		}
		if (ate < 0) {
			return null;
		}
		Patio p = plano.patio();
		if (p.tronco() == null || ate == p.tronco().pernas().get(0).passos()) {
			return p;
		}
		int[] g = p.garganta();
		Trilho tronco = ate > 0 ? tronco(g[0], g[1], p.rumo(), ate, p.semente(), p.H()) : null;
		return new Patio(p.principal(), p.vias(), p.meiaEsquerda(), p.meiaDireita(), p.H(), m, p.rumo(), tronco, p.cargas());
	}

	/** O pátio de m numa lista (vazia sem pátio; nunca mais de um). */
	public List<Patio> patios(Povoado m) {
		Patio p = this.patio(m);
		return p == null ? List.of() : List.of(p);
	}

	// ============================================================ o terminal de carga e as estações (M4A1b, nível 1)
	/**
	 * O TERMINAL DE CARGA de m (Terminais), pelo pátio PLANEJADO: o que as reservas leem, sem pedir as linhas (sem ciclo); null
	 * sem pátio planejado, no pátio diagonal ou sem lado de carga livre.
	 */
	public Terminais.Terminal terminalPlanejado(Povoado m) {
		if (!this.comTrem(m)) {
			return null;
		}
		Optional<Terminais.Terminal> guardado = this.terminaisPlanejados.get(m.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Plano plano = this.plano(m);
		Terminais.Terminal t = plano == null ? null : Terminais.de(this.povoados, plano.patio());
		return this.terminaisPlanejados.guardar(m.semente(), Optional.ofNullable(t)).orElse(null);
	}

	/**
	 * O TERMINAL DE CARGA de m de verdade: o do pátio final (com o tronco aparado), só se o pátio existe (alguma linha saiu);
	 * os lados, a testa e as reservas são os mesmos do planejado. É o que a PlantaDoTerminal (nível 2) e os trens leem.
	 */
	public Terminais.Terminal terminal(Povoado m) {
		Patio p = this.patio(m);
		if (p == null || this.terminalPlanejado(m) == null) {
			return null;
		}
		Optional<Terminais.Terminal> guardado = this.terminais.get(m.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		return this.terminais.guardar(m.semente(), Optional.ofNullable(Terminais.de(this.povoados, p))).orElse(null);
	}

	/** As metrópoles com trem cujo terminal pode chegar a até 'folga' do retângulo (o centro a até raio + PORTA + PATIO + 80). */
	private List<Povoado> comTremPerto(int x0, int z0, int x1, int z1, double folga) {
		double alcance = 520 + PORTA + PATIO + 80 + folga;
		int cel = Povoados.CELULA_METROPOLE;
		List<Povoado> saida = new ArrayList<>();
		for (int cx = (int) Math.floor((x0 - alcance) / cel); cx <= (int) Math.floor((x1 + alcance) / cel); cx++) {
			for (int cz = (int) Math.floor((z0 - alcance) / cel); cz <= (int) Math.floor((z1 + alcance) / cel); cz++) {
				Povoado m = this.povoados.metropoleDaCelula(cx, cz);
				if (m == null || !this.comTrem(m)) {
					continue;
				}
				double dx = Math.max(0, Math.max(x0 - m.x(), m.x() - x1));
				double dz = Math.max(0, Math.max(z0 - m.z(), m.z() - z1));
				if (Math.hypot(dx, dz) <= m.raio() + PORTA + PATIO + 80 + folga) {
					saida.add(m);
				}
			}
		}
		saida.sort(Comparator.comparingLong(Povoado::semente));
		return saida;
	}

	/** Os terminais de verdade (o pátio existe) com alguma reserva a até 'folga' do retângulo, pela semente da metrópole. */
	public List<Terminais.Terminal> terminaisPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Terminais.Terminal> saida = new ArrayList<>();
		for (Povoado m : this.comTremPerto(x0, z0, x1, z1, folga)) {
			Terminais.Terminal planejado = this.terminalPlanejado(m);
			if (planejado == null || !encosta(planejado.reservas(), x0, z0, x1, z1, folga)) {
				continue;
			}
			Terminais.Terminal t = this.terminal(m);
			if (t != null) {
				saida.add(t);
			}
		}
		return saida;
	}

	/**
	 * As RESERVAS DOS TERMINAIS (nível 1) a até 'folga' do retângulo: saem do pátio PLANEJADO (Ferrovias.plano), sem pedir a
	 * rota das linhas nem o chão. É a única conta de reservas que pode ser lida de dentro da rota (um desvio das linhas, um
	 * obstáculo do roteador): as das estações pedem a rota (reservasPerto).
	 */
	public List<Terminais.Reserva> reservasDosTerminais(int x0, int z0, int x1, int z1, double folga) {
		List<Terminais.Reserva> saida = new ArrayList<>();
		for (Povoado m : this.comTremPerto(x0, z0, x1, z1, folga)) {
			Terminais.Terminal t = this.terminalPlanejado(m);
			if (t == null) {
				continue;
			}
			for (Terminais.Reserva r : t.reservas()) {
				if (r.encosta(x0, z0, x1, z1, folga)) {
					saida.add(r);
				}
			}
		}
		return saida;
	}

	/**
	 * Todas as RESERVAS (nível 1) a até 'folga' do retângulo: as dos terminais (reservasDosTerminais, sem rota) e as das estações
	 * candidatas (Estacoes.candidatasPerto). As das estações PEDEM A ROTA: a candidata de cada vila perto pede o ramal dela
	 * (Ferrovias.ramal: a rota do ramal e as linhas perto) ou, sem ramal, as linhas perto (a parada). Quem lê: as ruínas e os
	 * postos (CorredorDoTrilho), o aeroporto, o mobiliário; nada que a rota das linhas leia (seria um ciclo).
	 */
	public List<Terminais.Reserva> reservasPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Terminais.Reserva> saida = this.reservasDosTerminais(x0, z0, x1, z1, folga);
		for (Estacoes.Estacao e : this.estacoes.candidatasPerto(x0, z0, x1, z1, folga)) {
			for (Terminais.Reserva r : e.reservas()) {
				if (r.encosta(x0, z0, x1, z1, folga)) {
					saida.add(r);
				}
			}
		}
		return saida;
	}

	/** Alguma reserva (terminal ou estação) a até 'folga' do retângulo? */
	public boolean reservado(int x0, int z0, int x1, int z1, double folga) {
		return !this.reservasPerto(x0, z0, x1, z1, folga).isEmpty();
	}

	private static boolean encosta(List<Terminais.Reserva> reservas, int x0, int z0, int x1, int z1, double folga) {
		for (Terminais.Reserva r : reservas) {
			if (r.encosta(x0, z0, x1, z1, folga)) {
				return true;
			}
		}
		return false;
	}

	/** As estações (nível 1: a geometria das de testa e das paradas candidatas). */
	public Estacoes estacoes() {
		return this.estacoes;
	}

	/** Os pátios PLANEJADOS (com o tronco inteiro) das metrópoles com trem de 'nos': o que a rota e as travas leem (sem ciclo). */
	private List<Patio> patiosPlanejados(List<Povoado> nos) {
		List<Patio> saida = new ArrayList<>();
		for (Povoado no : nos) {
			if (no.tipo() != Tipo.METROPOLE || !this.comTrem(no)) {
				continue;
			}
			Plano plano = this.plano(no);
			if (plano != null) {
				saida.add(plano.patio());
			}
		}
		return saida;
	}

	/**
	 * O disco que a rota não atravessa: o pátio e o tronco inteiros, mais FOLGA_PATIO. O da própria ponta é só o corpo
	 * do pátio, 8 blocos menor que ele: a linha sai da garganta (ou do tronco), e o A* precisa sair dali. A trava confere o
	 * resto pelo eixo.
	 */
	private static Obstaculo obstaculo(Patio o, boolean proprio) {
		if (proprio) {
			double[] meio = o.meio();
			return new Obstaculo(meio[0], meio[1], o.principal().trecho().comprimento() / 2 - 8);
		}
		Perna corpo = o.principal().pernas().get(0);
		int[] ponta = o.pontaDoTronco();
		double ax = corpo.x1() + 0.5;
		double az = corpo.z1() + 0.5;
		double bx = ponta[0] + 0.5;
		double bz = ponta[1] + 0.5;
		return new Obstaculo((ax + bx) / 2, (az + bz) / 2, Math.hypot(bx - ax, bz - az) / 2 + FOLGA_PATIO);
	}

	// ====================================================================================== a linha
	/** A linha entre a e b (em qualquer ordem), ou null se elas não se ligam ou se a linha não sai. */
	public Linha linha(Povoado a, Povoado b) {
		Povoado p = Povoados.menor(a, b);
		Povoado q = p.equals(a) ? b : a;
		long s = semente(p, q);
		Optional<Linha> guardada = this.linhas.get(s);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Linha l = this.calcularLinha(p, q, s);
		return this.linhas.guardar(s, Optional.ofNullable(l)).orElse(null);
	}

	private Linha calcularLinha(Povoado p, Povoado q, long s) {
		if (!this.ligadas(p).contains(q)) {
			return null;
		}
		Plano pp = this.plano(p);
		Plano pq = this.plano(q);
		Chave cp = pp == null ? null : pp.chaves().get(q.semente());
		Chave cq = pq == null ? null : pq.chaves().get(p.semente());
		if (cp == null || cq == null) {
			return null;
		}
		// as pontas da linha: um passo antes da agulha, em cima do tronco (ou a ponta do tronco, ou a garganta)
		int[] a = cp.ponta();
		int[] b = cq.ponta();
		double distancia = Math.hypot(b[0] - a[0], b[1] - a[1]);
		// a diferença dos H cabe na subida, fora das duas pontas planas
		if (Math.abs(pp.patio().H() - pq.patio().H()) > 0.9 * SUBIDA_LINHA * (distancia - 2 * PONTA_PLANA)) {
			return null;
		}
		double margem = DESVIO_MAXIMO + 700;
		int x0 = (int) Math.floor(Math.min(a[0], b[0]) - margem);
		int z0 = (int) Math.floor(Math.min(a[1], b[1]) - margem);
		int x1 = (int) Math.ceil(Math.max(a[0], b[0]) + margem);
		int z1 = (int) Math.ceil(Math.max(a[1], b[1]) + margem);
		List<Povoado> nos = this.nosEntre(a[0], a[1], b[0], b[1], DESVIO_MAXIMO + ALCANCE_DO_PATIO);
		List<Patio> patios = this.patiosPlanejados(nos);
		List<Obstaculo> obstaculos = new ArrayList<>();
		for (Povoado no : nos) {
			boolean ponta = no.equals(p) || no.equals(q);
			double folga = ponta ? FOLGA_PONTA : no.tipo() == Tipo.VILA ? FOLGA_VILA : FOLGA_METROPOLE;
			obstaculos.add(new Obstaculo(no.x() + 0.5, no.z() + 0.5, no.raio() + folga));
		}
		for (Patio o : patios) {
			obstaculos.add(obstaculo(o, o.metropole().equals(p) || o.metropole().equals(q)));
		}
		for (double[] v : this.vulcoes.centros(x0, z0, x1, z1)) {
			obstaculos.add(new Obstaculo(v[0], v[1], FOLGA_VULCAO));
		}
		List<Trecho> rodovias = this.povoados.trechosPerto(x0, z0, x1, z1, PERTO_DA_RODOVIA);
		// o A* sai depois da curva da chave de p e chega no vértice da curva da chave de q (ou nas pontas, na reta)
		int chega = (cq.rumoFora() + 4) & 7;
		int[] inicio = cp.inicio();
		int[] alvo = cq.alvo();
		Roteador.Pedido pedido = new Roteador.Pedido(inicio[0], inicio[1], cp.rumoFora(), alvo[0], alvo[1], chega, passosDe(chega, RETA_FINAL),
				Roteador.GRADE_LINHA, a[0] + 0.5, a[1] + 0.5, b[0] + 0.5, b[1] + 0.5, DESVIO_MAXIMO, obstaculos, penalidade(rodovias),
				Roteador.CURVA * (0.9 + 0.2 * this.povoados.dado(s, 0, C_CURVA)), 0);
		List<int[]> rota = Roteador.rota(pedido);
		if (rota == null) {
			return null;
		}
		// as chaves de lado: o passo reto em cima do tronco e a curva de 45° de raio fixo, que começa (ou acaba) na agulha
		List<int[]> vertices = new ArrayList<>();
		if (cp.lado() != 0) {
			vertices.add(cp.ponta());
			vertices.add(cp.vertice());
		}
		vertices.addAll(rota);
		if (cq.lado() != 0) {
			vertices.add(cq.ponta());
		}
		vertices = Roteador.limpar(vertices);
		double[] fixo = new double[vertices.size()];
		Arrays.fill(fixo, Double.NaN);
		if (cp.lado() != 0) {
			fixo[1] = RAIO_DA_CHAVE;
		}
		if (cq.lado() != 0) {
			fixo[fixo.length - 2] = RAIO_DA_CHAVE;
		}
		List<Perna> pernas = Roteador.desenhar(vertices, fixo, Roteador.RAIO_DE, Roteador.RAIO_ATE, s, C_RAIO, this.povoados);
		if (pernas == null) {
			return null;
		}
		Perna primeira = pernas.get(0);
		Perna ultima = pernas.get(pernas.size() - 1);
		if (primeira.x0() != a[0] || primeira.z0() != a[1] || ultima.x1() != b[0] || ultima.z1() != b[1]) {
			return null;
		}
		Trecho t = Roteador.trecho(no(a[0], a[1], s ^ 1), no(b[0], b[1], s ^ 2), s, pernas);
		if (t.comprimento() > SINUOSIDADE_MAXIMA * distancia) {
			return null;
		}
		if (!this.trava(t, nos, List.of(p, q), patios) || longeDemais(t, a[0] + 0.5, a[1] + 0.5, b[0] + 0.5, b[1] + 0.5)) {
			return null;
		}
		Trilho trilho = new Trilho(t, Papel.LINHA, 0, List.copyOf(pernas), MEIA_LARGURA, MEIA_LARGURA, null, 0, 0, pp.patio().H(),
				pq.patio().H());
		return new Linha(s, p, q, trilho);
	}

	/**
	 * A trava depois do desenho: nenhum ponto no proibido, nem a menos de raio + FINAL_VILA de uma vila, raio +
	 * FINAL_METROPOLE de uma metrópole ou raio + FOLGA_PONTA das 'pontas', nem em cima de um pátio (o corpo e o tronco,
	 * pelo eixo). O pátio das 'pontas' é o de onde a linha sai: ela encosta no corpo só nos LIVRE_DO_CORPO das pontas, e
	 * no tronco só nos LIVRE_DO_TRONCO (a curva da chave).
	 */
	private boolean trava(Trecho t, List<Povoado> nos, List<Povoado> pontas, List<Patio> patios) {
		double comprimento = t.comprimento();
		for (int i = 0; i < t.xs().length; i++) {
			double x = t.xs()[i];
			double z = t.zs()[i];
			double s = t.s()[i];
			if (this.povoados.proibido((int) Math.floor(x), (int) Math.floor(z))) {
				return false;
			}
			for (Povoado no : nos) {
				double folga = pontas.contains(no) ? FOLGA_PONTA : no.tipo() == Tipo.VILA ? FINAL_VILA : FINAL_METROPOLE;
				double r = no.raio() + folga;
				double dx = x - no.x() - 0.5;
				double dz = z - no.z() - 0.5;
				if (dx * dx + dz * dz < r * r) {
					return false;
				}
			}
			for (Patio o : patios) {
				boolean proprio = pontas.contains(o.metropole());
				Perna e = o.principal().pernas().get(0);
				double longe = Math.max(o.meiaEsquerda(), o.meiaDireita()) + MEIA_LARGURA + 4;
				boolean livre = proprio && (s < LIVRE_DO_CORPO || s > comprimento - LIVRE_DO_CORPO);
				if (!livre && Roteador.distanciaAoSegmento(x, z, e.x0() + 0.5, e.z0() + 0.5, e.x1() + 0.5, e.z1() + 0.5) < longe) {
					return false;
				}
				if (o.tronco() != null) {
					Perna tr = o.tronco().pernas().get(0);
					boolean naChave = proprio && (s < LIVRE_DO_TRONCO || s > comprimento - LIVRE_DO_TRONCO);
					if (!naChave && Roteador.distanciaAoSegmento(x, z, tr.x0() + 0.5, tr.z0() + 0.5, tr.x1() + 0.5, tr.z1() + 0.5) < 2 * MEIA_LARGURA + 4) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** Algum ponto do trecho passa a mais de DESVIO_MAXIMO do segmento (ax, az)–(bx, bz)? */
	private static boolean longeDemais(Trecho t, double ax, double az, double bx, double bz) {
		for (int i = 0; i < t.xs().length; i++) {
			if (Roteador.distanciaAoSegmento(t.xs()[i], t.zs()[i], ax, az, bx, bz) > DESVIO_MAXIMO) {
				return true;
			}
		}
		return false;
	}

	/** Os nós (vilas e metrópoles) cujo centro cai nos quadrados de vila que cobrem o retângulo (mais 600 de folga). */
	private List<Povoado> nosEm(int x0, int z0, int x1, int z1) {
		List<Povoado> saida = new ArrayList<>();
		for (int cx = Math.floorDiv(x0 - 600, Povoados.CELULA_VILA); cx <= Math.floorDiv(x1 + 600, Povoados.CELULA_VILA); cx++) {
			for (int cz = Math.floorDiv(z0 - 600, Povoados.CELULA_VILA); cz <= Math.floorDiv(z1 + 600, Povoados.CELULA_VILA); cz++) {
				Povoado no = this.povoados.noDaCelula(cx, cz);
				if (no != null) {
					saida.add(no);
				}
			}
		}
		return saida;
	}

	/** Os nós de nosEm no retângulo entre os blocos (ax, az) e (bx, bz), alargado de 'margem'. */
	private List<Povoado> nosEntre(int ax, int az, int bx, int bz, double margem) {
		return this.nosEm((int) Math.floor(Math.min(ax, bx) - margem), (int) Math.floor(Math.min(az, bz) - margem),
				(int) Math.ceil(Math.max(ax, bx) + margem), (int) Math.ceil(Math.max(az, bz) + margem));
	}

	/**
	 * A penalidade perto das rodovias (plano §3.9): a cada 16 blocos do caminho, se uma rodovia passa a menos de
	 * PERTO_DA_RODOVIA e o ângulo entre as duas é menor que 45° (a linha corre ao lado dela), PENALIDADE_RODOVIA × 16.
	 * Cruzar a 45° ou mais não paga: é a aproximação de uma passagem.
	 */
	static Roteador.Penalidade penalidade(List<Trecho> rodovias) {
		if (rodovias.isEmpty()) {
			return (x0, z0, x1, z1) -> 0;
		}
		int lado = 128;
		Map<Long, List<double[]>> celulas = new HashMap<>();
		for (Trecho t : rodovias) {
			for (int i = 0; i + 1 < t.xs().length; i++) {
				double[] seg = {t.xs()[i], t.zs()[i], t.xs()[i + 1], t.zs()[i + 1]};
				int cx0 = (int) Math.floor((Math.min(seg[0], seg[2]) - PERTO_DA_RODOVIA) / lado);
				int cx1 = (int) Math.floor((Math.max(seg[0], seg[2]) + PERTO_DA_RODOVIA) / lado);
				int cz0 = (int) Math.floor((Math.min(seg[1], seg[3]) - PERTO_DA_RODOVIA) / lado);
				int cz1 = (int) Math.floor((Math.max(seg[1], seg[3]) + PERTO_DA_RODOVIA) / lado);
				for (int cx = cx0; cx <= cx1; cx++) {
					for (int cz = cz0; cz <= cz1; cz++) {
						celulas.computeIfAbsent(Desenho.chave(cx, cz), k -> new ArrayList<>()).add(seg);
					}
				}
			}
		}
		double cos45 = Math.cos(Math.PI / 4);
		return (x0, z0, x1, z1) -> {
			double l = Math.hypot(x1 - x0, z1 - z0);
			if (l < 1e-9) {
				return 0;
			}
			double ux = (x1 - x0) / l;
			double uz = (z1 - z0) / l;
			double custo = 0;
			int n = Math.max(1, (int) Math.round(l / 16));
			for (int i = 0; i < n; i++) {
				double u = (i + 0.5) / n;
				double x = x0 + (x1 - x0) * u;
				double z = z0 + (z1 - z0) * u;
				List<double[]> aqui = celulas.get(Desenho.chave((int) Math.floor(x / lado), (int) Math.floor(z / lado)));
				if (aqui == null) {
					continue;
				}
				for (double[] seg : aqui) {
					if (Roteador.distanciaAoSegmento(x, z, seg[0], seg[1], seg[2], seg[3]) >= PERTO_DA_RODOVIA) {
						continue;
					}
					double sl = Math.hypot(seg[2] - seg[0], seg[3] - seg[1]);
					double cos = sl < 1e-9 ? 1 : Math.abs(((seg[2] - seg[0]) * ux + (seg[3] - seg[1]) * uz) / sl);
					if (cos > cos45) {
						custo += PENALIDADE_RODOVIA * l / n;
						break;
					}
				}
			}
			return custo;
		};
	}

	// ====================================================================================== o ramal
	/** O ramal da vila (o desvio que leva a ela), ou null (70% das vilas param no primeiro dado). */
	public Trilho ramal(Povoado vila) {
		if (vila.tipo() != Tipo.VILA) {
			return null;
		}
		long sr = Povoados.mistura(vila.semente() ^ SAL_RAMAL);
		if (this.povoados.dado(sr, 0, C_RAMAL) >= CHANCE_RAMAL) {
			return null;
		}
		Optional<Trilho> guardado = this.ramais.get(vila.semente());
		if (guardado != null) {
			return guardado.orElse(null);
		}
		Trilho r = this.calcularRamal(vila, sr);
		return this.ramais.guardar(vila.semente(), Optional.ofNullable(r)).orElse(null);
	}

	/** A linha mais perto do centro da vila (até 'ate'), com a estação e a distância; null se nenhuma. */
	private AoLado maisPerto(Povoado vila, double ate) {
		int r = (int) Math.ceil(ate) + 1;
		AoLado melhor = null;
		for (Trilho t : this.linhasPerto(vila.x() - r, vila.z() - r, vila.x() + r, vila.z() + r, 0)) {
			Povoados.Posicao pos = Povoados.posicao(t.trecho(), vila.x() + 0.5, vila.z() + 0.5);
			double d = Math.abs(pos.lado());
			if (d > ate) {
				continue;
			}
			if (melhor == null || d < melhor.distancia() || d == melhor.distancia() && t.semente() < melhor.linha().semente()) {
				melhor = new AoLado(t, pos.estacao(), d);
			}
		}
		return melhor;
	}

	/** A vila "ao lado" de uma linha (a menos de raio + AO_LADO do centro): o lugar da parada do M4A1b; null se não. */
	public AoLado aoLado(Povoado vila) {
		if (vila.tipo() != Tipo.VILA) {
			return null;
		}
		return this.maisPerto(vila, vila.raio() + AO_LADO);
	}

	private Trilho calcularRamal(Povoado v, long sr) {
		AoLado perto = this.maisPerto(v, RAMAL_MAXIMO);
		if (perto == null || perto.distancia() < v.raio() + RAMAL_MINIMO) {
			return null;
		}
		double recuo = Math.min(RECUO_AGULHA, 0.7 * (perto.distancia() - v.raio() - PORTA));
		int primeiro = this.povoados.dado(sr, 1, C_SENTIDO) < 0.5 ? 1 : -1;
		for (int sentido : new int[] {primeiro, -primeiro}) {
			Trilho r = this.tentarRamal(v, sr, perto.linha(), perto.estacao() - sentido * recuo, sentido);
			if (r != null) {
				return r;
			}
		}
		return null;
	}

	private Trilho tentarRamal(Povoado v, long sr, Trilho mae, double sA, int sentido) {
		double comprimento = mae.trecho().comprimento();
		if (sA < LONGE_DA_PONTA || sA > comprimento - LONGE_DA_PONTA) {
			return null;
		}
		// a agulha: num passo de uma perna reta da mãe, com 32 blocos retos de cada lado
		Perna reta = null;
		int t = 0;
		for (Perna p : mae.pernas()) {
			if (sA >= p.s0() && sA < p.s0() + p.comprimento()) {
				reta = p;
				t = (int) Math.round((sA - p.s0()) / p.passo());
				break;
			}
		}
		if (reta == null || !reta.octilinear() || t * reta.passo() < 32 || (reta.passos() - t) * reta.passo() < 32) {
			return null;
		}
		int ax = reta.x0() + reta.dx() * t;
		int az = reta.z0() + reta.dz() * t;
		double agulha = reta.s0() + t * reta.passo();
		int ke = sentido > 0 ? reta.rumo() / 4 : (reta.rumo() / 4 + 4) & 7;
		int[] e = Roteador.RUMO[ke];
		long cruz = (long) e[0] * (v.z() - az) - (long) e[1] * (v.x() - ax);
		int lado = cruz >= 0 ? 1 : -1;
		int kr = (ke + lado) & 7;
		int corte = Roteador.corte(ke, RAIO_AGULHA);
		int v1x = ax + e[0] * corte;
		int v1z = az + e[1] * corte;
		// a porta da vila: cardeal, a mais perto da direção da agulha, longe das saídas das rodovias da vila
		int raioVila = v.raio() + 400;
		List<Trecho> rodoviasDaVila = this.povoados.trechosPerto(v.x() - raioVila, v.z() - raioVila, v.x() + raioVila, v.z() + raioVila, 0);
		List<Double> saidas = saidas(v, rodoviasDaVila);
		double alvo = Math.toDegrees(Math.atan2(az - v.z(), ax - v.x()));
		Integer[] cardeais = {0, 2, 4, 6};
		Arrays.sort(cardeais, Comparator.comparingDouble((Integer c) -> diferenca(c * 45.0, alvo)).thenComparingInt(c -> c));
		int c = -1;
		for (int k : cardeais) {
			boolean longe = true;
			for (double s : saidas) {
				longe &= diferenca(k * 45.0, s) >= ANGULO_DAS_SAIDAS;
			}
			if (longe) {
				c = k;
				break;
			}
		}
		if (c < 0) {
			return null;
		}
		int[] pv = porta(v, c, v.raio() + PORTA);
		int chega = (c + 4) & 7;
		double margem = DESVIO_DO_RAMAL;
		int x0 = (int) Math.floor(Math.min(ax, pv[0]) - margem);
		int z0 = (int) Math.floor(Math.min(az, pv[1]) - margem);
		int x1 = (int) Math.ceil(Math.max(ax, pv[0]) + margem);
		int z1 = (int) Math.ceil(Math.max(az, pv[1]) + margem);
		// os nós: a rota sai do fim da curva da agulha (a menos de RAIO_AGULHA dela) e a porta desliza até 32
		List<Povoado> nos = this.nosEntre(ax, az, pv[0], pv[1], DESVIO_DO_RAMAL + RAIO_AGULHA + ALCANCE_DO_PATIO);
		List<Patio> patios = this.patiosPlanejados(nos);
		List<Obstaculo> obstaculos = new ArrayList<>();
		for (Povoado no : nos) {
			double folga = no.equals(v) ? FOLGA_PONTA : no.tipo() == Tipo.VILA ? FOLGA_VILA : FOLGA_METROPOLE;
			obstaculos.add(new Obstaculo(no.x() + 0.5, no.z() + 0.5, no.raio() + folga));
		}
		for (Patio o : patios) {
			obstaculos.add(obstaculo(o, false));
		}
		for (double[] vc : this.vulcoes.centros(x0, z0, x1, z1)) {
			obstaculos.add(new Obstaculo(vc[0], vc[1], FOLGA_VULCAO));
		}
		List<Trecho> rodovias = this.povoados.trechosPerto(x0, z0, x1, z1, PERTO_DA_RODOVIA);
		Roteador.Pedido pedido = new Roteador.Pedido(v1x, v1z, kr, pv[0], pv[1], chega, PLATAFORMA + 2 * Roteador.GRADE_RAMAL, Roteador.GRADE_RAMAL,
				v1x + 0.5, v1z + 0.5, pv[0] + 0.5, pv[1] + 0.5, DESVIO_DO_RAMAL, obstaculos, penalidade(rodovias),
				Roteador.CURVA * (0.9 + 0.2 * this.povoados.dado(sr, 0, C_CURVA_RAMAL)), DESLIZE_DA_PORTA);
		List<int[]> rota = Roteador.rota(pedido);
		if (rota == null) {
			return null;
		}
		// a porta de verdade: a da rota (que pode ter deslizado de lado)
		pv = rota.get(rota.size() - 1);
		List<int[]> vertices = new ArrayList<>();
		vertices.add(new int[] {ax, az});
		vertices.addAll(rota);
		double[] fixo = new double[vertices.size()];
		Arrays.fill(fixo, Double.NaN);
		fixo[1] = RAIO_AGULHA;
		List<Perna> pernas = Roteador.desenhar(vertices, fixo, RAIO_RAMAL_DE, RAIO_RAMAL_ATE, sr, C_RAIO_RAMAL, this.povoados);
		if (pernas == null) {
			return null;
		}
		Trecho trecho = Roteador.trecho(no(ax, az, sr ^ 1), no(pv[0], pv[1], sr ^ 2), sr, pernas);
		if (trecho.comprimento() > SINUOSIDADE_DO_RAMAL * Math.hypot(pv[0] - ax, pv[1] - az)) {
			return null;
		}
		if (!this.travaDoRamal(v, sr, trecho, nos, patios, rodovias, mae, corte * Math.hypot(e[0], e[1]) + 16)) {
			return null;
		}
		int[] u = Roteador.RUMO[c];
		int[] medidas = new int[9];
		for (int i = 0; i <= 8; i++) {
			int a = PLATAFORMA * i / 8;
			medidas[i] = this.chao.applyAsInt(pv[0] + u[0] * a, pv[1] + u[1] * a);
		}
		Arrays.sort(medidas);
		return new Trilho(trecho, Papel.RAMAL, 0, List.copyOf(pernas), MEIA_LARGURA, MEIA_LARGURA, mae, agulha, sentido, Double.NaN, medidas[4] + 1);
	}

	/**
	 * A trava do ramal: tudo a até RAMAL_ALCANCE da vila; longe das outras vilas e das metrópoles; fora do proibido;
	 * sem cruzar linha nenhuma (a mãe, só depois da agulha, 'livreDaMae'), nem o ramal de semente menor de outra vila
	 * (⛑ 07/10/2026, FerroviasTest: com os ramais livres, 11 cruzamentos de ramal com ramal em 1.622 km, o mesmo par
	 * cruzando 2 e 3 vezes; o de semente maior não existe, e a dependência só desce na semente: sem ciclo); a plataforma
	 * longe das rodovias; e, nos últimos FIM_DO_RAMAL, só cruzamento com rodovia a 45° ou mais (critica 3.5).
	 */
	private boolean travaDoRamal(Povoado v, long sr, Trecho t, List<Povoado> nos, List<Patio> patios, List<Trecho> rodovias, Trilho mae,
			double livreDaMae) {
		List<Povoado> outros = new ArrayList<>(nos);
		outros.remove(v);
		if (!this.trava(t, outros, List.of(), patios)) {
			return false;
		}
		double comprimento = t.comprimento();
		double longe = PLATAFORMA_LONGE_DA_RODOVIA + MEIA_LARGURA;
		for (int i = 0; i < t.xs().length; i++) {
			double x = t.xs()[i];
			double z = t.zs()[i];
			if (v.distancia(x - 0.5, z - 0.5) > RAMAL_ALCANCE || v.distancia(x - 0.5, z - 0.5) < v.raio() + PORTA - 1) {
				return false;
			}
			if (t.s()[i] < comprimento - PLATAFORMA) {
				continue;
			}
			for (Trecho r : rodovias) {
				for (int j = 0; j < r.xs().length; j++) {
					double dx = r.xs()[j] - x;
					double dz = r.zs()[j] - z;
					if (dx * dx + dz * dz < longe * longe) {
						return false;
					}
				}
			}
		}
		int r = (int) Math.ceil(RAMAL_ALCANCE) + 1;
		for (Trilho l : this.linhasPerto(v.x() - r, v.z() - r, v.x() + r, v.z() + r, 0)) {
			for (double[] c : cortes(t, l.trecho())) {
				if (l.semente() != mae.semente() || c[0] > livreDaMae) {
					return false;
				}
			}
		}
		for (Trecho rod : rodovias) {
			for (double[] c : cortes(t, rod)) {
				if (c[0] > comprimento - FIM_DO_RAMAL && c[4] < ANGULO_NO_FIM) {
					return false;
				}
			}
		}
		// os ramais das vilas a até 2·RAMAL_ALCANCE, só os de semente menor (pedir os de semente maior faria ciclo)
		int cv = Povoados.CELULA_VILA;
		double alcance = 2 * RAMAL_ALCANCE;
		for (int cx = (int) Math.floor((v.x() - alcance) / cv); cx <= (int) Math.floor((v.x() + alcance) / cv); cx++) {
			for (int cz = (int) Math.floor((v.z() - alcance) / cv); cz <= (int) Math.floor((v.z() + alcance) / cv); cz++) {
				Povoado w = this.povoados.noDaCelula(cx, cz);
				if (w == null || w.tipo() != Tipo.VILA || w.equals(v) || Povoados.mistura(w.semente() ^ SAL_RAMAL) >= sr) {
					continue;
				}
				Trilho outro = this.ramal(w);
				if (outro != null && !cortes(t, outro.trecho()).isEmpty()) {
					return false;
				}
			}
		}
		return true;
	}

	// ============================================================================ os trilhos perto
	/** As linhas (só elas) que passam a até 'folga' do retângulo [x0, x1] × [z0, z1], na ordem da PRIORIDADE. */
	public List<Trilho> linhasPerto(int x0, int z0, int x1, int z1, double folga) {
		return this.perto(x0, z0, x1, z1, folga, false);
	}

	/**
	 * Os trilhos (as linhas, as vias dos pátios e os ramais) que passam a até 'folga' do retângulo, na ordem da
	 * Desenho.PRIORIDADE. O retângulo pequeno (até 8 × 8 regiões, folga até FOLGA_REGIAO) junta as regiões de 256
	 * guardadas; o grande faz a conta direto. Os dois caminhos dão a mesma lista (FerroviasTest).
	 */
	public List<Trilho> trilhosPerto(int x0, int z0, int x1, int z1, double folga) {
		return this.perto(x0, z0, x1, z1, folga, true);
	}

	private List<Trilho> perto(int x0, int z0, int x1, int z1, double folga, boolean todos) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		Collection<Trilho> candidatos;
		if (folga <= FOLGA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 64) {
			Map<Long, Trilho> vistos = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (Trilho t : this.daRegiao(rx, rz, todos)) {
						vistos.putIfAbsent(t.semente(), t);
					}
				}
			}
			candidatos = vistos.values();
		} else {
			candidatos = this.direto(x0 - folga, z0 - folga, x1 + folga, z1 + folga, todos);
		}
		List<Trilho> saida = new ArrayList<>();
		for (Trilho t : candidatos) {
			if (Povoados.indicesPerto(t.trecho(), x0, z0, x1, z1, folga) != null) {
				saida.add(t);
			}
		}
		saida.sort(Desenho.PRIORIDADE);
		return saida;
	}

	/** Os trilhos que passam a até FOLGA_REGIAO da região (rx, rz), guardados; "get, calcular fora, putIfAbsent". */
	private List<Trilho> daRegiao(int rx, int rz, boolean todos) {
		Guardados<Long, List<Trilho>> mapa = todos ? this.trilhosPorRegiao : this.linhasPorRegiao;
		long chave = Desenho.chave(rx, rz);
		List<Trilho> guardada = mapa.get(chave);
		if (guardada != null) {
			return guardada;
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<Trilho> lista = new ArrayList<>();
		for (Trilho t : this.direto(x0 - FOLGA_REGIAO, z0 - FOLGA_REGIAO, x0 + REGIAO - 1 + FOLGA_REGIAO, z0 + REGIAO - 1 + FOLGA_REGIAO, todos)) {
			if (Povoados.indicesPerto(t.trecho(), x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_REGIAO) != null) {
				lista.add(t);
			}
		}
		lista.sort(Desenho.PRIORIDADE);
		return mapa.guardar(chave, lista.isEmpty() ? List.of() : List.copyOf(lista));
	}

	/**
	 * Todos os trilhos que podem passar no retângulo (sem filtrar): as linhas dos pares com uma ponta nos quadrados de
	 * metrópole do retângulo alargado de ALCANCE_DA_LINHA (e os pátios delas) e, se 'todos', os ramais das vilas dos
	 * quadrados do retângulo alargado de RAMAL_ALCANCE. Pela semente, sem repetir.
	 */
	private Collection<Trilho> direto(double x0, double z0, double x1, double z1, boolean todos) {
		Map<Long, Trilho> achados = new TreeMap<>();
		int cel = Povoados.CELULA_METROPOLE;
		Map<Long, Boolean> pares = new HashMap<>();
		for (int cx = (int) Math.floor((x0 - ALCANCE_DA_LINHA) / cel); cx <= (int) Math.floor((x1 + ALCANCE_DA_LINHA) / cel); cx++) {
			for (int cz = (int) Math.floor((z0 - ALCANCE_DA_LINHA) / cel); cz <= (int) Math.floor((z1 + ALCANCE_DA_LINHA) / cel); cz++) {
				Povoado m = this.povoados.metropoleDaCelula(cx, cz);
				if (m == null || !this.comTrem(m)) {
					continue;
				}
				for (Povoado o : this.ligadas(m)) {
					long s = semente(m, o);
					if (pares.putIfAbsent(s, Boolean.TRUE) != null) {
						continue;
					}
					// o par só pode passar aqui se o segmento entre os centros chega a ALCANCE_DO_PAR do retângulo
					if (distanciaAoRetangulo(m, o, x0, z0, x1, z1) > ALCANCE_DO_PAR) {
						continue;
					}
					Linha l = this.linha(m, o);
					if (l == null) {
						continue;
					}
					achados.putIfAbsent(l.trilho().semente(), l.trilho());
					if (todos) {
						// o pátio de cada ponta (um por metrópole), com o tronco aparado: fica a até ALCANCE_DO_PAR deste par
						for (Povoado ponta : new Povoado[] {m, o}) {
							Patio pt = this.patio(ponta);
							if (pt != null) {
								for (Trilho t : pt.trilhos()) {
									achados.putIfAbsent(t.semente(), t);
								}
							}
						}
					}
				}
			}
		}
		if (todos) {
			int cv = Povoados.CELULA_VILA;
			for (int cx = (int) Math.floor((x0 - RAMAL_ALCANCE) / cv); cx <= (int) Math.floor((x1 + RAMAL_ALCANCE) / cv); cx++) {
				for (int cz = (int) Math.floor((z0 - RAMAL_ALCANCE) / cv); cz <= (int) Math.floor((z1 + RAMAL_ALCANCE) / cv); cz++) {
					Povoado v = this.povoados.noDaCelula(cx, cz);
					if (v == null || v.tipo() != Tipo.VILA) {
						continue;
					}
					double dx = Math.max(0, Math.max(x0 - v.x(), v.x() - x1));
					double dz = Math.max(0, Math.max(z0 - v.z(), v.z() - z1));
					if (Math.hypot(dx, dz) > RAMAL_ALCANCE + 1) {
						continue;
					}
					Trilho r = this.ramal(v);
					if (r != null) {
						achados.putIfAbsent(r.semente(), r);
					}
				}
			}
		}
		return achados.values();
	}

	/** A distância do segmento entre os centros de a e b ao retângulo (0 se cruza). */
	private static double distanciaAoRetangulo(Povoado a, Povoado b, double x0, double z0, double x1, double z1) {
		double ax = a.x() + 0.5;
		double az = a.z() + 0.5;
		double bx = b.x() + 0.5;
		double bz = b.z() + 0.5;
		if (corte(ax, az, bx, bz, x0, z0, x1, z0) != null || corte(ax, az, bx, bz, x1, z0, x1, z1) != null
				|| corte(ax, az, bx, bz, x1, z1, x0, z1) != null || corte(ax, az, bx, bz, x0, z1, x0, z0) != null
				|| ax >= x0 && ax <= x1 && az >= z0 && az <= z1) {
			return 0;
		}
		double d = Math.min(Math.min(Roteador.distanciaAoSegmento(x0, z0, ax, az, bx, bz), Roteador.distanciaAoSegmento(x1, z0, ax, az, bx, bz)),
				Math.min(Roteador.distanciaAoSegmento(x0, z1, ax, az, bx, bz), Roteador.distanciaAoSegmento(x1, z1, ax, az, bx, bz)));
		for (double[] p : new double[][] {{ax, az}, {bx, bz}}) {
			double dx = Math.max(0, Math.max(x0 - p[0], p[0] - x1));
			double dz = Math.max(0, Math.max(z0 - p[1], p[1] - z1));
			d = Math.min(d, Math.hypot(dx, dz));
		}
		return d;
	}

	// ============================================================================== a geometria
	/** Onde P0→P1 corta A→B: {t em P0→P1, u em A→B}, os dois de 0 a 1; null se não se cortam (ou são paralelos). */
	public static double[] corte(double p0x, double p0z, double p1x, double p1z, double ax, double az, double bx, double bz) {
		double dx = p1x - p0x;
		double dz = p1z - p0z;
		double ex = bx - ax;
		double ez = bz - az;
		double den = dx * ez - dz * ex;
		if (Math.abs(den) < 1e-12) {
			return null;
		}
		double t = ((ax - p0x) * ez - (az - p0z) * ex) / den;
		double u = ((ax - p0x) * dz - (az - p0z) * dx) / den;
		return t >= 0 && t <= 1 && u >= 0 && u <= 1 ? new double[] {t, u} : null;
	}

	/**
	 * Onde as polilinhas a e b se cortam: {estação em a, estação em b, x, z, θ (o ângulo entre as duas, de 0 a 90°)},
	 * pela estação em a. Caixas de 32 pontos nas duas; o corte num vértice comum (a menos de 2 blocos) conta uma vez.
	 */
	public static List<double[]> cortes(Trecho a, Trecho b) {
		List<double[]> achados = new ArrayList<>();
		double[][] caixasB = caixas(b);
		double[][] caixasA = caixas(a);
		for (int ia = 0; ia < caixasA.length; ia++) {
			for (int ib = 0; ib < caixasB.length; ib++) {
				double[] ca = caixasA[ia];
				double[] cb = caixasB[ib];
				if (ca[2] < cb[0] || cb[2] < ca[0] || ca[3] < cb[1] || cb[3] < ca[1]) {
					continue;
				}
				int fimA = Math.min(a.xs().length - 1, ia * 32 + 32);
				int fimB = Math.min(b.xs().length - 1, ib * 32 + 32);
				for (int i = ia * 32; i < fimA; i++) {
					for (int j = ib * 32; j < fimB; j++) {
						double[] c = corte(a.xs()[i], a.zs()[i], a.xs()[i + 1], a.zs()[i + 1], b.xs()[j], b.zs()[j], b.xs()[j + 1], b.zs()[j + 1]);
						if (c == null) {
							continue;
						}
						double la = a.s()[i + 1] - a.s()[i];
						double lb = b.s()[j + 1] - b.s()[j];
						double ux = (a.xs()[i + 1] - a.xs()[i]) / la;
						double uz = (a.zs()[i + 1] - a.zs()[i]) / la;
						double vx = (b.xs()[j + 1] - b.xs()[j]) / lb;
						double vz = (b.zs()[j + 1] - b.zs()[j]) / lb;
						double teta = Math.toDegrees(Math.acos(Math.min(1, Math.abs(ux * vx + uz * vz))));
						achados.add(new double[] {a.s()[i] + la * c[0], b.s()[j] + lb * c[1], a.xs()[i] + (a.xs()[i + 1] - a.xs()[i]) * c[0],
								a.zs()[i] + (a.zs()[i + 1] - a.zs()[i]) * c[0], teta});
					}
				}
			}
		}
		achados.sort(Comparator.comparingDouble((double[] c) -> c[0]).thenComparingDouble(c -> c[1]));
		List<double[]> juntos = new ArrayList<>();
		for (double[] c : achados) {
			double[] antes = juntos.isEmpty() ? null : juntos.get(juntos.size() - 1);
			if (antes != null && Math.abs(c[0] - antes[0]) < 2 && Math.abs(c[1] - antes[1]) < 2) {
				continue;
			}
			juntos.add(c);
		}
		return juntos;
	}

	/** As caixas {x0, z0, x1, z1} de cada 33 pontos seguidos (os índices 32k a 32k + 32). */
	private static double[][] caixas(Trecho t) {
		int n = t.xs().length;
		int k = Math.max(1, (n - 1 + 31) / 32);
		double[][] caixas = new double[k][];
		for (int c = 0; c < k; c++) {
			double[] cx = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int i = c * 32; i <= Math.min(n - 1, c * 32 + 32); i++) {
				cx[0] = Math.min(cx[0], t.xs()[i]);
				cx[1] = Math.min(cx[1], t.zs()[i]);
				cx[2] = Math.max(cx[2], t.xs()[i]);
				cx[3] = Math.max(cx[3], t.zs()[i]);
			}
			caixas[c] = cx;
		}
		return caixas;
	}

	// ============================================================================== os guardados
	/**
	 * Um mapa guardado (LRU) para várias threads: "get, calcular fora, putIfAbsent" (nunca computeIfAbsent: a conta de
	 * um pede a de outro no mesmo mapa). A conta é pura: duas threads chegam no mesmo valor, e fica o primeiro.
	 */
	static final class Guardados<K, V> {
		private final Map<K, V> mapa;

		Guardados(int maximo) {
			this.mapa = new LinkedHashMap<>(256, 0.75F, true) {
				@Override
				protected boolean removeEldestEntry(Map.Entry<K, V> mais) {
					return this.size() > maximo;
				}
			};
		}

		V get(K chave) {
			synchronized (this.mapa) {
				return this.mapa.get(chave);
			}
		}

		V guardar(K chave, V valor) {
			synchronized (this.mapa) {
				V antes = this.mapa.putIfAbsent(chave, valor);
				return antes != null ? antes : valor;
			}
		}
	}
}
