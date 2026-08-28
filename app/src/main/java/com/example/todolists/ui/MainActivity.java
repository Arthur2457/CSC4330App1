package com.example.todolists.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.todolists.R;
import com.example.todolists.data.TodoList;
import com.example.todolists.databinding.ActivityMainBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Home screen: every list, with add / rename / delete. */
public class MainActivity extends AppCompatActivity implements TodoListAdapter.Listener {

    private ActivityMainBinding binding;
    private ListsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(ListsViewModel.class);

        TodoListAdapter adapter = new TodoListAdapter(this);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);

        // This is the only place the screen is ever told to update. Every add,
        // rename and delete goes to the database, and the database tells us.
        viewModel.getLists().observe(this, lists -> {
            adapter.submitList(lists);
            binding.emptyState.setVisibility(lists.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.fab.setOnClickListener(v -> TextPromptDialog.show(
                this,
                R.string.new_list,
                R.string.hint_list_name,
                null,
                name -> viewModel.createList(name)));
    }

    @Override
    public void onOpen(TodoList list) {
        startActivity(ItemsActivity.intentFor(this, list.id, list.name));
    }

    @Override
    public void onOptions(TodoList list, View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        menu.inflate(R.menu.menu_list_options);
        menu.setOnMenuItemClickListener(menuItem -> {
            // if/else rather than switch: resource ids are not compile-time
            // constants in library modules, and switch requires constants.
            int id = menuItem.getItemId();
            if (id == R.id.action_rename) {
                TextPromptDialog.show(
                        this,
                        R.string.rename_list,
                        R.string.hint_list_name,
                        list.name,
                        name -> viewModel.renameList(list.id, name));
                return true;
            } else if (id == R.id.action_delete) {
                confirmDelete(list);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void confirmDelete(TodoList list) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_list)
                .setMessage(getString(R.string.delete_list_message, list.name))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete,
                        (dialog, which) -> viewModel.deleteList(list.id))
                .show();
    }
}