package pers.ketikai.minecraft.spigot.betteradyeshach.mapper;

import org.apache.ibatis.annotations.Mapper;
import pers.ketikai.minecraft.spigot.betteradyeshach.data.BetterAdyeshachTitle;

@Mapper
public interface BetterAdyeshachTitleMapper {

    void createTable();

    int update(BetterAdyeshachTitle record);

    int delete(BetterAdyeshachTitle record);

    BetterAdyeshachTitle select(BetterAdyeshachTitle record);
}
