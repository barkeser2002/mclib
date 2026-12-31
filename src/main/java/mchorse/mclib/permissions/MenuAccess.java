package mchorse.mclib.permissions;

import mchorse.mclib.McLib;
import mchorse.mclib.utils.OpHelper;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.rcon.RConConsoleSource;
import net.minecraft.server.MinecraftServer;

import java.util.function.Predicate;

/**
 * Who may open McLib's menu and change the mod options of the server.
 *
 * <p>Without a guard everybody opens the menu and operators change the options.
 * Another mod can set a guard: then both are only for the players it lets
 * through, operator or not.</p>
 */
public final class MenuAccess
{
    private static volatile Predicate<EntityPlayerMP> guard;

    private MenuAccess()
    {}

    /** @param guard who gets in, or null for the usual rules */
    public static void setGuard(Predicate<EntityPlayerMP> guard)
    {
        MenuAccess.guard = guard;
    }

    public static boolean isGuarded()
    {
        return guard != null;
    }

    public static boolean canOpen(EntityPlayerMP player)
    {
        return !isGuarded() || passes(player);
    }

    public static boolean canEdit(EntityPlayerMP player)
    {
        return isGuarded() ? passes(player) : OpHelper.isPlayerOp(player);
    }

    /**
     * Who may run /mclib. A guarded one is for the console and the players who
     * get in: a command block, a trigger or "/execute" as somebody else would
     * be a way around the guard.
     */
    public static boolean canCommand(ICommandSender sender)
    {
        if (!isGuarded() || sender instanceof MinecraftServer || sender instanceof RConConsoleSource)
        {
            return true;
        }

        return sender instanceof EntityPlayerMP && passes((EntityPlayerMP) sender);
    }

    private static boolean passes(EntityPlayerMP player)
    {
        Predicate<EntityPlayerMP> current = guard;

        try
        {
            return player != null && (current == null ? OpHelper.isPlayerOp(player) : current.test(player));
        }
        catch (RuntimeException e)
        {
            McLib.LOGGER.error("The menu guard failed, access is denied", e);

            return false;
        }
    }
}
