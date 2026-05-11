package com.sebas.lineup;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Botón Logout (Flecha arriba)
        ImageButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(view -> {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Botón Alta Usuarios (Nuevo centro de mando)
        Button btnAltaEntrenadores = findViewById(R.id.btnGestionEntrenadores);
        btnAltaEntrenadores.setText("GESTIONAR USUARIOS");
        btnAltaEntrenadores.setOnClickListener(v -> {
            Intent intent = new Intent(this, GestionUsuariosActivity.class);
            startActivity(intent);
        });

        // Botón Alta Jugadores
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
        
        // Botón Gestión de Equipos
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
}
