package hu.petidev;

import hu.petidev.alias.AliasRegistry;
import hu.petidev.command.ReloadCommand;
import hu.petidev.listener.AliasTabCompleteListener;
import hu.petidev.listener.PlayerCommandAliasListener;
import hu.petidev.listener.ServerCommandAliasListener;
import java.io.File;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Lets players and console run configured command aliases that forward to real commands.
 */
public class CommandAlias extends JavaPlugin {

  @Override
  public void onEnable() {
    saveResource("aliases.yml", false);
    File aliasesFile = new File(getDataFolder(), "aliases.yml");
    AliasRegistry registry = new AliasRegistry(aliasesFile, getLogger());
    int count = registry.reload();
    getLogger().info("Loaded " + count + " command alias(es).");

    getServer().getPluginManager()
        .registerEvents(new PlayerCommandAliasListener(registry), this);
    getServer().getPluginManager()
        .registerEvents(new ServerCommandAliasListener(registry), this);
    getServer().getPluginManager()
        .registerEvents(new AliasTabCompleteListener(registry, getLogger()), this);

    PluginCommand reloadCommand = getCommand("commandalias");
    if (reloadCommand != null) {
      reloadCommand.setExecutor(new ReloadCommand(registry));
    }
  }
}
