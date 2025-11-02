package com.example.todoapp;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ToDoDAO {

    @Insert
    long insertToDo(ToDoEntity todo);

    @Query("SELECT * FROM todo_items")
    List<ToDoEntity> getAllToDos();

    @Delete
    void deleteToDo(ToDoEntity todo);
}