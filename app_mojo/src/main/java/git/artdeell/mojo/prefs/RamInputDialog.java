package git.artdeell.mojo.prefs;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;

import git.artdeell.mojo.R;
import git.artdeell.mojo.Tools;

/**
 * Lets the user type the amount of RAM to allocate and shows how much is free right now.
 * In landscape it is a compact row at the top, so the keyboard can't cover the text field.
 */
public final class RamInputDialog {
    public interface OnRamSelectedListener {
        void onRamSelected(int megabytes);
    }

    private RamInputDialog() {}

    public static void show(@NonNull Context context, int current, int min, int max,
                            @NonNull OnRamSelectedListener listener) {
        boolean compact = context.getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
        int pad = Math.round(8 * context.getResources().getDisplayMetrics().density);
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        Context themed = builder.getContext();

        LinearLayout content = new LinearLayout(themed);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(3 * pad, pad, 3 * pad, 0);
        TextView freeRam = new TextView(themed);
        content.addView(freeRam);
        LinearLayout row = new LinearLayout(themed);
        row.setGravity(Gravity.CENTER_VERTICAL);
        content.addView(row);
        EditText input = new AppCompatEditText(themed);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setHint(R.string.mcl_memory_allocation_dialog_hint);
        input.setText(String.valueOf(current));
        row.addView(input, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        Button cancel = null, ok = null;
        if (compact) {
            cancel = new AppCompatButton(themed, null, androidx.appcompat.R.attr.borderlessButtonStyle);
            cancel.setText(android.R.string.cancel);
            row.addView(cancel);
            ok = new AppCompatButton(themed, null, androidx.appcompat.R.attr.borderlessButtonStyle);
            ok.setText(android.R.string.ok);
            row.addView(ok);
        } else {
            builder.setTitle(R.string.mcl_memory_allocation)
                    .setNegativeButton(android.R.string.cancel, null)
                    .setPositiveButton(android.R.string.ok, null);
        }

        AlertDialog dialog = builder.setView(content).create();
        Window window = dialog.getWindow();
        if (window != null) {
            int mode = WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE;
            if (compact) {
                window.setGravity(Gravity.TOP);
                mode |= WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING;
            }
            window.setSoftInputMode(mode);
        }
        dialog.show();

        Runnable accept = () -> {
            int value;
            try {
                value = Integer.parseInt(input.getText().toString().trim());
            } catch (NumberFormatException e) {
                value = -1;
            }
            if (value < min || value > max) {
                input.setError(context.getString(R.string.mcl_memory_allocation_dialog_error, min, max));
                return;
            }
            listener.onRamSelected(value);
            dialog.dismiss();
        };
        // Replacing the listener after show() keeps the dialog open on invalid input
        Button okButton = compact ? ok : dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        okButton.setOnClickListener(v -> accept.run());
        if (cancel != null) cancel.setOnClickListener(v -> dialog.dismiss());
        input.setOnEditorActionListener((v, actionId, event) -> {
            accept.run();
            return true;
        });
        input.selectAll();
        input.requestFocus();

        Handler handler = new Handler(Looper.getMainLooper());
        Runnable refresher = new Runnable() {
            @Override
            public void run() {
                freeRam.setText(context.getString(R.string.mcl_memory_allocation_dialog_free,
                        Tools.getFreeDeviceMemory(context)));
                handler.postDelayed(this, 1000L);
            }
        };
        refresher.run();
        dialog.setOnDismissListener(d -> handler.removeCallbacks(refresher));
    }
}
