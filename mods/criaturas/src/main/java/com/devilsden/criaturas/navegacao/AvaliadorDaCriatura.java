package com.devilsden.criaturas.navegacao;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/**
 * O AVALIADOR DO CAMINHO dela (a V4, pacote 2; a família V-n; o plano da Alpha, 2.1 "As fraquezas": "o caminho enxerga o calor e a luz").
 * Estende o {@code WalkNodeEvaluator} do jogo: o jogo só marca o perigo de fogo no bloco vizinho ({@code WalkNodeEvaluator.java:477-495}), e
 * a luz nem entra no tipo do nó (o avaliador lê uma região sem luz, a {@code PathNavigationRegion}). Aqui, em cada nó aceito:
 * <ul>
 * <li>a FOGUEIRA ACESA a ≤ R blocos fecha o nó ({@link CustosDoCaminho#FECHADO}), salvo a fogueira em cujo raio ela já está (senão nem sairia
 * dele: a meta {@code FugirDoCalor} a tira de lá);</li>
 * <li>a LUZ DE BLOCO ≥ 8 custa ({@link CustosDoCaminho#custoDaLuz}), lida do {@code Level} no fio do servidor;</li>
 * <li>no MODO BRECHA (só o planejador do roer, nunca a navegação de todo dia), o que o jogador pôs e ela pode abrir vira passagem
 * ({@code BlockPathTypes.BREACH}, que o chão do jogo nunca usa: só o golfinho, {@code SwimNodeEvaluator.java:84}), com o custo do tempo de
 * roer; e os lugares evitados (a luz na brecha) custam {@link CustosDoCaminho#CUSTO_DO_EVITADO}.</li>
 * </ul>
 * O modo brecha só tenta a passagem quando o vizinho do jeito do jogo não serve (o nó nulo ou fechado): o degrau de 1 bloco posto continua
 * sendo subido, não roído. Os dois jeitos têm caches separados (o do jogo é privado: {@link #getCachedBlockType} troca de cache).
 * <p>
 * Conta os nós visitados (cada {@link #getNeighbors} é um nó tirado da fila): a {@link MedidaDasBuscas} anota o custo de cada busca.
 */
public class AvaliadorDaCriatura extends WalkNodeEvaluator {
	/** Quanto tempo leva abrir uma célula (em segundos), ou um número negativo se ela não pode abrir. O modo brecha pede. */
	@FunctionalInterface
	public interface Abertura {
		float segundos(ServerLevel level, BlockPos pos, BlockState estado);
	}

	private final boolean modoBrecha;
	private final FontesDeCalor fontes = new FontesDeCalor();
	private final MedidaDasBuscas medida = new MedidaDasBuscas();
	private final Long2ObjectMap<BlockPathTypes> cacheDaBrecha = new Long2ObjectOpenHashMap<>();
	private final List<BlockPos> fogueirasDaBusca = new ArrayList<>();
	@Nullable
	private Abertura abertura;
	@Nullable
	private Predicate<BlockPos> evitada;
	@Nullable
	private ServerLevel servidor;
	private int raio = CustosDoCaminho.RAIO_MIN;
	private boolean brechaLigada;
	/**
	 * O calor desligado nesta busca (a do "sem plano pela causa", a 7ª onda, 22/11/2026): as fogueiras da busca ficam vazias, e a luz que as
	 * fogueiras acesas da lista explicam não custa (a busca de quando elas apagarem; a 8ª onda, o item 6: só a luz delas).
	 */
	private boolean semCalor;
	/** O nó que o A* expande agora é uma passagem da brecha (a 8ª onda da revisão, 22/11/2026, o item 1). */
	private boolean expandindoBrecha;
	private int visitados;
	private int buscasFeitas;

	public AvaliadorDaCriatura(boolean modoBrecha) {
		this.modoBrecha = modoBrecha;
	}

	public boolean modoBrecha() {
		return this.modoBrecha;
	}

	public FontesDeCalor fontes() {
		return this.fontes;
	}

	public MedidaDasBuscas medida() {
		return this.medida;
	}

	/** Os nós visitados na busca de agora (ou na última). */
	public int visitados() {
		return this.visitados;
	}

	/** Quantas buscas este avaliador já preparou (a medida confere se a chamada fez uma busca nova). */
	public int buscasFeitas() {
		return this.buscasFeitas;
	}

