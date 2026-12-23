package mchorse.mclib.utils.resources;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import net.minecraft.util.ResourceLocation;

/**
 * Texture location
 *
 * A hack class that allows to use uppercase characters in the path 1.11.2 and
 * up.
 */
public class TextureLocation extends ResourceLocation
{
    private static final Field DOMAIN = findField(0);
    private static final Field PATH = findField(1);

    public TextureLocation(String domain, String path)
    {
        super(domain, path);

        this.set(domain, path);
    }

    public TextureLocation(String string)
    {
        super(string);

        this.set(string);
    }

    public void set(String location)
    {
        String[] split = location.split(":");
        String domain = split.length > 0 ? split[0] : "minecraft";
        String path = split.length > 1 ? split[1] : "";

        this.set(domain, path);
    }

    public void set(String domain, String path)
    {
        if (DOMAIN == null || PATH == null)
        {
            return;
        }

        try
        {
            DOMAIN.set(this, domain);
            PATH.set(this, path);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    /**
     * These locations are created every time a morph or an item is read from NBT,
     * so the fields are looked up only once. A final instance field can be
     * written after setAccessible, there is no need to touch its modifiers.
     *
     * @param index index of the instance string field (0 is domain, 1 is path)
     */
    private static Field findField(int index)
    {
        for (Field field : ResourceLocation.class.getDeclaredFields())
        {
            if (field.getType() != String.class || Modifier.isStatic(field.getModifiers()))
            {
                continue;
            }

            if (index == 0)
            {
                field.setAccessible(true);

                return field;
            }

            index -= 1;
        }

        return null;
    }
}
