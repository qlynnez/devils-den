package com.devilsden.dev.variedade.fontes;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.devilsden.carros.AutoDeLinhaDoMetro;
import com.devilsden.carros.Calcada3C;
import com.devilsden.carros.Calcada4C;
import com.devilsden.carros.Camburoes;
import com.devilsden.carros.Carro;
import com.devilsden.carros.CarroNaFita;
import com.devilsden.carros.CarrosFortes;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.PatinetesEncostados;
import com.devilsden.carros.Resgates;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.dev.variedade.Assinaturas;
import com.devilsden.dev.variedade.Fonte;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A FONTE "veiculos3_ondas" (a autoauditoria final da decoração parte 3, 13/11/2026): os veículos das frentes do Carros das ondas 2 a 4 (a 2C,
 * a 3C, a 4C e a 4C2; a 1C fica na veiculos3), pelos mesmos veículos que o mundo põe (Estacionar.veiculosDoChunk, pelo VeiculosDoChunk), no
 * chunk do mestre, e as cenas pelos contratos públicos. As famílias:
 * <ul>
 * <li>"tipo:NOME": cada veículo de um tipo novo (a assinatura: a ficha idêntica, Assinaturas.veiculo, o nível 0: duas iguais na caminhada são
 * a repetição que o limite duro dos veículos de rua reprova);</li>
 * <li>as marcas nos tipos de antes: "camburao", "carro_na_fita", "patinete_encostado", "taxi", "mototaxi", "viatura_com_acessorio",
 * "rede_do_caminhoneiro", "moto_de_transito", "moto_de_resgate";</li>
 * <li>as cenas (o λ por caminhada): "resgate" (o carro sem teto da 2C na rodovia), "carro_forte_arrombado" (o da estrada, a 3C),
 * "carro_forte_do_banco", "carroca:CENA" e "bicicleta3c:CENA" (a calçada da 3C), "bicicleta_infantil:CENA" (a 4C) e "auto_de_linha" (a 4C2).</li>
 * </ul>
 */
public final class Veiculos3Ondas implements Fonte {
	/** Os tipos novos do Carros das ondas 2 a 4 (o TipoDeCarro; as peças soltas à parte, sem o limite da ficha). */
	public static final Set<TipoDeCarro> TIPOS = EnumSet.of(TipoDeCarro.AMBULANCIA_DE_CAIXA, TipoDeCarro.GERADOR_DE_SOLO,
			TipoDeCarro.REBOCADOR_DE_AVIOES, TipoDeCarro.ESTEIRA_DE_PORAO, TipoDeCarro.HATCH_SEM_TETO, TipoDeCarro.SEDA_SEM_TETO,
			TipoDeCarro.ESCAVADEIRA_HIDRAULICA, TipoDeCarro.PA_CARREGADEIRA, TipoDeCarro.CARROCA_DE_CATADOR, TipoDeCarro.CARRO_FORTE,
			TipoDeCarro.BICICLETA_DEPENADA, TipoDeCarro.AUTO_ESCADA, TipoDeCarro.AUTO_RESGATE, TipoDeCarro.PICAPE_DE_COMANDO,
			TipoDeCarro.CARRETA_DE_CONTEINER, TipoDeCarro.CCI_DO_AEROPORTO, TipoDeCarro.PERFURATRIZ, TipoDeCarro.BICICLETA_INFANTIL,
			TipoDeCarro.CAMINHAO_TANQUE_MILITAR, TipoDeCarro.CAMINHAO_COM_SHELTER, TipoDeCarro.REBOQUE_MILITAR, TipoDeCarro.ONIBUS_ARTICULADO,
			TipoDeCarro.ONIBUS_ARTICULADO_TRAS, TipoDeCarro.AUTO_DE_LINHA_DO_METRO);
	/** As peças soltas novas (a ficha não varia: a repetição delas não é defeito). */
	public static final Set<TipoDeCarro> PECAS = EnumSet.of(TipoDeCarro.PECA_TETO_DE_CARRO, TipoDeCarro.PECA_BARRA_DE_REBOQUE,
			TipoDeCarro.PECA_MOTOR_DE_AVIAO, TipoDeCarro.PECA_CANOPI, TipoDeCarro.PECA_TANQUE_SUBALAR, TipoDeCarro.PECA_PORTA_DO_CARRO_FORTE,
			TipoDeCarro.PECA_SHELTER, TipoDeCarro.PECA_PA_DO_ROTOR, TipoDeCarro.PECA_PORTA_DO_XADREZ, TipoDeCarro.PECA_PILHA_DE_PATINETES);

	@Override
	public String nome() {
		return "veiculos3_ondas";
	}

	static boolean tem(Carro c, String bit) {
		int b = c.tipo().bit(bit);
		return b != 0 && (c.extras() & b) != 0;
	}

