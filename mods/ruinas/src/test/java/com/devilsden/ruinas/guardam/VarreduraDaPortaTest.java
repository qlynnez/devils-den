package com.devilsden.ruinas.guardam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.guardam.PortaDoConteiner.Peca;
import com.devilsden.ruinas.guardam.PortaDoConteiner.Porta;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * A VARREDURA DA PORTA DO CONTÊINER (a 4ª onda da revisão independente da Alpha, 21/11/2026): a medida, impressa nas linhas [medida], que
 * escolheu a VANTAGEM do PortaDoConteiner (a maioria simples, a vantagem de 2 e a de 3, nos mesmos pátios). No build roda só a parte das
 * asserções, com a regra do jogo até 20% de estrago; a varredura grande, a tabela do doc 22, fica atrás da chave DEVILSDEN_VARREDURA (o
 * :ruinas:test já é o mais longo do trem).
 * <p>
 * Cada rodada monta, com a semente fixa, pátios da MESMA cor (o pior caso: na geração a cor muda por nível) de 2 ou 3 fileiras encostadas,
 * cada fileira uma pilha de 1 a 4 contêineres, todos de 6 ou todos de 12, as portas fechadas e viradas para o norte. Um contêiner é o alvo e
 * fica intacto; todo outro bloco de contêiner é quebrado com a chance do estrago, e (numa rodada) blocos do corpo da mesma classe são postos
 * em volta com a chance dada, SEM a marca (no jogo o bloco posto nasce marcado e nem entra: aqui, o pior caso). Conta, nos cliques nos 4
 * blocos do alvo, a porta dele achada, o "já revirado" e outro quadrado; e, em todos os blocos de porta que sobram, os quadrados inteiros
 * achados que não são a porta de nenhum contêiner gerado (os atravessados).
 */
class VarreduraDaPortaTest {
	private static final Direction NORTE = Direction.NORTH;

	/** Um contêiner do pátio: a porta de canto (x0, y0, 1) e o corpo até z = comprimento. */
	private record Cont(int x0, int y0, int comprimento) {
		boolean tem(BlockPos p) {
			return p.getX() >= this.x0 && p.getX() <= this.x0 + 1 && p.getY() >= this.y0 && p.getY() <= this.y0 + 1 && p.getZ() >= 1
					&& p.getZ() <= this.comprimento;
		}
	}

	/** A conta de uma regra numa rodada. */
	private static final class Conta {
		long cliquesNoAlvo;
		long achado;
		long ja;
		long outro;
		long cliques;
		long atravessadas;
		long comPortaInteira;

		String texto() {
			return String.format(Locale.ROOT, "o alvo intacto achado em %.2f%% dos %d cliques, \"já revirado\" em %.2f%%, outro quadrado %d; %d atravessadas"
					+ " em %d cliques, %d delas com meia porta inteira", 100.0 * this.achado / this.cliquesNoAlvo, this.cliquesNoAlvo,
					100.0 * this.ja / this.cliquesNoAlvo, this.outro, this.atravessadas, this.cliques, this.comPortaInteira);
		}
	}

	/** As regras da varredura grande, lado a lado: a maioria simples (a vantagem de 1), a vantagem de 2 e a VANTAGEM do PortaDoConteiner. */
	private static final int[] AS_TRES = {1, 2, PortaDoConteiner.VANTAGEM};

	/** Os pátios de cada rodada. */
	private static final int PATIOS = 4000;

