package com.ldiamond.archunittest.optionalnullable.bad;

import java.util.Optional;
import org.springframework.lang.Nullable;

public class SpringNullableOptional {
    @Nullable
    Optional<String> find() {
        return null;
    }
}
