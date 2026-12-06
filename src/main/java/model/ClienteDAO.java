package model;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ClienteDAO extends DAOGenerico<Cliente> {
    @Override
    protected List<Cliente> registros(BancoDados.Estado estado) {
        return estado.clientes;
    }

    @Override
    protected long id(Cliente cliente) {
        return cliente.id();
    }

    @Override
    protected IllegalArgumentException registroNaoEncontrado() {
        return new IllegalArgumentException("Cliente não encontrado.");
    }

    public Cliente buscarEmail(String email) {
        String normalizado = normalizarEmail(email);
        return BancoDados.consultar(estado -> estado.clientes.stream()
                .filter(cliente -> cliente.email().equals(normalizado))
                .findFirst()
                .orElse(null));
    }

    public Cliente inserir(
            String nome, String email, String fone, String salt, String senhaHash, boolean admin) {
        return inserir(nome, email, fone, salt, senhaHash, admin, false);
    }

    public Cliente inserir(
            String nome, String email, String fone, String salt, String senhaHash,
            boolean admin, boolean entregador) {
        return inserir(estado -> new Cliente(
                estado.gerarId(), nome, normalizarEmail(email), fone,
                salt, senhaHash, admin, entregador));
    }

    @Override
    protected void validarExclusao(BancoDados.Estado estado, Cliente cliente) {
        if (cliente.admin()) {
            throw new IllegalArgumentException("A conta administrativa não pode ser excluída.");
        }
        boolean possuiVendas = estado.vendas.stream()
                .anyMatch(venda -> venda.clienteId() == cliente.id());
        if (possuiVendas) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um cliente que possui vendas.");
        }
        if (estado.vendas.stream().anyMatch(venda -> venda.entregadorId() == cliente.id())) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um entregador associado a vendas.");
        }
        Map<String, Integer> carrinho = estado.carrinhos.get(Long.toString(cliente.id()));
        if (carrinho != null && !carrinho.isEmpty()) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um cliente que possui itens no carrinho.");
        }
    }

    @Override
    protected void aposExclusao(BancoDados.Estado estado, Cliente cliente) {
        estado.carrinhos.remove(Long.toString(cliente.id()));
    }

    public boolean emailEmUso(String email, long ignorarId) {
        String normalizado = normalizarEmail(email);
        return BancoDados.consultar(estado -> estado.clientes.stream()
                .anyMatch(cliente -> cliente.id() != ignorarId
                        && cliente.email().equals(normalizado)));
    }

    private static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
