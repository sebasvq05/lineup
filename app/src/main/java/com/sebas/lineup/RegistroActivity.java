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
        EditText etCodigo = findViewById(R.id.etCodigoRegistro);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);

        btnRegistrar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim().toUpperCase();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String codigo = etCodigo.getText().toString().trim().toUpperCase();

            if (nombre.isEmpty() || email.isEmpty() || pass.length() < 6) {
                Toast.makeText(this, "Completa todos los campos (Pass min 6 car.)", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!codigo.isEmpty()) {
                // El usuario ha puesto un código: Verificamos si existe el equipo
                FirebaseHelper.getEquiposRef().whereEqualTo("codigoInvitacion", codigo).get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (!querySnapshot.isEmpty()) {
                            // Código válido: Registrar como JUGADOR y asignar equipo
                            String equipoId = querySnapshot.getDocuments().get(0).getId();
                            crearUsuarioEnAuthYFirestore(email, pass, nombre, "JUGADOR", equipoId);
                        } else {
                            Toast.makeText(this, "Código de equipo no válido", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Error al verificar código", Toast.LENGTH_SHORT).show());
            } else {
                // Registro normal: Rol PENDIENTE para que el admin lo asigne
                crearUsuarioEnAuthYFirestore(email, pass, nombre, "PENDIENTE", "");
            }
        });

        findViewById(R.id.tvVolverLogin).setOnClickListener(v -> finish());
    }

    private void crearUsuarioEnAuthYFirestore(String email, String pass, String nombre, String rol, String equipoId) {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, pass)
            .addOnSuccessListener(authResult -> {
                String uid = authResult.getUser().getUid();
                Usuario nuevo = new Usuario(uid, nombre, email, rol);
                nuevo.setEquipoId(equipoId);
                
                FirebaseHelper.getDb().collection("usuarios").document(uid).set(nuevo)
                    .addOnSuccessListener(aVoid -> {
                        // SI ES JUGADOR CON EQUIPO, CREAMOS SU FICHA EN EL ROSTER AUTOMÁTICAMENTE
                        if (rol.equals("JUGADOR") && !equipoId.isEmpty()) {
                            com.google.firebase.firestore.DocumentReference ref = FirebaseHelper.getJugadoresRef().document();
                            
                            Jugador fichaJugador = new Jugador(nombre);
                            fichaJugador.setId(ref.getId()); // <--- ASIGNAMOS ID
                            fichaJugador.setEquipoId(equipoId);
                            fichaJugador.setUsuarioId(uid);
                            fichaJugador.setPosicion("Sin asignar");
                            fichaJugador.setDorsal("--");
                            
                            ref.set(fichaJugador);
                        }

                        if (rol.equals("PENDIENTE")) {
                            Toast.makeText(this, "Registro completado. Espera activación del Admin.", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "¡Bienvenido! Ya formas parte del equipo.", Toast.LENGTH_LONG).show();
                        }
                        finish();
                    });
            })
            .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
