package judahzone.daw.studio;

import java.awt.Color;

import javax.swing.JLabel;

import com.bitwig.dawproject.timeline.Marker;

public class Mark extends JLabel {

	final Marker marker;

	public Mark(Marker marker) {
		this.marker = marker;
		setText(marker.name);
		setToolTipText(marker.comment);
		if (marker.color != null && !marker.color.isBlank())
			setBackground(Color.decode(marker.color));
	}

}
