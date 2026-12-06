package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.som.CatalogoDosSons;
import com.devilsden.criaturas.som.CatalogoDosSons.Camada;
import com.devilsden.criaturas.som.CatalogoDosSons.Som;
import com.devilsden.criaturas.som.VozDaCriatura;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/**
 * OS SONS DA CRIATURA (a V6, 20/11/2026; a {@code lista-v6.md}, as provas): os arquivos (todo .ogg mono, 44,1 kHz, curto, com a linha de
 * crédito; nenhum arquivo da música do trailer), o {@code sounds.json} igual ao catálogo do Java, as legendas nas duas línguas, e a voz pelo
 * genoma em 10.000 genomas (o tom, a fatia do timbre da família, a silenciosa muda a 8 blocos, as camadas pela distância, a curva sem pulo,
 * o subconjunto, os 16 alarmes). Sem o jogo: os .ogg lidos pelos cabeçalhos do Ogg Vorbis.
 */
class SonsDaCriaturaTest {
	static final Path ASSETS = Paths.get("src", "main", "resources", "assets", "devilsden_criaturas");
	static final Path SONS = ASSETS.resolve("sounds");
	static final Path LISTA = Paths.get("..", "..", "lab", "criaturas", "sons_da_criatura.json");
	static final int GENOMAS = 10_000;
	/** A voz e os outros cortes: até 2,0 s; as camadas longas (o chamado e o presságio do diretor) até 4,0 s; o curto (o passo) desde 0,10 s. */
	static final double CURTO_MAXIMO = 2.0;
	static final double LONGO_MAXIMO = 4.0;
	static final double MINIMO = 0.10;
	/** Os sons do ElevenLabs de 05/12/2026 (fora da pasta criatura/: os mobs do Nether e as criaturas novas): até 5,0 s (o SonsElevenTest). */
	static final double ELEVEN_MAXIMO = 5.0;

	record Ogg(int canais, int taxa, double duracao) {
	}

	/** O cabeçalho de identificação do Vorbis (o 1º pacote) e a posição do último pacote (a duração). */
	static Ogg ler(Path p) throws IOException {
		byte[] b = Files.readAllBytes(p);
		assertTrue(b.length > 64 && b[0] == 'O' && b[1] == 'g' && b[2] == 'g' && b[3] == 'S', p + ": não é Ogg");
		int segmentos = b[26] & 0xFF;
		int carga = 27 + segmentos;
		assertEquals(1, b[carga], p + ": o 1º pacote não é o cabeçalho do Vorbis");
		assertEquals("vorbis", new String(b, carga + 1, 6, StandardCharsets.US_ASCII), p + ": não é Vorbis");
		ByteBuffer bb = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
		int canais = b[carga + 11] & 0xFF;
		int taxa = bb.getInt(carga + 12);
		int ultima = -1;
		for (int i = b.length - 27; i >= 0; i--) {
			if (b[i] == 'O' && b[i + 1] == 'g' && b[i + 2] == 'g' && b[i + 3] == 'S') {
				ultima = i;
				break;
			}
		}
		long amostras = bb.getLong(ultima + 6);
		return new Ogg(canais, taxa, amostras / (double) taxa);
	}

	static List<Path> oggs() throws IOException {
		try (Stream<Path> s = Files.walk(SONS)) {
			return s.filter(p -> p.toString().endsWith(".ogg")).sorted().toList();
		}
	}

	static String relativo(Path p) {
		return SONS.relativize(p).toString().replace('\\', '/');
	}

