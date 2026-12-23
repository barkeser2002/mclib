package mchorse.mclib.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectStreamClass;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Object input stream which accepts only the classes that answer packets really
 * carry. The data comes from the network, and deserializing an arbitrary class
 * may execute arbitrary code.
 */
public class SafeObjectInputStream extends ObjectInputStream
{
    private static final Set<String> ALLOWED = new HashSet<String>(Arrays.asList(
        "java.lang.Object", "java.lang.String", "java.lang.Number", "java.lang.Boolean", "java.lang.Character",
        "java.lang.Byte", "java.lang.Short", "java.lang.Integer", "java.lang.Long", "java.lang.Float", "java.lang.Double",
        "java.util.AbstractMap$SimpleEntry", "java.util.ArrayList"
    ));

    private static final String KEYS = "mchorse.mclib.client.gui.utils.keys.";

    /**
     * Allow another class to be sent in {@link mchorse.mclib.network.mclib.common.PacketAnswer}.
     * It has to be called on both sides, before the packet is received.
     */
    public static synchronized void allow(Class<?> clazz)
    {
        ALLOWED.add(clazz.getName());
    }

    private static synchronized boolean isAllowed(String name)
    {
        return ALLOWED.contains(name) || name.startsWith(KEYS);
    }

    public SafeObjectInputStream(InputStream in) throws IOException
    {
        super(in);
    }

    @Override
    protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException
    {
        String name = desc.getName();
        String element = name.startsWith("[L") && name.endsWith(";") ? name.substring(2, name.length() - 1) : name;

        if (!isAllowed(element))
        {
            throw new InvalidClassException(name, "class isn't allowed in packets");
        }

        return super.resolveClass(desc);
    }

    @Override
    protected Class<?> resolveProxyClass(String[] interfaces) throws IOException
    {
        throw new InvalidClassException("proxy", "class isn't allowed in packets");
    }
}
