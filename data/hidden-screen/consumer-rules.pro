# Started by name from a shell (`PhoneDoor.helperCommand`), outside the app's process.
-keep class com.sidr.launcher.data.hiddenscreen.helper.HiddenScreenHelper {
    public static void main(java.lang.String[]);
}

# Kadb finds Conscrypt by name for the pairing and the entry.
-keep class org.conscrypt.OpenSSLProvider { <init>(); }
-keep class org.conscrypt.Conscrypt {
    public static byte[] exportKeyingMaterial(javax.net.ssl.SSLSocket, java.lang.String, byte[], int);
}
-dontwarn javax.naming.**
