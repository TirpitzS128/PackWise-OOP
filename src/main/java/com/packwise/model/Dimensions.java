package com.packwise.model;

/**
 * Immutable value object representing external luggage dimensions in centimeters.
 */
public class Dimensions {
    private final double heightCm;
    private final double widthCm;
    private final double depthCm;

    public Dimensions(double heightCm, double widthCm, double depthCm) {
        // TODO: reject non-positive sizes
        this.heightCm = heightCm;
        this.widthCm = widthCm;
        this.depthCm = depthCm;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public double getWidthCm() {
        return widthCm;
    }

    public double getDepthCm() {
        return depthCm;
    }

    /** True when these dimensions fit inside the given maximum on every side. */
    public boolean fitsWithin(Dimensions maxAllowed) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /** e.g. "55 x 38 x 23 cm". */
    public String formatted() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
