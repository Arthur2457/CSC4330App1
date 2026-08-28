package com.example.todolists.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * The queries for items. The interesting one is observeForList - the ORDER BY
 * is the whole "crossed-off items sink to the bottom" feature.
 */
@Dao
public interface TodoItemDao {

    /**
     * Items in one list, already in display order:
     *
     *   is_done ASC              -> 0 (open) before 1 (done), so done items sink.
     *   CASE ... END ASC         -> within each group, open items stay in the
     *                               order you typed them, and done items sort by
     *                               when you crossed them off, so the thing you
     *                               just checked lands at the very bottom.
     *
     * Doing this in SQL rather than in Java means the adapter never sorts
     * anything - it just renders whatever order it is handed.
     */
    @Query("SELECT * FROM todo_items WHERE list_id = :listId " +
            "ORDER BY is_done ASC, " +
            "CASE WHEN is_done = 0 THEN created_at ELSE completed_at END ASC")
    LiveData<List<TodoItem>> observeForList(long listId);

    @Insert
    long insert(TodoItem item);

    /**
     * Cross an item off or un-cross it. Passing completed_at in the same
     * statement keeps the sort key and the checkbox state consistent - they
     * can never disagree because they are written together.
     */
    @Query("UPDATE todo_items SET is_done = :done, completed_at = :completedAt WHERE id = :id")
    void setDone(long id, boolean done, long completedAt);

    @Query("UPDATE todo_items SET text = :text WHERE id = :id")
    void updateText(long id, String text);

    @Query("DELETE FROM todo_items WHERE id = :id")
    void deleteById(long id);

    @Query("DELETE FROM todo_items WHERE list_id = :listId AND is_done = 1")
    void clearCompleted(long listId);
}