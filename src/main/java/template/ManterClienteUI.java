package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

import java.util.List;

public final class ManterClienteUI {
    private ManterClienteUI() {
    }

    public static void main() {
        Jt.header("Cadastro de clientes").use();
        List<Cliente> todosClientes = Service.clienteListar().stream()
                .filter(cliente -> !cliente.entregador())
                .toList();
        if (todosClientes.isEmpty()) {
            Jt.info("Nenhum cliente cadastrado.").use();
        } else {
            Jt.table(todosClientes.stream()
                    .map(cliente -> UIUtil.linha(
                            "ID", cliente.id(),
                            "Nome", cliente.nome(),
                            "E-mail", cliente.email(),
                            "Telefone", cliente.fone(),
                            "Perfil", cliente.admin() ? "Admin" : "Cliente"))
                    .toList()).use();
        }

        String operacao = Jt.selectbox(
                        "Operação", List.of("Cadastrar", "Atualizar", "Excluir"))
                .key("cliente-operacao")
                .use();
        if (operacao.equals("Cadastrar")) {
            cadastrar();
            return;
        }

        List<Cliente> clientes = todosClientes.stream()
                .filter(cliente -> !cliente.admin() && !cliente.entregador())
                .toList();
        if (clientes.isEmpty()) {
            Jt.info("Nenhum cliente disponível para essa operação.").use();
            return;
        }
        Cliente selecionado = Jt.selectbox("Cliente", clientes)
                .formatFunction(cliente -> cliente.nome() + " — " + cliente.email())
                .key("cliente-selecionado")
                .use();
        if (operacao.equals("Excluir")) {
            if (Jt.button("Excluir cliente").key("cliente-excluir").use()) {
                UIUtil.executar(
                        () -> Service.clienteExcluir(selecionado.id()),
                        "Cliente excluído.");
            }
            return;
        }
        atualizar(selecionado);
    }

    private static void cadastrar() {
        var form = Jt.form().key("admin-cliente-form").use();
        String nome = Jt.textInput("Nome").key("admin-cliente-nome").use(form);
        String email = Jt.textInput("E-mail").key("admin-cliente-email").use(form);
        String fone = Jt.textInput("Telefone").key("admin-cliente-fone").use(form);
        String senha = Jt.textInput("Senha")
                .type("password")
                .key("admin-cliente-senha")
                .use(form);
        if (Jt.formSubmitButton("Cadastrar cliente")
                .key("admin-cliente-cadastrar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.clienteInserir(nome, email, fone, senha),
                    "Cliente cadastrado.");
        }
    }

    private static void atualizar(Cliente cliente) {
        var form = Jt.form().key("cliente-atualizar-form").use();
        String nome = Jt.textInput("Nome")
                .value(cliente.nome())
                .key("admin-cliente-nome-" + cliente.id())
                .use(form);
        String email = Jt.textInput("E-mail")
                .value(cliente.email())
                .key("admin-cliente-email-" + cliente.id())
                .use(form);
        String fone = Jt.textInput("Telefone")
                .value(cliente.fone())
                .key("admin-cliente-fone-" + cliente.id())
                .use(form);
        String senha = Jt.textInput("Nova senha (opcional)")
                .type("password")
                .key("admin-cliente-senha-" + cliente.id())
                .use(form);
        if (Jt.formSubmitButton("Atualizar cliente")
                .key("cliente-atualizar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.clienteAtualizar(
                            cliente.id(), nome, email, fone, senha),
                    "Cliente atualizado.");
        }
    }
}
