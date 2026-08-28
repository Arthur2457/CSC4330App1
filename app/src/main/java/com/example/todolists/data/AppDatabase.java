package com.example.todolists.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The database itself. Room generates the implementation of this abstract
 * class; you never write it.
 *
 * Two things worth understanding here:
 *
 * 1. It is a singleton. Opening a SQLite database is expensive and opening it
 *    twice invites locking bugs, so the whole app shares one instance.
 *
 * 2. databaseWriteExecutor is a small background thread pool. Room refuses to
 *    run writes on the main thread (it would freeze the UI), so every insert,
 *    update and delete gets handed to this pool. Reads that return LiveData
 *    are already backgrounded by Room, so they do not need it.
 */
@Database(
        entities = {TodoList.class, TodoItem.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract TodoListDao todoListDao();

    public abstract TodoItemDao todoItemDao();

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    private static volatile AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "todo.db")
                            .build();
                }
            }
        }
        return instance;
    }
}