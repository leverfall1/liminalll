package lim;

import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.player.*;
import org.bukkit.plugin.Plugin;
import java.util.*;

/** Бедрок ломается 5 минут и ничего не выпадает. */
public class Bedrock implements Listener {
    private static final int NEED = 5 * 60 * 20; // тики

    private static final class Mining {
        Block block; int done; int lastSwing;
    }

    private final Map<UUID, Mining> active = new HashMap<>();
    private int tick;

    Bedrock(Plugin plugin) {
        Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    @EventHandler
    public void onDamage(BlockDamageEvent e) { start(e.getPlayer(), e.getBlock()); }

    @EventHandler
    public void onClick(PlayerInteractEvent e) {
        if (e.getAction() == Action.LEFT_CLICK_BLOCK && e.getClickedBlock() != null)
            start(e.getPlayer(), e.getClickedBlock());
    }

    private void start(Player p, Block b) {
        if (b.getType() != Material.BEDROCK || p.getGameMode() != GameMode.SURVIVAL) return;
        Mining m = active.get(p.getUniqueId());
        if (m == null || !m.block.equals(b)) {
            if (m != null) p.sendBlockDamage(m.block.getLocation(), 0f, p.getEntityId() + 100000);
            m = new Mining();
            m.block = b;
            active.put(p.getUniqueId(), m);
        }
        m.lastSwing = tick;
    }

    @EventHandler
    public void onSwing(PlayerAnimationEvent e) {
        Mining m = active.get(e.getPlayer().getUniqueId());
        if (m != null) m.lastSwing = tick;
    }

    private void tick() {
        tick++;
        Iterator<Map.Entry<UUID, Mining>> it = active.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            Player p = Bukkit.getPlayer(entry.getKey());
            Mining m = entry.getValue();
            if (p == null) { it.remove(); continue; }
            boolean holding = tick - m.lastSwing <= 10
                    && m.block.getType() == Material.BEDROCK
                    && m.block.equals(p.getTargetBlockExact(5));
            if (!holding) {
                p.sendBlockDamage(m.block.getLocation(), 0f, p.getEntityId() + 100000);
                it.remove();
                continue;
            }
            m.done++;
            if (m.done % 10 == 0) {
                p.sendBlockDamage(m.block.getLocation(), Math.min(1f, (float) m.done / NEED), p.getEntityId() + 100000);
                int left = (NEED - m.done) / 20;
                p.sendActionBar(Component.text(String.format("Бедрок: %d:%02d", left / 60, left % 60)));
            }
            if (m.done >= NEED) {
                BlockBreakEvent ev = new BlockBreakEvent(m.block, p); // уважаем приваты
                ev.setDropItems(false);
                Bukkit.getPluginManager().callEvent(ev);
                if (!ev.isCancelled()) m.block.setType(Material.AIR);
                it.remove();
            }
        }
    }
}
