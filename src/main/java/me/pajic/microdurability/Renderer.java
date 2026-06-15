package me.pajic.microdurability;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.List;

public class Renderer {

    private static final Minecraft MC = Minecraft.getInstance();
    private static final Identifier WARNING_TEXTURE = Identifier.withDefaultNamespace("world_list/error_highlighted");
    private static final EquipmentSlot[] ARMOR_SLOTS = { EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD };
    private static final boolean TOOL_POUCH_LOADED = FabricLoader.getInstance().isModLoaded("toolpouch");
    private static float warningTimer = 0;

    public static void renderDurabilityBars(GuiGraphicsExtractor guiGraphics, DeltaTracker tickCounter) {
        LocalPlayer player = MC.player;
        if (player != null) {
            if (isStatusAreaHidden()) return;

            int scaledWidth = MC.getWindow().getGuiScaledWidth();
            int scaledHeight = MC.getWindow().getGuiScaledHeight();

            int x = scaledWidth / 2 - 7;
            int y = scaledHeight - 30 - MicroDurability.CONFIG.armorBars.yOffset.get();
            if (player.experienceLevel > 0) y -= 6;

            boolean renderedWarning = MicroDurability.CONFIG.lowDurabilityWarning.displayWarningForArmor.get()
                    && isTimeToShowWarning()
                    && renderArmorWarning(guiGraphics, player, x + 5, y - 12);

            if (!renderedWarning && MicroDurability.CONFIG.armorBars.displayArmorBars.get()) {
                for (ItemStack stack : getArmorStacks(player)) renderBar(guiGraphics, stack, x, y -= 3);
            }
        }
        updateTimer(tickCounter);
    }

    public static void renderDurabilityWarning(GuiGraphicsExtractor guiGraphics, DeltaTracker tickCounter) {
        LocalPlayer player = MC.player;
        if (player != null) {
            if (!MicroDurability.CONFIG.lowDurabilityWarning.displayWarningForTools.get()
                    || isStatusAreaHidden()
                    || !isTimeToShowWarning()
            ) return;

            int scaledWidth = MC.getWindow().getGuiScaledWidth();
            int scaledHeight = MC.getWindow().getGuiScaledHeight();

            ItemStack mainHand = MC.player.getMainHandItem();
            ItemStack offHand = MC.player.getOffhandItem();
            if (shouldWarn(mainHand) || shouldWarn(offHand)) {
                int warningX = scaledWidth / 2 - 1;
                int warningY = scaledHeight / 2 - 17;
                renderWarning(guiGraphics, warningX, warningY);
            }
        }
        updateTimer(tickCounter);
    }

    private static void updateTimer(DeltaTracker tickCounter) {
        if (warningTimer <= 0) warningTimer = MicroDurability.CONFIG.lowDurabilityWarning.blinkTime.get() * 40;
        warningTimer -= tickCounter.getGameTimeDeltaTicks();
    }

    private static boolean renderArmorWarning(GuiGraphicsExtractor guiGraphics, LocalPlayer player, int x, int y) {
        for (ItemStack stack : getArmorStacks(player)) {
            if (!shouldWarn(stack)) continue;
            renderWarning(guiGraphics, x, y);
            return true;
        }
        return false;
    }

    private static boolean shouldWarn(ItemStack stack) {
        if (!stack.isDamageableItem()) return false;
        if (MicroDurability.CONFIG.lowDurabilityWarning.onlyOnMendingItems.get() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.REPAIR_WITH_XP)) return false;
        int durability = stack.getMaxDamage() - stack.getDamageValue();
        boolean damageAbsoluteValueEnough = durability < MicroDurability.CONFIG.lowDurabilityWarning.minDurabilityPointsBeforeWarning.get();
        boolean damagePercentageEnough = (durability * 100f / stack.getMaxDamage()) < MicroDurability.CONFIG.lowDurabilityWarning.minDurabilityPercentageBeforeWarning.get();
        return damageAbsoluteValueEnough && damagePercentageEnough;
    }

    private static boolean isStatusAreaHidden() {
        return MC.gameMode != null ? !MC.gameMode.canHurtPlayer() || MC.gui.hud.isHidden() : MC.gui.hud.isHidden();
    }

    private static boolean isTimeToShowWarning() {
        if (MicroDurability.CONFIG.lowDurabilityWarning.blinkTime.get() < 0.001) return true;
        return warningTimer <= MicroDurability.CONFIG.lowDurabilityWarning.blinkTime.get() * 20;
    }

    private static List<ItemStack> getArmorStacks(LocalPlayer player) {
        List<ItemStack> stacks = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = ItemStack.EMPTY;
            if (slot == EquipmentSlot.CHEST && TOOL_POUCH_LOADED) {
                ItemStackTemplate template = ToolPouchCompat.tryGetElytra(player);
                if (template != null) stack = template.create();
            }
            if (stack.isEmpty()) stack = player.getItemBySlot(slot);
            stacks.add(stack);
        }
        return stacks;
    }

    private static void renderBar(GuiGraphicsExtractor guiGraphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return;
        if (!MicroDurability.CONFIG.armorBars.displayBarsForUndamagedArmor.get() && !stack.isDamaged()) return;
        int color = stack.getBarColor();
        if (!stack.isDamaged() && MicroDurability.CONFIG.armorBars.useCustomBarColorForUndamagedArmor.get()) {
            color = MicroDurability.CONFIG.armorBars.customBarColorForUndamagedArmor.get().argb();
        }
        renderGuiQuad(guiGraphics, x, y, 13, 2, 0);
        renderGuiQuad(guiGraphics, x, y, stack.getBarWidth(), 1, color);
    }

    private static void renderWarning(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, WARNING_TEXTURE, x - 3, y - 3, 16, 16);
    }

    private static void renderGuiQuad(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int color) {
        guiGraphics.fill(x, y, x + width, y + height, ARGB.opaque(color));
    }
}
