package model;

import java.util.List;
import java.util.function.Function;

public abstract class DAOGenerico<T> {
    protected abstract List<T> registros(BancoDados.Estado estado);

    protected abstract long id(T entidade);

    public List<T> listar() {
        return BancoDados.consultar(estado -> List.copyOf(registros(estado)));
    }

    public T buscarId(long id) {
        return BancoDados.consultar(estado -> registros(estado).stream()
                .filter(entidade -> id(entidade) == id)
                .findFirst()
                .orElse(null));
    }

    protected final T inserir(Function<BancoDados.Estado, T> criar) {
        return BancoDados.transacionar(estado -> adicionar(estado, criar.apply(estado)));
    }

    protected final T adicionar(BancoDados.Estado estado, T entidade) {
        if (registros(estado).stream().anyMatch(atual -> id(atual) == id(entidade))) {
            throw new IllegalArgumentException("Já existe um registro com esse identificador.");
        }
        registros(estado).add(entidade);
        return entidade;
    }

    public final void atualizar(T atualizada) {
        BancoDados.transacionar(estado -> {
            List<T> itens = registros(estado);
            for (int i = 0; i < itens.size(); i++) {
                if (id(itens.get(i)) == id(atualizada)) {
                    itens.set(i, atualizada);
                    return null;
                }
            }
            throw registroNaoEncontrado();
        });
    }

    public final void excluir(long id) {
        BancoDados.transacionar(estado -> {
            List<T> itens = registros(estado);
            T existente = itens.stream()
                    .filter(entidade -> id(entidade) == id)
                    .findFirst()
                    .orElseThrow(this::registroNaoEncontrado);
            validarExclusao(estado, existente);
            itens.remove(existente);
            aposExclusao(estado, existente);
            return null;
        });
    }

    protected IllegalArgumentException registroNaoEncontrado() {
        return new IllegalArgumentException("Registro não encontrado.");
    }

    protected void validarExclusao(BancoDados.Estado estado, T entidade) {
    }

    protected void aposExclusao(BancoDados.Estado estado, T entidade) {
    }
}
