package com.sebas.lineup;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "partidos")
public class Partido {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private long fecha;
    private String equipoRival;

    public Partido(String equipoRival) {
        this.equipoRival = equipoRival;
        this.fecha = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public long getFecha() { return fecha; }
    public void setFecha(long fecha) { this.fecha = fecha; }

    public String getEquipoRival() { return equipoRival; }
    public void setEquipoRival(String equipoRival) { this.equipoRival = equipoRival; }
}