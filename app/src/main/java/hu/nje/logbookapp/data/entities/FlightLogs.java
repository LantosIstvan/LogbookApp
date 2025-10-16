package hu.nje.logbookapp.data.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "flight_logs",
        foreignKeys = @ForeignKey(
                entity = Aircraft.class,
                parentColumns = "registration",
                childColumns = "aircraft_registration",
                onDelete = ForeignKey.RESTRICT
        ),
        indices = {
                @Index("aircraft_registration"),
                @Index("departure_date")
        }
)
public class FlightLogs {
    @PrimaryKey(autoGenerate = true)
    private final int id;

    @NonNull
    @ColumnInfo(name = "aircraft_registration")
    private String aircraftRegistration;

    private String ato;

    @NonNull
    @ColumnInfo(name = "departure_date")
    private long departureDate;

    @ColumnInfo(name = "arrival_date")
    private long arrivalDate;

    @NonNull
    @ColumnInfo(name = "departure_airport")
    private String departureAirport;

    @ColumnInfo(name = "arrival_airport")
    private String arrivalAirport;

    @ColumnInfo(name = "launch_method")
    private String launchMethod;

    @ColumnInfo(name = "trainer_pilot_name")
    private String trainerPilotName;

    public FlightLogs(
            int id,
            @NonNull String aircraftRegistration,
            String ato,
            @NonNull long departureDate,
            long arrivalDate,
            @NonNull String departureAirport,
            String arrivalAirport,
            String launchMethod,
            String trainerPilotName
    ) {
        this.id = id;
        this.aircraftRegistration = aircraftRegistration;
        this.ato = ato;
        this.departureDate = departureDate;
        this.arrivalDate = arrivalDate;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.launchMethod = launchMethod;
        this.trainerPilotName = trainerPilotName;
    }

    // Getter methods
    // Setter methods (csak a módosítható mezőkhöz)

    public int getId() {
        return id;
    }

    @NonNull
    public String getAircraftRegistration() {
        return aircraftRegistration;
    }
    public void setAircraftRegistration(@NonNull String aircraftRegistration) { this.aircraftRegistration = aircraftRegistration; }

    public String getAto() {
        return ato;
    }
    public void setAto(String ato) {
        this.ato = ato;
    }

    @NonNull
    public long getDepartureDate() {
        return departureDate;
    }
    public void setDepartureDate(@NonNull long departureDate) { this.departureDate = departureDate; }

    public long getArrivalDate() {
        return arrivalDate;
    }
    public void setArrivalDate(long arrivalDate) {
        this.arrivalDate = arrivalDate;
    }

    @NonNull
    public String getDepartureAirport() {
        return departureAirport;
    }
    public void setDepartureAirport(@NonNull String departureAirport) { this.departureAirport = departureAirport; }

    public String getArrivalAirport() {
        return arrivalAirport;
    }
    public void setArrivalAirport(String arrivalAirport) {
        this.arrivalAirport = arrivalAirport;
    }

    public String getLaunchMethod() {
        return launchMethod;
    }
    public void setLaunchMethod(String launchMethod) {
        this.launchMethod = launchMethod;
    }

    public String getTrainerPilotName() {
        return trainerPilotName;
    }
    public void setTrainerPilotName(String trainerPilotName) { this.trainerPilotName = trainerPilotName; }
}