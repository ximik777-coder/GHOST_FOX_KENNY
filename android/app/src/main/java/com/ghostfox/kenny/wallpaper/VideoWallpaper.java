package com.ghostfox.kenny.wallpaper;

import android.media.MediaPlayer;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public class VideoWallpaper extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new VideoEngine();
    }

    private class VideoEngine extends Engine {

        private MediaPlayer player;

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            startPlayer(holder);
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            if (player == null) {
                return;
            }
            if (visible) {
                if (!player.isPlaying()) {
                    player.start();
                }
            } else if (player.isPlaying()) {
                player.pause();
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            stopPlayer();
        }

        private void startPlayer(SurfaceHolder holder) {
            stopPlayer();
            player = MediaPlayer.create(getApplicationContext(), R.raw.kenny_loop);
            if (player == null) {
                return;
            }
            player.setSurface(holder.getSurface());
            player.setLooping(true);
            player.setVolume(0f, 0f);
            player.start();
        }

        private void stopPlayer() {
            if (player != null) {
                try {
                    player.stop();
                } catch (IllegalStateException ignored) {
                }
                player.release();
                player = null;
            }
        }
    }
}
