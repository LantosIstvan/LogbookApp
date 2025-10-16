package hu.nje.logbookapp.data.daos;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Upsert;

import hu.nje.logbookapp.data.entities.Profile;

@Dao
public interface ProfileDao {

    @Query("SELECT * FROM profile WHERE id = 0 LIMIT 1")
    LiveData<Profile> getSingle();

    // Upsert: beszúr, ha nincs; frissít, ha van
    @Upsert
    void upsertSingle(Profile profile);

    // Bárhonnan érkező Profile-t id=0-ra "normalizál"
    @Transaction
    default void upsertProfile(Profile profile) {
        Profile normalized = new Profile(
                0,
                profile.getFirstName(),
                profile.getLastName(),
                profile.getBirthDate(),
                profile.getAddress(),
                profile.getPhoneNumber(),
                profile.getEmail(),
                profile.getProfilePictureUri()
        );
        upsertSingle(normalized);
    }

    // Létrehoz egy üres sort id=0-val, ha még nincs
    @Query("INSERT OR IGNORE INTO profile " +
            "(id, first_name, last_name, birth_date, address, phone_number, email, profile_picture_uri) " +
            "VALUES (0, NULL, NULL, 0, NULL, NULL, NULL, NULL)")
    void ensureProfileExists();
}