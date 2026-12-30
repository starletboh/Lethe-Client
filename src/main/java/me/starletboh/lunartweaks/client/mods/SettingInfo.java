package me.starletboh.lunartweaks.client.mods;


import java.util.List;

public sealed interface SettingInfo {
    String key();

    record Toggle(String key) implements SettingInfo {}
    record Slider(String key, double min, double max) implements SettingInfo {}
    record NumberInput(String key) implements SettingInfo {}
    record TextInput(String key) implements SettingInfo {}
    record Choice(String key, List<String> choices) implements SettingInfo {}
    record KeyInput(String key) implements SettingInfo {}
    record ColorInput(String key) implements SettingInfo {}
    record DrawInput(String key) implements SettingInfo {}

}