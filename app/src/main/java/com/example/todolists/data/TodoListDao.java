package com.example.todolists.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * The queries for lists. You write the signatures, Room writes the
 * implementation at build time.
 */
@Dao
public interface TodoListDao {

    /**
     * Every list, with a running count of its items.
     *
     * The two sub-selects each produce one number per row. Returning LiveData
     * means Room re-runs this query and pushes a fresh result any time
     * todo_lists OR todo_items changes - so adding an item on the detail
     * screen updates the count on the home screen with no extra work.
     */
    @Query("SELECT l.*, " +
            "(SELECT COUNT(*) FROM todo_items i WHERE i.list_id = l.id) AS total_count, " +
            "(SELECT COUNT(*) FROM todo_items i WHERE i.list_id = l.id AND i.is_done = 1) AS done_count " +
            "FROM todo_lists l " +
            "ORDER BY l.created_at ASC")
    LiveData<List<TodoListWithCounts>> observeAllWithCounts();

    /** Returns the new row's id. Must be called off the main thread. */
    @Insert
    long insert(TodoList list);

    @Query("UPDATE todo_lists SET name = :name WHERE id = :id")
    void rename(long id, String name);

    /** CASCADE on todo_items.list_id deletes this list's items too. */
    @Query("DELETE FROM todo_lists WHERE id = :id")
    void deleteById(long id);
}