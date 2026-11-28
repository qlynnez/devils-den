package com.devilsden.criaturas.noite;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;

import org.jetbrains.annotations.Nullable;

/**
 * O REGISTRO DA NOITE (a V5, pacote 1, 20/11/2026; o pedido da V5, 4.13): cada coisa que o diretor faz vira uma linha do log
 * ({@code [noite] ...}, sempre) e, com o {@code /dd criatura registrar NOME} ligado, uma linha do CSV {@code saida/NOME/noite.csv} (o
 * pacote 2 calibra por ele). As colunas ({@link #CABECALHO}): a hora do relógio da máquina, o tique do jogo, o relógio do dia, o dia, o
 * degrau da noite, o jogador, o evento, a distância (da criatura ao jogador), a luz de bloco e a do céu nos pés do jogador, a fome, a vida, a
 * intensidade e o detalhe; e, desde o pacote 2 (20/11/2026), o lugar do jogador (x, y, z: as arenas do jogador sintético e as noites
 * medidas se separam por ele).
 * <p>
 * Os eventos: {@code plano}, {@code chamado}, {@code pressagio}, {@code sinal}, {@code alarme_falso}, {@code aviso}, {@code revelacao},
 * {@code vulto}, {@code vulto_saiu}, {@code nascimento}, {@code contato}, {@code sumiu}, {@code pista}, {@code contida}, {@code solta},
 * {@code enterrar}, {@code atordoamento}, {@code volta}, {@code brecha} (a V4 chama {@link DiretorDaNoite#brechaAberta}), {@code medo},
 * {@code escuridao}, {@code queda_do_vento}, {@code morte}, {@code titulo}, {@code fim_da_noite}, {@code kit}, {@code conquista},
 * {@code sem_lugar}, {@code memoria}; desde 28/11/2026, {@code vulto_recuou} (a J4: o vulto recua do calor do fogo antes de ir) e os do
 * susto que mata no escuro (a J3, a {@code MetaDoSusto}): {@code susto_aviso}, {@code susto}, {@code susto_escapou} e {@code susto_morte}.
 * O modo de medida (o pacote 2, {@link ModoDeMedida}) acrescenta {@code golpe_virtual}, {@code morte_virtual}, {@code morte_cancelada},
 * {@code presa} e, desde a J3, {@code susto_virtual}; com ele ligado, a vida é a que vale (a do jogo menos o dano virtual).
 */
public final class RegistroDaNoite {
	public static final String CABECALHO = "hora,tique,relogio,dia,degrau,jogador,evento,distancia,luz_bloco,luz_ceu,fome,vida,intensidade,detalhe,x,y,z";
	private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

	@Nullable
	private static Path arquivo;

	private RegistroDaNoite() {
	}

	/** Liga o CSV em {@code arquivo} (cria a pasta e o cabeçalho se o arquivo é novo). */
	public static synchronized void ligar(Path novo) throws IOException {
		Files.createDirectories(novo.getParent());
		if (!Files.exists(novo)) {
			Files.writeString(novo, CABECALHO + "\n", StandardCharsets.UTF_8);
		}
		arquivo = novo;
	}

	public static synchronized void desligar() {
		arquivo = null;
	}

	@Nullable
	public static synchronized Path arquivo() {
		return arquivo;
	}

	/**
	 * Uma linha: o evento do jogador (ou do mundo, sem jogador).
	 *
	 * @param distancia a distância da criatura ao jogador, ou um número negativo (sem distância)
	 */
	public static void evento(ServerLevel level, @Nullable ServerPlayer jogador, int degrau, float intensidade, String evento, double distancia,
			String detalhe) {
		long dt = level.getDayTime();
		String nome = jogador == null ? "-" : jogador.getGameProfile().getName();
		String dist = distancia < 0 ? "" : String.format(Locale.ROOT, "%.1f", distancia);
		int luzBloco = -1;
		int luzCeu = -1;
		int fome = -1;
		float vida = -1F;
		if (jogador != null) {
			BlockPos p = jogador.blockPosition();
			luzBloco = level.getBrightness(LightLayer.BLOCK, p);
			luzCeu = level.getBrightness(LightLayer.SKY, p);
			fome = jogador.getFoodData().getFoodLevel();
			vida = ModoDeMedida.vida(jogador);
		}
		DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[noite] %s %s (relógio %d, N%d, dist %s, luz %d/%d, intensidade %.0f): %s",
				evento, nome, JanelaDaNoite.relogio(dt), degrau, dist.isEmpty() ? "-" : dist, luzBloco, luzCeu, intensidade, detalhe));
		Path p = arquivo();
		if (p == null) {
			return;
		}
		String onde = jogador == null ? ",," : String.format(Locale.ROOT, "%.1f,%.1f,%.1f", jogador.getX(), jogador.getY(), jogador.getZ());
		String linha = String.format(Locale.ROOT, "%s,%d,%d,%d,%d,%s,%s,%s,%d,%d,%d,%.1f,%.1f,\"%s\",%s%n", LocalTime.now().format(HORA),
				level.getGameTime(), JanelaDaNoite.relogio(dt), JanelaDaNoite.noite(dt), degrau, nome, evento, dist, luzBloco, luzCeu, fome, vida,
				intensidade, detalhe.replace('"', '\''), onde);
		try {
			Files.writeString(p, linha, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			DevilsDenCriaturas.LOGGER.warn("[noite] o registro não gravou em {}: {}", p, e.toString());
		}
	}
}
