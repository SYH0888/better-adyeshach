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

package pers.ketikai.minecraft.spigot.betteradyeshach.api.service;

import java.util.List;
import org.bukkit.entity.Player;
import team.idealstate.sugar.validate.annotation.NotNull;

public interface BetterAdyeshachService {

    boolean createNPC(@NotNull Player player, @NotNull String type, @NotNull String id);

    boolean removeNPC(Player player, String id);

    List<String> getTitle(@NotNull Player player, @NotNull String id);

    boolean insertTitle(@NotNull Player player, @NotNull String id, @NotNull String title);

    boolean removeTitle(@NotNull Player player, @NotNull String id, @NotNull String title);

    boolean replaceTitle(
            @NotNull Player player, @NotNull String id, @NotNull String title, @NotNull String replacement);

    boolean clearTitle(@NotNull Player player, @NotNull String id);
}
