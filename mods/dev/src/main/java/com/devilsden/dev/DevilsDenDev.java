package com.devilsden.dev;

import com.devilsden.dev.mapa.ComandosAguas;
import com.devilsden.dev.mapa.TarefaBedrock;
import com.devilsden.dev.mapa.TarefaMapa;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ferramentas de teste do Devils Den. Só existe no jogo de desenvolvimento e NUNCA entra no pack.
 * Lado do servidor: os comandos /dd e a tarefa que gera mapas. Lado do cliente: o roteiro automático
 * (ver {@code com.devilsden.dev.client.ExecutorRoteiro}). Como usar: docs/arquitetura/05-ferramentas-de-teste.md.
 */
public class DevilsDenDev implements ModInitializer {
	public static final String MOD_ID = "devilsden_dev";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosDev.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDaFerrovia.registrar(dispatcher));
		// a raridade do dragão deformado (a revisão de 04/12/2026): /dd dragao pular N (o relógio do jogo, para medir muitas janelas)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDoDragao.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaFerrovia.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoMetro.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoAeroporto.registrar(dispatcher));
		// a vitrine das juntas do poste (07/10/2026, o pedido do dono antes do M4A2)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDosPostes.registrar(dispatcher));
		// a rotatória do centro da metrópole (07/10/2026): /dd metropole ir e contar
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaRotatoria.registrar(dispatcher));
		// a polícia e os presídios (M4A3, 16/10/2026): /dd presidio ir|contar e /dd bloqueio ir|contar
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaPolicia.registrar(dispatcher));
		// as peças soltas junto dos carros (16/10/2026): /dd pecas ir e contar
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNasPecas.registrar(dispatcher));
		// a vitrine dos aviões (M4A2a, 08/10/2026): /dd aviao vitrine e ir
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDosAvioes.registrar(dispatcher));
		// os aviões nos aeroportos (M4A2e2, 08/10/2026): /dd aviao ir CENA e contar
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoAviao.registrar(dispatcher));
		// a vitrine do intermunicipal (M4A2b, 08/10/2026): /dd aviao vitrine intermunicipal e /dd aviao intermunicipal
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineIntermunicipal.registrar(dispatcher));
		// a vitrine do nacional (M4A2c, 08/10/2026): /dd aviao vitrine nacional e o ir dela
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineNacional.registrar(dispatcher));
		// a vitrine do internacional (M4A2d, 08/10/2026: o jato_largo): /dd aviao vitrine internacional e ir internacional
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineInternacional.registrar(dispatcher));
		// as quedas de avião fora dos aeroportos (M4A2f, 09/10/2026): /dd aviao ir queda|ermo|campo|barriga|cravado|cauda_de_pe|queimada|jato e, desde
		// a regra dos assentos (09/10/2026), /dd aviao quedas RAIO NOME [corte] (as sorteadas de uma caixa grande, por porte e por tipo)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaQueda.registrar(dispatcher));
		// as pistas de terra (M4A2g, 09/10/2026): /dd pista ir CENA e contar
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaPista.registrar(dispatcher));
		// os distritos industriais (M4A5, 16/10/2026)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaIndustria.registrar(dispatcher));
		// as bases militares e os bloqueios militares das rodovias (16/10/2026): /dd base ir|contar e /dd bloqueio_militar ir|contar
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaBase.registrar(dispatcher));
		// a queda de avião dentro das metrópoles (M4A2h-a, 10/10/2026): /dd metropole quedas RAIO NOME [caminho]; desde a parte e
		// (10/10/2026), /dd metropole queda contar RAIO NOME e /dd metropole queda ir CENA INDICE VISTA DIST ALT [JEITO] [FAMILIA]
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaQuedaDaMetropole.registrar(dispatcher));
		// a decoração (a 1ª leva, 15/10/2026): /dd decoracao ir AMBIENTE INDICE, contar RAIO NOME e vitrine
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaDecoracao.registrar(dispatcher));
		// os veículos militares (M4A4, 15/10/2026): /dd militar vitrine [SEMENTE]
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineMilitar.registrar(dispatcher));
		// o comércio das cidades (16/10/2026): /dd comercio ir TIPO INDICE VISTA DIST ALT, /dd feira ir INDICE VISTA DIST ALT e
		// /dd comercio contar RAIO NOME (o banco e a oficina também pelo /dd ir_predio)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoComercio.registrar(dispatcher));
		// a atualização de variação (o commit de reserva, 16/10/2026; os comandos reservados no plano da variação, §9.5): /dd coleta e
		// /dd aterro_sanitario (a frente 1L), /dd energia (a 1E)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaColeta.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoAterroSanitario.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaEnergia.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoVidro.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosVariedade.registrar(dispatcher));
		// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; os comandos do plano-onda1): /dd mineradora (a 1M), /dd cidade (a
		// 1R), /dd veiculos (a 1C) e /dd decoracao_fora (a 1F); a 1D estende o /dd decoracao de hoje
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaMineradora.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaCidade.registrar(dispatcher));
		// a câmera nos anjos gerados (05/12/2026, a frente do anjo)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNoAnjo.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNosVeiculos.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaDecoracaoDeFora.registrar(dispatcher));
		// a decoração parte 3, a onda 2, a frente 2B (30/10/2026): /dd campanha ir|contar (as bases por fora, os bloqueios, a queda do
		// helicóptero), /dd campanha vitrine (todas as formas dos blocos militares da 2B) e /dd fios vitrine (a base 7: as fitas, as pontas fora
		// dos postes, os enfeites no vão, as quedas curtas, o estai)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaCampanha.registrar(dispatcher));
		// a frente 2R da decoração parte 3 (30/10/2026): /dd rua2r ir CENA INDICE VISTA DIST ALT e /dd rua2r contar RAIO (a banca, a sirene, os
		// abrigos, a estação dos compartilhados, as tampas, a calçada de cada lote, o metrô: a catraca, a máquina, o guichê, o sanfonado; o poste
		// de descida, a sirene da torre e o andar de cima da delegacia)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaRua2R.registrar(dispatcher));
		// a frente 3R da decoração parte 3 (31/10/2026): /dd rua3r ir CENA INDICE VISTA DIST ALT e /dd rua3r contar RAIO (a fita, o cartaz, a
		// barricada, o andaime, o tapume, a caçamba, o coreto, a borracharia, a defensa, a cruz, o ponto de táxi e o de mototáxi)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaRua3R.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDa3R.registrar(dispatcher));
		// a frente 2C da decoração parte 3 (30/10/2026): /dd veiculos2c ir COISA INDICE VISTA DIST ALT e /dd veiculos2c contar RAIO (o camburão, o
		// pátio de apreensão, as baias, o treino, o resgate, a ambulância de caixa, a marquise, o socorro, o atendimento de solo, o motor no berço,
		// o caça em manutenção, as peças do hangar, os pertences, as malas novas e o carrinho de bordo dos destroços)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNosVeiculos2C.registrar(dispatcher));
		// a frente 3C da decoração parte 3 (31/10/2026): /dd veiculos3c ir COISA INDICE VISTA DIST ALT e /dd veiculos3c contar RAIO (a escavadeira
		// e a pá carregadeira da mina com as poses da base 9, o fora de estrada basculado e o sem pneu, a carroça, a bicicleta no poste e as trocadas,
		// o táxi na rua e nos pontos, o mototáxi, o carro-forte no banco e o arrombado da rodovia, o vagão por dentro)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNosVeiculos3C.registrar(dispatcher));
		// a frente 4C da decoração parte 3 (05/11/2026): a câmera e a contagem dos veículos novos e das trocas
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNosVeiculos4C.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDa4C.registrar(dispatcher));
		// a frente F6 da rota nova (28/11/2026): a vitrine do articulado de 2 e de 3 partes montados, em cada pose (/dd articulados vitrine)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDosArticulados.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDa3C.registrar(dispatcher));
		// a frente 2S da decoração parte 3 (30/10/2026): /dd saude2s ir COISA INDICE VISTA DIST ALT e /dd saude2s contar RAIO (os setores do
		// hospital, as peças novas da saúde, as cenas, o socorro e os interiores da base)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNaSaude2S.registrar(dispatcher));
		// a frente 2A da decoração parte 3 (31/10/2026): /dd publicos2a ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (a emergência e
		// o aeroporto por dentro: os cômodos novos, as peças, o saguão a céu aberto e a fila do último voo)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNosPublicos2A.registrar(dispatcher));
		// a frente 3O da decoração parte 3 (31/10/2026): /dd obras3o origem X Z, ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (a indústria
		// e a energia por fora, a mina, o transformador de poste, a cerca e a porteira)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNasObras3O.registrar(dispatcher));
		// a frente 3I da decoração parte 3 (05/11/2026): /dd decoracao3i origem X Z, ir COISA INDICE VISTA DIST ALT e contar RAIO (a indústria por
		// dentro, o lixo de verdade da rua com o vento, o presídio e o metrô)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNa3I.registrar(dispatcher));
		// a frente 3D da decoração parte 3 (05/11/2026): /dd decoracao3d origem X Z, ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (a
		// decoração de dentro: o comércio, a casa, a obra, a praça e a escola)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNa3D.registrar(dispatcher));
		// a frente 4A da decoração parte 3 (10/11/2026): /dd decoracao4a origem X Z, ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (o
		// aeroporto por dentro, a base, a indústria por dentro e a lixeira seletiva)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNa4A.registrar(dispatcher));
		// a frente 4R da decoração parte 3 (10/11/2026): /dd decoracao4r origem X Z, ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (as
		// Ruínas: os prédios, a rua, a rodovia, as bases, a indústria, a mina, o aeroporto e o metrô)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNa4R.registrar(dispatcher));
		// a frente 4S da decoração parte 3 (12/11/2026): /dd decoracao4s origem X Z, ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (a
		// saúde e a emergência por dentro)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNa4S.registrar(dispatcher));
		// a frente 4D da decoração parte 3 (13/11/2026): /dd decoracao4d origem X Z, ir COISA INDICE VISTA DIST ALT, contar RAIO e vitrine (o
		// comércio, o escritório e o banco, a casa e a garagem, a praça, a escola, a igreja e a estação por dentro)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> IrNa4D.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDaCampanha.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDosFios.registrar(dispatcher));
		// a F3 da rota nova (28/11/2026): a vitrine das caixas (a mistura pelo cliente) e a câmera na caixa mais perto: /dd caixas
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> VitrineDasCaixas.registrar(dispatcher));
		// a Alpha jogável (a R-A1, 19/11/2026; o plano da Alpha, 4.1): as classes de comando das frentes, vazias e já ligadas (cada frente
		// escreve só na sua; este arquivo é do integrador) e, por último, as raízes /dd criatura, /dd loot, /dd som e /dd graficos (o
		// RaizesDaAlpha: cada raiz sozinha lista o que há debaixo dela)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosCriatura.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosCriaturaDiretor.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosLootMoveis.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosLootVeiculos.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosLootRuinas.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosSom.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosGraficos.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> RaizesDaAlpha.registrar(dispatcher));
		// as águas secas (a B4 da rota nova, 28/11/2026): o /dd aguas mapa, perfis e ir
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosAguas.registrar(dispatcher));
		// os mobs do Nether (o Topo do Nether, etapa 2, 02/12/2026): /dd nether contagem, encher, limpar, drops, mortes, pausar e ir_longe
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosNether.registrar(dispatcher));
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosNoiteDoNether.registrar(dispatcher));
		// o lampião (o Topo do Nether, etapa 3, 02/12/2026): /dd lampiao estado, luz, dar, quebrar, inventario e encher
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosLampiao.registrar(dispatcher));
		// a retexturização dos mobs do Nether (03/12/2026): o /dd tex vitrine
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosTexturas.registrar(dispatcher));
		// as criaturas novas (04/12/2026; a especificação 08, 8.1): o /dd novas
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosNovas.registrar(dispatcher));
		// o portal dos bosses (o Topo do Nether, etapa 5, 03/12/2026): /dd portal dar, quadro, estado e forcar; o tique do Nether medido
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> ComandosPortal.registrar(dispatcher));
		ComandosPortal.iniciar();
		// a chave do mundo de teste pedida pelo roteiro (M4A2h-e, 10/10/2026: o passo "chave", antes do "mundo"): ligada no LOAD do mundo
		// principal, conferida no SERVER_STARTED
		ServerWorldEvents.LOAD.register(ChaveDoRoteiro::aoCarregar);
		ServerLifecycleEvents.SERVER_STARTED.register(ChaveDoRoteiro::aoComecar);
		ServerTickEvents.END_SERVER_TICK.register(server -> TarefaMapa.tick());
		ServerTickEvents.END_SERVER_TICK.register(server -> TarefaBedrock.tick());
		LOGGER.info("[{}] carregado (ferramentas de teste)", MOD_ID);
	}
}
