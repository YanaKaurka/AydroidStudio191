package com.example.clouddb;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    List<User> users = UserStaticInfo.users;
    static UserListAdapter userListAdapter;

    FrameLayout UserPanel;
    static TextView NameTextView, StateTextView, AgeTextView;

    int positionActiveUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new UserStaticInfo();
        Init();
    }

    private void Init() {
        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);

        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
    }

    public void BackToList(View view) {
        UserVisibility(false);
    }

    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    private void GoToUserProfile(int position) {
        Intent intent = new Intent(this, UserActivity.class);
        intent.putExtra("user_position", position);
        startActivity(intent);
    }

    private void UserVisibility(boolean visible) {
        UserPanel.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    public static void UpdateListAndUserPanel(User user) {
        userListAdapter.notifyDataSetChanged();
        InitPanel(user);
    }

    private static void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    private class UserListAdapter extends BaseAdapter {
        @Override
        public int getCount() { return users.size(); }

        @Override
        public User getItem(int position) { return users.get(position); }

        @Override
        public long getItemId(int position) { return position; }

        @SuppressLint("ViewHolder")
        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            User currentUser = getItem(position);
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
                positionActiveUser = position;
                InitPanel(currentUser);
                UserVisibility(true);
            });

            return currentView;
        }
    }
}