	/** O que ela pode abrir e quanto tempo leva (o modo brecha). */
	public void definirAbertura(@Nullable Abertura abertura) {
		this.abertura = abertura;
	}

	/**
	 * Desliga (ou religa) o calor nas buscas seguintes: as fogueiras da busca ficam vazias no {@link #prepare}, e a luz que elas explicam não
	 * custa (a lista das fontes não muda). O {@code PlanoDaBrecha.motivoSemCalor} pergunta assim se o plano nulo é das fogueiras acesas (a 7ª
	 * onda da revisão, 22/11/2026).
	 */
	public void definirSemCalor(boolean semCalor) {
		this.semCalor = semCalor;
	}

	/** Os lugares evitados (o modo brecha): o nó a ≤ 2 blocos deles custa {@link CustosDoCaminho#CUSTO_DO_EVITADO}. */
	public void definirEvitada(@Nullable Predicate<BlockPos> evitada) {
		this.evitada = evitada;
	}

	@Override
	public void prepare(PathNavigationRegion regiao, Mob mob) {
		super.prepare(regiao, mob);
		this.servidor = mob.level() instanceof ServerLevel s ? s : null;
		this.raio = mob instanceof CriaturaDoVirus c ? CustosDoCaminho.raioDaFogueira(c.getSemente()) : CustosDoCaminho.RAIO_MIN;
		this.visitados = 0;
		this.buscasFeitas++;
		this.cacheDaBrecha.clear();
		this.brechaLigada = false;
		// as fogueiras desta busca: as da lista, menos aquela em cujo raio ela já está (senão ela não sairia do lugar)
		this.fogueirasDaBusca.clear();
		BlockPos dela = mob.blockPosition();
		for (BlockPos f : this.semCalor ? List.<BlockPos>of() : this.fontes.fogueiras()) {
			if (!CustosDoCaminho.dentroDoRaio(dela.getX(), dela.getY(), dela.getZ(), f.getX(), f.getY(), f.getZ(), this.raio)) {
				this.fogueirasDaBusca.add(f);
			}
		}
	}

	@Override
	public void done() {
		super.done();
		this.servidor = null;
		this.cacheDaBrecha.clear();
		this.brechaLigada = false;
	}

	@Override
	public int getNeighbors(Node[] vizinhos, Node node) {
		this.visitados++;
		boolean antes = this.expandindoBrecha;
		this.expandindoBrecha = this.modoBrecha && node.type == BlockPathTypes.BREACH;
		try {
			return super.getNeighbors(vizinhos, node);
		} finally {
			this.expandindoBrecha = antes;
		}
	}

	@Override
	@Nullable
	protected Node findAcceptedNode(int x, int y, int z, int degrau, double chao, Direction direcao, BlockPathTypes tipoDaqui) {
		if (this.expandindoBrecha && (tipoDaqui == BlockPathTypes.DOOR_WOOD_CLOSED || tipoDaqui == BlockPathTypes.DOOR_IRON_CLOSED
				|| tipoDaqui == BlockPathTypes.FENCE)) {
			// o nó da passagem (a porta, o portão ou a cerca postos fechados) é expandido pelo jogo com o tipo do cache do jogo, de colisão
			// parcial: cada vizinho passava pela varredura da caixa DELA a partir do lugar onde ela está (o canReachWithoutCollision,
			// WalkNodeEvaluator.java:192-196 e :246-248), que batia na folha, na verga ou na parede, e a porta virava beco: com ele longe da
			// porta, o plano não saía e ela cavava para dentro do prédio (a 8ª onda da revisão, 22/11/2026, o item 1, a alta). Na passagem,
			// os vizinhos contam como os de um nó livre
			tipoDaqui = BlockPathTypes.BREACH;
		}
		// o jogo marca o nó da porta, do portão e da cerca fechados como "fechado" (o closed do A*, WalkNodeEvaluator.java:316-321) para ninguém
		// passar; a passagem da brecha usa o MESMO nó: guarda quem já estava fechado antes desta chamada (o A* fecha o nó que já tirou da fila)
		boolean fechadoAntes = this.fechado(x, y, z);
		boolean fechadoAntesAcima = this.fechado(x, y + 1, z);
		Node node = super.findAcceptedNode(x, y, z, degrau, chao, direcao, tipoDaqui);
		if (this.modoBrecha && this.abertura != null && !this.brechaLigada && (node == null || node.costMalus < 0.0F)) {
			// o vizinho do jeito do jogo não serve: tenta a passagem pelo que o jogador pôs (o subir do jogo chama este método de novo,
			// por isso o estado de antes volta no fim, e a passagem não se pede duas vezes dentro dela mesma)
			boolean antes = this.brechaLigada;
			this.brechaLigada = true;
			try {
				Node brecha = super.findAcceptedNode(x, y, z, degrau, chao, direcao, tipoDaqui);
				if (brecha != null && brecha.costMalus >= 0.0F && brecha.type == BlockPathTypes.BREACH) {
					// a marca da porta fechada que o jogo pôs agora não é o A*: a passagem fica aberta (a porta posta se abre)
					boolean jaFechado = brecha.y == y ? fechadoAntes : brecha.y == y + 1 && fechadoAntesAcima;
					if (brecha.closed && !jaFechado && brecha.x == x && brecha.z == z) {
						brecha.closed = false;
					}
					node = brecha;
				}
			} finally {
				this.brechaLigada = antes;
			}
		}
		if (node != null && node.costMalus >= 0.0F) {
			this.ajustar(node);
		}
		return node;
	}

