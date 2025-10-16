package hu.nje.logbookapp.data.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName ="aircraft")
public class Aircraft {
    @PrimaryKey
    @NonNull
    private final String registration;

    @NonNull
    private String model;

    @NonNull
    @ColumnInfo(name = "type")
    private String type;

    public Aircraft(@NonNull String registration, @NonNull String model, @NonNull String type) {
        this.registration = registration;
        this.model = model;
        this.type = type;
    }

    // Getter methods
    // Setter methods (csak a módosítható mezőkhöz, a gép lajstroma nem átírható)

    @NonNull
    public String getRegistration() { return registration; }

    @NonNull
    public String getModel() { return model; }
    public void setModel(@NonNull String model) { this.model = model; }

    @NonNull
    public String getType() { return type; }
    public void setType(@NonNull String type) { this.type = type; }
}