package judahzone.test;

import static org.junit.jupiter.api.Assertions.*;

import javax.sound.midi.ShortMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import judahzone.api.MidiUpdate;
import judahzone.data.Letter;
import judahzone.data.Shape;
import judahzone.data.Tuning;
import judahzone.fx.analysis.Tuner;
import judahzone.fx.op.Kernel;
import judahzone.mock.MockChannel;
import judahzone.prism.Envelope.Delta;
import judahzone.synth.Dco;
import judahzone.synth.Dco.DcoJson;
import judahzone.synth.Synth;
import judahzone.synth.SynthJson;
import judahzone.synth.Voice;
import judahzone.synth.WavSynth;
import judahzone.util.AudioMetrics;
import judahzone.util.Constants;
import judahzone.util.Frequency;
import net.judah.midi.ChannelCC;

/** lifecycle and envelope checks on WavSynth
 	•  idle silence check
	•  note-on energy check
	•  setAlgo/get round-trip
	•  lifecycle drain-to-silence (with churn protection)
	•  modify-envelope-after-life (ensure no implicit retrigger)
	•  sustain-and-release behavior check
 */
public class SynthTest {

	MockChannel dummy = new MockChannel();
	ChannelCC cc = new ChannelCC(dummy);

    private static final float EPS = 1e-6f;
    public static final int bufSize = Constants.bufSize();
    public static final float RMS_TOLERANCE = 0.01f;
    public static final int MAX_CHURN = 10_000;

    private WavSynth synth;

    protected float[] sumL = new float[bufSize];
    protected float[] sumR = new float[bufSize];

    protected int churn;

    @BeforeEach
    void setup() {
        // Minimal SynthJson via constructor args used by WavSynth
        SynthJson sj = new SynthJson("patch", Kernel.GENERIC, Synth.SynthType.Wav, WavSynth.ALGO);
        // pass null MidiUpdate for unit tests (Notes tolerates null in this test environment)
        synth = new WavSynth(sj, new MidiUpdate.Mock(), cc);
    }

    @Test
    void testSilenceWhenIdle() {
        // No note on; process once and expect near-zero output
        synth.process(sumL, sumR);
        float leftRms = AudioMetrics.rms(sumL);
        float rightRms = AudioMetrics.rms(sumR);
        assertTrue(leftRms < EPS, "Left channel should be silent when no notes; RMS=" + leftRms);
        assertTrue(rightRms < EPS, "Right channel should be silent when no notes; RMS=" + rightRms);
    }

    @Test
    void testNoteOnProducesFiniteOutput() throws Exception {
        // Send a NOTE_ON to allocate a voice and start oscillators
        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, 60, 100);
        synth.send(on, 0);

        float maxRms = 0f;
        // Run several process cycles to let DCO / envelopes produce energy
        for (int i = 0; i < 16; i++) {
            synth.process(sumL, sumR);
            float rms = AudioMetrics.rms(sumL);
            assertTrue(Float.isFinite(rms), "RMS must be finite");
            if (rms > maxRms) maxRms = rms;
        }

        assertTrue(maxRms > 1e-5f, "Triggered synth produced no measurable energy; peakRms=" + maxRms);
    }


    @Test
    void testPitch() throws Exception {
        // Play reference A4 (MIDI 69 -> 440Hz) and ensure tuner locks near 440Hz
        final int note = 69;
        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, note, 100);
        synth.send(on, 0);

        Tuner tuner = new Tuner(t -> {});
        float detected = detectHz(tuner, 60);
        assertTrue(detected > 0f, "Tuner did not detect pitch");
        float target = Frequency.midiToHz(note);
        float cents = Frequency.hzToCents(detected, target);
        assertTrue(Math.abs(cents) < 50f, "Detected pitch out of tolerance: " + cents + " cents");
    }

