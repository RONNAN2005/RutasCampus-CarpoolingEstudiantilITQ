package com.example.carpoolingestudiantilitq.service;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);

        String titulo = "Ruta Campus ITQ";
        String cuerpo = "Tienes una actualización de tu trayecto";

        if (message.getNotification() != null) {
            if (message.getNotification().getTitle() != null) {
                titulo = message.getNotification().getTitle();
            }
            if (message.getNotification().getBody() != null) {
                cuerpo = message.getNotification().getBody();
            }
        } else if (!message.getData().isEmpty()) {
            if (message.getData().containsKey("title")) {
                titulo = message.getData().get("title");
            }
            if (message.getData().containsKey("body")) {
                cuerpo = message.getData().get("body");
            }
        }

        NotificationHelper.mostrarNotificacion(getApplicationContext(), titulo, cuerpo);
    }

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        // Token updated
    }
}
