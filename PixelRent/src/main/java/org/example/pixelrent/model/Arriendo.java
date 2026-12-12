package org.example.pixelrent.model;

public abstract class Arriendo {
    private int id;
    private String codigo;
    private int dias;
    private String estado;
    private Cliente cliente;
    private int costoBase;
    private int descuento;
    private int costoFinal;

    protected Arriendo(String codigo, int dias, String estado, Cliente cliente) {
        setCodigo(codigo);
        setDias(dias);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract String getTipo();
    public abstract int calcularCostoBase();

    // Sobrecarga: cálculo sin descuento y cálculo considerando la cantidad de arriendos del cliente.
    public int calcularCosto() {
        return calcularCostoBase();
    }

    public int calcularCosto(int cantidadArriendosCliente) {
        int base = calcularCostoBase();
        if (cantidadArriendosCliente >= 3) {
            return base - (base * 10 / 100);
        }
        return base;
    }

    public int calcularDescuento(int cantidadArriendosCliente) {
        return calcularCostoBase() - calcularCosto(cantidadArriendosCliente);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("AR-[0-9]{4}")) {
            throw new IllegalArgumentException("Código: debe tener el formato AR-0000.");
        }
        this.codigo = codigo.trim();
    }

    public int getDias() { return dias; }
    public void setDias(int dias) {
        if (dias < 1 || dias > 14) {
            throw new IllegalArgumentException("Días: debe ingresar un número entero entre 1 y 14.");
        }
        this.dias = dias;
    }

    public String getEstado() { return estado; }
    public void setEstado(String estado) {
        if (!"Reservado".equals(estado) && !"Entregado".equals(estado) && !"Devuelto".equals(estado)) {
            throw new IllegalArgumentException("Estado: seleccione Reservado, Entregado o Devuelto.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) {
        if (cliente == null || cliente.getId() <= 0) {
            throw new IllegalArgumentException("Cliente: debe seleccionar un cliente registrado.");
        }
        this.cliente = cliente;
    }

    public int getCostoBase() { return costoBase; }
    public void setCostoBase(int costoBase) { this.costoBase = costoBase; }
    public int getDescuento() { return descuento; }
    public void setDescuento(int descuento) { this.descuento = descuento; }
    public int getCostoFinal() { return costoFinal; }
    public void setCostoFinal(int costoFinal) { this.costoFinal = costoFinal; }

    public String getClienteNombre() { return cliente == null ? "" : cliente.getNombreCompleto(); }
}
