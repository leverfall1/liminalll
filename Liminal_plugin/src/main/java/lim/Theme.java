package lim;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import static org.bukkit.Material.*;

/** 30 измерений. Хочешь своё — меняй строку. */
public record Theme(String title, Layout layout, Material floor, Material wall, Material ceil,
                    Material light, int height, int cell, long time, Biome biome) {

    public enum Layout { MAZE, ROOMS, PILLARS, POOLS, CORRIDORS, HOUSES, FOREST, PLATFORMS }

    private static Theme t(String n, Layout l, Material f, Material w, Material c, Material li,
                           int h, int cell, long time, Biome b) {
        return new Theme(n, l, f, w, c, li, h, cell, time, b);
    }

    public static final Theme[] ALL = {
        t("Жёлтые комнаты", Layout.MAZE, YELLOW_WOOL, YELLOW_TERRACOTTA, SMOOTH_SANDSTONE, OCHRE_FROGLIGHT, 4, 6, 6000, Biome.PLAINS),
        t("Бассейны", Layout.POOLS, SMOOTH_QUARTZ, QUARTZ_BRICKS, SMOOTH_QUARTZ, SEA_LANTERN, 7, 12, 6000, Biome.WARM_OCEAN),
        t("Сломанный скрипт", Layout.ROOMS, BLACK_CONCRETE, PURPLE_CONCRETE, AIR, SHROOMLIGHT, 5, 10, 18000, Biome.THE_VOID),
        t("Страна чудес", Layout.FOREST, MOSS_BLOCK, MUSHROOM_STEM, AIR, SHROOMLIGHT, 9, 11, 13000, Biome.CHERRY_GROVE),
        t("Нижние земли", Layout.PILLARS, DEEPSLATE_TILES, POLISHED_DEEPSLATE, DEEPSLATE, SOUL_LANTERN, 12, 9, 18000, Biome.DEEP_DARK),
        t("Пустой офис", Layout.ROOMS, GRAY_WOOL, WHITE_CONCRETE, SMOOTH_STONE, SEA_LANTERN, 4, 8, 6000, Biome.PLAINS),
        t("Бесконечный отель", Layout.CORRIDORS, RED_WOOL, DARK_OAK_PLANKS, SPRUCE_PLANKS, OCHRE_FROGLIGHT, 4, 9, 18000, Biome.PLAINS),
        t("Тихий пригород", Layout.HOUSES, GRASS_BLOCK, WHITE_TERRACOTTA, AIR, GLOWSTONE, 5, 18, 13000, Biome.PLAINS),
        t("Бледный лес", Layout.FOREST, PALE_MOSS_BLOCK, PALE_OAK_LOG, AIR, OCHRE_FROGLIGHT, 8, 7, 18000, Biome.PALE_GARDEN),
        t("Парковка", Layout.PILLARS, GRAY_CONCRETE, LIGHT_GRAY_CONCRETE, STONE, SEA_LANTERN, 4, 8, 6000, Biome.PLAINS),
        t("Больница", Layout.CORRIDORS, LIGHT_GRAY_CONCRETE, WHITE_CONCRETE, QUARTZ_BLOCK, SEA_LANTERN, 4, 7, 6000, Biome.SNOWY_PLAINS),
        t("Школа после уроков", Layout.CORRIDORS, BIRCH_PLANKS, CYAN_TERRACOTTA, SMOOTH_STONE, GLOWSTONE, 5, 11, 12500, Biome.PLAINS),
        t("Склад", Layout.MAZE, STONE, BOOKSHELF, SPRUCE_PLANKS, GLOWSTONE, 6, 5, 18000, Biome.PLAINS),
        t("Мясные коридоры", Layout.MAZE, NETHERRACK, NETHER_WART_BLOCK, CRIMSON_HYPHAE, SHROOMLIGHT, 4, 5, 18000, Biome.CRIMSON_FOREST),
        t("Ледяной зал", Layout.PILLARS, PACKED_ICE, BLUE_ICE, SNOW_BLOCK, SEA_LANTERN, 10, 10, 6000, Biome.ICE_SPIKES),
        t("Небесные плиты", Layout.PLATFORMS, SMOOTH_QUARTZ, QUARTZ_PILLAR, AIR, SEA_LANTERN, 6, 10, 1000, Biome.PLAINS),
        t("Шахматная пустота", Layout.PLATFORMS, BLACK_CONCRETE, WHITE_CONCRETE, AIR, PEARLESCENT_FROGLIGHT, 8, 8, 18000, Biome.THE_VOID),
        t("Затопленный метрополитен", Layout.POOLS, STONE_BRICKS, MOSSY_STONE_BRICKS, STONE_BRICKS, GLOWSTONE, 5, 10, 18000, Biome.SWAMP),
        t("Торговый центр", Layout.ROOMS, POLISHED_DIORITE, LIGHT_BLUE_STAINED_GLASS, SMOOTH_STONE, SEA_LANTERN, 8, 16, 6000, Biome.PLAINS),
        t("Детская комната", Layout.ROOMS, LIME_WOOL, LIGHT_BLUE_WOOL, WHITE_WOOL, OCHRE_FROGLIGHT, 6, 9, 6000, Biome.PLAINS),
        t("Пустыня домов", Layout.HOUSES, SAND, SMOOTH_SANDSTONE, AIR, GLOWSTONE, 5, 22, 6000, Biome.DESERT),
        t("Ночной квартал", Layout.HOUSES, GRAY_CONCRETE, BRICKS, AIR, OCHRE_FROGLIGHT, 8, 16, 18000, Biome.DARK_FOREST),
        t("Медный завод", Layout.PILLARS, OXIDIZED_CUT_COPPER, COPPER_BLOCK, WEATHERED_COPPER, VERDANT_FROGLIGHT, 7, 7, 18000, Biome.PLAINS),
        t("Грибная низина", Layout.FOREST, MYCELIUM, MUSHROOM_STEM, AIR, SHROOMLIGHT, 6, 9, 14000, Biome.MUSHROOM_FIELDS),
        t("Красная тревога", Layout.CORRIDORS, BLACKSTONE, RED_CONCRETE, BLACKSTONE, REDSTONE_BLOCK, 4, 6, 18000, Biome.BASALT_DELTAS),
        t("Архив", Layout.MAZE, DARK_OAK_PLANKS, BOOKSHELF, DARK_OAK_PLANKS, OCHRE_FROGLIGHT, 7, 7, 18000, Biome.PLAINS),
        t("Зеркальный зал", Layout.PILLARS, TINTED_GLASS, GLASS, AIR, SEA_LANTERN, 9, 6, 18000, Biome.THE_VOID),
        t("Изумрудный сон", Layout.ROOMS, PRISMARINE_BRICKS, DARK_PRISMARINE, PRISMARINE, SEA_LANTERN, 6, 12, 18000, Biome.LUSH_CAVES),
        t("Край реальности", Layout.PLATFORMS, END_STONE_BRICKS, PURPUR_PILLAR, AIR, PEARLESCENT_FROGLIGHT, 10, 14, 18000, Biome.THE_END),
        t("Чёрный экран", Layout.MAZE, BLACK_WOOL, BLACK_CONCRETE, BLACK_CONCRETE, VERDANT_FROGLIGHT, 4, 8, 18000, Biome.THE_VOID),
    };
}
