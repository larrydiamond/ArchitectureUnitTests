package com.ldiamond.archunittest.optionalnullable.bad;

import java.util.Optional;
import javax.annotation.Nullable;

public class JavaxNullableOptional {
    @Nullable
    Optional<String> find() {
        return null;
    }
}
