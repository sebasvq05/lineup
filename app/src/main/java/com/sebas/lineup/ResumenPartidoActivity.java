package com.sebas.lineup;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ResumenPartidoActivity extends AppCompatActivity {

    private String partidoId;
    private String nombreRival;
    private String nombreLocal;
    private ArrayList<Jugador> plantillaTotal;
    private int proximoNumeroSet = 1;
    private int setsLocal = 0;
    private int setsVisitante = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumen_partido);

        partidoId = getIntent().getStringExtra("PARTIDO_ID");
        nombreRival = getIntent().getStringExtra("NOMBRE_RIVAL");
        nombreLocal = getIntent().getStringExtra("NOMBRE_EQUIPO");
        plantillaTotal = (ArrayList<Jugador>) getIntent().getSerializableExtra("PLANTILLA_TOTAL");

        ((TextView) findViewById(R.id.tvNombreRival)).setText(nombreRival);
        if (nombreLocal != null) {
            ((TextView) findViewById(R.id.tvNombreLocal)).setText(nombreLocal);
        }

        cargarSetsDesdeFirestore();

        findViewById(R.id.btnProximoSet).setOnClickListener(v -> {
            Intent intent = new Intent(this, AlineacionActivity.class);
            intent.putExtra("LISTA_JUGADORES", plantillaTotal);
            intent.putExtra("PARTIDO_ID", partidoId);
            intent.putExtra("NOMBRE_RIVAL", nombreRival);
            intent.putExtra("NOMBRE_EQUIPO", nombreLocal);
            intent.putExtra("NUMERO_SET", proximoNumeroSet);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnFinalizarPartido).setOnClickListener(v -> finish());
    }

    private void cargarSetsDesdeFirestore() {
        FirebaseHelper.getPartidosRef().document(partidoId).collection("sets")
                .orderBy("numeroSet")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    LinearLayout contenedor = findViewById(R.id.contenedorSets);
                    contenedor.removeAllViews();
                    
                    setsLocal = 0;
                    setsVisitante = 0;
                    int maxSet = 0;

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        SetResultado sr = doc.toObject(SetResultado.class);
                        if (sr.getNumeroSet() > maxSet) maxSet = sr.getNumeroSet();
                        
                        if (sr.getPuntosLocal() > sr.getPuntosVisitante()) setsLocal++;
                        else if (sr.getPuntosVisitante() > sr.getPuntosLocal()) setsVisitante++;

                        TextView tvSet = new TextView(this);
                        tvSet.setText(sr.getPuntosLocal() + " — " + sr.getPuntosVisitante());
                        tvSet.setTextSize(24);
                        tvSet.setGravity(Gravity.CENTER);
                        tvSet.setPadding(0, 10, 0, 10);
                        contenedor.addView(tvSet);
                    }
                    
                    proximoNumeroSet = maxSet + 1;
                    ((Button) findViewById(R.id.btnProximoSet)).setText("PREPARAR SET " + proximoNumeroSet);
                    ((TextView) findViewById(R.id.tvSetsGlobal)).setText("sets: " + setsLocal + " — " + setsVisitante);
                });
    }
}
