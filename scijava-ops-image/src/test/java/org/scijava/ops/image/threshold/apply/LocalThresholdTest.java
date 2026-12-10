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

package org.scijava.ops.image.threshold.apply;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.scijava.ops.image.AbstractOpTest;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalHuang;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalIJ1;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalIntermodes;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalIsoData;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalLi;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalMaxEntropy;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalMaxLikelihood;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalMinError;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalMinimum;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalMoments;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalOtsu;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalPercentile;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalRenyiEntropy;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalRosin;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalShanbhag;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalTriangle;
import org.scijava.ops.image.threshold.ApplyThresholdMethodLocal.LocalYen;
import org.scijava.ops.image.threshold.localBernsen.LocalBernsenThreshold;
import org.scijava.ops.image.threshold.localContrast.LocalContrastThreshold;
import org.scijava.ops.image.threshold.localMean.LocalMeanThreshold;
import org.scijava.ops.image.threshold.localMedian.LocalMedianThreshold;
import org.scijava.ops.image.threshold.localNiblack.LocalNiblackThreshold;
import org.scijava.ops.image.threshold.localSauvola.LocalSauvolaThreshold;
import org.scijava.ops.image.util.TestImgGeneration;
import net.imglib2.Cursor;
import net.imglib2.RandomAccessibleInterval;
import net.imglib2.algorithm.neighborhood.CenteredRectangleShape;
import net.imglib2.algorithm.neighborhood.RectangleShape;
import net.imglib2.algorithm.neighborhood.Shape;
import net.imglib2.img.Img;
import net.imglib2.img.array.ArrayImg;
import net.imglib2.img.array.ArrayImgs;
import net.imglib2.img.basictypeaccess.array.ByteArray;
import net.imglib2.outofbounds.OutOfBoundsFactory;
import net.imglib2.outofbounds.OutOfBoundsMirrorFactory;
import net.imglib2.outofbounds.OutOfBoundsMirrorFactory.Boundary;
import net.imglib2.type.logic.BitType;
import net.imglib2.type.numeric.RealType;
import net.imglib2.type.numeric.integer.ByteType;
import net.imglib2.type.numeric.real.DoubleType;
import net.imglib2.util.Pair;
import net.imglib2.view.Views;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.scijava.function.Computers;
import org.scijava.ops.api.OpBuilder;
import org.scijava.types.Nil;

/**
 * Test for {@link LocalThreshold} and various {@code LocalThresholdMethod}s.
 *
 * @author Jonathan Hale
 * @author Martin Horn
 * @see LocalThreshold
 * @see LocalThresholdMethod
 */
public class LocalThresholdTest extends AbstractOpTest {

	Img<ByteType> in;
	Img<DoubleType> normalizedIn;
	Img<BitType> out;

	/**
	 * Initialize images.
	 *
	 * @throws Exception
	 */
	@BeforeEach
	public void before() throws Exception {
		in = TestImgGeneration.byteArray(true, new long[] { 10, 10 });
		Pair<ByteType, ByteType> minMax = ops.op("stats.minMax").input(in).outType(
			new Nil<Pair<ByteType, ByteType>>()
			{}).apply();
		normalizedIn = ops.op("create.img").input(in, new DoubleType()).outType(
			new Nil<Img<DoubleType>>()
			{}).apply();
		ops.op("image.normalize").input(in, minMax.getA(), minMax.getB(),
			new DoubleType(0.0), new DoubleType(1.0)).output(normalizedIn).compute();

		out = in.factory().imgFactory(new BitType()).create(in, new BitType());
	}

