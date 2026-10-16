package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.carros.Avioes.Andar;
import com.devilsden.carros.Avioes.Cena;
import com.devilsden.carros.Avioes.Contexto;
import com.devilsden.carros.Avioes.Lote;
import com.devilsden.carros.Avioes.Mesa;
import com.devilsden.carros.CenasDosAvioes.Ficha;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.FaixaDoAviao;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Destroco;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.PoseDaCauda;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O AVIÃO E OS CARROS DA QUEDA DENTRO DA METRÓPOLE (M4A2h-d, 10/10/2026; o plano do M4A2h, 3.8, 3.9 e 5.5, com a crítica, 2, 7, 8, 11 e 13;
 * o pedido do dono: um avião grande caindo dentro de 1 em cada 20 metrópoles, "levando tudo com ele"). Conta pura, no nível 3: lê o plano
 * da queda das Ruínas (QuedaNaMetropole.Plano: a linha, o toque T, a parada S, os destroços do ar, a cauda, o fogo, o núcleo, as zonas) e
 * põe o avião com as CENAS DE HOJE (as famílias, a ficha, a pintura, o desgaste do destroço, o queimado, as seções soltas acomodadas, os
 * grupos deitados de barriga, as peças e os miúdos) no CHÃO DA METRÓPOLE (ChaoDaMetropole: o topo do núcleo pela conta, a rua pela regra
 * da Estrada, o chão do desenho do prédio arrasado, o obstáculo da coluna proibida; os andares dos prédios das cenas pelo Contexto). ⚑ Os
 * números que não são do plano nem do estudo são proposta do agente.
 * <p>
 * O AVIÃO É O DA FAIXA (o plano, 3.2): a família, os tonéis e a ponta da variante que as Ruínas sortearam (FaixaDoAviao.Variante), a ficha
 * D3 pelo sal da cena (0xCA77_0018), a pintura da cidade (a cor dela; a classe internacional no jato largo e no avião do aeroporto
 * internacional). A cena é a do ACIDENTE (o mod Carros não queima o chão: o chão queimado é do ObrasDaQueda, a parte c, com o raio das
 * Ruínas, de 22 a 35 no jato largo, sem o teto de 25 das cenas do aeroporto: a crítica, 8 e 19); as seções e as peças dentro do fogo das
 * Ruínas (noFogo) ficam queimadas.
 * <p>
 * A ORDEM DA CIDADE (o plano, 4.7, com a crítica, 7: DUAS ESCALAS):
 * <ul>
 * <li>as PEÇAS DO AR, só por um acontecimento do plano, caindo debaixo dele: a asa de fora onde quebrou pela resistência (o Destroco
 * ASA_DE_FORA, na coluna livre que as Ruínas acharam ao pé da fachada), a asa inteira que quebrou na raiz em T, o motor no prédio que o
 * arrancou (sem coluna livre, no alto do prédio: o andar dele), os painéis de cada corte no ar (metade deles);</li>
 * <li>as PEÇAS DO CHÃO, na escala u (0 em T, 1 em S): a fuselagem em 2 a 4 pedaços de barriga (o jato largo 3 ou 4, o médio 2 ou 3, o
 * regional e o turbo-hélice 2), o do tonel da asa de 0,8 a 0,95 (com o que ficou das asas; com fogo, o TONEL_ASA NO CENTRO DO FOGO das
 * Ruínas, o plano, 3.9, e os pedaços da frente na frente dele), os de trás de 0,6 a 0,8, cada pedaço atrás do de antes (pela grade), o do
 * NARIZ com a frente de 0,92 a 1, contra a última fachada, nada dele além de S (na parada no prédio, dentro do térreo dele: o andar do
 * prédio da parada), meio coberto em 40%; a CAUDA de 0,55 a 0,8 e atrás da fuselagem, de pé, deitada ou PRESA no prédio de alto
 * cortado (os 3 pontos de baixo na laje que ficou: o andar do prédio; se a laje não serve, deitada); os MOTORES jogados para a frente, de 0,85 a 1,15 e de 6 a 20 de lado (os que chegaram ao chão);
 * o trem de 0,4 a 1,05; os painéis de 0 a 0,7; as poltronas e os contêineres de 0,6 a 1; de lado, o σ = 3 + 0,08·d cortado na meia
 * largura da faixa ali; o RASTRO no piso de cada rasgo e de cada alto cortado (a crítica, 13: de 0 a 2 peças e de 3 a 12 miúdos), só
 * onde o corte abre (noCorte).</li>
 * </ul>
 * Pela grade, o avião espalhado de T a S; pela avenida, o partido em S (os pedaços juntos, girados de 3 a 10 graus); nos dois, a ORDEM
 * DO CHÃO POSTA (CenaDaCidade.cabeNaOrdem): nenhum tonel na frente do nariz posto, a cauda atrás de toda seção da fuselagem posta. No
 * mergulho, o nariz cravado na cratera ou, quando a cauda do plano é a de pé, "o que caiu do céu" (a cauda de pé à frente da cratera,
 * em D ou na meia cratera), com os pontos de impacto das Ruínas (CenasDasQuedas.Lugar). As seções soltas na cidade deitam com o
 * comprido ao longo da rua (giroNaRua).
 * A SAÍDA: sem nenhum pedaço da fuselagem posto, o destroçado de T a S na ordem da cidade (o tDoPapel como parâmetro: ordem); no
 * mergulho do nariz cravado, o nariz na cratera sem a fração do resto; e senão só as peças e os miúdos.
 * <p>
 * OS CARROS (o plano, 3.8; a crítica, 11): o FILTRO ÚNICO do Estacionar (engole, no Estacionar.veiculosDoChunk) tira todo veículo de
 * antes (a Frota, a rotatória, as vagas, a frente dos prédios, as motos e as bicicletas, as paleteiras) cuja pegada encosta no núcleo, num
 * monte, no voo baixo ou na ASA BAIXA (as zonas do plano: nenhum carro inteiro debaixo da asa), ou que encosta no avião ou num jogado. Dos
 * carros da Frota que a queda tirou e que o AVIÃO VARREU (o núcleo, o voo baixo, a asa baixa: o do monte some debaixo do entulho), o
 * sorteio manda 60% voltarem JOGADOS (o sal 0xCA77_0019; voltam os que acham lugar, e a rua da cidade ao lado do sulco é estreita: o doc
 * 13, Medido): empurrados na frente do nariz posto ou jogados de lado, ao lado de onde estavam (de 2 a 10 além da faixa da fuselagem, ou
 * além de onde estavam debaixo da asa; girados de 30 a 150 graus), capotados (35%), de lado (35% e mais os 15% da diagonal, que pede um
 * apoio que a cidade não tem) ou de rodas
 * (15%), com os amassados pesados, nunca no núcleo nem num monte; dentro do fogo, o QUEIMADO BARATO, sem arte nova (a cor queimada do
 * PinturasDeAviao, a ferrugem 3, sem vidro, só os aros); o ônibus, tombado.
 * <p>
 * MEIO COBERTOS (como no ermo, o Quedas): em volta de 35% das seções soltas e das peças (e do nariz em 40%), o monte na célula de cima do
 * núcleo, em 70% das vizinhas livres: de ENTULHO em metade das quedas, do chão do bioma na outra metade, o chão queimado no núcleo
 * queimado (o sal 0xCA77_001A).
 * <p>
 * Calculado uma vez por queda e guardado ("get, calcular fora, putIfAbsent"); cada chunk põe só o que é dele (Estacionar): a ordem dos
 * chunks não muda nada. Nas 19 de cada 20 cidades e no ermo nada muda (o QuedasTest, o AvioesDeAntesTest e o FrotaSemAQuedaTest).
 */
public final class QuedasNaMetropole {
	public static final long SAL_CENA = 0xCA77_0018L;
	public static final long SAL_JOGADOS = 0xCA77_0019L;
	public static final long SAL_MONTES = 0xCA77_001AL;
	// ---------------------------------------------------------------------------- os números (o plano, 4.7 e 4.8; ⚑ o resto)
	/** Os pedaços da fuselagem por família (na ordem da FaixaDoAviao.MEDIDAS: o turbo-hélice, o regional, o médio, o largo): {de, até}. */
	static final int[][] PEDACOS = {{2, 2}, {2, 2}, {2, 3}, {3, 4}};
	/** As peças e os miúdos por família ({de, até}; o plano, 4.7). */
	static final int[][] PECAS = {{10, 24}, {10, 24}, {16, 34}, {22, 45}};
	static final int[][] MIUDOS = {{30, 80}, {30, 80}, {40, 120}, {60, 160}};
	/** A ordem da cidade, na escala u (o plano, 4.7, com a crítica, 7). */
	static final double[] NARIZ = {0.92, 1.0};
	static final double[] TONEL_DA_ASA = {0.80, 0.95};
	static final double[] FUSELAGEM_DE_TRAS = {0.60, 0.80};
	static final double[] CAUDA = {0.55, 0.80};
	static final double[] MOTORES = {0.85, 1.15};
	static final double[] LADO_DOS_MOTORES = {6, 20};
	static final double[] TREM = {0.40, 1.05};
	static final double[] PAINEIS = {0, 0.70};
	static final double[] POLTRONAS = {0.60, 1.0};
	/**
	 * Pela avenida, o partido em S: os pedaços de 0,75 a 0,95 (o nariz na frente, de 0,93 a 1), girados de 3 a 10 graus. ⛑ 10/10/2026, a
	 * sonda: com os do partido do aeroporto (de 0,85 a 1, girados de 5 a 35 graus), na avenida de 15 de largura os pedaços se encostavam
	 * e saíam da rua, e 16 de 40 quedas pela avenida ficavam sem nenhum pedaço da fuselagem.
	 */
	static final double[] PARTIDO = {0.75, 0.95};
	static final double[] NARIZ_DO_PARTIDO = {0.93, 1.0};
	static final double[] GIRO_DO_PARTIDO = {3, 10};
	/**
	 * Pela grade, cada pedaço girado até isto (graus) do rumo do deslize. ⛑ 10/10/2026, a primeira sonda (o mundo 11 com a chave, 115
	 * quedas): com 15, quase nenhum pedaço cabia no sulco que a fuselagem cavou (7 de largura no jato largo, a fuselagem 5,6) nem na rua
	 * estreita dos dois lados dele.
	 */
	static final double GIRO_DA_GRADE = 8;
	/**
	 * As tentativas de cada pedaço deitado: {o passo ao longo da linha (em 4 blocos), a fração do giro sorteado, a fração do lado sorteado}:
	 * o sorteado; menos girado, no eixo; reto, um pouco para a frente e para trás; reto, mais para trás.
	 */
	static final double[][] TENTATIVAS_DO_PEDACO = {{0, 1, 1}, {0, 0.4, 0}, {0, 0, 0}, {0.5, 0, 0}, {-0.5, 0, 0}, {-1.25, 0, 0}, {-2, 0, 0},
		{-3, 0, 0}};
	/**
	 * As do pedaço do TONEL DA ASA com fogo (posto primeiro, no centro do fogo: o plano, 3.9): em volta do centro, para a frente e para
	 * trás, até 6 blocos (⛑ 10/10/2026, a revisão: com as do pedaço, só para trás e até 12, o tonel saía da metade do raio do fogo).
	 */
	static final double[][] TENTATIVAS_DO_TONEL = {{0, 1, 1}, {0, 0.4, 0}, {0, 0, 0}, {0.5, 0, 0}, {-0.5, 0, 0}, {1, 0, 0}, {-1, 0, 0},
		{1.5, 0, 0}, {-1.5, 0, 0}};
	/**
	 * O quanto as CAIXAS DA COLISÃO do pedaço deitado podem entrar no chão da cidade nos 3 apoios (blocos; o partido do aeroporto, 0,25:
	 * CenasDosAvioes.DENTRO_DO_CHAO_DEITADO). ⛑ 10/10/2026, a sonda: o chão do sulco desce em degraus de 1 bloco ao longo da rua (o greide),
	 * e as caixas (mais grossas que o desenho nas quinas) entravam de 0,6 a 1,9 no degrau; quem decide é o DESENHO (encostar: nada dele no
	 * chão, a face de baixo a até 0,85; as células dentro do chão saem do lote).
	 */
	static final double DENTRO_DO_CHAO_DA_CIDADE = 1.5;
	/** O vão entre um pedaço da fuselagem e o de trás dele, pela grade (blocos: a FOLGA das caixas e um pouco). */
	static final double VAO_DOS_PEDACOS = 1.0;
	/**
	 * Os giros do grupo deitado pela pose direta ({a inclinação a mais, a rolagem a mais}, graus), em volta da inclinação do chão entre as
	 * pontas: o fundo do sulco desce em degraus de 1 bloco ao longo da rua, e o pedaço reto que passa por um degrau pende mais de 0,85
	 * sobre o de baixo (a regra da face de baixo); inclinado, ele apoia na quina do degrau e no de baixo.
	 */
	static final double[][] GIROS_DO_DEITADO = {{0, 0}, {3, 0}, {-3, 0}, {0, 4}, {0, -4}};
	/** Os da cauda de pé (sem a rolagem: a deriva fica para cima; ⛑ 10/10/2026, o custo). */
	static final double[][] GIROS_DA_CAUDA = {{0, 0}, {3, 0}, {-3, 0}};
	/**
	 * A seção solta do chão que não coube no lugar dela tenta estes passos ao longo da linha (blocos): o chão da cidade é picado (o lote de
	 * pé, a laje que a conta não sabe, a mobília), e a busca em volta (a secaoSolta) não sai do quarteirão.
	 */
	static final double[] PASSOS_DA_SOLTA = {0, -5, 5};
	/**
	 * Os da cauda deitada (a cauda fica para trás: mais passos para trás). ⛑ 10/10/2026, a revisão: com os da seção solta, a seção da
	 * cauda ficava em ~1 de cada 4 rasantes (o fundo do sulco em degraus atrás da fuselagem).
	 */
	static final double[] PASSOS_DA_CAUDA = {0, -5, 5, -10, -15};
	/** Os do pedaço do nariz posto seção a seção: nada além de S, então só para trás (Regra.NARIZ_ATE_S). */
	static final double[] PASSOS_DO_NARIZ = {0, -5, -10};
	/** A fração do resto do avião que o nariz cravado do mergulho precisa pôr na cidade (a do ermo, 0,5: CenasDasQuedas.Lugar.resto). */
	static final double RESTO_DO_CRAVADO = 0.25;
	/**
	 * Onde o caiu do céu tenta a cauda de pé, de D (o destroço principal planejado) no rumo do voo, um depois do outro: {crateras, blocos a
	 * mais}: à frente da cratera (a cratera mais 5, o de antes), em D e na meia cratera. ⛑ 10/10/2026, a segunda revisão: só à frente da
	 * cratera, a cauda de pé coube em 1 de 8 quedas (o lote do arrasado do mergulho ainda é telhado sem a parte b, e a rua é estreita); com
	 * D e a meia cratera depois, a sonda pôs 6 de 8.
	 */
	static final double[][] PRINCIPAIS_DA_CAUDA = {{1, 5}, {0, 0}, {0.5, 0}};
	/** O jeito do nariz cravado posto pela saída, sem a fração do resto (CenaDaCidade.cravadoSemOResto). */
	static final String CRAVADO_SEM_O_RESTO = "cravado_sem_o_resto";
	/**
	 * O quanto o meio de um tonel pode ficar na frente do meio do nariz posto (blocos: o deslize do grupo, CenasDosAvioes.DESLIZES, meio
	 * bloco; a regra NARIZ_NA_FRENTE).
	 */
	static final double FOLGA_DO_NARIZ = 0.5;
	/**
	 * Quantas vezes a cena tenta o TOMBO (a CenasDosAvioes.secaoSolta: a busca de perto e a seção tombada sobre o degrau do chão) quando a
	 * seção solta não acha lugar plano em volta. ⛑ 10/10/2026, o perfil da sonda (115 quedas): o tombo em cada passo de cada seção sem
	 * lugar custava ~45% da conta (o plano, 4.9: 150 ms por queda) e quase nunca cabia; agora, um por seção, e até tantos por queda.
	 */
	static final int TOMBOS_DA_CENA = 16;
	/**
	 * O teto dos TOMBOS NO CHÃO DO LUGAR da queda (Mesa.tombosDoLugar: cada seção solta tombada sobre o degrau, na cena e na saída; o
	 * aeroporto e o ermo, sem teto). ⛑ 10/10/2026, o perfil da sonda: ~90 tombos por queda, quase todos recusados, eram ~30% da conta.
	 */
	static final int TOMBOS_NO_LUGAR = 32;
	/**
	 * O giro da cauda de pé e da presa em volta do rumo (graus, de cada lado). ⛑ 10/10/2026, a sonda: com ±40 (o de pé) e ±30 (a presa),
	 * o grupo da cauda, largo pelos profundores, saía do sulco e do lote, e nenhuma ficava de pé.
	 */
	static final double GIRO_DA_CAUDA = 12;
	/** A fração do sorteio do rumo da seção solta que fica na cidade (o giroDaSolta sorteia ±40 graus; aqui, ±12: a rua é estreita). */
	static final double GIRO_NA_RUA = 0.3;
	/**
	 * As tentativas da cauda de pé e da presa (as do ermo e do aeroporto, 6: CenasDosAvioes.CAUDA_DE_PE; ⛑ 10/10/2026, o custo): as
	 * primeiras CAUDA_COM_PROFUNDORES com os profundores; as outras, sem eles (soltos ao lado).
	 */
	static final int CAUDA_TENTATIVAS = 3;
	static final int CAUDA_COM_PROFUNDORES = 1;
	/**
	 * Os BURACOS DO NARIZ na cratera do mergulho: {a fração do raio da cratera à frente de D, de través em blocos}; o primeiro é o de sempre
	 * (o do ermo, a 0,45). ⛑ 10/10/2026, a integração: a cratera da cidade é a tigela em degraus de 1 bloco das Ruínas (no ermo, o buraco do
	 * nariz tem o fundo plano), e em 2 dos 13 narizes cravados do mundo 11 nenhuma das 50 poses do nariz encostava (o "chão mole": a face de
	 * baixo sobre dois degraus); ⚑ proposta do agente: os de perto, um pouco mais para dentro, para fora e de lado.
	 */
	static final double[][] BURACOS_DO_NARIZ = {{0.45, 0}, {0.3, 0}, {0.6, 0}, {0.45, -1.5}, {0.45, 1.5}};
	/** Os lugares da cauda presa no leito do plano a partir do meio dele: {ao longo do rumo, de través} (blocos; a integração, 10/10/2026). */
	static final double[][] PASSOS_NO_LEITO = {{0, 0}, {-1.5, 0}, {1.5, 0}, {0, -1}, {0, 1}};
	/** O passo dos lugares da cauda deitada no leito (blocos; a revisão da integração, 11/10/2026). */
	static final double LUGAR_NO_LEITO = 1.5;
	/**
	 * As vezes que a saída tenta o destroçado (o do aeroporto e do ermo tenta 3: VEZES_DO_DESTROCADO). ⛑ 10/10/2026, o perfil da sonda: a
	 * saída custava um terço da conta e quase nunca cabia (o chão picado da cidade): uma vez, e depois só as peças.
	 */
	static final int VEZES_DA_SAIDA = 1;

