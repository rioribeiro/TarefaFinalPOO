package template;

import io.javelit.core.Jt;
import model.Cliente;
import model.Venda;
import service.Service;

import java.util.List;

public final class EntregasUI {
    private EntregasUI() {
    }

    public static void main(Cliente entregador) {
        Jt.header("Minhas entregas").use();
        List<Venda> vendas = Service.vendaEntregasDoEntregador(entregador.id());
        if (vendas.isEmpty()) {
            Jt.info("Você ainda não possui pedidos atribuídos.").use();
            return;
        }
        Jt.table(VendasUI.linhas(vendas, true)).use();
        for (Venda venda : vendas) {
            Jt.subheader("Pedido #" + venda.id() + " — " + venda.statusEntrega()).use();
            if (venda.statusEntrega().equals("Pedido enviado")
                    && Jt.button("Confirmar entrega")
                            .key("entrega-confirmar-" + venda.id())
                            .use()) {
                UIUtil.executar(
                        () -> Service.vendaConfirmarEntrega(venda.id(), entregador.id()),
                        "Entrega confirmada.");
            }
        }
    }
}
