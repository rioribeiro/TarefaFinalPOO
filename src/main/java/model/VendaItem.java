package model;

import java.math.BigDecimal;

public record VendaItem(
        long produtoId, String produtoNome, int quantidade, BigDecimal precoUnitario, String imagem) {
    public VendaItem(long produtoId, String produtoNome, int quantidade, BigDecimal precoUnitario) {
        this(produtoId, produtoNome, quantidade, precoUnitario, null);
    }

    public VendaItem {
        if (produtoNome == null || produtoNome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto da venda é obrigatório.");
        }
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade do item não pode ser negativa.");
        }
        if (precoUnitario == null || precoUnitario.signum() < 0) {
            throw new IllegalArgumentException("O preço do item não pode ser negativo.");
        }
    }
}
