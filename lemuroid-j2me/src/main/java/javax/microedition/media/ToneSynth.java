package javax.microedition.media;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import javax.microedition.media.control.ToneControl;

/** Turns MIDP tones and tone sequences into a WAV file that Android can play. */
final class ToneSynth {
    private static final int RATE = 22050;
    private static final int MAX_SAMPLES = RATE * 60;

    private ToneSynth() {
    }

    static byte[] tone(int note, int millis, int volume) {
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        append(pcm, note, millis, volume);
        return wav(pcm.toByteArray());
    }

    static byte[] sequence(byte[] seq) {
        int tempo = 30;
        int resolution = 64;
        int volume = 100;
        Map<Integer, Integer> blocks = new HashMap<Integer, Integer>();
        ByteArrayOutputStream pcm = new ByteArrayOutputStream();
        int i = 0;
        // Blocks come first: remember where each one starts and skip over it.
        while (i + 1 < seq.length && seq[i] < 0) {
            if (seq[i] == ToneControl.TEMPO) {
                tempo = seq[i + 1] & 0xFF;
            } else if (seq[i] == ToneControl.RESOLUTION) {
                resolution = seq[i + 1] & 0xFF;
            } else if (seq[i] == ToneControl.BLOCK_START) {
                int block = seq[i + 1];
                blocks.put(block, i + 2);
                while (i + 1 < seq.length && !(seq[i] == ToneControl.BLOCK_END && seq[i + 1] == block)) {
                    i += 2;
                }
            } else if (seq[i] != ToneControl.VERSION) {
                break;
            }
            i += 2;
        }
        play(seq, i, pcm, blocks, new int[] {tempo, resolution, volume}, 0);
        return wav(pcm.toByteArray());
    }

    private static void play(byte[] seq, int i, ByteArrayOutputStream pcm, Map<Integer, Integer> blocks,
            int[] state, int depth) {
        int repeat = 1;
        while (i + 1 < seq.length && pcm.size() < MAX_SAMPLES * 2) {
            byte type = seq[i];
            int value = seq[i + 1];
            i += 2;
            if (type == ToneControl.BLOCK_END) {
                return;
            } else if (type == ToneControl.SET_VOLUME) {
                state[2] = value;
            } else if (type == ToneControl.REPEAT) {
                repeat = value;
            } else if (type == ToneControl.PLAY_BLOCK) {
                Integer start = blocks.get(value);
                if (start != null && depth < 8) {
                    play(seq, start, pcm, blocks, state, depth + 1);
                }
            } else if (type >= 0 || type == ToneControl.SILENCE) {
                int resolution = Math.max(1, state[1]);
                int tempo = Math.max(5, state[0]);
                // A duration counts 1/resolution notes. A quarter note lasts 60000 / (tempo * 4) ms.
                int millis = (value & 0xFF) * 60000 / (resolution * tempo);
                for (int n = 0; n < repeat; n++) {
                    append(pcm, type, millis, state[2]);
                }
                repeat = 1;
            }
        }
    }

    private static void append(ByteArrayOutputStream pcm, int note, int millis, int volume) {
        int samples = (int) Math.min(MAX_SAMPLES, (long) Math.max(0, millis) * RATE / 1000);
        double frequency = note < 0 ? 0 : 440.0 * Math.pow(2, (note - 69) / 12.0);
        double amplitude = Math.max(0, Math.min(100, volume)) / 100.0 * 0.25 * Short.MAX_VALUE;
        for (int n = 0; n < samples; n++) {
            // A few milliseconds of fade at both ends avoid clicks between notes.
            double fade = Math.min(1.0, Math.min(n, samples - 1 - n) / 100.0);
            int v = (int) (Math.sin(2 * Math.PI * frequency * n / RATE) * amplitude * fade);
            pcm.write(v & 0xFF);
            pcm.write((v >> 8) & 0xFF);
        }
    }

    private static byte[] wav(byte[] pcm) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(pcm.length + 44);
        text(out, "RIFF");
        number(out, 36 + pcm.length, 4);
        text(out, "WAVEfmt ");
        number(out, 16, 4);
        number(out, 1, 2);
        number(out, 1, 2);
        number(out, RATE, 4);
        number(out, RATE * 2, 4);
        number(out, 2, 2);
        number(out, 16, 2);
        text(out, "data");
        number(out, pcm.length, 4);
        out.write(pcm, 0, pcm.length);
        return out.toByteArray();
    }

    private static void text(ByteArrayOutputStream out, String s) {
        for (int i = 0; i < s.length(); i++) {
            out.write(s.charAt(i));
        }
    }

    private static void number(ByteArrayOutputStream out, int value, int bytes) {
        for (int i = 0; i < bytes; i++) {
            out.write((value >> (8 * i)) & 0xFF);
        }
    }
}
