package template;

import io.javelit.core.Jt;
import model.Cliente;
import model.Categoria;
import model.Produto;
import service.Service;

import java.util.ArrayList;
import java.util.List;

public final class ListarProdutoUI {
    private static final int COLUNAS_POR_LINHA = 3;

    private ListarProdutoUI() {
    }

    public static void main(Cliente cliente) {
        Jt.header("Encontre seu próximo produto").use();
        Jt.text("Explore o catálogo, filtre por categoria e adicione itens ao seu carrinho.")
                .use();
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
        Jt.text(produtos.size() + (produtos.size() == 1
                ? " produto encontrado"
                : " produtos encontrados")).use();

        for (int inicio = 0; inicio < produtos.size(); inicio += COLUNAS_POR_LINHA) {
            var colunas = Jt.columns(COLUNAS_POR_LINHA)
                    .key("cliente-catalogo-linha-" + inicio)
                    .border(true)
                    .use();
            int fim = Math.min(inicio + COLUNAS_POR_LINHA, produtos.size());
            for (int indice = inicio; indice < fim; indice++) {
                Produto produto = produtos.get(indice);
                var coluna = colunas.col(indice - inicio);
                UIUtil.exibirImagem(produto.imagem(), produto.nome(), coluna);
                Jt.text(UIUtil.nomeCategoria(produto.categoriaId())).use(coluna);
                Jt.subheader(produto.nome()).use(coluna);
                Jt.text(produto.descricao()).use(coluna);
                Jt.markdown("### " + UIUtil.moeda(produto.preco())).use(coluna);

                if (produto.estoque() == 0) {
                    Jt.info("Indisponível no momento.").use(coluna);
                    continue;
                }

                Jt.text("Disponível para compra").use(coluna);
                int quantidade = Jt.numberInput("Quantidade", Integer.class)
                        .minValue(1)
                        .maxValue(produto.estoque())
                        .value(1)
                        .key("cliente-quantidade-" + produto.id())
                        .use(coluna);
                if (Jt.button("Adicionar ao carrinho")
                        .key("cliente-adicionar-" + produto.id())
                        .use(coluna)) {
                    try {
                        CarrinhoUI.salvarCarrinho(
                                Service.carrinhoAdicionar(
                                        cliente.id(), CarrinhoUI.lerCarrinho(),
                                        produto.id(), quantidade));
                        Jt.success("Produto adicionado ao carrinho.").use();
                    } catch (IllegalArgumentException ex) {
                        Jt.error(ex.getMessage()).use();
                    }
                }
            }
        }
    }
}
