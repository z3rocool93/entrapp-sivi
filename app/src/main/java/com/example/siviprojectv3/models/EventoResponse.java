package com.example.siviprojectv3.models;

public class EventoResponse {
    private boolean success;
    private int id_evento;
    private String error;

    public boolean isSuccess() {
        return success;
    }

    public int getId_evento() {
        return id_evento;
    }

    public String getError() {
        return error;
    }
}
