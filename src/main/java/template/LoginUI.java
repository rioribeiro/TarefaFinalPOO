package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

public final class LoginUI {
    private LoginUI() {
    }

    public static void main() {
        Jt.header("Entrar no sistema").use();
        var form = Jt.form().key("login-form").use();
        String email = Jt.textInput("E-mail").key("login-email").use(form);
        String senha = Jt.textInput("Senha")
                .type("password")
                .key("login-senha")
                .use(form);

        if (Jt.formSubmitButton("Entrar").key("login-submit").use(form)) {
            Cliente cliente = Service.clienteAutenticar(email, senha);
            if (cliente == null) {
                Jt.error("E-mail ou senha inválidos.").use();
            } else {
                Jt.sessionState().put("usuario-id", cliente.id());
                Jt.rerun();
            }
        }
        Jt.info("Acesso administrativo de demonstração: e-mail admin, senha 1234.").use();
    }
}
