package me.pajic.microdurability;

import me.fzzyhmstrs.fzzy_config.annotations.Version;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedColor;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

import java.awt.*;

@Version(version = 1)
public class ModConfig extends Config {

    public ModConfig() {
        super(MicroDurability.id("config"));
    }

    public ArmorBars armorBars = new ArmorBars();
    public LowDurabilityWarning lowDurabilityWarning = new LowDurabilityWarning();

    public static class ArmorBars extends ConfigSection {
        public ValidatedBoolean displayArmorBars = new ValidatedBoolean();
        public ValidatedBoolean displayBarsForUndamagedArmor = new ValidatedBoolean();
        public ValidatedInt yOffset = new ValidatedInt(0, 50, -30);
        public ValidatedBoolean useCustomBarColorForUndamagedArmor = new ValidatedBoolean(false);
        public ValidatedColor customBarColorForUndamagedArmor = new ValidatedColor(Color.WHITE, false);
    }

    public static class LowDurabilityWarning extends ConfigSection {
        public ValidatedBoolean displayWarningForTools = new ValidatedBoolean();
        public ValidatedBoolean displayWarningForArmor = new ValidatedBoolean();
        public ValidatedBoolean onlyOnMendingItems = new ValidatedBoolean();
        public ValidatedInt minDurabilityPointsBeforeWarning = new ValidatedInt(100, 250, 1);
        public ValidatedInt minDurabilityPercentageBeforeWarning = new ValidatedInt(10, 99, 1);
        public ValidatedFloat blinkTime = new ValidatedFloat(1F, 5F, 0F);
    }
}