	/**
	 * O retângulo do grupo deitado (de 'atras' atrás a 'frente' na frente do meio (x, z), no rumo 'fr', 'meia' de cada lado) tem o chão
	 * conhecido em toda coluna? A amostra a cada meio bloco: a conta barata antes do desenho (o grupo que passa por cima de um lote de pé ou
	 * de uma laje que a conta não sabe não cabe de todo jeito: a coluna proibida).
	 */
	static boolean retanguloNoChao(ChaoDosAvioes chao, double x, double z, double[] fr, double frente, double atras, double meia) {
		for (double a = -atras; a <= frente + 1e-9; a += 0.5) {
			for (double l = -meia; l <= meia + 1e-9; l += 0.5) {
				double px = x + fr[0] * a - fr[1] * l;
				double pz = z + fr[1] * a + fr[0] * l;
				if (chao.coluna((int) Math.floor(px), (int) Math.floor(pz)) == null) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * A FACE DE BAIXO dos objetos do lote do índice 'desde' em diante (o desenho a até meio bloco do ponto mais baixo deles, coluna a
	 * coluna: a do contrato) fica só sobre colunas que a conta conhece? Senão (pendurada sobre o lote de pé, o monte da queda ou o que a
	 * conta não sabe, onde o chão de verdade fica embaixo da altura do obstáculo), eles saem do lote. ⛑ 10/10/2026, a revisão: a peça
	 * apoiada no piso de um lote ou na rua, com a beirada sobre o monte (o obstáculo à altura dela; a rua de verdade, um bloco abaixo) ou
	 * sobre a coluna entre a rua e o lote, passava pelo peloDesenho (o vão contra o obstáculo) e o contrato a pegava. Só na cidade: as
	 * cenas do aeroporto e do ermo ficam como estão.
	 */
	static boolean faceNoChao(Lote l, int desde, ChaoDosAvioes chao) {
		if (l.tamanho() <= desde) {
			return true;
		}
		double[] d = CenasDosAvioes.desenho(l.carros.subList(desde, l.tamanho()), true);
		Map<Long, Double> menor = new HashMap<>();
		double baixo = Double.MAX_VALUE;
		for (int i = 0; i < d.length; i += 3) {
			menor.merge(ChaoDaMetropole.chave((int) Math.floor(d[i]), (int) Math.floor(d[i + 2])), d[i + 1], Math::min);
			baixo = Math.min(baixo, d[i + 1]);
		}
		for (Map.Entry<Long, Double> e : menor.entrySet()) {
			if (e.getValue() < baixo + 0.5 && chao.coluna((int) (e.getKey() >> 32), (int) (long) e.getKey()) == null) {
				l.cortar(desde);
				return false;
			}
		}
		return true;
	}

	/** Todas as colunas a até 'r' de (x, z) têm o chão conhecido (nenhuma proibida)? */
	static boolean chaoEmVolta(ChaoDosAvioes chao, double x, double z, double r) {
		for (int bx = (int) Math.floor(x - r); bx <= (int) Math.floor(x + r); bx++) {
			for (int bz = (int) Math.floor(z - r); bz <= (int) Math.floor(z + r); bz++) {
				double dx = Math.max(0, Math.max(bx - x, x - bx - 1));
				double dz = Math.max(0, Math.max(bz - z, z - bz - 1));
				if (dx * dx + dz * dz <= r * r && chao.coluna(bx, bz) == null) {
					return false;
				}
			}
		}
		return true;
	}
	/** O nariz meio coberto (o plano, 4.7); as outras seções soltas e as peças, como no ermo (Quedas.MEIO_COBERTA). */
	static final double NARIZ_COBERTO = 0.40;
	/** Os painéis que caem de cada corte no ar (a crítica, 7: as peças do ar só por um acontecimento). */
	static final double PAINEL_DO_CORTE = 0.5;
	/** O rastro no piso de cada rasgo e de cada alto cortado (a crítica, 13): as peças e os miúdos {de, até}, até 6 de lado da linha. */
	static final int[] PECAS_DO_RASGO = {0, 2};
	static final int[] MIUDOS_DO_RASGO = {3, 12};
	static final double LADO_DO_RASGO = 6;
	/** Os lugares que cada peça do rastro tenta, e as vezes que os miúdos sorteiam cada ponto pedido (só no corte: noCorte). */
	static final int TENTATIVAS_DO_RASTRO = 12;
	/** Os carros jogados (o plano, 4.8): voltam 60%; de lado, de 2 a 10 além da faixa da fuselagem, girados de 30 a 150 graus. */
	static final double VOLTAM = 0.60;
	static final double[] ALEM_DA_FUSELAGEM = {2, 10};
	static final double[] GIRO_DO_JOGADO = {30, 150};
	/** Empurrados na frente do nariz, de 0 a 4 (o carro que estava a até PERTO_DO_NARIZ da ponta dele, ao longo da linha). */
	static final double[] NA_FRENTE_DO_NARIZ = {0, 4};
	static final double PERTO_DO_NARIZ = 12;
	/**
	 * Os LUGARES de cada jogado (blocos, depois do sorteado; cada um preso na faixa dele): na frente do nariz {a mais na frente, de lado};
	 * de lado {a mais além da fuselagem, adiante ao longo da linha}. ⛑ 10/10/2026, a revisão: com o lugar sorteado e 5 passos em volta, só
	 * 57 dos 387 tirados voltavam (1.244 recusas "jogado_sem_chao": o lote de pé ao lado do sulco).
	 */
	static final double[][] LUGARES_NA_FRENTE = {{0, 0}, {2, 0}, {-2, 0}, {0, 2.5}, {0, -2.5}};
	static final double[][] LUGARES_DE_LADO = {{0, 0}, {-4, 0}, {4, 0}, {0, -5}, {0, 5}, {-8, 0}, {-4, -5}, {-4, 5}};
	/** As poses dos jogados, acumuladas: capotado 35, de lado 35, na diagonal 15 (de lado: sem o apoio), de rodas 15 (o plano, 4.8). */
	static final double[] POSES = {0.35, 0.70, 0.85};
	/** O quanto além da extensão da queda o chunk procura o que é dela (o veículo maior). */
	static final int ALCANCE = TipoDeCarro.ALCANCE + 8;

	/**
	 * As REGRAS DA CENA que os testes desligam SÓ PARA A PROVA (o molde do QuedaNaMetropole.Regras: a regra desligada deixa passar o que ela
	 * proíbe; nunca no jogo). Desde a revisão do M4A2h-d (10/10/2026): NARIZ_ATE_S (o pedaço do nariz que não coube inteiro vai seção a
	 * seção pelo MEIO dele, sem o passo para a frente; desligada, a conta de antes: a frente usada como meio, e o nariz passava de S),
	 * TONEL_NO_FOGO (o TONEL_ASA no centro do fogo das Ruínas, o plano, 3.9; desligada, o sorteio de antes, de 0,8 a 0,95, com o lado
	 * sorteado) e RASTRO_NO_CORTE (o rastro do rasgo só onde o corte abre; desligada, a até 6 de lado em qualquer lugar do lote). Desde a
	 * segunda revisão (10/10/2026): JOGADOS_VARRIDOS (só volta jogado o carro que o avião varreu, ao lado de onde estava: antes de T, pela
	 * reta do voo; desligada, a conta de antes: o do monte também, e o u travado em T), CAUDA_ATRAS (a cauda do chão atrás do meio de toda
	 * seção da fuselagem posta, também pela avenida; desligada, o sorteio cru de 0,75 a 0,9 no partido), NARIZ_NA_FRENTE (nenhum tonel na
	 * frente do meio do nariz posto além da FOLGA_DO_NARIZ; o pedaço do nariz seção a seção segue o recuo do nariz, e o fim de cada pedaço
	 * sai das seções postas; desligada, a conta de antes) e MERGULHO_NA_CIDADE (o caiu do céu tenta D e a meia cratera depois do lugar à
	 * frente dela; o nariz cravado sem a exigência do resto antes de só as peças; desligada, a conta de antes). Desde a integração do M4A2h
	 * (10/10/2026): CAUDA_NO_LEITO (a cauda presa no leito do plano, onde a parte b desce o corte até a laje; desligada, a conta de antes: o
	 * meio da passagem da linha pelo lote, que pode nem cruzar o lote) e LAJE_NA_BEIRA (o chão conta a laje solta de asfalto rachado da
	 * beira do núcleo, QuedaNaMetropole.Plano.lajeSolta, meio bloco acima do topo; desligada, o topo só, e a peça deitada em cima dela entra
	 * meio bloco nela: a prova do contrato) e BURACOS_DO_NARIZ (o nariz cravado tenta os buracos de perto na cratera, BURACOS_DO_NARIZ;
	 * desligada, só o de sempre, e 2 dos 13 narizes do mundo 11 caem em só as peças). Desde a revisão da integração (11/10/2026):
	 * DEITADA_NO_LEITO (a presa que não cabe, ou o grupo da cauda sem a deriva, deita as seções soltas no leito; desligada, a conta de
	 * antes: deitada no chão do sulco, pelo uDaCauda, e o leito que a parte b abriu fica vazio) e PRESA (a cena tenta a presa; desligada SÓ na
	 * prova da deitada no leito: a presa que não coube, em toda queda que a pede). Desde a revisão da revisão (11/10/2026): SOBRA_DO_LEITO
	 * (a seção do grupo da cauda sem lugar plano no leito tenta o tombo no meio dele e, sem ele, vai ao chão do sulco pela deitada de sempre;
	 * desligada, a conta de antes: com uma seção no leito, as outras somem do avião). Desde a primeira rodada no jogo (11/10/2026):
	 * BURACO_ABERTO (o buraco da pista é o obstáculo no fundo dele: o ar do piso.buraco; desligada, o chão de antes, o asfalto inteiro, e o
	 * carro jogado em cima do buraco fica pendurado), PECA_APOIADA (a peça solta com o centro de massa em cima do que encosta,
	 * Mesa.pecaApoiada; desligada, a de antes: encostada só na beira da laje de meio bloco, o resto até 0,85 no ar; o carro jogado fica
	 * como está: com a regra, um terço deles deixava de voltar, e o vão de 1 bloco do jogo era só das peças) e
	 * POSTAS_DO_MERGULHO (as seções que a cena do ermo põe no mergulho e na saída anotadas pelo papel, a cauda inclusive; desligada, a de
	 * antes: nenhuma, e a câmera da cauda dizia "a cena pôs null").
	 */
	enum Regra { NARIZ_ATE_S, TONEL_NO_FOGO, RASTRO_NO_CORTE, JOGADOS_VARRIDOS, CAUDA_ATRAS, NARIZ_NA_FRENTE, MERGULHO_NA_CIDADE, CAUDA_NO_LEITO,
		LAJE_NA_BEIRA, BURACOS_DO_NARIZ, DEITADA_NO_LEITO, PRESA, SOBRA_DO_LEITO, BURACO_ABERTO, PECA_APOIADA, POSTAS_DO_MERGULHO, CAUDA_NA_FAIXA,
		PEDACO_AO_LADO, ASAS_NA_FAIXA, CAUDA_NA_CAMA }

	/**
	 * O AVIÃO NA FAIXA LARGA (a catástrofe, 11/10/2026: o plano das Ruínas abre o chão da largura do avião, o impacto, a asa no deslize e o
	 * leque; ⚑ proposta do agente): o que não coube no sulco tenta o chão plano ao lado dele (as Regras CAUDA_NA_FAIXA, PEDACO_AO_LADO e
	 * ASAS_NA_FAIXA). A CAUDA DE PÉ tenta CAUDA_NA_FAIXA lugares de cada lado, alternando, a meia largura dela mais a beira do sulco de lado
	 * (a cada CAUDA_PASSO_DE_LADO blocos mais longe), girada até GIRO_DA_CAUDA_NA_FAIXA; os PEDAÇOS da fuselagem, um de cada lado, ao lado
	 * da beira do sulco (escorregaram para fora dele); as ASAS que não acharam lugar onde caíram, no IMPACTO (de ASA_NO_IMPACTO da meia
	 * envergadura depois de T, de LADO_DA_ASA_NO_IMPACTO dela de lado, no lado dela). E a CAUDA DE PÉ tenta primeiro a CAMA DA CAUDA do plano
	 * (QuedaNaMetropole.Plano.camaDaCauda: o chão raspado plano ao lado do sulco; CAUDA_NA_CAMA), no rumo do deslize, com os profundores e
	 * depois sem eles.
	 */
	static final int CAUDA_NA_FAIXA = 6;
	static final double CAUDA_PASSO_DE_LADO = 3;
	static final double GIRO_DA_CAUDA_NA_FAIXA = 25;
	static final double[] ASA_NO_IMPACTO = {0.1, 0.6};
	static final double[] LADO_DA_ASA_NO_IMPACTO = {0.35, 0.75};

	private static final Map<Long, Plano> GUARDADOS = new ConcurrentHashMap<>();

	private QuedasNaMetropole() {
	}

	// ================================================================================================== o que o mundo lê

	/** Um bloco do monte de meio cobrir: o chão do bioma (0), o entulho (1) ou o chão queimado (2). */
	public record Monte(int x, int y, int z, int bloco) {
	}

	/**
	 * Onde a cena pôs cada seção (os testes da ordem da cidade): o papel, o papel dela na cena ("nariz", "tonel_da_asa" e "fuselagem": os
	 * pedaços da fuselagem; "cauda", "asa", "motor"), o pedaço da fuselagem (0 o do nariz, na ordem da quebra; −1 nas outras), o u pedido
	 * (0 em T, 1 em S; NaN nas do ar e no mergulho), o jeito ("chao": na escala u; "ar": por um acontecimento do plano; "predio": no andar
	 * de um prédio), a semente do prédio do acontecimento (0 sem), o lado (−1, 0, 1) e o MEIO {x, z} de onde ela ficou (o Carro posto).
	 */
	public record Posta(Papel papel, String naCena, int pedaco, double u, String jeito, long predio, int lado, double x, double z) {
	}

	/**
	 * O que a cena fez (as medidas e os testes): o jeito do avião, se a fuselagem ficou no partido em S (pela avenida; falso quando ela
	 * foi espalhada de T a S, como pela grade), os pedaços da fuselagem ({do meio até a frente, do meio até o fim}, blocos, na ordem da
	 * quebra: a geometria, postos ou não), a pose da cauda que ficou (null sem cauda), o maior vão dos 3 apoios da cauda presa até a laje
	 * (NaN sem ela), as seções pedidas e postas, as postas e onde, os rasgos e os com o rastro, os carros tirados, os varridos (os que o
	 * avião varreu: os que podem voltar), os jogados e os queimados, as recusas e o custo (ms).
	 */
	public record Medidas(String jeito, boolean partido, List<double[]> pedacos, PoseDaCauda cauda, double apoiosDaCauda, int pedidas, int postas,
			List<Posta> onde, int rasgos, int comRastro, int tirados, int varridos, int jogados, int queimados, Map<String, Integer> recusas, double ms,
			Map<String, Double> tempos) {
	}

	/**
	 * O plano do avião de uma queda na metrópole: a queda (as Ruínas), o plano dos aviões da mesa (as seções, as peças, os miúdos: o
	 * avião; os jogados ficam à parte), os carros jogados, os carros da Frota que a queda tirou (os de antes), os montes e as medidas.
	 */
	public record Plano(QuedaNaMetropole.Plano queda, Avioes.Plano avioes, List<Avioes.PecaSolta> jogados, List<Carro> tirados, List<Monte> montes,
			Medidas medidas) {
		/** O avião (o resumo), ou null se nada coube. */
		public Avioes.Aviao aviao() {
			return this.avioes.avioes().isEmpty() ? null : this.avioes.avioes().get(0);
		}

		/** As caixas de tudo o que a queda pôs (o avião e os jogados: o filtro dos veículos de antes). */
		List<CaixaAlta> caixas() {
			return this.avioes.caixas();
		}
	}

	/** O que o chunk põe das quedas nas metrópoles perto: o avião (junto com os dos aeroportos), os jogados, os montes; e os planos (o filtro). */
	public record NoChunk(Avioes.NoChunk avioes, List<Avioes.PecaSolta> jogados, List<Monte> montes, List<Plano> planos) {
		static final NoChunk NADA = new NoChunk(new Avioes.NoChunk(List.of(), List.of(), List.of(), List.of()), List.of(), List.of(), List.of());

		/** Os aviões dos aeroportos com os das quedas nas metrópoles (o Estacionar põe tudo do mesmo jeito). */
		public Avioes.NoChunk junto(Avioes.NoChunk outros) {
			if (this.avioes.vazio()) {
				return outros;
			}
			List<Avioes.Secao> s = new ArrayList<>(outros.secoes());
			s.addAll(this.avioes.secoes());
			List<Avioes.PecaSolta> p = new ArrayList<>(outros.pecas());
			p.addAll(this.avioes.pecas());
			List<Avioes.Miudo> m = new ArrayList<>(outros.miudos());
			m.addAll(this.avioes.miudos());
			List<int[]> q = new ArrayList<>(outros.queimar());
			q.addAll(this.avioes.queimar());
			return new Avioes.NoChunk(s, p, m, q);
		}

		/** O FILTRO ÚNICO: o veículo de antes sai (QuedasNaMetropole.engole)? */
		public boolean engole(Carro c) {
			return QuedasNaMetropole.engole(this.planos, c);
		}

		/**
		 * Os MONTES do chunk, por último (depois dos miúdos): só na célula livre (o ar, a planta: nunca um pedaço de veículo) em cima de
		 * bloco firme; o chão do bioma (Estrada.chaoDoBioma), o entulho (BlocosRuinas.ENTULHO) ou o chão queimado. Diz se pôs algum.
		 */
		public boolean montes(WorldGenLevel level, BlockPos.MutableBlockPos pos) {
			boolean fez = false;
			for (Monte k : this.montes) {
				BlockState aqui = level.getBlockState(pos.set(k.x(), k.y(), k.z()));
				if (!aqui.canBeReplaced() || aqui.is(BlocosCarros.PARTE) || aqui.is(BlocosCarros.CARRO) || !aqui.getFluidState().isEmpty()) {
					continue;
				}
				BlockState baixo = level.getBlockState(pos.set(k.x(), k.y() - 1, k.z()));
				if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
					continue;
				}
				BlockState bloco = switch (k.bloco()) {
					case 1 -> BlocosRuinas.ENTULHO.defaultBlockState();
					case 2 -> BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState();
					default -> Estrada.chaoDoBioma(level, pos.set(k.x(), k.y(), k.z())).defaultBlockState();
				};
				level.setBlock(pos.set(k.x(), k.y(), k.z()), bloco, 2);
				fez = true;
			}
			return fez;
		}
	}

	/** O que as quedas nas metrópoles perto põem no chunk de (x0, z0) a (x1, z1). */
	public static NoChunk perto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Plano> planos = planosPerto(r, x0, z0, x1, z1);
		if (planos.isEmpty()) {
			return NoChunk.NADA;
		}
		List<Avioes.Secao> secoes = new ArrayList<>();
		List<Avioes.PecaSolta> pecas = new ArrayList<>();
		List<Avioes.Miudo> miudos = new ArrayList<>();
		List<Avioes.PecaSolta> jogados = new ArrayList<>();
		List<Monte> montes = new ArrayList<>();
		for (Plano pl : planos) {
			NoChunk n = noChunk(pl, x0, z0, x1, z1);
			secoes.addAll(n.avioes().secoes());
			pecas.addAll(n.avioes().pecas());
			miudos.addAll(n.avioes().miudos());
			jogados.addAll(n.jogados());
			montes.addAll(n.montes());
		}
		return new NoChunk(new Avioes.NoChunk(secoes, pecas, miudos, List.of()), jogados, montes, planos);
	}

	/** O que o plano de uma queda põe no chunk (o teste da ordem dos chunks confere por aqui). */
	static NoChunk noChunk(Plano pl, int x0, int z0, int x1, int z1) {
		Avioes.NoChunk a = Avioes.noChunk(pl.avioes(), x0, z0, x1, z1);
		long k = Avioes.chunk(x0, z0);
		List<Avioes.PecaSolta> jogados = new ArrayList<>();
		for (Avioes.PecaSolta j : pl.jogados()) {
			if (j.chunks().contains(k)) {
				jogados.add(j);
			}
		}
		List<Monte> montes = new ArrayList<>();
		for (Monte m : pl.montes()) {
			if (m.x() >= x0 && m.x() <= x1 && m.z() >= z0 && m.z() <= z1) {
				montes.add(m);
			}
		}
		return new NoChunk(a, jogados, montes, List.of(pl));
	}

	/** Os planos das quedas nas metrópoles cuja extensão (alargada do ALCANCE) encosta no retângulo. */
	public static List<Plano> planosPerto(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Plano> l = new ArrayList<>();
		for (PlantaDaMetropole pl : r.metropolesPerto(x0, z0, x1, z1, 0)) {
			QuedaNaMetropole.Plano q = pl.queda();
			if (q == null) {
				continue;
			}
			int[] e = q.extensao();
			if (x1 < e[0] - ALCANCE || x0 > e[2] + ALCANCE || z1 < e[1] - ALCANCE || z0 > e[3] + ALCANCE) {
				continue;
			}
			l.add(daQueda(pl, r));
		}
		return l;
	}

	/** O plano do avião da queda da metrópole, calculado uma vez e guardado. */
	public static Plano daQueda(PlantaDaMetropole planta, Rodovias r) {
		QuedaNaMetropole.Plano q = planta.queda();
		long mundo = Avioes.mundo(r);
		long chave = q.semente() ^ mundo * 0x9E3779B97F4A7C15L;
		Plano guardado = GUARDADOS.get(chave);
		if (guardado != null) {
			return guardado;
		}
		if (GUARDADOS.size() > 256) {
			GUARDADOS.clear();
		}
		Plano feito = calcular(planta, r, mundo);
		Plano antes = GUARDADOS.putIfAbsent(chave, feito);
		return antes != null ? antes : feito;
	}

	/** Esquece o que foi guardado (o fim de cada classe de teste). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/**
	 * O CHÃO DA CENA da queda (o ChaoDaMetropole: a altura do topo de cada coluna, o y em que o desenho encosta; na coluna proibida, o alto do
	 * obstáculo mais 1), para os testes do mod dev (o no_mundo pelo desenho, 11/10/2026).
	 */
	public static java.util.function.DoubleBinaryOperator chaoDaCena(PlantaDaMetropole planta, Rodovias r) {
		ChaoDaMetropole c = new ChaoDaMetropole(planta, planta.queda(), r);
		return (x, z) -> c.altura((int) Math.floor(x), (int) Math.floor(z));
	}

	// ================================================================================================== o filtro único

	/**
	 * O FILTRO ÚNICO (o plano do M4A2h, 3.8; a crítica, 11): o veículo de antes 'c' sai? Sai o que tem uma célula (ou a coluna do meio) no
	 * núcleo, num monte, no voo baixo ou na asa baixa de uma queda (as zonas do plano das Ruínas: nenhum carro inteiro debaixo da asa) e o
	 * que encosta (a FOLGA) no avião ou num jogado dela, ou divide uma célula com eles.
	 */
	static boolean engole(List<Plano> planos, Carro c) {
		if (planos.isEmpty()) {
			return false;
		}
		List<Pegada.Celula> cels = Pegada.celulas(c);
		CaixaAlta ca = CaixaAlta.de(c);
		for (Plano pl : planos) {
			QuedaNaMetropole.Plano q = pl.queda();
			if (engolida(q, c.mestreX(), c.mestreZ())) {
				return true;
			}
			for (Pegada.Celula cel : cels) {
				if (engolida(q, cel.x(), cel.z()) || pl.avioes().celulas().contains(Montagem.chave(cel.x(), cel.y(), cel.z()))) {
					return true;
				}
			}
			for (CaixaAlta o : pl.caixas()) {
				if (ca.cruza(o, Avioes.FOLGA)) {
					return true;
				}
			}
		}
		return false;
	}

	/** A coluna é de uma zona que engole o carro (o núcleo, o monte, o voo baixo, a asa baixa)? O fogo e o resto, não. */
	static boolean engolida(QuedaNaMetropole.Plano q, int x, int z) {
		Zona zo = q.zona(x, z);
		return zo != Zona.FORA && zo != Zona.FOGO;
	}

	// ================================================================================================== a conta

	/** A ordem da cidade como o tDoPapel do destroçado (a saída; o teste 8 da parte d a troca no ermo, na prova). */
	static double[] ordem(Papel p) {
		return switch (p) {
			case MOTOR -> MOTORES.clone();
			case ASA_INT, ASA_EXT, PROFUNDOR -> new double[] {0.05, 0.50};
			case CAUDA, DERIVA -> CAUDA.clone();
			case NARIZ -> NARIZ.clone();
			case TONEL_ASA -> TONEL_DA_ASA.clone();
			default -> FUSELAGEM_DE_TRAS.clone();
		};
	}

	/**
	 * O plano do avião da queda (sem guardar): a mesa no chão da metrópole, a ficha (a família, os tonéis e a ponta da variante das Ruínas;
	 * a do fogo à parte, para as seções dentro dele), a cena pelo jeito (ou a saída), os jogados e os montes.
	 */
	static Plano calcular(PlantaDaMetropole planta, Rodovias r, long mundo) {
		return calcular(planta, r, mundo, QuedasNaMetropole::ordem);
	}

	/** O mesmo, com a ordem dada (a da cidade no jogo; a prova do teste da ordem da cidade passa a do destroçado de sempre). */
	static Plano calcular(PlantaDaMetropole planta, Rodovias r, long mundo, Function<Papel, double[]> ordem) {
		return calcular(planta, r, mundo, ordem, Set.of());
	}

	/** O mesmo, com as regras da cena desligadas (só as provas dos testes: Regra). */
	static Plano calcular(PlantaDaMetropole planta, Rodovias r, long mundo, Function<Papel, double[]> ordem, Set<Regra> desligadas) {
		long t0 = System.nanoTime();
		Map<String, Double> tempos = new TreeMap<>();
		QuedaNaMetropole.Plano q = planta.queda();
		ChaoDaMetropole chao = new ChaoDaMetropole(planta, q, r, !desligadas.contains(Regra.LAJE_NA_BEIRA), !desligadas.contains(Regra.BURACO_ABERTO));
		long t = marcar(tempos, "chao", t0);
		Aeroportos.Sitio sitio = r.aeroportos().aeroportos().sitio(planta.metropole());
		boolean internacional = FamiliasInternacionais.JATO_LARGO.equals(q.familia())
				|| q.doAeroporto() && sitio != null && sitio.classe() == Aeroportos.Classe.INTERNACIONAL;
		long semente = Povoados.mistura(q.semente() ^ SAL_CENA);
		Mesa m = new Mesa(chao, semente, mundo, internacional, Avioes.corDaCidade(planta.metropole().semente()));
		m.tombosDoLugar = TOMBOS_NO_LUGAR;
		m.pecaApoiada = !desligadas.contains(Regra.PECA_APOIADA);
		SplittableRandom rs = m.sorteio(SAL_CENA, 0);
		long sementeDoAviao = rs.nextLong();
		// o mergulho: a cauda de pé do plano é "o que caiu do céu" (a cauda para cima); as outras, o nariz cravado
		boolean cravado = q.cauda().pose() != PoseDaCauda.DE_PE;
		boolean entulho = rs.nextDouble() < 0.5;
		FamiliaDeAviao f = Avioes.familia(q.familia());
		FaixaDoAviao.Variante va = q.variante();
		boolean fogo = q.fogo().tem();
		Ficha fi = CenasDosAvioes.ficha(m, f, va.toneis(), va.ponta(), sementeDoAviao, 3, false, Cena.ACIDENTE, -1);
		Ficha fq = fogo ? CenasDosAvioes.ficha(m, f, va.toneis(), va.ponta(), sementeDoAviao, 3, true, Cena.ACIDENTE, -1) : fi;
		m.sorteado("metropole_" + q.jeito().name().toLowerCase(java.util.Locale.ROOT));
		CenaDaCidade cena = new CenaDaCidade(m, fi, fq, q, chao, ordem, desligadas);
		boolean posto = q.jeito() == QuedaNaMetropole.Jeito.MERGULHO ? cena.mergulho(cravado) : cena.rasante();
		if (!posto) {
			m.recusa("metropole_" + cena.jeito);
			cena.esquecer();
			posto = cena.saida();
		}
		if (!posto) {
			m.recusa("metropole_sem_saida");
		}
		t = marcar(tempos, "cena", t);
		cena.tempos.forEach((k, v) -> tempos.merge(k, v, Double::sum));
		int nAviao = m.avioes.size();
		Jogados jg = jogados(m, q, chao, r, planta, cena.nariz, desligadas);
		t = marcar(tempos, "jogados", t);
		Avioes.Plano todos = Avioes.plano(m, (System.nanoTime() - t0) / 1e6, tempos);
		// os jogados à parte: as peças do resumo deles (o último, "jogados")
		List<Avioes.PecaSolta> pecas = new ArrayList<>();
		List<Avioes.PecaSolta> jogados = new ArrayList<>();
		for (Avioes.PecaSolta p : todos.pecas()) {
			(p.aviao() >= nAviao ? jogados : pecas).add(p);
		}
		List<Avioes.Aviao> avioes = new ArrayList<>(todos.avioes().subList(0, Math.min(nAviao, todos.avioes().size())));
		Avioes.Plano doAviao = new Avioes.Plano(null, List.copyOf(avioes), todos.secoes(), List.copyOf(pecas), todos.miudos(), todos.fogos(),
				todos.celulas(), todos.caixas(), todos.recusas(), todos.sorteados(), todos.ms(), todos.tempos());
		List<Monte> montes = montes(q, doAviao, entulho, cena.coberto);
		marcar(tempos, "montes", t);
		double ms = (System.nanoTime() - t0) / 1e6;
		Medidas md = new Medidas(cena.jeito, cena.partido, List.copyOf(cena.pedacos), cena.caudaPosta, cena.apoiosDaCauda, cena.pedidas, cena.onde.size(),
				List.copyOf(cena.onde), cena.rasgos, cena.comRastro, jg.tirados.size(), jg.varridos, jogados.size(), jg.queimados, todos.recusas(), ms,
				Collections.unmodifiableMap(tempos));
		return new Plano(q, doAviao, List.copyOf(jogados), List.copyOf(jg.tirados), montes, md);
	}

	/** Soma o tempo desde 't' (ms) na fase e devolve o agora. */
	private static long marcar(Map<String, Double> tempos, String fase, long t) {
		long agora = System.nanoTime();
		tempos.merge(fase, (agora - t) / 1e6, Double::sum);
		return agora;
	}

	// ================================================================================================== a linha

	/** A LINHA do deslize na escala u da crítica, 7 (0 em T, 1 em S; além de 1, para a frente de S, no rumo do deslize). */
	static final class Linha {
		final QuedaNaMetropole.Plano q;
		final double sT;
		final double comp;
		final double rx;
		final double rz;
		final double[] sP;

		Linha(QuedaNaMetropole.Plano q) {
			this.q = q;
			this.sT = q.sToque();
			this.comp = Math.max(1e-6, q.sParada() - q.sToque());
			double[] r = q.rumoDoDeslize();
			this.rx = r[0];
			this.rz = r[1];
			this.sP = q.parada();
		}

		/** O ponto {x, z} em u, a 'l' de lado (positivo: à direita de quem voa, a regra das Ruínas). */
		double[] ponto(double u, double l) {
			double x;
			double z;
			if (u <= 1) {
				double[] e = this.q.eixo(this.sT + Math.max(0, u) * this.comp);
				x = e[0];
				z = e[2];
			} else {
				x = this.sP[0] + this.rx * (u - 1) * this.comp;
				z = this.sP[2] + this.rz * (u - 1) * this.comp;
			}
			return new double[] {x - this.rz * l, z + this.rx * l};
		}

		/** O u e o lado do ponto (x, z). */
		double[] uEm(double x, double z) {
			double[] t = this.q.toque();
			double vx = x - t[0];
			double vz = z - t[2];
			return new double[] {(vx * this.rx + vz * this.rz) / this.comp, vx * -this.rz + vz * this.rx};
		}

		/** O rumo (o yaw do jogo) do deslize. */
		float rumo() {
			return Trens.rumo(this.rx, this.rz);
		}

		/**
		 * O lugar de (x, z) na linha, em blocos: {ao longo dela desde T (antes de T, negativo, pela RETA DO VOO: na avenida, a linha dobra em
		 * T), o lado (positivo à direita de quem voa: antes de T, da reta do voo; depois, do deslize)}. ⛑ 10/10/2026, a segunda revisão do
		 * M4A2h-d: o ponto (u) trava o u em 0, e o carro tirado antes de T voltava jogado ao lado de T, até 172 blocos de onde estava.
		 */
		double[] naLinha(double x, double z) {
			double[] t = this.q.toque();
			double[] f = this.q.rumoDoVoo();
			double vx = x - t[0];
			double vz = z - t[2];
			double noVoo = vx * f[0] + vz * f[1];
			if (noVoo < 0) {
				return new double[] {noVoo, vx * -f[1] + vz * f[0]};
			}
			double[] u = this.uEm(x, z);
			return new double[] {Math.max(0, u[0] * this.comp), u[1]};
		}

		/** O ponto {x, z} a 'a' blocos de T ao longo da linha (antes de T, negativo: pela reta do voo, sem a trava do ponto) e a 'l' de lado. */
		double[] pontoNaLinha(double a, double l) {
			if (a >= 0) {
				return this.ponto(a / this.comp, l);
			}
			double[] t = this.q.toque();
			double[] f = this.q.rumoDoVoo();
			return new double[] {t[0] + f[0] * a - f[1] * l, t[2] + f[1] * a + f[0] * l};
		}
	}

	// ================================================================================================== a cena

	/** A CENA DO AVIÃO NA CIDADE (a classe, acima): os rasantes, o mergulho e a saída. */
	static final class CenaDaCidade {
		final Mesa m;
		final Ficha fi;
		final Ficha fq;
		final QuedaNaMetropole.Plano q;
		final ChaoDaMetropole chao;
		/** A ordem da cidade (QuedasNaMetropole.ordem: o tDoPapel da cena; só a prova do teste passa outra). */
		final Function<Papel, double[]> ordem;
		/** As regras desligadas (só as provas dos testes: Regra). */
		final Set<Regra> desligadas;
		final SplittableRandom qq;
		final boolean largo;
		final int familia;
		final List<Posta> onde = new ArrayList<>();
		/** O custo de cada passo da cena (ms: as medidas). */
		final Map<String, Double> tempos = new TreeMap<>();
		/** Os grupos meio cobertos de propósito (o nariz em 40%): o centro do grupo. */
		final Set<double[]> coberto = Collections.newSetFromMap(new IdentityHashMap<>());
		String jeito = "nada";
		/** A fuselagem ficou no partido em S (pela avenida)? */
		boolean partido;
		/** Os pedaços da fuselagem: {do meio até a frente, do meio até o fim} (blocos; as medidas). */
		List<double[]> pedacos = List.of();
		PoseDaCauda caudaPosta;
		double apoiosDaCauda = Double.NaN;
		int pedidas;
		int rasgos;
		int comRastro;
		/**
		 * Onde o NARIZ ficou (os jogados empurrados na frente dele, o plano, 4.8): {a ponta x, z, o rumo x, z}, ou null (sem o nariz no chão:
		 * os jogados pela parada S).
		 */
		double[] nariz;
		Contexto ctx = Contexto.FORA;
		Lote l;
		Linha linha;
		double[] centro;
		/**
		 * A ORDEM DO CHÃO POSTA (a segunda revisão, 10/10/2026: as regras NARIZ_NA_FRENTE e CAUDA_ATRAS), das seções da fuselagem (o nariz e
		 * os tonéis) postas no chão: o u do meio do nariz (NaN sem ele), o menor u do meio delas, o menor u do fim delas e o fim da última.
		 */
		double meioDoNariz = Double.NaN;
		double meioMaisAtras = Double.MAX_VALUE;
		double fimPosto = Double.MAX_VALUE;
		double ultimoFim = Double.NaN;

		CenaDaCidade(Mesa m, Ficha fi, Ficha fq, QuedaNaMetropole.Plano q, ChaoDaMetropole chao, Function<Papel, double[]> ordem, Set<Regra> desligadas) {
			this.m = m;
			this.ordem = ordem;
			this.desligadas = desligadas;
			this.fi = fi;
			this.fq = fq;
			this.q = q;
			this.chao = chao;
			this.qq = new SplittableRandom(Povoados.mistura(fi.semente ^ SAL_CENA));
			this.largo = FamiliasInternacionais.JATO_LARGO.equals(fi.f.id());
			this.familia = Math.max(0, FaixaDoAviao.indice(q.familia()));
		}

		boolean liga(Regra r) {
			return !this.desligadas.contains(r);
		}

		/** A face de baixo do que entrou no lote do índice 'antes' em diante só sobre colunas conhecidas (QuedasNaMetropole.faceNoChao)? */
		boolean faceNoChao(int antes) {
			return QuedasNaMetropole.faceNoChao(this.l, antes, CenasDosAvioes.chao(this.m, this.ctx));
		}

		/** Uma PEÇA no chão da cena (CenasDosAvioes.peca no contexto dela), com a face de baixo só sobre colunas conhecidas. */
		boolean peca(TipoDeCarro t, double x, double z, float rumo, float rol, int rodas, int extras, int cor, int ferrugem, long semente) {
			int antes = this.l.tamanho();
			return CenasDosAvioes.peca(this.m, this.l, t, x, z, rumo, rol, rodas, extras, cor, ferrugem, semente, this.ctx, Double.NaN) && this.faceNoChao(antes);
		}

		/** Esquece o que a cena que não coube anotou (a saída começa do zero: o lote dela não foi posto). */
		void esquecer() {
			this.onde.clear();
			this.coberto.clear();
			this.partido = false;
			this.pedacos = List.of();
			this.caudaPosta = null;
			this.apoiosDaCauda = Double.NaN;
			this.rasgos = 0;
			this.comRastro = 0;
			this.nariz = null;
			this.meioDoNariz = Double.NaN;
			this.meioMaisAtras = Double.MAX_VALUE;
			this.fimPosto = Double.MAX_VALUE;
			this.ultimoFim = Double.NaN;
		}

		/**
		 * A seção 'p' com o meio em (x, z) respeita a ORDEM DO CHÃO (a segunda revisão, 10/10/2026)? A da cauda no chão (naCena "cauda": a
		 * cauda, a deriva e os profundores), atrás do meio de toda seção da fuselagem posta (Regra.CAUDA_ATRAS: ⛑ pela avenida, a cauda saía
		 * do sorteio cru, sem saber onde os pedaços ficaram, e caía na frente deles em 8 de 43 rasantes, uma na frente do nariz); o tonel no
		 * chão (TONEL e TONEL_ASA de um pedaço), a até FOLGA_DO_NARIZ na frente do meio do nariz posto (Regra.NARIZ_NA_FRENTE: ⛑ o nariz que
		 * recuava sozinho nos PASSOS_DO_NARIZ deixava um tonel até 9 blocos na frente dele).
		 */
		boolean cabeNaOrdem(Montagem.Parte p, Rotulo rot, double x, double z) {
			if (this.linha == null || !"chao".equals(rot.jeito())) {
				return true;
			}
			if ("cauda".equals(rot.naCena())) {
				return !this.liga(Regra.CAUDA_ATRAS) || this.meioMaisAtras == Double.MAX_VALUE || this.linha.uEm(x, z)[0] < this.meioMaisAtras;
			}
			Papel papel = p.secao().papel();
			if (rot.pedaco() >= 0 && (papel == Papel.TONEL || papel == Papel.TONEL_ASA)) {
				return !this.liga(Regra.NARIZ_NA_FRENTE) || Double.isNaN(this.meioDoNariz)
						|| this.linha.uEm(x, z)[0] <= this.meioDoNariz + FOLGA_DO_NARIZ / this.linha.comp;
			}
			return true;
		}

		/** As seções 'g' postas no lote do índice 'ini' em diante respeitam a ordem do chão (cabeNaOrdem)? Senão, saem do lote. */
		boolean naOrdem(List<Montagem.Parte> g, int ini, Rotulo rot) {
			for (int k = 0; k < g.size() && ini + k < this.l.tamanho(); k++) {
				Carro c = this.l.carros.get(ini + k);
				if (!this.cabeNaOrdem(g.get(k), rot, c.x(), c.z())) {
					this.l.cortar(ini);
					this.m.recusa("metropole_fora_da_ordem");
					return false;
				}
			}
			return true;
		}

		long marcar(String fase, long t) {
			return QuedasNaMetropole.marcar(this.tempos, fase, t);
		}

		/**
		 * O RÓTULO de uma seção posta (a Posta): o papel dela na cena, o pedaço da fuselagem (−1 nas outras), a semente do prédio do
		 * acontecimento (0 sem), o jeito e se ela é do pedaço do NARIZ (nada dele passa de S: a seção solta não dá o passo para a frente).
		 */
		record Rotulo(String naCena, int pedaco, long predio, String jeito, boolean doNariz) {
			static Rotulo chao(String naCena) {
				return new Rotulo(naCena, -1, 0, "chao", false);
			}
		}

		/** A ficha do lugar (a do fogo dentro dele: o queimado, a cor desbotada pelo calor, sem vidro). */
		Ficha ficha(double x, double z) {
			return this.q.noFogo((int) Math.floor(x), (int) Math.floor(z)) ? this.fq : this.fi;
		}

		double entre(double[] f) {
			return f[0] + (f[1] - f[0]) * this.qq.nextDouble();
		}

		// ------------------------------------------------------------------------------------------ os andares
		/**
		 * O CONTEXTO da cena (a crítica, 8): os andares dos prédios em que ela se apoia, num só (a mesa confere tudo junto no fim): a laje
		 * cortada da cauda presa, o térreo da parada, o alto dos prédios onde ficam as peças do ar sem coluna livre, o piso de cada rasgo e
		 * de cada alto cortado no voo (o rastro).
		 */
		Contexto andares() {
			Contexto c = Contexto.FORA;
			if (this.q.cauda().pose() == PoseDaCauda.PRESA) {
				Corte co = this.q.corte(this.q.cauda().predio());
				if (co != null) {
					c = c.com(new Andar(co.predio(), this.chao.volume(co.predio()), Integer.MAX_VALUE));
				}
			}
			if (this.q.ondeParou() == QuedaNaMetropole.Parada.NO_PREDIO) {
				double[] s = this.q.parada();
				Predio p = this.chao.lote((int) Math.floor(s[0]), (int) Math.floor(s[2]));
				if (p != null) {
					// o térreo aberto: o piso e o entulho dele (o mesmo limite do lote do arrasado, ChaoDaMetropole.ALTO_DO_PISO)
					c = c.com(new Andar(p, this.chao.volume(p), p.piso() + ChaoDaMetropole.ALTO_DO_PISO));
				}
			}
			for (Destroco d : this.q.destrocos()) {
				if (Double.isNaN(d.caiX()) && d.predio() != 0) {
					Corte co = this.q.corte(d.predio());
					if (co != null) {
						c = c.com(new Andar(co.predio(), this.chao.volume(co.predio()), Integer.MAX_VALUE));
					}
				}
			}
			for (Corte co : this.q.cortes()) {
				if (co.classe() == Classe.RASGO) {
					c = c.com(new Andar(co.predio(), this.chao.volume(co.predio()), co.fundo() - 1));
				} else if (co.classe() == Classe.ALTO_CORTADO && co.tau() < this.q.sToque()) {
					c = c.com(new Andar(co.predio(), this.chao.volume(co.predio()), Integer.MAX_VALUE));
				}
			}
			return c;
		}

		// ------------------------------------------------------------------------------------------ os rasantes
		/**
		 * OS RASANTES (pela grade e pela avenida; a parada no prédio): a fuselagem em pedaços na ordem da cidade, a cauda, as asas e os
		 * motores, as peças do ar, os painéis dos cortes, o rastro dos rasgos, as peças e os miúdos; tudo num lote, posto junto (Avioes.por).
		 * Devolve se pôs (falso: nenhum pedaço da fuselagem coube, e vem a saída).
		 */
		boolean rasante() {
			boolean avenida = this.q.jeito() == QuedaNaMetropole.Jeito.AVENIDA;
			boolean parada = this.q.ondeParou() == QuedaNaMetropole.Parada.NO_PREDIO;
			this.jeito = avenida ? "metropole_avenida" : parada ? "metropole_parada" : "metropole_grade";
			this.linha = new Linha(this.q);
			this.ctx = this.andares();
			this.l = new Lote(CenasDosAvioes.chao(this.m, this.ctx));
			// as seções: a fuselagem (sem a cauda), a cauda com a deriva e os profundores, as asas e os motores
			List<Montagem.Parte> fus = new ArrayList<>();
			List<Montagem.Parte> cauda = new ArrayList<>();
			List<Montagem.Parte> asas = new ArrayList<>();
			List<Montagem.Parte> motores = new ArrayList<>();
			for (Montagem.Parte p : this.fi.partes) {
				switch (p.secao().papel()) {
					case NARIZ, TONEL, TONEL_ASA -> fus.add(p);
					case CAUDA, DERIVA, PROFUNDOR -> cauda.add(p);
					case ASA_INT, ASA_EXT -> asas.add(p);
					case MOTOR -> motores.add(p);
				}
			}
			fus.sort((a, b) -> Double.compare(a.secao().z(), b.secao().z()));
			this.pedidas = this.fi.partes.size();
			// as asas: o que ficou preso até S (a meia envergadura do estado de depois de tudo) e o que saiu em cada acontecimento do ar
			Map<Montagem.Parte, Destroco> doAr = new IdentityHashMap<>();
			List<Montagem.Parte> presas = this.asasPresas(asas, doAr);
			long t = System.nanoTime();
			this.partido = avenida;
			int fuselagem = this.fuselagem(fus, cauda, presas, avenida, parada);
			if (fuselagem == 0 && avenida) {
				// o partido em S não coube (o fim do sulco desce em degraus até o cruzamento, e os montes dos arrasados o cercam): os pedaços
				// espalhados de T a S, como pela grade
				this.m.recusa("metropole_partido_espalhado");
				this.partido = false;
				fuselagem = this.fuselagem(fus, cauda, presas, false, parada);
			}
			t = this.marcar("cena_fuselagem", t);
			if (fuselagem == 0) {
				return false;
			}
			this.cauda(cauda, avenida);
			t = this.marcar("cena_cauda", t);
			this.asasSoltas(asas, presas, doAr);
			t = this.marcar("cena_asas", t);
			this.motores(motores);
			t = this.marcar("cena_motores", t);
			this.paineisDosCortes();
			this.rastros();
			t = this.marcar("cena_rastros", t);
			this.pecasEMiudos();
			this.marcar("cena_pecas", t);
			double[] c = this.centro != null ? this.centro : this.linha.ponto(0.9, 0);
			Avioes.Aviao a = CenasDosAvioes.resumo(this.m, this.fi, this.jeito, new double[] {c[0], this.chao.em(this.ctx).altura(c[0], c[1]), c[1]},
					this.linha.rumo(), null, null, Double.NaN, null, false);
			return Avioes.por(this.m, this.l, a, this.ctx);
		}

		/**
		 * As ASAS PRESAS até S (as seções de asa de cada lado com o meio a até a meia envergadura do estado de depois de tudo) e, em 'doAr',
		 * o acontecimento de cada uma que saiu: a asa de fora (o Destroco ASA_DE_FORA: as de fora da meia de depois dele) e a asa inteira
		 * (ASA_INTEIRA: as que sobravam daquele lado).
		 */
		List<Montagem.Parte> asasPresas(List<Montagem.Parte> asas, Map<Montagem.Parte, Destroco> doAr) {
			Set<Montagem.Parte> soltas = Collections.newSetFromMap(new IdentityHashMap<>());
			for (Destroco d : this.q.destrocos()) {
				if (d.papel() == QuedaNaMetropole.Papel.MOTOR) {
					continue;
				}
				double meia = d.papel() == QuedaNaMetropole.Papel.ASA_INTEIRA ? 0 : this.q.estado(d.tau() + 1e-6).meia(d.lado());
				for (Montagem.Parte p : asas) {
					if (p.secao().lado() == d.lado() && !soltas.contains(p) && Math.abs(p.secao().x()) / 16.0 > meia) {
						soltas.add(p);
						doAr.put(p, d);
					}
				}
			}
			List<Montagem.Parte> presas = new ArrayList<>();
			for (Montagem.Parte p : asas) {
				if (!soltas.contains(p)) {
					presas.add(p);
				}
			}
			return presas;
		}

		/**
		 * A FUSELAGEM EM PEDAÇOS (o plano, 4.7): as juntas sorteadas (a quebra), os pedaços de barriga na escala u (o do nariz com a frente
		 * de 0,92 a 1, contra a última fachada; o do tonel da asa de 0,8 a 0,95, com as asas presas; os de trás de 0,6 a 0,8; pela avenida,
		 * todos de 0,85 a 1); o que não cabe como pedaço vai seção a seção (a seção solta acomodada). Devolve quantas seções ficaram.
		 */
		int fuselagem(List<Montagem.Parte> fus, List<Montagem.Parte> cauda, List<Montagem.Parte> presas, boolean avenida, boolean parada) {
			int[] faixa = PEDACOS[this.familia];
			int k = Math.min(fus.size(), faixa[0] + this.qq.nextInt(faixa[1] - faixa[0] + 1));
			List<Integer> juntas = new ArrayList<>();
			for (int j = 0; j + 1 < fus.size(); j++) {
				juntas.add(j);
			}
			Collections.shuffle(juntas, new java.util.Random(this.qq.nextLong()));
			Set<Integer> quebras = new TreeSet<>(juntas.subList(0, Math.max(0, k - 1)));
			// a junta da fuselagem com a cauda é sempre quebra (a cauda fica para trás)
			List<Montagem.Parte> fusComCauda = new ArrayList<>(fus);
			Montagem.Parte secaoDaCauda = CenasDosAvioes.parte(cauda, Papel.CAUDA, 0);
			if (secaoDaCauda != null) {
				fusComCauda.add(secaoDaCauda);
				quebras.add(fus.size() - 1);
			}
			List<List<Montagem.Parte>> pedacos = new ArrayList<>();
			List<Montagem.Parte> atual = new ArrayList<>();
			for (int j = 0; j < fus.size(); j++) {
				atual.add(fus.get(j));
				if (quebras.contains(j) || j == fus.size() - 1) {
					pedacos.add(atual);
					atual = new ArrayList<>();
				}
			}
			int iAsa = 0;
			for (int i = 0; i < pedacos.size(); i++) {
				for (Montagem.Parte p : pedacos.get(i)) {
					if (p.secao().papel() == Papel.TONEL_ASA) {
						iAsa = i;
					}
				}
			}
			int postas = 0;
			int atras = pedacos.size() - 1 - iAsa;
			// pela grade, cada pedaço atrás do de antes (o fim dele, mais VAO_DOS_PEDACOS): na escala u os pedaços de um deslize curto se
			// encostavam (⛑ 10/10/2026, a sonda: a pose achada e recusada no lote em 527 de 564 vezes)
			double limite = Double.MAX_VALUE;
			double comp = Math.max(1e-6, this.linha.comp);
			double[][] exts = new double[pedacos.size()][];
			for (int i = 0; i < pedacos.size(); i++) {
				exts[i] = extensaoDoPedaco(pedacos.get(i));
			}
			this.pedacos = List.of(exts);
			// O FOGO PÕE O TONEL DA ASA NO CENTRO (o plano, 3.9; ⛑ 10/10/2026, a revisão: o pedaço sorteava o u dele de 0,8 a 0,95 à parte do
			// centro do fogo das Ruínas, e o tonel ficava fora do raio em 6 de 21 quedas com fogo): o nariz vai primeiro, com a frente até S e
			// lugar para o tonel atrás dele; o pedaço que leva a seção TONEL_ASA LOGO DEPOIS, com ela no centro do fogo (o meio do pedaço; no do
			// nariz, a frente dele, dentro da faixa) e no lado do centro, ou logo atrás do nariz posto (o mais perto que a ordem deixa), tentando
			// em volta para a frente e para trás (TENTATIVAS_DO_TONEL); os pedaços de entre o nariz e o tonel no vão entre os dois, ou, sem
			// lugar ali, atrás do tonel, com os de trás. ⛑ A sonda: com o tonel posto antes do nariz, o nariz perdia S (no chão em 47 de 89
			// rasantes, contra 68)
			double alvoDaAsa = Double.NaN;
			double ladoDaAsa = 0;
			if (this.q.fogo().tem() && this.liga(Regra.TONEL_NO_FOGO)) {
				double[] uf = this.linha.uEm(this.q.fogo().x(), this.q.fogo().z());
				alvoDaAsa = uf[0] + atrasDoTonel(pedacos.get(iAsa), iAsa == 0) / comp;
				ladoDaAsa = uf[1];
			}
			double[] faixaDoNariz = avenida ? NARIZ_DO_PARTIDO : this.ordem.apply(Papel.NARIZ);
			boolean tonelLogo = !Double.isNaN(alvoDaAsa) && iAsa > 0;
			// o nariz na frente do tonel no centro do fogo: a frente dele (u)
			double frenteParaOTonel = tonelLogo ? alvoDaAsa + (exts[iAsa][0] + VAO_DOS_PEDACOS + exts[0][0] + exts[0][1]) / comp : Double.NaN;
			List<Integer> naOrdem = new ArrayList<>();
			naOrdem.add(0);
			if (tonelLogo) {
				naOrdem.add(iAsa);
			}
			for (int i = 1; i < pedacos.size(); i++) {
				if (!tonelLogo || i != iAsa) {
					naOrdem.add(i);
				}
			}
			// a frente do tonel posto logo depois do nariz, e o fim do último pedaço na frente dele (o nariz e os de entre)
			double frenteDoTonel = Double.NaN;
			double atrasDaFrente = Double.MAX_VALUE;
			for (int i : naOrdem) {
				List<Montagem.Parte> g = pedacos.get(i);
				boolean nariz = i == 0;
				double[] ext = exts[i];
				double u;
				String papel;
				if (avenida) {
					u = nariz ? this.entre(NARIZ_DO_PARTIDO) : PARTIDO[1] - (PARTIDO[1] - PARTIDO[0]) * (i + this.qq.nextDouble() * 0.5) / pedacos.size();
					papel = nariz ? "nariz" : i == iAsa ? "tonel_da_asa" : "fuselagem";
				} else if (nariz) {
					u = this.entre(this.ordem.apply(Papel.NARIZ));
					papel = "nariz";
				} else if (i == iAsa) {
					u = this.entre(this.ordem.apply(Papel.TONEL_ASA));
					papel = "tonel_da_asa";
				} else if (i < iAsa) {
					u = this.entre(new double[] {this.ordem.apply(Papel.TONEL_ASA)[1], this.ordem.apply(Papel.NARIZ)[0]});
					papel = "fuselagem";
				} else {
					double passo = (this.ordem.apply(Papel.TONEL)[1] - this.ordem.apply(Papel.TONEL)[0]) / Math.max(1, atras);
					u = this.ordem.apply(Papel.TONEL)[1] - passo * (i - iAsa - 1) - passo * this.qq.nextDouble();
					papel = "fuselagem";
				}
				double giro = avenida ? this.entre(GIRO_DO_PARTIDO) * (this.qq.nextBoolean() ? 1 : -1) : (this.qq.nextDouble() * 2 - 1) * GIRO_DA_GRADE;
				double lado = (this.qq.nextDouble() - 0.5) * 1.6;
				// os de entre o nariz e o tonel que não cabem no vão entre eles vão atrás do tonel
				boolean entreNaFrente = false;
				if (!Double.isNaN(alvoDaAsa) && i == iAsa) {
					// o TONEL_ASA no centro do fogo, atrás do nariz posto; no do nariz, a frente dele dentro da faixa
					u = nariz ? Math.max(faixaDoNariz[0], Math.min(faixaDoNariz[1], alvoDaAsa))
							: Math.min(alvoDaAsa, atrasDaFrente - (ext[0] + VAO_DOS_PEDACOS) / comp);
					lado = ladoDaAsa;
				} else if (tonelLogo && nariz) {
					// o nariz com lugar para o tonel atrás dele, até S
					u = Math.max(u, Math.min(faixaDoNariz[1], frenteParaOTonel));
				} else if (tonelLogo && i < iAsa && !avenida) {
					double noVao = Math.min(u, atrasDaFrente - (ext[0] + VAO_DOS_PEDACOS) / comp);
					entreNaFrente = noVao - ext[1] / comp >= frenteDoTonel + VAO_DOS_PEDACOS / comp;
					u = entreNaFrente ? noVao : u;
				}
				if (!avenida && !nariz && i != iAsa && !entreNaFrente || !avenida && !tonelLogo && i == iAsa && !nariz) {
					u = Math.max(ext[1] / comp, Math.min(u, limite - (ext[0] + VAO_DOS_PEDACOS) / comp));
				}
				boolean comAsas = i == iAsa && !presas.isEmpty();
				List<Montagem.Parte> grupo = new ArrayList<>(g);
				if (comAsas) {
					grupo.addAll(presas);
				}
				Rotulo rot = new Rotulo(papel, i, 0, "chao", nariz);
				double[][] tentativas = i == iAsa && !Double.isNaN(alvoDaAsa) ? TENTATIVAS_DO_TONEL : TENTATIVAS_DO_PEDACO;
				// a parada no prédio: o nariz dentro do térreo (o andar dele no contexto), a frente em S
				double posto = this.grupo(grupo, u, nariz, giro, lado, fusComCauda, quebras, rot, tentativas, comAsas ? 1 : tentativas.length);
				if (Double.isNaN(posto) && comAsas) {
					// sem as asas presas (elas vão soltas, ao lado: asasSoltas)
					posto = this.grupo(g, u, nariz, giro, lado, fusComCauda, quebras, rot, tentativas, tentativas.length);
					if (!Double.isNaN(posto)) {
						presas.clear();
					}
				}
				if (Double.isNaN(posto) && nariz && parada) {
					// a parada no prédio que não coube (o térreo do desenho ainda de pé: a parte b abre o furo), na frente da fachada
					this.m.recusa("metropole_nariz_fora_do_terreo");
					double frente = this.entre(new double[] {0.85, 0.92});
					if (tonelLogo) {
						frente = Math.max(frente, Math.min(0.92, frenteParaOTonel));
					}
					posto = this.grupo(g, frente, true, giro, lado, fusComCauda, quebras, rot, TENTATIVAS_DO_PEDACO, TENTATIVAS_DO_PEDACO.length);
				}
				boolean coube = !Double.isNaN(posto);
				boolean segue = this.liga(Regra.NARIZ_NA_FRENTE);
				// o fim das seções deste pedaço postas uma a uma (NARIZ_NA_FRENTE: o fim do pedaço sai de onde elas ficaram)
				double fimDasSecoes = Double.MAX_VALUE;
				if (!coube) {
					// o pedaço não coube: seção a seção, cada uma no lugar dela no pedaço, pelo MEIO do pedaço (⛑ 10/10/2026, a revisão: no do
					// nariz, o u é a FRENTE, e com ele como meio cada seção andava para a frente o tanto da frente ao meio, e mais o passo de 5
					// e o anel de 6: o nariz ficava até 14 blocos além de S; o pedaço do nariz não dá o passo para a frente). ⛑ A segunda
					// revisão (10/10/2026): as seções de trás do pedaço do nariz SEGUEM O RECUO DO NARIZ (o nariz recuava sozinho nos
					// PASSOS_DO_NARIZ, e o tonel logo atrás dele ficava no lugar pedido, até 9 blocos na frente do nariz)
					this.m.recusa("metropole_pedaco_em_secoes");
					double[] cp = CenasDosAvioes.corpo(g);
					boolean ateS = nariz && this.liga(Regra.NARIZ_ATE_S);
					double meio = ateS ? u - ext[0] / comp : u;
					Rotulo solta = new Rotulo(papel, i, 0, "chao", ateS);
					double recuo = 0;
					for (Montagem.Parte p : g) {
						double du = (p.secao().z() - cp[2]) / 16.0 / this.linha.comp;
						if (this.solta(p, meio - du + recuo, lado, 6, solta)) {
							postas++;
							fimDasSecoes = Math.min(fimDasSecoes, this.ultimoFim);
							if (segue && p.secao().papel() == Papel.NARIZ && !Double.isNaN(this.meioDoNariz)) {
								recuo = Math.min(0, this.meioDoNariz - (meio - du));
							}
						}
					}
					if (comAsas) {
						presas.clear();
					}
					posto = u;
				}
				// o fim deste pedaço (o u posto, devolvido pelo grupo: a frente do nariz, o meio dos outros; ⛑ 10/10/2026, a revisão: a seção
				// sozinha posta pela secaoSolta não atualizava o u posto, o limite ficava o do pedaço de antes (0 sem nenhum), e os pedaços de
				// trás e a cauda iam todos para T, a até 190 blocos de S, com nada no meio do sulco); o pedaço seção a seção, pelo pedido e,
				// com NARIZ_NA_FRENTE, pelo fim das seções que ficaram
				double fim = nariz ? posto - (ext[0] + ext[1]) / comp : posto - ext[1] / comp;
				if (segue && fimDasSecoes != Double.MAX_VALUE) {
					fim = Math.min(fim, fimDasSecoes);
				}
				if (tonelLogo && i == iAsa) {
					frenteDoTonel = posto + ext[0] / comp;
					limite = fim;
				} else if (tonelLogo && (nariz || entreNaFrente)) {
					atrasDaFrente = fim;
				} else {
					limite = fim;
				}
				if (coube) {
					postas += g.size();
					if (i == iAsa && this.centro == null) {
						double[] c = this.linha.ponto(u, lado);
						this.centro = c;
					}
				}
			}
			// a cauda atrás do último pedaço: pela grade, o limite; com CAUDA_ATRAS, também pela avenida, e do fim de toda seção posta
			if (this.liga(Regra.CAUDA_ATRAS)) {
				this.fimDaFuselagem = Math.min(avenida ? Double.MAX_VALUE : limite, this.fimPosto);
			} else if (!avenida) {
				this.fimDaFuselagem = limite;
			}
			return postas;
		}

		/**
		 * Do meio do pedaço 'g' (ou da frente, 'frente': o do nariz) até o meio da seção TONEL_ASA dele, para trás (blocos, ao longo do
		 * avião; 0 sem ela).
		 */
		static double atrasDoTonel(List<Montagem.Parte> g, boolean frente) {
			double[] c = CenasDosAvioes.corpo(g);
			double ref = c[2];
			if (frente) {
				ref = Double.MAX_VALUE;
				for (Montagem.Parte p : g) {
					if (p.secao().papel().daFuselagem()) {
						ref = Math.min(ref, p.secao().z() - p.tipo().comprimento / 2.0);
					}
				}
			}
			for (Montagem.Parte p : g) {
				if (p.secao().papel() == Papel.TONEL_ASA) {
					return (p.secao().z() - ref) / 16.0;
				}
			}
			return 0;
		}

		/** Pela grade, o u do fim do último pedaço da fuselagem (a cauda fica atrás dele); MAX_VALUE sem a conta. */
		double fimDaFuselagem = Double.MAX_VALUE;

		/**
		 * O u da cauda: o sorteado na faixa dela, atrás do fim da fuselagem (o meio dela a VAO_DOS_PEDACOS mais a frente dela do fim do
		 * último pedaço: no deslize curto, a fuselagem passa da faixa da cauda, e a cauda ficava no meio dos pedaços), nunca antes de T.
		 */
		double uDaCauda(double[] faixa, List<Montagem.Parte> cauda) {
			double u = this.entre(faixa);
			if (this.fimDaFuselagem == Double.MAX_VALUE) {
				return u;
			}
			double comp = Math.max(1e-6, this.linha.comp);
			double[] ext = extensaoDoPedaco(cauda);
			return Math.max(ext[1] / comp, Math.min(u, this.fimDaFuselagem - (ext[0] + VAO_DOS_PEDACOS) / comp));
		}

		/** A frente e o fim do pedaço da fuselagem a partir do meio do corpo dele (blocos, ao longo do avião): {frente, fim}. */
		static double[] extensaoDoPedaco(List<Montagem.Parte> g) {
			double[] c = CenasDosAvioes.corpo(g);
			double z0 = Double.MAX_VALUE;
			double z1 = -Double.MAX_VALUE;
			for (Montagem.Parte p : g) {
				if (p.secao().papel().daFuselagem()) {
					z0 = Math.min(z0, p.secao().z() - p.tipo().comprimento / 2.0);
					z1 = Math.max(z1, p.secao().z() + p.tipo().comprimento / 2.0);
				}
			}
			return z0 == Double.MAX_VALUE ? new double[] {0, 0} : new double[] {(c[2] - z0) / 16.0, (z1 - c[2]) / 16.0};
		}

		/**
		 * Um PEDAÇO DEITADO de barriga (o grupo rígido, como o do partido: os 3 pontos de baixo, o desenho encostado, os deslizes) com o
		 * meio em u (no do nariz, a frente em u), girado do rumo do deslize, 'lado' de lado; tenta 4 vezes, cada vez um pouco para trás e
		 * menos girado ('tentativas': TENTATIVAS_DO_PEDACO, ou TENTATIVAS_DO_TONEL; até 'vezes'). Devolve o U POSTO (a frente, no do nariz; o meio, nos outros; a seção sozinha
		 * acomodada pela secaoSolta, pelo lugar onde ela ficou), ou NaN se não coube.
		 */
		double grupo(List<Montagem.Parte> g, double u, boolean frente, double giro, double lado, List<Montagem.Parte> fus, Set<Integer> quebras,
				Rotulo rot, double[][] tentativas, int vezes) {
			double[] c = CenasDosAvioes.corpo(g);
			double frenteZ = Double.MAX_VALUE;
			for (Montagem.Parte p : g) {
				if (p.secao().papel().daFuselagem()) {
					frenteZ = Math.min(frenteZ, p.secao().z() - p.tipo().comprimento / 2.0);
				}
			}
			double ateAFrente = frenteZ == Double.MAX_VALUE ? 0 : (c[2] - frenteZ) / 16.0;
			// a FAIXA LARGA (a catástrofe, PEDACO_AO_LADO): depois das tentativas no sulco, o pedaço escorregado para fora dele, um de cada lado
			// (o lado sorteado primeiro), a beira do sulco e o raio da fuselagem de lado, pouco girado
			int aoLado = vezes >= tentativas.length && this.liga(Regra.PEDACO_AO_LADO) && this.temFaixaLarga() ? 2 : 0;
			double foraDoSulco = this.q.larguraDoSulco() / 2 + 1.5 + this.q.medidas().raio() + 0.5;
			for (int vez = 0; vez < Math.min(vezes, tentativas.length) + aoLado; vez++) {
				boolean deLado = vez >= Math.min(vezes, tentativas.length);
				double[] tentativa = deLado ? new double[] {0, 0.3, 1} : tentativas[vez];
				double uu = u + tentativa[0] * 4 / this.linha.comp;
				float rg = (float) (this.linha.rumo() + giro * tentativa[1]);
				double ladoAqui = deLado ? (vez == Math.min(vezes, tentativas.length) ? 1 : -1) * (lado < 0 ? -1 : 1) * foraDoSulco : lado * tentativa[2];
				double[] alvo = this.linha.ponto(uu, ladoAqui);
				double[] fr = Trens.frente(rg);
				double tx = frente ? alvo[0] - fr[0] * ateAFrente : alvo[0];
				double tz = frente ? alvo[1] - fr[1] * ateAFrente : alvo[1];
				Ficha fx = this.ficha(tx, tz);
				Function<Montagem.Parte, Montagem.Acabamento> ac = CenasDosAvioes.coerente(CenasDosAvioes.deBarriga(fx, g, quebras, fus));
				Montagem.Pose pose = this.deitado(g, ac, tx, tz, rg, 0, fx);
				if (pose == null) {
					continue;
				}
				if (g.size() == 1 && !CenasDosAvioes.apoiadaNoChao(this.m, CenasDosAvioes.carros(fx, g, pose, ac).get(0), this.ctx)) {
					// a seção sozinha que os 3 apoios deixaram sem apoio pelo desenho: a seção solta acomodada (como no partido)
					Montagem.Parte so = g.get(0);
					if (this.tombos < TOMBOS_DA_CENA) {
						this.tombos++;
						int antes = this.l.tamanho();
						if (CenasDosAvioes.secaoSolta(this.m, this.l, fx, so, ac.apply(so), rg, 0, 0, tx, tz, 3, this.ctx) && this.faceNoChao(antes)
								&& this.naOrdem(g, antes, rot)) {
							// o u pelo lugar onde ela ficou (a busca de perto e o tombo a tiram do lugar pedido)
							Carro posta = this.l.carros.get(this.l.tamanho() - 1);
							this.posta(so, posta, uu, rot, frente);
							double meio = this.linha.uEm(posta.x(), posta.z())[0];
							return frente ? meio + ateAFrente / this.linha.comp : meio;
						}
					}
					continue;
				}
				int antes = this.l.tamanho();
				pose = CenasDosAvioes.deslizarGrupo(this.m, this.l, fx, g, pose, ac, c, this.ctx);
				if (pose == null || !this.faceNoChao(antes) || !this.naOrdem(g, this.l.tamanho() - g.size(), rot)) {
					continue;
				}
				int ini = this.l.tamanho() - g.size();
				for (int k = 0; k < g.size(); k++) {
					this.posta(g.get(k), this.l.carros.get(ini + k), uu, rot, frente);
				}
				return uu;
			}
			return Double.NaN;
		}

		/**
		 * O GRUPO DEITADO pela POSE DIRETA (⛑ 10/10/2026, a primeira sonda: a pose pelos 3 apoios das caixas, a do partido do aeroporto,
		 * quase nunca cabia no sulco da cidade, estreito e com o fundo em degraus de 1 bloco ao longo da rua; as caixas, mais grossas que o
		 * desenho nas quinas, "entravam" de 0,6 a 3 blocos e a pose ficava torta): o corpo em (tx, tz), no rumo 'rg', com a rolagem 'rol' e
		 * a inclinação do chão entre as duas pontas (até 15 graus), a barriga no chão debaixo do corpo; quem encosta é o DESENHO
		 * (CenasDosAvioes.encostar: nada dele dentro do chão, quem encosta no firme, a face de baixo a até 0,85 do chão), e os contatos das
		 * caixas ficam no firme. Null (com a recusa) se não cabe.
		 */
		Montagem.Pose deitado(List<Montagem.Parte> g, Function<Montagem.Parte, Montagem.Acabamento> ac, double tx, double tz, float rg, float rol, Ficha fx) {
			return this.deitado(g, ac, tx, tz, rg, rol, fx, GIROS_DO_DEITADO);
		}

		/** O mesmo, com os giros dados (a cauda de pé: GIROS_DA_CAUDA). */
		Montagem.Pose deitado(List<Montagem.Parte> g, Function<Montagem.Parte, Montagem.Acabamento> ac, double tx, double tz, float rg, float rol, Ficha fx,
				double[][] giros) {
			double[] c = CenasDosAvioes.corpo(g);
			double z0 = Double.MAX_VALUE;
			double z1 = -Double.MAX_VALUE;
			double baixo = Double.MAX_VALUE;
			for (double[] gd : PoseNosApoios.guardas(g, ac)) {
				z0 = Math.min(z0, gd[2]);
				z1 = Math.max(z1, gd[2]);
				baixo = Math.min(baixo, rol > 90 || rol < -90 ? -gd[1] : gd[1]);
			}
			baixo = rol > 90 || rol < -90 ? -baixo : baixo;
			ChaoDosAvioes chao = CenasDosAvioes.chao(this.m, this.ctx);
			double hc = chao.altura(tx, tz);
			if (chao.coluna((int) Math.floor(tx), (int) Math.floor(tz)) == null) {
				this.m.recusa("metropole_grupo_fora_do_chao");
				return null;
			}
			double[] fr = Trens.frente(rg);
			double af = (c[2] - z0) / 16.0;
			double at = (z1 - c[2]) / 16.0;
			// a conta barata antes do desenho: o retângulo do grupo deitado (o comprimento, a meia largura das guardas) todo no chão conhecido
			double meiaLargura = 0;
			for (double[] gd : PoseNosApoios.guardas(g, ac)) {
				meiaLargura = Math.max(meiaLargura, Math.abs(gd[0] - c[0]) / 16.0);
			}
			if (!retanguloNoChao(chao, tx, tz, fr, af, at, Math.min(meiaLargura, 3.5))) {
				this.m.recusa("metropole_grupo_fora_do_chao");
				return null;
			}
			double hf = chao.altura(tx + fr[0] * af, tz + fr[1] * af);
			double ht = chao.altura(tx - fr[0] * at, tz - fr[1] * at);
			double base = 0;
			double fx0 = tx + fr[0] * af;
			double fz0 = tz + fr[1] * af;
			double tx0 = tx - fr[0] * at;
			double tz0 = tz - fr[1] * at;
			if (chao.coluna((int) Math.floor(fx0), (int) Math.floor(fz0)) != null && chao.coluna((int) Math.floor(tx0), (int) Math.floor(tz0)) != null
					&& af + at > 1) {
				base = Math.toDegrees(Math.atan2(hf - ht, af + at));
			}
			// a inclinação do chão entre as pontas e, em volta dela, as que deixam o desenho apoiado no degrau do fundo do sulco (o greide)
			for (double[] t : giros) {
				float incl = (float) Math.max(-15, Math.min(15, base + t[0]));
				float r = (float) (rol + t[1]);
				Montagem.Pose sem = new Montagem.Pose(0, 0, 0, rg, incl, r);
				double[] w = sem.noMundo(c[0], baixo, c[2]);
				Montagem.Pose pose = CenasDosAvioes.encostar(this.m, fx, g, new Montagem.Pose(tx - w[0], hc - w[1], tz - w[2], rg, incl, r), ac, this.ctx);
				if (pose == null) {
					this.m.recusa("metropole_grupo_no_chao_mole");
					continue;
				}
				if (!CenasDosAvioes.contatosFirmes(this.m, pose, g, ac, this.ctx)) {
					this.m.recusa("metropole_grupo_contato_mole");
					continue;
				}
				return pose;
			}
			return null;
		}

		/**
		 * Anota a seção 'p' posta como o Carro 'c' (o meio dele: onde ela ficou), o nariz meio coberto em 40% (o grupo dele) e onde o nariz
		 * do chão ficou (a ponta: o meio dele mais meio comprimento no rumo do deslize).
		 */
		void posta(Montagem.Parte p, Carro c, double u, Rotulo rot, boolean frente) {
			this.onde.add(new Posta(p.secao().papel(), rot.naCena(), rot.pedaco(), u, rot.jeito(), rot.predio(), p.secao().lado(), c.x(), c.z()));
			Papel papel = p.secao().papel();
			if (this.linha != null && rot.pedaco() >= 0 && "chao".equals(rot.jeito()) && (papel == Papel.NARIZ || papel == Papel.TONEL || papel == Papel.TONEL_ASA)) {
				// a ordem do chão posta (cabeNaOrdem): o meio e o fim (o meio menos meio comprimento) desta seção da fuselagem
				double uc = this.linha.uEm(c.x(), c.z())[0];
				double fim = uc - c.tipo().comprimento / 32.0 / this.linha.comp;
				this.meioMaisAtras = Math.min(this.meioMaisAtras, uc);
				this.fimPosto = Math.min(this.fimPosto, fim);
				this.ultimoFim = fim;
				if (papel == Papel.NARIZ) {
					this.meioDoNariz = uc;
				}
			}
			if (p.secao().papel() == Papel.NARIZ && "chao".equals(rot.jeito()) && this.linha != null) {
				double meia = c.tipo().comprimento / 32.0;
				this.nariz = new double[] {c.x() + this.linha.rx * meia, c.z() + this.linha.rz * meia, this.linha.rx, this.linha.rz};
			}
			if (frente && p.secao().papel() == Papel.NARIZ && this.l.tamanho() > 0) {
				double[] centro = this.l.centros.get(this.l.tamanho() - 1);
				if (centro != null && this.qq.nextDouble() < NARIZ_COBERTO) {
					this.coberto.add(centro);
				}
			}
		}

		/**
		 * Uma SEÇÃO SOLTA (acomodada, rasgada) no ponto u da linha, a 'lado' de lado, procurando até 'raio' em volta, pelos passos ao longo
		 * da linha (PASSOS_DA_SOLTA; a do pedaço do nariz, PASSOS_DO_NARIZ, sem o passo para a frente: nada dele passa de S; a da cauda,
		 * PASSOS_DA_CAUDA). Devolve se pôs.
		 */
		boolean solta(Montagem.Parte p, double u, double lado, double raio, Rotulo rot) {
			return this.solta(p, u, lado, raio, rot, true);
		}

		/** O mesmo; com 'tombar', sem lugar plano em nenhum passo, o tombo no lugar pedido (tombada). */
		boolean solta(Montagem.Parte p, double u, double lado, double raio, Rotulo rot, boolean tombar) {
			for (double passo : rot.doNariz() ? PASSOS_DO_NARIZ : "cauda".equals(rot.naCena()) ? PASSOS_DA_CAUDA : PASSOS_DA_SOLTA) {
				double uu = u + passo / this.linha.comp;
				double[] w = this.linha.ponto(uu, lado);
				if (this.soltaEm(p, w[0], w[1], raio, uu, rot, false)) {
					return true;
				}
			}
			if (!tombar) {
				return false;
			}
			double[] w = this.linha.ponto(u, lado);
			return this.tombada(p, w[0], w[1], u, rot);
		}

		boolean soltaEm(Montagem.Parte p, double x, double z, double raio, double u, Rotulo rot) {
			return this.soltaEm(p, x, z, raio, u, rot, true);
		}

		/**
		 * A SEÇÃO SOLTA no LUGAR PLANO mais perto de (x, z), até 'raio' (a seção acomodada, o desenho encostado e apoiado no chão de verdade);
		 * com 'tombar', sem lugar plano, o tombo no lugar pedido (tombada). Devolve se pôs.
		 */
		boolean soltaEm(Montagem.Parte p, double x, double z, double raio, double u, Rotulo rot, boolean tombar) {
			Ficha fx = this.ficha(x, z);
			Montagem.Acabamento a = CenasDosAvioes.soltaRasgada(fx, p, CenasDosAvioes.acabamento(fx).apply(p), this.qq);
			float[] g = this.giroNaRua(fx, p, a, x, z);
			// a seção acomodada num chão plano (a mesma conta da secaoSolta: o giro é o começo da queda) e o desenho dela
			Carro base = CenasDasQuedas.solta(fx, p, a, g[0], g[1], g[2]);
			Carro acomodada = base.tipo().aviao() ? CenasDosAvioes.acomodadaDeitada(base, CenasDosAvioes.forma(p.secao().papel(), base)) : base;
			ChaoDosAvioes chao = CenasDosAvioes.chao(this.m, this.ctx);
			if (acomodada != null) {
				// os lugares em volta (o pedido, depois anéis de 1,5 em 1,5 até o raio, 8 em cada), com o chão conhecido debaixo da seção (a
				// metade da menor medida dela), e neles o LUGAR PLANO (o desenho encosta, apoiado no chão de verdade): ⛑ 10/10/2026, o perfil
				// da sonda: a busca da secaoSolta em cada lugar tombava a seção em todo degrau (o tombo no chão do lugar) e custava ~40% da conta
				double meia = Math.max(0.5, Math.min(p.tipo().largura, p.tipo().comprimento) / 32.0);
				double[] pts = CenasDosAvioes.desenho(acomodada);
				for (double r = 0; r <= raio + 1e-9; r += 1.5) {
					int n = r == 0 ? 1 : 8;
					for (int k = 0; k < n; k++) {
						double ang = 2 * Math.PI * k / n;
						double cx = Montagem.quantizar(x + Math.cos(ang) * r);
						double cz = Montagem.quantizar(z + Math.sin(ang) * r);
						if (!this.cabeNaOrdem(p, rot, cx, cz) || !chaoEmVolta(chao, cx, cz, meia)) {
							continue;
						}
						double ch = CenasDosAvioes.peloDesenho(this.m, pts, cx, cz, CenasDosAvioes.ENTERRADA, this.ctx);
						if (Double.isNaN(ch)) {
							continue;
						}
						Carro posta = acomodada.comLugar(cx, cz, Montagem.quantizar(ch));
						if (posta.tipo().aviao() && !CenasDosAvioes.apoiadaNoChao(this.m, posta, this.ctx)) {
							continue;
						}
						int antes = this.l.tamanho();
						if (CenasDosAvioes.cabeSolta(this.m, this.l, p, posta, this.ctx) && this.faceNoChao(antes)) {
							this.posta(p, posta, u, rot, false);
							return true;
						}
					}
				}
			}
			if (tombar) {
				return this.tombada(p, x, z, u, rot);
			}
			this.m.recusa("metropole_solta_sem_lugar_plano");
			return false;
		}

		/**
		 * O GIRO DA SEÇÃO SOLTA NA CIDADE (o giroDaSolta, com o rumo da rua ali: o comprido dela ao longo da rua, a mais larga que comprida
		 * de través, e o sorteio do rumo em GIRO_NA_RUA do dele). ⛑ 10/10/2026, a prévia de cima das quedas: com o rumo do
		 * deslize e o sorteio de ±40 graus do ermo, a asa ficava atravessada na rua (a envergadura de través) e quase nunca cabia (as asas
		 * em 7 de 89 rasantes).
		 */
		float[] giroNaRua(Ficha fx, Montagem.Parte p, Montagem.Acabamento a, double x, double z) {
			double rua = this.chao.rumoDaRua((int) Math.floor(x), (int) Math.floor(z));
			float base = (float) (!Double.isNaN(rua) ? rua : this.linha != null ? this.linha.rumo() : 0);
			if (p.tipo().largura > p.tipo().comprimento) {
				// a seção mais larga que comprida (a asa de fora, a envergadura no x do modelo): de través no rumo
				base += 90;
			}
			float[] g = CenasDosAvioes.giroDaSolta(fx, p, a, this.qq, base);
			g[0] = (float) (base + (g[0] - base) * GIRO_NA_RUA);
			return g;
		}

		/**
		 * Sem lugar plano em volta: a CenasDosAvioes.secaoSolta no lugar pedido (a busca de perto e, por último, o tombo sobre o degrau), até
		 * TOMBOS_DA_CENA vezes na queda. Devolve se pôs.
		 */
		boolean tombada(Montagem.Parte p, double x, double z, double u, Rotulo rot) {
			if (this.tombos >= TOMBOS_DA_CENA) {
				this.m.recusa("metropole_solta_sem_tombo");
				return false;
			}
			ChaoDosAvioes chao = CenasDosAvioes.chao(this.m, this.ctx);
			if (!chaoEmVolta(chao, x, z, 0.5)) {
				this.m.recusa("metropole_solta_sem_lugar");
				return false;
			}
			this.tombos++;
			Ficha fx = this.ficha(x, z);
			Montagem.Acabamento a = CenasDosAvioes.soltaRasgada(fx, p, CenasDosAvioes.acabamento(fx).apply(p), this.qq);
			float[] g = this.giroNaRua(fx, p, a, x, z);
			int antes = this.l.tamanho();
			if (CenasDosAvioes.secaoSolta(this.m, this.l, fx, p, a, g[0], g[1], g[2], x, z, 1.2, this.ctx) && this.faceNoChao(antes)
					&& this.naOrdem(List.of(p), antes, rot)) {
				// o meio de onde ela ficou (a busca e o tombo a tiram do lugar pedido)
				Carro posta = this.l.carros.get(this.l.tamanho() - 1);
				this.posta(p, posta, u, rot, false);
				return true;
			}
			this.m.recusa("metropole_solta_sem_lugar");
			return false;
		}

		/** Os tombos tentados na queda (TOMBOS_DA_CENA). */
		int tombos;

		/**
		 * A CAUDA (o plano, 4.7; D 7.1 e 7.2): DE PÉ (o grupo da cauda, da deriva e dos profundores pelos 3 pontos de baixo) de 0,55 a 0,8;
		 * PRESA no prédio de alto cortado do plano (os 3 pontos de baixo na laje que ficou: o andar dele, no contexto; o maior vão dos apoios
		 * fica nas medidas); DEITADA (as seções soltas, acomodadas) de 0,55 a 0,8, e é para onde vão as outras quando não cabem. A de pé e a
		 * presa tentam CAUDA_COM_PROFUNDORES vezes com os profundores e as outras sem eles (largos: o sulco e o lote são estreitos), que
		 * ficam soltos ao lado.
		 */
		void cauda(List<Montagem.Parte> cauda, boolean avenida) {
			if (cauda.isEmpty()) {
				return;
			}
			PoseDaCauda pose = this.q.cauda().pose();
			double[] faixa = avenida ? new double[] {0.75, 0.9} : this.ordem.apply(Papel.CAUDA);
			boolean temDeriva = CenasDosAvioes.parte(cauda, Papel.CAUDA, 0) != null && CenasDosAvioes.parte(cauda, Papel.DERIVA, 0) != null;
			List<Montagem.Parte> semProfundores = new ArrayList<>();
			List<Montagem.Parte> profundores = new ArrayList<>();
			for (Montagem.Parte p : cauda) {
				(p.secao().papel() == Papel.PROFUNDOR ? profundores : semProfundores).add(p);
			}
			if (pose == PoseDaCauda.PRESA) {
				Corte co = this.q.corte(this.q.cauda().predio());
				if (co != null && temDeriva && this.liga(Regra.PRESA)) {
					double[] onde = this.presa(cauda, co, CAUDA_COM_PROFUNDORES);
					if (onde == null && !profundores.isEmpty()) {
						onde = this.presa(semProfundores, co, CAUDA_TENTATIVAS - CAUDA_COM_PROFUNDORES);
						if (onde != null) {
							for (Montagem.Parte p : profundores) {
								this.soltaEm(p, onde[0], onde[1], 6, Double.NaN, new Rotulo("cauda", -1, co.predio().semente(), "predio", false));
							}
						}
					}
					if (onde != null) {
						this.caudaPosta = PoseDaCauda.PRESA;
						return;
					}
				}
				this.m.recusa("metropole_cauda_presa_sem_laje");
				// a presa que não coube (ou sem a deriva): as seções soltas DEITADAS NO LEITO, onde a parte b abriu o prédio (⛑ a
				// revisão da integração, 11/10/2026: deitada no chão do sulco, longe do prédio, o leito ficava uma vala retangular vazia de 1 a 4
				// andares, em 1 das 3 presas pedidas dos mundos 11, 22 e 33); as que não acharam lugar nele vão ao chão do sulco pela deitada de
				// sempre (⛑ a revisão da revisão, 11/10/2026: o leito com uma seção bastava, e as outras sumiam do avião: a deriva, a que diz
				// que é a cauda, na queda da avenida do mundo 11)
				if (co != null && this.liga(Regra.DEITADA_NO_LEITO)) {
					List<Montagem.Parte> sobra = this.deitadaNoLeito(cauda, co);
					if (sobra.size() < cauda.size()) {
						this.caudaPosta = PoseDaCauda.DEITADA;
						if (this.liga(Regra.SOBRA_DO_LEITO)) {
							this.deitada(cauda, sobra, faixa);
						}
						return;
					}
				}
			}
			if (pose == PoseDaCauda.DE_PE && temDeriva) {
				// a CAMA DA CAUDA (a catástrofe, 11/10/2026): o chão plano que o plano raspou para ela, primeiro
				double[] cama = this.liga(Regra.CAUDA_NA_CAMA) ? this.q.camaDaCauda() : null;
				for (int vez = 0; cama != null && vez < 2; vez++) {
					boolean inteira = vez == 0 || profundores.isEmpty();
					if (vez == 1 && profundores.isEmpty()) {
						break;
					}
					double u = this.linha.uEm(cama[0], cama[1])[0];
					float rg = (float) (Trens.rumo(cama[2], cama[3]) + (this.qq.nextDouble() * 2 - 1) * 4);
					if (this.dePe(inteira ? cauda : semProfundores, cama[0], cama[1], rg, u, Rotulo.chao("cauda")) != null) {
						this.caudaPosta = PoseDaCauda.DE_PE;
						if (!inteira) {
							for (Montagem.Parte p : profundores) {
								double[] w = {cama[0] - cama[3] * p.secao().lado() * cama[5], cama[1] + cama[2] * p.secao().lado() * cama[5]};
								this.soltaEm(p, w[0], w[1], 6, u, Rotulo.chao("cauda"));
							}
						}
						return;
					}
				}
				for (int vez = 0; vez < CAUDA_TENTATIVAS; vez++) {
					boolean inteira = vez < CAUDA_COM_PROFUNDORES || profundores.isEmpty();
					double u = this.uDaCauda(faixa, cauda);
					double lado = (this.qq.nextDouble() - 0.5) * 3;
					float rg = (float) (this.linha.rumo() + (this.qq.nextDouble() * 2 - 1) * GIRO_DA_CAUDA);
					double[] w = this.linha.ponto(u, lado);
					if (this.dePe(inteira ? cauda : semProfundores, w[0], w[1], rg, u, Rotulo.chao("cauda")) != null) {
						this.caudaPosta = PoseDaCauda.DE_PE;
						if (!inteira) {
							for (Montagem.Parte p : profundores) {
								this.solta(p, u + (this.qq.nextDouble() - 0.5) * 0.04, p.secao().lado() * (3 + 2 * this.qq.nextDouble()), 6, Rotulo.chao("cauda"));
							}
						}
						return;
					}
				}
				// a FAIXA LARGA (a catástrofe): o chão plano ao lado do sulco, de cada lado, mais longe a cada par, mais girada
				if (this.liga(Regra.CAUDA_NA_FAIXA) && this.temFaixaLarga()) {
					double meiaDaCauda = this.q.variante().meiaDaCauda();
					int primeiro = this.qq.nextBoolean() ? 1 : -1;
					for (int vez = 0; vez < CAUDA_NA_FAIXA; vez++) {
						boolean inteira = vez < 2 || profundores.isEmpty();
						double u = this.uDaCauda(faixa, cauda);
						int sinal = vez % 2 == 0 ? primeiro : -primeiro;
						double lado = sinal * (this.q.larguraDoSulco() / 2 + 1.5 + (inteira ? meiaDaCauda : 2.5) + CAUDA_PASSO_DE_LADO * (vez / 2));
						float rg = (float) (this.linha.rumo() + (this.qq.nextDouble() * 2 - 1) * GIRO_DA_CAUDA_NA_FAIXA);
						double[] w = this.linha.ponto(u, lado);
						if (this.dePe(inteira ? cauda : semProfundores, w[0], w[1], rg, u, Rotulo.chao("cauda")) != null) {
							this.caudaPosta = PoseDaCauda.DE_PE;
							if (!inteira) {
								for (Montagem.Parte p : profundores) {
									this.solta(p, u + (this.qq.nextDouble() - 0.5) * 0.04, lado + p.secao().lado() * (3 + 2 * this.qq.nextDouble()), 6,
											Rotulo.chao("cauda"));
								}
							}
							return;
						}
					}
				}
				this.m.recusa("metropole_cauda_de_pe_sem_lugar");
			}
			// deitada: as seções soltas
			if (this.deitada(cauda, cauda, faixa)) {
				this.caudaPosta = PoseDaCauda.DEITADA;
			}
		}

		/**
		 * A CAUDA DEITADA no chão do sulco: as seções 'partes' do grupo 'cauda' soltas (acomodadas, com o tombo) no u da cauda (o do grupo
		 * inteiro, uDaCauda), cada uma a até 2 de lado. Devolve se alguma ficou.
		 */
		boolean deitada(List<Montagem.Parte> cauda, List<Montagem.Parte> partes, double[] faixa) {
			if (partes.isEmpty()) {
				return false;
			}
			double u = this.uDaCauda(faixa, cauda);
			boolean alguma = false;
			for (Montagem.Parte p : partes) {
				alguma |= this.solta(p, u + (this.qq.nextDouble() - 0.5) * 0.04, (this.qq.nextDouble() - 0.5) * 4, 6, Rotulo.chao("cauda"));
			}
			return alguma;
		}

		/**
		 * O grupo da cauda DE PÉ em (x, z) no rumo 'rg' (a cauda, a deriva e os profundores juntos, de barriga, a deriva para cima: a pose
		 * direta, deitado): a pose posta, ou null.
		 */
		Montagem.Pose dePe(List<Montagem.Parte> cauda, double x, double z, float rg, double u, Rotulo rot) {
			Ficha fx = this.ficha(x, z);
			Function<Montagem.Parte, Montagem.Acabamento> base = CenasDosAvioes.acabamento(fx);
			Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
				Montagem.Acabamento a = base.apply(p);
				int am = p.secao().papel() == Papel.CAUDA ? CenasDosAvioes.com(0, p, Amassado.Zona.FRENTE, "ruptura") : 0;
				return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(am), -1, -1, 0,
						CenasDosAvioes.bits(p.tipo(), "cinta_frente", "cinta_tras"));
			};
			Montagem.Pose pose = this.deitado(cauda, ac, x, z, rg, 0, fx, GIROS_DA_CAUDA);
			if (pose == null) {
				this.m.recusa("metropole_cauda_sem_apoio");
				return null;
			}
			int antes = this.l.tamanho();
			Montagem.Pose posta = CenasDosAvioes.deslizarGrupo(this.m, this.l, fx, cauda, pose, ac, CenasDosAvioes.corpo(cauda), this.ctx);
			if (posta != null && (!this.faceNoChao(antes) || !this.naOrdem(cauda, antes, rot))) {
				posta = null;
			}
			if (posta == null) {
				return null;
			}
			int ini = this.l.tamanho() - cauda.size();
			for (int k = 0; k < cauda.size(); k++) {
				this.posta(cauda.get(k), this.l.carros.get(ini + k), u, rot, false);
			}
			return posta;
		}

