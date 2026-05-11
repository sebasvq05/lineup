package com.sebas.lineup;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "partidos")
public class Partido implements Serializable {
    @PrimaryKey
    @NonNull
    private String id = "";
    private long fecha;
    private String equipoRival;
    private String equipoId; // El equipo local (nuestro equipo)

    public Partido() {}

    public Partido(String equipoRival, String equipoId) {
        this.equipoRival = equipoRival;
        this.equipoId = equipoId;
        this.fecha = System.currentTimeMillis();
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public long getFecha() { return fecha; }
    public void setFecha(long fecha) { this.fecha = fecha; }

    public String getEquipoRival() { return equipoRival; }
    public void setEquipoRival(String equipoRival) { this.equipoRival = equipoRival; }

    public String getEquipoId() { return equipoId; }
    public void setEquipoId(String equipoId) { this.equipoId = equipoId; }
}
