/*
 *    rank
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

package pers.ketikai.minecraft.spigot.betteradyeshach.mybatis;

import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.type.TypeHandlerRegistry;
import pers.ketikai.minecraft.spigot.betteradyeshach.mybatis.type.UUIDTypeHandler;
import team.idealstate.sugar.next.boot.mybatis.spi.MyBatisConfigurationBuilder;
import team.idealstate.sugar.next.context.annotation.component.Component;
import team.idealstate.sugar.validate.annotation.NotNull;

@Component
public class TypeHandlerRegister implements MyBatisConfigurationBuilder {
    @Override
    public void build(@NotNull Configuration configuration) {
        TypeHandlerRegistry registry = configuration.getTypeHandlerRegistry();
        registry.register(UUIDTypeHandler.class);
    }
}
