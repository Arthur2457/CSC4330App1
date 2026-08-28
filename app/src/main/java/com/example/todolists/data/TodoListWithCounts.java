package com.example.todolists.data;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

/**
 * A TodoList plus its item counts, so the home screen can show
 * "2 of 5 done" without loading every item of every list.
 *
 * This is not an @Entity - there is no table behind it. It is just a shape
 * Room knows how to build out of the columns a query returns.
 */
public class TodoListWithCounts {

    /** @Embedded tells Room: fill this object from the todo_lists columns in the result. */
    @Embedded
    public TodoList list;

    @ColumnInfo(name = "total_count")
    public int totalCount;

    @ColumnInfo(name = "done_count")
    public int doneCount;
}