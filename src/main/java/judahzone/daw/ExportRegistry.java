package judahzone.daw;

import java.util.ArrayList;
import java.util.List;

import com.bitwig.dawproject.Arrangement;
import com.bitwig.dawproject.Lane;
import com.bitwig.dawproject.Project;
import com.bitwig.dawproject.Transport;

/*
	•  Map<Object, String> objectToId (track POJO / legacy TrackInfo → assigned id)
	•  Map<String, Object> idToObject (reverse)
	•  register(Object source) → String id (generate new id, store in both maps)
 */
public class ExportRegistry {

	@SuppressWarnings("unused")
	public void exportDaw() { // channels plugins and clips

//		Project: version, application (metadata), transport, structure, arrangement, scenes
//		Application: name, version
//		Transport: tempo (RealParameter), TimeSignatureParameter
//		Structure:  Lanes = channels + tracks
//		Arrangement: Lanes, Markers, TimeSignatureAutomation, TempoAutomation
//		Scenes: Clip Launcher (reformat legacy songs)
//		Timeline: has a Track and TimeUnit
//		Timeline subclasses: Lanes, ClipSlot, Markers, MediaFile, Notes, Warps, etc
//		Lanes (a Timeline): a list of Timelines.
//		Timeline ETC...:

		// Song song
//    	if (song == null || song.getFile() == null)
//			throw new NullPointerException();
//
//    	File daw = new File(song.getFile().getParent(), song.getFile().getName().concat(".daw"));

    	// if (daw.exists())


		Project p = new Project();
		p.application = new Structure().getApplication();


		Arrangement r = new Arrangement();
		List<Lane> s = new ArrayList<>();
		Transport t = new Transport();


		p.arrangement = r;
		// p.structure = channels.getStructure();
		p.transport = t;

		// clip launcher initialized empty
		List<com.bitwig.dawproject.Scene> clips = p.scenes;



	}

	public void importDaw() { // marshall channels, plugins and clips
		// clip/midi not found? obviously, logger

		// Project p = new Project();

	}


}
