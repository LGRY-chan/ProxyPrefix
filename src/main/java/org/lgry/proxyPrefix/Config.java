package org.lgry.proxyPrefix;

import org.checkerframework.checker.units.qual.C;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public class Config {
    @Comment("Message displayed when setting a prefix")
    private String setPrefixMessage = "<green>Prefix has been set to <reset><prefix>";

    @Comment("Message displayed when prefix is too long")
    private String prefixTooLongMessage = "<red>Prefix is too long<reset>";

    @Comment("Max length of prefix.\n" +
            "Color codes are not included in the character count.")
    private int maxPrefixLength = 10;

    @Comment("Alias of /prefix command")
    private String alias = "prf";

    @Comment("Message displayed when prefix argument is empty")
    private String prefixGuideMessage = "<yellow>/prefix <prefix></yellow> to set prefix.\n" +
            "for colored prefix, visit <gold><click:open_url:'https://www.birdflop.com/resources/rgb/'>here</click></gold> for more information.";

    public String getSetPrefixMessage() {return setPrefixMessage;}
    public String getPrefixTooLongMessage() {return prefixTooLongMessage;}
    public int getMaxPrefixLength() {return maxPrefixLength;}
    public String getAlias() {return alias;}
    public String getPrefixGuideMessage() {return prefixGuideMessage;}
}
