package model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public final class ProdutoDAO extends DAOGenerico<Produto> {
    @Override
    protected List<Produto> registros(BancoDados.Estado estado) {
        return estado.produtos;
    }

    @Override
    protected long id(Produto produto) {
        return produto.id();
    }

    @Override
    protected IllegalArgumentException registroNaoEncontrado() {
        return new IllegalArgumentException("Produto não encontrado.");
    }

    public Produto inserir(
            String nome, long categoriaId, String descricao, BigDecimal preco, int estoque) {
        return inserir(nome, categoriaId, descricao, preco, estoque, null);
    }

    public Produto inserir(
            String nome, long categoriaId, String descricao, BigDecimal preco,
            int estoque, String imagem) {
        return inserir(estado -> new Produto(
                estado.gerarId(), nome, categoriaId, descricao, preco, estoque, imagem));
    }

    @Override
    protected void validarExclusao(BancoDados.Estado estado, Produto produto) {
        String idProduto = Long.toString(produto.id());
        boolean emCarrinho = estado.carrinhos.values().stream()
                .anyMatch(carrinho -> carrinho != null && carrinho.containsKey(idProduto));
        if (emCarrinho) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um produto que está em um carrinho.");
        }
        boolean emVenda = estado.vendas.stream()
                .flatMap(venda -> venda.itens().stream())
                .anyMatch(item -> item.produtoId() == produto.id());
        if (emVenda) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um produto que possui vendas.");
        }
    }

    public boolean descricaoEmUso(String descricao, long ignorarId) {
        String normalizada = normalizarDescricao(descricao);
        return BancoDados.consultar(estado -> estado.produtos.stream()
                .anyMatch(produto -> produto.id() != ignorarId
                        && normalizarDescricao(produto.descricao()).equals(normalizada)));
    }

    public void reajustar(BigDecimal multiplicador) {
        BancoDados.transacionar(estado -> {
            for (int i = 0; i < estado.produtos.size(); i++) {
                Produto produto = estado.produtos.get(i);
                estado.produtos.set(i, new Produto(
                        produto.id(), produto.nome(), produto.categoriaId(), produto.descricao(),
                        produto.preco().multiply(multiplicador)
                                .setScale(2, java.math.RoundingMode.HALF_UP),
                        produto.estoque(), produto.imagem()));
            }
            return null;
        });
    }

    private static String normalizarDescricao(String descricao) {
        return descricao == null ? "" : descricao.trim().toLowerCase(Locale.ROOT);
    }
}
