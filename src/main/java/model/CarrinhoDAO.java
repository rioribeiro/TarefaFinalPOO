package model;

import java.util.LinkedHashMap;
import java.util.Map;

public final class CarrinhoDAO {
    public Map<Long, Integer> buscar(long clienteId) {
        return BancoDados.consultar(estado -> {
            Map<String, Integer> itens = estado.carrinhos.get(Long.toString(clienteId));
            if (itens == null) {
                return Map.of();
            }
            Map<Long, Integer> carrinho = new LinkedHashMap<>();
            for (Map.Entry<String, Integer> item : itens.entrySet()) {
                long produtoId;
                try {
                    produtoId = Long.parseLong(item.getKey());
                } catch (NumberFormatException ex) {
                    throw new IllegalStateException(
                            "O carrinho persistido contém um produto inválido.", ex);
                }
                if (produtoId <= 0 || item.getValue() == null || item.getValue() <= 0) {
                    throw new IllegalStateException(
                            "O carrinho persistido contém uma quantidade inválida.");
                }
                carrinho.put(produtoId, item.getValue());
            }
            return carrinho;
        });
    }

    public void salvar(long clienteId, Map<Long, Integer> carrinho) {
        BancoDados.transacionar(estado -> {
            Map<String, Integer> itens = new LinkedHashMap<>();
            carrinho.forEach((produtoId, quantidade) ->
                    itens.put(Long.toString(produtoId), quantidade));
            if (itens.isEmpty()) {
                estado.carrinhos.remove(Long.toString(clienteId));
            } else {
                estado.carrinhos.put(Long.toString(clienteId), itens);
            }
            return null;
        });
    }

    public void excluir(long clienteId) {
        BancoDados.transacionar(estado -> {
            estado.carrinhos.remove(Long.toString(clienteId));
            return null;
        });
    }
}
