package com.sebas.lineup;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private View layoutCargando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_LineUp);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        layoutCargando = findViewById(R.id.layoutCargando);

        // Si ya está logueado, redirigir automáticamente
        checkUserStatus();

        EditText inputUsuario = findViewById(R.id.inputUsuario);
        EditText inputPassword = findViewById(R.id.inputPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvRegistro = findViewById(R.id.btnJugador); 

        tvRegistro.setText("¿No tienes cuenta? Regístrate aquí");
        tvRegistro.setOnClickListener(v -> startActivity(new Intent(this, RegistroActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String email = inputUsuario.getText().toString().trim();
            String pass = inputPassword.getText().toString().trim();

            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Introduce email y contraseña", Toast.LENGTH_SHORT).show();
                return;
            }

            mostrarCargando(true);
            FirebaseAuth.getInstance().signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> checkUserStatus())
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        });

        findViewById(R.id.btnEntrenador).setVisibility(View.GONE);
        findViewById(R.id.btnAdmin).setVisibility(View.GONE);
        findViewById(R.id.tvDemo).setVisibility(View.GONE);
    }

    private void mostrarCargando(boolean mostrar) {
        if (layoutCargando != null) {
            layoutCargando.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
    }

    private void checkUserStatus() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            mostrarCargando(true);
            FirebaseHelper.getDb().collection("usuarios").document(user.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String rol = documentSnapshot.getString("rol");
                        if (rol == null) rol = "PENDIENTE";

                        Intent intent;
                        switch (rol) {
                            case "ADMIN":
                                intent = new Intent(this, AdminActivity.class);
                                break;
                            case "ENTRENADOR":
                                intent = new Intent(this, MisEquiposActivity.class);
                                break;
                            case "JUGADOR":
                                intent = new Intent(this, JugadorActivity.class);
                                break;
                            default:
                                intent = new Intent(this, EsperaActivity.class);
                                break;
                        }
                        startActivity(intent);
                        finish();
                    } else {
                        startActivity(new Intent(this, EsperaActivity.class));
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Error al verificar rol", Toast.LENGTH_SHORT).show();
                });
        }
    }
}
