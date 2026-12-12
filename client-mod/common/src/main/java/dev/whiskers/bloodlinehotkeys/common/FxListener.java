package dev.whiskers.bloodlinehotkeys.common;

/** Called when the server asks the client to play an effect. */
public interface FxListener {
   void onFx(String id, double x, double y, double z, double dx, double dy, double dz, double scale);
}
