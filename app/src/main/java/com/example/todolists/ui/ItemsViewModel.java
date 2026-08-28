package com.example.todolists.ui;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import com.example.todolists.data.TodoItem;
import com.example.todolists.data.TodoRepository;

import java.util.List;

/**
 * Holds one list's items.
 *
 * The switchMap is the trick worth learning here. We do not know the list id
 * until the Activity starts, but we want to build the ViewModel without a
 * custom factory. So we keep the id in its own LiveData, and switchMap says:
 * "whenever the id changes, throw away the old query and start observing the
 * new one." The Activity just observes `items` forever and never re-subscribes.
 */
public class ItemsViewModel extends AndroidViewModel {

    private final TodoRepository repository;
    private final MutableLiveData<Long> listId = new MutableLiveData<>();
    private final LiveData<List<TodoItem>> items;

    public ItemsViewModel(@NonNull Application application) {
        super(application);
        repository = new TodoRepository(application);
        items = Transformations.switchMap(listId, id -> repository.observeItems(id));
    }

    /** Called once from the Activity. Ignores repeat calls after a rotation. */
    public void setListId(long id) {
        Long current = listId.getValue();
        if (current == null || current != id) {
            listId.setValue(id);
        }
    }

    public LiveData<List<TodoItem>> getItems() {
        return items;
    }

    public void addItem(String text) {
        Long id = listId.getValue();
        if (id != null) {
            repository.addItem(id, text);
        }
    }

    public void setDone(long itemId, boolean done) {
        repository.setItemDone(itemId, done);
    }

    public void updateText(long itemId, String text) {
        repository.updateItemText(itemId, text);
    }

    public void deleteItem(long itemId) {
        repository.deleteItem(itemId);
    }

    public void clearCompleted() {
        Long id = listId.getValue();
        if (id != null) {
            repository.clearCompleted(id);
        }
    }
}