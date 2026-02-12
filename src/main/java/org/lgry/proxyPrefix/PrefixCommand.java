package org.lgry.proxyPrefix;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class PrefixCommand {
    public static BrigadierCommand register(ProxyPrefix proxyPrefix) {
        LiteralArgumentBuilder<CommandSource> node = LiteralArgumentBuilder.<CommandSource>literal("prefix")
                .requires(source -> source.hasPermission("user.prefix.use"))
                .executes(commandContext -> {
                    CommandSource source = commandContext.getSource();
                    source.sendMessage(MiniMessage.miniMessage().deserialize(proxyPrefix.getConfig().getPrefixGuideMessage()));
                    return Command.SINGLE_SUCCESS;
                })
                .then(RequiredArgumentBuilder.<CommandSource, String>argument("prefix", StringArgumentType.greedyString())
                        .executes(commandContext -> {
                            CommandSource source = commandContext.getSource();

                            if (!(source instanceof Player)) {
                                source.sendMessage(Component.text("You cannot run this command here!", NamedTextColor.RED));
                                return 0; // 실패 코드
                            }

                            Player player = (Player) source;
                            String newPrefix = StringArgumentType.getString(commandContext, "prefix");

                            if (stripAllStyles(newPrefix).length() > proxyPrefix.getConfig().getMaxPrefixLength()) {
                                source.sendMessage(MiniMessage.miniMessage().deserialize(proxyPrefix.getConfig().getPrefixTooLongMessage()));
                                return 0;
                            }
                            PrefixChangeCore.setPrefix(player.getUniqueId(), "<reset><gray>[<reset>" + newPrefix + "<reset><gray>]<reset> ", 1);

                            player.sendMessage(MiniMessage.miniMessage().deserialize(
                                    proxyPrefix.getConfig().getSetPrefixMessage(),
                                    Placeholder.parsed("prefix", newPrefix)));

                            return Command.SINGLE_SUCCESS;
                        })

                );

        return new BrigadierCommand(node);
    }

    private static String stripAllStyles(String input) {
        if (input == null || input.isEmpty()) return "";

        // 1. &1, &a 같은 레거시 코드를 먼저 날려버립니다.
        // deserialize로 '색상'으로 인식시킨 뒤, plain으로 '글자'만 뽑습니다.
        String noLegacy = PlainTextComponentSerializer.plainText().serialize(
                LegacyComponentSerializer.legacyAmpersand().deserialize(input)
        );

        // 2. 그 다음 <red>, <gradient> 같은 MiniMessage 태그를 날립니다.
        Component noMini = MiniMessage.miniMessage().deserialize(noLegacy);

        // 3. 마지막으로 혹시 남아있을 모든 스타일을 제거하고 순수 텍스트 리턴
        return PlainTextComponentSerializer.plainText().serialize(noMini);

    }
}
