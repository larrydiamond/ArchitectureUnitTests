package com.ldiamond.archunittest.optionalnullable.good;

import java.util.Optional;

public class GoodOptionalUsage {
    Optional<String> find() {
        return Optional.empty();
    }

    @org.jspecify.annotations.NonNull
    Optional<String> findNonNull() {
        return Optional.empty();
    }

    @jakarta.annotation.Nullable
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
