package org.lgry.proxyPrefix;

import com.google.inject.Inject;
import com.velocitypowered.api.command.BrigadierCommand;
import com.velocitypowered.api.command.Command;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.Dependency;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import org.slf4j.Logger;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.hocon.HoconConfigurationLoader;
import org.spongepowered.configurate.loader.ConfigurationLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Plugin(id = "proxyprefix", name = "ProxyPrefix", version = BuildConstants.VERSION, dependencies = {
        @Dependency(id = "luckperms")
})
public class ProxyPrefix {

    private final ProxyServer server;
    private final Logger logger;
    private Path dataDirectory;
    private LuckPerms luckPerms;
    private Config config;

    public Config getConfig() {return config;}
    public Logger getLogger() {return logger;}

    @Inject
    public ProxyPrefix(ProxyServer proxyServer, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = proxyServer;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        this.luckPerms = LuckPermsProvider.get();
        PrefixChangeCore.setLuckPerms(luckPerms);
        loadConfig();

        CommandManager manager = server.getCommandManager();
        CommandMeta meta = manager.metaBuilder(config.getAlias()).plugin(this).build();
        manager.register(meta, PrefixCommand.register(this));
        //manager.register(PrefixCommand.register());
    }

    private void loadConfig() {
        // 1. 폴더가 없으면 생성
        if (!Files.exists(dataDirectory)) {
            try {
                Files.createDirectories(dataDirectory);
            } catch (IOException e) {
                logger.error("Failed to generate folder", e);
            }
        }

        Path configFile = dataDirectory.resolve("config.toml");

        // 2. 로더 설정
        ConfigurationLoader<CommentedConfigurationNode> loader = HoconConfigurationLoader.builder()
                .path(configFile)
                .build();

        try {
            // 3. 노드 읽기 및 객체 매핑
            CommentedConfigurationNode root = loader.load();
            config = root.get(Config.class);

            // 4. 파일이 비어있거나 처음 실행 시 기본값으로 저장
            if (config == null) {
                config = new Config();
            }

            root.set(Config.class, config);
            loader.save(root);

        } catch (IOException e) {
            logger.error("Failed to load config.", e);
        }
    }
}
