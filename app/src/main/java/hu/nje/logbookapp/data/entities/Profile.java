package hu.nje.logbookapp.data.entities;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName ="profile")
public class Profile {
    @PrimaryKey
    private int id = 0;

    @ColumnInfo(name = "first_name")
    private String firstName;

    @ColumnInfo(name = "last_name")
    private String lastName;

    @ColumnInfo(name = "birth_date")
    private long birthDate;

    private String address;

    @ColumnInfo(name = "phone_number")
    private String phoneNumber;

    private String email;

    @ColumnInfo(name = "profile_picture_uri")
    private String profilePictureUri;

    public Profile(
            int id,
            String firstName,
            String lastName,
            long birthDate,
            String address,
            String phoneNumber,
            String email,
            String profilePictureUri
    ) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.profilePictureUri = profilePictureUri;
    }

    // Getter methods
    // Setter methods (csak a módosítható mezőkhöz, elsődleges kulcs nélkül)

    public int getId() { return id; }

    public String getFirstName() {  return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public long getBirthDate() { return birthDate; }
    public void setBirthDate(long birthDate) { this.birthDate = birthDate; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getProfilePictureUri() { return profilePictureUri; }
    public void setProfilePictureUri(String profilePictureUri) { this.profilePictureUri = profilePictureUri; }
}