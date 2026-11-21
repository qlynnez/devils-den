package com.devilsden.carros;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Supplier;

/**
 * A ORDEM DAS PASSADAS DO VEÍCULO COM O IRIS (a G0b da Alpha jogável, 20/11/2026; o achado G0.16 da G0). Conta pura: o teste a roda sem o
 * jogo; quem a usa é o CarroRenderer, no cliente.
 * <p>
 * O CarroRenderer desenha cada veículo em 2 a 4 passadas com a MESMA geometria (a pintura, a pintura 2, os detalhes e a ferrugem, o destroço
 * ou o queimado), cada uma com a sua textura: a camada de cima ganha da de baixo só por vir DEPOIS, na mesma profundidade. O Iris 1.7.6, com
 * ou sem shader, troca a fila de desenho do jogo pela dele no começo de todo quadro (o FullyBufferedMultiBufferSource do batchedentityrendering:
 * o MixinRenderBuffers devolve a fila dele no bufferSource() e o MixinLevelRenderer a abre na cabeça do renderLevel, sem condição nenhuma).
 * Ela guarda os desenhos do quadro e os desenha no fim, um tipo de desenho de cada vez, na ordem de um grafo por tipo de transparência (o
 * GraphTranslucencyRenderOrderManager): DENTRO DE UM GRUPO, o tipo pedido depois de outro ganha a aresta "depois dele"; fora de um grupo, o
 * tipo entra no grafo sem aresta nenhuma. A ordem final é a ordenação topológica do Digraphs.toposort(grafo, false): a busca em profundidade
 * nos vértices na ordem em que entraram, e a lista dos terminados INVERTIDA. Sem arestas, os tipos saem na ordem INVERSA da 1ª vez que foram
 * pedidos no quadro. O Iris abre um grupo para cada entidade (em volta do renderEntity do LevelRenderer), nunca para os block entities: a
 * pintura, o 1º tipo do veículo, era desenhada por último e cobria a ferrugem, os faróis, as linhas e a pintura 2 (no cutout, a mesma
 * profundidade passa no LEQUAL e o último ganha). Lido no jar do cache pelo javap; a inversão, rodada com as classes do próprio jar (o
 * Digraphs e o MapDigraph do de.odysseus que o Iris traz).
 * <p>
 * O CONSERTO: abrir o grupo do Iris em volta das passadas de cada veículo, como ele faz com as entidades (o maybeStartGroup e o endGroup da
 * interface Groupable, que a fila dele e o BufferSourceWrapper do shader implementam). Pela REFLEXÃO: nenhuma dependência nova no build, e,
 * sem o Iris (ou com uma fila que não é a dele), nada muda.
 */
public final class OrdemDasPassadas {
	/** A interface dos grupos da fila do Iris 1.7.6 (lida no jar do cache: o startGroup, o maybeStartGroup e o endGroup). */
	public static final String GRUPO_DO_IRIS = "net.irisshaders.batchedentityrendering.impl.Groupable";

	private final Class<?> grupo;
	private final MethodHandle abre;
	private final MethodHandle fecha;
	private volatile boolean quebrada;

	/**
	 * @param interfaceDoGrupo o nome da interface dos grupos (o GRUPO_DO_IRIS); nula: desligada (a chave -Ddevilsden.semOrdemNoIris)
	 * @param carregador       o carregador de classes do mod (o mesmo do Iris no jogo)
	 */
	public OrdemDasPassadas(String interfaceDoGrupo, ClassLoader carregador) {
		Class<?> g = null;
		MethodHandle a = null;
		MethodHandle f = null;
		if (interfaceDoGrupo != null) {
			try {
				g = Class.forName(interfaceDoGrupo, false, carregador);
				MethodHandles.Lookup busca = MethodHandles.publicLookup();
				a = busca.findVirtual(g, "maybeStartGroup", MethodType.methodType(boolean.class)).asType(MethodType.methodType(boolean.class, Object.class));
				f = busca.findVirtual(g, "endGroup", MethodType.methodType(void.class)).asType(MethodType.methodType(void.class, Object.class));
			} catch (ReflectiveOperationException | LinkageError e) {
				// sem o Iris (ou outro Iris, sem a interface): nada a agrupar
				g = null;
				a = null;
				f = null;
			}
		}
		this.grupo = g;
		this.abre = a;
		this.fecha = f;
	}

	/** Há o que agrupar (o Iris está no jogo e a chave não desligou)? */
	public boolean ativa() {
		return this.grupo != null && !this.quebrada;
	}

	/** A fila agrupa (é a do Iris, ou o BufferSourceWrapper dele)? */
	public boolean agrupa(Object fila) {
		return this.ativa() && this.grupo.isInstance(fila);
	}

	/**
	 * Abre o grupo antes das passadas: na fila que o desenhista recebeu e, se ela não abre (a da rachadura do bloco quebrando é uma função do
	 * jogo em volta da fila principal, e o BufferSourceWrapper em volta dela devolve falso), na fila principal do jogo, que é a que recebe os
	 * pedidos. Devolve a fila cujo grupo ESTE pedido abriu (quem abriu fecha), ou nula: sem o Iris, ou um grupo já aberto (o de uma entidade).
	 */
	public Object abrir(Object fila, Supplier<?> principal) {
		if (!this.ativa()) {
			return null;
		}
		if (this.abrirEm(fila)) {
			return fila;
		}
		Object outra = principal == null ? null : principal.get();
		if (outra != null && outra != fila && this.abrirEm(outra)) {
			return outra;
		}
		return null;
	}

	/** Fecha o grupo que o abrir abriu (a fila que ele devolveu; nula: nada a fechar). */
	public void fechar(Object aberta) {
		if (aberta == null || this.fecha == null) {
			return;
		}
		try {
			this.fecha.invokeExact(aberta);
		} catch (Throwable e) {
			this.quebrar(e);
		}
	}

	private boolean abrirEm(Object fila) {
		if (fila == null || !this.grupo.isInstance(fila)) {
			return false;
		}
		try {
			return (boolean) this.abre.invokeExact(fila);
		} catch (Throwable e) {
			this.quebrar(e);
			return false;
		}
	}

	/** Um erro do Iris no grupo: desliga daqui em diante (o desenho volta ao de antes, sem o grupo) e avisa uma vez. */
	private void quebrar(Throwable e) {
		if (!this.quebrada) {
			this.quebrada = true;
			DevilsDenCarros.LOGGER.warn("[{}] a ordem das passadas no Iris desligada: o grupo falhou ({})", DevilsDenCarros.MOD_ID, e.toString());
		}
	}
}
