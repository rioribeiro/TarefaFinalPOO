package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record Venda(
        long id,
        long clienteId,
        String clienteNome,
        String data,
        List<VendaItem> itens,
        BigDecimal total,
        long entregadorId,
        String statusEntrega) {
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Venda(
            long id, long clienteId, String clienteNome, String data,
            List<VendaItem> itens, BigDecimal total) {
        this(id, clienteId, clienteNome, data, itens, total, 0, "Pedido realizado");
    }

    public Venda {
        if (statusEntrega == null || statusEntrega.isBlank()) {
            statusEntrega = "Pedido realizado";
        }
        if (clienteNome == null || clienteNome.isBlank()) {
            throw new IllegalArgumentException("O nome do cliente da venda é obrigatório.");
        }
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("A data da venda é obrigatória.");
        }
        LocalDateTime dataVenda;
        try {
            dataVenda = LocalDateTime.parse(data, FORMATO_DATA);
        } catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException("A data da venda é inválida.", ex);
        }
        if (dataVenda.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data da venda não pode estar no futuro.");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("A venda deve possuir ao menos um item.");
        }
        itens = List.copyOf(itens);
        if (total == null || total.signum() < 0) {
            throw new IllegalArgumentException("O total da venda não pode ser negativo.");
        }
        if (entregadorId < 0) {
            throw new IllegalArgumentException("O entregador da venda é inválido.");
        }
        if (!List.of("Pedido realizado", "Pedido enviado", "Pedido entregue")
                .contains(statusEntrega)) {
            throw new IllegalArgumentException("A situação da entrega é inválida.");
        }
    }
}
