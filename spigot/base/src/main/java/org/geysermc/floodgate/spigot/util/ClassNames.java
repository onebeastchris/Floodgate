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

package org.geysermc.floodgate.spigot.util;

import static org.geysermc.floodgate.core.util.ReflectionUtils.castedStaticBooleanValue;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getBooleanValue;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getClassSilently;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getConstructor;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getField;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getFieldOfType;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getMethod;
import static org.geysermc.floodgate.core.util.ReflectionUtils.getValue;
import static org.geysermc.floodgate.core.util.ReflectionUtils.invoke;
import static org.geysermc.floodgate.core.util.ReflectionUtils.makeAccessible;
import static org.geysermc.floodgate.spigot.util.MappingUtils.classFor;
import static org.geysermc.floodgate.spigot.util.MappingUtils.fieldFor;
import static org.geysermc.floodgate.spigot.util.MappingUtils.methodFor;

import com.mojang.authlib.GameProfile;
import io.netty.channel.ChannelHandlerContext;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.SocketAddress;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import javax.annotation.CheckForNull;
import org.bukkit.OfflinePlayer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.floodgate.core.util.Constants;
import org.geysermc.floodgate.core.util.ReflectionUtils;

@SuppressWarnings("PMD.SystemPrintln")
public class ClassNames {
    public static final Class<?> MINECRAFT_SERVER;
    public static final Class<?> SERVER_CONNECTION;
    public static final Class<?> HANDSHAKE_PACKET;
    public static final Class<?> LOGIN_START_PACKET;
    public static final Class<?> LOGIN_LISTENER;
    @Nullable public static final Class<?> CLIENT_INTENT;

    @Nullable public static final Constructor<OfflinePlayer> CRAFT_OFFLINE_PLAYER_CONSTRUCTOR;
    @Nullable public static final Constructor<OfflinePlayer> CRAFT_NEW_OFFLINE_PLAYER_CONSTRUCTOR;
    @Nullable public static final Constructor<?> NAME_AND_ID_CONSTRUCTOR;
    @Nullable public static final Constructor<?> LOGIN_HANDLER_CONSTRUCTOR;
    @Nullable public static final Constructor<?> HANDSHAKE_PACKET_CONSTRUCTOR;

    public static final Field SOCKET_ADDRESS;
    public static final Field HANDSHAKE_HOST;
    public static final Field LOGIN_PROFILE;
    public static final Field PACKET_LISTENER;

    @Nullable public static final Field HANDSHAKE_PORT;
    @Nullable public static final Field HANDSHAKE_PROTOCOL;
    @Nullable public static final Field HANDSHAKE_INTENTION;

    @Nullable public static final Field PAPER_DISABLE_USERNAME_VALIDATION;
    @Nullable public static final BooleanSupplier PAPER_VELOCITY_SUPPORT;

    public static final Method GET_PROFILE_METHOD;

    @Nullable public static final Method GET_ENTITY_HUMAN_METHOD;
    @Nullable public static final Field GAME_PROFILE_FIELD;

    public static final Method LOGIN_DISCONNECT;
    public static final Method NETWORK_EXCEPTION_CAUGHT;
    @Nullable public static final Method INIT_UUID;
    @Nullable public static final Method FIRE_LOGIN_EVENTS;
    @Nullable public static final Method FIRE_LOGIN_EVENTS_GAME_PROFILE;
    @Nullable public static final Method CALL_PLAYER_PRE_LOGIN_EVENTS;
    @Nullable public static final Method START_CLIENT_VERIFICATION;

    public static final BooleanSupplier BUNGEE_SUPPORT;

    public static final boolean IS_FOLIA;
    public static final boolean IS_PRE_1_20_2;
    public static final boolean IS_POST_LOGIN_HANDLER;

