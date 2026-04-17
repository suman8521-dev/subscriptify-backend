package com.suman.backend.utills.profileimageprocess;

import lombok.Getter;

public enum PhotoDimension {
    ICON(100, 100),
    SMALL(200, 200),
    MEDIUM(400, 400),
    LARGE(800, 800);

    @Getter private final int length;
    @Getter private final int width;

    PhotoDimension(int length, int width) {
        this.length = length;
        this.width = width;
    }
}