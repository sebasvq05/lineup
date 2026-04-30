package com.sebas.lineup;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Jugador.class, Partido.class, SetResultado.class, Equipo.class, Entrenador.class}, version = 5)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instancia;

    public abstract JugadorDao jugadorDao();
    public abstract PartidoDao partidoDao();
    public abstract EquipoDao equipoDao();
    public abstract EntrenadorDao entrenadorDao();

    public static synchronized AppDatabase getInstancia(Context context) {
        if (instancia == null) {
            instancia = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "lineup_db")
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instancia;
    }
}