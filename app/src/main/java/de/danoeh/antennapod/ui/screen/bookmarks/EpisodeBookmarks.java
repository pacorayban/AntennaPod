package de.danoeh.antennapod.ui.screen.bookmarks;

import androidx.annotation.NonNull;

import java.util.List;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;

public class EpisodeBookmarks {
    @NonNull
    public final FeedItem item;
    @NonNull
    public final List<Bookmark> bookmarks;

    public EpisodeBookmarks(@NonNull FeedItem item, @NonNull List<Bookmark> bookmarks) {
        this.item = item;
        this.bookmarks = bookmarks;
    }
}
