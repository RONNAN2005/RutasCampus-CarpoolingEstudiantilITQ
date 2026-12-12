package com.example.carpoolingestudiantilitq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.carpoolingestudiantilitq.MainActivity;
import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.util.ThemePreferences;
import com.example.carpoolingestudiantilitq.viewmodel.AuthViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;
    private boolean isRegisterMode = false;

    private TextView tvFormTitle, tvToggleMode;
    private TextInputLayout tilNombre, tilCorreo, tilPassword, tilTelefono, tilVehiculo;
    private EditText etNombre, etCorreo, etPassword, etTelefono, etVehiculo;
    private LinearLayout llRolSection;
    private RadioGroup rgRol;
    private RadioButton rbPasajero, rbConductor, rbAmbos;
    private MaterialButton btnSubmit, btnDemoConductor, btnDemoPasajero, btnThemeSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        initViews();
        setupObservers();
        setupListeners();
    }

    private void initViews() {
        tvFormTitle = findViewById(R.id.tvFormTitle);
        tvToggleMode = findViewById(R.id.tvToggleMode);
        tilNombre = findViewById(R.id.tilNombre);
        tilCorreo = findViewById(R.id.tilCorreo);
        tilPassword = findViewById(R.id.tilPassword);
        tilTelefono = findViewById(R.id.tilTelefono);
        tilVehiculo = findViewById(R.id.tilVehiculo);
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etPassword = findViewById(R.id.etPassword);
        etTelefono = findViewById(R.id.etTelefono);
        etVehiculo = findViewById(R.id.etVehiculo);
        llRolSection = findViewById(R.id.llRolSection);
        rgRol = findViewById(R.id.rgRol);
        rbPasajero = findViewById(R.id.rbPasajero);
        rbConductor = findViewById(R.id.rbConductor);
        rbAmbos = findViewById(R.id.rbAmbos);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnDemoConductor = findViewById(R.id.btnDemoConductor);
        btnDemoPasajero = findViewById(R.id.btnDemoPasajero);
        btnThemeSettings = findViewById(R.id.btnThemeSettings);
    }

    private void setupObservers() {
        authViewModel.getCurrentUserLiveData().observe(this, usuario -> {
            if (usuario != null) {
                Toast.makeText(this, "Bienvenido " + usuario.getNombre() + " (" + usuario.getRol().toUpperCase() + ")", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        authViewModel.getAuthErrorLiveData().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        if (btnThemeSettings != null) {
            btnThemeSettings.setOnClickListener(v -> mostrarDialogoAjustesTema());
        }

        tvToggleMode.setOnClickListener(v -> {
            isRegisterMode = !isRegisterMode;
            if (isRegisterMode) {
                tvFormTitle.setText("Registro de Usuario ITQ");
                tilNombre.setVisibility(View.VISIBLE);
                tilTelefono.setVisibility(View.VISIBLE);
                llRolSection.setVisibility(View.VISIBLE);
                btnSubmit.setText("Registrar Cuenta");
                tvToggleMode.setText("¿Ya tienes cuenta? Inicia sesión aquí");
            } else {
                tvFormTitle.setText("Iniciar Sesión");
                tilNombre.setVisibility(View.GONE);
                tilTelefono.setVisibility(View.GONE);
                llRolSection.setVisibility(View.GONE);
                tilVehiculo.setVisibility(View.GONE);
                btnSubmit.setText("Ingresar");
                tvToggleMode.setText("¿No tienes cuenta? Regístrate aquí con tu correo ITQ");
            }
        });

        rgRol.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == rbConductor.getId() || checkedId == rbAmbos.getId()) {
                tilVehiculo.setVisibility(View.VISIBLE);
            } else {
                tilVehiculo.setVisibility(View.GONE);
            }
        });

        btnSubmit.setOnClickListener(v -> {
            String correo = etCorreo.getText() != null ? etCorreo.getText().toString().trim() : "";
            String pass = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (isRegisterMode) {
                String nombre = etNombre.getText() != null ? etNombre.getText().toString().trim() : "";
                String telefono = etTelefono.getText() != null ? etTelefono.getText().toString().trim() : "";
                String vehiculo = etVehiculo.getText() != null ? etVehiculo.getText().toString().trim() : "";

                String rol = "pasajero";
                int selectedRolId = rgRol.getCheckedRadioButtonId();
                if (selectedRolId == rbConductor.getId()) {
                    rol = "conductor";
                } else if (selectedRolId == rbAmbos.getId()) {
                    rol = "ambos";
                }

                authViewModel.registrar(nombre, correo, pass, rol, telefono, vehiculo);
            } else {
                authViewModel.login(correo, pass);
            }
        });

        btnDemoConductor.setOnClickListener(v -> {
            etCorreo.setText("carlos.mendoza@queretaro.tecnm.mx");
            etPassword.setText("123456");
            authViewModel.login("carlos.mendoza@queretaro.tecnm.mx", "123456");
        });

        btnDemoPasajero.setOnClickListener(v -> {
            etCorreo.setText("ana.torres@queretaro.tecnm.mx");
            etPassword.setText("123456");
            authViewModel.login("ana.torres@queretaro.tecnm.mx", "123456");
        });
    }

    private void mostrarDialogoAjustesTema() {
        String[] opciones = {"☀️ Modo Claro", "🌙 Modo Oscuro (Gris Confortable)", "📱 Predeterminado del Sistema"};
        int currentMode = ThemePreferences.getThemeMode(this);
        int selectedIndex = 2;
        if (currentMode == ThemePreferences.THEME_LIGHT) selectedIndex = 0;
        else if (currentMode == ThemePreferences.THEME_DARK) selectedIndex = 1;

        new MaterialAlertDialogBuilder(this)
                .setTitle("Ajustes de Tema")
                .setSingleChoiceItems(opciones, selectedIndex, (dialog, which) -> {
                    int newMode;
                    if (which == 0) newMode = ThemePreferences.THEME_LIGHT;
                    else if (which == 1) newMode = ThemePreferences.THEME_DARK;
                    else newMode = ThemePreferences.THEME_SYSTEM;

                    ThemePreferences.setThemeMode(LoginActivity.this, newMode);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
