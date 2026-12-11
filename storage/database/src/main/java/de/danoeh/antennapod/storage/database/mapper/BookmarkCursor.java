package de.danoeh.antennapod.storage.database.mapper;

import android.database.Cursor;
import android.database.CursorWrapper;
import androidx.annotation.NonNull;
import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.storage.database.PodDBAdapter;

import java.util.Date;

public class BookmarkCursor extends CursorWrapper {
    private final int indexId;
    private final int indexFeedItem;
    private final int indexPosition;
    private final int indexCreationDate;
    private final int indexText;

    public BookmarkCursor(Cursor cursor) {
        super(cursor);
        indexId = cursor.getColumnIndexOrThrow(PodDBAdapter.KEY_ID);
        indexFeedItem = cursor.getColumnIndexOrThrow(PodDBAdapter.KEY_FEEDITEM);
        indexPosition = cursor.getColumnIndexOrThrow(PodDBAdapter.KEY_POSITION);
        indexCreationDate = cursor.getColumnIndexOrThrow(PodDBAdapter.KEY_CREATION_DATE);
        indexText = cursor.getColumnIndexOrThrow(PodDBAdapter.KEY_NOTE_TEXT);
    }

    @NonNull
    public Bookmark getBookmark() {
        return new Bookmark(getLong(indexId), getLong(indexFeedItem), getInt(indexPosition),
                new Date(getLong(indexCreationDate)), getString(indexText));
    }
}
