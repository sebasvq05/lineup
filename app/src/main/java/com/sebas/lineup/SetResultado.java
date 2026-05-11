package com.sebas.lineup;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "sets")
public class SetResultado implements Serializable {
    @PrimaryKey
    @NonNull
    private String id = "";
    private String partidoId;
    private int numeroSet;
    private int puntosLocal;
    private int puntosVisitante;

    public SetResultado() {}

    public SetResultado(String partidoId, int numeroSet, int puntosLocal, int puntosVisitante) {
        this.partidoId = partidoId;
        this.numeroSet = numeroSet;
        this.puntosLocal = puntosLocal;
        this.puntosVisitante = puntosVisitante;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getPartidoId() { return partidoId; }
    public void setPartidoId(String partidoId) { this.partidoId = partidoId; }

    public int getNumeroSet() { return numeroSet; }
    public void setNumeroSet(int numeroSet) { this.numeroSet = numeroSet; }

    public int getPuntosLocal() { return puntosLocal; }
    public void setPuntosLocal(int puntosLocal) { this.puntosLocal = puntosLocal; }

    public int getPuntosVisitante() { return puntosVisitante; }
    public void setPuntosVisitante(int puntosVisitante) { this.puntosVisitante = puntosVisitante; }
}
