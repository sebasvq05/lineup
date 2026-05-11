package com.sebas.lineup;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class RegistroActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        EditText etNombre = findViewById(R.id.etNombreRegistro);
        EditText etEmail = findViewById(R.id.etEmailRegistro);
        EditText etPass = findViewById(R.id.etPassRegistro);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if (nombre.isEmpty() || email.isEmpty() || pass.length() < 6) {
                Toast.makeText(this, "Completa todos los campos (Pass min 6 car.)", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    // Por defecto: ROL PENDIENTE
                    Usuario nuevo = new Usuario(uid, nombre, email, "PENDIENTE");
                    FirebaseHelper.getDb().collection("usuarios").document(uid).set(nuevo)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Registro completado. Espera activación.", Toast.LENGTH_LONG).show();
                            finish();
                        });
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        });

        findViewById(R.id.tvVolverLogin).setOnClickListener(v -> finish());
    }
}
