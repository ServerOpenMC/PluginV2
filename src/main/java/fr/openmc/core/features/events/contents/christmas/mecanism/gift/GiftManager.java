package fr.openmc.core.features.events.contents.christmas.mecanism.gift;

import com.j256.ormlite.stmt.QueryBuilder;
import fr.openmc.api.omcplayer.OMCPlayer;
import fr.openmc.core.OMCPlugin;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.commands.AdminGiftCommands;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.listeners.GiftBreakListener;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.models.DBGift;
import fr.openmc.core.features.events.contents.christmas.mecanism.gift.models.GiftType;
import fr.openmc.core.features.events.contents.christmas.registry.ChristmasRegistry;
import fr.openmc.core.lifecycle.integration.OMCLogger;
import fr.openmc.core.lifecycle.interfaces.HasCommands;
import fr.openmc.core.lifecycle.interfaces.HasListeners;
import fr.openmc.core.lifecycle.interfaces.db.DBTable;
import fr.openmc.core.lifecycle.interfaces.db.HasDatabase;
import fr.openmc.core.lifecycle.listeners.ListenerFactory;
import fr.openmc.core.registry.features.Feature;
import fr.openmc.core.registry.loottable.loots.CustomLoot;
import fr.openmc.core.registry.loottable.loots.IdLoot;
import fr.openmc.core.utils.bukkit.ItemUtils;
import fr.openmc.core.utils.bukkit.ParticleUtils;
import fr.openmc.core.utils.world.block.BlockPos;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

public class GiftManager extends Feature implements HasDatabase, HasListeners, HasCommands {
    private final DBTable<DBGift, String> giftTable = DBTable.of(DBGift.class);

    private final ExecutorService threadDb =
            Executors.newSingleThreadExecutor(r -> new Thread(r, "Gift-DB"));

    @Override
    public void onEnable() {
        threadDb.shutdown();
        try {
            threadDb.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {}
    }

    @Override
    public Set<Object> getCommands() {
        return Set.of(
                new AdminGiftCommands()
        );
    }

    @Override
    public Set<ListenerFactory> getListeners() {
        return Set.of(
                GiftBreakListener::new
        );
    }

    @Override
    public List<DBTable<?, ?>> getTables() {
        return List.of(giftTable);
    }

    public void addGift(GiftType type, BlockPos pos, Entity entity) {
        threadDb.execute(() -> {
            try {
                giftTable.create(new DBGift(type, pos, entity));
            } catch (SQLException e) {
                OMCLogger.error("Failed to add gift at {}", pos, e);
            }
        });
    }

    public void removeGift(DBGift dbGift) {
        if (dbGift == null) return;

        threadDb.execute(() -> {
            try {
                giftTable.delete(dbGift);
            } catch (SQLException e) {
                OMCLogger.error("Failed to remove gift", e);
            }
        });
    }

    public CompletableFuture<DBGift> getGift(BlockPos pos) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                QueryBuilder<DBGift, String> query = giftTable.queryBuilder();
                query.where()
                        .eq("x", pos.x()).and()
                        .eq("y", pos.y()).and()
                        .eq("z", pos.z());
                return query.queryForFirst();
            } catch (SQLException e) {
                OMCLogger.error("Failed to get gift at {}", pos, e);
                return null;
            }
        }, threadDb);
    }

    public void placeGiftInBlock(Block block) {
        placeGiftInBlock(block, false);
    }

    public void placeGiftInBlock(Block block, boolean bypassRandom) {
        if (!bypassRandom && ThreadLocalRandom.current().nextDouble() >= 0.1) return;

        CustomLoot loot = ChristmasRegistry.LOOT_TABLES.CHRISTMAS_ICE.selectRandomLoot();

        if (!(loot instanceof IdLoot idLoot && idLoot.getId() != null)) return;

        Location center = block.getLocation();
        BlockPos b = BlockPos.of(block);

        switch (idLoot.getId()) {
            case "common" -> {
                Entity entity = ChristmasRegistry.MOBS.GIFT_COMMON.spawn(center);
                addGift(GiftType.COMMON, b, entity);
            }
            case "rare" -> {
                Entity entity = ChristmasRegistry.MOBS.GIFT_RARE.spawn(center);
                addGift(GiftType.RARE, b, entity);
            }
            case "legendary" -> {
                Entity entity = ChristmasRegistry.MOBS.GIFT_LEGENDARY.spawn(center);
                addGift(GiftType.LEGENDARY, b, entity);
            }
            case "onirisme" -> {
                Entity entity = ChristmasRegistry.MOBS.GIFT_ONIRISME.spawn(center);
                addGift(GiftType.ONIRISME, b, entity);
            }
            default -> {}
        }
    }

    public void breakGift(BlockPos pos, OMCPlayer player) {
        getGift(pos).thenApply(gift -> {
            if (gift == null) return null;

            Location particlePos = pos.toLocation().add(0.5, 0.5, 0.5);

            Bukkit.getScheduler().runTask(OMCPlugin.getInstance(), () -> {
                switch (gift.getType()) {
                    case COMMON -> {
                        ParticleUtils.spawnDispersingParticles(
                                particlePos,
                                Particle.SCRAPE,
                                10,
                                15,
                                1d,
                                null
                        );
                        ItemUtils.giveItem(
                                player,
                                ChristmasRegistry.ITEMS.COMMON_GIFT.getBest(),
                                1);
                    }
                    case RARE -> {
                        ParticleUtils.spawnDispersingParticles(
                                particlePos,
                                Particle.SCRAPE,
                                10,
                                15,
                                1d,
                                null
                        );
                        ItemUtils.giveItem(
                                player,
                                ChristmasRegistry.ITEMS.RARE_GIFT.getBest(),
                                1);
                    }
                    case LEGENDARY -> {
                        ParticleUtils.spawnDispersingParticles(
                                particlePos,
                                Particle.TRAIL,
                                10,
                                15,
                                1d,
                                null
                        );
                        ItemUtils.giveItem(
                                player,
                                ChristmasRegistry.ITEMS.LEGENDARY_GIFT.getBest(),
                                1);
                    }
                    case ONIRISME -> {
                        ParticleUtils.spawnDispersingParticles(
                                particlePos,
                                Particle.SONIC_BOOM,
                                10,
                                15,
                                1d,
                                null
                        );
                        ItemUtils.giveItem(
                                player,
                                ChristmasRegistry.ITEMS.ONIRISIME_GIFT.getBest(),
                                1);
                    }
                }

                gift.removeGiftEntity();
                removeGift(gift);
            });

            return gift;
        });
    }
}
