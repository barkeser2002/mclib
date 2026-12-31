package mchorse.mclib.commands;

import mchorse.mclib.McLib;
import mchorse.mclib.commands.config.SubCommandConfig;
import mchorse.mclib.commands.utils.L10n;
import mchorse.mclib.permissions.MenuAccess;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;

public class CommandMcLib extends SubCommandBase
{
    public CommandMcLib()
    {
        this.add(new SubCommandConfig());
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender)
    {
        return MenuAccess.canCommand(sender) && super.checkPermission(server, sender);
    }

    /** Checked here too: a Bukkit server asks its own permissions instead of checkPermission() */
    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException
    {
        if (!MenuAccess.canCommand(sender))
        {
            throw new CommandException("commands.generic.permission");
        }

        super.execute(server, sender, args);
    }

    @Override
    public String getName()
    {
        return "mclib";
    }

    @Override
    public String getUsage(ICommandSender sender)
    {
        return "mclib.commands.mclib.help";
    }

    @Override
    public String getSyntax()
    {
        return "";
    }

    @Override
    public L10n getL10n()
    {
        return McLib.l10n;
    }
}
