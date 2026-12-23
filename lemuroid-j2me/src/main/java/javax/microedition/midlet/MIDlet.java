package javax.microedition.midlet;

import com.swordfish.lemuroid.j2me.J2meRuntime;

public abstract class MIDlet {
    protected MIDlet() {
    }

    protected abstract void startApp() throws MIDletStateChangeException;

    protected abstract void pauseApp();

    protected abstract void destroyApp(boolean unconditional) throws MIDletStateChangeException;

    public final void notifyDestroyed() {
        J2meRuntime.get().onMidletDestroyed();
    }

    public final void notifyPaused() {
    }

    public final void resumeRequest() {
    }

    public final String getAppProperty(String key) {
        return J2meRuntime.get().getProperty(key);
    }

    public final boolean platformRequest(String url) {
        return J2meRuntime.get().platformRequest(url);
    }

    public final int checkPermission(String permission) {
        return 1;
    }
}
