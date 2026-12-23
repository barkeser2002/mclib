package mchorse.mclib.network.mclib.server;

import mchorse.mclib.network.ServerMessageHandler;
import mchorse.mclib.network.mclib.common.PacketConfirm;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Consumer;

public class ServerHandlerConfirm extends ServerMessageHandler<PacketConfirm>
{
    /**
     * Unanswered confirmations are forgotten after this time
     */
    private static final long TIMEOUT = 10 * 60000L;

    private static final TreeMap<Integer, Consumer<Boolean>> consumers = new TreeMap<Integer, Consumer<Boolean>>();
    private static final Map<Integer, Receiver> receivers = new TreeMap<Integer, Receiver>();

    @Override
    public void run(EntityPlayerMP player, PacketConfirm packet)
    {
        Consumer<Boolean> consumer;

        synchronized (consumers)
        {
            Receiver receiver = receivers.get(packet.consumerID);

            /* Only the player who was asked may answer */
            if (receiver == null || !receiver.player.equals(player.getUniqueID()))
            {
                return;
            }

            receivers.remove(packet.consumerID);
            consumer = consumers.remove(packet.consumerID);
        }

        if (consumer != null)
        {
            consumer.accept(packet.confirm);
        }
    }

    public static void addConsumer(int id, Consumer<Boolean> item)
    {
        synchronized (consumers)
        {
            consumers.put(id, item);
        }
    }

    /**
     * Remember who the confirmation was sent to. The dispatcher calls it.
     */
    public static void setReceiver(int id, EntityPlayerMP player)
    {
        long now = System.currentTimeMillis();

        synchronized (consumers)
        {
            receivers.entrySet().removeIf((entry) ->
            {
                boolean expired = entry.getValue().time + TIMEOUT < now;

                if (expired)
                {
                    consumers.remove(entry.getKey());
                }

                return expired;
            });
            receivers.put(id, new Receiver(player.getUniqueID(), now));
        }
    }

    public static Entry<Integer, Consumer<Boolean>> getLastConsumerEntry()
    {
        synchronized (consumers)
        {
            return consumers.lastEntry();
        }
    }

    private static class Receiver
    {
        public final UUID player;
        public final long time;

        public Receiver(UUID player, long time)
        {
            this.player = player;
            this.time = time;
        }
    }
}
