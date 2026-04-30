package com.sebas.lineup;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sets")
public class SetResultado {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int partidoId;
    private int numeroSet;
    private int puntosLocal;
    private int puntosVisitante;

    public SetResultado(int partidoId, int numeroSet, int puntosLocal, int puntosVisitante) {
        this.partidoId = partidoId;
        this.numeroSet = numeroSet;
        this.puntosLocal = puntosLocal;
        this.puntosVisitante = puntosVisitante;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPartidoId() { return partidoId; }
    public void setPartidoId(int partidoId) { this.partidoId = partidoId; }

    public int getNumeroSet() { return numeroSet; }
    public void setNumeroSet(int numeroSet) { this.numeroSet = numeroSet; }

    public int getPuntosLocal() { return puntosLocal; }
    public void setPuntosLocal(int puntosLocal) { this.puntosLocal = puntosLocal; }

    public int getPuntosVisitante() { return puntosVisitante; }
    public void setPuntosVisitante(int puntosVisitante) { this.puntosVisitante = puntosVisitante; }
}