package com.sebas.lineup;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Asistencia implements Serializable {
    private String id;
    private String equipoId;
    private String fecha;
    private long timestamp;
    private List<String> asistentes; // Lista de IDs de jugadores que asistieron

    public Asistencia() {
        this.asistentes = new ArrayList<>();
    }

    public Asistencia(String equipoId, String fecha) {
        this.equipoId = equipoId;
        this.fecha = fecha;
        this.timestamp = System.currentTimeMillis();
        this.asistentes = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getEquipoId() { return equipoId; }
    public void setEquipoId(String equipoId) { this.equipoId = equipoId; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public List<String> getAsistentes() { return asistentes; }
    public void setAsistentes(List<String> asistentes) { this.asistentes = asistentes; }
}
