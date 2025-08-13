package com.schoolkitug.riddlegame;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 3000; // 3 seconds

    private ImageView logoIcon;
    private TextView appTitle, tagline;
    private ProgressBar loadingProgress;
    private View backgroundGradient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Hide status bar for immersive experience
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        );

        initViews();
        startAnimations();

        // Navigate to MainActivity after splash duration
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();

            // Add transition animation
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DURATION);
    }

    private void initViews() {
        logoIcon = findViewById(R.id.logo_icon);
        appTitle = findViewById(R.id.app_title);
        tagline = findViewById(R.id.tagline);
        loadingProgress = findViewById(R.id.loading_progress);
        backgroundGradient = findViewById(R.id.background_gradient);

        // Set initial states for animations
        logoIcon.setScaleX(0f);
        logoIcon.setScaleY(0f);
        logoIcon.setAlpha(0f);

        appTitle.setTranslationY(100f);
        appTitle.setAlpha(0f);

        tagline.setTranslationY(50f);
        tagline.setAlpha(0f);

        loadingProgress.setAlpha(0f);
    }

    private void startAnimations() {
        // Logo animation - scale and fade in
        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(logoIcon, "scaleX", 0f, 1.2f, 1f);
        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(logoIcon, "scaleY", 0f, 1.2f, 1f);
        ObjectAnimator logoAlpha = ObjectAnimator.ofFloat(logoIcon, "alpha", 0f, 1f);

        AnimatorSet logoSet = new AnimatorSet();
        logoSet.playTogether(logoScaleX, logoScaleY, logoAlpha);
        logoSet.setDuration(800);
        logoSet.setInterpolator(new AccelerateDecelerateInterpolator());

        // Title animation - slide up and fade in
        ObjectAnimator titleTranslation = ObjectAnimator.ofFloat(appTitle, "translationY", 100f, 0f);
        ObjectAnimator titleAlpha = ObjectAnimator.ofFloat(appTitle, "alpha", 0f, 1f);

        AnimatorSet titleSet = new AnimatorSet();
        titleSet.playTogether(titleTranslation, titleAlpha);
        titleSet.setDuration(600);
        titleSet.setStartDelay(400);
        titleSet.setInterpolator(new AccelerateDecelerateInterpolator());

        // Tagline animation - slide up and fade in
        ObjectAnimator taglineTranslation = ObjectAnimator.ofFloat(tagline, "translationY", 50f, 0f);
        ObjectAnimator taglineAlpha = ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f);

        AnimatorSet taglineSet = new AnimatorSet();
        taglineSet.playTogether(taglineTranslation, taglineAlpha);
        taglineSet.setDuration(500);
        taglineSet.setStartDelay(800);
        taglineSet.setInterpolator(new AccelerateDecelerateInterpolator());

        // Progress bar animation - fade in
        ObjectAnimator progressAlpha = ObjectAnimator.ofFloat(loadingProgress, "alpha", 0f, 1f);
        progressAlpha.setDuration(400);
        progressAlpha.setStartDelay(1200);

        // Start all animations
        logoSet.start();
        titleSet.start();
        taglineSet.start();
        progressAlpha.start();

        // Animate progress bar
        simulateLoading();
    }

    private void simulateLoading() {
        // Simulate loading progress
        new Handler().postDelayed(() -> {
            ObjectAnimator progressAnimator = ObjectAnimator.ofInt(loadingProgress, "progress", 0, 100);
            progressAnimator.setDuration(1500);
            progressAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            progressAnimator.start();
        }, 1300);
    }
}
