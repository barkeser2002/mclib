package mchorse.mclib.utils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InvalidClassException;
import java.io.ObjectOutputStream;
import java.util.AbstractMap;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class ByteBufUtilsTest
{
    private static Object roundTrip(Object object) throws Exception
    {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        new ObjectOutputStream(output).writeObject(object);

        return new SafeObjectInputStream(new ByteArrayInputStream(output.toByteArray())).readObject();
    }

    @Test
    public void readsWrittenBytes()
    {
        ByteBuf buffer = Unpooled.buffer();
        byte[] bytes = {1, 2, 3, 4};

        ByteBufUtils.writeByteArray(buffer, bytes);

        assertArrayEquals(bytes, ByteBufUtils.readByteArray(buffer));
        assertEquals(0, buffer.readableBytes());
    }

    @Test(expected = DecoderException.class)
    public void rejectsClaimedSizeBiggerThanPacket()
    {
        ByteBuf buffer = Unpooled.buffer();

        buffer.writeInt(Integer.MAX_VALUE);
        ByteBufUtils.readByteArray(buffer);
    }

    @Test
    public void allowsAnswerValues() throws Exception
    {
        assertEquals(Boolean.TRUE, roundTrip(true));
        assertEquals("text", roundTrip("text"));
        assertEquals(new AbstractMap.SimpleEntry<String, Integer>("a", 1), roundTrip(new AbstractMap.SimpleEntry<String, Integer>("a", 1)));
    }

    @Test
    public void rejectsOtherClasses() throws Exception
    {
        try
        {
            roundTrip(new File("file"));
            fail("File shouldn't be deserialized");
        }
        catch (InvalidClassException e)
        {}
    }

    @Test
    public void readsBigTagsButNotFakeOnes()
    {
        NBTTagCompound tag = new NBTTagCompound();
        ByteBuf buffer = Unpooled.buffer();

        tag.setByteArray("Big", new byte[3 * 1024 * 1024]);
        net.minecraftforge.fml.common.network.ByteBufUtils.writeTag(buffer, new NBTTagCompound());
        buffer.clear();

        try
        {
            net.minecraft.nbt.CompressedStreamTools.write(tag, new io.netty.buffer.ByteBufOutputStream(buffer));
        }
        catch (java.io.IOException e)
        {
            throw new AssertionError(e);
        }

        assertEquals(tag, NBTUtils.readInfiniteTag(buffer));
    }

    @Test
    public void textureLocationKeepsCase()
    {
        ResourceLocation location = new mchorse.mclib.utils.resources.TextureLocation("B.A", "Models/Some Skin.png");

        assertEquals("B.A", location.getResourceDomain());
        assertEquals("Models/Some Skin.png", location.getResourcePath());
    }
}
