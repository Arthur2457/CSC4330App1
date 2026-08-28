package com.example.todolists.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.todolists.R;
import com.example.todolists.data.TodoItem;
import com.example.todolists.databinding.ItemTodoBinding;

/**
 * Renders the rows inside a list.
 *
 * Extending ListAdapter (rather than plain RecyclerView.Adapter) gets us
 * DiffUtil for free: hand it a new list, it works out exactly which rows moved
 * and animates them. That is what makes a checked item visibly slide down to
 * the bottom instead of teleporting there.
 */
public class TodoItemAdapter extends ListAdapter<TodoItem, TodoItemAdapter.ItemViewHolder> {

    public interface Listener {
        void onToggle(TodoItem item, boolean done);

        void onOptions(TodoItem item, View anchor);
    }

    private static final DiffUtil.ItemCallback<TodoItem> DIFF =
            new DiffUtil.ItemCallback<TodoItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull TodoItem a, @NonNull TodoItem b) {
                    // Same underlying row? Compare identity, not contents.
                    return a.id == b.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull TodoItem a, @NonNull TodoItem b) {
                    // Same row - does it need redrawing?
                    return a.isDone == b.isDone && a.text.equals(b.text);
                }
            };

    private final Listener listener;

    public TodoItemAdapter(Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodoBinding binding = ItemTodoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {

        private final ItemTodoBinding binding;
        private final int openColor;
        private final int doneColor;

        ItemViewHolder(ItemTodoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            // Read the theme's normal text colour once, before we ever change it.
            // Caching it here means we can restore it exactly when an item is
            // un-checked, in light and dark mode alike.
            openColor = binding.itemText.getCurrentTextColor();
            doneColor = ContextCompat.getColor(itemView.getContext(), R.color.item_done);
        }

        void bind(TodoItem item, Listener listener) {
            binding.itemText.setText(item.text);
            binding.itemCheckbox.setChecked(item.isDone);

            int flags = binding.itemText.getPaintFlags();
            if (item.isDone) {
                binding.itemText.setTextColor(doneColor);
                binding.itemText.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.itemText.setAlpha(0.8f);
            } else {
                binding.itemText.setTextColor(openColor);
                binding.itemText.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
                binding.itemText.setAlpha(1f);
            }

            // Deliberately an OnClickListener, not setOnCheckedChangeListener.
            // A checked-change listener also fires when the RecyclerView reuses
            // a row and we call setChecked() above - which silently toggles the
            // wrong item. An OnClickListener only fires on a real tap.
            binding.itemCheckbox.setOnClickListener(v ->
                    listener.onToggle(item, binding.itemCheckbox.isChecked()));

            binding.getRoot().setOnClickListener(v -> {
                binding.itemCheckbox.setChecked(!binding.itemCheckbox.isChecked());
                listener.onToggle(item, binding.itemCheckbox.isChecked());
            });

            binding.getRoot().setOnLongClickListener(v -> {
                listener.onOptions(item, v);
                return true;
            });
        }
    }
}