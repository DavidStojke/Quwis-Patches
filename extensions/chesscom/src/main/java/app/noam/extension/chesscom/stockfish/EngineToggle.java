package app.noam.extension.chesscom.stockfish;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.noam.extension.chesscom.Features;
import app.noam.extension.chesscom.Utils;
import app.noam.extension.chesscom.theme.Accent;

/**
 * A round "SF" button that shows and hides the Stockfish arrows. The engine keeps running in the
 * background either way. It is added to the window of every screen the app shows. Lit in the
 * accent colour while the arrows are shown, grey while they are hidden.
 */
public final class EngineToggle {
    private static final String TAG = "morphe_engine_toggle";
    private static final int SIZE_DP = 44;
    /** Above the app's bottom bar, so the button never covers its buttons. */
    private static final int BOTTOM_DP = 96;
    private static final int SIDE_DP = 16;
    private static final int OFF_COLOR = 0xFF7A7A7A;

    private EngineToggle() {}

    /** Called each time a screen resumes; adds the button once per window. */
    public static void onActivityResumed(Activity activity) {
        if (!Features.stockfishPatched() || !Features.isEnabled(Features.STOCKFISH)) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;

        View existing = root.findViewWithTag(TAG);
        if (existing != null) {
            refresh((TextView) existing);
            return;
        }
        TextView button = create(activity, root);
        root.addView(button);
    }

    private static TextView create(Activity activity, FrameLayout root) {
        TextView button = new TextView(activity);
        button.setTag(TAG);
        button.setText("SF");
        button.setTextColor(Color.WHITE);
        button.setTextSize(13);
        button.setGravity(Gravity.CENTER);
        button.setContentDescription("Stockfish engine");
        button.setElevation(Utils.dp(6));
        button.setOnClickListener(view -> {
            boolean shown = !Analysis.arrowsShown();
            Analysis.setArrowsShown(shown);
            refresh(button);
            Utils.log("Stockfish arrows " + (shown ? "shown" : "hidden") + " from the on-screen button");
        });

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
            Utils.dp(SIZE_DP), Utils.dp(SIZE_DP), Gravity.BOTTOM | Gravity.END);
        params.setMargins(0, 0, Utils.dp(SIDE_DP), Utils.dp(BOTTOM_DP));
        button.setLayoutParams(params);
        refresh(button);
        return button;
    }

    /** Paints the button for the engine's current state. */
    private static void refresh(TextView button) {
        boolean on = Analysis.arrowsShown();
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(on ? Accent.current() : OFF_COLOR);
        button.setBackground(circle);
        button.setAlpha(on ? 1f : 0.7f);
        button.setContentDescription(on ? "Hide Stockfish arrows" : "Show Stockfish arrows");
    }
}
