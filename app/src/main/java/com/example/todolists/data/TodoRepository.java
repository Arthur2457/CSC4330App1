package com.example.todolists.data;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;

/**
 * One place that knows how data is stored.
 *
 * Every method here is safe to call from the main thread: reads hand back
 * LiveData (Room loads them in the background), and writes are pushed onto the
 * database executor. That is the whole reason this class exists - the UI never
 * has to think about threading.
 */
public class TodoRepository {

    private final TodoListDao listDao;
    private final TodoItemDao itemDao;

    public TodoRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        listDao = db.todoListDao();
        itemDao = db.todoItemDao();
    }

    // ---------------------------------------------------------------- lists

    public LiveData<List<TodoListWithCounts>> observeLists() {
        return listDao.observeAllWithCounts();
    }

    public void createList(String name) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                listDao.insert(new TodoList(name, System.currentTimeMillis())));
    }

    public void renameList(long id, String name) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.rename(id, name));
    }

    public void deleteList(long id) {
        AppDatabase.databaseWriteExecutor.execute(() -> listDao.deleteById(id));
    }

    // ---------------------------------------------------------------- items

    public LiveData<List<TodoItem>> observeItems(long listId) {
        return itemDao.observeForList(listId);
    }

    public void addItem(long listId, String text) {
        AppDatabase.databaseWriteExecutor.execute(() ->
                itemDao.insert(new TodoItem(listId, text, System.currentTimeMillis())));
    }

    /**
     * Crossing off stamps the current time; un-crossing clears it back to 0 so
     * the item returns to its original position among the open items.
     */
    public void setItemDone(long itemId, boolean done) {
        long completedAt = done ? System.currentTimeMillis() : 0L;
        AppDatabase.databaseWriteExecutor.execute(() ->
                itemDao.setDone(itemId, done, completedAt));
    }

    public void updateItemText(long itemId, String text) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.updateText(itemId, text));
    }

    public void deleteItem(long itemId) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.deleteById(itemId));
    }

    public void clearCompleted(long listId) {
        AppDatabase.databaseWriteExecutor.execute(() -> itemDao.clearCompleted(listId));
    }
}