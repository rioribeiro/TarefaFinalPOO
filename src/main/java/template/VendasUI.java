package template;

import io.javelit.core.Jt;
import model.Cliente;
import model.Venda;
import service.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class VendasUI {
    private VendasUI() {
    }

    public static void main() {
        Jt.header("Vendas e pedidos").use();
        List<Venda> vendas = Service.vendaListar();
        if (vendas.isEmpty()) {
            Jt.info("Ainda não há vendas registradas.").use();
            return;
        }
        Jt.table(linhas(vendas, true)).use();
        List<Cliente> entregadores = Service.entregadorListar();
        for (Venda venda : vendas) {
            if (!venda.statusEntrega().equals("Pedido realizado")) {
                continue;
            }
            Jt.subheader("Pedido #" + venda.id() + " — " + venda.statusEntrega()).use();
            if (entregadores.isEmpty()) {
                Jt.info("Cadastre um entregador antes de enviar pedidos.").use();
                continue;
            }
            int indice = 0;
            for (int i = 0; i < entregadores.size(); i++) {
                if (entregadores.get(i).id() == venda.entregadorId()) {
                    indice = i;
                    break;
                }
            }
            Cliente entregador = Jt.selectbox("Entregador do pedido #" + venda.id(), entregadores)
                    .formatFunction(item -> item.nome() + " — " + item.email())
                    .index(indice)
                    .key("venda-entregador-" + venda.id())
                    .use();
            if (Jt.button("Atribuir entregador")
                    .key("venda-atribuir-" + venda.id())
                    .use()) {
                UIUtil.executar(
                        () -> Service.vendaAtribuirEntregador(venda.id(), entregador.id()),
                        "Entregador atribuído.");
            }
            if (venda.entregadorId() != 0
                    && Jt.button("Marcar como enviado")
                            .key("venda-enviar-" + venda.id())
                            .use()) {
                UIUtil.executar(
                        () -> Service.vendaMarcarEnviada(venda.id()),
                        "Pedido marcado como enviado.");
            }
        }
    }

    public static List<Map<String, Object>> linhas(List<Venda> vendas, boolean incluirCliente) {
        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Venda venda : vendas) {
            Map<String, Object> linha = UIUtil.linha("Pedido", venda.id());
            if (incluirCliente) {
                linha.put("Cliente", venda.clienteNome());
            }
            linha.put("Data", venda.data());
            linha.put("Situação da entrega", venda.statusEntrega());
            linha.put("Entregador", venda.entregadorId() == 0
                    ? "Não atribuído"
                    : Service.entregadorNome(venda.entregadorId()));
            linha.put("Itens", venda.itens().stream()
                    .map(item -> item.produtoNome() + " x" + item.quantidade())
                    .reduce((first, second) -> first + ", " + second)
                    .orElse(""));
            linha.put("Total", UIUtil.moeda(venda.total()));
            linhas.add(linha);
        }
        return linhas;
    }
}
