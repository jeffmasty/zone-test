// java
package judahzone.dev;

/**
 * Precomputed triangular mel filterbank.
 */
public class MelFilterBank {
    public final int nMels;
    public final int fftSize;
    public final int nFftBins; // = fftSize/2 + 1
    public final float sampleRate;
    public final float fmin;
    public final float fmax;
    public final float[][] weights; // [mel][bin]

    public MelFilterBank(int nMels, int fftSize, float sampleRate, float fmin, float fmax) {
        this.nMels = nMels;
        this.fftSize = fftSize;
        this.nFftBins = fftSize / 2 + 1;
        this.sampleRate = sampleRate;
        this.fmin = fmin;
        this.fmax = fmax;
        this.weights = new float[nMels][nFftBins];
        build();
    }

    private static double hzToMel(double hz) {
        return 2595.0 * Math.log10(1.0 + hz / 700.0);
    }

    private static double melToHz(double mel) {
        return 700.0 * (Math.pow(10.0, mel / 2595.0) - 1.0);
    }

    private void build() {
        // mel center freqs (nMels + 2 edges)
        double melMin = hzToMel(fmin);
        double melMax = hzToMel(fmax);
        double[] melPoints = new double[nMels + 2];
        for (int i = 0; i < melPoints.length; i++) {
            melPoints[i] = melMin + (melMax - melMin) * i / (nMels + 1);
        }
        double[] hzPoints = new double[melPoints.length];
        int[] bin = new int[melPoints.length];
        for (int i = 0; i < melPoints.length; i++) {
            hzPoints[i] = melToHz(melPoints[i]);
            // map freq to FFT bin index
            bin[i] = (int) Math.floor((fftSize + 1) * hzPoints[i] / sampleRate);
            if (bin[i] < 0) bin[i] = 0;
            if (bin[i] >= nFftBins) bin[i] = nFftBins - 1;
        }

        for (int m = 0; m < nMels; m++) {
            int left = bin[m];
            int center = bin[m + 1];
            int right = bin[m + 2];
            if (center == left) center = left + 1; // avoid divide by zero
            if (right == center) right = center + 1;
            // rising slope
            for (int k = left; k < center && k < nFftBins; k++) {
                weights[m][k] = (float) ((k - left) / (double) (center - left));
            }
            // falling slope
            for (int k = center; k < right && k < nFftBins; k++) {
                weights[m][k] = (float) ((right - k) / (double) (right - center));
            }
        }
    }
}