		/**
		 * A CAUDA PRESA no prédio de alto cortado (o plano, 3.9; D 7.2): deitada pelos 3 pontos de baixo na laje que ficou (o chão do
		 * andar do prédio no contexto: o bloco firme mais alto do desenho), no leito do plano (desde a integração; sem ele, no meio da
		 * passagem da linha pelo lote), girada até GIRO_DA_CAUDA, em até 'vezes' lugares; o vão das 3 guardas da pose até a laje (o
		 * PoseNosApoios, antes do encostar) vai para as medidas. Devolve o lugar {x, z}, ou null.
		 */
		double[] presa(List<Montagem.Parte> cauda, Corte co, int vezes) {
			double[] a = co.entrada();
			double[] b = co.saida();
			double[] rv = this.q.rumoDoVoo();
			QuedaNaMetropole.Cauda leito = this.q.cauda();
			boolean noLeito = !Double.isNaN(leito.x()) && this.liga(Regra.CAUDA_NO_LEITO);
			int lugares = noLeito ? Math.max(vezes, PASSOS_NO_LEITO.length) : vezes;
			for (int vez = 0; vez < lugares; vez++) {
				double x;
				double z;
				if (noLeito) {
					// O LEITO DO PLANO (a integração, 10/10/2026: a parte b desce o corte até a laje ali): o meio dele e, nas outras vezes, um
					// pouco para a frente, para trás ou de lado (PASSOS_NO_LEITO: ao longo do rumo e de través); ⛑ antes, o meio da passagem da
					// linha pelo lote, que em 7 dos 19 prédios nem cruza o lote (o eixo passa ao lado), e o topo do corte de paredes, aço e lajes
					// de andares diferentes
					double[] passo = PASSOS_NO_LEITO[vez % PASSOS_NO_LEITO.length];
					x = leito.x() + leito.rumoX() * passo[0] - leito.rumoZ() * passo[1];
					z = leito.z() + leito.rumoZ() * passo[0] + leito.rumoX() * passo[1];
				} else {
					double t = 0.5 + (this.qq.nextDouble() - 0.5) * 0.6;
					x = a[0] + (b[0] - a[0]) * t;
					z = a[1] + (b[1] - a[1]) * t;
				}
				if (!co.predio().contem((int) Math.floor(x), (int) Math.floor(z))) {
					continue;
				}
				float rg = (float) (Trens.rumo(rv[0], rv[1]) + (this.qq.nextDouble() * 2 - 1) * GIRO_DA_CAUDA);
				// a pose pelos 3 pontos de baixo na laje (o deitar, com o chão do andar), o desenho encostado, o vão das 3 guardas conferido
				// (abaixo); senão, o próximo lugar
				int antes = this.l.tamanho();
				int postasAntes = this.onde.size();
				Montagem.Pose posta = this.presaNaLaje(cauda, x, z, rg, co.predio().semente());
				if (posta == null) {
					continue;
				}
				// OS 3 APOIOS DA POSE a até APOIO_NA_LAJE da laje (o plano, 5.5, teste 6; ⛑ 10/10/2026, a integração: o desenho da cauda de
				// barriga encosta na laje numa linha, a da barriga do cone, e a casca dos pontos do desenho a até 0,05 não tinha área nem segurava
				// o meio do grupo em nenhuma das tentativas da sonda, com a pose pelos 3 apoios das guardas a 0,00 da laje: o apoiosNaLaje do
				// desenho fica para a cauda de pé do chão)
				double vao = this.vaoDaPresa <= APOIO_NA_LAJE ? this.vaoDaPresa : Double.NaN;
				if (Double.isNaN(vao)) {
					// sem os 3 apoios das guardas na laje: tira do lote e tenta o próximo (o teste mede os da pose posta por conta própria:
					// QuedasNaMetropoleTest.apoiosDaPose)
					this.m.recusa("metropole_cauda_presa_sem_3_apoios");
					this.l.cortar(antes);
					while (this.onde.size() > postasAntes) {
						this.onde.remove(this.onde.size() - 1);
					}
					continue;
				}
				this.apoiosDaCauda = vao;
				return new double[] {x, z};
			}
			return null;
		}

