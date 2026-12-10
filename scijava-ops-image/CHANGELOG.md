# Changelog

All notable changes to SciJava Ops Image. Details of each op (origin,
licensing, differences from other implementations) are in its javadoc.

## [Unreleased]

### Changed

These change the results of existing ops.

- Global thresholds (`threshold.*`) now match Fiji's Auto Threshold:
  - integer images get one histogram bin per grey level, instead of 256
    bins over the data range;
  - an image with only two grey levels is thresholded at the lower one;
  - `threshold.otsu` resolves ties toward the lowest bin (this also changes
    `coloc.maxTKendallTau` results);
  - `threshold.minError` no longer fails when its iteration does not
    converge;
  - `threshold.huang` is now Fiji's "Huang" method; the previous algorithm
    is available as `threshold.huangFast` (Fiji's "Huang2").
- Local thresholds (`threshold.local*`) now match Fiji's Auto Local
  Threshold:
  - `localContrast` was inverted, and now treats zero pixels as background;
  - `localSauvola` used a wrong formula; its default `r` is now half the
    type's range (128 for 8-bit);
  - `localPhansalkar` stretches its input to [0, 1], unless the new
    `normalize` parameter is false;
  - `localNiblack`, `localSauvola` and `localPhansalkar` use the population
    standard deviation;
  - `localBernsen` rounds the mid grey down on integer images;
  - histogram-based local methods use one bin per grey level, at most 256.
- `filter.tubeness` now honors its calibration, and rejects images that are
  not 2D or 3D. Its calibration is optional, instead of being provided by a
  separate op.
- `image.integral`, called as a function, returns an image with the interval
  of its input, as when called as a computer, instead of one with a leading
  row of zeros in each dimension.

### Added

- Optional `ignoreBlack` and `ignoreWhite` parameters for global thresholds.
- `threshold.huangFast`.
- `threshold.histogram`, the histogram used by the histogram-based threshold
  methods.

### Fixed

- `threshold.localMean`, `localNiblack`, `localSauvola` and
  `localPhansalkar` failed on rectangular neighborhoods larger than 3x3.
- `image.integral` and `image.squareIntegral` were wrong for images with
  three or more dimensions.
- `image.distanceTransform` and `filter.tubeness` misread inputs whose
  minimum is not zero.
- `geom.majorAxis` and `geom.minorAxis` (and the ops built on them, such as
  `geom.eccentricity` and `geom.roundness`) were inaccurate for axis-aligned
  shapes and returned NaN for clockwise polygons.
- `coloc.pValue` misaligned or failed on images that are not a multiple of
  the block size.
