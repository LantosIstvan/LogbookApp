package hu.nje.logbookapp.data.daos;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import hu.nje.logbookapp.data.entities.FlightLogs;

@Dao
public interface FlightLogsDao {
    @Insert
    long insert(FlightLogs log);

    @Delete
    void deleteSingle(FlightLogs log);

    // Legrégebbi elöl (ASC)
    @Query("SELECT * FROM flight_logs ORDER BY departure_date ASC, id ASC")
    LiveData<List<FlightLogs>> oldest();

    // Legújabb elöl (DESC)
    @Query("SELECT * FROM flight_logs ORDER BY departure_date DESC, id DESC")
    LiveData<List<FlightLogs>> latest();

    // Összes repült idő (percben)
    @Query("SELECT SUM((arrival_date - departure_date) / 60000) FROM flight_logs")
    LiveData<Long> totalMinutes();
}