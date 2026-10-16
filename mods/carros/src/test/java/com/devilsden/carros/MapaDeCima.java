package com.devilsden.carros;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import javax.imageio.ImageIO;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.ObrasDaQueda;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Coluna;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Faixa;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Material;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;

/**
 * O MAPA DE CIMA DA QUEDA NA METRÓPOLE (11/10/2026; o que a primeira rodada no jogo pediu: a queda lia como uma estrada de terra, e não
 * como a catástrofe do dono). Sem jogo: o mundo JUNTADO coluna a coluna, como o jogo o escreve, visto de cima com as cores aproximadas do
 * jogo (o concreto, o asfalto, a terra, o queimado, o entulho, o aço enferrujado, o avião) e a sombra pelo relevo (a luz do noroeste: o
 * prédio de pé claro, o arrasado no chão):
 * <ul>
 * <li>o chão de antes: a rua pelo Leito (a pista, a calçada, o canteiro), o chão da planta fora dela;</li>
 * <li>os PRÉDIOS cortados: o bloco sólido mais alto de cada coluna do Volume do Rodovias (o mesmo que a Construcao escreve, com o corte
 * da parte b: o arrasado, o rasgo, o alto cortado);</li>
 * <li>o CHÃO DA QUEDA: as colunas que o ObrasDaQueda.doChunk escreve (o núcleo pelo material do topo e a laje solta, o monte pelo pedaço de
 * cima, o queimado);</li>
 * <li>a CENA do mod Carros: as células das seções e das peças do avião (o queimado dentro do fogo, mais escuro), os carros jogados, os
 * miúdos e os montes de meio cobrir.</li>
 * </ul>
 * E as MEDIDAS de cada queda (as mesmas antes e depois): as classes dos prédios, a largura da faixa destruída ao longo do deslize, o leque
 * (a largura no fim contra a do começo), a área e o contorno do queimado, os pedaços do avião.
 */
final class MapaDeCima {
	static final Color FUNDO = new Color(0xE8E4D8);
	static final Color PISTA = new Color(70, 70, 74);
	static final Color CALCADA = new Color(164, 162, 154);
	static final Color CANTEIRO = new Color(142, 112, 82);
	static final Color CHAO = new Color(176, 112, 72);
	static final Color TERRA = new Color(150, 96, 60);
	static final Color AREIA = new Color(214, 190, 140);
	static final Color CONCRETO = new Color(172, 170, 164);
	static final Color GASTO = new Color(150, 146, 140);
	static final Color TELHA = new Color(140, 72, 56);
	static final Color VIDRO = new Color(74, 84, 94);
	static final Color ACO = new Color(112, 62, 40);
	static final Color ENTULHO = new Color(128, 114, 106);
	static final Color RACHADO = new Color(150, 148, 142);
	static final Color QUEIMADO = new Color(42, 38, 36);
	static final Color CHAO_QUEIMADO = new Color(36, 30, 26);
	static final Color LAJE_RACHADA = new Color(92, 92, 98);
	static final Color AVIAO = new Color(214, 214, 220);
	static final Color AVIAO_QUEIMADO = new Color(84, 78, 74);
	static final Color JOGADO = new Color(196, 70, 44);
	static final Color MIUDO = new Color(198, 198, 204);

	/** O que o mapa sabe de cada coluna: o alto (o y do bloco de cima), a cor, o que é (para as medidas). */
	static final int NADA = 0;
	static final int DESTRUIDO = 1;
	static final int QUEIMADA = 2;
	static final int DO_AVIAO = 4;

	final QuedaNaMetropole.Plano q;
	final PlantaDaMetropole planta;
	final Rodovias r;
	final QuedasNaMetropole.Plano cena;
	final int x0;
	final int z0;
	final int w;
	final int h;
	final int[] alto;
	final int[] cor;
	final byte[] marca;
	/** As medidas (o nome, o valor), na ordem. */
	final Map<String, String> medidas = new java.util.LinkedHashMap<>();

