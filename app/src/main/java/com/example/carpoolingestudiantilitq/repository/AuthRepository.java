package com.example.carpoolingestudiantilitq.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carpoolingestudiantilitq.model.Usuario;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AuthRepository {

    private static AuthRepository instance;
    private final MutableLiveData<Usuario> currentUserLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> authErrorLiveData = new MutableLiveData<>();

    // Mock in-memory storage fallback for demo / testing
    private final Map<String, Usuario> mockUsers = new HashMap<>();

    private AuthRepository() {
        // Seed default demo accounts
        Usuario demoConductor = new Usuario(
                "user_conductor_1",
                "Carlos Mendoza",
                "carlos.mendoza@itq.edu.mx",
                "conductor",
                "4421234567",
                "Nissan Versa Gris - UKJ-88-12",
                System.currentTimeMillis()
        );
        Usuario demoPasajero = new Usuario(
                "user_pasajero_1",
                "Ana Sofía Torres",
                "ana.torres@itq.edu.mx",
                "pasajero",
                "4429876543",
                "",
                System.currentTimeMillis()
        );
        mockUsers.put(demoConductor.getCorreo().toLowerCase(), demoConductor);
        mockUsers.put(demoPasajero.getCorreo().toLowerCase(), demoPasajero);

        // Check if Firebase Auth has a current user
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            FirebaseUser firebaseUser = auth.getCurrentUser();
            if (firebaseUser != null && firebaseUser.getEmail() != null) {
                cargarUsuarioFirestore(firebaseUser.getUid(), firebaseUser.getEmail());
            }
        } catch (Exception e) {
            // Firebase not configured yet, fallback to mock state
        }
    }

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public LiveData<Usuario> getCurrentUserLiveData() {
        return currentUserLiveData;
    }

    public LiveData<String> getAuthErrorLiveData() {
        return authErrorLiveData;
    }

    public boolean validarCorreoITQ(String correo) {
        if (correo == null) return false;
        String cleanCorreo = correo.trim().toLowerCase();
        return cleanCorreo.endsWith("@itq.edu.mx") || cleanCorreo.endsWith("@queretaro.tecnm.mx");
    }

    public void login(String correo, String password) {
        if (correo == null || correo.trim().isEmpty() || password == null || password.isEmpty()) {
            authErrorLiveData.setValue("Por favor ingresa tu correo y contraseña.");
            return;
        }

        String cleanCorreo = correo.trim().toLowerCase();
        if (!validarCorreoITQ(cleanCorreo)) {
            authErrorLiveData.setValue("Acceso restringido. Debes ingresar con tu correo institucional (@queretaro.tecnm.mx / @itq.edu.mx).");
            return;
        }

        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.signInWithEmailAndPassword(cleanCorreo, password)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser fUser = authResult.getUser();
                        if (fUser != null) {
                            cargarUsuarioFirestore(fUser.getUid(), fUser.getEmail());
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Fallback to mock user if Firebase call fails or demo account
                        if (mockUsers.containsKey(cleanCorreo)) {
                            currentUserLiveData.setValue(mockUsers.get(cleanCorreo));
                        } else {
                            authErrorLiveData.setValue("Error de inicio de sesión: " + e.getLocalizedMessage());
                        }
                    });
        } catch (Exception e) {
            // Fallback to mock user
            if (mockUsers.containsKey(cleanCorreo)) {
                currentUserLiveData.setValue(mockUsers.get(cleanCorreo));
            } else {
                Usuario tempUser = new Usuario(
                        "usr_" + System.currentTimeMillis(),
                        cleanCorreo.split("@")[0],
                        cleanCorreo,
                        "pasajero",
                        "4420001122",
                        "",
                        System.currentTimeMillis()
                );
                mockUsers.put(cleanCorreo, tempUser);
                currentUserLiveData.setValue(tempUser);
            }
        }
    }

    public void registrar(String nombre, String correo, String password, String rol, String telefono, String vehiculoInfo) {
        if (nombre == null || nombre.trim().isEmpty()) {
            authErrorLiveData.setValue("Por favor ingresa tu nombre completo.");
            return;
        }

        String cleanCorreo = correo != null ? correo.trim().toLowerCase() : "";
        if (!validarCorreoITQ(cleanCorreo)) {
            authErrorLiveData.setValue("El registro requiere un correo institucional válido (@queretaro.tecnm.mx / @itq.edu.mx).");
            return;
        }

        if (password == null || password.length() < 6) {
            authErrorLiveData.setValue("La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.createUserWithEmailAndPassword(cleanCorreo, password)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser fUser = authResult.getUser();
                        String uid = fUser != null ? fUser.getUid() : "usr_" + System.currentTimeMillis();
                        Usuario nuevoUsuario = new Usuario(uid, nombre, cleanCorreo, rol, telefono, vehiculoInfo, System.currentTimeMillis());
                        guardarUsuarioFirestore(nuevoUsuario);
                    })
                    .addOnFailureListener(e -> {
                        // Fallback local creation
                        Usuario nuevoUsuario = new Usuario("usr_" + System.currentTimeMillis(), nombre, cleanCorreo, rol, telefono, vehiculoInfo, System.currentTimeMillis());
                        mockUsers.put(cleanCorreo, nuevoUsuario);
                        currentUserLiveData.setValue(nuevoUsuario);
                    });
        } catch (Exception e) {
            Usuario nuevoUsuario = new Usuario("usr_" + System.currentTimeMillis(), nombre, cleanCorreo, rol, telefono, vehiculoInfo, System.currentTimeMillis());
            mockUsers.put(cleanCorreo, nuevoUsuario);
            currentUserLiveData.setValue(nuevoUsuario);
        }
    }

    private void cargarUsuarioFirestore(String uid, String email) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("usuarios").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Usuario u = documentSnapshot.toObject(Usuario.class);
                            if (u != null) {
                                currentUserLiveData.setValue(u);
                                return;
                            }
                        }
                        // Default if document does not exist yet
                        Usuario defaultUser = new Usuario(uid, email.split("@")[0], email, "pasajero", "", "", System.currentTimeMillis());
                        currentUserLiveData.setValue(defaultUser);
                    })
                    .addOnFailureListener(e -> {
                        Usuario defaultUser = new Usuario(uid, email.split("@")[0], email, "pasajero", "", "", System.currentTimeMillis());
                        currentUserLiveData.setValue(defaultUser);
                    });
        } catch (Exception e) {
            Usuario defaultUser = new Usuario(uid, email.split("@")[0], email, "pasajero", "", "", System.currentTimeMillis());
            currentUserLiveData.setValue(defaultUser);
        }
    }

    private void guardarUsuarioFirestore(Usuario usuario) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("usuarios").document(usuario.getUid()).set(usuario)
                    .addOnSuccessListener(aVoid -> currentUserLiveData.setValue(usuario))
                    .addOnFailureListener(e -> currentUserLiveData.setValue(usuario));
        } catch (Exception e) {
            currentUserLiveData.setValue(usuario);
        }
    }

    public void cerrarSesion() {
        try {
            FirebaseAuth.getInstance().signOut();
        } catch (Exception ignored) {}
        currentUserLiveData.setValue(null);
    }
}
