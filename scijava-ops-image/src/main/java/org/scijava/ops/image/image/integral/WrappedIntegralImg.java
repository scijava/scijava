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

package org.scijava.ops.image.image.integral;

import java.util.Arrays;
import java.util.function.Function;

import net.imglib2.RandomAccessibleInterval;
import net.imglib2.algorithm.integral.IntegralImg;
import net.imglib2.converter.RealDoubleConverter;
import net.imglib2.type.numeric.RealType;
import net.imglib2.type.numeric.real.DoubleType;
import net.imglib2.util.Intervals;
import net.imglib2.view.Views;

/**
 * Wrapper op for the creation of integral images with
 * {@code net.imglib2.algorithm.integral.IntegralImg}.
 * <p>
 * Like {@link DefaultIntegralImg}, the integral image has the interval of its
 * input: each pixel holds the sum of the input pixels up to and including its
 * position.
 * </p>
 *
 * @see IntegralImg
 * @author Stefan Helfrich (University of Konstanz)
 * @implNote op names='image.integral', priority='-100.'
 */
public class WrappedIntegralImg<I extends RealType<I>> implements
	Function<RandomAccessibleInterval<I>, RandomAccessibleInterval<DoubleType>>
{

	/**
	 * Computes the integral image of an input image.
	 *
	 * @param input the input image
	 * @return the integral image, with the interval of {@code input}
	 */
	@Override
	public RandomAccessibleInterval<DoubleType> apply(
		final RandomAccessibleInterval<I> input)
	{
		final var integralImg = new IntegralImg<>(input, new DoubleType(),
			new RealDoubleConverter<I>());
		if (!integralImg.process()) return null;

		// Note: IntegralImg prepends a row of zeros in each dimension. Drop it,
		// so that the result matches the input, as DefaultIntegralImg's does.
		final var ones = new long[input.numDimensions()];
		Arrays.fill(ones, 1);
		final var img = Views.offsetInterval(integralImg.getResult(), ones, input
			.dimensionsAsLongArray());
		return Views.translate(img, Intervals.minAsLongArray(input));
	}

}
