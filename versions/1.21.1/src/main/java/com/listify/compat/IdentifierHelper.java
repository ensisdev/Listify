package com.listify.compat;

import net.minecraft.util.Identifier;

public final class IdentifierHelper {
    public static Identifier of(String id) {
        return Identifier.of(id);
    }
    private IdentifierHelper() {}
}
