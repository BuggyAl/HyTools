/*
 *     HyTools, a collection of tools for Hytale
 *     Copyright (C) BuggyAl
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.buggyal.hytools.interactions;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.BlockPosition;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class SelectorInteraction extends SimpleInstantInteraction {

    public static final BuilderCodec<SelectorInteraction> CODEC = BuilderCodec.builder(
            SelectorInteraction.class, SelectorInteraction::new, SimpleInstantInteraction.CODEC
    ).build();

    public static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    @Override
    protected void firstRun(@NonNullDecl InteractionType interactionType, @NonNullDecl InteractionContext interactionContext, @NonNullDecl CooldownHandler cooldownHandler) {

        BlockPosition target = interactionContext.getTargetBlock();
        if (target == null) return;

        CommandBuffer<EntityStore> commandBuffer = interactionContext.getCommandBuffer();
        if (commandBuffer == null) {
            fail(interactionContext, "CommandBuffer is null");
            return;
        }

        PlayerRef playerRef = commandBuffer.getComponent(interactionContext.getEntity(), PlayerRef.getComponentType());

        if (playerRef == null) {
            fail(interactionContext, "PlayerRef is null");
            return;
        }

        String command = switch (interactionType) {
            case Primary -> "pos1 --x=%d --y=%d --z=%d".formatted(target.x, target.y, target.z);
            case Secondary -> "pos2 --x=%d --y=%d --z=%d".formatted(target.x, target.y, target.z);
            default -> null;
        };

        if (command != null) CommandManager.get().handleCommand(playerRef, command);
    }

    private void fail(InteractionContext context, String message) {
        context.getState().state = InteractionState.Failed;
        LOGGER.atInfo().log(message);
    }

}
