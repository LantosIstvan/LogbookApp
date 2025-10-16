package hu.nje.logbookapp.data;

import hu.nje.logbookapp.data.entities.Aircraft;
import hu.nje.logbookapp.data.entities.FlightLogs;
import hu.nje.logbookapp.data.entities.Profile;

public class DatabaseInitializer {
    private final LogbookDatabase database;

    public DatabaseInitializer(LogbookDatabase database) {
        this.database = database;
    }

    private final long now = System.currentTimeMillis();

    public void populateDatabase() {
        insertProfile();
        insertAircraft();
        insertFlightLogs();
    }

    private void insertProfile() {
        database.profileDao().ensureProfileExists();
        database.profileDao().upsertProfile(new Profile(
                0,
                "Teszt",
                "Elek",
                (now - 36L * 365 * 24 * 60 * 60 * 1000L), // -36 év
                "6078 Jakabszállás, Reptéri út 1.",
                "+36201231234",
                "teszt.elek@domain.com",
                ""
        ));
    }

    private void insertAircraft() {
        Aircraft airplane1 = new Aircraft("HA-CTI", "Cessna 150M", "airplane");
        Aircraft airplane2 = new Aircraft("HA-SJU", "Cessna 150M", "airplane");
        Aircraft airplane3 = new Aircraft("HA-5562", "Rubik R-26SU Góbé", "sailplane");
        Aircraft airplane4 = new Aircraft("HA-4018", "Schempp-Hirth HS-6 Janus", "sailplane");

        database.aircraftDao().insertSingle(airplane1);
        database.aircraftDao().insertSingle(airplane2);
        database.aircraftDao().insertSingle(airplane3);
        database.aircraftDao().insertSingle(airplane4);
    }

    private void insertFlightLogs() {
        database.flightLogsDao().insert(new FlightLogs(
                0,
                "HA-CTI",
                "Mészi Air Service Kft.",
                (now - 90 * 60_000L), // -1.5 óra
                (now - 30 * 60_000L), // -0.5 óra
                "LHJK",
                "LHBP",
                "self_launch",
                ""
        ));

        database.flightLogsDao().insert(new FlightLogs(
                0,
                "HA-CTI",
                "Mészi Air Service Kft.",
                (now - 240 * 60_000L), // -4 óra
                (now - 120 * 60_000L), // -2 óra
                "LHJK",
                "LHDC",
                "self_launch",
                "Mészi"
        ));

        database.flightLogsDao().insert(new FlightLogs(
                0,
                "HA-5562",
                "Kecskemét és Vidéke Aero Club",
                (now - 60 * 60_000L), // -1 óra
                (now - 30 * 60_000L), // -0.5 óra
                "LHJK",
                "LHJK",
                "winch",
                "Fimot"
        ));

        database.flightLogsDao().insert(new FlightLogs(
                0,
                "HA-5562",
                "Kecskemét és Vidéke Aero Club",
                (now - 1440 * 60_000L), // -24 óra
                (now - 1410 * 60_000L), // -23.5 óra
                "LHJK",
                "LHJK",
                "winch",
                "Zsiga"
        ));
    }
}