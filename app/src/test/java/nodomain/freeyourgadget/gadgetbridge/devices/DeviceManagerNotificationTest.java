package nodomain.freeyourgadget.gadgetbridge.devices;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowLooper;

import nodomain.freeyourgadget.gadgetbridge.R;
import nodomain.freeyourgadget.gadgetbridge.impl.GBDevice;
import nodomain.freeyourgadget.gadgetbridge.test.TestBase;
import nodomain.freeyourgadget.gadgetbridge.util.GB;

/** The ongoing notification must not claim that nothing is connected while a device has a link. */
public class DeviceManagerNotificationTest extends TestBase {
    private DeviceManager manager;
    private GBDevice device;

    @Before
    @Override
    public void setUp() throws Exception {
        super.setUp();
        manager = new DeviceManager(getContext());
        device = createDummyGDevice("00:00:00:00:00:01");
    }

    private String titleAfter(final GBDevice.State state) {
        device.setUpdateState(state, getContext());
        ShadowLooper.idleMainLooper();
        final NotificationManager nm =
                (NotificationManager) getContext().getSystemService(Context.NOTIFICATION_SERVICE);
        final Notification notification = Shadows.shadowOf(nm).getNotification(GB.NOTIFICATION_ID);
        assertNotNull(notification);
        return String.valueOf(notification.extras.getCharSequence(Notification.EXTRA_TITLE));
    }

    @Test
    public void linkedDeviceIsShownBeforeItIsInitialized() {
        for (final GBDevice.State state : new GBDevice.State[]{
                GBDevice.State.CONNECTED, GBDevice.State.INITIALIZING, GBDevice.State.AUTHENTICATING}) {
            assertEquals(state.name(), device.getAliasOrName(), titleAfter(state));
            assertTrue("only initialized devices are selected", manager.getSelectedDevices().isEmpty());
        }
        assertEquals(device.getAliasOrName(), titleAfter(GBDevice.State.INITIALIZED));
        assertEquals(1, manager.getSelectedDevices().size());
    }

    @Test
    public void deviceWithoutLinkIsNotShown() {
        final String none = getContext().getString(R.string.info_no_devices_connected);
        assertEquals(none, titleAfter(GBDevice.State.CONNECTING));
        assertEquals(device.getAliasOrName(), titleAfter(GBDevice.State.INITIALIZED));
        assertEquals(none, titleAfter(GBDevice.State.WAITING_FOR_RECONNECT));
    }
}
