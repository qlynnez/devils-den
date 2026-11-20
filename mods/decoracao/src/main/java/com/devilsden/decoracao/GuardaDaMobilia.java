package com.devilsden.decoracao;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * A GUARDA DE CADA MÓVEL (a Alpha jogável, a R-A2, 19/11/2026; o plano da Alpha, 2.2 e 4.1, a família D-gu): o JEITO de guardar (nada; o
 * GUARDADO, com a ficha e o número de lugares; o VASCULHAR; a CAMA) e o PAPEL (o que ele guarda: a comida, a roupa, a arma, o geral, o
 * remédio). Sem o jogo: só o Mobilia.
 * <p>
 * <b>Antes da L1</b> (a R-A2): os 19 GUARDADOS de antes ({@link Mobilia#naListaDosGuardados}: os 14 da 3ª leva e os 5 das frentes 2S, 3D,
 * 4A, 4S e 4D), todos com {@link #LUGARES_DE_HOJE} lugares; o resto NADA. O papel dos 19 é o da pesquisa do loot
 * (docs/design/estudos/alpha-jogavel/pesquisa-loot.md, §4.6, PROPOSTA).
 * <p>
 * <b>Desde a L1, o pacote 2</b> (20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l1p2.md, PROPOSTA): os 19 com o tamanho pelo
 * móvel (5, 9, 18 ou 27) e 4 guardados novos (23); 75 VASCULHAM (o clique solta até 3 pilhas uma vez, pelo Vasculhar da L0); 7 CAMAS (o clique
 * marca o renascer); o resto NADA. O VAZIO PELO DESENHO ({@link #vazioPeloDesenho}): o aberto, o tombado, o quebrado e as variantes desenhadas
 * vazias (o aberto é o vazio): o vasculhável dá "Já foi revirado." e o guardado nasce sem a tabela (o pacote 1). A FORMA ABERTA
 * ({@link #varianteAberta}): a variante que o vasculhável vira depois de revirado (sempre uma vazia).
 * <p>
 * <b>O contrato.</b> Quem MUDA os valores é só a L1 (os novos guardados com o tamanho, o vasculhar, as camas, os papéis), no bloco marcado do
 * {@code static} abaixo. Quem lê:
 * <ul>
 * <li>o registro (BlocosDaDecoracao): a classe do bloco (o GUARDADO tem a ficha; o de dois blocos também) e os blocos do tipo da ficha;</li>
 * <li>a ficha (bloco/GuardadoBlockEntity): o tamanho, no getContainerSize e no load;</li>
 * <li>o uso (bloco/UsoDaMobilia): o clique do VASCULHAR e da CAMA;</li>
 * <li>o {@link Mobilia#guardado()}, que segue esta tabela;</li>
 * <li>a L1 no loot: o papel; o pacote 1 (o loot nos guardados que o Interiores põe) também o {@link #vazioPeloDesenho}.</li>
 * </ul>
 * ⚠ O jeito e o papel novos vão NO FIM dos enums. ⚠ O tamanho diferente de 27 pede o menu do tamanho (a L1, no GuardadoBlockEntity.createMenu):
 * o ChestMenu.threeRows de hoje recusa o contêiner menor que 27 (o checkContainerSize). ⚠ A ficha é criada no registro, no início do mod: a
 * tabela não muda com o jogo rodando.
 */
public final class GuardaDaMobilia {
	/** O jeito de guardar. ⚠ O novo vai no fim. */
	public enum Jeito {
		/** Não guarda nada (o padrão). */
		NADA,
		/** Guarda: o bloco tem a ficha (o GuardadoBlockEntity) com os lugares, e abre na tela. */
		GUARDADO,
		/** Vasculha: o clique solta o que achar uma vez (a L1, pelo Vasculhar da L0); o bloco não tem ficha. */
		VASCULHAR,
		/** A cama: o clique marca o renascer (a L1); nunca dorme. O bloco não tem ficha. */
		CAMA
	}

	/** O papel: o que o móvel guarda (a tabela do loot é papel × nível do lugar, a L0 e a L1). ⚠ O novo vai no fim. */
	public enum Papel {
		COMIDA, ROUPA, ARMA, GERAL, REMEDIO
	}

	/**
	 * Os tamanhos que têm a tela do jogo (a L1, o pacote 2; o GuardadoBlockEntity.menu): 5 o funil (HopperMenu), 9 o ejetor (DispenserMenu), e
	 * as fileiras do baú de 9 (o ChestMenu de 2 a 6 fileiras). O ChestMenu recusa o contêiner menor que a tela (o checkContainerSize).
	 */
	public static final Set<Integer> TAMANHOS_COM_TELA = Set.of(5, 9, 18, 27, 36, 45, 54);

	/**
	 * A guarda de um móvel: o jeito, os lugares (só o GUARDADO tem, um dos {@link #TAMANHOS_COM_TELA}: de 5 a 54, o maior menu de baú do jogo;
	 * os outros, 0) e o papel.
	 */
	public record Guarda(Jeito jeito, int lugares, Papel papel) {
		public Guarda {
			Objects.requireNonNull(jeito, "o jeito");
			Objects.requireNonNull(papel, "o papel");
			if (jeito == Jeito.GUARDADO ? !TAMANHOS_COM_TELA.contains(lugares) : lugares != 0) {
				throw new IllegalArgumentException("os lugares do " + jeito + ": " + lugares + " (o GUARDADO com a tela: " + TAMANHOS_COM_TELA
						+ "; os outros, 0)");
			}
		}

		/** O bloco tem a ficha (o inventário)? Só o GUARDADO. */
		public boolean temFicha() {
			return this.jeito == Jeito.GUARDADO;
		}
	}

	/** Os lugares de todo guardado de antes da L1 (a tela do baú, de 3 fileiras: GuardadoBlockEntity.java:29 e :73-74 até a R-A2). */
	public static final int LUGARES_DE_HOJE = 27;

	/**
	 * A CHANCE de um lugar vasculhável ter algo (a L1, o pacote 2; a Q37 do dono, o padrão do plano: "de 20 a 35%"): a mesma para todos os
	 * vasculháveis; a tabela da L0 tem o vazio dela por cima. ⚑ O padrão se troca nesta linha.
	 */
	public static final double CHANCE_DO_VASCULHAR = 0.25;

	private static final Guarda NADA = new Guarda(Jeito.NADA, 0, Papel.GERAL);
	private static final Map<Mobilia, Guarda> TABELA = new EnumMap<>(Mobilia.class);
	/** Os vasculháveis do LIXO (a tabela vasculhar/lixo da L0, a comida estragada, rara), em vez da tabela do papel. */
	private static final Set<Mobilia> DO_LIXO = EnumSet.noneOf(Mobilia.class);
	/** As variantes desenhadas VAZIAS de cada móvel (a aberta, a arrombada, a saqueada, a sem o que guardar): o aberto é o vazio. */
	private static final Map<Mobilia, Set<Integer>> VAZIAS = new EnumMap<>(Mobilia.class);
	/** A FORMA ABERTA de cada variante que guarda: a variante (vazia) que o vasculhável vira depois de revirado (sem ela, a marca no anexo). */
	private static final Map<Mobilia, Map<Integer, Integer>> ABERTAS = new EnumMap<>(Mobilia.class);

	static {
		// 1. o de antes: os 19 da lista dos guardados, com 27 lugares (o papel GERAL até o 2); o resto NADA
		for (Mobilia m : Mobilia.values()) {
			TABELA.put(m, m.naListaDosGuardados() ? new Guarda(Jeito.GUARDADO, LUGARES_DE_HOJE, Papel.GERAL) : NADA);
		}
		// 2. o papel dos 19 (a pesquisa do loot, §4.6, PROPOSTA); os do GERAL: o gaveteiro, o criado-mudo, o arquivo de aço, o baú de
		// brinquedos, a bancada de ferramentas e o tambor
		papel(Papel.COMIDA, Mobilia.GELADEIRA, Mobilia.ARMARIO_DE_COZINHA, Mobilia.GELADEIRA_DE_BEBIDAS);
		papel(Papel.ROUPA, Mobilia.GUARDA_ROUPA, Mobilia.ARMARIO_DE_ACO, Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.BAU_DE_PE_DE_CAMA,
				Mobilia.GUARDA_VOLUMES);
		papel(Papel.ARMA, Mobilia.ARMARIO_DE_ARMAS, Mobilia.COFRE_ARROMBADO);
		papel(Papel.REMEDIO, Mobilia.ARMARIO_DE_REMEDIOS, Mobilia.CARRINHO_DE_EMERGENCIA, Mobilia.GELADEIRA_DE_VACINAS);
		// 3. ---- a L1: os novos guardados (com o tamanho), o vasculhar, as camas e os papéis, daqui para baixo (por(m, jeito, lugares, papel)) ----
		// (o pacote 2, 20/11/2026; a lista: docs/design/estudos/alpha-jogavel/lista-l1p2.md, aprovada pelo integrador; PROPOSTA)
		// 3.1 o tamanho dos 19 de antes, pelo móvel (a pesquisa do loot, §2.4): 5 a gaveta só; 9 as gavetas e os pequenos; 18 os altos; 27 a
		// parede de armários. O papel fica o do 2.
		tamanho(5, Mobilia.CRIADO_MUDO);
		tamanho(9, Mobilia.GAVETEIRO, Mobilia.ARQUIVO_DE_ACO, Mobilia.ARMARIO_DE_COZINHA, Mobilia.ARMARIO_DE_REMEDIOS,
				Mobilia.CARRINHO_DE_EMERGENCIA, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.BAU_DE_BRINQUEDOS, Mobilia.GELADEIRA_DE_VACINAS,
				Mobilia.COFRE_ARROMBADO, Mobilia.BAU_DE_PE_DE_CAMA);
		tamanho(18, Mobilia.GUARDA_ROUPA, Mobilia.GELADEIRA, Mobilia.GELADEIRA_DE_BEBIDAS, Mobilia.ARMARIO_DE_ACO, Mobilia.ARMARIO_DE_ARMAS,
				Mobilia.ARMARIO_DE_BOMBEIRO, Mobilia.TAMBOR);
		// (o guarda-volumes fica com os 27)
		// 3.2 os 4 guardados novos: os grandes e fechados que não são numerosos
		por(Mobilia.CARRINHO_DE_FERRAMENTAS, Jeito.GUARDADO, 9, Papel.GERAL);
		por(Mobilia.FREEZER_HORIZONTAL, Jeito.GUARDADO, 18, Papel.COMIDA);
		por(Mobilia.ESTANTE_DE_LIVROS, Jeito.GUARDADO, 18, Papel.GERAL);
		por(Mobilia.ARMARIO_DE_PROVAS, Jeito.GUARDADO, 18, Papel.ARMA);
		// 3.3 os que VASCULHAM: os pequenos, os numerosos e os abertos, pelo papel (a tabela vasculhar/PAPEL)
		vasculha(Papel.COMIDA, Mobilia.GONDOLA, Mobilia.ENGRADADOS, Mobilia.BANCA_DE_CAIXOTES, Mobilia.FOGAO, Mobilia.FOGAO_INDUSTRIAL,
				Mobilia.PRODUTOS_NO_CHAO, Mobilia.BALCAO_REFRIGERADO, Mobilia.FORNO_DE_PADARIA, Mobilia.ARMARIO_AEREO, Mobilia.CARRINHO_AMBULANTE,
				Mobilia.EXPOSITOR_DE_PAES, Mobilia.CARRINHO_DE_ASSADEIRAS, Mobilia.BANCADA_DE_INOX, Mobilia.CARRINHO_DE_COMPRAS);
		vasculha(Papel.ROUPA, Mobilia.ARARA_DE_ROUPAS, Mobilia.CAPACETES_NO_GANCHO, Mobilia.MAQUINA_DE_LAVAR, Mobilia.CESTO_DE_ROUPA,
				Mobilia.EPI_DE_PRONTIDAO, Mobilia.ROUPA_DE_PROTECAO_QUIMICA, Mobilia.ESTEIRA_DE_BAGAGEM, Mobilia.CARRINHO_DE_BAGAGEM,
				Mobilia.EPIS_LARGADOS, Mobilia.OBJETO_PERDIDO, Mobilia.ESTEIRA_ROLANTE_PLANA, Mobilia.MAQUINA_DE_EMBALAR_MALAS,
				Mobilia.MEDIDOR_DE_BAGAGEM, Mobilia.BANCO_DE_VESTIARIO, Mobilia.MAQUINA_DE_COSTURA, Mobilia.BANDEJA_DA_CELA,
				Mobilia.LAVADORA_INDUSTRIAL, Mobilia.ROUPAS_NO_CHAO);
		vasculha(Papel.GERAL, Mobilia.MESA_DE_ESCRITORIO, Mobilia.MESA_DE_BAIA, Mobilia.BALCAO, Mobilia.BALCAO_COM_CAIXA, Mobilia.PRATELEIRA_DE_PAREDE,
				Mobilia.CAIXA_DE_MERCADO, Mobilia.BALCAO_DE_VIDRO, Mobilia.CARTEIRA, Mobilia.MESA_DO_PROFESSOR, Mobilia.PIA_DE_COZINHA,
				Mobilia.CAIXA_DE_PAPELAO, Mobilia.PRATELEIRA_PORTA_PALLET, Mobilia.BANCADA_COM_ESPELHO, Mobilia.CAIXA_NA_LAJE,
				Mobilia.BALCAO_DE_CHECK_IN, Mobilia.CARRO_DE_LIMPEZA, Mobilia.ESTEIRA_DE_RAIO_X, Mobilia.BANDEJAS_DA_REVISTA, Mobilia.BALCAO_DO_PORTAO,
				Mobilia.TORRE_DE_PERFUMES, Mobilia.EXPOSITOR_DE_REVISTAS, Mobilia.CABINE_DE_IMIGRACAO, Mobilia.MOCHILA, Mobilia.EXPOSITOR_GIRATORIO,
				Mobilia.CAIXAS_DE_ARQUIVO, Mobilia.GAVETA_NO_CHAO);
		vasculha(Papel.REMEDIO, Mobilia.PRATELEIRA_DE_REMEDIOS, Mobilia.ESPELHO_DE_BANHEIRO, Mobilia.BANCADA_DE_LABORATORIO, Mobilia.REMEDIOS_ESPALHADOS,
				Mobilia.CARRO_DE_MEDICACAO, Mobilia.CARRINHO_DE_CURATIVO, Mobilia.CARRO_DE_ANESTESIA);
		// os do LIXO (a tabela vasculhar/lixo: a comida estragada, rara; o papel fica o GERAL, que ninguém lê neles)
		lixo(Mobilia.LIXEIRA_DE_POSTE, Mobilia.SACO_DE_LIXO, Mobilia.SACOS_DE_LIXO, Mobilia.SACO_NA_LAJE, Mobilia.SACOS_NA_LAJE,
				Mobilia.SACO_DE_LIXO_RASGADO, Mobilia.EMBALAGEM_DE_COMIDA, Mobilia.SACOLA_ENGANCHADA, Mobilia.LIXEIRA_DE_COLETA_SELETIVA,
				Mobilia.LIXEIRA_DE_PEDAL);
		// 3.4 as CAMAS (o clique marca o renascer; nunca dorme): as 6 do pedido e a rede de dormir (PROPOSTA, a Q22)
		cama(Mobilia.CAMA_HOSPITALAR, Mobilia.CAMA_DE_CASAL, Mobilia.CAMA_DE_SOLTEIRO, Mobilia.BELICHE, Mobilia.COLCHAO_NO_CHAO, Mobilia.MACA,
				Mobilia.REDE_DE_DORMIR);
		// 3.5 as variantes desenhadas VAZIAS (o aberto é o vazio; os números são as variantes do Mobilia e do lab, na ordem do desenho)
		// os guardados (o pacote 1 não grava a tabela nelas)
		vazias(Mobilia.BAU_DE_BRINQUEDOS, 4, 5, 6, 7, 8, 9, 10, 11);  // a tampa aberta, com os brinquedos e vazio
		vazias(Mobilia.GELADEIRA_DE_VACINAS, 1);                     // entreaberta e vazia
		vazias(Mobilia.COFRE_ARROMBADO, 0, 1, 2, 3);                 // os arrombados (o 4 é o fechado, o raro)
		vazias(Mobilia.ARMARIO_DE_ACO, 2, 3);                        // o oliva aberto e revirado; o arrombado
		vazias(Mobilia.ARMARIO_DE_BOMBEIRO, 3, 4);                   // os do vestiário abertos e vazios
		vazias(Mobilia.ARMARIO_DE_PROVAS, 1, 2);                     // arrombado; vazio
		vazias(Mobilia.GUARDA_VOLUMES, 6, 7, 8, 9, 10, 11);          // todas as portinhas arrombadas
		// os vasculháveis (o clique dá "Já foi revirado.")
		vazias(Mobilia.GONDOLA, 3);                                  // o esqueleto
		vazias(Mobilia.BALCAO_REFRIGERADO, 4, 5, 6, 7, 8, 9, 10, 11); // o estado × 4 + a ponta: sem as bandejas; o vidro estourado
		vazias(Mobilia.FORNO_DE_PADARIA, 1, 2, 3, 5);                // as portas abertas ou caídas
		vazias(Mobilia.ARMARIO_AEREO, 2, 3, 4, 5, 6);                // a porta pendurada, sem as portas, despencado, caído
		vazias(Mobilia.CARRINHO_AMBULANTE, 1, 2, 5, 9, 10);          // abertos, o vidro quebrado, revirado, tombado
		vazias(Mobilia.EXPOSITOR_DE_PAES, 2);                        // o cesto caído de boca para baixo
		vazias(Mobilia.CARRINHO_DE_ASSADEIRAS, 2, 3, 7);             // vazio; os tombados
		vazias(Mobilia.BANCADA_DE_INOX, 1);                          // a vazia
		vazias(Mobilia.CARRINHO_DE_COMPRAS, 0, 1, 2, 3, 5, 6);       // só o com as compras (o 4) guarda
		vazias(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, 4);                // o cabide vazio
		vazias(Mobilia.ESTEIRA_DE_BAGAGEM, 0, 1, 2, 3, 4);           // só a com a mala (o 5)
		vazias(Mobilia.CARRINHO_DE_BAGAGEM, 0, 3, 4, 5);             // só os com a mala, a bolsa (o 1) e a mochila (o 2)
		vazias(Mobilia.ESTEIRA_ROLANTE_PLANA, 0, 1, 2, 3, 4);        // só a com a mala de bordo esquecida (o 5)
		vazias(Mobilia.MAQUINA_DE_EMBALAR_MALAS, 0, 1, 2, 4);        // só a com a mala embrulhada (o 3)
		vazias(Mobilia.MEDIDOR_DE_BAGAGEM, 0, 2, 3, 5, 6, 8, 9, 11); // a cor × 3 + o estado: só o com a mala entalada (o estado 1)
		vazias(Mobilia.BANCO_DE_VESTIARIO, 0, 1, 2, 5, 6);           // só os com o macacão pendurado (o 3 e o 4)
		vazias(Mobilia.BANDEJA_DA_CELA, 0, 1, 2, 3, 4, 5);           // só a com a sacola de roupas (o 6)
		vazias(Mobilia.LAVADORA_INDUSTRIAL, 1, 2, 3);                // aberta, o vidro estilhaçado, a porta caída
		vazias(Mobilia.ROUPAS_NO_CHAO, 0);                           // só os cabides
		vazias(Mobilia.BALCAO_COM_CAIXA, 1, 2, 3);                   // a gaveta puxada, a caída; a registradora arrancada
		vazias(Mobilia.CAIXA_DE_MERCADO, 1);                         // a gaveta pendurada
		vazias(Mobilia.CAIXA_DE_PAPELAO, 5);                         // a amarrada rasgada, a aba aberta
		vazias(Mobilia.CARRO_DE_LIMPEZA, 2, 3);                      // só a placa de piso
		vazias(Mobilia.ESTEIRA_DE_RAIO_X, 0, 1, 2, 4);               // só a com a mala presa (o 3) e a bandeja com os pertences (o 5)
		vazias(Mobilia.BANDEJAS_DA_REVISTA, 0, 1, 3, 4);             // só a com os pertences (o 2)
		vazias(Mobilia.TORRE_DE_PERFUMES, 1, 2, 4, 5);               // as saqueadas, a quebrada, a tombada
		vazias(Mobilia.EXPOSITOR_DE_REVISTAS, 1, 2, 4, 5);           // os revirados, o vazio, o tombado
		vazias(Mobilia.CABINE_DE_IMIGRACAO, 4);                      // a revirada
		vazias(Mobilia.MOCHILA, 6, 7);                               // as abertas
		vazias(Mobilia.EXPOSITOR_GIRATORIO, 4);                      // tombado, os óculos no chão
		vazias(Mobilia.CAIXAS_DE_ARQUIVO, 3);                        // a desabada
		vazias(Mobilia.REMEDIOS_ESPALHADOS, 2);                      // só as cartelas e os frascos
		vazias(Mobilia.CARRO_DE_MEDICACAO, 1, 2);                    // as gavetinhas puxadas; o vazio
		vazias(Mobilia.CARRINHO_DE_CURATIVO, 2);                     // o vazio
		vazias(Mobilia.EMBALAGEM_DE_COMIDA, 1, 2, 5, 6, 8, 12);      // as abertas, a partida, os amassados, a pisada
		vazias(Mobilia.SACOLA_ENGANCHADA, 0, 1, 2, 3, 4, 5, 6, 7, 8); // só as cheias (o 9 a 11)
		vazias(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, 1, 5, 8, 10);     // o cesto virado, sem o saco, a portinhola aberta, a caída
		// 3.6 a FORMA ABERTA: o mesmo desenho, aberto (sempre uma variante vazia; o de dois blocos não troca de forma)
		aberta(Mobilia.FORNO_DE_PADARIA, 0, 2, 4, 5);
		aberta(Mobilia.CARRINHO_AMBULANTE, 0, 1, 4, 5);
		aberta(Mobilia.CARRINHO_DE_COMPRAS, 4, 0);
		aberta(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, 5, 4);
		aberta(Mobilia.ESTEIRA_DE_BAGAGEM, 5, 0);
		aberta(Mobilia.CARRINHO_DE_BAGAGEM, 1, 0, 2, 0);
		aberta(Mobilia.ESTEIRA_ROLANTE_PLANA, 5, 0);
		aberta(Mobilia.MAQUINA_DE_EMBALAR_MALAS, 3, 0);
		aberta(Mobilia.MEDIDOR_DE_BAGAGEM, 1, 0, 4, 3, 7, 6, 10, 9);
		aberta(Mobilia.BANCO_DE_VESTIARIO, 3, 2, 4, 2);
		aberta(Mobilia.LAVADORA_INDUSTRIAL, 0, 1);
		aberta(Mobilia.BALCAO_COM_CAIXA, 0, 1);
		aberta(Mobilia.CAIXA_DE_PAPELAO, 1, 5);
		aberta(Mobilia.TORRE_DE_PERFUMES, 0, 1, 3, 4);
		aberta(Mobilia.EXPOSITOR_DE_REVISTAS, 0, 1, 3, 4);
		aberta(Mobilia.MOCHILA, 0, 6, 3, 7);                         // a escolar preta e a verde (as outras cores não têm a aberta)
		aberta(Mobilia.CARRO_DE_MEDICACAO, 0, 1);
		aberta(Mobilia.EMBALAGEM_DE_COMIDA, 0, 2, 4, 5);
		aberta(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, 7, 8);
		// (o armarinho do espelho, o único vasculhável com o estado ABERTO desenhado, vira o ABERTO: o Mobilia.abre(), no UsoDaMobilia)
	}

	private GuardaDaMobilia() {
	}

	/** Muda o papel dos móveis (o jeito e os lugares ficam). */
	private static void papel(Papel papel, Mobilia... moveis) {
		for (Mobilia m : moveis) {
			Guarda g = TABELA.get(m);
			TABELA.put(m, new Guarda(g.jeito(), g.lugares(), papel));
		}
	}

	/** Põe a guarda do móvel (a L1, no bloco 3 do static). */
	private static void por(Mobilia m, Jeito jeito, int lugares, Papel papel) {
		TABELA.put(m, new Guarda(jeito, lugares, papel));
	}

	/** Muda os lugares dos guardados (o jeito e o papel ficam). */
	private static void tamanho(int lugares, Mobilia... moveis) {
		for (Mobilia m : moveis) {
			Guarda g = TABELA.get(m);
			TABELA.put(m, new Guarda(g.jeito(), lugares, g.papel()));
		}
	}

	/** Os móveis que vasculham, com o papel (a tabela vasculhar/PAPEL). */
	private static void vasculha(Papel papel, Mobilia... moveis) {
		for (Mobilia m : moveis) {
			por(m, Jeito.VASCULHAR, 0, papel);
		}
	}

	/** Os que vasculham no LIXO (a tabela vasculhar/lixo). */
	private static void lixo(Mobilia... moveis) {
		vasculha(Papel.GERAL, moveis);
		DO_LIXO.addAll(java.util.List.of(moveis));
	}

	/** As camas (o clique marca o renascer). */
	private static void cama(Mobilia... moveis) {
		for (Mobilia m : moveis) {
			por(m, Jeito.CAMA, 0, Papel.GERAL);
		}
	}

	/** As variantes desenhadas vazias do móvel. */
	private static void vazias(Mobilia m, int... variantes) {
		Set<Integer> s = VAZIAS.computeIfAbsent(m, x -> new java.util.TreeSet<>());
		for (int v : variantes) {
			s.add(v);
		}
	}

	/** A forma aberta: os pares (a variante que guarda, a variante aberta). */
	private static void aberta(Mobilia m, int... pares) {
		Map<Integer, Integer> mapa = ABERTAS.computeIfAbsent(m, x -> new HashMap<>());
		for (int i = 0; i + 1 < pares.length; i += 2) {
			mapa.put(pares[i], pares[i + 1]);
		}
	}

	/** A guarda do móvel. */
	public static Guarda de(Mobilia m) {
		return TABELA.get(m);
	}

	/** O jeito de guardar do móvel. */
	public static Jeito jeito(Mobilia m) {
		return TABELA.get(m).jeito();
	}

	/** O bloco do móvel tem a ficha (o inventário)? Só o GUARDADO. */
	public static boolean temFicha(Mobilia m) {
		return TABELA.get(m).temFicha();
	}

	/** Os lugares da ficha do móvel (0 no que não tem ficha). */
	public static int lugares(Mobilia m) {
		return TABELA.get(m).lugares();
	}

	/** O papel do móvel (o que ele guarda). */
	public static Papel papel(Mobilia m) {
		return TABELA.get(m).papel();
	}

	/** O vasculhável do LIXO (a tabela vasculhar/lixo, não a do papel)? */
	public static boolean doLixo(Mobilia m) {
		return DO_LIXO.contains(m);
	}

	/**
	 * O VAZIO PELO DESENHO (a L1, o pacote 2; "o aberto é o vazio"): o móvel no estado ABERTO, TOMBADO ou QUEBRADO, ou numa variante desenhada
	 * vazia (a aberta, a arrombada, a saqueada, a sem o que guardar). O vasculhável dá "Já foi revirado."; o guardado nasce sem a tabela (o
	 * pacote 1, no ajudante do loot). Vale para qualquer móvel (o NADA também: ninguém o lê nele).
	 */
	public static boolean vazioPeloDesenho(Mobilia m, Mobilia.Estado estado, int variante) {
		if (estado == Mobilia.Estado.ABERTO || estado == Mobilia.Estado.TOMBADO || estado == Mobilia.Estado.QUEBRADO) {
			return true;
		}
		Set<Integer> vazias = VAZIAS.get(m);
		return vazias != null && vazias.contains(variante);
	}

	/** As variantes desenhadas vazias do móvel (vazio: nenhuma; só para ler). */
	public static Set<Integer> variantesVazias(Mobilia m) {
		Set<Integer> vazias = VAZIAS.get(m);
		return vazias == null ? Set.of() : java.util.Collections.unmodifiableSet(vazias);
	}

	/**
	 * A FORMA ABERTA (a L1, o pacote 2): a variante (vazia pelo desenho) que o vasculhável vira depois de revirado, ou -1 (a marca vai no anexo
	 * do chunk: o desenho não tem o aberto daquela variante).
	 */
	public static int varianteAberta(Mobilia m, int variante) {
		Map<Integer, Integer> mapa = ABERTAS.get(m);
		Integer aberta = mapa == null ? null : mapa.get(variante);
		return aberta == null ? -1 : aberta;
	}

	/** Os pares da forma aberta do móvel (vazio: nenhum; só para ler). */
	public static Map<Integer, Integer> formasAbertas(Mobilia m) {
		Map<Integer, Integer> mapa = ABERTAS.get(m);
		return mapa == null ? Map.of() : java.util.Collections.unmodifiableMap(mapa);
	}
}
