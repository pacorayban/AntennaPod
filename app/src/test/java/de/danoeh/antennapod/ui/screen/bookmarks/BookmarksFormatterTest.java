package de.danoeh.antennapod.ui.screen.bookmarks;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

import de.danoeh.antennapod.model.feed.Feed;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;

import static org.junit.Assert.assertEquals;

public class BookmarksFormatterTest {

    @Test
    public void testFormatPosition() {
        assertEquals("00:00", BookmarksFormatter.formatPosition(0));
        assertEquals("08:12", BookmarksFormatter.formatPosition(492999));
        assertEquals("59:59", BookmarksFormatter.formatPosition(3599000));
        assertEquals("1:00:00", BookmarksFormatter.formatPosition(3600000));
        assertEquals("12:03:04", BookmarksFormatter.formatPosition(43384000));
    }

    @Test
    public void testToMarkdown() {
        Feed feed = new Feed("url", null, "Engineering Stories");
        Date pubDate = new GregorianCalendar(2026, Calendar.DECEMBER, 8).getTime();
        FeedItem item = new FeedItem(1, "Ep. 42: How bridges fail", "id", "https://example.com/episodes/42",
                pubDate, FeedItem.PLAYED, feed);
        Bookmark first = new Bookmark(1, 1, 492000, new Date(), "Three failure modes");
        Bookmark empty = new Bookmark(2, 1, 1000000, new Date(), null);
        Bookmark multiline = new Bookmark(3, 1, 1421000, new Date(), " Resonance\nnot load ");
        String expected = "## Engineering Stories: Ep. 42: How bridges fail\n"
                + "Published 2026-12-08 · https://example.com/episodes/42\n"
                + "\n"
                + "- 08:12 Three failure modes\n"
                + "- 16:40\n"
                + "- 23:41 Resonance\n  not load\n";
        assertEquals(expected, BookmarksFormatter.toMarkdown(item, Arrays.asList(first, empty, multiline)));
    }

    @Test
    public void testToMarkdownWithoutDetails() {
        FeedItem item = new FeedItem(1, "Title", "id", null, null, FeedItem.PLAYED, null);
        assertEquals("## Title\n\n- 00:05\n",
                BookmarksFormatter.toMarkdown(item, Arrays.asList(new Bookmark(1, 5000))));
    }

    @Test
    public void testToMarkdownAll() {
        FeedItem first = new FeedItem(1, "First", "id1", null, null, FeedItem.PLAYED, null);
        FeedItem second = new FeedItem(2, "Second", "id2", null, null, FeedItem.PLAYED, null);
        String expected = "## First\n\n- 00:05\n"
                + "\n"
                + "## Second\n\n- 01:00 Quote\n";
        assertEquals(expected, BookmarksFormatter.toMarkdown(Arrays.asList(
                new EpisodeBookmarks(first, Arrays.asList(new Bookmark(1, 5000))),
                new EpisodeBookmarks(second, Arrays.asList(new Bookmark(2, 2, 60000, new Date(), "Quote"))))));
    }

    @Test
    public void testToShareText() {
        Feed feed = new Feed("url", null, "Podcast");
        FeedItem item = new FeedItem(1, "Episode", "id", null, null, FeedItem.PLAYED, feed);
        assertEquals("Podcast: Episode\n01:05 Quote",
                BookmarksFormatter.toShareText(item, new Bookmark(1, 1, 65000, new Date(), "Quote")));
        assertEquals("Podcast: Episode\n01:05",
                BookmarksFormatter.toShareText(item, new Bookmark(1, 65000)));
    }
}
