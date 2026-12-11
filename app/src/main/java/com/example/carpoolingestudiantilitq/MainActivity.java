package com.example.carpoolingestudiantilitq;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carpoolingestudiantilitq.adapter.ViajesAdapter;
import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.ui.CrearViajeActivity;
import com.example.carpoolingestudiantilitq.ui.DetalleViajeActivity;
import com.example.carpoolingestudiantilitq.ui.LoginActivity;
import com.example.carpoolingestudiantilitq.viewmodel.AuthViewModel;
import com.example.carpoolingestudiantilitq.viewmodel.ConductorViewModel;
import com.example.carpoolingestudiantilitq.viewmodel.PasajeroViewModel;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class MainActivity extends AppCompatActivity implements ViajesAdapter.OnViajeClickListener {

    private AuthViewModel authViewModel;
    private PasajeroViewModel pasajeroViewModel;
    private ConductorViewModel conductorViewModel;

    private TextView tvUsuarioStatus, tvEmptyState;
    private Button btnCerrarSesion;
    private TabLayout tabLayout;
    private RecyclerView rvLista;
    private ExtendedFloatingActionButton fabPublicarViaje;

    private ViajesAdapter viajesAdapter;
    private Usuario currentUser;
    private int currentTabPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        pasajeroViewModel = new ViewModelProvider(this).get(PasajeroViewModel.class);
        conductorViewModel = new ViewModelProvider(this).get(ConductorViewModel.class);

        initViews();
        setupRecyclerView();
        setupObservers();
        setupListeners();
    }

    private void initViews() {
        tvUsuarioStatus = findViewById(R.id.tvUsuarioStatus);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        tabLayout = findViewById(R.id.tabLayout);
        rvLista = findViewById(R.id.rvLista);
        fabPublicarViaje = findViewById(R.id.fabPublicarViaje);
    }

    private void setupRecyclerView() {
        viajesAdapter = new ViajesAdapter(this);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        rvLista.setAdapter(viajesAdapter);
    }

    private void setupObservers() {
        authViewModel.getCurrentUserLiveData().observe(this, usuario -> {
            if (usuario == null) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            this.currentUser = usuario;
            tvUsuarioStatus.setText("Sesión: " + usuario.getNombre() + " (" + usuario.getRol().toUpperCase() + ")");

            if (usuario.isConductor()) {
                fabPublicarViaje.setVisibility(View.VISIBLE);
            } else {
                fabPublicarViaje.setVisibility(View.GONE);
            }

            cargarDatosSegunTab(currentTabPosition);
        });
    }

    private void setupListeners() {
        btnCerrarSesion.setOnClickListener(v -> {
            authViewModel.cerrarSesion();
        });

        fabPublicarViaje.setOnClickListener(v -> {
            if (currentUser != null && currentUser.isConductor()) {
                Intent intent = new Intent(MainActivity.this, CrearViajeActivity.class);
                intent.putExtra("user", currentUser);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Solo los usuarios con rol Conductor pueden publicar trayectos.", Toast.LENGTH_SHORT).show();
            }
        });

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTabPosition = tab.getPosition();
                cargarDatosSegunTab(currentTabPosition);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void cargarDatosSegunTab(int tabIndex) {
        if (currentUser == null) return;

        if (tabIndex == 0) {
            // Buscar Viajes (Pasajero)
            pasajeroViewModel.getViajesDisponiblesLiveData().observe(this, viajes -> {
                actualizarLista(viajes);
            });
        } else if (tabIndex == 1) {
            // Mis Trayectos (Conductor)
            conductorViewModel.getMisViajesLiveData(currentUser.getUid()).observe(this, viajes -> {
                actualizarLista(viajes);
            });
        } else if (tabIndex == 2) {
            // Mis Solicitudes (Pasajero)
            pasajeroViewModel.getViajesDisponiblesLiveData().observe(this, viajes -> {
                actualizarLista(viajes);
            });
        }
    }

    private void actualizarLista(List<Viaje> viajes) {
        if (viajes == null || viajes.isEmpty()) {
            rvLista.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvLista.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
            viajesAdapter.setViajes(viajes);
        }
    }

    @Override
    public void onViajeClick(Viaje viaje) {
        pasajeroViewModel.seleccionarViaje(viaje);
        Intent intent = new Intent(MainActivity.this, DetalleViajeActivity.class);
        intent.putExtra("viaje", viaje);
        intent.putExtra("user", currentUser);
        startActivity(intent);
    }
}
