package com.sebas.lineup;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class EstadisticasActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estadisticas);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        cargarEstadisticas();
    }

    private void cargarEstadisticas() {
        FirebaseHelper.getJugadoresRef().get().addOnSuccessListener(jugadores -> {
            ((TextView) findViewById(R.id.tvCountJugadores)).setText(String.valueOf(jugadores.size()));
            
            // Contar libres
            long libres = jugadores.getDocuments().stream()
                    .filter(doc -> {
                        String eqId = doc.getString("equipoId");
                        return eqId == null || eqId.isEmpty() || "-1".equals(eqId);
                    }).count();
            ((TextView) findViewById(R.id.tvCountLibres)).setText(String.valueOf(libres));
        });

        FirebaseHelper.getEquiposRef().get().addOnSuccessListener(equipos -> {
            ((TextView) findViewById(R.id.tvCountEquipos)).setText(String.valueOf(equipos.size()));
        });

        FirebaseHelper.getDb().collection("usuarios").whereEqualTo("rol", "ENTRENADOR").get().addOnSuccessListener(users -> {
            ((TextView) findViewById(R.id.tvCountEntrenadores)).setText(String.valueOf(users.size()));
        });
    }
}
