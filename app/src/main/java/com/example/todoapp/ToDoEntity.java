package com.example.todoapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "todo_items")
public class ToDoEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String task;
    private boolean isUrgent;

    public ToDoEntity(String task, boolean isUrgent) {
        this.task = task;
        this.isUrgent = isUrgent;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }

    public boolean isUrgent() {
        return isUrgent;
    }

    public void setUrgent(boolean urgent) {
        isUrgent = urgent;
    }
}