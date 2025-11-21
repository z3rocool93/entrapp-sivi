package com.example.siviprojectv3;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.siviprojectv3.api.ApiClient;
import com.example.siviprojectv3.api.ApiService;
import com.example.siviprojectv3.models.EventoListItem;
import com.example.siviprojectv3.models.EventosListaResponse;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    // Constante para la key del Intent
    public static final String EXTRA_EVENTO_ID = "com.example.siviproject.EVENTO_ID";
    private static final String TAG = "MainActivity";
    private Button ingresoExpress;
    private Spinner spinnerEventos; // Referencia al Spinner
    private ProgressBar pb; // Indicador de carga para la lista de eventos
    private TextView eventos; // Label para el Spinner
    private List<EventoListItem> eventosLista = new ArrayList<>(); // Lista de eventos para el Spinner
    private Integer selectedEventoId = null; // ID del evento seleccionado en el Spinner

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main); // Asegúrate de que tu XML de MainActivity tenga el Spinner y el botón

        // Obtener referencias de UI
        ingresoExpress = findViewById(R.id.btnIngresoExpress); // Asegúrate de que este ID exista en tu XML
        spinnerEventos = findViewById(R.id.spinnerEventos); // Asegúrate de que este ID exista en tu XML
        pb = findViewById(R.id.pbMain); // Asegúrate de que este ID exista en tu XML
        eventos = findViewById(R.id.txtEvento); // Asegúrate de que este ID exista en tu XML

        // Ocultar el Spinner y el label al inicio hasta que se cargue la lista
        spinnerEventos.setVisibility(View.GONE);
        eventos.setVisibility(View.GONE);
        pb.setVisibility(View.GONE);


        // ** Adaptación **: Cargar la lista de eventos al iniciar la Activity
        cargarEventosParaSpinner();


        // ** Adaptación **: Configurar el listener para cuando se selecciona un ítem del Spinner
        spinnerEventos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Obtiene el EventoListItem seleccionado de la lista
                EventoListItem selectedItem = (EventoListItem) parent.getItemAtPosition(position);

                // ** Adaptación **: Guarda el ID del evento seleccionado
                selectedEventoId = selectedItem.getIdEvento();

                // ** Adaptación **: Re-evaluar si el botón para lanzar IngresoExpress debe estar habilitado
                reEvaluateLaunchButtonState();

                // Puedes mostrar un Snackbar con la selección si lo deseas
                // Snackbar.make(findViewById(android.R.id.content), "Evento seleccionado: " + selectedItem.getNombreEvento(), Snackbar.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // ** Adaptación **: Si no se selecciona nada (ej. Spinner se vacía), el ID debe ser null
                selectedEventoId = null;
                reEvaluateLaunchButtonState(); // Re-evaluar estado
            }
        });

        // Configurar OnClickListener para el botón que lanza IngresoExpress
        ingresoExpress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // ** Adaptación **: Verificar si hay un evento seleccionado antes de lanzar la Activity
                if (selectedEventoId != null) {
                    Intent intent = new Intent(MainActivity.this, Ingreso.class);
                    // ** Adaptación **: Pasar el ID del evento seleccionado a IngresoExpress
                    intent.putExtra(EXTRA_EVENTO_ID, selectedEventoId);
                    startActivity(intent);
                } else {
                    // ** Adaptación **: Informar al usuario que seleccione un evento
                    Snackbar.make(findViewById(android.R.id.content), "Por favor, selecciona un evento.", Snackbar.LENGTH_SHORT).show();
                }
            }
        });

        // ** Adaptación **: Inicialmente deshabilitar el botón IngresoExpress hasta que se seleccione un evento
        ingresoExpress.setEnabled(false);
    }

    // ** Adaptación **: Método para cargar la lista de eventos activos para el Spinner
    private void cargarEventosParaSpinner() {
        pb.setVisibility(View.VISIBLE); // Mostrar indicador de carga
        spinnerEventos.setVisibility(View.GONE); // Ocultar Spinner mientras carga
        eventos.setVisibility(View.GONE); // Ocultar Label mientras carga
        ingresoExpress.setEnabled(false); // Deshabilitar botón mientras carga

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<EventosListaResponse> callGetEventos = apiService.obtenerEventosActivosLista();

        callGetEventos.enqueue(new Callback<EventosListaResponse>() {
            @Override
            public void onResponse(Call<EventosListaResponse> call, Response<EventosListaResponse> response) {
                pb.setVisibility(View.GONE); // Ocultar indicador

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    eventosLista = response.body().getEventos(); // Guarda la lista

                    if (eventosLista != null && !eventosLista.isEmpty()) {
                        // Poblar el Spinner
                        // Asegúrate que EventoListItem tiene un buen toString()
                        ArrayAdapter<EventoListItem> adapter = new ArrayAdapter<>(
                                MainActivity.this,
                                R.layout.custom_spinner_item,
                                eventosLista
                        );
                        adapter.setDropDownViewResource(R.layout.custom_spinner_item);
                        spinnerEventos.setAdapter(adapter);

                        // Mostrar y habilitar el Spinner
                        spinnerEventos.setVisibility(View.VISIBLE);
                        spinnerEventos.setEnabled(true);
                        eventos.setVisibility(View.VISIBLE); // Mostrar Label

                        // Seleccionar automáticamente el primer evento (esto dispara el OnItemSelectedListener)
                        spinnerEventos.setSelection(0);

                    } else {
                        // La API indicó éxito pero la lista está vacía
                        eventosLista = new ArrayList<>();
                        String msg = response.body().getMessage() != null ? response.body().getMessage() : "No se encontraron eventos activos.";
                        Snackbar.make(findViewById(android.R.id.content), msg + " No se pueden seleccionar eventos.", Snackbar.LENGTH_LONG).show();
                        // Spinner y botón IngresoExpress permanecen deshabilitados
                        spinnerEventos.setVisibility(View.VISIBLE); // Mostrar Spinner pero vacío/deshabilitado
                        spinnerEventos.setEnabled(false);
                        eventos.setVisibility(View.VISIBLE); // Mostrar Label
                    }

                } else {
                    // Error al obtener la lista de eventos (HTTP o lógico de API)
                    eventosLista = new ArrayList<>();
                    spinnerEventos.setAdapter(null);
                    spinnerEventos.setVisibility(View.VISIBLE); // Mostrar Spinner pero vacío/deshabilitado
                    spinnerEventos.setEnabled(false);
                    eventos.setVisibility(View.VISIBLE); // Mostrar Label

                    String errorMessage = "Error al obtener lista de eventos.";
                    if (response.body() != null && response.body().getError() != null) {
                        errorMessage += " " + response.body().getError();
                    } else {
                        errorMessage += " Código: " + response.code();
                    }
                    Snackbar.make(findViewById(android.R.id.content), errorMessage + " No se pueden seleccionar eventos.", Snackbar.LENGTH_LONG).show();
                }
                // Asegurarse de re-evaluar el estado del botón IngresoExpress
                reEvaluateLaunchButtonState();
            }

            @Override
            public void onFailure(Call<EventosListaResponse> call, Throwable t) {
                pb.setVisibility(View.GONE); // Ocultar indicador

                // Error de red al obtener la lista de eventos
                eventosLista = new ArrayList<>();
                spinnerEventos.setAdapter(null);
                spinnerEventos.setVisibility(View.VISIBLE); // Mostrar Spinner pero vacío/deshabilitado
                spinnerEventos.setEnabled(false);
                eventos.setVisibility(View.VISIBLE); // Mostrar Label

                Snackbar.make(findViewById(android.R.id.content), "Error de red al obtener eventos: " + t.getMessage() + ". No se pueden seleccionar eventos.", Snackbar.LENGTH_LONG).show();
                reEvaluateLaunchButtonState(); // Re-evaluar estado
            }
        });
    }

    // ** Adaptación **: Método para re-evaluar si el botón de lanzar IngresoExpress debe estar habilitado
    private void reEvaluateLaunchButtonState() {
        // El botón se habilita si y solo si hay un ID de evento válido seleccionado en el Spinner
        ingresoExpress.setEnabled(selectedEventoId != null);
    }
}
