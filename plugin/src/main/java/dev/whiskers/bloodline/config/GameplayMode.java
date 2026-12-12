package dev.whiskers.bloodline.config;

public enum GameplayMode {
   SCRIPTED,
   PUBLIC;

   public static GameplayMode fromConfig(String rawValue) {
      if (rawValue == null) {
         return PUBLIC;
      } else {
         GameplayMode var10000;
         switch (rawValue.trim().toLowerCase()) {
            case "public":
            case "public-smp":
            case "public_smp":
               var10000 = PUBLIC;
               break;
            case "scripted":
               var10000 = SCRIPTED;
               break;
            default:
               var10000 = PUBLIC;
         }

         return var10000;
      }
   }

   // $FF: synthetic method
   private static GameplayMode[] $values() {
      return new GameplayMode[]{SCRIPTED, PUBLIC};
   }
}
