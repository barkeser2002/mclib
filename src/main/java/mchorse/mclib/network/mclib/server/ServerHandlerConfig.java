package mchorse.mclib.network.mclib.server;

import mchorse.mclib.McLib;
import mchorse.mclib.config.Config;
import mchorse.mclib.config.ConfigChanges;
import mchorse.mclib.config.ConfigManager;
import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.network.mclib.common.PacketConfig;
import mchorse.mclib.permissions.MenuAccess;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentTranslation;

public class ServerHandlerConfig extends ServerMessageHandler<PacketConfig>
{
    @Override
    public void run(EntityPlayerMP player, PacketConfig message)
    {
        if (!MenuAccess.canEdit(player))
        {
            if (MenuAccess.isGuarded())
            {
                McLib.LOGGER.warn(player.getName() + " tried to change the options of " + message.config.id + ", refused");
                player.sendMessage(new TextComponentTranslation("mclib.gui.config.restricted"));
            }

            return;
        }

        Config present = McLib.proxy.configs.modules.get(message.config.id);

        if (present != null)
        {
            for (String change : ConfigChanges.describe(present, message.config))
            {
                McLib.LOGGER.info(player.getName() + " changed " + change);
            }

            present.copy(message.config);
            present.save();

            if (present.hasSyncable())
            {
                ConfigManager.synchronizeConfig(present.filterSyncable(), player.getServerWorld().getMinecraftServer(), null);
            }
        }
    }
}