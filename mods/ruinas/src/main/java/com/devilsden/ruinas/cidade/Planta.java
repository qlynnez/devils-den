package com.devilsden.ruinas.cidade;

import java.util.List;

/**
 * O que uma planta (de vila ou de ruína) entrega para a Construcao: os prédios e as explosões. Cada
 * prédio só sente as explosões da própria planta: assim a coluna de um chunk concorda com a do
 * vizinho, que olha a mesma planta.
 */
public interface Planta {
	List<Predio> predios();

	List<Explosao> explosoes();
}
