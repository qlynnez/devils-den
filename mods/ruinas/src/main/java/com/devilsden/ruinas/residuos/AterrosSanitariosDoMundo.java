package com.devilsden.ruinas.residuos;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.server.level.ServerLevel;

/**
 * OS ATERROS SANITÁRIOS DE UM MUNDO (a atualização de variação, a frente 1L; o esboço do commit de reserva, 16/10/2026: compila e não faz
 * nada): o sítio de cada aterro (AterrosSanitarios) e a planta, feitos uma vez e guardados, e o que o resto pergunta por retângulo (o
 * contrato do plano da variação, §8.2): a 1E (o ocupa: as torres e as subestações desviam), a 1V (os lugaresDoCaminhao), a decoração (as
 * frentesDeTrabalho), o terreno reservado (o reservado, inscrito no DevilsDenRuinas) e o dev (IrNoAterroSanitario). O nível 5 da ordem de
 * leitura: lê todos os sítios de antes, e nenhum de antes o lê. O cache é próprio (o Rodovias não muda). ⚠ O BasesDoMundo e o
 * PresidiosDoMundo ficam guardados DENTRO do Rodovias (Rodovias.bases, Rodovias.presidios); um mapa fraco por Rodovias, o jeito do
 * IndustriasDoMundo, prende o Rodovias na memória se o valor guardado o capturar (o aviso do BasesDoMundo). A dona pode acrescentar à API;
 * trocar, só com o integrador.
 * <p>
 * Por enquanto, nenhum aterro: tudo vazio.
 */
public final class AterrosSanitariosDoMundo {
	/** Nenhum aterro (o esboço: o que todo mundo recebe até a 1L). */
	private static final AterrosSanitariosDoMundo NENHUM = new AterrosSanitariosDoMundo();

	/** A cena do caminhão de lixo no aterro (o NoAterroSanitario do mod Carros). */
	public enum Cena {
		RAMPA, PLATAFORMA, TOMBADO
	}

	/** O lugar de um caminhão de lixo no aterro: o meio (x, z), o chão y, o rumo e a cena. */
	public record LugarDoCaminhao(double x, double z, int y, float rumo, Cena cena) {
	}

	private AterrosSanitariosDoMundo() {
	}

	/** Os aterros do mundo do Rodovias. Por enquanto, nenhum. */
	public static AterrosSanitariosDoMundo de(Rodovias rodovias) {
		return NENHUM;
	}

	/** Os aterros do mundo do jogo (os do Rodovias dele). */
	public static AterrosSanitariosDoMundo de(ServerLevel level) {
		return de(Rodovias.de(level));
	}

	/** O retângulo encosta num aterro, no acesso dele ou na folga em volta? */
	public boolean ocupa(int x0, int z0, int x1, int z1) {
		return false;
	}

	/** O retângulo encosta no terreno de algum aterro (o terreno reservado: a cratera e o espinho da Terra não nascem ali)? */
	public boolean reservado(int x0, int z0, int x1, int z1) {
		return false;
	}

	/** Os lugares dos caminhões de lixo no aterro cujo meio cai no retângulo. */
	public List<LugarDoCaminhao> lugaresDoCaminhao(int x0, int z0, int x1, int z1) {
		return List.of();
	}

	/** As frentes de trabalho (o lixo à mostra) que encostam no retângulo, cada uma {x0, z0, x1, z1, y}. */
	public List<int[]> frentesDeTrabalho(int x0, int z0, int x1, int z1) {
		return List.of();
	}
}
