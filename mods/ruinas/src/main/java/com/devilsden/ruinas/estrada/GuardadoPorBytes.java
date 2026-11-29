package com.devilsden.ruinas.estrada;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.util.concurrent.ExecutionError;
import com.google.common.util.concurrent.UncheckedExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

/**
 * Um GUARDADO POR BYTES (a frente B1 da rota nova, 28/11/2026): as contas guardadas pela semente (os volumes, as sinalizações, as plantas, o
 * mobiliado, os carros de cada rua) num LRU com o teto em BYTES, seguro entre threads. Antes, cada guardado contava itens e se esvaziava
 * inteiro ao passar do teto (o volume de uma torre de 55 andares pesa ~1,9 MB, o de uma casa ~15 KB: por contagem, o teto não diz nada da
 * memória), e o mapa das plantas não tinha teto.
 * <p>
 * O PESO de cada valor é uma conta barata do que ele guarda (a função dada), contada uma vez, ao guardar. A dos volumes, das sinalizações das
 * cidades e das plantas das metrópoles e das vilas é calibrada pelo peso MEDIDO (o heap depois de um GC completo, com o guardado cheio e
 * vazio: o {@code PesoDosGuardadosTest} das Ruínas); a do mobiliado e a dos baús, pelo {@code PesoDoMobiliadoTest} da decoração; a da
 * {@code Frota}, pelo {@code PesoDaFrotaTest} do Carros. O orçamento de cada guardado fica escrito onde ele nasce, e a soma, no doc 05 ("A
 * memória dos testes e os guardados por bytes") e no {@code OrcamentoDosGuardadosTest} da decoração.
 * <p>
 * O que NÃO muda: a conta é pura (a mesma semente dá o mesmo valor), então o que sai do guardado e volta a ser pedido sai igual em valor (o
 * {@code GuardadoPorBytesTest}); só a CPU e a memória mudam. Um valor refeito é OUTRO objeto: quem compara pela identidade um pedaço do valor
 * velho com o do novo erra (as ruas das plantas: o Frota.cidade e o NaCalcada.bairro comparam pela semente desde a revisão da B1).
 * <p>
 * O CONTRATO DAS THREADS (a revisão da B1):
 * <ul>
 *   <li>no {@link #guardar}, a conta roda uma vez por chave de cada vez (o {@link Cache#get} do Guava do jogo: a conta segura só o monitor
 *   da própria entrada, fora da trava do segmento; a segunda thread que pede a mesma chave espera a primeira, sem prazo);</li>
 *   <li>a conta NUNCA pede o mesmo guardado, nem outra chave dele: com o guardado cheio, o Guava copia a entrada em conta ao crescer ou ao
 *   soltar, e a thread passa a esperar a própria conta para sempre; e duas contas que se pedem em duas threads travam as duas. O guarda por
 *   thread ({@link #EM_CONTA}) reprova na hora, com IllegalStateException, a conta que pede o mesmo guardado (direto ou por um ciclo entre
 *   guardados na mesma thread): o erro aparece no 1º teste, nunca como um mundo que para de gerar;</li>
 *   <li>a conta PODE pedir outro guardado, se o grafo dos guardados não tiver ciclo. Hoje: os carros de cada trecho pedem a cidade de cada
 *   rua, as sinalizações e os bloqueios; a cidade de cada rua pede as plantas; as sinalizações pedem as plantas; as plantas e os volumes só
 *   fazem contas puras. Um ciclo entre guardados em duas threads não se acha por thread: ele se acha no teste de uma thread só, que passa
 *   pelo ciclo inteiro;</li>
 *   <li>no {@link #guardarSeNaoTem} (os bloqueios, o mobiliado, os baús, a indústria), a conta é feita fora, por quem pediu, e pode rodar em
 *   duas threads ao mesmo tempo: só CPU, porque a conta é pura, e todas recebem o valor que ficou guardado;</li>
 *   <li>a exceção da conta sai como saía (sem o embrulho do Guava), e a conta que devolve null reprova.</li>
 * </ul>
 * Um segmento só ({@code concurrencyLevel(1)}): o LRU é o do guardado inteiro e um valor cabe até o orçamento inteiro (com 4 segmentos, o
 * valor maior que 1/4 do orçamento sairia logo ao entrar).
 */
public final class GuardadoPorBytes<K, V> {
	private static final Logger LOGGER = LoggerFactory.getLogger("devilsden_ruinas");
	/** Os guardados com uma conta em curso nesta thread, do de fora para o de dentro (o guarda do contrato das threads). */
	private static final ThreadLocal<ArrayDeque<GuardadoPorBytes<?, ?>>> EM_CONTA = ThreadLocal.withInitial(ArrayDeque::new);
	private final String nome;
	/**
	 * Quantos valores o LRU soltou por causa do orçamento desde o último esquecer (o esquecer não conta). Sai no log a 1ª, a 2ª, a 4ª, a 8ª...
	 * saída (as potências de 2), com a conta: um guardado que solta sem parar aparece no log, e cada mundo novo mostra a sua 1ª.
	 */
	private final AtomicLong saidas = new AtomicLong();
	private final long orcamento;
	private final ToLongFunction<? super V> peso;
	private final Cache<K, V> guardados;

