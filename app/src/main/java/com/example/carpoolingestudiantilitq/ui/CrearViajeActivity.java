package com.example.carpoolingestudiantilitq.ui;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.repository.ViajesRepository;
import com.example.carpoolingestudiantilitq.viewmodel.ConductorViewModel;
import com.google.android.material.button.MaterialButton;
import com.mapbox.geojson.Point;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.MapView;
import com.mapbox.maps.Style;
import com.mapbox.maps.plugin.annotation.AnnotationConfig;
import com.mapbox.maps.plugin.annotation.AnnotationPlugin;
import com.mapbox.maps.plugin.annotation.AnnotationsUtils;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions;
import com.mapbox.maps.plugin.gestures.GesturesUtils;

import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Executors;

public class CrearViajeActivity extends AppCompatActivity {

    // Coordenadas reales de los planteles del ITQ
    private static final double ITQ_CENTRO_LAT = 20.5941;
    private static final double ITQ_CENTRO_LNG = -100.4052;
    private static final double ITQ_NORTE_LAT = 20.6575;
    private static final double ITQ_NORTE_LNG = -100.3894;

    private ConductorViewModel conductorViewModel;
    private Usuario currentUser;

    private EditText etOrigenNombre, etHoraSalida, etAsientos;
    private RadioGroup rgDestino;
    private RadioButton rbCampusCentro, rbCampusNorte;
    private MaterialButton btnBuscarUbicacion, btnPublicar;
    private TextView tvCoordsOrigen;

    private MapView mapViewOrigen;
    private PointAnnotationManager pointAnnotationManager;
    private PointAnnotation markerOrigen;
    private PointAnnotation markerDestino;
    private boolean publicando = false;

    // Coordenadas actuales seleccionadas para el origen
    private double origLat = 20.6135;
    private double origLng = -100.3846;
    private String ultimaDireccionGeocodificada = "Plaza del Parque, Qro.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_viaje);

        if (getIntent().hasExtra("user")) {
            currentUser = (Usuario) getIntent().getSerializableExtra("user");
        }

        conductorViewModel = new ViewModelProvider(this).get(ConductorViewModel.class);
        ViajesRepository.getInstance().limpiarEstadoOperacion();

        initViews();
        setupMapbox();
        setupListeners();
        setupObservers();
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initViews() {
        etOrigenNombre = findViewById(R.id.etOrigenNombre);
        etHoraSalida = findViewById(R.id.etHoraSalida);
        etAsientos = findViewById(R.id.etAsientos);
        rgDestino = findViewById(R.id.rgDestino);
        rbCampusCentro = findViewById(R.id.rbCampusCentro);
        rbCampusNorte = findViewById(R.id.rbCampusNorte);
        btnBuscarUbicacion = findViewById(R.id.btnBuscarUbicacion);
        btnPublicar = findViewById(R.id.btnPublicar);
        tvCoordsOrigen = findViewById(R.id.tvCoordsOrigen);
        mapViewOrigen = findViewById(R.id.mapViewOrigen);

        mapViewOrigen.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
    }

    private void setupMapbox() {
        AnnotationPlugin annotationPlugin = AnnotationsUtils.getAnnotations(mapViewOrigen);
        pointAnnotationManager = PointAnnotationManagerKt.createPointAnnotationManager(annotationPlugin, new AnnotationConfig());

        mapViewOrigen.getMapboxMap().loadStyle(Style.MAPBOX_STREETS, style -> {
            Point puntoInicial = Point.fromLngLat(origLng, origLat);
            markerOrigen = pointAnnotationManager.create(new PointAnnotationOptions()
                    .withPoint(puntoInicial)
                    .withIconImage(crearPinBitmap(Color.parseColor("#2E7D32"))));

            Point puntoDestino = Point.fromLngLat(ITQ_CENTRO_LNG, ITQ_CENTRO_LAT);
            markerDestino = pointAnnotationManager.create(new PointAnnotationOptions()
                    .withPoint(puntoDestino)
                    .withIconImage(crearPinBitmap(Color.parseColor("#C62828"))));

            mapViewOrigen.getMapboxMap().setCamera(new CameraOptions.Builder()
                    .center(puntoInicial)
                    .zoom(13.5)
                    .build());
        });

        GesturesUtils.addOnMapClickListener(mapViewOrigen.getMapboxMap(), point -> {
            origLat = point.latitude();
            origLng = point.longitude();
            actualizarMarcadorOrigen(origLat, origLng, true);
            obtenerDireccionDeCoordenadas(origLat, origLng);
            return true;
        });
    }