	/**
	 * Uma rodada: 'n' pátios de 'fileiras' fileiras, o estrago 'quebra' e os postos 'poe', a semente da rodada; devolve a conta de cada uma
	 * das 'vantagens' (os pátios saem da semente, iguais para todas).
	 */
	private static Conta[] rodada(int fileiras, double quebra, double poe, int n, int[] vantagens) {
		long semente = 20261121L + fileiras * 1000L + Math.round(quebra * 100) + Math.round(poe * 10000);
		Conta[] contas = new Conta[vantagens.length];
		for (int v = 0; v < contas.length; v++) {
			contas[v] = new Conta();
		}
		SplittableRandom r = new SplittableRandom(semente);
		for (int i = 0; i < n; i++) {
			Map<BlockPos, Peca> m = new HashMap<>();
			List<Cont> conts = new ArrayList<>();
			int comprimento = r.nextBoolean() ? 6 : 12;
			for (int f = 0; f < fileiras; f++) {
				int alto = 1 + r.nextInt(4);
				for (int k = 0; k < alto; k++) {
					conts.add(new Cont(1 + 2 * f, 1 + 2 * k, comprimento));
				}
			}
			for (Cont c : conts) {
				for (int x = c.x0; x <= c.x0 + 1; x++) {
					for (int y = c.y0; y <= c.y0 + 1; y++) {
						for (int z = 1; z <= c.comprimento; z++) {
							m.put(new BlockPos(x, y, z), new Peca(z == 1 ? "porta" : "lado", NORTE, "azul"));
						}
					}
				}
			}
			Cont alvo = conts.get(r.nextInt(conts.size()));
			for (BlockPos b : new ArrayList<>(m.keySet())) {
				if (!alvo.tem(b) && r.nextDouble() < quebra) {
					m.remove(b);
				}
			}
			if (poe > 0) {
				for (int x = 0; x <= 2 * fileiras + 1; x++) {
					for (int y = 1; y <= 9; y++) {
						for (int z = 2; z <= comprimento; z++) {
							BlockPos b = new BlockPos(x, y, z);
							if (!m.containsKey(b) && !alvo.tem(b) && r.nextDouble() < poe) {
								m.put(b, new Peca("lado", NORTE, "azul"));
							}
						}
					}
				}
			}
			PortaDoConteiner.Leitor leitor = m::get;
			BlockPos canto = new BlockPos(alvo.x0, alvo.y0, 1);
			for (int v = 0; v < vantagens.length; v++) {
				Conta c = contas[v];
				for (BlockPos b : PortaDoConteiner.posicoes(canto, NORTE)) {
					c.cliquesNoAlvo++;
					Porta porta = PortaDoConteiner.achar(leitor, b, NORTE, vantagens[v]);
					if (!porta.inteira()) {
						c.ja++;
					} else if (porta.canto().equals(canto)) {
						c.achado++;
					} else {
						c.outro++;
					}
				}
				for (Map.Entry<BlockPos, Peca> e : m.entrySet()) {
					if (e.getKey().getZ() != 1 || !"porta".equals(e.getValue().parte())) {
						continue;
					}
					c.cliques++;
					Porta porta = PortaDoConteiner.achar(leitor, e.getKey(), NORTE, vantagens[v]);
					if (porta.inteira() && conts.stream().noneMatch(k -> porta.canto().equals(new BlockPos(k.x0, k.y0, 1)))) {
						c.atravessadas++;
						// leva meia porta de um contêiner cuja porta estava inteira (os 4 blocos fechados)? Essa porta perderia o sorteio
						List<BlockPos> quadrado = PortaDoConteiner.posicoes(porta.canto(), NORTE);
						if (conts.stream().anyMatch(k -> inteira(m, k) && quadrado.stream().anyMatch(k::tem))) {
							c.comPortaInteira++;
						}
					}
				}
			}
		}
		return contas;
	}

	/** A porta do contêiner 'k' está com os 4 blocos fechados no mundo 'm'? */
	private static boolean inteira(Map<BlockPos, Peca> m, Cont k) {
		for (BlockPos p : PortaDoConteiner.posicoes(new BlockPos(k.x0, k.y0, 1), NORTE)) {
			Peca q = m.get(p);
			if (q == null || !"porta".equals(q.parte())) {
				return false;
			}
		}
		return true;
	}

