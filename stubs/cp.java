/* compile-only stub of 9.1 classes.dex defpackage.cp (IAdapterBaseInteraction).
   NOT shipped in the APK — resolved at runtime against the real class.
   Signatures copied verbatim from jadx src91. Only the members the DCY11 port
   references are declared. */
public interface cp {
    boolean startup();

    boolean cleanup();

    int getIntValue(int i);

    boolean getBooleanValue(int i);

    String getStringValue(int i);

    float getFloatValue(int i);

    void onActivityLifecycleChanged(android.app.Activity activity, int i);

    void notifyAmapAutoState(int i);
}
