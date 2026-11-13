package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.FaixaDoAviao.Estado;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Destroco;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Lugar;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Marca;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.NoChunk;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Objeto;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Parada;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.PoseDaCauda;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regra;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regras;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.estrada.ObrasDoTrilho;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * A QUEDA DE AVIÃO DENTRO DA METRÓPOLE (M4A2h-a, 10/10/2026; QuedaNaMetropole, FaixaDoAviao, o passo 6 da PlantaDaMetropole; o plano do
 * M4A2h, 5.2, com a crítica, 1 a 12 e 14). Nos 5 mundos do FerroviasTest (98 × 98 km, os vulcões, a malha ferroviária e os aeroportos,
 * o chão de relevo calibrado pelo jogo), pelo Rodovias de verdade (a planta como o jogo a faz: as rodovias da cidade com o acesso do
 * aeroporto e o sítio dele), com a chave "todas" (toda metrópole com a queda: as 609), confere os testes 1 a 11 do plano:
 * 1. uma em vinte: a fração das sorteadas pelo dado (sem a chave) a até 3 desvios de 5%; a prova, a chance de 10%;
 * 2. as outras dezenove ficam iguais: o HASH DE ANTES (HashDeAntes, tirado no main antes de qualquer mudança): a planta e a sinalização de 3
 *    metrópoles sem a queda e de 2 vilas e 300 desenhos (o projetar não mudou com a extração do desenho cru); a prova, a chave ligada (as 3
 *    com a queda) muda o hash (o plano, 5.2, pedia o dado "tem queda" tirado num canal comum; o Povoados.dado é uma conta sem estado, e
 *    tirá-lo noutro canal não mexe em nenhum outro sorteio: aquela prova não reprovaria);
 * 3. toda sorteada acha caminho (nos mundos e com a chave; os motivos de cada recusa; o jeito sorteado acha em 99% ou mais, a meta da
 *    crítica, 3); a prova, 1 tentativa só e sem trocar de jeito; e o plano sem lugar não sai pelo queda() da planta (a planta fica a de
 *    antes), com a mesma prova;
 * 4. longe de quê: cada linha da tabela 3.3 na UNIÃO do que o plano escreve ou põe (a crítica, 3: o núcleo, os montes, os lugares das peças,
 *    onde caem as peças do voo), mais o voo sobre a praça e a linha acima do chão (a crítica, 4); a prova de cada uma, a regra desligada;
 * 5. a mesma queda em qualquer ordem (outra instância, as cidades na ordem inversa) e o índice por chunk igual à conta; a prova, outra
 *    cidade e o índice deslocado de um chunk;
 * 6. a conta igual em toda máquina (a crítica, 12): nenhuma trigonometria nem potência do Math nas classes novas (o fonte lido) e o hash de
 *    500 planos fixo; a prova, um Math.sin no texto;
 * 7. a variedade (o detalhe de todos vira padrão): as chances do jeito, da família, da cauda, da silhueta e do lado da asa a até 3 desvios,
 *    nenhum detalhe em todas; a prova, o jeito fixo;
 * 8. a linha se lê e o avião para no chão: o corte de cada alto cortado na faixa da linha, o primeiro toque de 12 a 70, 2 prédios ou mais
 *    antes de T, S sempre de T em diante; as provas, a força gasta no voo e a regra dos rasantes desligada;
 * 9. os canais 1650 a 1699 sem par repetido e nenhum de outra tabela; a prova, um par repetido e um canal das quedas do ermo;
 * 10. as explosões fora da faixa (na cidade da queda; nas outras, a lista igual: o teste 2); a prova, o filtro desligado;
 * 11. o custo: os tetos do plano (4.9): o caminho 50 ms e o plano 300 ms no pior (as cidades mais lentas medidas de novo, a menor de 3
 *     rodadas), a mediana do caminho; e o teto das medidas do chão cru.
 * E mais: o degradê do dono (a resposta 2), a silhueta do dono (a resposta 3), a API do plano (o que as partes b, c e d leem; desde a
 * revisão de 10/10/2026, também S: o lote aberto arrasado e S como lugar de peça, com a prova), pela avenida o deslize na avenida (a
 * crítica, 6, com a prova) e a crista entre as amostras do chão cru (a crítica, 4b, com a prova). Desde a segunda revisão (10/10/2026),
 * cada um com a prova: o motor que sai num prédio (D 3.2), o E sem armação como o arrasado da asa (a crítica, 1), os postes da rua pela
 * pegada inteira (o plano, 3.7) e o plano sem lugar fora do queda() da planta. Desde a integração do M4A2h (10/10/2026), cada um com a
 * prova: a silhueta legível e o fogo atrás do nariz; e, desde a revisão dela, o leito da cauda presa e a laje solta pelas regras do plano
 * (oLeitoEALajeDoPlano, com a presa por família). Desde a parte e (10/10/2026): a caixa do roteiro m4a2h-metropole pela semente do
 * jogo (aCaixaDoRoteiroPelaSementeDoJogo: a lista exata das sorteadas, A e B; a prova, a semente seguinte). As medidas saem como
 * [medida] (docs/arquitetura/08-cidades-e-estradas.md, "A queda de avião dentro da metrópole").
 */
class QuedaNaMetropoleTest {
	static final long[] SAIS = {11, 22, 33, 44, 55};
	static final int LADO = 98304;
	static final double[] PESOS = {25, 25, 25, 25};
	/** Quantos planos o hash fixo da crítica, 12, junta (os primeiros, na ordem dos mundos e das células). */
	static final int PLANOS_DO_HASH = 500;
	/**
	 * O HASH DOS 500 PLANOS (a crítica, 12), fixado no fim da parte a (10/10/2026): a conta do plano não pode mudar sem querer (as partes b, c e
	 * d só leem o plano). Mudou de propósito: o número novo vai aqui, com o porquê.
	 * ⛑ 10/10/2026, a revisão da parte a (era 0x0BA18EB710880000L): o chão cru pelo teto das células debaixo do eixo e da ponta da asa (as
	 * recusas pelo chão cru de 14 a 18, e outros lugares aceitos nessas cidades) e o lote aberto arrasado (o parque e o estacionamento onde a
	 * fuselagem passa no chão; S num deles não é mais a parada no prédio).
	 * ⛑ 10/10/2026, a segunda revisão da parte a (era 0x9C78E9801E65EB70L): o motor sai no prédio que o arrancou (o miolo dele somado no
	 * prédio inteiro, através dos grupos de τ: antes, contado só dentro de cada grupo, nenhum saía num prédio; os rasgos caíram de 1.088
	 * para 703), o E sem armação é o arrasado da asa (a crítica, 1: 428 prédios) e a silhueta recalibrada (0,66 → 0,9: de 14,8 de volta a
	 * 20,5% das quedas).
	 * ⛑ 10/10/2026, a integração do M4A2h (era 0x81597FAAD8C3BE7CL): a tabela da FaixaDoAviao pelo desenho (a deriva do jato médio, o
	 * comprimento do jato largo até a ponta da deriva, onde cada lâmina e o tonel da asa ficam atrás do nariz por variante, o grupo da cauda),
	 * a silhueta pela nota (de frente, com a deriva debaixo do telhado), o centro do fogo atrás do nariz e o leito da cauda presa.
	 * ⛑ 11 e 15/10/2026, a catástrofe (era 0x3DCEB016F0A3AD67L): a faixa larga (o impacto, a asa no deslize, o leque largo de beira em onda e
	 * ponta em arco), o fogo espalhado, o degradê forte, a asa que arranca e a cama da cauda de pé.
	 * ⛑ 16/10/2026, o M4A3 (era 0x1670BCC282AA849EL): o presídio no quarteirão do anel de fora de metade das metrópoles (os lotes dele saem
	 * e entra o PRESIDIO): a queda dessas cidades vê o presídio no caminho. As cidades sem presídio dão os planos de antes (a planta delas é
	 * a de antes: o PresidioNaMetropoleTest e o asOutrasDezenoveFicamIguais).
	 * ⛑ 16/10/2026, o presídio FORA da cidade (era 0x026869165C23D581L): a ressalva do dono ("jamais seria construído um presídio no meio
	 * de prédios comerciais"); o quarteirão volta a ser o de antes, e o hash VOLTA ao de antes do M4A3, o mesmo número: a prova de que a
	 * cidade voltou à planta de antes onde ele estava.
	 */
	static final long HASH_DOS_PLANOS = 0x1670BCC282AA849EL;
	/** O HASH DE ANTES (HashDeAntes), tirado no main antes de qualquer mudança (10/10/2026): {a planta, a sinalização} das 3 metrópoles. */
	static final long[][] HASH_DAS_METROPOLES = {{0x8245D51585EC0728L, 0xFB590984648367B1L}, {0xE9456E97AFA9EA4EL, 0x1DBE25093572A166L},
			{0xED6266854E111D14L, 0xDE40398A6AF497D3L}};
	static final long[] HASH_DAS_VILAS = {0x79BB2D49F915F6F4L, 0x19D443350724E72AL};
	static final long HASH_DOS_DESENHOS = 0x9F01D62F0D71431DL;
	/**
	 * O teto das medidas do chão cru de uma cidade (o teto das células debaixo do eixo e da ponta da asa, a cada bloco: a revisão, 10/10/2026;
	 * a primeira medida, 300 na mediana e 795 no pior, nos 5 mundos).
	 */
	static final int MEDIDAS_DO_CHAO_CRU = 1000;

	/** O que cada queda dos mundos deixou para os testes (o plano inteiro só dos primeiros: a memória). */
	record Resumo(long sal, Povoado m, boolean sorteada, Plano plano, long assinatura, double msDoCaminho, double msDoPlano,
			Map<String, Integer> motivos, Map<String, List<String>> problemas) {
	}

	static final List<Resumo> RESUMOS = new ArrayList<>();
	static final Map<Long, Rodovias> MUNDOS = new LinkedHashMap<>();
	static final int GUARDADOS = 40;
	static int metropoles;

	static Rodovias mundo(long sal) {
		return new Rodovias(HashDeAntes.povoados(sal), RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> PESOS, true);
	}

	/**
	 * A planta da metrópole como o jogo a faz (as rodovias da cidade com o acesso do aeroporto, o sítio dele, o greide do mundo), com as
	 * regras dadas, sem guardar no Rodovias (a memória dos testes): o plano da queda da sorteada, com o sem lugar (o quedaSorteada; null
	 * se ela não tem). O queda() da planta, o das partes b, c e d, é null no sem lugar (o planoSemLugar confere).
	 */
	static Plano plano(Rodovias r, Povoado m, Regras regras) {
		return planta(r, m, regras).quedaSorteada();
	}

	static PlantaDaMetropole planta(Rodovias r, Povoado m, Regras regras) {
		return PlantaDaMetropole.de(m, r.povoados(), r.greide(), r.rodoviasDaCidade(m), PESOS, r.aeroportos().aeroportos().sitio(m), regras);
	}

	static List<Povoado> metropoles(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	@BeforeAll
	static void medir() {
		long t0 = System.nanoTime();
		for (long sal : SAIS) {
			Rodovias r = mundo(sal);
			MUNDOS.put(sal, r);
			for (Povoado m : metropoles(r)) {
				metropoles++;
				Plano q = plano(r, m, Regras.PADRAO.comTodas(true));
				boolean sorteada = QuedaNaMetropole.tem(r.povoados(), m, Regras.PADRAO);
				Map<String, List<String>> problemas = new TreeMap<>();
				if (!q.semLugar()) {
					problemas.put("longe", longeDeQue(r, q, Set.of()));
					problemas.put("explosoes", explosoes(q));
					problemas.put("linha", linha(q));
					problemas.put("api", api(q));
				}
				RESUMOS.add(new Resumo(sal, m, sorteada, RESUMOS.size() < GUARDADOS ? q : null, HashDeAntes.hash(q.assinatura()), q.msDoCaminho(),
						q.msDoPlano(), q.motivos(), problemas));
				ALEM.add(q.semLugar() ? null : new Leve(q));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a queda na metrópole: %d metrópoles nos %d mundos, todas com a queda (a chave), %.1f s%n", metropoles,
				SAIS.length, (System.nanoTime() - t0) / 1e9);
	}

	/** O que a variedade e as medidas leem de cada plano (sem a planta: a memória). */
	record Leve(Jeito jeito, Jeito jeitoSorteado, String familia, boolean doAeroporto, Lugar lugar, double rumoNaGrade, int primeiraAsa,
			Parada parada, boolean silhueta, boolean silhuetaSorteada, PoseDaCauda cauda, Map<String, Integer> classes, int golpeados, int trocados,
			int tiradas, long medidas, double deslize, double voo, double primeiroToque, double[] degrade, boolean comFogo, int montes,
			int destrocos, int tentativa, Map<String, Integer> tipos, double daBorda, double naAvenida, String loteDeS, boolean pecaEmS,
			int[] motores, int separados, List<double[]> leituras, double[] fogoAtras, String predioDaPresa) {
		Leve(Plano q) {
			this(q.jeito(), q.jeitoSorteado(), q.familia(), q.doAeroporto(), q.lugar(), QuedaNaMetropoleTest.rumoNaGrade(q),
					QuedaNaMetropoleTest.primeiraAsa(q), q.ondeParou(), QuedaNaMetropoleTest.silhueta(q), q.silhuetaSorteada(), q.cauda().pose(),
					QuedaNaMetropoleTest.classes(q), QuedaNaMetropoleTest.golpeados(q), q.estadosTrocados().size(), q.explosoesTiradas().size(),
					q.medidasDoChaoCru(), q.sParada() - q.sToque(), q.voo(), q.primeiroToque(), QuedaNaMetropoleTest.degrade(q), q.fogo().tem(),
					q.montes().size(), q.destrocos().size(), q.tentativa() + (q.jeitosTentados() - 1) * q.cidade().regras.tentativas(),
					QuedaNaMetropoleTest.tipos(q), QuedaNaMetropoleTest.daBorda(q),
					q.jeito() == Jeito.AVENIDA ? QuedaNaMetropoleTest.naAvenida(q) : Double.NaN, QuedaNaMetropoleTest.loteDeS(q),
					q.lugarDePeca((int) Math.floor(q.parada()[0]), (int) Math.floor(q.parada()[2])), QuedaNaMetropoleTest.motores(q),
					(int) q.cortes().stream().filter(Corte::separado).count(), QuedaNaMetropoleTest.leituras(q), QuedaNaMetropoleTest.fogoAtras(q),
					QuedaNaMetropoleTest.predioDaPresa(q));
		}
	}

	/**
	 * O prédio da cauda presa com o leito (a revisão da integração, 11/10/2026): "o tipo de N andares, no telhado" quando o leito
	 * fica no andar de cima (o corte só tirou o que estava acima da laje do teto: a laje mais alta do desenho cru debaixo do leito é a do
	 * último andar), ou "o tipo de N andares, M andares abaixo do teto"; null sem a presa com o leito.
	 */
	static String predioDaPresa(Plano q) {
		QuedaNaMetropole.Cauda ca = q.cauda();
		if (ca.pose() != PoseDaCauda.PRESA || Double.isNaN(ca.x())) {
			return null;
		}
		Corte co = q.corte(ca.predio());
		Predio p = co.predio();
		// o andar da laje do leito, pela mesma conta da parte b (o corte mais baixo do leito, descido até a laje do andar de baixo)
		Volume v = Arquiteto.desenhoCru(p).volume();
		int menor = Integer.MAX_VALUE;
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (!ca.noLeito(p.x0() + x, p.z0() + z)) {
					continue;
				}
				for (int y = 1; y < v.altura; y++) {
					if (v.em(x, y, z).solida() && q.em(co, p.x0() + x, p.piso() + y, p.z0() + z) != FaixaDoAviao.Parte.FORA) {
						menor = Math.min(menor, y);
						break;
					}
				}
			}
		}
		int abaixo = menor == Integer.MAX_VALUE ? -1 : p.andares() - Math.max(0, (menor - 1) / Predio.ALTURA_DO_ANDAR);
		return p.tipo().name().toLowerCase(Locale.ROOT) + " de " + p.andares() + " andares, " + (abaixo <= 0 ? "no telhado" : abaixo + " abaixo do teto");
	}

	/**
	 * O CENTRO DO FOGO ATRÁS DO NARIZ (a integração, 10/10/2026), nos rasantes com fogo: {de S ao centro do fogo (s, ao longo do deslize) menos
	 * a ponta do nariz até o tonel da asa da variante, de T ao centro}; null sem fogo ou no mergulho.
	 */
	static double[] fogoAtras(Plano q) {
		if (!q.fogo().tem() || q.jeito() == Jeito.MERGULHO) {
			return null;
		}
		double[] t = q.toque();
		double[] r = q.rumoDoDeslize();
		double sFogo = q.sToque() + (q.fogo().x() - t[0]) * r[0] + (q.fogo().z() - t[2]) * r[1];
		return new double[] {q.sParada() - sFogo - q.variante().tonel(), sFogo - q.sToque()};
	}

	/**
	 * A LEITURA DE CADA RASGO QUE A ESCOLHA DE ANTES ACEITAVA para a silhueta (até 6 andares, com armação, uma asa quebrada, nos rasantes: a
	 * integração, 10/10/2026), pela API: {a folga da deriva, o ângulo da entrada, 1 se ficou com a silhueta, o índice da família, o jeito}.
	 */
	static List<double[]> leituras(Plano q) {
		List<double[]> l = new ArrayList<>();
		for (Corte co : q.cortes()) {
			if (elegivelAntes(q, co)) {
				double[] r = leitura(q, co);
				l.add(new double[] {r[0], r[1], co.silhueta() ? 1 : 0, FaixaDoAviao.indice(q.familia()), q.jeito().ordinal()});
			}
		}
		return l;
	}

	/** Os motores que saíram: {num prédio, no chão, num prédio antes de T}. */
	static int[] motores(Plano q) {
		int[] n = new int[3];
		for (Destroco d : q.destrocos()) {
			if (d.papel() == QuedaNaMetropole.Papel.MOTOR) {
				n[d.predio() != 0 ? 0 : 1]++;
				n[2] += d.predio() != 0 && d.tau() < q.sToque() ? 1 : 0;
			}
		}
		return n;
	}

	/**
	 * Pela avenida (a crítica, 6): a fração das colunas da faixa da fuselagem no deslize (|l| ≤ o raio + 1, de T a S, a cada meio bloco) em
	 * cima de uma avenida da cidade (as ruas da planta com a calçada: Cidade.ruas, a avenida marcada).
	 */
	static double naAvenida(Plano q) {
		QuedaNaMetropole.Cidade c = q.cidade();
		double[] t = q.toque();
		double[] f = q.rumoDoDeslize();
		double meia = q.medidas().raio() + 1;
		double comprimento = Math.max(0, q.sParada() - q.sToque());
		Set<Long> colunas = new HashSet<>();
		int emCima = 0;
		for (double u = 0; u <= comprimento + 1e-9; u += 0.5) {
			for (double l = -meia; l <= meia + 1e-9; l += 0.5) {
				int x = (int) Math.floor(t[0] + f[0] * u - f[1] * l);
				int z = (int) Math.floor(t[2] + f[1] * u + f[0] * l);
				if (colunas.add(QuedaNaMetropole.chave(x, z)) && emAvenida(c, x, z)) {
					emCima++;
				}
			}
		}
		return colunas.isEmpty() ? 1 : (double) emCima / colunas.size();
	}

	static boolean emAvenida(QuedaNaMetropole.Cidade c, int x, int z) {
		for (int[] r : c.ruas) {
			if (r[4] == 1 && x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) {
				return true;
			}
		}
		return false;
	}

	/** O tipo do lote onde o nariz parou (S), ou null (a rua). */
	static String loteDeS(Plano q) {
		double[] s = q.parada();
		Predio p = q.cidade().loteEm((int) Math.floor(s[0]), (int) Math.floor(s[2]));
		return p == null ? null : p.tipo().name().toLowerCase(Locale.ROOT);
	}

