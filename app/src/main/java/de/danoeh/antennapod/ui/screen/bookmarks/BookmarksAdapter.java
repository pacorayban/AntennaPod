package de.danoeh.antennapod.ui.screen.bookmarks;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.databinding.BookmarkItemBinding;
import de.danoeh.antennapod.model.feed.Bookmark;

public class BookmarksAdapter extends RecyclerView.Adapter<BookmarksAdapter.ViewHolder> {
    public interface Callback {
        void onBookmarkClicked(Bookmark bookmark);

        void onMoreClicked(Bookmark bookmark, View anchor);
    }

    private final Callback callback;
    private List<Bookmark> bookmarks = new ArrayList<>();

    public BookmarksAdapter(Callback callback) {
        this.callback = callback;
    }

    public void setBookmarks(List<Bookmark> bookmarks) {
        this.bookmarks = bookmarks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(BookmarkItemBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Bookmark bookmark = bookmarks.get(position);
        holder.binding.txtvPosition.setText(BookmarksFormatter.formatPosition(bookmark.getPosition()));
        if (bookmark.hasText()) {
            holder.binding.txtvText.setText(bookmark.getText());
            holder.binding.txtvText.setAlpha(1f);
        } else {
            holder.binding.txtvText.setText(R.string.bookmark_no_text);
            holder.binding.txtvText.setAlpha(0.5f);
        }
        holder.binding.container.setOnClickListener(v -> callback.onBookmarkClicked(bookmark));
        holder.binding.butMore.setOnClickListener(v -> callback.onMoreClicked(bookmark, v));
    }

    @Override
    public int getItemCount() {
        return bookmarks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final BookmarkItemBinding binding;

        ViewHolder(BookmarkItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
