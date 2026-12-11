package de.danoeh.antennapod.ui.screen.bookmarks;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.activity.MainActivity;
import de.danoeh.antennapod.databinding.BookmarksFragmentBinding;
import de.danoeh.antennapod.event.BookmarksEvent;
import de.danoeh.antennapod.model.feed.FeedItem;
import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.storage.database.DBReader;
import de.danoeh.antennapod.ui.screen.episode.ItemPagerFragment;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class BookmarksFragment extends Fragment {
    public static final String TAG = "BookmarksFragment";
    private static final String KEY_UP_ARROW = "up_arrow";

    private BookmarksFragmentBinding viewBinding;
    private AllBookmarksAdapter adapter;
    private Disposable disposable;
    private List<EpisodeBookmarks> episodes = new ArrayList<>();
    private boolean displayUpArrow;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        viewBinding = BookmarksFragmentBinding.inflate(inflater, container, false);
        displayUpArrow = getParentFragmentManager().getBackStackEntryCount() != 0;
        if (savedInstanceState != null) {
            displayUpArrow = savedInstanceState.getBoolean(KEY_UP_ARROW);
        }
        ((MainActivity) requireActivity()).setupToolbarToggle(viewBinding.toolbar, displayUpArrow);
        viewBinding.toolbar.inflateMenu(R.menu.bookmarks);
        viewBinding.toolbar.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == R.id.export_all_bookmarks) {
                exportAll();
                return true;
            }
            return false;
        });
        adapter = new AllBookmarksAdapter(new AllBookmarksAdapter.Callback() {
            @Override
            public void onEpisodeClicked(FeedItem item) {
                ((MainActivity) requireActivity()).loadChildFragment(ItemPagerFragment.newInstance(item.getId()));
            }

            @Override
            public void onBookmarkClicked(FeedItem item, Bookmark bookmark) {
                BookmarkActions.playFrom(requireContext(), item, bookmark);
            }

            @Override
            public void onMoreClicked(FeedItem item, Bookmark bookmark, View anchor) {
                BookmarkActions.showMenu(BookmarksFragment.this, item, bookmark, anchor);
            }
        });
        viewBinding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        viewBinding.recyclerView.setAdapter(adapter);
        return viewBinding.getRoot();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_UP_ARROW, displayUpArrow);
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        viewBinding = null;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onBookmarksEvent(BookmarksEvent event) {
        loadBookmarks();
    }

    private void loadBookmarks() {
        if (disposable != null) {
            disposable.dispose();
        }
        disposable = Single.fromCallable(BookmarksFragment::loadEpisodes)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    episodes = result;
                    viewBinding.progressBar.setVisibility(View.GONE);
                    viewBinding.emptyLabel.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
                    adapter.setEpisodes(result);
                }, error -> Log.e(TAG, Log.getStackTraceString(error)));
    }

    @NonNull
    private static List<EpisodeBookmarks> loadEpisodes() {
        Map<Long, List<Bookmark>> grouped = new LinkedHashMap<>();
        for (Bookmark bookmark : DBReader.getAllBookmarks()) {
            List<Bookmark> bookmarks = grouped.get(bookmark.getFeedItemId());
            if (bookmarks == null) {
                bookmarks = new ArrayList<>();
                grouped.put(bookmark.getFeedItemId(), bookmarks);
            }
            bookmarks.add(bookmark);
        }
        List<EpisodeBookmarks> result = new ArrayList<>();
        for (Map.Entry<Long, List<Bookmark>> entry : grouped.entrySet()) {
            FeedItem item = DBReader.getFeedItem(entry.getKey());
            if (item == null) {
                continue;
            }
            List<Bookmark> bookmarks = entry.getValue();
            Collections.sort(bookmarks, (a, b) -> Integer.compare(a.getPosition(), b.getPosition()));
            result.add(new EpisodeBookmarks(item, bookmarks));
        }
        return result;
    }

    private void exportAll() {
        if (episodes.isEmpty()) {
            return;
        }
        BookmarkActions.share(requireContext(), getString(R.string.bookmarks_label),
                BookmarksFormatter.toMarkdown(episodes));
    }
}
