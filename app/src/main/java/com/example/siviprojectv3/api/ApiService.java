package com.example.siviprojectv3.api;

import com.example.siviprojectv3.models.EventosListaResponse;
import com.example.siviprojectv3.models.IngresoRequest;
import com.example.siviprojectv3.models.IngresoResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {

    @GET("api-v2/obtener-eventos-activos-lista")
    Call<EventosListaResponse> obtenerEventosActivosLista();

    @POST("api-v2/registrar")
    Call<IngresoResponse> registrarIngreso(@Body IngresoRequest request);


}