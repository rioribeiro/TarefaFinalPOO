package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

import java.util.List;

public final class ManterEntregadorUI {
    private ManterEntregadorUI() {
    }

    public static void main() {
        Jt.header("Gerenciar entregadores").use();
        List<Cliente> entregadores = Service.entregadorListar();
        if (entregadores.isEmpty()) {
            Jt.info("Nenhum entregador cadastrado.").use();
        } else {
            Jt.table(entregadores.stream()
                    .map(entregador -> UIUtil.linha(
                            "Nome", entregador.nome(),
                            "E-mail", entregador.email(),
                            "Telefone", entregador.fone()))
                    .toList()).use();
        }

        String operacao = Jt.selectbox(
                        "Operação", List.of("Cadastrar", "Atualizar", "Excluir"))
                .key("entregador-operacao")
                .use();
        if (operacao.equals("Cadastrar")) {
            cadastrar();
            return;
        }
        if (entregadores.isEmpty()) {
            Jt.info("Nenhum entregador disponível para essa operação.").use();
            return;
        }
        Cliente selecionado = Jt.selectbox("Entregador", entregadores)
                .formatFunction(entregador -> entregador.nome() + " — " + entregador.email())
                .key("entregador-selecionado")
                .use();
        if (operacao.equals("Excluir")) {
            if (Jt.button("Excluir entregador").key("entregador-excluir").use()) {
                UIUtil.executar(
                        () -> Service.entregadorExcluir(selecionado.id()),
                        "Entregador excluído.");
            }
            return;
        }
        atualizar(selecionado);
    }

    private static void cadastrar() {
        var form = Jt.form().key("admin-entregador-form").use();
        String nome = Jt.textInput("Nome").key("admin-entregador-nome").use(form);
        String email = Jt.textInput("E-mail").key("admin-entregador-email").use(form);
        String fone = Jt.textInput("Telefone").key("admin-entregador-fone").use(form);
        String senha = Jt.textInput("Senha")
                .type("password")
                .key("admin-entregador-senha")
                .use(form);
        if (Jt.formSubmitButton("Cadastrar entregador")
                .key("admin-entregador-cadastrar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.entregadorInserir(nome, email, fone, senha),
                    "Entregador cadastrado.");
        }
    }

    private static void atualizar(Cliente entregador) {
        var form = Jt.form().key("entregador-atualizar-form").use();
        String nome = Jt.textInput("Nome")
                .value(entregador.nome())
                .key("admin-entregador-nome-" + entregador.id())
                .use(form);
        String email = Jt.textInput("E-mail")
                .value(entregador.email())
                .key("admin-entregador-email-" + entregador.id())
                .use(form);
        String fone = Jt.textInput("Telefone")
                .value(entregador.fone())
                .key("admin-entregador-fone-" + entregador.id())
                .use(form);
        String senha = Jt.textInput("Nova senha (opcional)")
                .type("password")
                .key("admin-entregador-senha-" + entregador.id())
                .use(form);
        if (Jt.formSubmitButton("Atualizar entregador")
                .key("entregador-atualizar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.entregadorAtualizar(
                            entregador.id(), nome, email, fone, senha),
                    "Entregador atualizado.");
        }
    }
}