	// /**
	// * Test whether parameters for ops in {@link ThresholdNamespace} opmethods
	// are
	// * correctly set.
	// */
	// @Test
	// public void testOpMethods() {
	// ops.run(out, in, new RectangleShape(3, false),
	// 0.0);
	// ops.threshold().localMeanThreshold(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 0.0);
	// ops.threshold().localMeanThreshold(out, in, new DiamondShape(3), 0.0);
	// ops.threshold().localMeanThreshold(out, in, new DiamondShape(3),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 0.0);
	//
	// ops.threshold().localBernsenThreshold(out, in, new RectangleShape(3,
	// false),
	// 1.0, Double.MAX_VALUE * 0.5);
	// ops.threshold().localBernsenThreshold(out, in, new RectangleShape(3,
	// false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 1.0, Double.MAX_VALUE * 0.5);
	//
	// ops.threshold().localContrastThreshold(out, in, new RectangleShape(3,
	// false));
	// ops.threshold().localContrastThreshold(out, in, new RectangleShape(3,
	// false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	//
	// ops.threshold().localMedianThreshold(out, in, new RectangleShape(3, false),
	// 1.0);
	// ops.threshold().localMedianThreshold(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 1.0);
	//
	// ops.threshold().localMidGreyThreshold(out, in, new RectangleShape(3,
	// false),
	// 1.0);
	// ops.threshold().localMidGreyThreshold(out, in, new RectangleShape(3,
	// false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 1.0);
	//
	// ops.threshold().localNiblackThreshold(out, in, new RectangleShape(3,
	// false),
	// 1.0, 2.0);
	// ops.threshold().localNiblackThreshold(out, in, new RectangleShape(3,
	// false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 1.0, 2.0);
	//
	// ops.threshold().localPhansalkarThreshold(out, in, new RectangleShape(3,
	// false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 0.25, 0.5);
	// ops.threshold().localPhansalkarThreshold(out, in, new RectangleShape(3,
	// false));
	//
	// ops.threshold().localSauvolaThreshold(out, in, new RectangleShape(3,
	// false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE), 0.5, 0.5);
	// ops.threshold().localSauvolaThreshold(out, in, new RectangleShape(3,
	// false));
	//
	// /* Locally applied global threshold ops */
	// ops.threshold().huang(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().huang(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().ij1(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().ij1(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().intermodes(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().intermodes(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().isoData(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().isoData(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().li(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().li(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().maxEntropy(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().maxEntropy(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().maxLikelihood(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().maxLikelihood(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().minError(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().minError(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().minimum(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().minimum(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().moments(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().moments(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().otsu(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().otsu(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().percentile(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().percentile(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().renyiEntropy(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().renyiEntropy(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().shanbhag(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().shanbhag(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().triangle(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().triangle(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().yen(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().yen(out, in, new RectangleShape(3, false));
	//
	// ops.threshold().rosin(out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
	// Boundary.SINGLE));
	// ops.threshold().rosin(out, in, new RectangleShape(3, false));
	// }

