package com.example.siviprojectv3.models; // Ajusta el paquete

import com.google.gson.annotations.SerializedName;

public class EventoListItem {
    @SerializedName("id_evento")
    private int idEvento; // Ajusta el nombre de la variable si prefieres camelCase
    @SerializedName("nombre") // <<-- Ajusta este nombre según el campo que devuelve tu API
    private String nombreEvento;

    public int getIdEvento() {
        return idEvento;
    }

    public String getNombreEvento() {
        return nombreEvento;
    }

    // Opcional: Override toString() para que el ArrayAdapter muestre el nombre correcto en el Spinner
    @Override
    public String toString() {
        return nombreEvento;
    }
}
