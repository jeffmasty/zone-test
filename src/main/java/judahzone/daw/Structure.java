package judahzone.daw;

import java.util.ArrayList;
import java.util.List;

import com.bitwig.dawproject.Application;
import com.bitwig.dawproject.Arrangement;
import com.bitwig.dawproject.Lane;
import com.bitwig.dawproject.timeline.Lanes;


/** New Channels registry
 *
 * Every Track has a Channel.
 * Old style: Each Channel has a Track.
 *
 * Track's `ContentType`:  AUDIO, NOTES, AUTOMATION, VIDEO, MARKERS, TRACKS    default: AUTOMATION
 *
 *
 *    <Track contentType="tracks" loaded="true" id="id2" name="Group 1" color="#5761c6" comment="">
-            <Channel audioChannels="2" destination="id219" role="master" solo="false" id="id3">
-                <Devices>
-                    <BuiltinDevice deviceID="22e785a2-a187-41e9-a0f2-66343694014c" deviceName="Dynamics" deviceRole="audioFX" loaded="true" id="id7" name="Dynamics">...


Arrangement.Lanes(trackX).Clips. [clipA, clipB, clipC]

 * */
public class Structure {

	private Application application; // define application to xml

	public List<Lane> structure = new ArrayList<>(); // define trackChannels to xml

	Arrangement arrangement = new Arrangement(); // define studio to xml


	public Structure() {

		Lanes trackChannel = new Lanes();
//		trackChannel.track = null;// yolo;

		arrangement.lanes = trackChannel;
	}

	public Application getApplication() {
		if (application == null) {
			application = new Application();
			application.name = "JudahZone";
			application.version = this.getClass().getPackage().getImplementationVersion();
		}
		return application;
	}

//	public List<Lane> getStructure() {
//		ArrayList<Lane> result = new ArrayList<>();
//		for (FX ch : all) {  // drummachine, fluid, crave, taco, mic, guitar, loopers, sampler, not mains
//// 			RTLogger.log(this, ch.getName() + " sys? " + ch.isSys());
//			com.bitwig.dawproject.Channel lane = new com.bitwig.dawproject.Channel();
//			lane.audioChannels = ch.isStereo() ? 2 : 1;
//			lane.role = MixerRole.REGULAR;
//			lane.name = ch.getName();
//
//
//			lane.devices = null ; // build it, FX?
//		}
//		return result;
//	}


}
