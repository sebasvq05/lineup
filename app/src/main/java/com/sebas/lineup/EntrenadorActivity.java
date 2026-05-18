package com.sebas.lineup;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class EntrenadorActivity extends AppCompatActivity {

    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    private ArrayList<Jugador> alineacionTitular = new ArrayList<>();
    private final ArrayList<String> historialSets = new ArrayList<>();
    private LinearLayout contenedorJugadores;
    private TextView textoSinJugadores;
    private TextView tvResumenSets;
    private TextView lblCodigo;
    private TextView lblStaff;
    private View cardResumenPartido;
    private String currentPartidoId = "";
    private String currentEquipoId = "";

    private final ActivityResultLauncher<Intent> alineacionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    @SuppressWarnings("unchecked")
                    ArrayList<Jugador> resultList = (ArrayList<Jugador>) result.getData().getSerializableExtra("ALINEACION_FINAL");
                    if (resultList != null) {
                        alineacionTitular = resultList;
                        Toast.makeText(this, "Alineación guardada", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> partidoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    int puntosL = result.getData().getIntExtra("PUNTOS_LOCAL", 0);
                    int puntosV = result.getData().getIntExtra("PUNTOS_VISITANTE", 0);
                    
                    if (currentPartidoId.isEmpty()) {
                        Partido p = new Partido("Rival Desconocido", currentEquipoId);
                        currentPartidoId = FirebaseHelper.getPartidosRef().document().getId();
                        p.setId(currentPartidoId);
                        FirebaseHelper.getPartidosRef().document(currentPartidoId).set(p);
                    }
                    
                    SetResultado sr = new SetResultado(currentPartidoId, historialSets.size() + 1, puntosL, puntosV);
                    FirebaseHelper.getPartidosRef().document(currentPartidoId).collection("sets").add(sr);
                    
                    alineacionTitular.clear();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_entrenador);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        contenedorJugadores = findViewById(R.id.cajaJugadores);
        textoSinJugadores = findViewById(R.id.textoSinJugadores);
        tvResumenSets = findViewById(R.id.tvResumenSets);
        cardResumenPartido = findViewById(R.id.cardResumenPartido);
        lblCodigo = findViewById(R.id.lblCodigo);
        lblStaff = findViewById(R.id.lblStaff);
        TextView titulo = findViewById(R.id.tituloEntrenador);

        cardResumenPartido.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("¿Finalizar partido?")
                .setMessage("Se cerrará el partido actual.")
                .setPositiveButton("Finalizar", (d, w) -> {
                    currentPartidoId = "";
                    historialSets.clear();
                    actualizarResumenPartido();
                })
                .setNegativeButton("Cancelar", null)
                .show();
            return true;
        });

        String nombreEquipo = getIntent().getStringExtra("NOMBRE_EQUIPO");
        currentEquipoId = getIntent().getStringExtra("EQUIPO_ID");
        if (nombreEquipo != null) {
            titulo.setText(nombreEquipo);
        }

        cargarJugadoresDesdeFirestore();
        cargarHistorialDesdeDB();

        findViewById(R.id.btnPasarAsistencia).setOnClickListener(v -> {
            Intent intent = new Intent(this, AsistenciaActivity.class);
            intent.putExtra("EQUIPO_ID", currentEquipoId);
            startActivity(intent);
        });

        findViewById(R.id.btnAjustesEquipo).setOnClickListener(v -> 
            Toast.makeText(this, "Próximamente", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btnCrearAlineacion).setOnClickListener(v -> {
            if (jugadores.size() < 6) {
                Toast.makeText(this, "Necesitas al menos 6 jugadores en el equipo", Toast.LENGTH_LONG).show();
            } else {
                mostrarDialogoRival(nombreEquipo);
            }
        });

        findViewById(R.id.btnModoPartido).setOnClickListener(v -> {
            Intent intent = new Intent(this, HistorialPartidosActivity.class);
            intent.putExtra("EQUIPO_ID", currentEquipoId);
            startActivity(intent);
        });

        actualizarResumenPartido();
    }

    private void mostrarDialogoRival(String nombreLocal) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("NUEVO PARTIDO");
        
        final EditText input = new EditText(this);
        input.setHint("Nombre del Club Rival");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(60, 20, 60, 0);
        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("CONTINUAR", (dialog, which) -> {
            String rival = input.getText().toString().trim().toUpperCase();
            if (rival.isEmpty()) rival = "RIVAL DESCONOCIDO";
            
            // Creamos el partido en Firestore inmediatamente para tener el ID
            com.google.firebase.firestore.DocumentReference ref = FirebaseHelper.getPartidosRef().document();
            Partido p = new Partido(rival, currentEquipoId);
            p.setId(ref.getId());
            ref.set(p);

            // Vamos a la pantalla de alineación para el SET 1
            Intent intent = new Intent(this, AlineacionActivity.class);
            intent.putExtra("LISTA_JUGADORES", jugadores);
            intent.putExtra("PARTIDO_ID", p.getId());
            intent.putExtra("NOMBRE_RIVAL", rival);
            intent.putExtra("NOMBRE_EQUIPO", nombreLocal);
            intent.putExtra("NUMERO_SET", 1);
            alineacionLauncher.launch(intent);
        });
        builder.setNegativeButton("CANCELAR", null);
        builder.show();
    }

    private void actualizarResumenPartido() {
        if (historialSets.isEmpty()) {
            cardResumenPartido.setVisibility(View.GONE);
        } else {
            cardResumenPartido.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            int setsL = 0;
            int setsV = 0;

            for (String setInfo : historialSets) {
                sb.append(setInfo).append("\n");
                try {
                    String scores = setInfo.split(": ")[1];
                    int pL = Integer.parseInt(scores.split(" - ")[0]);
                    int pV = Integer.parseInt(scores.split(" - ")[1]);
                    if (pL > pV) setsL++; else if (pV > pL) setsV++;
                } catch (Exception ignored) {}
            }
            sb.append("\nTOTAL: ").append(setsL).append(" - ").append(setsV);
            tvResumenSets.setText(sb.toString());
        }
    }

    private void mostrarDialogoJugador(Jugador j) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ficha del Jugador");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        TextView tvNom = new TextView(this);
        tvNom.setText(String.format("Jugador: %s", j.getNombre()));
        tvNom.setTextSize(18);
        tvNom.setTypeface(null, Typeface.BOLD);
        tvNom.setPadding(0, 0, 0, 30);

        EditText inputDorsal = new EditText(this);
        inputDorsal.setHint("Dorsal");
        inputDorsal.setInputType(InputType.TYPE_CLASS_NUMBER);
        // Si el dorsal es "--", lo mostramos vacío para facilitar la edición
        String dorsalActual = j.getDorsal();
        inputDorsal.setText(dorsalActual.equals("--") ? "" : dorsalActual);

        Spinner spinnerPos = new Spinner(this);
        String[] posiciones = {"Selecciona Posición", "Receptor", "Central", "Opuesto", "Libero", "Colocador"};
        spinnerPos.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, posiciones));
        
        for (int i = 0; i < posiciones.length; i++) {
            if (posiciones[i].equals(j.getPosicion())) {
                spinnerPos.setSelection(i);
                break;
            }
        }

        layout.addView(tvNom);
        layout.addView(new AppCompatTextView(this) {{ setText(R.string.dorsal); }});
        layout.addView(inputDorsal);
        layout.addView(new AppCompatTextView(this) {{ setText(R.string.posicion); }});
        layout.addView(spinnerPos);

        CheckBox cbCap = new CheckBox(this);
        cbCap.setText("Capitán");
        cbCap.setChecked(j.isCapitan());
        layout.addView(cbCap);

        builder.setView(layout);
        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String dorsal = inputDorsal.getText().toString().trim();
            String pos = spinnerPos.getSelectedItem().toString();
            
            if (dorsal.isEmpty() || spinnerPos.getSelectedItemPosition() == 0) return;

            // CONTROL DE DORSAL DUPLICADO
            for (Jugador jug : jugadores) {
                if (jug.getDorsal().equals(dorsal) && !jug.getId().equals(j.getId())) {
                    Toast.makeText(this, "Ya existe un número: " + dorsal, Toast.LENGTH_LONG).show();
                    return;
                }
            }

            if (cbCap.isChecked()) {
                for (Jugador jug : jugadores) {
                    if (jug.isCapitan() && !jug.getId().equals(j.getId())) {
                        jug.setCapitan(false);
                        FirebaseHelper.getJugadoresRef().document(jug.getId()).update("capitan", false);
                    }
                }
            }
            
            j.setDorsal(dorsal);
            j.setPosicion(pos);
            j.setCapitan(cbCap.isChecked());
            FirebaseHelper.getJugadoresRef().document(j.getId()).set(j);
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarOpciones(int index) {
        Jugador j = jugadores.get(index);
        String[] ops = {"Editar", "Eliminar", "Hacer Capitán"};
        new AlertDialog.Builder(this).setTitle(j.getNombre()).setItems(ops, (dialog, which) -> {
            if (which == 0) mostrarDialogoJugador(j);
            else if (which == 1) FirebaseHelper.getJugadoresRef().document(j.getId()).delete();
            else {
                for (Jugador jug : jugadores) {
                    if (jug.isCapitan()) FirebaseHelper.getJugadoresRef().document(jug.getId()).update("capitan", false);
                }
                FirebaseHelper.getJugadoresRef().document(j.getId()).update("capitan", true);
            }
        }).show();
    }

    private void cargarHistorialDesdeDB() {
        if (currentPartidoId.isEmpty()) return;
        FirebaseHelper.getPartidosRef().document(currentPartidoId).collection("sets")
            .orderBy("numeroSet")
            .addSnapshotListener((value, error) -> {
                if (value != null) {
                    historialSets.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot s : value) {
                        SetResultado set = s.toObject(SetResultado.class);
                        historialSets.add("SET " + set.getNumeroSet() + ": " + set.getPuntosLocal() + " - " + set.getPuntosVisitante());
                    }
                    actualizarResumenPartido();
                }
            });
    }

    private void cargarJugadoresDesdeFirestore() {
        if (currentEquipoId == null || currentEquipoId.isEmpty()) return;

        FirebaseHelper.getEquiposRef().document(currentEquipoId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String cod = doc.getString("codigoInvitacion");
                if (lblCodigo != null) lblCodigo.setText(String.format("COD: %s", cod != null ? cod : "---"));

                String coach = doc.getString("entrenadorNombre");
                if (coach != null && !coach.isEmpty()) {
                    if (lblStaff != null) lblStaff.setText(String.format("ENTRENADOR: %s", coach));
                } else {
                    String entId = doc.getString("entrenadorId");
                    if (entId != null && !entId.isEmpty()) {
                        FirebaseHelper.getDb().collection("usuarios").document(entId).get().addOnSuccessListener(uDoc -> {
                            String name = uDoc.getString("nombre");
                            if (lblStaff != null && name != null) {
                                lblStaff.setText(String.format("ENTRENADOR: %s", name));
                                FirebaseHelper.getEquiposRef().document(currentEquipoId).update("entrenadorNombre", name);
                            }
                        });
                    }
                }
            }
        });

        FirebaseHelper.getJugadoresPorEquipo(currentEquipoId).addSnapshotListener((value, error) -> {
            if (value != null) {
                jugadores.clear();
                for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {
                    Jugador j = doc.toObject(Jugador.class);
                    j.setId(doc.getId());
                    jugadores.add(j);
                }
                actualizarListaJugadores();
            }
        });
    }

    private void actualizarListaJugadores() {
        TextView tvCont = findViewById(R.id.contadorJugadores);
        if (tvCont != null) tvCont.setText(getString(R.string.jugadores_contador, jugadores.size()));

        jugadores.sort((j1, j2) -> {
            if (j1.isCapitan()) return -1;
            if (j2.isCapitan()) return 1;
            try {
                return Integer.compare(Integer.parseInt(j1.getDorsal()), Integer.parseInt(j2.getDorsal()));
            } catch (Exception e) { return j1.getDorsal().compareTo(j2.getDorsal()); }
        });

        contenedorJugadores.removeAllViews();
        if (jugadores.isEmpty()) {
            textoSinJugadores.setVisibility(View.VISIBLE);
            contenedorJugadores.addView(textoSinJugadores);
        } else {
            textoSinJugadores.setVisibility(View.GONE);
            for (int i = 0; i < jugadores.size(); i++) {
                setupJugadorView(jugadores.get(i), i);
            }
        }
    }

    private void setupJugadorView(Jugador j, int index) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setPadding(20, 24, 20, 24);
        row.setBackgroundResource(R.drawable.selector_jugador);
        row.setOnClickListener(v -> mostrarOpciones(index));

        TextView tvDorsal = new TextView(this);
        tvDorsal.setText(j.getDorsal());
        tvDorsal.setTextSize(14);
        tvDorsal.setTextColor(Color.parseColor("#6200EE"));
        tvDorsal.setGravity(android.view.Gravity.CENTER);
        tvDorsal.setTypeface(null, Typeface.BOLD);
        tvDorsal.setBackgroundResource(R.drawable.fondo_dorsal);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(80, 80);
        lp.setMargins(0, 0, 24, 0);
        tvDorsal.setLayoutParams(lp);

        TextView tvNom = new TextView(this);
        tvNom.setText(j.isCapitan() ? String.format("%s (C)", j.getNombre()) : j.getNombre());
        tvNom.setTextSize(16);
        tvNom.setTextColor(Color.BLACK);
        tvNom.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView tvPos = new TextView(this);
        tvPos.setText(j.getPosicion());
        tvPos.setTextSize(13);
        tvPos.setTextColor(Color.GRAY);

        row.addView(tvDorsal);
        row.addView(tvNom);
        row.addView(tvPos);
        contenedorJugadores.addView(row);
    }
}
