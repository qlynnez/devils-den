package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PRÉVIA dos interiores (a 1ª leva da decoração, 15/10/2026), sem o jogo: a planta baixa de um andar mobiliado de cada ambiente, vista de
 * cima (a parede escura, o vidro azul, o piso bege, as entradas marcadas, a escada vermelha; cada móvel pintado pela cor dele, com o traço da
 * frente; o tombado com um X; a legenda ao lado). É para o agente conferir se o andar lê como o ambiente; quem aprova é a foto no jogo. Os PNG
 * vão para a pasta da variável DEVILSDEN_PREVIAS, ou para java.io.tmpdir/devilsden-previas-decoracao.
 */
class PreviaDosInterioresTest {
	private static final int E = 18;
	private static final Map<Mobilia, Color> CORES = new EnumMap<>(Mobilia.class);

	static {
		Object[][] t = {
				{Mobilia.MESA_DE_ESCRITORIO, 0xA07850}, {Mobilia.MESA_DE_BAIA, 0x8A6A48}, {Mobilia.CADEIRA_GIRATORIA, 0x303034},
				{Mobilia.ARQUIVO_DE_ACO, 0xB8AA88}, {Mobilia.BEBEDOURO_DE_GALAO, 0x90B8D0}, {Mobilia.COPIADORA, 0xD0C8A8},
				{Mobilia.VASO_DE_PLANTA_SECA, 0x6A5030}, {Mobilia.QUADRO_BRANCO, 0xF0F0F0}, {Mobilia.PAPELADA, 0xE8E4C8},
				{Mobilia.BALCAO, 0xB08A5A}, {Mobilia.BALCAO_COM_CAIXA, 0x7A5A30}, {Mobilia.PRATELEIRA_DE_PAREDE, 0x707478},
				{Mobilia.FREEZER_HORIZONTAL, 0xD8E0E8}, {Mobilia.GELADEIRA_DE_BEBIDAS, 0xC03030}, {Mobilia.ENGRADADOS, 0xD0A030},
				{Mobilia.BANQUINHO, 0x9A8A70}, {Mobilia.GONDOLA, 0x4A70B0}, {Mobilia.CAIXA_DE_MERCADO, 0x202020},
				{Mobilia.CARRINHO_DE_COMPRAS, 0xA0A8B0}, {Mobilia.CESTA, 0xE04040}, {Mobilia.BANCA_DE_CAIXOTES, 0x50A040},
				{Mobilia.PRATELEIRA_DE_REMEDIOS, 0xE0E8F0}, {Mobilia.BALANCA_DE_FARMACIA, 0x90A0A0}, {Mobilia.CADEIRA_DE_ESPERA, 0x2C5AA0},
				{Mobilia.CAMA_HOSPITALAR, 0x58A0A8}, {Mobilia.CADEIRA_DE_RODAS, 0x404850}, {Mobilia.SUPORTE_DE_SORO, 0xC8C8D0},
				{Mobilia.BIOMBO, 0x80C0B0}, {Mobilia.ARMARIO_DE_REMEDIOS, 0xF8F8F8}, {Mobilia.CARRINHO_DE_EMERGENCIA, 0xB02020},
				{Mobilia.CILINDRO_DE_OXIGENIO, 0x306040}, {Mobilia.MONITOR_HOSPITALAR, 0xC8B890}, {Mobilia.BANCO_DE_PRACA, 0x6A4A2A},
				{Mobilia.LIXEIRA_DE_POSTE, 0xE07020}, {Mobilia.BALANCO, 0x3050A0}, {Mobilia.ESCORREGADOR, 0xE0C030},
				{Mobilia.GANGORRA, 0xA06A40}, {Mobilia.MESA_DE_JOGOS, 0x909090}, {Mobilia.BEBEDOURO_SECO, 0xB0B0A8},
				// a 2ª leva
				{Mobilia.MANEQUIM, 0xF0D8C0}, {Mobilia.ARARA_DE_ROUPAS, 0xC060A0}, {Mobilia.BANCO_DE_SHOPPING, 0x707080},
				{Mobilia.ESCADA_ROLANTE, 0x9090A0}, {Mobilia.MESA_DE_LANCHONETE, 0xE8E8E0}, {Mobilia.CADEIRA_DE_PLASTICO, 0xFFFFFF},
				{Mobilia.BALCAO_DE_VIDRO, 0x90D0E0}, {Mobilia.MESA_DE_BAR, 0xE0C020}, {Mobilia.CADEIRAS_EMPILHADAS, 0xD0D0C8},
				{Mobilia.MESA_DE_SINUCA, 0x2A7040}, {Mobilia.GARRAFAS_QUEBRADAS, 0x508030}, {Mobilia.FOGAO_INDUSTRIAL, 0xA0A0A8},
				{Mobilia.MESA_DE_RESTAURANTE, 0xE0D8C0}, {Mobilia.CADEIRA_DE_MADEIRA, 0x8A6040}, {Mobilia.CARTEIRA, 0x3050A0},
				{Mobilia.MESA_DO_PROFESSOR, 0x7A5030}, {Mobilia.QUADRO_NEGRO, 0x204030}, {Mobilia.ARMARIO_DE_ACO, 0x4060A8},
				{Mobilia.ESTANTE_DE_LIVROS, 0x603820}, {Mobilia.BANCO_DE_IGREJA, 0x9A7048}, {Mobilia.ALTAR, 0xF8F0E0},
				{Mobilia.AMBAO, 0x5A3820}, {Mobilia.CASTICAL, 0xC8A040}, {Mobilia.PIA_BATISMAL, 0xA0A098}, {Mobilia.CAMA_DE_CASAL, 0x3858A0},
				{Mobilia.CAMA_DE_SOLTEIRO, 0x5878C0}, {Mobilia.CRIADO_MUDO, 0x8A6A40}, {Mobilia.GUARDA_ROUPA, 0x6A4A28}, {Mobilia.SOFA, 0x7A4A30},
				{Mobilia.POLTRONA, 0xB0A080}, {Mobilia.TV_DE_TUBO, 0x181818}, {Mobilia.MESA_DE_CENTRO, 0x503020}, {Mobilia.TAPETE_SUJO, 0x903830},
				{Mobilia.FOGAO, 0xE0E0E0}, {Mobilia.GELADEIRA, 0xF0F0F8}, {Mobilia.PIA_DE_COZINHA, 0xB8B8C0}, {Mobilia.MESA_DE_JANTAR, 0x906840},
				{Mobilia.PRIVADA, 0xF8F8F0}, {Mobilia.PIA_DE_BANHEIRO, 0xE8E8E0}, {Mobilia.BOX_DE_BANHEIRO, 0xA0C8D8},
				{Mobilia.SACO_DE_LIXO, 0x101010}, {Mobilia.SACOS_DE_LIXO, 0x282828}, {Mobilia.ENTULHO_SOLTO, 0x888078},
				{Mobilia.LIXO_ESPALHADO, 0xC8B890}, {Mobilia.PNEU_SOLTO, 0x383838}, {Mobilia.CAIXA_DE_PAPELAO, 0xB08850},
				// a 3ª leva
				{Mobilia.GAVETEIRO, 0x9A7048}, {Mobilia.ARMARIO_DE_COZINHA, 0xC8A878}, {Mobilia.ARMARIO_DE_ARMAS, 0x3E5442},
				{Mobilia.ARMARIO_DE_BOMBEIRO, 0xB02A22}, {Mobilia.BANCADA_DE_FERRAMENTAS, 0x5A4030}, {Mobilia.TAMBOR, 0x30508A},
				{Mobilia.GRADE_DE_CELA, 0x101010}, {Mobilia.PORTA_DE_CELA, 0x606060}, {Mobilia.BELICHE, 0x7080A0},
				{Mobilia.PRIVADA_DE_ACO, 0xC0C4C8}, {Mobilia.MANGUEIRA_ENROLADA, 0xA04A40}, {Mobilia.CAPACETES_NO_GANCHO, 0xE0C030},
				{Mobilia.PRATELEIRA_PORTA_PALLET, 0xD07028}, {Mobilia.MESA_DE_REFEITORIO, 0xD8CCA8}, {Mobilia.LIXO_NA_LAJE, 0xB0A080},
				{Mobilia.PAPELADA_NA_LAJE, 0xE0DCC0},
				// a 4ª leva
				{Mobilia.PAINEL_DE_CONTROLE, 0x6A8A9A}, {Mobilia.QUADRO_ELETRICO, 0x4A6A52}, {Mobilia.PILHA_DE_PNEUS, 0x1C1C1C},
				{Mobilia.MACACO_HIDRAULICO, 0xC02828}, {Mobilia.CARRINHO_DE_FERRAMENTAS, 0xE03A30}, {Mobilia.MAQUINA_DE_LAVAR, 0xF4F4EE},
				{Mobilia.CESTO_DE_ROUPA, 0xB08A50}, {Mobilia.CADEIRA_DE_CABELEIREIRO, 0x3A2A28}, {Mobilia.BANCADA_COM_ESPELHO, 0x9AB0BC},
				{Mobilia.SECADOR_DE_CABELO, 0xD0D0D8}, {Mobilia.QUADRO_NA_PAREDE, 0xC060C0}, {Mobilia.VASO_DECORATIVO, 0xB06040},
				{Mobilia.CORTINA_RASGADA, 0x9A7A60}, {Mobilia.SACO_NA_LAJE, 0x181818}, {Mobilia.SACOS_NA_LAJE, 0x303030},
				{Mobilia.CAIXA_NA_LAJE, 0xB89060}, {Mobilia.ENTULHO_NA_LAJE, 0x908880}, {Mobilia.PNEU_NA_LAJE, 0x404040},
				// o comércio (16/10/2026)
				{Mobilia.ORGANIZADOR_DE_FILA, 0x4060C0}, {Mobilia.MOTOR_NO_CAVALETE, 0x585858}, {Mobilia.COMPRESSOR_DE_AR, 0xB03028},
				// a atualização de variação (a frente 1L, 17/10/2026): o lixo novo das ruas
				{Mobilia.SACOLA_RASGADA, 0xE8E4DA}, {Mobilia.JORNAL_NO_CHAO, 0xC8C8C0}, {Mobilia.GARRAFA_PET, 0x9CD8D0},
				{Mobilia.GARRAFAS_DE_VIDRO, 0x5A7A30}, {Mobilia.LATAS_AMASSADAS, 0xC0C4CC}, {Mobilia.CACOS_DE_VIDRO, 0xB8D8E0},
				// a parte 2 (a frente 2D, 17/10/2026)
				{Mobilia.CADEIRA_DE_DIRETOR, 0x2A1E1A}, {Mobilia.CADEIRA_FIXA, 0x34507C}, {Mobilia.ARQUIVO_REVIRADO, 0xD8C498},
				{Mobilia.PAPEIS_ESPALHADOS, 0xF4F2E8}, {Mobilia.RELOGIO_DE_PAREDE, 0x202020}, {Mobilia.EXTINTOR, 0xD02020},
				{Mobilia.ESPELHO_DE_BANHEIRO, 0xC8D4DA}, {Mobilia.BOTIJAO_DE_GAS, 0x3A5A8A}, {Mobilia.CADEIRA_EM_LONGARINA, 0x1E4A90},
				{Mobilia.LIVROS_CAIDOS, 0x8A3030},
				// a parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): a 1D
				{Mobilia.BUFFET, 0xB8BCC0}, {Mobilia.MACA, 0xD8DCE0}, {Mobilia.TV_NO_SUPORTE, 0x303034}, {Mobilia.COLCHAO_NO_CHAO, 0xC8B48C},
				{Mobilia.TANQUE_DE_LAVAR, 0xA8A8A0}, {Mobilia.BALCAO_DE_CHECK_IN, 0x7890B0}, {Mobilia.ASSENTO_DE_EMBARQUE, 0x2C4C88},
				{Mobilia.PRATELEIRAS_CAIDAS, 0xB0B4B8}, {Mobilia.PRODUTOS_NO_CHAO, 0xC86040}, {Mobilia.BERCO, 0xE0D0B0},
				// a 1F
				{Mobilia.TORNO_MECANICO, 0x4A6A50}, {Mobilia.LATINHA, 0xB8BCC4}, {Mobilia.JORNAL_ENROLADO, 0xD0CCB8},
				{Mobilia.PILHA_DE_JORNAIS, 0xC4C0AC}, {Mobilia.REVISTAS, 0xA05878}, {Mobilia.CARRINHO_DE_BEBE, 0x5878A0},
				// a onda 2, a 2S (30/10/2026)
				{Mobilia.BAU_DE_PE_DE_CAMA, 0x545E3A}, {Mobilia.CARRO_DE_LIMPEZA, 0xD6B428}, {Mobilia.REGUA_DE_GASES, 0xCEC4A8},
				{Mobilia.CORTINA_DE_TRILHO, 0x96C6BA}, {Mobilia.MACA_DE_EXAME, 0x225662}, {Mobilia.BANCADA_DE_LABORATORIO, 0xE0E0DA},
				{Mobilia.CAPELA_DE_EXAUSTAO, 0xB0A68A}, {Mobilia.MESA_CIRURGICA, 0x28282E}, {Mobilia.FOCO_CIRURGICO, 0xD6D6D0},
				{Mobilia.REMEDIOS_ESPALHADOS, 0xE45A50}, {Mobilia.FAIXA_GUIA_NO_PISO, 0x3A62A6},
				// a onda 2, a 2A (31/10/2026)
				{Mobilia.MESA_DE_INTERROGATORIO, 0x8A8E92}, {Mobilia.CENTRAL_DE_RADIO, 0x3A3E38}, {Mobilia.QUADRO_DE_INVESTIGACAO, 0xA87E54},
				{Mobilia.RISCOS_NA_PAREDE, 0x48423C}, {Mobilia.EPI_DE_PRONTIDAO, 0xB8342C}, {Mobilia.ROUPA_DE_PROTECAO_QUIMICA, 0xE0C030},
				{Mobilia.MANCHA_NA_BAIA, 0x1E1C1A}, {Mobilia.ESTEIRA_DE_BAGAGEM, 0x2E2E32}, {Mobilia.ESTEIRA_DE_RAIO_X, 0xD8D0B8},
				{Mobilia.BANDEJAS_DA_REVISTA, 0x9EA4AA}, {Mobilia.PORTICO_DETECTOR, 0xCFC6AE}, {Mobilia.BALCAO_DO_PORTAO, 0x3C64A0},
				{Mobilia.PAINEL_DE_PALHETAS, 0x1A1A1E}, {Mobilia.MONITOR_DE_VOO, 0x202024}, {Mobilia.PLACA_DE_PICTOGRAMA, 0xE8C020},
				{Mobilia.CARRINHO_DE_BAGAGEM, 0xB4B8BC},
				// a onda 3, a 3I (05/11/2026)
				{Mobilia.PRENSA_EXCENTRICA, 0x607462}, {Mobilia.POSTO_DE_SOLDA, 0x7A221E}, {Mobilia.ESTEIRA_DE_ROLETES, 0xA8AEB2},
				{Mobilia.RELOGIO_DE_PONTO, 0xC4B896}, {Mobilia.EPIS_LARGADOS, 0xD6B028}, {Mobilia.SACO_DE_LIXO_RASGADO, 0x2A2A2C},
				{Mobilia.CASCO_DE_GARRAFA, 0x5C3618}, {Mobilia.COPO_DESCARTAVEL, 0xE8E6E0}, {Mobilia.EMBALAGEM_DE_COMIDA, 0xAA8860},
				{Mobilia.SACOLA_ENGANCHADA, 0xDEDCD2}, {Mobilia.LIXO_ACUMULADO, 0x8C7A60}, {Mobilia.GUARDA_CHUVA, 0x222226},
				{Mobilia.OBJETO_PERDIDO, 0x325AAA}, {Mobilia.GUARDA_SOL, 0xB02C28}, {Mobilia.FOLHA_PRESA, 0xCECCC4},
				// a onda 3 (a frente 3D, 05/11/2026): o comércio, a casa, a obra, a praça e a escola
				{Mobilia.BALCAO_REFRIGERADO, 0xD6D6D0}, {Mobilia.FORNO_DE_PADARIA, 0x38383A}, {Mobilia.MANEQUIM_DESMONTADO, 0xCEC8BE},
				{Mobilia.CEDULAS_ESPALHADAS, 0x609668}, {Mobilia.ARMARIO_AEREO, 0xD6CCB2}, {Mobilia.CADEIRA_DE_FIO, 0xBE322C},
				{Mobilia.REDE_DE_DORMIR, 0xE2D6B4}, {Mobilia.CHURRASQUEIRA, 0x9E523A}, {Mobilia.BAU_DE_BRINQUEDOS, 0x3C64B0},
				{Mobilia.BRINQUEDOS_NO_CHAO, 0xC4342E}, {Mobilia.MESINHA_INFANTIL, 0xA62C28}, {Mobilia.BETONEIRA, 0xD67428},
				{Mobilia.CARRINHO_DE_MAO, 0x9AA0A2}, {Mobilia.MATERIAL_DE_OBRA, 0x928E86}, {Mobilia.BANDEIRINHAS, 0xE4C43C},
				{Mobilia.LENHA_EMPILHADA, 0x5C442E}, {Mobilia.CARRINHO_AMBULANTE, 0xB42E2A}, {Mobilia.ESTANTE_DE_PARTITURA, 0x3E3E40},
				// a onda 4 (a frente 4A, 06 e 10/11/2026): o aeroporto por dentro, a base, a indústria por dentro e a lixeira seletiva
				{Mobilia.CALDEIRAO_BASCULANTE, 0xB4B8BC}, {Mobilia.PLATAFORMA_DE_MANUTENCAO, 0xD4A826}, {Mobilia.CONSOLE_DE_RADAR, 0x3C4440},
				{Mobilia.ESTEIRA_ROLANTE_PLANA, 0x96989E}, {Mobilia.MAQUINA_DE_EMBALAR_MALAS, 0x2E568C}, {Mobilia.GUARDA_VOLUMES, 0x868A8E},
				{Mobilia.TORRE_DE_PERFUMES, 0xEAE8E2}, {Mobilia.EXPOSITOR_DE_REVISTAS, 0x3E4044}, {Mobilia.CABINE_DE_IMIGRACAO, 0x969CA4},
				{Mobilia.MACACO_DE_AVIAO, 0xB88C28}, {Mobilia.MEDIDOR_DE_BAGAGEM, 0x2A5296}, {Mobilia.MOCHILA, 0x28282C},
				{Mobilia.REATOR_DE_AGITACAO, 0xC4C6C4}, {Mobilia.ENSACADEIRA, 0x466884}, {Mobilia.BANCO_DE_BATERIAS, 0x34363C},
				{Mobilia.BANCO_DE_VESTIARIO, 0x808284}, {Mobilia.MIUDOS_DOS_SILOS, 0x96948C}, {Mobilia.LIXEIRA_DE_COLETA_SELETIVA, 0x2C5CB0},
				// a onda 4 (a frente 4S, 12/11/2026): a saúde e a emergência por dentro
				{Mobilia.ARMARIO_DE_PROVAS, 0x6E7276}, {Mobilia.ESPELHO_FALSO, 0x262C34}, {Mobilia.REGUA_DE_ALTURA, 0xE2E2DC},
				{Mobilia.TRIPE_DE_CAMERA, 0x2A2A2E}, {Mobilia.MAQUINA_DE_COSTURA, 0x96A696}, {Mobilia.BANDEJA_DA_CELA, 0xB2B6BA},
				{Mobilia.SUPORTE_DE_EPR, 0xD8B628}, {Mobilia.ABRIGO_DE_MANGUEIRA, 0xA02620}, {Mobilia.MANGUEIRA_ESTENDIDA, 0xD6CCB0},
				{Mobilia.CADEIRA_DE_PRESSAO, 0x245460}, {Mobilia.GELADEIRA_DE_VACINAS, 0xE0E2E0}, {Mobilia.EXPOSITOR_GIRATORIO, 0xC0C0C4},
				{Mobilia.CORRIMAO_DE_PAREDE, 0xCEC4A8}, {Mobilia.PORTA_PRONTUARIOS, 0x3460B0}, {Mobilia.CARRO_DE_MEDICACAO, 0xDCB82C},
				{Mobilia.RESPIRADOR, 0x96BED6}, {Mobilia.CARRINHO_DE_CURATIVO, 0xA8ACB0}, {Mobilia.NEGATOSCOPIO, 0xC4C8CA},
				{Mobilia.APARELHO_DE_RAIO_X, 0xD6CEB6}, {Mobilia.CADEIRA_DE_COLETA, 0x2E6A78}, {Mobilia.CARRO_DE_ANESTESIA, 0xCEC4A8},
				{Mobilia.LAVABO_CIRURGICO, 0x9EA2A6}, {Mobilia.LAVADORA_INDUSTRIAL, 0x8A8E92}, {Mobilia.CAMARA_FRIA_DE_GAVETAS, 0xB0B4B8},
				{Mobilia.BALANCA_ANTROPOMETRICA, 0xE8E8E4}, {Mobilia.CADEIRA_DE_DENTISTA, 0x60B0A6}, {Mobilia.LIXEIRA_DE_PEDAL, 0xF4F4F0},
				// a onda 4 (a frente 4D, 13/11/2026)
				{Mobilia.TRILHO_DE_GANCHOS, 0xB8BCBE}, {Mobilia.EXPOSITOR_DE_PAES, 0xC09060}, {Mobilia.CARRINHO_DE_ASSADEIRAS, 0xBABCBE},
				{Mobilia.LATAS_DE_TINTA, 0xE0DED6}, {Mobilia.BANCADA_DE_INOX, 0xB0B2B2}, {Mobilia.COIFA, 0xA8AAAA}, {Mobilia.MOENDA_DE_CANA, 0x2C5438},
				{Mobilia.ROUPAS_NO_CHAO, 0xA03440}, {Mobilia.PERSIANA, 0xD0C4A2}, {Mobilia.CAIXAS_DE_ARQUIVO, 0x3660A8}, {Mobilia.COFRE_ARROMBADO, 0x284636},
				{Mobilia.FORRO_CAIDO, 0xDED8C8}, {Mobilia.FORRO_PENDURADO, 0xDED8C8}, {Mobilia.COMPUTADOR_NO_CHAO, 0xCEC6B0}, {Mobilia.GAVETA_NO_CHAO, 0x8C6440},
				{Mobilia.CACOS_DE_LOUCA, 0xECEAE4}, {Mobilia.MESA_DE_PINGUE_PONGUE, 0x3C7054}, {Mobilia.CONFESSIONARIO, 0x5C3822},
				{Mobilia.VELARIO, 0x282828}, {Mobilia.FULIGEM_NA_PAREDE, 0x202020}, {Mobilia.PNEU_PINTADO, 0xE6BE24}, {Mobilia.BALANCA_DECIMAL, 0x2C5438},
				{Mobilia.SKATE, 0x285AAA}};
		for (Object[] l : t) {
			CORES.put((Mobilia) l[0], new Color((Integer) l[1]));
		}
	}

