package com.sebas.lineup;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

public class FirebaseHelper {
    private static FirebaseFirestore db;

    public static FirebaseFirestore getDb() {
        if (db == null) {
            db = FirebaseFirestore.getInstance();
        }
        return db;
    }

    // Colecciones
    public static CollectionReference getJugadoresRef() {
        return getDb().collection("jugadores");
    }

    public static CollectionReference getEquiposRef() {
        return getDb().collection("equipos");
    }

    public static CollectionReference getUsuariosRef() {
        return getDb().collection("usuarios");
    }

    public static CollectionReference getPartidosRef() {
        return getDb().collection("partidos");
    }

    // Consultas útiles
    public static Query getJugadoresPorEquipo(String equipoId) {
        return getJugadoresRef().whereEqualTo("equipoId", equipoId);
    }

    public static Query getEquiposPorEntrenador(String entrenadorId) {
        return getEquiposRef().whereEqualTo("entrenadorId", entrenadorId);
    }
}
