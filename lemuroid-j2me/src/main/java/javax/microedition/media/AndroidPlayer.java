package javax.microedition.media;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.util.Log;
import com.swordfish.lemuroid.j2me.J2meRuntime;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.microedition.media.control.ToneControl;
import javax.microedition.media.control.VolumeControl;

/** A MIDP player on top of the Android MediaPlayer, which reads MIDI, WAV, MP3 and AMR. */
class AndroidPlayer implements Player, VolumeControl, ToneControl {
    private static final String TAG = "J2meSound";
    private static final List<AndroidPlayer> ALL = new ArrayList<AndroidPlayer>();
    private static int counter;
    private static boolean suspended;

    private final String contentType;
    private final boolean isToneDevice;
    private final List<PlayerListener> listeners = new ArrayList<PlayerListener>();
    private File file;
    private MediaPlayer player;
    private int state = UNREALIZED;
    private int loopCount = 1;
    private int loopsLeft;
    private int level = 100;
    private boolean muted;
    private boolean resumeLater;

    AndroidPlayer(byte[] data, String contentType) throws IOException {
        this.contentType = contentType;
        this.isToneDevice = data == null;
        if (data != null) {
            store(data);
        }
        synchronized (ALL) {
            ALL.add(this);
        }
    }

    /** Silences the game while it is not on screen. */
    static void suspendAll(boolean suspend) {
        List<AndroidPlayer> copy;
        synchronized (ALL) {
            suspended = suspend;
            copy = new ArrayList<AndroidPlayer>(ALL);
        }
        for (AndroidPlayer p : copy) {
            p.suspend(suspend);
        }
    }

    private synchronized void suspend(boolean suspend) {
        if (player == null) {
            return;
        }
        if (suspend && state == STARTED && player.isPlaying()) {
            player.pause();
            resumeLater = true;
        } else if (!suspend && resumeLater) {
            resumeLater = false;
            if (state == STARTED) {
                player.start();
            }
        }
    }

    private void store(byte[] data) throws IOException {
        File dir = J2meRuntime.get().soundDirectory();
        synchronized (ALL) {
            file = new File(dir, "sound-" + (counter++));
        }
        FileOutputStream out = new FileOutputStream(file);
        try {
            out.write(data);
        } finally {
            out.close();
        }
    }

    private void checkOpen() {
        if (state == CLOSED) {
            throw new IllegalStateException("The player is closed");
        }
    }

    @Override
    public synchronized void realize() throws MediaException {
        checkOpen();
        if (state == UNREALIZED) {
            state = REALIZED;
        }
    }

    @Override
    public synchronized void prefetch() throws MediaException {
        checkOpen();
        if (state == PREFETCHED || state == STARTED) {
            return;
        }
        if (file == null) {
            // The tone device before a sequence was set.
            state = PREFETCHED;
            return;
        }
        MediaPlayer mp = new MediaPlayer();
        try {
            mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build());
            mp.setDataSource(file.getAbsolutePath());
            mp.prepare();
        } catch (IOException e) {
            mp.release();
            throw new MediaException("Cannot play " + contentType + ": " + e.getMessage());
        }
        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer finished) {
                completed(finished);
            }
        });
        player = mp;
        applyVolume();
        state = PREFETCHED;
    }

    private synchronized void completed(MediaPlayer finished) {
        if (finished != player || state != STARTED) {
            return;
        }
        notifyListeners(PlayerListener.END_OF_MEDIA, getDuration());
        if (loopCount == -1 || --loopsLeft > 0) {
            finished.seekTo(0);
            finished.start();
        } else {
            state = PREFETCHED;
        }
    }

    @Override
    public synchronized void start() throws MediaException {
        checkOpen();
        if (state == STARTED) {
            return;
        }
        prefetch();
        state = STARTED;
        loopsLeft = loopCount;
        if (player != null) {
            if (suspended) {
                resumeLater = true;
            } else {
                player.start();
            }
        }
        notifyListeners(PlayerListener.STARTED, getMediaTime());
    }

    @Override
    public synchronized void stop() throws MediaException {
        checkOpen();
        if (state != STARTED) {
            return;
        }
        resumeLater = false;
        if (player != null && player.isPlaying()) {
            player.pause();
        }
        state = PREFETCHED;
        notifyListeners(PlayerListener.STOPPED, getMediaTime());
    }

    @Override
    public synchronized void deallocate() {
        checkOpen();
        release();
        if (state > REALIZED) {
            state = REALIZED;
        }
    }

    @Override
    public synchronized void close() {
        if (state == CLOSED) {
            return;
        }
        release();
        state = CLOSED;
        if (file != null) {
            file.delete();
        }
        synchronized (ALL) {
            ALL.remove(this);
        }
        notifyListeners(PlayerListener.CLOSED, null);
    }

    private void release() {
        resumeLater = false;
        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    public synchronized long setMediaTime(long now) throws MediaException {
        checkOpen();
        if (player == null) {
            return 0;
        }
        player.seekTo((int) Math.max(0, now / 1000));
        return getMediaTime();
    }

    @Override
    public synchronized long getMediaTime() {
        return player == null ? TIME_UNKNOWN : player.getCurrentPosition() * 1000L;
    }

    @Override
    public synchronized long getDuration() {
        return player == null || player.getDuration() < 0 ? TIME_UNKNOWN : player.getDuration() * 1000L;
    }

    @Override
    public synchronized int getState() {
        return state;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public synchronized void setLoopCount(int count) {
        if (count == 0) {
            throw new IllegalArgumentException("The loop count cannot be 0");
        }
        loopCount = count;
    }

    @Override
    public synchronized void addPlayerListener(PlayerListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    @Override
    public synchronized void removePlayerListener(PlayerListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(final String event, final Object data) {
        for (final PlayerListener listener : new ArrayList<PlayerListener>(listeners)) {
            J2meRuntime.get().post(new Runnable() {
                @Override
                public void run() {
                    listener.playerUpdate(AndroidPlayer.this, event, data);
                }
            });
        }
    }

    @Override
    public Control getControl(String controlType) {
        if (controlType.endsWith("VolumeControl")) {
            return this;
        }
        if (isToneDevice && controlType.endsWith("ToneControl")) {
            return this;
        }
        return null;
    }

    @Override
    public Control[] getControls() {
        return new Control[] {this};
    }

    @Override
    public synchronized void setSequence(byte[] sequence) {
        checkOpen();
        try {
            release();
            if (file != null) {
                file.delete();
            }
            store(ToneSynth.sequence(sequence));
            state = REALIZED;
        } catch (IOException e) {
            Log.w(TAG, "Cannot store a tone sequence", e);
        }
    }

    @Override
    public synchronized void setMute(boolean mute) {
        muted = mute;
        applyVolume();
    }

    @Override
    public synchronized boolean isMuted() {
        return muted;
    }

    @Override
    public synchronized int setLevel(int newLevel) {
        level = Math.max(0, Math.min(100, newLevel));
        applyVolume();
        return level;
    }

    @Override
    public synchronized int getLevel() {
        return level;
    }

    private void applyVolume() {
        if (player != null) {
            float volume = muted ? 0f : level / 100f;
            player.setVolume(volume, volume);
        }
    }
}
