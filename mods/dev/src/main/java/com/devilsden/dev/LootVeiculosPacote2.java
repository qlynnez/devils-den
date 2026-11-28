package com.devilsden.dev;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.BlocosCarros;
import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Pegada;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.carros.loot.AbrirVeiculo;
import com.devilsden.carros.loot.Compartimento;
import com.devilsden.carros.loot.CompartimentosDoVeiculo;
import com.devilsden.carros.loot.LootDoVeiculo;
import com.devilsden.carros.loot.MiudosQueGuardam;
import com.devilsden.ruinas.loot.Vasculhar;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Os subcomandos do PACOTE 2 da L2 em {@code /dd loot veiculos} (a Alpha jogável, 20/11/2026; a lista em
 * docs/design/estudos/alpha-jogavel/lista-l2.md, a seção 3). SÓ a L2 escreve aqui (a família dev-l2; registrados no ComandosLootVeiculos).
 *
 * <pre>
 * /dd loot veiculos vitrine2 X Y Z [cheia]   os tipos do pacote 2 (o avião por seção, os trens, os contêineres, as máquinas, as peças; as
 *                                            variações dos acessórios e alguns dos fora) em grade: 8 colunas de 16 blocos em x, linhas de
 *                                            28 em z; de frente para o sul; a seção de avião com o fundo no chão; "cheia": todo com a tabela
 * /dd loot veiculos provar2 X Y Z NOME       cada um da vitrine2 por trás e pela frente (a seção de avião: por baixo e por cima do piso),
 *                                            como o clique; saida/NOME/vitrine2.json
 * /dd loot veiculos aviao RAIO NOME [cheio]  as seções dos aviões dos chunks carregados a até RAIO chunks (o /dd aviao vitrine as põe): até 16
 *                                            células de cada uma, cada célula clicada no meio pelo caminho do jogo (o pedaço acha a seção
 *                                            DONA: o acharMestre), o compartimento da dona; e uma tela aberta por seção e compartimento;
 *                                            "cheio": todo compartimento com a tabela antes; saida/NOME/aviao.json
 * /dd loot veiculos miudos X Y Z NOME        os 20 miúdos do Carros, 40 de cada na forma 0 (uma fila por miúdo, de 2 em 2 blocos em z) e um
 *                                            em cada forma vazia: o 1º clique (os itens, a forma depois, a marca), o 2º (nada), o da forma
 *                                            vazia (nada); saida/NOME/miudos.json
 * </pre>
 */
final class LootVeiculosPacote2 {
	/** A grade da vitrine2: as colunas, o passo em x e o passo em z (o maior: a locomotiva, 19 blocos). */
	static final int COLUNAS = 8;
	static final int PASSO_X = 16;
	static final int PASSO_Z = 28;
	/** Quantos de cada miúdo na amostra. */
	static final int AMOSTRA = 40;

	private LootVeiculosPacote2() {
	}

