package com.sebas.lineup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MisEquiposActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_equipos);

        ImageView btnBack = findViewById(R.id.btnBackEquipos);
        btnBack.setOnClickListener(v -> {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        LinearLayout contenedor = findViewById(R.id.contenedorEquipos);

        String currentUserId = com.google.firebase.auth.FirebaseAuth.getInstance().getUid();

        if (currentUserId == null) {
            finish();
            return;
        }

        // 1. Confirmación de sesión (Debug)
        FirebaseHelper.getDb().collection("usuarios").document(currentUserId).get().addOnSuccessListener(docUser -> {
            if (docUser.exists()) {
                String nombre = docUser.getString("nombre");
                Toast.makeText(this, "Entrenador: " + nombre, Toast.LENGTH_SHORT).show();
            }
        });

        // 2. Cargamos solo los equipos asignados a este entrenador
        FirebaseHelper.getEquiposPorEntrenador(currentUserId).addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error al cargar tus equipos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (value != null) {
                contenedor.removeAllViews();
                for (QueryDocumentSnapshot doc : value) {
                    Equipo equipo = doc.toObject(Equipo.class);
                    
                    // 3. SEGURO EXTRA: Solo mostrar si el ID coincide realmente (evita ruidos de caché)
                    if (equipo.getEntrenadorId() == null || !equipo.getEntrenadorId().equals(currentUserId)) {
                        continue; 
                    }

                    equipo.setId(doc.getId());

                    TextView tv = new TextView(this);
                    tv.setText(equipo.getNombre());
                    tv.setTextSize(18);
                    tv.setPadding(30, 40, 30, 40);
                    tv.setBackgroundResource(R.drawable.selector_jugador);
                    tv.setClickable(true);
                    tv.setFocusable(true);

                    tv.setOnClickListener(v -> {
                        Intent intent = new Intent(MisEquiposActivity.this, EntrenadorActivity.class);
                        intent.putExtra("NOMBRE_EQUIPO", equipo.getNombre());
                        intent.putExtra("EQUIPO_ID", equipo.getId());
                        startActivity(intent);
                    });

                    contenedor.addView(tv);
                }
            }
        });
    }
}
