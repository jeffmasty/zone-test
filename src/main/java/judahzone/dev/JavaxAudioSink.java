package judahzone.dev;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

import judahzone.util.RTLogger;
import judahzone.util.WavConstants;

/**
 * Real-time audio output sink using Java's javax.sound.sampled API.
 *
 * Converts stereo float arrays (normalized -1.0 to +1.0) to PCM16 interleaved
 * byte format and writes to a system audio device via {@link SourceDataLine}.
 *
 * <p><b>Lifecycle:</b>
 * <ul>
 *   <li>Lazy initialization: audio line opens on first {@link #write(float[], float[], int)} call</li>
 *   <li>Format fixed at construction: sample rate, bit depth, and channel count from {@link WavConstants}</li>
 *   <li>Graceful shutdown via {@link #close()} (implements {@link AutoCloseable})</li>
 * </ul>
 *
 * <p><b>Thread-safety:</b> Not thread-safe; call from a single audio thread.
 *
 * <p><b>Usage:</b>
 * <pre>{@code
 * try (JavaxAudioSink sink = new JavaxAudioSink()) {
 *     sink.write(leftChannel, rightChannel, frameCount);
 * }
 * }</pre>
 *
 * @see judahzone.util.WavConstants
 * @see javax.sound.sampled.SourceDataLine
 */

public class JavaxAudioSink implements AudioOutput, AutoCloseable {
    private final AudioFormat format;
    private SourceDataLine line;
    private final int frameBytes;

    public JavaxAudioSink() {
        format = new AudioFormat(WavConstants.S_RATE, WavConstants.VALID_BITS,
                                 WavConstants.STEREO, true, false);
        frameBytes = (WavConstants.SAMPLE_BYTES) * WavConstants.STEREO;
    }

    private void ensureLineOpen(int jack) {
        if (line != null && line.isOpen()) return;
        try {
            int bufferBytes = jack * frameBytes;
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, format, bufferBytes * 4);
            line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(format, Math.max(bufferBytes, (line != null ? line.getBufferSize() : bufferBytes)));
            line.start();
        } catch (Throwable t) {
            RTLogger.warn(this, t);
        }
    }

    /**Converts and writes stereo audio to the output device.
     * Clamps float values to [-1.0, 1.0] and converts to signed 16-bit PCM.
     * Handles partial writes and suppresses exceptions internally.*/
    @Override
    public void write(float[] left, float[] right, int nframes) {
        if (left == null || right == null) return;
        ensureLineOpen(Math.max(1, nframes));
        if (line == null) return;

        // convert segment to interleaved PCM16 bytes
        byte[] out = new byte[nframes * frameBytes];
        int j = 0;
        for (int i = 0; i < nframes; i++) {
            short ls = floatToPcm16(left[i]);
            short rs = floatToPcm16(right[i]);
            out[j++] = (byte) (ls & 0xFF);
            out[j++] = (byte) ((ls >> 8) & 0xFF);
            out[j++] = (byte) (rs & 0xFF);
            out[j++] = (byte) ((rs >> 8) & 0xFF);
        }

        int written = 0;
        while (written < out.length) {
            try {
                int w = line.write(out, written, out.length - written);
                if (w <= 0) break;
                written += w;
            } catch (Throwable t) {
                RTLogger.warn(this, t);
                break;
            }
        }
    }

    /** @return input clamped to [-1.0, 1.0] then converted to signed 16-bit PCM. */
    public static short floatToPcm16(float f) {
    	return (short) Math.round(Short.MAX_VALUE * Math.min(Math.max(f, -1f), 1f));
    }

    /** Flushes, stops, and closes the audio line. Safe to call multiple times. */
    @Override public void close() {
        try {
            if (line != null) {
                try { line.flush(); } catch (Throwable ignored) {}
                try { line.stop(); } catch (Throwable ignored) {}
                try { line.close(); } catch (Throwable ignored) {}
            }
        } finally {
            line = null;
        }
    }
}
