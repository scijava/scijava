# SciJava Ops notebooks

Prototype Jupyter notebooks demonstrating SciJava Ops, written twice to compare kernels:

* [`ops-java.ipynb`](ops-java.ipynb) calls Ops from Java, using the [JJava](https://github.com/dflib/jjava) kernel.
* [`ops-python.ipynb`](ops-python.ipynb) calls Ops from Python, using [scyjava](https://github.com/scijava/scyjava)
  and [imglyb](https://github.com/imglib/imglyb).

Both notebooks segment and measure the same image with the same five Ops, in the same order and with the same prose.
They are committed with their outputs, so you can compare them without running anything.

## Running them

You need [uv](https://docs.astral.sh/uv/), and a Java 11 or newer installation with `java` on your `PATH` for the Java
kernel. (The Python notebook downloads a Java runtime on its own if it finds none.) From this folder, run:

```shell
uv run jupyter lab
```

The first run creates a virtual environment with JupyterLab, both kernels and the Python dependencies. The Java kernel
is pip-installable, so no separate kernel installation step is needed. Each notebook downloads SciJava Ops from Maven
repositories the first time it runs.

To run both notebooks headlessly and save the results back into them:

```shell
uv run jupyter nbconvert --to notebook --execute --inplace ops-java.ipynb ops-python.ipynb
```

## Why JJava rather than IJava?

JJava is the maintained fork of [IJava](https://github.com/SpencerPark/IJava), with the same `%maven` and
`%mavenRepo` magics. IJava's last release (1.3.0, from 2019) cannot run these notebooks: its dependency resolver skips
artifacts packaged as `bundle`, such as Guava, so the Ops engine fails to start with a `NoClassDefFoundError`.
