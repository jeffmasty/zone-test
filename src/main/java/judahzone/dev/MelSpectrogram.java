package judahzone.dev;

import be.tarsos.dsp.util.fft.WindowFunction;

/**
 * Compute mel spectrogram frames from time-domain frames using FFZ.
 * Reuses buffers to avoid allocations. Not RT-safe if you allocate or block.
 */
public class MelSpectrogram {
    private final FFZ fft;
    private final MelFilterBank melFilter;
    private final float[] power; // length = nFftBins
    private final float[] phase; // dummy phase array reused
    private final int fftSize;

    /**
     * @param fftSize must match FFZ size (power array length will be fftSize/2 + 1)
     * @param nMels number of mel bands
     * @param sampleRate sample rate in Hz
     * @param windowFunction optional WindowFunction (can be null)
     * @param fmin minimum mel freq (e.g. 0)
     * @param fmax maximum mel freq (e.g. sampleRate/2)
     */
    public MelSpectrogram(int fftSize, int nMels, float sampleRate, WindowFunction windowFunction, float fmin, float fmax) {
        this.fftSize = fftSize;
        this.fft = new FFZ(fftSize, windowFunction);
        this.melFilter = new MelFilterBank(nMels, fftSize, sampleRate, fmin, fmax);
        this.power = new float[melFilter.nFftBins];
        this.phase = new float[melFilter.nFftBins];
    }

    /**
     * Compute mel energies in-place. The provided frame[] is modified by FFZ.realForward.
     * - frame length must equal fftSize
     * - melOut length must equal melFilter.nMels
     * - No allocations inside this method beyond primitive math
     *
     * @param frame time-domain frame (in-place)
     * @param melOut output mel energies (will be overwritten)
     * @param toLog if true, convert energies to 10*log10( max(eps, energy) )
     */
    public void computeInPlace(final float[] frame, final float[] melOut, boolean toLog) {
        if (frame.length != fftSize) throw new IllegalArgumentException("frame length must be " + fftSize);
        if (melOut.length != melFilter.nMels) throw new IllegalArgumentException("melOut length must be " + melFilter.nMels);

        // forward transform (applies window if configured)
        fft.forwardTransform(frame);

        // extract power (magnitude) into preallocated arrays
        fft.powerAndPhaseFromFFT(frame, power, phase);

        // apply mel filterbank: mel[m] = sum_k weights[m][k] * power[k]
        for (int m = 0; m < melFilter.nMels; m++) {
            float sum = 0f;
            float[] w = melFilter.weights[m];
            // Manual loop for performance, no bounds checks beyond array sizes
            for (int k = 0; k < power.length; k++) {
                float wk = w[k];
                if (wk != 0f) sum += wk * power[k];
            }
            melOut[m] = sum;
        }

        if (toLog) {
            final float eps = 1e-10f;
            for (int m = 0; m < melOut.length; m++) {
                // convert to dB: 10 * log10( val )
                float v = melOut[m];
                if (v < eps) v = eps;
                melOut[m] = (float) (10.0 * Math.log10(v));
            }
        }
    }

    /**
     * Safe convenience method that copies input into an internal buffer and preserves the original.
     */
    public void computeFromCopy(final float[] inFrame, final float[] melOut, boolean toLog) {
        if (inFrame.length != fftSize) throw new IllegalArgumentException("frame length must be " + fftSize);
        float[] scratch = new float[fftSize];
        System.arraycopy(inFrame, 0, scratch, 0, fftSize);
        computeInPlace(scratch, melOut, toLog);
    }
}
