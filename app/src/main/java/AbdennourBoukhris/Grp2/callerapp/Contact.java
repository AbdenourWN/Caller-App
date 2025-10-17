package AbdennourBoukhris.Grp2.callerapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "contacts")
public class Contact {

    @PrimaryKey(autoGenerate = true)
    private int id = 0;

    private String name;
    private String pseudo;
    private String number;

    public Contact() {

    }

    public Contact(String name, String pseudo, String number) {
        this.name = name;
        this.pseudo = pseudo;
        this.number = number;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        this.pseudo = pseudo;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }
    // -----------------------------------------------------------

    @Override
    public String toString() {
        return name + " " + pseudo + " " + number;
    }
}