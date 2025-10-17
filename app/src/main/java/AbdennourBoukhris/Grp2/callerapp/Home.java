package AbdennourBoukhris.Grp2.callerapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


public class Home extends AppCompatActivity {

    public static ArrayList<Contact> listContact = new ArrayList<>();

    private TextView txtUser_home;
    private Button btnAdd, btnDisplay, btnDiscnnect, btnClose;

    private AppDatabase db;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        db = AppDatabase.getDatabase(this);


        loadContactsFromDatabase();

        txtUser_home = findViewById(R.id.txtUser_home);
        btnAdd = findViewById(R.id.btnadd_home);
        btnDisplay = findViewById(R.id.btndisp_home);
        btnDiscnnect = findViewById(R.id.btndisc_home);
        btnClose = findViewById(R.id.btncl_home);

        Intent intent = getIntent();
        Bundle extras = intent.getExtras();
        String user = "Guest";

        if (extras != null) {
            String retrievedUser = extras.getString("USER");
            if (retrievedUser != null) {
                user = retrievedUser;
            }
        }

        txtUser_home.setText("Home Of M. " + user);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Home.this.finish();
            }
        });
        btnDiscnnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences prefs = getSharedPreferences(MainActivity.SHARED_PREFS, MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.clear();
                editor.apply();
                Intent i = new Intent(Home.this, MainActivity.class);
                startActivity(i);
                finish();
            }
        });
        btnDisplay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Home.this, Display.class);
                startActivity(i);
            }
        });
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Home.this, Add.class);
                startActivity(i);
            }
        });

    }

    private void loadContactsFromDatabase() {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            listContact = new ArrayList<>(db.contactDao().getAllContacts());

            if (listContact.isEmpty()) {
                db.contactDao().insert(new Contact("Tony Stark", "Iron Man", "555-0101"));
                db.contactDao().insert(new Contact("Steve Rogers", "Captain America", "555-0102"));
                db.contactDao().insert(new Contact("Natasha Romanoff", "Black Widow", "555-0103"));
                listContact = new ArrayList<>(db.contactDao().getAllContacts());
            }

        });
    }

    protected void onStart() {
        super.onStart();
    }

    protected void onStop() {
        super.onStop();
    }

    protected void onDestroy() {
        super.onDestroy();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadContactsFromDatabase();
    }
}
