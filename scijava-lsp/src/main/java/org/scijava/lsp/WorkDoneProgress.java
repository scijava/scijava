/*-
 * #%L
 * Language Server Protocol bridge for SciJava code intelligence.
 * %%
 * Copyright (C) 2026 SciJava developers.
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

package org.scijava.lsp;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

import org.eclipse.lsp4j.WorkDoneProgressBegin;
import org.eclipse.lsp4j.WorkDoneProgressReport;

/**
 * A task reported by a Language Server
 *
 * @author Gabriel Selzer
 * @see ScriptSession#progress()
 * @see <a href=
 *      "https://microsoft.github.io/language-server-protocol/specifications/lsp/3.17/specification/#workDoneProgress">Work
 *      Done Progress</a>
 */
public final class WorkDoneProgress {

	private final String id;
	private final String title;
	private final String message;
	private final Integer percentage;

	/**
	 * Some progress, e.g. for tests of what shows progress. (Sessions make
	 * their own, as servers report their progress.)
	 *
	 * @param id Which progress it is (its token).
	 * @param title What the server is doing, briefly.
	 * @param message What it is doing, in more detail; or null.
	 * @param percentage How far along it is, from 0 to 100; or null.
	 */
	public WorkDoneProgress(final String id, final String title,
		final String message, final Integer percentage)
	{
		this.id = Objects.requireNonNull(id);
		this.title = title == null ? "" : title;
		this.message = message;
		this.percentage = percentage;
	}

	/** What the server is doing, briefly (e.g. "Indexing"). */
	public String title() {
		return title;
	}

	/** What the server is doing, in more detail, if it said. */
	public Optional<String> message() {
		return Optional.ofNullable(message);
	}

	/** How far along the server is, from 0 to 100, if it said. */
	public OptionalInt percentage() {
		return percentage == null ? OptionalInt.empty() : OptionalInt.of(
			percentage);
	}

	/**
	 * Some progress, as a server began it.
	 *
	 * @param id Which progress it is (its token).
	 * @param begin The message beginning it.
	 */
	public static WorkDoneProgress begun(final String id,
		final WorkDoneProgressBegin begin)
	{
		return new WorkDoneProgress(id, begin.getTitle(), begin.getMessage(),
			begin.getPercentage());
	}

	/**
	 * This progress, as a server reported on it: what the report leaves out
	 * (null) is as before, as LSP says.
	 *
	 * @param report The message reporting on it.
	 */
	public WorkDoneProgress reported(final WorkDoneProgressReport report) {
		final String m = report.getMessage();
		final Integer p = report.getPercentage();
		return new WorkDoneProgress(id, title, m == null ? message : m,
			p == null ? percentage : p);
	}

	@Override
	public boolean equals(final Object o) {
		if (!(o instanceof WorkDoneProgress)) return false;
		final WorkDoneProgress that = (WorkDoneProgress) o;
		return id.equals(that.id) && title.equals(that.title) && Objects.equals(
			message, that.message) && Objects.equals(percentage, that.percentage);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, title, message, percentage);
	}

	@Override
	public String toString() {
		return title + (message == null ? "" : ": " + message) +
			(percentage == null ? "" : " (" + percentage + "%)");
	}
}
