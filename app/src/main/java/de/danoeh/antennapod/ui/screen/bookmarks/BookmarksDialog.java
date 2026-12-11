package de.danoeh.antennapod.ui.screen.bookmarks;

import android.app.Dialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDialogFragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.event.BookmarksEvent;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.storage.database.DBReader;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class BookmarksDialog extends AppCompatDialogFragment {
    public static final String TAG = "BookmarksDialog";
    private static final String ARG_FEED_ITEM_ID = "feedItemId";

    private BookmarksAdapter adapter;
    private Disposable disposable;
    private FeedItem item;
    private List<Bookmark> bookmarks = new ArrayList<>();

    public static BookmarksDialog newInstance(long feedItemId) {
        Bundle args = new Bundle();
        args.putLong(ARG_FEED_ITEM_ID, feedItemId);
        BookmarksDialog dialog = new BookmarksDialog();
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        RecyclerView recyclerView = new RecyclerView(requireContext());
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), layoutManager.getOrientation()));
        adapter = new BookmarksAdapter(new BookmarksAdapter.Callback() {
            @Override
            public void onBookmarkClicked(Bookmark bookmark) {
                playFrom(bookmark);
            }

            @Override
            public void onMoreClicked(Bookmark bookmark, View anchor) {
                showBookmarkMenu(bookmark, anchor);
            }
        });
        recyclerView.setAdapter(adapter);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.bookmarks_label)
                .setView(recyclerView)
                .setPositiveButton(R.string.close_label, null)
                .setNeutralButton(R.string.bookmarks_export, null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
                .setOnClickListener(v -> exportBookmarks()));
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
        loadBookmarks();
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
        if (disposable != null) {
            disposable.dispose();
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onBookmarksEvent(BookmarksEvent event) {
        if (event.feedItemId == requireArguments().getLong(ARG_FEED_ITEM_ID)) {
            loadBookmarks();
        }
    }

    private void loadBookmarks() {
        if (disposable != null) {
            disposable.dispose();
        }
        long feedItemId = requireArguments().getLong(ARG_FEED_ITEM_ID);
        disposable = Maybe.fromCallable(() -> DBReader.getFeedItem(feedItemId))
                .map(feedItem -> {
                    item = feedItem;
                    return DBReader.getBookmarksOfFeedItem(feedItemId);
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    bookmarks = result;
                    if (bookmarks.isEmpty()) {
                        dismiss();
                        return;
                    }
                    adapter.setBookmarks(bookmarks);
                }, error -> Log.e(TAG, Log.getStackTraceString(error)), this::dismiss);
    }

    private void playFrom(Bookmark bookmark) {
        BookmarkActions.playFrom(requireContext(), item, bookmark);
        dismiss();
    }

    private void showBookmarkMenu(Bookmark bookmark, View anchor) {
        BookmarkActions.showMenu(this, item, bookmark, anchor);
    }

    private void exportBookmarks() {
        if (item != null && !bookmarks.isEmpty()) {
            BookmarkActions.share(requireContext(), BookmarksFormatter.episodeTitle(item),
                    BookmarksFormatter.toMarkdown(item, bookmarks));
        }
    }
}
