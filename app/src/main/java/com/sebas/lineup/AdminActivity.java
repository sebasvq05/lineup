package com.sebas.lineup;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdminActivity extends AppCompatActivity {

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        db = AppDatabase.getInstancia(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Botón Logout (Flecha arriba)
        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(view -> finish());

        // Botón Alta Entrenadores
        Button btnAltaEntrenadores = findViewById(R.id.btnGestionEntrenadores);
        btnAltaEntrenadores.setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionEntrenadoresActivity.class);
            startActivity(intent);
        });

        // Botón Alta Jugadores (Ahora Gestión Global)
        findViewById(R.id.btnAltaJugadores).setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionJugadoresActivity.class);
            startActivity(intent);
        });

        // Botón Asignar Jugadores
        findViewById(R.id.btnAsignarJugadorEquipo).setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionEquiposActivity.class);
            intent.putExtra("MODO", "JUGADORES");
            startActivity(intent);
        });
        // Botón Gestión de Equipos (GENERAL)
        findViewById(R.id.btnGestionEquipos).setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionEquiposActivity.class);
            intent.putExtra("MODO", "GENERAL");
            startActivity(intent);
        });
        // Botón Asignar Entrenador
        findViewById(R.id.btnAsignarEntrenador).setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionEquiposActivity.class);
            intent.putExtra("MODO", "ENTRENADORES");
            startActivity(intent);
        });
        // Botón Estadísticas
        findViewById(R.id.btnStatsGlobales).setOnClickListener(v -> {
            Intent intent = new Intent(this, EstadisticasActivity.class);
            startActivity(intent);
        });
    }

    // El método mostrarDialogoAltaEntrenador ya no es necesario aquí
}
