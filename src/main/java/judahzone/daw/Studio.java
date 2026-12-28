package judahzone.daw;

import com.bitwig.dawproject.Project;

/** Absolute time Sequencer receives pulses from audio engine,
  	─ queue/play clips (midi, audio)
  	─ TimelineSelection (selected clips/points)
	─ TimelineState (playhead, zoom, scroll, snap settings)
	─ TimelineController (undo/redo, edit ops)
	─ gestures, snapping
 */
public class Studio {

	// metadata
	Project project;

	// Engineer control;


	// long playhead;

	// list clips; // time-ordered audio and midi
	// StudioUser viewState; // zoom, scroll, snap, undo/redo/ selected




	public void process() {
		// play tape of active audio and midi

	}

}
