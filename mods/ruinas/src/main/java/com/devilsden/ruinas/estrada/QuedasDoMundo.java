package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongArray;
import java.util.function.IntBinaryOperator;

import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Roteador;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * AS QUEDAS DE AVIÃO FORA DOS AEROPORTOS (M4A2f, 09/10/2026; o plano do M4A2, 5 e 8.3, com a crítica, 7 e 19, e o estudo da destruição,
 * 4.2: H1 e H2). O pedido do dono do M4A2: a "literal destruição deles, onde as partes ficarão espalhadas pelo ambiente"; em 08/10/2026,
 * a pergunta P3 do plano: "Sim, dentro e fora": os destroços na linha de aproximação (em ~15% dos aeroportos) e quedas raras no ermo,
 * longe de tudo. ⚑ Os números são proposta do agente; a palavra final é a foto no jogo e o dono.
 * <ul>
 * <li>H1, A APROXIMAÇÃO ({@link Onde#APROXIMACAO}): em CHANCE_APROXIMACAO dos aeroportos, o destroço principal no prolongamento do eixo
 * da pista, de 400 a 3.000 blocos da cabeceira (mais perto mais vezes) e a até ±150 do eixo (as NA_LINHA primeiras tentativas; desde
 * 09/10/2026, as seguintes abrem a faixa aos poucos, até 7.000 e, de lado, num cone de 0,15 da distância, até ±600: no morro, a linha
 * toda fica no mesmo relevo; nenhum lugar mais torto que o canto da faixa do estudo, 20,6 graus); o avião pousando
 * (indo para a pista) ou decolando (saindo dela), até 25 graus torto. TUDO da queda (o núcleo e a borda do chão) fica a LONGE_DA_PROPRIA_PLANTA além do
 * alcance da planta do aeroporto (Sitio.alcance: a cerca, as luzes de aproximação até 150 ou 300 além da cabeceira, + 2, e a MISTURA
 * de 48): a queda nunca derruba uma luz de aproximação nem mexe no chão da planta, e a planta nunca a lê (os acidentes da própria
 * planta ficam no corredor dela, a até 60 da cerca: a crítica, 7). A família é a do aeroporto (os portes do acidente da planta).</li>
 * <li>H2, O ERMO ({@link Onde#ERMO}): numa grade própria de CELULA_ERMO (8.192) com CHANCE_ERMO (41%, a decisão do dono de 09/10/2026:
 * ~1 queda achada a cada 170 km² na média; o estudo, 13%), o destroço
 * principal sorteado dentro da célula (a MARGEM_DO_ERMO da borda: duas quedas de células vizinhas nunca se encostam), em qualquer
 * rumo; longe de tudo. A família, qualquer uma, com os jatos grandes mais raros.</li>
 * </ul>
 * OS TIPOS ({@link Tipo}; os quatro do estudo): a QUEDA inteira (o campo de destroços ao longo do caminho, o destroço principal de 75
 * a 95% dele, o sulco só no começo), a BARRIGA (o pouso de barriga: o avião partido em 2 ou 3 no fim do sulco), o NARIZ (a seção do
 * nariz cravada no buraco que ela abriu, inclinada de 20 a 35 graus, o resto espalhado atrás) e a CAUDA (o que caiu do céu: a cauda de pé e de
 * 1 a 2 pedaços sozinhos, cada um na craterinha dele); o fogo pelas chances do estudo (o centro no destroço principal). Os pequenos
 * (o teco-teco e o bimotor) não têm a deriva à parte: a CAUDA deles vira NARIZ.
 * <p>
 * O CHÃO (ChaoDaQueda, o passo do Estrada.place logo depois do ChaoDoAeroporto.aplainar; o estudo, 6.1): o NÚCLEO da queda (o caminho
 * alargado de w0 no começo a w1 no fim, as pontas redondas: tudo o que o mod Carros põe fica nele) fica na SUPERFÍCIE PLANEJADA, o
 * chão cru do gerador (Greide.chaoEm) suavizado: a interpolação dos nós de uma grade de PASSO_DO_CHAO (16) medidos uma vez; o campo de
 * destroços segue o chão. Desde 09/10/2026 (a REGRA ASSENTOS, Regra; a medida do jogo desmentiu a regra do estudo), só o ASSENTO do
 * destroço principal fica plano (o tonel da asa, o avião partido, o buraco do nariz, a cauda de pé: segmentoDoAssento), com o corte e
 * o aterro até CORTE_DO_ASSENTO em cada coluna dele e até TETO_DA_VOLTA em cada coluna da volta smoothstep ao chão suavizado (pelos
 * cantos das células do gerador: CELULA_DO_GERADOR); desde as fotos do jogo de 09/10/2026, a beira dele e a largura da volta mudam com
 * o ângulo (o Contorno: nem disco nem anéis concêntricos), e desde a segunda revisão do mesmo dia, o perfil da volta também (os degraus
 * dela não paralelos: Contorno.perfil); no caminho, dois nós vizinhos diferem até DEGRAU_DO_CAMINHO. Desde a segunda
 * medida do jogo (09/10/2026), o CAMPO (o resto do núcleo e a borda) tem teto em cada coluna: o chão cru dela mais ou menos
 * TETO_DO_CAMPO (o ChaoCru, medido sob demanda: os cantos das células e, onde eles não bastam, a coluna). A regra do estudo (o núcleo
 * inteiro variando até VARIACAO_DO_CHAO) e a dos assentos sem o teto do campo ficaram só para a medida (Regra.ESTUDO e
 * Regra.ASSENTOS_SEM_TETO). O que o gerador cavou (as crateras, as ravinas) é tapado, e as árvores saem. Na BORDA (12 blocos), a volta
 * ao chão de antes (smoothstep). O corte e o aterro que sobram (o planejado contra o cru) saem no /dd aviao contar e no /dd aviao
 * quedas (corteNasCelulas: o piso e o teto do assento, da volta e do campo de cada queda).
 * Por cima, a MARCA (marca): o SULCO na terra (o fundo de 1 ou 2, a terra jogada dos lados), o BURACO do nariz (o fundo plano, de 2
 * ou 3), as CRATERINHAS da cauda, a terra revirada em volta e o CHÃO QUEIMADO do fogo (BlocosDoAeroporto.CHAO_QUEIMADO). O mod
 * Carros lê o topo de cada coluna do núcleo pela mesma conta (topo).
 * <p>
 * A ORDEM DE LEITURA (o estudo, 7): o nível 2, ao lado da planta do aeroporto, e NUNCA uma planta: lê só os povoados (as vilas, as
 * metrópoles, as ruínas, as rodovias da rede), a ferrovia (os trilhos e as reservas), os sítios dos aeroportos (Aeroportos: a
 * geometria, o alcance e o acesso), os sítios das pistas de terra (Pistas.sitio, o nível 1,5 do M4A2g: o núcleo, a mistura e as
 * trilhas candidatas; desde a integração do M4A2f e g, 09/10/2026) e os vulcões. Quem a lê: o ChaoDaQueda e o mod Carros (as cenas);
 * a pista nunca lê as quedas (ela lê os sítios dos aeroportos, que não leem nem uma nem outra). A H1 de um aeroporto lê as H1 dos
 * aeroportos de semente menor (duas nunca se encostam); a H2 lê as H1 perto (a H1 nunca lê a H2): sem ciclo.
 * <p>
 * OS SORTEIOS: os sais SAL_APROXIMACAO (pela semente do aeroporto) e SAL_ERMO (pela célula), nos canais 1600 a 1649 (a tabela CANAIS; o
 * contorno do assento no C_ASSENTO, 1618, desde 09/10/2026;
 * o QuedasDoMundoTest confere os pares e que nenhum canal é do aeroporto nem da ferrovia). Tudo o que é da queda sai antes de
 * conferir, e cada tentativa de lugar tem os dela: a sequência não muda se um lugar não serve. Guardado ("get, calcular fora,
 * putIfAbsent"); conta pura (só o chão cru, pelo Greide).
 */
public final class QuedasDoMundo {
	/** Onde caiu: na linha de aproximação ou de decolagem de um aeroporto (H1), ou no ermo (H2). */
	public enum Onde { APROXIMACAO, ERMO }

	/** O tipo da queda (o estudo da destruição, 4.2). */
	public enum Tipo { QUEDA, BARRIGA, NARIZ, CAUDA }

	/** Um ponto de impacto: o BURACO do nariz (o fundo plano) ou uma CRATERINHA (a tigela), ou SEM nada (a cauda de pé no chão liso). */
	public enum Impacto { BURACO, CRATERINHA, SEM }

	/**
	 * Um PONTO de impacto (no mundo): o centro (no buraco, a parede da frente, onde a ponta do nariz encosta), o tipo, o comprimento
	 * ou o raio, a fundura e a meia largura (o buraco).
	 */
	public record Ponto(double x, double z, Impacto impacto, double raio, double fundura, double meiaLargura) {
	}

	/**
	 * A MARCA da queda numa coluna do núcleo: o quanto o topo fica acima (+1: a terra jogada) ou abaixo (o fundo do sulco, do buraco,
	 * da craterinha) da superfície planejada, se o chão é o QUEIMADO e se o topo (ou o fundo) é a terra REVIRADA (o chão do bioma).
	 */
	public record Marca(int delta, boolean fuligem, boolean revirada) {
	}

	/**
	 * Como a queda decide se o chão do lugar serve (a trava de coerência, 09/10/2026: a medida do jogo desmentiu a conta do chão suave).
	 */
	enum Regra {
		/**
		 * O JOGO desde 09/10/2026 (proposta do agente): o caminho segue o chão (a superfície é o chão cru suavizado, sem exigir o corredor
		 * plano), e só o ASSENTO do destroço principal fica plano, com o corte e o aterro limitados; o degrau entre os nós vizinhos
		 * continua limitado. Desde a segunda medida do jogo do mesmo dia, o CAMPO (fora do assento e da volta) tem teto em cada coluna:
		 * o chão cru dela mais ou menos TETO_DO_CAMPO.
		 */
		ASSENTOS,
		/**
		 * A REGRA DOS ASSENTOS SEM O TETO DO CAMPO, a do jogo até a segunda medida de 09/10/2026 (o mundo teste_m4t): fora do assento e
		 * da volta, a superfície era a interpolação dos nós de 16, sem teto por coluna; no jogo, o campo de um teco-teco cortou 14 (a vala
		 * de paredes em degrau das fotos do teste_m4s). Só a medida (a prova do teto do campo). A conferência do lugar só muda na volta (a
		 * mistura do nível com o campo, com o teto ou sem): nos testes, os lugares são os mesmos da ASSENTOS.
		 */
		ASSENTOS_SEM_TETO,
		/**
		 * A REGRA DOS ASSENTOS COM O ASSENTO REDONDO, a do jogo até as fotos de 09/10/2026 (o mundo teste_m4u): o assento um disco (ou a
		 * cápsula do segmento) de raio fixo e a volta da mesma largura em toda volta, os degraus dela em anéis concêntricos (Contorno).
		 * Só a medida (a prova do contorno irregular); o resto é o da ASSENTOS (o teto do campo também).
		 */
		ASSENTOS_REDONDOS,
		/**
		 * A REGRA DO ESTUDO (6.1), a do jogo até 09/10/2026: os nós da grade de 16 do núcleo inteiro variam até VARIACAO_DO_CHAO, mais o
		 * DEGRAU_DO_CHAO entre vizinhos. Só a medida (a calibração do chão de mentira): no jogo, 5 de 8 quedas sorteadas ficaram sem lugar,
		 * e as achadas eram todas de teco-teco.
		 */
		ESTUDO
	}

	/**
	 * O ASSENTO do destroço principal (a regra ASSENTOS): o chão PLANO no nível 'nivel' (o y do bloco de cima) até a BEIRA dele, e a VOLTA
	 * (smoothstep) até a superfície do chão suavizado. Só debaixo do que precisa de chão plano para assentar (a seção do tonel da asa, o
	 * avião partido, o nariz cravado, a cauda de pé); o resto do campo de destroços segue o chão. A forma de antes (o 'raio' do segmento de
	 * (x0, z0) a (x1, z1): o disco, ou a cápsula; a volta de 'volta' blocos em toda volta) é a base; o CONTORNO irregular (desde as fotos do
	 * jogo de 09/10/2026: Contorno) muda o raio da beira e a largura da volta com o ângulo em volta do centro (o meio do segmento). Sem
	 * contorno (null: a Regra.ASSENTOS_REDONDOS, só a medida), a forma de antes, igual.
	 */
	public record Assento(double x0, double z0, double x1, double z1, double raio, double volta, int nivel, Contorno contorno) {
		/** A distância do ponto até o segmento do assento (a forma de antes: o plano ia até 'raio' dela). */
		public double distancia(double x, double z) {
			double vx = this.x1 - this.x0;
			double vz = this.z1 - this.z0;
			double l2 = vx * vx + vz * vz;
			double t = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((x - this.x0) * vx + (z - this.z0) * vz) / l2));
			return Math.hypot(x - this.x0 - vx * t, z - this.z0 - vz * t);
		}

		/** O centro do assento {x, z}: o meio do segmento (o destroço principal no disco). */
		public double[] centro() {
			return new double[] {(this.x0 + this.x1) / 2, (this.z0 + this.z1) / 2};
		}

		/**
		 * O quanto o ponto fica ALÉM DA BEIRA do assento (blocos; 0 ou menos: no assento): com o contorno, ao longo do raio que sai do
		 * centro (a distância ao centro menos o raio da beira naquele ângulo); sem ele, a distância ao segmento menos o 'raio' (a forma de
		 * antes).
		 */
		public double alem(double x, double z) {
			Contorno k = this.contorno;
			if (k == null) {
				return this.distancia(x, z) - this.raio;
			}
			double vx = x - (this.x0 + this.x1) / 2;
			double vz = z - (this.z0 + this.z1) / 2;
			double ao = vx * k.dx() + vz * k.dz();
			double la = vz * k.dx() - vx * k.dz();
			double rho = Math.sqrt(ao * ao + la * la);
			if (rho < 1e-9) {
				return -this.raioDaBeira(1, 0);
			}
			return rho - this.raioDaBeira(ao / rho, la / rho);
		}

		/** A LARGURA DA VOLTA no ângulo do ponto (blocos): sem o contorno, 'volta' em toda volta. */
		public double voltaEm(double x, double z) {
			Contorno k = this.contorno;
			if (k == null) {
				return this.volta;
			}
			double vx = x - (this.x0 + this.x1) / 2;
			double vz = z - (this.z0 + this.z1) / 2;
			double ao = vx * k.dx() + vz * k.dz();
			double la = vz * k.dx() - vx * k.dz();
			double rho = Math.sqrt(ao * ao + la * la);
			return rho < 1e-9 ? this.volta : this.volta * k.fatorDaVolta(ao / rho, la / rho);
		}

		/**
		 * A MISTURA da volta no ponto, de 0 (no assento, o nível) a 1 (além da volta, o campo): o smoothstep do k, o quanto o ponto fica além
		 * da beira sobre a largura da volta naquele ângulo; com o contorno, o k passa pelo PERFIL da volta antes (Contorno.perfil: o viés do
		 * ângulo e o ruído da coluna, a segunda revisão de 09/10/2026). A superfície planejada da volta é o nível mais (o campo − o nível) ×
		 * a mistura (Superficie.alvoLiso). Sobe sempre ao longo do raio que sai do centro (o QuedasDoMundoTest confere).
		 */
		public double mistura(double x, double z) {
			Contorno k = this.contorno;
			if (k == null) {
				double d = this.distancia(x, z) - this.raio;
				if (d <= 0) {
					return 0;
				}
				if (d >= this.volta) {
					return 1;
				}
				double t = d / this.volta;
				return t * t * (3 - 2 * t);
			}
			double vx = x - (this.x0 + this.x1) / 2;
			double vz = z - (this.z0 + this.z1) / 2;
			double ao = vx * k.dx() + vz * k.dz();
			double la = vz * k.dx() - vx * k.dz();
			double rho = Math.sqrt(ao * ao + la * la);
			if (rho < 1e-9) {
				return 0;
			}
			double c = ao / rho;
			double s = la / rho;
			double d = rho - this.raioDaBeira(c, s);
			if (d <= 0) {
				return 0;
			}
			double v = this.volta * k.fatorDaVolta(c, s);
			if (d >= v) {
				return 1;
			}
			double t = k.perfil(d / v, c, s, x, z);
			return t * t * (3 - 2 * t);
		}

		/**
		 * O raio da beira na direção (c, s) a partir do centro (c ao longo do rumo da queda, s de lado; c² + s² = 1): o da forma de antes
		 * (o disco de 'raio'; a cápsula do segmento, a meia distância dele ao longo do rumo) vezes o fator do contorno.
		 */
		public double raioDaBeira(double c, double s) {
			double vx = this.x1 - this.x0;
			double vz = this.z1 - this.z0;
			double meio = Math.sqrt(vx * vx + vz * vz) / 2;
			double ac = Math.abs(c);
			double as = Math.abs(s);
			double base = this.raio * ac <= meio * as ? this.raio / as : meio * ac + Math.sqrt(Math.max(0, this.raio * this.raio - meio * meio * as * as));
			return this.contorno == null ? base : base * this.contorno.fatorDoRaio(c, s);
		}

		/**
		 * As FAIXAS do assento, em ANGULOS_DO_CONTORNO direções a partir do centro: {o menor raio da beira, o maior, a volta mais estreita, a
		 * mais larga} (o /dd aviao quedas e as caixas das contas).
		 */
		public double[] faixas() {
			double[] f = {Double.MAX_VALUE, 0, Double.MAX_VALUE, 0};
			for (int i = 0; i < ANGULOS_DO_CONTORNO; i++) {
				double th = 2 * Math.PI * i / ANGULOS_DO_CONTORNO;
				double c = StrictMath.cos(th);
				double s = StrictMath.sin(th);
				double r = this.raioDaBeira(c, s);
				double v = this.contorno == null ? this.volta : this.volta * this.contorno.fatorDaVolta(c, s);
				f[0] = Math.min(f[0], r);
				f[1] = Math.max(f[1], r);
				f[2] = Math.min(f[2], v);
				f[3] = Math.max(f[3], v);
			}
			return f;
		}
	}

	/** As direções em que o contorno é medido (a norma do ruído, as faixas do assento). */
	static final int ANGULOS_DO_CONTORNO = 360;

	/**
	 * O CONTORNO DO ASSENTO (⚑ proposta do agente, 09/10/2026; as fotos do jogo no mundo teste_m4u: o assento do destroço principal era um
	 * DISCO perfeito, e a volta smoothstep em volta dele fazia os degraus em ANÉIS concêntricos, uma plataforma redonda de obra, sobretudo
	 * vista de cima: a cauda de pé do jato regional em (−22.972, 2.322) e a do jato médio em (1.620, −1.620); o dono: nada com cara de
	 * padrão). O raio da beira muda com o ângulo θ em volta do centro do assento, medido a partir do rumo da queda (dx, dz):
	 * - um ruído BAIXO e DETERMINÍSTICO do ângulo: os harmônicos de PRIMEIRO_HARMONICO (2) a HARMONICO_MAIOR (6), cada um com o peso de
	 *   meio a 1 e a fase sorteada; a soma levada de 0 a 1 pela faixa dela em ANGULOS_DO_CONTORNO direções (faixaR), elevada ao 'expoente'
	 *   (os altos viram lobos e os baixos ficam perto da forma de base); o raio de base vezes de 1 a 1 + 'irregular': a beira só cresce (as
	 *   cenas do mod Carros contam com o chão plano até o raio de base) e não toca o raio de base num arco, só num ponto ou noutro. Sem o
	 *   harmônico 1: r = R + a·cos(θ + φ) é, até a primeira ordem, o MESMO círculo com o centro em outro lugar (⛑ a revisão de 09/10/2026:
	 *   com o k = 1 e os pesos divididos por k, ele fazia ~69% da faixa do ruído, na mediana, e o assento da cauda saía um círculo
	 *   deslocado, a ~0,2 a 0,4 bloco da forma regular mais perto);
	 * - nos tipos que DESLIZAM (a QUEDA inteira, a BARRIGA e o NARIZ), alongado ao longo do caminho: 1 + atras·cos²θ para trás (por onde o
	 *   avião veio) e 1 + frente·cos²θ à frente (ALONGADO_ATRAS e ALONGADO_A_FRENTE, por tipo);
	 * - um LOBO de lado (o NARIZ e a CAUDA, LOBO_DO_ASSENTO: a terra que a seção empurrou caindo): 1 + lobo·cos³(θ − θL) do lado do lobo
	 *   (o cosseno positivo), a direção θL sorteada longe do rumo (como as fases);
	 * - a LARGURA DA VOLTA também muda com o ângulo (outros harmônicos de 2 a 6, faixaV: 'volta' vezes de 1 a 1 + 'irregularDaVolta'):
	 *   a volta nunca fica mais estreita que a de antes. ⛑ A segunda revisão de 09/10/2026 (a trava de coerência): esta linha dizia "os
	 *   degraus da volta não ficam paralelos à beira, e um anel não repete o outro", e a medida desmentiu: com o smoothstep do mesmo k = d /
	 *   largura em todo ângulo, o degrau j ficava na beira mais k_j vezes a largura, a beira empurrada para fora por uma fração quase
	 *   constante, e os 5 degraus num chão plano 5 acima ficavam aninhados e quase paralelos (o espaçamento entre vizinhos variava só de 7%
	 *   a 10% em volta: uma plataforma em degraus com o contorno de um blob);
	 * - o PERFIL DA VOLTA (a segunda revisão; perfil): o k de cada coluna passa pelo VIÉS do ângulo (outros harmônicos de 2 a 6, faixaP: o
	 *   viés de Schlick de 0,5 − 'vies' a 0,5 + 'vies': a subida perto da beira num ângulo e perto do campo noutro; a volta alarga ali na
	 *   mesma medida, maisIngreme, e o viés não deixa a subida mais íngreme que o smoothstep na largura sem ele) e pelo RUÍDO DA COLUNA
	 *   (ruidoDaVolta: o ruído de valor de PASSO_DO_RUIDO blocos pela semente 'sal' da queda, de −1 a 1, vezes 'ruido' × k(1 − k): pela
	 *   coluna, não pelo ângulo); os degraus ficam juntos num lado e espalhados noutro, e cada um com a forma dele. A mistura sobe sempre ao
	 *   longo do raio (o viés não desce, e o ruído é lento: o QuedasDoMundoTest confere), fica entre o nível e o campo (o teto de cada coluna
	 *   continua o mesmo, TETO_DA_VOLTA, conferido no lugar) e vale 0 na beira e 1 no fim da volta.
	 * As FASES ficam de 30 a 150 graus, ou de 210 a 330 (o seno delas, ao menos metade): a beira nunca fica simétrica em volta do rumo (o
	 * espelho de um disco, de uma cápsula, de uma elipse alinhada). Os harmônicos de cada direção saem da direção mesmo (cos kθ e sen kθ
	 * pela recorrência do seno e do cosseno da soma: nenhuma função transcendental na conta de cada coluna; o ruído da coluna, só somas,
	 * produtos e o embaralhar dos inteiros); as faixas e a direção do lobo, uma vez, pelo StrictMath: a mesma conta em toda máquina. Os
	 * sorteios são da queda (o canal C_ASSENTO, antes dos lugares); o rumo, do lugar. {ar, br}, {av, bv} e {ap, bp}: os harmônicos do raio,
	 * da volta e do viés, o k-ésimo (o índice k − 1; o 0, o harmônico 1, fica zero) peso·cos(fase) e peso·sen(fase); {loboC, loboS}: a
	 * direção do lobo (o cosseno e o seno de θL).
	 */
	public record Contorno(double dx, double dz, double[] ar, double[] br, double[] faixaR, double irregular, int expoente, double[] av, double[] bv,
			double[] faixaV, double irregularDaVolta, double atras, double frente, double lobo, double loboC, double loboS, double[] ap, double[] bp,
			double[] faixaP, double vies, long sal, double ruido) {
		/** O fator do raio da beira na direção (c, s) (c ao longo do rumo, s de lado): de 1 a (1 + irregular) × o alongado × o lobo. */
		public double fatorDoRaio(double c, double s) {
			double alonga = 1 + (c < 0 ? this.atras : this.frente) * c * c;
			double l = c * this.loboC + s * this.loboS;
			double comLobo = l > 0 ? 1 + this.lobo * l * l * l : 1;
			double f = naFaixa(soma(this.ar, this.br, c, s), this.faixaR);
			double fe = 1;
			for (int i = 0; i < this.expoente; i++) {
				fe *= f;
			}
			return alonga * comLobo * (1 + this.irregular * fe);
		}

		/**
		 * O fator da largura da volta na direção (c, s): de 1 a 1 + irregularDaVolta e, desde a segunda revisão de 09/10/2026, vezes o quanto
		 * o viés do perfil naquela direção deixaria a subida mais íngreme (maisIngreme: a volta alarga onde o viés junta os degraus, e a
		 * subida nunca fica mais íngreme que o smoothstep na largura sem o perfil; o ruído da coluna, à parte, mede o QuedasDoMundoTest).
		 */
		public double fatorDaVolta(double c, double s) {
			double f = 1 + this.irregularDaVolta * naFaixa(soma(this.av, this.bv, c, s), this.faixaV);
			return this.vies > 0 ? f * maisIngreme(this.viesEm(c, s)) : f;
		}

		/** O VIÉS do perfil da volta na direção (c, s): de 0,5 − vies a 0,5 + vies (0,5: o smoothstep de antes). */
		public double viesEm(double c, double s) {
			return 0.5 + this.vies * (2 * naFaixa(soma(this.ap, this.bp, c, s), this.faixaP) - 1);
		}

		/**
		 * O PERFIL DA VOLTA (a segunda revisão de 09/10/2026): o k (de 0, na beira, a 1, no fim da volta) da coluna (x, z) na direção (c, s)
		 * pelo VIÉS do ângulo (o viés de Schlick, k / ((1/b − 2)(1 − k) + 1), com b de 0,5 − vies a 0,5 + vies pelos harmônicos {ap, bp}:
		 * viesEm) e pelo RUÍDO DA COLUNA (mais ruido × o ruidoDaVolta × k(1 − k)); de 0 a 1, 0 na beira e 1 no fim. Sem o viés e sem o ruído
		 * (0 e 0), o k.
		 */
		public double perfil(double k, double c, double s, double x, double z) {
			double t = k;
			if (this.vies > 0) {
				double b = this.viesEm(c, s);
				t = t / ((1 / b - 2) * (1 - t) + 1);
			}
			if (this.ruido > 0) {
				t += this.ruido * ruidoDaVolta(this.sal, x, z) * t * (1 - t);
			}
			return Math.max(0, Math.min(1, t));
		}
	}

	/**
	 * O RUÍDO DA COLUNA na volta (a segunda revisão de 09/10/2026; Contorno.perfil): o ruído de valor nos nós de PASSO_DO_RUIDO blocos (cada
	 * nó, de −1 a 1, pelo embaralhar da semente 'sal' da queda com o nó), misturado pelo smoothstep entre os 4 nós em volta do ponto; de −1
	 * a 1, lento (a inclinação até ~4,2 / PASSO_DO_RUIDO por bloco). Só inteiros e produtos: a mesma conta em toda máquina.
	 */
	static double ruidoDaVolta(long sal, double x, double z) {
		double gx = x / PASSO_DO_RUIDO;
		double gz = z / PASSO_DO_RUIDO;
		long i = (long) Math.floor(gx);
		long j = (long) Math.floor(gz);
		double fx = gx - i;
		double fz = gz - j;
		fx = fx * fx * (3 - 2 * fx);
		fz = fz * fz * (3 - 2 * fz);
		double a = valorDoNo(sal, i, j);
		double b = valorDoNo(sal, i + 1, j);
		double c = valorDoNo(sal, i, j + 1);
		double d = valorDoNo(sal, i + 1, j + 1);
		return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
	}

	/** O valor do nó (i, j) do ruído da volta, de −1 a 1, pela semente 'sal'. */
	static double valorDoNo(long sal, long i, long j) {
		long h = Povoados.mistura(sal ^ i * 0x9E37_79B9_7F4A_7C15L ^ j * 0xC2B2_AE3D_27D4_EB4FL);
		return (h >>> 11) * 0x1.0p-53 * 2 - 1;
	}

	/** Os passos da tabela do maisIngreme (|b − 0,5| de 0 a 0,45, de 0,005 em 0,005). */
	private static final double[] INGREME = new double[91];

	static {
		for (int i = 0; i < INGREME.length; i++) {
			double b = 0.5 - 0.005 * i;
			double c = 1 / b - 2;
			double maior = 0;
			for (int j = 0; j <= 4000; j++) {
				double k = j / 4000.0;
				double den = c * (1 - k) + 1;
				double f = k / den;
				maior = Math.max(maior, 6 * f * (1 - f) * (c + 1) / (den * den));
			}
			INGREME[i] = maior / 1.5;
		}
	}

	/**
	 * O quanto o viés b deixa a subida da volta mais íngreme que o smoothstep (a maior inclinação de smoothstep(viés(k)) sobre a do
	 * smoothstep, 1,5): 1 em b = 0,5, ~1,08 em 0,4 (ou 0,6), ~1,35 em 0,3 e ~1,61 em 0,25 (o mesmo dos dois lados: o viés de 1 − b é o
	 * espelho do de b). Pela tabela INGREME (a conta uma vez, só somas e produtos), entre os passos, a reta.
	 */
	static double maisIngreme(double b) {
		double u = Math.min(0.45, Math.abs(b - 0.5)) / 0.005;
		int i = Math.min(INGREME.length - 2, (int) u);
		double f = u - i;
		return INGREME[i] + (INGREME[i + 1] - INGREME[i]) * f;
	}

	/** O valor 'v' na faixa {o menor, o maior} levado de 0 a 1 (fora dela, preso: a amostra de ANGULOS_DO_CONTORNO direções). */
	static double naFaixa(double v, double[] faixa) {
		return Math.max(0, Math.min(1, (v - faixa[0]) / (faixa[1] - faixa[0])));
	}

	/**
	 * A soma dos harmônicos na direção (c, s) = (cos θ, sen θ): Σ a_k·cos kθ − b_k·sen kθ (k de 1 em diante: o índice k − 1), pela
	 * recorrência.
	 */
	static double soma(double[] a, double[] b, double c, double s) {
		double ck = c;
		double sk = s;
		double total = 0;
		for (int k = 0; k < a.length; k++) {
			total += a[k] * ck - b[k] * sk;
			double cn = ck * c - sk * s;
			sk = sk * c + ck * s;
			ck = cn;
		}
		return total;
	}

	/**
	 * O CONTORNO de uma queda no lugar de rumo 'dir' (os sorteios 'u' da queda: 6 por harmônico, o peso, a fase e o lado da fase do raio e
	 * os da volta; os 3 do lobo, a fase, o lado dela e o tamanho; desde a segunda revisão de 09/10/2026, depois deles, 3 por harmônico do
	 * viés do perfil da volta e o da semente do ruído da coluna) e o alongado e o lobo do tipo.
	 */
	static Contorno contorno(double[] u, Tipo tipo, double[] dir) {
		int n = HARMONICO_MAIOR;
		double[] ar = new double[n];
		double[] br = new double[n];
		double[] av = new double[n];
		double[] bv = new double[n];
		double[] ap = new double[n];
		double[] bp = new double[n];
		int i = 0;
		for (int k = PRIMEIRO_HARMONICO; k <= n; k++) {
			double[] h = harmonico(1, u[i], u[i + 1], u[i + 2]);
			ar[k - 1] = h[0];
			br[k - 1] = h[1];
			h = harmonico(1, u[i + 3], u[i + 4], u[i + 5]);
			av[k - 1] = h[0];
			bv[k - 1] = h[1];
			i += 6;
		}
		double[] lobo = LOBO_DO_ASSENTO[tipo.ordinal()];
		double fase = fase(u[i], u[i + 1]);
		double tamanho = u[i + 2];
		i += 3;
		for (int k = PRIMEIRO_HARMONICO; k <= n; k++) {
			double[] h = harmonico(1, u[i], u[i + 1], u[i + 2]);
			ap[k - 1] = h[0];
			bp[k - 1] = h[1];
			i += 3;
		}
		long sal = (long) (u[i] * (1L << 53));
		return new Contorno(dir[0], dir[1], ar, br, faixa(ar, br), IRREGULAR_DO_ASSENTO, EXPOENTE_DO_ASSENTO, av, bv, faixa(av, bv), IRREGULAR_DA_VOLTA,
				ALONGADO_ATRAS[tipo.ordinal()], ALONGADO_A_FRENTE[tipo.ordinal()], lobo[0] + tamanho * (lobo[1] - lobo[0]), StrictMath.cos(fase),
				StrictMath.sin(fase), ap, bp, faixa(ap, bp), VIES_DA_VOLTA, sal, RUIDO_DA_VOLTA);
	}

	/**
	 * Um harmônico {peso·cos(fase), peso·sen(fase)}: o peso de meio a 1, dividido por 'divisor' (o contorno de agora, 1; o de antes da
	 * revisão de 09/10/2026 dividia pelo k: o QuedasDoMundoTest o refaz para a prova); a fase de 30 a 150 graus, ou de 210 a 330.
	 */
	static double[] harmonico(int divisor, double uPeso, double uFase, double uLado) {
		double peso = (0.5 + 0.5 * uPeso) / divisor;
		double fase = fase(uFase, uLado);
		return new double[] {peso * StrictMath.cos(fase), peso * StrictMath.sin(fase)};
	}

	/** Uma fase longe do rumo: de 30 a 150 graus, ou de 210 a 330 (o seno, ao menos metade). */
	static double fase(double uFase, double uLado) {
		return Math.PI / 6 + uFase * (2 * Math.PI / 3) + (uLado < 0.5 ? 0 : Math.PI);
	}

	/** A FAIXA da soma dos harmônicos {a menor, a maior} em ANGULOS_DO_CONTORNO direções (naFaixa a leva de 0 a 1). */
	static double[] faixa(double[] a, double[] b) {
		double menor = Double.MAX_VALUE;
		double maior = -Double.MAX_VALUE;
		for (int i = 0; i < ANGULOS_DO_CONTORNO; i++) {
			double th = 2 * Math.PI * i / ANGULOS_DO_CONTORNO;
			double v = soma(a, b, StrictMath.cos(th), StrictMath.sin(th));
			menor = Math.min(menor, v);
			maior = Math.max(maior, v);
		}
		return new double[] {menor, Math.max(maior, menor + 1e-9)};
	}

	/**
	 * Uma queda SORTEADA (a contagem por porte e por tipo do /dd aviao quedas e dos testes): onde, o tipo, o porte, o motivo de cada
	 * lugar recusado (os nomes de MOTIVOS, na ordem das tentativas), a queda achada, ou null (sem lugar), e (x, z): o meio do sítio do
	 * aeroporto (H1) ou da célula do ermo (H2).
	 */
	public record Sorteada(Onde onde, Tipo tipo, String porte, List<String> recusas, Queda queda, int x, int z) {
		public Sorteada {
			recusas = List.copyOf(recusas);
		}

		public boolean achada() {
			return this.queda != null;
		}
	}

	// ------------------------------------------------------------------------------------- proposta do agente
	/** H1: os aeroportos com a queda na linha de aproximação ou de decolagem (o estudo, 4.2: 15%). */
	static final double CHANCE_APROXIMACAO = 0.15;
	/**
	 * H2: a grade do ermo e a chance de cada célula. O estudo: 8.192 × 8.192 com 13%, ~1 a cada 516 km². O DONO, 09/10/2026
	 * (docs/design/01-capitulo-1-ambientacao.md, "As pistas de terra e as quedas vistas pelo dono"): "Mais comuns" (a opção: o dobro, ~1 a
	 * cada 170 km²), aplicado primeiro como o dobro da chance (26%: ~1 achada a cada ~270 km² na média, porque os ~340 km² da pergunta eram
	 * de um mundo só); à trava de coerência, o dono respondeu "~1 a cada 170 km²": vale o número, NA MÉDIA. A chance é a que dá ~170 km²
	 * por queda ACHADA: 41% (a célula tem 67,1 km²; no relevo dos testes, ~96,5% das sorteadas acham lugar: 67,1 / (0,41 × 0,965) = ~170;
	 * os 42% estimados na pergunta usavam os 94,8% dos mundos de relevo com o dobro, uma amostra pequena). A célula ficou a mesma (a chance
	 * sobe, e não a grade): a margem de 800, a distância da H1 e a da pista de terra não mudam, uma queda por célula continua (o teto seria
	 * ~1 achada a cada ~70 km², todas as células), e as sorteadas de antes continuam sorteadas, com os mesmos sorteios (o dado delas abaixo
	 * de 26%); as novas são as células com o dado de 26% a 41%. Desde a junção com o contorno irregular do assento (10/10/2026), o assento
	 * maior recusa mais lugar: ~95,4% das sorteadas acham lugar no ermo vazio dos testes, 67,1 / (0,41 × 0,954) = ~172; medido, 1 achada a
	 * cada ~173 km² no vazio e ~181 nos três mundos de relevo, na faixa do teste (de 145 a 200; com 42%, ~169 e ~178:
	 * docs/arquitetura/12-os-aeroportos.md, "Medido", a junção).
	 */
	public static final int CELULA_ERMO = 8192;
	static final double CHANCE_ERMO = 0.41;
	/** O destroço principal do ermo fica a isto da borda da célula (duas quedas de células vizinhas nunca se encostam). */
	static final int MARGEM_DO_ERMO = 800;
	/**
	 * Os lugares que cada queda tenta (cada um com os sorteios dele). ⛑ 09/10/2026, a regra ASSENTOS: eram 8; no chão de relevo, com 32,
	 * 4% das quedas do ermo e 13% das da aproximação ficavam sem lugar (o aRegraDosAssentosAchaLugarParaTodoPorte do QuedasDoMundoTest).
	 * ⛑ 09/10/2026, a revisão (o assento e a volta conferidos em cada coluna, nas células do gerador: mais duro que a grade de 8): com 32
	 * lugares e a faixa da H1 até 5.000, a barriga da aproximação achava lugar em 81% e o jato largo em 83%; com 48 lugares e a faixa
	 * até 7.000, 89% e 91% (a aproximação toda, 91%; o ermo, 97%). Os lugares que sobram custam pouco: o assento, medido primeiro (os
	 * cantos da grade de 16 e de 8 antes dos de 4), reprova cedo.
	 */
	static final int TENTATIVAS = 48;
	/** Os lugares da regra do estudo (Regra.ESTUDO: a do jogo até 09/10/2026, igual, para a medida da calibração). */
	static final int TENTATIVAS_DO_ESTUDO = 8;
	/**
	 * H1: o destroço principal de 400 a 3.000 blocos da cabeceira (o quadrado do sorteio: mais perto mais vezes), a até ±150 do eixo, nas
	 * NA_LINHA primeiras tentativas (o estudo); nas seguintes (⛑ 09/10/2026, a regra ASSENTOS: os lugares da linha ficam todos no mesmo
	 * relevo, e no morro nenhum servia), a faixa abre aos poucos, até MAIS_LONGE a mais (7.000 da cabeceira; ⛑ a revisão do mesmo dia: era
	 * 2.000 a mais, e com o assento conferido em cada coluna a barriga da aproximação ficava abaixo de 85%) e, de lado, num CONE: a lateral
	 * até max(LATERAL, CONE × a distância), no máximo LATERAL_ABERTA, na última. ⛑ 09/10/2026, a revisão: a primeira versão abria a
	 * lateral a ±600 em qualquer distância, e o destroço principal podia ficar a 400 da cabeceira e 600 de lado (56 graus do eixo, o campo
	 * correndo ao lado do aeroporto: não é "na linha de aproximação", a P3 do dono); com o cone, nenhum lugar fica mais torto que o canto
	 * da faixa do estudo (150 de lado a 400: 20,6 graus), e depois de 1.000 da cabeceira, a até 8,5 graus (o CONE de 0,15; com o de 0,2,
	 * 11,3 graus, a H1 achava o mesmo no relevo: 390 de 428). A direção continua a do eixo da pista (até DESVIO graus torta).
	 */
	static final double PERTO_DA_CABECEIRA = 400;
	static final double LONGE_DA_CABECEIRA = 3000;
	static final double LATERAL = 150;
	static final int NA_LINHA = 8;
	static final double MAIS_LONGE = 4000;
	static final double LATERAL_ABERTA = 600;
	static final double CONE = 0.15;
	/** H1: o avião pousando (indo para a pista) nesta fração; o resto, decolando. O rumo, até DESVIO graus do eixo. */
	static final double POUSANDO = 0.65;
	static final double DESVIO = 25;
	/** Os tipos, acumulados (QUEDA, BARRIGA, NARIZ; o resto, CAUDA): na aproximação e no ermo. */
	static final double[] TIPOS_DA_APROXIMACAO = {0.50, 0.75, 0.90};
	static final double[] TIPOS_DO_ERMO = {0.45, 0.65, 0.80};
	/** Os portes (o id da família no mod Carros: as Ruínas não leem o mod Carros, só dão o nome). */
	public static final String[] PORTES = {"teco_teco", "bimotor", "turboelice_regional", "jato_regional", "jato_medio", "jato_largo"};
	/**
	 * As chances acumuladas dos portes: H1, a mistura do acidente da planta do aeroporto (o regional: o teco-teco 15%, o turbo-hélice
	 * 34%, o jato regional 25% e o médio 26%; o internacional: o médio e o largo, meio a meio); H2, qualquer um, os jatos grandes mais
	 * raros (o teco-teco 25%, o bimotor 20%, o turbo-hélice 20%, o jato regional 15%, o médio 13% e o largo 7%).
	 */
	static final double[] PORTES_DO_REGIONAL = {0.15, 0.15, 0.49, 0.74, 1.0, 1.0};
	static final double[] PORTES_DO_INTERNACIONAL = {0, 0, 0, 0, 0.5, 1.0};
	static final double[] PORTES_DO_ERMO = {0.25, 0.45, 0.65, 0.80, 0.93, 1.0};
	/** A meia envergadura de cada porte, mais 2 (blocos; a da planta do aeroporto, com o bimotor) e o meio comprimento. */
	static final double[] MEIA_LARGURA = {8, 10, 16, 20, 24, 36};
	static final double[] MEIO_COMPRIMENTO = {4, 6, 14, 17, 19, 30};
	/** O caminho de cada tipo por porte ({de, até}, blocos); a QUEDA no ermo vai até MAIS_NO_ERMO a mais (o estudo: 200 a 500). */
	static final double[][] CAMINHO_DA_QUEDA = {{40, 90}, {50, 110}, {120, 260}, {150, 320}, {200, 450}, {250, 450}};
	static final double MAIS_NO_ERMO = 50;
	static final double[][] CAMINHO_DA_BARRIGA = {{30, 60}, {40, 80}, {80, 150}, {90, 170}, {100, 200}, {120, 200}};
	static final double[] CAMINHO_DO_NARIZ = {20, 50};
	static final double[] CAMINHO_DA_CAUDA = {20, 60};
	/** O fogo de cada tipo (o estudo: 60% das quedas inteiras) e o raio dele. */
	static final double[] FOGO = {0.60, 0.35, 0.50, 0.25};
	/**
	 * O NARIZ: a inclinação da seção cravada (graus), o comprimento do buraco ao longo do caminho por porte (a seção do nariz inteira cabe
	 * nele: do teco-teco, ~4,5 na horizontal; do jato médio, ~7; do largo, ~10) mais até MAIS_NO_BURACO, a fundura (o fundo plano: 2, ou 3
	 * no nariz mais inclinado que ENGOLE_MAIS) e a meia largura do buraco por porte (a seção com folga: a cabine do teco-teco com a hélice e
	 * as rodas tem ~5 de largura). O fundo é PLANO e o buraco cobre a seção toda (⛑ 09/10/2026, medido nas cenas do QuedasTest: com o
	 * fundo em rampa na inclinação do nariz, ou com o buraco mais curto que a seção, a barriga dela, que sobe mais devagar que o eixo, de
	 * 0,2 a 0,4 por bloco, encostava no fim da rampa ou na beira de trás, e o nariz ficava no ar): a ponta encosta no fundo junto da parede
	 * da frente, e a seção sobe para fora do buraco na inclinação dela.
	 */
	static final double[] ANGULO_DO_NARIZ = {20, 35};
	static final double[] COMPRIMENTO_DO_BURACO = {6, 6.5, 8, 9, 9.5, 12};
	static final double MAIS_NO_BURACO = 2;
	static final double[] FUNDURA_DO_BURACO = {2, 3};
	static final double ENGOLE_MAIS = 27.5;
	static final double[] MEIA_LARGURA_DO_BURACO = {3.5, 3.5, 3.5, 4, 4.5, 5};
	/** A CAUDA: as craterinhas dos pedaços sozinhos (o raio e a fundura). */
	static final double[] RAIO_DA_CRATERINHA = {2.5, 4};
	static final double[] FUNDURA_DA_CRATERINHA = {1, 2};
	/** A borda do chão (a volta ao chão de antes, smoothstep), como a do corredor do acidente da planta. */
	public static final int BORDA = 12;
	/**
	 * A grade da superfície planejada (as duas regras) e, na REGRA DO ESTUDO (Regra.ESTUDO, a do jogo até 09/10/2026), quanto os nós
	 * podem variar: os do núcleo, todos juntos (o estudo, 6.1: a grade de 16 e ≤ 8), e dois vizinhos, um deles a até um passo do núcleo
	 * (proposta do agente: segura sobretudo os nós de fora do núcleo, que a regra do estudo não olha e que entram na conta das colunas da
	 * beira dele; um paredão logo fora puxaria a beira para cima). ⛑ 09/10/2026, a revisão do M4A2f: a primeira versão usava a grade de 32
	 * com 12 e 6, mais frouxa que o estudo sem dizer (a grade de 32 não vê um morro de 16 a 32 entre dois nós: no chão de morrotes do
	 * QuedasDoMundoTest, o corte ou aterro ia a 6); voltou à regra do estudo. ⛑ 09/10/2026, a medida do jogo (o mundo teste_m4s): com a
	 * regra do estudo, 5 de 8 quedas sorteadas ficaram sem lugar e as achadas eram todas de teco-teco (o corredor de 100 a 500 blocos de
	 * um jato quase nunca varia até 8 no relevo de verdade); a regra do jogo virou a ASSENTOS (abaixo), e a do estudo ficou só para a
	 * medida (docs/arquitetura/12-os-aeroportos.md).
	 */
	static final int PASSO_DO_CHAO = 16;
	static final int VARIACAO_DO_CHAO = 8;
	static final int DEGRAU_DO_CHAO = 6;
	/**
	 * A CÉLULA DO GERADOR do 1.20.1 (blocos): o chão cru (Greide.chaoEm: o getBaseHeight do gerador) sai da densidade interpolada em
	 * células de 4 × 4 colunas (NoiseBasedChunkGenerator.iterateNoiseColumn: o NoiseChunk de uma célula e o updateForX/updateForZ pela
	 * fração da coluna nela; o noise_settings do ermo, size_horizontal 1: getCellWidth 4), com os cantos nos múltiplos de 4. A densidade de
	 * cada coluna é a mistura, de pesos positivos, das dos 4 cantos: acima do topo do canto mais alto, os quatro dão ar, e o chão da coluna
	 * NUNCA fica acima do canto mais alto; abaixo do canto mais baixo, só onde uma caverna ou um túnel abre na superfície (um buraco a
	 * tapar, como as ravinas). Os cantos das células dão o limite de CADA COLUNA; uma grade mais rala (a de 8, a de 16) dá só um piso.
	 */
	public static final int CELULA_DO_GERADOR = 4;
	/**
	 * A REGRA ASSENTOS (09/10/2026; proposta do agente): o caminho segue o chão (a superfície é o chão cru suavizado pelos nós da grade de
	 * 16, sem exigir o corredor plano), e só o ASSENTO do destroço principal fica plano:
	 * - o nível é o meio entre o mais alto e o mais baixo do chão cru nos cantos de cada célula do gerador (CELULA_DO_GERADOR) com uma
	 *   coluna no assento, e nenhum canto fica a mais de CORTE_DO_ASSENTO do nível: o corte e o aterro de CADA COLUNA do assento ficam
	 *   até CORTE_DO_ASSENTO (a regra do estudo, a grade "variar ≤ 8", agora só debaixo do destroço principal);
	 * - a VOLTA (VOLTA_DO_ASSENTO blocos além dele, smoothstep até o chão suavizado): nenhum nó dela a mais de CORTE_DO_ASSENTO +
	 *   MAIS_NA_VOLTA do nível (a volta não vira paredão), e o corte e o aterro de CADA COLUNA dela (o núcleo e a borda) até TETO_DA_VOLTA,
	 *   pelos cantos da célula dela (o maior de alvoLiso − o canto mais baixo e o canto mais alto − alvoLiso);
	 * - o CAMINHO: dois nós vizinhos, um deles a até um passo do núcleo e não os dois no assento, diferem até DEGRAU_DO_CAMINHO (8 em 16: o
	 *   campo de destroços desce ou sobe a encosta, mas não um penhasco; o degrau era o que mais segurava a aproximação no relevo: na
	 *   varredura de 905 quedas sorteadas em aeroportos sintéticos, com 32 lugares, 10% ficaram sem lugar com o degrau 8 e 8% com o 9;
	 *   noutra, de 290, com 16 lugares e a faixa sem abrir, 30% com o 6 e 19% com o 9).
	 * ⛑ 09/10/2026, a revisão: a primeira versão media o assento numa grade de 8 e a volta só nos nós de 16, e o par de um nó do assento
	 * com um de fora não entrava no degrau; o limite valia só nos pontos medidos, e o relevo entre eles entrava inteiro (no relevo dos
	 * testes, até 6 numa coluna do assento e da volta, 286 colunas do assento acima de 4). Fora do assento e da volta, a superfície é a
	 * interpolação dos nós de 16 (como na regra do estudo) com o TETO_DO_CAMPO em cada coluna (desde a segunda medida do jogo, 09/10/2026:
	 * sem ele, o relevo do gerador entre os nós entrava inteiro, e no jogo um campo cortou 14); a volta vai do nível ao campo com o teto. O
	 * /dd aviao contar e o /dd aviao quedas ... corte medem o piso e o teto de cada pedaço, o assento, a volta e o campo (corteNasCelulas).
	 * O raio do assento de cada porte (o teco-teco, o bimotor, o turbo-hélice, o jato regional, o médio e o largo): o do destroço principal
	 * da queda inteira (a seção do tonel da asa e a busca de 10 em volta dela), o do avião partido da barriga (segmentoDoAssento: a meia
	 * envergadura mais 2 e, ao longo do avião, o meio comprimento mais MAIS_NA_BARRIGA, o quanto as metades escorregam), o do buraco do
	 * nariz (a meia largura dele mais a seção que sai inclinada) e o da cauda de pé.
	 */
	static final int CORTE_DO_ASSENTO = 4;
	static final int MAIS_NA_VOLTA = 2;
	static final int TETO_DA_VOLTA = CORTE_DO_ASSENTO + MAIS_NA_VOLTA;
	/**
	 * O TETO DO CAMPO (09/10/2026, a segunda medida do jogo; proposta do agente): fora do assento e da volta (o resto do núcleo e a borda),
	 * a superfície planejada de cada coluna fica a até TETO_DO_CAMPO do chão cru dela: o chão suavizado (os nós de 16) onde ele já fica
	 * perto, e o chão cru da coluna mais ou menos TETO_DO_CAMPO onde não fica (o campo deita no chão de verdade: o lado do suavizado). A
	 * marca vai por cima (o sulco de 1 ou 2, a craterinha de 1 ou 2, a terra jogada de 1). ⛑ A medida (o mundo teste_m4t, a semente
	 * 20261003, o /dd aviao quedas 32000 ... corte): sem o teto, o campo de uma queda de teco-teco cortou 14 nos cantos das células (o
	 * teto da coluna, 15), e as outras ficaram até 6 nos cantos; nas fotos do teste_m4s, a queda de teco-teco com o corte de 14 era uma
	 * vala estreita de paredes de pedra em degrau ao lado do avião: uma obra, e não uma queda (o dono: nada com cara de padrão). Quem certifica
	 * a coluna são os cantos da célula do gerador (CELULA_DO_GERADOR): o chão cru dela fica entre o canto mais baixo e o mais alto, e se o
	 * suavizado fica a até TETO_DO_CAMPO dos dois, nada a medir; senão, a coluna é medida (o ChaoCru, sob demanda). Por que 3 e não 2: a
	 * célula certifica sem medir a coluna só se os cantos variam até 2 × TETO_DO_CAMPO; com 2, numa encosta de meio bloco por bloco quase
	 * toda célula pede as 16 colunas (no relevo dos testes, a conferência do lugar 7% mais cara e o pior chunk de ~140 medidas, ~280 ms,
	 * contra 1% e ~40 com o 3; no relevo serrilhado, ~190 contra ~130).
	 */
	static final int TETO_DO_CAMPO = 3;
	static final int DEGRAU_DO_CAMINHO = 8;
	static final double VOLTA_DO_ASSENTO = 12;
	static final double[] ASSENTO_DA_QUEDA = {12, 13, 15, 16, 17, 20};
	static final double MAIS_NA_BARRIGA = 10;
	static final double[] ASSENTO_DO_NARIZ = {10, 10, 11, 12, 13, 14};
	static final double[] ASSENTO_DA_CAUDA = {12, 12, 14, 15, 16, 19};
	/**
	 * O CONTORNO IRREGULAR DO ASSENTO (09/10/2026, as fotos do jogo; ⚑ proposta do agente: Contorno): os harmônicos do ângulo (de
	 * PRIMEIRO_HARMONICO a HARMONICO_MAIOR), a amplitude do raio da beira (o raio de base vezes de 1 a 1 + IRREGULAR_DO_ASSENTO, o ruído
	 * elevado a EXPOENTE_DO_ASSENTO), a da largura da volta (VOLTA_DO_ASSENTO vezes de 1 a 1 + IRREGULAR_DA_VOLTA), o alongado ao longo do
	 * caminho por tipo (QUEDA, BARRIGA, NARIZ, CAUDA: para trás, por onde o avião deslizou; à frente, nenhum: ele parou ali) e o lobo de
	 * lado por tipo ({o menor, o maior}). O assento e a volta nunca ficam menores que os de antes. ⛑ 09/10/2026, medido na primeira versão:
	 * com o ruído em volta do raio de antes (de 0,85 a 1,25 dele) e a volta de 7,2 a 16,8, as cenas do mod Carros cabiam pior (no
	 * QuedasTest, o destroçado sem lugar de 3 para 9 vezes, a cauda de pé sem apoio de 36 para 49) e o plano de um jato largo, no mesmo
	 * lugar, pedia 991 medidas do chão cru em vez de 538 (o destroçado tentado de novo): o assento das cenas encolhia e a volta ficava mais
	 * íngreme. ⛑ A revisão do mesmo dia: os harmônicos de 1 a 4 com o peso dividido por k e a amplitude de 0,25 deixavam a cauda e o nariz
	 * num círculo deslocado (o k = 1 só translada), a 0,2 a 0,4 bloco da forma regular mais perto; agora de 2 a 6, sem dividir, a
	 * amplitude de 0,45 com o ruído ao quadrado (os lobos, e a área de ~1,4 vez a de base em vez de ~1,6 com o ruído direto), e o lobo
	 * ou o alongado também no nariz e na cauda (o QuedasDoMundoTest, oAssentoNaoERedondoNemAVoltaFazAneis).
	 */
	static final int PRIMEIRO_HARMONICO = 2;
	static final int HARMONICO_MAIOR = 6;
	static final double IRREGULAR_DO_ASSENTO = 0.45;
	static final int EXPOENTE_DO_ASSENTO = 2;
	static final double IRREGULAR_DA_VOLTA = 0.4;
	static final double[] ALONGADO_ATRAS = {0.3, 0.2, 0.15, 0};
	static final double[] ALONGADO_A_FRENTE = {0, 0, 0, 0};
	static final double[][] LOBO_DO_ASSENTO = {{0, 0}, {0, 0}, {0.08, 0.16}, {0.12, 0.25}};
	/**
	 * O PERFIL DA VOLTA (a segunda revisão de 09/10/2026; ⚑ proposta do agente: Contorno.perfil): o viés do ângulo de 0,5 − VIES_DA_VOLTA
	 * a 0,5 + VIES_DA_VOLTA (de 0,25 a 0,75) e o ruído da coluna de ±RUIDO_DA_VOLTA × k(1 − k), nos nós de PASSO_DO_RUIDO blocos; a volta
	 * alarga onde o viés junta os degraus (Contorno.fatorDaVolta, maisIngreme: até ~1,6 vez, a volta de 12 a ~27). ⛑ A medida: com o mesmo
	 * k em todo ângulo, os degraus da volta ficavam aninhados e quase paralelos (o QuedasDoMundoTest, oAssentoNaoERedondoNemAVoltaFazAneis:
	 * o espaçamento entre degraus vizinhos variando de 7% a 10% em volta). Os três juntos seguram a subida: com o viés até 0,25 e o ruído
	 * até 0,2 nos nós de 32, a mistura sobe sempre ao longo do raio (o viés sobe ao menos 0,33 / largura por bloco, a largura até ~27; o
	 * ruído muda no máximo 4,24 / 32 por bloco, e o termo dele no k, no máximo 0,2 × 0,25 disso: ~0,5 da subida mais lenta).
	 */
	static final double VIES_DA_VOLTA = 0.25;
	static final double RUIDO_DA_VOLTA = 0.2;
	static final double PASSO_DO_RUIDO = 32;
	/**
	 * Os sorteios do contorno de uma queda (no canal C_ASSENTO): 6 por harmônico (o raio e a volta), 3 do lobo e, desde a segunda revisão
	 * de 09/10/2026, 3 por harmônico do viés do perfil da volta e 1 da semente do ruído da coluna (os índices novos depois dos de antes: o
	 * raio, a volta e o lobo de cada queda não mudam).
	 */
	static final int SORTEIOS_DO_CONTORNO = 9 * (HARMONICO_MAIOR - PRIMEIRO_HARMONICO + 1) + 4;
	/** O núcleo: a meia largura (a seção solta, a busca em volta dela e o espalhamento de lado do campo de destroços). */
	static final double NUCLEO = 24;
	/** Longe de quê (blocos; o estudo, 6.4), na aproximação (H1) e no ermo (H2): a beira do núcleo mais a BORDA até a coisa. */
	static final double RODOVIA_H1 = 64;
	static final double RODOVIA_H2 = 200;
	static final double TRILHO_H1 = 40;
	static final double TRILHO_H2 = 150;
	static final double RESERVA_H1 = 30;
	static final double RESERVA_H2 = 64;
	static final double POVOADO = 200;
	static final double RUINA = 60;
	static final double VULCAO = 640;
	static final double OUTRO_AEROPORTO = 300;
	static final double LONGE_DA_PROPRIA_PLANTA = 16;
	static final double OUTRA_QUEDA_H1 = 64;
	static final double OUTRA_QUEDA_H2 = 300;
	/**
	 * A PISTA DE TERRA (a integração do M4A2f e g, 09/10/2026; proposta do agente): da beira do chão da queda até o chão da pista (o
	 * núcleo dela mais a MISTURA, Pistas.MISTURA) e até cada trilha candidata dela (a reta da porta do pátio até a beira da rodovia),
	 * como a rodovia: 64 na aproximação e 200 no ermo ("longe de tudo": a pista tem os teco-tecos, o hangarzinho e a trilha).
	 */
	static final double PISTA_H1 = 64;
	static final double PISTA_H2 = 200;
	/** Nenhuma parte da queda (o núcleo e a borda) fica a mais disto do destroço principal (a busca das células e das regiões). */
	public static final int ALCANCE_DA_QUEDA = 700;
	/** As quedas perto de cada região de REGIAO blocos (com a folga) ficam guardadas. */
	static final int REGIAO = 256;
	static final int FOLGA_DA_REGIAO = 64;

	// ------------------------------------------------------------------------------- os sorteios
	public static final long SAL_APROXIMACAO = 0xA90D_0A10_A1L;
	public static final long SAL_ERMO = 0xE230_0D0A_10L;
	public static final long C_TEM = 1600;
	public static final long C_TIPO = 1601;
	public static final long C_PORTE = 1602;
	public static final long C_COMPRIMENTO = 1603;
	public static final long C_FOGO = 1604;
	public static final long C_TAMANHO_DO_FOGO = 1605;
	public static final long C_PRINCIPAL = 1606;
	public static final long C_PONTA = 1607;
	public static final long C_DISTANCIA = 1608;
	public static final long C_LATERAL = 1609;
	public static final long C_RUMO = 1610;
	public static final long C_POUSANDO = 1611;
	public static final long C_LUGAR_X = 1612;
	public static final long C_LUGAR_Z = 1613;
	public static final long C_SULCO = 1614;
	public static final long C_NARIZ = 1615;
	public static final long C_CRATERINHAS = 1616;
	public static final long C_SEMENTE = 1617;
	/** O contorno irregular do assento (09/10/2026: Contorno; os índices de 0 a SORTEIOS_DO_CONTORNO − 1). */
	public static final long C_ASSENTO = 1618;
	/** Os ruídos de coluna (o dado nas coordenadas, sem sal): a beira do sulco e a terra jogada, a fuligem, a terra revirada. */
	public static final long R_SULCO = 1640;
	public static final long R_FULIGEM = 1641;
	public static final long R_REVIRADA = 1642;
	/** Os pares (sal, canal) dos sorteios das quedas (o sal 0: os ruídos de coluna). Nenhum se repete (QuedasDoMundoTest). */
	public static final long[][] CANAIS = {{SAL_APROXIMACAO, C_TEM}, {SAL_APROXIMACAO, C_TIPO}, {SAL_APROXIMACAO, C_PORTE},
			{SAL_APROXIMACAO, C_COMPRIMENTO}, {SAL_APROXIMACAO, C_FOGO}, {SAL_APROXIMACAO, C_TAMANHO_DO_FOGO}, {SAL_APROXIMACAO, C_PRINCIPAL},
			{SAL_APROXIMACAO, C_PONTA}, {SAL_APROXIMACAO, C_DISTANCIA}, {SAL_APROXIMACAO, C_LATERAL}, {SAL_APROXIMACAO, C_RUMO},
			{SAL_APROXIMACAO, C_POUSANDO}, {SAL_APROXIMACAO, C_SULCO}, {SAL_APROXIMACAO, C_NARIZ}, {SAL_APROXIMACAO, C_CRATERINHAS},
			{SAL_APROXIMACAO, C_SEMENTE}, {SAL_APROXIMACAO, C_ASSENTO}, {SAL_ERMO, C_TEM}, {SAL_ERMO, C_TIPO}, {SAL_ERMO, C_PORTE},
			{SAL_ERMO, C_COMPRIMENTO}, {SAL_ERMO, C_FOGO}, {SAL_ERMO, C_TAMANHO_DO_FOGO}, {SAL_ERMO, C_PRINCIPAL}, {SAL_ERMO, C_RUMO},
			{SAL_ERMO, C_LUGAR_X}, {SAL_ERMO, C_LUGAR_Z}, {SAL_ERMO, C_SULCO}, {SAL_ERMO, C_NARIZ}, {SAL_ERMO, C_CRATERINHAS},
			{SAL_ERMO, C_SEMENTE}, {SAL_ERMO, C_ASSENTO}, {0, R_SULCO}, {0, R_FULIGEM}, {0, R_REVIRADA}};

	/**
	 * Os motivos de cada lugar recusado, somados no jogo todo (o /dd aviao contar). O "chao" é o total das recusas pelo chão; desde
	 * 09/10/2026 (a regra ASSENTOS), também o pedaço que recusou: o "chao_assento" (os cantos do assento variam mais que 2 × CORTE_DO_ASSENTO),
	 * o "chao_volta" (um nó ou uma coluna da volta longe demais), o "chao_degrau" (o degrau entre vizinhos) e, na regra do estudo, o
	 * "chao_variacao" (os nós do núcleo variando mais que VARIACAO_DO_CHAO).
	 */
	public static final String[] MOTIVOS = {"sorteadas", "achadas", "sem_lugar", "lugares", "vulcao", "povoado", "ruina", "aeroporto", "reserva",
			"rodovia", "trilho", "outra_queda", "chao", "pista", "chao_assento", "chao_volta", "chao_degrau", "chao_variacao"};
	private static final int M_SORTEADA = 0;
	private static final int M_ACHADA = 1;
	private static final int M_SEM_LUGAR = 2;
	private static final int M_LUGAR = 3;
	private static final int M_VULCAO = 4;
	private static final int M_POVOADO = 5;
	private static final int M_RUINA = 6;
	private static final int M_AEROPORTO = 7;
	private static final int M_RESERVA = 8;
	private static final int M_RODOVIA = 9;
	private static final int M_TRILHO = 10;
	private static final int M_OUTRA_QUEDA = 11;
	private static final int M_CHAO = 12;
	private static final int M_PISTA = 13;
	private static final int M_CHAO_ASSENTO = 14;
	private static final int M_CHAO_VOLTA = 15;
	private static final int M_CHAO_DEGRAU = 16;
	private static final int M_CHAO_VARIACAO = 17;
	private final AtomicLongArray contagem = new AtomicLongArray(MOTIVOS.length);

	// ================================================================================================== a forma

	/**
	 * A FORMA da queda no chão: o caminho do primeiro toque (sx, sz) na direção (dx, dz) (de tamanho 1) por 'comprimento' blocos, o
	 * NÚCLEO: os discos de raio w0 no começo e w1 no fim e tudo entre eles (o envoltório dos dois: a meia largura cresce ao longo do
	 * caminho). 'fora' é a distância (euclidiana, exata) do ponto até o núcleo: 0 ou menos dentro (a conta da "cápsula desigual").
	 */
	record Forma(double sx, double sz, double dx, double dz, double comprimento, double w0, double w1) {
		double fora(double x, double z) {
			double py = (x - this.sx) * this.dx + (z - this.sz) * this.dz;
			double px = Math.abs((z - this.sz) * this.dx - (x - this.sx) * this.dz);
			double b = (this.w0 - this.w1) / this.comprimento;
			double a = Math.sqrt(1 - b * b);
			double k = -b * px + a * py;
			if (k < 0) {
				return Math.hypot(px, py) - this.w0;
			}
			if (k > a * this.comprimento) {
				return Math.hypot(px, py - this.comprimento) - this.w1;
			}
			return a * px + b * py - this.w0;
		}

		/** A caixa {x0, z0, x1, z1} do núcleo alargado de 'mais'. */
		double[] caixa(double mais) {
			double ex = this.sx + this.dx * this.comprimento;
			double ez = this.sz + this.dz * this.comprimento;
			return new double[] {Math.min(this.sx - this.w0, ex - this.w1) - mais, Math.min(this.sz - this.w0, ez - this.w1) - mais,
					Math.max(this.sx + this.w0, ex + this.w1) + mais, Math.max(this.sz + this.w0, ez + this.w1) + mais};
		}

		/** O ponto do caminho no t (de 0 a 1). */
		double[] em(double t) {
			return new double[] {this.sx + this.dx * this.comprimento * t, this.sz + this.dz * this.comprimento * t};
		}

		/** A meia largura do núcleo no t. */
		double meia(double t) {
			return this.w0 + (this.w1 - this.w0) * Math.max(0, Math.min(1, t));
		}
	}

	// ================================================================================================== a superfície

	/**
	 * O CHÃO CRU que a superfície planejada lê para o TETO_DO_CAMPO (09/10/2026): o chão cru num canto de célula do gerador (x e z
	 * múltiplos de CELULA_DO_GERADOR) e o de uma coluna qualquer.
	 */
	interface Cru {
		int canto(int x, int z);

		int coluna(int x, int z);
	}

	/**
	 * O CHÃO CRU DE UMA QUEDA (o teto do campo, 09/10/2026): o chão cru (Greide.chaoEm, ~2 ms cada medida no jogo) medido SOB DEMANDA e
	 * guardado, os cantos das células do gerador numa grade que cobre o chão da queda (o núcleo e a borda) e as colunas que os cantos não
	 * certificam (Superficie.campo). Começa com o que a conferência do lugar já mediu (semear). Conta pura: o chão cru é o do gerador, não
	 * o do mundo (nenhum chunk precisa existir: o mod Carros pede a mesma conta antes deles), e não depende da ordem dos chunks; quem pede
	 * primeiro paga a medida, e duas threads que pedem juntas medem o mesmo número (as duas escritas são iguais). O ChaoDaQueda pede, num
	 * chunk, os cantos das células dele (25) e as colunas que eles não certificam; o plano das cenas do mod Carros, os das colunas que ele
	 * lê (~100 por queda no relevo dos testes desde a junção das quantidades do dono com o contorno irregular do assento, 10/10/2026; ~105
	 * com as quantidades sem o contorno, ~128 com a chance do estudo: o QuedasTest, oChunkQueMontaOPlanoPagaAsMedidasDele). O chão inteiro
	 * de uma queda, no relevo dos testes, ~1 medida a cada 19,3 colunas (~1.270 por queda desde a junção, 10/10/2026: o assento maior é
	 * medido na conferência do lugar e fica guardado; ~1.390 com as quantidades do dono sem o contorno, ~1.420 com o dobro e ~1.540 com a
	 * chance do estudo; ~2,5 s no jogo espalhados pelos chunks dela; o pior chunk das 409 quedas, 37 medidas, e no relevo serrilhado 139:
	 * QuedasDoMundoTest, oTetoDoCampoEOCusto).
	 */
	static final class ChaoCru implements Cru {
		private static final int NAO_MEDIDO = Integer.MIN_VALUE;
		private final Greide.Chao medidor;
		private final int ci0;
		private final int cj0;
		private final int ni;
		private final int nj;
		private final AtomicIntegerArray cantos;
		private final Map<Long, Integer> colunas = new ConcurrentHashMap<>();
		private final AtomicLong medidas = new AtomicLong();

		/** Os cantos das células com uma coluna na caixa {x0, z0, x1, z1} ficam guardados (os de fora são medidos de novo a cada pedido). */
		ChaoCru(Greide.Chao medidor, int[] caixa) {
			this.medidor = medidor;
			this.ci0 = Math.floorDiv(caixa[0], CELULA_DO_GERADOR);
			this.cj0 = Math.floorDiv(caixa[1], CELULA_DO_GERADOR);
			this.ni = Math.floorDiv(caixa[2], CELULA_DO_GERADOR) + 2 - this.ci0;
			this.nj = Math.floorDiv(caixa[3], CELULA_DO_GERADOR) + 2 - this.cj0;
			this.cantos = new AtomicIntegerArray(this.ni * this.nj);
			for (int k = 0; k < this.ni * this.nj; k++) {
				this.cantos.set(k, NAO_MEDIDO);
			}
		}

		/** Guarda o que já foi medido (a conferência do lugar): os pontos {chave(x, z): y}, os cantos e as colunas. */
		void semear(Map<Long, Integer> pontos) {
			for (Map.Entry<Long, Integer> e : pontos.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey();
				int k = this.indice(x, z);
				if (k >= 0) {
					this.cantos.set(k, e.getValue());
				} else if (Math.floorMod(x, CELULA_DO_GERADOR) != 0 || Math.floorMod(z, CELULA_DO_GERADOR) != 0) {
					this.colunas.putIfAbsent(e.getKey(), e.getValue());
				}
			}
		}

		/** O índice do canto (x, z) na grade, ou -1 (fora dela, ou não é canto). */
		private int indice(int x, int z) {
			if (Math.floorMod(x, CELULA_DO_GERADOR) != 0 || Math.floorMod(z, CELULA_DO_GERADOR) != 0) {
				return -1;
			}
			int i = Math.floorDiv(x, CELULA_DO_GERADOR) - this.ci0;
			int j = Math.floorDiv(z, CELULA_DO_GERADOR) - this.cj0;
			return i < 0 || i >= this.ni || j < 0 || j >= this.nj ? -1 : i * this.nj + j;
		}

		private int medir(int x, int z) {
			this.medidas.incrementAndGet();
			return this.medidor.em(x, z);
		}

		@Override
		public int canto(int x, int z) {
			int k = this.indice(x, z);
			if (k < 0) {
				return this.medir(x, z);
			}
			int y = this.cantos.get(k);
			if (y == NAO_MEDIDO) {
				y = this.medir(x, z);
				this.cantos.set(k, y);
			}
			return y;
		}

		@Override
		public int coluna(int x, int z) {
			if (Math.floorMod(x, CELULA_DO_GERADOR) == 0 && Math.floorMod(z, CELULA_DO_GERADOR) == 0) {
				return this.canto(x, z);
			}
			Long chave = chave(x, z);
			Integer y = this.colunas.get(chave);
			if (y == null) {
				y = this.medir(x, z);
				Integer antes = this.colunas.putIfAbsent(chave, y);
				y = antes != null ? antes : y;
			}
			return y;
		}

		/** As medidas do chão cru feitas aqui (sem as da conferência do lugar, que vieram no semear). */
		long medidas() {
			return this.medidas.get();
		}
	}

	/**
	 * A SUPERFÍCIE PLANEJADA (a conta da Queda.alvoLiso; desde 09/10/2026 também a da conferência da volta, antes da queda existir): os nós
	 * do chão cru numa grade de PASSO_DO_CHAO, com a origem (gx0, gz0) e ni × nj nós (Integer.MIN_VALUE: não medido), o assento (null na
	 * regra do estudo) e o chão cru do teto do campo (null na regra do estudo e na dos assentos sem o teto).
	 */
	static final class Superficie {
		private final int gx0;
		private final int gz0;
		private final int gnx;
		private final int gnz;
		private final int[] nos;
		private final Assento assento;
		private final Cru cru;

		/** 'grade' é {i0, j0, ni, nj}; 'nos' fica sendo o da superfície (os nós medidos depois entram nela). */
		Superficie(int[] grade, int[] nos, Assento assento, Cru cru) {
			this.gx0 = grade[0];
			this.gz0 = grade[1];
			this.gnx = grade[2];
			this.gnz = grade[3];
			this.nos = nos;
			this.assento = assento;
			this.cru = cru;
		}

		/**
		 * A superfície planejada na coluna, arredondada (o y do bloco de cima): o campo (o chão suavizado com o teto) e, no assento, o
		 * nível (na volta, a mistura do nível com o campo: Assento.mistura, o smoothstep na largura da volta naquele ângulo e, desde a
		 * segunda revisão de 09/10/2026, com o perfil da volta: Contorno).
		 */
		int alvoLiso(int x, int z) {
			double px = x + 0.5;
			double pz = z + 0.5;
			Assento a = this.assento;
			if (a == null) {
				return (int) Math.round(this.suavizado(px, pz));
			}
			double m = a.mistura(px, pz);
			if (m <= 0) {
				return a.nivel();
			}
			double c = this.campo(x, z);
			return m >= 1 ? (int) Math.round(c) : (int) Math.round(a.nivel() + (c - a.nivel()) * m);
		}

		/**
		 * O CAMPO na coluna (o TETO_DO_CAMPO, 09/10/2026): o chão suavizado, se o arredondado dele fica a até TETO_DO_CAMPO do chão cru
		 * da coluna; senão, o chão cru da coluna mais (ou menos, o lado do suavizado) TETO_DO_CAMPO. O chão cru da coluna fica entre o canto
		 * mais baixo e o mais alto da célula do gerador dela (CELULA_DO_GERADOR): se o arredondado fica a até TETO_DO_CAMPO dos dois, ele
		 * serve sem medir a coluna (no relevo dos testes, quase sempre); senão, a coluna é medida (o chão cru da queda guarda). Abaixo do
		 * canto mais baixo, só a boca de uma caverna que abre na superfície: um buraco a tapar, como as ravinas (o teto conta do canto mais
		 * baixo; o campo não desce para dentro da caverna). Sem o chão cru (a regra do estudo, a dos assentos sem o teto), o suavizado.
		 */
		double campo(int x, int z) {
			double s = this.suavizado(x + 0.5, z + 0.5);
			Cru c = this.cru;
			if (c == null) {
				return s;
			}
			int r = (int) Math.round(s);
			int n = CELULA_DO_GERADOR;
			int x0 = Math.floorDiv(x, n) * n;
			int z0 = Math.floorDiv(z, n) * n;
			int y00 = c.canto(x0, z0);
			int y10 = c.canto(x0 + n, z0);
			int y01 = c.canto(x0, z0 + n);
			int y11 = c.canto(x0 + n, z0 + n);
			int baixo = Math.min(Math.min(y00, y10), Math.min(y01, y11));
			int alto = Math.max(Math.max(y00, y10), Math.max(y01, y11));
			if (r >= alto - TETO_DO_CAMPO && r <= baixo + TETO_DO_CAMPO) {
				return s;
			}
			int y = Math.max(c.coluna(x, z), baixo);
			if (Math.abs(r - y) <= TETO_DO_CAMPO) {
				return s;
			}
			return r > y ? y + TETO_DO_CAMPO : y - TETO_DO_CAMPO;
		}

		/** O chão cru suavizado no ponto: a interpolação bilinear dos nós da grade em volta. */
		double suavizado(double px, double pz) {
			double gx = px / PASSO_DO_CHAO - this.gx0;
			double gz = pz / PASSO_DO_CHAO - this.gz0;
			int i = (int) Math.floor(gx);
			int j = (int) Math.floor(gz);
			double fx = gx - i;
			double fz = gz - j;
			double a = this.no(i, j);
			double b = this.no(i + 1, j);
			double c = this.no(i, j + 1);
			double d = this.no(i + 1, j + 1);
			return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
		}

		/** O nó medido (i, j) da grade (relativo à origem dela); fora da grade ou sem medida, o mais perto que foi medido. */
		private int no(int i, int j) {
			int ii = Math.max(0, Math.min(this.gnx - 1, i));
			int jj = Math.max(0, Math.min(this.gnz - 1, j));
			int v = this.nos[ii * this.gnz + jj];
			if (v != Integer.MIN_VALUE) {
				return v;
			}
			for (int r = 1; r < Math.max(this.gnx, this.gnz); r++) {
				for (int di = -r; di <= r; di++) {
					for (int dj = -r; dj <= r; dj++) {
						int a = ii + di;
						int b = jj + dj;
						if (a >= 0 && a < this.gnx && b >= 0 && b < this.gnz && this.nos[a * this.gnz + b] != Integer.MIN_VALUE) {
							return this.nos[a * this.gnz + b];
						}
					}
				}
			}
			return 64;
		}

		/** Os índices (relativos à origem, presos à grade) dos 4 nós que entram no suavizado da coluna (x, z): {i, i + 1, j, j + 1}. */
		int[] nosDaColuna(int x, int z) {
			int i = (int) Math.floor((x + 0.5) / PASSO_DO_CHAO - this.gx0);
			int j = (int) Math.floor((z + 0.5) / PASSO_DO_CHAO - this.gz0);
			return new int[] {Math.max(0, Math.min(this.gnx - 1, i)), Math.max(0, Math.min(this.gnx - 1, i + 1)), Math.max(0, Math.min(this.gnz - 1, j)),
					Math.max(0, Math.min(this.gnz - 1, j + 1))};
		}
	}

	// ================================================================================================== a queda

	/**
	 * UMA QUEDA (o que o ChaoDaQueda escreve e o mod Carros lê): onde, o tipo, o porte (o id da família no mod Carros), a classe da
	 * pintura (internacional ou não: a do aeroporto na H1; na H2, pelo porte), a semente das cenas e a da cidade (a metrópole do
	 * aeroporto na H1; 0 no ermo), o caminho (o primeiro toque, a direção, o comprimento) e o núcleo, o DESTROÇO PRINCIPAL (o centro do
	 * fogo, com fogo ou sem: o tonel da asa vai nele), o raio do fogo (0: sem fogo), a inclinação do nariz cravado (graus, no NARIZ), os
	 * pontos de impacto, o sulco, o sítio do aeroporto (na H1) ou a célula (na H2) e a superfície planejada (os nós da grade).
	 */
	public static final class Queda {
		private final Onde onde;
		private final Tipo tipo;
		private final String porte;
		private final boolean internacional;
		private final long semente;
		private final long cidade;
		private final Forma forma;
		private final double tPrincipal;
		private final double raioDoFogo;
		private final double inclinacao;
		private final List<Ponto> pontos;
		private final double sulcoAte;
		private final double meiaDoSulco;
		private final Sitio sitio;
		private final int celulaX;
		private final int celulaZ;
		private final Superficie superficie;
		private final ChaoCru cru;
		private final Desgaste desgaste;

		Queda(Onde onde, Tipo tipo, String porte, boolean internacional, long semente, long cidade, Forma forma, double tPrincipal, double raioDoFogo,
				double inclinacao, List<Ponto> pontos, double sulcoAte, double meiaDoSulco, Sitio sitio, int celulaX, int celulaZ, int[] grade, int[] nos,
				Assento assento, ChaoCru cru, Desgaste desgaste) {
			this.onde = onde;
			this.tipo = tipo;
			this.porte = porte;
			this.internacional = internacional;
			this.semente = semente;
			this.cidade = cidade;
			this.forma = forma;
			this.tPrincipal = tPrincipal;
			this.raioDoFogo = raioDoFogo;
			this.inclinacao = inclinacao;
			this.pontos = List.copyOf(pontos);
			this.sulcoAte = sulcoAte;
			this.meiaDoSulco = meiaDoSulco;
			this.sitio = sitio;
			this.celulaX = celulaX;
			this.celulaZ = celulaZ;
			this.superficie = new Superficie(grade, nos, assento, cru);
			this.cru = cru;
			this.desgaste = desgaste;
		}

		public Onde onde() {
			return this.onde;
		}

		public Tipo tipo() {
			return this.tipo;
		}

		/** O id da família no mod Carros (o teco_teco, o bimotor, o turboelice_regional, o jato_regional, o jato_medio ou o jato_largo). */
		public String porte() {
			return this.porte;
		}

		/** A pintura de companhia internacional (a do aeroporto na H1; o jato largo no ermo)? */
		public boolean internacional() {
			return this.internacional;
		}

		/** A semente das cenas desta queda (o mod Carros mistura os sais dele). */
		public long semente() {
			return this.semente;
		}

		/** A semente da metrópole do aeroporto (a cor da cidade na pintura; H1), ou 0 (o ermo). */
		public long cidade() {
			return this.cidade;
		}

		/** O primeiro toque {x, z}. */
		public double[] toque() {
			return new double[] {this.forma.sx(), this.forma.sz()};
		}

		/** A direção do movimento {x, z} (de tamanho 1). */
		public double[] direcao() {
			return new double[] {this.forma.dx(), this.forma.dz()};
		}

		/** O comprimento do caminho (o campo de destroços inteiro, do primeiro toque ao fim). */
		public double comprimento() {
			return this.forma.comprimento();
		}

		/** O DESTROÇO PRINCIPAL {x, z}: o centro do fogo (com fogo ou sem); no NARIZ, a ponta do buraco; na CAUDA, a cauda de pé. */
		public double[] principal() {
			return this.forma.em(this.tPrincipal);
		}

		/** A fração do caminho no destroço principal. */
		public double tPrincipal() {
			return this.tPrincipal;
		}

		/** O raio do fogo (0: sem fogo). */
		public double raioDoFogo() {
			return this.raioDoFogo;
		}

		/** A inclinação do nariz cravado (graus, positiva: o nariz para baixo), no NARIZ; 0 nos outros. */
		public double inclinacao() {
			return this.inclinacao;
		}

		/** Os pontos de impacto (o buraco do nariz; a cauda de pé e as craterinhas da cauda). */
		public List<Ponto> pontos() {
			return this.pontos;
		}

		/** O sítio do aeroporto da H1, ou null. */
		public Sitio sitio() {
			return this.sitio;
		}

		/** A célula do ermo {cx, cz} (H2), ou null. */
		public int[] celula() {
			return this.onde == Onde.ERMO ? new int[] {this.celulaX, this.celulaZ} : null;
		}

		/** A meia largura do núcleo no começo e no fim. */
		public double[] meiaLargura() {
			return new double[] {this.forma.w0(), this.forma.w1()};
		}

		/** Quanto a coluna (x, z) fica além do núcleo (0 ou menos dentro). */
		public double fora(int x, int z) {
			return this.forma.fora(x + 0.5, z + 0.5);
		}

		/** A coluna fica no NÚCLEO (o chão que a conta sabe: tudo do mod Carros fica nele)? */
		public boolean noNucleo(int x, int z) {
			return this.fora(x, z) <= 0;
		}

		/** O chão desta coluna é da queda (o núcleo ou a borda)? */
		public boolean noChao(int x, int z) {
			return this.fora(x, z) < BORDA;
		}

		/** A caixa {x0, z0, x1, z1} das colunas da queda (o núcleo e a borda). */
		public int[] caixa() {
			double[] c = this.forma.caixa(BORDA + 1);
			return new int[] {(int) Math.floor(c[0]), (int) Math.floor(c[1]), (int) Math.ceil(c[2]), (int) Math.ceil(c[3])};
		}

		/** A caixa das colunas, alargada de 'folga', encosta no retângulo? */
		public boolean encosta(int x0, int z0, int x1, int z1, double folga) {
			int[] c = this.caixa();
			return c[0] - folga <= x1 && c[2] + folga >= x0 && c[1] - folga <= z1 && c[3] + folga >= z0;
		}

		/** O assento do destroço principal (o chão plano debaixo dele), ou null (a regra do estudo: o corredor inteiro quase plano). */
		public Assento assento() {
			return this.superficie.assento;
		}

		/**
		 * A SUPERFÍCIE PLANEJADA na coluna: o chão cru suavizado (a interpolação bilinear dos nós da grade em volta do meio da coluna) com o
		 * TETO_DO_CAMPO (desde 09/10/2026: a até TETO_DO_CAMPO do chão cru da coluna; a primeira vez que se pede uma coluna, os cantos da
		 * célula dela e às vezes ela mesma são medidos, e ficam guardados) e, no ASSENTO, o nível dele (na volta, a mistura smoothstep do
		 * nível com o campo), arredondada. Só no chão da queda (fora dele, o nó mais perto que foi medido).
		 */
		public int alvoLiso(int x, int z) {
			return this.superficie.alvoLiso(x, z);
		}

		/** O chão cru suavizado no ponto: a interpolação bilinear dos nós da grade em volta. */
		double suavizado(double px, double pz) {
			return this.superficie.suavizado(px, pz);
		}

		/** O chão cru do teto do campo (medido sob demanda e guardado), ou null (a regra do estudo, a dos assentos sem o teto). */
		ChaoCru chaoCru() {
			return this.cru;
		}

		/**
		 * As medidas do chão cru que o teto do campo já fez nesta queda (as do ChaoDaQueda, do mod Carros e do /dd; sem as da conferência
		 * do lugar): o custo dele no jogo, ~2 ms cada.
		 */
		public long medidasDoCampo() {
			return this.cru == null ? 0 : this.cru.medidas();
		}

		/**
		 * O topo do chão na coluna (x, z), sendo 'natural' o de agora: no núcleo, a superfície planejada; na borda, a volta ao natural
		 * (smoothstep em BORDA blocos); fora, o natural.
		 */
		public int alvo(int x, int z, int natural) {
			double f = this.fora(x, z);
			if (f <= 0) {
				return this.alvoLiso(x, z);
			}
			if (f >= BORDA) {
				return natural;
			}
			double k = f / BORDA;
			int liso = this.alvoLiso(x, z);
			return (int) Math.round(liso + (natural - liso) * k * k * (3 - 2 * k));
		}

		/**
		 * A MARCA na coluna do núcleo (null sem marca, ou fora do núcleo): o buraco do nariz (o fundo plano, da parede da frente, onde a
		 * ponta do nariz encosta, até o comprimento dele para trás; a terra revirada no fundo e jogada em volta), as craterinhas (a tigela;
		 * a terra jogada na beira), o sulco (do primeiro toque até sulcoAte: o fundo de 2 no meio do largo e de 1 na beira, mais fino no
		 * começo e no fim, a beira irregular; a terra jogada dos dois lados em 70% das colunas da beira) e o chão queimado no círculo do
		 * fogo (a beira de 0,7 a 1,25 do raio, pelo ruído). O buraco e a craterinha mandam no sulco.
		 */
		public Marca marca(int x, int z) {
			if (!this.noNucleo(x, z)) {
				return null;
			}
			double px = x + 0.5;
			double pz = z + 0.5;
			boolean fuligem = false;
			if (this.raioDoFogo > 0) {
				double[] p = this.principal();
				double d = Math.hypot(px - p[0], pz - p[1]);
				fuligem = d < this.raioDoFogo * (0.7 + 0.55 * this.desgaste.ruido(x, z, 3.0, R_FULIGEM));
			}
			for (Ponto q : this.pontos) {
				Marca m = this.noPonto(q, x, z, px, pz, fuligem);
				if (m != null) {
					return m;
				}
			}
			int sulco = this.sulco(x, z, px, pz);
			return sulco != 0 ? new Marca(sulco, fuligem, true) : fuligem ? new Marca(0, true, false) : null;
		}

		/** A marca do ponto de impacto na coluna, ou null se ele não mexe nela. */
		private Marca noPonto(Ponto q, int x, int z, double px, double pz, boolean fuligem) {
			if (q.impacto() == Impacto.BURACO) {
				// o buraco de fundo plano: s para trás da parede da frente, ao longo do movimento; l de lado
				double s = (q.x() - px) * this.forma.dx() + (q.z() - pz) * this.forma.dz();
				double l = Math.abs((pz - q.z()) * this.forma.dx() - (px - q.x()) * this.forma.dz());
				if (s >= -0.5 && s <= q.raio() && l <= q.meiaLargura()) {
					return new Marca(-(int) Math.round(q.fundura()), fuligem, true);
				}
				boolean beira = s >= -2 && s <= q.raio() + 1.5 && l <= q.meiaLargura() + 1.5;
				if (beira && this.desgaste.dado(x, z, R_REVIRADA) < 0.75) {
					return new Marca(1, fuligem, true);
				}
				return null;
			}
			if (q.impacto() == Impacto.CRATERINHA) {
				double d = Math.hypot(px - q.x(), pz - q.z());
				if (d < q.raio()) {
					int fundo = (int) Math.round(q.fundura() * (1 - (d / q.raio()) * (d / q.raio())));
					return fundo > 0 ? new Marca(-fundo, fuligem, true) : new Marca(0, fuligem, true);
				}
				if (d < q.raio() + 1.5 && this.desgaste.dado(x, z, R_REVIRADA) < 0.6) {
					return new Marca(1, fuligem, true);
				}
			}
			return null;
		}

		/** O sulco na coluna (o fundo -1 ou -2, a terra jogada +1, ou 0): a regra do sulco do acidente da planta (PlantaDoAeroporto.marca). */
		private int sulco(int x, int z, double px, double pz) {
			if (this.sulcoAte <= 0) {
				return 0;
			}
			Forma f = this.forma;
			double a = (px - f.sx()) * f.dx() + (pz - f.sz()) * f.dz();
			double t = a / f.comprimento();
			if (t < 0 || t > this.sulcoAte) {
				return 0;
			}
			double w = Math.abs((pz - f.sz()) * f.dx() - (px - f.sx()) * f.dz());
			double comeco = 0.45 + 0.55 * t / (0.12 * this.sulcoAte);
			double fim = 0.2 + (this.sulcoAte - t) / (0.15 * this.sulcoAte);
			double largura = this.meiaDoSulco * Math.min(1, Math.min(comeco, fim));
			double beira = largura + 1.2 * (this.desgaste.ruido(x, z, 2.0, R_SULCO) - 0.5);
			if (w <= beira) {
				return w <= beira - 1.5 && largura >= 2 ? -2 : -1;
			}
			if (w <= beira + 1.5 && this.desgaste.dado(x, z, R_SULCO) < 0.7) {
				return 1;
			}
			return 0;
		}

		/**
		 * O TOPO do chão na coluna do núcleo pela conta (o y do bloco de cima: a superfície planejada mais a marca), o que o ChaoDaQueda
		 * escreve e o mod Carros lê; null fora do núcleo (a borda volta ao chão de antes, que a conta não sabe). O bioma não muda a altura:
		 * só o bloco (a terra revirada, o queimado).
		 */
		public Integer topo(int x, int z) {
			if (!this.noNucleo(x, z)) {
				return null;
			}
			Marca m = this.marca(x, z);
			return this.alvoLiso(x, z) + (m == null ? 0 : m.delta());
		}

		@Override
		public String toString() {
			double[] p = this.principal();
			return String.format(java.util.Locale.ROOT, "queda %s %s %s em (%.0f, %.0f), caminho %.0f%s", this.onde, this.tipo, this.porte, p[0], p[1],
					this.forma.comprimento(), this.raioDoFogo > 0 ? ", com fogo" : "");
		}
	}

	// ================================================================================================== o mundo

	private final Povoados povoados;
	private final Ferrovias ferrovias;
	private final Aeroportos aeroportos;
	private final Pistas pistas;
	private final Ferrovias.Vulcoes vulcoes;
	private final Greide greide;
	private final Desgaste desgaste;
	private final Regra regra;
	/** As sorteadas guardadas (Optional.empty: nenhuma queda sorteada ali; a Sorteada sem queda: sem lugar). */
	private final Map<Long, Optional<Sorteada>> daAproximacao = new ConcurrentHashMap<>();
	private final Map<Long, Optional<Sorteada>> doErmo = new ConcurrentHashMap<>();
	private final Map<Long, List<Queda>> porRegiao = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<Queda>> mais) {
			return this.size() > 2048;
		}
	};
	private static final int GUARDADAS = 1024;

	/**
	 * Lê os povoados, a ferrovia (o nível 1), os sítios dos aeroportos e os das pistas de terra (o nível 1,5: a geometria, nunca a
	 * planta), os vulcões e o chão cru (o Greide: a superfície planejada); o Desgaste dá os ruídos de coluna da marca. 'pistas' é o do
	 * mundo (o do PistasDoMundo, no Rodovias: os sítios guardados uma vez só).
	 */
	public QuedasDoMundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste,
			Pistas pistas) {
		this(povoados, ferrovias, aeroportos, vulcoes, greide, desgaste, pistas, Regra.ASSENTOS);
	}

	/** O mesmo, com a regra do chão dada (a ESTUDO, a de antes de 09/10/2026: só a medida da calibração). */
	QuedasDoMundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste, Pistas pistas,
			Regra regra) {
		this.povoados = povoados;
		this.ferrovias = ferrovias;
		this.aeroportos = aeroportos;
		this.pistas = pistas;
		this.vulcoes = vulcoes;
		this.greide = greide;
		this.desgaste = desgaste;
		this.regra = regra;
	}

	/** O mesmo, com as pistas de terra do mesmo mundo calculadas aqui (os testes; o jogo passa o Pistas do Rodovias). */
	public QuedasDoMundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste) {
		this(povoados, ferrovias, aeroportos, vulcoes, greide, desgaste, new Pistas(povoados, ferrovias, aeroportos, vulcoes, greide::chaoEm));
	}

	/** O mesmo, com a regra do chão dada (os testes da calibração). */
	QuedasDoMundo(Povoados povoados, Ferrovias ferrovias, Aeroportos aeroportos, Ferrovias.Vulcoes vulcoes, Greide greide, Desgaste desgaste, Regra regra) {
		this(povoados, ferrovias, aeroportos, vulcoes, greide, desgaste, new Pistas(povoados, ferrovias, aeroportos, vulcoes, greide::chaoEm), regra);
	}

	/** O nome da regra do chão deste mundo ("assentos" no jogo; "estudo" só nas medidas da calibração). */
	public String regra() {
		return this.regra.name().toLowerCase(java.util.Locale.ROOT);
	}

	/** Os lugares que cada queda tenta nesta regra (a do estudo, igual à de antes: 8, sem abrir a faixa da aproximação). */
	private int tentativas() {
		return this.regra == Regra.ESTUDO ? TENTATIVAS_DO_ESTUDO : TENTATIVAS;
	}

	/** "sorteadas 40, achadas 31, ...": o que aconteceu com as quedas sorteadas até agora, neste mundo (o /dd aviao contar). */
	public Map<String, Long> motivos() {
		Map<String, Long> m = new LinkedHashMap<>();
		for (int i = 0; i < MOTIVOS.length; i++) {
			m.put(MOTIVOS[i], this.contagem.get(i));
		}
		return m;
	}

	private double dado(long a, long k, long canal) {
		return this.povoados.dado(a, k, canal);
	}

	/**
	 * As quedas cujo chão (o núcleo e a borda), alargado de 'folga', encosta no retângulo. Até FOLGA_DA_REGIAO e 4 × 4 regiões, pelas
	 * regiões guardadas; mais, direto.
	 */
	public List<Queda> perto(int x0, int z0, int x1, int z1, double folga) {
		int rx0 = Math.floorDiv(x0, REGIAO);
		int rx1 = Math.floorDiv(x1, REGIAO);
		int rz0 = Math.floorDiv(z0, REGIAO);
		int rz1 = Math.floorDiv(z1, REGIAO);
		List<Queda> candidatas;
		if (folga <= FOLGA_DA_REGIAO && (long) (rx1 - rx0 + 1) * (rz1 - rz0 + 1) <= 16) {
			Map<Long, Queda> vistas = new TreeMap<>();
			for (int rx = rx0; rx <= rx1; rx++) {
				for (int rz = rz0; rz <= rz1; rz++) {
					for (Queda q : this.daRegiao(rx, rz)) {
						vistas.putIfAbsent(q.semente(), q);
					}
				}
			}
			candidatas = new ArrayList<>(vistas.values());
		} else {
			candidatas = this.calcularPerto(x0, z0, x1, z1, folga);
		}
		List<Queda> saida = new ArrayList<>();
		for (Queda q : candidatas) {
			if (q.encosta(x0, z0, x1, z1, folga)) {
				saida.add(q);
			}
		}
		return saida;
	}

	private List<Queda> daRegiao(int rx, int rz) {
		long chave = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
		synchronized (this.porRegiao) {
			List<Queda> guardada = this.porRegiao.get(chave);
			if (guardada != null) {
				return guardada;
			}
		}
		int x0 = rx * REGIAO;
		int z0 = rz * REGIAO;
		List<Queda> lista = List.copyOf(this.calcularPerto(x0, z0, x0 + REGIAO - 1, z0 + REGIAO - 1, FOLGA_DA_REGIAO));
		synchronized (this.porRegiao) {
			List<Queda> antes = this.porRegiao.putIfAbsent(chave, lista);
			return antes != null ? antes : lista;
		}
	}

	/** As quedas (H1 e H2) cujo chão, alargado de 'folga', encosta no retângulo, sem as regiões guardadas, na ordem: H1, depois H2. */
	private List<Queda> calcularPerto(int x0, int z0, int x1, int z1, double folga) {
		List<Queda> saida = new ArrayList<>();
		double busca = LONGE_DA_CABECEIRA + MAIS_LONGE + ALCANCE_DA_QUEDA + LATERAL_ABERTA + folga;
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, busca, false)) {
			Queda q = this.daAproximacao(s);
			if (q != null && q.encosta(x0, z0, x1, z1, folga)) {
				saida.add(q);
			}
		}
		double alem = ALCANCE_DA_QUEDA + folga;
		for (int cx = (int) Math.floor((x0 - alem) / CELULA_ERMO); cx <= (int) Math.floor((x1 + alem) / CELULA_ERMO); cx++) {
			for (int cz = (int) Math.floor((z0 - alem) / CELULA_ERMO); cz <= (int) Math.floor((z1 + alem) / CELULA_ERMO); cz++) {
				Queda q = this.doErmo(cx, cz);
				if (q != null && q.encosta(x0, z0, x1, z1, folga)) {
					saida.add(q);
				}
			}
		}
		return saida;
	}

	// ================================================================================================== H1: a aproximação

	/** A queda na linha de aproximação ou de decolagem do aeroporto do sítio (null: nenhuma), guardada. */
	public Queda daAproximacao(Sitio s) {
		Sorteada so = this.sorteadaDaAproximacao(s);
		return so == null ? null : so.queda();
	}

	/** A queda SORTEADA na aproximação do aeroporto do sítio (null: nenhuma sorteada; a queda dela null: sem lugar), guardada. */
	public Sorteada sorteadaDaAproximacao(Sitio s) {
		long chave = s.metropole().semente();
		Optional<Sorteada> guardada = this.daAproximacao.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Sorteada q = this.calcularAproximacao(s);
		if (this.daAproximacao.size() > GUARDADAS) {
			this.daAproximacao.clear();
		}
		Optional<Sorteada> antes = this.daAproximacao.putIfAbsent(chave, Optional.ofNullable(q));
		return antes != null ? antes.orElse(null) : q;
	}

	private Sorteada calcularAproximacao(Sitio s) {
		long a = Povoados.mistura(s.semente() ^ SAL_APROXIMACAO);
		if (this.dado(a, 0, C_TEM) >= CHANCE_APROXIMACAO) {
			return null;
		}
		this.contagem.incrementAndGet(M_SORTEADA);
		boolean internacional = s.classe() == Aeroportos.Classe.INTERNACIONAL;
		Sorteio sorteio = this.sortear(a, Onde.APROXIMACAO, internacional ? PORTES_DO_INTERNACIONAL : PORTES_DO_REGIONAL);
		List<String> recusas = new ArrayList<>();
		double meioLp = s.medidas().lp() / 2.0;
		for (int k = 1; k <= this.tentativas(); k++) {
			int ponta = this.dado(a, k, C_PONTA) < 0.5 ? -1 : 1;
			double u = this.dado(a, k, C_DISTANCIA);
			double abre = this.regra == Regra.ESTUDO || k <= NA_LINHA ? 0 : (double) (k - NA_LINHA) / (TENTATIVAS - NA_LINHA);
			double longe = LONGE_DA_CABECEIRA + abre * MAIS_LONGE;
			double d = PERTO_DA_CABECEIRA + (longe - PERTO_DA_CABECEIRA) * u * u;
			double lateral = (this.dado(a, k, C_LATERAL) * 2 - 1) * (LATERAL + abre * (lateralNoCone(d) - LATERAL));
			boolean pousando = this.dado(a, k, C_POUSANDO) < POUSANDO;
			double desvio = Math.toRadians((this.dado(a, k, C_RUMO) * 2 - 1) * DESVIO);
			this.contagem.incrementAndGet(M_LUGAR);
			// o destroço principal em (u, v) da planta; a direção ao longo de u (pousando: para a pista; decolando: para fora), torta
			double up = ponta * (meioLp + d);
			double[] p = noMundo(s, up, lateral);
			double sentido = pousando ? -ponta : ponta;
			double[] eixo = s.emX() ? new double[] {sentido, 0} : new double[] {0, sentido};
			double[] dir = {eixo[0] * Math.cos(desvio) - eixo[1] * Math.sin(desvio), eixo[0] * Math.sin(desvio) + eixo[1] * Math.cos(desvio)};
			Queda q = this.montar(sorteio, p, dir, s, 0, 0, recusas);
			if (q != null) {
				this.contagem.incrementAndGet(M_ACHADA);
				return new Sorteada(Onde.APROXIMACAO, sorteio.tipo(), PORTES[sorteio.porte()], recusas, q, s.cx(), s.cz());
			}
		}
		this.contagem.incrementAndGet(M_SEM_LUGAR);
		return new Sorteada(Onde.APROXIMACAO, sorteio.tipo(), PORTES[sorteio.porte()], recusas, null, s.cx(), s.cz());
	}

	/**
	 * A lateral máxima da faixa aberta da H1 a 'd' blocos da cabeceira (o cone): max(LATERAL, CONE × d), no máximo LATERAL_ABERTA. Nenhum
	 * lugar fica mais torto que o canto da faixa do estudo (LATERAL a PERTO_DA_CABECEIRA: 20,6 graus do eixo).
	 */
	static double lateralNoCone(double d) {
		return Math.max(LATERAL, Math.min(LATERAL_ABERTA, CONE * d));
	}

	/** O ponto (u, v) da planta do sítio no mundo (contínuo: o meio da coluna (u, v) fica em (u, v) + 0,5). */
	static double[] noMundo(Sitio s, double u, double v) {
		return s.emX() ? new double[] {s.cx() + u + 0.5, s.cz() + s.sv() * v + 0.5} : new double[] {s.cx() + s.sv() * v + 0.5, s.cz() + u + 0.5};
	}

	// ================================================================================================== H2: o ermo

	/** A queda no ermo da célula (cx, cz) da grade CELULA_ERMO (null: nenhuma), guardada. */
	public Queda doErmo(int cx, int cz) {
		Sorteada so = this.sorteadaDoErmo(cx, cz);
		return so == null ? null : so.queda();
	}

	/** A queda SORTEADA no ermo da célula (cx, cz) (null: nenhuma sorteada; a queda dela null: sem lugar), guardada. */
	public Sorteada sorteadaDoErmo(int cx, int cz) {
		long chave = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		Optional<Sorteada> guardada = this.doErmo.get(chave);
		if (guardada != null) {
			return guardada.orElse(null);
		}
		Sorteada q = this.calcularErmo(cx, cz);
		if (this.doErmo.size() > GUARDADAS) {
			this.doErmo.clear();
		}
		Optional<Sorteada> antes = this.doErmo.putIfAbsent(chave, Optional.ofNullable(q));
		return antes != null ? antes.orElse(null) : q;
	}

	private Sorteada calcularErmo(int cx, int cz) {
		long a = Povoados.mistura(SAL_ERMO ^ cx * 0x632BE59BD9B4E019L ^ cz * 0x9E3779B97F4A7C15L);
		if (this.dado(a, 0, C_TEM) >= CHANCE_ERMO) {
			return null;
		}
		this.contagem.incrementAndGet(M_SORTEADA);
		Sorteio sorteio = this.sortear(a, Onde.ERMO, PORTES_DO_ERMO);
		List<String> recusas = new ArrayList<>();
		double vao = CELULA_ERMO - 2.0 * MARGEM_DO_ERMO;
		for (int k = 1; k <= this.tentativas(); k++) {
			double[] p = {cx * (double) CELULA_ERMO + MARGEM_DO_ERMO + this.dado(a, k, C_LUGAR_X) * vao,
					cz * (double) CELULA_ERMO + MARGEM_DO_ERMO + this.dado(a, k, C_LUGAR_Z) * vao};
			double angulo = this.dado(a, k, C_RUMO) * 2 * Math.PI;
			this.contagem.incrementAndGet(M_LUGAR);
			Queda q = this.montar(sorteio, p, new double[] {Math.cos(angulo), Math.sin(angulo)}, null, cx, cz, recusas);
			if (q != null) {
				this.contagem.incrementAndGet(M_ACHADA);
				return this.doErmo(sorteio, recusas, q, cx, cz);
			}
		}
		this.contagem.incrementAndGet(M_SEM_LUGAR);
		return this.doErmo(sorteio, recusas, null, cx, cz);
	}

	/** A sorteada do ermo da célula (cx, cz), no meio dela. */
	private Sorteada doErmo(Sorteio sorteio, List<String> recusas, Queda q, int cx, int cz) {
		return new Sorteada(Onde.ERMO, sorteio.tipo(), PORTES[sorteio.porte()], recusas, q, cx * CELULA_ERMO + CELULA_ERMO / 2, cz * CELULA_ERMO + CELULA_ERMO / 2);
	}

	/**
	 * As quedas SORTEADAS de uma caixa (a contagem por porte e por tipo do /dd aviao quedas): a H1 de cada aeroporto com o meio do sítio
	 * na caixa e a H2 de cada célula do ermo com o meio na caixa (cada uma uma vez, achada ou sem lugar). Pede só o chão cru (as
	 * quedas, os sítios dos aeroportos e os das pistas de terra perto delas), nunca o mundo.
	 */
	public List<Sorteada> sorteadasNaCaixa(int x0, int z0, int x1, int z1) {
		List<Sorteada> saida = new ArrayList<>();
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, 0, false)) {
			if (s.cx() < x0 || s.cx() > x1 || s.cz() < z0 || s.cz() > z1) {
				continue;
			}
			Sorteada so = this.sorteadaDaAproximacao(s);
			if (so != null) {
				saida.add(so);
			}
		}
		for (int cx = (int) Math.ceil((x0 - CELULA_ERMO / 2.0) / CELULA_ERMO); cx * (double) CELULA_ERMO + CELULA_ERMO / 2.0 <= x1; cx++) {
			for (int cz = (int) Math.ceil((z0 - CELULA_ERMO / 2.0) / CELULA_ERMO); cz * (double) CELULA_ERMO + CELULA_ERMO / 2.0 <= z1; cz++) {
				Sorteada so = this.sorteadaDoErmo(cx, cz);
				if (so != null) {
					saida.add(so);
				}
			}
		}
		return saida;
	}

	// ================================================================================================== a queda montada

	/**
	 * O que é da queda, sorteado uma vez (antes dos lugares): o tipo, o porte, o caminho, o fogo, o sulco, o nariz, as craterinhas e o
	 * contorno do assento (os pesos e as fases: Contorno; o rumo é do lugar).
	 */
	private record Sorteio(long a, Onde onde, Tipo tipo, int porte, double comprimento, double tPrincipal, double raioDoFogo, double sulcoAte,
			double meiaDoSulco, double angulo, double maisNoBuraco, double[] craterinhas, long semente, double[] contorno) {
	}

	private Sorteio sortear(long a, Onde onde, double[] portes) {
		double qualTipo = this.dado(a, 0, C_TIPO);
		double qualPorte = this.dado(a, 0, C_PORTE);
		double quanto = this.dado(a, 0, C_COMPRIMENTO);
		double comFogo = this.dado(a, 0, C_FOGO);
		double tamanhoDoFogo = this.dado(a, 0, C_TAMANHO_DO_FOGO);
		double onde0 = this.dado(a, 0, C_PRINCIPAL);
		double largoDoSulco = this.dado(a, 0, C_SULCO);
		double longoDoSulco = this.dado(a, 1, C_SULCO);
		double angulo = this.dado(a, 0, C_NARIZ);
		double maisNoBuraco = this.dado(a, 1, C_NARIZ);
		double quantas = this.dado(a, 0, C_CRATERINHAS);
		double[] craterinhas = {this.dado(a, 1, C_CRATERINHAS), this.dado(a, 2, C_CRATERINHAS), this.dado(a, 3, C_CRATERINHAS),
				this.dado(a, 4, C_CRATERINHAS), this.dado(a, 5, C_CRATERINHAS), this.dado(a, 6, C_CRATERINHAS)};
		long semente = Povoados.mistura(a ^ (long) (this.dado(a, 0, C_SEMENTE) * (1L << 53)));
		double[] contorno = new double[SORTEIOS_DO_CONTORNO];
		for (int i = 0; i < contorno.length; i++) {
			contorno[i] = this.dado(a, i, C_ASSENTO);
		}
		int porte = 0;
		while (porte < portes.length - 1 && qualPorte >= portes[porte]) {
			porte++;
		}
		double[] tipos = onde == Onde.APROXIMACAO ? TIPOS_DA_APROXIMACAO : TIPOS_DO_ERMO;
		Tipo tipo = qualTipo < tipos[0] ? Tipo.QUEDA : qualTipo < tipos[1] ? Tipo.BARRIGA : qualTipo < tipos[2] ? Tipo.NARIZ : Tipo.CAUDA;
		if (tipo == Tipo.CAUDA && porte <= 1) {
			// os pequenos não têm a deriva à parte: a cauda de pé deles é o nariz cravado (o teco-teco pilonado)
			tipo = Tipo.NARIZ;
		}
		double ml = MEIA_LARGURA[porte];
		double comprimento;
		double tPrincipal;
		switch (tipo) {
			case QUEDA -> {
				double[] c = CAMINHO_DA_QUEDA[porte];
				double ate = c[1] + (onde == Onde.ERMO && porte >= 4 ? MAIS_NO_ERMO : 0);
				comprimento = c[0] + quanto * (ate - c[0]);
				tPrincipal = 0.75 + 0.2 * onde0;
			}
			case BARRIGA -> {
				double[] c = CAMINHO_DA_BARRIGA[porte];
				comprimento = c[0] + quanto * (c[1] - c[0]);
				tPrincipal = 1;
			}
			case NARIZ -> {
				comprimento = CAMINHO_DO_NARIZ[0] + quanto * (CAMINHO_DO_NARIZ[1] - CAMINHO_DO_NARIZ[0]);
				tPrincipal = 1;
			}
			default -> {
				comprimento = CAMINHO_DA_CAUDA[0] + quanto * (CAMINHO_DA_CAUDA[1] - CAMINHO_DA_CAUDA[0]);
				tPrincipal = 0.5;
			}
		}
		boolean fogo = comFogo < FOGO[tipo.ordinal()];
		double raio = 0;
		if (fogo) {
			raio = tipo == Tipo.QUEDA || tipo == Tipo.BARRIGA ? Math.max(5, Math.min(25, ml * (0.5 + 0.5 * tamanhoDoFogo))) : 5 + 5 * tamanhoDoFogo;
		}
		double sulcoAte = tipo == Tipo.QUEDA ? 0.2 + 0.25 * longoDoSulco : tipo == Tipo.BARRIGA ? 0.97 : 0;
		double meiaDoSulco = Math.min(4, Math.max(1, Math.round(ml / 9.0 + largoDoSulco)));
		double[] cr = quantas < 0.5 ? new double[] {craterinhas[0], craterinhas[1], craterinhas[2]} : craterinhas;
		return new Sorteio(a, onde, tipo, porte, comprimento, tPrincipal, raio, sulcoAte, meiaDoSulco,
				ANGULO_DO_NARIZ[0] + angulo * (ANGULO_DO_NARIZ[1] - ANGULO_DO_NARIZ[0]), maisNoBuraco, cr, semente, contorno);
	}

	/**
	 * A queda do sorteio com o destroço principal em 'p' e a direção 'dir' (de tamanho 1), se o lugar serve (motivo); senão, null. O
	 * caminho vai do primeiro toque (p menos tPrincipal do caminho) ao fim; o núcleo de cada tipo; os pontos de impacto; a superfície
	 * planejada (a grade medida).
	 */
	private Queda montar(Sorteio so, double[] p, double[] dir, Sitio proprio, int cx, int cz, List<String> recusas) {
		double c = so.comprimento();
		double sx = p[0] - dir[0] * c * so.tPrincipal();
		double sz = p[1] - dir[1] * c * so.tPrincipal();
		double ml = MEIA_LARGURA[so.porte()];
		Forma forma = switch (so.tipo()) {
			// o campo de destroços: a seção solta (até ~12), a busca em volta dela (10) e o espalhamento de lado (2,5 σ, σ = 3 + 0,08·d)
			case QUEDA -> new Forma(sx, sz, dir[0], dir[1], c, NUCLEO + ml / 4, NUCLEO + ml / 4 + 0.2 * c);
			// o partido: as metades deslizam até 8 e giram; as peças perto; as soltas para trás ao longo do sulco
			case BARRIGA -> {
				double w = Math.max(ml, MEIO_COMPRIMENTO[so.porte()]) + 16;
				yield new Forma(sx, sz, dir[0], dir[1], c, ml + 14, w);
			}
			default -> new Forma(sx, sz, dir[0], dir[1], c, NUCLEO + 2 + ml / 4, NUCLEO + 2 + ml / 4);
		};
		List<Ponto> pontos = new ArrayList<>();
		if (so.tipo() == Tipo.NARIZ) {
			double comprimentoDoBuraco = COMPRIMENTO_DO_BURACO[so.porte()] + so.maisNoBuraco() * MAIS_NO_BURACO;
			double fundura = so.angulo() >= ENGOLE_MAIS ? FUNDURA_DO_BURACO[1] : FUNDURA_DO_BURACO[0];
			pontos.add(new Ponto(p[0], p[1], Impacto.BURACO, comprimentoDoBuraco, fundura, MEIA_LARGURA_DO_BURACO[so.porte()]));
		} else if (so.tipo() == Tipo.CAUDA) {
			pontos.add(new Ponto(p[0], p[1], Impacto.SEM, 0, 0, 0));
			double[] u = so.craterinhas();
			// de 1 a 2 pedaços sozinhos, cada um numa craterinha: um atrás e (às vezes) um à frente da cauda, de lado até 8
			for (int i = 0; i + 2 < u.length; i += 3) {
				double t = i == 0 ? 0.05 + 0.25 * u[i] : 0.7 + 0.25 * u[i];
				double[] q = forma.em(t);
				double lado = (u[i + 1] * 2 - 1) * 8;
				double raio = RAIO_DA_CRATERINHA[0] + u[i + 2] * (RAIO_DA_CRATERINHA[1] - RAIO_DA_CRATERINHA[0]);
				double fundura = FUNDURA_DA_CRATERINHA[0] + Math.round(u[i + 2] * (FUNDURA_DA_CRATERINHA[1] - FUNDURA_DA_CRATERINHA[0]));
				pontos.add(new Ponto(q[0] - dir[1] * lado, q[1] + dir[0] * lado, Impacto.CRATERINHA, raio, fundura, 0));
			}
		}
		int motivo = this.motivo(forma, so.onde(), proprio, so.a());
		if (motivo >= 0) {
			this.contagem.incrementAndGet(motivo);
			recusas.add(MOTIVOS[motivo]);
			return null;
		}
		int[][] grade = new int[1][];
		Assento[] assento = new Assento[1];
		ChaoCru[] cru = new ChaoCru[1];
		int[] porque = new int[1];
		int[] nos = this.regra == Regra.ESTUDO ? this.medirChao(forma, grade, porque)
				: this.medirComAssento(forma, so, p, dir, grade, assento, cru, porque);
		if (nos == null) {
			this.contagem.incrementAndGet(M_CHAO);
			this.contagem.incrementAndGet(porque[0]);
			recusas.add(MOTIVOS[porque[0]]);
			return null;
		}
		boolean internacional = proprio != null ? proprio.classe() == Aeroportos.Classe.INTERNACIONAL : so.porte() == 5;
		long cidade = proprio != null ? proprio.metropole().semente() : 0;
		double inclinacao = so.tipo() == Tipo.NARIZ ? so.angulo() : 0;
		return new Queda(so.onde(), so.tipo(), PORTES[so.porte()], internacional, so.semente(), cidade, forma, so.tPrincipal(), so.raioDoFogo(),
				inclinacao, pontos, so.sulcoAte(), so.meiaDoSulco(), proprio, cx, cz, grade[0], nos, assento[0], cru[0], this.desgaste);
	}

	// ================================================================================================== longe de quê

	/**
	 * Por que o lugar não serve (o índice em MOTIVOS), ou -1 se serve: o núcleo e a borda da queda longe dos vulcões, dos povoados (as
	 * vilas e as metrópoles), das ruínas, dos aeroportos (o alcance da planta: o próprio, na H1, a LONGE_DA_PROPRIA_PLANTA; os outros, a
	 * OUTRO_AEROPORTO), das reservas da ferrovia, das rodovias da rede e dos acessos dos aeroportos, dos trilhos, das outras quedas (a
	 * H1 dos aeroportos de semente menor, na H1; toda H1 perto, na H2) e das pistas de terra (o chão delas e as trilhas: PISTA_H1 e
	 * PISTA_H2; por último, porque o sítio de uma pista ainda não pedido mede o chão cru). As distâncias contam da beira da borda (o
	 * núcleo mais BORDA).
	 */
	private int motivo(Forma f, Onde onde, Sitio proprio, long semente) {
		boolean h1 = onde == Onde.APROXIMACAO;
		double rodovia = h1 ? RODOVIA_H1 : RODOVIA_H2;
		double trilho = h1 ? TRILHO_H1 : TRILHO_H2;
		double reserva = h1 ? RESERVA_H1 : RESERVA_H2;
		double pista = h1 ? PISTA_H1 : PISTA_H2;
		double[] cx = f.caixa(BORDA);
		double maior = Math.max(Math.max(rodovia, OUTRO_AEROPORTO), VULCAO) + 64;
		// os vulcões
		for (double[] v : this.vulcoes.centros(cx[0] - VULCAO, cx[1] - VULCAO, cx[2] + VULCAO, cx[3] + VULCAO)) {
			if (f.fora(v[0], v[1]) < VULCAO + BORDA) {
				return M_VULCAO;
			}
		}
		// as vilas e as metrópoles (nosPerto: os quadrados de vila até 2 em volta, ~4 km: cobre o alcance da queda e o raio + 200)
		double[] meio = f.em(0.5);
		for (Povoado no : this.povoados.nosPerto((int) Math.floor(meio[0]), (int) Math.floor(meio[1]), 2)) {
			if (f.fora(no.x(), no.z()) < no.raio() + POVOADO + BORDA) {
				return M_POVOADO;
			}
		}
		// as ruínas (as células de ruína em volta da caixa)
		double r = 34 + RUINA + BORDA;
		for (int i = (int) Math.floor((cx[0] - r) / Povoados.CELULA_RUINA); i <= (int) Math.floor((cx[2] + r) / Povoados.CELULA_RUINA); i++) {
			for (int j = (int) Math.floor((cx[1] - r) / Povoados.CELULA_RUINA); j <= (int) Math.floor((cx[3] + r) / Povoados.CELULA_RUINA); j++) {
				Povoado ru = this.povoados.ruinaDaCelula(i, j);
				if (ru != null && f.fora(ru.x(), ru.z()) < ru.raio() + RUINA + BORDA) {
					return M_RUINA;
				}
			}
		}
		int x0 = (int) Math.floor(cx[0]);
		int z0 = (int) Math.floor(cx[1]);
		int x1 = (int) Math.ceil(cx[2]);
		int z1 = (int) Math.ceil(cx[3]);
		// os aeroportos: o alcance da planta (o próprio, a LONGE_DA_PROPRIA_PLANTA: as luzes de aproximação ficam todas nele), e o acesso
		// de cada um, como uma rodovia
		List<Sitio> sitios = new ArrayList<>();
		if (proprio != null) {
			sitios.add(proprio);
			if (pertoDoRetangulo(f, proprio.alcance(), LONGE_DA_PROPRIA_PLANTA + BORDA)) {
				return M_AEROPORTO;
			}
		}
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, maior, true)) {
			if (proprio != null && s.metropole().equals(proprio.metropole())) {
				continue;
			}
			sitios.add(s);
			if (pertoDoRetangulo(f, s.alcance(), OUTRO_AEROPORTO + BORDA)) {
				return M_AEROPORTO;
			}
		}
		// as reservas da ferrovia (o terminal de carga e as estações)
		for (Terminais.Reserva q : this.ferrovias.reservasPerto(x0, z0, x1, z1, reserva + 8)) {
			if (pertoDoRetangulo(f, new int[] {q.x0(), q.z0(), q.x1(), q.z1()}, reserva + BORDA)) {
				return M_RESERVA;
			}
		}
		// as rodovias da rede e os acessos dos aeroportos (os pontos da curva, a cada 4: 2 de folga)
		for (Trecho t : this.povoados.trechosPerto(x0, z0, x1, z1, rodovia + 8)) {
			if (this.pertoDaLinha(f, t, x0, z0, x1, z1, rodovia + BORDA + 2)) {
				return M_RODOVIA;
			}
		}
		for (Sitio s : sitios) {
			if (this.pertoDaLinha(f, s.acesso(), x0, z0, x1, z1, rodovia + BORDA + 2)) {
				return M_RODOVIA;
			}
		}
		// os trilhos (as linhas, os pátios e os ramais), com a folga de cada um
		for (Ferrovias.Trilho t : this.ferrovias.trilhosPerto(x0, z0, x1, z1, trilho + 40)) {
			if (this.pertoDaLinha(f, t.trecho(), x0, z0, x1, z1, trilho + t.folga() + BORDA + 2)) {
				return M_TRILHO;
			}
		}
		// as outras quedas: a H1 dos aeroportos de semente menor (na H1) ou toda H1 perto (na H2); o ermo nunca encosta no ermo (a margem)
		double outra = h1 ? OUTRA_QUEDA_H1 : OUTRA_QUEDA_H2;
		for (Sitio s : this.aeroportos.sitiosPerto(x0, z0, x1, z1, LONGE_DA_CABECEIRA + MAIS_LONGE + ALCANCE_DA_QUEDA + LATERAL_ABERTA + outra, false)) {
			if (proprio != null && (s.metropole().equals(proprio.metropole()) || s.metropole().semente() >= proprio.metropole().semente())) {
				continue;
			}
			Queda q = this.daAproximacao(s);
			if (q != null && pertoDaForma(f, q.forma, outra + 2 * BORDA)) {
				return M_OUTRA_QUEDA;
			}
		}
		// as pistas de terra (o nível 1,5: o sítio, que nunca lê as quedas): o chão delas (o núcleo e a mistura) e as trilhas candidatas
		for (Pistas.Sitio s : this.pistas.sitiosPerto(x0, z0, x1, z1, pista + 2)) {
			if (pertoDaPista(f, s, pista + BORDA)) {
				return M_PISTA;
			}
		}
		return -1;
	}

	/**
	 * O núcleo da queda fica a menos de 'folga' do chão da pista de terra (o núcleo dela mais Pistas.MISTURA) ou de uma das trilhas
	 * candidatas dela (a reta do meio da trilha)? Pelo caminho da queda a cada 2 blocos, com a meia largura do núcleo ali (o núcleo é
	 * a união dos discos de raio meia(t) em volta do caminho: a distância até ele é a do ponto do caminho menos a meia; entre duas
	 * amostras, a distância de verdade fica até 1,2 abaixo, e a conta soma 2) e a distância exata até o núcleo da pista
	 * (Pistas.Sitio.distanciaAoNucleo).
	 */
	static boolean pertoDaPista(Forma f, Pistas.Sitio s, double folga) {
		int n = Math.max(2, (int) Math.ceil(f.comprimento() / 2));
		double a = folga + 2;
		for (int k = 0; k <= n; k++) {
			double t = (double) k / n;
			double[] p = f.em(t);
			double w = f.meia(t);
			if (s.distanciaAoNucleo(p[0], p[1]) - Pistas.MISTURA < w + a) {
				return true;
			}
			for (double[] tr : s.trilhas()) {
				if (Roteador.distanciaAoSegmento(p[0], p[1], tr[0], tr[1], tr[2], tr[3]) < w + a) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * O retângulo de colunas {x0, z0, x1, z1} fica a menos de 'folga' do núcleo? Pela beira do retângulo (a cada 4: entre duas amostras,
	 * a distância de verdade fica até 2 abaixo, e a conta soma 2) e pelo meio do caminho (o núcleo inteiro dentro do retângulo).
	 */
	static boolean pertoDoRetangulo(Forma f, int[] r, double folga) {
		double[] c = f.caixa(folga);
		if (r[0] > c[2] || r[2] + 1 < c[0] || r[1] > c[3] || r[3] + 1 < c[1]) {
			return false;
		}
		double[] meio = f.em(0.5);
		if (meio[0] >= r[0] && meio[0] <= r[2] + 1 && meio[1] >= r[1] && meio[1] <= r[3] + 1) {
			return true;
		}
		double a = folga + 2;
		for (double x = r[0]; x <= r[2] + 1; x += 4) {
			if (f.fora(x, r[1]) < a || f.fora(x, r[3] + 1) < a) {
				return true;
			}
		}
		for (double z = r[1]; z <= r[3] + 1; z += 4) {
			if (f.fora(r[0], z) < a || f.fora(r[2] + 1, z) < a) {
				return true;
			}
		}
		return f.fora(r[2] + 1, r[3] + 1) < a;
	}

	/** Algum ponto da curva (perto do retângulo) fica a menos de 'folga' do núcleo? */
	private boolean pertoDaLinha(Forma f, Trecho t, int x0, int z0, int x1, int z1, double folga) {
		int[] ij = Povoados.indicesPerto(t, x0, z0, x1, z1, folga);
		if (ij == null) {
			return false;
		}
		for (int i = ij[0]; i <= ij[1]; i++) {
			if (f.fora(t.xs()[i], t.zs()[i]) < folga) {
				return true;
			}
		}
		return false;
	}

	/** O núcleo 'g' fica a menos de 'folga' do núcleo 'f'? (o caminho de g a cada 8, com a meia largura dele ali) */
	static boolean pertoDaForma(Forma f, Forma g, double folga) {
		int n = Math.max(2, (int) Math.ceil(g.comprimento() / 8));
		for (int k = 0; k <= n; k++) {
			double t = (double) k / n;
			double[] p = g.em(t);
			if (f.fora(p[0], p[1]) < g.meia(t) + folga) {
				return true;
			}
		}
		return false;
	}

	// ================================================================================================== o chão

	/**
	 * Mede o chão cru nos nós da grade (PASSO_DO_CHAO) em volta do chão da queda (o núcleo e a borda, mais uma célula da grade) e confere
	 * que a queda não pede terraplenagem grande: os nós do núcleo variam até VARIACAO_DO_CHAO, e dois vizinhos (na grade, de lado ou de
	 * frente), quando um deles fica a até um passo do núcleo (os nós que entram na conta das colunas dele), até DEGRAU_DO_CHAO. Devolve os
	 * nós (Integer.MIN_VALUE: não medido) e, em grade[0], {i0, j0, ni, nj}; null se o chão não serve. Primeiro o destroço principal, o
	 * começo e o fim (o que reprova cedo mede pouco).
	 */
	private int[] medirChao(Forma f, int[][] grade, int[] porque) {
		double[] c = f.caixa(BORDA + PASSO_DO_CHAO * 1.5);
		int i0 = (int) Math.floor(c[0] / PASSO_DO_CHAO);
		int j0 = (int) Math.floor(c[1] / PASSO_DO_CHAO);
		int ni = (int) Math.floor(c[2] / PASSO_DO_CHAO) - i0 + 1;
		int nj = (int) Math.floor(c[3] / PASSO_DO_CHAO) - j0 + 1;
		int[] nos = new int[ni * nj];
		java.util.Arrays.fill(nos, Integer.MIN_VALUE);
		// primeiro os nós mais perto do começo, do meio e do fim do caminho
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (double t : new double[] {0, 0.5, 1}) {
			double[] p = f.em(t);
			int x = (int) Math.round(p[0] / PASSO_DO_CHAO);
			int z = (int) Math.round(p[1] / PASSO_DO_CHAO);
			int y = this.greide.chaoEm(x * PASSO_DO_CHAO, z * PASSO_DO_CHAO);
			nos[(x - i0) * nj + (z - j0)] = y;
			menor = Math.min(menor, y);
			maior = Math.max(maior, y);
		}
		if (maior - menor > VARIACAO_DO_CHAO) {
			porque[0] = M_CHAO_VARIACAO;
			return null;
		}
		double alcance = BORDA + PASSO_DO_CHAO * 1.5;
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				int x = (i0 + i) * PASSO_DO_CHAO;
				int z = (j0 + j) * PASSO_DO_CHAO;
				double fo = f.fora(x, z);
				if (fo > alcance || nos[i * nj + j] != Integer.MIN_VALUE) {
					continue;
				}
				int y = this.greide.chaoEm(x, z);
				nos[i * nj + j] = y;
				if (fo <= 0) {
					menor = Math.min(menor, y);
					maior = Math.max(maior, y);
					if (maior - menor > VARIACAO_DO_CHAO) {
						porque[0] = M_CHAO_VARIACAO;
						return null;
					}
				}
			}
		}
		// o degrau entre dois vizinhos, um deles a até um passo do núcleo: cada par uma vez (o de cima e o da direita de cada nó), nos dois
		// sentidos (⛑ 09/10/2026, a revisão: o laço partia só do nó perto do núcleo e olhava só os de cima e da direita, e o par com o nó
		// de longe no lado −x ou −z nunca era conferido)
		boolean[] perto = new boolean[ni * nj];
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				perto[i * nj + j] = nos[i * nj + j] != Integer.MIN_VALUE
						&& f.fora((i0 + i) * PASSO_DO_CHAO, (j0 + j) * PASSO_DO_CHAO) <= PASSO_DO_CHAO;
			}
		}
		if (degrauDemais(nos, perto, ni, nj)) {
			porque[0] = M_CHAO_DEGRAU;
			return null;
		}
		grade[0] = new int[] {i0, j0, ni, nj};
		return nos;
	}

	/**
	 * O SEGMENTO E O RAIO DO ASSENTO de cada tipo {x0, z0, x1, z1, raio} (a regra ASSENTOS; 'p' é o destroço principal, 'dir' o rumo):
	 * - a QUEDA inteira: o disco em volta do destroço principal (a seção do tonel da asa no centro do fogo, a busca de 10 em volta dela);
	 * - a BARRIGA: o avião partido no fim do sulco (a meia envergadura mais 2 de raio, e ao longo do caminho o meio comprimento mais
	 *   MAIS_NA_BARRIGA, 10, o quanto as metades escorregam);
	 * - o NARIZ: o buraco e a seção que sai dele inclinada (do fundo do buraco, para trás, o comprimento dele mais 4);
	 * - a CAUDA: o disco da cauda de pé (a busca dela vai a 10,5 do destroço principal).
	 * É a forma de BASE: desde as fotos do jogo de 09/10/2026, o Contorno a faz crescer de um jeito irregular em volta do centro (nunca
	 * menor que ela).
	 */
	static double[] segmentoDoAssento(Tipo tipo, int porte, double comprimentoDoBuraco, double[] p, double[] dir) {
		return switch (tipo) {
			case QUEDA -> new double[] {p[0], p[1], p[0], p[1], ASSENTO_DA_QUEDA[porte]};
			case BARRIGA -> {
				double r = MEIA_LARGURA[porte] + 2;
				double meio = Math.max(0, MEIO_COMPRIMENTO[porte] + MAIS_NA_BARRIGA - r);
				yield new double[] {p[0] - dir[0] * meio, p[1] - dir[1] * meio, p[0] + dir[0] * meio, p[1] + dir[1] * meio, r};
			}
			case NARIZ -> new double[] {p[0] - dir[0] * (comprimentoDoBuraco + 4), p[1] - dir[1] * (comprimentoDoBuraco + 4), p[0], p[1],
					ASSENTO_DO_NARIZ[porte]};
			default -> new double[] {p[0], p[1], p[0], p[1], ASSENTO_DA_CAUDA[porte]};
		};
	}

	/**
	 * O CHÃO DA REGRA ASSENTOS (09/10/2026; proposta do agente): a superfície é o chão cru suavizado (os nós da grade de 16, como na
	 * regra do estudo), mas o corredor não precisa ser plano: só o ASSENTO do destroço principal (segmentoDoAssento) fica plano, no nível
	 * do meio entre o mais alto e o mais baixo do chão cru nos cantos das células do gerador (CELULA_DO_GERADOR) com uma coluna nele, e o
	 * lugar só serve se:
	 * - nenhum canto fica a mais de CORTE_DO_ASSENTO do nível ("chao_assento"): o chão de cada coluna do assento fica entre os cantos da
	 *   célula dela, e o corte e o aterro de CADA COLUNA do assento ficam até CORTE_DO_ASSENTO;
	 * - nenhum nó da volta (até a largura dela além da beira do assento, naquele ângulo: o Contorno) fica a mais de TETO_DA_VOLTA do nível
	 *   (a volta não vira paredão), e cada
	 *   coluna da volta, no chão da queda (o núcleo e a borda), fica a até TETO_DA_VOLTA dos cantos da célula dela (o maior de alvoLiso − o
	 *   canto mais baixo e o canto mais alto − alvoLiso: o corte e o aterro de CADA COLUNA da volta; "chao_volta");
	 * - dois nós vizinhos, um deles a até um passo do núcleo e não os dois no assento, diferem até DEGRAU_DO_CAMINHO (o caminho segue o
	 *   chão sem um penhasco; "chao_degrau"). O par de um nó do assento com um de fora entra (⛑ 09/10/2026, a revisão: ficava de fora, e o
	 *   nó de fora a mais de VOLTA_DO_ASSENTO do assento não era conferido contra nada; o suavizado entre os dois é caminho).
	 * Na ordem do que reprova cedo: os cantos do assento (os da grade de 16 primeiro, depois os de 8 e os de 4), os nós da volta, as
	 * colunas da volta (os nós que entram no suavizado delas medidos antes) e os nós do assento para fora, cada um conferido assim que é
	 * medido. Cada ponto da grade de CELULA_DO_GERADOR é medido uma vez (o nó da grade de 16 também é um canto). Desde a segunda medida
	 * do jogo (09/10/2026, a regra ASSENTOS), a volta vai do nível ao CAMPO com o teto (Superficie.campo: as colunas da volta que os
	 * cantos não certificam são medidas aqui), e o que foi medido segue para o chão cru da queda (cru[0], o ChaoCru: o teto do campo,
	 * sob demanda, no resto do chão). Devolve os nós e, em grade[0], {i0, j0, ni, nj}, em assento[0] o assento e em cru[0] o chão cru
	 * (null na regra dos assentos sem o teto); null se o chão não serve (em porque[0], o motivo).
	 */
	private int[] medirComAssento(Forma f, Sorteio so, double[] p, double[] dir, int[][] grade, Assento[] assento, ChaoCru[] cru, int[] porque) {
		double comprimentoDoBuraco = COMPRIMENTO_DO_BURACO[so.porte()] + so.maisNoBuraco() * MAIS_NO_BURACO;
		double[] sg = segmentoDoAssento(so.tipo(), so.porte(), comprimentoDoBuraco, p, dir);
		double r = sg[4];
		// o contorno irregular (desde as fotos do jogo de 09/10/2026), ou o assento redondo de antes (só a medida)
		Contorno contorno = this.regra == Regra.ASSENTOS_REDONDOS ? null : contorno(so.contorno(), so.tipo(), dir);
		Assento forma = new Assento(sg[0], sg[1], sg[2], sg[3], r, VOLTA_DO_ASSENTO, 0, contorno);
		double[] c = f.caixa(BORDA + PASSO_DO_CHAO * 1.5);
		int i0 = (int) Math.floor(c[0] / PASSO_DO_CHAO);
		int j0 = (int) Math.floor(c[1] / PASSO_DO_CHAO);
		int ni = (int) Math.floor(c[2] / PASSO_DO_CHAO) - i0 + 1;
		int nj = (int) Math.floor(c[3] / PASSO_DO_CHAO) - j0 + 1;
		int[] nos = new int[ni * nj];
		java.util.Arrays.fill(nos, Integer.MIN_VALUE);
		// o chão cru de um ponto da grade de CELULA_DO_GERADOR, medido uma vez (o nó da grade de 16 fica também nos nós)
		Map<Long, Integer> cantos = new HashMap<>();
		IntBinaryOperator chao = (x, z) -> {
			Long chave = chave(x, z);
			Integer y = cantos.get(chave);
			if (y == null) {
				y = this.greide.chaoEm(x, z);
				cantos.put(chave, y);
				if (Math.floorMod(x, PASSO_DO_CHAO) == 0 && Math.floorMod(z, PASSO_DO_CHAO) == 0) {
					int i = Math.floorDiv(x, PASSO_DO_CHAO) - i0;
					int j = Math.floorDiv(z, PASSO_DO_CHAO) - j0;
					if (i >= 0 && i < ni && j >= 0 && j < nj) {
						nos[i * nj + j] = y;
					}
				}
			}
			return y;
		};
		// o assento: os cantos das células com uma coluna nele, os da grade de 16 primeiro, depois os de 8 e os de 4
		int menor = Integer.MAX_VALUE;
		int maior = Integer.MIN_VALUE;
		for (long k : cantosEmOrdem(celulas(forma, false, null))) {
			int y = chao.applyAsInt((int) (k >> 32), (int) k);
			menor = Math.min(menor, y);
			maior = Math.max(maior, y);
			if (maior - menor > 2 * CORTE_DO_ASSENTO) {
				porque[0] = M_CHAO_ASSENTO;
				return null;
			}
		}
		if (menor == Integer.MAX_VALUE) {
			// o assento sem célula (não acontece: o menor raio é 10): o canto da célula do destroço principal
			menor = chao.applyAsInt(Math.floorDiv((int) Math.floor(p[0]), CELULA_DO_GERADOR) * CELULA_DO_GERADOR,
					Math.floorDiv((int) Math.floor(p[1]), CELULA_DO_GERADOR) * CELULA_DO_GERADOR);
			maior = menor;
		}
		int nivel = Math.floorDiv(maior + menor, 2);
		Assento a = new Assento(sg[0], sg[1], sg[2], sg[3], r, VOLTA_DO_ASSENTO, nivel, contorno);
		// o chão cru do teto do campo, na conferência: os cantos pelo 'chao' (medidos uma vez) e as colunas medidas uma vez também
		Cru doLugar = this.regra == Regra.ASSENTOS_SEM_TETO ? null : new Cru() {
			@Override
			public int canto(int x, int z) {
				return chao.applyAsInt(x, z);
			}

			@Override
			public int coluna(int x, int z) {
				if (Math.floorMod(x, CELULA_DO_GERADOR) == 0 && Math.floorMod(z, CELULA_DO_GERADOR) == 0) {
					return chao.applyAsInt(x, z);
				}
				Long chave = chave(x, z);
				Integer y = cantos.get(chave);
				if (y == null) {
					y = QuedasDoMundo.this.greide.chaoEm(x, z);
					cantos.put(chave, y);
				}
				return y;
			}
		};
		Superficie superficie = new Superficie(new int[] {i0, j0, ni, nj}, nos, a, doLugar);
		// os nós da região (o núcleo, a borda e um passo e meio), do assento para fora (o quanto cada um fica além da beira dele)
		double alcance = BORDA + PASSO_DO_CHAO * 1.5;
		boolean[] perto = new boolean[ni * nj];
		boolean[] noAssento = new boolean[ni * nj];
		boolean[] naVolta = new boolean[ni * nj];
		double[] alem = new double[ni * nj];
		List<Integer> ordem = new ArrayList<>();
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				int x = (i0 + i) * PASSO_DO_CHAO;
				int z = (j0 + j) * PASSO_DO_CHAO;
				double fo = f.fora(x, z);
				if (fo > alcance) {
					continue;
				}
				int k = i * nj + j;
				alem[k] = a.alem(x, z);
				noAssento[k] = alem[k] <= 0;
				naVolta[k] = alem[k] <= a.voltaEm(x, z);
				perto[k] = fo <= PASSO_DO_CHAO;
				ordem.add(k);
			}
		}
		ordem.sort((u, v) -> Double.compare(alem[u], alem[v]));
		// a volta, nos nós (até a largura da volta além da beira, naquele ângulo): nenhum a mais de TETO_DA_VOLTA do nível (a volta não
		// vira paredão)
		for (int k : ordem) {
			if (!naVolta[k]) {
				continue;
			}
			if (Math.abs(chao.applyAsInt((i0 + k / nj) * PASSO_DO_CHAO, (j0 + k % nj) * PASSO_DO_CHAO) - nivel) > TETO_DA_VOLTA) {
				porque[0] = M_CHAO_VOLTA;
				return null;
			}
		}
		// a volta, coluna a coluna (no chão da queda): a superfície planejada a até TETO_DA_VOLTA dos cantos da célula dela
		for (int[] cel : celulas(a, true, f)) {
			int y00 = chao.applyAsInt(cel[0], cel[1]);
			int y10 = chao.applyAsInt(cel[0] + CELULA_DO_GERADOR, cel[1]);
			int y01 = chao.applyAsInt(cel[0], cel[1] + CELULA_DO_GERADOR);
			int y11 = chao.applyAsInt(cel[0] + CELULA_DO_GERADOR, cel[1] + CELULA_DO_GERADOR);
			int baixo = Math.min(Math.min(y00, y10), Math.min(y01, y11));
			int alto = Math.max(Math.max(y00, y10), Math.max(y01, y11));
			for (int b = 0; b < CELULA_DO_GERADOR * CELULA_DO_GERADOR; b++) {
				if ((cel[2] & 1 << b) == 0) {
					continue;
				}
				int x = cel[0] + b / CELULA_DO_GERADOR;
				int z = cel[1] + b % CELULA_DO_GERADOR;
				// os nós do suavizado da coluna, medidos antes (a superfície sem o "nó mais perto" de quem ainda não foi medido)
				int[] ij = superficie.nosDaColuna(x, z);
				for (int ii : new int[] {ij[0], ij[1]}) {
					for (int jj : new int[] {ij[2], ij[3]}) {
						chao.applyAsInt((i0 + ii) * PASSO_DO_CHAO, (j0 + jj) * PASSO_DO_CHAO);
					}
				}
				int alvo = superficie.alvoLiso(x, z);
				if (Math.max(alvo - baixo, alto - alvo) > TETO_DA_VOLTA) {
					porque[0] = M_CHAO_VOLTA;
					return null;
				}
			}
		}
		// o degrau de cada nó com os vizinhos já conferidos (do assento para fora: o que reprova cedo mede pouco)
		int[] medidos = new int[ni * nj];
		java.util.Arrays.fill(medidos, Integer.MIN_VALUE);
		for (int k : ordem) {
			medidos[k] = chao.applyAsInt((i0 + k / nj) * PASSO_DO_CHAO, (j0 + k % nj) * PASSO_DO_CHAO);
			if (degrauComOsVizinhos(medidos, perto, noAssento, ni, nj, k)) {
				porque[0] = M_CHAO_DEGRAU;
				return null;
			}
		}
		grade[0] = new int[] {i0, j0, ni, nj};
		assento[0] = a;
		if (doLugar != null) {
			// o chão cru da queda: a caixa do chão (o núcleo e a borda, a mesma da Queda.caixa), com o que a conferência já mediu
			double[] cc = f.caixa(BORDA + 1);
			ChaoCru cr = new ChaoCru(this.greide::chaoEm,
					new int[] {(int) Math.floor(cc[0]), (int) Math.floor(cc[1]), (int) Math.ceil(cc[2]), (int) Math.ceil(cc[3])});
			cr.semear(cantos);
			cru[0] = cr;
		}
		return nos;
	}

	/** A chave de um ponto (x, z) da grade. */
	static long chave(int x, int z) {
		return (long) x << 32 ^ z & 0xFFFFFFFFL;
	}

	/**
	 * As CÉLULAS DO GERADOR (CELULA_DO_GERADOR × CELULA_DO_GERADOR colunas) com ao menos uma coluna cujo meio fica no assento (até a beira
	 * dele) ou, com 'daVolta', na volta (além da beira e até a largura da volta naquele ângulo) e, com 'forma', no chão da queda (o núcleo
	 * e a borda): {x, z, as colunas}, o canto de baixo (múltiplos de CELULA_DO_GERADOR) e as colunas que ficam (o bit u × CELULA_DO_GERADOR
	 * + v da coluna (x + u, z + v)). As células longe demais do centro pelas faixas do assento ficam de fora sem olhar as colunas.
	 */
	static List<int[]> celulas(Assento a, boolean daVolta, Forma forma) {
		int n = CELULA_DO_GERADOR;
		double[] centro = a.centro();
		double[] fx = a.faixas();
		// a distância ao centro: a do assento até o maior raio da beira (com a volta, mais a volta mais larga); a volta começa no menor
		double ate = (daVolta ? fx[1] + fx[3] : fx[1]) + 1;
		double de = daVolta ? fx[0] - 1 : -1;
		double alem = ate + n;
		int cx0 = Math.floorDiv((int) Math.floor(centro[0] - alem), n);
		int cx1 = Math.floorDiv((int) Math.ceil(centro[0] + alem), n);
		int cz0 = Math.floorDiv((int) Math.floor(centro[1] - alem), n);
		int cz1 = Math.floorDiv((int) Math.ceil(centro[1] + alem), n);
		List<int[]> saida = new ArrayList<>();
		for (int ci = cx0; ci <= cx1; ci++) {
			for (int cj = cz0; cj <= cz1; cj++) {
				// o meio da coluna mais longe fica a 1,5 × √2 (2,1) do meio da célula
				double meio = Math.hypot(ci * n + n / 2.0 - centro[0], cj * n + n / 2.0 - centro[1]);
				if (meio - 0.75 * n > ate || meio + 0.75 * n < de) {
					continue;
				}
				int colunas = 0;
				for (int u = 0; u < n; u++) {
					for (int v = 0; v < n; v++) {
						double px = ci * n + u + 0.5;
						double pz = cj * n + v + 0.5;
						double d = a.alem(px, pz);
						boolean fica = daVolta ? d > 0 && d <= a.voltaEm(px, pz) : d <= 0;
						if (fica && (forma == null || forma.fora(px, pz) < BORDA)) {
							colunas |= 1 << u * n + v;
						}
					}
				}
				if (colunas != 0) {
					saida.add(new int[] {ci * n, cj * n, colunas});
				}
			}
		}
		return saida;
	}

	/** Os cantos das células, cada um uma vez: os da grade de 16 primeiro, depois os de 8 e os de 4 (o que reprova cedo mede pouco). */
	static List<Long> cantosEmOrdem(List<int[]> celulas) {
		java.util.Set<Long> vistos = new java.util.HashSet<>();
		List<long[]> lista = new ArrayList<>();
		for (int[] cel : celulas) {
			for (int u = 0; u <= CELULA_DO_GERADOR; u += CELULA_DO_GERADOR) {
				for (int v = 0; v <= CELULA_DO_GERADOR; v += CELULA_DO_GERADOR) {
					int x = cel[0] + u;
					int z = cel[1] + v;
					if (vistos.add(chave(x, z))) {
						int grossura = Math.floorMod(x, 16) == 0 && Math.floorMod(z, 16) == 0 ? 0 : Math.floorMod(x, 8) == 0 && Math.floorMod(z, 8) == 0 ? 1 : 2;
						lista.add(new long[] {grossura, chave(x, z)});
					}
				}
			}
		}
		lista.sort((p, q) -> Long.compare(p[0], q[0]));
		List<Long> saida = new ArrayList<>();
		for (long[] k : lista) {
			saida.add(k[1]);
		}
		return saida;
	}

	/**
	 * O nó k difere mais que DEGRAU_DO_CAMINHO de algum vizinho já medido (de lado ou de frente), um dos dois perto do núcleo e não os dois
	 * no assento (o assento é plano; o par de um nó dele com um de fora entra: o suavizado entre os dois é caminho)?
	 */
	static boolean degrauComOsVizinhos(int[] medidos, boolean[] perto, boolean[] noAssento, int ni, int nj, int k) {
		int i = k / nj;
		int j = k % nj;
		int[][] vizinhos = {{i - 1, j}, {i + 1, j}, {i, j - 1}, {i, j + 1}};
		for (int[] v : vizinhos) {
			if (v[0] < 0 || v[0] >= ni || v[1] < 0 || v[1] >= nj) {
				continue;
			}
			int b = v[0] * nj + v[1];
			if (medidos[b] == Integer.MIN_VALUE || noAssento[k] && noAssento[b] || !perto[k] && !perto[b]) {
				continue;
			}
			if (Math.abs(medidos[k] - medidos[b]) > DEGRAU_DO_CAMINHO) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Algum par de nós vizinhos da grade de ni × nj (de lado ou de frente), os dois medidos e um deles 'perto' do núcleo, difere mais que
	 * DEGRAU_DO_CHAO? Cada par uma vez, qualquer que seja o lado do nó perto.
	 */
	static boolean degrauDemais(int[] nos, boolean[] perto, int ni, int nj) {
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				int k = i * nj + j;
				if (nos[k] != Integer.MIN_VALUE && (i + 1 < ni && degrau(nos, perto, k, k + nj) || j + 1 < nj && degrau(nos, perto, k, k + 1))) {
					return true;
				}
			}
		}
		return false;
	}

	/** Os nós a (medido) e b, os dois medidos e um deles perto do núcleo, diferem mais que DEGRAU_DO_CHAO? */
	private static boolean degrau(int[] nos, boolean[] perto, int a, int b) {
		return nos[b] != Integer.MIN_VALUE && (perto[a] || perto[b]) && Math.abs(nos[a] - nos[b]) > DEGRAU_DO_CHAO;
	}

	/**
	 * O CORTE E O ATERRO de uma queda (a conferência do /dd aviao contar e dos testes): o desvio da superfície planejada até o chão cru do
	 * gerador, |alvoLiso − Greide.chaoEm|, nas colunas do núcleo de 'passo' em 'passo' a partir do canto da caixa (cada medida do chão
	 * cru custa ~2 ms no jogo). O que o gerador cavou (as crateras, as ravinas) não entra: o chão cru não o tem. Devolve {o maior, a
	 * média, as colunas medidas}.
	 */
	public double[] corteEAterro(Queda q, int passo) {
		int[] c = q.caixa();
		int maior = 0;
		long soma = 0;
		int n = 0;
		for (int x = c[0]; x <= c[2]; x += passo) {
			for (int z = c[1]; z <= c[3]; z += passo) {
				if (!q.noNucleo(x, z)) {
					continue;
				}
				int d = Math.abs(q.alvoLiso(x, z) - this.greide.chaoEm(x, z));
				maior = Math.max(maior, d);
				soma += d;
				n++;
			}
		}
		return new double[] {maior, n == 0 ? 0 : (double) soma / n, n};
	}

	/** Os pedaços do chão de uma queda no corte e no aterro (CorteDoChao): o assento, a volta e o campo. */
	public static final int ASSENTO = 0;
	public static final int VOLTA = 1;
	public static final int CAMPO = 2;

	/**
	 * O CORTE E O ATERRO de uma queda nas células do gerador, POR PEDAÇO do chão (desde a segunda medida do jogo, 09/10/2026: o integrador
	 * confere cada um contra o teto dele): o ASSENTO (CORTE_DO_ASSENTO), a VOLTA (TETO_DA_VOLTA) e o CAMPO (TETO_DO_CAMPO); de cada um, o
	 * PISO (o maior |alvoLiso − cru| nos cantos das células que ficam nele: o maior medido) e o TETO (o maior que uma coluna dele pode
	 * ter); a média nos cantos, os cantos e as medidas do chão cru que esta conta pediu (as que o chão cru da queda já tinha não contam).
	 */
	public record CorteDoChao(int[] piso, int[] teto, double media, int cantos, long medidas) {
		/** Os nomes dos pedaços, na ordem dos vetores (ASSENTO, VOLTA, CAMPO). */
		public static final String[] PEDACOS = {"assento", "volta", "campo"};

		/** O maior piso dos três pedaços. */
		public int pisoMaior() {
			return Math.max(Math.max(this.piso[ASSENTO], this.piso[VOLTA]), this.piso[CAMPO]);
		}

		/** O maior teto dos três pedaços. */
		public int tetoMaior() {
			return Math.max(Math.max(this.teto[ASSENTO], this.teto[VOLTA]), this.teto[CAMPO]);
		}

		/** O teto da regra dos assentos para o pedaço (ASSENTO: CORTE_DO_ASSENTO; VOLTA: TETO_DA_VOLTA; CAMPO: TETO_DO_CAMPO). */
		public static int tetoDaRegra(int pedaco) {
			return pedaco == ASSENTO ? CORTE_DO_ASSENTO : pedaco == VOLTA ? TETO_DA_VOLTA : TETO_DO_CAMPO;
		}
	}

	/**
	 * O pedaço do chão da coluna (x, z): ASSENTO (até a beira), VOLTA (até a largura da volta naquele ângulo) ou CAMPO (sem assento, a
	 * regra do estudo, tudo é campo).
	 */
	static int pedaco(Assento a, int x, int z) {
		if (a == null) {
			return CAMPO;
		}
		double d = a.alem(x + 0.5, z + 0.5);
		return d <= 0 ? ASSENTO : d < a.voltaEm(x + 0.5, z + 0.5) ? VOLTA : CAMPO;
	}

	/**
	 * O CORTE E O ATERRO NAS CÉLULAS DO GERADOR (09/10/2026, a revisão; o /dd aviao contar e o /dd aviao quedas ... corte): o chão cru nos
	 * cantos de cada célula de CELULA_DO_GERADOR com uma coluna no chão da queda (uma medida a cada ~15 colunas, ~2 ms cada no jogo) e,
	 * das colunas do chão, por pedaço (CorteDoChao: o assento, a volta e o campo):
	 * - o PISO: o maior |alvoLiso − cru| nos cantos que ficam no pedaço (o maior medido; uma coluna entre os cantos pode passar dele);
	 * - o TETO: o maior, em cada coluna, de alvoLiso − o canto mais baixo e o canto mais alto − alvoLiso da célula dela (o chão da coluna
	 *   fica entre os 4 cantos: o corte e o aterro dela não passam disto, a menos de uma caverna que abre na superfície, um buraco a
	 *   tapar como as ravinas); no campo, a coluna que os cantos não certificam até TETO_DO_CAMPO é medida, e vale o |alvoLiso − cru| dela
	 *   (o mesmo que o teto do campo mede: o chão cru da queda, guardado; a boca de caverna conta do canto mais baixo).
	 * O corte e o aterro de cada coluna ficam entre o piso e o teto. Desde a segunda medida do jogo (09/10/2026), o chão inteiro (o
	 * núcleo e a borda; antes, só o núcleo): na borda, a superfície planejada, e o que o ChaoDaQueda escreve fica entre ela e o chão de antes.
	 */
	public CorteDoChao corteNasCelulas(Queda q) {
		int n = CELULA_DO_GERADOR;
		int[] c = q.caixa();
		ChaoCru cr = q.chaoCru() != null ? q.chaoCru() : new ChaoCru(this.greide::chaoEm, c);
		long antes = cr.medidas();
		Assento a = q.assento();
		int[] piso = new int[3];
		int[] teto = new int[3];
		long soma = 0;
		int noChao = 0;
		for (int cx = Math.floorDiv(c[0], n) * n; cx <= c[2]; cx += n) {
			for (int cz = Math.floorDiv(c[1], n) * n; cz <= c[3]; cz += n) {
				int baixo = Integer.MAX_VALUE;
				int alto = Integer.MIN_VALUE;
				for (int u = 0; u < n; u++) {
					for (int v = 0; v < n; v++) {
						int x = cx + u;
						int z = cz + v;
						if (!q.noChao(x, z)) {
							continue;
						}
						if (baixo == Integer.MAX_VALUE) {
							for (int[] k : new int[][] {{0, 0}, {n, 0}, {0, n}, {n, n}}) {
								int y = cr.canto(cx + k[0], cz + k[1]);
								baixo = Math.min(baixo, y);
								alto = Math.max(alto, y);
							}
						}
						int alvo = q.alvoLiso(x, z);
						int pe = pedaco(a, x, z);
						int t = Math.max(alvo - baixo, alto - alvo);
						if (pe == CAMPO && t > TETO_DO_CAMPO) {
							// a coluna (a boca de caverna, abaixo do canto mais baixo, é buraco a tapar: conta do canto)
							t = Math.abs(alvo - Math.max(cr.coluna(x, z), baixo));
						}
						teto[pe] = Math.max(teto[pe], t);
					}
				}
				// o canto de baixo da célula, se fica no chão (cada canto do chão é o de baixo de uma célula só)
				if (baixo != Integer.MAX_VALUE && q.noChao(cx, cz)) {
					int d = Math.abs(q.alvoLiso(cx, cz) - cr.canto(cx, cz));
					int pe = pedaco(a, cx, cz);
					piso[pe] = Math.max(piso[pe], d);
					soma += d;
					noChao++;
				}
			}
		}
		return new CorteDoChao(piso, teto, noChao == 0 ? 0 : (double) soma / noChao, noChao, cr.medidas() - antes);
	}

	/** Esquece o que foi guardado (os testes da ordem dos chunks). */
	void esquecer() {
		this.daAproximacao.clear();
		this.doErmo.clear();
		synchronized (this.porRegiao) {
			this.porRegiao.clear();
		}
	}

	/** As quedas guardadas até agora (para a contagem do /dd: só o que já foi calculado). */
	public List<Queda> guardadas() {
		List<Queda> l = new ArrayList<>();
		for (Optional<Sorteada> q : this.daAproximacao.values()) {
			q.filter(Sorteada::achada).ifPresent(s -> l.add(s.queda()));
		}
		for (Optional<Sorteada> q : this.doErmo.values()) {
			q.filter(Sorteada::achada).ifPresent(s -> l.add(s.queda()));
		}
		return Collections.unmodifiableList(l);
	}
}
