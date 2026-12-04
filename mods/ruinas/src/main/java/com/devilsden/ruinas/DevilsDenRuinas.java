package com.devilsden.ruinas;

import com.devilsden.ruinas.estrada.ChaveDaQuedaNaMetropole;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.terra.TerrenoReservado;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Ruínas: o que sobrou da civilização no ermo do Devils Den (o M3 do capítulo 1). Os povoados
 * (ruínas, vilas e metrópoles) ficam no pacote povoado; as rodovias entre eles, no pacote estrada.
 * Como funciona: docs/arquitetura/08-cidades-e-estradas.md.
 *
 * A estrada entra nos biomas da Terra sem mexer nos arquivos dela (Fabric Biome Modification), nos
 * biomas da tag tem_estradas, no último passo da geração (depois das árvores e das crateras).
 */
public class DevilsDenRuinas implements ModInitializer {
	public static final String MOD_ID = "devilsden_ruinas";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final Feature<NoneFeatureConfiguration> ESTRADA = new Estrada(NoneFeatureConfiguration.CODEC);
	/** data/devilsden_ruinas/worldgen/placed_feature/estrada.json: sem filtro, roda uma vez em cada chunk. */
	public static final ResourceKey<PlacedFeature> ESTRADA_NO_MUNDO = ResourceKey.create(Registries.PLACED_FEATURE, id("estrada"));

