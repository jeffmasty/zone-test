package judahzone.daw.stage;

/*
┌─────────────────────────────────────┐
│  TimelineEditor (Swing JFrame)      │
├─────────────────────────────────────┤
│  Header: Ruler (beats/sec)          │
│  Playhead (animated, snaps to grid) │
├─────────────────────────────────────┤
│  Track Strip (LHS, resizable)       │ ← Lanes / Track names, mute/solo
├─────────────────────────────────────┤
│  Canvas (main): Clips/Points/Notes  │ ← Clip regions, automation points
│  • Mouse: select, drag, resize      │
│  • Keyboard: delete, copy, snap     │
│  • Scroll: horizontal (time)        │
│    + zoom in/out (Ctrl+wheel)       │
├─────────────────────────────────────┤
│  Transport: Play / Stop / Record    │
└─────────────────────────────────────┘

Model:
  ProjectDocument (holds Project POJO)
  │
  ├─ TimelineSelection (selected clips/points)
  ├─ TimelineState (playhead, zoom, scroll, snap settings)
  └─ TimelineController (undo/redo, edit ops)
 */

public class StudioView {

}
