package template;

import io.javelit.core.Jt;
import model.Categoria;
import service.Service;

import java.util.List;

public final class ManterCategoriaUI {
    private ManterCategoriaUI() {
    }

    public static void main() {
        Jt.header("Cadastro de categorias").use();
        List<Categoria> categorias = Service.categoriaListar();
        if (categorias.isEmpty()) {
            Jt.info("Nenhuma categoria cadastrada.").use();
        } else {
            Jt.table(categorias.stream()
                    .map(categoria -> UIUtil.linha(
                            "ID", categoria.id(), "Categoria", categoria.nome()))
                    .toList()).use();
        }

        String operacao = Jt.selectbox(
                        "Operação", List.of("Cadastrar", "Atualizar", "Excluir"))
                .key("categoria-operacao")
                .use();
        if (operacao.equals("Cadastrar")) {
            var form = Jt.form().key("categoria-form").use();
            String nome = Jt.textInput("Nome da categoria")
                    .key("categoria-nome-novo")
                    .use(form);
            if (Jt.formSubmitButton("Cadastrar categoria")
                    .key("categoria-cadastrar")
                    .use(form)) {
                UIUtil.executar(
                        () -> Service.categoriaInserir(nome),
                        "Categoria cadastrada.");
            }
            return;
        }
        if (categorias.isEmpty()) {
            Jt.info("Cadastre uma categoria antes de continuar.").use();
            return;
        }
        Categoria selecionada = Jt.selectbox("Categoria", categorias)
                .formatFunction(Categoria::nome)
                .key("categoria-selecionada")
                .use();
        if (operacao.equals("Atualizar")) {
            String nome = Jt.textInput("Novo nome")
                    .value(selecionada.nome())
                    .key("categoria-nome-" + selecionada.id())
                    .use();
            if (Jt.button("Atualizar categoria").key("categoria-atualizar").use()) {
                UIUtil.executar(
                        () -> Service.categoriaAtualizar(selecionada.id(), nome),
                        "Categoria atualizada.");
            }
        } else if (Jt.button("Excluir categoria").key("categoria-excluir").use()) {
            UIUtil.executar(
                    () -> Service.categoriaExcluir(selecionada.id()),
                    "Categoria excluída.");
        }
    }
}
