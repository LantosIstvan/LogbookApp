package hu.nje.logbookapp.data.daos;

import java.util.List;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import hu.nje.logbookapp.data.entities.Aircraft;

@Dao
public interface AircraftDao {
    @Query("SELECT * FROM Aircraft")
    LiveData<List<Aircraft>> getAll();

    // @Query("SELECT * FROM Aircraft WHERE registration = :registration LIMIT 1")
    // LiveData<Aircraft> getSingle(String registration);

    @Insert
    void insertSingle(Aircraft aircraft);

    // @Update
    // void updateSingle(Aircraft aircraft);

    @Delete
    void deleteSingle(Aircraft aircraft);
}