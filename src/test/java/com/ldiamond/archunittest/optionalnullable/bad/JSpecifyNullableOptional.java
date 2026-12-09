package com.ldiamond.archunittest.optionalnullable.bad;

import java.util.Optional;

public class JSpecifyNullableOptional {
    @org.jspecify.annotations.Nullable
    Optional<String> find() {
        return null;
    }
}
