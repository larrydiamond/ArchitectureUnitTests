package com.ldiamond.archunittest.optionalnullable.bad;

import jakarta.annotation.Nullable;
import java.util.Optional;

public class JakartaNullableOptional {
    @Nullable
    Optional<String> find() {
        return null;
    }
}
