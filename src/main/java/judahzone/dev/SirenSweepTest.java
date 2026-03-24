package judahzone.dev;

import judahzone.util.Constants;
import judahzone.util.Threads;
import net.judah.sampler.SirenSynth;

/** Test rate slider sweep over 4 seconds to verify no numerical instability */
public class SirenSweepTest {

    public static void main(String[] args) {
        System.out.println("Testing SirenSynth rate slider sweep over 4 seconds...");

        SirenSynth siren = new SirenSynth(Constants.sampleRate());

        Threads.sleep(100);


        siren.start(0); // start at center rate, mode 0

        float[] left = new float[Constants.bufSize()];
        float[] right = new float[Constants.bufSize()];

        int totalBuffers = (int)(4f * Constants.sampleRate() / Constants.bufSize()); // 4 seconds
        int errors = 0;

        for (int buffer = 0; buffer < totalBuffers; buffer++) {
            // Sweep rate from -100 to +100 over 4 seconds
            float progress = (float)buffer / totalBuffers;
            int rateValue = (int)(-100 + 200 * progress);

            // Apply rate change via reflection to bypass UI
            try {
                java.lang.reflect.Method setRate = SirenSynth.class.getDeclaredMethod("setRate", int.class);
                setRate.setAccessible(true);
                setRate.invoke(siren, rateValue);
            } catch (Exception e) {
                System.err.println("Failed to set rate: " + e.getMessage());
                return;
            }

            // Clear buffers
            for (int i = 0; i < Constants.bufSize(); i++) {
                left[i] = right[i] = 0f;
            }

            // Process one buffer
            siren.process(left, right);

            // Check for numerical errors
            for (int i = 0; i < Constants.bufSize(); i++) {
                if (!Float.isFinite(left[i]) || !Float.isFinite(right[i]) ||
                    Math.abs(left[i]) > 10f || Math.abs(right[i]) > 10f) {
                    System.err.printf("ERROR at buffer %d, sample %d: L=%.3f R=%.3f (rate=%d%%)\n",
                                    buffer, i, left[i], right[i], rateValue);
                    errors++;
                    if (errors > 10) {
                        System.err.println("Too many errors, stopping test.");
                        return;
                    }
                }
            }

            // Progress report every 0.5 seconds
            if (buffer % (totalBuffers / 8) == 0) {
                float maxL = 0f, maxR = 0f;
                for (int i = 0; i < Constants.bufSize(); i++) {
                    maxL = Math.max(maxL, Math.abs(left[i]));
                    maxR = Math.max(maxR, Math.abs(right[i]));
                }
                System.out.printf("Progress: %.1fs, rate=%d%%, max levels: L=%.3f R=%.3f\n",
                                progress * 4, rateValue, maxL, maxR);
            }
        }

        if (errors == 0) {
            System.out.println("SUCCESS: No numerical errors detected over 4-second rate sweep!");
        } else {
            System.err.printf("FAILED: %d numerical errors detected.\n", errors);
        }

        siren.stop();
    }
}