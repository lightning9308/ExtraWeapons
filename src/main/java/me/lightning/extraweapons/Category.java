package me.lightning.extraweapons;

public enum Category {
    ARMOR("Armor"),
    ARMOR_SET("Armor Sets"),
    MELEE("Melee"),
    RANGED("Ranged"),
    THROWABLES("Throwables"),
    MISC("Miscellaneous");

    private final String guiTitle;

    Category(String guiTitle) {
        this.guiTitle = guiTitle;
    }

    public String getGuiTitle() {
        return guiTitle;
    }
    }