package com.example.todolists.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.todolists.data.TodoListWithCounts;
import com.example.todolists.data.TodoRepository;

import java.util.List;

/**
 * Holds the home screen's data.
 *
 * A ViewModel survives configuration changes, so rotating the phone does not
 * re-query the database or lose scroll position - the Activity is destroyed
 * and rebuilt, but this object is handed straight back to it.
 */
public class ListsViewModel extends AndroidViewModel {

    private final TodoRepository repository;
    private final LiveData<List<TodoListWithCounts>> lists;

    public ListsViewModel(@NonNull Application application) {
        super(application);
        repository = new TodoRepository(application);
        lists = repository.observeLists();
    }

    public LiveData<List<TodoListWithCounts>> getLists() {
        return lists;
    }

    public void createList(String name) {
        repository.createList(name);
    }

    public void renameList(long id, String name) {
        repository.renameList(id, name);
    }

    public void deleteList(long id) {
        repository.deleteList(id);
    }
}