    private Bitmap crearPinBitmap(int color) {
        int size = 56;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(size / 2f, size / 2f, size / 2.2f, paint);
        paint.setColor(color);
        canvas.drawCircle(size / 2f, size / 2f, size / 2.8f, paint);
        return bitmap;
    }

    private void actualizarMarcadorOrigen(double lat, double lng, boolean centrarCamara) {
        Point pos = Point.fromLngLat(lng, lat);
        if (pointAnnotationManager != null) {
            if (markerOrigen != null) {
                markerOrigen.setPoint(pos);
                pointAnnotationManager.update(markerOrigen);
            } else {
                markerOrigen = pointAnnotationManager.create(new PointAnnotationOptions()
                        .withPoint(pos)
                        .withIconImage(crearPinBitmap(Color.parseColor("#2E7D32"))));
            }
        }
        if (centrarCamara && mapViewOrigen != null) {
            mapViewOrigen.getMapboxMap().setCamera(new CameraOptions.Builder()
                    .center(pos)
                    .zoom(15.0)
                    .build());
        }
        tvCoordsOrigen.setText(String.format(Locale.US, "Punto verde fijado: %.4f, %.4f", lat, lng));
    }

    private void actualizarMarcadorDestino(double lat, double lng) {
        Point pos = Point.fromLngLat(lng, lat);
        if (pointAnnotationManager != null && markerDestino != null) {
            markerDestino.setPoint(pos);
            pointAnnotationManager.update(markerDestino);
        }
    }

    private void setupObservers() {
        conductorViewModel.getOperacionStatusLiveData().observe(this, msg -> {
            if (msg != null && !msg.isEmpty() && publicando) {
                publicando = false;
                ViajesRepository.getInstance().limpiarEstadoOperacion();
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                if (msg.toLowerCase().contains("exitosamente")) {
                    finish();
                } else {
                    btnPublicar.setEnabled(true);
                }
            }
        });
    }

