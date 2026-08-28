package com.example.todolists.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolists.R;
import com.example.todolists.data.TodoList;
import com.example.todolists.data.TodoListWithCounts;
import com.example.todolists.databinding.ItemTodoListBinding;

/** Renders the cards on the home screen, one per list. */
public class TodoListAdapter
        extends ListAdapter<TodoListWithCounts, TodoListAdapter.ListViewHolder> {

    public interface Listener {
        void onOpen(TodoList list);

        void onOptions(TodoList list, View anchor);
    }

    private static final DiffUtil.ItemCallback<TodoListWithCounts> DIFF =
            new DiffUtil.ItemCallback<TodoListWithCounts>() {
                @Override
                public boolean areItemsTheSame(@NonNull TodoListWithCounts a,
                                               @NonNull TodoListWithCounts b) {
                    return a.list.id == b.list.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull TodoListWithCounts a,
                                                  @NonNull TodoListWithCounts b) {
                    return a.list.name.equals(b.list.name)
                            && a.totalCount == b.totalCount
                            && a.doneCount == b.doneCount;
                }
            };

    private final Listener listener;

    public TodoListAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodoListBinding binding = ItemTodoListBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ListViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ListViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ListViewHolder extends RecyclerView.ViewHolder {

        private final ItemTodoListBinding binding;

        ListViewHolder(ItemTodoListBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(TodoListWithCounts row, Listener listener) {
            binding.listName.setText(row.list.name);

            if (row.totalCount == 0) {
                binding.listMeta.setText(R.string.list_empty);
            } else {
                binding.listMeta.setText(itemView.getContext().getString(
                        R.string.list_meta, row.doneCount, row.totalCount));
            }

            binding.listProgress.setMax(Math.max(row.totalCount, 1));
            binding.listProgress.setProgress(row.doneCount);

            binding.getRoot().setOnClickListener(v -> listener.onOpen(row.list));
            binding.listOptions.setOnClickListener(v -> listener.onOptions(row.list, v));
        }
    }
}