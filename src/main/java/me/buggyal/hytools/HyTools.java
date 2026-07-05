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

package me.buggyal.hytools;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import me.buggyal.hytools.commands.CylCommand;
import me.buggyal.hytools.commands.HCylCommand;
import me.buggyal.hytools.commands.HSphereCommand;
import me.buggyal.hytools.commands.SphereCommand;
import me.buggyal.hytools.interactions.SelectorInteraction;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

public class HyTools extends JavaPlugin {

    private static HyTools instance;
    private static HytaleLogger logger;

    public HyTools(@NonNullDecl JavaPluginInit init) {
        super(init);
    }

    // During server initialization
    // Register components, commands, events
    @Override
    protected void setup() {
        instance = this;
        logger = getLogger();

        // setup commands
        this.getCommandRegistry().registerCommand(new CylCommand());
        this.getCommandRegistry().registerCommand(new HCylCommand());
        this.getCommandRegistry().registerCommand(new SphereCommand());
        this.getCommandRegistry().registerCommand(new HSphereCommand());

        // setup codecs
        this.getCodecRegistry(Interaction.CODEC).register("HyTools_Selector_Interaction", SelectorInteraction.class, SelectorInteraction.CODEC);

        logger.atInfo().log("HyTools has completed setup!");
    }

    // After all plugins are set up
    // Start background tasks, initialize state
    @Override
    protected void start() {
        logger.atInfo().log("HyTools has started!");
    }

    // When server is stopping
    // Clean up resources, save data
    @Override
    protected void shutdown() {
        getLogger().atInfo().log("HyTools is shutting down!");
    }

    public static HyTools getInstance() {
        return instance;
    }

}