    private void setupListeners() {
        rgDestino.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == rbCampusNorte.getId()) {
                actualizarMarcadorDestino(ITQ_NORTE_LAT, ITQ_NORTE_LNG);
            } else {
                actualizarMarcadorDestino(ITQ_CENTRO_LAT, ITQ_CENTRO_LNG);
            }
        });

        btnBuscarUbicacion.setOnClickListener(v -> {
            String direccion = etOrigenNombre.getText() != null ? etOrigenNombre.getText().toString().trim() : "";
            if (direccion.isEmpty()) {
                Toast.makeText(this, "Escribe una dirección o referencia primero.", Toast.LENGTH_SHORT).show();
                return;
            }
            buscarDireccionEnMapa(direccion, false, null);
        });

        btnPublicar.setOnClickListener(v -> {
            String origen = etOrigenNombre.getText() != null ? etOrigenNombre.getText().toString().trim() : "";
            String hora = etHoraSalida.getText() != null ? etHoraSalida.getText().toString().trim() : "";
            String asientosStr = etAsientos.getText() != null ? etAsientos.getText().toString().trim() : "3";

            if (origen.isEmpty() || hora.isEmpty()) {
                Toast.makeText(this, "Por favor completa el origen y hora de salida.", Toast.LENGTH_SHORT).show();
                return;
            }

            publicando = true;
            btnPublicar.setEnabled(false);

            if (!origen.equalsIgnoreCase(ultimaDireccionGeocodificada)) {
                buscarDireccionEnMapa(origen, true, () -> publicarViajeConCoordenadasActuales(origen, hora, asientosStr));
            } else {
                publicarViajeConCoordenadasActuales(origen, hora, asientosStr);
            }
        });
    }

    private void publicarViajeConCoordenadasActuales(String origen, String hora, String asientosStr) {
        int numAsientos = 3;
        try {
            numAsientos = Integer.parseInt(asientosStr);
        } catch (Exception ignored) {
        }

        String destinoNombre = "ITQ Campus Centro";
        double destLat = ITQ_CENTRO_LAT;
        double destLng = ITQ_CENTRO_LNG;

        if (rgDestino.getCheckedRadioButtonId() == rbCampusNorte.getId()) {
            destinoNombre = "ITQ Campus Norte";
            destLat = ITQ_NORTE_LAT;
            destLng = ITQ_NORTE_LNG;
        }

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
    }

    private void buscarDireccionEnMapa(String direccion, boolean silencioso, Runnable alFinalizar) {
        if (!silencioso) {
            Toast.makeText(this, "Buscando ubicación en Querétaro...", Toast.LENGTH_SHORT).show();
        }

        Executors.newSingleThreadExecutor().execute(() -> {
            Double encontradaLat = null;
            Double encontradaLng = null;

            try {
                Geocoder geocoder = new Geocoder(this, new Locale("es", "MX"));
                String consulta = direccion + ", Querétaro, México";
                List<Address> resultados = geocoder.getFromLocationName(
                        consulta, 1, 20.45, -100.55, 20.80, -100.25
                );
                if (resultados != null && !resultados.isEmpty()) {
                    encontradaLat = resultados.get(0).getLatitude();
                    encontradaLng = resultados.get(0).getLongitude();
                }
            } catch (Exception ignored) {
            }

            final Double finalLat = encontradaLat;
            final Double finalLng = encontradaLng;

            new Handler(Looper.getMainLooper()).post(() -> {
                if (finalLat != null && finalLng != null) {
                    origLat = finalLat;
                    origLng = finalLng;
                    ultimaDireccionGeocodificada = direccion;
                    actualizarMarcadorOrigen(origLat, origLng, true);
                    if (!silencioso) {
                        Toast.makeText(this, "Ubicación encontrada. Puedes tocar el mapa para ajustar.", Toast.LENGTH_SHORT).show();
                    }
                } else if (!silencioso) {
                    Toast.makeText(this, "No se encontró la dirección exacta. Toca directamente el punto en el mapa.", Toast.LENGTH_LONG).show();
                }

                if (alFinalizar != null) {
                    alFinalizar.run();
                }
            });
        });
    }

    private void obtenerDireccionDeCoordenadas(double lat, double lng) {
        Executors.newSingleThreadExecutor().execute(() -> {
            String direccionDetectada = null;
            try {
                Geocoder geocoder = new Geocoder(this, new Locale("es", "MX"));
                List<Address> direcciones = geocoder.getFromLocation(lat, lng, 1);
                if (direcciones != null && !direcciones.isEmpty()) {
                    Address dir = direcciones.get(0);
                    String calle = dir.getThoroughfare();
                    String colonia = dir.getSubLocality();
                    if (calle != null && colonia != null) {
                        direccionDetectada = calle + ", " + colonia;
                    } else if (calle != null) {
                        direccionDetectada = calle;
                    } else if (dir.getAddressLine(0) != null) {
                        direccionDetectada = dir.getAddressLine(0).split(",")[0];
                    }
                }
            } catch (Exception ignored) {
            }

            final String textoFinal = direccionDetectada;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (textoFinal != null && !textoFinal.isEmpty()) {
                    String textoActual = etOrigenNombre.getText() != null ? etOrigenNombre.getText().toString().trim() : "";
                    if (textoActual.isEmpty() || textoActual.equals("Plaza del Parque, Qro.") || textoActual.equals(ultimaDireccionGeocodificada)) {
                        etOrigenNombre.setText(textoFinal);
                        ultimaDireccionGeocodificada = textoFinal;
                    }
                    tvCoordsOrigen.setText(String.format(Locale.US, "Punto verde: %s (%.4f, %.4f)", textoFinal, lat, lng));
                }
            });
        });
    }
}