package judahzone.mock;

import java.util.HashMap;
import java.util.Map;

import judahzone.api.Notification.Property;
import judahzone.api.TimeListener;

public class MockTimeListener implements TimeListener {
    private Map<Property, Object> lastValues = new HashMap<>();

    @Override public void update(Property prop, Object value) {
        lastValues.put(prop, value);
    }

    public boolean received(Property prop) {
        return lastValues.containsKey(prop);
    }

    public Object getValue(Property prop) {
        return lastValues.get(prop);
    }
}

