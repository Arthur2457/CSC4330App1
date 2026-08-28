package com.example.todolists.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.todolists.R;
import com.example.todolists.data.TodoItem;
import com.example.todolists.databinding.ActivityItemsBinding;

/** One list's tasks: add, cross off, edit, delete. */
public class ItemsActivity extends AppCompatActivity implements TodoItemAdapter.Listener {

    private static final String EXTRA_LIST_ID = "extra_list_id";
    private static final String EXTRA_LIST_NAME = "extra_list_name";

    /**
     * A static factory for the Intent keeps the extra keys private to this
     * class. Callers cannot misspell a key because they never type one.
     */
    public static Intent intentFor(Context context, long listId, String listName) {
        Intent intent = new Intent(context, ItemsActivity.class);
        intent.putExtra(EXTRA_LIST_ID, listId);
        intent.putExtra(EXTRA_LIST_NAME, listName);
        return intent;
    }

    private ActivityItemsBinding binding;
    private ItemsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityItemsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getIntent().getStringExtra(EXTRA_LIST_NAME));
        }

        long listId = getIntent().getLongExtra(EXTRA_LIST_ID, -1L);
        if (listId == -1L) {
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(ItemsViewModel.class);
        viewModel.setListId(listId);

        TodoItemAdapter adapter = new TodoItemAdapter(this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        viewModel.getItems().observe(this, items -> {
            adapter.submitList(items);
            binding.emptyState.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.fab.setOnClickListener(v -> TextPromptDialog.show(
                this,
                R.string.new_item,
                R.string.hint_item_text,
                null,
                text -> viewModel.addItem(text)));
    }

    @Override
    public boolean onCreateOptionsMenu(@NonNull Menu menu) {
        getMenuInflater().inflate(R.menu.menu_items, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_clear_completed) {
            viewModel.clearCompleted();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Handles the toolbar's back arrow. */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public void onToggle(TodoItem item, boolean done) {
        // We do not touch the row ourselves. We write to the database; the
        // query re-runs, the new order arrives, and DiffUtil animates the row
        // into its new position.
        viewModel.setDone(item.id, done);
    }

    @Override
    public void onOptions(TodoItem item, View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.menu_item_options);
        menu.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.action_edit) {
                TextPromptDialog.show(
                        this,
                        R.string.edit_item,
                        R.string.hint_item_text,
                        item.text,
                        text -> viewModel.updateText(item.id, text));
                return true;
            } else if (id == R.id.action_delete) {
                viewModel.deleteItem(item.id);
                return true;
            }
            return false;
        });
        menu.show();
    }
}