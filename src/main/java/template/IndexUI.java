package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

import java.util.List;

public final class IndexUI {
    private IndexUI() {
    }

    public static void main() {
        Jt.title("Comércio IFRN").use();
        Jt.markdown("Sistema de comércio eletrônico — Tarefa Final POO").use();
        Object flash = Jt.sessionState().remove("mensagem");
        if (flash instanceof String mensagem) {
            Jt.success(mensagem).use();
        }

        Long usuarioId = Jt.sessionState().containsKey("usuario-id")
                ? Jt.sessionState().getLong("usuario-id")
                : null;
        Cliente usuario = usuarioId == null ? null : Service.clienteBuscarId(usuarioId);
        if (usuarioId != null && usuario == null) {
            Jt.sessionState().remove("usuario-id");
        }

        if (usuario == null) {
            menuVisitante();
        } else if (usuario.admin()) {
            menuAdmin();
        } else if (usuario.entregador()) {
            menuEntregador(usuario);
        } else {
            menuCliente(usuario);
        }
    }

    private static void menuVisitante() {
        String pagina = Jt.selectbox(
                        "Menu", List.of("Entrar no sistema", "Abrir conta"))
                .key("menu-visitante")
                .use(Jt.SIDEBAR);
        if (pagina.equals("Entrar no sistema")) {
            LoginUI.main();
        } else {
            AbrirContaUI.main();
        }
    }

    private static void menuCliente(Cliente usuario) {
        if (!Jt.sessionState().containsKey("carrinho")) {
            Jt.sessionState().put("carrinho", Service.carrinhoBuscar(usuario.id()));
        }
        Jt.text("Bem-vindo(a), " + usuario.nome()).use(Jt.SIDEBAR);
        String pagina = Jt.selectbox(
                        "Menu",
                        List.of("Produtos", "Meu carrinho", "Minhas compras", "Meu perfil"))
                .key("menu-cliente")
                .use(Jt.SIDEBAR);
        if (sair("logout-cliente", usuario.id())) {
            return;
        }
        switch (pagina) {
            case "Produtos" -> ListarProdutoUI.main(usuario);
            case "Meu carrinho" -> CarrinhoUI.main(usuario);
            case "Minhas compras" -> MinhasComprasUI.main(usuario);
            case "Meu perfil" -> PerfilClienteUI.main(usuario);
            default -> throw new IllegalStateException("Página de cliente desconhecida: " + pagina);
        }
    }

    private static void menuAdmin() {
        Jt.text("Bem-vindo(a), Admin").use(Jt.SIDEBAR);
        String pagina = Jt.selectbox(
                        "Menu",
                        List.of(
                                "Cadastro de categorias",
                                "Cadastro de produtos",
                                "Cadastro de clientes",
                                "Gerenciar entregadores",
                                "Reajustar preços",
                                "Vendas"))
                .key("menu-admin")
                .use(Jt.SIDEBAR);
        if (sair("logout-admin", null)) {
            return;
        }
        switch (pagina) {
            case "Cadastro de categorias" -> ManterCategoriaUI.main();
            case "Cadastro de produtos" -> ManterProdutoUI.main();
            case "Cadastro de clientes" -> ManterClienteUI.main();
            case "Gerenciar entregadores" -> ManterEntregadorUI.main();
            case "Reajustar preços" -> ReajustarProdutoUI.main();
            case "Vendas" -> VendasUI.main();
            default -> throw new IllegalStateException("Página administrativa desconhecida: " + pagina);
        }
    }

    private static void menuEntregador(Cliente usuario) {
        Jt.text("Bem-vindo(a), " + usuario.nome()).use(Jt.SIDEBAR);
        String pagina = Jt.selectbox(
                        "Menu", List.of("Minhas entregas", "Meu perfil"))
                .key("menu-entregador")
                .use(Jt.SIDEBAR);
        if (sair("logout-entregador", usuario.id())) {
            return;
        }
        switch (pagina) {
            case "Minhas entregas" -> EntregasUI.main(usuario);
            case "Meu perfil" -> PerfilClienteUI.main(usuario);
            default -> throw new IllegalStateException("Página de entregador desconhecida: " + pagina);
        }
    }

    private static boolean sair(String chave, Long usuarioId) {
        if (!Jt.button("Sair").key(chave).use(Jt.SIDEBAR)) {
            return false;
        }
        if (usuarioId != null) {
            Service.carrinhoLimpar(usuarioId);
        }
        Jt.sessionState().remove("usuario-id");
        Jt.sessionState().remove("carrinho");
        Jt.rerun();
        return true;
    }
}