	MapaDeCima(QuedaNaMetropole.Plano q, PlantaDaMetropole planta, Rodovias r, QuedasNaMetropole.Plano cena, int[] ext) {
		this.q = q;
		this.planta = planta;
		this.r = r;
		this.cena = cena;
		this.x0 = ext[0];
		this.z0 = ext[1];
		this.w = ext[2] - ext[0] + 1;
		this.h = ext[3] - ext[1] + 1;
		this.alto = new int[this.w * this.h];
		this.cor = new int[this.w * this.h];
		this.marca = new byte[this.w * this.h];
		this.juntar();
	}

	int i(int x, int z) {
		return (z - this.z0) * this.w + (x - this.x0);
	}

	boolean dentro(int x, int z) {
		return x >= this.x0 && z >= this.z0 && x < this.x0 + this.w && z < this.z0 + this.h;
	}

	/** A extensão de tudo que a queda escreve ou põe, com uma margem. */
	static int[] extensao(QuedaNaMetropole.Plano q, int margem) {
		int[] e = q.extensao();
		return new int[] {e[0] - margem, e[1] - margem, e[2] + margem, e[3] + margem};
	}

	/** O chão de antes, os prédios cortados, o chão da queda e a cena do avião, coluna a coluna. */
	void juntar() {
		List<Predio> lotes = new ArrayList<>();
		for (Predio p : this.planta.predios()) {
			if (p.x1() >= this.x0 && p.x0() < this.x0 + this.w && p.z1() >= this.z0 && p.z0() < this.z0 + this.h) {
				lotes.add(p);
			}
		}
		// o chão de antes: a rua e o chão da planta
		Map<Long, List<Trecho>> ruasDoChunk = new HashMap<>();
		for (int z = this.z0; z < this.z0 + this.h; z++) {
			for (int x = this.x0; x < this.x0 + this.w; x++) {
				int cx = Math.floorDiv(x, 16) * 16;
				int cz = Math.floorDiv(z, 16) * 16;
				List<Trecho> ruas = ruasDoChunk.computeIfAbsent(chave(cx, cz), k -> ObrasDaQueda.ruasPerto(this.planta, cx, cz));
				Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
				int k = this.i(x, z);
				if (l != null && l.faixa() != Leito.Faixa.FORA) {
					double a = this.r.greide().altura(l.rua(), l.estacao());
					this.alto[k] = (int) Math.floor(a);
					this.cor[k] = (switch (l.faixa()) {
						case PISTA -> PISTA;
						case CALCADA -> CALCADA;
						default -> CANTEIRO;
					}).getRGB();
				} else {
					this.alto[k] = this.planta.chaoDaPlanta(x, z);
					this.cor[k] = CHAO.getRGB();
				}
			}
		}
		// os prédios: o Volume cortado (o do jogo) e o de antes do corte (o mesmo prédio sem a queda), para a marca do destruído
		int arrasadas = 0;
		for (Predio p : lotes) {
			if (p.tipo() == Predio.Tipo.ROTATORIA) {
				continue;
			}
			Volume v = this.r.volume(p, this.planta.explosoes());
			Corte co = this.q.corte(p);
			Volume antes = co != null && co.classe().golpe() ? Arquiteto.projetar(p, this.planta.explosoes(), null) : null;
			for (int lx = 0; lx < v.largura; lx++) {
				for (int lz = 0; lz < v.profundidade; lz++) {
					int x = p.x0() + lx;
					int z = p.z0() + lz;
					if (!this.dentro(x, z)) {
						continue;
					}
					int k = this.i(x, z);
					int topo = -1;
					Peca pc = Peca.NADA;
					for (int y = v.altura - 1; y >= 0 && topo < 0; y--) {
						Peca e = v.em(lx, y, lz);
						if (e.solida()) {
							topo = y;
							pc = e;
						}
					}
					if (topo < 0) {
						this.alto[k] = p.piso();
						this.cor[k] = CHAO.getRGB();
					} else {
						this.alto[k] = p.piso() + topo;
						this.cor[k] = corDaPeca(pc).getRGB();
					}
					if (antes != null) {
						int topoAntes = -1;
						for (int y = antes.altura - 1; y >= 0 && topoAntes < 0; y--) {
							if (antes.em(lx, y, lz).solida()) {
								topoAntes = y;
							}
						}
						if (topoAntes - topo >= 3) {
							this.marca[k] |= DESTRUIDO;
							arrasadas++;
						}
					}
				}
			}
		}
		// o chão da queda (as obras de cada chunk)
		int nucleo = 0;
		int montes = 0;
		int queimadas = 0;
		Map<Material, Integer> materiais = new TreeMap<>();
		for (long k : this.q.chunks()) {
			int cx = (int) (k >> 32);
			int cz = (int) k;
			for (Coluna c : ObrasDaQueda.doChunk(this.q, this.planta, this.r.greide(), this.r.desgaste(), this.r.povoados(),
					p -> this.r.volume(p, this.planta.explosoes()), cx * 16, cz * 16, Set.of()).colunas()) {
				if (!this.dentro(c.x(), c.z())) {
					continue;
				}
				int i = this.i(c.x(), c.z());
				switch (c.tipo()) {
					case NUCLEO -> {
						nucleo++;
						this.marca[i] |= DESTRUIDO;
						Material m = Material.ENTULHO;
						int y = c.topo();
						for (Faixa f : c.faixas()) {
							if (f.material() == Material.LAJE_RACHADA) {
								m = Material.LAJE_RACHADA;
								y = f.y0();
							} else if (f.material() != Material.LIMPAR_ACIMA && f.material() != Material.ENCHER && f.y0() == c.topo()) {
								m = f.material();
							}
						}
						materiais.merge(m, 1, Integer::sum);
						this.alto[i] = y;
						this.cor[i] = corDoMaterial(m).getRGB();
						if (m == Material.CONCRETO_QUEIMADO || m == Material.CHAO_QUEIMADO) {
							this.marca[i] |= QUEIMADA;
						}
					}
					case MONTE -> {
						montes++;
						this.marca[i] |= DESTRUIDO;
						Material m = Material.ENTULHO;
						int y = c.topo();
						for (Faixa f : c.faixas()) {
							if (f.y0() >= y && f.material() != Material.LIMPAR_ACIMA && f.material() != Material.ENCHER) {
								m = f.material();
								y = f.y0();
							}
						}
						this.alto[i] = y;
						this.cor[i] = corDoMaterial(m).getRGB();
					}
					default -> {
						queimadas++;
						this.marca[i] |= QUEIMADA;
						// o queimado só no bloco de cima que a obra queima (o lote de pé fica: o desenho por cima dele)
						if (c.topo() >= this.alto[i] - 0) {
							boolean rachado = (c.faixas().get(0).v() & ObrasDaQueda.RACHADO) != 0;
							this.cor[i] = (rachado ? LAJE_RACHADA : QUEIMADO).getRGB();
						}
					}
				}
			}
		}
		// a cena do mod Carros: o avião, os jogados, os miúdos, os montes de meio cobrir
		int celulasDoAviao = 0;
		Map<Long, Integer> topoDoAviao = new HashMap<>();
		if (this.cena != null) {
			for (Avioes.Secao s : this.cena.avioes().secoes()) {
				for (long c : s.celulas()) {
					celulasDoAviao++;
					topoDoAviao.merge(chave(BlockPos.getX(c), BlockPos.getZ(c)), BlockPos.getY(c), Math::max);
				}
			}
			for (Avioes.PecaSolta s : this.cena.avioes().pecas()) {
				for (long c : s.celulas()) {
					celulasDoAviao++;
					topoDoAviao.merge(chave(BlockPos.getX(c), BlockPos.getZ(c)), BlockPos.getY(c), Math::max);
				}
			}
			for (Map.Entry<Long, Integer> e : topoDoAviao.entrySet()) {
				int x = (int) (e.getKey() >> 32);
				int z = (int) (long) e.getKey();
				if (this.dentro(x, z) && e.getValue() >= this.alto[this.i(x, z)]) {
					int i = this.i(x, z);
					this.alto[i] = e.getValue();
					this.cor[i] = (this.q.noFogo(x, z) ? AVIAO_QUEIMADO : AVIAO).getRGB();
					this.marca[i] |= DO_AVIAO;
				}
			}
			for (Avioes.PecaSolta j : this.cena.jogados()) {
				for (long c : j.celulas()) {
					int x = BlockPos.getX(c);
					int z = BlockPos.getZ(c);
					if (this.dentro(x, z) && BlockPos.getY(c) >= this.alto[this.i(x, z)]) {
						this.alto[this.i(x, z)] = BlockPos.getY(c);
						this.cor[this.i(x, z)] = (this.q.noFogo(x, z) ? AVIAO_QUEIMADO : JOGADO).getRGB();
					}
				}
			}
			for (Avioes.Miudo m : this.cena.avioes().miudos()) {
				if (this.dentro(m.x(), m.z()) && m.y() >= this.alto[this.i(m.x(), m.z())]) {
					this.alto[this.i(m.x(), m.z())] = m.y();
					this.cor[this.i(m.x(), m.z())] = MIUDO.getRGB();
				}
			}
			for (QuedasNaMetropole.Monte m : this.cena.montes()) {
				if (this.dentro(m.x(), m.z()) && m.y() >= this.alto[this.i(m.x(), m.z())]) {
					this.alto[this.i(m.x(), m.z())] = m.y();
					this.cor[this.i(m.x(), m.z())] = (m.bloco() == 1 ? ENTULHO : m.bloco() == 2 ? CHAO_QUEIMADO : CHAO).getRGB();
				}
			}
		}
		this.medidas.put("colunas_do_nucleo", String.valueOf(nucleo));
		this.medidas.put("colunas_de_monte", String.valueOf(montes));
		this.medidas.put("colunas_queimadas_fora_do_nucleo", String.valueOf(queimadas));
		this.medidas.put("colunas_de_lote_rebaixadas", String.valueOf(arrasadas));
		this.medidas.put("materiais_do_nucleo", materiais.toString());
		this.medidas.put("celulas_do_aviao", String.valueOf(celulasDoAviao));
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	static Color corDaPeca(Peca p) {
		return switch (p) {
			case CONCRETO, PAREDE, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, PILAR, FAIXA, BASE, PISO, TELHADO, CHAMINE, LAJE_DE_CONCRETO -> CONCRETO;
			case PAREDE_GASTA -> GASTO;
			case TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE -> TELHA;
			case VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, VIDRO_FUME -> VIDRO;
			case VIGA_X, VIGA_Y, VIGA_Z, VERGALHAO, CHAPA, GRADE_X, GRADE_Z -> ACO;
			case ENTULHO, ENTULHO_LAJE -> ENTULHO;
			case CHAO -> CHAO;
			case CALCADA -> CALCADA;
			case ASFALTO, VAGA -> PISTA;
			case QUEIMADO -> QUEIMADO;
			case TRONCO -> new Color(92, 72, 52);
			default -> new Color(150, 150, 150);
		};
	}

	static Color corDoMaterial(Material m) {
		return switch (m) {
			case ASFALTO_RACHADO -> PISTA;
			case CALCADA -> CALCADA;
			case CHAO -> CHAO;
			case TERRA -> TERRA;
			case COBERTURA -> AREIA;
			case CONCRETO_QUEIMADO -> QUEIMADO;
			case CHAO_QUEIMADO -> CHAO_QUEIMADO;
			case LAJE_RACHADA -> LAJE_RACHADA;
			case CONCRETO_RACHADO -> RACHADO;
			case VIGA -> ACO;
			default -> ENTULHO;
		};
	}

	// ========================================================================================================= as medidas
	/**
	 * As MEDIDAS da queda (as mesmas antes e depois): as classes dos prédios; ao longo do deslize (de T a S, a cada 2 blocos), a largura do
	 * DESTRUÍDO (as colunas que a obra reescreveu, o lote rebaixado em 3 ou mais pelo corte e o avião) na reta de través, até 80 de cada
	 * lado, com a mediana, o máximo e o desvio dela (o "constante" da estrada de terra); o leque (a largura no último quarto contra a do
	 * primeiro); o queimado (as colunas e o contorno: o perímetro ao quadrado sobre a área, 4π no círculo); os pedaços do avião.
	 */
	void medir() {
		Map<String, Integer> classes = new TreeMap<>();
		for (Corte co : this.q.cortes()) {
			classes.merge(co.classe().letra, 1, Integer::sum);
		}
		this.medidas.put("classes", classes.toString());
		if (this.q.jeito() != QuedaNaMetropole.Jeito.MERGULHO && this.q.sParada() > this.q.sToque() + 4) {
			double[] t = this.q.toque();
			double[] f = this.q.rumoDoDeslize();
			double comp = this.q.sParada() - this.q.sToque();
			List<Double> larguras = new ArrayList<>();
			for (double a = 0; a <= comp; a += 2) {
				int n = 0;
				for (double l = -80; l <= 80; l += 1) {
					int x = (int) Math.floor(t[0] + f[0] * a - f[1] * l);
					int z = (int) Math.floor(t[2] + f[1] * a + f[0] * l);
					if (this.dentro(x, z) && (this.marca[this.i(x, z)] & (DESTRUIDO | DO_AVIAO)) != 0) {
						n++;
					}
				}
				larguras.add((double) n);
			}
			List<Double> ord = new ArrayList<>(larguras);
			ord.sort(null);
			double media = 0;
			for (double v : larguras) {
				media += v;
			}
			media /= larguras.size();
			double var = 0;
			for (double v : larguras) {
				var += (v - media) * (v - media);
			}
			int quarto = Math.max(1, larguras.size() / 4);
			double comeco = 0;
			double fim = 0;
			for (int k = 0; k < quarto; k++) {
				comeco += larguras.get(k);
				fim += larguras.get(larguras.size() - 1 - k);
			}
			this.medidas.put("largura_da_faixa", String.format(Locale.ROOT, "mediana %.0f, max %.0f, desvio %.1f (variação %.2f)", ord.get(ord.size() / 2),
					ord.get(ord.size() - 1), Math.sqrt(var / larguras.size()), Math.sqrt(var / larguras.size()) / Math.max(1, media)));
			this.medidas.put("leque", String.format(Locale.ROOT, "o começo %.1f, o fim %.1f (razão %.2f)", comeco / quarto, fim / quarto,
					fim / Math.max(1, comeco)));
		} else {
			this.medidas.put("largura_da_faixa", "-");
			this.medidas.put("leque", "-");
		}
		// o queimado: as colunas e o contorno
		int area = 0;
		int perimetro = 0;
		for (int z = this.z0; z < this.z0 + this.h; z++) {
			for (int x = this.x0; x < this.x0 + this.w; x++) {
				if ((this.marca[this.i(x, z)] & QUEIMADA) == 0) {
					continue;
				}
				area++;
				int[][] viz = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
				for (int[] v : viz) {
					int xx = x + v[0];
					int zz = z + v[1];
					if (!this.dentro(xx, zz) || (this.marca[this.i(xx, zz)] & QUEIMADA) == 0) {
						perimetro++;
					}
				}
			}
		}
		this.medidas.put("queimado", String.format(Locale.ROOT, "%d colunas, o contorno %.1f (o círculo, 12,6)", area,
				area == 0 ? 0 : (double) perimetro * perimetro / area));
		int destruidas = 0;
		for (byte b : this.marca) {
			destruidas += (b & (DESTRUIDO | DO_AVIAO)) != 0 ? 1 : 0;
		}
		this.medidas.put("colunas_destruidas", String.valueOf(destruidas));
		if (this.cena != null) {
			QuedasNaMetropole.Medidas md = this.cena.medidas();
			int maior = 0;
			String daMaior = "";
			int pedacos = 0;
			for (QuedasNaMetropole.Posta p : md.onde()) {
				if ("fuselagem".equals(p.naCena()) || "nariz".equals(p.naCena()) || "tonel_da_asa".equals(p.naCena())) {
					pedacos++;
				}
			}
			int alturaDoAviao = 0;
			for (Avioes.Secao s : this.cena.avioes().secoes()) {
				int minY = Integer.MAX_VALUE;
				int maxY = Integer.MIN_VALUE;
				for (long c : s.celulas()) {
					minY = Math.min(minY, BlockPos.getY(c));
					maxY = Math.max(maxY, BlockPos.getY(c));
				}
				if (s.celulas().size() > maior) {
					maior = s.celulas().size();
					daMaior = s.carro().tipo().name().toLowerCase(Locale.ROOT);
				}
				if (!s.celulas().isEmpty()) {
					alturaDoAviao = Math.max(alturaDoAviao, maxY - minY + 1);
				}
			}
			this.medidas.put("aviao", String.format(Locale.ROOT, "%s, %d de %d seções postas (%d da fuselagem), a cauda %s, a maior seção %d células (%s), "
					+ "a mais alta %d blocos, %d peças, %d miúdos, %d jogados", md.jeito(), md.postas(), md.pedidas(), pedacos, md.cauda(), maior, daMaior,
					alturaDoAviao, this.cena.avioes().pecas().size(), this.cena.avioes().miudos().size(), this.cena.jogados().size()));
			List<Map.Entry<String, Integer>> rs = new ArrayList<>(md.recusas().entrySet());
			rs.sort((a, b) -> b.getValue() - a.getValue());
			this.medidas.put("recusas_da_cena", rs.subList(0, Math.min(8, rs.size())).toString());
		}
	}

	// ========================================================================================================= o desenho
	/** O PNG da janela {x0, z0, x1, z1} do mapa, 'px' pixels por bloco, com o título. */
	void desenhar(Path arquivo, int[] janela, int px, String titulo) throws IOException {
		int jx0 = Math.max(this.x0, janela[0]);
		int jz0 = Math.max(this.z0, janela[1]);
		int jx1 = Math.min(this.x0 + this.w - 1, janela[2]);
		int jz1 = Math.min(this.z0 + this.h - 1, janela[3]);
		int largura = (jx1 - jx0 + 1) * px;
		int topo = 40;
		BufferedImage img = new BufferedImage(largura, (jz1 - jz0 + 1) * px + topo, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = img.createGraphics();
		g.setColor(FUNDO);
		g.fillRect(0, 0, img.getWidth(), img.getHeight());
		int base = this.planta.chaoDaPlanta(this.q.metropole().x(), this.q.metropole().z());
		for (int z = jz0; z <= jz1; z++) {
			for (int x = jx0; x <= jx1; x++) {
				int k = this.i(x, z);
				int a = this.alto[k];
				// a sombra: a luz do noroeste (o vizinho de cima e da esquerda mais alto escurece), e o alto clareia de leve
				int an = this.dentro(x - 1, z - 1) ? this.alto[this.i(x - 1, z - 1)] : a;
				double f = 1 + 0.07 * Math.max(-6, Math.min(6, a - an));
				f *= 0.86 + 0.20 * Math.max(0, Math.min(1, (a - base) / 70.0));
				Color c = new Color(this.cor[k]);
				int rr = (int) Math.max(0, Math.min(255, c.getRed() * f));
				int gg = (int) Math.max(0, Math.min(255, c.getGreen() * f));
				int bb = (int) Math.max(0, Math.min(255, c.getBlue() * f));
				g.setColor(new Color(rr, gg, bb));
				g.fillRect((x - jx0) * px, (z - jz0) * px + topo, px, px);
			}
		}
		// T e S, pequenos (o jogo não tem: só para achar)
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setStroke(new BasicStroke(2f));
		double[] t = this.q.toque();
		double[] s = this.q.parada();
		g.setColor(new Color(0x1050E0));
		g.drawOval((int) ((t[0] - jx0) * px) - 6, (int) ((t[2] - jz0) * px) + topo - 6, 12, 12);
		g.setColor(new Color(0xE01010));
		g.drawOval((int) ((s[0] - jx0) * px) - 6, (int) ((s[2] - jz0) * px) + topo - 6, 12, 12);
		g.setColor(Color.BLACK);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
		g.drawString(titulo, 6, 16);
		g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
		g.drawString(String.format(Locale.ROOT, "T (azul) e S (vermelho); 1 bloco = %d px; %s", px, this.medidas.getOrDefault("classes", "")), 6, 32);
		g.dispose();
		ImageIO.write(img, "png", arquivo.toFile());
	}
}
