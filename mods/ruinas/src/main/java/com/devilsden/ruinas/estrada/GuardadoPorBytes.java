package com.devilsden.ruinas.estrada;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.util.concurrent.ExecutionError;
import com.google.common.util.concurrent.UncheckedExecutionException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
 * O peso de cada valor é uma conta barata do que ele guarda (a função dada), calibrada pelo peso MEDIDO (o heap depois de um GC completo,
 * com o guardado cheio e vazio: o {@code PesoDosGuardadosTest} das Ruínas, o da decoração e o do Carros). O orçamento de cada guardado fica
 * escrito onde ele nasce, e a soma, no doc 05 ("A memória dos testes e os guardados por bytes").
 * <p>
 * O que NÃO muda: a conta é pura (a mesma semente dá o mesmo valor), então o que sai do guardado e volta a ser pedido sai igual; só a CPU e a
 * memória mudam. A conta roda fora de qualquer trava do guardado, uma vez por chave de cada vez (o {@link Cache#get} do Guava do jogo: a
 * segunda thread que pede a mesma chave espera a primeira); a conta pode pedir OUTRA chave do mesmo guardado (o {@code computeIfAbsent} do
 * {@code ConcurrentHashMap} não podia), nunca a mesma. A exceção da conta sai como saía (sem o embrulho do Guava).
 * <p>
 * Um segmento só ({@code concurrencyLevel(1)}): o LRU é o do guardado inteiro e um valor cabe até o orçamento inteiro (com 4 segmentos, o
 * valor maior que 1/4 do orçamento sairia logo ao entrar).
 */
public final class GuardadoPorBytes<K, V> {
	private static final Logger LOGGER = LoggerFactory.getLogger("devilsden_ruinas");
	private final String nome;
	/** Quantos valores o LRU soltou por causa do orçamento (o esquecer não conta); o 1º sai no log, uma vez por guardado. */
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
				.weigher((K k, V v) -> (int) Math.max(1, Math.min(Integer.MAX_VALUE, peso.applyAsLong(v)))).removalListener(saiu -> {
					if (saiu.wasEvicted() && this.saidas.getAndIncrement() == 0) {
						LOGGER.info("[ruinas] o guardado {} chegou ao orçamento ({} MB): o LRU começou a soltar os mais velhos", nome, orcamento >> 20);
					}
				}).build();
	}

	/** O valor guardado, ou null. */
	public V get(K chave) {
		return this.guardados.getIfPresent(chave);
	}

	/** O valor guardado, ou a conta feita agora e guardada (uma vez por chave de cada vez). A conta nunca devolve null. */
	public V guardar(K chave, Supplier<? extends V> conta) {
		try {
			return this.guardados.get(chave, conta::get);
		} catch (UncheckedExecutionException | ExecutionException e) {
			if (e.getCause() instanceof RuntimeException r) {
				throw r;
			}
			throw new IllegalStateException(e.getCause());
		} catch (ExecutionError e) {
			throw (Error) e.getCause();
		}
	}

	/** Guarda o valor feito fora, se a chave ainda não tem um; devolve o que ficou guardado (o de antes, se havia). */
	public V guardarSeNaoTem(K chave, V valor) {
		V antes = this.guardados.asMap().putIfAbsent(chave, valor);
		return antes != null ? antes : valor;
	}

	/** Esquece tudo (o mundo novo; os testes). */
	public void esquecer() {
		this.guardados.invalidateAll();
	}

	/** Quantos valores estão guardados agora. */
	public long tamanho() {
		this.guardados.cleanUp();
		return this.guardados.size();
	}

	/** O peso estimado de tudo o que está guardado agora, em bytes (a soma da função de peso; as medidas). */
	public long bytes() {
		this.guardados.cleanUp();
		long soma = 0;
		for (V v : this.guardados.asMap().values()) {
			soma += Math.max(1, this.peso.applyAsLong(v));
		}
		return soma;
	}

	/** Quantos valores o LRU já soltou por causa do orçamento. */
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
