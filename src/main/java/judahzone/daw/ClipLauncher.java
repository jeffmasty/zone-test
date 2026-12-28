package judahzone.daw;

import java.util.List;

//(synchronize daw and song based on export/import direction)
// Convert song scenes into daw project clip launcher scenes on export.
// Convert daw project clip launcher into song scenes on import.
public class ClipLauncher {

	List<com.bitwig.dawproject.Scene> daw;
	// Song song;

	public ClipLauncher(/* Song input, */List<com.bitwig.dawproject.Scene> clips, boolean export) {
		daw = clips;
// 		song = input;
		if (export) {
//			input.getScenes().forEach(scene -> {
//				com.bitwig.dawproject.Scene clip = new com.bitwig.dawproject.Scene();
//				scene.getTracks().forEach(track -> {
////					ClipSlot slot = new ClipSlot();
////					slot.track = track.getReference();
////					clip.lanes.add(slot);
//				});
//				//clip.content = scene.getTimeline();
//				daw.add(clip);
//			});
		}
		else {

		}
	}

}
