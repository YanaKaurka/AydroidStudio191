package com.example.clouddb;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {

    EditText NameTextView, StateTextView, AgeTextView;
    User activeUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // Получаем имя выбранного пользователя из Intent
        String userName = getIntent().getStringExtra("userName");

        // Ищем его в списке по имени
        for (User u : UserStaticInfo.users) {
            if (u.getName().equals(userName)) {
                activeUser = u;
                break;
            }
        }

        // Если не нашли (на всякий случай), берем первого
        if (activeUser == null) {
            activeUser = UserStaticInfo.users.get(0);
        }

        Init();
        setUserInfo();
    }

    private void Init() {
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
    }

    private void setUserInfo() {
        NameTextView.setText(activeUser.getName());
        StateTextView.setText(activeUser.getState());
        AgeTextView.setText(String.valueOf(activeUser.getAge()));
    }

    public void Back(View view) {
        onBackPressed();
    }

    public void Save(View view) {
        activeUser.setName(NameTextView.getText().toString());
        activeUser.setState(StateTextView.getText().toString());

        String age = AgeTextView.getText().toString();
        activeUser.setAge(Transform.parseIntOrDefault(age, activeUser.getAge()));
        // Создаем экземпляр MainActivity, чтобы вызвать его метод
        MainActivity mainActivity = new MainActivity();
        mainActivity.UpdateListAndUserPanel(activeUser);
        finish();
    }
}