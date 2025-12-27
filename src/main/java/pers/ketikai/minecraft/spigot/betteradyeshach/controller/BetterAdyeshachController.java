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

package pers.ketikai.minecraft.spigot.betteradyeshach.controller;

import java.util.Collection;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pers.ketikai.minecraft.spigot.betteradyeshach.api.configuration.ConfigurationHolder;
import pers.ketikai.minecraft.spigot.betteradyeshach.api.service.BetterAdyeshachService;
import pers.ketikai.minecraft.spigot.betteradyeshach.configuration.BetterAdyeshachConfiguration;
import pers.ketikai.minecraft.spigot.betteradyeshach.util.CommandUtils;
import team.idealstate.sugar.logging.Log;
import team.idealstate.sugar.next.command.Command;
import team.idealstate.sugar.next.command.CommandContext;
import team.idealstate.sugar.next.command.CommandResult;
import team.idealstate.sugar.next.command.annotation.CommandArgument;
import team.idealstate.sugar.next.command.annotation.CommandArgument.ConverterResult;
import team.idealstate.sugar.next.command.annotation.CommandHandler;
import team.idealstate.sugar.next.command.exception.CommandArgumentConversionException;
import team.idealstate.sugar.next.context.Bean;
import team.idealstate.sugar.next.context.Context;
import team.idealstate.sugar.next.context.annotation.component.Controller;
import team.idealstate.sugar.next.context.annotation.feature.Autowired;
import team.idealstate.sugar.next.context.aware.ContextAware;
import team.idealstate.sugar.validate.Validation;
import team.idealstate.sugar.validate.annotation.NotNull;

@Controller(name = "better-adyeshach")
public class BetterAdyeshachController implements Command, ContextAware {

    @CommandHandler
    @NotNull
    public CommandResult reload() {
        try {
            Bean<BetterAdyeshachConfiguration> bean = context.getBean(BetterAdyeshachConfiguration.class);
            Validation.notNull(bean, "未能获取到配置 Bean。");
            assert bean != null;
            if (!configurationHolders.isEmpty()) {
                BetterAdyeshachConfiguration configuration = bean.getInstance();
                for (ConfigurationHolder configurationHolder : configurationHolders) {
                    configurationHolder.setConfiguration(configuration);
                }
            }
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure("未能完成配置重载，错误信息请查看日志输出。");
        }
        return CommandResult.success("已完成配置重载");
    }

    @CommandHandler(value = "npc create {player} {type} {id}")
    @NotNull
    public CommandResult createNPC(
            @NotNull CommandContext context,
            @NotNull @CommandArgument(converter = "convertToPlayer", completer = "completePlayer") Player player,
            @CommandArgument String type,
            @CommandArgument String id) {
        try {
            service.createNPC(player, type, id);
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure(
                    String.format("未能完成私有 NPC 创建操作：(%s, %s, %s)，错误信息请查看日志输出。", player.getName(), type, id));
        }
        return CommandResult.success("已完成私有 NPC 创建操作");
    }

    @CommandHandler(value = "npc remove {player} {id}")
    @NotNull
    public CommandResult removeNPC(
            @NotNull CommandContext context,
            @NotNull @CommandArgument(converter = "convertToPlayer", completer = "completePlayer") Player player,
            @CommandArgument String id) {
        try {
            service.removeNPC(player, id);
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure(String.format("未能完成私有 NPC 移除操作：(%s, %s)，错误信息请查看日志输出。", player.getName(), id));
        }
        return CommandResult.success("已完成私有 NPC 移除操作");
    }

    @CommandHandler(value = "title insert {player} {id} {title}")
    @NotNull
    public CommandResult insertTitle(
            @NotNull CommandContext context,
            @NotNull @CommandArgument(converter = "convertToPlayer", completer = "completePlayer") Player player,
            @CommandArgument String id,
            @CommandArgument String title) {
        try {
            service.insertTitle(player, id, title);
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure(
                    String.format("未能完成头衔赋予操作：(%s, %s, %s)，错误信息请查看日志输出。", player.getName(), id, title));
        }
        return CommandResult.success("已完成头衔赋予操作");
    }

    @CommandHandler(value = "title remove {player} {id} {title}")
    @NotNull
    public CommandResult removeTitle(
            @NotNull CommandContext context,
            @NotNull @CommandArgument(converter = "convertToPlayer", completer = "completePlayer") Player player,
            @CommandArgument String id,
            @CommandArgument String title) {
        try {
            service.removeTitle(player, id, title);
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure(
                    String.format("未能完成头衔移除操作：(%s, %s, %s)，错误信息请查看日志输出。", player.getName(), id, title));
        }
        return CommandResult.success("已完成头衔移除操作");
    }

    @CommandHandler(value = "title replace {player} {id} {title} {replacement}")
    @NotNull
    public CommandResult replaceTitle(
            @NotNull CommandContext context,
            @NotNull @CommandArgument(converter = "convertToPlayer", completer = "completePlayer") Player player,
            @CommandArgument String id,
            @CommandArgument String title,
            @CommandArgument String replacement) {
        try {
            service.replaceTitle(player, id, title, replacement);
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure(
                    String.format("未能完成头衔替换操作：(%s, %s, %s, %s)，错误信息请查看日志输出。", player.getName(), id, title, replacement));
        }
        return CommandResult.success("已完成头衔替换操作");
    }

    @CommandHandler(value = "title clear {player} {id}")
    @NotNull
    public CommandResult clearTitle(
            @NotNull CommandContext context,
            @NotNull @CommandArgument(converter = "convertToPlayer", completer = "completePlayer") Player player,
            @CommandArgument String id) {
        try {
            service.clearTitle(player, id);
        } catch (Throwable e) {
            Log.error(e);
            return CommandResult.failure(
                    String.format("未能完成头衔清除操作：(%s, %s)，错误信息请查看日志输出。", player.getName(), id));
        }
        return CommandResult.success("已完成头衔清除操作");
    }

    private volatile BetterAdyeshachService service;

    @Autowired
    public void setService(@NotNull BetterAdyeshachService service) {
        this.service = service;
    }

    @NotNull
    public ConverterResult<Player> convertToPlayer(
            @NotNull CommandContext context, @NotNull String argument, boolean onConversion)
            throws CommandArgumentConversionException {
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        if (players.isEmpty()) {
            return CommandUtils.convertToPlayer(context, argument, onConversion);
        }
        return CommandUtils.convertToPlayer(context, argument, onConversion, players.toArray(new Player[0]));
    }

    @NotNull
    public List<String> completePlayer(@NotNull CommandContext context, @NotNull String argument) {
        Collection<? extends Player> players = Bukkit.getOnlinePlayers();
        if (players.isEmpty()) {
            return CommandUtils.completePlayer(context, argument);
        }
        return CommandUtils.completePlayer(context, argument, players.toArray(new Player[0]));
    }

    private volatile Context context;

    @Override
    public void setContext(@NotNull Context context) {
        this.context = context;
    }

    private volatile List<ConfigurationHolder> configurationHolders;

    @Autowired
    public void setConfigurationHolder(@NotNull List<ConfigurationHolder> configurationHolders) {
        this.configurationHolders = configurationHolders;
    }
}
