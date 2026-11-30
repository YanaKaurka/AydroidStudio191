package com.example.clouddb;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    List<User> users = new ArrayList<>();
    UserListAdapter userListAdapter;

    // Элементы панели
    View userPanel;
    TextView panelNameTextView, panelStateTextView, panelAgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Init();
    }

    private void Init() {
        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);

        // Инициализация панели
        userPanel = findViewById(R.id.userPanel);
        panelNameTextView = findViewById(R.id.panelNameTextView);
        panelStateTextView = findViewById(R.id.panelStateTextView);
        panelAgeTextView = findViewById(R.id.panelAgeTextView);

        // Кнопка "Назад" на панели
        findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UserVisibility(false);
            }
        });

        // Наполняем список данными
        users.add(new User("Иван", "Я усталь", 19));
        users.add(new User("Петр", "Готов к труду", 22));
        users.add(new User("Анна", "На обеде", 20));
        users.add(new User("Мария", "Работаю", 25));

        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
    }

    /**
     * Управление видимостью панели
     */
    public void UserVisibility(boolean visible) {
        if (visible) {
            userPanel.setVisibility(View.VISIBLE);
        } else {
            userPanel.setVisibility(View.GONE);
        }
    }

    /**
     * Инициализация данных на панели
     */
    private void InitPanel(User item) {
        panelNameTextView.setText(item.getName());
        panelStateTextView.setText(item.getState());
        panelAgeTextView.setText(String.valueOf(item.getAge()));
    }

    // Внутренний класс адаптера
    private class UserListAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return users.size();
        }

        @Override
        public User getItem(int position) {
            return users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            if (currentView == null) {
                currentView = layoutInflater.inflate(R.layout.item_user, parent, false);
            }

            User currentUser = getItem(position);

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);

            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            // Обработка клика по элементу списка
            currentView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    InitPanel(getItem(position)); // Заполняем панель
                    UserVisibility(true);         // Показываем панель
                }
            });

            return currentView;
        }
    }
}