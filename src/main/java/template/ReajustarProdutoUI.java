package template;

import io.javelit.core.Jt;
import service.Service;

public final class ReajustarProdutoUI {
    private ReajustarProdutoUI() {
    }

    public static void main() {
        Jt.header("Reajustar preços").use();
        var produtos = Service.produtoListar();
        if (produtos.isEmpty()) {
            Jt.info("Nenhum produto cadastrado.").use();
            return;
        }
        Jt.table(UIUtil.linhasProdutos(produtos)).use();
        double percentual = Jt.numberInput("Percentual de reajuste", Double.class)
                .minValue(0.01)
                .value(5.0)
                .key("reajuste-percentual")
                .use();
        if (Jt.button("Aplicar reajuste").key("reajuste-aplicar").use()) {
            UIUtil.executar(
                    () -> Service.produtoReajustar(percentual),
                    "Preços reajustados em " + percentual + "%.");
        }
    }
}
