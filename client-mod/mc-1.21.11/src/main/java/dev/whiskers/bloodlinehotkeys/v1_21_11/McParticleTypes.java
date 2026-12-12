package dev.whiskers.bloodlinehotkeys.v1_21_11;

import dev.whiskers.bloodlinehotkeys.common.CustomParticles;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import net.minecraft.client.particle.EndRodParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registers the mod's own particle sprites ("bloodlinesmp:*") so effects can use them. Each one behaves like an end rod
 * (drifts, animates through its frames over its lifetime) but is drawn with our texture. If anything here fails the
 * effects simply fall back to their vanilla particles.
 */
final class McParticleTypes {
   private static final Logger LOGGER = LoggerFactory.getLogger(McParticleTypes.class);
   private static final String[] FABRIC_REGISTRIES = new String[]{"net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry", "net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry"};

   private McParticleTypes() {
   }

   static void register() {
      try {
         Object registry = null;
         for (String className : FABRIC_REGISTRIES) {
            try {
               registry = Class.forName(className).getMethod("getInstance").invoke(null);
               break;
            } catch (ClassNotFoundException ignored) {
            }
         }

         if (registry == null) {
            LOGGER.warn("Fabric's particle registry was not found; custom particles are off and vanilla ones are used instead.");
            return;
         }

         Method register = null;
         for (Method method : registry.getClass().getMethods()) {
            if (method.getName().equals("register") && method.getParameterCount() == 2 && method.getParameterTypes()[1].getSimpleName().startsWith("Pending")) {
               register = method;
               break;
            }
         }

         if (register == null) {
            LOGGER.warn("Could not find the particle register method; custom particles are off.");
            return;
         }

         Class<?> pendingType = register.getParameterTypes()[1];
         Object pending = Proxy.newProxyInstance(pendingType.getClassLoader(), new Class<?>[]{pendingType}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
               return method.getName().equals("equals") ? proxy == args[0] : (method.getName().equals("hashCode") ? System.identityHashCode(proxy) : "BloodlineParticleFactory");
            }

            return new EndRodParticle.Provider((SpriteSet)args[0]);
         });
         Method simple = Class.forName("net.fabricmc.fabric.api.particle.v1.FabricParticleTypes").getMethod("simple");

         for (String name : CustomParticles.NAMES) {
            SimpleParticleType type = (SimpleParticleType)simple.invoke(null);
            Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(CustomParticles.NAMESPACE, name), type);
            register.invoke(registry, type, pending);
         }
      } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
         LOGGER.warn("Could not register the custom particles; vanilla ones are used instead.", exception);
      }
   }
}
