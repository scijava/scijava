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

package org.scijava.ops.image.threshold;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;
import java.util.function.Predicate;

import net.imglib2.RandomAccessibleInterval;
import net.imglib2.histogram.Histogram1d;
import net.imglib2.type.logic.BitType;
import net.imglib2.type.numeric.RealType;

import net.imglib2.util.Util;
import org.scijava.function.Computers;
import org.scijava.ops.spi.Nullable;
import org.scijava.ops.spi.OpDependency;

/**
 * An abstract base class for Ops using a {@link Histogram1d} to compute a
 * threshold across an {@link Iterable}.
 * <p>
 * The histogram is created by {@code threshold.histogram}: integer images get
 * one bin per grey level between their minimum and maximum, as in ImageJ's
 * Auto_Threshold plugin. A histogram with a single grey level yields that
 * level (no foreground). Images with exactly two grey levels are split between
 * them (threshold = upper level - 1), whatever the method, as in
 * Auto_Threshold.
 * </p>
 * <p>
 * Note the use of type parameters {@code I} and {@code J}, allowing
 * dependencies to be matched on the concrete input types instead of just on
 * {@link Iterable}
 * </p>
 *
 * @author Curtis Rueden
 * @author Christian Dietz (University of Konstanz)
 * @author Gabriel Selzer
 * @param <T> the {@link RealType} implementation of input elements
 * @param <I> the {@link Iterable} subclass of the input
 * @param <J> the {@link Iterable} subclass of the output
 */
public abstract class AbstractApplyThresholdImg< //
		T extends RealType<T>, //
		I extends Iterable<T>, //
		J extends Iterable<BitType> //
	> implements Computers.Arity3<I, Boolean, Boolean, J> {

	@OpDependency(name = "threshold.apply")
	private Computers.Arity2<I, T, J> applyThresholdOp;

	@OpDependency(name = "threshold.histogram")
	private BiFunction<Iterable<T>, Long, Histogram1d<T>> histogramOp;

	/**
	 * Thresholds {@code input}, storing the result in {@code output}. Pixels
	 * strictly above the computed threshold are foreground.
	 *
	 * @param input the input dataset
	 * @param ignoreBlack whether to exclude pixels with the minimum value of the
	 *          type (e.g. 0 for unsigned types) from the histogram, like the
	 *          "Ignore black" option of ImageJ Auto_Threshold (default false)
	 * @param ignoreWhite whether to exclude pixels with the maximum value of the
	 *          type (e.g. 255 for 8-bit) from the histogram, like the "Ignore
	 *          white" option of ImageJ Auto_Threshold (default false)
	 * @param output the output dataset
	 */
	@Override
	public void compute(final I input, @Nullable Boolean ignoreBlack,
		@Nullable Boolean ignoreWhite, final J output)
	{
		if (ignoreBlack == null) ignoreBlack = false;
		if (ignoreWhite == null) ignoreWhite = false;
		final var threshold = input.iterator().next().createVariable();
		var histogram = histogramOp.apply(input, Thresholds.MAX_LEVEL_BINS);
		// Note: Like Auto_Threshold, detect bilevel images before ignoring.
		final var bilevel = Thresholds.bilevelBin(histogram);
		if (bilevel >= 0) histogram.getCenterValue(bilevel, threshold);
		else {
			if (ignoreBlack || ignoreWhite) {
				final var black = threshold.getMinValue();
				final var white = threshold.getMaxValue();
				final boolean noBlack = ignoreBlack, noWhite = ignoreWhite;
				histogram = histogramOp.apply(filter(input, v -> {
					final var d = v.getRealDouble();
					return !(noBlack && d == black || noWhite && d == white);
				}), Thresholds.MAX_LEVEL_BINS);
			}
			if (histogram == null) threshold.setReal(threshold.getMaxValue());
			else if (histogram.getBinCount() < 2) histogram.getCenterValue(0,
				threshold);
			else getComputeThresholdOp().compute(histogram, threshold);
		}
		applyThresholdOp.compute(input, threshold, output);
	}

	protected abstract Computers.Arity1<Histogram1d<T>, T>
		getComputeThresholdOp();

	/**
	 * Views the values that pass a test.
	 * <p>
	 * Note: The iterator finds each next value in {@code hasNext()}, so the
	 * value returned by {@code next()} is valid only until the following call
	 * to {@code hasNext()}, as with the reused instances of an ImgLib2 cursor.
	 * </p>
	 */
	private static <T> Iterable<T> filter(final Iterable<T> values,
		final Predicate<T> include)
	{
		return () -> new Iterator<>() {

			private final Iterator<T> it = values.iterator();
			private T next;

			@Override
			public boolean hasNext() {
				while (next == null && it.hasNext()) {
					final var v = it.next();
					if (include.test(v)) next = v;
				}
				return next != null;
			}

			@Override
			public T next() {
				if (!hasNext()) throw new NoSuchElementException();
				final var v = next;
				next = null;
				return v;
			}
		};
	}

}
