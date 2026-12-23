package mchorse.mclib.config.values;

import mchorse.mclib.McLib;
import mchorse.mclib.utils.LauncherTheme;

/**
 * Accent color of the interface
 *
 * While it isn't changed by the player, it follows the theme picked in the launcher
 */
public class ValueAccentColor extends ValueInt
{
    /** Default color of the versions before 2.4.4, it's what old config files contain */
    private static final int OLD_DEFAULT = 0x0088ff;

    public ValueAccentColor(String id, int defaultValue)
    {
        super(id, defaultValue);

        this.color();
    }

    @Override
    public Integer get()
    {
        int color = super.get();

        if (color != this.defaultValue && color != OLD_DEFAULT)
        {
            return color;
        }

        return McLib.followLauncher == null || !McLib.followLauncher.get() ? this.defaultValue : LauncherTheme.getAccent(this.defaultValue);
    }
}
