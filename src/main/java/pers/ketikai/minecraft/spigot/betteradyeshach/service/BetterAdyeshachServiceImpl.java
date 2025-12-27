/*
 *    better-adyeshach
 *    Copyright (C) 2025  ketikai
 *
 *    This program is free software: you can redistribute it and/or modify
 *    it under the terms of the GNU General Public License as published by
 *    the Free Software Foundation, either version 3 of the License, or
 *    (at your option) any later version.
 *
 *    This program is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *    GNU General Public License for more details.
 *
 *    You should have received a copy of the GNU General Public License
 *    along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package pers.ketikai.minecraft.spigot.betteradyeshach.service;

import static ink.ptms.adyeshach.impl.entity.trait.impl.TraitTitleKt.getTraitTitle;
import static ink.ptms.adyeshach.impl.entity.trait.impl.TraitTitleKt.setTraitTitle;
import static ink.ptms.adyeshach.impl.entity.trait.impl.TraitViewConditionKt.getTraitViewCondition;
import static ink.ptms.adyeshach.impl.entity.trait.impl.TraitViewConditionKt.setTraitViewCondition;
import static team.idealstate.sugar.next.boot.mybatis.MyBatis.ISOLATION_LEVEL_READ_COMMITTED;
import static team.idealstate.sugar.next.boot.mybatis.MyBatis.ISOLATION_LEVEL_REPEATABLE_READ;
import static team.idealstate.sugar.next.boot.mybatis.MyBatis.ISOLATION_LEVEL_SERIALIZABLE;

import ink.ptms.adyeshach.core.Adyeshach;
import ink.ptms.adyeshach.core.AdyeshachHologramHandler;
import ink.ptms.adyeshach.core.entity.EntityInstance;
import ink.ptms.adyeshach.core.entity.EntityTypes;
import ink.ptms.adyeshach.core.entity.manager.Manager;
import ink.ptms.adyeshach.core.entity.manager.ManagerType;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.function.Function;

import ink.ptms.adyeshach.core.event.AdyeshachEntityVisibleEvent;
import org.apache.ibatis.type.JdbcType;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pers.ketikai.minecraft.spigot.betteradyeshach.api.configuration.ConfigurationHolder;
import pers.ketikai.minecraft.spigot.betteradyeshach.api.service.BetterAdyeshachService;
import pers.ketikai.minecraft.spigot.betteradyeshach.configuration.BetterAdyeshachConfiguration;
import pers.ketikai.minecraft.spigot.betteradyeshach.data.BetterAdyeshachTitle;
import pers.ketikai.minecraft.spigot.betteradyeshach.mapper.BetterAdyeshachTitleMapper;
import team.idealstate.sugar.logging.Log;
import team.idealstate.sugar.next.boot.mybatis.MyBatis;
import team.idealstate.sugar.next.context.annotation.component.Service;
import team.idealstate.sugar.next.context.annotation.feature.Autowired;
import team.idealstate.sugar.next.context.lifecycle.Initializable;
import team.idealstate.sugar.next.database.annotation.Transaction;
import team.idealstate.sugar.validate.annotation.NotNull;

@Service
public class BetterAdyeshachServiceImpl implements BetterAdyeshachService, ConfigurationHolder, Initializable {

    private volatile BetterAdyeshachConfiguration configuration;

    private EntityInstance findNPC(Player player, String id) {
        List<EntityInstance> entities = Adyeshach.INSTANCE
                .api()
                .getPublicEntityManager(ManagerType.PERSISTENT)
                .getEntityById(id);
        if (entities.isEmpty()) {
            return null;
        }
        EntityInstance result = null;
        String viewCondition = generateViewCondition(player);
        for (EntityInstance entity : entities) {
            List<String> condition = getTraitViewCondition(entity);
            if (condition.isEmpty()) {
                continue;
            }
            if (viewCondition.equals(condition.get(0))) {
                result = entity;
                break;
            }
        }
        return result == null ? entities.get(0) : result;
    }

    @Override
    public boolean createNPC(Player player, String type, String id) {
        Manager manager = Adyeshach.INSTANCE.api().getPublicEntityManager(ManagerType.PERSISTENT);
        if (findNPC(player, id) != null) {
            return false;
        }
        manager.create(EntityTypes.valueOf(type), player.getLocation(), entity -> {
            setTraitViewCondition(entity, Collections.singletonList(generateViewCondition(player)));
        });
        return true;
    }

    private String generateViewCondition(Player player) {
        return "check player uuid == " + player.getUniqueId();
    }

    @Override
    public boolean removeNPC(Player player, String id) {
        Manager manager = Adyeshach.INSTANCE.api().getPublicEntityManager(ManagerType.PERSISTENT);
        EntityInstance entity = findNPC(player, id);
        if (entity == null) {
            return false;
        }
        manager.remove(entity);
        return true;
    }

    private volatile BetterAdyeshachTitleMapper titleMapper;

    @Autowired
    public void setTitleMapper(@NotNull BetterAdyeshachTitleMapper titleMapper) {
        this.titleMapper = titleMapper;
    }

    @Override
    @Transaction(isolationLevel = ISOLATION_LEVEL_SERIALIZABLE)
    public void initialize() {
        titleMapper.createTable();
    }

    private static String asContent(List<String> parameter) {
        if (parameter.isEmpty()) {
            return "";
        }
        StringJoiner joiner = new StringJoiner("\n");
        joiner.add("");
        parameter.forEach(joiner::add);
        return joiner.toString();
    }

    private static List<String> asTitle(String content) {
        if (content == null || content.isEmpty()) {
            return new ArrayList<>(0);
        }
        String[] split = content.split("\n", -1);
        return new ArrayList<>(Arrays.asList(split).subList(1, split.length));
    }

    @Override
    public List<String> getTitle(Player player, String id) {
        EntityInstance entity = findNPC(player, id);
        if (entity == null) {
            return null;
        }
        BetterAdyeshachTitle query = query(player, entity);
        if (query == null) {
            return null;
        }
        return asTitle(query.getContent());
    }

    @Transaction(isolationLevel = ISOLATION_LEVEL_READ_COMMITTED)
    public BetterAdyeshachTitle query(Player player, EntityInstance entity) {
        BetterAdyeshachTitle record = new BetterAdyeshachTitle();
        record.setPlayerId(player.getUniqueId());
        record.setEntityId(entity.getNormalizeUniqueId());
        return titleMapper.select(record);
    }

    @Transaction(isolationLevel = ISOLATION_LEVEL_REPEATABLE_READ)
    public BetterAdyeshachTitle update(Player player, EntityInstance entity, Function<BetterAdyeshachTitle, Boolean> function) {
        BetterAdyeshachTitle record = query(player, entity);
        if (record == null) {
            record = new BetterAdyeshachTitle();
            record.setPlayerId(player.getUniqueId());
            record.setEntityId(entity.getNormalizeUniqueId());
        }
        if (function.apply(record)) {
            titleMapper.update(record);
            return record;
        }
        return null;
    }

    private BetterAdyeshachTitle updateAndRefresh(Player player, EntityInstance entity, Function<BetterAdyeshachTitle, Boolean> function) {
        BetterAdyeshachTitle record = update(player, entity, function);
        if (record == null) {
            return null;
        }
        Bukkit.getPluginManager().callEvent(new AdyeshachEntityVisibleEvent(entity, player, entity.isVisibleViewer(player)));
        return record;
    }

    @Override
    public boolean insertTitle(Player player, String id, String title) {
        EntityInstance entity = findNPC(player, id);
        if (entity == null) {
            return false;
        }
        return updateAndRefresh(player, entity, record -> {
            List<String> content = asTitle(record.getContent());
            if (content.isEmpty()) {
                record.setContent(asContent(Collections.singletonList(title)));
                return true;
            }

            if (configuration.getUnique() && content.contains(title)) {
                return false;
            }

            List<String> newContent = new ArrayList<>(content.size() + 1);
            newContent.addAll(content);
            newContent.add(title);
            record.setContent(asContent(newContent));
            return true;
        }) != null;
    }

    @Override
    public boolean removeTitle(Player player, String id, String title) {
        EntityInstance entity = findNPC(player, id);
        if (entity == null) {
            return false;
        }
        return updateAndRefresh(player, entity, record -> {
            List<String> content = asTitle(record.getContent());
            if (content.isEmpty()) {
                return false;
            }

            if (!content.contains(title)) {
                return false;
            }

            List<String> newContent = new ArrayList<>(content.size() + 1);
            for (String t : content) {
                if (title.equals(t)) {
                    continue;
                }
                newContent.add(t);
            }
            record.setContent(asContent(newContent));
            return true;
        }) != null;
    }

    @Override
    public boolean replaceTitle(Player player, String id, String title, String replacement) {
        EntityInstance entity = findNPC(player, id);
        if (entity == null) {
            return false;
        }
        return updateAndRefresh(player, entity, record -> {
            List<String> content = asTitle(record.getContent());
            if (content.isEmpty()) {
                return false;
            }

            if (!content.contains(title)) {
                return false;
            }

            boolean changed = false;
            boolean flag = true;
            boolean unique = configuration.getUnique();
            List<String> newContent = new ArrayList<>(content.size());
            for (String t : content) {
                if (flag && title.equals(t)) {
                    newContent.add(replacement);
                    flag = !unique;
                    changed = true;
                } else {
                    newContent.add(t);
                }
            }
            if (!changed) {
                return false;
            }
            record.setContent(asContent(newContent));
            return true;
        }) != null;
    }

    @Override
    public boolean clearTitle(Player player, String id) {
        EntityInstance entity = findNPC(player, id);
        if (entity == null) {
            return false;
        }
        return updateAndRefresh(player, entity, record -> {
            List<String> content = asTitle(record.getContent());
            if (content.isEmpty()) {
                return false;
            }
            record.setContent(asContent(Collections.emptyList()));
            return true;
        }) != null;
    }

    @Override
    @Autowired
    public void setConfiguration(@NotNull BetterAdyeshachConfiguration configuration) {
        this.configuration = configuration;
    }
}
