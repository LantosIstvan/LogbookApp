package hu.nje.logbookapp.data;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import hu.nje.logbookapp.data.daos.AircraftDao;
import hu.nje.logbookapp.data.daos.FlightLogsDao;
import hu.nje.logbookapp.data.daos.ProfileDao;
import hu.nje.logbookapp.data.entities.Aircraft;
import hu.nje.logbookapp.data.entities.FlightLogs;
import hu.nje.logbookapp.data.entities.Profile;

@Database(
        entities = {
                Aircraft.class,
                FlightLogs.class,
                Profile.class
        },
        version = 1
)
public abstract class LogbookDatabase extends RoomDatabase {
    private static volatile LogbookDatabase INSTANCE;
    private static final ExecutorService DB_EXECUTOR = Executors.newSingleThreadExecutor();

    public abstract AircraftDao aircraftDao();
    public abstract FlightLogsDao flightLogsDao();
    public abstract ProfileDao profileDao();

    public static LogbookDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (LogbookDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    LogbookDatabase.class, "logbook_database")
                            .addCallback(new RoomDatabase.Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    DB_EXECUTOR.execute(() -> {
                                        LogbookDatabase database = getDatabase(context);
                                        DatabaseInitializer initializer = new DatabaseInitializer(database);
                                        initializer.populateDatabase();
                                    });
                                }
                            })
                            .allowMainThreadQueries() // Allow synchronous (main-thread) queries
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}