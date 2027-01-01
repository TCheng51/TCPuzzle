package com.example.tcpuzzle;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Build;

final class ActivityTransitions {

    private ActivityTransitions() {
    }

    static void startWithTransition(Activity activity, Intent intent, int enterAnim, int exitAnim) {
        ActivityOptions options = ActivityOptions.makeCustomAnimation(activity, enterAnim, exitAnim);
        activity.startActivity(intent, options.toBundle());
    }

    static void finishWithTransition(Activity activity, int enterAnim, int exitAnim) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            activity.overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, enterAnim, exitAnim);
            activity.finish();
        } else {
            activity.finish();
            applyLegacyTransition(activity, enterAnim, exitAnim);
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyLegacyTransition(Activity activity, int enterAnim, int exitAnim) {
        activity.overridePendingTransition(enterAnim, exitAnim);
    }
}
