package com.sebas.lineup;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PartidoActivity extends AppCompatActivity {

    private List<Jugador> enCampo;
    private List<Jugador> plantillaTotal;
    private int puntosLocal = 0, puntosVisitante = 0, cambiosRealizados = 0;
    private int timeoutsLocal = 0, timeoutsVisitante = 0;
    
    private Jugador[] originalesCambiados = new Jugador[6];
    private boolean[] posicionCerrada = new boolean[6];
    // Jugadores que ya han entrado y salido y están bloqueados permanentemente en el set
    private Set<String> jugadoresBloqueados = new HashSet<>();

    private String partidoId;
    private String nombreRival;
    private String nombreLocal;
    private int numeroSet;

    private TextView[] tvBalls = new TextView[6];
    private TextView[] tvNames = new TextView[6];
    private TextView[] tvRoles = new TextView[6];
    private TextView tvMarcadorLocal, tvMarcadorVisitante, tvContadorCambios;
    private android.widget.ImageView[] indicatorsLocal = new android.widget.ImageView[2];
    private android.widget.ImageView[] indicatorsVisit = new android.widget.ImageView[2];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_partido);

        List<Jugador> iniciales = (ArrayList<Jugador>) getIntent().getSerializableExtra("ALINEACION_INICIAL");
        plantillaTotal = (ArrayList<Jugador>) getIntent().getSerializableExtra("PLANTILLA_TOTAL");
        partidoId = getIntent().getStringExtra("PARTIDO_ID");
        nombreRival = getIntent().getStringExtra("NOMBRE_RIVAL");
        nombreLocal = getIntent().getStringExtra("NOMBRE_EQUIPO");
        numeroSet = getIntent().getIntExtra("NUMERO_SET", 1);
        
        enCampo = new ArrayList<>(iniciales);

        vincularUI();
        actualizarVistaCampo();

        TextView tvNombrePartido = findViewById(R.id.tvNombrePartido);
        if (nombreRival != null) {
            tvNombrePartido.setText("PARTIDO VS " + nombreRival);
        }

        // Marcador táctico (Los números son los botones)
        tvMarcadorLocal.setOnClickListener(v -> {
            puntosLocal++;
            tvMarcadorLocal.setText(String.valueOf(puntosLocal));
            verificarFinSet();
        });
        tvMarcadorVisitante.setOnClickListener(v -> {
            puntosVisitante++;
            tvMarcadorVisitante.setText(String.valueOf(puntosVisitante));
            verificarFinSet();
        });

        // Tiempos Muertos
        findViewById(R.id.layoutTiemposLocal).setOnClickListener(v -> gestionarTimeout(true));
        findViewById(R.id.layoutTiemposVisitante).setOnClickListener(v -> gestionarTimeout(false));

        findViewById(R.id.btnRotarContainer).setOnClickListener(v -> {
            // Animación solo del balón
            android.widget.ImageView ball = findViewById(R.id.imgBallRotar);
            ball.animate().rotationBy(360).setDuration(500).start();
            rotar();
        });

        findViewById(R.id.btnDeshacerRotar).setOnClickListener(v -> {
            // Animación de rotación inversa del balón
            android.widget.ImageView ball = findViewById(R.id.imgBallRotar);
            ball.animate().rotationBy(-360).setDuration(500).start();
            deshacerRotar();
        });

        for (int i = 0; i < 6; i++) {
            final int posIndex = i;
            findViewById(getSlotId(i)).setOnClickListener(v -> gestionarCambio(posIndex));
        }
    }

    private void vincularUI() {
        tvMarcadorLocal = findViewById(R.id.puntosLocal);
        tvMarcadorVisitante = findViewById(R.id.puntosVisitante);
        tvContadorCambios = findViewById(R.id.tvCambiosRestantes);

        indicatorsLocal[0] = findViewById(R.id.to_local_1);
        indicatorsLocal[1] = findViewById(R.id.to_local_2);
        indicatorsVisit[0] = findViewById(R.id.to_visit_1);
        indicatorsVisit[1] = findViewById(R.id.to_visit_2);

        tvBalls[0] = findViewById(R.id.ball1); tvNames[0] = findViewById(R.id.namePartido1); tvRoles[0] = findViewById(R.id.rolePartido1);
        tvBalls[1] = findViewById(R.id.ball2); tvNames[1] = findViewById(R.id.namePartido2); tvRoles[1] = findViewById(R.id.rolePartido2);
        tvBalls[2] = findViewById(R.id.ball3); tvNames[2] = findViewById(R.id.namePartido3); tvRoles[2] = findViewById(R.id.rolePartido3);
        tvBalls[3] = findViewById(R.id.ball4); tvNames[3] = findViewById(R.id.namePartido4); tvRoles[3] = findViewById(R.id.rolePartido4);
        tvBalls[4] = findViewById(R.id.ball5); tvNames[4] = findViewById(R.id.namePartido5); tvRoles[4] = findViewById(R.id.rolePartido5);
        tvBalls[5] = findViewById(R.id.ball6); tvNames[5] = findViewById(R.id.namePartido6); tvRoles[5] = findViewById(R.id.rolePartido6);
    }

    private void gestionarTimeout(boolean isLocal) {
        if (isLocal) {
            if (timeoutsLocal < 2) {
                indicatorsLocal[timeoutsLocal].setColorFilter(Color.parseColor("#FFD700")); // Dorado para indicar consumido/activo
                timeoutsLocal++;
            }
        } else {
            if (timeoutsVisitante < 2) {
                indicatorsVisit[timeoutsVisitante].setColorFilter(Color.parseColor("#FFD700"));
                timeoutsVisitante++;
            }
        }
    }

    private void actualizarVistaCampo() {
        for (int i = 0; i < 6; i++) {
            Jugador j = enCampo.get(i);
            tvBalls[i].setText(j.getDorsal());
            tvNames[i].setText(j.getNombre());
            if (j.getPosicion() != null && !j.getPosicion().isEmpty()) {
                tvRoles[i].setText("(" + j.getPosicion() + ")");
            } else {
                tvRoles[i].setText("");
            }

            if (posicionCerrada[i]) {
                tvBalls[i].setBackgroundResource(R.drawable.fondo_jugador_cerrado);
                tvBalls[i].setTextColor(Color.DKGRAY);
            } else if (originalesCambiados[i] != null) {
                tvBalls[i].setBackgroundResource(R.drawable.fondo_jugador_cambio);
                tvBalls[i].setTextColor(Color.parseColor("#2196F3"));
            } else {
                tvBalls[i].setBackgroundResource(R.drawable.fondo_dorsal);
                tvBalls[i].setTextColor(Color.parseColor("#6200EE"));
            }
        }
        tvContadorCambios.setText("Cambios Set: " + cambiosRealizados + " / 6");
    }

    private void rotar() {
        // 1. Capturar posiciones actuales antes de cambiar los datos
        float[][] coords = new float[6][2];
        for (int i = 0; i < 6; i++) {
            View slot = findViewById(getSlotId(i));
            coords[i][0] = slot.getX();
            coords[i][1] = slot.getY();
        }

        // 2. Rotación lógica de los datos
        Jugador tempJ = enCampo.get(0);
        Jugador tempOriginal = originalesCambiados[0];
        boolean tempCerrada = posicionCerrada[0];

        for (int i = 0; i < 5; i++) {
            enCampo.set(i, enCampo.get(i + 1));
            originalesCambiados[i] = originalesCambiados[i + 1];
            posicionCerrada[i] = posicionCerrada[i + 1];
        }
        enCampo.set(5, tempJ);
        originalesCambiados[5] = tempOriginal;
        posicionCerrada[5] = tempCerrada;

        // 3. Animación de traslación física
        // El de la pos 2 (índice 1) va a la pos 1 (índice 0), etc.
        // Pero como ya hemos cambiado los datos en 'enCampo', simplemente animamos
        // cada slot desde su posición de "origen" (donde debería estar el jugador que acaba de llegar)
        // a su posición real de destino.
        
        actualizarVistaCampo();

        for (int i = 0; i < 6; i++) {
            final View slot = findViewById(getSlotId(i));
            int origenIndex = (i + 1) % 6; // De dónde viene el jugador que ahora está en i
            
            float deltaX = coords[origenIndex][0] - coords[i][0];
            float deltaY = coords[origenIndex][1] - coords[i][1];

            slot.setTranslationX(deltaX);
            slot.setTranslationY(deltaY);

            slot.animate()
                .translationX(0)
                .translationY(0)
                .setDuration(500)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
        }
    }

    private void deshacerRotar() {
        // 1. Capturar posiciones actuales
        float[][] coords = new float[6][2];
        for (int i = 0; i < 6; i++) {
            View slot = findViewById(getSlotId(i));
            coords[i][0] = slot.getX();
            coords[i][1] = slot.getY();
        }

        // 2. Rotación lógica inversa (de 0 a 1, de 1 a 2...)
        Jugador tempJ = enCampo.get(5);
        Jugador tempOriginal = originalesCambiados[5];
        boolean tempCerrada = posicionCerrada[5];

        for (int i = 5; i > 0; i--) {
            enCampo.set(i, enCampo.get(i - 1));
            originalesCambiados[i] = originalesCambiados[i - 1];
            posicionCerrada[i] = posicionCerrada[i - 1];
        }
        enCampo.set(0, tempJ);
        originalesCambiados[0] = tempOriginal;
        posicionCerrada[0] = tempCerrada;

        // 3. Animación de traslación inversa
        actualizarVistaCampo();

        for (int i = 0; i < 6; i++) {
            final View slot = findViewById(getSlotId(i));
            int origenIndex = (i + 5) % 6; // De dónde viene el jugador en sentido inverso
            
            float deltaX = coords[origenIndex][0] - coords[i][0];
            float deltaY = coords[origenIndex][1] - coords[i][1];

            slot.setTranslationX(deltaX);
            slot.setTranslationY(deltaY);

            slot.animate()
                .translationX(0)
                .translationY(0)
                .setDuration(500)
                .setInterpolator(new android.view.animation.DecelerateInterpolator())
                .start();
        }
    }

    private void gestionarCambio(int index) {
        if (posicionCerrada[index]) {
            Toast.makeText(this, "Ciclo de cambios agotado para este jugador", Toast.LENGTH_SHORT).show();
            return;
        }

        Jugador actual = enCampo.get(index);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(android.R.layout.simple_list_item_1, null); // Placeholder para customizar

        if (originalesCambiados[index] != null) {
            // DESCAMEBIO (Vuelve el titular)
            Jugador titularOriginal = originalesCambiados[index];
            new AlertDialog.Builder(this)
                .setTitle("Descambio Reglamentario")
                .setMessage("Sale " + actual.getNombre() + " (↓ Rojo) y regresa " + titularOriginal.getNombre() + " (↑ Verde)")
                .setIcon(R.drawable.ic_sub_in)
                .setPositiveButton("Confirmar", (d, w) -> {
                    jugadoresBloqueados.add(actual.getNombre()); // El suplente ya no puede volver a entrar
                    jugadoresBloqueados.add(titularOriginal.getNombre()); // El titular ya no puede volver a salir
                    enCampo.set(index, titularOriginal);
                    originalesCambiados[index] = null;
                    posicionCerrada[index] = true;
                    cambiosRealizados++;
                    actualizarVistaCampo();
                })
                .setNegativeButton("Cancelar", null)
                .show();
        } else {
            // CAMBIO (Entra suplente)
            if (cambiosRealizados >= 6) {
                Toast.makeText(this, "Límite de 6 cambios alcanzado", Toast.LENGTH_SHORT).show();
                return;
            }
            ArrayList<Jugador> banquillo = getBanquilloFiltrado();
            if (banquillo.isEmpty()) {
                Toast.makeText(this, "No hay jugadores disponibles (bloqueados o en campo)", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] nombres = new String[banquillo.size()];
            for (int i = 0; i < banquillo.size(); i++) {
                Jugador b = banquillo.get(i);
                String item = "🟢 " + b.getDorsal() + " - " + b.getNombre();
                if (b.getPosicion() != null && !b.getPosicion().isEmpty()) {
                    item += " (" + b.getPosicion() + ")";
                }
                nombres[i] = item;
            }

            new AlertDialog.Builder(this)
                .setTitle("Sustitución: Sale " + actual.getNombre() + " (🔴)")
                .setIcon(R.drawable.ic_sub_out)
                .setItems(nombres, (d, which) -> {
                    Jugador entra = banquillo.get(which);
                    originalesCambiados[index] = actual;
                    enCampo.set(index, entra);
                    cambiosRealizados++;
                    actualizarVistaCampo();
                })
                .show();
        }
    }

    private ArrayList<Jugador> getBanquilloFiltrado() {
        ArrayList<Jugador> banquillo = new ArrayList<>();
        for (Jugador j : plantillaTotal) {
            boolean estaEnCampo = false;
            for (Jugador c : enCampo) {
                if (c.getNombre().equals(j.getNombre())) {
                    estaEnCampo = true;
                    break;
                }
            }
            // Solo añadir si NO está en campo Y NO está bloqueado por reglamento
            if (!estaEnCampo && !jugadoresBloqueados.contains(j.getNombre())) {
                banquillo.add(j);
            }
        }
        return banquillo;
    }

    private void verificarFinSet() {
        // Regla: Gana el que llega a 25 con diferencia de 2
        if ((puntosLocal >= 25 || puntosVisitante >= 25) && Math.abs(puntosLocal - puntosVisitante) >= 2) {
            String ganador = (puntosLocal > puntosVisitante) ? "LOCAL" : "VISITANTE";
            
            // Guardamos el resultado del set en Firestore
            SetResultado sr = new SetResultado(partidoId, numeroSet, puntosLocal, puntosVisitante);
            FirebaseHelper.getPartidosRef().document(partidoId).collection("sets").add(sr);

            new AlertDialog.Builder(this)
                .setTitle("SET FINALIZADO:")
                .setMessage("Ganador: " + (ganador.equals("LOCAL") ? "INFANTIL A" : nombreRival) + "\nMarcador: " + puntosLocal + " - " + puntosVisitante)
                .setCancelable(false)
                .setPositiveButton("Ver Resumen", (d, w) -> {
                    Intent intent = new Intent(this, ResumenPartidoActivity.class);
                    intent.putExtra("PARTIDO_ID", partidoId);
                    intent.putExtra("NOMBRE_RIVAL", nombreRival);
                    intent.putExtra("NOMBRE_EQUIPO", nombreLocal);
                    intent.putExtra("PLANTILLA_TOTAL", (ArrayList<Jugador>) plantillaTotal);
                    startActivity(intent);
                    finish();
                })
                .show();
        }
    }

    private int getSlotId(int i) {
        switch (i) {
            case 0: return R.id.slot1;
            case 1: return R.id.slot2;
            case 2: return R.id.slot3;
            case 3: return R.id.slot4;
            case 4: return R.id.slot5;
            case 5: return R.id.slot6;
            default: return -1;
        }
    }
}