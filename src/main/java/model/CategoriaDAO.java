package model;

import java.util.List;
import java.util.Locale;

public final class CategoriaDAO extends DAOGenerico<Categoria> {
    @Override
    protected List<Categoria> registros(BancoDados.Estado estado) {
        return estado.categorias;
    }

    @Override
    protected long id(Categoria categoria) {
        return categoria.id();
    }

    @Override
    protected IllegalArgumentException registroNaoEncontrado() {
        return new IllegalArgumentException("Categoria não encontrada.");
    }

    public Categoria inserir(String nome) {
        return inserir(estado -> new Categoria(estado.gerarId(), nome));
    }

    @Override
    protected void validarExclusao(BancoDados.Estado estado, Categoria categoria) {
        if (estado.produtos.stream()
                .anyMatch(produto -> produto.categoriaId() == categoria.id())) {
            throw new IllegalArgumentException(
                    "Não é possível excluir uma categoria que possui produtos.");
        }
    }

    public boolean nomeEmUso(String nome, long ignorarId) {
        String normalizado = nome.toLowerCase(Locale.ROOT);
        return BancoDados.consultar(estado -> estado.categorias.stream()
                .anyMatch(categoria -> categoria.id() != ignorarId
                        && categoria.nome().toLowerCase(Locale.ROOT).equals(normalizado)));
    }
}
