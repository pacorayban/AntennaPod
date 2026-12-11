package de.danoeh.antennapod.playback.service.internal;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.core.app.RemoteInput;

import java.util.Date;

import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.storage.database.DBWriter;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class BookmarkReplyReceiver extends BroadcastReceiver {
    private static final String TAG = "BookmarkReplyReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle results = RemoteInput.getResultsFromIntent(intent);
        CharSequence input = results != null ? results.getCharSequence(BookmarkNotification.KEY_TEXT) : null;
        long id = intent.getLongExtra(BookmarkNotification.EXTRA_ID, 0);
        if (id == 0) {
            return;
        }
        String text = input != null ? input.toString().trim() : "";
        Bookmark bookmark = new Bookmark(id,
                intent.getLongExtra(BookmarkNotification.EXTRA_FEED_ITEM_ID, 0),
                intent.getIntExtra(BookmarkNotification.EXTRA_POSITION, 0),
                new Date(intent.getLongExtra(BookmarkNotification.EXTRA_CREATION_DATE, 0)),
                text.isEmpty() ? null : text);
        PendingResult pendingResult = goAsync();
        Completable.fromFuture(DBWriter.setBookmarkText(bookmark.getId(), bookmark.getFeedItemId(), bookmark.getText()))
                .subscribeOn(Schedulers.io())
                .doFinally(pendingResult::finish)
                .subscribe(() -> BookmarkNotification.showConfirmation(context, bookmark),
                        error -> Log.e(TAG, Log.getStackTraceString(error)));
    }
}
