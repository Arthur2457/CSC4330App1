package com.example.todolists.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * One to-do list, e.g. "Groceries" or "Work".
 * Each row in the todo_lists table becomes one of these objects.
 */
@Entity(tableName = "todo_lists")
public class TodoList {

    /** Room assigns this automatically. 0 means "not saved yet". */
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "name")
    public String name;

    /** Epoch millis. Used to keep lists in the order they were created. */
    @ColumnInfo(name = "created_at")
    public long createdAt;

    public TodoList(@NonNull String name, long createdAt) {
        this.name = name;
        this.createdAt = createdAt;
    }
}