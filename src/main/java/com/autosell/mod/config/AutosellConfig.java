package com.autosell.mod.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "autosell")
public class AutosellConfig implements ConfigData {

    @Comment("Delay dalam ticks (20 ticks = 1 detik)")
    public int interactDelay = 5;
    public int guiWaitTimeout = 40;
    public int sellDelay = 15;

    public boolean autoCloseGui = true;
    public boolean enableAutoSell = true;

    public static AutosellConfig get() {
        return AutoConfig.getConfigHolder(AutosellConfig.class).getConfig();
    }
}