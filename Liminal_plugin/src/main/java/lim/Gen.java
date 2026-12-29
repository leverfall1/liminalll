package lim;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.generator.*;
import java.util.List;
import java.util.Random;

/** Бесконечная генерация: каждый блок зависит только от сида и координат. */
public class Gen extends ChunkGenerator {
    static final int FLOOR = 64;
    private final Theme th;

    Gen(Theme th) { this.th = th; }

    private static int hash(long seed, int a, int b, int salt) {
        long h = seed + a * 341873128712L + b * 132897987541L + salt * 42317861L;
        h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
        h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
        return (int) ((h ^ (h >>> 31)) >>> 33);
    }

    @Override
    public void generateNoise(WorldInfo info, Random random, int cx, int cz, ChunkData data) {
        for (int dx = 0; dx < 16; dx++)
            for (int dz = 0; dz < 16; dz++)
                column(info.getSeed(), cx * 16 + dx, cz * 16 + dz, dx, dz, data);
    }

    private void column(long seed, int x, int z, int dx, int dz, ChunkData d) {
        int s = th.cell(), h = th.height(), top = FLOOR + h + 1;
        int gx = Math.floorDiv(x, s), gz = Math.floorDiv(z, s);
        int lx = Math.floorMod(x, s), lz = Math.floorMod(z, s);
        int mid = s / 2;
        boolean spawn = Math.abs(x - 8) <= 2 && Math.abs(z - 8) <= 2;
        // дыра в пустоту примерно в каждой 20-й ячейке: вход в следующее измерение
        boolean hole = !spawn && hash(seed, gx, gz, 9) % 20 == 0
                && Math.abs(lx - mid) <= 1 && Math.abs(lz - mid) <= 1;
        boolean lamp = lx == mid && lz == mid;

        if (th.layout() == Theme.Layout.PLATFORMS) {
            boolean gap = !spawn && (lx < 2 || lz < 2) && !(lx == mid || lz == mid);
            if (!gap && !hole) d.setBlock(dx, FLOOR, dz, lamp ? th.light() : th.floor());
            if (!spawn && lx == 2 && lz == 2 && hash(seed, gx, gz, 1) % 3 == 0)
                for (int y = 1; y <= h; y++) d.setBlock(dx, FLOOR + y, dz, th.wall());
            return;
        }

        if (!hole) d.setBlock(dx, FLOOR, dz, th.floor());
        if (th.ceil() != Material.AIR) d.setBlock(dx, top, dz, lamp ? th.light() : th.ceil());
        else if (lamp && !hole) d.setBlock(dx, FLOOR, dz, th.light());
        if (spawn) return;

        boolean west = lx == 0, north = lz == 0;
        boolean wall = false;
        switch (th.layout()) {
            case MAZE -> wall = (west && hash(seed, gx, gz, 1) % 5 < 3 && lz != mid)
                             || (north && hash(seed, gx, gz, 2) % 5 < 3 && lx != mid);
            case ROOMS -> wall = (west && Math.abs(lz - mid) > 1) || (north && Math.abs(lx - mid) > 1);
            case PILLARS -> wall = lx < 2 && lz < 2;
            case CORRIDORS -> {
                // стены вдоль Z с дверями и редкими поперечными проходами
                wall = west && !(lz == mid && hash(seed, gx, gz, 3) % 2 == 0);
                if (north && hash(seed, gx, gz, 4) % 6 == 0 && Math.abs(lx - mid) > 0) wall = true;
            }
            case POOLS -> {
                wall = (west || north) && Math.abs((west ? lz : lx) - mid) > 2;
                boolean pool = lx > 2 && lx < s - 2 && lz > 2 && lz < s - 2 && !hole
                        && hash(seed, gx, gz, 5) % 2 == 0;
                if (pool) {
                    d.setBlock(dx, FLOOR - 2, dz, lamp ? th.light() : th.floor());
                    d.setBlock(dx, FLOOR - 1, dz, Material.WATER);
                    d.setBlock(dx, FLOOR, dz, Material.WATER);
                } else if (!hole) d.setBlock(dx, FLOOR - 1, dz, th.floor());
                // бортики под водой, чтобы она не утекала
                if (!pool && !hole) d.setBlock(dx, FLOOR - 2, dz, th.floor());
            }
            case HOUSES -> house(seed, gx, gz, lx, lz, dx, dz, d);
            case FOREST -> tree(seed, gx, gz, lx, lz, dx, dz, d);
            default -> { }
        }
        if (wall) for (int y = 1; y <= h; y++) d.setBlock(dx, FLOOR + y, dz, th.wall());
    }

    private void house(long seed, int gx, int gz, int lx, int lz, int dx, int dz, ChunkData d) {
        int a = 3, b = th.cell() - 4;
        if (lx < a || lx > b || lz < a || lz > b || hash(seed, gx, gz, 6) % 7 == 0) return;
        int h = th.height(), m = (a + b) / 2;
        boolean edge = lx == a || lx == b || lz == a || lz == b;
        d.setBlock(dx, FLOOR + h, dz, lx == m && lz == m ? th.light() : th.wall());
        if (!edge) return;
        for (int y = 1; y < h; y++) {
            boolean door = lz == a && lx == m && y <= 2;
            boolean window = y == 2 && (lx + lz) % 3 == 0;
            if (!door) d.setBlock(dx, FLOOR + y, dz, window ? Material.GLASS : th.wall());
        }
    }

    private void tree(long seed, int gx, int gz, int lx, int lz, int dx, int dz, ChunkData d) {
        int s = th.cell(), tx = 2 + hash(seed, gx, gz, 7) % (s - 4), tz = 2 + hash(seed, gx, gz, 8) % (s - 4);
        int h = th.height() - 2 + hash(seed, gx, gz, 10) % 3;
        int dist = Math.abs(lx - tx) + Math.abs(lz - tz);
        if (dist == 0) for (int y = 1; y <= h; y++) d.setBlock(dx, FLOOR + y, dz, th.wall());
        if (dist <= 2) d.setBlock(dx, FLOOR + h + 1, dz, dist == 1 ? th.light() : th.wall());
    }

    @Override
    public Location getFixedSpawnLocation(World w, Random r) {
        return new Location(w, 8.5, FLOOR + 1, 8.5);
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(WorldInfo info) {
        return new BiomeProvider() {
            @Override public Biome getBiome(WorldInfo i, int x, int y, int z) { return th.biome(); }
            @Override public List<Biome> getBiomes(WorldInfo i) { return List.of(th.biome()); }
        };
    }
}
