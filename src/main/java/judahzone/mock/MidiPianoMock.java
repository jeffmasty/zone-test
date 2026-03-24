package judahzone.mock;

import javax.sound.midi.MidiMessage;

import judahzone.api.MidiOut.MidiPiano;
import judahzone.util.Notes;

public class MidiPianoMock implements MidiPiano {

	@Override
	public String[] getPatches() {
		return new String[0];
	}

	@Override
	public int getProgChange() {
		return 0;
	}

	@Override
	public String getProgram() {
		return null;
	}

	@Override
	public String progChange(int data2) {
		return null;
	}

	@Override
	public int progChange(String preset) {
		return 0;
	}

	@Override
	public int[] actives() {
		return new int[0];
	}

	@Override
	public void off(int data1) {

	}

	@Override
	public boolean isPedal() {
		return false;
	}

	@Override
	public void setPedal(boolean hold) {

	}

	@Override
	public void on(javax.sound.midi.ShortMessage velocity) {

	}

	@Override
	public void send(MidiMessage message, long timeStamp) {
		// TODO Auto-generated method stub

	}

	@Override
	public void close() {
		// TODO Auto-generated method stub

	}

	@Override
	public Notes getNotes() {
		// TODO Auto-generated method stub
		return null;
	}

}
