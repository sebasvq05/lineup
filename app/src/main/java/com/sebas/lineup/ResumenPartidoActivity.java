package com.sebas.lineup;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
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

        findViewById(R.id.btnFinalizarPartido).setOnClickListener(v -> {
            // Cuando se finaliza el partido, guardamos el resultado global en el documento del partido
            FirebaseHelper.getPartidosRef().document(partidoId)
                    .update("setsLocal", setsLocal, "setsVisitante", setsVisitante, "finalizado", true)
                    .addOnSuccessListener(aVoid -> finish());
        });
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

                        // Creamos una fila para cada set
                        LinearLayout row = new LinearLayout(this);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER);
                        row.setPadding(0, 10, 0, 10);
                        
                        TextView tvPuntosL = new TextView(this);
                        tvPuntosL.setText(String.valueOf(sr.getPuntosLocal()));
                        tvPuntosL.setTextSize(24);
                        tvPuntosL.setGravity(Gravity.CENTER);
                        tvPuntosL.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
                        
                        TextView tvGuion = new TextView(this);
                        tvGuion.setText("—");
                        tvGuion.setTextSize(20);
                        tvGuion.setPadding(16, 0, 16, 0);
                        
                        TextView tvPuntosV = new TextView(this);
                        tvPuntosV.setText(String.valueOf(sr.getPuntosVisitante()));
                        tvPuntosV.setTextSize(24);
                        tvPuntosV.setGravity(Gravity.CENTER);
                        tvPuntosV.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

                        row.addView(tvPuntosL);
                        row.addView(tvGuion);
                        row.addView(tvPuntosV);
                        
                        contenedor.addView(row);
                    }
                    
                    proximoNumeroSet = maxSet + 1;
                    ((Button) findViewById(R.id.btnProximoSet)).setText("CREAR ALINEACIÓN SET " + proximoNumeroSet);
                    ((TextView) findViewById(R.id.tvSetsGlobal)).setText("SETS: " + setsLocal + " — " + setsVisitante);

                    // Lógica para mostrar/ocultar botones
                    Button btnFinalizar = findViewById(R.id.btnFinalizarPartido);
                    Button btnProximo = findViewById(R.id.btnProximoSet);

                    if (setsLocal >= 3 || setsVisitante >= 3) {
                        // El partido ha terminado oficialmente (al mejor de 5)
                        btnProximo.setVisibility(View.GONE);
                        btnFinalizar.setVisibility(View.VISIBLE);
                    } else {
                        // El partido sigue
                        btnProximo.setVisibility(View.VISIBLE);
                        // Ocultamos "Finalizar" para obligar a que se llegue a 3 sets (o si prefieres dejarlo por si acaso)
                        btnFinalizar.setVisibility(View.GONE);
                    }
                });
    }
}