	/**
	 * @see LocalBernsenThreshold
	 */
	@Test
	public void testLocalBernsenThreshold() {
		final Computers.Arity5<RandomAccessibleInterval<ByteType>, Shape, Double, Double, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localBernsen", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(3, false), 1.0, Double.MAX_VALUE *
			0.5,
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalContrastThreshold
	 */
	@Test
	public void testLocalContrastThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localContrast", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(3, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		// Note: The first pixel is closer to its local maximum than to its local
		// minimum, so it is foreground.
		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalHuang
	 */
	@Test
	public void testLocalHuangThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.huang", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalIJ1
	 */
	@Test
	public void testLocalIJ1Threshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.ij1", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalIntermodes
	 */
	@Test
	public void testLocalIntermodesThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.intermodes", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalIsoData
	 */
	@Test
	public void testLocalIsoDataThreshold() {
		// NB: Test fails for RectangleShapes of span 1
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.isoData", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(2, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalLi
	 */
	@Test
	public void testLocalLiThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.li", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMaxEntropy
	 */
	@Test
	public void testLocalMaxEntropyThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.maxEntropy", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMaxLikelihood
	 */
	@Test
	public void testLocalMaxLikelihoodThreshold() {
		// NB: Test fails for RectangleShapes of up to span==2
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.maxLikelihood", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(3, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMeanThreshold
	 */
	@Test
	public void testLocalThresholdMean() {
		final Computers.Arity4<RandomAccessibleInterval<ByteType>, Shape, Double, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localMean", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false), 0d,
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	//
	// /**
	// * @see LocalMeanThresholdIntegral
	// */
	// @Test
	// public void testLocalMeanThresholdIntegral() {
	// ops.run(LocalMeanThresholdIntegral.class, out, in, new RectangleShape(3,
	// false), new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(
	// Boundary.SINGLE), 0.0);
	//
	// assertEquals(true, out.firstElement().get());
	// }
	//
	// /**
	// * @see LocalMeanThresholdIntegral
	// * @see LocalMeanThreshold
	// */
	// @Test
	// public void testLocalMeanResultsConsistency() {
	// Img<BitType> out2 = null;
	// Img<BitType> out3 = null;
	// try {
	// out2 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// out3 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// }
	// catch (IncompatibleTypeException exc) {
	// exc.printStackTrace();
	// }
	//
	// // Default implementation
	// ops.run(LocalMeanThreshold.class, out2, in, new RectangleShape(2, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.0);
	//
	// // Integral image-based implementation
	// ops.run(LocalMeanThresholdIntegral.class, out3, in, new RectangleShape(2,
	// false), new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(
	// Boundary.SINGLE), 0.0);
	//
	// testRandomAccessibleInterval(out2, out3);
	// }
	//
	/**
	 * @see LocalMedianThreshold
	 */
	@Test
	public void testLocalMedianThreshold() {
		final Computers.Arity4<RandomAccessibleInterval<ByteType>, Shape, Double, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localMedian", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(3, false), 0d,
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMidGrey
	 */
	@Test
	public void testLocalMidGreyThreshold() {
		final Computers.Arity4<RandomAccessibleInterval<ByteType>, Shape, Double, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localMidGrey", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(3, false), 0d,
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMinError
	 */
	@Test
	public void testLocalMinErrorThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.minError", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMinimum
	 */
	@Test
	public void testLocalMinimumThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.minimum", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalMoments
	 */
	@Test
	public void testLocalMomentsThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.moments", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalNiblackThreshold
	 */
	@Test
	public void testLocalNiblackThreshold() {
		final Computers.Arity5<RandomAccessibleInterval<ByteType>, Shape, Double, Double, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localNiblack", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false), 0.2, 0.0,
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	// /**
	// * @see LocalNiblackThresholdIntegral
	// */
	// @Test
	// public void testLocalNiblackThresholdIntegral() {
	// ops.run(LocalNiblackThresholdIntegral.class, out, in, new RectangleShape(3,
	// false), new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(
	// Boundary.SINGLE), 0.2, 0.0);
	//
	// assertEquals(true, out.firstElement().get());
	// }
	//
	// /**
	// * @see LocalNiblackThresholdIntegral
	// * @see LocalNiblackThreshold
	// */
	// @Test
	// public void testLocalNiblackResultsConsistency() {
	// Img<BitType> out2 = null;
	// Img<BitType> out3 = null;
	// try {
	// out2 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// out3 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// }
	// catch (IncompatibleTypeException exc) {
	// exc.printStackTrace();
	// }
	//
	// // Default implementation
	// ops.run(LocalNiblackThreshold.class, out2, normalizedIn, new
	// RectangleShape(
	// 2, false), new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(
	// Boundary.SINGLE), 0.2, 1.0);
	//
	// // Integral image-based implementation
	// ops.run(LocalNiblackThresholdIntegral.class, out3, normalizedIn,
	// new RectangleShape(2, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.2, 1.0);
	//
	// testRandomAccessibleInterval(out2, out3);
	// }

	/**
	 * @see LocalOtsu
	 */
	@Test
	public void testLocalOtsuThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.otsu", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalPercentile
	 */
	@Test
	public void testLocalPercentileThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.percentile", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalPhansalkar
	 */
	@Test
	public void testLocalPhansalkar() {
		final Computers.Arity5<RandomAccessibleInterval<DoubleType>, Shape, Double, Double, //
				OutOfBoundsFactory<DoubleType, RandomAccessibleInterval<DoubleType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.localPhansalkar", //
						new Nil<RandomAccessibleInterval<DoubleType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<Double>()
						{}, //
						new Nil<OutOfBoundsFactory<DoubleType, RandomAccessibleInterval<DoubleType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(normalizedIn, new RectangleShape(2, false), 0.25, 0.5,
			new OutOfBoundsMirrorFactory<DoubleType, RandomAccessibleInterval<DoubleType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * Tests that the local threshold ops give the same masks when they compute
	 * rectangular neighborhoods via integral images as when they compute them
	 * directly.
	 */
	@Test
	public void testIntegralMatchesNonIntegral() {
		// Note: A CenteredRectangleShape yields the same neighborhoods as the
		// RectangleShape, but is not computed via integral images.
		final Shape integral = new RectangleShape(3, false);
		final Shape direct = new CenteredRectangleShape(new int[] { 3, 3 }, false);
		final var oob =
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE);
		for (final var name : new String[] { "localMean", "localNiblack",
			"localSauvola" })
		{
			final Img<BitType> expected = ArrayImgs.bits(in.dimensionsAsLongArray());
			final Img<BitType> actual = ArrayImgs.bits(in.dimensionsAsLongArray());
			computeLocal(name, direct, oob, expected);
			computeLocal(name, integral, oob, actual);
			testRandomAccessibleInterval(expected, actual);
		}
	}

	private void computeLocal(final String name, final Shape shape,
		final OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>> oob,
		final Img<BitType> output)
	{
		final var op = "threshold." + name;
		switch (name) {
			case "localMean":
				ops.op(op).input(in, shape, 0.0, oob).output(output).compute();
				break;
			case "localNiblack":
				ops.op(op).input(in, shape, 0.0, 0.2, oob).output(output).compute();
				break;
			default:
				ops.op(op).input(in, shape, 0.5, 128.0, oob).output(output).compute();
		}
	}

	/**
	 * Tests that {@code threshold.localPhansalkar} stretches its input to [0, 1],
	 * so that a raw image and its normalized copy (stretched to the 256 grey
	 * levels of ByteType and rounded down, as ImageJ does) give the same mask,
	 * with neighborhoods computed directly or via integral images; and that
	 * {@code normalize = false} uses the values as they are.
	 */
	@Test
	public void testLocalPhansalkarStretchesInput() {
		final var shape = new RectangleShape(3, false);
		final var oob =
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE);
		ops.op("threshold.localPhansalkar").input(in, shape, 0.25, 0.5, oob)
			.output(out).compute();

		var min = Double.POSITIVE_INFINITY;
		var max = Double.NEGATIVE_INFINITY;
		for (final var t : in) {
			min = Math.min(min, t.get());
			max = Math.max(max, t.get());
		}
		final var quantized = ArrayImgs.doubles(in.dimensionsAsLongArray());
		final var c = in.cursor();
		for (final var t : quantized)
			t.set(Math.floor((c.next().get() - min) / (max - min) * 255) / 255);
		final var doubleOob =
			new OutOfBoundsMirrorFactory<DoubleType, RandomAccessibleInterval<DoubleType>>(
				Boundary.SINGLE);
		final Img<BitType> expected = ArrayImgs.bits(in.dimensionsAsLongArray());
		ops.op("threshold.localPhansalkar").input(quantized, shape, 0.25, 0.5,
			doubleOob, false).output(expected).compute();
		testRandomAccessibleInterval(expected, out);

		// Note: A CenteredRectangleShape yields the same neighborhoods as the
		// RectangleShape, but is not computed via integral images.
		final Img<BitType> nonIntegral = ArrayImgs.bits(in.dimensionsAsLongArray());
		ops.op("threshold.localPhansalkar").input(in, new CenteredRectangleShape(
			new int[] { 3, 3 }, false), 0.25, 0.5, oob).output(nonIntegral)
			.compute();
		testRandomAccessibleInterval(expected, nonIntegral);

		// Floating-point images are stretched exactly.
		final Img<BitType> stretched = ArrayImgs.bits(in.dimensionsAsLongArray());
		ops.op("threshold.localPhansalkar").input(normalizedIn, shape, 0.25, 0.5,
			doubleOob).output(stretched).compute();
		final var scaled = ArrayImgs.doubles(in.dimensionsAsLongArray());
		final var nc = normalizedIn.cursor();
		for (final var t : scaled)
			t.set(nc.next().get() * 3 - 7);
		final Img<BitType> scaledOut = ArrayImgs.bits(in.dimensionsAsLongArray());
		ops.op("threshold.localPhansalkar").input(scaled, shape, 0.25, 0.5,
			doubleOob).output(scaledOut).compute();
		testRandomAccessibleInterval(stretched, scaledOut);
		final Img<BitType> raw = ArrayImgs.bits(in.dimensionsAsLongArray());
		ops.op("threshold.localPhansalkar").input(normalizedIn, shape, 0.25, 0.5,
			doubleOob, false).output(raw).compute();
		testRandomAccessibleInterval(stretched, raw);
	}

	/**
	 * Tests that {@code threshold.localPhansalkar} leaves a constant
	 * floating-point image unchanged, since it has no range to stretch.
	 */
	@Test
	public void testLocalPhansalkarConstantInput() {
		final var constant = ArrayImgs.doubles(8, 8);
		constant.forEach(t -> t.set(0.5));
		final var shape = new RectangleShape(3, false);
		final var oob =
			new OutOfBoundsMirrorFactory<DoubleType, RandomAccessibleInterval<DoubleType>>(
				Boundary.SINGLE);
		final Img<BitType> normalized = ArrayImgs.bits(8, 8);
		ops.op("threshold.localPhansalkar").input(constant, shape, 0.25, 0.5, oob)
			.output(normalized).compute();
		final Img<BitType> raw = ArrayImgs.bits(8, 8);
		ops.op("threshold.localPhansalkar").input(constant, shape, 0.25, 0.5, oob,
			false).output(raw).compute();
		testRandomAccessibleInterval(raw, normalized);
	}

	// /**
	// * @see LocalPhansalkarThresholdIntegral
	// */
	// @Test
	// public void testLocalPhansalkarIntegral() {
	// ops.run(LocalPhansalkarThresholdIntegral.class, out, normalizedIn,
	// new RectangleShape(2, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.25, 0.5);
	//
	// assertEquals(true, out.firstElement().get());
	// }
	//
	// /**
	// * @see LocalPhansalkarThresholdIntegral
	// * @see LocalPhansalkarThreshold
	// */
	// @Test
	// public void testLocalPhansalkarResultsConsistency() {
	// Img<BitType> out2 = null;
	// Img<BitType> out3 = null;
	// try {
	// out2 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// out3 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// }
	// catch (final IncompatibleTypeException exc) {
	// exc.printStackTrace();
	// }
	//
	// // Default implementation
	// ops.run(LocalPhansalkarThreshold.class, out2, normalizedIn,
	// new RectangleShape(2, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.25, 0.5);
	//
	// // Integral image-based implementation
	// ops.run(LocalPhansalkarThresholdIntegral.class, out3, normalizedIn,
	// new RectangleShape(2, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.25, 0.5);
	//
	// testRandomAccessibleInterval(out2, out3);
	// }

	/**
	 * @see LocalRenyiEntropy
	 */
	@Test
	public void testLocalRenyiEntropyThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.renyiEntropy", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalSauvolaThreshold
	 */
	@Test
	public void testLocalSauvola() {
		Computers.Arity2<RandomAccessibleInterval<ByteType>, Shape, RandomAccessibleInterval<BitType>> opToTest =
			OpBuilder.matchComputer(ops, "threshold.localSauvola", //
				new Nil<RandomAccessibleInterval<ByteType>>()
				{

				}, //
				new Nil<Shape>()
				{

				}, //
				new Nil<RandomAccessibleInterval<BitType>>()
				{

				});//

		opToTest.compute(in, new RectangleShape(2, false), out);

		// Note: the defaults are k = 0.5 and r = 128 (half the range of ByteType),
		// and the 5x5 neighborhood of the first pixel is extended at the border.
		final var ra = Views.extendBorder(in).randomAccess();
		var sum = 0.0;
		var sum2 = 0.0;
		for (var y = -2; y <= 2; y++) {
			for (var x = -2; x <= 2; x++) {
				final double v = ra.setPositionAndGet(x, y).get();
				sum += v;
				sum2 += v * v;
			}
		}
		final var mean = sum / 25;
		final var sd = Math.sqrt(sum2 / 25 - mean * mean);
		final var expected = in.firstElement().get() > mean * (1 + 0.5 * (sd /
			128 - 1));
		assertEquals(expected, out.firstElement().get());
	}

	// /**
	// * @see LocalSauvolaThresholdIntegral
	// */
	// @Test
	// public void testLocalSauvolaIntegral() {
	// ops.run(LocalSauvolaThresholdIntegral.class, out, in, new RectangleShape(2,
	// false), new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(
	// Boundary.SINGLE), 0.5, 0.5);
	//
	// assertEquals(false, out.firstElement().get());
	// }
	//
	// /**
	// * @see LocalSauvolaThresholdIntegral
	// * @see LocalSauvolaThreshold
	// */
	// @Test
	// public void testLocalSauvolaResultsConsistency() {
	// Img<BitType> out2 = null;
	// Img<BitType> out3 = null;
	// try {
	// out2 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// out3 = in.factory().imgFactory(new BitType()).create(in, new BitType());
	// }
	// catch (IncompatibleTypeException exc) {
	// exc.printStackTrace();
	// }
	//
	// // Default implementation
	// ops.run(LocalSauvolaThreshold.class, out2, normalizedIn, new
	// RectangleShape(
	// 2, false), new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(
	// Boundary.SINGLE), 0.5, 0.5);
	//
	// // Integral image-based implementation
	// ops.run(LocalSauvolaThresholdIntegral.class, out3, normalizedIn,
	// new RectangleShape(2, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.5, 0.5);
	//
	// testRandomAccessibleInterval(out2, out3);
	// }

	/**
	 * @see LocalShanbhag
	 */
	@Test
	public void testLocalShanbhagThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.shanbhag", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalTriangle
	 */
	@Test
	public void testLocalTriangleThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.triangle", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalYen
	 */
	@Test
	public void testLocalYenThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.yen", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	/**
	 * @see LocalRosin
	 */
	@Test
	public void testLocalRosinThreshold() {
		final Computers.Arity3<RandomAccessibleInterval<ByteType>, Shape, //
				OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>, RandomAccessibleInterval<BitType>> opToTest =
					OpBuilder.matchComputer(ops, "threshold.rosin", //
						new Nil<RandomAccessibleInterval<ByteType>>()
						{}, //
						new Nil<Shape>()
						{}, //
						new Nil<OutOfBoundsFactory<ByteType, RandomAccessibleInterval<ByteType>>>()
						{}, //
						new Nil<RandomAccessibleInterval<BitType>>()
						{}); //

		opToTest.compute(in, new RectangleShape(1, false),
			new OutOfBoundsMirrorFactory<ByteType, RandomAccessibleInterval<ByteType>>(
				Boundary.SINGLE), out);

		assertEquals(true, out.firstElement().get());
	}

	// @Test(expected = IllegalArgumentException.class)
	// public void testContingencyOfNormalImplementation() {
	// ops.run(LocalSauvolaThreshold.class, out, in, new RectangleShape(3, false),
	// new OutOfBoundsMirrorFactory<ByteType, Img<ByteType>>(Boundary.SINGLE),
	// 0.0, 0.0);
	// }

	public ArrayImg<ByteType, ByteArray> generateKnownByteArrayTestImgSmall() {
		final long[] dims = new long[] { 2, 2 };
		final byte[] array = new byte[4];

		array[0] = (byte) 10;
		array[1] = (byte) 20;
		array[2] = (byte) 30;
		array[3] = (byte) 40;

		return ArrayImgs.bytes(array, dims);
	}

	public ArrayImg<ByteType, ByteArray> generateKnownByteArrayTestImgLarge() {
		final long[] dims = new long[] { 3, 3 };
		final byte[] array = new byte[9];

		array[0] = (byte) 40;
		array[1] = (byte) 40;
		array[2] = (byte) 20;

		array[3] = (byte) 40;
		array[4] = (byte) 40;
		array[5] = (byte) 20;

		array[6] = (byte) 20;
		array[7] = (byte) 20;
		array[8] = (byte) 100;

		return ArrayImgs.bytes(array, dims);
	}

	/**
	 * Checks if two {@link RandomAccessibleInterval} have the same content.
	 *
	 * @param ii1
	 * @param ii2
	 */
	public static <T extends RealType<T>, S extends RealType<S>> void
		testRandomAccessibleInterval(final RandomAccessibleInterval<T> ii1,
			final RandomAccessibleInterval<S> ii2)
	{
		// Test for pixel-wise equality of the results
		final Cursor<T> cursor1 = Views.flatIterable(ii1).localizingCursor();
		final Cursor<S> cursor2 = Views.flatIterable(ii2).cursor();
		while (cursor1.hasNext() && cursor2.hasNext()) {
			final T value1 = cursor1.next();
			final S value2 = cursor2.next();

			assertEquals(value1.getRealDouble(), value2.getRealDouble(), 0.00001d);
		}
	}

}
