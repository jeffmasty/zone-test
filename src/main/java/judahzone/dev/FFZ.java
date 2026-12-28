package judahzone.dev;
/*
*      _______                       _____   _____ _____
*     |__   __|                     |  __ \ / ____|  __ \
*        | | __ _ _ __ ___  ___  ___| |  | | (___ | |__) |
*        | |/ _` | '__/ __|/ _ \/ __| |  | |\___ \|  ___/
*        | | (_| | |  \__ \ (_) \__ \ |__| |____) | |
*        |_|\__,_|_|  |___/\___/|___/_____/|_____/|_|
*
* -------------------------------------------------------------
*
* TarsosDSP is developed by Joren Six at IPEM, University Ghent
*
* -------------------------------------------------------------
*
*  Info: http://0110.be/tag/TarsosDSP
*  Github: https://github.com/JorenSix/TarsosDSP
*  Releases: http://0110.be/releases/TarsosDSP/
*
*  TarsosDSP includes modified source code by various authors,
*  for credits and info, see README.
*
*/

import be.tarsos.dsp.util.fft.FloatFFT;
import be.tarsos.dsp.util.fft.WindowFunction;

/**
 * Wrapper for calling a hopefully Fast Fourier transform. Makes it easy to
 * switch FFT algorithm with minimal overhead.
 * Support for window functions is also present.
 *
 * @author Joren Six
 */
public class FFZ {

	/**
	 * Forward FFT.
	 */
	private final FloatFFT fft;
	private final WindowFunction windowFunction;
	private final int fftSize;
	private final float inverseSize;
	private final float[] window;

	/**
	 * Create a new fft
	 * @param size of this size
	 */
	public FFZ(final int size) {
		this(size,null);
	}

	/**
	 * Create a new fft of the specified size. Apply the specified window on the samples before a forward transform.
	 * arning: the window is not applied in reverse when a backwards transform is requested.
	 * @param size The size of the fft.
	 * @param windowFunction Apply the specified window on the samples before a forward transform.
	 * arning: the window is not applied in reverse when a backwards transform is requested.
	 */
	public FFZ(final int size, final WindowFunction windowFunction){
		fft = new FloatFFT(size);
		fftSize = size;
		inverseSize = 1.0f / size;
		this.windowFunction = windowFunction;
		if(windowFunction==null)
			window = null;
		else
		   window = windowFunction.generateCurve(size);
	}

	/**
	 * Computes forward real DFT in-place.
	 * @param data The first {@code fftSize} samples must contain the time-domain signal;
	 */
	public void forwardTransform(final float[] data) {
		if (window != null) {
			float [] window = this.window;
			int len = Math.min(window.length, data.length);
			for(int i = 0 ; i < len; i++)
				data[i] = data[i] * window[i];
		}
		fft.realForward(data);
	}

	/**do a complex forward transform, applying the window if any.
	 * Complex number is stored as two float values in sequence:
	 * the real and imaginary part, i.e. the size of the input array must be greater or equal 2*n.
	 * The physical layout of the input data has to be as follows:<br>
     * <pre>
     * a[2*k] = Re[k],
     * a[2*k+1] = Im[k], 0&lt;=k&lt;n
     * </pre>
     * 	 * @param data do a complex forward transform on these complex numbers */
	public void complexForwardTransform(final float[] data) {
        if (data.length < 2 * window.length)
            throw new IllegalArgumentException("data length must be >= 2 * fft size");
		if (window != null) {
	        for (int i = 0; i < window.length; i++) {
	            int ri = i * 2;
	            data[ri] *= window[i];
	            data[ri + 1] *= window[i];
	        }
	    }
	    fft.complexForward(data);
	}

	/**
	 * Computes inverse DFT.
	 * Warning, does not reverse the window function.
	 * @param data
	 *            data to transform
	 */
	public void backwardsTransform(final float[] data) {
		fft.realInverse(data, true);
	}

	/**
	 * Calculate the frequency of the bin.
	 * @param binIndex The index of the bin.
	 * @param sampleRate The sample rate of the audio.
	 * @return The frequency in Hz of the bin.
	 */
	public double binToHz(final int binIndex, final float sampleRate) {
		return binIndex * sampleRate / (double) fftSize;
	}

	/**
	 * The size of the fft.
	 * @return The size of the fft.
	 */
	public int size(){
		return fftSize;
	}

	/**
	 * Returns the modulus of the element at index bufferCount. The modulus,
	 * magnitude or absolute value is (a²+b²) ^ 0.5 with a being the real part
	 * and b the imaginary part of a complex number.
	 *
	 * @param data
	 *            The FFT transformed data.
	 * @param index
	 *            The index of the element.
	 * @return The modulus, magnitude or absolute value of the element at index
	 *         bufferCount
	 */
	public float modulus(final float[] data, final int index) {
		final int realIndex = 2 * index;
		final int imgIndex =  2 * index + 1;
		final float modulus = data[realIndex] * data[realIndex] + data[imgIndex] * data[imgIndex];
		return (float) Math.sqrt(modulus);
	}

