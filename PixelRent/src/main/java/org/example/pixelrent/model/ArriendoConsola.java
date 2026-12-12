package org.example.pixelrent.model;

public class ArriendoConsola extends Arriendo implements ConDeposito {
    private String modelo;
    private int cantidadControles;

    public ArriendoConsola(String codigo, int dias, String estado, Cliente cliente,
                           String modelo, int cantidadControles) {
        super(codigo, dias, estado, cliente);
        setModelo(modelo);
        setCantidadControles(cantidadControles);
    }

    @Override
    public String getTipo() { return "Consola"; }

    @Override
    public int calcularCostoBase() {
        int tarifa;
        if ("PS5".equals(modelo)) tarifa = 5000;
        else if ("Xbox".equals(modelo)) tarifa = 4500;
        else tarifa = 3500;
        return tarifa * getDias() + (cantidadControles - 1) * 1000;
    }

    @Override
    public int calcularDeposito() { return 20000; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) {
        if (!"PS5".equals(modelo) && !"Xbox".equals(modelo) && !"Switch".equals(modelo)) {
            throw new IllegalArgumentException("Modelo: seleccione PS5, Xbox o Switch.");
        }
        this.modelo = modelo;
    }

    public int getCantidadControles() { return cantidadControles; }
    public void setCantidadControles(int cantidadControles) {
        if (cantidadControles < 1 || cantidadControles > 4) {
            throw new IllegalArgumentException("Controles: la cantidad debe estar entre 1 y 4.");
        }
        this.cantidadControles = cantidadControles;
    }

}
