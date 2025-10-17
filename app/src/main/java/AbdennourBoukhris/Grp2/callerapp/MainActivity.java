package AbdennourBoukhris.Grp2.callerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    public static final String SHARED_PREFS = "sharedPrefs";
    public static final String IS_LOGGED_IN = "isLoggedIn";
    public static final String USERNAME = "username";


    EditText idName, idPassword;
    private Button btnval, btnqte;
    CheckBox idCheck;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        checkLoginStatus();
        setContentView(R.layout.activity_main);
        idName = findViewById(R.id.idName_auth);
        idPassword = findViewById(R.id.idPassword_auth);
        btnval = findViewById(R.id.btnval_auth);
        btnqte = findViewById(R.id.btnqte_auth);

        idCheck = findViewById(R.id.idCheck_auth);

        btnqte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity.this.finish();
            }
        });
        btnval.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = idName.getText().toString();
                String password = idPassword.getText().toString();
                if (name.equalsIgnoreCase("test") && password.equals("000")) {
                    if (idCheck.isChecked()) {
                        saveLoginState(name);
                    }

                    Intent i = new Intent(MainActivity.this, Home.class);
                    i.putExtra("USER",name);
                    startActivity(i);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Invalid Value", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void checkLoginStatus() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);

        boolean isLoggedIn = sharedPreferences.getBoolean(IS_LOGGED_IN, false);

        if (isLoggedIn) {
            Intent i = new Intent(MainActivity.this, Home.class);

            String savedUser = sharedPreferences.getString(USERNAME, "");
            i.putExtra("USER", savedUser);
            startActivity(i);
            finish();
        }
    }

    private void saveLoginState(String username) {

        SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putBoolean(IS_LOGGED_IN, true);
        editor.putString(USERNAME, username);

        editor.apply();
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


}