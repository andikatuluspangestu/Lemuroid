package javax.microedition.media;

import com.swordfish.lemuroid.j2me.J2meRuntime;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class Manager {
    public static final String TONE_DEVICE_LOCATOR = "device://tone";

    private static final String[] TYPES = {
        "audio/midi", "audio/x-wav", "audio/wav", "audio/mpeg", "audio/amr", "audio/x-tone-seq"
    };

    private Manager() {
    }

    public static Player createPlayer(InputStream stream, String type) throws IOException, MediaException {
        if (stream == null) {
            throw new IllegalArgumentException("No stream");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = stream.read(buffer)) >= 0) {
            out.write(buffer, 0, n);
        }
        byte[] data = out.toByteArray();
        if ("audio/x-tone-seq".equals(type)) {
            data = ToneSynth.sequence(data);
        }
        return new AndroidPlayer(data, type);
    }

    public static Player createPlayer(String locator) throws IOException, MediaException {
        if (TONE_DEVICE_LOCATOR.equals(locator)) {
            return new AndroidPlayer(null, "audio/x-tone-seq");
        }
        if (locator != null && locator.startsWith("resource:")) {
            InputStream in = J2meRuntime.get().openResource(locator.substring("resource:".length()));
            if (in != null) {
                try {
                    return createPlayer(in, null);
                } finally {
                    in.close();
                }
            }
        }
        throw new MediaException("Unsupported locator: " + locator);
    }

    public static void playTone(int note, int duration, int volume) throws MediaException {
        if (note < 0 || note > 127 || duration <= 0) {
            throw new IllegalArgumentException();
        }
        try {
            Player player = new AndroidPlayer(ToneSynth.tone(note, duration, volume), "audio/x-wav");
            player.addPlayerListener(new PlayerListener() {
                @Override
                public void playerUpdate(Player p, String event, Object eventData) {
                    if (END_OF_MEDIA.equals(event)) {
                        p.close();
                    }
                }
            });
            player.start();
        } catch (IOException e) {
            throw new MediaException(e.getMessage());
        }
    }

    public static String[] getSupportedContentTypes(String protocol) {
        return TYPES.clone();
    }

    public static String[] getSupportedProtocols(String contentType) {
        return new String[] {"resource", "device"};
    }

    /** Runtime hook: silences every player while the game is in the background. */
    public static void internalSuspend(boolean suspend) {
        AndroidPlayer.suspendAll(suspend);
    }
}
