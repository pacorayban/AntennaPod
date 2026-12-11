package de.danoeh.antennapod.ui.screen.bookmarks;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;

public class BookmarksFormatter {
    private BookmarksFormatter() {
    }

    @NonNull
    public static String formatPosition(int positionMs) {
        long seconds = Math.max(0, positionMs) / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long rest = seconds % 60;
        if (hours > 0) {
            return String.format(Locale.US, "%d:%02d:%02d", hours, minutes, rest);
        }
        return String.format(Locale.US, "%02d:%02d", minutes, rest);
    }

    @NonNull
    public static String episodeTitle(@NonNull FeedItem item) {
        if (item.getFeed() == null || item.getFeed().getTitle() == null) {
            return String.valueOf(item.getTitle());
        }
        return item.getFeed().getTitle() + ": " + item.getTitle();
    }

    @NonNull
    public static String toMarkdown(@NonNull FeedItem item, @NonNull List<Bookmark> bookmarks) {
        StringBuilder sb = new StringBuilder();
        sb.append("## ").append(episodeTitle(item)).append('\n');
        StringBuilder details = new StringBuilder();
        if (item.getPubDate() != null) {
            details.append("Published ")
                    .append(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(item.getPubDate()));
        }
        if (item.getLink() != null && !item.getLink().isEmpty()) {
            if (details.length() > 0) {
                details.append(" · ");
            }
            details.append(item.getLink());
        }
        if (details.length() > 0) {
            sb.append(details).append('\n');
        }
        sb.append('\n');
        for (Bookmark bookmark : bookmarks) {
            sb.append("- ").append(formatPosition(bookmark.getPosition()));
            if (bookmark.hasText()) {
                sb.append(' ').append(bookmark.getText().trim().replace("\n", "\n  "));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    @NonNull
    public static String toMarkdown(@NonNull List<EpisodeBookmarks> episodes) {
        StringBuilder sb = new StringBuilder();
        for (EpisodeBookmarks episode : episodes) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(toMarkdown(episode.item, episode.bookmarks));
        }
        return sb.toString();
    }

    @NonNull
    public static String toShareText(@NonNull FeedItem item, @NonNull Bookmark bookmark) {
        String text = episodeTitle(item) + "\n" + formatPosition(bookmark.getPosition());
        if (bookmark.hasText()) {
            text += " " + bookmark.getText().trim();
        }
        return text;
    }
}
