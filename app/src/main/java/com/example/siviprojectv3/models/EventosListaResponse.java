package com.example.siviprojectv3.models; // Ajusta el paquete

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class EventosListaResponse {
    @SerializedName("success")
    private boolean success;
    @SerializedName("eventos")
    // <<-- Este nombre debe coincidir con la clave del array en la respuesta de tu API
    private List<EventoListItem> eventos;
    @SerializedName("error") // Si la API puede devolver un campo 'error'
    private String error;
    @SerializedName("message")
    private String message;

    public boolean isSuccess() {
        return success;
    }

    public List<EventoListItem> getEventos() {
        return eventos;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }
}