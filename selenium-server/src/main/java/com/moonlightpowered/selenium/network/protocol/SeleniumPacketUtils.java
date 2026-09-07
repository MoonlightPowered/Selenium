package com.moonlightpowered.selenium.network.protocol;

import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.server.level.ServerLevel;

public class SeleniumPacketUtils {

    public static <T extends PacketListener> void ensureRunningOnSameThreadHighPriority(final Packet<T> packet, final T listener, final ServerLevel level) throws RunningOnDifferentThreadException {
        SeleniumPacketUtils.ensureRunningOnSameThreadHighPriority(packet, listener, level.getServer().packetProcessor());
    }

    public static <T extends PacketListener> void ensureRunningOnSameThreadHighPriority(final Packet<T> packet, final T listener, final PacketProcessor packetProcessor) throws RunningOnDifferentThreadException {
        if (!packetProcessor.isSameThread()) {
            packetProcessor.selenium$scheduleHighPriorityIfPossible(listener, packet);
            throw RunningOnDifferentThreadException.RUNNING_ON_DIFFERENT_THREAD;
        }
    }

}
