package hu.petidev;

import hu.petidev.alias.AliasCommandRegistrar;
import hu.petidev.alias.AliasRegistry;
import hu.petidev.command.ReloadCommand;
import hu.petidev.listener.AliasTabCompleteListener;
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
    AliasCommandRegistrar registrar =
        new AliasCommandRegistrar(this, registry, getServer().getCommandMap());
    int count = registrar.reload();
    getLogger().info("Loaded " + count + " command alias(es).");

    getServer().getPluginManager()
        .registerEvents(new AliasTabCompleteListener(registry, getServer().getCommandMap()), this);

    PluginCommand reloadCommand = getCommand("commandalias");
    if (reloadCommand != null) {
      reloadCommand.setExecutor(new ReloadCommand(registrar));
    }
  }
}
