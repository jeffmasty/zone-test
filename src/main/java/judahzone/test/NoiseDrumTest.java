package judahzone.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import judahzone.api.DrumType;
import judahzone.api.MidiUpdate;
import judahzone.drums.DefaultKits;
import judahzone.drums.Drum;
import judahzone.drums.DrumDB;
import judahzone.drums.ZoneDrums;
import net.judah.drums.Drumset;

public class NoiseDrumTest {

	private Drumset kit;

	@BeforeEach
    void init() {
		kit = new Drumset("NoiseTest", new DrumDB(DefaultKits.get(ZoneDrums.Noise)), 0, new MidiUpdate.Mock());
    }

	@Test
	void runAllTypes() {
		for (int i = 0; i < DrumType.values().length; i++) {
			Drum drum = kit.get(i);
			if (drum == null)
				throw new IllegalStateException("Drum " + DrumType.values()[i] + " is null in noise kit");
			DrumTestWrapper unit = new DrumTestWrapper(drum);
			try {
				unit.testLifeCycle();
				unit.testNoAudioWhenIdle();
				unit.modifyingEnvelopeAfterLifeShouldNotProduceSound();
			} catch (Exception e) {
				throw new RuntimeException("Error testing " + drum.getClass().getSimpleName(), e);
			}
		}
	}

	private class DrumTestWrapper extends DrumTest {
		public DrumTestWrapper(Drum drum) {
			this.drum = drum;
		}
	}

}
