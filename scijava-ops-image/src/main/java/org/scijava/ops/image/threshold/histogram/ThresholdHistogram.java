/*
 * #%L
 * Image processing operations for SciJava Ops.
 * %%
 * Copyright (C) 2014 - 2026 SciJava developers.
 * %%
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 * 
 * 1. Redistributions of source code must retain the above copyright notice,
 *    this list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 * 
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 * #L%
 */


package org.scijava.ops.image.threshold.histogram;

import java.util.function.BiFunction;

import net.imglib2.histogram.Histogram1d;
import net.imglib2.type.numeric.RealType;

import org.scijava.ops.image.threshold.Thresholds;
import org.scijava.ops.spi.Nullable;

/**
 * Creates the histogram used by the histogram-based threshold methods.
 * <p>
 * The histogram spans the range {@code [min, max]} of the values. For integer
 * data with at most {@code maxLevelBins} grey levels in that range, it has
 * exactly one bin per grey level, centered on that grey level, as in ImageJ's
 * Auto_Threshold plugin. Otherwise, it has {@link Thresholds#DEFAULT_NUM_BINS}
 * equally sized bins. Unlike {@code image.histogram}, whose bins span the range
 * evenly, this keeps each grey level in a bin of its own, which the threshold
 * methods need to find the same threshold as Auto_Threshold.
 * </p>
 *
 * @author Curtis Rueden
 * @param <T> the type of the values
 * @implNote op names='threshold.histogram'
 */
public class ThresholdHistogram<T extends RealType<T>> implements
	BiFunction<Iterable<T>, Long, Histogram1d<T>>
{

	/**
	 * Creates the threshold histogram of some values.
	 *
	 * @param values the values to count
	 * @param maxLevelBins the maximum number of grey levels with one bin each
	 *          (default {@link Thresholds#MAX_LEVEL_BINS})
	 * @return the histogram, or {@code null} if there are no values
	 */
	@Override
	public Histogram1d<T> apply(final Iterable<T> values,
		@Nullable Long maxLevelBins)
	{
		if (maxLevelBins == null) maxLevelBins = Thresholds.MAX_LEVEL_BINS;
		return Thresholds.histogram(values, null, maxLevelBins);
	}
}
