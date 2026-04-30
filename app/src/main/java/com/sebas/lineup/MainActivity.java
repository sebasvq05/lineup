package com.sebas.lineup;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_LineUp);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText inputUsuario = findViewById(R.id.inputUsuario);
        EditText inputPassword = findViewById(R.id.inputPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String user = inputUsuario.getText().toString().trim().toLowerCase();
            String pass = inputPassword.getText().toString().trim();

            if (user.equals("admin@admin.com") && pass.equals("admin123")) {
                startActivity(new Intent(this, AdminActivity.class));
            } 
            else if (user.equals("beto@almada.com") && pass.equals("beto1234")) {
                // Beto es entrenador, le mandamos a sus equipos
                startActivity(new Intent(this, MisEquiposActivity.class));
            } 
            else if (user.equals("user@user.com") && pass.equals("user123")) {
                startActivity(new Intent(this, JugadorActivity.class));
            } 
            else {
                Toast.makeText(this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
            }
        });

        // Mantengo los botones de modo demo por si los necesitas para pruebas rápidas
        Button btnEntrenador = findViewById(R.id.btnEntrenador);
        Button btnAdmin = findViewById(R.id.btnAdmin);
        Button btnJugador = findViewById(R.id.btnJugador);

        btnEntrenador.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MisEquiposActivity.class);
            startActivity(intent);
        });
        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AdminActivity.class);
            startActivity(intent);
        });
        btnJugador.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, JugadorActivity.class);
            startActivity(intent);
        });
    }
}