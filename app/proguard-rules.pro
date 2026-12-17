# The app ships no reflection-based libraries, so the default optimize rules are sufficient.

# Strip any android.util.Log calls from release builds as a guard against leaking user text.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
    public static int println(...);
}
