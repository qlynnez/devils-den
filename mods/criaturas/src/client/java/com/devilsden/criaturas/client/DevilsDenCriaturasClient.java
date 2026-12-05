package com.devilsden.criaturas.client;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;

/**
 * O lado do cliente das criaturas (a Alpha jogável). A V1 (o pacote 2, 20/11/2026) registra a biblioteca de peças ({@link BibliotecaDePecas},
 * lida no recarregar dos recursos; o F3+T relê) e o desenhista da árvore por indivíduo ({@link DesenhistaDaCriatura}). A camada de modelo
 * provisória da V0 saiu: a árvore vem da biblioteca, não de um {@code LayerDefinition}.
 */
public class DevilsDenCriaturasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new BibliotecaDePecas());
		// a V3 (20/11/2026): as ações da criatura em JSON (assets/devilsden_criaturas/acoes/), lidas no recarregar (o F3+T relê)
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new AcoesDaCriatura());
		EntityRendererRegistry.register(CriaturaDoVirus.TIPO, DesenhistaDaCriatura::new);
		// as luzes que apagam (a J4, 26/11/2026): a camada recortada dos blocos novos
		CamadaDasLuzes.registrar();
		// a J3 (26/11/2026): a cena do susto que mata no escuro, só na tela da vítima (o pacote devilsden_criaturas:susto)
		SustoNaTela.iniciar();
		// a retexturização dos mobs do Nether (03/12/2026): os desenhos nossos do piglin (e, pelas frentes, do ghast, do hoglin e do wither)
		com.devilsden.criaturas.client.nether.RegistroDoNether.registrar();
		// as criaturas novas (04/12/2026): o dragão deformado, a gárgula e o anjo adormecido (na base, o NoopRenderer; as frentes trocam)
		com.devilsden.criaturas.client.novas.RegistroDasNovas.registrar();
	}
}
