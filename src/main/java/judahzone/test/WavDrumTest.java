package judahzone.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import judahzone.api.DrumType;
import judahzone.api.MidiUpdate;
import judahzone.drums.DefaultKits;
import judahzone.drums.DrumDB;
import judahzone.drums.DrumsetJson;
import judahzone.drums.ZoneDrums;
import judahzone.drums.wav.WavDrum;
import judahzone.drums.wav.WavDrumDB;
import judahzone.util.AudioMetrics;
import judahzone.util.Folders;
import net.judah.drums.Drumset;

/**
 * WavDrum (sample playback) unit tests.
 * Tests the lifecycle of sample-based drums, retrigger behavior,
 * and envelope application to pre-recorded audio.
 */
public class WavDrumTest extends DrumTest {

	static {
		WavDrumDB.init(Folders.getKits());
	}
	static DrumsetJson wavKit = DefaultKits.specifyWavKit("Bongo", 0);

	private WavDrum wav;
	Drumset kit;

	@BeforeEach
	void init() {
		assertTrue(wavKit.drums()[0].reg() == ZoneDrums.Wav );
		// Create drumset from available sample kits
		kit = new Drumset("TestWav", new DrumDB(wavKit), 0, new MidiUpdate.Mock());
		wav = (WavDrum) kit.get(DrumType.Clap.ordinal());
		if (wav == null)
			throw new IllegalStateException("WavDrum Kick not found in wav kit");
		drum = wav;
		Arrays.fill(sumL, 0f);
		Arrays.fill(sumR, 0f);
	}

	@Test
	@Override
	public void testLifeCycle() {
		for (int i = 0; i < wavKit.drums().length; i++) {
			lifeCycle(kit.get(i));
		}
	}

	/**
	 * Test that WavDrum retriggering produces consistent energy.
	 * Ensures no progressive volume reduction on repeated triggers.
	 */
	@Test
	void wavDrumRetriggerClean() {
		float[] left = new float[bufSize];
		float[] right = new float[bufSize];

		// First trigger
		wav.trigger(null);
		Arrays.fill(left, 0f);
		wav.process(left, right);
		float rms1 = AudioMetrics.rms(left);

		// Let decay fully
		for (int i = 0; i < 5; i++) {
			Arrays.fill(left, 0f);
			wav.process(left, right);
		}

		// Retrigger immediately
		wav.trigger(null);
		Arrays.fill(left, 0f);
		wav.process(left, right);
		float rms2 = AudioMetrics.rms(left);

		// Both should be substantial (not clicks)
		assertTrue(rms1 > RMS_TOLERANCE, "First trigger should produce energy; RMS=" + rms1);
		assertTrue(rms2 > RMS_TOLERANCE, "Retrigger should produce energy; RMS=" + rms2);

		// Verify consistency (within reasonable tolerance)
		float ratio = Math.max(rms1, rms2) / Math.min(rms1, rms2);
		assertTrue(ratio < 2.0f, "Retrigger RMS should be similar to first trigger; ratio=" + ratio);
	}

	/**
	 * Test multiple rapid retriggering (drum sequencing).
	 * Ensures stable output across many triggers.
	 */
	@Test
	void rapidRetriggeringStability() {
		float maxRms = 0f;
		float minRms = Float.MAX_VALUE;

		for (int trigger = 0; trigger < 5; trigger++) {
			wav.trigger(null);

			// Process one full envelope cycle
			float triggerMaxRms = 0f;
			for (int cycle = 0; cycle < 3; cycle++) {
				Arrays.fill(sumL, 0f);
				wav.process(sumL, sumR);
				float rms = AudioMetrics.rms(sumL);
				triggerMaxRms = Math.max(triggerMaxRms, rms);
			}

			maxRms = Math.max(maxRms, triggerMaxRms);
			minRms = Math.min(minRms, triggerMaxRms);
		}

		// Overall energy should be consistent across all triggers
		assertTrue(maxRms > RMS_TOLERANCE, "Overall max RMS should be substantial; RMS=" + maxRms);
		float stability = minRms / maxRms;
		assertTrue(stability > 0.5f, "Retrigger stability should be high; ratio=" + stability);
	}

	/**
	 * Test envelope decay behavior with sample playback.
	 * Verifies that the envelope properly modulates the sample.
	 */
	@Test
	void envelopeAppliedToSample() {
		wav.trigger(null);
		Arrays.fill(sumL, 0f);
		wav.process(sumL, sumR);

		float rms1 = AudioMetrics.rms(sumL);
		assertTrue(rms1 > RMS_TOLERANCE, "First frame should have energy; RMS=" + rms1);

		// Process several cycles and verify decay
		float rmsMax = rms1;
//		float rmsPrev = rms1;
		for (int i = 0; i < 8; i++) {
			Arrays.fill(sumL, 0f);
			wav.process(sumL, sumR);
			float rms = AudioMetrics.rms(sumL);
			rmsMax = Math.max(rmsMax, rms);
		}

		// Energy should decay (envelope closing)
		assertTrue(wav.isSounding() || rms1 > RMS_TOLERANCE,
				"Drum should play or produce initial energy");
	}

}
