package dev.whiskers.bloodlinehotkeys;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.logging.Level;

public final class BloodlineModMenuEntry implements ModMenuApi {
   @Override
   public ConfigScreenFactory<?> getModConfigScreenFactory() {
      final Method target = findCreateConfigScreen(BridgeLoader.bridgeClass());
      InvocationHandler handler = new InvocationHandler() {
         @Override
         public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if (method.getDeclaringClass() == Object.class) {
               String name = method.getName();
               if (name.equals("hashCode")) {
                  return System.identityHashCode(proxy);
               } else if (name.equals("equals")) {
                  return proxy == args[0];
               } else {
                  return "BloodlineConfigScreenFactory";
               }
            } else if (method.getName().equals("create") && args != null && args.length == 1 && target != null) {
               try {
                  return target.invoke((Object)null, args[0]);
               } catch (InvocationTargetException var6) {
                  BridgeLoader.LOG.log(Level.SEVERE, "Bloodline Hotkeys could not open its config screen.", var6.getCause());
                  return null;
               }
            } else {
               return null;
            }
         }
      };
      return (ConfigScreenFactory<?>)Proxy.newProxyInstance(ConfigScreenFactory.class.getClassLoader(), new Class[]{ConfigScreenFactory.class}, handler);
   }

   private static Method findCreateConfigScreen(Class<?> bridge) {
      if (bridge != null) {
         for(Method method : bridge.getDeclaredMethods()) {
            if (method.getName().equals("createConfigScreen") && method.getParameterTypes().length == 1) {
               method.setAccessible(true);
               return method;
            }
         }
      }

      return null;
   }
}