	private static Path pasta() throws IOException {
		String e = System.getenv("DEVILSDEN_PREVIAS");
		Path p = e != null ? Path.of(e) : Path.of(System.getProperty("java.io.tmpdir"), "devilsden-previas-decoracao");
		Files.createDirectories(p);
		return p;
	}

	@Test
	void cadaMovelTemCor() {
		for (Mobilia m : Mobilia.values()) {
			assertTrue(CORES.containsKey(m), m + " sem cor na prévia");
		}
	}

	/**
	 * O prédio do tipo com mais móveis entre uns sorteados (o estado alto: a prévia mostra a receita cheia); com 'cara', só os que têm um
	 * cômodo desse ambiente no y dado.
	 */
	private static Predio escolher(Tipo tipo, long semente, Ambiente cara, int y) {
		SplittableRandom r = new SplittableRandom(semente);
		Predio melhor = null;
		int mais = -1;
		for (int k = 0; k < (cara == null ? 12 : 200); k++) {
			Predio p = InterioresTest.predio(tipo, r);
			p = new Predio(p.tipo(), p.x0(), p.z0(), p.x1(), p.z1(), p.andares(), p.piso(), p.estilo(), p.frente(), 0.75 + 0.2 * r.nextDouble(),
					p.semente());
			Volume v = Arquiteto.projetar(p, List.of());
			if (cara != null) {
				List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
				Ambiente[] amb = Interiores.ambientes(p, comodos);
				boolean tem = false;
				for (int c = 0; c < amb.length; c++) {
					tem |= amb[c] == cara && (y < 0 || comodos.get(c).y == y);
				}
				if (!tem) {
					continue;
				}
			}
			int n = 0;
			for (Interiores.Movel m : Interiores.de(p, v)) {
				n += y < 0 || m.y() - p.piso() == y ? 1 : 0;
			}
			if (n > mais) {
				mais = n;
				melhor = p;
			}
		}
		return melhor;
	}

