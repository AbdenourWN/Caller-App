package AbdennourBoukhris.Grp2.callerapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService; // <-- Import
import java.util.concurrent.Executors;     // <-- Import

public class Add extends AppCompatActivity {

    private EditText idName, idPseudo, idNumber;
    private Button btnval, btnqte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        idName = findViewById(R.id.idName_add);
        idPseudo = findViewById(R.id.idPseudo_add);
        idNumber = findViewById(R.id.idPhone_add);
        btnqte = findViewById(R.id.btnqte_add);
        btnval = findViewById(R.id.btnval_add);
        TextView txtTitle = findViewById(R.id.idTitle_add);

        txtTitle.setText("Add New Contact");
        btnval.setText("Add Contact");

        btnval.setOnClickListener(v -> saveContact());
        btnqte.setOnClickListener(v -> finish());
    }

    private void saveContact() {
        String name = idName.getText().toString().trim();
        String pseudo = idPseudo.getText().toString().trim();
        String number = idNumber.getText().toString().trim();

        if (name.isEmpty() || number.isEmpty()) {
            Toast.makeText(Add.this, "Name and Number cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Contact newContact = new Contact(name, pseudo, number);
        AppDatabase db = AppDatabase.getDatabase(this);

        // Run the database insert on a background thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            db.contactDao().insert(newContact);

            // After inserting, reload the static list so it's up-to-date
            Home.listContact = new ArrayList<>(db.contactDao().getAllContacts());

            // We can finish the activity from the background thread
            runOnUiThread(() -> {
                Toast.makeText(Add.this, "Contact added successfully", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }
}