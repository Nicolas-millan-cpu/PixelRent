package org.example.pixelrent.model;

public class Cliente {
    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public Cliente(int id, String rut, String nombreCompleto, String telefono) {
        this(rut, nombreCompleto, telefono);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) {
        if (rut == null || !rut.trim().matches("[0-9]{7,8}-[0-9kK]")) {
            throw new IllegalArgumentException("RUT: ingrese el formato sin puntos y con guion (ejemplo 12345678-9).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("Nombre completo: este campo es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("[0-9]{9}")) {
            throw new IllegalArgumentException("Teléfono: debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }
}