//    @Test
//    void testDetune() throws Exception {
//        // Set algo detune to +50 cents and verify detected pitch shifts approx +50 cents
//        final int note = 60;
//        double centsShift = 50.0;
//        float detuneMultiplier = (float) Math.pow(2.0, centsShift / 1200.0);
//        DCOJson[] algo = new DCOJson[] { new DCOJson(Shape.SIN, 1f, detuneMultiplier) };
//        synth.setAlgo(algo);
//
//        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, note, 100);
//        synth.send(on, 0);
//
//        Tuner tuner = new Tuner(t -> {});
//        float detected = detectHz(tuner, 80);
//        assertTrue(detected > 0f, "Tuner failed to detect detuned pitch");
//        float base = Frequency.midiToHz(note);
//        float cents = Frequency.hzToCents(detected, base);
//        assertTrue(Math.abs(cents - (float)centsShift) < 20f, "Detune cents off: " + cents);
//    }

//    @Test
//    void testBend() throws Exception {
//        // Trigger a note, apply a bend of +2 semitones and verify frequency increase
//        final int note = 60;
//        // limit to pure sine so pitch detection locks to the fundamental
//        synth.setAlgo(new DCOJson[] { new DCOJson(Shape.SIN) });
//        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, note, 100);
//        synth.send(on, 0);
//
//        // apply bend of +2 semitones -> factor = 2^(2/12)
//        float factor = (float) Math.pow(2.0, 2.0 / 12.0);
//        synth.bend(factor);
//
//        Tuner tuner = new Tuner(t -> {});
//        float detected = detectHz(tuner, 120);
//        assertTrue(detected > 0f, "Tuner failed to detect bent pitch");
//        float base = Frequency.midiToHz(note);
//        float cents = Frequency.hzToCents(detected, base);
//        assertTrue(Math.abs(cents - 200f) < 30f, "Bend did not produce expected ~200 cents; got=" + cents);
//    }

    @Test
    void testSetAlgoAndGetModel() {
        // Build a custom algo and propagate
        DcoJson[] newAlgo = new DcoJson[] {
            new DcoJson(Shape.TRI, 0.8f, 0, 0),
            new DcoJson(Shape.SIN, 0.5f, 0, 0)
        };
        synth.setAlgo(newAlgo);

        Object custom = synth.get().custom();
        // should be the same array instance propagated
        assertArrayEquals(newAlgo, (DcoJson[]) custom, "Algo should round-trip via setAlgo()/get()");
    }

    @Test void testSet1DCO() {

    	DcoJson one = new DcoJson(Shape.SIN);
    	synth.setAlgo(new DcoJson[] {one});

    	// wavSynth now provides DCO[]s to verify against

    	Dco[] algo = synth.getVoice(1).getAlgo();
		assertEquals(1, algo.length, "Algo should have 1 DCO");

    }

    @Test void testSet5DCO() {

    	Shape[] shapes = new Shape[] {Shape.TRI, Shape.SIN, Shape.SQR, Shape.RND, Shape.SIN};
    	float[] levels = new float[] {0.8f, 0.5f, 0.3f, 0.2f, 0.1f};
    	int[] coarse = new int[] {0, -12, 2, 1, 1};
    	float[] fine = new float[] {0f, 0.01f, -0.01f, 0.02f, -0.02f};

    	DcoJson[] newAlgo = new DcoJson[5];

    	for (int i = 0; i < shapes.length; i++) {
    		newAlgo[i] = new DcoJson(shapes[i], levels[i], coarse[i], fine[i]);
    	}
    	synth.setAlgo(newAlgo);
    	DcoJson[] created = synth.getAlgo();
    	assertArrayEquals(newAlgo, created, "algo should round-trip via setAlgo()/get()");

    	Dco[] algo = synth.getVoice(1).getAlgo();
		assertEquals(shapes.length, algo.length, "Algo should have 5 DCOs");

	}


    @Test
    void testLifeCycleDrainsToSilence() throws Exception {
        // Trigger a note and process until the audio has decayed to silence, guarding against stuck envelopes.
        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 100);
        synth.send(on, 0);

        ShortMessage off = new ShortMessage(ShortMessage.NOTE_OFF, 0, 64, 0);

        churn = 0;
        float maxRms = 0f;

        // Warm up a few buffers to let attack/decay generate energy
        for (int i = 0; i < 4; i++) {
            synth.process(sumL, sumR);
            maxRms = Math.max(maxRms, AudioMetrics.rms(sumL));
        }

        // Now send note-off and process until silence
        synth.send(off, 0);
        boolean wentSilent = false;
        for (int i = 0; i < MAX_CHURN; i++) {
            churn++;
            synth.process(sumL, sumR);
            float rms = AudioMetrics.rms(sumL);
            if (rms > maxRms) maxRms = rms;
            if (rms < RMS_TOLERANCE) { wentSilent = true; break; }
        }

        if (!wentSilent) fail("Envelope appears stuck or too long; peaked RMS=" + maxRms + " churn=" + churn);
        assertTrue(maxRms > RMS_TOLERANCE, "Synth produced no measurable energy during life");
    }

    @Test
    void testModifyEnvelopeAfterLifeShouldNotProduceSound() throws Exception {
    	int note = 60;
        // Trigger and process until audible life completes (or safety limit)
        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, note, 100);
        synth.send(on, 0);
        ShortMessage off = new ShortMessage(ShortMessage.NOTE_OFF, 0, note, 0);
        synth.send(off, 0);

        int it = 0;
        while (it++ < MAX_CHURN) {
            synth.process(sumL, sumR);
            if (AudioMetrics.rms(sumL) < 1e-4f) break;
        }

        // Ensure silent after life
        synth.process(sumL, sumR);
        float after = AudioMetrics.rms(sumL);
        assertTrue(after < 1e-3f, "Should be effectively silent after life; RMS=" + after);

        // Now modify envelope parameters on the global synth spec (should not re-trigger voices)
        Letter l = new Letter(Letter.msToSamples(1f), Letter.msToSamples(1f), 0.0f, Letter.msToSamples(200f));
        synth.setEnv(l);

        // Process again and assert still silent (no implicit retrigger)
        synth.process(sumL, sumR);
        float afterChange = AudioMetrics.rms(sumL);
        assertTrue(afterChange < 1e-3f, "Changing envelope on dead synth should not produce sound; RMS=" + afterChange);
    }

    @Test
    void testLongRelease() throws Exception {
        Letter env = new Letter(Letter.msToSamples(5f), Letter.msToSamples(5f), 0.8f, Letter.msToSamples(Letter.MAX_RELEASE_MS));
        synth.setEnv(env);
        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, 67, 120);
        ShortMessage off = new ShortMessage(ShortMessage.NOTE_OFF, 0, 67, 0);
        synth.send(on, 0);
        Voice sounding = synth.getVoice(0);

        // Wait for sustain stage
        churn = 0;
        while (sounding.getStage() != Delta.SUS) {
            churn++;
            if (churn > MAX_CHURN) fail("Stuck in attack/decay stage");
            synth.process(sumL, sumR);
        }

        // Now trigger release
        synth.send(off, 0);

        // Track release duration
        int releaseChurn = 0;
        while (sounding.getStage() != Delta.IDLE) {
            releaseChurn++;
            if (releaseChurn > MAX_CHURN) fail("Stuck in release stage");
            synth.process(sumL, sumR);
        }

        // Sanity check: long release should take >20 buffers at 48kHz/512
        assertTrue(releaseChurn > 20, "Release too fast; expected >30 buffers, got " + releaseChurn);
    }

