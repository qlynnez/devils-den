package com.devilsden.carros;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.function.Function;

import com.devilsden.carros.Avioes.Aviao;
import com.devilsden.carros.Avioes.Cena;
import com.devilsden.carros.Avioes.Contexto;
import com.devilsden.carros.Avioes.Lote;
import com.devilsden.carros.Avioes.Mesa;
import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS CENAS DOS AVIÕES (M4A2e2, 08/10/2026; o plano do M4A2, 4 e 5; a crítica, 2, 4, 5, 6, 8 e 21): como cada grau de destruição põe o
 * avião e o que vai com ele na mesa do aeroporto (Avioes). Conta pura; tudo é proposta do agente.
 * <ul>
 * <li>a FICHA do avião: a família, o comprimento, a ponta, a pintura (PinturasDeAviao: o esquema pela classe do aeroporto e pelo mundo,
 * a cor da cidade, as cores desbotadas uma vez), a ferrugem e o vidro pelo grau (o fogo: o queimado, a cor desbotada pelo calor, sem
 * vidro), as rodas (o murcho só sem nada abaixo do aro: desceAbaixoDoAro), os amassados de parado (80% nenhum, 14% uma zona leve, 4%
 * duas, 2% uma pesada antiga: o plano, 4.2), a porta 1E (a da família: parteDaPorta) aberta (30%) com o escorregador murcho (8% delas)
 * e a carenagem do motor aberta ou faltando; cada seção a dela (os tonéis, as asas e os
 * motores com a ferrugem do avião ± 1 em 30%, o vidro de cada tonel o do avião em 60%: o plano, 4.1);</li>
 * <li>D0 PARADO (inteiro): a pose pelos 3 apoios das rodas (o pneu murcho sobe o apoio 1,5 px, e as guardas abaixo dele saem), com as
 * guardas (os cantos das caixas de todas as seções: PoseNosApoios.guardas); na posição, às vezes a porta caída ao pé da porta (8%) e o
 * caminhão-tanque na asa direita (8%: debaixo dela onde cabe, senão ao lado da ponta);</li>
 * <li>D1 AVARIADO: o nariz no chão (o trem do nariz quebrado: o radome e as rodas principais), uma perna quebrada (a asa ou a nacele no
 * chão), sentado na cauda (de 5 a 15 graus) ou o motor caído ao lado da asa; e de 1 a 3 peças soltas perto (a roda, a porta, o
 * painel);</li>
 * <li>D2 PARTIDO: a fuselagem partida numa junta (em 30%, em duas), cada grupo rígido de barriga (sem o trem), girado de 5 a 35 graus e
 * afastado de 1 a 8 m, as pontas rasgadas (a ruptura) e sem a cinta; às vezes um motor ou a asa de fora soltos para trás; de 2 a 6 peças e
 * de 2 a 6 miúdos;</li>
 * <li>D3 DESTROÇADO: o campo de destroços ao longo do caminho (o t de 0 a 1 do estudo da destruição, 5.2): os motores de 0,15 a 0,45, as
 * asas de 0,35 a 0,7, a cauda de 0,6 a 0,85 (de pé em 60%: a cauda, a deriva e os profundores juntos), a fuselagem de 0,7 a 1 (no
 * acidente, o tonel da asa no centro do fogo da planta: a crítica, 8), de lado a σ = 3 + 0,08·d; de 12 a 30 peças e de 30 a 90 miúdos;
 * no "atingido", em volta da cratera;</li>
 * <li>tudo encosta no chão pelo DESENHO (DesenhoDoModelo: o que o jogador vê; a caixa da colisão é mais grossa e fica abaixo dele em
 * alguns pontos): cada seção solta e cada peça no ponto mais baixo do desenho de cada coluna (peloDesenho; a seção solta ENTERRADA
 * abaixo do chão), e cada grupo rígido posto pelos apoios (o avião de rodas, a metade do partido, a cauda de pé) desce ou sobe até o
 * desenho encostar (descida, encostar); o chão debaixo de quem encosta é firme (ChaoDosAvioes.firme: a duna, o buraco e a mobília
 * ficam de fora) e o vão debaixo da face de baixo fica até VAO_DA_PECA; a seção solta fica com o centro de massa em cima do que encosta
 * no chão de verdade (apoiadaNoChao; num degrau, ela tomba no chão do lugar: acomodadaNoChao);</li>
 * <li>fora da posição e do hangar, o avião anda ao longo do eixo do lugar (AO_LONGO_DO_LUGAR) até caber; o do acidente, um pouco ao
 * longo do caminho (AO_LONGO_DO_ACIDENTE); o destroçado tenta o campo VEZES_DO_DESTROCADO vezes e a cauda de pé, CAUDA_DE_PE
 * lugares;</li>
 * <li>o FOGO: o queimado nas seções e nas peças perto, e o chão queimado (Avioes.Fogo: quem queima é o Estacionar) de raio 5 a 25 em
 * volta do tonel da asa, menos no acidente (o fogo dele é da planta).</li>
 * </ul>
 */
final class CenasDosAvioes {
	/** O quanto a seção solta fica abaixo do chão (1/3 de px, assentada) e o maior vão debaixo de uma peça (o de Trens.Chao.apoiar). */
	static final double ENTERRADA = 0.02;
	static final double VAO_DA_PECA = 0.85;
	/** O apoio mais longe do chão que conta como encostado (blocos), e o quanto um ponto do avião pode entrar nele. */
	static final double VAO_DO_APOIO = 0.05;
	static final double DENTRO_DO_CHAO = 0.03;
	/**
	 * O quanto a caixa da colisão do grupo deitado (a metade do partido, a cauda de pé) pode entrar no chão: o desenho encosta depois
	 * (encostar), e a célula só fica no bloco do chão com meio bloco dentro (a regra da Pegada).
	 */
	static final double DENTRO_DO_CHAO_DEITADO = 0.25;
	/** As vezes que a cauda de pé do destroçado tenta um lugar do trecho dela. */
	static final int CAUDA_DE_PE = 6;
	/** Os jeitos do D1 (o nariz no chão, a perna quebrada, sentado na cauda, o motor caído). */
	static final double[] JEITOS_D1 = {0.40, 0.30, 0.15, 0.15};
	static final String[] NOMES_D1 = {"nariz_no_chao", "perna_quebrada", "sentado_na_cauda", "motor_caido"};
	/** O avião parado (o plano, 4.1 e 4.2). */
	static final double PORTA_ABERTA = 0.30;
	static final double ESCORREGADOR = 0.08;
	static final double PORTA_CAIDA = 0.08;
	static final double TANQUE = 0.08;
	static final double CARENAGEM_ABERTA = 0.06;
	static final double CARENAGEM_FALTANDO = 0.03;
	static final double[] AMASSADOS_PARADO = {0.80, 0.94, 0.98};
	/** A cauda de pé no destroçado (a cauda, a deriva e os profundores juntos). */
	static final double DE_PE = 0.60;
	/** As peças e os miúdos por grau ({de, até}). */
	static final int[] PECAS_D1 = {1, 3};
	static final int[] PECAS_D2 = {2, 6};
	static final int[] MIUDOS_D2 = {2, 6};
	static final int[] PECAS_D3 = {12, 30};
	static final int[] MIUDOS_D3 = {30, 90};
	/** As cores das poltronas (o tecido desbotado) e do escombro (a chapa do hangar). */
	static final int[] CORES_DAS_POLTRONAS = {0x3F4F6E, 0x5A5C62, 0x7A3A3A, 0x3E5446, 0x6A5A40};
	static final int[] CORES_DO_ESCOMBRO = {0x8A8C8E, 0x7A6A5E, 0x6E7478};

	private CenasDosAvioes() {
	}

	/**
	 * O chão da mesa no contexto da cena (M4A2h-d, 10/10/2026; a crítica do plano do M4A2h, 8): com os andares dos prédios do Contexto (a
	 * queda na metrópole), o chão que abre o lote de cada um no nível dele; no aeroporto, no ermo e na pista de terra, o chão da mesa.
	 */
	static ChaoDosAvioes chao(Mesa m, Contexto ctx) {
		return m.chao.em(ctx);
	}

	// ================================================================================================== a ficha

	/** O que o avião é e como está (a ficha; a cena muda o grau, o fogo e o resto pelo lugar). */
	static final class Ficha {
		final FamiliaDeAviao f;
		final int n;
		final boolean ponta;
		final long semente;
		final int grau;
		final boolean fogo;
		final Cena cena;
		final int lugar;
		final List<Montagem.Parte> partes;
		/** A parte com a porta da família (parteDaPorta: a da soleira) e o lado dela (0 a esquerda, 1 a direita), ou null. */
		final Montagem.Parte parteDaPorta;
		final int ladoDaPorta;
		/** A pintura: o esquema da companhia, ou a particular (o teco-teco e o bimotor: Intermunicipais.PARTICULARES), e as cores. */
		PinturasDeAviao.Esquema esquema;
		Intermunicipais.Particular particular;
		int[] cores;
		/**
		 * O que varia nas famílias do intermunicipal (a hélice inteira, torta ou que falta, a polaina, os tanques, a porta do pequeno, a
		 * lona rasgada, a escada do turbo-hélice no D0: Intermunicipais.acabamento), ou null nas outras.
		 */
		Function<Montagem.Parte, Montagem.Acabamento> variacoes;
		int ferrugem;
		int vidro;
		int rodas;
		final Map<Integer, Integer> amassados = new HashMap<>();
		boolean portaAberta;
		boolean portaCaida;
		boolean escorregador;
		boolean tanque;
		boolean esmagado;
		int escombros;
		SplittableRandom q;

		Ficha(FamiliaDeAviao f, int n, boolean ponta, long semente, int grau, boolean fogo, Cena cena, int lugar) {
			this.f = f;
			this.n = n;
			this.ponta = ponta;
			this.semente = semente;
			this.grau = grau;
			this.fogo = fogo;
			this.cena = cena;
			this.lugar = lugar;
			this.partes = Montagem.partes(f, n, ponta, semente);
			this.parteDaPorta = parteDaPorta(f, n, this.partes);
			this.ladoDaPorta = ladoDaPorta(f, n, this.parteDaPorta);
		}

		/** O nome da pintura (o esquema da companhia ou a particular: a contagem e a câmera). */
		String pintura() {
			return this.particular != null ? this.particular.nome() : this.esquema.nome();
		}
	}

	/**
	 * A FICHA de um avião: a pintura pelo sal da ficha (0xCA77_0014), o estado pelo das cenas (o grau, o fogo, as rodas, os amassados de
	 * parado, a porta), as contas dos destroços pelo deles (0xCA77_0015). Todos os sorteios saem sempre (a sequência não muda pelo lugar).
	 * O teco-teco e o bimotor levam as pinturas PARTICULARES (as companhias são dos aviões de linha) e a porta deles é a do intermunicipal;
	 * toda família do intermunicipal leva as variações dele (Intermunicipais.acabamento: a hélice, a polaina, os tanques, a lona, a escada).
	 * ⛑ 08/10/2026, a integração do M4A2: as cenas foram feitas com o jato_medio só, e as famílias pequenas saíam sem hélice (a Montagem
	 * não liga a hélice: é o acabamento do intermunicipal), pintadas como as companhias.
	 * <p>
	 * A PORTA da cena (a aberta, o escorregador, a caída) é a da família (parteDaPorta), só a que o tipo abre (portaDaCena). O PNEU
	 * MURCHO só no avião em que nada do que a ficha liga desce abaixo do aro (desceAbaixoDoAro; senão, o cheio). ⛑ 09/10/2026, a revisão
	 * da integração do M4A2: a porta da cena era sempre a do nariz (no turbo-hélice, a de carga, com a soleira e a porta caída lá atrás);
	 * e o murcho desce o avião 1,5 px, a escada do turbo-hélice e a polaina da bequilha entravam no chão e o avião nunca cabia (na pista
	 * de 10 aeroportos sintéticos, 0 de 30 e 0 de 22; com o pneu cheio, todos).
	 */
	static Ficha ficha(Mesa m, FamiliaDeAviao f, int n, boolean ponta, long semente, int grau, boolean fogo, Cena cena, int lugar) {
		Ficha fi = new Ficha(f, n, ponta, semente, grau, fogo, cena, lugar);
		SplittableRandom qp = new SplittableRandom(Povoados.mistura(semente ^ Montagem.SAL_FICHA));
		PinturasDeAviao.Classe classe = m.internacional ? PinturasDeAviao.Classe.INTERNACIONAL : PinturasDeAviao.Classe.REGIONAL;
		boolean intermunicipal = Intermunicipais.daFamilia(f);
		if (intermunicipal && !Intermunicipais.TURBOELICE.equals(f.id())) {
			fi.particular = Intermunicipais.escolherParticular(Intermunicipais.TECO_TECO.equals(f.id()) && n == Intermunicipais.BEQUILHA, qp);
			fi.cores = Intermunicipais.cores(fi.particular, qp);
		} else {
			fi.esquema = PinturasDeAviao.escolher(classe, m.mundo, m.corDaCidade, qp);
			fi.cores = PinturasDeAviao.cores(fi.esquema, qp);
		}
		fi.variacoes = intermunicipal ? Intermunicipais.acabamento(f, n, semente, grau, fogo, classe, m.corDaCidade, m.mundo) : null;
		SplittableRandom qe = new SplittableRandom(Povoados.mistura(semente ^ Avioes.SAL_CENAS));
		fi.ferrugem = PinturasDeAviao.ferrugem(grau, fogo, qe);
		int vidro = PinturasDeAviao.vidro(grau, qe);
		fi.vidro = fogo ? 2 : vidro;
		int rodas = PinturasDeAviao.rodas(qe);
		// o avião de rodas (D0 e D1) fica com o pneu ou o murcho (sem as rodas, a perna do trem ficaria no ar: a caixa dela vai ao chão)
		fi.rodas = grau <= 1 && rodas == 2 ? 1 : rodas;
		double ua = qe.nextDouble();
		long sa = qe.nextLong();
		boolean aberta = qe.nextDouble() < PORTA_ABERTA;
		boolean escorregador = qe.nextDouble() < ESCORREGADOR;
		boolean caida = qe.nextDouble() < PORTA_CAIDA;
		boolean tanque = qe.nextDouble() < TANQUE;
		// a porta 1E dos aviões de linha (a do intermunicipal é das variações: a do pequeno, a escada do turbo-hélice)
		boolean daCena = portaDaCena(fi);
		fi.portaAberta = grau <= 1 && aberta && daCena;
		fi.escorregador = fi.portaAberta && escorregador && fi.parteDaPorta.tipo().bit("escorregador") != 0;
		fi.portaCaida = cena == Cena.POSICAO && grau <= 1 && caida && daCena;
		fi.tanque = cena == Cena.POSICAO && grau == 0 && !fogo && tanque;
		if (grau <= 1) {
			amassadosDoParado(fi, ua, new SplittableRandom(sa));
		}
		if (fi.rodas == 1 && desceAbaixoDoAro(fi)) {
			fi.rodas = 0;
		}
		fi.q = new SplittableRandom(Povoados.mistura(semente ^ Avioes.SAL_DESTROCOS));
		return fi;
	}

	/**
	 * A PARTE DA PORTA da família (a de embarque: FamiliaDeAviao.porta, a soleira): a seção da fuselagem que passa pelo z da soleira (a
	 * de portas, TipoDeCarro.portas, se mais de uma: a asa alta do teco-teco também passa por ali; a do meio mais perto, no empate), ou
	 * null. O nariz nos jatos, a cabine no teco-teco e no bimotor, a CAUDA no turbo-hélice (a porta de trás, a da escada embutida).
	 */
	static Montagem.Parte parteDaPorta(FamiliaDeAviao f, int n, List<Montagem.Parte> partes) {
		double z = f.porta(n)[2];
		Montagem.Parte melhor = null;
		double nota = Double.MAX_VALUE;
		for (Montagem.Parte p : partes) {
			FamiliaDeAviao.Secao s = p.secao();
			if (!s.papel().daFuselagem() || Math.abs(z - s.z()) > p.tipo().comprimento / 2.0) {
				continue;
			}
			double d = Math.abs(z - s.z()) + (p.tipo().portas == 0 ? 10_000 : 0);
			if (d < nota) {
				nota = d;
				melhor = p;
			}
		}
		return melhor;
	}

	/** O lado da porta na parte (0 a esquerda, 1 a direita: o x da soleira; a seção virada troca os lados), ou -1 sem a parte. */
	static int ladoDaPorta(FamiliaDeAviao f, int n, Montagem.Parte parte) {
		if (parte == null) {
			return -1;
		}
		int lado = f.porta(n)[0] < 0 ? 0 : 1;
		return parte.virada() ? 1 - lado : lado;
	}

	/**
	 * A cena abre ou derruba a porta da família? Só a porta que o tipo abre (TipoDeCarro.portas, a regra da Frota: a de trás do
	 * turbo-hélice não abre de lado, ela desce como a escada) e fora das famílias do intermunicipal (a porta delas é das variações: a do
	 * pequeno, a escada do turbo-hélice).
	 */
	static boolean portaDaCena(Ficha fi) {
		return fi.parteDaPorta != null && fi.variacoes == null && (fi.parteDaPorta.tipo().portas >> fi.ladoDaPorta & 1) != 0;
	}

	/** O quanto o pneu murcho sobe o apoio da roda no avião (px: o aro no chão; o avião desce isso). */
	static final double MURCHO = 1.5;
	/** A pose de rodas de cada família e comprimento no chão plano (a altura 0), guardada (desceAbaixoDoAro). */
	private static final Map<String, Montagem.Pose> DE_RODAS = new java.util.concurrent.ConcurrentHashMap<>();
	/** O que desce abaixo do aro, por família, comprimento, seção e acessórios (desceAbaixoDoAro), guardado. */
	private static final Map<String, Boolean> ABAIXO_DO_ARO = new java.util.concurrent.ConcurrentHashMap<>();

