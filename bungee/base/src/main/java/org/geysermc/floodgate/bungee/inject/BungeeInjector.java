/*
 * Copyright (c) 2019-2023 GeyserMC. http://geysermc.org
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 *
 * @author GeyserMC
 * @link https://github.com/GeyserMC/Floodgate
 */

package org.geysermc.floodgate.bungee.inject;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.lang.reflect.Field;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.netty.PipelineUtils;
import net.md_5.bungee.protocol.MinecraftEncoder;
import net.md_5.bungee.protocol.Varint21LengthFieldExtraBufPrepender;
import net.md_5.bungee.protocol.Varint21LengthFieldPrepender;
import org.geysermc.floodgate.bungee.util.BungeeReflectionUtils;
import org.geysermc.floodgate.core.inject.Netty4PlatformInjector;
import org.geysermc.floodgate.core.logger.FloodgateLogger;
import org.geysermc.floodgate.core.util.ReflectionUtils;

@Singleton
public final class BungeeInjector extends Netty4PlatformInjector {
    private static final String BUNGEE_INIT = "floodgate-bungee-init";

    @Inject FloodgateLogger logger;
    @Getter private boolean injected;

    @Override
    public void inject() {
        try {
            ProxyServer.getInstance().unsafe();
        } catch (NoSuchMethodError ignored) {
            logger.error("You're running an outdated version of BungeeCord. Please update BungeeCord to the latest version!");
            throw new Error("You're running an outdated version of BungeeCord. Please update BungeeCord to the latest version!");
        }

        Unsafe unsafe = ProxyServer.getInstance().unsafe();
        BungeeChannelInitializer frontend = unsafe.getFrontendChannelInitializer();
        unsafe.setFrontendChannelInitializer(BungeeChannelInitializer.create(channel -> {
            if (!frontend.getChannelAcceptor().accept(channel)) {
                return false;
            }
            injectClient(channel, true);
            return true;
        }));

        BungeeChannelInitializer backend = unsafe.getBackendChannelInitializer();
        unsafe.setBackendChannelInitializer(BungeeChannelInitializer.create(channel -> {
            if (!backend.getChannelAcceptor().accept(channel)) {
                return false;
            }
            injectClient(channel, false);
            return true;
        }));
        injected = true;
    }

    @Override
    public boolean canRemoveInjection() {
        return false;
    }

    @Override
    public void removeInjection() {
        throw new IllegalStateException(
                "Floodgate cannot remove itself from Bungee without a reboot");
    }

    void injectClient(Channel channel, boolean clientToProxy) {
        injectAddonsCall(channel, !clientToProxy);
        addInjectedClient(channel);
    }
}
