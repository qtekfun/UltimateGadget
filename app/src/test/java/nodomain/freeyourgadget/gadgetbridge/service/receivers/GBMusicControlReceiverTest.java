package nodomain.freeyourgadget.gadgetbridge.service.receivers;

import static org.junit.Assert.assertEquals;

import android.view.KeyEvent;

import org.junit.Test;

import nodomain.freeyourgadget.gadgetbridge.deviceevents.GBDeviceEventMusicControl.Event;

public class GBMusicControlReceiverTest {
    @Test
    public void mapsTransportEventsToMediaKeys() {
        assertEquals(KeyEvent.KEYCODE_MEDIA_NEXT, GBMusicControlReceiver.keyCodeFor(Event.NEXT));
        assertEquals(KeyEvent.KEYCODE_MEDIA_PREVIOUS, GBMusicControlReceiver.keyCodeFor(Event.PREVIOUS));
        assertEquals(KeyEvent.KEYCODE_MEDIA_PLAY, GBMusicControlReceiver.keyCodeFor(Event.PLAY));
        assertEquals(KeyEvent.KEYCODE_MEDIA_PAUSE, GBMusicControlReceiver.keyCodeFor(Event.PAUSE));
        assertEquals(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, GBMusicControlReceiver.keyCodeFor(Event.PLAYPAUSE));
        assertEquals(KeyEvent.KEYCODE_MEDIA_REWIND, GBMusicControlReceiver.keyCodeFor(Event.REWIND));
        assertEquals(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, GBMusicControlReceiver.keyCodeFor(Event.FORWARD));
    }

    @Test
    public void volumeAndUnknownHaveNoMediaKey() {
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, GBMusicControlReceiver.keyCodeFor(Event.UNKNOWN));
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, GBMusicControlReceiver.keyCodeFor(Event.VOLUMEUP));
        assertEquals(KeyEvent.KEYCODE_UNKNOWN, GBMusicControlReceiver.keyCodeFor(Event.VOLUMEDOWN));
    }
}
