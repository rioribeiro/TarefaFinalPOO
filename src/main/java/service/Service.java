package service;

import model.Categoria;
import model.CategoriaDAO;
import model.CarrinhoDAO;
import model.Cliente;
import model.ClienteDAO;
import model.Produto;
import model.ProdutoDAO;
import model.Venda;
import model.VendaDAO;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class Service {
    private static final CategoriaDAO CATEGORIAS = new CategoriaDAO();
    private static final CarrinhoDAO CARRINHOS = new CarrinhoDAO();
    private static final ClienteDAO CLIENTES = new ClienteDAO();
    private static final ProdutoDAO PRODUTOS = new ProdutoDAO();
    private static final VendaDAO VENDAS = new VendaDAO();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int PASSWORD_ITERATIONS = 120_000;
    private static final int PASSWORD_KEY_LENGTH = 256;

    private Service() {
    }

    public static synchronized void inicializar() {
        if (CLIENTES.buscarEmail("admin") == null) {
            String salt = gerarSalt();
            CLIENTES.inserir("Admin", "admin", "fone", salt, hashSenha("1234", salt), true);
        }
        if (CATEGORIAS.listar().isEmpty() && PRODUTOS.listar().isEmpty()) {
            Categoria livros = CATEGORIAS.inserir("Livros");
            Categoria eletronicos = CATEGORIAS.inserir("Eletrônicos");
            PRODUTOS.inserir(
                    "Livro de Java", livros.id(), "Introdução à programação Java",
                    new BigDecimal("59.90"), 20);
            PRODUTOS.inserir(
                    "Teclado mecânico", eletronicos.id(), "Teclado para computador",
                    new BigDecimal("249.90"), 8);
            PRODUTOS.inserir(
                    "Mouse sem fio", eletronicos.id(), "Mouse óptico sem fio",
                    new BigDecimal("89.90"), 15);
        }
    }

    public static List<Categoria> categoriaListar() {
        return CATEGORIAS.listar();
    }

    public static synchronized Categoria categoriaInserir(String nome) {
        String nomeValido = textoObrigatorio(nome, "Informe o nome da categoria.");
        if (CATEGORIAS.nomeEmUso(nomeValido, -1)) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome.");
        }
        return CATEGORIAS.inserir(nomeValido);
    }

    public static synchronized void categoriaAtualizar(long id, String nome) {
        String nomeValido = textoObrigatorio(nome, "Informe o nome da categoria.");
        if (CATEGORIAS.nomeEmUso(nomeValido, id)) {
            throw new IllegalArgumentException("Já existe uma categoria com esse nome.");
        }
        if (CATEGORIAS.buscarId(id) == null) {
            throw new IllegalArgumentException("Categoria não encontrada.");
        }
        CATEGORIAS.atualizar(new Categoria(id, nomeValido));
    }

    public static synchronized void categoriaExcluir(long id) {
        CATEGORIAS.excluir(id);
    }

    public static List<Cliente> clienteListar() {
        return CLIENTES.listar();
    }

    public static Cliente clienteBuscarId(long id) {
        return CLIENTES.buscarId(id);
    }

    public static synchronized Cliente clienteAutenticar(String email, String senha) {
        Cliente cliente = CLIENTES.buscarEmail(email);
        if (cliente == null || senha == null) {
            return null;
        }
        byte[] informado = Base64.getDecoder().decode(hashSenha(senha, cliente.salt()));
        byte[] armazenado = Base64.getDecoder().decode(cliente.senhaHash());
        return MessageDigest.isEqual(informado, armazenado) ? cliente : null;
    }

    public static synchronized Cliente clienteInserir(
            String nome, String email, String fone, String senha) {
        return clienteInserir(nome, email, fone, senha, false);
    }

    public static synchronized Cliente clienteInserir(
            String nome, String email, String fone, String senha, boolean entregador) {
        validarDadosCliente(nome, email, fone);
        String emailNormalizado = normalizarEmail(email);
        if (emailNormalizado.equals("admin")) {
            throw new IllegalArgumentException("O e-mail admin é reservado.");
        }
        validarSenha(senha);
        if (CLIENTES.emailEmUso(emailNormalizado, -1)) {
            throw new IllegalArgumentException("Já existe uma conta com esse e-mail.");
        }
        String salt = gerarSalt();
        return CLIENTES.inserir(
                nome.trim(), emailNormalizado, fone.trim(), salt,
                hashSenha(senha, salt), false, entregador);
    }

    public static synchronized void clienteAtualizar(
            long id, String nome, String email, String fone, String novaSenha) {
        Cliente atual = CLIENTES.buscarId(id);
        if (atual == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        validarDadosCliente(nome, email, fone);
        String emailNormalizado = normalizarEmail(email);
        if (atual.admin() && !emailNormalizado.equals("admin")) {
            throw new IllegalArgumentException("O e-mail da conta admin não pode ser alterado.");
        }
        if (!atual.admin() && emailNormalizado.equals("admin")) {
            throw new IllegalArgumentException("O e-mail admin é reservado.");
        }
        if (CLIENTES.emailEmUso(emailNormalizado, id)) {
            throw new IllegalArgumentException("Já existe uma conta com esse e-mail.");
        }

        String salt = atual.salt();
        String senhaHash = atual.senhaHash();
        if (novaSenha != null && !novaSenha.isBlank()) {
            validarSenha(novaSenha);
            salt = gerarSalt();
            senhaHash = hashSenha(novaSenha, salt);
        }
        CLIENTES.atualizar(new Cliente(
                id, nome.trim(), emailNormalizado, fone.trim(), salt,
                senhaHash, atual.admin(), atual.entregador()));
    }

    public static synchronized void clienteExcluir(long id) {
        CLIENTES.excluir(id);
    }

    public static List<Produto> produtoListar() {
        return PRODUTOS.listar();
    }

    public static List<Produto> produtoPesquisar(String consulta, long categoriaId) {
        String termo = consulta == null ? "" : consulta.trim().toLowerCase(Locale.ROOT);
        return PRODUTOS.listar().stream()
                .filter(produto -> categoriaId == 0 || produto.categoriaId() == categoriaId)
                .filter(produto -> termo.isEmpty()
                        || produto.nome().toLowerCase(Locale.ROOT).contains(termo)
                        || produto.descricao().toLowerCase(Locale.ROOT).contains(termo))
                .toList();
    }

    public static synchronized Produto produtoInserir(
            String nome, long categoriaId, String descricao, double preco, int estoque) {
        return produtoInserir(nome, categoriaId, descricao, preco, estoque, null, null);
    }

    public static synchronized Produto produtoInserir(
            String nome, long categoriaId, String descricao, double preco, int estoque,
            byte[] imagemConteudo, String imagemTipo) {
        String nomeValido = textoObrigatorio(nome, "Informe o nome do produto.");
        String descricaoValida = textoObrigatorio(
                descricao, "Informe a descrição do produto.");
        validarCategoria(categoriaId);
        validarEstoque(estoque);
        if (PRODUTOS.descricaoEmUso(descricaoValida, -1)) {
            throw new IllegalArgumentException("Já existe um produto com essa descrição.");
        }
        String imagem = salvarImagem(imagemConteudo, imagemTipo);
        try {
            return PRODUTOS.inserir(
                    nomeValido, categoriaId, descricaoValida,
                    validarPreco(preco), estoque, imagem);
        } catch (IllegalArgumentException | UncheckedIOException ex) {
            apagarImagem(imagem);
            throw ex;
        }
    }

    public static synchronized void produtoAtualizar(
            long id, String nome, long categoriaId, String descricao, double preco, int estoque) {
        produtoAtualizar(id, nome, categoriaId, descricao, preco, estoque, null, null);
    }

    public static synchronized void produtoAtualizar(
            long id, String nome, long categoriaId, String descricao, double preco, int estoque,
            byte[] imagemConteudo, String imagemTipo) {
        Produto atual = PRODUTOS.buscarId(id);
        if (atual == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        String nomeValido = textoObrigatorio(nome, "Informe o nome do produto.");
        String descricaoValida = textoObrigatorio(
                descricao, "Informe a descrição do produto.");
        validarCategoria(categoriaId);
        validarEstoque(estoque);
        if (PRODUTOS.descricaoEmUso(descricaoValida, id)) {
            throw new IllegalArgumentException("Já existe um produto com essa descrição.");
        }
        String novaImagem = imagemConteudo == null
                ? atual.imagem()
                : salvarImagem(imagemConteudo, imagemTipo);
        try {
            PRODUTOS.atualizar(new Produto(
                    id, nomeValido, categoriaId, descricaoValida,
                    validarPreco(preco), estoque, novaImagem));
        } catch (IllegalArgumentException | UncheckedIOException ex) {
            if (imagemConteudo != null) {
                apagarImagem(novaImagem);
            }
            throw ex;
        }
        if (imagemConteudo != null && atual.imagem() != null
                && !imagemUsadaEmVendas(atual.imagem())) {
            apagarImagem(atual.imagem());
        }
    }

    public static synchronized void produtoExcluir(long id) {
        Produto produto = PRODUTOS.buscarId(id);
        PRODUTOS.excluir(id);
        if (produto != null) {
            apagarImagem(produto.imagem());
        }
    }

    public static synchronized void produtoReajustar(double percentual) {
        if (!Double.isFinite(percentual) || percentual <= 0) {
            throw new IllegalArgumentException("Informe um percentual maior que zero.");
        }
        BigDecimal multiplicador = BigDecimal.ONE.add(
                BigDecimal.valueOf(percentual)
                        .divide(BigDecimal.valueOf(100), 8, RoundingMode.HALF_UP));
        PRODUTOS.reajustar(multiplicador);
    }

    public static synchronized Map<Long, Integer> carrinhoAdicionar(
            Map<Long, Integer> carrinho, long produtoId, int quantidade) {
        validarCarrinho(carrinho);
        Produto produto = PRODUTOS.buscarId(produtoId);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado.");
        }
        if (produto.estoque() < 0) {
            throw new IllegalArgumentException(
                    "Não é possível vender um produto com estoque negativo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        Map<Long, Integer> atualizado = new LinkedHashMap<>(carrinho);
        long total = (long) atualizado.getOrDefault(produtoId, 0) + quantidade;
        if (total > produto.estoque()) {
            throw new IllegalArgumentException(
                    "Quantidade indisponível. Estoque atual: " + produto.estoque() + ".");
        }
        atualizado.put(produtoId, (int) total);
        return atualizado;
    }

    public static synchronized Map<Long, Integer> carrinhoAdicionar(
            long clienteId, Map<Long, Integer> carrinho, long produtoId, int quantidade) {
        if (CLIENTES.buscarId(clienteId) == null) {
            throw new IllegalArgumentException("Cliente não encontrado.");
        }
        Map<Long, Integer> atualizado = carrinhoAdicionar(carrinho, produtoId, quantidade);
        CARRINHOS.salvar(clienteId, atualizado);
        return atualizado;
    }

    public static synchronized void carrinhoLimpar(long clienteId) {
        CARRINHOS.excluir(clienteId);
    }

    public static Map<Long, Integer> carrinhoBuscar(long clienteId) {
        Cliente cliente = CLIENTES.buscarId(clienteId);
        if (cliente == null || cliente.admin() || cliente.entregador()) {
            throw new IllegalArgumentException("Carrinho disponível apenas para clientes.");
        }
        return CARRINHOS.buscar(clienteId);
    }

    public static List<ItemCarrinho> carrinhoListar(Map<Long, Integer> carrinho) {
        validarCarrinho(carrinho);
        List<ItemCarrinho> itens = new ArrayList<>();
        for (Map.Entry<Long, Integer> item : carrinho.entrySet()) {
            Produto produto = PRODUTOS.buscarId(item.getKey());
            if (produto != null) {
                itens.add(new ItemCarrinho(produto, item.getValue()));
            }
        }
        return List.copyOf(itens);
    }

    public static BigDecimal carrinhoTotal(Map<Long, Integer> carrinho) {
        return carrinhoListar(carrinho).stream()
                .map(item -> item.produto().preco().multiply(BigDecimal.valueOf(item.quantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static synchronized Venda carrinhoComprar(long clienteId, Map<Long, Integer> carrinho) {
        validarCarrinho(carrinho);
        Cliente cliente = CLIENTES.buscarId(clienteId);
        if (cliente == null || cliente.admin() || cliente.entregador()) {
            throw new IllegalArgumentException("A compra está disponível apenas para clientes.");
        }
        for (Long produtoId : carrinho.keySet()) {
            Produto produto = PRODUTOS.buscarId(produtoId);
            if (produto != null && produto.estoque() < 0) {
                throw new IllegalArgumentException(
                        "Não é possível vender um produto com estoque negativo.");
            }
        }
        return VENDAS.finalizarCompra(clienteId, cliente.nome(), carrinho);
    }

    private static void validarCarrinho(Map<Long, Integer> carrinho) {
        if (carrinho == null) {
            throw new IllegalArgumentException("O carrinho está inválido.");
        }
        for (Map.Entry<Long, Integer> item : carrinho.entrySet()) {
            if (item.getKey() == null || item.getValue() == null || item.getValue() <= 0) {
                throw new IllegalArgumentException("O carrinho contém um item inválido.");
            }
        }
    }

    public static List<Venda> vendaListar() {
        return VENDAS.listar();
    }

    public static List<Venda> vendaListarCliente(long clienteId) {
        return VENDAS.listarCliente(clienteId);
    }

    public static List<Cliente> entregadorListar() {
        return CLIENTES.listar().stream()
                .filter(Cliente::entregador)
                .toList();
    }

    public static synchronized Cliente entregadorInserir(
            String nome, String email, String fone, String senha) {
        return clienteInserir(nome, email, fone, senha, true);
    }

    public static synchronized void entregadorAtualizar(
            long id, String nome, String email, String fone, String novaSenha) {
        Cliente entregador = CLIENTES.buscarId(id);
        if (entregador == null || !entregador.entregador()) {
            throw new IllegalArgumentException("Entregador não encontrado.");
        }
        clienteAtualizar(id, nome, email, fone, novaSenha);
    }

    public static synchronized void entregadorExcluir(long id) {
        Cliente entregador = CLIENTES.buscarId(id);
        if (entregador == null || !entregador.entregador()) {
            throw new IllegalArgumentException("Entregador não encontrado.");
        }
        CLIENTES.excluir(id);
    }

    public static synchronized void vendaAtribuirEntregador(long vendaId, long entregadorId) {
        Venda venda = VENDAS.buscarId(vendaId);
        Cliente entregador = CLIENTES.buscarId(entregadorId);
        if (venda == null) {
            throw new IllegalArgumentException("Venda não encontrada.");
        }
        if (entregador == null || !entregador.entregador()) {
            throw new IllegalArgumentException("Selecione um entregador válido.");
        }
        if (!venda.statusEntrega().equals("Pedido realizado")) {
            throw new IllegalArgumentException(
                    "Só é possível atribuir entregadores a pedidos ainda não enviados.");
        }
        VENDAS.atualizarEntrega(vendaId, entregadorId, venda.statusEntrega());
    }

    public static synchronized void vendaMarcarEnviada(long vendaId) {
        Venda venda = VENDAS.buscarId(vendaId);
        if (venda == null) {
            throw new IllegalArgumentException("Venda não encontrada.");
        }
        if (venda.entregadorId() == 0) {
            throw new IllegalArgumentException("Atribua um entregador antes de enviar o pedido.");
        }
        if (!venda.statusEntrega().equals("Pedido realizado")) {
            throw new IllegalArgumentException("O pedido não está aguardando envio.");
        }
        VENDAS.atualizarEntrega(vendaId, venda.entregadorId(), "Pedido enviado");
    }

    public static List<Venda> vendaEntregasDoEntregador(long entregadorId) {
        Cliente entregador = CLIENTES.buscarId(entregadorId);
        if (entregador == null || !entregador.entregador()) {
            throw new IllegalArgumentException("Entregador não encontrado.");
        }
        return VENDAS.listar().stream()
                .filter(venda -> venda.entregadorId() == entregadorId)
                .toList();
    }

    public static synchronized void vendaConfirmarEntrega(long vendaId, long entregadorId) {
        Venda venda = VENDAS.buscarId(vendaId);
        if (venda == null) {
            throw new IllegalArgumentException("Venda não encontrada.");
        }
        if (venda.entregadorId() != entregadorId) {
            throw new IllegalArgumentException("Este pedido não está atribuído a você.");
        }
        if (!venda.statusEntrega().equals("Pedido enviado")) {
            throw new IllegalArgumentException("Somente pedidos enviados podem ser entregues.");
        }
        VENDAS.atualizarEntrega(vendaId, entregadorId, "Pedido entregue");
    }

    public static String entregadorNome(long entregadorId) {
        Cliente entregador = CLIENTES.buscarId(entregadorId);
        return entregador == null ? "Não atribuído" : entregador.nome();
    }

    private static String salvarImagem(byte[] conteudo, String tipo) {
        if (conteudo == null || conteudo.length == 0) {
            if (tipo != null) {
                throw new IllegalArgumentException("O arquivo de imagem está vazio.");
            }
            return null;
        }
        if (conteudo.length > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 5 MB.");
        }
        String extensao = switch (tipo == null ? "" : tipo.toLowerCase(Locale.ROOT)) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException(
                    "Envie uma imagem no formato JPG, PNG ou WEBP.");
        };
        String nome = UUID.randomUUID() + extensao;
        Path destino = diretorioImagens().resolve(nome);
        try {
            Files.createDirectories(destino.getParent());
            Files.write(destino, conteudo);
            return nome;
        } catch (IOException ex) {
            throw new UncheckedIOException("Não foi possível salvar a imagem do produto.", ex);
        }
    }

    private static void apagarImagem(String nome) {
        if (nome == null || nome.isBlank()) {
            return;
        }
        Path diretorio = diretorioImagens();
        Path imagem = diretorio.resolve(nome).normalize();
        if (!imagem.startsWith(diretorio)) {
            throw new IllegalArgumentException("O caminho da imagem do produto é inválido.");
        }
        try {
            Files.deleteIfExists(imagem);
        } catch (IOException ex) {
            throw new UncheckedIOException("Não foi possível remover a imagem do produto.", ex);
        }
    }

    private static boolean imagemUsadaEmVendas(String nome) {
        return VENDAS.listar().stream()
                .flatMap(venda -> venda.itens().stream())
                .anyMatch(item -> nome.equals(item.imagem()));
    }

    public static Path caminhoImagem(String nome) {
        if (nome == null || nome.isBlank()) {
            return null;
        }
        Path diretorio = diretorioImagens();
        Path imagem = diretorio.resolve(nome).normalize();
        if (!imagem.startsWith(diretorio)) {
            throw new IllegalArgumentException("O caminho da imagem do produto é inválido.");
        }
        return imagem;
    }

    private static Path diretorioImagens() {
        Path arquivoDados = Path.of(
                System.getProperty("comercio.data", "data/comercio.json")).toAbsolutePath();
        return arquivoDados.getParent().resolve("imagens").normalize();
    }

    private static void validarCategoria(long categoriaId) {
        if (CATEGORIAS.buscarId(categoriaId) == null) {
            throw new IllegalArgumentException("Selecione uma categoria válida.");
        }
    }

    private static BigDecimal validarPreco(double preco) {
        if (!Double.isFinite(preco) || preco < 0) {
            throw new IllegalArgumentException("O preço não pode ser negativo.");
        }
        return BigDecimal.valueOf(preco).setScale(2, RoundingMode.HALF_UP);
    }

    private static void validarEstoque(int estoque) {
        if (estoque < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo.");
        }
    }

    private static void validarDadosCliente(String nome, String email, String fone) {
        textoObrigatorio(nome, "Informe o nome do cliente.");
        String normalizado = normalizarEmail(email);
        if (normalizado.isBlank()
                || (!normalizado.equals("admin")
                && (!normalizado.contains("@") || normalizado.startsWith("@")))) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        textoObrigatorio(fone, "Informe o telefone do cliente.");
    }

    private static String normalizarEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String textoObrigatorio(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor.trim();
    }

    private static void validarSenha(String senha) {
        if (senha == null || senha.length() < 4) {
            throw new IllegalArgumentException("A senha deve ter pelo menos 4 caracteres.");
        }
    }

    private static String gerarSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    private static String hashSenha(String senha, String salt) {
        PBEKeySpec especificacao = new PBEKeySpec(
                senha.toCharArray(), Base64.getDecoder().decode(salt),
                PASSWORD_ITERATIONS, PASSWORD_KEY_LENGTH);
        try {
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(especificacao)
                    .getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Não foi possível proteger a senha.", ex);
        } finally {
            especificacao.clearPassword();
        }
    }

    public record ItemCarrinho(Produto produto, int quantidade) {
    }
}
