package com.devilsden.decoracao;

import java.util.EnumMap;
import java.util.Map;

import com.devilsden.nucleo.som.Material;

/**
 * O MATERIAL DE CADA MÓVEL, para o som (a Alpha jogável, a R-A2, 19/11/2026; o plano da Alpha, 2.3 e 4.1, a família D-ma): o material de cada
 * móvel e de cada variante desenhada. Sem o jogo: só o Mobilia e o Material do núcleo. O som sai do material pelo núcleo
 * (SonsDosMateriais.tipo): o registro (BlocosDaDecoracao) põe o da variante 0 no Properties.sound(...), e o BlocoMovel.getSoundType dá o de
 * cada estado (pela variante do estado).
 * <p>
 * <b>Desde a S0</b> (o pacote 2, 20/11/2026): as duas tabelas abaixo têm todos os móveis (o DO_MOVEL) e, nos que mudam de material com a
 * variante, cada variante (o DAS_VARIANTES), geradas pelo lab/materiais_da_decoracao.py --grava da tabela lab/materiais_da_decoracao.tsv (a
 * estimativa do pacote 1, os ajustes do agente e o padrão das dúvidas do dono, a Q39). O material do móvel é o mais comum das variantes (no
 * empate, o da variante 0). A regra de antes ({@link #deHoje}: a madeira é {@link Material#MADEIRA}, o resto {@link Material#METAL_AGUDO})
 * só vale para o móvel novo que ainda não está na tabela (o lab/test_materiais_da_decoracao.py e o MateriaisDaMobiliaTest reprovam até
 * rodar o gerador de novo).
 * <p>
 * <b>O contrato.</b> Quem ESCREVE é só a S0, pelo gerador (lab/materiais_da_decoracao.py, a família L-ma), nas duas tabelas abaixo (a do
 * móvel e a das variantes); quem não está nelas fica com a regra de antes (o deHoje). Quem lê: o registro e o BlocoMovel (a R-A2); a escuta e os passos
 * da criatura (a V4 e a V6), pelo {@link #material(Mobilia, int)}. A ferramenta, a dureza e a cor do mapa NÃO saem daqui: seguem no
 * Mobilia.madeira() (a tag do machado do lab/gera_decoracao.py; o BlocosDaDecoracaoTest confere).
 */
public final class MateriaisDaMobilia {
	/** O material do móvel inteiro (todas as variantes), quando não é o da regra de hoje. ⚑ Só a S0 escreve (o gerador). */
	private static final Map<Mobilia, Material> DO_MOVEL = new EnumMap<>(Mobilia.class);
	/**
	 * O material de cada variante, quando a variante muda o material (o índice é a variante; o null e a variante além do fim caem no do
	 * móvel). ⚑ Só a S0 escreve (o gerador).
	 */
	private static final Map<Mobilia, Material[]> DAS_VARIANTES = new EnumMap<>(Mobilia.class);

