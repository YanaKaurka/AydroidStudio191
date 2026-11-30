package com.example.clouddb;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView, NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();
        CheckSignInInfo();
    }

    private void Init() {
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        // Вкладка "Вход"
        TabHost.TabSpec tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator("Вход");
        tabHost.addTab(tabSpec);

        // Вкладка "Регистрация"
        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator("Регистрация");
        tabHost.addTab(tabSpec);

        tabHost.setCurrentTab(0);

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);

        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    private void CheckSignInInfo() {
        SharedPreferences sp = getSharedPreferences(UserStaticInfo.APP_PREFERENCES, Context.MODE_PRIVATE);
        String login = sp.getString(UserStaticInfo.LOGIN, "");
        String password = sp.getString(UserStaticInfo.PASSWORD, "");
        LoginTextView.setText(login);
        PasswordTextView.setText(password);
        SignIn();
    }

    // Метод для кнопки "Войти"
    public void SignIn(View view) {
        SignIn();
    }

    private void SignIn() {
        if (EditTextNoNullWithAnimation(LoginTextView) & EditTextNoNullWithAnimation(PasswordTextView)) {
            String login = LoginTextView.getText().toString();
            String password = PasswordTextView.getText().toString();

            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                        String dbPassword = dataSnapshot.child(UserStaticInfo.PASSWORD).getValue(String.class);
                        if (dbPassword != null && dbPassword.equals(password)) {
                            String profileId = dataSnapshot.child(UserStaticInfo.PROFILE_ID).getValue(String.class);
                            goNext(profileId, login, password);
                        } else {
                            CantSignIn();
                        }
                    } else {
                        CantSignIn();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        } else {
            Transform.Vibrate(this);
            Toast.makeText(this, R.string.NullParametersMessage, Toast.LENGTH_SHORT).show();
        }
    }

    // Метод для кнопки "Зарегистрироваться"
    public void SignUp(View view) {
        if (EditTextNoNullWithAnimation(NewLoginTextView) & EditTextNoNullWithAnimation(NewPasswordTextView)
                & EditTextNoNullWithAnimation(NewNameTextView) & EditTextNoNullWithAnimation(NewStateTextView)) {

            String newLogin = NewLoginTextView.getText().toString();
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (!dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                        FirebaseDatabase database = FirebaseDatabase.getInstance();
                        String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();

                        if (id != null) {
                            database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin).child(UserStaticInfo.PASSWORD).setValue(NewPasswordTextView.getText().toString());
                            database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin).child(UserStaticInfo.PROFILE_ID).setValue(id);

                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.AGE).setValue(Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), 0));
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.NAME).setValue(NewNameTextView.getText().toString());
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.STATE).setValue(NewStateTextView.getText().toString());

                            goNext(id, newLogin, NewPasswordTextView.getText().toString());
                        }
                    } else {
                        Toast.makeText(SignActivity.this, R.string.UserExistMessage, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        } else {
            Transform.Vibrate(this);
            Toast.makeText(this, R.string.NullParametersMessage, Toast.LENGTH_SHORT).show();
        }
    }

    private void goNext(String profileId, String login, String password) {
        SaveUser(getSharedPreferences(UserStaticInfo.APP_PREFERENCES, Context.MODE_PRIVATE), login, password);
        UserStaticInfo.profileId = profileId;

        Intent intent = new Intent(this, LoadedUserDataActivity.class);
        startActivity(intent);
        finish();
    }

    private void SaveUser(SharedPreferences sp, String login, String password) {
        Transform.SaveUser(sp, login, password);
    }

    private void CantSignIn() {
        Toast.makeText(this, R.string.CantSignInMessage, Toast.LENGTH_SHORT).show();
    }

    // Проверка поля на пустоту с анимацией
    private boolean EditTextNoNullWithAnimation(EditText animationTextView) {
        boolean NoNullText = Transform.StringNoNull(animationTextView.getText().toString());
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.error_edit);
        if (!NoNullText) {
            animationTextView.startAnimation(animation);
        }
        return NoNullText;
    }
}