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

package me.buggyal.hytools.commands;

import com.hypixel.hytale.builtin.buildertools.BuilderToolsPlugin;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.DefaultArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.prefab.selection.mask.BlockPattern;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.buggyal.hytools.utils.MessageUtil;
import me.buggyal.hytools.utils.ShapeGenerator;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.joml.Vector3d;
import org.joml.Vector3i;

import javax.annotation.Nonnull;

public class HCylCommand extends AbstractPlayerCommand {

    @Nonnull
    private final RequiredArg<BlockPattern> patternArg;
    @Nonnull
    private final OptionalArg<Integer> radius;
    @Nonnull
    private final OptionalArg<Integer> radiusX;
    @Nonnull
    private final OptionalArg<Integer> radiusZ;
    @Nonnull
    private final DefaultArg<Integer> height;
    @Nonnull
    private final FlagArg clear;

    public HCylCommand() {
        super("hcyl", "Set the material of a cylinder in the world with specified radius and height");
        this.patternArg = this.withRequiredArg("pattern", "The type of block to set the cylinder to", ArgTypes.BLOCK_PATTERN);

        this.radius = this.withOptionalArg("r", "Radius of the cylinder", ArgTypes.INTEGER).addAliases("radius");
        this.radiusX = this.withOptionalArg("rx", "Radius of the cylinder in the X direction", ArgTypes.INTEGER).addAliases("radiusX");
        this.radiusZ = this.withOptionalArg("rz", "Radius of the cylinder in the Z direction", ArgTypes.INTEGER).addAliases("radiusZ");
        this.height = this.withDefaultArg("height", "Height of the cylinder", ArgTypes.INTEGER, 1, "Height of one").addAliases("h");
        this.clear = this.withFlagArg("clear", "Overrides the command and clears the specified cylinder").addAliases("c", "del", "delete", "remove");

        this.setPermissionGroups("hytale:WorldEditor");
        this.addAliases("hcylinder");
    }

    @Override
    protected void execute(@NonNullDecl CommandContext commandContext, @NonNullDecl Store<EntityStore> store, @NonNullDecl Ref<EntityStore> ref, @NonNullDecl PlayerRef playerRef, @NonNullDecl World world) {
        final Player playerComponent = store.getComponent(ref, Player.getComponentType());
        assert playerComponent != null;

        final BlockPattern pattern = this.patternArg.get(commandContext);
        if (pattern == null || pattern.isEmpty()) {
            commandContext.sendMessage(Message.translation("server.builderTools.invalidBlockType").param("name", "").param("key", ""));
            return;
        }

        final TransformComponent transformComponent = store.getComponent(ref, TransformComponent.getComponentType());
        Vector3d playerLoc = transformComponent.getPosition();
        Vector3i pos = new Vector3i((int) Math.floor(playerLoc.x()), (int) Math.floor(playerLoc.y()), (int) Math.floor(playerLoc.z()));

        boolean radProvided = radius.provided(commandContext);
        boolean radXProvided = radiusX.provided(commandContext);
        boolean radZProvided = radiusZ.provided(commandContext);

        if (radProvided && (radXProvided || radZProvided)) {
            commandContext.sendMessage(MessageUtil.parse("<red>You cannot provide both r and rx/rz. Please provide either r or rx and rz!"));
            return;
        }

        if (radProvided) {
            BuilderToolsPlugin.addToQueue(
                    playerComponent,
                    playerRef,
                    (_, _, _) -> ShapeGenerator.makeCylinder(pos, pattern, world, radius.get(commandContext), height.get(commandContext), false, clear.get(commandContext))
            );
            return;
        }

        if (!radXProvided || !radZProvided) {
            commandContext.sendMessage(MessageUtil.parse("<red>You must provide rx and rz if you are not providing r!"));
            return;
        }

        BuilderToolsPlugin.addToQueue(
                playerComponent,
                playerRef,
                (_, _, _) -> ShapeGenerator.makeCylinder(pos, pattern, world, radiusX.get(commandContext), radiusZ.get(commandContext), height.get(commandContext), false, clear.get(commandContext))
        );
    }

}
