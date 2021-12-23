package de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.tracking.general;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.CountDownTimer;
import android.view.View;

import androidx.transition.TransitionManager;

import de.hsfl.ws2021mobcom.gruppe1.fitapp.R;
import de.hsfl.ws2021mobcom.gruppe1.fitapp.databinding.OverlayTrackingControlBinding;

public class TrackingControl implements View.OnClickListener {

    View.OnClickListener delegate;

    private final OverlayTrackingControlBinding controlBinding;

    boolean pauseModeHidden = false;
    Drawable pulsingIcon;
    ObjectAnimator pulsePause;

    public TrackingControl(OverlayTrackingControlBinding controlBinding) {
        this.controlBinding = controlBinding;
        controlBinding.fabMain.setOnClickListener(this);
        controlBinding.fabFinish.setOnClickListener(this);
        controlBinding.fabScrim.setOnClickListener(this);
    }

    public void updateTrackingControlState(TrackingState trackingState) {
        switch (trackingState) {
            case FINISHED:
            case INITIAL:
                TransitionManager.beginDelayedTransition(controlBinding.getRoot());
                controlBinding.fabScrim.animate().alpha(0).setDuration(300);
                controlBinding.fabScrim.setClickable(false);
                controlBinding.fabFinish.hide();
                controlBinding.fabMain
                        .setText(R.string.tracking_control_start);
                controlBinding.fabMain
                        .setIconResource(R.drawable.ic_baseline_play_arrow_24);
                controlBinding.fabMain.show();
                controlBinding.fabMain.extend();
                break;
            case ACTIVE:
                controlBinding.fabScrim.animate().alpha(0).setDuration(300);
                controlBinding.fabScrim.setClickable(false);
                controlBinding.fabFinish.hide();
                controlBinding.fabMain
                        .setIconResource(R.drawable.ic_baseline_pause_24);
                controlBinding.fabMain.shrink();
                break;
            case PAUSED:
                if (!pauseModeHidden) {
                    controlBinding.fabScrim.animate().alpha(0.3f).setDuration(400);
                    controlBinding.fabScrim.setClickable(true);
                    controlBinding.fabFinish.show();
                    controlBinding.fabMain
                            .setIconResource(R.drawable.ic_baseline_play_arrow_24);
                    controlBinding.fabMain
                            .setText(R.string.tracking_control_resume);
                    controlBinding.fabMain.extend();
                } else {
                    controlBinding.fabScrim.animate().alpha(0.0f).setDuration(400);
                    controlBinding.fabScrim.setClickable(false);
                    controlBinding.fabFinish.hide();
                    controlBinding.fabMain
                            .setIconResource(R.drawable.ic_baseline_read_more_24);
                    preparePulsingPauseIcon(controlBinding.fabMain.getIcon());
                    controlBinding.fabMain
                            .setIcon(pulsingIcon);
                    pulsePause.start();
                    controlBinding.fabMain.shrink();
                }
                break;
        }
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.fabScrim) {
            if (!pauseModeHidden) {
                pauseModeHidden = true;
                updateTrackingControlState(TrackingState.PAUSED);
            }
        } else if (pauseModeHidden) {
            pauseModeHidden = false;
            pulsePause.cancel();
            updateTrackingControlState(TrackingState.PAUSED);
        } else {
            delegate.onClick(view);
        }
    }

    private void preparePulsingPauseIcon(Drawable icon) {
        pulsingIcon = icon;
        pulsePause = ObjectAnimator.ofInt(pulsingIcon, "alpha", 0, 255);
        pulsePause.setDuration(800);
        pulsePause.setRepeatMode(ValueAnimator.REVERSE);
        pulsePause.setRepeatCount(ValueAnimator.INFINITE);
    }

    public void setOnClickListener(View.OnClickListener onClickListener) {
        delegate = onClickListener;
    }

}
