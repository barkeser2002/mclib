package mchorse.mclib.config;

import mchorse.mclib.config.values.Value;

import java.util.ArrayList;
import java.util.List;

/** What a config sent by a player changes, for the server's log */
public class ConfigChanges
{
    /** @return lines like "mappet.events.max_nesting: 256 -> 128" */
    public static List<String> describe(Config present, Config sent)
    {
        List<String> changes = new ArrayList<String>();

        for (Value category : sent.values.values())
        {
            for (Value value : category.getSubValues())
            {
                Value old = present.get(category.id, value.id);

                if (old == null)
                {
                    continue;
                }

                String before = String.valueOf(old);
                String after = String.valueOf(value);

                if (!before.equals(after))
                {
                    changes.add(present.id + "." + category.id + "." + value.id + ": " + before + " -> " + after);
                }
            }
        }

        return changes;
    }
}