	/** O nome da rodada nas linhas [medida]. */
	private static String nome(int fileiras, double quebra, double poe) {
		return String.format(Locale.ROOT, "%d fileiras, %d%% quebrados, %d%% postos, %d pátios", fileiras, Math.round(quebra * 100), Math.round(poe * 100),
				PATIOS);
	}

	/** A linha [medida] de uma regra numa rodada. */
	private static void imprime(String nome, int vantagem, Conta c) {
		System.out.println("[medida] a porta do contêiner, " + nome + ": a " + (vantagem == 1 ? "maioria simples" : "vantagem de " + vantagem)
				+ (vantagem == PortaDoConteiner.VANTAGEM ? " (a do jogo)" : "") + ": " + c.texto());
	}

	/**
	 * NO BUILD (cerca de 5 s): com a VANTAGEM do jogo, 2 e 3 fileiras, 5, 15 e 20% de estrago. A porta intacta é achada em ao menos 99,5% dos
	 * cliques, nunca outro quadrado no lugar dela, e nenhum quadrado atravessado leva meia porta inteira. Atravessado sem meia porta inteira
	 * ainda sai (com 15% em 2 fileiras, 1 quadrado de duas portas já quebradas: o caso do limite dos dois lados), e o teste não o proíbe. As
	 * sementes são fixas: as taxas são determinísticas, e são elas que se afirmam (nenhuma asserção de tempo).
	 */
	@Test
	void nenhumAtravessadoLevaMeiaPortaInteiraAte20PorCento() {
		int[] jogo = {PortaDoConteiner.VANTAGEM};
		for (int fileiras = 2; fileiras <= 3; fileiras++) {
			for (double quebra : new double[] {0.05, 0.15, 0.20}) {
				Conta c = rodada(fileiras, quebra, 0, PATIOS, jogo)[0];
				String nome = nome(fileiras, quebra, 0);
				imprime(nome, PortaDoConteiner.VANTAGEM, c);
				assertTrue(c.achado >= 0.995 * c.cliquesNoAlvo, nome + ": a porta intacta achada em menos de 99,5% dos cliques");
				assertEquals(0, c.outro, nome + ": a porta intacta achou outro quadrado");
				assertEquals(0, c.comPortaInteira, nome + ": um quadrado atravessado levou meia porta inteira");
			}
		}
	}

	/**
	 * FORA DO BUILD (cerca de 18 s; só impressa): a varredura grande, a tabela do doc 22, as 3 regras lado a lado (a maioria simples, a
	 * vantagem de 2 e a do jogo) em 2 e 3 fileiras, com 5, 15, 20 e 30% de estrago, e 30% com 10% de blocos postos em volta. Roda com
	 * DEVILSDEN_VARREDURA=1 no ambiente: set DEVILSDEN_VARREDURA=1, e depois gradlew.bat :ruinas:test --tests *VarreduraDaPortaTest --rerun
	 * (o --rerun para o Gradle não pular o teste como já feito: a variável de ambiente não é entrada da tarefa). O -Ddevilsden.varredura=true
	 * só vale numa execução direta pelo java, como a da reflexão: o gradlew não repassa o -D ao executor dos testes.
	 */
	@Test
	void aVarreduraGrandeDasTresRegras() {
		assumeTrue(Boolean.getBoolean("devilsden.varredura") || "1".equals(System.getenv("DEVILSDEN_VARREDURA")),
				"a varredura grande é só com DEVILSDEN_VARREDURA=1");
		double[][] rodadas = {{2, 0.05, 0}, {2, 0.15, 0}, {2, 0.20, 0}, {2, 0.30, 0}, {3, 0.05, 0}, {3, 0.15, 0}, {3, 0.20, 0}, {3, 0.30, 0},
				{3, 0.30, 0.10}};
		for (double[] d : rodadas) {
			Conta[] c = rodada((int) d[0], d[1], d[2], PATIOS, AS_TRES);
			for (int v = 0; v < AS_TRES.length; v++) {
				imprime(nome((int) d[0], d[1], d[2]), AS_TRES[v], c[v]);
			}
		}
	}
}
