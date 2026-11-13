package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS GUARDADOS (a 3ª leva da decoração, 16/10/2026; o overhaul do loot, o pedido do dono de 06/10/2026: "os baús comuns do Minecraft
 * deixarão de existir", no lugar deles "armários, estantes, gabinetes, mesas, bolsas" — [[loot-overhaul-futuro]]), sem o jogo: cada baú e
 * cada barril que o desenho das Ruínas pôs no prédio (Arquiteto.guardar: as peças BAU, BARRIL e BARRIL_DEITADO do Volume) vira o MÓVEL
 * GUARDADO do cômodo onde está (o arquivo no escritório, o guarda-roupa no quarto, a geladeira na cozinha, o armário de remédios na
 * farmácia, o armário de armas na delegacia, a bancada no galpão...), virado para onde o baú olhava (de costas para a parede).
 * O LOOT é o MESMO: o Mobiliar lê a tabela e a semente do baú que a Construcao já pôs e passa para o móvel (o "já saqueado" vem junto: o
 * baú sem tabela vira o móvel vazio). Não muda nada nas Ruínas. Os números (as chances de cada móvel) são proposta do agente.
 */
public final class Guardados {
	/** O sal do sorteio do móvel de cada guardado (à parte dos outros sorteios da decoração). */
	static final long SAL = 0x6A2DAD05L;

	private Guardados() {
	}

	/**
	 * Um guardado no mundo: o lugar, o móvel, o rumo (para onde a frente olha), o estado (nunca tombado: o baú estava em pé) e, desde a 4A
	 * (06/11/2026), a VARIANTE (o guarda-volumes do terminal, fechado, na cor do terminal; -1: a do Mobiliar, pela posição).
	 */
	public record Guardado(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, boolean barril, int variante) {
		/** O guardado sem a variante da 4A (o Mobiliar a dá pela posição, como antes). */
		public Guardado(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, boolean barril) {
			this(x, y, z, mobilia, rumo, estado, barril, -1);
		}
	}

	/** É uma peça de guardar do desenho (o baú, o barril em pé ou deitado)? */
	public static boolean deGuardar(Peca peca) {
		return peca == Peca.BAU || peca == Peca.BARRIL || peca == Peca.BARRIL_DEITADO;
	}

	/** Os guardados do prédio (em coordenadas do mundo), na ordem do Volume. */
	public static List<Guardado> doPredio(Predio p, Volume v) {
		List<int[]> achados = new ArrayList<>();
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (deGuardar(v.em(x, y, z))) {
						achados.add(new int[] {x, y, z});
					}
				}
			}
		}
		if (achados.isEmpty()) {
			return List.of();
		}
		// o ambiente de cada célula de cômodo (o guardado pega o do cômodo vizinho)
		Map<Long, Ambiente> porCelula = new HashMap<>();
		// a 3D (05/11/2026): as células do quarto de criança (o baú do loot vira o baú de brinquedos em metade deles, fechado: o do loot nunca abre)
		java.util.Set<Long> daCrianca = new java.util.HashSet<>();
		if (Ambiente.doTipo(p.tipo()) != Ambiente.NENHUM) {
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] ambientes = Interiores.ambientes(p, comodos);
			java.util.Set<Integer> criancas = new java.util.HashSet<>(Casa3D.quartosDeCrianca(p, comodos, ambientes));
			for (int k = 0; k < comodos.size(); k++) {
				Comodo c = comodos.get(k);
				// os pedaços ao ar da 3D (o quintal, a quadra, o cofre) não são o cômodo de um baú: o guardado fica o de antes
				if (ambientes[k].aoArDa3D()) {
					continue;
				}
				for (int i : c.celulas) {
					porCelula.put(chave(i % c.largura, c.y, i / c.largura), ambientes[k]);
					if (criancas.contains(k)) {
						daCrianca.add(chave(i % c.largura, c.y, i / c.largura));
					}
				}
			}
		}
		List<Guardado> saida = new ArrayList<>();
		for (int[] g : achados) {
			Ambiente a = null;
			boolean crianca = false;
			int rumo = v.rumo(g[0], g[1], g[2]);
			// o cômodo da frente primeiro (o rumo do baú), depois os outros lados
			for (int k = 0; k < 4 && a == null; k++) {
				int d = (rumo + k) & 3;
				long vizinha = chave(g[0] + Comodos.DX[d], g[1], g[2] + Comodos.DZ[d]);
				Ambiente achado = porCelula.get(vizinha);
				a = achado == Ambiente.NENHUM ? null : achado;
				crianca = a != null && daCrianca.contains(vizinha);
			}
			long h = Povoados.mistura(p.semente() ^ SAL ^ chave(g[0], g[1], g[2]) * 0x9E3779B97F4A7C15L);
			double u = (h >>> 11) * 0x1.0p-53;
			double w = (Povoados.mistura(h) >>> 11) * 0x1.0p-53;
			boolean barril = v.em(g[0], g[1], g[2]) != Peca.BAU;
			Mobilia m = movel(a == null ? Ambiente.doTipo(p.tipo()) : a, p.tipo().name(), barril, u);
			// a 3D: no quarto de criança, o baú (não o barril) vira o baú de brinquedos em metade deles (o dado próprio: o de antes não anda)
			if (crianca && !barril && Interiores3D.dado(p.semente(), 0xBA0B_0000L ^ chave(g[0], g[1], g[2])) < Casa3D.BAU_NO_LOOT) {
				m = Mobilia.BAU_DE_BRINQUEDOS;
			}
			Mobilia.Estado e = w < 0.3 + 0.5 * (1 - Math.max(0, Math.min(1, p.estado()))) ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
			// a 4A (06/11/2026; a ficha AE 17): o baú do saguão e da restituição do terminal vira o GUARDA-VOLUMES em 60% (o dado próprio: o de
			// antes não anda), fechado (o com loot nunca abre: Aeroporto4A.corDoGuardaVolumes dá a cor do terminal)
			if (!barril && (a == Ambiente.SAGUAO || a == Ambiente.RESTITUICAO) && RegraDa4A.ativa()
					&& Aeroporto4A.dado(p.semente(), 0x6A17_0000L ^ chave(g[0], g[1], g[2])) < Aeroporto4A.GUARDA_VOLUMES_NO_LOOT) {
				saida.add(new Guardado(p.x0() + g[0], p.piso() + g[1], p.z0() + g[2], Mobilia.GUARDA_VOLUMES, rumo, e, false,
						Aeroporto4A.corDoGuardaVolumes(p)));
				continue;
			}
			saida.add(new Guardado(p.x0() + g[0], p.piso() + g[1], p.z0() + g[2], m, rumo, e, barril));
		}
		return saida;
	}

	private static long chave(int x, int y, int z) {
		return ((long) x << 40) ^ ((long) y << 20) ^ (z & 0xFFFFF);
	}

	/**
	 * O móvel guardado do ambiente (o sorteio 'u'); sem ambiente (o galpão, o armazém, o hangar, o esqueleto, o muro), pelo tipo do prédio:
	 * o barril vira o tambor, o baú a bancada de ferramentas ou o armário de aço; o esqueleto e o muro, o gaveteiro largado.
	 */
	static Mobilia movel(Ambiente a, String tipo, boolean barril, double u) {
		return switch (a) {
			// a diretoria (a parte 2, 17/10/2026) guarda como o escritório (ela só nasce no pós-passe: aqui é por completude)
			case ESCRITORIO, DIRETORIA -> u < 0.6 ? Mobilia.ARQUIVO_DE_ACO : Mobilia.ARMARIO_DE_ACO;
			case VENDINHA -> u < 0.5 ? Mobilia.GELADEIRA_DE_BEBIDAS : Mobilia.ARMARIO_DE_ACO;
			// o estoque do mercado (a 4ª leva) guarda o que o salão guardava
			case MERCADO, DEPOSITO -> Mobilia.GELADEIRA_DE_BEBIDAS;
			// a 4ª leva: a sala de controle, a oficina, a lavanderia, o cabeleireiro
			case ESCRITORIO_DA_INDUSTRIA -> u < 0.5 ? Mobilia.ARQUIVO_DE_ACO : Mobilia.ARMARIO_DE_ACO;
			case OFICINA -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			case LAVANDERIA -> Mobilia.ARMARIO_DE_ACO;
			case CABELEIREIRO -> Mobilia.GAVETEIRO;
			case FARMACIA, RECEPCAO -> Mobilia.ARMARIO_DE_REMEDIOS;
			case ENFERMARIA -> u < 0.3 ? Mobilia.CARRINHO_DE_EMERGENCIA : Mobilia.ARMARIO_DE_REMEDIOS;
			case LOJA_DE_ROUPA -> u < 0.5 ? Mobilia.GUARDA_ROUPA : Mobilia.ARMARIO_DE_ACO;
			case ELETRONICOS, SHOPPING, ESCOLA -> Mobilia.ARMARIO_DE_ACO;
			case BAR, RESTAURANTE, LANCHONETE, PRACA_DE_ALIMENTACAO, REFEITORIO -> u < 0.5 ? Mobilia.GELADEIRA_DE_BEBIDAS : Mobilia.ARMARIO_DE_COZINHA;
			case IGREJA, SALA, BANHEIRO -> Mobilia.GAVETEIRO;
			case QUARTO -> u < 0.5 ? Mobilia.GUARDA_ROUPA : u < 0.85 ? Mobilia.GAVETEIRO : Mobilia.CRIADO_MUDO;
			case COZINHA -> u < 0.5 ? Mobilia.GELADEIRA : Mobilia.ARMARIO_DE_COZINHA;
			case QUITINETE -> u < 0.5 ? Mobilia.GUARDA_ROUPA : Mobilia.GELADEIRA;
			case DELEGACIA -> u < 0.5 ? Mobilia.ARMARIO_DE_ARMAS : Mobilia.ARQUIVO_DE_ACO;
			case CELA -> Mobilia.ARMARIO_DE_ACO;
			case BOMBEIROS -> Mobilia.ARMARIO_DE_BOMBEIRO;
			case GALPAO, PRACA, MECANICA, FEIRA -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			// o banco (16/10/2026): o salão guarda nos arquivos; a área dos caixas, nos gaveteiros
			case AGENCIA -> u < 0.6 ? Mobilia.ARQUIVO_DE_ACO : Mobilia.GAVETEIRO;
			case CAIXAS -> u < 0.7 ? Mobilia.GAVETEIRO : Mobilia.ARQUIVO_DE_ACO;
			// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): os ambientes novos guardam como o vizinho de hoje (provisório: nenhum
			// cômodo os recebe ainda; cada frente troca as linhas dela). A 1D:
			case AREA_DE_SERVICO, SAGUAO, ESPERA, RESTITUICAO, REVISTA -> Mobilia.ARMARIO_DE_ACO;
			// a 1D (18/10/2026): o hangar guarda como antes da linha dele no POR_NOME (o tipo sem ambiente: a bancada em 60%, o armário)
			case HANGAR -> barril ? Mobilia.TAMBOR : u < 0.6 ? Mobilia.BANCADA_DE_FERRAMENTAS : Mobilia.ARMARIO_DE_ACO;
			// a 1F:
			case ALOJAMENTO, SALA_DE_RADIO, TORRE_DA_BASE, GUARITA_MILITAR, PLATAFORMA_DO_METRO, MEZANINO_DO_METRO, ACESSO_DO_METRO, VIA_DO_METRO ->
				Mobilia.ARMARIO_DE_ACO;
			case PAIOL -> Mobilia.ARMARIO_DE_ARMAS;
			case GARAGEM_MILITAR, HANGAR_DO_CACA, USINAGEM -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			// a onda 2 (a 2S, 30/10/2026): os setores do hospital guardam como o quarto de hoje (por completude: o guardado lê o ambiente de
			// base, e os setores só nascem no pós-passe; o baú do hospital continua o mesmo)
			case CORREDOR_DO_HOSPITAL, TRIAGEM, CONSULTORIO, LABORATORIO, FARMACIA_INTERNA, CENTRO_CIRURGICO, UTI ->
				u < 0.3 ? Mobilia.CARRINHO_DE_EMERGENCIA : Mobilia.ARMARIO_DE_REMEDIOS;
			// a onda 2 (a 2A, 31/10/2026): os cômodos novos da emergência guardam como os de hoje do prédio deles (por completude: o guardado lê o
			// ambiente de base, e eles só nascem no pós-passe; o baú da delegacia, do quartel e do presídio continua o mesmo)
			case GARAGEM_DOS_BOMBEIROS, PLANTAO, ALOJAMENTO_DOS_BOMBEIROS -> Mobilia.ARMARIO_DE_BOMBEIRO;
			case INTERROGATORIO, ADMINISTRACAO -> u < 0.5 ? Mobilia.ARMARIO_DE_ARMAS : Mobilia.ARQUIVO_DE_ACO;
			case OFICINA_DO_PRESIDIO -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			// a onda 3 (a 3D, 05/11/2026): os ambientes novos guardam como os de antes deles (o esqueleto e o muro, o gaveteiro largado; as caras
			// novas da loja, a vendinha; o quarto de criança, o quarto; os pedaços ao ar não são cômodo de baú: o tipo do prédio)
			case OBRA, RESTOS -> barril ? Mobilia.TAMBOR : Mobilia.GAVETEIRO;
			case PADARIA, ACOUGUE, MATERIAL_DE_CONSTRUCAO -> u < 0.5 ? Mobilia.GELADEIRA_DE_BEBIDAS : Mobilia.ARMARIO_DE_ACO;
			case QUARTO_DE_CRIANCA -> u < 0.5 ? Mobilia.GUARDA_ROUPA : u < 0.85 ? Mobilia.GAVETEIRO : Mobilia.CRIADO_MUDO;
			case QUINTAL, VARANDA, LAJE_DA_CASA, QUADRA, PATIO_DA_ESCOLA, CORETO, COFRE -> barril ? Mobilia.TAMBOR : Mobilia.GAVETEIRO;
			// a onda 4 (a 4A, 06/11/2026): os pedaços da ala de cima do terminal guardam como a ala (o armário de aço; a imigração, o arquivo); o
			// vestiário da indústria, o armário de aço (o guardado lê o ambiente de base, e o vestiário só nasce no pós-passe: por completude)
			case FREE_SHOP, REVISTARIA, VESTIARIO -> Mobilia.ARMARIO_DE_ACO;
			case IMIGRACAO -> u < 0.6 ? Mobilia.ARQUIVO_DE_ACO : Mobilia.ARMARIO_DE_ACO;
			// a onda 4 (a 4R, 06/11/2026): a garagem guarda como a oficina; as salas do posto, como a farmácia (por completude: a frente que as
			// mobiliar troca as linhas dela)
			case GARAGEM -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			case ESPERA_DO_POSTO, SALA_DE_VACINA, SALA_DE_CURATIVO, ODONTOLOGIA, FARMACIA_BASICA -> Mobilia.ARMARIO_DE_REMEDIOS;
			// a onda 4 (a 4S, 12/11/2026): os setores e os cômodos novos guardam como os de hoje do prédio deles (por completude: o guardado lê o
			// ambiente de base, e eles só nascem no pós-passe; o baú do hospital, da delegacia e do presídio continua o mesmo)
			case RAIO_X, LAVANDERIA_HOSPITALAR, NECROTERIO -> u < 0.3 ? Mobilia.CARRINHO_DE_EMERGENCIA : Mobilia.ARMARIO_DE_REMEDIOS;
			case SALA_DE_PROVAS, CARTORIO -> u < 0.5 ? Mobilia.ARMARIO_DE_ARMAS : Mobilia.ARQUIVO_DE_ACO;
			case OFICINA_DE_COSTURA, LAVANDERIA_DO_PRESIDIO -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			// a onda 4 (a 4D, 13/11/2026): a cabine da polícia guarda como a praça dela (o guardado lê o ambiente de base, e a cabine só nasce no
			// pós-passe: por completude); a plataforma da estação e o armazém do terminal, como antes da cara deles (o tipo sem ambiente: a
			// bancada em 60%, o armário; o barril, o tambor): nenhum guardado muda (a prova no Frente4DTest)
			case BASE_COMUNITARIA -> barril ? Mobilia.TAMBOR : Mobilia.BANCADA_DE_FERRAMENTAS;
			case PLATAFORMA_DA_ESTACAO, ARMAZEM -> barril ? Mobilia.TAMBOR : u < 0.6 ? Mobilia.BANCADA_DE_FERRAMENTAS : Mobilia.ARMARIO_DE_ACO;
			case NENHUM -> switch (tipo) {
				case "ESQUELETO", "MURO" -> barril ? Mobilia.TAMBOR : Mobilia.GAVETEIRO;
				default -> barril ? Mobilia.TAMBOR : u < 0.6 ? Mobilia.BANCADA_DE_FERRAMENTAS : Mobilia.ARMARIO_DE_ACO;
			};
		};
	}
}