	/**
	 * Calculates the the modulus for each element in data and stores the result
	 * in amplitudes.
	 *
	 * @param data
	 *            The input data.
	 * @param amplitudes
	 *            The output modulus info or amplitude.
	 */
	public void modulus(final float[] data, final float[] amplitudes) {
		assert data.length / 2 == amplitudes.length;
		for (int i = 0; i < amplitudes.length; i++) {
			amplitudes[i] = modulus(data, i);
		}
	}

	/**
	 * Computes an FFT and converts the results to polar coordinates (power and
	 * phase). Both the power and phase arrays must be the same length, data
	 * should be double the length.
	 *
	 * @param data
	 *            The input audio signal.
	 * @param power
	 *            The power (modulus) of the data.
	 * @param phase
	 *            The phase of the data
	 */
	public void powerPhaseFFT(float[] data,float[] power, float[] phase) {
		assert data.length / 2 == power.length;
		assert data.length / 2 == phase.length;
		if(windowFunction!=null){
			windowFunction.apply(data);
		}
		fft.realForward(data);
		powerAndPhaseFromFFT(data, power, phase);
	}


	/**
	 * Returns magnitude (or power) and phase for the FFT transformed data.
	 *
	 * This method expects the packed real-FFT output produced by JTransforms
	 * FloatFFT.realForward(float[]). The layout is in-place with length ==
	 * fftSize. The packing is:
	 *  - data[0] = Re(0) (DC)
	 *  - data[1] = Re(N/2) (Nyquist) when N is even
	 *  - for k = 1 .. N/2-1: Re(k) = data[2*k], Im(k) = data[2*k+1]
	 *
	 * The power and phase arrays must have length N/2 + 1 (number of positive
	 * frequency bins including DC and Nyquist).
	 *
	 * The returned magnitudes are normalized by 1/N (inverseSize). For
	 * positive-frequency bins (1..N/2-1) an extra factor of 2 is applied to
	 * conserve signal energy between time and frequency domains (common
	 * convention for single-sided spectra).
	 *
	 * @param data The FFT transformed data (packed, length == fftSize)
	 * @param power Output array for magnitudes/power (length == fftSize/2 + 1)
	 * @param phase Output array for phases (length == fftSize/2 + 1)
	 */
	public void powerAndPhaseFromFFT(float[] data, float[] power, float[] phase) {
		int expected = fftSize / 2 + 1;
        assert power.length == expected : "Power array must have length fftSize/2 + 1";

        // DC bin (k=0)
        phase[0] = 0f;
        float dc = data[0];
        power[0] = Math.abs(dc) * inverseSize; // DC does not get doubled

        final int nyquistIndex = fftSize / 2; // k = N/2
        // If fftSize is even, Nyquist is stored in data[1]
        if (fftSize % 2 == 0) {
            float ny = data[1];
            power[nyquistIndex] = Math.abs(ny) * inverseSize; // Nyquist not doubled
            phase[nyquistIndex] = 0f;
        }

        // Positive frequency bins 1 .. N/2-1
        for (int k = 1; k < expected - (fftSize % 2 == 0 ? 1 : 0); k++) {
            int realIndex = 2 * k;
            int imgIndex = 2 * k + 1;
            float re = data[realIndex];
            float im = data[imgIndex]; // if (imgIndex >= data.length) "FFT packed data too small for bin " + k
            float mag = (float) Math.hypot(re, im);
            // single-sided spectrum normalization: multiply positive freqs by 2/N
            power[k] = mag * (2f * inverseSize);
            phase[k] = (float) Math.atan2(im, re);
        }
    }

	/**
	 * Beatroot expects a different first power element
	 * @param data The FFT transformed data.
	 * @param power The array where the magnitudes or powers are going to be stored. It is half the length of data (FFT size).
	 * @param phase The array where the phases are going to be stored. It is half the length of data (FFT size).

	 */
	public void powerPhaseFFTBeatRootOnset(float[] data,float[] power, float[] phase) {
		powerPhaseFFT(data, power, phase);
		power[0] = (float) Math.sqrt(data[0] * data[0] + data[1] * data[1]);
	}

	/**
	 * Multiplies to arrays containing imaginary numbers. The data in the first argument
	 * is modified! The real part is stored at <code>2*i</code>, the imaginary part <code>2*i+i</code>
	 * @param data The array with imaginary numbers that is modified.
	 * @param other The array with imaginary numbers that is not modified.
	 * Data and other need to be the same length.
	 */
	public void multiply(float[] data, float[] other){
		assert data.length == other.length;
		if(data.length!=other.length){
			throw new IllegalArgumentException("Both arrays with imaginary numbers shouldb e of equal length");
		}
		for (int i = 1; i < data.length-1; i+=2) {
			int realIndex = i;
			int imgIndex = i + 1;
			float tempReal = data[realIndex] * other[realIndex] + -1 * data[imgIndex] * other[imgIndex];
			float tempImg = data[realIndex] * other[imgIndex] + data[imgIndex] * other[realIndex];
			data[realIndex] = tempReal;
			data[imgIndex] = tempImg;
			//fix by perfecthu
			//data[realIndex] = data[realIndex] * other[realIndex] + -1 * data[imgIndex] * other[imgIndex];
			//data[imgIndex] = data[realIndex] * other[imgIndex] + data[imgIndex] * other[realIndex];
			}
	}
}