	/**
	 * O custo da luz de bloco do nó (ela prefere o escuro). Com o calor desligado, a luz que uma fogueira acesa da lista EXPLICA não custa: a
	 * luz do nó até a emissão dela menos a distância pela soma dos eixos (15 na comum, 10 na das almas): a busca é a de depois que ela apagar,
	 * e o caminho que paga a luz dela custava mais que o teto de nós (a 7ª onda, 22/11/2026: a porta guardada pelo fogo). A luz de outra fonte
	 * (a tocha, a lanterna) segue custando (a 8ª onda, o item 6: antes, todo nó a até 7 de uma fogueira saía de graça). A sobra: o nó em que a
	 * fogueira ilumina tanto quanto outra fonte (as duas acima de 8) sai de graça.
	 */
	private float custoDaLuz(Node node) {
		BlockPos p = new BlockPos(node.x, node.y, node.z);
		int luz = this.servidor.getBrightness(LightLayer.BLOCK, p);
		if (this.semCalor && luz >= CustosDoCaminho.LUZ_QUE_CUSTA) {
			for (BlockPos f : this.fontes.fogueiras()) {
				int distancia = Math.abs(node.x - f.getX()) + Math.abs(node.y - f.getY()) + Math.abs(node.z - f.getZ());
				if (luz <= this.servidor.getBlockState(f).getLightEmission() - distancia) {
					return 0.0F;
				}
			}
		}
		return CustosDoCaminho.custoDaLuz(luz);
	}

	/**
	 * O custo da luz do lugar como a busca o vê, com ou sem o calor (o gancho dos GameTests; a 8ª onda da revisão, 22/11/2026, o item 6). A
	 * lista das fontes é a deste avaliador (o teste a refaz pelo {@link #fontes()}).
	 */
	public float custoDaLuzNoTeste(ServerLevel level, BlockPos pos, boolean semCalor) {
		ServerLevel antes = this.servidor;
		boolean semAntes = this.semCalor;
		this.servidor = level;
		this.semCalor = semCalor;
		try {
			return this.custoDaLuz(new Node(pos.getX(), pos.getY(), pos.getZ()));
		} finally {
			this.servidor = antes;
			this.semCalor = semAntes;
		}
	}

	/** O nó desta posição na última busca, para o GameTest (o tipo, o custo, fechado, o g), ou "nenhum": a sonda da 8ª onda. */
	public String noNoTeste(int x, int y, int z) {
		Node n = this.nodes.get(Node.createHash(x, y, z));
		return n == null ? "nenhum" : String.format(java.util.Locale.ROOT, "%s, custo %.1f, fechado %b, g %.1f, andado %.1f, na fila %b", n.type, n.costMalus, n.closed, n.g, n.walkedDistance, n.inOpenSet());
	}

	/** O nó desta posição já existe e está fechado? */
	private boolean fechado(int x, int y, int z) {
		Node n = this.nodes.get(Node.createHash(x, y, z));
		return n != null && n.closed;
	}

