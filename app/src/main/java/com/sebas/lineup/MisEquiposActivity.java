package com.sebas.lineup;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import androidx.appcompat.app.AppCompatActivity;

public class MisEquiposActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_equipos);

        ImageView btnBack = findViewById(R.id.btnBackEquipos);
        btnBack.setOnClickListener(v -> finish());

        LinearLayout contenedor = findViewById(R.id.contenedorEquipos);
        AppDatabase db = AppDatabase.getInstancia(this);

        // Obtener equipos de la base de datos
        List<Equipo> equipos = db.equipoDao().obtenerTodos();

        for (Equipo equipo : equipos) {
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
}