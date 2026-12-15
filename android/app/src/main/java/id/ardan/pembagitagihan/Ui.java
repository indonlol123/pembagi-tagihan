package id.ardan.pembagitagihan;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class Ui {
    public final Activity activity;
    public final int accent;
    public final boolean dark;
    public final int bg;
    public final int surface;
    public final int surface2;
    public final int ink;
    public final int muted;
    public final int outline;
    public final int danger;

    public Ui(Activity activity, int accent) {
        this.activity = activity;
        this.accent = accent;
        dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        bg = dark ? Color.rgb(17, 21, 18) : Color.rgb(247, 248, 247);
        surface = dark ? Color.rgb(27, 33, 29) : Color.WHITE;
        surface2 = dark ? Color.rgb(35, 42, 37) : Color.rgb(238, 241, 238);
        ink = dark ? Color.rgb(238, 243, 239) : Color.rgb(23, 32, 27);
        muted = dark ? Color.rgb(170, 181, 173) : Color.rgb(104, 115, 108);
        outline = dark ? Color.rgb(48, 56, 50) : Color.rgb(221, 227, 222);
        danger = dark ? Color.rgb(255, 138, 128) : Color.rgb(176, 42, 34);
    }

    public int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    public GradientDrawable shape(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    public GradientDrawable outlined(int color, int radiusDp) {
        GradientDrawable d = shape(color, radiusDp);
        d.setStroke(Math.max(1, dp(1)), outline);
        return d;
    }

    public LinearLayout column() {
        LinearLayout v = new LinearLayout(activity);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }

    public LinearLayout row() {
        LinearLayout v = new LinearLayout(activity);
        v.setOrientation(LinearLayout.HORIZONTAL);
        v.setGravity(Gravity.CENTER_VERTICAL);
        return v;
    }

    public TextView text(String value, int sp, int color, boolean medium) {
        TextView v = new TextView(activity);
        v.setText(value);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        v.setLineSpacing(0, 1.12f);
        return v;
    }

    public TextView label(String value) {
        TextView v = text(value.toUpperCase(), 11, muted, true);
        v.setLetterSpacing(0.08f);
        return v;
    }

    public EditText input(String hint, int inputType) {
        EditText v = new EditText(activity);
        v.setHint(hint);
        v.setTextSize(16);
        v.setTextColor(ink);
        v.setHintTextColor(muted);
        v.setSingleLine(inputType != InputType.TYPE_CLASS_TEXT);
        v.setInputType(inputType);
        v.setBackground(shape(surface2, 12));
        v.setPadding(dp(14), dp(10), dp(14), dp(10));
        v.setMinHeight(dp(52));
        return v;
    }

    public EditText multiline(String hint, int minLines) {
        EditText v = input(hint, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        v.setSingleLine(false);
        v.setMinLines(minLines);
        v.setGravity(Gravity.TOP | Gravity.START);
        return v;
    }

    public Button primary(String value) {
        Button v = new Button(activity);
        v.setText(value);
        v.setAllCaps(false);
        v.setTextSize(15);
        v.setTextColor(Color.WHITE);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setBackground(shape(accent, 24));
        v.setMinHeight(dp(48));
        v.setPadding(dp(18), 0, dp(18), 0);
        return v;
    }

    public Button secondary(String value) {
        Button v = new Button(activity);
        v.setText(value);
        v.setAllCaps(false);
        v.setTextSize(15);
        v.setTextColor(ink);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setBackground(outlined(surface, 24));
        v.setMinHeight(dp(48));
        v.setPadding(dp(16), 0, dp(16), 0);
        return v;
    }

    public Button textButton(String value) {
        Button v = new Button(activity);
        v.setText(value);
        v.setAllCaps(false);
        v.setTextSize(14);
        v.setTextColor(accent);
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setBackgroundColor(Color.TRANSPARENT);
        v.setMinHeight(dp(48));
        v.setPadding(dp(10), 0, dp(10), 0);
        return v;
    }

    public LinearLayout card() {
        LinearLayout v = column();
        v.setBackground(outlined(surface, 16));
        v.setPadding(dp(16), dp(16), dp(16), dp(16));
        return v;
    }

    public FrameLayout screen(LinearLayout content, View floatingAction) {
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(bg);
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        content.setPadding(dp(20), dp(18), dp(20), dp(floatingAction == null ? 28 : 104));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (floatingAction != null) {
            FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, dp(56));
            p.gravity = Gravity.BOTTOM | Gravity.END;
            p.setMargins(dp(20), dp(20), dp(20), dp(24));
            root.addView(floatingAction, p);
        }
        return root;
    }

    public void header(LinearLayout parent, String symbol, String title, String subtitle) {
        LinearLayout top = row();
        TextView tile = text(symbol, 18, Color.WHITE, true);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(shape(accent, 12));
        top.addView(tile, new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout words = column();
        words.setPadding(dp(12), 0, 0, 0);
        words.addView(text(title, 22, ink, true));
        words.addView(text(subtitle, 13, muted, false));
        top.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        parent.addView(top);
        space(parent, 22);
    }

    public LinearLayout summary(LinearLayout parent, String label, String value, String note) {
        LinearLayout box = column();
        box.setBackground(shape(accent, 20));
        box.setPadding(dp(20), dp(18), dp(20), dp(18));
        TextView l = text(label.toUpperCase(), 11, Color.argb(220, 255, 255, 255), true);
        l.setLetterSpacing(0.08f);
        box.addView(l);
        TextView v = text(value, 30, Color.WHITE, true);
        v.setPadding(0, dp(4), 0, 0);
        box.addView(v);
        if (note != null && !note.isEmpty()) {
            TextView n = text(note, 13, Color.argb(225, 255, 255, 255), false);
            n.setPadding(0, dp(4), 0, 0);
            box.addView(n);
        }
        parent.addView(box, matchWrap());
        space(parent, 20);
        return box;
    }

    public void section(LinearLayout parent, String title, String action, View.OnClickListener listener) {
        LinearLayout line = row();
        line.addView(text(title, 17, ink, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (action != null) {
            Button b = textButton(action);
            b.setOnClickListener(listener);
            line.addView(b);
        }
        parent.addView(line);
        space(parent, 8);
    }

    public LinearLayout listRow(String leading, String title, String subtitle, String trailing, int trailingColor) {
        LinearLayout row = row();
        row.setBackground(outlined(surface, 16));
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setMinimumHeight(dp(68));
        TextView tile = text(leading, 15, accent, true);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(shape(withAlpha(accent, dark ? 52 : 28), 12));
        row.addView(tile, new LinearLayout.LayoutParams(dp(42), dp(42)));
        LinearLayout words = column();
        words.setPadding(dp(12), 0, dp(8), 0);
        words.addView(text(title, 15, ink, true));
        if (subtitle != null && !subtitle.isEmpty()) words.addView(text(subtitle, 13, muted, false));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (trailing != null && !trailing.isEmpty()) {
            TextView t = text(trailing, 14, trailingColor, true);
            t.setGravity(Gravity.END);
            row.addView(t);
        }
        return row;
    }

    public LinearLayout empty(String title, String message) {
        LinearLayout box = column();
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(20), dp(34), dp(20), dp(34));
        TextView mark = text("○", 30, accent, false);
        mark.setGravity(Gravity.CENTER);
        box.addView(mark);
        TextView t = text(title, 16, ink, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, dp(8), 0, 0);
        box.addView(t);
        TextView m = text(message, 14, muted, false);
        m.setGravity(Gravity.CENTER);
        m.setPadding(0, dp(4), 0, 0);
        box.addView(m);
        return box;
    }

    public Button fab(String value) {
        Button v = primary("+  " + value);
        v.setTextSize(15);
        v.setElevation(dp(4));
        return v;
    }

    public void add(LinearLayout parent, View child) {
        parent.addView(child, matchWrap());
    }

    public void add(LinearLayout parent, View child, int topDp) {
        LinearLayout.LayoutParams p = matchWrap();
        p.topMargin = dp(topDp);
        parent.addView(child, p);
    }

    public LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    public void space(LinearLayout parent, int dpValue) {
        View v = new View(activity);
        parent.addView(v, new LinearLayout.LayoutParams(1, dp(dpValue)));
    }

    public void toast(String message) {
        Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
    }

    public int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }
}
