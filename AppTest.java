//DEPS com.google.code.gson:gson:2.13.2
//SOURCES src/main/java/model/*.java
//SOURCES src/main/java/service/*.java

import model.Categoria;
import model.CategoriaDAO;
import model.Cliente;
import model.ClienteDAO;
import model.Produto;
import model.ProdutoDAO;
import model.Venda;
import model.VendaDAO;
import model.VendaItem;
import service.Service;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AppTest {
    private AppTest() {
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("lista-poo12b-test");
        Path database = directory.resolve("comercio.json");
        System.setProperty("comercio.data", database.toString());

        try {
            Service.inicializar();
            validarEntidades();
            check(Service.clienteAutenticar("admin", "1234") != null, "admin seed login");
            check(Service.clienteAutenticar("admin", "senha-incorreta") == null, "reject invalid password");

            var cliente = Service.clienteInserir(
                    "Ana", "ana@example.com", "9999-0000", "senha123");
            expectInvalid(() -> Service.carrinhoComprar(cliente.id(), new LinkedHashMap<>()));
            expectInvalid(() -> Service.carrinhoComprar(cliente.id(), null));
            expectInvalid(() -> new VendaDAO().finalizarCompra(
                    cliente.id(), cliente.nome(), new LinkedHashMap<>()));
            check(Service.clienteAutenticar("ANA@example.com", "senha123") != null, "case-insensitive login");
            var outroCliente = Service.clienteInserir(
                    "Bia", "bia@example.com", "8888-0000", "senha123");
            expectInvalid(() -> Service.clienteInserir(
                    "Duplicada", "ANA@example.com", "7777-0000", "senha123"));
            expectInvalid(() -> Service.clienteAtualizar(
                    cliente.id(), "Ana", outroCliente.email(), "9999-0000", ""));

            var categoria = Service.categoriaListar().get(0);
            expectInvalid(() -> Service.categoriaInserir(categoria.nome()));
            byte[] imagemTeste = {(byte) 0x89, 0x50, 0x4e, 0x47};
            Produto produtoComImagem = Service.produtoInserir(
                    "Produto imagem teste", categoria.id(), "Descrição produto imagem",
                    12.50, 2, imagemTeste, "image/png");
            Path arquivoImagem = Service.caminhoImagem(produtoComImagem.imagem());
            check(Files.isRegularFile(arquivoImagem), "uploaded image saved on product creation");
            Service.produtoExcluir(produtoComImagem.id());
            check(!Files.exists(arquivoImagem), "unused product image removed on deletion");
            expectInvalid(() -> Service.produtoInserir(
                    "Imagem inválida", categoria.id(), "Descrição imagem inválida",
                    12.50, 2, imagemTeste, "image/gif"));
            Produto segundoProduto = Service.produtoListar().get(1);
            expectInvalid(() -> Service.produtoInserir(
                    "Descrição duplicada", segundoProduto.categoriaId(),
                    segundoProduto.descricao(), 1, 1));
            check(Service.produtoPesquisar("mouse", 0).size() == 1, "product text search");
            check(Service.produtoPesquisar("", categoria.id()).stream()
                    .allMatch(item -> item.categoriaId() == categoria.id()),
                    "product category filter");

            var carrinhoProtegido = Service.carrinhoAdicionar(
                    cliente.id(), new LinkedHashMap<>(), segundoProduto.id(), 1);
            check(carrinhoProtegido.get(segundoProduto.id()) == 1, "tracked cart item");
            check(Service.carrinhoBuscar(cliente.id()).equals(carrinhoProtegido),
                    "persisted cart restored for customer session");
            expectInvalid(() -> Service.carrinhoAdicionar(null, segundoProduto.id(), 1));
            expectInvalid(() -> Service.carrinhoAdicionar(
                    new LinkedHashMap<>(), segundoProduto.id(), 0));
            expectInvalid(() -> Service.carrinhoComprar(
                    cliente.id(), Map.of(Long.MAX_VALUE, 1)));
            expectInvalid(() -> Service.produtoExcluir(segundoProduto.id()));
            expectInvalid(() -> Service.clienteExcluir(cliente.id()));
            expectInvalid(() -> new ProdutoDAO().excluir(segundoProduto.id()));
            expectInvalid(() -> new ClienteDAO().excluir(cliente.id()));
            check(new CategoriaDAO().buscarId(categoria.id()) != null, "inherited DAO lookup");
            Service.carrinhoLimpar(cliente.id());
            Service.produtoExcluir(segundoProduto.id());

            Produto produtoSemImagem = Service.produtoListar().get(0);
            Service.produtoAtualizar(
                    produtoSemImagem.id(), produtoSemImagem.nome(),
                    produtoSemImagem.categoriaId(), produtoSemImagem.descricao(),
                    produtoSemImagem.preco().doubleValue(), produtoSemImagem.estoque(),
                    imagemTeste, "image/png");
            Produto produto = Service.produtoListar().stream()
                    .filter(item -> item.id() == produtoSemImagem.id())
                    .findFirst().orElseThrow();
            check(Files.isRegularFile(Service.caminhoImagem(produto.imagem())),
                    "product image persisted");
            var carrinho = Service.carrinhoAdicionar(
                    new java.util.LinkedHashMap<>(), produto.id(), 2);
            check(Service.carrinhoListar(carrinho).get(0).quantidade() == 2, "cart quantity");
            expectInvalid(() -> Service.carrinhoAdicionar(carrinho, produto.id(), 10_000));
            expectInvalid(() -> Service.carrinhoAdicionar(
                    carrinho, produto.id(), Integer.MAX_VALUE));
            Map<Long, Integer> estoqueInsuficiente = Map.of(produto.id(), 10_000);
            expectInvalid(() -> Service.carrinhoComprar(cliente.id(), estoqueInsuficiente));
            check(Service.produtoListar().stream()
                    .filter(item -> item.id() == produto.id())
                    .findFirst().orElseThrow().estoque() == produto.estoque(),
                    "failed checkout does not change stock");
            check(Service.vendaListar().isEmpty(), "failed checkout does not create sale");
            Map<Long, Integer> itemInvalido = new LinkedHashMap<>();
            itemInvalido.put(produto.id(), 0);
            expectInvalid(() -> Service.carrinhoComprar(cliente.id(), itemInvalido));

            var venda = Service.carrinhoComprar(cliente.id(), carrinho);
            check(venda.itens().size() == 1, "order line");
            check(venda.itens().get(0).imagem().equals(produto.imagem()),
                    "order keeps product image snapshot");
            check(Service.vendaListarCliente(cliente.id()).size() == 1, "customer order history");
            expectInvalid(() -> Service.produtoExcluir(produto.id()));
            expectInvalid(() -> Service.clienteExcluir(cliente.id()));
            expectInvalid(() -> new ProdutoDAO().excluir(produto.id()));
            expectInvalid(() -> new ClienteDAO().excluir(cliente.id()));
            check(Service.produtoListar().stream()
                    .filter(item -> item.id() == produto.id())
                    .findFirst().orElseThrow().estoque() == produto.estoque() - 2, "stock after checkout");

            Cliente entregador = Service.entregadorInserir(
                    "Carlos", "carlos@example.com", "7777-0000", "senha123");
            check(entregador.entregador(), "delivery account role");
            Service.entregadorAtualizar(
                    entregador.id(), "Carlos Silva", entregador.email(),
                    entregador.fone(), "");
            check(Service.clienteBuscarId(entregador.id()).entregador(),
                    "delivery profile update preserves role");
            check(Service.vendaEntregasDoEntregador(entregador.id()).isEmpty(),
                    "delivery list starts empty");
            expectInvalid(() -> Service.vendaConfirmarEntrega(venda.id(), entregador.id()));
            Service.vendaAtribuirEntregador(venda.id(), entregador.id());
            check(Service.vendaEntregasDoEntregador(entregador.id()).size() == 1,
                    "assigned delivery visible");
            Service.vendaMarcarEnviada(venda.id());
            expectInvalid(() -> Service.vendaConfirmarEntrega(venda.id(), outroCliente.id()));
            Service.vendaConfirmarEntrega(venda.id(), entregador.id());
            check(Service.vendaListar().get(0).statusEntrega().equals("Pedido entregue"),
                    "delivery confirmation updates order state");
            expectInvalid(() -> Service.vendaMarcarEnviada(venda.id()));
            expectInvalid(() -> Service.entregadorExcluir(entregador.id()));
            Produto produtoAtual = Service.produtoListar().stream()
                    .filter(item -> item.id() == produto.id())
                    .findFirst().orElseThrow();
            Service.produtoAtualizar(
                    produtoAtual.id(), produtoAtual.nome(), produtoAtual.categoriaId(),
                    produtoAtual.descricao(), produtoAtual.preco().doubleValue(),
                    produtoAtual.estoque(), new byte[]{1, 2, 3}, "image/jpeg");
            check(Files.isRegularFile(Service.caminhoImagem(venda.itens().get(0).imagem())),
                    "order image remains available after product image replacement");

            expectInvalid(() -> Service.categoriaExcluir(produto.categoriaId()));
            expectInvalid(() -> Service.produtoReajustar(0));
            Service.produtoReajustar(10);
            Produto reajustado = Service.produtoListar().stream()
                    .filter(item -> item.id() == produto.id())
                    .findFirst().orElseThrow();
            check(reajustado.preco().toPlainString().equals("65.89"), "price adjustment");

            String savedData = Files.readString(database);
            check(savedData.contains("ana@example.com"), "persisted customer");
            check(!savedData.contains("senha123"), "password is not stored in plain text");
            check(Service.vendaListar().size() == 1, "persisted order");
            check(savedData.contains("statusEntrega"), "delivery state persisted");
            check(com.google.gson.JsonParser.parseString(savedData).getAsJsonObject()
                    .getAsJsonObject("carrinhos").size() == 0, "checked-out cart is removed");
            System.out.println("All AppTest checks passed.");
        } finally {
            try (var files = Files.walk(directory)) {
                for (Path path : files.sorted((first, second) -> second.compareTo(first)).toList()) {
                    Files.delete(path);
                }
            }
        }
    }

    private static void validarEntidades() {
        expectInvalid(() -> new Cliente(1, " ", "ana@example.com", "fone", "salt", "hash", false));
        expectInvalid(() -> new Cliente(1, "Ana", " ", "fone", "salt", "hash", false));
        expectInvalid(() -> new Cliente(1, "Ana", "ana@example.com", "fone", "salt", " ", false));
        expectInvalid(() -> new Categoria(1, " "));
        expectInvalid(() -> new Produto(
                1, "Produto", 1, " ", BigDecimal.ONE, 0));
        expectInvalid(() -> new Produto(
                1, "Produto", 1, "Descrição", BigDecimal.ONE.negate(), 0));
        expectInvalid(() -> new Produto(
                1, "Produto", 1, "Descrição", BigDecimal.ONE, -1));
        expectInvalid(() -> new VendaItem(1, "Produto", -1, BigDecimal.ONE));
        expectInvalid(() -> new VendaItem(1, "Produto", 1, BigDecimal.ONE.negate()));
        VendaItem itemSemCusto = new VendaItem(1, "Produto", 0, BigDecimal.ZERO);
        String dataFutura = LocalDateTime.now().plusDays(1)
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        expectInvalid(() -> new Venda(
                1, 1, "Ana", dataFutura, java.util.List.of(itemSemCusto), BigDecimal.ZERO));
    }

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("Failed: " + name);
        }
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected validation failure.
        }
    }
}
