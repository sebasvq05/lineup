package com.sebas.lineup;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class EstadisticasActivity extends AppCompatActivity {

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estadisticas);

        db = AppDatabase.getInstancia(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        cargarEstadisticas();
    }

    private void cargarEstadisticas() {
        new Thread(() -> {
            int totalJugadores = db.jugadorDao().obtenerTodos().size();
            int totalEquipos = db.equipoDao().obtenerTodos().size();
            int totalEntrenadores = db.entrenadorDao().obtenerTodos().size();
            int jugadoresLibres = db.jugadorDao().obtenerSinEquipo().size();

            runOnUiThread(() -> {
                ((TextView) findViewById(R.id.tvCountJugadores)).setText(String.valueOf(totalJugadores));
                ((TextView) findViewById(R.id.tvCountEquipos)).setText(String.valueOf(totalEquipos));
                ((TextView) findViewById(R.id.tvCountEntrenadores)).setText(String.valueOf(totalEntrenadores));
                ((TextView) findViewById(R.id.tvCountLibres)).setText(String.valueOf(jugadoresLibres));
            });
        }).start();
    }
}
