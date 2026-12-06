package template;

import io.javelit.core.Jt;
import io.javelit.core.JtContainer;
import io.javelit.core.JtUploadedFile;
import model.Categoria;
import model.Produto;
import service.Service;

import java.util.List;

public final class ManterProdutoUI {
    private ManterProdutoUI() {
    }

    public static void main() {
        Jt.header("Cadastro de produtos").use();
        List<Produto> produtos = Service.produtoListar();
        if (produtos.isEmpty()) {
            Jt.info("Nenhum produto cadastrado.").use();
        } else {
            for (Produto produto : produtos) {
                UIUtil.exibirImagem(produto.imagem(), produto.nome());
            }
            Jt.table(UIUtil.linhasProdutos(produtos)).use();
        }

        String operacao = Jt.selectbox(
                        "Operação", List.of("Cadastrar", "Atualizar", "Excluir"))
                .key("produto-operacao")
                .use();
        List<Categoria> categorias = Service.categoriaListar();
        if (categorias.isEmpty()) {
            Jt.info("Cadastre uma categoria antes de cadastrar produtos.").use();
            return;
        }

        if (operacao.equals("Cadastrar")) {
            cadastrar(categorias);
            return;
        }
        if (produtos.isEmpty()) {
            Jt.info("Nenhum produto disponível para essa operação.").use();
            return;
        }
        Produto selecionado = Jt.selectbox("Produto", produtos)
                .formatFunction(Produto::nome)
                .key("produto-selecionado")
                .use();
        if (operacao.equals("Excluir")) {
            if (Jt.button("Excluir produto").key("produto-excluir").use()) {
                UIUtil.executar(
                        () -> Service.produtoExcluir(selecionado.id()),
                        "Produto excluído.");
            }
            return;
        }
        atualizar(selecionado, categorias);
    }

    private static void cadastrar(List<Categoria> categorias) {
        var form = Jt.form().key("produto-form").use();
        String nome = Jt.textInput("Nome do produto")
                .key("produto-nome-novo")
                .use(form);
        Categoria categoria = categoriaSelect(
                categorias, "produto-categoria-nova", categorias.get(0).id(), form);
        String descricao = Jt.textInput("Descrição")
                .key("produto-descricao-nova")
                .use(form);
        double preco = Jt.numberInput("Preço (R$)", Double.class)
                .minValue(0.0)
                .value(1.0)
                .key("produto-preco-novo")
                .use(form);
        int estoque = Jt.numberInput("Estoque", Integer.class)
                .minValue(0)
                .value(0)
                .key("produto-estoque-novo")
                .use(form);
        JtUploadedFile imagem = imagemUploader("produto-imagem-nova", form);
        if (Jt.formSubmitButton("Cadastrar produto")
                .key("produto-cadastrar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.produtoInserir(
                            nome, categoria.id(), descricao, preco, estoque,
                            imagem == null ? null : imagem.content(),
                            imagem == null ? null : imagem.contentType()),
                    "Produto cadastrado.");
        }
    }

    private static void atualizar(Produto produto, List<Categoria> categorias) {
        var form = Jt.form().key("produto-atualizar-form-" + produto.id()).use();
        String nome = Jt.textInput("Nome")
                .value(produto.nome())
                .key("produto-nome-" + produto.id())
                .use(form);
        Categoria categoria = categoriaSelect(
                categorias, "produto-categoria-" + produto.id(), produto.categoriaId(), form);
        String descricao = Jt.textInput("Descrição")
                .value(produto.descricao())
                .key("produto-descricao-" + produto.id())
                .use(form);
        double preco = Jt.numberInput("Preço (R$)", Double.class)
                .minValue(0.0)
                .value(produto.preco().doubleValue())
                .key("produto-preco-" + produto.id())
                .use(form);
        int estoque = Jt.numberInput("Estoque", Integer.class)
                .minValue(0)
                .value(produto.estoque())
                .key("produto-estoque-" + produto.id())
                .use(form);
        UIUtil.exibirImagem(produto.imagem(), produto.nome());
        JtUploadedFile imagem = imagemUploader(
                "produto-imagem-" + produto.id(), form);
        if (Jt.formSubmitButton("Atualizar produto")
                .key("produto-atualizar")
                .use(form)) {
            UIUtil.executar(
                    () -> Service.produtoAtualizar(
                            produto.id(), nome, categoria.id(), descricao, preco, estoque,
                            imagem == null ? null : imagem.content(),
                            imagem == null ? null : imagem.contentType()),
                    "Produto atualizado.");
        }
    }

    private static JtUploadedFile imagemUploader(String chave, JtContainer form) {
        List<JtUploadedFile> imagens = Jt.fileUploader("Imagem do produto")
                .type(List.of("image/jpeg", "image/png", "image/webp"))
                .help("Formatos JPG, PNG ou WEBP; tamanho máximo de 5 MB.")
                .key(chave)
                .use(form);
        return imagens.isEmpty() ? null : imagens.get(0);
    }

    private static Categoria categoriaSelect(
            List<Categoria> categorias, String chave, long selecionadaId, JtContainer form) {
        int indice = 0;
        for (int i = 0; i < categorias.size(); i++) {
            if (categorias.get(i).id() == selecionadaId) {
                indice = i;
                break;
            }
        }
        return Jt.selectbox("Categoria", categorias)
                .formatFunction(Categoria::nome)
                .index(indice)
                .key(chave)
                .use(form);
    }
}
