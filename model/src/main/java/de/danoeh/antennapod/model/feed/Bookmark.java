package de.danoeh.antennapod.model.feed;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Date;

public class Bookmark {
    private long id;
    private final long feedItemId;
    private int position;
    @NonNull
    private final Date creationDate;
    @Nullable
    private String text;

    public Bookmark(long id, long feedItemId, int position, @NonNull Date creationDate, @Nullable String text) {
        this.id = id;
        this.feedItemId = feedItemId;
        this.position = position;
        this.creationDate = creationDate;
        this.text = text;
    }

    public Bookmark(long feedItemId, int position) {
        this(0, feedItemId, position, new Date(), null);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getFeedItemId() {
        return feedItemId;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    @NonNull
    public Date getCreationDate() {
        return creationDate;
    }

    @Nullable
    public String getText() {
        return text;
    }

    public void setText(@Nullable String text) {
        this.text = text;
    }

    public boolean hasText() {
        return text != null && !text.trim().isEmpty();
    }
}
