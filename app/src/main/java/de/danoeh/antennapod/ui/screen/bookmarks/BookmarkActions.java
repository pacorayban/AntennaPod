package de.danoeh.antennapod.ui.screen.bookmarks;

import android.content.Context;
import android.view.View;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ShareCompat;
import androidx.fragment.app.Fragment;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.playback.service.PlaybackServiceStarter;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.ui.screen.playback.BookmarkDialog;

public class BookmarkActions {
    private BookmarkActions() {
    }

    public static void playFrom(@NonNull Context context, @Nullable FeedItem item, @NonNull Bookmark bookmark) {
        if (item == null || item.getMedia() == null) {
            return;
        }
        new PlaybackServiceStarter(context, item.getMedia())
                .withStartPosition(bookmark.getPosition())
                .start();
    }

    public static void showMenu(@NonNull Fragment fragment, @Nullable FeedItem item,
                                @NonNull Bookmark bookmark, @NonNull View anchor) {
        PopupMenu popup = new PopupMenu(fragment.requireContext(), anchor);
        popup.inflate(R.menu.bookmark_context);
        popup.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.edit_bookmark) {
                BookmarkDialog.newInstance(bookmark).show(fragment.getChildFragmentManager(), BookmarkDialog.TAG);
            } else if (id == R.id.share_bookmark) {
                if (item != null) {
                    share(fragment.requireContext(), BookmarksFormatter.episodeTitle(item),
                            BookmarksFormatter.toShareText(item, bookmark));
                }
            } else if (id == R.id.delete_bookmark) {
                DBWriter.deleteBookmark(bookmark);
            } else {
                return false;
            }
            return true;
        });
        popup.show();
    }

    public static void share(@NonNull Context context, @Nullable String subject, @NonNull String text) {
        new ShareCompat.IntentBuilder(context)
                .setType("text/plain")
                .setText(text)
                .setSubject(subject)
                .setChooserTitle(R.string.share_label)
                .startChooser();
    }
}
