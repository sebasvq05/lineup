package com.sebas.lineup;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AlineacionActivity extends AppCompatActivity {

    private ArrayList<Jugador> jugadoresDisponibles;
    // Mapa para saber qué jugador está en qué posición (ID de la vista -> Jugador)
    private Map<Integer, Jugador> asignaciones = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alineacion);

        jugadoresDisponibles = (ArrayList<Jugador>) getIntent().getSerializableExtra("LISTA_JUGADORES");

        ImageView btnBack = findViewById(R.id.btnBackAlineacion);
        btnBack.setOnClickListener(v -> finish());

        // Configuramos los clics en los contenedores de posición
        setupPosition(R.id.click1, R.id.pos1, R.id.name1);
        setupPosition(R.id.click2, R.id.pos2, R.id.name2);
        setupPosition(R.id.click3, R.id.pos3, R.id.name3);
        setupPosition(R.id.click4, R.id.pos4, R.id.name4);
        setupPosition(R.id.click5, R.id.pos5, R.id.name5);
        setupPosition(R.id.click6, R.id.pos6, R.id.name6);

        findViewById(R.id.btnGuardarAlineacion).setOnClickListener(v -> {
            if (asignaciones.size() < 6) {
                Toast.makeText(this, "Completa las 6 posiciones antes de guardar", Toast.LENGTH_SHORT).show();
            } else {
                // Convertimos el mapa en una lista para devolverla
                ArrayList<Jugador> alineacionFinal = new ArrayList<>(asignaciones.values());
                
                Intent resultIntent = new Intent();
                resultIntent.putExtra("ALINEACION_FINAL", alineacionFinal);
                setResult(RESULT_OK, resultIntent);

                Toast.makeText(this, "Formación guardada correctamente", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void setupPosition(int layoutId, int posId, int nameId) {
        LinearLayout layout = findViewById(layoutId);
        TextView tvPos = findViewById(posId);
        TextView tvName = findViewById(nameId);

        layout.setOnClickListener(v -> {
            mostrarDialogoSeleccion(layoutId, tvPos, tvName);
        });
    }

    private void mostrarDialogoSeleccion(int layoutId, TextView tvPos, TextView tvName) {
        if (jugadoresDisponibles == null || jugadoresDisponibles.isEmpty()) {
            Toast.makeText(this, "No hay jugadores en la plantilla", Toast.LENGTH_SHORT).show();
            return;
        }

        // Filtrar jugadores que NO estén ya asignados a OTRA posición
        ArrayList<Jugador> filtrados = new ArrayList<>();
        for (Jugador j : jugadoresDisponibles) {
            boolean yaAsignado = false;
            for (Map.Entry<Integer, Jugador> entry : asignaciones.entrySet()) {
                // Si el jugador está en el mapa Y no es el que estamos editando en esta posición específica
                if (entry.getValue().getNombre().equals(j.getNombre()) && entry.getKey() != layoutId) {
                    yaAsignado = true;
                    break;
                }
            }
            if (!yaAsignado) {
                filtrados.add(j);
            }
        }

        String[] nombres = new String[filtrados.size() + 1];
        for (int i = 0; i < filtrados.size(); i++) {
            nombres[i] = filtrados.get(i).getDorsal() + " - " + filtrados.get(i).getNombre();
        }
        nombres[filtrados.size()] = "Vaciar posición";

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Posicionar Jugador");
        builder.setItems(nombres, (dialog, which) -> {
            if (which == filtrados.size()) {
                // Opción Vaciar
                asignaciones.remove(layoutId);
                tvPos.setBackgroundResource(R.drawable.fondo_posicion_vacia);
                tvPos.setText(getPosNumber(layoutId));
                tvPos.setTextColor(Color.WHITE);
                tvName.setText("");
            } else {
                // Opción Seleccionar
                Jugador seleccionado = filtrados.get(which);
                asignaciones.put(layoutId, seleccionado);
                
                tvPos.setBackgroundResource(R.drawable.fondo_dorsal);
                tvPos.setText(seleccionado.getDorsal());
                tvPos.setTextColor(Color.parseColor("#6200EE"));
                tvName.setText(seleccionado.getNombre());
            }
        });
        builder.show();
    }

    private String getPosNumber(int layoutId) {
        if (layoutId == R.id.click1) return "1";
        if (layoutId == R.id.click2) return "2";
        if (layoutId == R.id.click3) return "3";
        if (layoutId == R.id.click4) return "4";
        if (layoutId == R.id.click5) return "5";
        if (layoutId == R.id.click6) return "6";
        return "";
    }
}