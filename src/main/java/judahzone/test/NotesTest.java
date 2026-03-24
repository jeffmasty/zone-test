package judahzone.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import javax.sound.midi.ShortMessage;

import org.junit.jupiter.api.Test;

import judahzone.api.MidiOut;
import judahzone.api.MidiUpdate;
import judahzone.mock.MidiPianoMock;
import judahzone.synth.Synth;
import judahzone.util.Notes;

public class NotesTest {

	MidiOut midiOut = new MidiPianoMock();
	MidiUpdate.Mock ping = new MidiUpdate.Mock();

    @Test
    void rtOnShortMessageTriggersPingAndUpdateProducesSnapshot() throws Exception {

        Notes notes = new Notes(midiOut, ping, 4);
        ShortMessage msg = new ShortMessage();
        msg.setMessage(ShortMessage.NOTE_ON, 0, 60, 100);
        notes.on(msg); // RT path: sets active[], velocity[] and dirty=true + ping
        assertTrue(notes.isNoteOn(60));
        assertEquals(1, ping.count.get());
        // UI must call update() to rebuild voices snapshot
        notes.update();
        int[] snap = notes.actives();
        assertTrue(Arrays.stream(snap).anyMatch(x -> x == 60));
    }

    @Test
    void uiOnRespectsPolphonyLimitAndStealsOldest() {
        Notes notes = new Notes(midiOut, ping, Synth.POLYPHONY);
        int poly = Synth.POLYPHONY; // expected 32
        // add poly + 1 distinct keys (0..poly)
        for (int i = 0; i <= poly; i++)
            notes.on(i, 10 + (i % 100));
        notes.update();

        int[] snap = notes.actives();
        assertEquals(poly, snap.length, "snapshot must be limited to POLYPHONY");
        // oldest (0) should have been stolen, newest (poly) must be present
        assertFalse(Arrays.stream(snap).anyMatch(x -> x == 0));
        assertTrue(Arrays.stream(snap).anyMatch(x -> x == poly));
    }

    @Test
    void offClearsNoteAndSetPedalPings() {
        Notes notes = new Notes(midiOut, ping, Synth.POLYPHONY);
        notes.on(42, 77);
        notes.update();
        assertTrue(Arrays.stream(notes.actives()).anyMatch(x -> x == 42));
        notes.off(42); // RT off
        notes.update();
        assertFalse(Arrays.stream(notes.actives()).anyMatch(x -> x == 42));
        notes.setPedal(true);
        assertTrue(notes.isPedal());
    }

	/* Does Notes mimic analog synths while in Mono mode?
	 * - a (bass) note is pressed,
	 * - then another note is pressed while the first is still held:
	 * (Notes will store the original note in 'oldest')
	 * - the new note is active, the old note is not active
	 * - the 2nd note is released.
	 * - ensure 2nd note is not active
	 * - ensure the first not is active
	 * - the first note is released.
	 * - ensure the first note is not active.	 */
    @Test
    void testMonophonicMode() throws Exception {
        Notes notes = new Notes(midiOut, ping, 1);
        notes.setMono(true);

        // press first note (A)
        ShortMessage onA = new ShortMessage(ShortMessage.NOTE_ON, 0, 60, 100);
        notes.on(onA);
        notes.update();

        assertTrue(notes.isNoteOn(60), "first note should be active after press");
        assertArrayEquals(new int[] {60}, notes.actives());

        // press second note (B) while A is held -> B becomes active, A not active
        ShortMessage onB = new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 110);
        notes.on(onB);
        notes.update();

        assertFalse(notes.isNoteOn(60), "first note should be inactive when second pressed in mono");
        assertTrue(notes.isNoteOn(64), "second note should be active");
        assertArrayEquals(new int[] {64}, notes.actives());

        // release second note -> second should be off, first should be restored (mono voice steal behavior)
        ShortMessage offB = new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 0); // velocity 0 encodes note-off
        notes.on(offB);
        notes.update();

        assertFalse(notes.isNoteOn(64), "second note should be released");
        assertTrue(notes.isNoteOn(60), "first note should be restored after releasing the second");

        // release first note -> nothing active
        ShortMessage offA = new ShortMessage(ShortMessage.NOTE_ON, 0, 60, 0);
        notes.on(offA);
        notes.update();

        assertFalse(notes.isNoteOn(60), "first note should be released");
        assertArrayEquals(new int[] {}, notes.actives());
    }

}