		/**
		 * A CAUDA DEITADA NO LEITO (a revisão da integração, 11/10/2026): a presa que não coube, as seções do grupo da cauda soltas
		 * (acomodadas, no andar do prédio: o contexto) nos lugares do leito do plano (QuedaNaMetropole.Cauda.noLeito), do meio para
		 * as pontas, a cada LUGAR_NO_LEITO blocos ao longo do rumo e de través; cada seção no primeiro lugar em que cabe e, sem lugar plano
		 * nenhum, o tombo no meio do leito (a revisão da revisão, 11/10/2026; a Regra SOBRA_DO_LEITO). Devolve as seções que não ficaram nele
		 * (sem o leito no plano, todas), na ordem do grupo.
		 */
		List<Montagem.Parte> deitadaNoLeito(List<Montagem.Parte> cauda, Corte co) {
			QuedaNaMetropole.Cauda ca = this.q.cauda();
			if (Double.isNaN(ca.x())) {
				return cauda;
			}
			// os lugares do leito, do meio para fora (o retângulo menos meio bloco de margem)
			double mc = ca.meiaComprida() - 0.5;
			double ml = ca.meiaLarga() - 0.5;
			List<double[]> lugares = new ArrayList<>();
			for (double a = 0; a <= mc + 1e-9; a += LUGAR_NO_LEITO) {
				for (double b = 0; b <= ml + 1e-9; b += LUGAR_NO_LEITO) {
					for (int sa = a == 0 ? 1 : -1; sa <= 1; sa += 2) {
						for (int sb = b == 0 ? 1 : -1; sb <= 1; sb += 2) {
							lugares.add(new double[] {ca.x() + ca.rumoX() * a * sa - ca.rumoZ() * b * sb, ca.z() + ca.rumoZ() * a * sa + ca.rumoX() * b * sb,
									a * a + b * b});
						}
					}
				}
			}
			lugares.sort((u, w) -> Double.compare(u[2], w[2]));
			Rotulo rot = new Rotulo("cauda", -1, co.predio().semente(), "predio", false);
			List<Montagem.Parte> sobra = new ArrayList<>();
			for (Montagem.Parte p : cauda) {
				boolean posta = false;
				for (double[] l : lugares) {
					if (ca.noLeito((int) Math.floor(l[0]), (int) Math.floor(l[1])) && this.soltaEm(p, l[0], l[1], 0, Double.NaN, rot, false)) {
						posta = true;
						break;
					}
				}
				if (!posta && this.liga(Regra.SOBRA_DO_LEITO)) {
					posta = this.tombada(p, ca.x(), ca.z(), Double.NaN, rot);
				}
				if (!posta) {
					sobra.add(p);
				}
			}
			return sobra;
		}

