package com.devilsden.criaturas.noite;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * OS PARÂMETROS DO DIRETOR DA NOITE (a V5, pacote 1, 20/11/2026; a família V-d): todos os números do diretor num lugar só, cada um uma
 * PROPOSTA (o plano da Alpha, 2.1, a tabela "Os números PROPOSTOS"; a lista {@code lista-v5.md}). O pacote 2 (a calibração) os ajusta pelo CSV
 * do registro e pelo jogador sintético, e a tabela dos degraus ({@link #DEGRAUS}) vira um arquivo de dados (uma linha por degrau). O número
 * medido no jogo vale e se anota no doc 21.
 * <p>
 * Os tempos estão em TIQUES (20 por segundo) e as horas no relógio do dia (o {@code dayTime} módulo 24.000, a {@link JanelaDaNoite}); as
 * distâncias em blocos. As perguntas ao dono que seguem o padrão do plano até a resposta, cada uma trocável aqui: a Q11 (a caçada que não
 * para), a Q20 (a contagem e as conquistas), a Q21 (a 1ª noite encenada e o kit), a Q22 (o que cai de noite dura até o dia) e a Q24 (a noite
 * pesada e a atração por ficar).
 */
public final class ParametrosDaNoite {
	public static final int SEGUNDO = 20;

	// ---------------------------------------------------------------- as horas
	/** A mente do diretor começa a olhar o jogador (antes do chamado). */
	public static final int MENTE_DE = 11_700;
	/** O chamado do crepúsculo: um som longe ~60 s antes das 13.000 (a hora de voltar ao abrigo; o som é da V6). */
	public static final int CHAMADO = 11_800;
	/** O presságio da noite pesada: o Medo manda o vento morrer no pôr do sol. */
	public static final int PRESSAGIO = 12_000;
	public static final int PRESSAGIO_SEGURA = 30 * SEGUNDO;
	/** O evento que passou há mais disto (o salto do relógio, o jogador que entrou depois) não dispara atrasado. */
	public static final int ATRASO_MAXIMO = 10 * SEGUNDO;

	// ---------------------------------------------------------------- a contagem e o degrau
	/** A noite que conta vai de 12.600 a 23.459 (10.860 tiques); a sequência só conta a noite com o jogador presente em ≥ 90% dela. */
	public static final int NOITE_DE = JanelaDaNoite.REVELACAO_INICIO;
	public static final int NOITE_ATE = JanelaDaNoite.FIM;
	public static final int TIQUES_DA_NOITE = NOITE_ATE - NOITE_DE + 1;
	public static final double PRESENCA_MINIMA = 0.90;
	/** O título "Noite N" às 13.000; o "Noite N sobrevivida" às 23.459. */
	public static final int TITULO_COMECO = JanelaDaNoite.CACADAS_INICIO;
	public static final int TITULO_FIM = JanelaDaNoite.FIM;
	/** Depois de uma noite em que ela o pegou, a seguinte vem um degrau abaixo, nunca abaixo deste (a N1 encenada é só a 1ª). */
	public static final int DEGRAU_DEPOIS_DA_MORTE_MIN = 2;
	public static final int DEGRAU_MAX = 99;

	// ---------------------------------------------------------------- a revelação (a N1)
	public static final int REVELACAO_DE = 12_650;
	/**
	 * A hora da revelação sai até as 12.880: pelo menos 15 s de busca antes das 13.200, com o passo da mente na fase do jogador (até 19
	 * tiques depois da hora; a 10ª onda: com 12.900, o mínimo era 14,05 s) (a rodada do A-11d, 22/11/2026: a sorteada às 13.066 caiu em
	 * "nenhum lugar serviu a tempo"; antes, até as 13.100). O mesmo sorteio (um só): o resto do plano não anda.
	 */
	public static final int REVELACAO_ATE = 12_880;
	public static final int REVELACAO_PERTO = 32;
	public static final int REVELACAO_LONGE = 48;
	/** Sem lugar à vista na faixa até o preferir da busca, ela alarga a faixa (a 7ª onda, o A-11: a 1ª noite sempre mostra). */
	public static final int REVELACAO_PERTO_LARGO = 24;
	public static final int REVELACAO_LONGE_LARGO = 64;
	/** Quanto tempo ela olha o jogador depois de sair da terra, antes de rastejar para o escuro. */
	public static final int REVELACAO_OLHA_MIN = 2 * SEGUNDO;
	public static final int REVELACAO_OLHA_MAX = 3 * SEGUNDO;

	// ---------------------------------------------------------------- os sinais
	public static final int SINAIS_MIN = 4;
	public static final int SINAIS_MAX = 8;
	/** Entre dois sinais (fora o aviso da caçada, que tem hora certa). */
	public static final int SINAIS_ENTRE = 40 * SEGUNDO;
	/** O alarme falso (nenhuma criatura dele no mundo nem chegando em 60 s): no máximo 1 a cada 2 a 3 min. */
	public static final int FALSO_ENTRE_MIN = 120 * SEGUNDO;
	public static final int FALSO_ENTRE_MAX = 180 * SEGUNDO;
	/** O sinal antes do vulto e da espreitadora (o precursor). */
	public static final int PRECURSOR_MIN = 10 * SEGUNDO;
	public static final int PRECURSOR_MAX = 40 * SEGUNDO;
	/** O sinal com uma criatura chegando dentro disto não é alarme falso. */
	public static final int IMINENTE = 60 * SEGUNDO;
	public static final int SINAIS_ATE = 22_800;
	/** O sinal do mundo nasce a esta distância do jogador (a porta, o metal, os cacos, o móvel que cai). */
	public static final int SINAL_PERTO = 16;
	public static final int SINAL_LONGE = 40;
	/**
	 * O SUSSURRO dos sinais do mundo: o nível no ouvido do jogador (o ganho, 1 = o arquivo cheio) de cada toque, a qualquer distância, com e
	 * sem o Sound Physics (o {@code VolumeDoDiretor.doSinal}; o integrador, 21/11/2026: antes os sinais além de ~16 a 28 blocos nem chegavam).
	 * A calibração (21/11/2026, a medida do {@code lab/som_dos_materiais.py} da S0: o RMS da janela de 50 ms, a curva A): o pico de cada toque
	 * no ouvido = o nível típico da cama do vento CALMO da S2 (a mediana das janelas de 50 ms dos 24 {@code cama_NN.ogg}, −28,6 dBA, no volume
	 * 0,5 da cama ao rés do chão: −34,6 dBA). Baixo (nunca acima do vento calmo; no alto e na tempestade, a cama sobe até +6 dB e o cobre), mas
	 * fora do que se perde nele (a relação 0 dB; dentro de casa, a gêmea do vento é ~6 dB mais baixa, e a queda do vento da caçada o abre mais
	 * 6 a 12 dB). Os picos dos arquivos do jogo no volume 1 e no tom do meio do toque: a porta −23,2 dBA, a de ferro −19,9, os cacos −15,7, a
	 * bigorna −7,3 e a madeira que quebra −33,7. A voz longe da V6 fica abaixo do vento (−43,2 dBFS a 30 blocos, medida com o vento calado) e
	 * só aparece na queda dele; o sinal do mundo, que o pedido V5 (item 6) quer OUVIDO, fica no vento.
	 */
	public static final float SUSSURRO_PORTA = 0.268F;
	public static final float SUSSURRO_PORTA_DE_FERRO = 0.185F;
	public static final float SUSSURRO_CACOS = 0.114F;
	public static final float SUSSURRO_METAL = 0.043F;
	public static final float SUSSURRO_MOVEL = 0.897F;

	// ---------------------------------------------------------------- os vultos
	public static final int VULTO_PERTO = 24;
	public static final int VULTO_LONGE = 64;
	/** A faixa larga do vulto (a 7ª onda, o A-11), como a da revelação. */
	public static final int VULTO_PERTO_LARGO = 16;
	public static final int VULTO_LONGE_LARGO = 88;
	/**
	 * O meio cone do sorteio da encenação em volta do olhar: 45° e, sem lugar até o preferir, o olhar inteiro do "à vista" (60°, o
	 * {@code Visao.viu}); 1 em cada 3 sorteios (o 2º dos 3 de cada busca por tique)
	 * dali vai a toda a volta, para o lugar guardado (a 7ª onda, o A-11a).
	 */
	public static final double CONE_DA_ENCENACAO = 45.0;
	public static final double CONE_LARGO = 60.0;
	/** O vulto espera até 30 s por um lugar à vista (o guardado dispara quando ele vira para lá; a 7ª onda, o A-11a). */
	public static final int VULTO_ESPERA = 30 * SEGUNDO;
	/** À vista de 2 a 8 s: o sair da terra (2,46 s) e o olhar. */
	public static final int VULTO_OLHA_MIN = 0;
	public static final int VULTO_OLHA_MAX = 5 * SEGUNDO + 10;
	public static final int VULTOS_ENTRE = 60 * SEGUNDO;
	/** O 1º vulto vem depois da 1ª pista, e o último ao menos isto antes do aviso da caçada. */
	public static final int VULTO_DEPOIS_DA_PISTA = 10 * SEGUNDO;
	public static final int VULTO_ANTES_DA_CACADA = 20 * SEGUNDO;
	public static final int VULTOS_ATE = 22_000;
	/** A saída andando: se em 10 s ela não saiu da vista, se enterra ali mesmo. */
	public static final int SAIDA_MAX = 10 * SEGUNDO;
	/** Fora da vista de todos por isto, ela sai do mundo (nunca some à vista). */
	public static final int FORA_DA_VISTA = SEGUNDO;
	/** A velocidade da saída (× a velocidade dela): um rastejar devagar. */
	public static final double SAIDA_VELOCIDADE = 0.6;
	/** A busca do lugar da encenação: até tantos tiques. */
	public static final int ENCENAR_BUSCA = 3 * SEGUNDO;
	/**
	 * O cone da TELA para tirar do mundo (o vulto que sai andando, o fim da saída, o encerrar) e para o nascer fora da vista da caçada: 80°
	 * para cada lado do olhar (a revisão independente, 21/11/2026: o FOV do Minecraft é vertical; a borda da tela 16:9 fica a 60,6° no FOV
	 * 90, a 68,6° no 110, e o canto, correndo no 110, a ~76°; o 21:9 no 110, a ~75°). O "viu" da memória da V2 segue com os 60° da
	 * {@code Visao}.
	 */
	public static final double CONE_DA_TELA_GRAUS = 80.0;
	public static final double COS_DO_CONE_DA_TELA = Math.cos(Math.toRadians(CONE_DA_TELA_GRAUS));
	/**
	 * A CENA NO FOGO (a Q50 (b) do dono, 22/11/2026 ~18:25: "a cena no fogo volta"; a J4, 26/11/2026): a luz e o fogo não impedem mais a
	 * encenação (o "nunca na luz nem no fogo" do plano 1.2, de 21/11/2026, saiu). O lugar a ≤ {@link #FOGO_PERTO} blocos de um fogo cuja luz
	 * chega aos pés dela (a tag do fogo, o verde do vulcão junto; a fogueira acesa; a tocha e a lanterna acesas, a D8 (1)) ganha
	 * {@link #NOTA_PERTO_DO_FOGO} na nota: a silhueta preta contra o chão aceso. Se a medida (o GameTest {@code aFracaoDasEncenacoesPertoDoFogo}:
	 * as tochas em anel a 24-64 blocos e a regra do diretor, o melhor de 3 por tique e o "boa" 5) passar de ~1 em 3 encenações perto do fogo,
	 * a nota vira 1 (o vulto sempre nas tochas teria cara de padrão). ⚑ A medida de 28/11/2026 (no chão plano, as 12 tochas): o vulto 33%
	 * perto do fogo com o +2 (40 de 120: na linha de ~1 em 3) e 29% com o +1; a revelação 23% e 20%. Virou +1, como o pedido manda, com a
	 * margem para quem tem mais tochas que o modelo (a volta ao +2 é esta linha). Nunca DENTRO do fogo (o {@code LugarDeNascer.serve}), e
	 * ela recua do calor antes de ir ({@link #RECUO_DA_ENCENACAO_MIN}).
	 */
	public static final int FOGO_PERTO = 4;
	public static final int NOTA_PERTO_DO_FOGO = 1;
	/** O recuo do calor da encenada perto do fogo, antes de ir (a D8 (2)): de 1 a 2 s (os do recuo do facho, a {@code MetaDaInvestida}). */
	public static final int RECUO_DA_ENCENACAO_MIN = SEGUNDO;
	public static final int RECUO_DA_ENCENACAO_MAX = 2 * SEGUNDO;

	// ---------------------------------------------------------------- a caçada
	/** O lugar de nascer: a 24 a 64 blocos, fora da vista; nunca a menos de 16 (a regra), e a ≥ 24 do ponto de nascer do mundo. */
	public static final int NASCER_PERTO = 24;
	public static final int NASCER_LONGE = 64;
	public static final int NUNCA_A_MENOS_DE = 16;
	public static final double LONGE_DO_PONTO_DE_NASCER = 24.0;
	/** O aviso antes de ela nascer: ≥ 5 s de pista antes de ela chegar a < 16 (o som longe; o Medo em ~80% das caçadas). */
	public static final int AVISO_MIN = 5 * SEGUNDO;
	public static final int AVISO_MAX = 12 * SEGUNDO;
	public static final double AVISO_COM_MEDO = 0.80;
	public static final float MEDO_AVISO = 0.85F;
	/** O Medo do aviso segura até ela chegar a < 16, ou isto depois de nascer. */
	public static final int AVISO_SEGURA_DEPOIS = 12 * SEGUNDO;
	public static final double CHEGOU = 16.0;
	/** A 2ª e a 3ª caçadoras nascem tanto depois da anterior. */
	public static final int OUTRA_DEPOIS_MIN = 30 * SEGUNDO;
	public static final int OUTRA_DEPOIS_MAX = 90 * SEGUNDO;
	public static final int CACADORAS_TETO = 3;
	/** A espreitadora (da N5) nasce tanto depois das 13.000 (e depois da 1ª pista). */
	public static final int ESPREITA_DE = 60 * SEGUNDO;
	public static final int ESPREITA_ATE = 180 * SEGUNDO;
	/** As duas da N8: nunca as duas a < 24 blocos do jogador; a mais longe fica contida, com a pista a 28 a 40. */
	public static final int CONTIDA_DESDE = 8;
	public static final double CONTIDA_PERTO = 24.0;
	public static final double CONTIDA_PISTA_PERTO = 28.0;
	public static final double CONTIDA_PISTA_LONGE = 40.0;
	/** A que sumiu do mundo (o chunk descarregou, a saída de emergência da V4) volta depois disto × (1 + intensidade/100). */
	public static final int VOLTA_MIN = 10 * SEGUNDO;
	public static final int VOLTA_MAX = 30 * SEGUNDO;
	/** O aviso curto da volta. */
	public static final int REAVISO = 5 * SEGUNDO;
	/** Sem lugar para nascer nisto, o diretor pede de novo. */
	public static final int NASCER_ESPERA = 15 * SEGUNDO;
	/**
	 * Os tiques do começo da busca do nascer em que ela só aceita o lugar bom (o chão mole, a nota ≥ 2); depois, o melhor achado (o
	 * {@code preferirAte} do diretor). O {@code MenteDaNoite.nascerDoForcado} os conta: a busca sai às 22.501 (a 5ª reverificação).
	 */
	public static final int NASCER_PREFERIR = 10;

	// ---------------------------------------------------------------- a caçada de ensino (a N1)
	/** Ela nasce de 180 a 360 s depois das 13.000; dura 15 a 25 s; o golpe de 2 a 3. */
	public static final int ENSINO_DE = 180 * SEGUNDO;
	public static final int ENSINO_ATE = 360 * SEGUNDO;
	public static final int ENSINO_DURA_MIN = 15 * SEGUNDO;
	public static final int ENSINO_DURA_MAX = 25 * SEGUNDO;
	/**
	 * Os 15 a 25 s do ensino contam do contato (a < 16 blocos; a 7ª onda, o A-11: nascida a ~50 blocos e lenta, ela se enterrava pelo
	 * tempo antes de chegar a quem fica parado); até o contato, o teto de segurança, contado de quando ela sai da terra.
	 */
	public static final int ENSINO_TETO = 60 * SEGUNDO;
	/** O ensino nasce de 24 a 32 blocos, fora da vista (a 7ª onda, o A-11b: a 52,9 blocos ela empacou a ~20); depois da metade da busca, a faixa de sempre. */
	public static final int ENSINO_NASCE_PERTO = 24;
	public static final int ENSINO_NASCE_LONGE = 32;
	/**
	 * O ensino só nasce onde o chão leva até ele (o A-11d, a AA-1b, 22/11/2026): na linha reta até os pés dele, o chão que cai mais que
	 * isto recusa o lugar, e o lugar com a linha a mais que isto da altura dele (o fundo de um buraco) até a metade da busca (depois, sem
	 * lugar, só a queda: o telhado); a parede de mais de {@link #ENSINO_DEGRAU_DA_LINHA} não recusa (ela escala ou contorna).
	 */
	public static final int ENSINO_QUEDA_MAX = 5;
	public static final int ENSINO_DEGRAU_DA_LINHA = 4;
	public static final int ENSINO_GOLPE_MIN = 2;
	public static final int ENSINO_GOLPE_MAX = 3;
	/** "Ela vem, bate de 2 a 3 e vai embora" (o doc 21 8.9; a AA-1a, o A-10): os golpes da caçada de ensino, pela semente da noite. */
	public static final int ENSINO_GOLPES_MIN = 2;
	public static final int ENSINO_GOLPES_MAX = 3;
	/** Acaba quando o jogador quebra a vista: ≥ 4 s sem a linha livre, a ≥ 12 blocos. */
	public static final int ENSINO_VISTA_QUEBRADA = 4 * SEGUNDO;
	public static final double ENSINO_LONGE = 12.0;

	// ---------------------------------------------------------------- a pista dosada
	/** A região que o diretor dá à que perdeu o jogador: a 12 + 12 × intensidade/100 blocos dele (nunca o bloco). */
	public static final double PISTA_PERTO = 12.0;
	public static final double PISTA_LONGE = 24.0;
	/** O intervalo até a pista: de 8 a 20 s × (1 + intensidade/100); renovada a cada 15 a 30 s enquanto ela procura. */
	public static final int PISTA_INTERVALO_MIN = 8 * SEGUNDO;
	public static final int PISTA_INTERVALO_MAX = 20 * SEGUNDO;
	public static final int PISTA_RENOVA_MIN = 15 * SEGUNDO;
	public static final int PISTA_RENOVA_MAX = 30 * SEGUNDO;

	// ---------------------------------------------------------------- a intensidade (0 a 100)
	public static final float INTENSIDADE_MAX = 100F;
	public static final float INT_POR_VIDA = 2F;
	public static final float INT_VISTA_PERTO = 10F;
	public static final float INT_CACADA = 1F;
	public static final float INT_QUASE_GOLPE = 15F;
	public static final float INT_SEM_CRIATURA = -1.5F;
	public static final double INT_PERTO = 16.0;
	public static final double INT_LONGE = 32.0;
	public static final int INT_VISTA_A_CADA = 10 * SEGUNDO;
	public static final int INT_QUASE_A_CADA = 5 * SEGUNDO;
	/** O quase-golpe: a caçadora a ≤ 2,5 blocos e o jogador sem perder vida naquele segundo. */
	public static final double QUASE_GOLPE = 2.5;

	// ---------------------------------------------------------------- o Medo (o nível ao cliente, a S2 lê)
	public static final float MEDO_PRESSAGIO = 0.9F;
	public static final float MEDO_QUEDA = 0.7F;
	public static final int QUEDAS_MAX = 2;
	public static final int QUEDA_MIN = 4 * SEGUNDO;
	public static final int QUEDA_MAX = 8 * SEGUNDO;
	public static final int QUEDAS_ENTRE = 180 * SEGUNDO;
	public static final float MEDO_CACADA_BASE = 0.4F;
	public static final float MEDO_CACADA_INTENSIDADE = 0.6F;
	/**
	 * O Medo da caçada a &lt; 32 segura isto no cliente (a V5, pacote 2, a revisão pedida pelo pacote 1): com 2 s, a meia-vida de 5 s do cliente
	 * o deixava cair 0,05 em ~0,5 s depois do segurar, e a mente (1 passo por segundo) mandava de novo: ~1 envio a cada 3 s, o vento subindo e
	 * descendo em degraus de 0,05. Com 8 s, a conta dá 1 envio a cada ~9 s com a caçadora parada perto (e a subida da intensidade manda antes,
	 * quando passa de 0,05); quando ela se afasta para além de 32 ou cai atordoada, o vento volta depois de 8 s mais a meia-vida: o medo fica um
	 * pouco depois do perigo, que é o jeito do terror. A conta: o {@code MenteDaNoiteTest} e o {@code DegrausDaNoiteTest}.
	 */
	public static final int MEDO_CACADA_SEGURA = 8 * SEGUNDO;
	/** Só se manda a subida de pelo menos isto; a descida é a queda do próprio cliente. */
	public static final float MEDO_SUBIDA = 0.05F;

	// ---------------------------------------------------------------- os pulsos de Escuridão (só no auge)
	public static final float ESCURIDAO_INTENSIDADE = 85F;
	public static final double ESCURIDAO_PERTO = 12.0;
	public static final int ESCURIDAO_MIN = 3 * SEGUNDO;
	public static final int ESCURIDAO_MAX = 5 * SEGUNDO;
	public static final int ESCURIDAO_ENTRE = 45 * SEGUNDO;

	// ---------------------------------------------------------------- a noite pesada
	public static final int PESADA_DESDE = 4;
	/** A 1ª pesada vem de 0 a 4 noites contadas depois de chegar à N4; depois, 1 a cada 5 a 9 (nunca seguidas). */
	public static final int PESADA_PRIMEIRA_ATE = 4;
	public static final int PESADA_A_CADA_MIN = 5;
	public static final int PESADA_A_CADA_MAX = 9;
	/** O roer 30% mais rápido na noite pesada (a V4 lê). */
	public static final double ROER_NA_PESADA = 1.3;

	// ---------------------------------------------------------------- a dificuldade (o id do Difficulty do jogo)
	public static final int PACIFICO = 0;
	public static final int FACIL = 1;
	public static final int NORMAL = 2;
	public static final int DIFICIL = 3;
	/** O Fácil: −30% de caçadas e +30% de atordoado (a V4 lê); o Difícil: a escalada um degrau à frente. */
	public static final double FACIL_CACADAS = 0.7;
	public static final double FACIL_ATORDOADO = 1.3;
	public static final int DIFICIL_DEGRAUS = 1;

	// ---------------------------------------------------------------- o grupo e a atração por ficar
	public static final double GRUPO_PERTO = 16.0;
	public static final double ATRACAO_PERTO = 64.0;
	public static final int ATRACAO_TETO = 2;

	// ---------------------------------------------------------------- a seleção pelo contexto (a escolha e a memória são da V2)
	/** No interior, a pegada ≤ 1,5 × a largura do corredor (e nenhuma gigante). */
	public static final double PEGADA_POR_CORREDOR = 1.5;
	/** O jogador no alto: os pés ≥ 4 blocos acima do chão em volta. */
	public static final int NO_ALTO = 4;

	// ---------------------------------------------------------------- o kit da 1ª noite e o que cai de noite
	public static final int KIT_TOCHAS = 4;
	public static final int KIT_PAES = 2;
	/** A espada de madeira do início (o Topo do Nether, etapa 2: o dono, "pelo menos uma espada de madeira, só ao criar o mundo"). */
	public static final int KIT_ESPADAS = 1;
	/** Os itens que caíram agora (a idade até isto) são os da morte. */
	public static final int ITEM_DA_MORTE_IDADE = 2;
	public static final double ITEM_DA_MORTE_RAIO = 3.0;

	// ---------------------------------------------------------------- as conquistas
	/** Ela voltou e O fogo: os jogadores até esta distância dela. */
	public static final double CONQUISTA_PERTO = 32.0;
	/** No escuro: a caçada que conta tem ao menos isto. */
	public static final int NO_ESCURO_CACADA_MIN = 10 * SEGUNDO;

	/**
	 * Um degrau da escalada (o padrão da 1.2 do plano): a 1ª pista (s depois das 13.000), os vultos, a chance de caçada, o nascer da 1ª
	 * caçadora (s depois das 13.000), quantas caçam e se há a espreitadora. A noite pesada soma uma caçadora (o teto 3).
	 */
	public record Degrau(int n, int primeiraPistaMin, int primeiraPistaMax, int vultosMin, int vultosMax, double chanceDeCacada,
			int cacadaMin, int cacadaMax, int cacadoras, boolean espreita) {
	}

	/** O arquivo de dados dos degraus (uma linha por degrau), no jar do mod. */
	public static final String ARQUIVO_DOS_DEGRAUS = "/devilsden_criaturas/noite/degraus.csv";
	/** As colunas do arquivo, na ordem. */
	public static final String COLUNAS_DOS_DEGRAUS = "n,primeira_pista_min,primeira_pista_max,vultos_min,vultos_max,chance_de_cacada,cacada_min,"
			+ "cacada_max,cacadoras,espreita";

	/**
	 * A tabela dos degraus (o plano, 2.1, "as caçadas"): N1 a de ensino (100%) e a revelação; N2 com caçada em ~70%; da N3, uma por noite; da
	 * N4, a noite pesada (1 em 5 a 9: 2 caçando); da N5, +1 espreitando; da N8, 2 caçando. Acima da N8, a da N8. Desde o pacote 2 (a calibração,
	 * 20/11/2026) a tabela é DADO: o arquivo {@link #ARQUIVO_DOS_DEGRAUS} (uma linha por degrau), lido uma vez ao carregar a classe. O arquivo
	 * quebrado não sobe calado: a classe falha ao carregar com a linha e o porquê (o {@code DegrausDaNoiteTest} o confere antes do build).
	 */
	static final Degrau[] DEGRAUS = lerDegraus();

	private ParametrosDaNoite() {
	}

	/** Lê o arquivo dos degraus do jar; o erro diz a linha e o porquê. */
	static Degrau[] lerDegraus() {
		try (InputStream in = ParametrosDaNoite.class.getResourceAsStream(ARQUIVO_DOS_DEGRAUS)) {
			if (in == null) {
				throw new IllegalStateException("o arquivo dos degraus da noite não está no jar: " + ARQUIVO_DOS_DEGRAUS);
			}
			List<String> linhas = new ArrayList<>();
			try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
				for (String l = r.readLine(); l != null; l = r.readLine()) {
					linhas.add(l);
				}
			}
			return degrausDe(linhas);
		} catch (IOException e) {
			throw new IllegalStateException("o arquivo dos degraus da noite não abriu: " + e, e);
		}
	}

	/**
	 * A tabela das linhas do arquivo: o {@code #} comenta, a 1ª linha de dados é o cabeçalho ({@link #COLUNAS_DOS_DEGRAUS}), depois um degrau
	 * por linha, de 1 em diante, sem pular. Confere: o mínimo ≤ o máximo, a chance entre 0 e 1, as caçadoras de 0 ao teto, a espreita "sim" ou
	 * "nao", a caçada antes das 22.500 (o fim das caçadas da {@link JanelaDaNoite}).
	 */
	public static Degrau[] degrausDe(List<String> linhas) {
		List<Degrau> l = new ArrayList<>();
		boolean cabecalho = false;
		int numero = 0;
		for (String bruta : linhas) {
			numero++;
			String linha = bruta.strip();
			if (linha.isEmpty() || linha.startsWith("#")) {
				continue;
			}
			if (!cabecalho) {
				if (!linha.replace(" ", "").equals(COLUNAS_DOS_DEGRAUS)) {
					throw new IllegalStateException("degraus.csv, linha " + numero + ": o cabeçalho devia ser " + COLUNAS_DOS_DEGRAUS);
				}
				cabecalho = true;
				continue;
			}
			String[] c = linha.split(",");
			if (c.length != 10) {
				throw new IllegalStateException("degraus.csv, linha " + numero + ": 10 colunas, achou " + c.length);
			}
			try {
				int n = Integer.parseInt(c[0].strip());
				String esp = c[9].strip().toLowerCase(Locale.ROOT);
				if (!esp.equals("sim") && !esp.equals("nao")) {
					throw new IllegalStateException("a espreita é sim ou nao: " + c[9]);
				}
				Degrau d = new Degrau(n, inteiro(c[1]), inteiro(c[2]), inteiro(c[3]), inteiro(c[4]), Double.parseDouble(c[5].strip()), inteiro(c[6]),
						inteiro(c[7]), inteiro(c[8]), esp.equals("sim"));
				conferir(d, l.size() + 1);
				l.add(d);
			} catch (RuntimeException e) {
				throw new IllegalStateException("degraus.csv, linha " + numero + ": " + e.getMessage(), e);
			}
		}
		if (l.isEmpty()) {
			throw new IllegalStateException("degraus.csv: nenhum degrau");
		}
		return l.toArray(new Degrau[0]);
	}

	private static int inteiro(String s) {
		return Integer.parseInt(s.strip());
	}

	private static void conferir(Degrau d, int esperado) {
		if (d.n() != esperado) {
			throw new IllegalStateException("o degrau " + d.n() + " fora da ordem (esperava " + esperado + ")");
		}
		if (d.primeiraPistaMin() < 0 || d.primeiraPistaMin() > d.primeiraPistaMax() || d.vultosMin() < 0 || d.vultosMin() > d.vultosMax()
				|| d.cacadaMin() < 0 || d.cacadaMin() > d.cacadaMax()) {
			throw new IllegalStateException("um mínimo acima do máximo (ou negativo)");
		}
		if (d.chanceDeCacada() < 0.0 || d.chanceDeCacada() > 1.0) {
			throw new IllegalStateException("a chance de caçada fora de 0 a 1: " + d.chanceDeCacada());
		}
		if (d.cacadoras() < 0 || d.cacadoras() > CACADORAS_TETO) {
			throw new IllegalStateException("as caçadoras fora de 0 a " + CACADORAS_TETO + ": " + d.cacadoras());
		}
		if (JanelaDaNoite.CACADAS_INICIO + d.cacadaMax() * SEGUNDO > JanelaDaNoite.CACADAS_FIM) {
			throw new IllegalStateException("a caçada depois do fim das caçadas: " + d.cacadaMax() + " s");
		}
	}

	/** O degrau n (abaixo de 1, o 1; acima do último, o último). */
	public static Degrau degrau(int n) {
		return DEGRAUS[Math.max(1, Math.min(DEGRAUS.length, n)) - 1];
	}
}