    static {
        // ahhhhhhh, this class should really be reworked at this point

        // SpigotSkinApplier
        Class<?> craftPlayerClass = MappingUtils.craftbukkitClass("entity.CraftPlayer");
        GET_PROFILE_METHOD = getMethod(craftPlayerClass, "getProfile");
        requireNonNull(GET_PROFILE_METHOD, "Get profile method");

        GET_ENTITY_HUMAN_METHOD = getMethod(craftPlayerClass, "getHandle");
        Class<?> entityHumanClass = getClassSilently("net.minecraft.world.entity.player.EntityHuman");
        if (entityHumanClass == null) {
            entityHumanClass = getClassSilently("net.minecraft.world.entity.player.Player");
        }
        if (entityHumanClass != null) {
            // Spigot obfuscates field name
            GAME_PROFILE_FIELD = getFieldOfType(entityHumanClass, GameProfile.class);
        } else {
            GAME_PROFILE_FIELD = null;
        }

        // SpigotInjector
        MINECRAFT_SERVER = classFor("net.minecraft.server", "MinecraftServer");

        SERVER_CONNECTION = classFor(
                "net.minecraft.server.network", "ServerConnectionListener", "ServerConnection"
        );

        // WhitelistUtils
        Class<?> craftServerClass = MappingUtils.craftbukkitClass("CraftServer");
        Class<OfflinePlayer> craftOfflinePlayerClass = MappingUtils.craftbukkitClass("CraftOfflinePlayer");

        CRAFT_OFFLINE_PLAYER_CONSTRUCTOR = getConstructor(
                craftOfflinePlayerClass, true, craftServerClass, GameProfile.class);

        if (CRAFT_OFFLINE_PLAYER_CONSTRUCTOR == null) { // Changed in 1.21.9
            Class<?> nameAndIdClass = getClassSilently("net.minecraft.server.players.NameAndId");

            CRAFT_NEW_OFFLINE_PLAYER_CONSTRUCTOR = getConstructor(
                    craftOfflinePlayerClass, true, craftServerClass, nameAndIdClass);

            NAME_AND_ID_CONSTRUCTOR = getConstructor(nameAndIdClass, true, GameProfile.class);
        } else {
            CRAFT_NEW_OFFLINE_PLAYER_CONSTRUCTOR = null;
            NAME_AND_ID_CONSTRUCTOR = null;
        }

        // SpigotDataHandler
        Class<?> networkManager =
                classFor("net.minecraft.network", "Connection", "NetworkManager");

        SOCKET_ADDRESS = getFieldOfType(networkManager, SocketAddress.class, false);

        HANDSHAKE_PACKET = classFor(
                "net.minecraft.network.protocol.handshake",
                "ClientIntentionPacket",
                "PacketHandshakingInSetProtocol"
        );

        HANDSHAKE_HOST = getFieldOfType(HANDSHAKE_PACKET, String.class);
        requireNonNull(HANDSHAKE_HOST, "Handshake host");

        LOGIN_START_PACKET = classFor(
                "net.minecraft.network.protocol.login",
                "ServerboundHelloPacket",
                "PacketLoginInStart"
        );

        LOGIN_LISTENER = classFor(
                "net.minecraft.server.network",
                "ServerLoginPacketListenerImpl",
                "LoginListener"
        );

        LOGIN_PROFILE = getFieldOfType(LOGIN_LISTENER, GameProfile.class);
        requireNonNull(LOGIN_PROFILE, "Profile from LoginListener");

        LOGIN_DISCONNECT = getMethod(LOGIN_LISTENER, "disconnect", String.class);
        requireNonNull(LOGIN_DISCONNECT, "LoginListener's disconnect method");

        NETWORK_EXCEPTION_CAUGHT = getMethod(
                networkManager,
                "exceptionCaught",
                ChannelHandlerContext.class, Throwable.class
        );

        // there are multiple no-arg void methods
        // Pre 1.20.2 uses initUUID so if it's null, we're on 1.20.2 or later
        INIT_UUID = getMethod(LOGIN_LISTENER, "initUUID");
        IS_PRE_1_20_2 = INIT_UUID != null;

        // somewhere during 1.20.4 md_5 moved PreLogin logic to CraftBukkit
        CALL_PLAYER_PRE_LOGIN_EVENTS = getMethod(
                LOGIN_LISTENER,
                "callPlayerPreLoginEvents",
                GameProfile.class
        );
        IS_POST_LOGIN_HANDLER = CALL_PLAYER_PRE_LOGIN_EVENTS != null;

        if (IS_PRE_1_20_2) {
            Class<?> packetListenerClass = classFor("net.minecraft.network", "PacketListener");
            PACKET_LISTENER = getFieldOfType(networkManager, packetListenerClass);
        } else {
            // We get the field by name on 1.20.2+ as there are now multiple fields of this type in network manager.
            // We need the second one, the packetListener. Not disconnectListener

            // PacketListener packetListener of NetworkManager
            Field packetListener = fieldFor(networkManager, "packetListener", "q");

            if (Boolean.TYPE.equals(packetListener.getType())) {
                // We're on Spigot between 1.20.2 and 26.1 (obfuscated names are dropped after).
                // In the last version of obfuscated field names of Spigot (1.21.11), the name changed :/
                packetListener = getField(networkManager, "n");
            }

            PACKET_LISTENER = packetListener;
            makeAccessible(PACKET_LISTENER);
        }
        requireNonNull(PACKET_LISTENER, "Packet listener");

        if (IS_POST_LOGIN_HANDLER) {
            makeAccessible(CALL_PLAYER_PRE_LOGIN_EVENTS);

            Method startClientVerification =
                    getMethod(LOGIN_LISTENER, "startOfflineClientVerification", GameProfile.class);
            if (startClientVerification == null) {
                // Renamed to startOfflineClientVerification in 26.4
                startClientVerification =
                        methodFor(LOGIN_LISTENER, "startClientVerification", "b", GameProfile.class);
            }
            START_CLIENT_VERIFICATION = startClientVerification;
            requireNonNull(START_CLIENT_VERIFICATION, "startClientVerification");
            makeAccessible(START_CLIENT_VERIFICATION);

            LOGIN_HANDLER_CONSTRUCTOR = null;
            FIRE_LOGIN_EVENTS = null;
            FIRE_LOGIN_EVENTS_GAME_PROFILE = null;
        } else {
            Class<?> loginHandler = classFor(
                    "net.minecraft.server.network",
                    "ServerLoginPacketListenerImpl$LoginHandler",
                    "LoginListener$LoginHandler"
            );

            LOGIN_HANDLER_CONSTRUCTOR =
                    getConstructor(loginHandler, true, LOGIN_LISTENER);
            requireNonNull(LOGIN_HANDLER_CONSTRUCTOR, "LoginHandler constructor");

            FIRE_LOGIN_EVENTS = getMethod(loginHandler, "fireEvents");

            // LoginHandler().fireEvents(GameProfile)
            FIRE_LOGIN_EVENTS_GAME_PROFILE = getMethod(loginHandler, "fireEvents", GameProfile.class);
            requireNonNull(FIRE_LOGIN_EVENTS, FIRE_LOGIN_EVENTS_GAME_PROFILE,
                    "fireEvents from LoginHandler", "fireEvents(GameProfile) from LoginHandler");

            START_CLIENT_VERIFICATION = null;
        }

        PAPER_DISABLE_USERNAME_VALIDATION = getField(LOGIN_LISTENER,
                "iKnowThisMayNotBeTheBestIdeaButPleaseDisableUsernameValidation");

        if (Constants.DEBUG_MODE) {
            System.out.println("Paper disable username validation field exists? " +
                    (PAPER_DISABLE_USERNAME_VALIDATION != null));
        }

        // ProxyUtils
        Class<?> spigotConfig = getClassSilently("org.spigotmc.SpigotConfig");

        Class<?> paperConfigNew = getClassSilently(
                "io.papermc.paper.configuration.GlobalConfiguration");
        Method paperConfigGet = null;
        Field paperConfigProxies = null;
        if (paperConfigNew != null) {
            paperConfigGet = requireNonNull(getMethod(paperConfigNew, "get"),
                    "GlobalConfiguration get");
            paperConfigProxies = requireNonNull(getField(paperConfigNew, "proxies"),
                    "Proxies field");
        }

        if (spigotConfig != null) {
            Field bungee = requireNonNull(getField(spigotConfig, "bungee"), "Bungee field");
            BUNGEE_SUPPORT = () -> castedStaticBooleanValue(bungee);
        } else {
            // 26.4 dropped the Spigot config, BungeeCord support moved to Paper's proxies config
            requireNonNull(paperConfigNew, "Spigot config");
            Method configGet = paperConfigGet;
            Field configProxies = paperConfigProxies;
            Field paperConfigBungee = requireNonNull(
                    getField(configProxies.getType(), "bungeeCord"),
                    "bungeeCord field");
            Field paperBungeeEnabled = requireNonNull(
                    getField(paperConfigBungee.getType(), "enabled"),
                    "BungeeCord enabled field");
            BUNGEE_SUPPORT = () -> {
                Object paperConfigInstance = invoke(null, configGet);
                Object proxiesInstance = getValue(paperConfigInstance, configProxies);
                Object bungeeInstance = getValue(proxiesInstance, paperConfigBungee);
                return getBooleanValue(bungeeInstance, paperBungeeEnabled);
            };
        }

        if (paperConfigNew != null) {
            // 1.19 and later
            Method configGet = paperConfigGet;
            Field configProxies = paperConfigProxies;
            Field paperConfigVelocity = requireNonNull(
                    getField(configProxies.getType(), "velocity"),
                    "velocity field");
            Field paperVelocityEnabled = requireNonNull(
                    getField(paperConfigVelocity.getType(), "enabled"),
                    "Velocity enabled field");
            PAPER_VELOCITY_SUPPORT = () -> {
                Object paperConfigInstance = invoke(null, configGet);
                Object proxiesInstance = getValue(paperConfigInstance, configProxies);
                Object velocityInstance = getValue(proxiesInstance, paperConfigVelocity);
                return getBooleanValue(velocityInstance, paperVelocityEnabled);
            };
        } else {
            // Pre-1.19
            Class<?> paperConfig = getClassSilently(
                    "com.destroystokyo.paper.PaperConfig");

            if (paperConfig != null) {
                Field velocitySupport = getField(paperConfig, "velocitySupport");
                // velocitySupport field is null pre-1.13
                PAPER_VELOCITY_SUPPORT = velocitySupport != null ?
                        () -> castedStaticBooleanValue(velocitySupport) : null;
            } else {
                PAPER_VELOCITY_SUPPORT = null;
            }
        }

        IS_FOLIA = ReflectionUtils.getClassSilently(
                "io.papermc.paper.threadedregions.RegionizedServer"
        ) != null;

        if (!IS_PRE_1_20_2) {
            // PacketHandshakingInSetProtocol is now a record
            // This means its fields are now private and final
            // We therefore must use reflection to obtain the constructor
            CLIENT_INTENT = classFor("net.minecraft.network.protocol.handshake", "ClientIntent");
            requireNonNull(CLIENT_INTENT, "Client intent enum");

            HANDSHAKE_PACKET_CONSTRUCTOR = getConstructor(HANDSHAKE_PACKET, false, int.class,
                    String.class, int.class, CLIENT_INTENT);
            requireNonNull(HANDSHAKE_PACKET_CONSTRUCTOR, "Handshake packet constructor");

            Field a = fieldFor(HANDSHAKE_PACKET, "STREAM_CODEC", "a");
            requireNonNull(a, "Handshake \"a\" field (protocol version, or stream codec)");

            if (a.getType().isPrimitive()) { // 1.20.2 - 1.20.4: a is the protocol version (int)
                HANDSHAKE_PROTOCOL = a;
                HANDSHAKE_PORT = getField(HANDSHAKE_PACKET, "c");
            } else { // 1.20.5: a is the stream_codec thing, so everything is shifted
                HANDSHAKE_PROTOCOL = fieldFor(HANDSHAKE_PACKET, "protocolVersion", "b");
                HANDSHAKE_PORT = fieldFor(HANDSHAKE_PACKET, "port", "d");
            }

            requireNonNull(HANDSHAKE_PROTOCOL, "Handshake protocol");
            makeAccessible(HANDSHAKE_PROTOCOL);

            requireNonNull(HANDSHAKE_PORT, "Handshake port");
            makeAccessible(HANDSHAKE_PORT);

            HANDSHAKE_INTENTION = getFieldOfType(HANDSHAKE_PACKET, CLIENT_INTENT);
            requireNonNull(HANDSHAKE_INTENTION, "Handshake intention");
            makeAccessible(HANDSHAKE_INTENTION);
        } else {
            CLIENT_INTENT = null;
            HANDSHAKE_PACKET_CONSTRUCTOR = null;
            HANDSHAKE_PORT = null;
            HANDSHAKE_PROTOCOL = null;
            HANDSHAKE_INTENTION = null;
        }
    }

    private static <T> T requireNonNull(T toCheck, String objectName) {
        return Objects.requireNonNull(toCheck, objectName + " cannot be null");
    }

    // Ensure one of two is not null
    private static <T> T requireNonNull(
            @CheckForNull T toCheck,
            @CheckForNull T toCheck2,
            @CheckForNull String objectName,
            @CheckForNull String objectName2
    ) {
        return Objects.requireNonNull(toCheck != null ? toCheck : toCheck2,
                objectName2 + " cannot be null if " + objectName + " is null");
    }
}
