package com.neural.plugin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowman;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public class NeuralPlugin extends JavaPlugin {

    private final Map<UUID, NeuralSnowman> neuralSnowmen = new HashMap<>();
    private BukkitTask updateTask;

    @Override
    public void onEnable() {
        getLogger().info("NeuralPlugin enabled! Neural networks coming online...");

        // Start update task - runs every tick (20 times per second)
        updateTask = Bukkit.getScheduler().runTaskTimer(this, () -> {
            Iterator<Map.Entry<UUID, NeuralSnowman>> iterator = neuralSnowmen.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, NeuralSnowman> entry = iterator.next();
                NeuralSnowman ns = entry.getValue();

                // Remove if snowman is dead or player offline
                if (!ns.getSnowman().isValid() || !ns.getOwner().isOnline()) {
                    iterator.remove();
                    continue;
                }

                // Update with auto-training enabled
                ns.update(true);
            }
        }, 0L, 1L); // Run every tick

        getLogger().info("Neural snowman update task started!");
    }

    @Override
    public void onDisable() {
        getLogger().info("NeuralPlugin disabled! Neural networks shutting down...");

        // Cancel update task
        if (updateTask != null) {
            updateTask.cancel();
        }

        // Remove all neural snowmen
        for (NeuralSnowman ns : neuralSnowmen.values()) {
            ns.getSnowman().remove();
        }
        neuralSnowmen.clear();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("neural")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("This command can only be used by players!");
                return true;
            }

            Player player = (Player) sender;

            if (args.length == 0) {
                showHelp(player);
                return true;
            }

            String subcommand = args[0].toLowerCase();

            switch (subcommand) {
                case "spawn":
                    return handleSpawn(player);

                case "train":
                    return handleTrain(player, args);

                case "stop":
                    return handleStop(player);

                case "stats":
                    return handleStats(player);

                case "reset":
                    return handleReset(player);

                case "info":
                    return handleInfo(player);

                case "test":
                    player.sendMessage("§aNeuralPlugin is working! Ready for neural networks.");
                    return true;

                default:
                    showHelp(player);
                    return true;
            }
        }
        return false;
    }

    private void showHelp(Player player) {
        player.sendMessage("§6=== Neural Plugin Commands ===");
        player.sendMessage("§e/neural spawn §7- Spawn a neural snowman");
        player.sendMessage("§e/neural train [steps] §7- Train your snowman (default: 10 steps)");
        player.sendMessage("§e/neural stop §7- Remove your neural snowman");
        player.sendMessage("§e/neural stats §7- View training statistics");
        player.sendMessage("§e/neural reset §7- Reset the neural network");
        player.sendMessage("§e/neural info §7- View network weights");
    }

    private boolean handleSpawn(Player player) {
        // Remove existing snowman if any
        NeuralSnowman existing = neuralSnowmen.get(player.getUniqueId());
        if (existing != null) {
            existing.getSnowman().remove();
            neuralSnowmen.remove(player.getUniqueId());
        }

        // Spawn new snowman in front of player
        Location spawnLoc = player.getLocation().add(player.getLocation().getDirection().multiply(3));
        spawnLoc.setY(player.getLocation().getY());

        Snowman snowman = (Snowman) player.getWorld().spawnEntity(spawnLoc, EntityType.SNOW_GOLEM);
        NeuralSnowman neuralSnowman = new NeuralSnowman(snowman, player);

        neuralSnowmen.put(player.getUniqueId(), neuralSnowman);

        player.sendMessage("§aSpawned Neural Snowman!");
        player.sendMessage("§7It will learn to move based on your position.");
        player.sendMessage("§7Watch it learn in real-time, or use §e/neural train§7 for supervised learning.");

        return true;
    }

    private boolean handleTrain(Player player, String[] args) {
        NeuralSnowman ns = neuralSnowmen.get(player.getUniqueId());
        if (ns == null) {
            player.sendMessage("§cYou don't have a neural snowman! Use /neural spawn");
            return true;
        }

        int steps = 10;
        if (args.length > 1) {
            try {
                steps = Integer.parseInt(args[1]);
                steps = Math.max(1, Math.min(1000, steps)); // Clamp between 1 and 1000
            } catch (NumberFormatException e) {
                player.sendMessage("§cInvalid number of steps!");
                return true;
            }
        }

        player.sendMessage("§6Training neural network for " + steps + " steps...");

        // Perform supervised training
        for (int i = 0; i < steps; i++) {
            ns.trainStep();
        }

        player.sendMessage("§aTraining complete!");
        player.sendMessage(ns.getStats());

        return true;
    }

    private boolean handleStop(Player player) {
        NeuralSnowman ns = neuralSnowmen.remove(player.getUniqueId());
        if (ns == null) {
            player.sendMessage("§cYou don't have a neural snowman!");
            return true;
        }

        ns.getSnowman().remove();
        player.sendMessage("§eNeural snowman removed!");

        return true;
    }

    private boolean handleStats(Player player) {
        NeuralSnowman ns = neuralSnowmen.get(player.getUniqueId());
        if (ns == null) {
            player.sendMessage("§cYou don't have a neural snowman! Use /neural spawn");
            return true;
        }

        player.sendMessage(ns.getStats());
        return true;
    }

    private boolean handleReset(Player player) {
        NeuralSnowman ns = neuralSnowmen.get(player.getUniqueId());
        if (ns == null) {
            player.sendMessage("§cYou don't have a neural snowman! Use /neural spawn");
            return true;
        }

        ns.resetBrain();
        player.sendMessage("§eNeural network reset! All weights randomized.");
        player.sendMessage("§7The snowman will start learning from scratch.");

        return true;
    }

    private boolean handleInfo(Player player) {
        NeuralSnowman ns = neuralSnowmen.get(player.getUniqueId());
        if (ns == null) {
            player.sendMessage("§cYou don't have a neural snowman! Use /neural spawn");
            return true;
        }

        player.sendMessage("§6=== Neural Network Info ===");
        player.sendMessage("§eArchitecture: 1 input -> 2 hidden -> 1 output");
        player.sendMessage("§eInput: Your relative X position");
        player.sendMessage("§eOutput: Movement direction");
        player.sendMessage("");
        player.sendMessage(ns.getStats());

        return true;
    }
}
