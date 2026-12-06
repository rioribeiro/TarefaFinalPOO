package template;

import io.javelit.core.Jt;
import model.Cliente;
import model.Categoria;
import model.Produto;
import service.Service;

import java.util.ArrayList;
import java.util.List;

public final class ListarProdutoUI {
    private ListarProdutoUI() {
    }

    public static void main(Cliente cliente) {
        Jt.header("Produtos").use();
        List<Categoria> categorias = new ArrayList<>();
        categorias.add(new Categoria(0, "Todas"));
        categorias.addAll(Service.categoriaListar());
        Categoria categoria = Jt.selectbox("Filtrar por categoria", categorias)
                .formatFunction(Categoria::nome)
                .key("cliente-filtro-categoria")
                .use();
        String consulta = Jt.textInput("Pesquisar por nome ou descrição")
                .key("cliente-pesquisa-produtos")
                .use();
        List<Produto> produtos = Service.produtoPesquisar(consulta, categoria.id());
        if (produtos.isEmpty()) {
            Jt.info("Nenhum produto corresponde à pesquisa.").use();
            return;
        }
        Jt.table(UIUtil.linhasProdutos(produtos)).use();
        for (Produto produto : produtos) {
            UIUtil.exibirImagem(produto.imagem(), produto.nome());
            Jt.markdown(
                    "**" + produto.nome() + "** — " + produto.descricao()
                            + "  \nPreço: " + UIUtil.moeda(produto.preco())
                            + " · Estoque: " + produto.estoque())
                    .use();
        }
        Jt.subheader("Adicionar ao carrinho").use();
        Produto selecionado = Jt.selectbox("Produto", produtos)
                .formatFunction(produto -> produto.nome() + " — " + UIUtil.moeda(produto.preco()))
                .key("cliente-produto")
                .use();
        if (selecionado.estoque() == 0) {
            Jt.info("Este produto está sem estoque.").use();
            return;
        }
        var form = Jt.form().key("cliente-carrinho-form").use();
        int quantidade = Jt.numberInput("Quantidade", Integer.class)
                .minValue(1)
                .value(1)
                .key("cliente-quantidade")
                .use(form);
        if (Jt.formSubmitButton("Adicionar ao carrinho")
                .key("cliente-adicionar")
                .use(form)) {
            try {
                CarrinhoUI.salvarCarrinho(
                        Service.carrinhoAdicionar(
                                cliente.id(), CarrinhoUI.lerCarrinho(),
                                selecionado.id(), quantidade));
                Jt.success("Produto adicionado ao carrinho.").use();
            } catch (IllegalArgumentException ex) {
                Jt.error(ex.getMessage()).use();
            }
        }
    }
}