	@Override
	public void onInitialize() {
		BlocosRuinas.iniciar();
		BlocosDoMetro.iniciar();
		BlocosDoAeroporto.iniciar();
		BlocosDaLogistica.iniciar();
		// a polícia e o presídio (M4A3, 15/10/2026): a concertina, o holofote, o cone, o cavalete e a barreira
		BlocosDaPolicia.iniciar();
		// as bases militares e os bloqueios das rodovias (16/10/2026): os sacos de areia
		BlocosMilitares.iniciar();
		// o comércio das cidades (a ressalva 5 do dono, 16/10/2026): o banco, a oficina e a feira
		BlocosDoComercio.iniciar();
		// a atualização de variação (o commit de reserva, 16/10/2026): a coleta do lixo e o aterro sanitário (a frente 1L) e a energia (a 1E)
		BlocosDaColeta.iniciar();
		BlocosDoAterroSanitario.iniciar();
		BlocosDaEnergia.iniciar();
		// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): os blocos da mineradora (a 1M) e os da rua, do aeroporto e do metrô
		// (a 1R)
		BlocosDaMineradora.iniciar();
		BlocosDaRua.iniciar();
		// a decoração parte 3, a onda 2, a frente 2R (30/10/2026): a sirene, a banca, o abrigo, a estação dos compartilhados, a tampa de bueiro,
		// a calçada de cada lote, o poste de descida, a catraca, a máquina de bilhetes, o guichê e o portão sanfonado
		BlocosDaRua2R.iniciar();
		// a decoração parte 3, a onda 3, a frente 3R (31/10/2026): o cartaz colado, o tapume, o andaime, a caçamba de entulho, o coreto, o
		// pneu-placa da borracharia, a defensa metálica, a cruz de beira de estrada, a guarita e a vaga do ponto de táxi
		BlocosDaRua3R.iniciar();
		// a decoração parte 3, a onda 3, a frente 3O (31/10/2026): a indústria e a energia por fora (a bobina, a bomba, o contentor e a bombona, o
		// carretel, a placa de segurança, a canaleta do saque), a seccionadora e o transformador de poste (no BlocosDaEnergia), a peneira e o pneu
		// gigante (no BlocosDaMineradora) e a cerca da rodovia (o mourão, a porteira, o latão de leite)
		BlocosDaIndustria.iniciar();
		BlocosDaCerca.iniciar();
		// a decoração parte 3, a onda 4, a frente 4R (06/11/2026): a teresa, a escada e as mangueiras da torre, a porta giratória, a gaiola, a
		// tabela, a cabine da polícia, a pista de skate, o letreiro do posto de saúde, a fita de pregos, os cones, o pilarete, a manilha, a pipa;
		// a pista de obstáculos, a maca, a cadeira, o extintor, o tombador, a válvula, a caçamba solta, a malha, o fardo; o pátio, o metrô e o sinal
		BlocosDa4R.iniciar();
		// o vasculhar comum da Alpha (a frente L0, 19/11/2026): o anexo das marcas do chunk, antes do primeiro chunk lido do disco
		com.devilsden.ruinas.loot.Vasculhar.registrar();
		// as Ruínas guardam (a frente L3, 20/11/2026): o clique nos blocos que guardam (o contêiner, a caixa militar, as lixeiras...)
		com.devilsden.ruinas.guardam.RuinasQueGuardam.registrar();
		Registry.register(BuiltInRegistries.FEATURE, id("estrada"), ESTRADA);
		BiomeModifications.addFeature(BiomeSelectors.tag(TagsRuinas.TEM_ESTRADAS), GenerationStep.Decoration.TOP_LAYER_MODIFICATION,
				ESTRADA_NO_MUNDO);
		// a chave "todas" da queda na metrópole (M4A2h): lida do arquivo do mundo na thread do servidor, no LOAD (antes de qualquer chunk);
		// o Rodovias, nas threads da geração, só lê o que ficou guardado (ChaveDaQuedaNaMetropole)
		ServerWorldEvents.LOAD.register((servidor, mundo) -> ChaveDaQuedaNaMetropole.abrir(mundo));
		ServerWorldEvents.UNLOAD.register((servidor, mundo) -> ChaveDaQuedaNaMetropole.fechar(mundo));
		// a marca das estátuas (as criaturas novas, 04/12/2026): só o mundo NOVO ganha as gárgulas e os anjos; lida no LOAD, como a chave
		ServerWorldEvents.LOAD.register((servidor, mundo) -> com.devilsden.ruinas.estatuas.MarcaDasEstatuas.abrir(mundo));
		ServerWorldEvents.UNLOAD.register((servidor, mundo) -> com.devilsden.ruinas.estatuas.MarcaDasEstatuas.fechar(mundo));
		// o mundo de antes solto quando o servidor para (a B1 da rota nova, 28/11/2026): o Rodovias.POR_MUNDO é um mapa fraco cujo valor lê o
		// próprio mundo; sem isto, cada "salvar e sair para o título" deixava o mundo de antes e o servidor integrado vivos até fechar o jogo
		ServerLifecycleEvents.SERVER_STOPPED.register(servidor -> {
			Rodovias.esquecerOsMundos();
			com.devilsden.ruinas.povoado.SalDosPovoados.esquecerOsMundos();
		});
		// onde o jogador nasce no mundo novo, pela dificuldade (a frente J1 dos ajustes da Alpha, 26/11/2026): a escolha que a Terra chama no
		// setInitialSpawn (o NascerDoMundo) e a virada do 1º olhar para o centro da cidade
		com.devilsden.ruinas.nascer.NascerPelaDificuldade.registrar();
		// o terreno reservado da Terra (11/10/2026): as cicatrizes do terreno que passam para os chunks vizinhos (a cratera e o espinho do
		// leito seco) não nascem no chão aplainado das metrópoles, onde o vizinho já pronto as deixaria voando acima da rua, do núcleo da
		// queda de avião e dentro dos prédios (TerrenoReservado; Rodovias.chaoDeMetropoleEncosta: pela conta, o mesmo em qualquer ordem)
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> Rodovias.de(level.getLevel()).chaoDeMetropoleEncosta(x0, z0, x1, z1));
		// o chão aplainado dos distritos industriais (M4A5, 16/10/2026): pela conta dos sítios, como o das metrópoles
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.industria.IndustriasDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		// e o das bases militares (16/10/2026), do mesmo jeito
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.militar.BasesDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		// e o dos presídios fora das cidades (16/10/2026), do mesmo jeito
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.presidio.PresidiosDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		// e os da atualização de variação (o commit de reserva, 16/10/2026), do mesmo jeito: os aterros sanitários (a frente 1L), as
		// subestações das cidades e o pé das torres das linhas de alta tensão (a 1E)
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.energia.SubestacoesDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.energia.LinhasDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		// a queda do helicóptero no ermo (a decoração parte 3, a frente 2B, 30/10/2026): a cratera e o espinho da Terra não nascem no sítio
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.militar.QuedasDeHelicoptero.de(Rodovias.de(level.getLevel()))
				.reservado(x0, z0, x1, z1));
		// e o das mineradoras (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026; a 1M), do mesmo jeito
		TerrenoReservado.RESERVAS.add((level, x0, z0, x1, z1) -> com.devilsden.ruinas.mineradora.MineradorasDoMundo.de(level.getLevel()).reservado(x0, z0, x1, z1));
		// os mobs do Nether (o Topo do Nether, etapa 2, 02/12/2026): o diretor que põe os 4 do Nether no tipo do ermo
		com.devilsden.ruinas.nether.DiretorDoNether.iniciar();
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