	@Test
	void asPlantasBaixasDeCadaAmbiente() throws IOException {
		Object[][] casos = {{"mercado", Tipo.MERCADO, 1}, {"farmacia", Tipo.FARMACIA, 1}, {"vendinha", Tipo.LOJA, 1}, {"conveniencia", Tipo.CONVENIENCIA, 1},
				{"hospital_terreo", Tipo.HOSPITAL, 1}, {"hospital_quartos", Tipo.HOSPITAL, 5}, {"escritorio", Tipo.TORRE, 5}, {"parque", Tipo.PARQUE, 1},
				{"praca", Tipo.PRACA, 1},
				// a 2ª leva (a loja pela cara; o shopping no térreo e no último andar)
				{"loja_roupa", Tipo.LOJA, 1, Ambiente.LOJA_DE_ROUPA}, {"loja_bar", Tipo.LOJA, 1, Ambiente.BAR},
				{"loja_restaurante", Tipo.LOJA, 1, Ambiente.RESTAURANTE}, {"loja_lanchonete", Tipo.LOJA, 1, Ambiente.LANCHONETE},
				{"shopping_terreo", Tipo.SHOPPING, 1}, {"shopping_alimentacao", Tipo.SHOPPING, -1, Ambiente.PRACA_DE_ALIMENTACAO},
				{"escola", Tipo.ESCOLA, 1}, {"igreja", Tipo.IGREJA, 1}, {"casa", Tipo.CASA, 1}, {"sobrado_cima", Tipo.SOBRADO, 5},
				{"edificio", Tipo.EDIFICIO, 5},
				// a 3ª leva: a delegacia (com a cela de grade) e os bombeiros
				{"delegacia", Tipo.DELEGACIA, 1}, {"bombeiros", Tipo.BOMBEIROS, 1},
				// a 4ª leva: o posto (a conveniência e a oficina), as caras novas da loja, o estoque do mercado
				{"posto", Tipo.POSTO, 1, Ambiente.OFICINA}, {"loja_lavanderia", Tipo.LOJA, 1, Ambiente.LAVANDERIA},
				{"loja_cabeleireiro", Tipo.LOJA, 1, Ambiente.CABELEIREIRO}, {"casa_sobrado", Tipo.SOBRADO, 1, Ambiente.BANHEIRO},
				// o comércio (16/10/2026): a agência do banco, a oficina mecânica e a feira
				{"banco", Tipo.BANCO, 1, Ambiente.AGENCIA}, {"oficina_mecanica", Tipo.OFICINA, 1, Ambiente.MECANICA}, {"feira", Tipo.FEIRA, 1}};
		Path saida = pasta();
		int feitas = 0;
		for (Object[] caso : casos) {
			int y = (Integer) caso[2];
			Predio p = escolher((Tipo) caso[1], 4242 + feitas, caso.length > 3 ? (Ambiente) caso[3] : null, y);
			if (p == null) {
				System.out.println("[PreviaDosInterioresTest] nenhum prédio com " + caso[0]);
				continue;
			}
			Volume v = Arquiteto.projetar(p, List.of());
			if (y < 0) {
				// o y do cômodo da cara (a praça de alimentação: o andar dela)
				List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
				Ambiente[] amb = Interiores.ambientes(p, comodos);
				for (int c = 0; c < amb.length; c++) {
					if (amb[c] == caso[3]) {
						y = comodos.get(c).y;
					}
				}
			}
			List<Interiores.Movel> moveis = new ArrayList<>();
			for (Interiores.Movel m : Interiores.de(p, v)) {
				if (m.y() - p.piso() == y) {
					moveis.add(m);
				}
			}
			ImageIO.write(desenhar(p, v, y, moveis, (String) caso[0]), "png", saida.resolve("decoracao_" + caso[0] + ".png").toFile());
			feitas++;
		}
		System.out.println("[PreviaDosInterioresTest] " + feitas + " plantas em " + saida);
	}

