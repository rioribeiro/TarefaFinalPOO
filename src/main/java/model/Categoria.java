package model;

public record Categoria(long id, String nome) {
    public Categoria {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("A descrição da categoria é obrigatória.");
        }
    }

    @Override
    public String toString() {
        return nome;
    }
}
