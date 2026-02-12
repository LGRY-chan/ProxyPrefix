package org.lgry.proxyPrefix;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.node.types.PrefixNode;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PrefixChangeCore {

    public static LuckPerms luckPerms;

    public static void setLuckPerms(LuckPerms luckPerms) {
        PrefixChangeCore.luckPerms = luckPerms;
    }

    public static CompletableFuture<Void> setPrefix(UUID uuid, String prefix, int priority) {

        return luckPerms.getUserManager().loadUser(uuid).thenAccept(user -> {
            user.data().clear(node -> node instanceof PrefixNode);
            PrefixNode prefixNode = PrefixNode.builder(prefix, priority).build();
            user.data().add(prefixNode);
            luckPerms.getUserManager().saveUser(user);
        });
    }
}
