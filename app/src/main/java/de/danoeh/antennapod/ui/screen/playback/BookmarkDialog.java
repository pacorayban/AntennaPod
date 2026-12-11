package de.danoeh.antennapod.ui.screen.playback;

import android.app.Dialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Date;
import java.util.Objects;

import de.danoeh.antennapod.R;
import de.danoeh.antennapod.databinding.BookmarkDialogBinding;
import de.danoeh.antennapod.model.feed.Bookmark;
import de.danoeh.antennapod.storage.database.DBWriter;
import de.danoeh.antennapod.ui.common.Converter;

public class BookmarkDialog extends BottomSheetDialogFragment {
    public static final String TAG = "BookmarkDialog";
    private static final String ARG_ID = "id";
    private static final String ARG_FEED_ITEM_ID = "feedItemId";
    private static final String ARG_POSITION = "position";
    private static final String ARG_CREATION_DATE = "creationDate";
    private static final String ARG_TEXT = "text";
    private static final int ADJUST_STEP_MS = 10000;

    private BookmarkDialogBinding viewBinding;
    private Bookmark bookmark;
    private int position;
    private boolean deleted = false;

    public static BookmarkDialog newInstance(Bookmark bookmark) {
        Bundle args = new Bundle();
        args.putLong(ARG_ID, bookmark.getId());
        args.putLong(ARG_FEED_ITEM_ID, bookmark.getFeedItemId());
        args.putInt(ARG_POSITION, bookmark.getPosition());
        args.putLong(ARG_CREATION_DATE, bookmark.getCreationDate().getTime());
        args.putString(ARG_TEXT, bookmark.getText());
        BookmarkDialog dialog = new BookmarkDialog();
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle args = requireArguments();
        bookmark = new Bookmark(args.getLong(ARG_ID), args.getLong(ARG_FEED_ITEM_ID), args.getInt(ARG_POSITION),
                new Date(args.getLong(ARG_CREATION_DATE)), args.getString(ARG_TEXT));
        position = savedInstanceState != null
                ? savedInstanceState.getInt(ARG_POSITION, bookmark.getPosition()) : bookmark.getPosition();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                    | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        viewBinding = BookmarkDialogBinding.inflate(inflater);
        if (savedInstanceState == null) {
            viewBinding.noteEditText.setText(bookmark.getText());
        }
        viewBinding.minusButton.setOnClickListener(v -> adjustPosition(-ADJUST_STEP_MS));
        viewBinding.plusButton.setOnClickListener(v -> adjustPosition(ADJUST_STEP_MS));
        viewBinding.saveButton.setOnClickListener(v -> dismiss());
        viewBinding.deleteButton.setOnClickListener(v -> {
            deleted = true;
            DBWriter.deleteBookmark(bookmark);
            dismiss();
        });
        updatePositionLabel();
        viewBinding.noteEditText.requestFocus();
        return viewBinding.getRoot();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(ARG_POSITION, position);
    }

    private void adjustPosition(int deltaMs) {
        position = Math.max(0, position + deltaMs);
        updatePositionLabel();
    }

    private void updatePositionLabel() {
        viewBinding.positionLabel.setText(getString(R.string.bookmark_at,
                Converter.getDurationStringLong(position)));
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (deleted || viewBinding == null) {
            return;
        }
        String text = viewBinding.noteEditText.getText() == null
                ? "" : viewBinding.noteEditText.getText().toString().trim();
        String newText = text.isEmpty() ? null : text;
        if (position != bookmark.getPosition() || !Objects.equals(newText, bookmark.getText())) {
            bookmark.setPosition(position);
            bookmark.setText(newText);
            DBWriter.setBookmark(bookmark);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        viewBinding = null;
    }
}
