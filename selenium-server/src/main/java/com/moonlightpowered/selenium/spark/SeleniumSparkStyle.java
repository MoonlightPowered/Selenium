package com.moonlightpowered.selenium.spark;

import com.google.common.collect.ImmutableMap;
import gg.pufferfish.pufferfish.PufferfishSparkStyle;
import me.lucko.spark.paper.common.platform.serverconfig.ConfigParser;
import net.kyori.adventure.text.format.TextColor;
import org.jspecify.annotations.NullMarked;
import java.util.HashMap;
import java.util.Map;

@NullMarked
public class SeleniumSparkStyle extends PufferfishSparkStyle {

    private final TextColor titleColor = TextColor.color(160, 255, 250);
    private final TextColor dataColor = TextColor.color(90, 255, 180);

    private final TextColor prefixColor = TextColor.color(0, 210, 255);

    private final TextColor healthGoodColor = TextColor.color(90, 255, 200);
    private final TextColor healthMediumColor = TextColor.color(255, 200, 80);
    private final TextColor healthBadColor = TextColor.color(255, 120, 80);

    @Override
    public TextColor getTitleColor() {
        return this.titleColor;
    }

    @Override
    public TextColor getDataColor() {
        return this.dataColor;
    }

    @Override
    public TextColor getPrefixColor() {
        return this.prefixColor;
    }

    @Override
    public String getPrefix() {
        return "\uD83C\uDF1F";
    }

    @Override
    public TextColor getHealthGoodColor() {
        return this.healthGoodColor;
    }

    @Override
    public TextColor getHealthMediumColor() {
        return this.healthMediumColor;
    }

    @Override
    public TextColor getHealthBadColor() {
        return this.healthBadColor;
    }

    @Override
    public Map<String, ConfigParser> getPlatformConfigs() {
        Map<String, ConfigParser> configs = new HashMap<>(super.getPlatformConfigs());
        configs.put("selenium/", SplitYamlConfigParser.INSTANCE);
        return ImmutableMap.copyOf(configs);
    }

}
