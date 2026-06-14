/* ===========================================================
 * Orson Charts : a 3D chart library for the Java(tm) platform
 * ===========================================================
 * 
 * (C)opyright 2013-present, by David Gilbert.  All rights reserved.
 * 
 * https://github.com/jfree/orson-charts
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * 
 * [Oracle and Java are registered trademarks of Oracle and/or its affiliates. 
 * Other names may be trademarks of their respective owners.]
 * 
 * If you do not wish to be bound by the terms of the GPL, an alternative
 * license is available to sponsors (higher tiers only) of the JFree projects.
 * For details, please see visit:
 *
 * https://github.com/sponsors/jfree
 * 
 */

package org.jfree.chart3d.batch;

import java.io.File;
import org.jfree.chart3d.graphics3d.RenderingInfo;
import org.jfree.chart3d.internal.Args;

/**
 * The result of generating a single chart in a batch job.
 * Instances of this class are immutable.
 *
 * @since 2.2
 */
public class ChartResult {

    private final String chartId;
    private final int chartIndex;
    private final boolean success;
    private final File outputFile;
    private final RenderingInfo renderingInfo;
    private final Exception error;
    private final long durationMs;

    /**
     * Creates a new chart result for a successful chart generation.
     *
     * @param chartId  the chart identifier ({@code null} not permitted).
     * @param chartIndex  the index of the chart in the batch.
     * @param outputFile  the output file ({@code null} not permitted).
     * @param renderingInfo  the rendering info ({@code null} permitted).
     * @param durationMs  the generation duration in milliseconds.
     *
     * @return A new chart result (never {@code null}).
     */
    public static ChartResult success(String chartId, int chartIndex,
            File outputFile, RenderingInfo renderingInfo, long durationMs) {
        Args.nullNotPermitted(chartId, "chartId");
        Args.nullNotPermitted(outputFile, "outputFile");
        return new ChartResult(chartId, chartIndex, true, outputFile,
                renderingInfo, null, durationMs);
    }

    /**
     * Creates a new chart result for a failed chart generation.
     *
     * @param chartId  the chart identifier ({@code null} not permitted).
     * @param chartIndex  the index of the chart in the batch.
     * @param error  the error that caused the failure
     *     ({@code null} not permitted).
     * @param durationMs  the generation duration in milliseconds.
     *
     * @return A new chart result (never {@code null}).
     */
    public static ChartResult failure(String chartId, int chartIndex,
            Exception error, long durationMs) {
        Args.nullNotPermitted(chartId, "chartId");
        Args.nullNotPermitted(error, "error");
        return new ChartResult(chartId, chartIndex, false, null, null,
                error, durationMs);
    }

    private ChartResult(String chartId, int chartIndex, boolean success,
            File outputFile, RenderingInfo renderingInfo, Exception error,
            long durationMs) {
        this.chartId = chartId;
        this.chartIndex = chartIndex;
        this.success = success;
        this.outputFile = outputFile;
        this.renderingInfo = renderingInfo;
        this.error = error;
        this.durationMs = durationMs;
    }

    /**
     * Returns the chart identifier.
     *
     * @return The chart identifier (never {@code null}).
     */
    public String getChartId() {
        return this.chartId;
    }

    /**
     * Returns the index of the chart in the batch job.
     *
     * @return The chart index (0-based).
     */
    public int getChartIndex() {
        return this.chartIndex;
    }

    /**
     * Returns {@code true} if the chart was generated successfully, and
     * {@code false} otherwise.
     *
     * @return {@code true} on success, {@code false} on failure.
     */
    public boolean isSuccess() {
        return this.success;
    }

    /**
     * Returns the output file.
     *
     * @return The output file, or {@code null} if the generation failed.
     */
    public File getOutputFile() {
        return this.outputFile;
    }

    /**
     * Returns the rendering info.
     *
     * @return The rendering info, or {@code null} if the generation failed
     *     or rendering info is not available.
     */
    public RenderingInfo getRenderingInfo() {
        return this.renderingInfo;
    }

    /**
     * Returns the error that caused chart generation to fail.
     *
     * @return The error, or {@code null} if generation succeeded.
     */
    public Exception getError() {
        return this.error;
    }

    /**
     * Returns the chart generation duration in milliseconds.
     *
     * @return The duration in milliseconds.
     */
    public long getDurationMs() {
        return this.durationMs;
    }

}
