package com.example.carpoolingestudiantilitq.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.viewmodel.ConductorViewModel;
import com.google.android.material.button.MaterialButton;

import java.util.UUID;

public class CrearViajeActivity extends AppCompatActivity {

    private ConductorViewModel conductorViewModel;
    private Usuario currentUser;

    private EditText etOrigenNombre, etHoraSalida, etAsientos;
    private RadioGroup rgDestino;
    private RadioButton rbCampusCentro, rbCampusNorte;
    private MaterialButton btnPublicar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_viaje);

        if (getIntent().hasExtra("user")) {
            currentUser = (Usuario) getIntent().getSerializableExtra("user");
        }

        conductorViewModel = new ViewModelProvider(this).get(ConductorViewModel.class);

        initViews();
        setupListeners();
        setupObservers();
    }

    private void initViews() {
        etOrigenNombre = findViewById(R.id.etOrigenNombre);
        etHoraSalida = findViewById(R.id.etHoraSalida);
        etAsientos = findViewById(R.id.etAsientos);
        rgDestino = findViewById(R.id.rgDestino);
        rbCampusCentro = findViewById(R.id.rbCampusCentro);
        rbCampusNorte = findViewById(R.id.rbCampusNorte);
        btnPublicar = findViewById(R.id.btnPublicar);
    }

    private void setupObservers() {
        conductorViewModel.getOperacionStatusLiveData().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void setupListeners() {
        btnPublicar.setOnClickListener(v -> {
            String origen = etOrigenNombre.getText() != null ? etOrigenNombre.getText().toString().trim() : "";
            String hora = etHoraSalida.getText() != null ? etHoraSalida.getText().toString().trim() : "";
            String asientosStr = etAsientos.getText() != null ? etAsientos.getText().toString().trim() : "3";

            if (origen.isEmpty() || hora.isEmpty()) {
                Toast.makeText(this, "Por favor completa el origen y hora de salida.", Toast.LENGTH_SHORT).show();
                return;
            }

            int numAsientos = 3;
            try {
                numAsientos = Integer.parseInt(asientosStr);
            } catch (Exception ignored) {}

            String destinoNombre = "ITQ Campus Centro";
            double destLat = 20.5931;
            double destLng = -100.3924;

            if (rgDestino.getCheckedRadioButtonId() == rbCampusNorte.getId()) {
                destinoNombre = "ITQ Campus Norte";
                destLat = 20.6554;
                destLng = -100.4042;
            }

            // Default origin coordinates (Plaza del Parque Qro)
            double origLat = 20.6135;
            double origLng = -100.3846;

            String conductorId = currentUser != null ? currentUser.getUid() : "user_conductor_1";
            String conductorNombre = currentUser != null ? currentUser.getNombre() : "Conductor ITQ";

            Viaje viaje = new Viaje(
                    "v_" + UUID.randomUUID().toString().substring(0, 8),
                    conductorId,
                    conductorNombre,
                    origen,
                    destinoNombre,
                    origLat,
                    origLng,
                    destLat,
                    destLng,
                    hora,
                    numAsientos,
                    numAsientos
            );

            conductorViewModel.crearViaje(viaje);
        });
    }
}
