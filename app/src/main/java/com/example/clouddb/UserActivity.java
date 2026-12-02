package com.example.clouddb;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {

    EditText NameTextView, StateTextView, AgeTextView;
    User activeUser;
    int position;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // Получаем позицию из Intent
        position = getIntent().getIntExtra(UserStaticInfo.POSITION, 0);

        // Берем пользователя из списка по позиции
        activeUser = UserStaticInfo.users.get(position);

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
        // Обновляем данные текущего пользователя
        activeUser.setName(NameTextView.getText().toString());
        activeUser.setState(StateTextView.getText().toString());

        String ageStr = AgeTextView.getText().toString();
        activeUser.setAge(Transform.parseIntOrDefault(ageStr, activeUser.getAge()));

        // Обновляем список в MainActivity
        MainActivity.UpdateListAndUserPanel();

        // Закрываем экран
        finish();
    }
}