	static {
		// ---- a tabela gerada pela S0 (o lab/materiais_da_decoracao.py --grava), daqui até o fim do static: não editar à mão ----
		// 282 móveis; o material de cada um e, nos 39 que mudam de material com a variante, o de cada variante
		DO_MOVEL.put(Mobilia.MESA_DE_ESCRITORIO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.MESA_DE_BAIA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CADEIRA_GIRATORIA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.ARQUIVO_DE_ACO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BEBEDOURO_DE_GALAO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.COPIADORA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.VASO_DE_PLANTA_SECA, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.QUADRO_BRANCO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PAPELADA, Material.PAPEL);
		DO_MOVEL.put(Mobilia.BALCAO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.BALCAO_COM_CAIXA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.PRATELEIRA_DE_PAREDE, Material.CHAPA);
		DO_MOVEL.put(Mobilia.FREEZER_HORIZONTAL, Material.CHAPA);
		DO_MOVEL.put(Mobilia.GELADEIRA_DE_BEBIDAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ENGRADADOS, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BANQUINHO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.GONDOLA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CAIXA_DE_MERCADO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_COMPRAS, Material.GRADE);
		DO_MOVEL.put(Mobilia.CESTA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BANCA_DE_CAIXOTES, Material.MADEIRA_LEVE);
		DO_MOVEL.put(Mobilia.PRATELEIRA_DE_REMEDIOS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BALANCA_DE_FARMACIA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_ESPERA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CAMA_HOSPITALAR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_RODAS, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.SUPORTE_DE_SORO, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.BIOMBO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.ARMARIO_DE_REMEDIOS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_EMERGENCIA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CILINDRO_DE_OXIGENIO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MONITOR_HOSPITALAR, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BANCO_DE_PRACA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.LIXEIRA_DE_POSTE, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BALANCO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESCORREGADOR, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.GANGORRA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.MESA_DE_JOGOS, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.BEBEDOURO_SECO, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.MANEQUIM, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.ARARA_DE_ROUPAS, Material.TECIDO);
		DO_MOVEL.put(Mobilia.BANCO_DE_SHOPPING, Material.TECIDO);
		DO_MOVEL.put(Mobilia.ESCADA_ROLANTE, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MESA_DE_LANCHONETE, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_PLASTICO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BALCAO_DE_VIDRO, Material.VIDRO);
		DO_MOVEL.put(Mobilia.MESA_DE_BAR, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CADEIRAS_EMPILHADAS, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.MESA_DE_SINUCA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.GARRAFAS_QUEBRADAS, Material.VIDRO);
		DO_MOVEL.put(Mobilia.FOGAO_INDUSTRIAL, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.MESA_DE_RESTAURANTE, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_MADEIRA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CARTEIRA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.MESA_DO_PROFESSOR, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.QUADRO_NEGRO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.ARMARIO_DE_ACO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESTANTE_DE_LIVROS, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.BANCO_DE_IGREJA, Material.MADEIRA_VELHA);
		DO_MOVEL.put(Mobilia.ALTAR, Material.MADEIRA_VELHA);
		DO_MOVEL.put(Mobilia.AMBAO, Material.MADEIRA_VELHA);
		DO_MOVEL.put(Mobilia.CASTICAL, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.PIA_BATISMAL, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.CAMA_DE_CASAL, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CAMA_DE_SOLTEIRO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CRIADO_MUDO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.GUARDA_ROUPA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.SOFA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.POLTRONA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.TV_DE_TUBO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.MESA_DE_CENTRO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.TAPETE_SUJO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.FOGAO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.GELADEIRA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PIA_DE_COZINHA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.MESA_DE_JANTAR, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.PRIVADA, Material.CERAMICA);
		DO_MOVEL.put(Mobilia.PIA_DE_BANHEIRO, Material.CERAMICA);
		DO_MOVEL.put(Mobilia.BOX_DE_BANHEIRO, Material.VIDRO);
		DO_MOVEL.put(Mobilia.SACO_DE_LIXO, Material.SACO);
		DO_MOVEL.put(Mobilia.SACOS_DE_LIXO, Material.SACO);
		DO_MOVEL.put(Mobilia.ENTULHO_SOLTO, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.LIXO_ESPALHADO, Material.PAPEL);
		DO_MOVEL.put(Mobilia.PNEU_SOLTO, Material.BORRACHA);
		DO_MOVEL.put(Mobilia.CAIXA_DE_PAPELAO, Material.PAPEL);
		DO_MOVEL.put(Mobilia.GAVETEIRO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.ARMARIO_DE_COZINHA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.ARMARIO_DE_ARMAS, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.ARMARIO_DE_BOMBEIRO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BANCADA_DE_FERRAMENTAS, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.TAMBOR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.GRADE_DE_CELA, Material.GRADE);
		DO_MOVEL.put(Mobilia.PORTA_DE_CELA, Material.GRADE);
		DO_MOVEL.put(Mobilia.BELICHE, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PRIVADA_DE_ACO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MANGUEIRA_ENROLADA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.CAPACETES_NO_GANCHO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.PRATELEIRA_PORTA_PALLET, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MESA_DE_REFEITORIO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.LIXO_NA_LAJE, Material.PAPEL);
		DO_MOVEL.put(Mobilia.PAPELADA_NA_LAJE, Material.PAPEL);
		DO_MOVEL.put(Mobilia.PAINEL_DE_CONTROLE, Material.CHAPA);
		DO_MOVEL.put(Mobilia.QUADRO_ELETRICO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PILHA_DE_PNEUS, Material.BORRACHA);
		DO_MOVEL.put(Mobilia.MACACO_HIDRAULICO, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_FERRAMENTAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MAQUINA_DE_LAVAR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CESTO_DE_ROUPA, Material.MADEIRA_LEVE);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_CABELEIREIRO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.BANCADA_COM_ESPELHO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.SECADOR_DE_CABELO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.QUADRO_NA_PAREDE, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.VASO_DECORATIVO, Material.CERAMICA);
		DO_MOVEL.put(Mobilia.CORTINA_RASGADA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.SACO_NA_LAJE, Material.SACO);
		DO_MOVEL.put(Mobilia.SACOS_NA_LAJE, Material.SACO);
		DO_MOVEL.put(Mobilia.CAIXA_NA_LAJE, Material.PAPEL);
		DO_MOVEL.put(Mobilia.ENTULHO_NA_LAJE, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.PNEU_NA_LAJE, Material.BORRACHA);
		DO_MOVEL.put(Mobilia.ORGANIZADOR_DE_FILA, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.MOTOR_NO_CAVALETE, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.COMPRESSOR_DE_AR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.SACOLA_RASGADA, Material.SACO);
		DO_MOVEL.put(Mobilia.JORNAL_NO_CHAO, Material.PAPEL);
		DO_MOVEL.put(Mobilia.GARRAFA_PET, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.GARRAFAS_DE_VIDRO, Material.VIDRO);
		DO_MOVEL.put(Mobilia.LATAS_AMASSADAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CACOS_DE_VIDRO, Material.VIDRO);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_DIRETOR, Material.TECIDO);
		DO_MOVEL.put(Mobilia.CADEIRA_FIXA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.ARQUIVO_REVIRADO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PAPEIS_ESPALHADOS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.RELOGIO_DE_PAREDE, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.EXTINTOR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESPELHO_DE_BANHEIRO, Material.VIDRO);
		DO_MOVEL.put(Mobilia.BOTIJAO_DE_GAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CADEIRA_EM_LONGARINA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.LIVROS_CAIDOS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.BUFFET, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MACA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.TV_NO_SUPORTE, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.COLCHAO_NO_CHAO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.TANQUE_DE_LAVAR, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.BALCAO_DE_CHECK_IN, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.ASSENTO_DE_EMBARQUE, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PRATELEIRAS_CAIDAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PRODUTOS_NO_CHAO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BERCO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.TORNO_MECANICO, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.LATINHA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.JORNAL_ENROLADO, Material.PAPEL);
		DO_MOVEL.put(Mobilia.PILHA_DE_JORNAIS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.REVISTAS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_BEBE, Material.TECIDO);
		DO_MOVEL.put(Mobilia.BAU_DE_PE_DE_CAMA, Material.MADEIRA_LEVE);
		DO_MOVEL.put(Mobilia.CARRO_DE_LIMPEZA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.REGUA_DE_GASES, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CORTINA_DE_TRILHO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.MACA_DE_EXAME, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BANCADA_DE_LABORATORIO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CAPELA_DE_EXAUSTAO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MESA_CIRURGICA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.FOCO_CIRURGICO, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.REMEDIOS_ESPALHADOS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.FAIXA_GUIA_NO_PISO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.MESA_DE_INTERROGATORIO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CENTRAL_DE_RADIO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.QUADRO_DE_INVESTIGACAO, Material.MADEIRA_LEVE);
		DO_MOVEL.put(Mobilia.RISCOS_NA_PAREDE, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.EPI_DE_PRONTIDAO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.MANCHA_NA_BAIA, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.ESTEIRA_DE_BAGAGEM, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESTEIRA_DE_RAIO_X, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BANDEJAS_DA_REVISTA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.PORTICO_DETECTOR, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BALCAO_DO_PORTAO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.PAINEL_DE_PALHETAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MONITOR_DE_VOO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.PLACA_DE_PICTOGRAMA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_BAGAGEM, Material.CHAPA);
		DO_MOVEL.put(Mobilia.PRENSA_EXCENTRICA, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.POSTO_DE_SOLDA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESTEIRA_DE_ROLETES, Material.CHAPA);
		DO_MOVEL.put(Mobilia.RELOGIO_DE_PONTO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.EPIS_LARGADOS, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.SACO_DE_LIXO_RASGADO, Material.SACO);
		DO_MOVEL.put(Mobilia.CASCO_DE_GARRAFA, Material.VIDRO);
		DO_MOVEL.put(Mobilia.COPO_DESCARTAVEL, Material.PAPEL);
		DO_MOVEL.put(Mobilia.EMBALAGEM_DE_COMIDA, Material.PAPEL);
		DO_MOVEL.put(Mobilia.SACOLA_ENGANCHADA, Material.SACO);
		DO_MOVEL.put(Mobilia.LIXO_ACUMULADO, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.GUARDA_CHUVA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.OBJETO_PERDIDO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.GUARDA_SOL, Material.TECIDO);
		DO_MOVEL.put(Mobilia.FOLHA_PRESA, Material.PAPEL);
		DO_MOVEL.put(Mobilia.BALCAO_REFRIGERADO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.FORNO_DE_PADARIA, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.MANEQUIM_DESMONTADO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CEDULAS_ESPALHADAS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.ARMARIO_AEREO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_FIO, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.REDE_DE_DORMIR, Material.TECIDO);
		DO_MOVEL.put(Mobilia.CHURRASQUEIRA, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.BAU_DE_BRINQUEDOS, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.BRINQUEDOS_NO_CHAO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.MESINHA_INFANTIL, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BETONEIRA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_MAO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MATERIAL_DE_OBRA, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.BANDEIRINHAS, Material.PAPEL);
		DO_MOVEL.put(Mobilia.LENHA_EMPILHADA, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CARRINHO_AMBULANTE, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESTANTE_DE_PARTITURA, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.CALDEIRAO_BASCULANTE, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.PLATAFORMA_DE_MANUTENCAO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CONSOLE_DE_RADAR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESTEIRA_ROLANTE_PLANA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MAQUINA_DE_EMBALAR_MALAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.GUARDA_VOLUMES, Material.CHAPA);
		DO_MOVEL.put(Mobilia.TORRE_DE_PERFUMES, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.EXPOSITOR_DE_REVISTAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CABINE_DE_IMIGRACAO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.MACACO_DE_AVIAO, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.MEDIDOR_DE_BAGAGEM, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MOCHILA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.REATOR_DE_AGITACAO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ENSACADEIRA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BANCO_DE_BATERIAS, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.BANCO_DE_VESTIARIO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.MIUDOS_DOS_SILOS, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ARMARIO_DE_PROVAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ESPELHO_FALSO, Material.VIDRO);
		DO_MOVEL.put(Mobilia.REGUA_DE_ALTURA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.TRIPE_DE_CAMERA, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.MAQUINA_DE_COSTURA, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.BANDEJA_DA_CELA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.SUPORTE_DE_EPR, Material.CHAPA);
		DO_MOVEL.put(Mobilia.ABRIGO_DE_MANGUEIRA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MANGUEIRA_ESTENDIDA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_PRESSAO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.GELADEIRA_DE_VACINAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.EXPOSITOR_GIRATORIO, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.CORRIMAO_DE_PAREDE, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.PORTA_PRONTUARIOS, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CARRO_DE_MEDICACAO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.RESPIRADOR, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_CURATIVO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.NEGATOSCOPIO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.APARELHO_DE_RAIO_X, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_COLETA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.CARRO_DE_ANESTESIA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.LAVABO_CIRURGICO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.LAVADORA_INDUSTRIAL, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CAMARA_FRIA_DE_GAVETAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BALANCA_ANTROPOMETRICA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.CADEIRA_DE_DENTISTA, Material.TECIDO);
		DO_MOVEL.put(Mobilia.LIXEIRA_DE_PEDAL, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.TRILHO_DE_GANCHOS, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.EXPOSITOR_DE_PAES, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CARRINHO_DE_ASSADEIRAS, Material.CHAPA);
		DO_MOVEL.put(Mobilia.LATAS_DE_TINTA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.BANCADA_DE_INOX, Material.CHAPA);
		DO_MOVEL.put(Mobilia.COIFA, Material.CHAPA);
		DO_MOVEL.put(Mobilia.MOENDA_DE_CANA, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.ROUPAS_NO_CHAO, Material.TECIDO);
		DO_MOVEL.put(Mobilia.PERSIANA, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.CAIXAS_DE_ARQUIVO, Material.PLASTICO);
		DO_MOVEL.put(Mobilia.COFRE_ARROMBADO, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.FORRO_CAIDO, Material.PAPEL);
		DO_MOVEL.put(Mobilia.FORRO_PENDURADO, Material.PAPEL);
		DO_MOVEL.put(Mobilia.COMPUTADOR_NO_CHAO, Material.CHAPA);
		DO_MOVEL.put(Mobilia.GAVETA_NO_CHAO, Material.MADEIRA);
		DO_MOVEL.put(Mobilia.CACOS_DE_LOUCA, Material.CERAMICA);
		DO_MOVEL.put(Mobilia.MESA_DE_PINGUE_PONGUE, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.CONFESSIONARIO, Material.MADEIRA_VELHA);
		DO_MOVEL.put(Mobilia.VELARIO, Material.METAL_MIUDO);
		DO_MOVEL.put(Mobilia.FULIGEM_NA_PAREDE, Material.ENTULHO);
		DO_MOVEL.put(Mobilia.PNEU_PINTADO, Material.BORRACHA);
		DO_MOVEL.put(Mobilia.BALANCA_DECIMAL, Material.ACO_PESADO);
		DO_MOVEL.put(Mobilia.SKATE, Material.MADEIRA);
		DAS_VARIANTES.put(Mobilia.CAIXA_DE_PAPELAO, new Material[] {Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.SACO, Material.PAPEL});
		DAS_VARIANTES.put(Mobilia.TV_NO_SUPORTE, new Material[] {Material.PLASTICO, Material.METAL_MIUDO});
		DAS_VARIANTES.put(Mobilia.ASSENTO_DE_EMBARQUE, new Material[] {Material.CHAPA, Material.TECIDO, Material.TECIDO, Material.CHAPA, Material.CHAPA, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.PRODUTOS_NO_CHAO, new Material[] {Material.CHAPA, Material.PLASTICO, Material.PAPEL, Material.PLASTICO, Material.SACO});
		DAS_VARIANTES.put(Mobilia.BAU_DE_PE_DE_CAMA, new Material[] {Material.MADEIRA_LEVE, Material.MADEIRA});
		DAS_VARIANTES.put(Mobilia.REMEDIOS_ESPALHADOS, new Material[] {Material.PAPEL, Material.PAPEL, Material.PLASTICO, Material.PAPEL});
		DAS_VARIANTES.put(Mobilia.CENTRAL_DE_RADIO, new Material[] {Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.MADEIRA_LEVE, Material.MADEIRA_LEVE});
		DAS_VARIANTES.put(Mobilia.EPI_DE_PRONTIDAO, new Material[] {Material.TECIDO, Material.TECIDO, Material.CHAPA, Material.TECIDO, Material.BORRACHA, Material.TECIDO});
		DAS_VARIANTES.put(Mobilia.ROUPA_DE_PROTECAO_QUIMICA, new Material[] {Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.METAL_MIUDO, Material.TECIDO});
		DAS_VARIANTES.put(Mobilia.MONITOR_DE_VOO, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.METAL_MIUDO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.PLACA_DE_PICTOGRAMA, new Material[] {Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.PLASTICO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.POSTO_DE_SOLDA, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.RELOGIO_DE_PONTO, new Material[] {Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.PAPEL, Material.PAPEL, Material.CHAPA, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.EPIS_LARGADOS, new Material[] {Material.TECIDO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.TECIDO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.TECIDO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.COPO_DESCARTAVEL, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.VIDRO, Material.VIDRO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.EMBALAGEM_DE_COMIDA, new Material[] {Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL});
		DAS_VARIANTES.put(Mobilia.GUARDA_CHUVA, new Material[] {Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.METAL_MIUDO});
		DAS_VARIANTES.put(Mobilia.OBJETO_PERDIDO, new Material[] {Material.BORRACHA, Material.BORRACHA, Material.BORRACHA, Material.BORRACHA, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO});
		DAS_VARIANTES.put(Mobilia.GUARDA_SOL, new Material[] {Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.METAL_MIUDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.MANEQUIM_DESMONTADO, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.METAL_MIUDO, Material.PLASTICO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.CHURRASQUEIRA, new Material[] {Material.ENTULHO, Material.ENTULHO, Material.ENTULHO, Material.ENTULHO, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.ENTULHO});
		DAS_VARIANTES.put(Mobilia.BANDEIRINHAS, new Material[] {Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.PAPEL, Material.PAPEL, Material.PAPEL, Material.PAPEL});
		DAS_VARIANTES.put(Mobilia.CARRINHO_AMBULANTE, new Material[] {Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.MEDIDOR_DE_BAGAGEM, new Material[] {Material.CHAPA, Material.PLASTICO, Material.CHAPA, Material.CHAPA, Material.PLASTICO, Material.CHAPA, Material.CHAPA, Material.PLASTICO, Material.CHAPA, Material.CHAPA, Material.PLASTICO, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.MIUDOS_DOS_SILOS, new Material[] {Material.PAPEL, Material.ENTULHO, Material.ENTULHO, Material.CHAPA, Material.CHAPA, Material.ENTULHO, Material.ENTULHO, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.SACO, Material.SACO, Material.CHAPA, Material.SACO, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.REGUA_DE_ALTURA, new Material[] {Material.PLASTICO, Material.TECIDO});
		DAS_VARIANTES.put(Mobilia.MAQUINA_DE_COSTURA, new Material[] {Material.ACO_PESADO, Material.ACO_PESADO, Material.ACO_PESADO, Material.ACO_PESADO, Material.TECIDO, Material.ACO_PESADO, Material.ACO_PESADO});
		DAS_VARIANTES.put(Mobilia.CORRIMAO_DE_PAREDE, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.PLASTICO, Material.METAL_MIUDO});
		DAS_VARIANTES.put(Mobilia.NEGATOSCOPIO, new Material[] {Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.LIXEIRA_DE_PEDAL, new Material[] {Material.PLASTICO, Material.CHAPA, Material.PLASTICO, Material.PLASTICO, Material.CHAPA});
		DAS_VARIANTES.put(Mobilia.ROUPAS_NO_CHAO, new Material[] {Material.PLASTICO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO, Material.TECIDO});
		DAS_VARIANTES.put(Mobilia.CAIXAS_DE_ARQUIVO, new Material[] {Material.PLASTICO, Material.PLASTICO, Material.PAPEL, Material.PLASTICO, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.FORRO_PENDURADO, new Material[] {Material.PAPEL, Material.PAPEL, Material.METAL_MIUDO});
		DAS_VARIANTES.put(Mobilia.COMPUTADOR_NO_CHAO, new Material[] {Material.CHAPA, Material.CHAPA, Material.PLASTICO, Material.PLASTICO, Material.CHAPA, Material.PLASTICO});
		DAS_VARIANTES.put(Mobilia.GAVETA_NO_CHAO, new Material[] {Material.MADEIRA, Material.MADEIRA, Material.MADEIRA, Material.CHAPA, Material.MADEIRA});
		DAS_VARIANTES.put(Mobilia.CACOS_DE_LOUCA, new Material[] {Material.CERAMICA, Material.CERAMICA, Material.VIDRO, Material.CERAMICA, Material.CERAMICA, Material.CERAMICA});
		DAS_VARIANTES.put(Mobilia.VELARIO, new Material[] {Material.METAL_MIUDO, Material.METAL_MIUDO, Material.METAL_MIUDO, Material.ENTULHO});
		DAS_VARIANTES.put(Mobilia.SKATE, new Material[] {Material.MADEIRA, Material.MADEIRA, Material.MADEIRA, Material.MADEIRA, Material.PLASTICO, Material.PLASTICO, Material.MADEIRA, Material.MADEIRA});
	}

	private MateriaisDaMobilia() {
	}

	/** O material do móvel (o da variante 0: o do item, o do criativo e o do Properties do registro). */
	public static Material material(Mobilia m) {
		return material(m, 0);
	}

	/** O material da variante desenhada do móvel (a variante 0 no móvel sem variante). */
	public static Material material(Mobilia m, int variante) {
		Material[] dasVariantes = DAS_VARIANTES.get(m);
		if (dasVariantes != null && variante >= 0 && variante < dasVariantes.length && dasVariantes[variante] != null) {
			return dasVariantes[variante];
		}
		Material doMovel = DO_MOVEL.get(m);
		return doMovel != null ? doMovel : deHoje(m);
	}

	/**
	 * A regra de ANTES da S0 (o nome é o da R-A2): o móvel de madeira é MADEIRA; o resto, METAL_AGUDO (o METAL do jogo). Só a reserva do móvel
	 * novo que ainda não está nas tabelas acima; nenhum móvel da tabela cai aqui.
	 */
	public static Material deHoje(Mobilia m) {
		return m.madeira() ? Material.MADEIRA : Material.METAL_AGUDO;
	}
}
