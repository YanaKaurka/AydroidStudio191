package com.example.clouddb;

import android.media.MediaPlayer;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class LoadedUserDataActivity extends AppCompatActivity {

    MediaPlayer mPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        Init();

        // --- НАЧАЛО ДОБАВЛЕНИЯ ---
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Переходим на MainActivity
                android.content.Intent intent = new android.content.Intent(LoadedUserDataActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Закрываем экран загрузки, чтобы нельзя было вернуться назад
            }
        }, 3000);
    }

    private void Init() {
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        if (mPlayer != null) {
            mPlayer.setVolume(0.2f, 0.2f);
            mPlayer.setLooping(true);
            mPlayer.start();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mPlayer != null) {
            mPlayer.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.stop();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.stop();
        }
        if (mPlayer != null) {
            mPlayer.release();
            mPlayer = null;
        }
    }
}