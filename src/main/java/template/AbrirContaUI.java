package template;

import io.javelit.core.Jt;
import model.Cliente;
import service.Service;

public final class AbrirContaUI {
    private AbrirContaUI() {
    }

    public static void main() {
        Jt.header("Abrir uma conta").use();
        var form = Jt.form().key("conta-form").use();
        String tipo = Jt.selectbox("Tipo de conta", java.util.List.of("Cliente", "Entregador"))
                .key("conta-tipo")
                .use(form);
        String nome = Jt.textInput("Nome").key("conta-nome").use(form);
        String email = Jt.textInput("E-mail").key("conta-email").use(form);
        String fone = Jt.textInput("Telefone").key("conta-fone").use(form);
        String senha = Jt.textInput("Senha")
                .type("password")
                .key("conta-senha")
                .use(form);

        if (Jt.formSubmitButton("Criar conta").key("conta-criar").use(form)) {
            try {
                Cliente cliente = Service.clienteInserir(
                        nome, email, fone, senha, tipo.equals("Entregador"));
                Jt.sessionState().put("usuario-id", cliente.id());
                Jt.sessionState().put("mensagem", "Conta criada. Você já está conectado(a).");
                Jt.rerun();
            } catch (IllegalArgumentException ex) {
                Jt.error(ex.getMessage()).use();
            }
        }
    }
}
