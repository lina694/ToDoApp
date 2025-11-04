package com.example.todoapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText taskInput;
    private CheckBox urgentCheckBox;
    private Button addButton;
    private ListView toDoListView;

    private ArrayList<ToDoEntity> toDoList;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> displayList;

    private ToDoDatabase database;
    private ToDoDAO toDoDAO;
    private Executor executor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskInput = findViewById(R.id.taskInput);
        urgentCheckBox = findViewById(R.id.urgentCheckBox);
        addButton = findViewById(R.id.addButton);
        toDoListView = findViewById(R.id.toDoListView);

        database = ToDoDatabase.getInstance(this);
        toDoDAO = database.toDoDAO();
        executor = Executors.newSingleThreadExecutor();

        toDoList = new ArrayList<>();
        displayList = new ArrayList<>();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayList);
        toDoListView.setAdapter(adapter);

        loadToDoItems();

        addButton.setOnClickListener(v -> {
            String task = taskInput.getText().toString().trim();
            boolean isUrgent = urgentCheckBox.isChecked();

            if (!task.isEmpty()) {
                addToDoItem(task, isUrgent);
                taskInput.setText("");
                urgentCheckBox.setChecked(false);
            } else {
                Toast.makeText(this, "Please enter a task",
                        Toast.LENGTH_SHORT).show();
            }
        });

        toDoListView.setOnItemLongClickListener((parent, view, position, id) -> {
            showDeleteDialog(position);
            return true;
        });
    }

    private void loadToDoItems() {
        executor.execute(() -> {
            List<ToDoEntity> entities = toDoDAO.getAllToDos();

            runOnUiThread(() -> {
                toDoList.clear();
                displayList.clear();

                for (ToDoEntity entity : entities) {
                    toDoList.add(entity);
                    String displayText = entity.getTask() +
                            (entity.isUrgent() ? " (Urgent)" : "");
                    displayList.add(displayText);
                }

                adapter.notifyDataSetChanged();
            });
        });
    }

    private void addToDoItem(String task, boolean isUrgent) {
        executor.execute(() -> {
            ToDoEntity entity = new ToDoEntity(task, isUrgent);
            long id = toDoDAO.insertToDo(entity);
            entity.setId(id);

            runOnUiThread(() -> {
                toDoList.add(entity);
                String displayText = task + (isUrgent ? " (Urgent)" : "");
                displayList.add(displayText);

                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Task added!",
                        Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void showDeleteDialog(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete this task?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteToDoItem(position);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteToDoItem(int position) {
        ToDoEntity toDoToDelete = toDoList.get(position);

        executor.execute(() -> {
            toDoDAO.deleteToDo(toDoToDelete);

            runOnUiThread(() -> {
                toDoList.remove(position);
                displayList.remove(position);
                adapter.notifyDataSetChanged();
                Toast.makeText(this, "Task deleted!",
                        Toast.LENGTH_SHORT).show();
            });
        });
    }
}