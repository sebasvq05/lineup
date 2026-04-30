package com.sebas.lineup;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface PartidoDao {
    @Insert
    long insertar(Partido partido);

    @Query("SELECT * FROM partidos ORDER BY fecha DESC")
    List<Partido> obtenerTodos();

    @Insert
    void insertarSet(SetResultado setResultado);

    @Query("SELECT * FROM sets WHERE partidoId = :partidoId ORDER BY numeroSet ASC")
    List<SetResultado> obtenerSetsDePartido(int partidoId);

    @Query("DELETE FROM partidos")
    void borrarTodo();

    @Query("DELETE FROM sets")
    void borrarTodosLosSets();
}