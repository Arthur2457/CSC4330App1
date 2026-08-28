package com.example.todolists.data;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * One task inside a list.
 *
 * The foreign key with onDelete = CASCADE is what makes "delete a list" also
 * delete everything in it. SQLite does that cleanup for us, so we never have
 * to remember to do it by hand.
 */
@Entity(
        tableName = "todo_items",
        foreignKeys = {
                @ForeignKey(
                        entity = TodoList.class,
                        parentColumns = "id",
                        childColumns = "list_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index("list_id")}
)
public class TodoItem {

    @PrimaryKey(autoGenerate = true)
    public long id;

    /** Which list this item belongs to. */
    @ColumnInfo(name = "list_id")
    public long listId;

    @NonNull
    @ColumnInfo(name = "text")
    public String text;

    /** Crossed off or not. SQLite stores this as 0 / 1. */
    @ColumnInfo(name = "is_done")
    public boolean isDone;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    /** Epoch millis when it was crossed off, or 0 while it is still open. */
    @ColumnInfo(name = "completed_at")
    public long completedAt;

    public TodoItem(long listId, @NonNull String text, long createdAt) {
        this.listId = listId;
        this.text = text;
        this.createdAt = createdAt;
    }
}