	private static BufferedImage desenhar(Predio p, Volume v, int y, List<Interiores.Movel> moveis, String titulo) {
		boolean aoAr = Ambiente.doTipo(p.tipo()) == Ambiente.PRACA;
		return desenhar(v, y, moveis, titulo + " (" + p.tipo() + ", y " + y + ", estado " + String.format("%.2f", p.estado()) + ")", aoAr, p.x0(),
				p.z0());
	}

	/**
	 * O AEROPORTO POR DENTRO (a parte 3, a 1D, 18/10/2026): o térreo do terminal (o saguão com o check-in, a restituição, a revista) e o andar
	 * de cima (a espera), um hangar e a cabine da torre, nos tamanhos do InterioresDoAeroportoTest.
	 */
	@Test
	void oAeroportoPorDentro() throws IOException {
		Path saida = pasta();
		SplittableRandom r = new SplittableRandom(4243);
		Predio terminal = null;
		for (int k = 0; k < 20 && terminal == null; k++) {
			Predio p = InterioresDoAeroportoTest.terminal(r);
			terminal = p.andares() >= 3 || k == 19 ? p : null;
		}
		Predio[] predios = {terminal, terminal, InterioresDoAeroportoTest.hangar(new SplittableRandom(4244)), InterioresDoAeroportoTest.torre(r)};
		String[] nomes = {"terminal_terreo", "terminal_espera", "hangar", "torre"};
		for (int k = 0; k < predios.length; k++) {
			Predio p = predios[k];
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodos.Comodo> comodos = Interiores.comodos(p, v);
			int y = k == 1 ? 5 : 1;
			if (k == 3) {
				for (Comodos.Comodo c : comodos) {
					y = Math.max(y, c.y);
				}
			}
			List<Interiores.Movel> moveis = new ArrayList<>();
			for (Interiores.Movel m : Interiores.de(p, v)) {
				if (m.y() - p.piso() == y) {
					moveis.add(m);
				}
			}
			ImageIO.write(desenhar(p, v, y, moveis, nomes[k]), "png", saida.resolve("decoracao_" + nomes[k] + ".png").toFile());
		}
		System.out.println("[PreviaDosInterioresTest] o aeroporto em " + saida);
	}

