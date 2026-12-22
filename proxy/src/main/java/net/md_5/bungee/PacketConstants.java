package net.md_5.bungee;

import net.md_5.bungee.protocol.packet.Respawn;

public class PacketConstants
{

    public static final Respawn DIM1_SWITCH = new Respawn( 1, "default", 0L, (short) 0, (short) 0, (short) 0, "default", false, false, false, null );
    public static final Respawn DIM2_SWITCH = new Respawn( -1, "default", 0L, (short) 0, (short) 0, (short) 0, "default", false, false, false, null );
}
