package judahzone.daw.studio;


import javax.swing.JComponent;

import com.bitwig.dawproject.timeline.Clip;

/** visual represantation of a clip or automation region on the timeline canvas
 *  - start time, end time, lane/track index
 *  - type: clip, automation, marker
 *  - visual properties: color, label, etc.
 */
public abstract class Region extends JComponent {

	protected final Clip clip;

	public Region(Clip clip) {
		this.clip = clip;
	}

}