	static JsonObject json(Path p) throws IOException {
		return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/** As linhas de crédito: o arquivo → a linha. */
	static Map<String, String> creditos() throws IOException {
		Map<String, String> m = new HashMap<>();
		for (String l : Files.readAllLines(SONS.resolve("creditos.txt"), StandardCharsets.UTF_8)) {
			if (l.isBlank() || l.startsWith("#")) {
				continue;
			}
			String arquivo = l.substring(0, l.indexOf(" | ")).trim();
			assertNull(m.put(arquivo, l), "duas linhas de crédito para " + arquivo);
		}
		return m;
	}

	/** Os arquivos de cada evento do sounds.json, na ordem das entradas. */
	static Map<String, List<String>> entradas(JsonObject sons) {
		Map<String, List<String>> m = new HashMap<>();
		for (Map.Entry<String, JsonElement> e : sons.entrySet()) {
			List<String> l = new ArrayList<>();
			for (JsonElement x : e.getValue().getAsJsonObject().getAsJsonArray("sounds")) {
				l.add(x.getAsJsonObject().get("name").getAsString());
			}
			m.put(e.getKey(), l);
		}
		return m;
	}

	@Test
	void todoOggMonoCurtoComACreditoEMaisNada() throws IOException {
		Map<String, String> creditos = creditos();
		Set<String> longas = new HashSet<>();
		Map<String, List<String>> ent = entradas(json(ASSETS.resolve("sounds.json")));
		for (Som s : new Som[] {Som.DIRETOR_CHAMADO, Som.DIRETOR_PRESSAGIO}) {
			for (String n : ent.get(s.evento(Camada.LONGE))) {
				longas.add(n.substring(n.indexOf(':') + 1) + ".ogg");
			}
		}
		List<Path> arquivos = oggs();
		assertTrue(arquivos.size() >= 100, "os .ogg: " + arquivos.size());
		int elevenlabs = 0;
		for (Path p : arquivos) {
			Ogg o = ler(p);
			String r = relativo(p);
			assertEquals(1, o.canais(), r + ": o som com posição é MONO");
			assertEquals(44100, o.taxa(), r);
			double teto = !r.startsWith("criatura/") ? ELEVEN_MAXIMO : longas.contains(r) ? LONGO_MAXIMO : CURTO_MAXIMO;
			assertTrue(o.duracao() >= MINIMO && o.duracao() <= teto, String.format(Locale.ROOT, "%s: %.2f s (de %.2f a %.1f)", r, o.duracao(), MINIMO, teto));
			String linha = creditos.get(r);
			assertNotNull(linha, r + ": sem a linha de crédito");
			assertTrue(linha.contains("origem: ") && linha.contains("autor: ") && linha.contains("licença: ") && linha.contains("data: "),
					r + ": a linha de crédito incompleta");
			if (linha.contains("ElevenLabs")) {
				assertTrue(linha.contains("crédito: elevenlabs.io"), r + ": o ElevenLabs pede o crédito \"elevenlabs.io\"");
				elevenlabs++;
			}
		}
		Set<String> nomes = new HashSet<>();
		for (Path p : arquivos) {
			nomes.add(relativo(p));
		}
		for (String c : creditos.keySet()) {
			assertTrue(nomes.contains(c), "a linha de crédito sem arquivo: " + c);
		}
		System.out.printf(Locale.ROOT, "[v6] %d .ogg, %d do ElevenLabs (com o crédito), %d longas%n", arquivos.size(), elevenlabs, longas.size());
	}

	@Test
	void nenhumArquivoDaMusicaDoTrailer() throws IOException {
		String creditos = Files.readString(SONS.resolve("creditos.txt"), StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
		String lista = Files.readString(LISTA, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
		for (String proibido : new String[] {"bonesaw", "ghostemane"}) {
			for (Path p : oggs()) {
				assertFalse(relativo(p).toLowerCase(Locale.ROOT).contains(proibido), relativo(p));
			}
			assertFalse(creditos.contains(proibido), "os créditos citam a música do trailer");
			assertFalse(lista.contains(proibido), "a lista cita a música do trailer");
		}
		for (Path p : oggs()) {
			assertTrue(ler(p).duracao() <= 5.0, relativo(p) + ": mais longo que qualquer tomada de efeito");
		}
	}

	@Test
	void oSoundsJsonEOCatalogoSaoOMesmo() throws IOException {
		JsonObject sons = json(ASSETS.resolve("sounds.json"));
		// os eventos da criatura (o catálogo) mais os provisórios das criaturas novas (04/12/2026: o SonsDasNovas, por referência ao jogo)
		Set<String> esperados = new TreeSet<>(CatalogoDosSons.eventos());
		esperados.addAll(com.devilsden.criaturas.novas.comum.SonsDasNovas.EVENTOS);
		assertEquals(esperados, new TreeSet<>(sons.keySet()), "os eventos do sounds.json e os do Java");
		Set<String> usados = new HashSet<>();
		for (Som s : Som.values()) {
			List<String> antes = null;
			for (Camada c : s.camadas()) {
				JsonObject ev = sons.getAsJsonObject(s.evento(c));
				assertEquals(s.legenda(), ev.get("subtitle").getAsString(), s.evento(c));
				List<String> cortes = new ArrayList<>();
				for (JsonElement x : ev.getAsJsonArray("sounds")) {
					JsonObject e = x.getAsJsonObject();
					String nome = e.get("name").getAsString();
					if (e.has("type") && "event".equals(e.get("type").getAsString())) {
						// a última reserva: o som do jogo por referência ao evento, nunca o Warden nem o sculk
						assertFalse(nome.contains("warden") || nome.contains("sculk"), nome + ": o Warden e o sculk não entram");
						cortes.add(nome);
						continue;
					}
					assertTrue(nome.startsWith("devilsden_criaturas:criatura/" + c.nome() + "/"), nome + " fora da pasta da camada");
					String arquivo = nome.substring(nome.indexOf(':') + 1) + ".ogg";
					assertTrue(Files.isRegularFile(SONS.resolve(arquivo)), "falta " + arquivo);
					usados.add(arquivo);
					int aten = s.doDiretor() ? 16 : c.atenuacao();
					assertEquals(aten, e.get("attenuation_distance").getAsInt(), nome + " em " + s.evento(c));
					// a entrada k é a k-ésima: o peso 1 em todas (a escolha da voz e do alarme pelo índice)
					assertFalse(e.has("weight"), nome + ": o peso tem de ser 1");
					cortes.add(arquivo.substring(arquivo.lastIndexOf('/') + 1) + "@" + (e.has("pitch") ? e.get("pitch").getAsFloat() : 1.0F));
				}
				assertFalse(cortes.isEmpty(), s.evento(c));
				if (antes != null) {
					assertEquals(antes, cortes, s.nome() + ": as camadas têm os mesmos cortes na mesma ordem (o índice vale nas 3)");
				}
				antes = cortes;
			}
		}
		for (Path p : oggs()) {
			// os da criatura da noite; os do ElevenLabs de 05/12/2026 (fora da criatura/) o SonsElevenTest confere
			if (relativo(p).startsWith("criatura/")) {
				assertTrue(usados.contains(relativo(p)), relativo(p) + ": nenhum evento o usa");
			}
		}
		// a lista do lab tem os mesmos eventos (o dado que gera o sounds.json)
		Set<String> daLista = new TreeSet<>();
		for (Map.Entry<String, JsonElement> e : json(LISTA).getAsJsonObject("eventos").entrySet()) {
			for (JsonElement c : e.getValue().getAsJsonObject().getAsJsonArray("camadas")) {
				daLista.add("criatura." + e.getKey() + "." + c.getAsString());
			}
		}
		assertEquals(new TreeSet<>(CatalogoDosSons.eventos()), daLista, "os eventos da lista do lab e os do Java");
	}

	/**
	 * Os sons das criaturas novas (04/12/2026; a especificação 08, seção 1; desde 05/12/2026, os do ElevenLabs): os ids do
	 * {@code SonsDasNovas}, os da lista do lab ({@code lab/criaturas/sons_das_novas.json}) e os do {@code sounds.json} são os mesmos; o
	 * evento com o "pedido" tem as variações do pedido (as pastas {@code dragao/}, {@code gargula/} e {@code anjo/}), .ogg que
	 * existem, com o volume da lista; o PROVISÓRIO (o "jogo") é UMA referência a um evento do jogo ({@code "type": "event"}), nunca o
	 * Warden nem o sculk; a legenda existe nas duas línguas.
	 */
	@Test
	void osSonsDasNovasSaoOsDoElevenOuReferenciasDoJogo() throws IOException {
		JsonObject sons = json(ASSETS.resolve("sounds.json"));
		JsonObject lista = json(LISTA.resolveSibling("sons_das_novas.json")).getAsJsonObject("eventos");
		JsonObject pedidos = json(LISTA.resolveSibling("sons_eleven.json")).getAsJsonObject("pedidos");
		assertEquals(new TreeSet<>(com.devilsden.criaturas.novas.comum.SonsDasNovas.EVENTOS), new TreeSet<>(lista.keySet()), "o lab e o Java");
		int provisorios = 0;
		for (String nome : com.devilsden.criaturas.novas.comum.SonsDasNovas.EVENTOS) {
			JsonObject ev = sons.getAsJsonObject(nome);
			assertTrue(ev != null, "o sounds.json sem " + nome);
			assertEquals("subtitles.devilsden_criaturas." + nome, ev.get("subtitle").getAsString(), nome);
			JsonArray entradas = ev.getAsJsonArray("sounds");
			JsonObject doLab = lista.getAsJsonObject(nome);
			if (doLab.has("pedido")) {
				JsonObject p = pedidos.getAsJsonObject(doLab.get("pedido").getAsString());
				assertFalse(p.has("pendente"), nome + ": aponta um pedido pendente");
				assertEquals(p.get("variacoes").getAsInt(), entradas.size(), nome + ": as variações do pedido");
				float volume = doLab.has("volume") ? doLab.get("volume").getAsFloat() : 1.0F;
				for (int k = 0; k < entradas.size(); k++) {
					JsonObject e = entradas.get(k).getAsJsonObject();
					assertFalse(e.has("type"), nome + ": o som do ElevenLabs é arquivo, não referência");
					assertEquals("devilsden_criaturas:" + p.get("destino").getAsString() + (k + 1), e.get("name").getAsString(), nome);
					assertTrue(Files.isRegularFile(SONS.resolve(p.get("destino").getAsString() + (k + 1) + ".ogg")), nome + ": falta o .ogg " + k);
					assertEquals(volume, e.has("volume") ? e.get("volume").getAsFloat() : 1.0F, 1e-6, nome + ": o volume");
				}
			} else {
				provisorios++;
				assertEquals(1, entradas.size(), nome);
				JsonObject e = entradas.get(0).getAsJsonObject();
				assertEquals("event", e.get("type").getAsString(), nome + ": o provisório é só a referência ao evento do jogo");
				String alvo = e.get("name").getAsString();
				assertTrue(alvo.startsWith("minecraft:") && !alvo.contains("warden") && !alvo.contains("sculk"), nome + " -> " + alvo);
				assertEquals(doLab.get("jogo").getAsString(), alvo, nome + ": o lab e o sounds.json");
			}
			for (String lingua : new String[] {"pt_br", "en_us"}) {
				JsonObject lang = json(ASSETS.resolve("lang").resolve(lingua + ".json"));
				assertTrue(lang.has("subtitles.devilsden_criaturas." + nome), lingua + ": falta a legenda de " + nome);
			}
		}
		// 05/12/2026: o pedido 31 (o anjo.morte) não veio no zip; só ele segue provisório
		assertEquals(1, provisorios, "os eventos ainda provisórios");
	}

	@Test
	void cadaLegendaNasDuasLinguas() throws IOException {
		for (String lingua : new String[] {"pt_br", "en_us"}) {
			JsonObject lang = json(ASSETS.resolve("lang").resolve(lingua + ".json"));
			for (Som s : Som.values()) {
				assertTrue(lang.has(s.legenda()) && !lang.get(s.legenda()).getAsString().isBlank(), lingua + ": falta " + s.legenda());
			}
		}
	}

	@Test
	void aVozPeloGenomaEm10000() throws IOException {
		Map<String, List<String>> ent = entradas(json(ASSETS.resolve("sounds.json")));
		Random r = new Random(20261120L);
		int timbre = 0;
		int silenciosas = 0;
		int maiorAlarme = 0;
		Map<Som, Integer> faixas = new EnumMap<>(Som.class);
		Map<Som, Integer> passos = new EnumMap<>(Som.class);
		Map<Som, int[]> usoDaEntrada = new EnumMap<>(Som.class);
		int menorIntervalo = Integer.MAX_VALUE;
		int maiorIntervalo = 0;
		for (int i = 0; i < GENOMAS; i++) {
			Genoma g = Genomas.sortear(r.nextLong());
			VozDaCriatura v = VozDaCriatura.de(g);
			assertTrue(v.tom() >= 0.75F && v.tom() <= 1.25F, "o tom " + v.tom());
			for (long vez = 0; vez < 4; vez++) {
				float t = v.tomDaVez(vez);
				assertTrue(Math.abs(t / v.tom() - 1.0F) <= VozDaCriatura.TOM_DA_VEZ + 1e-6, "o tom da vez");
			}
			timbre += v.timbreDaFamilia() ? 1 : 0;
			silenciosas += v.silenciosa() ? 1 : 0;
			maiorAlarme = Math.max(maiorAlarme, v.alarme());
			faixas.merge(v.faixa(), 1, Integer::sum);
			passos.merge(v.passo(), 1, Integer::sum);
			// o subconjunto da faixa (as entradas da camada perto)
			int n = ent.get(v.faixa().evento(Camada.PERTO)).size();
			int[] sub = v.subconjunto(n);
			assertTrue(sub.length >= VozDaCriatura.SUBCONJUNTO_MINIMO && sub.length <= n, "o subconjunto " + sub.length + " de " + n);
			assertEquals(sub.length, new HashSet<>(java.util.Arrays.stream(sub).boxed().toList()).size(), "o subconjunto repete");
			int[] uso = usoDaEntrada.computeIfAbsent(v.faixa(), k -> new int[n]);
			for (int k : sub) {
				uso[k]++;
			}
			// nunca a mesma entrada duas vezes seguidas
			int ultima = -1;
			for (long vez = 0; vez < 30; vez++) {
				int k = v.entradaDaVoz(n, vez, ultima);
				assertTrue(k != ultima, "a mesma voz duas vezes seguidas");
				boolean noSub = false;
				for (int x : sub) {
					noSub |= x == k;
				}
				assertTrue(noSub, "a voz fora do subconjunto");
				ultima = k;
			}
			for (Fase f : Fase.values()) {
				int iv = v.intervalo(f, i);
				if (f == Fase.ESPREITA || f == Fase.PROCURA || f == Fase.CACA) {
					menorIntervalo = Math.min(menorIntervalo, iv);
					maiorIntervalo = Math.max(maiorIntervalo, iv);
				} else {
					assertEquals(-1, iv, f + " não tem a voz do relógio");
				}
			}
		}
		double fTimbre = timbre / (double) GENOMAS;
		double fSilenciosa = silenciosas / (double) GENOMAS;
		System.out.printf(Locale.ROOT, "[v6] o timbre da família %.1f%%; a silenciosa %.1f%%; as faixas %s; os passos %s; o intervalo de %d a %d tiques%n",
				100 * fTimbre, 100 * fSilenciosa, faixas, passos, menorIntervalo, maiorIntervalo);
		assertTrue(fTimbre >= 0.60 && fTimbre <= 0.80, "a fatia do timbre da família (60 a 80%): " + fTimbre);
		assertTrue(fSilenciosa >= 0.05 && fSilenciosa <= 0.10, "a silenciosa (5 a 10%): " + fSilenciosa);
		assertEquals(4, faixas.size(), "as 4 faixas");
		for (int c : faixas.values()) {
			assertTrue(c >= 0.15 * GENOMAS, "cada faixa em ≥ 15%");
		}
		assertEquals(3, passos.size(), "os 3 passos");
		assertTrue(menorIntervalo >= 23 && maiorIntervalo <= 557, "o intervalo " + menorIntervalo + " a " + maiorIntervalo);
		// nada com cara de padrão: nenhuma entrada da faixa em mais de 75% das criaturas da faixa
		for (Map.Entry<Som, int[]> e : usoDaEntrada.entrySet()) {
			for (int k = 0; k < e.getValue().length; k++) {
				double f = e.getValue()[k] / (double) faixas.get(e.getKey());
				assertTrue(f > 0.0 && f <= 0.75, e.getKey() + " a entrada " + k + " em " + f);
			}
		}
		// o alarme só dela: as 16 receitas, uma por valor do gene, todas distintas; o evento tem uma entrada por valor
		int nAlarmes = ent.get(Som.ALARME_PROPRIO.evento(Camada.PERTO)).size();
		assertEquals(maiorAlarme + 1, nAlarmes, "o alarme só dela: uma entrada por valor do gene");
		Set<Integer> receitas = new HashSet<>();
		for (int a = 0; a < nAlarmes; a++) {
			VozDaCriatura v = new VozDaCriatura(1L, 1.0F, Som.VOZ_GEMIDO, 1.0F, com.devilsden.criaturas.goals.caca.JeitoDaCaca.COMUM,
					Som.PASSO_SECO, Genoma.Andar.MEDIO, 1.0F, false, a);
			assertEquals(Som.ALARME_PROPRIO, v.somDoAlarme());
			assertEquals(v.entradaDoAlarme(nAlarmes, 0), v.entradaDoAlarme(nAlarmes, 99), "o alarme só dela é sempre o mesmo");
			receitas.add(v.entradaDoAlarme(nAlarmes, 0));
		}
		assertEquals(nAlarmes, receitas.size(), "os alarmes só dela distintos");
	}

	@Test
	void asCamadasPelaDistanciaEACurvaSemPulo() {
		assertEquals(Camada.PERTO, VozDaCriatura.camada(0.0));
		assertEquals(Camada.PERTO, VozDaCriatura.camada(15.99));
		assertEquals(Camada.MEDIO, VozDaCriatura.camada(16.0));
		assertEquals(Camada.MEDIO, VozDaCriatura.camada(31.99));
		assertEquals(Camada.LONGE, VozDaCriatura.camada(32.0));
		assertEquals(Camada.LONGE, VozDaCriatura.camada(96.0));
		assertNull(VozDaCriatura.camada(96.01));
		assertNull(VozDaCriatura.camada(Som.BOTE, 40.0), "o bote não tem a camada longe");
		assertNull(VozDaCriatura.camada(Som.PASSO_MOLHADO, 20.0), "o passo só perto");
		assertEquals(Camada.LONGE, VozDaCriatura.camada(Som.VOZ_GEMIDO, 60.0));
		// o ganho que sai (o volume × a atenuação linear da camada) segue a curva: sem pulo nas trocas e sempre caindo
		double antes = Double.MAX_VALUE;
		for (double d = 1.0; d <= 95.0; d += 0.25) {
			Camada c = VozDaCriatura.camada(d);
			double ganho = VozDaCriatura.volume(d, c.atenuacao()) * (1.0 - d / c.atenuacao());
			assertTrue(ganho <= antes + 1e-9, "o nível sobe em " + d);
			antes = ganho;
		}
		for (double troca : new double[] {VozDaCriatura.PERTO_ATE, VozDaCriatura.MEDIO_ATE}) {
			double a = troca - 1e-6;
			Camada ca = VozDaCriatura.camada(a);
			Camada cb = VozDaCriatura.camada(troca);
			double ga = VozDaCriatura.volume(a, ca.atenuacao()) * (1.0 - a / ca.atenuacao());
			double gb = VozDaCriatura.volume(troca, cb.atenuacao()) * (1.0 - troca / cb.atenuacao());
			assertTrue(Math.abs(20 * Math.log10(ga / gb)) <= 1.5, "o pulo na troca de " + troca + " blocos");
		}
		assertEquals(0.0F, VozDaCriatura.volume(96.0, 96));
		// a silenciosa: nada a 8 blocos ou mais; as outras até 96
		VozDaCriatura silenciosa = new VozDaCriatura(1L, 1.0F, Som.VOZ_GEMIDO, 1.0F, com.devilsden.criaturas.goals.caca.JeitoDaCaca.SILENCIOSA,
				Som.PASSO_SECO, Genoma.Andar.MEDIO, 1.0F, true, 0);
		assertTrue(silenciosa.audivel(7.99));
		assertFalse(silenciosa.audivel(8.0));
		VozDaCriatura comum = new VozDaCriatura(1L, 1.0F, Som.VOZ_GEMIDO, 1.0F, com.devilsden.criaturas.goals.caca.JeitoDaCaca.BARULHENTA,
				Som.PASSO_SECO, Genoma.Andar.MANCO, 1.0F, true, 0);
		assertTrue(comum.audivel(95.0));
		assertFalse(comum.audivel(96.5));
		// o passo: o manco alterna; o comprimento de 0,6 a 1,8 bloco em qualquer escala da V2 (0,70 a 1,40)
		assertTrue(comum.comprimentoDoPasso(0) != comum.comprimentoDoPasso(1), "o manco alterna");
		Random r = new Random(7L);
		for (int i = 0; i < 2000; i++) {
			VozDaCriatura v = VozDaCriatura.de(Genomas.sortear(r.nextLong()));
			for (long n = 0; n < 2; n++) {
				float c = v.comprimentoDoPasso(n);
				assertTrue(c >= 0.6F && c <= 1.8F, "o passo " + c);
				// na caçada (5 a 6 blocos/s) a cadência fica abaixo de 5 passos por segundo
				assertTrue(5.8 / v.comprimentoDoPasso(n, 5.8) <= 5.0, "a cadência na caçada");
				assertEquals(c, v.comprimentoDoPasso(n, 2.0), 1e-6F, "devagar, o passo de base");
			}
			assertTrue(v.tomDoMaterial() >= 0.73F && v.tomDoMaterial() <= 0.83F, "o tom do material");
		}
	}
}
