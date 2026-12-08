package dev.kmric.stasis.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Caches PunchyTuningConfig.getActiveMixPackOptionIds() and getMixPackSlotOptionIds(slotId)
 * per ResourceManager instance + reload cycle.
 *
 * Punchy caches getSelectedResourcePackIdsHighToLow() by ResourceManager reference, but
 * recomputes getActiveMixPackOptionIds() (iterating & normalizing every selected resource pack)
 * and getMixPackSlotOptionIds(slotId) dozens of times per tick across its state machines.
 * Both are 100% deterministic until the next resource pack reload.
 */
@Pseudo
@Mixin(targets = "punchy.config.PunchyTuningConfig", remap = false)
public abstract class PunchyTuningConfigMixin {

    @Unique
    private static volatile ResourceManager stasis$cachedActiveRm;

    @Unique
    private static volatile Set<String> stasis$cachedActiveOptions;

    @Unique
    private static volatile ResourceManager stasis$cachedSlotRm;

    @Unique
    private static final ConcurrentHashMap<String, List<String>> stasis$slotOptionsCache = new ConcurrentHashMap<>();

    @Unique
    private static void stasis$invalidateCaches() {
        stasis$cachedActiveRm = null;
        stasis$cachedActiveOptions = null;
        stasis$cachedSlotRm = null;
        stasis$slotOptionsCache.clear();
    }

    @Inject(
        method = "loadAndApply(Lnet/minecraft/server/packs/resources/ResourceManager;)Z",
        at = @At("HEAD"),
        require = 0
    )
    private static void stasis$clearOnReloadStart(ResourceManager manager, CallbackInfoReturnable<Boolean> cir) {
        stasis$invalidateCaches();
    }

    @Inject(
        method = "loadAndApply(Lnet/minecraft/server/packs/resources/ResourceManager;)Z",
        at = @At("RETURN"),
        require = 0
    )
    private static void stasis$clearOnReloadEnd(ResourceManager manager, CallbackInfoReturnable<Boolean> cir) {
        stasis$invalidateCaches();
    }

    @Inject(
        method = "getActiveMixPackOptionIds()Ljava/util/Set;",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void stasis$getCachedActiveMixPackOptionIds(CallbackInfoReturnable<Set<String>> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        ResourceManager rm = mc.getResourceManager();
        if (rm == null) {
            return;
        }
        Set<String> cached = stasis$cachedActiveOptions;
        if (cached != null && stasis$cachedActiveRm == rm) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(
        method = "getActiveMixPackOptionIds()Ljava/util/Set;",
        at = @At("RETURN"),
        require = 0
    )
    private static void stasis$storeActiveMixPackOptionIds(CallbackInfoReturnable<Set<String>> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        ResourceManager rm = mc.getResourceManager();
        Set<String> result = cir.getReturnValue();
        if (rm != null && result != null) {
            stasis$cachedActiveOptions = Set.copyOf(result);
            stasis$cachedActiveRm = rm;
        }
    }

    @Inject(
        method = "getMixPackSlotOptionIds(Ljava/lang/String;)Ljava/util/List;",
        at = @At("HEAD"),
        cancellable = true,
        require = 0
    )
    private static void stasis$getCachedSlotOptionIds(String slotId, CallbackInfoReturnable<List<String>> cir) {
        if (slotId == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        ResourceManager rm = mc.getResourceManager();
        if (rm == null) {
            return;
        }
        if (stasis$cachedSlotRm != rm) {
            stasis$slotOptionsCache.clear();
            stasis$cachedSlotRm = rm;
            return;
        }
        List<String> cached = stasis$slotOptionsCache.get(slotId);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(
        method = "getMixPackSlotOptionIds(Ljava/lang/String;)Ljava/util/List;",
        at = @At("RETURN"),
        require = 0
    )
    private static void stasis$storeSlotOptionIds(String slotId, CallbackInfoReturnable<List<String>> cir) {
        if (slotId == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        ResourceManager rm = mc.getResourceManager();
        List<String> result = cir.getReturnValue();
        if (rm != null && result != null) {
            if (stasis$cachedSlotRm != rm) {
                stasis$slotOptionsCache.clear();
                stasis$cachedSlotRm = rm;
            }
            stasis$slotOptionsCache.put(slotId, List.copyOf(result));
        }
    }
}