//    @Test
//    void testSustainAndReleaseBehavior() throws Exception {
//        // Configure an envelope with a sustain portion
//        Letter env = new Letter(Letter.msToSamples(1f), Letter.msToSamples(1f), 0.8f, Letter.msToSamples(200f));
//        synth.setEnv(env);
//
//        ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, 67, 120);
//        ShortMessage off = new ShortMessage(ShortMessage.NOTE_OFF, 0, 67, 0);
//
//        // Trigger note
//        synth.send(on, 0);
//
//        // Process frames to move past attack/decay into sustain (heuristic loop)
//        boolean sawEnergy = false;
//        for (int i = 0; i < 200; i++) {
//            synth.process(sumL, sumR);
//            float rms = AudioMetrics.rms(sumL);
//            if (rms > 1e-5f) sawEnergy = true;
//            // if we've seen energy and it's stable above a small threshold, assume we're in sustain
//            if (sawEnergy && rms > 1e-4f && i > 4) break;
//        }
//
//        // Send note off and ensure release decays to silence within MAX_CHURN
//        synth.send(off, 0);
//        boolean released = false;
//        int i = 0;
//        for (; i < MAX_CHURN; i++) {
//            synth.process(sumL, sumR);
//            float rms = AudioMetrics.rms(sumL);
//            if (rms < 1e-4f) { released = true; break; }
//        }
//        assertTrue(released, "Sustain did not release to silence within churn limit; iter=" + i);
//    }

    @Test
    void testOverloadPolyphony() throws Exception {
    			// Send more than POLYPHONY distinct notes and ensure no exceptions or crashes, and that some output is produced
		int poly = Synth.POLYPHONY;
		for (int i = 0; i < poly + 10; i++) {
			ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, 36 + i, 100);
			synth.send(on, 0);
			if (i > poly)
				assertTrue(synth.getNotes().actives().length <= poly, "Active notes should not exceed polyphony limit");
		}

		boolean hasOutput = false;
		for (int i = 0; i < 20; i++) {
			synth.process(sumL, sumR);
			float rms = AudioMetrics.rms(sumL);
			if (rms > EPS)
				hasOutput = true;
		}
		assertTrue(hasOutput, "Overloading polyphony produced no output");
    }


    /** Try to detect a pitch from synth output for up to attempts buffers. Returns 0 when not found. */
    private float detectHz(Tuner tuner, int attempts) {
        for (int i = 0; i < attempts; i++) {
            synth.process(sumL, sumR);
            Tuning t = tuner.analyze(sumL, sumR);
            if (t != null && t.probability() > 0.01f)
                return t.frequency();
        }
        return 0f;
    }

	@Test
	void testCoarseDetune() throws Exception {
		int note = 69; // A4
		int semitones = 2; // Detune by +2 semitones (B4)
		float expectedHz = Frequency.midiToHz(note + semitones);

		// Use a simple sine wave for clean analysis
		synth.setAlgo(new DcoJson[] { new DcoJson(Shape.SIN) });
		synth.setCoarse(0, semitones);

		ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, note, 127);
		synth.send(on, 0);

		Tuner tuner = new Tuner(t -> {});
		float detected = detectHz(tuner, 60);
		assertTrue(detected > 0f, "Tuner did not detect pitch");
		assertEquals(expectedHz, detected, 5f, "Expected " + expectedHz + " but got " + detected);
	}

	@Test
	void testFineDetune() throws Exception {
		int note = 69; // A4
		int centsKnob = 75; // 75 on a 0-100 knob -> +50 cents
		float cents = (centsKnob - 50) * 2f; // 50 cents
		float baseHz = Frequency.midiToHz(note);
		float expectedHz = (float) (baseHz * Math.pow(2.0, cents / 1200.0));

		// Use a simple sine wave for clean analysis
		synth.setAlgo(new DcoJson[] { new DcoJson(Shape.SIN) });
		synth.setFine(0, centsKnob);

		ShortMessage on = new ShortMessage(ShortMessage.NOTE_ON, 0, note, 127);
		synth.send(on, 0);

		Tuner tuner = new Tuner(t -> {});
		float detected = detectHz(tuner, 60);
		assertTrue(detected > 0f, "Tuner did not detect pitch");
		assertEquals(expectedHz, detected, 5f, "Expected " + expectedHz + " but got " + detected);
	}
}
