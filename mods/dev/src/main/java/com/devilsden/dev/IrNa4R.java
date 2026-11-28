package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.devilsden.carros.Malha4R;
import com.devilsden.carros.Trens;
import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.ChaoDoAeroporto;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.Lixao4R;
import com.devilsden.ruinas.estrada.Metro4R;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.RedeDaRodovia;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua4R;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da FRENTE 4R DA DECORAÇÃO PARTE 3 (a onda 4, 10/11/2026; as Ruínas: os prédios, a rua, a rodovia, as bases, a
 * indústria, a mina, o aeroporto e o metrô; proposta do agente):
 * <pre>
 * /dd decoracao4r origem X Z                       a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd decoracao4r ir COISA INDICE VISTA DIST ALT   a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd decoracao4r contar RAIO                      quantas de cada coisa a até RAIO (no log e no chat)
 * /dd decoracao4r vitrine | vitrine ver N          o tablado com uma fileira por bloco da 4R (VitrineDa4R); a câmera do oeste na fileira N
 * /dd decoracao4r perto BLOCO RAIO D             a câmera a D blocos na frente do BLOCO mais perto (relogio, relogio_de_parede,
 *                                                  relogio_de_ponto) a até RAIO, nos chunks carregados, na altura do mostrador (a revisão da F1)
 * /dd decoracao4r relogios | relogios ver G D     as grades dos relógios na parede (a F1 da rota nova: a mistura pelo cliente aparece
 *                                                  numa grade do mesmo estado; VitrineDosRelogios); a câmera a D blocos da grade G
 * </pre>
 * Desde 27/11/2026 (a F1 da rota nova), o tenis_poste acha só o tênis, e o sacola_poste, a sacola debaixo do braço.
 * As buscas alargam a 2.000, 6.000, 16.000 e 32.000 blocos (a do fio e a do terceiro trilho, mais caras, até 6.000); as mais perto primeiro.
 */
