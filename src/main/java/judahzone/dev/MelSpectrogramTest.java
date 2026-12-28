package judahzone.dev;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MelSpectrogramTest {

    private static final float EPS = 1e-6f;

    private int fftSize;
    private int nMels;
    private float sampleRate;
    private float fmin;
    private float fmax;

    @BeforeEach
    void setup() {
        fftSize = 1024;
        nMels = 40;
        sampleRate = 44100f;
        fmin = 0f;
        fmax = sampleRate / 2f;
    }

    private float[] sineFrame(float freq) {
        float[] frame = new float[fftSize];
        double twoPiF = 2.0 * Math.PI * freq;
        for (int n = 0; n < fftSize; n++) {
            frame[n] = (float) Math.sin(twoPiF * n / sampleRate);
        }
        return frame;
    }

    private int dominantIndex(float[] arr) {
        int idx = 0;
        float max = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
                idx = i;
            }
        }
        return idx;
    }

    @Test
    void testComputeProducesNonZeroAndSizes() {
        MelSpectrogram ms = new MelSpectrogram(fftSize, nMels, sampleRate, null, fmin, fmax);
        float[] frame = sineFrame(440f);
        float[] melOut = new float[nMels];

        ms.computeInPlace(frame, melOut, false);

        // basic sanity: correct length and energy present
        assertEquals(nMels, melOut.length);
        float sum = 0f;
        for (float v : melOut) sum += Math.abs(v);
        assertTrue(sum > 0f, "Mel energies should be non-zero for a sine");
    }

    @Test
    void testDominantMelBandMatchesFrequency() {
        float freq = 440f;
        MelSpectrogram ms = new MelSpectrogram(fftSize, nMels, sampleRate, null, fmin, fmax);
        float[] frame = sineFrame(freq);
        float[] melOut = new float[nMels];
        ms.computeFromCopy(frame, melOut, false);

        // build a MelFilterBank to predict which mel band should contain energy
        MelFilterBank mf = new MelFilterBank(nMels, fftSize, sampleRate, fmin, fmax);

        // map freq to fft bin like MelFilterBank does
        int bin = (int) Math.floor((fftSize + 1) * freq / sampleRate);
        if (bin < 0) bin = 0;
        if (bin >= mf.nFftBins) bin = mf.nFftBins - 1;

        // find mel band with largest weight at that bin (expected band)
        int expectedMel = 0;
        float bestW = -1f;
        for (int m = 0; m < mf.nMels; m++) {
            float w = mf.weights[m][bin];
            if (w > bestW) {
                bestW = w;
                expectedMel = m;
            }
        }

        int actualMel = dominantIndex(melOut);

        // Allow one-band tolerance due to smoothing / spectral leakage
        assertTrue(Math.abs(expectedMel - actualMel) <= 1, "Expected mel around " + expectedMel + " but got " + actualMel);
    }

    @Test
    void testComputeFromCopyPreservesOriginal() {
        MelSpectrogram ms = new MelSpectrogram(fftSize, nMels, sampleRate, null, fmin, fmax);
        float[] original = sineFrame(1000f);
        float[] copy = new float[fftSize];
        System.arraycopy(original, 0, copy, 0, fftSize);

        float[] melOut = new float[nMels];
        ms.computeFromCopy(original, melOut, false);

        // original must remain unchanged
        for (int i = 0; i < fftSize; i++) {
            assertEquals(copy[i], original[i], EPS, "Original frame must be preserved by computeFromCopy");
        }
    }

    @Test
    void testComputeInPlaceModifiesFrame() {
        MelSpectrogram ms = new MelSpectrogram(fftSize, nMels, sampleRate, null, fmin, fmax);
        float[] frame = sineFrame(300f);
        float[] before = new float[fftSize];
        System.arraycopy(frame, 0, before, 0, fftSize);

        float[] melOut = new float[nMels];
        ms.computeInPlace(frame, melOut, false);

        boolean same = true;
        for (int i = 0; i < fftSize; i++) {
            if (Math.abs(frame[i] - before[i]) > EPS) { same = false; break; }
        }
        assertFalse(same, "computeInPlace should modify the provided frame (in-place FFT)");
    }

    @Test
    void testToLogConversionProducesFiniteValues() {
        MelSpectrogram ms = new MelSpectrogram(fftSize, nMels, sampleRate, null, fmin, fmax);
        float[] frame = sineFrame(880f);
        float[] melOut = new float[nMels];
        ms.computeFromCopy(frame, melOut, true);

        for (float v : melOut) {
            assertTrue(Float.isFinite(v), "Logged mel value must be finite");
        }
    }

    @Test
    void testInvalidLengthsThrow() {
        MelSpectrogram ms = new MelSpectrogram(fftSize, nMels, sampleRate, null, fmin, fmax);
        float[] badFrame = new float[fftSize / 2];
        float[] melOut = new float[nMels];

        assertThrows(IllegalArgumentException.class, () -> ms.computeInPlace(badFrame, melOut, false));
        assertThrows(IllegalArgumentException.class, () -> ms.computeFromCopy(badFrame, melOut, false));

        float[] badMel = new float[nMels + 1];
        float[] frame = sineFrame(440f);
        assertThrows(IllegalArgumentException.class, () -> ms.computeInPlace(frame, badMel, false));
    }
}
