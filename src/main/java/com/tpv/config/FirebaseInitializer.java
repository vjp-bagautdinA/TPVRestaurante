package com.tpv.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.cloud.FirestoreClient;
import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseInitializer {

    private static boolean initialized = false;

    public static void init() {
        if (initialized) {
            return;
        }
        String rutaClave = ConfigLoader.get("FIREBASE_SERVICE_ACCOUNT_PATH");
        try (FileInputStream serviceAccount = new FileInputStream(rutaClave)) {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
            }
            initialized = true;
        } catch (IOException e) {
            throw new RuntimeException("Error al inicializar Firebase Admin SDK: " + e.getMessage(), e);
        }
    }

    public static Firestore getFirestore() {
        init();
        return FirestoreClient.getFirestore();
    }

    public static FirebaseAuth getAuth() {
        init();
        return FirebaseAuth.getInstance();
    }
}
