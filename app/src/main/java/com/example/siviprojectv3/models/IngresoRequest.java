package com.example.siviprojectv3.models;

import com.google.gson.annotations.SerializedName;

public class IngresoRequest {
    @SerializedName("rut")
    private String rut;
    @SerializedName("id_evento")
    private int idEvento;
    @SerializedName("fecha")
    private String fecha;
    @SerializedName("procedencia")
    private String procedencia;
    @SerializedName("nombre")
    private String nombre;
    @SerializedName("correo")
    private String correo;
    @SerializedName("telefono")
    private int telefono;
    @SerializedName("edad")
    private int edad;

    // Constructor actualizado para incluir edad
    public IngresoRequest(int idEvento, String fecha, String procedencia,
                          String nombre, String correo, String rut, int telefono, int edad) {
        this.idEvento = idEvento;
        this.fecha = fecha;
        this.procedencia = procedencia;
        this.nombre = nombre;
        this.correo = correo;
        this.rut = rut;
        this.telefono = telefono;
        this.edad = edad;
    }

    // Getters y Setters
    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public int getIdEvento() { return idEvento; }
    public void setIdEvento(int idEvento) { this.idEvento = idEvento; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getProcedencia() { return procedencia; }
    public void setProcedencia(String procedencia) { this.procedencia = procedencia; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public int getTelefono() { return telefono; }
    public void setTelefono(int telefono) { this.telefono = telefono; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }
}
