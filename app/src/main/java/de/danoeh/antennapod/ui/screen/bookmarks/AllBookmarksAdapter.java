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
import de.danoeh.antennapod.databinding.BookmarksEpisodeHeaderBinding;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;

public class AllBookmarksAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0;
    private static final int TYPE_BOOKMARK = 1;

    public interface Callback {
        void onEpisodeClicked(FeedItem item);

        void onBookmarkClicked(FeedItem item, Bookmark bookmark);

        void onMoreClicked(FeedItem item, Bookmark bookmark, View anchor);
    }

    private final Callback callback;
    private final List<Object> rows = new ArrayList<>();
    private final List<FeedItem> rowItems = new ArrayList<>();

    public AllBookmarksAdapter(Callback callback) {
        this.callback = callback;
    }

    public void setEpisodes(List<EpisodeBookmarks> episodes) {
        rows.clear();
        rowItems.clear();
        for (EpisodeBookmarks episode : episodes) {
            rows.add(episode.item);
            rowItems.add(episode.item);
            for (Bookmark bookmark : episode.bookmarks) {
                rows.add(bookmark);
                rowItems.add(episode.item);
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position) instanceof FeedItem ? TYPE_HEADER : TYPE_BOOKMARK;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(BookmarksEpisodeHeaderBinding.inflate(inflater, parent, false));
        }
        return new BookmarkHolder(BookmarkItemBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        FeedItem item = rowItems.get(position);
        if (holder instanceof HeaderHolder) {
            BookmarksEpisodeHeaderBinding binding = ((HeaderHolder) holder).binding;
            binding.txtvPodcast.setText(item.getFeed() != null ? item.getFeed().getTitle() : "");
            binding.txtvTitle.setText(item.getTitle());
            binding.container.setOnClickListener(v -> callback.onEpisodeClicked(item));
            return;
        }
        Bookmark bookmark = (Bookmark) rows.get(position);
        BookmarkItemBinding binding = ((BookmarkHolder) holder).binding;
        binding.txtvPosition.setText(BookmarksFormatter.formatPosition(bookmark.getPosition()));
        if (bookmark.hasText()) {
            binding.txtvText.setText(bookmark.getText());
            binding.txtvText.setAlpha(1f);
        } else {
            binding.txtvText.setText(R.string.bookmark_no_text);
            binding.txtvText.setAlpha(0.5f);
        }
        binding.container.setOnClickListener(v -> callback.onBookmarkClicked(item, bookmark));
        binding.butMore.setOnClickListener(v -> callback.onMoreClicked(item, bookmark, v));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final BookmarksEpisodeHeaderBinding binding;

        HeaderHolder(BookmarksEpisodeHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    static class BookmarkHolder extends RecyclerView.ViewHolder {
        final BookmarkItemBinding binding;

        BookmarkHolder(BookmarkItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
