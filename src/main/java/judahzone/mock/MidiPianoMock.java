package judahzone.mock;

import javax.sound.midi.MidiMessage;
import javax.sound.midi.ShortMessage;

import judahzone.api.MidiOut.MidiPiano;
import judahzone.util.Notes;
import lombok.Getter;
import net.judah.midi.ChannelCC;

public class MidiPianoMock implements MidiPiano {

	@Getter ChannelCC cc = new ChannelCC(new MockChannel());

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
	public void offImpl(int data1) {

	}

	@Override
	public void onImpl(int data1, int data2) {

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

	@Override
	public int getCh() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void queue(ShortMessage msg) {
		send(msg, 0);
	}

}
