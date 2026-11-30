package com.example.clouddb;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public static List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.isEmpty()) {
            AddUsersInList();
        }
    }

    private void AddUsersInList() {
        users.add(new User("Яна", "Я устала", 19, 0));
        users.add(new User("Ольга", "люблю Джонатана Дэвиса", 19, 1));
        users.add(new User("Ирина", "Я люблю Данила", 19, 2));
        users.add(new User("Полина", "Я люблю Ярика", 19, 0));
    }
}