package com.ldiamond.archunittest.optionalnullable.bad;

import java.util.Optional;

public class JakartaNullableOptional {
    @jakarta.annotation.Nullable
    Optional<String> find() {
        return null;
    }
}