	@Override
	public List<Coisa> coisas(Rodovias r, int x0, int z0, int x1, int z1) {
		List<Coisa> l = new ArrayList<>();
		for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
			for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
				Estacionar.DeAntes d = VeiculosDoChunk.de(r, cx, cz);
				Set<String> vistos = new HashSet<>();
				for (Carro c : d.carros()) {
					if (c.mestreX() >> 4 != cx || c.mestreZ() >> 4 != cz || !vistos.add(c.semente() + ":" + c.mestreX() + ":" + c.mestreZ())) {
						continue;
					}
					TipoDeCarro t = c.tipo();
					String nome = t.name().toLowerCase(Locale.ROOT);
					if (TIPOS.contains(t) || PECAS.contains(t)) {
						l.add(new Coisa((PECAS.contains(t) ? "peca:" : "tipo:") + nome, c.x(), c.z(), nome + "_" + Veiculos3.pose(c),
								Assinaturas.veiculo(c)[0]));
					}
					List<String> marcas = new ArrayList<>();
					if (Camburoes.camburao(c)) {
						marcas.add("camburao");
					}
					if (CarroNaFita.naFita(c)) {
						marcas.add("carro_na_fita");
					}
					if (PatinetesEncostados.encostado(c)) {
						marcas.add("patinete_encostado");
					}
					if ((t == TipoDeCarro.HATCH || t == TipoDeCarro.SEDA) && (tem(c, "xadrez_luminoso") || tem(c, "xadrez_portas"))) {
						marcas.add("taxi");
					}
					if (t == TipoDeCarro.MOTO && tem(c, "mototaxi")) {
						marcas.add("mototaxi");
					}
					if (t == TipoDeCarro.POLICIA && (c.extras() & acessoriosDaViatura()) != 0) {
						marcas.add("viatura_com_acessorio");
					}
					if (t == TipoDeCarro.CAMINHAO_BAU && tem(c, "rede_de_dormir")) {
						marcas.add("rede_do_caminhoneiro");
					}
					if (t == TipoDeCarro.MOTO_DA_POLICIA && c.cor2() == 0xC8D43A) {
						marcas.add("moto_de_transito");
					}
					if (t == TipoDeCarro.MOTO_DA_POLICIA && tem(c, "socorro_cruz")) {
						marcas.add("moto_de_resgate");
					}
					for (String m : marcas) {
						l.add(new Coisa(m, c.x(), c.z(), m + "_" + Veiculos3.pose(c), Assinaturas.veiculo(c)[0] * 31 + m.hashCode()));
					}
				}
			}
		}
		Resgates.Troca resgates = Resgates.perto(r, x0, z0, x1, z1);
		for (Carro c : resgates.veiculos()) {
			if ((c.tipo() == TipoDeCarro.HATCH_SEM_TETO || c.tipo() == TipoDeCarro.SEDA_SEM_TETO) && dentro(c, x0, z0, x1, z1)) {
				l.add(new Coisa("resgate", c.x(), c.z(), "resgate_" + c.tipo().name().toLowerCase(Locale.ROOT), c.semente()));
			}
		}
		for (CarrosFortes.Cena cena : CarrosFortes.perto(r, x0, z0, x1, z1)) {
			Carro c = cena.carroForte();
			if (c != null && dentro(c, x0, z0, x1, z1)) {
				String f = tem(c, "furos") ? "carro_forte_arrombado" : "carro_forte_do_banco";
				l.add(new Coisa(f, c.x(), c.z(), f + "_" + Veiculos3.pose(c) + (cena.viatura() != null ? "_com_viatura" : ""), c.semente()));
			}
		}
		for (Calcada3C.Item it : Calcada3C.perto(r, x0, z0, x1, z1)) {
			if (dentro(it.carro(), x0, z0, x1, z1)) {
				String f = (it.carro().tipo() == TipoDeCarro.CARROCA_DE_CATADOR ? "carroca:" : "bicicleta3c:") + it.cena();
				l.add(new Coisa(f, it.carro().x(), it.carro().z(), f, Assinaturas.veiculo(it.carro())[0]));
			}
		}
		for (Calcada4C.Item it : Calcada4C.perto(r, x0, z0, x1, z1)) {
			if (dentro(it.carro(), x0, z0, x1, z1)) {
				String f = "bicicleta_infantil:" + it.cena() + "@" + it.onde();
				l.add(new Coisa(f, it.carro().x(), it.carro().z(), f, Assinaturas.veiculo(it.carro())[0]));
			}
		}
		for (AutoDeLinhaDoMetro.NoTunel n : AutoDeLinhaDoMetro.perto(r, x0, z0, x1, z1)) {
			if (dentro(n.carro(), x0, z0, x1, z1)) {
				l.add(new Coisa("auto_de_linha", n.carro().x(), n.carro().z(), "auto_de_linha_" + n.carga(), n.carro().semente()));
			}
		}
		return l;
	}

	static boolean dentro(Carro c, int x0, int z0, int x1, int z1) {
		return c.x() >= x0 && c.x() < x1 + 1 && c.z() >= z0 && c.z() < z1 + 1;
	}

	private static int acessorios = -1;

	/** Os bits dos acessórios da viatura da 4C (o TipoDeCarro.ACESSORIOS_DA_4C que a POLICIA tem). */
	static int acessoriosDaViatura() {
		if (acessorios < 0) {
			int b = 0;
			for (String s : TipoDeCarro.ACESSORIOS_DA_4C) {
				if (s.startsWith("viatura_")) {
					b |= TipoDeCarro.POLICIA.bit(s);
				}
			}
			acessorios = b;
		}
		return acessorios;
	}
}
