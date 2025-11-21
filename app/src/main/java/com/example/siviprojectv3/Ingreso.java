package com.example.siviprojectv3;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.siviprojectv3.api.ApiClient;
import com.example.siviprojectv3.api.ApiService;
import com.example.siviprojectv3.models.IngresoRequest;
import com.example.siviprojectv3.models.IngresoResponse;
import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class Ingreso extends AppCompatActivity {

    // Constantes/Variables de Clase
    public static final String EXTRA_EVENTO_ID = "com.example.siviproject.EVENTO_ID"; // Usada en MainActivity
    private final List<TextView> procedenciaButtons = new ArrayList<>();
    private String selectedProcedencia = "";
    private final Map<String, Integer> procedenciaColors = new HashMap<>();
    private View rootView;

    // Vistas
    private EditText nom, tel, email; // Estos campos NO se usarán para el Ingreso Directo, solo para la Inscripción/Actualización (si se implementa)
    private Button ingresar;
    private FlexboxLayout procedenciaLayout;
    private ProgressBar pb;

    // Estado
    private TextView selectedButton = null;
    private Integer receivedEventoId = -1;

    private Map<String, String> cachedInscripcionData = null; // Datos de inscripción (vacíos o no usados si solo es ingreso)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ingreso);

        // 1. Inicialización de Vistas y Adaptación de Insets
        rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Asegúrate de que los IDs existan en activity_ingreso.xml
        ingresar = findViewById(R.id.btnIngresar);
        procedenciaLayout = findViewById(R.id.procedenciaLayout); // ¡SOLUCIÓN al crash!
        pb = findViewById(R.id.pbRegistro); // ID de ProgressBar agregado

        // Los siguientes campos son opcionales para Ingreso y se dejan por si los necesitas:
        nom = findViewById(R.id.edtNombre);
        tel = findViewById(R.id.edtTelefono);
        email = findViewById(R.id.edtCorreo);

        // 2. Recuperar ID del evento
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            receivedEventoId = extras.getInt(EXTRA_EVENTO_ID, -1);
        }

        if (receivedEventoId == -1) {
            Snackbar.make(rootView, "Error crítico: No se recibió ID de evento.", Snackbar.LENGTH_LONG).show();
            ingresar.setEnabled(false);
            // Considerar terminar la actividad si el ID es crítico: finish();
        }

        // 3. Configuración de Procedencia
        initProcedenciaColors();
        String[] procedenciaOptions = {"Funcionario", "Estudiante", "Académico", "Alumni (Titulado)", "Empleador", "Público General"};
        // 3. Configuración de Procedencia
        for (String option : procedenciaOptions) {
            TextView procedenciaButton = new TextView(this);
            procedenciaButton.setText(option);
            procedenciaButton.setBackgroundResource(R.drawable.procedencia_button_bg);

            procedenciaButton.setPadding(32, 24, 32, 24);
            procedenciaButton.setTextSize(18);

            int colorResId = procedenciaColors.get(option);
            procedenciaButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, colorResId)));
            procedenciaButton.setTextColor(Color.WHITE);

            FlexboxLayout.LayoutParams layoutParams = new FlexboxLayout.LayoutParams(
                    FlexboxLayout.LayoutParams.WRAP_CONTENT,
                    FlexboxLayout.LayoutParams.WRAP_CONTENT
            );
            layoutParams.setMargins(10, 10, 10, 10);
            procedenciaButton.setLayoutParams(layoutParams);

            procedenciaButtons.add(procedenciaButton);
            procedenciaButton.setTag(colorResId);

            procedenciaButton.setOnClickListener(v -> {
                if (selectedButton != null) {
                    int prevColorResId = (int) selectedButton.getTag();
                    selectedButton.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(
                            Ingreso.this, prevColorResId)));
                    selectedButton.setTextColor(Color.WHITE);
                    selectedButton.setAlpha(1.0f);
                }

                selectedButton = (TextView) v;
                selectedProcedencia = selectedButton.getText().toString();

                int currentColorResId = (int) v.getTag();
                int selectedColor = ContextCompat.getColor(Ingreso.this, currentColorResId);
                v.setBackgroundTintList(ColorStateList.valueOf(selectedColor));
                selectedButton.setTextColor(Color.WHITE);
                selectedButton.setAlpha(1.0f);

                for (TextView otherButton : procedenciaButtons) {
                    if (otherButton != v) {
                        otherButton.setBackgroundTintList(ColorStateList.valueOf(
                                ContextCompat.getColor(Ingreso.this, R.color.colorProcedenciaDisabled)));
                        otherButton.setTextColor(ContextCompat.getColor(Ingreso.this,
                                R.color.colorProcedenciaTextDisabled));
                        otherButton.setAlpha(0.7f);
                    }
                }

                Snackbar snackbar = Snackbar.make(rootView, "Procedencia seleccionada: " + selectedProcedencia, Snackbar.LENGTH_SHORT);
                View snackbarView = snackbar.getView();
                snackbarView.setBackgroundTintList(ColorStateList.valueOf(selectedColor));

                TextView snackbarTextView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
                if (snackbarTextView != null) {
                    snackbarTextView.setTextColor(Color.WHITE);
                }
                snackbar.show();
                cachedInscripcionData = null; // Resetear datos al cambiar procedencia
            });
            procedenciaLayout.addView(procedenciaButton);
        }


        // 4. Listeners y Estado Inicial
        ingresar.setOnClickListener(v -> {
            // Aquí deberías realizar la comprobación de inscripción si la tuvieras
            // En este ejemplo, vamos directo a performIngreso (Registro de Ingreso)
            performIngreso();
        });
        rootView.setOnTouchListener((v, event) -> {
            if (selectedButton != null && event.getAction() == MotionEvent.ACTION_DOWN) {
                int[] location = new int[2];
                procedenciaLayout.getLocationOnScreen(location);
                int x = location[0];
                int y = location[1];
                int width = procedenciaLayout.getWidth();
                int height = procedenciaLayout.getHeight();

                float touchX = event.getRawX();
                float touchY = event.getRawY();

                if (!(touchX >= x && touchX <= (x + width) && touchY >= y && touchY <= (y + height))) {
                    resetAllProcedenciaButtons();
                    return true;
                }
            }
            return false;
        });

        pb.setVisibility(View.GONE);
    }

    // =========================================================================
    // IMPLEMENTACIÓN DE LA FUNCIÓN SOLICITADA (PERFORMIngreso)
    // =========================================================================

    private void performIngreso() {
        if (receivedEventoId == -1) {
            Snackbar.make(rootView, "Problema: No se recibió un ID de evento válido. No se puede registrar.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String nombre = nom.getText().toString().trim();
        String telefonoStr = tel.getText().toString().trim();
        String correoInscripcion = email.getText().toString().trim();

        if (selectedProcedencia.isEmpty()) {
            Snackbar.make(rootView, "Por favor, selecciona una procedencia", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (nombre.isEmpty()) {
            Snackbar.make(rootView, "Por favor, ingrese un nombre.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (telefonoStr.isEmpty()) {
            Snackbar.make(rootView, "Por favor, ingrese un teléfono.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (correoInscripcion.isEmpty()) {
            Snackbar.make(rootView, "Por favor, ingrese un correo electrónico.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correoInscripcion).matches()) {
            Snackbar.make(rootView, "El formato del correo electrónico no es válido", Snackbar.LENGTH_SHORT).show();
            return;
        }


        pb.setVisibility(View.VISIBLE);
        ingresar.setEnabled(false);

        // Preparamos los datos adicionales desde los EditText.

        int telefono = 0;
        if (!telefonoStr.isEmpty()) {
            try {
                telefono = Integer.parseInt(telefonoStr);
            } catch (NumberFormatException e) {
                // El teléfono no es un número válido, se queda en 0. Puedes loggear el error si es necesario.
            }
        }


        // Formato de fecha para la API (SQL DATETIME)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String fechaActual = sdf.format(new Date());

        // Creamos el IngresoRequest
        IngresoRequest ingresoRequest = new IngresoRequest(
                receivedEventoId,
                fechaActual,
                selectedProcedencia,
                nombre,
                correoInscripcion,
                telefono

        );

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<IngresoResponse> callRegistrar = apiService.registrarIngreso(ingresoRequest);

        // Ocultar teclado durante la petición
        hideKeyboard();

        callRegistrar.enqueue(new Callback<IngresoResponse>() {
            @Override
            public void onResponse(Call<IngresoResponse> call, Response<IngresoResponse> response) {
                pb.setVisibility(View.GONE);
                ingresar.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    IngresoResponse ingreso = response.body();
                    if (ingreso.isSuccess()) {
                        Snackbar.make(rootView, ingreso.getMessage(), Snackbar.LENGTH_LONG)
                                .setBackgroundTintList(ContextCompat.getColorStateList(Ingreso.this, R.color.colorExito)) // Se cambia R.color.colorExito a tu color de éxito
                                .setTextColor(Color.WHITE)
                                .show();
                        // Limpiar interfaz después del éxito
                        selectedProcedencia = "";
                        selectedButton = null;
                        cachedInscripcionData = null;
                        resetAllProcedenciaButtons();
                        nom.setText("");
                        tel.setText("");
                        email.setText("");

                    } else {
                        // Manejo de errores de la API
                        String errorMsg = ingreso.getError() != null ? ingreso.getError() : "Error desconocido al registrar ingreso.";

                        if (errorMsg.contains("ya está registrado para este evento")) {
                            Snackbar.make(rootView, "Advertencia: " + errorMsg, Snackbar.LENGTH_LONG)
                                    .setBackgroundTintList(ContextCompat.getColorStateList(Ingreso.this, R.color.colorError))
                                    .setTextColor(Color.WHITE)
                                    .show();
                            // No resetear la interfaz si es duplicado, para informar al usuario
                        } else {
                            Snackbar.make(rootView, "Problema al registrar: " + errorMsg, Snackbar.LENGTH_LONG)
                                    .setBackgroundTintList(ContextCompat.getColorStateList(Ingreso.this, R.color.colorError))
                                    .setTextColor(Color.WHITE)
                                    .show();
                            // Limpiar datos de inscripción si el registro falla
                            cachedInscripcionData = null;
                        }
                    }
                } else {
                    // Manejo de errores HTTP o de respuesta vacía
                    String errorMsg = "Problema al registrar. Código: " + response.code();
                    Snackbar.make(rootView, errorMsg, Snackbar.LENGTH_LONG)
                            .setBackgroundTintList(ContextCompat.getColorStateList(Ingreso.this, R.color.colorError))
                            .setTextColor(Color.WHITE)
                            .show();
                    cachedInscripcionData = null;
                }
            }

            @Override
            public void onFailure(Call<IngresoResponse> call, Throwable t) {
                pb.setVisibility(View.GONE);
                ingresar.setEnabled(true);
                Snackbar.make(rootView, "Error de red al registrar: " + t.getMessage(), Snackbar.LENGTH_LONG)
                        .setBackgroundTintList(ContextCompat.getColorStateList(Ingreso.this, R.color.colorError))
                        .setTextColor(Color.WHITE)
                        .show();
                cachedInscripcionData = null;
            }
        });
    }

    // =========================================================================
    // MÉTODOS AUXILIARES NECESARIOS
    // =========================================================================

    private void initProcedenciaColors() {
        // Asegúrate de que estos IDs de color existan en tu archivo colors.xml
        procedenciaColors.put("Funcionario", R.color.colorProcedenciaFuncionario);
        procedenciaColors.put("Estudiante", R.color.colorProcedenciaEstudiante);
        procedenciaColors.put("Académico", R.color.colorProcedenciaAcademico);
        procedenciaColors.put("Alumni (Titulado)", R.color.colorProcedenciaAlumni);
        procedenciaColors.put("Empleador", R.color.colorProcedenciaEmpleador);
        procedenciaColors.put("Público General", R.color.colorProcedenciaPublico);
        procedenciaColors.put("Default", R.color.colorProcedenciaDisabled);
    }

    private void resetAllProcedenciaButtons() {
        for (TextView button : procedenciaButtons) {
            String option = button.getText().toString();
            int originalColorResId = procedenciaColors.containsKey(option) ? procedenciaColors.get(option) : R.color.colorProcedenciaDisabled;
            int originalColor = ContextCompat.getColor(this, originalColorResId);
            button.setBackgroundTintList(ColorStateList.valueOf(originalColor));
            button.setTextColor(Color.WHITE);
            button.setAlpha(1.0f);
        }

        selectedButton = null;
        selectedProcedencia = "";
        cachedInscripcionData = null;
    }


    private void hideKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}
