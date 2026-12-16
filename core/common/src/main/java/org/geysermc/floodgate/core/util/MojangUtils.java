package org.geysermc.floodgate.core.util;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.jodah.expiringmap.ExpiringMap;
import org.geysermc.floodgate.api.event.skin.SkinApplyEvent.SkinData;
import org.geysermc.floodgate.core.http.mojang.SessionServerClient;
import org.geysermc.floodgate.core.logger.FloodgateLogger;
import org.geysermc.floodgate.core.skin.SkinDataImpl;

@Singleton
public final class MojangUtils {
    @Inject SessionServerClient sessionClient;
    @Inject FloodgateLogger logger;

    private final Map<UUID, SkinData> skinCache = ExpiringMap.builder()
            .expiration(5, TimeUnit.MINUTES)
            .maxSize(500)
            .build();

    public CompletableFuture<SkinData> skinFor(UUID uuid) {
        var cached = skinCache.get(uuid);
        if (cached != null) {
            return CompletableFuture.completedFuture(cached);
        }

        return sessionClient.profileWithProperties(uuid)
                .thenApply(skin -> {
                    var texture = skin != null ? skin.texture() : null;
                    SkinData skinData = SkinDataImpl.DEFAULT_SKIN;
                    if (texture != null) {
                        skinData = new SkinDataImpl(texture.value(), texture.signature());
                    }
                    skinCache.put(uuid, skinData);
                    return skinData;
                }).exceptionally(exception -> {
                    logger.debug("Unexpected skin fetch error for " + uuid, exception);
                    return SkinDataImpl.DEFAULT_SKIN;
                });
    }
}
