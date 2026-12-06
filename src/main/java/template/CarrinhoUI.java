package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CarrinhoUI {
    private CarrinhoUI() {
    }

    public static void main(Cliente cliente) {
        Jt.header("Meu carrinho").use();
        Map<Long, Integer> carrinho = lerCarrinho();
        List<Service.ItemCarrinho> itens = Service.carrinhoListar(carrinho);
        if (itens.isEmpty()) {
            Jt.info("Seu carrinho está vazio.").use();
            return;
        }

        List<Map<String, Object>> linhas = new ArrayList<>();
        for (Service.ItemCarrinho item : itens) {
            UIUtil.exibirImagem(item.produto().imagem(), item.produto().nome());
            linhas.add(UIUtil.linha(
                    "Produto", item.produto().nome(),
                    "Quantidade", item.quantidade(),
                    "Preço unitário", UIUtil.moeda(item.produto().preco()),
                    "Subtotal", UIUtil.moeda(item.produto().preco()
                            .multiply(java.math.BigDecimal.valueOf(item.quantidade())))));
        }
        Jt.table(linhas).use();
        Jt.subheader("Total: " + UIUtil.moeda(Service.carrinhoTotal(carrinho))).use();
        if (Jt.button("Confirmar compra").key("carrinho-comprar").use()) {
            try {
                var venda = Service.carrinhoComprar(cliente.id(), carrinho);
                Jt.sessionState().remove("carrinho");
                Jt.sessionState().put(
                        "mensagem", "Compra #" + venda.id() + " confirmada com sucesso.");
                Jt.rerun();
            } catch (IllegalArgumentException ex) {
                Jt.error(ex.getMessage()).use();
            }
        }
    }

    public static Map<Long, Integer> lerCarrinho() {
        Object valor = Jt.sessionState().get("carrinho");
        if (valor == null) {
            return new LinkedHashMap<>();
        }
        if (!(valor instanceof Map<?, ?> mapa)) {
            throw new IllegalStateException("O carrinho da sessão está em formato inválido.");
        }
        Map<Long, Integer> carrinho = new LinkedHashMap<>();
        for (Map.Entry<?, ?> item : mapa.entrySet()) {
            if (!(item.getKey() instanceof Long id)
                    || !(item.getValue() instanceof Integer quantidade)) {
                throw new IllegalStateException("O carrinho da sessão contém um item inválido.");
            }
            carrinho.put(id, quantidade);
        }
        return carrinho;
    }

    public static void salvarCarrinho(Map<Long, Integer> carrinho) {
        Jt.sessionState().put("carrinho", carrinho);
    }
}
