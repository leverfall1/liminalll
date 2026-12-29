package lim;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.*;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class Liminal extends JavaPlugin implements Listener {

    private static String worldName(int i) { return String.format("lim_%02d", i + 1); }

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(new Bedrock(this), this);
        // уже посещённые миры грузим сразу, чтобы игроки заходили туда, где вышли
        for (int i = 0; i < Theme.ALL.length; i++)
            if (new File(Bukkit.getWorldContainer(), worldName(i)).isDirectory()) load(i);
        // фиксированное время суток
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (int i = 0; i < Theme.ALL.length; i++) {
                World w = Bukkit.getWorld(worldName(i));
                if (w != null) w.setTime(Theme.ALL[i].time());
            }
        }, 1L, 100L);
    }

    private World load(int i) {
        World w = Bukkit.getWorld(worldName(i));
        if (w != null) return w;
        return new WorldCreator(worldName(i))
                .generator(new Gen(Theme.ALL[i]))
                .generateStructures(false)
                .createWorld();
    }

    private void send(Player p, int i) {
        World w = load(i);
        if (w == null) return;
        p.setFallDistance(0);
        p.teleport(new Location(w, 8.5, Gen.FLOOR + 1, 8.5));
        p.setFallDistance(0);
        p.showTitle(net.kyori.adventure.title.Title.title(
                Component.text(Theme.ALL[i].title()), Component.text("измерение " + (i + 1) + " / 30")));
    }

    /** Случайное из ещё не посещённых; когда все пройдены — любое. */
    private int next(Player p) {
        NamespacedKey key = new NamespacedKey(this, "visited");
        int mask = p.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < Theme.ALL.length; i++)
            if ((mask & (1 << i)) == 0 && !p.getWorld().getName().equals(worldName(i))) free.add(i);
        if (free.isEmpty()) { mask = 0; free.add(ThreadLocalRandom.current().nextInt(Theme.ALL.length)); }
        int i = free.get(ThreadLocalRandom.current().nextInt(free.size()));
        p.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, mask | (1 << i));
        return i;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        Player p = e.getPlayer();
        if (p.getGameMode() == GameMode.SPECTATOR) return;
        if (e.getTo().getY() < p.getWorld().getMinHeight() - 10) send(p, next(p));
    }

    @EventHandler
    public void onSpawn(CreatureSpawnEvent e) {
        if (e.getLocation().getWorld().getName().startsWith("lim_")
                && e.getSpawnReason() == CreatureSpawnEvent.SpawnReason.NATURAL) e.setCancelled(true);
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (!(s instanceof Player p) || a.length == 0) return false;
        if (a[0].equalsIgnoreCase("exit")) {
            p.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
        } else if (a[0].equalsIgnoreCase("list")) {
            for (int i = 0; i < Theme.ALL.length; i++) p.sendMessage((i + 1) + ". " + Theme.ALL[i].title());
        } else if (a[0].equalsIgnoreCase("tp") && a.length > 1 && p.isOp()) {
            try {
                int i = Integer.parseInt(a[1]) - 1;
                if (i < 0 || i >= Theme.ALL.length) return false;
                send(p, i);
            } catch (NumberFormatException ex) { return false; }
        } else return false;
        return true;
    }
}