	/** A vitrine do pacote 2: um de cada tipo com um dentro, as variações dos acessórios e alguns dos fora. */
	static List<ComandosLootVeiculos.Item> itens() {
		List<ComandosLootVeiculos.Item> l = new ArrayList<>();
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JM_NARIZ, TipoDeCarro.AVIAO_JM_TONEL_A, TipoDeCarro.AVIAO_JM_TONEL_ASA,
				TipoDeCarro.AVIAO_JM_CAUDA, TipoDeCarro.AVIAO_JR_TONEL_B, TipoDeCarro.AVIAO_JL_NARIZ, TipoDeCarro.AVIAO_JL_CAUDA,
				TipoDeCarro.AVIAO_TR_NARIZ, TipoDeCarro.AVIAO_TR_TONEL_A, TipoDeCarro.AVIAO_TR_CAUDA, TipoDeCarro.AVIAO_TT_CABINE,
				TipoDeCarro.AVIAO_BM_CABINE}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome()));
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JM_ASA_INT, TipoDeCarro.AVIAO_JM_MOTOR, TipoDeCarro.AVIAO_TT_CAUDA}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome() + " (fora)"));
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.LOCOMOTIVA, TipoDeCarro.VAGAO_FECHADO, TipoDeCarro.VAGAO_DO_METRO,
				TipoDeCarro.CONTEINER_20, TipoDeCarro.CONTEINER_40}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome()));
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.VAGAO_TANQUE, TipoDeCarro.GONDOLA}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome() + " (fora)"));
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.CARRO_FORTE, TipoDeCarro.CAMINHAO_DE_LIXO, TipoDeCarro.AMBULANCIA_DE_CAIXA,
				TipoDeCarro.AUTO_ESCADA, TipoDeCarro.AUTO_RESGATE, TipoDeCarro.CCI_DO_AEROPORTO, TipoDeCarro.PICAPE_DE_COMANDO, TipoDeCarro.HATCH_SEM_TETO,
				TipoDeCarro.SEDA_SEM_TETO, TipoDeCarro.ONIBUS_ARTICULADO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS, TipoDeCarro.ONIBUS_ARTICULADO_MEIO,
				TipoDeCarro.AUTO_DE_LINHA_DO_METRO,
				TipoDeCarro.AUTO_DE_LINHA, TipoDeCarro.REACH_STACKER, TipoDeCarro.ESCAVADEIRA_HIDRAULICA, TipoDeCarro.ESCADA_DE_EMBARQUE,
				TipoDeCarro.REBOCADOR_DE_AVIOES, TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA, TipoDeCarro.PERFURATRIZ, TipoDeCarro.PA_CARREGADEIRA}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome()));
		}
		// as variações: o acessório que põe (ou abre) o compartimento
		l.add(item(TipoDeCarro.CARRO_FORTE, "lateral_rasgada", "carro_forte com a lateral rasgada (o cofre aberto: vazio)"));
		l.add(item(TipoDeCarro.AMBULANCIA_DE_CAIXA, "folhas_abertas", "ambulancia_de_caixa com as folhas abertas (vazia)"));
		l.add(item(TipoDeCarro.PICAPE_DE_COMANDO, "caixa", "picape_de_comando com a caixa de ferramentas"));
		l.add(item(TipoDeCarro.AUTO_DE_LINHA_DO_METRO, "caixas", "auto_de_linha_do_metro com as caixas"));
		l.add(item(TipoDeCarro.TRATOR_DE_BAGAGEM, "cabine", "trator_de_bagagem com a cabine"));
		l.add(item(TipoDeCarro.CARRETA_DE_BAGAGEM, "malas_meio", "carreta_de_bagagem com as malas"));
		l.add(item(TipoDeCarro.ESTEIRA_DE_PORAO, "malas_2", "esteira_de_porao com as malas"));
		l.add(item(TipoDeCarro.CARRETA_DE_CONTEINER, "conteiner", "carreta_de_conteiner com o contêiner"));
		l.add(item(TipoDeCarro.CARRETA_DE_CONTEINER, "pallet", "carreta_de_conteiner com o pallet"));
		l.add(item(TipoDeCarro.PALETEIRA, "caixas", "paleteira com as caixas"));
		l.add(item(TipoDeCarro.MOTO_DA_POLICIA, "bauleto", "moto_da_policia com o bauleto"));
		l.add(item(TipoDeCarro.MOTO_DA_POLICIA, "alforje_d", "moto_da_policia com o alforje"));
		l.add(item(TipoDeCarro.BICICLETA_DEPENADA, "caixa", "bicicleta_depenada com a caixa de entrega"));
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.PECA_CONTEINER, TipoDeCarro.PECA_METADE_TRASEIRA, TipoDeCarro.PECA_METADE_DIANTEIRA,
				TipoDeCarro.PECA_SHELTER}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome()));
		}
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.TRATOR_DE_BAGAGEM, TipoDeCarro.EMPILHADEIRA, TipoDeCarro.GERADOR_DE_SOLO,
				TipoDeCarro.CARROCA_DE_CATADOR, TipoDeCarro.PECA_POLTRONAS}) {
			l.add(new ComandosLootVeiculos.Item(t, 0, t.nome() + " (fora)"));
		}
		return l;
	}

	private static ComandosLootVeiculos.Item item(TipoDeCarro t, String acessorio, String nome) {
		return new ComandosLootVeiculos.Item(t, t.bit(acessorio), nome);
	}

	/** O meio do item k da vitrine2 de 'origem' (a grade). */
	static double[] meio(int k, BlockPos origem) {
		return new double[] {origem.getX() + PASSO_X * (k % COLUNAS) + 0.5, origem.getZ() + PASSO_Z * (k / COLUNAS) + 0.5};
	}

	/** O veículo do item k: de frente para o sul; a seção de avião com o fundo das caixas no chão (o chão dela é o eixo da fuselagem). */
	static Carro carro(ComandosLootVeiculos.Item it, int k, BlockPos origem) {
		double[] m = meio(k, origem);
		double chao = origem.getY();
		int[][] caixas = it.tipo().caixasDoAviao();
		if (it.tipo().aviao() && caixas != null) {
			int fundo = 0;
			for (int[] cx : caixas) {
				if (cx.length == 6) {
					fundo = Math.min(fundo, cx[1]);
				}
			}
			chao -= fundo / 16.0;
		}
		return new Carro(it.tipo(), m[0], m[1], chao, 0, 0, 0, Postura.Apoio.CHAO, 0x8E8F86, -1, 1, 0, 0, -1, -1, 0, it.extras(), 0, 2000L + k);
	}

	static int vitrine(CommandContext<CommandSourceStack> ctx, boolean cheia) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos origem = BlockPosArgument.getBlockPos(ctx, "origem");
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<ComandosLootVeiculos.Item> l = itens();
		int com = 0;
		for (int k = 0; k < l.size(); k++) {
			Carro c = carro(l.get(k), k, origem);
			int cx = (int) Math.floor(c.x());
			int cz = (int) Math.floor(c.z());
			int mx = PASSO_X / 2 - 1;
			int mz = PASSO_Z / 2 - 1;
			// a vitrine de antes no mesmo lugar sai sem derramar (o Clearable antes do ar)
			for (int x = cx - mx; x <= cx + mx; x++) {
				for (int z = cz - mz; z <= cz + mz; z++) {
					for (int y = origem.getY() - 1; y < origem.getY() + 14; y++) {
						if (level.getBlockEntity(pos.set(x, y, z)) instanceof CarroBlockEntity velho) {
							velho.clearContent();
						}
					}
				}
			}
			for (int x = cx - mx; x <= cx + mx; x++) {
				for (int z = cz - mz; z <= cz + mz; z++) {
					for (int y = origem.getY(); y < origem.getY() + 14; y++) {
						level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
					level.setBlock(pos.set(x, origem.getY() - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
				}
			}
			for (int chx = Math.floorDiv(cx - mx, 16); chx <= Math.floorDiv(cx + mx, 16); chx++) {
				for (int chz = Math.floorDiv(cz - mz, 16); chz <= Math.floorDiv(cz + mz, 16); chz++) {
					Estacionar.colocar(level, c, Mecanismo.REPOUSO, chx * 16, chz * 16, pos, null);
				}
			}
			CarroBlockEntity be = ComandosLootVeiculos.fichaDe(level, c);
			if (be != null && cheia) {
				be.planejarLoot(level.getSeed(), true);
			}
			com += be != null ? 1 : 0;
		}
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos vitrine2: %d itens (%d com a ficha) de (%d, %d, %d), %d colunas de %d em x e linhas de %d em z%s",
				l.size(), com, origem.getX(), origem.getY(), origem.getZ(), COLUNAS, PASSO_X, PASSO_Z, cheia ? ", cheia" : "");
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return com;
	}

	/** Os pontos do clique no modelo (blocos): a seção de avião por baixo e por cima do piso; os outros por trás e pela frente. */
	static Map<String, double[]> pontos(TipoDeCarro t) {
		Map<String, double[]> p = new LinkedHashMap<>();
		double meio = t.comprimento / 32.0;
		if (t.aviao()) {
			p.put("baixo", new double[] {0.4, -1.0, 0});
			p.put("cima", new double[] {0.4, 0.5, 0});
		} else {
			p.put("tras", new double[] {0, ComandosLootVeiculos.ALTURA_DO_CLIQUE, meio + 0.1});
			p.put("frente", new double[] {t.largura / 32.0 + 0.1, ComandosLootVeiculos.ALTURA_DO_CLIQUE, -meio + 0.4});
		}
		return p;
	}

	static int provar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos origem = BlockPosArgument.getBlockPos(ctx, "origem");
		String nome = StringArgumentType.getString(ctx, "nome");
		List<ComandosLootVeiculos.Item> l = itens();
		List<Map<String, Object>> linhas = new ArrayList<>();
		int abertos = 0;
		for (int k = 0; k < l.size(); k++) {
			Carro posto = carro(l.get(k), k, origem);
			CarroBlockEntity be = ComandosLootVeiculos.fichaDe(level, posto);
			for (Map.Entry<String, double[]> e : pontos(posto.tipo()).entrySet()) {
				Map<String, Object> m = new LinkedHashMap<>();
				m.put("indice", k);
				m.put("veiculo", l.get(k).nome());
				m.put("lado", e.getKey());
				if (be == null) {
					m.put("erro", "sem a ficha");
					linhas.add(m);
					continue;
				}
				Carro c = be.carro();
				double[] q = e.getValue();
				double[] w = CompartimentosDoVeiculo.noMundo(c, q[0], q[1], q[2]);
				Vec3 ponto = new Vec3(w[0], w[1], w[2]);
				m.put("y_no_modelo_px", CompartimentosDoVeiculo.yDoClique(c, ponto.x, ponto.y, ponto.z));
				m.put("porta_aberta_antes", be.portaAberta());
				Compartimento k0 = CompartimentosDoVeiculo.doClique(c, ponto.x, ponto.y, ponto.z);
				LootDoVeiculo.Guarda antes = k0 == null || be.loot() == null ? null : be.loot().guarda(k0.nome());
				m.put("tabela_no_plano", antes == null || antes.tabela() == null ? "vazio" : antes.tabela().toString());
				// o jogador 1,2 bloco para fora: atrás do ponto (o de trás) ou do lado do veículo (os outros)
				double[] o = q[0] == 0 ? CompartimentosDoVeiculo.noMundo(c, 0, 0, q[2] + 1.2)
						: CompartimentosDoVeiculo.noMundo(c, c.tipo().largura / 32.0 + 1.2, 0, q[2]);
				ComandosLootVeiculos.olhar(jogador, level, new Vec3(o[0], origem.getY(), o[2]), ponto);
				InteractionResult r = AbrirVeiculo.usar(level, be.getBlockPos(), jogador, ponto);
				m.put("resultado", r.toString());
				ComandosLootVeiculos.descreverTela(jogador, m);
				m.put("porta_aberta_depois", be.portaAberta());
				abertos += r == InteractionResult.CONSUME ? 1 : 0;
				jogador.closeContainer();
				linhas.add(m);
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("origem", List.of(origem.getX(), origem.getY(), origem.getZ()));
		json.put("abertos", abertos);
		json.put("cliques", linhas);
		ComandosLootVeiculos.gravar(ctx, nome, "vitrine2.json", json);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos provar2: %d cliques, %d abriram (saida/%s/vitrine2.json)", linhas.size(), abertos, nome);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return abertos;
	}

	// ------------------------------------------------------------------------------------ o avião do mundo, por seção

	/**
	 * As seções dos aviões dos chunks carregados: até 16 células de cada uma (as da coluna do meio e as das pontas), cada uma clicada no meio
	 * pelo caminho do jogo (ParteDoCarro.mestreDe: o pedaço acha a seção DONA), o compartimento da dona; e uma tela aberta por tipo de seção
	 * e compartimento (o AbrirVeiculo.usar com o bloco da dona, como o use do pedaço).
	 */
	static int aviao(CommandContext<CommandSourceStack> ctx, boolean cheio) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		int cx0 = jogador.chunkPosition().x;
		int cz0 = jogador.chunkPosition().z;
		List<CarroBlockEntity> secoes = new ArrayList<>();
		for (int cx = cx0 - raio; cx <= cx0 + raio; cx++) {
			for (int cz = cz0 - raio; cz <= cz0 + raio; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				for (BlockEntity b : chunk.getBlockEntities().values()) {
					if (b instanceof CarroBlockEntity be && be.tipo().aviao()) {
						secoes.add(be);
					}
				}
			}
		}
		if (cheio) {
			for (CarroBlockEntity be : secoes) {
				be.planejarLoot(level.getSeed(), true);
			}
		}
		// por tipo de seção: as células clicadas, as da própria seção, as da vizinha (a dona), sem dono, e o compartimento de cada clique
		Map<String, Map<String, Integer>> porSecao = new TreeMap<>();
		Map<String, Map<String, Object>> telas = new TreeMap<>();
		int celulas = 0;
		int daVizinha = 0;
		for (CarroBlockEntity be : secoes) {
			Carro c = be.carro();
			List<Pegada.Celula> cs = Pegada.celulas(c);
			int passo = Math.max(1, cs.size() / 16);
			for (int i = 0; i < cs.size(); i += passo) {
				Pegada.Celula cel = cs.get(i);
				BlockPos p = new BlockPos(cel.x(), cel.y(), cel.z());
				Map<String, Integer> t = porSecao.computeIfAbsent(c.tipo().nome(), x -> new TreeMap<>());
				celulas++;
				BlockPos dono = ParteDoCarro.mestreDe(level, p);
				if (dono == null || !(level.getBlockEntity(dono) instanceof CarroBlockEntity bd)) {
					t.merge("sem_dono", 1, Integer::sum);
					continue;
				}
				boolean propria = dono.equals(be.getBlockPos());
				daVizinha += propria ? 0 : 1;
				t.merge(propria ? "da_propria" : "da_vizinha", 1, Integer::sum);
				Vec3 centro = Vec3.atCenterOf(p);
				Compartimento k = CompartimentosDoVeiculo.doClique(bd.carro(), centro.x, centro.y, centro.z);
				String chave = (propria ? "" : "na " + bd.tipo().nome() + ": ") + (k == null ? "nada" : k.nome());
				t.merge(chave, 1, Integer::sum);
				// a tela: a 1ª de cada tipo de seção dona e compartimento
				String daTela = bd.tipo().nome() + " " + (k == null ? "nada" : k.nome());
				if (k != null && !telas.containsKey(daTela)) {
					ComandosLootVeiculos.olhar(jogador, level, new Vec3(centro.x + 1.5, centro.y - 1, centro.z), centro);
					InteractionResult r = AbrirVeiculo.usar(level, dono, jogador, centro);
					Map<String, Object> m = new LinkedHashMap<>();
					m.put("celula", List.of(p.getX(), p.getY(), p.getZ()));
					m.put("secao_clicada", c.tipo().nome());
					m.put("secao_dona", bd.tipo().nome());
					m.put("y_no_modelo_px", CompartimentosDoVeiculo.yDoClique(bd.carro(), centro.x, centro.y, centro.z));
					m.put("resultado", r.toString());
					ComandosLootVeiculos.descreverTela(jogador, m);
					jogador.closeContainer();
					telas.put(daTela, m);
				}
			}
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("centro_do_chunk", List.of(cx0, cz0));
		json.put("secoes", secoes.size());
		json.put("celulas_clicadas", celulas);
		json.put("celulas_da_vizinha", daVizinha);
		json.put("por_secao", porSecao);
		json.put("telas", telas);
		ComandosLootVeiculos.gravar(ctx, nome, "aviao.json", json);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos aviao: %d seções, %d células clicadas (%d caíram na seção vizinha, a dona), %d telas (saida/%s/aviao.json)",
				secoes.size(), celulas, daVizinha, telas.size(), nome);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return telas.size();
	}

	// ------------------------------------------------------------------------------------ os miúdos

	/** Os 20 miúdos do Carros, na ordem do registro. */
	static List<BlocoMiudo> miudos() {
		return List.of(BlocosCarros.MALA, BlocosCarros.CHAPA_RETORCIDA, BlocosCarros.MALA_DE_BORDO, BlocosCarros.MALA_GRANDE, BlocosCarros.BOLSA_DE_VIAGEM,
				BlocosCarros.CARRINHO_DE_BORDO, BlocosCarros.DESENCARCERADOR, BlocosCarros.BOLSA_DE_RESGATE, BlocosCarros.CEDULAS, BlocosCarros.MALOTE,
				BlocosCarros.LUMINOSO_DE_TAXI, BlocosCarros.PECA_DE_BICICLETA, BlocosCarros.CAIXA_DE_ISOPOR, BlocosCarros.CALCO_DE_RODA,
				BlocosCarros.ROLO_DE_MANGUEIRA, BlocosCarros.CILINDRO_DE_AR, BlocosCarros.CARRINHO_ENTERRADO, BlocosCarros.MALA_DE_BORDO_RACHADA,
				BlocosCarros.MALA_GRANDE_RACHADA, BlocosCarros.ESTOJO_DE_VIOLAO);
	}

	/** O clique do jogador no miúdo (o use do bloco, como o jogo chama); devolve os itens que caíram (e os tira do chão). */
	static int clicar(ServerLevel level, ServerPlayer jogador, BlockPos p) {
		AABB caixa = new AABB(p).inflate(1.5);
		int antes = ComandosLootVeiculos.contarItens(level, caixa);
		BlockState estado = level.getBlockState(p);
		estado.use(level, jogador, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p).add(0, 0.45, 0), Direction.UP, p, false));
		int caiu = ComandosLootVeiculos.contarItens(level, caixa) - antes;
		for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, caixa)) {
			e.discard();
		}
		return caiu;
	}

	static int miudos(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos origem = BlockPosArgument.getBlockPos(ctx, "origem");
		String nome = StringArgumentType.getString(ctx, "nome");
		List<BlocoMiudo> l = miudos();
		Map<String, Object> porMiudo = new LinkedHashMap<>();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int guardam = 0;
		for (int i = 0; i < l.size(); i++) {
			BlocoMiudo b = l.get(i);
			String n = BuiltInRegistries.BLOCK.getKey(b).getPath();
			MiudosQueGuardam.Regra regra = b.regra();
			int z = origem.getZ() + 2 * i;
			// a fila: o chão de pedra, o ar em cima, os 40 na forma 0 e, depois de um vão, um em cada forma vazia
			for (int x = origem.getX() - 1; x <= origem.getX() + AMOSTRA + 10; x++) {
				for (int y = origem.getY(); y < origem.getY() + 3; y++) {
					level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				}
				level.setBlock(pos.set(x, origem.getY() - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), Block.UPDATE_ALL);
			}
			ComandosLootVeiculos.olhar(jogador, level, new Vec3(origem.getX() + AMOSTRA / 2.0, origem.getY(), z - 1.5),
					new Vec3(origem.getX() + AMOSTRA / 2.0, origem.getY(), z + 0.5));
			int achou = 0;
			int itens = 0;
			int segundo = 0;
			int marcados = 0;
			Map<Integer, Integer> formasDepois = new TreeMap<>();
			for (int k = 0; k < AMOSTRA; k++) {
				BlockPos p = new BlockPos(origem.getX() + k, origem.getY(), z);
				level.setBlock(p, b.estado(0, k & 3, k & 3), Block.UPDATE_ALL);
				int caiu = clicar(level, jogador, p);
				achou += caiu > 0 ? 1 : 0;
				itens += caiu;
				formasDepois.merge(level.getBlockState(p).getValue(BlocoMiudo.FORMA), 1, Integer::sum);
				marcados += Vasculhar.jaVasculhado(level, p) ? 1 : 0;
				segundo += clicar(level, jogador, p);
			}
			// as formas vazias pelo desenho: o clique não solta nada
			int vaziasClicadas = 0;
			int vaziasComItem = 0;
			for (int f = 1; f <= 2; f++) {
				if (regra == null || !regra.vazia(f)) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					BlockPos p = new BlockPos(origem.getX() + AMOSTRA + 2 + (f - 1) * 4 + k, origem.getY(), z);
					level.setBlock(p, b.estado(f, 0, 0), Block.UPDATE_ALL);
					vaziasClicadas++;
					vaziasComItem += clicar(level, jogador, p) > 0 ? 1 : 0;
				}
			}
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("guarda", regra != null);
			if (regra != null) {
				guardam++;
				m.put("tabela", regra.tabela().toString());
				m.put("chance", regra.chance());
				m.put("forma_aberta", regra.formaAberta());
			}
			m.put("clicados", AMOSTRA);
			m.put("achou", achou);
			m.put("medida", (double) achou / AMOSTRA);
			m.put("itens", itens);
			m.put("formas_depois", formasDepois);
			m.put("marcados_no_anexo", marcados);
			m.put("itens_no_2o_clique", segundo);
			m.put("vazias_clicadas", vaziasClicadas);
			m.put("vazias_com_item", vaziasComItem);
			porMiudo.put(n, m);
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("origem", List.of(origem.getX(), origem.getY(), origem.getZ()));
		json.put("miudos", l.size());
		json.put("guardam", guardam);
		json.put("por_miudo", porMiudo);
		ComandosLootVeiculos.gravar(ctx, nome, "miudos.json", json);
		String texto = String.format(Locale.ROOT, "[dd] loot veiculos miudos: %d miúdos (%d guardam), %d de cada (saida/%s/miudos.json)", l.size(), guardam,
				AMOSTRA, nome);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return guardam;
	}
}