	/** A INDÚSTRIA (a 3ª leva): a entrada (o escritório e o refeitório) e um galpão de cada tipo de lote, no quadro da obra. */
	@Test
	void osInterioresDaIndustria() throws IOException {
		Path saida = pasta();
		Object[][] casos = {{"industria_entrada", null}, {"industria_armazem", com.devilsden.ruinas.industria.Industrias.TipoDePlanta.ARMAZEM},
				{"industria_metalurgica", com.devilsden.ruinas.industria.Industrias.TipoDePlanta.METALURGICA},
				// a 4ª leva: os galpões que antes ficavam vazios (o telhado com os buracos)
				{"industria_quimica", com.devilsden.ruinas.industria.Industrias.TipoDePlanta.QUIMICA},
				{"industria_silos", com.devilsden.ruinas.industria.Industrias.TipoDePlanta.SILOS}};
		for (Object[] caso : casos) {
			com.devilsden.ruinas.industria.Industrias.TipoDePlanta t = (com.devilsden.ruinas.industria.Industrias.TipoDePlanta) caso[1];
			com.devilsden.ruinas.industria.Obra.Pronta o = t == null
					? com.devilsden.ruinas.industria.Desenhos.entrada(150, 50, 75, 1, 4242, 0.85).obra()
					: com.devilsden.ruinas.industria.Desenhos.planta(t, 90, 80, 4242, 0.85).obra();
			InterioresDaIndustria.DeQue de = t == null ? InterioresDaIndustria.DeQue.ENTRADA : InterioresDaIndustria.deQue(t);
			Volume v = InterioresDaIndustria.volume(o);
			List<Interiores.Movel> todos = InterioresDaIndustria.local(o, de, 4242, 0.85);
			List<Interiores.Movel> moveis = new ArrayList<>();
			for (Interiores.Movel m : todos) {
				if (m.y() == 1) {
					moveis.add(m);
				}
			}
			ImageIO.write(desenhar(v, 1, moveis, caso[0] + " (y 1)", false, 0, 0), "png", saida.resolve("decoracao_" + caso[0] + ".png").toFile());
		}
	}

