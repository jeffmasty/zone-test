package judahzone.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;

import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.ShortMessage;

import org.junit.jupiter.api.Test;

import judahzone.api.MidiOut.MidiPiano;
import judahzone.api.MidiUpdate;
import judahzone.mock.MidiPianoMock;
import judahzone.synth.Synth;
import judahzone.util.Notes;


/* Notes.actives() is UI-based, current implementation requires update() to be called first.
 * Notes.isNoteOn(x) is RT-based, it shouldn't require update() to be called first for tests to pass.
 * */
public class NotesTest {

	MidiPiano midiOut = new MidiPianoMock();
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
            notes.set(i, 10 + (i % 100));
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
        notes.set(42, 77);
//        notes.update();
        assertTrue(notes.isNoteOn(42));
        // assertTrue(Arrays.stream(notes.actives()).anyMatch(x -> x == 42));
        notes.set(42, 0); // RT off
        notes.update();
        assertFalse(notes.isNoteOn(42));
        // assertFalse(Arrays.stream(notes.actives()).anyMatch(x -> x == 42));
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
    	final int FIRST = 60;
    	final int SECOND = 64;
        ShortMessage on1 = new ShortMessage(ShortMessage.NOTE_ON, 0, FIRST, 100);
        ShortMessage on2 = new ShortMessage(ShortMessage.NOTE_ON, 0, SECOND, 110);

        Notes notes = new Notes(midiOut, ping, 1);
        notes.setMono(true);

        // press first note (A)
        notes.on(on1);
        // notes.update();

        assertTrue(notes.isNoteOn(FIRST), "first note should be active after press");
        assertArrayEquals(new int[] {FIRST}, notes.actives());

        // press second note (B) while A is held -> B becomes active, A not active
        notes.on(on2);
        // notes.update();

        assertFalse(notes.isNoteOn(FIRST), "first note should be inactive when second pressed in mono");
        assertTrue(notes.isNoteOn(SECOND), "second note should be active");
        assertArrayEquals(new int[] {SECOND}, notes.actives());

        // release second note -> second should be off, first should be restored (mono voice steal behavior)
        notes.clear(SECOND);


        // notes.update();

        assertFalse(notes.isNoteOn(SECOND), "second note should be released");
        assertTrue(notes.isNoteOn(FIRST), "first note should be restored after releasing the second");

        // release first note -> nothing active
        notes.clear(FIRST);
        notes.update();

        assertFalse(notes.isNoteOn(60), "first note should be released");
        assertArrayEquals(new int[] {}, notes.actives());
    }

//    @Test
    void testPedal() throws InvalidMidiDataException {
    	Notes notes = new Notes(midiOut, ping, 4);
    	final int NOTE = 60;
    	notes.on(new ShortMessage(ShortMessage.NOTE_ON, NOTE, 100));
    	notes.update();
        assertTrue(notes.isNoteOn(NOTE), "note should be sounding");
        notes.setPedal(true);
        notes.clear(NOTE);
        notes.update();

        assertTrue(notes.isNoteOn(NOTE), "note should be sounding while pedal pressed");
        notes.setPedal(false);
        notes.update();
        assertFalse(notes.isNoteOn(NOTE), "note should not be sounding after release and pedal off");
    }

// 	@Test
    void testPedalMonophonic() throws InvalidMidiDataException {
    	final int FIRST = 60;
    	final int SECOND = 64;
        ShortMessage on1 = new ShortMessage(ShortMessage.NOTE_ON, 0, FIRST, 100);
        ShortMessage on2 = new ShortMessage(ShortMessage.NOTE_ON, 0, SECOND, 110);

    	Notes notes = new Notes(midiOut, ping, 4);
    	notes.setMono(true);
        notes.on(on1);
        notes.update();
        assertTrue(notes.isNoteOn(FIRST), "note should be sounding");

        notes.setPedal(true);
        notes.on(on2);
        notes.update();
        assertTrue(notes.isNoteOn(SECOND), "note2 should be sounding");
        assertFalse(notes.isNoteOn(FIRST), "note1 should not be sounding while pedal but monophonic");

        notes.setPedal(false);
    }

// 	@Test // increasing velocity, same note, then velocity 0, repeat with pedal
    void testRetrigger() {

    }

}
