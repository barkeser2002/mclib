package mchorse.mclib.utils;

import java.lang.reflect.Field;

/**
 * Bridge to the Athena UI mod, which knows what theme is picked in the launcher
 *
 * It's looked up by name because Athena UI is optional and it can't be a dependency
 */
public class LauncherTheme
{
    private static final String CLASS = "com.athenastudios.ui.AthenaDraw";

    private static Field accent;
    private static boolean searched;

    /**
     * Get launcher theme's accent color (without alpha), or fallback if there is no Athena UI
     */
    public static int getAccent(int fallback)
    {
        if (!searched)
        {
            searched = true;
            accent = find();
        }

        if (accent == null)
        {
            return fallback;
        }

        try
        {
            return accent.getInt(null) & 0xffffff;
        }
        catch (IllegalAccessException | LinkageError e)
        {
            accent = null;

            return fallback;
        }
    }

    private static Field find()
    {
        try
        {
            Field field = Class.forName(CLASS, false, LauncherTheme.class.getClassLoader()).getField("ELECTRIC");

            return field.getType() == int.class ? field : null;
        }
        catch (ReflectiveOperationException | LinkageError e)
        {
            return null;
        }
    }
}
