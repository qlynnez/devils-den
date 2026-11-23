package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosRuinas;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * Como os blocos das Ruínas aparecem na tela: os vidros são translúcidos; a grade, o alambrado, o toldo e a bandeira têm vãos. As
 * placas de rua e a cobertura do ponto de ônibus (o mobiliário das ruas, ajuste do M4a) também: o contorno da placa e os furos
 * de bala são o transparente da textura.
 */
public class DevilsDenRuinasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// a passagem de nível (M4A1a): a cruz e a placa de aviso são recortadas; a cancela desenha a lança em qualquer ângulo
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosRuinas.CRUZ_DA_FERROVIA, BlocosRuinas.PLACA_PASSAGEM,
				BlocosRuinas.PECA_DA_CANCELA);
		GuardaDoQuadro.iniciar();
		BlockEntityRenderers.register(BlocosRuinas.TIPO_CANCELA, CancelaRenderer::new);
		// a defensa contínua (a frente B3 dos ajustes da Alpha, 22/11/2026): a lâmina de junta a junta, pela ficha do bloco dono
		BlockEntityRenderers.register(com.devilsden.ruinas.BlocosDaRua3R.TIPO_DEFENSA, DefensaRenderer::new);
		// os vidros de antes e a vidraça que trinca no ponto do golpe (a frente 2G da atualização de variação, 17/10/2026)
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), BlocosRuinas.VIDRO_QUEBRADO_DE_ANTES, BlocosRuinas.VIDRO_SUJO_DE_ANTES,
				BlocosRuinas.VIDRO_FUME_DE_ANTES, BlocosRuinas.VIDRACA, BlocosRuinas.VIDRACA_FUME);
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosRuinas.GRADE_ENFERRUJADA, BlocosRuinas.ALAMBRADO, BlocosRuinas.TOLDO_VERMELHO,
				BlocosRuinas.TOLDO_VERDE, BlocosRuinas.TOLDO_AZUL, BlocosRuinas.BANDEIRA, BlocosRuinas.PLACA_PARE, BlocosRuinas.PLACA_PARE_ESCRITA,
				BlocosRuinas.PLACA_PEDESTRE, BlocosRuinas.PLACA_ATENCAO, BlocosRuinas.PLACA_ONIBUS, BlocosRuinas.COBERTURA_DO_PONTO);
		// a placa de dê a preferência das bocas da rotatória (07/10/2026)
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosRuinas.PLACA_PREFERENCIA);
		// A ferrovia (M4A1a): a treliça é recorte; o trilho, a curva, a passagem, o para-choque e o trilho solto têm os
		// modelos feitos em código (ModelosDosTrilhos).
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosRuinas.TRELICA);
		ModelLoadingPlugin.register(new ModelosDosTrilhos());
		// o aeroporto (M4A1d)
		CamadasDoAeroporto.iniciar();
		// a polícia e o presídio (M4A3, 15/10/2026): a concertina é recorte, como o alambrado; o cavalete tem os vãos das tábuas
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), com.devilsden.ruinas.BlocosDaPolicia.CONCERTINA,
				com.devilsden.ruinas.BlocosDaPolicia.CAVALETE, com.devilsden.ruinas.BlocosDaPolicia.HOLOFOTE);
		// o acampamento dos soldados (16/10/2026): a lona rasgada tem os furos e o pano do varal a barra desfiada
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), com.devilsden.ruinas.BlocosMilitares.LONA_VERDE,
				com.devilsden.ruinas.BlocosMilitares.LONA_AREIA, com.devilsden.ruinas.BlocosMilitares.VARAL);
		// a frente 2B da decoração parte 3 (30/10/2026): a rede de camuflagem (os buracos da malha), o mapa rasgado e o arrancado, a concertina
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), com.devilsden.ruinas.BlocosMilitares.REDE_DE_CAMUFLAGEM,
				com.devilsden.ruinas.BlocosMilitares.MAPA_DE_OPERACOES, com.devilsden.ruinas.BlocosMilitares.CONCERTINA_CORTADA);
		// o comércio (a ressalva 5 do dono, 16/10/2026): a lona rasgada, os vãos da banca, os furos do portão amassado e o caixa arrombado
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), com.devilsden.ruinas.BlocosDoComercio.LONA_DA_FEIRA,
				com.devilsden.ruinas.BlocosDoComercio.BANCA_DA_FEIRA, com.devilsden.ruinas.BlocosDoComercio.PORTA_DE_ACO_AMASSADA,
				com.devilsden.ruinas.BlocosDoComercio.CAIXA_ELETRONICO, com.devilsden.ruinas.BlocosDoComercio.COLUNA_DO_ELEVADOR,
				com.devilsden.ruinas.BlocosDoComercio.PORTA_DO_COFRE);
		// a atualização de variação (o commit de reserva, 16/10/2026): a coleta do lixo e o aterro sanitário (a frente 1L) e a energia (a 1E)
		CamadasDoLixo.iniciar();
		CamadasDaEnergia.iniciar();
		// a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): a mineradora (a 1M) e a rua, o aeroporto e o metrô (a 1R)
		CamadasDaMineradora.iniciar();
		CamadasDaRua.iniciar();
		// a decoração parte 3, a onda 2, a frente 2R (30/10/2026): as grades, as barras e os recortes; o vidro do guichê é translúcido
		for (net.minecraft.world.level.block.Block b : com.devilsden.ruinas.BlocosDaRua2R.todos()) {
			BlockRenderLayerMap.INSTANCE.putBlock(b, b == com.devilsden.ruinas.BlocosDaRua2R.GUICHE ? RenderType.translucent() : RenderType.cutout());
		}
		// a decoração parte 3, a onda 3, a frente 3R (31/10/2026): os recortes (a malha da tela do andaime é recortada, sem translúcido); as cores da
		// caçamba, da tela e da coluna do coreto são o tinto pela propriedade "cor" (um modelo por forma)
		for (net.minecraft.world.level.block.Block b : com.devilsden.ruinas.BlocosDaRua3R.todos()) {
			BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout());
		}
		net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
				(estado, mundo, pos, tinto) -> tinto == 0 ? com.devilsden.ruinas.BlocosDaRua3R.cor(estado) : 0xFFFFFF,
				com.devilsden.ruinas.BlocosDaRua3R.CACAMBA_DE_ENTULHO, com.devilsden.ruinas.BlocosDaRua3R.ANDAIME,
				com.devilsden.ruinas.BlocosDaRua3R.ANDAIME_CAIDO, com.devilsden.ruinas.BlocosDaRua3R.COLUNA_DO_CORETO);
		// a decoração parte 3, a onda 4, a frente 4R (06/11/2026): os recortes; as cores da gaiola, da corda, da faixa da farda da cabine e do
		// volante da válvula são o tinto pela propriedade "cor" (um modelo por forma)
		for (net.minecraft.world.level.block.Block b : com.devilsden.ruinas.BlocosDa4R.todos()) {
			// o vidro fumê da porta giratória é translúcido (as folhas aparecem por dentro do tambor)
			BlockRenderLayerMap.INSTANCE.putBlock(b, b == com.devilsden.ruinas.BlocosDa4R.PORTA_GIRATORIA ? RenderType.translucent() : RenderType.cutout());
		}
		net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.BLOCK.register(
				(estado, mundo, pos, tinto) -> tinto == 0 ? com.devilsden.ruinas.BlocosDa4R.cor(estado) : 0xFFFFFF,
				com.devilsden.ruinas.BlocosDa4R.GAIOLA_DE_BOTIJOES, com.devilsden.ruinas.BlocosDa4R.CORDA_DE_RAPEL,
				com.devilsden.ruinas.BlocosDa4R.PAREDE_DA_CABINE, com.devilsden.ruinas.BlocosDa4R.VALVULA_DE_VOLANTE);
	}
}