	/**
	 * Algo do que a ficha liga além da montagem (os acessórios das variações: a escada do turbo-hélice, a polaina, a hélice, os
	 * tanques; o escorregador e a escada embutida da porta aberta, que pode descer: escadaEmbutida) fica, na pose de rodas da família no
	 * chão plano (a da bequilha, de nariz para cima), abaixo do aro do pneu murcho (MURCHO acima do chão)? Com o murcho, o avião desce
	 * MURCHO, e o que fica abaixo dele entra no chão: a descida do deRodas o recusava em todo deslize ("desenho_abaixo_dos_apoios"), e a
	 * escada embutida nunca ligava. Medido nos modelos (o ponto mais baixo do desenho, no espaço do avião): a escada do turbo-hélice a
	 * 0,06 px, a escada embutida do jato regional a 0,20, o escorregador dele a 0,74; a polaina do teco-teco a 1,50 (no triciclo, de
	 * nível, encosta; na bequilha, de nariz para cima, desce abaixo); o escorregador do jato médio a 2,01 e o do largo a 2,67.
	 */
	static boolean desceAbaixoDoAro(Ficha fi) {
		Montagem.Pose pose = DE_RODAS.computeIfAbsent(fi.f.id() + "/" + fi.n, k -> {
			PoseNosApoios.Resultado r = PoseNosApoios.resolver(fi.f, fi.n, apoiosDasRodas(fi.f, fi.n), null, (x, z) -> 0, 0, 0, 0,
					PoseNosApoios.Faixa.PARADO);
			return r != null ? r.pose() : new Montagem.Pose(0, 0, 0, 0, 0, 0);
		});
		for (Montagem.Parte p : fi.partes) {
			int bits = fi.variacoes != null ? fi.variacoes.apply(p).extrasMais() : 0;
			if (fi.portaAberta && fi.parteDaPorta != null && p.ordem() == fi.parteDaPorta.ordem()) {
				bits |= (fi.escorregador ? p.tipo().bit("escorregador") : 0) | p.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA);
			}
			bits &= ~p.extras();
			if (bits == 0) {
				continue;
			}
			final int liga = bits;
			String chave = fi.f.id() + "/" + fi.n + "/" + p.ordem() + "/" + p.tipo() + "/" + p.virada() + "/" + liga;
			boolean abaixo = ABAIXO_DO_ARO.computeIfAbsent(chave, k -> {
				Carro c = Montagem.carro(p, pose, Montagem.Acabamento.simples(0, -1, 0, 1, 0).comExtras(liga, 0), 0);
				try {
					for (DesenhoDoModelo.Cubo cubo : DesenhoDoModelo.cubos(c.tipo())) {
						String e = cubo.extra();
						if (e == null || (c.tipo().bit(e.substring(6)) & liga) == 0 || !DesenhoDoModelo.desenhado(cubo, c)) {
							continue;
						}
						for (double[] canto : cubo.cantos()) {
							if (DesenhoDoModelo.noMundo(c, canto)[1] * 16 < MURCHO - 1e-3) {
								return true;
							}
						}
					}
				} catch (java.io.IOException e) {
					throw new java.io.UncheckedIOException(e);
				}
				return false;
			});
			if (abaixo) {
				return true;
			}
		}
		return false;
	}

	/** Os amassados do parado (o plano, 4.2) e as carenagens dos motores (abertas ou faltando), por ordem da seção. */
	static void amassadosDoParado(Ficha fi, double ua, SplittableRandom q) {
		List<Montagem.Parte> casco = new ArrayList<>();
		List<Montagem.Parte> motores = new ArrayList<>();
		Montagem.Parte nariz = null;
		for (Montagem.Parte p : fi.partes) {
			Papel papel = p.secao().papel();
			if (papel == Papel.TONEL || papel == Papel.TONEL_ASA || papel == Papel.CAUDA) {
				casco.add(p);
			} else if (papel == Papel.MOTOR) {
				motores.add(p);
			} else if (papel == Papel.NARIZ) {
				nariz = p;
			}
		}
		int leves = ua < AMASSADOS_PARADO[0] ? 0 : ua < AMASSADOS_PARADO[1] ? 1 : ua < AMASSADOS_PARADO[2] ? 2 : 0;
		boolean pesada = ua >= AMASSADOS_PARADO[2];
		for (int k = 0; k < 2; k++) {
			int qual = q.nextInt(1 << 16);
			Amassado.Zona z = q.nextBoolean() ? Amassado.Zona.LADO_E : Amassado.Zona.LADO_D;
			String forma = q.nextDouble() < 0.6 ? "mossa" : "raspado";
			if (k < leves && !casco.isEmpty()) {
				Montagem.Parte p = casco.get(qual % casco.size());
				fi.amassados.merge(p.ordem(), com(0, p, z, forma), (a, b) -> a | b);
			}
		}
		int qualPesada = q.nextInt(3);
		if (pesada) {
			if (qualPesada == 0 && nariz != null) {
				fi.amassados.merge(nariz.ordem(), com(0, nariz, Amassado.Zona.FRENTE, "radome_rachado"), (a, b) -> a | b);
			} else if (qualPesada == 1 && !motores.isEmpty()) {
				Montagem.Parte p = motores.get(0);
				fi.amassados.merge(p.ordem(), com(0, p, Amassado.Zona.FRENTE, "bocal_amassado"), (a, b) -> a | b);
			} else if (!casco.isEmpty()) {
				Montagem.Parte p = casco.get(0);
				fi.amassados.merge(p.ordem(), com(0, p, Amassado.Zona.TETO, "afundado"), (a, b) -> a | b);
			}
		}
		for (Montagem.Parte p : motores) {
			double u = q.nextDouble();
			Amassado.Zona z = q.nextBoolean() ? Amassado.Zona.LADO_E : Amassado.Zona.LADO_D;
			if (u < CARENAGEM_FALTANDO) {
				fi.amassados.merge(p.ordem(), com(0, p, z, "carenagem_faltando"), (a, b) -> a | b);
			} else if (u < CARENAGEM_FALTANDO + CARENAGEM_ABERTA) {
				fi.amassados.merge(p.ordem(), com(0, p, z, "carenagem_aberta"), (a, b) -> a | b);
			}
		}
	}

	/**
	 * A forma pelo nome na zona da seção (a zona no espaço da seção: o tonel virado troca a frente e a traseira, e os lados), somada ao
	 * amassado 'a'; a forma que o papel não tem não muda nada.
	 */
	static int com(int a, Montagem.Parte p, Amassado.Zona z, String forma) {
		Amassado.Zona local = z;
		if (p.virada()) {
			local = switch (z) {
				case FRENTE -> Amassado.Zona.TRASEIRA;
				case TRASEIRA -> Amassado.Zona.FRENTE;
				case LADO_E -> Amassado.Zona.LADO_D;
				case LADO_D -> Amassado.Zona.LADO_E;
				default -> z;
			};
		}
		int i = AmassadoDoAviao.indice(p.secao().papel(), local, forma);
		return i <= 0 ? a : Amassado.com(a, local, i);
	}

	/** O papel tem a ferrugem variável (g ± 1 em 30%: os tonéis, as asas e os motores; o plano, 4.1)? */
	private static boolean variavel(Papel p) {
		return p == Papel.TONEL || p == Papel.TONEL_ASA || p == Papel.ASA_INT || p == Papel.ASA_EXT || p == Papel.MOTOR;
	}

	/**
	 * O ACABAMENTO de cada seção (a pintura do esquema pelo papel, a ferrugem e o vidro dela, as rodas, os amassados de parado, a porta
	 * 1E aberta ou caída e o escorregador), antes do que a cena muda. No fogo, a cor e a cor 2 desbotadas pelo calor.
	 */
	static Function<Montagem.Parte, Montagem.Acabamento> acabamento(Ficha fi) {
		return p -> {
			Papel papel = p.secao().papel();
			SplittableRandom q = new SplittableRandom(Povoados.mistura(fi.semente ^ (p.ordem() + 1L) * 0x632BE59BD9B4E019L));
			double u = q.nextDouble();
			boolean mais = q.nextBoolean();
			double uv = q.nextDouble();
			int outro = PinturasDeAviao.vidro(fi.grau, q);
			int ferr = fi.ferrugem;
			if (ferr >= 1 && ferr <= 3 && variavel(papel) && u < 0.30) {
				ferr = Math.max(1, Math.min(3, ferr + (mais ? 1 : -1)));
			}
			int vid = papel == Papel.TONEL && uv >= 0.60 && !fi.fogo ? outro : fi.vidro;
			int cor;
			int cor2;
			int variante;
			if (fi.particular != null) {
				cor = fi.cores[0];
				cor2 = fi.cores[1];
				variante = Intermunicipais.varianteDaParte(fi.particular, papel, q);
			} else {
				PinturasDeAviao.Pintura t = PinturasDeAviao.daSecao(fi.esquema, fi.cores, papel);
				cor = t.cor();
				cor2 = t.cor2();
				variante = t.variante();
			}
			cor = fi.fogo ? PinturasDeAviao.queimada(cor) : cor;
			cor2 = cor2 < 0 ? -1 : fi.fogo ? PinturasDeAviao.queimada(cor2) : cor2;
			int aberta = -1;
			int faltando = -1;
			int extras = 0;
			if (fi.parteDaPorta != null && p.ordem() == fi.parteDaPorta.ordem()) {
				// a porta da família (a do nariz nos jatos; parteDaPorta), no lado dela
				if (fi.portaCaida) {
					faltando = fi.ladoDaPorta;
				} else if (fi.portaAberta) {
					aberta = fi.ladoDaPorta;
					extras |= fi.escorregador ? p.tipo().bit("escorregador") : 0;
				}
			}
			int am = fi.amassados.getOrDefault(p.ordem(), 0);
			if (fi.variacoes != null) {
				// o intermunicipal: as formas dele (a hélice torta ou o capô arrancado, a lona rasgada) mandam na zona delas, os acessórios
				// dele (a hélice, a polaina, os tanques, a escada) somam, e a porta dele (a do pequeno, a de trás do turbo-hélice) manda
				Montagem.Acabamento v = fi.variacoes.apply(p);
				for (Amassado.Zona z : Amassado.Zona.values()) {
					int forma = Amassado.forma(v.amassado(), z);
					am = forma != 0 ? Amassado.com(am, z, forma) : am;
				}
				extras |= v.extrasMais();
				if (v.portaAberta() >= 0 || v.portaFaltando() >= 0) {
					aberta = v.portaAberta();
					faltando = v.portaFaltando();
				}
			}
			if (fi.esmagado && (papel == Papel.TONEL || papel == Papel.TONEL_ASA || papel == Papel.NARIZ)) {
				am = com(am, p, Amassado.Zona.TETO, "afundado");
			}
			if (fi.esmagado && papel == Papel.DERIVA) {
				am = com(am, p, Amassado.Zona.TETO, "topo_partido");
			}
			return new Montagem.Acabamento(cor, cor2, variante, ferr, vid, fi.rodas, am, aberta, faltando, extras, 0);
		};
	}

	/**
	 * O acabamento COERENTE (Intermunicipais.coerente, em toda família: o que a cena mexe não deixa um acessório sem a peça de que ele
	 * depende; a polaina sai com o trem inteiro, a hélice do teco-teco com o capô arrancado). Quem monta um grupo nas cenas passa por aqui
	 * depois da última mudança (⛑ 08/10/2026, a integração do M4A2; nos aviões de linha nada muda: eles não têm esses acessórios).
	 */
	static Function<Montagem.Parte, Montagem.Acabamento> coerente(Function<Montagem.Parte, Montagem.Acabamento> ac) {
		return p -> Intermunicipais.coerente(p, ac.apply(p));
	}

	/** Os bits dos acessórios pelo nome (os que o tipo não tem: 0). */
	static int bits(TipoDeCarro t, String... nomes) {
		int b = 0;
		for (String n : nomes) {
			b |= t.bit(n);
		}
		return b;
	}

	// ================================================================================================ as medidas

	/** O z (px, no espaço do avião) da ponta do nariz: a ponta da frente da fuselagem. */
	static double pontaDoNariz(FamiliaDeAviao f, int n) {
		double z = 0;
		for (FamiliaDeAviao.Secao s : f.secoes(n)) {
			if (s.papel().daFuselagem()) {
				TipoDeCarro t = s.tipo() != null ? s.tipo() : f.toneis().get(0);
				z = Math.min(z, s.z() - t.comprimento / 2.0);
			}
		}
		return z;
	}

	/** O meio comprimento do avião (blocos): da ponta do nariz ao fim da cauda (ou da deriva), a metade. */
	static double meioComprimento(FamiliaDeAviao f, int n) {
		double z0 = Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		for (FamiliaDeAviao.Secao s : f.secoes(n)) {
			TipoDeCarro t = s.tipo() != null ? s.tipo() : f.toneis().get(0);
			z0 = Math.min(z0, s.z() - t.comprimento / 2.0);
			z1 = Math.max(z1, s.z() + t.comprimento / 2.0);
		}
		return (z1 - z0) / 32.0;
	}

	/** A meia envergadura (blocos): o |x| mais longe das seções, com a largura delas. */
	static double meiaEnvergadura(FamiliaDeAviao f, int n) {
		double x = 0;
		for (FamiliaDeAviao.Secao s : f.secoes(n)) {
			TipoDeCarro t = s.tipo() != null ? s.tipo() : f.toneis().get(0);
			x = Math.max(x, Math.abs(s.x()) + t.largura / 2.0);
		}
		return x / 16.0;
	}

	/**
	 * Os apoios das rodas do avião de rodas: os 3 da família (FamiliaDeAviao.apoiosDeRodas: a roda do nariz, ou a da cauda na bequilha, e
	 * as principais). ⛑ 08/10/2026, a integração do M4A2: eram os apoios com o y no chão do D0 (y < 0,5), e a bequilha do teco-teco (a
	 * roda da cauda a 16,4 px) ficava com 2: a pose pelos 3 apoios lia o terceiro fora da lista (o AvioesTest caía no @BeforeAll).
	 */
	static List<String> apoiosDasRodas(FamiliaDeAviao f, int n) {
		return f.apoiosDeRodas(n);
	}

	// ================================================================================================ o lugar

	/**
	 * Os passos ao longo do eixo do lugar (blocos) que o avião tenta, um depois do outro, fora da posição: o avião parou em algum ponto da
	 * taxiway, da pista ou da terra (as dunas, o pátio ao lado, as luzes de borda; a crítica do M4A2, 6). Proposta do agente.
	 */
	static final double[] AO_LONGO_DO_LUGAR = {0, 12, -12, 24, -24};
	/** Os do acidente (ao longo do caminho): o tonel da asa fica perto do centro do fogo da planta (a até 12: a crítica, 8). */
	static final double[] AO_LONGO_DO_ACIDENTE = {0, 4, -4, 8, -8};
	/** As vezes que o destroçado tenta o campo de novo (os sorteios do campo mudam a cada vez). */
	static final int VEZES_DO_DESTROCADO = 3;

	/**
	 * Põe o avião da ficha no lugar (o meio de referência do avião em (x, z), no rumo), pelo grau dele. Na posição ('patio') o lugar é exato
	 * (o nariz na parada); fora dela, o avião anda ao longo do eixo (AO_LONGO_DO_LUGAR) até caber.
	 */
	static boolean porNoLugar(Mesa m, Ficha fi, double x, double z, float rumo, Predio hangar, boolean patio) {
		Contexto ctx = new Contexto(hangar, hangar != null && m.volumes != null ? m.volumes.apply(hangar) : null, patio);
		double[] f = Trens.frente(rumo);
		for (double a : patio || hangar != null ? new double[] {0} : AO_LONGO_DO_LUGAR) {
			double px = x + f[0] * a;
			double pz = z + f[1] * a;
			boolean posto = switch (fi.grau) {
				case 0 -> inteiro(m, fi, px, pz, rumo, ctx);
				case 1 -> avariado(m, fi, px, pz, rumo, ctx);
				case 2 -> partido(m, fi, px, pz, rumo, f, ctx);
				default -> {
					double comp = 50 + 70 * fi.q.nextDouble();
					yield destrocado(m, fi, px - f[0] * comp * 0.6, pz - f[1] * comp * 0.6, f[0], f[1], comp, null, ctx, "destrocado");
				}
			};
			if (posto) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O ACIDENTE da planta: a saída (o D1 ou o D2 parado no fim do caminho, o tonel da asa no centro do fogo), a queda (o D3 ao longo do
	 * caminho) e o da pista (o D2 com o grupo do tonel da asa no centro do fogo, ou o D3 ao longo do caminho). O D1 e o D2 andam um pouco
	 * ao longo do caminho (AO_LONGO_DO_ACIDENTE) até caber; o D3 tenta o campo VEZES_DO_DESTROCADO vezes.
	 */
	static boolean porNoAcidente(Mesa m, Ficha fi, PlantaDoAeroporto.Acidente a) {
		Contexto ctx = Contexto.FORA;
		float rumo = Trens.rumo(a.dx(), a.dz());
		double[] f = {a.dx(), a.dz()};
		if (fi.grau >= 3) {
			for (int v = 0; v < VEZES_DO_DESTROCADO; v++) {
				if (destrocado(m, fi, a.x(), a.z(), a.dx(), a.dz(), a.comprimento(), new double[] {a.fogoX(), a.fogoZ()}, ctx, "destrocado")) {
					return true;
				}
			}
			return false;
		}
		for (double d : AO_LONGO_DO_ACIDENTE) {
			double x = a.fogoX() + f[0] * d;
			double z = a.fogoZ() + f[1] * d;
			if (fi.grau == 1 ? avariado(m, fi, x, z, rumo, ctx) : partido(m, fi, x, z, rumo, f, ctx)) {
				return true;
			}
		}
		return false;
	}

	/** O D3 "ATINGIDO": a fileira de crateras pegou o avião; as seções espalhadas em volta da cratera (VEZES_DO_DESTROCADO vezes). */
	static boolean porAtingido(Mesa m, Ficha fi, PlantaDoAeroporto.Cratera c, PlantaDoAeroporto.Lugar l) {
		for (int v = 0; v < VEZES_DO_DESTROCADO; v++) {
			if (destrocado(m, fi, c.x(), c.z(), 0, 0, c.raio(), null, Contexto.FORA, "atingido")) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O HANGAR: o avião dentro (o meio no lugar da planta, o nariz para o portão), ou meio para fora pelo portão aberto (o desenho deixa:
	 * o Volume), nas vagas dos pequenos lado a lado; o esmagado com os escombros do teto.
	 */
	static boolean porNoHangar(Mesa m, Ficha fi, PlantaDoAeroporto.Lugar l, Predio hangar, Volume v, int k, int vezes) {
		Contexto ctx = new Contexto(hangar, v, false);
		double[] f = Trens.frente(l.rumo());
		double[] d = Trens.direita(f);
		double largura = Math.min(hangar.largura(), hangar.profundidade());
		double lado = vezes > 1 ? (k - (vezes - 1) / 2.0) * (largura - 4) / vezes : 0;
		double meio = meioComprimento(fi.f, fi.n);
		for (double adiante : new double[] {0, meio * 0.35, meio * 0.7, -meio * 0.2}) {
			double x = l.x() + f[0] * adiante + d[0] * lado;
			double z = l.z() + f[1] * adiante + d[1] * lado;
			boolean posto = switch (fi.grau) {
				case 0 -> inteiro(m, fi, x, z, (float) l.rumo(), ctx);
				case 1 -> avariado(m, fi, x, z, (float) l.rumo(), ctx);
				default -> partido(m, fi, x, z, (float) l.rumo(), f, ctx) || avariado(m, fi, x, z, (float) l.rumo(), ctx);
			};
			if (posto) {
				return true;
			}
		}
		return false;
	}

	// ============================================================================================ o avião de rodas

	/** Os pontos que a pose usa (px, no espaço do avião): os apoios da família (com o 'baixar') e as guardas sem repetir ("caixa N"). */
	static Map<String, double[]> pontos(FamiliaDeAviao f, int n, List<String> apoios, double[] baixar, List<double[]> guardas) {
		Map<String, double[]> p = new LinkedHashMap<>();
		for (FamiliaDeAviao.Apoio a : f.apoios(n)) {
			int i = apoios.indexOf(a.nome());
			double sobe = baixar != null && i >= 0 && i < baixar.length ? baixar[i] : 0;
			p.put(a.nome(), new double[] {a.x(), a.y() + sobe, a.z()});
		}
		guardas(p, guardas);
		return p;
	}

	/** As guardas no mapa ("caixa N", sem repetir o mesmo ponto: a mesma regra do PoseNosApoios). */
	static void guardas(Map<String, double[]> p, List<double[]> guardas) {
		Set<String> vistos = new HashSet<>();
		int n = 0;
		for (double[] g : guardas) {
			String chave = Math.round(g[0] * 100) + "/" + Math.round(g[1] * 100) + "/" + Math.round(g[2] * 100);
			if (vistos.add(chave)) {
				p.put("caixa " + n++, g.clone());
			}
		}
	}

	/**
	 * Os apoios da pose no mundo ({x, y, z, o vão até o chão}), se todos encostam (VAO_DO_APOIO) no chão firme (ChaoDosAvioes.firme: as
	 * duas hipóteses de bioma iguais, sem mobília), numa coluna permitida (no hangar, no piso dele) e nada entrou no chão; senão, null.
	 */
	static List<double[]> apoiosNoChao(Mesa m, PoseNosApoios.Resultado r, Map<String, double[]> pontos, Contexto ctx) {
		if (r == null || r.folgaDosOutros() < -DENTRO_DO_CHAO || r.vao() > VAO_DO_APOIO) {
			return null;
		}
		List<double[]> saida = new ArrayList<>();
		for (String nome : r.apoios()) {
			double[] p = pontos.get(nome);
			if (p == null) {
				return null;
			}
			double[] w = r.pose().noMundo(p[0], p[1], p[2]);
			int x = (int) Math.floor(w[0]);
			int z = (int) Math.floor(w[2]);
			if (!firmeAqui(m, x, z, ctx)) {
				return null;
			}
			saida.add(new double[] {w[0], w[1], w[2], w[1] - chao(m, ctx).altura(x, z)});
		}
		return saida;
	}

	/** A coluna serve de apoio: firme, permitida e, no hangar, com o piso de pé. */
	static boolean firmeAqui(Mesa m, int x, int z, Contexto ctx) {
		if (chao(m, ctx).proibida(x, z, ctx.hangar(), ctx.patio())) {
			return false;
		}
		if (ctx.hangar() != null && ctx.hangar().contem(x, z)) {
			return Avioes.pisoNoHangar(ctx.hangar(), ctx.volume(), x, z);
		}
		return chao(m, ctx).firme(x, z);
	}

	/** Os carros das partes na pose do grupo (Montagem.carro), as ordens e o meio do grupo. */
	static List<Carro> carros(Ficha fi, List<Montagem.Parte> partes, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> ac) {
		List<Carro> cs = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			cs.add(Montagem.carro(p, pose, ac.apply(p), fi.semente));
		}
		return cs;
	}

	static List<Integer> ordens(List<Montagem.Parte> partes) {
		return partes.stream().map(Montagem.Parte::ordem).toList();
	}

	/** Os deslizes do avião inteiro que não achou o bloco do meio de uma seção (de quarto em quarto de bloco, o mais perto primeiro). */
	static final double[][] DESLIZES = {{0, 0}, {0.25, 0}, {-0.25, 0}, {0, 0.25}, {0, -0.25}, {0.5, 0}, {-0.5, 0}, {0, 0.5}, {0, -0.5}};

	/** O D0: o avião inteiro, de rodas. */
	static boolean inteiro(Mesa m, Ficha fi, double x, double z, float rumo, Contexto ctx) {
		Function<Montagem.Parte, Montagem.Acabamento> ac = acabamento(fi);
		List<String> apoios = apoiosDasRodas(fi.f, fi.n);
		double[] baixar = fi.rodas == 1 ? new double[] {MURCHO, MURCHO, MURCHO} : null;
		return deRodas(m, fi, fi.partes, ac, apoios, List.of(), baixar, x, z, rumo, ctx, "inteiro", null);
	}

	/**
	 * O avião de rodas (ou de pé nos apoios pedidos) na pose dos 3 apoios: as partes, o acabamento, os apoios e os ausentes. 'extra':
	 * o que vai junto no lote (o motor caído), ou null. Tenta os DESLIZES; com o avião posto, o que a cena acrescenta (a porta caída, o
	 * caminhão-tanque, as peças do D1, o fogo).
	 */
	static boolean deRodas(Mesa m, Ficha fi, List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> ac, List<String> apoios,
			List<String> ausentes, double[] baixar, double x, double z, float rumo, Contexto ctx, String jeito, Montagem.Parte motorCaido) {
		return deRodas(m, fi, partes, ac, apoios, ausentes, baixar, x, z, rumo, ctx, jeito, motorCaido, PoseNosApoios.Faixa.PARADO);
	}

	/**
	 * O mesmo, na faixa de ângulos dada (o CAPOTADO dos pequenos: de rodas para cima). O acabamento passa pelo coerente; a ESCADA
	 * EMBUTIDA do jato regional liga na pose final (escadaEmbutida), e o que desce ao chão sem a caixa da colisão (o escorregador e a
	 * escada embutida) entra no lote como a caixa livre dele (semCaixa: nada se põe ali, nem os veículos do pátio).
	 */
	static boolean deRodas(Mesa m, Ficha fi, List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> acDaCena, List<String> apoios,
			List<String> ausentes, double[] baixar, double x, double z, float rumo, Contexto ctx, String jeito, Montagem.Parte motorCaido,
			PoseNosApoios.Faixa faixa) {
		Function<Montagem.Parte, Montagem.Acabamento> ac = coerente(acDaCena);
		List<double[]> guardas = new ArrayList<>(PoseNosApoios.guardas(partes, ac));
		if (baixar != null) {
			// o pneu murcho: o apoio sobe 'baixar' no avião, e o fundo das caixas do trem (o pneu cheio da colisão) ficaria abaixo dele e
			// seguraria o avião 1,5 px acima do chão (o desenho do murcho no ar: o AvioesTest mediu); as guardas abaixo do apoio saem
			double sobe = 0;
			for (double b : baixar) {
				sobe = Math.max(sobe, b);
			}
			final double limite = sobe - 1e-6;
			guardas.removeIf(g -> g[1] < limite);
		}
		Map<String, double[]> pontos = pontos(fi.f, fi.n, apoios, baixar, guardas);
		for (double[] dl : DESLIZES) {
			PoseNosApoios.Resultado r = PoseNosApoios.resolver(fi.f, fi.n, apoios, ausentes, baixar, guardas, chao(m, ctx), x + dl[0], z + dl[1], rumo, faixa);
			List<double[]> noChao = apoiosNoChao(m, r, pontos, ctx);
			if (noChao == null) {
				m.recusa("apoio_fora_do_chao_firme");
				continue;
			}
			if (faixa != PoseNosApoios.Faixa.PARADO && !r.naFaixa()) {
				// o capotado que a troca dos apoios devolveu de rodas não é o jeito sorteado
				m.recusa("pose_fora_da_faixa");
				return false;
			}
			if ("sentado_na_cauda".equals(jeito) && (r.pose().inclinacao() < 5 || r.pose().inclinacao() > 15)) {
				m.recusa("cauda_inclinada_demais");
				return false;
			}
			// o desenho encosta no chão (a caixa da colisão fica abaixo dele em alguns pontos: o avião desce ou sobe até o desenho encostar),
			// e tudo o que encosta fica no chão firme, fora da mobília (a roda de lado numa luz de borda)
			Montagem.Pose pose = r.pose();
			double desce = descida(m, carros(fi, partes, pose, ac), ctx);
			if (Double.isNaN(desce)) {
				m.recusa("desenho_no_chao_mole");
				continue;
			}
			if (desce > VAO_DO_APOIO) {
				// o desenho fica abaixo dos apoios (o toco da perna quebrada mais baixo que a nacele): subir deixaria as rodas no ar
				m.recusa("desenho_abaixo_dos_apoios");
				continue;
			}
			if (Math.abs(desce) > 1e-4) {
				pose = new Montagem.Pose(pose.x(), pose.y() + desce, pose.z(), pose.rumo(), pose.inclinacao(), pose.rolagem());
				List<double[]> descidos = new ArrayList<>();
				for (double[] a : noChao) {
					descidos.add(new double[] {a[0], a[1] + desce, a[2], a[3] + desce});
				}
				noChao = descidos;
			}
			Function<Montagem.Parte, Montagem.Acabamento> acFinal = escadaEmbutida(m, fi, partes, ac, pose, ctx);
			Lote l = new Lote(chao(m, ctx));
			double[] centro = Montagem.centro(fi.f, fi.n, pose);
			List<Carro> cs = carros(fi, partes, pose, acFinal);
			l.grupo(cs, ordens(partes), centro);
			for (Carro c : cs) {
				CaixaAlta livre = semCaixa(c);
				if (livre != null) {
					l.semCaixa.add(livre);
				}
			}
			String motivo = Avioes.caber(m, l, 0, ctx);
			if (motivo != null) {
				// deslizar só ajuda o bloco do meio e a listra (as colunas da beira mudam com um quarto de bloco): o que encosta noutro avião
				// ou na mobília não muda
				if (!"sem_bloco_do_meio".equals(motivo) && !"listra".equals(motivo)) {
					return false;
				}
				continue;
			}
			if (motorCaido != null && !motorAoLado(m, l, fi, motorCaido, pose, ctx)) {
				continue;
			}
			double[] porta = fi.f.porta(fi.n);
			double[] soleira = pose.noMundo(porta[0], porta[1], porta[2]);
			double[] fr = Trens.frente(rumo);
			// o lado de fora da porta (a esquerda em toda família de hoje)
			double[] fora = porta[0] < 0 ? new double[] {fr[1], -fr[0]} : Trens.direita(fr);
			if (fi.portaCaida) {
				portaCaida(m, l, fi, soleira, fora, ctx);
			}
			if (fi.tanque) {
				tanque(m, l, fi, pose, ctx);
			}
			escombros(m, l, fi, 0, partes.size(), ctx);
			if (fi.grau == 1) {
				pecasPerto(m, l, fi, centro, meioComprimento(fi.f, fi.n), PECAS_D1, false, ctx);
			}
			fogo(l, fi, pose, ctx);
			Aviao a = resumo(m, fi, jeito, centro, rumo, soleira, fora, chao(m, ctx).altura(soleira[0], soleira[2]), noChao, portaAberta(fi, partes, acFinal));
			if (Avioes.por(m, l, a, ctx)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A porta da família (parteDaPorta: a da soleira do resumo, no lado dela) ficou aberta no acabamento final (aberta e não faltando)?
	 * ⛑ 09/10/2026, a revisão da integração do M4A2: era a do nariz, e no turbo-hélice a soleira é a de trás.
	 */
	static boolean portaAberta(Ficha fi, List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> ac) {
		for (Montagem.Parte p : partes) {
			if (fi.parteDaPorta != null && p.ordem() == fi.parteDaPorta.ordem()) {
				Montagem.Acabamento a = ac.apply(p);
				return a.portaAberta() == fi.ladoDaPorta && a.portaFaltando() != fi.ladoDaPorta;
			}
		}
		return false;
	}

	/**
	 * A ESCADA EMBUTIDA do jato regional (FamiliasNacionais.comEscada: em metade das portas 1E abertas, com o trem do nariz de pé, sem o
	 * escorregador e com o pé dela no chão da pose), na pose final do avião de rodas. O sorteio é o do sal da escada (Avioes.SAL_ESCADA:
	 * a mesma conta a cada deslize, sem gastar o dos destroços). Ela não tem caixa: liga só se o desenho do avião continua encostado no
	 * chão como estava (a descida com ela a menos de 1e-4: o pé dela não vira o ponto mais baixo do avião; o comEscada aceita o pé a até
	 * PE_NO_CHAO). Nas outras famílias, o acabamento como está. ⛑ 08/10/2026, a integração do M4A2: as cenas nunca ligavam a escada da
	 * parte c (o AvioesTest: em 187 jatos regionais de rodas com a porta aberta, 91 escadas). A caixa livre dela (semCaixa) não desce
	 * sobre o que já está na mesa nem na mobília (Avioes.livreEncosta): ali a escada fica recolhida (⛑ 09/10/2026, a revisão da
	 * integração: só o que vinha depois via a caixa livre).
	 */
	static Function<Montagem.Parte, Montagem.Acabamento> escadaEmbutida(Mesa m, Ficha fi, List<Montagem.Parte> partes,
			Function<Montagem.Parte, Montagem.Acabamento> ac, Montagem.Pose pose, Contexto ctx) {
		Montagem.Parte nariz = parte(partes, Papel.NARIZ, 0);
		if (nariz == null || nariz.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA) == 0) {
			return ac;
		}
		Montagem.Acabamento antes = ac.apply(nariz);
		SplittableRandom q = new SplittableRandom(Povoados.mistura(fi.semente ^ Avioes.SAL_ESCADA));
		Montagem.Acabamento comEscada = FamiliasNacionais.comEscada(nariz, antes, fi.n, pose, chao(m, ctx), q);
		if (comEscada == antes) {
			return ac;
		}
		Function<Montagem.Parte, Montagem.Acabamento> com = p -> p == nariz ? comEscada : ac.apply(p);
		double d = descida(m, carros(fi, partes, pose, com), ctx);
		if (Double.isNaN(d) || Math.abs(d) > 1e-4) {
			return ac;
		}
		CaixaAlta livre = semCaixa(Montagem.carro(nariz, pose, comEscada, fi.semente));
		return livre != null && Avioes.livreEncosta(m, livre) != null ? ac : com;
	}

	/**
	 * A CAIXA LIVRE do que desce ao chão sem a caixa da colisão (o escorregador da porta 1E e a escada embutida do jato regional): o
	 * retângulo dos cubos desenhados deles no rumo da seção, do chão ao alto deles, ou null. Nada se põe ali: nem as peças e os outros
	 * aviões (Avioes.encostaNaCaixa), nem os veículos do pátio (o NoAeroporto lê a caixa nas caixasDasPosicoes). ⛑ 08/10/2026, a
	 * integração do M4A2: o veículo do pátio e a peça solta podiam ficar dentro da lona e da escada (sem caixa, nada as via).
	 */
	static CaixaAlta semCaixa(Carro c) {
		int bits = 0;
		for (String n : SEM_CAIXA) {
			bits |= c.tipo().bit(n);
		}
		if ((c.extras() & bits) == 0) {
			return null;
		}
		double[] f = Trens.frente(c.rumo());
		double[] r = Trens.direita(f);
		double fMin = Double.MAX_VALUE;
		double fMax = -Double.MAX_VALUE;
		double rMin = Double.MAX_VALUE;
		double rMax = -Double.MAX_VALUE;
		double y0 = Double.MAX_VALUE;
		double y1 = -Double.MAX_VALUE;
		try {
			for (DesenhoDoModelo.Cubo k : DesenhoDoModelo.cubos(c.tipo())) {
				String e = k.extra();
				if (e == null || (c.tipo().bit(e.substring(6)) & bits) == 0 || !DesenhoDoModelo.desenhado(k, c)) {
					continue;
				}
				for (double[] p : k.cantos()) {
					double[] w = DesenhoDoModelo.noMundo(c, p);
					double pf = (w[0] - c.x()) * f[0] + (w[2] - c.z()) * f[1];
					double pr = (w[0] - c.x()) * r[0] + (w[2] - c.z()) * r[1];
					fMin = Math.min(fMin, pf);
					fMax = Math.max(fMax, pf);
					rMin = Math.min(rMin, pr);
					rMax = Math.max(rMax, pr);
					y0 = Math.min(y0, w[1]);
					y1 = Math.max(y1, w[1]);
				}
			}
		} catch (java.io.IOException | RuntimeException e) {
			return null;
		}
		if (fMin > fMax) {
			return null;
		}
		double cf = (fMin + fMax) / 2;
		double cr = (rMin + rMax) / 2;
		return new CaixaAlta(new Trens.Caixa(c.x() + f[0] * cf + r[0] * cr, c.z() + f[1] * cf + r[1] * cr, f[0], f[1], (fMax - fMin) / 2,
				(rMax - rMin) / 2), y0, y1);
	}

	/** Os acessórios que descem ao chão sem a caixa da colisão (o desenho sem a parede: semCaixa). */
	static final List<String> SEM_CAIXA = List.of("escorregador", FamiliasNacionais.ACESSORIO_DA_ESCADA);

	/**
	 * O resumo do avião (Avioes.Aviao), com os apoios no mundo e a porta 1E aberta (a do acabamento: aberta e não caída; o escorregador só
	 * vem com ela).
	 */
	static Aviao resumo(Mesa m, Ficha fi, String jeito, double[] centro, float rumo, double[] soleira, double[] fora, double chaoDaPorta,
			List<double[]> apoios, boolean portaAberta) {
		// o esmagado (o hangar desabado) leva o prefixo no jeito: a câmera e a contagem o acham
		return new Aviao(-1, fi.cena, fi.lugar, fi.f.id(), fi.n, fi.grau, fi.fogo, fi.esmagado ? "esmagado_" + jeito : jeito, fi.pintura(),
				fi.ferrugem, centro, rumo, soleira, portaAberta, fora, chaoDaPorta, apoios == null ? List.of() : List.copyOf(apoios), 0, 0);
	}

	/** O fogo da cena (não no acidente: o dele é da planta): o centro no tonel da asa, o raio pela envergadura (de 5 a 25). */
	static void fogo(Lote l, Ficha fi, Montagem.Pose pose, Contexto ctx) {
		if (!fi.fogo || fi.cena == Cena.ACIDENTE) {
			return;
		}
		double[] c = pose.noMundo(0, 30, 0);
		double raio = Math.max(5, Math.min(25, meiaEnvergadura(fi.f, fi.n) * (0.6 + 0.4 * fi.q.nextDouble())));
		l.fogo = new Avioes.Fogo(c[0], c[2], raio, fi.semente ^ 0xF060L, ctx.hangar(), -1);
	}

	// ============================================================================================ o D1

	/** O D1: o jeito sorteado (o que a família não tem passa para o seguinte); o que não cabe tenta os outros. */
	static boolean avariado(Mesa m, Ficha fi, double x, double z, float rumo, Contexto ctx) {
		double u = fi.q.nextDouble();
		boolean esquerda = fi.q.nextBoolean();
		boolean rachado = fi.q.nextBoolean();
		int primeiro = 0;
		double soma = 0;
		for (int i = 0; i < JEITOS_D1.length; i++) {
			soma += JEITOS_D1[i];
			if (u < soma) {
				primeiro = i;
				break;
			}
		}
		for (int t = 0; t < JEITOS_D1.length; t++) {
			int jeito = (primeiro + t) % JEITOS_D1.length;
			if (noJeito(m, fi, jeito, esquerda, rachado, x, z, rumo, ctx)) {
				return true;
			}
		}
		return false;
	}

	/** A parte do papel (a primeira; 'lado' -1 a esquerda, 1 a direita, 0 qualquer), ou null. */
	static Montagem.Parte parte(List<Montagem.Parte> partes, Papel papel, int lado) {
		for (Montagem.Parte p : partes) {
			if (p.secao().papel() == papel && (lado == 0 || p.secao().lado() == lado)) {
				return p;
			}
		}
		return null;
	}

	/**
	 * Um jeito do D1, se a família tem o que ele pede (os apoios, as partes e o trem de cada família: ⛑ 08/10/2026, a integração do
	 * M4A2, as cenas foram feitas para o jato_medio, e o trem dos pequenos é outro):
	 * <ul>
	 * <li>o NARIZ NO CHÃO pede o trem do nariz na frente (a bequilha não tem: a "roda_nariz" dela é a da cauda) e o "trem_quebrado" no
	 * nariz (no triciclo do teco-teco, o trem todo fica na cabine, e o quebrado é a perna do nariz);</li>
	 * <li>a PERNA QUEBRADA é o "trem_quebrado_e" ou o "_d" do tonel da asa (o jato, o turbo-hélice e o bimotor); na bequilha, o
	 * "trem_quebrado" da cabine, só a esquerda (o cavalo-de-pau: Intermunicipais.quebraAPernaEsquerdaNaCabine); o triciclo não tem;</li>
	 * <li>SENTADO NA CAUDA pede o trem do nariz na frente (a bequilha já fica de nariz para cima nas rodas);</li>
	 * <li>o MOTOR CAÍDO pede um motor do lado (o teco-teco não tem).</li>
	 * </ul>
	 */
	static boolean noJeito(Mesa m, Ficha fi, int jeito, boolean esquerda, boolean rachado, double x, double z, float rumo, Contexto ctx) {
		Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
		FamiliaDeAviao f = fi.f;
		int n = fi.n;
		List<String> rodas = apoiosDasRodas(f, n);
		boolean bequilha = f.deBequilha(n);
		double[] baixar = fi.rodas == 1 ? new double[] {MURCHO, MURCHO, MURCHO} : null;
		Montagem.Parte nariz = parte(fi.partes, Papel.NARIZ, 0);
		Montagem.Parte asa = parte(fi.partes, Papel.TONEL_ASA, 0);
		switch (jeito) {
			case 0 -> {
				// o nariz no chão: o trem do nariz quebrado, o radome e as rodas principais
				if (bequilha || nariz == null || nariz.tipo().bit("trem_quebrado") == 0 || f.apoio(n, "radome") == null) {
					return false;
				}
				Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
					Montagem.Acabamento a = base.apply(p);
					if (p == nariz) {
						a = a.comExtras(bits(p.tipo(), "trem_quebrado"), bits(p.tipo(), "trem"));
						a = a.comAmassado(rachado ? com(a.amassado(), p, Amassado.Zona.FRENTE, "radome_rachado") : a.amassado());
					}
					return a;
				};
				double[] b = fi.rodas == 1 ? new double[] {0, MURCHO, MURCHO} : null;
				return deRodas(m, fi, fi.partes, ac, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), b, x, z, rumo, ctx,
						NOMES_D1[0], null);
			}
			case 1 -> {
				// uma perna principal quebrada: a asa (a nacele ou a ponta) desce daquele lado; a perna é a do tonel da asa, ou, na bequilha, a
				// mola esquerda da cabine
				boolean naCabine = Intermunicipais.quebraAPernaEsquerdaNaCabine(f, n) && nariz != null && nariz.tipo().bit("trem_quebrado") != 0;
				String lado = naCabine || esquerda ? "e" : "d";
				String outro = lado.equals("e") ? "d" : "e";
				Montagem.Parte quebra = naCabine ? nariz : asa;
				String inteira = naCabine ? "trem" : "trem_" + lado;
				String quebrada = naCabine ? "trem_quebrado" : "trem_quebrado_" + lado;
				if (quebra == null || quebra.tipo().bit(quebrada) == 0) {
					return false;
				}
				String desce = f.apoio(n, "nacele_" + lado) != null ? "nacele_" + lado : "ponta_" + lado;
				if (f.apoio(n, desce) == null) {
					return false;
				}
				Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
					Montagem.Acabamento a = base.apply(p);
					if (p == quebra) {
						a = a.comExtras(bits(p.tipo(), quebrada), bits(p.tipo(), inteira));
					}
					return a;
				};
				double[] b = fi.rodas == 1 ? new double[] {MURCHO, MURCHO, 0} : null;
				return deRodas(m, fi, fi.partes, ac, List.of("roda_nariz", "principal_" + outro, desce), List.of("principal_" + lado), b, x, z, rumo,
						ctx, NOMES_D1[1], null);
			}
			case 2 -> {
				// sentado na cauda: as rodas principais e o cone de cauda (o nariz para cima, de 5 a 15 graus)
				if (bequilha || f.apoio(n, "cone_cauda") == null) {
					return false;
				}
				Montagem.Parte cauda = parte(fi.partes, Papel.CAUDA, 0);
				Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
					Montagem.Acabamento a = base.apply(p);
					if (p == cauda && rachado) {
						a = a.comAmassado(com(a.amassado(), p, Amassado.Zona.TRASEIRA, "toque_de_cauda"));
					}
					return a;
				};
				double[] b = fi.rodas == 1 ? new double[] {MURCHO, MURCHO, 0} : null;
				return deRodas(m, fi, fi.partes, ac, List.of("principal_e", "principal_d", "cone_cauda"), List.of(), b, x, z, rumo, ctx, NOMES_D1[2],
						null);
			}
			default -> {
				// o motor caído ao lado da asa: o avião de rodas sem ele, e ele no chão
				Montagem.Parte motor = parte(fi.partes, Papel.MOTOR, esquerda ? -1 : 1);
				if (motor == null) {
					return false;
				}
				List<Montagem.Parte> resto = new ArrayList<>(fi.partes);
				resto.remove(motor);
				return deRodas(m, fi, resto, base, rodas, List.of(), baixar, x, z, rumo, ctx, NOMES_D1[3], motor);
			}
		}
	}

	/** O motor caído: no chão, à frente e para fora da asa, torto, o pilone torto e a carenagem aberta. */
	static boolean motorAoLado(Mesa m, Lote l, Ficha fi, Montagem.Parte motor, Montagem.Pose pose, Contexto ctx) {
		Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
		Montagem.Acabamento a = base.apply(motor);
		int am = com(a.amassado(), motor, Amassado.Zona.TETO, "pilone_torto");
		am = com(am, motor, Amassado.Zona.LADO_E, "carenagem_aberta");
		a = a.comAmassado(motor.tipo().filtrar(am));
		FamiliaDeAviao.Secao s = motor.secao();
		double fora = Math.signum(s.x()) * (24 + 48 * fi.q.nextDouble());
		double frente = -(40 + 60 * fi.q.nextDouble());
		double[] w = pose.noMundo(s.x() + fora, 0, s.z() + frente);
		float rumo = (float) (pose.rumo() + (fi.q.nextDouble() - 0.5) * 70);
		float rol = (float) ((fi.q.nextDouble() - 0.5) * 30);
		return secaoSolta(m, l, fi, motor, a, rumo, -4, rol, w[0], w[2], 12, ctx);
	}

	// ============================================================================================ as peças

	/** As peças da cena: o tipo e o jeito de cada uma (a rolagem, as rodas, os acessórios, a cor). */
	record Pedido(TipoDeCarro tipo, float rolagem, int rodas, int extras, int cor) {
	}

	/**
	 * As peças soltas são de avião de linha (a roda de 1,1 m, a perna, a porta com o escorregador, as poltronas de 3, o contêiner, o painel
	 * de 2,5 m): os pequenos (as PEQUENAS: o teco-teco e o bimotor) ficam sem elas, só com os miúdos e as seções deles (⛑ 08/10/2026, a
	 * integração do M4A2; proposta do agente). O sorteio das peças sai do mesmo jeito (a sequência não muda).
	 */
	static boolean semPecas(Ficha fi) {
		return Avioes.PEQUENAS.contains(fi.f.id());
	}

	/**
	 * A RODA DE AVIÃO E A PERNA DE UM EIXO DEITADAS (a atualização de variação, 17/10/2026, a frente 1V; o padrão da pergunta 3 do plano: "deitada
	 * como a do carro; o trem de 4 rodas pode ficar de pé"; a ressalva do dono de 16/10/2026, a roda a 90 graus do chão): a roda solta e a
	 * perna do trem de pouso de um eixo, que ficavam de pé em 35% e em 25% dos destroços, deitam para o lado que o dado de antes dava (os
	 * dados são os mesmos: nada mais anda); o truque de 4 rodas (a perna larga) fica como estava. Só os testes da prova ligam isto: com ele, a
	 * rolagem de antes volta, e o AvioesDeAntesTest e o QuedasTest reproduzem os números de antes (a prova do limite, o plano §10).
	 */
	static boolean rodaDePeDeAntes;

	/** Uma peça sorteada ('perto': as do D1, a roda, a porta e o painel; senão, do destroço). */
	static Pedido pedido(Ficha fi, SplittableRandom q, boolean perto, boolean largo) {
		double u = q.nextDouble();
		double ur = q.nextDouble();
		double uo = q.nextDouble();
		int rodas = q.nextDouble() < 0.35 ? 0 : q.nextDouble() < 0.5 ? 1 : 2;
		boolean escorregador = q.nextDouble() < 0.3;
		int corPoltrona = Pinturas.tom(CORES_DAS_POLTRONAS[q.nextInt(CORES_DAS_POLTRONAS.length)], q);
		int corDoCorpo = fi.fogo ? PinturasDeAviao.queimada(fi.cores[0]) : fi.cores[0];
		int aluminio = Pinturas.tom(PinturasDeAviao.ALUMINIO, q);
		TipoDeCarro t;
		if (perto) {
			t = u < 0.4 ? TipoDeCarro.PECA_RODA : u < 0.7 ? TipoDeCarro.PECA_PORTA : TipoDeCarro.PECA_PAINEL;
		} else {
			t = u < 0.22 ? TipoDeCarro.PECA_RODA : u < 0.30 ? (largo ? TipoDeCarro.PECA_PERNA_LARGA : TipoDeCarro.PECA_PERNA)
					: u < 0.52 ? TipoDeCarro.PECA_POLTRONAS : u < 0.64 ? TipoDeCarro.PECA_CONTEINER : u < 0.92 ? TipoDeCarro.PECA_PAINEL
							: TipoDeCarro.PECA_PORTA;
		}
		return switch (t) {
			case PECA_RODA -> new Pedido(t, ur < 0.35 && rodaDePeDeAntes ? 0 : uo < 0.5 ? 90 : -90, rodas, 0, aluminio);
			case PECA_PERNA -> new Pedido(t, ur < 0.25 && rodaDePeDeAntes ? 0 : uo < 0.5 ? 90 : -90, ur < 0.25 ? 0 : rodas, 0, aluminio);
			case PECA_PERNA_LARGA -> new Pedido(t, ur < 0.6 ? 0 : uo < 0.5 ? 90 : -90, rodas, 0, aluminio);
			case PECA_POLTRONAS -> new Pedido(t, ur < 0.35 ? 0 : ur < 0.65 ? 90 : ur < 0.85 ? -90 : 180, 0, 0, corPoltrona);
			case PECA_CONTEINER -> new Pedido(t, ur < 0.55 ? 0 : ur < 0.9 ? (uo < 0.5 ? 90 : -90) : 180, 0, 0, aluminio);
			case PECA_PAINEL -> new Pedido(t, ur < 0.75 ? 0 : 180, 0, 0, corDoCorpo);
			case PECA_PORTA -> new Pedido(t, 0, 0, escorregador ? t.bit("escorregador") : 0, corDoCorpo);
			default -> new Pedido(t, ur < 0.8 ? 0 : 180, 0, 0, Pinturas.tom(CORES_DO_ESCOMBRO[q.nextInt(CORES_DO_ESCOMBRO.length)], q));
		};
	}

	/** A ferrugem de uma peça do avião: a do parado (1 a 3), o destroço (o D2 e o D3) ou o queimado (perto do fogo). */
	static int ferrugemDaPeca(Ficha fi, boolean queimada) {
		if (queimada) {
			return PinturasDeAviao.QUEIMADO;
		}
		return fi.grau >= 2 ? PinturasDeAviao.DESTROCO : Math.max(1, Math.min(3, fi.ferrugem));
	}

	/**
	 * Uma PEÇA no chão em (x, z): a pose dela (o rumo, a rolagem: Postura assenta), apoiada pelas amostras da caixa (a base de cada uma
	 * pelo corte da colisão: a mais alta encosta, o vão até VAO_DA_PECA), o chão de quem encosta firme, e a coluna do meio com a célula
	 * (desliza até meio bloco). Entra no lote se cabe. 'chaoFixo': o chão dado (a peça em cima do avião), ou NaN. Na queda na metrópole
	 * (Mesa.pecaApoiada, 11/10/2026), também o centro de massa em cima do que encosta (apoiadaNoChao).
	 */
	static boolean peca(Mesa m, Lote l, TipoDeCarro t, double x, double z, float rumo, float rol, int rodas, int extras, int cor, int ferrugem,
			long semente, Contexto ctx, double chaoFixo) {
		return peca(m, l, t, x, z, rumo, rol, rodas, extras, cor, ferrugem, semente, ctx, chaoFixo, false);
	}

	/** O mesmo; 'encosta': a peça pode encostar nos objetos do lote (o escombro deitado em cima do avião esmagado; as células, não). */
	static boolean peca(Mesa m, Lote l, TipoDeCarro t, double x, double z, float rumo, float rol, int rodas, int extras, int cor, int ferrugem,
			long semente, Contexto ctx, double chaoFixo, boolean encosta) {
		for (double[] dl : NoAeroporto.DESLIZES) {
			Carro c = new Carro(t, x + dl[0], z + dl[1], 0, rumo, 0, rol, Postura.Apoio.CHAO, cor, -1, ferrugem, 0, rodas, -1, -1, 0, extras, 0, semente);
			double chao = Double.isNaN(chaoFixo) ? peloDesenho(m, desenho(c), c.x(), c.z(), 0, ctx) : chaoFixo;
			if (Double.isNaN(chao)) {
				continue;
			}
			Carro posta = c.comChao(chao);
			if (!encosta && Avioes.encostaNaCaixa(m, l, CaixaAlta.de(posta))) {
				continue;
			}
			if (!Pegada.temMeio(posta)) {
				continue;
			}
			if (m.pecaApoiada && Double.isNaN(chaoFixo) && !apoiadaNoChao(m, posta, ctx)) {
				// a peça encostada só na beira de um degrau (a laje de meio bloco, o greide), com o centro de massa no ar: até VAO_DA_PECA
				// acima do de baixo (a queda na metrópole: Mesa.pecaApoiada)
				m.recusa("peca_sem_apoio_no_chao");
				continue;
			}
			int ini = l.tamanho();
			l.peca(posta);
			if (encosta) {
				l.encostados.add(ini);
			}
			if (Avioes.cabem(m, l, ini, ctx)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O ASSENTO PELO DESENHO (o que o jogador vê; a caixa da colisão é mais grossa que a peça fina, e a amostra da caixa deixava a beirada
	 * da peça de fora: o AvioesTest achou o painel dentro da duna): os pontos 'pts' do desenho ({x, y, z}, relativos a (wx, 0, wz): desenho),
	 * o mais baixo de cada coluna contra o chão dela (ChaoDosAvioes: o de cima das duas hipóteses). Devolve o y a somar para o mais alto
	 * deles encostar no chão (menos 'enterrada'), ou NaN se quem encosta (a até 0,06) não fica no chão firme, numa coluna permitida
	 * (firmeAqui), ou se debaixo da face de baixo (o meio bloco de baixo do desenho) o vão passa de VAO_DA_PECA.
	 */
	static double peloDesenho(Mesa m, double[] pts, double wx, double wz, double enterrada, Contexto ctx) {
		if (pts.length == 0) {
			return Double.NaN;
		}
		double baixo = Double.MAX_VALUE;
		double x0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;
		double z0 = Double.MAX_VALUE;
		double z1 = -Double.MAX_VALUE;
		for (int k = 0; k < pts.length; k += 3) {
			baixo = Math.min(baixo, pts[k + 1]);
			x0 = Math.min(x0, pts[k]);
			x1 = Math.max(x1, pts[k]);
			z0 = Math.min(z0, pts[k + 2]);
			z1 = Math.max(z1, pts[k + 2]);
		}
		// o ponto mais baixo do desenho em cada coluna (o chão é um por coluna: a conta é por coluna, não por ponto)
		int cx0 = (int) Math.floor(wx + x0);
		int cz0 = (int) Math.floor(wz + z0);
		int nx = (int) Math.floor(wx + x1) - cx0 + 1;
		int nz = (int) Math.floor(wz + z1) - cz0 + 1;
		double[] menor = new double[nx * nz];
		java.util.Arrays.fill(menor, Double.MAX_VALUE);
		for (int k = 0; k < pts.length; k += 3) {
			int i = ((int) Math.floor(wx + pts[k]) - cx0) * nz + (int) Math.floor(wz + pts[k + 2]) - cz0;
			menor[i] = Math.min(menor[i], pts[k + 1]);
		}
		double chao = -Double.MAX_VALUE;
		for (int i = 0; i < menor.length; i++) {
			if (menor[i] != Double.MAX_VALUE) {
				chao = Math.max(chao, chao(m, ctx).altura(cx0 + i / nz, cz0 + i % nz) - menor[i]);
			}
		}
		chao -= enterrada;
		for (int i = 0; i < menor.length; i++) {
			if (menor[i] == Double.MAX_VALUE) {
				continue;
			}
			int bx = cx0 + i / nz;
			int bz = cz0 + i % nz;
			double vao = chao + menor[i] - chao(m, ctx).altura(bx, bz);
			if (vao < 0.06 && !firmeAqui(m, bx, bz, ctx) || menor[i] < baixo + 0.5 && vao > VAO_DA_PECA) {
				return Double.NaN;
			}
		}
		return chao;
	}

	/**
	 * O y a somar à pose do GRUPO RÍGIDO (negativo: ele desce) para o desenho dele encostar no chão (peloDesenho, com os pontos no mundo):
	 * a pose dos apoios encosta as caixas da colisão, e a caixa fica abaixo do desenho em alguns pontos (a barriga do nariz, a espessura
	 * mínima das peças finas). NaN se o que encosta não fica no chão firme.
	 */
	static double descida(Mesa m, List<Carro> cs, Contexto ctx) {
		return peloDesenho(m, desenho(cs, true), 0, 0, 0, ctx);
	}

	/**
	 * As peças soltas perto do avião (o D1: de 1 a 3, a roda, a porta, o painel; 'quantos' {de, até}), a 3 a 10 blocos do meio, em
	 * volta, cada uma até 8 tentativas. Ficam as que cabem.
	 */
	static void pecasPerto(Mesa m, Lote l, Ficha fi, double[] centro, double meio, int[] quantos, boolean largo, Contexto ctx) {
		SplittableRandom q = new SplittableRandom(fi.q.nextLong());
		if (semPecas(fi)) {
			return;
		}
		int n = quantos[0] + q.nextInt(quantos[1] - quantos[0] + 1);
		for (int k = 0; k < n; k++) {
			Pedido p = pedido(fi, q, fi.grau <= 1, largo);
			long s = q.nextLong();
			double ang0 = q.nextDouble() * 2 * Math.PI;
			float rumo = (float) (q.nextDouble() * 360);
			for (int t = 0; t < 8; t++) {
				double ang = ang0 + t * 2.4;
				double r = meio * 0.6 + 3 + 7 * ((k + t * 0.37) % 1.0);
				double x = centro[0] + Math.cos(ang) * r;
				double z = centro[2] + Math.sin(ang) * r;
				if (peca(m, l, p.tipo(), x, z, rumo, p.rolagem(), p.rodas(), p.extras(), p.cor(), ferrugemDaPeca(fi, false), s, ctx, Double.NaN)) {
					break;
				}
			}
		}
	}

	/**
	 * Os ESCOMBROS do teto do hangar desabado (o esmagado: o plano, 5, de 2 a 4 por cima e em volta): os dois primeiros deitados em cima
	 * de uma seção do casco (o chão deles no alto da caixa dela, a célula de baixo deles acima da de cima do casco: encostam, sem dividir
	 * célula), os outros no piso em volta.
	 */
	static void escombros(Mesa m, Lote l, Ficha fi, int desde, int ate, Contexto ctx) {
		if (fi.escombros <= 0) {
			return;
		}
		Map<TipoDeCarro, Papel> papeis = new HashMap<>();
		for (Montagem.Parte p : fi.partes) {
			papeis.put(p.tipo(), p.secao().papel());
		}
		List<Integer> casco = new ArrayList<>();
		for (int k = desde; k < ate; k++) {
			Papel papel = papeis.get(l.carros.get(k).tipo());
			if (l.secao.get(k) && papel != null && (papel == Papel.TONEL || papel == Papel.TONEL_ASA || papel == Papel.NARIZ)) {
				casco.add(k);
			}
		}
		SplittableRandom q = new SplittableRandom(fi.q.nextLong());
		for (int e = 0; e < fi.escombros; e++) {
			long s = q.nextLong();
			float rumo = (float) (q.nextDouble() * 360);
			int cor = Pinturas.tom(CORES_DO_ESCOMBRO[q.nextInt(CORES_DO_ESCOMBRO.length)], q);
			int qual = q.nextInt(1 << 16);
			double ang = q.nextDouble() * 2 * Math.PI;
			double r = 4 + 6 * q.nextDouble();
			boolean virado = q.nextDouble() >= 0.8;
			if (e < 2 && !casco.isEmpty()) {
				int k = casco.get(qual % casco.size());
				Carro c = l.carros.get(k);
				// deitado no teto DESENHADO (o afundado fica abaixo da caixa), com a célula de baixo dele acima da de cima do casco (a regra
				// da Pegada); se isso o deixa mais de 0,1 acima do teto, ele vai para o piso
				double alto = l.caixas.get(k).y1();
				double topo = -Double.MAX_VALUE;
				double[] pts = desenho(c);
				for (int i = 0; i < pts.length; i += 3) {
					if (Math.hypot(pts[i], pts[i + 2]) < 1.5) {
						topo = Math.max(topo, c.chao() + pts[i + 1]);
					}
				}
				topo = topo == -Double.MAX_VALUE ? alto : topo;
				double chao = Math.max(topo, Math.ceil(alto - 0.05) - 0.5) + 0.01;
				if (chao - topo <= 0.1
						&& peca(m, l, TipoDeCarro.PECA_ESCOMBRO, c.x(), c.z(), rumo, 0, 0, 0, cor, PinturasDeAviao.DESTROCO, s, ctx, chao, true)) {
					continue;
				}
			}
			Carro c0 = l.carros.get(desde);
			peca(m, l, TipoDeCarro.PECA_ESCOMBRO, c0.x() + Math.cos(ang) * r, c0.z() + Math.sin(ang) * r, rumo, virado ? 180 : 0, 0, 0, cor,
					PinturasDeAviao.DESTROCO, s, ctx, Double.NaN);
		}
	}

	/**
	 * A porta caída ao pé da porta da família (o plano, 5: 8% das posições): deitada no chão, do lado de fora, a 1 a 2,5 blocos do casco;
	 * com o escorregador em 30% (só na família que o tem na porta: parteDaPorta).
	 */
	static void portaCaida(Mesa m, Lote l, Ficha fi, double[] soleira, double[] fora, Contexto ctx) {
		SplittableRandom q = new SplittableRandom(fi.q.nextLong());
		float rumo = (float) (q.nextDouble() * 360);
		boolean comEscorregador = q.nextDouble() < 0.3 && fi.parteDaPorta != null && fi.parteDaPorta.tipo().bit("escorregador") != 0;
		int extras = comEscorregador ? TipoDeCarro.PECA_PORTA.bit("escorregador") : 0;
		int cor = fi.cores[0];
		long s = q.nextLong();
		for (int t = 0; t < 6; t++) {
			double d = 1.2 + 0.4 * t;
			if (peca(m, l, TipoDeCarro.PECA_PORTA, soleira[0] + fora[0] * d, soleira[2] + fora[1] * d, rumo + 30 * t, 0, 0, extras, cor,
					ferrugemDaPeca(fi, false), s, ctx, Double.NaN)) {
				return;
			}
		}
	}

	/**
	 * O caminhão-tanque (o de hoje: CAMINHAO_TANQUE) na asa direita (o plano, 5: 8% das posições), se cabe: debaixo dela onde ela fica
	 * alta o bastante (a caixa com a altura a FOLGA da asa), senão parado ao lado da ponta (proposta do agente: o caminhão de 3 m não passa
	 * debaixo da asa do corredor único).
	 */
	static void tanque(Mesa m, Lote l, Ficha fi, Montagem.Pose pose, Contexto ctx) {
		SplittableRandom q = new SplittableRandom(fi.q.nextLong());
		long s = q.nextLong();
		boolean contra = q.nextBoolean();
		double meia = meiaEnvergadura(fi.f, fi.n) * 16;
		double[][] lugares = {{meia * 0.65, 70}, {meia * 0.8, 70}, {meia + 44, 30}, {meia + 60, 30}, {meia + 44, -10}, {meia + 80, 30}};
		for (double[] lg : lugares) {
			double[] w = pose.noMundo(lg[0], 0, lg[1]);
			float rumo = (float) ((pose.rumo() + (contra ? 180 : 0)) % 360);
			Carro c = NoAeroporto.veiculo(TipoDeCarro.CAMINHAO_TANQUE, s, w[0], w[2], 0, rumo, 0, 0);
			double chao = peloDesenho(m, desenho(c), c.x(), c.z(), 0, ctx);
			if (Double.isNaN(chao)) {
				continue;
			}
			c = c.comChao(chao);
			if (!Pegada.temMeio(c) || Avioes.encostaNaCaixa(m, l, CaixaAlta.de(c))) {
				continue;
			}
			int ini = l.tamanho();
			l.peca(c);
			if (Avioes.cabem(m, l, ini, ctx)) {
				return;
			}
		}
	}

	/** Os BLOCOS MIÚDOS (a mala e a chapa) em (x, z) de cada ponto: só no chão firme, na célula livre de cima dele. */
	static void miudos(Mesa m, Lote l, SplittableRandom q, List<double[]> pontos, Contexto ctx) {
		for (double[] p : pontos) {
			boolean chapa = q.nextDouble() < 0.55;
			int forma = q.nextInt(3);
			int cor = q.nextInt(4);
			int rumo = q.nextInt(4);
			int x = (int) Math.floor(p[0]);
			int z = (int) Math.floor(p[1]);
			int[] c = chao(m, ctx).coluna(x, z);
			if (c == null || c[0] != c[1] || !firmeAqui(m, x, z, ctx) || ctx.hangar() != null && ctx.hangar().contem(x, z)) {
				continue;
			}
			long cel = Montagem.chave(x, c[1] + 1, z);
			if (m.ocupadas.contains(cel) || l.tem(cel)) {
				continue;
			}
			l.miudos.add(new Avioes.Miudo(x, c[1] + 1, z, chapa, forma, cor, rumo, -1));
		}
	}

	// ============================================================================================ a seção solta

	/**
	 * Uma SEÇÃO SOLTA (do destroçado, o motor caído, a asa solta do partido): girada em volta do meio dela (rumo, inclinação, rolagem),
	 * ACOMODADA num chão plano (acomodadaDeitada: desde a revisão de 09/10/2026, o giro é só o começo da queda, e a seção tomba até o centro
	 * de massa ficar em cima do que encosta) e apoiada no ponto mais baixo do DESENHO dela (DesenhoDoModelo; ENTERRADA abaixo do chão)
	 * perto de (x, z): a primeira vez no lugar pedido, depois sorteada em volta, cada vez mais longe (até 'raio'). Quem encosta no chão fica
	 * no firme; o vão debaixo do que fica embaixo, até VAO_DA_PECA. Desde a terceira revisão de 09/10/2026, APOIADA NO CHÃO DE VERDADE
	 * (apoiadaNoChao): num degrau, encostada só na beira do de cima com o centro de massa no ar, ela tomba no chão do lugar
	 * (noChaoDoLugar); e, sem lugar em volta, ela tomba no chão de um dos lugares em que a pose do plano não coube pelo vão (deitada sobre
	 * o degrau), na ordem em que foram tentados, sem sortear de novo. Entra no lote (um grupo só dela) se cabe.
	 */
	static boolean secaoSolta(Mesa m, Lote l, Ficha fi, Montagem.Parte p, Montagem.Acabamento a, float rumo, float incl, float rol, double x, double z,
			double raio, Contexto ctx) {
		return secaoSolta(m, l, fi, p, a, rumo, incl, rol, x, z, raio, ctx, true);
	}

	/**
	 * A seção solta, acomodada ou não ('acomodar' falso: a pose pedida de propósito, como a da família de uma seção só, de nariz no chão
	 * ou capotada: solto).
	 */
	static boolean secaoSolta(Mesa m, Lote l, Ficha fi, Montagem.Parte p, Montagem.Acabamento a, float rumo, float incl, float rol, double x, double z,
			double raio, Contexto ctx, boolean acomodar) {
		FamiliaDeAviao.Secao s = p.secao();
		FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(s.papel(), s.tipo(), 0, 0, 0, s.rolagem(), s.lado(), s.viravel());
		Carro solta = Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), new Montagem.Pose(0, 0, 0, rumo, incl, rol),
				Intermunicipais.coerente(p, a), fi.semente);
		boolean noChao = acomodar && solta.tipo().aviao();
		FormaDaSolta forma = noChao ? forma(s.papel(), solta) : null;
		if (noChao) {
			solta = acomodadaDeitada(solta, forma);
			if (solta == null) {
				m.recusa("secao_solta_inclinada");
				return false;
			}
		}
		// a inclinação que o tombo no chão de verdade pode dar: a da forma (a deriva em T com o leme caído, tombada no plano além dela, até a
		// dela)
		double inclinavel = !noChao ? 0
				: forma == FormaDaSolta.EM_T ? Math.max(INCLINACAO_MAXIMA[forma.ordinal()], inclinacao(solta, forma)) + 1e-3
				: INCLINACAO_MAXIMA[forma.ordinal()] + 1e-3;
		double[] pts = desenho(solta);
		// os lugares em que a pose do plano não coube pelo desenho (o vão debaixo da face de baixo: um degrau; ou o chão mole)
		List<double[]> noVao = new ArrayList<>();
		int vezes = (int) Math.max(1, Math.ceil(raio / 0.6));
		for (int vez = 0; vez <= vezes; vez++) {
			double r = vez * 0.6;
			double ang = fi.q.nextDouble() * 2 * Math.PI;
			double wx = Montagem.quantizar(x + Math.cos(ang) * r);
			double wz = Montagem.quantizar(z + Math.sin(ang) * r);
			double chao = peloDesenho(m, pts, wx, wz, ENTERRADA, ctx);
			if (Double.isNaN(chao)) {
				noVao.add(new double[] {wx, wz});
				continue;
			}
			Carro posta = solta.comLugar(wx, wz, Montagem.quantizar(chao));
			if (noChao && !apoiadaNoChao(m, posta, ctx)) {
				// num degrau do chão de verdade (encostada na beira do de cima, o centro de massa no ar): tomba no chão do lugar
				posta = noChaoDoLugar(m, posta, forma, inclinavel, ctx, "secao_solta_no_degrau");
			}
			if (posta != null && cabeSolta(m, l, p, posta, ctx)) {
				return true;
			}
		}
		// sem lugar em volta: a seção tomba no chão de um dos lugares em que a pose do plano não coube (deitada sobre o degrau), na ordem em
		// que foram tentados, sem sortear de novo (os mesmos lugares: o chão deles já foi medido)
		for (int k = 0; noChao && k < noVao.size(); k++) {
			double[] w = noVao.get(k);
			Carro posta = noChaoDoLugar(m, solta.comLugar(w[0], w[1], 0), forma, inclinavel, ctx, "secao_solta_no_vao");
			if (posta != null && cabeSolta(m, l, p, posta, ctx)) {
				return true;
			}
		}
		m.recusa("secao_solta_sem_lugar");
		return false;
	}

	/** A seção solta 'posta' entra no lote (um grupo só dela) se não encosta em nada e cabe (Avioes.cabem; senão, sai do lote). */
	static boolean cabeSolta(Mesa m, Lote l, Montagem.Parte p, Carro posta, Contexto ctx) {
		if (Avioes.encostaNaCaixa(m, l, CaixaAlta.de(posta))) {
			return false;
		}
		int ini = l.tamanho();
		l.grupo(List.of(posta), List.of(p.ordem()), new double[] {posta.x(), posta.chao(), posta.z()});
		return Avioes.cabem(m, l, ini, ctx);
	}

	/**
	 * A seção 'posta' (acomodada num chão plano e posta pelo ponto mais baixo do desenho) que não fica apoiada no chão de verdade
	 * (apoiadaNoChao: num degrau), ou que nem coube pelo desenho naquele lugar (o vão), tombada no chão do lugar (acomodadaNoChao) e posta de
	 * novo pelo desenho (peloDesenho: o chão firme, o vão debaixo da face de baixo), ou null (a recusa 'motivo' mais "_sem_apoio": ela não
	 * para, passa da inclinação 'inclinavel' da forma, cai no chão mole, ou continua sem apoio; a secaoSolta tenta o próximo lugar). O
	 * 'motivo' conta as tentativas: "secao_solta_no_degrau" (a pose do plano posta, sem apoio) ou "secao_solta_no_vao" (a pose do plano não
	 * coube pelo desenho naquele lugar).
	 */
	static Carro noChaoDoLugar(Mesa m, Carro posta, FormaDaSolta forma, double inclinavel, Contexto ctx, String motivo) {
		m.recusa(motivo);
		if (m.tombosDoLugar <= 0) {
			// o teto dos tombos da mesa (a queda na metrópole: o custo; Mesa.tombosDoLugar)
			m.recusa(motivo + "_sem_tombo");
			return null;
		}
		m.tombosDoLugar--;
		Carro tombada = acomodadaNoChao(m, posta, ctx);
		if (tombada == null || inclinacao(tombada, forma) > inclinavel) {
			m.recusa(motivo + "_sem_apoio");
			return null;
		}
		double tx = Montagem.quantizar(tombada.x());
		double tz = Montagem.quantizar(tombada.z());
		double chao = peloDesenho(m, desenho(tombada), tx, tz, ENTERRADA, ctx);
		if (Double.isNaN(chao)) {
			m.recusa(motivo + "_sem_apoio");
			return null;
		}
		Carro nova = tombada.comLugar(tx, tz, Montagem.quantizar(chao));
		if (!apoiadaNoChao(m, nova, ctx)) {
			m.recusa(motivo + "_sem_apoio");
			return null;
		}
		return nova;
	}

	/** O ponto do desenho até isto acima do mais baixo ENCOSTA no chão, na acomodação (blocos: ~1/6 de px). */
	static final double ENCOSTA = 0.01;
	/** Os tombos da acomodação, no máximo (cada um encosta mais um ponto; da ponta ao polígono que segura, poucos). */
	static final int TOMBOS = 32;

	/**
	 * O CENTRO DE MASSA de uma seção no espaço do modelo (blocos, sem o giro: o espaço do desenho, modelo): o meio de cada cubo que o
	 * CarroRenderer desenha neste Carro (DesenhoDoModelo.desenhado: o que a seção perdeu rasgada, o amassado, não pesa) pesado pelo volume
	 * dele, cada medida ao menos 1 px (a chapa de espessura zero pesa como uma placa de 1 px: o avião é uma casca de chapa). Sem o desenho,
	 * o meio das caixas da colisão pesado pelo volume. ⛑ A revisão de 09/10/2026: pelas caixas, a deriva em T sem o profundor (rasgado)
	 * ainda pesava o profundor que não está lá, e a acomodação a deixava de pé, de cabeça para baixo, ~3,7 blocos.
	 */
	static double[] centroDeMassa(Carro c) {
		String chave = chave(c);
		double[] guardado = DE_MASSA.get(chave);
		if (guardado == null) {
			guardado = contarCentroDeMassa(c);
			if (DE_MASSA.size() > GUARDADOS) {
				DE_MASSA.clear();
			}
			DE_MASSA.putIfAbsent(chave, guardado);
		}
		return guardado.clone();
	}

	/** Os centros de massa de cada estado de seção (a chave do modelo), guardados. */
	private static final Map<String, double[]> DE_MASSA = new java.util.concurrent.ConcurrentHashMap<>();

	private static double[] contarCentroDeMassa(Carro c) {
		double[] s = new double[3];
		double v = 0;
		try {
			double e = c.tipo().escala / 16.0;
			for (DesenhoDoModelo.Cubo k : DesenhoDoModelo.cubos(c.tipo())) {
				if (!DesenhoDoModelo.desenhado(k, c)) {
					continue;
				}
				double vol = 1;
				for (int i = 0; i < 3; i++) {
					vol *= Math.max(1, Math.abs(k.ate()[i] - k.de()[i]));
				}
				double[] m = k.conta((k.de()[0] + k.ate()[0]) / 2.0, (k.de()[1] + k.ate()[1]) / 2.0, (k.de()[2] + k.ate()[2]) / 2.0);
				for (int i = 0; i < 3; i++) {
					s[i] += vol * m[i] * e;
				}
				v += vol;
			}
		} catch (java.io.IOException | RuntimeException ex) {
			v = 0;
		}
		if (v > 0) {
			return new double[] {s[0] / v, s[1] / v, s[2] / v};
		}
		s = new double[3];
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			double vol = Math.abs((k[3] - k[0]) * (k[4] - k[1]) * (k[5] - k[2]));
			for (int i = 0; i < 3; i++) {
				s[i] += vol * (k[i] + k[i + 3]) / 2;
			}
			v += vol;
		}
		return v <= 0 ? new double[3] : new double[] {s[0] / v, s[1] / v, s[2] / v};
	}

	/**
	 * A SEÇÃO SOLTA ACOMODADA (⛑ a revisão de 09/10/2026; ⚑ proposta do agente): o giro sorteado (giroDaSolta) é só o começo da queda; a
	 * seção cai num CHÃO PLANO e TOMBA até o centro de massa (centroDeMassa) ficar em cima do polígono do que encosta (os pontos do
	 * desenho até ENCOSTA do mais baixo). Cada tombo gira a seção em volta da reta do chão (horizontal) pelo ponto do polígono mais perto do
	 * centro de massa, perpendicular à direção dele, para o lado dele, até o primeiro ponto de fora encostar (o menor ângulo); a aresta do
	 * polígono vira o eixo quando o ponto mais perto fica nela (o tombo pelos 3 apoios do grupo, PoseNosApoios, pela seção inteira). Até
	 * TOMBOS vezes; o giro do fim volta ao rumo, à inclinação e à rolagem do Carro (a mesma Postura). A posição não muda: quem põe no chão é
	 * a secaoSolta. Por quê: com o ruído do giro, a seção ficava equilibrada numa ponta (no QuedasTest, a cabine do teco-teco virada na
	 * ponta de uma haste, o centro de massa 2,45 blocos fora do apoio; a cauda do teco-teco e a do bimotor viradas em pé sobre a deriva, e
	 * de rodas só na bequilha; a deriva em T de cabeça para baixo numa ponta do profundor; a asa inteira dos pequenos numa ponta, a outra
	 * ~1,5 no ar); a pose exata (de rodas, 180) às vezes era estável, e quem a derrubava era o ruído. Só as seções de avião (as outras ficam
	 * como vieram).
	 */
	static Carro acomodada(Carro c) {
		if (!c.tipo().aviao()) {
			return c;
		}
		float[] p = modelo(c);
		int n = p.length / 3;
		if (n < 3) {
			return c;
		}
		double[] g = centroDeMassa(c);
		double[][] r = rotacao(c);
		double[] w = new double[3 * n];
		boolean tombou = false;
		for (int tombo = 0; tombo <= TOMBOS; tombo++) {
			double baixo = Double.MAX_VALUE;
			double mx = 0;
			double mz = 0;
			for (int k = 0; k < n; k++) {
				double x = p[3 * k];
				double y = p[3 * k + 1];
				double z = p[3 * k + 2];
				for (int i = 0; i < 3; i++) {
					w[3 * k + i] = r[i][0] * x + r[i][1] * y + r[i][2] * z;
				}
				baixo = Math.min(baixo, w[3 * k + 1]);
				mx += w[3 * k] / n;
				mz += w[3 * k + 2] / n;
			}
			double gx = r[0][0] * g[0] + r[0][1] * g[1] + r[0][2] * g[2];
			double gz = r[2][0] * g[0] + r[2][1] * g[1] + r[2][2] * g[2];
			List<double[]> encostam = new ArrayList<>();
			for (int k = 0; k < n; k++) {
				if (w[3 * k + 1] <= baixo + ENCOSTA) {
					encostam.add(new double[] {w[3 * k], w[3 * k + 2]});
				}
			}
			List<double[]> casca = casca(encostam);
			// o ponto do polígono mais perto do centro de massa {x, z, a distância}; dentro dele (com área), parou
			double[] q = maisPerto(casca, gx, gz);
			if (q == null || tombo == TOMBOS) {
				break;
			}
			double nx = gx - q[0];
			double nz = gz - q[1];
			double d = Math.hypot(nx, nz);
			if (d < 1e-9) {
				// em cima da ponta ou da aresta do que encosta (o equilíbrio de faca): tomba para o lado do volume, de lado da aresta
				double[] a0 = casca.get(0);
				double[] a1 = casca.get(casca.size() - 1);
				double ex = a1[0] - a0[0];
				double ez = a1[1] - a0[1];
				double ce = Math.hypot(ex, ez);
				double vx = mx - q[0];
				double vz = mz - q[1];
				if (ce > 1e-9) {
					double t = (vx * ex + vz * ez) / (ce * ce);
					vx -= t * ex;
					vz -= t * ez;
				}
				d = Math.hypot(vx, vz);
				if (d < 1e-9) {
					vx = ce > 1e-9 ? -ez : 1;
					vz = ce > 1e-9 ? ex : 0;
					d = Math.hypot(vx, vz);
				}
				nx = vx;
				nz = vz;
			}
			nx /= d;
			nz /= d;
			// o menor ângulo que encosta um ponto do lado do centro de massa (a, ao longo da direção; b, a altura)
			double fi = Double.MAX_VALUE;
			for (int k = 0; k < n; k++) {
				double a = (w[3 * k] - q[0]) * nx + (w[3 * k + 2] - q[1]) * nz;
				if (a > 1e-9) {
					fi = Math.min(fi, Math.atan2(w[3 * k + 1] - baixo, a));
				}
			}
			if (fi == Double.MAX_VALUE) {
				break;
			}
			// o giro em volta do eixo u = (-nz, 0, nx) de -fi (o lado do centro de massa desce): Rodrigues
			double ux = -nz;
			double uz = nx;
			double s = Math.sin(-fi);
			double cs = Math.cos(-fi);
			double[][] rot = {{cs + ux * ux * (1 - cs), -uz * s, ux * uz * (1 - cs)}, {uz * s, cs, -ux * s},
					{uz * ux * (1 - cs), ux * s, cs + uz * uz * (1 - cs)}};
			double[][] nova = new double[3][3];
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					nova[i][j] = rot[i][0] * r[0][j] + rot[i][1] * r[1][j] + rot[i][2] * r[2][j];
				}
			}
			r = nova;
			tombou = true;
		}
		if (!tombou) {
			return c;
		}
		Carro girada = comRotacao(c, r);
		return girada == null ? c : girada;
	}

	/**
	 * A acomodada (num chão plano) que fica DEITADA pela forma: se o tombo do giro sorteado passa da INCLINACAO_MAXIMA dela (⛑ a terceira
	 * revisão de 09/10/2026: a asa de fora do jato médio rasgada, com a ponta torta, tombava do giro de ±7 graus até ~48, apoiada na ponta
	 * e na beira; com o tombo no chão do lugar ela passou a achar lugar e o QuedasTest a pegou), a acomodada da pose reta (sem inclinação,
	 * a rolagem no múltiplo de 90 mais perto: de rodas, de lado ou virada); null se as duas passam. A deriva em T fica como tombou (com o
	 * leme caído, ela tomba de frente ou de trás de propósito: o QuedasTest a aceita pela altura).
	 */
	static Carro acomodadaDeitada(Carro solta, FormaDaSolta forma) {
		Carro ac = acomodada(solta);
		double limite = INCLINACAO_MAXIMA[forma.ordinal()] + 1e-3;
		if (forma == FormaDaSolta.EM_T || inclinacao(ac, forma) <= limite) {
			return ac;
		}
		Carro reta = acomodada(solta.comAngulos(0, Math.round(solta.rolagem() / 90f) * 90f));
		return inclinacao(reta, forma) <= limite ? reta : null;
	}

	/** A rotação do Carro (a seção de avião não assenta: a pose é só o giro em volta do meio), r[i][j]: o eixo j do modelo no mundo. */
	static double[][] rotacao(Carro c) {
		Postura.Matriz mm = Postura.matriz(c);
		double[] o = mm.noMundo(0, 0, 0);
		double[][] r = new double[3][3];
		for (int j = 0; j < 3; j++) {
			double[] e = mm.noMundo(j == 0 ? 1 : 0, j == 1 ? 1 : 0, j == 2 ? 1 : 0);
			for (int i = 0; i < 3; i++) {
				r[i][j] = e[i] - o[i];
			}
		}
		return r;
	}

	/**
	 * O Carro com a rotação 'r' de volta à Postura (o rumo, a inclinação e a rolagem: r = Ry(180 − rumo)·Rx(inclinação)·Rz(−rolagem)), ou
	 * null se ela fica de pé (a inclinação a ±90: a rolagem e o rumo se confundem).
	 */
	static Carro comRotacao(Carro c, double[][] r) {
		double sb = -r[1][2];
		if (Math.abs(sb) > 0.9999) {
			return null;
		}
		double incl = Math.toDegrees(Math.asin(sb));
		double rol = -Math.toDegrees(Math.atan2(r[1][0], r[1][1]));
		double rumo = 180 - Math.toDegrees(Math.atan2(r[0][2], r[2][2]));
		return c.comGiro(Montagem.normalizar((float) rumo), (float) incl, Montagem.normalizar((float) rol));
	}

	/**
	 * A SEÇÃO SOLTA ACOMODADA NO CHÃO DO LUGAR (⛑ a terceira revisão de 09/10/2026; ⚑ proposta do agente): a seção 'c', acomodada num chão
	 * plano (acomodada) e posta no lugar dela pelo ponto mais baixo do desenho (peloDesenho), num DEGRAU do chão de verdade ficava encostada
	 * só na beira do de cima, com o centro de massa sobre o de baixo e o resto no ar (até ~0,85: o VAO_DA_PECA deixava passar). Quem
	 * conferiu mediu, no QuedasTest, 59 de 2.057 soltas assim (2,9%), mas em ~1 de cada 6 quedas com soltas no relevo (20 de 112; no
	 * serrilhado, 18 de 110), o centro de massa até 6,7 blocos fora do apoio: a asa inteira do teco-teco ~0,75 acima do terraço, encostada
	 * só no canto do degrau. Aqui ela TOMBA NO CHÃO DE VERDADE (a altura de cada coluna, m.chao), como a acomodada tomba no plano: posta
	 * pelo ponto mais baixo, cada tombo gira a seção em volta da ARESTA do polígono do que encosta (os pontos do desenho até ENCOSTA do
	 * chão da coluna deles) mais perto do centro de massa (a reta pelos dois pontos dela, inclinada quando eles ficam em degraus
	 * diferentes) ou, quando o mais perto é uma ponta, da reta horizontal por ela, para o lado do centro de massa, até o primeiro ponto de
	 * fora encostar no chão da coluna dele (o menor ângulo); o meio da seção anda com o giro (o pivô fica no lugar), e a seção é posta de
	 * novo pelo ponto mais baixo (um ponto que passou para a coluna de um degrau mais alto a levanta). Até TOMBOS vezes. Devolve a seção com
	 * o giro e o lugar novos (o chão, a pôr de novo: peloDesenho), a mesma se ela já fica apoiada, ou null se ela não para (ou fica de pé).
	 */
	static Carro acomodadaNoChao(Mesa m, Carro c, Contexto ctx) {
		if (!c.tipo().aviao()) {
			return c;
		}
		float[] p = modelo(c);
		int n = p.length / 3;
		if (n < 3) {
			return c;
		}
		double[] g = centroDeMassa(c);
		double[][] r = rotacao(c);
		// o meio da seção, relativo a (c.x, c.z): anda com o giro em volta do pivô
		double tx = 0;
		double tz = 0;
		double[] w = new double[3 * n];
		double[] chao = new double[n];
		Map<Long, Double> alturas = new HashMap<>();
		boolean tombou = false;
		for (int tombo = 0;; tombo++) {
			// posta pelo ponto mais baixo: y0, a altura do meio, com o ponto mais alto contra o chão da coluna dele encostando
			double y0 = -Double.MAX_VALUE;
			for (int k = 0; k < n; k++) {
				double x = p[3 * k];
				double y = p[3 * k + 1];
				double z = p[3 * k + 2];
				w[3 * k] = tx + r[0][0] * x + r[0][1] * y + r[0][2] * z;
				w[3 * k + 1] = r[1][0] * x + r[1][1] * y + r[1][2] * z;
				w[3 * k + 2] = tz + r[2][0] * x + r[2][1] * y + r[2][2] * z;
				int bx = (int) Math.floor(c.x() + w[3 * k]);
				int bz = (int) Math.floor(c.z() + w[3 * k + 2]);
				// a chave misturada (uma bijeção da coluna: a do BlockPos, com o hash dos bits de baixo quase iguais nas colunas vizinhas, caía em
				// árvore no mapa: o perfil da queda na metrópole, M4A2h-d); o valor é o mesmo
				chao[k] = alturas.computeIfAbsent(Povoados.mistura(((long) bx << 32) | (bz & 0xFFFFFFFFL)), q -> chao(m, ctx).altura(bx + 0.5, bz + 0.5));
				y0 = Math.max(y0, chao[k] - w[3 * k + 1]);
			}
			double mx = 0;
			double mz = 0;
			List<double[]> encostam = new ArrayList<>();
			for (int k = 0; k < n; k++) {
				w[3 * k + 1] += y0;
				mx += w[3 * k] / n;
				mz += w[3 * k + 2] / n;
				if (w[3 * k + 1] - chao[k] <= ENCOSTA) {
					encostam.add(new double[] {w[3 * k], w[3 * k + 2], w[3 * k + 1]});
				}
			}
			double gx = tx + r[0][0] * g[0] + r[0][1] * g[1] + r[0][2] * g[2];
			double gz = tz + r[2][0] * g[0] + r[2][1] * g[1] + r[2][2] * g[2];
			List<double[]> casca = casca(encostam);
			if (maisPerto(casca, gx, gz) == null) {
				break;
			}
			if (tombo == TOMBOS) {
				return null;
			}
			// o pivô e o eixo: a aresta mais perto do centro de massa (a reta pelos dois pontos, no espaço) ou a ponta (a reta horizontal
			// por ela, perpendicular à direção do centro de massa)
			double[] eixo = eixoDoTombo(casca, gx, gz, mx, mz);
			double[] q = {eixo[3], eixo[4], eixo[5]};
			double ux = eixo[0];
			double uy = eixo[1];
			double uz = eixo[2];
			// o lado do centro de massa desce: (u × (G − Q)) no y < 0 (senão, o eixo ao contrário)
			double desce = uz * (gx - q[0]) - ux * (gz - q[2]);
			if (Math.abs(desce) < 1e-9) {
				desce = uz * (mx - q[0]) - ux * (mz - q[2]);
			}
			if (desce > 0) {
				ux = -ux;
				uy = -uy;
				uz = -uz;
			}
			// o menor ângulo em que um ponto de fora encosta no chão da coluna dele: a altura dele no giro φ é
			// Q.y + u.y·(d·u) + A·cos φ + B·sin φ, com A = d.y − u.y·(d·u) e B = (u × d).y
			double fi = Double.MAX_VALUE;
			for (int k = 0; k < n; k++) {
				double dx = w[3 * k] - q[0];
				double dy = w[3 * k + 1] - q[1];
				double dz = w[3 * k + 2] - q[2];
				if (w[3 * k + 1] - chao[k] <= ENCOSTA) {
					continue;
				}
				double du = dx * ux + dy * uy + dz * uz;
				double a = dy - uy * du;
				double b = uz * dx - ux * dz;
				double cc = chao[k] - q[1] - uy * du;
				fi = Math.min(fi, primeiroToque(a, b, cc));
			}
			if (fi > Math.PI / 2) {
				return null;
			}
			double s = Math.sin(fi);
			double cs = Math.cos(fi);
			double[][] rot = {{cs + ux * ux * (1 - cs), ux * uy * (1 - cs) - uz * s, ux * uz * (1 - cs) + uy * s},
					{uy * ux * (1 - cs) + uz * s, cs + uy * uy * (1 - cs), uy * uz * (1 - cs) - ux * s},
					{uz * ux * (1 - cs) - uy * s, uz * uy * (1 - cs) + ux * s, cs + uz * uz * (1 - cs)}};
			double[][] nova = new double[3][3];
			for (int i = 0; i < 3; i++) {
				for (int j = 0; j < 3; j++) {
					nova[i][j] = rot[i][0] * r[0][j] + rot[i][1] * r[1][j] + rot[i][2] * r[2][j];
				}
			}
			r = nova;
			// o meio gira em volta do pivô
			double ox = tx - q[0];
			double oy = y0 - q[1];
			double oz = tz - q[2];
			tx = q[0] + rot[0][0] * ox + rot[0][1] * oy + rot[0][2] * oz;
			tz = q[2] + rot[2][0] * ox + rot[2][1] * oy + rot[2][2] * oz;
			tombou = true;
		}
		if (!tombou) {
			return c;
		}
		Carro girada = comRotacao(c, r);
		return girada == null ? null : girada.comLugar(c.x() + tx, c.z() + tz, c.chao());
	}

	/**
	 * O EIXO do tombo no chão de verdade (acomodadaNoChao) {ux, uy, uz, o pivô x, y, z}: a aresta da casca do que encosta ({x, z, y} cada
	 * ponto) mais perto do centro de massa (gx, gz), a reta pelos dois pontos no espaço; se o mais perto é uma ponta (ou a aresta é curta
	 * demais, ~0,05), a reta horizontal pela ponta, perpendicular à direção do centro de massa (no equilíbrio de faca, à do meio dos pontos,
	 * 'mx' e 'mz', como na acomodada).
	 */
	static double[] eixoDoTombo(List<double[]> casca, double gx, double gz, double mx, double mz) {
		int h = casca.size();
		double melhor = Double.MAX_VALUE;
		double[] a = casca.get(0);
		double[] b = null;
		double t = 0;
		for (int i = 0; i < (h == 1 ? 1 : h == 2 ? 1 : h); i++) {
			double[] p0 = casca.get(i);
			double[] p1 = casca.get((i + 1) % h);
			double vx = p1[0] - p0[0];
			double vz = p1[1] - p0[1];
			double l2 = vx * vx + vz * vz;
			double ti = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((gx - p0[0]) * vx + (gz - p0[1]) * vz) / l2));
			double d = Math.hypot(gx - p0[0] - vx * ti, gz - p0[1] - vz * ti);
			if (d < melhor) {
				melhor = d;
				a = p0;
				b = p1;
				t = ti;
			}
		}
		if (b != null && t > 1e-6 && t < 1 - 1e-6 && Math.hypot(b[0] - a[0], b[1] - a[1]) > 0.05) {
			double ex = b[0] - a[0];
			double ey = b[2] - a[2];
			double ez = b[1] - a[1];
			double l = Math.sqrt(ex * ex + ey * ey + ez * ez);
			return new double[] {ex / l, ey / l, ez / l, a[0], a[2], a[1]};
		}
		// a ponta: a mais perto (a ponta da aresta mais perto, pelo t)
		double[] v = b != null && t >= 0.5 ? b : a;
		double nx = gx - v[0];
		double nz = gz - v[1];
		if (Math.hypot(nx, nz) < 1e-9) {
			nx = mx - v[0];
			nz = mz - v[1];
			if (Math.hypot(nx, nz) < 1e-9) {
				nx = 1;
				nz = 0;
			}
		}
		double d = Math.hypot(nx, nz);
		return new double[] {-nz / d, 0, nx / d, v[0], v[2], v[1]};
	}

	/**
	 * O menor ângulo φ em (0, π] em que A·cos φ + B·sin φ = C (o ponto que gira chega ao chão da coluna dele; em φ = 0 ele fica acima: A > C),
	 * ou MAX_VALUE se nunca chega.
	 */
	static double primeiroToque(double a, double b, double c) {
		double raio = Math.hypot(a, b);
		if (raio < 1e-12 || Math.abs(c) > raio) {
			return Double.MAX_VALUE;
		}
		double delta = Math.atan2(b, a);
		double alfa = Math.acos(c / raio);
		double menor = Double.MAX_VALUE;
		for (double f : new double[] {delta + alfa, delta - alfa}) {
			double v = f % (2 * Math.PI);
			v = v <= 1e-9 ? v + 2 * Math.PI : v;
			if (v > 1e-9 && v <= Math.PI) {
				menor = Math.min(menor, v);
			}
		}
		return menor;
	}

	/** Os pontos do desenho até isto acima do chão debaixo deles encostam, no apoio de verdade (blocos: o apoiadaNoChao). */
	static final double APOIO_NO_CHAO = 0.15;

	/**
	 * A seção POSTA fica APOIADA no chão de verdade (a mesa)? O centro de massa dela (centroDeMassa) em cima da casca dos pontos do desenho
	 * até APOIO_NO_CHAO acima do chão debaixo de cada um, a até 0,05 dela (a revisão de 09/10/2026: a metade de uma seção do partido).
	 */
	static boolean apoiadaNoChao(Mesa m, Carro c, Contexto ctx) {
		double[] d = desenho(List.of(c), true);
		List<double[]> encostam = new ArrayList<>();
		for (int i = 0; i < d.length; i += 3) {
			if (d[i + 1] - chao(m, ctx).altura(Math.floor(d[i]), Math.floor(d[i + 2])) <= APOIO_NO_CHAO) {
				encostam.add(new double[] {d[i], d[i + 2]});
			}
		}
		if (encostam.isEmpty()) {
			return false;
		}
		double[] g = centroDeMassa(c);
		double[] w = Postura.matriz(c).noMundo(g[0], g[1], g[2]);
		double[] q = maisPerto(casca(encostam), c.x() + w[0], c.z() + w[2]);
		return q == null || q[2] <= 0.05;
	}

	/** A casca convexa dos pontos {x, z} (a cadeia monótona; sem os colineares), em volta. */
	static List<double[]> casca(List<double[]> pontos) {
		List<double[]> s = new ArrayList<>(pontos);
		s.sort((a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
		if (s.size() < 3) {
			return s;
		}
		double[][] h = new double[2 * s.size()][];
		int k = 0;
		for (double[] q : s) {
			while (k >= 2 && cruz(h[k - 2], h[k - 1], q) <= 0) {
				k--;
			}
			h[k++] = q;
		}
		for (int i = s.size() - 2, t = k + 1; i >= 0; i--) {
			double[] q = s.get(i);
			while (k >= t && cruz(h[k - 2], h[k - 1], q) <= 0) {
				k--;
			}
			h[k++] = q;
		}
		return new ArrayList<>(Arrays.asList(h).subList(0, Math.max(1, k - 1)));
	}

	private static double cruz(double[] o, double[] a, double[] b) {
		return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
	}

	/**
	 * O ponto da casca (em volta, a cadeia monótona: casca) mais perto de (x, z) {x, z, a distância}, ou null se (x, z) fica dentro dela
	 * (com área: a ponta e a aresta não seguram nada).
	 */
	static double[] maisPerto(List<double[]> casca, double x, double z) {
		int n = casca.size();
		boolean dentro = n >= 3;
		double[] melhor = null;
		for (int i = 0; i < n; i++) {
			double[] a = casca.get(i);
			double[] b = casca.get((i + 1) % n);
			if (n >= 3 && cruz(a, b, new double[] {x, z}) < 0) {
				dentro = false;
			}
			double vx = b[0] - a[0];
			double vz = b[1] - a[1];
			double l2 = vx * vx + vz * vz;
			double t = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((x - a[0]) * vx + (z - a[1]) * vz) / l2));
			double px = a[0] + vx * t;
			double pz = a[1] + vz * t;
			double d = Math.hypot(x - px, z - pz);
			if (melhor == null || d < melhor[2]) {
				melhor = new double[] {px, pz, d};
			}
		}
		if (dentro && Math.abs(area(casca)) > 1e-9) {
			return null;
		}
		return melhor;
	}

	/** A área (com sinal) do polígono {x, z}. */
	static double area(List<double[]> poligono) {
		double s = 0;
		for (int i = 0; i < poligono.size(); i++) {
			double[] a = poligono.get(i);
			double[] b = poligono.get((i + 1) % poligono.size());
			s += a[0] * b[1] - a[1] * b[0];
		}
		return s / 2;
	}

	/**
	 * Os pontos do desenho de cada estado de seção, no espaço do modelo (o desenho da seção sem giro: o rumo 180, sem inclinação nem
	 * rolagem; sem repetir o mesmo ponto), guardados: a seção solta gira os mesmos pontos (a pose da seção de avião é só o giro: Postura).
	 * O estado é o que muda a forma: o tipo, as formas dos amassados, os acessórios (sem a variante da pintura 2), as rodas, as portas e o
	 * vidro. ⛑ 08/10/2026: com a pintura e o vidro na chave eram ~600 estados em 60 aeroportos, o guardado de 96 esvaziava sem parar e cada
	 * desenho custava ~10 ms; agora até GUARDADOS (os pontos em float: ~12 KB cada). ⛑ A revisão de 09/10/2026: o vidro tinha saído da chave
	 * ("a vidraça fica por dentro da casca: nunca é o ponto mais baixo de uma coluna"), e não é verdade debaixo da janela: a coluna que passa
	 * pela janela sem casca tem a vidraça como o ponto mais baixo; no QuedasTest, um tonel do turbo-hélice quase virado (a rolagem de 162) na
	 * encosta entrava 0,38 no chão pela vidraça que a conta não via. O vidro voltou à chave (o inteiro, o trincado e o sem vidro: 3 estados
	 * a mais só nos tipos com janela).
	 */
	private static final Map<String, float[]> DESENHOS = new java.util.concurrent.ConcurrentHashMap<>();
	static final int GUARDADOS = 1024;

	/** A chave do estado do Carro (o que muda a forma do desenho: DESENHOS). */
	static String chave(Carro c) {
		return c.tipo().name() + "/" + (c.amassado() & Amassado.ZONAS) + "/" + TipoDeCarro.comVariantePintura2(c.extras(), 0) + "/" + c.rodas() + "/"
				+ c.portaAberta() + "/" + c.portaFaltando() + "/" + c.vidro();
	}

	/** Os pontos do desenho do estado do Carro no espaço do modelo (blocos; {x, y, z} seguidos), guardados; sem o desenho, os cantos das caixas. */
	static float[] modelo(Carro c) {
		int extras = TipoDeCarro.comVariantePintura2(c.extras(), 0);
		String chave = chave(c);
		float[] modelo = DESENHOS.get(chave);
		if (modelo == null) {
			Carro reto = new Carro(c.tipo(), 0, 0, 0, 180, 0, 0, Postura.Apoio.CHAO, c.cor(), c.cor2(), c.ferrugem(), c.vidro(), c.rodas(), c.portaAberta(),
					c.portaFaltando(), c.amassado(), extras, 0, c.semente());
			// de volta ao espaço do modelo pela pose do reto (o assento dos veículos que não são de avião, a peça sem as rodas, é uma
			// translação: sem tirar, ela entraria duas vezes)
			Postura.Matriz mr = Postura.matriz(reto);
			// sem repetir o mesmo ponto (a chave é o ponto arredondado a 1/1024 de bloco, inteiro: ⛑ 08/10/2026, um hash misturado
			// juntava pontos diferentes, e o mais baixo de uma coluna sumia: a seção entrava 0,035 no chão)
			Map<List<Long>, double[]> unicos = new LinkedHashMap<>();
			try {
				for (DesenhoDoModelo.Canto k : DesenhoDoModelo.cantosDesenhados(reto)) {
					double[] p = mr.noModelo(k.p()[0], k.p()[1], k.p()[2]);
					unicos.putIfAbsent(List.of(Math.round(p[0] * 1024), Math.round(p[1] * 1024), Math.round(p[2] * 1024)), p);
				}
			} catch (RuntimeException e) {
				unicos.clear();
			}
			if (unicos.isEmpty()) {
				long i0 = 0;
				for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
					for (int i = 0; i < 8; i++) {
						unicos.put(List.of(i0++), new double[] {k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]});
					}
				}
			}
			modelo = new float[unicos.size() * 3];
			int i = 0;
			for (double[] p : unicos.values()) {
				modelo[i++] = (float) p[0];
				modelo[i++] = (float) p[1];
				modelo[i++] = (float) p[2];
			}
			if (DESENHOS.size() > GUARDADOS) {
				DESENHOS.clear();
			}
			DESENHOS.putIfAbsent(chave, modelo);
		}
		return modelo;
	}

	/** Os pontos do desenho do Carro, relativos ao meio dele no chão (c.x, c.chao, c.z), no giro dele: {x, y, z} seguidos num vetor só. */
	static double[] desenho(Carro c) {
		return desenho(List.of(c), false);
	}

	/**
	 * Os pontos do desenho dos carros, {x, y, z} seguidos num vetor só (o grupo do avião tem dezenas de milhares: nada de um vetor por
	 * ponto): no mundo ('noMundo') ou relativos ao meio de cada um.
	 */
	static double[] desenho(List<Carro> cs, boolean noMundo) {
		int n = 0;
		for (Carro c : cs) {
			n += modelo(c).length;
		}
		double[] s = new double[n];
		int i = 0;
		for (Carro c : cs) {
			Postura.Matriz mm = Postura.matriz(c);
			double[] o = mm.noMundo(0, 0, 0);
			double[] ex = mm.noMundo(1, 0, 0);
			double[] ey = mm.noMundo(0, 1, 0);
			double[] ez = mm.noMundo(0, 0, 1);
			double[] b = new double[9];
			for (int k = 0; k < 3; k++) {
				b[k] = ex[k] - o[k];
				b[3 + k] = ey[k] - o[k];
				b[6 + k] = ez[k] - o[k];
			}
			double px = noMundo ? c.x() : 0;
			double py = noMundo ? c.chao() : 0;
			double pz = noMundo ? c.z() : 0;
			float[] p = modelo(c);
			for (int k = 0; k < p.length; k += 3) {
				s[i++] = px + o[0] + b[0] * p[k] + b[3] * p[k + 1] + b[6] * p[k + 2];
				s[i++] = py + o[1] + b[1] * p[k] + b[4] * p[k + 1] + b[7] * p[k + 2];
				s[i++] = pz + o[2] + b[2] * p[k] + b[5] * p[k + 1] + b[8] * p[k + 2];
			}
		}
		return s;
	}

	/** Esquece os desenhos guardados (os testes, depois de soltar os modelos). */
	static void soltar() {
		DESENHOS.clear();
		DE_MASSA.clear();
		DE_RODAS.clear();
		ABAIXO_DO_ARO.clear();
	}

	// ============================================================================================ o D2

	/** O centro de massa das partes (px, no espaço do avião): o meio de cada seção pesado pela massa da ficha. */
	static double[] corpo(List<Montagem.Parte> partes) {
		double[] s = new double[3];
		double massa = 0;
		for (Montagem.Parte p : partes) {
			s[0] += p.tipo().massa * p.secao().x();
			s[1] += p.tipo().massa * p.secao().y();
			s[2] += p.tipo().massa * p.secao().z();
			massa += p.tipo().massa;
		}
		return new double[] {s[0] / massa, s[1] / massa, s[2] / massa};
	}

	/**
	 * Um GRUPO RÍGIDO deitado no chão (de barriga, ou virado: as rodas para cima), com o corpo em (tx, tz) no rumo: a pose pelos 3 pontos
	 * mais baixos das guardas (um na frente do corpo, um atrás, um de lado; PoseNosApoios.resolverPontos troca e tomba até nada entrar no
	 * chão e o corpo ficar em cima do triângulo). Null se não achou.
	 */
	static PoseNosApoios.Resultado deitar(Mesa m, List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> ac, double tx, double tz,
			float rumo, boolean virado, Contexto ctx) {
		List<double[]> guardas = PoseNosApoios.guardas(partes, ac);
		if (guardas.size() < 3) {
			return null;
		}
		double[] c = corpo(partes);
		double[] frente = null;
		double[] tras = null;
		double[] lado = null;
		double[] longe = null;
		for (double[] g : guardas) {
			double k = virado ? -g[1] : g[1];
			if (g[2] < c[2] && (frente == null || k < (virado ? -frente[1] : frente[1]))) {
				frente = g;
			}
			if (g[2] > c[2] && (tras == null || k < (virado ? -tras[1] : tras[1]))) {
				tras = g;
			}
			if (Math.abs(g[0] - c[0]) > 8 && (lado == null || k < (virado ? -lado[1] : lado[1]))) {
				lado = g;
			}
			if (longe == null || Math.abs(g[0] - c[0]) > Math.abs(longe[0] - c[0])) {
				longe = g;
			}
		}
		if (frente == null || tras == null) {
			return null;
		}
		if (lado == null || Math.abs((tras[0] - frente[0]) * (lado[2] - frente[2]) - (tras[2] - frente[2]) * (lado[0] - frente[0])) < 4) {
			lado = longe;
		}
		Montagem.Pose sem = new Montagem.Pose(0, 0, 0, rumo, 0, virado ? 180 : 0);
		double[] w = sem.noMundo(c[0], c[1], c[2]);
		return PoseNosApoios.resolverPontos(List.of("frente", "tras", "lado"), new double[][] {frente, tras, lado}, c, guardas, chao(m, ctx), tx - w[0], tz - w[2],
				rumo, virado ? PoseNosApoios.Faixa.CAPOTADO : PoseNosApoios.Faixa.PARADO);
	}

	/**
	 * Os apoios do grupo deitado encostam no chão e a caixa da colisão entra nele no máximo DENTRO_DO_CHAO_DEITADO (o desenho encosta
	 * depois: encostar)? ({x, y, z, vão} de cada um, ou null)
	 */
	static List<double[]> apoiosDoDeitado(Mesa m, PoseNosApoios.Resultado r, Contexto ctx) {
		if (r == null || r.folgaDosOutros() < -DENTRO_DO_CHAO_DEITADO || r.vao() > VAO_DO_APOIO * 2) {
			return null;
		}
		return List.of();
	}

	/**
	 * A pose do grupo rígido com o DESENHO encostado no chão (descida: a caixa da colisão é mais grossa e fica abaixo do desenho na barriga
	 * do nariz, nas peças finas; o AvioesTest mediu o nariz deitado a 0,23 do chão pela caixa), ou null se o que encosta não fica no firme.
	 */
	static Montagem.Pose encostar(Mesa m, Ficha fi, List<Montagem.Parte> partes, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> ac,
			Contexto ctx) {
		double d = descida(m, carros(fi, partes, pose, ac), ctx);
		if (Double.isNaN(d)) {
			return null;
		}
		return Math.abs(d) < 1e-4 ? pose : new Montagem.Pose(pose.x(), pose.y() + d, pose.z(), pose.rumo(), pose.inclinacao(), pose.rolagem());
	}

	/**
	 * O D2 PARTIDO: a fuselagem partida numa junta (em 30%, em duas); o grupo do tonel da asa (com as asas e os motores) fica no lugar,
	 * os outros escorregam para trás (ao longo de 'dir', o caminho de onde o avião veio) de 1 a 8 blocos, girados de 5 a 35 graus; todos
	 * de barriga (sem o trem), as pontas da quebra rasgadas e sem a cinta. Às vezes um motor solto para trás (40% de cada) e a asa de fora
	 * de um lado (25%). De 2 a 6 peças e de 2 a 6 miúdos. A família de uma seção de fuselagem só fica "capotada" (a seção solta virada)
	 * ou com a asa solta. Tenta 5 vezes os afastamentos.
	 * <p>
	 * ⛑ 08/10/2026, a integração do M4A2: a fuselagem vai da frente para trás pelo z de cada seção (nos pequenos, a asa inteira, que é o
	 * tonel da asa, vem antes da cabine na lista da família: o desempate do dono da célula), e os pequenos (o teco-teco e o bimotor: as
	 * PEQUENAS) capotam em CAPOTADO das vezes (capotado: o virado pelo vento, de rodas para cima no topo das asas e da deriva; a parte b,
	 * a crítica do M4A2, 10), antes de partir.
	 */
	static boolean partido(Mesa m, Ficha fi, double x, double z, float rumo, double[] dir, Contexto ctx) {
		if (Avioes.PEQUENAS.contains(fi.f.id()) && fi.q.nextDouble() < CAPOTADO && capotado(m, fi, x, z, rumo, ctx)) {
			return true;
		}
		List<Montagem.Parte> fus = new ArrayList<>();
		for (Montagem.Parte p : fi.partes) {
			if (p.secao().papel().daFuselagem()) {
				fus.add(p);
			}
		}
		fus.sort((a, b) -> Double.compare(a.secao().z(), b.secao().z()));
		if (fus.size() < 2) {
			return solto(m, fi, x, z, rumo, ctx);
		}
		int iAsa = Math.max(0, fus.indexOf(parte(fi.partes, Papel.TONEL_ASA, 0)));
		SplittableRandom q = fi.q;
		for (int vez = 0; vez < 5; vez++) {
			boolean duas = fus.size() >= 3 && q.nextDouble() < 0.30;
			boolean atras = q.nextDouble() < 0.6;
			// as juntas: k quebra entre fus[k] e fus[k + 1]
			Set<Integer> quebras = new HashSet<>();
			if (atras && iAsa + 1 < fus.size() || iAsa == 0) {
				quebras.add(Math.min(fus.size() - 2, iAsa + q.nextInt(Math.max(1, fus.size() - 1 - iAsa))));
			} else {
				quebras.add(Math.max(0, iAsa - 1 - q.nextInt(Math.max(1, iAsa))));
			}
			if (duas) {
				int outra = q.nextInt(fus.size() - 1);
				quebras.add(outra);
			}
			// os grupos da fuselagem e as outras partes no grupo da fuselagem mais perto em z
			List<List<Montagem.Parte>> grupos = new ArrayList<>();
			List<Montagem.Parte> atual = new ArrayList<>();
			for (int k = 0; k < fus.size(); k++) {
				atual.add(fus.get(k));
				if (quebras.contains(k)) {
					grupos.add(atual);
					atual = new ArrayList<>();
				}
			}
			grupos.add(atual);
			List<Montagem.Parte> soltas = new ArrayList<>();
			double uAsa = q.nextDouble();
			boolean ladoAsa = q.nextBoolean();
			for (Montagem.Parte p : fi.partes) {
				Papel papel = p.secao().papel();
				if (papel.daFuselagem()) {
					continue;
				}
				boolean solta = papel == Papel.MOTOR && q.nextDouble() < 0.4 || papel == Papel.ASA_EXT && uAsa < 0.25 && (p.secao().lado() < 0) == ladoAsa;
				if (solta) {
					soltas.add(p);
					continue;
				}
				List<Montagem.Parte> melhor = grupos.get(0);
				double perto = Double.MAX_VALUE;
				for (List<Montagem.Parte> g : grupos) {
					for (Montagem.Parte f : g) {
						double d = Math.abs(f.secao().z() - p.secao().z());
						if (d < perto) {
							perto = d;
							melhor = g;
						}
					}
				}
				melhor.add(p);
			}
			Montagem.Parte asa = parte(fi.partes, Papel.TONEL_ASA, 0);
			double giro = (5 + 30 * q.nextDouble()) * (q.nextBoolean() ? 1 : -1);
			double desliza = 1 + 7 * q.nextDouble();
			double deLado = (q.nextDouble() - 0.5) * 6;
			Lote l = new Lote(chao(m, ctx));
			Montagem.Pose principal = null;
			double[] centroPrincipal = null;
			boolean ok = true;
			float r0 = rumo;
			int ordemGrupo = 0;
			for (List<Montagem.Parte> g : grupos) {
				boolean comAsa = g.contains(asa) || asa == null && ordemGrupo == 0;
				Function<Montagem.Parte, Montagem.Acabamento> ac = coerente(deBarriga(fi, g, quebras, fus));
				double[] c = corpo(g);
				double tx;
				double tz;
				float rg;
				if (comAsa) {
					Montagem.Pose sem = new Montagem.Pose(0, 0, 0, rumo, 0, 0);
					double[] w = sem.noMundo(c[0], c[1], c[2]);
					tx = x + w[0];
					tz = z + w[2];
					rg = (float) (rumo + (q.nextDouble() - 0.5) * 12);
				} else {
					// o grupo da frente escorrega para a frente (no sentido do caminho), o de trás fica para trás, girado
					Montagem.Pose sem = new Montagem.Pose(0, 0, 0, rumo, 0, 0);
					double[] w = sem.noMundo(c[0], c[1], c[2]);
					double sinal = c[2] < 0 ? 1 : -1;
					tx = x + w[0] + dir[0] * desliza * sinal + dir[1] * deLado;
					tz = z + w[2] + dir[1] * desliza * sinal - dir[0] * deLado;
					rg = (float) (rumo + giro * (c[2] < 0 ? -0.5 : 1));
				}
				PoseNosApoios.Resultado r = deitar(m, g, ac, tx, tz, rg, false, ctx);
				String semApoio = r == null ? "partido_sem_pose" : r.folgaDosOutros() < -DENTRO_DO_CHAO_DEITADO ? "partido_entra_no_chao"
						: r.vao() > VAO_DO_APOIO * 2 ? "partido_no_ar" : !contatosFirmes(m, r, g, ac, ctx) ? "partido_no_chao_mole" : null;
				Montagem.Pose pose = semApoio == null ? encostar(m, fi, g, r.pose(), ac, ctx) : null;
				if (semApoio == null && pose == null) {
					semApoio = "partido_desenho_no_chao_mole";
				}
				if (semApoio != null) {
					m.recusa(semApoio);
					ok = false;
					break;
				}
				if (g.size() == 1 && !comAsa && !apoiadaNoChao(m, carros(fi, g, pose, ac).get(0), ctx)) {
					// a metade de uma seção só (o nariz, a cabine, a cauda) que os 3 apoios deixaram sem apoio pelo desenho: a seção solta de
					// barriga, acomodada (secaoSolta). ⛑ A revisão de 09/10/2026: os 3 apoios vão pelas caixas da colisão e pelo meio da seção, e
					// a cabine do bimotor ficava com o nariz no ar, apoiada só na ponta de trás (o QuedasTest, o apoio num chão plano: 1,9 bloco
					// fora); sempre pela seção solta, o acidente do aeroporto cabia menos (o AvioesTest: 8 de 12 em vez de 11)
					m.recusa("partido_metade_sem_apoio");
					Montagem.Parte so = g.get(0);
					if (!secaoSolta(m, l, fi, so, ac.apply(so), rg, 0, 0, tx, tz, 3, ctx)) {
						ok = false;
						break;
					}
					ordemGrupo++;
					continue;
				}
				pose = deslizarGrupo(m, l, fi, g, pose, ac, c, ctx);
				if (pose == null) {
					ok = false;
					break;
				}
				double[] centro = pose.noMundo(c[0], c[1], c[2]);
				if (comAsa) {
					principal = pose;
					centroPrincipal = centro;
				}
				ordemGrupo++;
			}
			if (!ok || principal == null) {
				continue;
			}
			// as soltas: para trás ao longo do caminho, de 4 a 25 blocos, de lado até 4
			Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
			for (Montagem.Parte p : soltas) {
				Montagem.Acabamento a = soltaRasgada(fi, p, base.apply(p), q);
				double d = 4 + 21 * q.nextDouble();
				double lado = (q.nextDouble() - 0.5) * 8;
				double sx = centroPrincipal[0] - dir[0] * d + dir[1] * lado;
				double sz = centroPrincipal[2] - dir[1] * d - dir[0] * lado;
				float[] giroSolta = giroDaSolta(fi, p, a, q, rumo);
				secaoSolta(m, l, fi, p, a, giroSolta[0], giroSolta[1], giroSolta[2], sx, sz, 8, ctx);
			}
			escombros(m, l, fi, 0, l.tamanho(), ctx);
			pecasPerto(m, l, fi, centroPrincipal, meioComprimento(fi.f, fi.n), PECAS_D2, FamiliasInternacionais.JATO_LARGO.equals(fi.f.id()), ctx);
			SplittableRandom qm = new SplittableRandom(q.nextLong());
			int nm = MIUDOS_D2[0] + qm.nextInt(MIUDOS_D2[1] - MIUDOS_D2[0] + 1);
			List<double[]> pts = new ArrayList<>();
			for (int k = 0; k < nm; k++) {
				double ang = qm.nextDouble() * 2 * Math.PI;
				double rr = 3 + 12 * qm.nextDouble();
				pts.add(new double[] {centroPrincipal[0] + Math.cos(ang) * rr, centroPrincipal[2] + Math.sin(ang) * rr});
			}
			miudos(m, l, qm, pts, ctx);
			fogo(l, fi, principal, ctx);
			Aviao a = resumo(m, fi, "partido", centroPrincipal, r0, null, null, Double.NaN, null, false);
			if (Avioes.por(m, l, a, ctx)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Põe o grupo deitado (a pose já encostada) no lote, se cabe: o que não cabe pela coluna do meio ou pela LISTRA (as colunas da beira
	 * mudam com um quarto de bloco) desliza pelos DESLIZES, a pose de cada deslize encostada de novo (encostar) e com os contatos no firme
	 * (⛑ 08/10/2026, a revisão da e2: a listra recusava a metade do partido sem tentar o deslize, e uma saída de pista não cabia mais).
	 * Devolve a pose posta (o grupo fica no lote), ou null (nada fica).
	 */
	static Montagem.Pose deslizarGrupo(Mesa m, Lote l, Ficha fi, List<Montagem.Parte> g, Montagem.Pose pose, Function<Montagem.Parte, Montagem.Acabamento> ac,
			double[] corpo, Contexto ctx) {
		for (double[] dl : DESLIZES) {
			Montagem.Pose p = pose;
			if (dl[0] != 0 || dl[1] != 0) {
				Montagem.Pose movida = new Montagem.Pose(pose.x() + dl[0], pose.y(), pose.z() + dl[1], pose.rumo(), pose.inclinacao(), pose.rolagem());
				p = encostar(m, fi, g, movida, ac, ctx);
				if (p == null || !contatosFirmes(m, p, g, ac, ctx)) {
					continue;
				}
			}
			int ini = l.tamanho();
			l.grupo(carros(fi, g, p, ac), ordens(g), p.noMundo(corpo[0], corpo[1], corpo[2]));
			String motivo = Avioes.caber(m, l, ini, ctx);
			if (motivo == null) {
				return p;
			}
			if (!"listra".equals(motivo) && !"sem_bloco_do_meio".equals(motivo)) {
				return null;
			}
		}
		return null;
	}

	/** Os pontos que encostam no chão (dos 3 apoios da pose deitada: as guardas) ficam no firme? */
	static boolean contatosFirmes(Mesa m, PoseNosApoios.Resultado r, List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> ac,
			Contexto ctx) {
		return contatosFirmes(m, r.pose(), partes, ac, ctx);
	}

	/** O mesmo, numa pose. */
	static boolean contatosFirmes(Mesa m, Montagem.Pose pose, List<Montagem.Parte> partes, Function<Montagem.Parte, Montagem.Acabamento> ac, Contexto ctx) {
		for (double[] g : PoseNosApoios.guardas(partes, ac)) {
			double[] w = pose.noMundo(g[0], g[1], g[2]);
			int x = (int) Math.floor(w[0]);
			int z = (int) Math.floor(w[2]);
			if (w[1] - chao(m, ctx).altura(x, z) < 0.06 && !firmeAqui(m, x, z, ctx)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O acabamento de um grupo do partido: de barriga (sem o trem nem o quebrado: o grupo do tonel da asa fica com os tocos do trem
	 * quebrado; sem as rodas), as pontas da quebra rasgadas (a ruptura) e sem a cinta da junta partida; no esmagado, o teto afundado e a
	 * deriva partida; no fogo, a coroa queimada em metade dos tonéis.
	 */
	static Function<Montagem.Parte, Montagem.Acabamento> deBarriga(Ficha fi, List<Montagem.Parte> grupo, Set<Integer> quebras, List<Montagem.Parte> fus) {
		Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
		return p -> {
			Montagem.Acabamento a = base.apply(p).comRodas(2);
			Papel papel = p.secao().papel();
			int am = a.amassado();
			int i = fus.indexOf(p);
			// sem o trem, sem as escadas que descem ao chão (a do turbo-hélice e a embutida do jato regional: a cena que tira o trem tira a
			// escada, a regra da parte b)
			int menos = bits(p.tipo(), "trem", "trem_e", "trem_d", "trem_quebrado", "escada", FamiliasNacionais.ACESSORIO_DA_ESCADA);
			int mais = papel == Papel.TONEL_ASA ? bits(p.tipo(), "trem_quebrado_e", "trem_quebrado_d") : 0;
			if (i >= 0) {
				if (quebras.contains(i)) {
					am = com(am, p, Amassado.Zona.TRASEIRA, "ruptura");
					menos |= bits(p.tipo(), p.virada() ? "cinta_frente" : "cinta_tras");
				}
				if (quebras.contains(i - 1)) {
					am = com(am, p, Amassado.Zona.FRENTE, "ruptura");
				}
			}
			if (fi.esmagado && (papel == Papel.TONEL || papel == Papel.TONEL_ASA || papel == Papel.NARIZ)) {
				am = com(am, p, Amassado.Zona.TETO, "afundado");
			}
			if (fi.esmagado && papel == Papel.DERIVA) {
				am = com(am, p, Amassado.Zona.TETO, "topo_partido");
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(fi.semente ^ (p.ordem() + 7L) * 0x9E3779B97F4A7C15L));
			if (fi.fogo && (papel == Papel.TONEL || papel == Papel.TONEL_ASA) && q.nextBoolean()) {
				am = com(am, p, Amassado.Zona.TETO, "sem_coroa");
			}
			if ((papel == Papel.ASA_INT || papel == Papel.ASA_EXT) && q.nextDouble() < 0.4) {
				am = com(am, p, Amassado.Zona.TRASEIRA, q.nextBoolean() ? "flap_faltando" : (p.secao().lado() > 0 ? "flap_pendurado_avesso" : "flap_pendurado"));
			}
			return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(am), -1, -1,
					a.extrasMais() | mais, a.extrasMenos() | menos);
		};
	}

	/** A seção solta rasgada nas juntas (as formas que preparam a destruição: AmassadoDoAviao), sem a cinta, sem o trem, sem as rodas. */
	static Montagem.Acabamento soltaRasgada(Ficha fi, Montagem.Parte p, Montagem.Acabamento a, SplittableRandom q) {
		Papel papel = p.secao().papel();
		int am = 0;
		switch (papel) {
			case NARIZ -> {
				am = com(am, p, Amassado.Zona.TRASEIRA, "ruptura");
				am = com(am, p, Amassado.Zona.FRENTE, q.nextBoolean() ? "radome_arrancado" : "cabine_estourada");
				am = q.nextBoolean() ? com(am, p, Amassado.Zona.TETO, "afundado") : am;
			}
			case TONEL, TONEL_ASA -> {
				am = com(am, p, Amassado.Zona.FRENTE, "ruptura");
				am = com(am, p, Amassado.Zona.TRASEIRA, "ruptura");
				am = com(am, p, Amassado.Zona.TETO, fi.fogo || q.nextBoolean() ? "sem_coroa" : "afundado");
				am = com(am, p, Amassado.Zona.LADO_E, q.nextBoolean() ? "mossa" : "raspado");
			}
			case CAUDA -> {
				am = com(am, p, Amassado.Zona.FRENTE, "ruptura");
				am = com(am, p, Amassado.Zona.TRASEIRA, q.nextBoolean() ? "cone_arrancado" : "toque_de_cauda");
			}
			case DERIVA -> {
				am = q.nextBoolean() ? com(am, p, Amassado.Zona.TETO, "topo_partido") : am;
				am = com(am, p, Amassado.Zona.TRASEIRA, "leme_caido");
			}
			case ASA_INT -> {
				am = com(am, p, Amassado.Zona.LADO_D, "raiz_rasgada");
				am = com(am, p, Amassado.Zona.LADO_E, "ruptura");
				am = com(am, p, Amassado.Zona.TRASEIRA, q.nextBoolean() ? (p.secao().lado() > 0 ? "flap_pendurado_avesso" : "flap_pendurado") : "flap_faltando");
			}
			case ASA_EXT -> {
				am = com(am, p, Amassado.Zona.LADO_D, "ruptura");
				am = com(am, p, Amassado.Zona.LADO_E, q.nextBoolean() ? "ponta_arrancada" : "ponta_torta");
				am = com(am, p, Amassado.Zona.FRENTE, "bordo_amassado");
			}
			case PROFUNDOR -> {
				am = com(am, p, Amassado.Zona.LADO_D, "raiz_rasgada");
				am = q.nextBoolean() ? com(am, p, Amassado.Zona.TRASEIRA, "flap_faltando") : am;
			}
			case MOTOR -> {
				am = com(am, p, Amassado.Zona.LADO_E, q.nextBoolean() ? "carenagem_faltando" : "carenagem_aberta");
				am = q.nextBoolean() ? com(am, p, Amassado.Zona.FRENTE, "bocal_amassado") : am;
				am = com(am, p, Amassado.Zona.TETO, "pilone_torto");
			}
		}
		int menos = bits(p.tipo(), "cinta_frente", "cinta_tras", "trem", "trem_e", "trem_d", "trem_quebrado", "trem_quebrado_e", "trem_quebrado_d",
				"escorregador", "escada", FamiliasNacionais.ACESSORIO_DA_ESCADA);
		if (papel == Papel.ASA_EXT && q.nextBoolean()) {
			menos |= bits(p.tipo(), "ponta_curva_cima", "ponta_curva_baixo");
		}
		// os acessórios do acabamento que ficam com a seção (a hélice do intermunicipal, os tanques das pontas: a que faltava continua
		// faltando; ⛑ 08/10/2026, a integração do M4A2: sem eles, todo motor solto saía sem a hélice)
		return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(am), -1, -1,
				a.extrasMais() & ~menos, menos);
	}

	/**
	 * O giro de uma seção solta pela forma dela (FormaDaSolta, pelo desenho dela: 'a' é o acabamento, com o que a seção perdeu rasgada)
	 * {rumo, inclinação, rolagem}: a fuselagem roliça de rodas (55%: ±15), de lado (30%) ou virada (15%); a roliça com hastes de rodas
	 * (70%) ou virada (30%), nunca de lado; a deriva deitada de lado; a deriva em T de cabeça para baixo, sobre o profundor; o motor
	 * qualquer; as peças planas e a asa inteira dos pequenos quase deitadas (de costas em 25%). ⛑ 09/10/2026, as fotos do jogo (o mundo
	 * teste_m4u, o teco-teco em (28.982, −22.227)): o giro ia pelo papel, e a asa inteira do teco-teco e do bimotor (o papel TONEL_ASA, "da
	 * fuselagem") ficava de lado em 30% das vezes: a asa de pé, ~11 blocos de altura, como um poste (no QuedasTest, 36 de 2.222 seções
	 * soltas, todas essa asa; o asSecoesSoltasFicamDeitadas). ⛑ A revisão do mesmo dia: a deriva em T do turbo-hélice deitada de lado
	 * ficava com o profundor de pé, ~7,3 blocos, e a cabine e a cauda dos pequenos de lado ficavam na ponta de uma haste ou de um
	 * profundor, a fuselagem até ~1,8 bloco acima do chão (o EM_T e o COM_HASTES). ⛑ A segunda revisão do mesmo dia: o giro é só o COMEÇO
	 * da queda; a secaoSolta acomoda a seção num chão plano (acomodada: ela tomba até o centro de massa ficar em cima do que encosta). Sem
	 * isso, o ruído deste giro deixava a seção equilibrada numa ponta (a cabine do teco-teco virada na ponta de uma haste, a cauda virada
	 * em pé sobre a deriva, a de rodas só na bequilha, a deriva em T numa ponta do profundor, a asa inteira numa ponta); acomodadas, a
	 * cauda virada deita de lado sobre um profundor e a deriva, a cabine virada no teto e numa haste, a de rodas na bequilha e na beira da
	 * frente.
	 */
	static float[] giroDaSolta(Ficha fi, Montagem.Parte p, Montagem.Acabamento a, SplittableRandom q, float rumo) {
		Papel papel = p.secao().papel();
		FormaDaSolta forma = forma(papel, p.tipo(), desenhoDeitado(fi, p, a));
		boolean tubo = forma == FormaDaSolta.ROLICA && papel.daFuselagem();
		boolean hastes = forma == FormaDaSolta.COM_HASTES;
		double u = q.nextDouble();
		float r = (float) (rumo + (q.nextDouble() - 0.5) * (tubo || hastes ? 70 : 80));
		float incl = (float) ((q.nextDouble() - 0.5) * 14);
		float rol;
		if (tubo) {
			rol = (float) (u < 0.55 ? (q.nextDouble() - 0.5) * 30 : u < 0.85 ? (q.nextBoolean() ? 1 : -1) * (80 + q.nextDouble() * 20)
					: 180 + (q.nextDouble() - 0.5) * 30);
		} else if (hastes) {
			rol = (float) ((q.nextDouble() - 0.5) * 30 + (u < 0.7 ? 0 : 180));
		} else if (forma == FormaDaSolta.DERIVA) {
			rol = (float) ((q.nextBoolean() ? 1 : -1) * (84 + q.nextDouble() * 8));
		} else if (forma == FormaDaSolta.EM_T) {
			rol = (float) (180 + (q.nextDouble() - 0.5) * 16);
		} else if (papel == Papel.MOTOR) {
			rol = (float) (q.nextDouble() * 360 - 180);
		} else {
			rol = (float) ((q.nextDouble() - 0.5) * 16 + (u < 0.25 ? 180 : 0));
		}
		return new float[] {r, incl, rol};
	}

	/**
	 * O desenho da seção solta sem giro {a largura (o x do modelo), a altura (o y)}, em blocos: o Carro dela no meio, sem rumo, inclinação
	 * nem rolagem, com o acabamento (o que ela perdeu rasgada: a deriva sem o profundor deixa de ser em T). O mesmo estado do secaoSolta
	 * (o desenho guardado é o mesmo).
	 */
	static double[] desenhoDeitado(Ficha fi, Montagem.Parte p, Montagem.Acabamento a) {
		FamiliaDeAviao.Secao s = p.secao();
		FamiliaDeAviao.Secao noMeio = new FamiliaDeAviao.Secao(s.papel(), s.tipo(), 0, 0, 0, s.rolagem(), s.lado(), s.viravel());
		return medidas(Montagem.carro(new Montagem.Parte(noMeio, p.tipo(), p.ordem(), p.virada(), p.extras()), new Montagem.Pose(0, 0, 0, 0, 0, 0),
				Intermunicipais.coerente(p, a), fi.semente));
	}

	/** {a largura, a altura} do desenho do Carro no espaço do modelo (blocos; o x e o y, sem o giro dele). */
	static double[] medidas(Carro c) {
		float[] m = modelo(c);
		double x0 = Double.MAX_VALUE;
		double x1 = -Double.MAX_VALUE;
		double y0 = Double.MAX_VALUE;
		double y1 = -Double.MAX_VALUE;
		for (int i = 0; i < m.length; i += 3) {
			x0 = Math.min(x0, m[i]);
			x1 = Math.max(x1, m[i]);
			y0 = Math.min(y0, m[i + 1]);
			y1 = Math.max(y1, m[i + 1]);
		}
		return new double[] {x1 - x0, y1 - y0};
	}

	/**
	 * A FORMA DE UMA SEÇÃO SOLTA (⛑ 09/10/2026, as fotos do jogo no mundo teste_m4u; ⚑ proposta do agente): o que manda no giro dela e no
	 * quanto ela pode ficar inclinada deitada no chão (INCLINACAO_MAXIMA):
	 * - ROLICA: a fuselagem (o nariz, a cabine, os tonéis, o tonel da asa dos jatos e do turbo-hélice, a cauda) e o motor: deitada de
	 *   rodas, de lado ou virada (a rolagem é livre: um tubo rola), o EIXO (o comprimento, o z do modelo) quase na horizontal;
	 * - PLANA: a peça plana (a asa de dentro e a de fora, o profundor) e a ASA INTEIRA dos pequenos (o tonel da asa do teco-teco e do
	 *   bimotor: as duas metades numa seção só, larga ASA_INTEIRA vezes o comprimento ou mais): deitada ou de costas, o PLANO dela (o y do
	 *   modelo é a normal) quase na horizontal;
	 * - DERIVA: a deriva, uma placa em pé no avião: deitada de lado (a normal é o x do modelo) quase na horizontal;
	 * - EM_T (a revisão de 09/10/2026): a deriva com o PROFUNDOR EM T (a do turbo-hélice, o desenho largo ao menos EM_T vezes a altura: 7,3
	 *   blocos de profundor contra 3,7 a 5,1 de deriva). Deitada de lado, o profundor ficava de pé, ~7,3 blocos, e a deriva em balanço no
	 *   meio dele; agora de cabeça para baixo, o T invertido (⊥) sobre o profundor: o PLANO do profundor (o y do modelo é a normal) quase na
	 *   horizontal, e a deriva para cima. Sem o profundor (rasgado), é a DERIVA;
	 * - COM_HASTES (a revisão de 09/10/2026): a roliça com hastes ou profundores finos que saem muito da fuselagem (o desenho largo mais de
	 *   COM_HASTES vezes a altura: a cabine do teco-teco, 5,3 a 5,8 blocos de hastes contra 1,6 de altura; a cauda do teco-teco, 3,4
	 *   contra 1,4 a 1,9; a do bimotor, 4,3 contra 2,2). De lado, ela ficava na ponta da haste ou do profundor de baixo, a fuselagem até
	 *   ~1,8 bloco acima do chão; agora de rodas ou virada, nunca de lado (o EIXO quase na horizontal, como a roliça). As roliças lisas
	 *   ficam até ~1,2 (o tonel da asa do turbo-hélice, o motor do jato regional). O motor fica de fora: ele rola livre.
	 */
	enum FormaDaSolta {
		ROLICA, PLANA, DERIVA, EM_T, COM_HASTES
	}

	/** A seção do tonel da asa larga ao menos isto vezes o comprimento é a asa inteira (a dos pequenos: o teco-teco 6,3, o bimotor 5,1). */
	static final double ASA_INTEIRA = 2.5;
	/** A deriva cujo desenho é largo ao menos isto vezes a altura tem o profundor em T (EM_T; as derivas sem ele, até 0,3). */
	static final double EM_T = 0.8;
	/** A roliça cujo desenho é largo mais que isto vezes a altura tem hastes (COM_HASTES; as lisas, até ~1,2; as com hastes, 1,9 ou mais). */
	static final double COM_HASTES = 1.5;
	/**
	 * A INCLINAÇÃO MÁXIMA de uma seção solta deitada, por forma (graus; ⚑ proposta do agente): a roliça e a roliça com hastes, o eixo até
	 * 20 da horizontal; a plana, a deriva e a deriva em T, o plano até 20 do chão (deitada ou de costas; encostada no amassado, na ponta do
	 * flape); a deriva em T, de cabeça para baixo. Acomodadas (acomodada, a segunda revisão de 09/10/2026), elas ficam até ~18 (a cauda na
	 * bequilha e na beira da frente, a cabine virada no teto e numa haste); a deriva em T com o leme caído tomba de frente ou de trás sobre
	 * a ponta da deriva (o centro de massa sai de cima da corda do profundor: o plano dele a ~56 graus, e ela mais baixa que de cabeça para
	 * baixo, 3,4 blocos contra 5,1), e o QuedasTest a aceita assim. Desde a terceira revisão do mesmo dia, a secaoSolta confere o limite: a
	 * acomodada que passa dele vai pela pose reta (acomodadaDeitada), e o tombo no chão do lugar que passa dele é recusado (noChaoDoLugar;
	 * deitadas sobre um degrau, elas ficam até ~19,9). De lado, nenhuma seção solta fica mais alta que 1,2 vez a altura dela
	 * deitada mais meio bloco (o QuedasTest; o motor, que rola livre, fica de fora). As que ficam de pé ou cravadas de propósito não contam:
	 * o nariz cravado (a inclinação da queda, no buraco) e a cauda de pé (o grupo da cauda, da deriva e dos profundores).
	 */
	static final double[] INCLINACAO_MAXIMA = {20, 20, 20, 20, 20};

	/** A forma da seção solta pelo papel, pelo tipo e pelo desenho dela sem giro ({a largura, a altura}: desenhoDeitado). */
	static FormaDaSolta forma(Papel papel, TipoDeCarro tipo, double[] desenho) {
		if (papel == Papel.DERIVA) {
			return desenho[0] >= EM_T * desenho[1] ? FormaDaSolta.EM_T : FormaDaSolta.DERIVA;
		}
		if (papel.espelhada() || papel == Papel.TONEL_ASA && tipo.largura >= ASA_INTEIRA * tipo.comprimento) {
			return FormaDaSolta.PLANA;
		}
		return papel != Papel.MOTOR && desenho[0] > COM_HASTES * desenho[1] ? FormaDaSolta.COM_HASTES : FormaDaSolta.ROLICA;
	}

	/** A forma de uma seção posta (o desenho dela no espaço do modelo, sem o giro). */
	static FormaDaSolta forma(Papel papel, Carro c) {
		return forma(papel, c.tipo(), medidas(c));
	}

	/**
	 * A INCLINAÇÃO de uma seção posta (graus), pela forma dela: a roliça (lisa ou com hastes), o eixo (o z do modelo) contra a horizontal;
	 * a plana, o plano (a normal, o y do modelo) contra o chão, de rodas ou de costas; a deriva, o plano dela (a normal, o x do modelo)
	 * contra o chão; a deriva em T, o plano do profundor (o y do modelo) contra o chão, de cabeça para baixo (de pé, o T, conta 180 menos o
	 * ângulo: a deriva para baixo, apoiada na ponta). A roliça com hastes de lado não é a inclinação: é a altura (o QuedasTest confere a
	 * altura de lado de toda seção solta contra a dela deitada; a metade do partido tomba pelos 3 apoios e pode ficar apoiada na ponta do
	 * profundor e na fuselagem, ~50 graus de rolagem e baixa).
	 */
	static double inclinacao(Carro c, FormaDaSolta f) {
		Postura.Matriz m = Postura.matriz(c);
		double[] o = m.noMundo(0, 0, 0);
		double[] e = switch (f) {
			case ROLICA, COM_HASTES -> m.noMundo(0, 0, 1);
			case PLANA, EM_T -> m.noMundo(0, 1, 0);
			case DERIVA -> m.noMundo(1, 0, 0);
		};
		double n = Math.sqrt((e[0] - o[0]) * (e[0] - o[0]) + (e[1] - o[1]) * (e[1] - o[1]) + (e[2] - o[2]) * (e[2] - o[2]));
		if (f == FormaDaSolta.EM_T) {
			// de cabeça para baixo: o y do modelo para baixo (o ângulo dele com o "para baixo")
			return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, -(e[1] - o[1]) / n))));
		}
		double y = Math.abs(e[1] - o[1]) / n;
		return f == FormaDaSolta.ROLICA || f == FormaDaSolta.COM_HASTES ? Math.toDegrees(Math.asin(Math.min(1, y))) : Math.toDegrees(Math.acos(Math.min(1, y)));
	}

	/** A chance do D2 dos pequenos (as PEQUENAS) ser o CAPOTADO, antes do partido (proposta do agente; o plano, 5: "o virado pelo vento"). */
	static final double CAPOTADO = 0.5;
	/** Os 3 apoios do avião virado (a família os declara: o topo das asas e o da deriva; o IntermunicipalTest mede a pose). */
	static final List<String> APOIOS_DO_CAPOTADO = List.of("topo_asa_e", "topo_asa_d", "topo_deriva");

	/**
	 * O CAPOTADO do pequeno (o teco-teco e o bimotor virados pelo vento; a parte b: o oTecoTecoCapotadoEPilonadoPelosTresApoios): o avião
	 * inteiro de rodas para cima, pela pose dos 3 apoios no topo das asas e da deriva (a faixa CAPOTADO; o centro de massa decide se o capô
	 * encosta), o teto da cabine afundado e a hélice torta (ou a que faltava). O pilonado (o nariz enterrado) não: ele pede o chão mole, e
	 * aqui nada entra no chão. Sem os apoios do virado na família, não capota.
	 */
	static boolean capotado(Mesa m, Ficha fi, double x, double z, float rumo, Contexto ctx) {
		for (String a : APOIOS_DO_CAPOTADO) {
			if (fi.f.apoio(fi.n, a) == null) {
				return false;
			}
		}
		Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
		Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
			Montagem.Acabamento a = base.apply(p);
			Papel papel = p.secao().papel();
			if (papel == Papel.NARIZ) {
				a = a.comAmassado(com(a.amassado(), p, Amassado.Zona.TETO, "afundado"));
				// a hélice da cabine (o teco-teco) torta, se ainda está lá; a que faltava, com o capô arrancado, fica
				if (Amassado.forma(a.amassado(), Amassado.Zona.FRENTE) != AmassadoDoAviao.RADOME_ARRANCADO) {
					a = a.comAmassado(com(a.amassado(), p, Amassado.Zona.FRENTE, "radome_rachado"));
				}
			}
			if (papel == Papel.MOTOR) {
				a = a.comAmassado(com(a.amassado(), p, Amassado.Zona.FRENTE, "bocal_amassado"));
			}
			return a.comPorta(-1, a.portaFaltando());
		};
		return deRodas(m, fi, fi.partes, ac, APOIOS_DO_CAPOTADO, List.of(), null, x, z, rumo, ctx, "capotado", null, PoseNosApoios.Faixa.CAPOTADO);
	}

	/** A família de uma seção só (o teco-teco): o D2 é a seção virada (capotada, de rodas para cima) ou de nariz no chão, solta. */
	static boolean solto(Mesa m, Ficha fi, double x, double z, float rumo, Contexto ctx) {
		Lote l = new Lote(chao(m, ctx));
		Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
		SplittableRandom q = fi.q;
		boolean capotado = q.nextDouble() < 0.6;
		String jeito = capotado ? "capotado" : "pilonado";
		for (Montagem.Parte p : fi.partes) {
			Montagem.Acabamento a = soltaRasgada(fi, p, base.apply(p), q);
			float rol = capotado ? (float) (180 + (q.nextDouble() - 0.5) * 20) : (float) ((q.nextDouble() - 0.5) * 20);
			float incl = capotado ? (float) ((q.nextDouble() - 0.5) * 10) : (float) -(45 + 25 * q.nextDouble());
			double[] w = new Montagem.Pose(x, 0, z, rumo, 0, 0).noMundo(p.secao().x(), 0, p.secao().z());
			secaoSolta(m, l, fi, p, a, rumo, incl, rol, w[0], w[2], 6, ctx, false);
		}
		if (l.tamanho() == 0) {
			return false;
		}
		pecasPerto(m, l, fi, new double[] {x, 0, z}, meioComprimento(fi.f, fi.n), PECAS_D1, false, ctx);
		Aviao a = resumo(m, fi, jeito, new double[] {x, chao(m, ctx).altura(x, z), z}, rumo, null, null, Double.NaN, null, false);
		return Avioes.por(m, l, a, ctx);
	}

	// ============================================================================================ o D3

	/**
	 * A ORDEM DE SEMPRE do destroçado (o aeroporto, o ermo e a pista de terra: tDoPapel), uma instância só: o destroçado compara por ela, e
	 * com ela a cauda de pé fica no trecho de antes, sorteado do mesmo jeito (o hash de antes do ermo: QuedasTest.osPlanosDoErmoSaoOsDeAntes).
	 */
	static final Function<Papel, double[]> ORDEM_DE_SEMPRE = CenasDosAvioes::tDoPapel;

	/** O t do caminho de cada papel no destroçado ({de, até}: o estudo da destruição, 5.2). */
	static double[] tDoPapel(Papel p) {
		return switch (p) {
			case MOTOR -> new double[] {0.15, 0.45};
			case ASA_INT, ASA_EXT, PROFUNDOR -> new double[] {0.35, 0.70};
			case CAUDA, DERIVA -> new double[] {0.60, 0.85};
			default -> new double[] {0.70, 1.0};
		};
	}

	/**
	 * O D3 DESTROÇADO: o campo de destroços do primeiro toque (sx, sz), na direção (dx, dz), por 'comp' blocos. Cada seção sozinha no t do
	 * papel dela, de lado a σ = 3 + 0,08·d; a cauda de pé em 60% (a cauda, a deriva e os profundores juntos, deitados pelos 3 pontos de
	 * baixo); no acidente com o 'fogo' (o centro do destroço principal), o tonel da asa nele. Sem direção (dx = dz = 0: o "atingido"), em
	 * volta do ponto, a 'comp' (o raio da cratera) mais de 2 a 14. De 12 a 30 peças e de 30 a 90 miúdos ao longo do caminho. Põe se ao
	 * menos metade das seções coube.
	 */
	static boolean destrocado(Mesa m, Ficha fi, double sx, double sz, double dx, double dz, double comp, double[] fogo, Contexto ctx, String jeito) {
		return destrocado(m, fi, sx, sz, dx, dz, comp, fogo, ctx, jeito, ORDEM_DE_SEMPRE);
	}

	/**
	 * O mesmo, com a ORDEM do campo ('ordem': o t de cada papel, {de, até}; M4A2h-d, 10/10/2026: o plano do M4A2h, 3.9, "o tDoPapel vira
	 * parâmetro"). O aeroporto, o ermo e a pista de terra usam a de sempre (tDoPapel: os motores no começo); a saída da queda na metrópole,
	 * a da cidade (QuedasNaMetropole.ordem: os motores jogados para a frente, a cauda ficando para trás).
	 */
	static boolean destrocado(Mesa m, Ficha fi, double sx, double sz, double dx, double dz, double comp, double[] fogo, Contexto ctx, String jeito,
			Function<Papel, double[]> ordem) {
		SplittableRandom q = fi.q;
		boolean radial = dx == 0 && dz == 0;
		float rumo = radial ? (float) (q.nextDouble() * 360) : Trens.rumo(dx, dz);
		double[] lado = {-dz, dx};
		Function<Montagem.Parte, Montagem.Acabamento> base = acabamento(fi);
		Lote l = new Lote(chao(m, ctx));
		boolean dePe = q.nextDouble() < DE_PE;
		List<Montagem.Parte> cauda = new ArrayList<>();
		if (dePe) {
			for (Montagem.Parte p : fi.partes) {
				Papel papel = p.secao().papel();
				if (papel == Papel.CAUDA || papel == Papel.DERIVA || papel == Papel.PROFUNDOR) {
					cauda.add(p);
				}
			}
			if (parte(cauda, Papel.CAUDA, 0) == null || parte(cauda, Papel.DERIVA, 0) == null) {
				cauda.clear();
			}
		}
		int postas = 0;
		int pedidas = 0;
		double[] principal = fogo;
		if (!cauda.isEmpty()) {
			pedidas++;
			Function<Montagem.Parte, Montagem.Acabamento> ac = p -> {
				Montagem.Acabamento a = base.apply(p);
				int am = p.secao().papel() == Papel.CAUDA ? com(0, p, Amassado.Zona.FRENTE, "ruptura") : 0;
				return new Montagem.Acabamento(a.cor(), a.cor2(), a.variante(), a.ferrugem(), a.vidro(), 2, p.tipo().filtrar(am), -1, -1, 0,
						bits(p.tipo(), "cinta_frente", "cinta_tras"));
			};
			// a cauda de pé tenta CAUDA_DE_PE lugares do trecho dela (o AvioesTest: de uma vez só, ela ficava de pé em 42% e não nos 60%)
			boolean emPe = false;
			for (int vez = 0; vez < CAUDA_DE_PE && !emPe; vez++) {
				double[] tc = ordem == ORDEM_DE_SEMPRE ? null : ordem.apply(Papel.CAUDA);
				double t = tc == null ? 0.6 + 0.25 * q.nextDouble() : tc[0] + (tc[1] - tc[0]) * q.nextDouble();
				double[] w = ponto(sx, sz, dx, dz, lado, comp, t, q, radial);
				float rg = (float) (rumo + (q.nextDouble() - 0.5) * 80);
				PoseNosApoios.Resultado r = deitar(m, cauda, ac, w[0], w[1], rg, false, ctx);
				if (apoiosDoDeitado(m, r, ctx) == null || !contatosFirmes(m, r, cauda, ac, ctx)) {
					m.recusa("cauda_de_pe_sem_apoio");
					continue;
				}
				Montagem.Pose pose = encostar(m, fi, cauda, r.pose(), ac, ctx);
				if (pose == null) {
					m.recusa("cauda_de_pe_no_chao_mole");
					continue;
				}
				emPe = deslizarGrupo(m, l, fi, cauda, pose, ac, corpo(cauda), ctx) != null;
			}
			if (emPe) {
				postas++;
			} else {
				cauda.clear();
			}
		}
		for (Montagem.Parte p : fi.partes) {
			if (cauda.contains(p)) {
				continue;
			}
			pedidas++;
			Papel papel = p.secao().papel();
			double[] w;
			if (papel == Papel.TONEL_ASA && fogo != null) {
				w = fogo;
			} else {
				double[] t = ordem.apply(papel);
				w = ponto(sx, sz, dx, dz, lado, comp, t[0] + (t[1] - t[0]) * q.nextDouble(), q, radial);
			}
			Montagem.Acabamento a = soltaRasgada(fi, p, base.apply(p), q);
			float[] g = giroDaSolta(fi, p, a, q, rumo);
			if (secaoSolta(m, l, fi, p, a, g[0], g[1], g[2], w[0], w[1], 10, ctx)) {
				postas++;
				if (papel == Papel.TONEL_ASA && principal == null) {
					principal = w;
				}
			}
		}
		if (postas * 2 < pedidas) {
			m.recusa("destrocado_sem_lugar");
			return false;
		}
		if (principal == null) {
			principal = ponto(sx, sz, dx, dz, lado, comp, 0.85, q, radial);
		}
		// as peças ao longo do caminho (as rodas e os painéis em todo ele, as pernas no começo, as poltronas e os contêineres no fim)
		SplittableRandom qp = new SplittableRandom(q.nextLong());
		int np = semPecas(fi) ? 0 : PECAS_D3[0] + qp.nextInt(PECAS_D3[1] - PECAS_D3[0] + 1);
		boolean largo = FamiliasInternacionais.JATO_LARGO.equals(fi.f.id());
		for (int k = 0; k < np; k++) {
			Pedido pe = pedido(fi, qp, false, largo);
			double t = switch (pe.tipo()) {
				case PECA_PERNA, PECA_PERNA_LARGA -> 0.15 + 0.3 * qp.nextDouble();
				case PECA_POLTRONAS, PECA_CONTEINER -> 0.6 + 0.4 * qp.nextDouble();
				default -> qp.nextDouble();
			};
			long s = qp.nextLong();
			float rr = (float) (qp.nextDouble() * 360);
			for (int tent = 0; tent < 4; tent++) {
				double[] w = ponto(sx, sz, dx, dz, lado, comp, t, qp, radial);
				boolean queima = fi.fogo && Math.hypot(w[0] - principal[0], w[1] - principal[1]) < 18;
				if (peca(m, l, pe.tipo(), w[0], w[1], rr, pe.rolagem(), pe.rodas(), pe.extras(), pe.cor(), ferrugemDaPeca(fi, queima), s, ctx, Double.NaN)) {
					break;
				}
			}
		}
		SplittableRandom qm = new SplittableRandom(q.nextLong());
		int nm = MIUDOS_D3[0] + qm.nextInt(MIUDOS_D3[1] - MIUDOS_D3[0] + 1);
		List<double[]> pts = new ArrayList<>();
		for (int k = 0; k < nm; k++) {
			pts.add(ponto(sx, sz, dx, dz, lado, comp, qm.nextDouble(), qm, radial));
		}
		miudos(m, l, qm, pts, ctx);
		if (fi.fogo && fi.cena != Cena.ACIDENTE) {
			double raio = Math.max(5, Math.min(25, meiaEnvergadura(fi.f, fi.n) * (0.6 + 0.4 * q.nextDouble())));
			l.fogo = new Avioes.Fogo(principal[0], principal[1], raio, fi.semente ^ 0xF060L, ctx.hangar(), -1);
		}
		Aviao a = resumo(m, fi, jeito, new double[] {principal[0], chao(m, ctx).altura(principal[0], principal[1]), principal[1]}, rumo, null, null,
				Double.NaN, null, false);
		return Avioes.por(m, l, a, ctx);
	}

	/**
	 * O ponto do campo de destroços no t (de 0 a 1) do caminho, de lado pela normal de σ = 3 + 0,08·d ({x, z}); no "atingido", em volta do
	 * ponto (o comp é o raio da cratera).
	 */
	static double[] ponto(double sx, double sz, double dx, double dz, double[] lado, double comp, double t, SplittableRandom q, boolean radial) {
		double g = gauss(q);
		if (radial) {
			double ang = q.nextDouble() * 2 * Math.PI;
			double r = comp + 2 + Math.abs(g) * 6;
			return new double[] {sx + Math.cos(ang) * r, sz + Math.sin(ang) * r};
		}
		double d = t * comp;
		double sigma = 3 + 0.08 * d;
		return new double[] {sx + dx * d + lado[0] * g * sigma, sz + dz * d + lado[1] * g * sigma};
	}

	/** Um sorteio normal (Box-Muller), cortado em ±2,5. */
	static double gauss(SplittableRandom q) {
		double u = Math.max(1e-9, q.nextDouble());
		double v = q.nextDouble();
		return Math.max(-2.5, Math.min(2.5, Math.sqrt(-2 * Math.log(u)) * Math.cos(2 * Math.PI * v)));
	}
}
