package judahzone.daw.stage;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;

public class TimeControl extends Box {

	private final StudioClock clock;
	private final JLabel time = new JLabel("0:00"); // mm:ss:ms
	private final JLabel beats = new JLabel("0"); // section:measure:beat:tick

	public TimeControl(StudioClock clock) {
		super(BoxLayout.Y_AXIS);
		this.clock = clock;

		add(time); // mouse wheel/input?
		add(beats); // mouse/input

		this.clock.toString();
	}

}
