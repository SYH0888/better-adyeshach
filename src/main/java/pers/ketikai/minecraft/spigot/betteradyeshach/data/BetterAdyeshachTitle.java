package pers.ketikai.minecraft.spigot.betteradyeshach.data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import lombok.Data;

@Data
public class BetterAdyeshachTitle {

    private UUID playerId;

    private UUID entityId;

    private String content;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}