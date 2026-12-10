/*
 * #%L
 * Image processing operations for SciJava Ops.
 * %%
 * Copyright (C) 2014 - 2025 SciJava developers.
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

package org.scijava.ops.image.threshold.huang2;

import org.scijava.ops.image.threshold.AbstractComputeThresholdHistogram;
import net.imglib2.histogram.Histogram1d;
import net.imglib2.type.numeric.RealType;

/**
 * Implements the fast variant of Huang's threshold method by Huang {@literal &}
 * Wang, rewritten by Johannes Schindelin to handle 16-bit histograms
 * efficiently. It corresponds to the "Huang2" method of ImageJ Auto_Threshold;
 * see {@code threshold.huang} for the original "Huang" method. The two can
 * differ by a few grey levels.
 * <p>
 * Adapted from the Auto_Threshold plugin (version 1.14) by Gabriel Landini, as
 * found in Fiji. This code was previously the {@code threshold.huang} op.
 * </p>
 *
 * @author Curtis Rueden
 * @author Claude Opus 5.5
 * @author Barry DeZonia
 * @author Gabriel Landini
 * @implNote op names='threshold.huang2'
 */
public class ComputeHuang2Threshold<T extends RealType<T>> extends
	AbstractComputeThresholdHistogram<T>
{
	/**
	 * Computes the Huang2 threshold for a histogram.
	 *
	 * @param input the histogram to threshold
	 * @param output the output threshold value
	 */
	@Override
	public void compute(final Histogram1d<T> input, final T output) {
		super.compute(input, output);
	}

	/**
	 * Computes the Huang2 threshold bin of a histogram.
	 *
	 * @param hist the {@link Histogram1d}.
	 * @return the Huang2 threshold value
	 */
	@Override
	public long computeBin(final Histogram1d<T> hist) {
		final var histogram = hist.toLongArray();
		return computeBin(histogram);
	}

	/**
	 * Implements Huang's fuzzy thresholding method<br>
	 * Uses Shannon's entropy function (one can also use Yager's entropy function)
	 * Huang L.-K. and Wang M.-J.J. (1995) "Image Thresholding by Minimizing the
	 * Measures of Fuzziness" Pattern Recognition, 28(1): 41-51<br>
	 * Reimplemented (to handle 16-bit efficiently) by Johannes Schindelin Jan 31,
	 * 2011
	 */
	public static long computeBin(final long[] histogram) {
		// find first and last non-empty bin
		int first, last;
		for (first = 0; first < histogram.length &&
			histogram[first] == 0; first++)
		{
			// do nothing
		}
		for (last = histogram.length - 1; last > first &&
			histogram[last] == 0; last--)
		{
			// do nothing
		}
		if (first == last) return 0;

		// calculate the cumulative density and the weighted cumulative density
		final double[] S = new double[last + 1], W = new double[last + 1];
		S[0] = histogram[0];
		for (var i = Math.max(1, first); i <= last; i++) {
			S[i] = S[i - 1] + histogram[i];
			W[i] = W[i - 1] + i * histogram[i];
		}

		// precalculate the summands of the entropy given the absolute difference
		// x - mu (integral)
		final double C = last - first;
		final var Smu = new double[last + 1 - first];
		for (var i = 1; i < Smu.length; i++) {
			final var mu = 1 / (1 + Math.abs(i) / C);
			Smu[i] = -mu * Math.log(mu) - (1 - mu) * Math.log(1 - mu);
		}

		// calculate the threshold
        var bestThreshold = 0;
        var bestEntropy = Double.POSITIVE_INFINITY;
		for (var threshold = first; threshold <= last; threshold++) {
			double entropy = 0;
            var mu = (int) Math.round(W[threshold] / S[threshold]);
			for (var i = first; i <= threshold; i++)
				entropy += Smu[Math.abs(i - mu)] * histogram[i];
			mu = (int) Math.round((W[last] - W[threshold]) / (S[last] -
				S[threshold]));
			for (var i = threshold + 1; i <= last; i++)
				entropy += Smu[Math.abs(i - mu)] * histogram[i];

			if (bestEntropy > entropy) {
				bestEntropy = entropy;
				bestThreshold = threshold;
			}
		}

		return bestThreshold;
	}

}