	/**
	 * @param nome      o nome do guardado (no doc 05 e nas medidas)
	 * @param orcamento o teto em bytes (o peso somado dos valores guardados)
	 * @param peso      o peso estimado de um valor, em bytes (barato: lê os tamanhos do que o valor guarda)
	 */
	public GuardadoPorBytes(String nome, long orcamento, ToLongFunction<? super V> peso) {
		this.nome = nome;
		this.orcamento = orcamento;
		this.peso = peso;
		this.guardados = CacheBuilder.newBuilder().concurrencyLevel(1).maximumWeight(orcamento)
				.weigher((K k, V v) -> pesoDe(peso, v)).removalListener(saiu -> {
					if (saiu.wasEvicted()) {
						long n = this.saidas.incrementAndGet();
						if (Long.bitCount(n) == 1) {
							LOGGER.info("[ruinas] o guardado {} chegou ao orçamento ({} MB): {} valor(es) soltos pelo LRU desde o último esquecer", nome,
									orcamento >> 20, n);
						}
					}
				}).build();
	}

	/** O peso que o Guava pesa: o mesmo do {@link #bytes()}, entre 1 e o maior int. */
	private static <V> int pesoDe(ToLongFunction<? super V> peso, V v) {
		return (int) Math.max(1, Math.min(Integer.MAX_VALUE, peso.applyAsLong(v)));
	}

	/** O valor guardado, ou null. Nunca conta: pode ser pedido de dentro de qualquer conta. */
	public V get(K chave) {
		return this.guardados.getIfPresent(chave);
	}

	/**
	 * O valor guardado, ou a conta feita agora e guardada (uma vez por chave de cada vez). A conta nunca devolve null e nunca pede este mesmo
	 * guardado (o contrato das threads, acima): pedir reprova com IllegalStateException, antes de tocar no Guava.
	 */
	public V guardar(K chave, Supplier<? extends V> conta) {
		ArrayDeque<GuardadoPorBytes<?, ?>> pilha = EM_CONTA.get();
		if (!pilha.isEmpty() && pilha.contains(this)) {
			throw new IllegalStateException("o guardado " + this.nome + ": uma conta dele pediu este mesmo guardado (a chave " + chave
					+ "), direto ou por um ciclo entre guardados: isso trava as threads da geração (o contrato no javadoc do GuardadoPorBytes)");
		}
		try {
			return this.guardados.get(chave, () -> {
				pilha.push(this);
				try {
					return Objects.requireNonNull(conta.get(), () -> "a conta do guardado " + this.nome + " devolveu null (a chave " + chave + ")");
				} finally {
					pilha.pop();
				}
			});
		} catch (UncheckedExecutionException | ExecutionException e) {
			if (e.getCause() instanceof RuntimeException r) {
				throw r;
			}
			throw new IllegalStateException(e.getCause());
		} catch (ExecutionError e) {
			throw (Error) e.getCause();
		}
	}

	/**
	 * Guarda o valor feito fora, se a chave ainda não tem um; devolve o que ficou guardado (o de antes, se havia). Duas threads podem fazer a
	 * mesma conta ao mesmo tempo (o get e depois este): só CPU, e as duas recebem o mesmo objeto.
	 */
	public V guardarSeNaoTem(K chave, V valor) {
		V antes = this.guardados.asMap().putIfAbsent(chave, valor);
		return antes != null ? antes : valor;
	}

	/** Esquece tudo (o mundo novo; os testes) e recomeça a conta das saídas. */
	public void esquecer() {
		this.guardados.invalidateAll();
		this.saidas.set(0);
	}

	/** Quantos valores estão guardados agora. */
	public long tamanho() {
		this.guardados.cleanUp();
		return this.guardados.size();
	}

	/** O peso de tudo o que está guardado agora, em bytes: a soma do mesmo peso que o Guava pesa para soltar. */
	public long bytes() {
		this.guardados.cleanUp();
		long soma = 0;
		for (V v : this.guardados.asMap().values()) {
			soma += pesoDe(this.peso, v);
		}
		return soma;
	}

	/** O peso estimado de um valor (o que o Guava pesa ao guardar), em bytes. */
	public long pesoDe(V valor) {
		return pesoDe(this.peso, valor);
	}

	/** Quantos valores o LRU já soltou por causa do orçamento, desde o último esquecer. */
	public long saidas() {
		return this.saidas.get();
	}

	public long orcamento() {
		return this.orcamento;
	}

	public String nome() {
		return this.nome;
	}
}
