package judahzone.daw;

import java.util.UUID;

/** UUIDs for Tracks, Clips, Parameters and any cross-references
 */
public class IDFactory {

	// private static final HashMap<UUID, Channel> devices = new HashMap<>();

	public static String findOrCreate() {
		return UUID.randomUUID().toString();
	}

    public static String create(Object source) {
    	return (source != null ? source.getClass().getSimpleName() + "-" : "")
    			+ UUID.randomUUID().toString();
    }





}
