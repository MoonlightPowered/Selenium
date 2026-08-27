package me.biquaternions.nitrogen.key;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.key.KeyPattern;

public class NitrogenKey {

    private static final String NITROGEN_NAMESPACE = "nitrogen";

    public static Key key(@KeyPattern.Value final String string) {
        return Key.key(NITROGEN_NAMESPACE, string);
    }

}
