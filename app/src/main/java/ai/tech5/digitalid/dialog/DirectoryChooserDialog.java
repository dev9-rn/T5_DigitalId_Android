// DirectoryChooserDialog.java

package ai.tech5.digitalid.dialog;

import static android.content.DialogInterface.BUTTON_NEUTRAL;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.os.Environment;
import android.text.Editable;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class DirectoryChooserDialog {
    private final Context mContext;
    private boolean mIsNewFolderEnabled = true;
    private String mSdcardDirectory = "";
    private TextView mTitleview;

    private String mDir = "";
    private List<String> mSubdirs = null;
    private ChosenDirectoryListener mChosenDirectoryListener = null;
    private ArrayAdapter<String> mListAdapter = null;

    public DirectoryChooserDialog(Context context, ChosenDirectoryListener chosenDirectoryListener) {
        mContext = context;
        mSdcardDirectory = Environment.getExternalStorageDirectory().getAbsolutePath(); //NOSONAR
        mChosenDirectoryListener = chosenDirectoryListener;

        try {
            mSdcardDirectory = new File(mSdcardDirectory).getCanonicalPath();
        } catch (IOException ioe) {

            Log.e("TAG", "exception ", ioe);
        }
    }

    public boolean getNewFolderEnabled() {
        return mIsNewFolderEnabled;
    }

    ///////////////////////////////////////////////////////////////////////
    // setNewFolderEnabled() - enable/disable new folder button
    ///////////////////////////////////////////////////////////////////////

    public void setNewFolderEnabled(boolean isNewFolderEnabled) {
        mIsNewFolderEnabled = isNewFolderEnabled;
    }

    public void chooseDirectory() {
        // Initial directory is sdcard directory
        chooseDirectory(mSdcardDirectory);
    }

    ///////////////////////////////////////////////////////////////////////
    // chooseDirectory() - load directory chooser dialog for initial
    // default sdcard directory
    ///////////////////////////////////////////////////////////////////////

    ////////////////////////////////////////////////////////////////////////////////
    // chooseDirectory(String dir) - load directory chooser dialog for initial
    // input 'dir' directory
    ////////////////////////////////////////////////////////////////////////////////
    public void chooseDirectory(String dir) {
        File dirFile = new File(dir);
        if (!dirFile.exists() || !dirFile.isDirectory()) {
            dir = mSdcardDirectory;
        }

        try {
            dir = new File(dir).getCanonicalPath();
        } catch (IOException ioe) {
            return;
        }

        mDir = dir;
        mSubdirs = getDirectories(dir);

        AlertDialog dirsDialog = createDirChooserDialog(dir);

        // Show directory chooser dialog
        dirsDialog.show();

        Button neutralButton = dirsDialog.getButton(BUTTON_NEUTRAL);
        neutralButton.setOnClickListener((View view) -> {
            if (mDir.equals(mSdcardDirectory)) {
                // The very top level directory, do nothing
                return;

            } else {
                // Navigate back to an upper directory
                mDir = new File(mDir).getParent();
                updateDirectory();
            }

        });
    }

    private AlertDialog createDirChooserDialog(String dir) {


        AlertDialog.Builder dialogBuilder =
                createDirectoryChooserDialog(dir, mSubdirs, new DirectoryOnClickListener());

        dialogBuilder.setPositiveButton("OK", (DialogInterface dialog, int which) -> {
            // Current directory chosen
            if (mChosenDirectoryListener != null) {
                // Call registered listener supplied with the chosen directory
                mChosenDirectoryListener.onChosenDir(mDir);

            }
        }).setNeutralButton("Back", null).setNegativeButton("Cancel", null);

        final AlertDialog dirsDialog = dialogBuilder.create();

        dirsDialog.setOnKeyListener((DialogInterface dialog, int keyCode, KeyEvent event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_DOWN) {
                // Back button pressed
                if (mDir.equals(mSdcardDirectory)) {
                    // The very top level directory, do nothing
                    return false;
                } else {
                    // Navigate back to an upper directory
                    mDir = new File(mDir).getParent();
                    updateDirectory();
                }

                return true;
            } else {
                return false;
            }

        });

        return dirsDialog;
    }

    private boolean createSubDir(String newDir) {
        File newDirFile = new File(newDir);
        if (!newDirFile.exists()) {
            return newDirFile.mkdir();
        }

        return false;
    }

    private List<String> getDirectories(String dir) {
        List<String> dirs = new ArrayList<>();

        try {
            File dirFile = new File(dir);
            if (!dirFile.exists() || !dirFile.isDirectory()) {
                return dirs;
            }

            for (File file : Objects.requireNonNull(dirFile.listFiles())) {
                if (file.isDirectory()) {
                    dirs.add(file.getName());
                }
            }
        } catch (Exception e) {
            Log.e("TAG", "exception", e);
        }

        Collections.sort(dirs, String::compareTo);

        return dirs;
    }

    private AlertDialog.Builder createDirectoryChooserDialog(String title, List<String> listItems,
                                                             OnClickListener onClickListener) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(mContext);

        // Create custom view for AlertDialog title containing
        // current directory TextView and possible 'New folder' button.
        // Current directory TextView allows long directory path to be wrapped to multiple lines.
        LinearLayout titleLayout = new LinearLayout(mContext);
        titleLayout.setOrientation(LinearLayout.VERTICAL);

        mTitleview = new TextView(mContext);
        mTitleview.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        TextViewCompat.setTextAppearance(mTitleview, android.R.style.TextAppearance_Large);
        mTitleview.setTextColor(ContextCompat.getColor(mContext, android.R.color.white));
        mTitleview.setGravity(Gravity.CENTER_VERTICAL | Gravity.CENTER_HORIZONTAL);
        mTitleview.setText(title);

        Button newDirButton = new Button(mContext);
        newDirButton.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        newDirButton.setText("New folder");
        newDirButton.setOnClickListener((View v) -> {
            final EditText input = new EditText(mContext);
            // Show new folder name input dialog
            showNewFolderNameDialog(input);
        });

        if (!mIsNewFolderEnabled) {
            newDirButton.setVisibility(View.GONE);
        }

        titleLayout.addView(mTitleview);
        titleLayout.addView(newDirButton);

        dialogBuilder.setCustomTitle(titleLayout);

        mListAdapter = createListAdapter(listItems);

        dialogBuilder.setSingleChoiceItems(mListAdapter, -1, onClickListener);
        dialogBuilder.setCancelable(false);

        return dialogBuilder;
    }

    private void showNewFolderNameDialog(EditText input) {

        // Show new folder name input dialog
        new AlertDialog.Builder(mContext).
                setTitle("New folder name").
                setView(input).setPositiveButton("OK", (DialogInterface dialog, int whichButton) -> {
                    Editable newDir = input.getText();
                    String newDirName = newDir.toString();
                    // Create new directory
                    if (createSubDir(mDir + "/" + newDirName)) {
                        // Navigate into the new directory
                        mDir += "/" + newDirName;
                        updateDirectory();
                    } else {
                        Toast.makeText(
                                mContext, "Failed to create '" + newDirName +
                                        "' folder", Toast.LENGTH_SHORT).show();
                    }

                }).setNegativeButton("Cancel", null).show();
    }

    private void updateDirectory() {
        mSubdirs.clear();
        mSubdirs.addAll(getDirectories(mDir));
        mTitleview.setText(mDir);

        mListAdapter.notifyDataSetChanged();
    }

    private ArrayAdapter<String> createListAdapter(List<String> items) {
        return new ArrayAdapter<String>(mContext,
                android.R.layout.select_dialog_item, android.R.id.text1, items) {
            @Override
            public View getView(int position, View convertView,
                                ViewGroup parent) {
                View v = super.getView(position, convertView, parent);

                if (v instanceof TextView) {
                    // Enable list item (directory) text wrapping
                    TextView tv = (TextView) v;
                    tv.getLayoutParams().height = LayoutParams.WRAP_CONTENT;
                    tv.setEllipsize(null);
                }
                return v;
            }
        };
    }

    //////////////////////////////////////////////////////
    // Callback interface for selected directory
    //////////////////////////////////////////////////////
    public interface ChosenDirectoryListener {
        public void onChosenDir(String chosenDir);
    }

    class DirectoryOnClickListener implements OnClickListener {

        public void onClick(DialogInterface dialog, int item) {
            // Navigate into the sub-directory
            mDir += "/" + ((AlertDialog) dialog).getListView().getAdapter().getItem(item);
            updateDirectory();
        }
    }
}