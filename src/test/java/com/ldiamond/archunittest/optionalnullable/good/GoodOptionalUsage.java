package com.ldiamond.archunittest.optionalnullable.good;

import jakarta.annotation.Nullable;
import java.util.Optional;
import org.jspecify.annotations.NonNull;

public class GoodOptionalUsage {
    Optional<String> find() {
        return Optional.empty();
    }

    @NonNull
    Optional<String> findNonNull() {
        return Optional.empty();
    }

    @Nullable
    String jakartaNullableString() {
        return null;
    }

    @javax.annotation.Nullable
    String javaxNullableString() {
        return null;
    }

    @org.jspecify.annotations.Nullable
    String jspecifyNullableString() {
        return null;
    }

    @org.springframework.lang.Nullable
    String springNullableString() {
        return null;
    }
}