final class IrNa4R {
	/** As coisas dos prédios (o desenho: as células da 4R e os contratos). */
	static final List<String> DOS_PREDIOS = List.of("garagem", "garagem_desabada", "posto", "giratoria", "giratoria_estilhacada", "gaiola", "teresa",
			"torre", "corda_da_torre", "heliponto", "tabela", "tabela_partida", "cabine", "skate", "frades_praca", "pipa_arvore");
	/** As da rua (a Rua4R) e da beira da rodovia. */
	static final List<String> DA_RUA = List.of("fita_de_pregos", "fita_partida", "pilha", "pisca", "cavalete_partido", "cone_esmagado", "pilarete",
			"pilarete_arrancado", "frade_esquina", "vala_pista", "vala_calcada", "tapume_lote", "pipa_poste", "tenis_poste", "sacola_poste", "sinal_de_mastro", "sinal_caido",
			"lixao", "lixao_queimado", "pipa_no_fio");
	/** As das obras do mundo (as bases, a indústria, a mina, o aeroporto, o metrô). */
	static final List<String> DAS_OBRAS = List.of("pista_de_obstaculos", "portico_caido", "macas", "extintor_no_heliponto", "extintor_nos_tanques",
			"tombador_deitado", "tombador_erguido", "tombador_torto", "barrilete", "fardos", "cacamba", "malha", "miudos_patio", "terceiro_trilho",
			"auto_de_linha", "terceiro_trilho_tabua_caida", "terceiro_trilho_na_rampa");
	static final List<String> COISAS = juntar();
	static final int[] ALCANCES = {2000, 6000, 16000, 32000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** A origem fixa das buscas (a lição da 2A); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNa4R() {
	}

	private static List<String> juntar() {
		List<String> l = new ArrayList<>(DOS_PREDIOS);
		l.addAll(DA_RUA);
		l.addAll(DAS_OBRAS);
		return List.copyOf(l);
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : COISAS) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("decoracao4r").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNa4R::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] decoracao4r: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						})))).then(Commands.literal("vitrine").executes(VitrineDa4R::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
								IntegerArgumentType.integer(0, 60)).executes(VitrineDa4R::ver))))
				.then(Commands.literal("relogios").executes(VitrineDosRelogios::montar).then(Commands.literal("ver").then(Commands.argument("grade",
						IntegerArgumentType.integer(0, VitrineDosRelogios.GRADES - 1)).then(Commands.argument("distancia", IntegerArgumentType.integer(1, 12))
								.executes(VitrineDosRelogios::ver)))))
				.then(Commands.literal("perto").then(Commands.argument("bloco", StringArgumentType.word()).then(Commands.argument("raio",
						IntegerArgumentType.integer(4, 96)).then(Commands.argument("distancia", IntegerArgumentType.integer(1, 16))
								.executes(VitrineDosRelogios::perto)))))));
	}

	private static IrNaCampanha.Achado achado(double x, double y, double z, float rumo, String texto) {
		return new IrNaCampanha.Achado(new double[] {x, y, z}, rumo, texto, 0);
	}

	// ============================================================================================ os prédios
	/** A peça e a forma ou o estado (−1: qualquer) de cada coisa dos prédios. */
	private static Object[] daPeca(String coisa) {
		return switch (coisa) {
			case "giratoria" -> new Object[] {Peca.PORTA_GIRATORIA, -1, -1};
			case "giratoria_estilhacada" -> new Object[] {Peca.PORTA_GIRATORIA, -1, BlocosDa4R.GIRATORIA_ESTILHACADA};
			case "gaiola" -> new Object[] {Peca.GAIOLA_DE_BOTIJOES, -1, -1};
			case "teresa" -> new Object[] {Peca.TERESA, -1, -1};
			case "torre" -> new Object[] {Peca.MANGUEIRA_DA_TORRE, -1, -1};
			case "corda_da_torre" -> new Object[] {Peca.CORDA_DE_RAPEL, -1, -1};
			case "tabela" -> new Object[] {Peca.TABELA_DE_BASQUETE, BlocosDa4R.TABELA_TABELA, -1};
			case "tabela_partida" -> new Object[] {Peca.TABELA_DE_BASQUETE, -1, BlocosDa4R.TABELA_PARTIDA};
			case "cabine" -> new Object[] {Peca.PAREDE_DA_CABINE, -1, -1};
			case "skate" -> new Object[] {Peca.RAMPA_DE_SKATE, -1, -1};
			case "frades_praca" -> new Object[] {Peca.FRADE, -1, -1};
			case "pipa_arvore" -> new Object[] {Peca.PIPA_NA_ARVORE, -1, -1};
			default -> null;
		};
	}

	static List<IrNaCampanha.Achado> nosPredios(Rodovias r, Povoado c, String coisa) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
		String nome = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
		Object[] pc = daPeca(coisa);
		for (Predio p : planta.predios()) {
			if (coisa.equals("posto")) {
				if (p.tipo() == Predio.Tipo.POSTO_DE_SAUDE) {
					// a fachada por fora (a foto da 1ª rodada saía de dentro de uma sala vazia): o ponto a 1,5 da frente do lote, a câmera na rua
					float yaw = IrNaRua3R.yawDaFrente(p.frente());
					double[] fora = porFora((p.x0() + p.x1() + 1) / 2.0, (p.z0() + p.z1() + 1) / 2.0, p.x1() - p.x0() + 1, p.z1() - p.z0() + 1, yaw);
					l.add(achado(fora[0], p.piso() + 1, fora[1], yaw, "o posto de saúde (" + nome + ")"));
				}
				continue;
			}
			boolean garagem = coisa.startsWith("garagem");
			boolean heliponto = coisa.equals("heliponto");
			if (garagem && p.tipo() != Predio.Tipo.CASA || heliponto && p.tipo() != Predio.Tipo.HOSPITAL) {
				continue;
			}
			if (!garagem && !heliponto && !tipoDa(coisa).contains(p.tipo())) {
				continue;
			}
			Volume v = r.volume(p, planta.explosoes());
			if (garagem) {
				Obras4R.Garagem g = Obras4R.garagem(p, v);
				if (g != null && (coisa.equals("garagem") || g.estado() == Obras4R.EstadoDaGaragem.DESABADA)) {
					// a porta por fora (a 1ª rodada fotografava o chão de dentro): o ponto a 1,5 da parede da porta, a câmera na rua olhando a porta
					float yaw = IrNaRua3R.yawDoRumo(g.rumoDaPorta());
					double[] fora = porFora((g.x0() + g.x1() + 1) / 2.0, (g.z0() + g.z1() + 1) / 2.0, g.x1() - g.x0() + 1, g.z1() - g.z0() + 1, yaw);
					l.add(achado(fora[0], g.y(), fora[1], yaw, "a garagem (" + g.estado() + ", " + nome + ")"));
				}
				continue;
			}
			if (heliponto) {
				Obras4R.Heliponto h = Obras4R.heliponto(p, v);
				if (h != null) {
					l.add(achado(h.x() + 0.5, h.y(), h.z() + 0.5, IrNaRua3R.yawDaFrente(p.frente()), "o heliponto (" + nome + ")"));
				}
				continue;
			}
			for (int[] k : Obras4R.celulas(v, (Peca) pc[0])) {
				Volume.Marca m = v.marcaEm(k[0], k[1], k[2], Volume.MARCA_4R);
				int valor = m == null ? 0 : m.valor();
				if ((int) pc[1] >= 0 && (valor & 0xFF) != (int) pc[1] || (int) pc[2] >= 0 && (valor >>> 8 & 0xFF) != (int) pc[2]) {
					continue;
				}
				// a teresa e a corda pendem da parede para fora (o rumo da célula): a câmera sai por esse lado, não pela frente do prédio
				boolean naParede = coisa.equals("teresa") || coisa.equals("corda_da_torre");
				float yaw = naParede ? IrNaRua3R.yawDoRumo(v.rumo(k[0], k[1], k[2])) : IrNaRua3R.yawDaFrente(p.frente());
				l.add(achado(p.x0() + k[0] + 0.5, p.piso() + k[1], p.z0() + k[2] + 0.5, yaw, coisa + " em " + p.tipo() + " (" + nome + ")"));
				break;
			}
		}
		return l;
	}

	/** O ponto a 1,5 bloco por fora da caixa (o meio em cx, cz; largura em x e em z), no rumo do yaw (só os quatro do eixo). */
	private static double[] porFora(double cx, double cz, int largX, int largZ, float yaw) {
		double[] f = Trens.frente(yaw);
		double meio = Math.abs(f[0]) * largX / 2.0 + Math.abs(f[1]) * largZ / 2.0 + 1.5;
		return new double[] {cx + f[0] * meio, cz + f[1] * meio};
	}

	private static Set<Predio.Tipo> tipoDa(String coisa) {
		return switch (coisa) {
			case "giratoria", "giratoria_estilhacada" -> Set.of(Predio.Tipo.BANCO);
			case "gaiola" -> Set.of(Predio.Tipo.POSTO, Predio.Tipo.MERCADO);
			case "teresa" -> Set.of(Predio.Tipo.DELEGACIA);
			case "torre", "corda_da_torre" -> Set.of(Predio.Tipo.BOMBEIROS);
			case "tabela", "tabela_partida" -> Set.of(Predio.Tipo.ESCOLA);
			case "cabine" -> Set.of(Predio.Tipo.PRACA, Predio.Tipo.PARQUE);
			case "skate" -> Set.of(Predio.Tipo.PARQUE);
			case "frades_praca", "pipa_arvore" -> Set.of(Predio.Tipo.PRACA);
			default -> Set.of();
		};
	}

	// ============================================================================================ a rua
	static List<IrNaCampanha.Achado> naRua(Rodovias r, Povoado c, String coisa) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		String nome = (c.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole " : "a vila ") + c.x() + ", " + c.z();
		Rua4R.Cidade rc = Rua4R.daCidade(r, c);
		switch (coisa) {
			case "vala_pista", "vala_calcada", "tapume_lote" -> {
				for (Rua4R.ObraParada o : rc.obras()) {
					String tipo = switch (o.tipo()) {
						case VALA_NA_PISTA -> "vala_pista";
						case VALA_NA_CALCADA -> "vala_calcada";
						default -> "tapume_lote";
					};
					if (tipo.equals(coisa)) {
						double x = (o.x0() + o.x1() + 1) / 2.0;
						double z = (o.z0() + o.z1() + 1) / 2.0;
						l.add(achado(x, IrNaRua3R.alturaDaRua(r, (int) x, (int) z), z, IrNaRua3R.yawDoRumo(o.rumo()), coisa + " (" + nome + ")"));
					}
				}
				return l;
			}
			case "sinal_de_mastro", "sinal_caido" -> {
				for (Rua4R.Sinal s : Rua4R.sinaisDaEstacao(r, c)) {
					if (coisa.equals("sinal_de_mastro") || s.caido()) {
						l.add(achado(s.x() + 0.5, r.greide().chaoEm(s.x(), s.z()) + 1, s.z() + 0.5, IrNaRua3R.yawDoRumo(s.rumo()), coisa + " (a estação de " + nome + ")"));
					}
				}
				return l;
			}
			case "lixao", "lixao_queimado" -> {
				Lixao4R.Lixao lx = Lixao4R.lixao(r, c);
				if (lx != null && (coisa.equals("lixao") || lx.queimado())) {
					l.add(achado(lx.carcacaX() + 0.5, r.greide().chaoEm(lx.carcacaX(), lx.carcacaZ()) + 1, lx.carcacaZ() + 0.5, 0,
							"o lixão (" + (lx.grande() ? "grande" : "pequeno") + (lx.queimado() ? ", queimado" : "") + ", " + nome + ")"));
				}
				return l;
			}
			default -> {
			}
		}
		for (Rua4R.Peca p : rc.pecas()) {
			boolean serve = switch (coisa) {
				case "fita_de_pregos" -> p.coisa() == Rua4R.FITA;
				case "fita_partida" -> p.coisa() == Rua4R.FITA && (p.estado() & 7) == BlocosDa4R.FITA_PARTIDA;
				case "pilha" -> p.coisa() == Rua4R.PILHA;
				case "pisca" -> p.coisa() == Rua4R.CAVALETE_COM_PISCA && p.estado() != BlocosDa4R.CAVALETE_PARTIDO;
				case "cavalete_partido" -> p.coisa() == Rua4R.CAVALETE_COM_PISCA && p.estado() == BlocosDa4R.CAVALETE_PARTIDO;
				case "cone_esmagado" -> p.coisa() == Rua4R.ESMAGADO;
				case "pilarete" -> p.coisa() == Rua4R.PILARETE && p.estado() < BlocosDa4R.FRADE_CONE;
				case "pilarete_arrancado" -> p.coisa() == Rua4R.PILARETE && p.estado() == BlocosDa4R.PILARETE_ARRANCADO;
				case "frade_esquina" -> p.coisa() == Rua4R.PILARETE && p.estado() >= BlocosDa4R.FRADE_CONE;
				case "pipa_poste" -> p.coisa() == Rua4R.PIPA && p.estado() <= BlocosDa4R.PIPA_ARMACAO;
				// a F1 da rota nova (27/11/2026): o "> PIPA_ARMACAO" de antes achava também a sacola (~1 vez em 3); cada um o seu
				case "tenis_poste" -> p.coisa() == Rua4R.PIPA && p.estado() == BlocosDa4R.TENIS_PENDURADO;
				case "sacola_poste" -> p.coisa() == Rua4R.PIPA && p.estado() == BlocosDa4R.SACOLA_PRESA;
				default -> false;
			};
			if (serve) {
				double y = IrNaRua3R.alturaDaRua(r, p.x(), p.z()) + (p.regra() == Rua4R.NO_POSTE ? 4 : 0);
				l.add(achado(p.x() + 0.5, y, p.z() + 0.5, IrNaRua3R.yawDoRumo(p.rumo()), coisa + " (" + nome + ")"));
			}
		}
		return l;
	}

	/** O enfeite no vão da rede de madeira perto das vilas (a pipa, a armação, o tênis, a sacola): o poste de k menor do vão. */
	static List<IrNaCampanha.Achado> noFio(Rodovias r, int px, int pz, int raio) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		int alcance = Math.min(raio, 6000);
		for (Trecho t : r.trechosPerto(px - alcance, pz - alcance, px + alcance, pz + alcance)) {
			if (t.rua() || t.ferrovia() || t.a().tipo() != Povoados.Tipo.VILA && t.b().tipo() != Povoados.Tipo.VILA) {
				continue;
			}
			List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, r.desgaste());
			double espaco = PostesDeLuz.espaco(t);
			for (long k = 0; k * espaco < t.comprimento(); k++) {
				PostesDeLuz.Poste p = PostesDeLuz.daEstacao(t, r.desgaste(), pedacos, k);
				if (p == null || p.feitio() != PostesDeLuz.Feitio.MADEIRA || Math.hypot(p.x() - px, p.z() - pz) > alcance) {
					continue;
				}
				for (FichaDosFios.Fio f : FichaDosFios.doPoste(t, r.desgaste(), r.greide(), pedacos, p, FichaDosFios.base(t, r.greide(), p), x -> false)) {
					if (f.enfeite() != FichaDosFios.Enfeite.NENHUM) {
						double[] w = f.em(f.ta() + (f.tb() - f.ta()) * FichaDosFios.pontoDoEnfeite(f.estilo()));
						l.add(achado(w[0], w[1] - 1, w[2], Trens.rumo(p.dirX(), p.dirZ()), "o " + f.enfeite() + " no fio da rede de madeira"));
					}
				}
			}
		}
		return l;
	}

	// ============================================================================================ as obras do mundo
	static List<IrNaCampanha.Achado> nasObras(Rodovias r, String coisa, int px, int pz, int raio) {
		List<IrNaCampanha.Achado> l = new ArrayList<>();
		int x0 = px - raio;
		int z0 = pz - raio;
		int x1 = px + raio;
		int z1 = pz + raio;
		switch (coisa) {
			case "pista_de_obstaculos", "portico_caido", "macas", "extintor_no_heliponto", "extintor_nos_tanques" -> {
				for (PlantaDaBase b : r.bases().perto(x0, z0, x1, z1, 0)) {
					for (PlantaDaBase.Marco k : b.marcos()) {
						if (k.nome().equals(coisa)) {
							l.add(achado(k.x(), k.y(), k.z(), k.rumo(), coisa + " (a base " + b.sitio().porte().name().toLowerCase(Locale.ROOT) + ")"));
						}
					}
				}
			}
			case "tombador_deitado", "tombador_erguido", "tombador_torto", "barrilete", "fardos" -> {
				for (PlantaDaIndustria d : com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).perto(x0, z0, x1, z1, 0)) {
					for (PlantaDaIndustria.Marco k : d.marcos()) {
						if (k.nome().equals(coisa)) {
							l.add(achado(k.x(), k.y(), k.z(), k.rumo(), coisa + " (" + k.doLote() + ")"));
						}
					}
				}
			}
			case "cacamba", "malha" -> {
				MineradorasDoMundo minas = MineradorasDoMundo.de(r);
				for (PlantaDaMineradora p : minas.perto(x0, z0, x1, z1, 0)) {
					if (coisa.equals("malha")) {
						List<Malha4R.Furo> furos = Malha4R.daMina(minas, p);
						if (!furos.isEmpty()) {
							Malha4R.Furo f = furos.get(furos.size() / 2);
							l.add(achado(f.x() + 0.5, f.y(), f.z() + 0.5, 0, "a malha de furos (" + (f.metade() ? "pela metade" : "completa") + ", " + furos.size() + ")"));
						}
						continue;
					}
					for (PlantaDaIndustria.Colocada c : p.obras()) {
						var o = c.obra();
						boolean achou = false;
						for (int v = 0; v < o.lv() && !achou; v++) {
							for (int u = 0; u < o.lu() && !achou; u++) {
								for (int y = 0; y < o.la() && !achou; y++) {
									Material m = o.em(u, y, v);
									if (m == Material.CACAMBA || m == Material.CACAMBA_GASTA || m == Material.CACAMBA_SEM_DENTES) {
										double[] w = c.mundo(u + 0.5, v + 0.5);
										l.add(achado(w[0], c.y0() + y, w[1], PlantaDaIndustria.yaw(c.rumo(0)), "a caçamba na oficina da mina"));
										achou = true;
									}
								}
							}
						}
					}
				}
			}
			case "miudos_patio" -> {
				for (PlantaDoAeroporto a : r.aeroportos().perto(x0, z0, x1, z1, 0)) {
					List<int[]> ms = ChaoDoAeroporto.miudosDoPatio(a, x0, z0, x1, z1);
					if (!ms.isEmpty()) {
						int[] m = ms.get(0);
						l.add(achado(m[0] + 0.5, a.altura() + 1, m[1] + 0.5, 0, ms.size() + " miúdos no pátio do aeroporto"));
					}
				}
			}
			case "terceiro_trilho", "auto_de_linha", "terceiro_trilho_tabua_caida", "terceiro_trilho_na_rampa" -> {
				for (var planta : r.metropolesPerto(x0, z0, x1, z1, 0)) {
					PlantaDoMetro metro = planta.metro();
					if (metro == null) {
						continue;
					}
					if (coisa.equals("terceiro_trilho_tabua_caida") || coisa.equals("terceiro_trilho_na_rampa")) {
						// a autoauditoria final (a reverificação do integrador, 14/11/2026): a peça com a tábua caída, ou a do trilho da via na rampa
						// (as fotos de perto do desenho novo)
						int[] t = terceiroDe(metro, coisa.equals("terceiro_trilho_tabua_caida"));
						if (t != null) {
							l.add(achado(t[0] + 0.5, t[1], t[2] + 0.5, IrNaRua3R.yawDoRumo(t[6]), "o terceiro trilho (forma " + t[3] + ", o nível " + t[9] + ", a rampa "
									+ t[10] + ", a linha " + t[5] + ")"));
						}
						continue;
					}
					if (coisa.equals("auto_de_linha")) {
						Metro4R.AutoDeLinha a = Metro4R.autoDeLinha(metro);
						if (a != null) {
							l.add(achado(a.x() + 0.5, a.y(), a.z() + 0.5, a.rumo() == 0 ? 0 : 90, "o lugar do auto de linha (a linha " + a.linha() + ")"));
						}
						continue;
					}
					for (PlantaDoMetro.Linha li : metro.linhas()) {
						int s = (li.de() + li.ate()) / 2 + 20;
						int x = li.x(s, 0) & ~15;
						int z = li.z(s, 0) & ~15;
						List<int[]> ts = Metro4R.terceirosDoPlano(metro, PlanoDoMetro.doChunk(metro, x, z));
						if (!ts.isEmpty()) {
							int[] t = ts.get(0);
							l.add(achado(t[0] + 0.5, t[1], t[2] + 0.5, IrNaRua3R.yawDoRumo(t[6]), "o terceiro trilho (forma " + t[3] + ", a linha " + t[5] + ")"));
							break;
						}
					}
				}
			}
			default -> {
			}
		}
		return l;
	}

	/**
	 * O primeiro terceiro trilho de cada linha do metrô (andando de 16 em 16 a partir de 40 da ponta) com a tábua caída, ou com o trilho da via
	 * na rampa: {o da conta (Metro4R.terceirosDoPlano)..., a rampa}; null se nenhum.
	 */
	private static int[] terceiroDe(PlantaDoMetro metro, boolean tabuaCaida) {
		for (PlantaDoMetro.Linha li : metro.linhas()) {
			for (int s = li.de() + 40; s <= li.ate() - 40; s += 16) {
				PlanoDoMetro.Plano plano = PlanoDoMetro.doChunk(metro, li.x(s, 0) & ~15, li.z(s, 0) & ~15);
				for (int[] t : Metro4R.terceirosDoPlano(metro, plano)) {
					if (t[5] != li.numero()) {
						continue;
					}
					int rampa = rampaAoLado(li, plano, t);
					if (tabuaCaida ? t[3] == BlocosDa4R.TERCEIRO_TABUA_NO_LASTRO : rampa != 0 && t[3] == BlocosDa4R.TERCEIRO_INTEIRO) {
						int[] c = java.util.Arrays.copyOf(t, t.length + 1);
						c[t.length] = rampa;
						return c;
					}
				}
			}
		}
		return null;
	}

	/** A rampa (px) do trilho da via ao lado do terceiro trilho t, pelo plano do chunk (0 se não acha). */
	private static int rampaAoLado(PlantaDoMetro.Linha li, PlanoDoMetro.Plano plano, int[] t) {
		int via = t[7] - t[8];
		int tx = li.x(t[4], via);
		int tz = li.z(t[4], via);
		for (PlanoDoMetro.Coluna c : plano.colunas()) {
			if (c.x() != tx || c.z() != tz) {
				continue;
			}
			for (PlanoDoMetro.Faixa f : c.faixas()) {
				if (f.material() == PlanoDoMetro.Material.TRILHO && f.y0() == t[1]) {
					return com.devilsden.ruinas.estrada.GeometriaDoTrilho.rampaDaAltura(false, PlanoDoMetro.alturaDoTrilho(f.v()));
				}
			}
		}
		return 0;
	}

	// ============================================================================================ a busca
	static List<IrNaCampanha.Achado> achar(Rodovias r, String coisa, int px, int pz, int raio, int bastam) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		if (DAS_OBRAS.contains(coisa)) {
			saida.addAll(nasObras(r, coisa, px, pz, raio));
		} else if (coisa.equals("pipa_no_fio")) {
			saida.addAll(noFio(r, px, pz, raio));
		} else {
			List<Povoado> cidades = new ArrayList<>();
			for (Povoado no : r.povoados().nosPerto(px, pz, raio / Povoados.CELULA_VILA + 1)) {
				boolean serve = no.tipo() == Povoados.Tipo.METROPOLE || no.tipo() == Povoados.Tipo.VILA;
				if (serve && no.distancia(px, pz) <= raio + no.raio()) {
					cidades.add(no);
				}
			}
			cidades.sort((a, b) -> Double.compare(a.distancia(px, pz), b.distancia(px, pz)));
			for (Povoado c : cidades) {
				if (saida.size() >= bastam && c.distancia(px, pz) - c.raio() - 700 > saida.get(bastam - 1).distancia()) {
					break;
				}
				List<IrNaCampanha.Achado> daqui = DOS_PREDIOS.contains(coisa) ? nosPredios(r, c, coisa) : naRua(r, c, coisa);
				for (IrNaCampanha.Achado a : daqui) {
					double d = Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz);
					if (d <= raio) {
						saida.add(new IrNaCampanha.Achado(a.ponto(), a.rumo(), a.texto(), d));
					}
				}
				saida.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
			}
			return saida;
		}
		List<IrNaCampanha.Achado> ordenados = new ArrayList<>();
		for (IrNaCampanha.Achado a : saida) {
			double d = Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz);
			if (d <= raio) {
				ordenados.add(new IrNaCampanha.Achado(a.ponto(), a.rumo(), a.texto(), d));
			}
		}
		ordenados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return ordenados;
	}

	/** A busca que alarga até achar o INDICE-ésimo (o que o comando e o teste usam); a do fio e a do trilho, até 6.000. */
	static List<IrNaCampanha.Achado> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<IrNaCampanha.Achado> achados = List.of();
		for (int raio : ALCANCES) {
			if (raio > 6000 && (coisa.equals("pipa_no_fio") || coisa.equals("terceiro_trilho"))) {
				break;
			}
			achados = achar(r, coisa, px, pz, raio, indice + 1);
			if (achados.size() > indice) {
				return achados;
			}
		}
		return achados;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String coisa) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int[] o = origem != null ? origem : new int[] {jogador.getBlockX(), jogador.getBlockZ()};
		List<IrNaCampanha.Achado> achados = nasBuscas(r, coisa, o[0], o[1], indice);
		if (achados.size() <= indice) {
			String falha = "[dd] decoracao4r: só há " + achados.size() + " (" + coisa + ")";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		IrNaCampanha.Achado a = naAlturaDaPeca(jogador.serverLevel(), coisa, achados.get(indice));
		double[] f = Trens.frente(a.rumo());
		double[] d = Trens.direita(f);
		double[] para = switch (vista) {
			case "lado" -> new double[] {-d[0], -d[1]};
			case "outro_lado" -> d;
			case "frente" -> f;
			case "tras" -> new double[] {-f[0], -f[1]};
			case "diagonal_tras" -> new double[] {(-f[0] - d[0]) / Math.sqrt(2), (-f[1] - d[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {(f[0] - d[0]) / Math.sqrt(2), (f[1] - d[1]) / Math.sqrt(2)};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		int altura = IntegerArgumentType.getInteger(ctx, "altura");
		ServerLevel level = jogador.serverLevel();
		double alvoY = a.ponto()[1] + 0.4;
		double t = livre(level, a.ponto(), para, vista.equals("cima"), distancia, altura, alvoY);
		if (!vista.equals("cima") && t < distancia - 0.3) {
			// o rumo livre MAIS PERTO do pedido (a revisão da F1, 28/11/2026: antes, o mais livre dos 8, e o "lado" e o "outro_lado" caíam no
			// mesmo quadro): 45 graus de cada vez para os dois lados; o primeiro livre ganha, senão o mais livre
			double[] pedido = para;
			for (int k : new int[] {1, -1, 2, -2, 3, -3, 4}) {
				double ang = Math.PI / 4 * k;
				double[] p = {pedido[0] * Math.cos(ang) - pedido[1] * Math.sin(ang), pedido[0] * Math.sin(ang) + pedido[1] * Math.cos(ang)};
				double tp = livre(level, a.ponto(), p, false, distancia, altura, alvoY);
				if (tp >= distancia - 0.3) {
					t = tp;
					para = p;
					break;
				}
				if (tp > t + 0.4) {
					t = tp;
					para = p;
				}
			}
		}
		double camX = a.ponto()[0] + para[0] * (vista.equals("cima") ? 0 : t);
		double camZ = a.ponto()[2] + para[1] * (vista.equals("cima") ? 0 : t);
		double camY = vista.equals("cima") ? alvoY + t : alvoY + altura * Math.min(1, t / Math.max(1, distancia));
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] decoracao4r (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(),
				a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/**
	 * A pipa, o tênis e a sacola no poste e a pipa da árvore na ALTURA DE VERDADE (a revisão da F1, 28/11/2026): a conta dá a rua + 4, e a peça
	 * fica no alto do poste (a vila em ladeira levava a câmera ao pé dele). Com o chunk carregado (a 2ª chamada, depois de sincronizar), o
	 * bloco pipa_presa achado na coluna dá o y; senão, o da conta.
	 */
	static IrNaCampanha.Achado naAlturaDaPeca(ServerLevel level, String coisa, IrNaCampanha.Achado a) {
		if (!Set.of("pipa_poste", "tenis_poste", "sacola_poste", "pipa_arvore").contains(coisa)) {
			return a;
		}
		net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
		int x = (int) Math.floor(a.ponto()[0]);
		int z = (int) Math.floor(a.ponto()[2]);
		int y0 = (int) Math.floor(a.ponto()[1]);
		if (!level.hasChunkAt(pos.set(x, y0, z))) {
			return a;
		}
		for (int dy = 0; dy <= 16; dy++) {
			for (int s : new int[] {1, -1}) {
				if (level.getBlockState(pos.set(x, y0 + s * dy, z)).is(BlocosDa4R.PIPA_PRESA)) {
					return new IrNaCampanha.Achado(new double[] {a.ponto()[0], y0 + s * dy + 0.5, a.ponto()[2]}, a.rumo(), a.texto(), a.distancia());
				}
			}
		}
		return a;
	}

	private static double livre(ServerLevel level, double[] ponto, double[] para, boolean cima, int distancia, int altura, double alvoY) {
		double t = cima ? altura : distancia;
		for (double q = 0.6; q <= t + 1e-9; q += 0.2) {
			double x = ponto[0] + para[0] * (cima ? 0 : q);
			double z = ponto[2] + para[1] * (cima ? 0 : q);
			double y = cima ? alvoY + q : alvoY + altura * q / Math.max(1e-9, t);
			if (q >= 1.2 && (cheio(level, x, y, z) || cheio(level, x, y + 1.0, z) || cheio(level, x, y + 1.62, z))) {
				return q - 0.2;
			}
		}
		return t;
	}

	private static boolean cheio(ServerLevel level, double x, double y, double z) {
		return !level.getBlockState(net.minecraft.core.BlockPos.containing(x, y, z)).isAir();
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		Rodovias r = Rodovias.de(fonte.getLevel());
		int[] o = origem != null ? origem : new int[] {(int) Math.floor(fonte.getPosition().x), (int) Math.floor(fonte.getPosition().z)};
		Map<String, Integer> n = new TreeMap<>();
		for (String coisa : COISAS) {
			n.put(coisa, achar(r, coisa, o[0], o[1], raio, Integer.MAX_VALUE).size());
		}
		String texto = String.format(Locale.ROOT, "[dd] decoracao4r a até %d de (%d, %d): %s", raio, o[0], o[1], n);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
