package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

public final class PerfilClienteUI {
    private PerfilClienteUI() {
    }

    public static void main(Cliente cliente) {
        Jt.header("Meu perfil").use();
        var form = Jt.form().key("perfil-form").use();
        String nome = Jt.textInput("Nome")
                .value(cliente.nome())
                .key("perfil-nome")
                .use(form);
        String email = Jt.textInput("E-mail")
                .value(cliente.email())
                .key("perfil-email")
                .use(form);
        String fone = Jt.textInput("Telefone")
                .value(cliente.fone())
                .key("perfil-fone")
                .use(form);
        String senha = Jt.textInput("Nova senha (deixe em branco para manter)")
                .type("password")
                .key("perfil-senha")
                .use(form);
        if (Jt.formSubmitButton("Atualizar perfil")
                .key("perfil-atualizar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.clienteAtualizar(
                            cliente.id(), nome, email, fone, senha),
                    "Perfil atualizado.");
        }
    }
}
