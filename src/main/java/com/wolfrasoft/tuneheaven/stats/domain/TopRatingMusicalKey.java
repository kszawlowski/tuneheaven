package com.wolfrasoft.tuneheaven.stats.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.wolfrasoft.tuneheaven.common.util.TwoDecimalSerializer;

import com.wolfrasoft.tuneheaven.song.domain.MusicalKey;

public record TopRatingMusicalKey(
    MusicalKey musicalKey,
    @JsonSerialize(using = TwoDecimalSerializer.class)
    Double averageRating
) {};
