package template;

import io.javelit.core.Jt;
import io.javelit.core.JtContainer;
import model.Categoria;
import model.CategoriaDAO;
import model.Produto;
import service.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class UIUtil {
    private static final CategoriaDAO CATEGORIAS = new CategoriaDAO();

    private UIUtil() {
    }

    public static void executar(Runnable operacao, String sucesso) {
        try {
            operacao.run();
            Jt.success(sucesso).use();
        } catch (IllegalArgumentException ex) {
            Jt.error(ex.getMessage()).use();
        }
    }

    public static Map<String, Object> linha(Object... colunas) {
        Map<String, Object> valores = new LinkedHashMap<>();
        for (int indice = 0; indice < colunas.length; indice += 2) {
            valores.put((String) colunas[indice], colunas[indice + 1]);
        }
        return valores;
    }

    public static List<Map<String, Object>> linhasProdutos(List<Produto> produtos) {
        return produtos.stream().map(produto -> linha(
                "ID", produto.id(),
                "Produto", produto.nome(),
                "Categoria", nomeCategoria(produto.categoriaId()),
                "Descrição", produto.descricao(),
                "Preço", moeda(produto.preco()),
                "Estoque", produto.estoque())).toList();
    }

    public static void exibirImagem(String nomeImagem, String legenda) {
        exibirImagem(nomeImagem, legenda, null);
    }

    public static void exibirImagem(
            String nomeImagem, String legenda, JtContainer container) {
        String imagemNome = nomeImagem == null || nomeImagem.isBlank()
                ? "produto-padrao.svg"
                : nomeImagem;
        Path imagem = Service.caminhoImagem(imagemNome);
        if (Files.isRegularFile(imagem)) {
            var componente = Jt.image(imagem).caption(legenda).width("stretch");
            if (container == null) {
                componente.use();
            } else {
                componente.use(container);
            }
        } else {
            String mensagem = "Imagem indisponível para " + legenda + ".";
            if (container == null) {
                Jt.info(mensagem).use();
            } else {
                Jt.info(mensagem).use(container);
            }
        }
    }

    public static String nomeCategoria(long categoriaId) {
        return CATEGORIAS.listar().stream()
                .filter(categoria -> categoria.id() == categoriaId)
                .map(Categoria::nome)
                .findFirst()
                .orElse("Categoria removida");
    }

    public static String moeda(BigDecimal valor) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", valor);
    }
}
