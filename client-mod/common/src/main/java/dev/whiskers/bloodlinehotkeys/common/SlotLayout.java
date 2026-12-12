package dev.whiskers.bloodlinehotkeys.common;

public final class SlotLayout {
   public boolean customized;
   /** Position as a 0..1 fraction of the free screen space, so it survives window/fullscreen/GUI-scale changes. */
   public float nx;
   public float ny;
   public int size = 24;
   public boolean legacy;
   public int legacyX;
   public int legacyY;
}
