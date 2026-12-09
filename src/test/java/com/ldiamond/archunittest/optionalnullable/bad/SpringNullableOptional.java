package com.ldiamond.archunittest.optionalnullable.bad;

import java.util.Optional;

public class SpringNullableOptional {
    @org.springframework.lang.Nullable
    Optional<String> find() {
        return null;
    }
}