	private static BufferedImage desenhar(Volume v, int y, List<Interiores.Movel> moveis, String titulo, boolean aoAr, int ox, int oz) {
		int legenda = 230;
		BufferedImage img = new BufferedImage(v.largura * E + legenda + 20, Math.max(v.profundidade * E + 40, 400), BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setColor(new Color(0x2A2A2A));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		List<Comodos.Comodo> comodos = aoAr ? Comodos.aoAr(v) : Comodos.de(v);
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				Peca aqui = v.em(x, y, z);
				Peca baixo = v.em(x, y - 1, z);
				Color c;
				if (aqui.escada()) {
					c = new Color(0xB04040);
				} else if (aqui == Peca.VIDRO_X || aqui == Peca.VIDRO_Z || aqui == Peca.VIDRO_QUEBRADO_X || aqui == Peca.VIDRO_QUEBRADO_Z
						|| aqui == Peca.VIDRO_FUME) {
					c = new Color(0x7AA8C8);
				} else if (aqui == Peca.TRONCO) {
					c = new Color(0x4A3A2A);
				} else if (aqui.solida()) {
					c = aqui == Peca.ENTULHO || aqui == Peca.ENTULHO_LAJE ? new Color(0x7A6A5A) : new Color(0x505050);
				} else if (baixo == Peca.CHAO) {
					c = new Color(0x8A7A50);
				} else if (baixo.solida()) {
					c = new Color(0xD8CCB0);
				} else {
					c = new Color(0x1A1A1A);
				}
				g.setColor(c);
				g.fillRect(x * E, z * E, E, E);
			}
		}
		for (Comodos.Comodo c : comodos) {
			if (c.y != y) {
				continue;
			}
			for (int i : c.celulas) {
				if (c.entrada[i]) {
					g.setColor(new Color(0x60C060));
					g.fillRect((i % c.largura) * E + E / 2 - 2, (i / c.largura) * E + E / 2 - 2, 4, 4);
				}
			}
		}
		Map<Mobilia, Integer> conta = new TreeMap<>();
		g.setStroke(new BasicStroke(2));
		for (Interiores.Movel m : moveis) {
			int x = (m.x() - ox) * E;
			int z = (m.z() - oz) * E;
			g.setColor(CORES.get(m.mobilia()));
			g.fillRect(x + 2, z + 2, E - 4, E - 4);
			g.setColor(Color.BLACK);
			int cx = x + E / 2;
			int cz = z + E / 2;
			g.drawLine(cx, cz, cx + Comodos.DX[m.rumo()] * (E / 2 - 1), cz + Comodos.DZ[m.rumo()] * (E / 2 - 1));
			if (m.estado() == Mobilia.Estado.TOMBADO) {
				g.setColor(new Color(0xFF3030));
				g.drawLine(x + 3, z + 3, x + E - 3, z + E - 3);
				g.drawLine(x + E - 3, z + 3, x + 3, z + E - 3);
			}
			conta.merge(m.mobilia(), 1, Integer::sum);
		}
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		int lx = v.largura * E + 12;
		int ly = 16;
		g.setColor(Color.WHITE);
		g.drawString(titulo, lx, ly);
		ly += 18;
		for (Map.Entry<Mobilia, Integer> e : conta.entrySet()) {
			g.setColor(CORES.get(e.getKey()));
			g.fillRect(lx, ly - 10, 12, 12);
			g.setColor(Color.WHITE);
			g.drawString(e.getKey().id() + " x" + e.getValue(), lx + 18, ly);
			ly += 16;
		}
		g.dispose();
		return img;
	}

	/** O LIXO NAS RUAS (a 2ª leva), visto de cima: a rua da vila e a avenida, a pista escura, a calçada clara, o canteiro e os montes. */
	@Test
	void oLixoDasCalcadas() throws IOException {
		int comprimento = 96;
		BufferedImage img = new BufferedImage(comprimento * 8 + 240, 2 * 20 * 8 + 30, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(new Color(0x2A2A2A));
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		Map<Mobilia, Integer> conta = new TreeMap<>();
		int linha = 0;
		for (com.devilsden.ruinas.povoado.Povoados.Via via : new com.devilsden.ruinas.povoado.Povoados.Via[] {
				com.devilsden.ruinas.povoado.Povoados.Via.RUA, com.devilsden.ruinas.povoado.Povoados.Via.AVENIDA}) {
			com.devilsden.ruinas.povoado.Povoados.Trecho t = new com.devilsden.ruinas.povoado.Povoados.Trecho(null, null, 7,
					new double[] {-500, 500}, new double[] {0.5, 0.5}, new double[] {0, 1000}, via);
			java.util.Set<Long> lixo = new java.util.HashSet<>();
			Map<Long, Mobilia> qual = new java.util.HashMap<>();
			for (int cx = 0; cx < comprimento; cx += 16) {
				for (int cz : new int[] {-16, 0}) {
					for (LixoNasRuas.Lixo l : LixoNasRuas.doChunk(List.of(t), cx, cz)) {
						qual.put(((long) l.x() << 32) ^ (l.z() & 0xFFFFFFFFL), l.mobilia());
						conta.merge(l.mobilia(), 1, Integer::sum);
					}
				}
			}
			for (int x = 0; x < comprimento; x++) {
				for (int z = -9; z <= 9; z++) {
					com.devilsden.ruinas.estrada.Leito l = com.devilsden.ruinas.estrada.Leito.em(List.of(t), x, z);
					Color c = l == null ? new Color(0x6A5A40) : switch (l.faixa()) {
						case PISTA -> new Color(0x303034);
						case CALCADA -> new Color(0xB8B0A0);
						case CANTEIRO -> new Color(0x8A8070);
						default -> new Color(0x6A5A40);
					};
					int px = x * 8;
					int pz = linha * 20 * 8 + (z + 9) * 8 + 10;
					g.setColor(c);
					g.fillRect(px, pz, 8, 8);
					Mobilia m = qual.get(((long) x << 32) ^ (z & 0xFFFFFFFFL));
					if (m != null) {
						g.setColor(CORES.get(m));
						g.fillRect(px + 1, pz + 1, 6, 6);
					}
				}
			}
			linha++;
		}
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
		int ly = 20;
		for (Map.Entry<Mobilia, Integer> e : conta.entrySet()) {
			g.setColor(CORES.get(e.getKey()));
			g.fillRect(comprimento * 8 + 12, ly - 10, 12, 12);
			g.setColor(Color.WHITE);
			g.drawString(e.getKey().id() + " x" + e.getValue(), comprimento * 8 + 30, ly);
			ly += 16;
		}
		g.dispose();
		ImageIO.write(img, "png", pasta().resolve("decoracao_lixo_nas_ruas.png").toFile());
	}
}
