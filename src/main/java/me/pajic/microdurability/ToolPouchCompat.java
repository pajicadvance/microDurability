package me.pajic.microdurability;

import me.pajic.toolpouch.util.ToolPouchUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStackTemplate;

public class ToolPouchCompat {

    public static ItemStackTemplate tryGetElytra(LocalPlayer player) {
        if (player.isFallFlying()) {
            return ToolPouchUtil.getElytraFromToolPouch(player, false);
        }
        return null;
    }
}
