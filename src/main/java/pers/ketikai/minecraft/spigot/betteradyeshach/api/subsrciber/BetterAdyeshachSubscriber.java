package pers.ketikai.minecraft.spigot.betteradyeshach.api.subsrciber;

import ink.ptms.adyeshach.core.Adyeshach;
import ink.ptms.adyeshach.core.AdyeshachHologram;
import ink.ptms.adyeshach.core.AdyeshachHologramHandler;
import ink.ptms.adyeshach.core.entity.EntityInstance;
import ink.ptms.adyeshach.core.entity.controller.Controller;
import ink.ptms.adyeshach.core.event.AdyeshachEntityDestroyEvent;
import ink.ptms.adyeshach.core.event.AdyeshachEntitySpawnEvent;
import ink.ptms.adyeshach.core.event.AdyeshachEntityVisibleEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import pers.ketikai.minecraft.spigot.betteradyeshach.api.service.BetterAdyeshachService;
import pers.ketikai.minecraft.spigot.betteradyeshach.service.BetterAdyeshachServiceImpl;
import team.idealstate.sugar.next.context.Bean;
import team.idealstate.sugar.next.context.Context;
import team.idealstate.sugar.next.context.annotation.component.Subscriber;
import team.idealstate.sugar.next.context.annotation.feature.Autowired;
import team.idealstate.sugar.next.context.aware.ContextAware;
import team.idealstate.sugar.validate.Validation;
import team.idealstate.sugar.validate.annotation.NotNull;
import team.idealstate.sugar.validate.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Subscriber
public class BetterAdyeshachSubscriber implements Listener, ContextAware {

    private final Map<UUID, Map<UUID, AdyeshachHologram>> holograms = new ConcurrentHashMap<>();
    private volatile BetterAdyeshachService service;

    private void updateTitle(Player player, EntityInstance entity, UUID playerId, UUID entityId) {
        List<String> title = service.getTitle(player, entity.getId());
        Map<UUID, AdyeshachHologram> byPlayer = holograms
                .computeIfAbsent(playerId, k -> new ConcurrentHashMap<>());
        if (title != null && !title.isEmpty()) {
            AdyeshachHologram hologram = byPlayer
                    .computeIfAbsent(entityId, k -> {
                        AdyeshachHologramHandler handler = Adyeshach.INSTANCE.api().getHologramHandler();
                        return handler.createHologram(player, generateLocation(entity), Collections.emptyList(), false);
                    });
            hologram.teleport(generateLocation(entity));
            StringJoiner joiner = new StringJoiner(" ");
            title.forEach(joiner::add);
            hologram.update(Collections.singletonList(joiner.toString()));
        } else {
            AdyeshachHologram hologram = byPlayer.remove(entityId);
            if (hologram != null) {
                hologram.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void on(AdyeshachEntitySpawnEvent event) {
        EntityInstance entity = event.getEntity();
        for (Player player : entity.getVisiblePlayers()) {
            updateTitle(player, entity, player.getUniqueId(), entity.getNormalizeUniqueId());
        }
        entity.registerController(new TitleController(entity));
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void on(AdyeshachEntityDestroyEvent event) {
        EntityInstance entity = event.getEntity();
        UUID entityId = entity.getNormalizeUniqueId();
        for (Map<UUID, AdyeshachHologram> byPlayer : holograms.values()) {
            AdyeshachHologram hologram = byPlayer.remove(entityId);
            if (hologram != null) {
                hologram.remove();
            }
        }
        entity.unregisterController(TitleController.class);
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void on(AdyeshachEntityVisibleEvent event) {
        Player player = event.getViewer();
        EntityInstance entity = event.getEntity();
        updateTitle(player, entity, player.getUniqueId(), entity.getNormalizeUniqueId());
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void on(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Map<UUID, AdyeshachHologram> byPlayer = holograms.remove(player.getUniqueId());
        if (byPlayer ==null || byPlayer.isEmpty()) {
            return;
        }
        for (AdyeshachHologram hologram : byPlayer.values()) {
            hologram.remove();
        }
    }

    @Autowired
    public void setService(@NotNull BetterAdyeshachService service) {
        this.service = service;
    }

    private static volatile Context context;

    @Override
    public void setContext(@NotNull Context context) {
        BetterAdyeshachSubscriber.context = context;
    }

    private Location generateLocation(EntityInstance entity) {
        Location location = entity.getLocation();
        location.setY(location.getY() + entity.getEntitySize().getHeight() + 0.5);
        return location;
    }

    public static class TitleController extends Controller {

        public TitleController(@Nullable EntityInstance entity) {
            super(entity);
        }

        @Override
        public void tick() {
            EntityInstance entity = getEntity();
            if (entity == null) {
                return;
            }
            Bean<BetterAdyeshachSubscriber> bean = BetterAdyeshachSubscriber.context.getBean(BetterAdyeshachSubscriber.class);
            if (bean == null) {
                return;
            }
            BetterAdyeshachSubscriber subscriber = bean.getInstance();
            UUID entityId = entity.getNormalizeUniqueId();
            for (Player player : entity.getVisiblePlayers()) {
                Map<UUID, AdyeshachHologram> byPlayer = subscriber.holograms.get(player.getUniqueId());
                if (byPlayer == null || byPlayer.isEmpty()) {
                    continue;
                }
                AdyeshachHologram hologram = byPlayer.get(entityId);
                if (hologram == null) {
                    continue;
                }
                hologram.teleport(subscriber.generateLocation(entity));
            }
        }

        @NotNull
        @Override
        public String id() {
            return "B_ADY_TITLE";
        }

        @Override
        public boolean shouldExecute() {
            return true;
        }
    }
}