	/** O custo a mais do nó (idempotente: o mesmo nó pode ser visto por vários vizinhos). */
	private void ajustar(Node node) {
		if (this.servidor == null) {
			return;
		}
		for (BlockPos f : this.fogueirasDaBusca) {
			if (CustosDoCaminho.dentroDoRaio(node.x, node.y, node.z, f.getX(), f.getY(), f.getZ(), this.raio)) {
				node.costMalus = CustosDoCaminho.FECHADO;
				return;
			}
		}
		float base = this.mob.getPathfindingMalus(node.type);
		// a luz custa; a do lado da lava, do magma e do fogo do chão (o DANGER_FIRE do jogo, o raio 1), não: a lava não faz bolha (o pedido)
		float extra = node.type == BlockPathTypes.DANGER_FIRE ? 0.0F : this.custoDaLuz(node);
		if (node.type == BlockPathTypes.BREACH) {
			extra += this.custoDaColuna(node);
		}
		if (this.evitada != null && this.evitada.test(new BlockPos(node.x, node.y, node.z))) {
			extra += CustosDoCaminho.CUSTO_DO_EVITADO;
		}
		node.costMalus = Math.max(node.costMalus, base + extra);
	}

	/** O tempo de abrir as células do corpo dela neste nó (a largura × a altura × a profundidade, como o jogo), em custo. */
	private float custoDaColuna(Node node) {
		float segundos = 0.0F;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < this.entityWidth; dx++) {
			for (int dz = 0; dz < this.entityDepth; dz++) {
				for (int dy = 0; dy < this.entityHeight; dy++) {
					p.set(node.x + dx, node.y + dy, node.z + dz);
					BlockState estado = this.servidor.getBlockState(p);
					float s = this.abertura == null ? -1.0F : this.abertura.segundos(this.servidor, p, estado);
					if (s > 0.0F) {
						segundos += s;
					}
				}
			}
		}
		return CustosDoCaminho.custoDaBrecha(segundos);
	}

	@Override
	protected BlockPathTypes getCachedBlockType(Mob mob, int x, int y, int z) {
		if (!this.brechaLigada) {
			return super.getCachedBlockType(mob, x, y, z);
		}
		return this.cacheDaBrecha.computeIfAbsent(BlockPos.asLong(x, y, z), l -> this.getBlockPathType(this.level, x, y, z, mob));
	}

	@Override
	public BlockPathTypes getBlockPathType(BlockGetter getter, int x, int y, int z) {
		BlockPathTypes tipo = daFolha(getter, x, y, z, super.getBlockPathType(getter, x, y, z));
		if (!this.brechaLigada || this.servidor == null || this.abertura == null) {
			return tipo;
		}
		if (tipo == BlockPathTypes.BLOCKED || tipo == BlockPathTypes.FENCE || tipo == BlockPathTypes.DOOR_WOOD_CLOSED
				|| tipo == BlockPathTypes.DOOR_IRON_CLOSED || tipo == BlockPathTypes.TRAPDOOR || tipo == BlockPathTypes.LEAVES) {
			BlockPos p = new BlockPos(x, y, z);
			if (this.abertura.segundos(this.servidor, p, getter.getBlockState(p)) > 0.0F) {
				return BlockPathTypes.BREACH;
			}
		}
		return tipo;
	}

	/**
	 * A folha da porta e do alçapão pela posição (a 8ª onda da revisão, 22/11/2026, o item 2; o {@link Folhas}): a folha aberta de TRAVÉS no
	 * vão fecha a passagem (o modo brecha a troca pela passagem, se ela pode forçá-la), e a porta de lado FECHADA com a folha encostada é
	 * passagem, como a aberta no batente. O resto como o jogo (o alçapão fechado, o chão e o tampão; a porta comum fechada).
	 */
	private static BlockPathTypes daFolha(BlockGetter getter, int x, int y, int z, BlockPathTypes tipo) {
		boolean aberta = tipo == BlockPathTypes.DOOR_OPEN || tipo == BlockPathTypes.TRAPDOOR;
		boolean fechada = tipo == BlockPathTypes.DOOR_WOOD_CLOSED || tipo == BlockPathTypes.DOOR_IRON_CLOSED;
		if (!aberta && !fechada) {
			return tipo;
		}
		BlockPos p = new BlockPos(x, y, z);
		BlockState estado = getter.getBlockState(p);
		if (Folhas.lado(estado) == null) {
			return tipo;
		}
		boolean encostada = Folhas.encostada(getter, p, estado);
		if (aberta) {
			return encostada ? tipo : BlockPathTypes.BLOCKED;
		}
		return encostada ? BlockPathTypes.DOOR_OPEN : tipo;
	}
}
