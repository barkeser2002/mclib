package mchorse.mclib;

import mchorse.mclib.config.Config;
import mchorse.mclib.config.ConfigChanges;
import mchorse.mclib.config.values.Value;
import mchorse.mclib.config.values.ValueBoolean;
import mchorse.mclib.config.values.ValueInt;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;

public class ConfigChangesTest
{
    private static Config config(boolean server, int nesting)
    {
        Config config = new Config("mappet");
        Value events = new Value("events");

        events.addSubValue(new ValueBoolean("use_server_for_commands", server));
        events.addSubValue(new ValueInt("max_nesting", nesting));
        config.values.put(events.id, events);

        return config;
    }

    @Test
    public void onlyChangedOptionsAreListed()
    {
        assertEquals(Collections.singletonList("mappet.events.use_server_for_commands: false -> true"),
            ConfigChanges.describe(config(false, 256), config(true, 256)));
        assertEquals(Collections.emptyList(), ConfigChanges.describe(config(true, 256), config(true, 256)));
    }
}