	/** Os prédios com golpe (B a P) por tipo. */
	static Map<String, Integer> tipos(Plano q) {
		Map<String, Integer> m = new TreeMap<>();
		for (Corte c : q.cortes()) {
			if (c.classe().golpe()) {
				m.merge(c.predio().tipo().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
		}
		return m;
	}

	/** Da borda do círculo até o primeiro prédio golpeado (onde a linha entra no lote dele; o C 6 do estudo da cidade); NaN sem golpe. */
	static double daBorda(Plano q) {
		Corte primeiro = null;
		for (Corte c : q.cortes()) {
			if (c.classe().golpe() && (primeiro == null || c.tau() < primeiro.tau())) {
				primeiro = c;
			}
		}
		if (primeiro == null) {
			return Double.NaN;
		}
		QuedaNaMetropole.Cidade c = q.cidade();
		return c.raio - Math.hypot(primeiro.entrada()[0] - c.cx, primeiro.entrada()[1] - c.cz);
	}

	/** O leve de cada queda, na ordem dos RESUMOS (null: sem lugar). */
	static final List<Leve> ALEM = new ArrayList<>();

	@AfterAll
	static void soltar() {
		RESUMOS.clear();
		MUNDOS.clear();
		ALEM.clear();
	}

	// =============================================================================================== utilidades
	static boolean dentroDe3Sigma(int contados, int n, double p) {
		double sigma = Math.sqrt(p * (1 - p) / n);
		return Math.abs((double) contados / n - p) <= 3 * sigma + 1e-9;
	}

	static String resumo(List<Double> v) {
		if (v.isEmpty()) {
			return "(nada)";
		}
		List<Double> a = new ArrayList<>(v);
		a.sort(null);
		double soma = 0;
		for (double x : a) {
			soma += x;
		}
		return String.format(Locale.ROOT, "média %.1f, p10 %.1f, mediana %.1f, p90 %.1f, máx %.1f (n %d)", soma / a.size(), a.get(a.size() / 10),
				a.get(a.size() / 2), a.get(Math.min(a.size() - 1, a.size() * 9 / 10)), a.get(a.size() - 1), a.size());
	}

	static List<Plano> planosGuardados() {
		List<Plano> l = new ArrayList<>();
		for (Resumo r : RESUMOS) {
			if (r.plano() != null && !r.plano().semLugar()) {
				l.add(r.plano());
			}
		}
		return l;
	}

	static List<Leve> leves() {
		List<Leve> l = new ArrayList<>();
		for (Leve v : ALEM) {
			if (v != null) {
				l.add(v);
			}
		}
		return l;
	}

	static double rumoNaGrade(Plano q) {
		double[] f = q.rumoDoVoo();
		double graus = Math.toDegrees(StrictMath.atan2(f[1], f[0]));
		return ((graus % 90) + 90) % 90;
	}

	static int primeiraAsa(Plano q) {
		for (Destroco d : q.destrocos()) {
			if (d.papel() == QuedaNaMetropole.Papel.ASA_DE_FORA || d.papel() == QuedaNaMetropole.Papel.ASA_INTEIRA) {
				return d.lado();
			}
		}
		return 0;
	}

	static boolean silhueta(Plano q) {
		for (Corte c : q.cortes()) {
			if (c.silhueta()) {
				return true;
			}
		}
		return false;
	}

	static Map<String, Integer> classes(Plano q) {
		Map<String, Integer> m = new TreeMap<>();
		for (Corte c : q.cortes()) {
			m.merge(c.classe().letra, 1, Integer::sum);
		}
		return m;
	}

	static int golpeados(Plano q) {
		int n = 0;
		for (Corte c : q.cortes()) {
			n += c.classe().golpe() ? 1 : 0;
		}
		return n;
	}

	/** O degradê: {a razão média dos tocados, a dos vizinhos a até 1/3 do bairro, de 1/3 a 2/3, de 2/3 ao bairro, os de fora mudados}. */
	static double[] degrade(Plano q) {
		double[] soma = new double[5];
		int[] n = new int[5];
		for (Map.Entry<Long, double[]> e : q.estadosTrocados().entrySet()) {
			double[] t = e.getValue();
			double razao = t[1] / t[0];
			double d = t[3];
			int faixa = t[2] > 0.5 ? 0 : d < 1.0 / 3 ? 1 : d < 2.0 / 3 ? 2 : d < 1 ? 3 : 4;
			soma[faixa] += razao;
			n[faixa]++;
		}
		double[] r = new double[6];
		for (int i = 0; i < 5; i++) {
			r[i] = n[i] == 0 ? Double.NaN : soma[i] / n[i];
		}
		r[5] = n[4];
		return r;
	}

	// ======================================================================================= 1. uma em vinte
	@Test
	void umaEmVinte() {
		int n = 0;
		int sorteadas = 0;
		int comDez = 0;
		Map<Long, int[]> porMundo = new LinkedHashMap<>();
		for (Map.Entry<Long, Rodovias> w : MUNDOS.entrySet()) {
			int[] c = new int[2];
			for (Povoado m : metropoles(w.getValue())) {
				n++;
				c[0]++;
				boolean tem = QuedaNaMetropole.tem(w.getValue().povoados(), m, Regras.PADRAO);
				sorteadas += tem ? 1 : 0;
				c[1] += tem ? 1 : 0;
				comDez += QuedaNaMetropole.tem(w.getValue().povoados(), m, Regras.PADRAO.comChance(0.10)) ? 1 : 0;
			}
			porMundo.put(w.getKey(), c);
		}
		StringBuilder t = new StringBuilder();
		porMundo.forEach((s, c) -> t.append(String.format(Locale.ROOT, "mundo %d: %d de %d; ", s, c[1], c[0])));
		System.out.printf(Locale.ROOT, "[medida] uma em vinte: %d de %d metrópoles (%.2f%%; o esperado 5%% ± 3σ: de %.1f a %.1f), %.2f por mundo; %s%n",
				sorteadas, n, 100.0 * sorteadas / n, 100 * (0.05 - 3 * Math.sqrt(0.05 * 0.95 / n)), 100 * (0.05 + 3 * Math.sqrt(0.05 * 0.95 / n)),
				(double) sorteadas / SAIS.length, t);
		assertEquals(metropoles, n);
		assertTrue(n >= 600, "poucas metrópoles: " + n);
		assertTrue(dentroDe3Sigma(sorteadas, n, QuedaNaMetropole.CHANCE), "a fração das sorteadas: " + sorteadas + " de " + n);
		// a prova: a chance de 10% reprova contra os 5%
		assertFalse(dentroDe3Sigma(comDez, n, QuedaNaMetropole.CHANCE), "a chance de 10% passou: " + comDez + " de " + n);
		// o dado é só da ficha: o mesmo em outra instância dos povoados
		Povoado m = metropoles(MUNDOS.get(11L)).get(0);
		assertEquals(QuedaNaMetropole.dado(MUNDOS.get(11L).povoados(), m), QuedaNaMetropole.dado(HashDeAntes.povoados(11), m));
	}

	// ======================================================================================= 2. as outras dezenove iguais
	@Test
	void asOutrasDezenoveFicamIguais() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		assertEquals(HashDeAntes.SAL, QuedaNaMetropole.SAL_QUEDA_NA_METROPOLE, "o sal do hash de antes não é o da queda");
		assertEquals(HashDeAntes.C_TEM, QuedaNaMetropole.C_TEM);
		assertEquals(HashDeAntes.CHANCE, QuedaNaMetropole.CHANCE, 1e-12);
		Rodovias r = HashDeAntes.mundo();
		List<Povoado> cidades = HashDeAntes.cidades(r);
		for (int k = 0; k < 3; k++) {
			Povoado m = cidades.get(k);
			assertFalse(QuedaNaMetropole.tem(r.povoados(), m, Regras.PADRAO), "a metrópole do hash tem a queda: " + m);
			PlantaDaMetropole pl = r.plantaDaMetropole(m);
			assertNull(pl.queda());
			assertEquals(HASH_DAS_METROPOLES[k][0], HashDeAntes.daPlanta(pl), "a planta de " + m + " mudou");
			assertEquals(HASH_DAS_METROPOLES[k][1], HashDeAntes.daSinalizacao(r.sinalizacao(m)), "a sinalização de " + m + " mudou");
		}
		for (int k = 3; k < 5; k++) {
			assertEquals(HASH_DAS_VILAS[k - 3], HashDeAntes.daSinalizacao(r.sinalizacao(cidades.get(k))), "a sinalização da vila mudou");
		}
		List<Volume> desenhos = HashDeAntes.desenhos(r, cidades);
		assertEquals(300, desenhos.size());
		// o mundo do hash é o sem a parte 3, e sem a 2R também (a 2R, 30/10/2026, muda o quartel e a delegacia de propósito; as provas dela são
		// o HidrantesTest.asDigitaisDaParte3, o QuartelEDelegaciaTest e o CorteDaQuedaTest.semCorteODeHoje): o projetar direto, na regra de antes
		// (e na regra de antes da varanda larga da 3D, 05/11/2026: o Varandas3DTest)
		assertEquals(HASH_DOS_DESENHOS, HashDeAntes.hash(Varandas3D.naRegraDeAntes(() -> RegraDa2R.naRegraDeAntes(
				() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> HashDeAntes.desenhos(r, cidades))))),
				"os 300 desenhos mudaram (o projetar com a extração do desenho cru)");
		// a prova: com a chave "todas" (a queda nas 3), a planta muda
		Rodovias comChave = new Rodovias(HashDeAntes.povoados(HashDeAntes.MUNDO), RelevoDeMentira::chao, HashDeAntes.vulcoes(HashDeAntes.MUNDO),
				(x, z) -> HashDeAntes.PESOS, true);
		int mudaram = 0;
		for (int k = 0; k < 3; k++) {
			PlantaDaMetropole pl = comChave.plantaDaMetropole(cidades.get(k));
			assertNotNull(pl.queda());
			mudaram += HashDeAntes.daPlanta(pl) != HASH_DAS_METROPOLES[k][0] ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o hash de antes: as 3 metrópoles sem a queda, as 2 vilas e os 300 desenhos iguais; com a chave, %d das 3 "
				+ "plantas mudam%n", mudaram);
		assertEquals(3, mudaram, "a queda não mudou a planta: o hash não prova nada");
		// o M4A3 (16/10/2026) com o presídio FORA da cidade (16/10/2026): com o presídio e os bloqueios ligados, a planta de TODA metrópole é a
		// de antes (o presídio não entra mais nela: as que o sortearam voltaram à planta de antes do M4A3)
		Rodovias m4a3 = HashDeAntes.comOM4A3();
		int sorteadas = 0;
		for (int k = 0; k < 3; k++) {
			PlantaDaMetropole pl = m4a3.plantaDaMetropole(cidades.get(k));
			sorteadas += com.devilsden.ruinas.presidio.Presidios.sorteada(m4a3.povoados(), cidades.get(k)) ? 1 : 0;
			assertEquals(HASH_DAS_METROPOLES[k][0], HashDeAntes.daPlanta(pl), "a planta mudou com o M4A3");
			for (Predio p : pl.predios()) {
				assertTrue(p.tipo() != Predio.Tipo.PRESIDIO, "um presídio dentro da cidade");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] com o M4A3: %d das 3 metrópoles do hash sortearam o presídio (fora da cidade); as 3, a planta de antes%n",
				sorteadas);
			return null;
		});
	}

	// ======================================================================================= 3. toda sorteada acha caminho
	@Test
	void todaSorteadaAchaCaminho() {
		int sorteadas = 0;
		int achadasSorteadas = 0;
		int achadas = 0;
		Map<String, Integer> motivos = new TreeMap<>();
		Map<Jeito, int[]> porJeito = new EnumMap<>(Jeito.class);
		List<Double> tentativa = new ArrayList<>();
		for (int i = 0; i < RESUMOS.size(); i++) {
			Resumo r = RESUMOS.get(i);
			Leve v = ALEM.get(i);
			r.motivos().forEach((k, n) -> motivos.merge(k, n, Integer::sum));
			if (r.sorteada()) {
				sorteadas++;
				achadasSorteadas += v != null ? 1 : 0;
			}
			if (v == null) {
				continue;
			}
			achadas++;
			int[] c = porJeito.computeIfAbsent(v.jeitoSorteado(), k -> new int[2]);
			c[0]++;
			c[1] += v.jeito() == v.jeitoSorteado() ? 1 : 0;
		}
		StringBuilder t = new StringBuilder();
		porJeito.forEach((j, c) -> t.append(String.format(Locale.ROOT, "%s %d de %d (%.1f%%); ", j, c[1], c[0], 100.0 * c[1] / c[0])));
		System.out.printf(Locale.ROOT, "[medida] o caminho: %d de %d metrópoles com a chave acharam lugar; as sorteadas pelo dado, %d de %d; o jeito sorteado "
				+ "achou em %s os motivos das recusas %s%n", achadas, RESUMOS.size(), achadasSorteadas, sorteadas, t, motivos);
		assertEquals(RESUMOS.size(), achadas, "alguma metrópole ficou sem a queda");
		assertEquals(sorteadas, achadasSorteadas);
		assertTrue(sorteadas >= 15, "poucas sorteadas: " + sorteadas);
		// a meta da crítica, 3: 99% ou mais achadas com 48 tentativas em cada jeito (a conta é fixa pelas sementes: o limite é a meta, sem a
		// folga de uma amostra; a primeira medida, 99,1, 99,3 e 100%)
		for (Map.Entry<Jeito, int[]> e : porJeito.entrySet()) {
			assertTrue(e.getValue()[1] >= 0.99 * e.getValue()[0], "o jeito " + e.getKey() + " sem lugar em muitas (a meta, 99%): " + t);
		}
		// a prova: com 1 tentativa e sem trocar de jeito, alguma metrópole fica sem lugar
		Rodovias w = MUNDOS.get(11L);
		int semLugar = 0;
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 40) {
				break;
			}
			semLugar += plano(w, m, Regras.PADRAO.comTodas(true).comTentativas(1, false)).semLugar() ? 1 : 0;
		}
		assertTrue(semLugar > 0, "com 1 tentativa todas acharam lugar: o teste não prova nada");
	}

	/**
	 * O PLANO SEM LUGAR (a segunda revisão da parte a, 10/10/2026): o queda() da planta, o que as partes b, c e d leem, é null nele (a API da
	 * linha, do chão e das zonas não responde sem o caminho), e a planta é a de antes, igual à da mesma cidade sem a queda (nenhuma ficha
	 * trocada, nenhuma explosão tirada); o quedaSorteada das medidas o mostra, com o resumo. A prova: com 1 tentativa só e sem trocar de
	 * jeito, os planos sem lugar existem (o quedaSorteada não nulo, sem lugar): um queda() que os devolvesse reprova.
	 */
	@Test
	void oPlanoSemLugarNaoSaiPelaPlanta() {
		Rodovias w = MUNDOS.get(11L);
		Regras uma = Regras.PADRAO.comTodas(true).comTentativas(1, false);
		int semLugar = 0;
		int achadas = 0;
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 40) {
				break;
			}
			PlantaDaMetropole pl = planta(w, m, uma);
			Plano q = pl.quedaSorteada();
			assertNotNull(q, "com a chave, a metrópole sem o plano: " + m);
			if (!q.semLugar()) {
				assertTrue(pl.queda() == q, "o plano achado não sai pela planta");
				achadas++;
				continue;
			}
			semLugar++;
			assertNull(pl.queda(), "o plano sem lugar sai pelo queda() da planta: " + m);
			assertEquals(HashDeAntes.daPlanta(planta(w, m, Regras.PADRAO.comChance(0))), HashDeAntes.daPlanta(pl), "a planta sem lugar mudou: " + m);
			// o resumo responde
			assertFalse(q.motivos().isEmpty());
			assertNotNull(q.familia());
			assertNotNull(q.jeito());
			assertTrue(q.toString().contains("sem lugar"));
		}
		System.out.printf(Locale.ROOT, "[medida] o plano sem lugar (1 tentativa, sem trocar de jeito, 40 metrópoles do mundo 11): %d sem lugar, todos null "
				+ "no queda() da planta e com a planta de antes; %d achados%n", semLugar, achadas);
		assertTrue(semLugar > 0 && achadas > 0, "sem os dois casos, o teste não prova nada: " + semLugar + " e " + achadas);
	}

	// ======================================================================================= 4. longe de quê
	/**
	 * As colunas do que o plano ESCREVE OU PÕE (a crítica, 3): {x, z, o que é (0 o núcleo, 1 o monte, 2 a peça, 3 onde cai a peça do voo)}.
	 * As peças, só na faixa do deslize e do campo (lugarDePeca); o núcleo e os montes, nos chunks do índice.
	 */
	static List<int[]> uniao(Plano q) {
		List<int[]> l = new ArrayList<>();
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			for (int x = cx * 16; x < cx * 16 + 16; x++) {
				for (int z = cz * 16; z < cz * 16 + 16; z++) {
					Zona zona = q.zona(x, z);
					if (zona == Zona.NUCLEO) {
						l.add(new int[] {x, z, 0});
					} else if (zona == Zona.MONTE || q.monte(x, z) >= 0.5) {
						l.add(new int[] {x, z, 1});
					}
				}
			}
		}
		// as peças: a caixa da faixa do deslize com a zona à frente de S (no mergulho, o arrasado e o campo), coluna a coluna
		double[] t = q.toque();
		double[] s = q.parada();
		double[] d = q.planejado();
		double lado = Math.max(q.variante().meiaEnvergadura(), QuedaNaMetropole.LADO_DOS_MOTORES) + 4;
		double alem = QuedaNaMetropole.ALEM_DE_S * Math.max(0, q.sParada() - q.sToque()) + 12;
		double x0 = Math.min(Math.min(t[0], s[0]), d[0]) - lado - alem - 12;
		double z0 = Math.min(Math.min(t[2], s[2]), d[1]) - lado - alem - 12;
		double x1 = Math.max(Math.max(t[0], s[0]), d[0]) + lado + alem + 12;
		double z1 = Math.max(Math.max(t[2], s[2]), d[1]) + lado + alem + 12;
		if (q.jeito() == Jeito.MERGULHO) {
			double r = q.cratera() + q.arrasadoDoMergulho() + QuedaNaMetropole.CAMPO_DO_MERGULHO[1] + lado;
			x0 = d[0] - r;
			z0 = d[1] - r;
			x1 = d[0] + r;
			z1 = d[1] + r;
		}
		for (int x = (int) Math.floor(x0); x <= x1; x++) {
			for (int z = (int) Math.floor(z0); z <= z1; z++) {
				if (q.lugarDePeca(x, z)) {
					l.add(new int[] {x, z, 2});
				}
			}
		}
		for (Destroco de : q.destrocos()) {
			if (!Double.isNaN(de.caiX())) {
				l.add(new int[] {(int) Math.floor(de.caiX()), (int) Math.floor(de.caiZ()), 3});
			}
		}
		return l;
	}

	/** A distância da coluna (o meio dela) ao retângulo de colunas. */
	static double aoRetangulo(int x, int z, int[] r) {
		double dx = Math.max(0, Math.max(r[0] - (x + 0.5), (x + 0.5) - (r[2] + 1)));
		double dz = Math.max(0, Math.max(r[1] - (z + 0.5), (z + 0.5) - (r[3] + 1)));
		return Math.sqrt(dx * dx + dz * dz);
	}

	/**
	 * O LONGE DE QUÊ pela conta DAQUI (a tabela 3.3 do plano, na união; a crítica, 3 e 4): os problemas, cada um com a regra no começo.
	 * 'desligadas': as regras que a prova desligou (o problema dela não é contado só se ela também estiver aqui: aqui conta tudo).
	 */
	static List<String> longeDeQue(Rodovias w, Plano q, Set<Regra> desligadas) {
		List<String> p = new ArrayList<>();
		QuedaNaMetropole.Cidade c = q.cidade();
		for (int[] u : uniao(q)) {
			int x = u[0];
			int z = u[1];
			String oque = new String[] {"o núcleo", "um monte", "uma peça", "a peça do voo"}[u[2]];
			if (c.doCentro(x + 0.5, z + 0.5) > c.raio - QuedaNaMetropole.BORDA + 0.5) {
				p.add("BORDA: " + oque + " em " + x + "," + z);
			}
			if (Math.abs(x - c.cx) <= QuedaNaMetropole.PRACA && Math.abs(z - c.cz) <= QuedaNaMetropole.PRACA) {
				p.add("PRACA: " + oque + " em " + x + "," + z);
			}
			for (int[] res : c.reservas) {
				if (aoRetangulo(x, z, res) < QuedaNaMetropole.RESERVA - 1e-9 + 0.5) {
					p.add("RESERVAS: " + oque + " em " + x + "," + z);
					break;
				}
			}
			if (u[2] == 0) {
				for (int[] e : c.estacoes) {
					if (aoRetangulo(x, z, e) < QuedaNaMetropole.ESTACAO) {
						p.add("ESTACOES: o núcleo em " + x + "," + z);
						break;
					}
				}
				// a cratera (o núcleo de antes do mergulho: a cratera e a beira dela); o chão da faixa larga (a catástrofe, 11/10/2026: a marca
				// do leque) não é cratera, mas também não cava perto de um túnel (nenhuma valeta a CRATERA_DO_METRO dele)
				QuedaNaMetropole.Marca mk = q.marca(x, z);
				boolean daFaixa = mk != null && mk.leque();
				for (int[] t : c.tuneis) {
					if (aoRetangulo(x, z, t) >= QuedaNaMetropole.CRATERA_DO_METRO) {
						continue;
					}
					if (q.jeito() == Jeito.MERGULHO && !daFaixa) {
						p.add("CRATERA_LONGE_DO_METRO: a cratera em " + x + "," + z);
						break;
					}
					if (daFaixa && mk.delta() < 0) {
						p.add("CRATERA_LONGE_DO_METRO: a valeta da faixa larga em " + x + "," + z);
						break;
					}
				}
			}
			if (u[2] <= 3) {
				for (double[] r : c.rodovias) {
					double dx = x + 0.5 - r[0];
					double dz = z + 0.5 - r[1];
					if (Math.sqrt(dx * dx + dz * dz) < QuedaNaMetropole.RODOVIA + r[2] - 1) {
						p.add("RODOVIAS: " + oque + " em " + x + "," + z);
						break;
					}
				}
			}
		}
		// a união nas caixas (as cápsulas do que escreve, pela API): a borda e as rodovias que chegam. A recusa delas vem quase sempre daqui
		// (a cápsula das caixas é mais larga que o que a queda escreve de fato), e é aqui que a prova delas aparece
		for (double[] k : q.uniao(false)) {
			double longe = Math.max(Math.hypot(k[0] - (c.cx + 0.5), k[1] - (c.cz + 0.5)), Math.hypot(k[2] - (c.cx + 0.5), k[3] - (c.cz + 0.5))) + k[4];
			if (longe > c.raio - QuedaNaMetropole.BORDA + 1e-6) {
				p.add(String.format(Locale.ROOT, "BORDA: a cápsula das caixas chega a %.1f do centro (o raio %d)", longe, c.raio));
			}
			double comprimento = Math.hypot(k[2] - k[0], k[3] - k[1]);
			int passos = Math.max(1, (int) Math.ceil(comprimento / 0.5));
			fora:
			for (double[] r : c.rodovias) {
				for (int i = 0; i <= passos; i++) {
					double t = (double) i / passos;
					double d = Math.hypot(k[0] + (k[2] - k[0]) * t - r[0], k[1] + (k[3] - k[1]) * t - r[1]) - k[4];
					if (d < QuedaNaMetropole.RODOVIA + r[2] - 1e-6) {
						p.add(String.format(Locale.ROOT, "RODOVIAS: a cápsula das caixas a %.1f da rodovia em %.0f,%.0f", d, r[0], r[1]));
						break fora;
					}
				}
			}
		}
		// o voo sobre a praça (o ponto mais baixo da silhueta girada) e a linha acima do chão, pela API do plano
		for (double s = 0; s <= q.sToque(); s += 1) {
			double[] e = q.eixo(s);
			Estado est = q.estado(s + q.variante().asa());
			double fundo = e[1] + FaixaDoAviao.fundoGirado(q.medidas(), q.variante(), FaixaDoAviao.inteiro(q.variante()), q.rolagem(s));
			double meia = q.variante().meiaEnvergadura();
			double[] f = q.rumoDoVoo();
			boolean sobre = false;
			for (double l = -meia; l <= meia && !sobre; l += 1) {
				sobre = c.naPraca(e[0] - f[1] * l, e[2] + f[0] * l);
			}
			if (sobre && fundo < c.chaoDoCentro + QuedaNaMetropole.MONUMENTO + QuedaNaMetropole.FOLGA_DO_MONUMENTO) {
				p.add(String.format(Locale.ROOT, "VOO_SOBRE_A_PRACA: o fundo da silhueta a %.1f do chão do centro em s %.0f", fundo - c.chaoDoCentro, s));
			}
			if (c.doCentro(e[0], e[2]) <= c.raio - QuedaNaMetropole.BORDA) {
				double exigido = Math.min(QuedaNaMetropole.ACIMA_DO_CHAO, 0.4 * (q.sToque() - s) * StrictMath.tan(q.descida()));
				if (fundo < c.chao(e[0], e[2]) + exigido - 1e-6) {
					p.add(String.format(Locale.ROOT, "LINHA_ACIMA_DO_CHAO: o fundo %.1f abaixo do exigido em s %.0f", c.chao(e[0], e[2]) + exigido - fundo, s));
				}
			}
			if (est == null) {
				p.add("o estado nulo");
			}
		}
		// o chão cru (a crítica, 4b; a revisão, 10/10/2026): a linha de antes de E sobre o chão cru do mundo, da beira do chão aplainado até
		// 200 além, COLUNA A COLUNA (a conta daqui, sem as células: o chão de cada coluna), a cada bloco, debaixo do eixo e da ponta da asa de
		// baixo
		if (w != null) {
			p.addAll(chaoCru(q, (x, z) -> w.greide().chaoEm(x, z)));
		}
		return p;
	}

	/** A linha de antes de E contra o chão cru de cada coluna debaixo do eixo e da ponta da asa de baixo (os problemas: um, o primeiro). */
	static List<String> chaoCru(Plano q, com.devilsden.ruinas.estrada.Greide.Chao chao) {
		QuedaNaMetropole.Cidade c = q.cidade();
		double[] e = q.entrada();
		double[] f = q.rumoDoVoo();
		double fundo0 = FaixaDoAviao.fundoGirado(q.medidas(), q.variante(), FaixaDoAviao.inteiro(q.variante()), q.rolagem());
		int lado = q.rolagem() > 0 ? 1 : q.rolagem() < 0 ? -1 : 0;
		double ponta = q.variante().meiaEnvergadura() * StrictMath.cos(q.rolagem());
		for (double s = 0; s >= -(QuedaNaMetropole.APROXIMACAO + PlantaDaMetropole.FORA_DO_CHAO + QuedaNaMetropole.BORDA + 64); s -= 1) {
			double x = e[0] + f[0] * s;
			double z = e[2] + f[1] * s;
			if (c.doCentro(x, z) > c.raio + PlantaDaMetropole.FORA_DO_CHAO + QuedaNaMetropole.APROXIMACAO) {
				break;
			}
			double y = e[1] - s * StrictMath.tan(q.descida()) + fundo0;
			for (int linha = 0; linha <= (lado == 0 ? 0 : 1); linha++) {
				double px = linha == 0 ? x : x - f[1] * lado * ponta;
				double pz = linha == 0 ? z : z + f[0] * lado * ponta;
				int cru = chao.em((int) Math.floor(px), (int) Math.floor(pz));
				if (y < cru + QuedaNaMetropole.ACIMA_DO_CHAO) {
					return List.of(String.format(Locale.ROOT, "CHAO_CRU: a linha %.1f abaixo do chão cru antes de E (s %.0f, %s)",
							cru + QuedaNaMetropole.ACIMA_DO_CHAO - y, s, linha == 0 ? "no eixo" : "na ponta da asa"));
				}
			}
		}
		return List.of();
	}

	/** A regra de cada motivo de recusa (para escolher as cidades da prova). */
	static final Map<String, Regra> MOTIVOS = Map.of("borda", Regra.BORDA, "praca", Regra.PRACA, "voo_baixo_na_praca", Regra.VOO_SOBRE_A_PRACA,
			"estacao_do_metro", Regra.ESTACOES, "reserva_do_metro", Regra.RESERVAS, "cratera_no_metro", Regra.CRATERA_LONGE_DO_METRO, "rodovia",
			Regra.RODOVIAS, "linha_no_chao", Regra.LINHA_ACIMA_DO_CHAO, "chao_cru", Regra.CHAO_CRU);

	@Test
	void longeDeQue() {
		Map<String, Integer> porRegra = new TreeMap<>();
		List<String> todos = new ArrayList<>();
		for (Resumo r : RESUMOS) {
			for (String s : r.problemas().getOrDefault("longe", List.of())) {
				porRegra.merge(s.substring(0, s.indexOf(':')), 1, Integer::sum);
				if (todos.size() < 20) {
					todos.add(r.m() + ": " + s);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o longe de quê na união (o núcleo, os montes, as peças, onde caem as do voo; o voo sobre a praça, a linha "
				+ "acima do chão, o chão cru) nas %d quedas: os problemas por regra %s%n", RESUMOS.size(), porRegra);
		assertTrue(porRegra.isEmpty(), "longe de quê: " + todos);
		// as provas: cada regra desligada, nas cidades em que ela recusou um lugar, deixa passar o que ela proíbe (com a vizinha dela desligada
		// junto: a reserva do acesso fica do lado da estação, e o pedaço de pé da rodovia na borda; senão o mesmo lugar sai pela vizinha)
		Map<Regra, Regra[]> vizinhas = Map.of(Regra.RESERVAS, new Regra[] {Regra.ESTACOES}, Regra.RODOVIAS, new Regra[] {Regra.BORDA},
				Regra.BORDA, new Regra[] {Regra.RODOVIAS, Regra.PRACA});
		Map<Regra, Integer> provadas = new EnumMap<>(Regra.class);
		for (Map.Entry<String, Regra> mr : MOTIVOS.entrySet()) {
			Regra regra = mr.getValue();
			int casos = 0;
			for (Resumo r : RESUMOS) {
				if (casos >= 20 || provadas.getOrDefault(regra, 0) > 0) {
					break;
				}
				if (!r.motivos().containsKey(mr.getKey())) {
					continue;
				}
				casos++;
				Rodovias w = MUNDOS.get(r.sal());
				Plano q = plano(w, r.m(), Regras.PADRAO.comTodas(true).sem(regra).sem(vizinhas.getOrDefault(regra, new Regra[0])));
				for (String s : longeDeQue(w, q, Set.of(regra))) {
					if (s.startsWith(regra.name())) {
						provadas.merge(regra, 1, Integer::sum);
						break;
					}
				}
			}
			System.out.printf(Locale.ROOT, "[medida] a prova da regra %s: %s em %d cidades com a recusa dela%n", regra,
					provadas.getOrDefault(regra, 0) > 0 ? "pega" : "NÃO pega", casos);
		}
		// as rodovias que chegam: o lugar recusado por elas já passou na borda, na praça e nas reservas (a ordem do longe de quê), e as
		// regras de depois (as estações, a cratera, o voo sobre a praça, a linha, o chão cru, os rasantes) o recusam logo em seguida (o
		// pedaço de pé da rodovia fica na beira da cidade, e o voo dele passa baixo pelos arredores). A prova desliga a regra e as de
		// depois nas cidades em que as recusas antes da primeira pela rodovia são só da borda, da praça e das reservas: aí o lugar da
		// rodovia é o primeiro que passa, e o plano aceito é ele
		Set<String> deAntes = Set.of("borda", "praca", "reserva_do_metro");
		Regra[] deDepois = {Regra.ESTACOES, Regra.CRATERA_LONGE_DO_METRO, Regra.VOO_SOBRE_A_PRACA, Regra.LINHA_ACIMA_DO_CHAO, Regra.CHAO_CRU,
				Regra.RASANTES};
		int buscadas = 0;
		int servem = 0;
		for (Resumo r : RESUMOS) {
			if (provadas.getOrDefault(Regra.RODOVIAS, 0) > 0) {
				break;
			}
			if (!r.motivos().containsKey("rodovia")) {
				continue;
			}
			buscadas++;
			Rodovias w = MUNDOS.get(r.sal());
			boolean so = true;
			for (QuedaNaMetropole.Recusa x : plano(w, r.m(), Regras.PADRAO.comTodas(true)).recusas()) {
				if (x.motivo().equals("rodovia")) {
					break;
				}
				so &= deAntes.contains(x.motivo());
			}
			if (!so) {
				continue;
			}
			servem++;
			Plano q = plano(w, r.m(), Regras.PADRAO.comTodas(true).sem(Regra.RODOVIAS).sem(deDepois));
			if (q.semLugar()) {
				continue;
			}
			for (String s : longeDeQue(null, q, Set.of(Regra.RODOVIAS))) {
				if (s.startsWith(Regra.RODOVIAS.name())) {
					provadas.merge(Regra.RODOVIAS, 1, Integer::sum);
					break;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova da regra RODOVIAS com as regras de depois desligadas: %s (%d cidades com a recusa dela, "
				+ "%d só com a borda, a praça e as reservas antes)%n", provadas.getOrDefault(Regra.RODOVIAS, 0) > 0 ? "pega" : "NÃO pega", buscadas,
				servem);
		for (Regra regra : List.of(Regra.BORDA, Regra.PRACA, Regra.ESTACOES, Regra.RESERVAS, Regra.LINHA_ACIMA_DO_CHAO, Regra.CHAO_CRU, Regra.RODOVIAS,
				Regra.VOO_SOBRE_A_PRACA, Regra.CRATERA_LONGE_DO_METRO)) {
			assertTrue(provadas.getOrDefault(regra, 0) > 0, "a regra " + regra + " desligada não deixou passar nada: o teste dela não prova nada");
		}
	}

	// ======================================================================================= 5. a mesma queda em qualquer ordem
	@Test
	void aMesmaQuedaEmQualquerOrdemEOIndiceIgualAConta() {
		Rodovias a = mundo(22);
		List<Povoado> cidades = metropoles(a).subList(0, 8);
		Map<Long, Long> antes = new TreeMap<>();
		for (Povoado m : cidades) {
			antes.put(m.semente(), HashDeAntes.hash(plano(a, m, Regras.PADRAO.comTodas(true)).assinatura()));
		}
		Rodovias b = mundo(22);
		List<Povoado> inversa = new ArrayList<>(cidades);
		Collections.reverse(inversa);
		int iguais = 0;
		for (Povoado m : inversa) {
			assertEquals(antes.get(m.semente()), HashDeAntes.hash(plano(b, m, Regras.PADRAO.comTodas(true)).assinatura()), "a queda de " + m + " mudou com a ordem");
			iguais++;
		}
		// o índice por chunk contra a conta, em todas as colunas dos chunks indexados de 12 planos
		int colunas = 0;
		int chunks = 0;
		List<Plano> planos = planosGuardados();
		for (Plano q : planos.subList(0, Math.min(12, planos.size()))) {
			for (long chave : q.chunks()) {
				int cx = (int) (chave >> 32);
				int cz = (int) chave;
				NoChunk n = q.porChunk(cx, cz);
				chunks++;
				for (int x = cx * 16; x < cx * 16 + 16; x++) {
					for (int z = cz * 16; z < cz * 16 + 16; z++) {
						assertEquals(q.zonaPelaConta(x, z), q.zona(x, z), "o índice em " + x + "," + z);
						assertEquals(q.zonaPelaConta(x, z), n.zona(x, z));
						colunas++;
					}
				}
				for (Corte co : q.cortes()) {
					Predio p = co.predio();
					boolean encosta = p.x1() >= cx * 16 && p.x0() <= cx * 16 + 15 && p.z1() >= cz * 16 && p.z0() <= cz * 16 + 15;
					assertEquals(encosta, n.cortes().contains(co));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem: %d quedas iguais com as cidades na ordem inversa noutra instância; o índice igual à conta em %d "
				+ "colunas de %d chunks%n", iguais, colunas, chunks);
		// as provas: a queda de outra cidade não tem o mesmo hash; o índice de um chunk deslocado não confere com a conta
		assertFalse(antes.get(cidades.get(0).semente()).equals(antes.get(cidades.get(1).semente())));
		Plano q = planos.get(0);
		int diferentes = 0;
		for (long chave : q.chunks()) {
			NoChunk n = q.porChunk((int) (chave >> 32), (int) chave);
			for (int i = 0; i < 256; i++) {
				int x = (int) (chave >> 32) * 16 + 16 + (i & 15);
				int z = (int) chave * 16 + (i >> 4);
				diferentes += n.zona(x, z) != q.zonaPelaConta(x, z) ? 1 : 0;
			}
		}
		assertTrue(diferentes > 0, "o índice deslocado conferiu: a comparação não prova nada");
	}

	// ======================================================================================= 6. a mesma conta em toda máquina
	static final Pattern TRIGONOMETRIA = Pattern.compile("(?<!Strict)Math\\.(sin|cos|tan|asin|acos|atan|atan2|pow|exp|log|log10|log1p|expm1|cbrt|hypot"
			+ "|sinh|cosh|tanh)\\s*\\(");

	/** As chamadas do Math que podem mudar de máquina para máquina (a crítica, 12), no texto. */
	static List<String> trigonometria(String fonte) {
		List<String> l = new ArrayList<>();
		Matcher mt = TRIGONOMETRIA.matcher(fonte);
		while (mt.find()) {
			l.add(mt.group());
		}
		return l;
	}

	@Test
	void aContaEIgualEmTodaMaquina() throws IOException {
		Path cidade = Path.of("src", "main", "java", "com", "devilsden", "ruinas", "cidade");
		for (String nome : List.of("QuedaNaMetropole.java", "FaixaDoAviao.java")) {
			String fonte = Files.readString(cidade.resolve(nome), StandardCharsets.UTF_8);
			assertTrue(fonte.length() > 1000);
			assertTrue(trigonometria(fonte).isEmpty(), nome + ": " + trigonometria(fonte));
		}
		// a prova: um seno do Math no texto é pego; o do StrictMath, não
		assertEquals(1, trigonometria("double a = Math.sin(x) + StrictMath.cos(y);").size());
		// o hash dos 500 primeiros planos (a crítica, 12)
		List<Long> assinaturas = new ArrayList<>();
		for (Resumo r : RESUMOS) {
			if (assinaturas.size() < PLANOS_DO_HASH) {
				assinaturas.add(r.assinatura());
			}
		}
		long h = HashDeAntes.hash(assinaturas);
		System.out.printf(Locale.ROOT, "[medida] o hash dos %d primeiros planos da queda na metrópole: 0x%016XL (o fixo: 0x%016XL)%n", assinaturas.size(), h,
				HASH_DOS_PLANOS);
		assertEquals(PLANOS_DO_HASH, assinaturas.size());
		assertEquals(HASH_DOS_PLANOS, h, "os planos da queda mudaram");
		assertFalse(HashDeAntes.hash(assinaturas.subList(1, assinaturas.size())) == h);
	}

	// ======================================================================================= 7. a variedade
	/** As chances a até 3 desvios: {o nome, os contados, n, p} → os problemas. */
	static List<String> chances(List<Leve> vs) {
		List<String> p = new ArrayList<>();
		int n = vs.size();
		int[] jeitos = new int[3];
		double[] familiaEsperada = new double[4];
		double[] familiaVar = new double[4];
		int[] familias = new int[4];
		int de = 0;
		int deitada = 0;
		int presa = 0;
		int esquerda = 0;
		int comQuebra = 0;
		int silhuetas = 0;
		Set<String> lugares = new HashSet<>();
		Set<String> paradas = new HashSet<>();
		for (Leve v : vs) {
			jeitos[v.jeitoSorteado().ordinal()]++;
			// a família: a mistura geral nas quedas que não são do aeroporto (as do aeroporto seguem a classe dele)
			if (!v.doAeroporto()) {
				double[] mistura = QuedaNaMetropole.FAMILIAS;
				for (int f = 0; f < 4; f++) {
					double pf = mistura[f] - (f == 0 ? 0 : mistura[f - 1]);
					familiaEsperada[f] += pf;
					familiaVar[f] += pf * (1 - pf);
				}
				familias[FaixaDoAviao.indice(v.familia())]++;
			}
			de += v.cauda() == PoseDaCauda.DE_PE ? 1 : 0;
			deitada += v.cauda() == PoseDaCauda.DEITADA ? 1 : 0;
			presa += v.cauda() == PoseDaCauda.PRESA ? 1 : 0;
			if (v.primeiraAsa() != 0) {
				comQuebra++;
				esquerda += v.primeiraAsa() < 0 ? 1 : 0;
			}
			silhuetas += v.silhueta() ? 1 : 0;
			lugares.add(String.valueOf(v.lugar()));
			paradas.add(String.valueOf(v.parada()));
		}
		double[] pj = {QuedaNaMetropole.JEITOS[0], QuedaNaMetropole.JEITOS[1] - QuedaNaMetropole.JEITOS[0], 1 - QuedaNaMetropole.JEITOS[1]};
		for (Jeito j : Jeito.values()) {
			if (!dentroDe3Sigma(jeitos[j.ordinal()], n, pj[j.ordinal()])) {
				p.add("o jeito " + j + ": " + jeitos[j.ordinal()] + " de " + n);
			}
		}
		for (int f = 0; f < 4; f++) {
			if (Math.abs(familias[f] - familiaEsperada[f]) > 3 * Math.sqrt(familiaVar[f]) + 1) {
				p.add("a família " + FaixaDoAviao.MEDIDAS.get(f).porte() + ": " + familias[f] + " contra " + familiaEsperada[f]);
			}
		}
		if (!dentroDe3Sigma(de, n, QuedaNaMetropole.CAUDA[0])) {
			p.add("a cauda de pé: " + de + " de " + n);
		}
		if (presa > 0.25 * n || deitada < 0.25 * n || presa == 0) {
			p.add("a cauda deitada ou presa: " + deitada + " e " + presa + " de " + n);
		}
		if (comQuebra > 30 && !dentroDe3Sigma(esquerda, comQuebra, 0.5)) {
			p.add("a asa esquerda quebra primeiro em " + esquerda + " de " + comQuebra);
		}
		if (!dentroDe3Sigma(silhuetas, n, 0.2)) {
			p.add("a silhueta em " + silhuetas + " de " + n + " (o dono: ~20%)");
		}
		if (lugares.size() < 3 || paradas.size() < 3) {
			p.add("os lugares " + lugares + " e as paradas " + paradas + " sem variedade");
		}
		return p;
	}

	@Test
	void aVariedade() {
		List<Leve> vs = leves();
		Map<String, Integer> jeitos = new TreeMap<>();
		Map<String, Integer> familias = new TreeMap<>();
		Map<String, Integer> lugares = new TreeMap<>();
		Map<String, Integer> paradas = new TreeMap<>();
		Map<String, Integer> caudas = new TreeMap<>();
		int silhuetas = 0;
		int sorteadas = 0;
		int foraDaGrade = 0;
		int rasantes = 0;
		int emD = 0;
		int noPredio = 0;
		for (Leve v : vs) {
			jeitos.merge(v.jeito().name(), 1, Integer::sum);
			familias.merge(v.familia(), 1, Integer::sum);
			lugares.merge(String.valueOf(v.lugar()), 1, Integer::sum);
			paradas.merge(v.jeito() + "/" + v.parada(), 1, Integer::sum);
			caudas.merge(v.cauda().name(), 1, Integer::sum);
			silhuetas += v.silhueta() ? 1 : 0;
			sorteadas += v.silhuetaSorteada() ? 1 : 0;
			if (v.jeito() == Jeito.GRADE && (v.rumoNaGrade() < QuedaNaMetropole.NA_GRADE[0] - 1e-6 || v.rumoNaGrade() > QuedaNaMetropole.NA_GRADE[1] + 1e-6)) {
				foraDaGrade++;
			}
			if (v.jeito() != Jeito.MERGULHO) {
				rasantes++;
				emD += v.parada() == Parada.NO_DESTROCO ? 1 : 0;
				noPredio += v.parada() == Parada.NO_PREDIO ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a variedade em %d quedas: os jeitos %s; as famílias %s; os lugares de D %s; onde parou %s (os rasantes: em D "
				+ "%.0f%%, num prédio %.0f%%); a cauda %s; a silhueta em %d (%.1f%%; sorteada em %d); o rumo da grade fora de 20 a 70°: %d%n", vs.size(), jeitos,
				familias, lugares, paradas, 100.0 * emD / rasantes, 100.0 * noPredio / rasantes, caudas, silhuetas, 100.0 * silhuetas / vs.size(), sorteadas,
				foraDaGrade);
		List<String> p = chances(vs);
		assertTrue(p.isEmpty(), "a variedade: " + p);
		assertEquals(0, foraDaGrade, "o rumo da grade fora de 20 a 70°");
		assertTrue(emD >= 0.55 * rasantes && emD <= 0.90 * rasantes, "S em D em " + emD + " de " + rasantes + " rasantes");
		assertTrue(noPredio >= 0.05 * rasantes, "S num prédio em " + noPredio + " de " + rasantes);
		// a prova: o jeito fixo reprova
		Rodovias w = MUNDOS.get(33L);
		List<Leve> fixos = new ArrayList<>();
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 30) {
				break;
			}
			Plano q = plano(w, m, Regras.PADRAO.comTodas(true).comJeito(Jeito.GRADE));
			if (!q.semLugar()) {
				fixos.add(new Leve(q));
			}
		}
		assertTrue(chances(fixos).stream().anyMatch(s -> s.startsWith("o jeito")), "o jeito fixo passou na variedade: o teste não prova nada");
	}

	// ======================================================================================= 8. a linha se lê e o avião para no chão
	/**
	 * A linha se lê (os rasantes): o corte de cada alto cortado na faixa da linha ali (o fundo dele entre o fundo da silhueta girada − 1 e a
	 * coroa da fuselagem + 2 no τ dele), o primeiro toque de 12 a 70 acima da rua, 2 prédios ou mais golpeados acima do térreo antes de T; e
	 * o avião para no chão (S de T em diante). Os problemas.
	 */
	static List<String> linha(Plano q) {
		List<String> p = new ArrayList<>();
		if (q.sParada() < q.sToque() - 1e-9) {
			p.add(String.format(Locale.ROOT, "S no ar: s %.1f antes de T (%.1f)", q.sParada(), q.sToque()));
		}
		if (q.jeito() == Jeito.MERGULHO) {
			return p;
		}
		if (Double.isNaN(q.primeiroToque()) || q.primeiroToque() < QuedaNaMetropole.PRIMEIRO_TOQUE[0] || q.primeiroToque() > QuedaNaMetropole.PRIMEIRO_TOQUE[1]) {
			p.add(String.format(Locale.ROOT, "o primeiro toque a %.1f da rua", q.primeiroToque()));
		}
		int antes = 0;
		for (Corte co : q.cortes()) {
			if (!co.classe().golpe() || co.tau() >= q.sToque()) {
				continue;
			}
			antes += co.alturaDoCorte() > Predio.ALTURA_DO_ANDAR ? 1 : 0;
			if (co.classe() == Classe.ALTO_CORTADO) {
				// a linha desce ao longo do prédio: o corte mais baixo fica onde a linha passa mais baixo pelo lote (a saída do voo; e, no lote
				// que o deslize também cruza, o chão do deslize depois de T, que pode descer: a revisão de 10/10/2026, a torre de piso 9 do
				// mundo 33 golpeada pelo motor a 1 do piso no deslize), o mais alto na entrada
				double sSaida = Math.min(co.sMax(), q.sToque());
				double[] ent = q.eixo(Math.min(Math.max(co.sMin(), 0), q.sToque()));
				double fundo = fundoNoLote(q, co, sSaida);
				double coroa = ent[1] + q.medidas().raio() + QuedaNaMetropole.ACIMA_DA_COROA;
				if (co.fundo() < Math.floor(fundo) - 1 || co.fundo() > coroa + 2) {
					p.add(String.format(Locale.ROOT, "o alto cortado de %s fora da linha: o corte em %d, a faixa de %.1f a %.1f", co.predio().tipo(), co.fundo(),
							fundo, coroa));
				}
			}
		}
		if (antes < QuedaNaMetropole.PREDIOS_ANTES_DO_TOQUE) {
			p.add("só " + antes + " prédios golpeados acima do térreo antes de T");
		}
		return p;
	}

	/**
	 * O fundo da silhueta girada onde a linha passa mais baixo pelo lote do corte: na saída do voo (sSaida) e, se o deslize também cruza o
	 * lote (a faixa inteira, a até a meia envergadura + 2 de lado), no deslize até S, a cada meio bloco.
	 */
	static double fundoNoLote(Plano q, Corte co, double sSaida) {
		double fundo = q.eixo(sSaida)[1] + FaixaDoAviao.fundoGirado(q.medidas(), q.variante(), FaixaDoAviao.inteiro(q.variante()), q.rolagem(sSaida));
		if (q.sParada() <= q.sToque()) {
			return fundo;
		}
		double[] t = q.toque();
		double[] f = q.rumoDoDeslize();
		double[] pr = QuedaNaMetropole.projetar(co.predio(), t[0], t[2], f[0], f[1], -f[1], f[0]);
		double meia = q.variante().meiaEnvergadura() + 2;
		if (pr[3] < -meia || pr[2] > meia || pr[1] < 0 || pr[0] > q.sParada() - q.sToque()) {
			return fundo;
		}
		double fundo0 = FaixaDoAviao.fundoGirado(q.medidas(), q.variante(), FaixaDoAviao.inteiro(q.variante()), 0);
		for (double u = Math.max(0, pr[0]); u <= Math.min(q.sParada() - q.sToque(), pr[1]) + 1e-9; u += 0.5) {
			fundo = Math.min(fundo, q.eixo(q.sToque() + u)[1] + fundo0);
		}
		return fundo;
	}

	@Test
	void aLinhaSeLeEOAviaoParaNoChao() {
		Map<String, Integer> tipos = new TreeMap<>();
		List<String> exemplos = new ArrayList<>();
		int rasantes = 0;
		for (int i = 0; i < RESUMOS.size(); i++) {
			Resumo r = RESUMOS.get(i);
			if (ALEM.get(i) != null && ALEM.get(i).jeito() != Jeito.MERGULHO) {
				rasantes++;
			}
			for (String s : r.problemas().getOrDefault("linha", List.of())) {
				tipos.merge(s.replaceAll("[-0-9.,]+", "#"), 1, Integer::sum);
				if (exemplos.size() < 10) {
					exemplos.add(r.m() + ": " + s);
				}
			}
		}
		List<Double> toques = new ArrayList<>();
		for (Leve v : leves()) {
			if (v.jeito() != Jeito.MERGULHO) {
				toques.add(v.primeiroToque());
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a linha: %d rasantes, o primeiro toque acima da rua %s; os problemas %s%n", rasantes, resumo(toques), tipos);
		assertTrue(tipos.isEmpty(), "a linha: " + exemplos);
		// as provas: a força gasta no voo deixa algum S no ar; a regra dos rasantes desligada deixa o primeiro toque ou os prédios de fora
		Rodovias w = MUNDOS.get(11L);
		int noAr = 0;
		int rasante = 0;
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 40 || noAr > 0 && rasante > 0) {
				break;
			}
			if (noAr == 0) {
				Plano q = plano(w, m, Regras.PADRAO.comTodas(true).comForcaNoVoo().comJeito(Jeito.GRADE));
				noAr += !q.semLugar() && linha(q).stream().anyMatch(s -> s.startsWith("S no ar")) ? 1 : 0;
			}
			if (rasante == 0) {
				Plano q = plano(w, m, Regras.PADRAO.comTodas(true).sem(Regra.RASANTES).comJeito(Jeito.GRADE));
				rasante += !q.semLugar() && linha(q).stream().anyMatch(s -> s.startsWith("o primeiro toque") || s.startsWith("só ")) ? 1 : 0;
			}
		}
		assertTrue(noAr > 0, "com a força gasta no voo, nenhum S ficou no ar: o teste não prova nada");
		assertTrue(rasante > 0, "sem a regra dos rasantes, nada mudou: o teste não prova nada");
	}

	// ============================================================================ pela avenida, o deslize na avenida (a crítica, 6)
	/**
	 * PELA AVENIDA, O DESLIZE NA AVENIDA (a crítica, 6; a revisão da parte a, 10/10/2026): em toda queda pela avenida, 90% ou mais das
	 * colunas da faixa da fuselagem no deslize (|l| ≤ o raio + 1, de T a S) em cima da avenida. A prova: o deslize com o rumo torto do voo,
	 * de 4 a 12° (a linha reta, sem a dobra em T: DESLIZE_NA_AVENIDA desligada) tira o deslize da avenida.
	 */
	@Test
	void peloEixoDaAvenida() {
		List<Double> fracoes = new ArrayList<>();
		List<String> fora = new ArrayList<>();
		for (int i = 0; i < ALEM.size(); i++) {
			Leve v = ALEM.get(i);
			if (v == null || v.jeito() != Jeito.AVENIDA) {
				continue;
			}
			fracoes.add(v.naAvenida());
			if (v.naAvenida() < 0.9 && fora.size() < 10) {
				fora.add(RESUMOS.get(i).m() + String.format(Locale.ROOT, ": %.1f%%", 100 * v.naAvenida()));
			}
		}
		List<Double> tortos = new ArrayList<>();
		Rodovias w = MUNDOS.get(11L);
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 24 || tortos.size() >= 10) {
				break;
			}
			Plano q = plano(w, m, Regras.PADRAO.comTodas(true).comJeito(Jeito.AVENIDA).sem(Regra.DESLIZE_NA_AVENIDA));
			if (!q.semLugar() && q.jeito() == Jeito.AVENIDA) {
				tortos.add(naAvenida(q));
			}
		}
		long inteiras = fracoes.stream().filter(x -> x >= 1 - 1e-9).count();
		System.out.printf(Locale.ROOT, "[medida] pela avenida, a fração da faixa da fuselagem no deslize em cima da avenida: %s; a menor %.3f; inteira em "
				+ "%d; a prova, com o deslize torto do voo: %s, a menor %.3f%n", resumo(fracoes), fracoes.isEmpty() ? Double.NaN : Collections.min(fracoes),
				inteiras, resumo(tortos), tortos.isEmpty() ? Double.NaN : Collections.min(tortos));
		assertTrue(fracoes.size() >= 50, "poucas quedas pela avenida: " + fracoes.size());
		assertTrue(fora.isEmpty(), "o deslize fora da avenida: " + fora);
		// a prova: com o deslize de 4 a 12° da avenida, a faixa sai dela
		assertTrue(tortos.size() >= 3, "a prova achou poucas quedas: " + tortos.size());
		assertTrue(tortos.stream().filter(x -> x < 0.9).count() > tortos.size() / 2, "com o deslize torto, a faixa ficou na avenida: " + tortos);
	}

	// ====================================================================== o chão cru pelo teto das células (a crítica, 4b)
	/** A planta da metrópole sobre outro chão cru (um Greide novo), com o resto do mundo 'r' (as rodovias da cidade, o sítio do aeroporto). */
	static PlantaDaMetropole plantaNoChao(Rodovias r, Povoado m, com.devilsden.ruinas.estrada.Greide.Chao chao, Regras regras) {
		return PlantaDaMetropole.de(m, r.povoados(), new com.devilsden.ruinas.estrada.Greide(chao), r.rodoviasDaCidade(m), PESOS,
				r.aeroportos().aeroportos().sitio(m), regras);
	}

	/** O ponto {x, z} da linha do voo em s (s negativo: antes de E). */
	static double[] naLinha(Plano q, double s) {
		double[] e = q.entrada();
		double[] f = q.rumoDoVoo();
		return new double[] {e[0] + f[0] * s, e[2] + f[1] * s};
	}

	/**
	 * A CRISTA ENTRE AS AMOSTRAS (a crítica, 4b, e a lição o-canto-da-celula-e-o-teto-da-coluna; a revisão da parte a, 10/10/2026: no jogo,
	 * uma crista de 14 entre os nós de 16 passou por baixo da conferência de antes). No chão das células do gerador (o
	 * RelevoDeMentira.nasCelulas: nenhuma coluna acima do canto mais alto da célula dela), uma crista estreita, numa fileira de cantos, cruza a
	 * linha de antes de E de um lugar aceito, a meio caminho entre duas amostras da regra de antes (um canto só a cada 20 blocos), fora do
	 * chão aplainado e longe das rodovias (a planta da cidade sem a queda fica igual). A regra de agora (o teto de cada célula debaixo do eixo
	 * e da ponta da asa, a cada bloco) recusa aquele lugar pelo chão cru; a de antes (TETO_DO_CHAO_CRU desligada) aceita o mesmo plano, com a
	 * linha passando por dentro da crista.
	 */
	@Test
	void aCristaEntreAsAmostrasRecusaOLugar() {
		Rodovias base = MUNDOS.get(11L);
		com.devilsden.ruinas.estrada.Greide.Chao liso = (x, z) -> RelevoDeMentira.nasCelulas(x, z);
		Regras agora = Regras.PADRAO.comTodas(true);
		Regras antes = agora.sem(Regra.TETO_DO_CHAO_CRU);
		int provadas = 0;
		int tentadas = 0;
		List<String> casos = new ArrayList<>();
		for (Povoado m : metropoles(base)) {
			if (provadas >= 2 || tentadas >= 30) {
				break;
			}
			tentadas++;
			Plano q = plantaNoChao(base, m, liso, agora).queda();
			if (q.semLugar() || q.jeito() == Jeito.MERGULHO) {
				continue;
			}
			Plano qAntes = plantaNoChao(base, m, liso, antes).queda();
			if (qAntes.semLugar() || qAntes.jeito() != q.jeito() || qAntes.tentativa() != q.tentativa()) {
				continue;
			}
			QuedaNaMetropole.Cidade c = q.cidade();
			// sBorda (a beira do chão aplainado, na linha) e as amostras da regra de antes (os cantos que ela mede)
			double sBorda = Double.NaN;
			for (double s = 0; s <= q.sToque(); s += 1) {
				double[] p = naLinha(q, s);
				if (c.doCentro(p[0], p[1]) <= c.raio - QuedaNaMetropole.BORDA) {
					sBorda = s;
					break;
				}
			}
			if (Double.isNaN(sBorda)) {
				continue;
			}
			double longe = c.raio + PlantaDaMetropole.FORA_DO_CHAO + QuedaNaMetropole.APROXIMACAO;
			Set<Long> amostras = new HashSet<>();
			double sCrista = Double.NaN;
			for (int j = 0; ; j++) {
				double s = sBorda - QuedaNaMetropole.PASSO_DO_CHAO_CRU * j;
				double[] p = naLinha(q, s);
				if (c.doCentro(p[0], p[1]) > longe) {
					break;
				}
				amostras.add(QuedaNaMetropole.chave(Math.floorDiv((int) Math.floor(p[0]), 4) * 4, Math.floorDiv((int) Math.floor(p[1]), 4) * 4));
				double[] meio = naLinha(q, s - QuedaNaMetropole.PASSO_DO_CHAO_CRU / 2);
				double r = c.doCentro(meio[0], meio[1]);
				if (Double.isNaN(sCrista) && r >= c.raio + PlantaDaMetropole.FORA_DO_CHAO + 24 && r <= longe - 30) {
					sCrista = s - QuedaNaMetropole.PASSO_DO_CHAO_CRU / 2;
				}
			}
			if (Double.isNaN(sCrista)) {
				continue;
			}
			// a crista: os cantos a até 6 do segmento atravessado à linha em sCrista (a envergadura e mais 6; três fileiras de cantos: a coluna
			// debaixo da linha fica na altura da crista), na altura da linha + 3; os cantos das amostras de antes ficam de fora
			double fundo0 = FaixaDoAviao.fundoGirado(q.medidas(), q.variante(), FaixaDoAviao.inteiro(q.variante()), q.rolagem());
			double yCrista = q.entrada()[1] - sCrista * StrictMath.tan(q.descida()) + fundo0;
			int alto = (int) Math.ceil(yCrista) + 3;
			double[] meio = naLinha(q, sCrista);
			double[] f = q.rumoDoVoo();
			double meia = q.variante().meiaEnvergadura() + 6;
			double ax = meio[0] + f[1] * meia;
			double az = meio[1] - f[0] * meia;
			double bx = meio[0] - f[1] * meia;
			double bz = meio[1] + f[0] * meia;
			Set<Long> crista = new HashSet<>();
			for (int x = Math.floorDiv((int) Math.floor(Math.min(ax, bx)) - 4, 4) * 4; x <= Math.max(ax, bx) + 4; x += 4) {
				for (int z = Math.floorDiv((int) Math.floor(Math.min(az, bz)) - 4, 4) * 4; z <= Math.max(az, bz) + 4; z += 4) {
					if (QuedaNaMetropole.distSeg(x, z, ax, az, bx, bz) <= 6 && !amostras.contains(QuedaNaMetropole.chave(x, z))) {
						crista.add(QuedaNaMetropole.chave(x, z));
					}
				}
			}
			com.devilsden.ruinas.estrada.Greide.Chao cantos = (x, z) -> crista.contains(QuedaNaMetropole.chave(x, z))
					? Math.max(RelevoDeMentira.chao(x, z), alto) : RelevoDeMentira.chao(x, z);
			com.devilsden.ruinas.estrada.Greide.Chao comCrista = (x, z) -> RelevoDeMentira.nasCelulas(cantos, x, z);
			// a cidade sem a queda é a mesma nos dois chãos (a crista longe das rodovias e do chão aplainado)
			if (HashDeAntes.daPlanta(plantaNoChao(base, m, liso, Regras.PADRAO.comChance(0))) != HashDeAntes.daPlanta(
					plantaNoChao(base, m, comCrista, Regras.PADRAO.comChance(0)))) {
				continue;
			}
			Plano depois = plantaNoChao(base, m, comCrista, agora).queda();
			Plano depoisAntes = plantaNoChao(base, m, comCrista, antes).queda();
			boolean recusou = depois.recusas().contains(new QuedaNaMetropole.Recusa(q.tentativa(), q.jeito(), "chao_cru"));
			boolean igualAntes = HashDeAntes.hash(depoisAntes.assinatura()) == HashDeAntes.hash(qAntes.assinatura());
			// a linha da regra de antes passa por dentro da crista (a conta daqui, coluna a coluna)
			boolean dentro = !chaoCru(depoisAntes, comCrista).isEmpty();
			casos.add(String.format(Locale.ROOT, "%s: a crista de %d cantos a %.0f do centro, a linha a %.1f; agora recusa %b, antes igual %b, a linha de antes "
					+ "no chão %b", m, crista.size(), c.doCentro(meio[0], meio[1]), yCrista, recusou, igualAntes, dentro));
			assertTrue(recusou, "a crista entre as amostras não recusou o lugar: " + casos.get(casos.size() - 1));
			assertTrue(igualAntes, "a regra de antes viu a crista (o teste não prova nada): " + casos.get(casos.size() - 1));
			provadas += dentro ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a crista entre as amostras de antes: %d cidades provadas (a linha de antes dentro do chão) em %d tentadas; "
				+ "%s%n", provadas, tentadas, casos);
		assertTrue(provadas >= 1, "nenhuma cidade serviu para a prova da crista");
	}

	// ======================================================================================= 9. os canais
	static List<String> canaisRuins(long[][] tabela, Set<Long> deOutros) {
		List<String> p = new ArrayList<>();
		Set<String> pares = new HashSet<>();
		for (long[] c : tabela) {
			if (!pares.add(c[0] + "/" + c[1])) {
				p.add("o par (" + c[0] + ", " + c[1] + ") repetido");
			}
			if (c[1] < 1650 || c[1] > 1699) {
				p.add("o canal " + c[1] + " fora da faixa 1650-1699");
			}
			if (deOutros.contains(c[1])) {
				p.add("o canal " + c[1] + " é de outra tabela");
			}
		}
		return p;
	}

	@Test
	void osCanaisNaoSeRepetemNemSaoDosOutros() {
		Set<Long> outros = new HashSet<>();
		for (long[][] t : List.of(QuedasDoMundo.CANAIS, Aeroportos.CANAIS, Ferrovias.CANAIS, Estacoes.CANAIS, Terminais.CANAIS, PlantaDaEstacao.CANAIS,
				PlantaDoTerminal.CANAIS, ObrasDoTrilho.CANAIS, Pistas.CANAIS)) {
			for (long[] c : t) {
				outros.add(c[1]);
			}
		}
		for (int c : PlantaDoMetro.CANAIS) {
			outros.add((long) c);
		}
		for (int c : Rotatoria.CANAIS) {
			outros.add((long) c);
		}
		List<String> p = canaisRuins(QuedaNaMetropole.CANAIS, outros);
		assertTrue(p.isEmpty(), p.toString());
		assertEquals(50, QuedaNaMetropole.CANAIS.length, "a tabela cobre a faixa inteira (as partes b e c reservadas)");
		// a prova: um par repetido e um canal das quedas do ermo
		long[][] estragada = {{QuedaNaMetropole.SAL_QUEDA_NA_METROPOLE, QuedaNaMetropole.C_JEITO}, {QuedaNaMetropole.SAL_QUEDA_NA_METROPOLE,
				QuedaNaMetropole.C_JEITO}, {QuedaNaMetropole.SAL_QUEDA_NA_METROPOLE, QuedasDoMundo.C_TEM}};
		List<String> prova = canaisRuins(estragada, outros);
		assertTrue(prova.stream().anyMatch(s -> s.contains("repetido")) && prova.stream().anyMatch(s -> s.contains("outra tabela")), prova.toString());
	}

	// ======================================================================================= 10. as explosões fora da faixa
	/**
	 * As explosões que ficaram na cidade da queda não encostam na faixa (a silhueta arrastada, pelo Plano.faixa em pontos dentro da esfera)
	 * nem no núcleo (as colunas debaixo da esfera, se ela chega ao chão). Os problemas.
	 */
	static List<String> explosoes(Plano q) {
		List<String> p = new ArrayList<>();
		QuedaNaMetropole.Cidade c = q.cidade();
		for (Explosao e : c.planta.explosoes()) {
			boolean toca = false;
			for (int i = -2; i <= 2 && !toca; i++) {
				for (int j = -2; j <= 2 && !toca; j++) {
					for (int k = -2; k <= 2 && !toca; k++) {
						double dx = e.raio() * 0.45 * i;
						double dy = e.raio() * 0.45 * j;
						double dz = e.raio() * 0.45 * k;
						if (dx * dx + dy * dy + dz * dz > e.raio() * e.raio()) {
							continue;
						}
						toca = q.faixa((int) Math.floor(e.x() + dx), (int) Math.floor(e.y() + dy), (int) Math.floor(e.z() + dz)).toca();
					}
				}
			}
			if (!toca && e.y() - e.raio() <= c.chao(e.x(), e.z()) + 2) {
				for (int x = (int) Math.floor(e.x() - e.raio()); x <= e.x() + e.raio() && !toca; x++) {
					for (int z = (int) Math.floor(e.z() - e.raio()); z <= e.z() + e.raio() && !toca; z++) {
						toca = e.distancia(x, z) <= e.raio() && q.nucleo(x, z);
					}
				}
			}
			if (toca) {
				p.add(String.format(Locale.ROOT, "a explosão em (%.0f, %.0f, %.0f) de raio %.0f encosta na faixa ou no núcleo", e.x(), e.y(), e.z(), e.raio()));
			}
		}
		return p;
	}

	@Test
	void asExplosoesDaCidadeFicamForaDaFaixa() {
		int problemas = 0;
		List<String> exemplos = new ArrayList<>();
		List<Double> tiradas = new ArrayList<>();
		for (Resumo r : RESUMOS) {
			List<String> p = r.problemas().getOrDefault("explosoes", List.of());
			problemas += p.size();
			if (!p.isEmpty() && exemplos.size() < 5) {
				exemplos.add(r.m() + ": " + p);
			}
		}
		for (Leve v : leves()) {
			tiradas.add((double) v.tiradas());
		}
		System.out.printf(Locale.ROOT, "[medida] as explosões tiradas por queda %s; as que ficaram encostando: %d%n", resumo(tiradas), problemas);
		assertEquals(0, problemas, exemplos.toString());
		// a prova: o filtro desligado deixa explosões encostando (nas cidades em que ele tirou alguma)
		int achadas = 0;
		for (int i = 0; i < RESUMOS.size() && achadas == 0; i++) {
			Leve v = ALEM.get(i);
			if (v == null || v.tiradas() == 0) {
				continue;
			}
			Resumo r = RESUMOS.get(i);
			Plano q = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true).sem(Regra.FILTRO_DAS_EXPLOSOES));
			achadas += explosoes(q).size();
		}
		assertTrue(achadas > 0, "sem o filtro, nenhuma explosão encosta: o teste não prova nada");
	}

	// ======================================================================================= 11. o custo
	@Test
	void oCusto() {
		List<Double> caminho = new ArrayList<>();
		List<Double> plano = new ArrayList<>();
		for (int i = 10; i < RESUMOS.size(); i++) {
			caminho.add(RESUMOS.get(i).msDoCaminho());
			plano.add(RESUMOS.get(i).msDoPlano());
		}
		List<Double> medidas = new ArrayList<>();
		for (Leve v : leves()) {
			medidas.add((double) v.medidas());
		}
		System.out.printf(Locale.ROOT, "[medida] o custo (sem as 10 primeiras: o aquecimento): o caminho (ms) %s; o plano inteiro (ms) %s; as medidas do chão "
				+ "cru por cidade %s%n", resumo(caminho), resumo(plano), resumo(medidas));
		// os TETOS DO PLANO (4.9): o caminho 50 ms por cidade, o plano inteiro 300 ms por cidade sorteada. A mediana direto da medida; o pior
		// medido de novo (a revisão da parte a, 10/10/2026: o teste aceitava 250 ms no caminho, cinco vezes o teto): as 5 cidades mais lentas
		// de cada um refeitas 3 vezes, e vale a MENOR das 3 (sem a pausa do coletor e as threads dos outros testes do build, que só somam)
		List<Integer> ordem = new ArrayList<>();
		for (int i = 10; i < RESUMOS.size(); i++) {
			ordem.add(i);
		}
		double piorCaminho = 0;
		double piorPlano = 0;
		List<String> lentas = new ArrayList<>();
		for (int qual = 0; qual < 2; qual++) {
			boolean doCaminho = qual == 0;
			ordem.sort(Comparator.comparingDouble((Integer i) -> doCaminho ? RESUMOS.get(i).msDoCaminho() : RESUMOS.get(i).msDoPlano()).reversed());
			for (int i : ordem.subList(0, 5)) {
				Resumo r = RESUMOS.get(i);
				double menor = Double.MAX_VALUE;
				for (int vez = 0; vez < 3; vez++) {
					Plano q = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true));
					menor = Math.min(menor, doCaminho ? q.msDoCaminho() : q.msDoPlano());
				}
				lentas.add(String.format(Locale.ROOT, "%s %s %.1f → %.1f", doCaminho ? "caminho" : "plano", r.m(), doCaminho ? r.msDoCaminho() : r.msDoPlano(),
						menor));
				if (doCaminho) {
					piorCaminho = Math.max(piorCaminho, menor);
				} else {
					piorPlano = Math.max(piorPlano, menor);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o custo no pior, medido de novo (o menor de 3): o caminho %.1f ms, o plano %.1f ms; %s%n", piorCaminho, piorPlano,
				lentas);
		Collections.sort(caminho);
		assertTrue(caminho.get(caminho.size() / 2) <= 10, "o caminho na mediana: " + caminho.get(caminho.size() / 2));
		assertTrue(piorCaminho <= 50, "o caminho no pior (o teto do plano, 4.9): " + piorCaminho + " ms; " + lentas);
		assertTrue(piorPlano <= 300, "o plano no pior (o teto do plano, 4.9): " + piorPlano + " ms; " + lentas);
		for (double m : medidas) {
			assertTrue(m <= MEDIDAS_DO_CHAO_CRU, "as medidas do chão cru de uma cidade: " + m);
		}
	}

	/**
	 * As medidas do caminho que o plano, 5.2, pede além das dos testes (só medida: os números vão para o doc 08): a tentativa que achou, o
	 * voo, o deslize, os prédios golpeados por tipo (as torres), da borda até o primeiro prédio golpeado (para comparar com o C 6).
	 */
	@Test
	void asMedidasDoCaminho() {
		List<Double> tentativas = new ArrayList<>();
		List<Double> voos = new ArrayList<>();
		List<Double> deslizes = new ArrayList<>();
		List<Double> bordas = new ArrayList<>();
		Map<String, Integer> tipos = new TreeMap<>();
		int comTorre = 0;
		for (Leve v : leves()) {
			tentativas.add((double) v.tentativa() + 1);
			voos.add(v.voo());
			deslizes.add(v.deslize());
			if (!Double.isNaN(v.daBorda())) {
				bordas.add(v.daBorda());
			}
			v.tipos().forEach((k, n) -> tipos.merge(k, n, Integer::sum));
			comTorre += v.tipos().containsKey("torre") ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o caminho: a tentativa que achou %s; o voo de E a T %s; o deslize de T a S %s; da borda ao primeiro "
				+ "prédio golpeado %s; os golpeados por tipo %s; quedas com torre golpeada %d de %d%n", resumo(tentativas), resumo(voos), resumo(deslizes),
				resumo(bordas), tipos, comTorre, leves().size());
		assertFalse(tipos.isEmpty());
		for (double b : bordas) {
			assertTrue(b >= 0, "o primeiro golpe fora do círculo: " + b);
		}
	}

	// ======================================================================================= o degradê do dono (a resposta 2)
	@Test
	void oDegradeDoDono() {
		double[] soma = new double[5];
		int[] n = new int[5];
		int foraMudados = 0;
		List<Double> trocados = new ArrayList<>();
		for (Leve v : leves()) {
			trocados.add((double) v.trocados());
			for (int i = 0; i < 5; i++) {
				if (!Double.isNaN(v.degrade()[i])) {
					soma[i] += v.degrade()[i];
					n[i]++;
				}
			}
			foraMudados += (int) v.degrade()[5];
		}
		double[] media = new double[5];
		for (int i = 0; i < 5; i++) {
			media[i] = n[i] == 0 ? Double.NaN : soma[i] / n[i];
		}
		System.out.printf(Locale.ROOT, "[medida] o degradê (o dono): os prédios trocados por queda %s; a razão do estado novo/antigo: os golpeados %.2f, os "
				+ "vizinhos a até 1/3 do bairro %.2f, de 1/3 a 2/3 %.2f, de 2/3 ao bairro %.2f; mudados além do bairro: %d%n", resumo(trocados), media[0], media[1],
				media[2], media[3], foraMudados);
		assertTrue(media[0] >= QuedaNaMetropole.TOCADO_FORTE[0] - 0.05 && media[0] <= QuedaNaMetropole.TOCADO_FORTE[1] + 0.05, "os golpeados: " + media[0]);
		assertTrue(media[1] < media[2] && media[2] < media[3] && media[3] < 1, "o degradê não diminui com a distância: " + java.util.Arrays.toString(media));
		assertEquals(0, foraMudados, "prédios mudados além do bairro");
		// a planta troca as fichas: o estado novo está na lista da planta (todos os leitores seguem juntos); cada razão na faixa da regra (o
		// DEGRADÊ FORTE, a catástrofe, 11/10/2026: o tocado × 0,3 a 0,6; o vizinho × de 0,4 a 0,65 subindo até 1 pelo smoothstep da distância,
		// até 1,3 vez o bairro); e todo prédio a até metade do bairro da beira do deslize (a conta daqui: T a D menos a meia envergadura) mudou
		int conferidos = 0;
		int foraDaRegra = 0;
		int perdidos = 0;
		for (Plano q : planosGuardados()) {
			for (Predio p : q.cidade().planta.predios()) {
				double[] t = q.estadosTrocados().get(p.semente());
				if (t != null) {
					assertEquals(t[1], p.estado(), 1e-12);
					conferidos++;
					double razao = t[1] / t[0];
					double sm = QuedaNaMetropole.smooth(t[3]);
					boolean dentro = t[2] > 0.5 ? razao >= QuedaNaMetropole.TOCADO_FORTE[0] - 1e-9 && razao <= QuedaNaMetropole.TOCADO_FORTE[1] + 1e-9
							: razao >= QuedaNaMetropole.VIZINHO_FORTE[0] + (1 - QuedaNaMetropole.VIZINHO_FORTE[0]) * sm - 1e-9
									&& razao <= QuedaNaMetropole.VIZINHO_FORTE[1] + (1 - QuedaNaMetropole.VIZINHO_FORTE[1]) * sm + 1e-9;
					foraDaRegra += dentro || t[1] <= QuedaNaMetropole.ESTADO_MINIMO + 1e-9 ? 0 : 1;
				} else if (q.jeito() != Jeito.MERGULHO && p.tipo() != Predio.Tipo.ROTATORIA && p.estado() > 0.06) {
					double[] tt = q.toque();
					double[] d = q.planejado();
					double dist = QuedaNaMetropole.distRet(new int[] {p.x0(), p.z0(), p.x1(), p.z1()}, tt[0], tt[2], d[0], d[1])
							- q.variante().meiaEnvergadura();
					perdidos += dist < q.fogo().bairro() / 2 ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o degradê conferido em %d prédios trocados de %d quedas: %d fora da regra; perto do deslize sem troca: %d%n",
				conferidos, planosGuardados().size(), foraDaRegra, perdidos);
		assertTrue(conferidos > 100);
		assertEquals(0, foraDaRegra, "a razão do estado fora da regra");
		assertEquals(0, perdidos, "prédios perto do deslize sem o degradê");
		// a prova: o degradê desligado não troca nenhuma ficha
		Resumo r = RESUMOS.get(0);
		Plano sem = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true).sem(Regra.DEGRADE));
		assertTrue(sem.estadosTrocados().isEmpty());
		// a prova do forte: com a DEGRADE_FORTE desligada (o degradê de antes, o tocado × 0,5 a 0,8), algum tocado das primeiras quedas fica
		// acima do teto do forte (0,6)
		int acimaDoForte = 0;
		for (Resumo rr : RESUMOS.subList(0, 10)) {
			Plano fraco = plano(MUNDOS.get(rr.sal()), rr.m(), Regras.PADRAO.comTodas(true).sem(Regra.DEGRADE_FORTE));
			for (double[] t : fraco.estadosTrocados().values()) {
				acimaDoForte += t[2] > 0.5 && t[1] / t[0] > QuedaNaMetropole.TOCADO_FORTE[1] + 1e-9 ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do degradê forte (o de antes, 10 quedas): %d tocados acima do teto do forte%n", acimaDoForte);
		assertTrue(acimaDoForte > 0, "a prova do degradê forte não pega");
	}

	// ======================================================================================= a silhueta do dono (a resposta 3)
	@Test
	void aSilhuetaDoDono() {
		int com = 0;
		int conferidas = 0;
		List<Plano> planos = planosGuardados();
		for (Plano q : planos) {
			for (Corte co : q.cortes()) {
				if (!co.silhueta()) {
					continue;
				}
				com++;
				assertTrue(elegivel(q, co), "a silhueta num prédio que não pode: " + co.predio() + " em " + q);
				conferidas++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a silhueta (o dono: ~20%% das quedas, até 6 andares, quebrada de um lado): conferida em %d das %d quedas "
				+ "guardadas; a fração em todas, no teste da variedade%n", conferidas, planos.size());
		assertTrue(com > 0, "nenhuma silhueta nas quedas guardadas");
		// a prova: um rasgo de mais de 6 andares, ou com as duas asas, não é elegível
		int provas = 0;
		for (Plano q : planos) {
			for (Corte co : q.cortes()) {
				if (co.classe() == Classe.RASGO && !co.silhueta() && !elegivel(q, co)) {
					provas++;
				}
			}
		}
		assertTrue(provas > 0, "todo rasgo é elegível: a conferência não prova nada");
		// A SILHUETA LEGÍVEL (a integração, 10/10/2026): a silhueta no rasgo elegível de maior nota (2 de frente com a deriva debaixo do
		// telhado, 1 só de frente, 0 os outros), pelas leituras da API de todas as quedas; por família e por jeito, os rasgos elegíveis
		int[][] porFamilia = new int[4][4];
		int[][] porJeito = new int[3][4];
		List<Double> folgas = new ArrayList<>();
		List<Double> angulos = new ArrayList<>();
		int silhuetas = 0;
		int[] porNota = new int[3];
		List<String> p = new ArrayList<>();
		List<Leve> vs = leves();
		for (Leve v : vs) {
			int maiorNota = -1;
			double[] daSilhueta = null;
			for (double[] r : v.leituras()) {
				boolean deriva = !Double.isNaN(r[0]) && r[0] >= QuedaNaMetropole.FOLGA_DA_DERIVA;
				boolean frente = !Double.isNaN(r[1]) && r[1] <= QuedaNaMetropole.ANGULO_DA_SILHUETA;
				for (int[] a : new int[][] {porFamilia[(int) r[3]], porJeito[(int) r[4]]}) {
					a[0]++;
					a[1] += frente ? 1 : 0;
					a[2] += deriva && frente ? 1 : 0;
					a[3] += r[2] > 0.5 ? 1 : 0;
				}
				if (!Double.isNaN(r[0])) {
					folgas.add(r[0]);
				}
				if (!Double.isNaN(r[1])) {
					angulos.add(r[1]);
				}
				if (r[2] > 0.5) {
					daSilhueta = r;
				}
				maiorNota = Math.max(maiorNota, nota(r));
			}
			if (daSilhueta == null) {
				continue;
			}
			silhuetas++;
			porNota[nota(daSilhueta)]++;
			if (nota(daSilhueta) < maiorNota) {
				p.add(String.format(Locale.ROOT, "a silhueta com a nota %d e outro rasgo elegível com %d (%s, %s)", nota(daSilhueta), maiorNota, v.familia(),
						v.jeito()));
			}
		}
		StringBuilder s = new StringBuilder();
		for (int f = 0; f < 4; f++) {
			s.append(String.format(Locale.ROOT, "%s %d, %d de frente, %d também com a deriva debaixo do telhado, %d com a silhueta; ", FaixaDoAviao.MEDIDAS.get(f)
					.porte(), porFamilia[f][0], porFamilia[f][1], porFamilia[f][2], porFamilia[f][3]));
		}
		for (Jeito j : Jeito.values()) {
			s.append(String.format(Locale.ROOT, "%s %d, %d, %d, %d; ", j, porJeito[j.ordinal()][0], porJeito[j.ordinal()][1], porJeito[j.ordinal()][2],
					porJeito[j.ordinal()][3]));
		}
		System.out.printf(Locale.ROOT, "[medida] a silhueta legível (os rasgos elegíveis pela escolha de antes, nos planos de agora, %d quedas): %s a folga da "
				+ "deriva %s; o ângulo da entrada %s; %d silhuetas: de frente com a deriva debaixo do telhado %d, só de frente %d, de raspão ou com o eixo "
				+ "ao lado do lote %d%n", vs.size(), s, resumo(folgas), resumo(angulos), silhuetas, porNota[2], porNota[1], porNota[0]);
		assertTrue(p.isEmpty(), "a silhueta legível: " + p.subList(0, Math.min(10, p.size())));
		// a prova da leitura: as mesmas quedas com a escolha de antes (SILHUETA_LEGIVEL desligada) põem a silhueta de raspão, ou com a deriva
		// fora do telhado havendo outro rasgo com ela debaixo
		int ilegiveis = 0;
		int antes = 0;
		int refeitas = 0;
		int[] deAntes = new int[3];
		for (Resumo r : RESUMOS) {
			if (refeitas >= 120) {
				break;
			}
			Plano q = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true).sem(Regra.SILHUETA_LEGIVEL));
			if (q.semLugar()) {
				continue;
			}
			refeitas++;
			int maior = -1;
			double[] daSilhueta = null;
			for (double[] l : leituras(q)) {
				if (l[2] > 0.5) {
					daSilhueta = l;
				}
				maior = Math.max(maior, nota(l));
			}
			if (daSilhueta == null) {
				continue;
			}
			antes++;
			deAntes[nota(daSilhueta)]++;
			ilegiveis += nota(daSilhueta) < maior ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a prova da silhueta legível: %d quedas refeitas com a escolha de antes, %d silhuetas (de frente com a "
				+ "deriva debaixo do telhado %d, só de frente %d, as outras %d), %d com a nota menor que a de outro rasgo elegível%n", refeitas, antes, deAntes[2],
				deAntes[1], deAntes[0], ilegiveis);
		assertTrue(ilegiveis > 0, "a prova: a escolha de antes só pôs silhuetas legíveis");
	}

	// ======================================================================================= o fogo atrás do nariz (a integração)
	/**
	 * O CENTRO DO FOGO ATRÁS DO NARIZ (a integração, 10/10/2026; o plano, 3.9, "o fogo põe o tonel da asa no centro"): em todo rasante com
	 * fogo, o centro fica a pelo menos a ponta do nariz até o tonel da asa da variante atrás de S (com o nariz até S, o tonel do mod Carros
	 * não chega mais à frente), ou em T (o deslize mais curto que isso). A prova: as mesmas quedas com a regra desligada (o sorteio de 0,8 a
	 * 0,95 de T a S, sem saber do avião) põem o centro na frente do que o tonel alcança.
	 */
	// ======================================================================================= a catástrofe (11/10/2026)
	/**
	 * A LARGURA DO CHÃO DESTRUÍDO de uma queda (rasante), ao longo do deslize, a cada 2 blocos de T a S: na reta de través, até 90 de cada
	 * lado, as colunas do núcleo, de monte ou da zona do arrasado de um lote (o chão que a queda reescreve ou deixa sem prédio). {a mediana no
	 * impacto (de T a meia envergadura depois), a mediana no deslize, o desvio sobre a média (a largura constante da estrada de terra dá
	 * perto de 0), a média do último quarto sobre a do segundo (o leque)}; null no mergulho ou no deslize curto.
	 */
	static double[] larguraDestruida(Plano q) {
		if (q.jeito() == Jeito.MERGULHO || q.sParada() - q.sToque() < 24) {
			return null;
		}
		double[] t = q.toque();
		double[] f = q.rumoDoDeslize();
		double comp = q.sParada() - q.sToque();
		double meia = q.variante().meiaEnvergadura();
		List<Double> todas = new ArrayList<>();
		List<Double> noImpacto = new ArrayList<>();
		for (double a = 0; a <= comp; a += 2) {
			int n = 0;
			for (double l = -90; l <= 90; l += 1) {
				int x = (int) Math.floor(t[0] + f[0] * a - f[1] * l);
				int z = (int) Math.floor(t[2] + f[1] * a + f[0] * l);
				Zona zo = q.zona(x, z);
				n += zo == Zona.NUCLEO || zo == Zona.MONTE || q.noArrasado(x, z) ? 1 : 0;
			}
			todas.add((double) n);
			if (a <= meia / 2) {
				noImpacto.add((double) n);
			}
		}
		double media = 0;
		for (double v : todas) {
			media += v;
		}
		media /= todas.size();
		double var = 0;
		for (double v : todas) {
			var += (v - media) * (v - media);
		}
		int quarto = Math.max(1, todas.size() / 4);
		double segundo = 0;
		double ultimo = 0;
		for (int i = 0; i < quarto; i++) {
			segundo += todas.get(Math.min(todas.size() - 1, quarto + i));
			ultimo += todas.get(todas.size() - 1 - i);
		}
		List<Double> a = new ArrayList<>(todas);
		a.sort(null);
		noImpacto.sort(null);
		return new double[] {noImpacto.get(noImpacto.size() / 2), a.get(a.size() / 2), Math.sqrt(var / todas.size()) / Math.max(1, media),
				ultimo / Math.max(1, segundo)};
	}

	/** As colunas no fogo (noFogo) da extensão da queda; 0 sem fogo. */
	static long noFogo(Plano q) {
		if (!q.fogo().tem()) {
			return 0;
		}
		int[] e = q.extensao();
		long n = 0;
		for (int x = e[0]; x <= e[2]; x++) {
			for (int z = e[1]; z <= e[3]; z++) {
				n += q.noFogo(x, z) ? 1 : 0;
			}
		}
		return n;
	}

	/**
	 * A CATÁSTROFE (11/10/2026; a primeira rodada no jogo: de cima, a queda lia como uma estrada de terra estreita, reta e de largura
	 * constante, e quase nenhum prédio destruído de verdade; ⚑ as propostas do agente, docs/arquitetura/08-cidades-e-estradas.md, "A
	 * catástrofe"). Cada medida com a prova pela produção (a regra desligada nas mesmas quedas):
	 * 1. O ARRASADO: os prédios arrasados (D) por queda, na mediana das 609, e nas 40 primeiras sem a FAIXA_LARGA (a prova: menos);
	 * 2. A FAIXA DA LARGURA DO AVIÃO: nos rasantes guardados, a largura do chão destruído no impacto, na mediana, de 1,5 vez a meia envergadura
	 *    ou mais (o avião inteiro bate: a fuselagem e as duas asas); a largura não é constante (o desvio sobre a média de 0,1 ou mais em toda
	 *    queda); o leque (o último quarto do deslize mais largo que o segundo, na mediana). A prova: sem a FAIXA_LARGA, a largura do impacto
	 *    abaixo da meia envergadura;
	 * 3. O FOGO ESPALHADO: as colunas no fogo, nas quedas guardadas com fogo, mais que o círculo de antes (a prova: FOGO_ESPALHADO desligada);
	 * 4. A CAMA DA CAUDA DE PÉ: nos rasantes guardados com a cauda de pé, a cama em metade ou mais; toda coluna dela do núcleo no nível dela
	 *    (o degrau de até 2 no lugar dela) e sem laje solta; a prova: CAMA_DA_CAUDA desligada, nenhuma.
	 */
	@Test
	void aCatastrofe() {
		// 1. o arrasado por queda
		List<Double> arrasados = new ArrayList<>();
		for (Leve v : leves()) {
			arrasados.add((double) v.classes().getOrDefault("D", 0));
		}
		arrasados.sort(null);
		double medianaD = arrasados.get(arrasados.size() / 2);
		List<Double> arrasadosSem = new ArrayList<>();
		List<Double> impactoSem = new ArrayList<>();
		List<Double> fogoSem = new ArrayList<>();
		List<Double> fogoCom = new ArrayList<>();
		int camasSem = 0;
		for (Plano q : planosGuardados()) {
			Plano sem = plano(MUNDOS.get(salDe(q)), q.metropole(), Regras.PADRAO.comTodas(true).sem(Regra.FAIXA_LARGA, Regra.FOGO_ESPALHADO,
					Regra.CAMA_DA_CAUDA));
			arrasadosSem.add((double) classes(sem).getOrDefault("D", 0));
			double[] ls = larguraDestruida(sem);
			if (ls != null) {
				impactoSem.add(ls[0] / sem.variante().meiaEnvergadura());
			}
			if (q.fogo().tem()) {
				fogoCom.add((double) noFogo(q));
				fogoSem.add((double) noFogo(sem));
			}
			camasSem += sem.camaDaCauda() != null ? 1 : 0;
		}
		arrasadosSem.sort(null);
		// 2. a largura
		List<Double> impacto = new ArrayList<>();
		List<Double> variacao = new ArrayList<>();
		List<Double> leque = new ArrayList<>();
		List<Double> deslize = new ArrayList<>();
		int camas = 0;
		int dePe = 0;
		int camaRuim = 0;
		for (Plano q : planosGuardados()) {
			double[] l = larguraDestruida(q);
			if (l != null) {
				impacto.add(l[0] / q.variante().meiaEnvergadura());
				deslize.add(l[1]);
				variacao.add(l[2]);
				leque.add(l[3]);
			}
			if (q.jeito() != Jeito.MERGULHO && q.cauda().pose() == PoseDaCauda.DE_PE) {
				dePe++;
				double[] cama = q.camaDaCauda();
				if (cama != null) {
					camas++;
					int r = (int) Math.ceil(Math.sqrt(cama[4] * cama[4] + cama[5] * cama[5])) + 1;
					for (int x = (int) Math.floor(cama[0]) - r; x <= (int) Math.floor(cama[0]) + r; x++) {
						for (int z = (int) Math.floor(cama[1]) - r; z <= (int) Math.floor(cama[1]) + r; z++) {
							double dx = x + 0.5 - cama[0];
							double dz = z + 0.5 - cama[1];
							boolean dentro = Math.abs(dx * cama[2] + dz * cama[3]) <= cama[4] && Math.abs(-dx * cama[3] + dz * cama[2]) <= cama[5];
							if (!dentro || !q.nucleo(x, z)) {
								continue;
							}
							int d = q.topo(x, z) - (int) cama[6];
							int deltaDaBase = (int) cama[6] - q.base(x, z);
							boolean noNivel = d == 0 || Math.abs(deltaDaBase) > 2 && Math.abs(d) == Math.abs(deltaDaBase) - 2;
							camaRuim += !noNivel || q.lajeSolta(x, z) ? 1 : 0;
						}
					}
				}
			}
		}
		Collections.sort(impacto);
		Collections.sort(impactoSem);
		Collections.sort(variacao);
		Collections.sort(leque);
		Collections.sort(deslize);
		Collections.sort(fogoCom);
		Collections.sort(fogoSem);
		System.out.printf(Locale.ROOT, "[medida] a catástrofe: o arrasado (D) por queda, mediana %.0f nas %d (sem a faixa larga, nas %d guardadas, %.0f); a "
				+ "largura do chão destruído no impacto sobre a meia envergadura, %s (sem a faixa larga, %s); no deslize, %s; a variação (o desvio "
				+ "sobre a média), %s; o leque (o último quarto sobre o segundo), %s; as colunas no fogo, %s (sem as chamas, %s); a cama da cauda em %d "
				+ "de %d rasantes com a cauda de pé (sem a regra, %d), %d colunas dela fora do nível ou com laje%n", medianaD, arrasados.size(),
				arrasadosSem.size(), arrasadosSem.get(arrasadosSem.size() / 2), resumo(impacto), resumo(impactoSem), resumo(deslize), resumo(variacao),
				resumo(leque), resumo(fogoCom), resumo(fogoSem), camas, dePe, camasSem, camaRuim);
		assertTrue(medianaD >= 2 * arrasadosSem.get(arrasadosSem.size() / 2) && medianaD >= 6, "pouco arrasado: " + medianaD);
		assertTrue(impacto.get(impacto.size() / 2) >= 1.5, "o impacto estreito: " + resumo(impacto));
		assertTrue(impactoSem.get(impactoSem.size() / 2) < 1.0, "a prova da largura do impacto não pega: " + resumo(impactoSem));
		assertTrue(variacao.get(0) >= 0.1, "a largura constante (a estrada de terra) em alguma queda: " + resumo(variacao));
		assertTrue(leque.get(leque.size() / 2) > 1.0, "o leque não abre: " + resumo(leque));
		assertTrue(fogoCom.get(fogoCom.size() / 2) > 1.3 * fogoSem.get(fogoSem.size() / 2), "o fogo não se espalhou: " + resumo(fogoCom));
		assertTrue(camas >= dePe / 2 && dePe > 0, "pouca cama da cauda: " + camas + " de " + dePe);
		assertEquals(0, camaRuim, "a cama da cauda fora do nível ou com laje");
		assertEquals(0, camasSem, "a prova: a cama sem a regra");
	}

	@Test
	void oFogoAtrasDoNariz() {
		int n = 0;
		int presos = 0;
		int emT = 0;
		List<String> p = new ArrayList<>();
		for (Leve v : leves()) {
			double[] f = v.fogoAtras();
			if (f == null) {
				continue;
			}
			n++;
			if (f[1] < 1e-6) {
				emT++;
			} else if (f[0] < -1e-6) {
				p.add(String.format(Locale.ROOT, "o centro do fogo %.1f na frente do que o tonel alcança (%s, %s)", -f[0], v.familia(), v.jeito()));
			} else if (f[0] < 1e-6) {
				presos++;
			}
		}
		int naFrente = 0;
		int refeitas = 0;
		for (Resumo r : RESUMOS) {
			if (refeitas >= 60) {
				break;
			}
			Plano q = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true).sem(Regra.FOGO_ATRAS_DO_NARIZ));
			double[] f = q.semLugar() ? null : fogoAtras(q);
			if (f == null) {
				continue;
			}
			refeitas++;
			naFrente += f[0] < -1e-6 && f[1] > 1e-6 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o fogo atrás do nariz: %d rasantes com fogo, %d com o centro puxado para trás (a ponta do nariz até o tonel "
				+ "da asa antes de S), %d em T (o deslize mais curto); a prova (o sorteio de antes), %d de %d com o centro na frente do que o tonel alcança%n",
				n, presos, emT, naFrente, refeitas);
		assertTrue(p.isEmpty(), "o fogo atrás do nariz: " + p.subList(0, Math.min(10, p.size())));
		assertTrue(n > 100 && presos > 0, "poucos rasantes com fogo ou nenhum centro puxado: " + n + ", " + presos);
		assertTrue(naFrente > 0, "a prova: o sorteio de antes não pôs nenhum centro na frente do tonel");
	}

	// ======================================================================= o leito e a laje do plano (a revisão da integração)
	/** Quantas quedas a prova do leito refaz (as de cauda não de pé nos rasantes) e quantas a prova da laje. */
	static final int PROVAS_DO_LEITO = 250;
	static final int PROVAS_DA_LAJE = 10;

	/**
	 * O LEITO DA CAUDA PRESA E A LAJE SOLTA NO PLANO (a revisão da integração, 11/10/2026), pelas regras do plano:
	 * <ul>
	 * <li>o LEITO: toda cauda presa do plano tem o leito, e só a presa o tem; por família, quantas quedas ficam com a presa (o jato largo e o
	 * médio quase nunca: o grupo da cauda deles é largo, e o leito pede a laje de todo andar debaixo dele) e o prédio de cada uma. A prova
	 * (Regra.LEITO_DA_CAUDA desligada) refaz as quedas de cauda deitada ou presa dos rasantes: nenhuma tem o leito, e a presa de antes volta
	 * (o último alto cortado de 3 a 8 andares, quase sempre sem lugar para a cauda);</li>
	 * <li>a LAJE SOLTA: só na beira do núcleo, na PISTA da rua (o Leito pelas ruas da planta, a conta daqui, à parte da do plano), sem a
	 * marca queimada e sem a terra jogada; na fração da queda (de 15 a 30% dessas colunas, LAJE_NA_BEIRA). A prova (Regra.LAJE_SOLTA
	 * desligada): nenhuma laje.</li>
	 * </ul>
	 */
	@Test
	void oLeitoEALajeDoPlano() {
		int[] presasPorFamilia = new int[4];
		int[] rasantesPorFamilia = new int[4];
		List<String> predios = new ArrayList<>();
		List<String> p = new ArrayList<>();
		for (int i = 0; i < ALEM.size(); i++) {
			Leve v = ALEM.get(i);
			if (v == null || v.jeito() == Jeito.MERGULHO) {
				continue;
			}
			int f = FaixaDoAviao.indice(v.familia());
			rasantesPorFamilia[f]++;
			if (v.cauda() == PoseDaCauda.PRESA) {
				presasPorFamilia[f]++;
				predios.add(v.familia() + ": " + v.predioDaPresa());
				if (v.predioDaPresa() == null) {
					p.add("a cauda presa sem o leito (" + v.familia() + ")");
				}
			} else if (v.predioDaPresa() != null) {
				p.add("o leito sem a cauda presa (" + v.familia() + ")");
			}
		}
		// a prova do leito: as quedas de cauda deitada ou presa dos rasantes, de novo sem a regra
		int refeitas = 0;
		int presasSemRegra = 0;
		int comLeitoSemRegra = 0;
		int[] semRegraPorFamilia = new int[4];
		for (int i = 0; i < RESUMOS.size() && refeitas < PROVAS_DO_LEITO; i++) {
			Leve v = ALEM.get(i);
			if (v == null || v.jeito() == Jeito.MERGULHO || v.cauda() == PoseDaCauda.DE_PE) {
				continue;
			}
			Resumo r = RESUMOS.get(i);
			Plano q = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true).sem(Regra.LEITO_DA_CAUDA));
			refeitas++;
			if (q.cauda().pose() == PoseDaCauda.PRESA) {
				presasSemRegra++;
				semRegraPorFamilia[FaixaDoAviao.indice(q.familia())]++;
			}
			comLeitoSemRegra += Double.isNaN(q.cauda().x()) ? 0 : 1;
		}
		// a laje: nas quedas guardadas, cada coluna do núcleo com ela, pela conta daqui (o Leito pelas ruas da planta inteira)
		int lajes = 0;
		int lajesDaFaixa = 0;
		int beirasNaPista = 0;
		int lajesSemRegra = 0;
		int quedasDaLaje = 0;
		for (Plano q : planosGuardados()) {
			if (quedasDaLaje++ >= PROVAS_DA_LAJE) {
				break;
			}
			List<Povoados.Trecho> ruas = q.cidade().planta.ruas();
			Plano sem = plano(MUNDOS.get(salDe(q)), q.metropole(), Regras.PADRAO.comTodas(true).sem(Regra.LAJE_SOLTA));
			for (long k : q.chunks()) {
				for (int x = (int) (k >> 32) * 16; x < (int) (k >> 32) * 16 + 16; x++) {
					for (int z = (int) k * 16; z < (int) k * 16 + 16; z++) {
						Marca mk = q.marca(x, z);
						if (mk == null) {
							continue;
						}
						com.devilsden.ruinas.estrada.Leito l = com.devilsden.ruinas.estrada.Leito.em(ruas, x, z);
						// a pista limpa: o asfalto rachado (sem a terra, a valeta, o morrinho e o queimado); a laje da beira (o núcleo de antes) e a do
						// chão da faixa larga (a catástrofe, 11/10/2026: o asfalto arrancado em placas, nos riscos da pista), cada uma na sua conta
						boolean pistaLimpa = mk.rua() && !mk.revirada() && mk.delta() == 0 && !mk.queimado() && l != null
								&& l.faixa() == com.devilsden.ruinas.estrada.Leito.Faixa.PISTA;
						boolean naPista = !mk.leque() && mk.beira() && pistaLimpa;
						beirasNaPista += naPista ? 1 : 0;
						if (q.lajeSolta(x, z)) {
							if (mk.leque()) {
								lajesDaFaixa++;
							} else {
								lajes++;
							}
							if (mk.leque() ? !pistaLimpa : !naPista) {
								p.add(String.format(Locale.ROOT, "%s: a laje solta em (%d, %d) fora da pista da beira (%s, %s)", q, x, z, mk, l == null ? null : l.faixa()));
							}
						}
						lajesSemRegra += sem.lajeSolta(x, z) ? 1 : 0;
					}
				}
			}
		}
		StringBuilder s = new StringBuilder();
		for (int f = 0; f < 4; f++) {
			s.append(String.format(Locale.ROOT, "%s %d de %d rasantes (sem a regra, %d); ", FaixaDoAviao.MEDIDAS.get(f).porte(), presasPorFamilia[f],
					rasantesPorFamilia[f], semRegraPorFamilia[f]));
		}
		System.out.printf(Locale.ROOT, "[medida] o leito da cauda presa no plano: a presa por família, %s os prédios %s; a prova (sem a regra, %d quedas de cauda "
				+ "deitada ou presa refeitas), %d presas, %d com o leito%n", s, predios, refeitas, presasSemRegra, comLeitoSemRegra);
		System.out.printf(Locale.ROOT, "[medida] a laje solta no plano (%d quedas): %d colunas de %d da beira na pista (%.1f%%) e %d do chão da faixa larga, "
				+ "todas na pista limpa; a prova (sem a regra), %d%n", Math.min(PROVAS_DA_LAJE, quedasDaLaje), lajes, beirasNaPista,
				100.0 * lajes / Math.max(1, beirasNaPista), lajesDaFaixa, lajesSemRegra);
		assertTrue(p.isEmpty(), "o leito e a laje do plano: " + p.subList(0, Math.min(10, p.size())));
		assertTrue(predios.size() > 0, "nenhuma cauda presa com o leito");
		assertEquals(0, comLeitoSemRegra, "a prova: o leito sem a regra");
		assertTrue(presasSemRegra > predios.size(), "a prova: sem a regra, a presa de antes não voltou (" + presasSemRegra + ")");
		assertTrue(lajes > 0 && lajes >= 0.12 * beirasNaPista && lajes <= 0.33 * beirasNaPista, "a laje solta em " + lajes + " de " + beirasNaPista);
		assertEquals(0, lajesSemRegra, "a prova: a laje sem a regra");
	}

	/** O sal do mundo do plano (o da semente da metrópole entre os mundos dos testes). */
	static long salDe(Plano q) {
		for (Resumo r : RESUMOS) {
			if (r.plano() == q) {
				return r.sal();
			}
		}
		throw new IllegalStateException("o plano não é dos guardados: " + q);
	}

	/** O rasgo que a escolha de antes aceitava (o dono: até 6 andares, quebrada de um lado; a crítica, 1: com armação; só nos rasantes)? */
	static boolean elegivelAntes(Plano q, Corte co) {
		double inteira = q.variante().meiaEnvergadura();
		boolean esq = co.estado().meiaEsquerda() < inteira - 1;
		boolean dir = co.estado().meiaDireita() < inteira - 1;
		return co.classe() == Classe.RASGO && q.jeito() != Jeito.MERGULHO && co.predio().andares() <= QuedaNaMetropole.ANDARES_DA_SILHUETA && co.armacao()
				&& esq != dir;
	}

	/** O rasgo pode ter a silhueta (a escolha de antes; a nota escolhe entre eles)? */
	static boolean elegivel(Plano q, Corte co) {
		return elegivelAntes(q, co);
	}

	/** A NOTA da silhueta pela leitura {a folga da deriva, o ângulo, ...}: 2 de frente com a deriva debaixo do telhado, 1 só de frente, 0 os outros. */
	static int nota(double[] r) {
		if (Double.isNaN(r[1]) || r[1] > QuedaNaMetropole.ANGULO_DA_SILHUETA) {
			return 0;
		}
		return !Double.isNaN(r[0]) && r[0] >= QuedaNaMetropole.FOLGA_DA_DERIVA ? 2 : 1;
	}

	/**
	 * A LEITURA DA SILHUETA no prédio, pela API (a integração, 10/10/2026): {a folga da deriva, o ângulo da entrada}. A FOLGA: nas colunas
	 * do lote em que algum bloco sólido do desenho cru (sem o vidro) é tocado pela DERIVA (o Plano.faixa), o menor (o alto da coluna menos o
	 * bloco mais alto da deriva ali): 0, a deriva chega ao alto da coluna (passa por cima do telhado); NaN, sem a deriva. O ÂNGULO (graus):
	 * entre o rumo da linha no lote (o voo; o deslize no prédio golpeado depois de T) e a normal da face do lote por onde o eixo entra,
	 * achada andando pelo eixo de fora para dentro a cada 1/16 de bloco (NaN: o eixo não passa pelo lote).
	 */
	static double[] leitura(Plano q, Corte co) {
		Predio p = co.predio();
		Volume v = Arquiteto.desenhoCru(p).volume();
		int menor = Integer.MAX_VALUE;
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				int alto = -1;
				int deriva = -1;
				for (int y = 1; y < v.altura; y++) {
					Peca pc = v.em(x, y, z);
					if (!pc.solida() || QuedaNaMetropole.Varredura.vidro(pc)) {
						continue;
					}
					alto = y;
					if (q.faixa(p.x0() + x, p.piso() + y, p.z0() + z).lamina() == FaixaDoAviao.Lamina.DERIVA) {
						deriva = y;
					}
				}
				if (deriva >= 0) {
					menor = Math.min(menor, alto - deriva);
				}
			}
		}
		boolean noDeslize = co.tau() >= q.sToque();
		double[] o = noDeslize ? q.toque() : q.entrada();
		double[] f = noDeslize ? q.rumoDoDeslize() : q.rumoDoVoo();
		double angulo = Double.NaN;
		boolean antes = false;
		for (int i = -16 * 2000; i <= 16 * 2000; i++) {
			double t = i / 16.0;
			double x = o[0] + f[0] * t;
			double z = o[2] + f[1] * t;
			boolean dentro = x >= p.x0() && x <= p.x1() + 1 && z >= p.z0() && z <= p.z1() + 1;
			if (dentro && antes) {
				// a face que o passo atravessou: a do x (normal em x) ou a do z
				double xa = x - f[0] / 16.0;
				boolean pelaFaceDoX = xa < p.x0() || xa > p.x1() + 1;
				angulo = Math.toDegrees(Math.acos(Math.min(1, Math.abs(pelaFaceDoX ? f[0] : f[1]))));
				break;
			}
			antes = !dentro;
		}
		return new double[] {menor == Integer.MAX_VALUE ? Double.NaN : menor, angulo};
	}

	// ======================================================================================= a API do plano
	/**
	 * A API do plano (o que as partes b, c e d leem) conferida contra ela mesma: os cortes em ordem de τ com o golpe dentro do lote; o topo
	 * do núcleo é a base mais a marca; o núcleo nunca num lote que não é o arrasado; o monte nunca num lote intocado; a peça e onde cai a
	 * peça do voo nunca num lote de pé; o mobiliário no núcleo não nasce; o carro no núcleo sai. Os problemas.
	 */
	static List<String> api(Plano q) {
		List<String> p = new ArrayList<>();
		QuedaNaMetropole.Cidade c = q.cidade();
		double tau = -Double.MAX_VALUE;
		for (Corte co : q.cortes()) {
			if (!co.classe().golpe()) {
				continue;
			}
			if (co.tau() < tau) {
				p.add("os cortes fora da ordem de τ");
			}
			tau = co.tau();
			if (q.corte(co.predio()) != co) {
				p.add("o corte pela ficha não é o da lista");
			}
			int[] b = co.caixa();
			Predio pr = co.predio();
			if (b[0] < pr.x0() || b[3] > pr.x1() || b[2] < pr.z0() || b[5] > pr.z1()) {
				p.add("o golpe fora do lote de " + pr);
			}
			// o E sem armação é o arrasado da asa (a crítica, 1): nenhum só a asa golpeado pela varredura sem armação, fora do lote aberto; o
			// arrasado da asa tira o lote inteiro do fundo da fenda para cima (o Plano.em nos quatro cantos do lote, no fundo da fenda e no
			// alto dela: o alto do desenho pode passar do número de andares, o telhado e a torre da igreja)
			if (co.classe() == Classe.SO_A_ASA && !co.armacao() && !QuedaNaMetropole.aberto(pr) && co.miolo() + co.casca() > 0) {
				p.add("o só a asa sem armação de pé: " + pr.tipo());
			}
			if (co.separado()) {
				if (co.classe() != Classe.ARRASADO || co.armacao()) {
					p.add("o arrasado da asa como " + co.classe() + (co.armacao() ? ", com armação" : ""));
				}
				for (int[] canto : new int[][] {{pr.x0(), pr.z0()}, {pr.x1(), pr.z0()}, {pr.x0(), pr.z1()}, {pr.x1(), pr.z1()}}) {
					for (int y : new int[] {Math.max(pr.piso() + 1, co.fundo()), Math.max(pr.piso() + 1, co.caixa()[4])}) {
						if (q.em(co, canto[0], y, canto[1]) != FaixaDoAviao.Parte.MIOLO) {
							p.add("o arrasado da asa deixa o canto de " + pr.tipo() + " em " + canto[0] + "," + y + "," + canto[1]);
						}
					}
				}
			}
		}
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			for (int x = cx * 16; x < cx * 16 + 16; x++) {
				for (int z = cz * 16; z < cz * 16 + 16; z++) {
					Zona zona = q.zona(x, z);
					Predio lote = c.loteEm(x, z);
					Corte co = lote == null ? null : q.corte(lote);
					if (zona == Zona.NUCLEO) {
						Marca mk = q.marca(x, z);
						if (q.topo(x, z) != q.base(x, z) + mk.delta()) {
							p.add("o topo não é a base mais a marca em " + x + "," + z);
						}
						if (lote != null && (co == null || co.classe() != Classe.ARRASADO)) {
							p.add("o núcleo no lote de pé de " + lote.tipo() + " em " + x + "," + z);
						}
						if (q.estadoDoObjeto(Objeto.POSTE, x, z).estado() != QuedaNaMetropole.EstadoForcado.NAO_NASCE) {
							p.add("o poste nasce no núcleo");
						}
						if (!q.engole(x, z, x, z)) {
							p.add("o carro no núcleo fica");
						}
					}
					if (q.monte(x, z) > 0 && lote != null && (co == null || !co.classe().golpe())) {
						p.add("o monte no lote intocado em " + x + "," + z);
					}
					if (zona != Zona.FORA && q.lugarDePeca(x, z) && lote != null && (co == null || co.classe() != Classe.ARRASADO)) {
						p.add("a peça no lote de pé em " + x + "," + z);
					}
				}
			}
		}
		for (Destroco d : q.destrocos()) {
			if (!Double.isNaN(d.caiX()) && c.loteEm((int) Math.floor(d.caiX()), (int) Math.floor(d.caiZ())) != null) {
				p.add("a peça do voo cai num lote");
			}
		}
		// onde o avião parou (a revisão da parte a, 10/10/2026): o lote aberto (o parque, o estacionamento) onde S ficou é arrasado, nunca a
		// parada no prédio; em D (e no lote aberto), a coluna de S é lugar de peça (o nariz e as peças do chão vão para lá: a parte d)
		double[] s = q.parada();
		int sx = (int) Math.floor(s[0]);
		int sz = (int) Math.floor(s[2]);
		Predio emS = c.loteEm(sx, sz);
		if (QuedaNaMetropole.aberto(emS)) {
			Corte co = q.corte(emS);
			if (q.ondeParou() == Parada.NO_PREDIO || co == null || co.classe() != Classe.ARRASADO) {
				p.add("S no lote aberto de " + emS.tipo() + " como " + q.ondeParou() + " e " + (co == null ? "sem corte" : co.classe()));
			}
		}
		if ((q.ondeParou() == Parada.NO_DESTROCO || QuedaNaMetropole.aberto(emS)) && !q.lugarDePeca(sx, sz)) {
			p.add("S sem lugar de peça (" + q.ondeParou() + (emS == null ? "" : ", no lote de " + emS.tipo()) + ")");
		}
		return p;
	}

	@Test
	void aApiDoPlanoEInteira() {
		int problemas = 0;
		List<String> exemplos = new ArrayList<>();
		for (Resumo r : RESUMOS) {
			List<String> p = r.problemas().getOrDefault("api", List.of());
			problemas += p.size();
			if (!p.isEmpty() && exemplos.size() < 5) {
				exemplos.add(r.m() + ": " + p.subList(0, Math.min(3, p.size())));
			}
		}
		List<Double> golpeados = new ArrayList<>();
		List<Double> montes = new ArrayList<>();
		List<Double> destrocos = new ArrayList<>();
		Map<String, Integer> classes = new TreeMap<>();
		int fogo = 0;
		for (Leve v : leves()) {
			golpeados.add((double) v.golpeados());
			montes.add((double) v.montes());
			destrocos.add((double) v.destrocos());
			v.classes().forEach((k, n) -> classes.merge(k, n, Integer::sum));
			fogo += v.comFogo() ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] os prédios golpeados por queda %s; as classes %s; os montes %s; os destroços do ar %s; com fogo %d de %d%n",
				resumo(golpeados), classes, resumo(montes), resumo(destrocos), fogo, leves().size());
		assertEquals(0, problemas, exemplos.toString());
		// onde o avião parou (a revisão, 10/10/2026): S num lote aberto, e S como lugar de peça por onde parou
		Map<String, Integer> lotesDeS = new TreeMap<>();
		Map<String, int[]> pecaPorParada = new TreeMap<>();
		List<Integer> abertos = new ArrayList<>();
		for (int i = 0; i < ALEM.size(); i++) {
			Leve v = ALEM.get(i);
			if (v == null) {
				continue;
			}
			lotesDeS.merge(v.loteDeS() == null ? "rua" : v.loteDeS(), 1, Integer::sum);
			int[] c = pecaPorParada.computeIfAbsent(v.parada().name(), k -> new int[2]);
			c[0]++;
			c[1] += v.pecaEmS() ? 1 : 0;
			if ("parque".equals(v.loteDeS()) || "estacionamento".equals(v.loteDeS())) {
				abertos.add(i);
			}
		}
		StringBuilder pp = new StringBuilder();
		pecaPorParada.forEach((k, c) -> pp.append(String.format(Locale.ROOT, "%s %d de %d; ", k, c[1], c[0])));
		System.out.printf(Locale.ROOT, "[medida] onde o nariz parou (S), por lote: %s; S como lugar de peça, por onde parou: %s%n", lotesDeS, pp);
		assertFalse(abertos.isEmpty(), "nenhum S num lote aberto: a regra não foi conferida");
		// a prova: sem a regra do lote aberto, o parque ou o estacionamento onde S ficou vira a parada ou o alto cortado (sem o núcleo e sem
		// as peças no lugar aberto onde o avião parou)
		int pegos = 0;
		for (int i : abertos) {
			Resumo r = RESUMOS.get(i);
			Plano sem = plano(MUNDOS.get(r.sal()), r.m(), Regras.PADRAO.comTodas(true).sem(Regra.LOTE_ABERTO));
			if (!sem.semLugar() && api(sem).stream().anyMatch(x -> x.startsWith("S "))) {
				pegos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do lote aberto: sem a regra, %d dos %d S em parque ou estacionamento ficam sem o arrasado ou sem o "
				+ "lugar de peça%n", pegos, abertos.size());
		assertTrue(pegos > 0, "sem a regra do lote aberto, nada mudou em S: o teste não prova nada");
		// a tabela do mobiliário forçado (o estudo, 5.4): fora das zonas, nada; no núcleo, não nasce
		assertNull(Plano.forcado(Objeto.SEMAFORO, Zona.FORA, 0.3));
		assertEquals(QuedaNaMetropole.EstadoForcado.NAO_NASCE, Plano.forcado(Objeto.ABRIGO, Zona.MONTE, 0.9).estado());
		assertTrue(Plano.forcado(Objeto.PLACA, Zona.FOGO, 0.1).noMinimo());
		assertTrue(golpeados.stream().mapToDouble(Double::doubleValue).sum() > 0);
		// o E sem armação é o arrasado da asa (a crítica, 1; a segunda revisão, 10/10/2026): a prova, sem a regra o só a asa sem armação fica
		// de pé (a API acima o pega)
		int separados = 0;
		for (Leve v : leves()) {
			separados += v.separados();
		}
		Rodovias w = MUNDOS.get(11L);
		int dePe = 0;
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 20 || dePe > 0) {
				break;
			}
			Plano sem = plano(w, m, Regras.PADRAO.comTodas(true).sem(Regra.ASA_SEPARA));
			dePe += !sem.semLugar() && api(sem).stream().anyMatch(x -> x.startsWith("o só a asa sem armação")) ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o arrasado da asa (o E sem armação, a crítica, 1): %d prédios nas %d quedas; a prova, sem a regra, o só a "
				+ "asa sem armação de pé em %d cidade(s)%n", separados, leves().size(), dePe);
		assertTrue(separados > 0, "nenhum arrasado da asa: a regra não foi conferida");
		assertTrue(dePe > 0, "sem a regra, nenhum só a asa sem armação: o teste não prova nada");
	}

	// ======================================================================================= o motor sai no prédio (D 3.2)
	/**
	 * O MOTOR SAI NUM PRÉDIO (D 3.2, "quando bate num prédio na altura dele"; a crítica, 7: "o motor no prédio que o arrancou"; a segunda
	 * revisão da parte a, 10/10/2026): o miolo do motor somado no prédio inteiro, por lado, através dos grupos de τ. Nos rasantes, alguma
	 * fração tem um destroço MOTOR num prédio (a semente dele), e cada um é de um prédio golpeado do plano (o corte com golpe, o primeiro τ
	 * antes do do motor). A prova: a conta de antes, só dentro de cada grupo de mesmo τ (MOTOR_NO_PREDIO desligada), não solta nenhum (o τ é
	 * contínuo: um ou dois blocos por grupo).
	 */
	@Test
	void oMotorSaiNoPredio() {
		int rasantes = 0;
		int comMotorNoPredio = 0;
		int[] soma = new int[3];
		for (Leve v : leves()) {
			soma[0] += v.motores()[0];
			soma[1] += v.motores()[1];
			soma[2] += v.motores()[2];
			if (v.jeito() != Jeito.MERGULHO) {
				rasantes++;
				comMotorNoPredio += v.motores()[0] > 0 ? 1 : 0;
			}
		}
		List<String> problemas = new ArrayList<>();
		for (Plano q : planosGuardados()) {
			for (Destroco d : q.destrocos()) {
				if (d.papel() != QuedaNaMetropole.Papel.MOTOR || d.predio() == 0) {
					continue;
				}
				Corte co = q.corte(d.predio());
				if (co == null || !co.classe().golpe() || co.tau() > d.tau() + 1e-9) {
					problemas.add(q + ": o motor num prédio sem o golpe dele (" + (co == null ? "sem corte" : co.classe() + ", τ " + co.tau()) + ")");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os motores: %d soltos num prédio (%d antes de T) e %d no chão, nas %d quedas; os rasantes com algum motor "
				+ "num prédio: %d de %d (%.0f%%)%n", soma[0], soma[2], soma[1], leves().size(), comMotorNoPredio, rasantes, 100.0 * comMotorNoPredio / rasantes);
		assertTrue(problemas.isEmpty(), problemas.toString());
		assertTrue(comMotorNoPredio >= 0.25 * rasantes, "o motor num prédio em só " + comMotorNoPredio + " de " + rasantes + " rasantes");
		// a prova: a conta por grupo de τ não solta nenhum motor num prédio
		Rodovias w = MUNDOS.get(11L);
		int porGrupo = 0;
		int rasantesDaProva = 0;
		int k = 0;
		for (Povoado m : metropoles(w)) {
			if (k++ >= 40) {
				break;
			}
			Plano q = plano(w, m, Regras.PADRAO.comTodas(true).sem(Regra.MOTOR_NO_PREDIO));
			if (q.semLugar() || q.jeito() == Jeito.MERGULHO) {
				continue;
			}
			rasantesDaProva++;
			porGrupo += motores(q)[0] > 0 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do motor no prédio: pela conta de antes (só dentro de cada grupo de τ), %d de %d rasantes do mundo "
				+ "11 com um motor num prédio%n", porGrupo, rasantesDaProva);
		assertTrue(rasantesDaProva > 0 && porGrupo < 0.25 * rasantesDaProva, "a conta por grupo de τ passou: o teste não prova nada");
	}

	// ======================================================================================= os postes de luz da rua (o plano, 3.7)
	/**
	 * OS POSTES DA RUA (o plano, 2.2 e 3.7; a segunda revisão da parte a, 10/10/2026): em todos os postes das ruas das quedas guardadas, o
	 * poste que nasce (o estadoDoPoste) não tem nenhuma coluna da pegada (o pé, o braço do inteiro, o caído: as PostesDeLuz.pecas) no núcleo
	 * nem num monte; o estado forçado segue a tabela 4.8 na zona do pé; e é conta pura (o mesmo poste duas vezes dá o mesmo). A prova: só a
	 * coluna do pé (PEGADA_DO_POSTE desligada, o estadoDoObjeto de antes) deixa o braço ou o caído no núcleo ou num monte.
	 */
	@Test
	void osPostesDaRua() {
		Map<String, Integer> estados = new TreeMap<>();
		int[] contas = new int[4];
		int pegos = 0;
		List<String> problemas = new ArrayList<>();
		for (Resumo r : RESUMOS) {
			Plano q = r.plano();
			if (q == null || q.semLugar()) {
				continue;
			}
			Rodovias w = MUNDOS.get(r.sal());
			List<com.devilsden.ruinas.estrada.PostesDeLuz.Poste> perto = postesPerto(q, w);
			for (com.devilsden.ruinas.estrada.PostesDeLuz.Poste p : perto) {
				contas[0]++;
				com.devilsden.ruinas.estrada.PostesDeLuz.Poste f = q.estadoDoPoste(p);
				if (f == null) {
					contas[1]++;
					assertTrue(q.apagaPoste(p));
					continue;
				}
				assertFalse(q.apagaPoste(p));
				estados.merge(p.estado() + "→" + f.estado(), 1, Integer::sum);
				contas[2] += f != p ? 1 : 0;
				contas[3] += f.estado() == com.devilsden.ruinas.estrada.PostesDeLuz.Estado.CAIDO && f.dirX() == -p.dirX() && f.dirZ() == -p.dirZ() ? 1 : 0;
				if (encosta(q, f)) {
					problemas.add(q + ": o poste " + f.estado() + " em " + f.x() + "," + f.z() + " encosta no núcleo ou num monte");
				}
				QuedaNaMetropole.Forcado fo = q.estadoDoObjeto(Objeto.POSTE, p.x(), p.z());
				if (fo != null && !fo.noMinimo() && f.estado().name().equals("INTEIRO")) {
					problemas.add(q + ": o poste da zona " + q.zona(p.x(), p.z()) + " ficou inteiro");
				}
				com.devilsden.ruinas.estrada.PostesDeLuz.Poste deNovo = q.estadoDoPoste(p);
				if (!f.equals(deNovo)) {
					problemas.add(q + ": o poste mudou na segunda conta");
				}
			}
			if (pegos == 0) {
				Plano sem = plano(w, r.m(), Regras.PADRAO.comTodas(true).sem(Regra.PEGADA_DO_POSTE));
				for (com.devilsden.ruinas.estrada.PostesDeLuz.Poste p : postesPerto(sem, w)) {
					com.devilsden.ruinas.estrada.PostesDeLuz.Poste f = sem.estadoDoPoste(p);
					pegos += f != null && encosta(sem, f) ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os postes da rua perto das %d quedas guardadas: %d postes, %d não nascem, %d mudados pela queda (%d caídos "
				+ "virados para fora do núcleo); de → para %s; a prova, só o pé: %d postes com o braço ou o caído no núcleo ou num monte%n",
				planosGuardados().size(), contas[0], contas[1], contas[2], contas[3], estados, pegos);
		assertTrue(problemas.isEmpty(), problemas.subList(0, Math.min(5, problemas.size())).toString());
		assertTrue(contas[1] > 0 && contas[2] > 0, "nenhum poste apagado ou mudado: a regra não foi conferida");
		assertTrue(pegos > 0, "só com o pé, nenhum poste encosta: o teste não prova nada");
	}

	/** Os postes das ruas da cidade com o pé a até 4 da extensão da queda. */
	static List<com.devilsden.ruinas.estrada.PostesDeLuz.Poste> postesPerto(Plano q, Rodovias w) {
		int[] e = q.extensao();
		List<com.devilsden.ruinas.estrada.PostesDeLuz.Poste> l = new ArrayList<>();
		for (com.devilsden.ruinas.povoado.Povoados.Trecho t : q.cidade().planta.ruas()) {
			for (com.devilsden.ruinas.estrada.PostesDeLuz.Poste p : com.devilsden.ruinas.estrada.PostesDeLuz.doTrecho(t, w.desgaste())) {
				if (p.x() >= e[0] - 4 && p.x() <= e[2] + 4 && p.z() >= e[1] - 4 && p.z() <= e[3] + 4) {
					l.add(p);
				}
			}
		}
		return l;
	}

	/** Alguma coluna da pegada do poste (as peças dele) é do núcleo ou de um monte? */
	static boolean encosta(Plano q, com.devilsden.ruinas.estrada.PostesDeLuz.Poste p) {
		for (com.devilsden.ruinas.estrada.PostesDeLuz.Peca pc : com.devilsden.ruinas.estrada.PostesDeLuz.pecas(p)) {
			Zona z = q.zona(p.x() + pc.dx(), p.z() + pc.dz());
			if (z == Zona.NUCLEO || z == Zona.MONTE) {
				return true;
			}
		}
		return false;
	}

	// ======================================================================================= a sinalização da cidade da queda
	@Test
	void aPlantaDaCidadeDaQuedaSaiInteira() {
		// a planta da cidade da queda continua lida pela sinalização (o desabamento dos prédios do degradê) sem erro, e a queda guardada
		Resumo r = RESUMOS.get(0);
		Rodovias w = MUNDOS.get(r.sal());
		PlantaDaMetropole pl = planta(w, r.m(), Regras.PADRAO.comTodas(true));
		assertNotNull(pl.queda());
		Sinalizacao s = Sinalizacao.daMetropole(pl, w.povoados(), w.greide(), w.desgaste(), w.rodoviasDaCidade(r.m()));
		assertFalse(s.objetos().isEmpty());
	}

	// ============================================================================== a caixa do roteiro pela semente do jogo (a parte e)
	/** A semente do mundo dos roteiros (o teste_m4a2h e o teste_m4a2h_todas, como os das quedas do ermo). */
	static final long SEMENTE_DO_ROTEIRO = 20261003L;
	/** A caixa do /dd metropole quedas 64000 m4a2h_quedas, na origem (o "dd ir 0 0" põe o jogador em (0, 0)). */
	static final int RAIO_DA_CAIXA_DO_ROTEIRO = 64000;
	/** As metrópoles da caixa do roteiro (as da conta do /dd metropole quedas: o centro dentro do quadrado). */
	static final int METROPOLES_DA_CAIXA_DO_ROTEIRO = 224;
	/**
	 * As metrópoles SORTEADAS na caixa do roteiro (o dado de cada cidade contra 1 em 20, sem a chave), pelo centro {x, z}, na ordem das
	 * células (a do /dd metropole quedas: cx, depois cz). A conta exata do sorteio da semente, 10/10/2026: outro número no jogo é a trava
	 * de coerência (o roteiro m4a2h-metropole diz quantas).
	 */
	static final int[][] SORTEADAS_DO_ROTEIRO = {{-48211, -56654}, {-47748, 7300}, {-38839, -63936}, {-41577, 4059}, {-26524, -41478},
			{-17096, 8354}, {-13457, 47627}, {16878, -46985}, {14530, 39205}, {47195, 39949}, {53153, -28498}};
	/** A e B do roteiro: a sorteada mais perto da origem e a segunda (B é também a mais perto de A). */
	static final int[] A_DO_ROTEIRO = {-17096, 8354};
	static final int[] B_DO_ROTEIRO = {-41577, 4059};

	/** As metrópoles da caixa de raio 'raio' em volta de (px, pz), na ordem das células: a mesma conta do IrNaQuedaDaMetropole.daCaixa (dev). */
	static List<Povoado> caixa(Povoados p, int px, int pz, int raio) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = Math.floorDiv(px - raio, Povoados.CELULA_METROPOLE); cx <= Math.floorDiv(px + raio, Povoados.CELULA_METROPOLE); cx++) {
			for (int cz = Math.floorDiv(pz - raio, Povoados.CELULA_METROPOLE); cz <= Math.floorDiv(pz + raio, Povoados.CELULA_METROPOLE); cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null && Math.abs(m.x() - px) <= raio && Math.abs(m.z() - pz) <= raio) {
					l.add(m);
				}
			}
		}
		return l;
	}

	static String centros(List<Povoado> l) {
		StringBuilder t = new StringBuilder();
		for (Povoado m : l) {
			t.append('(').append(m.x()).append(", ").append(m.z()).append(") ");
		}
		return t.toString().strip();
	}

	static String centros(int[][] l) {
		StringBuilder t = new StringBuilder();
		for (int[] c : l) {
			t.append('(').append(c[0]).append(", ").append(c[1]).append(") ");
		}
		return t.toString().strip();
	}

	/** A sorteada mais perto de (x, z), tirando 'fora' (no empate, a de semente menor: a mesma regra do dev). */
	static Povoado maisPerto(List<Povoado> l, double x, double z, Povoado fora) {
		return l.stream().filter(m -> m != fora).min(Comparator.comparingDouble((Povoado m) -> Math.hypot(m.x() - x, m.z() - z))
				.thenComparingLong(Povoado::semente)).orElse(null);
	}

	/**
	 * A CAIXA DO ROTEIRO PELA SEMENTE DO JOGO (M4A2h-e, 10/10/2026; o plano do M4A2h, 5.6, com a crítica, 15): o /dd metropole quedas 64000
	 * na origem do mundo da semente 20261003 (o teste_m4a2h do roteiro m4a2h-metropole), pelo sal que o jogo tira dessa semente (o
	 * QuedasDoMundoTest.salDoJogo, pelo SementeDoJogo; o mesmo do aCaixaDoRoteiroPelaSementeDoJogo das quedas do ermo, que acerta a caldeira
	 * do vulcão e as quedas que o jogo mediu) e os povoados dele (o SalDosPovoados). O SORTEIO (o dado de cada cidade) não depende do chão:
	 * a lista exata das sorteadas, e A e B do roteiro (a mais perto da origem e a segunda). Com a chave "todas" (o mundo da variedade), toda
	 * metrópole da caixa é sorteada; sem ela, o sorteio é o de 1 em 20 (o umaEmVinte). As achadas dependem do chão do jogo (as esquinas da
	 * planta vêm do chão cru): só impressas, na conta do relevo, com o jeito e a família de A e de B e as quedas previstas para o roteiro da
	 * variedade (a chave: a da grade do jato largo mais perto da origem, a da avenida do jato médio mais perto dela, a do mergulho do
	 * turbo-hélice e a mais perto da origem). A prova: a semente seguinte não dá a caixa (nem o vulcão do jogo).
	 */
	@Test
	void aCaixaDoRoteiroPelaSementeDoJogo() throws IOException {
		int r = RAIO_DA_CAIXA_DO_ROTEIRO;
		long sal = com.devilsden.ruinas.estrada.SementeDoJogo.salDosVulcoes(SEMENTE_DO_ROTEIRO);
		com.devilsden.terra.vulcao.Vulcoes.Centro vulcao = com.devilsden.terra.vulcao.Vulcoes.centro(sal, -967, 934);
		assertEquals("-967, 934", vulcao.x() + ", " + vulcao.z(), "o vulcão da semente " + SEMENTE_DO_ROTEIRO + " (a caldeira medida no jogo)");
		Povoados p = HashDeAntes.povoados(sal);
		List<Povoado> daCaixa = caixa(p, 0, 0, r);
		List<Povoado> sorteadas = new ArrayList<>();
		int comAChave = 0;
		for (Povoado m : daCaixa) {
			if (QuedaNaMetropole.tem(p, m, Regras.PADRAO)) {
				sorteadas.add(m);
			}
			comAChave += QuedaNaMetropole.tem(p, m, Regras.PADRAO.comTodas(true)) ? 1 : 0;
		}
		assertEquals(METROPOLES_DA_CAIXA_DO_ROTEIRO, daCaixa.size(), "as metrópoles da caixa do roteiro");
		assertEquals(centros(SORTEADAS_DO_ROTEIRO), centros(sorteadas), "as sorteadas da caixa do roteiro (o roteiro m4a2h-metropole diz "
				+ SORTEADAS_DO_ROTEIRO.length + ")");
		assertEquals(daCaixa.size(), comAChave, "com a chave, toda metrópole da caixa tem a queda");
		Povoado a = maisPerto(sorteadas, 0, 0, null);
		Povoado b = maisPerto(sorteadas, 0, 0, a);
		assertEquals(A_DO_ROTEIRO[0] + ", " + A_DO_ROTEIRO[1], a.x() + ", " + a.z(), "A, a sorteada mais perto da origem");
		assertEquals(B_DO_ROTEIRO[0] + ", " + B_DO_ROTEIRO[1], b.x() + ", " + b.z(), "B, a segunda mais perto da origem");
		assertEquals(b, maisPerto(sorteadas, a.x(), a.z(), a), "B não é a mais perto de A (o /dd metropole quedas diz a mais perto de A)");
		// as achadas na conta do relevo (o chão do jogo pode mudar o caminho, não a cidade): impressas, com A e B
		Rodovias w = new Rodovias(p, RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> PESOS, false);
		int achadas = 0;
		String[] ab = new String[2];
		for (Povoado m : sorteadas) {
			Plano q = plano(w, m, Regras.PADRAO);
			achadas += q.semLugar() ? 0 : 1;
			if (m == a || m == b) {
				ab[m == a ? 0 : 1] = String.format(Locale.ROOT, "%s, %s (a %.0f da origem, raio %d)", m == a ? "A" : "B", q, Math.hypot(m.x(), m.z()),
						m.raio());
			}
		}
		// o roteiro da variedade (a chave): as quedas mais perto, pela ordem dos centros, até achar as quatro previstas
		Rodovias t = new Rodovias(p, RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> PESOS, true);
		Plano p1 = variedade(t, daCaixa, 0, 0, Jeito.GRADE, "jato_largo");
		Plano p3 = variedade(t, daCaixa, 0, 0, Jeito.MERGULHO, "turboelice_regional");
		Plano p4 = variedade(t, daCaixa, 0, 0, null, null);
		Plano p2 = p1 == null ? null : variedade(t, daCaixa, p1.metropole().x(), p1.metropole().z(), Jeito.AVENIDA, "jato_medio");
		String v1 = String.valueOf(p1);
		String v2 = String.valueOf(p2);
		String v3 = String.valueOf(p3);
		String v4 = String.valueOf(p4);
		System.out.printf(Locale.ROOT, "[medida] a caixa do roteiro m4a2h-metropole (o /dd metropole quedas %d na origem do mundo da semente %d, o sal %d): %d "
				+ "metrópoles, %d sorteadas (%s); na conta do relevo, %d achadas; %s; %s. O roteiro da variedade (a chave, na conta do relevo): a grade do "
				+ "jato largo, %s; dali, a avenida do jato médio, %s; o mergulho do turbo-hélice, %s; a mais perto da origem, %s%n", r, SEMENTE_DO_ROTEIRO,
				sal, daCaixa.size(), sorteadas.size(), centros(sorteadas), achadas, ab[0], ab[1], v1, v2, v3, v4);
		assertEquals(sorteadas.size(), achadas, "na conta do relevo, alguma sorteada da caixa ficou sem lugar");
		// a prova: a semente seguinte não dá a caixa do jogo (nem o vulcão)
		long outroSal = com.devilsden.ruinas.estrada.SementeDoJogo.salDosVulcoes(SEMENTE_DO_ROTEIRO + 1);
		com.devilsden.terra.vulcao.Vulcoes.Centro outroVulcao = com.devilsden.terra.vulcao.Vulcoes.centro(outroSal, -967, 934);
		Povoados outro = HashDeAntes.povoados(outroSal);
		List<Povoado> outras = new ArrayList<>();
		for (Povoado m : caixa(outro, 0, 0, r)) {
			if (QuedaNaMetropole.tem(outro, m, Regras.PADRAO)) {
				outras.add(m);
			}
		}
		assertFalse(outroVulcao.x() == -967 && outroVulcao.z() == 934, "o vulcão da semente seguinte no lugar do jogo");
		assertFalse(centros(SORTEADAS_DO_ROTEIRO).equals(centros(outras)), "a semente seguinte deu as sorteadas da caixa do roteiro");
	}

	/**
	 * A queda do mundo da chave mais perto de (x, z) (pelo centro da cidade, a ordem do /dd metropole queda ir) com o jeito e a família
	 * pedidos (null: qualquer), na conta do relevo, ou null; só as plantas que a busca precisa.
	 */
	static Plano variedade(Rodovias t, List<Povoado> daCaixa, double x, double z, Jeito jeito, String familia) {
		List<Povoado> ordem = new ArrayList<>(daCaixa);
		ordem.sort(Comparator.comparingDouble((Povoado m) -> Math.hypot(m.x() - x, m.z() - z)).thenComparingLong(Povoado::semente));
		for (Povoado m : ordem) {
			Plano q = plano(t, m, Regras.PADRAO.comTodas(true));
			if (!q.semLugar() && (jeito == null || q.jeito() == jeito) && (familia == null || q.familia().equals(familia))) {
				return q;
			}
		}
		return null;
	}
}
