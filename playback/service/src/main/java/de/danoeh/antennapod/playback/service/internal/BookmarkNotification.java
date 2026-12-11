package de.danoeh.antennapod.playback.service.internal;

import android.Manifest;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.RemoteInput;
import androidx.core.content.ContextCompat;

import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.playback.service.R;
import de.danoeh.antennapod.ui.common.Converter;
import de.danoeh.antennapod.ui.notifications.NotificationUtils;

public class BookmarkNotification {
    public static final String KEY_TEXT = "bookmark_text";
    static final String EXTRA_ID = "id";
    static final String EXTRA_FEED_ITEM_ID = "feedItemId";
    static final String EXTRA_POSITION = "position";
    static final String EXTRA_CREATION_DATE = "creationDate";
    private static final long TIMEOUT_MS = 60000;
    private static final long CONFIRMATION_TIMEOUT_MS = 3000;

    private BookmarkNotification() {
    }

    public static void show(@NonNull Context context, @NonNull Bookmark bookmark, @NonNull String episodeTitle) {
        Intent intent = new Intent(context, BookmarkReplyReceiver.class);
        intent.putExtra(EXTRA_ID, bookmark.getId());
        intent.putExtra(EXTRA_FEED_ITEM_ID, bookmark.getFeedItemId());
        intent.putExtra(EXTRA_POSITION, bookmark.getPosition());
        intent.putExtra(EXTRA_CREATION_DATE, bookmark.getCreationDate().getTime());
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 31) {
            flags |= PendingIntent.FLAG_MUTABLE;
        }
        PendingIntent replyIntent = PendingIntent.getBroadcast(context, (int) bookmark.getId(), intent, flags);
        RemoteInput remoteInput = new RemoteInput.Builder(KEY_TEXT)
                .setLabel(context.getString(R.string.bookmark_add_text))
                .build();
        NotificationCompat.Action action = new NotificationCompat.Action.Builder(R.drawable.ic_notification_bookmark,
                context.getString(R.string.bookmark_add_text), replyIntent)
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(false)
                .build();
        Notification notification = new NotificationCompat.Builder(context, NotificationUtils.CHANNEL_ID_BOOKMARKS)
                .setSmallIcon(R.drawable.ic_notification_bookmark)
                .setContentTitle(context.getString(R.string.bookmark_saved_at,
                        Converter.getDurationStringLong(bookmark.getPosition())))
                .setContentText(episodeTitle)
                .addAction(action)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setTimeoutAfter(TIMEOUT_MS)
                .build();
        notify(context, notification);
    }

    static void showConfirmation(@NonNull Context context, @NonNull Bookmark bookmark) {
        Notification notification = new NotificationCompat.Builder(context, NotificationUtils.CHANNEL_ID_BOOKMARKS)
                .setSmallIcon(R.drawable.ic_notification_bookmark)
                .setContentTitle(context.getString(R.string.bookmark_saved_at,
                        Converter.getDurationStringLong(bookmark.getPosition())))
                .setContentText(bookmark.getText())
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setTimeoutAfter(CONFIRMATION_TIMEOUT_MS)
                .build();
        notify(context, notification);
    }

    private static void notify(Context context, Notification notification) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManagerCompat.from(context).notify(R.id.notification_bookmark, notification);
    }
}
