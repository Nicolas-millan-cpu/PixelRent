package org.example.pixelrent.model;

public class ArriendoJuego extends Arriendo {
    private String titulo;
    private String categoria;

    public ArriendoJuego(String codigo, int dias, String estado, Cliente cliente,
                         String titulo, String categoria) {
        super(codigo, dias, estado, cliente);
        setTitulo(titulo);
        setCategoria(categoria);
    }

    @Override
    public String getTipo() { return "Juego"; }

    @Override
    public int calcularCostoBase() {
        int tarifa = "Estreno".equals(categoria) ? 2000 : 1000;
        return tarifa * getDias();
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("Título: este campo es obligatorio.");
        }
        if (titulo.trim().length() > 50) {
            throw new IllegalArgumentException("Título: máximo 50 caracteres.");
        }
        this.titulo = titulo.trim();
    }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) {
        if (!"Estreno".equals(categoria) && !"Clásico".equals(categoria)) {
            throw new IllegalArgumentException("Categoría: seleccione Estreno o Clásico.");
        }
        this.categoria = categoria;
    }

}
