package judahzone.daw;

import com.bitwig.dawproject.Application;
import com.bitwig.dawproject.RealParameter;
import com.bitwig.dawproject.Transport;
import com.bitwig.dawproject.Unit;

public class ExportDaw {


	private static final Application app = new Application();
	static {
		app.name = "JudahZone";
		app.version = "1";
	}

	public ExportDaw() {

		// TimeProvider clock = JudahMidi.getClock();
		Transport transport = new Transport();
// 		float t = clock.getTempo();
		RealParameter tempo = new RealParameter();
		tempo.unit = Unit.BPM;
//		tempo.value = Double.valueOf(t);
		transport.tempo = tempo;
		// TimeSignatureParameter sig = new TimeSignatureParameter();
		// clock.getTimeSig();

//		JudahZone.getInstance().getSeq().getTracks(); // streaming?
//		JudahZone.getInstance().getChannels(); // streaming?


	}

}
