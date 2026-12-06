package model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class BancoDados {
    private static final Path ARQUIVO =
            Path.of(System.getProperty("comercio.data", "data/comercio.json"));
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Estado ESTADO = carregar();

    private BancoDados() {
    }

    public static synchronized <T> T consultar(Function<Estado, T> consulta) {
        return consulta.apply(ESTADO);
    }

    public static synchronized <T> T transacionar(Function<Estado, T> operacao) {
        T resultado = operacao.apply(ESTADO);
        salvar();
        return resultado;
    }

    private static Estado carregar() {
        if (!Files.exists(ARQUIVO)) {
            return new Estado();
        }
        try {
            Estado estado = GSON.fromJson(
                    Files.readString(ARQUIVO, StandardCharsets.UTF_8), Estado.class);
            if (estado == null) {
                throw new IllegalStateException("O arquivo de dados do comércio está vazio.");
            }
            estado.normalizar();
            return estado;
        } catch (IOException ex) {
            throw new UncheckedIOException("Não foi possível ler " + ARQUIVO, ex);
        }
    }

    private static void salvar() {
        try {
            Path parent = ARQUIVO.toAbsolutePath().getParent();
            Files.createDirectories(parent);
            Path temporario = ARQUIVO.resolveSibling(ARQUIVO.getFileName() + ".tmp");
            Files.writeString(temporario, GSON.toJson(ESTADO), StandardCharsets.UTF_8);
            try {
                Files.move(
                        temporario, ARQUIVO, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporario, ARQUIVO, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("Não foi possível salvar " + ARQUIVO, ex);
        }
    }

    public static final class Estado {
        public long proximoId = 1;
        public List<Categoria> categorias = new ArrayList<>();
        public List<Cliente> clientes = new ArrayList<>();
        public List<Produto> produtos = new ArrayList<>();
        public List<Venda> vendas = new ArrayList<>();
        public Map<String, Map<String, Integer>> carrinhos = new LinkedHashMap<>();

        public long gerarId() {
            return proximoId++;
        }

        private void normalizar() {
            if (categorias == null) categorias = new ArrayList<>();
            if (clientes == null) clientes = new ArrayList<>();
            if (produtos == null) produtos = new ArrayList<>();
            if (vendas == null) vendas = new ArrayList<>();
            if (carrinhos == null) carrinhos = new LinkedHashMap<>();
            for (int i = 0; i < vendas.size(); i++) {
                Venda venda = vendas.get(i);
                if (venda.statusEntrega() == null) {
                    vendas.set(i, new Venda(
                            venda.id(), venda.clienteId(), venda.clienteNome(), venda.data(),
                            venda.itens(), venda.total(), venda.entregadorId(), "Pedido realizado"));
                }
            }
            long maiorId = 0;
            for (Categoria categoria : categorias) maiorId = Math.max(maiorId, categoria.id());
            for (Cliente cliente : clientes) maiorId = Math.max(maiorId, cliente.id());
            for (Produto produto : produtos) maiorId = Math.max(maiorId, produto.id());
            for (Venda venda : vendas) maiorId = Math.max(maiorId, venda.id());
            proximoId = Math.max(proximoId, maiorId + 1);
        }
    }
}
