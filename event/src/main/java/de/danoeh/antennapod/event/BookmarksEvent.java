package de.danoeh.antennapod.event;

public class BookmarksEvent {
    public final long feedItemId;

    public BookmarksEvent(long feedItemId) {
        this.feedItemId = feedItemId;
    }
}
