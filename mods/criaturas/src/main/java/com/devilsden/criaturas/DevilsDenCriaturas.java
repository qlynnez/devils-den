package com.devilsden.criaturas;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.goals.abrigo.MetasDoAbrigo;
import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.Sono;
import com.devilsden.criaturas.som.SonsDaCriatura;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * As criaturas do Devils Den (a Alpha jogável, 19/11/2026): a criatura do vírus noturno (docs/design/03-alpha-jogavel.md). O casco nasceu
 * na R-A1; a V0 pôs o tronco: a entidade ({@code entidade/CriaturaDoVirus}), o "não morre", a noite por faixa ({@code noite/JanelaDaNoite}),
 * o diretor mínimo ({@code noite/DiretorDaNoite} e o {@code EstadoDaNoite}), o sono ({@code noite/Sono}), o tipo de dano, os contratos do
 * genoma ({@code genoma/*}) e dos ossos ({@code corpo/Ossos}) e os encaixes da V4 e da V6. As frentes V1 a V6 vêm depois, cada uma nos seus
 * arquivos (o plano da Alpha, 4.1). Como funciona: {@code docs/arquitetura/21-as-criaturas.md}.
 * Depende do núcleo e da Terra.
 */
public class DevilsDenCriaturas implements ModInitializer {
	public static final String MOD_ID = "devilsden_criaturas";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		CriaturaDoVirus.registrar();
		// o abrigo (a V4, pacote 2): o anexo da marca do posto ANTES do 1º chunk lido do disco, o apagar ao quebrar e o /dd do teste
		MetasDoAbrigo.iniciar();
		SonsDaCriatura.registrar();
		Sono.iniciar();
		DiretorDaNoite.iniciar();
		// as criaturas novas (04/12/2026): o dragão deformado, a gárgula e o anjo adormecido; os sons provisórios
		com.devilsden.criaturas.novas.RegistroDasNovas.registrar();
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