		/** O maior vão dos 3 apoios da pose da última cauda presa deitada (PoseNosApoios.Resultado.vao: as guardas contra a laje). */
		double vaoDaPresa = Double.NaN;

		/** Os Carros do lote do índice 'desde' em diante. */
		List<Carro> carrosDoLote(int desde) {
			return new ArrayList<>(this.l.carros.subList(desde, this.l.tamanho()));
		}

		/**
		 * O grupo da cauda deitado pelos 3 PONTOS DE BAIXO (o CenasDosAvioes.deitar, as caixas a até DENTRO_DO_CHAO_DA_CIDADE no chão do
		 * contexto: o andar do prédio), o desenho encostado e os contatos no firme, e posto no lote (os deslizes); a pose posta, ou null.
		 */
		Montagem.Pose presaNaLaje(List<Montagem.Parte> cauda, double x, double z, float rg, long predio) {
			Ficha fx = this.ficha(x, z);
			Function<Montagem.Parte, Montagem.Acabamento> base = CenasDosAvioes.acabamento(fx);
			Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
				Montagem.Acabamento a = base.apply(p);
				int am = p.secao().papel() == Papel.CAUDA ? CenasDosAvioes.com(0, p, Amassado.Zona.FRENTE, "ruptura") : 0;
				return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(am), -1, -1, 0,
						CenasDosAvioes.bits(p.tipo(), "cinta_frente", "cinta_tras"));
			};
			PoseNosApoios.Resultado r = CenasDosAvioes.deitar(this.m, cauda, ac, x, z, rg, false, this.ctx);
			if (r == null || r.folgaDosOutros() < -DENTRO_DO_CHAO_DA_CIDADE || r.vao() > CenasDosAvioes.VAO_DO_APOIO * 2
					|| !CenasDosAvioes.contatosFirmes(this.m, r, cauda, ac, this.ctx)) {
				this.m.recusa("metropole_cauda_presa_sem_apoio");
				return null;
			}
			this.vaoDaPresa = r.vao();
			Montagem.Pose pose = CenasDosAvioes.encostar(this.m, fx, cauda, r.pose(), ac, this.ctx);
			if (pose == null) {
				this.m.recusa("metropole_cauda_presa_no_chao_mole");
				return null;
			}
			int antes = this.l.tamanho();
			Montagem.Pose posta = CenasDosAvioes.deslizarGrupo(this.m, this.l, fx, cauda, pose, ac, CenasDosAvioes.corpo(cauda), this.ctx);
			if (posta != null && !this.faceNoChao(antes)) {
				posta = null;
			}
			if (posta == null) {
				return null;
			}
			int ini = this.l.tamanho() - cauda.size();
			for (int k = 0; k < cauda.size(); k++) {
				this.posta(cauda.get(k), this.l.carros.get(ini + k), Double.NaN, new Rotulo("cauda", -1, predio, "predio", false), false);
			}
			return posta;
		}

		/**
		 * As ASAS que não ficaram presas: as que saíram no ar, cada uma onde o acontecimento dela a deixou (a coluna livre ao pé da fachada;
		 * sem ela, o alto do prédio: o andar dele) e as presas que não couberam no pedaço do tonel da asa, ao lado dele.
		 */
		void asasSoltas(List<Montagem.Parte> asas, List<Montagem.Parte> presas, Map<Montagem.Parte, Destroco> doAr) {
			for (Montagem.Parte p : asas) {
				if (presas.contains(p)) {
					continue;
				}
				Destroco d = doAr.get(p);
				boolean posta;
				if (d != null) {
					posta = this.doAr(p, d, 5);
				} else {
					// a presa que não coube no pedaço: ao lado do tonel da asa, no lado dela
					double u = this.entre(this.ordem.apply(Papel.TONEL_ASA));
					posta = this.solta(p, u, p.secao().lado() * (Math.abs(p.secao().x()) / 16.0), 6, Rotulo.chao("asa"));
				}
				if (!posta && this.liga(Regra.ASAS_NA_FAIXA) && this.temFaixaLarga()) {
					// a FAIXA LARGA (a catástrofe): a asa que não achou lugar onde caiu fica no IMPACTO, do lado dela (o chão dos lotes arrasados)
					double meia = this.q.variante().meiaEnvergadura();
					double u = this.entre(ASA_NO_IMPACTO) * meia / Math.max(1e-6, this.linha.comp);
					double lado = (p.secao().lado() < 0 ? -1 : 1) * this.entre(LADO_DA_ASA_NO_IMPACTO) * meia;
					this.solta(p, u, lado, 6, Rotulo.chao("asa"), false);
				}
			}
		}

		/** O plano tem a FAIXA LARGA (a catástrofe: o chão da largura do avião em T)? */
		boolean temFaixaLarga() {
			double[] t = this.q.toque();
			return !Double.isInfinite(this.q.foraDaFaixa(t[0], t[2]));
		}

		/** Uma seção do ar (o acontecimento 'd'): na coluna livre dele, ou, sem ela, no alto do prédio do acontecimento. */
		boolean doAr(Montagem.Parte p, Destroco d, double raio) {
			String naCena = p.secao().papel() == Papel.MOTOR ? "motor" : "asa";
			if (!Double.isNaN(d.caiX())) {
				return this.soltaEm(p, d.caiX(), d.caiZ(), raio, Double.NaN, new Rotulo(naCena, -1, d.predio(), "ar", false));
			}
			if (d.predio() != 0) {
				return this.soltaEm(p, d.x(), d.z(), raio, Double.NaN, new Rotulo(naCena, -1, d.predio(), "predio", false));
			}
			this.m.recusa("metropole_destroco_sem_lugar");
			return false;
		}

		/**
		 * Os MOTORES: o que o plano soltou num prédio (o Destroco MOTOR com o prédio), na coluna livre dele ou no alto do prédio (uma peça do
		 * ar); os outros (os que chegaram ao chão) JOGADOS PARA A FRENTE, de 0,85 a 1,15, de 6 a 20 do lado deles (se ali não cabem, mais
		 * perto do eixo).
		 */
		void motores(List<Montagem.Parte> motores) {
			for (Montagem.Parte p : motores) {
				Destroco d = null;
				for (Destroco x : this.q.destrocos()) {
					if (x.papel() == QuedaNaMetropole.Papel.MOTOR && x.lado() == p.secao().lado() && x.predio() != 0) {
						d = x;
					}
				}
				if (d != null && this.doAr(p, d, 4)) {
					continue;
				}
				double u = this.entre(this.ordem.apply(Papel.MOTOR));
				double lado = p.secao().lado() * this.entre(LADO_DOS_MOTORES);
				for (double f : new double[] {1, 0.5, 0.2}) {
					if (this.solta(p, u, lado * f, 6, Rotulo.chao("motor"), f == 0.2)) {
						break;
					}
				}
			}
		}

		/**
		 * Os PAINÉIS DOS CORTES NO AR (a crítica, 7): de metade dos prédios golpeados no voo, um painel ao pé da saída da linha: na rua, ou,
		 * dentro do lote de um rasgo ou de um alto cortado, só no corte (noCorte; ⛑ 10/10/2026, a revisão: o painel caía no piso do andar do
		 * rasgo em qualquer lugar do lote, nos cômodos de pé).
		 */
		void paineisDosCortes() {
			if (CenasDosAvioes.semPecas(this.fi)) {
				return;
			}
			for (Corte co : this.q.cortes()) {
				boolean noAr = co.tau() < this.q.sToque() && (co.classe() == Classe.ALTO_CORTADO || co.classe() == Classe.RASGO || co.classe() == Classe.SO_A_ASA);
				double u = this.qq.nextDouble();
				long s = this.qq.nextLong();
				float rr = (float) (this.qq.nextDouble() * 360);
				if (!noAr || u >= PAINEL_DO_CORTE) {
					continue;
				}
				double[] sa = co.saida();
				for (int t = 0; t < 6; t++) {
					double ang = this.qq.nextDouble() * 2 * Math.PI;
					double d = 2 + t * 1.2;
					double x = sa[0] + Math.cos(ang) * d;
					double z = sa[1] + Math.sin(ang) * d;
					if (this.liga(Regra.RASTRO_NO_CORTE) && !this.foraDosCortesOuNoCorte(x, z)) {
						continue;
					}
					Ficha fx = this.ficha(x, z);
					int cor = fx.fogo ? PinturasDeAviao.queimada(fx.cores[0]) : fx.cores[0];
					if (this.peca(TipoDeCarro.PECA_PAINEL, x, z, rr, 0, 0, 0, cor, CenasDosAvioes.ferrugemDaPeca(fx, fx.fogo), s)) {
						break;
					}
				}
			}
		}

		/**
		 * O RASTRO DO AVIÃO no piso de cada rasgo e de cada alto cortado no voo (a crítica, 13: sem ele, o rasgo lê como mais uma explosão):
		 * de 0 a 2 peças (as poltronas, um painel) e de 3 a 12 miúdos, ao longo da passagem da linha pelo lote, até 6 de lado, no andar do
		 * prédio (o contexto: o piso do rasgo, a laje do alto cortado), SÓ ONDE O CORTE ABRE (noCorte). ⛑ 10/10/2026, a revisão: sem a
		 * máscara, o lado de ±6 caía nos cômodos de pé ao lado do rasgo (mais largo que o furo da fuselagem), que só se veem pela janela: só
		 * 102 de 303 miúdos e 16 de 35 peças chegavam ao corte. Cada peça tenta até TENTATIVAS_DO_RASTRO lugares, e os miúdos sorteiam até
		 * TENTATIVAS_DO_RASTRO vezes os pontos que pedem.
		 */
		void rastros() {
			boolean mascara = this.liga(Regra.RASTRO_NO_CORTE);
			int tentativas = mascara ? TENTATIVAS_DO_RASTRO : 4;
			for (Corte co : this.q.cortes()) {
				boolean rasgo = co.classe() == Classe.RASGO;
				if (!rasgo && !(co.classe() == Classe.ALTO_CORTADO && co.tau() < this.q.sToque())) {
					continue;
				}
				if (rasgo) {
					this.rasgos++;
				}
				int antes = this.l.tamanho() + this.l.miudos.size();
				double[] a = co.entrada();
				double[] b = co.saida();
				double[] rv = this.q.rumoDoVoo();
				SplittableRandom r = new SplittableRandom(Povoados.mistura(this.fi.semente ^ co.predio().semente()));
				int np = CenasDosAvioes.semPecas(this.fi) ? 0 : PECAS_DO_RASGO[0] + r.nextInt(PECAS_DO_RASGO[1] - PECAS_DO_RASGO[0] + 1);
				int nm = MIUDOS_DO_RASGO[0] + r.nextInt(MIUDOS_DO_RASGO[1] - MIUDOS_DO_RASGO[0] + 1);
				for (int k = 0; k < np; k++) {
					TipoDeCarro t = r.nextDouble() < 0.6 ? TipoDeCarro.PECA_POLTRONAS : TipoDeCarro.PECA_PAINEL;
					long s = r.nextLong();
					float rr = (float) (r.nextDouble() * 360);
					int cor = t == TipoDeCarro.PECA_POLTRONAS ? Pinturas.tom(CenasDosAvioes.CORES_DAS_POLTRONAS[r.nextInt(CenasDosAvioes.CORES_DAS_POLTRONAS.length)], r)
							: this.fi.cores[0];
					for (int tent = 0; tent < tentativas; tent++) {
						double t0 = r.nextDouble();
						double lado = (r.nextDouble() * 2 - 1) * LADO_DO_RASGO;
						double x = a[0] + (b[0] - a[0]) * t0 - rv[1] * lado;
						double z = a[1] + (b[1] - a[1]) * t0 + rv[0] * lado;
						if (!co.predio().contem((int) Math.floor(x), (int) Math.floor(z)) || mascara && !this.noCorte(co, x, z)) {
							continue;
						}
						Ficha fx = this.ficha(x, z);
						if (this.peca(t, x, z, rr, 0, 0, 0, t == TipoDeCarro.PECA_PAINEL && fx.fogo ? PinturasDeAviao.queimada(cor) : cor,
								CenasDosAvioes.ferrugemDaPeca(fx, fx.fogo), s)) {
							break;
						}
					}
				}
				List<double[]> pts = new ArrayList<>();
				for (int k = 0; pts.size() < nm && k < (mascara ? nm * TENTATIVAS_DO_RASTRO : nm); k++) {
					double t0 = r.nextDouble();
					double lado = (r.nextDouble() * 2 - 1) * LADO_DO_RASGO;
					double x = a[0] + (b[0] - a[0]) * t0 - rv[1] * lado;
					double z = a[1] + (b[1] - a[1]) * t0 + rv[0] * lado;
					if (co.predio().contem((int) Math.floor(x), (int) Math.floor(z)) && (!mascara || this.noCorte(co, x, z))) {
						pts.add(new double[] {x, z});
					}
				}
				CenasDosAvioes.miudos(this.m, this.l, r, pts, this.ctx);
				if (rasgo && this.l.tamanho() + this.l.miudos.size() > antes) {
					this.comRastro++;
				}
			}
		}

		/** O ponto (x, z) fica fora do lote de todo rasgo e de todo alto cortado no voo (os do andar no contexto), ou no corte dele? */
		boolean foraDosCortesOuNoCorte(double x, double z) {
			int bx = (int) Math.floor(x);
			int bz = (int) Math.floor(z);
			for (Corte co : this.q.cortes()) {
				boolean doAndar = co.classe() == Classe.RASGO || co.classe() == Classe.ALTO_CORTADO && co.tau() < this.q.sToque();
				if (doAndar && co.predio().contem(bx, bz)) {
					return this.noCorte(co, x, z);
				}
			}
			return true;
		}

		/**
		 * O ponto (x, z) do lote do corte 'co' fica NO CORTE? Do chão da coluna no contexto (o andar do prédio: o piso do rasgo, a laje do
		 * alto cortado) para cima, só ar do desenho até uma célula DO PRÉDIO que o corte abre (QuedaNaMetropole.Plano.em numa célula do
		 * desenho que não é o NADA de fora do prédio: a parte b a tira), a até o alto dos golpes: o que fica ali se vê pelo furo. O quintal do
		 * lote (o NADA debaixo da faixa, sem o prédio em cima) não conta: ali o corte não tira nada (⛑ 10/10/2026, a sonda: dois terços do
		 * rastro que não se via pelo furo estavam no quintal). Sem a parte b juntada, o desenho é o de antes (sem o corte); com ela, a célula
		 * aberta fica o AR de dentro do prédio: a conta é a mesma.
		 */
		boolean noCorte(Corte co, double x, double z) {
			int bx = (int) Math.floor(x);
			int bz = (int) Math.floor(z);
			int[] c = this.chao.em(this.ctx).coluna(bx, bz);
			if (c == null) {
				return false;
			}
			Predio p = co.predio();
			Volume v = this.chao.volume(p);
			for (int y = c[1] + 1; y <= co.caixa()[4]; y++) {
				Peca pc = v.em(bx - p.x0(), y - p.piso(), bz - p.z0());
				if (this.q.em(co, bx, y, bz) != FaixaDoAviao.Parte.FORA) {
					if (pc != Peca.NADA) {
						return true;
					}
				} else if (pc.solida()) {
					return false;
				}
			}
			return false;
		}

		/**
		 * As PEÇAS E OS MIÚDOS do chão (o plano, 4.7), na escala u: os painéis de 0 a 0,7, o trem de 0,4 a 1,05, as poltronas e os contêineres
		 * de 0,6 a 1, o resto de 0 a 1; de lado, o σ = 3 + 0,08·d cortado na meia largura da faixa ali; a peça dentro do fogo, queimada.
		 */
		void pecasEMiudos() {
			int[] fp = PECAS[this.familia];
			int[] fm = MIUDOS[this.familia];
			SplittableRandom qp = new SplittableRandom(this.qq.nextLong());
			int np = CenasDosAvioes.semPecas(this.fi) ? 0 : fp[0] + qp.nextInt(fp[1] - fp[0] + 1);
			for (int k = 0; k < np; k++) {
				CenasDosAvioes.Pedido pe = CenasDosAvioes.pedido(this.fi, qp, false, this.largo);
				double[] faixa = switch (pe.tipo()) {
					case PECA_PAINEL -> PAINEIS;
					case PECA_RODA, PECA_PERNA, PECA_PERNA_LARGA -> TREM;
					case PECA_POLTRONAS, PECA_CONTEINER -> POLTRONAS;
					default -> new double[] {0, 1};
				};
				double u = faixa[0] + (faixa[1] - faixa[0]) * qp.nextDouble();
				long s = qp.nextLong();
				float rr = (float) (qp.nextDouble() * 360);
				for (int tent = 0; tent < 4; tent++) {
					double[] w = this.linha.ponto(u, this.ladoDoCampo(u, qp));
					Ficha fx = this.ficha(w[0], w[1]);
					int cor = fx.fogo && (pe.tipo() == TipoDeCarro.PECA_PAINEL || pe.tipo() == TipoDeCarro.PECA_PORTA) ? PinturasDeAviao.queimada(pe.cor()) : pe.cor();
					if (this.peca(pe.tipo(), w[0], w[1], rr, pe.rolagem(), pe.rodas(), pe.extras(), cor, CenasDosAvioes.ferrugemDaPeca(fx, fx.fogo), s)) {
						break;
					}
				}
			}
			SplittableRandom qm = new SplittableRandom(this.qq.nextLong());
			int nm = fm[0] + qm.nextInt(fm[1] - fm[0] + 1);
			List<double[]> pts = new ArrayList<>();
			for (int k = 0; k < nm; k++) {
				double u = qm.nextDouble() * TREM[1];
				pts.add(this.linha.ponto(u, this.ladoDoCampo(u, qm)));
			}
			CenasDosAvioes.miudos(this.m, this.l, qm, pts, this.ctx);
		}

		/** O lado de uma peça do campo em u: o σ = 3 + 0,08·d (d, de T) cortado na meia largura da faixa ali (a asa que sobrou). */
		double ladoDoCampo(double u, SplittableRandom r) {
			double d = Math.max(0, u) * this.linha.comp;
			double sigma = 3 + 0.08 * d;
			double l = CenasDosAvioes.gauss(r) * sigma;
			FaixaDoAviao.Estado e = this.q.estado(this.q.sToque() + Math.min(1, Math.max(0, u)) * this.linha.comp);
			double meia = Math.max(this.q.medidas().raio() + 2, l < 0 ? e.meiaEsquerda() : e.meiaDireita());
			return Math.max(-meia, Math.min(meia, l));
		}

		// ------------------------------------------------------------------------------------------ o mergulho
		/**
		 * O MERGULHO (o plano, 3.9): o nariz cravado na cratera (CenasDasQuedas.cravado: o buraco é a metade da frente da cratera, a
		 * inclinação a da descida) ou, quando a cauda do plano é a de pé, "o que caiu do céu" (CenasDasQuedas.caiuDoCeu: a cauda de pé à
		 * frente da cratera, ou, sem lugar ali, em D, o destroço principal planejado, ou na meia cratera: PRINCIPAIS_DA_CAUDA; um pedaço
		 * sozinho na cratera), com os pontos de impacto das Ruínas; o resto e as peças no campo à frente. Depois, as peças do ar (as asas que
		 * quebraram na descida), noutro lote.
		 */
		boolean mergulho(boolean cravado) {
			this.ctx = this.andares();
			double[] d = this.q.planejado();
			double[] r = this.q.rumoDoVoo();
			double cr = this.q.cratera();
			this.pedidas = this.fi.partes.size();
			Ficha fx = this.ficha(d[0], d[1]);
			int antes = this.m.secoes.size();
			boolean posto = false;
			if (cravado) {
				this.jeito = "cravado";
				double[] fogo = this.q.fogo().tem() ? new double[] {this.q.fogo().x(), this.q.fogo().z()} : d.clone();
				posto = this.cravadoNosBuracos(fx, fogo, RESTO_DO_CRAVADO);
			} else {
				this.jeito = "cauda_de_pe";
				int lugares = this.liga(Regra.MERGULHO_NA_CIDADE) ? PRINCIPAIS_DA_CAUDA.length : 1;
				for (int k = 0; k < lugares && !posto; k++) {
					double a = cr * PRINCIPAIS_DA_CAUDA[k][0] + PRINCIPAIS_DA_CAUDA[k][1];
					posto = CenasDasQuedas.caiuDoCeu(this.m, fx, this.lugarDoMergulho(false, new double[] {d[0] + r[0] * a, d[1] + r[1] * a}, RESTO_DO_CRAVADO),
							this.ctx);
				}
				if (posto) {
					this.caudaPosta = PoseDaCauda.DE_PE;
				}
			}
			if (!posto) {
				return false;
			}
			this.postasDaMesa(antes, cravado ? PoseDaCauda.DEITADA : PoseDaCauda.DE_PE);
			this.pecasDoAr();
			return true;
		}

		/** O PAPEL NA CENA de uma seção pelo papel dela (o das Postas do rasante: o nariz, o tonel da asa, a fuselagem, a cauda, a asa, o motor). */
		static String naCena(Papel p) {
			return switch (p) {
				case NARIZ -> "nariz";
				case TONEL_ASA -> "tonel_da_asa";
				case TONEL -> "fuselagem";
				case CAUDA, DERIVA, PROFUNDOR -> "cauda";
				case ASA_INT, ASA_EXT -> "asa";
				case MOTOR -> "motor";
			};
		}

		/**
		 * AS POSTAS DA CENA DO ERMO (11/10/2026, a primeira rodada no jogo: o mergulho e a saída põem o avião pelas cenas do ermo, o
		 * CenasDasQuedas e o CenasDosAvioes, que não anotavam onde ficou cada seção, e a câmera da cauda dizia "a cena pôs null" no mergulho
		 * com a cauda no campo): as seções que entraram na mesa desde 'antes', cada uma pelo papel dela (o da ficha, pela ordem da seção), no
		 * chão, sem o u (Regra.POSTAS_DO_MERGULHO). A cauda que ficou, se alguma seção dela foi posta: 'pose' (DE_PE no caiu do céu; DEITADA no
		 * nariz cravado e no destroçado, que não dizem a pose).
		 */
		void postasDaMesa(int antes, PoseDaCauda pose) {
			if (!this.liga(Regra.POSTAS_DO_MERGULHO)) {
				return;
			}
			Map<Integer, Montagem.Parte> porOrdem = new HashMap<>();
			for (Montagem.Parte p : this.fi.partes) {
				porOrdem.putIfAbsent(p.ordem(), p);
			}
			boolean cauda = false;
			for (int k = antes; k < this.m.secoes.size(); k++) {
				Avioes.Secao s = this.m.secoes.get(k);
				Montagem.Parte p = porOrdem.get(s.ordem());
				if (p == null) {
					continue;
				}
				String papel = naCena(p.secao().papel());
				this.onde.add(new Posta(p.secao().papel(), papel, -1, Double.NaN, "chao", 0, p.secao().lado(), s.carro().x(), s.carro().z()));
				cauda |= papel.equals("cauda");
			}
			if (cauda && this.caudaPosta == null) {
				this.caudaPosta = pose;
			}
		}

		/**
		 * O LUGAR do mergulho para as cenas do ermo (CenasDasQuedas.Lugar): a direção do voo, a inclinação da descida, o toque em D, o campo à
		 * frente, o destroço 'principal', o raio do fogo, os pontos de impacto (no cravado, o buraco do nariz primeiro: a parede da frente da
		 * cratera, o meio da metade da frente, com a fundura dela), a superfície da base e a fração do resto que o nariz cravado pede.
		 */
		CenasDasQuedas.Lugar lugarDoMergulho(boolean cravado, double[] principal, double resto) {
			return this.lugarDoMergulho(cravado, principal, resto, BURACOS_DO_NARIZ[0]);
		}

		/**
		 * O NARIZ CRAVADO nos BURACOS da cratera (BURACOS_DO_NARIZ: o do ermo, a 0,45 do raio à frente de D, e, sem lugar ali, os de perto;
		 * a integração, 10/10/2026): o primeiro que cabe. Devolve se pôs.
		 */
		boolean cravadoNosBuracos(Ficha fx, double[] fogo, double resto) {
			for (double[] b : BURACOS_DO_NARIZ) {
				if (CenasDasQuedas.cravado(this.m, fx, this.lugarDoMergulho(true, fogo, resto, b), this.ctx)) {
					return true;
				}
				if (!this.liga(Regra.BURACOS_DO_NARIZ)) {
					return false;
				}
			}
			return false;
		}

		/** O lugar do mergulho com o buraco do nariz em 'buraco' ({a fração do raio da cratera à frente de D, de través em blocos}). */
		CenasDasQuedas.Lugar lugarDoMergulho(boolean cravado, double[] principal, double resto, double[] buraco) {
			double[] d = this.q.planejado();
			double[] r = this.q.rumoDoVoo();
			double cr = this.q.cratera();
			double campo = Math.max(20, this.q.campoDoMergulho());
			double raioDoFogo = this.q.fogo().tem() ? this.q.fogo().raio() : 0;
			List<QuedasDoMundo.Ponto> pontos = new ArrayList<>();
			double bx = d[0] + r[0] * cr * buraco[0] - r[1] * buraco[1];
			double bz = d[1] + r[1] * cr * buraco[0] + r[0] * buraco[1];
			pontos.add(new QuedasDoMundo.Ponto(bx, bz, QuedasDoMundo.Impacto.BURACO, cr * 0.5, cr * 0.3, 3));
			pontos.addAll(this.q.pontos());
			QuedaNaMetropole.Plano qp = this.q;
			return new CenasDasQuedas.Lugar() {
				@Override
				public double[] direcao() {
					return r.clone();
				}

				@Override
				public double inclinacao() {
					return Math.toDegrees(qp.descida());
				}

				@Override
				public double[] toque() {
					return d.clone();
				}

				@Override
				public double comprimento() {
					return campo;
				}

				@Override
				public double[] principal() {
					return principal.clone();
				}

				@Override
				public double raioDoFogo() {
					return raioDoFogo;
				}

				@Override
				public List<QuedasDoMundo.Ponto> pontos() {
					return cravado ? pontos : qp.pontos();
				}

				@Override
				public double superficie(int x, int z) {
					return qp.base(x, z) + 1;
				}

				@Override
				public double resto() {
					return resto;
				}
			};
		}

		/**
		 * O NARIZ CRAVADO SEM O RESTO (a saída do mergulho, antes de só as peças; a Regra.MERGULHO_NA_CIDADE): o nariz na cratera com o que
		 * coube do resto no campo à frente, sem a fração que o cravado pede. ⛑ 10/10/2026, a segunda revisão: o nariz cravava em 11 de 13
		 * quedas, e em 9 delas a cena saía por "nariz_sem_o_resto" (de 0 a 5 seções do resto no campo, cujos lotes arrasados ainda são
		 * telhado sem a parte b); a saída era só as peças, sem nenhuma seção do avião.
		 */
		boolean cravadoSemOResto() {
			this.ctx = this.andares();
			double[] d = this.q.planejado();
			double[] fogo = this.q.fogo().tem() ? new double[] {this.q.fogo().x(), this.q.fogo().z()} : d.clone();
			this.pedidas = this.fi.partes.size();
			int antes = this.m.secoes.size();
			if (!this.cravadoNosBuracos(this.ficha(d[0], d[1]), fogo, 0)) {
				return false;
			}
			this.postasDaMesa(antes, PoseDaCauda.DEITADA);
			this.jeito = CRAVADO_SEM_O_RESTO;
			this.pecasDoAr();
			return true;
		}

		/** As PEÇAS DO AR do mergulho (as asas de fora que quebraram nos prédios da descida): noutro lote, depois do avião. */
		void pecasDoAr() {
			double[] d = this.q.planejado();
			double[] r = this.q.rumoDoVoo();
			this.centro = d.clone();
			this.l = new Lote(CenasDosAvioes.chao(this.m, this.ctx));
			this.linha = null;
			List<Montagem.Parte> asas = new ArrayList<>();
			for (Montagem.Parte p : this.fi.partes) {
				if (p.secao().papel() == Papel.ASA_INT || p.secao().papel() == Papel.ASA_EXT) {
					asas.add(p);
				}
			}
			Map<Montagem.Parte, Destroco> doAr = new IdentityHashMap<>();
			this.asasPresas(asas, doAr);
			// só as asas de fora que saíram no voo (as da cena já levaram as dela): a de fora não está no cravado nem no caiu do céu
			for (Map.Entry<Montagem.Parte, Destroco> e : ordenadas(doAr).values()) {
				if (e.getValue().papel() == QuedaNaMetropole.Papel.ASA_DE_FORA) {
					this.doAr(e.getKey(), e.getValue(), 5);
				}
			}
			if (this.l.tamanho() > 0) {
				Avioes.Aviao a = CenasDosAvioes.resumo(this.m, this.fi, "pecas_do_ar", new double[] {d[0], 0, d[1]}, Trens.rumo(r[0], r[1]), null, null,
						Double.NaN, null, false);
				Avioes.por(this.m, this.l, a, this.ctx);
			}
		}

		/** As entradas do mapa em ordem da seção (a ordem do mapa de identidade não decide nada). */
		static Map<Integer, Map.Entry<Montagem.Parte, Destroco>> ordenadas(Map<Montagem.Parte, Destroco> m) {
			Map<Integer, Map.Entry<Montagem.Parte, Destroco>> o = new TreeMap<>();
			for (Map.Entry<Montagem.Parte, Destroco> e : m.entrySet()) {
				o.put(e.getKey().ordem(), e);
			}
			return o;
		}

		// ------------------------------------------------------------------------------------------ a saída
		/**
		 * A SAÍDA (nenhum pedaço da fuselagem coube): o destroçado de T a S na ordem da cidade (o tDoPagel como parâmetro: ordem), até
		 * VEZES_DA_SAIDA vezes; no mergulho do nariz cravado, o nariz na cratera sem a fração do resto (cravadoSemOResto); senão, só as peças
		 * e os miúdos ao longo da linha.
		 */
		boolean saida() {
			Contexto c = this.andares();
			boolean mergulho = this.q.jeito() == QuedaNaMetropole.Jeito.MERGULHO;
			double[] t = this.q.toque();
			double[] r = mergulho ? this.q.rumoDoVoo() : this.q.rumoDoDeslize();
			double comp = Math.max(30, (this.q.sParada() - this.q.sToque()) * 1.15);
			double[] fogo = this.q.fogo().tem() ? new double[] {this.q.fogo().x(), this.q.fogo().z()} : null;
			int antes = this.m.secoes.size();
			for (int v = 0; v < VEZES_DA_SAIDA; v++) {
				// no mergulho, o "atingido" (o campo em volta da cratera, como o da fileira de crateras da pista); nos rasantes, de T a S
				if (mergulho ? CenasDosAvioes.destrocado(this.m, this.fi, t[0], t[2], 0, 0, this.q.cratera(), fogo, c, "destrocado_da_metropole", this.ordem)
						: CenasDosAvioes.destrocado(this.m, this.fi, t[0], t[2], r[0], r[1], comp, fogo, c, "destrocado_da_metropole", this.ordem)) {
					this.jeito = "destrocado_da_metropole";
					this.postasDaMesa(antes, PoseDaCauda.DEITADA);
					return true;
				}
			}
			// o mergulho do nariz cravado: o nariz na cratera com o que coube do resto, antes de só as peças (Regra.MERGULHO_NA_CIDADE)
			if (mergulho && this.q.cauda().pose() != PoseDaCauda.DE_PE && this.liga(Regra.MERGULHO_NA_CIDADE) && this.cravadoSemOResto()) {
				return true;
			}
			QuedaNaMetropole.Plano qp = this.q;
			double[] pr = fogo != null ? fogo : new double[] {this.q.parada()[0], this.q.parada()[2]};
			CenasDasQuedas.Lugar lugar = new CenasDasQuedas.Lugar() {
				@Override
				public double[] direcao() {
					return r.clone();
				}

				@Override
				public double inclinacao() {
					return Math.toDegrees(qp.descida());
				}

				@Override
				public double[] toque() {
					return new double[] {t[0], t[2]};
				}

				@Override
				public double comprimento() {
					return comp;
				}

				@Override
				public double[] principal() {
					return pr.clone();
				}

				@Override
				public double raioDoFogo() {
					return qp.fogo().tem() ? qp.fogo().raio() : 0;
				}

				@Override
				public List<QuedasDoMundo.Ponto> pontos() {
					return qp.pontos();
				}

				@Override
				public double superficie(int x, int z) {
					return qp.base(x, z) + 1;
				}
			};
			if (CenasDasQuedas.soAsPecas(this.m, this.fi, lugar, c)) {
				this.jeito = Quedas.SO_AS_PECAS;
				return true;
			}
			return false;
		}
	}

	/** Os apoios da cauda presa no desenho: a coluna conta como apoio com o ponto mais baixo do desenho a até isto da laje (blocos). */
	static final double APOIO_NA_LAJE = 0.05;

	/**
	 * OS 3 APOIOS NO DESENHO (o plano, 5.5, teste 6: "a presa num prédio com os 3 apoios a até 0,05 da laje"): das colunas em que o ponto
	 * mais baixo do desenho dos carros 'cs' fica a até APOIO_NA_LAJE do chão debaixo dele (e não entra nele mais que 0,03), a casca tem
	 * área (3 ou mais colunas, não alinhadas) e segura o centro de massa do grupo (o meio dos cubos desenhados de cada seção, pesado pela
	 * massa da ficha). Devolve o maior vão delas, ou NaN se não seguram.
	 */
	static double apoiosNaLaje(List<Carro> cs, ChaoDosAvioes chao) {
		double[] d = CenasDosAvioes.desenho(cs, true);
		Map<Long, double[]> menor = new TreeMap<>();
		for (int i = 0; i < d.length; i += 3) {
			long k = ChaoDaMetropole.chave((int) Math.floor(d[i]), (int) Math.floor(d[i + 2]));
			double[] p = {d[i], d[i + 2], d[i + 1]};
			menor.merge(k, p, (a, b) -> a[2] <= b[2] ? a : b);
		}
		List<double[]> apoios = new ArrayList<>();
		double maior = 0;
		for (double[] p : menor.values()) {
			double vao = p[2] - chao.altura(p[0], p[1]);
			if (vao <= APOIO_NA_LAJE && vao >= -0.03) {
				apoios.add(new double[] {p[0], p[1]});
				maior = Math.max(maior, Math.abs(vao));
			}
		}
		List<double[]> casca = CenasDosAvioes.casca(apoios);
		if (casca.size() < 3 || Math.abs(CenasDosAvioes.area(casca)) < 0.5) {
			return Double.NaN;
		}
		double gx = 0;
		double gz = 0;
		double massa = 0;
		for (Carro c : cs) {
			double[] g = CenasDosAvioes.centroDeMassa(c);
			double[] w = Postura.matriz(c).noMundo(g[0], g[1], g[2]);
			gx += (c.x() + w[0]) * c.tipo().massa;
			gz += (c.z() + w[2]) * c.tipo().massa;
			massa += c.tipo().massa;
		}
		return CenasDosAvioes.maisPerto(casca, gx / massa, gz / massa) == null ? maior : Double.NaN;
	}

	// ================================================================================================== os carros jogados

	/**
	 * Os jogados de uma queda: os carros que a queda tirou da Frota, quantos deles o avião varreu (os que podem voltar: varrido) e quantos
	 * dos jogados ficaram queimados.
	 */
	record Jogados(List<Carro> tirados, int varridos, int queimados) {
	}

	/**
	 * Os CARROS TIRADOS (os da Frota das ruas da cidade com a pegada nas zonas que engolem: o núcleo, o monte, o voo baixo, a asa baixa) e
	 * os JOGADOS: dos que o avião VARREU (varrido: o núcleo, o voo baixo, a asa baixa; o que está só num monte some debaixo do entulho), o
	 * sorteio de VOLTAM, 60% (o sal 0xCA77_0019 pela semente de cada um; voltam os que acham lugar): perto do nariz (a até PERTO_DO_NARIZ
	 * da ponta dele, ao longo da linha), EMPURRADOS NA FRENTE DELE, encostados (de 0 a 4 da ponta do nariz posto pela cena, 'nariz'; sem o
	 * nariz no chão, de S); os outros JOGADOS DE LADO, AO LADO DE ONDE ESTAVAM (um pouco adiante, ao longo da linha: antes de T, pela reta
	 * do voo, Linha.naLinha), do lado deles, de 2 a 10 além da faixa da fuselagem ou, o de debaixo da asa (já fora dela), além de onde
	 * estava (a crítica, 11: "empurrado para fora"), girados de 30 a 150 graus; capotados, de lado ou de rodas, com os amassados pesados; o
	 * ônibus tombado; dentro do fogo, o queimado barato. Cada um tenta os LUGARES do sorteio dele (lugares: o sorteado, depois os outros da
	 * mesma faixa) e 6 passos em volta de cada; nunca no núcleo nem num monte; o que não cabe some debaixo do entulho. Postos na mesa
	 * depois do avião, num resumo "jogados". ⛑ 10/10/2026, a segunda revisão (a Regra.JOGADOS_VARRIDOS): o jogado de lado ia pelo u da
	 * linha travado em T, e o carro tirado antes de T (119 de 387, quase todos dos montes dos altos cortados no voo) voltava ao lado de T,
	 * até 172 blocos de onde estava.
	 */
	static Jogados jogados(Mesa m, QuedaNaMetropole.Plano q, ChaoDaMetropole chao, Rodovias r, PlantaDaMetropole planta, double[] nariz,
			Set<Regra> desligadas) {
		int[] e = q.extensao();
		List<Carro> tirados = new ArrayList<>();
		Map<Long, Boolean> engoleNoChunk = new HashMap<>();
		for (Trecho t : planta.ruas()) {
			double[] cx = ChaoDaMetropole.caixa(t);
			if (cx[2] < e[0] || cx[0] > e[2] || cx[3] < e[1] || cx[1] > e[3] || !pertoDoQueEngole(q, t, engoleNoChunk)) {
				continue;
			}
			for (Carro c : Frota.daEstrada(r, t)) {
				if (tirado(q, c)) {
					tirados.add(c);
				}
			}
		}
		boolean aoLado = !desligadas.contains(Regra.JOGADOS_VARRIDOS);
		int varridos = 0;
		for (Carro c : tirados) {
			varridos += !aoLado || varrido(q, c) ? 1 : 0;
		}
		if (tirados.isEmpty() || q.jeito() == QuedaNaMetropole.Jeito.MERGULHO && q.sParada() <= q.sToque()) {
			// no mergulho sem deslize, os tirados somem debaixo do entulho da cratera e do campo
			return new Jogados(tirados, varridos, 0);
		}
		Linha linha = new Linha(q);
		double fuselagem = q.medidas().raio() + 1;
		Lote l = new Lote(chao);
		int queimados = 0;
		for (Carro c : tirados) {
			SplittableRandom rj = new SplittableRandom(Povoados.mistura(c.semente() ^ SAL_JOGADOS));
			boolean volta = rj.nextDouble() < VOLTAM;
			double uPose = rj.nextDouble();
			double giro = GIRO_DO_JOGADO[0] + (GIRO_DO_JOGADO[1] - GIRO_DO_JOGADO[0]) * rj.nextDouble();
			boolean horario = rj.nextBoolean();
			double alem = ALEM_DA_FUSELAGEM[0] + (ALEM_DA_FUSELAGEM[1] - ALEM_DA_FUSELAGEM[0]) * rj.nextDouble();
			double naFrente = NA_FRENTE_DO_NARIZ[0] + (NA_FRENTE_DO_NARIZ[1] - NA_FRENTE_DO_NARIZ[0]) * rj.nextDouble();
			double adiante = rj.nextDouble() * 4;
			long sa = rj.nextLong();
			if (!volta || aoLado && !varrido(q, c)) {
				continue;
			}
			double[] ul = linha.uEm(c.x(), c.z());
			// a ponta do nariz (a da cena; sem ela, S) e o rumo dele
			double[] ponta = nariz != null ? nariz : new double[] {linha.sP[0], linha.sP[2], linha.rx, linha.rz};
			double uDaPonta = linha.uEm(ponta[0], ponta[1])[0];
			boolean perto = Math.abs(ul[0] - uDaPonta) * linha.comp <= PERTO_DO_NARIZ;
			int lado = ul[1] < 0 ? -1 : 1;
			List<double[]> lugares = new ArrayList<>();
			if (perto) {
				// empurrado na frente do nariz, encostado: a ponta mais o vão (de 0 a 4) e meio carro, no rumo do nariz; de lado, o tanto de
				// onde estava (a 30%)
				double lat = ul[1] * 0.3;
				for (double[] d : LUGARES_NA_FRENTE) {
					double f = Math.max(NA_FRENTE_DO_NARIZ[0], Math.min(NA_FRENTE_DO_NARIZ[1], naFrente + d[0])) + c.tipo().comprimento / 32.0;
					double l2 = lat + d[1];
					lugares.add(new double[] {ponta[0] + ponta[2] * f - ponta[3] * l2, ponta[1] + ponta[3] * f + ponta[2] * l2});
				}
			} else if (aoLado) {
				// jogado de lado, ao lado de onde estava, um pouco adiante (antes de T, pela reta do voo), do lado dele: de 2 a 10 além da faixa
				// da fuselagem, ou além de onde estava (o de debaixo da asa)
				double[] nl = linha.naLinha(c.x(), c.z());
				int ladoNaLinha = nl[1] < 0 ? -1 : 1;
				double meia = c.tipo().largura / 32.0;
				for (double[] d : LUGARES_DE_LADO) {
					double a2 = Math.max(ALEM_DA_FUSELAGEM[0], Math.min(ALEM_DA_FUSELAGEM[1], alem + d[0]));
					lugares.add(linha.pontoNaLinha(nl[0] + adiante + d[1], ladoNaLinha * (Math.max(fuselagem, Math.abs(nl[1]) - meia) + a2 + meia)));
				}
			} else {
				// a conta de antes (a prova da regra): de 2 a 10 além da faixa da fuselagem, pelo u da linha travado em T
				for (double[] d : LUGARES_DE_LADO) {
					double a2 = Math.max(ALEM_DA_FUSELAGEM[0], Math.min(ALEM_DA_FUSELAGEM[1], alem + d[0]));
					lugares.add(linha.ponto(ul[0] + (adiante + d[1]) / linha.comp, lado * (fuselagem + a2 + c.tipo().largura / 32.0)));
				}
			}
			double[] alvo = lugares.get(0);
			float rolagem;
			if (c.tipo() == TipoDeCarro.ONIBUS || uPose >= POSES[0] && uPose < POSES[2]) {
				rolagem = horario ? 90 : -90;
			} else if (uPose < POSES[0]) {
				rolagem = 180;
			} else {
				rolagem = 0;
			}
			float rumo = (float) (c.rumo() + (horario ? giro : -giro));
			// o jogado inteiro e o queimado (o mesmo sorteio do amassado): o lugar onde ele fica decide (dentro do fogo, o queimado)
			Carro[] jeitos = new Carro[2];
			for (int v = 0; v < 2; v++) {
				boolean queima = v == 1;
				SplittableRandom qa = new SplittableRandom(sa);
				int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.DE_FRENTE, qa, horario), rolagem, Postura.Apoio.CHAO, qa);
				int cor = queima ? PinturasDeAviao.queimada(c.cor()) : c.cor();
				int cor2 = c.cor2() < 0 ? -1 : queima ? PinturasDeAviao.queimada(c.cor2()) : c.cor2();
				Carro j = new Carro(c.tipo(), alvo[0], alvo[1], 0, rumo, 0, rolagem, Postura.Apoio.CHAO, cor, cor2, queima ? 3 : Math.max(c.ferrugem(), 2),
						queima ? 2 : Math.max(c.vidro(), 1), queima ? 1 : c.rodas(), -1, c.portaFaltando(), amassado, c.extras(), 0, c.semente());
				jeitos[v] = Amassado.coerente(j, qa);
			}
			queimados += Math.max(0, jogar(m, l, q, jeitos, lugares));
		}
		if (l.tamanho() > 0) {
			Avioes.Aviao a = new Avioes.Aviao(-1, Cena.ACIDENTE, -1, "carros", 0, 0, false, "jogados", "", 0,
					new double[] {linha.sP[0], linha.sP[1], linha.sP[2]}, linha.rumo(), null, false, null, Double.NaN, List.of(), 0, 0);
			if (!Avioes.por(m, l, a, Contexto.FORA)) {
				m.recusa("jogados_sem_por");
				return new Jogados(tirados, varridos, 0);
			}
		}
		return new Jogados(tirados, varridos, queimados);
	}

	/**
	 * A rua 't' passa perto de um chunk com alguma coluna que engole (a conta barata antes da Frota dela: ⛑ 10/10/2026, o perfil da sonda,
	 * a Frota de toda rua da extensão custava ~15% da conta)? A amostra a cada 8 blocos dela, os chunks a até a borda dela mais o ALCANCE do
	 * veículo (e a metade da amostra); nenhum carro da Frota dela fica mais longe que isso (a mesma resposta, mais barata).
	 */
	static boolean pertoDoQueEngole(QuedaNaMetropole.Plano q, Trecho t, Map<Long, Boolean> engoleNoChunk) {
		double alcance = t.via().borda + TipoDeCarro.ALCANCE + 6;
		for (int s = 0; s + 1 < t.xs().length; s++) {
			// cada pedaço da curva, de 8 em 8
			double dx = t.xs()[s + 1] - t.xs()[s];
			double dz = t.zs()[s + 1] - t.zs()[s];
			int n = Math.max(1, (int) Math.ceil(Math.hypot(dx, dz) / 8));
			for (int i = 0; i <= n; i++) {
				double px = t.xs()[s] + dx * i / n;
				double pz = t.zs()[s] + dz * i / n;
				for (int cx = Math.floorDiv((int) Math.floor(px - alcance), 16); cx <= Math.floorDiv((int) Math.floor(px + alcance), 16); cx++) {
					for (int cz = Math.floorDiv((int) Math.floor(pz - alcance), 16); cz <= Math.floorDiv((int) Math.floor(pz + alcance), 16); cz++) {
						if (engoleNoChunk.computeIfAbsent(ChaoDaMetropole.chave(cx, cz), k -> engoleNoChunk(q, k))) {
							return true;
						}
					}
				}
			}
		}
		return false;
	}

	/** O chunk da chave tem alguma coluna que engole? */
	private static boolean engoleNoChunk(QuedaNaMetropole.Plano q, long chave) {
		int x0 = (int) (chave >> 32) * 16;
		int z0 = (int) chave * 16;
		for (int x = x0; x < x0 + 16; x++) {
			for (int z = z0; z < z0 + 16; z++) {
				if (engolida(q, x, z)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O carro tirado que o AVIÃO VARREU (pode voltar jogado): a coluna do meio ou uma célula no núcleo, no voo baixo ou na asa baixa. O que
	 * está só num monte (o do alto cortado no voo, o do arrasado) não foi levado pelo avião: some debaixo do entulho.
	 */
	static boolean varrido(QuedaNaMetropole.Plano q, Carro c) {
		if (varre(q.zona(c.mestreX(), c.mestreZ()))) {
			return true;
		}
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (varre(q.zona(cel.x(), cel.z()))) {
				return true;
			}
		}
		return false;
	}

	/** A zona é das que o avião varre (o núcleo, o voo baixo, a asa baixa)? */
	static boolean varre(Zona z) {
		return z == Zona.NUCLEO || z == Zona.VOO_BAIXO || z == Zona.ASA_BAIXA;
	}

	/** O carro da Frota tem a coluna do meio ou uma célula numa zona que engole (o núcleo, o monte, o voo baixo, a asa baixa)? */
	static boolean tirado(QuedaNaMetropole.Plano q, Carro c) {
		if (engolida(q, c.mestreX(), c.mestreZ())) {
			return true;
		}
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (engolida(q, cel.x(), cel.z())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O JOGADO no chão da metrópole, perto de onde foi jogado: o desenho encostado no chão (peloDesenho), nenhuma coluna no núcleo nem
	 * num monte (nenhum carro dentro do sulco), o bloco do meio, nada encostado. Tenta o lugar e 5 em volta (de 1,5 em 1,5); em cada um, o
	 * jeito dele pelo lugar (jeitos: {o inteiro, o queimado}; o queimado só com o bloco do meio dentro do fogo). Entra no lote. Devolve 1
	 * (posto queimado), 0 (posto) ou −1 (não coube: some debaixo do entulho).
	 */
	static int jogar(Mesa m, Lote l, QuedaNaMetropole.Plano q, Carro[] jeitos, List<double[]> lugares) {
		for (double[] lugar : lugares) {
			for (double[] p : PASSOS_DO_JOGADO) {
				int v = jogar(m, l, q, jeitos, lugar[0] + p[0], lugar[1] + p[1]);
				if (v != -2) {
					return v;
				}
			}
		}
		m.recusa("jogado_sem_lugar");
		return -1;
	}

	/** Os passos em volta de cada lugar do jogado (blocos). */
	static final double[][] PASSOS_DO_JOGADO = {{0, 0}, {1.5, 0}, {-1.5, 0}, {0, 1.5}, {0, -1.5}, {2.5, 2.5}};

	/**
	 * A coluna é do SULCO para o jogado (o núcleo e o monte)? ⛑ 15/10/2026, a catástrofe: o chão da FAIXA LARGA (o leque de destroços) é
	 * núcleo, e o carro jogado não achava lugar em quase nenhuma queda (10.711 recusas no sulco, nenhum empurrado na frente do nariz); no
	 * chão plano do leque (a marca do leque, sem degrau, sem a terra revirada e sem a laje solta) o jogado fica, em cima do entulho.
	 */
	static boolean noSulco(QuedaNaMetropole.Plano q, int x, int z) {
		if (q.zona(x, z) == Zona.MONTE) {
			return true;
		}
		if (!q.nucleo(x, z)) {
			return false;
		}
		QuedaNaMetropole.Marca mk = q.marca(x, z);
		return mk == null || !mk.leque() || mk.delta() != 0 || mk.revirada() || q.lajeSolta(x, z);
	}

	/** O jogado com o meio em (x, z): 1 (posto queimado), 0 (posto) ou −2 (não coube ali). */
	private static int jogar(Mesa m, Lote l, QuedaNaMetropole.Plano q, Carro[] jeitos, double x, double z) {
		Carro inteiro = jeitos[0].comLugar(x, z, 0);
		int v = q.noFogo(inteiro.mestreX(), inteiro.mestreZ()) ? 1 : 0;
		Carro c = v == 0 ? inteiro : jeitos[1].comLugar(x, z, 0);
		if (m.chao.coluna(c.mestreX(), c.mestreZ()) == null) {
			// a coluna do meio sem o chão conhecido (o lote de pé, a laje que a conta não sabe) não cabe de todo jeito: a conta barata
			// antes do desenho
			m.recusa("jogado_sem_chao");
			return -2;
		}
		if (noSulco(q, c.mestreX(), c.mestreZ())) {
			m.recusa("jogado_no_sulco");
			return -2;
		}
		double chao = CenasDosAvioes.peloDesenho(m, CenasDosAvioes.desenho(c), c.x(), c.z(), 0, Contexto.FORA);
		if (Double.isNaN(chao)) {
			m.recusa("jogado_sem_apoio");
			return -2;
		}
		Carro posta = c.comChao(chao);
		boolean noSulco = noSulco(q, posta.mestreX(), posta.mestreZ());
		for (Pegada.Celula cel : Pegada.celulas(posta)) {
			noSulco |= noSulco(q, cel.x(), cel.z());
		}
		if (noSulco) {
			m.recusa("jogado_no_sulco");
			return -2;
		}
		if (Avioes.encostaNaCaixa(m, l, CaixaAlta.de(posta)) || !Pegada.temMeio(posta)) {
			return -2;
		}
		if (q.noFogo(posta.mestreX(), posta.mestreZ()) != (v == 1)) {
			return -2;
		}
		int ini = l.tamanho();
		l.peca(posta);
		return Avioes.cabem(m, l, ini, Contexto.FORA) && faceNoChao(l, ini, m.chao) ? v : -2;
	}

	// ================================================================================================== os montes

	/**
	 * Os MONTES DE MEIO COBRIR (como no ermo, Quedas.montes): em volta de MEIO_COBERTA das seções soltas (as que são o grupo delas sozinhas)
	 * e das peças, e do nariz meio coberto ('cobertos', o grupo dele), nas colunas vizinhas da pegada delas, a célula de cima do NÚCLEO em
	 * MONTE_NA_CELULA, livre (de nenhum objeto, de nenhum miúdo) e longe de todo outro objeto (0,05). De entulho em metade das quedas
	 * ('entulho'); o chão queimado no núcleo queimado; o do bioma no resto.
	 */
	static List<Monte> montes(QuedaNaMetropole.Plano q, Avioes.Plano pl, boolean entulho, Set<double[]> cobertos) {
		List<Monte> saida = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(Povoados.mistura(q.semente() ^ SAL_MONTES));
		Map<double[], Integer> porGrupo = new IdentityHashMap<>();
		for (Avioes.Secao s : pl.secoes()) {
			porGrupo.merge(s.centro(), 1, Integer::sum);
		}
		List<Set<Long>> celulas = new ArrayList<>();
		List<CaixaAlta> caixas = new ArrayList<>();
		List<double[]> centros = new ArrayList<>();
		for (Avioes.Secao s : pl.secoes()) {
			celulas.add(s.celulas());
			caixas.add(CaixaAlta.de(s.carro()));
			centros.add(s.centro());
		}
		for (Avioes.PecaSolta s : pl.pecas()) {
			celulas.add(s.celulas());
			caixas.add(CaixaAlta.de(s.carro()));
			centros.add(null);
		}
		Set<Long> miudos = new HashSet<>();
		for (Avioes.Miudo mi : pl.miudos()) {
			miudos.add(Montagem.chave(mi.x(), mi.y(), mi.z()));
		}
		Set<Long> postos = new HashSet<>();
		int nSecoes = pl.secoes().size();
		for (int i = 0; i < celulas.size(); i++) {
			boolean solta = i >= nSecoes || porGrupo.get(pl.secoes().get(i).centro()) == 1;
			boolean nariz = centros.get(i) != null && cobertos.contains(centros.get(i));
			double u = r.nextDouble();
			long sm = r.nextLong();
			if (!nariz && (!solta || u >= Quedas.MEIO_COBERTA)) {
				continue;
			}
			SplittableRandom rc = new SplittableRandom(sm);
			Set<Long> minhas = new HashSet<>();
			for (long k : celulas.get(i)) {
				minhas.add(Avioes.coluna(BlockPos.getX(k), BlockPos.getZ(k)));
			}
			for (long c : new TreeSet<>(minhas)) {
				int x = (int) (c >> 32);
				int z = (int) c;
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						long v = Avioes.coluna(x + dx, z + dz);
						boolean sorteio = rc.nextDouble() < Quedas.MONTE_NA_CELULA;
						if (minhas.contains(v) || !sorteio || !q.nucleo(x + dx, z + dz)) {
							continue;
						}
						int y = q.topo(x + dx, z + dz) + 1;
						long cel = Montagem.chave(x + dx, y, z + dz);
						if (pl.celulas().contains(cel) || miudos.contains(cel) || !postos.add(cel)) {
							continue;
						}
						CaixaAlta bloco = new CaixaAlta(new Trens.Caixa(x + dx + 0.5, z + dz + 0.5, 0, 1, 0.5, 0.5), y, y + 1);
						boolean encosta = false;
						for (int j = 0; j < caixas.size() && !encosta; j++) {
							encosta = j != i && bloco.cruza(caixas.get(j), 0.05);
						}
						if (encosta) {
							postos.remove(cel);
							continue;
						}
						QuedaNaMetropole.Marca mk = q.marca(x + dx, z + dz);
						saida.add(new Monte(x + dx, y, z + dz, mk != null && mk.queimado() ? 2 : entulho ? 1 : 0));
					}
				}
			}
		}
		return Collections.unmodifiableList(saida);
	}

	/** O total de cada contagem (os testes e o /dd). */
	static Map<String, Integer> somar(List<Map<String, Integer>> l) {
		Map<String, Integer> s = new TreeMap<>();
		for (Map<String, Integer> m : l) {
			m.forEach((k, v) -> s.merge(k, v, Integer::sum));
		}
		return s;
	}

	/** O mapa de identidade das seções por ordem (os testes). */
	static Map<Integer, Montagem.Parte> porOrdem(List<Montagem.Parte> partes) {
		Map<Integer, Montagem.Parte> m = new HashMap<>();
		for (Montagem.Parte p : partes) {
			m.put(p.ordem(), p);
		}
		return m;
	}
}
