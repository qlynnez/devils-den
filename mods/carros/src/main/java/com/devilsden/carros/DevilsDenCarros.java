package com.devilsden.carros;

import com.devilsden.ruinas.estrada.Estrada;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Carros: os carros abandonados nas estradas e nas ruas do ermo (o M4 do capítulo 1; o pedido do dono,
 * 03/10/2026: "carros enferrujados e abandonados no meio da estrada"). Onde ficam: Frota; os blocos que
 * ocupam: Pegada; como entram no mundo: Estacionar, pelo gancho das Ruínas (Estrada.DEPOIS), logo depois
 * das estradas e dos prédios. O desenho é do cliente (CarroRenderer), a partir dos modelos do Blockbench
 * que lab/gera_carros.py escreve. Como funciona: docs/arquitetura/09-os-carros.md.
 */
public class DevilsDenCarros implements ModInitializer {
	public static final String MOD_ID = "devilsden_carros";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BlocosCarros.iniciar();
		Estrada.DEPOIS.add(new Estacionar());
		// os veículos parados dos distritos industriais (M4A5, 16/10/2026), depois dos de antes
		Estrada.DEPOIS.add(new NaIndustria());
		// os veículos das bases militares e dos bloqueios militares das rodovias (16/10/2026), depois dos de antes
		Estrada.DEPOIS.add(new NaBase());
		// a malha de furos da 4R (a decoração parte 3, a onda 4, 10/11/2026): os furos na bancada, alinhados à perfuratriz da 4C, depois dela
		Estrada.DEPOIS.add(new Malha4R());
		// o que depende da chave da queda na metrópole (M4A2h-d, 10/10/2026: a chave é do arquivo do mundo, não da semente): os carros
		// guardados pela semente da rua, do prédio e da cidade (a Frota e o bairro leem a queda: o NoPoste e o NaCalcada; as vagas, a frente
		// dos prédios e as paleteiras, o desenho dos prédios, que a queda corta) e os planos do avião da cidade recomeçam a cada mundo aberto;
		// sem isso, o mundo antigo e o novo da mesma semente, abertos na mesma sessão, trocavam os carros guardados
		ServerWorldEvents.LOAD.register((servidor, mundo) -> esquecerOMundo());
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	/**
	 * Esquece o que foi guardado e depende da chave da queda na metrópole (a Frota, o bairro, a rotatória, as vagas, a frente dos prédios, as
	 * paleteiras, os planos do avião da cidade).
	 */
	static void esquecerOMundo() {
		Frota.esquecer();
		NaCalcada.esquecer();
		NaRotatoria.esquecer();
		Vagas.esquecer();
		NaFrente.esquecer();
		NoBloqueio.esquecer();
		NaBase.esquecer();
		NoPresidio.esquecer();
		NaOficina.esquecer();
		NaColeta.esquecer();
		// a decoração parte 3 (18/10/2026, a frente 1C)
		MotosDaPolicia.esquecer();
		// a frente 3C (31/10/2026): a calçada, os pontos de táxi, os carros-fortes da rodovia
		Calcada3C.esquecer();
		Taxis.esquecer();
		CarrosFortes.esquecer();
		Acrescimos3C.esquecer();
		NaMineradora3C.esquecer();
		NoAterroSanitario.esquecer();
		Paleteiras.esquecer();
		QuedasNaMetropole.esquecer();
		// a decoração parte 3, a frente 2C (30/10/2026)
		esquecerA2C();
		// a frente 4C (05/11/2026)
		Veiculos4C.esquecer();
		// a frente 4R (10/11/2026): a malha de furos
		Malha4R.esquecer();
	}

	/** Esquece o que a frente 2C guarda (os mundos novos; os testes da regra de antes). */
	static void esquecerA2C() {
		Camburoes.esquecer();
		NoPatioDaDelegacia.esquecer();
		NoQuartel.esquecer();
		Resgates.esquecer();
		NoHospital.esquecer();
		AtendimentoDeSolo.esquecer();
		Destrocos2C.esquecer();
		NaBase2C.esquecer();
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
