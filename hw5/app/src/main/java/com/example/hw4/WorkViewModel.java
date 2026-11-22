
package com.example.hw4;

import android.app.Application;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

public class WorkViewModel extends AndroidViewModel {

    public final MutableLiveData<String> phase =
            new MutableLiveData<>("idle");

    public final MutableLiveData<Integer> progress =
            new MutableLiveData<>(0);

    private Thread worker;
    private volatile boolean cancelled = false;

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private MediaPlayer mediaPlayer;

    public WorkViewModel(@NonNull Application application) {
        super(application);
    }

    // 開始背景音樂
    private void startMusic() {
        stopMusic();

        mediaPlayer = MediaPlayer.create(
                getApplication(),
                R.raw.background_music
        );

        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        }
    }

    // 停止背景音樂
    private void stopMusic() {
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    public synchronized void startWork() {

        if (worker != null && worker.isAlive()) {
            return;
        }

        cancelled = false;
        progress.setValue(0);
        phase.setValue("preparing");

        // 開始播放音樂
        startMusic();

        worker = new Thread(() -> {
            try {
                // 第一階段：準備中
                for (int i = 0; i < 10; i++) {
                    if (Thread.currentThread().isInterrupted()
                            || cancelled) {
                        return;
                    }

                    SystemClock.sleep(200);
                }

                if (cancelled) {
                    return;
                }

                mainHandler.post(() ->
                        phase.setValue("working"));

                // 第二階段：背景工作
                for (int i = 1; i <= 100; i++) {

                    if (Thread.currentThread().isInterrupted()
                            || cancelled) {
                        return;
                    }

                    final int value = i;

                    mainHandler.post(() -> {
                        if (!cancelled) {
                            progress.setValue(value);
                        }
                    });

                    SystemClock.sleep(80);
                }

                if (!cancelled) {
                    mainHandler.post(() -> {
                        progress.setValue(100);
                        phase.setValue("finished");
                    });
                }

            } finally {
                synchronized (WorkViewModel.this) {
                    worker = null;
                }

                mainHandler.post(() -> {
                    if (cancelled) {
                        stopMusic();
                    } else {
                        stopMusic();
                    }
                });
            }
        });

        worker.start();
    }

    // 取消背景工作
    public synchronized void cancelWork() {
        cancelled = true;

        if (worker != null) {
            worker.interrupt();
            worker = null;
        }

        phase.setValue("cancelled");

        // 立即停止音樂
        mainHandler.post(this::stopMusic);
    }

    @Override
    protected void onCleared() {
        cancelWork();
        mainHandler.post(this::stopMusic);
        super.onCleared();
    }
}


