package com.example.clouddb;

public class User {
    private String Name, State;
    private int Age;

    // Конструктор (Alt+Insert -> Constructor)
    public User(String name, String state, int age) {
        Name = name;
        State = state;
        Age = age;
    }

    // Геттеры и сеттеры (Alt+Insert -> Getter and Setter)
    public String getName() { return Name; }
    public void setName(String name) { Name = name; }

    public String getState() { return State; }
    public void setState(String state) { State = state; }

    public int getAge() { return Age; }
    public void setAge(int age) { Age = age; }
}