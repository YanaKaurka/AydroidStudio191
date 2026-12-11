package com.example.clouddb;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    List<User> users = UserStaticInfo.users;
    static UserListAdapter userListAdapter;
    FrameLayout UserPanel;
    TextView NameTextView, StateTextView, AgeTextView;
    int positionActiveUser;
    boolean isArchiveMode = false;
    Button btnArchive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        new UserStaticInfo();
        Init();
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (userListAdapter != null) {
            userListAdapter.notifyDataSetChanged();
        }
    }

    private void Init() {
        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
        btnArchive = findViewById(R.id.btnArchive);
        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                User currentUser = userListAdapter.getItem(position);
                showContextMenu(currentUser);
                return true;
            }
        });
    }

    private void showContextMenu(User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Действия");
        if (user.isArchived()) {
            builder.setItems(new CharSequence[]{"Вернуть из архива"}, (dialog, which) -> {
                user.setArchived(false);
                userListAdapter.notifyDataSetChanged();
                Toast.makeText(this, "Чат восстановлен", Toast.LENGTH_SHORT).show();
            });
        } else {
            builder.setItems(new CharSequence[]{"В архив"}, (dialog, which) -> {
                user.setArchived(true);
                userListAdapter.notifyDataSetChanged();
                Toast.makeText(this, "Чат в архиве", Toast.LENGTH_SHORT).show();
            });
        }
        builder.show();
    }

    public void OpenArchive(View view) {
        isArchiveMode = !isArchiveMode;

        if (isArchiveMode) {
            btnArchive.setText("Назад в чаты");
            Toast.makeText(this, "Показан Архив", Toast.LENGTH_SHORT).show();
        } else {
            btnArchive.setText("Архив");
            Toast.makeText(this, "Показаны все чаты", Toast.LENGTH_SHORT).show();
        }
        userListAdapter.notifyDataSetChanged();
    }

    public void BackToList(View view) {
        UserPanel.setVisibility(View.GONE);
    }

    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    private void GoToUserProfile(int position) {
        Intent intent = new Intent(this, UserActivity.class);
        intent.putExtra(UserStaticInfo.POSITION, position);
        startActivity(intent);
    }

    private void UserVisibility(boolean visible) {
        UserPanel.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public static void UpdateListAndUserPanel() {
        if (userListAdapter != null) {
            userListAdapter.notifyDataSetChanged();
        }
    }

    public void ArchiveCurrentUser(View view) {
        if (positionActiveUser >= 0 && positionActiveUser < users.size()) {
            User user = users.get(positionActiveUser);

            // Меняем статус на противоположный
            user.setArchived(!user.isArchived());

            // Обновляем список (он скроется из основного списка и появится в архиве)
            userListAdapter.notifyDataSetChanged();

            // Скрываем панель, так как пользователь убран из списка
            UserPanel.setVisibility(View.GONE);

            // Показываем сообщение (теперь MainActivity.this работает, т.к. метод в MainActivity)
            if (user.isArchived()) {
                Toast.makeText(MainActivity.this, user.getName() + " перемещен в архив", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, user.getName() + " возвращен из архива", Toast.LENGTH_SHORT).show();
            }
        }
    }
    // =========================================================


    private class UserListAdapter extends BaseAdapter {
        private List<User> displayUsers = new ArrayList<>();
        @Override
        public void notifyDataSetChanged() {
            filterList();
            super.notifyDataSetChanged();
        }
        private void filterList() {
            displayUsers.clear();
            for (User u : users) {
                if (u.isArchived() == isArchiveMode) {
                    displayUsers.add(u);
                }
            }
        }
        // ВНИМАНИЕ: Метод ArchiveCurrentUser удален отсюда, он теперь выше!

        @Override
        public int getCount() { return displayUsers.size(); }
        @Override
        public User getItem(int position) { return displayUsers.get(position); }
        @Override
        public long getItemId(int position) { return position; }
        @SuppressLint("ViewHolder")
        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            User currentUser = displayUsers.get(position);
            currentView = layoutInflater.inflate(R.layout.item_user, parent, false);
            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);
            FrameLayout stateRound = currentView.findViewById(R.id.StateRound);
            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());
            switch (currentUser.getStateSignal()) {
                case 0: stateRound.setBackgroundResource(R.drawable.back_offline); break;
                case 1: stateRound.setBackgroundResource(R.drawable.back_online); break;
                case 2: stateRound.setBackgroundResource(R.drawable.back_departed); break;
            }
            currentView.setOnClickListener(v -> {
                int realIndex = -1;
                for (int i = 0; i < users.size(); i++) {
                    if (users.get(i) == currentUser) {
                        realIndex = i;
                        break;
                    }
                }
                if (realIndex == -1) {
                    for (int i = 0; i < users.size(); i++) {
                        if (users.get(i).getName().equals(currentUser.getName()) &&
                                users.get(i).getAge() == currentUser.getAge()) {
                            realIndex = i;
                            break;
                        }
                    }
                }
                positionActiveUser = realIndex;
                NameTextView.setText(currentUser.getName());
                StateTextView.setText(currentUser.getState());
                AgeTextView.setText(String.valueOf(currentUser.getAge()));
                UserVisibility(true);
            });
            return currentView;
        }
    }
}