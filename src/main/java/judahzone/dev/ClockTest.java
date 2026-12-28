package judahzone.dev;

public class ClockTest {
//    private JudahClock clock;
//    private MockTimeListener listener;
//    private MockJudahMidi mockMidi;
//
//
//    class MockJudahMidi extends JudahMidi {
//        MockJudahMidi() throws Exception {
//            super(null, null, "mock");
//        }
//
//        @Override public void queue(MidiMessage msg) {
//            // no-op: don't actually queue to JACK
//        }
//    }
//
//
//    @BeforeEach
//    void setup() {
//
//
//    	try {
//        mockMidi = new MockJudahMidi();
//
//        clock = new JudahClock(mockMidi, null); // null zone OK for unit test
//        listener = new MockTimeListener();
//        clock.addListener(listener);
//        		} catch (Exception e) {
//        			e.printStackTrace();
//					assertTrue(false, "Failed to initialize mock MIDI clock");
//        		}
//    }
//
//    @Test void testBeatIncrement() throws InterruptedException {
//        clock.setTempo(120);
//        clock.begin();
//
//        // Simulate 24 MIDI ticks = 1 beat
//        for (int i = 0; i < 24; i++) clock.pulse();
//
//        Thread.sleep(50); // let announcer thread catch up
//        assertEquals(1, clock.getBeat());
//        assertTrue(listener.received(Property.BEAT));
//    }
//
//    @Test void testBarRollover() throws InterruptedException {
//        clock.setTempo(120);
//        clock.setTimeSig(Signature.FOURFOUR);
//        clock.begin();
//
//        // 4 beats * 24 ticks/beat = 96 ticks
//        for (int i = 0; i < 96; i++) clock.pulse();
//
//        Thread.sleep(50);
//        assertEquals(1, clock.getBar());
//    }
//
//    @Test void testSwingComputation() {
//        clock.setTempo(120);
//        clock.setTimeSig(Signature.FOURFOUR);
//
//        float baseline = clock.syncUnit();
//
//        clock.setSwing(0.2f);
//        float swung = clock.syncUnit();
//
//        assertNotEquals(baseline, swung, "Swing should alter sync unit");
//    }
//
//    @Test void testExternalMidiSync() {
//        clock.setTempo(120);
//        clock.begin();
//
//        byte[] startMsg = {(byte) 0xFA}; // MIDI START
//        clock.processTime(startMsg);
//        assertTrue(clock.isActive());
//    }
//
//    @Test void testTempoLimits() {
//        clock.setTempo(250); // above MAX_TEMPO
//        assertTrue(clock.getTempo() < 250, "Tempo should be clamped");
//
//        clock.setTempo(20); // below MIN_TEMPO
//        assertTrue(clock.getTempo() > 20, "Tempo should be clamped");
//    }
//
//
////  @Test
////  void testAudioMix() {
////      JudahZone zone = spy(new JudahZone());
////
////      // Stub thread pool to run tasks immediately
////      doAnswer(inv -> {
////          ((java.util.concurrent.Callable<?>) inv.getArgument(0)).call();
////          return null;
////      }).when(zone.threads).add(any());
////
////      // Mock channels to produce test signal (e.g., sine wave)
////      float[] left = new float[512];
////      float[] right = new float[512];
////
////      boolean result = zone.process(mockJackClient, 512);
////
////      assertTrue(result);
////      // Verify buffers are not silent (or check RMS)
////      assertTrue(AudioTools.rms(left) > 0, "Output should have signal");
////  }
//
//
//
//
}
