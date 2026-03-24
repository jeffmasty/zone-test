package judahzone.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import judahzone.fx.Gain;
import judahzone.util.AudioMetrics;
import judahzone.util.Constants;

public class PanTest {

	int size = Constants.bufSize();

	float[] mono = new float[size];
	float[] left = new float[size];
	float[] right = new float[size];

	// Synthetic test signal:
	static void synthetic(float[] mono) {
		Arrays.fill(mono, -0.5f);
	}

	Gain pan;

	@BeforeEach void setup () {
		pan = new Gain();
		synthetic(mono);
	}

	@Test
	void testMonoToStereo() {

		float pre = AudioMetrics.rms(mono);

		pan.setPan(0.5f); // center;
		pan.monoToStereo(mono, left, right);

		float postL = AudioMetrics.rms(left);
		float postR = AudioMetrics.rms(right);

		assertTrue(postR == postL, "Center should produce equal L and R, Ldiff = " + (postL - pre) + ", Rdiff = " + (postR - pre));

		pan.setPan(0.0f); // hard left
		pan.monoToStereo(mono, left, right);
		coolDown();
		postL = AudioMetrics.rms(left);


		assertTrue(postL >= pre, "Hard L should boost left gain, Ldiff = " + (postL - pre));

		postR = AudioMetrics.rms(right);
		assertTrue(postR < 0.01f, "Hard L should nearly silence right channel: " + postR);

		pan.setPan(0.25f);
		coolDown();

		pan.monoToStereo(mono, left, right);
		postL = AudioMetrics.rms(left);
		postR = AudioMetrics.rms(right);
		assertTrue(postL > pre, "L should boost left gain");
		assertTrue(postR < pre, "L should reduce right gain");

		pan.setPan(1f); // hard right
		coolDown();
		pan.monoToStereo(mono, left, right);
		postL = AudioMetrics.rms(left);
		postR = AudioMetrics.rms(right);

		assertTrue(postL < 0.01f * pre, "Hard R should nearly silence left channel");
		assertTrue(postR > pre, "Hard R should boost right gain");

		pan.setPan(0.75f);
		coolDown();
		pan.monoToStereo(mono, left, right);
		postL = AudioMetrics.rms(left);
		postR = AudioMetrics.rms(right);
		assertTrue(postL < pre, "R should reduce left gain");
		assertTrue(postR > pre, "R should boost right gain");

	}


	private void coolDown() {
		for (int i = 0; i < 2; i++) {
			pan.monoToStereo(mono, left, right); // ramp cool down
		}
	}

}
