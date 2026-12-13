package com.ldiamond.archunittest.optionalnullable.bad;

import java.util.Optional;
import org.jspecify.annotations.Nullable;

public class JSpecifyNullableOptional {
    @Nullable
    Optional<String> find() {
        return null;
    }
}
