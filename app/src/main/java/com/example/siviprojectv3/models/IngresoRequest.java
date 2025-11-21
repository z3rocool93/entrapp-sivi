package com.example.siviprojectv3.models;

import com.google.gson.annotations.SerializedName;

public class IngresoRequest {
    @SerializedName("rut")
    private String rut;
    @SerializedName("id_evento")
    private int idEvento; // Renombrado para consistencia con Java (camelCase)
    @SerializedName("fecha")
    private String fecha;
    @SerializedName("procedencia")
    private String procedencia;

    // Nuevos campos que se enviarán a la API (pueden ser null)
    @SerializedName("nombre")
    private String nombre;
    @SerializedName("correo")
    private String correo;
    @SerializedName("telefono")
    private int telefono;

    // Constructor

    public IngresoRequest(int idEvento, String fecha, String procedencia,
                          String nombre, String correo, int telefono) {

        this.idEvento = idEvento;
        this.fecha = fecha;
        this.procedencia = procedencia;
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
    }

    // --- Getters (los setters no son estrictamente necesarios para un objeto de solicitud) ---


    // --- Setters (opcionales, pero buena práctica si necesitas modificar el objeto antes de enviarlo) ---

    public int getIdEvento() { // Getter actualizado
        return idEvento;
    }

    public void setIdEvento(int idEvento) { // Setter actualizado
        this.idEvento = idEvento;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getProcedencia() {
        return procedencia;
    }

    public void setProcedencia(String procedencia) {
        this.procedencia = procedencia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        this.telefono = telefono;
    }


}